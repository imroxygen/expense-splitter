package com.spilt_money.expense_splitter.controller;

import com.spilt_money.expense_splitter.dto.ExpenseDto;
import com.spilt_money.expense_splitter.model.Expense;
import com.spilt_money.expense_splitter.model.Transaction;
import com.spilt_money.expense_splitter.service.DebtSettlementService;
import com.spilt_money.expense_splitter.service.ExpenseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups/{groupId}")
public class SettlementController {
    @Autowired
    private ExpenseService expenseService;
    @Autowired
    private DebtSettlementService settlementService;

    // --- Expense endpoint ---

    // POST /api/groups/{groupId}/expenses
    // Records a new expense and saves all associated debt (ExpenseSplits).
    @PostMapping("/expenses")
    public ResponseEntity<Expense> addExpense(@PathVariable Long groupId, @RequestBody ExpenseDto dto) {
        Expense savedExpense = expenseService.addEqualSplitExpense(
                groupId,
                dto.getPaidById(),
                dto.getAmount(),
                dto.getDescription()
        );
        return ResponseEntity.ok(savedExpense);
    }

    // --- Settlement endpoint (The result of the Greedy Algorithm) ---

    // GET /api/groups/{groupId}/settlements
    // Runs the DebtSettlementService (Greedy Algo) and returns the minimal payments.
    @GetMapping("/settlements")
    public ResponseEntity<List<Transaction>> getSettlementPlan(@PathVariable Long groupId) {
        // Calls the service layer which runs the two-step process:
        // 1. Calculate Net Balances
        // 2. Apply Greedy Algorithm (PriorityQueue logic)
        List<Transaction> transactions = settlementService.getMinimalTransactions(groupId);

        return ResponseEntity.ok(transactions);
    }
}
