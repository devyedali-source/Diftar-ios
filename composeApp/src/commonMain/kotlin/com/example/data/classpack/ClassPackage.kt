package com.example.data.classpack

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.models.AttendanceRecord
import com.example.data.models.ClassSection
import com.example.data.models.ClassSubjectCustomization
import com.example.data.models.Grade
import com.example.data.models.GradeAbsence
import com.example.data.models.Student
import com.example.data.models.StudentManualTermAverage
import com.example.data.models.Subject
import com.example.data.repository.TeacherRepository
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.util.UUID

/**
 * ملف كشوف قسم: يرسله المعلم إلى المدير (عبر واتساب) فيستقبله المدير قسمًا «مُستلَمًا».
 * يحوي بيانات القسم كاملة كما هي عند المعلم؛ لا يُعاد حساب أي درجة عند المدير.
 */
@kotlinx.serialization.Serializable
data class ClassPackage(
    val format: Int = 1,
    val packageId: String,
    val createdAt: Long,
    val teacherName: String = "",
    val teacherStampShow: Boolean = false,
    val teacherSignatureStyle: Int = 0,
    /** إعدادات عامة تؤثر في الكشف (سلم التنقيط، الحدود…) كما عند المعلم، بصيغة نوع:قيمة. */
    val globals: Map<String, String> = emptyMap(),
    val classSection: ClassSection,
    val students: List<Student> = emptyList(),
    val subjects: List<Subject> = emptyList(),
    val grades: List<Grade> = emptyList(),
    val customizations: List<ClassSubjectCustomization> = emptyList(),
    val manualAverages: List<StudentManualTermAverage> = emptyList(),
    val absences: List<GradeAbsence> = emptyList(),
    val attendance: List<AttendanceRecord> = emptyList(),
    /** إعدادات القسم (مفاتيحها بلا بادئة رقم القسم)، بصيغة نوع:قيمة. */
    val classPrefs: Map<String, String> = emptyMap(),
    /** > 0: الحزمة مبنية من لائحة نتائج تفصيلية لفصل واحد؛ لا تُحذف معها نتائج الفصول الأخرى. */
    val mergeTerm: Int = 0,
    /** الفصول المفعّلة عند المعلم وقت التصدير؛ لا تُصدَّر نتائج غيرها ولا يُنتج المدير كشوفها. */
    val unlockedTerms: List<Int> = emptyList(),
    /** معدلات ورتب اللائحة كما هي (تُعتمد دون إعادة حساب). */
    val listRows: List<ListRow> = emptyList()
)

@kotlinx.serialization.Serializable
data class ListRow(
    val studentId: Long, val term: Int, val avg20: Double, val rank: Int, val absent: Boolean,
    /** الفصل الثالث/الأخير: المعدل العام والرتبة العامة كما في اللائحة */
    val gen20: Double = 0.0, val genRank: Int = 0, val genAbsent: Boolean = false
)

class ImportOutcome(val classId: Long, val updated: Boolean, val studentCount: Int, val className: String, val globalsDiffer: Map<String, String>)

object ClassPackageManager {
    const val PREFS = "teacher_settings_prefs"
    const val EXTENSION = "kushuf"

    /** المفاتيح العامة التي تؤثر في نتائج الكشف. */
    val GLOBAL_KEYS: List<String> = buildList {
        add("is_out_of_ten"); add("use_final_exam_formula"); add("fail_note_exam_1_and_2")
        for (b in listOf("fail", "pass", "acceptable", "good", "very_good")) {
            add("${b}_bound"); for (t in 1..3) add("${b}_bound_t$t")
        }
    }

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val adapter = moshi.adapter(ClassPackage::class.java)

    private fun encode(v: Any?): String? = when (v) {
        is Boolean -> "b:$v"; is Int -> "i:$v"; is Long -> "l:$v"; is Float -> "f:$v"; is String -> "s:$v"
        else -> null
    }

    private fun putDecoded(ed: android.content.SharedPreferences.Editor, key: String, enc: String) {
        val t = enc.substringBefore(':'); val v = enc.substringAfter(':')
        when (t) {
            "b" -> ed.putBoolean(key, v.toBoolean())
            "i" -> v.toIntOrNull()?.let { ed.putInt(key, it) }
            "l" -> v.toLongOrNull()?.let { ed.putLong(key, it) }
            "f" -> v.toFloatOrNull()?.let { ed.putFloat(key, it) }
            else -> ed.putString(key, v)
        }
    }

    /** يصدّر قسمًا إلى ملف في مجلد الكاش ويعيده. */
    suspend fun export(context: Context, repo: TeacherRepository, classId: Long): File? {
        val section = repo.getAllClassSectionsList().firstOrNull { it.id == classId } ?: return null
        val students = repo.getAllStudentsList().filter { it.classId == classId }
        val ids = students.map { it.id }.toSet()
        val unlocked = (1..4).filter { section.isTermUnlocked(it) }
        val gradeTerms = unlocked.map { if (it == 4) 3 else it }.toSet()
        val grades = repo.getAllGradesList().filter { it.studentId in ids && it.termId in gradeTerms }
        val customizations = repo.getAllCustomizationsList().filter { it.classId == classId }
        val absences = repo.getAllAbsencesList().filter { it.studentId in ids && it.termId in gradeTerms }
        val manual = repo.getAllManualTermAveragesList().filter { it.studentId in ids && (it.termId in unlocked || (4 in unlocked && it.termId in 1..2)) }
        val attendance = repo.getAllAttendanceList().filter { it.classId == classId }
        val subjectIds = grades.map { it.subjectId }.toSet() + customizations.map { it.subjectId } + absences.map { it.subjectId }
        val subjects = repo.getAllSubjectsList().filter { it.id in subjectIds || it.classId == classId }
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val prefix = "${classId}_"
        val classPrefs = LinkedHashMap<String, String>()
        for ((k, v) in p.all) if (k.startsWith(prefix)) encode(v)?.let { classPrefs[k.removePrefix(prefix)] = it }
        val globals = LinkedHashMap<String, String>()
        for (k in GLOBAL_KEYS) p.all[k]?.let { v -> encode(v)?.let { globals[k] = it } }
        var pid = p.getString("pkg_id_$classId", null)
        if (pid.isNullOrBlank()) { pid = UUID.randomUUID().toString(); p.edit().putString("pkg_id_$classId", pid).apply() }
        val pkg = ClassPackage(
            packageId = pid, createdAt = System.currentTimeMillis(),
            teacherName = p.getString("stamp_teacher_name", "").orEmpty(),
            teacherStampShow = p.getBoolean("stamp_teacher_show_in_reports", false),
            teacherSignatureStyle = p.getInt("signature_style_teacher", 0),
            globals = globals, classSection = section, students = students, subjects = subjects, grades = grades,
            customizations = customizations, manualAverages = manual, absences = absences, attendance = attendance,
            classPrefs = classPrefs, unlockedTerms = unlocked
        )
        val safe = section.name.replace(Regex("[^\\p{L}\\p{N}]+"), "_").trim('_').ifBlank { "class" }
        val f = File(context.cacheDir, "كشوف_$safe.$EXTENSION")
        val body = adapter.toJson(pkg)
        f.writeText(Authenticity.PKG_MARK + Authenticity.hmacHex(body) + "\n" + body, Charsets.UTF_8)
        return f
    }

    /** مشاركة الملف عبر واتساب/غيره (المعلم يختار المدير من واتساب). */
    fun share(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val i = Intent(Intent.ACTION_SEND).apply {
            type = "application/octet-stream"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "كشوف القسم للمدير")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(i, "إرسال الكشوف إلى المدير").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun parse(text: String): ClassPackage? = try {
        // ختم الأصالة: ملف الكشوف يجب أن يكون صادرًا من التطبيق دون تعديل
        val nl = text.indexOf('\n')
        val head = if (nl > 0) text.substring(0, nl).trim() else ""
        val body = if (nl > 0) text.substring(nl + 1) else ""
        if (!head.startsWith(Authenticity.PKG_MARK) || head.removePrefix(Authenticity.PKG_MARK) != Authenticity.hmacHex(body)) null
        else adapter.fromJson(body)?.takeIf { it.format == 1 && it.packageId.isNotBlank() }
    } catch (e: Exception) { null }

    private fun norm(s: String) = s.trim().replace(Regex("\\s+"), " ")

    /** يستلم الحزمة: قسم جديد، أو تحديث القسم المستلَم سابقًا بإبقاء معرّفات التلاميذ (المطابقة بالرقم المدرسي ثم الوطني ثم الاسم). */
    suspend fun import(context: Context, repo: TeacherRepository, pkg: ClassPackage): ImportOutcome {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val sec = pkg.classSection
        val existing = repo.getAllClassSectionsList()
        val mapped = p.getLong("rcv_map_${pkg.packageId}", -1L)
        val prior = existing.firstOrNull { it.id == mapped }
        val received = sec.copy(
            id = prior?.id ?: 0L, isActivated = true, isTerm1Activated = true, isTerm2Activated = true,
            isTerm3Activated = true,
            isTerm4Activated = if (pkg.mergeTerm > 0) (pkg.mergeTerm == 4 || prior?.isTerm4Activated == true) else (4 in pkg.unlockedTerms),
            isSyncedToServer = true
        )
        val classId = if (prior != null) { repo.insertClassSection(received); prior.id } else repo.insertClassSection(received)

        // التلاميذ
        val locals = repo.getAllStudentsList().filter { it.classId == classId }.toMutableList()
        val studentMap = HashMap<Long, Long>()
        fun match(s: Student): Student? {
            val c = locals.firstOrNull { s.schoolId.isNotBlank() && it.schoolId.trim() == s.schoolId.trim() }
                ?: locals.firstOrNull { s.nationalId.isNotBlank() && it.nationalId.trim() == s.nationalId.trim() }
                ?: locals.firstOrNull { norm(it.name) == norm(s.name) }
            if (c != null) locals.remove(c)
            return c
        }
        for (s in pkg.students) {
            val m = match(s)
            if (m != null) { repo.insertStudent(s.copy(id = m.id, classId = classId)); studentMap[s.id] = m.id }
            else studentMap[s.id] = repo.insertStudent(s.copy(id = 0, classId = classId))
        }
        if (pkg.mergeTerm == 0) {
            for (gone in locals) { repo.deleteGradesByStudent(gone.id); repo.deleteStudent(gone.id) }
            repo.deleteGradesByClass(classId)
        }

        // المواد
        val allSubjects = repo.getAllSubjectsList()
        val subjectMap = HashMap<Long, Long>()
        for (s in pkg.subjects) {
            val classSpecific = s.classId != 0L
            val found = if (!classSpecific)
                allSubjects.firstOrNull { it.classId == 0L && it.level == s.level && norm(it.name) == norm(s.name) && it.maxPoints == s.maxPoints }
            else
                allSubjects.firstOrNull { it.classId == classId && it.level == s.level && norm(it.name) == norm(s.name) }
            subjectMap[s.id] = found?.id ?: repo.insertSubject(s.copy(id = 0, classId = classId))
        }
        repo.insertGrades(pkg.grades.mapNotNull { g ->
            val st = studentMap[g.studentId] ?: return@mapNotNull null; val sb = subjectMap[g.subjectId] ?: return@mapNotNull null
            g.copy(studentId = st, subjectId = sb)
        })
        repo.insertCustomizations(pkg.customizations.mapNotNull { c ->
            val sb = subjectMap[c.subjectId] ?: return@mapNotNull null; c.copy(classId = classId, subjectId = sb)
        })
        repo.insertManualTermAverages(pkg.manualAverages.mapNotNull { m -> studentMap[m.studentId]?.let { m.copy(studentId = it) } })
        repo.insertAbsences(pkg.absences.mapNotNull { a ->
            val st = studentMap[a.studentId] ?: return@mapNotNull null; val sb = subjectMap[a.subjectId] ?: return@mapNotNull null
            a.copy(studentId = st, subjectId = sb)
        })
        repo.insertAttendance(pkg.attendance.mapNotNull { a -> studentMap[a.studentId]?.let { a.copy(studentId = it, classId = classId) } })

        // إعدادات القسم: عند التحديث نُبقي ما عدّله المدير (لا نكتب إلا المفقود)
        val ed = p.edit()
        for ((k, enc) in pkg.classPrefs) {
            val key = "${classId}_$k"
            if (prior == null || !p.contains(key)) putDecoded(ed, key, enc)
        }
        if (pkg.mergeTerm > 0) {
            val rows = pkg.listRows.mapNotNull { r -> studentMap[r.studentId]?.let { "$it,${r.avg20},${r.rank},${if (r.absent) 1 else 0}" } }
            ed.putString("rcv_${classId}_lst_${pkg.mergeTerm}", rows.joinToString(";"))
            if (pkg.mergeTerm >= 3) {
                val gen = pkg.listRows.mapNotNull { r -> studentMap[r.studentId]?.let { "$it,${r.gen20},${r.genRank},${if (r.genAbsent) 1 else 0}" } }
                ed.putString("rcv_${classId}_gen", gen.joinToString(";"))
            }
        }
        ed.putLong("rcv_map_${pkg.packageId}", classId)
        ed.putString("rcv_${classId}_pkg", pkg.packageId)
        if (pkg.mergeTerm == 0) ed.putString("rcv_${classId}_terms", pkg.unlockedTerms.joinToString(","))
        ed.putString("rcv_${classId}_teacher", pkg.teacherName)
        ed.putLong("rcv_${classId}_time", System.currentTimeMillis())
        ed.putBoolean("rcv_${classId}_tshow", pkg.teacherStampShow)
        ed.putInt("rcv_${classId}_tsig", pkg.teacherSignatureStyle)
        ed.apply()

        // إعدادات عامة مختلفة عند المدير
        val differ = LinkedHashMap<String, String>()
        for ((k, enc) in pkg.globals) {
            val cur = p.all[k]?.let { encode(it) }
            if (cur != enc) differ[k] = enc
        }
        return ImportOutcome(classId, prior != null, pkg.students.size, sec.name, differ)
    }

    fun isReceived(context: Context, classId: Long): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).contains("rcv_${classId}_pkg")

    fun receivedIds(context: Context): Set<Long> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).all.keys
            .filter { it.startsWith("rcv_") && it.endsWith("_pkg") }
            .mapNotNull { it.removePrefix("rcv_").removeSuffix("_pkg").toLongOrNull() }.toSet()
}
