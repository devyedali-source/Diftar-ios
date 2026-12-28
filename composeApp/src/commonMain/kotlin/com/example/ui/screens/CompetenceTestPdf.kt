package com.example.ui.screens

import kotlinx.coroutines.IO
import com.example.compat.*
import android.content.Context
import android.text.TextUtils
import com.example.data.planning.CompetenceWeekContent

/** ورقة اختبار تقويم الكفاية (أبيض وأسود A4) تُسحب PDF وتُشارَك — من محتوى تقويم الكفاية الموجود في المحطة. */
object CompetenceTestPdf {
    private val ORAL_START = listOf("اقرأ", "قراءة", "سمّع", "سمع", "استظهر", "ردّد", "أنشد", "حاور", "Dis ", "Redis", "Raconte", "Chante", "Marchande", "Présente", "Parle", "Pose", "Réponds")
    /** سؤال شفوي (يُجرى مع المعلم ولا يُكتب). */
    fun isOralQuestion(q: String): Boolean = ORAL_START.any { q.trimStart().startsWith(it) }
    /** مجال شفوي بالكامل: لا ورقة له. */
    fun isOralSphere(sphereCode: String): Boolean = sphereCode in setOf("FR-CO", "FR-PO")
    private fun esc(s: String) = TextUtils.htmlEncode(s)

    fun html(
        context: Context, content: CompetenceWeekContent, subjectName: String, levelLabel: String, isFrench: Boolean
    ): String {
        val prefs = context.getSharedPreferences("teacher_settings_prefs", Context.MODE_PRIVATE)
        val teacher = prefs.getString("stamp_teacher_name", "") ?: ""
        val role = prefs.getString("stamp_teacher_role", if (isFrench) "Le maître" else "المعلم") ?: ""
        val dir = if (isFrench) "ltr" else "rtl"
        val title = if (isFrench) "Évaluation de la compétence ${content.competenceNumber} — $subjectName"
                    else "اختبار $subjectName تقويم الكفاية رقم ${content.competenceNumber}"
        val lName = if (isFrench) "Nom et prénom" else "اسم التلميذ(ة)"
        val lClass = if (isFrench) "Classe" else "القسم"
        val lDate = if (isFrench) "Date" else "التاريخ"
        val lTeacher = if (isFrench) "Maître" else "المعلم(ة)"
        val lLevel = if (isFrench) "Niveau" else "المستوى"
        val nWritten = content.questions.count { q -> listOf("اقرأ", "قراءة", "سمّع", "سمع", "استظهر", "ردّد", "أنشد", "حاور", "Dis ", "Redis", "Raconte", "Chante", "Marchande", "Présente", "Parle", "Pose", "Réponds").none { q.first.trimStart().startsWith(it) } }
        val lMark = if (isFrench) "Note : ...... / $nWritten" else "العلامة: ...... / $nWritten"
        val lSit = if (isFrench) "Situation" else "الوضعية"
        val lQ = if (isFrench) "Question" else "السؤال"
        val lRes = if (isFrench) "Compétence acquise (+)    non acquise (−)" else "الكفاية: ممتلكة (+)      غير ممتلكة (−)"
        val good = if (isFrench) "Bon courage" else "بالتوفيق"
        val sb = StringBuilder()
        sb.append("<!DOCTYPE html><html dir='$dir'><head><meta charset='utf-8'><style>")
        sb.append("@page{size:A4;margin:12mm;} *{box-sizing:border-box;color:#000;} ")
        sb.append("body{margin:0;font-family:'Noto Naskh Arabic','Amiri',sans-serif;font-size:13.5pt;line-height:1.8;} ")
        sb.append(".rib{border:2.5px solid #000;border-radius:30px;text-align:center;font-weight:800;font-size:16pt;padding:5px;margin-bottom:8px;} ")
        sb.append("table.info{width:100%;border-collapse:collapse;border:1.5px solid #000;margin-bottom:10px;font-weight:bold;font-size:11.5pt;} table.info td{border:1px solid #000;padding:4px 8px;} ")
        sb.append(".box{border:2px solid #000;border-radius:16px;padding:8px 12px;margin-bottom:10px;page-break-inside:avoid;} ")
        sb.append(".tab{display:inline-block;border:2px solid #000;border-radius:30px;padding:1px 14px;font-weight:800;font-size:12.5pt;margin-bottom:4px;} ")
        sb.append(".dl{border-bottom:1px dashed #000;height:26px;} .ft{display:flex;justify-content:space-between;align-items:center;margin-top:10px;page-break-inside:avoid;} ")
        sb.append(".rib2{border:2px solid #000;border-radius:30px;padding:3px 16px;font-weight:800;} .stamp{border:2px solid #000;padding:4px 10px;font-size:10.5pt;text-align:center;font-weight:bold;transform:rotate(-2deg);} ")
        sb.append(".res{border:2px solid #000;border-radius:12px;padding:6px 12px;font-weight:bold;text-align:center;margin-top:6px;} ")
        sb.append("</style></head><body>")
        sb.append("<div class='rib'>☆ ${esc(title)} ☆</div><table class='info'>")
        sb.append("<tr><td>${esc(lName)}: </td><td>${esc(lClass)}: </td></tr>")
        sb.append("<tr><td>${esc(lLevel)}: ${esc(levelLabel)}</td><td>${esc(lDate)}: </td></tr>")
        sb.append("<tr><td>${esc(lTeacher)}: ${esc(teacher)}</td><td>${esc(lMark)}</td></tr></table>")
        if (content.situation.isNotBlank()) {
            sb.append("<div class='box'><span class='tab'>${esc(lSit)}</span><div>${esc(content.situation)}</div></div>")
        }
        // الأسئلة الشفوية (قراءة، تسميع، استظهار، حوار...) تُجرى مع المعلم ولا تُكتب على الورقة
        val oralStart = listOf("اقرأ", "قراءة", "سمّع", "سمع", "استظهر", "ردّد", "أنشد", "حاور", "Dis ", "Redis", "Raconte", "Chante", "Marchande", "Présente", "Parle", "Pose", "Réponds")
        val written = content.questions.withIndex().filter { (_, p) -> oralStart.none { p.first.trimStart().startsWith(it) } }
        written.forEachIndexed { n, (i, pr) ->
            val star = if (i in content.keyQuestions) " ★" else ""
            sb.append("<div class='box'><span class='tab'>${esc(lQ)} ${n + 1}$star</span><div>${esc(pr.first)}</div><div class='dl'></div><div class='dl'></div></div>")
        }
        sb.append("<div class='res'>${esc(lRes)}</div>")
        sb.append("<div class='ft'><span class='rib2'>☆ ${esc(good)}</span>")
        if (teacher.isNotBlank()) sb.append("<div class='stamp'>${esc(role)}<br>${esc(teacher)}</div>")
        sb.append("</div>")
        sb.append("<script>window.onload=function(){var f=(document.fonts&&document.fonts.ready)?document.fonts.ready:Promise.resolve();f.then(function(){setTimeout(function(){Bridge.ready();},200);});};</script>")
        sb.append("</body></html>")
        return sb.toString()
    }
}
