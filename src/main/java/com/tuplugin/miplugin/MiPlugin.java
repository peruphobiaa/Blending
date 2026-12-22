package com.tuplugin.miplugin;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public final class MiPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        // Plugin activado
        getLogger().info("¡MiPlugin ha sido activado!");
        getLogger().info("Versión: " + getDescription().getVersion());
        getLogger().info("Corriendo en Minecraft 26.3");
    }

    @Override
    public void onDisable() {
        // Plugin desactivado
        getLogger().info("¡MiPlugin ha sido desactivado!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("miplugin")) {
            if (sender instanceof Player player) {
                player.sendMessage(
                    Component.text("¡Hola ")
                        .append(Component.text(player.getName()).color(NamedTextColor.GOLD))
                        .append(Component.text("! El plugin funciona correctamente."))
                        .color(NamedTextColor.GREEN)
                );
            } else {
                sender.sendMessage(
                    Component.text("¡El plugin funciona correctamente!")
                        .color(NamedTextColor.GREEN)
                );
            }
            return true;
        }
        return false;
    }
}
