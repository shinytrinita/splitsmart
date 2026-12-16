package com.splitsmart.model;

import java.math.BigDecimal;

public class ExpenseSplit {

    private final String expenseId;
    private final String userId;
    private final BigDecimal owedAmount;

    public ExpenseSplit(String expenseId,
            String userId,
            BigDecimal owedAmount) {

        this.expenseId = expenseId;
        this.userId = userId;
        this.owedAmount = owedAmount;
    }

    public String getExpenseId() {
        return expenseId;
    }

    public String getUserId() {
        return userId;
    }

    public BigDecimal getOwedAmount() {
        return owedAmount;
    }
}
