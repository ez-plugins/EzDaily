package com.skyblockexp.ezdaily.config;

import com.skyblockexp.ezdaily.core.*;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import java.io.File;
import java.time.*;
import java.util.*;

public record Settings(DayBoundary boundary, StreakRules rules, RewardCalendar calendar,
                       int minimumMinutes, boolean reminder, String title, int size,
                       List<Integer> daySlots, int claimSlot, Material claimMaterial,
                       Map<String,String> messages) {
    public static Settings load(JavaPlugin plugin) {
        var config = yaml(plugin, "config.yml");
        var rewards = yaml(plugin, "rewards.yml");
        var menu = yaml(plugin, "menu.yml");
        var msg = yaml(plugin, "messages.yml");
        var boundary = new DayBoundary(ZoneId.of(config.getString("zone", "UTC")),
                LocalTime.parse(config.getString("reset-time", "00:00")));
        var rules = new StreakRules(config.getInt("grace-days", 1));
        List<List<Reward>> days = new ArrayList<>();
        for (int i = 1; i <= 7; i++) days.add(parse(rewards.getMapList("days." + i)));
        Map<Integer,List<Reward>> milestones = new HashMap<>();
        var section = rewards.getConfigurationSection("milestones");
        if (section != null) for (String key : section.getKeys(false))
            milestones.put(Integer.parseInt(key), parse(section.getMapList(key)));
        int size = menu.getInt("size", 27);
        if (size < 9 || size > 54 || size % 9 != 0) throw new IllegalArgumentException("Invalid menu size");
        List<Integer> slots = menu.getIntegerList("day-slots");
        int claim = menu.getInt("claim-slot", 22);
        Set<Integer> used = new HashSet<>(slots);
        if (slots.size() != 7 || used.size() != 7 || !used.add(claim) ||
                used.stream().anyMatch(i -> i < 0 || i >= size))
            throw new IllegalArgumentException("Invalid menu slots");
        Material material = Material.matchMaterial(menu.getString("claim-material", "CHEST"));
        if (material == null || !material.isItem() || material.isAir()) throw new IllegalArgumentException("Invalid claim material");
        Map<String,String> messages = new HashMap<>();
        for (String key : msg.getKeys(false)) messages.put(key, msg.getString(key, key));
        return new Settings(boundary, rules, new RewardCalendar(days, milestones),
                Math.max(0, config.getInt("minimum-playtime-minutes", 0)), config.getBoolean("join-reminder", true),
                menu.getString("title", "Daily rewards"), size, List.copyOf(slots), claim, material, Map.copyOf(messages));
    }

    private static YamlConfiguration yaml(JavaPlugin plugin, String name) {
        File file = new File(plugin.getDataFolder(), name);
        try {
            var yaml = new YamlConfiguration();
            yaml.load(file);
            return yaml;
        } catch (Exception e) { throw new IllegalArgumentException("Cannot read " + name, e); }
    }

    private static List<Reward> parse(List<Map<?,?>> values) {
        List<Reward> result = new ArrayList<>();
        for (Map<?,?> row : values) {
            var type = Reward.Type.valueOf(String.valueOf(row.get("type")).toUpperCase(Locale.ROOT));
            String value = String.valueOf(row.get("value"));
            double amount = Double.parseDouble(String.valueOf(row.containsKey("amount") ? row.get("amount") : 1));
            if (type == Reward.Type.ITEM) {
                Material m = Material.matchMaterial(value);
                if (m == null || !m.isItem() || m.isAir()) throw new IllegalArgumentException("Invalid item: " + value);
                value = m.name();
            }
            result.add(new Reward(type, value, amount));
        }
        return result;
    }

    public String message(String key) { return messages.getOrDefault(key, key); }
}
