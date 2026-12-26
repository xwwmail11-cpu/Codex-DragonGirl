package dev.companion.dragon;

import android.content.Context;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import static android.view.WindowManager.LayoutParams.*;

final class Speech {
    private final TextView text;
    private final WindowManager manager;
    private final int gap;
    private final Runnable timeout = this::hide;

    Speech(Context c, WindowManager wm) {
        manager = wm;
        gap = Home.dp(c,5);
        text = new TextView(c);
        text.setTextSize(14);
        text.setTextColor(0xff321d55);
        text.setGravity(Gravity.CENTER);
        text.setPadding(Home.dp(c,13),Home.dp(c,7),Home.dp(c,13),Home.dp(c,7));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xfffffaff);
        bg.setStroke(Home.dp(c,1),0xffb29ada);
        bg.setCornerRadius(Home.dp(c,18));
        text.setBackground(bg);
    }

    void show(String message, WindowManager.LayoutParams pet, int width, int height) {
        hide();
        text.setText(message);
        text.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.AT_MOST),
            View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.AT_MOST));
        WindowManager.LayoutParams box = new WindowManager.LayoutParams(
            text.getMeasuredWidth(), text.getMeasuredHeight(), TYPE_APPLICATION_OVERLAY,
            FLAG_NOT_FOCUSABLE | FLAG_NOT_TOUCHABLE, PixelFormat.TRANSLUCENT);
        box.gravity = Gravity.LEFT | Gravity.TOP;
        box.alpha = .78f;
        box.x = Position.clamp(pet.x+(pet.width-box.width)/2,width,box.width);
        box.y = Reaction.bubbleTop(pet.y,pet.height,height,box.height,gap);
        if (box.y < pet.y+pet.height && box.y+box.height > pet.y) return;
        try {
            manager.addView(text,box);
            text.postDelayed(timeout,2400);
        } catch (WindowManager.BadTokenException | SecurityException ignored) {
            // The overlay grant may have changed while the touch was in progress.
        }
    }

    void hide() {
        text.removeCallbacks(timeout);
        if (text.getParent()!=null) manager.removeViewImmediate(text);
    }
}
