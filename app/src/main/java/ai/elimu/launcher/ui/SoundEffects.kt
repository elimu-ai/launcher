package ai.elimu.launcher.ui

import ai.elimu.launcher.R
import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

/**
 * Plays the short audio effects used in the home screens. Call [release] when done.
 */
class SoundEffects(context: Context) {

    private val soundPool = SoundPool.Builder()
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val pressSoundId = soundPool.load(context, R.raw.press, 1)
    private val swipeSoundId = soundPool.load(context, R.raw.swipe, 1)

    fun playPress() {
        play(pressSoundId)
    }

    fun playSwipe() {
        play(swipeSoundId)
    }

    fun release() {
        soundPool.release()
    }

    private fun play(soundId: Int) {
        soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
    }
}
