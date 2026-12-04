package me.matl114.versioned.api;

import me.matl114.versioned.impl.HandFaceRendererFactory;

/** Factory for the model-face renderer selected for the running game version. */
public final class ModelFaceFactory {
    private static final VHandFaceRenderer INSTANCE = HandFaceRendererFactory.create();

    private ModelFaceFactory() {}

    public static VHandFaceRenderer getInstance() {
        return INSTANCE;
    }

    public static VHandFaceRenderer create() {
        return HandFaceRendererFactory.create();
    }
}
