package com.cyanite.client.mixin.visuals;

import com.cyanite.client.visuals.TotemPop;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Totem Pop: a totem has just popped.
@Mixin(LocalPlayer.class)
public class TotemStartMixin {
    @Inject(method = "displayItemActivation", at = @At("HEAD"))
    private void cyanite$totemStart(ItemStack stack, CallbackInfo ci) {
        TotemPop.start(stack);
    }
}
