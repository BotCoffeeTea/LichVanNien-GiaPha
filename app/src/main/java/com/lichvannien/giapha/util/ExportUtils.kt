package com.lichvannien.giapha.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object ExportUtils {
    /** Keeps the off-screen WebView strongly reachable until its print adapter is created. */
    private val printingViews = mutableSetOf<WebView>()

    fun shareText(context: Context, title: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    /** In tài liệu HTML qua PrintManager (khổ A4). */
    fun printHtml(context: Context, title: String, html: String) {
        val webView = WebView(context)
        printingViews.add(webView)
        var started = false
        webView.settings.javaScriptEnabled = false
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                if (started) return
                started = true
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
                val adapter = webView.createPrintDocumentAdapter(title)
                printingViews.remove(webView)
                printManager.print(title, adapter, PrintAttributes.Builder().build())
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    fun buildPrintHtml(title: String, bodyHtml: String): String {
        return """<!doctype html><html lang="vi"><head><meta charset="utf-8"><title>${escapeTitle(title)}</title>
<style>
@page { size: A4; margin: 12mm; }
body { font-family: "Noto Serif", Georgia, serif; color: #1C140D; font-size: 13pt; line-height: 1.45; }
h1 { color: #7F1D1D; font-size: 18pt; text-align: center; margin: 0 0 6pt; }
h2 { color: #991B1B; font-size: 14pt; margin: 14pt 0 4pt; }
.meta { text-align: center; color: #5C4028; font-size: 10pt; margin-bottom: 12pt; }
.box { background: #FEF3C7; border: 1px solid #D97706; border-radius: 8px; padding: 8pt 10pt; margin: 8pt 0; }
.body-text { white-space: pre-wrap; text-align: justify; }
.footer { margin-top: 16pt; text-align: center; font-style: italic; color: #92400E; font-size: 10pt; }
</style></head><body>$bodyHtml</body></html>"""
    }

    fun savePngToCache(context: Context, fileName: String, bitmap: Bitmap): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName)
        FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }
        return file
    }

    fun shareFile(context: Context, file: File, mime: String, title: String) {
        val uri: Uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    fun sharePng(context: Context, fileName: String, bitmap: Bitmap, title: String) {
        val file = savePngToCache(context, fileName, bitmap)
        shareFile(context, file, "image/png", title)
    }

    fun saveTextFileToCache(context: Context, fileName: String, content: String): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName)
        file.writeText(content, Charsets.UTF_8)
        return file
    }

    private fun escapeTitle(text: String): String =
        text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
}
