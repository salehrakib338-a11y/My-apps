package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.GamificationEngine
import com.example.ui.state.StudyUiState
import com.example.ui.theme.LocalStudyPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrayersAndStatsScreen(
    state: StudyUiState,
    onTogglePrayer: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val studyPalette = LocalStudyPalette.current
    val today = state.todayPrayer
    val prayerStates = listOf(today.fajr, today.dhuhr, today.asr, today.maghrib, today.isha)
    val prayersByDate = remember(state.prayers) { state.prayers.associateBy { it.dateKey } }

    // Group study time by subject name
    val subjectBreakdown = remember(state.weeks, state.nowMs) {
        val map = linkedMapOf<String, Pair<Int, Long>>()
        state.weeks.forEach { wws ->
            wws.subjects.forEach { swt ->
                val sec = GamificationEngine.elapsedSeconds(swt.subject, state.nowMs)
                val existing = map[swt.subject.name]
                map[swt.subject.name] = (existing?.first ?: swt.subject.colorIndex) to ((existing?.second ?: 0L) + sec)
            }
        }
        map.entries.map { Triple(it.key, it.value.first, it.value.second) }
    }

    val bottomClearance = if (state.activeStopwatch != null) 96.dp else 20.dp

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = bottomClearance),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Today's 5 Prayers Sanctuary
            item(key = "prayer_sanctuary") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "🕌 আজকের নামাজ",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = GamificationEngine.formatTodayBengaliDate(state.nowMs),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = studyPalette.gold.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "🔥 ${GamificationEngine.toBengaliDigits(state.stats.prayerStreak)} দিনের স্ট্রিক",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = studyPalette.gold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            GamificationEngine.prayerNames.forEachIndexed { index, name ->
                                val checked = prayerStates[index]
                                val bg by animateColorAsState(
                                    targetValue = if (checked) studyPalette.emerald else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    label = "sanctuary_prayer_$index"
                                )
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = bg,
                                    border = if (checked) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(84.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onTogglePrayer(index) }
                                        .testTag("prayer_tile_$index")
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(4.dp)
                                    ) {
                                        Text(GamificationEngine.prayerEmojis[index], fontSize = 22.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = name,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (checked) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (checked) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = "পড়া হয়েছে",
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "গত ৭ দিনের নামাজ",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            for (offset in -6..0) {
                                val key = GamificationEngine.dayOffsetIsoKey(offset, state.nowMs)
                                val day = prayersByDate[key]
                                val count = day?.completedCount ?: 0
                                val isFull = count == 5
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isFull -> studyPalette.emerald
                                                    count > 0 -> studyPalette.emerald.copy(alpha = 0.25f)
                                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                                }
                                            )
                                    ) {
                                        Text(
                                            text = GamificationEngine.toBengaliDigits(count),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isFull) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (offset == 0) "আজ" else GamificationEngine.formatShortBengaliDate(key).split(" ").firstOrNull().orEmpty(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Study Time & Summary Stats
            item(key = "study_stats") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "⏱️ পড়াশোনার হিসাব",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StatTile(
                                emoji = "⏱️",
                                value = GamificationEngine.formatDuration(state.stats.totalStudySeconds),
                                label = "মোট সময়",
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                emoji = "📘",
                                value = "${GamificationEngine.toBengaliDigits(state.stats.topicsDone)}/${GamificationEngine.toBengaliDigits(state.stats.totalTopics)}",
                                label = "টপিক শেষ",
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                emoji = "🕌",
                                value = GamificationEngine.toBengaliDigits(state.stats.prayersCount),
                                label = "মোট ওয়াক্ত",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (subjectBreakdown.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            val maxSec = subjectBreakdown.maxOf { it.third }.coerceAtLeast(1L)
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                subjectBreakdown.forEach { (name, colorIdx, sec) ->
                                    val color = studyPalette.subjectColor(colorIdx)
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = GamificationEngine.formatDuration(sec),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = color
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        LinearProgressIndicator(
                                            progress = { (sec.toFloat() / maxSec).coerceIn(0f, 1f) },
                                            color = color,
                                            trackColor = color.copy(alpha = 0.14f),
                                            strokeCap = StrokeCap.Round,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Badges
            item(key = "badges_showcase") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "🏅 অর্জন ও ব্যাজ",
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${GamificationEngine.toBengaliDigits(state.unlockedBadges.size)}/${GamificationEngine.toBengaliDigits(GamificationEngine.badges.size)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = studyPalette.gold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GamificationEngine.badges.forEach { badge ->
                                val unlocked = badge.index in state.unlockedBadges
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (unlocked) {
                                        studyPalette.gold.copy(alpha = 0.12f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (unlocked) studyPalette.gold else MaterialTheme.colorScheme.outline
                                    )
                                ) {
                                    Text(
                                        text = "${if (unlocked) badge.emoji else "🔒"} ${badge.title}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (unlocked) studyPalette.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Stickers Collection
            item(key = "stickers_showcase") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "✨ স্টিকার সংগ্রহ",
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${GamificationEngine.toBengaliDigits(state.unlockedStickers.size)}/${GamificationEngine.toBengaliDigits(GamificationEngine.stickers.size)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        val rows = GamificationEngine.stickers.chunked(6)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            rows.forEachIndexed { rowIdx, rowItems ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    rowItems.forEachIndexed { colIdx, emoji ->
                                        val globalIdx = rowIdx * 6 + colIdx
                                        val unlocked = globalIdx in state.unlockedStickers
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (unlocked) {
                                                studyPalette.gold.copy(alpha = 0.14f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                            },
                                            border = BorderStroke(
                                                1.dp,
                                                if (unlocked) studyPalette.gold else MaterialTheme.colorScheme.outline
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .alpha(if (unlocked) 1f else 0.45f)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = if (unlocked) emoji else "❔",
                                                    fontSize = if (unlocked) 24.sp else 18.sp,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    emoji: String,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
        ) {
            Text(emoji, fontSize = 22.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
