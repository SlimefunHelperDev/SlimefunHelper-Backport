package me.matl114.managers;

import me.matl114.utils.LegacyGLFW;

public class InputState {
    int status = -1;

    public synchronized void setPressed(boolean pressed) {
        status = pressed ? LegacyGLFW.GLFW_PRESS : LegacyGLFW.GLFW_RELEASE;
    }

    public synchronized boolean isPressed() {
        return status == LegacyGLFW.GLFW_PRESS;
    }
}
