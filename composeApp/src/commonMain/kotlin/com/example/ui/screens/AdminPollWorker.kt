package com.example.ui.screens

import com.example.compat.*
import android.content.Context

/** استعلام المدير الدوري عن طلبات الدفع: يعمل في الأندرويد بالخلفية؛ على الآيفون لا مهام خلفية دورية. */
object AdminPoll {
    const val ADMIN_EMAIL = "elyedalimoctar@gmail.com"

    fun schedule(context: Context) {}
    fun cancel(context: Context) {}

    /** حتى لا يُنبَّه المدير مرتين لطلب ظهر في الاستماع اللحظي. */
    fun markSeen(context: Context, id: String) {
        try {
            val p = context.getSharedPreferences("admin_poll", Context.MODE_PRIVATE)
            val s = (p.getStringSet("seen", emptySet()) ?: emptySet()).toMutableSet()
            s.add(id)
            p.edit().putStringSet("seen", s).apply()
        } catch (_: Throwable) {}
    }

    fun askBatteryExemptionOnce(context: Context) {}
}
