package dev.companion.dragon;

final class Position {
    static int clamp(int value, int extent, int size) {
        return Math.max(0, Math.min(value, extent - size));
    }

    static int restore(float fraction, int extent, int size) {
        return clamp(Math.round(fraction * (extent - size)), extent, size);
    }

    static float save(int value, int extent, int size) {
        return clamp(value, extent, size) / (float)Math.max(1, extent - size);
    }
}
