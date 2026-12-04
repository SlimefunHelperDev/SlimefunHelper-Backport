package me.matl114.versioned.impl;

import me.matl114.versioned.api.VRender;

public final class VRenderFactory {
    private VRenderFactory() {}

    public static VRender create() {
        return new Render_v1_21_8();
    }
}
