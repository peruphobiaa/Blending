package com.tuplugin.bleeding.effects;

import com.tuplugin.bleeding.BleedingPlugin;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.Player;

/**
 * Wrapper para aplicar/quitar post effects del resourcepack al cliente.
 *
 * En Paper 26.3 (Minecraft 1.21.9+) existe Player#stopSound / renderHook, pero la via
 * mas compatible es enviar un plugin message custom que el mod del resourcepack escucha,
 * con fallback por si el cliente no tiene el pack: simplemente no pasa nada visual.
 *
 * El nombre del post effect (ej: "rppe:sangre1") se resuelve desde config.yml.
 */
public class PostEffectManager {

    private final BleedingPlugin plugin;

    public PostEffectManager(BleedingPlugin plugin) {
        this.plugin = plugin;
    }

    /** Aplica el post effect correspondiente al nivel dado al jugador. */
    public void apply(Player player, int level) {
        String effectId = plugin.getConfigManager().getFullPostEffectName(level);
        send(player, "apply", effectId);
    }

    /** Quita el post effect actual del jugador (vuelve a minecraft:blank). */
    public void remove(Player player) {
        String current = plugin.getBleedManager().getEffectId(player.getUniqueId());
        send(player, "remove", current != null ? current : "minecraft:blank");
    }

    /**
     * Envio del post effect al cliente. Se usan dos vias:
     *
     *  1) API nativa de Paper 1.21.9+/26.x: Player#addCustomEffect / removeCustomEffect
     *     con un CustomEffect cuyo id apunta al post effect del resourcepack
     *     (assets/<namespace>/post_effect/<nombre>.json). Se llama por reflexion para
     *     poder compilar tambien contra versiones de API mas antiguas.
     *
     *  2) Plugin message "bleedingcraft:post_effect" como respaldo, por si el equipo
     *     usa un mod/pack propio que escuche ese canal.
     */
    private void send(Player player, String action, String effectId) {
        // --- Via 1: API nativa de Paper (reflexion defensiva) ---
        try {
            if (action.equals("apply")) {
                // CustomEffect.customEffect(Key id, float ticksFaded)
                Class<?> ceClass = Class.forName("io.papermc.paper.entity.CustomEffect");
                java.lang.reflect.Method of = ceClass.getMethod("customEffect", Key.class, float.class);
                Object effect = of.invoke(null, Key.key(effectId), 10.0f);
                // Player#addCustomEffect(CustomEffect<?,?>)
                java.lang.reflect.Method add = player.getClass().getMethod("addCustomEffect", ceClass);
                add.invoke(player, effect);
            } else {
                // Player#removeCustomEffect(Key)
                java.lang.reflect.Method rem = player.getClass()
                        .getMethod("removeCustomEffect", Key.class);
                rem.invoke(player, Key.key(effectId));
            }
        } catch (Throwable ignored) {
            // La API de CustomEffect no existe en este build: probamos la via 2.
        }

        // --- Via 2: plugin message para packs/mods custom ---
        try {
            Key channel = Key.key("bleedingcraft", "post_effect");
            byte[] payload = (action + "|" + effectId).getBytes(java.nio.charset.StandardCharsets.UTF_8);
            player.sendPluginMessage(plugin, channel.toString(), payload);
        } catch (Exception ignored) {
            // Cliente sin el canal registrado: simplemente no recibe nada extra.
        }
    }
}
