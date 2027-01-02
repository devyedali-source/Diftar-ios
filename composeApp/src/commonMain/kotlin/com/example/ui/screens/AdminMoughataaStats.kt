package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.TeacherViewModel
import com.example.ui.theme.BentoGrayOutline
import com.example.ui.theme.BentoLightLavender
import com.example.ui.theme.BentoPrimary
import com.example.ui.theme.BentoPrimaryDesc
import com.example.ui.theme.BentoSecondaryContainer
import com.example.ui.theme.BentoText

private data class MoughataaRow(val wilaya: String, val moughataa: String, val classes: Int, val activated: Int)

/** صفحة «المقاطعات» في لوحة مدير الأقسام: عدد الأقسام في كل مقاطعة، مرتّبة من الأكثر إلى الأقل. */
@Composable
fun AdminMoughataaStatsTab(viewModel: TeacherViewModel) {
    val allClasses by viewModel.allClassesForStats.collectAsState()
    val currentYear = remember { normalizeAcademicYear(viewModel.getAutomaticAcademicYear()) }
    var yearFilter by remember { mutableStateOf(currentYear) }
    val years = remember(allClasses, currentYear) {
        (allClasses.map { normalizeAcademicYear(it.academicYear) } + currentYear).distinct().sorted()
    }
    LaunchedEffect(Unit) { viewModel.loadStatsData() }

    val filtered = remember(allClasses, yearFilter) {
        if (yearFilter == "الكل") allClasses else allClasses.filter { normalizeAcademicYear(it.academicYear) == yearFilter }
    }
    val rows = remember(filtered) {
        filtered
            .groupBy {
                val w = it.wilaya.trim().ifBlank { "غير محددة" }
                val m = it.moughataa.trim().ifBlank { "غير محددة" }
                w to m
            }
            .map { (key, list) ->
                MoughataaRow(
                    wilaya = key.first,
                    moughataa = key.second,
                    classes = list.size,
                    activated = list.count { c -> c.isTermUnlocked(2) || c.isTermUnlocked(3) || c.isTermUnlocked(4) }
                )
            }
            .sortedWith(compareByDescending<MoughataaRow> { it.classes }.thenByDescending { it.activated }.thenBy { it.moughataa })
    }

    Card(
        modifier = Modifier.fillMaxWidth().border(1.dp, BentoGrayOutline, RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("🗺️ إحصائيات الأقسام حسب المقاطعات", fontSize = 15.sp, fontWeight = FontWeight.Black, color = BentoPrimary)
            Text(
                if (yearFilter == "الكل") "لجميع السنوات الدراسية، مرتّبة من الأكثر أقسامًا إلى الأقل."
                else "للسنة الدراسية \u2066$yearFilter\u2069، مرتّبة من الأكثر أقسامًا إلى الأقل.",
                fontSize = 11.sp, color = BentoPrimaryDesc
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                item {
                    val sel = yearFilter == "الكل"
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(20.dp))
                            .background(if (sel) BentoPrimary else BentoLightLavender)
                            .clickable { yearFilter = "الكل" }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) { Text("كل السنوات الدراسية", color = if (sel) Color.White else BentoText, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                }
                items(years) { y ->
                    val sel = yearFilter == y
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(20.dp))
                            .background(if (sel) BentoPrimary else BentoLightLavender)
                            .clickable { yearFilter = y }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) { Text(y, color = if (sel) Color.White else BentoText, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                }
            }

            if (rows.isEmpty()) {
                Text("لا توجد أقسام مسجّلة لهذه السنة.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 8.dp))
            } else {
                Column(modifier = Modifier.fillMaxWidth().border(1.dp, BentoGrayOutline, RoundedCornerShape(12.dp)).clip(RoundedCornerShape(12.dp))) {
                    Row(
                        modifier = Modifier.fillMaxWidth().background(BentoSecondaryContainer).padding(vertical = 8.dp, horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("#", modifier = Modifier.weight(0.4f), fontSize = 11.sp, fontWeight = FontWeight.Black, color = BentoText, textAlign = TextAlign.Center)
                        Text("المقاطعة", modifier = Modifier.weight(2.2f), fontSize = 11.sp, fontWeight = FontWeight.Black, color = BentoText)
                        Text("الأقسام", modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.Black, color = BentoText, textAlign = TextAlign.Center)
                        Text("المفعّلة", modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.Black, color = BentoText, textAlign = TextAlign.Center)
                    }
                    rows.forEachIndexed { i, r ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .background(if (i % 2 == 1) BentoLightLavender.copy(alpha = 0.15f) else Color.White)
                                .padding(vertical = 9.dp, horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${i + 1}", modifier = Modifier.weight(0.4f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BentoPrimaryDesc, textAlign = TextAlign.Center)
                            Column(modifier = Modifier.weight(2.2f)) {
                                Text(r.moughataa, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BentoText)
                                Text(r.wilaya, fontSize = 10.sp, color = BentoPrimaryDesc)
                            }
                            Text("${r.classes}", modifier = Modifier.weight(1f), fontSize = 14.sp, fontWeight = FontWeight.Black, color = BentoPrimary, textAlign = TextAlign.Center)
                            Text("${r.activated}", modifier = Modifier.weight(1f), fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color(0xFF2E7D32), textAlign = TextAlign.Center)
                        }
                        if (i < rows.lastIndex) HorizontalDivider(color = BentoGrayOutline.copy(alpha = 0.4f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().background(BentoSecondaryContainer).padding(vertical = 9.dp, horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("", modifier = Modifier.weight(0.4f))
                        Text("المجموع", modifier = Modifier.weight(2.2f), fontSize = 12.sp, fontWeight = FontWeight.Black, color = BentoText)
                        Text("${rows.sumOf { it.classes }}", modifier = Modifier.weight(1f), fontSize = 14.sp, fontWeight = FontWeight.Black, color = BentoPrimary, textAlign = TextAlign.Center)
                        Text("${rows.sumOf { it.activated }}", modifier = Modifier.weight(1f), fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color(0xFF2E7D32), textAlign = TextAlign.Center)
                    }
                }
                Text("«المفعّلة» = الأقسام التي فُعّل لها الفصل الثاني أو الثالث أو الأخير (الفصل الأول مجاني للجميع).", fontSize = 10.sp, color = Color.Gray)
            }
            Spacer(Modifier.height(2.dp))
        }
    }
}
