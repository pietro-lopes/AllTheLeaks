package dev.uncandango.alltheleaks.leaks.client.mods.codechickenlib;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LightChunk;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

// Newer versions of Minecraft have EmptyBlockAndTintGetter for this
public enum EmptyLevel implements BlockAndTintGetter, LightChunkGetter {
    INSTANCE;

    private final LevelLightEngine lightEngine = new LevelLightEngine(this, false, false);

    @Override
    public float getShade(Direction direction, boolean shade) {
        return 1.0F;
    }

    @Override
    public LevelLightEngine getLightEngine() {
        return lightEngine;
    }

    @Override
    public int getBlockTint(BlockPos pos, ColorResolver resolver) {
        return -1;
    }

    @Override
    @Nullable
    public BlockEntity getBlockEntity(BlockPos pos) {
        return null;
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return EmptyBlockGetter.INSTANCE.getBlockState(pos);
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return EmptyBlockGetter.INSTANCE.getFluidState(pos);
    }

    @Override
    public int getHeight() {
        return 0;
    }

    @Override
    public int getMinBuildHeight() {
        return 0;
    }

    @Override
    @Nullable
    public LightChunk getChunkForLighting(int chunkX, int chunkZ) {
        return null;
    }

    @Override
    public BlockGetter getLevel() {
        return this;
    }
}
