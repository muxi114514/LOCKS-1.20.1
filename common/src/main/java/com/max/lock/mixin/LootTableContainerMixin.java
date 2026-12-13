package com.max.lock.mixin;

import com.max.lock.common.config.LocksConfig;
import com.max.lock.common.util.LocksUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;








@Mixin(RandomizableContainerBlockEntity.class)
public abstract class LootTableContainerMixin {

    @Shadow
    protected ResourceLocation lootTable;

    @Unique
    private static final RandomSource locks$rng = RandomSource.create();



    @Inject(method = "setLootTable(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Lnet/minecraft/resources/ResourceLocation;)V",
            at = @At("TAIL"))
    private static void locks$onSetLootTable(BlockGetter level, RandomSource random,
            BlockPos pos, ResourceLocation lootTable, CallbackInfo ci) {
        if (!(level instanceof WorldGenRegion region))
            return;
        if (lootTable == null)
            return;

        LocksConfig.LootTableRule rule = LocksConfig.findLootTableRule(lootTable);
        if (rule == null)
            return;
        if (!LocksUtil.chance(locks$rng, rule.chance))
            return;

        ChunkAccess chunk = region.getChunk(pos);
        LocksUtil.lockChunkByLootTable(region, pos, locks$rng, chunk, rule);
    }



    @Inject(method = "tryLoadLootTable", at = @At("RETURN"))
    private void locks$onTryLoadLootTable(CompoundTag tag, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue())
            return;
        if (this.lootTable == null)
            return;

        // only during worldgen, and only if this thread's region covers the chest's chunk
        BlockPos pos = ((BlockEntity) (Object) this).getBlockPos();
        WorldGenRegion region = com.max.lock.common.util.WorldGenContext.get(pos);
        if (region == null)
            return;

        LocksConfig.LootTableRule rule = LocksConfig.findLootTableRule(this.lootTable);
        if (rule == null)
            return;
        if (!LocksUtil.chance(locks$rng, rule.chance))
            return;

        ChunkAccess chunk = region.getChunk(pos);
        LocksUtil.lockChunkByLootTable(region, pos, locks$rng, chunk, rule);
    }
}
