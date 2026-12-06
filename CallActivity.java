package tr.ht.wafakecall;
import android.view.View;
import android.app.Activity;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.*;

public class CallActivity extends Activity {
    private Ringtone ringtone;
    private TextView state;
    private Handler handler = new Handler(Looper.getMainLooper());
    private int elapsed = 0;
    private boolean connected = false;

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density); }
    private TextView makeText(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true); setTurnScreenOn(true);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
        getWindow().setStatusBarColor(0xFF071B16);
        getWindow().setNavigationBarColor(0xFF071B16);
        showIncoming();
    }

    private String caller() {
        String s = getIntent().getStringExtra("caller");
        return s == null || s.trim().isEmpty() ? "Bilinmeyen kişi" : s;
    }

    private void showIncoming() {
        boolean video = getIntent().getBooleanExtra("video", false);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(24), dp(55), dp(24), dp(35));
        root.setBackgroundColor(0xFF10251F);

        root.addView(makeText("WHATSAPP  •  GELEN ARAMA", 12, 0xFF8FB6A3, true));
        TextView avatar = makeText(initials(caller()), 38, Color.WHITE, true);
        avatar.setBackground(roundBg(0xFF247A54));
        LinearLayout.LayoutParams av = new LinearLayout.LayoutParams(dp(112), dp(112));
        av.topMargin = dp(65); root.addView(avatar, av);

        TextView name = makeText(caller(), 27, Color.WHITE, true);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1,-2);
        np.topMargin = dp(25); root.addView(name, np);
        TextView kind = makeText(video ? "Görüntülü arama" : "Sesli arama", 16, 0xFFB7C9C1, false);
        LinearLayout.LayoutParams kp = new LinearLayout.LayoutParams(-1,-2);
        kp.topMargin = dp(9); root.addView(kind, kp);

        state = makeText("Aranıyor…", 14, 0xFF9FB7AC, false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1,-2);
        sp.topMargin = dp(16); root.addView(state, sp);
        View spacer = new View(this);
        root.addView(spacer, new LinearLayout.LayoutParams(1,0,1));

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER);
        Button decline = actionButton("Reddet", 0xFFE44848);
        Button answer = actionButton("Cevapla", 0xFF20C76A);
        actions.addView(decline);
        View gap = new View(this); actions.addView(gap, new LinearLayout.LayoutParams(dp(35),1));
        actions.addView(answer);
        root.addView(actions);
        TextView disclaimer = makeText("Yerel arama simülasyonu", 11, 0xFF769187, false);
        LinearLayout.LayoutParams dp0 = new LinearLayout.LayoutParams(-1,-2);
        dp0.topMargin = dp(22); root.addView(disclaimer, dp0);
        setContentView(root);

        decline.setOnClickListener(v -> finish());
        answer.setOnClickListener(v -> answerCall());
        startRingtone();
    }

    private android.graphics.drawable.GradientDrawable roundBg(int color) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(color); d.setShape(android.graphics.drawable.GradientDrawable.OVAL); return d;
    }
    private String initials(String s) {
        String[] p = s.trim().split("\\s+");
        if (p.length == 1) return p[0].substring(0,1).toUpperCase();
        return (p[0].substring(0,1) + p[p.length-1].substring(0,1)).toUpperCase();
    }
    private Button actionButton(String label, int color) {
        Button b = new Button(this); b.setText(label); b.setAllCaps(false);
        b.setTextColor(Color.WHITE); b.setTextSize(14);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
        return b;
    }
    private void startRingtone() {
        try {
            Uri uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            ringtone = RingtoneManager.getRingtone(this, uri);
            if (ringtone != null) ringtone.play();
        } catch (Exception ignored) {}
    }
    private void stopRingtone() {
        try { if (ringtone != null && ringtone.isPlaying()) ringtone.stop(); } catch (Exception ignored) {}
    }
    private void answerCall() {
        connected = true; stopRingtone();
        setContentView(buildConnectedUi());
        handler.postDelayed(tick, 1000);
    }
    private Runnable tick = new Runnable() {
        @Override public void run() {
            if (!connected) return;
            elapsed++;
            if (state != null) state.setText(String.format("%02d:%02d", elapsed/60, elapsed%60));
            handler.postDelayed(this, 1000);
        }
    };
    private android.view.View buildConnectedUi() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL); l.setGravity(Gravity.CENTER);
        l.setPadding(dp(25),dp(30),dp(25),dp(30)); l.setBackgroundColor(0xFF10251F);
        TextView title = makeText(caller(), 28, Color.WHITE, true); l.addView(title);
        TextView sub = makeText("Arama simülasyonu başladı", 14, 0xFFB7C9C1, false);
        LinearLayout.LayoutParams s = new LinearLayout.LayoutParams(-1,-2); s.topMargin=dp(12); l.addView(sub,s);
        state = makeText("00:00", 18, 0xFFB7C9C1, false);
        LinearLayout.LayoutParams t = new LinearLayout.LayoutParams(-1,-2); t.topMargin=dp(20); l.addView(state,t);
        Button end = actionButton("Aramayı bitir", 0xFFE44848);
        LinearLayout.LayoutParams e = new LinearLayout.LayoutParams(dp(190),dp(54)); e.topMargin=dp(80); l.addView(end,e);
        end.setOnClickListener(v -> finish());
        return l;
    }
    @Override protected void onDestroy() {
        connected = false; handler.removeCallbacksAndMessages(null); stopRingtone();
        super.onDestroy();
    }
}
