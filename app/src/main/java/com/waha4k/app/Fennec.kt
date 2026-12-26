package com.waha4k.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ---------------------------------------------------------------------------------------------
// WHAHA4K template: tile home, 3-column Live TV + EPG, VOD hero + posters, IBO-style add playlist.
// Palette: navy #050B18 / #0C1B33, cyan #1EA7FF, gold #F5B82E.
// ---------------------------------------------------------------------------------------------

val FennecBg: Brush = Brush.verticalGradient(listOf(Color(0xFF050B18), Color(0xFF081A33), Color(0xFF0C2547)))
val HomeBg: Brush = Brush.linearGradient(listOf(Color(0xFF241047), Color(0xFF050B18), Color(0xFF0A2A44)))
private val Glass = Brush.verticalGradient(listOf(Color(0x30FFFFFF), Color(0x12FFFFFF)))
private val PanelBg = Color(0x99081528)
private val Edge = Color(0x33FFFFFF)
private val Red = Color(0xFFE53935)

@Composable
fun L(en: String, ar: String, fr: String): String = L2(en, ar, fr)

private fun second(lang: String, en: String, ar: String): String = if (lang == "العربية") en else ar

// ----------------------------------- HOME TILES -----------------------------------------------

@Composable
private fun Tile(en: String, ar: String, icon: ImageVector, big: Boolean, glow: Boolean, modifier: Modifier, tag: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    val lang = LocalLang.current
    val primary = L2(en, ar, en)
    Column(
        modifier.testTag(tag)
            .then(if (glow) Modifier.shadow(14.dp, shape, ambientColor = Accent, spotColor = Accent) else Modifier)
            .tv(onClick, Color.Transparent, shape).background(Glass, shape)
            .border(if (glow) 2.dp else 1.dp, if (glow) Accent else Edge, shape),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = if (glow) Accent else Color(0xFF8FD3FF), modifier = Modifier.size(if (big) 84.dp else 38.dp))
        Spacer(Modifier.height(if (big) 10.dp else 4.dp))
        Text(primary, color = White, fontSize = if (big) 24.sp else 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(second(lang, en.uppercase(), ar), color = Muted, fontSize = if (big) 14.sp else 11.sp, maxLines = 1)
    }
}

@Composable
private fun SideBtn(en: String, ar: String, icon: ImageVector, modifier: Modifier, tag: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    val lang = LocalLang.current
    Row(
        modifier.testTag(tag).tv(onClick, Color.Transparent, shape).background(Glass, shape).border(1.dp, Edge, shape).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = Color(0xFF8FD3FF), modifier = Modifier.size(30.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(L2(en, ar, en), color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(second(lang, en, ar), color = Muted, fontSize = 11.sp, maxLines = 1)
        }
    }
}

@Composable
fun HomeTiles(st: AppState, exit: () -> Unit) {
    val a = st.active
    var expires by remember { mutableStateOf("") }
    LaunchedEffect(a?.id) {
        expires = ""
        if (a != null && a.type == "xtream") {
            try {
                expires = Repo.account(a).firstOrNull { it.first == "expires" }?.second ?: ""
            } catch (_: Exception) {
            }
        }
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            Modifier.fillMaxSize().drawBehind {
                val c = Color(0x331EA7FF)
                drawCircle(c, radius = size.height * 0.9f, center = Offset(size.width * 0.95f, -size.height * 0.2f), style = Stroke(2f))
                drawCircle(c, radius = size.height * 0.7f, center = Offset(size.width * 0.95f, -size.height * 0.2f), style = Stroke(2f))
                drawCircle(Color(0x33A06BFF), radius = size.height * 0.8f, center = Offset(0f, 0f), style = Stroke(2f))
            }
        ) {
            Box(Modifier.fillMaxWidth().height(84.dp)) {
                Row(Modifier.align(Alignment.Center), verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.ic_logo), null, Modifier.size(62.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("WAHA ", color = Gold, fontSize = 32.sp, fontWeight = FontWeight.Black)
                    Text("4K", color = Accent, fontSize = 32.sp, fontWeight = FontWeight.Black)
                }
                Row(Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (expires.isNotEmpty()) {
                        Icon(Icons.Default.CalendarMonth, null, tint = Muted, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(L2("Expires: ", "ينتهي الاشتراك: ", "Expire le : ") + expires, color = White, fontSize = 13.sp)
                        Spacer(Modifier.width(12.dp))
                    }
                    Icon(Icons.Default.Wifi, null, tint = White, modifier = Modifier.size(18.dp))
                }
            }
            Row(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Tile("Live TV", "مباشر", Icons.Default.LiveTv, true, true, Modifier.weight(2.2f).fillMaxHeight(), "t_live") { st.go(Page.LIVE) }
                Column(Modifier.weight(2.2f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Tile("Movies", "أفلام", Icons.Default.Movie, false, false, Modifier.weight(1f).fillMaxHeight(), "t_movies") { st.go(Page.MOVIES) }
                        Tile("Series", "مسلسلات", Icons.Default.Theaters, false, false, Modifier.weight(1f).fillMaxHeight(), "t_series") { st.go(Page.SERIES) }
                    }
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Tile("Account", "الحساب", Icons.Default.AccountCircle, false, false, Modifier.weight(1f).fillMaxHeight(), "t_account") { st.go(Page.ACCOUNT) }
                        Tile("Playlist", "تغيير القائمة", Icons.Default.PlaylistPlay, false, false, Modifier.weight(1f).fillMaxHeight(), "t_playlists") { st.go(Page.PLAYLISTS) }
                    }
                }
                Column(Modifier.weight(1.9f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SideBtn("Settings", "الإعدادات", Icons.Default.Settings, Modifier.weight(1f).fillMaxWidth(), "t_settings") { st.go(Page.SETTINGS) }
                    SideBtn("Reload", "إعادة تحميل", Icons.Default.Refresh, Modifier.weight(1f).fillMaxWidth(), "t_reload") { st.reload() }
                    SideBtn("Exit", "خروج", Icons.Default.Logout, Modifier.weight(1f).fillMaxWidth(), "t_exit") { exit() }
                }
            }
            Row(Modifier.fillMaxWidth().height(30.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (st.demo) "DEMO" else (a?.name ?: ""), color = Muted, fontSize = 11.sp, modifier = Modifier.padding(start = 12.dp))
                Spacer(Modifier.weight(1f))
                Text("v1.0.0", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(end = 12.dp))
            }
        }
    }
}

// ----------------------------------- common top bar -------------------------------------------

@Composable
fun TopBar(st: AppState, sub: String, crumbs: List<String>, searchPill: Boolean = false) {
    val lang = LocalLang.current
    val loc = remember(lang) { if (lang == "العربية") Locale("ar") else if (lang == "Français") Locale.FRENCH else Locale.ENGLISH }
    val stamp = remember(lang) { SimpleDateFormat("EEEE, d MMMM", loc).format(Date()) + "  •  " + SimpleDateFormat("HH:mm", Locale.US).format(Date()) }
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().height(50.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.ic_logo), null, Modifier.size(38.dp).clickable { st.root(Page.HOME) }.testTag("back"))
            Spacer(Modifier.width(8.dp))
            Column {
                Row {
                    Text("WHAHA ", color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    Text("4K", color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Black)
                }
                Row {
                    Text("IPTV PLAYER • ", color = Muted, fontSize = 9.sp)
                    Text(sub, color = Accent, fontSize = 9.sp)
                }
            }
            Box(Modifier.padding(horizontal = 12.dp).width(1.dp).height(30.dp).background(Edge))
            if (searchPill) {
                Row(
                    Modifier.weight(1f).height(32.dp).clip(RoundedCornerShape(8.dp)).border(1.dp, Edge, RoundedCornerShape(8.dp))
                        .clickable { st.go(Page.SEARCH) }.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, null, tint = Muted, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Search", color = Muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    Text(T("all"), color = White, fontSize = 11.sp)
                    Icon(Icons.Default.FilterAlt, null, tint = White, modifier = Modifier.size(15.dp))
                }
                Spacer(Modifier.width(10.dp))
            }
            Row(Modifier.weight(if (searchPill) 1.2f else 1f), verticalAlignment = Alignment.CenterVertically) {
                crumbs.forEachIndexed { i, c ->
                    if (i > 0) Icon(Icons.Default.ChevronRight, null, tint = Muted, modifier = Modifier.size(16.dp))
                    Text(
                        c, color = if (i == crumbs.lastIndex) Gold else White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = if (i == 0) Modifier.clickable { st.root(Page.HOME) } else Modifier
                    )
                }
            }
            Text(stamp, color = White, fontSize = 11.sp, maxLines = 1)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.Wifi, null, tint = White, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text("4K UHD", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.border(1.dp, Gold, RoundedCornerShape(4.dp)).padding(horizontal = 5.dp, vertical = 2.dp))
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.Search, null, tint = White, modifier = Modifier.size(22.dp).clickable { st.go(Page.SEARCH) })
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, Gold, Color.Transparent))))
        Spacer(Modifier.height(6.dp))
    }
}

private fun isHd(name: String): Boolean {
    val n = name.uppercase()
    return n.contains("HD") || n.contains("4K") || n.contains("UHD")
}

private fun is4k(name: String): Boolean {
    val n = name.uppercase()
    return n.contains("4K") || n.contains("UHD")
}

@Composable
private fun CountPill(count: Int, selected: Boolean) {
    Text(
        count.toString(), color = if (selected) Bg else White, fontSize = 11.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.background(if (selected) Gold else Color(0x33FFFFFF), RoundedCornerShape(12.dp)).padding(horizontal = 9.dp, vertical = 2.dp)
    )
}

@Composable
private fun CatRow(label: String, count: Int, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp)
            .tv(onClick, if (selected) Color(0x331EA7FF) else Color.Transparent, shape)
            .then(if (selected) Modifier.border(1.5.dp, Gold, shape) else Modifier)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (selected) Accent else Muted, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = White, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        CountPill(count, selected)
    }
}

@Composable
private fun PanelBox(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.background(PanelBg, RoundedCornerShape(14.dp)).border(1.dp, Edge, RoundedCornerShape(14.dp)).padding(8.dp), content = content)
}

// ----------------------------------- LIVE TV (3 columns + EPG) --------------------------------

@Composable
fun LiveFennec(st: AppState, cat: Catalog) {
    val all = cat.live
    val cats = remember(all) { all.map { it.cat }.distinct() }
    var sel by remember { mutableStateOf(cats.firstOrNull() ?: "*") }
    var chosen by remember { mutableStateOf<Item?>(null) }
    val shown = remember(all, sel, st.favorites) {
        when (sel) {
            "*" -> all
            "★" -> all.filter { it.id in st.favorites }
            else -> all.filter { it.cat == sel }
        }
    }
    val title = when (sel) { "*" -> T("all"); "★" -> T("favorites"); else -> sel }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(Modifier.fillMaxSize()) {
            TopBar(st, "LIVE TV", listOf(T("home"), L2("Live TV", "البث المباشر", "Direct"), L2("Bouquets", "الباقات", "Bouquets"), title).dropLast(0))
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // bouquets
                PanelBox(Modifier.weight(0.8f).fillMaxHeight()) {
                    Text(L2("Bouquets", "الباقات", "Bouquets"), color = White, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.padding(6.dp))
                    LazyColumn(Modifier.fillMaxSize()) {
                        item { CatRow(T("favorites"), all.count { it.id in st.favorites }, Icons.Default.Star, sel == "★") { sel = "★" } }
                        items(cats) { c -> CatRow(c, all.count { it.cat == c }, Icons.Default.Tv, sel == c) { sel = c } }
                        item { CatRow(T("all"), all.size, Icons.Default.Public, sel == "*") { sel = "*" } }
                    }
                }
                // channels
                PanelBox(Modifier.weight(1.1f).fillMaxHeight()) {
                    Text(L2("Channels", "قنوات الباقة", "Chaînes") + " • " + title, color = White, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(6.dp))
                    if (shown.isEmpty()) {
                        Centered { Text(if (sel == "★") T("favs_empty") else T("empty"), color = Muted) }
                    } else {
                        LazyColumn(Modifier.fillMaxSize()) {
                            itemsIndexed(shown) { i, ch ->
                                LaunchedEffect(ch.id) { st.loadEpg(ch) }
                                val on = chosen?.id == ch.id
                                val prog = st.epgCache[ch.id]?.firstOrNull { it.end > nowSec() }
                                val shape = RoundedCornerShape(10.dp)
                                Row(
                                    Modifier.fillMaxWidth().height(56.dp).padding(vertical = 2.dp)
                                        .tv({ if (on) st.open(ch) else chosen = ch }, if (on) Color(0x331EA7FF) else Color(0x14FFFFFF), shape)
                                        .then(if (on) Modifier.border(1.5.dp, Gold, shape) else Modifier.border(1.dp, Edge, shape))
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("%02d".format(i + 1), color = if (on) Gold else Muted, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(26.dp))
                                    Logo(ch, 38, Icons.Default.Tv)
                                    Spacer(Modifier.width(8.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(ch.name, color = White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(prog?.title ?: ch.cat, color = Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        if (on && prog != null) {
                                            LinearProgressIndicator(progress = { progFraction(prog) }, color = Gold, modifier = Modifier.fillMaxWidth().padding(top = 2.dp).height(2.dp))
                                        }
                                    }
                                    if (on) {
                                        Text(L2("LIVE", "مباشر", "DIRECT"), color = White, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                                            modifier = Modifier.background(Red, RoundedCornerShape(4.dp)).padding(horizontal = 5.dp, vertical = 1.dp))
                                    } else {
                                        Icon(
                                            Icons.Default.Star, null, tint = if (ch.id in st.favorites) Gold else Color(0x55FFFFFF),
                                            modifier = Modifier.size(22.dp).clickable { st.toggleFav(ch) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                // preview + EPG
                Column(Modifier.weight(1.5f).fillMaxHeight().verticalScroll(rememberScrollState())) {
                    val c = chosen
                    Box(
                        Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(14.dp))
                            .border(2.dp, Accent, RoundedCornerShape(14.dp)).background(Color.Black)
                            .clickable { if (c != null) st.open(c) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (c == null) {
                            Text(T("tv_hint"), color = Muted, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
                        } else {
                            var ext by remember(c.id) { mutableStateOf(st.ext) }
                            VideoSurface(c.playUrl(ext), Modifier.fillMaxSize(), false) {
                                if (c.needsExt && ext == "m3u8") ext = "ts"
                            }
                            Row(Modifier.align(Alignment.TopEnd).padding(6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("LIVE", color = White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.background(Red, RoundedCornerShape(3.dp)).padding(horizontal = 4.dp))
                                if (is4k(c.name)) Text("4K", color = Bg, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.background(Gold, RoundedCornerShape(3.dp)).padding(horizontal = 4.dp))
                            }
                            Row(
                                Modifier.align(Alignment.BottomEnd).padding(6.dp).background(Color(0x99000000), RoundedCornerShape(6.dp))
                                    .clickable { st.open(c) }.padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(L2("Full Screen", "تكبير الشاشة", "Plein écran"), color = White, fontSize = 10.sp)
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Default.Fullscreen, null, tint = White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    PanelBox(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ListAlt, null, tint = White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("EPG - " + L2("Programme guide", "دليل البرامج", "Guide des programmes"), color = White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        if (c == null) {
                            Text(T("tv_hint"), color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                        } else {
                            val progs = st.epgCache[c.id] ?: emptyList()
                            val now = progs.firstOrNull { it.end > nowSec() }
                            val upcoming = progs.filter { it.start >= (now?.end ?: Long.MAX_VALUE) }.take(3)
                            Spacer(Modifier.height(6.dp))
                            Text(c.name + (if (now != null) " • " + now.title else ""), color = White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 2)
                            if (now != null) {
                                val left = ((now.end - nowSec()) / 60).coerceAtLeast(0)
                                val pct = (progFraction(now) * 100).toInt()
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                    Text(fmtTime(now.start) + " - " + fmtTime(now.end), color = White, fontSize = 11.sp)
                                    Text("  (" + L2("$left min left", "بقي $left دقيقة", "reste $left min") + ")", color = Gold, fontSize = 11.sp)
                                    LinearProgressIndicator(progress = { progFraction(now) }, color = Gold, modifier = Modifier.weight(1f).padding(horizontal = 8.dp).height(3.dp))
                                    Text("$pct%", color = White, fontSize = 11.sp)
                                }
                                Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (is4k(c.name)) Text("4K UHD", color = Gold, fontSize = 10.sp, modifier = Modifier.border(1.dp, Gold, RoundedCornerShape(4.dp)).padding(horizontal = 5.dp, vertical = 1.dp))
                                    else if (isHd(c.name)) Text("HD", color = Accent, fontSize = 10.sp, modifier = Modifier.border(1.dp, Accent, RoundedCornerShape(4.dp)).padding(horizontal = 5.dp, vertical = 1.dp))
                                    Text(c.cat, color = Muted, fontSize = 10.sp, modifier = Modifier.border(1.dp, Edge, RoundedCornerShape(4.dp)).padding(horizontal = 5.dp, vertical = 1.dp))
                                }
                                if (now.desc.isNotEmpty()) Text(now.desc, color = Muted, fontSize = 11.sp, maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp))
                            } else {
                                Text(T("no_epg"), color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                            }
                            upcoming.forEach { p ->
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 5.dp)) {
                                    Box(Modifier.size(7.dp).background(Muted, androidx.compose.foundation.shape.CircleShape))
                                    Spacer(Modifier.width(8.dp))
                                    Text(fmtTime(p.start) + " - " + fmtTime(p.end), color = Muted, fontSize = 11.sp)
                                    Text("  |  ", color = Muted, fontSize = 11.sp)
                                    Text(p.title, color = White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                Modifier.background(Gold, RoundedCornerShape(8.dp)).clickable { st.toggleFav(c) }.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Star, null, tint = Bg, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (c.id in st.favorites) L2("Remove from favorites", "إزالة من المفضلة", "Retirer des favoris") else L2("Add to favorites", "إضافة إلى المفضلة", "Ajouter aux favoris"),
                                    color = Bg, fontWeight = FontWeight.Bold, fontSize = 12.sp
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            @Composable
                            fun Act(icon: ImageVector, label: String, onClick: () -> Unit) {
                                Row(
                                    Modifier.border(1.dp, Edge, RoundedCornerShape(8.dp)).clickable { onClick() }.padding(horizontal = 7.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(icon, null, tint = White, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(label, color = White, fontSize = 10.sp, maxLines = 1)
                                }
                            }
                            Act(Icons.Default.Fullscreen, L2("Full screen", "تكبير الشاشة", "Plein écran")) { chosen?.let { st.open(it) } }
                            Act(Icons.Default.ListAlt, L2("Full guide", "دليل كامل", "Guide")) { chosen?.let { st.epgItem = it; st.go(Page.EPG) } }
                            Act(Icons.Default.VolumeUp, L2("Audio", "الصوت", "Audio")) { chosen?.let { st.open(it) } }
                            Act(Icons.Default.Star, T("favorites")) { sel = "★" }
                            Act(Icons.Default.Search, T("search")) { st.go(Page.SEARCH) }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------- MOVIES / SERIES ------------------------------------------

@Composable
fun MediaFennec(st: AppState, cat: Catalog, kind: Kind) {
    val all = if (kind == Kind.MOVIE) cat.movies else cat.series
    val cats = remember(all) { all.map { it.cat }.distinct() }
    var sel by remember(kind) { mutableStateOf("*") }
    var focused by remember(kind, sel) { mutableStateOf<Item?>(null) }
    val shown = remember(all, sel, st.favorites) {
        when (sel) {
            "*" -> all
            "★" -> all.filter { it.id in st.favorites }
            else -> all.filter { it.cat == sel }
        }
    }
    val hero = focused ?: shown.firstOrNull()
    val section = when (sel) { "*" -> T("all"); "★" -> T("favorites"); else -> sel }
    val page = if (kind == Kind.MOVIE) L2("Movies", "الأفلام", "Films") else L2("Series", "المسلسلات", "Séries")
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(Modifier.fillMaxSize()) {
            TopBar(st, if (kind == Kind.MOVIE) "MOVIES" else "SERIES", listOf(T("home"), page), searchPill = true)
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PanelBox(Modifier.weight(0.75f).fillMaxHeight()) {
                    Text(L2("Categories", "التصنيفات", "Catégories"), color = White, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.padding(6.dp))
                    LazyColumn(Modifier.fillMaxSize()) {
                        item { CatRow(T("all"), all.size, Icons.Default.GridView, sel == "*") { sel = "*" } }
                        items(cats) { c -> CatRow(c, all.count { it.cat == c }, if (kind == Kind.MOVIE) Icons.Default.Movie else Icons.Default.Theaters, sel == c) { sel = c } }
                        item { CatRow(T("favorites"), all.count { it.id in st.favorites }, Icons.Default.Star, sel == "★") { sel = "★" } }
                    }
                }
                Column(Modifier.weight(3f).fillMaxHeight()) {
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        if (shown.isEmpty()) {
                            Centered { Text(T("empty"), color = Muted) }
                        } else {
                            LazyVerticalGrid(
                                GridCells.Adaptive(104.dp), Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    if (hero != null) {
                                        val shape = RoundedCornerShape(14.dp)
                                        Row(Modifier.fillMaxWidth().height(128.dp).clip(shape).background(PanelBg, shape).border(1.dp, Edge, shape)) {
                                            Box(Modifier.weight(1f).fillMaxHeight()) {
                                                if (hero.logo.startsWith("http")) {
                                                    AsyncImage(model = hero.logo, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                                } else {
                                                    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF1A3C6E), Color(0xFF3A1B5C)))), contentAlignment = Alignment.Center) {
                                                        Icon(kindIcon(hero.kind), null, tint = Color(0x66FFFFFF), modifier = Modifier.size(54.dp))
                                                    }
                                                }
                                                Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFF081528)))))
                                            }
                                            Column(Modifier.weight(1.6f).fillMaxHeight().padding(10.dp), verticalArrangement = Arrangement.Center) {
                                                Text(hero.name, color = White, fontSize = 18.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                                                    Text(hero.cat, color = Muted, fontSize = 11.sp)
                                                    if (hero.sub.isNotEmpty()) {
                                                        Text("  •  ", color = Muted, fontSize = 11.sp)
                                                        Icon(Icons.Default.Star, null, tint = Gold, modifier = Modifier.size(13.dp))
                                                        Text(hero.sub, color = Gold, fontSize = 11.sp)
                                                    }
                                                    if (isHd(hero.name)) {
                                                        Spacer(Modifier.width(8.dp))
                                                        Text(if (is4k(hero.name)) "4K ULTRA HD" else "HD", color = Bg, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.background(Gold, RoundedCornerShape(3.dp)).padding(horizontal = 4.dp))
                                                    }
                                                }
                                                Spacer(Modifier.height(4.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Row(
                                                        Modifier.testTag("hero_play").background(Gold, RoundedCornerShape(8.dp)).clickable { st.open(hero) }.padding(horizontal = 12.dp, vertical = 6.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(if (kind == Kind.MOVIE) L2("Watch now", "مشاهدة الآن", "Regarder") else L2("Episodes", "عرض الحلقات", "Épisodes"), color = Bg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                        Icon(Icons.Default.PlayArrow, null, tint = Bg, modifier = Modifier.size(16.dp))
                                                    }
                                                    Row(
                                                        Modifier.border(1.dp, Edge, RoundedCornerShape(8.dp)).clickable { st.toggleFav(hero) }.padding(horizontal = 10.dp, vertical = 6.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(Icons.Default.Star, null, tint = if (hero.id in st.favorites) Gold else White, modifier = Modifier.size(15.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text(L2("Favorite", "إضافة للمفضلة", "Favori"), color = White, fontSize = 11.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    Text(section, color = White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                                items(shown) { it2 ->
                                    val on = hero?.id == it2.id
                                    val shape = RoundedCornerShape(12.dp)
                                    Column(Modifier.clickable { if (on) st.open(it2) else focused = it2 }) {
                                        Box(
                                            Modifier.fillMaxWidth().aspectRatio(0.68f).clip(shape).background(Panel2)
                                                .then(if (on) Modifier.border(2.dp, Accent, shape) else Modifier),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (it2.logo.startsWith("http")) {
                                                AsyncImage(model = it2.logo, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                            } else {
                                                Icon(kindIcon(it2.kind), null, tint = Muted, modifier = Modifier.size(34.dp))
                                            }
                                            if (isHd(it2.name)) {
                                                Text(if (is4k(it2.name)) "4K" else "HD", color = if (is4k(it2.name)) Bg else White, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
                                                        .background(if (is4k(it2.name)) Gold else Color(0x99000000), RoundedCornerShape(3.dp)).padding(horizontal = 4.dp))
                                            }
                                        }
                                        Text(it2.name, color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
                                        if (it2.sub.isNotEmpty()) Text("★ " + it2.sub, color = Gold, fontSize = 10.sp, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().height(30.dp).padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier.weight(1f))
                        listOf("OK" to L2("Details", "تفاصيل", "Détails"), "PLAY" to L2("Play", "تشغيل", "Lire"), "★" to L2("Favorite", "مفضلة", "Favori"), "BACK" to L2("Back", "رجوع", "Retour")).forEach { (k, v) ->
                            Row(
                                Modifier.border(1.dp, Edge, RoundedCornerShape(8.dp)).then(if (k == "BACK") Modifier.clickable { if (st.canBack()) st.back() else st.root(Page.HOME) } else Modifier).padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(k, color = White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.background(Color(0x33FFFFFF), RoundedCornerShape(3.dp)).padding(horizontal = 3.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(v, color = White, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------- ADD PLAYLIST (IBO style) ---------------------------------

val IboBg = Brush.verticalGradient(listOf(Color(0xFF0B0B2B), Color(0xFF2A0F2E), Color(0xFF12041A)))

@Composable
private fun Field(label: String, tag: String, value: String, hint: String, modifier: Modifier, onChange: (String) -> Unit, options: KeyboardOptions, actions: KeyboardActions, password: Boolean = false) {
    Column(modifier) {
        Text(label, color = White, fontSize = 14.sp, modifier = Modifier.padding(bottom = 4.dp))
        TextField(
            value, onChange, Modifier.fillMaxWidth().testTag(tag), singleLine = true,
            placeholder = { Text(hint, color = Color(0x99FFFFFF)) },
            visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            keyboardOptions = options, keyboardActions = actions,
            shape = RoundedCornerShape(4.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0x55FFFFFF), unfocusedContainerColor = Color(0x44FFFFFF),
                focusedTextColor = White, unfocusedTextColor = White, cursorColor = White,
                focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent
            )
        )
    }
}

@Composable
fun AddPlaylistScreen(st: AppState) {
    var mode by remember { mutableStateOf(st.loginMode) }
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    val fillAll = T("fill_all")
    val focus = LocalFocusManager.current
    val next = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Next) })
    fun submit() {
        val ok = url.isNotBlank() && (mode == "m3u" || (user.isNotBlank() && pass.isNotBlank()))
        if (!ok) {
            msg = fillAll
        } else {
            focus.clearFocus()
            val id = java.util.UUID.randomUUID().toString().take(8)
            val nm = if (name.isBlank()) "Waha " + (st.playlists.size + 1) else name.trim()
            st.addPlaylist(Playlist(id, nm, mode, url.trim(), user.trim(), pass.trim()))
        }
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.fillMaxWidth().height(48.dp)) {
                Icon(
                    Icons.Default.Undo, null, tint = White,
                    modifier = Modifier.align(Alignment.CenterStart).size(40.dp).padding(6.dp).clickable { st.back() }.testTag("back")
                )
                Text(T("add_playlist").uppercase(), color = White, fontSize = 20.sp, modifier = Modifier.align(Alignment.Center))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(28.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                listOf("m3u" to "M3U URL", "xtream" to "XTREAM-CODES-API").forEach { (m, label) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { mode = m }.testTag("tab_$m")) {
                        Text(label, color = if (mode == m) White else Color(0x99FFFFFF), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Box(Modifier.padding(top = 3.dp).height(2.dp).width(if (mode == m) 60.dp else 0.dp).background(Color(0xFF8E6BD8)))
                    }
                }
            }
            Column(
                Modifier.widthIn(max = 760.dp).fillMaxWidth().background(Color(0x40FFFFFF), RoundedCornerShape(4.dp)).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Field(
                        T("playlist_name"), "f_name", name, "name", Modifier.weight(1f), { name = it },
                        KeyboardOptions(imeAction = ImeAction.Next), next
                    )
                    Field(
                        if (mode == "m3u") T("m3u_link") else T("server_url"), "f_url", url, "http://server_domain:8080", Modifier.weight(1f), { url = it },
                        KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = if (mode == "m3u") ImeAction.Done else ImeAction.Next),
                        if (mode == "m3u") KeyboardActions(onDone = { submit() }) else next
                    )
                }
                if (mode == "xtream") {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Field(
                            T("username"), "f_user", user, "username", Modifier.weight(1f), { user = it },
                            KeyboardOptions(imeAction = ImeAction.Next), next
                        )
                        Field(
                            T("password"), "f_pass", pass, "password", Modifier.weight(1f), { pass = it },
                            KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                            KeyboardActions(onDone = { submit() }), password = true
                        )
                    }
                }
            }
            if (msg.isNotEmpty()) Text(msg, color = Color(0xFFFF6B6B), fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = { submit() }, shape = RoundedCornerShape(2.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D55A0)),
                modifier = Modifier.width(240.dp).height(44.dp).testTag("btn_add")
            ) { Text(T("save"), color = White, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.height(10.dp))
        }
    }
}
