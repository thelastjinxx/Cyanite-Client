package com.cyanite.client.mixin.visuals;

import com.cyanite.client.visuals.TimeChanger;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Time Changer: the time of day your own world's clock reports, which its sky, sun, moon and daylight all follow.
// The clock counts on its own field, so the real time keeps counting underneath.
@Mixin(targets = "net.minecraft.client.ClientClockManager$ClientClockInstance")
public class ClockVisualsMixin {
    @ModifyReturnValue(method = "totalTicks", at = @At("RETURN"))
    private long cyanite$timeChanger(long time) {
        return TimeChanger.dayTime(time);
    }
}
