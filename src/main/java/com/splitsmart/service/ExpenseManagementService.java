package com.splitsmart.service;

import com.splitsmart.model.*;
import com.splitsmart.repository.*;
import com.splitsmart.enums.*;
import com.splitsmart.algorithm.SplitCalculator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public class ExpenseManagementService {

    private final ExpenseRepository expenseRepository = new ExpenseRepository();

    private final SettlementRepository settlementRepository = new SettlementRepository();

    public List<Expense> getCreatedExpenses(String userId) {

        return expenseRepository.findByUser(userId)
                .stream()
                .filter(e -> e.getCreatedBy().equals(userId))
                .toList();
    }

    private Expense validateExpense(
            String expenseId, String userId) {

        Expense expense = expenseRepository.findById(expenseId);

        if (expense == null) {
            throw new IllegalArgumentException(
                    "Expense not found.");
        }

        if (!expense.getCreatedBy().equals(userId)) {
            throw new IllegalArgumentException(
                    "Only the creator can modify this expense.");
        }

        return expense;
    }

    public List<ExpensePayer> getPayers(
            String expenseId, String userId) {

        validateExpense(expenseId, userId);

        return expenseRepository.findPayers(expenseId).stream().sorted(Comparator.comparing(ExpensePayer::getUserId))
                .toList().stream().sorted(Comparator.comparing(ExpensePayer::getUserId)).toList();
    }

    public List<ExpenseSplit> getSplits(
            String expenseId, String userId) {

        validateExpense(expenseId, userId);

        return expenseRepository.findSplits(expenseId).stream().sorted(Comparator.comparing(ExpenseSplit::getUserId))
                .toList().stream().sorted(Comparator.comparing(ExpenseSplit::getUserId)).toList();
    }

    private void checkSettlements(Expense expense) {

        if (expense.getGroupId() != null) {

            if (!settlementRepository.findByGroup(
                    expense.getGroupId()).isEmpty()) {

                throw new IllegalArgumentException(
                        "Group settlements exist. "
                                + "Financial modification is restricted.");
            }

        } else {

            for (ExpensePayer payer : expenseRepository.findPayers(
                    expense.getExpenseId())) {

                checkPersonalSettlements(payer.getUserId());
            }

            for (ExpenseSplit split : expenseRepository.findSplits(
                    expense.getExpenseId())) {

                checkPersonalSettlements(split.getUserId());
            }
        }
    }

    private void checkPersonalSettlements(String userId) {

        boolean exists = settlementRepository
                .findByUser(userId)
                .stream()
                .anyMatch(s -> s.getGroupId() == null);

        if (exists) {

            throw new IllegalArgumentException(
                    "Personal settlements exist. "
                            + "Financial modification is restricted.");
        }
    }

    public void editExpense(
            String expenseId,
            String userId,
            String description) {

        Expense expense = validateExpense(expenseId, userId);

        validateDescription(description);

        expense.setDescription(description.trim());

        saveChanges(
                expense,
                expenseRepository.findPayers(expenseId).stream().sorted(Comparator.comparing(ExpensePayer::getUserId))
                        .toList().stream().sorted(Comparator.comparing(ExpensePayer::getUserId)).toList(),
                expenseRepository.findSplits(expenseId).stream().sorted(Comparator.comparing(ExpenseSplit::getUserId))
                        .toList().stream().sorted(Comparator.comparing(ExpenseSplit::getUserId)).toList());
    }

    public void editDetails(
            String expenseId,
            String userId,
            String description,
            ExpenseCategory category,
            LocalDate date) {

        Expense expense = validateExpense(expenseId, userId);

        validateDescription(description);

        if (category == null || date == null ||
                date.isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Invalid category or date.");
        }

        expense.setDescription(description.trim());
        expense.setCategory(category);
        expense.setExpenseDate(date);

        saveChanges(
                expense,
                expenseRepository.findPayers(expenseId).stream().sorted(Comparator.comparing(ExpensePayer::getUserId))
                        .toList().stream().sorted(Comparator.comparing(ExpensePayer::getUserId)).toList(),
                expenseRepository.findSplits(expenseId).stream().sorted(Comparator.comparing(ExpenseSplit::getUserId))
                        .toList().stream().sorted(Comparator.comparing(ExpenseSplit::getUserId)).toList());
    }

    public void editFinancialDetails(
            String expenseId,
            String userId,
            BigDecimal total,
            SplitType type,
            List<BigDecimal> payerAmounts,
            List<BigDecimal> splitValues) {

        Expense expense = validateExpense(expenseId, userId);

        checkSettlements(expense);

        validateAmount(total);

        if (type == null) {
            throw new IllegalArgumentException(
                    "Invalid split type.");
        }

        List<ExpensePayer> oldPayers = expenseRepository.findPayers(expenseId).stream()
                .sorted(Comparator.comparing(ExpensePayer::getUserId)).toList().stream()
                .sorted(Comparator.comparing(ExpensePayer::getUserId)).toList();

        List<ExpenseSplit> oldSplits = expenseRepository.findSplits(expenseId).stream()
                .sorted(Comparator.comparing(ExpenseSplit::getUserId)).toList().stream()
                .sorted(Comparator.comparing(ExpenseSplit::getUserId)).toList();

        if (payerAmounts.size() != oldPayers.size()) {

            throw new IllegalArgumentException(
                    "Invalid payer amounts.");
        }

        BigDecimal paidTotal = BigDecimal.ZERO;

        List<ExpensePayer> newPayers = new ArrayList<>();

        for (int i = 0; i < oldPayers.size(); i++) {

            BigDecimal amount = payerAmounts.get(i);

            validateAmount(amount);

            paidTotal = paidTotal.add(amount);

            newPayers.add(new ExpensePayer(
                    expenseId,
                    oldPayers.get(i).getUserId(),
                    amount));
        }

        if (paidTotal.compareTo(total) != 0) {

            throw new IllegalArgumentException(
                    "Payer amounts must equal total expense.");
        }

        int count = oldSplits.size();

        if (type != SplitType.EQUAL &&
                splitValues.size() != count) {

            throw new IllegalArgumentException(
                    "Invalid split values.");
        }

        List<BigDecimal> amounts = switch (type) {

            case EQUAL ->
                SplitCalculator.equalSplit(total, count);

            case EXACT ->
                SplitCalculator.exactSplit(
                        total, splitValues);

            case PERCENTAGE ->
                SplitCalculator.percentageSplit(
                        total, splitValues);

            case SHARES ->
                SplitCalculator.shareSplit(
                        total,
                        splitValues.stream()
                                .map(BigDecimal::intValueExact)
                                .toList());
        };

        List<ExpenseSplit> newSplits = new ArrayList<>();

        for (int i = 0; i < count; i++) {

            newSplits.add(new ExpenseSplit(
                    expenseId,
                    oldSplits.get(i).getUserId(),
                    amounts.get(i)));
        }

        expense.setTotalAmount(total);
        expense.setSplitType(type);

        saveChanges(expense, newPayers, newSplits);
    }

    private void validateDescription(String description) {

        if (description == null ||
                description.isBlank() ||
                description.trim().length() > 255) {

            throw new IllegalArgumentException(
                    "Invalid description.");
        }
    }

    private void validateAmount(BigDecimal amount) {

        if (amount == null ||
                amount.signum() <= 0 ||
                amount.stripTrailingZeros().scale() > 2 ||
                amount.compareTo(
                        new BigDecimal("9999999999999.99")) > 0) {

            throw new IllegalArgumentException(
                    "Invalid amount.");
        }
    }

    private void saveChanges(
            Expense expense,
            List<ExpensePayer> payers,
            List<ExpenseSplit> splits) {

        if (!expenseRepository.updateExpense(
                expense, payers, splits)) {

            throw new IllegalStateException(
                    "Unable to update expense.");
        }
    }

    public void deleteExpense(
            String expenseId, String userId) {

        Expense expense = validateExpense(expenseId, userId);

        checkSettlements(expense);

        if (!expenseRepository.deleteExpense(expenseId)) {

            throw new IllegalStateException(
                    "Unable to delete expense.");
        }
    }

    public void validateFinancialEdit(
            String expenseId, String userId) {

        checkSettlements(
                validateExpense(expenseId, userId));
    }

    public String getUserName(String userId) {

        User user = new UserRepository().findById(userId);

        return user == null
                ? "Unknown user"
                : user.getName();
    }
}