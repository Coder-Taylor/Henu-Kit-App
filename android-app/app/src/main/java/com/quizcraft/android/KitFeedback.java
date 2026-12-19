package com.quizcraft.android;

import android.content.Context;
import android.media.AudioManager;
import android.media.ToneGenerator;

/** Small, generated cues for devices without a useful vibration motor. */
public final class KitFeedback {
    public enum Cue { TAP, CHARGE, RELEASE, CELEBRATION }

    private static ToneGenerator generator;
    private static int lastVolume = -1;

    private KitFeedback() { }

    public static void play(Context context, Cue cue) {
        if (!FeedbackSettings.isSoundEnabled(context)) return;
        int volume = cue == Cue.CELEBRATION ? 72 : cue == Cue.CHARGE ? 58 : 46;
        try {
            synchronized (KitFeedback.class) {
                if (generator == null || volume != lastVolume) {
                    if (generator != null) generator.release();
                    generator = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, volume);
                    lastVolume = volume;
                }
                int tone;
                int duration;
                switch (cue) {
                    case CHARGE:
                        tone = ToneGenerator.TONE_PROP_BEEP2;
                        duration = 150;
                        break;
                    case RELEASE:
                        tone = ToneGenerator.TONE_PROP_ACK;
                        duration = 90;
                        break;
                    case CELEBRATION:
                        tone = ToneGenerator.TONE_PROP_PROMPT;
                        duration = 260;
                        break;
                    default:
                        tone = ToneGenerator.TONE_PROP_BEEP;
                        duration = 45;
                        break;
                }
                generator.startTone(tone, duration);
            }
        } catch (RuntimeException ignored) {
            // A vendor audio service may reject ToneGenerator. Visual feedback
            // and vibration remain independent and continue to work.
        }
    }

    public static void release() {
        synchronized (KitFeedback.class) {
            if (generator != null) {
                generator.release();
                generator = null;
                lastVolume = -1;
            }
        }
    }
}
