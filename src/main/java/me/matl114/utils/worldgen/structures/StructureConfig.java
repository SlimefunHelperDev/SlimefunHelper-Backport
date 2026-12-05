package me.matl114.utils.worldgen.structures;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;

public final class StructureConfig {
    private static final Map<ResourceLocation, StructureConfig> VANILLA = createVanillaConfigs();

    private final ResourceLocation structureSetId;
    private final Set<ResourceLocation> structureIds;
    private final int salt;
    private final int spacing;
    private final int separation;
    private final RandomSpreadType spreadType;
    private final float frequency;
    private final StructurePlacement.FrequencyReductionMethod frequencyReductionMethod;

    private StructureConfig(
            ResourceLocation structureSetId,
            Set<ResourceLocation> structureIds,
            int salt,
            int spacing,
            int separation,
            RandomSpreadType spreadType,
            float frequency,
            StructurePlacement.FrequencyReductionMethod frequencyReductionMethod) {
        if (spacing <= separation || separation < 0) {
            throw new IllegalArgumentException("Structure spacing must be greater than separation");
        }
        if (frequency < 0.0F || frequency > 1.0F || Float.isNaN(frequency)) {
            throw new IllegalArgumentException("Structure frequency must be between 0 and 1");
        }
        this.structureSetId = Objects.requireNonNull(structureSetId);
        this.structureIds = Set.copyOf(structureIds);
        this.salt = salt;
        this.spacing = spacing;
        this.separation = separation;
        this.spreadType = Objects.requireNonNull(spreadType);
        this.frequency = frequency;
        this.frequencyReductionMethod = Objects.requireNonNull(frequencyReductionMethod);
    }

    public static StructureConfig of(
            ResourceLocation structureSetId,
            Set<ResourceLocation> structureIds,
            int salt,
            int spacing,
            int separation,
            RandomSpreadType spreadType) {
        return of(
                structureSetId,
                structureIds,
                salt,
                spacing,
                separation,
                spreadType,
                1.0F,
                StructurePlacement.FrequencyReductionMethod.DEFAULT);
    }

    public static StructureConfig of(
            ResourceLocation structureSetId,
            Set<ResourceLocation> structureIds,
            int salt,
            int spacing,
            int separation,
            RandomSpreadType spreadType,
            float frequency,
            StructurePlacement.FrequencyReductionMethod frequencyReductionMethod) {
        return new StructureConfig(
                structureSetId,
                structureIds,
                salt,
                spacing,
                separation,
                spreadType,
                frequency,
                frequencyReductionMethod);
    }

    public static Map<ResourceLocation, StructureConfig> vanillaConfigs() {
        return VANILLA;
    }

    private static Map<ResourceLocation, StructureConfig> createVanillaConfigs() {
        Map<ResourceLocation, StructureConfig> configs = new LinkedHashMap<>();
        configs.put(
                ResourceLocation.withDefaultNamespace("end_cities"),
                of(
                        ResourceLocation.withDefaultNamespace("end_cities"),
                        Set.of(ResourceLocation.withDefaultNamespace("end_city")),
                        10387313,
                        20,
                        11,
                        RandomSpreadType.TRIANGULAR));
        configs.put(
                ResourceLocation.withDefaultNamespace("ancient_cities"),
                of(
                        ResourceLocation.withDefaultNamespace("ancient_cities"),
                        Set.of(ResourceLocation.withDefaultNamespace("ancient_city")),
                        20083232,
                        24,
                        8,
                        RandomSpreadType.LINEAR));
        configs.put(
                ResourceLocation.withDefaultNamespace("trial_chambers"),
                of(
                        ResourceLocation.withDefaultNamespace("trial_chambers"),
                        Set.of(ResourceLocation.withDefaultNamespace("trial_chambers")),
                        94251327,
                        34,
                        12,
                        RandomSpreadType.LINEAR));
        configs.put(
                ResourceLocation.withDefaultNamespace("desert_pyramids"),
                of(
                        ResourceLocation.withDefaultNamespace("desert_pyramids"),
                        Set.of(ResourceLocation.withDefaultNamespace("desert_pyramid")),
                        14357617,
                        32,
                        8,
                        RandomSpreadType.LINEAR));
        configs.put(
                ResourceLocation.withDefaultNamespace("ruined_portals"),
                of(
                        ResourceLocation.withDefaultNamespace("ruined_portals"),
                        Set.of(
                                ResourceLocation.withDefaultNamespace("ruined_portal"),
                                ResourceLocation.withDefaultNamespace("ruined_portal_desert"),
                                ResourceLocation.withDefaultNamespace("ruined_portal_jungle"),
                                ResourceLocation.withDefaultNamespace("ruined_portal_swamp"),
                                ResourceLocation.withDefaultNamespace("ruined_portal_mountain"),
                                ResourceLocation.withDefaultNamespace("ruined_portal_ocean"),
                                ResourceLocation.withDefaultNamespace("ruined_portal_nether")),
                        34222645,
                        40,
                        15,
                        RandomSpreadType.LINEAR));
        configs.put(
                ResourceLocation.withDefaultNamespace("mineshafts"),
                of(
                        ResourceLocation.withDefaultNamespace("mineshafts"),
                        Set.of(
                                ResourceLocation.withDefaultNamespace("mineshaft"),
                                ResourceLocation.withDefaultNamespace("mineshaft_mesa")),
                        0,
                        1,
                        0,
                        RandomSpreadType.LINEAR,
                        0.004F,
                        StructurePlacement.FrequencyReductionMethod.LEGACY_TYPE_3));
        return Map.copyOf(configs);
    }

    public ResourceLocation structureSetId() {
        return structureSetId;
    }

    public Set<ResourceLocation> structureIds() {
        return structureIds;
    }

    public OptionalInt salt() {
        return OptionalInt.of(salt);
    }

    public int spacing() {
        return spacing;
    }

    public int separation() {
        return separation;
    }

    public RandomSpreadType spreadType() {
        return spreadType;
    }

    public float frequency() {
        return frequency;
    }

    public StructurePlacement.FrequencyReductionMethod frequencyReductionMethod() {
        return frequencyReductionMethod;
    }

    public boolean passesFrequencyReduction(long worldSeed, long chunkX, long chunkZ) {
        return frequency >= 1.0F
                || frequencyReductionMethod.shouldGenerate(
                        worldSeed, salt, Math.toIntExact(chunkX), Math.toIntExact(chunkZ), frequency);
    }

    public boolean containsStructure(ResourceLocation structureId) {
        return structureIds.contains(structureId);
    }

    StructureChunk getStartChunk(long seed, long regionX, long regionZ) {
        // regionX/Z are region indices, not chunk coordinates. Java long overflow
        // intentionally preserves the low 64 bits used by cubiomes' uint64_t math.
        JavaLegacyRandom random = new JavaLegacyRandom(seed + regionX * 341873128712L + regionZ * 132897987541L + salt);
        int range = spacing - separation;
        int offsetX = randomOffset(random, range);
        int offsetZ = randomOffset(random, range);
        return new StructureChunk(regionX * spacing + offsetX, regionZ * spacing + offsetZ);
    }

    private int randomOffset(JavaLegacyRandom random, int range) {
        if (spreadType == RandomSpreadType.TRIANGULAR) {
            return (random.nextInt(range) + random.nextInt(range)) / 2;
        }
        return random.nextInt(range);
    }

    record StructureChunk(long chunkX, long chunkZ) {}
}
