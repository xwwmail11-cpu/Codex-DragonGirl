package dev.companion.dragon;

public class PositionTest {
    public static void main(String[] args) {
        int cases = 0;
        Reaction r = new Reaction();
        if (r.tap(0)!=1 || r.tap(200)!=2 || r.tap(300)!=3 || r.tap(1200)!=1) throw new AssertionError();
        for(int y=0;y<=912;y++){
            int top=Reaction.bubbleTop(y,88,1000,40,5);
            if(top<0 || top+40>1000 || (top<y+88 && top+40>y)) throw new AssertionError();
        }
        Blink blink = new Blink(0);
        if (blink.frame(1599,true)!=0 || blink.frame(1600,true)!=1 || blink.frame(1660,true)!=2 || blink.frame(1750,true)!=1 || blink.frame(1805,true)!=0) throw new AssertionError();
        if (blink.frame(9000,false)!=0) throw new AssertionError();
        blink.tap(9100);
        if (blink.frame(9400,false)!=2 || blink.frame(9740,false)!=0) throw new AssertionError();
        blink.tap(9800);
        if (blink.frame(10700,true)!=2 || blink.frame(10950,true)!=0) throw new AssertionError();
        for (int dp = 56; dp <= 144; dp += 4)
        for (int size : new int[]{dp, dp*2, dp*3, dp*4})
        for (int extent : new int[]{0, 240, size, 1080, 1256, 2760}) {
            for (int x = -100; x < extent + 100; x++) {
                float saved = Position.save(x, extent, size);
                int actual = Position.restore(saved, extent, size);
                int expected = Math.max(0, Math.min(x, extent-size));
                if (saved < 0 || saved > 1 || actual != expected) throw new AssertionError(x);
                cases++;
            }
        }
        if (Position.restore(.5f, 1080, 384) != 348) throw new AssertionError();
        System.out.println(cases + " position cases passed");
    }
}
