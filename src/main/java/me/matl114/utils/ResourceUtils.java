package me.matl114.utils;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Predicate;
import me.matl114.plugins.MainPlugin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;

public class ResourceUtils {
    public static Set<ResourceLocation> lookupResources(
            ResourceManager resourceManager,
            String packId,
            String namespace,
            String prefix,
            String fileType,
            Predicate<String> pathPredicate) {
        Set<ResourceLocation> identifiers = new LinkedHashSet<>();
        for (var pack : resourceManager.listPacks().toList()) {
            if (pack.packId().equals(packId)) {
                pack.listResources(PackType.CLIENT_RESOURCES, namespace, prefix, (i, j) -> {
                    String realNamespace = i.getNamespace();
                    if (i.getPath().endsWith(fileType)) {
                        String realPath =
                                i.getPath().replaceFirst("^" + prefix + "/", "").replaceAll(fileType + "$", "");
                        if (pathPredicate.test(realPath)) {
                            identifiers.add(new ResourceLocation(realNamespace, realPath));
                        }
                    }
                });
            }
        }
        return identifiers;
    }

    public static Set<ResourceLocation> lookupOurModelResources(ResourceManager m, String prefix) {
        return ResourceUtils.lookupResources(
                m, MainPlugin.ID, MainPlugin.ID, "models", ".json", s -> s.startsWith(prefix));
    }

    public static Set<ResourceLocation> lookupOurTextureResources(ResourceManager m, String prefix) {
        return ResourceUtils.lookupResources(
                m, MainPlugin.ID, MainPlugin.ID, "textures", ".png", s -> s.startsWith(prefix));
    }

    public static ResourceLocation ofAtlasTexture(String type) {
        return ResourceLocation.withDefaultNamespace("textures/atlas/" + type + ".png");
    }
}
