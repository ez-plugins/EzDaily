package com.skyblockexp.ezdaily.core;

import java.time.LocalDate;

public record PlayerState(LocalDate lastDay, int streak) {
    public static final PlayerState EMPTY = new PlayerState(null, 0);
}
