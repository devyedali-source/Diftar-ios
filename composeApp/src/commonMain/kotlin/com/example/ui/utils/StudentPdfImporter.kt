package com.example.ui.utils

import com.example.compat.*
import android.content.Context
import android.net.Uri

/** قراءة لائحة PDF: غير متاحة بعد على الآيفون (تعتمد على مكتبة PDFBox الخاصة بأندرويد). */
object StudentPdfImporter {
    fun read(context: Context, uri: Uri): List<ImportedStudent> = emptyList()
}
