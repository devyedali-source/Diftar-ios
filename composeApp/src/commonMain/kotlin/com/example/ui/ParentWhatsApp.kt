package com.example.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.models.Student
import com.example.ui.utils.uiT
import com.example.ui.utils.uiTf

/** حالة إرسال كشف تلميذ إلى وليّه عبر واتساب. */
enum class WaState { SENT, PENDING, NONE }

class WaInfo(val state: WaState, val number: String?, val reason: String)

/**
 * مشاركة الكشوف مع أولياء التلاميذ عبر واتساب.
 *
 * التخزين في SharedPreferences مرتبط بحساب المستخدم ولا يمسّ قاعدة البيانات ولا الخادم، فلا يتأثر به أي
 * تلميذ أو نسخة احتياطية قديمة. كل سجل يحفظ اسم التلميذ معه: إن تغيّرت أرقام التلاميذ بعد استرجاع نسخة
 * احتياطية فلن ينسب اختيار أو إرسال لتلميذ آخر خطأً (يرجع التلميذ «لم يُرسل» وهذا هو الاتجاه الآمن).
 *
 * التطبيق لا يستطيع التحقق من أن واتساب أرسل فعلًا، لذلك لا يُعلَّم التلميذ «أُرسل» إلا بعد تأكيد المعلم.
 */
object ParentWhatsApp {
    const val SLOT_NONE = 0
    const val SLOT_1 = 1
    const val SLOT_2 = 2

    /** يتغيّر عند كل حفظ لتُعاد رسم الشاشات التي تعرض الحالة. */
    var version by mutableStateOf(0)
        private set

    private fun prefs(context: Context, owner: String) =
        context.getSharedPreferences("parent_whatsapp_" + owner.lowercase().replace(Regex("[^a-z0-9_]"), "_"), Context.MODE_PRIVATE)

    fun ownerOf(viewModel: TeacherViewModel): String = viewModel.currentUser.value?.uid ?: "guest"

    private fun bump() { version = version + 1 }

    /** الأرقام الشرقية إلى غربية ثم الأرقام فقط. */
    private fun digitsOf(raw: String): String {
        val sb = StringBuilder()
        for (ch in raw) {
            when (ch) {
                in '0'..'9' -> sb.append(ch)
                in '\u0660'..'\u0669' -> sb.append('0' + (ch - '\u0660'))
                in '\u06F0'..'\u06F9' -> sb.append('0' + (ch - '\u06F0'))
                else -> {}
            }
        }
        return sb.toString()
    }

    /**
     * يحوّل رقم الوكيل إلى صيغة واتساب الدولية (أرقام فقط)، أو null إن لم يكن صالحًا.
     * رقم موريتاني من 8 أرقام يُضاف له 222؛ الرقم الدولي يجب أن يبدأ بـ + أو 00.
     */
    fun normalize(raw: String): String? {
        val original = raw.trim()
        if (original.isEmpty()) return null
        var d = digitsOf(original)
        if (d.isEmpty()) return null
        var intl = original.startsWith("+") || original.startsWith("\u200E+")
        if (d.startsWith("00")) { d = d.substring(2); intl = true }
        return when {
            d.length == 11 && d.startsWith("222") -> d
            !intl && d.length == 8 -> "222$d"
            intl && d.length in 9..15 -> d
            else -> null
        }
    }

    private fun cleanName(st: Student) = st.name.trim().replace("|", " ")

    // ---------- اختيار الرقم ----------

    private fun rawChoice(context: Context, owner: String, st: Student): Int? {
        val v = prefs(context, owner).getString("c_${st.id}", null) ?: return null
        val i = v.indexOf('|')
        if (i < 0) return null
        if (v.substring(i + 1) != cleanName(st)) return null
        return v.substring(0, i).toIntOrNull()?.takeIf { it in 0..2 }
    }

    /** الخانة المعتمدة (1 أو 2) أو 0 = «لا واتساب». الافتراضي: الرقم 1 ثم 2 إن كان 1 فارغًا. */
    fun choice(context: Context, owner: String, st: Student): Int {
        rawChoice(context, owner, st)?.let { return it }
        return when {
            normalize(st.parentPhone1) != null -> SLOT_1
            normalize(st.parentPhone2) != null -> SLOT_2
            else -> SLOT_1
        }
    }

    /** true إذا اختار المعلم «لا واتساب» صراحةً لهذا التلميذ. */
    fun isNoneChosen(context: Context, owner: String, st: Student): Boolean =
        rawChoice(context, owner, st) == SLOT_NONE

    fun setChoice(context: Context, owner: String, st: Student, slot: Int) {
        try {
            prefs(context, owner).edit().putString("c_${st.id}", "$slot|${cleanName(st)}").apply()
        } catch (_: Throwable) {}
        bump()
    }

    /** الرجوع إلى الاختيار التلقائي (يُستعمل عند إلغاء «لا واتساب»). */
    fun clearChoice(context: Context, owner: String, st: Student) {
        try { prefs(context, owner).edit().remove("c_${st.id}").apply() } catch (_: Throwable) {}
        bump()
    }

    // ---------- أرقام أبلغ المعلم أنها ليست على واتساب ----------

    fun isBad(context: Context, owner: String, st: Student, number: String): Boolean {
        val v = prefs(context, owner).getString("b_${st.id}", null) ?: return false
        val i = v.indexOf('|')
        if (i < 0 || v.substring(i + 1) != cleanName(st)) return false
        return v.substring(0, i).split(",").contains(number)
    }

    fun setBad(context: Context, owner: String, st: Student, number: String, bad: Boolean) {
        try {
            val p = prefs(context, owner)
            val cur = p.getString("b_${st.id}", null)
            val set = LinkedHashSet<String>()
            if (cur != null) {
                val i = cur.indexOf('|')
                if (i >= 0 && cur.substring(i + 1) == cleanName(st)) {
                    cur.substring(0, i).split(",").filter { it.isNotBlank() }.forEach { set.add(it) }
                }
            }
            if (bad) set.add(number) else set.remove(number)
            if (set.isEmpty()) p.edit().remove("b_${st.id}").apply()
            else p.edit().putString("b_${st.id}", set.joinToString(",") + "|" + cleanName(st)).apply()
        } catch (_: Throwable) {}
        bump()
    }

    // ---------- حالة الإرسال لكل فصل ----------

    private fun sentKey(term: Int, st: Student) = "s_${term}_${st.id}"

    fun isSentTo(context: Context, owner: String, st: Student, term: Int, number: String): Boolean {
        val v = prefs(context, owner).getString(sentKey(term, st), null) ?: return false
        val i = v.indexOf('|')
        if (i < 0) return false
        return v.substring(0, i) == number && v.substring(i + 1) == cleanName(st)
    }

    fun setSent(context: Context, owner: String, st: Student, term: Int, number: String) {
        try { prefs(context, owner).edit().putString(sentKey(term, st), number + "|" + cleanName(st)).apply() } catch (_: Throwable) {}
        bump()
    }

    // ---------- الحالة النهائية ----------

    fun info(context: Context, owner: String, st: Student, term: Int): WaInfo {
        @Suppress("UNUSED_VARIABLE") val v = version
        if (isNoneChosen(context, owner, st)) return WaInfo(WaState.NONE, null, "لا واتساب عند هذا الوكيل")
        val slot = choice(context, owner, st)
        val phone = if (slot == SLOT_2) st.parentPhone2 else st.parentPhone1
        if (phone.isBlank()) return WaInfo(WaState.NONE, null, "لا يوجد رقم للوكيل")
        val num = normalize(phone) ?: return WaInfo(WaState.NONE, null, "رقم الوكيل غير صالح")
        if (isBad(context, owner, st, num)) return WaInfo(WaState.NONE, num, "الرقم ليس عليه واتساب")
        return if (isSentTo(context, owner, st, term, num)) WaInfo(WaState.SENT, num, "")
        else WaInfo(WaState.PENDING, num, "")
    }

    /** الرقم المعتمد للتلميذ بصيغة واتساب، أو null إن لم يوجد رقم صالح أو اختير «لا واتساب» أو أُبلغ أنه بلا واتساب. */
    fun chosenNumber(context: Context, owner: String, st: Student): String? {
        val i = info(context, owner, st, 0)
        return if (i.state == WaState.NONE) null else i.number
    }
}

/** أيقونة واتساب: 1 = معتمد (أخضر)، 2 = مشكلة (أحمر)، 0 = غير معتمد (رمادي). */
@Composable
fun WhatsAppMark(state: Int, size: Dp = 40.dp, onClick: (() -> Unit)? = null) {
    val bg = when (state) { 1 -> Color(0xFF25D366); 2 -> Color(0xFFFFEBEE); else -> Color(0xFFEEEEEE) }
    val fg = when (state) { 1 -> Color.White; 2 -> Color(0xFFC62828); else -> Color(0xFF8A8A8A) }
    var m = Modifier.size(size).clip(CircleShape).background(bg)
    if (state == 2) m = m.border(1.5.dp, Color(0xFFC62828), CircleShape)
    if (onClick != null) m = m.clickable { onClick() }
    Box(modifier = m, contentAlignment = Alignment.Center) {
        Icon(Icons.Default.Call, contentDescription = "WhatsApp", tint = fg, modifier = Modifier.size(size * 0.55f))
    }
}

/** حقل هاتف الوكيل مع أيقونة واتساب لاعتماد الرقم (يُستعمل في نافذة تعديل التلميذ). */
@Composable
fun GuardianPhoneField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    slot: Int,
    student: Student,
    owner: String
) {
    val context = LocalContext.current
    @Suppress("UNUSED_VARIABLE") val v = ParentWhatsApp.version
    val num = ParentWhatsApp.normalize(value)
    val chosen = ParentWhatsApp.choice(context, owner, student) == slot && !ParentWhatsApp.isNoneChosen(context, owner, student)
    val bad = chosen && num != null && ParentWhatsApp.isBad(context, owner, student, num)
    val state = when {
        !chosen -> 0
        num == null -> 2
        bad -> 2
        else -> 1
    }
    val caption = when {
        value.isBlank() -> ""
        chosen && num == null -> uiT("رقم غير صالح")
        bad -> uiT("ليس عليه واتساب")
        chosen -> uiT("معتمد")
        else -> uiT("غير معتمد")
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )
        if (value.isNotBlank()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(64.dp)) {
                WhatsAppMark(state = state, size = 44.dp, onClick = {
                    if (num == null) {
                        Toast.makeText(context, uiT("اكتب رقم الوكيل صحيحًا أولًا (8 أرقام)"), Toast.LENGTH_SHORT).show()
                    } else {
                        if (ParentWhatsApp.isBad(context, owner, student, num)) ParentWhatsApp.setBad(context, owner, student, num, false)
                        ParentWhatsApp.setChoice(context, owner, student, slot)
                    }
                })
                Text(
                    caption,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    color = when (state) { 1 -> Color(0xFF2E7D32); 2 -> Color(0xFFC62828); else -> Color(0xFF757575) },
                    maxLines = 2
                )
            }
        }
    }
}

/** خيار «لا واتساب عند هذا الوكيل». */
@Composable
fun GuardianNoWhatsAppRow(student: Student, owner: String) {
    val context = LocalContext.current
    @Suppress("UNUSED_VARIABLE") val v = ParentWhatsApp.version
    val none = ParentWhatsApp.isNoneChosen(context, owner, student)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable {
                if (none) ParentWhatsApp.clearChoice(context, owner, student)
                else ParentWhatsApp.setChoice(context, owner, student, ParentWhatsApp.SLOT_NONE)
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = none, onCheckedChange = {
            if (it) ParentWhatsApp.setChoice(context, owner, student, ParentWhatsApp.SLOT_NONE)
            else ParentWhatsApp.clearChoice(context, owner, student)
        })
        Text(uiT("لا واتساب عند هذا الوكيل"), fontSize = 13.sp)
    }
}

/** أيقونة واتساب بجانب الرقم في شاشة معلومات التلميذ (للعرض مع إمكانية الاعتماد بالضغط). */
@Composable
fun GuardianWhatsAppBadge(student: Student, owner: String, slot: Int, phone: String) {
    val context = LocalContext.current
    @Suppress("UNUSED_VARIABLE") val v = ParentWhatsApp.version
    if (phone.isBlank()) return
    val num = ParentWhatsApp.normalize(phone)
    val chosen = ParentWhatsApp.choice(context, owner, student) == slot && !ParentWhatsApp.isNoneChosen(context, owner, student)
    val bad = chosen && num != null && ParentWhatsApp.isBad(context, owner, student, num)
    val state = when { !chosen -> 0; num == null || bad -> 2; else -> 1 }
    WhatsAppMark(state = state, size = 36.dp, onClick = {
        if (num == null) {
            Toast.makeText(context, uiT("رقم الوكيل غير صالح، عدّله من زر التعديل"), Toast.LENGTH_SHORT).show()
        } else {
            if (ParentWhatsApp.isBad(context, owner, student, num)) ParentWhatsApp.setBad(context, owner, student, num, false)
            ParentWhatsApp.setChoice(context, owner, student, slot)
        }
    })
}

/**
 * نافذة التأكيد بعد الرجوع من واتساب. التطبيق لا يعرف ما جرى داخل واتساب، فالمعلم هو من يؤكد.
 */
@Composable
fun GuardianConfirmDialog(
    student: Student,
    term: Int,
    number: String,
    owner: String,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(uiTf("هل أُرسل كشف «{0}» إلى وليّه؟", student.name), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(
                    uiT("إن ظهرت لك في واتساب رسالة تدعو الرقم إلى استعمال واتساب فهذا يعني أن الرقم ليس عليه واتساب."),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = { ParentWhatsApp.setSent(context, owner, student, term, number); onClose() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                ) { Text(uiT("تم الإرسال"), color = Color.White, fontWeight = FontWeight.Bold) }
                OutlinedButton(
                    onClick = { ParentWhatsApp.setBad(context, owner, student, number, true); onClose() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFC62828))
                ) { Text(uiT("الرقم ليس عليه واتساب"), color = Color(0xFFC62828), fontWeight = FontWeight.Bold) }
                OutlinedButton(
                    onClick = { onClose() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) { Text(uiT("لم يُرسل بعد")) }
            }
        }
    }
}

/**
 * شاشة متابعة إرسال الكشوف إلى الأولياء: عدّاد أُرسل / بقي / بلا واتساب، وقائمة بحالة كل تلميذ،
 * وزر يفتح محادثة وليّ التلميذ التالي.
 *
 * sendOne يولّد كشف التلميذ ويفتح واتساب؛ يستدعي النتيجة true فقط إذا فُتح واتساب بنجاح.
 */
@Composable
fun ParentShareDialog(
    students: List<Student>,
    term: Int,
    owner: String,
    sendOne: (Student, String, (Boolean) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    @Suppress("UNUSED_VARIABLE") val v = ParentWhatsApp.version
    val sorted = remember(students) { students.sortedBy { it.id } }
    var confirm by remember { mutableStateOf<Pair<Student, String>?>(null) }
    var busy by remember { mutableStateOf(false) }

    val infos = sorted.map { it to ParentWhatsApp.info(context, owner, it, term) }
    val sent = infos.count { it.second.state == WaState.SENT }
    val pending = infos.count { it.second.state == WaState.PENDING }
    val none = infos.count { it.second.state == WaState.NONE }
    val total = infos.size
    val nextPending = infos.firstOrNull { it.second.state == WaState.PENDING }

    val doSend: (Student, WaInfo) -> Unit = { st, inf ->
        val num = inf.number
        if (num != null && !busy) {
            busy = true
            sendOne(st, num) { ok ->
                busy = false
                if (ok) confirm = st to num
            }
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            modifier = Modifier.fillMaxWidth(0.96f).heightIn(max = 640.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(uiT("مشاركة الكشوف مع الأولياء"), fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(24.dp).clickable { onDismiss() })
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CounterBox(uiT("أُرسل"), sent, Color(0xFFE8F5E9), Color(0xFF2E7D32), Modifier.weight(1f))
                    CounterBox(uiT("بقي"), pending, Color(0xFFFFF8E1), Color(0xFFB26A00), Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CounterBox(uiT("بلا واتساب"), none, Color(0xFFFFEBEE), Color(0xFFC62828), Modifier.weight(1f))
                    CounterBox(uiT("المجموع"), total, Color(0xFFF1F1F1), Color(0xFF333333), Modifier.weight(1f))
                }

                Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFE0E0E0))) {
                    val frac = if (total == 0) 0f else (sent.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                    if (frac > 0f) Box(modifier = Modifier.fillMaxWidth(frac).height(8.dp).background(Color(0xFF2E7D32)))
                }

                if (nextPending != null) {
                    Button(
                        onClick = { doSend(nextPending.first, nextPending.second) },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            uiTf("إرسال الكشف التالي: {0}", nextPending.first.name),
                            color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        if (none == 0) uiT("وصلت الكشوف إلى جميع الأولياء ✓")
                        else uiTf("أُرسلت كل الكشوف الممكنة. بقي {0} تلميذ بلا واتساب للوكيل (راجع القائمة).", none),
                        fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        color = if (none == 0) Color(0xFF2E7D32) else Color(0xFFB26A00)
                    )
                }

                Text(
                    uiT("في كل محادثة تُفتح اضغط زر الإرسال في واتساب ثم ارجع إلى هنا لتأكيد الإرسال."),
                    fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false).border(0.5.dp, Color(0xFFDDDDDD), RoundedCornerShape(10.dp)),
                ) {
                    items(infos) { (st, inf) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            when (inf.state) {
                                WaState.SENT -> Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(22.dp))
                                WaState.PENDING -> Icon(Icons.Default.Info, null, tint = Color(0xFFB26A00), modifier = Modifier.size(22.dp))
                                WaState.NONE -> Icon(Icons.Default.Warning, null, tint = Color(0xFFC62828), modifier = Modifier.size(22.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(st.name, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                when (inf.state) {
                                    WaState.SENT -> Text(uiT("أُرسل"), fontSize = 11.5.sp, color = Color(0xFF2E7D32))
                                    WaState.PENDING -> Text(uiT("لم يُرسل"), fontSize = 11.5.sp, color = Color(0xFFB26A00))
                                    WaState.NONE -> Text(uiT(inf.reason), fontSize = 11.5.sp, color = Color(0xFFC62828))
                                }
                            }
                            if (inf.state != WaState.NONE) {
                                WhatsAppMark(state = 1, size = 36.dp, onClick = { doSend(st, inf) })
                            }
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(0.5.dp).background(Color(0xFFEEEEEE)))
                    }
                }
            }
        }
    }

    confirm?.let { (st, num) ->
        GuardianConfirmDialog(student = st, term = term, number = num, owner = owner, onClose = { confirm = null })
    }
}

@Composable
internal fun CounterBox(label: String, value: Int, bg: Color, fg: Color, modifier: Modifier) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(10.dp)).background(bg).padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(label, fontSize = 12.sp, color = fg)
        Text(value.toString(), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = fg)
    }
}
