package com.taskdesk;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateTimePractice {

    public static void main(String[] args) {

        LocalDate today = LocalDate.now();
        LocalTime currentTime = LocalTime.now();
        LocalDateTime now = LocalDateTime.now();

        System.out.println("Today: " + today);
        System.out.println("Current Time: " + currentTime);
        System.out.println("Current Date and Time: " + now);

        LocalDate ticketDate = LocalDate.of(2026, 12, 9);

        System.out.println("Tomorrow: " + today.plusDays(1));
        System.out.println("Yesterday: " + today.minusDays(1));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:MM");

        String formattedDate = now.format(formatter);

        System.out.println("Formatted Date: " + formattedDate);

        System.out.println("Is ticket date before today? " + ticketDate.isBefore(today));
    }
}
