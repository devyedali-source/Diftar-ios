package com.example.ui.utils

import kotlinx.coroutines.IO
import com.example.compat.*

/**
 * مرجع واحد لجنس التلميذ في كل التطبيق (العدّ والأيقونات والكشوف).
 * قد تصل قيمة الجنس بصيغ مختلفة (أنثى، انثى، بنت، F، Fille...) من لوائح مستوردة أو نسخ قديمة،
 * فالأنثى تُعرف بالنمط لا بالمساواة الحرفية، وغير ذلك يُعدّ ذكرًا (القيمة الافتراضية للتلميذ).
 */
fun isGirlGender(g: String?): Boolean {
    if (g.isNullOrBlank()) return false
    val n = java.text.Normalizer.normalize(g.trim().lowercase(), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}"), "").replace(Regex("[أإآ]"), "ا").replace(".", "").replace(" ", "")
    return n.contains("انث") || n.contains("بنت") || n == "f" || n.startsWith("fem") || n.startsWith("fille")
}

/** الصيغة القياسية المخزَّنة: «أنثى» أو «ذكر». */
fun normalizeGender(g: String?): String = if (isGirlGender(g)) "أنثى" else "ذكر"
