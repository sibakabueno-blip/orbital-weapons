package com.example.orbital;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class ClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        OrbitalConfig.load();

        ClientPlayNetworking.registerGlobalReceiver(CutscenePacket.ID, (payload, context) -> {
            context.client().execute(() -> {
                try {
                    Weapon weapon = Weapon.valueOf(payload.weaponName());
                    CutsceneDuration duration = CutsceneDuration.fromName(payload.duration());
                    CameraMode cameraMode = CameraMode.fromName(payload.cameraMode());
                    ClientCutsceneManager.start(weapon, payload.x(), payload.y(), payload.z(), duration, cameraMode);
                } catch (Exception e) {
                    OrbitalMod.LOGGER.error("Failed to start orbital cutscene", e);
                }
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(ClientCutsceneManager::tick);
        HudRenderCallback.EVENT.register(ClientCutsceneManager::renderHud);
    }
}
