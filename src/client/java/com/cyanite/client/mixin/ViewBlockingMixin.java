package com.cyanite.client.mixin;

import com.cyanite.client.modules.movement.BoatFly;
import com.cyanite.client.system.Modules;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Boat Fly's Noclip: no dark in-a-block screen while you drive through walls, so you can see where you're going.
@Mixin(LevelExtractor.class)
public class ViewBlockingMixin {
    @Inject(method = "getViewBlockingState", at = @At("HEAD"), cancellable = true)
    private static void cyanite$noclipView(LocalPlayer player, Frustum frustum, CallbackInfoReturnable<BlockState> cir) {
        BoatFly boatFly = Modules.get(BoatFly.class);
        if (boatFly != null && boatFly.noclipping()) cir.setReturnValue(null);
    }
}
