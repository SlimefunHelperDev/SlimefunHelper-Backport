package me.matl114.utils.worldgen;

import java.util.List;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.server.packs.resources.MultiPackResourceManager;

/** Creates a resource manager containing only the built-in vanilla server-data pack. */
public final class DefaultServerDataResources {
    private DefaultServerDataResources() {}

    public static CloseableResourceManager create() {
        PackResources vanillaPack = ServerPacksSource.createVanillaPackSource().fullResources();
        return new MultiPackResourceManager(PackType.SERVER_DATA, List.of(vanillaPack));
    }
}
