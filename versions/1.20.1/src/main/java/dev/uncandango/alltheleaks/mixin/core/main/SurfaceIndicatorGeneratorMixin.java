package dev.uncandango.alltheleaks.mixin.core.main;

import com.gregtechceu.gtceu.api.data.worldgen.generator.indicators.SurfaceIndicatorGenerator;
import com.gregtechceu.gtceu.api.data.worldgen.ores.OreIndicatorPlacer;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.uncandango.alltheleaks.mixin.core.accessor.BulkSectionAccessAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;

@Mixin(value = SurfaceIndicatorGenerator.class, remap = false)
public class SurfaceIndicatorGeneratorMixin {

    /** The placers are cached, so they take the level of the chunk they are placed in, as GTCEu 8 does */
    @WrapMethod(method = "createPlacer")
    private OreIndicatorPlacer atl$useLevelOfPlacedChunk(WorldGenLevel level, List<BlockPos> positionsWithoutY,
            BlockState blockState, Operation<OreIndicatorPlacer> original) {
        return access -> {
            var currentLevel = (WorldGenLevel) ((BulkSectionAccessAccessor) access).atl$getLevel();
            original.call(currentLevel, positionsWithoutY, blockState).placeIndicators(access);
        };
    }
}
