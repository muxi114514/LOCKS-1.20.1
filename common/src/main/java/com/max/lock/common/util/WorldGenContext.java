package com.max.lock.common.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.WorldGenRegion;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;







public final class WorldGenContext {
    private WorldGenContext() {
    }

    



    // The region the current worldgen thread last placed a block in. Held weakly: a WorldGenRegion
    // holds every chunk around the one being generated, and worldgen threads live as long as the
    // server, so a strong reference here kept one region's chunks per thread in memory after they
    // unloaded (about 100 LevelChunks on a busy server). Once the generation step is done nothing
    // else holds the region, so it and its chunks can be collected.
    private static final ThreadLocal<WeakReference<WorldGenRegion>> CURRENT_REGION = new ThreadLocal<>();

    // Remembers the region this thread is generating in (called from WorldGenRegion.setBlock).
    public static void set(WorldGenRegion region) {
        WeakReference<WorldGenRegion> ref = CURRENT_REGION.get();
        // setBlock runs for every block, so only make a new reference when the region changes
        if (ref == null || ref.get() != region)
            CURRENT_REGION.set(new WeakReference<>(region));
    }

    // The region this thread is generating in, if it is still alive and covers the given block's
    // chunk. A region left over from earlier generation on this thread doesn't count: asking it for
    // a chunk outside its area is an error.
    @Nullable
    public static WorldGenRegion get(BlockPos pos) {
        WeakReference<WorldGenRegion> ref = CURRENT_REGION.get();
        WorldGenRegion region = ref == null ? null : ref.get();
        if (region == null)
            return null;
        if (!region.hasChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ())))
            return null;
        return region;
    }
}
