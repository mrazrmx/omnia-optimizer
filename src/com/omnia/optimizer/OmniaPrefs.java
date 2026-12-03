package com.omnia.optimizer;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import java.util.Locale;

/**
 * Preferencias centrais do Omnia Optimizer (v7.0).
 * Controla tema (Claro/Escuro/Sistema), idioma (PT/EN), haptico, atualizacao automatica e dados Sobre/Pix.
 */
public final class OmniaPrefs {

    private static final String PREF = "omnia_app_prefs_v7";

    public static final int THEME_SYSTEM = 0;
    public static final int THEME_LIGHT = 1;
    public static final int THEME_DARK = 2;

    public static final String LANG_SYSTEM = "system";
    public static final String LANG_PT = "pt";
    public static final String LANG_EN = "en";

    // Personalize sua chave Pix e link de suporte/GitHub aqui:
    public static final String PIX_KEY_DEFAULT = "4a647314-bc8d-4151-be10-f6f00cc850b5";
    public static final String GITHUB_RELEASES_URL = "https://github.com/mrazrmx/omnia-optimizer/releases";
    public static final String SUPPORT_EMAIL = "mrazrmx@gmail.com";

    private OmniaPrefs() {}

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public static int getThemeMode(Context ctx) {
        return prefs(ctx).getInt("theme_mode", THEME_SYSTEM);
    }

    public static void setThemeMode(Context ctx, int mode) {
        prefs(ctx).edit().putInt("theme_mode", mode).apply();
    }

    public static boolean isDynamicColors(Context ctx) {
        return prefs(ctx).getBoolean("dynamic_colors", true);
    }

    public static void setDynamicColors(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean("dynamic_colors", enabled).apply();
    }

    public static boolean isHapticsEnabled(Context ctx) {
        return prefs(ctx).getBoolean("haptics_enabled", true);
    }

    public static void setHapticsEnabled(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean("haptics_enabled", enabled).apply();
    }

    public static String getLanguage(Context ctx) {
        return prefs(ctx).getString("app_lang", LANG_SYSTEM);
    }

    public static void setLanguage(Context ctx, String lang) {
        prefs(ctx).edit().putString("app_lang", lang).apply();
    }

    public static boolean isAutoUpdateEnabled(Context ctx) {
        return prefs(ctx).getBoolean("auto_update", false);
    }

    public static void setAutoUpdateEnabled(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean("auto_update", enabled).apply();
    }

    public static boolean isAutoCollectOnCharge(Context ctx) {
        return prefs(ctx).getBoolean("auto_collect_charge", true);
    }

    public static void setAutoCollectOnCharge(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean("auto_collect_charge", enabled).apply();
    }

    public static boolean isStartOnBootEnabled(Context ctx) {
        return prefs(ctx).getBoolean("start_on_boot", false);
    }

    public static void setStartOnBootEnabled(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean("start_on_boot", enabled).apply();
    }

    public static String getPixKey(Context ctx) {
        return prefs(ctx).getString("pix_key", PIX_KEY_DEFAULT);
    }

    public static void setPixKey(Context ctx, String key) {
        prefs(ctx).edit().putString("pix_key", key != null ? key.trim() : PIX_KEY_DEFAULT).apply();
    }

    public static boolean isEnglish(Context ctx) {
        String lang = getLanguage(ctx);
        if (LANG_EN.equals(lang)) return true;
        if (LANG_PT.equals(lang)) return false;
        Locale loc = Locale.getDefault();
        return loc != null && "en".equalsIgnoreCase(loc.getLanguage());
    }

    public static Context wrapContext(Context base) {
        String lang = getLanguage(base);
        int themeMode = getThemeMode(base);
        Configuration cfg = new Configuration(base.getResources().getConfiguration());
        if (LANG_PT.equals(lang)) {
            Locale pt = new Locale("pt", "BR");
            Locale.setDefault(pt);
            cfg.setLocale(pt);
        } else if (LANG_EN.equals(lang)) {
            Locale en = Locale.US;
            Locale.setDefault(en);
            cfg.setLocale(en);
        }
        if (themeMode == THEME_LIGHT) {
            cfg.uiMode = (cfg.uiMode & ~Configuration.UI_MODE_NIGHT_MASK) | Configuration.UI_MODE_NIGHT_NO;
        } else if (themeMode == THEME_DARK) {
            cfg.uiMode = (cfg.uiMode & ~Configuration.UI_MODE_NIGHT_MASK) | Configuration.UI_MODE_NIGHT_YES;
        }
        return base.createConfigurationContext(cfg);
    }

    public static String exportSummaryJson(Context ctx) {
        return "{\n"
                + "  \"theme_mode\": " + getThemeMode(ctx) + ",\n"
                + "  \"dynamic_colors\": " + isDynamicColors(ctx) + ",\n"
                + "  \"haptics_enabled\": " + isHapticsEnabled(ctx) + ",\n"
                + "  \"app_lang\": \"" + getLanguage(ctx) + "\",\n"
                + "  \"auto_update\": " + isAutoUpdateEnabled(ctx) + ",\n"
                + "  \"auto_collect_charge\": " + isAutoCollectOnCharge(ctx) + "\n"
                + "}\n";
    }
}
