package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "weeks")
data class WeekEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderIndex: Int,
    val title: String,
    val isDone: Boolean = false
)

@Entity(
    tableName = "subjects",
    foreignKeys = [
        ForeignKey(
            entity = WeekEntity::class,
            parentColumns = ["id"],
            childColumns = ["weekId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("weekId")]
)
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weekId: Long,
    val orderIndex: Int,
    val name: String,
    val colorIndex: Int = 0,
    val elapsedSeconds: Long = 0L,
    val runningStartedAtMs: Long? = null
)

@Entity(
    tableName = "topics",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subjectId")]
)
data class TopicEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val orderIndex: Int,
    val title: String,
    val difficulty: Int = 0,
    val note: String = "",
    val isDone: Boolean = false
)

@Entity(tableName = "prayers")
data class PrayerDayEntity(
    @PrimaryKey val dateKey: String, // ISO-8601: YYYY-MM-DD
    val fajr: Boolean = false,
    val dhuhr: Boolean = false,
    val asr: Boolean = false,
    val maghrib: Boolean = false,
    val isha: Boolean = false
) {
    val completedCount: Int
        get() = listOf(fajr, dhuhr, asr, maghrib, isha).count { it }

    val isFullDay: Boolean
        get() = completedCount == 5
}

@Entity(tableName = "rewards")
data class RewardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderIndex: Int,
    val emoji: String,
    val title: String,
    val cost: Int,
    val claimCount: Int = 0
)

@Entity(tableName = "user_meta")
data class UserMetaEntity(
    @PrimaryKey val id: Int = 1,
    val startDateIso: String? = null,
    val bonusCoins: Int = 0,
    val spentCoins: Int = 0,
    val openedBoxes: Int = 0,
    val unlockedStickersCsv: String = "",
    val unlockedBadgesCsv: String = "",
    val lastHeartbeatMs: Long = 0L,
    val themeMode: Int = 0 // 0 = System, 1 = Light, 2 = Dark
)

data class SubjectWithTopics(
    @Embedded val subject: SubjectEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "subjectId"
    )
    val topics: List<TopicEntity>
)

data class WeekWithSubjects(
    @Embedded val week: WeekEntity,
    @Relation(
        entity = SubjectEntity::class,
        parentColumn = "id",
        entityColumn = "weekId"
    )
    val subjects: List<SubjectWithTopics>
)
