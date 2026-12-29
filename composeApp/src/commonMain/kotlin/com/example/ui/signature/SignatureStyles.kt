package com.example.ui.signature

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.example.compat.*

/**
 * توقيعات عربية: اسم المعلم بخط مائل + خط زخرفة واحد متصل وملتوٍ تحته (21 توقيعًا).
 * رقم التوقيع 0 = بدون توقيع، والافتراضي 1. الخطوط في files/signature_fonts/sNN.ttf
 * نسخة الآيفون: الشاشة تُرسم بـ Compose، والـ HTML/PDF بـ SVG مضمَّن (نفس المواصفات).
 */
object SignatureStyles {
    const val COUNT = 21
    const val NONE = 0
    const val DEFAULT = 1

    private const val INK = 0xFF153E90
    private const val W = 300f
    private const val H = 120f

    /** (رقم الخط، ميلان، حجم الخط، سُمك الحبر، رقم الزخرفة، دوران) */
    private class Spec(val font: Int, val skew: Float, val size: Float, val ink: Float, val flourish: Int, val rot: Float)

    private val SPECS = listOf(
        Spec(2, 14f, 46f, .9f, 1, -3f), Spec(10, 10f, 38f, .6f, 2, -2f), Spec(19, 8f, 40f, .5f, 3, -4f),
        Spec(17, 12f, 48f, .8f, 4, -3f), Spec(13, 10f, 56f, 1.0f, 5, -2f), Spec(2, 18f, 44f, 1.2f, 6, -5f),
        Spec(10, 14f, 38f, .8f, 7, -3f), Spec(19, 6f, 42f, .9f, 1, -3f), Spec(8, 12f, 50f, .9f, 2, -2f),
        Spec(20, 14f, 46f, .3f, 3, -4f), Spec(6, 10f, 54f, .3f, 4, -3f), Spec(9, 12f, 46f, .8f, 5, -2f),
        Spec(16, 12f, 50f, .7f, 6, -4f), Spec(1, 14f, 52f, .7f, 7, -3f), Spec(15, 10f, 52f, .8f, 1, -2f),
        Spec(5, 12f, 52f, .9f, 2, -3f), Spec(12, 12f, 50f, 1.0f, 3, -4f), Spec(2, 8f, 46f, 1.3f, 4, -5f),
        Spec(17, 16f, 46f, 1.0f, 5, -3f), Spec(10, 18f, 38f, 1.0f, 6, -4f), Spec(19, 14f, 40f, .9f, 7, -3f)
    )

    private val FLOURISH = mapOf(
        1 to "M24,96 C70,62 120,112 170,84 C215,60 262,96 286,70 C300,58 270,48 258,66 C246,86 292,104 270,108",
        2 to "M30,104 C60,70 100,120 140,92 C175,68 150,52 138,70 C126,90 190,112 236,86 C262,70 282,78 288,66",
        3 to "M22,92 C56,112 90,70 126,90 C160,108 196,66 232,86 C256,100 280,84 290,72 C296,64 282,54 270,62 C262,68 268,80 280,84",
        4 to "M28,100 C80,64 150,118 210,84 C240,66 272,74 286,92 C296,106 262,116 252,98 C244,84 268,80 276,90",
        5 to "M20,96 C50,60 96,70 100,96 C104,120 60,116 70,94 C82,66 170,104 214,86 C250,72 276,84 290,64",
        6 to "M26,108 C74,76 118,112 160,88 C196,66 232,100 262,84 C282,74 290,60 280,56 C268,54 266,74 284,82",
        7 to "M30,94 C70,120 110,68 150,92 C190,116 226,70 262,92 C276,100 290,92 292,80 C290,66 270,60 262,74 C256,86 272,104 288,98"
    )

    private fun fontName(font: Int) = "signature_fonts/s${font.toString().padStart(2, '0')}.ttf"

    private val families = HashMap<Int, FontFamily?>()
    private fun family(font: Int): FontFamily? = families.getOrPut(font) {
        try {
            val b = PlatformApi.readBundledFile(fontName(font)) ?: return@getOrPut null
            fontFamilyFromBytes("sig$font", b)
        } catch (_: Throwable) { null }
    }

    /** يرسم التوقيع على الشاشة بنسبة 300×120. لا يرسم شيئًا إذا كان الاسم فارغًا أو الرقم 0. */
    @Composable
    fun Preview(name: String, id: Int, modifier: Modifier = Modifier) {
        val text = name.trim()
        if (text.isEmpty() || id !in 1..COUNT) return
        val sp = SPECS[id - 1]
        val measurer = rememberTextMeasurer()
        val fam = remember(id) { family(sp.font) }
        val path = remember(id) {
            FLOURISH[sp.flourish]?.let { try { PathParser().parsePathString(it).toPath() } catch (_: Throwable) { null } }
        }
        val ink = Color(INK)
        Canvas(modifier.aspectRatio(W / H)) {
            val k = size.width / W
            withTransform({
                scale(k, k, Offset.Zero)
                rotate(sp.rot, Offset(150f, 70f))
            }) {
                var style = TextStyle(fontFamily = fam ?: FontFamily.Default, fontSize = sp.size.sp, color = ink)
                var m = measurer.measure(text, style)
                if (m.size.width > 262f * 1f) {
                    // الوحدات هنا بالبكسل؛ نصغّر النص ليساوي العرض الأقصى
                    val f = 262f / m.size.width
                    style = style.copy(fontSize = (sp.size * f).sp)
                    m = measurer.measure(text, style)
                }
                withTransform({
                    translate(150f, 62f)
                    val t = kotlin.math.tan(sp.skew / 57.2958f)
                    val mx = Matrix()
                    mx[1, 0] = -t   // ميلان أفقي حول خط الأساس
                    transform(mx)
                }) {
                    drawText(m, topLeft = Offset(-m.size.width / 2f, -m.firstBaseline))
                }
                if (path != null) drawPath(path, ink, style = Stroke(2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
    }

    private fun esc(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    /** وسم SVG مضمَّن للتوقيع أسفل الطابع في صفحات HTML والـ PDF (الخط مضمَّن base64). */
    fun imgHtml(context: android.content.Context, name: String, id: Int, widthPx: Int = 120): String {
        val text = name.trim()
        if (text.isEmpty() || id !in 1..COUNT) return ""
        val sp = SPECS[id - 1]
        val fontB64 = try {
            PlatformApi.readBundledFile(fontName(sp.font))?.let { Base64.encodeToString(it, Base64.NO_WRAP) }
        } catch (_: Throwable) { null }
        val face = if (fontB64 != null)
            "@font-face{font-family:'sig';src:url(data:font/ttf;base64,$fontB64) format('truetype');}" else ""
        val approx = text.length * sp.size * 0.5f
        val fit = if (approx > 262f) " textLength=\"262\" lengthAdjust=\"spacingAndGlyphs\"" else ""
        val col = "#153E90"
        val flo = FLOURISH[sp.flourish]?.let {
            "<path d=\"$it\" fill=\"none\" stroke=\"$col\" stroke-width=\"2\" stroke-linecap=\"round\" stroke-linejoin=\"round\"/>"
        } ?: ""
        val svg = "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 300 120\" " +
            "style=\"width:${widthPx}px;max-width:100%;height:auto;flex-shrink:0;display:block\">" +
            "<style>$face</style>" +
            "<g transform=\"rotate(${sp.rot} 150 70)\">" +
            "<g transform=\"translate(150 62) skewX(${-sp.skew})\">" +
            "<text x=\"0\" y=\"0\" text-anchor=\"middle\" font-family=\"sig\" font-size=\"${sp.size}\" fill=\"$col\" " +
            "stroke=\"$col\" stroke-width=\"${sp.ink}\"$fit>${esc(text)}</text></g>$flo</g></svg>"
        return "<div style=\"text-align:center;margin-top:0;line-height:0\">$svg</div>"
    }
}
