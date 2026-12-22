package com.tuplugin.bleeding.listeners;

import com.tuplugin.bleeding.BleedingPlugin;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Eventos del sistema de sangrado:
 *  - EntityDamageEvent  -> activacion / progresion
 *  - PlayerInteractEvent-> click derecho con papel para curar (consume el item)
 *  - PlayerDeathEvent   -> limpieza al morir
 *  - PlayerQuitEvent    -> limpieza al salir
 */
public class BleedingListener implements Listener {

    private final BleedingPlugin plugin;

    public BleedingListener(BleedingPlugin plugin) {
        this.plugin = plugin;
    }

    // ----------------------------------------------------------
    //  Recibir dano -> puede empezar a sangrar o subir de nivel
    // ----------------------------------------------------------
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        double finalDamage = event.getFinalDamage();
        if (finalDamage <= 0) return;

        // Si el golpe es letal no tiene sentido sangrar (muere igual)
        if (finalDamage >= player.getHealth()) return;

        plugin.getBleedManager().onDamage(player, finalDamage);
    }

    // ----------------------------------------------------------
    //  Click derecho con PAPEL -> cura el sangrado y consume el item
    // ----------------------------------------------------------
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != org.bukkit.event.block.Action.RIGHT_CLICK_AIR
                && event.getAction() != org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack hand = event.getItem();
        if (hand == null) return;

        Material curingMaterial = Material.matchMaterial(plugin.getConfigManager().getCuringMaterialName());
        if (curingMaterial == null) curingMaterial = Material.PAPER;
        if (hand.getType() != curingMaterial) return;

        if (!plugin.getBleedManager().isBleeding(player.getUniqueId())) {
            // No sangra -> mensaje configurable "no estas sangrando"
            player.sendMessage(plugin.getMessageManager().get("bleeding.not-bleeding"));
            return;
        }

        event.setCancelled(true); // evita colocar/interactuar con el bloque detras

        // Consumir el item (1 unidad o stack entero segun config)
        if (plugin.getConfigManager().isConsumeEntireStack()) {
            player.getInventory().setItemInMainHand(null);
        } else {
            hand.setAmount(hand.getAmount() - 1);
            if (hand.getAmount() <= 0) player.getInventory().setItemInMainHand(null);
        }

        // Curar: quita post effect + sonido + mensaje
        plugin.getBleedManager().cure(player);
    }

    // ----------------------------------------------------------
    //  Limpieza en muerte y logout
    // ----------------------------------------------------------
    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        if (!plugin.getConfigManager().isCureOnDeath()) return;
        Player victim = event.getEntity();
        plugin.getPostEffectManager().remove(victim);
        plugin.getBleedManager().forceRemove(victim.getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        if (!plugin.getConfigManager().isCureOnQuit()) return;
        plugin.getBleedManager().forceRemove(event.getPlayer().getUniqueId());
    }
}
