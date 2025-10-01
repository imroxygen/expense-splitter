package com.spilt_money.expense_splitter.service;


import com.spilt_money.expense_splitter.model.*;
import com.spilt_money.expense_splitter.repository.ExpenseRepository;
import com.spilt_money.expense_splitter.repository.ExpenseSplitRepository;
import com.spilt_money.expense_splitter.repository.GroupRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DebtSettlementService {

    @Autowired
    private GroupRepository groupRepository;
    @Autowired
    private ExpenseRepository expenseRepository;
    @Autowired
    private ExpenseSplitRepository expenseSplitRepository;

    /**
     * Step 1: Calculates the Net Balance for every user in a group by analyzing all history.
     * This forms the critical input for the Greedy Algorithm.
     */
    public List<NetBalance> getNetBalances(Long groupId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found with ID: " + groupId));

        // Use a Map to consolidate (User ID -> Current Balance)
        Map<Long, BigDecimal> balances = new HashMap<>();

        // Initialize all member balances to zero
        for (User user : group.getMembers()) {
            balances.put(user.getId(), BigDecimal.ZERO);
        }

        // --- 1. Calculate Credit (Money Paid Out) ---
        List<Expense> groupExpenses = expenseRepository.findByGroup(group);
        for (Expense expense : groupExpenses) {
            Long userId = expense.getPaidBy().getId();
            BigDecimal currentBalance = balances.get(userId);
            balances.put(userId, currentBalance.add(expense.getAmount()));
        }

        // --- 2. Calculate Debit (Money Owed/Split Share) ---
        List<ExpenseSplit> allSplits = expenseSplitRepository.findByExpense_Group(group);
        for (ExpenseSplit split : allSplits) {
            Long userId = split.getUser().getId();
            BigDecimal currentBalance = balances.get(userId);
            balances.put(userId, currentBalance.subtract(split.getShareAmount()));
        }

        // --- 3. Convert Map to List<NetBalance> POJOs ---
        return balances.entrySet().stream()
                .filter(entry -> entry.getValue().abs().compareTo(BigDecimal.valueOf(0.01)) >= 0) // Only non-trivial balances
                .map(entry -> {
                    User user = group.getMembers().stream()
                            .filter(u -> u.getId().equals(entry.getKey()))
                            .findFirst().get();
                    // Round final balance to 2 decimal places before processing
                    BigDecimal finalBalance = entry.getValue().setScale(2, RoundingMode.HALF_UP);
                    return new NetBalance(user, finalBalance);
                })
                .collect(Collectors.toList());
    }

    /**
     * Step 2: Implements the Greedy Algorithm to find the minimum number of transactions.
     * @param groupId The ID of the group to settle.
     * @return A list of minimal Transaction objects (Payer -> Receiver).
     */
    public List<Transaction> getMinimalTransactions(Long groupId) {
        // Start with the calculated Net Balances for the group
        List<NetBalance> balances = getNetBalances(groupId);
        // 1. Setup Priority Queues (Heaps)
        // Creditors (Max-Heap): Sorted by highest balance (most owed to them)
        PriorityQueue<NetBalance> creditors = new PriorityQueue<>(
                Comparator.comparing(NetBalance::getBalance).reversed()
        );

        // Debtors (Max-Heap on Absolute Value): Sorted by most debt (most negative)
        PriorityQueue<NetBalance> debtors = new PriorityQueue<>(
                Comparator.comparing(NetBalance::getBalance)
        );

        // Populate queues
        balances.forEach(b -> {
            if (b.getBalance().signum() > 0) {
                creditors.offer(b);
            } else {
                debtors.offer(b);
            }
        });

        List<Transaction> transactions = new ArrayList<>();

        // 2. Iterate and Settle (Greedy Core Logic)
        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            NetBalance creditor = creditors.poll();
            NetBalance debtor = debtors.poll();

            // The payment is the MINIMUM of the credit or the absolute debt.
            // This ensures one party is always settled (or both).
            BigDecimal paymentAmount = creditor.getBalance().min(debtor.getBalance().abs());

            // Record the payment (Debtor pays Creditor)
            transactions.add(new Transaction(debtor.getUser(), creditor.getUser(), paymentAmount));

            // 3. Update Balances
            BigDecimal newCreditorBalance = creditor.getBalance().subtract(paymentAmount);
            BigDecimal newDebtorBalance = debtor.getBalance().add(paymentAmount);

            // 4. Re-add if not settled (using a small epsilon/tolerance for floating point comparisons)
            BigDecimal epsilon = new BigDecimal("0.01");

            // If the creditor still has a non-trivial positive balance, put them back
            if (newCreditorBalance.compareTo(epsilon) >= 0) {
                creditor.setBalance(newCreditorBalance);
                creditors.offer(creditor);
            }

            // If the debtor still has a non-trivial negative balance, put them back
            if (newDebtorBalance.compareTo(epsilon.negate()) <= 0) {
                debtor.setBalance(newDebtorBalance);
                debtors.offer(debtor);
            }
        }
        return transactions;
    }
}