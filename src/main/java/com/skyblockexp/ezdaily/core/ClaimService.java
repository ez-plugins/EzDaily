package com.skyblockexp.ezdaily.core;

import java.time.*;
import java.util.UUID;
import java.sql.SQLException;

public record ClaimService(DayBoundary boundary, StreakRules rules, RewardCalendar calendar, ClaimStore store) {
    public boolean claim(UUID player, Instant now) throws SQLException {
        return store.claim(player, boundary.day(now), rules, calendar);
    }
}
