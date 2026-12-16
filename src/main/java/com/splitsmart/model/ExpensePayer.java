package com.splitsmart.model;

import java.math.BigDecimal;

public class ExpensePayer {

    private final String expenseId;
    private final String userId;
    private final BigDecimal paidAmount;

    public ExpensePayer(String expenseId,
            String userId,
            BigDecimal paidAmount) {

        this.expenseId = expenseId;
        this.userId = userId;
        this.paidAmount = paidAmount;
    }

    public String getExpenseId() {
        return expenseId;
    }

    public String getUserId() {
        return userId;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }
}
