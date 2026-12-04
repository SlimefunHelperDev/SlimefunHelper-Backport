package me.matl114.hacks.utils.resource;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;
import me.matl114.SlimefunHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackMetadataResources;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.world.flag.FeatureFlagSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Supplies the on-disk SlimefunHelper resource root as a vanilla pack. */
public final class LocalAssetsResourcePackProvider implements RepositorySource {
    public static final String PACK_ID = "slimefunhelper-local-assets";
    private static final String DEFAULT_NAMESPACE = SlimefunHelper.MOD_ID;
    private static final Logger LOGGER = LoggerFactory.getLogger(LocalAssetsResourcePackProvider.class);
    private static final PackSelectionConfig POSITION = new PackSelectionConfig(true, Pack.Position.BOTTOM, true);
    private final Path root;

    public LocalAssetsResourcePackProvider(Path gameDirectory) {
        this.root = gameDirectory.resolve(SlimefunHelper.MOD_ID);
    }

    @Override
    public void loadPacks(Consumer<Pack> profileAdder) {
        Path assetsRoot = root.resolve(PackType.CLIENT_RESOURCES.getDirectory());
        try {
            Files.createDirectories(assetsRoot);
        } catch (IOException exception) {
            LOGGER.warn("Unable to create local resource directory {}", root, exception);
            return;
        }
        copyBundledCustomAssets(assetsRoot);

        PackLocationInfo info = new PackLocationInfo(
                PACK_ID, Component.literal("SlimefunHelper local assets"), PackSource.DEFAULT, Optional.empty());
        Pack.ResourcesSupplier factory = new Pack.ResourcesSupplier() {
            @Override
            public PackMetadataResources openMetadata(PackLocationInfo location) {
                return new PathPackResources(location, root);
            }

            @Override
            public Stream<PackResources> openResources(PackLocationInfo location, Pack.Metadata ignoredMetadata) {
                return Stream.of(new PathPackResources(location, root));
            }
        };
        Pack.Metadata metadata = new Pack.Metadata(
                Component.literal("Files in the Minecraft game directory"),
                PackCompatibility.COMPATIBLE,
                FeatureFlagSet.of(),
                List.of());
        profileAdder.accept(new Pack(info, factory, metadata, POSITION));
    }

    private static void copyBundledCustomAssets(Path assetsRoot) {
        FabricLoader.getInstance().getModContainer(DEFAULT_NAMESPACE).ifPresent(container -> {
            for (Path modRoot : container.getRootPaths()) {
                Path bundledAssets = modRoot.resolve("assets").resolve(DEFAULT_NAMESPACE);
                if (!Files.isDirectory(bundledAssets)) continue;
                try (var categories = Files.list(bundledAssets)) {
                    for (Path category : categories.filter(Files::isDirectory).toList()) {
                        Path custom = category.resolve("custom");
                        if (!Files.isDirectory(custom)) continue;
                        try (var files = Files.walk(custom)) {
                            for (Path source :
                                    files.filter(Files::isRegularFile).toList()) {
                                Path destination = assetsRoot
                                        .resolve(DEFAULT_NAMESPACE)
                                        .resolve(category.getFileName().toString())
                                        .resolve("custom")
                                        .resolve(custom.relativize(source).toString());
                                try {
                                    Files.createDirectories(destination.getParent());
                                    Files.copy(source, destination);
                                } catch (FileAlreadyExistsException ignored) {
                                    // User-supplied assets always take precedence.
                                } catch (IOException exception) {
                                    LOGGER.warn(
                                            "Unable to copy bundled asset {} to {}", source, destination, exception);
                                }
                            }
                        }
                    }
                } catch (IOException exception) {
                    LOGGER.warn("Unable to inspect bundled assets in {}", bundledAssets, exception);
                }
            }
        });
    }
}
