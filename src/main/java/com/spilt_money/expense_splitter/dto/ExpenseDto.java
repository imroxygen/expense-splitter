package com.spilt_money.expense_splitter.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ExpenseDto {
    private String description;
    private BigDecimal amount;
    private Long paidById;
}
