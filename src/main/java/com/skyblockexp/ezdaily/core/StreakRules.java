package com.skyblockexp.ezdaily.core;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record StreakRules(int graceDays) {
    public StreakRules {
        if (graceDays < 0) throw new IllegalArgumentException("Negative grace days");
    }

    public int next(LocalDate last, int streak, LocalDate today) {
        if (last == null) return 1;
        long distance = ChronoUnit.DAYS.between(last, today);
        if (distance <= 0) throw new IllegalArgumentException("Day already claimed or clock moved backwards");
        return distance - 1 <= graceDays ? Math.addExact(streak, 1) : 1;
    }
}
