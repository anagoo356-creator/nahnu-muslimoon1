package com.nahnumuslimoon.app;

import android.app.*;
import android.content.*;
import android.os.Build;

public class PrayerAlarmReceiver extends BroadcastReceiver {
    static final String CHANNEL = "adhan_channel";
    @Override public void onReceive(Context context, Intent intent) {
        String name = intent.getStringExtra("prayer");
        Intent play = new Intent(context, AdhanPlaybackService.class); play.putExtra("prayer", name == null ? "الصلاة" : name);
        if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(play); else context.startService(play);
    }
    static int requestCode(String name, long when) { return 31 * (name == null ? "prayer" : name).hashCode() + (int)(when / 60000L); }
    public static void schedule(Context c, String name, long when) {
        Intent i = new Intent(c, PrayerAlarmReceiver.class); i.putExtra("prayer", name);
        PendingIntent pi = PendingIntent.getBroadcast(c, requestCode(name, when), i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am = (AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        if (Build.VERSION.SDK_INT >= 23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, pi);
        else am.setExact(AlarmManager.RTC_WAKEUP, when, pi);
    }
    public static void cancel(Context c, String name) {
        // Exact alarms are keyed by prayer + timestamp; individual instances are replaced on recalculation.
    }
}
