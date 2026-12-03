package com.example.orbital;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Network {
    private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();

    public static void register() {
        PayloadTypeRegistry.playC2S().register(FirePacket.ID, FirePacket.CODEC);
        PayloadTypeRegistry.playS2C().register(CutscenePacket.ID, CutscenePacket.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(FirePacket.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> {
                Weapon weapon;
                try {
                    weapon = Weapon.valueOf(payload.weaponName());
                } catch (Exception e) {
                    return;
                }

                long now = player.getServerWorld().getTime();
                long readyAt = COOLDOWNS.getOrDefault(player.getUuid(), 0L);
                if (!player.isCreative() && now < readyAt) {
                    long remainingSec = Math.max(1, (readyAt - now) / 20);
                    player.sendMessage(Text.translatable("orbitalweapons.cooldown", remainingSec).formatted(Formatting.RED), true);
                    return;
                }

                ServerWorld world = player.getServerWorld();
                // Target the block the player is looking at (up to 180 blocks away), or fallback to coordinates
                HitResult hit = player.raycast(180.0, 0.0f, false);
                BlockPos targetPos;
                if (hit.getType() == HitResult.Type.BLOCK && hit instanceof BlockHitResult blockHit) {
                    targetPos = blockHit.getBlockPos();
                } else {
                    targetPos = BlockPos.ofFloored(payload.x(), payload.y(), payload.z());
                }

                if (!player.isCreative()) {
                    COOLDOWNS.put(player.getUuid(), now + weapon.getCooldownTicks());
                }

                CutsceneDuration duration = CutsceneDuration.fromName(payload.duration());
                CameraMode cameraMode = CameraMode.fromName(payload.cameraMode());

                // Dispatch cutscene packet to target audience
                if (payload.cutscenesEnabled()) {
                    CutscenePacket cutscene = new CutscenePacket(
                        weapon.name(),
                        targetPos.getX() + 0.5,
                        targetPos.getY() + 1.0,
                        targetPos.getZ() + 0.5,
                        duration.name(),
                        cameraMode.name()
                    );
                    if (payload.showToAll()) {
                        for (ServerPlayerEntity other : world.getPlayers()) {
                            if (other.squaredDistanceTo(targetPos.getX(), targetPos.getY(), targetPos.getZ()) <= 256 * 256) {
                                ServerPlayNetworking.send(other, cutscene);
                            }
                        }
                    } else {
                        ServerPlayNetworking.send(player, cutscene);
                    }
                }

                // Execute scaled orbital strike
                OrbitalStrikes.execute(world, targetPos, weapon, player, duration);
            });
        });
    }
}
