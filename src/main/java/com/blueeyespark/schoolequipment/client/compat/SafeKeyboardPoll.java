package com.blueeyespark.schoolequipment.client.compat;

import org.lwjgl.glfw.GLFW;

/** Unassigned keys are released; valid keyboard polls remain native. Does not remap controls. */
public final class SafeKeyboardPoll {
    private SafeKeyboardPoll() {}
    public static int getKey(long window, int key) {
        return validKeyboardCode(key) ? GLFW.glfwGetKey(window, key) : GLFW.GLFW_RELEASE;
    }
    public static boolean validKeyboardCode(int key) {
        return key >= GLFW.GLFW_KEY_SPACE && key <= GLFW.GLFW_KEY_LAST;
    }
}
