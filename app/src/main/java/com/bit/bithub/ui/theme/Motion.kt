package com.bit.bithub.ui.theme

import androidx.compose.animation.core.CubicBezierEasing

/**
 * Общие параметры движения bit Hub: одна кривая и три длительности на всё приложение.
 * Новые анимации берут значения отсюда, а не подбирают свои.
 */
object Motion {
    /** Быстро разгоняется и мягко останавливается. */
    val Standard = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    const val Short = 150
    const val Medium = 250
    const val Long = 400
}
