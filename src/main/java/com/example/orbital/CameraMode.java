package com.example.orbital;

import net.minecraft.text.Text;

public enum CameraMode {
    NORMAL("orbitalweapons.screen.camera.normal"),
    CINEMATIC("orbitalweapons.screen.camera.cinematic");

    private final String translationKey;

    CameraMode(String translationKey) {
        this.translationKey = translationKey;
    }

    public Text getDisplayName() {
        return Text.translatable(translationKey);
    }

    public static CameraMode fromName(String name) {
        try {
            return valueOf(name);
        } catch (Exception e) {
            return CINEMATIC;
        }
    }
}
