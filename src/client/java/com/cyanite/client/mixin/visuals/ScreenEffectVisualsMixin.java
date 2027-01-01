package com.cyanite.client.mixin.visuals;

import com.cyanite.client.visuals.LowFire;
import com.cyanite.client.visuals.TotemPop;
import com.cyanite.client.visuals.Visuals;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectVisualsMixin {
    @Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true)
    private void cyanite$totemPop(net.minecraft.client.renderer.state.level.PlayerRenderState state, PoseStack pose, float partialTick, SubmitNodeCollector collector, CallbackInfo ci) {
        if (Visuals.test(TotemPop.GROUP, () -> TotemPop.render(pose, collector))) ci.cancel();
    }

    @ModifyArg(method = "lambda$submitFire$0", index = 1, at = @At(value = "INVOKE", target = "Lorg/joml/Matrix4f;translate(FFF)Lorg/joml/Matrix4f;"))
    private static float cyanite$fireHeight(float y) {
        return y - LowFire.drop();
    }

    @ModifyArg(method = "buildFireQuad", index = 8, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;buildSpriteQuad(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lorg/joml/Matrix4f;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;FFFFFI)V"))
    private static int cyanite$fireAlpha(int color) {
        int alpha = Math.clamp(Math.round(LowFire.alpha((color >>> 24) / 255f) * 255), 0, 255);
        return alpha << 24 | color & 0xFFFFFF;
    }
}
