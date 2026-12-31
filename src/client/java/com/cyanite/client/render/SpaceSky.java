package com.cyanite.client.render;

import org.joml.Vector4f;

import java.util.Arrays;
import java.util.List;

/** Switched off in the 26.3 port; the full version is in the .java.disabled file beside this. */
public final class SpaceSky {
    /** The pictures, and the contrast curve (power, gain) that takes each one to deep space. */
    public enum Picture {
        GALAXY("Galaxy", "galaxy", 1.5f, 1.5f),
        NEBULA("Nebula", "nebula", 2.0f, 1.5f),
        BAND("Milky band", "band", 1.4f, 1.4f);

        public final String label;
        private final String file;
        private final float power;
        private final float gain;

        Picture(String label, String file, float power, float gain) {
            this.label = label;
            this.file = file;
            this.power = power;
            this.gain = gain;
        }

        public static List<String> labels() {
            return Arrays.stream(values()).map(p -> p.label).toList();
        }

        public static Picture of(String label) {
            for (Picture p : values()) if (p.label.equals(label)) return p;
            return GALAXY;
        }
    }
    /** The colour that leaves the pictures as they are: their hue, saturation and brightness. */
    public static final int PICTURE_COLOR = 0x4040A0;

    public static void frame(float shown, Picture picture, int color, float brightness, float starDensity, boolean flicker,
                             float starAngle, float rainBrightness) {
    }

    public static boolean full() {
        return false;
    }

    public static boolean fading() {
        return false;
    }

    public static int fog(int vanilla) {
        return vanilla;
    }

    public static void fogUsed(Vector4f color) {
    }

    public static void draw() {
    }
}
