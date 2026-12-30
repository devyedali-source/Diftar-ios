package com.example.ui

import kotlinx.coroutines.IO
import com.example.compat.*
import android.content.Context
import com.example.data.models.ClassSection
import com.example.ui.utils.BiFr

/**
 * «الكشف المزدوج»: كشف عربي + فرنسي جنبًا إلى جنب (الفرنسية يسارًا والعربية يمينًا).
 * الخيار يُحدَّد من نافذة السحب ويقرؤه مولّدو الكشوف عبر [enabled].
 */
object DoubleSlips {
    /** يضبطه واجهة السحب قبل التوليد: false = كشف عربي، true = كشف مزدوج. */
    @Volatile var enabled: Boolean = false

    /**
     * إظهار نتائج الفصول السابقة في كشف الفصل: الفصل 2 ← الفصل الأول؛ الفصل الثالث/الأخير ← الفصلان الأول والثاني.
     * false في الفصل الثالث/الأخير = نتائج الفصل الثالث فقط.
     */
    @Volatile var showPrev: Boolean = true

    /** اختيار المستخدم لحظة الضغط على «سحب الكشف»؛ لا تغيّره أي إعادة رسم للواجهة، وله الأولوية عند توليد الكشف. */
    @Volatile var printPrev: Boolean? = null

    private const val PREFS = "double_slip_fr_names"

    class FrNames(val dren: String, val iden: String, val school: String)

    private val latin = Regex("[A-Za-zÀ-ÿ]")
    private val arabic = Regex("[\\u0600-\\u06FF]")

    /** اسم المدرسة العربي بدون الجزء اللاتيني («مدرسة - Ecole» → «مدرسة»). */
    fun arSchool(name: String): String {
        val parts = name.split(Regex("\\s+[-–—]\\s+")).map { it.trim() }
        val ar = parts.filter { arabic.containsMatchIn(it) }
        return if (ar.isEmpty()) name else ar.joinToString(" - ")
    }

    private fun autoSchoolFr(name: String): String {
        val parts = name.split(Regex("\\s+[-–—]\\s+")).map { it.trim() }
        parts.firstOrNull { latin.containsMatchIn(it) && !arabic.containsMatchIn(it) }?.let { return it }
        return BiHtml.translitName(arSchool(name))
    }

    private fun geo(v: String): String = BiFr.geoFr(v.trim()) ?: BiHtml.translitName(v.trim())

    /** الأسماء الفرنسية المقترحة (تلقائية) لهذا القسم، أو المحفوظة التي عدّلها المستخدم. */
    fun frNames(context: Context, cls: ClassSection): FrNames {
        val auto = FrNames(geo(cls.wilaya), geo(cls.moughataa), autoSchoolFr(cls.schoolName))
        return try {
            val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            FrNames(
                p.getString("${cls.id}_dren", null)?.takeIf { it.isNotBlank() } ?: auto.dren,
                p.getString("${cls.id}_iden", null)?.takeIf { it.isNotBlank() } ?: auto.iden,
                PrintDesign.schoolFrMap[arSchool(cls.schoolName).trim()] ?: p.getString("${cls.id}_school", null)?.takeIf { it.isNotBlank() } ?: auto.school
            )
        } catch (e: Exception) { auto }
    }

    fun saveSchoolFr(context: Context, cls: ClassSection, school: String) {
        try {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("${cls.id}_school", school.trim()).apply()
            PrintDesign.saveSchoolFr(context, arSchool(cls.schoolName), school)
        } catch (_: Exception) {}
    }

    fun saveFrNames(context: Context, cls: ClassSection, n: FrNames) {
        try {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("${cls.id}_dren", n.dren.trim())
                .putString("${cls.id}_iden", n.iden.trim())
                .putString("${cls.id}_school", n.school.trim())
                .apply()
        } catch (_: Exception) {}
    }

    /** اسم المادة بالفرنسية: من الجزء اللاتيني في اسمها، وإلا من قاموس المواد. */
    fun frSubject(name: String): String {
        val parts = name.split(Regex("\\s+[-–—]\\s+")).map { it.trim() }
        parts.firstOrNull { latin.containsMatchIn(it) && !arabic.containsMatchIn(it) }?.let { return it }
        val ar = parts.firstOrNull { arabic.containsMatchIn(it) } ?: name
        return BiFr.subjectFr(ar) ?: ar
    }

    /** «راسب» في الفصل الأول والثاني: غير ناجح (Non admis)؛ أما Redouble (يعيد السنة) ففي الفصل الثالث فقط. */
    fun frResult(ar: String, term: Int = 3): String = when (ar) {
        "ناجح" -> "Admis(e)"
        "متجاوز" -> "Passe"
        "راسب" -> if (term in 1..2) "Non admis(e)" else "Redouble"
        "لم يبلغ المتوسط" -> "N'a pas atteint la moyenne"
        "يحتاج إلى دعم" -> "Nécessite un soutien"
        "غائب" -> "Absent(e)"
        else -> ar
    }

    /** ترجمة الملاحظة (التقدير)؛ الملاحظة التي كتبها المعلم بنفسه تبقى كما هي. */
    fun frRemark(ar: String): String = when (ar.trim()) {
        "ممتاز" -> "Excellent"
        "جيد جداً", "جيد جدا" -> "Très bien"
        "جيد" -> "Bien"
        "حسن" -> "Assez bien"
        "مقبول" -> "Passable"
        "ضعيف" -> "Insuffisant"
        "مستحسن" -> "Satisfaisant"
        "مزيد من العمل" -> "Doit travailler davantage"
        else -> frResult(ar.trim())
    }

    /** سطر الملاحظة: خانتان (فرنسي، عربي) مثل سطر القرار. */
    fun remarkRow(ar: String): Row = Row("Observation", listOf(""), "الملاحظة", false, frRemark(ar) to ar)

    fun frTerm(termId: Int): String = when (termId) {
        1 -> "1er trimestre"
        2 -> "2e trimestre"
        4 -> "Dernier trimestre"
        else -> "3e trimestre"
    }

    /** [split] = خانتان للقرار (فرنسي، عربي) تحلان محل القيم؛ وإذا كانت [cells] قيمة واحدة والأعمدة أكثر تُدمَج الخانات. */
    class Row(val fr: String, val cells: List<String>, val ar: String, val strong: Boolean = false, val split: Pair<String, String>? = null)

    private const val CSS = "<style>/*bi-fr-css*/" +
        ".dbl{direction:ltr;font-family:'Cairo','Noto Sans Arabic',Arial,sans-serif;color:#000;font-weight:bold;font-size:11px;line-height:1.25;flex:1 1 auto;display:flex;flex-direction:column;min-height:0;}" +
        ".dbl.big{font-size:15.5px;}" +
        ".dbl .hd{display:flex;justify-content:space-between;align-items:flex-start;gap:6px;}" +
        ".dbl .hd .l{flex:0 0 auto;text-align:left;direction:ltr;font-size:.86em;font-weight:bold;white-space:nowrap;line-height:1.3;}" +
        ".dbl .hd .r{flex:0 0 auto;text-align:right;direction:rtl;font-size:.9em;font-weight:bold;white-space:nowrap;line-height:1.3;}" +
        ".dbl .hd .c{flex:1 1 auto;min-width:0;text-align:center;white-space:nowrap;}" +
        ".dbl .sl{display:flex;justify-content:center;height:4.9em;margin-bottom:.2em;}" +
        ".dbl .sl img{width:4.9em !important;height:4.9em !important;margin:0 !important;}" +
        ".dbl .ttl{font-size:1.3em;font-weight:900;direction:rtl;}" +
        ".dbl .ttf{font-size:1em;font-weight:bold;direction:ltr;}" +
        ".dbl .st{display:flex;justify-content:space-between;align-items:center;border:1.5px solid #000;font-weight:bold;margin-top:.35em;padding:.18em .6em;font-size:.92em;gap:4px;white-space:nowrap;background:#f6f6f6;}" +
        ".dbl .st .fr{direction:ltr;text-align:left;flex:1;min-width:0;overflow:hidden;}.dbl .st .ar{direction:rtl;text-align:right;flex:1;min-width:0;overflow:hidden;}" +
        ".dbl .st .nm{display:inline-block;max-width:75%;overflow:hidden;text-overflow:ellipsis;vertical-align:bottom;}" +
        ".dbl .tw{flex:1 1 auto;display:flex;margin-top:.45em;}" +
        ".dbl table{width:100%;border-collapse:collapse;table-layout:fixed;}" +
        ".dbl .tw>table{height:100%;border:1.5px solid #000;}" +
        ".dbl td,.dbl th{border:1.2px solid #000;padding:.16em .5em;text-align:center;font-size:1em;font-weight:bold;color:#000;vertical-align:middle;}" +
        ".dbl th{font-weight:900;background:#e3e3e3;font-size:1.08em;}" +
        ".dbl th.hc{font-size:.9em;padding:.05em .15em;line-height:1.15;}" +
        ".dbl th.nw{white-space:nowrap;}" +
        ".dbl th .ha{font-size:1em;font-weight:bold;}" +
        ".dbl td.f{text-align:left;direction:ltr;font-weight:900;}.dbl td.a{text-align:right;direction:rtl;font-weight:900;}" +
        ".dbl td:empty{background:#efefef;}" +
        ".dbl tr.s td{font-weight:900;background:#f1f1f1;}" +
        ".dbl td.v{font-weight:500 !important;background:#fff;}" +
        ".dbl .sg{flex:0 1 30%;min-height:0;display:flex;justify-content:space-around;align-items:stretch;margin-top:.5em;text-align:center;font-weight:bold;}" +
        ".dbl .sgi{width:31%;display:flex;flex-direction:column;align-items:center;}" +
        ".dbl .sgi .sa{font-size:1.1em;font-weight:900;direction:rtl;white-space:nowrap;}" +
        ".dbl .sgi .sf{font-size:.85em;direction:ltr;white-space:nowrap;}" +
        ".dbl .sgi .stamp{flex:1 1 auto;min-height:0;width:100%;display:flex;align-items:center;justify-content:center;}" +
        ".dbl .sgi .stamp svg{max-height:60px;max-width:95%;}" +
        ".dbl .sgi .ln{width:80%;margin:.3em auto .2em;border-bottom:1px dotted #000;}" +
        // بطاقة المعدلات الإجمالية قصيرة (86مم، ثلاث بطاقات بالورقة): نصغّر المحتوى حتى يتّسع كله مع التوقيعات
        ".averages-card .dbl{font-size:9.4px;line-height:1.15;}" +
        ".averages-card .dbl .sl{height:3.7em;}.averages-card .dbl .sl img{width:3.7em !important;height:3.7em !important;}" +
        ".averages-card .dbl .st{margin-top:.2em;padding:.06em .5em;}.averages-card .dbl .tw{margin-top:.25em;}" +
        ".averages-card .dbl td,.averages-card .dbl th{padding:.03em .4em;}" +
        ".averages-card .dbl .sg{flex:0 1 22%;margin-top:.25em;}" +
        ".averages-card .dbl .sgi .stamp svg,.averages-card .dbl .sgi .stamp img{max-height:34px;}" +
        "</style>"

    private const val LIST_CSS = "<style>" +
        ".dblh{direction:ltr;font-family:'Cairo','Noto Sans Arabic',Arial,sans-serif;color:#000;margin-bottom:4px;}" +
        ".dblh .hd{display:flex;justify-content:space-between;align-items:flex-start;gap:8px;}" +
        ".dblh .hd .l{flex:0 0 auto;text-align:left;direction:ltr;font-size:10.5px;font-weight:bold;line-height:1.5;white-space:nowrap;}" +
        ".dblh .hd .r{flex:0 0 auto;text-align:right;direction:rtl;font-size:11px;font-weight:bold;line-height:1.5;white-space:nowrap;}" +
        ".dblh .hd .c{flex:1 1 auto;min-width:0;text-align:center;white-space:nowrap;}" +
        ".dblh .ttl{font-size:14px;font-weight:900;direction:rtl;margin-top:2px;}" +
        ".dblh .ttf{font-size:12px;font-weight:bold;direction:ltr;}" +
        ".dblh .st{white-space:nowrap;display:flex;justify-content:space-between;align-items:flex-start;border:1px solid #000;margin-top:6px;padding:3px 8px;font-size:11px;font-weight:bold;gap:8px;}" +
        ".dblh .st .fr{direction:ltr;text-align:left;flex:1;}.dblh .st .ar{direction:rtl;text-align:right;flex:1;}" +
        "</style>"

    /** رأسية مزدوجة للوائح (الفرنسية يسارًا والعربية يمينًا) كما في الكشف المزدوج. */
    fun listHeader(
        seal: String, cls: ClassSection, fr: FrNames,
        titleAr: String, titleFr: String,
        barFr: String, barAr: String
    ): String {
        val sb = StringBuilder(LIST_CSS)
        sb.append("<div class=\"dblh\"><div class=\"hd\"><div class=\"l\">République Islamique de Mauritanie<br>Honneur - Fraternité - Justice<br>")
        sb.append("Ministère de l'Éducation nationale et de la RSE<br>DREN : ${fr.dren}<br>IDEN : ${fr.iden}<br>École : ${fr.school}</div>")
        sb.append("<div class=\"c\"><div style=\"display:flex;justify-content:center;\">$seal</div>")
        sb.append("<div class=\"ttl\">$titleAr</div><div class=\"ttf\">$titleFr</div></div>")
        sb.append("<div class=\"r\">الجمهورية الإسلامية الموريتانية<br>شرف - إخاء - عدل<br>وزارة التربية وإصلاح النظام التعليمي<br>")
        sb.append("الإدارة الجهوية للتربية: ${cls.wilaya.ifBlank { "—" }}<br>مفتشية مقاطعة: ${cls.moughataa.ifBlank { "—" }}<br>المدرسة: ${arSchool(cls.schoolName).ifBlank { "—" }}</div></div>")
        sb.append("<div class=\"st\"><span class=\"fr\">$barFr</span><span class=\"ar\">$barAr</span></div></div>")
        return sb.toString()
    }

    fun css(): String = CSS

    /**
     * بطاقة كشف مزدوجة كاملة.
     * [headCells] عناوين الأعمدة الوسطى (فرنسي، عربي) لكل عمود قيم.
     */
    fun card(
        containerClass: String,
        seal: String,
        cls: ClassSection,
        fr: FrNames,
        titleAr: String, titleFr: String,
        subAr: String?, subFr: String?,
        extraHeadLeft: String, extraHeadRight: String,
        studentName: String, callNumber: Int, schoolId: String,
        headLabelFr: String, headLabelAr: String,
        headCells: List<Pair<String, String>>,
        rows: List<Row>,
        teacherStamp: String, principalStamp: String,
        big: Boolean = false,
        studentFr: String = ""
    ): String {
        val n = headCells.size
        val sb = StringBuilder()
        sb.append("<div class=\"$containerClass\"><div class=\"dbl${if (big) " big" else ""}\">")
        // الرأسية
        sb.append("<div class=\"hd\"><div class=\"l\">République Islamique de Mauritanie<br>Honneur - Fraternité - Justice<br>")
        sb.append("Ministère de l'Éducation nationale et de la RSE<br>DREN : ${fr.dren}<br>IDEN : ${fr.iden}<br>École : ${fr.school}</div>")
        sb.append("<div class=\"c\"><div class=\"sl\">$seal</div>")
        sb.append("<div class=\"ttl\">$titleAr</div>")
        sb.append("<div class=\"ttf\">$titleFr</div>")
        if (subAr != null) sb.append("<div class=\"ttl\" style=\"font-size:.85em\">$subAr</div>")
        if (subFr != null) sb.append("<div class=\"ttf\" style=\"font-size:.85em\">$subFr</div>")
        sb.append("</div>")
        sb.append("<div class=\"r\">الجمهورية الإسلامية الموريتانية<br>شرف - إخاء - عدل<br>وزارة التربية وإصلاح النظام التعليمي<br>")
        sb.append("الإدارة الجهوية للتربية: ${cls.wilaya.ifBlank { "—" }}<br>مفتشية مقاطعة: ${cls.moughataa.ifBlank { "—" }}<br>المدرسة: ${arSchool(cls.schoolName).ifBlank { "—" }}</div>")
        sb.append("</div>")
        // سطر الكشف (السنة/القسم)
        sb.append("<div class=\"st\"><span class=\"fr\">$extraHeadLeft</span><span class=\"ar\">$extraHeadRight</span></div>")
        // بيانات التلميذ
        val rim = schoolId.ifBlank { "............" }
        sb.append("<div class=\"st\"><span class=\"fr\">Nom : <b class=\"nm\">${studentFr.trim()}</b></span>")
        sb.append("<span class=\"ar\">الاسم الكامل: <b class=\"nm\">$studentName</b></span></div>")
        sb.append("<div class=\"st\"><span class=\"fr\">RIM : $rim &nbsp;&nbsp; N° : $callNumber</span>")
        sb.append("<span class=\"ar\">الرقم المدرسي: $rim &nbsp;&nbsp; رقم النداء: $callNumber</span></div>")
        // الجدول: [فرنسي | قيم ... | عربي]
        val edgeW = if (n >= 3) 28 else 30
        sb.append("<div class=\"tw\"><table><colgroup><col style=\"width:$edgeW%\">")
        repeat(n) { sb.append("<col style=\"width:${((100 - 2 * edgeW).toDouble() / n).toInt()}%\">") }
        sb.append("<col style=\"width:$edgeW%\"></colgroup><thead><tr><th>$headLabelFr</th>")
        headCells.forEach { sb.append("<th class=\"${if (it.first.length <= 12) "hc nw" else "hc"}\">${it.first}<br><span class=\"ha\">${it.second}</span></th>") }
        sb.append("<th>$headLabelAr</th></tr></thead><tbody>")
        rows.forEach { r ->
            sb.append(if (r.strong) "<tr class=\"s\">" else "<tr>")
            sb.append("<td class=\"f\">${r.fr}</td>")
            if (r.split != null) {
                sb.append("<td colspan=\"$n\" style=\"padding:0\"><table style=\"margin:0\"><tr><td class=\"v\" style=\"border:none;border-right:1px solid #000;direction:ltr\">${r.split.first}</td><td class=\"v\" style=\"border:none\">${r.split.second}</td></tr></table></td>")
            } else if (r.cells.size == 1 && n > 1) {
                sb.append("<td class=\"v\" colspan=\"$n\" style=\"direction:ltr\">${r.cells[0]}</td>")
            } else r.cells.forEach { sb.append("<td class=\"v\" style=\"direction:ltr\">$it</td>") }
            sb.append("<td class=\"a\">${r.ar}</td></tr>")
        }
        sb.append("</tbody></table></div>")
        // شرح اختصارات الغياب إن وُجدت في الجدول
        val allCells = rows.joinToString("") { it.cells.joinToString("") }
        val hasJ = allCells.contains("A|J")
        val hasNJ = allCells.contains("A|NJ")
        if (hasJ || hasNJ) {
            sb.append("<div style=\"border-top:1px solid #000;margin-top:2mm;margin-bottom:6mm;padding-top:1mm;font-size:8.5px;line-height:1.35;font-weight:normal\">")
            if (hasJ) sb.append("<div style=\"direction:ltr;text-align:left\">A|J : Absent justifié — la matière n'est comptée ni dans la moyenne ni dans le total.</div><div style=\"direction:rtl;text-align:right\">غ|م : غائب بمبرر — لا تُحسب المادة في المعدل ولا في المجموع.</div>")
            if (hasNJ) sb.append("<div style=\"direction:ltr;text-align:left\">A|NJ : Absent non justifié — compté 0 dans la matière.</div><div style=\"direction:rtl;text-align:right\">غ|غ|م : غائب بدون مبرر — تُحسب صفرًا في المادة.</div>")
            sb.append("</div>")
        }
        // التوقيعات
        sb.append("<div class=\"sg\">")
        sb.append("<div class=\"sgi\"><div class=\"sa\">توقيع المدير</div><div class=\"sf\">Signature du directeur</div><div class=\"stamp\">$principalStamp</div><div class=\"ln\"></div></div>")
        sb.append("<div class=\"sgi\"><div class=\"sa\">توقيع الوكيل</div><div class=\"sf\">Signature du parent / tuteur</div><div class=\"stamp\"></div><div class=\"ln\"></div></div>")
        sb.append("<div class=\"sgi\"><div class=\"sa\">توقيع المعلم</div><div class=\"sf\">Signature de l'enseignant(e)</div><div class=\"stamp\">$teacherStamp</div><div class=\"ln\"></div></div>")
        sb.append("</div></div></div>")
        return sb.toString()
    }
}
