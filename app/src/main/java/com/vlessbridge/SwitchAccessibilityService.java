package com.vlessbridge;

import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import java.util.List;

public class SwitchAccessibilityService extends AccessibilityService {

    private static final String TAG = "VlessBridge";
    private static final long MAX_TARGET_AGE_MS = 60_000; // не пытаемся выполнить старую команду
    private static final int MAX_TAB_SWITCH_ATTEMPTS = 3;

    private String lastHandledTarget = null;
    private String currentTarget = null;
    private int tabSwitchAttempts = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        SharedPreferences prefs = getSharedPreferences(SwitchReceiver.PREFS, MODE_PRIVATE);
        String target = prefs.getString(SwitchReceiver.KEY_TARGET, null);
        long ts = prefs.getLong(SwitchReceiver.KEY_TIMESTAMP, 0);

        if (target == null) {
            return; // нет активной команды
        }
        if (System.currentTimeMillis() - ts > MAX_TARGET_AGE_MS) {
            return; // команда протухла, не выполняем
        }
        if (target.equals(lastHandledTarget)) {
            return; // эту команду уже выполнили
        }

        if (!target.equals(currentTarget)) {
            currentTarget = target;
            tabSwitchAttempts = 0;
        }

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) {
            return;
        }

        AccessibilityNodeInfo found = findNodeByText(root, target);
        if (found != null) {
            AccessibilityNodeInfo clickable = findClickableAncestor(found);
            if (clickable != null) {
                boolean ok = clickable.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                Log.i(TAG, "Клик по '" + target + "': " + ok);
                if (ok) {
                    lastHandledTarget = target;
                    prefs.edit().remove(SwitchReceiver.KEY_TARGET).apply();
                }
            } else {
                Log.w(TAG, "Нашёл текст '" + target + "', но нет кликабельного родителя");
            }
            return;
        }

        // Не нашли — возможно, мы не на вкладке "Конфигурации". Пробуем переключиться.
        if (tabSwitchAttempts < MAX_TAB_SWITCH_ATTEMPTS) {
            AccessibilityNodeInfo tab = findNodeByText(root, "Конфигурации");
            if (tab != null) {
                AccessibilityNodeInfo clickableTab = findClickableAncestor(tab);
                if (clickableTab != null) {
                    tabSwitchAttempts++;
                    boolean ok = clickableTab.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                    Log.i(TAG, "Переключаюсь на вкладку Конфигурации, попытка "
                            + tabSwitchAttempts + ": " + ok);
                }
            }
        }
    }

    private AccessibilityNodeInfo findNodeByText(AccessibilityNodeInfo root, String text) {
        if (root == null) return null;
        List<AccessibilityNodeInfo> matches = root.findAccessibilityNodeInfosByText(text);
        if (matches != null) {
            for (AccessibilityNodeInfo node : matches) {
                CharSequence nodeText = node.getText();
                CharSequence nodeDesc = node.getContentDescription();
                if ((nodeText != null && nodeText.toString().contains(text))
                        || (nodeDesc != null && nodeDesc.toString().contains(text))) {
                    return node;
                }
            }
            if (!matches.isEmpty()) {
                return matches.get(0);
            }
        }
        return null;
    }

    private AccessibilityNodeInfo findClickableAncestor(AccessibilityNodeInfo node) {
        AccessibilityNodeInfo current = node;
        int depth = 0;
        while (current != null && depth < 10) {
            if (current.isClickable()) {
                return current;
            }
            current = current.getParent();
            depth++;
        }
        return null;
    }

    @Override
    public void onInterrupt() {
        Log.w(TAG, "AccessibilityService прерван системой");
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        Log.i(TAG, "VlessBridge AccessibilityService подключен");
    }
}
