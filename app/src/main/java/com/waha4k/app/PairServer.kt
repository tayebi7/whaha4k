package com.waha4k.app

import java.io.ByteArrayOutputStream
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder

/**
 * Tiny LAN web server used by the "QR Remote" tab: the phone scans the QR code, opens a form
 * served from the TV box and submits the playlist details, which are handed to [onData].
 */
class PairServer(private val code: String, private val onData: (Map<String, String>) -> Unit) {
    @Volatile private var socket: ServerSocket? = null
    var port: Int = 0
        private set

    fun start(): Boolean {
        return try {
            val s = ServerSocket(0)
            socket = s
            port = s.localPort
            Thread {
                while (!s.isClosed) {
                    try {
                        val c = s.accept()
                        Thread { handle(c) }.start()
                    } catch (e: Exception) {
                    }
                }
            }.also { it.isDaemon = true }.start()
            true
        } catch (e: Exception) {
            false
        }
    }

    fun stop() {
        try { socket?.close() } catch (e: Exception) { }
    }

    private fun handle(c: Socket) {
        try {
            c.soTimeout = 5000
            val inp = c.getInputStream()
            val head = ByteArrayOutputStream()
            var last4 = 0
            while (head.size() < 16384) {
                val b = inp.read()
                if (b < 0) break
                head.write(b)
                last4 = (last4 shl 8) or b
                if (last4 == 0x0D0A0D0A) break
            }
            val h = head.toString("UTF-8")
            val first = h.lineSequence().firstOrNull() ?: ""
            var len = 0
            for (line in h.lineSequence()) {
                if (line.lowercase().startsWith("content-length:")) len = line.substringAfter(':').trim().toIntOrNull() ?: 0
            }
            val out = c.getOutputStream()
            if (first.startsWith("POST")) {
                val buf = ByteArray(minOf(len, 8192))
                var n = 0
                while (n < buf.size) {
                    val r = inp.read(buf, n, buf.size - n)
                    if (r < 0) break
                    n += r
                }
                val m = HashMap<String, String>()
                for (kv in String(buf, 0, n, Charsets.UTF_8).split('&')) {
                    val i = kv.indexOf('=')
                    if (i > 0) m[URLDecoder.decode(kv.substring(0, i), "UTF-8")] = URLDecoder.decode(kv.substring(i + 1), "UTF-8")
                }
                if (m["code"] == code) {
                    onData(m)
                    reply(out, page("<h2>✔ Sent to TV / تم الإرسال إلى التلفاز</h2>"))
                } else {
                    reply(out, page("<h2>✘ Wrong code / رمز خاطئ</h2>"))
                }
            } else {
                reply(out, form())
            }
            out.flush()
        } catch (e: Exception) {
        } finally {
            try { c.close() } catch (e: Exception) { }
        }
    }

    private fun reply(out: java.io.OutputStream, html: String) {
        val b = html.toByteArray(Charsets.UTF_8)
        out.write(("HTTP/1.1 200 OK\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: " + b.size + "\r\nConnection: close\r\n\r\n").toByteArray())
        out.write(b)
    }

    private fun page(body: String) =
        "<!doctype html><html><head><meta charset=utf-8><meta name=viewport content='width=device-width,initial-scale=1'>" +
            "<style>body{font-family:sans-serif;background:#050B18;color:#fff;padding:16px;max-width:480px;margin:auto}" +
            "input,select{width:100%;padding:12px;margin:4px 0 12px;border-radius:8px;border:1px solid #1EA7FF;background:#0C1B33;color:#fff;box-sizing:border-box}" +
            "button{width:100%;padding:14px;border:0;border-radius:8px;background:#F5B82E;font-weight:bold;font-size:16px}h2{color:#F5B82E}</style></head><body>" +
            body + "</body></html>"

    private fun form() = page(
        "<h2>WHAHA 4K</h2><form method=post><input type=hidden name=code value='$code'>" +
            "Type / النوع<select name=type><option value=xtream>Xtream Codes</option><option value=m3u>M3U</option></select>" +
            "Name / الاسم<input name=name>" +
            "Server or M3U URL / السيرفر أو رابط M3U<input name=url type=url>" +
            "Port / المنفذ<input name=port inputmode=numeric>" +
            "Username / المستخدم<input name=user autocapitalize=off>" +
            "Password / كلمة المرور<input name=pass type=password>" +
            "EPG URL (optional / اختياري)<input name=epg type=url>" +
            "<button>Send to TV / إرسال</button></form>"
    )

    companion object {
        fun localIp(): String {
            try {
                val ifs = NetworkInterface.getNetworkInterfaces()
                while (ifs.hasMoreElements()) {
                    val ni = ifs.nextElement()
                    if (ni.isLoopback || !ni.isUp) continue
                    val ads = ni.inetAddresses
                    while (ads.hasMoreElements()) {
                        val a = ads.nextElement()
                        if (a is Inet4Address && !a.isLoopbackAddress) return a.hostAddress ?: ""
                    }
                }
            } catch (e: Exception) {
            }
            return ""
        }
    }
}
