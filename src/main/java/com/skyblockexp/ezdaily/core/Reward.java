package com.skyblockexp.ezdaily.core;

public record Reward(Type type, String value, double amount) {
    public enum Type { ITEM, COMMAND, MONEY }
    public Reward {
        if (type == null || value == null || value.isBlank() || !Double.isFinite(amount) || amount <= 0)
            throw new IllegalArgumentException("Invalid reward");
        if (type == Type.ITEM && (amount != Math.rint(amount) || amount > 2304))
            throw new IllegalArgumentException("Invalid item count");
    }
}
