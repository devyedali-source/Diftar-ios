package com.example.ui.utils

import com.example.compat.*
import android.content.Context
import android.widget.Toast
import com.example.data.models.ClassSection
import com.example.data.models.Student

/** تصدير لائحة التلاميذ إلى Excel: غير متاح بعد على الآيفون. */
object StudentXlsxExport {
    fun build(students: List<Student>, sheetName: String, sec: ClassSection? = null): ByteArray = ByteArray(0)

    fun share(context: Context, students: List<Student>, sec: ClassSection) {
        Toast.makeText(context, uiT("تصدير Excel غير متاح بعد على الآيفون"), Toast.LENGTH_LONG).show()
    }
}
