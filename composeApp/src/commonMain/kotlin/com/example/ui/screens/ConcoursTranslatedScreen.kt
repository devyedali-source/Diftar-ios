package com.example.ui.screens

import kotlinx.coroutines.IO
import com.example.compat.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.concours.ConcoursTranslatedRepository
import com.example.data.concours.TrEntry
import com.example.data.concours.TrSubject
import com.example.ui.theme.BentoBg
import com.example.ui.theme.BentoGrayOutline
import com.example.ui.theme.BentoLightLavender
import com.example.ui.theme.BentoPrimary
import com.example.ui.theme.BentoPrimaryDesc
import com.example.ui.utils.uiT
import com.example.ui.utils.uiTf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** قائمة سنوات مادة مترجمة (أو عربية الأصل). */
@Composable
internal fun TrSubjectList(subject: TrSubject, onBack: () -> Unit, onOpen: (year: Int) -> Unit) {
    TrBar(uiT(subject.name), onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(subject.entries.size) { i ->
                val e = subject.entries[i]
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpen(e.year) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, BentoGrayOutline.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Text(
                        text = uiTf("دورة {0}", e.year), fontSize = 15.sp, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun TrBar(title: String, onBack: () -> Unit, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(BentoBg)) {
        Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp).background(BentoLightLavender, CircleShape)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "الرجوع", tint = BentoPrimary, modifier = Modifier.size(20.dp))
                }
                Text(text = title, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = BentoPrimary)
            }
        }
        content()
    }
}

/** عرض سنة واحدة: تبويب الموضوع وتبويب التصحيح. */
@Composable
internal fun TrViewer(subject: TrSubject, entry: TrEntry, part: String, onPart: (String) -> Unit, onBack: () -> Unit) {
    val isSol = part == "sol"
    val lines = if (isSol) entry.sol else entry.exam
    val imgs = if (isSol) entry.solImgs else entry.examImgs
    val missing = if (isSol) entry.noteSol.ifBlank { entry.note } else entry.note
    var zoom by remember { mutableStateOf<String?>(null) }
    TrBar("${uiT(subject.name)} • ${entry.year}", onBack) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("topic" to uiT("الموضوع"), "sol" to uiT("التصحيح")).forEach { (k, label) ->
                val sel = part == k
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                        .background(if (sel) BentoPrimary else MaterialTheme.colorScheme.surface)
                        .border(1.dp, BentoPrimary.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .clickable { onPart(k) }.padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (sel) Color.White else BentoPrimary)
                }
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(text = entry.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BentoPrimaryDesc)
            }
            if (isSol && entry.proposed) {
                item { TrNote(uiT("هذا حل مقترح، ولا يوجد حل رسمي لهذا الموضوع.")) }
            }
            if (lines == null && imgs.isEmpty()) {
                item { TrNote(missing.ifBlank { uiT("غير متوفر.") }) }
            }
            if (lines != null) {
                items(lines.size) { i -> TrLine(lines[i]) }
            }
            if (imgs.isNotEmpty()) {
                if (!entry.arabic) {
                    item {
                        Text(
                            text = uiT("الأصل بالفرنسية (اضغط على الصفحة لتكبيرها)"),
                            fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = BentoPrimaryDesc,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                } else {
                    item { Text(text = uiT("اضغط على الصفحة لتكبيرها"), fontSize = 11.5.sp, color = BentoPrimaryDesc) }
                }
                items(imgs.size) { i ->
                    TrImage(subject.code, imgs[i], Modifier.fillMaxWidth().clickable { zoom = imgs[i] })
                }
            }
            item { Box(modifier = Modifier.height(16.dp)) }
        }
    }
    zoom?.let { n ->
        Dialog(onDismissRequest = { zoom = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            TrZoom(subject.code, n) { zoom = null }
        }
    }
}

@Composable
private fun TrNote(text: String) {
    Text(
        text = text, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF7A4B00),
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFFFFF3D6)).padding(10.dp)
    )
}

/** يمنع اختلاط ترتيب الأرقام والعمليات عند وجود كلمات عربية (أوقية، كلم...) في سطر العملية الحسابية. */
private fun ltrCalc(t: String): String =
    Regex("[\\u0600-\\u06FF]+(?: [\\u0600-\\u06FF]+)*").replace(t) { it.value + "\u200E" }

@Composable
private fun TrLine(raw: String) {
    when {
        raw.startsWith("# ") -> Text(
            text = raw.removePrefix("# "), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold,
            color = BentoPrimary, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )
        raw.startsWith("= ") -> Text(
            text = ltrCalc(raw.removePrefix("= ")), fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            style = TextStyle(textDirection = TextDirection.Ltr),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color.White).padding(8.dp)
        )
        raw.startsWith("@fig:") -> TrImage(
            "fig", raw.removePrefix("@fig:").trim(),
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).border(1.dp, BentoPrimary.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
            250.dp
        )
        raw.startsWith("* ") -> TrNote(raw.removePrefix("* "))
        raw.startsWith("- ") -> Text(
            text = "• " + raw.removePrefix("- "), fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.fillMaxWidth().padding(start = 12.dp)
        )
        else -> Text(
            text = raw, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TrImage(code: String, name: String, modifier: Modifier, placeholderHeight: androidx.compose.ui.unit.Dp = 300.dp) {
    val context = LocalContext.current
    val bmp by produceState<android.graphics.Bitmap?>(null, code, name) {
        value = withContext(Dispatchers.IO) { ConcoursTranslatedRepository.loadImage(context, code, name) }
    }
    val b = bmp
    if (b == null) Box(modifier = modifier.height(placeholderHeight).background(Color.White))
    else Image(bitmap = b.asImageBitmap(), contentDescription = null, contentScale = ContentScale.FillWidth, modifier = modifier.background(Color.White))
}

@Composable
private fun TrZoom(code: String, name: String, onClose: () -> Unit) {
    val context = LocalContext.current
    val bmp by produceState<android.graphics.Bitmap?>(null, code, name) {
        value = withContext(Dispatchers.IO) { ConcoursTranslatedRepository.loadImage(context, code, name) }
    }
    // نافذة التكبير نافذة مستقلة، فتحتاج علامة المنع الخاصة بها
    val dialogView = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.SideEffect {
        if (!com.example.data.security.ScreenSecurity.isCaptureAllowedForCurrentUser()) {
            (dialogView.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
                ?.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        }
    }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.92f))) {
        bmp?.let { b ->
            Image(
                bitmap = b.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(onDoubleTap = {
                            if (scale > 1.05f) { scale = 1f; offset = Offset.Zero } else { scale = 2.5f }
                        })
                    }
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoomChange, _ ->
                            scale = (scale * zoomChange).coerceIn(1f, 6f)
                            val mx = size.width * (scale - 1f) / 2f
                            val my = size.height * (scale - 1f) / 2f
                            offset = if (scale <= 1.01f) Offset.Zero
                                else Offset((offset.x + pan.x * scale).coerceIn(-mx, mx), (offset.y + pan.y * scale).coerceIn(-my, my))
                        }
                    }
                    .graphicsLayer(scaleX = scale, scaleY = scale, translationX = offset.x, translationY = offset.y)
                    .background(Color.White)
            )
        }
        if (scale > 1.05f) {
            Text(
                text = uiT("إعادة الحجم"),
                fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BentoPrimary,
                modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
                    .clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.9f))
                    .clickable { scale = 1f; offset = Offset.Zero }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
        IconButton(
            onClick = onClose,
            modifier = Modifier.align(Alignment.TopStart).padding(12.dp).size(40.dp).background(Color.White.copy(alpha = 0.85f), CircleShape)
        ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "إغلاق", tint = BentoPrimary) }
    }
}
