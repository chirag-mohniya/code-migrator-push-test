package com.example.bookingsapi.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Friday and Saturday nights cost 15% more; stays of 7 or more nights get 10% off. */
public final class Pricing {
    private static final BigDecimal WEEKEND = new BigDecimal("1.15");
    private static final BigDecimal LONG_STAY = new BigDecimal("0.9");

    private Pricing() {}

    public static BigDecimal stayTotal(BigDecimal nightlyRate, LocalDate checkIn, LocalDate checkOut) {
        BigDecimal total = BigDecimal.ZERO;
        for (LocalDate night = checkIn; night.isBefore(checkOut); night = night.plusDays(1)) {
            DayOfWeek day = night.getDayOfWeek();
            boolean weekend = day == DayOfWeek.FRIDAY || day == DayOfWeek.SATURDAY;
            total = total.add(weekend ? nightlyRate.multiply(WEEKEND) : nightlyRate);
        }
        if (ChronoUnit.DAYS.between(checkIn, checkOut) >= 7) {
            total = total.multiply(LONG_STAY);
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
