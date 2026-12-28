package com.example.ui.utils

import kotlinx.coroutines.IO
import com.example.compat.*
import android.content.Context
import android.net.Uri
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.tom_roush.pdfbox.text.TextPosition
import java.text.Normalizer

/** تلميذ مقروء من لائحة PDF (اللائحة الرسمية التي يسحبها التطبيق). */
data class ImportedStudent(
    val number: Int,
    val name: String,
    val frenchName: String = "",
    val schoolId: String = "",
    val nationalId: String = "",
    val phone1: String = "",
    val phone2: String = "",
    val gender: String = "",
    /** رقم النداء كما هو مكتوب في الملف نفسه؛ 0 = الملف لا يحتوي أرقام نداء */
    val callNo: Int = 0
)

/**
 * يقرأ لائحة التلاميذ من ملف PDF نصي (غير ممسوح ضوئياً) بالاعتماد على مواضع الحروف في الصفحة،
 * دون إنترنت. لا يغيّر أي بيانات؛ يُرجع القائمة فقط ليراجعها المستخدم قبل الحفظ.
 */
object StudentPdfImporter {

    private class Glyph(val t: String, val x0: Float, val x1: Float, val y: Float)

    private class GlyphStripper : PDFTextStripper() {
        val glyphs = ArrayList<Glyph>()
        override fun processTextPosition(text: TextPosition) {
            val u = text.unicode ?: return
            if (u.isBlank()) return
            val x0 = text.xDirAdj
            glyphs.add(Glyph(Normalizer.normalize(u, Normalizer.Form.NFKC), x0, x0 + text.widthDirAdj, text.yDirAdj))
        }
        override fun writeString(text: String?, textPositions: MutableList<TextPosition>?) { /* لا نحتاج النص المجمّع */ }
    }

    /** حروف مرسومة مرتين في الموضع نفسه (تكرار في بعض ملفات PDF) تُحذف حتى لا تتكرر الحروف في الأسماء. */
    private fun dedupe(gl: List<Glyph>): List<Glyph> {
        val kept = ArrayList<Glyph>()
        val grid = HashMap<String, MutableList<Glyph>>()
        for (g in gl.sortedWith(compareBy({ it.y }, { it.x0 }))) {
            val by = Math.round(g.y / 2f)
            val w = (g.x1 - g.x0).coerceAtLeast(1f)
            var dup = false
            for (dy in -1..1) {
                val l = grid["${g.t}|${by + dy}"] ?: continue
                if (l.any { Math.abs(it.y - g.y) < 1.2f && Math.abs(it.x0 - g.x0) < w * 0.45f }) { dup = true; break }
            }
            if (dup) continue
            kept.add(g)
            grid.getOrPut("${g.t}|$by") { ArrayList() }.add(g)
        }
        return kept
    }

    private val arabic = Regex("[\\u0600-\\u06FF]")
    private val latin = Regex("[A-Za-z]")

    fun read(context: Context, uri: Uri): List<ImportedStudent> {
        PDFBoxResourceLoader.init(context.applicationContext)
        val out = ArrayList<ImportedStudent>()
        val generic = ArrayList<ImportedStudent>()
        context.contentResolver.openInputStream(uri)?.use { ins ->
            val doc = PDDocument.load(ins)
            try {
                // لائحة صدّرها التطبيق: بياناتها الدقيقة مخبّأة فيها بحروف لاتينية، فنقرأ منها الأسماء سليمة
                // (استخراج الحروف العربية من PDF قد يتلف الأسماء ويُدخل أسطر الرأسية)
                var fullText = ""
                try {
                    fullText = PDFTextStripper().getText(doc)
                    val payload = com.example.ui.utils.ClassListPayload.parse(fullText)
                    if (payload != null && payload.students.isNotEmpty()) {
                        return payload.students.mapIndexed { i, st ->
                            ImportedStudent(
                                number = i + 1, name = st.name, frenchName = st.frenchName,
                                schoolId = st.schoolId, nationalId = st.nationalId,
                                phone1 = st.parentPhone1, phone2 = st.parentPhone2,
                                gender = st.gender, callNo = i + 1
                            )
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                // لائحة من التطبيق لكن بلا البيانات الدقيقة (نسخة قديمة): الأسماء العربية ستُقرأ مشوّهة، فلا نرفع أسماء خاطئة
                val low = fullText.lowercase()
                val low2 = low.reversed()
                val appList = listOf("liste des", "n° national", "nom en fran", "signature de").any { low.contains(it) || low2.contains(it) }
                if (appList) {
                    throw IllegalStateException(
                        "هذه لائحة سُحبت من نسخة قديمة من التطبيق، ولا تحمل البيانات الدقيقة للأسماء العربية، " +
                        "فلو رُفعت لظهرت الأسماء مشوّهة. حدّث التطبيق في الهاتف الذي سُحبت منه ثم أعد سحب اللائحة وارفعها."
                    )
                }
                for (p in 1..doc.numberOfPages) {
                    val st = GlyphStripper()
                    st.startPage = p
                    st.endPage = p
                    st.getText(doc)
                    val pageW = doc.getPage(p - 1).mediaBox.width
                    val gl = dedupe(st.glyphs)
                    out.addAll(parsePage(gl, pageW))
                    generic.addAll(parseGeneric(gl))
                }
            } finally {
                doc.close()
            }
        }
        if (out.isNotEmpty()) return out
        // ملف PDF من مصدر آخر (غير لائحة التطبيق): قراءة عامة، والمراجعة قبل الحفظ تصحّح الأخطاء
        // أسطر الرأسية وعناوين الأعمدة تسبق أول سطر فيه أرقام (مدرسي/وطني): نحذفها إن كان في الملف أسطر بأرقام
        val firstWithIds = generic.indexOfFirst { it.schoolId.isNotBlank() || it.nationalId.isNotBlank() }
        val trimmed = if (firstWithIds > 0 && generic.count { it.schoolId.isNotBlank() || it.nationalId.isNotBlank() } >= 3)
            generic.drop(firstWithIds) else generic
        return trimmed.mapIndexed { i, s -> s.copy(number = i + 1) }
    }

    /** قراءة عامة: كل سطر فيه خلية عربية تشبه اسماً (كلمتان فأكثر) يُعدّ تلميذاً. */
    private fun parseGeneric(all: List<Glyph>): List<ImportedStudent> {
        if (all.isEmpty()) return emptyList()
        val sorted = all.sortedBy { it.y }
        val lines = ArrayList<MutableList<Glyph>>()
        for (g in sorted) {
            if (lines.isNotEmpty() && Math.abs(g.y - lines.last().first().y) < 4f) lines.last().add(g)
            else lines.add(mutableListOf(g))
        }
        val result = ArrayList<ImportedStudent>()
        for (line in lines) {
            val band = line.sortedByDescending { it.x1 }
            val cells = ArrayList<StringBuilder>()
            var prev: Glyph? = null
            for (g in band) {
                val gap = if (prev == null) 0f else prev.x0 - g.x1
                if (prev == null || gap > 9f) cells.add(StringBuilder(g.t))
                else {
                    if (gap > 1.0f) cells.last().append(' ')
                    cells.last().append(g.t)
                }
                prev = g
            }
            var name = ""
            var french = ""
            val digits = ArrayList<String>()
            for (sb in cells) {
                val raw = sb.toString().trim()
                when {
                    name.isEmpty() && StudentFileImporter.looksLikeName(raw) -> name = raw
                    latin.containsMatchIn(raw) -> if (french.isEmpty()) french = raw.reversed().trim()
                    raw.all { it.isDigit() || it == ' ' } -> {
                        val d = raw.reversed().filter { it.isDigit() }
                        if (d.length in 6..14) digits.add(d)
                    }
                }
            }
            if (name.isBlank()) continue
            val nIdx = digits.indexOfFirst { it.length in 9..10 }
            var school = ""
            var national = ""
            val phones = ArrayList<String>()
            if (nIdx >= 0) {
                national = digits[nIdx]
                if (nIdx >= 1 && digits[nIdx - 1].length in 6..8) school = digits[nIdx - 1]
                for (k in nIdx + 1 until digits.size) if (digits[k].length == 8) phones.add(digits[k])
            } else {
                if (digits.isNotEmpty() && digits[0].length in 6..8) school = digits[0]
                for (k in 1 until digits.size) if (digits[k].length == 8) phones.add(digits[k])
            }
            result.add(
                ImportedStudent(
                    number = result.size + 1, name = name, frenchName = french,
                    schoolId = school, nationalId = national,
                    phone1 = phones.getOrElse(0) { "" }, phone2 = phones.getOrElse(1) { "" }
                )
            )
        }
        return result
    }

    private fun parsePage(all: List<Glyph>, pageW: Float): List<ImportedStudent> {
        // عمود الرقم: أرقام عند الحافة اليمنى للجدول
        val numCol = all.filter { it.x1 >= pageW * 0.94f && it.x1 <= pageW * 0.965f && it.t.all { c -> c.isDigit() } }
            .sortedBy { it.y }
        val numRows = ArrayList<MutableList<Glyph>>()
        for (g in numCol) {
            if (numRows.isNotEmpty() && Math.abs(g.y - numRows.last().first().y) < 3f) numRows.last().add(g)
            else numRows.add(mutableListOf(g))
        }
        data class NR(val v: Int, val y: Float)
        var rows = numRows.mapNotNull { r ->
            val s = r.sortedByDescending { it.x1 }.reversed().joinToString("") { it.t }
            s.toIntOrNull()?.let { NR(it, r.map { g -> g.y }.average().toFloat()) }
        }
        var bodyLimit = pageW * 0.94f
        var nameMinX = pageW * 0.75f
        if (rows.size < 3) {
            // تخطيط آخر للجدول (هوامش مختلفة): نبحث عن عمود أرقام متتابعة 1،2،3… في أي موضع
            val digitGl = all.filter { it.t.length == 1 && it.t[0].isDigit() }.sortedBy { it.y }
            val dRows = ArrayList<MutableList<Glyph>>()
            for (g in digitGl) {
                if (dRows.isNotEmpty() && Math.abs(g.y - dRows.last().first().y) < 3f) dRows.last().add(g)
                else dRows.add(mutableListOf(g))
            }
            class Tok(val v: Int, val y: Float, val cx: Float, val x0: Float)
            val toks = ArrayList<Tok>()
            for (r in dRows) {
                val sorted = r.sortedBy { it.x0 }
                var cur = ArrayList<Glyph>()
                fun flush() {
                    if (cur.isNotEmpty()) {
                        val txt = cur.sortedByDescending { it.x1 }.joinToString("") { it.t }
                        if (txt.length <= 3) txt.toIntOrNull()?.let { v ->
                            toks.add(Tok(v, cur.map { it.y }.average().toFloat(), (cur.minOf { it.x0 } + cur.maxOf { it.x1 }) / 2, cur.minOf { it.x0 }))
                        }
                    }
                    cur = ArrayList()
                }
                for (g in sorted) {
                    if (cur.isNotEmpty() && g.x0 - cur.last().x1 > 2f) flush()
                    cur.add(g)
                }
                flush()
            }
            var best: List<Tok> = emptyList()
            for (t in toks) {
                val cl = toks.filter { Math.abs(it.cx - t.cx) <= 10f }
                val set = cl.map { it.v }.toSet()
                val seq = cl.filter { (it.v - 1) in set || (it.v + 1) in set }
                if (seq.size > best.size) best = seq
            }
            if (best.size >= 3) {
                rows = best.map { NR(it.v, it.y) }
                bodyLimit = best.minOf { it.x0 }
                nameMinX = 0f
            }
        }
        // نبقي الأرقام المتتابعة فقط (تجاهل أرقام شاردة في الترويسة)
        val vals = rows.map { it.v }.toSet()
        rows = rows.filter { (it.v - 1) in vals || (it.v + 1) in vals }
        // عند التكرار نأخذ الأدنى في الصفحة
        rows = rows.groupBy { it.v }.map { e -> e.value.maxByOrNull { it.y }!! }.sortedBy { it.y }
        if (rows.isEmpty()) return emptyList()

        val spacing = if (rows.size > 1) rows.zipWithNext { a, b -> b.y - a.y }.sorted()[(rows.size - 1) / 2] else 24f
        val body = all.filter { it.x1 < bodyLimit }
        val result = ArrayList<ImportedStudent>()
        rows.forEachIndexed { i, r ->
            val lo = if (i > 0) (rows[i - 1].y + r.y) / 2 else r.y - spacing / 2
            val hi = if (i + 1 < rows.size) (r.y + rows[i + 1].y) / 2 else r.y + spacing / 2
            val band = body.filter { it.y >= lo && it.y < hi }.sortedByDescending { it.x1 }
            if (band.isEmpty()) return@forEachIndexed

            // تقسيم إلى خلايا حسب الفراغات الكبيرة، ومسافات بين الكلمات حسب الفراغات الصغيرة
            val cells = ArrayList<StringBuilder>()
            val cellX = ArrayList<Float>()
            var prev: Glyph? = null
            for (g in band) {
                val gap = if (prev == null) 0f else prev.x0 - g.x1
                if (prev == null || gap > 9f) {
                    cells.add(StringBuilder(g.t)); cellX.add(g.x1)
                } else {
                    if (gap > 1.0f) cells.last().append(' ')
                    cells.last().append(g.t)
                }
                prev = g
            }
            var name = ""
            var french = ""
            val digits = ArrayList<String>()
            cells.forEachIndexed { idx, sb ->
                val raw = sb.toString()
                when {
                    name.isEmpty() && arabic.containsMatchIn(raw) && cellX[idx] > nameMinX -> name = raw.trim()
                    latin.containsMatchIn(raw) -> french = raw.reversed().trim()
                    raw.all { it.isDigit() || it == ' ' } -> {
                        val d = raw.reversed().filter { it.isDigit() }
                        if (d.length in 6..14) digits.add(d)
                    }
                }
            }
            if (name.isBlank() || !StudentFileImporter.isStudentName(name)) return@forEachIndexed

            // الرقم الوطني 9–10 أرقام؛ الرقم المدرسي قبله (6–8)؛ الهواتف 8 أرقام بعده
            val nIdx = digits.indexOfFirst { it.length in 9..10 }
            var school = ""
            var national = ""
            val phones = ArrayList<String>()
            if (nIdx >= 0) {
                national = digits[nIdx]
                if (nIdx >= 1 && digits[nIdx - 1].length in 6..8) school = digits[nIdx - 1]
                for (k in nIdx + 1 until digits.size) if (digits[k].length == 8) phones.add(digits[k])
            } else {
                if (digits.isNotEmpty() && digits[0].length in 6..8) school = digits[0]
                for (k in 1 until digits.size) if (digits[k].length == 8) phones.add(digits[k])
            }
            result.add(
                ImportedStudent(
                    number = r.v, callNo = r.v, name = name, frenchName = french,
                    schoolId = school, nationalId = national,
                    phone1 = phones.getOrElse(0) { "" }, phone2 = phones.getOrElse(1) { "" }
                )
            )
        }
        return result
    }
}
