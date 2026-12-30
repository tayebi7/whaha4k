package com.waha4k.app

import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.InputStream
import java.io.PushbackInputStream
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.zip.GZIPInputStream

/** XMLTV guide reader (plain or .gz). Keeps only programmes around "now" so big guides stay small in memory. */
object Xmltv {
    fun parse(raw: InputStream, nowSec: Long, horizonSec: Long = 24 * 3600L, perChannel: Int = 12): Map<String, List<Prog>> {
        val pb = PushbackInputStream(raw, 2)
        val b0 = pb.read()
        val b1 = pb.read()
        if (b1 >= 0) pb.unread(b1)
        if (b0 >= 0) pb.unread(b0)
        val input: InputStream = if (b0 == 0x1f && b1 == 0x8b) GZIPInputStream(pb) else pb

        val withZone = SimpleDateFormat("yyyyMMddHHmmss Z", Locale.US)
        val noZone = SimpleDateFormat("yyyyMMddHHmmss", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        fun time(s: String?): Long {
            val t = s?.trim().orEmpty()
            if (t.length < 14) return 0L
            return try {
                (if (t.length > 14) withZone.parse(t) else noZone.parse(t))?.time?.div(1000L) ?: 0L
            } catch (e: Exception) {
                0L
            }
        }

        val out = HashMap<String, ArrayList<Prog>>()
        val names = HashMap<String, String>()
        val p = XmlPullParserFactory.newInstance().newPullParser()
        p.setInput(input, null)
        var channel = ""
        var start = 0L
        var stop = 0L
        var title = ""
        var desc = ""
        var inProg = false
        var curChannelId = ""
        var ev = p.eventType
        while (ev != XmlPullParser.END_DOCUMENT) {
            if (ev == XmlPullParser.START_TAG) {
                when (p.name) {
                    "channel" -> curChannelId = (p.getAttributeValue(null, "id") ?: "").lowercase()
                    "display-name" -> if (!inProg && curChannelId.isNotEmpty()) {
                        val n = p.nextText().trim().lowercase()
                        if (n.isNotEmpty() && !names.containsKey(n)) names[n] = curChannelId
                    }
                    "programme" -> {
                        inProg = true
                        channel = (p.getAttributeValue(null, "channel") ?: "").lowercase()
                        start = time(p.getAttributeValue(null, "start"))
                        stop = time(p.getAttributeValue(null, "stop"))
                        title = ""
                        desc = ""
                    }
                    "title" -> if (inProg && title.isEmpty()) title = p.nextText().trim()
                    "desc" -> if (inProg && desc.isEmpty()) desc = p.nextText().trim()
                }
            } else if (ev == XmlPullParser.END_TAG) {
                if (p.name == "programme" && inProg) {
                    inProg = false
                    if (channel.isNotEmpty() && stop > nowSec && start < nowSec + horizonSec && title.isNotEmpty()) {
                        out.getOrPut(channel) { ArrayList() }.add(Prog(title, start, stop, desc))
                    }
                } else if (p.name == "channel") {
                    curChannelId = ""
                }
            }
            ev = p.next()
        }
        val res = HashMap<String, List<Prog>>()
        for ((k, v) in out) res[k] = v.sortedBy { it.start }.take(perChannel)
        // channels can also be looked up by their display name
        for ((n, id) in names) if (!res.containsKey(n) && res.containsKey(id)) res[n] = res[id]!!
        return res
    }
}
