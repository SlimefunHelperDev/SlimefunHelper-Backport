package me.matl114.renderer.text;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.gui.Font.PreparedText;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

public class VanillaTextDrawer implements TextDrawer {
    protected final net.minecraft.client.gui.Font delegate;

    public VanillaTextDrawer() {
        this(Minecraft.getInstance().font);
    }

    public VanillaTextDrawer(net.minecraft.client.gui.Font delegate) {
        this.delegate = delegate;
    }

    @Override
    public net.minecraft.client.gui.Font unwrap() {
        return delegate;
    }

    @Override
    public int fontHeight() {
        return delegate.lineHeight;
    }

    @Override
    public String mirror(String text) {
        return delegate.bidirectionalShaping(text);
    }

    @Override
    public boolean isRightToLeft() {
        return delegate.isBidirectional();
    }

    @Override
    public int getWidth(String text) {
        return text == null ? 0 : delegate.width(text);
    }

    @Override
    public int getWidth(FormattedText text) {
        return delegate.width(text);
    }

    @Override
    public int getWidth(FormattedCharSequence text) {
        return delegate.width(text);
    }

    @Override
    public String trimToWidth(String text, int maxWidth, boolean backwards) {
        return delegate.plainSubstrByWidth(text, maxWidth, backwards);
    }

    @Override
    public String trimToWidth(String text, int maxWidth) {
        return delegate.plainSubstrByWidth(text, maxWidth);
    }

    @Override
    public FormattedText trimToWidth(FormattedText text, int width) {
        return delegate.substrByWidth(text, width);
    }

    @Override
    public PreparedText prepare(String text, float x, float y, int color, boolean shadow, int backgroundColor) {
        return delegate.prepareText(text, x, y, color, shadow, backgroundColor);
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
        return delegate.prepareText(text, x, y, color, shadow, trackEmpty, backgroundColor);
    }

    @Override
    public void draw(
            String text,
            float x,
            float y,
            int color,
            boolean shadow,
            PoseStack matrices,
            SubmitNodeCollector collector,
            DisplayMode layerType,
            int backgroundColor,
            int light) {
        collector.submitText(
                matrices,
                x,
                y,
                FormattedCharSequence.forward(text, Style.EMPTY),
                shadow,
                layerType,
                light,
                color,
                backgroundColor,
                0);
    }

    @Override
    public void draw(
            net.minecraft.network.chat.Component text,
            float x,
            float y,
            int color,
            boolean shadow,
            PoseStack matrices,
            SubmitNodeCollector collector,
            DisplayMode layerType,
            int backgroundColor,
            int light) {
        collector.submitText(
                matrices, x, y, text.getVisualOrderText(), shadow, layerType, light, color, backgroundColor, 0);
    }

    @Override
    public void draw(
            FormattedCharSequence text,
            float x,
            float y,
            int color,
            boolean shadow,
            PoseStack matrices,
            SubmitNodeCollector collector,
            DisplayMode layerType,
            int backgroundColor,
            int light) {
        collector.submitText(matrices, x, y, text, shadow, layerType, light, color, backgroundColor, 0);
    }

    @Override
    public void drawWithOutline(
            FormattedCharSequence text,
            float x,
            float y,
            int color,
            int outlineColor,
            PoseStack matrices,
            SubmitNodeCollector collector,
            int light) {
        collector.submitText(matrices, x, y, text, false, DisplayMode.NORMAL, light, color, 0, outlineColor);
    }

    @Override
    public float getWrappedLinesHeight(FormattedText text, int maxWidth) {
        return delegate.wordWrapHeight(text, maxWidth);
    }

    @Override
    public List<FormattedCharSequence> wrapLines(FormattedText text, int width) {
        return delegate.split(text, width);
    }

    @Override
    public StringSplitter getTextHandler() {
        return delegate.getSplitter();
    }
}
