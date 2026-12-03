package com.example.orbital;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class ClientCutsceneManager {
    private static boolean playing = false;
    private static Weapon weapon = Weapon.NUKE;
    private static Vec3d targetPos = Vec3d.ZERO;
    private static CutsceneDuration duration = CutsceneDuration.NORMAL;
    private static CameraMode cameraMode = CameraMode.CINEMATIC;
    private static int elapsedTicks = 0;
    private static int totalTicks = 100;
    private static boolean spaceWasDown = false;

    public static void start(Weapon w, double x, double y, double z, CutsceneDuration dur, CameraMode mode) {
        weapon = w;
        targetPos = new Vec3d(x, y, z);
        duration = dur;
        cameraMode = mode;
        elapsedTicks = 0;
        totalTicks = dur.getTicks();
        playing = true;
        spaceWasDown = true; // Prevent immediate skip on the same tick if space was held
    }

    public static void skip() {
        playing = false;
        elapsedTicks = 0;
    }

    public static boolean isPlaying() {
        return playing;
    }

    public static void tick(MinecraftClient client) {
        if (!playing) {
            return;
        }
        if (client.world == null || client.player == null) {
            skip();
            return;
        }

        // Check SPACE key to skip cutscene
        long windowHandle = client.getWindow().getHandle();
        boolean spaceDown = GLFW.glfwGetKey(windowHandle, GLFW.GLFW_KEY_SPACE) == GLFW.GLFW_PRESS;
        if (spaceDown && !spaceWasDown && client.currentScreen == null) {
            skip();
            return;
        }
        spaceWasDown = spaceDown;

        elapsedTicks++;
        if (elapsedTicks >= totalTicks) {
            skip();
        }
    }

    public static Vec3d computeCameraPos(float tickDelta) {
        double t = (elapsedTicks + tickDelta) / Math.max(1.0, totalTicks);
        t = MathHelper.clamp(t, 0.0, 1.0);

        if (cameraMode == CameraMode.NORMAL) {
            // Steady tactical high-angle overview with subtle drift
            double angle = t * 0.6;
            double radius = 24.0;
            double height = 22.0;
            return new Vec3d(
                targetPos.x + Math.cos(angle) * radius,
                targetPos.y + height,
                targetPos.z + Math.sin(angle) * radius
            );
        }

        // CINEMATIC MODE: Unique camera choreography for each of the 6 orbital weapons!
        return switch (weapon) {
            case NUKE -> {
                // Phase 1: Look up tracking warhead descent -> Phase 2: Pull back rapidly from blast radius
                double angle = t * Math.PI * 1.4;
                double radius = t < 0.45 ? MathHelper.lerp(t / 0.45, 16.0, 12.0) : MathHelper.lerp((t - 0.45) / 0.55, 12.0, 44.0);
                double height = t < 0.45 ? MathHelper.lerp(t / 0.45, 42.0, 14.0) : MathHelper.lerp((t - 0.45) / 0.55, 14.0, 34.0);
                yield new Vec3d(
                    targetPos.x + Math.cos(angle) * radius,
                    targetPos.y + height,
                    targetPos.z + Math.sin(angle) * radius
                );
            }
            case LASER -> {
                // Fast low-altitude orbital sweep circling the slicing ion beam
                double angle = t * Math.PI * 3.0;
                double radius = 19.0 + Math.sin(t * Math.PI * 2.0) * 4.0;
                double height = 14.0 + Math.cos(t * Math.PI) * 8.0;
                yield new Vec3d(
                    targetPos.x + Math.cos(angle) * radius,
                    targetPos.y + height,
                    targetPos.z + Math.sin(angle) * radius
                );
            }
            case METEORS -> {
                // Dramatic sweeping crane shot across the impact zone
                double angle = -0.8 + t * 2.2;
                double radius = 30.0 - Math.sin(t * Math.PI) * 8.0;
                double height = 26.0 - t * 8.0;
                yield new Vec3d(
                    targetPos.x + Math.cos(angle) * radius,
                    targetPos.y + height,
                    targetPos.z + Math.sin(angle) * radius
                );
            }
            case LIGHTNING -> {
                // Rapid zig-zag orbit around the ion storm
                double angle = t * Math.PI * 2.5;
                double radius = 22.0 + Math.sin(t * 18.0) * 2.5;
                double height = 16.0 + Math.sin(t * Math.PI) * 10.0;
                yield new Vec3d(
                    targetPos.x + Math.cos(angle) * radius,
                    targetPos.y + height,
                    targetPos.z + Math.sin(angle) * radius
                );
            }
            case BLACKHOLE -> {
                // Spiral inward toward the gravitational singularity, then snap back on collapse
                double angle = t * Math.PI * 4.0;
                double radius = t < 0.85 ? MathHelper.lerp(t / 0.85, 32.0, 11.0) : MathHelper.lerp((t - 0.85) / 0.15, 11.0, 36.0);
                double height = t < 0.85 ? MathHelper.lerp(t / 0.85, 24.0, 7.0) : MathHelper.lerp((t - 0.85) / 0.15, 7.0, 26.0);
                yield new Vec3d(
                    targetPos.x + Math.cos(angle) * radius,
                    targetPos.y + height,
                    targetPos.z + Math.sin(angle) * radius
                );
            }
            case CRYO -> {
                // Smooth low glide over the expanding permafrost wave
                double angle = t * Math.PI * 1.6;
                double radius = MathHelper.lerp(t, 14.0, 28.0);
                double height = MathHelper.lerp(t, 8.0, 18.0);
                yield new Vec3d(
                    targetPos.x + Math.cos(angle) * radius,
                    targetPos.y + height,
                    targetPos.z + Math.sin(angle) * radius
                );
            }
        };
    }

    public static Vec3d getLookTarget(float tickDelta) {
        double t = (elapsedTicks + tickDelta) / Math.max(1.0, totalTicks);
        if (cameraMode == CameraMode.CINEMATIC && weapon == Weapon.NUKE && t < 0.45) {
            // Track descending warhead in the sky before impact
            double warheadY = targetPos.y + 85.0 * (1.0 - (t / 0.45));
            return new Vec3d(targetPos.x, warheadY, targetPos.z);
        }
        // Subtle camera shake during impacts
        double shakeIntensity = cameraMode == CameraMode.CINEMATIC ? 0.35 : 0.12;
        double sx = Math.sin((elapsedTicks + tickDelta) * 2.7) * shakeIntensity;
        double sy = Math.cos((elapsedTicks + tickDelta) * 3.1) * shakeIntensity;
        return new Vec3d(targetPos.x + sx, targetPos.y + 2.0 + sy, targetPos.z - sx);
    }

    public static void renderHud(DrawContext context, RenderTickCounter tickCounter) {
        if (!playing) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();

        // Cinematic letterbox bars
        int barHeight = cameraMode == CameraMode.CINEMATIC ? Math.max(24, height / 11) : 14;
        context.fill(0, 0, width, barHeight, 0xFF05080F);
        context.fill(0, height - barHeight, width, height, 0xFF05080F);

        // Top telemetry header
        Text title = Text.literal("[ ORBITAL CAM // ").formatted(Formatting.DARK_AQUA)
            .append(weapon.getDisplayName().copy().formatted(Formatting.AQUA, Formatting.BOLD))
            .append(Text.literal(" ]").formatted(Formatting.DARK_AQUA));
        context.drawCenteredTextWithShadow(client.textRenderer, title, width / 2, (barHeight - 8) / 2, 0xFFFFFF);

        // Bottom skip instruction
        Text hint = Text.translatable("orbitalweapons.hud.skip_hint").formatted(Formatting.GRAY);
        context.drawCenteredTextWithShadow(client.textRenderer, hint, width / 2, height - barHeight + (barHeight - 8) / 2, 0xCCCCCC);
    }
}
