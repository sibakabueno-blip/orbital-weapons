package com.example.orbital;

import net.minecraft.text.Text;

public enum Weapon {
    NUKE("orbitalweapons.weapon.nuke", 140, 0xFFFF5500),
    LASER("orbitalweapons.weapon.laser", 80, 0xFF00E5FF),
    METEORS("orbitalweapons.weapon.meteors", 110, 0xFFFF8800),
    LIGHTNING("orbitalweapons.weapon.lightning", 90, 0xFF66AAFF),
    BLACKHOLE("orbitalweapons.weapon.blackhole", 180, 0xFFAA00FF),
    CRYO("orbitalweapons.weapon.cryo", 90, 0xFF88FFFF);

    private final String translationKey;
    private final int cooldownTicks;
    private final int accentColor;

    Weapon(String translationKey, int cooldownTicks, int accentColor) {
        this.translationKey = translationKey;
        this.cooldownTicks = cooldownTicks;
        this.accentColor = accentColor;
    }

    public Text getDisplayName() {
        return Text.translatable(translationKey);
    }

    public String getTranslationKey() {
        return translationKey;
    }

    public int getCooldownTicks() {
        return cooldownTicks;
    }

    public int getAccentColor() {
        return accentColor;
    }
}
