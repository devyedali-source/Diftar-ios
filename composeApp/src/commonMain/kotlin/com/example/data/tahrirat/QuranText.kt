package com.example.data.tahrirat

import kotlinx.coroutines.IO
import com.example.compat.*
import android.content.Context

/**
 * نص المصحف (رواية حفص، الرسم العثماني مشكولًا) المحفوظ في assets/doc/quran.txt (سطر لكل آية: السورة|الآية|النص)،
 * لتُدرَج الآيات في «تحريراتي» كما في المصحف، لا يكتبها الأستاذ بيده.
 */
object QuranText {
    @Volatile private var verses: Map<Int, List<String>>? = null
    @Volatile private var names: List<String>? = null

    private fun load(context: Context): Map<Int, List<String>> = verses ?: synchronized(this) {
        verses ?: run {
            val m = HashMap<Int, MutableList<String>>()
            context.assets.open("doc/quran.txt").bufferedReader(Charsets.UTF_8).useLines { seq ->
                seq.forEach { line ->
                    val p = line.split('|', limit = 3)
                    if (p.size == 3) p[0].toIntOrNull()?.let { s -> m.getOrPut(s) { ArrayList() }.add(p[2]) }
                }
            }
            m.also { verses = it }
        }
    }

    /** أسماء السور الـ114 بترتيب المصحف. */
    fun suraNames(context: Context): List<String> = names ?: synchronized(this) {
        names ?: context.assets.open("doc/suras.txt").bufferedReader(Charsets.UTF_8).readLines()
            .map { it.trim() }.filter { it.isNotEmpty() }.also { names = it }
    }

    fun ayahCount(context: Context, sura: Int): Int = load(context)[sura]?.size ?: 0

    /** الآيات من a1 إلى a2 في السورة، أو قائمة فارغة إن كان المرجع خارج المصحف. */
    fun ayat(context: Context, sura: Int, a1: Int, a2: Int): List<Pair<Int, String>> {
        val list = load(context)[sura] ?: return emptyList()
        if (a1 < 1 || a2 < a1 || a2 > list.size) return emptyList()
        return (a1..a2).map { it to list[it - 1] }
    }

    /** مراجع [[قرآن: س:آ-آ]] في نص الورقة. */
    /** مراجع الآيات في ورقة المحرر: data-ref="س:آ-آ". */
    val REF_HTML = Regex("""data-ref="(\d+:\d+-\d+)"""")

    val REF = Regex("""\[\[\s*(?:قرآن|القرآن|coran|quran)\s*:\s*(\d+)\s*:\s*(\d+)(?:\s*-\s*(\d+))?\s*]]""", RegexOption.IGNORE_CASE)
}
