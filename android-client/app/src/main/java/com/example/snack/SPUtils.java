package com.example.snack;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public class SPUtils {
    private static final String SP_NAME = "app_settings";
    private static SharedPreferences sp;

    // Key 常量
    public static final String KEY_NIGHT_MODE = "night_mode";
    public static final String KEY_FONT_SCALE = "font_scale";
    public static final String KEY_PUSH_ENABLE = "push_enable";

    private static SharedPreferences getSP(Context context) {
        if (sp == null) {
            sp = context.getApplicationContext().getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
        }
        return sp;
    }

    // 读写int
    public static int getInt(Context context, String key, int defValue) {
        return getSP(context).getInt(key, defValue);
    }

    public static void putInt(Context context, String key, int value) {
        getSP(context).edit().putInt(key, value).apply();
    }

    // 读写float
    public static float getFloat(Context context, String key, float defValue) {
        return getSP(context).getFloat(key, defValue);
    }

    public static void putFloat(Context context, String key, float value) {
        getSP(context).edit().putFloat(key, value).apply();
    }

    // 读写boolean
    public static boolean getBoolean(Context context, String key, boolean defValue) {
        return getSP(context).getBoolean(key, defValue);
    }

    public static void putBoolean(Context context, String key, boolean value) {
        getSP(context).edit().putBoolean(key, value).apply();
    }

    /**
     * 初始化应用全局主题，在 MainActivity.onCreate 最前面调用
     */
    public static void initAppTheme(Context context) {
        int mode = getInt(context, KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        AppCompatDelegate.setDefaultNightMode(mode);
    }
    // 用户登录存储key
    private static final String KEY_LOGIN_USER = "login_user_json";

    // 保存完整登录用户（账号密码昵称头像永久本地保存）
    public static void saveLoginUser(Context context, User user){
        SharedPreferences sp = getSP(context);
        sp.edit().putString(KEY_LOGIN_USER, JsonUtil.toJson(user)).apply();
    }

    // 获取本地登录用户
    public static User getLoginUser(Context context){
        SharedPreferences sp = getSP(context);
        String json = sp.getString(KEY_LOGIN_USER, "");
        if(json.isEmpty()) return null;
        return JsonUtil.parseUser(json);
    }

    // 清空登录信息（退出登录调用）
    public static void clearLoginUser(Context context){
        SharedPreferences sp = getSP(context);
        sp.edit().remove(KEY_LOGIN_USER).apply();
    }
}
