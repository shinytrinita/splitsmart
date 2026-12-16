package com.splitsmart.model;

import com.splitsmart.enums.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class Settlement {

    private final String settlementId;
    private final String groupId;
    private final String fromUserId;
    private final String toUserId;
    private final BigDecimal amount;
    private final PaymentMethod paymentMethod;
    private final String notes;
    private final LocalDate settlementDate;

    public Settlement(
            String groupId,
            String fromUserId,
            String toUserId,
            BigDecimal amount,
            PaymentMethod paymentMethod,
            String notes,
            LocalDate settlementDate) {

        this(UUID.randomUUID().toString(),
                groupId, fromUserId, toUserId,
                amount, paymentMethod, notes,
                settlementDate);
    }

    public Settlement(
            String settlementId,
            String groupId,
            String fromUserId,
            String toUserId,
            BigDecimal amount,
            PaymentMethod paymentMethod,
            String notes,
            LocalDate settlementDate) {

        this.settlementId = settlementId;
        this.groupId = groupId;
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.notes = notes;
        this.settlementDate = settlementDate;
    }

    public String getSettlementId() {
        return settlementId;
    }

    public String getGroupId() {
        return groupId;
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

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDate getSettlementDate() {
        return settlementDate;
    }
}
