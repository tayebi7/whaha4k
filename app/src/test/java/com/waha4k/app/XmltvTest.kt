package com.waha4k.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class XmltvTest {
    private val xml = """<?xml version="1.0" encoding="UTF-8"?>
<tv>
 <channel id="News.1"><display-name>News One</display-name></channel>
 <programme start="20261230100000 +0000" stop="20261230110000 +0000" channel="News.1"><title>Morning</title><desc>First</desc></programme>
 <programme start="20261230110000 +0000" stop="20261230120000 +0000" channel="News.1"><title>Noon</title></programme>
 <programme start="20261230090000" stop="20261230093000" channel="Other"><title>Old</title></programme>
</tv>"""

    @Test fun parses_channels_and_times() {
        val now = 1798624800L // 2026-12-30 10:00:00 UTC
        val m = Xmltv.parse(xml.byteInputStream(), now - 600)
        val l = m["news.1"]!!
        assertEquals(2, l.size)
        assertEquals("Morning", l[0].title)
        assertEquals(now, l[0].start)
        assertEquals(now + 3600, l[0].end)
        assertEquals("First", l[0].desc)
        assertTrue(m.containsKey("news one"))
        assertTrue(!m.containsKey("other"))
    }

    @Test fun parses_gzip() {
        val bos = java.io.ByteArrayOutputStream()
        java.util.zip.GZIPOutputStream(bos).use { it.write(xml.toByteArray()) }
        val m = Xmltv.parse(bos.toByteArray().inputStream(), 1798624800L - 600)
        assertEquals(2, m["news.1"]!!.size)
    }
}
