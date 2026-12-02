package me.matl114.versioned.api;

import me.matl114.versioned.impl.HandFaceRenderer_v26_1;

/** Factory for the model-face renderer selected for the running game version. */
public final class ModelFaceFactory {
    private static final HandFaceRenderer_v26_1 INSTANCE = create();

    private ModelFaceFactory() {}

    public static HandFaceRenderer_v26_1 getInstance() {
        return INSTANCE;
    }

    public static HandFaceRenderer_v26_1 create() {
        return new HandFaceRenderer_v26_1();
    }
}
