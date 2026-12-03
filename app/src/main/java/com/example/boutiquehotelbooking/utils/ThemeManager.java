package com.example.boutiquehotelbooking.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public final class ThemeManager {

    private static final String PREFS_NAME = "app_prefs";
    private static final String KEY_DARK_THEME = "dark_theme";

    private ThemeManager() {
    }

    public static boolean isDarkTheme(Context context) {
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        return prefs.getBoolean(KEY_DARK_THEME, false);
    }

    public static void applyTheme(Context context) {
        int targetMode = isDarkTheme(context)
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO;

        if (AppCompatDelegate.getDefaultNightMode() != targetMode) {
            AppCompatDelegate.setDefaultNightMode(targetMode);
        }
    }

    public static void saveThemePreference(
            Context context,
            boolean isDarkMode
    ) {
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        prefs.edit()
                .putBoolean(KEY_DARK_THEME, isDarkMode)
                .apply();

        applyTheme(context);
    }
}