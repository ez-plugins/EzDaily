package com.skyblockexp.ezdaily.core;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.UUID;

public interface ClaimStore {
    boolean claim(UUID player, LocalDate day, StreakRules rules, RewardCalendar calendar) throws SQLException;
    PlayerState state(UUID player) throws SQLException;
}
