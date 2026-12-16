package com.splitsmart.model;

import com.splitsmart.enums.ExpenseCategory;
import com.splitsmart.enums.SplitType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class Expense {

    private final String expenseId;
    private final String groupId;
    private String description;
    private BigDecimal totalAmount;
    private ExpenseCategory category;
    private SplitType splitType;
    private final String createdBy;
    private LocalDate expenseDate;
    private final LocalDateTime createdAt;

    public Expense(String groupId,
            String description,
            BigDecimal totalAmount,
            ExpenseCategory category,
            SplitType splitType,
            String createdBy,
            LocalDate expenseDate) {

        this(UUID.randomUUID().toString(),
                groupId, description, totalAmount,
                category, splitType, createdBy,
                expenseDate, LocalDateTime.now());
    }

    public Expense(String expenseId,
            String groupId,
            String description,
            BigDecimal totalAmount,
            ExpenseCategory category,
            SplitType splitType,
            String createdBy,
            LocalDate expenseDate,
            LocalDateTime createdAt) {

        this.expenseId = expenseId;
        this.groupId = groupId;
        this.description = description;
        this.totalAmount = totalAmount;
        this.category = category;
        this.splitType = splitType;
        this.createdBy = createdBy;
        this.expenseDate = expenseDate;
        this.createdAt = createdAt;
    }

    public String getExpenseId() {
        return expenseId;
    }

    public String getGroupId() {
        return groupId;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public ExpenseCategory getCategory() {
        return category;
    }

    public SplitType getSplitType() {
        return splitType;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setCategory(ExpenseCategory category) {
        this.category = category;
    }

    public void setSplitType(SplitType splitType) {
        this.splitType = splitType;
    }

    public void setExpenseDate(LocalDate expenseDate) {
        this.expenseDate = expenseDate;
    }
}