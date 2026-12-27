package com.waha4k.app

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.ui.unit.dp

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
        rule.onNodeWithTag("f_user").assertExists()
        shot("02_xtream_login")
    }

    @Test fun m3u_opens_login() {
        start()
        rule.onNodeWithTag("z_m3u").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("f_url").assertExists()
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

    // Taps at the pixel positions of the PAINTED buttons (taken from the screenshot, density 2.0),
    // not at the zone nodes, to prove the zones really sit on top of the artwork.
    private fun tapPx(x: Float, y: Float) {
        rule.onRoot().performTouchInput { click(androidx.compose.ui.geometry.Offset(x, y)) }
        rule.waitForIdle()
    }

    @Test fun painted_xtream_px() { start(); tapPx(1400f, 183f); rule.onNodeWithTag("f_user").assertExists() }
    @Test fun painted_m3u_px() { start(); tapPx(1400f, 334f); rule.onNodeWithTag("f_url").assertExists() }
    @Test fun painted_live_px() { start(); tapPx(135f, 695f); rule.onNodeWithTag("z_xtream").assertDoesNotExist() }
    @Test fun painted_4k_px() { start(); tapPx(850f, 695f); rule.onNodeWithTag("z_xtream").assertDoesNotExist() }

    @Test fun add_m3u_playlist_flow() {
        start()
        rule.onNodeWithTag("z_m3u").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("f_url").performClick(); rule.waitForIdle()
        rule.onNodeWithTag("f_edit").performTextInput("http://example.invalid/list.m3u")
        rule.onNodeWithTag("editor_next").assertExists()
        shot("04_editor_bar")
        rule.onNodeWithTag("editor_bar").assertExists()
        rule.onNodeWithTag("f_edit").performImeAction(); rule.waitForIdle()
        rule.onNodeWithTag("f_edit").performImeAction(); rule.waitForIdle()
        shot("05_m3u_filled")
        rule.onNodeWithTag("btn_add").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("f_url").assertDoesNotExist()
        shot("06_after_save")
    }

    @Test fun add_xtream_fields_visible() {
        start()
        rule.onNodeWithTag("z_xtream").performClick()
        rule.waitForIdle()
        for (t in listOf("f_name", "f_url", "f_user", "f_pass", "btn_add")) rule.onNodeWithTag(t).assertExists()
    }

    @Test fun home_tiles_present_and_navigate() {
        start()
        rule.onNodeWithTag("z_home").performClick()
        rule.waitForIdle()
        for (t in listOf("t_live", "t_movies", "t_series", "t_account", "t_playlists", "t_settings", "t_reload", "t_exit")) rule.onNodeWithTag(t).assertExists()
        shot("07_home_tiles")
        rule.onNodeWithTag("t_settings").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("t_settings").assertDoesNotExist()
        shot("08_settings")
    }

    @Test fun home_live_opens() {
        start()
        rule.onNodeWithTag("z_home").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("t_live").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("t_live").assertDoesNotExist()
        shot("09_live_empty")
    }

    private fun fakeCatalog(): Catalog {
        val live = (1..30).map { Item("l$it", "beIN SPORTS HD $it", "", if (it % 3 == 0) "Sports" else "Arabic", Kind.LIVE, "http://x.invalid/$it") }
        val mov = (1..24).map { Item("m$it", "Movie number $it", "", if (it % 2 == 0) "Action" else "Drama", Kind.MOVIE, "http://x.invalid/m$it") }
        val ser = (1..12).map { Item("s$it", "Series $it", "", "Arabic Series", Kind.SERIES, "http://x.invalid/s$it") }
        return Catalog(live, mov, ser)
    }

    private fun screen(name: String, content: @androidx.compose.runtime.Composable (AppState, Catalog) -> Unit) {
        rule.setContent {
            val ctx = androidx.compose.ui.platform.LocalContext.current
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            val st = androidx.compose.runtime.remember { AppState(ctx.applicationContext, scope) }
            androidx.compose.runtime.CompositionLocalProvider(LocalLang provides "العربية") {
                androidx.compose.foundation.layout.Box(
                    androidx.compose.ui.Modifier.fillMaxSize().background(FennecBg).systemBarsPadding().padding(8.dp)
                ) { content(st, fakeCatalog()) }
            }
        }
        rule.waitForIdle()
        shot(name)
    }

    @Test fun live_screen_layout() = screen("10_live") { st, c -> LiveFennec(st, c) }
    @Test fun movies_screen_layout() = screen("11_movies") { st, c -> MediaFennec(st, c, Kind.MOVIE) }

    private fun demo() { start(); rule.onNodeWithTag("z_demo").performClick(); rule.waitForIdle(); rule.onNodeWithTag("t_live").assertExists() }

    @Test fun demo_home() { demo(); shot("20_demo_home") }
    @Test fun demo_live() {
        demo()
        rule.onNodeWithTag("t_live").performClick(); rule.waitForIdle()
        rule.onNodeWithText("beIN SPORTS 2 HD").performClick(); rule.waitForIdle()
        shot("21_demo_live")
    }
    @Test fun demo_movies() {
        demo()
        rule.onNodeWithTag("t_movies").performClick(); rule.waitForIdle()
        rule.onNodeWithTag("hero_play").assertExists()
        shot("22_demo_movies")
    }
    @Test fun demo_series() {
        demo()
        rule.onNodeWithTag("t_series").performClick(); rule.waitForIdle()
        shot("23_demo_series")
    }
    @Test fun demo_settings() {
        demo()
        rule.onNodeWithTag("t_settings").performClick(); rule.waitForIdle()
        shot("24_demo_settings")
    }

    @Test fun login_xtream_layout_and_validation() {
        start()
        rule.onNodeWithTag("z_xtream").performClick(); rule.waitForIdle()
        for (t in listOf("f_name", "f_url", "f_port", "f_user", "f_pass", "btn_add", "btn_test", "btn_cancel", "tab_qr")) rule.onNodeWithTag(t).assertExists()
        rule.onNodeWithTag("btn_add").performClick(); rule.waitForIdle()
        rule.onNodeWithTag("f_url").assertExists()
        shot("30_xtream_validation")
    }

    @Test fun login_m3u_layout() {
        start()
        rule.onNodeWithTag("z_m3u").performClick(); rule.waitForIdle()
        for (t in listOf("f_name", "f_url", "f_epg", "btn_file", "btn_test", "btn_add")) rule.onNodeWithTag(t).assertExists()
        shot("31_m3u_layout")
    }

    @Test fun login_qr_tab() {
        start()
        rule.onNodeWithTag("z_m3u").performClick(); rule.waitForIdle()
        rule.onNodeWithTag("tab_qr").performClick(); rule.waitForIdle()
        shot("32_qr_tab")
    }

    @Test fun playlist_manager() {
        start()
        rule.onNodeWithTag("z_m3u").performClick(); rule.waitForIdle()
        rule.onNodeWithTag("f_name").performClick(); rule.waitForIdle()
        rule.onNodeWithTag("f_edit").performTextInput("Test One")
        rule.onNodeWithTag("editor_next").performClick(); rule.waitForIdle()
        rule.onNodeWithTag("f_edit").performTextInput("http://example.invalid/a.m3u")
        rule.onNodeWithTag("editor_next").performClick(); rule.waitForIdle()
        rule.onNodeWithTag("editor_next").performClick(); rule.waitForIdle()
        rule.onNodeWithTag("btn_add").performClick(); rule.waitForIdle()
        rule.onNodeWithTag("t_playlists").performClick(); rule.waitForIdle()
        rule.onNodeWithTag("pl_card_0").assertExists()
        rule.onNodeWithTag("pl_active_0").assertExists()
        shot("33_manager")
        rule.onNodeWithTag("pl_edit_0").performClick(); rule.waitForIdle()
        rule.onNodeWithTag("f_url").assertExists()
        shot("34_edit")
        rule.onNodeWithTag("btn_cancel").performClick(); rule.waitForIdle()
        rule.onNodeWithTag("pl_del_0").performClick(); rule.waitForIdle()
        rule.onNodeWithTag("pl_del_ok").performClick(); rule.waitForIdle()
    }
}
