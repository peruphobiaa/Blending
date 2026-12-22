package com.tuplugin.bleeding;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Centraliza toda la lectura de config.yml.
 * Cualquier valor "raro" cae a un default sensato para que el plugin no falle.
 */
public class ConfigManager {

    private final JavaPlugin plugin;
    private FileConfiguration cfg;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        plugin.reloadConfig();
        this.cfg = plugin.getConfig();
    }

    // ---------- Activacion del sangrado ----------

    /** Que modo activa el sangrado: DAMAGE, HEARTS o BOTH */
    public String getActivationMode() {
        String mode = cfg.getString("bleeding.activation.mode", "BOTH");
        return mode == null ? "BOTH" : mode.toUpperCase();
    }

    /** Daño acumulado necesario para empezar a sangrar */
    public double getActivationDamage() {
        return cfg.getDouble("bleeding.activation.damage-threshold", 6.0);
    }

    /** Corazones actuales por debajo (o igual) de los cuales se sangra */
    public double getActivationHearts() {
        return cfg.getDouble("bleeding.activation.hearts-threshold", 4.0);
    }

    // ---------- Progresion del sangrado ----------

    /** Cuanto daño extra debe recibir el jugador para subir de nivel de sangrado */
    public double getDamagePerLevel() {
        return Math.max(1.0, cfg.getDouble("bleeding.progression.damage-per-level", 4.0));
    }

    /** Nivel maximo de sangrado (define cuantos post effects hay configurados) */
    public int getMaxLevel() {
        int size = cfg.getList("bleeding.post-effects", null) != null
                ? cfg.getList("bleeding.post-effects").size() : 3;
        return Math.max(1, Math.min(size, cfg.getInt("bleeding.progression.max-level", size)));
    }

    // ---------- Dano por tick de sangrado ----------

    /** Corazones de vida perdidos cada intervalo (0.5 = medio corazon) */
    public double getHeartLoss() {
        return cfg.getDouble("bleeding.tick.heart-loss", 0.5);
    }

    /** Intervalo en segundos entre cada perdida de vida */
    public int getIntervalSeconds() {
        return Math.max(1, cfg.getInt("bleeding.tick.interval-seconds", 5));
    }

    /** Si la ultima gota de sangre mata al jugador o lo deja con medio corazon */
    public boolean isLethal() {
        return cfg.getBoolean("bleeding.tick.lethal", false);
    }

    /** Salud minima (en corazones) a la que puede bajar un jugador por sangrado si no es letal */
    public double getMinHealthHearts() {
        return Math.max(0.5, cfg.getDouble("bleeding.tick.min-health-hearts", 0.5));
    }

    // ---------- Post effect (resourcepack) ----------

    /** Namespace del post effect, ej: "rppe" -> rppe:sangre1 */
    public String getPostEffectNamespace() {
        return cfg.getString("bleeding.post-effect.namespace", "rppe");
    }

    /** Directorio dentro del namespace (carpeta de assets/<ns>/post_effect/...). Vacio = raiz */
    public String getPostEffectDirectory() {
        String dir = cfg.getString("bleeding.post-effect.directory", "");
        if (dir == null) return "";
        dir = dir.trim();
        while (dir.startsWith("/")) dir = dir.substring(1);
        while (dir.endsWith("/")) dir = dir.substring(0, dir.length() - 1);
        return dir;
    }

    /** Lista de nombres de post effect por nivel de sangrado */
    public java.util.List<String> getPostEffectNames() {
        java.util.List<String> list = cfg.getStringList("bleeding.post-effects");
        if (list.isEmpty()) {
            list = java.util.List.of("sangre1", "sangre2", "sangre3");
        }
        return list;
    }

    /** Nombre del id completo del post effect para un nivel dado (1-based) */
    public String getFullPostEffectName(int level) {
        java.util.List<String> names = getPostEffectNames();
        int index = Math.min(Math.max(level, 1), names.size()) - 1;
        String name = names.get(index);
        String dir = getPostEffectDirectory();
        String path = dir.isEmpty() ? name : dir + "/" + name;
        return getPostEffectNamespace() + ":" + path;
    }

    // ---------- Sonido ----------

    /** Nombre del sonido al EMPEZAR a sangrar (key de Sound, ej: ENTITY_PLAYER_HURT) */
    public String getSoundStartName() {
        return cfg.getString("bleeding.sounds.start.name", "ENTITY_PLAYER_HURT");
    }

    public float getSoundStartVolume() {
        return (float) cfg.getDouble("bleeding.sounds.start.volume", 1.0);
    }

    public float getSoundStartPitch() {
        return (float) cfg.getDouble("bleeding.sounds.start.pitch", 0.8);
    }

    /** Nombre del sonido cuando SUBE de nivel de sangrado */
    public String getSoundLevelUpName() {
        return cfg.getString("bleeding.sounds.level-up.name", "ENTITY_PLAYER_HURT");
    }

    public float getSoundLevelUpVolume() {
        return (float) cfg.getDouble("bleeding.sounds.level-up.volume", 1.0);
    }

    public float getSoundLevelUpPitch() {
        return (float) cfg.getDouble("bleeding.sounds.level-up.pitch", 0.6);
    }

    /** Nombre del sonido en cada tick de sangrado (pierde vida) */
    public String getSoundTickName() {
        return cfg.getString("bleeding.sounds.tick.name", "BLOCK_BUBBLE_COLUMN_UPWARDS_INSIDE");
    }

    public float getSoundTickVolume() {
        return (float) cfg.getDouble("bleeding.sounds.tick.volume", 0.6);
    }

    public float getSoundTickPitch() {
        return (float) cfg.getDouble("bleeding.sounds.tick.pitch", 0.5);
    }

    /** Nombre del sonido al CURARSE el sangrado (click derecho con papel) */
    public String getSoundCureName() {
        return cfg.getString("bleeding.sounds.cure.name", "ITEM_BOOK_PAGE_TURN");
    }

    public float getSoundCureVolume() {
        return (float) cfg.getDouble("bleeding.sounds.cure.volume", 1.0);
    }

    public float getSoundCurePitch() {
        return (float) cfg.getDouble("bleeding.sounds.cure.pitch", 1.2);
    }

    // ---------- Curacion con papel ----------

    /** Material requerido para curar el sangrado */
    public String getCuringMaterialName() {
        return cfg.getString("bleeding.curing.material", "PAPER");
    }

    /** Si se consume solo 1 item o todo el stack */
    public boolean isConsumeEntireStack() {
        return cfg.getBoolean("bleeding.curing.consume-entire-stack", false);
    }

    /** Si el sangrado se cura automaticamente al morir/respawnear */
    public boolean isCureOnDeath() {
        return cfg.getBoolean("bleeding.curing.cure-on-death", true);
    }

    /** Si el sangrado se elimina al desconectarse */
    public boolean isCureOnQuit() {
        return cfg.getBoolean("bleeding.curing.cure-on-quit", true);
    }
}
