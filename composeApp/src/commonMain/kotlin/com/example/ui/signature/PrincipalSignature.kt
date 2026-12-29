package com.example.ui.signature

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream

/**
 * توقيع مدير المدرسة أسفل ختمه: توقيع خطي جاهز من التوقيعات الـ21، أو صورة توقيعه التي يرفعها.
 * الصورة تُصغَّر وتُحفظ نصًّا (Base64) في إعدادات التطبيق، وتُدمج بالأبيض في الورق بلا حواف ظاهرة.
 */
object PrincipalSignature {
    private const val MAX_SIDE = 700f

    /** يقرأ صورة التوقيع المختارة ويصحّح دورانها ويصغّرها ثم يحوّلها إلى JPEG بصيغة Base64، أو null عند الفشل. */
    fun encode(context: Context, uri: Uri): String? = try {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: throw IllegalStateException()
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIDE.toInt()) sample *= 2
        var bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample })
            ?: throw IllegalStateException()
        val rot = try {
            when (android.media.ExifInterface(bytes.inputStream()).getAttributeInt(
                android.media.ExifInterface.TAG_ORIENTATION, android.media.ExifInterface.ORIENTATION_NORMAL)) {
                android.media.ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                android.media.ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                android.media.ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } catch (_: Exception) { 0f }
        val scale = minOf(1f, MAX_SIDE / maxOf(bmp.width, bmp.height))
        if (rot != 0f || scale < 1f) {
            val m = Matrix().apply { postScale(scale, scale); postRotate(rot) }
            bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
        }
        // الخلفية الشفافة (PNG) تصير بيضاء
        val out = Bitmap.createBitmap(bmp.width, bmp.height, Bitmap.Config.ARGB_8888)
        android.graphics.Canvas(out).apply { drawColor(android.graphics.Color.WHITE); drawBitmap(bmp, 0f, 0f, null) }
        val buf = ByteArrayOutputStream()
        out.compress(Bitmap.CompressFormat.JPEG, 90, buf)
        Base64.encodeToString(buf.toByteArray(), Base64.NO_WRAP)
    } catch (e: Exception) { null }

    /**
     * صورة التوقيع المرفوعة للـHTML. mix-blend-mode:multiply يُخفي بياض الخلفية على الورق،
     * ويُرفع التباين قليلًا ليبقى الحبر واضحًا في الطباعة.
     */
    fun imageHtml(b64: String, widthPx: Int): String {
        if (b64.isBlank()) return ""
        val h = (widthPx * 0.5f).toInt().coerceAtLeast(20)
        return "<div style=\"text-align:center;margin-top:-6px;line-height:0\"><img src=\"data:image/jpeg;base64,$b64\" style=\"width:${widthPx}px;height:${h}px;object-fit:contain;mix-blend-mode:multiply;filter:grayscale(1) contrast(1.6);flex-shrink:0\"/></div>"
    }
}
