package com.example.ui.utils

import kotlinx.coroutines.IO
import com.example.compat.*
import android.content.Context
import android.net.Uri
import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream
import java.math.BigDecimal
import java.text.Normalizer
import java.util.zip.ZipInputStream

/**
 * استيراد لائحة التلاميذ من أي ملف: PDF (لائحة التطبيق) أو Excel بصيغة xlsx أو CSV/نص.
 * الأعمدة في Excel وCSV تُعرَف من عناوينها (الاسم، الاسم بالفرنسية، الرقم المدرسي، الرقم الوطني، هاتف، الجنس)
 * مهما اختلف ترتيبها. لا إنترنت ولا تغيير في أي بيانات؛ القائمة تُراجَع قبل الحفظ.
 */
object StudentFileImporter {

    fun read(context: Context, uri: Uri): List<ImportedStudent> {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("تعذّر فتح الملف")
        if (bytes.size < 4) throw IllegalStateException("الملف فارغ")
        return when {
            bytes[0] == '%'.code.toByte() && bytes[1] == 'P'.code.toByte() && bytes[2] == 'D'.code.toByte() ->
                StudentPdfImporter.read(context, uri)
            bytes[0] == 'P'.code.toByte() && bytes[1] == 'K'.code.toByte() ->
                fromRows(readXlsx(bytes))
            (bytes[0].toInt() and 0xFF) == 0xD0 && (bytes[1].toInt() and 0xFF) == 0xCF ->
                fromRows(readXls(bytes))
            else -> fromRows(readCsv(bytes))
        }
    }

    /** صفوف الملف الخام (xlsx/xls/csv) كما هي، دون تفسير. PDF غير مدعوم هنا. */
    fun readRows(context: Context, uri: Uri): List<List<String>> {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("تعذّر فتح الملف")
        if (bytes.size < 4) throw IllegalStateException("الملف فارغ")
        return when {
            bytes[0] == '%'.code.toByte() && bytes[1] == 'P'.code.toByte() -> throw IllegalStateException("pdf")
            bytes[0] == 'P'.code.toByte() && bytes[1] == 'K'.code.toByte() -> readXlsx(bytes)
            (bytes[0].toInt() and 0xFF) == 0xD0 && (bytes[1].toInt() and 0xFF) == 0xCF -> readXls(bytes)
            else -> readCsv(bytes)
        }
    }

    // ---------- xls (Excel القديم) ----------

    private fun readXls(bytes: ByteArray): List<List<String>> {
        val wb = jxl.Workbook.getWorkbook(ByteArrayInputStream(bytes))
        try {
            for (s in 0 until wb.numberOfSheets) {
                val sh = wb.getSheet(s)
                if (sh.rows == 0) continue
                val rows = ArrayList<List<String>>()
                for (r in 0 until sh.rows) {
                    val cells = sh.getRow(r)
                    val vals = List(cells.size) { i -> cells[i].contents ?: "" }
                    if (vals.any { it.isNotBlank() }) rows.add(vals)
                }
                if (rows.isNotEmpty()) return rows
            }
        } finally {
            wb.close()
        }
        return emptyList()
    }

    // ---------- xlsx ----------

    private fun readXlsx(bytes: ByteArray): List<List<String>> {
        val entries = HashMap<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zin ->
            var e = zin.nextEntry
            while (e != null) {
                val n = e.name
                if (n == "xl/sharedStrings.xml" || (n.startsWith("xl/worksheets/sheet") && n.endsWith(".xml"))) {
                    entries[n] = zin.readBytes()
                }
                e = zin.nextEntry
            }
        }
        val shared = entries["xl/sharedStrings.xml"]?.let { parseSharedStrings(it) } ?: emptyList()
        val sheetName = entries.keys.filter { it.startsWith("xl/worksheets/") }.sorted().firstOrNull()
            ?: throw IllegalStateException("لا توجد ورقة بيانات في الملف")
        return parseSheet(entries[sheetName]!!, shared)
    }

    private fun parseSharedStrings(data: ByteArray): List<String> {
        val out = ArrayList<String>()
        val p = Xml.newPullParser()
        p.setInput(ByteArrayInputStream(data), "UTF-8")
        var inSi = false
        var inT = false
        val cur = StringBuilder()
        var ev = p.eventType
        while (ev != XmlPullParser.END_DOCUMENT) {
            when (ev) {
                XmlPullParser.START_TAG -> when (p.name) {
                    "si" -> { inSi = true; cur.setLength(0) }
                    "t" -> inT = inSi
                }
                XmlPullParser.TEXT -> if (inT) cur.append(p.text)
                XmlPullParser.END_TAG -> when (p.name) {
                    "t" -> inT = false
                    "si" -> { inSi = false; out.add(cur.toString()) }
                }
            }
            ev = p.next()
        }
        return out
    }

    private fun colIndex(ref: String): Int {
        var n = 0
        for (ch in ref) {
            if (ch in 'A'..'Z') n = n * 26 + (ch - 'A' + 1) else break
        }
        return n - 1
    }

    private fun parseSheet(data: ByteArray, shared: List<String>): List<List<String>> {
        val rows = ArrayList<List<String>>()
        val p = Xml.newPullParser()
        p.setInput(ByteArrayInputStream(data), "UTF-8")
        var row: MutableMap<Int, String>? = null
        var cellCol = 0
        var cellType = ""
        var inV = false
        var inT = false
        val txt = StringBuilder()
        var ev = p.eventType
        while (ev != XmlPullParser.END_DOCUMENT) {
            when (ev) {
                XmlPullParser.START_TAG -> when (p.name) {
                    "row" -> row = HashMap()
                    "c" -> {
                        cellCol = colIndex(p.getAttributeValue(null, "r") ?: "A1")
                        cellType = p.getAttributeValue(null, "t") ?: ""
                        txt.setLength(0)
                    }
                    "v" -> { inV = true; txt.setLength(0) }
                    "t" -> { inT = true; if (cellType == "inlineStr") txt.setLength(0) }
                }
                XmlPullParser.TEXT -> if (inV || inT) txt.append(p.text)
                XmlPullParser.END_TAG -> when (p.name) {
                    "v" -> {
                        inV = false
                        val raw = txt.toString().trim()
                        val v = when (cellType) {
                            "s" -> raw.toIntOrNull()?.let { shared.getOrNull(it) } ?: ""
                            "n", "" -> plainNumber(raw)
                            else -> raw
                        }
                        row?.put(cellCol, v)
                    }
                    "t" -> {
                        inT = false
                        if (cellType == "inlineStr") row?.put(cellCol, txt.toString())
                    }
                    "row" -> {
                        val r = row
                        if (r != null) {
                            val max = (r.keys.maxOrNull() ?: -1) + 1
                            rows.add(List(max) { r[it] ?: "" })
                        }
                        row = null
                    }
                }
            }
            ev = p.next()
        }
        return rows
    }

    private fun plainNumber(raw: String): String {
        if (raw.isEmpty()) return ""
        return try {
            val bd = BigDecimal(raw)
            if (bd.stripTrailingZeros().scale() <= 0) bd.toBigInteger().toString() else raw
        } catch (e: Exception) { raw }
    }

    // ---------- CSV ----------

    private fun readCsv(bytes: ByteArray): List<List<String>> {
        var text = String(bytes, Charsets.UTF_8)
        if (text.contains('�')) text = String(bytes, charset("windows-1256"))
        text = text.removePrefix("﻿")
        val firstLine = text.lineSequence().firstOrNull { it.isNotBlank() } ?: return emptyList()
        val delim = listOf(',', ';', '\t').maxByOrNull { d -> firstLine.count { it == d } } ?: ','
        val rows = ArrayList<List<String>>()
        var cur = ArrayList<String>()
        val sb = StringBuilder()
        var inQ = false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                inQ && c == '"' && i + 1 < text.length && text[i + 1] == '"' -> { sb.append('"'); i++ }
                c == '"' -> inQ = !inQ
                !inQ && c == delim -> { cur.add(sb.toString()); sb.setLength(0) }
                !inQ && (c == '\n' || c == '\r') -> {
                    if (c == '\r' && i + 1 < text.length && text[i + 1] == '\n') i++
                    cur.add(sb.toString()); sb.setLength(0)
                    if (cur.any { it.isNotBlank() }) rows.add(cur)
                    cur = ArrayList()
                }
                else -> sb.append(c)
            }
            i++
        }
        cur.add(sb.toString())
        if (cur.any { it.isNotBlank() }) rows.add(cur)
        return rows
    }

    // ---------- تعرّف الأعمدة ----------

    private fun norm(s: String): String =
        Normalizer.normalize(s, Normalizer.Form.NFKD)
            .replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "")
            .replace(Regex("\\p{Mn}"), "")
            .lowercase()
            .replace(Regex("[\\s_\\-.:/()\\[\\]]"), "")
            .replace("أ", "ا").replace("إ", "ا").replace("آ", "ا").replace("ى", "ي").replace("ة", "ه")

    private data class Cols(
        val name: Int, val french: Int, val school: Int, val national: Int,
        val phone1: Int, val phone2: Int, val gender: Int, val num: Int = -1, val extraName: Int = -1
    )

    private fun detect(header: List<String>): Cols? {
        val h = header.map { norm(it) }
        fun find(pred: (String) -> Boolean, exclude: Set<Int> = emptySet()) =
            h.indices.firstOrNull { it !in exclude && pred(h[it]) } ?: -1
        val french = find({ it.contains("فرنسي") || it.contains("francais") || it.contains("french") || it.contains("nomfr") || it.contains("nomlatin") })
        val school = find({ it.contains("مدرسي") || it.contains("matricule") || it.contains("schoolid") || it.contains("رقمالتلميذ") || it.contains("massar") || it.contains("مسار") || it.startsWith("rim") || it.endsWith("rim") || it.startsWith("n°rim") })
        val national = find({ it.contains("وطني") || it.contains("nni") || it.contains("national") || it.contains("هويه") || it.contains("تعريف") })
        val gender = find({ it.contains("الجنس") || it.contains("جنس") || it.contains("sexe") || it.contains("gender") || it.contains("genre") || it == "sex" || it.contains("النوع") || it == "ج" || it == "m/f" || it == "f/m" || it == "mf" })
        val name = find({
            (it.contains("اسم") || it.contains("nom") || it.contains("name") || it.contains("التلميذ") || it.contains("الطالب")) &&
                !it.contains("فرنسي") && !it.contains("francais") && !it.contains("french") && !it.contains("nomfr")
        }, setOf(french, school, national, gender))
        if (name < 0) return null
        val phones = h.indices.filter { h[it].contains("هاتف") || h[it].contains("tel") || h[it].contains("phone") || h[it].contains("جوال") || h[it].contains("واتس") }
        val p1 = phones.firstOrNull { h[it].contains("1") || h[it].contains("اول") } ?: phones.firstOrNull() ?: -1
        val p2 = phones.firstOrNull { it != p1 && (h[it].contains("2") || h[it].contains("ثاني")) } ?: phones.firstOrNull { it != p1 } ?: -1
        val numHeaders = setOf("رقم", "الرقم", "رقمالنداء", "النداء", "رت", "ترتيب", "الترتيب", "تسلسل", "التسلسل", "n", "no", "num", "numero", "#", "ت", "م")
        val num = h.indices.firstOrNull { it != name && it != school && it != national && (h[it] in numHeaders || h[it].contains("نداء")) } ?: -1
        // عمود اللقب (أو Nom/Prénom) منفصل عن عمود الاسم: يُضمّان في اسم واحد
        val extra = h.indices.firstOrNull { it != name && it != french && it != school && it != national && (
            h[it].contains("لقب") || h[it].contains("famille") || h[it].contains("surname") || h[it].contains("lastname") ||
                (h[it] == "nom" && h[name] == "prenom") || (h[it] == "prenom" && h[name] == "nom")) } ?: -1
        return Cols(name, french, school, national, p1, p2, gender, num, extra)
    }

    private fun digits(s: String) = s.filter { it.isDigit() }

    private val arabicRe = Regex("[\\u0600-\\u06FF]")

    /** هل النص يشبه اسم تلميذ؟ حروف عربية، كلمتان فأكثر، بلا أرقام، وليس عنوان عمود. */
    internal fun looksLikeName(s: String): Boolean {
        val t = s.trim().replace(Regex("\\s+"), " ")
        if (t.length < 5 || !arabicRe.containsMatchIn(t)) return false
        if (!t.contains(' ')) return false
        if (t.any { it.isDigit() }) return false
        // سطور الترويسة مثل «شرف - إخاء - عدالة» و«الإدارة الجهوية للتربية: كوركول» ليست أسماء تلاميذ
        if (t.any { it == ':' || it == '-' || it == '–' || it == '—' || it == '|' }) return false
        val tokens = t.split(' ').map { norm(it) }
        return tokens.none { it in headerWords }
    }

    /** اسم مكتوب بالحروف اللاتينية (فرنسي): كلمتان فأكثر، حروف فقط، وليس عنوان عمود. */
    internal fun looksLikeLatinName(s: String): Boolean {
        val t = s.trim().replace(Regex("\\s+"), " ")
        if (t.length < 5 || !t.contains(' ') || arabicRe.containsMatchIn(t)) return false
        if (t.any { it.isDigit() || it == ':' || it == '/' || it == '|' || it == '@' }) return false
        if (!t.any { it.isLetter() }) return false
        val bad = setOf("nom", "prenom", "date", "naissance", "lieu", "sexe", "classe", "ecole", "ecole", "liste", "eleves", "total", "numero", "telephone", "matricule", "republique", "ministere", "annee", "scolaire")
        return t.split(' ').map { norm(it) }.none { it in bad }
    }

    /** أسطر التذييل والترويسة التي تأتي تحت العناوين (توقيع المدير، مدرسة ...، الإدارة الجهوية ...) وليست أسماء تلاميذ. */
    internal fun isNoiseLine(s: String): Boolean {
        val t = s.trim().replace(Regex("\\s+"), " ")
        if (t.any { it == ':' || it == '|' || it == '/' }) return true
        return t.split(' ').map { norm(it) }.any { it in noiseWords }
    }

    /** صرامة: لا يُقبل إلا ما يشبه اسم تلميذ فعلًا (كلمتان فأكثر، حروف فقط، بلا كلمات ترويسة أو تذييل). */
    internal fun isStudentName(s: String): Boolean {
        val t = s.trim().replace(Regex("\\s+"), " ")
        if (t.length < 5 || !t.contains(' ')) return false
        if (t.any { it.isDigit() }) return false
        if (t.contains(" - ") || t.contains(" – ") || t.contains(" — ")) return false
        if (isNoiseLine(t)) return false
        return t.any { it.isLetter() }
    }

    // كلمات لا تأتي في أسماء الناس عادة (لا نضع هنا مثل «شرف» لأنها قد تكون جزءًا من اسم حقيقي)
    private val noiseWords: Set<String> = listOf(
        "توقيع", "المدير", "المديرة", "ختم", "مدرسة", "المدرسة", "الإدارة", "الجهوية", "الرقم", "المدرسي", "وزارة",
        "الجمهورية", "التربية", "الدراسية", "المجموع", "الإجمالي", "لائحة", "قائمة", "التلاميذ", "الأولاد", "البنات"
    ).map { norm(it) }.toSet()

    private val headerWords: Set<String> = listOf(
        "اسم", "الاسم", "لقب", "اللقب", "الجنس", "جنس", "تاريخ", "الميلاد", "مكان", "المدرسه", "مدرسه", "القسم", "قسم",
        "لايحه", "الجمهوريه", "وزاره", "التربيه", "مفتشيه", "السنه", "الدراسيه", "ولايه", "مقاطعه", "رقم", "المجموع",
        "ملاحظات", "التلاميذ", "التلميذ", "الطالب", "الطلاب", "المعلم", "الفصل", "جدول", "قايمه", "قائمه", "لائحه",
        "شرف", "إخاء", "عدالة", "عدل", "الإدارة", "ادارة", "الجهوية", "الرقم", "المدرسي", "الوطني", "الهاتف", "هاتف", "الصفحة",
        "الإجمالي", "عدد", "الأولاد", "البنات", "ذكور", "إناث", "ختم", "توقيع", "المدير", "الرسمية", "الرسمي", "الموريتانية", "الإسلامية"
    ).map { norm(it) }.toSet()

    private fun fromRows(rows: List<List<String>>): List<ImportedStudent> {
        if (rows.isEmpty()) throw IllegalStateException("الملف فارغ")
        var headerIdx = -1
        var cols: Cols? = null
        for (i in 0 until minOf(rows.size, 15)) {
            // أسطر الرأسية (خلية واحدة طويلة: الجمهورية، الوزارة، المدرسة...) ليست عناوين أعمدة
            val filled = rows[i].filter { it.isNotBlank() }
            if (filled.size == 1 && filled[0].trim().length > 25) continue
            val c = detect(rows[i])
            if (c != null) { headerIdx = i; cols = c; break }
        }
        if (cols == null) {
            // لا توجد عناوين أعمدة: نخمّن عمود الأسماء (أكثر عمود فيه أسماء عربية من كلمتين فأكثر)
            val width = rows.maxOf { it.size }
            val counts = IntArray(width) { c -> rows.count { r -> c < r.size && (looksLikeName(r[c]) || looksLikeLatinName(r[c])) } }
            val best = counts.indices.maxByOrNull { counts[it] } ?: -1
            if (best < 0 || counts[best] < 3) {
                throw IllegalStateException("لم أجد عمود الأسماء في الملف. اجعل أسماء التلاميذ في عمود واحد، ويفضَّل أن يكون الصف الأول عناوين الأعمدة (مثل: الاسم الكامل).")
            }
            val out2 = ArrayList<ImportedStudent>()
            for (r in rows) {
                val nm = if (best < r.size) r[best].trim().replace(Regex("\\s+"), " ") else ""
                if (!looksLikeName(nm) && !looksLikeLatinName(nm)) continue
                out2.add(ImportedStudent(number = out2.size + 1, name = nm))
            }
            return out2
        }
        val out = ArrayList<ImportedStudent>()
        for (i in headerIdx + 1 until rows.size) {
            val r = rows[i]
            fun cell(ix: Int) = if (ix >= 0 && ix < r.size) r[ix].trim() else ""
            val name = (cell(cols.name) + " " + cell(cols.extraName)).replace(Regex("\\s+"), " ").trim()
            if (name.isBlank() || name.all { it.isDigit() }) continue
            // نهاية الجدول: أول سطر تذييل (توقيع، المجموع...) بعد التلاميذ يوقف القراءة فلا يُؤخذ ما تحت الجدول
            if (out.isNotEmpty() && isNoiseLine(name)) break
            if (!isStudentName(name)) continue
            // إذا كان في الملف عمود ترقيم فالتلميذ الحقيقي له رقم؛ أسطر التذييل والترويسة بلا رقم
            out.add(
                ImportedStudent(
                    number = out.size + 1,
                    callNo = digits(cell(cols.num)).toIntOrNull()?.takeIf { it > 0 } ?: 0,
                    name = name,
                    frenchName = cell(cols.french),
                    schoolId = digits(cell(cols.school)),
                    nationalId = digits(cell(cols.national)),
                    phone1 = digits(cell(cols.phone1)),
                    phone2 = digits(cell(cols.phone2)),
                    gender = cell(cols.gender)
                )
            )
        }
        return out
    }
}
