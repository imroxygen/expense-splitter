package com.spilt_money.expense_splitter.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class Transaction {
    private User payer;
    private User receiver;
    private BigDecimal amount;
}
