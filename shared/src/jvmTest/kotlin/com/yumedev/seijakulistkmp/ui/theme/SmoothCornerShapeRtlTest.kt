package com.yumedev.seijakulistkmp.ui.theme

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class SmoothCornerShapeRtlTest {

    private val size = Size(100f, 60f)
    private val density = Density(1f)

    @Test
    fun startCornersAreMirroredInRtl() {
        val shape = SmoothCornerShape(topStart = 20.dp, smoothing = 0f)

        val ltr = assertIs<Outline.Rounded>(shape.createOutline(size, LayoutDirection.Ltr, density)).roundRect
        val rtl = assertIs<Outline.Rounded>(shape.createOutline(size, LayoutDirection.Rtl, density)).roundRect

        assertEquals(CornerRadius(20f), ltr.topLeftCornerRadius)
        assertEquals(CornerRadius.Zero, ltr.topRightCornerRadius)
        assertEquals(CornerRadius(20f), rtl.topRightCornerRadius)
        assertEquals(CornerRadius.Zero, rtl.topLeftCornerRadius)
    }
}
