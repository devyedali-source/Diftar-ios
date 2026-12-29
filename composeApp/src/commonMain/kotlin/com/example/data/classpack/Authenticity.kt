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
     * النص الذي يُوقَّع: سطر الفصل ثم صفوف الجدول (الخلايا الفارغة تُهمل). تُستثنى أعمدة هوية التلميذ
     * (الاسم والرقم المدرسي والوطني) حتى يستطيع المعلم تصحيح اسم دون كسر الختم، أما الدرجات والمعدلات
     * والرتب وعناوين المواد ونقاطها فأي تعديل فيها يُبطل الختم. rows[0] هو صف العناوين.
     */
    fun payload(termLine: String, rows: List<List<String>>): String {
        val sb = StringBuilder()
        sb.append("T").append(canon(termLine)).append('\u001E')
        val header = rows.firstOrNull().orEmpty()
        val skip = header.indices.filter { i ->
            val h = header[i]
            h.contains("الاسم") || h.contains("الرقم المدرسي") || h.contains("الرقم الوطني") || h.contains("RIM") || h.contains("NNI")
        }.toSet()
        sb.append("N").append(rows.size).append('\u001E')
        for (r in rows) {
            val cells = r.mapIndexedNotNull { i, c -> if (i in skip) null else canon(c).takeIf { it.isNotEmpty() } }
            if (cells.isEmpty()) continue
            sb.append("R").append(cells.joinToString("\u001F")).append('\u001E')
        }
        return sb.toString()
    }
}
