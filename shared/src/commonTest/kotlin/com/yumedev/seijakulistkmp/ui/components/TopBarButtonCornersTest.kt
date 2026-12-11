package com.yumedev.seijakulistkmp.ui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class TopBarButtonCornersTest {

    private val outer = TopBarButtonDefaults.OuterRadius
    private val inner = TopBarButtonDefaults.InnerRadius

    @Test
    fun singleButtonIsCircular() {
        assertEquals(TopBarButtonCorners(outer, outer), topBarButtonCorners(TopBarButtonPosition.Single, pressed = false))
    }

    @Test
    fun pressedSingleButtonSquaresOff() {
        val radius = TopBarButtonDefaults.PressedSingleRadius
        assertEquals(TopBarButtonCorners(radius, radius), topBarButtonCorners(TopBarButtonPosition.Single, pressed = true))
    }

    @Test
    fun leadingButtonRoundsOnlyTheOuterSide() {
        assertEquals(TopBarButtonCorners(outer, inner), topBarButtonCorners(TopBarButtonPosition.Leading, pressed = false))
    }

    @Test
    fun middleButtonHasInnerCornersOnBothSides() {
        assertEquals(TopBarButtonCorners(inner, inner), topBarButtonCorners(TopBarButtonPosition.Middle, pressed = false))
    }

    @Test
    fun trailingButtonRoundsOnlyTheOuterSide() {
        assertEquals(TopBarButtonCorners(inner, outer), topBarButtonCorners(TopBarButtonPosition.Trailing, pressed = false))
    }

    @Test
    fun pressedGroupButtonsRoundTheirInnerCorners() {
        assertEquals(TopBarButtonCorners(outer, outer), topBarButtonCorners(TopBarButtonPosition.Leading, pressed = true))
        assertEquals(TopBarButtonCorners(outer, outer), topBarButtonCorners(TopBarButtonPosition.Middle, pressed = true))
        assertEquals(TopBarButtonCorners(outer, outer), topBarButtonCorners(TopBarButtonPosition.Trailing, pressed = true))
    }
}
