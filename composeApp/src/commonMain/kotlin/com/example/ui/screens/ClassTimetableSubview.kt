package com.example.ui.screens

import com.example.compat.*
import kotlinx.coroutines.IO
import androidx.compose.foundation.verticalScroll
import com.example.ui.utils.verticalScrollbar
import com.example.ui.utils.uiT
import com.example.ui.utils.uiTf
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.models.ClassSection
import com.example.data.planning.AnnualPlanningRepository
import com.example.data.planning.DayOfWeekAr
import com.example.data.planning.CustomTimetableStore
import com.example.data.planning.TimetableOptions
import com.example.data.planning.OfficialTimetableRepository
import com.example.data.planning.OfficialTimetableSlot
import com.example.data.planning.TimetablePeriodType
import com.example.ui.TeacherViewModel
import com.example.ui.theme.*
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.time.temporal.ChronoUnit
import java.util.Locale

@Composable
fun ClassTimetableSubview(
    activeClass: ClassSection,
    viewModel: TeacherViewModel
) {
    val context = LocalContext.current
    val level = activeClass.level

    // Day Detection & Tab State
    val today = LocalDate.now()
    val currentDayOfWeek = today.dayOfWeek
    val isWeekend = currentDayOfWeek == DayOfWeek.SATURDAY || currentDayOfWeek == DayOfWeek.SUNDAY

    val initialDay = remember(currentDayOfWeek) {
        when (currentDayOfWeek) {
            DayOfWeek.MONDAY -> DayOfWeekAr.LUNDI
            DayOfWeek.TUESDAY -> DayOfWeekAr.MARDI
            DayOfWeek.WEDNESDAY -> DayOfWeekAr.MERCREDI
            DayOfWeek.THURSDAY -> DayOfWeekAr.JEUDI
            DayOfWeek.FRIDAY -> DayOfWeekAr.VENDREDI
            else -> DayOfWeekAr.LUNDI // Default to Monday during weekend
        }
    }

    var selectedDay by remember { mutableStateOf(initialDay) }

    // local memory persistence for regional Hijri adjustment
    val prefs = remember { context.getSharedPreferences("app_settings", Context.MODE_PRIVATE) }
    var hijriOffset by remember { mutableStateOf(prefs.getLong("hijri_offset_days_v2", 0L)) }

    // Calculations of local Date Offline
    val todayG = LocalDate.now()
    val adjustedG = remember(todayG, hijriOffset) { todayG.plusDays(hijriOffset) }

    // Hijri date conversion
    val adjustedHijri = remember(adjustedG) {
        try {
            HijrahDate.from(adjustedG)
        } catch (e: Exception) {
            HijrahDate.now()
        }
    }

    val hijriDay = adjustedHijri.get(ChronoField.DAY_OF_MONTH)
    val hijriMonth = adjustedHijri.get(ChronoField.MONTH_OF_YEAR)
    val hijriYear = adjustedHijri.get(ChronoField.YEAR)

    val hijriMonthNames = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )
    val hijriMonthName = hijriMonthNames.getOrNull(hijriMonth - 1) ?: "$hijriMonth"
    val hijriArabicStr = "$hijriDay $hijriMonthName $hijriYear هـ"

    val gregorianArabicStr = remember(todayG) {
        val gDay = todayG.dayOfMonth
        val gMonth = todayG.monthValue
        val gYear = todayG.year
        val gMonthNames = listOf(
            "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
        )
        val gMonthName = gMonthNames.getOrNull(gMonth - 1) ?: "$gMonth"

        val gDayOfWeekName = when (todayG.dayOfWeek) {
            DayOfWeek.MONDAY -> "الإثنين"
            DayOfWeek.TUESDAY -> "الثلاثاء"
            DayOfWeek.WEDNESDAY -> "الأربعاء"
            DayOfWeek.THURSDAY -> "الخميس"
            DayOfWeek.FRIDAY -> "الجمعة"
            DayOfWeek.SATURDAY -> "السبت"
            DayOfWeek.SUNDAY -> "الأحد"
        }
        "$gDayOfWeekName $gDay $gMonthName $gYear مـ"
    }

    var showAdjustDialog by remember { mutableStateOf(false) }

    // Retrieve active level timetable slots
    // جدول شخصي محلي (اختياري): إن وُجد يُعرض بدل الجدول الرسمي
    var customSlots by remember(activeClass.id) { mutableStateOf(CustomTimetableStore.load(context, activeClass.id)) }
    var editMode by remember { mutableStateOf(false) }
    var showHoursDialog by remember { mutableStateOf(false) }
    var swapSource by remember { mutableStateOf<OfficialTimetableSlot?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showPdfTypePick by remember { mutableStateOf(false) }
    var pdfMode by remember { mutableStateOf(0) }
    var showFrSchoolConfirm by remember { mutableStateOf(false) }
    // خيارات شخصية لهذا القسم: إظهار السبت + توقيت الفترة المسائية
    var opts by remember(activeClass.id) { mutableStateOf(CustomTimetableStore.loadOptions(context, activeClass.id)) }
    var showPmDialog by remember { mutableStateOf(false) }
    var satBlockedMsg by remember { mutableStateOf(false) }
    val showSat = opts.showSaturday || (customSlots?.any { it.day == DayOfWeekAr.SAMEDI } == true)
    var frenchDayPick by remember { mutableStateOf<DayOfWeekAr?>(null) }
    var showFrenchDayDialog by remember { mutableStateOf(false) }

    val daySlots = remember(level, selectedDay, customSlots) {
        val src = customSlots
        if (src != null) {
            src.filter { it.day == selectedDay }.sortedWith(compareBy({ it.periodType.ordinal }, { it.slotIndex }))
        } else {
            OfficialTimetableRepository.getSlotsForDay(level, selectedDay)
        }
    }

    /** أي تعديل يبدأ من نسخة من الجدول الرسمي ثم يُحفظ محلياً */
    fun mutateTimetable(change: (List<OfficialTimetableSlot>) -> List<OfficialTimetableSlot>) {
        val base = customSlots ?: OfficialTimetableRepository.getTimetableForLevel(level)
        val updated = change(base)
        CustomTimetableStore.save(context, activeClass.id, updated)
        customSlots = updated
    }

    val periodBeforeRecess = remember(daySlots) {
        daySlots.filter { it.periodType == TimetablePeriodType.MORNING_BEFORE_RECESS }
    }

    val periodAfterRecess = remember(daySlots) {
        daySlots.filter { it.periodType == TimetablePeriodType.MORNING_AFTER_RECESS }
    }

    val periodAfternoon = remember(daySlots) {
        daySlots.filter { it.periodType == TimetablePeriodType.AFTERNOON }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 1. HEADER CARD (Gregorian & Hijri Dates with Mauritanian adjustment)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = BorderStroke(1.dp, BentoGrayOutline.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(modifier = Modifier.weight(1f).padding(end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        com.example.ui.utils.BiText(
                            ar = "الجدول الزمني للقسم",
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            frSize = 11.sp,
                            color = BentoPrimary
                        )
                    }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BentoLightLavender
                    ) {
                        com.example.ui.utils.BiText(
                            ar = if (customSlots != null) "شخصي" else "رسمي",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            fontSize = 11.sp,
                            frSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            color = BentoPrimary,
                            center = true
                        )
                    }
                }

                HorizontalDivider(color = BentoGrayOutline.copy(alpha = 0.3f), thickness = 0.8.dp)

                // التاريخ الميلادي، وتحته «الموافق» والتاريخ الهجري (مع التعديل اليدوي)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    // Gregorian offline Date
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = BentoPrimaryDesc,
                            modifier = Modifier.size(15.dp)
                        )
                        com.example.ui.utils.BiText(
                            ar = gregorianArabicStr,
                            fr = com.example.ui.utils.BiFr.gregorian(todayG),
                            fontSize = 12.sp,
                            frSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoPrimaryDesc
                        )
                    }

                    // Hijri offline Date with adjustment
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(BentoLightLavender.copy(alpha = 0.5f))
                            .clickable { showAdjustDialog = true }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Event,
                            contentDescription = null,
                            tint = BentoPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        com.example.ui.utils.BiText(
                            ar = "الموافق $hijriArabicStr",
                            fr = "Correspond au " + com.example.ui.utils.BiFr.hijri(hijriDay, hijriMonth, hijriYear),
                            fontSize = 11.5.sp,
                            frSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                            color = BentoPrimary
                        )
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "تعديل التاريخ الهجري",
                            tint = BentoPrimary,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = BentoPrimaryDesc.copy(alpha = 0.7f),
                        modifier = Modifier.size(12.dp)
                    )
                    com.example.ui.utils.BiText(
                        ar = "عدّل التاريخ الهجري بعد انتهاء كل اجتماع للجنة الأهلة ليبقى التاريخ الهجري صحيحًا ومحليًا دون إنترنت",
                        fontSize = 9.5.sp,
                        frSize = 7.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoPrimaryDesc.copy(alpha = 0.7f),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // أزرار التعديل والسحب تحت بطاقة التاريخ مباشرة
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 2.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { editMode = !editMode },
                modifier = Modifier.width(80.dp).heightIn(min = 36.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(
                    imageVector = if (editMode) Icons.Default.Check else Icons.Default.Edit,
                    contentDescription = if (editMode) "إنهاء التعديل" else "تعديل جدولي",
                    modifier = Modifier.size(18.dp)
                )
            }
            OutlinedButton(
                onClick = { showHoursDialog = true },
                modifier = Modifier.weight(1f).heightIn(min = 36.dp),
                contentPadding = PaddingValues(horizontal = 6.dp)
            ) {
                Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                com.example.ui.utils.BiText(ar = "ساعات المواد", fr = "Volume horaire", fontSize = 12.sp, frSize = 9.sp, maxLines = 2, center = true)
            }
            Button(
                onClick = { showPdfTypePick = true },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
            ) { com.example.ui.utils.BiText(ar = "تحميل PDF", fr = if (androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.1f) "PDF" else com.example.ui.utils.BiFr.of("تحميل PDF"), fontSize = 14.sp, frSize = 10.sp, color = Color.White, maxLines = 2, center = true) }
        }
        if (customSlots != null && editMode) {
            OutlinedButton(
                onClick = { showResetConfirm = true },
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
            ) { com.example.ui.utils.BiText(ar = "العودة للجدول الرسمي", fontSize = 14.sp, frSize = 10.sp, center = true) }
        }
        }

        // 2. DAY SELECTOR CHIPS BAR (الإثنين ← الجمعة)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 2.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, BentoGrayOutline.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val days = listOf(
                    DayOfWeekAr.LUNDI,
                    DayOfWeekAr.MARDI,
                    DayOfWeekAr.MERCREDI,
                    DayOfWeekAr.JEUDI,
                    DayOfWeekAr.VENDREDI
                ).let { if (showSat) it + DayOfWeekAr.SAMEDI else it }

                days.forEach { day ->
                    val isSelected = selectedDay == day
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSelected) BentoPrimary else Color.Transparent
                            )
                            .clickable { selectedDay = day },
                        contentAlignment = Alignment.Center
                    ) {
                        com.example.ui.utils.BiText(
                            ar = day.arabicName,
                            fr = if (androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.1f) day.frenchName.take(3) else day.frenchName,
                            fontSize = 12.sp,
                            frSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isSelected) Color.White else BentoPrimary,
                            center = true
                        )
                    }
                }
            }
        }

        // Weekend Notice
        if (currentDayOfWeek == DayOfWeek.SUNDAY || (currentDayOfWeek == DayOfWeek.SATURDAY && !showSat)) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                border = BorderStroke(0.8.dp, Color(0xFFFFB300))
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color(0xFFE65100),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = uiT("نهاية الأسبوع: اليوم ليس من أيام الجدول الدراسي المعتمد."),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE65100)
                    )
                }
            }
        }

        // 3. PERIODS SCROLLABLE CONTENT
        // التقريب والتبعيد بإصبعين على قائمة الحصص (إصبع واحد يبقى للتمرير)
        val baseDensity = androidx.compose.ui.platform.LocalDensity.current
        var zoom by remember { mutableStateOf(1f) }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        do {
                            val event = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                            if (event.changes.size >= 2) {
                                val z = event.calculateZoom()
                                if (z != 1f) {
                                    zoom = (zoom * z).coerceIn(0.7f, 1.6f)
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        } while (event.changes.any { it.pressed })
                    }
                }
        ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(baseDensity.density * zoom, baseDensity.fontScale)
        ) {
        androidx.compose.runtime.CompositionLocalProvider(com.example.ui.utils.LocalKeepContent provides true) {
LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            item {
                if (editMode) {
                    Text(
                        uiT("اضغط على أيقونة التبديل ⇅ بجانب الحصة لتبديل مكانها مع حصة أخرى. يُحفظ على هذا الجهاز فقط ولا يغيّر الجدول الرسمي."),
                        fontSize = 11.sp, color = BentoPrimaryDesc, modifier = Modifier.padding(top = 4.dp)
                    )
                    Row(
                        Modifier.fillMaxWidth().padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(uiT("إضافة يوم السبت إلى جدولي"), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BentoPrimary)
                        Switch(
                            checked = showSat,
                            onCheckedChange = { on ->
                                val hasSatSlots = customSlots?.any { it.day == DayOfWeekAr.SAMEDI } == true
                                if (!on && hasSatSlots) {
                                    satBlockedMsg = true
                                } else {
                                    satBlockedMsg = false
                                    opts = opts.copy(showSaturday = on)
                                    CustomTimetableStore.saveOptions(context, activeClass.id, opts)
                                    if (!on && selectedDay == DayOfWeekAr.SAMEDI) selectedDay = DayOfWeekAr.LUNDI
                                }
                            }
                        )
                    }
                    if (satBlockedMsg) {
                        Text(uiT("انقل حصص السبت إلى أيام أخرى أولًا ثم أوقف هذا الخيار."), fontSize = 11.sp, color = Color(0xFFC62828), fontWeight = FontWeight.Bold)
                    }
                    if (showSat) {
                        Text(uiT("لنقل حصة إلى السبت: اضغط ⇅ بجانب الحصة ثم اختر «السبت» وفترة النقل."), fontSize = 11.sp, color = BentoPrimaryDesc)
                    }
                    OutlinedButton(
                        onClick = { showPmDialog = true },
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                    ) { com.example.ui.utils.BiText(ar = "توقيت الفترة المسائية: ${opts.pmStart} ← ${opts.pmEnd}", fontSize = 14.sp, frSize = 10.sp, center = true) }
                    val hasFrench = (customSlots ?: OfficialTimetableRepository.getTimetableForLevel(level)).any { it.isFrench }
                    if (hasFrench) {
                        OutlinedButton(
                            onClick = { frenchDayPick = null; showFrenchDayDialog = true },
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                        ) { com.example.ui.utils.BiText(ar = "جمع حصص الفرنسية في يوم واحد", fr = "Regrouper le français en un seul jour", fontSize = 14.sp, frSize = 10.sp, center = true) }
                    }
                }
            }

            // PERIOD 1: MORNING 08:00 -> 10:00
            item {
                PeriodHeaderCard(
                    title = "الفترة الصباحية الأولى",
                    timeRange = "08:00 ← 10:00",
                    accentColor = Color(0xFF1B5E20)
                )
            }

            if (periodBeforeRecess.isEmpty()) {
                item { EmptyPeriodCard() }
            } else {
                items(periodBeforeRecess, key = { it.id }) { slot ->
                    TimetableSlotCard(
                        slot = slot, editMode = editMode,
                        onSwap = { swapSource = slot }
                    )
                }
            }

            // RECESS SEPARATOR CARD
            item {
                RecessCard()
            }

            // PERIOD 2: MORNING 10:00 -> 12:00
            item {
                PeriodHeaderCard(
                    title = "الفترة الصباحية الثانية",
                    timeRange = "10:15 ← 12:00",
                    accentColor = Color(0xFFE65100)
                )
            }

            if (periodAfterRecess.isEmpty()) {
                item { EmptyPeriodCard() }
            } else {
                items(periodAfterRecess, key = { it.id }) { slot ->
                    TimetableSlotCard(
                        slot = slot, editMode = editMode,
                        onSwap = { swapSource = slot }
                    )
                }
            }

            // PERIOD 3: AFTERNOON 12:00 -> 14:00
            item {
                PeriodHeaderCard(
                    title = "الفترة المسائية",
                    timeRange = "${opts.pmStart} ← ${opts.pmEnd}",
                    accentColor = Color(0xFF006064)
                )
            }

            if (periodAfternoon.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                        border = BorderStroke(0.8.dp, BentoGrayOutline.copy(alpha = 0.3f))
                    ) {
                        com.example.ui.utils.BiText(
                            ar = "لا توجد حصص مبرمجة في الفترة المسائية",
                            fontSize = 11.5.sp,
                            frSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoPrimaryDesc.copy(alpha = 0.8f),
                            center = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        )
                    }
                }
            } else {
                items(periodAfternoon, key = { it.id }) { slot ->
                    TimetableSlotCard(
                        slot = slot, editMode = editMode,
                        onSwap = { swapSource = slot }
                    )
                }
            }
        }
}
        }
        }
    }

    if (showHoursDialog) {
        val fr = com.example.ui.utils.AppLocalization.lang == "fr"
        val official = remember(level) { OfficialTimetableRepository.getTimetableForLevel(level) }
        fun subjOf(sl: OfficialTimetableSlot): String = when {
            sl.isFrench -> "Français"
            // أسماء المواد كما في التخطيط السنوي وكشوف الدرجات (والمجالات داخلها):
            // العلوم ← العلوم الطبيعية ؛ التربية العلمية والتكنولوجية (تقنيات الإعلام والاتصال) ← التربية الفنية
            sl.subject == "العلوم" || sl.subject == "العلوم الطبيعية" -> "العلوم الطبيعية"
            sl.subject.contains("العلمية") || sl.subject.contains("التكنولوجية") || sl.subject.contains("الفنية") -> "التربية الفنية"
            // التاريخ والجغرافيا مادة واحدة كما في صفحة النتائج
            sl.subject == "التاريخ" || sl.subject == "الجغرافيا" || sl.subject == "التاريخ والجغرافيا" -> "التاريخ والجغرافيا"
            else -> sl.subject
        }
        fun sums(l: List<OfficialTimetableSlot>): Map<String, Int> {
            val m = LinkedHashMap<String, Int>()
            l.forEach { m[subjOf(it)] = (m[subjOf(it)] ?: 0) + it.durationMinutes }
            return m
        }
        fun fmt(min: Int): String {
            val h = min / 60; val m = min % 60
            return when {
                min == 0 -> "0"
                h == 0 -> if (fr) "$m min" else "$m د"
                m == 0 -> if (fr) "$h h" else "$h س"
                else -> if (fr) "$h h $m" else "$h س $m د"
            }
        }
        val arSlots = official.filter { !it.isFrench }
        val frSlots = official.filter { it.isFrench }
        var showBranches by remember { mutableStateOf(false) }
        fun branchesOf(l: List<OfficialTimetableSlot>): List<Pair<String, Int>> {
            val m = LinkedHashMap<String, Int>()
            l.forEach { if (it.branch.isNotBlank()) m[it.branch] = (m[it.branch] ?: 0) + it.durationMinutes }
            return m.entries.sortedByDescending { it.value }.map { it.key to it.value }
        }
        val arSum = sums(arSlots).entries.sortedByDescending { it.value }.associate { it.key to it.value }
        // الاستراحة (15 د) تُحسب مع الحصة التي تليها: لكل يوم فيه حصة للمعلم بعد الاستراحة
        fun recessMin(l: List<OfficialTimetableSlot>): Int = l.filter {
            it.periodType == com.example.data.planning.TimetablePeriodType.MORNING_AFTER_RECESS
        }.map { it.day }.distinct().size * 15
        AlertDialog(
            onDismissRequest = { showHoursDialog = false },
            title = { Text(if (fr) "Volume horaire par matière (par semaine)" else "ساعات كل مادة في الأسبوع", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                val dlgScroll = androidx.compose.foundation.rememberScrollState()
                Column(modifier = Modifier.verticalScrollbar(dlgScroll).verticalScroll(dlgScroll), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    @Composable
                    fun headRow(label: String) {
                        Row(Modifier.fillMaxWidth().background(BentoLightLavender, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 6.dp)) {
                            Text(label, modifier = Modifier.weight(1f), fontWeight = FontWeight.Black, fontSize = 12.sp, color = BentoPrimary)
                        }
                    }
                    @Composable
                    fun line(label: String, min: Int, bold: Boolean = false) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.Text(label, modifier = Modifier.weight(1.6f), fontSize = 12.5.sp, fontWeight = if (bold) FontWeight.Black else FontWeight.Bold, color = BentoPrimary)
                            Text(fmt(min), modifier = Modifier.weight(1f), fontSize = 12.5.sp, textAlign = TextAlign.Center, fontWeight = if (bold) FontWeight.Black else FontWeight.Normal, color = if (bold) BentoPrimary else BentoPrimaryDesc)
                        }
                        HorizontalDivider(color = BentoGrayOutline.copy(alpha = 0.25f))
                    }
                    @Composable
                    fun subLine(label: String, min: Int) {
                        Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 22.dp, top = 1.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.Text("• " + label, modifier = Modifier.weight(1.6f), fontSize = 11.sp, color = BentoPrimaryDesc)
                            Text(fmt(min), modifier = Modifier.weight(1f), fontSize = 11.sp, textAlign = TextAlign.Center, color = BentoPrimaryDesc)
                        }
                    }
                    Button(
                        onClick = { showBranches = !showBranches },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            if (showBranches) (if (fr) "Masquer les domaines" else "إخفاء المجالات")
                            else (if (fr) "Afficher les domaines" else "إظهار المجالات"),
                            fontSize = 12.sp, fontWeight = FontWeight.Bold
                        )
                    }
                    headRow(if (fr) "Matières de l'enseignant d'arabe" else "مواد معلم العربية")
                    arSum.forEach { (sub, m) ->
                        line(sub, m)
                        if (showBranches) {
                            branchesOf(arSlots.filter { subjOf(it) == sub }).forEach { (b, bm) -> subLine(b, bm) }
                        }
                    }
                    line(if (fr) "Total avec les récréations" else "مجموع ساعات معلم العربية مع الاستراحات", arSum.values.sum() + recessMin(arSlots), bold = true)
                    if (frSlots.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        headRow(if (fr) "Heures de l'enseignant de français (niveau)" else "ساعات معلم الفرنسية للمستوى")
                        line(if (fr) "Heures de français" else "حصص الفرنسية", frSlots.sumOf { it.durationMinutes })
                        if (showBranches) branchesOf(frSlots).forEach { (b, bm) -> subLine(b, bm) }
                        line(if (fr) "Total avec les récréations" else "مجموع ساعات معلم الفرنسية مع الاستراحات", frSlots.sumOf { it.durationMinutes } + recessMin(frSlots), bold = true)
                    }
                    Text(
                        if (fr) "Récréation : 15 min, comptée avec la séance qui la suit, pour chaque jour où l'enseignant a une séance après la récréation."
                        else "الاستراحة 15 دقيقة، تُحسب مع الحصة التي تليها، لكل يوم فيه حصة للمعلم بعد الاستراحة.",
                        fontSize = 10.5.sp, color = BentoPrimaryDesc, modifier = Modifier.padding(top = 4.dp)
                    )
                }
            },
            confirmButton = { TextButton(onClick = { showHoursDialog = false }) { Text(if (fr) "Fermer" else "إغلاق") } }
        )
    }

    if (showFrenchDayDialog) {
        val baseF = customSlots ?: OfficialTimetableRepository.getTimetableForLevel(level)
        val daysF = DayOfWeekAr.values().filter { d -> baseF.any { it.day == d } }
        val pick = frenchDayPick
        val preview = if (pick != null) consolidateFrenchInOneDay(baseF, pick) else null
        AlertDialog(
            onDismissRequest = { showFrenchDayDialog = false },
            title = { Text(uiT("جمع حصص الفرنسية في يوم واحد")) },
            text = {
                val dlgScroll = androidx.compose.foundation.rememberScrollState()
                Column(modifier = Modifier.verticalScrollbar(dlgScroll).verticalScroll(dlgScroll), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(uiT("اختر اليوم الذي تُدرَّس فيه الفرنسية:"), fontSize = 12.sp, color = BentoPrimaryDesc)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(daysF) { d ->
                            FilterChip(
                                selected = d == pick,
                                onClick = { frenchDayPick = d },
                                label = { Text(if (com.example.ui.utils.AppLocalization.lang == "fr") d.frenchName else d.arabicName, fontSize = 12.sp) }
                            )
                        }
                    }
                    if (preview != null) {
                        Text(
                            uiTf("ستنتقل {0} حصة فرنسية إلى هذا اليوم، وتأخذ حصصه الأخرى أماكنها.", preview.second),
                            fontSize = 12.sp, color = BentoPrimary
                        )
                        if (preview.third > 0) {
                            Text(
                                uiTf("تنبيه: لا يتسع اليوم لكل الحصص، فتُحذف {0} حصة فرنسية من الجدول الشخصي (الجدول الرسمي لا يتغير).", preview.third),
                                fontSize = 12.sp, color = Color(0xFFC62828), fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = pick != null,
                    onClick = {
                        if (pick != null) mutateTimetable { l -> consolidateFrenchInOneDay(l, pick).first }
                        showFrenchDayDialog = false
                    }
                ) { Text(uiT("تطبيق")) }
            },
            dismissButton = { TextButton(onClick = { showFrenchDayDialog = false }) { Text(uiT("إلغاء")) } }
        )
    }

    fun doTimetablePdf() {
        val all0 = customSlots ?: OfficialTimetableRepository.getTimetableForLevel(level)
        val all = if (pdfMode == 0) all0.filter { !it.isFrench } else all0
        val html = com.example.ui.HtmlReportHelper.generateTimetableHtml(
            context, activeClass, all, customSlots != null, viewModel,
            afternoonRange = "${opts.pmStart} - ${opts.pmEnd}", mode = pdfMode
        )
        val tag = when (pdfMode) { 0 -> "عربي"; 1 -> "كامل"; else -> "الفرنسية" }
        com.example.ui.HtmlReportHelper.shareHtmlAsPdf(
            context, html, "الجدول_الزمني_${tag}_${activeClass.name}.pdf", isLandscape = true
        )
    }
    if (showPdfTypePick) {
        AlertDialog(
            onDismissRequest = { showPdfTypePick = false },
            title = { Text("اختر شكل الجدول", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                val dlgScroll = androidx.compose.foundation.rememberScrollState()
                Column(modifier = Modifier.verticalScrollbar(dlgScroll).verticalScroll(dlgScroll), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        0 to "جدول عربي (بدون حصص الفرنسية)",
                        1 to "جدول كامل (عربي + فرنسي)",
                        2 to "حصص الفرنسية فقط"
                    ).forEach { (m, label) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().clickable { pdfMode = m }
                        ) {
                            RadioButton(selected = pdfMode == m, onClick = { pdfMode = m })
                            Text(label, fontSize = 14.sp, fontWeight = if (pdfMode == m) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showPdfTypePick = false
                    if (pdfMode != 0) showFrSchoolConfirm = true else doTimetablePdf()
                }) { Text("تحميل PDF") }
            },
            dismissButton = { TextButton(onClick = { showPdfTypePick = false }) { Text("إلغاء") } }
        )
    }
    if (showFrSchoolConfirm) {
        com.example.ui.screens.FrSchoolConfirmDialog(activeClass, onDismiss = { showFrSchoolConfirm = false }) {
            showFrSchoolConfirm = false
            doTimetablePdf()
        }
    }
    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text(uiT("العودة للجدول الرسمي")) },
            text = { Text(uiT("سيُحذف جدولك الشخصي ويُعرض الجدول الرسمي. هل تريد المتابعة؟")) },
            confirmButton = {
                TextButton(onClick = {
                    CustomTimetableStore.clear(context, activeClass.id)
                    customSlots = null
                    opts = TimetableOptions()
                    selectedDay = if (selectedDay == DayOfWeekAr.SAMEDI) DayOfWeekAr.LUNDI else selectedDay
                    editMode = false
                    showResetConfirm = false
                }) { Text(uiT("نعم")) }
            },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text(uiT("إلغاء")) } }
        )
    }

    if (showPmDialog) {
        var pmS by remember { mutableStateOf(opts.pmStart) }
        var pmE by remember { mutableStateOf(opts.pmEnd) }
        val timeRe = remember { Regex("^([01]?\\d|2[0-3]):[0-5]\\d$") }
        fun mins(t: String): Int { val a = t.split(":"); return a[0].toInt() * 60 + a[1].toInt() }
        fun norm(t: String): String { val a = t.trim().split(":"); return "%02d:%s".format(a[0].toInt(), a[1]) }
        val valid = timeRe.matches(pmS.trim()) && timeRe.matches(pmE.trim()) && mins(pmE.trim()) > mins(pmS.trim())
        AlertDialog(
            onDismissRequest = { showPmDialog = false },
            title = { Text(uiT("توقيت الفترة المسائية")) },
            text = {
                val dlgScroll = androidx.compose.foundation.rememberScrollState()
                Column(modifier = Modifier.verticalScrollbar(dlgScroll).verticalScroll(dlgScroll), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(uiT("اكتب البداية والنهاية بصيغة 24 ساعة، مثل 17:00 و 19:00. يُحفظ لهذا القسم على هذا الجهاز، ويظهر في الجدول وفي ملف PDF."), fontSize = 12.sp, color = BentoPrimaryDesc)
                    OutlinedTextField(value = pmS, onValueChange = { pmS = it }, label = { Text(uiT("البداية")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = pmE, onValueChange = { pmE = it }, label = { Text(uiT("النهاية")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    if (!valid) Text(uiT("اكتب وقتين صحيحين، والنهاية بعد البداية."), fontSize = 11.sp, color = Color(0xFFC62828), fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                TextButton(enabled = valid, onClick = {
                    opts = opts.copy(pmStart = norm(pmS), pmEnd = norm(pmE))
                    CustomTimetableStore.saveOptions(context, activeClass.id, opts)
                    showPmDialog = false
                }) { Text(uiT("حفظ")) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        opts = opts.copy(pmStart = TimetableOptions.DEFAULT_PM_START, pmEnd = TimetableOptions.DEFAULT_PM_END)
                        CustomTimetableStore.saveOptions(context, activeClass.id, opts)
                        showPmDialog = false
                    }) { Text(uiT("الافتراضي")) }
                    TextButton(onClick = { showPmDialog = false }) { Text(uiT("إلغاء")) }
                }
            }
        )
    }

    // تبديل مكان حصة بحصة أخرى من الجدول نفسه (لا إضافة ولا حذف ولا تغيير مادة)
    val src = swapSource
    if (src != null) {
        val base = customSlots ?: OfficialTimetableRepository.getTimetableForLevel(level)
        var targetDay by remember(src.id) { mutableStateOf(src.day) }
        val days = remember(base, showSat) { DayOfWeekAr.values().filter { d -> base.any { it.day == d } || (d == DayOfWeekAr.SAMEDI && showSat) } }
        val candidates = remember(base, targetDay, src.id) {
            base.filter { it.day == targetDay && it.id != src.id }
                .sortedWith(compareBy({ it.periodType.ordinal }, { it.slotIndex }))
        }
        fun periodName(t: TimetablePeriodType) = when (t) {
            TimetablePeriodType.MORNING_BEFORE_RECESS -> "الصباحية الأولى"
            TimetablePeriodType.MORNING_AFTER_RECESS -> "الصباحية الثانية"
            TimetablePeriodType.AFTERNOON -> "المسائية"
        }
        fun slotName(x: OfficialTimetableSlot) =
            if (x.branch.isNotBlank() && x.branch != x.subject) "${x.subject} (${x.branch})" else x.subject
        AlertDialog(
            onDismissRequest = { swapSource = null },
            title = { Text(uiT("تبديل مكان الحصة")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    androidx.compose.material3.Text(slotName(src), fontWeight = FontWeight.Bold, color = BentoPrimary, fontSize = 14.sp)
                    Text(uiT("اختر اليوم ثم الحصة التي تريد تبديل مكانها معها:"), fontSize = 12.sp, color = BentoPrimaryDesc)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(days) { d ->
                            FilterChip(
                                selected = d == targetDay,
                                onClick = { targetDay = d },
                                label = { Text(if (com.example.ui.utils.AppLocalization.lang == "fr") d.frenchName else d.arabicName, fontSize = 12.sp) }
                            )
                        }
                    }
                    if (src.day != targetDay) {
                        Text(uiT("أو انقل الحصة إلى هذا اليوم (دون تبديل):"), fontSize = 12.sp, color = BentoPrimaryDesc)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                TimetablePeriodType.MORNING_BEFORE_RECESS to "الصباحية الأولى",
                                TimetablePeriodType.MORNING_AFTER_RECESS to "الصباحية الثانية",
                                TimetablePeriodType.AFTERNOON to "المسائية"
                            ).forEach { (pt, label) ->
                                OutlinedButton(
                                    onClick = {
                                        mutateTimetable { l ->
                                            val nextIdx = (l.filter { it.day == targetDay }.maxOfOrNull { it.slotIndex } ?: 0) + 1
                                            l.map { if (it.id == src.id) it.copy(day = targetDay, periodType = pt, slotIndex = nextIdx) else it }
                                        }
                                        swapSource = null
                                    },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 0.dp)
                                ) { Text(uiT(label), fontSize = 11.sp, maxLines = 1) }
                            }
                        }
                    }
                    LazyColumn(Modifier.heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(candidates, key = { it.id }) { c ->
                            OutlinedCard(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    mutateTimetable { l ->
                                        l.map {
                                            when (it.id) {
                                                src.id -> it.copy(day = c.day, periodType = c.periodType, slotIndex = c.slotIndex)
                                                c.id -> it.copy(day = src.day, periodType = src.periodType, slotIndex = src.slotIndex)
                                                else -> it
                                            }
                                        }
                                    }
                                    swapSource = null
                                }
                            ) {
                                Column(Modifier.padding(10.dp)) {
                                    androidx.compose.material3.Text(slotName(c), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(uiT(periodName(c.periodType)), fontSize = 11.sp, color = BentoPrimaryDesc)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { swapSource = null }) { Text(uiT("إلغاء")) } }
        )
    }

    // 4. HIJRI ADJUSTMENT CALENDAR PICKER DIALOG
    if (showAdjustDialog) {
        Dialog(onDismissRequest = { showAdjustDialog = false }) {
            var tempDay by remember { mutableStateOf(hijriDay) }
            var tempMonth by remember { mutableStateOf(hijriMonth) }
            var tempYear by remember { mutableStateOf(hijriYear) }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                border = BorderStroke(1.5.dp, BentoPrimary.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = uiT("تعديل التاريخ الهجري محلياً"),
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = BentoPrimary,
                        textAlign = TextAlign.Center
                    )

                    HorizontalDivider(color = BentoGrayOutline.copy(alpha = 0.3f))

                    // 1. Year Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { if (tempYear > 1440) tempYear-- }) {
                            Icon(Icons.Default.Remove, contentDescription = "السنة السابقة", tint = BentoPrimary)
                        }
                        Text(
                            text = uiTf("السنة: {0} هـ", tempYear),
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = BentoPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        IconButton(onClick = { tempYear++ }) {
                            Icon(Icons.Default.Add, contentDescription = "السنة التالية", tint = BentoPrimary)
                        }
                    }

                    // 2. Month selector (Chips row)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = uiT("الشهر الهجري المعتمد:"),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoPrimaryDesc
                        )
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp)
                        ) {
                            itemsIndexed(hijriMonthNames) { idx, name ->
                                val monthNum = idx + 1
                                val isSelected = tempMonth == monthNum
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) BentoPrimary else Color(0xFFF1F5F9))
                                        .clickable { tempMonth = monthNum }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = name,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else BentoPrimary
                                    )
                                }
                            }
                        }
                    }

                    // 3. Day picker (Grid of 30 days)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = uiT("يوم الشهر:"),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoPrimaryDesc
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            for (row in 0..4) { // 5 rows
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    for (col in 1..6) { // 6 columns = 30 days total
                                        val dayNum = row * 6 + col
                                        val isSelected = tempDay == dayNum
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1.2f)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isSelected) BentoPrimary else Color(0xFFF1F5F9))
                                                .clickable { tempDay = dayNum },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$dayNum",
                                                color = if (isSelected) Color.White else BentoPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Live preview text
                    val selectedMonthName = hijriMonthNames.getOrNull(tempMonth - 1) ?: ""
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = BentoLightLavender.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = uiTf("التاريخ الهجري المحدد: {0} {1} {2} هـ", tempDay, selectedMonthName, tempYear),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(8.dp)
                        )
                    }

                    // Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TextButton(
                            onClick = { showAdjustDialog = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(uiT("إلغاء"), fontWeight = FontWeight.Bold, color = BentoPrimaryDesc)
                        }

                        TextButton(
                            onClick = {
                                hijriOffset = 0L
                                prefs.edit().putLong("hijri_offset_days_v2", 0L).apply()
                                showAdjustDialog = false
                            },
                            modifier = Modifier.weight(1.2f)
                        ) {
                            Text(uiT("إعادة الضبط"), color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                try {
                                    val selectedHijri = HijrahDate.of(tempYear, tempMonth, tempDay)
                                    val targetGregorian = LocalDate.from(selectedHijri)
                                    val computedOffset = ChronoUnit.DAYS.between(LocalDate.now(), targetGregorian)
                                    hijriOffset = computedOffset
                                    prefs.edit().putLong("hijri_offset_days_v2", computedOffset).apply()
                                } catch (e: Exception) {
                                    try {
                                        // fallback for short month lengths
                                        val selectedHijri = HijrahDate.of(tempYear, tempMonth, 29)
                                        val targetGregorian = LocalDate.from(selectedHijri)
                                        val computedOffset = ChronoUnit.DAYS.between(LocalDate.now(), targetGregorian)
                                        hijriOffset = computedOffset
                                        prefs.edit().putLong("hijri_offset_days_v2", computedOffset).apply()
                                    } catch (e2: Exception) {
                                        // ignore
                                    }
                                }
                                showAdjustDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary),
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(uiT("حفظ التعديل"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PeriodHeaderCard(
    title: String,
    timeRange: String,
    accentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp, 16.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(accentColor)
            )
            com.example.ui.utils.BiText(
                ar = title,
                fontSize = 13.sp,
                frSize = 9.5.sp,
                fontWeight = FontWeight.Black,
                color = BentoPrimary
            )
        }

        Surface(
            shape = RoundedCornerShape(6.dp),
            color = accentColor.copy(alpha = 0.1f)
        ) {
            Text(
                text = timeRange,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun EmptyPeriodCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
        border = BorderStroke(0.8.dp, BentoGrayOutline.copy(alpha = 0.3f))
    ) {
        com.example.ui.utils.BiText(
            ar = "لا توجد حصص مبرمجة في هذه الفترة",
            fontSize = 11.sp,
            frSize = 8.sp,
            color = BentoPrimaryDesc.copy(alpha = 0.6f),
            center = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        )
    }
}

@Composable
private fun RecessCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2F1)),
        border = BorderStroke(1.dp, Color(0xFF4DB6AC).copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    modifier = Modifier.size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Coffee,
                            contentDescription = null,
                            tint = Color(0xFF00695C),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                com.example.ui.utils.BiText(
                    ar = "استراحة مبرمجة بيداغوجياً",
                    fontSize = 12.sp,
                    frSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF00695C)
                )
            }

            com.example.ui.utils.BiText(
                ar = "15 دقيقة",
                fontSize = 11.sp,
                frSize = 8.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF00695C),
                center = true
            )
        }
    }
}

@Composable
private fun TimetableSlotCard(
    slot: OfficialTimetableSlot,
    editMode: Boolean = false,
    onSwap: () -> Unit = {}
) {
    val icon = remember(slot.subject, slot.branch) {
        val sub = slot.subject.lowercase()
        val br = slot.branch.lowercase()
        when {
            sub.contains("قرآن") || sub.contains("عقيدة") || sub.contains("حديث") || sub.contains("عبادات") || sub.contains("سيرة") || sub.contains("أخلاق") || sub.contains("إسلام") -> Icons.Default.Star
            sub.contains("عرب") || sub.contains("قراءة") || sub.contains("كتابة") || sub.contains("تعبير") || sub.contains("إملاء") || sub.contains("خط") || sub.contains("نحو") || sub.contains("صرف") -> Icons.Default.Translate
            slot.isFrench || sub.contains("fran") -> Icons.Default.Language
            sub.contains("رياضيات") || sub.contains("حساب") || sub.contains("قياس") || sub.contains("هندسة") -> Icons.Default.Calculate
            sub.contains("رياضة") || sub.contains("بدنية") -> Icons.Default.SportsBasketball
            sub.contains("علم") || sub.contains("علوم") || sub.contains("بيئة") || sub.contains("صحة") || sub.contains("سلامة") || sub.contains("غذاء") || sub.contains("تغذية") || sub.contains("تجريب") -> Icons.Default.Science
            sub.contains("مدنية") || sub.contains("مواطنة") || sub.contains("حياتية") || sub.contains("سلوك") || sub.contains("جغرافيا") || sub.contains("تاريخ") || sub.contains("إعلام") || sub.contains("اتصال") -> Icons.Default.Public
            sub.contains("فنية") || sub.contains("يدوية") || sub.contains("رسم") || sub.contains("أعمال") -> Icons.Default.Palette
            else -> Icons.Default.MenuBook
        }
    }

    val cardBorderColor = if (slot.isFrench) Color(0xFFBBDEFB) else BentoGrayOutline.copy(alpha = 0.5f)
    val iconBgColor = if (slot.isFrench) Color(0xFFE3F2FD) else BentoLightLavender

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.2.dp, cardBorderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = iconBgColor,
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (icon == Icons.Default.Translate) {
                            // مادة اللغة العربية: حرف «ع» بدل الأيقونة الصينية
                            Text("ع", color = BentoPrimary, fontSize = 16.sp, fontWeight = FontWeight.Black)
                        } else {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = BentoPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    com.example.ui.utils.BiText(
                        ar = if (slot.branch.isNotBlank() && slot.branch != slot.subject) {
                            "${slot.subject} (${slot.branch})"
                        } else {
                            slot.subject
                        },
                        fr = null, // أسماء المواد كما تُدرَّس: الفرنسية بالفرنسية وغيرها بالعربية مهما كانت لغة التطبيق
                        fontSize = 13.sp,
                        frSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoPrimary,
                        maxLines = 2
                    )
                    
                    if (slot.isFrench) {
                        Text(
                            text = "Programme de Français",
                            fontSize = 10.sp,
                            color = Color(0xFF1976D2),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (editMode) {
                IconButton(onClick = onSwap, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.SwapVert, contentDescription = "تبديل المكان", tint = BentoPrimary, modifier = Modifier.size(20.dp))
                }
            }
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0xFFF1F5F9)
            ) {
                com.example.ui.utils.BiText(
                    ar = "${slot.durationMinutes} دقيقة",
                    fr = "${slot.durationMinutes} min",
                    fontSize = 10.5.sp,
                    frSize = 8.sp,
                    fontWeight = FontWeight.Black,
                    color = BentoPrimaryDesc,
                    center = true,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
        }
    }
}

/**
 * يجمع حصص الفرنسية في اليوم [day]: كل حصة فرنسية خارجه تبدّل مكانها بحصة غير فرنسية فيه
 * (الأقرب إلى آخر اليوم). ما لا يتسع له اليوم يُحذف من الجدول الشخصي.
 * النتيجة: (الجدول الجديد، عدد الحصص المنقولة، عدد الحصص المحذوفة)
 */
private fun consolidateFrenchInOneDay(
    base: List<OfficialTimetableSlot>,
    day: DayOfWeekAr
): Triple<List<OfficialTimetableSlot>, Int, Int> {
    val order = compareBy<OfficialTimetableSlot>({ it.day.ordinal }, { it.periodType.ordinal }, { it.slotIndex })
    val movers = base.filter { it.isFrench && it.day != day }.sortedWith(order)
    val room = base.filter { !it.isFrench && it.day == day }
        .sortedWith(compareBy<OfficialTimetableSlot>({ it.periodType.ordinal }, { it.slotIndex }).reversed())
    val k = minOf(movers.size, room.size)
    val moving = movers.take(k)
    val removed = movers.drop(k).map { it.id }.toSet()
    val targets = room.take(k).sortedWith(compareBy({ it.periodType.ordinal }, { it.slotIndex }))
    val newPos = HashMap<String, OfficialTimetableSlot>() // id -> الحصة التي تأخذ مكانها
    moving.forEachIndexed { i, m -> newPos[m.id] = targets[i]; newPos[targets[i].id] = m }
    val result = base.filter { it.id !in removed }.map { s ->
        val p = newPos[s.id]
        if (p != null) s.copy(day = p.day, periodType = p.periodType, slotIndex = p.slotIndex) else s
    }
    return Triple(result, k, removed.size)
}
