package com.waha4k.app

/** Built-in mock catalog + EPG so every screen works out of the box (public test streams). */
object Demo {
    private val streams = listOf(
        "https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_16x9/bipbop_16x9_variant.m3u8",
        "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
    )

    fun catalog(): Catalog {
        val live = ArrayList<Item>()
        var n = 0
        fun add(cat: String, names: List<String>) {
            names.forEach { nm -> n++; live.add(Item("demo_l$n", nm, "", cat, Kind.LIVE, streams[n % 3], epgId = "e$n")) }
        }
        add("beIN SPORTS", listOf("beIN SPORTS 1 UHD", "beIN SPORTS 2 HD", "beIN SPORTS 3 HD", "beIN SPORTS 4 HD", "beIN SPORTS Premium 1", "beIN SPORTS NEWS HD", "beIN SPORTS English 1", "beIN SPORTS Max 2"))
        add("القنوات العربية", listOf("Arabic One HD", "Arabic Drama HD", "Arabic Family", "Arabic Music"))
        add("SSC SPORTS", listOf("SSC 1 HD", "SSC 2 HD", "SSC Extra"))
        add("OSN Network", listOf("OSN Movies HD", "OSN Series HD", "OSN Comedy"))
        add("القنوات الرياضية", listOf("Sports One HD", "Sports Two", "Sports Live 4K"))
        add("قنوات الأفلام", listOf("Cinema Arabia HD", "Action Movies HD", "Classic Cinema"))
        add("القنوات الوثائقية", listOf("Nature World HD", "History Channel", "Planet 4K"))
        add("قنوات الأطفال", listOf("Kids One", "Cartoon Time HD"))
        add("القنوات الإخبارية", listOf("News 24 HD", "World News HD"))

        fun vod(kind: Kind, prefix: String, cats: List<String>, count: Int): List<Item> =
            (1..count).map { i ->
                val q = if (i % 3 == 0) " 4K" else if (i % 2 == 0) " HD" else ""
                Item(
                    "demo_${prefix}$i", "$prefix $i$q", "", cats[i % cats.size], kind, streams[i % 3],
                    sub = "${6 + (i % 4) + i % 10 / 10.0} • ${2018 + i % 7}"
                )
            }
        val movies = vod(Kind.MOVIE, "Movie", listOf("أفلام عربية", "أفلام أجنبية", "أكشن وإثارة", "كوميديا", "دراما", "خيال علمي", "رعب وتشويق", "أفلام وثائقية"), 40)
        val series = vod(Kind.SERIES, "Series", listOf("مسلسلات عربية", "مسلسلات أجنبية", "دراما", "كوميديا"), 24)
        return Catalog(live, movies, series)
    }

    fun epg(c: Catalog): Map<String, List<Prog>> {
        val now = System.currentTimeMillis() / 1000
        val titles = listOf("مباراة اليوم", "الاستوديو التحليلي", "ملخص وأهداف", "برنامج الحصاد", "فيلم السهرة", "نشرة الأخبار")
        val out = HashMap<String, List<Prog>>()
        c.live.forEachIndexed { i, ch ->
            val start = now - 25 * 60 - (i % 5) * 300
            out[ch.id] = (0..3).map { k ->
                val s = start + k * 3600L
                Prog(titles[(i + k) % titles.size], s, s + 3600, "تغطية حية ومباشرة — برنامج تجريبي لعرض دليل البرامج (EPG).")
            }
        }
        return out
    }
}
