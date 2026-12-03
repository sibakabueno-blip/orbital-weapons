package com.example.orbital;

import net.minecraft.client.MinecraftClient;

public class ClientHooks {
    public static void openScreen() {
        MinecraftClient.getInstance().setScreen(new OrbitalScreen());
    }
}
