package com.example.ui.screens

import com.example.compat.*
import android.content.Context

/**
 * استعلام دوري عن حالة طلب التفعيل: في الأندرويد يعمل بـ WorkManager في الخلفية.
 * على الآيفون لا توجد مهام خلفية دورية مماثلة، فتُفحص الحالة عند فتح «طلباتي» فقط.
 */
object UserActivationPoll {
    fun schedule(context: Context) {}
    fun cancel(context: Context) {}
}
