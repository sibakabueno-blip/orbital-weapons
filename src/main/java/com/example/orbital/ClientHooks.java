package com.example.orbital;

import net.minecraft.client.Minecraft;

public class ClientHooks {
    public static void openOrbitalScreen() {
        Minecraft.getInstance().setScreen(new OrbitalScreen());
    }
}
