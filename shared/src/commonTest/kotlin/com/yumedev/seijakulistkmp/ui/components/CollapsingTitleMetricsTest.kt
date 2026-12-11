package com.yumedev.seijakulistkmp.ui.components

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CollapsingTitleMetricsTest {

    private val expanded = TextStyle(fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold)
    private val collapsed = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold)

    private val fractions = (0..20).map { it / 20f }

    @Test
    fun expandedAndCollapsedEndsUseTheirStyles() {
        val start = CollapsingTitleMetrics.style(expanded, collapsed, 0f)
        val end = CollapsingTitleMetrics.style(expanded, collapsed, 1f)

        assertEquals(28.sp, start.fontSize)
        assertEquals(36.sp, start.lineHeight)
        assertEquals(FontWeight.Bold, start.fontWeight)
        assertEquals(22.sp, end.fontSize)
        assertEquals(28.sp, end.lineHeight)
        assertEquals(FontWeight.SemiBold, end.fontWeight)
    }

    @Test
    fun fontSizeShrinksContinuously() {
        val sizes = fractions.map { CollapsingTitleMetrics.fontSize(28.sp, 22.sp, it).value }

        sizes.zipWithNext().forEach { (previous, next) -> assertTrue(next <= previous) }
        assertTrue(sizes.distinct().size > 10)
    }

    @Test
    fun fontWeightDecreasesInStepsOfOneHundred() {
        val weights = fractions.map { CollapsingTitleMetrics.fontWeight(FontWeight.Bold, FontWeight.SemiBold, it).weight }

        weights.zipWithNext().forEach { (previous, next) -> assertTrue(next <= previous) }
        weights.forEach { assertEquals(0, it % 100) }
    }

    @Test
    fun fractionsOutsideTheRangeAreClamped() {
        assertEquals(28.sp, CollapsingTitleMetrics.fontSize(28.sp, 22.sp, -1f))
        assertEquals(22.sp, CollapsingTitleMetrics.fontSize(28.sp, 22.sp, 2f))
        assertEquals(0f, CollapsingTitleMetrics.containerAlpha(-1f))
        assertEquals(1f, CollapsingTitleMetrics.containerAlpha(2f))
    }

    @Test
    fun containerBecomesOpaqueHalfwayThroughTheCollapse() {
        assertEquals(0f, CollapsingTitleMetrics.containerAlpha(0f))
        assertEquals(0.5f, CollapsingTitleMetrics.containerAlpha(0.25f))
        assertEquals(1f, CollapsingTitleMetrics.containerAlpha(0.5f))
    }

    @Test
    fun titleAllowsTwoLinesOnlyWhileMostlyExpanded() {
        assertEquals(2, CollapsingTitleMetrics.maxLines(0f))
        assertEquals(2, CollapsingTitleMetrics.maxLines(0.49f))
        assertEquals(1, CollapsingTitleMetrics.maxLines(0.5f))
        assertEquals(1, CollapsingTitleMetrics.maxLines(1f))
    }

    @Test
    fun expandedLineCountIsConfigurable() {
        assertEquals(3, CollapsingTitleMetrics.maxLines(0f, expandedMaxLines = 3))
        assertEquals(1, CollapsingTitleMetrics.maxLines(0.8f, expandedMaxLines = 3))
        assertEquals(1, CollapsingTitleMetrics.maxLines(0f, expandedMaxLines = 0))
    }

    @Test
    fun unspecifiedSizesFallBackToTheCollapsedValue() {
        assertEquals(22.sp, CollapsingTitleMetrics.fontSize(TextUnit.Unspecified, 22.sp, 0f))
    }
}
