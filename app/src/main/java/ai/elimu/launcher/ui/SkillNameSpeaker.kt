package ai.elimu.launcher.ui

import android.content.Context
import android.speech.tts.TextToSpeech
import timber.log.Timber
import java.util.Locale

/**
 * Speaks the names of the skill categories, for students who cannot read them yet.
 * Call [shutdown] when done.
 */
class SkillNameSpeaker(context: Context) {

    private var isReady = false

    private val textToSpeech: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        Timber.i("TextToSpeech onInit status: $status")
        isReady = status == TextToSpeech.SUCCESS
        if (isReady) {
            val result = textToSpeech.setLanguage(Locale.getDefault())
            Timber.i("TextToSpeech setLanguage result: $result")
        }
    }

    fun speak(skillLabel: String) {
        if (!isReady) {
            Timber.w("TextToSpeech is not ready")
            return
        }
        // Remove the leading emoji, which would otherwise be read aloud as well
        val skillName = skillLabel.replaceFirst(Regex("^[^\\p{L}]+"), "")
        textToSpeech.speak(skillName, TextToSpeech.QUEUE_FLUSH, null, "skill_name")
    }

    fun stop() {
        textToSpeech.stop()
    }

    fun shutdown() {
        textToSpeech.shutdown()
    }
}
