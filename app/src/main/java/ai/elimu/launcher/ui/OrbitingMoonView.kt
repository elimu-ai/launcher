package ai.elimu.launcher.ui

import android.animation.ValueAnimator
import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.Bundle
import android.os.Parcelable
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.animation.LinearInterpolator
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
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

    // The Activity is re-created when the theme changes
    private val isDarkTheme = resources.configuration.uiMode and
        Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

    // The moon's glow in the dark theme, also drawn with a radius of 1
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            0f, 0f, GLOW_SIZE,
            intArrayOf(Color.argb(220, 255, 250, 210), Color.argb(90, 255, 245, 180), Color.TRANSPARENT),
            floatArrayOf(1 / GLOW_SIZE, 0.6f, 1f),
            Shader.TileMode.CLAMP,
        )
    }

    /** Whether the current touch gesture started on the moon. */
    private var isPressingMoon = false
    private var pressX = 0f
    private var pressY = 0f
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop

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

    // A soft-edged shadow, also drawn with a radius of 1
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        val color = Color.argb(120, 0, 0, 30)
        shader = RadialGradient(
            0f, 0f, 1f,
            intArrayOf(color, color, Color.TRANSPARENT),
            floatArrayOf(0f, 0.6f, 1f),
            Shader.TileMode.CLAMP,
        )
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

        if (depth > 0) {
            drawShadow(canvas, angle, depth)
        }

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
        val moonRadius = earthRadius * MOON_SIZE
        canvas.scale(moonRadius, moonRadius)

        if (isDarkTheme) {
            canvas.drawCircle(0f, 0f, GLOW_SIZE, glowPaint)
        }
        canvas.drawCircle(0f, 0f, 1f, moonPaint)
        canvas.drawCircle(-0.35f, -0.2f, 0.22f, craterPaint)
        canvas.drawCircle(0.3f, 0.35f, 0.28f, craterPaint)
        canvas.drawCircle(0.35f, -0.45f, 0.14f, craterPaint)
        canvas.restore()
    }

    /** The moon's shadow on the earth, pulled towards the centre so that it stays on the globe. */
    private fun drawShadow(canvas: Canvas, angle: Float, depth: Float) {
        val earthRadius = earthRadius()

        canvas.save()
        canvas.clipPath(earthOutline)
        canvas.translate(width / 2f, height / 2f)
        canvas.rotate(ORBIT_TILT_DEGREES)
        canvas.translate(
            cos(angle) * earthRadius * ORBIT_WIDTH * SHADOW_DISTANCE,
            depth * earthRadius * ORBIT_HEIGHT * SHADOW_DISTANCE,
        )
        canvas.scale(earthRadius * MOON_SIZE, earthRadius * MOON_SIZE)
        // Fade in and out as the moon passes by
        shadowPaint.alpha = (255 * depth).toInt()
        canvas.drawCircle(0f, 0f, 1f, shadowPaint)
        canvas.restore()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            // Other touches are passed on to the globe below
            MotionEvent.ACTION_DOWN -> {
                isPressingMoon = isOnMoon(event.x, event.y)
                pressX = event.x
                pressY = event.y
                return isPressingMoon
            }
            // A finger which is dragged away is not a press
            MotionEvent.ACTION_MOVE ->
                if (hypot(event.x - pressX, event.y - pressY) > touchSlop) isPressingMoon = false
            MotionEvent.ACTION_UP -> if (isPressingMoon) performClick()
            MotionEvent.ACTION_CANCEL -> isPressingMoon = false
        }
        return true
    }

    private fun isOnMoon(x: Float, y: Float): Boolean {
        val angle = 2 * PI.toFloat() * progress
        val earthRadius = earthRadius()
        val isBehindEarth = sin(angle) < 0 && hypot(x - width / 2f, y - height / 2f) < earthRadius
        if (isBehindEarth) return false

        val moon = moonCentre(angle)
        // The moon is small and moving, so accept touches which are close to it
        val touchRadius = max(earthRadius * MOON_SIZE, MIN_TOUCH_RADIUS_DP * resources.displayMetrics.density)
        return hypot(x - moon.x, y - moon.y) <= touchRadius
    }

    /** The moon's position on the tilted orbit, in view coordinates. */
    private fun moonCentre(angle: Float): PointF {
        val earthRadius = earthRadius()
        val orbitX = cos(angle) * earthRadius * ORBIT_WIDTH
        val orbitY = sin(angle) * earthRadius * ORBIT_HEIGHT
        val tilt = ORBIT_TILT_DEGREES * PI.toFloat() / 180
        return PointF(
            width / 2f + orbitX * cos(tilt) - orbitY * sin(tilt),
            height / 2f + orbitX * sin(tilt) + orbitY * cos(tilt),
        )
    }

    // Keep the moon where it was when the theme is changed, which re-creates the Activity
    override fun onSaveInstanceState(): Parcelable = Bundle().apply {
        putParcelable(STATE_SUPER, super.onSaveInstanceState())
        putFloat(STATE_PROGRESS, progress)
    }

    @Suppress("DEPRECATION")
    override fun onRestoreInstanceState(state: Parcelable?) {
        val bundle = state as? Bundle ?: return super.onRestoreInstanceState(state)
        super.onRestoreInstanceState(bundle.getParcelable(STATE_SUPER))
        progress = bundle.getFloat(STATE_PROGRESS, START_PROGRESS)
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        // Respect the user's "Remove animations" setting: the moon then stays still
        if (visibility == VISIBLE && ValueAnimator.areAnimatorsEnabled()) {
            if (!animator.isStarted) {
                // Continue from the current position
                val resumeFrom = (progress - START_PROGRESS).mod(1f)
                animator.start()
                animator.currentPlayTime = (resumeFrom * ORBIT_DURATION_MS).toLong()
            }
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

        private const val MIN_TOUCH_RADIUS_DP = 24

        private const val STATE_SUPER = "super"
        private const val STATE_PROGRESS = "progress"

        /** Where the moon starts (and stays, if animations are disabled): in front of the earth. */
        private const val START_PROGRESS = 0.125f

        /** Radius of the earth, relative to half of the globe image's size. */
        private const val EARTH_SIZE = 0.915f

        // Relative to the earth's radius. The orbit passes below the tablet icon on the globe.
        private const val MOON_SIZE = 0.27f // The real moon/earth diameter ratio
        private const val ORBIT_WIDTH = 1.12f
        private const val GLOW_SIZE = 2.2f // Relative to the moon's radius
        private const val ORBIT_HEIGHT = 0.87f

        private const val ORBIT_TILT_DEGREES = -18f

        /** The shadow's distance from the earth's centre, relative to the moon's. */
        private const val SHADOW_DISTANCE = 0.65f
    }
}
