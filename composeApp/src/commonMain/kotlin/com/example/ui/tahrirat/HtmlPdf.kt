package com.example.ui.tahrirat

import kotlinx.coroutines.IO
import com.example.compat.*
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.print.DocPdfWriter
import android.print.PrintAttributes
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.FileProvider
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File

/**
 * ورقة HTML (المعادلات والصور والآيات) ← PDF بحجم A4: تُحمَّل في WebView خارج الشاشة،
 * وتنتظر حتى تنتهي المعادلات والخطوط (doc.js يستدعي Bridge.ready)، ثم تُكتب PDF.
 */
object HtmlPdf {
    @SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
    suspend fun build(context: Context, html: String, baseUrl: String): ByteArray? = withContext(Dispatchers.Main) {
        val ready = CompletableDeferred<Unit>()
        val web = WebView(context)
        try {
            web.settings.javaScriptEnabled = true
            web.settings.allowFileAccess = false
            web.addJavascriptInterface(object {
                @JavascriptInterface fun ready() { ready.complete(Unit) }
            }, "Bridge")
            web.webViewClient = WebViewClient()
            val w = 1240; val h = 1754
            web.measure(android.view.View.MeasureSpec.makeMeasureSpec(w, android.view.View.MeasureSpec.EXACTLY),
                android.view.View.MeasureSpec.makeMeasureSpec(h, android.view.View.MeasureSpec.EXACTLY))
            web.layout(0, 0, w, h)
            web.loadDataWithBaseURL(baseUrl, html, "text/html", "utf-8", null)
            withTimeout(25_000) { ready.await() }
            val out = File(context.cacheDir, "doc_${System.nanoTime()}.pdf")
            val attrs = PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                .setResolution(PrintAttributes.Resolution("pdf", "pdf", 300, 300))
                .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                .build()
            val written = CompletableDeferred<Boolean>()
            DocPdfWriter.write(web.createPrintDocumentAdapter("doc"), attrs, out) { written.complete(it) }
            val ok = withTimeout(25_000) { written.await() }
            val bytes = if (ok && out.length() > 0) out.readBytes() else null
            out.delete()
            bytes
        } catch (e: Exception) {
            null
        } finally {
            web.destroy()
        }
    }

    /** مشاركة ملف PDF (واتساب وغيره). */
    fun share(context: Context, bytes: ByteArray, fileName: String) {
        val dir = File(context.cacheDir, "generated_pdfs").apply { mkdirs() }
        val f = File(dir, fileName)
        f.writeBytes(bytes)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, fileName).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
    }
}
