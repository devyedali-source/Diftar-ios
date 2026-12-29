package com.example.data.classpack

import android.content.Context
import android.net.Uri
import com.example.data.models.ClassSection
import com.example.data.models.Grade
import com.example.data.models.GradeAbsence
import com.example.data.models.Student
import com.example.data.models.Subject
import com.example.ui.utils.StudentFileImporter

sealed class ListParse {
    class Ok(val pkg: ClassPackage) : ListParse()
    class Incomplete(val reasons: List<String>) : ListParse()
}

/**
 * يقرأ «لائحة النتائج التفصيلية» (Excel) التي سحبها المعلم، فإن كانت مكتملة (الرأسية، المواد بنقاطها،
 * درجات كل تلميذ، المعدل والرتبة) يحوّلها إلى قسم مستلَم بمعدلاتها ورتبها كما هي دون إعادة حساب.
 * وإلا يُرجع أسباب النقص ولا يُنشأ شيء.
 */
object DetailedListImporter {
    const val NOT_AUTHENTIC = "هذا الملف لم يصدر من تطبيق دفتر المعلم أو عُدِّل بعد تصديره. المقبول فقط ملف Excel الذي يسحبه المعلم من التطبيق دون تعديل."

    fun read(context: Context, uri: Uri): ListParse {
        val rows = try { StudentFileImporter.readRows(context, uri) } catch (e: Exception) {
            return if (e.message == "pdf") ListParse.Incomplete(listOf("ملف PDF لا يمكن التأكد من قراءته بدقة. اطلب من المعلم إرسال اللائحة بصيغة Excel (زر Excel في سحب اللائحة)."))
            else ListParse.Incomplete(listOf("تعذّرت قراءة الملف"))
        }
        val parsed = parseRows(rows)
        if (parsed is ListParse.Ok && parsed.pkg.mergeTerm == 3) {
            // الفصل الثالث يحتاج معلومات الفصلين السابقين: يجب أن يكونا مستلمين لهذا القسم من قبل
            val p = context.getSharedPreferences(ClassPackageManager.PREFS, Context.MODE_PRIVATE)
            val cid = p.getLong("rcv_map_${parsed.pkg.packageId}", -1L)
            val missing = (1..2).filter { cid < 0 || !p.contains("rcv_${cid}_lst_$it") }
            if (missing.isNotEmpty()) return ListParse.Incomplete(listOf(
                "لائحة الفصل الثالث تحتاج معلومات الفصلين السابقين؛ استلم أولًا " +
                    missing.joinToString(" و") { if (it == 1) "لائحة الفصل الأول" else "لائحة الفصل الثاني" } + " لهذا القسم"))
        }
        return parsed
    }

    private fun sp(s: String) = s.replace(Regex("\\s+"), " ").trim()

    fun parseRows(raw: List<List<String>>): ListParse {
        val rows = raw.map { r -> r.map { it.trim() } }
        val hi = rows.indexOfFirst { r -> r.any { it.contains("الاسم") } && r.any { it.contains("المعدل") } }
        if (hi < 0) return ListParse.Incomplete(listOf("هذا الملف ليس لائحة النتائج التفصيلية"))
        val top = rows.take(hi).map { r -> sp(r.firstOrNull { it.isNotBlank() }.orEmpty()) }.filter { it.isNotBlank() }
        val why = ArrayList<String>()

        // ختم الأصالة: لا يُقبل إلا ملف صدر من تطبيق دفتر المعلم ولم يُعدَّل بعد تصديره
        val sigIdx = rows.indexOfLast { it.firstOrNull().orEmpty() == Authenticity.XLSX_MARK }
        val sigVal = if (sigIdx > hi) rows[sigIdx].getOrNull(1).orEmpty().trim() else ""
        val body = rows.subList(hi, if (sigIdx > hi) sigIdx else rows.size)
        if (sigVal.isEmpty() || sigVal != Authenticity.hmacHex(Authenticity.payload(top.lastOrNull { it.contains("لائحة النتائج التفصيلية") }.orEmpty(), body))) {
            return ListParse.Incomplete(listOf(NOT_AUTHENTIC))
        }

        var wilaya = ""; var moughataa = ""; var school = ""; var cls = ""; var year = ""; var term = 0
        top.forEach { line ->
            Regex("الإدارة الجهوية للتربية:\\s*(.*?)\\s*المفتشية:\\s*(.*)$").find(line)?.let { wilaya = it.groupValues[1].trim(); moughataa = it.groupValues[2].trim() }
            Regex("المدرسة:\\s*(.*?)\\s*القسم:\\s*(.*?)\\s*السنة الدراسية:\\s*(.*)$").find(line)?.let {
                school = it.groupValues[1].trim(); cls = it.groupValues[2].trim(); year = it.groupValues[3].trim()
            }
            if (line.contains("لائحة النتائج التفصيلية")) term = when {
                line.contains("الأول") -> 1; line.contains("الثاني") -> 2; line.contains("الأخير") -> 4; line.contains("الثالث") -> 3; else -> 0
            }
        }
        if (wilaya.isBlank() || moughataa.isBlank()) why.add("الإدارة الجهوية أو المفتشية غير مكتوبة في رأسية اللائحة")
        if (school.isBlank()) why.add("اسم المدرسة غير مكتوب في رأسية اللائحة")
        if (year.isBlank()) why.add("السنة الدراسية غير مكتوبة في رأسية اللائحة")
        val lm = Regex("(\\d)\\s*AP\\s*(.*)$", RegexOption.IGNORE_CASE).find(cls)
        if (cls.isBlank() || lm == null) why.add("اسم القسم غير واضح (مثل 3AP أ)")
        if (term == 0) why.add("الفصل غير مكتوب في رأسية اللائحة")
        if (why.isNotEmpty()) return ListParse.Incomplete(why)

        val h = rows[hi]
        fun col(vararg keys: String) = h.indexOfFirst { c -> keys.any { c.contains(it) } }
        val nameCol = col("الاسم")
        val schoolCol = col("الرقم المدرسي")
        val natCol = col("الرقم الوطني")
        val totalCol = col("مجموع النقاط")
        val avgCol = h.indexOfLast { it.contains("المعدل") }
        val finalMode = term == 3 || term == 4
        val termAvgCol = if (finalMode) h.indexOfFirst { it.contains("معدل الفصل") } else -1
        if (finalMode && (termAvgCol < 0 || termAvgCol == avgCol)) return ListParse.Incomplete(listOf("عمودا معدل الفصل والمعدل العام غير موجودين في اللائحة"))
        val gradeTerm = if (term == 4) 3 else term
        val rankCol = col("الرتبة")
        val firstSub = maxOf(nameCol, schoolCol, natCol) + 1
        if (totalCol < 0 || rankCol < 0) return ListParse.Incomplete(listOf("أعمدة المجموع أو الرتبة غير موجودة في اللائحة"))
        if (totalCol <= firstSub) return ListParse.Incomplete(listOf("أعمدة المواد غير موجودة في اللائحة؛ يجب أن تُسحب اللائحة كاملة مع المواد"))

        val level = lm!!.groupValues[1].toInt()
        val subjects = ArrayList<Subject>()
        for (c in firstSub until totalCol) {
            val m = Regex("^(.*?)\\s*\\(\\s*(\\d+)\\s*\\)\\s*$").find(sp(h[c]))
            if (m == null || m.groupValues[1].isBlank()) { why.add("عنوان عمود المادة رقم ${c - firstSub + 1} بلا نقاط"); continue }
            subjects.add(Subject(id = (c - firstSub + 1).toLong(), name = m.groupValues[1].trim(), level = level, maxPoints = m.groupValues[2].toInt()))
        }
        if (why.isNotEmpty()) return ListParse.Incomplete(why)
        val scale = if (Regex("/\\s*10").containsMatchIn(h[avgCol])) 2.0 else 1.0

        val students = ArrayList<Student>()
        val grades = ArrayList<Grade>()
        val absences = ArrayList<GradeAbsence>()
        val listRows = ArrayList<ListRow>()
        var n = 0
        fun cell(r: List<String>, i: Int) = r.getOrNull(i).orEmpty().trim()
        for (r in rows.drop(hi + 1)) {
            if (cell(r, 0).toIntOrNull() == null) continue
            n++
            val sid = n.toLong()
            var nm = cell(r, nameCol).replace(Regex("^\\d+\\s*-\\s*"), "")
            val li = nm.indexOfFirst { it in 'A'..'Z' || it in 'a'..'z' }
            var fr = ""
            if (li > 0) { fr = nm.substring(li).trim(); nm = nm.substring(0, li) }
            nm = sp(nm)
            if (nm.isBlank()) { why.add("اسم التلميذ رقم $n فارغ"); continue }
            students.add(Student(id = sid, name = nm, classId = 0, frenchName = fr,
                schoolId = if (schoolCol >= 0) cell(r, schoolCol).takeIf { it != "........" && it != "-" }.orEmpty() else "",
                nationalId = if (natCol >= 0) cell(r, natCol).takeIf { it != "-" }.orEmpty() else ""))
            var sum = 0.0; var maxSum = 0; var tags = 0; var okRow = true
            subjects.forEachIndexed { i, sub ->
                val t = sp(cell(r, firstSub + i))
                when {
                    t.contains("غ|غ|م") -> { tags++; grades.add(Grade(sid, sub.id, gradeTerm, 0.0)); absences.add(GradeAbsence(sid, sub.id, gradeTerm, false)); maxSum += sub.maxPoints }
                    t.contains("غ|م") -> { tags++; absences.add(GradeAbsence(sid, sub.id, gradeTerm, true)) }
                    else -> {
                        val v = t.replace(',', '.').toDoubleOrNull()
                        if (v == null) { okRow = false; why.add("درجة مادة «${sub.name}» غير مرصودة للتلميذ «$nm»") }
                        else { grades.add(Grade(sid, sub.id, gradeTerm, v)); sum += v; maxSum += sub.maxPoints }
                    }
                }
            }
            if (!okRow) continue
            val rk = Regex("(\\d+)\\s*/\\s*(\\d+)").find(cell(r, rankCol))?.groupValues?.get(2)?.toIntOrNull() ?: 0
            val mainTxt = cell(r, avgCol).replace(',', '.')
            val termTxt = if (finalMode) sp(cell(r, termAvgCol)).replace(',', '.') else mainTxt
            // معدل الفصل: رقم، أو «-» (غائب بمبرر عن كل المواد)، أو علامة غياب بدون مبرر (صفر)
            var termAvg = 0.0; var termAbsent = false
            val tv = termTxt.toDoubleOrNull()
            if (tv != null) termAvg = tv
            else if (termTxt == "-" || termTxt.isBlank()) termAbsent = true
            else if (!termTxt.contains("غ")) { why.add("معدل التلميذ «$nm» غير مقروء"); continue }
            if (termAbsent && tags != subjects.size) { why.add("معدل التلميذ «$nm» غير موجود"); continue }
            if (!termAbsent && tv != null && tags == 0 && maxSum > 0) {
                val calc = sum / maxSum * 20.0
                if (kotlin.math.abs(calc - termAvg * scale) > 0.02 * scale + 0.001) { why.add("معدل التلميذ «$nm» لا يطابق درجاته في اللائحة"); continue }
            }
            if (finalMode) {
                var gen = 0.0; var genAbsent = false
                val gv = mainTxt.toDoubleOrNull()
                if (gv != null) gen = gv else if (mainTxt == "-" || mainTxt.isBlank()) genAbsent = true
                else { why.add("المعدل العام للتلميذ «$nm» غير مقروء"); continue }
                if (!genAbsent && rk <= 0) { why.add("رتبة التلميذ «$nm» غير موجودة"); continue }
                listRows.add(ListRow(sid, term, termAvg * scale, rk, termAbsent, gen * scale, rk, genAbsent))
            } else {
                if (!termAbsent && rk <= 0) { why.add("رتبة التلميذ «$nm» غير موجودة"); continue }
                listRows.add(ListRow(sid, term, termAvg * scale, rk, termAbsent))
            }
        }
        if (n == 0) why.add("لا يوجد تلاميذ في اللائحة")
        if (why.isNotEmpty()) return ListParse.Incomplete(why.distinct().take(6))

        val sectionName = lm.groupValues[2].trim().ifBlank { "${level}AP" }.let { if (it.startsWith("${level}AP", true)) it else "${level}AP $it" }
        val section = ClassSection(
            name = sectionName, wilaya = wilaya, moughataa = moughataa, schoolName = school, level = level,
            sectionName = sectionName, academicYear = year, isTerm4Activated = (term == 4)
        )
        val key = listOf(wilaya, moughataa, school, sectionName, year).joinToString("|") { sp(it) }
        val globals = mapOf("is_out_of_ten" to "b:${scale == 2.0}")
        return ListParse.Ok(ClassPackage(
            packageId = "lst_" + key.hashCode().toUInt().toString(16), createdAt = 0L, globals = globals,
            classSection = section, students = students, subjects = subjects, grades = grades, absences = absences,
            mergeTerm = term, listRows = listRows
        ))
    }
}
