package com.example.ui.screens

import com.example.compat.*
import kotlinx.coroutines.IO
import com.example.ui.utils.BiText
import com.example.ui.utils.BiFr
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.data.concours.ConcoursRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.models.ClassSection
import com.example.data.planning.AnnualLessonItem
import com.example.data.planning.AnnualPlanningProgress
import com.example.data.planning.AnnualPlanningProgressManager
import com.example.data.planning.AnnualPlanningRepository
import com.example.data.planning.canonical.CanonicalAnnualPlan
import com.example.data.planning.canonical.CanonicalLessonInstance
import com.example.data.planning.canonical.CanonicalLocalMarker
import com.example.data.planning.canonical.CanonicalSubject
import com.example.data.planning.canonical.CanonicalUnit
import com.example.data.planning.canonical.OfficialAnnualPlanningRepository
import com.example.ui.theme.BentoGrayOutline
import com.example.ui.theme.BentoLightLavender
import com.example.ui.theme.BentoPrimary
import com.example.ui.theme.BentoPrimaryDesc

// -----------------------------------------------------------------------------
// MAIN ENTRY POINT: ANNUAL PLANNING SUBVIEW
// -----------------------------------------------------------------------------
@Composable
fun AnnualPlanningSubview(
    activeClass: ClassSection,
    viewModel: com.example.ui.TeacherViewModel? = null,
    onUpdateLevel: ((Int) -> Unit)? = null
) {
    // أسماء المواد في التخطيط السنوي تبقى كما هي (العربية عربية والفرنسية فرنسية) مهما كانت لغة التطبيق
    androidx.compose.runtime.CompositionLocalProvider(LocalKeepSubjects provides true, com.example.ui.utils.LocalKeepContent provides true) {
        AnnualPlanningSubviewImpl(activeClass, viewModel, onUpdateLevel)
    }
}

@Composable
private fun AnnualPlanningSubviewImpl(
    activeClass: ClassSection,
    viewModel: com.example.ui.TeacherViewModel? = null,
    onUpdateLevel: ((Int) -> Unit)? = null
) {
    val context = LocalContext.current
    val level = remember(activeClass.level, activeClass.id, activeClass.name) {
        AnnualPlanningRepository.resolveLevel(activeClass)
    }

    if (level !in 1..6) {
        UnassignedLevelCard(
            activeClass = activeClass,
            onSelectLevel = { lvl ->
                onUpdateLevel?.invoke(lvl)
                viewModel?.updateClassSectionLevel(activeClass.id, lvl)
            }
        )
        return
    }

    val levelCode = remember(level) { OfficialAnnualPlanningRepository.getLevelCodeFromInt(level) }
    val levelTitle = remember(levelCode) { OfficialAnnualPlanningRepository.getLevelTitle(levelCode) }
    val plan = remember(levelCode) { OfficialAnnualPlanningRepository.getLevelPlan(context, levelCode) }

    var progressState by remember(activeClass.id) {
        mutableStateOf(AnnualPlanningProgressManager.getProgress(context, activeClass.id))
    }

    fun refreshProgress() {
        progressState = AnnualPlanningProgressManager.getProgress(context, activeClass.id)
    }

    AnnualPlanningScreenContent(
        activeClass = activeClass,
        level = level,
        levelCode = levelCode,
        levelTitle = levelTitle,
        plan = plan,
        progressState = progressState,
        onRefreshProgress = { refreshProgress() },
        viewModel = viewModel
    )
}

// -----------------------------------------------------------------------------
// SCREEN CONTENT WITH TERMS ACCORDION & COLOR KEY
// -----------------------------------------------------------------------------
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// DYNAMIC NAV LEVEL ENUM
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
private enum class NavLevel {
    TERMS, WEEKS, SUBJECTS, DOMAINS, LESSONS, PREPARATION,
    // عرض «حسب المواد»: الفصل ← المادة ← المجال ← العناوين
    S_SUBJECTS, S_DOMAINS, S_TITLES,
    // عرض «حسب الكفايات»: الفصل ← المادة ← المجال ← الكفاية ← الوحدات
    C_UNITS,
    // لائحة العناوين المفضلة
    FAVORITES
}

/** دروس فصل معيّن (دون بنود المحطات المولَّدة) */
private fun termLessonsOf(context: Context, levelCode: String, term: Int): List<CanonicalLessonInstance> {
    val weeks = OfficialAnnualPlanningRepository.getWeeksForFasl(context, levelCode, term).toSet()
    return OfficialAnnualPlanningRepository.getAllLessonInstances(context, levelCode)
        .filter { it.semaine in weeks && !isStationInst(it) }
}

private fun lessonMatchesSubject(l: CanonicalLessonInstance, s: CanonicalSubject): Boolean =
    l.matiere.equals(s.nom, ignoreCase = true) || l.matiere.equals(s.code, ignoreCase = true)

/** العناوين المفضلة من الفصول المفعّلة فقط، مرتبة بالمادة ثم الأسبوع (الجزء الأول لكل درس) */
private fun favoriteLessonsOf(
    context: Context, activeClass: ClassSection, levelCode: String, level: Int, favorites: Set<String>
): List<CanonicalLessonInstance> {
    if (favorites.isEmpty()) return emptyList()
    return (1..3).filter { activeClass.isTermUnlocked(it) }
        .flatMap { termLessonsOf(context, levelCode, it) }
        .filter { lessonKeyOf(level, it) in favorites }
        .distinctBy { lessonKeyOf(level, it) }
        .sortedWith(compareBy({ it.matiere }, { it.semaine }, { it.partie }))
}

private fun lessonKeyOf(level: Int, l: CanonicalLessonInstance): String =
    l.lesson_unit_id.ifBlank { "${level}_w${l.semaine}_${l.partie}" }

private data class RestoredPlanPlace(
    val levels: List<NavLevel>,
    val term: Int?,
    val week: Int?,
    val subject: CanonicalSubject?,
    val domain: String?,
    val lesson: CanonicalLessonInstance?
)

@Composable
private fun AnnualPlanningScreenContent(
    activeClass: ClassSection,
    level: Int,
    levelCode: String,
    levelTitle: String,
    plan: CanonicalAnnualPlan?,
    progressState: AnnualPlanningProgress,
    onRefreshProgress: () -> Unit,
    viewModel: com.example.ui.TeacherViewModel? = null
) {
    val context = LocalContext.current

    // Screen Security Enforcer (FLAG_SECURE) to prevent screenshotting, recording, and recent app previews
    DisposableEffect(Unit) {
        val activity = context as? android.app.Activity
        
        // مدير الأقسام وحده مسموح له بلقطات الشاشة وتسجيلها؛ باقي المستخدمين يبقون محميين
        val secureEnabled = !com.example.data.security.ScreenSecurity.isCaptureAllowedForCurrentUser()
        if (secureEnabled) {
            com.example.data.security.ScreenSecurity.acquire(activity)
        }
        onDispose {
            if (secureEnabled) {
                com.example.data.security.ScreenSecurity.release(activity)
            }
        }
    }

    // School Start Date & Current Week
    val schoolStartDateStr = remember(activeClass.id, activeClass.academicYear, progressState) {
        AnnualPlanningProgressManager.getSchoolStartDateString(context, activeClass.id, activeClass.academicYear)
    }
    val calculatedCurrentWeek = remember(activeClass.id, activeClass.academicYear, schoolStartDateStr) {
        AnnualPlanningProgressManager.calculateCurrentWeekFromStartDate(context, activeClass.id, activeClass.academicYear)
    }

    // Drill-down State Machine History
    val lastPlaceKey = "plan_" + activeClass.id + "_"
    val restoredPlace = remember(activeClass.id) {
        val store = com.example.data.state.LastPlaceStore
        val levels = mutableListOf(NavLevel.TERMS)
        var rTerm: Int? = null
        var rWeek: Int? = null
        var rSubject: CanonicalSubject? = null
        var rDomain: String? = null
        var rLesson: CanonicalLessonInstance? = null
        try {
            val savedLevels = (store.getString(context, lastPlaceKey + "nav") ?: "")
                .split(",")
                .mapNotNull { name -> NavLevel.values().find { it.name == name } }
            val t = store.getInt(context, lastPlaceKey + "term")
            if (savedLevels.contains(NavLevel.WEEKS) && t != null && activeClass.isTermUnlocked(t)) {
                rTerm = t
                levels.add(NavLevel.WEEKS)
                val w = store.getInt(context, lastPlaceKey + "week")
                if (savedLevels.contains(NavLevel.SUBJECTS) && w != null && w in 1..38) {
                    rWeek = w
                    levels.add(NavLevel.SUBJECTS)
                    val sCode = store.getString(context, lastPlaceKey + "subject")
                    val s = if (sCode != null) OfficialAnnualPlanningRepository.getSubjects(context, levelCode).find { it.code == sCode } else null
                    if (savedLevels.contains(NavLevel.DOMAINS) && s != null) {
                        rSubject = s
                        levels.add(NavLevel.DOMAINS)
                        val d = store.getString(context, lastPlaceKey + "domain")
                        if (savedLevels.contains(NavLevel.LESSONS) && d != null) {
                            rDomain = d
                            levels.add(NavLevel.LESSONS)
                            val lId = store.getString(context, lastPlaceKey + "lesson")
                            val lPart = store.getInt(context, lastPlaceKey + "lesson_part") ?: 1
                            val l = if (lId != null) OfficialAnnualPlanningRepository.getLessonInstancesForWeek(context, levelCode, w)
                                .find { it.lesson_unit_id == lId && it.partie == lPart } else null
                            if (savedLevels.contains(NavLevel.PREPARATION) && l != null) {
                                rLesson = l
                                levels.add(NavLevel.PREPARATION)
                            }
                        }
                    }
                }
            }
            else if (savedLevels.contains(NavLevel.S_SUBJECTS) && t != null && activeClass.isTermUnlocked(t)) {
                // عرض «حسب المواد»: نفس فحص التفعيل أعلاه
                rTerm = t
                levels.add(NavLevel.S_SUBJECTS)
                val sCode = store.getString(context, lastPlaceKey + "subject")
                val s = if (sCode != null) OfficialAnnualPlanningRepository.getSubjects(context, levelCode).find { it.code == sCode } else null
                if (savedLevels.contains(NavLevel.S_DOMAINS) && s != null) {
                    rSubject = s
                    levels.add(NavLevel.S_DOMAINS)
                    val d = store.getString(context, lastPlaceKey + "domain")
                    if ((savedLevels.contains(NavLevel.S_TITLES) || savedLevels.contains(NavLevel.C_UNITS)) && d != null) {
                        rDomain = d
                        levels.add(if (savedLevels.contains(NavLevel.C_UNITS)) NavLevel.C_UNITS else NavLevel.S_TITLES)
                        val lId = store.getString(context, lastPlaceKey + "lesson")
                        val lPart = store.getInt(context, lastPlaceKey + "lesson_part") ?: 1
                        val l = if (lId != null) termLessonsOf(context, levelCode, t)
                            .find { it.lesson_unit_id == lId && it.partie == lPart } else null
                        if (savedLevels.contains(NavLevel.PREPARATION) && l != null) {
                            rLesson = l
                            rWeek = l.semaine
                            levels.add(NavLevel.PREPARATION)
                        }
                    }
                }
            }
            else if (savedLevels.contains(NavLevel.FAVORITES)) {
                levels.add(NavLevel.FAVORITES)
                val lId = store.getString(context, lastPlaceKey + "lesson")
                val lPart = store.getInt(context, lastPlaceKey + "lesson_part") ?: 1
                if (savedLevels.contains(NavLevel.PREPARATION) && lId != null) {
                    val l = (1..3).filter { activeClass.isTermUnlocked(it) }
                        .flatMap { termLessonsOf(context, levelCode, it) }
                        .find { it.lesson_unit_id == lId && it.partie == lPart }
                    if (l != null) { rLesson = l; rWeek = l.semaine; levels.add(NavLevel.PREPARATION) }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        RestoredPlanPlace(levels, rTerm, rWeek, rSubject, rDomain, rLesson)
    }
    val navHistory = remember { mutableStateListOf<NavLevel>(*restoredPlace.levels.toTypedArray()) }
    var selectedTerm by remember { mutableStateOf<Int?>(restoredPlace.term) }
    var selectedWeek by remember { mutableStateOf<Int?>(restoredPlace.week) }
    var selectedSubject by remember { mutableStateOf<CanonicalSubject?>(restoredPlace.subject) }
    var openedExamCode by remember { mutableStateOf<String?>(null) }
    var selectedDomain by remember { mutableStateOf<String?>(restoredPlace.domain) }
    var selectedLesson by remember { mutableStateOf<CanonicalLessonInstance?>(restoredPlace.lesson) }
    var favorites by remember(activeClass.id) { mutableStateOf(com.example.data.planning.LessonFavoritesStore.load(context, activeClass.id)) }
    val onToggleFavorite: (String) -> Unit = { id ->
        favorites = com.example.data.planning.LessonFavoritesStore.toggle(context, activeClass.id, id)
    }
    // طريقة العرض المختارة: false = حسب الأسابيع (الأصلية) ، true = حسب المواد
    // 0 = حسب الأسابيع، 1 = حسب المواد، 2 = حسب الكفايات
    var viewMode by remember {
        mutableStateOf(
            try {
                com.example.data.state.LastPlaceStore.getInt(context, "plan_view_mode")
                    ?: if (com.example.data.state.LastPlaceStore.getBoolean(context, "plan_view_by_subject")) 1 else 0
            } catch (e: Exception) { 0 }
        )
    }

    // Intercept system back button to back-navigate through the hierarchy
    BackHandler(enabled = navHistory.size > 1) {
        if (navHistory.size > 1) {
            navHistory.removeAt(navHistory.lastIndex)
        }
    }

    fun goBack() {
        if (navHistory.size > 1) {
            navHistory.removeAt(navHistory.lastIndex)
        }
    }

    LaunchedEffect(navHistory.toList(), selectedTerm, selectedWeek, selectedSubject?.code, selectedDomain, selectedLesson?.lesson_unit_id, selectedLesson?.partie) {
        val store = com.example.data.state.LastPlaceStore
        store.putString(context, lastPlaceKey + "nav", navHistory.joinToString(",") { it.name })
        store.putInt(context, lastPlaceKey + "term", selectedTerm)
        store.putInt(context, lastPlaceKey + "week", selectedWeek)
        store.putString(context, lastPlaceKey + "subject", selectedSubject?.code)
        store.putString(context, lastPlaceKey + "domain", selectedDomain)
        store.putString(context, lastPlaceKey + "lesson", selectedLesson?.lesson_unit_id)
        store.putInt(context, lastPlaceKey + "lesson_part", selectedLesson?.partie)
    }

    val currentLevel = navHistory.last()

    if (currentLevel == NavLevel.PREPARATION && selectedLesson != null && selectedWeek != null) {
        // Render the preparation sheet itself inside the same view space, with correct path and FLAG_SECURE
        val dummyItem = remember(selectedLesson, selectedWeek) {
            AnnualLessonItem(
                id = selectedLesson!!.lesson_unit_id,
                level = level,
                week = selectedWeek!!,
                weekEnd = selectedWeek!!,
                subject = selectedLesson!!.matiere,
                domain = selectedLesson!!.domaine,
                title = selectedLesson!!.titre_officiel,
                competency = selectedLesson!!.competence,
                isFrench = isMatiereFrench(selectedLesson!!.matiere)
            )
        }
        var followUp by remember(selectedLesson) { mutableStateOf<Pair<String, String>?>(null) }
        val fu = followUp
        if (fu != null && viewModel != null) {
            val allStudents by viewModel.students.collectAsState()
            val cls = remember(allStudents, activeClass.id) { allStudents.filter { it.classId == activeClass.id }.sortedBy { it.id } }
            CompetencyAssessmentScreen(
                viewModel = viewModel,
                section = activeClass,
                students = cls,
                onClose = { followUp = null },
                initialDisc = fu.first,
                initialSphere = fu.second
            )
            return
        }
        LessonProposalScreen(
            lesson = dummyItem,
            currentWeek = selectedWeek!!,
            classId = activeClass.id,
            onOpenFollowUp = if (viewModel != null) ({ d, sp -> followUp = d to sp }) else null,
            onBack = { goBack() }
        )
        return
    }

    var showConcoursGuide by remember {
        mutableStateOf(
            level == 6 &&
            (activeClass.isTermUnlocked(2) || activeClass.isTermUnlocked(3)) &&
            com.example.data.state.LastPlaceStore.getBoolean(context, lastPlaceKey + "concours")
        )
    }
    LaunchedEffect(showConcoursGuide) {
        com.example.data.state.LastPlaceStore.putBoolean(context, lastPlaceKey + "concours", showConcoursGuide)
    }

    var concoursStart by remember { mutableStateOf<String?>(null) }
    if (showConcoursGuide) {
        ConcoursGuideScreen(onBack = { showConcoursGuide = false; concoursStart = null }, initialSection = concoursStart)
        return
    }

    val isUnlocked = activeClass.isTermUnlocked(2) || activeClass.isTermUnlocked(3)
    var subjectsCount by remember { mutableStateOf(0) }
    var totalExercisesCount by remember { mutableStateOf(0) }
    var solvedTopics by remember { mutableStateOf(0) }
    var imtiazTopics by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        val counts = withContext(Dispatchers.IO) {
            Triple(
                ConcoursRepository.getSubjects(context).size to ConcoursRepository.getTotalExercisesCount(context),
                concoursSolvedCount(context), concoursImtiazCount(context)
            )
        }
        subjectsCount = counts.first.first
        totalExercisesCount = counts.first.second
        solvedTopics = counts.second
        imtiazTopics = counts.third
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // STICKY HIERARCHICAL HEADER
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, BentoGrayOutline.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                    // Dynamic Count Badge (الأعداد تُحسب ديناميكيًا من المجموعات الفعلية)
                    val activeInstances = remember(currentLevel, selectedTerm, selectedWeek, selectedSubject, selectedDomain, levelCode, favorites) {
                        when (currentLevel) {
                            NavLevel.FAVORITES -> favoriteLessonsOf(context, activeClass, levelCode, level, favorites)
            NavLevel.S_SUBJECTS -> termLessonsOf(context, levelCode, selectedTerm ?: 1)
                            NavLevel.S_DOMAINS -> termLessonsOf(context, levelCode, selectedTerm ?: 1).filter { l -> selectedSubject?.let { lessonMatchesSubject(l, it) } ?: false }
                            NavLevel.S_TITLES, NavLevel.C_UNITS -> termLessonsOf(context, levelCode, selectedTerm ?: 1).filter { l ->
                                (selectedSubject?.let { lessonMatchesSubject(l, it) } ?: false) && l.domaine == selectedDomain
                            }
                            NavLevel.TERMS -> OfficialAnnualPlanningRepository.getAllLessonInstances(context, levelCode).filter { !isStationInst(it) }
                            NavLevel.WEEKS -> OfficialAnnualPlanningRepository.getAllLessonInstances(context, levelCode).filter { it.fasl == selectedTerm && !isStationInst(it) }
                            NavLevel.SUBJECTS -> OfficialAnnualPlanningRepository.getLessonInstancesForWeek(context, levelCode, selectedWeek ?: 1)
                            NavLevel.DOMAINS -> OfficialAnnualPlanningRepository.getLessonInstancesForWeek(context, levelCode, selectedWeek ?: 1).filter { it.matiere.equals(selectedSubject?.nom, ignoreCase = true) || it.matiere.equals(selectedSubject?.code, ignoreCase = true) }
                            NavLevel.LESSONS -> OfficialAnnualPlanningRepository.getLessonInstancesForWeek(context, levelCode, selectedWeek ?: 1).filter {
                                (it.matiere.equals(selectedSubject?.nom, ignoreCase = true) || it.matiere.equals(selectedSubject?.code, ignoreCase = true)) &&
                                (it.domaine.equals(selectedDomain, ignoreCase = true) || getDomainArabicLabel(context, levelCode, it.domaine).equals(selectedDomain, ignoreCase = true))
                            }
                            else -> emptyList()
                        }
                    }
                    val stationOnly = activeInstances.isNotEmpty() && activeInstances.all { isStationInst(it) }
                    val activeCount = activeInstances.count { !isStationInst(it) }
                    val booksAndBoards = remember(activeInstances, levelCode) {
                        com.example.data.planning.LessonPreparationRepository.countBooksAndBoards(context, levelCode, activeInstances.filter { !isStationInst(it) })
                    }

                    val countLabel = if (activeCount > 10) uiT("تحضيراً") else uiT("تحاضير")
                    val stationHeader = stationOnly
                    val stackHeader = com.example.ui.utils.BiFr.enabled || androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f
                    val headerChips: @Composable (Alignment.Horizontal) -> Unit = { al ->
                    Column(horizontalAlignment = al, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                      val headerWeekIsExam = (currentLevel == NavLevel.SUBJECTS) && OfficialAnnualPlanningRepository.getWeekType(context, levelCode, selectedWeek ?: 1).let { cleanLabelExams(it) == "examen" || it == "accueil" }
                      val headerExamProps = examProposalsCount(context, levelCode, selectedWeek ?: 1, headerWeekIsExam, openedExamCode)
                      if (headerWeekIsExam) {
                        CountPill(ar = "$headerExamProps " + (if (headerExamProps > 10) "مقترحاً" else "مقترحات"), fr = "$headerExamProps propositions", bg = Color(0xFFFFEBEE), fg = Color(0xFFC62828))
                      } else if (stationHeader) {
                        val sit = stationSituations(levelCode, activeInstances)
                        CountPill(ar = situationsAr(sit), fr = situationsFr(sit), bg = Color(0xFFFFF3E0), fg = Color(0xFFE65100))
                        EndedCompetenciesPill(endingCompetencies(context, levelCode, activeInstances))
                      } else {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFE8F5E9)
                        ) {
                            BiText(ar = "$activeCount $countLabel", fr = frPreps(activeCount), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFF2E7D32))
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFE3F2FD)
                        ) {
                            BiText(ar = uiTf("محتوى كتب: {0}", booksAndBoards.first), fr = "Contenu livres : ${booksAndBoards.first}", modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFEEEEEE)
                        ) {
                            BiText(ar = uiTf("محتوى سبورات: {0}", booksAndBoards.second), fr = "Contenu tableaux : ${booksAndBoards.second}", modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                        }
                      }
                    }
                    }
                // Top Row: Back button, Section Title, and dynamic preparation counter badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (navHistory.size > 1) {
                            IconButton(
                                onClick = { goBack() },
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(BentoLightLavender, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "الرجوع",
                                    tint = BentoPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            BiText(ar = uiT("التخطيط السنوي للمنهاج الرسمي"), fr = "Planification annuelle du programme officiel", fontSize = 15.sp, fontWeight = FontWeight.Black, color = BentoPrimary, maxLines = 2)
                            BiText(ar = "مفتشية التعليم الأساسي", fr = "Inspection de l'enseignement fondamental", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BentoPrimaryDesc, maxLines = 1)
                        }
                        // مؤشر دائري صغير بنسبة تنزيل صور الكتب؛ يختفي عند الاكتمال
                        val booksPercent by remember { com.example.data.BookPack.downloadProgress(context) }
                            .collectAsState(initial = null)
                        booksPercent?.let { pct ->
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(34.dp)) {
                                CircularProgressIndicator(
                                    progress = { pct / 100f },
                                    modifier = Modifier.size(34.dp),
                                    strokeWidth = 3.dp,
                                    color = BentoPrimary,
                                    trackColor = BentoLightLavender
                                )
                                Text(
                                    text = "$pct%",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black,
                                    color = BentoPrimary
                                )
                            }
                        }
                    }

                    if (!stackHeader) headerChips(Alignment.End)
                }
                if (stackHeader) headerChips(Alignment.Start)

                // Path Breadcrumbs Trail: الفصل ← الأسبوع ← المادة ← المجال
                val breadcrumbsTrail = remember(navHistory.size, selectedTerm, selectedWeek, selectedSubject, selectedDomain) {
                    if (navHistory.contains(NavLevel.FAVORITES)) return@remember "⭐ المفضلة"
                    val trail = mutableListOf<String>()
                    if (navHistory.size > 1 && selectedTerm != null) {
                        trail.add("الفصل ${getFaslArabicName(selectedTerm!!)}")
                    }
                    val subjMode = navHistory.contains(NavLevel.S_SUBJECTS)
                    val off = if (subjMode) 1 else 0
                    if (!subjMode && navHistory.size > 2 && selectedWeek != null) {
                        trail.add("الأسبوع $selectedWeek")
                    }
                    if (navHistory.size > 3 - off && selectedSubject != null) {
                        trail.add(planningSubjectLabel(selectedSubject!!.nom))
                    }
                    if (navHistory.size > 4 - off && selectedDomain != null) {
                        trail.add(getDomainArabicLabel(context, levelCode, selectedDomain!!))
                    }
                    trail.joinToString(" ← ")
                }

                val breadcrumbsFr = remember(navHistory.size, selectedTerm, selectedWeek, selectedSubject, selectedDomain) {
                    if (navHistory.contains(NavLevel.FAVORITES)) return@remember "⭐ Favoris"
                    val trail = mutableListOf<String>()
                    if (navHistory.size > 1 && selectedTerm != null) trail.add(termFr(selectedTerm!!))
                    val subjMode = navHistory.contains(NavLevel.S_SUBJECTS)
                    val off = if (subjMode) 1 else 0
                    if (!subjMode && navHistory.size > 2 && selectedWeek != null) trail.add("Semaine $selectedWeek")
                    if (navHistory.size > 3 - off && selectedSubject != null) {
                        val ar = planningSubjectLabel(selectedSubject!!.nom)
                        trail.add(ar)
                    }
                    if (navHistory.size > 4 - off && selectedDomain != null) trail.add(getDomainArabicLabel(context, levelCode, selectedDomain!!))
                    trail.joinToString(" ← ")
                }

                if (breadcrumbsTrail.isNotEmpty()) {
                    BiText(ar = breadcrumbsTrail, fr = breadcrumbsFr, modifier = Modifier.padding(horizontal = 4.dp), fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = BentoPrimaryDesc, maxLines = 1)
                }
            }
        }

        // SCROLLABLE LIST OF CONTENT BASED ON navHistory.last()
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (currentLevel) {
                NavLevel.TERMS -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.weight(1f)) {
                            TermsListScreen(
                                context = context,
                                activeClass = activeClass,
                                levelCode = levelCode,
                                onTermSelected = { termNum ->
                                    // الفحص نفسه للعرضين: الفصل المقفل لا يصل إلى هنا (يُعالَج في onLockedTermSelected)
                                    if (!activeClass.isTermUnlocked(termNum)) return@TermsListScreen
                                    selectedTerm = termNum
                                    navHistory.add(if (viewMode != 0) NavLevel.S_SUBJECTS else NavLevel.WEEKS)
                                },
                                onLockedTermSelected = { termNum ->
                                    Toast.makeText(
                                        context,
                                        com.example.ui.utils.uiT("لفتح هذا الفصل، اذهب إلى صفحة النتائج واضغط على زر اختيار الفصل، ومنها يمكنك تفعيل اشتراكك."),
                                        Toast.LENGTH_LONG
                                    ).show()
                                },
                                footerContent = if (level == 6) {
                                    {
                                        // ثلاثة عناوين تظهر لكل مستخدم (حتى غير المفعّل) مع رمز القفل؛ والفتح يحتاج الفصل الثاني أو الثالث
                                        @Composable
                                        fun concoursEntry(title: String, sub: String, target: String) {
                                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                                Card(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .widthIn(max = 500.dp)
                                                        .clickable {
                                                            if (isUnlocked) {
                                                                concoursStart = target
                                                                showConcoursGuide = true
                                                            } else {
                                                                Toast.makeText(
                                                                    context,
                                                                    com.example.ui.utils.uiT("لفتح هذه الصفحة، اذهب إلى صفحة النتائج واضغط على زر اختيار الفصل، ومنها يمكنك تفعيل اشتراكك."),
                                                                    Toast.LENGTH_LONG
                                                                ).show()
                                                            }
                                                        },
                                                    shape = RoundedCornerShape(16.dp),
                                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                    border = BorderStroke(1.5.dp, BentoPrimary.copy(alpha = 0.4f)),
                                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                            Text(text = title, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = BentoPrimary)
                                                            Text(text = sub, fontSize = 12.5.sp, color = BentoPrimaryDesc, fontWeight = FontWeight.Medium)
                                                            if (target == "ex") {
                                                                com.example.data.concours.ConcoursRepository.lastError?.let { err ->
                                                                    Text(text = err, fontSize = 10.sp, color = Color(0xFFC62828))
                                                                }
                                                            }
                                                        }
                                                        if (!isUnlocked) {
                                                            Surface(shape = CircleShape, color = Color(0xFFFFEBEE), modifier = Modifier.size(34.dp)) {
                                                                Box(contentAlignment = Alignment.Center) {
                                                                    Icon(
                                                                        imageVector = Icons.Default.Lock,
                                                                        contentDescription = "مقفل",
                                                                        tint = Color(0xFFD32F2F),
                                                                        modifier = Modifier.size(16.dp)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                            concoursEntry(
                                                uiT("دليل النجاح في مسابقة دخول سنة أولى إعدادية"),
                                                uiTf("{0} مواد • {1} تمرين", subjectsCount, totalExercisesCount), "ex"
                                            )
                                            concoursEntry(
                                                uiT("مواضيع وحلول مسابقة دخول سنة أولى إعدادية"),
                                                uiTf("{0} موضوعًا مع التصحيح • 2005 - 2026", solvedTopics), "solved"
                                            )
                                            concoursEntry(
                                                uiT("مواضيع وحلول مسابقة الامتياز"),
                                                uiTf("{0} موضوعًا • 2013 - 2022", imtiazTopics), "imtiaz"
                                            )
                                        }
                                    }
                                } else null
                            )
                        }
                    }
                }
                NavLevel.WEEKS -> {
                  Column(modifier = Modifier.fillMaxSize()) {
                    InTermViewToggle(viewMode, currentLevel) { v, target -> viewMode = v; navHistory[navHistory.lastIndex] = target
                        try { com.example.data.state.LastPlaceStore.putInt(context, "plan_view_mode", v) } catch (e: Exception) { } }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(modifier = Modifier.weight(1f)) {
                    WeeksListScreen(
                        context = context,
                        levelCode = levelCode,
                        selectedTerm = selectedTerm ?: 1,
                        calculatedCurrentWeek = calculatedCurrentWeek,
                        progressState = progressState,
                        onWeekSelected = { weekNum ->
                            selectedWeek = weekNum
                            navHistory.add(NavLevel.SUBJECTS)
                        },
                        onToggleWeekCompleted = { weekNum ->
                            AnnualPlanningProgressManager.toggleWeekCompletion(context, activeClass.id, weekNum)
                            onRefreshProgress()
                        }
                    )
                    }
                  }
                }
                NavLevel.SUBJECTS -> {
                    SubjectsListScreen(
                        context = context,
                        levelCode = levelCode,
                        selectedWeek = selectedWeek ?: 1,
                        plan = plan,
                        onBack = { goBack() },
                        onExamSubjectOpened = { openedExamCode = it },
                        activeClass = activeClass,
                        viewModel = viewModel,
                        onSubjectSelected = { subject ->
                            selectedSubject = subject
                            navHistory.add(NavLevel.DOMAINS)
                        }
                    )
                }
                NavLevel.DOMAINS -> {
                    DomainsListScreen(
                        context = context,
                        levelCode = levelCode,
                        selectedWeek = selectedWeek ?: 1,
                        selectedSubject = selectedSubject!!,
                        plan = plan,
                        onDomainSelected = { domain ->
                            selectedDomain = domain
                            navHistory.add(NavLevel.LESSONS)
                        }
                    )
                }
                NavLevel.LESSONS -> {
                    LessonsListScreen(
                        context = context,
                        level = level,
                        levelCode = levelCode,
                        selectedWeek = selectedWeek ?: 1,
                        selectedSubject = selectedSubject!!,
                        selectedDomain = selectedDomain ?: "",
                        plan = plan,
                        progressState = progressState,
                        favorites = favorites,
                        onToggleFavorite = onToggleFavorite,
                        onLessonSelected = { lesson ->
                            selectedLesson = lesson
                            navHistory.add(NavLevel.PREPARATION)
                        },
                        onToggleLessonTaught = { lessonId ->
                            AnnualPlanningProgressManager.toggleLessonTaught(context, activeClass.id, lessonId)
                            onRefreshProgress()
                        }
                    )
                }
                NavLevel.FAVORITES -> {
                    FavoritesScreen(
                        context = context, activeClass = activeClass, levelCode = levelCode, level = level,
                        progressState = progressState, favorites = favorites,
                        onToggleFavorite = onToggleFavorite,
                        onLessonSelected = { lesson ->
                            selectedWeek = lesson.semaine
                            selectedLesson = lesson
                            navHistory.add(NavLevel.PREPARATION)
                        },
                        onToggleLessonTaught = { lessonId ->
                            AnnualPlanningProgressManager.toggleLessonTaught(context, activeClass.id, lessonId)
                            onRefreshProgress()
                        }
                    )
                }
                NavLevel.S_SUBJECTS, NavLevel.S_DOMAINS, NavLevel.S_TITLES, NavLevel.C_UNITS -> {
                    val t = selectedTerm ?: 1
                    if (!activeClass.isTermUnlocked(t)) {
                        // حماية إضافية: فصل غير مفعّل لا يُعرض أبدًا
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            BiText(ar = "هذا الفصل غير مفعّل.", fr = "Ce trimestre n'est pas activé.", modifier = Modifier.padding(24.dp), fontSize = 13.sp, color = BentoPrimaryDesc, center = true)
                        }
                    } else when (currentLevel) {
                        NavLevel.S_SUBJECTS -> Column(modifier = Modifier.fillMaxSize()) {
                            InTermViewToggle(viewMode, currentLevel) { v, target -> viewMode = v; navHistory[navHistory.lastIndex] = target
                                try { com.example.data.state.LastPlaceStore.putInt(context, "plan_view_mode", v) } catch (e: Exception) { } }
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                SubjectModeSubjectsScreen(
                                    context = context, levelCode = levelCode, term = t, level = level, progressState = progressState,
                                    onSubjectSelected = { s -> selectedSubject = s; navHistory.add(NavLevel.S_DOMAINS) }
                                )
                            }
                        }
                        NavLevel.S_DOMAINS -> SubjectModeDomainsScreen(
                            context = context, levelCode = levelCode, term = t, level = level,
                            subject = selectedSubject!!, progressState = progressState,
                            onDomainSelected = { d -> selectedDomain = d; navHistory.add(if (viewMode == 2) NavLevel.C_UNITS else NavLevel.S_TITLES) }
                        )
                        NavLevel.C_UNITS -> CompetenceModeUnitsScreen(
                            context = context, activeClass = activeClass, levelCode = levelCode, term = t, level = level,
                            subject = selectedSubject!!, domainCode = selectedDomain ?: "", progressState = progressState,
                            favorites = favorites, onToggleFavorite = onToggleFavorite,
                            onLessonSelected = { lesson ->
                                selectedWeek = lesson.semaine
                                selectedLesson = lesson
                                navHistory.add(NavLevel.PREPARATION)
                            },
                            onToggleLessonTaught = { lessonId ->
                                AnnualPlanningProgressManager.toggleLessonTaught(context, activeClass.id, lessonId)
                                onRefreshProgress()
                            }
                        )
                        else -> SubjectModeTitlesScreen(
                            context = context, levelCode = levelCode, term = t, level = level,
                            subject = selectedSubject!!, domain = selectedDomain ?: "", progressState = progressState,
                            favorites = favorites, onToggleFavorite = onToggleFavorite,
                            onLessonSelected = { lesson ->
                                selectedWeek = lesson.semaine
                                selectedLesson = lesson
                                navHistory.add(NavLevel.PREPARATION)
                            },
                            onToggleLessonTaught = { lessonId ->
                                AnnualPlanningProgressManager.toggleLessonTaught(context, activeClass.id, lessonId)
                                onRefreshProgress()
                            }
                        )
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
private fun InTermViewToggle(mode: Int, current: NavLevel, onPick: (Int, NavLevel) -> Unit) {
    ViewModeToggle(mode = mode, onChange = { v ->
        val target = if (v == 0) NavLevel.WEEKS else NavLevel.S_SUBJECTS
        onPick(v, target)
    })
}

@Composable
private fun ViewModeToggle(mode: Int, onChange: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        @Composable
        fun Seg(selected: Boolean, ar: String, fr: String, onClick: () -> Unit, modifier: Modifier) {
            Surface(
                modifier = modifier.clickable { onClick() },
                shape = RoundedCornerShape(10.dp),
                color = if (selected) BentoPrimary else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, if (selected) BentoPrimary else BentoGrayOutline.copy(alpha = 0.6f))
            ) {
                Box(modifier = Modifier.padding(vertical = 9.dp, horizontal = 2.dp), contentAlignment = Alignment.Center) {
                    BiText(ar = ar, fr = fr, fontSize = 12.sp, fontWeight = FontWeight.Black, color = if (selected) Color.White else BentoPrimary, center = true)
                }
            }
        }
        Seg(mode == 0, "حسب الأسابيع", "Par semaines", { onChange(0) }, Modifier.weight(1f))
        Seg(mode == 1, "حسب المواد", "Par matières", { onChange(1) }, Modifier.weight(1f))
        Seg(mode == 2, "حسب الكفايات", "Par compétences", { onChange(2) }, Modifier.weight(1f))
    }
}

@Composable
private fun SubjectModeSubjectsScreen(
    context: Context,
    levelCode: String,
    term: Int,
    level: Int,
    progressState: AnnualPlanningProgress,
    onSubjectSelected: (CanonicalSubject) -> Unit
) {
    val lessons = remember(levelCode, term) { termLessonsOf(context, levelCode, term) }
    val subjects = remember(levelCode, term) {
        OfficialAnnualPlanningRepository.getSubjects(context, levelCode).filter { s -> lessons.any { lessonMatchesSubject(it, s) } }
    }
    if (subjects.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            BiText(ar = "لا توجد مواد مقررة في هذا الفصل.", fr = "Aucune matière prévue ce trimestre.", modifier = Modifier.padding(24.dp), fontSize = 13.sp, color = BentoPrimaryDesc, center = true)
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(subjects, key = { it.code.ifEmpty { it.nom } }) { s ->
            val own = lessons.filter { lessonMatchesSubject(it, s) }
            val done = own.count { progressState.taughtLessons.contains(lessonKeyOf(level, it)) }
            val bb = remember(levelCode, term, s) { com.example.data.planning.LessonPreparationRepository.countBooksAndBoards(context, levelCode, own) }
            ModeRowCard(
                title = planningSubjectLabel(s.nom),
                total = own.size,
                done = done,
                books = bb.first,
                boards = bb.second,
                onClick = { onSubjectSelected(s) }
            )
        }
    }
}

@Composable
private fun SubjectModeDomainsScreen(
    context: Context,
    levelCode: String,
    term: Int,
    level: Int,
    subject: CanonicalSubject,
    progressState: AnnualPlanningProgress,
    onDomainSelected: (String) -> Unit
) {
    val lessons = remember(levelCode, term, subject) { termLessonsOf(context, levelCode, term).filter { lessonMatchesSubject(it, subject) } }
    val domains = remember(lessons) { lessons.map { it.domaine }.distinct().filter { it.isNotBlank() } }
    if (domains.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            BiText(ar = "لا توجد مجالات مقررة لهذه المادة في هذا الفصل.", fr = "Aucun domaine prévu pour cette matière ce trimestre.", modifier = Modifier.padding(24.dp), fontSize = 13.sp, color = BentoPrimaryDesc, center = true)
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(domains, key = { it }) { d ->
            val own = lessons.filter { it.domaine == d }
            val done = own.count { progressState.taughtLessons.contains(lessonKeyOf(level, it)) }
            val bb = remember(levelCode, term, subject, d) { com.example.data.planning.LessonPreparationRepository.countBooksAndBoards(context, levelCode, own) }
            ModeRowCard(
                title = getDomainArabicLabel(context, levelCode, d),
                total = own.size,
                done = done,
                books = bb.first,
                boards = bb.second,
                onClick = { onDomainSelected(d) }
            )
        }
    }
}

@Composable
private fun ModeRowCard(title: String, total: Int, done: Int, books: Int = 0, boards: Int = 0, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.2.dp, BentoGrayOutline.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(text = title, fontWeight = FontWeight.Black, fontSize = 14.sp, color = BentoPrimary)
                ContentChips(books, boards, total)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(shape = RoundedCornerShape(6.dp), color = if (done == total && total > 0) Color(0xFFC8E6C9) else Color(0xFFE8F5E9)) {
                    BiText(ar = "$done / $total", fr = "$done / $total", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                }
                Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = null, tint = BentoPrimary, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun SubjectModeTitlesScreen(
    context: Context,
    levelCode: String,
    term: Int,
    level: Int,
    subject: CanonicalSubject,
    domain: String,
    progressState: AnnualPlanningProgress,
    favorites: Set<String> = emptySet(),
    onToggleFavorite: (String) -> Unit = {},
    onLessonSelected: (CanonicalLessonInstance) -> Unit,
    onToggleLessonTaught: (String) -> Unit
) {
    val lessons = remember(levelCode, term, subject, domain) {
        termLessonsOf(context, levelCode, term)
            .filter { lessonMatchesSubject(it, subject) && it.domaine == domain }
            .sortedWith(compareBy({ it.semaine }, { it.partie }))
    }
    if (lessons.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            BiText(ar = "لا توجد دروس مقررة في هذا المجال.", fr = "Aucune leçon prévue dans ce domaine.", modifier = Modifier.padding(24.dp), fontSize = 13.sp, color = BentoPrimaryDesc, center = true)
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(lessons, key = { lessonKeyOf(level, it) + "_" + it.partie }) { lesson ->
            val lessonId = lessonKeyOf(level, lesson)
            val isTaught = progressState.taughtLessons.contains(lessonId)
            val title = if (lesson.nombre_parties > 1) "${lesson.titre_officiel} — الجزء ${lesson.partie} من ${lesson.nombre_parties}" else lesson.titre_officiel
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onLessonSelected(lesson) },
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = if (isTaught) Color(0xFFE8F5E9).copy(alpha = 0.7f) else MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                border = BorderStroke(1.2.dp, if (isTaught) Color(0xFF81C784) else BentoGrayOutline.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BentoPrimary)
                    val lf = remember(lesson, levelCode) { com.example.data.planning.LessonPreparationRepository.contentFlags(context, levelCode, lesson) }
                    LessonContentChips(lf.first, lf.second)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFE3F2FD)) {
                            BiText(ar = "الأسبوع ${lesson.semaine}", fr = "Semaine ${lesson.semaine}", modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FavoriteStarButton(isFav = lessonId in favorites, onClick = { onToggleFavorite(lessonId) })
                        Surface(
                            modifier = Modifier.clickable { onToggleLessonTaught(lessonId) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isTaught) Color(0xFF2E7D32) else Color.Transparent,
                            border = BorderStroke(1.2.dp, if (isTaught) Color(0xFF2E7D32) else BentoPrimaryDesc.copy(alpha = 0.5f))
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(
                                    imageVector = if (isTaught) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isTaught) Color.White else BentoPrimaryDesc,
                                    modifier = Modifier.size(16.dp)
                                )
                                BiText(ar = "تم الإنجاز", fr = "Terminé", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isTaught) Color.White else BentoPrimaryDesc)
                            }
                        }
                        }
                    }
                }
            }
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// DRILL DOWN SCREENS & OPTIMIZED SUB-COMPOSABLES
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

@Composable
private fun TermsListScreen(
    context: Context,
    activeClass: ClassSection,
    levelCode: String,
    onTermSelected: (Int) -> Unit,
    onLockedTermSelected: ((Int) -> Unit)? = null,
    footerContent: (@Composable () -> Unit)? = null
) {
    val term1Weeks = remember(levelCode) { OfficialAnnualPlanningRepository.getWeeksForFasl(context, levelCode, 1) }
    val term2Weeks = remember(levelCode) { OfficialAnnualPlanningRepository.getWeeksForFasl(context, levelCode, 2) }
    val term3Weeks = remember(levelCode) { OfficialAnnualPlanningRepository.getWeeksForFasl(context, levelCode, 3) }

    val progressState = remember(activeClass.id) { AnnualPlanningProgressManager.getProgress(context, activeClass.id) }
    val completedWeeksCount = progressState.completedWeeks.size
    val totalWeeksCount = 38
    val progressFraction = (completedWeeksCount.toFloat() / totalWeeksCount.toFloat()).coerceIn(0f, 1f)
    val progressPercentage = (progressFraction * 100).toInt()
    
    val calculatedCurrentWeek = remember(activeClass.id, activeClass.academicYear) {
        AnnualPlanningProgressManager.calculateCurrentWeekFromStartDate(context, activeClass.id, activeClass.academicYear)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. PROGRESS HEADER CARD
        item {
            val levelTitle = OfficialAnnualPlanningRepository.getLevelTitle(levelCode)
            CurriculumHeaderCard(
                activeClass = activeClass,
                levelTitle = levelTitle,
                totalWeeks = totalWeeksCount,
                completedWeeks = completedWeeksCount,
                progressPercentage = progressPercentage,
                progressFraction = progressFraction,
                currentWeek = calculatedCurrentWeek
            )
        }

        // 2. COMPACT COLOR KEY
        item {
            CompactColorKeyBar()
        }

        // 3. THREE TERMS
        for (termNum in 1..3) {
            val isUnlocked = activeClass.isTermUnlocked(termNum)
            val weeksForTerm = when (termNum) {
                1 -> term1Weeks
                2 -> term2Weeks
                else -> term3Weeks
            }

            item(key = "term_$termNum") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (isUnlocked) {
                                onTermSelected(termNum)
                            } else {
                                onLockedTermSelected?.invoke(termNum)
                            }
                        },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    border = BorderStroke(1.2.dp, BentoGrayOutline.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isUnlocked) BentoPrimary else Color(0xFFFFEBEE),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isUnlocked) {
                                        Text(
                                            text = "$termNum",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White
                                        )
                                    } else {
                                        Icon(
                                            Icons.Default.Lock,
                                            contentDescription = "مقفل",
                                            tint = Color(0xFFD32F2F),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                BiText(ar = when (termNum) {
                                        1 -> "الفصل الأول"
                                        2 -> "الفصل الثاني"
                                        else -> "الفصل الثالث"
                                    }, fr = termFr(termNum), fontSize = 15.sp, fontWeight = FontWeight.Black, color = BentoPrimary)
                                BiText(ar = uiTf("الأسابيع {0} - {1} ({2} أسبوعاً)", weeksForTerm.firstOrNull() ?: 1, weeksForTerm.lastOrNull() ?: 13, weeksForTerm.size), fr = "Semaines ${weeksForTerm.firstOrNull() ?: 1} - ${weeksForTerm.lastOrNull() ?: 13} (${weeksForTerm.size} semaines)", fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = BentoPrimaryDesc)
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val termPreps = OfficialAnnualPlanningRepository.getAllLessonInstances(context, levelCode).count { it.fasl == termNum && !isStationInst(it) }
                            val countLabel = if (termPreps > 10) uiT("تحضيراً") else uiT("تحاضير")

                            BiText(ar = "$termPreps $countLabel", fr = frPreps(termPreps), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BentoPrimaryDesc)

                            if (!isUnlocked) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFFFFEBEE)
                                ) {
                                    BiText(ar = uiT("مقفل"), fr = "Verrouillé", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                                }
                            }

                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "فتح الفصل",
                                tint = BentoPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        if (footerContent != null) {
            item(key = "terms_footer") {
                footerContent()
            }
        }
    }
}

@Composable
private fun WeeksListScreen(
    context: Context,
    levelCode: String,
    selectedTerm: Int,
    calculatedCurrentWeek: Int,
    progressState: AnnualPlanningProgress,
    onWeekSelected: (Int) -> Unit,
    onToggleWeekCompleted: (Int) -> Unit
) {
    val weeksForTerm = remember(levelCode, selectedTerm) {
        OfficialAnnualPlanningRepository.getWeeksForFasl(context, levelCode, selectedTerm)
    }

    val weeksListState = androidx.compose.foundation.lazy.rememberLazyListState(
        initialFirstVisibleItemIndex = weeksForTerm.indexOf(calculatedCurrentWeek).coerceAtLeast(0)
    )
    LazyColumn(
        state = weeksListState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(weeksForTerm, key = { it }) { weekNumber ->
            val isCurrentWeek = weekNumber == calculatedCurrentWeek
            val isCompleted = progressState.completedWeeks.contains(weekNumber)

            val marker = remember(levelCode, weekNumber) {
                OfficialAnnualPlanningRepository.getCalendarMarkerForWeek(context, levelCode, weekNumber)
            }

            val rawWeekType = remember(marker, levelCode, weekNumber) {
                marker?.type ?: OfficialAnnualPlanningRepository.getWeekType(context, levelCode, weekNumber)
            }
            val weekType = cleanLabelExams(rawWeekType)
            val rawOfficialLabel = remember(marker, rawWeekType) {
                marker?.label ?: OfficialAnnualPlanningRepository.getWeekTypeLabel(rawWeekType)
            }
            val officialLabel = cleanLabelExams(rawOfficialLabel)

            val weekInstances = remember(levelCode, weekNumber) {
                OfficialAnnualPlanningRepository.getLessonInstancesForWeek(context, levelCode, weekNumber)
            }
            val realWeekInstances = weekInstances.filter { !isStationInst(it) }
            val weekPreps = realWeekInstances.size
            val weekContent = remember(weekInstances, levelCode) {
                com.example.data.planning.LessonPreparationRepository.countBooksAndBoards(context, levelCode, realWeekInstances)
            }

            val (cardBg, borderColor, badgeBg, badgeColor) = when (weekType) {
                "accueil" -> QuadColor(Color(0xFFE0F2F1).copy(alpha = 0.6f), Color(0xFF4DB6AC), Color(0xFFE0F2F1), Color(0xFF00695C))
                "integration" -> QuadColor(Color(0xFFFFF3E0).copy(alpha = 0.6f), Color(0xFFFFB300), Color(0xFFFFF3E0), Color(0xFFE65100))
                "examen" -> QuadColor(Color(0xFFFFEBEE).copy(alpha = 0.6f), Color(0xFFE57373), Color(0xFFFFEBEE), Color(0xFFC62828))
                "vacances" -> QuadColor(Color(0xFFECEFF1).copy(alpha = 0.5f), Color(0xFFB0BEC5), Color(0xFFECEFF1), Color(0xFF455A64))
                "exception_calendrier" -> QuadColor(Color(0xFFF3E5F5).copy(alpha = 0.6f), Color(0xFFBA68C8), Color(0xFFF3E5F5), Color(0xFF6A1B9A))
                else -> QuadColor(
                    if (isCompleted) Color(0xFFF1F8E9) else MaterialTheme.colorScheme.surface,
                    if (isCompleted) Color(0xFF81C784) else BentoGrayOutline.copy(alpha = 0.5f),
                    Color(0xFFE8F5E9),
                    Color(0xFF2E7D32)
                )
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (weekPreps > 0 || weekType != "vacances") {
                            onWeekSelected(weekNumber)
                        }
                    },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                border = BorderStroke(if (isCurrentWeek) 2.dp else 1.2.dp, if (isCurrentWeek) BentoPrimary else borderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BiText(ar = uiTf("الأسبوع {0}", weekNumber), fr = "Semaine $weekNumber", fontSize = 15.sp, fontWeight = FontWeight.Black, color = BentoPrimary)
                            if (isCurrentWeek) CurrentWeekBadge()
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = badgeBg
                        ) {
                            BiText(ar = when (weekType) {
                                    "accueil" -> "🔵 $officialLabel"
                                    "integration" -> "🟠 $officialLabel"
                                    "examen" -> "🔴 $officialLabel"
                                    "vacances" -> "⚪ $officialLabel"
                                    "exception_calendrier" -> "🟣 $officialLabel"
                                    else -> if (isCompleted) "✓ أسبوع منجز" else "🟢 دروس وتدريس"
                                }, fr = weekBadgeFr(weekType, isCompleted), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = badgeColor)
                        }
                        ContentChips(weekContent.first, weekContent.second, weekPreps)
                        EndedCompetenciesPill(remember(weekInstances, levelCode) { endingCompetencies(context, levelCode, weekInstances) })
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val weekSituations = remember(weekInstances, levelCode) { stationSituations(levelCode, weekInstances) }
                        val weekExamProps = examProposalsCount(context, levelCode, weekNumber, weekType == "examen" || weekType == "accueil")
                        if (weekSituations > 0) {
                            CountPill(ar = situationsAr(weekSituations), fr = situationsFr(weekSituations), bg = Color(0xFFFFF3E0), fg = Color(0xFFE65100))
                        }
                        if (weekExamProps > 0) {
                            CountPill(ar = "$weekExamProps " + (if (weekExamProps > 10) "مقترحاً" else "مقترحات"), fr = if (weekExamProps == 1) "$weekExamProps proposition" else "$weekExamProps propositions", bg = Color(0xFFFFEBEE), fg = Color(0xFFC62828))
                        }
                        if (weekPreps > 0) {
                            val label = if (weekPreps > 10) uiT("تحضيراً") else uiT("تحاضير")
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFF1F5F9)
                            ) {
                                BiText(ar = "$weekPreps $label", fr = frPreps(weekPreps), modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = BentoPrimaryDesc)
                            }
                        } else if (weekType == "vacances") {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFE8F5E9)
                            ) {
                                BiText(ar = uiT("🌴 عطلة سعيدة"), fr = "🌴 Bonnes vacances", modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                            }
                        }

                        if (!(weekPreps == 0 && weekType == "vacances")) {
                            Checkbox(
                                checked = isCompleted,
                                onCheckedChange = { onToggleWeekCompleted(weekNumber) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Color(0xFF2E7D32),
                                    uncheckedColor = BentoPrimaryDesc
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectsListScreen(
    context: Context,
    levelCode: String,
    selectedWeek: Int,
    plan: CanonicalAnnualPlan?,
    onBack: () -> Unit,
    onExamSubjectOpened: (String?) -> Unit = {},
    activeClass: ClassSection? = null,
    viewModel: com.example.ui.TeacherViewModel? = null,
    onSubjectSelected: (CanonicalSubject) -> Unit
) {
    DisposableEffect(Unit) { onDispose { onExamSubjectOpened(null) } }
    val subjectsInPlan = remember(levelCode) {
        OfficialAnnualPlanningRepository.getSubjects(context, levelCode)
    }

    val activeSubjects = remember(levelCode, selectedWeek, subjectsInPlan) {
        val weekLessons = OfficialAnnualPlanningRepository.getLessonInstancesForWeek(context, levelCode, selectedWeek)
        val activeSubjectNames = weekLessons.map { it.matiere }.toSet()
        subjectsInPlan.filter { it.nom in activeSubjectNames || it.code in activeSubjectNames }
    }

    var examSubjects by remember(levelCode, selectedWeek) { mutableStateOf<List<com.example.data.exams.ExamSubject>>(emptyList()) }

    LaunchedEffect(levelCode, selectedWeek) {
        val result = withContext(Dispatchers.IO) {
            com.example.data.exams.ExamsRepository.getSubjects(context, levelCode, selectedWeek)
        }
        examSubjects = result
    }

    if (activeSubjects.isEmpty()) {
        if (examSubjects.isNotEmpty()) {
            val examPlaceKey = "exam_subject_" + levelCode + "_" + selectedWeek
            var openedExamSubject by remember {
                mutableStateOf<String?>(com.example.data.state.LastPlaceStore.getString(context, examPlaceKey))
            }
            LaunchedEffect(openedExamSubject) {
                com.example.data.state.LastPlaceStore.putString(context, examPlaceKey, openedExamSubject)
                onExamSubjectOpened(openedExamSubject)
            }
            if (openedExamSubject != null) {
                ExamProposalsScreen(
                    levelCode = levelCode,
                    semaine = selectedWeek,
                    subjectCode = openedExamSubject!!,
                    onBack = { openedExamSubject = null },
                    levelTitle = OfficialAnnualPlanningRepository.getLevelTitle(levelCode),
                    schoolName = activeClass?.schoolName.orEmpty(),
                    moughataa = activeClass?.moughataa.orEmpty(),
                    wilaya = activeClass?.wilaya.orEmpty(),
                    viewModel = viewModel,
                    classId = activeClass?.id ?: 0L
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Top bar
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        shadowElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(BentoLightLavender, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "الرجوع",
                                    tint = BentoPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                BiText(ar = if (selectedWeek == 1) "تقويم تشخيصي من برنامج القسم السابق" else uiTf("مقترحات امتحان الأسبوع {0}", selectedWeek), fr = if (selectedWeek == 1) "Évaluation diagnostique (programme de la classe précédente)" else "Propositions d'examen – semaine $selectedWeek", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BentoPrimary)
                                val subjectsCount = examSubjects.size
                                val subjectsLabel = if (subjectsCount > 10) "مادة" else "مواد"
                                Text(
                                    text = "$subjectsCount $subjectsLabel",
                                    fontSize = 12.sp,
                                    color = BentoPrimaryDesc
                                )
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(examSubjects, key = { it.code.ifEmpty { it.name } }) { subject ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        openedExamSubject = subject.code
                                    },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                border = BorderStroke(1.2.dp, BentoGrayOutline.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = BentoLightLavender,
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.MenuBook,
                                                    contentDescription = null,
                                                    tint = BentoPrimary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }

                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = subject.name.let { if (it == "اللغة الفرنسية" || it == "الفرنسية") "Français" else it },
                                                fontWeight = FontWeight.Black,
                                                fontSize = 14.5.sp,
                                                color = BentoPrimary
                                            )
                                            val label = if (subject.proposals.size > 10) "مقترحاً" else "مقترحات"
                                            val nonExam = com.example.data.exams.ExamsRepository.isNonExamSubject(levelCode, selectedWeek ?: 0, subject.code)
                                            Text(
                                                text = if (nonExam) uiT("لا امتحان في هذه المادة") else "${subject.proposals.size} $label",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Normal,
                                                color = BentoPrimaryDesc
                                            )
                                        }
                                    }

                                    Icon(
                                        imageVector = Icons.Default.ChevronLeft,
                                        contentDescription = null,
                                        tint = BentoPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    BiText(ar = uiT("لا توجد مواد أو دروس مقررة في هذا الأسبوع المخصص لـ (الأنشطة والامتحانات أو العطل)."), fr = "Aucune matière ni leçon prévue : semaine consacrée aux activités, examens ou vacances.", modifier = Modifier.padding(24.dp), fontSize = 13.sp, color = BentoPrimaryDesc, center = true)
                    com.example.data.exams.ExamsRepository.lastError?.let { err ->
                        Text(
                            text = err,
                            fontSize = 10.sp,
                            color = Color(0xFFC62828),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(activeSubjects, key = { it.nom }) { subject ->
                val subjectInstances = remember(levelCode, selectedWeek, subject) {
                    OfficialAnnualPlanningRepository.getLessonInstancesForWeek(context, levelCode, selectedWeek).filter {
                        it.matiere.equals(subject.nom, ignoreCase = true) || it.matiere.equals(subject.code, ignoreCase = true)
                    }
                }
                val prepCount = subjectInstances.count { !isStationInst(it) }
                val subjectContent = remember(subjectInstances, levelCode) {
                    com.example.data.planning.LessonPreparationRepository.countBooksAndBoards(context, levelCode, subjectInstances)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSubjectSelected(subject) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    border = BorderStroke(1.2.dp, BentoGrayOutline.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = BentoLightLavender,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.MenuBook,
                                        contentDescription = null,
                                        tint = BentoPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = planningSubjectLabel(subject.nom),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.5.sp,
                                    color = BentoPrimary
                                )
                                ContentChips(subjectContent.first, subjectContent.second, prepCount)
                                EvalDuePill(remember(subjectInstances, levelCode) { endingCompetencies(context, levelCode, subjectInstances) })
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val countLabel = if (prepCount > 10) uiT("تحضيراً") else uiT("تحاضير")
                            if (prepCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFF1F5F9)
                            ) {
                                BiText(ar = "$prepCount $countLabel", fr = frPreps(prepCount), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BentoPrimaryDesc)
                            }
                            }

                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "عرض المجالات",
                                tint = BentoPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DomainsListScreen(
    context: Context,
    levelCode: String,
    selectedWeek: Int,
    selectedSubject: CanonicalSubject,
    plan: CanonicalAnnualPlan?,
    onDomainSelected: (String) -> Unit
) {
    val activeDomains = remember(levelCode, selectedWeek, selectedSubject) {
        val weekLessons = OfficialAnnualPlanningRepository.getLessonInstancesForWeek(context, levelCode, selectedWeek).filter {
            it.matiere.equals(selectedSubject.nom, ignoreCase = true) || it.matiere.equals(selectedSubject.code, ignoreCase = true)
        }
        weekLessons.map { it.domaine }.distinct().filter { it.isNotBlank() }
    }

    if (activeDomains.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            BiText(ar = uiT("لا توجد مجالات فرعية مقررة لهذه المادة في هذا الأسبوع."), fr = "Aucun sous-domaine prévu pour cette matière cette semaine.", modifier = Modifier.padding(24.dp), fontSize = 13.sp, color = BentoPrimaryDesc, center = true)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(activeDomains, key = { it }) { domainCode ->
                val domainArabicName = remember(domainCode) {
                    getDomainArabicLabel(context, levelCode, domainCode)
                }

                val domainInstances = remember(levelCode, selectedWeek, selectedSubject, domainCode) {
                    OfficialAnnualPlanningRepository.getLessonInstancesForWeek(context, levelCode, selectedWeek).filter {
                        (it.matiere.equals(selectedSubject.nom, ignoreCase = true) || it.matiere.equals(selectedSubject.code, ignoreCase = true)) &&
                        it.domaine == domainCode
                    }
                }
                val prepCount = domainInstances.count { !isStationInst(it) }
                val domainContent = remember(domainInstances, levelCode) {
                    com.example.data.planning.LessonPreparationRepository.countBooksAndBoards(context, levelCode, domainInstances)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onDomainSelected(domainCode) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    border = BorderStroke(1.2.dp, BentoGrayOutline.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFF1F5F9),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Category,
                                        contentDescription = null,
                                        tint = BentoPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = domainArabicName,
                                    modifier = Modifier.fillMaxWidth(),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    color = BentoPrimary
                                )
                                ContentChips(domainContent.first, domainContent.second, prepCount)
                                EvalDuePill(remember(domainInstances, levelCode) { endingCompetencies(context, levelCode, domainInstances) })
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val countLabel = if (prepCount > 10) uiT("تحضيراً") else uiT("تحاضير")
                            if (prepCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFE8F5E9)
                            ) {
                                BiText(ar = "$prepCount $countLabel", fr = frPreps(prepCount), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                            }
                            }

                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "عرض الدروس",
                                tint = BentoPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonsListScreen(
    context: Context,
    level: Int,
    levelCode: String,
    selectedWeek: Int,
    selectedSubject: CanonicalSubject,
    selectedDomain: String,
    plan: CanonicalAnnualPlan?,
    progressState: AnnualPlanningProgress,
    favorites: Set<String> = emptySet(),
    onToggleFavorite: (String) -> Unit = {},
    onLessonSelected: (CanonicalLessonInstance) -> Unit,
    onToggleLessonTaught: (String) -> Unit
) {
    val lessons = remember(levelCode, selectedWeek, selectedSubject, selectedDomain) {
        OfficialAnnualPlanningRepository.getLessonInstancesForWeek(context, levelCode, selectedWeek).filter {
            (it.matiere.equals(selectedSubject.nom, ignoreCase = true) || it.matiere.equals(selectedSubject.code, ignoreCase = true)) &&
            it.domaine == selectedDomain
        }
    }

    if (lessons.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            BiText(ar = uiT("لا توجد دروس مقررة في هذا المجال الفرعي لهذا الأسبوع."), fr = "Aucune leçon prévue dans ce sous-domaine cette semaine.", modifier = Modifier.padding(24.dp), fontSize = 13.sp, color = BentoPrimaryDesc, center = true)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(lessons, key = { it.lesson_unit_id.ifBlank { "${level}_w${it.semaine}_${it.partie}" } }) { lesson ->
                val lessonId = lesson.lesson_unit_id.ifBlank { "${level}_w${lesson.semaine}_${lesson.partie}" }
                val isTaught = progressState.taughtLessons.contains(lessonId)

                val displayTitle = remember(lesson) {
                    if (lesson.nombre_parties > 1) {
                        "${lesson.titre_officiel} — الجزء ${lesson.partie} من ${lesson.nombre_parties}"
                    } else {
                        lesson.titre_officiel
                    }
                }

                val cleanComp = remember(lesson.competence) {
                    val raw = lesson.competence
                    val cleaned = raw.replace(Regex("^K\\s*\\d+\\s*:?\\s*", RegexOption.IGNORE_CASE), "")
                        .replace(Regex("^\\s*\\d+\\s*:?\\s*"), "")
                        .trim()
                    cleaned.replace(Regex("K\\s*(\\d+)", RegexOption.IGNORE_CASE)) {
                        "الكفاية " + it.groupValues[1]
                    }
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLessonSelected(lesson) },
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isTaught) Color(0xFFE8F5E9).copy(alpha = 0.7f) else MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    border = BorderStroke(1.2.dp, if (isTaught) Color(0xFF81C784) else BentoGrayOutline.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val lessonType = remember(lesson.titre_officiel) {
                                val t = lesson.titre_officiel
                                val hasInteg = t.contains("إدماج")
                                val hasAss = t.contains("تقويم")
                                val hasRem = t.contains("علاج")
                                when {
                                    (hasInteg && hasAss) || (hasInteg && hasRem) || (hasAss && hasRem) -> "وحدة مركبة"
                                    hasInteg -> "إدماج بيداغوجي"
                                    hasAss -> "تقويم بيداغوجي"
                                    hasRem -> "علاج بيداغوجي"
                                    else -> ""
                                }
                            }
                            
                            val badgeColors = remember(lessonType) {
                                when (lessonType) {
                                    "وحدة مركبة" -> Pair(Color(0xFFF3E5F5), Color(0xFF6A1B9A))
                                    "إدماج بيداغوجي" -> Pair(Color(0xFFFFF3E0), Color(0xFFE65100))
                                    "تقويم بيداغوجي" -> Pair(Color(0xFFFFEBEE), Color(0xFFC62828))
                                    "علاج بيداغوجي" -> Pair(Color(0xFFE0F2F1), Color(0xFF00695C))
                                    else -> Pair(Color.Transparent, Color.Transparent)
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = displayTitle,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoPrimary,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (lessonType.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = badgeColors.first,
                                        modifier = Modifier.padding(horizontal = 2.dp)
                                    ) {
                                        Text(
                                            text = lessonType,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = badgeColors.second,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            val lessonFlags = remember(lesson, levelCode) {
                                com.example.data.planning.LessonPreparationRepository.contentFlags(context, levelCode, lesson)
                            }
                            LessonContentChips(lessonFlags.first, lessonFlags.second)

                            if (cleanComp.isNotBlank()) {
                                Text(
                                    text = uiTf("🎯 الكفاية: {0}", cleanComp),
                                    fontSize = 11.sp,
                                    color = Color(0xFF455A64),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FavoriteStarButton(isFav = lessonId in favorites, onClick = { onToggleFavorite(lessonId) })
                            IconButton(
                                onClick = { onToggleLessonTaught(lessonId) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = if (isTaught) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = if (isTaught) "تم التدريس" else "لم يدرّس",
                                    tint = if (isTaught) Color(0xFF2E7D32) else BentoPrimaryDesc.copy(alpha = 0.4f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "فتح دفتر التحضير",
                                tint = BentoPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// PRIVATE HELPERS & ADAPTERS FOR BREADCRUMBS
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

private fun getFaslArabicName(term: Int): String {
    return when (term) {
        1 -> "الأول"
        2 -> "الثاني"
        3 -> "الثالث"
        else -> "$term"
    }
}

private fun isMatiereFrench(matiereName: String): Boolean {
    val upper = matiereName.uppercase()
    return upper.contains("FR") || upper.contains("FRENCH") || upper.contains("FRAN") || matiereName.contains("فرنس")
}

private fun cleanLabelExams(text: String): String {
    return text
        .replace("اختبارات الفصل", "امتحانات الفصل")
        .replace("اختبارات", "امتحانات")
        .replace("اختبار", "امتحان")
}

private fun getDomainArabicLabel(context: Context, levelCode: String, domainNameOrCode: String): String {
    val plan = OfficialAnnualPlanningRepository.getLevelPlan(context, levelCode) ?: return OfficialAnnualPlanningRepository.mapDomainCodeToArabic(domainNameOrCode)
    for (subject in plan.matieres) {
        for (domain in subject.domaines) {
            if (domain.code.equals(domainNameOrCode, ignoreCase = true) || 
                domain.nom.equals(domainNameOrCode, ignoreCase = true)) {
                return domain.nom
            }
        }
    }
    return OfficialAnnualPlanningRepository.mapDomainCodeToArabic(domainNameOrCode)
}

// -----------------------------------------------------------------------------
// COMPONENT 1: HEADER PROGRESS CARD
// -----------------------------------------------------------------------------
@Composable
private fun CurriculumHeaderCard(
    activeClass: ClassSection,
    levelTitle: String,
    totalWeeks: Int,
    completedWeeks: Int,
    progressPercentage: Int,
    progressFraction: Float,
    currentWeek: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, BentoGrayOutline.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BiText(ar = uiT("تقدم إنجاز البرنامج الدراسي 📈"), fr = "Avancement du programme scolaire 📈", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BentoPrimary)
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (progressPercentage >= 100) Color(0xFFE8F5E9) else BentoLightLavender
                ) {
                    Text(
                        text = "$progressPercentage%",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = if (progressPercentage >= 100) Color(0xFF1B5E20) else BentoPrimary
                    )
                }
            }

            // Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Color(0xFF2E7D32),
                    trackColor = Color(0xFFEEEEEE)
                )

                val progItems: @Composable () -> Unit = {
                    BiText(ar = uiTf("الإنجاز: {0} من {1} أسبوعاً", completedWeeks, totalWeeks), fr = "Progression : $completedWeeks sur $totalWeeks semaines", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BentoPrimary)
                    if (currentWeek in 1..38) {
                        BiText(ar = uiTf("الأسبوع الدراسي الحالي: {0}", currentWeek), fr = "Semaine scolaire actuelle : $currentWeek", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BentoPrimaryDesc)
                    }
                }
                if (com.example.ui.utils.BiFr.enabled || androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.2f) {
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) { progItems() }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { progItems() }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// COMPONENT 2: COMPACT COLOR KEY BAR (مفتاح الألوان الصغير)
// -----------------------------------------------------------------------------
@Composable
private fun CompactColorKeyBar() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, BentoGrayOutline.copy(alpha = 0.4f))
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                BiText(ar = uiT("دليل الألوان:"), fr = "Légende :", fontSize = 11.sp, fontWeight = FontWeight.Black, color = BentoPrimary)
            }
            item {
                ColorKeyPill(label = "دروس", fr = "Leçons", dotColor = Color(0xFF2E7D32), bgColor = Color(0xFFE8F5E9))
            }
            item {
                ColorKeyPill(label = "إدماج / تقويم / علاج", fr = "Intégration / Évaluation / Remédiation", dotColor = Color(0xFFE65100), bgColor = Color(0xFFFFF3E0))
            }
            item {
                ColorKeyPill(label = "امتحانات", fr = "Examens", dotColor = Color(0xFFC62828), bgColor = Color(0xFFFFEBEE))
            }
            item {
                ColorKeyPill(label = "عطلة", fr = "Vacances", dotColor = Color(0xFF455A64), bgColor = Color(0xFFECEFF1))
            }
            item {
                ColorKeyPill(label = "استقبال / تشخيص", fr = "Accueil / Diagnostic", dotColor = Color(0xFF00695C), bgColor = Color(0xFFE0F2F1))
            }
        }
    }
}

@Composable
private fun ColorKeyPill(label: String, fr: String?, dotColor: Color, bgColor: Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            BiText(ar = label, fr = fr, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = dotColor)
        }
    }
}

// -----------------------------------------------------------------------------
// COMPONENT 3: TERM ACCORDION CARD (بطاقة الفصل الدراسي)
// -----------------------------------------------------------------------------
@Composable
private fun TermAccordionCard(
    termNumber: Int,
    weeksRange: String,
    isUnlocked: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleExpand() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isExpanded) BentoLightLavender.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 2.dp else 1.dp),
        border = BorderStroke(1.2.dp, if (isExpanded) BentoPrimary else BentoGrayOutline.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isUnlocked) BentoPrimary else Color(0xFFFFEBEE),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isUnlocked) {
                            Text(
                                text = "$termNumber",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        } else {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = "مقفل",
                                tint = Color(0xFFD32F2F),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    BiText(ar = when (termNumber) {
                            1 -> "الفصل الأول"
                            2 -> "الفصل الثاني"
                            else -> "الفصل الثالث"
                        }, fr = termFr(termNumber), fontSize = 15.sp, fontWeight = FontWeight.Black, color = BentoPrimary)
                    Text(
                        text = weeksRange,
                        fontSize = 11.5.sp,
                        color = BentoPrimaryDesc,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!isUnlocked) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFFFEBEE)
                    ) {
                        BiText(ar = uiT("مقفل"), fr = "Verrouillé", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                    }
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "طي" else "توسيع",
                    tint = BentoPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// COMPONENT 4: WEEKLY PLAN CARD (بطاقة الأسبوع المستقلة)
// -----------------------------------------------------------------------------
/** شارة «الجاري» تظهر عند الأسبوع الحالي. */
@Composable
private fun CurrentWeekBadge() {
    Surface(shape = RoundedCornerShape(50), color = Color(0xFFD84315)) {
        BiText(
            ar = "الجاري", fr = "En cours",
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp),
            fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color.White
        )
    }
}

@Composable
private fun WeeklyPlanCard(
    week: Int,
    level: Int,
    levelCode: String,
    isCurrentWeek: Boolean,
    isCompleted: Boolean,
    progressState: AnnualPlanningProgress,
    onToggleWeekCompleted: () -> Unit,
    onToggleLessonTaught: (String) -> Unit
) {
    val context = LocalContext.current

    // Calendar Marker from reperes_calendrier
    val marker = remember(levelCode, week) {
        OfficialAnnualPlanningRepository.getCalendarMarkerForWeek(context, levelCode, week)
    }

    // Determine week type: lecon, integration, examen, vacances, accueil, exception_calendrier
    val weekType = remember(marker, levelCode, week) {
        marker?.type ?: OfficialAnnualPlanningRepository.getWeekType(context, levelCode, week)
    }
    val officialLabel = remember(marker, weekType) {
        marker?.label ?: OfficialAnnualPlanningRepository.getWeekTypeLabel(weekType)
    }

    // Lesson instances for this week
    val lessonInstances = remember(levelCode, week) {
        OfficialAnnualPlanningRepository.getLessonInstancesForWeek(context, levelCode, week)
    }

    // Units for this week (including integration stations)
    val unitsForWeek = remember(levelCode, week) {
        OfficialAnnualPlanningRepository.getUnitsForWeek(context, levelCode, week)
    }
    val integrationUnits = remember(unitsForWeek) {
        unitsForWeek.filter { it.third.type == "integration" }
    }

    // Subjects in plan
    val subjectsInPlan = remember(levelCode) {
        OfficialAnnualPlanningRepository.getSubjects(context, levelCode)
    }

    // Color definitions based on week type
    val (cardBg, borderColor, badgeBg, badgeColor) = when (weekType) {
        "accueil" -> QuadColor(Color(0xFFE0F2F1).copy(alpha = 0.6f), Color(0xFF4DB6AC), Color(0xFFE0F2F1), Color(0xFF00695C))
        "integration" -> QuadColor(Color(0xFFFFF3E0).copy(alpha = 0.6f), Color(0xFFFFB300), Color(0xFFFFF3E0), Color(0xFFE65100))
        "examen" -> QuadColor(Color(0xFFFFEBEE).copy(alpha = 0.6f), Color(0xFFE57373), Color(0xFFFFEBEE), Color(0xFFC62828))
        "vacances" -> QuadColor(Color(0xFFECEFF1).copy(alpha = 0.5f), Color(0xFFB0BEC5), Color(0xFFECEFF1), Color(0xFF455A64))
        "exception_calendrier" -> QuadColor(Color(0xFFF3E5F5).copy(alpha = 0.6f), Color(0xFFBA68C8), Color(0xFFF3E5F5), Color(0xFF6A1B9A))
        else -> QuadColor(
            if (isCompleted) Color(0xFFF1F8E9) else MaterialTheme.colorScheme.surface,
            if (isCompleted) Color(0xFF81C784) else BentoGrayOutline.copy(alpha = 0.5f),
            Color(0xFFE8F5E9),
            Color(0xFF2E7D32)
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(if (isCurrentWeek) 2.dp else 1.2.dp, if (isCurrentWeek) BentoPrimary else borderColor)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // CARD HEADER: Week Number + Official Label + Current Week Badge + Complete Checkbox
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BiText(ar = uiTf("الأسبوع {0}", week), fr = "Semaine $week", fontSize = 15.5.sp, fontWeight = FontWeight.Black, color = BentoPrimary)
                        if (isCurrentWeek) CurrentWeekBadge()
                    }

                    // Official Label / Type Badge
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeBg
                    ) {
                        BiText(ar = when (weekType) {
                                "accueil" -> "🔵 $officialLabel"
                                "integration" -> "🟠 $officialLabel"
                                "examen" -> "🔴 $officialLabel"
                                "vacances" -> "⚪ $officialLabel"
                                "exception_calendrier" -> "🟣 $officialLabel"
                                else -> if (isCompleted) "✓ أسبوع منجز" else "🟢 دروس وتدريس"
                            }, fr = weekBadgeFr(weekType, isCompleted), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = badgeColor)
                    }
                }

                // Week Completion Toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onToggleWeekCompleted() }
                ) {
                    Checkbox(
                        checked = isCompleted,
                        onCheckedChange = { onToggleWeekCompleted() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color(0xFF2E7D32),
                            uncheckedColor = BentoPrimaryDesc
                        )
                    )
                    BiText(ar = if (isCompleted) "منجز ✓" else "إنجاز", fr = if (isCompleted) "Terminé ✓" else "Terminer", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isCompleted) Color(0xFF2E7D32) else BentoPrimaryDesc)
                }
            }

            // CARD BODY:
            // 1. If special milestone without regular lessons (Accueil, Examen, Vacances, or milestone without lesson instances):
            if ((weekType == "examen" || weekType == "vacances" || weekType == "accueil") && lessonInstances.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = officialLabel,
                        modifier = Modifier.padding(12.dp),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // 2. Regular Teaching / Integration Week:
                // Group content: Subject -> Domain -> Lessons / Integration Stations
                val activeSubjectsInWeek = remember(lessonInstances, integrationUnits, subjectsInPlan, week, levelCode) {
                    val lessonSubjects = lessonInstances.map { it.matiere }.toSet()
                    val integrationSubjects = integrationUnits.map { it.first.nom }.toSet()
                    // Check for subjects with local exceptions in 5AP
                    val localSubjects = subjectsInPlan.filter {
                        OfficialAnnualPlanningRepository.getLocalMarkerForSubject(context, levelCode, it.nom, week) != null
                    }.map { it.nom }.toSet()

                    val allSubjectNames = (lessonSubjects + integrationSubjects + localSubjects)
                    subjectsInPlan.filter { it.nom in allSubjectNames || it.code in allSubjectNames }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    activeSubjectsInWeek.forEach { subject ->
                        SubjectSectionInWeek(
                            subject = subject,
                            week = week,
                            level = level,
                            levelCode = levelCode,
                            lessonInstances = lessonInstances.filter { it.matiere == subject.nom || it.matiere == subject.code },
                            integrationUnits = integrationUnits.filter { it.first.nom == subject.nom || it.first.code == subject.code },
                            progressState = progressState,
                            onToggleLessonTaught = onToggleLessonTaught
                        )
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// COMPONENT 5: SUBJECT SECTION IN WEEK
// Hierarchy: المادة -> المجال -> عنوان الدرس / محطة الإدماج
// -----------------------------------------------------------------------------
@Composable
private fun SubjectSectionInWeek(
    subject: CanonicalSubject,
    week: Int,
    level: Int,
    levelCode: String,
    lessonInstances: List<CanonicalLessonInstance>,
    integrationUnits: List<Triple<CanonicalSubject, com.example.data.planning.canonical.CanonicalDomain, CanonicalUnit>>,
    progressState: AnnualPlanningProgress,
    onToggleLessonTaught: (String) -> Unit
) {
    val context = LocalContext.current

    // Check for Local Exception (reperes_locaux in 5AP)
    val localMarker: CanonicalLocalMarker? = remember(subject.nom, week, levelCode) {
        OfficialAnnualPlanningRepository.getLocalMarkerForSubject(context, levelCode, subject.nom, week)
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, BentoGrayOutline.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Subject Title Header (Displayed ONCE per subject in the week)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = BentoLightLavender,
                    modifier = Modifier.size(20.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = BentoPrimary,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
                Text(
                    text = planningSubjectLabel(subject.nom),
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    color = BentoPrimary
                )
            }

            // If Subject has a Local Exception (e.g. 5AP Arabic W24/W25)
            if (localMarker != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (localMarker.type == "examen") Color(0xFFFFEBEE) else Color(0xFFECEFF1),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BiText(ar = "📌 ${localMarker.label ?: "استثناء محلي رسمي"}", fr = if (localMarker.label == null) "📌 Exception locale officielle" else null, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = if (localMarker.type == "examen") Color(0xFFC62828) else Color(0xFF455A64))
                    }
                }
            }

            // Domains under this subject
            val domainsInWeek = remember(lessonInstances, integrationUnits, subject) {
                val lessonDomains = lessonInstances.map { it.domaine }.toSet()
                val integrationDomains = integrationUnits.map { it.second.nom }.toSet()
                (lessonDomains + integrationDomains).filter { it.isNotBlank() }
            }

            if (domainsInWeek.isNotEmpty()) {
                domainsInWeek.forEach { domainName ->
                    val lessonsInDomain = lessonInstances.filter { it.domaine == domainName }
                    val integrationsInDomain = integrationUnits.filter { it.second.nom == domainName }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Domain Sub-Header
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = uiTf("↳ المجال: {0}", domainName),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoPrimaryDesc
                            )
                        }

                        // 1. Regular Lesson Instances (type = lecon)
                        lessonsInDomain.forEach { lesson ->
                            val lessonId = lesson.lesson_unit_id.ifBlank { "${level}_w${lesson.semaine}_${lesson.partie}" }
                            val isTaught = progressState.taughtLessons.contains(lessonId)

                            // Display Title:
                            // If nombre_parties > 1: "العنوان — الجزء X من Y"
                            // If nombre_parties = 1: "العنوان"
                            val displayTitle = remember(lesson) {
                                if (lesson.nombre_parties > 1) {
                                    "${lesson.titre_officiel} — الجزء ${lesson.partie} من ${lesson.nombre_parties}"
                                } else {
                                    lesson.titre_officiel
                                }
                            }

                            LessonRowInsideDomain(
                                displayTitle = displayTitle,
                                competence = lesson.competence,
                                lessonUnitId = lesson.lesson_unit_id,
                                isTaught = isTaught,
                                onToggleTaught = { onToggleLessonTaught(lessonId) }
                            )
                        }

                        // 2. Integration Stations (type = integration)
                        integrationsInDomain.forEach { (_, _, unit) ->
                            IntegrationStationBox(
                                title = unit.titre,
                                habiletes = unit.habiletes
                            )
                        }
                    }
                }
            } else if (localMarker == null) {
                // If there are direct lessons with blank domain
                lessonInstances.forEach { lesson ->
                    val lessonId = lesson.lesson_unit_id.ifBlank { "${level}_w${lesson.semaine}_${lesson.partie}" }
                    val isTaught = progressState.taughtLessons.contains(lessonId)
                    val displayTitle = if (lesson.nombre_parties > 1) {
                        "${lesson.titre_officiel} — الجزء ${lesson.partie} من ${lesson.nombre_parties}"
                    } else {
                        lesson.titre_officiel
                    }

                    LessonRowInsideDomain(
                        displayTitle = displayTitle,
                        competence = lesson.competence,
                        lessonUnitId = lesson.lesson_unit_id,
                        isTaught = isTaught,
                        onToggleTaught = { onToggleLessonTaught(lessonId) }
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// COMPONENT 6: LESSON ROW INSIDE DOMAIN
// -----------------------------------------------------------------------------
@Composable
private fun LessonRowInsideDomain(
    displayTitle: String,
    competence: String,
    lessonUnitId: String,
    isTaught: Boolean,
    onToggleTaught: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isTaught) Color(0xFFE8F5E9).copy(alpha = 0.7f) else MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, if (isTaught) Color(0xFF81C784) else BentoGrayOutline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "• $displayTitle",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoPrimary
                )

                if (competence.isNotBlank()) {
                    Text(
                        text = uiTf("🎯 الكفاية: {0}", competence),
                        fontSize = 10.5.sp,
                        color = Color(0xFF455A64),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Taught Checkbox
            IconButton(
                onClick = onToggleTaught,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = if (isTaught) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = if (isTaught) "تم التدريس" else "لم يدرّس",
                    tint = if (isTaught) Color(0xFF2E7D32) else BentoPrimaryDesc.copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// COMPONENT 7: INTEGRATION STATION BOX (إدماج / تقويم / علاج)
// -----------------------------------------------------------------------------
@Composable
private fun IntegrationStationBox(
    title: String,
    habiletes: List<String>
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFFFFF3E0),
        border = BorderStroke(1.dp, Color(0xFFFFB300)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = Color(0xFFE65100)
                ) {
                    BiText(ar = uiT("إدماج / تقويم / علاج"), fr = "Intégration / Évaluation / Remédiation", modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp), fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFBF360C)
                )
            }

            if (habiletes.isNotEmpty()) {
                Text(
                    text = "المهارات المستهدفة: ${habiletes.joinToString("، ")}",
                    fontSize = 10.sp,
                    color = Color(0xFF5D4037),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// COMPONENT 9: UNASSIGNED LEVEL CARD
// -----------------------------------------------------------------------------
@Composable
private fun UnassignedLevelCard(
    activeClass: ClassSection,
    onSelectLevel: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    Icons.Default.School,
                    contentDescription = "المستوى الدراسي",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
                BiText(ar = uiT("تحديد مستوى القسم"), fr = "Définir le niveau de la classe", fontSize = 18.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    text = uiTf("لم يتم تحديد مستوى هذا القسم ({0}) في السجل المحلي.\nيرجى اختيار المستوى التعليمي لعرض التخطيط السنوي:", activeClass.getFormattedName()),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (lvl in 1..6) {
                        Button(
                            onClick = { onSelectLevel(lvl) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (lvl == 5) BentoPrimary else MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = if (lvl == 5) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            BiText(ar = "السنة ${if (lvl == 6) "السادسة (6AP)" else "$lvl"}", fr = "Année ${if (lvl == 6) "6 (6AP)" else "$lvl"}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// HELPER DATA CLASS FOR QUAD COLORS
// -----------------------------------------------------------------------------
private data class QuadColor(
    val bg: Color,
    val border: Color,
    val badgeBg: Color,
    val badgeColor: Color
)

/** شارتان صغيرتان: كم درسًا له كتاب وكم درسًا له سبورة (من إجمالي الدروس). */
@Composable
internal fun ContentChips(books: Int, boards: Int, total: Int) {
    if (total <= 0) return
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = RoundedCornerShape(5.dp), color = Color(0xFFE3F2FD)) {
            Text(
                text = "📖 $books/$total",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1565C0),
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
            )
        }
        Surface(shape = RoundedCornerShape(5.dp), color = Color(0xFFEEEEEE)) {
            Text(
                text = "⬛ $boards/$total",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF212121),
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
            )
        }
    }
}

/** في صف الدرس: هل فيه صفحات كتاب؟ وهل فيه سبورة؟ قبل فتح التحضير. */
@Composable
internal fun LessonContentChips(hasBook: Boolean, hasBoard: Boolean) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = RoundedCornerShape(5.dp), color = if (hasBook) Color(0xFFE3F2FD) else Color(0xFFF5F5F5)) {
            BiText(ar = if (hasBook) "📖 فيه كتاب" else "بلا كتاب", fr = if (hasBook) "Avec livre" else "Sans livre", modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp), fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = if (hasBook) Color(0xFF1565C0) else Color(0xFF9E9E9E))
        }
        Surface(shape = RoundedCornerShape(5.dp), color = if (hasBoard) Color(0xFFEEEEEE) else Color(0xFFF5F5F5)) {
            BiText(ar = if (hasBoard) "⬛ فيه سبورة" else "بلا سبورة", fr = if (hasBoard) "Avec tableau" else "Sans tableau", modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp), fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = if (hasBoard) Color(0xFF212121) else Color(0xFF9E9E9E))
        }
    }
}

/** اسم المادة في التخطيط السنوي: الفرنسية تُكتب Français وليس بالعربية */
private fun planningSubjectLabel(matiere: String): String {
    val ar = com.example.data.planning.canonical.OfficialAnnualPlanningRepository.mapMatiereToArabic(matiere)
    return if (ar == "اللغة الفرنسية") "Français" else ar
}

/** بند محطة الإدماج/التقويم/العلاج المُولَّد (ليس تحضير درس) */
private fun isStationInst(i: com.example.data.planning.canonical.CanonicalLessonInstance): Boolean =
    i.lesson_unit_id.endsWith("_synth")

@Composable
private fun StationBadge() {
    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFFFF3E0)) {
        BiText(ar = "🟠 محطة: اقتراحات الإدماج والتقويم والعلاج", fr = "🟠 Station : propositions d'intégration, d'évaluation et de remédiation", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
    }
}

/** هل تنتهي كفاية في هذه المحطة (أسبوع التقويم)؟ يُستعمل لإظهار إشارة «تقويم الكفاية» على المادة/المجال */
private fun endingCompetencies(context: Context, levelCode: String, insts: List<com.example.data.planning.canonical.CanonicalLessonInstance>): Int {
    val lvl = levelCode.firstOrNull { it.isDigit() }?.digitToIntOrNull() ?: return 0
    return insts.count { isStationInst(it) &&
        com.example.data.planning.CompetenceContentRepository.find(context, lvl, it.lesson_unit_id)?.isEnd == true }
}

private fun endedAr(n: Int): String = when {
    n == 1 -> "كفاية منتهية واحدة"
    n == 2 -> "كفايتان منتهيتان"
    n in 3..10 -> "$n كفايات منتهية"
    else -> "$n كفاية منتهية"
}

/** عدد الكفايات المنتهية في الأسبوع، وفيها يكون التقويم في دفتر المتابعة. */
@Composable
private fun EndedCompetenciesPill(n: Int) {
    if (n <= 0) return
    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFFEBEE)) {
        BiText(
            ar = "📝 ${endedAr(n)} (تقويم في دفتر المتابعة)",
            fr = if (n == 1) "📝 1 compétence terminée (évaluation dans le cahier de suivi)" else "📝 $n compétences terminées (évaluation dans le cahier de suivi)",
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828)
        )
    }
}

@Composable
private fun EvalDuePill(n: Int) {
    if (n <= 0) return
    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFFEBEE)) {
        BiText(ar = "📝 تنتهي كفاية: أجرِ تقويمًا", fr = "📝 Fin de compétence : évaluer", modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
    }
}

/** عدد الوضعيات: كل بند محطة (إدماج + تقويم + علاج) وضعية واحدة */
private fun stationSituations(levelCode: String, insts: List<com.example.data.planning.canonical.CanonicalLessonInstance>): Int =
    insts.count { isStationInst(it) }

private fun situationsAr(n: Int): String = when {
    n == 1 -> "وضعية واحدة"
    n == 2 -> "وضعيتان"
    n in 3..10 -> "$n وضعيات"
    else -> "$n وضعية"
}

private fun situationsFr(n: Int): String = if (n == 1) "1 situation" else "$n situations"

@Composable
private fun CountPill(ar: String, fr: String, bg: Color, fg: Color) {
    Surface(shape = RoundedCornerShape(6.dp), color = bg) {
        BiText(ar = ar, fr = fr, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = fg)
    }
}

@Composable
private fun examProposalsCount(context: Context, levelCode: String, week: Int, enabled: Boolean, subjectCode: String? = null): Int {
    if (!enabled) return 0
    val st = produceState(0, levelCode, week, subjectCode) {
        value = withContext(Dispatchers.IO) {
            try {
                if (subjectCode != null) (if (com.example.data.exams.ExamsRepository.isNonExamSubject(levelCode, week, subjectCode)) 0 else com.example.data.exams.ExamsRepository.getSubject(context, levelCode, week, subjectCode)?.proposals?.size ?: 0)
                else com.example.data.exams.ExamsRepository.getProposalsCount(context, levelCode, week)
            } catch (e: Exception) { 0 }
        }
    }
    return st.value
}

private fun frPreps(n: Int): String = if (n == 1) "$n préparation" else "$n préparations"

private fun termFr(n: Int): String = when (n) { 1 -> "1er trimestre"; 2 -> "2e trimestre"; else -> "3e trimestre" }

private fun weekBadgeFr(type: String, completed: Boolean): String = when (type) {
    "accueil" -> "Accueil et mise à niveau"
    "integration" -> "Intégration, évaluation et remédiation"
    "examen" -> "Examens"
    "vacances" -> "Vacances scolaires"
    "exception_calendrier" -> "Étape d'évaluation spéciale"
    else -> if (completed) "Semaine achevée" else "Leçons et enseignement"
}

@Composable
private fun FavoriteStarButton(isFav: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(32.dp)) {
        Icon(
            imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
            contentDescription = if (isFav) "إزالة من المفضلة" else "إضافة إلى المفضلة",
            tint = if (isFav) Color(0xFFF9A825) else BentoPrimaryDesc.copy(alpha = 0.5f),
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun FavoritesScreen(
    context: Context,
    activeClass: ClassSection,
    levelCode: String,
    level: Int,
    progressState: AnnualPlanningProgress,
    favorites: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onLessonSelected: (CanonicalLessonInstance) -> Unit,
    onToggleLessonTaught: (String) -> Unit
) {
    // نبقي العناوين التي أُزيلت نجمتها ظاهرة حتى مغادرة الصفحة، فيمكن التراجع
    val lessons = remember(levelCode, activeClass.id, activeClass.isTerm2Activated, activeClass.isTerm3Activated) {
        favoriteLessonsOf(context, activeClass, levelCode, level, com.example.data.planning.LessonFavoritesStore.load(context, activeClass.id))
    }
    if (lessons.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            BiText(ar = "لا توجد عناوين مفضلة بعد. اضغط على النجمة ⭐ بجانب أي عنوان لإضافته.", fr = "Aucun favori pour le moment. Touchez l'étoile ⭐ à côté d'un titre pour l'ajouter.", modifier = Modifier.padding(24.dp), fontSize = 13.sp, color = BentoPrimaryDesc, center = true)
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(lessons, key = { lessonKeyOf(level, it) + "_" + it.partie }) { lesson ->
            val lessonId = lessonKeyOf(level, lesson)
            val isTaught = progressState.taughtLessons.contains(lessonId)
            val term = when {
                lesson.semaine <= 13 -> 1
                lesson.semaine <= 26 -> 2
                else -> 3
            }
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onLessonSelected(lesson) },
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = if (isTaught) Color(0xFFE8F5E9).copy(alpha = 0.7f) else MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                border = BorderStroke(1.2.dp, if (isTaught) Color(0xFF81C784) else Color(0xFFFFB300).copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = lesson.titre_officiel, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BentoPrimary)
                    Text(
                        text = planningSubjectLabel(lesson.matiere) + " • " + getDomainArabicLabel(context, levelCode, lesson.domaine),
                        fontSize = 11.5.sp, color = Color(0xFF455A64)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFE3F2FD)) {
                            BiText(ar = "الأسبوع ${lesson.semaine} • الفصل ${getFaslArabicName(term)}", fr = "Semaine ${lesson.semaine} • ${termFr(term)}", modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FavoriteStarButton(isFav = lessonId in favorites, onClick = { onToggleFavorite(lessonId) })
                            Surface(
                                modifier = Modifier.clickable { onToggleLessonTaught(lessonId) },
                                shape = RoundedCornerShape(8.dp),
                                color = if (isTaught) Color(0xFF2E7D32) else Color.Transparent,
                                border = BorderStroke(1.2.dp, if (isTaught) Color(0xFF2E7D32) else BentoPrimaryDesc.copy(alpha = 0.5f))
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(
                                        imageVector = if (isTaught) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (isTaught) Color.White else BentoPrimaryDesc,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    BiText(ar = "تم الإنجاز", fr = "Terminé", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isTaught) Color.White else BentoPrimaryDesc)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** عرض «حسب الكفايات»: لكل كفاية بطاقة (رمزها ونصها وأسبوع انتهائها) تحتها وحدات الفصل المفتوح فقط */
@Composable
private fun CompetenceModeUnitsScreen(
    context: Context,
    activeClass: ClassSection,
    levelCode: String,
    term: Int,
    level: Int,
    subject: CanonicalSubject,
    domainCode: String,
    progressState: AnnualPlanningProgress,
    favorites: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onLessonSelected: (CanonicalLessonInstance) -> Unit,
    onToggleLessonTaught: (String) -> Unit
) {
    val domain = remember(levelCode, subject, domainCode) { subject.domaines.find { it.code == domainCode } }
    val termWeeks = remember(levelCode, term) { OfficialAnnualPlanningRepository.getWeeksForFasl(context, levelCode, term).toSet() }
    val termLessons = remember(levelCode, term, subject, domainCode) {
        termLessonsOf(context, levelCode, term).filter { lessonMatchesSubject(it, subject) && it.domaine == domainCode }
    }
    fun termOfWeek(w: Int) = if (w <= 13) 1 else if (w <= 26) 2 else 3

    if (domain == null || domain.competences.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            BiText(ar = "لا توجد كفايات لهذا المجال.", fr = "Aucune compétence pour ce domaine.", modifier = Modifier.padding(24.dp), fontSize = 13.sp, color = BentoPrimaryDesc, center = true)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (comp in domain.competences) {
            // وحدات هذه الكفاية في الفصل الحالي فقط: الدروس + محطات الإدماج
            val lessonUnits = termLessons.filter { it.competence == comp.code }
            val stationUnits = comp.unites
                .filter { u -> u.semaines.isNotEmpty() && u.semaines.first() in termWeeks && (u.type == "integration" || u.titre.contains("إدماج")) }
                .mapNotNull { u ->
                    OfficialAnnualPlanningRepository.getLessonInstancesForWeek(context, levelCode, u.semaines.first())
                        .find { isStationInst(it) && it.matiere == subject.nom && it.domaine == domain.nom && it.titre_officiel == u.titre }
                }
            val units = (lessonUnits + stationUnits).sortedWith(compareBy({ it.semaine }, { it.partie }))
                .distinctBy { lessonKeyOf(level, it) + "_" + it.partie }
            if (units.isEmpty()) continue

            val allWeeks = comp.unites.flatMap { it.semaines }
            val endWeek = allWeeks.maxOrNull()
            val termsUsed = allWeeks.map { termOfWeek(it) }.distinct().sorted()
            val others = termsUsed.filter { it != term }
            val done = units.count { progressState.taughtLessons.contains(lessonKeyOf(level, it)) }

            item(key = "c_" + comp.code) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8EAF6)),
                    border = BorderStroke(1.2.dp, BentoPrimary.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val compNum = comp.code.filter { it.isDigit() }.ifEmpty { comp.code }
                            Surface(shape = RoundedCornerShape(6.dp), color = BentoPrimary) {
                                BiText(ar = "كفاية $compNum", fr = "Compétence $compNum", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                            }
                            BiText(ar = "الكفاية • $done / ${units.size}", fr = "Compétence • $done / ${units.size}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        }
                        run {
                            val real = units.filter { !isStationInst(it) }
                            val bb = remember(levelCode, comp.code, units.size) { com.example.data.planning.LessonPreparationRepository.countBooksAndBoards(context, levelCode, real) }
                            ContentChips(bb.first, bb.second, real.size)
                        }
                        if (!comp.enonce.isNullOrBlank()) {
                            Text(comp.enonce ?: "", fontSize = 12.sp, color = BentoPrimary, lineHeight = 18.sp)
                        }
                        if (endWeek != null) {
                            BiText(
                                ar = "تنتهي في الأسبوع $endWeek (${getFaslArabicName(termOfWeek(endWeek))})",
                                fr = "Se termine en semaine $endWeek (${termFr(termOfWeek(endWeek))})",
                                fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828)
                            )
                        }
                        if (others.isNotEmpty()) {
                            val ar = others.joinToString("، ") { t -> getFaslArabicName(t) + if (!activeClass.isTermUnlocked(t)) " 🔒" else "" }
                            val fr = others.joinToString(", ") { t -> termFr(t) + if (!activeClass.isTermUnlocked(t)) " 🔒" else "" }
                            BiText(ar = "تمتد أيضًا في: $ar", fr = "S'étend aussi en : $fr", fontSize = 11.sp, color = Color(0xFF5D4037))
                        }
                    }
                }
            }

            items(units, key = { "u_" + comp.code + "_" + lessonKeyOf(level, it) + "_" + it.partie }) { lesson ->
                val lessonId = lessonKeyOf(level, lesson)
                val isStation = isStationInst(lesson)
                val isTaught = progressState.taughtLessons.contains(lessonId)
                val title = when {
                    isStation -> "إدماج / تقويم / علاج"
                    lesson.nombre_parties > 1 -> "${lesson.titre_officiel} — الجزء ${lesson.partie} من ${lesson.nombre_parties}"
                    else -> lesson.titre_officiel
                }
                Card(
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp).clickable { onLessonSelected(lesson) },
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isTaught) Color(0xFFE8F5E9).copy(alpha = 0.7f) else if (isStation) Color(0xFFFFF3E0) else MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    border = BorderStroke(1.2.dp, if (isTaught) Color(0xFF81C784) else if (isStation) Color(0xFFFFB74D) else BentoGrayOutline.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isStation) Color(0xFFE65100) else BentoPrimary)
                        if (!isStation) {
                            val lf = remember(lesson, levelCode) { com.example.data.planning.LessonPreparationRepository.contentFlags(context, levelCode, lesson) }
                            LessonContentChips(lf.first, lf.second)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFE3F2FD)) {
                                BiText(ar = "الأسبوع ${lesson.semaine}", fr = "Semaine ${lesson.semaine}", modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (!isStation) FavoriteStarButton(isFav = lessonId in favorites, onClick = { onToggleFavorite(lessonId) })
                                Surface(
                                    modifier = Modifier.clickable { onToggleLessonTaught(lessonId) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isTaught) Color(0xFF2E7D32) else Color.Transparent,
                                    border = BorderStroke(1.2.dp, if (isTaught) Color(0xFF2E7D32) else BentoPrimaryDesc.copy(alpha = 0.5f))
                                ) {
                                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(
                                            imageVector = if (isTaught) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (isTaught) Color.White else BentoPrimaryDesc,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        BiText(ar = "تم الإنجاز", fr = "Terminé", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isTaught) Color.White else BentoPrimaryDesc)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** المحتوى هنا بلغة مادته فقط: لا يتبع لغة التطبيق. */
private fun uiT(ar: String): String = ar
private fun uiTf(ar: String, vararg args: Any?): String {
    var out = ar
    args.forEachIndexed { i, a -> out = out.replace("{" + i + "}", a?.toString() ?: "") }
    return out
}
