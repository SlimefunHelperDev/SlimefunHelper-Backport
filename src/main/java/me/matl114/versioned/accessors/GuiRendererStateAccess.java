package me.matl114.versioned.accessors;

import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiRenderState;

public interface GuiRendererStateAccess {
    public void setLayerToDepth();

    Object getCurrent();

    void setCurrent(Object current);

    List<?> getStrata();

    ScreenRectangle getLastElementBounds();

    void setLastElementBounds(ScreenRectangle bounds);

    public static GuiRendererStateAccess of(GuiRenderState state) {
        return (GuiRendererStateAccess) state;
    }

    static Object readCurrent(GuiRenderState state) {
        try {
            return currentField(state).get(state);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot read the active GUI render stratum", e);
        }
    }

    static void writeCurrent(GuiRenderState state, Object current) {
        try {
            currentField(state).set(state, current);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot update the active GUI render stratum", e);
        }
    }

    private static Field currentField(GuiRenderState state) {
        try {
            Field field = GuiRenderState.class.getDeclaredField("current");
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot access the active GUI render stratum", e);
        }
    }
}
