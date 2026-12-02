package com.nahnumuslimoon.app;

import android.app.*;
import android.content.*;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;

public class AdhanPlaybackService extends Service {
    private MediaPlayer player;
    private static final String CHANNEL = "adhan_channel";
    @Override public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(CHANNEL, "الأذان", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("تنبيهات ومشغل الأذان");
            ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);
        }
    }
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        String prayer = intent == null ? "الصلاة" : intent.getStringExtra("prayer");
        Notification.Builder nb = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CHANNEL) : new Notification.Builder(this);
        Notification n = nb.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("نحن مسلمون").setContentText("حان موعد " + (prayer == null ? "الصلاة" : prayer)).setOngoing(true).build();
        startForeground(71, n);
        try {
            if (player != null) { player.release(); player = null; }
            player = MediaPlayer.create(this, R.raw.adhan);
            if (player != null) { player.setOnCompletionListener(mp -> stopSelf()); player.setOnErrorListener((mp, what, extra) -> { stopSelf(); return true; }); player.start(); }
            else stopSelf();
        } catch (Exception e) { stopSelf(); }
        return START_NOT_STICKY;
    }
    @Override public void onDestroy() { if (player != null) { try { if (player.isPlaying()) player.stop(); } catch(Exception ignored){} player.release(); player=null; } stopForeground(true); super.onDestroy(); }
    @Override public IBinder onBind(Intent intent) { return null; }
}
