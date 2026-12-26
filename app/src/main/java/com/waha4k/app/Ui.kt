package com.waha4k.app

import android.widget.Toast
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

val Bg = Color(0xFF050B18)
val Panel = Color(0xFF0C1B33)
val Panel2 = Color(0xFF17466C)
val Accent = Color(0xFF1EA7FF)
val Gold = Color(0xFFF5B82E)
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
    Page.PLAYLISTS -> Icons.Default.PlaylistPlay
    Page.ACCOUNT -> Icons.Default.AccountCircle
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

// ---------- home ----------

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
            Button(onClick = { st.go(Page.WELCOME) }) { Text(T("add_playlist")) }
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
fun EpgScreen(st: AppState) {
    val item = st.epgItem
    val p = st.active
    if (item == null) {
        return
    }
    val state by produceState<List<Prog>?>(null, item.id) {
        value = if (p == null) (st.epgCache[item.id] ?: emptyList())
        else try { Repo.epg(p, item.epgId) } catch (e: Exception) { emptyList() }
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
    val ctx = androidx.compose.ui.platform.LocalContext.current
    fun cycle(key: String, def: String, opts: List<String>) {
        val cur = st.pref(key, def)
        st.setPref(key, opts[(opts.indexOf(cur) + 1).mod(opts.size)])
    }
    val onS = L2("On", "مفعّل", "Activé")
    val offS = L2("Off", "متوقف", "Désactivé")
    val onOff = { v: String -> if (v == "1") onS else offS }
    val soon = T("soon")
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(2.dp)) {
        SectionTitle(T("settings"))
        SettingsRow(L2("Default player", "المشغّل الافتراضي", "Lecteur par défaut"), "ExoPlayer (VLC / IJK: " + soon + ")", Icons.Default.PlayCircle) {
            Toast.makeText(ctx, "ExoPlayer", Toast.LENGTH_SHORT).show()
        }
        SettingsRow(T("language"), st.lang, Icons.Default.Language) { st.go(Page.LANGUAGE) }
        SettingsRow(L2("Default quality", "الجودة الافتراضية", "Qualité par défaut"),
            when (st.pref("quality", "auto")) { "4k" -> "4K UHD"; "1080p" -> "1080p"; "720p" -> "720p"; else -> "Auto" }, Icons.Default.HighQuality) {
            cycle("quality", "auto", listOf("auto", "4k", "1080p", "720p"))
        }
        SettingsRow(T("stream_format"), st.ext.uppercase(), Icons.Default.PlayCircle) {
            st.changeExt(if (st.ext == "m3u8") "ts" else "m3u8")
        }
        SettingsRow(L2("Auto EPG update", "تحديث الدليل تلقائياً", "Mise à jour EPG auto"), onOff(st.pref("auto_epg", "1")), Icons.Default.Schedule) {
            cycle("auto_epg", "1", listOf("1", "0"))
        }
        SettingsRow(L2("Buffer size", "حجم التخزين المؤقت", "Taille du tampon"),
            when (st.pref("buffer", "normal")) { "small" -> L2("Small", "صغير", "Petit"); "large" -> L2("Large", "كبير", "Grand"); else -> L2("Normal", "عادي", "Normal") }, Icons.Default.Memory) {
            cycle("buffer", "normal", listOf("small", "normal", "large"))
        }
        SettingsRow(L2("Hardware acceleration", "تسريع العتاد", "Accélération matérielle"), L2("Automatic (ExoPlayer)", "تلقائي (ExoPlayer)", "Automatique (ExoPlayer)"), Icons.Default.Speed) {}
        SettingsRow(L2("Update playlist on startup", "تحديث القائمة عند التشغيل", "Mettre à jour au démarrage"), L2("Always on", "دائماً", "Toujours"), Icons.Default.Refresh) {}
        SettingsRow(L2("Parental control", "الرقابة الأبوية", "Contrôle parental"), soon, Icons.Default.Lock) {}
        SettingsRow(L2("Software update", "تحديث التطبيق", "Mise à jour"), soon, Icons.Default.SystemUpdate) {}
        SettingsRow(T("playlists"), st.active?.name ?: "", Icons.Default.PlaylistPlay) { st.go(Page.PLAYLISTS) }
        SettingsRow(T("account"), "", Icons.Default.AccountCircle) { st.go(Page.ACCOUNT) }
        SettingsRow(T("reload"), "", Icons.Default.Refresh) { st.reload(); st.root(Page.HOME) }
        SettingsRow(T("clear_favs"), "", Icons.Default.Delete) { st.clearFavs() }
        SettingsRow(T("about"), "WHAHA 4K  " + T("version") + " 1.0.0", Icons.Default.Info) {}
    }
}

@Composable
fun L2(en: String, ar: String, fr: String): String = when (LocalLang.current) {
    "العربية" -> ar
    "Français" -> fr
    else -> en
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
        Button(onClick = { st.go(Page.WELCOME) }, modifier = Modifier.fillMaxWidth()) {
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
    var mode by remember { mutableStateOf(st.loginMode) }
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    val fillAll = T("fill_all")
    val focus = androidx.compose.ui.platform.LocalFocusManager.current
    val next = androidx.compose.foundation.text.KeyboardActions(onNext = { focus.moveFocus(androidx.compose.ui.focus.FocusDirection.Next) })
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
    // IBO-Player style: one compact, centred, scrollable card. Two fields per row so it still fits above the
    // keyboard on a landscape phone; imePadding + scroll keep the focused field visible.
    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier.widthIn(max = 720.dp).fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(40.dp).tv({ st.back() }, Panel2, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.ArrowBack, null, tint = White)
                }
                Text(T("add_playlist"), color = White, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.weight(1f))
                FilterChip(selected = mode == "xtream", onClick = { mode = "xtream" }, label = { Text("Xtream") })
                FilterChip(selected = mode == "m3u", onClick = { mode = "m3u" }, label = { Text("M3U") })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    name, { name = it }, Modifier.weight(0.4f), singleLine = true, label = { Text(T("playlist_name")) },
                    keyboardOptions = KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Next), keyboardActions = next
                )
                OutlinedTextField(
                    url, { url = it }, Modifier.weight(0.6f), singleLine = true,
                    label = { Text(if (mode == "m3u") T("m3u_link") else T("server_url")) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = if (mode == "m3u") androidx.compose.ui.text.input.ImeAction.Done else androidx.compose.ui.text.input.ImeAction.Next
                    ),
                    keyboardActions = if (mode == "m3u") androidx.compose.foundation.text.KeyboardActions(onDone = { submit() }) else next
                )
            }
            if (mode == "xtream") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        user, { user = it }, Modifier.weight(1f), singleLine = true, label = { Text(T("username")) },
                        keyboardOptions = KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Next), keyboardActions = next
                    )
                    OutlinedTextField(
                        pass, { pass = it }, Modifier.weight(1f), singleLine = true, label = { Text(T("password")) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = androidx.compose.ui.text.input.ImeAction.Done),
                        keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = { submit() })
                    )
                }
            }
            if (msg.isNotEmpty()) Text(msg, color = Color(0xFFFF6B6B), fontSize = 12.sp)
            Button(
                onClick = { submit() },
                colors = ButtonDefaults.buttonColors(containerColor = Gold),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text(T("save"), color = Bg, fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.height(8.dp))
    }
}
