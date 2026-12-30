package com.skyblockexp.ezdaily;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import java.util.UUID;

/** EzEconomy exposes its default currency through Vault. */
final class EconomyBridge {
    static boolean deposit(UUID player, double amount) throws Exception {
        if (!Bukkit.getPluginManager().isPluginEnabled("Vault") ||
                !Bukkit.getPluginManager().isPluginEnabled("EzEconomy")) return false;
        Class<?> economy = Class.forName("net.milkbowl.vault.economy.Economy");
        var registration = Bukkit.getServicesManager().getRegistration(economy);
        if (registration == null) return false;
        Object provider = registration.getProvider();
        if (!economy.isInstance(provider)) return false;
        // Only use the provider supplied by EzEconomy.
        String providerClass = provider.getClass().getName();
        if (!providerClass.startsWith("com.skyblockexp.ezeconomy.")) return false;
        Object response = economy.getMethod("depositPlayer", OfflinePlayer.class, double.class)
                .invoke(provider, Bukkit.getOfflinePlayer(player), amount);
        return (boolean) response.getClass().getMethod("transactionSuccess").invoke(response);
    }
}
