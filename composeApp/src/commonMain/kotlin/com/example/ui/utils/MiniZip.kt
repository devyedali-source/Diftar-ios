package com.example.ui.utils

/** ضغط ZIP بسيط (بلا ضغط فعلي) بكود Kotlin خالص، لبناء ملفات xlsx على أندرويد والآيفون معًا. */
object MiniZip {
    private val table = IntArray(256) {
        var c = it
        repeat(8) { c = if (c and 1 != 0) (c ushr 1) xor 0xEDB88320.toInt() else c ushr 1 }
        c
    }

    private fun crc32(b: ByteArray): Int {
        var c = -1
        for (x in b) c = table[(c xor x.toInt()) and 0xFF] xor (c ushr 8)
        return c.inv()
    }

    private class Buf {
        var a = ByteArray(1024)
        var n = 0
        private fun ensure(k: Int) { if (n + k > a.size) a = a.copyOf(maxOf(a.size * 2, n + k)) }
        fun b(v: Int) { ensure(1); a[n++] = v.toByte() }
        fun s(v: Int) { b(v); b(v ushr 8) }
        fun i(v: Int) { s(v); s(v ushr 16) }
        fun bytes(x: ByteArray) { ensure(x.size); x.copyInto(a, n); n += x.size }
        fun out() = a.copyOf(n)
    }

    fun zip(files: List<Pair<String, ByteArray>>): ByteArray {
        val out = Buf()
        val central = Buf()
        for ((name, data) in files) {
            val nameB = name.encodeToByteArray()
            val crc = crc32(data)
            val offset = out.n
            out.i(0x04034b50); out.s(20); out.s(0x0800); out.s(0); out.s(0); out.s(33)
            out.i(crc); out.i(data.size); out.i(data.size); out.s(nameB.size); out.s(0)
            out.bytes(nameB); out.bytes(data)
            central.i(0x02014b50); central.s(20); central.s(20); central.s(0x0800); central.s(0); central.s(0); central.s(33)
            central.i(crc); central.i(data.size); central.i(data.size); central.s(nameB.size)
            central.s(0); central.s(0); central.s(0); central.s(0); central.i(0); central.i(offset)
            central.bytes(nameB)
        }
        val cd = central.out()
        val cdOffset = out.n
        out.bytes(cd)
        out.i(0x06054b50); out.s(0); out.s(0); out.s(files.size); out.s(files.size)
        out.i(cd.size); out.i(cdOffset); out.s(0)
        return out.out()
    }
}
