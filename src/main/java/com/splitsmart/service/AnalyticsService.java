package com.splitsmart.service;

import com.splitsmart.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public class AnalyticsService {

    private final AnalyticsRepository analyticsRepository;
    private final GroupRepository groupRepository;

    public AnalyticsService(
            AnalyticsRepository analyticsRepository,
            GroupRepository groupRepository) {

        this.analyticsRepository = analyticsRepository;
        this.groupRepository = groupRepository;
    }

    public Map<String, BigDecimal> getPersonalSummary(
            String userId) {

        return analyticsRepository
                .getPersonalSummary(userId);
    }

    public Map<String, BigDecimal> getCategorySpending(
            String userId) {

        return analyticsRepository
                .getCategorySpending(userId);
    }

    public Map<String, BigDecimal> getMonthlySpending(
            String userId) {

        return analyticsRepository
                .getMonthlySpending(userId);
    }

    public Map<String, BigDecimal> getGroupSpending(
            String groupId, String userId) {

        if (!groupRepository.isMember(groupId, userId)) {

            throw new IllegalArgumentException(
                    "You cannot access this group.");
        }

        return analyticsRepository
                .getGroupSpending(groupId);
    }

    public List<String> getExpenseHistory(
            String userId,
            LocalDate from,
            LocalDate to) {

        if (from == null || to == null ||
                from.isAfter(to)) {

            throw new IllegalArgumentException(
                    "Invalid date range.");
        }

        return analyticsRepository
                .getExpenseHistory(userId, from, to);
    }
}