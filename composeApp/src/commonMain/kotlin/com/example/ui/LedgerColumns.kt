package com.example.ui

import android.content.Context

/**
 * أعمدة لائحة النتائج التفصيلية التي يمكن إخفاؤها/إظهارها.
 * تظهر دائمًا: الرقم، الاسم، المجموع، المعدل، الرتبة، الملاحظة والقرار.
 * «المواد» خيار واحد: تظهر كل المواد أو تختفي كلها.
 */
data class LedgerColumns(
    val subjects: Boolean = true,
    val nationalId: Boolean = true,
    val schoolId: Boolean = true
) {
    companion object {
        private const val PREFS = "ledger_columns_prefs"

        fun load(context: Context): LedgerColumns = try {
            val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            LedgerColumns(
                subjects = p.getBoolean("subjects", true),
                nationalId = p.getBoolean("national_id", true),
                schoolId = p.getBoolean("school_id", true)
            )
        } catch (e: Throwable) { LedgerColumns() }

        fun save(context: Context, c: LedgerColumns) {
            try {
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putBoolean("subjects", c.subjects)
                    .putBoolean("national_id", c.nationalId)
                    .putBoolean("school_id", c.schoolId)
                    .apply()
            } catch (_: Throwable) {}
        }
    }
}
