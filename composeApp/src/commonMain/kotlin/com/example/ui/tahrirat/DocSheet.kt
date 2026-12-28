package com.example.ui.tahrirat

import kotlinx.coroutines.IO
import com.example.compat.*
import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.tahrirat.DocType
import com.example.data.tahrirat.QuranText
import org.json.JSONObject
import java.util.Calendar

/** رأس الورقة: يُحفظ JSON في الوثيقة، وآخر رأس مستعمل يُقترح للورقة الجديدة. */
data class DocHead(
    val school: String = "",
    val cls: String = "",
    val teacher: String = "",
    val date: String = "",
    val duration: String = ""
) {
    fun toJson(): String = JSONObject().put("school", school).put("cls", cls).put("teacher", teacher)
        .put("date", date).put("duration", duration).toString()

    companion object {
        fun parse(s: String): DocHead = try {
            val o = JSONObject(s)
            DocHead(o.optString("school"), o.optString("cls"), o.optString("teacher"), o.optString("date"), o.optString("duration"))
        } catch (e: Exception) { DocHead() }
    }
}

/** لغة الورقة: الفرنسية فرنسية، وغيرها عربية. */
enum class DocLang { AR, FR;
    companion object {
        fun of(kind: SubjectKind?): DocLang = if (kind == SubjectKind.FRENCH) FR else AR
    }
}

enum class DocMode { EDIT, VIEW, PRINT }

object DocSheet {
    fun typeLabel(type: String, lang: DocLang): String = when (lang) {
        DocLang.AR -> when (type) { DocType.TEST -> "اختبار"; DocType.EXAM -> "امتحان"; DocType.SERIES -> "سلسلة تمارين"; DocType.LESSON -> "درس"; else -> "" }
        DocLang.FR -> when (type) { DocType.TEST -> "Devoir"; DocType.EXAM -> "Composition"; DocType.SERIES -> "Série d'exercices"; DocType.LESSON -> "Leçon"; else -> "" }
    }

    private val MONTHS_AR = listOf("يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر")
    private val MONTHS_FR = listOf("Janvier", "Février", "Mars", "Avril", "Mai", "Juin", "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre")

    /** تاريخ الورقة المقترح: الشهر والسنة بلغة الورقة. */
    fun monthYear(lang: DocLang, now: Calendar = Calendar.getInstance()): String {
        val m = now.get(Calendar.MONTH)
        val name = if (lang == DocLang.AR) MONTHS_AR[m] else MONTHS_FR[m]
        return "$name ${now.get(Calendar.YEAR)}"
    }

    /** آيات مرجع «س:آ-آ» من المصحف المحفوظ: {s: اسم السورة، v: [{a، t}]}، أو null. */
    fun quranJson(context: Context, ref: String): JSONObject? {
        val m = Regex("""^\s*(\d+)\s*:\s*(\d+)\s*(?:-\s*(\d+))?\s*$""").find(ref) ?: return null
        val su = m.groupValues[1].toIntOrNull() ?: return null
        val a1 = m.groupValues[2].toIntOrNull() ?: return null
        val a2 = m.groupValues[3].toIntOrNull() ?: a1
        val ayat = try { QuranText.ayat(context, su, a1, a2) } catch (e: Exception) { emptyList() }
        if (ayat.isEmpty()) return null
        val suras = try { QuranText.suraNames(context) } catch (e: Exception) { emptyList() }
        return JSONObject().put("s", "سورة " + suras.getOrElse(su - 1) { "" })
            .put("v", org.json.JSONArray(ayat.map { (a, t) -> JSONObject().put("a", a).put("t", t) }))
    }

    /** صفحة HTML كاملة للورقة: للكتابة عليها مباشرة (EDIT)، أو للتصفح (VIEW)، أو للـPDF (PRINT). */
    fun html(
        context: Context,
        type: String, title: String, body: String, images: String, head: DocHead,
        subjectName: String?, lang: DocLang, stampLines: List<String>, mode: DocMode, stampEmpty: String = ""
    ): String {
        val quran = JSONObject()
        (QuranText.REF.findAll(body).map { "${it.groupValues[1]}:${it.groupValues[2]}-${it.groupValues[3].ifBlank { it.groupValues[2] }}" } +
            QuranText.REF_HTML.findAll(body).map { it.groupValues[1] }).distinct().forEach { ref ->
            quranJson(context, ref)?.let { quran.put(ref, it) }
        }
        val labels = if (lang == DocLang.AR)
            JSONObject().put("teacher", "المعلم:").put("subject", "المادة:").put("duration", "المدة:").put("cls", "القسم:")
        else JSONObject().put("teacher", "Maître :").put("subject", "Matière :").put("duration", "Durée :").put("cls", "Classe :")
        val signature = if (lang == DocLang.AR) "توقيع المعلم" else "Signature du maître"
        val imgs = try { if (images.isBlank()) JSONObject() else JSONObject(images) } catch (e: Exception) { JSONObject() }
        val doc = JSONObject()
            .put("mode", mode.name.lowercase())
            .put("title", title).put("typeLabel", typeLabel(type, lang)).put("subject", subjectName ?: "")
            .put("labels", labels).put("signature", signature).put("stampEmpty", stampEmpty)
            .put("head", JSONObject(head.copy(duration = if (DocType.timed(type)) head.duration else "").toJson()))
            .put("body", body).put("images", imgs)
            .put("stamp", org.json.JSONArray(stampLines))
            .put("quran", quran)
        val dir = if (lang == DocLang.AR) "rtl" else "ltr"
        val code = if (lang == DocLang.AR) "ar" else "fr"
        val viewport = if (mode == DocMode.PRINT) "width=device-width, initial-scale=1" else "width=820, user-scalable=yes"
        val page = if (mode == DocMode.PRINT) "<style>@page { size: A4; margin: 12mm 12mm 14mm 12mm; }</style>" else ""
        return """<!DOCTYPE html><html lang="$code" dir="$dir"><head><meta charset="utf-8">
<meta name="viewport" content="$viewport">
<link rel="stylesheet" href="katex.min.css"><link rel="stylesheet" href="doc.css">$page
<script src="katex.min.js"></script><script src="mhchem.min.js"></script><script src="auto-render.min.js"></script><script src="plot.js"></script>
</head><body><div id="doc"></div>
<script>window.DOC = $doc;</script><script src="doc.js"></script></body></html>"""
    }

    const val BASE_URL = "file:///android_asset/doc/"
}

/** تصفح الورقة وقراءتها كما ستُطبع: ورقة A4 كاملة، تُكبَّر وتُصغَّر بالأصابع. */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun DocSheetPreview(html: String, modifier: Modifier = Modifier) {
    AndroidView(modifier = modifier, factory = { ctx ->
        WebView(ctx).apply { setupSheet(this) }
    }, update = { w ->
        if (w.tag != html) {
            w.tag = html
            w.loadDataWithBaseURL(DocSheet.BASE_URL, html, "text/html", "utf-8", null)
        }
    })
}

/** إعدادات صفحة الورقة في WebView: عرض الورقة كاملة أولًا، والتكبير بالأصابع. */
@SuppressLint("SetJavaScriptEnabled")
fun setupSheet(w: WebView) {
    w.settings.javaScriptEnabled = true
    w.settings.allowFileAccess = false
    w.settings.builtInZoomControls = true
    w.settings.displayZoomControls = false
    w.settings.useWideViewPort = true
    w.settings.loadWithOverviewMode = true
    w.settings.textZoom = 100
    w.webViewClient = WebViewClient()
    w.setBackgroundColor(android.graphics.Color.rgb(0x8d, 0x8d, 0x8d))
}
