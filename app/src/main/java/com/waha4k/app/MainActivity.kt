package com.waha4k.app

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Accent, secondary = Purple, background = Bg,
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
    val wide = LocalConfiguration.current.screenWidthDp >= 800
    BackHandler(enabled = st.canBack()) { st.back() }
    val rtl = st.lang == "العربية"
    CompositionLocalProvider(
        LocalLang provides st.lang,
        LocalLayoutDirection provides (if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr)
    ) {
        if (st.page == Page.PLAYER) {
            Box(Modifier.fillMaxSize().background(Bg)) { PlayerScreen(st) }
        } else {
            val showNav = st.page in listOf(Page.HOME, Page.LIVE, Page.MOVIES, Page.SERIES, Page.FAVORITES, Page.SEARCH, Page.SETTINGS)
            Column(Modifier.fillMaxSize().background(Bg).systemBarsPadding()) {
                TopBar(st)
                Row(Modifier.weight(1f)) {
                    if (wide && showNav) SideNav(st)
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        when (st.page) {
                            Page.HOME -> HomeScreen(st, wide) { (ctx as? Activity)?.finish() }
                            Page.LIVE -> BrowseScreen(st, Kind.LIVE, wide)
                            Page.MOVIES -> BrowseScreen(st, Kind.MOVIE, wide)
                            Page.SERIES -> BrowseScreen(st, Kind.SERIES, wide)
                            Page.FAVORITES -> FavoritesScreen(st)
                            Page.SEARCH -> SearchScreen(st)
                            Page.SETTINGS -> SettingsScreen(st)
                            Page.LOGIN -> LoginScreen(st)
                            Page.EPG -> EpgScreen(st)
                            Page.DETAILS -> DetailsScreen(st)
                            Page.LANGUAGE -> LanguageScreen(st)
                            Page.PLAYLISTS -> PlaylistsScreen(st)
                            Page.ACCOUNT -> AccountScreen(st)
                            Page.PLAYER -> {}
                        }
                    }
                }
                if (!wide && showNav) BottomNav(st)
            }
        }
    }
}
