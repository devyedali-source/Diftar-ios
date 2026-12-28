package com.example.ui.screens

import kotlinx.coroutines.IO
import com.example.compat.*
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.models.ClassSection
import com.example.ui.theme.BentoGrayOutline
import com.example.ui.theme.BentoLightLavender
import com.example.ui.theme.BentoPrimary
import com.example.ui.theme.BentoText
import com.example.ui.utils.ActivationRequestSender
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** إعدادات الدفع: رقم التحويل والمحافظ والأسعار وقاعدة الأقسام المجانية. */
object PayConfig {
    const val PAY_NUMBER = "49047900"

    /**
     * الطريقة الجديدة (الاستمارة وصفحة «التفعيل» والمحافظ) مخفية عن المستخدمين العاديين حتى إشعار آخر،
     * وتظهر لمدير الأقسام فقط للتجربة. لإظهارها للجميع لاحقًا غيّر هذه القيمة إلى true.
     */
    const val NEW_METHOD_FOR_ALL = false
    private const val ADMIN_EMAIL = "elyedalimoctar@gmail.com"

    /** استمارة الدفع وصفحة «التفعيل» مخفيتان عن الجميع (حتى مدير الأقسام) حتى إشعار آخر؛ التفعيل بروابط واتساب فقط. */
    private const val PAYMENT_FORM_ENABLED = false

    fun newMethodVisible(): Boolean {
        if (!PAYMENT_FORM_ENABLED) return false
        if (NEW_METHOD_FOR_ALL) return true
        val e = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.email?.trim()?.lowercase()
        return e == ADMIN_EMAIL
    }

    data class Wallet(val id: String, val name: String, val res: Int)

    val wallets = listOf(
        Wallet("bankily", "بنكيلي", com.example.R.drawable.wallet_bankily),
        Wallet("sedad", "سداد", com.example.R.drawable.wallet_sedad),
        Wallet("masrvi", "مصرفي", com.example.R.drawable.wallet_masrvi),
        Wallet("bimbank", "بيم بنك", com.example.R.drawable.wallet_bimbank),
        Wallet("click", "كليك", com.example.R.drawable.wallet_click)
    )

    /** عدد الأقسام المجانية في طلب واحد: 6–8 أقسام قسم واحد، و9 فأكثر قسمان. */
    fun freeCount(n: Int): Int = when {
        n >= 9 -> 2
        n >= 6 -> 1
        else -> 0
    }

    fun price(plan: String): Int = when (plan) {
        "full" -> 350
        "final" -> 200
        else -> 190
    }

    /** كل فصلين مفردين (190 + 190) في طلب واحد يُحسبان بـ 350 كما في تفعيل الفصلين لقسم واحد، والفصل الفردي الباقي 190. */
    fun total(plans: List<String>): Int {
        val singles = plans.count { it != "full" && it != "final" }
        return (singles / 2) * 350 + (singles % 2) * 190 +
            plans.count { it == "full" } * 350 + plans.count { it == "final" } * 200
    }

    /** المبلغ المطلوب بعد حذف الأقسام المجانية (الأرخص أولًا). */
    fun due(plans: List<String>): Int =
        total(plans.sortedBy { price(it) }.drop(freeCount(plans.size)))
}

/** يصغّر لقطة الدفع إلى JPEG خفيف (نحو 100 كيلوبايت) ويحوّلها نصًا لتُحفظ مع الطلب. */
private fun compressProof(context: Context, uri: Uri): String? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
        while (maxSide / sample > 1800) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val raw = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return null
        val scale = 900f / maxOf(raw.width, raw.height).toFloat()
        val bmp = if (scale < 1f) Bitmap.createScaledBitmap(raw, (raw.width * scale).toInt(), (raw.height * scale).toInt(), true) else raw
        var q = 60
        var bytes: ByteArray
        do {
            val out = java.io.ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.JPEG, q, out)
            bytes = out.toByteArray()
            q -= 10
        } while (bytes.size > 160_000 && q >= 20)
        Base64.encodeToString(bytes, Base64.NO_WRAP)
    } catch (e: Throwable) {
        null
    }
}

/** وضع الدورة: يُرسَل الطلب إلى course_activation_requests بمبلغ ثابت. */
data class CoursePay(
    val requestId: String,
    val specId: String,
    val specTitle: String,
    val days: Int,
    val amount: Int,
    val onSent: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivationPaymentDialog(
    course: CoursePay? = null,
    email: String,
    classes: List<ClassSection>,
    initialClassId: Long,
    targetTermId: Int,
    isFinalTermOnly: Boolean,
    onWhatsApp: () -> Unit,
    onDismiss: () -> Unit,
    preselectIds: Set<Long> = emptySet(),
    initialPlan: String? = null,
    onOpenMyRequests: (() -> Unit)? = null,
    whatsappOnly: Boolean = false,
    finalEnabled: Boolean = true
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    // الخطط المتاحة حسب الفصل المطلوب
    val plans: List<Pair<String, String>> = remember(targetTermId, isFinalTermOnly, finalEnabled) {
        when {
            targetTermId == 0 -> listOf(
                "rest" to "الفصول المتبقية لكل قسم (الثاني والثالث، أو الناقص منهما)",
                "s2" to "الفصل الثاني فقط (190 أوقية)",
                "s3" to "الفصل الثالث فقط (190 أوقية)",
                "full" to "الفصلان الثاني والثالث معًا (350 أوقية)"
            ) + (if (finalEnabled) listOf("final" to "الفصل الأخير فقط (200 أوقية)") else emptyList())
            isFinalTermOnly || targetTermId == 4 -> listOf("final" to "الفصل الأخير فقط (200 أوقية)")
            targetTermId == 3 -> listOf("single" to "الفصل الثالث (190 أوقية)")
            else -> listOf("single" to "الفصل الثاني فقط (190 أوقية)", "full" to "جميع فصول السنة - الثاني والثالث (350 أوقية)")
        }
    }
    var plan by remember { mutableStateOf(initialPlan?.takeIf { ip -> plans.any { it.first == ip } } ?: plans.first().first) }
    var sentOk by remember { mutableStateOf(false) }

    fun termFor(p: String): Int = when (p) { "final" -> 4; "full" -> 23; "s2" -> 2; "s3" -> 3; else -> if (targetTermId == 3) 3 else 2 }
    // الفصول الناقصة في القسم من (الثاني، الثالث)؛ الفصل الأخير بديلٌ عنهما، فإن فُعّل فلا نقص
    fun remTerms(c: ClassSection): Set<Int> = if (c.isTermUnlocked(4)) emptySet() else setOf(2, 3).filter { !c.isTermUnlocked(it) }.toSet()
    // الخطة الفعلية لكل قسم: في «الفصول المتبقية» تُحدَّد من الناقص عنده
    fun classPlan(c: ClassSection, p: String): String = if (p == "rest") {
        val r = remTerms(c)
        when { r.size == 2 -> "full"; r == setOf(3) -> "s3"; else -> "s2" }
    } else p
    fun alreadyActive(c: ClassSection, p: String): Boolean = when (p) {
        "rest" -> remTerms(c).isEmpty()
        "final" -> c.isTermUnlocked(4)
        // في التفعيل الجماعي: «الفصلان معًا» لا تُعرض إلا للقسم الذي لم يُفعَّل له أي منهما (يبقى للمفعّل جزئيًا خيار الفصل الناقص)
        "full" -> if (whatsappOnly) (c.isTermUnlocked(2) || c.isTermUnlocked(3)) else (c.isTermUnlocked(2) && c.isTermUnlocked(3))
        else -> c.isTermUnlocked(termFor(p))
    }

    // أقسام لها طلب قيد الانتظار (بأي طريقة) لنفس الفصل: لا يمكن طلبها مرة ثانية
    val pendingTerms: Map<Long, Set<Int>> = remember {
        val u = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        val m = mutableMapOf<Long, Set<Int>>()
        MyRequestsStore.all(context, u).filter { it.status == "pending" && it.kind == "class" }.forEach { r ->
            val t: Set<Int> = when (r.retryPlan) { "full" -> setOf(2, 3); "final" -> setOf(4); "s3" -> setOf(3); else -> setOf(2) }
            r.retry.forEach { id -> m[id] = (m[id] ?: emptySet()) + t }
        }
        m
    }
    fun termsOfPlan(p: String): Set<Int> = if (p == "full") setOf(2, 3) else setOf(termFor(p))
    fun hasPending(c: ClassSection, p: String): Boolean = pendingTerms[c.id]?.intersect(if (p == "rest") remTerms(c) else termsOfPlan(p))?.isNotEmpty() == true

    val eligible = remember(classes) { classes.filter { !it.isActivationExpired() && it.isSyncedToServer } }
    // التفعيل الجماعي: لا تُعرض إلا الفصول التي يوجد لها قسم غير مفعّل (ولا طلب معلّق له)
    val visiblePlans = if (whatsappOnly) plans.filter { (pid, _) -> eligible.any { !alreadyActive(it, pid) && !hasPending(it, pid) } }.ifEmpty { plans } else plans
    LaunchedEffect(visiblePlans.map { it.first }) { if (visiblePlans.none { it.first == plan }) plan = visiblePlans.first().first }
    var selected by remember {
        mutableStateOf(
            if (preselectIds.isNotEmpty()) eligible.filter { it.id in preselectIds }.map { it.id }.toSet()
            else setOf<Long>().let { s -> if (eligible.any { it.id == initialClassId }) s + initialClassId else s }
        )
    }
    // إزالة ما صار غير صالح عند تغيير الخطة
    val chosen = eligible.filter { it.id in selected && !alreadyActive(it, plan) && !hasPending(it, plan) }

    val chosenPlans = chosen.map { classPlan(it, plan) }
    val gross = if (course != null) course.amount else PayConfig.total(chosenPlans)
    val free = if (course != null) 0 else PayConfig.freeCount(chosen.size)
    val due = if (course != null) course.amount else PayConfig.due(chosenPlans)

    var wallet by remember { mutableStateOf<PayConfig.Wallet?>(null) }
    var fromPhone by remember { mutableStateOf("") }
    var txn by remember { mutableStateOf("") }
    var proofB64 by remember { mutableStateOf<String?>(null) }
    var proofPreview by remember { mutableStateOf<Bitmap?>(null) }
    var proofBusy by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            proofBusy = true
            scope.launch {
                val b64 = withContext(Dispatchers.Default) { compressProof(context, uri) }
                if (b64 == null) {
                    error = "تعذّر قراءة الصورة، اختر لقطة أخرى."
                    proofB64 = null; proofPreview = null
                } else {
                    error = null
                    proofB64 = b64
                    proofPreview = withContext(Dispatchers.Default) {
                        val bytes = Base64.decode(b64, Base64.DEFAULT)
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    }
                }
                proofBusy = false
            }
        }
    }

    val phoneOk = fromPhone.length == 8
    val txnOk = txn.length in 6..21
    val canSend = (course != null || chosen.isNotEmpty()) && wallet != null && phoneOk && txnOk && proofB64 != null && !sending && !proofBusy

    if (sentOk) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("تم إرسال طلبك ✅", fontWeight = FontWeight.Black, color = Color(0xFF2E7D32)) },
            text = {
                Text(
                    if (whatsappOnly) "تم إنشاء طلبك. أرسل الرسالة التي فتحها واتساب إلى موظف التفعيل، وبعد التحقق من الدفع يفعّل الأقسام وسيصلك إشعار.\nبعد التفعيل: افتح صفحة النتائج واختر الفصل وأنت متصل بالإنترنت حتى يختفي القفل."
                    else "سيتحقق موظف التفعيل من الدفع ثم يفعّل الخدمة.\nتجد حالة طلبك (قيد الانتظار / تم التفعيل / مرفوض) في صفحة «التفعيل 🔓» بالقائمة الجانبية، وسيصلك إشعار عند أي تغيير.",
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                if (onOpenMyRequests != null) {
                    Button(onClick = { onDismiss(); onOpenMyRequests() }) { Text("عرض صفحة التفعيل") }
                } else {
                    Button(onClick = onDismiss) { Text("حسنًا") }
                }
            },
            dismissButton = {
                if (onOpenMyRequests != null) TextButton(onClick = onDismiss) { Text("حسنًا") }
            }
        )
        return
    }

    Dialog(
        onDismissRequest = { if (!sending) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.96f).padding(horizontal = 8.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(if (course != null) "💳 تفعيل الدورة: ${course.specTitle}" else if (whatsappOnly) "🔓 تفعيل جماعي" else "💳 استمارة تفعيل الخدمة", fontWeight = FontWeight.Black, fontSize = 18.sp, color = BentoPrimary)

                Surface(color = Color(0xFFFFF3E0), shape = RoundedCornerShape(10.dp)) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("📶 هذه الاستمارة تحتاج إلى إنترنت لإرسالها.", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                        if (whatsappOnly) Text("اختر أقسامك والفصل، ثم اضغط الزر الأخضر: يُنشأ طلب واحد لكل الأقسام ويفتح واتساب برسالة جاهزة فيها رابط التفعيل، فأرسلها إلى موظف التفعيل.", fontSize = 12.sp, color = BentoText)
                        else Text("يرجى ملء المعلومات بشكل صحيح حتى تكون هذه الاستمارة دليلًا بين الإدارة وموظف التفعيل.", fontSize = 12.sp, color = BentoText)
                    }
                }

                if (course == null) {
                // ١) الأقسام
                SectionTitle("1) الأقسام المراد تفعيلها")
                if (eligible.isEmpty()) {
                    Text("لا توجد أقسام جاهزة للتفعيل. تأكد من اتصالك بالإنترنت ومن وصول أقسامك إلى الخادم.", fontSize = 12.sp, color = Color.Gray)
                }
                if (eligible.size > 1) {
                    TextButton(onClick = {
                        val avail = eligible.filter { !alreadyActive(it, plan) && !hasPending(it, plan) }.map { it.id }.toSet()
                        selected = if (avail.isNotEmpty() && selected.containsAll(avail)) emptySet() else avail
                    }) { Text("تحديد الكل / إلغاء التحديد", fontSize = 12.sp) }
                }
                if (whatsappOnly && eligible.isNotEmpty() && eligible.none { c -> plans.any { (pid, _) -> !alreadyActive(c, pid) && !hasPending(c, pid) } }) {
                    Text("كل أقسامك وفصولها مفعّلة أو قيد الانتظار 🎉", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                }
                eligible.filter { c -> !whatsappOnly || (!alreadyActive(c, plan) && !hasPending(c, plan)) }.forEach { c ->
                    val pend = hasPending(c, plan)
                    val active = alreadyActive(c, plan) || pend
                    val checked = c.id in selected && !active
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable(enabled = !active) {
                            selected = if (c.id in selected) selected - c.id else selected + c.id
                        }.padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = checked, enabled = !active, onCheckedChange = {
                            selected = if (c.id in selected) selected - c.id else selected + c.id
                        })
                        Text(
                            c.getFormattedName().replace(Regex("\\s*\\[\\s*\\d{4}\\s*[-/]\\s*\\d{4}\\s*\\]"), "").trim(),
                            fontSize = 13.sp, modifier = Modifier.weight(1f),
                            color = if (active) Color.Gray else BentoText
                        )
                        if (pend) Text("قيد الانتظار ⏳", fontSize = 11.sp, color = Color(0xFFE65100), fontWeight = FontWeight.Bold)
                        else if (active) Text("مفعّل ✅", fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                    }
                }

                // ٢) الفصول
                if (visiblePlans.size > 1) {
                    SectionTitle("2) الفصول")
                    visiblePlans.forEach { (id, label) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { plan = id },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = plan == id, onClick = { plan = id })
                            Text(label, fontSize = 13.sp, fontWeight = if (plan == id) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                } else {
                    Text("الخدمة: ${visiblePlans.first().second}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BentoPrimary)
                }

                }
                if (course != null) {
                    Text("المدة: ${course.days} يومًا من لحظة التفعيل", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BentoPrimary)
                }

                // المبلغ
                Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(12.dp)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("عدد الأقسام: ${chosen.size}", fontSize = 12.sp)
                            Text("$gross أوقية", fontSize = 12.sp)
                        }
                        if (free > 0) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("🎁 أقسام مجانية: $free", fontSize = 12.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                Text("− ${gross - due} أوقية", fontSize = 12.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("المبلغ المطلوب", fontWeight = FontWeight.Black, fontSize = 14.sp, color = Color(0xFF1B5E20))
                            Text("$due أوقية", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color(0xFF1B5E20))
                        }
                    }
                }

                if (!whatsappOnly) {
                // ٣) المحفظة
                SectionTitle("3) اختر المحفظة التي حوّلت بها")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PayConfig.wallets.take(3).forEach { w -> WalletChip(w, wallet?.id == w.id, Modifier.weight(1f)) { wallet = w } }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PayConfig.wallets.drop(3).forEach { w -> WalletChip(w, wallet?.id == w.id, Modifier.weight(1f)) { wallet = w } }
                    Spacer(Modifier.weight(1f))
                }

                if (wallet != null) {
                    Surface(color = BentoLightLavender, shape = RoundedCornerShape(12.dp)) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("حوّل المبلغ إلى هذا الرقم في ${wallet!!.name}:", fontSize = 12.sp, color = BentoText)
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(PayConfig.PAY_NUMBER, fontSize = 22.sp, fontWeight = FontWeight.Black, color = BentoPrimary)
                                OutlinedButton(onClick = {
                                    clipboard.setText(AnnotatedString(PayConfig.PAY_NUMBER))
                                    Toast.makeText(context, com.example.ui.utils.uiT("تم نسخ الرقم 📋"), Toast.LENGTH_SHORT).show()
                                }) { Text("نسخ", fontSize = 12.sp) }
                            }
                            Text("المبلغ: $due أوقية", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                        }
                    }

                    // ٤) بيانات التحويل
                    SectionTitle("4) بيانات التحويل")
                    OutlinedTextField(
                        value = fromPhone,
                        onValueChange = { v -> fromPhone = v.filter { it.isDigit() }.take(8) },
                        label = { Text("رقم هاتفك الذي حوّلت منه (8 أرقام)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = fromPhone.isNotEmpty() && !phoneOk,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = txn,
                        onValueChange = { v -> txn = v.filter { it.isDigit() }.take(21) },
                        label = { Text("رقم المعاملة (أرقام فقط بلا مسافات، حتى 21 رقمًا)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        supportingText = { Text("${txn.length}/21") },
                        isError = txn.isNotEmpty() && !txnOk,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("لقطة شاشة رسالة التحويل:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { picker.launch("image/*") }, enabled = !proofBusy, modifier = Modifier.fillMaxWidth()) {
                        Text(if (proofBusy) "جاري تجهيز الصورة..." else if (proofB64 == null) "➕ اختر الصورة" else "🔄 تغيير الصورة")
                    }
                    proofPreview?.let {
                        Image(
                            bitmap = it.asImageBitmap(), contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp).background(Color(0xFFF5F5F5), RoundedCornerShape(10.dp))
                        )
                    }
                }

                }

                if (error != null) Text(error!!, color = Color(0xFFB71C1C), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

                if (!whatsappOnly) Button(
                    enabled = canSend,
                    onClick = {
                        if (course != null) {
                            val uidC = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                            val docC = mapOf<String, Any?>(
                                "requestId" to course.requestId,
                                "type" to "payment",
                                "userId" to uidC,
                                "email" to email,
                                "specId" to course.specId,
                                "specTitle" to course.specTitle,
                                "days" to course.days,
                                "status" to "pending",
                                "createdAt" to System.currentTimeMillis(),
                                "amountDue" to due,
                                "grossAmount" to gross,
                                "freeCount" to 0,
                                "wallet" to wallet!!.id,
                                "walletName" to wallet!!.name,
                                "payToNumber" to PayConfig.PAY_NUMBER,
                                "fromPhone" to fromPhone,
                                "txnId" to txn,
                                "hasProof" to true,
                                "proofB64" to proofB64
                            )
                            ActivationRequestSender.send(
                                context = context,
                                docRef = FirebaseFirestore.getInstance().collection("course_activation_requests").document(course.requestId),
                                data = docC,
                                timeoutMs = 30000L,
                                onSending = { sending = it; if (it) error = null },
                                onSuccess = {
                                    MyRequestsStore.add(
                                        context, uidC,
                                        MyRequestRecord(
                                            id = course.requestId, kind = "course", createdAt = System.currentTimeMillis(), status = "pending",
                                            title = "تفعيل دورة: ${course.specTitle} (${course.days} يومًا)",
                                            lines = emptyList(), amountDue = due, grossAmount = gross, freeCount = 0,
                                            walletName = wallet!!.name, txnId = txn, retry = emptyList()
                                        )
                                    )
                                    course.onSent()
                                    sentOk = true
                                },
                                onFail = { msg -> error = msg }
                            )
                            return@Button
                        }
                        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                        val requestId = "${uid}_pay_${System.currentTimeMillis()}"
                        val items = chosen.map { c ->
                            mapOf(
                                "classId" to c.id,
                                "className" to c.getFormattedName().replace(Regex("\\s*\\[\\s*\\d{4}\\s*[-/]\\s*\\d{4}\\s*\\]"), "").trim(),
                                "wilaya" to c.wilaya.trim(),
                                "moughataa" to c.moughataa.trim(),
                                "academicYear" to c.academicYear.ifBlank { "2025-2026" },
                                "plan" to (if (plan == "s2" || plan == "s3") "single" else plan),
                                "termId" to termFor(plan)
                            )
                        }
                        val doc = mapOf(
                            "requestId" to requestId,
                            "type" to "payment",
                            "userId" to uid,
                            "email" to email,
                            "status" to "pending",
                            "createdAt" to System.currentTimeMillis(),
                            "items" to items,
                            "classCount" to chosen.size,
                            "freeCount" to free,
                            "grossAmount" to gross,
                            "amountDue" to due,
                            "wallet" to wallet!!.id,
                            "walletName" to wallet!!.name,
                            "payToNumber" to PayConfig.PAY_NUMBER,
                            "fromPhone" to fromPhone,
                            "txnId" to txn,
                            "hasProof" to true,
                            "proofB64" to proofB64
                        )
                        ActivationRequestSender.send(
                            context = context,
                            docRef = FirebaseFirestore.getInstance().collection("activation_requests").document(requestId),
                            data = doc,
                            timeoutMs = 30000L,
                            onSending = { sending = it; if (it) error = null },
                            onSuccess = {
                                val normPlan = if (plan == "single") (if (termFor(plan) == 3) "s3" else "s2") else plan
                                MyRequestsStore.add(
                                    context, uid,
                                    MyRequestRecord(
                                        id = requestId, kind = "class", createdAt = System.currentTimeMillis(), status = "pending",
                                        title = "تفعيل فصول الأقسام",
                                        lines = chosen.map { c ->
                                            val nm = c.getFormattedName().replace(Regex("\\s*\\[\\s*\\d{4}\\s*[-/]\\s*\\d{4}\\s*\\]"), "").trim()
                                            val w = c.wilaya.trim()
                                            "$nm" + (if (w.isNotEmpty()) " · $w" else "") + ": " + planLabelFull(normPlan)
                                        },
                                        amountDue = due, grossAmount = gross, freeCount = free,
                                        walletName = wallet!!.name, txnId = txn,
                                        retry = chosen.map { it.id }, retryPlan = normPlan
                                    )
                                )
                                sentOk = true
                            },
                            onFail = { msg -> error = msg }
                        )
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text(if (sending) "جاري إرسال الطلب..." else "إرسال طلب التفعيل", fontWeight = FontWeight.Black) }

                OutlinedButton(
                    onClick = {
                        if (course != null) { onWhatsApp(); return@OutlinedButton }
                        if (chosen.isEmpty()) { error = "اختر الأقسام التي تريد تفعيلها أولًا."; return@OutlinedButton }
                        val uidW = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                        val reqIdW = "${uidW}_pay_wa_${System.currentTimeMillis()}"
                        val normPlanW = if (plan == "rest") "full" else if (plan == "single") (if (termFor(plan) == 3) "s3" else "s2") else plan
                        val namesW = chosen.map { c ->
                            val nm = c.getFormattedName().replace(Regex("\\s*\\[\\s*\\d{4}\\s*[-/]\\s*\\d{4}\\s*\\]"), "").trim()
                            val w = c.wilaya.trim()
                            nm + (if (w.isNotEmpty()) " · $w" else "") + (if (plan == "rest") " — " + planLabelFull(classPlan(c, plan)) else "")
                        }
                        val docW = mapOf(
                            "requestId" to reqIdW,
                            "type" to "payment",
                            "via" to "whatsapp",
                            "userId" to uidW,
                            "email" to email,
                            "status" to "pending",
                            "createdAt" to System.currentTimeMillis(),
                            "items" to chosen.map { c ->
                                mapOf(
                                    "classId" to c.id,
                                    "className" to c.getFormattedName().replace(Regex("\\s*\\[\\s*\\d{4}\\s*[-/]\\s*\\d{4}\\s*\\]"), "").trim(),
                                    "wilaya" to c.wilaya.trim(),
                                    "moughataa" to c.moughataa.trim(),
                                    "academicYear" to c.academicYear.ifBlank { "2025-2026" },
                                    "plan" to classPlan(c, plan).let { cp -> if (cp == "s2" || cp == "s3") "single" else cp },
                                    "termId" to termFor(classPlan(c, plan))
                                )
                            },
                            "classCount" to chosen.size,
                            "freeCount" to free,
                            "grossAmount" to gross,
                            "amountDue" to due,
                            "wallet" to "whatsapp",
                            "walletName" to "واتساب",
                            "payToNumber" to PayConfig.PAY_NUMBER,
                            "fromPhone" to "",
                            "txnId" to "",
                            "hasProof" to false
                        )
                        ActivationRequestSender.send(
                            context = context,
                            docRef = FirebaseFirestore.getInstance().collection("activation_requests").document(reqIdW),
                            data = docW,
                            timeoutMs = 30000L,
                            onSending = { sending = it; if (it) error = null },
                            onSuccess = {
                                MyRequestsStore.add(
                                    context, uidW,
                                    MyRequestRecord(
                                        id = reqIdW, kind = "class", createdAt = System.currentTimeMillis(), status = "pending",
                                        title = "تفعيل فصول الأقسام (عبر واتساب)",
                                        lines = namesW.map { "$it: " + planLabelFull(normPlanW) },
                                        amountDue = due, grossAmount = gross, freeCount = free,
                                        walletName = "واتساب", txnId = "",
                                        retry = chosen.map { it.id }, retryPlan = normPlanW
                                    )
                                )
                                try {
                                    val yearsW = chosen.map { it.academicYear.ifBlank { "2025-2026" } }.distinct().joinToString(" / ")
                                    val whatW = if (plan == "rest") "اشتراك الفصول المتبقية لكل قسم (الفصل الثاني والثالث، أو الثالث فقط لمن فُعّل ثانيه)" else when (normPlanW) {
                                        "full" -> "اشتراك جميع فصول السنة (الفصل الثاني والثالث)"
                                        "final" -> "استخدام الفصل الأخير فقط"
                                        "s3" -> "اشتراك الفصل الثالث"
                                        else -> "اشتراك الفصل الثاني"
                                    }
                                    val msg = "السلام عليكم،\n" +
                                        (when {
                                            chosen.size > 2 -> "أنا مدير الأقسام التالية (${chosen.size}):"
                                            chosen.size == 2 -> "أنا معلم القسمين التاليين (2):"
                                            else -> "أنا معلم القسم:"
                                        }) + "\n" +
                                        namesW.mapIndexed { i, n -> "${i + 1}- $n\n   رقم القسم الفريد: ${chosen[i].id}" }.joinToString("\n") + "\n" +
                                        "السنة الدراسية: $yearsW\n" +
                                        "أريد تفعيل $whatW لهذه الأقسام ($due أوقية" + (if (free > 0) " - أقسام مجانية: $free" else "") + ")\n\n" +
                                        "------------------------------------\n" +
                                        "رابط طلب التفعيل:\n" +
                                        "https://diftar-almoaalim.web.app/activate/$reqIdW"
                                    val url = "https://api.whatsapp.com/send?phone=22237786585&text=" + android.net.Uri.encode(msg)
                                    context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                                } catch (e: Exception) {
                                    Toast.makeText(context, com.example.ui.utils.uiT("تم حفظ الطلب لكن تعذّر فتح واتساب."), Toast.LENGTH_LONG).show()
                                }
                                sentOk = true
                            },
                            onFail = { msg -> error = msg }
                        )
                    },
                    enabled = !sending,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFF25D366))
                ) { Text(if (whatsappOnly) "📲 إرسال طلب التفعيل عبر واتساب" else "أو التفعيل بالتواصل على الواتساب", color = Color(0xFF128C7E), fontWeight = FontWeight.Bold) }

                TextButton(onClick = onDismiss, enabled = !sending, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("إلغاء", color = Color.Gray)
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, fontWeight = FontWeight.Black, fontSize = 14.sp, color = BentoPrimary)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WalletChip(w: PayConfig.Wallet, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(if (selected) 2.5.dp else 1.dp, if (selected) BentoPrimary else BentoGrayOutline)
    ) {
        Column(Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(w.res), contentDescription = w.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().height(40.dp)
            )
            Text(w.name, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
        }
    }
}

internal fun planLabelFull(plan: String): String = when (plan) {
    "full" -> "الفصلان الثاني والثالث"
    "final" -> "الفصل الأخير فقط"
    "s3" -> "الفصل الثالث"
    "s2" -> "الفصل الثاني"
    else -> "الفصل المطلوب"
}
