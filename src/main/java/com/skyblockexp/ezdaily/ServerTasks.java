package com.skyblockexp.ezdaily;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.java.JavaPlugin;

final class ServerTasks {
    private static final boolean FOLIA;
    static {
        boolean found;
        try { Class.forName("io.papermc.paper.threadedregions.RegionizedServer"); found = true; }
        catch (ClassNotFoundException e) { found = false; }
        FOLIA = found;
    }
    static void entity(JavaPlugin plugin, Entity entity, Runnable action, Runnable retired) {
        if (FOLIA) {
            if (entity.getScheduler().run(plugin, t -> action.run(), retired) == null) retired.run();
        } else Bukkit.getScheduler().runTask(plugin, action);
    }
    static void global(JavaPlugin plugin, Runnable action) {
        if (FOLIA) Bukkit.getGlobalRegionScheduler().run(plugin, t -> action.run());
        else Bukkit.getScheduler().runTask(plugin, action);
    }
}
