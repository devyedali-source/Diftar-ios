package com.example.ui.screens

import kotlinx.coroutines.IO
import com.example.compat.*
import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.BiHtml
import com.example.ui.utils.uiT

/** معاينة حقيقية مصغّرة (نفس محرّك الترجمة) لشكل الدفتر مع الترجمة أو بدونها. */
@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun TranslationSample(withTranslation: Boolean) {
    val html = remember(withTranslation) { BiHtml.sampleHtml(withTranslation) }
    BoxWithConstraints(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp))) {
        val heightDp = maxWidth * (185f / 420f)
        AndroidView(
            modifier = Modifier.fillMaxWidth().height(heightDp),
            factory = { ctx ->
                WebView(ctx).apply {
                    setBackgroundColor(android.graphics.Color.WHITE)
                    isVerticalScrollBarEnabled = false
                    isHorizontalScrollBarEnabled = false
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = true
                    settings.javaScriptEnabled = false
                    setOnTouchListener { _, _ -> true }
                    loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                }
            },
            update = { it.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null) }
        )
    }
}

/** تظهر قبل سحب الدفتر: يختار المستخدم أن يُسحب الدفتر مع الترجمة الفرنسية أو بدونها، وأمامه صورة توضح الفرق. */
@Composable
fun TranslationChoiceDialog(
    onPick: (withTranslation: Boolean, withSaturday: Boolean) -> Unit,
    onDismiss: () -> Unit,
    askSaturday: Boolean = false
) {
    var sat by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(uiT("هل تريد سحب الدفتر مع الترجمة؟"), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (askSaturday) {
                    Row(
                        Modifier.fillMaxWidth().clickable { sat = !sat },
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Checkbox(checked = sat, onCheckedChange = { sat = it })
                        Text(uiT("إضافة يوم السبت إلى الدفتر"), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text(uiT("الترجمة تضيف الفرنسية تحت العربية في الرأسية والعناوين. اضغط على الشكل الذي تريده:"), fontSize = 12.sp)
                listOf(true to "مع الترجمة (عربي + فرنسي)", false to "بدون ترجمة (عربي فقط)").forEach { (on, label) ->
                    val shape = RoundedCornerShape(12.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, shape)
                            .clickable { onPick(on, sat) }
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(uiT(label), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).border(1.dp, Color(0xFFBBBBBB), RoundedCornerShape(6.dp))) {
                            TranslationSample(on)
                            Box(Modifier.matchParentSize().clickable { onPick(on, sat) })
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(uiT("إلغاء")) } }
    )
}
