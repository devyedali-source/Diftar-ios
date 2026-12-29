package com.example.ui.utils

import com.example.compat.*
import android.content.Context

/**
 * يبني ملف Excel (xlsx) حقيقيًا من جدول HTML الجاهز (جدول لائحة النتائج)، فتتطابق أرقام Excel مع PDF تمامًا
 * لأنهما يخرجان من الحساب نفسه. أعمدة الأرقام المدرسية والوطنية تبقى نصًا حتى لا تضيع الأصفار.
 */
object SimpleXlsx {
    private fun esc(s: String): String {
        val sb = StringBuilder()
        for (c in s) when {
            c == '&' -> sb.append("&amp;")
            c == '<' -> sb.append("&lt;")
            c == '>' -> sb.append("&gt;")
            c == '"' -> sb.append("&quot;")
            c.code < 32 && c != '\n' && c != '\t' -> {}
            else -> sb.append(c)
        }
        return sb.toString()
    }

    private fun colName(i: Int): String {
        var n = i
        val sb = StringBuilder()
        do { sb.insert(0, 'A' + (n % 26)); n = n / 26 - 1 } while (n >= 0)
        return sb.toString()
    }

    private fun clean(s: String): String = s
        .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), " ")
        .replace(Regex("<[^>]*>"), "")
        .replace("&nbsp;", " ").replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&amp;", "&")
        .replace(Regex("[\\u200E\\u200F\\u202A-\\u202E\\u2066-\\u2069]"), "")
        .replace(Regex("\\s+"), " ").trim()

    /** صفوف الجدول (الرأس أولًا) كنصوص نظيفة. */
    fun tableRows(html: String): List<List<String>> {
        val tbl = Regex("<table class=\"sheet-table\".*?</table>", RegexOption.DOT_MATCHES_ALL).find(html)?.value ?: return emptyList()
        val rows = Regex("<tr[^>]*>(.*?)</tr>", RegexOption.DOT_MATCHES_ALL).findAll(tbl).map { it.groupValues[1] }
        return rows.map { r ->
            Regex("<t[hd][^>]*>(.*?)</t[hd]>", RegexOption.DOT_MATCHES_ALL).findAll(r).map { clean(it.groupValues[1]) }.toList()
        }.filter { it.isNotEmpty() }.toList()
    }

    fun fromHtmlTable(html: String, topLines: List<String>, sheetName: String, sign: Boolean = false): ByteArray {
        val rows = tableRows(html)
        val cols = rows.maxOfOrNull { it.size } ?: 1
        val header = rows.firstOrNull().orEmpty()
        // أعمدة تبقى نصًا مهما كان محتواها: الاسم والرقم المدرسي والوطني
        val textCols = header.mapIndexedNotNull { i, h ->
            if (h.contains("الرقم المدرسي") || h.contains("الرقم الوطني") || h.contains("الاسم") || h.contains("RIM") || h.contains("NNI")) i else null
        }.toSet()
        val numRe = Regex("^-?\\d+(\\.\\d+)?$")
        val headerRow = topLines.size + 1
        val sheet = StringBuilder()
        sheet.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>")
        sheet.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">")
        sheet.append("<sheetViews><sheetView rightToLeft=\"1\" workbookViewId=\"0\"><pane ySplit=\"$headerRow\" topLeftCell=\"A${headerRow + 1}\" activePane=\"bottomLeft\" state=\"frozen\"/></sheetView></sheetViews>")
        sheet.append("<cols>")
        for (i in 0 until cols) {
            val h = header.getOrNull(i).orEmpty()
            val w = if (h.contains("الاسم")) 34 else if (h.contains("الملاحظة")) 26 else if (h.contains("الرقم المدرسي") || h.contains("الرقم الوطني")) 16 else 12
            sheet.append("<col min=\"${i + 1}\" max=\"${i + 1}\" width=\"$w\" customWidth=\"1\"/>")
        }
        sheet.append("</cols><sheetData>")
        topLines.forEachIndexed { i, t ->
            val r = i + 1
            sheet.append("<row r=\"$r\"><c r=\"A$r\" t=\"inlineStr\" s=\"2\"><is><t xml:space=\"preserve\">${esc(t)}</t></is></c></row>")
        }
        rows.forEachIndexed { ri, cells ->
            val r = headerRow + ri
            sheet.append("<row r=\"$r\">")
            cells.forEachIndexed { ci, text ->
                val ref = "${colName(ci)}$r"
                if (ri > 0 && ci !in textCols && numRe.matches(text)) {
                    sheet.append("<c r=\"$ref\"><v>$text</v></c>")
                } else {
                    sheet.append("<c r=\"$ref\" t=\"inlineStr\"${if (ri == 0) " s=\"1\"" else ""}><is><t xml:space=\"preserve\">${esc(text)}</t></is></c>")
                }
            }
            sheet.append("</row>")
        }
        if (sign) {
            // ختم الأصالة: توقيع رقمي لمحتوى اللائحة؛ يتحقق منه المدير عند الاستلام
            val sr = headerRow + rows.size
            val sig = com.example.data.classpack.Authenticity.hmacHex(com.example.data.classpack.Authenticity.payload(topLines.lastOrNull { it.contains("لائحة النتائج التفصيلية") }.orEmpty(), rows))
            sheet.append("<row r=\"$sr\"><c r=\"A$sr\" t=\"inlineStr\"><is><t>${com.example.data.classpack.Authenticity.XLSX_MARK}</t></is></c><c r=\"B$sr\" t=\"inlineStr\"><is><t>$sig</t></is></c></row>")
        }
        val last = colName((cols - 1).coerceAtLeast(0))
        sheet.append("</sheetData><mergeCells count=\"${topLines.size}\">")
        topLines.indices.forEach { i -> sheet.append("<mergeCell ref=\"A${i + 1}:$last${i + 1}\"/>") }
        sheet.append("</mergeCells></worksheet>")

        val safeName = sheetName.replace(Regex("[\\\\/?*\\[\\]:]"), " ").trim().take(31).ifBlank { "اللائحة" }
        val files = listOf(
            "[Content_Types].xml" to "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\"><Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/><Default Extension=\"xml\" ContentType=\"application/xml\"/><Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/><Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/><Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/></Types>",
            "_rels/.rels" to "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/></Relationships>",
            "xl/workbook.xml" to "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"><sheets><sheet name=\"${esc(safeName)}\" sheetId=\"1\" r:id=\"rId1\"/></sheets></workbook>",
            "xl/_rels/workbook.xml.rels" to "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/><Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/></Relationships>",
            "xl/styles.xml" to "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><fonts count=\"3\"><font><sz val=\"11\"/><name val=\"Calibri\"/></font><font><b/><sz val=\"11\"/><name val=\"Calibri\"/></font><font><b/><sz val=\"13\"/><name val=\"Calibri\"/></font></fonts><fills count=\"3\"><fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill><fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFD9E1F2\"/></patternFill></fill></fills><borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders><cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs><cellXfs count=\"3\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/><xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyAlignment=\"1\"><alignment horizontal=\"center\" wrapText=\"1\"/></xf><xf numFmtId=\"0\" fontId=\"2\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyAlignment=\"1\"><alignment horizontal=\"center\"/></xf></cellXfs></styleSheet>",
            "xl/worksheets/sheet1.xml" to sheet.toString()
        ).map { it.first to it.second.encodeToByteArray() }
        return MiniZip.zip(files)
    }

    /** مشاركة ملف xlsx على الآيفون عبر ورقة المشاركة. */
    fun share(context: Context, bytes: ByteArray, fileName: String, chooserTitle: String) {
        try {
            val dir = PlatformApi.cacheDir() + "/xlsx"
            PlatformApi.makeDirs(dir)
            val path = dir + "/" + fileName.replace(Regex("[\\\\/:*?\"<>|]"), "_")
            PlatformApi.writeFile(path, bytes)
            PlatformApi.shareFile(path, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
        } catch (e: Exception) {
            Toast.makeText(context, "تعذّر إنشاء ملف Excel: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
