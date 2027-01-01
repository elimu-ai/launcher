package ai.elimu.launcher.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

/**
 * Draws an alien which climbs out of a hole, looks around, and ducks back down again.
 *
 * It is shown when there are no apps for a skill, to tell a child who may not be able to read yet
 * that there is nothing here. The animation only runs while the view is on screen, to avoid
 * draining the battery of low-end devices.
 */
class PeekingAlienView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    /** The position in the animation loop (0..1). */
    private var progress = STILL_PROGRESS

    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = LOOP_DURATION_MS
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            progress = it.animatedValue as Float
            invalidate()
        }
    }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        // Draw on a 100x100 grid, centered in the view
        val scale = min(width, height) / 100f
        canvas.translate(width / 2f - 50 * scale, height / 2f - 50 * scale)
        canvas.scale(scale, scale)

        paint.color = HOLE_RIM_COLOR
        canvas.drawOval(10f, 70f, 90f, 94f, paint)
        paint.color = Color.BLACK
        canvas.drawOval(16f, 73f, 84f, 91f, paint)

        canvas.save()
        // Hide the part of the alien which is still down in the hole
        canvas.clipRect(0f, 0f, 100f, HOLE_Y)
        // 0 when fully out of the hole, ALIEN_HEIGHT when fully hidden
        canvas.translate(0f, ALIEN_HEIGHT * (1 - emergence()))
        drawAlien(canvas, lookDirection())
        canvas.restore()
    }

    /** How far the alien is out of the hole (0..1). */
    private fun emergence() = when {
        progress < 0.2f -> ease(progress / 0.2f)
        progress < 0.8f -> 1f
        progress < 0.9f -> 1 - ease((progress - 0.8f) / 0.1f)
        else -> 0f
    }

    /** Where the alien is looking: from -1 (left) to 1 (right). */
    private fun lookDirection() = when {
        progress < 0.3f || progress > 0.7f -> 0f
        // One full turn: left, then right, then back to the middle
        else -> -sin((progress - 0.3f) / 0.4f * 2 * PI.toFloat())
    }

    private fun ease(fraction: Float) = fraction * fraction * (3 - 2 * fraction)

    private fun drawAlien(canvas: Canvas, look: Float) {
        paint.color = ALIEN_COLOR
        paint.strokeWidth = 3f
        // Antennae
        canvas.drawLine(38f, 36f, 30f, 20f, paint)
        canvas.drawLine(62f, 36f, 70f, 20f, paint)
        canvas.drawCircle(30f, 20f, 4f, paint)
        canvas.drawCircle(70f, 20f, 4f, paint)
        // Body and head
        canvas.drawRoundRect(36f, 60f, 64f, 100f, 12f, 12f, paint)
        canvas.drawOval(24f, 28f, 76f, 72f, paint)

        // The face turns towards where the alien is looking
        val faceX = 50f + look * 6f
        paint.color = Color.WHITE
        canvas.drawCircle(faceX - 10f, 48f, 8f, paint)
        canvas.drawCircle(faceX + 10f, 48f, 8f, paint)
        paint.color = Color.BLACK
        canvas.drawCircle(faceX - 10f + look * 3f, 48f, 4f, paint)
        canvas.drawCircle(faceX + 10f + look * 3f, 48f, 4f, paint)
        canvas.drawOval(faceX - 4f, 60f, faceX + 4f, 65f, paint)
    }

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        // Respect the "Remove animations" setting: the alien then stays still, out of its hole
        if (isVisible && ValueAnimator.areAnimatorsEnabled()) {
            if (!animator.isStarted) animator.start()
        } else {
            animator.cancel()
            progress = STILL_PROGRESS
            invalidate()
        }
    }

    companion object {
        private const val LOOP_DURATION_MS = 5_000L

        private const val STILL_PROGRESS = 0.5f

        private const val HOLE_Y = 82f
        private const val ALIEN_HEIGHT = 68f

        private val ALIEN_COLOR = Color.rgb(124, 210, 90)
        private val HOLE_RIM_COLOR = Color.rgb(120, 100, 90)
    }
}
