package ai.elimu.launcher.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Draws a moon circling the earth. It is placed on top of the globe, with the same bounds.
 *
 * The orbit is tilted, so that the moon passes in front of the earth, and then disappears behind
 * it. The moon moves slowly, to not distract the children from the learning apps. The animation only
 * runs while the window is visible, to avoid draining the battery of low-end devices.
 */
class OrbitingMoonView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    /** The moon's position along its orbit (0..1). It is in front of the earth during 0..0.5. */
    private var progress = START_PROGRESS

    private val animator = ValueAnimator.ofFloat(START_PROGRESS, START_PROGRESS + 1f).apply {
        duration = ORBIT_DURATION_MS
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            progress = it.animatedValue as Float
            invalidate()
        }
    }

    private val earthOutline = Path()

    // The moon is drawn with a radius of 1, and then moved and scaled into place
    private val moonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        // Lit from the upper left
        shader = RadialGradient(
            -0.4f, -0.4f, 1.6f,
            Color.WHITE, Color.rgb(158, 158, 172),
            Shader.TileMode.CLAMP,
        )
    }

    private val craterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(70, 80, 80, 100)
    }

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        super.onSizeChanged(width, height, oldWidth, oldHeight)
        earthOutline.rewind()
        earthOutline.addCircle(width / 2f, height / 2f, earthRadius(), Path.Direction.CW)
    }

    private fun earthRadius() = min(width, height) / 2f * EARTH_SIZE

    override fun onDraw(canvas: Canvas) {
        val angle = 2 * PI.toFloat() * progress
        // How close the moon is to the viewer: from -1 (far side) to 1 (near side)
        val depth = sin(angle)
        val earthRadius = earthRadius()

        canvas.save()
        if (depth < 0) {
            // Hide the part of the moon which is behind the earth
            canvas.clipOutPath(earthOutline)
        }
        canvas.translate(width / 2f, height / 2f)
        canvas.rotate(ORBIT_TILT_DEGREES)
        canvas.translate(
            cos(angle) * earthRadius * ORBIT_WIDTH,
            depth * earthRadius * ORBIT_HEIGHT,
        )
        // Keep the light coming from the same direction, regardless of the orbit's tilt
        canvas.rotate(-ORBIT_TILT_DEGREES)
        // The moon looks a bit smaller when it is farther away
        val moonRadius = earthRadius * MOON_SIZE * (1 + DEPTH_SCALE * depth)
        canvas.scale(moonRadius, moonRadius)

        canvas.drawCircle(0f, 0f, 1f, moonPaint)
        canvas.drawCircle(-0.35f, -0.2f, 0.22f, craterPaint)
        canvas.drawCircle(0.3f, 0.35f, 0.28f, craterPaint)
        canvas.drawCircle(0.35f, -0.45f, 0.14f, craterPaint)
        canvas.restore()
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        // Respect the user's "Remove animations" setting: the moon then stays still
        if (visibility == VISIBLE && ValueAnimator.areAnimatorsEnabled()) {
            if (!animator.isStarted) animator.start()
        } else {
            animator.cancel()
        }
    }

    override fun onDetachedFromWindow() {
        animator.cancel()
        super.onDetachedFromWindow()
    }

    companion object {
        private const val ORBIT_DURATION_MS = 12_000L

        /** Where the moon starts (and stays, if animations are disabled): in front of the earth. */
        private const val START_PROGRESS = 0.125f

        /** Radius of the earth, relative to half of the globe image's size. */
        private const val EARTH_SIZE = 0.915f

        // Relative to the earth's radius. The orbit passes below the tablet icon on the globe.
        private const val MOON_SIZE = 0.13f
        private const val ORBIT_WIDTH = 1.12f
        private const val ORBIT_HEIGHT = 0.7f

        private const val ORBIT_TILT_DEGREES = -18f
        private const val DEPTH_SCALE = 0.1f
    }
}
