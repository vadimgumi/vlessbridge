package com.vlessbridge;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;

public class SwitchReceiver extends BroadcastReceiver {

    private static final String TAG = "VlessBridge";
    static final String PREFS = "vlessbridge_prefs";
    static final String KEY_TARGET = "target_remark";
    static final String KEY_TIMESTAMP = "target_timestamp";

    private static final String V2RAYTUN_PACKAGE = "com.v2raytun.android";
    private static final String V2RAYTUN_MAIN_ACTIVITY = "com.v2raytun.android.ui.activity.MainActivity";

    @Override
    public void onReceive(Context context, Intent intent) {
        String remark = intent.getStringExtra("guid");

        if (remark == null || remark.trim().isEmpty()) {
            Log.e(TAG, "Не передан текст сервера (guid), ничего не делаю");
            return;
        }

        Log.i(TAG, "Цель переключения: " + remark);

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
            Log.i(TAG, "V2RayTun запущен, жду AccessibilityService");
        } catch (Exception e) {
            Log.e(TAG, "Не смог запустить V2RayTun: " + e.getMessage(), e);
        }
    }
}
