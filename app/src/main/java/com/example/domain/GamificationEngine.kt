package com.example.domain

import com.example.data.local.PrayerDayEntity
import com.example.data.local.SubjectEntity
import com.example.data.local.UserMetaEntity
import com.example.data.local.WeekWithSubjects
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.floor
import kotlin.math.max
import kotlin.random.Random

data class TreeStage(
    val minXp: Int,
    val emoji: String,
    val label: String
)

data class BadgeDef(
    val index: Int,
    val emoji: String,
    val title: String,
    val isEarned: (StudyStats, UserMetaEntity) -> Boolean
)

data class NoteLink(
    val url: String,
    val isYouTube: Boolean
)

data class StudyStats(
    val xp: Int,
    val topicsDone: Int,
    val totalTopics: Int,
    val weeksDone: Int,
    val totalWeeks: Int,
    val prayersCount: Int,
    val fullPrayerDays: Int,
    val totalStudySeconds: Long,
    val prayerStreak: Int,
    val level: Int,
    val levelTitle: String,
    val currentLevelBaseXp: Int,
    val nextLevelXp: Int,
    val treeStageIndex: Int,
    val treeStage: TreeStage,
    val coins: Int,
    val availableChests: Int,
    val xpToNextChest: Int
)

data class ChestRevealResult(
    val emoji: String,
    val title: String,
    val message: String,
    val bonusCoins: Int = 0,
    val unlockedStickerIndex: Int? = null
)

object GamificationEngine {

    private val bnLocale = Locale("bn", "BD")
    private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    val levelTitles = listOf(
        "নতুন শিক্ষার্থী",
        "অনুসন্ধানী",
        "অধ্যবসায়ী",
        "মনোযোগী",
        "পরিশ্রমী",
        "দক্ষ",
        "সেরা যোদ্ধা",
        "চ্যাম্পিয়ন",
        "মাস্টার",
        "কিংবদন্তি"
    )

    val treeStages = listOf(
        TreeStage(0, "🌰", "বীজ"),
        TreeStage(30, "🌱", "চারা"),
        TreeStage(100, "🌿", "ছোট গাছ"),
        TreeStage(250, "🪴", "বেড়ে উঠছে"),
        TreeStage(500, "🌳", "বড় গাছ"),
        TreeStage(900, "🌳🍎", "ফলবতী গাছ")
    )

    val stickers = listOf(
        "🐯", "🦁", "🐼", "🦊", "🐬", "🦋",
        "🚀", "🌈", "👑", "💎", "🎯", "🏆"
    )

    val motivationalQuotes = listOf(
        "প্রতিদিনের ছোট চেষ্টাই বড় সাফল্য গড়ে।",
        "আজকের পরিশ্রম কালকের আত্মবিশ্বাস।",
        "থেমো না, তুমি ঠিক পথেই আছো!",
        "কঠিন টপিকও একদিন সহজ লাগবে।",
        "নিয়মিত থাকাটাই আসল জাদু।",
        "তুমি যতটা ভাবো, তার চেয়ে অনেক পারো!"
    )

    val rewardEmojiOptions = listOf(
        "🍦", "🎮", "📺", "🍕", "☕", "🍫", "🏏", "🎧", "🛍️", "🎁"
    )

    val prayerNames = listOf("ফজর", "যোহর", "আসর", "মাগরিব", "এশা")
    val prayerEmojis = listOf("🌅", "☀️", "🌤️", "🌇", "🌙")

    val badges: List<BadgeDef> = listOf(
        BadgeDef(0, "🕌", "প্রথম নামাজ") { s, _ -> s.prayersCount >= 1 },
        BadgeDef(1, "🌙", "একদিনে পাঁচ ওয়াক্ত") { s, _ -> s.fullPrayerDays >= 1 },
        BadgeDef(2, "🔥", "৩ দিনের স্ট্রিক") { s, _ -> s.prayerStreak >= 3 },
        BadgeDef(3, "💎", "৭ দিনের স্ট্রিক") { s, _ -> s.prayerStreak >= 7 },
        BadgeDef(4, "📘", "১০ টপিক শেষ") { s, _ -> s.topicsDone >= 10 },
        BadgeDef(5, "📚", "৫০ টপিক শেষ") { s, _ -> s.topicsDone >= 50 },
        BadgeDef(6, "🏆", "প্রথম সপ্তাহ শেষ") { s, _ -> s.weeksDone >= 1 },
        BadgeDef(7, "🚀", "লেভেল ৫") { s, _ -> s.level >= 5 },
        BadgeDef(8, "🎁", "প্রথম বক্স খোলা") { _, m -> m.openedBoxes >= 1 },
        BadgeDef(9, "🛍️", "প্রথম রিওয়ার্ড নেওয়া") { _, m -> m.spentCoins > 0 },
        BadgeDef(10, "⏱️", "১ ঘণ্টা পড়েছ") { s, _ -> s.totalStudySeconds >= 3600 },
        BadgeDef(11, "📖", "১০ ঘণ্টা পড়েছ") { s, _ -> s.totalStudySeconds >= 36000 }
    )

    fun toBengaliDigits(number: Number): String {
        val raw = number.toString()
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            if (ch in '0'..'9') {
                sb.append(bnDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatDuration(totalSeconds: Long): String {
        val safe = max(0L, totalSeconds)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        val minStr = "${toBengaliDigits(minutes / 10)}${toBengaliDigits(minutes % 10)}"
        val secStr = "${toBengaliDigits(seconds / 10)}${toBengaliDigits(seconds % 10)}"
        return "${toBengaliDigits(hours)}:$minStr:$secStr"
    }

    fun elapsedSeconds(subject: SubjectEntity, nowMs: Long): Long {
        val runningDelta = subject.runningStartedAtMs?.let { started ->
            max(0L, (nowMs - started) / 1000L)
        } ?: 0L
        return subject.elapsedSeconds + runningDelta
    }

    fun levelForXp(xp: Int): Int {
        var level = 1
        while (50 * level * (level + 1) <= xp) {
            level++
        }
        return level
    }

    fun treeStageIndexForXp(xp: Int): Int {
        var idx = 0
        treeStages.forEachIndexed { index, stage ->
            if (xp >= stage.minXp) idx = index
        }
        return idx
    }

    fun todayIsoKey(nowMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        return calendarToIso(cal)
    }

    fun dayOffsetIsoKey(daysOffset: Int, nowMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            add(Calendar.DAY_OF_YEAR, daysOffset)
        }
        return calendarToIso(cal)
    }

    private fun calendarToIso(cal: Calendar): String {
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
    }

    fun parseIsoToCalendar(iso: String?): Calendar? {
        if (iso.isNullOrBlank()) return null
        val parts = iso.split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        return Calendar.getInstance().apply {
            clear()
            set(y, m - 1, d, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    fun formatTodayBengaliDate(nowMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        val fmt = SimpleDateFormat("EEEE, d MMMM", bnLocale)
        return fmt.format(cal.time)
    }

    fun formatShortBengaliDate(iso: String): String {
        val cal = parseIsoToCalendar(iso) ?: return iso
        val fmt = SimpleDateFormat("d MMM", bnLocale)
        return fmt.format(cal.time)
    }

    data class WeekDateInfo(
        val rangeLabel: String,
        val isCurrentWeek: Boolean
    )

    fun weekDateInfo(startDateIso: String?, weekIndex: Int, nowMs: Long = System.currentTimeMillis()): WeekDateInfo? {
        val baseCal = parseIsoToCalendar(startDateIso) ?: return null
        val startCal = (baseCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 7 * weekIndex)
        }
        val endCal = (baseCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 7 * weekIndex + 6)
        }
        val todayCal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val fmt = SimpleDateFormat("d MMM", bnLocale)
        val label = "${fmt.format(startCal.time)} – ${fmt.format(endCal.time)}"
        val isCurrent = !todayCal.before(startCal) && !todayCal.after(endCal)
        return WeekDateInfo(label, isCurrent)
    }

    fun calculatePrayerStreak(prayers: List<PrayerDayEntity>, nowMs: Long = System.currentTimeMillis()): Int {
        val byDate = prayers.associateBy { it.dateKey }
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        val todayKey = calendarToIso(cal)
        if (byDate[todayKey]?.isFullDay != true) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        var streak = 0
        while (true) {
            val key = calendarToIso(cal)
            if (byDate[key]?.isFullDay == true) {
                streak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }
        return streak
    }

    fun computeStats(
        weeks: List<WeekWithSubjects>,
        prayers: List<PrayerDayEntity>,
        meta: UserMetaEntity,
        nowMs: Long = System.currentTimeMillis()
    ): StudyStats {
        var xp = 0
        var topicsDone = 0
        var totalTopics = 0
        var weeksDone = 0
        var totalStudySeconds = 0L

        for (weekWithSubjects in weeks) {
            if (weekWithSubjects.week.isDone) {
                xp += 50
                weeksDone++
            }
            for (subjectWithTopics in weekWithSubjects.subjects) {
                totalStudySeconds += elapsedSeconds(subjectWithTopics.subject, nowMs)
                for (topic in subjectWithTopics.topics) {
                    totalTopics++
                    if (topic.isDone) {
                        topicsDone++
                        xp += when (topic.difficulty) {
                            2 -> 10
                            3 -> 15
                            else -> 5
                        }
                    }
                }
            }
        }

        var prayersCount = 0
        var fullPrayerDays = 0
        for (prayerDay in prayers) {
            val count = prayerDay.completedCount
            prayersCount += count
            xp += count * 10
            if (count == 5) {
                xp += 20
                fullPrayerDays++
            }
        }

        xp += ((totalStudySeconds / 600L) * 5L).toInt()

        val streak = calculatePrayerStreak(prayers, nowMs)
        val level = levelForXp(xp)
        val levelTitle = levelTitles[(level - 1).coerceIn(0, levelTitles.lastIndex)]
        val baseXp = 50 * (level - 1) * level
        val nextXp = 50 * level * (level + 1)
        val treeIdx = treeStageIndexForXp(xp)
        val coins = max(0, xp + meta.bonusCoins - meta.spentCoins)
        val availableChests = max(0, (xp / 60) - meta.openedBoxes)
        val xpToNextChest = 60 - (xp % 60)

        return StudyStats(
            xp = xp,
            topicsDone = topicsDone,
            totalTopics = totalTopics,
            weeksDone = weeksDone,
            totalWeeks = weeks.size,
            prayersCount = prayersCount,
            fullPrayerDays = fullPrayerDays,
            totalStudySeconds = totalStudySeconds,
            prayerStreak = streak,
            level = level,
            levelTitle = levelTitle,
            currentLevelBaseXp = baseXp,
            nextLevelXp = nextXp,
            treeStageIndex = treeIdx,
            treeStage = treeStages[treeIdx],
            coins = coins,
            availableChests = availableChests,
            xpToNextChest = xpToNextChest
        )
    }

    fun parseCsvInts(csv: String): Set<Int> {
        if (csv.isBlank()) return emptySet()
        return csv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    fun toCsvInts(indices: Set<Int>): String {
        return indices.sorted().joinToString(",")
    }

    fun generateChestReward(unlockedStickers: Set<Int>, random: Random = Random): ChestRevealResult {
        val remainingStickers = stickers.indices.filter { it !in unlockedStickers }
        val quote = motivationalQuotes[random.nextInt(motivationalQuotes.size)]
        return if (remainingStickers.isEmpty() || random.nextFloat() < 0.5f) {
            val coinChoices = listOf(10, 15, 20, 25, 30, 40)
            val gained = coinChoices[random.nextInt(coinChoices.size)]
            ChestRevealResult(
                emoji = "🪙",
                title = "+${toBengaliDigits(gained)} কয়েন পেয়েছ!",
                message = quote,
                bonusCoins = gained
            )
        } else {
            val picked = remainingStickers[random.nextInt(remainingStickers.size)]
            ChestRevealResult(
                emoji = stickers[picked],
                title = "নতুন স্টিকার পেয়েছ!",
                message = quote,
                unlockedStickerIndex = picked
            )
        }
    }

    private val urlRegex = Regex("https?://[^\\s]+")

    fun extractLinks(note: String): List<NoteLink> {
        if (note.isBlank()) return emptyList()
        return urlRegex.findAll(note).map { match ->
            val url = match.value.trimEnd('.', ',', ')', ']', ';')
            NoteLink(
                url = url,
                isYouTube = url.contains("youtu", ignoreCase = true)
            )
        }.toList()
    }

    fun noteWithoutUrls(note: String): String {
        return urlRegex.replace(note, "").trim()
    }
}
