package com.splitsmart.algorithm;

import java.math.BigDecimal;
import java.util.List;

public class SplitCalculatorTest {

    public static void main(String[] args) {

        BigDecimal total = new BigDecimal("1000");

        System.out.println("Equal Split: " +
                SplitCalculator.equalSplit(total, 3));

        System.out.println("Exact Split: " +
                SplitCalculator.exactSplit(total, List.of(
                        new BigDecimal("500"),
                        new BigDecimal("300"),
                        new BigDecimal("200"))));

        System.out.println("Percentage Split: " +
                SplitCalculator.percentageSplit(total, List.of(
                        new BigDecimal("50"),
                        new BigDecimal("30"),
                        new BigDecimal("20"))));

        System.out.println("Share Split: " +
                SplitCalculator.shareSplit(total,
                        List.of(3, 2, 1)));
    }
}
