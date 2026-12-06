package com.example.data.repository

import com.example.data.local.PrayerDayEntity
import com.example.data.local.RewardEntity
import com.example.data.local.StudyDao
import com.example.data.local.SubjectEntity
import com.example.data.local.TopicEntity
import com.example.data.local.UserMetaEntity
import com.example.data.local.WeekEntity
import com.example.data.local.WeekWithSubjects
import com.example.domain.ChestRevealResult
import com.example.domain.GamificationEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.max

class StudyRepository(private val dao: StudyDao) {

    companion object {
        private const val STALE_STOPWATCH_MS = 10_800_000L // 3 hours
    }

    val weeksFlow: Flow<List<WeekWithSubjects>> = dao.observeWeeksWithSubjects().map { weeks ->
        weeks.map { weekWithSubjects ->
            weekWithSubjects.copy(
                subjects = weekWithSubjects.subjects
                    .sortedWith(compareBy({ it.subject.orderIndex }, { it.subject.id }))
                    .map { subjectWithTopics ->
                        subjectWithTopics.copy(
                            topics = subjectWithTopics.topics
                                .sortedWith(compareBy({ it.orderIndex }, { it.id }))
                        )
                    }
            )
        }
    }

    val prayersFlow: Flow<List<PrayerDayEntity>> = dao.observePrayers()
    val rewardsFlow: Flow<List<RewardEntity>> = dao.observeRewards()
    val metaFlow: Flow<UserMetaEntity> = dao.observeUserMeta().map { it ?: UserMetaEntity(id = 1) }

    suspend fun ensureSeeded() {
        dao.seedInitialRoutineIfNeeded()
    }

    suspend fun pauseStaleStopwatchIfNeeded(nowMs: Long = System.currentTimeMillis()): Boolean {
        val meta = dao.getUserMeta() ?: return false
        val running = dao.getRunningSubjects()
        if (running.isEmpty()) return false
        val hb = meta.lastHeartbeatMs
        if (hb > 0L && nowMs - hb > STALE_STOPWATCH_MS) {
            for (sub in running) {
                val started = sub.runningStartedAtMs ?: continue
                val extra = max(0L, (hb - started) / 1000L)
                dao.updateSubject(
                    sub.copy(
                        elapsedSeconds = sub.elapsedSeconds + extra,
                        runningStartedAtMs = null
                    )
                )
            }
            return true
        }
        return false
    }

    suspend fun updateHeartbeat(nowMs: Long = System.currentTimeMillis()) {
        val meta = dao.getUserMeta() ?: UserMetaEntity(id = 1)
        dao.upsertUserMeta(meta.copy(lastHeartbeatMs = nowMs))
    }

    suspend fun toggleTopicDone(weekId: Long, topic: TopicEntity) {
        val newDone = !topic.isDone
        dao.updateTopic(topic.copy(isDone = newDone))
        val week = dao.getWeekById(weekId) ?: return
        val allTopics = dao.getTopicsForWeek(weekId)
        val shouldWeekBeDone = newDone && allTopics.isNotEmpty() && allTopics.all { it.isDone }
        if (week.isDone != shouldWeekBeDone) {
            dao.updateWeek(week.copy(isDone = shouldWeekBeDone))
        }
    }

    suspend fun toggleWeekDone(week: WeekEntity) {
        dao.updateWeek(week.copy(isDone = !week.isDone))
    }

    suspend fun cycleTopicDifficulty(topic: TopicEntity) {
        dao.updateTopic(topic.copy(difficulty = (topic.difficulty + 1) % 4))
    }

    suspend fun updateTopicDetails(topic: TopicEntity, title: String, difficulty: Int, note: String) {
        dao.updateTopic(
            topic.copy(
                title = title.trim().ifEmpty { topic.title },
                difficulty = difficulty.coerceIn(0, 3),
                note = note.trim()
            )
        )
    }

    suspend fun addTopic(subjectId: Long, title: String = "নতুন টপিক", difficulty: Int = 0) {
        val nextOrder = dao.getMaxTopicOrder(subjectId) + 1
        dao.insertTopic(
            TopicEntity(
                subjectId = subjectId,
                orderIndex = nextOrder,
                title = title.trim().ifEmpty { "নতুন টপিক" },
                difficulty = difficulty.coerceIn(0, 3)
            )
        )
    }

    suspend fun deleteTopic(topicId: Long) {
        dao.deleteTopicById(topicId)
    }

    suspend fun addSubject(weekId: Long, name: String = "নতুন বিষয়", colorIndex: Int? = null) {
        val nextOrder = dao.getMaxSubjectOrder(weekId) + 1
        val subId = dao.insertSubject(
            SubjectEntity(
                weekId = weekId,
                orderIndex = nextOrder,
                name = name.trim().ifEmpty { "নতুন বিষয়" },
                colorIndex = colorIndex ?: (nextOrder % 6)
            )
        )
        dao.insertTopic(
            TopicEntity(
                subjectId = subId,
                orderIndex = 0,
                title = "নতুন টপিক",
                difficulty = 0
            )
        )
    }

    suspend fun updateSubject(subject: SubjectEntity, name: String, colorIndex: Int) {
        dao.updateSubject(
            subject.copy(
                name = name.trim().ifEmpty { subject.name },
                colorIndex = ((colorIndex % 6) + 6) % 6
            )
        )
    }

    suspend fun deleteSubject(subjectId: Long) {
        dao.deleteSubjectById(subjectId)
    }

    suspend fun addWeek(title: String = "নতুন সপ্তাহ") {
        val nextOrder = dao.getMaxWeekOrder() + 1
        val weekId = dao.insertWeek(
            WeekEntity(
                orderIndex = nextOrder,
                title = title.trim().ifEmpty { "নতুন সপ্তাহ" },
                isDone = false
            )
        )
        val subId = dao.insertSubject(
            SubjectEntity(
                weekId = weekId,
                orderIndex = 0,
                name = "নতুন বিষয়",
                colorIndex = 0
            )
        )
        dao.insertTopic(
            TopicEntity(
                subjectId = subId,
                orderIndex = 0,
                title = "নতুন টপিক",
                difficulty = 0
            )
        )
    }

    suspend fun updateWeekTitle(week: WeekEntity, title: String) {
        dao.updateWeek(week.copy(title = title.trim().ifEmpty { week.title }))
    }

    suspend fun deleteWeek(weekId: Long) {
        dao.deleteWeekById(weekId)
    }

    suspend fun resetRoutineToDefault() {
        dao.resetRoutineToDefault()
    }

    suspend fun toggleStopwatch(subjectId: Long, nowMs: Long = System.currentTimeMillis()): SubjectEntity? {
        val target = dao.getSubjectById(subjectId) ?: return null
        if (target.runningStartedAtMs != null) {
            val added = max(0L, (nowMs - target.runningStartedAtMs) / 1000L)
            val updated = target.copy(
                elapsedSeconds = target.elapsedSeconds + added,
                runningStartedAtMs = null
            )
            dao.updateSubject(updated)
            return updated
        } else {
            val currentlyRunning = dao.getRunningSubjects()
            for (other in currentlyRunning) {
                val started = other.runningStartedAtMs ?: continue
                val added = max(0L, (nowMs - started) / 1000L)
                dao.updateSubject(
                    other.copy(
                        elapsedSeconds = other.elapsedSeconds + added,
                        runningStartedAtMs = null
                    )
                )
            }
            val updated = target.copy(runningStartedAtMs = nowMs)
            dao.updateSubject(updated)
            updateHeartbeat(nowMs)
            return updated
        }
    }

    suspend fun ensureStopwatchStarted(subjectId: Long, nowMs: Long = System.currentTimeMillis()): Boolean {
        val target = dao.getSubjectById(subjectId) ?: return false
        if (target.runningStartedAtMs != null) return false
        toggleStopwatch(subjectId, nowMs)
        return true
    }

    suspend fun togglePrayer(dateKey: String, prayerIndex: Int) {
        val existing = dao.getPrayerDay(dateKey) ?: PrayerDayEntity(dateKey = dateKey)
        val updated = when (prayerIndex) {
            0 -> existing.copy(fajr = !existing.fajr)
            1 -> existing.copy(dhuhr = !existing.dhuhr)
            2 -> existing.copy(asr = !existing.asr)
            3 -> existing.copy(maghrib = !existing.maghrib)
            4 -> existing.copy(isha = !existing.isha)
            else -> existing
        }
        dao.upsertPrayerDay(updated)
    }

    suspend fun setStartDate(isoDate: String?) {
        val meta = dao.getUserMeta() ?: UserMetaEntity(id = 1)
        dao.upsertUserMeta(meta.copy(startDateIso = isoDate))
    }

    suspend fun setThemeMode(mode: Int) {
        val meta = dao.getUserMeta() ?: UserMetaEntity(id = 1)
        dao.upsertUserMeta(meta.copy(themeMode = mode.coerceIn(0, 2)))
    }

    suspend fun openMysteryBox(): ChestRevealResult? {
        val meta = dao.getUserMeta() ?: UserMetaEntity(id = 1)
        val unlockedStickers = GamificationEngine.parseCsvInts(meta.unlockedStickersCsv)
        val result = GamificationEngine.generateChestReward(unlockedStickers)
        val newStickers = if (result.unlockedStickerIndex != null) {
            unlockedStickers + result.unlockedStickerIndex
        } else {
            unlockedStickers
        }
        dao.upsertUserMeta(
            meta.copy(
                openedBoxes = meta.openedBoxes + 1,
                bonusCoins = meta.bonusCoins + result.bonusCoins,
                unlockedStickersCsv = GamificationEngine.toCsvInts(newStickers)
            )
        )
        return result
    }

    suspend fun claimReward(reward: RewardEntity, currentCoins: Int): Boolean {
        if (currentCoins < reward.cost) return false
        val meta = dao.getUserMeta() ?: UserMetaEntity(id = 1)
        dao.upsertUserMeta(meta.copy(spentCoins = meta.spentCoins + reward.cost))
        dao.updateReward(reward.copy(claimCount = reward.claimCount + 1))
        return true
    }

    suspend fun addCustomReward(emoji: String, title: String, cost: Int) {
        if (title.isBlank() || cost <= 0) return
        val nextOrder = dao.getMaxRewardOrder() + 1
        dao.insertReward(
            RewardEntity(
                orderIndex = nextOrder,
                emoji = emoji,
                title = title.trim(),
                cost = cost
            )
        )
    }

    suspend fun deleteReward(rewardId: Long) {
        dao.deleteRewardById(rewardId)
    }

    suspend fun saveUnlockedBadges(badgeIndices: Set<Int>) {
        val meta = dao.getUserMeta() ?: UserMetaEntity(id = 1)
        dao.upsertUserMeta(
            meta.copy(unlockedBadgesCsv = GamificationEngine.toCsvInts(badgeIndices))
        )
    }
}
