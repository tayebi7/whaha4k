package com.waha4k.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ---------------------------------------------------------------------------------------------
// Fennec-style template: tile home, three-panel Live TV, poster grids, IBO-style "Add playlist".
// ---------------------------------------------------------------------------------------------

val FennecBg: Brush = Brush.verticalGradient(listOf(Color(0xFF061427), Color(0xFF0A2447), Color(0xFF0B2B55)))
private val TileBlue = Brush.verticalGradient(listOf(Color(0xFF2A8CF0), Color(0xFF1456C0)))
private val TileTeal = Brush.verticalGradient(listOf(Color(0xFF1DAFB0), Color(0xFF0C6F82)))
private val RowBlue = Color(0xFF1E6FE0)
private val Line = Color(0x33FFFFFF)

@Composable
fun L(en: String, ar: String, fr: String): String = when (LocalLang.current) {
    "العربية" -> ar
    "Français" -> fr
    else -> en
}

// ----------------------------------- HOME TILES -----------------------------------------------

@Composable
private fun Tile(label: String, icon: ImageVector, brush: Brush, big: Boolean, modifier: Modifier, tag: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier.testTag(tag).tv(onClick, Color.Transparent, shape).background(brush, shape),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = White, modifier = Modifier.size(if (big) 88.dp else 40.dp))
        Spacer(Modifier.height(if (big) 12.dp else 6.dp))
        Text(label, color = White, fontSize = if (big) 24.sp else 14.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun SideBtn(label: String, icon: ImageVector, border: Color, modifier: Modifier, tag: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier.testTag(tag).tv(onClick, Color(0x22000000), shape).border(2.dp, border, shape).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = White, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(10.dp))
        Text(label, color = White, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1)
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
    // The tile board is a fixed picture-like layout: always left-to-right, text stays localised.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().height(86.dp), verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(2f)) {
                    Spacer(Modifier.weight(1f))
                    Image(painterResource(R.drawable.ic_logo), null, Modifier.size(64.dp))
                    Spacer(Modifier.width(12.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("WAHA ", color = White, fontSize = 28.sp, fontWeight = FontWeight.Black)
                        Text("4K", color = Color(0xFF21B8FF), fontSize = 28.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.weight(1f))
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.TopEnd) {
                    if (expires.isNotEmpty()) {
                        Text(L("Current playlist expires: ", "ينتهي الاشتراك: ", "Expire le : ") + expires, color = White, fontSize = 12.sp)
                    }
                }
            }
            Row(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Tile(T("live"), Icons.Default.LiveTv, TileBlue, true, Modifier.weight(2.2f).fillMaxHeight(), "t_live") { st.go(Page.LIVE) }
                Column(Modifier.weight(2.2f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Tile(T("movies"), Icons.Default.PlayCircleOutline, TileBlue, false, Modifier.weight(1f).fillMaxHeight(), "t_movies") { st.go(Page.MOVIES) }
                        Tile(T("series"), Icons.Default.Theaters, TileTeal, false, Modifier.weight(1f).fillMaxHeight(), "t_series") { st.go(Page.SERIES) }
                    }
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Tile(T("account"), Icons.Default.Groups, TileTeal, false, Modifier.weight(1f).fillMaxHeight(), "t_account") { st.go(Page.ACCOUNT) }
                        Tile(L("Change Playlist", "تغيير القائمة", "Changer de liste"), Icons.Default.SwapHoriz, TileBlue, false, Modifier.weight(1f).fillMaxHeight(), "t_playlists") { st.go(Page.PLAYLISTS) }
                    }
                }
                Column(Modifier.weight(1.8f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SideBtn(T("settings"), Icons.Default.Settings, Color(0xFF2E7BFF), Modifier.weight(1f).fillMaxWidth(), "t_settings") { st.go(Page.SETTINGS) }
                    SideBtn(T("reload"), Icons.Default.Refresh, Color(0xFF1DAFB0), Modifier.weight(1f).fillMaxWidth(), "t_reload") { st.reload() }
                    SideBtn(T("exit"), Icons.Default.Logout, Color(0xFF2E7BFF), Modifier.weight(1f).fillMaxWidth(), "t_exit") { exit() }
                }
            }
            Row(Modifier.fillMaxWidth().height(28.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(a?.name ?: "", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(start = 8.dp))
                Spacer(Modifier.weight(1f))
                Text("v1.0", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(end = 8.dp))
            }
        }
    }
}

// ----------------------------------- common top bar -------------------------------------------

@Composable
fun TopBar(st: AppState, title: String, search: Boolean = true) {
    val clock = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
    Row(Modifier.fillMaxWidth().height(46.dp).padding(bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).tv({ if (st.canBack()) st.back() else st.root(Page.HOME) }, Color(0x33000000), RoundedCornerShape(10.dp)).testTag("back"), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Home, null, tint = White)
        }
        Spacer(Modifier.width(10.dp))
        Image(painterResource(R.drawable.ic_logo), null, Modifier.size(30.dp))
        Spacer(Modifier.width(8.dp))
        Text(title, color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Spacer(Modifier.width(12.dp))
        if (search) {
            Row(
                Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(20.dp)).border(1.dp, Color(0xFF2E7BFF), RoundedCornerShape(20.dp))
                    .clickable { st.go(Page.SEARCH) }.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, null, tint = White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(T("search_hint"), color = Muted, fontSize = 12.sp, maxLines = 1)
            }
        } else {
            Spacer(Modifier.weight(1f))
        }
        Spacer(Modifier.width(12.dp))
        Text(clock, color = White, fontSize = 15.sp)
        Spacer(Modifier.width(10.dp))
        Icon(Icons.Default.Settings, null, tint = White, modifier = Modifier.size(24.dp).clickable { st.go(Page.SETTINGS) })
    }
}

// ----------------------------------- LIVE TV (3 panels) ---------------------------------------

private fun isHd(name: String): Boolean {
    val n = name.uppercase()
    return n.contains("HD") || n.contains("4K") || n.contains("UHD")
}

@Composable
private fun CatRow(label: String, count: Int, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Row(
        Modifier.fillMaxWidth().padding(vertical = 1.dp).tv(onClick, if (selected) RowBlue else Color.Transparent, shape).padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = White, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Text(count.toString(), color = if (selected) White else Muted, fontSize = 12.sp)
    }
}

@Composable
fun LiveFennec(st: AppState, cat: Catalog) {
    val all = cat.live
    val cats = remember(all) { all.map { it.cat }.distinct() }
    var sel by remember { mutableStateOf("*") }
    var chosen by remember { mutableStateOf<Item?>(null) }
    val shown = remember(all, sel, st.favorites) {
        when (sel) {
            "*" -> all
            "★" -> all.filter { it.id in st.favorites }
            else -> all.filter { it.cat == sel }
        }
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(Modifier.fillMaxSize()) {
            TopBar(st, T("live"))
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // categories
                Column(Modifier.weight(0.9f).fillMaxHeight().background(Color(0x33000000), RoundedCornerShape(10.dp)).padding(6.dp)) {
                    Row(
                        Modifier.fillMaxWidth().background(RowBlue, RoundedCornerShape(8.dp)).padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LiveTv, null, tint = White, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(L("Live Channels", "القنوات المباشرة", "Chaînes en direct"), color = White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                    }
                    Spacer(Modifier.height(4.dp))
                    LazyColumn(Modifier.fillMaxSize()) {
                        item { CatRow(T("favorites"), all.count { it.id in st.favorites }, Icons.Default.Star, sel == "★") { sel = "★" } }
                        item { CatRow(T("all"), all.size, Icons.Default.Public, sel == "*") { sel = "*" } }
                        items(cats) { c -> CatRow(c, all.count { it.cat == c }, Icons.Default.Folder, sel == c) { sel = c } }
                    }
                }
                // channel list
                Column(Modifier.weight(1.15f).fillMaxHeight().background(Color(0x33000000), RoundedCornerShape(10.dp)).padding(4.dp)) {
                    if (shown.isEmpty()) {
                        Centered { Text(if (sel == "★") T("favs_empty") else T("empty"), color = Muted) }
                    } else {
                        LazyColumn(Modifier.fillMaxSize()) {
                            itemsIndexed(shown) { i, ch ->
                                val on = chosen?.id == ch.id
                                val shape = RoundedCornerShape(6.dp)
                                Row(
                                    Modifier.fillMaxWidth().height(40.dp).padding(vertical = 1.dp)
                                        .tv({ if (on) st.open(ch) else chosen = ch }, if (on) RowBlue else Color.Transparent, shape).padding(horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text((i + 1).toString(), color = White, fontSize = 12.sp, modifier = Modifier.width(28.dp))
                                    Logo(ch, 28, Icons.Default.Tv)
                                    Spacer(Modifier.width(8.dp))
                                    Text(ch.name, color = White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    if (isHd(ch.name)) {
                                        Text("HD", color = White, fontSize = 8.sp, fontWeight = FontWeight.Bold,
                                            modifier = Modifier.background(Color(0xFF2E7BFF), RoundedCornerShape(3.dp)).padding(horizontal = 3.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                // preview + info
                Column(Modifier.weight(1.6f).fillMaxHeight()) {
                    val c = chosen
                    Box(
                        Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(8.dp))
                            .border(2.dp, Color(0xFF2E7BFF), RoundedCornerShape(8.dp)).background(Color.Black)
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
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (c != null) {
                        LaunchedEffect(c.id) { st.loadEpg(c) }
                        val now = st.epgCache[c.id]?.firstOrNull { it.end > nowSec() }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Logo(c, 52, Icons.Default.Tv)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(c.name, color = White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(now?.title ?: c.cat, color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            if (isHd(c.name)) Text("HD", color = Color(0xFF21B8FF), fontWeight = FontWeight.Black, fontSize = 16.sp)
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                Icons.Default.Star, null,
                                tint = if (c.id in st.favorites) Gold else Muted,
                                modifier = Modifier.size(26.dp).clickable { st.toggleFav(c) }
                            )
                        }
                        if (now != null) {
                            LinearProgressIndicator(progress = { progFraction(now) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(3.dp))
                            Text(fmtTime(now.start) + " - " + fmtTime(now.end), color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                        }
                    }
                }
            }
            // hint bar
            Row(
                Modifier.fillMaxWidth().height(30.dp).padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("OK  " + L("Play", "تشغيل القناة", "Lire"), color = White, fontSize = 11.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(L("Add to favorites", "إضافة إلى المفضلة", "Ajouter aux favoris"), color = White, fontSize = 11.sp)
                }
                Spacer(Modifier.weight(1f))
                Text("${if (chosen == null) 0 else shown.indexOfFirst { it.id == chosen?.id } + 1} / ${shown.size}", color = White, fontSize = 11.sp)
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
    val shown = remember(all, sel, st.favorites) {
        when (sel) {
            "*" -> all
            "★" -> all.filter { it.id in st.favorites }
            else -> all.filter { it.cat == sel }
        }
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(Modifier.fillMaxSize()) {
            TopBar(st, L("Movies & Series", "أفلام ومسلسلات", "Films et séries"))
            Row(Modifier.padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(Kind.MOVIE to T("movies"), Kind.SERIES to T("series")).forEach { (k, label) ->
                    val on = k == kind
                    Row(
                        Modifier.width(150.dp).height(34.dp).testTag(if (k == Kind.MOVIE) "tab_movies" else "tab_series")
                            .tv({ st.root(if (k == Kind.MOVIE) Page.MOVIES else Page.SERIES) }, if (on) RowBlue else Color(0x33000000), RoundedCornerShape(8.dp)),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(if (k == Kind.MOVIE) Icons.Default.PlayCircleOutline else Icons.Default.Theaters, null, tint = White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(label, color = White, fontSize = 13.sp)
                    }
                }
            }
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(0.8f).fillMaxHeight().background(Color(0x33000000), RoundedCornerShape(10.dp)).padding(6.dp)) {
                    LazyColumn(Modifier.fillMaxSize()) {
                        item { CatRow(T("favorites"), all.count { it.id in st.favorites }, Icons.Default.Star, sel == "★") { sel = "★" } }
                        item { CatRow(T("all"), all.size, Icons.Default.Public, sel == "*") { sel = "*" } }
                        items(cats) { c -> CatRow(c, all.count { it.cat == c }, Icons.Default.Folder, sel == c) { sel = c } }
                    }
                }
                Box(Modifier.weight(3.2f).fillMaxHeight()) {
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
