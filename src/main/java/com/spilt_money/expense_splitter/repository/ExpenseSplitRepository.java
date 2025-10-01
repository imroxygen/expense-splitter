package com.spilt_money.expense_splitter.repository;

import com.spilt_money.expense_splitter.model.ExpenseSplit;
import com.spilt_money.expense_splitter.model.Group;
import com.spilt_money.expense_splitter.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ExpenseSplitRepository extends JpaRepository<ExpenseSplit,Long> {

    List<ExpenseSplit> findByExpense_Group(Group group);

    @Query("SELECT SUM(es.shareAmount) FROM ExpenseSplit es WHERE es.user = :user AND es.expense.group = :group")
    BigDecimal getTotalOwedByUserInGroup(User user,Group group);
}
