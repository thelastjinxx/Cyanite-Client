package com.cyanite.client.system;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.SwingAnimation;

/** The one place Cyanite swings the player's arm, since 26.3 changed how swinging works. */
public final class Swing {
    private Swing() {
    }

    /** An attack or mining swing: the arm moves and the server is told, as the game's own attack does. */
    public static void punch(LocalPlayer player, InteractionHand hand) {
        hand(player, hand);
        player.connection.send(ServerboundPunchPacket.INSTANCE);
    }

    /** After using an item: only the arm moves, the server works that swing out itself. */
    public static void hand(Player player, InteractionHand hand) {
        player.swing(hand, SwingAnimation.DEFAULT, false);
    }
}
