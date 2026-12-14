package com.yumedev.seijakulistkmp.ui.theme

object MotionTokens {
    const val DURATION_SHORT = 200
    const val DURATION_MEDIUM = 300
    const val DURATION_LONG = 400
    const val DURATION_EXTRA_LONG = 500

    const val STAGGER_DELAY_SHORT = 50L
    const val STAGGER_DELAY_MEDIUM = 75L
    const val STAGGER_DELAY_LONG = 100L
}

object InteractionAnimations {
    const val PRESS_DURATION = MotionTokens.DURATION_SHORT
    const val RIPPLE_DURATION = MotionTokens.DURATION_MEDIUM
    const val HOVER_DURATION = MotionTokens.DURATION_SHORT

    const val PRESS_SCALE = 0.95f
    const val PRESS_ELEVATION_DP = 8f
}
