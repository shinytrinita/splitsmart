package com.splitsmart.service;

import com.splitsmart.model.*;
import com.splitsmart.repository.*;
import com.splitsmart.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PersonalDebtService {

    private final PersonalDebtRepository debtRepository = new PersonalDebtRepository();

    private final SettlementRepository settlementRepository = new SettlementRepository();

    private final UserRepository userRepository = new UserRepository();

    public List<Debt> getPersonalDebts(String userId) {

        return debtRepository.findPersonalDebts(userId);
    }

    public String getUserName(String userId) {

        User user = userRepository.findById(userId);

        return user == null
                ? "Unknown user"
                : user.getName();
    }

    public synchronized void recordPayment(
            String fromUserId,
            String toUserId,
            BigDecimal amount,
            PaymentMethod method,
            String notes) {

        if (fromUserId.equals(toUserId)) {

            throw new IllegalArgumentException(
                    "Cannot pay yourself.");
        }

        if (amount == null ||
                amount.signum() <= 0 ||
                amount.stripTrailingZeros().scale() > 2 ||
                amount.compareTo(
                        new BigDecimal("9999999999999.99")) > 0) {

            throw new IllegalArgumentException(
                    "Invalid payment amount.");
        }

        if (method == null) {

            throw new IllegalArgumentException(
                    "Invalid payment method.");
        }

        if (notes == null) {
            notes = "";
        }

        if (notes.length() > 255) {

            throw new IllegalArgumentException(
                    "Notes cannot exceed 255 characters.");
        }

        BigDecimal outstanding = BigDecimal.ZERO;

        for (Debt debt : getPersonalDebts(fromUserId)) {

            if (debt.getFromUserId().equals(fromUserId)
                    && debt.getToUserId().equals(toUserId)) {

                outstanding = outstanding.add(
                        debt.getAmount());
            }
        }

        if (outstanding.signum() == 0) {

            throw new IllegalArgumentException(
                    "No outstanding debt.");
        }

        if (amount.compareTo(outstanding) > 0) {

            throw new IllegalArgumentException(
                    "Maximum payable amount: Rs."
                            + outstanding);
        }

        Settlement settlement = new Settlement(
                null,
                fromUserId,
                toUserId,
                amount,
                method,
                notes.trim(),
                LocalDate.now());

        settlementRepository.save(settlement);
    }
}