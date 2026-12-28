package com.example.ui.screens

import com.example.compat.*
import kotlinx.coroutines.IO

import androidx.compose.foundation.verticalScroll
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.ui.PrintDesign
import com.example.ui.PrintDesignPreview

/** معاينة حقيقية (نفس CSS الطباعة) لتصميم واحد، غير قابلة للتمرير. */
@Composable
private fun DesignPreview(kind: Int, design: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val (w, h) = PrintDesignPreview.size(kind)
    val html = remember(kind, design) { PrintDesignPreview.html(context, kind, design) }
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val heightDp = maxWidth * (h.toFloat() / w.toFloat())
        HtmlPreview(html = html, modifier = Modifier.fillMaxWidth().height(heightDp))
    }
}

/** إعدادات تصميم رأسيات اللوائح وإطارات الكشوف وشهادات التفوق، مع معاينة حقيقية لكل خيار. */
@Composable
fun PrintDesignDialog(onDismiss: () -> Unit, schoolName: String = "") {
    val context: Context = LocalContext.current
    var header by remember { mutableStateOf(PrintDesign.header) }
    var card by remember { mutableStateOf(PrintDesign.card) }
    var cert by remember { mutableStateOf(PrintDesign.cert) }

    // 0 = القائمة الرئيسية، 1 = رأسية اللوائح، 2 = الكشوف، 3 = شهادات التقدير
    var page by remember { mutableStateOf(0) }
    val schoolKey = remember(schoolName) { com.example.ui.DoubleSlips.arSchool(schoolName).trim() }
    var schoolFr by remember(schoolKey) { mutableStateOf(PrintDesign.schoolFrMap[schoolKey] ?: com.example.ui.BiHtml.translitName(schoolKey)) }
    var editSchool by remember { mutableStateOf(false) }
    if (editSchool) {
        var draft by remember { mutableStateOf(schoolFr) }
        AlertDialog(
            onDismissRequest = { editSchool = false },
            title = { Text("اسم المدرسة بالفرنسية", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("هذا الاسم سيظهر في رأسية اللوائح والكشوف. الكتابة التلقائية قد لا تكون صحيحة؛ صحّحها إن أردت.", fontSize = 12.sp)
                    Text("المدرسة بالعربية: $schoolKey", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = draft, onValueChange = { draft = it }, label = { Text("École") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    PrintDesign.saveSchoolFr(context, schoolKey, draft)
                    schoolFr = draft.trim().ifBlank { com.example.ui.BiHtml.translitName(schoolKey) }
                    editSchool = false
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { editSchool = false }) { Text("إبقاء كما هو") } }
        )
    }

    Dialog(
        onDismissRequest = { if (page != 0) page = 0 else onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(0.96f).fillMaxHeight(0.94f),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                if (page == 0) {
                    BiText(ar = "تصميم اللوائح والكشوف 🎨", fr = BiFr.of("تصميم اللوائح والكشوف 🎨"), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    BiText(
                        ar = "اختر ما تريد تغيير تصميمه. التصميم يغيّر الزخرفة فقط ولا يغيّر أي معلومة. «الوضع الأصلي» هو التلقائي ويمكن الرجوع إليه في أي وقت.",
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        MenuCard("رأسية اللوائح", PrintDesign.headerNames[header]) { page = 1 }
                        MenuCard("الكشوف", PrintDesign.cardNames[card]) { page = 2 }
                        MenuCard("شهادات التقدير", PrintDesign.certNames[(cert - 1).coerceIn(0, PrintDesign.certNames.lastIndex)]) { page = 3 }
                    }
                } else {
                    SectionTitle(
                        when (page) {
                            1 -> "رأسية اللوائح (تُطبَّق على كل اللوائح)"
                            2 -> "تصميم الكشوف (يُطبَّق على كل الكشوف)"
                            else -> "تصميم شهادات التقدير والتكريم"
                        }
                    )
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        when (page) {
                            1 -> {
                                itemsIndexed(PrintDesign.headerNames) { i, n ->
                                    OptionCard(n, header == i, onPick = { header = i; PrintDesign.save(context, header = i) }) {
                                        DesignPreview(0, i)
                                    }
                                }
                            }
                            2 -> itemsIndexed(PrintDesign.cardNames) { i, n ->
                                OptionCard(n, card == i, onPick = { card = i; PrintDesign.save(context, card = i) }) {
                                    DesignPreview(1, i)
                                }
                            }
                            else -> itemsIndexed(PrintDesign.certNames) { i, n ->
                                val idx = i + 1
                                OptionCard(n, cert == idx, onPick = { cert = idx; PrintDesign.save(context, cert = idx) }) {
                                    DesignPreview(2, idx)
                                }
                            }
                        }
                    }
                }
                Row(modifier = Modifier.align(Alignment.End)) {
                    if (page != 0) TextButton(onClick = { page = 0 }) { BiTextA(ar = "رجوع") }
                    TextButton(onClick = onDismiss) { BiTextA(ar = "تم") }
                }
            }
        }
    }
}

@Composable
private fun MenuCard(title: String, current: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.5.dp, MaterialTheme.colorScheme.primary, shape)
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        BiText(ar = title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        BiText(ar = "الحالي: $current", fontSize = 12.sp)
    }
}

@Composable
private fun SectionTitle(t: String) {
    Text(t, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun OptionCard(name: String, selected: Boolean, onPick: () -> Unit, preview: @Composable () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else Color(0xFFBBBBBB), shape)
            .clickable { onPick() }
            .padding(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = onPick)
            Text(name, fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
        }
        Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(Color.White)) {
            preview()
            Box(modifier = Modifier.matchParentSize().clickable { onPick() })
        }
    }
}
