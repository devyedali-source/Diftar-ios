package com.example.ui.tahrirat

import kotlinx.coroutines.IO
import com.example.compat.*
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.models.ClassSection
import com.example.data.planning.canonical.OfficialAnnualPlanningRepository
import com.example.data.tahrirat.DocType
import com.example.data.tahrirat.QuranText
import com.example.data.tahrirat.TahriratDao
import com.example.data.tahrirat.TahriratDocument
import com.example.ui.utils.uiT
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.json.JSONTokener
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val dateFmt get() = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US)

private fun typeLabel(t: String): String = uiT(when (t) {
    DocType.TEST -> "اختبار"; DocType.EXAM -> "امتحان"; DocType.SERIES -> "سلسلة تمارين"; DocType.LESSON -> "درس"; else -> "ورقة"
})

private const val PREFS = "tahrirat_prefs"
private const val KEY_STAMP = "stamp"
private const val KEY_LAST_HEAD = "last_head"

/**
 * «تحريراتي» لمستوى (في التخطيط السنوي): يكتب المعلم اختبارًا أو امتحانًا أو سلسلة تمارين أو درسًا
 * على الورقة نفسها كما ستُطبع (رأسية، نص منسق، معادلات، جداول، آيات، صور، وطابعه في آخرها)،
 * ويتصفحها ويكبّرها بالأصابع، ويسحبها PDF. مفتوحة لكل المستخدمين بلا قفل.
 */
@Composable
fun TahriratScreen(
    levelCode: String,
    levelTitle: String,
    activeClass: ClassSection,
    dao: TahriratDao,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE) }
    val documents by remember(levelCode) { dao.observeByLevel(levelCode) }.collectAsState(initial = emptyList())
    var stamp by remember { mutableStateOf(prefs.getString(KEY_STAMP, "") ?: "") }
    var lastHead by remember { mutableStateOf(prefs.getString(KEY_LAST_HEAD, "") ?: "") }
    val subjects = remember(levelCode) {
        OfficialAnnualPlanningRepository.getSubjects(context, levelCode).mapNotNull { s ->
            val kind = subjectKindOfCode(s.code) ?: return@mapNotNull null
            TahSubject(s.code, subjectDisplayName(s.code, s.nom), kind)
        }
    }
    fun kindOf(code: String) = subjects.firstOrNull { it.code == code }?.kind
    fun subjectName(code: String) = subjects.firstOrNull { it.code == code }?.name

    var viewingId by rememberSaveable { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<TahriratDocument?>(null) }
    var toDelete by remember { mutableStateOf<TahriratDocument?>(null) }
    var editStamp by remember { mutableStateOf(false) }
    var exportAfterStamp by remember { mutableStateOf<TahriratDocument?>(null) }
    val stampLines = stamp.lines().map { it.trim() }.filter { it.isNotEmpty() }
    var busy by remember { mutableStateOf(false) }

    /** اسم المادة بلغة الورقة (لرأسها). */
    fun docSubjectName(code: String, lang: DocLang): String? =
        if (code.isBlank()) null else if (lang == DocLang.FR) "Français" else subjectName(code)

    fun htmlFor(d: TahriratDocument, mode: DocMode, stampEmpty: String = ""): String {
        val lang = DocLang.of(kindOf(d.subjectCode))
        return DocSheet.html(context, d.type, d.title, d.body, d.images, DocHead.parse(d.header),
            docSubjectName(d.subjectCode, lang), lang, stampLines, mode, stampEmpty)
    }

    fun doExport(d: TahriratDocument) {
        if (busy) return
        busy = true
        scope.launch {
            val bytes = HtmlPdf.build(context, htmlFor(d, DocMode.PRINT), DocSheet.BASE_URL)
            busy = false
            if (bytes == null) {
                android.widget.Toast.makeText(context, uiT("تعذر إنشاء ملف PDF، حاول مرة أخرى."), android.widget.Toast.LENGTH_LONG).show()
            } else {
                val lang = DocLang.of(kindOf(d.subjectCode))
                val name = ("${d.title.ifBlank { DocSheet.typeLabel(d.type, lang).ifBlank { "Document" } }} - $levelCode.pdf")
                    .replace(Regex("[\\\\/:*?\"<>|]"), " ")
                try { HtmlPdf.share(context, bytes, name) } catch (e: Exception) {
                    android.widget.Toast.makeText(context, uiT("تعذرت مشاركة الملف."), android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }
    }
    // بلا طابع يُعرض مرة طلب كتابته، ثم يُسحب (مع خيار السحب بدونه)
    fun export(d: TahriratDocument) { if (stamp.isBlank()) { exportAfterStamp = d; editStamp = true } else doExport(d) }
    fun saveDoc(d: TahriratDocument) {
        scope.launch(Dispatchers.IO) { dao.save(d) }
        lastHead = d.header; prefs.edit().putString(KEY_LAST_HEAD, d.header).apply()
    }

    if (editStamp) StampDialog(stamp, canSkip = exportAfterStamp != null,
        onSave = { s ->
            stamp = s; prefs.edit().putString(KEY_STAMP, s).apply(); editStamp = false
            exportAfterStamp?.let { d -> doExport(d) }; exportAfterStamp = null
        },
        onSkip = { editStamp = false; exportAfterStamp?.let { doExport(it) }; exportAfterStamp = null },
        onDismiss = { editStamp = false; exportAfterStamp = null })
    toDelete?.let { d ->
        AlertDialog(onDismissRequest = { toDelete = null },
            title = { Text(uiT("حذف هذه الورقة؟")) },
            text = { Text(d.title.ifBlank { typeLabel(d.type) }) },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch(Dispatchers.IO) { dao.delete(d) }
                    if (viewingId == d.id) viewingId = null
                    toDelete = null
                }) { Text(uiT("حذف"), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text(uiT("إلغاء")) } })
    }

    editing?.let { cur ->
        PaperEditor(cur, isNew = documents.none { it.id == cur.id }, subjects, stampLines, ::kindOf, ::docSubjectName,
            onSave = { saveDoc(it); viewingId = it.id; editing = null },
            onExport = { saveDoc(it); export(it) },
            onEditStamp = { editStamp = true }, onClose = { editing = null })
        return
    }
    documents.firstOrNull { it.id == viewingId }?.let { d ->
        DocumentView(d, subjectName(d.subjectCode), htmlFor(d, DocMode.VIEW),
            onEdit = { editing = d }, onExport = { export(d) }, onDelete = { toDelete = d },
            onEditStamp = { editStamp = true }, stampMissing = stamp.isBlank(), onClose = { viewingId = null })
        return
    }

    BackHandler(onBack = onBack)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) { Text("→ " + uiT("رجوع")) }
                Spacer(Modifier.weight(1f))
            }
        }
        item {
            Text("✍️ " + uiT("تحريراتي") + " — $levelTitle", fontWeight = FontWeight.Black, fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary)
        }
        item {
            Card(Modifier.fillMaxWidth().clickable {
                val last = DocHead.parse(lastHead)
                val head = DocHead(
                    school = last.school.ifBlank { activeClass.schoolName },
                    cls = last.cls.ifBlank { activeClass.name },
                    teacher = last.teacher.ifBlank { stampLines.firstOrNull().orEmpty() },
                    date = "", duration = "")
                editing = TahriratDocument(UUID.randomUUID().toString(), levelCode, DocType.TEST, "", "", System.currentTimeMillis(),
                    "", head.toJson(), "")
            }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("➕ " + uiT("ورقة جديدة"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(uiT("اختبار أو امتحان أو سلسلة تمارين أو درس، برأسية المدرسة والقسم والمدة، وجاهزة للسحب PDF."), fontSize = 12.5.sp)
                }
            }
        }
        if (documents.isEmpty()) item {
            Text(uiT("لا توجد أوراق بعد في هذا المستوى."), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(documents, key = { it.id }) { d ->
            Card(Modifier.fillMaxWidth().clickable { viewingId = d.id }) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(d.title.ifBlank { typeLabel(d.type) }, style = MaterialTheme.typography.titleMedium)
                        Text(listOfNotNull(typeLabel(d.type), subjectName(d.subjectCode), dateFmt.format(Date(d.updatedAt))).joinToString(" — "),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { export(d) }) { Text("PDF") }
                }
            }
        }
        item { StampCard(stamp) { editStamp = true } }
    }
    if (busy) Dialog0()
}

@Composable
private fun Dialog0() {
    AlertDialog(onDismissRequest = {}, confirmButton = {},
        title = { Text(uiT("جاري إنشاء ملف PDF...")) },
        text = { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) })
}

/** الطابع كما يظهر في آخر الورقة وفي الـPDF. */
@Composable
private fun StampCard(stamp: String, onEdit: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("🔖 " + uiT("طابعي"), fontWeight = FontWeight.Bold)
        if (stamp.isBlank()) Text(uiT("لم تكتب طابعك بعد: اسمك والمواد التي تدرسها ومدرستك. يظهر في آخر كل ورقة."),
            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        else StampBox(stamp)
        OutlinedButton(onClick = onEdit) { Text(uiT(if (stamp.isBlank()) "كتابة الطابع" else "تعديل الطابع")) }
    }
}

@Composable
private fun StampBox(stamp: String) {
    val ink = Color(0xFF000000)
    Column(Modifier.border(1.5.dp, ink, RoundedCornerShape(8.dp)).padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)) {
        stamp.lines().filter { it.isNotBlank() }.forEach { Text(it.trim(), color = ink, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
    }
}

@Composable
private fun StampDialog(current: String, canSkip: Boolean, onSave: (String) -> Unit, onSkip: () -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(current) }
    AlertDialog(onDismissRequest = onDismiss,
        title = { Text("🔖 " + uiT("طابعي")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(uiT("اكتب كل معلومة في سطر: اسمك، المواد التي تدرسها، مدرستك. يظهر في آخر كل ورقة ويمكنك تعديله متى شئت."), fontSize = 13.sp)
                OutlinedTextField(text, { text = it }, modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp),
                    placeholder = { Text(uiT("اسم المعلم\nالمواد التي يدرسها\nاسم المدرسة")) })
            }
        },
        confirmButton = { TextButton(onClick = { onSave(text.lines().map { it.trim() }.filter { it.isNotEmpty() }.joinToString("\n")) }) { Text(uiT("حفظ")) } },
        dismissButton = {
            Row {
                if (canSkip) TextButton(onClick = onSkip) { Text(uiT("سحب بدون طابع")) }
                TextButton(onClick = onDismiss) { Text(uiT("إلغاء")) }
            }
        })
}

/** تصفح ورقة وقراءتها: كما ستُطبع (تُكبَّر بالأصابع)، مع التعديل والسحب والحذف. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DocumentView(d: TahriratDocument, subject: String?, html: String, onEdit: () -> Unit, onExport: () -> Unit,
                         onDelete: () -> Unit, onEditStamp: () -> Unit, stampMissing: Boolean, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    Column(Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onClose, contentPadding = PaddingValues(0.dp)) { Text("→ " + uiT("قائمة التحريرات")) }
            Spacer(Modifier.weight(1f))
            Text(listOfNotNull(typeLabel(d.type), subject).joinToString(" — "), fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = onEdit) { Text("✏️ " + uiT("تعديل")) }
            OutlinedButton(onClick = onExport) { Text("📄 PDF") }
            if (stampMissing) TextButton(onClick = onEditStamp) { Text("🔖 " + uiT("كتابة الطابع")) }
            TextButton(onClick = onDelete) { Text(uiT("حذف"), color = MaterialTheme.colorScheme.error) }
        }
        Text(uiT("آخر تعديل") + " " + dateFmt.format(Date(d.updatedAt)) + " — " + uiT("كبّر الورقة بأصابعك لقراءتها."),
            fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        DocSheetPreview(html, Modifier.fillMaxWidth().weight(1f))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRowButtons(content: @Composable () -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) { content() }
}

/** طلب تعديل عنصر على الورقة (لمسة على معادلة أو صورة أو الرأسية…). */
private data class EditReq(val kind: String, val key: String, val data: String)

/** جسر صفحة الورقة: تُستدعى من JavaScript في خيط آخر، فتُنقل إلى الخيط الرئيسي. */
private class PaperBridge(
    private val context: android.content.Context,
    private val onEdit: (EditReq) -> Unit,
    private val onChanged: () -> Unit
) {
    private val main = Handler(Looper.getMainLooper())
    @JavascriptInterface fun quran(ref: String): String = DocSheet.quranJson(context, ref)?.toString() ?: "null"
    @JavascriptInterface fun edit(kind: String, key: String, data: String) { main.post { onEdit(EditReq(kind, key, data)) } }
    @JavascriptInterface fun changed() { main.post { onChanged() } }
    @JavascriptInterface fun ready() {}
}

private fun q(s: String): String = JSONObject.quote(s)

/** نتيجة evaluateJavascript لنص: سلسلة JSON. */
private fun jsString(v: String?): String? = try { JSONTokener(v ?: "null").nextValue() as? String } catch (e: Exception) { null }

/**
 * محرر الورقة: يكتب المعلم على الورقة نفسها كما ستُطبع، ويكبّرها بالأصابع للكتابة أو التصفح.
 * أزرار التنسيق تعمل على الكلمات المحددة (أو على ما سيُكتب بعد المؤشر)، وأزرار الإدراج تضع العنصر عند المؤشر،
 * وتتغير أدوات الإدراج حسب المادة. لمسة على معادلة أو صورة أو سطور الإجابة تفتح تعديلها، ولمسة على الرأسية تفتح بياناتها.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PaperEditor(
    doc: TahriratDocument,
    isNew: Boolean,
    subjects: List<TahSubject>,
    stampLines: List<String>,
    kindOf: (String) -> SubjectKind?,
    subjectNameFor: (String, DocLang) -> String?,
    onSave: (TahriratDocument) -> Unit,
    onExport: (TahriratDocument) -> Unit,
    onEditStamp: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var type by remember { mutableStateOf(doc.type) }
    var subject by remember { mutableStateOf(doc.subjectCode) }
    var title by remember { mutableStateOf(doc.title) }
    var head by remember {
        mutableStateOf(DocHead.parse(doc.header).let { h ->
            if (h.date.isNotBlank()) h else h.copy(date = DocSheet.monthYear(DocLang.of(kindOf(doc.subjectCode))))
        })
    }
    var body by remember { mutableStateOf(doc.body) }
    val images = remember {
        mutableStateMapOf<String, String>().apply {
            try { val o = JSONObject(doc.images); o.keys().forEach { k -> put(k, o.getString(k)) } } catch (_: Exception) {}
        }
    }
    var dirty by remember { mutableStateOf(false) }
    var web by remember { mutableStateOf<WebView?>(null) }
    var req by remember { mutableStateOf<EditReq?>(null) }
    var metaDialog by remember { mutableStateOf(isNew) }
    var newMath by remember { mutableStateOf(false) }
    var newVertical by remember { mutableStateOf(false) }
    var newQuran by remember { mutableStateOf(false) }
    var newLines by remember { mutableStateOf(false) }
    var newSkeleton by remember { mutableStateOf(false) }
    var askClose by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }
    val kind = kindOf(subject)
    val lang = DocLang.of(kind)
    val tools = toolsFor(kind)
    val stampEmpty = uiT("اضغط هنا لكتابة طابعك")

    fun imagesJson(html: String): String {
        val used = JSONObject().apply { images.forEach { (k, v) -> if ("data-id=\"$k\"" in html || "[[img:$k" in html) put(k, v) } }
        return if (used.length() == 0) "" else used.toString()
    }
    fun pageHtml(b: String) = DocSheet.html(context, type, title, b, imagesJson(b), head,
        subject.takeIf { it.isNotBlank() }?.let { subjectNameFor(it, lang) }, lang, stampLines, DocMode.EDIT, stampEmpty)
    fun js(code: String) { web?.evaluateJavascript(code, null) }
    fun withBody(then: (String) -> Unit) {
        val w = web ?: return then(body)
        w.evaluateJavascript("window.DOCED ? DOCED.get() : null") { v -> then(jsString(v) ?: body) }
    }
    fun entity(html: String) = doc.copy(type = type, title = title.trim(), body = html, updatedAt = System.currentTimeMillis(),
        subjectCode = subject, header = head.toJson(), images = imagesJson(html))
    /** إعادة رسم الورقة (بعد تغيير بياناتها أو الطابع) مع الاحتفاظ بما كُتب. */
    fun reload() { withBody { b -> body = b; web?.loadDataWithBaseURL(DocSheet.BASE_URL, pageHtml(b), "text/html", "utf-8", null) } }
    LaunchedEffect(stampLines) { if (web != null) reload() }

    val bridge = remember {
        PaperBridge(context.applicationContext, onEdit = { r ->
            when (r.kind) { "head" -> metaDialog = true; "stamp" -> onEditStamp(); else -> req = r }
        }, onChanged = { dirty = true })
    }

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) scope.launch {
            val b64 = withContext(Dispatchers.IO) { encodeImage(context, uri) }
            when {
                b64 == null -> android.widget.Toast.makeText(context, uiT("تعذر إدراج الصورة."), android.widget.Toast.LENGTH_SHORT).show()
                images.values.sumOf { it.length } + b64.length > MAX_IMAGES_CHARS ->
                    android.widget.Toast.makeText(context, uiT("بلغت الورقة الحد الأقصى لحجم الصور؛ احذف صورة أو استعمل أقل."), android.widget.Toast.LENGTH_LONG).show()
                else -> {
                    val id = UUID.randomUUID().toString().take(8)
                    images[id] = b64
                    js("DOCED.image(${q(id)}, ${q(b64)})")
                    dirty = true
                }
            }
        }
    }

    BackHandler { if (dirty) askClose = true else onClose() }

    // ---- النوافذ ----
    if (metaDialog) MetaDialog(type, subject, title, head, subjects,
        onDone = { t, s, ti, h ->
            val langChanged = DocLang.of(kindOf(s)) != lang
            type = t; subject = s; title = ti
            // التاريخ المقترح يتبع لغة المادة ما لم يغيّره المعلم
            head = if (langChanged && h.date == DocSheet.monthYear(lang)) h.copy(date = DocSheet.monthYear(DocLang.of(kindOf(s)))) else h
            metaDialog = false; dirty = true; reload()
        }, onDismiss = { metaDialog = false })
    if (newMath) MathDialog("", false, isNew = true, onDone = { tex, d -> newMath = false; if (tex.isNotBlank()) js("DOCED.math(${q(tex)}, $d)") },
        onDelete = null, onDismiss = { newMath = false })
    if (newVertical) VerticalOpDialog(onDone = { tex -> newVertical = false; js("DOCED.math(${q(tex)}, true)") }, onDismiss = { newVertical = false })
    if (newQuran) QuranDialog(onInsert = { ref -> newQuran = false; js("DOCED.quran(${q(ref)})") }, onDismiss = { newQuran = false })
    if (newLines) NumberDialog(uiT("سطور الإجابة"), 3, 1, 40, onDone = { n -> newLines = false; js("DOCED.lines($n)") },
        onDelete = null, onDismiss = { newLines = false })
    if (newSkeleton) SkeletonDialog(skeletonsFor(kind, type, lang), onPick = { s ->
        newSkeleton = false
        val pts = when (lang) { DocLang.AR -> "(… ن)"; DocLang.FR -> "(… points)" }
        js("DOCED.html(${q(skeletonHtml(s, pts))})")
    }, onDismiss = { newSkeleton = false })
    req?.let { r ->
        when (r.kind) {
            "math" -> MathDialog(r.data.drop(1), r.data.startsWith("D"), isNew = false,
                onDone = { tex, d -> req = null; js("DOCED.setMath(${q(r.key)}, ${q(tex)}, $d)") },
                onDelete = { req = null; js("DOCED.remove(${q(r.key)})") }, onDismiss = { req = null })
            "lines" -> NumberDialog(uiT("سطور الإجابة"), r.data.toIntOrNull() ?: 3, 1, 40,
                onDone = { n -> req = null; js("DOCED.setLines(${q(r.key)}, $n)") },
                onDelete = { req = null; js("DOCED.remove(${q(r.key)})") }, onDismiss = { req = null })
            "image" -> NumberDialog(uiT("عرض الصورة"), r.data.toIntOrNull() ?: 60, 15, 100,
                onDone = { n -> req = null; js("DOCED.setImage(${q(r.key)}, $n)") },
                onDelete = { req = null; js("DOCED.remove(${q(r.key)})") }, onDismiss = { req = null }, step = 5, unit = "%")
            "quran" -> AlertDialog(onDismissRequest = { req = null },
                title = { Text("📖 " + uiT("آيات من المصحف")) },
                text = { Text(uiT("الآيات مأخوذة من المصحف ولا تُعدَّل؛ يمكنك حذفها وإدراج غيرها.")) },
                confirmButton = { TextButton(onClick = { req = null }) { Text(uiT("حسنًا")) } },
                dismissButton = { TextButton(onClick = { req = null; js("DOCED.remove(${q(r.key)})") }) {
                    Text(uiT("حذف"), color = MaterialTheme.colorScheme.error) } })
            else -> {}
        }
    }
    if (askClose) AlertDialog(onDismissRequest = { askClose = false },
        title = { Text(uiT("لديك تعديلات غير محفوظة")) },
        confirmButton = { TextButton(onClick = { askClose = false; withBody { onSave(entity(it)) } }) { Text(uiT("حفظ")) } },
        dismissButton = {
            Row {
                TextButton(onClick = { askClose = false; onClose() }) { Text(uiT("تجاهل"), color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = { askClose = false }) { Text(uiT("إلغاء")) }
            }
        })
    if (showHelp) AlertDialog(onDismissRequest = { showHelp = false },
        title = { Text(uiT("كيف أكتب ورقتي؟")) },
        text = {
            Text(uiT("• اكتب على الورقة مباشرة؛ ما تراه هو ما سيُطبع.\n• كبّر الورقة بأصابعك للكتابة أو للتصفح.\n• حدد كلمات ثم اضغط B أو I أو U أو A+ لتنسيقها.\n• أزرار الإدراج تضع العنصر عند المؤشر؛ وتتغير حسب المادة.\n• اضغط على المعادلة أو الصورة أو سطور الإجابة لتعديلها أو حذفها.\n• اضغط على الرأسية لتعديل المدرسة والقسم والمدة.\n• «📋 هيكل جاهز» يضع عناوين التمارين فقط؛ المحتوى من كتابتك."),
                fontSize = 13.sp, lineHeight = 20.sp, modifier = Modifier.verticalScroll(rememberScrollState()))
        },
        confirmButton = { TextButton(onClick = { showHelp = false }) { Text(uiT("حسنًا")) } })

    // ---- الشاشة ----
    val exLabel = when (lang) { DocLang.AR -> "التمرين 1" to "(… ن)"; DocLang.FR -> "Exercice 1" to "(… points)" }
    Column(Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { metaDialog = true }, contentPadding = PaddingValues(horizontal = 10.dp)) {
                Text("⚙ " + uiT("بيانات الورقة"), fontSize = 13.sp)
            }
            Text(listOfNotNull(typeLabel(type), subjects.firstOrNull { it.code == subject }?.name).joinToString(" — "),
                fontSize = 12.sp, modifier = Modifier.weight(1f), maxLines = 1)
            TextButton(onClick = { showHelp = true }, contentPadding = PaddingValues(0.dp)) { Text("❔") }
        }
        // شريط التنسيق
        ToolRow {
            Tool("B", bold = true) { js("DOCED.cmd('bold')") }
            Tool("I", italic = true) { js("DOCED.cmd('italic')") }
            Tool("U", underline = true) { js("DOCED.cmd('underline')") }
            Tool("A+") { js("DOCED.size(1)") }
            Tool("A−") { js("DOCED.size(-1)") }
            Tool(uiT("عنوان")) { js("DOCED.title()") }
            Tool("▭ " + uiT("إطار")) { js("DOCED.box()") }
            Tool("( )") { js("DOCED.wrap('(', ')')") }
            Tool("[ ]") { js("DOCED.wrap('[', ']')") }
            Tool("« »") { js("DOCED.wrap('«', '»')") }
            Tool("﴿ ﴾") { js("DOCED.wrap('﴿', '﴾')") }
            Tool("⇥ " + uiT("يمين")) { js("DOCED.align('right')") }
            Tool("☰ " + uiT("وسط")) { js("DOCED.align('center')") }
            Tool("⇤ " + uiT("يسار")) { js("DOCED.align('left')") }
            Tool("1.") { js("DOCED.cmd('insertOrderedList')") }
            Tool("•") { js("DOCED.cmd('insertUnorderedList')") }
            Tool("↶") { js("DOCED.cmd('undo')") }
            Tool("↷") { js("DOCED.cmd('redo')") }
            Tool("✕ " + uiT("مسح التنسيق")) { js("DOCED.cmd('removeFormat')") }
        }
        // شريط الإدراج: يتغير حسب المادة
        ToolRow {
            Tool("📋 " + uiT("هيكل جاهز")) { newSkeleton = true }
            if (tools.exercise) Tool("# " + uiT("تمرين")) { js("DOCED.exercise(${q(exLabel.first)}, ${q(exLabel.second)})") }
            if (tools.math) Tool("∑ " + uiT("معادلة")) { newMath = true }
            if (tools.verticalOp) Tool("➕ " + uiT("عملية مرتبة")) { newVertical = true }
            if (tools.quran) Tool("📖 " + uiT("قرآن")) { newQuran = true }
            Tool("🖼 " + uiT("صورة")) { pickImage.launch("image/*") }
            Tool("▦ " + uiT("جدول")) { js("DOCED.table(3, 3)") }
            Tool("+ " + uiT("صف")) { tableOp(web, "addRow", context) }
            Tool("+ " + uiT("عمود")) { tableOp(web, "addCol", context) }
            Tool("− " + uiT("صف")) { tableOp(web, "delRow", context) }
            Tool("− " + uiT("عمود")) { tableOp(web, "delCol", context) }
            if (tools.verse) Tool("✒ " + uiT("بيت شعر")) { js("DOCED.bayt()") }
            if (tools.numberedText) Tool("📃 " + uiT("نص مرقّم")) { js("DOCED.ntext()") }
            Tool("…… " + uiT("سطور")) { newLines = true }
            if (tools.checkbox) Tool("☐") { js("DOCED.text('☐ ')") }
            Tool("⤓ " + uiT("صفحة")) { js("DOCED.pagebreak()") }
        }
        // الورقة
        AndroidView(modifier = Modifier.fillMaxWidth().weight(1f), factory = { ctx ->
            WebView(ctx).apply {
                setupSheet(this)
                addJavascriptInterface(bridge, "Bridge")
                loadDataWithBaseURL(DocSheet.BASE_URL, pageHtml(body), "text/html", "utf-8", null)
                web = this
            }
        }, onRelease = { w -> if (web === w) web = null; w.destroy() })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { withBody { onSave(entity(it)) } }) { Text(uiT("حفظ")) }
            OutlinedButton(onClick = { withBody { onExport(entity(it)) } }) { Text("PDF") }
            TextButton(onClick = { if (dirty) askClose = true else onClose() }) { Text(uiT("إغلاق")) }
        }
    }
}

private fun tableOp(web: WebView?, op: String, context: android.content.Context) {
    web?.evaluateJavascript("DOCED.tableOp('$op')") { v ->
        if (v != "true") android.widget.Toast.makeText(context, uiT("ضع المؤشر داخل خلية في جدول."), android.widget.Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun ToolRow(content: @Composable RowScope.() -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LocalLayoutDirection.current) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp), content = content)
    }
}

@Composable
private fun Tool(label: String, bold: Boolean = false, italic: Boolean = false, underline: Boolean = false, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp), modifier = Modifier.height(36.dp)) {
        Text(label, fontSize = 13.sp, maxLines = 1,
            fontWeight = if (bold) FontWeight.Black else null,
            fontStyle = if (italic) FontStyle.Italic else null,
            textDecoration = if (underline) TextDecoration.Underline else null)
    }
}

/** بيانات الورقة: النوع، المادة، العنوان، ورأسيتها (المدرسة، القسم، المعلم، التاريخ، المدة). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MetaDialog(
    type0: String, subject0: String, title0: String, head0: DocHead, subjects: List<TahSubject>,
    onDone: (String, String, String, DocHead) -> Unit, onDismiss: () -> Unit
) {
    var type by remember { mutableStateOf(type0) }
    var subject by remember { mutableStateOf(subject0) }
    var title by remember { mutableStateOf(title0) }
    var school by remember { mutableStateOf(head0.school) }
    var cls by remember { mutableStateOf(head0.cls) }
    var teacher by remember { mutableStateOf(head0.teacher) }
    var date by remember { mutableStateOf(head0.date) }
    var duration by remember { mutableStateOf(head0.duration) }
    AlertDialog(onDismissRequest = onDismiss,
        title = { Text("⚙ " + uiT("بيانات الورقة")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(uiT("نوع الورقة"), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DocType.ALL.forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(typeLabel(t)) })
                    }
                }
                Text(uiT("المادة"), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    subjects.forEach { s ->
                        FilterChip(selected = subject == s.code, onClick = { subject = if (subject == s.code) "" else s.code }, label = { Text(s.name) })
                    }
                }
                OutlinedTextField(title, { title = it }, label = { Text(uiT("عنوان الورقة (اختياري)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("🧾 " + uiT("رأسية الورقة"), fontWeight = FontWeight.Bold)
                OutlinedTextField(school, { school = it }, label = { Text(uiT("اسم المدرسة")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(cls, { cls = it }, label = { Text(uiT("القسم")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(teacher, { teacher = it }, label = { Text(uiT("اسم المعلم")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(date, { date = it }, label = { Text(uiT("التاريخ")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (DocType.timed(type)) OutlinedTextField(duration, { duration = it }, label = { Text(uiT("المدة (مثل: ساعة واحدة)")) },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onDone(type, subject, title.trim(), DocHead(school.trim(), cls.trim(), teacher.trim(), date.trim(), duration.trim()))
            }) { Text(uiT("حسنًا")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(uiT("إلغاء")) } })
}

/** اختيار هيكل جاهز (عناوين فقط). */
@Composable
private fun SkeletonDialog(list: List<Skeleton>, onPick: (Skeleton) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss,
        title = { Text("📋 " + uiT("هيكل جاهز")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(uiT("يضع عناوين التمارين فقط في مكان المؤشر؛ المحتوى من كتابتك."), fontSize = 13.sp)
                list.forEach { s ->
                    Card(Modifier.fillMaxWidth().clickable { onPick(s) }) {
                        Column(Modifier.padding(12.dp)) {
                            Text(uiT(s.name), fontWeight = FontWeight.Bold)
                            Text(s.heads.joinToString(" • ") { uiT(it) }, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = {}, dismissButton = { TextButton(onClick = onDismiss) { Text(uiT("إلغاء")) } })
}

/** زر في نافذة المعادلة: نص يُدرج عند المؤشر؛ ‸ مكان المؤشر بعد الإدراج. */
private data class Snip(val label: String, val text: String)

private val MATH_SNIPS = listOf(
    Snip("a/b", "\\frac{‸}{}"), Snip("√", "\\sqrt{‸}"), Snip("xⁿ", "^{‸}"), Snip("x₂", "_{‸}"),
    Snip("×", "\\times "), Snip("÷", "\\div "), Snip("+", "+"), Snip("−", "-"), Snip("=", "="), Snip("≠", "\\neq "),
    Snip("<", "<"), Snip(">", ">"), Snip("≤", "\\leq "), Snip("≥", "\\geq "), Snip("≈", "\\approx "),
    Snip("( )", "\\left(‸\\right)"), Snip("%", "\\%"), Snip("°", "^{\\circ}"), Snip("π", "\\pi"),
    Snip("∥", "\\parallel "), Snip("⊥", "\\perp "), Snip("AB", "\\overline{‸}"), Snip("ÂBC", "\\widehat{‸}"),
    Snip("⇒", "\\Rightarrow "), Snip("→", "\\to "),
    Snip("م", "\\ \\text{م}"), Snip("سم", "\\ \\text{سم}"), Snip("مم", "\\ \\text{مم}"), Snip("كم", "\\ \\text{كم}"),
    Snip("كغ", "\\ \\text{كغ}"), Snip("غ", "\\ \\text{غ}"), Snip("ل", "\\ \\text{ل}"), Snip("سل", "\\ \\text{سل}"),
    Snip("cm", "\\ \\text{cm}"), Snip("kg", "\\ \\text{kg}"), Snip("m²", "\\ \\text{m}^{2}"), Snip("cm²", "\\ \\text{cm}^{2}"),
    Snip("نص", "\\ \\text{‸}")
)

/** معادلة: تُكتب بالأزرار (أو بـLaTeX مباشرة) وتظهر منظمة تحتها كما ستكون على الورقة. */
@Composable
private fun MathDialog(tex0: String, display0: Boolean, isNew: Boolean, onDone: (String, Boolean) -> Unit,
                       onDelete: (() -> Unit)?, onDismiss: () -> Unit) {
    var tex by remember { mutableStateOf(TextFieldValue(tex0, TextRange(tex0.length))) }
    var display by remember { mutableStateOf(display0) }
    fun insert(raw: String) {
        val v = tex
        val before = v.text.substring(0, v.selection.min)
        var s = raw; if (!s.contains('‸')) s += "‸"
        val cur = s.indexOf('‸'); s = s.replace("‸", "")
        tex = TextFieldValue(before + s + v.text.substring(v.selection.max), TextRange(before.length + cur))
    }
    AlertDialog(onDismissRequest = onDismiss,
        title = { Text("∑ " + uiT("معادلة")) },
        text = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MathPreview(tex.text, display, Modifier.fillMaxWidth().height(90.dp))
                    OutlinedTextField(tex, { tex = it }, modifier = Modifier.fillMaxWidth(), minLines = 2,
                        textStyle = LocalTextStyle.current.copy(fontSize = 14.sp))
                    Column(Modifier.heightIn(max = 170.dp).verticalScroll(rememberScrollState())) {
                        FlowRowButtons { MATH_SNIPS.forEach { s -> OutlinedButton(onClick = { insert(s.text) },
                            contentPadding = PaddingValues(horizontal = 8.dp), modifier = Modifier.height(34.dp)) { Text(s.label, fontSize = 13.sp) } } }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { display = !display }) {
                        Checkbox(display, { display = it })
                        Text(uiT("في سطر مستقل وبحجم أكبر"), fontSize = 13.sp)
                    }
                }
            }
        },
        confirmButton = { TextButton(enabled = tex.text.isNotBlank(), onClick = { onDone(tex.text.trim(), display) }) {
            Text(uiT(if (isNew) "إدراج" else "حسنًا")) } },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = onDelete) { Text(uiT("حذف"), color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text(uiT("إلغاء")) }
            }
        })
}

/** المعادلة كما ستظهر على الورقة. */
@Composable
private fun MathPreview(tex: String, display: Boolean, modifier: Modifier) {
    val html = remember(tex, display) {
        """<!DOCTYPE html><html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="katex.min.css"><script src="katex.min.js"></script><script src="mhchem.min.js"></script>
<style>body{margin:0;padding:6px;background:#fff;color:#000;font-size:18px;text-align:center}</style></head>
<body><div id="m"></div><script>try{katex.render(${q(tex)},document.getElementById('m'),{displayMode:$display,throwOnError:false,strict:'ignore'})}catch(e){}</script></body></html>"""
    }
    AndroidView(modifier = modifier, factory = { ctx ->
        WebView(ctx).apply { settings.javaScriptEnabled = true; settings.allowFileAccess = false; setBackgroundColor(android.graphics.Color.WHITE) }
    }, update = { w ->
        if (w.tag != html) { w.tag = html; w.loadDataWithBaseURL(DocSheet.BASE_URL, html, "text/html", "utf-8", null) }
    })
}

/** عملية مرتبة (جمع، طرح، ضرب) للرياضيات: عددان، وتُترك الخانات فارغة إن لم يُكتب عدد (ليحلها التلميذ). */
@Composable
private fun VerticalOpDialog(onDone: (String) -> Unit, onDismiss: () -> Unit) {
    var op by remember { mutableStateOf("+") }
    var a by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }
    var c by remember { mutableStateOf("") }
    val cleanA = a.filter { it.isDigit() || it == '.' || it == ',' }
    val cleanB = b.filter { it.isDigit() || it == '.' || it == ',' }
    val cleanC = c.filter { it.isDigit() || it == '.' || it == ',' }
    fun tex(): String {
        val w = maxOf(cleanA.length, cleanB.length, cleanC.length, 3)
        val ph = "\\phantom{${"0".repeat(w)}}"
        fun cell(s: String) = if (s.isBlank()) ph else s
        val sym = when (op) { "+" -> "+"; "-" -> "-"; else -> "\\times" }
        val rows = StringBuilder("\\begin{array}{r} ${cell(cleanA)} \\\\ $sym\\ ${cell(cleanB)}")
        if (cleanC.isNotBlank()) rows.append(" \\\\ +\\ $cleanC")
        rows.append(" \\\\ \\hline \\ ${ph} \\end{array}")
        return rows.toString()
    }
    AlertDialog(onDismissRequest = onDismiss,
        title = { Text("➕ " + uiT("عملية مرتبة")) },
        text = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MathPreview(tex(), true, Modifier.fillMaxWidth().height(130.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("+" to "+", "-" to "−", "x" to "×").forEach { (k, l) ->
                            FilterChip(selected = op == k, onClick = { op = k }, label = { Text(l, fontSize = 18.sp) })
                        }
                    }
                    OutlinedTextField(a, { a = it }, label = { Text(uiT("العدد الأول")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(b, { b = it }, label = { Text(uiT("العدد الثاني")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    if (op == "x") OutlinedTextField(c, { c = it }, label = { Text(uiT("حاصل ضرب جزئي (اختياري)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text(uiT("اترك الخانتين فارغتين إن أردت عملية فارغة يحلها التلميذ."), fontSize = 12.sp)
                }
            }
        },
        confirmButton = { TextButton(onClick = { onDone(tex()) }) { Text(uiT("إدراج")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(uiT("إلغاء")) } })
}

/** عدد بين حدين (سطور الإجابة، عرض الصورة)، مع الحذف للعنصر الموجود. */
@Composable
private fun NumberDialog(title: String, value0: Int, min: Int, max: Int, onDone: (Int) -> Unit, onDelete: (() -> Unit)?,
                         onDismiss: () -> Unit, step: Int = 1, unit: String = "") {
    var v by remember { mutableStateOf(value0.coerceIn(min, max)) }
    AlertDialog(onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { v = (v - step).coerceAtLeast(min) }) { Text("−") }
                Text("$v$unit", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { v = (v + step).coerceAtMost(max) }) { Text("+") }
            }
        },
        confirmButton = { TextButton(onClick = { onDone(v) }) { Text(uiT("حسنًا")) } },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = onDelete) { Text(uiT("حذف"), color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text(uiT("إلغاء")) }
            }
        })
}

/** إدراج آيات من المصحف: السورة ومن آية إلى آية؛ النص يُؤخذ من المصحف المحفوظ في التطبيق. */
@Composable
private fun QuranDialog(onInsert: (String) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val names = remember { try { QuranText.suraNames(context) } catch (e: Exception) { emptyList() } }
    var query by remember { mutableStateOf("") }
    var sura by remember { mutableStateOf(0) }
    var from by remember { mutableStateOf("1") }
    var to by remember { mutableStateOf("") }
    val count = remember(sura) { if (sura > 0) QuranText.ayahCount(context, sura) else 0 }
    val a1 = from.trim().toIntOrNull()
    val a2 = to.trim().toIntOrNull() ?: a1
    val ok = sura > 0 && a1 != null && a2 != null && a1 >= 1 && a2 >= a1 && a2 <= count && a2 - a1 < 60
    val previewText = remember(sura, a1, a2, ok) {
        if (!ok) "" else QuranText.ayat(context, sura, a1!!, a2!!).joinToString(" ") { (a, t) -> "$t ($a)" }
    }
    AlertDialog(onDismissRequest = onDismiss,
        title = { Text("📖 " + uiT("آيات من المصحف")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (sura == 0) {
                    OutlinedTextField(query, { query = it }, label = { Text(uiT("ابحث عن السورة بالاسم أو الرقم")) }, singleLine = true,
                        modifier = Modifier.fillMaxWidth())
                    val shown = names.mapIndexed { k, n -> (k + 1) to n }
                        .filter { (k, n) -> query.isBlank() || n.contains(query.trim()) || k.toString() == query.trim() }
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 260.dp)) {
                        items(shown, key = { it.first }) { (k, n) ->
                            Text("$k. $n", modifier = Modifier.fillMaxWidth().clickable { sura = k; from = "1"; to = "" }.padding(vertical = 9.dp))
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("سورة " + names.getOrElse(sura - 1) { "" } + " — " + uiT("عدد آياتها") + " $count",
                            fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        TextButton(onClick = { sura = 0 }) { Text(uiT("تغيير")) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(from, { from = it.filter(Char::isDigit) }, label = { Text(uiT("من آية")) },
                            singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(to, { to = it.filter(Char::isDigit) }, label = { Text(uiT("إلى آية (اختياري)")) },
                            singleLine = true, modifier = Modifier.weight(1f))
                    }
                    if (previewText.isNotEmpty()) Text(previewText, fontSize = 15.sp, lineHeight = 26.sp,
                        modifier = Modifier.heightIn(max = 180.dp).verticalScroll(rememberScrollState()))
                }
            }
        },
        confirmButton = {
            TextButton(enabled = ok, onClick = { onInsert("$sura:$a1-$a2") }) { Text(uiT("إدراج")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(uiT("إلغاء")) } })
}

/** مجموع حجم صور الورقة الواحدة (base64)، نحو 8 صور عادية. */
private const val MAX_IMAGES_CHARS = 1_200_000

/** صورة للورقة: تُدار حسب EXIF، وتُصغَّر إلى 1200 بكسل، وتُحفظ JPEG بـbase64. */
private fun encodeImage(context: android.content.Context, uri: Uri): String? = try {
    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: throw IllegalStateException()
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 1200) sample *= 2
    var bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample })
        ?: throw IllegalStateException()
    val rot = try {
        when (android.media.ExifInterface(bytes.inputStream()).getAttributeInt(
            android.media.ExifInterface.TAG_ORIENTATION, android.media.ExifInterface.ORIENTATION_NORMAL)) {
            android.media.ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            android.media.ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            android.media.ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
    } catch (_: Exception) { 0f }
    val scale = minOf(1f, 1200f / maxOf(bmp.width, bmp.height))
    if (rot != 0f || scale < 1f) {
        val m = Matrix().apply { postScale(scale, scale); postRotate(rot) }
        bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
    }
    // الخلفية الشفافة (PNG) تصير بيضاء
    val out = Bitmap.createBitmap(bmp.width, bmp.height, Bitmap.Config.ARGB_8888)
    android.graphics.Canvas(out).apply { drawColor(android.graphics.Color.WHITE); drawBitmap(bmp, 0f, 0f, null) }
    val buf = ByteArrayOutputStream()
    out.compress(Bitmap.CompressFormat.JPEG, 82, buf)
    Base64.encodeToString(buf.toByteArray(), Base64.NO_WRAP)
} catch (e: Exception) { null }
