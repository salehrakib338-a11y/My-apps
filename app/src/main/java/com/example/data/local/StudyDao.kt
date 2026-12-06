package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {

    @Transaction
    @Query("SELECT * FROM weeks ORDER BY orderIndex ASC, id ASC")
    fun observeWeeksWithSubjects(): Flow<List<WeekWithSubjects>>

    @Query("SELECT * FROM prayers ORDER BY dateKey DESC")
    fun observePrayers(): Flow<List<PrayerDayEntity>>

    @Query("SELECT * FROM rewards ORDER BY orderIndex ASC, id ASC")
    fun observeRewards(): Flow<List<RewardEntity>>

    @Query("SELECT * FROM user_meta WHERE id = 1")
    fun observeUserMeta(): Flow<UserMetaEntity?>

    @Query("SELECT COUNT(*) FROM weeks")
    suspend fun getWeekCount(): Int

    @Query("SELECT COUNT(*) FROM rewards")
    suspend fun getRewardCount(): Int

    @Query("SELECT * FROM user_meta WHERE id = 1")
    suspend fun getUserMeta(): UserMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserMeta(meta: UserMetaEntity)

    @Insert
    suspend fun insertWeek(week: WeekEntity): Long

    @Update
    suspend fun updateWeek(week: WeekEntity)

    @Query("DELETE FROM weeks WHERE id = :weekId")
    suspend fun deleteWeekById(weekId: Long)

    @Query("DELETE FROM weeks")
    suspend fun deleteAllWeeks()

    @Insert
    suspend fun insertSubject(subject: SubjectEntity): Long

    @Update
    suspend fun updateSubject(subject: SubjectEntity)

    @Query("SELECT * FROM subjects WHERE id = :subjectId")
    suspend fun getSubjectById(subjectId: Long): SubjectEntity?

    @Query("SELECT * FROM subjects WHERE runningStartedAtMs IS NOT NULL")
    suspend fun getRunningSubjects(): List<SubjectEntity>

    @Query("DELETE FROM subjects WHERE id = :subjectId")
    suspend fun deleteSubjectById(subjectId: Long)

    @Insert
    suspend fun insertTopic(topic: TopicEntity): Long

    @Insert
    suspend fun insertTopics(topics: List<TopicEntity>)

    @Update
    suspend fun updateTopic(topic: TopicEntity)

    @Query("SELECT * FROM topics WHERE id = :topicId")
    suspend fun getTopicById(topicId: Long): TopicEntity?

    @Query("SELECT * FROM topics WHERE subjectId IN (SELECT id FROM subjects WHERE weekId = :weekId)")
    suspend fun getTopicsForWeek(weekId: Long): List<TopicEntity>

    @Query("SELECT * FROM weeks WHERE id = :weekId")
    suspend fun getWeekById(weekId: Long): WeekEntity?

    @Query("DELETE FROM topics WHERE id = :topicId")
    suspend fun deleteTopicById(topicId: Long)

    @Query("SELECT * FROM prayers WHERE dateKey = :dateKey")
    suspend fun getPrayerDay(dateKey: String): PrayerDayEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrayerDay(prayerDay: PrayerDayEntity)

    @Insert
    suspend fun insertReward(reward: RewardEntity): Long

    @Insert
    suspend fun insertRewards(rewards: List<RewardEntity>)

    @Update
    suspend fun updateReward(reward: RewardEntity)

    @Query("DELETE FROM rewards WHERE id = :rewardId")
    suspend fun deleteRewardById(rewardId: Long)

    @Query("SELECT COALESCE(MAX(orderIndex), -1) FROM weeks")
    suspend fun getMaxWeekOrder(): Int

    @Query("SELECT COALESCE(MAX(orderIndex), -1) FROM subjects WHERE weekId = :weekId")
    suspend fun getMaxSubjectOrder(weekId: Long): Int

    @Query("SELECT COALESCE(MAX(orderIndex), -1) FROM topics WHERE subjectId = :subjectId")
    suspend fun getMaxTopicOrder(subjectId: Long): Int

    @Query("SELECT COALESCE(MAX(orderIndex), -1) FROM rewards")
    suspend fun getMaxRewardOrder(): Int

    @Transaction
    suspend fun seedInitialRoutineIfNeeded() {
        if (getWeekCount() == 0) {
            seedDefaultWeeksInternal()
        }
        if (getRewardCount() == 0) {
            insertRewards(DefaultRoutineSeed.buildDefaultRewards())
        }
        if (getUserMeta() == null) {
            upsertUserMeta(UserMetaEntity(id = 1))
        }
    }

    @Transaction
    suspend fun resetRoutineToDefault() {
        deleteAllWeeks()
        seedDefaultWeeksInternal()
    }

    private suspend fun seedDefaultWeeksInternal() {
        val seedWeeks = DefaultRoutineSeed.buildDefaultWeeks()
        seedWeeks.forEachIndexed { wIdx, seedWeek ->
            val weekId = insertWeek(
                WeekEntity(
                    orderIndex = wIdx,
                    title = seedWeek.title,
                    isDone = false
                )
            )
            seedWeek.subjects.forEachIndexed { sIdx, seedSubject ->
                val subjectId = insertSubject(
                    SubjectEntity(
                        weekId = weekId,
                        orderIndex = sIdx,
                        name = seedSubject.name,
                        colorIndex = seedSubject.colorIndex
                    )
                )
                val topics = seedSubject.topics.mapIndexed { tIdx, seedTopic ->
                    TopicEntity(
                        subjectId = subjectId,
                        orderIndex = tIdx,
                        title = seedTopic.title,
                        difficulty = seedTopic.difficulty
                    )
                }
                insertTopics(topics)
            }
        }
    }
}
