package com.example.data.classpack

import java.security.MessageDigest

/**
 * ختم الأصالة: كل ملف يُصدره تطبيق دفتر المعلم (لائحة النتائج Excel أو ملف الكشوف) يحمل توقيعًا رقميًا
 * يُحسب من محتواه. المدير لا يقبل إلا ملفًا توقيعه سليم، فلا يُنتج كشوفًا من ملف كتبه شخص بيده
 * أو عدّله بعد تصديره.
 */
object Authenticity {
    const val XLSX_MARK = "KSIG1"
    const val PKG_MARK = "KSF1:"

    private fun key(): ByteArray {
        val parts = listOf("dafter", "almoallim", "kushuf", "v1", "elyedali", "authentic")
        return parts.joinToString("\u0001") { it.reversed() }.encodeToByteArray()
    }

    private fun sha(b: ByteArray): ByteArray = MessageDigest.getInstance("SHA-256").digest(b)

    private fun hex(b: ByteArray): String {
        val d = "0123456789abcdef"
        val sb = StringBuilder()
        for (x in b) { val v = x.toInt() and 0xFF; sb.append(d[v shr 4]).append(d[v and 15]) }
        return sb.toString()
    }

    /** HMAC-SHA256 كما في RFC 2104. */
    fun hmacHex(message: String): String {
        var k = key()
        if (k.size > 64) k = sha(k)
        val ipad = ByteArray(64) { i -> ((if (i < k.size) k[i].toInt() else 0) xor 0x36).toByte() }
        val opad = ByteArray(64) { i -> ((if (i < k.size) k[i].toInt() else 0) xor 0x5c).toByte() }
        val inner = sha(ipad + message.encodeToByteArray())
        return hex(sha(opad + inner))
    }

    private val numRe = Regex("^-?(0|[1-9]\\d{0,8})(\\.\\d+)?$")

    /** صيغة موحّدة للخلية: مسافات منظمة، والأرقام بلا أصفار زائدة بعد الفاصلة. */
    fun canon(cell: String): String {
        val t = cell.replace(Regex("\\s+"), " ").trim()
        if (t.isEmpty()) return ""
        if (numRe.matches(t) && t.contains('.')) return t.trimEnd('0').trimEnd('.')
        return t
    }

    /**
     * النص الذي يُوقَّع: كل أسطر الرأسية وكل خلايا الجدول (الأسماء والأرقام والدرجات والمعدلات والرتب)،
     * فأي تعديل في الملف بعد تصديره يُبطل الختم. الخلايا الفارغة تُهمل.
     */
    fun payload(top: List<String>, rows: List<List<String>>): String {
        val sb = StringBuilder()
        for (t in top) { val c = canon(t); if (c.isNotEmpty()) sb.append("T").append(c).append('\u001E') }
        sb.append("N").append(rows.size).append('\u001E')
        for (r in rows) {
            val cells = r.map { canon(it) }.filter { it.isNotEmpty() }
            if (cells.isEmpty()) continue
            sb.append("R").append(cells.joinToString("\u001F")).append('\u001E')
        }
        return sb.toString()
    }
}
