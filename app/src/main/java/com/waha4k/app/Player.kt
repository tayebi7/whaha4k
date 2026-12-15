package com.waha4k.app

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

@OptIn(UnstableApi::class)
@Composable
fun VideoSurface(url: String, modifier: Modifier, controller: Boolean, onError: (String) -> Unit = {}) {
    val ctx = LocalContext.current
    val exo = remember { ExoPlayer.Builder(ctx).build() }
    val cb by rememberUpdatedState(onError)
    DisposableEffect(Unit) { onDispose { exo.release() } }
    DisposableEffect(exo) {
        val l = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                cb(error.errorCodeName)
            }
        }
        exo.addListener(l)
        onDispose { exo.removeListener(l) }
    }
    LaunchedEffect(url) {
        exo.setMediaItem(MediaItem.fromUri(url))
        exo.prepare()
        exo.playWhenReady = true
    }
    AndroidView(
        factory = { c ->
            PlayerView(c).apply {
                this.player = exo
                useController = controller
            }
        },
        modifier = modifier
    )
}

@Composable
fun PlayerScreen(st: AppState) {
    val t = st.play
    if (t == null) {
        return
    }
    val ctx = LocalContext.current
    DisposableEffect(Unit) {
        val act = ctx as? Activity
        val ctrl: WindowInsetsControllerCompat? =
            if (act != null) WindowCompat.getInsetsController(act.window, act.window.decorView) else null
        if (act != null) act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        if (ctrl != null) {
            ctrl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            ctrl.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            if (act != null) {
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                ctrl?.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }
    var tryExt by remember(t) { mutableStateOf(st.ext) }
    var err by remember(t) { mutableStateOf<String?>(null) }
    val item = t.item
    val url = if (item != null && item.needsExt) item.playUrl(tryExt) else t.url
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        VideoSurface(url, Modifier.fillMaxSize(), true) { code ->
            if (item != null && item.needsExt && tryExt == "m3u8") {
                tryExt = "ts"
            } else {
                err = code
            }
        }
        Row(
            Modifier.fillMaxWidth().background(Color(0x66000000)).padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { st.back() }) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
            Text(t.title, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        val e = err
        if (e != null) {
            Text(
                T("play_error") + ": " + e, color = Color(0xFFFF6B6B),
                modifier = Modifier.align(Alignment.Center).background(Color(0xAA000000)).padding(12.dp)
            )
        }
    }
}
