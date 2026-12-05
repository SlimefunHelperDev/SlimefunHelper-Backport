package me.matl114.utils.worldgen.terrain;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.jetbrains.annotations.Nullable;

/** Exposes vanilla's protected per-block sample so a sampler can cover only some cell rows. */
final class TerrainNoiseSampler extends NoiseChunk {
    TerrainNoiseSampler(
            int horizontalCellCount,
            RandomState noiseConfig,
            int startBlockX,
            int startBlockZ,
            NoiseSettings shape,
            DensityFunctions.BeardifierOrMarker beardifying,
            NoiseGeneratorSettings settings,
            Aquifer.FluidPicker fluidLevelSampler) {
        super(
                horizontalCellCount,
                noiseConfig,
                startBlockX,
                startBlockZ,
                shape,
                beardifying,
                settings,
                fluidLevelSampler,
                Blender.empty());
    }

    @Nullable
    BlockState sample() {
        return getInterpolatedState();
    }
}
