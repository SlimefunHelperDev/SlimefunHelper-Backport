package me.matl114.renderer.text;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.gui.Font.PreparedText;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.StringDecomposer;
import org.joml.Matrix4f;

public class ResourceFontTextDrawer extends VanillaTextDrawer {
    private final Identifier fontId;
    private final Style fontStyle;

    public ResourceFontTextDrawer(Identifier fontId) {
        this(Minecraft.getInstance().font, fontId);
    }

    public ResourceFontTextDrawer(net.minecraft.client.gui.Font delegate, Identifier fontId) {
        super(delegate);
        this.fontId = fontId;
        this.fontStyle = Style.EMPTY.withFont(new FontDescription.Resource(fontId));
    }

    public Identifier fontId() {
        return fontId;
    }

    @Override
    public float getTextHeight() {
        return fontHeight();
    }

    public float getTextYOffset() {
        return getTextHeight() - fontHeight();
    }

    @Override
    public int getWidth(String text) {
        return text == null ? 0 : (int) Math.ceil(delegate.getSplitter().stringWidth(formattedString(text, false)));
    }

    @Override
    public int getWidth(FormattedText text) {
        return (int) Math.ceil(delegate.getSplitter().stringWidth(withFont(text)));
    }

    @Override
    public int getWidth(FormattedCharSequence text) {
        return (int) Math.ceil(delegate.getSplitter().stringWidth(withFont(text)));
    }

    @Override
    public String trimToWidth(String text, int maxWidth, boolean backwards) {
        return backwards
                ? delegate.getSplitter().plainTailByWidth(text, maxWidth, fontStyle)
                : delegate.getSplitter().plainHeadByWidth(text, maxWidth, fontStyle);
    }

    @Override
    public String trimToWidth(String text, int maxWidth) {
        return delegate.getSplitter().plainHeadByWidth(text, maxWidth, fontStyle);
    }

    @Override
    public FormattedText trimToWidth(FormattedText text, int width) {
        return delegate.getSplitter().headByWidth(withFont(text), width, fontStyle);
    }

    @Override
    public PreparedText prepare(String text, float x, float y, int color, boolean shadow, int backgroundColor) {
        if (text == null) {
            return null;
        }
        return delegate.prepareText(formattedString(text, true), x, y, color, shadow, false, backgroundColor);
    }

    @Override
    public PreparedText prepare(
            FormattedCharSequence text,
            float x,
            float y,
            int color,
            boolean shadow,
            boolean trackEmpty,
            int backgroundColor) {
        return delegate.prepareText(withFont(text), x, y, color, shadow, trackEmpty, backgroundColor);
    }

    @Override
    public void draw(
            String text,
            float x,
            float y,
            int color,
            boolean shadow,
            Matrix4f matrix,
            MultiBufferSource vertexConsumers,
            DisplayMode layerType,
            int backgroundColor,
            int light) {
        if (text != null) {
            delegate.drawInBatch(
                    formattedString(text, true),
                    x,
                    y,
                    color,
                    shadow,
                    matrix,
                    vertexConsumers,
                    layerType,
                    backgroundColor,
                    light);
        }
    }

    @Override
    public void draw(
            Component text,
            float x,
            float y,
            int color,
            boolean shadow,
            Matrix4f matrix,
            MultiBufferSource vertexConsumers,
            DisplayMode layerType,
            int backgroundColor,
            int light) {
        delegate.drawInBatch(
                withFont(text.copy().setStyle(fontStyle).getVisualOrderText()),
                x,
                y,
                color,
                shadow,
                matrix,
                vertexConsumers,
                layerType,
                backgroundColor,
                light);
    }

    @Override
    public void draw(
            FormattedCharSequence text,
            float x,
            float y,
            int color,
            boolean shadow,
            Matrix4f matrix,
            MultiBufferSource vertexConsumers,
            DisplayMode layerType,
            int backgroundColor,
            int light) {
        delegate.drawInBatch(
                withFont(text), x, y, color, shadow, matrix, vertexConsumers, layerType, backgroundColor, light);
    }

    @Override
    public void drawWithOutline(
            FormattedCharSequence text,
            float x,
            float y,
            int color,
            int outlineColor,
            Matrix4f matrix,
            MultiBufferSource vertexConsumers,
            int light) {
        delegate.drawInBatch8xOutline(withFont(text), x, y, color, outlineColor, matrix, vertexConsumers, light);
    }

    @Override
    public float getWrappedLinesHeight(FormattedText text, int maxWidth) {
        return getTextHeight() * wrapLines(text, maxWidth).size();
    }

    @Override
    public List<FormattedCharSequence> wrapLines(FormattedText text, int width) {
        return Language.getInstance()
                .getVisualOrder(delegate.getSplitter().splitLines(withFont(text), width, fontStyle));
    }

    @Override
    public StringSplitter getTextHandler() {
        return new StringSplitter((codePoint, style) ->
                delegate.getSplitter().stringWidth(FormattedCharSequence.codepoint(codePoint, withFont(style))));
    }

    public FormattedCharSequence withFont(FormattedCharSequence text) {
        return visitor -> text.accept((index, style, codePoint) -> visitor.accept(index, withFont(style), codePoint));
    }

    public FormattedCharSequence formattedString(String text, boolean mirror) {
        String renderedText = mirror && delegate.isBidirectional() ? delegate.bidirectionalShaping(text) : text;
        List<FormattedCharacter> characters = new ArrayList<>();
        StringDecomposer.iterateFormatted(renderedText, fontStyle, (index, style, codePoint) -> {
            characters.add(new FormattedCharacter(index, withFont(style), codePoint));
            return true;
        });
        return visitor -> {
            for (FormattedCharacter character : characters) {
                if (!visitor.accept(character.index(), character.style(), character.codePoint())) {
                    return false;
                }
            }
            return true;
        };
    }

    private FormattedText withFont(FormattedText text) {
        List<FormattedText> parts = new ArrayList<>();
        text.visit(
                (style, string) -> {
                    parts.add(FormattedText.of(string, withFont(style)));
                    return java.util.Optional.empty();
                },
                fontStyle);
        return FormattedText.composite(parts);
    }

    static final FontDescription.Resource DEFAULT =
            new FontDescription.Resource(Identifier.withDefaultNamespace("default"));
    static final FontDescription.Resource UNIFORM =
            new FontDescription.Resource(Identifier.withDefaultNamespace("uniform"));

    private Style withFont(Style style) {
        if (style.getFont() == null
                || Objects.equals(style.getFont(), DEFAULT)
                || Objects.equals(style.getFont(), UNIFORM)) {
            return style.withFont(new FontDescription.Resource(fontId));
        }
        return style;
    }

    private record FormattedCharacter(int index, Style style, int codePoint) {}
}
