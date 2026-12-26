package dev.companion.dragon;

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.widget.ImageView;

final class Portrait extends ImageView {
    static final int MIN = 56, DEFAULT = 88, MAX = 144, STEP = 4;
    private boolean idle;
    private long tapped = -2000;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path heart = new Path();
    private final Runnable redraw = this::invalidate;

    Portrait(Context context) {
        super(context);
        heart.moveTo(0, .96f);
        heart.cubicTo(-2f,-.4f,-.58f,-1.46f,0,-.57f);
        heart.cubicTo(.58f,-1.46f,2f,-.4f,0,.96f);
        heart.close();
    }

    void setIdle(boolean enabled) {
        idle = enabled;
        invalidate();
    }

    void greet() {
        tapped = SystemClock.uptimeMillis();
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        long now = SystemClock.uptimeMillis();
        float elapsed = now - tapped;
        float w = getWidth(), h = getHeight();
        float bob = idle ? .011f * (1f + (float)Math.sin(now * Math.PI / 2100)) : 0;
        float hop = elapsed < 420 ? .052f * (float)Math.sin(Math.PI * elapsed / 420) : 0;
        canvas.save();
        canvas.translate(0, -h * (bob + hop));
        canvas.scale(.975f,.975f,w/2,h);
        super.onDraw(canvas);
        canvas.restore();
        removeCallbacks(redraw);
        if (elapsed < 1050) {
            for (int i=0; i<3; i++) {
                float t = (elapsed - i*95)/850;
                if (t < 0 || t > 1) continue;
                float r = w * .072f * (float)Math.sin(Math.PI * Math.sqrt(t));
                canvas.save();
                canvas.translate(w*(.5f+(i-1)*(.21f+.13f*t)), h*(.52f-.45f*t));
                canvas.scale(r,r);
                paint.setColor(i==1 ? 0xffff518a : 0xffff8eae);
                paint.setAlpha((int)(255*(1-t*t)));
                canvas.drawPath(heart,paint);
                canvas.restore();
            }
            postInvalidateOnAnimation();
        } else if (idle && isShown()) {
            postDelayed(redraw, 65);
        }
    }

    @Override protected void onDetachedFromWindow() {
        removeCallbacks(redraw);
        super.onDetachedFromWindow();
    }
}
