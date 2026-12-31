package ai.elimu.launcher.ui

import ai.elimu.launcher.R
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.Rect
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.LinearLayout
import android.widget.Space
import androidx.core.content.ContextCompat
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * The root of a home screen page. Behind its spaceships it draws dotted trails leading from one
 * skill category to the next, with shooting stars showing the direction to follow.
 *
 * The literacy and numeracy skills each form a path, which continues onto the previous/next page.
 * The paths run downwards in portrait mode, and sideways in landscape mode.
 */
class SkillTrailsLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : LinearLayout(context, attrs) {

    /** Whether the paths continue from a previous page. */
    var hasPreviousPage = false

    /** Whether the paths continue onto a next page. */
    var hasNextPage = false

    private class Trail(
        val path: Path,
        /** Position of the trail along its path, starting at 0. */
        val step: Int,
    ) {
        val measure = PathMeasure(path, false)
    }

    /** The visible circle around a spaceship (or the globe). */
    private class Node(val x: Float, val y: Float, val radius: Float)

    private val trails = mutableListOf<Trail>()
    private val density = resources.displayMetrics.density

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = 4 * density
        color = ContextCompat.getColor(context, R.color.star_yellow)
        alpha = 130
        // Zero-length dashes with round caps are drawn as dots
        pathEffect = DashPathEffect(floatArrayOf(0f, 10 * density), 0f)
    }

    private val tailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = ContextCompat.getColor(context, R.color.star_yellow)
    }

    private val star = ContextCompat.getDrawable(context, R.drawable.ic_star)!!.mutate().apply {
        setTint(ContextCompat.getColor(context, R.color.star_white))
    }

    private val segment = Path()
    private val position = FloatArray(2)

    /** Progress (0..1) of the current animation cycle. */
    private var progress = 0f

    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = STEP_DURATION_MS * STEP_COUNT
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            progress = it.animatedValue as Float
            invalidate()
        }
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        super.onLayout(changed, l, t, r, b)
        updateTrails()
    }

    private fun updateTrails() {
        trails.clear()

        // A null node is an empty slot, which keeps the other spaceships in their rows/columns
        val nodes = mutableListOf<Node?>()
        collectNodes(this, nodes)
        // The first page also has the Tablet Navigation globe, followed by 3 + 3 spaceships
        val globe = if (nodes.size % 2 == 1) nodes.removeAt(0) else null
        if (nodes.isEmpty()) return

        val isPortrait = resources.displayMetrics.run { heightPixels > widthPixels }
        // Portrait layouts list the spaceships row by row (literacy, numeracy, literacy, ...),
        // while landscape layouts list all literacy spaceships before the numeracy ones
        val literacy: List<Node?>
        val numeracy: List<Node?>
        if (isPortrait) {
            literacy = nodes.filterIndexed { index, _ -> index % 2 == 0 }
            numeracy = nodes.filterIndexed { index, _ -> index % 2 == 1 }
        } else {
            literacy = nodes.take(nodes.size / 2)
            numeracy = nodes.drop(nodes.size / 2)
        }

        // The globe leads to the first numeracy skill
        globe?.let { addCurveFromGlobe(it, numeracy.first()!!, isPortrait) }

        for (chain in listOf(literacy.filterNotNull(), numeracy.filterNotNull())) {
            val first = chain.first()
            val last = chain.last()
            val isRtl = layoutDirection == View.LAYOUT_DIRECTION_RTL
            val forward = if (isRtl) -1 else 1

            if (hasPreviousPage) {
                if (isPortrait) {
                    addTrail(first.x, 0f, first.x, first.y - first.radius, 0)
                } else {
                    val edge = if (isRtl) width.toFloat() else 0f
                    addTrail(edge, first.y, first.x - forward * first.radius, first.y, 0)
                }
            }
            chain.zipWithNext().forEachIndexed { index, (from, to) ->
                if (isPortrait) {
                    addTrail(from.x, from.y + from.radius, to.x, to.y - to.radius, index + 1)
                } else {
                    addTrail(from.x + forward * from.radius, from.y, to.x - forward * to.radius, to.y, index + 1)
                }
            }
            if (hasNextPage) {
                if (isPortrait) {
                    addTrail(last.x, last.y + last.radius, last.x, height.toFloat(), chain.size)
                } else {
                    val edge = if (isRtl) 0f else width.toFloat()
                    addTrail(last.x + forward * last.radius, last.y, edge, last.y, chain.size)
                }
            }
        }
    }

    /** The spaceships are the children of the innermost rows/columns. */
    private fun collectNodes(parent: ViewGroup, nodes: MutableList<Node?>) {
        for (i in 0 until parent.childCount) {
            val child = parent.getChildAt(i)
            if (child is LinearLayout) {
                collectNodes(child, nodes)
            } else if (child is Space) {
                nodes.add(null)
            } else {
                // Unlike the view's position on screen, this is not affected by its rotation animation
                val bounds = Rect(0, 0, child.width, child.height)
                offsetDescendantRectToMyCoords(child, bounds)
                val radius = min(child.width, child.height) / 2f - child.paddingTop + 4 * density
                nodes.add(Node(bounds.exactCenterX(), bounds.exactCenterY(), radius))
            }
        }
    }

    private fun addCurveFromGlobe(globe: Node, to: Node, isPortrait: Boolean) {
        val path = Path()
        if (isPortrait) {
            val endY = to.y - to.radius
            val side = if (to.x > globe.x) 1 else -1
            val startX = globe.x + side * globe.radius * DIAGONAL
            val startY = globe.y + globe.radius * DIAGONAL
            path.moveTo(startX, startY)
            path.quadTo(to.x, (startY + endY) / 2, to.x, endY)
        } else {
            // Leave the globe's lower side, and arrive sideways like the other landscape trails
            val side = if (to.x > globe.x) 1 else -1
            val startX = globe.x + side * globe.radius * DIAGONAL
            val startY = globe.y + globe.radius * DIAGONAL
            val endX = to.x - side * to.radius
            path.moveTo(startX, startY)
            path.quadTo((startX + endX) / 2, to.y, endX, to.y)
        }
        trails.add(Trail(path, 0))
    }

    /** Adds a gently curved trail, unless there is too little space for it. */
    private fun addTrail(startX: Float, startY: Float, endX: Float, endY: Float, step: Int) {
        val length = hypot(endX - startX, endY - startY)
        if (length < MIN_LENGTH_DP * density) return

        // Bend the trail sideways, alternating between the two directions
        val bend = (if (step % 2 == 0) 1 else -1) * BEND_DP * density
        val controlX = (startX + endX) / 2 - (endY - startY) / length * bend
        val controlY = (startY + endY) / 2 + (endX - startX) / length * bend
        val path = Path().apply {
            moveTo(startX, startY)
            quadTo(controlX, controlY, endX, endY)
        }
        trails.add(Trail(path, step))
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        // Respect the user's "Remove animations" setting: only show the dotted trails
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

    override fun dispatchDraw(canvas: Canvas) {
        for (trail in trails) {
            canvas.drawPath(trail.path, dotPaint)
            if (animator.isStarted) {
                drawShootingStar(canvas, trail)
            }
        }
        // Draw the spaceships on top of the trails
        super.dispatchDraw(canvas)
    }

    /** The shooting stars take turns, so that the eye is led along the path one step at a time. */
    private fun drawShootingStar(canvas: Canvas, trail: Trail) {
        val time = progress * STEP_COUNT - trail.step
        if (time < 0 || time >= 1) return

        val length = trail.measure.length
        val tailLength = min(length * 0.7f, MAX_TAIL_DP * density)
        // The head travels past the end of the trail, until the whole tail has arrived
        val head = time * (length + tailLength)

        // The tail gets thinner and more transparent towards its end
        for (i in 0 until TAIL_SEGMENTS) {
            val strength = (i + 1f) / TAIL_SEGMENTS
            val start = max(0f, head - tailLength * (1 - i.toFloat() / TAIL_SEGMENTS))
            val end = min(length, head - tailLength * (1 - strength))
            if (end <= start) continue
            segment.rewind()
            trail.measure.getSegment(start, end, segment, true)
            tailPaint.strokeWidth = (1 + 5 * strength) * density
            tailPaint.alpha = (strength * strength * 255).toInt()
            canvas.drawPath(segment, tailPaint)
        }

        if (head <= length) {
            trail.measure.getPosTan(head, position, null)
            val halfSize = (STAR_SIZE_DP * density / 2).toInt()
            val x = position[0].toInt()
            val y = position[1].toInt()
            star.setBounds(x - halfSize, y - halfSize, x + halfSize, y + halfSize)
            star.draw(canvas)
        }
    }

    companion object {
        private const val STEP_DURATION_MS = 1_100L

        /** Up to 4 trails per path, followed by a short pause. */
        private const val STEP_COUNT = 5

        private const val TAIL_SEGMENTS = 12
        private const val MAX_TAIL_DP = 48
        private const val STAR_SIZE_DP = 16
        private const val MIN_LENGTH_DP = 12
        private const val BEND_DP = 6

        /** cos(45°), used for finding the point on the globe's lower edge. */
        private const val DIAGONAL = 0.707f
    }
}
