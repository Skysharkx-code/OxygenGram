package org.telegram.oxygen.core;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONObject;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.NotificationCenter;

public final class OxygenConfig {

    private static final String PREFS_NAME = "oxygengram_config_v1";
    private static SharedPreferences prefs;

    // Параметры интерфейса (кэшируются в памяти для 120/144 FPS)
    public static int avatarCornerRadiusPercent = 50; // 50 = круг, 24 = squircle, 12 = скругленный квадрат
    public static int avatarSizeDp = 54;
    public static int bubbleRadiusDp = 18;
    public static boolean amoledBlackEnabled = false;
    public static boolean dynamicColorEnabled = true;

    // Параметры приватности
    public static boolean suppressReadReceipts = false;
    public static boolean suppressTypingStatus = false;
    public static boolean hideNotificationContent = false;
    public static boolean confirmBeforeForward = true;

    // Параметры производительности
    public static boolean reduceAnimationsOnLowRam = false;

    private OxygenConfig() {}

    public static void init(Context context) {
        if (prefs != null) {
            return;
        }
        Context appContext = context != null ? context : ApplicationLoader.applicationContext;
        prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        reloadFromDisk();
    }

    public static void reloadFromDisk() {
        if (prefs == null) return;
        avatarCornerRadiusPercent = prefs.getInt("avatar_radius", 50);
        avatarSizeDp = prefs.getInt("avatar_size_dp", 54);
        bubbleRadiusDp = prefs.getInt("bubble_radius_dp", 18);
        amoledBlackEnabled = prefs.getBoolean("amoled_black", false);
        dynamicColorEnabled = prefs.getBoolean("dynamic_color", true);

        suppressReadReceipts = prefs.getBoolean("privacy_no_read", false);
        suppressTypingStatus = prefs.getBoolean("privacy_no_typing", false);
        hideNotificationContent = prefs.getBoolean("privacy_hide_notif", false);
        confirmBeforeForward = prefs.getBoolean("privacy_confirm_forward", true);

        reduceAnimationsOnLowRam = prefs.getBoolean("perf_low_ram_mode", false);
    }

    public static void setInt(String key, int value) {
        if (prefs != null) {
            prefs.edit().putInt(key, value).apply();
        }
        reloadFromDisk();
        notifyUiChanged();
    }

    public static void setBoolean(String key, boolean value) {
        if (prefs != null) {
            prefs.edit().putBoolean(key, value).apply();
        }
        reloadFromDisk();
        notifyUiChanged();
    }

    public static String exportProfileJson(String profileName) {
        try {
            JSONObject obj = new JSONObject();
            obj.put("client", "OxygenGram");
            obj.put("profile_name", profileName);
            obj.put("schema_version", 1);
            obj.put("avatar_radius", avatarCornerRadiusPercent);
            obj.put("avatar_size_dp", avatarSizeDp);
            obj.put("bubble_radius_dp", bubbleRadiusDp);
            obj.put("amoled_black", amoledBlackEnabled);
            obj.put("dynamic_color", dynamicColorEnabled);
            return obj.toString(2);
        } catch (Exception e) {
            return "{}";
        }
    }

    private static void notifyUiChanged() {
        NotificationCenter.getGlobalInstance().postNotificationName(
                NotificationCenter.didSetNewTheme
        );
    }
}
