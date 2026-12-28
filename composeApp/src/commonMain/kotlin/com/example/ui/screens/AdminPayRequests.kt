package com.example.ui.screens

import kotlinx.coroutines.IO
import com.example.compat.*
import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import android.util.Base64
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.ui.PaymentRequest
import com.example.ui.TeacherViewModel
import com.example.ui.theme.BentoGrayOutline
import com.example.ui.theme.BentoPrimary
import com.example.ui.theme.BentoText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** يطلب فتح تبويب طلبات التفعيل مباشرة عند الدخول من رابط واتساب. */
object AdminNav {
    @Volatile var openPayTab = false
}

/** تنبيه نظام (خارج التطبيق) عند وصول طلب جديد والتطبيق يعمل. */
object AdminAlerts {
    private const val CHANNEL_ID = "pay_requests"

    fun notifyNewRequest(context: Context, text: String) {
        try {
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) return
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= 26) {
                nm.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, "طلبات التفعيل", NotificationManager.IMPORTANCE_HIGH)
                )
            }
            val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
            val pi = PendingIntent.getActivity(
                context, 0, launch ?: android.content.Intent(), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val n = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_notify_chat)
                .setContentTitle("🔔 طلب تفعيل جديد ينتظرك")
                .setContentText(text)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .build()
            nm.notify(7001, n)
        } catch (e: Throwable) {
            // التنبيه اختياري ولا يجب أن يوقف التطبيق
        }
    }
}

/** شريط في أعلى الشاشة يظهر للمدير ما دام هناك طلب ينتظره. */
@Composable
fun AdminPayRequestsBanner(count: Int, onClick: () -> Unit) {
    if (count <= 0) return
    Surface(
        color = Color(0xFFD32F2F),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("🔔 لديك $count طلب تفعيل ينتظرك", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
            Text("افتح ›", color = Color.White, fontSize = 12.sp)
        }
    }
}

private fun planLabel(plan: String, termId: Int): String = when (plan) {
    "full" -> "جميع الفصول (الثاني والثالث)"
    "final" -> "الفصل الأخير فقط"
    "course" -> "اشتراك الدورة"
    else -> if (termId == 3) "الفصل الثالث" else "الفصل الثاني"
}

private fun walletRes(id: String): Int? = PayConfig.wallets.firstOrNull { it.id == id }?.res

/** تبويب «طلبات التفعيل» في لوحة مدير الأقسام. */
@Composable
fun AdminPayRequestsTab(viewModel: TeacherViewModel) {
    val context = LocalContext.current
    val list by viewModel.pendingPayRequests.collectAsState()
    val listenError by viewModel.payListenError.collectAsState()

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (listenError != null) {
            Surface(color = Color(0xFFFFEBEE), shape = RoundedCornerShape(10.dp)) {
                Text(
                    "تعذّر عرض الطلبات اللحظية: $listenError\nإن استمر هذا فقد تكون صلاحيات القراءة في الخادم لا تسمح بذلك.",
                    modifier = Modifier.padding(10.dp), fontSize = 12.sp, color = Color(0xFFB71C1C)
                )
            }
        }
        if (list.isEmpty()) {
            Text("لا توجد طلبات تنتظرك ✅", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32), modifier = Modifier.padding(vertical = 16.dp))
        }
        list.forEach { req -> PayRequestCard(req, viewModel, context) }
    }
}

/** صفحة طلب التفعيل الجماعي عبر واتساب: تُفتح من الرابط مباشرة، وفيها الموافقة (يُفعَّل غير المفعّل فقط) أو الرفض. */
@Composable
fun AdminBulkRequestView(requestId: String, viewModel: TeacherViewModel, onClose: () -> Unit) {
    val context = LocalContext.current
    var req by remember(requestId) { mutableStateOf<PaymentRequest?>(null) }
    var status by remember(requestId) { mutableStateOf<String?>(null) }
    var loadError by remember(requestId) { mutableStateOf<String?>(null) }
    var loading by remember(requestId) { mutableStateOf(true) }
    var notFound by remember(requestId) { mutableStateOf(false) }
    var finished by remember(requestId) { mutableStateOf(false) }
    var attempt by remember(requestId) { mutableStateOf(0) }

    // استماع لحظي: يفتح فورًا من ذاكرة الهاتف إن وُجد الطلب، ويكتمل وحده حين تصل الشبكة (بلا انتظار ولا رسالة خطأ)
    androidx.compose.runtime.DisposableEffect(requestId, attempt) {
        loading = true
        val reg = viewModel.listenPayRequestById(requestId) { r, st, err, fromCache ->
            if (err != null) { loadError = err; return@listenPayRequestById }
            loadError = null
            if (r != null) { req = r; status = st; notFound = false; loading = false }
            else if (!fromCache) { req = null; status = null; notFound = true; loading = false }
        }
        onDispose { reg.remove() }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("🔓 طلب تفعيل جماعي", fontWeight = FontWeight.Black, fontSize = 20.sp, color = Color(0xFF4527A0))
        val r = req
        when {
            finished -> Text("تمّت معالجة الطلب ✅ وسيصل المستخدم إشعار التفعيل عند فتحه التطبيق متصلًا بالإنترنت.", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
            r != null && status == "pending" -> PayRequestCard(r, viewModel, context, onFinished = { finished = true })
            r != null && status != "pending" -> Text(
                if (status == "completed") "هذا الطلب فُعّل من قبل ✅ (لا حاجة لفعل شيء)" else "هذا الطلب عولج من قبل (الحالة: $status).",
                fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32)
            )
            notFound -> Text("هذا الطلب غير موجود على الخادم (حُذف أو انتهت مهلته).", fontWeight = FontWeight.Bold, color = Color(0xFFB71C1C))
            else -> {
                Text(if (loadError != null) "الإنترنت ضعيف... سيظهر الطلب تلقائيًا فور وصول الشبكة ⏳" else "جاري تحميل الطلب... (يظهر تلقائيًا عند وصول الشبكة)", color = Color.Gray, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { attempt++ }, modifier = Modifier.fillMaxWidth()) { Text("إعادة المحاولة الآن") }
            }
        }
        Button(onClick = onClose, modifier = Modifier.fillMaxWidth()) { Text("إغلاق") }
    }
}

@Composable
internal fun PayRequestCard(req: PaymentRequest, viewModel: TeacherViewModel, context: Context, onFinished: (() -> Unit)? = null) {
    val clipboard = LocalClipboardManager.current
    var showProof by remember(req.id) { mutableStateOf(false) }
    var working by remember(req.id) { mutableStateOf(false) }
    var message by remember(req.id) { mutableStateOf<String?>(null) }
    var confirmApprove by remember(req.id) { mutableStateOf(false) }
    var confirmReject by remember(req.id) { mutableStateOf(false) }
    // التفعيل يعيد المحاولة تلقائيًا إلى أن يصل الخادم؛ الزر «إيقاف» يوقفها يدويًا
    LaunchedEffect(req.id) { if (viewModel.isApproving(req.id)) working = true }
    // الرفض وحده: إن طال انتظار الخادم تُحرَّر الأزرار
    LaunchedEffect(working) {
        if (working && !viewModel.isApproving(req.id)) {
            kotlinx.coroutines.delay(45000)
            if (working && !viewModel.isApproving(req.id)) { working = false; message = "الإنترنت ضعيف: لم يصلني تأكيد الخادم بعد. حاول مرة أخرى." }
        }
    }
    val date = remember(req.createdAt) { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(Date(req.createdAt)) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, BentoGrayOutline)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("⏳ $date", fontSize = 12.sp, color = Color.Gray)
                walletRes(req.walletId)?.let {
                    Image(painterResource(it), contentDescription = req.walletName, modifier = Modifier.height(30.dp).width(70.dp), contentScale = ContentScale.Fit)
                }
            }
            Text(req.email, fontSize = 12.sp, color = BentoPrimary, fontWeight = FontWeight.Bold)
            val issues = remember(req) { viewModel.payIssues(req) }
            if (issues.isNotEmpty()) {
                Surface(color = Color(0xFFFFEBEE), shape = RoundedCornerShape(10.dp)) {
                    Text("⚠️ طلب مشبوه — لا تفعّله: " + issues.joinToString("، "), fontSize = 12.sp, color = Color(0xFFB71C1C), fontWeight = FontWeight.Bold, modifier = Modifier.padding(10.dp))
                }
            }

            Text(if (req.kind == "course") "الخدمة (${req.courseDays} يومًا):" else "الأقسام (${req.items.size}):", fontSize = 12.sp, fontWeight = FontWeight.Black)
            req.items.forEach {
                Text("• ${it.className}  —  ${planLabel(it.plan, it.termId)}" + (if (it.wilaya.isNotBlank()) "  (${it.wilaya})" else ""), fontSize = 12.sp, color = BentoText)
            }

            Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(10.dp)) {
                Column(Modifier.fillMaxWidth().padding(10.dp)) {
                    Text("المبلغ المطلوب: ${req.amountDue} أوقية", fontWeight = FontWeight.Black, fontSize = 15.sp, color = Color(0xFF1B5E20))
                    if (req.freeCount > 0) Text("(${req.grossAmount} − ${req.freeCount} قسم مجاني)", fontSize = 11.sp, color = Color(0xFF2E7D32))
                }
            }

            val viaWa = req.walletId == "whatsapp"
            if (viaWa) {
                Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(10.dp)) {
                    Text("📲 طلب عبر واتساب: تأكّد من وصول المبلغ قبل التفعيل.", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20), modifier = Modifier.padding(10.dp))
                }
            } else {
                Text("المحفظة: ${req.walletName}", fontSize = 12.sp)
                Text("هاتف المحوِّل: ${req.fromPhone}", fontSize = 12.sp)
            }
            if (!viaWa) Row(verticalAlignment = Alignment.CenterVertically) {
                Text("رقم المعاملة: ${req.txnId}", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = {
                    clipboard.setText(AnnotatedString(req.txnId))
                    Toast.makeText(context, com.example.ui.utils.uiT("تم نسخ رقم المعاملة 📋"), Toast.LENGTH_SHORT).show()
                }) { Text("نسخ", fontSize = 11.sp) }
            }

            if (!viaWa) OutlinedButton(onClick = { showProof = !showProof }, modifier = Modifier.fillMaxWidth()) {
                Text(if (showProof) "إخفاء لقطة الدفع" else "🖼️ عرض لقطة الدفع")
            }
            if (showProof && !viaWa) {
                val bmp = remember(req.id, req.proofB64) {
                    try {
                        req.proofB64?.let { b -> Base64.decode(b, Base64.DEFAULT).let { BitmapFactory.decodeByteArray(it, 0, it.size) } }
                    } catch (e: Throwable) { null }
                }
                if (bmp != null) {
                    Image(bmp.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).background(Color(0xFFF5F5F5), RoundedCornerShape(10.dp)))
                } else Text("لا توجد صورة", fontSize = 12.sp, color = Color.Gray)
            }

            if (message != null) Text(message!!, fontSize = 12.sp, color = if (working) Color(0xFFE65100) else Color(0xFFB71C1C))
            if (working) OutlinedButton(onClick = { viewModel.cancelApproveRetry(req.id) }, modifier = Modifier.fillMaxWidth()) {
                Text("إيقاف المحاولة التلقائية")
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { confirmApprove = true }, enabled = !working,
                    modifier = Modifier.weight(2f).heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                    shape = RoundedCornerShape(12.dp)
                ) { Text(if (working) "جاري التفعيل..." else "✅ تفعيل", fontWeight = FontWeight.Black) }
                OutlinedButton(
                    onClick = { confirmReject = true }, enabled = !working,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("رفض: الدفع غير سليم", color = Color(0xFFB71C1C)) }
            }
        }
    }

    if (confirmApprove) {
        AlertDialog(
            onDismissRequest = { confirmApprove = false },
            title = { Text("تأكيد التفعيل") },
            text = { Text("هل وصل المبلغ ${req.amountDue} أوقية إلى رقمك؟ " + (if (req.kind == "course") "ستُفعَّل الدورة." else "سيتم تفعيل ${req.items.size} قسم.")) },
            confirmButton = {
                TextButton(onClick = {
                    confirmApprove = false
                    working = true; message = null
                    viewModel.approvePayRequestReliable(req, onProgress = { message = it }) { ok, msg ->
                        working = false
                        message = if (ok) null else msg
                        Toast.makeText(context, com.example.ui.utils.uiT(msg), Toast.LENGTH_LONG).show()
                        if (ok) onFinished?.invoke()
                    }
                }) { Text("نعم، فعّل", fontWeight = FontWeight.Black) }
            },
            dismissButton = { TextButton(onClick = { confirmApprove = false }) { Text("رجوع") } }
        )
    }
    if (confirmReject) {
        AlertDialog(
            onDismissRequest = { confirmReject = false },
            title = { Text("رفض الطلب") },
            text = { Text("لن يتم تفعيل شيء، وتُحذف لقطة الدفع.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmReject = false
                    working = true
                    viewModel.rejectPayRequest(req) { ok, msg ->
                        working = false
                        if (!ok) message = msg
                        Toast.makeText(context, com.example.ui.utils.uiT(msg), Toast.LENGTH_LONG).show()
                        if (ok) onFinished?.invoke()
                    }
                }) { Text("رفض", color = Color(0xFFB71C1C)) }
            },
            dismissButton = { TextButton(onClick = { confirmReject = false }) { Text("رجوع") } }
        )
    }
}

private data class CodeClassInfo(
    val teacherId: String, val classId: Long, val name: String, val level: Int, val year: String,
    val school: String, val wilaya: String, val moughataa: String, val email: String,
    val t2: Boolean, val t3: Boolean, val t4: Boolean
)

/** تبويب «تفعيل بالكود»: أدخل رقم القسم الفريد فتظهر معلوماته وفصوله غير المفعّلة مع إمكانية تفعيلها (بديل عن الرابط). */
@Composable
fun AdminActivateByCodeTab(viewModel: TeacherViewModel) {
    val context = LocalContext.current
    var code by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<CodeClassInfo?>(null) }
    var working by remember { mutableStateOf(false) }
    var confirmTerms by remember { mutableStateOf<List<Int>?>(null) }
    var doneMsg by remember { mutableStateOf<String?>(null) }

    var loadGen by remember { mutableStateOf(0) }
    fun loadFromUid(uid: String, idLong: Long, gen: Int) {
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        db.collection("teachers").document(uid).collection("classes").document(idLong.toString()).get()
            .addOnSuccessListener { d ->
                if (gen != loadGen) return@addOnSuccessListener
                if (!d.exists()) { loading = false; error = "القسم غير موجود."; return@addOnSuccessListener }
                db.collection("teachers").document(uid).get().addOnCompleteListener { t ->
                    if (gen != loadGen) return@addOnCompleteListener
                    loading = false
                    info = CodeClassInfo(
                        teacherId = uid, classId = idLong,
                        name = d.getString("name") ?: "",
                        level = (d.get("level") as? Number)?.toInt() ?: 0,
                        year = d.getString("academicYear") ?: "",
                        school = d.getString("schoolName") ?: "",
                        wilaya = d.getString("wilaya") ?: "",
                        moughataa = d.getString("moughataa") ?: "",
                        email = (if (t.isSuccessful) try { t.result?.getString("email") } catch (_: Throwable) { null } else null) ?: "",
                        t2 = d.getBoolean("isTerm2Activated") == true,
                        t3 = d.getBoolean("isTerm3Activated") == true,
                        t4 = d.getBoolean("isTerm4Activated") == true
                    )
                }
            }
            .addOnFailureListener { e -> if (gen == loadGen) { loading = false; error = "تعذّر قراءة القسم (الإنترنت ضعيف؟). اضغط «بحث» مرة أخرى." } }
    }
    /** تحديث قسم معروف المعلم (بعد التفعيل أو زر التحديث): قراءة مباشرة دون استعلام البحث العام. */
    fun reloadKnown(i: CodeClassInfo) {
        loading = true; error = null
        loadFromUid(i.teacherId, i.classId, ++loadGen)
    }
    fun load(idLong: Long) {
        loading = true; error = null; info = null
        val gen = ++loadGen
        viewModel.resolveActivationTarget(idLong, null) { uid, _ ->
            if (gen != loadGen) return@resolveActivationTarget
            if (uid == null) { loading = false; error = "لم أجد قسمًا بهذا الرقم، أو الإنترنت ضعيف. تأكد من الرقم ثم اضغط «بحث» مرة أخرى." + (viewModel.lastResolveError?.let { "\n(سبب الخادم: $it)" } ?: "\n(الخادم رد بلا نتيجة)"); return@resolveActivationTarget }
            loadFromUid(uid, idLong, gen)
        }
    }

    // الإنترنت الضعيف: إن طال البحث أو التفعيل نحرّر الأزرار ونقول ذلك؛ إعادة المحاولة آمنة (يُفعَّل غير المفعّل فقط)
    LaunchedEffect(loading, loadGen) {
        if (loading) { kotlinx.coroutines.delay(25000); if (loading) { loadGen++; loading = false; error = "طال الاتصال بالخادم (الإنترنت ضعيف). اضغط «بحث» مرة أخرى." } }
    }
    LaunchedEffect(working) {
        if (working) {
            kotlinx.coroutines.delay(60000)
            if (working) {
                working = false
                error = "لم يصلني تأكيد الخادم بعد (الإنترنت ضعيف). قد يكتمل التفعيل حين تتوفر الشبكة. اضغط «تحديث الحالة» للتأكد؛ وإعادة التفعيل آمنة ولا تكرّر ما فُعّل."
            }
        }
    }

    var cancelFinal by remember { mutableStateOf(false) }
    fun deactivateFinal() {
        val i = info ?: return
        working = true; error = null; doneMsg = null
        viewModel.toggleClassTermActivation(i.teacherId, i.classId, 4, true,
            onSuccess = { working = false; doneMsg = "تم إلغاء تفعيل الفصل الأخير."; reloadKnown(i) },
            onFailure = { m -> working = false; error = "تعذّر الإلغاء: $m" })
    }
    fun activate(terms: List<Int>) {
        val i = info ?: return
        working = true; error = null; doneMsg = null
        val todo = terms.toMutableList()
        var count = 0
        fun next() {
            val t = todo.removeFirstOrNull()
            if (t == null) { working = false; doneMsg = "تم تفعيل $count فصل ✅ وسيصل المستخدم إشعار التفعيل."; reloadKnown(i); return }
            viewModel.toggleClassTermActivation(i.teacherId, i.classId, t, false,
                onSuccess = { count++; next() },
                onFailure = { m -> working = false; error = "تعذّر تفعيل الفصل $t: $m" })
        }
        next()
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("أدخل رقم القسم الفريد (الكود) الذي يرسله المعلم:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        OutlinedTextField(
            value = code, onValueChange = { code = it.filter { c -> c.isDigit() }.take(20) },
            singleLine = true, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("مثال: 1792058264415557") },
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
        )
        Button(
            onClick = { code.toLongOrNull()?.let { load(it) } ?: run { error = "اكتب الرقم أولًا." } },
            enabled = !loading && !working && code.isNotBlank(), modifier = Modifier.fillMaxWidth()
        ) { Text(if (loading) "جاري البحث..." else "🔍 بحث عن القسم") }

        if (error != null) Text(error!!, color = Color(0xFFB71C1C), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        if (info != null) OutlinedButton(onClick = { info?.let { reloadKnown(it) } }, enabled = !loading, modifier = Modifier.fillMaxWidth()) { Text("🔄 تحديث الحالة من الخادم") }
        if (doneMsg != null) Text(doneMsg!!, color = Color(0xFF2E7D32), fontSize = 13.sp, fontWeight = FontWeight.Black)

        info?.let { i ->
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, BentoGrayOutline)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("🏫 ${i.name}", fontWeight = FontWeight.Black, fontSize = 15.sp, color = BentoPrimary)
                    Text("السنة الدراسية: ${i.year}", fontSize = 12.sp)
                    if (i.school.isNotBlank()) Text("المدرسة: ${i.school}", fontSize = 12.sp)
                    if (i.wilaya.isNotBlank() || i.moughataa.isNotBlank()) Text("الولاية/المقاطعة: ${i.wilaya} ${i.moughataa}", fontSize = 12.sp)
                    if (i.email.isNotBlank()) Text("البريد: ${i.email}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    val endYear = i.year.split("-").getOrNull(1)?.trim()?.toIntOrNull()
                    val nowCal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply { timeInMillis = com.example.data.security.TrustedClock.now() }
                    val yearExpired = endYear != null && (nowCal.get(java.util.Calendar.YEAR) > endYear || (nowCal.get(java.util.Calendar.YEAR) == endYear && nowCal.get(java.util.Calendar.MONTH) + 1 >= 8))
                    if (yearExpired) Text("⚠️ السنة الدراسية ${i.year} انتهت؛ لن يظهر أي تفعيل جديد مفتوحًا عند المستخدم.", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                    HorizontalDivider()
                    Text("الفصل الأول: مجاني ✅", fontSize = 12.sp, color = Color(0xFF2E7D32))
                    val missing = mutableListOf<Int>()
                    listOf(2 to i.t2, 3 to i.t3).forEach { (t, on) ->
                        val name = if (t == 2) "الفصل الثاني" else "الفصل الثالث"
                        if (on) Text("$name: مفعّل ✅", fontSize = 12.sp, color = Color(0xFF2E7D32))
                        else {
                            missing.add(t)
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("$name: غير مفعّل 🔒", fontSize = 12.sp, color = Color(0xFFB71C1C), fontWeight = FontWeight.Bold)
                                OutlinedButton(onClick = { confirmTerms = listOf(t) }, enabled = !working) { Text("تفعيل", fontSize = 12.sp) }
                            }
                        }
                    }
                    if (missing.size > 1) Button(
                        onClick = { confirmTerms = missing.toList() }, enabled = !working, modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                    ) { Text("✅ تفعيل الفصلين الثاني والثالث معًا") }
                    if (missing.isEmpty()) Text("الفصلان الثاني والثالث مفعّلان 🎉", fontWeight = FontWeight.Black, color = Color(0xFF2E7D32))
                    // الفصل الأخير: خيار بديل، مفصول بمسافة وخط حتى لا يُضغط بالخطأ
                    Spacer(Modifier.height(28.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    Text("الفصل الأخير (خيار بديل لا يُجمع مع الثالث)", fontSize = 11.sp, color = Color.Gray)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        if (i.t4) {
                            Text("الفصل الأخير: مفعّل ✅", fontSize = 12.sp, color = Color(0xFF2E7D32))
                            OutlinedButton(onClick = { cancelFinal = true }, enabled = !working) { Text("إلغاء التفعيل", fontSize = 12.sp, color = Color(0xFFB71C1C)) }
                        } else {
                            Text("الفصل الأخير: غير مفعّل 🔒", fontSize = 12.sp, color = Color(0xFFB71C1C), fontWeight = FontWeight.Bold)
                            OutlinedButton(onClick = { confirmTerms = listOf(4) }, enabled = !working) { Text("تفعيل", fontSize = 12.sp) }
                        }
                    }
                    if (missing.isEmpty()) Text("كل الفصول مفعّلة 🎉", fontWeight = FontWeight.Black, color = Color(0xFF2E7D32))
                    if (working) Text("جاري التفعيل...", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }
    }

    if (cancelFinal) AlertDialog(
        onDismissRequest = { cancelFinal = false },
        title = { Text("إلغاء تفعيل الفصل الأخير") },
        text = { Text("سيُقفل الفصل الأخير للقسم ${info?.name ?: ""}. هل أنت متأكد؟") },
        confirmButton = { TextButton(onClick = { cancelFinal = false; deactivateFinal() }) { Text("نعم، ألغِ", fontWeight = FontWeight.Black) } },
        dismissButton = { TextButton(onClick = { cancelFinal = false }) { Text("لا") } }
    )
    confirmTerms?.let { terms ->
        AlertDialog(
            onDismissRequest = { confirmTerms = null },
            title = { Text("تأكيد التفعيل") },
            text = { Text("البريد: ${info?.email ?: ""}\nتفعيل ${terms.joinToString("، ") { when (it) { 2 -> "الفصل الثاني"; 3 -> "الفصل الثالث"; else -> "الفصل الأخير" } }} للقسم ${info?.name ?: ""}. هل وصلك المبلغ؟") },
            confirmButton = { TextButton(onClick = { val t = terms; confirmTerms = null; activate(t) }) { Text("نعم، فعّل", fontWeight = FontWeight.Black) } },
            dismissButton = { TextButton(onClick = { confirmTerms = null }) { Text("رجوع") } }
        )
    }
}
