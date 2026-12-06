package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.domain.ChestRevealResult
import com.example.domain.GamificationEngine
import com.example.ui.state.ActiveStopwatchInfo
import com.example.ui.theme.LocalStudyPalette
import kotlinx.coroutines.delay

@Composable
fun ChestRevealDialog(
    result: ChestRevealResult,
    onDismiss: () -> Unit
) {
    var revealed by remember(result) { mutableStateOf(false) }

    LaunchedEffect(result) {
        revealed = false
        delay(800L)
        revealed = true
    }

    val infiniteTransition = rememberInfiniteTransition(label = "chest_shake")
    val shakeRotation by infiniteTransition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(180),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shake_angle"
    )

    Dialog(onDismissRequest = { if (revealed) onDismiss() }) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!revealed) {
                    Text(
                        text = "🎁",
                        fontSize = 68.sp,
                        modifier = Modifier.graphicsLayer { rotationZ = shakeRotation }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "খুলছে…",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = result.emoji,
                        fontSize = 68.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = result.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = result.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("chest_confirm_button")
                    ) {
                        Text(
                            text = "দারুণ! 🎉",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CelebrationToastPill(
    message: String?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = message != null,
        enter = slideInVertically(
            animationSpec = spring(dampingRatio = 0.7f),
            initialOffsetY = { -it }
        ) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        if (message != null) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = LocalStudyPalette.current.stopwatchBg,
                contentColor = LocalStudyPalette.current.stopwatchContent,
                shadowElevation = 8.dp
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
fun ActiveStopwatchBar(
    active: ActiveStopwatchInfo?,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val studyPalette = LocalStudyPalette.current
    AnimatedVisibility(
        visible = active != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        if (active != null) {
            val accent = studyPalette.subjectColor(active.subject.colorIndex)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = studyPalette.stopwatchBg,
                contentColor = studyPalette.stopwatchContent,
                shadowElevation = 10.dp,
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(accent, RoundedCornerShape(5.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "⏱ ${active.subject.name}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "সপ্তাহ ${GamificationEngine.toBengaliDigits(active.weekIndex + 1)} · প্রতি ১০ মিনিটে +৫ ⭐",
                            style = MaterialTheme.typography.labelSmall,
                            color = studyPalette.stopwatchContent.copy(alpha = 0.72f)
                        )
                    }
                    Text(
                        text = GamificationEngine.formatDuration(active.elapsedSeconds),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Button(
                        onClick = onPauseClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = studyPalette.stopwatchContent,
                            contentColor = studyPalette.stopwatchBg
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("floating_pause_stopwatch_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Pause,
                            contentDescription = "থামাও",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("থামাও", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
