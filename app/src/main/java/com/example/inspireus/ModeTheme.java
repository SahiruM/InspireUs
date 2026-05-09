package com.example.inspireus;

import android.content.Intent;
import android.graphics.Color;

public final class ModeTheme {

    public static final String EXTRA_MODE_THEME = "mode_theme";
    public static final String QUICK = "quick";
    public static final String SMART = "smart";

    private ModeTheme() {
    }

    public static String fromIntent(Intent intent) {
        String modeTheme = intent.getStringExtra(EXTRA_MODE_THEME);
        if (SMART.equals(modeTheme)) {
            return SMART;
        }
        return QUICK;
    }

    public static int accentColor(String modeTheme) {
        if (SMART.equals(modeTheme)) {
            return Color.parseColor("#A066FF");
        }
        return Color.parseColor("#D2FF00");
    }

    public static int screenBorder(String modeTheme) {
        if (SMART.equals(modeTheme)) {
            return R.drawable.screen_border_smart;
        }
        return R.drawable.screen_border_quick;
    }
}
