package com.example.ui.tahrirat

import kotlinx.coroutines.IO
import com.example.compat.*
import com.example.data.tahrirat.DocType

/** نوع المادة الدراسية في الابتدائي: يحدد أدوات الكتابة التي تُعرض للمعلم وهياكل الأوراق الجاهزة. */
enum class SubjectKind { ISLAMIC, ARABIC, FRENCH, MATH, SCIENCE, SOCIAL, CIVICS, ART, PE }

data class TahSubject(val code: String, val name: String, val kind: SubjectKind)

/** رمز المادة في التخطيط السنوي (TIS, AR, FR...) ← نوعها. */
fun subjectKindOfCode(code: String): SubjectKind? = when (code.uppercase()) {
    "TIS", "ISL", "TI" -> SubjectKind.ISLAMIC
    "AR" -> SubjectKind.ARABIC
    "FR" -> SubjectKind.FRENCH
    "MATH" -> SubjectKind.MATH
    "SCI" -> SubjectKind.SCIENCE
    "SOC" -> SubjectKind.SOCIAL
    "CIV" -> SubjectKind.CIVICS
    "ART" -> SubjectKind.ART
    "EPS" -> SubjectKind.PE
    else -> null
}

/** اسم المادة كما يُعرض: «التاريخ والجغرافيا» لا «الاجتماعيات». */
fun subjectDisplayName(code: String, planName: String): String =
    if (subjectKindOfCode(code) == SubjectKind.SOCIAL) "التاريخ والجغرافيا" else planName

/** ما يُعرض من أدوات الإدراج لكل مادة. */
data class ToolSet(
    val exercise: Boolean = true,
    val math: Boolean = false,
    val verticalOp: Boolean = false,
    val quran: Boolean = false,
    val verse: Boolean = false,
    val numberedText: Boolean = false,
    val checkbox: Boolean = true
)

fun toolsFor(kind: SubjectKind?): ToolSet = when (kind) {
    SubjectKind.ISLAMIC -> ToolSet(quran = true, numberedText = true)
    SubjectKind.ARABIC -> ToolSet(quran = true, verse = true, numberedText = true)
    SubjectKind.FRENCH -> ToolSet(numberedText = true)
    SubjectKind.MATH -> ToolSet(math = true, verticalOp = true)
    SubjectKind.SCIENCE -> ToolSet(math = true)
    else -> ToolSet()
}

/** هيكل جاهز: عناوين فقط (لا محتوى)، يملؤها المعلم. */
data class Skeleton(val name: String, val heads: List<String>, val withPoints: Boolean)

fun skeletonsFor(kind: SubjectKind?, type: String, lang: DocLang): List<Skeleton> {
    val timed = DocType.timed(type)
    if (lang == DocLang.FR) {
        return when (type) {
            DocType.LESSON -> listOf(Skeleton("Leçon", listOf("Objectifs", "Observation", "Je retiens", "J'applique"), false))
            DocType.SERIES -> listOf(Skeleton("Série de 5 exercices", (1..5).map { "Exercice $it" }, false))
            else -> listOf(
                Skeleton("Lecture – Langue – Orthographe – Production", listOf("Lecture et compréhension", "Langue (grammaire, conjugaison, vocabulaire)", "Orthographe / Dictée", "Production écrite"), timed),
                Skeleton("4 exercices", (1..4).map { "Exercice $it" }, timed)
            )
        }
    }
    val numbered = { n: Int, w: String -> (1..n).map { "$w $it" } }
    return when (type) {
        DocType.LESSON -> listOf(Skeleton("درس: أهداف ومحتوى وتطبيق", listOf("الأهداف", "المحتوى", "التطبيق"), false))
        DocType.SERIES -> listOf(
            Skeleton("5 تمارين", numbered(5, "التمرين"), false),
            Skeleton("8 تمارين", numbered(8, "التمرين"), false)
        )
        else -> when (kind) {
            SubjectKind.ARABIC -> listOf(
                Skeleton("الفهم – اللغة – الإملاء – التعبير", listOf("الفهم", "الظاهرة اللغوية", "الإملاء", "التعبير الكتابي"), timed),
                Skeleton("4 تمارين", numbered(4, "التمرين"), timed)
            )
            SubjectKind.MATH -> listOf(
                Skeleton("4 تمارين ومسألة", numbered(4, "التمرين") + "المسألة", timed),
                Skeleton("5 تمارين", numbered(5, "التمرين"), timed)
            )
            SubjectKind.SCIENCE, SubjectKind.SOCIAL -> listOf(
                Skeleton("4 تمارين", numbered(4, "التمرين"), timed),
                Skeleton("3 أسئلة ووضعية", numbered(3, "السؤال") + "الوضعية", timed)
            )
            else -> listOf(
                Skeleton("4 أسئلة", numbered(4, "السؤال"), timed),
                Skeleton("4 تمارين", numbered(4, "التمرين"), timed)
            )
        }
    }
}

/** HTML الهيكل لإدراجه في الورقة. */
fun skeletonHtml(s: Skeleton, ptsLabel: String): String {
    val sb = StringBuilder()
    s.heads.forEachIndexed { i, h ->
        val esc = h.replace("&", "&amp;").replace("<", "&lt;")
        sb.append("<h3><span>").append(esc).append("</span><span class=\"r\">")
            .append(if (s.withPoints) ptsLabel else "").append("</span></h3><p").append(if (i == 0) " data-c" else "").append("><br></p>")
    }
    return sb.toString()
}
