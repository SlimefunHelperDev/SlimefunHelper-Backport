package me.matl114.renderer.text;

import com.mojang.blaze3d.font.GlyphProvider;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;
import java.util.stream.Stream;
import me.matl114.plugins.MainPlugin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.gui.font.GlyphStitcher;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EffectGlyph;
import net.minecraft.client.gui.font.providers.GlyphProviderDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;

public final class LocalFontTextDrawer extends ResourceFontTextDrawer implements AutoCloseable {
    private static final AtomicLong FONT_INSTANCES = new AtomicLong();
    private static final Identifier FONT_LOCATION = MainPlugin.identifier("local-font.ttf");
    private static final net.minecraft.network.chat.FontDescription.Resource UNICODE_FONT_SOURCE =
            new net.minecraft.network.chat.FontDescription.Resource(CustomFontTextDrawer.UNICODE_FONT_ID);
    public static final float DEFAULT_FONT_SIZE = 11.0F;
    private static final float OVERSAMPLE = 4.0F;
    private static final net.minecraft.client.gui.font.providers.TrueTypeGlyphProviderDefinition.Shift SHIFT =
            new net.minecraft.client.gui.font.providers.TrueTypeGlyphProviderDefinition.Shift(0.0F, 1.0F);

    private final FontSet storage;
    private final GlyphProvider provider;
    private final float textHeight;

    public LocalFontTextDrawer(Path path) {
        this(path, DEFAULT_FONT_SIZE);
    }

    public LocalFontTextDrawer(Path path, float fontSize) {
        this(load(path, fontSize, MainPlugin.identifier("local-font/" + FONT_INSTANCES.getAndIncrement())));
    }

    private LocalFontTextDrawer(LoadedFont loadedFont) {
        super(loadedFont.renderer(), loadedFont.fontId());
        this.storage = loadedFont.storage();
        this.provider = loadedFont.provider();
        this.textHeight = loadedFont.fontSize();
    }

    @Override
    public float getTextHeight() {
        return textHeight;
    }

    @Override
    public void close() {
        storage.close();
        provider.close();
    }

    private static LoadedFont load(Path path, float fontSize, Identifier fontId) {
        if (path == null || !Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Font file does not exist: " + path);
        }

        try {
            Minecraft client = Minecraft.getInstance();
            GlyphProviderDefinition loader =
                    new net.minecraft.client.gui.font.providers.TrueTypeGlyphProviderDefinition(
                            FONT_LOCATION, fontSize, OVERSAMPLE, SHIFT, "");
            GlyphProvider provider = loader.unpack()
                    .left()
                    .orElseThrow(() -> new IllegalStateException("Failed to create TTF loader"))
                    .load(new LocalFontResourceManager(client.getResourceManager(), FONT_LOCATION, path));
            FontSet storage = new FontSet(new GlyphStitcher(client.getTextureManager(), fontId));
            storage.reload(
                    List.of(new GlyphProvider.Conditional(
                            provider, net.minecraft.client.gui.font.FontOption.Filter.ALWAYS_PASS)),
                    Set.of());
            Font renderer = new Font(new LocalGlyphsProvider(fontId, provider, storage, client.font.provider));
            return new LoadedFont(fontId, provider, storage, renderer, fontSize);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load local font: " + path, e);
        }
    }

    public static List<FontFile> scanFonts() {
        Set<Path> roots = new HashSet<>();
        String userHome = System.getProperty("user.home", "");
        String javaHome = System.getProperty("java.home", "");
        String systemRoot = System.getenv("SystemRoot");

        addRoot(roots, Path.of(javaHome, "lib", "fonts"));
        switch (Util.getPlatform()) {
            case WINDOWS -> {
                addRoot(roots, Path.of(userHome, "AppData", "Local", "Microsoft", "Windows", "Fonts"));
                if (systemRoot != null) addRoot(roots, Path.of(systemRoot, "Fonts"));
            }
            case OSX -> {
                addRoot(roots, Path.of(userHome, "Library", "Fonts"));
                addRoot(roots, Path.of("/System/Library/Fonts"));
            }
            default -> {
                addRoot(roots, Path.of(userHome, ".local", "share", "fonts"));
                addRoot(roots, Path.of(userHome, ".fonts"));
                addRoot(roots, Path.of("/usr/share/fonts"));
            }
        }

        Map<String, FontFile> fonts = new HashMap<>();
        Set<Path> visited = new HashSet<>();
        for (Path root : roots) {
            if (!Files.isDirectory(root)) continue;
            try (Stream<Path> paths = Files.walk(root)) {
                paths.filter(Files::isRegularFile)
                        .filter(LocalFontTextDrawer::isTtf)
                        .map(Path::toAbsolutePath)
                        .map(Path::normalize)
                        .filter(visited::add)
                        .map(LocalFontTextDrawer::inspect)
                        .filter(Objects::nonNull)
                        .forEach(
                                font -> fonts.putIfAbsent(font.displayName().toLowerCase(java.util.Locale.ROOT), font));
            } catch (IOException ignored) {
            }
        }
        List<FontFile> result = new ArrayList<>(fonts.values());
        result.sort(Comparator.comparing(FontFile::displayName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(font -> font.path().toString(), String.CASE_INSENSITIVE_ORDER));
        return List.copyOf(result);
    }

    public static Optional<FontFile> findFont(String selection) {
        if (selection == null || selection.isBlank()) return Optional.empty();
        String normalized = selection.trim();
        try {
            Path path = Path.of(normalized).toAbsolutePath().normalize();
            if (Files.isRegularFile(path) && isTtf(path)) {
                return Optional.ofNullable(inspect(path));
            }
        } catch (InvalidPathException ignored) {
        }
        List<FontFile> fonts = scanFonts();
        Optional<FontFile> exactName = fonts.stream()
                .filter(font -> font.displayName().equalsIgnoreCase(normalized))
                .findFirst();
        if (exactName.isPresent()) return exactName;
        return fonts.stream()
                .filter(font -> font.path().getFileName().toString().equalsIgnoreCase(normalized)
                        || font.family().equalsIgnoreCase(normalized))
                .findFirst();
    }

    private static FontFile inspect(Path path) {
        try {
            java.awt.Font font = java.awt.Font.createFont(java.awt.Font.TRUETYPE_FONT, path.toFile());
            String family = font.getFamily();
            int fontStyle = font.getStyle();
            String style = fontStyle == (java.awt.Font.BOLD | java.awt.Font.ITALIC)
                    ? "Bold Italic"
                    : fontStyle == java.awt.Font.BOLD
                            ? "Bold"
                            : fontStyle == java.awt.Font.ITALIC ? "Italic" : "Regular";
            return new FontFile(family, style, path);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static boolean isTtf(Path path) {
        String name = path.getFileName().toString().toLowerCase(java.util.Locale.ROOT);
        return name.endsWith(".ttf");
    }

    private static void addRoot(Set<Path> roots, Path path) {
        if (path != null) roots.add(path.toAbsolutePath().normalize());
    }

    public record FontFile(String family, String style, Path path) {
        public String displayName() {
            return family + " " + style;
        }

        @Override
        public String toString() {
            return displayName() + " (" + path + ")";
        }
    }

    private record LoadedFont(
            Identifier fontId, GlyphProvider provider, FontSet storage, Font renderer, float fontSize) {}

    private static final class LocalGlyphsProvider implements Font.Provider {
        private final Identifier fontId;
        private final IntSet providedGlyphs;
        private final FontSet storage;
        private final Font.Provider fallbackFonts;
        private final GlyphSource localGlyphs;
        private final GlyphSource localGlyphsWithFallback;

        private LocalGlyphsProvider(
                Identifier fontId, GlyphProvider font, FontSet storage, Font.Provider fallbackFonts) {
            this.fontId = fontId;
            this.providedGlyphs = font.getSupportedGlyphs();
            this.storage = storage;
            this.fallbackFonts = fallbackFonts;
            this.localGlyphs = storage.source(false);
            this.localGlyphsWithFallback = new GlyphSource() {
                @Override
                public BakedGlyph getGlyph(int codePoint) {
                    return providedGlyphs.contains(codePoint)
                            ? localGlyphs.getGlyph(codePoint)
                            : fallbackFonts.glyphs(UNICODE_FONT_SOURCE).getGlyph(codePoint);
                }

                @Override
                public BakedGlyph getRandomGlyph(RandomSource random, int width) {
                    return localGlyphs.getRandomGlyph(random, width);
                }
            };
        }

        @Override
        public GlyphSource glyphs(FontDescription source) {
            if (!(source instanceof net.minecraft.network.chat.FontDescription.Resource fontSource)
                    || !fontId.equals(fontSource.id())) {
                return fallbackFonts.glyphs(source);
            }

            return localGlyphsWithFallback;
        }

        @Override
        public EffectGlyph effect() {
            return storage.whiteGlyph();
        }
    }

    private static final class LocalFontResourceManager implements ResourceManager {
        private final ResourceManager delegate;
        private final Identifier resourceId;
        private final Path path;
        private final PackResources pack;

        private LocalFontResourceManager(ResourceManager delegate, Identifier location, Path path) {
            this.delegate = delegate;
            this.resourceId = location.withPrefix("font/");
            this.path = path;
            this.pack = new LocalFontResourcePack(resourceId, path);
        }

        @Override
        public Set<String> getNamespaces() {
            Set<String> namespaces = new HashSet<>(delegate.getNamespaces());
            namespaces.add(resourceId.getNamespace());
            return namespaces;
        }

        @Override
        public java.util.Optional<Resource> getResource(Identifier id) {
            if (resourceId.equals(id)) return Optional.of(new Resource(pack, IoSupplier.create(path)));
            return delegate.getResource(id);
        }

        @Override
        public List<Resource> getResourceStack(Identifier id) {
            if (resourceId.equals(id)) {
                List<Resource> resources = new ArrayList<>(delegate.getResourceStack(id));
                resources.add(new Resource(pack, IoSupplier.create(path)));
                return resources;
            }
            return delegate.getResourceStack(id);
        }

        @Override
        public Map<Identifier, Resource> listResources(
                String startingPath, Predicate<Identifier> allowedPathPredicate) {
            Map<Identifier, Resource> resources =
                    new java.util.HashMap<>(delegate.listResources(startingPath, allowedPathPredicate));
            if (resourceId.getPath().startsWith(startingPath) && allowedPathPredicate.test(resourceId)) {
                resources.put(resourceId, new Resource(pack, IoSupplier.create(path)));
            }
            return resources;
        }

        @Override
        public Map<Identifier, List<Resource>> listResourceStacks(
                String startingPath, Predicate<Identifier> allowedPathPredicate) {
            Map<Identifier, List<Resource>> resources =
                    new java.util.HashMap<>(delegate.listResourceStacks(startingPath, allowedPathPredicate));
            if (resourceId.getPath().startsWith(startingPath) && allowedPathPredicate.test(resourceId)) {
                List<Resource> matches = new ArrayList<>(resources.getOrDefault(resourceId, List.of()));
                matches.add(new Resource(pack, IoSupplier.create(path)));
                resources.put(resourceId, matches);
            }
            return resources;
        }

        @Override
        public Stream<PackResources> listPacks() {
            return Stream.concat(delegate.listPacks(), Stream.of(pack));
        }
    }

    private static final class LocalFontResourcePack implements PackResources {
        private final Identifier resourceId;
        private final Path path;

        private static final PackLocationInfo INFO = new PackLocationInfo(
                "slimefunhelper-local-font",
                Component.literal("SlimefunHelper local font"),
                PackSource.DEFAULT,
                Optional.empty());

        private LocalFontResourcePack(Identifier resourceId, Path path) {
            this.resourceId = resourceId;
            this.path = path;
        }

        @Override
        public IoSupplier<InputStream> getRootResource(String... segments) {
            return null;
        }

        @Override
        public IoSupplier<InputStream> getResource(PackType type, Identifier id) {
            return type == PackType.CLIENT_RESOURCES && resourceId.equals(id) ? IoSupplier.create(path) : null;
        }

        @Override
        public void listResources(
                PackType type, String namespace, String prefix, PackResources.ResourceOutput consumer) {
            if (type == PackType.CLIENT_RESOURCES
                    && resourceId.getNamespace().equals(namespace)
                    && resourceId.getPath().startsWith(prefix)) {
                consumer.accept(resourceId, IoSupplier.create(path));
            }
        }

        @Override
        public Set<String> getNamespaces(PackType type) {
            return Set.of("slimefunhelper");
        }

        @Override
        public <T> T getMetadataSection(net.minecraft.server.packs.metadata.MetadataSectionType<T> metadataSerializer) {
            return null;
        }

        @Override
        public PackLocationInfo location() {
            return INFO;
        }

        @Override
        public void close() {}
    }
}
