package com.nexauren.musicplayer2

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.consume
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private enum class PulseEffect(val title: String) {
    BUBBLES("Bubbles"),
    FLAME("Flame"),
    ENERGY("Energy"),
    STARS("Stars")
}

@Composable
fun PulseScreen(
    modifier: Modifier,
    vm: PlayerViewModel,
    currentSong: Song?,
    playing: Boolean
) {
    var selectedName by rememberSaveable { mutableStateOf(PulseEffect.BUBBLES.name) }
    var effectsEnabled by rememberSaveable { mutableStateOf(true) }
    var intensity by rememberSaveable { mutableFloatStateOf(0.65f) }
    val selected = remember(selectedName) {
        PulseEffect.values().firstOrNull { it.name == selectedName } ?: PulseEffect.BUBBLES
    }

    androidx.compose.foundation.lazy.LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 150.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    I18n.t("Pulse Studio"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Black
                )
                Text(
                    I18n.t("A visual companion for your music."),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        item {
            PulseVisualizer(
                effect = selected,
                intensity = intensity,
                enabled = effectsEnabled,
                currentSong = currentSong,
                playing = playing,
                onTogglePlayback = vm::togglePlayPause,
                onNext = vm::next,
                onPrevious = vm::previous
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        I18n.t("Pulse effects"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PulseEffect.values().forEach { effect ->
                            FilterChip(
                                selected = selected == effect,
                                onClick = { selectedName = effect.name },
                                label = { Text(I18n.t(effect.title)) }
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                I18n.t("Visual effects"),
                                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                            )
                            Text(
                                I18n.t("Visual effects pause when you leave this screen."),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Switch(checked = effectsEnabled, onCheckedChange = { effectsEnabled = it })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(I18n.t("Intensity"), fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                        Spacer(Modifier.weight(1f))
                        Text("${(intensity * 100).toInt()}%", color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(value = intensity, onValueChange = { intensity = it }, valueRange = 0.15f..1f)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(
                            Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.padding(10.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(I18n.t("Lock-screen playback"), fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                        Text(
                            if (playing) I18n.t("Music keeps playing after the screen locks.")
                            else I18n.t("Start a track to activate lock-screen controls."),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            I18n.t("When music is playing, Android provides media controls on the lock screen and in notifications."),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PulseVisualizer(
    effect: PulseEffect,
    intensity: Float,
    enabled: Boolean,
    currentSong: Song?,
    playing: Boolean,
    onTogglePlayback: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "pulse-animation")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse-phase"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(310.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF10142D), Color(0xFF241B49), Color(0xFF101C36))
                )
            )
            .pointerInput(onNext, onPrevious) {
                var dragDistance = 0f
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, amount ->
                        dragDistance += amount
                        change.consume()
                    },
                    onDragEnd = {
                        val threshold = 52.dp.toPx()
                        when {
                            dragDistance < -threshold -> onNext()
                            dragDistance > threshold -> onPrevious()
                        }
                        dragDistance = 0f
                    },
                    onDragCancel = { dragDistance = 0f }
                )
            }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val centerX = size.width / 2f
            val centerY = size.height / 2f
            val center = androidx.compose.ui.geometry.Offset(centerX, centerY)
            val unit = minOf(size.width, size.height)
            val motion = if (enabled && playing) phase else 0.25f
            val strength = if (enabled) intensity else 0.22f

            when (effect) {
                PulseEffect.BUBBLES -> {
                    repeat(14) { index ->
                        val angle = index / 14f * 2f * PI.toFloat()
                        val progress = (motion + index * 0.071f) % 1f
                        val distance = unit * (0.10f + progress * 0.30f)
                        val point = androidx.compose.ui.geometry.Offset(
                            centerX + cos(angle + motion * 1.5f) * distance,
                            centerY + sin(angle + motion * 1.5f) * distance
                        )
                        drawCircle(
                            color = Color(0xFF7BE8FF).copy(alpha = (1f - progress) * 0.82f * strength + 0.08f),
                            radius = unit * (0.018f + strength * 0.018f),
                            center = point,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }
                PulseEffect.FLAME -> {
                    repeat(18) { index ->
                        val lane = (index % 9) / 9f
                        val rise = (motion + index * 0.053f) % 1f
                        val x = size.width * (0.08f + lane * 0.84f)
                        val y = size.height * (0.84f - rise * 0.64f)
                        val radius = unit * (0.012f + (1f - rise) * 0.028f * strength)
                        val tint = if (index % 2 == 0) Color(0xFFFFB04A) else Color(0xFFFF5D55)
                        drawCircle(
                            color = tint.copy(alpha = (1f - rise) * 0.76f * strength + 0.06f),
                            radius = radius,
                            center = androidx.compose.ui.geometry.Offset(x, y)
                        )
                    }
                }
                PulseEffect.ENERGY -> {
                    repeat(7) { index ->
                        val wave = 0.82f + 0.18f * sin((motion * 2f * PI.toFloat()) + index)
                        drawCircle(
                            color = Color(0xFFB99BFF).copy(alpha = 0.75f * strength + 0.08f),
                            radius = unit * (0.09f + index * 0.065f) * wave,
                            center = center,
                            style = Stroke(width = (1.5f + strength * 2f).dp.toPx())
                        )
                    }
                }
                PulseEffect.STARS -> {
                    repeat(42) { index ->
                        val x = size.width * ((index * 37 % 97) / 97f)
                        val y = size.height * ((index * 53 % 89) / 89f)
                        val twinkle = 0.35f + 0.65f * abs(sin(motion * 2f * PI.toFloat() + index))
                        drawCircle(
                            color = Color(0xFFFFE5A6).copy(alpha = twinkle * strength),
                            radius = (1.3f + (index % 3) * 0.7f).dp.toPx(),
                            center = androidx.compose.ui.geometry.Offset(x, y)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                "NEXAUREN PULSE",
                color = Color(0xFFB9C7FF),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Black
            )
            Text(
                currentSong?.title ?: I18n.t("No track selected"),
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                maxLines = 1
            )
            Text(
                currentSong?.artist.orEmpty(),
                color = Color.White.copy(alpha = 0.72f),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1
            )
        }

        Surface(
            modifier = Modifier.align(Alignment.Center).size(62.dp),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.14f),
            contentColor = Color.White
        ) {
            IconButton(onClick = onTogglePlayback) {
                Icon(
                    if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = I18n.t("Play or pause"),
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Row(
            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(onClick = onPrevious) {
                Icon(Icons.Filled.SkipPrevious, contentDescription = I18n.t("Previous track"), tint = Color.White)
            }
            IconButton(onClick = onNext) {
                Icon(Icons.Filled.SkipNext, contentDescription = I18n.t("Next track"), tint = Color.White)
            }
        }

        Text(
            I18n.t("Swipe left or right to change track."),
            modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp),
            color = Color.White.copy(alpha = 0.58f),
            style = MaterialTheme.typography.labelSmall
        )
    }
}
