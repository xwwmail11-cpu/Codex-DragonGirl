package dev.companion.dragon;

public class PositionTest {
    public static void main(String[] args) {
        int cases = 0;
        for (int extent : new int[]{0, 240, 384, 1080, 1256, 2760}) {
            for (int x = -100; x < extent + 100; x++) {
                float saved = Position.save(x, extent, 384);
                int actual = Position.restore(saved, extent, 384);
                int expected = Math.max(0, Math.min(x, extent-384));
                if (saved < 0 || saved > 1 || actual != expected) throw new AssertionError(x);
                cases++;
            }
        }
        if (Position.restore(.5f, 1080, 384) != 348) throw new AssertionError();
        System.out.println(cases + " position cases passed");
    }
}
