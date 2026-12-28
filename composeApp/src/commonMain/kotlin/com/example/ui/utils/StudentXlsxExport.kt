package com.example.ui.utils

import kotlinx.coroutines.IO
import com.example.compat.*
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.models.ClassSection
import com.example.data.models.Student
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** تنزيل معلومات تلاميذ القسم كملف Excel (xlsx) حقيقي، يُكتب مباشرة دون مكتبات إضافية. */
object StudentXlsxExport {
    private val headers = listOf(
        "الرقم", "الاسم بالعربية", "الاسم بالفرنسية", "الجنس", "تاريخ الميلاد", "مكان الولادة",
        "الرقم المدرسي", "الرقم الوطني", "هاتف الوكيل 1", "هاتف الوكيل 2", "الملاحظات الصحية"
    )

    private fun esc(s: String): String {
        val sb = StringBuilder()
        for (c in s) {
            when {
                c == '&' -> sb.append("&amp;")
                c == '<' -> sb.append("&lt;")
                c == '>' -> sb.append("&gt;")
                c == '"' -> sb.append("&quot;")
                c.code < 32 && c != '\n' && c != '\t' -> {}
                else -> sb.append(c)
            }
        }
        return sb.toString()
    }

    private fun colName(i: Int): String = ('A' + i).toString()

    private fun cell(col: Int, row: Int, text: String, style: Int = 0): String =
        "<c r=\"${colName(col)}$row\" t=\"inlineStr\"${if (style != 0) " s=\"$style\"" else ""}><is><t xml:space=\"preserve\">${esc(text)}</t></is></c>"

    fun build(students: List<Student>, sheetName: String, sec: ClassSection? = null): ByteArray {
        val sheet = StringBuilder()
        sheet.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>")
        sheet.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">")
        sheet.append("<sheetViews><sheetView rightToLeft=\"1\" workbookViewId=\"0\"><pane ySplit=\"6\" topLeftCell=\"A7\" activePane=\"bottomLeft\" state=\"frozen\"/></sheetView></sheetViews>")
        sheet.append("<cols>")
        val widths = listOf(8, 30, 30, 9, 14, 20, 16, 18, 16, 16, 28)
        widths.forEachIndexed { i, w -> sheet.append("<col min=\"${i + 1}\" max=\"${i + 1}\" width=\"$w\" customWidth=\"1\"/>") }
        sheet.append("</cols><sheetData>")
        val top = listOf(
            "الجمهورية الإسلامية الموريتانية  -  شرف - إخاء - عدل",
            "وزارة التربية وإصلاح النظام التعليمي",
            "الإدارة الجهوية للتربية: ${sec?.wilaya.orEmpty()}      المفتشية: ${sec?.moughataa.orEmpty()}",
            "المدرسة: ${sec?.schoolName.orEmpty()}      القسم: ${sheetName}      السنة الدراسية: ${sec?.academicYear.orEmpty()}",
            "لائحة تلاميذ القسم"
        )
        top.forEachIndexed { i, t -> sheet.append("<row r=\"${i + 1}\">${cell(0, i + 1, t, 2)}</row>") }
        sheet.append("<row r=\"6\">")
        headers.forEachIndexed { i, h -> sheet.append(cell(i, 6, h, 1)) }
        sheet.append("</row>")
        students.sortedBy { it.id }.forEachIndexed { idx, st ->
            val r = idx + 7
            sheet.append("<row r=\"$r\">")
            sheet.append("<c r=\"A$r\"><v>${idx + 1}</v></c>")
            sheet.append(cell(1, r, st.name))
            sheet.append(cell(2, r, st.frenchName))
            sheet.append(cell(3, r, st.gender))
            sheet.append(cell(4, r, st.birthDate.orEmpty()))
            sheet.append(cell(5, r, st.birthPlace.orEmpty()))
            sheet.append(cell(6, r, st.schoolId))
            sheet.append(cell(7, r, st.nationalId))
            sheet.append(cell(8, r, st.parentPhone1))
            sheet.append(cell(9, r, st.parentPhone2))
            sheet.append(cell(10, r, st.healthNotes))
            sheet.append("</row>")
        }
        sheet.append("</sheetData><mergeCells count=\"5\"><mergeCell ref=\"A1:J1\"/><mergeCell ref=\"A2:J2\"/><mergeCell ref=\"A3:J3\"/><mergeCell ref=\"A4:J4\"/><mergeCell ref=\"A5:J5\"/></mergeCells></worksheet>")

        val safeName = sheetName.replace(Regex("[\\\\/?*\\[\\]:]"), " ").trim().take(31).ifBlank { "التلاميذ" }
        val files = linkedMapOf(
            "[Content_Types].xml" to "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\"><Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/><Default Extension=\"xml\" ContentType=\"application/xml\"/><Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/><Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/><Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/></Types>",
            "_rels/.rels" to "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/></Relationships>",
            "xl/workbook.xml" to "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"><sheets><sheet name=\"${esc(safeName)}\" sheetId=\"1\" r:id=\"rId1\"/></sheets></workbook>",
            "xl/_rels/workbook.xml.rels" to "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/><Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/></Relationships>",
            "xl/styles.xml" to "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><fonts count=\"3\"><font><sz val=\"11\"/><name val=\"Calibri\"/></font><font><b/><sz val=\"11\"/><name val=\"Calibri\"/></font><font><b/><sz val=\"13\"/><name val=\"Calibri\"/></font></fonts><fills count=\"3\"><fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill><fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFD9E1F2\"/></patternFill></fill></fills><borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders><cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs><cellXfs count=\"3\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/><xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\"/><xf numFmtId=\"0\" fontId=\"2\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyAlignment=\"1\"><alignment horizontal=\"center\"/></xf></cellXfs></styleSheet>",
            "xl/worksheets/sheet1.xml" to sheet.toString()
        )
        val bo = java.io.ByteArrayOutputStream()
        ZipOutputStream(bo).use { z ->
            files.forEach { (n, c) ->
                z.putNextEntry(ZipEntry(n)); z.write(c.toByteArray(Charsets.UTF_8)); z.closeEntry()
            }
        }
        return bo.toByteArray()
    }

    fun share(context: Context, students: List<Student>, sec: ClassSection) {
        val className = sec.name
        try {
            val dir = File(context.cacheDir, "xlsx").apply { mkdirs() }
            val file = File(dir, "معلومات_تلاميذ_قسم_${className.replace(" ", "_")}.xlsx")
            FileOutputStream(file).use { it.write(build(students, className, sec)) }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(send, "معلومات التلاميذ Excel").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
        } catch (e: Exception) {
            Toast.makeText(context, "تعذّر إنشاء ملف Excel: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }
}
