package com.example.orbital;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class Network {
    public static void register() {
        PayloadTypeRegistry.playC2S().register(FirePacket.TYPE, FirePacket.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(FirePacket.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                if (player == null || player.isRemoved() || !(player.level() instanceof ServerLevel serverLevel)) {
                    return;
                }

                if (!hasOrbitalRadio(player)) {
                    return;
                }

                ItemStack radioStack = new ItemStack(OrbitalMod.ORBITAL_RADIO);
                if (player.getCooldowns().isOnCooldown(radioStack)) {
                    return;
                }

                BlockPos targetPos = payload.pos();
                if (!serverLevel.isInWorldBounds(targetPos)) {
                    return;
                }
                if (player.blockPosition().distSqr(targetPos) > 256 * 256) {
                    return;
                }

                Weapon weapon;
                try {
                    weapon = Weapon.valueOf(payload.weaponName());
                } catch (IllegalArgumentException | NullPointerException e) {
                    return;
                }

                player.getCooldowns().addCooldown(radioStack, weapon.getCooldownTicks());
                OrbitalStrikes.execute(serverLevel, targetPos, weapon);
            });
        });
    }

    private static boolean hasOrbitalRadio(ServerPlayer player) {
        if (player.getMainHandItem().is(OrbitalMod.ORBITAL_RADIO)
                || player.getOffhandItem().is(OrbitalMod.ORBITAL_RADIO)) {
            return true;
        }
        return player.getInventory().contains(new ItemStack(OrbitalMod.ORBITAL_RADIO));
    }
}
