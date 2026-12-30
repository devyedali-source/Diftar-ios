package com.example.ui

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.compat.PlatformApi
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.models.Student
import com.example.ui.components.PrincipalSignatureGateDialog
import com.example.ui.utils.uiT
import com.example.ui.utils.uiTf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * حزمة كشوف للتوقيع: يجهّزها تطبيق المعلم (بعد اشتراكه وتفعيل الفصل) ويرسلها للمدير عبر واتساب.
 * المدير لا ينتج أي كشف ولا يحسب شيئًا: يضع ختمه وتوقيعه على كشوف جاهزة ويرسلها إلى الأولياء.
 *
 * ختم الأصالة: أي تعديل على محتوى الحزمة بعد خروجها من تطبيق المعلم يُبطلها، فلا يقبلها تطبيق المدير.
 * المفتاح داخل التطبيق نفسه، لذلك الحماية تمنع التعديل العابر لا التزوير المتعمّد بهندسة عكسية.
 */
object DirectorPack {
    private const val KEY = "dk-pack-v1|sharaf-ikhaa-adl|"

    class Entry(val name: String, val schoolId: String, val nationalId: String, val phone: String, val html: String)

    class Pack(
        val id: String, val school: String, val className: String, val term: Int, val year: String,
        val created: Long, val entries: List<Entry>
    )

    class Meta(val id: String, val school: String, val className: String, val term: Int, val year: String, val count: Int, val at: Long)

    private fun seal(school: String, cls: String, term: Int, year: String, created: Long, entries: List<Entry>): String {
        val sb = StringBuilder(KEY)
        sb.append(school).append('\u0001').append(cls).append('\u0001').append(term).append('\u0001')
            .append(year).append('\u0001').append(created).append('\u0001')
        for (e in entries) {
            sb.append(e.name).append('\u0001').append(e.schoolId).append('\u0001').append(e.nationalId).append('\u0001')
                .append(e.phone).append('\u0001').append(e.html).append('\u0002')
        }
        val md = java.security.MessageDigest.getInstance("SHA-256")
        val d = md.digest(sb.toString().encodeToByteArray())
        return d.joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') }
    }

    fun termLabel(term: Int): String = when (term) {
        1 -> "الفصل الأول"
        2 -> "الفصل الثاني"
        3 -> "الفصل الثالث"
        4 -> "الفصل الأخير فقط"
        else -> "الفصل $term"
    }

    fun toJson(school: String, cls: String, term: Int, year: String, entries: List<Entry>): String {
        val created = System.currentTimeMillis()
        val arr = JSONArray()
        for (e in entries) {
            arr.put(JSONObject().put("n", e.name).put("s", e.schoolId).put("g", e.nationalId).put("p", e.phone).put("h", e.html))
        }
        return JSONObject()
            .put("v", 1).put("type", "dk-pack")
            .put("school", school).put("cls", cls).put("term", term).put("year", year).put("created", created)
            .put("seal", seal(school, cls, term, year, created, entries))
            .put("students", arr)
            .toString()
    }

    /** null إن لم يكن الملف حزمة صادرة من تطبيق المعلم أو عُدّل بعد خروجه. */
    fun parse(text: String): Pack? {
        return try {
            val o = JSONObject(text)
            if (o.optString("type") != "dk-pack" || o.optInt("v", 0) != 1) return null
            val school = o.optString("school")
            val cls = o.optString("cls")
            val term = o.optInt("term", 0)
            val year = o.optString("year")
            val created = o.optLong("created", 0L)
            val arr = o.getJSONArray("students")
            val entries = ArrayList<Entry>()
            for (i in 0 until arr.length()) {
                val s = arr.getJSONObject(i)
                entries.add(Entry(s.optString("n"), s.optString("s"), s.optString("g"), s.optString("p"), s.optString("h")))
            }
            if (term !in 1..4 || entries.isEmpty()) return null
            val sl = seal(school, cls, term, year, created, entries)
            if (sl != o.optString("seal")) return null
            Pack(sl.take(16), school, cls, term, year, created, entries)
        } catch (e: Throwable) {
            null
        }
    }

    // ---------- التخزين على جهاز المدير ----------

    private fun dir(): String {
        val d = PlatformApi.filesDir() + "/director_packs"
        PlatformApi.makeDirs(d)
        return d
    }

    fun save(context: Context, pack: Pack, raw: String) {
        try {
            PlatformApi.writeFile(dir() + "/" + pack.id + ".json", raw.encodeToByteArray())
            val m = JSONObject().put("school", pack.school).put("cls", pack.className).put("term", pack.term)
                .put("year", pack.year).put("count", pack.entries.size).put("at", System.currentTimeMillis())
            PlatformApi.writeFile(dir() + "/" + pack.id + ".meta", m.toString().encodeToByteArray())
        } catch (_: Throwable) {}
    }

    fun list(context: Context): List<Meta> {
        val out = ArrayList<Meta>()
        try {
            for (name in PlatformApi.listFiles(dir())) {
                if (!name.endsWith(".meta")) continue
                try {
                    val o = JSONObject((PlatformApi.readFile(dir() + "/" + name) ?: ByteArray(0)).decodeToString())
                    out.add(Meta(name.removeSuffix(".meta"), o.optString("school"), o.optString("cls"), o.optInt("term"), o.optString("year"), o.optInt("count"), o.optLong("at")))
                } catch (_: Throwable) {}
            }
        } catch (_: Throwable) {}
        return out.sortedByDescending { it.at }
    }

    fun load(context: Context, id: String): Pack? {
        return try {
            val b = PlatformApi.readFile(dir() + "/" + id + ".json") ?: return null
            parse(b.decodeToString())
        } catch (_: Throwable) { null }
    }

    fun delete(context: Context, id: String) {
        try {
            PlatformApi.deleteFile(dir() + "/" + id + ".json")
            PlatformApi.deleteFile(dir() + "/" + id + ".meta")
            PlatformApi.deleteFile(dir() + "/" + id + ".nums")
        } catch (_: Throwable) {}
    }

    /** أرقام كتبها المدير بيده لهذه الحزمة (فهرس التلميذ في الحزمة ← الرقم). */
    fun loadNumbers(context: Context, id: String): Map<Int, String> {
        return try {
            val b = PlatformApi.readFile(dir() + "/" + id + ".nums") ?: return emptyMap()
            numbersFrom(b.decodeToString())
        } catch (_: Throwable) { emptyMap() }
    }

    fun setNumber(context: Context, id: String, index: Int, number: String?) {
        try {
            val cur = HashMap(loadNumbers(context, id))
            if (number == null) cur.remove(index) else cur[index] = number
            PlatformApi.writeFile(dir() + "/" + id + ".nums", numbersTo(cur).encodeToByteArray())
        } catch (_: Throwable) {}
    }

    private fun numbersFrom(text: String): Map<Int, String> {
        val o = JSONObject(text)
        val m = HashMap<Int, String>()
        for (k in o.keys()) {
            val i = k.toIntOrNull() ?: continue
            val v = o.optString(k)
            if (v.isNotBlank()) m[i] = v
        }
        return m
    }

    private fun numbersTo(m: Map<Int, String>): String {
        val o = JSONObject()
        for ((k, v) in m) o.put(k.toString(), v)
        return o.toString()
    }

    /** المعلم يرسل الحزمة (ملف) إلى المدير عبر ورقة المشاركة. */
    fun share(context: Context, json: String, fileName: String) {
        try {
            val out = PlatformApi.cacheDir() + "/director_pack_out"
            PlatformApi.makeDirs(out)
            val path = out + "/" + fileName.replace(Regex("[\\\\/:*?\"<>|]"), "_")
            PlatformApi.writeFile(path, json.encodeToByteArray())
            PlatformApi.shareFile(path, "application/json")
        } catch (e: Exception) {
            Toast.makeText(context, uiT("تعذّر تجهيز الملف"), Toast.LENGTH_LONG).show()
        }
    }

    /** يقرأ ملف الحزمة الذي اختاره المدير. */
    fun readPicked(context: Context, uri: android.net.Uri): String? = try {
        context.contentResolver.openInputStream(uri)?.use { it.readBytes().decodeToString() }
    } catch (_: Throwable) { null }
}

/** نافذة «لوحة المدير»: زران، ووثائق المدير كما هي، وتوقيع الكشوفات لمن يرسل الكشوف عبر واتساب. */
@Composable
fun DirectorPanelDialog(onDocs: () -> Unit, onSign: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(uiT("🗂️ لوحة المدير"), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onDocs, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Text(uiT("🗂️ وثائق المدير"), fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onSign, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                ) {
                    Text(uiT("📤 إرسال الكشوف للأولياء على الواتساب"), color = Color.White, fontWeight = FontWeight.Bold)
                }
                Text(
                    uiT("هذا الزر خاص بمن لا ينتج كشوفًا ورقية. على المدير تسجيل أرقام واتساب الأولياء ليرسل إليهم جميع الكشوف، فيصل كل وكيل كشف أبنائه. ويمكنه أيضًا رفع ملف كشوف أنتجه معلم يعمل على تطبيقه وأرسله إلى المدير، ليرفعه هنا ويوقّعها ويرسلها إلى الوكلاء."),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            OutlinedButton(onClick = onDismiss) { Text(uiT("إغلاق")) }
        }
    )
}

/** نافذة «توقيع الكشوفات»: استيراد حزمة من المعلم، وقائمة الحزم المستوردة. */
@Composable
fun DirectorSigningDialog(viewModel: TeacherViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var tick by remember { mutableStateOf(0) }
    var openId by remember { mutableStateOf<String?>(null) }
    var deleteId by remember { mutableStateOf<String?>(null) }
    @Suppress("UNUSED_VARIABLE") val t = tick
    val packs = DirectorPack.list(context)

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val text = withContext(Dispatchers.IO) { DirectorPack.readPicked(context, uri) }
            val pack = if (text == null) null else DirectorPack.parse(text)
            if (pack == null || text == null) {
                Toast.makeText(context, uiT("الملف ليس حزمة كشوف صادرة من تطبيق المعلم، أو تغيّر بعد إرساله."), Toast.LENGTH_LONG).show()
            } else {
                withContext(Dispatchers.IO) { DirectorPack.save(context, pack, text) }
                tick++
                openId = pack.id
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
                    Text(uiT("📤 إرسال الكشوف للأولياء على الواتساب"), fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(24.dp).clickable { onDismiss() })
                }
                Text(
                    uiT("خاص بمن لا ينتج كشوفًا ورقية: سجّل أرقام واتساب الأولياء لإرسال جميع الكشوف إليهم. ويمكنك رفع ملف كشوف أنتجه معلم يعمل على تطبيقه وأرسله إليك."),
                    fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = { picker.launch(arrayOf("*/*")) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) { Text(uiT("📥 استيراد حزمة كشوف من المعلم"), fontWeight = FontWeight.Bold) }

                if (packs.isEmpty()) {
                    Text(uiT("لا توجد حزم كشوف بعد."), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f, fill = false).border(0.5.dp, Color(0xFFDDDDDD), RoundedCornerShape(10.dp))
                    ) {
                        items(packs) { m ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { openId = m.id }.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.className, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(uiT(DirectorPack.termLabel(m.term)) + " — " + uiTf("{0} تلميذ", m.count) + if (m.year.isNotBlank()) " — ${m.year}" else "", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (m.school.isNotBlank()) Text(m.school, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Icon(Icons.Default.Close, contentDescription = null, tint = Color(0xFFC62828), modifier = Modifier.size(22.dp).clickable { deleteId = m.id })
                            }
                            Box(modifier = Modifier.fillMaxWidth().height(0.5.dp).background(Color(0xFFEEEEEE)))
                        }
                    }
                }
            }
        }
    }

    deleteId?.let { id ->
        AlertDialog(
            onDismissRequest = { deleteId = null },
            title = { Text(uiT("حذف هذه الحزمة؟"), fontWeight = FontWeight.Bold) },
            text = { Text(uiT("تُحذف الحزمة وحالة الإرسال المسجلة لها.")) },
            confirmButton = {
                Button(
                    onClick = { DirectorPack.delete(context, id); deleteId = null; tick++ },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                ) { Text(uiT("حذف"), color = Color.White) }
            },
            dismissButton = { OutlinedButton(onClick = { deleteId = null }) { Text(uiT("إلغاء")) } }
        )
    }

    openId?.let { id ->
        DirectorPackDialog(viewModel = viewModel, packId = id, onDismiss = { openId = null })
    }
}

private class DRow(val index: Int, val st: Student, val source: String, val blocked: Boolean, val reason: String?)

private fun idKey(s: String): String = s.filter { it.isLetterOrDigit() }

/** يوحّد كتابة الاسم العربي للمقارنة: بلا تشكيل، وألف وياء وتاء مربوطة موحّدة. */
private fun nameTokens(s: String): Set<String> {
    val sb = StringBuilder()
    for (ch in s) {
        when {
            ch == '\u0640' || ch in '\u064B'..'\u065F' -> {}
            ch == 'أ' || ch == 'إ' || ch == 'آ' -> sb.append('ا')
            ch == 'ى' -> sb.append('ي')
            ch == 'ة' -> sb.append('ه')
            ch.isLetter() -> sb.append(ch.lowercaseChar())
            else -> sb.append(' ')
        }
    }
    return sb.toString().split(' ').filter { it.length >= 2 }.toSet()
}

/**
 * حاجز أمان إضافي (لا يُستعمل للمطابقة أبدًا): إذا تطابق الرقم المدرسي أو الوطني لكن الاسمين لا يشتركان
 * في أي كلمة فالأرجح أن أحد الرقمين مكتوب خطأً، فلا يُستعمل رقم الوكيل المسجل عند المدير.
 */
private fun namesAgree(a: String, b: String): Boolean {
    val x = nameTokens(a)
    val y = nameTokens(b)
    return x.isEmpty() || y.isEmpty() || x.any { it in y }
}

/**
 * نافذة حزمة واحدة: عدّادات الإرسال، وقائمة التلاميذ بحالة كل واحد، وزر الإرسال التالي.
 *
 * رقم الوكيل: ما سجّله المدير عنده أولًا (مطابقة بالرقم المدرسي ثم الوطني فقط، ولا مطابقة بالاسم أبدًا)،
 * ثم رقم المعلم من الحزمة، وإلا فلا واتساب. تلميذ بلا رقم مدرسي ولا وطني لا يُرسل له كشف.
 */
@Composable
fun DirectorPackDialog(viewModel: TeacherViewModel, packId: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    @Suppress("UNUSED_VARIABLE") val v = ParentWhatsApp.version
    val pack = remember(packId) { DirectorPack.load(context, packId) }
    if (pack == null) {
        AlertDialog(
            onDismissRequest = onDismiss,
            text = { Text(uiT("تعذّر فتح هذه الحزمة. استوردها من جديد.")) },
            confirmButton = { OutlinedButton(onClick = onDismiss) { Text(uiT("إغلاق")) } }
        )
        return
    }
    val myStudents by viewModel.students.collectAsState()
    val dirOwner = ParentWhatsApp.ownerOf(viewModel)
    val owner = "dirpack_$packId"
    var confirm by remember { mutableStateOf<Pair<Student, String>?>(null) }
    var busy by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf(0) }
    var afterSign by remember { mutableStateOf<(() -> Unit)?>(null) }

    var numTick by remember { mutableStateOf(0) }
    val overrides = remember(packId, numTick) { DirectorPack.loadNumbers(context, packId) }
    var editRow by remember { mutableStateOf<DRow?>(null) }
    val rows = remember(pack, myStudents, v, overrides) {
        pack.entries.mapIndexed { i, e ->
            val blocked = e.schoolId.isBlank() && e.nationalId.isBlank()
            var number: String? = null
            var source = ""
            var reason: String? = null
            val typed = overrides[i]?.let { ParentWhatsApp.normalize(it) }
            if (!blocked && typed != null) {
                // رقم كتبه المدير بيده: له الأولوية على كل شيء
                number = typed; source = "من عندك"
            } else if (!blocked) {
                val found: Student? = run {
                    val bySchool = if (e.schoolId.isNotBlank())
                        myStudents.filter { it.schoolId.isNotBlank() && idKey(it.schoolId) == idKey(e.schoolId) } else emptyList()
                    val list = if (bySchool.isNotEmpty()) bySchool
                    else if (e.nationalId.isNotBlank()) myStudents.filter { it.nationalId.isNotBlank() && idKey(it.nationalId) == idKey(e.nationalId) }
                    else emptyList()
                    list.maxByOrNull { it.id }
                }
                val mine: Student? = if (found != null && namesAgree(found.name, e.name)) found else null
                val teacherNum = ParentWhatsApp.normalize(e.phone)
                if (mine != null && ParentWhatsApp.isNoneChosen(context, dirOwner, mine)) {
                    // قرار المدير: لا واتساب عند هذا الوكيل
                    reason = "لا واتساب عند هذا الوكيل"
                } else {
                    val own = if (mine != null) ParentWhatsApp.chosenNumber(context, dirOwner, mine) else null
                    if (own != null) {
                        number = own; source = "من عندك"
                    } else if (teacherNum != null) {
                        if (mine != null && ParentWhatsApp.isBad(context, dirOwner, mine, teacherNum)) reason = "الرقم ليس عليه واتساب"
                        else { number = teacherNum; source = "من المعلم" }
                    }
                }
            }
            val st = Student(
                id = -(i + 1).toLong(), name = e.name, classId = 0L,
                schoolId = e.schoolId, nationalId = e.nationalId,
                parentPhone1 = if (blocked) "" else (number ?: "")
            )
            DRow(i, st, source, blocked, reason)
        }
    }
    val infos = rows.map {
        it to (if (it.blocked) WaInfo(WaState.NONE, null, "بلا رقم مدرسي ولا وطني: صحّحه عند المعلم")
        else if (it.reason != null) WaInfo(WaState.NONE, null, it.reason)
        else ParentWhatsApp.info(context, owner, it.st, pack.term))
    }
    val sent = infos.count { it.second.state == WaState.SENT }
    val pending = infos.count { it.second.state == WaState.PENDING }
    val noId = infos.count { it.first.blocked }
    val noWa = infos.count { it.second.state == WaState.NONE && !it.first.blocked }
    val total = infos.size
    val next = infos.firstOrNull { it.second.state == WaState.PENDING }
    val shown = when (filter) {
        1 -> infos.filter { it.second.state == WaState.NONE && !it.first.blocked }
        2 -> infos.filter { it.first.blocked }
        else -> infos
    }

    val send: (DRow, WaInfo) -> Unit = { r, inf ->
        val num = inf.number
        if (num != null && !busy) {
            val doIt = {
                busy = true
                val html = HtmlReportHelper.applyDirectorStamp(viewModel, pack.entries[r.index].html)
                val safe = r.st.name.replace(Regex("[\\\\/:*?\"<>|]"), "_")
                HtmlReportHelper.shareHtmlAsPdf(context, html, "كشف_${safe}_الفصل_${pack.term}.pdf", false, num) { ok ->
                    busy = false
                    if (ok) confirm = r.st to num
                }
            }
            if (viewModel.principalSignatureReady) doIt() else afterSign = doIt
        }
    }

    if (afterSign != null) {
        PrincipalSignatureGateDialog(
            viewModel = viewModel,
            onDone = { val a = afterSign; afterSign = null; a?.invoke() },
            onCancel = { afterSign = null }
        )
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            modifier = Modifier.fillMaxWidth(0.96f).heightIn(max = 680.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(pack.className, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(uiT(DirectorPack.termLabel(pack.term)), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(24.dp).clickable { onDismiss() })
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CounterBox(uiT("أُرسل"), sent, Color(0xFFE8F5E9), Color(0xFF2E7D32), Modifier.weight(1f))
                    CounterBox(uiT("بقي"), pending, Color(0xFFFFF8E1), Color(0xFFB26A00), Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CounterBox(uiT("بلا واتساب"), noWa, Color(0xFFFFEBEE), Color(0xFFC62828), Modifier.weight(1f))
                    CounterBox(uiT("بلا رقم مدرسي أو وطني"), noId, Color(0xFFFFEBEE), Color(0xFFC62828), Modifier.weight(1f))
                }
                Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFE0E0E0))) {
                    val frac = if (total == 0) 0f else (sent.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                    if (frac > 0f) Box(modifier = Modifier.fillMaxWidth(frac).height(8.dp).background(Color(0xFF2E7D32)))
                }

                if (next != null) {
                    Button(
                        onClick = { send(next.first, next.second) },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            uiTf("توقيع وإرسال الكشف التالي: {0}", next.first.st.name),
                            color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        if (noWa == 0 && noId == 0) uiT("وصلت الكشوف إلى جميع الأولياء ✓")
                        else uiTf("أُرسلت كل الكشوف الممكنة. بقي {0} تلميذ بلا واتساب و{1} بلا رقم مدرسي أو وطني.", noWa, noId),
                        fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        color = if (noWa == 0 && noId == 0) Color(0xFF2E7D32) else Color(0xFFB26A00)
                    )
                }

                Text(
                    uiT("يوضع ختمك وتوقيعك على كل كشف تلقائيًا. في كل محادثة تُفتح اضغط زر الإرسال في واتساب ثم ارجع إلى هنا لتأكيد الإرسال."),
                    fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    uiT("اضغط اسم التلميذ لكتابة رقم الوكيل أو تصحيحه."),
                    fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val labels = listOf("الكل", "بلا واتساب", "بلا رقم تعريف")
                    labels.forEachIndexed { i, lb ->
                        if (filter == i) Button(onClick = { filter = i }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) { Text(uiT(lb), fontSize = 11.sp, maxLines = 1) }
                        else OutlinedButton(onClick = { filter = i }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) { Text(uiT(lb), fontSize = 11.sp, maxLines = 1) }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false).border(0.5.dp, Color(0xFFDDDDDD), RoundedCornerShape(10.dp)),
                ) {
                    items(shown) { (r, inf) ->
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
                            Column(
                                modifier = Modifier.weight(1f).clickable {
                                    if (r.blocked) Toast.makeText(context, uiT("لا يمكن تعديل رقم تلميذ بلا رقم مدرسي أو وطني. صحّحه عند المعلم."), Toast.LENGTH_LONG).show()
                                    else editRow = r
                                }
                            ) {
                                Text(r.st.name, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                when (inf.state) {
                                    WaState.SENT -> Text(uiT("تم الإرسال إلى الوكيل"), fontSize = 11.5.sp, color = Color(0xFF2E7D32))
                                    WaState.PENDING -> Text(uiT("لم يُرسل"), fontSize = 11.5.sp, color = Color(0xFFB26A00))
                                    WaState.NONE -> Text(uiT(inf.reason), fontSize = 11.5.sp, color = Color(0xFFC62828))
                                }
                                if (inf.number != null && r.source.isNotEmpty()) {
                                    Text(inf.number + " — " + uiT(r.source), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (inf.state != WaState.NONE) {
                                WhatsAppMark(state = 1, size = 36.dp, onClick = { send(r, inf) })
                            } else if (!r.blocked && r.reason == null && inf.number != null) {
                                OutlinedButton(
                                    onClick = { ParentWhatsApp.setBad(context, owner, r.st, inf.number, false) },
                                    shape = RoundedCornerShape(10.dp)
                                ) { Text(uiT("إعادة المحاولة"), fontSize = 11.sp, maxLines = 1) }
                            }
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(0.5.dp).background(Color(0xFFEEEEEE)))
                    }
                }
            }
        }
    }

    confirm?.let { (st, num) ->
        GuardianConfirmDialog(student = st, term = pack.term, number = num, owner = owner, onClose = { confirm = null })
    }

    editRow?.let { r ->
        var text by remember(r.index) { mutableStateOf(overrides[r.index] ?: "") }
        AlertDialog(
            onDismissRequest = { editRow = null },
            title = { Text(r.st.name, fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(uiT("اكتب رقم واتساب وليّ الأمر (8 أرقام)"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = text, onValueChange = { text = it },
                        singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val n = ParentWhatsApp.normalize(text)
                    if (n == null) {
                        Toast.makeText(context, uiT("اكتب رقمًا صحيحًا (8 أرقام)"), Toast.LENGTH_SHORT).show()
                    } else {
                        DirectorPack.setNumber(context, packId, r.index, n)
                        ParentWhatsApp.setBad(context, owner, r.st, n, false)
                        numTick++
                        editRow = null
                    }
                }) { Text(uiT("حفظ")) }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (overrides.containsKey(r.index)) {
                        OutlinedButton(onClick = {
                            DirectorPack.setNumber(context, packId, r.index, null)
                            numTick++
                            editRow = null
                        }) { Text(uiT("حذف الرقم المعدّل"), fontSize = 12.sp) }
                    }
                    OutlinedButton(onClick = { editRow = null }) { Text(uiT("إلغاء")) }
                }
            }
        )
    }
}
