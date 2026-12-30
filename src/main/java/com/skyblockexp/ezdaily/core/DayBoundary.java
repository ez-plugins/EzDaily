package com.skyblockexp.ezdaily.core;

import java.time.*;

public record DayBoundary(ZoneId zone, LocalTime reset) {
    public LocalDate day(Instant now) {
        LocalDate date = now.atZone(zone).toLocalDate();
        // atZone resolves gaps forward and overlaps to the earlier offset.
        Instant boundary = date.atTime(reset).atZone(zone).toInstant();
        return now.isBefore(boundary) ? date.minusDays(1) : date;
    }
}
