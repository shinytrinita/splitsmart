package com.splitsmart.model;

import java.math.BigDecimal;

public class Debt {

    private final String fromUserId;
    private final String toUserId;
    private final BigDecimal amount;

    public Debt(String fromUserId,
            String toUserId,
            BigDecimal amount) {

        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.amount = amount;
    }

    public String getFromUserId() {
        return fromUserId;
    }

    public String getToUserId() {
        return toUserId;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
