package com.skyblockexp.ezdaily.storage;

import com.skyblockexp.ezdaily.core.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public final class JdbcStore implements ClaimStore {
    private final String url, user, password;
    private final boolean mysql;

    public JdbcStore(String url, String user, String password, boolean mysql) {
        this.url = url;
        this.user = user;
        this.password = password;
        this.mysql = mysql;
    }

    private Connection connect() throws SQLException {
        Connection c = mysql ? DriverManager.getConnection(url, user, password) : DriverManager.getConnection(url);
        if (!mysql) {
            try (Statement s = c.createStatement()) { s.execute("PRAGMA busy_timeout=10000"); }
        }
        return c;
    }

    public void initialize() throws SQLException {
        try { Class.forName(mysql ? "com.mysql.cj.jdbc.Driver" : "org.sqlite.JDBC"); }
        catch (ClassNotFoundException e) { throw new SQLException("Missing JDBC driver", e); }
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS daily_players (id VARCHAR(36) PRIMARY KEY, last_day VARCHAR(10), streak INTEGER NOT NULL)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS daily_rewards (id VARCHAR(36) PRIMARY KEY, player_id VARCHAR(36) NOT NULL, claim_day VARCHAR(10) NOT NULL, kind VARCHAR(16) NOT NULL, value_text TEXT NOT NULL, amount DOUBLE NOT NULL, status VARCHAR(16) NOT NULL)");
        }
    }

    private PlayerState read(Connection c, UUID player, boolean lock) throws SQLException {
        String sql = "SELECT last_day, streak FROM daily_players WHERE id=?" + (lock && mysql ? " FOR UPDATE" : "");
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, player.toString());
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) return PlayerState.EMPTY;
                String day = r.getString(1);
                return new PlayerState(day == null ? null : LocalDate.parse(day), r.getInt(2));
            }
        }
    }

    public PlayerState state(UUID player) throws SQLException {
        try (Connection c = connect()) { return read(c, player, false); }
    }

    public boolean claim(UUID player, LocalDate day, StreakRules rules, RewardCalendar calendar) throws SQLException {
        try (Connection c = connect()) {
            c.setAutoCommit(false);
            try {
                // The first write obtains the SQLite writer lock or the MySQL row lock.
                String insert = mysql ? "INSERT" : "INSERT OR IGNORE";
                try (PreparedStatement p = c.prepareStatement(insert + " INTO daily_players (id,last_day,streak) VALUES (?,NULL,0)" + (mysql ? " ON DUPLICATE KEY UPDATE id=id" : ""))) {
                    p.setString(1, player.toString());
                    p.executeUpdate();
                }
                PlayerState old = read(c, player, true);
                if (old.lastDay() != null && !day.isAfter(old.lastDay())) {
                    c.rollback();
                    return false;
                }
                int streak = old.streak() == 0 ? 1 : rules.next(old.lastDay(), old.streak(), day);
                try (PreparedStatement p = c.prepareStatement("UPDATE daily_players SET last_day=?,streak=? WHERE id=?")) {
                    p.setString(1, day.toString());
                    p.setInt(2, streak);
                    p.setString(3, player.toString());
                    p.executeUpdate();
                }
                try (PreparedStatement p = c.prepareStatement("INSERT INTO daily_rewards (id,player_id,claim_day,kind,value_text,amount,status) VALUES (?,?,?,?,?,?,?)")) {
                    for (Reward reward : calendar.rewards(streak)) {
                        p.setString(1, UUID.randomUUID().toString());
                        p.setString(2, player.toString());
                        p.setString(3, day.toString());
                        p.setString(4, reward.type().name());
                        p.setString(5, reward.value());
                        p.setDouble(6, reward.amount());
                        p.setString(7, "pending");
                        p.addBatch();
                    }
                    p.executeBatch();
                }
                c.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public record Entry(String id, Reward reward, String status) {}

    public List<Entry> rewards(UUID player) throws SQLException {
        List<Entry> entries = new ArrayList<>();
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement(
                "SELECT id,kind,value_text,amount,status FROM daily_rewards WHERE player_id=? AND status <> 'done' ORDER BY claim_day,id")) {
            p.setString(1, player.toString());
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) entries.add(new Entry(r.getString(1),
                        new Reward(Reward.Type.valueOf(r.getString(2)), r.getString(3), r.getDouble(4)), r.getString(5)));
            }
        }
        return entries;
    }

    public boolean transition(String id, String from, String to) throws SQLException {
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement(
                "UPDATE daily_rewards SET status=? WHERE id=? AND status=?")) {
            p.setString(1, to);
            p.setString(2, id);
            p.setString(3, from);
            return p.executeUpdate() == 1;
        }
    }

    public void resetStreak(UUID player) throws SQLException {
        // Preserve the last claim day so an administrative reset cannot allow a second claim.
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement("UPDATE daily_players SET streak=0 WHERE id=?")) {
            p.setString(1, player.toString());
            p.executeUpdate();
        }
    }
}
