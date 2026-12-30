package com.skyblockexp.ezdaily.core;

import java.util.*;

public record RewardCalendar(List<List<Reward>> days, Map<Integer, List<Reward>> milestones) {
    public RewardCalendar {
        if (days.size() != 7 || days.stream().anyMatch(List::isEmpty))
            throw new IllegalArgumentException("Exactly seven nonempty days required");
        days = days.stream().map(List::copyOf).toList();
        Map<Integer, List<Reward>> copy = new TreeMap<>();
        milestones.forEach((key, value) -> {
            if (key < 1) throw new IllegalArgumentException("Invalid milestone");
            copy.put(key, List.copyOf(value));
        });
        milestones = Map.copyOf(copy);
    }

    public int index(int streak) {
        if (streak < 1) throw new IllegalArgumentException("Invalid streak");
        return (streak - 1) % days.size();
    }

    public List<Reward> rewards(int streak) {
        List<Reward> result = new ArrayList<>(days.get(index(streak)));
        result.addAll(milestones.getOrDefault(streak, List.of()));
        return List.copyOf(result);
    }
}
