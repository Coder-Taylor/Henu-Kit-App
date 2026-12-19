package com.quizcraft.android;

import android.content.Context;

/** Preferences for optional sound cues. Sound is deliberately off by default. */
public final class FeedbackSettings {
    private static final String PREFS = "henu_kit_settings";
    private static final String KEY_SOUND = "sound_feedback";

    private FeedbackSettings() { }

    public static boolean isSoundEnabled(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_SOUND, false);
    }

    public static void setSoundEnabled(Context context, boolean enabled) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_SOUND, enabled).apply();
    }
}
