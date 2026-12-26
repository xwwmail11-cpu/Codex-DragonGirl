package dev.companion.dragon;

import android.content.SharedPreferences;

final class Memory {
    static final String[] KEYS = {"maro","idle","blink","speech","hello"};
    static String key(boolean cat) { return cat ? "catCount" : "dragonCount"; }
    static int count(SharedPreferences p) { return p.getInt(key(p.getBoolean("maro",false)),0); }
    static String record(SharedPreferences p,String fallback) {
        int before=count(p), after=Math.min(99999999,before+1);
        p.edit().putInt(key(p.getBoolean("maro",false)),after).apply();
        if (Bond.level(before)!=Bond.level(after)) return "我们是"+Bond.NAMES[Bond.level(after)]+"啦！";
        return fallback;
    }
    static String encode(SharedPreferences p) {
        int flags=0;
        for(int i=0;i<KEYS.length;i++) if(p.getBoolean(KEYS[i],i!=0)) flags |= 1<<i;
        return Bond.pack(p.getInt(key(false),0),p.getInt(key(true),0),
            p.getInt("size",Portrait.DEFAULT),Math.round(p.getFloat("x",.94f)*10000),
            Math.round(p.getFloat("y",.58f)*10000),flags);
    }
    static void restore(SharedPreferences p,int[] data) {
        SharedPreferences.Editor e=p.edit().putInt(key(false),data[0]).putInt(key(true),data[1])
            .putInt("size",data[2]).putFloat("x",data[3]/10000f).putFloat("y",data[4]/10000f);
        for(int i=0;i<KEYS.length;i++) e.putBoolean(KEYS[i],(data[5]&(1<<i))!=0);
        e.apply();
    }
}
