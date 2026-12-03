package com.example.orbital.mixin;

import com.example.orbital.ClientCutsceneManager;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setPos(double x, double y, double z);

    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("TAIL"))
    private void orbitalweapons$overrideCutsceneCamera(BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        if (!ClientCutsceneManager.isPlaying()) {
            return;
        }
        Vec3d camPos = ClientCutsceneManager.computeCameraPos(tickDelta);
        Vec3d lookAt = ClientCutsceneManager.getLookTarget(tickDelta);

        this.setPos(camPos.x, camPos.y, camPos.z);

        double dx = lookAt.x - camPos.x;
        double dy = lookAt.y - camPos.y;
        double dz = lookAt.z - camPos.z;
        double horizDist = Math.sqrt(dx * dx + dz * dz);

        float yaw = (float) (MathHelper.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0f;
        float pitch = (float) (-(MathHelper.atan2(dy, horizDist) * (180.0 / Math.PI)));
        this.setRotation(yaw, pitch);
    }
}
