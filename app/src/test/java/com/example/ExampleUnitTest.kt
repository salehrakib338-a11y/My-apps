package com.example

import com.example.data.local.DefaultRoutineSeed
import com.example.data.local.PrayerDayEntity
import com.example.domain.GamificationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun defaultRoutineSeedHas20WeeksAnd4Rewards() {
        val weeks = DefaultRoutineSeed.buildDefaultWeeks()
        val rewards = DefaultRoutineSeed.buildDefaultRewards()
        assertEquals(20, weeks.size)
        assertEquals(4, rewards.size)
        assertEquals("🔁 রিভিশন সপ্তাহ", weeks[18].title)
        assertEquals("🏁 ফাইনাল রিভিশন ও মডেল টেস্ট", weeks[19].title)
    }

    @Test
    fun levelAndTreeProgressScaleCorrectly() {
        assertEquals(1, GamificationEngine.levelForXp(0))
        assertEquals(2, GamificationEngine.levelForXp(100))
        assertEquals(3, GamificationEngine.levelForXp(300))
        assertEquals(0, GamificationEngine.treeStageIndexForXp(0))
        assertEquals(1, GamificationEngine.treeStageIndexForXp(30))
        assertEquals(5, GamificationEngine.treeStageIndexForXp(900))
    }

    @Test
    fun bengaliDigitsAndLinkExtractionWork() {
        assertEquals("২০", GamificationEngine.toBengaliDigits(20))
        assertEquals("০:০৫:০৯", GamificationEngine.formatDuration(309))
        val links = GamificationEngine.extractLinks("Watch https://youtu.be/abc123 and read https://example.com/notes")
        assertEquals(2, links.size)
        assertTrue(links[0].isYouTube)
        assertTrue(!links[1].isYouTube)
    }

    @Test
    fun prayerStreakCountsConsecutiveFullDays() {
        val now = System.currentTimeMillis()
        val today = GamificationEngine.todayIsoKey(now)
        val yesterday = GamificationEngine.dayOffsetIsoKey(-1, now)
        val twoDaysAgo = GamificationEngine.dayOffsetIsoKey(-2, now)
        val prayers = listOf(
            PrayerDayEntity(today, true, true, true, true, true),
            PrayerDayEntity(yesterday, true, true, true, true, true),
            PrayerDayEntity(twoDaysAgo, true, true, false, true, true)
        )
        assertEquals(2, GamificationEngine.calculatePrayerStreak(prayers, now))
    }
}
