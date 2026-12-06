package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PrayerDayEntity
import com.example.data.local.RewardEntity
import com.example.data.local.StudyDatabase
import com.example.data.local.SubjectEntity
import com.example.data.local.TopicEntity
import com.example.data.local.UserMetaEntity
import com.example.data.local.WeekEntity
import com.example.data.local.WeekWithSubjects
import com.example.data.repository.StudyRepository
import com.example.domain.ChestRevealResult
import com.example.domain.GamificationEngine
import com.example.domain.StudyStats
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class RoutineFilter {
    ALL,
    CURRENT,
    REMAINING,
    DONE
}

data class ActiveStopwatchInfo(
    val weekId: Long,
    val weekIndex: Int,
    val subject: SubjectEntity,
    val elapsedSeconds: Long
)

data class CelebrationBanner(
    val id: Long = System.currentTimeMillis(),
    val message: String,
    val isBig: Boolean = false
)

data class StudyUiState(
    val isLoading: Boolean = true,
    val weeks: List<WeekWithSubjects> = emptyList(),
    val prayers: List<PrayerDayEntity> = emptyList(),
    val todayPrayer: PrayerDayEntity = PrayerDayEntity(dateKey = GamificationEngine.todayIsoKey()),
    val rewards: List<RewardEntity> = emptyList(),
    val meta: UserMetaEntity = UserMetaEntity(id = 1),
    val stats: StudyStats = GamificationEngine.computeStats(emptyList(), emptyList(), UserMetaEntity(id = 1)),
    val unlockedBadges: Set<Int> = emptySet(),
    val unlockedStickers: Set<Int> = emptySet(),
    val activeStopwatch: ActiveStopwatchInfo? = null,
    val nowMs: Long = System.currentTimeMillis(),
    val filter: RoutineFilter = RoutineFilter.ALL,
    val expandedWeekIds: Set<Long> = emptySet(),
    val isRewardEditMode: Boolean = false,
    val chestReveal: ChestRevealResult? = null
)

class StudyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StudyRepository

    private val nowMsFlow = MutableStateFlow(System.currentTimeMillis())
    private val filterFlow = MutableStateFlow(RoutineFilter.ALL)
    private val expandedWeekIdsFlow = MutableStateFlow<Set<Long>?>(null)
    private val rewardEditModeFlow = MutableStateFlow(false)
    private val chestRevealFlow = MutableStateFlow<ChestRevealResult?>(null)

    private val _celebrations = MutableSharedFlow<CelebrationBanner>(extraBufferCapacity = 8)
    val celebrations = _celebrations.asSharedFlow()

    private val _confettiBurstNonce = MutableStateFlow(0)
    val confettiBurstNonce: StateFlow<Int> = _confettiBurstNonce

    private var lastKnownStats: StudyStats? = null

    init {
        val dao = StudyDatabase.getInstance(application).studyDao()
        repository = StudyRepository(dao)

        viewModelScope.launch {
            repository.ensureSeeded()
            val pausedStale = repository.pauseStaleStopwatchIfNeeded()
            if (pausedStale) {
                emitCelebration("⏱ অনেকক্ষণ অ্যাপ বন্ধ ছিল, স্টপওয়াচ থেমে গেছে", isBig = false)
            }
        }

        // 1-second stopwatch ticker & 10-minute XP check
        viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val now = System.currentTimeMillis()
                nowMsFlow.value = now
                val currentActive = uiState.value.activeStopwatch
                if (currentActive != null) {
                    if (currentActive.elapsedSeconds % 10L == 0L) {
                        repository.updateHeartbeat(now)
                    }
                    checkStopwatchXpMilestone(now)
                }
            }
        }
    }

    private val baseDataFlow = combine(
        repository.weeksFlow,
        repository.prayersFlow,
        repository.rewardsFlow,
        repository.metaFlow
    ) { weeks, prayers, rewards, meta ->
        Quadruple(weeks, prayers, rewards, meta)
    }

    private val uiControlsFlow = combine(
        nowMsFlow,
        filterFlow,
        expandedWeekIdsFlow,
        rewardEditModeFlow,
        chestRevealFlow
    ) { nowMs, filter, expandedIds, editMode, chestReveal ->
        Controls(nowMs, filter, expandedIds, editMode, chestReveal)
    }

    val uiState: StateFlow<StudyUiState> = combine(baseDataFlow, uiControlsFlow) { data, controls ->
        val (weeks, prayers, rewards, meta) = data
        val nowMs = controls.nowMs
        val stats = GamificationEngine.computeStats(weeks, prayers, meta, nowMs)
        val todayKey = GamificationEngine.todayIsoKey(nowMs)
        val todayPrayer = prayers.firstOrNull { it.dateKey == todayKey } ?: PrayerDayEntity(dateKey = todayKey)
        val unlockedBadges = GamificationEngine.parseCsvInts(meta.unlockedBadgesCsv)
        val unlockedStickers = GamificationEngine.parseCsvInts(meta.unlockedStickersCsv)

        var activeSw: ActiveStopwatchInfo? = null
        weeks.forEachIndexed { wIdx, wws ->
            wws.subjects.forEach { swt ->
                if (swt.subject.runningStartedAtMs != null) {
                    activeSw = ActiveStopwatchInfo(
                        weekId = wws.week.id,
                        weekIndex = wIdx,
                        subject = swt.subject,
                        elapsedSeconds = GamificationEngine.elapsedSeconds(swt.subject, nowMs)
                    )
                }
            }
        }

        // Auto-expand current week or first incomplete week initially
        val expanded = controls.expandedIds ?: run {
            val currentIdx = weeks.indexOfFirst { idxCheck ->
                val idx = weeks.indexOf(idxCheck)
                GamificationEngine.weekDateInfo(meta.startDateIso, idx, nowMs)?.isCurrentWeek == true
            }
            val targetWeek = when {
                currentIdx >= 0 -> weeks[currentIdx].week.id
                else -> weeks.firstOrNull { !it.week.isDone }?.week?.id ?: weeks.firstOrNull()?.week?.id
            }
            if (targetWeek != null) setOf(targetWeek) else emptySet()
        }

        if (lastKnownStats == null && weeks.isNotEmpty()) {
            lastKnownStats = stats
            // Check silent initial badges on startup
            syncNewBadges(stats, meta, unlockedBadges, notify = false)
        }

        StudyUiState(
            isLoading = false,
            weeks = weeks,
            prayers = prayers,
            todayPrayer = todayPrayer,
            rewards = rewards,
            meta = meta,
            stats = stats,
            unlockedBadges = unlockedBadges,
            unlockedStickers = unlockedStickers,
            activeStopwatch = activeSw,
            nowMs = nowMs,
            filter = controls.filter,
            expandedWeekIds = expanded,
            isRewardEditMode = controls.editMode,
            chestReveal = controls.chestReveal
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = StudyUiState()
    )

    fun setFilter(filter: RoutineFilter) {
        filterFlow.value = filter
    }

    fun toggleWeekExpanded(weekId: Long) {
        val current = expandedWeekIdsFlow.value ?: uiState.value.expandedWeekIds
        expandedWeekIdsFlow.value = if (weekId in current) current - weekId else current + weekId
    }

    fun expandOnlyWeek(weekId: Long) {
        expandedWeekIdsFlow.value = setOf(weekId)
    }

    fun toggleTopicDone(weekId: Long, topic: TopicEntity) {
        runWithRewardCheck {
            repository.toggleTopicDone(weekId, topic)
        }
    }

    fun toggleWeekDone(week: WeekEntity) {
        runWithRewardCheck {
            repository.toggleWeekDone(week)
        }
    }

    fun cycleTopicDifficulty(topic: TopicEntity) {
        viewModelScope.launch {
            repository.cycleTopicDifficulty(topic)
        }
    }

    fun updateTopicDetails(topic: TopicEntity, title: String, difficulty: Int, note: String) {
        viewModelScope.launch {
            repository.updateTopicDetails(topic, title, difficulty, note)
        }
    }

    fun addTopic(subjectId: Long, title: String, difficulty: Int) {
        viewModelScope.launch {
            repository.addTopic(subjectId, title, difficulty)
        }
    }

    fun deleteTopic(topicId: Long) {
        viewModelScope.launch {
            repository.deleteTopic(topicId)
        }
    }

    fun addSubject(weekId: Long, name: String, colorIndex: Int?) {
        viewModelScope.launch {
            repository.addSubject(weekId, name, colorIndex)
        }
    }

    fun updateSubject(subject: SubjectEntity, name: String, colorIndex: Int) {
        viewModelScope.launch {
            repository.updateSubject(subject, name, colorIndex)
        }
    }

    fun deleteSubject(subjectId: Long) {
        viewModelScope.launch {
            repository.deleteSubject(subjectId)
        }
    }

    fun addWeek(title: String) {
        viewModelScope.launch {
            repository.addWeek(title)
        }
    }

    fun updateWeekTitle(week: WeekEntity, title: String) {
        viewModelScope.launch {
            repository.updateWeekTitle(week, title)
        }
    }

    fun deleteWeek(weekId: Long) {
        viewModelScope.launch {
            repository.deleteWeek(weekId)
        }
    }

    fun resetRoutineToDefault() {
        viewModelScope.launch {
            repository.resetRoutineToDefault()
            expandedWeekIdsFlow.value = null
            emitCelebration("↺ প্রথম অবস্থার রুটিন ফিরে এসেছে", isBig = false)
        }
    }

    fun toggleStopwatch(subject: SubjectEntity) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val updated = repository.toggleStopwatch(subject.id, now)
            nowMsFlow.value = now
            if (updated?.runningStartedAtMs != null) {
                val cleanName = updated.name.replaceFirst(Regex("^\\S+\\s+"), "")
                emitCelebration("⏱ চালু: $cleanName", isBig = false)
            }
        }
    }

    fun startStopwatchForYouTube(subjectId: Long) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val started = repository.ensureStopwatchStarted(subjectId, now)
            if (started) {
                nowMsFlow.value = now
                emitCelebration("⏱ ইউটিউব ক্লাস শুরু — স্টপওয়াচ চলছে!", isBig = false)
            }
        }
    }

    fun pauseActiveStopwatch() {
        val active = uiState.value.activeStopwatch ?: return
        toggleStopwatch(active.subject)
    }

    fun togglePrayer(prayerIndex: Int) {
        val dateKey = GamificationEngine.todayIsoKey()
        runWithRewardCheck {
            repository.togglePrayer(dateKey, prayerIndex)
        }
    }

    fun setStartDate(isoDate: String?) {
        viewModelScope.launch {
            repository.setStartDate(isoDate)
        }
    }

    fun cycleThemeMode() {
        viewModelScope.launch {
            val next = (uiState.value.meta.themeMode + 1) % 3
            repository.setThemeMode(next)
        }
    }

    fun openMysteryBox() {
        val state = uiState.value
        if (state.stats.availableChests < 1) return
        viewModelScope.launch {
            val result = repository.openMysteryBox() ?: return@launch
            chestRevealFlow.value = result
            triggerConfetti()
            val refreshedMeta = state.meta.copy(
                openedBoxes = state.meta.openedBoxes + 1,
                bonusCoins = state.meta.bonusCoins + result.bonusCoins
            )
            syncNewBadges(state.stats, refreshedMeta, state.unlockedBadges, notify = true)
        }
    }

    fun dismissChestReveal() {
        chestRevealFlow.value = null
    }

    fun toggleRewardEditMode() {
        rewardEditModeFlow.value = !rewardEditModeFlow.value
    }

    fun claimReward(reward: RewardEntity) {
        val state = uiState.value
        if (state.stats.coins < reward.cost) return
        viewModelScope.launch {
            val ok = repository.claimReward(reward, state.stats.coins)
            if (ok) {
                chestRevealFlow.value = ChestRevealResult(
                    emoji = reward.emoji,
                    title = "উপভোগ করো: ${reward.title}!",
                    message = "🪙 ${GamificationEngine.toBengaliDigits(reward.cost)} কয়েন খরচ হলো — তুমি এটা ডিজার্ভ করো!"
                )
                triggerConfetti()
                val updatedMeta = state.meta.copy(spentCoins = state.meta.spentCoins + reward.cost)
                syncNewBadges(state.stats, updatedMeta, state.unlockedBadges, notify = true)
            }
        }
    }

    fun addCustomReward(emoji: String, title: String, cost: Int) {
        viewModelScope.launch {
            repository.addCustomReward(emoji, title, cost)
            emitCelebration("✨ নতুন রিওয়ার্ড যোগ হয়েছে!", isBig = false)
        }
    }

    fun deleteReward(rewardId: Long) {
        viewModelScope.launch {
            repository.deleteReward(rewardId)
        }
    }

    fun onAppResumed() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val pausedStale = repository.pauseStaleStopwatchIfNeeded(now)
            nowMsFlow.value = now
            if (pausedStale) {
                emitCelebration("⏱ অনেকক্ষণ অ্যাপ বন্ধ ছিল, স্টপওয়াচ থেমে গেছে", isBig = false)
            }
        }
    }

    private fun runWithRewardCheck(block: suspend () -> Unit) {
        viewModelScope.launch {
            val before = uiState.value.stats
            val beforeBadges = uiState.value.unlockedBadges
            block()
            delay(80L)
            val afterState = uiState.value
            evaluateRewardDiff(before, afterState.stats, afterState.meta, beforeBadges)
        }
    }

    private fun checkStopwatchXpMilestone(nowMs: Long) {
        val state = uiState.value
        val before = lastKnownStats ?: return
        val after = GamificationEngine.computeStats(state.weeks, state.prayers, state.meta, nowMs)
        if (after.xp > before.xp) {
            viewModelScope.launch {
                evaluateRewardDiff(before, after, state.meta, state.unlockedBadges)
            }
        }
    }

    private suspend fun evaluateRewardDiff(
        before: StudyStats,
        after: StudyStats,
        meta: UserMetaEntity,
        currentBadges: Set<Int>
    ) {
        lastKnownStats = after
        val parts = mutableListOf<String>()
        var big = false

        if (after.xp > before.xp) {
            parts.add("+${GamificationEngine.toBengaliDigits(after.xp - before.xp)} ⭐")
        }
        if (after.level > before.level) {
            parts.add("🎉 লেভেল ${GamificationEngine.toBengaliDigits(after.level)}!")
            big = true
        }
        if (after.treeStageIndex > before.treeStageIndex) {
            parts.add("${after.treeStage.emoji} গাছ বড় হলো!")
            big = true
        }
        if ((after.xp / 60) > (before.xp / 60)) {
            parts.add("🎁 নতুন বক্স!")
            big = true
        }
        val newBadgeNames = syncNewBadges(after, meta, currentBadges, notify = false)
        newBadgeNames.forEach { badgeName ->
            parts.add("🏅 $badgeName")
            big = true
        }
        if (after.weeksDone > before.weeksDone) {
            parts.add("🏆 সপ্তাহ শেষ!")
            big = true
        }

        if (parts.isNotEmpty()) {
            emitCelebration(parts.joinToString("  "), isBig = big)
        }
        if (big) {
            triggerConfetti()
        }
    }

    private suspend fun syncNewBadges(
        stats: StudyStats,
        meta: UserMetaEntity,
        currentBadges: Set<Int>,
        notify: Boolean
    ): List<String> {
        val newlyEarned = mutableListOf<Int>()
        val newlyEarnedNames = mutableListOf<String>()
        GamificationEngine.badges.forEach { badge ->
            if (badge.index !in currentBadges && badge.isEarned(stats, meta)) {
                newlyEarned.add(badge.index)
                newlyEarnedNames.add(badge.title)
            }
        }
        if (newlyEarned.isNotEmpty()) {
            repository.saveUnlockedBadges(currentBadges + newlyEarned)
            if (notify) {
                emitCelebration("🏅 ${newlyEarnedNames.joinToString(" · ")}", isBig = true)
                triggerConfetti()
            }
        }
        return newlyEarnedNames
    }

    private fun emitCelebration(message: String, isBig: Boolean) {
        _celebrations.tryEmit(CelebrationBanner(message = message, isBig = isBig))
    }

    private fun triggerConfetti() {
        _confettiBurstNonce.value += 1
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
    private data class Controls(
        val nowMs: Long,
        val filter: RoutineFilter,
        val expandedIds: Set<Long>?,
        val editMode: Boolean,
        val chestReveal: ChestRevealResult?
    )
}
