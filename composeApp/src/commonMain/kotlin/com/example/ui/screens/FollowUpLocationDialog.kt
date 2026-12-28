package com.example.ui.screens

import kotlinx.coroutines.IO
import com.example.compat.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.planning.LessonPreparationRepository

/**
 * يبيّن مكان خانة تقويم الكفاية في دفتر المتابعة المسحوب من التطبيق:
 * المادة، المجال، رقم الكفاية، مع رسم يحاكي صفحة الدفتر وفيه الخانة مظلّلة.
 * (دون فتح دفتر المتابعة.)
 */
@Composable
fun FollowUpLocationDialog(
    catalog: List<LessonPreparationRepository.CompDiscipline>,
    discCode: String,
    sphereCode: String,
    kNum: Int,
    isFrench: Boolean,
    onDismiss: () -> Unit
) {
    val discIdx = catalog.indexOfFirst { it.code == discCode }
    val disc = catalog.getOrNull(discIdx)
    val sphIdx = disc?.spheres?.indexOfFirst { it.code == sphereCode } ?: -1
    val orange = Color(0xFFFF9800)
    val orangeLight = Color(0xFFFFE0B2)
    val line = Color(0xFF9E9E9E)

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(if (isFrench) "Fermer" else "إغلاق") } },
        title = {
            Text(
                if (isFrench) "📍 Où noter l'évaluation dans le cahier de suivi" else "📍 مكان خانة التقويم في دفتر المتابعة",
                fontWeight = FontWeight.Bold, fontSize = 15.sp
            )
        },
        text = {
            CompositionLocalProvider(LocalLayoutDirection provides (if (isFrench) LayoutDirection.Ltr else LayoutDirection.Rtl)) {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (disc == null || sphIdx < 0) {
                        Text(if (isFrench) "Emplacement introuvable." else "تعذّر تحديد مكان الخانة.", fontSize = 13.sp)
                    } else {
                        val chunkIdx = sphIdx / 3
                        val chunk = disc.spheres.chunked(3).getOrNull(chunkIdx).orEmpty()
                        val sp = disc.spheres[sphIdx]

                        // معلومات نصية
                        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFFFF3E0), border = BorderStroke(1.dp, orange)) {
                            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text((if (isFrench) "Matière : " else "المادة: ") + disc.label, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                Text((if (isFrench) "Sphère : " else "المجال: ") + sp.label, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                Text((if (isFrench) "Compétence : CB$kNum" else "الكفاية: ك$kNum (CB$kNum)"), fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // رسم يحاكي صفحة الدفتر
                        Text(
                            if (isFrench) "Aperçu de la page (la case colorée est à remplir) :" else "شكل الصفحة (الخانة الملوّنة هي مكان التسجيل):",
                            fontSize = 11.5.sp, fontWeight = FontWeight.Bold
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Column(
                            Modifier.fillMaxWidth().border(1.dp, Color.Black).background(Color.White).padding(4.dp),
                            verticalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            Text(
                                if (isFrench) "Cahier de suivi de classe" else "دفتر متابعة القسم",
                                fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                (if (isFrench) "Matière : " else "المادة: ") + disc.label,
                                fontSize = 9.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
                            )
                            // الصف الأول: المجالات
                            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                                Cell(0.6f, "", line, bold = true, h = 30)
                                Cell(2.0f, if (isFrench) "Élève" else "اسم التلميذ", line, bold = true, h = 30)
                                chunk.forEach { c ->
                                    val isT = c.code == sphereCode
                                    Cell(3f, c.label, line, bold = true, h = 30, bg = if (isT) orange else Color(0xFFEDE7F6), small = true)
                                }
                            }
                            // الصف الثاني: ك1 ك2 ك3
                            Row(Modifier.fillMaxWidth()) {
                                Cell(0.6f, if (isFrench) "N°" else "الرقم", line, bold = true, h = 22, small = true)
                                Cell(2.0f, "", line, h = 22)
                                chunk.forEach { c ->
                                    for (k in 1..3) {
                                        val isCol = c.code == sphereCode && k == kNum
                                        Cell(1f, "ك$k", line, bold = true, h = 22, bg = if (isCol) orange else Color(0xFFF5F5F5))
                                    }
                                }
                            }
                            // صفوف التلاميذ
                            for (r in 1..6) {
                                Row(Modifier.fillMaxWidth()) {
                                    Cell(0.6f, "$r", line, h = 24)
                                    Cell(2.0f, if (r == 1) (if (isFrench) "Nom…" else "اسم…") else "", line, h = 24)
                                    chunk.forEach { c ->
                                        for (k in 1..3) {
                                            val isCol = c.code == sphereCode && k == kNum
                                            Cell(1f, if (isCol && r == 1) "+ / −" else "", line, h = 24, bold = isCol, bg = if (isCol) orangeLight else Color.White, hl = isCol && r == 1)
                                        }
                                    }
                                }
                            }
                        }
                        }
                        Text(
                            if (isFrench) "Pour chaque élève, notez (+) s'il a acquis la compétence, sinon (−), dans la colonne colorée."
                            else "لكل تلميذ، ضع في العمود الملوّن (+) إن امتلك الكفاية، وإلا (−).",
                            fontSize = 11.5.sp, color = Color(0xFF424242)
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun RowScope.Cell(
    w: Float, text: String, line: Color, bold: Boolean = false, h: Int = 24,
    bg: Color = Color.White, small: Boolean = false, hl: Boolean = false
) {
    Box(
        Modifier.weight(w).height(h.dp).background(bg).border(0.6.dp, line)
            .let { if (hl) it.border(2.dp, Color(0xFFD84315)) else it },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text, fontSize = if (small) 8.sp else 9.5.sp, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.Center, maxLines = 2, lineHeight = 10.sp, color = if (hl) Color(0xFFD84315) else Color.Black
        )
    }
}
