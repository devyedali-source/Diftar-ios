package com.example.ui.screens

import kotlinx.coroutines.IO
import com.example.compat.*
import androidx.activity.compose.BackHandler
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.concours.ConcoursSolvedRepository
import com.example.data.concours.ConcoursTranslatedRepository
import com.example.data.concours.SolvedEntry
import com.example.data.concours.SolvedSubject
import com.example.data.state.LastPlaceStore
import com.example.ui.theme.BentoBg
import com.example.ui.theme.BentoGrayOutline
import com.example.ui.theme.BentoLightLavender
import com.example.ui.theme.BentoPrimary
import com.example.ui.theme.BentoPrimaryDesc
import com.example.ui.utils.uiT
import com.example.ui.utils.uiTf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** حل مواضيع المسابقة: المادة ← السنة ← الولاية ← (الموضوع | التصحيح). */
@Composable
fun ConcoursSolvedScreen(onBack: () -> Unit, imtiaz: Boolean = false) {
    val pathKey = if (imtiaz) "concours_imtiaz_path" else "concours_solved_path"
    val context = LocalContext.current
    // المحتوى في حزمة تنزّلها Google Play بعد التثبيت: نعيد المحاولة كل 3 ثوانٍ حتى يصل
    var loadTick by remember { mutableStateOf(0) }
    val subjects = remember(context, loadTick) { if (imtiaz) emptyList() else ConcoursSolvedRepository.subjects(context) }
    // المسار المحفوظ: code|year|index|part
    var path by remember { mutableStateOf(LastPlaceStore.getString(context, pathKey)) }
    LaunchedEffect(path) { LastPlaceStore.putString(context, pathKey, path) }

    val trSubjects = remember(context, loadTick) { ConcoursTranslatedRepository.subjects(context).filter { it.code.startsWith("imt_") == imtiaz } }
    val contentMissing = subjects.isEmpty() && trSubjects.isEmpty()
    LaunchedEffect(loadTick, contentMissing) {
        if (contentMissing) { kotlinx.coroutines.delay(3000); loadTick++ }
    }
    val trBits = path?.takeIf { it.startsWith("tr:") }?.removePrefix("tr:")?.split("|")
    val trSubject = trBits?.getOrNull(0)?.let { c -> trSubjects.firstOrNull { it.code == c } }
    if (trSubject != null) {
        val trEntry = trBits.getOrNull(1)?.toIntOrNull()?.let { y -> trSubject.entries.firstOrNull { it.year == y } }
        if (trEntry != null) {
            BackHandler { path = "tr:${trSubject.code}" }
            TrViewer(
                subject = trSubject, entry = trEntry, part = trBits.getOrNull(2) ?: "topic",
                onPart = { p -> path = "tr:${trSubject.code}|${trEntry.year}|$p" },
                onBack = { path = "tr:${trSubject.code}" }
            )
        } else {
            BackHandler { path = null }
            TrSubjectList(trSubject, onBack = { path = null }) { y -> path = "tr:${trSubject.code}|$y|topic" }
        }
        return
    }
    val bits = path?.split("|")
    val subject = bits?.getOrNull(0)?.let { c -> subjects.firstOrNull { it.code == c } }
    val year = bits?.getOrNull(1)?.toIntOrNull()
    val entryIdx = bits?.getOrNull(2)?.toIntOrNull()
    val part = bits?.getOrNull(3) ?: "topic"
    val entry: SolvedEntry? = if (subject != null && year != null && entryIdx != null)
        subject.sessions.firstOrNull { it.year == year }?.entries?.getOrNull(entryIdx) else null

    if (subject != null && entry != null && year != null) {
        BackHandler { path = subject.code }
        SolvedViewer(
            subject = subject, year = year, entry = entry, part = part,
            onPart = { p -> path = "${subject.code}|$year|$entryIdx|$p" },
            onBack = { path = subject.code }
        )
        return
    }
    if (subject != null) {
        BackHandler { path = null }
        SolvedSubjectList(subject, onBack = { path = null }) { y, i -> path = "${subject.code}|$y|$i|topic" }
        return
    }
    BackHandler { onBack() }
    SolvedBar(uiT(if (imtiaz) "مواضيع وحلول مسابقة الامتياز" else "مواضيع وحلول مسابقة دخول سنة أولى إعدادية"), onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (contentMissing) item {
                androidx.compose.material3.Text(
                    uiT("جارٍ تنزيل المواضيع من المتجر… يلزم اتصال بالإنترنت، وتظهر هنا تلقائيًا عند اكتمال التنزيل."),
                    fontSize = 14.sp, fontWeight = FontWeight.Bold
                )
            }
            items(subjects, key = { it.code }) { s ->
                SolvedCard(
                    title = uiT(s.name),
                    sub = uiTf("{0} موضوعًا مع التصحيح • 2005 - 2026", s.count)
                ) { path = s.code }
            }
            items(trSubjects, key = { "tr_" + it.code }) { s ->
                SolvedCard(
                    title = uiT(s.name),
                    sub = uiTf("{0} دورة • {1} - {2}", s.entries.size, s.entries.minOf { it.year }, s.entries.maxOf { it.year })
                ) { path = "tr:${s.code}" }
            }
        }
    }
}

@Composable
private fun SolvedBar(title: String, onBack: () -> Unit, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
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

@Composable
private fun SolvedCard(title: String, sub: String?, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, BentoGrayOutline.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            if (sub != null) Text(text = sub, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = BentoPrimary)
        }
    }
}

@Composable
private fun SolvedSubjectList(subject: SolvedSubject, onBack: () -> Unit, onOpen: (year: Int, index: Int) -> Unit) {
    SolvedBar(uiT(subject.name), onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            subject.sessions.forEach { session ->
                item(key = "h${session.year}") {
                    Text(
                        text = uiTf("دورة {0}", session.year),
                        fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = BentoPrimaryDesc,
                        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                    )
                }
                items(session.entries.size, key = { "e${session.year}_$it" }) { i ->
                    val e = session.entries[i]
                    SolvedCard(title = e.name, sub = null) { onOpen(session.year, i) }
                }
            }
        }
    }
}

@Composable
private fun SolvedViewer(subject: SolvedSubject, year: Int, entry: SolvedEntry, part: String, onPart: (String) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val textSol = remember(subject.code, year, entry.name) { ConcoursSolvedRepository.textSolution(context, subject.code, year, entry.name) }
    val pages = if (part == "sol") (if (textSol != null) emptyList() else entry.solution) else entry.topic
    var zoomPage by remember { mutableStateOf<Int?>(null) }
    SolvedBar("${entry.name} • $year", onBack) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("topic" to uiT("الموضوع"), "sol" to uiT("التصحيح")).forEach { (k, label) ->
                val sel = part == k
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (sel) BentoPrimary else MaterialTheme.colorScheme.surface)
                        .border(1.dp, BentoPrimary.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .clickable { onPart(k) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (sel) Color.White else BentoPrimary)
                }
            }
        }
        if (!(part == "sol" && textSol != null)) Text(
            text = uiT("اضغط على الصفحة لتكبيرها"),
            fontSize = 11.5.sp, color = BentoPrimaryDesc, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
        )
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (part == "sol" && textSol != null) {
                items(textSol.size) { i -> FrSolLine(textSol[i], subject.code != "fr") }
            }
            items(pages, key = { "${part}_$it" }) { p ->
                SolvedPageImage(subject.code, p, Modifier.fillMaxWidth().clickable { zoomPage = p })
            }
        }
    }
    zoomPage?.let { p ->
        Dialog(onDismissRequest = { zoomPage = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            ZoomablePage(subject.code, p) { zoomPage = null }
        }
    }
}

@Composable
private fun SolvedPageImage(code: String, page: Int, modifier: Modifier) {
    val context = LocalContext.current
    val bmp by produceState<android.graphics.Bitmap?>(null, code, page) {
        value = withContext(Dispatchers.IO) { ConcoursSolvedRepository.loadPage(context, code, page) }
    }
    val b = bmp
    if (b == null) {
        Box(modifier = modifier.height(360.dp).background(Color.White))
    } else {
        Image(
            bitmap = b.asImageBitmap(), contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = modifier.background(Color.White)
        )
    }
}

@Composable
private fun ZoomablePage(code: String, page: Int, onClose: () -> Unit) {
    val context = LocalContext.current
    val bmp by produceState<android.graphics.Bitmap?>(null, code, page) {
        value = withContext(Dispatchers.IO) { ConcoursSolvedRepository.loadPage(context, code, page) }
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
                bitmap = b.asImageBitmap(), contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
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
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "إغلاق", tint = BentoPrimary)
        }
    }
}

/** سطر من حل الفرنسية المكتوب: «# » عنوان، «* » ملاحظة، «- » بند، وإلا فقرة؛ كله من اليسار إلى اليمين. */
@Composable
private fun FrSolLine(raw: String, rtl: Boolean = false) {
    val ltr = androidx.compose.ui.text.TextStyle(textDirection = if (rtl) androidx.compose.ui.text.style.TextDirection.Rtl else androidx.compose.ui.text.style.TextDirection.Ltr)
    when {
        raw.startsWith("# ") -> Text(
            text = raw.removePrefix("# "), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = BentoPrimary,
            style = ltr, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )
        raw.startsWith("* ") -> Text(
            text = raw.removePrefix("* "), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface, style = ltr,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFFEFF4FF)).padding(10.dp)
        )
        raw.startsWith("- ") -> Text(
            text = "\u2022 " + raw.removePrefix("- "), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface, style = ltr,
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp)
        )
        else -> Text(
            text = raw, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface, style = ltr,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
