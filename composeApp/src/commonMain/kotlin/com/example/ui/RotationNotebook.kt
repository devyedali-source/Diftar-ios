package com.example.ui

import kotlinx.coroutines.IO
import com.example.compat.*

/**
 * دفتر الدوران (بأيدي التلاميذ): كل صفحة تحمل اسم التلميذ والتاريخ ودرسان،
 * لكل درس عنوان وملخص وتمارين مصححة، ثم خانة «إلخ». دفتر عربي أو فرنسي.
 */
object RotationNotebook {
    private fun line(n: Int) = "<div class=\"ln\"></div>".repeat(n)

    private fun lesson(label: String, titleLbl: String, sumLbl: String, exLbl: String, subj: String): String = """
  <div class="ls">
    <div class="lh"><span class="lb">$label</span><span class="tt"><span class="t">$titleLbl</span><span class="rfl"></span></span></div>
    <div class="lsb">$subj</div>
    <div class="sl"><span class="t">$sumLbl</span></div><div class="lines s">${line(4)}</div>
    <div class="sl"><span class="t">$exLbl</span></div><div class="lines e">${line(8)}</div>
  </div>"""

    private fun page(french: Boolean): String {
        val l = if (french) {
            listOf("1ère leçon", "2ème leçon")
        } else {
            listOf("الدرس الأول", "الدرس الثاني")
        }
        val titleLbl = if (french) "Titre :" else "العنوان:"
        val sumLbl = if (french) "Résumé :" else "الملخص:"
        val exLbl = if (french) "Exercices corrigés :" else "التمارين مصححة:"
        val bar = if (french) "Cahier de roulement (tenu par les élèves)" else "دفتر الدوران (بأيدي التلاميذ)"
        val nameLbl = if (french) "Nom de l'élève :" else "اسم التلميذ:"
        val dateLbl = if (french) "Date :" else "التاريخ:"
        val etc = if (french) "etc ..." else "إلخ ..."
        val head = if (french) {
            "<span class=\"nm\"><span class=\"t\">$nameLbl</span><span class=\"rfl\"></span></span><span class=\"dt\"><span class=\"t\">$dateLbl</span><span class=\"rfl\"></span></span>"
        } else {
            "<span class=\"dt\"><span class=\"t\">$dateLbl</span><span class=\"rfl\"></span></span><span class=\"nm\"><span class=\"t\">$nameLbl</span><span class=\"rfl\"></span></span>"
        }
        fun f(t: String) = "<span class=\"nm\"><span class=\"t\">$t</span><span class=\"rfl\"></span></span>"
        val subj = if (french) f("Matière :") + f("Domaine :") + f("Thème :") else f("المادة:") + f("المجال:") + f("الموضوع:")
        return """
<div class="pg">
  <div class="bar">$bar</div>
  <div class="rtop">$head</div>
  ${l.joinToString("") { lesson(it, titleLbl, sumLbl, exLbl, subj) }}
  <div class="etc"><span class="t">$etc</span></div>
</div>"""
    }

    fun html(pages: Int = 100, cover: String? = null, french: Boolean = false): String {
        val sb = StringBuilder()
        sb.append("<!DOCTYPE html><html><head><meta charset=\"UTF-8\"><title>${if (french) "Cahier de roulement" else "دفتر الدوران"}</title><style>")
        sb.append("@page{size:A4 portrait;margin:8mm;}*{box-sizing:border-box;}")
        sb.append("body{margin:0;direction:${if (french) "ltr" else "rtl"};font-family:'Cairo','Noto Sans Arabic',Arial,sans-serif;color:#000;background:#fff;}")
        sb.append(".pg{height:281mm;display:flex;flex-direction:column;page-break-after:always;break-after:page;overflow:hidden;padding:0 2mm;border:1px solid #000;}.pg:last-child{page-break-after:auto;break-after:auto;}")
        sb.append(".bar{background:#d9d9d9;border-bottom:1px solid #000;text-align:center;font-weight:900;font-size:14px;padding:2mm;flex:0 0 auto;margin:0 -2mm;}")
        sb.append(".rtop{display:flex;gap:6mm;align-items:flex-end;flex:0 0 auto;height:11mm;border-bottom:1px solid #000;margin:0 -2mm;padding:0 3mm 1mm;}")
        sb.append(".t{font-weight:bold;white-space:nowrap;font-size:12px;}")
        sb.append(".rfl{flex:1 1 auto;border-bottom:1px dotted #000;height:3mm;margin:0 2mm;min-width:10mm;}")
        sb.append(".nm,.dt{display:flex;align-items:flex-end;}.nm{flex:1 1 0;}.dt{flex:0 0 38%;}.lsb{flex:0 0 auto;display:flex;align-items:flex-end;gap:4mm;height:8mm;}")
        sb.append(".ls{flex:1 1 0;min-height:0;display:flex;flex-direction:column;border-bottom:1px solid #000;margin:0 -2mm;padding:0 3mm;}")
        sb.append(".lh{flex:0 0 auto;display:flex;align-items:flex-end;gap:6mm;height:9mm;}.lb{font-weight:900;font-size:13px;white-space:nowrap;}")
        sb.append(".tt{flex:1 1 auto;display:flex;align-items:flex-end;}")
        sb.append(".sl{flex:0 0 auto;height:6mm;display:flex;align-items:flex-end;}")
        sb.append(".lines{display:flex;flex-direction:column;}.lines.s{flex:3 1 0;}.lines.e{flex:7 1 0;}")
        sb.append(".ln{flex:1 1 0;border-bottom:1px dotted #000;}")
        sb.append(".etc{flex:0 0 auto;height:14mm;padding:2mm 3mm;margin:0 -2mm;}")
        sb.append("</style></head><body>")
        if (cover != null) sb.append(PreparationNotebook.portraitCover(cover.replace("page-break-after:always;break-after:page;", "")))
        val pageHtml = page(french)
        repeat(pages) { sb.append(pageHtml) }
        sb.append("</body></html>")
        return sb.toString()
    }
}
