package com.example.data.security

import kotlinx.coroutines.IO
import com.example.compat.*
import android.content.Context

/** حماية شاشة التطبيق (بصمة / رمز قفل الهاتف): مطفأة افتراضيًا، ويفعّلها المستخدم من الشاشة الرئيسية. */
object AppLock {
    private const val PREFS = "app_lock_prefs"
    private const val KEY = "app_lock_enabled_v1"

    fun isEnabled(ctx: Context): Boolean =
        try { ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY, false) } catch (e: Exception) { false }

    fun setEnabled(ctx: Context, enabled: Boolean) {
        try { ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY, enabled).apply() } catch (e: Exception) {}
    }

    /** تضبطها MainActivity: تطلب التحقق من هوية المستخدم ثم تُرجع (نجح؟، رسالة خطأ إن وُجدت). */
    var verifier: (((Boolean, String?) -> Unit) -> Unit)? = null
}
