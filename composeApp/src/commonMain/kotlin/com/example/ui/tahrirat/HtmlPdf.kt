package com.example.ui.tahrirat

import com.example.compat.*
import android.content.Context
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * ورقة HTML ← PDF (نسخة الآيفون): تُرسم عبر PlatformApi (WKWebView) إلى ملف PDF مؤقت ثم تُقرأ بايتاته.
 * الواجهة نفسها واجهة نسخة أندرويد حتى لا يتغير أي استدعاء.
 */
object HtmlPdf {
    suspend fun build(context: Context, html: String, baseUrl: String): ByteArray? =
        suspendCancellableCoroutine { cont ->
            val dir = PlatformApi.cacheDir() + "/generated_pdfs"
            PlatformApi.makeDirs(dir)
            val path = dir + "/doc_" + PlatformApi.randomUuid() + ".pdf"
            PlatformApi.renderHtmlToPdfFile(html, false, path) { ok, _ ->
                val bytes = if (ok) PlatformApi.readFile(path) else null
                PlatformApi.deleteFile(path)
                if (cont.isActive) cont.resume(bytes)
            }
        }

    /** مشاركة ملف PDF (واتساب وغيره). */
    fun share(context: Context, bytes: ByteArray, fileName: String) {
        val dir = PlatformApi.cacheDir() + "/generated_pdfs"
        PlatformApi.makeDirs(dir)
        val safe = if (fileName.endsWith(".pdf", true)) fileName else "$fileName.pdf"
        val path = "$dir/$safe"
        PlatformApi.writeFile(path, bytes)
        PlatformApi.shareFile(path, "application/pdf")
    }
}
