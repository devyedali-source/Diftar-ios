package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.classpack.ImportOutcome
import com.example.data.models.sortedByOfficialOrder
import com.example.ui.TeacherViewModel
import com.example.ui.utils.uiT
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** زر «كشوف الأقسام المستلمة من المعلمين» فوق زر وثائق المدير. */
@Composable
fun PrincipalInboxButton(viewModel: TeacherViewModel, onClick: () -> Unit) {
    val all by viewModel.classSections.collectAsState()
    val ver by viewModel.receivedVersion.collectAsState()
    val count = remember(all, ver) { all.count { viewModel.isReceivedClass(it.id) } }
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20))
    ) {
        Text(uiT("📥 كشوف الأقسام المستلمة من المعلمين") + if (count > 0) "  ($count)" else "", fontWeight = FontWeight.Bold, color = Color.White)
    }
}

/** واجهة المدير: استلام ملفات كشوف الأقسام، فتح كشوفها، وتعديل القرار والملاحظات فقط. */
@Composable
fun PrincipalInboxDialog(viewModel: TeacherViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val all by viewModel.classSections.collectAsState()
    val ver by viewModel.receivedVersion.collectAsState()
    val students by viewModel.students.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val received = remember(all, ver) { all.filter { viewModel.isReceivedClass(it.id) }.sortedBy { it.name } }
    var message by remember { mutableStateOf<String?>(null) }
    var pendingGlobals by remember { mutableStateOf<Map<String, String>?>(null) }
    var openClassId by remember { mutableStateOf<Long?>(null) }
    var incomplete by remember { mutableStateOf<List<String>?>(null) }
    var deleteId by remember { mutableStateOf<Long?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val head = withContext(Dispatchers.IO) {
                try { context.contentResolver.openInputStream(uri)?.use { ins -> ByteArray(4).also { ins.read(it) } } } catch (e: Exception) { null }
            }
            if (head == null) { message = uiT("تعذّرت قراءة الملف"); return@launch }
            val isBinary = (head[0] == 'P'.code.toByte() && head[1] == 'K'.code.toByte()) ||
                (head[0] == '%'.code.toByte() && head[1] == 'P'.code.toByte()) || (head[0].toInt() and 0xFF) == 0xD0
            if (isBinary) {
                viewModel.importDetailedList(uri) { out: ImportOutcome?, reasons: List<String> ->
                    if (out == null) incomplete = reasons.map { uiT(it) }
                    else {
                        message = (if (out.updated) uiT("تم تحديث القسم: ") else uiT("تم استلام القسم: ")) + out.className + " (${out.studentCount})"
                        if (out.globalsDiffer.isNotEmpty()) pendingGlobals = out.globalsDiffer
                    }
                }
                return@launch
            }
            val text = withContext(Dispatchers.IO) {
                try { context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) } } catch (e: Exception) { null }
            }
            if (text.isNullOrBlank()) { message = uiT("تعذّرت قراءة الملف"); return@launch }
            viewModel.importClassPackage(text) { out: ImportOutcome? ->
                if (out == null) message = uiT("هذا الملف ليس ملف كشوف صالحًا")
                else {
                    message = (if (out.updated) uiT("تم تحديث القسم: ") else uiT("تم استلام القسم: ")) + out.className + " (${out.studentCount})"
                    if (out.globalsDiffer.isNotEmpty()) pendingGlobals = out.globalsDiffer
                }
            }
        }
    }

    incomplete?.let { rs ->
        AlertDialog(
            onDismissRequest = { incomplete = null },
            title = { Text(uiT("اللائحة غير مكتملة"), fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(uiT("يجب أن تكون اللائحة مكتملة (الرأسية والمواد ودرجات كل التلاميذ والمعدل والرتبة) لإنتاج كشوف الدرجات."), fontSize = 13.sp)
                    rs.forEach { Text("• $it", fontSize = 12.sp) }
                }
            },
            confirmButton = { TextButton(onClick = { incomplete = null }) { Text(uiT("حسنًا")) } }
        )
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null) }
                    Spacer(Modifier.width(4.dp))
                    Text(uiT("📥 كشوف الأقسام المستلمة من المعلمين"), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                Text(
                    uiT("يرسل المعلم ملف كشوف قسمه عبر واتساب، فتستلمه هنا بلا تفعيل. تفتح الكشوف وتضع عليها طابعك وتوقيعك وترسلها للأولياء. لا يمكنك تغيير معلومات القسم ولا الدرجات، وإنما القرار والملاحظات فقط."),
                    fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Button(onClick = { picker.launch(arrayOf("*/*")) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Text(uiT("📂 استلام ملف كشوف أو لائحة النتائج التفصيلية"), fontWeight = FontWeight.Bold)
                }
                message?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = Color(0xFF1B5E20), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(Modifier.height(10.dp))
                if (received.isEmpty()) {
                    Text(uiT("لم تستلم أي قسم بعد."), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(received, key = { it.id }) { c ->
                            val count = students.count { it.classId == c.id }
                            val time = viewModel.receivedTime(c.id)
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            ) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(c.getFormattedName(), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                    if (c.schoolName.isNotBlank()) Text(c.schoolName, fontSize = 12.sp)
                                    val t = viewModel.receivedTeacherName(c.id)
                                    Text(
                                        (if (t.isNotBlank()) uiT("المعلم: ") + t + " • " else "") + uiT("التلاميذ: ") + count +
                                            (if (time > 0) " • " + SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(time)) else ""),
                                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = { openClassId = c.id }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                                            Text(uiT("فتح الكشوف"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                        OutlinedButton(onClick = { deleteId = c.id }, shape = RoundedCornerShape(10.dp)) {
                                            Text(uiT("حذف"), color = Color(0xFFC62828), fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingGlobals?.let { g ->
        AlertDialog(
            onDismissRequest = { pendingGlobals = null },
            title = { Text(uiT("إعدادات التنقيط عند المعلم تختلف عن إعداداتك"), fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                Text(
                    uiT("حتى تطابق الكشوف عندك كشوف المعلم تمامًا (سلم التنقيط وحدود الملاحظات والقرار)، يلزم أن تكون هذه الإعدادات مثل إعداداته. إن كنت تعمل أيضًا على أقسامك الخاصة فسيتغير لها هذا الإعداد."),
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(onClick = { viewModel.applyTeacherGlobals(g); pendingGlobals = null; message = uiT("تم ضبط إعداداتك على إعدادات المعلم") }) {
                    Text(uiT("استعمال إعدادات المعلم"), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { pendingGlobals = null }) { Text(uiT("لاحقًا")) } }
        )
    }

    deleteId?.let { id ->
        AlertDialog(
            onDismissRequest = { deleteId = null },
            title = { Text(uiT("حذف القسم المستلَم؟"), fontWeight = FontWeight.Bold) },
            text = { Text(uiT("يُحذف القسم المستلَم من جهازك فقط، ولا يتأثر قسم المعلم.")) },
            confirmButton = { Button(onClick = { viewModel.deleteReceivedClass(id); deleteId = null }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))) { Text(uiT("حذف")) } },
            dismissButton = { TextButton(onClick = { deleteId = null }) { Text(uiT("إلغاء")) } }
        )
    }

    openClassId?.let { id ->
        ReceivedClassReports(viewModel = viewModel, classId = id, onClose = { openClassId = null })
    }
}

/** كشوف القسم المستلَم: نفس شاشة سحب الكشوف، وفيها «إعدادات القسم والملاحظات» (القرار والملاحظات فقط). */
@Composable
private fun ReceivedClassReports(viewModel: TeacherViewModel, classId: Long, onClose: () -> Unit) {
    val all by viewModel.classSections.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val students by viewModel.students.collectAsState()
    val customizations by viewModel.customizations.collectAsState()
    val activeTerm by viewModel.selectedTermId.collectAsState()
    val finalOnly by viewModel.isFinalTermOnlyFeatureEnabled.collectAsState()
    LaunchedEffect(classId) {
        viewModel.selectClass(classId)
        val lt = viewModel.receivedListTerms(classId).ifEmpty { viewModel.receivedUnlockedTerms(classId) }
        if (lt.isNotEmpty()) { if (activeTerm !in lt) viewModel.selectTerm(lt.min()) }
        else if (activeTerm !in 1..3 && !(activeTerm == 4 && finalOnly)) viewModel.selectTerm(1)
    }
    DisposableEffect(classId) { onDispose { viewModel.selectClass(null) } }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().padding(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null) }
                    Text(all.firstOrNull { it.id == classId }?.getFormattedName().orEmpty(), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val listTerms = viewModel.receivedListTerms(classId)
                    val allowedTerms = if (listTerms.isNotEmpty()) listTerms else viewModel.receivedUnlockedTerms(classId)
                    val terms = buildList { add(1 to "الفصل الأول"); add(2 to "الفصل الثاني"); add(3 to "الفصل الثالث"); if (finalOnly || 4 in listTerms || 4 in viewModel.receivedUnlockedTerms(classId)) add(4 to "الفصل النهائي") }
                    terms.filter { allowedTerms.isEmpty() || it.first in allowedTerms }.forEach { (id, label) ->
                        val sel = activeTerm == id
                        Box(
                            Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                .background(if (sel) Color(0xFF2E7D32) else Color.White)
                                .border(1.dp, Color(0xFFA5D6A7), RoundedCornerShape(10.dp))
                                .clickable { viewModel.selectTerm(id) }
                                .padding(vertical = 9.dp, horizontal = 2.dp),
                            contentAlignment = Alignment.Center
                        ) { Text(uiT(label), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (sel) Color.White else Color(0xFF1B5E20), maxLines = 1) }
                    }
                }
                // مواد القسم كما تحسبها الشاشة الأصلية (مع تخصيصات القسم) حتى تطابق الكشوف كشوف المعلم
                val resolvedSubjects = remember(classId, all, subjects, customizations) {
                    val cls = all.firstOrNull { it.id == classId }
                    (if (cls == null) subjects else viewModel.buildClassSubjects(classId, cls.level, subjects, customizations)).sortedByOfficialOrder()
                }
                Box(Modifier.weight(1f)) { EnhancedReportsTab(viewModel, all, resolvedSubjects, students) }
            }
        }
    }
}
