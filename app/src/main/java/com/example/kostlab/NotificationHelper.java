package com.example.kostlab;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

/** Menampilkan notifikasi sistem (muncul di status bar HP) dan menyimpan penanda "sudah diberi tahu". */
public class NotificationHelper {
    public static final String CHANNEL_ID = "kostlab_updates";
    static final String PREFS = "kostlab_notif";

    public static void createChannel(Context c) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationChannel ch = new NotificationChannel(CHANNEL_ID, "KostLab updates", NotificationManager.IMPORTANCE_HIGH);
        ch.setDescription("Bills, requests and announcements from your kost");
        c.getSystemService(NotificationManager.class).createNotificationChannel(ch);
    }

    public static boolean canPost(Context c) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            && ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return false;
        return NotificationManagerCompat.from(c).areNotificationsEnabled();
    }

    public static void show(Context c, String docId, String title, String msg) {
        if (!canPost(c)) return;
        createChannel(c);
        Intent open = new Intent(c, SplashActivity.class).putExtra("open_notif", true)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder n = new NotificationCompat.Builder(c, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notifications)
            .setContentTitle(title == null ? "KostLab" : title)
            .setContentText(msg)
            .setStyle(new NotificationCompat.BigTextStyle().bigText(msg))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setColor(ContextCompat.getColor(c, R.color.brand_primary))
            .setAutoCancel(true)
            .setContentIntent(pi);
        try { NotificationManagerCompat.from(c).notify(docId.hashCode(), n.build()); } catch (SecurityException ignored) { }
    }

    // ---- penanda: notifikasi dengan tanggal <= nilai ini sudah pernah ditampilkan ----
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE); }
    static long lastShown(Context c, String uid) {
        SharedPreferences p = prefs(c); String k = "last_" + uid;
        if (!p.contains(k)) { p.edit().putLong(k, System.currentTimeMillis()).apply(); } // pertama kali: jangan banjiri notifikasi lama
        return p.getLong(k, System.currentTimeMillis());
    }
    static void markShown(Context c, String uid, long ms) {
        if (ms > lastShown(c, uid)) prefs(c).edit().putLong("last_" + uid, ms).apply();
    }
    public static void clear(Context c) { prefs(c).edit().clear().apply(); }
}
