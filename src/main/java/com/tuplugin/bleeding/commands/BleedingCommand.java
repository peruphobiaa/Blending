package com.tuplugin.bleeding.commands;

import com.tuplugin.bleeding.BleedingPlugin;
import com.tuplugin.bleeding.bleed.BleedState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;

/**
 * /bleeding | /bleed
 *   help            -> informacion (mensajes configurables)
 *   status          -> tu estado de sangrado
 *   start [nivel]   -> forzar sangrado (admin)
 *   stop [jugador]  -> curar sangrado (admin)
 *   reload          -> recarga config.yml + messages.yml (admin)
 */
public class BleedingCommand implements CommandExecutor, TabCompleter {

    private final BleedingPlugin plugin;

    public BleedingCommand(BleedingPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String sub = args.length > 0 ? args[0].toLowerCase(Locale.ROOT) : "help";

        switch (sub) {
            case "help" -> {
                sender.sendMessage(plugin.getMessageManager().get("commands.help.header",
                        "{prefix}", plugin.getMessageManager().getPlain("general.prefix")));
                sender.sendMessage(plugin.getMessageManager().get("commands.help.status"));
                if (sender.hasPermission("bleeding.admin")) {
                    sender.sendMessage(plugin.getMessageManager().get("commands.help.start"));
                    sender.sendMessage(plugin.getMessageManager().get("commands.help.stop"));
                    sender.sendMessage(plugin.getMessageManager().get("commands.help.reload"));
                }
            }
            case "status" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(plugin.getMessageManager().get("general.only-players"));
                    return true;
                }
                BleedState st = plugin.getBleedManager().getState(player.getUniqueId());
                if (st != null) {
                    player.sendMessage(plugin.getMessageManager().get("commands.status.active",
                            "{level}", String.valueOf(st.getLevel()),
                            "{effect}", plugin.getConfigManager().getFullPostEffectName(st.getLevel()),
                            "{damage}", String.format("%.1f", st.getAccumulatedDamage())));
                } else {
                    player.sendMessage(plugin.getMessageManager().get("commands.status.not-active"));
                }
            }
            case "start" -> {
                if (!sender.hasPermission("bleeding.admin")) {
                    sender.sendMessage(plugin.getMessageManager().get("general.no-permission"));
                    return true;
                }
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(plugin.getMessageManager().get("general.only-players"));
                    return true;
                }
                int level = 1;
                if (args.length > 1) {
                    try { level = Integer.parseInt(args[1]); } catch (NumberFormatException ignored) { }
                }
                level = Math.max(1, Math.min(level, plugin.getConfigManager().getMaxLevel()));
                // Forzar: dano simulado suficiente para el nivel pedido
                double fakeDamage = level * plugin.getConfigManager().getDamagePerLevel();
                player.setHealth(Math.max(2.0, player.getHealth() - 2.0)); // medio golpe visual
                plugin.getBleedManager().onDamage(player, fakeDamage);
                sender.sendMessage(plugin.getMessageManager().get("commands.force-started",
                        "{player}", player.getName(), "{level}", String.valueOf(level)));
            }
            case "stop" -> {
                if (!sender.hasPermission("bleeding.admin")) {
                    sender.sendMessage(plugin.getMessageManager().get("general.no-permission"));
                    return true;
                }
                Player target;
                if (args.length > 1) {
                    target = plugin.getServer().getPlayer(args[1]);
                    if (target == null) {
                        sender.sendMessage(plugin.getMessageManager().get("commands.player-not-found",
                                "{player}", args[1]));
                        return true;
                    }
                } else if (sender instanceof Player p) {
                    target = p;
                } else {
                    sender.sendMessage(plugin.getMessageManager().get("general.only-players"));
                    return true;
                }
                if (!plugin.getBleedManager().isBleeding(target.getUniqueId())) {
                    sender.sendMessage(plugin.getMessageManager().get("commands.not-bleeding",
                            "{player}", target.getName()));
                    return true;
                }
                plugin.getBleedManager().cure(target);
                sender.sendMessage(plugin.getMessageManager().get("commands.force-stopped",
                        "{player}", target.getName()));
            }
            case "reload" -> {
                if (!sender.hasPermission("bleeding.admin")) {
                    sender.sendMessage(plugin.getMessageManager().get("general.no-permission"));
                    return true;
                }
                plugin.getConfigManager().reload();
                plugin.getMessageManager().reload();
                sender.sendMessage(plugin.getMessageManager().get("general.reloaded"));
            }
            default -> sender.sendMessage(plugin.getMessageManager().get("commands.unknown",
                    "{label}", label, "{sub}", sub));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> subs = new java.util.ArrayList<>(List.of("help", "status"));
            if (sender.hasPermission("bleeding.admin")) {
                subs.addAll(List.of("start", "stop", "reload"));
            }
            return filter(subs, args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("stop")) {
            return plugin.getServer().getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(n -> n.toLowerCase(Locale.ROOT).startsWith(args[1].toLowerCase(Locale.ROOT)))
                    .toList();
        }
        return List.of();
    }

    private List<String> filter(List<String> options, String token) {
        return options.stream()
                .filter(o -> o.startsWith(token.toLowerCase(Locale.ROOT)))
                .toList();
    }
}
