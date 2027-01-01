package com.cyanite.client.mixin;

import com.cyanite.client.system.Stealth;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Screens opening.
@Mixin(Gui.class)
public class GuiScreenMixin {
    // Stealth Mode: none of the client's own screens open, whatever tries to open them.
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void cyanite$stealthScreens(Screen screen, CallbackInfo ci) {
        if (Stealth.active() && Stealth.isClientScreen(screen)) ci.cancel();
    }

    // Cinematic's Smooth menus: a menu opening over the game fades its backdrop in.
    @Inject(method = "setScreen", at = @At("HEAD"))
    private void cyanite$cinematicMenu(Screen screen, CallbackInfo ci) {
        com.cyanite.client.modules.render.Cinematic.screenChanging(((Gui) (Object) this).screen(), screen);
    }
}
