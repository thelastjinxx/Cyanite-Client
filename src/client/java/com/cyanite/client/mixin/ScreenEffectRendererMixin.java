package com.cyanite.client.mixin;

import com.cyanite.client.modules.movement.BoatFly;
import com.cyanite.client.modules.render.SmallTotem;
import com.cyanite.client.render.CameraShot;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.cyanite.client.system.Modules;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectRendererMixin {
    // A CameraShot's picture has no fire, water or in-a-block overlay from your player.
    @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
    private void cyanite$shotEffects(CallbackInfo ci) {
        if (CameraShot.taking()) ci.cancel();
    }

    // Small Totem: the totem that flies up when one pops, scaled down where it's sized.
    @WrapOperation(method = "renderItemActivationAnimation", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"))
    private void cyanite$smallTotem(PoseStack pose, float x, float y, float z, Operation<Void> original) {
        SmallTotem small = Modules.get(SmallTotem.class);
        float f = small != null ? small.factor() : 1;
        original.call(pose, x * f, y * f, z * f);
    }
}
