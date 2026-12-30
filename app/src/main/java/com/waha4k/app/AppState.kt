package com.waha4k.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.sync.withLock
import androidx.compose.runtime.mutableStateMapOf
import kotlinx.coroutines.launch

enum class Page { WELCOME, HOME, LIVE, MOVIES, SERIES, FAVORITES, SEARCH, SETTINGS, LOGIN, EPG, PLAYER, DETAILS, LANGUAGE, PLAYLISTS, ACCOUNT }

data class PlayTarget(val title: String, val item: Item?, val url: String)

class AppState(ctx: Context, private val scope: CoroutineScope) {
    private val store = Store(ctx)
    private var job: Job? = null

    var page by mutableStateOf(Page.HOME)
    val stack = mutableStateListOf<Page>()
    var lang by mutableStateOf(store.lang)
    var ext by mutableStateOf(store.ext)
    var playlists by mutableStateOf(store.playlists())
    var activeId by mutableStateOf(store.activeId)
    var catalog by mutableStateOf<Catalog?>(null)
    var loading by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var favorites by mutableStateOf(store.favorites())
    var play by mutableStateOf<PlayTarget?>(null)
    var detail by mutableStateOf<Item?>(null)
    var epgItem by mutableStateOf<Item?>(null)
    var query by mutableStateOf("")
    var loginMode by mutableStateOf("xtream")
    var demo by mutableStateOf(false)
    var editId by mutableStateOf<String?>(null)
    var syncing by mutableStateOf(false)
    val syncSteps = mutableStateListOf<String>()
    val prefs = mutableStateMapOf<String, String>()
    fun pref(k: String, d: String): String = prefs[k] ?: store.pref(k, d)
    fun setPref(k: String, v: String) { prefs[k] = v; store.setPref(k, v) }

    fun startDemo() {
        demo = true
        error = null
        loading = false
        val c = Demo.catalog()
        catalog = c
        epgCache.clear()
        epgCache.putAll(Demo.epg(c))
        root(Page.HOME)
    }
    val epgCache = mutableStateMapOf<String, List<Prog>>()
    private val epgSem = Semaphore(4)
    private var xmltv: Map<String, List<Prog>> = emptyMap()
    private var xmltvFor = ""
    private val xmltvLock = kotlinx.coroutines.sync.Mutex()

    val active: Playlist?
        get() = playlists.firstOrNull { it.id == activeId } ?: playlists.firstOrNull()

    fun start() {
        if (playlists.isEmpty()) page = Page.WELCOME else reload()
    }

    fun go(p: Page) {
        if (p == page) return
        stack.add(page)
        page = p
    }

    fun root(p: Page) {
        stack.clear()
        page = p
    }

    fun canBack(): Boolean = stack.isNotEmpty()

    fun back() {
        if (stack.isNotEmpty()) {
            page = stack.removeAt(stack.lastIndex)
        }
    }

    fun reload() {
        val p = active ?: return
        job?.cancel()
        epgCache.clear()
        xmltvFor = ""
        loading = true
        error = null
        syncSteps.clear()
        syncing = true
        job = scope.launch {
            try {
                catalog = Repo.load(p) { syncSteps.add(it) }
                var exp = p.expires
                if (p.type == "xtream") {
                    syncSteps.add("epg")
                    try {
                        exp = Repo.account(p).firstOrNull { it.first == "expires" }?.second ?: exp
                    } catch (e: Exception) {
                    }
                }
                patch(p.id) { it.copy(lastSync = System.currentTimeMillis(), expires = exp) }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                catalog = null
                error = e.message ?: e.toString()
            }
            loading = false
            syncing = false
        }
    }

    fun patch(id: String, f: (Playlist) -> Playlist) {
        val l = playlists.map { if (it.id == id) f(it) else it }
        playlists = l
        store.savePlaylists(l)
    }

    fun updatePlaylist(p: Playlist) {
        patch(p.id) { p }
        editId = null
        if (p.id == activeId) reload()
    }

    fun addPlaylist(p: Playlist) {
        val l = playlists + p
        playlists = l
        store.savePlaylists(l)
        setActive(p.id)
        root(Page.HOME)
    }

    fun setActive(id: String) {
        activeId = id
        store.activeId = id
        catalog = null
        reload()
    }

    fun deletePlaylist(id: String) {
        val l = playlists.filter { it.id != id }
        playlists = l
        store.savePlaylists(l)
        if (activeId == id) {
            catalog = null
            if (l.isEmpty()) {
                activeId = ""
                store.activeId = ""
                root(Page.WELCOME)
            } else {
                setActive(l[0].id)
            }
        }
    }

    fun changeLang(l: String) {
        lang = l
        store.lang = l
    }

    fun changeExt(e: String) {
        ext = e
        store.ext = e
    }

    fun toggleFav(item: Item) {
        val s = if (item.id in favorites) favorites - item.id else favorites + item.id
        favorites = s
        store.saveFavorites(s)
    }

    fun clearFavs() {
        favorites = emptySet()
        store.saveFavorites(emptySet())
    }

    fun open(item: Item) {
        if (demo) { playItem(item); return }
        if (item.kind == Kind.LIVE || (item.kind == Kind.SERIES && item.direct)) {
            playItem(item)
        } else {
            detail = item
            go(Page.DETAILS)
        }
    }

    fun playItem(item: Item) {
        play = PlayTarget(item.name, item, item.playUrl(ext))
        go(Page.PLAYER)
    }

    suspend fun loadEpg(item: Item) {
        val p = active ?: return
        if (pref("auto_epg", "1") == "0") return
        if (p.type == "m3u") {
            if (p.epg.isBlank() || epgCache.containsKey(item.id)) return
            val key = p.id + "|" + p.epg
            val map = xmltvLock.withLock {
                if (xmltvFor != key) {
                    xmltv = try { Repo.xmltv(p) } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        emptyMap()
                    }
                    xmltvFor = key
                }
                xmltv
            }
            epgCache[item.id] = map[item.epgId.lowercase()] ?: map[item.name.trim().lowercase()] ?: emptyList()
            return
        }
        if (p.type != "xtream" || item.epgId.isEmpty() || epgCache.containsKey(item.id)) return
        try {
            val r = epgSem.withPermit { Repo.epg(p, item.epgId, 4) }
            epgCache[item.id] = r
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            epgCache[item.id] = emptyList()
        }
    }

    fun playEpisode(e: Episode) {
        play = PlayTarget(e.title, null, e.url)
        go(Page.PLAYER)
    }
}
