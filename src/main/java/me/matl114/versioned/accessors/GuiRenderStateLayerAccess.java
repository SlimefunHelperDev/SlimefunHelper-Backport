package me.matl114.versioned.accessors;

public interface GuiRenderStateLayerAccess {
    public int getDepth();

    public void setDepth(int depth);

    public static GuiRenderStateLayerAccess of(Object layer) {
        return (GuiRenderStateLayerAccess) layer;
    }
}
