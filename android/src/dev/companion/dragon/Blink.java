package dev.companion.dragon;

import java.util.concurrent.ThreadLocalRandom;

final class Blink {
    private long next, start = -5000;
    private int duration;
    Blink(long now) { next = now + 1600; }

    void tap(long now) {
        duration = now - start < 900 ? 1150 : 640;
        start = now;
        next = now + duration + 3200;
    }

    // The atlas contains closed and half-open frames. Zero shows the base portrait.
    int frame(long now, boolean automatic) {
        if (automatic && now >= next) {
            start = now;
            duration = 205;
            next = now + ThreadLocalRandom.current().nextInt(2900, 6601);
        }
        long t = now - start;
        if (t < 0 || t >= duration || (!automatic && duration == 205)) return 0;
        return t < 50 || duration - t <= 65 ? 1 : 2;
    }

    long delay(long now) { return Math.max(1,next-now); }
}
