package com.yumedev.seijakulistkmp.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SmoothCornerShapeTest {

    private val size = Size(100f, 60f)
    private val density = Density(1f)

    private fun Shape.outline(direction: LayoutDirection = LayoutDirection.Ltr): Outline =
        createOutline(size, direction, density)

    private fun assertClose(expected: Float, actual: Float, message: String = "") {
        assertTrue(abs(expected - actual) < 0.001f, "$message expected $expected but was $actual")
    }

    private fun distance(a: Offset, b: Offset): Float = (a - b).getDistance()

    @Test
    fun withoutSmoothingMatchesRoundedCornerShape() {
        val smooth = SmoothCornerShape(16.dp, smoothing = 0f).outline()
        val rounded = RoundedCornerShape(16.dp).outline()

        assertEquals(
            assertIs<Outline.Rounded>(rounded).roundRect,
            assertIs<Outline.Rounded>(smooth).roundRect
        )
    }

    @Test
    fun zeroCornersProduceARectangle() {
        val outline = SmoothCornerShape(0.dp).outline()

        assertEquals(Rect(0f, 0f, size.width, size.height), assertIs<Outline.Rectangle>(outline).rect)
    }

    @Test
    fun cornerSegmentsAddUpToTheSmoothedLength() {
        val corner = smoothCorner(requestedRadius = 16f, requestedSmoothing = 0.6f, budget = 50f)

        assertClose(25.6f, corner.p, "p")
        assertClose(corner.p, corner.a + corner.b + corner.c + corner.d + corner.arcLength, "segments")
    }

    @Test
    fun arcEndpointsLieOnTheCornerCircle() {
        val corner = smoothCorner(requestedRadius = 16f, requestedSmoothing = 0.6f, budget = 50f)

        assertClose(16f, distance(corner.arcStart, corner.center), "arc start")
        assertClose(16f, distance(corner.arcEnd, corner.center), "arc end")
    }

    @Test
    fun withoutSmoothingTheCornerIsAQuarterCircle() {
        val corner = smoothCorner(requestedRadius = 16f, requestedSmoothing = 0f, budget = 50f)

        assertClose(16f, corner.p)
        assertClose(90f, corner.arcDegrees)
        assertClose(0f, corner.a + corner.b + corner.c + corner.d)
    }

    @Test
    fun oversizedRadiusIsClampedAndLosesSmoothing() {
        val corner = smoothCorner(requestedRadius = 200f, requestedSmoothing = 0.6f, budget = 30f)

        assertClose(30f, corner.radius, "radius")
        assertClose(30f, corner.p, "p")
        assertClose(90f, corner.arcDegrees, "arc")
    }

    @Test
    fun smoothingIsReducedToFitTheBudget() {
        val corner = smoothCorner(requestedRadius = 25f, requestedSmoothing = 0.6f, budget = 30f)

        assertTrue(corner.p <= 30f + 0.001f)
        assertClose(corner.p, corner.a + corner.b + corner.c + corner.d + corner.arcLength)
    }

    @Test
    fun zeroRadiusProducesAnEmptyCorner() {
        val corner = smoothCorner(requestedRadius = 0f, requestedSmoothing = 0.6f, budget = 30f)

        assertClose(0f, corner.p)
        assertClose(0f, corner.radius)
    }

    @Test
    fun lerpMovesCornerSizeTowardsTheTarget() {
        val from = SmoothCornerShape(8.dp, smoothing = 0f)
        val to = SmoothCornerShape(24.dp, smoothing = 0f)

        val half = assertIs<SmoothCornerShape>(assertNotNull(from.lerp(to, 0.5f)))
        val roundRect = assertIs<Outline.Rounded>(half.outline()).roundRect

        assertEquals(CornerRadius(16f), roundRect.topLeftCornerRadius)
    }

    @Test
    fun equalShapesAreEqual() {
        assertEquals(SmoothCornerShape(12.dp), SmoothCornerShape(12.dp))
        assertEquals(SmoothCornerShape(12.dp).hashCode(), SmoothCornerShape(12.dp).hashCode())
    }
}
