package com.example.ui.screens

import com.example.compat.*
import kotlinx.coroutines.IO
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.exams.ExamsRepository
import com.example.ui.theme.BentoBg
import com.example.ui.theme.BentoGrayOutline
import com.example.ui.theme.BentoLightLavender
import com.example.ui.theme.BentoPrimary
import com.example.ui.theme.BentoPrimaryDesc
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val ExamErrorColor = Color(0xFFC62828)
private val ExamPaperInk = Color(0xFF1A3A8F)
private val ExamPaperLine = Color(0xFF2B4C7E)
private val ExamPaperDesk = Color(0xFFF1F5F9)

@Composable
fun ExamProposalsScreen(
    levelCode: String,
    semaine: Int,
    subjectCode: String,
    onBack: () -> Unit,
    levelTitle: String = "",
    schoolName: String = "",
    moughataa: String = "",
    wilaya: String = "",
    viewModel: com.example.ui.TeacherViewModel? = null,
    classId: Long = 0L
) {
    androidx.compose.runtime.CompositionLocalProvider(com.example.ui.utils.LocalKeepContent provides true) {
        ExamProposalsScreenImpl(levelCode = levelCode, semaine = semaine, subjectCode = subjectCode, onBack = onBack, levelTitle = levelTitle, schoolName = schoolName, moughataa = moughataa, wilaya = wilaya, viewModel = viewModel, classId = classId)
    }
}

@Composable
private fun ExamProposalsScreenImpl(
    levelCode: String,
    semaine: Int,
    subjectCode: String,
    onBack: () -> Unit,
    levelTitle: String,
    schoolName: String,
    moughataa: String,
    wilaya: String,
    viewModel: com.example.ui.TeacherViewModel?,
    classId: Long
) {
    BackHandler { onBack() }
    val allSubjects = viewModel?.subjects?.collectAsState()?.value ?: emptyList()
    val allCust = viewModel?.customizations?.collectAsState()?.value ?: emptyList()
    // نقاط المادة في هذا القسم (بحسب المستوى، وتتبع نظام المسابقة تلقائيًا لأنها تأتي من تخصيصات المواد)
    val subjectPoints = remember(viewModel, classId, levelCode, subjectCode, allSubjects, allCust) {
        val lv = levelCode.trim().firstOrNull()?.digitToIntOrNull() ?: 0
        val keys = when (subjectCode.uppercase()) {
            "AR" -> listOf("عربية", "arabe")
            "MATH" -> listOf("رياضيات", "math")
            "TIS" -> listOf("إسلامية", "اسلامية", "islamique")
            "SCI" -> listOf("علوم", "science")
            "CIV" -> listOf("مدنية", "civique")
            "ART" -> listOf("فنية", "technique")
            "SOC" -> listOf("تاريخ", "جغرافيا", "histoire", "géographie", "geographie")
            "FR" -> listOf("فرنسية", "français", "francais")
            else -> emptyList()
        }
        if (viewModel == null || lv == 0 || keys.isEmpty()) 0
        else viewModel.buildClassSubjects(classId, lv, allSubjects, allCust)
            .firstOrNull { sub -> val n = sub.name.lowercase(); keys.any { n.contains(it) } }?.maxPoints ?: 0
    }
    val teacherName = viewModel?.teacherStampName?.collectAsState()?.value.orEmpty()
    val teacherRole = viewModel?.teacherStampRole?.collectAsState()?.value ?: "المعلم"
    val stampShape = viewModel?.teacherStampShape?.collectAsState()?.value ?: "rectangle"

    val context = LocalContext.current
    val isFrench = subjectCode.equals("FR", ignoreCase = true)
    var loading by remember { mutableStateOf(true) }
    var loadFailed by remember { mutableStateOf(false) }

    LaunchedEffect(levelCode, semaine, subjectCode) {
        val ok = withContext(Dispatchers.IO) {
            ExamsRepository.load(context) != null &&
                ExamsRepository.getSubject(context, levelCode, semaine, subjectCode) != null
        }
        loadFailed = !ok
        loading = false
    }

    if (loading) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = uiT("جارٍ تحميل المحتوى..."), fontSize = 14.sp)
        }
        return
    }

    val subject = remember(context, levelCode, semaine, subjectCode) {
        ExamsRepository.getSubject(context, levelCode, semaine, subjectCode)
    }

    val nonExam = remember(levelCode, semaine, subjectCode) {
        ExamsRepository.isNonExamSubject(levelCode, semaine, subjectCode)
    }

    if (loadFailed || subject == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = uiT("تعذّر تحميل المحتوى"),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = ExamErrorColor
            )
            Spacer(modifier = Modifier.height(16.dp))
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .background(BentoLightLavender, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "الرجوع",
                    tint = BentoPrimary
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BentoBg)
    ) {
        // Top bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(36.dp)
                        .background(BentoLightLavender, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "الرجوع",
                        tint = BentoPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = subject.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoPrimary
                    )
                    val label = if (subject.proposals.size > 10) "مقترحاً" else "مقترحات"
                    Text(
                        text = if (nonExam) uiT("لا امتحان في هذه المادة") else if (semaine == 1) "تقويم تشخيصي من برنامج القسم السابق • ${subject.proposals.size} $label" else uiTf("مقترحات امتحان الأسبوع {0} • {1} {2}", semaine, subject.proposals.size, label),
                        fontSize = 12.sp,
                        color = BentoPrimaryDesc
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(ExamPaperDesk)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            if (nonExam) {
                val lvNum = levelCode.trim().firstOrNull()?.digitToIntOrNull() ?: 1
                val frLang = false // العلوم الطبيعية مادة عربية: لا تتبع لغة التطبيق
                val lvAr = if (lvNum == 2) "السنة الثانية" else "السنة الأولى"
                val lvFr = if (lvNum == 2) "2ème année" else "1ère année"
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFD1D5DB))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (frLang) "Sciences naturelles : pas d'examen dans cette matière" else "العلوم الطبيعية: لا امتحان في هذه المادة",
                            fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = BentoPrimary
                        )
                        Text(
                            text = if (frLang)
                                "Les sciences sont enseignées en $lvFr comme prévu dans le programme annuel, mais elles ne font pas partie de l'examen ni du relevé de notes. Leur absence du relevé n'empêche pas de les enseigner."
                            else
                                "تُدرَّس مادة العلوم في $lvAr كما في البرنامج السنوي، لكنها لا تدخل في الامتحان ولا في كشف الدرجات. وعدم وجودها في الكشف لا يمنع تدريسها.",
                            fontSize = 14.sp, color = BentoPrimaryDesc, lineHeight = 22.sp
                        )
                    }
                }
            } else
            CompositionLocalProvider(LocalLayoutDirection provides (if (isFrench) LayoutDirection.Ltr else LocalLayoutDirection.current)) {
                val lvNum = levelCode.trim().firstOrNull()?.digitToIntOrNull() ?: 1
                val levelLabel = if (isFrench) (if (lvNum == 1) "1ère année" else "${lvNum}ème année") else levelTitle.ifBlank { "السنة $lvNum" }
                val dots = "........................"
                fun shown(v: String, f: (String) -> String): String = if (v.isBlank()) dots else if (isFrench) f(v) else uiT(f(v))
                val schoolShown = shown(schoolName) { com.example.ui.utils.BiFr.school(it) }
                val moughataaShown = shown(moughataa) { com.example.ui.utils.BiFr.geoLabel(it) }
                val wilayaShown = shown(wilaya) { com.example.ui.utils.BiFr.geoLabel(it) }
                val lSchool = if (isFrench) "École" else uiT("المدرسة")
                val lLevel = if (isFrench) "Niveau" else uiT("المستوى")
                val lMough = if (isFrench) "Moughataa" else uiT("المقاطعة")
                val lWilaya = if (isFrench) "Wilaya" else uiT("الولاية")
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    subject.proposals.forEachIndexed { index, proposal ->
                        ExamSheet(
                            proposal = proposal,
                            index = index,
                            subjectName = subject.name,
                            totalPoints = subjectPoints,
                            subjectCode = subjectCode,
                            isFrench = isFrench,
                            levelLabel = levelLabel,
                            schoolShown = schoolShown,
                            moughataaShown = moughataaShown,
                            wilayaShown = wilayaShown,
                            teacherName = teacherName,
                            teacherRole = teacherRole,
                            stampShape = stampShape,
                            schoolRaw = schoolName,
                            labels = listOf(lSchool, lLevel, lMough, lWilaya)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/** الكلمات بين <u>…</u> يُرسم تحتها خط (أعرب ما تحته خط)، والباقي كما هو. */
private fun examUnderlined(s: String): androidx.compose.ui.text.AnnotatedString =
    androidx.compose.ui.text.buildAnnotatedString {
        var i = 0
        val re = Regex("<u>(.*?)</u>")
        for (m in re.findAll(s)) {
            append(s.substring(i, m.range.first))
            pushStyle(androidx.compose.ui.text.SpanStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline, fontWeight = FontWeight.Bold))
            append(m.groupValues[1])
            pop()
            i = m.range.last + 1
        }
        append(s.substring(i))
    }

private data class ExamItem(val num: String, val text: String)
private data class ExamLayout(
    val ops: List<ExamItem>,
    val qs: List<ExamItem>,
    val review: List<ExamItem>,
    val hasOps: Boolean
)

private fun parseExamTask(task: String): ExamLayout {
    val ops = mutableListOf<ExamItem>()
    val qs = mutableListOf<ExamItem>()
    val review = mutableListOf<ExamItem>()
    var inOps = false
    var hasOps = false
    val numRe = Regex("^(\\d+)\\)\\s*(.*)$")
    for (rawLine in task.split("\n")) {
      val head = rawLine.trim()
      if (head.isEmpty()) continue
      if (head.startsWith("أولًا") || head.startsWith("أولاً")) { inOps = true; hasOps = true; continue }
      if (head.startsWith("ثانيًا") || head.startsWith("ثانياً")) { inOps = false; continue }
      // الأسئلة المكتوبة في سطر واحد «1) ... 2) ...» يصير كل سؤال في سطر مستقل
      for (line in splitInlineQuestions(head)) {
        val m = numRe.find(line)
        val item = if (m != null) ExamItem(m.groupValues[1], m.groupValues[2]) else ExamItem("", line)
        if (item.text.startsWith("من دروس سابقة")) {
            review.add(ExamItem(item.num, item.text.removePrefix("من دروس سابقة").trimStart(':', ' ', '：')))
        } else if (inOps) ops.add(item) else qs.add(item)
      }
    }
    return ExamLayout(ops, qs, review, hasOps)
}

/** يفصل «1) ... 2) ... 3) ...» الواردة في سطر واحد إلى أسطر؛ يشترط أن يبدأ الترقيم بـ 1 وأن يكون متسلسلًا. */
private fun splitInlineQuestions(line: String): List<String> {
    val found = Regex("(?:^|\\s)(\\d{1,2})\\)\\s").findAll(line).toList()
    val chosen = mutableListOf<Int>()
    var expected = 1
    for (mt in found) {
        if (mt.groupValues[1].toInt() == expected) {
            chosen.add(mt.range.first + (if (line[mt.range.first].isWhitespace()) 1 else 0))
            expected++
        }
    }
    if (chosen.size < 2 || chosen[0] != 0) return listOf(line)
    return chosen.indices.map { i -> line.substring(chosen[i], if (i + 1 < chosen.size) chosen[i + 1] else line.length).trim() }
}

private val ExamInk = Color.Black

@Composable
private fun ExamBadge(num: String) {
    Surface(shape = CircleShape, color = Color.White, border = BorderStroke(1.5.dp, ExamInk), modifier = Modifier.size(28.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = num, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ExamInk)
        }
    }
}

@Composable
private fun ExamDottedLine() {
    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxWidth().height(22.dp)) {
        val y = size.height - 4.dp.toPx()
        drawLine(
            color = Color.Black,
            start = androidx.compose.ui.geometry.Offset(0f, y),
            end = androidx.compose.ui.geometry.Offset(size.width, y),
            strokeWidth = 1.dp.toPx(),
            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 5.dp.toPx()))
        )
    }
}

@Composable
private fun ExamQuestionRow(item: ExamItem, lines: Int, pts: String? = null, ptsLabel: String = "ن") {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        if (item.num.isNotEmpty()) ExamBadge(item.num)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = item.text, fontSize = 16.sp, color = ExamInk, lineHeight = 26.sp, fontWeight = FontWeight.Medium)
            repeat(lines) { ExamDottedLine() }
        }
        if (pts != null) {
            Surface(shape = RoundedCornerShape(8.dp), color = Color.White, border = BorderStroke(1.dp, ExamInk)) {
                Text(text = "$pts $ptsLabel", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ExamInk, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
            }
        }
    }
}

/** تقسيم نقاط المادة على الأسئلة بالتساوي (بخطوة نصف نقطة، والباقي على الأسئلة الأولى). */
private fun splitExamPoints(total: Int, n: Int): List<String> {
    if (n <= 0 || total <= 0) return emptyList()
    val units = total * 2
    val base = units / n
    val rem = units % n
    return List(n) { i ->
        val u = base + if (i < rem) 1 else 0
        if (u % 2 == 0) (u / 2).toString() else "${u / 2}.5"
    }
}

/** مستطيل مدوَّر لكلّ تمرين، وعلى حافته العلوية شريط عنوان مدوَّر فيه رسم صغير. */
@Composable
private fun ExamExerciseBox(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(2.dp, ExamInk),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White,
                border = BorderStroke(2.dp, ExamInk)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = ExamInk, modifier = Modifier.size(20.dp))
                    Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = ExamInk)
                }
            }
            content()
        }
    }
}

@Composable
private fun ExamInfoCell(text: String, modifier: Modifier) {
    Text(text = text, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ExamInk, modifier = modifier.padding(horizontal = 8.dp, vertical = 6.dp))
}

@Composable
private fun ExamSheet(
    proposal: com.example.data.exams.ExamProposal,
    index: Int,
    subjectName: String,
    totalPoints: Int,
    subjectCode: String,
    isFrench: Boolean,
    levelLabel: String,
    schoolShown: String,
    moughataaShown: String,
    wilayaShown: String,
    teacherName: String,
    teacherRole: String,
    stampShape: String,
    schoolRaw: String,
    labels: List<String>
) {
    val isMath = subjectCode.equals("MATH", ignoreCase = true)
    val layout = remember(proposal.task) { parseExamTask(proposal.task) }
    val dots = "........................"
    val ptsLabel = if (isFrench) "pts" else "ن"
    val teacherShown = teacherName.ifBlank { dots }
    val lTeacher = if (isFrench) "Maître(sse)" else uiT("المعلم(ة)")
    val topic = remember(proposal.title) {
        proposal.title.substringAfter(":", proposal.title).trim().replace(Regex("\\s*\\(\\d+\\)$"), "")
    }
    val isDiag = proposal.id.contains("-W1-")
    val termNo = Regex("-F(\\d)-").find(proposal.id)?.groupValues?.get(1)?.toIntOrNull() ?: 0
    val termAr = when (termNo) { 1 -> "الفصل الأول"; 2 -> "الفصل الثاني"; 3 -> "الفصل الثالث"; else -> "" }
    val termFr = when (termNo) { 1 -> "1er trimestre"; 2 -> "2e trimestre"; 3 -> "3e trimestre"; else -> "" }
    val ribbon = if (isFrench) (if (isDiag) "Évaluation diagnostique : $subjectName" else if (termFr.isEmpty()) "Examen : $subjectName" else "Examen du $termFr : $subjectName")
                 else (if (isDiag) "تقويم تشخيصي في مادة $subjectName" else if (termAr.isEmpty()) "امتحان في مادة $subjectName" else "امتحان $termAr في مادة $subjectName")
    val exOps = if (isFrench) "Exercice 1 : Calculs" else "التمرين الأول: العمليات"
    val exSit = when {
        isFrench -> "Situation"
        layout.hasOps -> "التمرين الثاني: الوضعية" + if (topic.isNotBlank()) " ($topic)" else ""
        else -> "الوضعية" + if (topic.isNotBlank()) ": $topic" else ""
    }
    val exText = if (isFrench) "Texte" else "النص" + if (topic.isNotBlank()) ": $topic" else ""
    val exQs = if (isFrench) "Questions" else "الأسئلة"
    val exReview = if (isFrench) "Révision" else "من دروس سابقة"
    val goodLuck = if (isFrench) "Bon courage" else "بالتوفيق"
    // أقسام الورقة: الصيغة الجديدة (## عنوان) أو الصيغة القديمة (عمليات/وضعية/نص/أسئلة/مراجعة)
    val secs = remember(proposal.task, proposal.ctx, isFrench, isMath) {
        parseSectionedTask(proposal.task) ?: buildList {
            if (layout.ops.isNotEmpty()) add(ExamSec(exOps, null, layout.ops))
            if (isMath || isFrench) {
                add(ExamSec(if (isMath) exSit else exText, proposal.ctx.ifBlank { null }, layout.qs))
            } else {
                if (proposal.ctx.isNotBlank()) add(ExamSec(exText, proposal.ctx, emptyList()))
                if (layout.qs.isNotEmpty()) add(ExamSec(exQs, null, layout.qs))
            }
            if (layout.review.isNotEmpty()) add(ExamSec(exReview, null, layout.review.map { ExamItem(it.num, it.text) }))
        }
    }
    val nQ = secs.sumOf { it.items.size }
    val pts = remember(totalPoints, nQ) { splitExamPoints(totalPoints, nQ) }
    fun ptAt(i: Int): String? = pts.getOrNull(i)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var sharing by remember { mutableStateOf(false) }
    fun shareExam() {
        if (sharing) return
        sharing = true
        var run = 0
        val sections = secs.map { sc ->
            val ps = sc.items.indices.map { ptAt(run + it) }
            run += sc.items.size
            ExamPdfSection(sc.title, sc.ctx, sc.items, ps)
        }
        val html = ExamPdfExport.html(
            isFrench = isFrench, ribbon = ribbon,
            infoRows = listOf(
                listOf("${labels[0]}: $schoolShown", "${labels[1]}: $levelLabel"),
                listOf("${labels[2]}: $moughataaShown", "${labels[3]}: $wilayaShown"),
                listOf("$lTeacher: $teacherShown", if (totalPoints > 0) (if (isFrench) "Note : ...... / $totalPoints" else "العلامة: ...... / $totalPoints") else "")
            ),
            sections = sections, ptsLabel = ptsLabel, goodLuck = goodLuck,
            stampLines = if (teacherName.isNotBlank()) listOf(teacherRole, teacherName, schoolRaw) else emptyList()
        )
        scope.launch {
            val bytes = com.example.ui.tahrirat.HtmlPdf.build(context, html, "file:///android_asset/doc/")
            sharing = false
            if (bytes == null) {
                android.widget.Toast.makeText(context, uiT("تعذر إنشاء ملف PDF، حاول مرة أخرى."), android.widget.Toast.LENGTH_LONG).show()
            } else {
                val name = "${ribbon} - ${levelLabel} - ${index + 1}.pdf".replace(Regex("[\\\\/:*?\"<>|]"), " ")
                try { com.example.ui.tahrirat.HtmlPdf.share(context, bytes, name) } catch (e: Exception) {
                    android.widget.Toast.makeText(context, uiT("تعذرت مشاركة الملف."), android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
    // زر مشاركة خاص بامتحانات أسابيع الامتحانات فقط (محتوى بقية الأسابيع حصري ولا يُشارَك)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        OutlinedButton(
            onClick = { shareExam() },
            enabled = !sharing,
            border = BorderStroke(1.5.dp, ExamInk),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = ExamInk)
        ) {
            Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = if (sharing) (if (isFrench) "Préparation..." else "جارٍ التجهيز...") else (if (isFrench) "Partager l'examen" else "مشاركة الامتحان"), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = maxWidth * 1.414f)
                .shadow(2.dp, RoundedCornerShape(4.dp)),
            color = Color.White,
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(1.dp, Color(0xFFBDBDBD))
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // رسومات خلفية خفيفة (خطوط سوداء رفيعة شفّافة)
                val wm = Color.Black.copy(alpha = 0.06f)
                Icon(
                    imageVector = if (isMath) androidx.compose.material.icons.Icons.Outlined.Calculate else androidx.compose.material.icons.Icons.Outlined.MenuBook,
                    contentDescription = null, tint = wm,
                    modifier = Modifier.align(Alignment.Center).size(190.dp)
                )
                Icon(
                    imageVector = if (isMath) androidx.compose.material.icons.Icons.Outlined.Straighten else androidx.compose.material.icons.Icons.Outlined.Edit,
                    contentDescription = null, tint = wm,
                    modifier = Modifier.align(Alignment.BottomStart).padding(8.dp).size(110.dp)
                )
                Icon(
                    imageVector = if (isMath) androidx.compose.material.icons.Icons.Outlined.Extension else androidx.compose.material.icons.Icons.Outlined.AutoStories,
                    contentDescription = null, tint = wm,
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 90.dp, end = 4.dp).size(90.dp)
                )

                Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // شريط عنوان الامتحان
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White,
                        border = BorderStroke(2.5.dp, ExamInk),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(androidx.compose.material.icons.Icons.Outlined.Star, null, tint = ExamInk, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(ribbon, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = ExamInk)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(androidx.compose.material.icons.Icons.Outlined.Star, null, tint = ExamInk, modifier = Modifier.size(20.dp))
                        }
                    }

                    // جدول المعلومات
                    Surface(shape = RoundedCornerShape(12.dp), color = Color.White, border = BorderStroke(1.5.dp, ExamInk)) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                                ExamInfoCell("${labels[0]}: $schoolShown", Modifier.weight(1.3f))
                                Box(Modifier.width(1.dp).fillMaxHeight().background(ExamInk))
                                ExamInfoCell("${labels[1]}: $levelLabel", Modifier.weight(1f))
                            }
                            HorizontalDivider(color = ExamInk, thickness = 1.dp)
                            Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                                ExamInfoCell("${labels[2]}: $moughataaShown", Modifier.weight(1f))
                                Box(Modifier.width(1.dp).fillMaxHeight().background(ExamInk))
                                ExamInfoCell("${labels[3]}: $wilayaShown", Modifier.weight(1f))
                            }
                            HorizontalDivider(color = ExamInk, thickness = 1.dp)
                            Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                                ExamInfoCell("$lTeacher: $teacherShown", Modifier.weight(1.3f))
                                if (totalPoints > 0) {
                                    Box(Modifier.width(1.dp).fillMaxHeight().background(ExamInk))
                                    ExamInfoCell((if (isFrench) "Note : ......" else "العلامة: ......") + " / $totalPoints", Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    var runIdx = 0
                    secs.forEach { sc ->
                        val start = runIdx
                        runIdx += sc.items.size
                        ExamExerciseBox(sc.title, examSectionIcon(sc.title)) {
                            if (!sc.ctx.isNullOrBlank()) {
                                androidx.compose.material3.Text(
                                    text = examUnderlined(sc.ctx),
                                    fontSize = 17.sp,
                                    color = ExamInk,
                                    lineHeight = 31.sp
                                )
                                if (sc.items.isNotEmpty()) HorizontalDivider(color = ExamInk, thickness = 1.dp)
                            }
                            sc.items.forEachIndexed { i, q -> ExamQuestionRow(q, 2, ptAt(start + i), ptsLabel) }
                        }
                    }

                    // التذييل: شريط التوفيق + اسم المعلم + الطابع
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(50), color = Color.White, border = BorderStroke(2.dp, ExamInk)) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(androidx.compose.material.icons.Icons.Outlined.Star, null, tint = ExamInk, modifier = Modifier.size(18.dp))
                                Text(goodLuck, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = ExamInk)
                            }
                        }
                        if (teacherName.isNotBlank()) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                com.example.ui.components.OfficialStampVisual(
                                    roleTitle = teacherRole,
                                    personName = teacherName,
                                    schoolName = schoolRaw,
                                    shape = stampShape,
                                    scaleSize = 130.dp
                                )
                                com.example.ui.components.TeacherSignatureUnderStamp(teacherName, 130f)
                            }
                        }
                    }
                }
            }
        }
    }
    }
}

private class ExamSec(val title: String, val ctx: String?, val items: List<ExamItem>)

/** الصيغة الجديدة: «## عنوان التمرين» ثم «> نص/وضعية» ثم أسئلة مرقمة «N) ...». تُرجع null إن لم تكن الصيغة جديدة. */
private fun parseSectionedTask(task: String): List<ExamSec>? {
    if (!task.lineSequence().any { it.trim().startsWith("## ") }) return null
    val out = mutableListOf<ExamSec>()
    var title: String? = null
    val ctx = StringBuilder()
    var items = mutableListOf<ExamItem>()
    fun flush() {
        title?.let { out.add(ExamSec(it, ctx.toString().trim().ifBlank { null }, items)) }
        ctx.clear(); items = mutableListOf()
    }
    val numRe = Regex("^(\\d+)\\)\\s*(.*)$")
    for (raw in task.split("\n")) {
        val line = raw.trim()
        if (line.isEmpty()) continue
        when {
            line.startsWith("## ") -> { flush(); title = line.removePrefix("## ").trim() }
            line.startsWith("> ") -> { if (ctx.isNotEmpty()) ctx.append("\n"); ctx.append(line.removePrefix("> ")) }
            else -> { val m = numRe.find(line); items.add(if (m != null) ExamItem(m.groupValues[1], m.groupValues[2]) else ExamItem("", line)) }
        }
    }
    flush()
    return out
}

private fun examSectionIcon(title: String): androidx.compose.ui.graphics.vector.ImageVector {
    val i = androidx.compose.material.icons.Icons.Outlined
    return when {
        title.contains("عمليات") || title.contains("عددية") || title.contains("Calcul") -> i.Calculate
        title.contains("قياس") || title.contains("Mesure") -> i.Straighten
        title.contains("هندس") || title.contains("Géom") || title.contains("وضعية") || title.contains("مسألة") || title.contains("Problème") -> i.Extension
        title.contains("نص") || title.contains("Texte") || title.contains("Lecture") -> i.MenuBook
        title.contains("تعبير") || title.contains("Production") -> i.AutoStories
        title.contains("دروس سابقة") || title.contains("Révision") -> i.Refresh
        else -> i.Edit
    }
}

private class ExamPdfSection(val title: String, val ctx: String?, val items: List<ExamItem>, val pts: List<String?>)

/** ورقة امتحان بالأبيض والأسود لتُحوَّل إلى PDF بحجم A4 وتُشارَك (واتساب وغيره). */
private object ExamPdfExport {
    private fun esc(s: String) = android.text.TextUtils.htmlEncode(s)

    fun html(
        isFrench: Boolean, ribbon: String, infoRows: List<List<String>>,
        sections: List<ExamPdfSection>, ptsLabel: String, goodLuck: String, stampLines: List<String>
    ): String {
        val dir = if (isFrench) "ltr" else "rtl"
        val sb = StringBuilder()
        sb.append("<!DOCTYPE html><html dir='$dir'><head><meta charset='utf-8'><style>")
        sb.append("@page{size:A4;margin:12mm;} *{box-sizing:border-box;color:#000;} ")
        sb.append("body{margin:0;font-family:'Noto Naskh Arabic','Amiri',sans-serif;font-size:13pt;line-height:1.7;} ")
        sb.append("#sheet{width:186mm;} ")
        sb.append(".rib{border:2.5px solid #000;border-radius:30px;text-align:center;font-weight:800;font-size:17pt;padding:5px;margin-bottom:8px;} ")
        sb.append("table.info{width:100%;border-collapse:collapse;border:1.5px solid #000;margin-bottom:10px;font-weight:bold;font-size:11.5pt;} table.info td{border:1px solid #000;padding:4px 8px;} ")
        sb.append(".box{border:2px solid #000;border-radius:16px;padding:8px 10px;margin-bottom:10px;page-break-inside:avoid;} ")
        sb.append(".tab{display:inline-block;border:2px solid #000;border-radius:30px;padding:1px 12px;font-weight:800;font-size:12.5pt;margin-bottom:4px;} ")
        sb.append(".ctx{margin:2px 0 6px;font-size:14pt;line-height:1.9;} hr{border:0;border-top:1px solid #000;margin:4px 0;} ")
        sb.append(".q{display:flex;gap:8px;align-items:flex-start;margin:4px 0;} .b{border:1.5px solid #000;width:22px;height:22px;border-radius:50%;text-align:center;font-weight:bold;font-size:11pt;line-height:20px;flex:none;} ")
        sb.append(".dl{border-bottom:1px dashed #000;height:20px;} .pt{border:1px solid #000;border-radius:7px;padding:0 6px;font-size:10.5pt;font-weight:bold;white-space:nowrap;} ")
        sb.append(".ft{display:flex;justify-content:space-between;align-items:center;margin-top:8px;page-break-inside:avoid;} .rib2{border:2px solid #000;border-radius:30px;padding:3px 16px;font-weight:800;} ")
        sb.append(".stamp{border:2px solid #000;padding:4px 10px;font-size:10.5pt;text-align:center;font-weight:bold;transform:rotate(-2deg);} u{text-decoration:underline;} ")
        sb.append("</style></head><body><div id='sheet'>")
        sb.append("<div class='rib'>☆ ${esc(ribbon)} ☆</div><table class='info'>")
        infoRows.forEach { r ->
            sb.append("<tr>")
            if (r.size == 2 && r[1].isBlank()) sb.append("<td colspan='2'>${esc(r[0])}</td>")
            else r.forEach { sb.append("<td>${esc(it)}</td>") }
            sb.append("</tr>")
        }
        sb.append("</table>")
        sections.forEach { sec ->
            sb.append("<div class='box'><span class='tab'>${esc(sec.title)}</span>")
            if (!sec.ctx.isNullOrBlank()) {
                val c = esc(sec.ctx).replace("&lt;u&gt;", "<u><b>").replace("&lt;/u&gt;", "</b></u>").replace("\n", "<br>")
                sb.append("<p class='ctx'>$c</p>")
                if (sec.items.isNotEmpty()) sb.append("<hr>")
            }
            sec.items.forEachIndexed { i, it ->
                sb.append("<div class='q'>")
                if (it.num.isNotEmpty()) sb.append("<span class='b'>${esc(it.num)}</span>")
                sb.append("<div style='flex:1'>${esc(it.text)}<div class='dl'></div></div>")
                sec.pts.getOrNull(i)?.let { p -> sb.append("<span class='pt'>${esc(p)} ${esc(ptsLabel)}</span>") }
                sb.append("</div>")
            }
            sb.append("</div>")
        }
        sb.append("<div class='ft'><span class='rib2'>☆ ${esc(goodLuck)}</span>")
        if (stampLines.isNotEmpty()) sb.append("<div class='stamp'>" + stampLines.joinToString("<br>") { esc(it) } + "</div>")
        sb.append("</div></div>")
        // يضبط الورقة لتكون صفحة A4 واحدة منظمة: تصغير إن زادت عن الصفحة وتكبير بسيط إن قصرت
        sb.append("<script>function fit(){var b=document.body;var pr=document.createElement('div');pr.style.cssText='height:268mm;width:1px;position:absolute;visibility:hidden';b.appendChild(pr);var p=pr.offsetHeight;b.removeChild(pr);var wrap=document.getElementById('sheet');var h=wrap.offsetHeight;if(h>0&&p>0){var z=p*0.97/h;if(z>1.18)z=1.18;b.style.zoom=z;}}window.onload=function(){var f=(document.fonts&&document.fonts.ready)?document.fonts.ready:Promise.resolve();f.then(function(){setTimeout(function(){fit();setTimeout(function(){Bridge.ready();},250);},150);});};</script>")
        sb.append("</body></html>")
        return sb.toString()
    }
}

/** المحتوى هنا بلغة مادته فقط: لا يتبع لغة التطبيق. */
private fun uiT(ar: String): String = ar
private fun uiTf(ar: String, vararg args: Any?): String {
    var out = ar
    args.forEachIndexed { i, a -> out = out.replace("{" + i + "}", a?.toString() ?: "") }
    return out
}
