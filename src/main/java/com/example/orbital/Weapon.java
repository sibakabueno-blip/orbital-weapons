package com.example.orbital;

import net.minecraft.network.chat.Component;

public enum Weapon {
    NUCLEAR("weapon.orbitalweapons.nuclear", 600),
    LASER("weapon.orbitalweapons.laser", 300),
    METEOR("weapon.orbitalweapons.meteor", 400),
    STORM("weapon.orbitalweapons.storm", 200),
    BLACK_HOLE("weapon.orbitalweapons.black_hole", 800),
    CRYO("weapon.orbitalweapons.cryo", 250);

    private final String translationKey;
    private final int cooldownTicks;

    Weapon(String translationKey, int cooldownTicks) {
        this.translationKey = translationKey;
        this.cooldownTicks = cooldownTicks;
    }

    public Component getDisplayName() {
        return Component.translatable(translationKey);
    }

    public int getCooldownTicks() {
        return cooldownTicks;
    }
}
