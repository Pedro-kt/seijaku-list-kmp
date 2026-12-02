package com.yumedev.seijakulistkmp.features.home.presentation.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveDefaults
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveValues
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MediaProgressCardWidthTest {

    private fun widthFor(viewportWidth: Dp, values: ResponsiveValues): Dp {
        return mediaProgressCardWidth(
            viewportWidth = viewportWidth,
            horizontalPadding = values.horizontalPadding,
            spacing = values.spacingBetweenCards
        )
    }

    private fun valuesFor(viewportWidth: Dp): ResponsiveValues {
        return when {
            viewportWidth < 600.dp -> ResponsiveDefaults.compact
            viewportWidth < 840.dp -> ResponsiveDefaults.medium
            else -> ResponsiveDefaults.expanded
        }
    }

    @Test
    fun `small phone shows one card and leaves room for the next one`() {
        val values = ResponsiveDefaults.compact
        val width = widthFor(320.dp, values)

        assertEquals(264.dp, width)
        assertTrue(values.horizontalPadding + width + values.spacingBetweenCards < 320.dp)
    }

    @Test
    fun `regular phone uses the available width`() {
        assertEquals(304.dp, widthFor(360.dp, ResponsiveDefaults.compact))
        assertEquals(356.dp, widthFor(412.dp, ResponsiveDefaults.compact))
    }

    @Test
    fun `large phone is capped at the maximum width`() {
        assertEquals(MediaProgressCardDefaults.MaxWidth, widthFor(480.dp, ResponsiveDefaults.compact))
    }

    @Test
    fun `tablet fits two cards and leaves room for the next one`() {
        val values = ResponsiveDefaults.medium
        val width = widthFor(700.dp, values)
        val twoCards = values.horizontalPadding + width * 2 + values.spacingBetweenCards * 2

        assertTrue(width >= 280.dp)
        assertTrue(twoCards < 700.dp)
    }

    @Test
    fun `desktop fits more cards as the window grows`() {
        val values = ResponsiveDefaults.expanded
        val threeCards = widthFor(1024.dp, values)
        val fourCards = widthFor(1280.dp, values)

        assertTrue(values.horizontalPadding + threeCards * 3 + values.spacingBetweenCards * 3 < 1024.dp)
        assertTrue(values.horizontalPadding + fourCards * 4 + values.spacingBetweenCards * 4 < 1280.dp)
    }

    @Test
    fun `tiny window never goes below the minimum width`() {
        assertEquals(MediaProgressCardDefaults.MinWidth, widthFor(200.dp, ResponsiveDefaults.compact))
        assertEquals(MediaProgressCardDefaults.MinWidth, widthFor(0.dp, ResponsiveDefaults.compact))
    }

    @Test
    fun `width stays inside the supported range for every window size`() {
        for (viewport in 0..2560 step 8) {
            val viewportWidth = viewport.dp
            val width = widthFor(viewportWidth, valuesFor(viewportWidth))

            assertTrue(width >= MediaProgressCardDefaults.MinWidth, "viewport=$viewport width=$width")
            assertTrue(width <= MediaProgressCardDefaults.MaxWidth, "viewport=$viewport width=$width")
        }
    }
}
