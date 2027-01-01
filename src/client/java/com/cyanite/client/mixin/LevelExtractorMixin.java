package com.cyanite.client.mixin;

import com.cyanite.client.modules.render.Cinematic;
import com.cyanite.client.render.CameraShot;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Cinematic's block outline: once a frame, the block the game picked to outline (or none) sets where it glides to.
@Mixin(LevelExtractor.class)
public class LevelExtractorMixin {
    @Inject(method = "extractBlockOutline", at = @At("TAIL"))
    private void cyanite$aimOutline(Camera camera, LevelRenderState state, CallbackInfo ci) {
        if (CameraShot.taking()) return;
        BlockOutlineRenderState outline = state.blockOutlineRenderState;
        Cinematic.aimOutline(outline == null ? null : outline.pos(), outline == null ? null : outline.shape());
    }
}
