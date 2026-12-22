package com.tuplugin.bleeding.bleed;

import java.util.UUID;

/** Estado de sangrado de un jugador. */
public class BleedState {

    private final UUID playerId;
    private int level;                // nivel actual de sangrado (1..maxLevel)
    private double accumulatedDamage; // daño acumulado mientras sangra (para subir de nivel)
    private long lastDamageAt;        // timestamp del ultimo golpe recibido
    private String currentEffect;     // id del post effect aplicado (ej: rppe:sangre1)

    public BleedState(UUID playerId, int level, double initialDamage) {
        this.playerId = playerId;
        this.level = Math.max(1, level);
        this.accumulatedDamage = initialDamage;
        this.lastDamageAt = System.currentTimeMillis();
    }

    public UUID getPlayerId() { return playerId; }

    public int getLevel() { return level; }

    public void setLevel(int level) { this.level = level; }

    public double getAccumulatedDamage() { return accumulatedDamage; }

    public void addDamage(double dmg) { this.accumulatedDamage += dmg; }

    public long getLastDamageAt() { return lastDamageAt; }

    public void touch() { this.lastDamageAt = System.currentTimeMillis(); }

    public String getCurrentEffect() { return currentEffect; }

    public void setCurrentEffect(String currentEffect) { this.currentEffect = currentEffect; }
}
