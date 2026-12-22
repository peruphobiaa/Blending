package com.tuplugin.bleeding;

import com.tuplugin.bleeding.commands.BleedingCommand;
import com.tuplugin.bleeding.listeners.BleedingListener;
import com.tuplugin.bleeding.bleed.BleedManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * BleedingCraft - Sistema de sangrado para Paper 26.3
 *
 * Cuando un jugador recibe daño o baja de X corazones, empieza a "sangrar":
 *  - Se le aplica un post effect del resourcepack (ej: rppe:sangre1) configurable.
 *  - Se reproduce un sonido configurable.
 *  - Recibe un mensaje por chat y pierde corazones cada X segundos.
 *  - Para curar el sangrado hay que hacer click derecho con un papel (se consume).
 */
public final class BleedingPlugin extends JavaPlugin {

    private static BleedingPlugin instance;

    private ConfigManager configManager;
    private MessageManager messageManager;
    private BleedManager bleedManager;
    private com.tuplugin.bleeding.effects.PostEffectManager postEffectManager;

    @Override
    public void onEnable() {
        instance = this;

        // 1. Cargar configuracion (config.yml) y mensajes (messages.yml)
        this.configManager = new ConfigManager(this);
        this.messageManager = new MessageManager(this);

        // 2. Post effects del resourcepack (ej: rppe:sangre1)
        this.postEffectManager = new com.tuplugin.bleeding.effects.PostEffectManager(this);

        // 3. Manager que controla quien esta sangrando, tick de daño y efectos
        this.bleedManager = new BleedManager(this);

        // 4. Listeners (dano, click derecho con papel, logout/muerte)
        getServer().getPluginManager().registerEvents(new BleedingListener(this), this);

        // 5. Comandos
        PluginCommand cmd = getCommand("bleeding");
        if (cmd != null) {
            BleedingCommand executor = new BleedingCommand(this);
            cmd.setExecutor(executor);
            cmd.setTabCompleter(executor);
        }

        getLogger().info("¡BleedingCraft ha sido activado!");
        getLogger().info("Sistema de sangrado listo. Post effect nivel 1: "
                + configManager.getFullPostEffectName(1));
    }

    @Override
    public void onDisable() {
        if (bleedManager != null) {
            bleedManager.stopTask();
            bleedManager.clearAll();
        }
        getLogger().info("¡BleedingCraft ha sido desactivado!");
    }

    public static BleedingPlugin getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public MessageManager getMessageManager() {
        return messageManager;
    }

    public BleedManager getBleedManager() {
        return bleedManager;
    }

    public com.tuplugin.bleeding.effects.PostEffectManager getPostEffectManager() {
        return postEffectManager;
    }
}
