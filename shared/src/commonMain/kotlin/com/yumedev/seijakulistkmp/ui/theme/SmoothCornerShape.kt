package com.yumedev.seijakulistkmp.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

const val DefaultCornerSmoothing = 0.6f

class SmoothCornerShape(
    topStart: CornerSize,
    topEnd: CornerSize,
    bottomEnd: CornerSize,
    bottomStart: CornerSize,
    val smoothing: Float = DefaultCornerSmoothing,
) : CornerBasedShape(
    topStart = topStart,
    topEnd = topEnd,
    bottomEnd = bottomEnd,
    bottomStart = bottomStart,
) {

    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection,
    ): Outline {
        if (topStart + topEnd + bottomEnd + bottomStart == 0f) {
            return Outline.Rectangle(size.toRect())
        }
        val ltr = layoutDirection == LayoutDirection.Ltr
        val topLeft = if (ltr) topStart else topEnd
        val topRight = if (ltr) topEnd else topStart
        val bottomRight = if (ltr) bottomEnd else bottomStart
        val bottomLeft = if (ltr) bottomStart else bottomEnd

        if (smoothing <= 0f) {
            return Outline.Rounded(
                RoundRect(
                    rect = size.toRect(),
                    topLeft = CornerRadius(topLeft),
                    topRight = CornerRadius(topRight),
                    bottomRight = CornerRadius(bottomRight),
                    bottomLeft = CornerRadius(bottomLeft),
                )
            )
        }

        val budget = size.minDimension / 2f
        val w = size.width
        val h = size.height
        val path = Path()
        val topLeftCorner = smoothCorner(topLeft, smoothing, budget)
        val topRightCorner = smoothCorner(topRight, smoothing, budget)
        val bottomRightCorner = smoothCorner(bottomRight, smoothing, budget)
        val bottomLeftCorner = smoothCorner(bottomLeft, smoothing, budget)

        path.moveTo(topLeftCorner.p, 0f)
        path.lineTo(w - topRightCorner.p, 0f)
        path.drawCorner(topRightCorner, Offset(w, 0f), Offset(1f, 0f), Offset(0f, 1f))
        path.lineTo(w, h - bottomRightCorner.p)
        path.drawCorner(bottomRightCorner, Offset(w, h), Offset(0f, 1f), Offset(-1f, 0f))
        path.lineTo(bottomLeftCorner.p, h)
        path.drawCorner(bottomLeftCorner, Offset(0f, h), Offset(-1f, 0f), Offset(0f, -1f))
        path.lineTo(0f, topLeftCorner.p)
        path.drawCorner(topLeftCorner, Offset(0f, 0f), Offset(0f, -1f), Offset(1f, 0f))
        path.close()
        return Outline.Generic(path)
    }

    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize,
    ): SmoothCornerShape = SmoothCornerShape(
        topStart = topStart,
        topEnd = topEnd,
        bottomEnd = bottomEnd,
        bottomStart = bottomStart,
        smoothing = smoothing,
    )

    override fun lerp(other: Any?, t: Float): Any? {
        val target: SmoothCornerShape = when (other) {
            is SmoothCornerShape -> other
            is RoundedCornerShape -> SmoothCornerShape(
                topStart = other.topStart,
                topEnd = other.topEnd,
                bottomEnd = other.bottomEnd,
                bottomStart = other.bottomStart,
                smoothing = smoothing,
            )
            null, RectangleShape -> SmoothCornerShape(0.dp, smoothing)
            else -> return null
        }
        return SmoothCornerShape(
            topStart = lerpCorner(topStart, target.topStart, t),
            topEnd = lerpCorner(topEnd, target.topEnd, t),
            bottomEnd = lerpCorner(bottomEnd, target.bottomEnd, t),
            bottomStart = lerpCorner(bottomStart, target.bottomStart, t),
            smoothing = smoothing + (target.smoothing - smoothing) * t,
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SmoothCornerShape) return false
        return topStart == other.topStart &&
            topEnd == other.topEnd &&
            bottomEnd == other.bottomEnd &&
            bottomStart == other.bottomStart &&
            smoothing == other.smoothing
    }

    override fun hashCode(): Int {
        var result = topStart.hashCode()
        result = 31 * result + topEnd.hashCode()
        result = 31 * result + bottomEnd.hashCode()
        result = 31 * result + bottomStart.hashCode()
        result = 31 * result + smoothing.hashCode()
        return result
    }

    override fun toString(): String =
        "SmoothCornerShape(topStart = $topStart, topEnd = $topEnd, bottomEnd = $bottomEnd, " +
            "bottomStart = $bottomStart, smoothing = $smoothing)"
}

fun SmoothCornerShape(corner: CornerSize, smoothing: Float = DefaultCornerSmoothing) =
    SmoothCornerShape(corner, corner, corner, corner, smoothing)

fun SmoothCornerShape(size: Dp, smoothing: Float = DefaultCornerSmoothing) =
    SmoothCornerShape(CornerSize(size), smoothing)

fun SmoothCornerShape(percent: Int, smoothing: Float = DefaultCornerSmoothing) =
    SmoothCornerShape(CornerSize(percent), smoothing)

fun SmoothCornerShape(
    topStart: Dp = 0.dp,
    topEnd: Dp = 0.dp,
    bottomEnd: Dp = 0.dp,
    bottomStart: Dp = 0.dp,
    smoothing: Float = DefaultCornerSmoothing,
) = SmoothCornerShape(
    topStart = CornerSize(topStart),
    topEnd = CornerSize(topEnd),
    bottomEnd = CornerSize(bottomEnd),
    bottomStart = CornerSize(bottomStart),
    smoothing = smoothing,
)

private fun lerpCorner(start: CornerSize, stop: CornerSize, fraction: Float): CornerSize =
    object : CornerSize {
        override fun toPx(shapeSize: Size, density: Density): Float {
            val from = start.toPx(shapeSize, density)
            val to = stop.toPx(shapeSize, density)
            return from + (to - from) * fraction
        }
    }

internal class SmoothCorner(
    val radius: Float,
    val p: Float,
    val a: Float,
    val b: Float,
    val c: Float,
    val d: Float,
    val arcLength: Float,
    val arcDegrees: Float,
) {
    val arcStart: Offset get() = Offset(-p + a + b + c, d)
    val arcEnd: Offset get() = Offset(-d, p - a - b - c)
    val center: Offset get() = Offset(-radius, radius)
}

internal fun smoothCorner(requestedRadius: Float, requestedSmoothing: Float, budget: Float): SmoothCorner {
    val radius = min(requestedRadius, budget)
    if (radius <= 0f) {
        return SmoothCorner(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)
    }
    val smoothing = requestedSmoothing
        .coerceAtMost(budget / radius - 1f)
        .coerceIn(0f, 1f)
    val p = min((1f + smoothing) * radius, budget)
    val arcDegrees = 90f * (1f - smoothing)
    val arcLength = sin(toRadians(arcDegrees / 2f)) * radius * sqrt(2f)
    val alpha = (90f - arcDegrees) / 2f
    val p3ToP4 = radius * tan(toRadians(alpha / 2f))
    val beta = 45f * smoothing
    val c = p3ToP4 * cos(toRadians(beta))
    val d = c * tan(toRadians(beta))
    val b = ((p - arcLength - c - d) / 3f).coerceAtLeast(0f)
    val a = 2f * b
    return SmoothCorner(radius, p, a, b, c, d, arcLength, arcDegrees)
}

private fun Path.drawCorner(corner: SmoothCorner, vertex: Offset, incoming: Offset, outgoing: Offset) {
    fun point(u: Float, v: Float): Offset = vertex + incoming * u + outgoing * v

    if (corner.radius <= 0f) {
        lineTo(vertex.x, vertex.y)
        return
    }
    val p = corner.p
    val a = corner.a
    val b = corner.b
    val c = corner.c
    val d = corner.d
    val r = corner.radius

    val arcStart = corner.arcStart
    val arcEnd = corner.arcEnd
    val center = corner.center
    val handle = 4f / 3f * tan(toRadians(corner.arcDegrees / 4f)) * r
    val startRadius = arcStart - center
    val endRadius = arcEnd - center
    val startTangent = Offset(-startRadius.y, startRadius.x) / r
    val endTangent = Offset(-endRadius.y, endRadius.x) / r

    cubicTo(point(-p + a, 0f), point(-p + a + b, 0f), point(arcStart.x, arcStart.y))
    val control1 = arcStart + startTangent * handle
    val control2 = arcEnd - endTangent * handle
    cubicTo(point(control1.x, control1.y), point(control2.x, control2.y), point(arcEnd.x, arcEnd.y))
    cubicTo(point(0f, p - a - b), point(0f, p - a), point(0f, p))
}

private fun Path.cubicTo(control1: Offset, control2: Offset, end: Offset) =
    cubicTo(control1.x, control1.y, control2.x, control2.y, end.x, end.y)

private fun toRadians(degrees: Float): Float = (degrees * PI / 180.0).toFloat()

object SmoothShapes {
    val corner4 = SmoothCornerShape(4.dp)
    val corner8 = SmoothCornerShape(8.dp)
    val corner12 = SmoothCornerShape(12.dp)
    val corner16 = SmoothCornerShape(16.dp)
    val corner20 = SmoothCornerShape(20.dp)
    val corner24 = SmoothCornerShape(24.dp)
    val corner28 = SmoothCornerShape(28.dp)
    val corner32 = SmoothCornerShape(32.dp)
}
