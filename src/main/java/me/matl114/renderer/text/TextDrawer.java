package me.matl114.renderer.text;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.gui.Font.PreparedText;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

public interface TextDrawer {
    int fontHeight();

    default net.minecraft.client.gui.Font unwrap() {
        return null;
    }

    default float getTextHeight() {
        return fontHeight();
    }

    String mirror(String text);

    boolean isRightToLeft();

    int getWidth(String text);

    int getWidth(FormattedText text);

    int getWidth(FormattedCharSequence text);

    default int getWidth(Component text) {
        return getWidth(text.getVisualOrderText());
    }

    String trimToWidth(String text, int maxWidth, boolean backwards);

    String trimToWidth(String text, int maxWidth);

    FormattedText trimToWidth(FormattedText text, int width);

    PreparedText prepare(String text, float x, float y, int color, boolean shadow, int backgroundColor);

    PreparedText prepare(
            FormattedCharSequence text,
            float x,
            float y,
            int color,
            boolean shadow,
            boolean trackEmpty,
            int backgroundColor);

    void draw(
            String text,
            float x,
            float y,
            int color,
            boolean shadow,
            PoseStack matrices,
            SubmitNodeCollector collector,
            DisplayMode layerType,
            int backgroundColor,
            int light);

    void draw(
            Component text,
            float x,
            float y,
            int color,
            boolean shadow,
            PoseStack matrices,
            SubmitNodeCollector collector,
            DisplayMode layerType,
            int backgroundColor,
            int light);

    void draw(
            FormattedCharSequence text,
            float x,
            float y,
            int color,
            boolean shadow,
            PoseStack matrices,
            SubmitNodeCollector collector,
            DisplayMode layerType,
            int backgroundColor,
            int light);

    void drawWithOutline(
            FormattedCharSequence text,
            float x,
            float y,
            int color,
            int outlineColor,
            PoseStack matrices,
            SubmitNodeCollector collector,
            int light);

    float getWrappedLinesHeight(FormattedText text, int maxWidth);

    List<FormattedCharSequence> wrapLines(FormattedText text, int width);

    StringSplitter getTextHandler();
}
