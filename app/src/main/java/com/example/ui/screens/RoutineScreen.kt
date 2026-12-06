package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SubjectEntity
import com.example.data.local.TopicEntity
import com.example.data.local.WeekEntity
import com.example.data.local.WeekWithSubjects
import com.example.domain.GamificationEngine
import com.example.ui.components.QuickAddDialog
import com.example.ui.components.ResetRoutineDialog
import com.example.ui.components.RoutineStartDateDialog
import com.example.ui.components.RulesGuideDialog
import com.example.ui.components.SubjectEditorDialog
import com.example.ui.components.TopicEditorDialog
import com.example.ui.components.WeekEditorDialog
import com.example.ui.state.RoutineFilter
import com.example.ui.state.StudyUiState
import com.example.ui.theme.LocalStudyPalette

@Composable
fun RoutineScreen(
    state: StudyUiState,
    onToggleWeekExpanded: (Long) -> Unit,
    onToggleWeekDone: (WeekEntity) -> Unit,
    onToggleTopicDone: (Long, TopicEntity) -> Unit,
    onCycleTopicDifficulty: (TopicEntity) -> Unit,
    onUpdateTopic: (TopicEntity, String, Int, String) -> Unit,
    onDeleteTopic: (Long) -> Unit,
    onAddTopic: (Long, String, Int) -> Unit,
    onUpdateSubject: (SubjectEntity, String, Int) -> Unit,
    onDeleteSubject: (Long) -> Unit,
    onAddSubject: (Long, String) -> Unit,
    onUpdateWeekTitle: (WeekEntity, String) -> Unit,
    onDeleteWeek: (Long) -> Unit,
    onAddWeek: (String) -> Unit,
    onResetRoutine: () -> Unit,
    onToggleStopwatch: (SubjectEntity) -> Unit,
    onOpenYouTubeLink: (Long) -> Unit,
    onTogglePrayer: (Int) -> Unit,
    onSetFilter: (RoutineFilter) -> Unit,
    onSetStartDate: (String?) -> Unit,
    onOpenMysteryBox: () -> Unit,
    onNavigateToRewards: () -> Unit,
    modifier: Modifier = Modifier
) {
    val studyPalette = LocalStudyPalette.current
    var editingTopic by remember { mutableStateOf<Pair<Long, TopicEntity>?>(null) }
    var editingSubject by remember { mutableStateOf<SubjectEntity?>(null) }
    var editingWeek by remember { mutableStateOf<Pair<Int, WeekEntity>?>(null) }
    var addingTopicToSubjectId by remember { mutableStateOf<Long?>(null) }
    var addingSubjectToWeekId by remember { mutableStateOf<Long?>(null) }
    var showAddWeekDialog by remember { mutableStateOf(false) }
    var showStartDateDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showGuideDialog by remember { mutableStateOf(false) }

    val indexedWeeks = remember(state.weeks, state.meta.startDateIso, state.nowMs, state.filter) {
        state.weeks.mapIndexed { index, weekWithSubjects ->
            val dateInfo = GamificationEngine.weekDateInfo(
                startDateIso = state.meta.startDateIso,
                weekIndex = index,
                nowMs = state.nowMs
            )
            Triple(index, weekWithSubjects, dateInfo)
        }.filter { (_, wws, dateInfo) ->
            when (state.filter) {
                RoutineFilter.ALL -> true
                RoutineFilter.CURRENT -> dateInfo?.isCurrentWeek == true || !wws.week.isDone
                RoutineFilter.REMAINING -> !wws.week.isDone
                RoutineFilter.DONE -> wws.week.isDone
            }
        }
    }

    val bottomClearance = if (state.activeStopwatch != null) 96.dp else 20.dp

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = bottomClearance),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "hero_dashboard") {
                HeroDashboardCard(
                    state = state,
                    onPickStartDate = { showStartDateDialog = true },
                    onShowGuide = { showGuideDialog = true },
                    onOpenBox = onOpenMysteryBox,
                    onNavigateToRewards = onNavigateToRewards
                )
            }

            item(key = "quick_prayers_strip") {
                QuickPrayerStrip(
                    state = state,
                    onTogglePrayer = onTogglePrayer
                )
            }

            item(key = "filter_bar") {
                RoutineFilterRow(
                    selectedFilter = state.filter,
                    onSelectFilter = onSetFilter
                )
            }

            if (indexedWeeks.isEmpty()) {
                item(key = "empty_filter_state") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("📚", fontSize = 36.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "এই ফিল্টারে কোনো সপ্তাহ নেই",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(onClick = { onSetFilter(RoutineFilter.ALL) }) {
                                Text("সব সপ্তাহ দেখাও")
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = indexedWeeks,
                    key = { _, (_, wws, _) -> wws.week.id }
                ) { _, (originalIndex, weekWithSubjects, dateInfo) ->
                    WeekCard(
                        weekIndex = originalIndex,
                        weekWithSubjects = weekWithSubjects,
                        dateInfo = dateInfo,
                        isExpanded = weekWithSubjects.week.id in state.expandedWeekIds,
                        nowMs = state.nowMs,
                        onToggleExpand = { onToggleWeekExpanded(weekWithSubjects.week.id) },
                        onToggleWeekDone = { onToggleWeekDone(weekWithSubjects.week) },
                        onEditWeek = { editingWeek = (originalIndex + 1) to weekWithSubjects.week },
                        onAddSubject = { addingSubjectToWeekId = weekWithSubjects.week.id },
                        onEditSubject = { subject -> editingSubject = subject },
                        onToggleStopwatch = onToggleStopwatch,
                        onToggleTopicDone = { topic -> onToggleTopicDone(weekWithSubjects.week.id, topic) },
                        onCycleTopicDifficulty = onCycleTopicDifficulty,
                        onEditTopic = { subjectId, topic -> editingTopic = subjectId to topic },
                        onAddTopic = { subjectId -> addingTopicToSubjectId = subjectId },
                        onOpenYouTubeLink = onOpenYouTubeLink
                    )
                }
            }

            item(key = "routine_footer") {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showAddWeekDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("add_week_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("নতুন সপ্তাহ যোগ করো", style = MaterialTheme.typography.titleSmall)
                    }

                    TextButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("reset_routine_button")
                    ) {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "প্রথম অবস্থায় ফিরে যাও",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text(
                        text = "সব এডিট, নোট ও প্রগ্রেস এই ডিভাইসে সুরক্ষিতভাবে সেভ থাকে।",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }

    editingTopic?.let { (subjectId, topic) ->
        TopicEditorDialog(
            topic = topic,
            onDismiss = { editingTopic = null },
            onSave = { title, diff, note ->
                onUpdateTopic(topic, title, diff, note)
                editingTopic = null
            },
            onDelete = {
                onDeleteTopic(topic.id)
                editingTopic = null
            },
            onOpenYouTube = { onOpenYouTubeLink(subjectId) }
        )
    }

    editingSubject?.let { subject ->
        SubjectEditorDialog(
            subject = subject,
            onDismiss = { editingSubject = null },
            onSave = { name, colorIdx ->
                onUpdateSubject(subject, name, colorIdx)
                editingSubject = null
            },
            onDelete = {
                onDeleteSubject(subject.id)
                editingSubject = null
            }
        )
    }

    editingWeek?.let { (weekNumber, week) ->
        WeekEditorDialog(
            week = week,
            weekNumber = weekNumber,
            onDismiss = { editingWeek = null },
            onSave = { newTitle ->
                onUpdateWeekTitle(week, newTitle)
                editingWeek = null
            },
            onDelete = {
                onDeleteWeek(week.id)
                editingWeek = null
            }
        )
    }

    addingTopicToSubjectId?.let { subjectId ->
        QuickAddDialog(
            dialogTitle = "নতুন টপিক যোগ",
            fieldLabel = "টপিকের নাম",
            defaultText = "",
            onDismiss = { addingTopicToSubjectId = null },
            onConfirm = { name ->
                onAddTopic(subjectId, name, 0)
                addingTopicToSubjectId = null
            }
        )
    }

    addingSubjectToWeekId?.let { weekId ->
        QuickAddDialog(
            dialogTitle = "নতুন বিষয় যোগ",
            fieldLabel = "বিষয়ের নাম (যেমন: 📐 উচ্চতর গণিত)",
            defaultText = "",
            onDismiss = { addingSubjectToWeekId = null },
            onConfirm = { name ->
                onAddSubject(weekId, name)
                addingSubjectToWeekId = null
            }
        )
    }

    if (showAddWeekDialog) {
        QuickAddDialog(
            dialogTitle = "নতুন সপ্তাহ যোগ",
            fieldLabel = "সপ্তাহের শিরোনাম",
            defaultText = "নতুন সপ্তাহ",
            onDismiss = { showAddWeekDialog = false },
            onConfirm = { title ->
                onAddWeek(title)
                showAddWeekDialog = false
            }
        )
    }

    if (showStartDateDialog) {
        RoutineStartDateDialog(
            currentStartDateIso = state.meta.startDateIso,
            onDismiss = { showStartDateDialog = false },
            onDateSelected = { iso ->
                onSetStartDate(iso)
                showStartDateDialog = false
            }
        )
    }

    if (showResetDialog) {
        ResetRoutineDialog(
            onDismiss = { showResetDialog = false },
            onConfirmReset = {
                onResetRoutine()
                showResetDialog = false
            }
        )
    }

    if (showGuideDialog) {
        RulesGuideDialog(onDismiss = { showGuideDialog = false })
    }
}

@Composable
private fun HeroDashboardCard(
    state: StudyUiState,
    onPickStartDate: () -> Unit,
    onShowGuide: () -> Unit,
    onOpenBox: () -> Unit,
    onNavigateToRewards: () -> Unit
) {
    val stats = state.stats
    val studyPalette = LocalStudyPalette.current
    val levelSpan = (stats.nextLevelXp - stats.currentLevelBaseXp).coerceAtLeast(1)
    val levelFraction by animateFloatAsState(
        targetValue = ((stats.xp - stats.currentLevelBaseXp).toFloat() / levelSpan).coerceIn(0f, 1f),
        label = "xp_progress"
    )
    val routineFraction by animateFloatAsState(
        targetValue = if (stats.totalWeeks > 0) stats.weeksDone.toFloat() / stats.totalWeeks else 0f,
        label = "week_progress"
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(studyPalette.heroStart, studyPalette.heroEnd)
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Top Row: Tree + Level + Coins + Streak
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = stats.treeStage.emoji, fontSize = 30.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "লেভেল ${GamificationEngine.toBengaliDigits(stats.level)} · ${stats.levelTitle}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "${stats.treeStage.label} · ⭐ ${GamificationEngine.toBengaliDigits(stats.xp)} · আর ${GamificationEngine.toBengaliDigits(stats.nextLevelXp - stats.xp)} পরের লেভেলে",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.84f)
                        )
                    }
                    IconButton(
                        onClick = onShowGuide,
                        modifier = Modifier.testTag("rules_guide_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                            contentDescription = "ব্যবহারবিধি",
                            tint = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }

                // XP Progress Bar
                LinearProgressIndicator(
                    progress = { levelFraction },
                    color = Color(0xFFFBBF24),
                    trackColor = Color.White.copy(alpha = 0.18f),
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                )

                // Stats chips row: Streak, Coins, Mystery Box
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "🔥 ${GamificationEngine.toBengaliDigits(stats.prayerStreak)} দিন",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier.clickable(onClick = onNavigateToRewards)
                    ) {
                        Text(
                            text = "🪙 ${GamificationEngine.toBengaliDigits(stats.coins)} কয়েন",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFDE68A),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    if (stats.availableChests > 0) {
                        Button(
                            onClick = onOpenBox,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFBBF24),
                                contentColor = Color(0xFF1F1600)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("hero_open_chest_button")
                        ) {
                            Text(
                                text = "🎁 খোলো (${GamificationEngine.toBengaliDigits(stats.availableChests)})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Text(
                            text = "🎁 আর ${GamificationEngine.toBengaliDigits(stats.xpToNextChest)} ⭐",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.15f))

                // 20-Week Progress + Start Date Selector
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${GamificationEngine.toBengaliDigits(stats.weeksDone)}/${GamificationEngine.toBengaliDigits(stats.totalWeeks)} সপ্তাহ · ${GamificationEngine.toBengaliDigits(stats.topicsDone)}/${GamificationEngine.toBengaliDigits(stats.totalTopics)} টপিক শেষ",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { routineFraction },
                            color = Color(0xFF34D399),
                            trackColor = Color.White.copy(alpha = 0.18f),
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier
                            .clickable(onClick = onPickStartDate)
                            .testTag("start_date_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = "শুরুর তারিখ",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = state.meta.startDateIso?.let { GamificationEngine.formatShortBengaliDate(it) }
                                    ?: "শুরুর তারিখ",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickPrayerStrip(
    state: StudyUiState,
    onTogglePrayer: (Int) -> Unit
) {
    val today = state.todayPrayer
    val studyPalette = LocalStudyPalette.current
    val prayerStates = listOf(today.fajr, today.dhuhr, today.asr, today.maghrib, today.isha)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🕌 পাঁচ ওয়াক্ত নামাজ",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = GamificationEngine.formatTodayBengaliDate(state.nowMs),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = studyPalette.emerald.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "${GamificationEngine.toBengaliDigits(today.completedCount)}/${GamificationEngine.toBengaliDigits(5)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = studyPalette.emerald,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                GamificationEngine.prayerNames.forEachIndexed { index, name ->
                    val checked = prayerStates[index]
                    val bgColor by animateColorAsState(
                        targetValue = if (checked) studyPalette.emerald else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        label = "prayer_bg_$index"
                    )
                    val contentColor = if (checked) Color.White else MaterialTheme.colorScheme.onSurface

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = bgColor,
                        border = if (checked) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onTogglePrayer(index) }
                            .testTag("quick_prayer_$index")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(4.dp)
                        ) {
                            Text(
                                text = GamificationEngine.prayerEmojis[index],
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium,
                                color = contentColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineFilterRow(
    selectedFilter: RoutineFilter,
    onSelectFilter: (RoutineFilter) -> Unit
) {
    val filters = listOf(
        RoutineFilter.ALL to "সব সপ্তাহ",
        RoutineFilter.CURRENT to "চলমান",
        RoutineFilter.REMAINING to "বাকি আছে",
        RoutineFilter.DONE to "শেষ হয়েছে"
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
    ) {
        filters.forEach { (filter, label) ->
            FilterChip(
                selected = selectedFilter == filter,
                onClick = { onSelectFilter(filter) },
                label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                modifier = Modifier.testTag("filter_${filter.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun WeekCard(
    weekIndex: Int,
    weekWithSubjects: WeekWithSubjects,
    dateInfo: GamificationEngine.WeekDateInfo?,
    isExpanded: Boolean,
    nowMs: Long,
    onToggleExpand: () -> Unit,
    onToggleWeekDone: () -> Unit,
    onEditWeek: () -> Unit,
    onAddSubject: () -> Unit,
    onEditSubject: (SubjectEntity) -> Unit,
    onToggleStopwatch: (SubjectEntity) -> Unit,
    onToggleTopicDone: (TopicEntity) -> Unit,
    onCycleTopicDifficulty: (TopicEntity) -> Unit,
    onEditTopic: (Long, TopicEntity) -> Unit,
    onAddTopic: (Long) -> Unit,
    onOpenYouTubeLink: (Long) -> Unit
) {
    val week = weekWithSubjects.week
    val isCurrent = dateInfo?.isCurrentWeek == true
    val studyPalette = LocalStudyPalette.current

    val totalTopics = weekWithSubjects.subjects.sumOf { it.topics.size }
    val doneTopics = weekWithSubjects.subjects.sumOf { swt -> swt.topics.count { it.isDone } }
    val weekElapsedSec = weekWithSubjects.subjects.sumOf { swt ->
        GamificationEngine.elapsedSeconds(swt.subject, nowMs)
    }

    val borderStroke = when {
        isCurrent -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = borderStroke,
        tonalElevation = if (isCurrent) 3.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (week.isDone) 0.72f else 1f)
            .testTag("week_card_${weekIndex + 1}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (week.isDone) studyPalette.emerald
                            else if (isCurrent) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface
                        )
                ) {
                    Text(
                        text = GamificationEngine.toBengaliDigits(weekIndex + 1),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.surface
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = week.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isCurrent) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "📍 এই সপ্তাহ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    val subtitleParts = buildList {
                        add("${GamificationEngine.toBengaliDigits(doneTopics)}/${GamificationEngine.toBengaliDigits(totalTopics)} টপিক")
                        if (dateInfo != null) add("📅 ${dateInfo.rangeLabel}")
                        if (weekElapsedSec > 0L) add("⏱ ${GamificationEngine.formatDuration(weekElapsedSec)}")
                    }
                    Text(
                        text = subtitleParts.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onEditWeek,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "সপ্তাহ এডিট",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Checkbox(
                    checked = week.isDone,
                    onCheckedChange = { onToggleWeekDone() },
                    colors = CheckboxDefaults.colors(checkedColor = studyPalette.emerald),
                    modifier = Modifier.testTag("week_checkbox_${weekIndex + 1}")
                )

                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (isExpanded) "সংকুচিত করো" else "বিস্তারিত দেখো",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    weekWithSubjects.subjects.forEach { subjectWithTopics ->
                        SubjectSection(
                            subject = subjectWithTopics.subject,
                            topics = subjectWithTopics.topics,
                            nowMs = nowMs,
                            onEditSubject = { onEditSubject(subjectWithTopics.subject) },
                            onToggleStopwatch = { onToggleStopwatch(subjectWithTopics.subject) },
                            onToggleTopicDone = onToggleTopicDone,
                            onCycleTopicDifficulty = onCycleTopicDifficulty,
                            onEditTopic = { topic -> onEditTopic(subjectWithTopics.subject.id, topic) },
                            onAddTopic = { onAddTopic(subjectWithTopics.subject.id) },
                            onOpenYouTubeLink = { onOpenYouTubeLink(subjectWithTopics.subject.id) }
                        )
                    }

                    TextButton(
                        onClick = onAddSubject,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("বিষয় যোগ করো", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectSection(
    subject: SubjectEntity,
    topics: List<TopicEntity>,
    nowMs: Long,
    onEditSubject: () -> Unit,
    onToggleStopwatch: () -> Unit,
    onToggleTopicDone: (TopicEntity) -> Unit,
    onCycleTopicDifficulty: (TopicEntity) -> Unit,
    onEditTopic: (TopicEntity) -> Unit,
    onAddTopic: () -> Unit,
    onOpenYouTubeLink: () -> Unit
) {
    val studyPalette = LocalStudyPalette.current
    val accent = studyPalette.subjectColor(subject.colorIndex)
    val isRunning = subject.runningStartedAtMs != null
    val elapsedSec = GamificationEngine.elapsedSeconds(subject, nowMs)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(accent)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(10.dp)
            ) {
                // Subject Header + Stopwatch
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = subject.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onEditSubject)
                    )

                    Text(
                        text = "⏱ ${GamificationEngine.formatDuration(elapsedSec)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isRunning) FontWeight.Bold else FontWeight.Medium,
                        color = if (isRunning) accent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onToggleStopwatch)
                            .testTag("stopwatch_button_${subject.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isRunning) "স্টপওয়াচ থামাও" else "স্টপওয়াচ চালু করো",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                topics.forEach { topic ->
                    TopicRow(
                        topic = topic,
                        accent = accent,
                        onToggleDone = { onToggleTopicDone(topic) },
                        onCycleDifficulty = { onCycleTopicDifficulty(topic) },
                        onEdit = { onEditTopic(topic) },
                        onOpenYouTubeLink = onOpenYouTubeLink
                    )
                }

                TextButton(
                    onClick = onAddTopic,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "টপিক যোগ",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TopicRow(
    topic: TopicEntity,
    accent: Color,
    onToggleDone: () -> Unit,
    onCycleDifficulty: () -> Unit,
    onEdit: () -> Unit,
    onOpenYouTubeLink: () -> Unit
) {
    val studyPalette = LocalStudyPalette.current
    val context = LocalContext.current
    val diffColor = studyPalette.difficultyColor(topic.difficulty)
    val links = remember(topic.note) { GamificationEngine.extractLinks(topic.note) }
    val plainNote = remember(topic.note) { GamificationEngine.noteWithoutUrls(topic.note) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onEdit)
                .padding(vertical = 2.dp)
        ) {
            Checkbox(
                checked = topic.isDone,
                onCheckedChange = { onToggleDone() },
                colors = CheckboxDefaults.colors(checkedColor = studyPalette.emerald),
                modifier = Modifier.testTag("topic_checkbox_${topic.id}")
            )

            // Tappable Difficulty Dot (48dp minimum touch target)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onCycleDifficulty)
                    .testTag("topic_difficulty_${topic.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(13.dp)
                        .clip(CircleShape)
                        .background(diffColor)
                )
            }

            Text(
                text = topic.title,
                style = MaterialTheme.typography.bodyMedium,
                textDecoration = if (topic.isDone) TextDecoration.LineThrough else TextDecoration.None,
                color = if (topic.isDone) {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 6.dp)
            )

            IconButton(
                onClick = onEdit,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = if (topic.note.isNotBlank()) Icons.Outlined.Description else Icons.Outlined.StickyNote2,
                    contentDescription = "নোট বা লিংক যোগ করো",
                    tint = if (topic.note.isNotBlank()) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (plainNote.isNotBlank() || links.isNotEmpty()) {
            Column(
                modifier = Modifier.padding(start = 52.dp, end = 8.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (plainNote.isNotBlank()) {
                    Text(
                        text = plainNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (links.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        links.forEach { link ->
                            AssistChip(
                                onClick = {
                                    if (link.isYouTube) onOpenYouTubeLink()
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link.url))
                                    runCatching { context.startActivity(intent) }
                                },
                                label = {
                                    Text(
                                        text = if (link.isYouTube) "▶ ইউটিউব" else "🔗 লিংক",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (link.isYouTube) Icons.Filled.PlayArrow else Icons.Filled.Link,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                },
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                                modifier = Modifier.height(30.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
