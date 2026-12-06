package tr.ht.wafakecall;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.os.Build;

public class CallReceiver extends BroadcastReceiver {
    public static final String CHANNEL = "incoming_simulated_calls";

    @Override public void onReceive(Context context, Intent intent) {
        String caller = intent.getStringExtra("caller");
        boolean video = intent.getBooleanExtra("video", false);
        createChannel(context);

        Intent full = new Intent(context, CallActivity.class);
        full.putExtra("caller", caller == null ? "Bilinmeyen kişi" : caller);
        full.putExtra("video", video);
        full.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent fullPi = PendingIntent.getActivity(context, 2001, full,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, CHANNEL)
                : new Notification.Builder(context);
        builder.setSmallIcon(android.R.drawable.sym_call_incoming)
                .setContentTitle(caller == null ? "Gelen arama" : caller)
                .setContentText(video ? "Gelen görüntülü arama" : "Gelen sesli arama")
                .setCategory(Notification.CATEGORY_CALL)
                .setPriority(Notification.PRIORITY_MAX)
                .setFullScreenIntent(fullPi, true)
                .setContentIntent(fullPi)
                .setAutoCancel(true)
                .setOngoing(true);
        NotificationManager nm = (NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);
        nm.notify(77, builder.build());
    }

    private void createChannel(Context c) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationChannel ch = new NotificationChannel(CHANNEL, "Gelen arama simülasyonları",
                    NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Zamanlanmış yerel arama simülasyonları");
            ch.enableVibration(true);
            ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            nm.createNotificationChannel(ch);
        }
    }
}
