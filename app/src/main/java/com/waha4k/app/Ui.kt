package com.waha4k.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val Bg = Color(0xFF071426)
val Panel = Color(0xFF10243D)
val Panel2 = Color(0xFF17466C)
val Accent = Color(0xFF21B8FF)
val Gold = Color(0xFFFFC44D)
val Muted = Color(0xFF9EB2C9)
val White = Color(0xFFF5F8FC)

// ---------- small helpers ----------

@Composable
fun SectionTitle(title: String) {
    // the page title is shown in the header
}

@Composable
fun Modifier.tv(onClick: () -> Unit, base: Color, shape: RoundedCornerShape): Modifier {
    var focus by remember { mutableStateOf(false) }
    return this.background(if (focus) Panel2 else base, shape)
        .border(if (focus) 2.dp else 0.dp, if (focus) Gold else Color.Transparent, shape)
        .onFocusChanged { focus = it.isFocused }
        .clip(shape)
        .clickable { onClick() }
}

@Composable
fun Logo(item: Item, size: Int, icon: ImageVector) {
    Box(Modifier.size(size.dp).clip(RoundedCornerShape(8.dp)).background(Panel2), contentAlignment = Alignment.Center) {
        if (item.logo.startsWith("http")) {
            AsyncImage(model = item.logo, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
        } else {
            Icon(icon, null, tint = Muted)
        }
    }
}

fun kindIcon(k: Kind): ImageVector = when (k) {
    Kind.LIVE -> Icons.Default.Tv
    Kind.MOVIE -> Icons.Default.Movie
    Kind.SERIES -> Icons.Default.VideoLibrary
}

@Composable
fun Centered(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center, content = content)
}

fun fmtTime(ts: Long): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ts * 1000))

// ---------- chrome ----------

fun navIcon(p: Page): ImageVector = when (p) {
    Page.HOME -> Icons.Default.Home
    Page.LIVE -> Icons.Default.Tv
    Page.MOVIES -> Icons.Default.Movie
    Page.SERIES -> Icons.Default.VideoLibrary
    Page.FAVORITES -> Icons.Default.Favorite
    Page.SEARCH -> Icons.Default.Search
    else -> Icons.Default.Settings
}

fun pageKey(p: Page): String = p.name.lowercase()

@Composable
fun Header(st: AppState) {
    val title = when (st.page) {
        Page.LOGIN -> T("add_playlist")
        Page.DETAILS -> st.detail?.name ?: ""
        Page.LANGUAGE -> T("choose_language")
        else -> T(pageKey(st.page))
    }
    Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        if (st.canBack()) {
            IconButton(onClick = { st.back() }) { Icon(Icons.Default.ArrowBack, null, tint = White) }
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val a = st.active
            Text(if (a != null) a.name else T("tagline"), color = Muted, fontSize = 10.sp, maxLines = 1)
        }
        IconButton(onClick = { st.go(Page.SEARCH) }) { Icon(Icons.Default.Search, null, tint = Accent) }
        IconButton(onClick = { st.go(Page.LANGUAGE) }) { Icon(Icons.Default.Language, null, tint = Accent) }
        Text("4K", color = Gold, fontWeight = FontWeight.Black, fontSize = 20.sp, modifier = Modifier.padding(horizontal = 8.dp))
    }
}

@Composable
fun SideNav(st: AppState) {
    Column(
        Modifier.width(140.dp).fillMaxHeight().background(Panel, RoundedCornerShape(20.dp))
            .verticalScroll(rememberScrollState()).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(painterResource(R.drawable.ic_logo), null, Modifier.size(44.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("whaha", color = White, fontSize = 18.sp, fontWeight = FontWeight.Black)
            Text("4K", color = Gold, fontSize = 21.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.height(8.dp))
        listOf(Page.HOME, Page.LIVE, Page.MOVIES, Page.SERIES, Page.FAVORITES, Page.SETTINGS).forEach { p ->
            val cur = p == st.page
            Row(
                Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    .tv({ st.root(p) }, if (cur) Panel2 else Color.Transparent, RoundedCornerShape(12.dp)).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(navIcon(p), null, tint = if (cur) Gold else Muted, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(T(pageKey(p)), color = if (cur) White else Muted, fontSize = 12.sp, maxLines = 1,
                    fontWeight = if (cur) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

// ---------- home ----------

@Composable
fun FeatureTile(title: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.tv(onClick, Panel, RoundedCornerShape(16.dp)).padding(12.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Gold, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(9.dp))
            Text(title, color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1)
        }
    }
}

@Composable
fun SmallTile(title: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier.tv(onClick, Panel, RoundedCornerShape(14.dp)).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Accent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(title, color = White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun HomeScreen(st: AppState, exit: () -> Unit) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            Modifier.fillMaxWidth().weight(1f)
                .background(Brush.horizontalGradient(listOf(Color(0xFF123B61), Color(0xFF0B1A2D))), RoundedCornerShape(22.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("WELCOME TO", color = Accent, fontSize = 11.sp, letterSpacing = 3.sp)
                Text("whaha4k", color = White, fontSize = 34.sp, fontWeight = FontWeight.Black)
                Text(T("tagline"), color = Muted, fontSize = 13.sp)
                if (st.loading) {
                    Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(T("loading"), color = Accent, fontSize = 12.sp)
                    }
                }
                val e = st.error
                if (e != null) Text(T("error_title") + ": " + e, color = Color(0xFFFF6B6B), fontSize = 11.sp, maxLines = 2)
                Spacer(Modifier.height(10.dp))
                Button(onClick = { st.go(Page.LIVE) }, colors = ButtonDefaults.buttonColors(containerColor = Gold)) {
                    Icon(Icons.Default.PlayArrow, null, tint = Bg)
                    Spacer(Modifier.width(6.dp))
                    Text(T("live"), color = Bg, fontWeight = FontWeight.Bold)
                }
            }
            Image(
                painterResource(R.drawable.hero_logo), null,
                Modifier.fillMaxHeight().weight(1f).clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Fit
            )
        }
        Row(Modifier.fillMaxWidth().height(70.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureTile(T("live"), Icons.Default.Tv, Modifier.weight(1f).fillMaxHeight()) { st.go(Page.LIVE) }
            FeatureTile(T("movies"), Icons.Default.Movie, Modifier.weight(1f).fillMaxHeight()) { st.go(Page.MOVIES) }
            FeatureTile(T("series"), Icons.Default.VideoLibrary, Modifier.weight(1f).fillMaxHeight()) { st.go(Page.SERIES) }
        }
        Row(Modifier.fillMaxWidth().height(44.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SmallTile(T("account"), Icons.Default.AccountCircle, Modifier.weight(1f).fillMaxHeight()) { st.go(Page.ACCOUNT) }
            SmallTile(T("playlists"), Icons.Default.PlaylistPlay, Modifier.weight(1f).fillMaxHeight()) { st.go(Page.PLAYLISTS) }
            SmallTile(T("reload"), Icons.Default.Refresh, Modifier.weight(1f).fillMaxHeight()) { st.reload() }
            SmallTile(T("exit"), Icons.Default.PowerSettingsNew, Modifier.weight(1f).fillMaxHeight()) { exit() }
        }
    }
}

// ---------- browse ----------

@Composable
fun NeedCatalog(st: AppState, content: @Composable (Catalog) -> Unit) {
    val c = st.catalog
    val e = st.error
    if (c != null) {
        content(c)
    } else if (st.loading) {
        Centered {
            CircularProgressIndicator()
            Spacer(Modifier.height(12.dp))
            Text(T("loading"), color = Muted)
        }
    } else if (e != null) {
        Centered {
            Text(T("error_title"), color = White, fontWeight = FontWeight.Bold)
            Text(e, color = Color(0xFFFF6B6B), fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            Button(onClick = { st.reload() }) { Text(T("retry")) }
        }
    } else {
        Centered {
            Text(T("no_playlist"), color = Muted)
            Spacer(Modifier.height(12.dp))
            Button(onClick = { st.go(Page.LOGIN) }) { Text(T("add_playlist")) }
        }
    }
}

@Composable
fun CategoryPanel(cats: List<String>, sel: String, wide: Boolean, modifier: Modifier, onSel: (String) -> Unit) {
    if (wide) {
        Column(modifier.background(Panel, RoundedCornerShape(16.dp)).padding(8.dp)) {
            Text(T("categories"), color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(6.dp))
            LazyColumn {
                items(cats) { c ->
                    Text(
                        if (c == "*") T("all") else c,
                        color = if (c == sel) Accent else White, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { onSel(c) }.padding(10.dp)
                    )
                }
            }
        }
    } else {
        Row(modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (c in cats) {
                FilterChip(selected = c == sel, onClick = { onSel(c) }, label = { Text(if (c == "*") T("all") else c, maxLines = 1) })
            }
        }
    }
}

@Composable
fun ChannelRow(st: AppState, item: Item, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .background(if (selected) Accent.copy(alpha = 0.16f) else Panel2)
            .clickable { onClick() }.padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Logo(item, 40, kindIcon(item.kind))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(item.name, color = White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(item.cat, color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (item.kind == Kind.LIVE && st.active?.type == "xtream") {
            IconButton(onClick = { st.epgItem = item; st.go(Page.EPG) }) { Icon(Icons.Default.CalendarMonth, null, tint = Muted) }
        }
        IconButton(onClick = { st.toggleFav(item) }) {
            Icon(Icons.Default.Favorite, null, tint = if (item.id in st.favorites) Color(0xFFFF4D8D) else Muted)
        }
    }
}

@Composable
fun Poster(st: AppState, item: Item) {
    Column(Modifier.clickable { st.open(item) }) {
        Box(Modifier.fillMaxWidth().aspectRatio(0.68f).clip(RoundedCornerShape(14.dp)).background(Panel2), contentAlignment = Alignment.Center) {
            if (item.logo.startsWith("http")) {
                AsyncImage(model = item.logo, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Icon(kindIcon(item.kind), null, tint = Muted, modifier = Modifier.size(36.dp))
            }
            IconButton(onClick = { st.toggleFav(item) }, modifier = Modifier.align(Alignment.TopEnd)) {
                Icon(Icons.Default.Favorite, null, tint = if (item.id in st.favorites) Color(0xFFFF4D8D) else Color(0xCCFFFFFF))
            }
        }
        Text(item.name, color = White, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
fun BrowseScreen(st: AppState, kind: Kind, wide: Boolean) {
    NeedCatalog(st) { cat ->
        val list0 = when (kind) {
            Kind.LIVE -> cat.live
            Kind.MOVIE -> cat.movies
            Kind.SERIES -> cat.series
        }
        val cats = remember(list0) { listOf("*") + list0.map { it.cat }.distinct() }
        var sel by remember(kind) { mutableStateOf("*") }
        val shown = remember(list0, sel) { if (sel == "*") list0 else list0.filter { it.cat == sel } }
        var preview by remember(kind) { mutableStateOf<Item?>(null) }

        if (list0.isEmpty()) {
            Centered { Text(T("empty"), color = Muted) }
        } else if (wide) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CategoryPanel(cats, sel, true, Modifier.weight(0.8f).fillMaxHeight()) { sel = it }
                if (kind == Kind.LIVE) {
                    LazyColumn(Modifier.weight(1.2f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(shown) { it2 ->
                            ChannelRow(st, it2, preview?.id == it2.id) {
                                if (preview?.id == it2.id) st.open(it2) else preview = it2
                            }
                        }
                    }
                    PreviewPanel(st, preview, Modifier.weight(1.4f).fillMaxHeight())
                } else {
                    LazyVerticalGrid(GridCells.Adaptive(130.dp), Modifier.weight(3f).fillMaxHeight(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(shown) { Poster(st, it) }
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxSize().padding(12.dp)) {
                CategoryPanel(cats, sel, false, Modifier.fillMaxWidth()) { sel = it }
                Spacer(Modifier.height(10.dp))
                if (kind == Kind.LIVE) {
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(shown) { it2 -> ChannelRow(st, it2, false) { st.open(it2) } }
                    }
                } else {
                    LazyVerticalGrid(GridCells.Adaptive(105.dp), Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(shown) { Poster(st, it) }
                    }
                }
            }
        }
    }
}

@Composable
fun PreviewPanel(st: AppState, item: Item?, modifier: Modifier) {
    Column(modifier.background(Panel, RoundedCornerShape(16.dp)).padding(10.dp)) {
        if (item == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(T("preview_hint"), color = Muted, fontSize = 13.sp)
            }
        } else {
            var ext by remember(item.id) { mutableStateOf(st.ext) }
            Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(12.dp)).background(Color.Black)) {
                VideoSurface(item.playUrl(ext), Modifier.fillMaxSize(), false) {
                    if (item.needsExt && ext == "m3u8") ext = "ts"
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(item.name, color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1)
            val progs by produceState<List<Prog>>(emptyList(), item.id) {
                val p = st.active
                value = if (p != null && p.type == "xtream" && item.epgId.isNotEmpty()) {
                    try { Repo.epg(p, item.epgId) } catch (e: Exception) { emptyList() }
                } else emptyList()
            }
            if (progs.isNotEmpty()) {
                Text(T("now") + "  " + fmtTime(progs[0].start) + "  " + progs[0].title, color = Accent, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (progs.size > 1) Text(T("next") + "  " + fmtTime(progs[1].start) + "  " + progs[1].title, color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Button(onClick = { st.open(item) }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                Icon(Icons.Default.Fullscreen, null)
                Spacer(Modifier.width(6.dp))
                Text(T("live"))
            }
        }
    }
}

// ---------- favorites / search ----------

@Composable
fun ItemList(st: AppState, list: List<Item>) {
    if (list.isEmpty()) {
        Centered { Text(T("empty"), color = Muted) }
    } else {
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(list) { it2 -> ChannelRow(st, it2, false) { st.open(it2) } }
        }
    }
}

@Composable
fun FavoritesScreen(st: AppState) {
    NeedCatalog(st) { cat ->
        val list = remember(cat, st.favorites) {
            (cat.live + cat.movies + cat.series).filter { it.id in st.favorites }
        }
        Column(Modifier.fillMaxSize().padding(2.dp)) {
            SectionTitle(T("favorites"))
            if (list.isEmpty()) Centered { Text(T("favs_empty"), color = Muted) } else ItemList(st, list)
        }
    }
}

@Composable
fun SearchScreen(st: AppState) {
    NeedCatalog(st) { cat ->
        val q = st.query
        val results = remember(cat, q) {
            if (q.length < 2) emptyList<Item>()
            else (cat.live.asSequence() + cat.movies.asSequence() + cat.series.asSequence())
                .filter { it.name.contains(q, ignoreCase = true) }.take(200).toList()
        }
        Column(Modifier.fillMaxSize().padding(2.dp)) {
            SectionTitle(T("search"))
            OutlinedTextField(
                value = q, onValueChange = { st.query = it }, singleLine = true,
                modifier = Modifier.fillMaxWidth(), label = { Text(T("search_hint")) },
                leadingIcon = { Icon(Icons.Default.Search, null) }
            )
            Spacer(Modifier.height(10.dp))
            ItemList(st, results)
        }
    }
}

// ---------- details / epg ----------

@Composable
fun DetailsScreen(st: AppState) {
    val show = st.detail
    val p = st.active
    if (show == null || p == null) {
        return
    }
    val state by produceState<List<Episode>?>(null, show.id) {
        value = try { Repo.episodes(p, show.url) } catch (e: Exception) { emptyList() }
    }
    Column(Modifier.fillMaxSize().padding(2.dp)) {
        SectionTitle(show.name)
        val eps = state
        if (eps == null) {
            Centered { CircularProgressIndicator() }
        } else if (eps.isEmpty()) {
            Centered { Text(T("empty"), color = Muted) }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                var last = -1
                for (e in eps) {
                    if (e.season != last) {
                        last = e.season
                        val s = e.season
                        item { Text(T("season") + " " + s, color = Accent, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp)) }
                    }
                    item {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Panel2)
                                .clickable { st.playEpisode(e) }.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.PlayCircle, null, tint = Accent)
                            Spacer(Modifier.width(10.dp))
                            Text(e.title, color = White, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EpgScreen(st: AppState) {
    val item = st.epgItem
    val p = st.active
    if (item == null || p == null) {
        return
    }
    val state by produceState<List<Prog>?>(null, item.id) {
        value = try { Repo.epg(p, item.epgId) } catch (e: Exception) { emptyList() }
    }
    Column(Modifier.fillMaxSize().padding(2.dp)) {
        SectionTitle(T("epg"))
        Text(item.name, color = Accent, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        val progs = state
        if (progs == null) {
            Centered { CircularProgressIndicator() }
        } else if (progs.isEmpty()) {
            Centered { Text(T("no_epg"), color = Muted) }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(progs) { pr ->
                    Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(fmtTime(pr.start) + " - " + fmtTime(pr.end), color = Accent, fontSize = 12.sp, modifier = Modifier.width(110.dp))
                        Text(pr.title, color = White, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

// ---------- settings & friends ----------

@Composable
fun SettingsRow(title: String, value: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(14.dp)).background(Panel)
            .clickable { onClick() }.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Accent)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = White, fontWeight = FontWeight.SemiBold)
            if (value.isNotEmpty()) Text(value, color = Muted, fontSize = 12.sp)
        }
        Icon(Icons.Default.ChevronRight, null, tint = Muted)
    }
}

@Composable
fun SettingsScreen(st: AppState) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(2.dp)) {
        SectionTitle(T("settings"))
        SettingsRow(T("language"), st.lang, Icons.Default.Language) { st.go(Page.LANGUAGE) }
        SettingsRow(T("stream_format"), st.ext.uppercase(), Icons.Default.PlayCircle) {
            st.changeExt(if (st.ext == "m3u8") "ts" else "m3u8")
        }
        SettingsRow(T("playlists"), st.active?.name ?: "", Icons.Default.PlaylistPlay) { st.go(Page.PLAYLISTS) }
        SettingsRow(T("account"), "", Icons.Default.AccountCircle) { st.go(Page.ACCOUNT) }
        SettingsRow(T("reload"), "", Icons.Default.Refresh) { st.reload(); st.root(Page.HOME) }
        SettingsRow(T("clear_favs"), "", Icons.Default.Delete) { st.clearFavs() }
        SettingsRow(T("about"), "Waha 4K  " + T("version") + " 1.0.0", Icons.Default.Info) {}
    }
}

@Composable
fun LanguageScreen(st: AppState) {
    Column(Modifier.fillMaxSize().padding(2.dp)) {
        SectionTitle(T("choose_language"))
        listOf("العربية", "English", "Français").forEach { l ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(14.dp)).background(Panel)
                    .clickable { st.changeLang(l); st.back() }.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(l, color = White, modifier = Modifier.weight(1f))
                if (l == st.lang) Icon(Icons.Default.CheckCircle, null, tint = Accent)
            }
        }
    }
}

@Composable
fun PlaylistsScreen(st: AppState) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(2.dp)) {
        SectionTitle(T("playlists"))
        for (p in st.playlists) {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(14.dp)).background(Panel)
                    .clickable { st.setActive(p.id); st.root(Page.HOME) }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(if (p.id == st.active?.id) Icons.Default.CheckCircle else Icons.Default.PlaylistPlay, null, tint = Accent)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(p.name, color = White, fontWeight = FontWeight.SemiBold)
                    Text(p.type.uppercase() + "  " + p.server, color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = { st.deletePlaylist(p.id) }) { Icon(Icons.Default.Delete, null, tint = Color(0xFFFF6B6B)) }
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = { st.go(Page.LOGIN) }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(6.dp))
            Text(T("add_playlist"))
        }
    }
}

@Composable
fun AccountScreen(st: AppState) {
    val p = st.active
    if (p == null) {
        Centered { Text(T("no_playlist"), color = Muted) }
        return
    }
    val info by produceState<List<Pair<String, String>>>(emptyList(), p.id) {
        value = if (p.type == "xtream") {
            try { Repo.account(p) } catch (e: Exception) { emptyList() }
        } else emptyList()
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(2.dp)) {
        SectionTitle(T("account"))
        val rows = ArrayList<Pair<String, String>>()
        rows.add(Pair(T("name"), p.name))
        rows.add(Pair(T("type"), p.type.uppercase()))
        rows.add(Pair(T("server"), p.server))
        if (p.type == "xtream") rows.add(Pair(T("username"), p.user))
        for (i in info) rows.add(Pair(T(i.first), i.second))
        for (r in rows) {
            Column(Modifier.fillMaxWidth().padding(vertical = 5.dp).background(Panel, RoundedCornerShape(14.dp)).padding(14.dp)) {
                Text(r.first, color = Muted, fontSize = 11.sp)
                Text(r.second, color = White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun LoginScreen(st: AppState) {
    var mode by remember { mutableStateOf("xtream") }
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    val fillAll = T("fill_all")
    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(
            Modifier.weight(0.8f).fillMaxHeight().background(Panel, RoundedCornerShape(18.dp)).padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
        ) {
            Image(painterResource(R.drawable.hero_logo), null, Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)), contentScale = ContentScale.Fit)
            Spacer(Modifier.height(8.dp))
            Text(T("add_playlist"), color = Muted, fontSize = 12.sp)
        }
        Column(
            Modifier.weight(1.3f).fillMaxHeight().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = mode == "xtream", onClick = { mode = "xtream" }, label = { Text(T("xtream")) })
                FilterChip(selected = mode == "m3u", onClick = { mode = "m3u" }, label = { Text("M3U") })
            }
            OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text(T("playlist_name")) })
            OutlinedTextField(
                url, { url = it }, Modifier.fillMaxWidth(), singleLine = true,
                label = { Text(if (mode == "m3u") T("m3u_link") else T("server_url")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
            )
            if (mode == "xtream") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(user, { user = it }, Modifier.weight(1f), singleLine = true, label = { Text(T("username")) })
                    OutlinedTextField(
                        pass, { pass = it }, Modifier.weight(1f), singleLine = true, label = { Text(T("password")) },
                        visualTransformation = PasswordVisualTransformation()
                    )
                }
            }
            if (msg.isNotEmpty()) Text(msg, color = Color(0xFFFF6B6B), fontSize = 12.sp)
            Button(
                onClick = {
                    val ok = url.isNotBlank() && (mode == "m3u" || (user.isNotBlank() && pass.isNotBlank()))
                    if (!ok) {
                        msg = fillAll
                    } else {
                        val id = java.util.UUID.randomUUID().toString().take(8)
                        val nm = if (name.isBlank()) "Waha " + (st.playlists.size + 1) else name.trim()
                        st.addPlaylist(Playlist(id, nm, mode, url.trim(), user.trim(), pass.trim()))
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Gold),
                modifier = Modifier.fillMaxWidth()
            ) { Text(T("save"), color = Bg, fontWeight = FontWeight.Bold) }
        }
    }
}
