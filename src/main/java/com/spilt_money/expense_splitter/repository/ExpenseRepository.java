package com.spilt_money.expense_splitter.repository;

import com.spilt_money.expense_splitter.model.Expense;
import com.spilt_money.expense_splitter.model.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense,Long> {
    List<Expense> findByGroup(Group group);
}
