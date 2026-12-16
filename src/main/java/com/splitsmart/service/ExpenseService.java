package com.splitsmart.service;

import com.splitsmart.algorithm.SplitCalculator;
import com.splitsmart.enums.ExpenseCategory;
import com.splitsmart.enums.SplitType;
import com.splitsmart.model.*;
import com.splitsmart.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final FriendshipService friendshipService;

    public ExpenseService(
            ExpenseRepository expenseRepository,
            GroupRepository groupRepository,
            UserRepository userRepository,
            FriendshipService friendshipService) {

        this.expenseRepository = expenseRepository;
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
        this.friendshipService = friendshipService;
    }

    // CREATE EXPENSE
    public Expense createExpense(
            String groupId,
            String description,
            BigDecimal total,
            ExpenseCategory category,
            SplitType splitType,
            String createdBy,
            LocalDate expenseDate,
            Map<String, BigDecimal> payerAmounts,
            List<String> participants,
            List<BigDecimal> splitValues) {

        validateExpense(description, total,
                category, splitType, expenseDate);

        validateParticipants(groupId, createdBy,
                participants, payerAmounts);

        validatePayments(total, payerAmounts);

        List<BigDecimal> amounts = calculateSplits(
                total, splitType, participants.size(),
                splitValues);

        Expense expense = new Expense(
                groupId,
                description.trim(),
                total,
                category,
                splitType,
                createdBy,
                expenseDate);

        List<ExpensePayer> payers = new ArrayList<>();
        List<ExpenseSplit> splits = new ArrayList<>();

        for (Map.Entry<String, BigDecimal> entry : payerAmounts.entrySet()) {

            payers.add(new ExpensePayer(
                    expense.getExpenseId(),
                    entry.getKey(),
                    entry.getValue()));
        }

        for (int i = 0; i < participants.size(); i++) {

            splits.add(new ExpenseSplit(
                    expense.getExpenseId(),
                    participants.get(i),
                    amounts.get(i)));
        }

        expenseRepository.saveExpense(
                expense, payers, splits);

        return expense;
    }

    // CALCULATE SPLIT AMOUNTS
    private List<BigDecimal> calculateSplits(
            BigDecimal total,
            SplitType splitType,
            int people,
            List<BigDecimal> values) {

        if (splitType != SplitType.EQUAL) {

            if (values == null ||
                    values.size() != people) {

                throw new IllegalArgumentException(
                        "Enter one split value per participant.");
            }
        }

        switch (splitType) {

            case EQUAL:
                return SplitCalculator.equalSplit(
                        total, people);

            case EXACT:
                return SplitCalculator.exactSplit(
                        total, values);

            case PERCENTAGE:
                return SplitCalculator.percentageSplit(
                        total, values);

            case SHARES:

                List<Integer> shares = new ArrayList<>();

                for (BigDecimal value : values) {

                    if (value == null) {
                        throw new IllegalArgumentException(
                                "Share value is required.");
                    }

                    try {
                        shares.add(value.intValueExact());
                    } catch (ArithmeticException e) {
                        throw new IllegalArgumentException(
                                "Shares must be whole numbers.");
                    }
                }

                return SplitCalculator.shareSplit(
                        total, shares);

            default:
                throw new IllegalArgumentException(
                        "Invalid split type.");
        }
    }

    // VALIDATE EXPENSE DETAILS
    private void validateExpense(
            String description,
            BigDecimal total,
            ExpenseCategory category,
            SplitType splitType,
            LocalDate expenseDate) {

        if (description == null ||
                description.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Description cannot be empty.");
        }

        if (description.trim().length() > 255) {
            throw new IllegalArgumentException(
                    "Description is too long.");
        }

        if (total == null || total.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Expense amount must be positive.");
        }

        if (total.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Amount cannot exceed two decimal places.");
        }

        if (total.compareTo(
                new BigDecimal("9999999999999.99")) > 0) {

            throw new IllegalArgumentException(
                    "Expense amount is too large.");
        }

        if (category == null || splitType == null) {
            throw new IllegalArgumentException(
                    "Category and split type are required.");
        }

        if (expenseDate == null ||
                expenseDate.isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Enter a valid expense date.");
        }
    }

    // VALIDATE PAYMENT AMOUNTS
    private void validatePayments(
            BigDecimal total,
            Map<String, BigDecimal> payerAmounts) {

        if (payerAmounts == null ||
                payerAmounts.isEmpty()) {

            throw new IllegalArgumentException(
                    "At least one payer is required.");
        }

        BigDecimal sum = BigDecimal.ZERO;

        for (BigDecimal amount : payerAmounts.values()) {

            if (amount == null || amount.signum() <= 0) {
                throw new IllegalArgumentException(
                        "Payment must be positive.");
            }

            if (amount.stripTrailingZeros().scale() > 2) {
                throw new IllegalArgumentException(
                        "Payment cannot exceed two decimal places.");
            }

            sum = sum.add(amount);
        }

        if (sum.compareTo(total) != 0) {

            throw new IllegalArgumentException(
                    "Total payments must equal expense amount.");
        }
    }

    // VALIDATE PARTICIPANTS AND PAYERS
    private void validateParticipants(
            String groupId,
            String createdBy,
            List<String> participants,
            Map<String, BigDecimal> payerAmounts) {

        if (createdBy == null ||
                userRepository.findById(createdBy) == null) {

            throw new IllegalArgumentException(
                    "Invalid expense creator.");
        }

        if (participants == null ||
                participants.isEmpty()) {

            throw new IllegalArgumentException(
                    "Select at least one participant.");
        }

        if (payerAmounts == null ||
                payerAmounts.isEmpty()) {

            throw new IllegalArgumentException(
                    "Select at least one payer.");
        }

        Set<String> uniqueParticipants = new HashSet<>(participants);

        if (uniqueParticipants.size() != participants.size()) {

            throw new IllegalArgumentException(
                    "Duplicate participants are not allowed.");
        }

        Set<String> involvedUsers = new HashSet<>(participants);

        involvedUsers.addAll(payerAmounts.keySet());
        involvedUsers.add(createdBy);

        Set<String> allowedUsers = new HashSet<>();

        if (groupId != null) {

            if (!groupRepository.isMember(
                    groupId, createdBy)) {

                throw new IllegalArgumentException(
                        "You are not a member of this group.");
            }

            for (GroupMember member : groupRepository.findMembers(groupId)) {

                allowedUsers.add(member.getUserId());
            }

        } else {

            allowedUsers.add(createdBy);

            for (User friend : friendshipService.getFriends(createdBy)) {

                allowedUsers.add(friend.getUserId());
            }
        }

        for (String userId : involvedUsers) {

            if (userId == null ||
                    !allowedUsers.contains(userId)) {

                throw new IllegalArgumentException(
                        "Invalid payer or participant.");
            }
        }
    }

    // GET GROUP EXPENSE HISTORY
    public List<Expense> getGroupExpenses(
            String groupId, String userId) {

        if (!groupRepository.isMember(groupId, userId)) {

            throw new IllegalArgumentException(
                    "You cannot access this group.");
        }

        return expenseRepository.findByGroup(groupId);
    }

    // GET USER EXPENSE HISTORY
    public List<Expense> getMyExpenses(String userId) {

        return expenseRepository.findByUser(userId);
    }

    // GET EXPENSE DETAILS
    public Expense getExpenseDetails(
            String expenseId, String userId) {

        Expense expense = expenseRepository.findById(expenseId);

        if (expense == null) {
            throw new IllegalArgumentException(
                    "Expense not found.");
        }

        requireAccess(expense, userId);

        return expense;
    }

    // GET EXPENSE PAYERS
    public List<ExpensePayer> getExpensePayers(
            String expenseId, String userId) {

        getExpenseDetails(expenseId, userId);

        return expenseRepository.findPayers(expenseId);
    }

    // GET EXPENSE SPLITS
    public List<ExpenseSplit> getExpenseSplits(
            String expenseId, String userId) {

        getExpenseDetails(expenseId, userId);

        return expenseRepository.findSplits(expenseId);
    }

    // CHECK EXPENSE ACCESS PERMISSION
    private void requireAccess(
            Expense expense, String userId) {

        if (expense.getCreatedBy().equals(userId)) {
            return;
        }

        if (expense.getGroupId() != null &&
                groupRepository.isMember(
                        expense.getGroupId(), userId)) {
            return;
        }

        for (ExpensePayer payer : expenseRepository.findPayers(
                expense.getExpenseId())) {

            if (payer.getUserId().equals(userId)) {
                return;
            }
        }

        for (ExpenseSplit split : expenseRepository.findSplits(
                expense.getExpenseId())) {

            if (split.getUserId().equals(userId)) {
                return;
            }
        }

        throw new IllegalArgumentException(
                "You cannot access this expense.");
    }

    // GET USER INFORMATION
    public User getUserById(String userId) {

        return userRepository.findById(userId);
    }
}


