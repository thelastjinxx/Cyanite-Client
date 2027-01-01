package com.cyanite.client.mixin.visuals;

import com.cyanite.client.visuals.Combat;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Attack animations "On misses too": a swing that hit nothing.
@Mixin(LivingEntity.class)
public class SwingVisualsMixin {
    @Inject(method = "swing", at = @At("HEAD"))
    private void cyanite$visualsSwing(InteractionHand hand, SwingAnimation animation, boolean send, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof LocalPlayer && hand == InteractionHand.MAIN_HAND) Combat.swung();
    }
}
