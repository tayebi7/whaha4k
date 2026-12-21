package com.waha4k.app

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

// ---------- side navigation (TiviGlass style) ----------

@Composable
fun NavRow(label: String, icon: ImageVector, current: Boolean, tint: Color, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp)
            .tv(onClick, if (current) Panel2 else Color.Transparent, RoundedCornerShape(12.dp)).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (current) Gold else tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(label, color = if (current) White else Muted, fontSize = 12.sp, maxLines = 1,
            fontWeight = if (current) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
fun SideNav(st: AppState, exit: () -> Unit) {
    Column(
        Modifier.width(158.dp).fillMaxHeight().background(Panel, RoundedCornerShape(20.dp)).padding(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(4.dp)) {
            Image(painterResource(R.drawable.ic_logo), null, Modifier.size(34.dp))
            Spacer(Modifier.width(6.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("whaha", color = White, fontSize = 15.sp, fontWeight = FontWeight.Black)
                    Text("4K", color = Gold, fontSize = 17.sp, fontWeight = FontWeight.Black)
                }
                Text("IPTV PLAYER", color = Muted, fontSize = 7.sp, letterSpacing = 1.sp)
            }
        }
        Spacer(Modifier.height(4.dp))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            listOf(Page.SEARCH, Page.HOME, Page.LIVE, Page.MOVIES, Page.SERIES, Page.FAVORITES, Page.PLAYLISTS, Page.ACCOUNT, Page.SETTINGS)
                .forEach { p -> NavRow(T(pageKey(p)), navIcon(p), p == st.page, Muted) { st.root(p) } }
            NavRow(T("reload"), Icons.Default.Refresh, false, Muted) { st.reload(); st.root(Page.HOME) }
        }
        NavRow(T("exit"), Icons.Default.PowerSettingsNew, false, Color(0xFFFF7A59)) { exit() }
    }
}

// ---------- welcome (login chooser) ----------

@Composable
fun WelcomeButton(icon: ImageVector, title: String, sub: String, primary: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).height(54.dp)
            .tv(onClick, if (primary) Color(0xFF1E6FE0) else Panel, RoundedCornerShape(14.dp)).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = White, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(12.dp))
        Box(Modifier.width(1.dp).height(28.dp).background(Muted))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = White, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
            if (sub.isNotEmpty()) Text(sub, color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Default.ChevronRight, null, tint = White)
    }
}

@Composable
fun Modifier.zone(onClick: () -> Unit): Modifier {
    var focus by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)
    return this.border(if (focus) 3.dp else 0.dp, if (focus) Gold else Color.Transparent, shape)
        .onFocusChanged { focus = it.isFocused }
        .clip(shape)
        .clickable { onClick() }
}

@Composable
fun WelcomeScreen(st: AppState) {
    val ctx = LocalContext.current
    val soon = T("soon")
    BoxWithConstraints(Modifier.fillMaxSize().background(Bg)) {
        val iw = 1672f
        val ih = 941f
        val s = maxOf(maxWidth.value / iw, maxHeight.value / ih)
        val ox = (maxWidth.value - iw * s) / 2f
        val oy = (maxHeight.value - ih * s) / 2f
        Image(
            painterResource(R.drawable.welcome_full), null,
            Modifier.fillMaxSize(), contentScale = ContentScale.Crop
        )
        // invisible touch / remote zones over the buttons painted in the artwork.
        // absoluteOffset: the artwork is never mirrored, so the zones must not mirror in RTL either.
        @Composable
        fun Zone(x1: Float, x2: Float, y1: Float, y2: Float, onClick: () -> Unit) {
            Box(
                Modifier.absoluteOffset(x = (ox + x1 * s).dp, y = (oy + y1 * s).dp)
                    .size(width = ((x2 - x1) * s).dp, height = ((y2 - y1) * s).dp)
                    .zone(onClick)
            )
        }
        val needPl = T("no_playlist")
        fun openPage(p: Page) {
            if (st.playlists.isEmpty()) {
                Toast.makeText(ctx, needPl, Toast.LENGTH_SHORT).show()
            } else {
                st.root(p)
            }
        }
        // right column: real, programmed entry buttons
        @Composable
        fun EntryBtn(icon: ImageVector, title: String, sub: String, primary: Boolean, y1: Float, onClick: () -> Unit) {
            val shape = RoundedCornerShape(18.dp)
            val base = if (primary) Color(0xFF1E88FF) else Panel
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    Modifier.absoluteOffset(x = (ox + 992f * s).dp, y = (oy + y1 * s).dp)
                        .size(width = (644f * s).dp, height = (120f * s).dp)
                        .tv(onClick, base, shape)
                        .border(1.dp, Color(0x5521B8FF), shape)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, null, tint = White, modifier = Modifier.size(40.dp))
                    Spacer(Modifier.width(16.dp))
                    Box(Modifier.width(1.dp).fillMaxHeight(0.6f).background(Color(0x66FFFFFF)))
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(title, color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(sub, color = if (primary) Color(0xFFD6ECFF) else Muted, fontSize = 13.sp)
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = White)
                }
            }
        }
        EntryBtn(Icons.Default.Tv, "Xtream Codes API", "Server : Port : Username : Password", true, 275f) {
            st.loginMode = "xtream"; st.go(Page.LOGIN)
        }
        EntryBtn(Icons.Default.Description, "M3U Playlist", "Add your M3U URL", false, 427f) {
            st.loginMode = "m3u"; st.go(Page.LOGIN)
        }
        EntryBtn(Icons.Default.QrCode2, "QR Remote", soon, false, 579f) {
            Toast.makeText(ctx, soon, Toast.LENGTH_SHORT).show()
        }
        // bottom row (horizontal icons) -> content screens
        Zone(58f, 195f, 762f, 882f) { openPage(Page.LIVE) }
        Zone(218f, 355f, 762f, 882f) { openPage(Page.MOVIES) }
        Zone(378f, 515f, 762f, 882f) { openPage(Page.SERIES) }
        Zone(538f, 675f, 762f, 882f) { openPage(Page.FAVORITES) }
        Zone(708f, 890f, 762f, 882f) { openPage(Page.HOME) }
    }
}

// ---------- shared small widgets ----------

@Composable
fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        label, color = if (selected) White else Muted, fontSize = 12.sp, maxLines = 1,
        modifier = Modifier.tv(onClick, if (selected) Panel2 else Panel, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    )
}

@Composable
fun ChipsRow(cats: List<String>, sel: String, onSel: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (c in cats) {
            val label = if (c == "*") T("all") else if (c == "★") "★ " + T("favorites") else c
            Chip(label, c == sel) { onSel(c) }
        }
    }
}

fun nowSec(): Long = System.currentTimeMillis() / 1000

fun progFraction(p: Prog): Float {
    val total = p.end - p.start
    if (total <= 0) return 0f
    return ((nowSec() - p.start).toFloat() / total.toFloat()).coerceIn(0f, 1f)
}

// ---------- home: all content ----------

@Composable
fun RowSection(title: String, onAll: () -> Unit, content: @Composable () -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(
                T("see_all"), color = Accent, fontSize = 12.sp,
                modifier = Modifier.tv(onAll, Color.Transparent, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
        content()
    }
}

@Composable
fun ChannelCard(st: AppState, item: Item) {
    Column(Modifier.width(112.dp).tv({ st.open(item) }, Panel, RoundedCornerShape(12.dp)).padding(6.dp)) {
        Box(Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(8.dp)).background(Panel2), contentAlignment = Alignment.Center) {
            if (item.logo.startsWith("http")) {
                AsyncImage(model = item.logo, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(4.dp))
            } else {
                Icon(Icons.Default.Tv, null, tint = Muted)
            }
        }
        Text(item.name, color = White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
fun HomeScreen(st: AppState, cat: Catalog) {
    val favs = remember(cat, st.favorites) {
        (cat.live + cat.movies + cat.series).filter { it.id in st.favorites }.take(40)
    }
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Row(
                Modifier.fillMaxWidth().height(130.dp)
                    .background(Brush.horizontalGradient(listOf(Color(0xFF123B61), Color(0xFF0B1A2D))), RoundedCornerShape(20.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("WELCOME TO", color = Accent, fontSize = 10.sp, letterSpacing = 3.sp)
                    Text("whaha4k", color = White, fontSize = 30.sp, fontWeight = FontWeight.Black)
                    Text(
                        cat.live.size.toString() + " " + T("live") + "  •  " + cat.movies.size + " " + T("movies") + "  •  " + cat.series.size + " " + T("series"),
                        color = Muted, fontSize = 11.sp, maxLines = 1
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { st.go(Page.LIVE) }, colors = ButtonDefaults.buttonColors(containerColor = Gold),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, null, tint = Bg)
                        Spacer(Modifier.width(4.dp))
                        Text(T("live"), color = Bg, fontWeight = FontWeight.Bold)
                    }
                }
                Image(
                    painterResource(R.drawable.hero_logo), null,
                    Modifier.fillMaxHeight().weight(1f).clip(RoundedCornerShape(14.dp)), contentScale = ContentScale.Fit
                )
            }
        }
        if (cat.live.isNotEmpty()) item {
            RowSection(T("live"), { st.go(Page.LIVE) }) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(cat.live.take(40)) { ChannelCard(st, it) }
                }
            }
        }
        if (cat.movies.isNotEmpty()) item {
            RowSection(T("movies"), { st.go(Page.MOVIES) }) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(cat.movies.take(40)) { Box(Modifier.width(96.dp)) { Poster(st, it) } }
                }
            }
        }
        if (cat.series.isNotEmpty()) item {
            RowSection(T("series"), { st.go(Page.SERIES) }) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(cat.series.take(40)) { Box(Modifier.width(96.dp)) { Poster(st, it) } }
                }
            }
        }
        if (favs.isNotEmpty()) item {
            RowSection(T("favorites"), { st.go(Page.FAVORITES) }) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(favs) { f ->
                        if (f.kind == Kind.LIVE) ChannelCard(st, f) else Box(Modifier.width(96.dp)) { Poster(st, f) }
                    }
                }
            }
        }
    }
}

// ---------- TV: banner + categories + EPG rows ----------

@Composable
fun EpgRow(st: AppState, ch: Item, selected: Boolean, onClick: () -> Unit) {
    LaunchedEffect(ch.id) { st.loadEpg(ch) }
    val progs = st.epgCache[ch.id]
    val now = nowSec()
    val upcoming = progs?.filter { it.end > now }?.take(3) ?: emptyList()
    Row(Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            Modifier.width(190.dp).fillMaxHeight().tv(onClick, if (selected) Panel2 else Panel, RoundedCornerShape(10.dp)).padding(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Logo(ch, 34, Icons.Default.Tv)
            Spacer(Modifier.width(8.dp))
            Text(ch.name, color = White, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Icon(
                Icons.Default.Favorite, null,
                tint = if (ch.id in st.favorites) Color(0xFFFF4D8D) else Muted,
                modifier = Modifier.size(18.dp).clickable { st.toggleFav(ch) }
            )
        }
        if (upcoming.isEmpty()) {
            Box(
                Modifier.weight(1f).fillMaxHeight().tv(onClick, Panel, RoundedCornerShape(10.dp)).padding(horizontal = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(ch.cat, color = Muted, fontSize = 11.sp, maxLines = 1)
            }
        } else {
            upcoming.forEachIndexed { i, pr ->
                Column(
                    Modifier.weight(if (i == 0) 1.6f else 1f).fillMaxHeight()
                        .tv(onClick, Panel, RoundedCornerShape(10.dp)).padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(pr.title, color = White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (i == 0) {
                        LinearProgressIndicator(progress = { progFraction(pr) }, modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(3.dp))
                    } else {
                        Text(fmtTime(pr.start), color = Muted, fontSize = 9.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun LiveScreen(st: AppState, cat: Catalog) {
    val all = cat.live
    val cats = remember(all) { listOf("★", "*") + all.map { it.cat }.distinct() }
    var sel by remember { mutableStateOf("*") }
    var chosen by remember { mutableStateOf<Item?>(null) }
    val shown = remember(all, sel, st.favorites) {
        when (sel) {
            "*" -> all
            "★" -> all.filter { it.id in st.favorites }
            else -> all.filter { it.cat == sel }
        }
    }
    Column(Modifier.fillMaxSize()) {
        // banner with live preview
        Row(
            Modifier.fillMaxWidth().height(104.dp).background(Panel, RoundedCornerShape(16.dp)).padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val c = chosen
            if (c == null) {
                Text(T("tv_hint"), color = Muted, fontSize = 13.sp, modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
                Box(Modifier.fillMaxHeight().aspectRatio(16f / 9f).clip(RoundedCornerShape(10.dp)).background(Color.Black), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.PlayCircle, null, tint = Muted, modifier = Modifier.size(34.dp))
                }
            } else {
                LaunchedEffect(c.id) { st.loadEpg(c) }
                val now = st.epgCache[c.id]?.firstOrNull { it.end > nowSec() }
                Logo(c, 64, Icons.Default.Tv)
                Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                    Text(c.name, color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "LIVE", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.background(Color(0xFFE53935), RoundedCornerShape(4.dp)).padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                        if (now != null) {
                            Spacer(Modifier.width(6.dp))
                            Text(fmtTime(now.start) + " - " + fmtTime(now.end), color = Muted, fontSize = 11.sp)
                        }
                    }
                    if (now != null) {
                        Text(now.title, color = Accent, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (now.desc.isNotEmpty()) Text(now.desc, color = Muted, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        LinearProgressIndicator(progress = { progFraction(now) }, modifier = Modifier.fillMaxWidth().padding(top = 3.dp).height(3.dp))
                    }
                }
                var ext by remember(c.id) { mutableStateOf(st.ext) }
                Box(
                    Modifier.fillMaxHeight().aspectRatio(16f / 9f).clip(RoundedCornerShape(10.dp))
                        .border(2.dp, Accent, RoundedCornerShape(10.dp)).background(Color.Black)
                        .clickable { st.open(c) }
                ) {
                    VideoSurface(c.playUrl(ext), Modifier.fillMaxSize(), false) {
                        if (c.needsExt && ext == "m3u8") ext = "ts"
                    }
                }
            }
        }
        ChipsRow(cats, sel) { sel = it }
        if (shown.isEmpty()) {
            Centered { Text(if (sel == "★") T("favs_empty") else T("empty"), color = Muted) }
        } else {
            LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(shown) { ch ->
                    EpgRow(st, ch, chosen?.id == ch.id) {
                        if (chosen?.id == ch.id) st.open(ch) else chosen = ch
                    }
                }
            }
        }
    }
}

// ---------- movies / series ----------

@Composable
fun PosterScreen(st: AppState, cat: Catalog, kind: Kind) {
    val all = if (kind == Kind.MOVIE) cat.movies else cat.series
    val cats = remember(all) { listOf("★", "*") + all.map { it.cat }.distinct() }
    var sel by remember(kind) { mutableStateOf("*") }
    val shown = remember(all, sel, st.favorites) {
        when (sel) {
            "*" -> all
            "★" -> all.filter { it.id in st.favorites }
            else -> all.filter { it.cat == sel }
        }
    }
    Column(Modifier.fillMaxSize()) {
        ChipsRow(cats, sel) { sel = it }
        if (shown.isEmpty()) {
            Centered { Text(T("empty"), color = Muted) }
        } else {
            LazyVerticalGrid(
                GridCells.Adaptive(104.dp), Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(shown) { Poster(st, it) }
            }
        }
    }
}

@Composable
fun DetailsScreen(st: AppState) {
    val show = st.detail
    val p = st.active
    if (show == null || p == null) {
        return
    }
    val det by produceState<Detail?>(null, show.id) {
        value = try {
            Repo.detail(p, show, st.ext)
        } catch (e: Exception) {
            Detail("", "", emptyList())
        }
    }
    val isSeries = show.kind == Kind.SERIES && !show.direct
    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            Modifier.width(130.dp).aspectRatio(0.68f).clip(RoundedCornerShape(14.dp)).background(Panel2),
            contentAlignment = Alignment.Center
        ) {
            if (show.logo.startsWith("http")) {
                AsyncImage(model = show.logo, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Icon(kindIcon(show.kind), null, tint = Muted, modifier = Modifier.size(36.dp))
            }
        }
        Column(Modifier.weight(1f).fillMaxHeight()) {
            Text(show.name, color = White, fontSize = 20.sp, fontWeight = FontWeight.Black, maxLines = 2, overflow = TextOverflow.Ellipsis)
            val d = det
            if (d != null && d.meta.isNotEmpty()) Text(d.meta, color = Accent, fontSize = 12.sp, maxLines = 1)
            if (d != null && d.plot.isNotEmpty()) {
                Text(d.plot, color = Muted, fontSize = 12.sp, maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
            }
            Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!isSeries) {
                    Button(
                        onClick = { st.playItem(show) }, colors = ButtonDefaults.buttonColors(containerColor = Gold),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, null, tint = Bg)
                        Spacer(Modifier.width(4.dp))
                        Text(T("play"), color = Bg, fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(onClick = { st.toggleFav(show) }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                    Icon(Icons.Default.Favorite, null, tint = if (show.id in st.favorites) Color(0xFFFF4D8D) else Muted)
                    Spacer(Modifier.width(4.dp))
                    Text(T("favorites"), color = White)
                }
            }
            if (isSeries) {
                if (d == null) {
                    CircularProgressIndicator(Modifier.size(24.dp))
                } else if (d.episodes.isEmpty()) {
                    Text(T("empty"), color = Muted)
                } else {
                    val seasons = d.episodes.map { it.season }.distinct()
                    var sSel by remember(seasons) { mutableStateOf(seasons.first()) }
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (s in seasons) Chip(T("season") + " " + s, s == sSel) { sSel = s }
                    }
                    Spacer(Modifier.height(6.dp))
                    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        items(d.episodes.filter { it.season == sSel }) { e ->
                            Row(
                                Modifier.fillMaxWidth().tv({ st.playEpisode(e) }, Panel, RoundedCornerShape(10.dp)).padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.PlayCircle, null, tint = Accent)
                                Spacer(Modifier.width(10.dp))
                                Text(e.title, color = White, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}
