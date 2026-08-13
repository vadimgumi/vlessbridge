package com.vlessbridge;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

public class SwitchReceiver extends BroadcastReceiver {

    private static final String TAG = "VlessBridge";

    // Пакет и класс TaskerReceiver внутри V2RayTun — найдены декомпиляцией
    private static final String TARGET_PACKAGE = "com.v2raytun.android";
    private static final String TARGET_RECEIVER = "com.v2raytun.android.receiver.TaskerReceiver";
    private static final String TARGET_ACTION = "com.twofortyfouram.locale.intent.action.FIRE_SETTING";
    private static final String BUNDLE_EXTRA = "com.twofortyfouram.locale.intent.extra.BUNDLE";

    @Override
    public void onReceive(Context context, Intent intent) {
        String guid = intent.getStringExtra("guid");

        if (guid == null || guid.trim().isEmpty()) {
            Log.e(TAG, "Не передан guid, ничего не делаю");
            toast(context, "VlessBridge: guid не передан");
            return;
        }

        Log.i(TAG, "Переключаю V2RayTun на GUID: " + guid);

        Bundle innerBundle = new Bundle();
        innerBundle.putBoolean("tasker_extra_bundle_switch", true);
        innerBundle.putString("tasker_extra_bundle_guid", guid);

        Intent target = new Intent(TARGET_ACTION);
        target.setClassName(TARGET_PACKAGE, TARGET_RECEIVER);
        target.putExtra(BUNDLE_EXTRA, innerBundle);

        try {
            context.sendBroadcast(target);
            Log.i(TAG, "Broadcast отправлен успешно");
            toast(context, "VlessBridge: переключено на " + guid.substring(0, Math.min(8, guid.length())));
        } catch (Exception e) {
            Log.e(TAG, "Ошибка отправки broadcast: " + e.getMessage(), e);
            toast(context, "VlessBridge: ошибка — " + e.getMessage());
        }
    }

    private void toast(Context context, String msg) {
        try {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
        } catch (Exception ignored) {
            // Toast может не сработать из фонового broadcast-контекста на некоторых
            // версиях Android — это не критично, для отладки есть logcat.
        }
    }
}
