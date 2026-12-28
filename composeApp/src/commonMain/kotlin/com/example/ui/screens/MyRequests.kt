package com.example.ui.screens

import kotlinx.coroutines.IO
import com.example.compat.*
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.models.ClassSection
import com.example.ui.TeacherViewModel
import com.example.ui.theme.BentoPrimary
import com.example.ui.theme.BentoText
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** طلب أرسله المستخدم، يُحفظ على هاتفه ليظهر في «طلباتي» حتى دون إنترنت. */
data class MyRequestRecord(
    val id: String,
    val kind: String,              // class | course
    val createdAt: Long,
    val status: String,            // pending | completed | rejected
    val title: String,
    val lines: List<String>,
    val amountDue: Int,
    val grossAmount: Int,
    val freeCount: Int,
    val walletName: String,
    val txnId: String,
    val retry: List<Long>,
    val retryPlan: String = "",
    val rejectReason: String = "",
    val seen: Boolean = true
)

object MyRequestsStore {
    private fun prefs(c: Context) = c.getSharedPreferences("my_requests", Context.MODE_PRIVATE)

    private fun toJson(r: MyRequestRecord) = JSONObject().apply {
        put("id", r.id); put("kind", r.kind); put("createdAt", r.createdAt); put("status", r.status)
        put("title", r.title); put("lines", JSONArray(r.lines))
        put("amountDue", r.amountDue); put("grossAmount", r.grossAmount); put("freeCount", r.freeCount)
        put("walletName", r.walletName); put("txnId", r.txnId)
        put("retry", JSONArray(r.retry)); put("retryPlan", r.retryPlan)
        put("rejectReason", r.rejectReason); put("seen", r.seen)
    }

    private fun fromJson(o: JSONObject): MyRequestRecord {
        val lines = o.optJSONArray("lines")?.let { a -> (0 until a.length()).map { a.getString(it) } } ?: emptyList()
        val retry = o.optJSONArray("retry")?.let { a -> (0 until a.length()).map { a.getLong(it) } } ?: emptyList()
        return MyRequestRecord(
            id = o.optString("id"), kind = o.optString("kind", "class"), createdAt = o.optLong("createdAt"),
            status = o.optString("status", "pending"), title = o.optString("title"), lines = lines,
            amountDue = o.optInt("amountDue"), grossAmount = o.optInt("grossAmount"), freeCount = o.optInt("freeCount"),
            walletName = o.optString("walletName"), txnId = o.optString("txnId"),
            retry = retry, retryPlan = o.optString("retryPlan"),
            rejectReason = o.optString("rejectReason"), seen = o.optBoolean("seen", true)
        )
    }

    fun all(c: Context, uid: String): List<MyRequestRecord> = try {
        val a = JSONArray(prefs(c).getString("r_$uid", "[]"))
        (0 until a.length()).map { fromJson(a.getJSONObject(it)) }.sortedByDescending { it.createdAt }
    } catch (e: Throwable) { emptyList() }

    private fun save(c: Context, uid: String, list: List<MyRequestRecord>) {
        val a = JSONArray(); list.forEach { a.put(toJson(it)) }
        prefs(c).edit().putString("r_$uid", a.toString()).apply()
    }

    fun add(c: Context, uid: String, r: MyRequestRecord) {
        if (uid.isBlank()) return
        save(c, uid, all(c, uid).filter { it.id != r.id } + r)
        if (r.status == "pending" && r.kind == "class") UserActivationPoll.schedule(c)
    }

    /** يحدّث حالة طلب؛ يرجع true إن تغيّرت فعلًا. */
    fun updateStatus(c: Context, uid: String, id: String, status: String, reason: String): Boolean {
        val list = all(c, uid)
        val cur = list.firstOrNull { it.id == id } ?: return false
        if (cur.status == status) return false
        save(c, uid, list.map { if (it.id == id) it.copy(status = status, rejectReason = reason, seen = false) else it })
        return true
    }

    fun unseenCount(c: Context, uid: String): Int = all(c, uid).count { !it.seen }

    fun markAllSeen(c: Context, uid: String) {
        val list = all(c, uid)
        if (list.any { !it.seen }) save(c, uid, list.map { it.copy(seen = true) })
    }
}

private val dateFmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US)

@Composable
fun MyRequestsDialog(
    viewModel: TeacherViewModel,
    email: String,
    classes: List<ClassSection>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val version by viewModel.myRequestsVersion.collectAsState()
    var reload by remember { mutableStateOf(0) }
    val records = remember(version, reload) { MyRequestsStore.all(context, uid) }
    var formOpen by remember { mutableStateOf(false) }
    var retryIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var retryPlan by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { viewModel.refreshMyRequests() }
    DisposableEffect(Unit) {
        onDispose {
            MyRequestsStore.markAllSeen(context, uid)
            viewModel.refreshMyRequestsBadge()
        }
    }

    if (formOpen) {
        ActivationPaymentDialog(
            email = email,
            classes = classes,
            initialClassId = 0L,
            targetTermId = 0,
            isFinalTermOnly = false,
            preselectIds = retryIds,
            initialPlan = retryPlan,
            onWhatsApp = {
                try {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=22237786585"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                } catch (_: Throwable) {}
            },
            onDismiss = { formOpen = false; reload++ }
        )
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.96f).padding(horizontal = 8.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color.White
        ) {
            Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🔓 التفعيل", fontWeight = FontWeight.Black, fontSize = 19.sp, color = BentoPrimary, modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text("إغلاق", color = Color.Gray) }
                }
                Button(
                    onClick = { retryIds = emptySet(); retryPlan = null; formOpen = true },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("+ طلب تفعيل جديد", fontWeight = FontWeight.Black) }

                if (records.isEmpty()) {
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Text(
                            "لا توجد طلبات بعد.\nاضغط «طلب تفعيل جديد» لتفعيل فصول أقسامك دفعة واحدة.",
                            color = Color.Gray, fontSize = 13.sp, textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(records, key = { it.id }) { r ->
                            MyRequestCard(r) {
                                retryIds = r.retry.toSet(); retryPlan = r.retryPlan.ifBlank { null }; formOpen = true
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MyRequestCard(r: MyRequestRecord, onRetry: () -> Unit) {
    val (color, bg, head) = when (r.status) {
        "completed" -> Triple(Color(0xFF2E7D32), Color(0xFFE8F5E9), "✅ تم التفعيل")
        "rejected" -> Triple(Color(0xFFC62828), Color(0xFFFFEBEE), "❌ مرفوض: " + r.rejectReason.ifBlank { "الدفع غير سليم" })
        else -> Triple(Color(0xFFE65100), Color(0xFFFFF3E0), "⏳ قيد الانتظار")
    }
    Surface(color = bg, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, color.copy(alpha = 0.4f))) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(head, color = color, fontWeight = FontWeight.Black, fontSize = 14.sp, modifier = Modifier.weight(1f))
                Text(dateFmt.format(Date(r.createdAt)), fontSize = 11.sp, color = Color.Gray)
            }
            if (r.status == "pending") {
                Text("سيتحقق موظف التفعيل من الدفع ثم يفعّل الخدمة.", fontSize = 12.sp, color = BentoText)
            }
            if (r.status == "completed" && r.kind == "class") {
                Text("افتح صفحة النتائج واختر الفصل وأنت متصل بالإنترنت حتى يختفي القفل.", fontSize = 12.sp, color = BentoText)
            }
            Text(r.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BentoText)
            r.lines.forEach { Text("• $it", fontSize = 12.sp, color = BentoText) }
            if (r.walletName.isNotBlank()) {
                Text(
                    "المبلغ: ${r.amountDue} أوقية" + (if (r.freeCount > 0) " (قسم مجاني: ${r.freeCount})" else ""),
                    fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BentoText
                )
                Text("المحفظة: ${r.walletName}" + (if (r.txnId.isNotBlank()) " · رقم المعاملة: ${r.txnId}" else ""), fontSize = 12.sp, color = Color.DarkGray)
            }
            if (r.status == "rejected" && r.kind == "class" && r.retry.isNotEmpty()) {
                OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Text("إعادة المحاولة", fontWeight = FontWeight.Bold, color = color)
                }
            }
        }
    }
}
