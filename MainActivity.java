package tr.ht.wafakecall;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.*;

public class MainActivity extends Activity {
    private EditText nameInput;
    private Spinner typeSpinner;
    private EditText secondsInput;
    private TextView status;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(7,27,22));
        getWindow().setNavigationBarColor(Color.rgb(7,27,22));
        buildUi();
        requestNotificationPermission();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density); }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.rgb(8,18,16));
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(24), dp(28), dp(24), dp(28));
        scroll.addView(page);

        TextView brand = text("WA  •  FAKE CALL", 13, Color.rgb(32,199,106), true);
        page.addView(brand);
        TextView title = text("Sahte aramanı\nhazırla", 32, Color.WHITE, true);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(-1, -2);
        titleLp.topMargin = dp(18); page.addView(title, titleLp);
        TextView subtitle = text("Kendi belirlediğin kişiyle zamanlanmış arama simülasyonu.", 15, 0xFF9FB0AA, false);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-1,-2);
        subLp.topMargin = dp(10); page.addView(subtitle, subLp);

        page.addView(label("ARAYAN KİŞİ"));
        nameInput = new EditText(this);
        nameInput.setSingleLine(true); nameInput.setText("Anne");
        nameInput.setHint("Örn. Anne"); styleInput(nameInput);
        page.addView(nameInput, fieldParams());

        page.addView(label("ARAMA TÜRÜ"));
        typeSpinner = new Spinner(this);
        String[] types = {"Sesli arama", "Görüntülü arama"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types);
        typeSpinner.setAdapter(adapter);
        page.addView(typeSpinner, fieldParams());

        page.addView(label("KAÇ SANİYE SONRA ÇALSIN?"));
        secondsInput = new EditText(this);
        secondsInput.setSingleLine(true); secondsInput.setInputType(2); secondsInput.setText("15");
        secondsInput.setHint("Saniye"); styleInput(secondsInput);
        page.addView(secondsInput, fieldParams());

        Button schedule = new Button(this);
        schedule.setText("ARAMAYI ZAMANLA");
        schedule.setTextColor(Color.WHITE);
        schedule.setAllCaps(false);
        schedule.setTextSize(15);
        schedule.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        schedule.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF20C76A));
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(-1, dp(56));
        btnLp.topMargin = dp(24); page.addView(schedule, btnLp);
        schedule.setOnClickListener(v -> scheduleCall());

        Button now = new Button(this);
        now.setText("ŞİMDİ TEST ET");
        now.setAllCaps(false); now.setTextColor(0xFF20C76A);
        now.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF18352A));
        LinearLayout.LayoutParams nowLp = new LinearLayout.LayoutParams(-1, dp(52));
        nowLp.topMargin = dp(10); page.addView(now, nowLp);
        now.setOnClickListener(v -> launchCall());

        Button permissions = new Button(this);
        permissions.setText("TAM EKRAN / ALARM İZİNLERİ");
        permissions.setAllCaps(false);
        permissions.setTextColor(0xFFB7C9C1);
        permissions.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF18352A));
        LinearLayout.LayoutParams permLp = new LinearLayout.LayoutParams(-1, dp(48));
        permLp.topMargin = dp(8); page.addView(permissions, permLp);
        permissions.setOnClickListener(v -> openSpecialAccess());

        status = text("Arama simülasyonu hazır.", 13, 0xFF9FB0AA, false);
        LinearLayout.LayoutParams st = new LinearLayout.LayoutParams(-1,-2);
        st.topMargin = dp(18); page.addView(status, st);

        TextView note = text("Not: Bu uygulama gerçek WhatsApp araması yapmaz. Gelen ekran yerel bir arama simülasyonudur. Tam ekran gösterim Android izinlerine ve cihaz ayarlarına bağlıdır.", 12, 0xFF82938D, false);
        LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(-1,-2);
        noteLp.topMargin = dp(28); page.addView(note, noteLp);
        setContentView(scroll);
    }

    private TextView label(String s) {
        TextView t = text(s, 11, 0xFF8DA49A, true);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2);
        p.topMargin = dp(22); p.bottomMargin = dp(7);
        t.setLayoutParams(p); return t;
    }
    private LinearLayout.LayoutParams fieldParams() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(54));
        return p;
    }
    private void styleInput(EditText e) {
        e.setTextColor(Color.WHITE); e.setHintTextColor(0xFF71827B);
        e.setTextSize(16); e.setPadding(dp(14),0,dp(14),0);
        e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF355247));
    }


    private void openSpecialAccess() {
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                Intent i = new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                        Uri.parse("package:" + getPackageName()));
                startActivity(i);
            } else if (Build.VERSION.SDK_INT >= 31) {
                Intent i = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:" + getPackageName()));
                startActivity(i);
            } else {
                Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + getPackageName()));
                startActivity(i);
            }
        } catch (Exception e) {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + getPackageName()));
            startActivity(i);
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 20);
    }

    private String caller() {
        String n = nameInput.getText().toString().trim();
        return n.isEmpty() ? "Bilinmeyen kişi" : n;
    }
    private boolean video() { return typeSpinner.getSelectedItemPosition() == 1; }

    private void scheduleCall() {
        int seconds;
        try { seconds = Integer.parseInt(secondsInput.getText().toString().trim()); }
        catch (Exception e) { seconds = 15; }
        seconds = Math.max(5, Math.min(seconds, 86400));
        Intent i = new Intent(this, CallReceiver.class);
        i.putExtra("caller", caller());
        i.putExtra("video", video());
        PendingIntent pi = PendingIntent.getBroadcast(this, 1001, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am = (AlarmManager)getSystemService(ALARM_SERVICE);
        long when = System.currentTimeMillis() + seconds * 1000L;
        try {
            if (Build.VERSION.SDK_INT >= 23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, pi);
            else am.setExact(AlarmManager.RTC_WAKEUP, when, pi);
            status.setText("Arama " + seconds + " saniye sonra planlandı.");
        } catch (SecurityException ex) {
            status.setText("Tam zamanında alarm için Alarmlar ve hatırlatıcılar iznini aç.");
            if (Build.VERSION.SDK_INT >= 31) {
                Intent settings = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:" + getPackageName()));
                startActivity(settings);
            }
        }
    }

    private void launchCall() {
        Intent i = new Intent(this, CallActivity.class);
        i.putExtra("caller", caller()); i.putExtra("video", video());
        startActivity(i);
    }
}
