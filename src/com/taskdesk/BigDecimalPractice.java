package com.taskdesk;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class BigDecimalPractice {

    public static void main(String[] args) {

        BigDecimal amount1 = new BigDecimal("100.50");
        BigDecimal amount2 = new BigDecimal("200.75");

        BigDecimal total = amount1.add(amount2);
        System.out.println("Total: " + total);

        BigDecimal difference = amount2.subtract(amount1);
        System.out.println("Difference: " + difference);

        BigDecimal tax = total.multiply(new BigDecimal("0.18"));
        System.out.println("Tax: " + tax );

        BigDecimal roundedTax = tax.setScale(2, RoundingMode.HALF_UP);
        System.out.println("Rounded Tax: " + roundedTax);

        BigDecimal average = total.divide(new BigDecimal("2"), 2, RoundingMode.HALF_UP);
        System.out.println("Average: " + average);

        System.out.println("Is amount1 greater? " + (amount1.compareTo(amount2) > 0));
    }
}
