package com.sdhy.sims;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SharedPreferences 工具类。
 * 负责保存"记住用户名和密码"的登录信息，以及最近一次注册的用户名。
 */
public class PrefsUtil {

    private static final String PREFS_NAME = "sims_prefs";

    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_REMEMBER = "remember";
    private static final String KEY_LAST_USERNAME = "last_username";

    private PrefsUtil() {
    }

    private static SharedPreferences getPrefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** 保存勾选了"记住用户名和密码"的账号信息 */
    public static void saveLogin(Context context, String username, String password) {
        getPrefs(context).edit()
                .putString(KEY_USERNAME, username)
                .putString(KEY_PASSWORD, password)
                .putBoolean(KEY_REMEMBER, true)
                .apply();
    }

    /** 未勾选记住时，清除已保存的账号信息 */
    public static void clearLogin(Context context) {
        getPrefs(context).edit()
                .remove(KEY_USERNAME)
                .remove(KEY_PASSWORD)
                .putBoolean(KEY_REMEMBER, false)
                .apply();
    }

    public static boolean isRemember(Context context) {
        return getPrefs(context).getBoolean(KEY_REMEMBER, false);
    }

    public static String getUsername(Context context) {
        return getPrefs(context).getString(KEY_USERNAME, "");
    }

    public static String getPassword(Context context) {
        return getPrefs(context).getString(KEY_PASSWORD, "");
    }

    /** 注册成功后记录用户名，返回登录界面时自动带出 */
    public static void saveLastUsername(Context context, String username) {
        getPrefs(context).edit().putString(KEY_LAST_USERNAME, username).apply();
    }

    public static String getLastUsername(Context context) {
        return getPrefs(context).getString(KEY_LAST_USERNAME, "");
    }
}
