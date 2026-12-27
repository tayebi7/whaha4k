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
import androidx.compose.ui.focus.FocusDirection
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

val PlBg = Brush.verticalGradient(listOf(Color(0xFF0A2447), Bg))
private val PEdge = Color(0x44FFFFFF)
private val Red = Color(0xFFFF6B6B)
private val Green = Color(0xFF4CD964)
private const val REQ = "Required / مطلوب"

@Composable
private fun PlField(
    label: String, tag: String, value: String, hint: String, onChange: (String) -> Unit, modifier: Modifier,
    error: String = "", password: Boolean = false, keyboard: KeyboardOptions, actions: KeyboardActions
) {
    var foc by remember { mutableStateOf(false) }
    var show by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)
    val bad = error.isNotEmpty()
    Column(modifier) {
        Text(label, color = Muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 3.dp))
        BasicTextField(
            value, onChange, singleLine = true,
            textStyle = TextStyle(color = White, fontSize = 14.sp), cursorBrush = SolidColor(Accent),
            visualTransformation = if (password && !show) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = keyboard, keyboardActions = actions,
            modifier = Modifier.fillMaxWidth().height(42.dp).onFocusChanged { foc = it.isFocused }.testTag(tag),
            decorationBox = { inner ->
                Row(
                    Modifier.fillMaxSize().background(if (foc) Color(0x33FFFFFF) else Color(0x1AFFFFFF), shape)
                        .border(if (foc || bad) 2.dp else 1.dp, if (bad) Red else if (foc) Accent else PEdge, shape)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty()) Text(hint, color = Color(0x669EB2C9), fontSize = 14.sp, maxLines = 1)
                        inner()
                    }
                    if (password) {
                        Icon(
                            if (show) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = Muted,
                            modifier = Modifier.size(20.dp).clickable { show = !show }.testTag(tag + "_eye")
                        )
                    } else {
                        Icon(Icons.Default.Edit, null, tint = Muted, modifier = Modifier.size(16.dp))
                    }
                }
            }
        )
        if (bad) Text(error, color = Red, fontSize = 11.sp)
    }
}

@Composable
private fun PlButton(text: String, icon: ImageVector, tag: String, primary: Boolean, modifier: Modifier, height: Int = 42, onClick: () -> Unit) {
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
private fun PlTopBar(title: String, onBack: () -> Unit) {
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
            Box(Modifier.padding(horizontal = 12.dp).width(1.dp).height(30.dp).background(PEdge))
            Text(title, color = White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Text(time, color = White, fontSize = 12.sp)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.Wifi, null, tint = White, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text("4K UHD", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.border(1.dp, Gold, RoundedCornerShape(4.dp)).padding(horizontal = 5.dp, vertical = 2.dp))
            Spacer(Modifier.width(10.dp))
            PlButton("رجوع", Icons.Default.Undo, "back", false, Modifier.width(92.dp), 34) { onBack() }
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
            Text("Scan with your phone / امسح الرمز بهاتفك", color = White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(
                "Open the page, type your Xtream or M3U details and press Send; they appear here automatically. " +
                    "افتح الصفحة وأدخل بيانات Xtream أو M3U ثم اضغط إرسال لتظهر هنا تلقائيًا.",
                color = Muted, fontSize = 12.sp
            )
            if (payload.isNotEmpty()) Text(payload, color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            else Text("Connect the device to Wi-Fi / اتصل بشبكة Wi-Fi", color = Red, fontSize = 12.sp)
            Text("Pairing code / رمز الاقتران: $code", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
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
    val next = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Next) })

    fun leave() {
        st.editId = null
        if (st.canBack()) st.back() else st.root(if (st.playlists.isEmpty()) Page.WELCOME else Page.HOME)
    }

    fun validate(): Boolean {
        val e = HashMap<String, String>()
        if (url.isBlank()) e["f_url"] = REQ
        else if (mode == "m3u" && !(url.startsWith("file:") || url.contains("."))) e["f_url"] = "Invalid link / رابط غير صالح"
        if (mode == "xtream") {
            if (user.isBlank()) e["f_user"] = REQ
            if (pass.isBlank()) e["f_pass"] = REQ
            if (port.isNotBlank() && !port.all { it.isDigit() }) e["f_port"] = "Digits only / أرقام فقط"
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
                        "Status / الحالة" to i.status.ifEmpty { "—" },
                        "Expires / ينتهي" to i.expires.ifEmpty { "—" },
                        "Active connections / المتصل" to i.active.ifEmpty { "—" },
                        "Max connections / الأقصى" to i.max.ifEmpty { "—" }
                    )
                } else {
                    val c = Repo.load(Playlist("t", "t", "m3u", Repo.normalizeServer(url), "", ""))
                    res = listOf(
                        "Live / مباشر" to c.live.size.toString(),
                        "Movies / أفلام" to c.movies.size.toString(),
                        "Series / مسلسلات" to c.series.size.toString()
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

    val title = if (mode == "m3u") "إضافة قائمة تشغيل M3U" else if (mode == "xtream") "إضافة قائمة Xtream Codes" else "QR Remote • الريموت عبر الهاتف"
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(Modifier.fillMaxSize().imePadding()) {
            PlTopBar(title) { leave() }
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip("Xtream Codes API", mode == "xtream", "tab_xtream", Icons.Default.Dns) { mode = "xtream"; res = emptyList(); resErr = "" }
                    Chip("M3U Playlist", mode == "m3u", "tab_m3u", Icons.Default.Description) { mode = "m3u"; res = emptyList(); resErr = "" }
                    Chip("QR Remote", mode == "qr", "tab_qr", Icons.Default.QrCode2) { mode = "qr"; res = emptyList(); resErr = "" }
                }
                Column(
                    Modifier.widthIn(max = 640.dp).fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0x99081528))
                        .border(1.dp, PEdge, RoundedCornerShape(18.dp)).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (mode == "xtream") Icons.Default.Dns else if (mode == "m3u") Icons.Default.Description else Icons.Default.QrCode2, null, tint = Accent, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                if (mode == "m3u") "إدخال قائمة تشغيل M3U" else if (mode == "xtream") "إدخال بيانات Xtream Codes" else "QR Remote",
                                color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (mode == "qr") "Fill the form from your phone / عبّئ البيانات من هاتفك" else "أدخل معلومات قائمة التشغيل الخاصة بك للتحميل",
                                color = Muted, fontSize = 12.sp
                            )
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
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            PlField(
                                "Playlist Name / اسم قائمة التشغيل", "f_name", name, "قائمة قنواتي • My Playlist", { name = it }, Modifier.weight(1f),
                                keyboard = KeyboardOptions(imeAction = ImeAction.Next), actions = next
                            )
                            PlField(
                                if (mode == "m3u") "M3U Playlist URL / رابط قائمة التشغيل" else "Server URL / رابط السيرفر", "f_url", url,
                                if (mode == "m3u") "http://example.com/playlist.m3u" else "http://server.com", { url = it }, Modifier.weight(1f),
                                error = errs["f_url"] ?: "",
                                keyboard = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next), actions = next
                            )
                        }
                        if (mode == "xtream") {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                PlField(
                                    "Port / المنفذ", "f_port", port, "8080", { port = it }, Modifier.weight(1f), error = errs["f_port"] ?: "",
                                    keyboard = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next), actions = next
                                )
                                PlField(
                                    "Username / اسم المستخدم", "f_user", user, "username", { user = it }, Modifier.weight(1f), error = errs["f_user"] ?: "",
                                    keyboard = KeyboardOptions(imeAction = ImeAction.Next), actions = next
                                )
                            }
                            PlField(
                                "Password / كلمة المرور", "f_pass", pass, "password", { pass = it }, Modifier.fillMaxWidth(), error = errs["f_pass"] ?: "", password = true,
                                keyboard = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                                actions = KeyboardActions(onDone = { save() })
                            )
                        } else {
                            PlField(
                                "EPG URL (Optional) / رابط دليل البرامج (اختياري)", "f_epg", epg, "http://example.com/epg.xml", { epg = it }, Modifier.fillMaxWidth(),
                                keyboard = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
                                actions = KeyboardActions(onDone = { focus.clearFocus() })
                            )
                            PlButton(
                                if (fileLabel.isEmpty()) "Upload M3U File / تحميل من ملف (.m3u .m3u8 .xml)" else fileLabel,
                                Icons.Default.UploadFile, "btn_file", false, Modifier.fillMaxWidth()
                            ) { picker.launch(arrayOf("*/*")) }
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
                Modifier.widthIn(max = 640.dp).align(Alignment.CenterHorizontally).fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (mode != "qr") {
                    PlButton("إضافة القائمة / ADD PLAYLIST", Icons.Default.PlayArrow, "btn_add", true, Modifier.weight(1.5f)) { save() }
                    PlButton(
                        if (mode == "xtream") "Test & Connect / اختبار" else "Parse & Preview / معاينة",
                        Icons.Default.NetworkCheck, "btn_test", false, Modifier.weight(1.2f)
                    ) { test() }
                }
                PlButton("إلغاء / CANCEL", Icons.Default.Close, "btn_cancel", false, Modifier.weight(1f)) { leave() }
            }
            Row(
                Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
            ) {
                for (t in listOf("OK  إدخال", "BACK  رجوع", "◀ ▲ ▼ ▶  تحرك")) {
                    Text(t, color = Muted, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp).border(1.dp, PEdge, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 2.dp))
                }
            }
        }
    }
}

private fun fmtSync(t: Long): String = if (t <= 0L) "—" else SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(t))

private fun hostOf(server: String): String =
    if (server.startsWith("file:")) "Local file / ملف محلي" else server.substringAfter("://").substringBefore('/')

@Composable
fun PlaylistsScreen(st: AppState) {
    var del by remember { mutableStateOf<Playlist?>(null) }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Saved Playlists / قوائم التشغيل المحفوظة", color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            if (st.playlists.isEmpty()) Text("Add a playlist to start / أضف قائمة للبدء", color = Muted)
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
                                "Expires / ينتهي: " + (if (p.expires.isEmpty()) "—" else p.expires) + "   •   Last sync / آخر مزامنة: " + fmtSync(p.lastSync),
                                color = Muted, fontSize = 11.sp
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!active) PlButton("تفعيل / Activate", Icons.Default.CheckCircle, "pl_act_$i", true, Modifier.weight(1f), 36) {
                            st.setActive(p.id); st.root(Page.HOME)
                        }
                        PlButton("تحديث / Reload", Icons.Default.Refresh, "pl_reload_$i", false, Modifier.weight(1f), 36) {
                            if (active) st.reload() else st.setActive(p.id)
                            st.root(Page.HOME)
                        }
                        PlButton("تعديل / Edit", Icons.Default.Edit, "pl_edit_$i", false, Modifier.weight(1f), 36) {
                            st.editId = p.id; st.go(Page.LOGIN)
                        }
                        PlButton("حذف / Delete", Icons.Default.Delete, "pl_del_$i", false, Modifier.weight(1f), 36) { del = p }
                    }
                }
            }
            PlButton("إضافة قائمة / Add Playlist", Icons.Default.Add, "pl_add", true, Modifier.fillMaxWidth()) {
                st.editId = null; st.go(Page.LOGIN)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
    del?.let { p ->
        AlertDialog(
            onDismissRequest = { del = null },
            confirmButton = { TextButton(onClick = { st.deletePlaylist(p.id); del = null }, modifier = Modifier.testTag("pl_del_ok")) { Text("حذف / Delete", color = Red) } },
            dismissButton = { TextButton(onClick = { del = null }) { Text("إلغاء / Cancel") } },
            title = { Text(p.name) },
            text = { Text("Favorites are kept. / ستبقى المفضلة محفوظة.") }
        )
    }
}

@Composable
fun SyncPanel(st: AppState, modifier: Modifier) {
    if (!st.syncing) return
    val m3u = st.active?.type == "m3u"
    val all = if (m3u) listOf("channels" to "Channels / القنوات")
    else listOf("bouquets" to "Bouquets / الباقات", "channels" to "Channels / القنوات", "movies" to "Movies / أفلام", "series" to "Series / مسلسلات", "epg" to "Account & EPG / الحساب")
    val last = st.syncSteps.lastOrNull()
    Column(
        modifier.width(210.dp).background(Color(0xEE0C1B33), RoundedCornerShape(14.dp)).border(1.dp, Accent, RoundedCornerShape(14.dp)).padding(12.dp).testTag("sync_panel"),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text("Syncing / جاري المزامنة", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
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
