package com.nahnumuslimoon.app;

import android.Manifest;
import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.widget.Toast;
import android.content.pm.PackageManager;
import android.app.AlarmManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;

public class MainActivity extends Activity {
    private WebView web;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(android.graphics.Color.rgb(8,12,36));
        getWindow().setNavigationBarColor(android.graphics.Color.rgb(8,12,36));
        web = new WebView(this);
        WebSettings s = web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setMediaPlaybackRequiresUserGesture(false);
        web.setWebViewClient(new WebViewClient()); web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new NativePrayerBridge(this), "NahnuNative");
        setContentView(web); web.loadUrl("file:///android_asset/index.html");
        requestNeededPermissions();
    }
    private void requestNeededPermissions() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 44);
        if (Build.VERSION.SDK_INT >= 31) {
            AlarmManager am = (AlarmManager)getSystemService(ALARM_SERVICE);
            if (!am.canScheduleExactAlarms()) {
                try { startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:"+getPackageName()))); } catch(Exception ignored) {}
            }
        }
    }
    @Override public void onBackPressed() { if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed(); }

    public static class NativePrayerBridge {
        private final Context c;
        NativePrayerBridge(Context c) { this.c = c; }
        @JavascriptInterface public void schedulePrayer(String prayerName, long epochMillis) {
            PrayerAlarmReceiver.schedule(c, prayerName, epochMillis);
        }
        @JavascriptInterface public void cancelPrayer(String prayerName) { PrayerAlarmReceiver.cancel(c, prayerName); }
        @JavascriptInterface public void testAdhan() {
            Intent i = new Intent(c, AdhanPlaybackService.class); i.putExtra("prayer", "تجربة الأذان");
            if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i); else c.startService(i);
        }
        @JavascriptInterface public boolean isNativeApp() { return true; }
    }
}
