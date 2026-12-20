package ai.elimu.launcher.ui

import ai.elimu.launcher.R
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.core.content.ContextCompat
import kotlin.math.PI
import kotlin.math.cos
import kotlin.random.Random

/**
 * Draws a few stars that slowly fade in and out. It is placed on top of the Launcher's background image.
 *
 * The blinking is intentionally gentle (smooth fades, at most one blink every 2 seconds per star) so
 * that it neither distracts the children from the learning apps nor causes discomfort. The animation
 * only runs while the window is visible, to avoid draining the battery of low-end devices.
 */
class BlinkingStarsView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    private class Star(
        val drawable: Drawable,
        /** Position of the star's center, as a fraction of the view's width/height. */
        val x: Float,
        val y: Float,
        val sizePx: Int,
        /** Where in the blink cycle the star starts, so that the stars don't blink in sync. */
        val phase: Float,
        /** Number of blinks per animation cycle. */
        val blinksPerCycle: Int,
    )

    private val stars: List<Star>

    /** Progress (0..1) of the current animation cycle. */
    private var progress = 0f

    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = CYCLE_DURATION_MS
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            progress = it.animatedValue as Float
            invalidate()
        }
    }

    init {
        // A fixed seed gives the stars the same positions every time (e.g. after rotating the device)
        val random = Random(RANDOM_SEED)
        val density = resources.displayMetrics.density
        val yellow = ContextCompat.getColor(context, R.color.star_yellow)
        val white = ContextCompat.getColor(context, R.color.star_white)
        stars = List(STAR_COUNT) { index ->
            // Mutate the drawable, so that each star can have its own color and alpha
            val drawable = ContextCompat.getDrawable(context, R.drawable.ic_star)!!.mutate()
            drawable.setTint(if (index % 2 == 0) yellow else white)
            Star(
                drawable = drawable,
                x = random.nextFloat(),
                y = random.nextFloat(),
                sizePx = (random.nextInt(MIN_SIZE_DP, MAX_SIZE_DP + 1) * density).toInt(),
                phase = random.nextFloat(),
                blinksPerCycle = random.nextInt(1, MAX_BLINKS_PER_CYCLE + 1),
            )
        }
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (visibility == VISIBLE) {
            startBlinking()
        } else {
            stopBlinking()
        }
    }

    override fun onDetachedFromWindow() {
        stopBlinking()
        super.onDetachedFromWindow()
    }

    private fun startBlinking() {
        if (!ValueAnimator.areAnimatorsEnabled()) {
            // Respect the user's "Remove animations" setting: show the stars without blinking
            progress = 0f
            invalidate()
            return
        }
        if (!animator.isStarted) {
            animator.start()
        }
    }

    private fun stopBlinking() {
        animator.cancel()
    }

    override fun onDraw(canvas: Canvas) {
        for (star in stars) {
            // Smooth fade between MIN_ALPHA and fully visible
            val wave = 0.5f - 0.5f * cos(2.0 * PI * (progress * star.blinksPerCycle + star.phase)).toFloat()
            val alpha = MIN_ALPHA + (1f - MIN_ALPHA) * wave
            star.drawable.alpha = (alpha * 255).toInt()

            val centerX = (star.x * width).toInt()
            val centerY = (star.y * height).toInt()
            val halfSize = star.sizePx / 2
            star.drawable.setBounds(
                centerX - halfSize,
                centerY - halfSize,
                centerX + halfSize,
                centerY + halfSize,
            )
            star.drawable.draw(canvas)
        }
    }

    companion object {
        private const val RANDOM_SEED = 36
        private const val STAR_COUNT = 12
        private const val MIN_SIZE_DP = 6
        private const val MAX_SIZE_DP = 12
        private const val MIN_ALPHA = 0.1f

        /** Every star blinks 1-3 times per cycle, i.e. once every 2-6 seconds. */
        private const val CYCLE_DURATION_MS = 6_000L
        private const val MAX_BLINKS_PER_CYCLE = 3
    }
}
