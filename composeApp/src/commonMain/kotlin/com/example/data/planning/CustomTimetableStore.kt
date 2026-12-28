package com.example.data.planning

import com.example.compat.*
import kotlinx.coroutines.IO

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * الجدول الزمني الشخصي للمعلم (محلي على هذا الجهاز فقط، لكل قسم).
 * الجدول الرسمي لا يُعدَّل أبداً؛ إن لم يوجد جدول شخصي يُستعمل الرسمي.
 */
data class TimetableOptions(
    val showSaturday: Boolean = false,
    val pmStart: String = DEFAULT_PM_START,
    val pmEnd: String = DEFAULT_PM_END
) {
    companion object {
        const val DEFAULT_PM_START = "12:00"
        const val DEFAULT_PM_END = "14:00"
    }
}

object CustomTimetableStore {
    private const val PREFS = "custom_timetables_v1"

    private fun key(classId: Long) = "class_$classId"

    fun load(context: Context, classId: Long): List<OfficialTimetableSlot>? {
        return try {
            val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(key(classId), null)
                ?: return null
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                OfficialTimetableSlot(
                    id = o.getString("id"),
                    level = o.optInt("level", 1),
                    day = DayOfWeekAr.valueOf(o.getString("day")),
                    periodType = TimetablePeriodType.valueOf(o.getString("period")),
                    slotIndex = o.optInt("index", 0),
                    subject = o.optString("subject", ""),
                    branch = o.optString("branch", ""),
                    durationMinutes = o.optInt("duration", 30),
                    isFrench = o.optBoolean("french", false)
                )
            }
        } catch (e: Exception) {
            null
        }
    }

    fun save(context: Context, classId: Long, slots: List<OfficialTimetableSlot>) {
        try {
            val arr = JSONArray()
            slots.forEach { s ->
                arr.put(JSONObject().apply {
                    put("id", s.id)
                    put("level", s.level)
                    put("day", s.day.name)
                    put("period", s.periodType.name)
                    put("index", s.slotIndex)
                    put("subject", s.subject)
                    put("branch", s.branch)
                    put("duration", s.durationMinutes)
                    put("french", s.isFrench)
                })
            }
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(key(classId), arr.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun clear(context: Context, classId: Long) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(key(classId)).apply()
        saveOptions(context, classId, TimetableOptions())
    }

    // ===== خيارات شخصية: إظهار السبت، وتوقيت الفترة المسائية =====
    private const val OPT_PREFS = "custom_timetable_opts_v1"

    fun loadOptions(context: Context, classId: Long): TimetableOptions {
        return try {
            val p = context.getSharedPreferences(OPT_PREFS, Context.MODE_PRIVATE)
            TimetableOptions(
                showSaturday = p.getBoolean("sat_$classId", false),
                pmStart = p.getString("pm_start_$classId", null) ?: TimetableOptions.DEFAULT_PM_START,
                pmEnd = p.getString("pm_end_$classId", null) ?: TimetableOptions.DEFAULT_PM_END
            )
        } catch (e: Exception) {
            TimetableOptions()
        }
    }

    fun saveOptions(context: Context, classId: Long, o: TimetableOptions) {
        try {
            context.getSharedPreferences(OPT_PREFS, Context.MODE_PRIVATE).edit()
                .putBoolean("sat_$classId", o.showSaturday)
                .putString("pm_start_$classId", o.pmStart)
                .putString("pm_end_$classId", o.pmEnd)
                .apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
