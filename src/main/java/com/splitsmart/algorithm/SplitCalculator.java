package com.splitsmart.algorithm;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public class SplitCalculator {

    // 1. EQUAL SPLIT
    public static List<BigDecimal> equalSplit(
            BigDecimal total, int people) {

        validateTotal(total);

        if (people <= 0) {
            throw new IllegalArgumentException(
                    "Number of people must be positive.");
        }

        return distribute(
                total, Collections.nCopies(people, BigDecimal.ONE));
    }

    // 2. EXACT AMOUNT SPLIT
    public static List<BigDecimal> exactSplit(
            BigDecimal total, List<BigDecimal> amounts) {

        validateTotal(total);
        validateValues(amounts);

        BigDecimal sum = BigDecimal.ZERO;
        List<BigDecimal> result = new ArrayList<>();

        for (BigDecimal amount : amounts) {

            amount = amount.setScale(
                    2, RoundingMode.UNNECESSARY);

            sum = sum.add(amount);
            result.add(amount);
        }

        if (sum.compareTo(total) != 0) {
            throw new IllegalArgumentException(
                    "Split amounts must equal the total expense.");
        }

        return result;
    }

    // 3. PERCENTAGE SPLIT
    public static List<BigDecimal> percentageSplit(
            BigDecimal total, List<BigDecimal> percentages) {

        validateTotal(total);
        validateValues(percentages);

        BigDecimal sum = BigDecimal.ZERO;

        for (BigDecimal percentage : percentages) {
            sum = sum.add(percentage);
        }

        if (sum.compareTo(new BigDecimal("100")) != 0) {
            throw new IllegalArgumentException(
                    "Percentages must add up to 100.");
        }

        return distribute(total, percentages);
    }

    // 4. SHARE-BASED SPLIT
    public static List<BigDecimal> shareSplit(
            BigDecimal total, List<Integer> shares) {

        validateTotal(total);

        if (shares == null || shares.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one participant is required.");
        }

        List<BigDecimal> weights = new ArrayList<>();

        for (Integer share : shares) {

            if (share == null || share <= 0) {
                throw new IllegalArgumentException(
                        "Shares must be positive.");
            }

            weights.add(BigDecimal.valueOf(share));
        }

        return distribute(total, weights);
    }

    // COMMON DISTRIBUTION ALGORITHM
    private static List<BigDecimal> distribute(
            BigDecimal total, List<BigDecimal> weights) {

        validateValues(weights);

        BigDecimal weightSum = BigDecimal.ZERO;

        for (BigDecimal weight : weights) {
            weightSum = weightSum.add(weight);
        }

        if (weightSum.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Total weight must be positive.");
        }

        List<BigDecimal> result = new ArrayList<>();
        List<BigDecimal> remainders = new ArrayList<>();
        List<Integer> order = new ArrayList<>();

        BigDecimal allocated = BigDecimal.ZERO;

        for (int i = 0; i < weights.size(); i++) {

            BigDecimal numerator = total.multiply(weights.get(i));

            BigDecimal amount = numerator.divide(
                    weightSum, 2, RoundingMode.DOWN);

            result.add(amount);
            allocated = allocated.add(amount);

            remainders.add(numerator.subtract(
                    amount.multiply(weightSum)));

            order.add(i);
        }

        // Sort by largest fractional remainder
        order.sort((a, b) -> remainders.get(b).compareTo(remainders.get(a)));

        int remainingPaise = total.subtract(allocated)
                .movePointRight(2).intValueExact();

        BigDecimal onePaisa = new BigDecimal("0.01");

        for (int i = 0; i < remainingPaise; i++) {

            int index = order.get(i);

            result.set(index,
                    result.get(index).add(onePaisa));
        }

        return result;
    }

    // VALIDATE TOTAL EXPENSE
    private static void validateTotal(BigDecimal total) {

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
                    "Expense exceeds the maximum allowed amount.");
        }
    }

    // VALIDATE PARTICIPANT VALUES
    private static void validateValues(
            List<BigDecimal> values) {

        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one participant is required.");
        }

        for (BigDecimal value : values) {

            if (value == null || value.signum() < 0) {
                throw new IllegalArgumentException(
                        "Split values cannot be negative.");
            }
        }
    }
}
