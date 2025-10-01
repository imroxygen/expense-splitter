package com.spilt_money.expense_splitter.service;

import com.spilt_money.expense_splitter.model.Expense;
import com.spilt_money.expense_splitter.model.ExpenseSplit;
import com.spilt_money.expense_splitter.model.Group;
import com.spilt_money.expense_splitter.model.User;
import com.spilt_money.expense_splitter.repository.ExpenseRepository;
import com.spilt_money.expense_splitter.repository.ExpenseSplitRepository;
import com.spilt_money.expense_splitter.repository.GroupRepository;
import com.spilt_money.expense_splitter.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class ExpenseService {

    @Autowired
    private GroupRepository groupRepository;
    @Autowired
    private ExpenseRepository expenseRepository;
    @Autowired
    private ExpenseSplitRepository expenseSplitRepository;
    @Autowired
    private UserRepository userRepository;

    /**
     * Adds an expense to a group and creates equal debt splits for all members.
     * @param groupId The ID of the group the expense belongs to.
     * @param paidById The ID of the user who paid the money.
     * @param amount The total amount of the expense.
     * @param description A description of the expense.
     * @return The saved Expense entity.
     */
    public Expense addEqualSplitExpense(Long groupId, Long paidById, BigDecimal amount, String description) {

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found with ID: " + groupId));

        User paidBy = userRepository.findById(paidById)
                .orElseThrow(() -> new RuntimeException("Payer not found with ID: " + paidById));

        List<User> members = group.getMembers();
        if (members.isEmpty()) {
            throw new RuntimeException("Group has no members to split the expense.");
        }

        int numParticipants = members.size();

        // 1. Calculate the share amount, rounded to two decimal places
        // BigDecimal is used for precision with money!
        BigDecimal share = amount.divide(BigDecimal.valueOf(numParticipants), 2, RoundingMode.HALF_UP);

        // 2. Save the primary Expense record
        Expense expense = new Expense();
        expense.setDescription(description);
        expense.setAmount(amount);
        expense.setPaidBy(paidBy);
        expense.setGroup(group);

        expenseRepository.save(expense);

        // 3. Save the ExpenseSplit records (The recorded debt for each user)
        for (User user : members) {
            ExpenseSplit split = new ExpenseSplit(null, expense, user, share);
            expenseSplitRepository.save(split);
        }

        return expense;
    }
}