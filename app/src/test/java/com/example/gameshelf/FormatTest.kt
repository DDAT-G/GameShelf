package com.example.gameshelf
import com.example.gameshelf.util.*
import org.junit.Test
import org.junit.Assert.*
class FormatTest {
    @Test fun totalTime() { assertEquals("6시간 30분", duration(390)) }
    @Test fun achievementProgress() { assertEquals(0, percent(0,0)); assertEquals(50,percent(1,2)) }
    @Test fun dates() { assertTrue(validDate("2024-02-29")); assertFalse(validDate("2026-02-30")); assertFalse(validDate("2026-1-1")) }
}
