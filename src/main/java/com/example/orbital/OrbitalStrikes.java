package com.example.orbital;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class OrbitalStrikes {

    public static void execute(ServerLevel level, BlockPos pos, Weapon weapon) {
        if (level == null || pos == null || weapon == null) {
            return;
        }
        switch (weapon) {
            case NUCLEAR -> executeNuclear(level, pos);
            case LASER -> executeLaser(level, pos);
            case METEOR -> executeMeteor(level, pos);
            case STORM -> executeStorm(level, pos);
            case BLACK_HOLE -> executeBlackHole(level, pos);
            case CRYO -> executeCryo(level, pos);
        }
    }

    private static void executeNuclear(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.WEATHER, 10.0f, 0.5f);
        Scheduler.schedule(40, () -> {
            if (level.isLoaded(pos)) {
                level.explode(null, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 20.0f, Level.ExplosionInteraction.TNT);
            }
        });
    }

    private static void executeLaser(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.WEATHER, 5.0f, 1.0f);
        for (int i = 0; i < 5; i++) {
            final int delay = i * 10 + 1;
            Scheduler.schedule(delay, () -> {
                if (level.isLoaded(pos)) {
                    level.explode(null, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 6.0f, Level.ExplosionInteraction.MOB);
                }
            });
        }
    }

    private static void executeMeteor(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.WEATHER, 5.0f, 0.8f);
        for (int i = 0; i < 8; i++) {
            final int delay = i * 15 + 1;
            Scheduler.schedule(delay, () -> {
                double offsetX = (level.random.nextDouble() - 0.5) * 16;
                double offsetZ = (level.random.nextDouble() - 0.5) * 16;
                BlockPos target = pos.offset((int) offsetX, 0, (int) offsetZ);
                if (level.isLoaded(target)) {
                    level.explode(null, target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 4.0f, Level.ExplosionInteraction.TNT);
                }
            });
        }
    }

    private static void executeStorm(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 10.0f, 1.0f);
        for (int i = 0; i < 10; i++) {
            final int delay = i * 10 + 1;
            Scheduler.schedule(delay, () -> {
                double offsetX = (level.random.nextDouble() - 0.5) * 10;
                double offsetZ = (level.random.nextDouble() - 0.5) * 10;
                BlockPos target = pos.offset((int) offsetX, 0, (int) offsetZ);
                if (level.isLoaded(target)) {
                    LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
                    if (bolt != null) {
                        bolt.moveTo(Vec3.atBottomCenterOf(target));
                        level.addFreshEntity(bolt);
                    }
                }
            });
        }
    }

    private static void executeBlackHole(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.PORTAL_TRIGGER, SoundSource.WEATHER, 5.0f, 0.2f);
        AABB area = new AABB(pos).inflate(15);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area)) {
            Vec3 diff = Vec3.atCenterOf(pos).subtract(entity.position());
            if (diff.lengthSqr() > 0.001) {
                Vec3 pull = diff.normalize().scale(2.0);
                entity.setDeltaMovement(pull);
                entity.hurtMarked = true;
            }
        }
        Scheduler.schedule(60, () -> {
            if (level.isLoaded(pos)) {
                level.explode(null, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 12.0f, Level.ExplosionInteraction.TNT);
            }
        });
    }

    private static void executeCryo(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.GLASS_BREAK, SoundSource.WEATHER, 5.0f, 0.5f);
        AABB area = new AABB(pos).inflate(10);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area)) {
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 3, false, true));
            entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 2, false, true));
        }
    }
}
