package com.waha4k.app

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

@OptIn(UnstableApi::class)
@Composable
fun VideoSurface(
    url: String,
    modifier: Modifier,
    controller: Boolean,
    onPlayer: (Player) -> Unit = {},
    resume: Boolean = false,
    onError: (String) -> Unit = {}
) {
    val ctx = LocalContext.current
    val exo = remember {
        val sp = ctx.getSharedPreferences("waha4k", android.content.Context.MODE_PRIVATE)
        val lc = when (sp.getString("pref_buffer", "normal")) {
            "low" -> androidx.media3.exoplayer.DefaultLoadControl.Builder().setBufferDurationsMs(2500, 15000, 1000, 1000).build()
            "anti" -> androidx.media3.exoplayer.DefaultLoadControl.Builder().setBufferDurationsMs(30000, 90000, 5000, 5000).build()
            "small" -> androidx.media3.exoplayer.DefaultLoadControl.Builder().setBufferDurationsMs(2000, 10000, 1000, 2000).build()
            "large" -> androidx.media3.exoplayer.DefaultLoadControl.Builder().setBufferDurationsMs(30000, 120000, 2500, 5000).build()
            else -> androidx.media3.exoplayer.DefaultLoadControl.Builder().build()
        }
        val player = ExoPlayer.Builder(ctx).setLoadControl(lc).build()
        val (mw, mh) = when (sp.getString("pref_quality", "auto")) {
            "1080p" -> 1920 to 1080
            "720p" -> 1280 to 720
            else -> Int.MAX_VALUE to Int.MAX_VALUE
        }
        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon().setMaxVideoSize(mw, mh).build()
        player
    }
    val cb by rememberUpdatedState(onError)
    val prefs = remember { ctx.getSharedPreferences("waha4k", android.content.Context.MODE_PRIVATE) }
    val posKey = "pos_" + url.hashCode()
    DisposableEffect(Unit) {
        onDispose {
            if (resume) {
                val d = exo.duration
                val pos = exo.currentPosition
                if (!exo.isCurrentMediaItemLive && d != C.TIME_UNSET && d > 120_000L) {
                    if (pos < 10_000L || pos > d - 30_000L) prefs.edit().remove(posKey).apply()
                    else prefs.edit().putLong(posKey, pos).apply()
                }
            }
            exo.release()
        }
    }
    DisposableEffect(exo) {
        val handler = android.os.Handler(exo.applicationLooper)
        var retries = 0
        var played = false
        val reconnect = prefs.getString("pref_reconnect", "1") != "0"
        val l = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) { played = true; retries = 0 }
            }
            override fun onPlayerError(error: PlaybackException) {
                val net = error.errorCode in 2000..2999 || error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW
                if (reconnect && played && net && retries < 3) {
                    retries++
                    handler.postDelayed({ exo.seekToDefaultPosition(); exo.prepare() }, 2000L * retries)
                } else {
                    cb(error.errorCodeName)
                }
            }
        }
        exo.addListener(l)
        onDispose { handler.removeCallbacksAndMessages(null); exo.removeListener(l) }
    }
    LaunchedEffect(exo) { onPlayer(exo) }
    LaunchedEffect(url) {
        val saved = if (resume) prefs.getLong(posKey, 0L) else 0L
        exo.setMediaItem(MediaItem.fromUri(url), if (saved > 10_000L) saved else C.TIME_UNSET)
        exo.prepare()
        exo.playWhenReady = true
    }
    AndroidView(
        factory = { c ->
            PlayerView(c).apply {
                this.player = exo
                resizeMode = when (prefs.getString("pref_aspect", "fit")) {
                    "fill" -> androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL
                    "zoom" -> androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    else -> androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT
                }
                useController = controller
            }
        },
        modifier = modifier
    )
}

class TrackOpt(val label: String, val group: Tracks.Group, val index: Int, val selected: Boolean)

fun trackOpts(tracks: Tracks, type: Int): List<TrackOpt> {
    val out = ArrayList<TrackOpt>()
    for (g in tracks.groups) {
        if (g.type != type) continue
        for (i in 0 until g.length) {
            if (!g.isTrackSupported(i)) continue
            val f = g.getTrackFormat(i)
            val name = listOfNotNull(f.label, f.language).firstOrNull() ?: ("Track " + (out.size + 1))
            out.add(TrackOpt(name, g, i, g.isTrackSelected(i)))
        }
    }
    return out
}

fun selectTrack(pl: Player, opt: TrackOpt?, type: Int) {
    val b = pl.trackSelectionParameters.buildUpon()
    if (opt == null) {
        b.setTrackTypeDisabled(type, true)
    } else {
        b.setTrackTypeDisabled(type, false)
        b.setOverrideForType(TrackSelectionOverride(opt.group.mediaTrackGroup, opt.index))
    }
    pl.trackSelectionParameters = b.build()
}

@Composable
fun TrackDialog(title: String, opts: List<TrackOpt>, offLabel: String?, onPick: (TrackOpt?) -> Unit, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Panel,
        title = { Text(title, color = White) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (offLabel != null) {
                    Text(
                        offLabel, color = White,
                        modifier = Modifier.fillMaxWidth().clickable { onPick(null); onClose() }.padding(12.dp)
                    )
                }
                for (o in opts) {
                    Text(
                        (if (o.selected) "✓ " else "") + o.label,
                        color = if (o.selected) Gold else White,
                        modifier = Modifier.fillMaxWidth().clickable { onPick(o); onClose() }.padding(12.dp)
                    )
                }
                if (opts.isEmpty()) Text(T("no_tracks"), color = Muted)
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text(T("close"), color = Accent) } }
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
            ctrl?.show(WindowInsetsCompat.Type.systemBars())
        }
    }
    var tryExt by remember(t) { mutableStateOf(st.ext) }
    var err by remember(t) { mutableStateOf<String?>(null) }
    var player by remember(t) { mutableStateOf<Player?>(null) }
    var tracks by remember(t) { mutableStateOf(Tracks.EMPTY) }
    var dialog by remember(t) { mutableStateOf("") }
    DisposableEffect(player) {
        val pl = player
        val l = object : Player.Listener {
            override fun onTracksChanged(newTracks: Tracks) {
                tracks = newTracks
            }
        }
        if (pl != null) {
            pl.addListener(l)
            tracks = pl.currentTracks
        }
        onDispose { pl?.removeListener(l) }
    }
    val item = t.item
    val url = if (item != null && item.needsExt) item.playUrl(tryExt) else t.url
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        VideoSurface(url, Modifier.fillMaxSize(), true, onPlayer = { player = it }, resume = item != null && item.kind != Kind.LIVE) { code ->
            if (item != null && item.needsExt && tryExt == "m3u8") {
                tryExt = "ts"
            } else {
                err = code
            }
        }
        Row(
            Modifier.fillMaxWidth().background(Color(0x66000000)).padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { st.back() }) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
            Text(t.title, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.weight(1f))
            TextButton(onClick = { dialog = "audio" }) { Text(T("audio"), color = Gold) }
            TextButton(onClick = { dialog = "text" }) { Text(T("subtitles"), color = Gold) }
        }
        val e = err
        if (e != null) {
            Text(
                T("play_error") + ": " + e, color = Color(0xFFFF6B6B),
                modifier = Modifier.align(Alignment.Center).background(Color(0xAA000000)).padding(12.dp)
            )
        }
    }
    val pl = player
    if (dialog == "audio" && pl != null) {
        TrackDialog(T("audio"), trackOpts(tracks, C.TRACK_TYPE_AUDIO), null,
            { o -> if (o != null) selectTrack(pl, o, C.TRACK_TYPE_AUDIO) }, { dialog = "" })
    }
    if (dialog == "text" && pl != null) {
        TrackDialog(T("subtitles"), trackOpts(tracks, C.TRACK_TYPE_TEXT), T("off"),
            { o -> selectTrack(pl, o, C.TRACK_TYPE_TEXT) }, { dialog = "" })
    }
}
