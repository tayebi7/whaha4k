package com.waha4k.app

import android.content.Context
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

enum class Kind { LIVE, MOVIE, SERIES }

data class Item(
    val id: String,
    val name: String,
    val logo: String,
    val cat: String,
    val kind: Kind,
    val url: String,
    val direct: Boolean = true,
    val needsExt: Boolean = false,
    val sub: String = "",
    val epgId: String = ""
) {
    fun playUrl(ext: String): String = if (needsExt) url + "." + ext else url
}

data class Playlist(
    val id: String,
    val name: String,
    val type: String, // "xtream" or "m3u"
    val server: String,
    val user: String,
    val pass: String,
    val epg: String = "",
    val expires: String = "",
    val lastSync: Long = 0L
)

data class XInfo(val status: String, val expires: String, val active: String, val max: String)

data class Catalog(val live: List<Item>, val movies: List<Item>, val series: List<Item>)
data class Episode(val title: String, val url: String, val season: Int)
data class Prog(val title: String, val start: Long, val end: Long, val desc: String = "")
data class Detail(val plot: String, val meta: String, val episodes: List<Episode>)

private fun JSONObject.str(k: String): String = if (isNull(k)) "" else optString(k, "")

object Repo {
    private val ATTR = Regex("([\\w-]+)=\"([^\"]*)\"")

    private fun enc(s: String): String = URLEncoder.encode(s, "UTF-8")

    /** Adds http://, strips trailing slashes / player_api.php and appends the port when the host has none. */
    fun normalizeServer(raw: String, port: String = ""): String {
        var s = raw.trim()
        if (s.startsWith("file:")) return s
        if (!s.startsWith("http://", true) && !s.startsWith("https://", true)) s = "http://" + s
        s = s.trimEnd('/')
        if (s.endsWith("/player_api.php")) s = s.removeSuffix("/player_api.php").trimEnd('/')
        val p = port.trim()
        if (p.isNotEmpty() && p.all { it.isDigit() }) {
            val host = s.substringAfter("://").substringBefore('/')
            if (!host.contains(':')) {
                val rest = s.substringAfter("://").removePrefix(host)
                s = s.substringBefore("://") + "://" + host + ":" + p + rest
            }
        }
        return s
    }

    suspend fun testXtream(server: String, user: String, pass: String): XInfo = withContext(Dispatchers.IO) {
        val api = base(server) + "/player_api.php?username=" + enc(user.trim()) + "&password=" + enc(pass.trim())
        val j = try {
            JSONObject(getText(api))
        } catch (e: IOException) {
            throw e
        } catch (e: Exception) {
            throw IOException("Invalid server response")
        }
        val ui = j.optJSONObject("user_info") ?: throw IOException("Invalid server response")
        if (ui.str("auth") == "0") throw IOException("Wrong username or password")
        val exp = ui.str("exp_date").toLongOrNull()
        XInfo(
            ui.str("status"),
            if (exp == null) "" else java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date(exp * 1000)),
            ui.str("active_cons"), ui.str("max_connections")
        )
    }

    private fun base(server: String): String {
        var s = server.trim()
        if (s.startsWith("file:")) return s
        if (!s.startsWith("http://") && !s.startsWith("https://")) s = "http://" + s
        return s.trimEnd('/')
    }

    private fun connect(start: String): HttpURLConnection {
        var u = start
        for (i in 0 until 6) {
            val c = URL(u).openConnection() as HttpURLConnection
            c.connectTimeout = 20000
            c.readTimeout = 60000
            c.instanceFollowRedirects = false
            c.setRequestProperty("User-Agent", "Mozilla/5.0 Waha4K")
            val code = c.responseCode
            if (code in 300..399) {
                val loc = c.getHeaderField("Location")
                c.disconnect()
                if (loc == null) throw IOException("Bad redirect")
                u = URL(URL(u), loc).toString()
                continue
            }
            if (code !in 200..299) {
                c.disconnect()
                throw IOException("HTTP " + code)
            }
            return c
        }
        throw IOException("Too many redirects")
    }

    private fun getText(url: String): String {
        val c = connect(url)
        try {
            return c.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            c.disconnect()
        }
    }

    private fun arr(url: String): JSONArray {
        return try {
            JSONArray(getText(url))
        } catch (e: Exception) {
            JSONArray()
        }
    }

    private fun cats(url: String): Map<String, String> {
        val a = arr(url)
        val m = HashMap<String, String>()
        for (i in 0 until a.length()) {
            val o = a.optJSONObject(i) ?: continue
            m[o.str("category_id")] = o.str("category_name")
        }
        return m
    }

    suspend fun load(p: Playlist, onStep: (String) -> Unit = {}): Catalog = withContext(Dispatchers.IO) {
        if (p.type == "m3u") loadM3u(p, onStep) else loadXtream(p, onStep)
    }

    private fun loadXtream(p: Playlist, onStep: (String) -> Unit): Catalog {
        val base = base(p.server)
        val u = p.user.trim()
        val pw = p.pass.trim()
        val api = base + "/player_api.php?username=" + enc(u) + "&password=" + enc(pw)
        val auth = try {
            JSONObject(getText(api))
        } catch (e: IOException) {
            throw e
        } catch (e: Exception) {
            throw IOException("Invalid server response")
        }
        val ui = auth.optJSONObject("user_info") ?: throw IOException("Invalid server response")
        if (ui.str("auth") == "0") throw IOException("Wrong username or password")

        onStep("bouquets")
        val liveCats = cats(api + "&action=get_live_categories")
        onStep("channels")
        val live = ArrayList<Item>()
        val la = arr(api + "&action=get_live_streams")
        for (i in 0 until la.length()) {
            val o = la.optJSONObject(i) ?: continue
            val id = o.str("stream_id")
            live.add(
                Item(
                    "LIVE|" + id, o.str("name"), o.str("stream_icon"),
                    liveCats[o.str("category_id")] ?: "-", Kind.LIVE,
                    base + "/live/" + u + "/" + pw + "/" + id,
                    direct = true, needsExt = true, epgId = id
                )
            )
        }

        onStep("movies")
        val vodCats = cats(api + "&action=get_vod_categories")
        val movies = ArrayList<Item>()
        val va = arr(api + "&action=get_vod_streams")
        for (i in 0 until va.length()) {
            val o = va.optJSONObject(i) ?: continue
            val id = o.str("stream_id")
            var ext = o.str("container_extension")
            if (ext.isEmpty()) ext = "mp4"
            movies.add(
                Item(
                    "MOVIE|" + id, o.str("name"), o.str("stream_icon"),
                    vodCats[o.str("category_id")] ?: "-", Kind.MOVIE,
                    base + "/movie/" + u + "/" + pw + "/" + id + "." + ext,
                    sub = o.str("rating")
                )
            )
        }

        onStep("series")
        val serCats = cats(api + "&action=get_series_categories")
        val series = ArrayList<Item>()
        val sa = arr(api + "&action=get_series")
        for (i in 0 until sa.length()) {
            val o = sa.optJSONObject(i) ?: continue
            val id = o.str("series_id")
            series.add(
                Item(
                    "SERIES|" + id, o.str("name"), o.str("cover"),
                    serCats[o.str("category_id")] ?: "-", Kind.SERIES, id,
                    direct = false, sub = o.str("rating")
                )
            )
        }
        if (live.isEmpty() && movies.isEmpty() && series.isEmpty()) throw IOException("No content found")
        return Catalog(live, movies, series)
    }

    private fun loadM3u(p: Playlist, onStep: (String) -> Unit): Catalog {
        onStep("channels")
        if (p.server.startsWith("file:")) {
            val f = java.io.File(java.net.URI(p.server))
            f.bufferedReader(Charsets.UTF_8).use { return parseM3u(it) }
        }
        val c = connect(base(p.server))
        try {
            c.inputStream.bufferedReader(Charsets.UTF_8).use { return parseM3u(it) }
        } finally {
            c.disconnect()
        }
    }

    fun parseM3u(r: BufferedReader): Catalog {
        val live = ArrayList<Item>()
        val movies = ArrayList<Item>()
        val series = ArrayList<Item>()
        var name = ""
        var logo = ""
        var group = ""
        var tvgId = ""
        var pending = false
        var line = r.readLine()
        while (line != null) {
            val l = line.trim()
            if (l.startsWith("#EXTINF")) {
                pending = true
                val comma = l.lastIndexOf(',')
                name = if (comma >= 0) l.substring(comma + 1).trim() else ""
                val attrs = HashMap<String, String>()
                for (m in ATTR.findAll(l)) attrs[m.groupValues[1].lowercase()] = m.groupValues[2]
                logo = attrs["tvg-logo"] ?: ""
                tvgId = attrs["tvg-id"] ?: ""
                group = attrs["group-title"] ?: ""
                if (name.isEmpty()) name = attrs["tvg-name"] ?: ""
            } else if (l.isNotEmpty() && !l.startsWith("#")) {
                if (pending) {
                    val low = l.lowercase()
                    val kind = if (low.contains("/movie/")) Kind.MOVIE
                    else if (low.contains("/series/")) Kind.SERIES else Kind.LIVE
                    val item = Item(
                        kind.name + "|" + l, if (name.isEmpty()) l else name, logo,
                        if (group.isEmpty()) "Other" else group, kind, l, epgId = tvgId
                    )
                    when (kind) {
                        Kind.LIVE -> live.add(item)
                        Kind.MOVIE -> movies.add(item)
                        Kind.SERIES -> series.add(item)
                    }
                }
                pending = false
            }
            line = r.readLine()
        }
        if (live.isEmpty() && movies.isEmpty() && series.isEmpty()) throw IOException("No channels found in playlist")
        return Catalog(live, movies, series)
    }

    private fun meta(o: JSONObject, vararg keys: String): String =
        keys.map { o.str(it) }.filter { it.isNotEmpty() && it != "0" }.joinToString(" • ")

    private fun parseEpisodes(o: JSONObject, base: String, u: String, pw: String, ext: String): List<Episode> {
        val out = ArrayList<Episode>()
        val eps = o.opt("episodes")
        val groups = ArrayList<Pair<Int, JSONArray>>()
        if (eps is JSONObject) {
            val keys = eps.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val a = eps.optJSONArray(k) ?: continue
                groups.add(Pair(k.toIntOrNull() ?: 0, a))
            }
        } else if (eps is JSONArray) {
            for (i in 0 until eps.length()) {
                val a = eps.optJSONArray(i) ?: continue
                groups.add(Pair(i + 1, a))
            }
        }
        groups.sortBy { it.first }
        for (g in groups) {
            for (i in 0 until g.second.length()) {
                val e = g.second.optJSONObject(i) ?: continue
                val id = e.str("id")
                var x = e.str("container_extension")
                if (x.isEmpty()) x = ext
                var title = e.str("title")
                if (title.isEmpty()) title = "Episode " + e.str("episode_num")
                out.add(Episode(title, base + "/series/" + u + "/" + pw + "/" + id + "." + x, g.first))
            }
        }
        return out
    }

    suspend fun detail(p: Playlist, item: Item, ext: String): Detail = withContext(Dispatchers.IO) {
        if (p.type != "xtream") {
            Detail("", "", emptyList())
        } else {
            val base = base(p.server)
            val u = p.user.trim()
            val pw = p.pass.trim()
            val api = base + "/player_api.php?username=" + enc(u) + "&password=" + enc(pw)
            if (item.kind == Kind.SERIES && !item.direct) {
                val o = JSONObject(getText(api + "&action=get_series_info&series_id=" + enc(item.url)))
                val info = o.optJSONObject("info") ?: JSONObject()
                Detail(info.str("plot"), meta(info, "genre", "releaseDate", "episode_run_time", "rating"),
                    parseEpisodes(o, base, u, pw, ext))
            } else if (item.kind == Kind.MOVIE) {
                val id = item.id.substringAfter('|')
                val o = JSONObject(getText(api + "&action=get_vod_info&vod_id=" + enc(id)))
                val info = o.optJSONObject("info") ?: JSONObject()
                var plot = info.str("plot")
                if (plot.isEmpty()) plot = info.str("description")
                Detail(plot, meta(info, "genre", "releasedate", "duration", "rating"), emptyList())
            } else {
                Detail("", "", emptyList())
            }
        }
    }

    private fun b64(s: String): String = try {
        String(Base64.decode(s, Base64.DEFAULT), Charsets.UTF_8)
    } catch (ex: Exception) {
        s
    }

    /** Downloads and parses the playlist's XMLTV guide (http(s) link or a local file picked by the user). */
    suspend fun xmltv(p: Playlist): Map<String, List<Prog>> = withContext(Dispatchers.IO) {
        val u = p.epg.trim()
        val now = System.currentTimeMillis() / 1000L
        if (u.startsWith("file:")) {
            java.io.File(java.net.URI(u)).inputStream().use { Xmltv.parse(it, now) }
        } else {
            val c = connect(base(u))
            try {
                c.inputStream.use { Xmltv.parse(it, now) }
            } finally {
                c.disconnect()
            }
        }
    }

    suspend fun epg(p: Playlist, streamId: String, limit: Int = 8): List<Prog> = withContext(Dispatchers.IO) {
        val base = base(p.server)
        val api = base + "/player_api.php?username=" + enc(p.user.trim()) + "&password=" + enc(p.pass.trim()) +
            "&action=get_short_epg&stream_id=" + enc(streamId) + "&limit=" + limit
        val o = JSONObject(getText(api))
        val a = o.optJSONArray("epg_listings") ?: JSONArray()
        val out = ArrayList<Prog>()
        for (i in 0 until a.length()) {
            val e = a.optJSONObject(i) ?: continue
            out.add(
                Prog(
                    b64(e.str("title")),
                    e.str("start_timestamp").toLongOrNull() ?: 0L,
                    e.str("stop_timestamp").toLongOrNull() ?: 0L,
                    b64(e.str("description"))
                )
            )
        }
        out
    }

    suspend fun account(p: Playlist): List<Pair<String, String>> = withContext(Dispatchers.IO) {
        val base = base(p.server)
        val api = base + "/player_api.php?username=" + enc(p.user.trim()) + "&password=" + enc(p.pass.trim())
        val ui = JSONObject(getText(api)).optJSONObject("user_info") ?: JSONObject()
        val out = ArrayList<Pair<String, String>>()
        out.add(Pair("status", ui.str("status")))
        val exp = ui.str("exp_date")
        val expLong = exp.toLongOrNull()
        out.add(
            Pair(
                "expires",
                if (expLong == null) "" else java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                    .format(java.util.Date(expLong * 1000))
            )
        )
        out.add(Pair("connections", ui.str("active_cons") + " / " + ui.str("max_connections")))
        out
    }
}

class Store(ctx: Context) {
    private val sp = ctx.getSharedPreferences("waha4k", Context.MODE_PRIVATE)

    /** Credentials live in EncryptedSharedPreferences (Android Keystore); falls back to plain prefs if the Keystore is unavailable. */
    private val secure: android.content.SharedPreferences = try {
        val key = androidx.security.crypto.MasterKey.Builder(ctx)
            .setKeyScheme(androidx.security.crypto.MasterKey.KeyScheme.AES256_GCM).build()
        androidx.security.crypto.EncryptedSharedPreferences.create(
            ctx, "waha4k_secure", key,
            androidx.security.crypto.EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            androidx.security.crypto.EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (e: Throwable) {
        sp
    }

    fun pref(k: String, d: String): String = sp.getString("pref_" + k, d) ?: d
    fun setPref(k: String, v: String) { sp.edit().putString("pref_" + k, v).apply() }

    var lang: String
        get() = sp.getString("lang", "العربية") ?: "العربية"
        set(v) { sp.edit().putString("lang", v).apply() }

    var activeId: String
        get() = sp.getString("active", "") ?: ""
        set(v) { sp.edit().putString("active", v).apply() }

    var ext: String
        get() = sp.getString("ext", "m3u8") ?: "m3u8"
        set(v) { sp.edit().putString("ext", v).apply() }

    fun playlists(): List<Playlist> {
        val out = ArrayList<Playlist>()
        try {
            var raw = secure.getString("playlists", null)
            if (raw == null) {
                raw = sp.getString("playlists", null)
                if (raw != null && secure !== sp) {
                    secure.edit().putString("playlists", raw).apply()
                    sp.edit().remove("playlists").apply()
                }
            }
            val a = JSONArray(raw ?: "[]")
            for (i in 0 until a.length()) {
                val o = a.getJSONObject(i)
                out.add(
                    Playlist(
                        o.optString("id"), o.optString("name"), o.optString("type"),
                        o.optString("server"), o.optString("user"), o.optString("pass"),
                        o.optString("epg"), o.optString("expires"), o.optLong("lastSync", 0L)
                    )
                )
            }
        } catch (e: Exception) {
        }
        return out
    }

    fun savePlaylists(l: List<Playlist>) {
        val a = JSONArray()
        for (p in l) {
            val o = JSONObject()
            o.put("id", p.id)
            o.put("name", p.name)
            o.put("type", p.type)
            o.put("server", p.server)
            o.put("user", p.user)
            o.put("pass", p.pass)
            o.put("epg", p.epg)
            o.put("expires", p.expires)
            o.put("lastSync", p.lastSync)
            a.put(o)
        }
        secure.edit().putString("playlists", a.toString()).apply()
    }

    fun favorites(): Set<String> = HashSet(sp.getStringSet("favs", emptySet()) ?: emptySet())

    fun saveFavorites(s: Set<String>) {
        sp.edit().putStringSet("favs", HashSet(s)).apply()
    }
}
