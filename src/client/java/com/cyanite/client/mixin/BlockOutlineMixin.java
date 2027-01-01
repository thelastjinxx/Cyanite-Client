package com.cyanite.client.mixin;

import com.cyanite.client.modules.render.Cinematic;
import com.cyanite.client.visuals.BlockHighlight;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// The block outline: its colour and width (the second call; the first is High Contrast's dark backing), and Cinematic's gliding one.
@Mixin(LevelRenderer.class)
public class BlockOutlineMixin {
    @ModifyArg(method = "submitBlockOutline", index = 4, at = @At(value = "INVOKE", ordinal = 1,
        target = "Lnet/minecraft/client/renderer/LevelRenderer;submitHitOutline(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/state/level/BlockOutlineRenderState;IFZ)V"))
    private int cyanite$outlineColor(int color) {
        return BlockHighlight.color(Cinematic.outlineColor(color));
    }

    @ModifyArg(method = "submitBlockOutline", index = 5, at = @At(value = "INVOKE", ordinal = 1,
        target = "Lnet/minecraft/client/renderer/LevelRenderer;submitHitOutline(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/state/level/BlockOutlineRenderState;IFZ)V"))
    private float cyanite$outlineWidth(float width) {
        return BlockHighlight.width(width);
    }

    // Drawn where the glide has got to, still with the game's own lines (so walls hide it as usual).
    @Inject(method = "submitHitOutline", at = @At("HEAD"), cancellable = true)
    private void cyanite$glideOutline(PoseStack poseStack, SubmitNodeCollector collector, RenderType type, BlockOutlineRenderState state,
                                      int color, float width, boolean afterTerrain, CallbackInfo ci) {
        if (SharedConstants.DEBUG_SHAPES || !Cinematic.drawsOutline() || !Cinematic.hasOutline() || state.shape().isEmpty()) return;
        // The pose is already at the outlined block, so the box is placed relative to it.
        var pos = state.pos();
        collector.submitCustomGeometry(poseStack, type, (pose, lines) ->
            Cinematic.drawOutline(pose, lines, pos.getX(), pos.getY(), pos.getZ(), state.shape(), color, width));
        ci.cancel();
    }
}
