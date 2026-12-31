package com.cyanite.client.system;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.SwingAnimation;

/** The one place Cyanite swings the player's arm, since 26.3 changed how swinging works. */
public final class Swing {
    private Swing() {
    }

    public static void hand(Player player, InteractionHand hand) {
        player.swing(hand, SwingAnimation.DEFAULT, false);
    }
}
