package com.cyanite.client.modules.render.seedxray;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.dimension.LevelStem;
import org.jspecify.annotations.Nullable;

import java.util.Set;

/** Switched off in the 26.3 port; the full version is in the .java.disabled file beside this. */
public final class Predictor {
    public static final int TILE = 4;

    /** What the game wants predicted. Swapped whole, so the thread always sees one consistent request. */
    public record Request(long seed, ResourceKey<LevelStem> dimension, Set<Block> blocks, int centerX, int centerZ, int radius) {
        boolean sameWorld(@Nullable Request other) {
            return other != null && other.seed == seed && other.dimension.equals(dimension);
        }

        boolean sameTarget(@Nullable Request other) {
            return sameWorld(other) && other.blocks.equals(blocks);
        }
    }
    /** One chunk's predicted blocks: packed positions (BlockPos.asLong) and what's at each. */
    public record Found(long[] positions, Block[] blocks) {
    }
    public void want(@Nullable Request next) {
    }

    public @Nullable Found found(int chunkX, int chunkZ) {
        return null;
    }

    public @Nullable Throwable takeFailure() {
        return null;
    }

    public String status() {
        return "not on 26.3 yet";
    }

    public int pendingTiles() {
        return 0;
    }

    public long tileMillis() {
        return 0;
    }

    public int failedFeatures() {
        return 0;
    }

    public String failures() {
        return "";
    }
}
