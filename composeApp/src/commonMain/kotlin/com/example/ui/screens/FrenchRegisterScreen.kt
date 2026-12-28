package com.example.ui.screens

import kotlinx.coroutines.IO
import com.example.compat.*
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.models.ClassSection
import com.example.data.models.Student
import com.example.ui.HtmlReportHelper
import com.example.ui.TeacherViewModel
import com.example.ui.theme.BentoPrimary
import org.json.JSONObject

/**
 * نتائج «سجل معلم الفرنسية»: تُحفظ في هذا السجل فقط (لا علاقة لها بصفحة النتائج).
 * القيمة: رقم مثل "15.5" أو "GJ" (غائب بمبرر) أو "GN" (غائب بدون مبرر) أو فراغ.
 */
object FrenchRegisterStore {
    private const val PREFS = "french_register"
    private fun key(classId: Long) = "class_$classId"

    fun load(context: Context, classId: Long): Map<Long, Map<Int, String>> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(key(classId), null) ?: return emptyMap()
        return try {
            val o = JSONObject(raw)
            val out = HashMap<Long, Map<Int, String>>()
            o.keys().forEach { sid ->
                val t = o.getJSONObject(sid)
                val m = HashMap<Int, String>()
                t.keys().forEach { tk -> m[tk.toInt()] = t.getString(tk) }
                out[sid.toLong()] = m
            }
            out
        } catch (e: Exception) { emptyMap() }
    }

    fun save(context: Context, classId: Long, data: Map<Long, Map<Int, String>>) {
        val o = JSONObject()
        data.forEach { (sid, terms) ->
            val t = JSONObject()
            terms.forEach { (tk, v) -> if (v.isNotBlank()) t.put(tk.toString(), v) }
            if (t.length() > 0) o.put(sid.toString(), t)
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(key(classId), o.toString()).apply()
    }
}

private fun westernDigits(s: String): String = buildString {
    s.forEach { c ->
        append(when (c) {
            in '\u0660'..'\u0669' -> '0' + (c - '\u0660')
            in '\u06F0'..'\u06F9' -> '0' + (c - '\u06F0')
            '،', ',', '٫' -> '.'
            else -> c
        })
    }
}

private fun cleanMark(raw: String, max: Int): String {
    val t = westernDigits(raw).filter { it.isDigit() || it == '.' }
    val one = t.split('.').let { p -> if (p.size <= 1) t else p[0] + "." + p.drop(1).joinToString("").take(2) }
    val v = one.toDoubleOrNull()
    return if (v != null && v > max) max.toString() else one
}

private val TERM_AR = listOf("الفصل الأول", "الفصل الثاني", "الفصل الثالث")
private val TERM_FR = listOf("Trimestre 1", "Trimestre 2", "Trimestre 3")

@Composable
fun FrenchRegisterScreen(
    activeClass: ClassSection,
    students: List<Student>,
    maxPoints: Int,
    viewModel: TeacherViewModel,
    onClose: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    // ارتفاع شريط أزرار النظام: النافذة تمتد تحته فيُغطّي زر المشاركة، فنترك له هامشًا
    val navBarDp = remember {
        val r = context.resources
        val id = r.getIdentifier("navigation_bar_height", "dimen", "android")
        if (id > 0) with(r.displayMetrics) { (r.getDimensionPixelSize(id) / density).dp } else 48.dp
    }
    val sorted = remember(students) { students.sortedBy { it.id } }
    val data = remember { mutableStateMapOf<Long, Map<Int, String>>().apply { putAll(FrenchRegisterStore.load(context, activeClass.id)) } }
    var termSel by remember { mutableStateOf<Int?>(null) } // null = لم يُختر بعد، 1..3، أو 0 = كل الفصول
    val term = termSel ?: 1
    var showShare by remember { mutableStateOf(false) }

    fun set(sid: Long, t: Int, v: String) {
        val m = (data[sid] ?: emptyMap()).toMutableMap()
        if (v.isBlank()) m.remove(t) else m[t] = v
        data[sid] = m
        FrenchRegisterStore.save(context, activeClass.id, data)
    }
    fun filledCount(t: Int) = sorted.count { !data[it.id]?.get(t).isNullOrBlank() }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        FrenchRegisterContent(
            className = activeClass.name, students = sorted, maxPoints = maxPoints, data = data,
            termSel = termSel, onTermSel = { termSel = it }, onSet = { sid, t, v -> set(sid, t, v) },
            onShare = { showShare = true }, onClose = onClose, navBarDp = navBarDp
        )
    }

    if (showShare) {
        fun export(terms: List<Int>) {
            showShare = false
            if (terms.all { filledCount(it) == 0 }) {
                Toast.makeText(context, com.example.ui.utils.uiT("لا توجد نتائج مسجلة لهذا الاختيار بعد\nAucune note saisie pour ce choix"), Toast.LENGTH_LONG).show()
                return
            }
            val label = if (terms.size == 3) "الفصول_الثلاثة" else "الفصل_${terms[0]}"
            viewModel.runWithLoading("جاري تجهيز سجل الفرنسية... / Préparation du registre...") {
                val html = HtmlReportHelper.generateFrenchGradesEntryHtml(
                    context = context, className = activeClass.name, students = sorted, activeClass = activeClass,
                    frenchMaxPoints = maxPoints, viewModel = viewModel, filled = data.toMap(), terms = terms
                )
                HtmlReportHelper.shareHtmlAsPdf(context, html, "سجل_الفرنسية_${label}_قسم_${activeClass.name.replace(" ", "_")}.pdf")
            }
        }
        AlertDialog(
            onDismissRequest = { showShare = false },
            title = { Text("ماذا تشارك؟ / Que partager ?", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("يُرسل السجل إلى معلم العربية المسؤول عن الكشوف ليسجّل النتائج في صفحة النتائج.\nLe registre est envoyé à l'enseignant d'arabe responsable des relevés.", fontSize = 12.sp)
                    Button(onClick = { export(listOf(1, 2, 3)) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)) {
                        Text("الفصول الثلاثة معًا\nLes 3 trimestres", textAlign = TextAlign.Center, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    (1..3).forEach { t ->
                        OutlinedButton(onClick = { export(listOf(t)) }, modifier = Modifier.fillMaxWidth()) {
                            Text("${TERM_AR[t - 1]} فقط • ${TERM_FR[t - 1]} seulement", fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showShare = false }) { Text("إلغاء / Annuler") } }
        )
    }
}

/** محتوى الشاشة: كل شيء يُمرَّر عدا الشريط العلوي وزر المشاركة، فلا يختفي شيء مهما كان حجم الشاشة أو الخط. */
@Composable
internal fun FrenchRegisterContent(
    className: String,
    students: List<Student>,
    maxPoints: Int,
    data: Map<Long, Map<Int, String>>,
    termSel: Int?,
    onTermSel: (Int?) -> Unit,
    onSet: (Long, Int, String) -> Unit,
    onShare: () -> Unit,
    onClose: () -> Unit,
    navBarDp: androidx.compose.ui.unit.Dp
) {
    // نحدّ حجم الخط في هذه الشاشة حتى لا تلتهم الترويسة وزر المشاركة الشاشة كلها عند الخطوط الكبيرة جدًا
    val dens = androidx.compose.ui.platform.LocalDensity.current
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(dens.density, minOf(dens.fontScale, 1.1f))
    ) {
    val term = termSel ?: 1
    fun filledCount(t: Int) = students.count { !data[it.id]?.get(t).isNullOrBlank() }
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFFFFBFE)) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { if (termSel != null) onTermSel(null) else onClose() }, contentPadding = PaddingValues(8.dp)) { Text(if (termSel != null) "→" else "✕", fontSize = 22.sp, color = BentoPrimary) }
                Text("📝 سجل معلم الفرنسية", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BentoPrimary, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(48.dp))
            }
            Text("العلامة القصوى للفرنسية في هذا المستوى: $maxPoints\nNote maximale de français pour ce niveau : $maxPoints", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF21005D), textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().background(Color(0xFFE8DEF8)).padding(6.dp).testTag("fr_max_badge"))
            LazyColumn(Modifier.weight(1f).fillMaxWidth().testTag("fr_list"), verticalArrangement = Arrangement.spacedBy(6.dp), contentPadding = PaddingValues(bottom = 8.dp)) {
                item {
                    Text(
                        "نتائج هذا السجل لا تدخل في الكشوف إلا بعد تسجيلها في صفحة النتائج.\nLes notes de ce registre n'entrent dans les relevés qu'après leur saisie dans la page des résultats.",
                        fontSize = 10.sp, color = Color(0xFF49454F), textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().background(Color(0xFFF3EDF7)).padding(6.dp)
                    )
                }
                if (termSel == null) {
                    item {
                        Text("اختر الفصل أولًا\nChoisissez d'abord le trimestre", fontWeight = FontWeight.Bold, fontSize = 15.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(10.dp))
                    }
                    items((1..3).toList()) { t ->
                        Button(onClick = { onTermSel(t) }, modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).heightIn(min = 60.dp).testTag("fr_term_$t"), colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)) {
                            Text("${TERM_AR[t - 1]} • ${TERM_FR[t - 1]}\n${filledCount(t)} / ${students.size}", textAlign = TextAlign.Center, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    item {
                        OutlinedButton(onClick = { onTermSel(0) }, modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).heightIn(min = 60.dp).testTag("fr_term_all")) {
                            Text("عرض كل الفصول معًا\nAfficher tous les trimestres", textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    item {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                (1..3).forEach { t ->
                                    FilterChip(selected = term == t, onClick = { onTermSel(t) }, modifier = Modifier.weight(1f),
                                        label = { Text("الفصل $t\nT$t", fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) })
                                }
                            }
                            FilterChip(selected = term == 0, onClick = { onTermSel(0) }, modifier = Modifier.fillMaxWidth(),
                                label = { Text("كل الفصول • Tous les trimestres", fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) })
                        }
                    }
                    item {
                        Text(
                            if (term == 0) "كل الفصول • Tous les trimestres" else "${TERM_AR[term - 1]} • ${TERM_FR[term - 1]}  (${filledCount(term)}/${students.size})",
                            fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BentoPrimary, modifier = Modifier.padding(horizontal = 14.dp)
                        )
                    }
                    itemsIndexed(students, key = { _, s -> s.id }) { i, st ->
                        Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Color(0xFFCAC4D0)), modifier = Modifier.padding(horizontal = 10.dp)) {
                            Column(Modifier.fillMaxWidth().padding(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${i + 1}", fontWeight = FontWeight.Bold, color = BentoPrimary, modifier = Modifier.width(26.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(st.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        if (st.frenchName.isNotBlank()) Text(st.frenchName, fontSize = 11.sp, color = Color.DarkGray)
                                    }
                                    if (term != 0) MarkCell(data[st.id]?.get(term).orEmpty(), maxPoints, Modifier.width(150.dp)) { onSet(st.id, term, it) }
                                }
                                if (term == 0) {
                                    Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        (1..3).forEach { t ->
                                            Column(Modifier.weight(1f)) {
                                                Text("الفصل $t • T$t", fontSize = 10.sp, color = Color.Gray)
                                                MarkCell(data[st.id]?.get(t).orEmpty(), maxPoints, Modifier.fillMaxWidth()) { onSet(st.id, t, it) }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (termSel != null) {
                Button(
                    onClick = onShare,
                    modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 6.dp + navBarDp).testTag("fr_share_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF128C7E))
                ) { Text("💚 مشاركة السجل عبر واتساب\nPartager le registre par WhatsApp", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = Color.White, fontSize = 13.sp) }
            }
        }
    }
    }
}

/** خانة علامة مع قائمة الغياب (بمبرر / بدون مبرر). */
@Composable
private fun MarkCell(value: String, max: Int, modifier: Modifier, onChange: (String) -> Unit) {
    var menu by remember { mutableStateOf(false) }
    val absent = value == "GJ" || value == "GN"
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        if (absent) {
            OutlinedButton(onClick = { menu = true }, modifier = Modifier.weight(1f).height(44.dp), contentPadding = PaddingValues(2.dp)) {
                Text(if (value == "GJ") "غ م\nA.J" else "غ غ م\nA.N.J", fontSize = 10.sp, textAlign = TextAlign.Center, color = Color(0xFFC62828), fontWeight = FontWeight.Bold)
            }
        } else {
            OutlinedTextField(
                value = value, onValueChange = { onChange(cleanMark(it, max)) },
                modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(fontSize = 15.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                placeholder = { Text("—", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                suffix = { Text("/$max", fontSize = 11.sp, color = Color.Gray) }
            )
        }
        Box {
            TextButton(onClick = { menu = true }, contentPadding = PaddingValues(0.dp), modifier = Modifier.width(32.dp)) { Text("⋮", fontSize = 18.sp, color = BentoPrimary) }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text("علامة / Note") }, onClick = { menu = false; onChange("") })
                DropdownMenuItem(text = { Text("غائب بمبرر / Absent justifié") }, onClick = { menu = false; onChange("GJ") })
                DropdownMenuItem(text = { Text("غائب بدون مبرر / Absent non justifié") }, onClick = { menu = false; onChange("GN") })
            }
        }
    }
}
