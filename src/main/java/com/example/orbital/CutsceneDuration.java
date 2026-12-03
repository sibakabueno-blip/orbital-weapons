package com.example.orbital;

import net.minecraft.text.Text;

public enum CutsceneDuration {
    SHORT(60, 0.75, "orbitalweapons.screen.duration.short"),
    NORMAL(100, 1.0, "orbitalweapons.screen.duration.normal"),
    EPIC(160, 1.35, "orbitalweapons.screen.duration.epic");

    private final int ticks;
    private final double scale;
    private final String translationKey;

    CutsceneDuration(int ticks, double scale, String translationKey) {
        this.ticks = ticks;
        this.scale = scale;
        this.translationKey = translationKey;
    }

    public int getTicks() {
        return ticks;
    }

    public double getScale() {
        return scale;
    }

    public Text getDisplayName() {
        return Text.translatable(translationKey);
    }

    public static CutsceneDuration fromName(String name) {
        try {
            return valueOf(name);
        } catch (Exception e) {
            return NORMAL;
        }
    }
}
