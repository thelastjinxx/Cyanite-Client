package com.cyanite.client.render;

/** Switched off in the 26.3 port; the full version is in the .java.disabled file beside this. */
public final class CinematicRenderer {
    public static void keepDepth() {
    }

    public static void draw(float saturation, float contrast, float brightness, float temperature, float vignette,
                            float trail, float depthBlur, float focus, float mood) {
    }

    public static void release() {
    }

    /** True makes Cinematic and CameraShot leave their rendering alone, as under a shader pack. */
    public static boolean shaderPackOn() {
        return true;
    }
}
