package dev.companion.dragon;

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.widget.ImageView;

final class Portrait extends ImageView {
    static final int MIN = 56, DEFAULT = 88, MAX = 144, STEP = 4;
    private boolean idle, automatic, dragon;
    private Bitmap eyes, base;
    private Reaction reaction = new Reaction();
    private int mood;
    private float lookX, lookY;
    private long lookingUntil;
    private final Path irises = new Path();

    void look(float x,float y) {
        if (!dragon) return;
        lookX = Math.max(-1,Math.min(1,x));
        lookY = Math.max(-1,Math.min(1,y));
        lookingUntil = SystemClock.uptimeMillis()+850;
        invalidate();
    }

    private void gaze(Canvas canvas,float amount) {
        if (base == null) return;
        float scale = Math.min(getWidth()/1330f,getHeight()/1182f);
        canvas.save();
        canvas.translate((getWidth()-1330*scale)/2,(getHeight()-1182*scale)/2);
        canvas.scale(scale,scale);
        canvas.clipPath(irises);
        canvas.translate(lookX*amount*14,lookY*amount*8);
        canvas.scale(1330f/base.getWidth(),1182f/base.getHeight());
        canvas.drawBitmap(base,0,0,layer);
        canvas.restore();
    }
    private final Blink blink = new Blink(SystemClock.uptimeMillis());
    private final Paint layer = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Rect source = new Rect();
    private final RectF target = new RectF(319,602,1037,876);
    private final Path mask = new Path();

    void setCharacter(boolean maro) {
        dragon = !maro;
        if (dragon && eyes == null) {
            try (java.io.InputStream in = getContext().getAssets().open("eyes.webp")) {
                eyes = BitmapFactory.decodeStream(in);
            } catch (java.io.IOException ignored) {
                // Keep the base portrait usable without the optional expression sheet.
            }
        }
        setContentDescription(maro ? "Maro" : "龙娘");
        base = Home.load(getContext(),maro);
        setImageBitmap(base);
        reaction = new Reaction();
        lookingUntil = 0;
        tapped = -2000;
    }

    void setAutomatic(boolean enabled) {
        automatic = enabled;
        invalidate();
    }

    private void drawEyes(Canvas canvas,int frame) {
        // Map the first atlas row onto the 1330 x 1182 original, inside FIT_CENTER.
        float scale = Math.min(getWidth()/1330f,getHeight()/1182f);
        canvas.save();
        canvas.translate((getWidth()-1330*scale)/2,(getHeight()-1182*scale)/2);
        canvas.scale(scale,scale);
        canvas.clipPath(mask);
        // A playful wink on the third tap, normal blinks always use both eyes.
        if (mood==3 && SystemClock.uptimeMillis()-tapped<1150)
            canvas.clipRect(319,602,665,876);
        int x = frame == 1 ? 718 : 0;
        source.set(x,0,x+718,274);
        canvas.drawBitmap(eyes,source,target,layer);
        canvas.restore();
    }
    private long tapped = -2000;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path heart = new Path();
    private final Runnable redraw = this::invalidate;

    Portrait(Context context) {
        super(context);
        irises.addOval(428,669,554,791,Path.Direction.CW);
        irises.addOval(763,699,903,822,Path.Direction.CW);
        mask.addRoundRect(335,618,605,833,20,20,Path.Direction.CW);
        mask.addRoundRect(715,634,1008,859,20,20,Path.Direction.CW);
        heart.moveTo(0, .96f);
        heart.cubicTo(-2f,-.4f,-.58f,-1.46f,0,-.57f);
        heart.cubicTo(.58f,-1.46f,2f,-.4f,0,.96f);
        heart.close();
    }

    void setIdle(boolean enabled) {
        idle = enabled;
        invalidate();
    }

    String greet() {
        tapped = SystemClock.uptimeMillis();
        mood = reaction.tap(tapped);
        if (dragon) {
            blink.tap(tapped);
            lookingUntil = tapped + 1560;
        }
        invalidate();
        return reaction.line(!dragon);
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
        if (mood == 3 && elapsed < 820)
            canvas.rotate((float)(6*Math.sin(elapsed*Math.PI/205)*(1-elapsed/820)),w/2,h*.72f);
        super.onDraw(canvas);
        int frame = dragon && eyes != null ? blink.frame(now,automatic) : 0;
        if (frame != 0) drawEyes(canvas,frame);
        else if (dragon && now < lookingUntil) gaze(canvas,Math.min(1f,(lookingUntil-now)/280f));
        if (dragon && mood >= 2 && elapsed < 1250) {
            paint.setColor(0xffff6688);
            paint.setAlpha((int)(100*Math.sin(Math.PI*elapsed/1250)));
            canvas.drawOval(w*.252f,h*.655f,w*.372f,h*.712f,paint);
            canvas.drawOval(w*.619f,h*.679f,w*.739f,h*.736f,paint);
        }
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
        } else if (isShown()) {
            if (frame != 0 || now < lookingUntil) postDelayed(redraw, 25);
            else if (idle) postDelayed(redraw, 65);
            else if (dragon && automatic && eyes != null) postDelayed(redraw,blink.delay(now));
        }
    }

    @Override protected void onDetachedFromWindow() {
        removeCallbacks(redraw);
        super.onDetachedFromWindow();
    }
}
