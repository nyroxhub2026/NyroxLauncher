package git.artdeell.mojo.input;

import android.content.Context;
import android.media.AudioManager;
import android.media.SoundPool;

import git.artdeell.mojo.R;
import git.artdeell.mojo.prefs.LauncherPreferences;

/** Original synthesized mechanical-style click feedback for on-screen controls. */
public final class PvpTouchFeedback {
    private static SoundPool sSoundPool;
    private static int sClickSoundId;
    private static boolean sClickLoaded;

    private PvpTouchFeedback() {}

    public static synchronized void playButtonPress(Context context) {
        if (!LauncherPreferences.PREF_PVP_TOUCH_SOUNDS || context == null) return;
        int volume = Math.max(0, Math.min(100, LauncherPreferences.PREF_PVP_SOUND_VOLUME));
        if (volume == 0) return;
        try {
            if (sSoundPool == null) {
                sSoundPool = new SoundPool(6, AudioManager.STREAM_MUSIC, 0);
                sSoundPool.setOnLoadCompleteListener((pool, sampleId, status) -> {
                    if (sampleId == sClickSoundId && status == 0) sClickLoaded = true;
                });
                sClickSoundId = sSoundPool.load(context.getApplicationContext(), R.raw.nyrox_click, 1);
            }
            if (sClickLoaded) {
                float gain = volume / 100f;
                sSoundPool.play(sClickSoundId, gain, gain, 1, 0, 1f);
            }
        } catch (RuntimeException ignored) {
            // Audio feedback must never interrupt gameplay.
        }
    }
}
