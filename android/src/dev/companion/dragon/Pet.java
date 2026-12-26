package dev.companion.dragon;

import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class Pet extends Service implements SharedPreferences.OnSharedPreferenceChangeListener {
    private WindowManager wm;
    private WindowManager.LayoutParams lp;
    private SharedPreferences prefs;
    private Portrait pet;
    private Speech speech;
    private int turn;
    private final Runnable greeting = new Runnable() {
        @Override public void run() {
            int hour = java.time.LocalTime.now().getHour();
            if (Bond.awake(hour) && getSystemService(PowerManager.class).isInteractive()
                    && !getSystemService(KeyguardManager.class).isKeyguardLocked()
                    && pet.isShown() && Settings.canDrawOverlays(Pet.this)) {
                speech.show(Bond.hello(prefs.getBoolean("maro",false),hour,Memory.count(prefs),turn++),
                    lp,width,height);
            }
            scheduleGreeting(30*60_000L);
        }
    };

    private void scheduleGreeting(long delay) {
        pet.removeCallbacks(greeting);
        if (prefs.getBoolean("hello",true) && prefs.getBoolean("speech",true))
            pet.postDelayed(greeting,delay);
    }
    private int width,height,originX,originY;
    private float downX,downY;
    private boolean moving,held;
    private final Runnable hold = () -> { held = true; stopSelf(); };

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("pet","桌宠运行状态",NotificationManager.IMPORTANCE_LOW));
        PendingIntent home = PendingIntent.getActivity(this,0,new Intent(this,Home.class),PendingIntent.FLAG_IMMUTABLE);
        PendingIntent stop = PendingIntent.getService(this,1,new Intent(this,Pet.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE);
        startForeground(1,new Notification.Builder(this,"pet")
            .setSmallIcon(android.R.drawable.btn_star_big_on).setContentTitle("桌宠陪伴中")
            .setContentText("点击打开设置，长按角色也可关闭").setContentIntent(home)
            .setOngoing(true).addAction(new Notification.Action.Builder((android.graphics.drawable.Icon)null,"关闭",stop).build()).build());
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return; }
        prefs = getSharedPreferences("pet",0);
        wm = getSystemService(WindowManager.class);
        int size = Home.dp(this,prefs.getInt("size",Portrait.DEFAULT));
        lp = new WindowManager.LayoutParams(size,size,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.LEFT;
        pet = new Portrait(this);
        pet.setAutomatic(prefs.getBoolean("blink",true));
        pet.setIdle(prefs.getBoolean("idle",true));
        onSharedPreferenceChanged(prefs,"maro");
        speech = new Speech(this,wm);
        pet.setOnClickListener(v -> {
            String message = Memory.record(prefs, pet.greet());
            if (prefs.getBoolean("speech",true)) speech.show(message,lp,width,height);
        });
        pet.setOnTouchListener(this::touch);
        restore();
        try {
            wm.addView(pet,lp);
            prefs.registerOnSharedPreferenceChangeListener(this);
            scheduleGreeting(8000);
        } catch (WindowManager.BadTokenException | SecurityException e) {
            Toast.makeText(this,"悬浮窗未能启动，请检查权限",Toast.LENGTH_LONG).show();
            stopSelf();
        }
    }

    private void restore() {
        Point p = new Point();
        wm.getDefaultDisplay().getSize(p);
        width = p.x;
        height = p.y;
        lp.x = Position.restore(prefs.getFloat("x",.94f),width,lp.width);
        lp.y = Position.restore(prefs.getFloat("y",.58f),height,lp.height);
    }

    private boolean touch(View v, MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                pet.removeCallbacks(greeting);
                speech.hide();
                pet.look(e.getX()/v.getWidth()*2-1,e.getY()/v.getHeight()*2-1);
                downX = e.getRawX(); downY = e.getRawY();
                originX = lp.x; originY = lp.y;
                moving = held = false;
                v.postDelayed(hold,750);
                break;
            case MotionEvent.ACTION_MOVE:
                float dx = e.getRawX()-downX, dy = e.getRawY()-downY;
                if (!moving && Math.hypot(dx,dy) <= ViewConfiguration.get(this).getScaledTouchSlop()) break;
                pet.look(dx/v.getWidth()*2,dy/v.getHeight()*2);
                moving = true;
                v.removeCallbacks(hold);
                lp.x = Position.clamp(originX+Math.round(dx),width,lp.width);
                lp.y = Position.clamp(originY+Math.round(dy),height,lp.height);
                wm.updateViewLayout(v,lp);
                break;
            case MotionEvent.ACTION_UP:
                scheduleGreeting(30*60_000L);
                v.removeCallbacks(hold);
                if (moving) prefs.edit().putFloat("x",Position.save(lp.x,width,lp.width))
                    .putFloat("y",Position.save(lp.y,height,lp.height)).apply();
                else if (!held) v.performClick();
                break;
            case MotionEvent.ACTION_CANCEL:
                scheduleGreeting(30*60_000L);
                v.removeCallbacks(hold);
                break;
        }
        return true;
    }

    @Override public void onConfigurationChanged(Configuration c) {
        super.onConfigurationChanged(c);
        if (pet != null && pet.isAttachedToWindow()) {
            pet.removeCallbacks(hold);
            speech.hide();
            restore();
            wm.updateViewLayout(pet,lp);
        }
    }

    @Override public void onSharedPreferenceChanged(SharedPreferences p,String key) {
        if ("catCount".equals(key) || "dragonCount".equals(key)) return;
        if ("hello".equals(key) || "speech".equals(key)) scheduleGreeting(8000);
        if (speech != null && !"x".equals(key) && !"y".equals(key)) speech.hide();
        if ("size".equals(key)) {
            lp.width = lp.height = Home.dp(this,p.getInt(key,Portrait.DEFAULT));
            restore();
            if (pet.isAttachedToWindow()) wm.updateViewLayout(pet,lp);
        } else if ("blink".equals(key)) {
            pet.setAutomatic(p.getBoolean(key,true));
        } else if ("idle".equals(key)) {
            pet.setIdle(p.getBoolean(key,true));
        } else if ("maro".equals(key)) {
            boolean maro = p.getBoolean(key,false);
            pet.setCharacter(maro);
        }
    }

    @Override public int onStartCommand(Intent i,int flags,int id) {
        if (i != null && "stop".equals(i.getAction())) stopSelf();
        return START_NOT_STICKY;
    }

    @Override public void onDestroy() {
        if (speech != null) speech.hide();
        if (prefs != null) prefs.unregisterOnSharedPreferenceChangeListener(this);
        if (pet != null) {
            pet.removeCallbacks(greeting);
            pet.removeCallbacks(hold);
            if (pet.getParent() != null) wm.removeView(pet);
        }
        super.onDestroy();
    }
}
