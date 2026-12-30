package com.waha4k.app

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val PlBg = Brush.verticalGradient(listOf(Color(0xFF0B2A52), Color(0xFF071530), Bg))

/** Dark navy backdrop with flowing gold / cyan light curves and dune silhouettes, as in the reference mockup. */
fun Modifier.plBackdrop(): Modifier = this.background(PlBg).drawBehind {
    val w = size.width
    val h = size.height
    fun curve(c: Color, y0: Float, y1: Float, y2: Float, sw: Float) {
        val p = androidx.compose.ui.graphics.Path().apply {
            moveTo(0f, h * y0)
            cubicTo(w * 0.3f, h * y1, w * 0.6f, h * y2, w, h * y0)
        }
        drawPath(p, Brush.horizontalGradient(listOf(Color.Transparent, c, Color.Transparent)), style = androidx.compose.ui.graphics.drawscope.Stroke(sw))
    }
    curve(Color(0xAA1EA7FF), 0.30f, 0.05f, 0.55f, 5f)
    curve(Color(0xAAF5B82E), 0.38f, 0.15f, 0.62f, 3f)
    curve(Color(0x661EA7FF), 0.80f, 0.60f, 1.00f, 4f)
    curve(Color(0x88F5B82E), 0.86f, 0.70f, 1.02f, 2.5f)
    fun dune(a: Float, b: Float, c: Float, col: Color) {
        val p = androidx.compose.ui.graphics.Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * a)
            cubicTo(w * 0.25f, h * b, w * 0.55f, h * c, w, h * a)
            lineTo(w, h)
            close()
        }
        drawPath(p, col)
    }
    dune(0.88f, 0.78f, 0.95f, Color(0x66081A38))
    dune(0.94f, 0.86f, 1.00f, Color(0x99050F26))
}
private val PEdge = Color(0x44FFFFFF)
private val Red = Color(0xFFFF6B6B)
private val Green = Color(0xFF4CD964)

@Composable
private fun PlField(label: String, tag: String, value: String, hint: String, onOpen: () -> Unit, modifier: Modifier, error: String = "", password: Boolean = false, lead: ImageVector = Icons.Default.Edit) {
    val shape = RoundedCornerShape(10.dp)
    val bad = error.isNotEmpty()
    var foc by remember { mutableStateOf(false) }
    Column(modifier) {
        Text(label, color = Muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 3.dp))
        Row(
            Modifier.fillMaxWidth().height(44.dp).onFocusChanged { foc = it.isFocused }
                .background(if (foc) Color(0x33FFFFFF) else Color(0x14FFFFFF), shape)
                .border(if (foc || bad) 2.dp else 1.dp, if (bad) Red else if (foc) Accent else PEdge, shape)
                .clip(shape).clickable(onClick = onOpen).testTag(tag).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val shown = if (password) "•".repeat(value.length) else value
            Icon(lead, null, tint = if (foc) Accent else Muted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                if (value.isEmpty()) hint else shown,
                color = if (value.isEmpty()) Color(0x669EB2C9) else White, fontSize = 14.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
            )
        }
        if (bad) Text(error, color = Red, fontSize = 11.sp)
    }
}

/** IBO-style editor: the field being edited is shown in a bar at the top of the screen, above the keyboard. */
@Composable
private fun EditorBar(
    label: String, value: String, password: Boolean, keyboardType: KeyboardType, last: Boolean,
    onChange: (String) -> Unit, onNext: () -> Unit, onClose: () -> Unit
) {
    val fr = remember { androidx.compose.ui.focus.FocusRequester() }
    var show by remember { mutableStateOf(false) }
    var tfv by remember { mutableStateOf(androidx.compose.ui.text.input.TextFieldValue(value, androidx.compose.ui.text.TextRange(value.length))) }
    LaunchedEffect(Unit) { fr.requestFocus() }
    Box(Modifier.fillMaxSize().background(Color(0xDD050B18)).clickable(onClick = onClose))
    Column(
        Modifier.fillMaxWidth().background(Color(0xFF0C1B33)).border(1.dp, Accent).padding(horizontal = 14.dp, vertical = 8.dp).testTag("editor_bar"),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label, color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val shape = RoundedCornerShape(10.dp)
            BasicTextField(
                tfv, { tfv = it; onChange(it.text) }, singleLine = true,
                textStyle = TextStyle(color = White, fontSize = 18.sp), cursorBrush = SolidColor(Accent),
                visualTransformation = if (password && !show) PasswordVisualTransformation() else VisualTransformation.None,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = if (last) ImeAction.Done else ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { onNext() }, onDone = { onClose() }),
                modifier = Modifier.weight(1f).height(48.dp).focusRequester(fr).testTag("f_edit"),
                decorationBox = { inner ->
                    Row(
                        Modifier.fillMaxSize().background(Color(0x33FFFFFF), shape).border(2.dp, Accent, shape).padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.weight(1f)) { inner() }
                        if (password) Icon(
                            if (show) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = Muted,
                            modifier = Modifier.size(22.dp).clickable { show = !show }
                        )
                    }
                }
            )
            PlButton(
                if (last) L2("Done", "تم", "OK") else L2("Next", "التالي", "Suivant"),
                if (last) Icons.Default.Check else Icons.Default.ArrowForward, "editor_next", true, Modifier.width(110.dp), 48
            ) { if (last) onClose() else onNext() }
        }
    }
}

@Composable
private fun PlButton(text: String, icon: ImageVector, tag: String, primary: Boolean, modifier: Modifier, height: Int = 48, onClick: () -> Unit) {
    var foc by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)
    val fill: Brush = if (primary) Brush.horizontalGradient(listOf(Gold, Color(0xFFD99A1C))) else SolidColor(Color(0x22FFFFFF))
    Row(
        modifier.height(height.dp).onFocusChanged { foc = it.isFocused }
            .border(if (foc) 3.dp else 1.dp, if (foc) Accent else if (primary) Color.Transparent else PEdge, shape)
            .clip(shape).background(fill).clickable(onClick = onClick).testTag(tag).padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (primary) Bg else White, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = if (primary) Bg else White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PlTopBar(onBack: () -> Unit) {
    val time = remember { SimpleDateFormat("HH:mm", Locale.US).format(Date()) }
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().height(50.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.ic_logo), null, Modifier.size(36.dp))
            Spacer(Modifier.width(8.dp))
            Column {
                Text("WHAHA 4K", color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Black)
                Row {
                    Text("IPTV PLAYER • ", color = Muted, fontSize = 9.sp)
                    Text("LIVE TV", color = Accent, fontSize = 9.sp)
                }
            }
            Spacer(Modifier.weight(1f))
            Text(time, color = White, fontSize = 12.sp)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.Wifi, null, tint = White, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text("4K UHD", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.border(1.dp, Gold, RoundedCornerShape(4.dp)).padding(horizontal = 5.dp, vertical = 2.dp))
            Spacer(Modifier.width(10.dp))
            PlButton(L2("Back", "رجوع", "Retour"), Icons.Default.Undo, "back", false, Modifier.width(92.dp), 34) { onBack() }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, Gold, Color.Transparent))))
    }
}

@Composable
private fun Chip(label: String, selected: Boolean, tag: String, icon: ImageVector, onClick: () -> Unit) {
    var foc by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(20.dp)
    Row(
        Modifier.onFocusChanged { foc = it.isFocused }
            .border(if (foc) 3.dp else 1.dp, if (foc) Accent else if (selected) Gold else PEdge, shape)
            .clip(shape).background(if (selected) Color(0x33F5B82E) else Color(0x14FFFFFF))
            .clickable(onClick = onClick).testTag(tag).padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (selected) Gold else Muted, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = if (selected) Gold else White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Seg(label: String, selected: Boolean, tag: String, modifier: Modifier, onClick: () -> Unit) {
    var foc by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(11.dp)
    Box(
        modifier.height(34.dp).onFocusChanged { foc = it.isFocused }
            .border(if (foc) 3.dp else 0.dp, if (foc) Accent else Color.Transparent, shape)
            .clip(shape)
            .background(if (selected) Brush.horizontalGradient(listOf(Color(0xFFF5B82E), Color(0xFFD99A1C))) else SolidColor(Color.Transparent))
            .clickable(onClick = onClick).testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (selected) Bg else White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun QrPane(onData: (Map<String, String>) -> Unit) {
    val cb by rememberUpdatedState(onData)
    val code = remember { (100000..999999).random().toString() }
    val server = remember { PairServer(code) { m -> cb(m) } }
    var ok by remember { mutableStateOf(false) }
    DisposableEffect(Unit) {
        ok = server.start()
        onDispose { server.stop() }
    }
    val ip = remember { PairServer.localIp() }
    val payload = if (ok && ip.isNotEmpty()) "http://" + ip + ":" + server.port + "/" else ""
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (payload.isNotEmpty()) {
            val matrix = remember(payload) {
                com.google.zxing.qrcode.QRCodeWriter().encode(payload, com.google.zxing.BarcodeFormat.QR_CODE, 1, 1)
            }
            Canvas(Modifier.size(150.dp).testTag("qr_canvas")) {
                val n = matrix.width
                val cell = size.width / n
                drawRect(Color.White)
                for (y in 0 until n) for (x in 0 until n) {
                    if (matrix.get(x, y)) drawRect(Color.Black, Offset(x * cell, y * cell), Size(cell + 0.5f, cell + 0.5f))
                }
            }
        } else {
            Box(Modifier.size(150.dp).background(Color(0x22FFFFFF), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.WifiOff, null, tint = Muted, modifier = Modifier.size(48.dp))
            }
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(L2("Scan with your phone", "امسح الرمز بهاتفك", "Scannez avec votre téléphone"), color = White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(
                L2("Type your details on the page that opens; they appear here.", "اكتب بياناتك في الصفحة التي ستفتح لتظهر هنا.", "Saisissez vos données sur la page; elles apparaissent ici."),
                color = Muted, fontSize = 12.sp
            )
            if (payload.isNotEmpty()) Text(payload, color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            else Text(L2("Connect to Wi-Fi", "اتصل بشبكة Wi-Fi", "Connectez-vous au Wi-Fi"), color = Red, fontSize = 12.sp)
            Text(L2("Code", "الرمز", "Code") + ": " + code, color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AddPlaylistScreen(st: AppState) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val editing = remember { st.playlists.firstOrNull { it.id == st.editId } }
    val srvMatch = remember { Regex("^(.*://[^/:]+):(\\d+)$").find(editing?.server ?: "") }
    var mode by remember { mutableStateOf(editing?.type ?: st.loginMode) }
    var name by remember { mutableStateOf(editing?.name ?: "") }
    var url by remember {
        mutableStateOf(if (editing != null && editing.type == "xtream" && srvMatch != null) srvMatch.groupValues[1] else editing?.server ?: "")
    }
    var port by remember { mutableStateOf(if (editing != null && editing.type == "xtream" && srvMatch != null) srvMatch.groupValues[2] else "") }
    var user by remember { mutableStateOf(editing?.user ?: "") }
    var pass by remember { mutableStateOf(editing?.pass ?: "") }
    var epg by remember { mutableStateOf(editing?.epg ?: "") }
    var errs by remember { mutableStateOf(mapOf<String, String>()) }
    var busy by remember { mutableStateOf(false) }
    var res by remember { mutableStateOf(listOf<Pair<String, String>>()) }
    var resErr by remember { mutableStateOf("") }
    var fileLabel by remember { mutableStateOf("") }
    var editing2 by remember { mutableStateOf<String?>(null) }
    val lName = L2("Playlist name", "اسم القائمة", "Nom de la liste")
    val lUrl = if (mode == "m3u") L2("M3U link", "رابط M3U", "Lien M3U") else L2("Server URL", "رابط السيرفر", "URL du serveur")
    val lPort = L2("Port", "المنفذ", "Port")
    val lUser = L2("Username", "اسم المستخدم", "Utilisateur")
    val lPass = L2("Password", "كلمة المرور", "Mot de passe")
    val lEpg = L2("EPG link (optional)", "رابط EPG (اختياري)", "Lien EPG (optionnel)")
    val keys = if (mode == "xtream") listOf("f_name", "f_url", "f_port", "f_user", "f_pass") else listOf("f_name", "f_url", "f_epg")
    fun valueOf(k: String) = when (k) { "f_name" -> name; "f_url" -> url; "f_port" -> port; "f_user" -> user; "f_pass" -> pass; else -> epg }
    fun setValue(k: String, v: String) { when (k) { "f_name" -> name = v; "f_url" -> url = v; "f_port" -> port = v; "f_user" -> user = v; "f_pass" -> pass = v; else -> epg = v } }
    fun labelOf(k: String) = when (k) { "f_name" -> lName; "f_url" -> lUrl; "f_port" -> lPort; "f_user" -> lUser; "f_pass" -> lPass; else -> lEpg }
    fun kbOf(k: String) = when (k) { "f_url", "f_epg" -> KeyboardType.Uri; "f_port" -> KeyboardType.Number; "f_pass" -> KeyboardType.Password; else -> KeyboardType.Text }
    val next = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Next) })
    val REQ = L2("Required", "مطلوب", "Obligatoire")
    val badLink = L2("Invalid link", "رابط غير صالح", "Lien invalide")
    val digits = L2("Digits only", "أرقام فقط", "Chiffres seulement")
    val sStatus = L2("Status", "الحالة", "Statut")
    val sExp = L2("Expires", "ينتهي", "Expire")
    val sAct = L2("Active connections", "الاتصالات الحالية", "Connexions actives")
    val sMax = L2("Max connections", "الحد الأقصى", "Connexions max")
    val sLive = L2("Live", "مباشر", "Direct")
    val sMov = L2("Movies", "أفلام", "Films")
    val sSer = L2("Series", "مسلسلات", "Séries")

    fun leave() {
        st.editId = null
        if (st.canBack()) st.back() else st.root(if (st.playlists.isEmpty()) Page.WELCOME else Page.HOME)
    }

    fun validate(): Boolean {
        val e = HashMap<String, String>()
        if (url.isBlank()) e["f_url"] = REQ
        else if (mode == "m3u" && !(url.startsWith("file:") || url.contains("."))) e["f_url"] = badLink
        if (mode == "xtream") {
            if (user.isBlank()) e["f_user"] = REQ
            if (pass.isBlank()) e["f_pass"] = REQ
            if (port.isNotBlank() && !port.all { it.isDigit() }) e["f_port"] = digits
        }
        errs = e
        return e.isEmpty()
    }

    fun save() {
        if (!validate()) return
        focus.clearFocus()
        val server = if (mode == "m3u") Repo.normalizeServer(url) else Repo.normalizeServer(url, port)
        val id = editing?.id ?: java.util.UUID.randomUUID().toString().take(8)
        val nm = if (name.isBlank()) "Waha " + (st.playlists.size + 1) else name.trim()
        val p = Playlist(id, nm, mode, server, user.trim(), pass.trim(), epg.trim(), editing?.expires ?: "", editing?.lastSync ?: 0L)
        if (editing != null) {
            st.updatePlaylist(p)
            leave()
        } else {
            st.addPlaylist(p)
        }
    }

    fun test() {
        if (!validate()) return
        focus.clearFocus()
        busy = true
        resErr = ""
        res = emptyList()
        scope.launch {
            try {
                if (mode == "xtream") {
                    val i = Repo.testXtream(Repo.normalizeServer(url, port), user, pass)
                    res = listOf(
                        sStatus to i.status.ifEmpty { "—" },
                        sExp to i.expires.ifEmpty { "—" },
                        sAct to i.active.ifEmpty { "—" },
                        sMax to i.max.ifEmpty { "—" }
                    )
                } else {
                    val c = Repo.load(Playlist("t", "t", "m3u", Repo.normalizeServer(url), "", ""))
                    res = listOf(
                        sLive to c.live.size.toString(),
                        sMov to c.movies.size.toString(),
                        sSer to c.series.size.toString()
                    )
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                resErr = e.message ?: e.toString()
            }
            busy = false
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                var nm = "file"
                ctx.contentResolver.query(uri, null, null, null, null)?.use { c ->
                    val i = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (i >= 0 && c.moveToFirst()) nm = c.getString(i) ?: nm
                }
                val xml = nm.lowercase().endsWith(".xml")
                val f = java.io.File(ctx.filesDir, "pl_" + java.util.UUID.randomUUID().toString().take(8) + (if (xml) ".xml" else ".m3u"))
                ctx.contentResolver.openInputStream(uri)?.use { i -> f.outputStream().use { o -> i.copyTo(o) } }
                if (xml) epg = f.toURI().toString() else url = f.toURI().toString()
                fileLabel = nm
                mode = "m3u"
            } catch (e: Exception) {
                resErr = e.message ?: e.toString()
            }
        }
    }

    val title = L2("Add playlist", "إضافة قائمة تشغيل", "Ajouter une liste")
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            PlTopBar { leave() }
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    Modifier.widthIn(max = 640.dp).fillMaxWidth().clip(RoundedCornerShape(24.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xF2163057), Color(0xF20C1D3A), Color(0xF2091730))))
                        .border(1.5.dp, Brush.linearGradient(listOf(Color(0xAA1EA7FF), Color(0x22FFFFFF), Color(0x88F5B82E))), RoundedCornerShape(24.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(40.dp).clip(RoundedCornerShape(11.dp))
                                .background(Brush.linearGradient(listOf(Color(0xFF1EA7FF), Color(0xFF0B4F99)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(if (mode == "xtream") Icons.Default.Dns else if (mode == "m3u") Icons.Default.Description else Icons.Default.QrCode2, null, tint = White, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(0.9f)) {
                            Text(title, color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(L2("Enter your playlist details", "أدخل بيانات قائمتك", "Entrez vos informations"), color = Muted, fontSize = 11.sp, maxLines = 1)
                        }
                        Row(
                            Modifier.weight(1.5f).clip(RoundedCornerShape(14.dp)).background(Color(0x55081528)).padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Seg("Xtream", mode == "xtream", "tab_xtream", Modifier.weight(1f)) { mode = "xtream"; res = emptyList(); resErr = "" }
                            Seg("M3U", mode == "m3u", "tab_m3u", Modifier.weight(1f)) { mode = "m3u"; res = emptyList(); resErr = "" }
                            Seg("QR", mode == "qr", "tab_qr", Modifier.weight(1f)) { mode = "qr"; res = emptyList(); resErr = "" }
                        }
                    }
                    if (mode == "qr") {
                        QrPane { m ->
                            val t = if (m["type"] == "m3u") "m3u" else "xtream"
                            mode = t
                            name = m["name"] ?: ""
                            url = m["url"] ?: ""
                            port = m["port"] ?: ""
                            user = m["user"] ?: ""
                            pass = m["pass"] ?: ""
                            epg = m["epg"] ?: ""
                        }
                    } else {
                        val hints = mapOf("f_name" to "My Playlist", "f_url" to (if (mode == "m3u") "http://example.com/playlist.m3u" else "http://server.com"),
                            "f_port" to "8080", "f_user" to "username", "f_pass" to "password", "f_epg" to "http://example.com/epg.xml")
                        @Composable
                        fun F(k: String, m: Modifier) = PlField(
                            labelOf(k), k, valueOf(k), hints[k] ?: "", { editing2 = k }, m, errs[k] ?: "", k == "f_pass",
                            when (k) {
                                "f_name" -> Icons.Default.Label; "f_url" -> Icons.Default.Link; "f_port" -> Icons.Default.Numbers
                                "f_user" -> Icons.Default.Person; "f_pass" -> Icons.Default.Lock; else -> Icons.Default.Schedule
                            }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            F("f_name", Modifier.weight(1f))
                            F("f_url", Modifier.weight(1f))
                        }
                        if (mode == "xtream") {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                F("f_port", Modifier.weight(0.6f))
                                F("f_user", Modifier.weight(1f))
                                F("f_pass", Modifier.weight(1f))
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                F("f_epg", Modifier.weight(1f))
                                Column(Modifier.weight(1f)) {
                                    Spacer(Modifier.height(20.dp))
                                    PlButton(
                                        if (fileLabel.isEmpty()) L2("Choose file (.m3u .m3u8 .xml)", "اختيار ملف (.m3u .m3u8 .xml)", "Choisir un fichier") else fileLabel,
                                        Icons.Default.UploadFile, "btn_file", false, Modifier.fillMaxWidth(), 44
                                    ) { picker.launch(arrayOf("*/*")) }
                                }
                            }
                        }
                        if (busy) {
                            LinearProgressIndicator(color = Accent, modifier = Modifier.fillMaxWidth().testTag("test_busy"))
                        }
                        if (resErr.isNotEmpty()) {
                            Text("✘ " + resErr, color = Red, fontSize = 12.sp, modifier = Modifier.testTag("test_err"))
                        }
                        if (res.isNotEmpty()) {
                            Column(
                                Modifier.fillMaxWidth().background(Color(0x1A4CD964), RoundedCornerShape(10.dp)).border(1.dp, Green, RoundedCornerShape(10.dp)).padding(10.dp).testTag("test_ok")
                            ) {
                                Text("✔ OK", color = Green, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                for (r in res) {
                                    Row {
                                        Text(r.first + ": ", color = Muted, fontSize = 12.sp)
                                        Text(r.second, color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
            Row(
                Modifier.widthIn(max = 640.dp).align(Alignment.CenterHorizontally).fillMaxWidth().padding(top = 6.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (mode != "qr") {
                    PlButton(L2("Add playlist", "إضافة القائمة", "Ajouter"), Icons.Default.PlayArrow, "btn_add", true, Modifier.weight(1.5f)) { save() }
                    PlButton(
                        if (mode == "xtream") L2("Test connection", "اختبار الاتصال", "Tester") else L2("Preview", "معاينة", "Aperçu"),
                        Icons.Default.NetworkCheck, "btn_test", false, Modifier.weight(1.2f)
                    ) { test() }
                }
                PlButton(L2("Cancel", "إلغاء", "Annuler"), Icons.Default.Close, "btn_cancel", false, Modifier.weight(1f)) { leave() }
            }
        }
        val ek = editing2
        if (ek != null && ek in keys) {
            val idx = keys.indexOf(ek)
            key(ek) {
                Box(Modifier.fillMaxSize()) {
                    EditorBar(
                        labelOf(ek), valueOf(ek), ek == "f_pass", kbOf(ek), idx == keys.lastIndex,
                        { setValue(ek, it); errs = errs - ek },
                        { editing2 = keys[idx + 1] }, { editing2 = null }
                    )
                }
            }
        }
        }
    }
}

private fun fmtSync(t: Long): String = if (t <= 0L) "—" else SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(t))

private fun hostOf(server: String): String =
    if (server.startsWith("file:")) "Local file" else server.substringAfter("://").substringBefore('/')

@Composable
fun PlaylistsScreen(st: AppState) {
    var del by remember { mutableStateOf<Playlist?>(null) }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(L2("Saved playlists", "قوائم التشغيل المحفوظة", "Listes enregistrées"), color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            if (st.playlists.isEmpty()) Text(L2("Add a playlist to start", "أضف قائمة للبدء", "Ajoutez une liste"), color = Muted)
            st.playlists.forEachIndexed { i, p ->
                val active = p.id == st.active?.id
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0x99081528))
                        .border(if (active) 2.dp else 1.dp, if (active) Gold else PEdge, RoundedCornerShape(14.dp)).padding(12.dp).testTag("pl_card_$i"),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (p.type == "xtream") Icons.Default.Dns else Icons.Default.Description, null, tint = Accent, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(p.name, color = White, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, false))
                                Spacer(Modifier.width(8.dp))
                                Text(p.type.uppercase(), color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                    modifier = Modifier.border(1.dp, Accent, RoundedCornerShape(4.dp)).padding(horizontal = 5.dp, vertical = 1.dp))
                                if (active) {
                                    Spacer(Modifier.width(6.dp))
                                    Text("ACTIVE", color = Bg, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                        modifier = Modifier.testTag("pl_active_$i").background(Gold, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 1.dp))
                                }
                            }
                            Text(hostOf(p.server), color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                L2("Expires", "ينتهي", "Expire") + ": " + (if (p.expires.isEmpty()) "—" else p.expires) + "   •   " + L2("Last sync", "آخر مزامنة", "Dernière synchro") + ": " + fmtSync(p.lastSync),
                                color = Muted, fontSize = 11.sp
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!active) PlButton(L2("Activate", "تفعيل", "Activer"), Icons.Default.CheckCircle, "pl_act_$i", true, Modifier.weight(1f), 36) {
                            st.setActive(p.id); st.root(Page.HOME)
                        }
                        PlButton(L2("Reload", "تحديث", "Actualiser"), Icons.Default.Refresh, "pl_reload_$i", false, Modifier.weight(1f), 36) {
                            if (active) st.reload() else st.setActive(p.id)
                            st.root(Page.HOME)
                        }
                        PlButton(L2("Edit", "تعديل", "Modifier"), Icons.Default.Edit, "pl_edit_$i", false, Modifier.weight(1f), 36) {
                            st.editId = p.id; st.go(Page.LOGIN)
                        }
                        PlButton(L2("Delete", "حذف", "Supprimer"), Icons.Default.Delete, "pl_del_$i", false, Modifier.weight(1f), 36) { del = p }
                    }
                }
            }
            PlButton(L2("Add playlist", "إضافة قائمة", "Ajouter une liste"), Icons.Default.Add, "pl_add", true, Modifier.fillMaxWidth()) {
                st.editId = null; st.go(Page.LOGIN)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
    del?.let { p ->
        AlertDialog(
            onDismissRequest = { del = null },
            confirmButton = { TextButton(onClick = { st.deletePlaylist(p.id); del = null }, modifier = Modifier.testTag("pl_del_ok")) { Text(L2("Delete", "حذف", "Supprimer"), color = Red) } },
            dismissButton = { TextButton(onClick = { del = null }) { Text(L2("Cancel", "إلغاء", "Annuler")) } },
            title = { Text(p.name) },
            text = { Text(L2("Favorites are kept.", "ستبقى المفضلة محفوظة.", "Les favoris sont conservés.")) }
        )
    }
}

@Composable
fun SyncPanel(st: AppState, modifier: Modifier) {
    if (!st.syncing) return
    val m3u = st.active?.type == "m3u"
    val all = if (m3u) listOf("channels" to L2("Channels", "القنوات", "Chaînes"))
    else listOf("bouquets" to L2("Bouquets", "الباقات", "Bouquets"), "channels" to L2("Channels", "القنوات", "Chaînes"), "movies" to L2("Movies", "أفلام", "Films"), "series" to L2("Series", "مسلسلات", "Séries"), "epg" to L2("Account", "الحساب", "Compte"))
    val last = st.syncSteps.lastOrNull()
    Column(
        modifier.width(210.dp).background(Color(0xEE0C1B33), RoundedCornerShape(14.dp)).border(1.dp, Accent, RoundedCornerShape(14.dp)).padding(12.dp).testTag("sync_panel"),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(L2("Syncing", "جاري المزامنة", "Synchronisation"), color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(color = Accent, modifier = Modifier.fillMaxWidth())
        for ((k, label) in all) {
            val started = st.syncSteps.contains(k)
            val current = started && k == last
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (current) CircularProgressIndicator(Modifier.size(14.dp), color = Accent, strokeWidth = 2.dp)
                else Icon(if (started) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked, null, tint = if (started) Green else Muted, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(label, color = if (started) White else Muted, fontSize = 11.sp)
            }
        }
    }
}
