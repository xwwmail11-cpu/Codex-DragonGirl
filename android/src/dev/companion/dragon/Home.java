package dev.companion.dragon;

import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.io.*;

public class Home extends Activity {
    private SharedPreferences prefs;
    private Portrait portrait;
    private Button start;
    private TextView title, bond;
    private final SharedPreferences.OnSharedPreferenceChangeListener updates = (p,k) -> {
        if (bond!=null) bond.setText(Bond.summary(Memory.count(p)));
    };
    private LinearLayout panel;

    static int dp(Context c, int n) {
        return Math.round(n * c.getResources().getDisplayMetrics().density);
    }

    static Bitmap load(Context context, boolean maro) {
        try (InputStream stream = context.getAssets().open(maro ? "maro.png" : "dragon.png")) {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = 2;
            return BitmapFactory.decodeStream(stream, null, opts);
        } catch (IOException e) {
            return null;
        }
    }

    private TextView label(String text, int size) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextSize(size);
        v.setTextColor(0xff46395f);
        v.setGravity(Gravity.CENTER);
        v.setPadding(0, dp(this,8), 0, dp(this,8));
        panel.addView(v);
        return v;
    }

    private Button action(String text, boolean primary, View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(primary ? Color.WHITE : 0xff503876);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(primary ? 0xff6846aa : 0xffffffff);
        bg.setCornerRadius(dp(this,18));
        b.setBackground(bg);
        b.setOnClickListener(listener);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,dp(this,52));
        lp.topMargin = dp(this,10);
        panel.addView(b,lp);
        return b;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("pet",0);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xfff4efff);
        scroll.setOnApplyWindowInsetsListener((v,i) -> {
            v.setPadding(i.getSystemWindowInsetLeft(), i.getSystemWindowInsetTop(),
                i.getSystemWindowInsetRight(), i.getSystemWindowInsetBottom());
            return i;
        });
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(this,24);
        panel.setPadding(pad,pad,pad,pad);
        scroll.addView(panel);
        setContentView(scroll);
        label("DRAGON GIRL   /   05",13);
        title = label("",26);
        bond = label("",14);
        FrameLayout stage = new FrameLayout(this);
        panel.addView(stage,-1,dp(this,156));
        portrait = new Portrait(this);
        portrait.setOnTouchListener((v,e) -> {
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN || e.getActionMasked() == MotionEvent.ACTION_MOVE)
                portrait.look(e.getX()/v.getWidth()*2-1,e.getY()/v.getHeight()*2-1);
            return false;
        });
        portrait.setOnClickListener(v -> Memory.record(prefs,portrait.greet()));
        stage.addView(portrait,new FrameLayout.LayoutParams(1,1,Gravity.CENTER));
        refresh();
        label("拖动换位置 · 轻点送爱心 · 长按收起",14);
        TextView caption = label("",15);
        SeekBar slider = new SeekBar(this);
        slider.setContentDescription("桌宠大小");
        slider.setMax((Portrait.MAX-Portrait.MIN)/Portrait.STEP);
        panel.addView(slider,-1,dp(this,48));
        int initial = prefs.getInt("size", Portrait.DEFAULT);
        slider.setProgress((initial-Portrait.MIN)/Portrait.STEP);
        preview(initial,caption);
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar bar,int value,boolean user) {
                int size = Portrait.MIN + value*Portrait.STEP;
                preview(size,caption);
                if (user) prefs.edit().putInt("size",size).apply();
            }
            public void onStartTrackingTouch(SeekBar bar) {}
            public void onStopTrackingTouch(SeekBar bar) {}
        });
        Switch idle = new Switch(this);
        idle.setText("待机时轻轻浮动");
        idle.setChecked(prefs.getBoolean("idle",true));
        portrait.setIdle(idle.isChecked());
        idle.setOnCheckedChangeListener((button,checked) -> {
            portrait.setIdle(checked);
            prefs.edit().putBoolean("idle",checked).apply();
        });
        panel.addView(idle,-1,dp(this,48));
        Switch autoBlink = new Switch(this);
        autoBlink.setText("龙娘随机眨眼");
        autoBlink.setChecked(prefs.getBoolean("blink",true));
        portrait.setAutomatic(autoBlink.isChecked());
        autoBlink.setOnCheckedChangeListener((button,checked) -> {
            portrait.setAutomatic(checked);
            prefs.edit().putBoolean("blink",checked).apply();
        });
        panel.addView(autoBlink,-1,dp(this,48));
        start = action("",true,v -> {
            if (!Settings.canDrawOverlays(this)) {
                try {
                    startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(this,"请在系统设置中允许悬浮窗",Toast.LENGTH_LONG).show();
                }
                return;
            }
            startForegroundService(new Intent(this,Pet.class));
            if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0)
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
        });
        Switch speech = new Switch(this);
        speech.setText("轻点桌宠显示对话气泡");
        speech.setChecked(prefs.getBoolean("speech",true));
        panel.addView(speech,-1,dp(this,48));
        Switch hello = new Switch(this);
        hello.setText("主动问候 · 08:00–22:00");
        hello.setChecked(prefs.getBoolean("hello",true));
        hello.setEnabled(speech.isChecked());
        speech.setOnCheckedChangeListener((v,checked) -> {
            hello.setEnabled(checked);
            prefs.edit().putBoolean("speech",checked).apply();
        });
        hello.setOnCheckedChangeListener((v,checked) -> prefs.edit().putBoolean("hello",checked).apply());
        panel.addView(hello,-1,dp(this,48));
        action("切换角色",false,v -> {
            prefs.edit().putBoolean("maro",!prefs.getBoolean("maro",false)).apply();
            refresh();
        });
        action("关闭桌宠",false,v -> stopService(new Intent(this,Pet.class)));
        action("复制存档码",false,v -> {
            getSystemService(ClipboardManager.class).setPrimaryClip(
                ClipData.newPlainText("龙娘桌宠",Memory.encode(prefs)));
            Toast.makeText(this,"已复制，请粘贴到备忘录保存",Toast.LENGTH_LONG).show();
        });
        action("从存档码恢复",false,v -> importSave());
        label("仅在本机运行 · 无需联网\n原作  Hey、小怪兽",12);
    }

    private void importSave() {
        EditText input = new EditText(this);
        input.setHint("粘贴 DG1 开头的存档码");
        input.setSingleLine();
        new android.app.AlertDialog.Builder(this).setTitle("导入存档").setView(input)
            .setNegativeButton("取消",null).setPositiveButton("检查",(d,w) -> {
                try {
                    int[] data=Bond.unpack(input.getText().toString());
                    new android.app.AlertDialog.Builder(this).setTitle("覆盖本机记录和设置？")
                        .setMessage("龙娘 "+data[0]+" 次 · Maro "+data[1]+" 次，尺寸 "+data[2]+" dp。恢复后请重新显示桌宠。")
                        .setNegativeButton("取消",null).setPositiveButton("恢复",(dialog,which) -> {
                            stopService(new Intent(this,Pet.class));
                            Memory.restore(prefs,data);
                            recreate();
                        }).show();
                } catch (IllegalArgumentException error) {
                    Toast.makeText(this,"存档码格式错误，原记录未改变",Toast.LENGTH_LONG).show();
                }
            }).show();
    }

    private void preview(int size, TextView caption) {
        caption.setText("桌宠大小   " + size + " dp");
        ViewGroup.LayoutParams params = portrait.getLayoutParams();
        params.width = params.height = dp(this,size);
        portrait.setLayoutParams(params);
    }

    private void refresh() {
        boolean maro = prefs.getBoolean("maro",false);
        title.setText(maro ? "Maro" : "龙娘");
        bond.setText(Bond.summary(Memory.count(prefs)));
        portrait.setCharacter(maro);
    }

    @Override protected void onPause() {
        prefs.unregisterOnSharedPreferenceChangeListener(updates);
        super.onPause();
    }

    @Override protected void onResume() {
        super.onResume();
        prefs.registerOnSharedPreferenceChangeListener(updates);
        bond.setText(Bond.summary(Memory.count(prefs)));
        start.setText(Settings.canDrawOverlays(this) ? "显示桌宠" : "去设置中允许悬浮窗");
    }
}
