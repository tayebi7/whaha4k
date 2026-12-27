package com.waha4k.app

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Accent, secondary = Gold, background = Bg,
                    surface = Panel, onBackground = White, onSurface = White, onPrimary = Bg
                )
            ) { WahaApp() }
        }
    }
}

@Composable
fun WahaApp() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val st = remember { AppState(ctx.applicationContext, scope) }
    LaunchedEffect(Unit) { st.start() }
    BackHandler(enabled = st.canBack()) { st.back() }
    val rtl = st.lang == "العربية"
    CompositionLocalProvider(
        LocalLang provides st.lang,
        LocalLayoutDirection provides (if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr)
    ) {
        val bgBrush = Brush.verticalGradient(listOf(Color(0xFF0A1D35), Bg))
        Box(Modifier.fillMaxSize()) {
        if (st.page == Page.PLAYER) {
            Box(Modifier.fillMaxSize().background(Bg)) { PlayerScreen(st) }
        } else if (st.page == Page.WELCOME) {
            Box(Modifier.fillMaxSize().background(Bg)) { WelcomeScreen(st) }
        } else if (st.page == Page.LOGIN) {
            Box(Modifier.fillMaxSize().background(PlBg).systemBarsPadding().padding(horizontal = 12.dp)) {
                AddPlaylistScreen(st)
            }
        } else {
            val own = st.page in listOf(Page.HOME, Page.LIVE, Page.MOVIES, Page.SERIES)
            Column(Modifier.fillMaxSize().background(if (st.page == Page.HOME) HomeBg else FennecBg).systemBarsPadding().padding(8.dp)) {
                if (!own) Header(st)
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when (st.page) {
                        Page.HOME -> HomeTiles(st) { (ctx as? Activity)?.finish() }
                        Page.LIVE -> NeedCatalog(st) { LiveFennec(st, it) }
                        Page.MOVIES -> NeedCatalog(st) { MediaFennec(st, it, Kind.MOVIE) }
                        Page.SERIES -> NeedCatalog(st) { MediaFennec(st, it, Kind.SERIES) }
                        Page.FAVORITES -> FavoritesScreen(st)
                        Page.SEARCH -> SearchScreen(st)
                        Page.SETTINGS -> SettingsScreen(st)
                        Page.EPG -> EpgScreen(st)
                        Page.DETAILS -> DetailsScreen(st)
                        Page.LANGUAGE -> LanguageScreen(st)
                        Page.PLAYLISTS -> PlaylistsScreen(st)
                        Page.ACCOUNT -> AccountScreen(st)
                        else -> {}
                    }
                }
            }
        }
        SyncPanel(st, Modifier.align(Alignment.BottomEnd).systemBarsPadding().padding(12.dp))
        }
    }
}
