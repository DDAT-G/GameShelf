package com.example.gameshelf

import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.UiScrollable
import androidx.test.uiautomator.UiSelector
import androidx.test.uiautomator.Until
import com.example.gameshelf.data.AppDatabase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class GameShelfUiTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val device = UiDevice.getInstance(instrumentation)
    private val pkg = "com.example.gameshelf"
    private fun find(selector: BySelector): UiObject2 =
        requireNotNull(device.wait(Until.findObject(selector), 15000)) { "UI element missing: $selector" }
    private fun id(name: String): UiObject2 = find(By.res(pkg, name))
    private fun text(value: String): UiObject2 = find(By.text(value))
    private fun clickId(name: String) {
        val selector = By.res(pkg, name)
        if (!device.wait(Until.hasObject(selector), 1500)) {
            UiScrollable(UiSelector().className("android.widget.ScrollView")).scrollIntoView(UiSelector().resourceId("$pkg:id/$name"))
        }
        find(selector).click()
    }
    private fun screenshot(name: String) {
        device.waitForIdle()
        assertTrue(device.takeScreenshot(File(context.filesDir, "ci-$name.png")))
    }
    private fun fillGame(name: String, status: String) {
        clickId("add")
        find(By.res(pkg, "heading").text("게임 등록"))
        id("title").text = name
        id("genre").text = "RPG"
        clickId("status")
        text(status).click()
        screenshot("02-form")
        clickId("save")
        text(name)
    }
    private fun dialogFields(count: Int): List<UiObject2> {
        assertTrue(device.wait(Until.hasObject(By.clazz("android.widget.EditText")), 10000))
        val fields = device.findObjects(By.clazz("android.widget.EditText")).sortedBy { it.visibleBounds.top }
        assertEquals(count, fields.size)
        return fields
    }

    @Test fun registerSearchEditRecordAchievementAndDelete() {
        val db = AppDatabase.get(context)
        db.clearAllTables()
        ActivityScenario.launch(MainActivity::class.java).use {
            text("GameShelf")
            fillGame("Cyberpunk 2077", "플레이 중")
            fillGame("Hades", "완료")
            screenshot("01-library")

            id("search").text = "Cyber"
            text("Cyberpunk 2077")
            assertTrue(device.wait(Until.gone(By.text("Hades")), 10000))
            id("search").text = ""
            text("Hades")
            clickId("filter")
            text("완료").click()
            text("Hades")
            assertTrue(device.wait(Until.gone(By.text("Cyberpunk 2077")), 10000))
            clickId("filter")
            text("전체 상태").click()
            text("Cyberpunk 2077").click()
            find(By.res(pkg,"time").text("0시간 0분"))
            clickId("edit")
            find(By.res(pkg,"title").text("Cyberpunk 2077"))
            id("title").text = "Cyberpunk 2077 Updated"
            clickId("save")
            find(By.res(pkg,"title").text("Cyberpunk 2077 Updated"))
            clickId("records")
            find(By.res(pkg,"section").text("플레이 기록"))
            clickId("add")
            text("플레이 기록 추가")
            dialogFields(3)[1].text = "120"
            text("저장").click()
            find(By.res(pkg,"summary").textContains("2시간 0분"))
            screenshot("04-play-records")

            clickId("achievements")
            find(By.res(pkg,"section").text("업적 목록"))
            clickId("add")
            text("업적 추가")
            dialogFields(3)[0].text = "First mission"
            text("달성 완료").click()
            text("저장").click()
            find(By.res(pkg,"summary").textContains("1 / 1 (100%)"))
            screenshot("05-achievements")

            clickId("back")
            find(By.res(pkg,"time").text("2시간 0분"))
            find(By.res(pkg,"achievements").textContains("100%"))
            screenshot("03-detail")
            clickId("back")
            text("Cyberpunk 2077 Updated")
        }

        ActivityScenario.launch(MainActivity::class.java).use {
            text("Cyberpunk 2077 Updated").click()
            find(By.res(pkg,"time").text("2시간 0분"))
            find(By.res(pkg,"achievements").textContains("100%"))
            val gameId = runBlocking { db.games().all().first { it.title == "Cyberpunk 2077 Updated" }.gameId }
            clickId("delete")
            text("게임 삭제")
            text("삭제").click()
            text("Hades")
            assertTrue(device.wait(Until.gone(By.text("Cyberpunk 2077 Updated")), 10000))
            runBlocking {
                assertNull(db.games().find(gameId))
                assertTrue(db.plays().list(gameId).isEmpty())
                assertTrue(db.achievements().list(gameId).isEmpty())
                assertEquals(1, db.games().all().size)
            }
        }
    }
}
