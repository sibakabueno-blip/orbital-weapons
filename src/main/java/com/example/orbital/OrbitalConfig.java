package com.example.orbital;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class OrbitalConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("orbitalweapons.json");

    private static OrbitalConfig instance;

    public String selectedWeapon = Weapon.NUKE.name();
    public boolean cutscenesEnabled = true;
    public boolean showToAll = true;
    public String duration = CutsceneDuration.NORMAL.name();
    public String cameraMode = CameraMode.CINEMATIC.name();

    public static OrbitalConfig get() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                OrbitalConfig loaded = GSON.fromJson(json, OrbitalConfig.class);
                if (loaded != null) {
                    instance = loaded;
                    return;
                }
            } catch (Exception e) {
                OrbitalMod.LOGGER.error("Failed to load Orbital Weapons config, using defaults", e);
            }
        }
        instance = new OrbitalConfig();
        save();
    }

    public static void save() {
        if (instance == null) {
            instance = new OrbitalConfig();
        }
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(instance));
        } catch (IOException e) {
            OrbitalMod.LOGGER.error("Failed to save Orbital Weapons config", e);
        }
    }

    public Weapon getWeapon() {
        try {
            return Weapon.valueOf(selectedWeapon);
        } catch (Exception e) {
            return Weapon.NUKE;
        }
    }

    public CutsceneDuration getDuration() {
        return CutsceneDuration.fromName(duration);
    }

    public CameraMode getCameraMode() {
        return CameraMode.fromName(cameraMode);
    }
}
