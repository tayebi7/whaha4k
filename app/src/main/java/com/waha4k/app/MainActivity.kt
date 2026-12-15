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
        if (st.page == Page.PLAYER) {
            Box(Modifier.fillMaxSize().background(Bg)) { PlayerScreen(st) }
        } else {
            Row(
                Modifier.fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF0A1D35), Bg)))
                    .systemBarsPadding().padding(10.dp)
            ) {
                SideNav(st)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    Header(st)
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        when (st.page) {
                            Page.HOME -> HomeScreen(st) { (ctx as? Activity)?.finish() }
                            Page.LIVE -> BrowseScreen(st, Kind.LIVE, true)
                            Page.MOVIES -> BrowseScreen(st, Kind.MOVIE, true)
                            Page.SERIES -> BrowseScreen(st, Kind.SERIES, true)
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
            }
        }
    }
}
