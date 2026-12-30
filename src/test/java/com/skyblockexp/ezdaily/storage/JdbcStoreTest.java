package com.skyblockexp.ezdaily.storage;

import com.skyblockexp.ezdaily.core.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

class JdbcStoreTest {
    @TempDir Path dir;
    @Test void restartAndConcurrentClaims() throws Exception {
        String url = "jdbc:sqlite:" + dir.resolve("test.db");
        var store = new JdbcStore(url, "", "", false);
        store.initialize();
        var reward = new Reward(Reward.Type.ITEM, "APPLE", 1);
        var calendar = new RewardCalendar(Collections.nCopies(7, List.of(reward)), Map.of());
        UUID player = UUID.randomUUID();
        var day = LocalDate.parse("2026-01-01");
        try (var pool = Executors.newFixedThreadPool(8)) {
            var tasks = new ArrayList<Callable<Boolean>>();
            for (int i = 0; i < 16; i++) tasks.add(() -> store.claim(player, day, new StreakRules(1), calendar));
            int wins = 0;
            for (var result : pool.invokeAll(tasks)) if (result.get()) wins++;
            assertEquals(1, wins);
        }
        var reopened = new JdbcStore(url, "", "", false);
        reopened.initialize();
        assertFalse(reopened.claim(player, day, new StreakRules(1), calendar));
        assertEquals(1, reopened.rewards(player).size());
        String id = reopened.rewards(player).getFirst().id();
        assertTrue(reopened.transition(id, "pending", "delivering"));
        assertFalse(reopened.transition(id, "pending", "delivering"));
        reopened.resetStreak(player);
        assertFalse(reopened.claim(player, day, new StreakRules(1), calendar));
        assertTrue(reopened.claim(player, day.plusDays(1), new StreakRules(1), calendar));
        assertEquals(1, reopened.state(player).streak());
    }
}
