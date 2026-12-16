package com.splitsmart.algorithm;

import com.splitsmart.model.Balance;
import com.splitsmart.model.Debt;

import java.math.BigDecimal;
import java.util.*;

public class DebtSimplifier {

    private static class Entry {

        String userId;
        BigDecimal amount;

        Entry(String userId, BigDecimal amount) {
            this.userId = userId;
            this.amount = amount;
        }
    }

    public static List<Debt> simplify(
            List<Balance> balances) {

        PriorityQueue<Entry> creditors = new PriorityQueue<>(
                (a, b) -> b.amount.compareTo(a.amount));

        PriorityQueue<Entry> debtors = new PriorityQueue<>(
                (a, b) -> b.amount.compareTo(a.amount));

        List<Debt> debts = new ArrayList<>();

        BigDecimal sum = BigDecimal.ZERO;

        for (Balance balance : balances) {

            BigDecimal net = balance.getNetBalance();

            sum = sum.add(net);

            if (net.signum() > 0) {

                creditors.add(new Entry(
                        balance.getUserId(), net));

            } else if (net.signum() < 0) {

                debtors.add(new Entry(
                        balance.getUserId(), net.abs()));
            }
        }

        if (sum.signum() != 0) {
            throw new IllegalArgumentException(
                    "Balances must sum to zero.");
        }

        while (!creditors.isEmpty() &&
                !debtors.isEmpty()) {

            Entry creditor = creditors.poll();
            Entry debtor = debtors.poll();

            BigDecimal amount = creditor.amount.min(debtor.amount);

            debts.add(new Debt(
                    debtor.userId,
                    creditor.userId,
                    amount));

            creditor.amount = creditor.amount.subtract(amount);

            debtor.amount = debtor.amount.subtract(amount);

            if (creditor.amount.signum() > 0) {
                creditors.add(creditor);
            }

            if (debtor.amount.signum() > 0) {
                debtors.add(debtor);
            }
        }

        return debts;
    }
}
