package com.bit.bithub.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bit.bithub.R
import com.bit.bithub.ui.theme.Motion
import kotlinx.coroutines.delay

/** Что сейчас показывает кнопка. */
private enum class ButtonState { Idle, Downloading, Done }

/** Сколько держится «Установлено ✓», прежде чем кнопка вернётся к обычному виду. */
private const val DONE_HOLD_MS = 1500L

/**
 * Кнопка установки: плавно переходит между «Скачать / Установить / Обновить», прогрессом загрузки
 * и коротким «Установлено ✓», когда приложение только что встало.
 *
 * Состояния «идёт установка» здесь нет: установку ведёт системный установщик, и приложение
 * не видит её хода, поэтому такое состояние было бы выдумкой.
 *
 * @param installed установлено ли приложение сейчас; переход false → true даёт «Установлено ✓».
 */
@Composable
fun DownloadButton(
    text: String,
    progress: Float?, // 0.0 to 1.0, null if not downloading
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    installed: Boolean = false,
) {
    var showDone by remember { mutableStateOf(false) }
    var wasInstalled by remember { mutableStateOf(installed) }
    LaunchedEffect(installed) {
        if (installed && !wasInstalled) {
            showDone = true
            delay(DONE_HOLD_MS)
            showDone = false
        }
        wasInstalled = installed
    }

    val state = when {
        progress != null -> ButtonState.Downloading
        showDone -> ButtonState.Done
        else -> ButtonState.Idle
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress ?: 0f,
        animationSpec = tween(Motion.Medium, easing = Motion.Standard),
        label = "DownloadProgress",
    )
    val containerColor by animateColorAsState(
        targetValue = if (state == ButtonState.Downloading) {
            MaterialTheme.colorScheme.surfaceVariant
        } else {
            MaterialTheme.colorScheme.primary
        },
        animationSpec = tween(Motion.Medium, easing = Motion.Standard),
        label = "ButtonContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = if (state == ButtonState.Downloading) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.onPrimary
        },
        animationSpec = tween(Motion.Medium, easing = Motion.Standard),
        label = "ButtonContent",
    )

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier
            .height(36.dp)
            .widthIn(min = 88.dp)
            .animateContentSize(tween(Motion.Medium, easing = Motion.Standard)),
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (state == ButtonState.Downloading) {
                // Заливка прогресса
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .align(Alignment.CenterStart)
                        .fillMaxWidth(animatedProgress)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                )
            }
            AnimatedContent(
                targetState = state,
                transitionSpec = {
                    fadeIn(tween(Motion.Medium, delayMillis = Motion.Short / 2, easing = Motion.Standard)) togetherWith
                        fadeOut(tween(Motion.Short))
                },
                label = "ButtonContentSwitch",
            ) { target ->
                when (target) {
                    ButtonState.Downloading -> Text(
                        text = "${(animatedProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                    ButtonState.Done -> Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_installed),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                    ButtonState.Idle -> Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
