package com.example.orbital;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.List;

public class OrbitalStrikes {

    public static void execute(ServerWorld world, BlockPos pos, Weapon weapon, ServerPlayerEntity sender, CutsceneDuration duration) {
        switch (weapon) {
            case NUKE -> executeNuke(world, pos, duration);
            case LASER -> executeLaser(world, pos, duration);
            case METEORS -> executeMeteors(world, pos, duration);
            case LIGHTNING -> executeLightning(world, pos, duration);
            case BLACKHOLE -> executeBlackhole(world, pos, duration);
            case CRYO -> executeCryo(world, pos, duration);
        }
    }

    // 1. NUKE: Orbital targeting beacon -> descending warhead -> blinding flash -> colossal crater + mushroom cloud + shockwave ring
    private static void executeNuke(ServerWorld world, BlockPos pos, CutsceneDuration duration) {
        int buildupTicks = (int) (45 * duration.getScale());
        world.playSound(null, pos, SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.WEATHER, 8.0f, 0.5f);

        // Descending warhead trail & warning sirens
        for (int t = 0; t < buildupTicks; t++) {
            final int tick = t;
            final double progress = (double) t / buildupTicks;
            Scheduler.runLater(world.getServer(), tick, () -> {
                double warheadY = pos.getY() + 120.0 * (1.0 - progress);
                world.spawnParticles(ParticleTypes.FLAME, pos.getX() + 0.5, warheadY, pos.getZ() + 0.5, 25, 0.6, 1.5, 0.6, 0.08);
                world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5, warheadY + 3, pos.getZ() + 0.5, 18, 0.8, 2.0, 0.8, 0.03);
                world.spawnParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 6, 3.0 * (1.0 - progress), 0.2, 3.0 * (1.0 - progress), 0.01);

                if (tick % 10 == 0) {
                    world.playSound(null, pos, SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), SoundCategory.WEATHER, 6.0f, 0.5f + (float) progress);
                }
            });
        }

        // Main thermonuclear detonation
        Scheduler.runLater(world.getServer(), buildupTicks, () -> {
            world.playSound(null, pos, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.WEATHER, 16.0f, 0.25f);
            world.playSound(null, pos, SoundEvents.ENTITY_DRAGON_FIREBALL_EXPLODE, SoundCategory.WEATHER, 14.0f, 0.3f);

            world.spawnParticles(ParticleTypes.FLASH, pos.getX() + 0.5, pos.getY() + 4, pos.getZ() + 0.5, 12, 6.0, 4.0, 6.0, 0.0);
            world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, pos.getX() + 0.5, pos.getY() + 3, pos.getZ() + 0.5, 25, 8.0, 5.0, 8.0, 0.1);

            // Primary core explosion
            world.createExplosion(null, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 28.0f, true, World.ExplosionSourceType.TNT);

            // Secondary ring explosions for a clean wide crater
            for (int angleDeg = 0; angleDeg < 360; angleDeg += 30) {
                double rad = Math.toRadians(angleDeg);
                double rx = pos.getX() + Math.cos(rad) * 12.0;
                double rz = pos.getZ() + Math.sin(rad) * 12.0;
                world.createExplosion(null, rx, pos.getY(), rz, 14.0f, true, World.ExplosionSourceType.TNT);
            }

            // Apply radiation / wither & knockback to survivors
            List<Entity> affected = world.getOtherEntities(null, new Box(pos).expand(42.0));
            for (Entity entity : affected) {
                if (entity instanceof LivingEntity living) {
                    living.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 240, 2));
                    living.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 80, 0));
                    living.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 160, 1));
                }
                Vec3d push = entity.getPos().subtract(Vec3d.ofCenter(pos)).normalize().multiply(3.2).add(0, 1.1, 0);
                entity.addVelocity(push.x, push.y, push.z);
                entity.velocityModified = true;
            }
        });

        // Rising mushroom cloud & expanding shockwave ring
        for (int s = 1; s <= 40; s++) {
            final int step = s;
            Scheduler.runLater(world.getServer(), buildupTicks + step, () -> {
                double cloudY = pos.getY() + step * 1.4;
                double capRadius = step < 20 ? 3.0 + step * 0.2 : 7.0 + (step - 20) * 0.65;
                // Stem
                world.spawnParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + step * 0.9, pos.getZ() + 0.5, 25, 2.2, 2.0, 2.2, 0.04);
                world.spawnParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + step * 0.7, pos.getZ() + 0.5, 15, 1.8, 1.5, 1.8, 0.05);
                // Mushroom cap
                world.spawnParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, pos.getX() + 0.5, cloudY, pos.getZ() + 0.5, 45, capRadius, 2.5, capRadius, 0.03);
                world.spawnParticles(ParticleTypes.LAVA, pos.getX() + 0.5, cloudY, pos.getZ() + 0.5, 12, capRadius * 0.8, 1.5, capRadius * 0.8, 0.1);

                // Expanding ground shockwave ring
                double ringRadius = step * 1.35;
                for (int a = 0; a < 360; a += 12) {
                    double rad = Math.toRadians(a);
                    world.spawnParticles(
                        ParticleTypes.CLOUD,
                        pos.getX() + 0.5 + Math.cos(rad) * ringRadius,
                        pos.getY() + 1.2,
                        pos.getZ() + 0.5 + Math.sin(rad) * ringRadius,
                        2, 0.2, 0.2, 0.2, 0.02
                    );
                }
            });
        }
    }

    // 2. LASER: High-energy orbital ion beam slicing through the ground with outer spiral rings & magma core
    private static void executeLaser(ServerWorld world, BlockPos pos, CutsceneDuration duration) {
        int beamTicks = (int) (75 * duration.getScale());
        world.playSound(null, pos, SoundEvents.ENTITY_GUARDIAN_ATTACK, SoundCategory.WEATHER, 10.0f, 0.4f);
        world.playSound(null, pos, SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.WEATHER, 12.0f, 0.5f);

        for (int t = 0; t < beamTicks; t++) {
            final int tick = t;
            Scheduler.runLater(world.getServer(), tick, () -> {
                double sweepAngle = tick * 0.12;
                double sweepRadius = Math.min(8.0, tick * 0.11);
                double beamX = pos.getX() + 0.5 + Math.cos(sweepAngle) * sweepRadius;
                double beamZ = pos.getZ() + 0.5 + Math.sin(sweepAngle) * sweepRadius;

                // Vertical orbital beam from sky to ground
                for (int y = pos.getY() - 6; y < pos.getY() + 110; y += 2) {
                    world.spawnParticles(ParticleTypes.END_ROD, beamX, y, beamZ, 3, 0.25, 0.6, 0.25, 0.01);
                    world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, beamX, y, beamZ, 5, 0.65, 0.6, 0.65, 0.04);
                    if (y % 6 == 0) {
                        double helixRad = sweepAngle * 3.0 + y * 0.25;
                        world.spawnParticles(
                            ParticleTypes.ELECTRIC_SPARK,
                            beamX + Math.cos(helixRad) * 1.8,
                            y,
                            beamZ + Math.sin(helixRad) * 1.8,
                            3, 0.1, 0.1, 0.1, 0.05
                        );
                    }
                }

                // Ground impact plasma & magma melting
                world.spawnParticles(ParticleTypes.LAVA, beamX, pos.getY() + 1.0, beamZ, 12, 1.5, 0.5, 1.5, 0.2);
                world.spawnParticles(ParticleTypes.FLASH, beamX, pos.getY() + 1.5, beamZ, 1, 0.3, 0.3, 0.3, 0.0);

                if (tick % 3 == 0) {
                    world.createExplosion(null, beamX, pos.getY(), beamZ, 5.5f, true, World.ExplosionSourceType.TNT);
                    world.playSound(null, BlockPos.ofFloored(beamX, pos.getY(), beamZ), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.WEATHER, 4.0f, 1.6f);
                }

                // Scorch and melt blocks into magma/obsidian along beam path
                BlockPos impact = BlockPos.ofFloored(beamX, pos.getY() - 1, beamZ);
                if (world.getBlockState(impact).isSolidBlock(world, impact)) {
                    world.setBlockState(impact, tick % 2 == 0 ? Blocks.MAGMA_BLOCK.getDefaultState() : Blocks.OBSIDIAN.getDefaultState());
                }
            });
        }
    }

    // 3. METEORS: Apocalyptic meteor barrage with visible flaming sky trails and craters
    private static void executeMeteors(ServerWorld world, BlockPos pos, CutsceneDuration duration) {
        int meteorCount = (int) (24 * duration.getScale());
        world.playSound(null, pos, SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.WEATHER, 10.0f, 0.6f);

        for (int i = 0; i < meteorCount; i++) {
            final int launchTick = i * 4;
            final double offsetX = (world.random.nextDouble() - 0.5) * 32.0;
            final double offsetZ = (world.random.nextDouble() - 0.5) * 32.0;
            final BlockPos target = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, pos.add((int) offsetX, 0, (int) offsetZ));

            // Animate meteor streaking down over 12 ticks before impact
            for (int f = 0; f < 12; f++) {
                final int frame = f;
                Scheduler.runLater(world.getServer(), launchTick + frame, () -> {
                    double frac = frame / 12.0;
                    double mx = target.getX() + 0.5 + (1.0 - frac) * 18.0;
                    double my = target.getY() + (1.0 - frac) * 75.0;
                    double mz = target.getZ() + 0.5 + (1.0 - frac) * 12.0;
                    world.spawnParticles(ParticleTypes.FLAME, mx, my, mz, 25, 0.7, 0.7, 0.7, 0.06);
                    world.spawnParticles(ParticleTypes.LAVA, mx, my, mz, 12, 0.6, 0.6, 0.6, 0.1);
                    world.spawnParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, mx, my + 1.5, mz, 10, 0.8, 0.8, 0.8, 0.02);
                });
            }

            // Meteor impact
            Scheduler.runLater(world.getServer(), launchTick + 12, () -> {
                world.createExplosion(null, target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 8.5f, true, World.ExplosionSourceType.TNT);
                world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, target.getX() + 0.5, target.getY() + 1, target.getZ() + 0.5, 3, 1.0, 1.0, 1.0, 0.1);
                world.spawnParticles(ParticleTypes.LAVA, target.getX() + 0.5, target.getY() + 1, target.getZ() + 0.5, 30, 3.0, 2.0, 3.0, 0.25);
                world.playSound(null, target, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.WEATHER, 7.0f, 0.7f);
            });
        }
    }

    // 4. LIGHTNING: Supercharged ion storm with geometric thunder rings, chain lightning & EMP shockwaves
    private static void executeLightning(ServerWorld world, BlockPos pos, CutsceneDuration duration) {
        int waves = (int) (18 * duration.getScale());
        world.playSound(null, pos, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.WEATHER, 16.0f, 0.45f);

        for (int w = 0; w < waves; w++) {
            final int wave = w;
            Scheduler.runLater(world.getServer(), wave * 4, () -> {
                // Spawn ring of 4 simultaneous bolts + 1 central superbolt
                double radius = 3.0 + (wave % 5) * 3.5;
                for (int b = 0; b < 4; b++) {
                    double angle = (wave * 0.5) + (b * Math.PI / 2.0);
                    int bx = pos.getX() + (int) (Math.cos(angle) * radius);
                    int bz = pos.getZ() + (int) (Math.sin(angle) * radius);
                    BlockPos strikePos = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, new BlockPos(bx, pos.getY(), bz));
                    spawnLightningBolt(world, strikePos);
                }
                if (wave % 3 == 0) {
                    spawnLightningBolt(world, pos);
                    world.createExplosion(null, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 5.0f, true, World.ExplosionSourceType.TNT);
                }

                // Electric storm cloud overhead
                world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 18, pos.getZ() + 0.5, 80, 14.0, 2.0, 14.0, 0.4);
                world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 35, 10.0, 1.0, 10.0, 0.15);
            });
        }
    }

    private static void spawnLightningBolt(ServerWorld world, BlockPos pos) {
        LightningEntity lightning = EntityType.LIGHTNING_BOLT.create(world, SpawnReason.EVENT);
        if (lightning != null) {
            lightning.refreshPositionAfterTeleport(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            world.spawnEntity(lightning);
        }
        world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 40, 2.0, 2.0, 2.0, 0.35);
    }

    // 5. BLACKHOLE: Gravitational singularity pulling entities & blocks inward, accretion disk, then violent Hawking collapse
    private static void executeBlackhole(ServerWorld world, BlockPos pos, CutsceneDuration duration) {
        int pullTicks = (int) (85 * duration.getScale());
        Vec3d center = new Vec3d(pos.getX() + 0.5, pos.getY() + 4.5, pos.getZ() + 0.5);
        world.playSound(null, pos, SoundEvents.BLOCK_PORTAL_TRIGGER, SoundCategory.WEATHER, 12.0f, 0.2f);
        world.playSound(null, pos, SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.WEATHER, 8.0f, 0.4f);

        for (int t = 0; t < pullTicks; t++) {
            final int tick = t;
            Scheduler.runLater(world.getServer(), tick, () -> {
                // Dark core + swirling accretion disk
                world.spawnParticles(ParticleTypes.SQUID_INK, center.x, center.y, center.z, 25, 1.2, 1.2, 1.2, 0.02);
                world.spawnParticles(ParticleTypes.PORTAL, center.x, center.y, center.z, 90, 5.5, 5.5, 5.5, 1.2);
                world.spawnParticles(ParticleTypes.REVERSE_PORTAL, center.x, center.y, center.z, 60, 4.0, 4.0, 4.0, 0.6);

                double baseAngle = tick * 0.25;
                for (int arm = 0; arm < 3; arm++) {
                    for (double r = 1.5; r <= 12.0; r += 1.5) {
                        double a = baseAngle + (arm * 2.094) + (r * 0.25);
                        world.spawnParticles(
                            ParticleTypes.DRAGON_BREATH,
                            center.x + Math.cos(a) * r,
                            center.y + Math.sin(r * 0.4 + tick * 0.1) * 0.8,
                            center.z + Math.sin(a) * r,
                            2, 0.1, 0.1, 0.1, 0.01
                        );
                    }
                }

                // Pull nearby entities toward singularity
                List<Entity> entities = world.getOtherEntities(null, new Box(pos).expand(24.0));
                for (Entity entity : entities) {
                    Vec3d toCenter = center.subtract(entity.getPos());
                    double dist = toCenter.length();
                    if (dist > 0.5) {
                        Vec3d pull = toCenter.normalize().multiply(0.38);
                        // Tangential swirl
                        Vec3d swirl = new Vec3d(-pull.z, 0.12, pull.x).multiply(0.5);
                        entity.addVelocity(pull.x + swirl.x, pull.y + swirl.y, pull.z + swirl.z);
                        entity.velocityModified = true;
                    }
                    if (dist < 3.0 && entity instanceof LivingEntity living) {
                        living.damage(world, world.getDamageSources().magic(), 4.0f);
                    }
                }

                // Rip up terrain blocks around the singularity
                if (tick % 3 == 0) {
                    int rx = pos.getX() + world.random.nextInt(17) - 8;
                    int ry = pos.getY() + world.random.nextInt(7) - 3;
                    int rz = pos.getZ() + world.random.nextInt(17) - 8;
                    BlockPos bp = new BlockPos(rx, ry, rz);
                    BlockState state = world.getBlockState(bp);
                    if (!state.isAir() && state.getHardness(world, bp) >= 0 && state.getHardness(world, bp) < 50.0f) {
                        world.setBlockState(bp, Blocks.AIR.getDefaultState());
                    }
                }
            });
        }

        // Final singularity collapse detonation
        Scheduler.runLater(world.getServer(), pullTicks, () -> {
            world.playSound(null, pos, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.WEATHER, 15.0f, 0.2f);
            world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y, center.z, 15, 4.0, 4.0, 4.0, 0.1);
            world.spawnParticles(ParticleTypes.END_ROD, center.x, center.y, center.z, 180, 2.0, 2.0, 2.0, 0.9);
            world.createExplosion(null, center.x, center.y, center.z, 22.0f, true, World.ExplosionSourceType.TNT);
        });
    }

    // 6. CRYO: Orbital cryo-beam that freezes terrain into packed/blue ice, encases targets, and shatters in frost nova
    private static void executeCryo(ServerWorld world, BlockPos pos, CutsceneDuration duration) {
        int freezeTicks = (int) (55 * duration.getScale());
        world.playSound(null, pos, SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.WEATHER, 10.0f, 0.4f);
        world.playSound(null, pos, SoundEvents.ENTITY_PLAYER_HURT_FREEZE, SoundCategory.WEATHER, 10.0f, 0.5f);

        for (int t = 0; t < freezeTicks; t++) {
            final int tick = t;
            final double radius = Math.min(18.0, 2.0 + (t * 16.0 / freezeTicks));
            Scheduler.runLater(world.getServer(), tick, () -> {
                world.spawnParticles(ParticleTypes.SNOWFLAKE, pos.getX() + 0.5, pos.getY() + 6, pos.getZ() + 0.5, 90, radius, 5.0, radius, 0.15);
                world.spawnParticles(ParticleTypes.WHITE_ASH, pos.getX() + 0.5, pos.getY() + 4, pos.getZ() + 0.5, 50, radius, 3.0, radius, 0.08);

                // Freeze surface blocks in expanding wave
                int rInt = (int) Math.ceil(radius);
                for (int dx = -rInt; dx <= rInt; dx++) {
                    for (int dz = -rInt; dz <= rInt; dz++) {
                        double dist = Math.sqrt(dx * dx + dz * dz);
                        if (dist <= radius && dist >= radius - 1.5) {
                            BlockPos surface = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, pos.add(dx, 0, dz)).down();
                            BlockState state = world.getBlockState(surface);
                            if (state.isOf(Blocks.WATER)) {
                                world.setBlockState(surface, Blocks.BLUE_ICE.getDefaultState());
                            } else if (state.isSolidBlock(world, surface) && !state.isOf(Blocks.BEDROCK)) {
                                if (world.random.nextFloat() < 0.65f) {
                                    world.setBlockState(surface, dist < 7.0 ? Blocks.BLUE_ICE.getDefaultState() : Blocks.PACKED_ICE.getDefaultState());
                                }
                                BlockPos above = surface.up();
                                if (world.getBlockState(above).isAir() && world.random.nextFloat() < 0.35f) {
                                    world.setBlockState(above, Blocks.SNOW.getDefaultState());
                                }
                            }
                        }
                    }
                }
            });
        }

        // Deep-freeze living entities + frost shatter burst
        Scheduler.runLater(world.getServer(), freezeTicks, () -> {
            world.playSound(null, pos, SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.WEATHER, 12.0f, 0.6f);
            world.getOtherEntities(null, new Box(pos).expand(20.0)).forEach(entity -> {
                if (entity instanceof LivingEntity living) {
                    living.setFrozenTicks(400);
                    living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 300, 6));
                    living.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 300, 3));
                    living.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 300, 2));
                    living.damage(world, world.getDamageSources().freeze(), 14.0f);
                }
            });
            world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 4, 4.0, 2.0, 4.0, 0.1);
            world.createExplosion(null, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 8.0f, false, World.ExplosionSourceType.NONE);
        });
    }
}
