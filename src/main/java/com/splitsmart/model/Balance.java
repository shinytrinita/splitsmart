package com.splitsmart.model;

import java.math.BigDecimal;

public class Balance {

    private final String userId;
    private final BigDecimal totalPaid;
    private final BigDecimal totalOwed;
    private final BigDecimal settlementPaid;
    private final BigDecimal settlementReceived;

    public Balance(String userId,
            BigDecimal totalPaid,
            BigDecimal totalOwed) {

        this(userId, totalPaid, totalOwed,
                BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public Balance(String userId,
            BigDecimal totalPaid,
            BigDecimal totalOwed,
            BigDecimal settlementPaid,
            BigDecimal settlementReceived) {

        this.userId = userId;
        this.totalPaid = totalPaid;
        this.totalOwed = totalOwed;
        this.settlementPaid = settlementPaid;
        this.settlementReceived = settlementReceived;
    }

    public String getUserId() {
        return userId;
    }

    public BigDecimal getTotalPaid() {
        return totalPaid;
    }

    public BigDecimal getTotalOwed() {
        return totalOwed;
    }

    public BigDecimal getSettlementPaid() {
        return settlementPaid;
    }

    public BigDecimal getSettlementReceived() {
        return settlementReceived;
    }

    public BigDecimal getNetBalance() {

        return totalPaid.subtract(totalOwed)
                .add(settlementPaid)
                .subtract(settlementReceived);
    }
}