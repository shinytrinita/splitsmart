package com.splitsmart.service;

import com.splitsmart.model.*;
import com.splitsmart.enums.PaymentMethod;
import com.splitsmart.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class SettlementService {

    private final SettlementRepository settlementRepository;
    private final BalanceService balanceService;
    private final GroupRepository groupRepository;

    public SettlementService(
            SettlementRepository settlementRepository,
            BalanceService balanceService,
            GroupRepository groupRepository) {

        this.settlementRepository = settlementRepository;
        this.balanceService = balanceService;
        this.groupRepository = groupRepository;
    }

    public List<Debt> getMyDebts(
            String groupId, String userId) {

        return balanceService
            .getSimplifiedDebts(groupId, userId)
            .stream()
            .filter(d -> d.getFromUserId().equals(userId))
            .toList();
    }

    public synchronized Settlement recordSettlement(
            String groupId,
            String fromUserId,
            String toUserId,
            BigDecimal amount,
            PaymentMethod method,
            String notes) {

        if (groupId == null ||
            !groupRepository.isMember(groupId, fromUserId) ||
            !groupRepository.isMember(groupId, toUserId)) {

            throw new IllegalArgumentException(
                "Invalid group members.");
        }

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
                "Enter a valid payment amount.");
        }

        if (method == null) {

            throw new IllegalArgumentException(
                "Select a payment method.");
        }

        if (notes == null) {
            notes = "";
        }

        if (notes.length() > 255) {

            throw new IllegalArgumentException(
                "Notes cannot exceed 255 characters.");
        }

        BigDecimal outstanding = BigDecimal.ZERO;

        for (Debt debt : getMyDebts(groupId, fromUserId)) {

            if (debt.getToUserId().equals(toUserId)) {

                outstanding = outstanding.add(
                    debt.getAmount());
            }
        }

        if (outstanding.signum() == 0) {

            throw new IllegalArgumentException(
                "No outstanding debt to this user.");
        }

        if (amount.compareTo(outstanding) > 0) {

            throw new IllegalArgumentException(
                "Payment exceeds outstanding debt of Rs."
                + outstanding);
        }

        Settlement settlement = new Settlement(
            groupId,
            fromUserId,
            toUserId,
            amount,
            method,
            notes.trim(),
            LocalDate.now());

        settlementRepository.save(settlement);

        return settlement;
    }

    public List<Settlement> getMySettlements(
            String userId) {

        return settlementRepository.findByUser(userId);
    }

    public List<Settlement> getGroupSettlements(
            String groupId, String userId) {

        if (!groupRepository.isMember(groupId, userId)) {

            throw new IllegalArgumentException(
                "You cannot access this group.");
        }

        return settlementRepository.findByGroup(groupId);
    }

    public String getUserName(String userId) {

        return balanceService.getUserName(userId);
    }
}