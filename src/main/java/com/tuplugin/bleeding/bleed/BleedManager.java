package com.tuplugin.bleeding.bleed;

import com.tuplugin.bleeding.BleedingPlugin;
import net.kyori.adventure.sound.Sound;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Corazon del sistema: lleva el estado de quien sangra, aplica/quita
 * post effects + sonidos, y corre el task que hace perder corazones.
 */
public class BleedManager {

    private final BleedingPlugin plugin;
    private final Map<UUID, BleedState> bleeding = new HashMap<>();
    private BukkitTask task;

    public BleedManager(BleedingPlugin plugin) {
        this.plugin = plugin;
        startTask();
    }

    // ==========================================================
    //  Activacion por DANO (acumulado)
    // ==========================================================

    /**
     * Llamado cuando un jugador recibe dano. Devuelve true si ahora esta sangrando.
     * El modo de activacion (DAMAGE / HEARTS / BOTH) es configurable.
     */
    public boolean onDamage(Player player, double finalDamage) {
        ConfigSnapshot s = snapshot(player);
        BleedState state = bleeding.get(player.getUniqueId());

        // Ya sangrando -> acumular dano para subir de nivel
        if (state != null) {
            state.addDamage(finalDamage);
            state.touch();
            int newLevel = calcLevel(state.getAccumulatedDamage(), s);
            if (newLevel > state.getLevel()) {
                state.setLevel(newLevel);
                applyEffectAndSound(player, newLevel, false);
            }
            return true;
        }

        // No sangrando -> comprobar condiciones de activacion
        boolean byDamage = finalDamage >= s.damageThreshold;
        boolean byHearts = (player.getHealth() / 2.0) <= s.heartsThreshold;

        boolean shouldBleed = switch (s.mode) {
            case "DAMAGE" -> byDamage;
            case "HEARTS" -> byHearts;
            default -> byDamage || byHearts; // BOTH
        };

        if (shouldBleed) {
            int level = calcLevel(finalDamage, s);
            BleedState newState = new BleedState(player.getUniqueId(), level, finalDamage);
            bleeding.put(player.getUniqueId(), newState);
            applyEffectAndSound(player, level, true);
            return true;
        }
        return false;
    }

    private int calcLevel(double accumulatedDamage, ConfigSnapshot s) {
        int level = (int) Math.floor(accumulatedDamage / s.damagePerLevel);
        return Math.max(1, Math.min(level, s.maxLevel));
    }

    // ==========================================================
    //  Efectos + sonido + mensaje
    // ==========================================================

    private void applyEffectAndSound(Player player, int level, boolean firstTime) {
        String effectId = plugin.getConfigManager().getFullPostEffectName(level);
        BleedState st = bleeding.get(player.getUniqueId());
        if (st != null) st.setCurrentEffect(effectId);

        // Post effect del resourcepack (ej: rppe:sangre1)
        plugin.getPostEffectManager().apply(player, level);

        // Sonido de activacion / empeoramiento (configurable en config.yml)
        String soundName = firstTime
                ? plugin.getConfigManager().getSoundStartName()
                : plugin.getConfigManager().getSoundLevelUpName();
        float vol = firstTime
                ? plugin.getConfigManager().getSoundStartVolume()
                : plugin.getConfigManager().getSoundLevelUpVolume();
        float pitch = firstTime
                ? plugin.getConfigManager().getSoundStartPitch()
                : plugin.getConfigManager().getSoundLevelUpPitch();
        playConfiguredSound(player, soundName, vol, pitch);

        // Mensaje por chat (todo configurable en messages.yml)
        if (firstTime) {
            player.sendMessage(plugin.getMessageManager().get("bleeding.started",
                    "{level}", String.valueOf(level),
                    "{effect}", effectId));
        } else {
            player.sendMessage(plugin.getMessageManager().get("bleeding.worsened",
                    "{level}", String.valueOf(level),
                    "{effect}", effectId));
        }
    }

    public void playConfiguredSound(Player player, String name, float volume, float pitch) {
        if (name == null || name.isBlank()) return;

        // 1) Formato namespace:id vanilla (ej: "entity.player.hurt", "rppe:sangre_loop")
        if (name.contains(":")) {
            org.bukkit.NamespacedKey key = org.bukkit.NamespacedKey.fromString(name.toLowerCase(Locale.ROOT));
            if (key != null) {
                try {
                    Sound sound = Sound.sound()
                            .type(net.kyori.adventure.key.Key.key(key.getNamespace(), key.getKey()))
                            .source(Sound.Source.PLAYER)
                            .volume(volume)
                            .pitch(pitch)
                            .build();
                    player.playSound(sound);
                    return;
                } catch (Exception ignored) { }
            }
        }

        // 2) Enum de Bukkit (ej: "ENTITY_PLAYER_HURT")
        try {
            org.bukkit.Sound bukkitSound = org.bukkit.Sound.valueOf(name.toUpperCase(Locale.ROOT).replace('.', '_'));
            player.playSound(player.getLocation(), bukkitSound, (float) volume, (float) pitch);
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Sonido desconocido en config: " + name);
        }
    }

    // ==========================================================
    //  Task: perdida de corazones cada X segundos
    // ==========================================================

    private void startTask() {
        long interval = plugin.getConfigManager().getIntervalSeconds() * 20L;
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, interval, interval);
    }

    public void stopTask() {
        if (task != null) task.cancel();
    }

    private void tick() {
        if (bleeding.isEmpty()) return;

        double heartLoss = plugin.getConfigManager().getHeartLoss();
        double damage = heartLoss * 2.0; // minecraft: 1 corazon = 2 de dano
        boolean lethal = plugin.getConfigManager().isLethal();
        double minHealth = plugin.getConfigManager().getMinHealthHearts() * 2.0;

        for (BleedState state : new HashMap<>(bleeding).values()) {
            Player player = plugin.getServer().getPlayer(state.getPlayerId());
            if (player == null || !player.isOnline()) {
                if (plugin.getConfigManager().isCureOnQuit()) {
                    bleeding.remove(state.getPlayerId());
                }
                continue;
            }

            // Sonido en cada tick de sangrado
            playConfiguredSound(player,
                    plugin.getConfigManager().getSoundTickName(),
                    plugin.getConfigManager().getSoundTickVolume(),
                    plugin.getConfigManager().getSoundTickPitch());

            double newHealth = player.getHealth() - damage;
            if (!lethal && newHealth < minHealth) {
                newHealth = minHealth; // no mata, deja con medio corazon
                // Aviso opcional de "ya no puedes bajar mas"
                player.sendMessage(plugin.getMessageManager().get("bleeding.critical"));
            }
            player.setHealth(Math.max(0.5, newHealth));

            // Mensaje periodico de sangrado activo
            player.sendMessage(plugin.getMessageManager().get("bleeding.tick",
                    "{hearts}", trim(heartLoss),
                    "{level}", String.valueOf(state.getLevel())));
        }
    }

    private String trim(double v) {
        return (v == Math.floor(v)) ? String.valueOf((long) v) : String.valueOf(v);
    }

    // ==========================================================
    //  Curacion (click derecho con papel) / queries
    // ==========================================================

    public boolean isBleeding(UUID id) {
        return bleeding.containsKey(id);
    }

    public BleedState getState(UUID id) {
        return bleeding.get(id);
    }

    public String getEffectId(UUID id) {
        BleedState s = bleeding.get(id);
        return s != null ? s.getCurrentEffect() : null;
    }

    /** Cura el sangrado del jugador: quita post effect, sonido y mensaje. */
    public void cure(Player player) {
        BleedState removed = bleeding.remove(player.getUniqueId());
        if (removed == null) return;

        plugin.getPostEffectManager().remove(player);
        playConfiguredSound(player,
                plugin.getConfigManager().getSoundCureName(),
                plugin.getConfigManager().getSoundCureVolume(),
                plugin.getConfigManager().getSoundCurePitch());

        player.sendMessage(plugin.getMessageManager().get("bleeding.cured",
                "{item}", prettyMaterial()));
    }

    /** Fuerza la limpieza interna sin efectos (logout, reload...). */
    public void forceRemove(UUID id) {
        bleeding.remove(id);
    }

    public void clearAll() {
        bleeding.clear();
    }

    private String prettyMaterial() {
        String mat = plugin.getConfigManager().getCuringMaterialName();
        try {
            Material m = Material.matchMaterial(mat);
            return m != null ? m.name().toLowerCase(Locale.ROOT).replace('_', ' ') : mat;
        } catch (Exception e) {
            return mat;
        }
    }

    // Snapshot de config para no leer tantas veces en el listener
    private record ConfigSnapshot(String mode, double damageThreshold, double heartsThreshold,
                                  double damagePerLevel, int maxLevel) {}

    private ConfigSnapshot snapshot(Player p) {
        var c = plugin.getConfigManager();
        return new ConfigSnapshot(c.getActivationMode(), c.getActivationDamage(),
                c.getActivationHearts(), c.getDamagePerLevel(), c.getMaxLevel());
    }
}
