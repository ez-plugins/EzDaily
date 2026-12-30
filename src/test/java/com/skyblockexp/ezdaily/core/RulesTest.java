package com.skyblockexp.ezdaily.core;

import org.junit.jupiter.api.Test;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

class RulesTest {
    @Test void boundaryUsesInstantAcrossDst() {
        var b = new DayBoundary(ZoneId.of("Europe/Amsterdam"), LocalTime.of(2, 30));
        assertEquals(LocalDate.parse("2026-03-28"), b.day(Instant.parse("2026-03-29T01:15:00Z")));
        assertEquals(LocalDate.parse("2026-03-29"), b.day(Instant.parse("2026-03-29T01:30:00Z")));
        assertEquals(LocalDate.parse("2026-10-25"), b.day(Instant.parse("2026-10-25T01:15:00Z")));
    }

    @Test void graceCountsMissedDays() {
        var rules = new StreakRules(1);
        var day = LocalDate.parse("2026-01-01");
        assertEquals(1, rules.next(null, 0, day));
        assertEquals(5, rules.next(day, 4, day.plusDays(2)));
        assertEquals(1, rules.next(day, 4, day.plusDays(3)));
        assertThrows(IllegalArgumentException.class, () -> rules.next(day, 4, day));
    }

    @Test void cycleAndMilestones() {
        var reward = new Reward(Reward.Type.ITEM, "APPLE", 1);
        var bonus = new Reward(Reward.Type.COMMAND, "say hello", 1);
        var calendar = new RewardCalendar(java.util.Collections.nCopies(7, java.util.List.of(reward)),
                java.util.Map.of(8, java.util.List.of(bonus)));
        assertEquals(0, calendar.index(8));
        assertEquals(2, calendar.rewards(8).size());
        assertEquals(1, calendar.rewards(15).size());
    }
}
