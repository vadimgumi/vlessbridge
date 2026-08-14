package com.vlessbridge;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SwitchReceiver extends BroadcastReceiver {

    static final String PREFS = "vlessbridge_prefs";
    static final String KEY_TARGET = "target_remark";
    static final String KEY_TIMESTAMP = "target_timestamp";

    private static final String V2RAYTUN_PACKAGE = "com.v2raytun.android";
    private static final String V2RAYTUN_MAIN_ACTIVITY = "com.v2raytun.android.ui.activity.MainActivity";
    private static final String DEBUG_LOG_NAME = "vlessbridge_debug.log";

    // Папка приложения на карте памяти — доступна без единого разрешения,
    // путь на устройстве: /sdcard/Android/data/com.vlessbridge/files/
    static void debugLog(Context context, String msg) {
        try {
            File dir = context.getExternalFilesDir(null);
            if (dir == null) return;
            String ts = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(new Date());
            FileWriter fw = new FileWriter(new File(dir, DEBUG_LOG_NAME), true);
            fw.write("[" + ts + "] " + msg + "\n");
            fw.close();
        } catch (IOException ignored) {
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        debugLog(context, "onReceive вызван");
        String remark = intent.getStringExtra("guid");

        if (remark == null || remark.trim().isEmpty()) {
            debugLog(context, "ОШИБКА: guid не передан");
            return;
        }

        debugLog(context, "Цель переключения: " + remark);

        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_TARGET, remark)
                .putLong(KEY_TIMESTAMP, System.currentTimeMillis())
                .apply();

        Intent launch = new Intent();
        launch.setClassName(V2RAYTUN_PACKAGE, V2RAYTUN_MAIN_ACTIVITY);
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(launch);
            debugLog(context, "V2RayTun запущен успешно, жду AccessibilityService");
        } catch (Exception e) {
            debugLog(context, "ОШИБКА запуска V2RayTun: " + e.getMessage());
        }
    }
}
