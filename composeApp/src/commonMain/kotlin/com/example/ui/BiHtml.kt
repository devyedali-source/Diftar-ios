package com.example.ui

import com.example.compat.*
import kotlinx.coroutines.IO
import com.example.ui.utils.BiFr

/**
 * ترجمة فرنسية صغيرة لكشوف الدرجات ورأسيات اللوائح داخل ملفات PDF/الطباعة.
 * تُضاف الفرنسية تحت العبارة العربية بحجم أصغر دون تغيير أي رقم أو اسم أو بيان، وتُطبَّق مرة واحدة عند الطباعة.
 */
object BiHtml {
    private const val MARK = "bi-fr-css"

    /** علامة يختارها المستخدم قبل سحب الدفتر: مع الترجمة الفرنسية أو بدونها (تُدرج داخل <head> ولا تظهر في الصفحة). */
    const val FR_ON = "<!--BI-FR-ON-->"
    const val FR_OFF = "<!--BI-FR-OFF-->"

    fun mark(html: String, withTranslation: Boolean): String {
        val m = if (withTranslation) FR_ON else FR_OFF
        val clean = html.replace(FR_ON, "").replace(FR_OFF, "")
        val i = clean.indexOf("<head>")
        return if (i >= 0) clean.substring(0, i + 6) + m + clean.substring(i + 6) else m + clean
    }

    // فرنسية مكتوبة داخل قوالب الدفاتر نفسها؛ تُحذف حين يختار المستخدم «بدون ترجمة»
    private val hardFrench: List<Pair<Regex, String>> = listOf(
        Regex("<br>\\s*<span style=\"font-size:10px;font-weight:600;\">[^<]*</span>") to "",
        Regex("<br>\\s*Nom de l'élève(?!\\s*\\()") to "",
        Regex("\\s*/\\s*Sphère") to "",
        Regex("(<th>الكفاية \\d)<br>CB\\d(</th>)") to "$1$2",
        Regex("\\s*\\(CB\\d\\)") to "",
        Regex("<br>\\s*Soutien scolaire") to "",
        Regex("<br>\\s*Groupes") to ""
    )

    private fun stripHardFrench(html: String): String {
        var out = html
        for ((re, rep) in hardFrench) out = re.replace(out, rep)
        return out
    }

    /** نموذج مصغّر يوضح للمستخدم شكل الدفتر مع الترجمة أو بدونها (يستعمل نفس محرّك الترجمة الحقيقي). */
    fun sampleHtml(withTranslation: Boolean): String {
        val raw = "<!DOCTYPE html><html><head><meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=420\">" +
            "<style>body{margin:0;padding:6px;direction:rtl;background:#fff;color:#000;font-family:'Cairo','Noto Sans Arabic',Arial,sans-serif}" +
            ".header-section{display:flex;justify-content:space-between;align-items:flex-start}" +
            ".header-column{flex:1;font-size:10px;line-height:1.45}.header-column.right{text-align:right;font-weight:bold}" +
            ".header-column.left{text-align:left;font-weight:bold}.header-column.center{text-align:center;flex:.7}" +
            ".header-title-main{font-size:13px;font-weight:800;margin-top:14px}" +
            "table{width:100%;border-collapse:collapse;font-size:10px;margin-top:6px}td,th{border:1px solid #000;padding:2px 3px;text-align:center}</style></head><body>" +
            "<div class=\"header-section\"><div class=\"header-column right\">الجمهورية الإسلامية الموريتانية<br>وزارة التربية وإصلاح النظام التعليمي</div>" +
            "<div class=\"header-column center\"><div class=\"header-title-main\">لائحة التلاميذ</div></div>" +
            "<div class=\"header-column left\">شرف - إخاء - عدل<br>السنة الدراسية: 2026 - 2027</div></div>" +
            "<table><tr><th>الرقم</th><th>اسم التلميذ<br>Nom de l'élève</th><th>المجال / Sphère<br>الأخلاق</th></tr>" +
            "<tr><td>1</td><td>—</td><td>+</td></tr><tr><td>2</td><td>—</td><td>−</td></tr></table></body></html>"
        return translate(mark(raw, withTranslation))
    }

    private const val CSS = "<style id=\"$MARK\">" +
        ".bi-fr{display:block;direction:ltr;unicode-bidi:isolate;font-size:.64em;font-weight:normal;line-height:1.15;text-align:inherit;color:#222;}" +
        ".bi-hdr{display:block;direction:ltr;unicode-bidi:isolate;font-size:.66em;font-weight:normal;line-height:1.15;color:#222;}" +
        ".bi-hdr bdi{direction:rtl;unicode-bidi:isolate;}" +
        ".remarks-header{height:auto !important;min-height:30px !important;}" +
        ".bi-i{direction:ltr;unicode-bidi:isolate;font-size:.62em;font-weight:normal;color:#222;}" +
        "</style>"

    private val titles: Map<String, String> = mapOf(
        "كشف امتحان الفصل الأول" to "Relevé de l'examen du 1er trimestre",
        "كشف امتحان الفصل الثاني" to "Relevé de l'examen du 2e trimestre",
        "كشف امتحان الفصل الثالث" to "Relevé de l'examen du 3e trimestre",
        "كشف درجات الفصل الأخير" to "Relevé de notes du dernier trimestre",
        "(امتحان التجاوز)" to "(Examen de passage)",
        "امتحان التجاوز" to "Composition de passage",
        "كشف النقاط السنوي" to "Relevé annuel des notes",
        "كشف المعدلات الإجمالية" to "Relevé des moyennes générales",
        "لائحة التلاميذ" to "Liste des élèves",
        "الجدول الزمني الأسبوعي" to "Emploi du temps hebdomadaire",
        "سجل النداء" to "Registre d'appel",
        "سجل معلم الفرنسية" to "Registre de l'enseignant de français",
        "مجموعات النشيد المدرسي" to "Groupes de l'hymne scolaire",
        "جدول النظافة والكناسة الدوري" to "Tableau périodique de nettoyage",
        "لائحة نتائج امتحان التجاوز" to "Liste des résultats de l'examen de passage"
    )

    private val cells: Map<String, String> = mapOf(
        "المادة" to "Matière",
        "النقاط" to "Notes",
        "مجموع النقاط" to "Total des points",
        "معدل الامتحان الأول" to "Moyenne du 1er examen",
        "معدل الامتحان الثاني" to "Moyenne du 2e examen",
        "معدل الامتحان الثالث" to "Moyenne du 3e examen",
        "المعدل العام (السنوي)" to "Moyenne générale (annuelle)",
        "القرار أو الملاحظة" to "Décision / Observation",
        "الرتبة العامة في القسم" to "Rang général dans la classe",
        "معدل الفصل" to "Moyenne du trimestre",
        "النتيجة" to "Résultat",
        "الرتبة في القسم" to "Rang dans la classe",
        "الملاحظات والقرار" to "Observations et décision",
        "القرار" to "Décision",
        "الملاحظات" to "Observations",
        "توقيع المعلم" to "Signature de l'enseignant",
        "توقيع الوكيل" to "Signature du parent / tuteur",
        "توقيع المدير" to "Signature du directeur"
    )

    private val inlineLabels: Map<String, String> = mapOf(
        "الاسم الكامل:" to "Nom complet",
        "رقم النداء:" to "N° d'appel",
        "الرقم المدرسي:" to "RIM"
    )

    private val headerColumn = Regex(
        "(<div class=\"header-column (?:right|left)\"[^>]*>)(.*?)(</div>)",
        RegexOption.DOT_MATCHES_ALL
    )
    private val brTag = Regex("<br\\s*/?>", RegexOption.IGNORE_CASE)
    private val anyTag = Regex("<[^>]*>")

    private fun term(v: String): String = when (v.trim()) {
        "الأول" -> "1er trimestre"
        "الثاني" -> "2e trimestre"
        "الثالث" -> "3e trimestre"
        "الأخير" -> "Dernier trimestre"
        else -> "Trimestre : " + v.trim()
    }

    // ---- نقل اسم المدرسة بالحروف اللاتينية (تقريبي، لأن العربية تُكتب بلا حركات) ----
    private val cons: Map<Char, String> = mapOf(
        'ب' to "b", 'ت' to "t", 'ث' to "th", 'ج' to "dj", 'ح' to "h", 'خ' to "kh", 'د' to "d", 'ذ' to "dh",
        'ر' to "r", 'ز' to "z", 'س' to "s", 'ش' to "ch", 'ص' to "s", 'ض' to "d", 'ط' to "t", 'ظ' to "z",
        'ع' to "a", 'غ' to "gh", 'ف' to "f", 'ق' to "k", 'ك' to "k", 'ل' to "l", 'م' to "m", 'ن' to "n", 'ه' to "h"
    )
    private val vows: Map<Char, String> = mapOf(
        'ا' to "a", 'أ' to "a", 'إ' to "i", 'آ' to "a", 'ى' to "a", 'ء' to "", 'ؤ' to "ou", 'ئ' to "i", 'و' to "ou", 'ي' to "i"
    )
    private val knownWords: Map<String, String> = mapOf(
        "محمد" to "Mohamed", "احمد" to "Ahmed", "أحمد" to "Ahmed", "عبد" to "Abdel", "الله" to "Allah",
        "بن" to "Ben", "ابن" to "Ibn", "علي" to "Ali", "عثمان" to "Othmane", "عمر" to "Omar",
        "ابو" to "Abou", "أبو" to "Abou", "عائشة" to "Aïcha", "فاطمة" to "Fatima", "خديجة" to "Khadija",
        "الجمهورية" to "République"
    )

    private fun translitWord(w0: String): String {
        knownWords[w0]?.let { return it }
        var w = w0
        var pre = ""
        if (w.startsWith("ال") && w.length > 3) { pre = "El "; w = w.substring(2) }
        val out = StringBuilder()
        var cnt = 0
        var prevVowel = true
        val n = w.length
        for (i in 0 until n) {
            val ch = w[i]
            val nxt = if (i + 1 < n) w[i + 1] else ' '
            if ((ch == 'ة' || ch == 'ه') && i == n - 1) { out.append("a"); cnt = 0; prevVowel = true; continue }
            val v = vows[ch]
            if (v != null) {
                var sv: String = v
                if (prevVowel && out.isNotEmpty() && ch == 'ي') sv = "y"
                else if (prevVowel && out.isNotEmpty() && ch == 'و') sv = "w"
                out.append(sv); cnt = 0
                if (sv.isNotEmpty()) prevVowel = true
                continue
            }
            val c = cons[ch]
            if (c != null) {
                out.append(c); cnt++; prevVowel = false
                val nextIsFinalH = (nxt == 'ة' || nxt == 'ه') && i + 1 == n - 1
                if (cnt == 1 && cons.containsKey(nxt) && !nextIsFinalH) out.append("a")
                continue
            }
            out.append(ch); cnt = 0; prevVowel = true
        }
        val r = out.toString()
        return pre + (if (r.isEmpty()) r else r.substring(0, 1).uppercase() + r.substring(1))
    }

    /** يُحوّل كل كلمة عربية في اسم المدرسة إلى حروف لاتينية، ويُبقي الأرقام والحروف اللاتينية كما هي. */
    fun translitName(name: String): String = translit(name)

    private fun translit(name: String): String =
        name.trim().split(Regex("\\s+")).joinToString(" ") { translitWord(it) }

    private val schoolBi = Regex("^(مدرسة\\s*:?.*?)\\s+[-–—]\\s+([A-Za-zÀ-ÿ][A-Za-zÀ-ÿ0-9 '’.\\-]*)$")

    private fun place(v: String): String = BiFr.geoFr(v.trim()) ?: v.trim()

    /** الفرنسية لسطر من رأسية اللائحة، أو null إن لم يكن سطراً معروفاً. */
    private fun headerLine(plain: String): String? {
        val t = plain.trim()
        if (t.isEmpty()) return null
        if (t == "الجمهورية الإسلامية الموريتانية") return "République Islamique de Mauritanie"
        if (t == "وزارة التربية وإصلاح النظام التعليمي") return "Ministère de l'Éducation nationale et de la RSE"
        if (t.startsWith("شرف - إخاء - عد")) return "Honneur - Fraternité - Justice"
        fun value(prefixes: List<String>): String? {
            for (p in prefixes) if (t.startsWith(p)) {
                val rest = t.removePrefix(p).trimStart()
                if (rest.startsWith(":")) return rest.removePrefix(":").trim()
            }
            return null
        }
        value(listOf("الإدارة الجهوية للتربية في", "الإدارة الجهوية للتربية", "الإدارة الجهوية"))?.let { return "DREN : <bdi>${place(it)}</bdi>" }
        value(listOf("مفتشية مقاطعة", "مفتشية"))?.let { return "IDEN : <bdi>${place(it)}</bdi>" }
        // اسم المدرسة بالفرنسية: ما صحّحه المستخدم في إعدادات الرأسية، وإلا كتابة لاتينية تلقائية
        value(listOf("المدرسة", "مدرسة"))?.let { v ->
            val key = v.trim()
            if (key.isEmpty()) return null
            return "École : <bdi>${PrintDesign.schoolFrMap[key] ?: translitName(key)}</bdi>"
        }
        value(listOf("السنة الدراسية"))?.let { return "Année scolaire : <bdi>$it</bdi>" }
        value(listOf("القسم"))?.let { return "Classe : <bdi>$it</bdi>" }
        value(listOf("المادة"))?.let { return "Matière : <bdi>${BiFr.subjectFr(it) ?: it}</bdi>" }
        value(listOf("الفصل"))?.let { return "<bdi>${term(it)}</bdi>" }
        return null
    }

    /** يمنع رجوع السطر في وسط عبارة الرأسية: كل سطر في سطر واحد، ويصغَّر الخط قليلاً (للعمودين معاً) حتى يتّسع قبل الشعار. */
    private const val FIT_JS = "<script>(function(){function fit(){var hs=document.querySelectorAll('.header-section,.card-header');for(var i=0;i<hs.length;i++){var cs=hs[i].querySelectorAll(':scope > .header-column.right,:scope > .header-column.left,:scope > .header-col.right,:scope > .header-col.left');if(!cs.length)continue;for(var j=0;j<cs.length;j++){cs[j].style.whiteSpace='nowrap';cs[j].style.minWidth='0';}var fs=parseFloat(getComputedStyle(cs[0]).fontSize),n=0;function over(){for(var k=0;k<cs.length;k++){if(cs[k].scrollWidth>cs[k].clientWidth+1)return true;}return false;}while(over()&&fs>5&&n<80){fs-=0.25;for(var k=0;k<cs.length;k++)cs[k].style.fontSize=fs+'px';n++;}}}if(document.readyState==='complete')fit();else window.addEventListener('load',fit);})();</script>"

    fun translate(html: String): String {
        val r = translateCore(html)
        if (r.contains("FIT_HDR_DONE") || !r.contains("header-")) return r
        val tag = "<!--FIT_HDR_DONE-->" + FIT_JS
        val i = r.lastIndexOf("</body>")
        return if (i >= 0) r.substring(0, i) + tag + r.substring(i) else r + tag
    }

    private fun translateCore(html: String): String {
        if (html.contains(MARK)) return html
        var out = html

        // 1) أعمدة الرأسية (يمين/يسار): تحت كل سطر عربي معروف سطر فرنسي صغير
        val forceOff = html.contains(FR_OFF)
        // الترجمة الفرنسية تُضاف فقط عند اختيار المستخدم صراحةً (FR_ON)؛ بدونها يبقى الكشف العربي عربياً خالصاً
        val frOn = !forceOff && html.contains(FR_ON)
        val showHdrFr = frOn
        out = headerColumn.replace(out) { m ->
            val lines = m.groupValues[2].split(brTag)
            val sb = StringBuilder()
            lines.forEachIndexed { i, raw ->
                var plain = raw.replace(anyTag, "").replace("&nbsp;", " ")
                var rawLine = raw
                var fr: String? = null
                // اسم المدرسة «العربي - الفرنسي»: العربي في السطر والفرنسي تحته
                val sm = schoolBi.find(plain.trim())
                if (sm != null) {
                    val frName = sm.groupValues[2].trim()
                    rawLine = raw.replace(Regex("\\s+[-–—]\\s+" + Regex.escape(frName)), "")
                    plain = sm.groupValues[1]
                    fr = "École : <bdi>$frName</bdi>"
                } else fr = headerLine(plain)
                if (!showHdrFr) fr = null
                if (fr == null) {
                    sb.append(rawLine)
                    if (i < lines.size - 1) sb.append("<br>")
                } else {
                    // السطر الفرنسي كتلة مستقلة، فلا حاجة إلى <br> بعده
                    sb.append(rawLine.trimEnd()).append("<span class=\"bi-hdr\">").append(fr).append("</span>")
                }
            }
            m.groupValues[1] + sb.toString() + m.groupValues[3]
        }

        // 2) عناوين الكشوف واللوائح في وسط الرأسية
        if (showHdrFr) for ((ar, fr) in titles) {
            val re = Regex("(<div class=\"header-(?:title-main|subtitle)\"[^>]*>\\s*)" + Regex.escape(ar) + "(\\s*)(</div>)")
            out = re.replace(out) { m -> m.groupValues[1] + ar + "<span class=\"bi-fr\">" + fr + "</span>" + m.groupValues[2] + m.groupValues[3] }
        }

        // 2b) عناوين الكشوف السنوية (داخل <span> في وسط البطاقة)
        if (showHdrFr) for ((ar, fr) in titles) {
            val re = Regex("(<span[^>]*>\\s*)" + Regex.escape(ar) + "(\\s*</span>)")
            out = re.replace(out) { m -> m.groupValues[1] + ar + "<span class=\"bi-fr\">" + fr + "</span>" + m.groupValues[2] }
        }

        // 3) عبارات جداول الكشوف وتوقيعاتها (النص كاملاً داخل الخانة)
        if (frOn) for ((ar, fr) in cells) {
            val re = Regex("(<(?:th|td|div)[^>]*>)(\\s*)" + Regex.escape(ar) + "(\\s*)(</(?:th|td|div)>)")
            out = re.replace(out) { m -> m.groupValues[1] + m.groupValues[2] + ar + "<span class=\"bi-fr\">" + fr + "</span>" + m.groupValues[3] + m.groupValues[4] }
        }

        // 4) عناوين خانات بيانات التلميذ: الفرنسية بحجم صغير بعد الكلمة العربية
        if (frOn) for ((ar, fr) in inlineLabels) {
            out = out.replace(ar, ar.removeSuffix(":") + " <span class=\"bi-i\">" + fr + "</span> :")
        }

        // 5) CSS مرة واحدة
        val idx = out.indexOf("</head>")
        // مع تصاميم الرأسيات المزخرفة: مساحة أسفل أكبر حتى لا يلامس السطر الفرنسي الأخير الإطار
        val extra = if (PrintDesign.header > 0 && showHdrFr) "<style>.header-section{padding-bottom:30px !important;}</style>" else ""
        out = if (idx >= 0) out.substring(0, idx) + CSS + extra + out.substring(idx) else CSS + extra + out
        return if (forceOff) stripHardFrench(out) else out
    }
}
