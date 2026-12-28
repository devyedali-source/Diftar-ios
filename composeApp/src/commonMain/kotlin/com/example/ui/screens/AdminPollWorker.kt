package com.example.ui.screens

import kotlinx.coroutines.IO
import com.example.compat.*
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import java.util.concurrent.TimeUnit

/**
 * فحص دوري (كل 15 دقيقة تقريبًا) لطلبات التفعيل الجديدة، لمدير الأقسام فقط،
 * حتى والتطبيق مغلق. لا يغيّر شيئًا في الخادم.
 */
class AdminPollWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        val email = FirebaseAuth.getInstance().currentUser?.email?.trim()?.lowercase()
        if (email != AdminPoll.ADMIN_EMAIL) return Result.success()
        return try {
            val db = FirebaseFirestore.getInstance()
            val ids = mutableSetOf<String>()
            var firstDoc: com.google.firebase.firestore.DocumentSnapshot? = null
            // طلبات الأقسام بالاستمارة أُلغيت (التفعيل بروابط واتساب فقط)، فلا تنبيه لها؛ تبقى طلبات الدورة
            for (col in listOf("course_activation_requests")) {
                val snap = db.collection(col)
                    .whereEqualTo("type", "payment")
                    .whereEqualTo("status", "pending")
                    .get().awaitResult()
                for (d in snap.documents) {
                    ids.add(d.id)
                    if (firstDoc == null) firstDoc = d
                }
            }
            val prefs = applicationContext.getSharedPreferences("admin_poll", Context.MODE_PRIVATE)
            val seen = prefs.getStringSet("seen", emptySet()) ?: emptySet()
            val fresh = ids.filter { it !in seen }
            if (fresh.isNotEmpty()) {
                val text = if (ids.size == 1) {
                    val amt = firstDoc?.get("amountDue")?.toString() ?: ""
                    val w = firstDoc?.getString("walletName") ?: ""
                    "$amt أوقية · $w"
                } else "لديك ${ids.size} طلبات تنتظر"
                AdminAlerts.notifyNewRequest(applicationContext, text)
            }
            // نحفظ المعلّقة الحالية فقط، فإن عاد طلب لاحقًا يُنبَّه إليه من جديد
            prefs.edit().putStringSet("seen", ids.toSet()).apply()
            Result.success()
        } catch (e: Throwable) {
            Result.retry()
        }
    }
}

object AdminPoll {
    const val ADMIN_EMAIL = "elyedalimoctar@gmail.com"
    private const val WORK_NAME = "admin_pay_poll"

    fun schedule(context: Context) {
        try {
            val req = PeriodicWorkRequestBuilder<AdminPollWorker>(15, TimeUnit.MINUTES)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, req)
        } catch (_: Throwable) {}
    }

    fun cancel(context: Context) {
        try { WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME) } catch (_: Throwable) {}
    }

    /** حتى لا يُنبَّه المدير مرتين لطلب ظهر في الاستماع اللحظي. */
    fun markSeen(context: Context, id: String) {
        try {
            val p = context.getSharedPreferences("admin_poll", Context.MODE_PRIVATE)
            val s = (p.getStringSet("seen", emptySet()) ?: emptySet()).toMutableSet()
            s.add(id)
            p.edit().putStringSet("seen", s).apply()
        } catch (_: Throwable) {}
    }

    /** يطلب مرة واحدة من النظام استثناء التطبيق من توفير البطارية. */
    fun askBatteryExemptionOnce(context: Context) {
        try {
            if (Build.VERSION.SDK_INT < 23) return
            val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            if (pm.isIgnoringBatteryOptimizations(context.packageName)) return
            val p = context.getSharedPreferences("admin_poll", Context.MODE_PRIVATE)
            if (p.getBoolean("battery_asked", false)) return
            p.edit().putBoolean("battery_asked", true).apply()
            val i = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                .setData(Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(i)
        } catch (_: Throwable) {}
    }
}

private suspend fun <T> com.google.android.gms.tasks.Task<T>.awaitResult(): T =
    suspendCancellableCoroutine { c ->
        addOnSuccessListener { c.resume(it) }
        addOnFailureListener { c.resumeWithException(it) }
    }
