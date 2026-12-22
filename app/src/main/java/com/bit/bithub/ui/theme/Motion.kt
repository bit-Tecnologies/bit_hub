package com.bit.bithub.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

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

/** Включены ли анимации в системе (настройка «Удалить анимации» ставит масштаб в 0). */
@Composable
fun animationsEnabled(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember(resolver) {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
}

private object Cascade {
    /** Каскад проигрывается один раз за запуск процесса: при возврате на экран строки уже на месте. */
    var played = false
    const val MAX_ITEMS = 8
    const val STEP_MS = 50L
}

/**
 * Строка списка плавно проявляется и поднимается снизу со сдвигом по номеру.
 * Только для первых нескольких строк и только при первом показе списка за запуск.
 */
@Composable
fun Modifier.cascadeIn(index: Int): Modifier {
    val animate = !Cascade.played && index < Cascade.MAX_ITEMS && animationsEnabled()
    val progress = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (animate) {
            delay(index * Cascade.STEP_MS)
            progress.animateTo(1f, tween(Motion.Long, easing = Motion.Standard))
            if (index == 0) Cascade.played = true
        }
    }
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 24.dp.toPx()
    }
}
