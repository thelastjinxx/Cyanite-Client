package com.cyanite.client.litematica;

import com.cyanite.client.modules.world.area.Region;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Map;

/** Stand-in while the 26.3 port has no Litematica support. The real one is LitematicaImpl.java.disabled. */
final class LitematicaImpl {
    static List<Litematica.Placement> placements() {
        return List.of();
    }

    static List<Region> selection() {
        return List.of();
    }

    static LongSet blocks(String key, BlockPos origin, long limit) {
        return null;
    }

    static Map<BlockPos, BlockState> states(String key, BlockPos origin, long limit) {
        return null;
    }
}
