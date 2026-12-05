package me.matl114.utils.worldgen.structures;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import me.matl114.utils.worldgen.DefaultWorldgenRegistryManager;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * Resolves the per-generation-step structure index used by vanilla's
 * {@code ChunkGenerator.applyBiomeDecoration} random stream.
 */
public final class StructureDecorationIndex {
    private StructureDecorationIndex() {}

    public static Map<ResourceLocation, Index> collectDefault() {
        return collect(DefaultWorldgenRegistryManager.registry());
    }

    public static Map<ResourceLocation, Index> collect(HolderLookup.Provider registries) {
        HolderLookup<Structure> structures = registries.lookupOrThrow(Registries.STRUCTURE);
        Map<GenerationStep.Decoration, Integer> nextIndex = new EnumMap<>(GenerationStep.Decoration.class);
        Map<ResourceLocation, Index> result = new LinkedHashMap<>();
        structures.listElements().forEachOrdered(entry -> {
            Structure structure = entry.value();
            GenerationStep.Decoration step = structure.step();
            int index = nextIndex.getOrDefault(step, 0);
            ResourceLocation id = entry.key().location();
            result.put(id, new Index(step.ordinal(), index));
            nextIndex.put(step, index + 1);
        });
        return Map.copyOf(result);
    }

    public record Index(int generationStep, int structureIndex) {}
}
