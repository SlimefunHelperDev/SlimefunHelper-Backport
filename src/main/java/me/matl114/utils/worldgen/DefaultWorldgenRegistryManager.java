package me.matl114.utils.worldgen;

import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.tags.TagLoader;

/** Loads vanilla's default worldgen registries without using the connected world's registry packet. */
public final class DefaultWorldgenRegistryManager {
    private static final RegistryAccess.Frozen REGISTRIES = create();

    private DefaultWorldgenRegistryManager() {}

    public static RegistryAccess.Frozen registry() {
        return REGISTRIES;
    }

    private static RegistryAccess.Frozen create() {
        try (CloseableResourceManager resources = DefaultServerDataResources.create()) {
            LayeredRegistryAccess<RegistryLayer> combined = RegistryLayer.createRegistryAccess();
            List<net.minecraft.core.Registry.PendingTags<?>> pendingTags =
                    TagLoader.loadTagsForExistingRegistries(resources, combined.getLayer(RegistryLayer.STATIC));
            RegistryAccess.Frozen preceding = combined.getAccessForLoading(RegistryLayer.WORLDGEN);
            List<HolderLookup.RegistryLookup<?>> registryLookups =
                    TagLoader.buildUpdatedLookups(preceding, pendingTags);
            RegistryAccess.Frozen worldgen = RegistryDataLoader.load(
                            resources, registryLookups, RegistryDataLoader.WORLDGEN_REGISTRIES, Runnable::run)
                    .join();
            pendingTags.forEach(net.minecraft.core.Registry.PendingTags::apply);
            return combined.replaceFrom(RegistryLayer.WORLDGEN, worldgen).compositeAccess();
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to load default vanilla worldgen registries", exception);
        }
    }
}
