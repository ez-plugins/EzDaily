package com.skyblockexp.ezdaily;

import com.skyblockexp.ezdaily.config.Settings;
import com.skyblockexp.ezdaily.core.*;
import com.skyblockexp.ezdaily.storage.JdbcStore;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.Statistic;
import java.io.File;
import java.sql.SQLException;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.logging.Level;

public final class EzDailyPlugin extends JavaPlugin implements Listener, CommandExecutor {
    private final ExecutorService db = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "EzDaily-storage");
        t.setDaemon(true);
        return t;
    });
    private final Set<UUID> draining = ConcurrentHashMap.newKeySet();
    private volatile Settings settings;
    private volatile JdbcStore store;
    private volatile boolean stopping;

    @Override public void onEnable() {
        for (String file : List.of("config.yml", "rewards.yml", "menu.yml", "messages.yml", "storage.yml"))
            if (!new File(getDataFolder(), file).exists()) saveResource(file, false);
        try {
            settings = Settings.load(this);
            var storage = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(new File(getDataFolder(), "storage.yml"));
            String type = storage.getString("type", "sqlite").toLowerCase(Locale.ROOT);
            JdbcStore configured;
            if (type.equals("sqlite")) {
                configured = new JdbcStore("jdbc:sqlite:" + new File(getDataFolder(), "daily.db").getAbsolutePath(), "", "", false);
            } else if (type.equals("mysql")) {
                String url = "jdbc:mysql://" + storage.getString("mysql.host", "localhost") + ":" + storage.getInt("mysql.port", 3306)
                        + "/" + storage.getString("mysql.database", "ezdaily") + "?useSSL=" + storage.getBoolean("mysql.ssl", true)
                        + "&serverTimezone=UTC";
                configured = new JdbcStore(url, storage.getString("mysql.username", "root"), storage.getString("mysql.password", ""), true);
            } else throw new IllegalArgumentException("Unknown storage type " + type);
            db.execute(() -> {
                try { configured.initialize(); store = configured; getLogger().info("Daily storage ready."); }
                catch (SQLException e) {
                    getLogger().log(Level.SEVERE, "Storage initialization failed; disabling EzDaily", e);
                    ServerTasks.global(this, () -> Bukkit.getPluginManager().disablePlugin(this));
                }
            });
        } catch (RuntimeException e) {
            getLogger().log(Level.SEVERE, "Invalid configuration", e);
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        Bukkit.getPluginManager().registerEvents(this, this);
        Objects.requireNonNull(getCommand("daily")).setExecutor(this);
        Objects.requireNonNull(getCommand("ezdaily")).setExecutor(this);
        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) new DailyPlaceholders(this).register();
    }

    @Override public void onDisable() {
        stopping = true;
        db.shutdown();
    }

    private void async(Runnable action) {
        if (!stopping) {
            try { db.execute(action); }
            catch (RejectedExecutionException ignored) {}
        }
    }

    private String color(String s) { return ChatColor.translateAlternateColorCodes('&', s); }
    private void tell(CommandSender sender, String key) {
        Settings s = settings;
        sender.sendMessage(color(s.message("prefix") + s.message(key)));
    }
    private void fail(Exception e) { getLogger().log(Level.WARNING, "Daily operation failed", e); }
    private void onPlayer(Player player, Runnable action) {
        if (!stopping) ServerTasks.entity(this, player, () -> { if (player.isOnline()) action.run(); }, () -> {});
    }
    private boolean ready(CommandSender sender) {
        if (store != null) return true;
        tell(sender, "error");
        return false;
    }

    private record MenuHolder() implements InventoryHolder {
        @Override public Inventory getInventory() { return null; }
    }

    private void open(Player player) {
        if (!ready(player)) return;
        Settings s = settings;
        async(() -> {
            try {
                PlayerState state = store.state(player.getUniqueId());
                LocalDate today = s.boundary().day(Instant.now());
                boolean claimed = state.lastDay() != null && !today.isAfter(state.lastDay());
                int next = claimed ? Math.max(1, state.streak()) : s.rules().next(state.lastDay(), state.streak(), today);
                if (state.streak() == 0) next = 1;
                int streak = next;
                onPlayer(player, () -> {
                    Inventory inv = Bukkit.createInventory(new MenuHolder(), s.size(), color(s.title()));
                    for (int i = 0; i < 7; i++) {
                        Material icon = i == s.calendar().index(streak) ? Material.GOLD_BLOCK : Material.CHEST;
                        List<String> lore = new ArrayList<>();
                        for (Reward reward : s.calendar().days().get(i)) lore.add("&7" + reward.value() + " x" + reward.amount());
                        inv.setItem(s.daySlots().get(i), icon(icon, s.message("day").replace("{day}", "" + (i + 1)), lore));
                    }
                    inv.setItem(s.claimSlot(), icon(s.claimMaterial(), s.message(claimed ? "status" : "ready"),
                            List.of(s.message("streak").replace("{streak}", "" + state.streak()))));
                    player.openInventory(inv);
                });
            } catch (Exception e) { fail(e); onPlayer(player, () -> tell(player, "error")); }
        });
    }

    private ItemStack icon(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(color(name));
        meta.setLore(lore.stream().map(this::color).toList());
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler public void click(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof MenuHolder)) return;
        e.setCancelled(true);
        if (e.getWhoClicked() instanceof Player p && e.getRawSlot() == settings.claimSlot() && e.isLeftClick()) {
            p.closeInventory();
            claim(p);
        }
    }
    @EventHandler public void drag(InventoryDragEvent e) {
        if (e.getView().getTopInventory().getHolder() instanceof MenuHolder) e.setCancelled(true);
    }

    private void claim(Player player) {
        if (!player.hasPermission("ezdaily.use") || !ready(player)) return;
        Settings s = settings;
        UUID id = player.getUniqueId();
        int minutes = player.getStatistic(Statistic.PLAY_ONE_MINUTE) / 1200;
        Instant now = Instant.now();
        async(() -> {
            try {
                if (store.state(id).lastDay() == null && minutes < s.minimumMinutes()) {
                    onPlayer(player, () -> tell(player, "playtime"));
                    return;
                }
                boolean claimed = new ClaimService(s.boundary(), s.rules(), s.calendar(), store).claim(id, now);
                placeholderCache.put(id, store.state(id));
                onPlayer(player, () -> tell(player, claimed ? "claimed" : "already"));
                drain(player);
            } catch (Exception e) { fail(e); onPlayer(player, () -> tell(player, "error")); }
        });
    }

    @EventHandler public void join(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        if (store == null) return;
        Settings s = settings;
        boolean canUse = player.hasPermission("ezdaily.use");
        async(() -> {
            try {
                var state = store.state(player.getUniqueId());
                placeholderCache.put(player.getUniqueId(), state);
                if (s.reminder() && canUse &&
                        (state.lastDay() == null || s.boundary().day(Instant.now()).isAfter(state.lastDay())))
                    onPlayer(player, () -> tell(player, "reminder"));
                drain(player);
            } catch (Exception ex) { fail(ex); }
        });
    }

    private void drain(Player player) {
        UUID id = player.getUniqueId();
        if (!draining.add(id)) return;
        deliverNext(player);
    }

    private void deliverNext(Player player) {
        UUID id = player.getUniqueId();
        try {
            if (!player.isOnline()) { draining.remove(id); return; }
            var entries = store.rewards(id);
            JdbcStore.Entry entry = entries.stream().filter(r -> r.status().equals("pending")).findFirst().orElse(null);
            if (entry == null) { draining.remove(id); return; }
            if (!store.transition(entry.id(), "pending", "delivering")) { deliverNext(player); return; }
            Runnable retired = () -> async(() -> finish(entry, player, false, false));
            Runnable delivery = () -> {
                if (!player.isOnline()) { retired.run(); return; }
                try {
                    boolean success = switch (entry.reward().type()) {
                        case ITEM -> giveItem(player, entry.reward());
                        case COMMAND -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), entry.reward().value()
                                .replace("{player}", player.getName()).replace("{uuid}", id.toString()));
                        case MONEY -> EconomyBridge.deposit(id, entry.reward().amount());
                    };
                    async(() -> finish(entry, player, success, false));
                } catch (Exception ex) {
                    fail(ex);
                    async(() -> finish(entry, player, false, true));
                }
            };
            if (entry.reward().type() == Reward.Type.ITEM) ServerTasks.entity(this, player, delivery, retired);
            else ServerTasks.global(this, delivery);
        } catch (Exception e) { fail(e); draining.remove(id); }
    }

    private void finish(JdbcStore.Entry entry, Player player, boolean success, boolean uncertain) {
        try {
            if (uncertain) {
                getLogger().warning("Reward " + entry.id() + " needs admin review.");
                draining.remove(player.getUniqueId());
                return;
            }
            store.transition(entry.id(), "delivering", success ? "done" : "pending");
            if (success) deliverNext(player);
            else {
                draining.remove(player.getUniqueId());
                onPlayer(player, () -> tell(player, "pending"));
            }
        } catch (Exception e) { fail(e); draining.remove(player.getUniqueId()); }
    }

    private boolean giveItem(Player player, Reward reward) {
        ItemStack template = new ItemStack(Objects.requireNonNull(Material.matchMaterial(reward.value())));
        int remaining = (int) reward.amount();
        int capacity = 0;
        for (ItemStack stack : player.getInventory().getStorageContents()) {
            if (stack == null || stack.getType().isAir()) capacity += template.getMaxStackSize();
            else if (stack.isSimilar(template)) capacity += Math.max(0, stack.getMaxStackSize() - stack.getAmount());
        }
        if (capacity < remaining) return false;
        while (remaining > 0) {
            int amount = Math.min(remaining, template.getMaxStackSize());
            ItemStack stack = template.clone();
            stack.setAmount(amount);
            if (!player.getInventory().addItem(stack).isEmpty()) throw new IllegalStateException("Inventory changed during delivery");
            remaining -= amount;
        }
        return true;
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("daily")) {
            if (sender instanceof Player p) open(p);
            else sender.sendMessage("Players only.");
            return true;
        }
        if (!sender.hasPermission("ezdaily.admin") || !ready(sender)) return true;
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            try { settings = Settings.load(this); tell(sender, "reloaded"); }
            catch (RuntimeException e) { fail(e); tell(sender, "error"); }
            return true;
        }
        try {
            if (args.length == 2 && args[0].equalsIgnoreCase("reset")) {
                UUID id = UUID.fromString(args[1]);
                async(() -> {
                    try { store.resetStreak(id); placeholderCache.put(id, store.state(id)); reply(sender, settings.message("reset")); }
                    catch (Exception e) { fail(e); reply(sender, settings.message("error")); }
                });
            } else if (args.length == 2 && args[0].equalsIgnoreCase("rewards")) {
                UUID id = UUID.fromString(args[1]);
                async(() -> {
                    try { reply(sender, store.rewards(id).toString()); }
                    catch (Exception e) { fail(e); reply(sender, settings.message("error")); }
                });
            } else if (args.length == 3 && args[0].equalsIgnoreCase("resolve") &&
                    Set.of("pending", "done").contains(args[2])) {
                UUID.fromString(args[1]);
                async(() -> {
                    try { reply(sender, store.transition(args[1], "delivering", args[2]) ? "Resolved." : "No matching delivering reward."); }
                    catch (Exception e) { fail(e); reply(sender, settings.message("error")); }
                });
            } else sender.sendMessage("/ezdaily <reload|reset UUID|rewards UUID|resolve REWARD-UUID pending|done>");
        } catch (IllegalArgumentException e) { sender.sendMessage("Invalid UUID."); }
        return true;
    }

    private void reply(CommandSender sender, String message) {
        if (sender instanceof Player p) onPlayer(p, () -> p.sendMessage(color(message)));
        else if (!stopping) ServerTasks.global(this, () -> sender.sendMessage(color(message)));
    }

    public void placeholder(Player player, java.util.function.Consumer<PlayerState> callback) {
        // Placeholder requests must never block a server thread.
        callback.accept(placeholderCache.getOrDefault(player.getUniqueId(), PlayerState.EMPTY));
    }
    @EventHandler public void quit(PlayerQuitEvent e) { placeholderCache.remove(e.getPlayer().getUniqueId()); }
    private final Map<UUID,PlayerState> placeholderCache = new ConcurrentHashMap<>();
    public Settings settings() { return settings; }
}
