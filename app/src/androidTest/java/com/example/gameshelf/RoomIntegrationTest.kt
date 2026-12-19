package com.example.gameshelf

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.gameshelf.data.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomIntegrationTest {
    @Test fun recordsPersistAndCascadeAcrossDatabaseReopen() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "gameshelf_ci_test_database"
        context.deleteDatabase(name)
        fun open() = Room.databaseBuilder(context, AppDatabase::class.java, name).build()
        try {
            runBlocking {
                var first = 0L
                var second = 0L
                val db = open()
                try {
                    first = db.games().insert(GameEntity(title="Cyberpunk 2077", platform="PC", genre="RPG", status="플레이 중", rating=4.5f))
                    second = db.games().insert(GameEntity(title="Hades", platform="Switch", genre="Action", status="완료", rating=5f))
                    db.plays().insert(PlayRecordEntity(gameId=first, playDate="2026-12-18", playMinutes=120))
                    db.plays().insert(PlayRecordEntity(gameId=first, playDate="2026-12-19", playMinutes=90))
                    db.plays().insert(PlayRecordEntity(gameId=second, playDate="2026-12-19", playMinutes=30))
                    db.achievements().insert(AchievementEntity(gameId=first, name="First mission", isUnlocked=true, unlockedDate="2026-12-19"))
                    db.achievements().insert(AchievementEntity(gameId=first, name="All endings"))
                    db.achievements().insert(AchievementEntity(gameId=second, name="Escape"))
                    assertEquals(210L, db.plays().total(first))
                    assertEquals(30L, db.plays().total(second))
                    assertEquals(2, db.achievements().list(first).size)
                    assertEquals(1, db.achievements().list(first).count { it.isUnlocked })
                } finally { db.close() }
                val reopened = open()
                try {
                    val original = requireNotNull(reopened.games().find(first))
                    assertEquals("Cyberpunk 2077", original.title)
                    assertEquals(210L, reopened.plays().total(first))
                    assertEquals(2, reopened.achievements().list(first).size)
                    reopened.games().update(original.copy(status="완료", rating=5f))
                    assertEquals("완료", reopened.games().find(first)?.status)
                    val play = reopened.plays().list(first).first()
                    reopened.plays().update(play.copy(playMinutes=60))
                    assertEquals(180L, reopened.plays().total(first))
                    val achievement = reopened.achievements().list(first).first { !it.isUnlocked }
                    reopened.achievements().update(achievement.copy(isUnlocked=true, unlockedDate="2026-12-19"))
                    assertEquals(2, reopened.achievements().list(first).count { it.isUnlocked })
                    reopened.games().delete(requireNotNull(reopened.games().find(first)))
                    assertNull(reopened.games().find(first))
                    assertTrue(reopened.plays().list(first).isEmpty())
                    assertTrue(reopened.achievements().list(first).isEmpty())
                    assertEquals(30L, reopened.plays().total(second))
                    assertEquals(1, reopened.achievements().list(second).size)
                    assertNotNull(reopened.games().find(second))
                } finally { reopened.close() }
            }
        } finally { context.deleteDatabase(name) }
    }
}
