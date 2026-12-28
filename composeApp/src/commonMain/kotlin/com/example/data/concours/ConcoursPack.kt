package com.example.data.concours

import kotlinx.coroutines.IO
import com.example.compat.*
import android.content.Context
import com.google.android.play.core.assetpacks.AssetPackManagerFactory
import java.io.File
import java.io.FileInputStream
import java.io.InputStream

/**
 * مواضيع امتحانات دخول الإعدادية ومدارس الامتياز مخزنة في حزمة منفصلة اسمها "concours" (fast-follow):
 * تنزّلها Google Play تلقائيًا بعد تثبيت التطبيق، فيبقى حجم التطبيق صغيرًا.
 */
object ConcoursPack {
    const val PACK = "concours"
    private const val DIR = "concours_solved"

    private fun root(context: Context): File? = try {
        AssetPackManagerFactory.getInstance(context.applicationContext)
            .getPackLocation(PACK)?.assetsPath()
            ?.let { File(it, DIR) }
            ?.takeIf { it.isDirectory }
    } catch (e: Throwable) {
        null
    }

    /** يفتح ملفًا نسبيًا داخل مجلد المواضيع، أو يعيد null إن لم تصل الحزمة بعد. */
    fun open(context: Context, rel: String): InputStream? {
        val f = root(context)?.let { File(it, rel) }
        if (f != null && f.isFile) {
            return try { FileInputStream(f) } catch (e: Throwable) { null }
        }
        return try { context.applicationContext.assets.open("$DIR/$rel") } catch (e: Throwable) { null }
    }

    fun readText(context: Context, rel: String): String? =
        open(context, rel)?.use { it.readBytes().toString(Charsets.UTF_8) }

    /** هل المحتوى متاح الآن؟ وإن لم يكن يطلب التنزيل من Google Play. */
    fun ready(context: Context): Boolean {
        if (open(context, "index.json")?.also { it.close() } != null) return true
        try { AssetPackManagerFactory.getInstance(context.applicationContext).fetch(listOf(PACK)) } catch (e: Throwable) { }
        return false
    }
}
