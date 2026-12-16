package com.splitsmart.repository;

import com.splitsmart.model.*;
import com.splitsmart.algorithm.DebtSimplifier;

import java.math.BigDecimal;
import java.util.*;

public class PersonalDebtRepository {

    private final ExpenseRepository expenseRepository = new ExpenseRepository();

    private final SettlementRepository settlementRepository = new SettlementRepository();

    public List<Debt> findPersonalDebts(String userId) {

        Map<String, BigDecimal> net = new TreeMap<>();

        for (Expense expense : expenseRepository.findByUser(userId)) {

            if (expense.getGroupId() != null) {
                continue;
            }

            Map<String, BigDecimal> paid = new TreeMap<>();
            Map<String, BigDecimal> owed = new TreeMap<>();
            Set<String> users = new TreeSet<>();

            for (ExpensePayer payer : expenseRepository.findPayers(
                    expense.getExpenseId())) {

                paid.put(payer.getUserId(),
                        payer.getPaidAmount());

                users.add(payer.getUserId());
            }

            for (ExpenseSplit split : expenseRepository.findSplits(
                    expense.getExpenseId())) {

                owed.put(split.getUserId(),
                        split.getOwedAmount());

                users.add(split.getUserId());
            }

            List<Balance> balances = new ArrayList<>();

            for (String id : users) {

                balances.add(new Balance(
                        id,
                        paid.getOrDefault(id, BigDecimal.ZERO),
                        owed.getOrDefault(id, BigDecimal.ZERO)));
            }

            for (Debt debt : DebtSimplifier.simplify(balances)) {

                if (debt.getFromUserId().equals(userId)) {

                    net.merge(
                            debt.getToUserId(),
                            debt.getAmount().negate(),
                            BigDecimal::add);

                } else if (debt.getToUserId().equals(userId)) {

                    net.merge(
                            debt.getFromUserId(),
                            debt.getAmount(),
                            BigDecimal::add);
                }
            }
        }

        for (Settlement s : settlementRepository.findByUser(userId)) {

            if (s.getGroupId() != null) {
                continue;
            }

            if (s.getFromUserId().equals(userId)) {

                net.merge(
                        s.getToUserId(),
                        s.getAmount(),
                        BigDecimal::add);

            } else {

                net.merge(
                        s.getFromUserId(),
                        s.getAmount().negate(),
                        BigDecimal::add);
            }
        }

        List<Debt> debts = new ArrayList<>();

        net.forEach((friendId, amount) -> {

            if (amount.signum() > 0) {

                debts.add(new Debt(
                        friendId, userId, amount));

            } else if (amount.signum() < 0) {

                debts.add(new Debt(
                        userId, friendId, amount.abs()));
            }
        });

        return debts;
    }
}