package com.cyanite.client.mixin;

import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import com.cyanite.client.modules.world.AreaMiner;
import com.cyanite.client.modules.world.BedrockBurrow;
import com.cyanite.client.modules.world.AutoMine;
import com.cyanite.client.modules.render.AcidMode;
import com.cyanite.client.modules.render.Cinematic;
import com.cyanite.client.render.CameraShot;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import com.cyanite.client.modules.render.Freecam;
import org.joml.Matrix4f;
import com.cyanite.client.modules.render.NoHurtCam;
import com.cyanite.client.system.Headless;
import com.cyanite.client.system.Modules;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    // ...and outlines nothing: the block you're looking at isn't the picture's business.
    @Inject(method = "shouldRenderBlockOutline", at = @At("HEAD"), cancellable = true)
    private void cyanite$shotOutline(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
        if (CameraShot.taking()) cir.setReturnValue(false);
    }

    @Inject(method = {"render", "extract"}, at = @At("HEAD"), cancellable = true)
    private void cyanite$headless(CallbackInfo ci) {
        if (Headless.skipFrame()) ci.cancel();
    }

    // Cinematic's Camera bobbing: on even with View Bobbing off in Options, and scaled.
    @ModifyExpressionValue(method = {"renderLevel", "renderItemInHand"}, at = @At(value = "FIELD", opcode = org.objectweb.asm.Opcodes.GETFIELD,
        target = "Lnet/minecraft/client/renderer/state/OptionsRenderState;bobView:Z"))
    private boolean cyanite$cinematicBobs(boolean on) {
        return Cinematic.bobs(on);
    }

    // Cinematic's Smooth menus: the menu blur grows in with the backdrop.
    @ModifyExpressionValue(method = "extractOptions", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;getMenuBackgroundBlurriness()I"))
    private int cyanite$cinematicMenuBlur(int blur) {
        return Cinematic.menuBlur(blur);
    }

    // A CameraShot draws the world from its own camera first; your view is then drawn over it.
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;renderLevel()V"))
    private void cyanite$cameraShot(CallbackInfo ci) {
        CameraShot.beforeWorld((GameRenderer) (Object) this, Minecraft.getInstance().getDeltaTracker());
    }

    @Inject(method = "render", at = @At(value = "INVOKE", shift = At.Shift.AFTER, target = "Lnet/minecraft/client/renderer/GameRenderer;renderLevel()V"))
    private void cyanite$motionBlur(CallbackInfo ci) {
        com.cyanite.client.modules.render.MotionBlur blur = Modules.get(com.cyanite.client.modules.render.MotionBlur.class);
        if (blur != null) blur.apply();
        Cinematic.afterWorld();
        AcidMode.afterWorld();
    }

    // This frame's camera matrices, so 2D overlays like nametags can project world positions.
    @ModifyArg(method = "renderLevel", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/renderer/ProjectionMatrixBuffer;getBuffer(Lorg/joml/Matrix4f;)Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;"))
    private Matrix4f cyanite$captureMatrices(Matrix4f projection) {
        CameraRenderState camera = ((GameRenderer) (Object) this).gameRenderState().levelRenderState.cameraRenderState;
        if (!CameraShot.taking()) com.cyanite.client.render.Projection.capture(camera.pos, camera.viewRotationMatrix, projection);
        return projection;
    }

    // Acid Mode's sway: the world's view rolls gently, after the hurt shake (never where you aim).
    @WrapOperation(method = "renderLevel", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/renderer/GameRenderer;bobHurt(Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
    private void cyanite$acidSway(GameRenderer renderer, CameraRenderState camera, PoseStack poseStack, Operation<Void> original) {
        original.call(renderer, camera, poseStack);
        if (!CameraShot.taking()) AcidMode.sway(poseStack);
    }

    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void cyanite$noHurtCam(CameraRenderState camera, PoseStack poseStack, CallbackInfo ci) {
        if (Modules.get(NoHurtCam.class).isEnabled() || CameraShot.taking()) ci.cancel();
    }

    // A CameraShot's camera stands still, whatever your player's doing.
    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void cyanite$shotBob(CameraRenderState camera, PoseStack poseStack, CallbackInfo ci) {
        if (CameraShot.taking()) ci.cancel();
    }

    // Freecam: no first-person hand floating in front of a camera that isn't your player. Cinematic's Hide hand and CameraShot too.
    @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void cyanite$freecamHand(CallbackInfo ci) {
        Freecam freecam = Modules.get(Freecam.class);
        if (freecam != null && freecam.isActive() || Cinematic.hidesHand() || CameraShot.taking()) ci.cancel();
    }
}
