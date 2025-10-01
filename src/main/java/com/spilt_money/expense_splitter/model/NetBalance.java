package com.spilt_money.expense_splitter.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class NetBalance {
    private User user;
    private BigDecimal balance;

    public boolean isDebtor(){
        return balance.signum() < 0;
    }
}
