package com.example.ui

import kotlinx.coroutines.IO
import com.example.compat.*

/**
 * دفتر التحضير الفارغ: كل صفحة ورقة تحضير بعناوين مطابقة لورقة التحضير في التطبيق،
 * ويكتب المعلم بيده الهدف المميز ويملأ الخانات (المادة، المجال، الموضوع، رقم الكفاية، الوحدة...).
 */
object PreparationNotebook {
    private val DOTS = "<span class=\"d\"></span>"

    private fun cell(title: String) = "<td class=\"hc\"><span class=\"t\">$title</span>$DOTS</td>"

    private fun pageFr(stamp: String?): String = """
<div class="pg">
  <table class="hd">
    <tr>${cell("Date (hégire) :")}${cell("Date :")}${cell("Niveau :")}${cell("Séance :")}</tr>
    <tr>${cell("Matière :")}${cell("Domaine :")}${cell("Thème :")}${cell("Durée :")}</tr>
    <tr><td class="hc" colspan="2"><span class="t">Moyens :</span>$DOTS</td><td class="hc" colspan="2"><span class="t">Référence :</span>$DOTS</td></tr>
    <tr><td class="hc" colspan="2"><span class="t">Compétence :</span>$DOTS</td><td class="hc" colspan="2"><span class="t">Unité :</span>$DOTS</td></tr>
  </table>
  <div class="goal"><span class="t">Objectif spécifique :</span></div>
  <div class="ltw"><table class="lt">
    <thead><tr><th style="width:15%">Étapes</th><th style="width:34%">Activité du maître</th><th style="width:34%">Activité de l'élève</th><th style="width:17%">Durée</th></tr></thead>
    <tbody>
      <tr style="height:24%"><td class="ph">Présentation</td><td></td><td></td><td></td></tr>
      <tr style="height:46%"><td class="ph">Développement</td><td></td><td></td><td></td></tr>
      <tr style="height:30%"><td class="ph">Application</td><td></td><td></td><td></td></tr>
    </tbody>
  </table></div>
  <div class="sg${if (stamp != null) " sgs" else ""}"><span>Signature de l'enseignant${if (stamp != null) "<div class=\"stp\">$stamp</div>" else ""}</span><span>Signature du directeur</span><span>Signature de l'inspecteur</span></div>
</div>"""

    private fun page(stamp: String?): String = """
<div class="pg">
  <table class="hd">
    <tr>${cell("التاريخ الهجري:")}${cell("الموافق الميلادي:")}${cell("المستوى:")}${cell("رمز الحصة:")}</tr>
    <tr>${cell("المادة:")}${cell("المجال:")}${cell("الموضوع:")}${cell("المدة:")}</tr>
    <tr><td class="hc" colspan="2"><span class="t">الوسائل:</span>$DOTS</td><td class="hc" colspan="2"><span class="t">المرجع:</span>$DOTS</td></tr>
    <tr><td class="hc" colspan="2"><span class="t">الكفاية:</span>$DOTS</td><td class="hc" colspan="2"><span class="t">الوحدة:</span>$DOTS</td></tr>
  </table>
  <div class="goal"><span class="t">الهدف المميز:</span></div>
  <div class="ltw"><table class="lt">
    <thead><tr><th style="width:13%">مراحل الدرس</th><th style="width:36%">نشاط المعلم</th><th style="width:36%">نشاط التلميذ</th><th style="width:15%">المدة</th></tr></thead>
    <tbody>
      <tr style="height:24%"><td class="ph">التقديم</td><td></td><td></td><td></td></tr>
      <tr style="height:46%"><td class="ph">تنمية التعلم</td><td></td><td></td><td></td></tr>
      <tr style="height:30%"><td class="ph">التطبيق</td><td></td><td></td><td></td></tr>
    </tbody>
  </table></div>
  <div class="sg${if (stamp != null) " sgs" else ""}"><span>توقيع المعلم${if (stamp != null) "<div class=\"stp\">$stamp</div>" else ""}</span><span>توقيع المدير</span><span>توقيع المفتش</span></div>
</div>"""

    /** الغلاف يُملأ صفحة عمودية كاملة (دون تدوير): نُبطل ارتفاعه الأفقي ونحوّل تصميم الشريط الجانبي إلى شريط علوي. */
    internal fun portraitCover(cover: String): String =
        "<style>" +
            ".pcv{height:279mm;overflow:hidden;page-break-after:always;break-after:page;position:relative;}" +
            ".pcv .cv{width:100% !important;height:279mm !important;flex-direction:column !important;}" +
            ".pcv .cv .ttl{max-width:92% !important;font-size:30pt !important;}" +
            ".pcv .cv .school{grid-template-columns:1fr !important;}" +
            ".pcv .cv .me{flex-direction:row !important;flex-wrap:wrap !important;justify-content:center !important;align-items:center !important;gap:4mm 10mm !important;width:92% !important;padding:3mm 6mm !important;}" +
            ".pcv .cv .me .rows{flex:1 1 100% !important;line-height:1.9 !important;}" +
            ".pcv .cv .side{flex:0 0 auto !important;width:100% !important;flex-direction:row !important;justify-content:space-around !important;align-items:center !important;padding:6mm !important;}" +
            ".pcv .cv .main{flex:1 1 auto !important;width:100% !important;padding:10mm 12mm !important;}" +
            ".pcv .cv .side .band{display:none !important;}" +
            "</style><div class=\"pcv\">" + cover + "</div>"

    fun html(pages: Int = 100, cover: String? = null, teacherStamp: String? = null, french: Boolean = false): String {
        val sb = StringBuilder()
        sb.append("<!DOCTYPE html><html><head><meta charset=\"UTF-8\"><title>${if (french) "Cahier de préparation" else "دفتر التحضير"}</title><style>")
        sb.append("@page{size:A4 portrait;margin:8mm;}*{box-sizing:border-box;}")
        sb.append("body{margin:0;direction:${if (french) "ltr" else "rtl"};font-family:'Cairo','Noto Sans Arabic',Arial,sans-serif;color:#000;background:#fff;}")
        sb.append(".pg{height:281mm;display:flex;flex-direction:column;page-break-after:always;break-after:page;overflow:hidden;padding:0 2mm;}.pg:last-child{page-break-after:auto;break-after:auto;}")
        sb.append(".bsm{text-align:center;font-size:12px;font-weight:bold;margin-bottom:3mm;}")
        sb.append("table{width:100%;border-collapse:collapse;}")
        sb.append(".hd td.hc{border:1px solid #000;padding:2mm 2mm;font-size:12px;height:10mm;vertical-align:bottom;}")
        sb.append(".t{font-weight:bold;white-space:nowrap;margin-${if (french) "right" else "left"}:2mm;}")
        sb.append(".d{display:inline-block;border-bottom:1px dotted #000;width:60%;height:3mm;vertical-align:bottom;}")
        sb.append(".hd td[colspan] .d{width:70%;}")
        sb.append(".goal{border:1px solid #000;border-top:none;height:24mm;padding:2mm;font-size:13px;}")
        sb.append(".ltw{flex:1 1 auto;min-height:0;margin-top:3mm;display:flex;}.lt{height:100%;}.lt th{border:1px solid #000;padding:2mm;font-size:13px;font-weight:900;text-align:center;}")
        sb.append(".lt td{border:1px solid #000;vertical-align:top;}.lt td.ph{text-align:center;font-weight:bold;font-size:13px;vertical-align:middle;}")
        sb.append(".sg{flex:0 0 auto;display:flex;justify-content:space-between;align-items:flex-start;margin-top:3mm;font-size:12px;font-weight:bold;padding:0 6mm;}")
        sb.append(".sgs{min-height:26mm;}.stp{display:flex;justify-content:center;margin-top:1mm;font-weight:normal;}")
        sb.append("</style></head><body>")
        if (cover != null) sb.append(portraitCover(cover.replace("page-break-after:always;break-after:page;", "")))
        val pageHtml = if (french) pageFr(teacherStamp) else page(teacherStamp)
        repeat(pages) { sb.append(pageHtml) }
        sb.append("</body></html>")
        return sb.toString()
    }
}
