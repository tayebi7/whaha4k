package com.waha4k.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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

val Bg = Color(0xFF0A0A1C)
val Panel = Color(0xFF15172E)
val Panel2 = Color(0xFF1F2243)
val Accent = Color(0xFF22D3EE)
val Purple = Color(0xFF8B3DFF)
val Muted = Color(0xFF9AA3BC)
val White = Color(0xFFF4F8FF)

// ---------- small helpers ----------

@Composable
fun SectionTitle(title: String) {
    Text(title, color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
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

@Composable
fun TopBar(st: AppState) {
    Row(Modifier.fillMaxWidth().background(Bg).padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(R.drawable.ic_logo), null, Modifier.size(36.dp))
        Spacer(Modifier.width(10.dp))
        Text("WAHA", color = Accent, fontSize = 21.sp, fontWeight = FontWeight.Black)
        Text(" 4K", color = White, fontSize = 18.sp, fontWeight = FontWeight.Light)
        Spacer(Modifier.weight(1f))
        val a = st.active
        if (a != null) Text(a.name, color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 140.dp))
        IconButton(onClick = { st.go(Page.LANGUAGE) }) { Icon(Icons.Default.Language, null, tint = Accent) }
    }
}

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
fun SideNav(st: AppState) {
    Column(
        Modifier.width(76.dp).fillMaxHeight().background(Panel).padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        listOf(Page.HOME, Page.LIVE, Page.MOVIES, Page.SERIES, Page.FAVORITES, Page.SEARCH, Page.SETTINGS).forEach { p ->
            IconButton(onClick = { st.root(p) }) {
                Icon(navIcon(p), null, tint = if (p == st.page) Accent else Muted, modifier = Modifier.size(26.dp))
            }
        }
    }
}

@Composable
fun BottomNav(st: AppState) {
    NavigationBar(containerColor = Panel) {
        listOf(Page.HOME, Page.LIVE, Page.MOVIES, Page.SERIES, Page.SETTINGS).forEach { p ->
            NavigationBarItem(
                selected = st.page == p,
                onClick = { st.root(p) },
                icon = { Icon(navIcon(p), null) },
                label = { Text(T(pageKey(p)), maxLines = 1, fontSize = 10.sp) }
            )
        }
    }
}

// ---------- home ----------

class Tile(val key: String, val icon: ImageVector, val c1: Color, val c2: Color, val action: () -> Unit)

@Composable
fun HomeScreen(st: AppState, wide: Boolean, exit: () -> Unit) {
    val tiles = listOf(
        Tile("live", Icons.Default.LiveTv, Color(0xFF0EA5C6), Color(0xFF2563EB)) { st.go(Page.LIVE) },
        Tile("movies", Icons.Default.Movie, Color(0xFF6D28D9), Color(0xFF8B3DFF)) { st.go(Page.MOVIES) },
        Tile("series", Icons.Default.VideoLibrary, Color(0xFFDB2777), Color(0xFF8B3DFF)) { st.go(Page.SERIES) },
        Tile("account", Icons.Default.AccountCircle, Color(0xFF2563EB), Color(0xFF4F46E5)) { st.go(Page.ACCOUNT) },
        Tile("playlists", Icons.Default.PlaylistPlay, Color(0xFF0891B2), Color(0xFF0E7490)) { st.go(Page.PLAYLISTS) },
        Tile("settings", Icons.Default.Settings, Color(0xFF475569), Color(0xFF334155)) { st.go(Page.SETTINGS) },
        Tile("reload", Icons.Default.Refresh, Color(0xFF16A34A), Color(0xFF0F766E)) { st.reload() },
        Tile("exit", Icons.Default.PowerSettingsNew, Color(0xFFDC2626), Color(0xFF9F1239)) { exit() }
    )
    val cols = if (wide) 4 else 2
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text(T("tagline"), color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(4.dp))
        if (st.loading) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text(T("loading"), color = Accent, fontSize = 12.sp)
            }
        }
        val e = st.error
        if (e != null) Text(T("error_title") + ": " + e, color = Color(0xFFFF6B6B), fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        for (row in tiles.chunked(cols)) {
            Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (t in row) {
                    Column(
                        Modifier.weight(1f).height(if (wide) 120.dp else 110.dp).clip(RoundedCornerShape(20.dp))
                            .background(Brush.linearGradient(listOf(t.c1, t.c2)))
                            .clickable { t.action() }.padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(t.icon, null, tint = Color.White, modifier = Modifier.size(32.dp))
                        Text(T(t.key), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
                for (i in row.size until cols) Spacer(Modifier.weight(1f))
            }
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
            Row(Modifier.fillMaxSize().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
        Column(Modifier.fillMaxSize().padding(16.dp)) {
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
        Column(Modifier.fillMaxSize().padding(16.dp)) {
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
    Column(Modifier.fillMaxSize().padding(16.dp)) {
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
    Column(Modifier.fillMaxSize().padding(16.dp)) {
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
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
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
    Column(Modifier.fillMaxSize().padding(16.dp)) {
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
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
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
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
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
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Image(painterResource(R.drawable.ic_logo), null, Modifier.size(96.dp))
        Text("WAHA 4K", color = Accent, fontSize = 26.sp, fontWeight = FontWeight.Black)
        Text(T("add_playlist"), color = Muted)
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
            OutlinedTextField(user, { user = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text(T("username")) })
            OutlinedTextField(
                pass, { pass = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text(T("password")) },
                visualTransformation = PasswordVisualTransformation()
            )
        }
        if (msg.isNotEmpty()) Text(msg, color = Color(0xFFFF6B6B), fontSize = 12.sp)
        val fillAll = T("fill_all")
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
            modifier = Modifier.fillMaxWidth()
        ) { Text(T("save")) }
        if (st.playlists.isNotEmpty()) TextButton(onClick = { st.back() }) { Text(T("home")) }
    }
}
