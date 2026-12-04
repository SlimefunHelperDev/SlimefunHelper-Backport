package me.matl114.versioned.impl;

import me.matl114.versioned.api.VHandFaceRenderer;

public final class HandFaceRendererFactory {
    private HandFaceRendererFactory() {}

    public static VHandFaceRenderer create() {
        return new HandFaceRenderer_v1_21_8();
    }
}
