package com.skyblockexp.ezdaily;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import java.time.Instant;

public final class DailyPlaceholders extends PlaceholderExpansion {
    private final EzDailyPlugin plugin;
    public DailyPlaceholders(EzDailyPlugin plugin) { this.plugin = plugin; }
    @Override public String getIdentifier() { return "ezdaily"; }
    @Override public String getAuthor() { return "EzPlugins"; }
    @Override public String getVersion() { return plugin.getPluginMeta().getVersion(); }
    @Override public boolean persist() { return true; }
    @Override public String onPlaceholderRequest(Player player, String params) {
        if (player == null) return "";
        String[] result = {""};
        plugin.placeholder(player, state -> {
            if (params.equalsIgnoreCase("streak")) result[0] = "" + state.streak();
            else if (params.equalsIgnoreCase("ready")) result[0] = "" + (state.lastDay() == null ||
                    plugin.settings().boundary().day(Instant.now()).isAfter(state.lastDay()));
            else if (params.equalsIgnoreCase("day")) result[0] = "" + (state.streak() == 0 ? 1 :
                    plugin.settings().calendar().index(state.streak()) + 1);
            else result[0] = null;
        });
        return result[0];
    }
}
