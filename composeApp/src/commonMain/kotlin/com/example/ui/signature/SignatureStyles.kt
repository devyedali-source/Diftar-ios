package com.example.ui.signature

import kotlinx.coroutines.IO
import com.example.compat.*
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.util.Base64
import androidx.core.graphics.PathParser
import java.io.ByteArrayOutputStream

/**
 * توقيعات عربية: اسم المعلم بخط مائل + خط زخرفة واحد متصل وملتوٍ تحته (21 توقيعًا).
 * رقم التوقيع 0 = بدون توقيع، والافتراضي 1. الخطوط في assets/signature_fonts/sNN.ttf
 */
object SignatureStyles {
    const val COUNT = 21
    const val NONE = 0
    const val DEFAULT = 1

    private const val INK = 0xFF153E90.toInt()
    private const val W = 300f
    private const val H = 120f

    /** (رقم الخط، ميلان، حجم الخط، سُمك الحبر، رقم الزخرفة، دوران) */
    private data class Spec(val font: Int, val skew: Float, val size: Float, val ink: Float, val flourish: Int, val rot: Float)

    private val SPECS = listOf(
        Spec(2, 14f, 46f, .9f, 1, -3f), Spec(10, 10f, 38f, .6f, 2, -2f), Spec(19, 8f, 40f, .5f, 3, -4f),
        Spec(17, 12f, 48f, .8f, 4, -3f), Spec(13, 10f, 56f, 1.0f, 5, -2f), Spec(2, 18f, 44f, 1.2f, 6, -5f),
        Spec(10, 14f, 38f, .8f, 7, -3f), Spec(19, 6f, 42f, .9f, 1, -3f), Spec(8, 12f, 50f, .9f, 2, -2f),
        Spec(20, 14f, 46f, .3f, 3, -4f), Spec(6, 10f, 54f, .3f, 4, -3f), Spec(9, 12f, 46f, .8f, 5, -2f),
        Spec(16, 12f, 50f, .7f, 6, -4f), Spec(1, 14f, 52f, .7f, 7, -3f), Spec(15, 10f, 52f, .8f, 1, -2f),
        Spec(5, 12f, 52f, .9f, 2, -3f), Spec(12, 12f, 50f, 1.0f, 3, -4f), Spec(2, 8f, 46f, 1.3f, 4, -5f),
        Spec(17, 16f, 46f, 1.0f, 5, -3f), Spec(10, 18f, 38f, 1.0f, 6, -4f), Spec(19, 14f, 40f, .9f, 7, -3f)
    )

    // كلها خط واحد متصل فيه التواءات وحلقة (مساحة 300×120)
    private val FLOURISH = mapOf(
        1 to "M24,96 C70,62 120,112 170,84 C215,60 262,96 286,70 C300,58 270,48 258,66 C246,86 292,104 270,108",
        2 to "M30,104 C60,70 100,120 140,92 C175,68 150,52 138,70 C126,90 190,112 236,86 C262,70 282,78 288,66",
        3 to "M22,92 C56,112 90,70 126,90 C160,108 196,66 232,86 C256,100 280,84 290,72 C296,64 282,54 270,62 C262,68 268,80 280,84",
        4 to "M28,100 C80,64 150,118 210,84 C240,66 272,74 286,92 C296,106 262,116 252,98 C244,84 268,80 276,90",
        5 to "M20,96 C50,60 96,70 100,96 C104,120 60,116 70,94 C82,66 170,104 214,86 C250,72 276,84 290,64",
        6 to "M26,108 C74,76 118,112 160,88 C196,66 232,100 262,84 C282,74 290,60 280,56 C268,54 266,74 284,82",
        7 to "M30,94 C70,120 110,68 150,92 C190,116 226,70 262,92 C276,100 290,92 292,80 C290,66 270,60 262,74 C256,86 272,104 288,98"
    )

    private val typefaces = HashMap<Int, Typeface?>()
    private val cache = HashMap<String, Bitmap>()

    private fun typeface(context: Context, font: Int): Typeface? = synchronized(typefaces) {
        typefaces.getOrPut(font) {
            try { Typeface.createFromAsset(context.assets, "signature_fonts/s${font.toString().padStart(2, '0')}.ttf") } catch (e: Exception) { null }
        }
    }

    /** يرسم التوقيع (اسم + زخرفة) صورة شفافة؛ scale = دقة الرسم (4 للطباعة، 1.5 للمعاينة). */
    fun bitmap(context: Context, name: String, id: Int, scale: Float = 4f): Bitmap? {
        val text = name.trim()
        if (text.isEmpty() || id !in 1..COUNT) return null
        val key = "$id|$scale|$text"
        synchronized(cache) { cache[key]?.let { return it } }
        val sp = SPECS[id - 1]
        val tf = typeface(context, sp.font) ?: Typeface.DEFAULT
        val bmp = Bitmap.createBitmap((W * scale).toInt(), (H * scale).toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.scale(scale, scale)
        c.rotate(sp.rot, 150f, 70f)
        val tp = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            typeface = tf; textSize = sp.size; color = INK
            style = Paint.Style.FILL_AND_STROKE; strokeWidth = sp.ink; textAlign = Paint.Align.CENTER
        }
        // لا يتجاوز الاسم عرض اللوحة
        val tw = tp.measureText(text)
        if (tw > 262f) tp.textSize = sp.size * 262f / tw
        c.save()
        c.translate(150f, 62f)
        c.skew(sp.skew / 57.2958f, 0f)
        c.drawText(text, 0f, 0f, tp)
        c.restore()
        val path: Path? = FLOURISH[sp.flourish]?.let { PathParser.createPathFromPathData(it) }
        if (path != null) {
            val pp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = INK; style = Paint.Style.STROKE; strokeWidth = 2f
                strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
            }
            c.drawPath(path, pp)
        }
        synchronized(cache) { cache[key] = bmp }
        return bmp
    }

    /** وسم <img> للتوقيع أسفل الطابع في صفحات HTML والـ PDF. */
    fun imgHtml(context: Context, name: String, id: Int, widthPx: Int = 120): String {
        val bmp = bitmap(context, name, id, 4f) ?: return ""
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        val uri = "data:image/png;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        return "<div style=\"text-align:center;margin-top:0;line-height:0\"><img src=\"$uri\" style=\"width:${widthPx}px;max-width:100%;height:auto;flex-shrink:0\"/></div>"
    }
}
