package com.cyanite.client.mixin;

import com.cyanite.client.modules.render.AcidMode;
import com.cyanite.client.render.CameraShot;
import com.cyanite.client.modules.render.F5Camera;
import com.cyanite.client.modules.render.Freecam;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.cyanite.client.system.Modules;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setPosition(Vec3 position);

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Shadow
    public abstract Vec3 position();

    // Treat Freecam as third person, so your own player is drawn and the first-person hand isn't.
    @ModifyExpressionValue(method = "alignWithEntity", at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/CameraType;isFirstPerson()Z"))
    private boolean cyanite$freecamDetached(boolean firstPerson) {
        Freecam freecam = Modules.get(Freecam.class);
        return firstPerson && (freecam == null || !freecam.isActive());
    }

    // F5 Camera's free look: the camera swings round your player instead of turning with it.
    @ModifyExpressionValue(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewYRot(F)F"))
    private float cyanite$freeLookYaw(float yaw) {
        F5Camera f5 = Modules.get(F5Camera.class);
        return f5 != null && f5.freeLooking() ? f5.yaw() : yaw;
    }

    @ModifyExpressionValue(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewXRot(F)F"))
    private float cyanite$freeLookPitch(float pitch) {
        F5Camera f5 = Modules.get(F5Camera.class);
        return f5 != null && f5.freeLooking() ? f5.pitch() : pitch;
    }

    // F5 Camera: how far back third person sits (vanilla's 4 blocks, times your scale).
    @ModifyArg(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"), index = 0)
    private float cyanite$f5Distance(float distance) {
        F5Camera f5 = Modules.get(F5Camera.class);
        return f5 != null ? f5.distance(distance) : distance;
    }

    // F5 Camera: straight through walls rather than pulled in front of them.
    @Inject(method = "getMaxZoom", at = @At("HEAD"), cancellable = true)
    private void cyanite$f5ThroughWalls(float distance, CallbackInfoReturnable<Float> cir) {
        F5Camera f5 = Modules.get(F5Camera.class);
        if (f5 != null && f5.clips()) cir.setReturnValue(distance);
    }

    // Cinematic's Smooth camera: first person eases over steps, jumps and landings. Before Freecam's, which wins.
    @Inject(method = "alignWithEntity", at = @At("RETURN"))
    private void cyanite$cinematic(float partialTick, CallbackInfo ci) {
        Camera camera = (Camera) (Object) this;
        Vec3 eased = com.cyanite.client.modules.render.Cinematic.easeCamera(camera.entity(), position(), camera.isDetached());
        if (eased != null) setPosition(eased);
    }

    @Inject(method = "alignWithEntity", at = @At("RETURN"))
    private void cyanite$freecam(float partialTick, CallbackInfo ci) {
        Freecam freecam = Modules.get(Freecam.class);
        if (freecam == null || !freecam.isActive()) return;
        setRotation(freecam.yaw(), freecam.pitch());
        setPosition(freecam.cameraPosition(partialTick));
    }

    // Zoom: the world's field of view narrows; the hand's stays as it is. Cinematic then zooms on its own key.
    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void cyanite$zoom(float partialTick, CallbackInfoReturnable<Float> cir) {
        // A CameraShot's camera has its own.
        if (CameraShot.taking()) {
            cir.setReturnValue(CameraShot.fov());
            return;
        }
        // Acid Mode opens it up first, so zooming still narrows it.
        float fov = AcidMode.fov(cir.getReturnValue());
        double zoom = com.cyanite.client.modules.render.Zoom.fovDivisor();
        if (zoom != 1) fov = (float) (fov / zoom);
        fov = com.cyanite.client.modules.render.Cinematic.fov(fov);
        if (fov != cir.getReturnValue()) cir.setReturnValue(fov);
    }

    // FOV Changer, then Cinematic's Custom FOV, in place of the one in Options.
    @ModifyExpressionValue(method = "calculateFov", at = @At(value = "INVOKE", target = "Ljava/lang/Integer;intValue()I"))
    private int cyanite$fovChanger(int fov) {
        return com.cyanite.client.modules.render.Cinematic.baseFov(com.cyanite.client.modules.render.FovChanger.fov(fov));
    }

    @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/ClientAvatarState;getInterpolatedBob(F)F"))
    private float cyanite$cinematicBob(float bob) {
        return com.cyanite.client.modules.render.Cinematic.bob(bob);
    }

    // FOV Changer's Steady: sprinting, Speed and bows don't widen or narrow it.
    @ModifyExpressionValue(method = "tickFov", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/player/AbstractClientPlayer;getFieldOfViewModifier(ZF)F"))
    private float cyanite$steadyFov(float modifier) {
        return com.cyanite.client.modules.render.FovChanger.steady() ? 1.0F : modifier;
    }
}
