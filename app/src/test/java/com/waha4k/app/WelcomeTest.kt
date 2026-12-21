package com.waha4k.app

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w891dp-h411dp-land-xhdpi")
class WelcomeTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private fun shot(name: String) {
        val v = rule.activity.window.decorView
        val bmp = Bitmap.createBitmap(v.width.coerceAtLeast(1), v.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        v.draw(android.graphics.Canvas(bmp))
        val dir = File("build/shots"); dir.mkdirs()
        File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun start() {
        rule.setContent { WahaApp() }
        rule.waitForIdle()
        rule.onNodeWithTag("z_xtream").assertExists()
    }

    @Test fun welcome_shot() { start(); shot("01_welcome") }

    @Test fun xtream_opens_login() {
        start()
        rule.onNodeWithTag("z_xtream").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("اسم المستخدم").assertExists()
        shot("02_xtream_login")
    }

    @Test fun m3u_opens_login() {
        start()
        rule.onNodeWithTag("z_m3u").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("رابط M3U", substring = true).assertExists()
        shot("03_m3u_login")
    }

    private fun bottom(tag: String) {
        start()
        rule.onNodeWithTag(tag).performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("z_xtream").assertDoesNotExist()
        shot("04_$tag")
    }

    @Test fun live() = bottom("z_live")
    @Test fun movies() = bottom("z_movies")
    @Test fun series() = bottom("z_series")
    @Test fun favorites() = bottom("z_fav")
    @Test fun home() = bottom("z_home")
}
