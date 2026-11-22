package com.novacalc.app.ui;

import android.content.Context;
import android.media.AudioManager;
import android.view.HapticFeedbackConstants;
import android.view.SoundEffectConstants;
import android.view.View;

/** Optional app-level tactile response, shared by all five independent modes.
 * Uses Android's own key-click feedback instead of a custom audio asset or
 * vibration waveform. No VIBRATE permission, background audio, or looping effects.
 */
public final class KeyFeedback {
    private KeyFeedback() {}

    /** Respect the device's system sound profile and the global touch-sound setting. */
    private static boolean mayPlaySound(Context context) {
        if (context == null) return false;
        Object service = context.getSystemService(Context.AUDIO_SERVICE);
        if (!(service instanceof AudioManager)) return false;
        AudioManager audio = (AudioManager) service;
        return audio.getRingerMode() == AudioManager.RINGER_MODE_NORMAL;
    }

    public static void emit(View source, boolean vibration, boolean sound) {
        if (source == null) return;
        if (vibration) source.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        if (sound && mayPlaySound(source.getContext())) {
            AudioManager audio = (AudioManager) source.getContext().getSystemService(Context.AUDIO_SERVICE);
            if (audio != null) audio.playSoundEffect(SoundEffectConstants.CLICK);
        }
    }
}
