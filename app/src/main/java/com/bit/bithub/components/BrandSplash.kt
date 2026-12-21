package com.bit.bithub.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bit.bithub.ui.theme.Motion
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val BrandBlue = Color(0xFF2C6CFF)

// Знак «bit.» из логотипа: четыре отдельных контура в системе координат viewBox 12 14 162 80.
private const val MARK_LEFT = 12f
private const val MARK_TOP = 14f
private const val MARK_WIDTH = 162f
private const val MARK_HEIGHT = 80f

private val MARK_PATHS = listOf(
    // b
    "M44.09 44.7C38.19 44.7 34.32 46.91 33.16 48.45V15H13V66.15C13 81 23.62 92.31 41.29 92.31C59.81 92.31 70.53 81.69 70.53 67.91C70.53 54.9 61.41 44.7 44.09 44.7ZM41.74 79.1C35.22 79.1 33.06 73.73 33.06 70.22C33.06 65.37 36.41 60.81 41.74 60.81C48.13 60.81 49.99 66.47 49.99 69.91C49.99 74.34 46.81 79.1 41.74 79.1Z",
    // i
    "M90.39 44.25C98.37 44.25 101.17 38.05 101.17 33.62C101.17 27.7 96.92 22.95 90.71 22.95C83.77 22.95 80.52 28.31 80.52 33.17C80.52 38.83 84.77 44.25 90.39 44.25ZM80.9 48.91V92.31H100.46V48.91H80.9Z",
    // t
    "M144.39 58.63V43.77H132.03V32.05H112.04V72.15C112.04 84.21 117.89 92.3101 128.71 92.3101H145.09V75.2501H135.09C131.98 75.2501 131.69 72.9701 131.69 70.1701V61.97H144.39V58.63Z",
    // точка
    "M162.09 91.92C169.78 91.92 172.71 86.3 172.71 82.34C172.71 76.14 168.75 71.71 162.44 71.71C155.34 71.71 151.96 76.73 151.96 81.82C151.96 87.57 155.76 91.92 162.09 91.92Z",
)

private const val LETTER_MS = 320
private const val STAGGER_MS = 90L
private const val HOLD_MS = 150L
private const val FADE_MS = Motion.Medium

// Название продукта проявляется, пока собирается знак, и успевает к паузе перед растворением.
private const val NAME_DELAY_MS = 330L
private const val NAME_MS = 300
private const val PRODUCT_NAME = "Hub"

/**
 * Заставка на запуске: белый знак «bit.» собирается по буквам на синем фоне, под ним проявляется
 * название продукта «Hub», затем всё растворяется.
 * Показывается один раз за запуск процесса; когда закончилась, вызывает [onFinished].
 */
@Composable
fun BrandSplash(onFinished: () -> Unit, modifier: Modifier = Modifier) {
    val paths = remember { MARK_PATHS.map { PathParser().parsePathString(it).toPath() } }
    val letters = remember { paths.map { Animatable(0f) } }
    val overlay = remember { Animatable(1f) }
    val nameAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        coroutineScope {
            launch {
                delay(NAME_DELAY_MS)
                nameAlpha.animateTo(1f, androidx.compose.animation.core.tween(NAME_MS, easing = Motion.Standard))
            }
            letters.mapIndexed { index, anim ->
                async {
                    delay(index * STAGGER_MS)
                    anim.animateTo(1f, androidx.compose.animation.core.tween(LETTER_MS, easing = Motion.Standard))
                }
            }.forEach { it.await() }
        }
        delay(HOLD_MS)
        overlay.animateTo(0f, androidx.compose.animation.core.tween(FADE_MS, easing = Motion.Standard))
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(overlay.value)
            .background(BrandBlue),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .aspectRatio(MARK_WIDTH / MARK_HEIGHT),
            ) {
                val scale = size.width / MARK_WIDTH
                paths.forEachIndexed { index, path ->
                    val progress = letters[index].value
                    if (progress <= 0f) return@forEachIndexed
                    val bounds = path.getBounds()
                    val cx = (bounds.center.x - MARK_LEFT) * scale
                    val cy = (bounds.center.y - MARK_TOP) * scale
                    val lift = (1f - progress) * 10f * scale
                    val s = 0.85f + 0.15f * progress
                    withTransform({
                        translate(left = 0f, top = lift)
                        scale(s, s, pivot = Offset(cx, cy))
                        scale(scale, scale, pivot = Offset.Zero)
                        translate(left = -MARK_LEFT, top = -MARK_TOP)
                    }) {
                        drawPath(path, Color.White.copy(alpha = progress))
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = PRODUCT_NAME,
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 6.sp,
                modifier = Modifier.alpha(nameAlpha.value),
            )
        }
    }
}
