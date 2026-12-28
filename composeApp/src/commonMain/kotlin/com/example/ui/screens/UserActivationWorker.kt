package com.example.ui.screens

import kotlinx.coroutines.IO
import com.example.compat.*
import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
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
 * عند المستخدم: ما دام له طلب تفعيل معلّق (خلال 7 أيام) يفحص كل ~15 دقيقة أقسام الطلب على الخادم،
 * فإذا فُعّلت فصولها ظهر إشعار نظام «تم التفعيل ✅» حتى والتطبيق مغلق. يقرأ فقط ولا يغيّر شيئًا في الخادم،
 * ويتوقف تلقائيًا حين لا يبقى طلب معلّق.
 */
class UserActivationWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return Result.success()
        val ctx = applicationContext
        val now = System.currentTimeMillis()
        val pending = MyRequestsStore.all(ctx, uid).filter { it.status == "pending" && it.kind == "class" && now - it.createdAt < 7L * 24 * 3600 * 1000 }
        if (pending.isEmpty()) { UserActivationPoll.cancel(ctx); return Result.success() }
        return try {
            val db = FirebaseFirestore.getInstance()
            for (r in pending) {
                val need: Set<Int> = when (r.retryPlan) { "full" -> setOf(2, 3); "final" -> setOf(4); "s3" -> setOf(3); else -> setOf(2) }
                var all = r.retry.isNotEmpty()
                for (cid in r.retry) {
                    val d = db.collection("teachers").document(uid).collection("classes").document(cid.toString())
                        .get(com.google.firebase.firestore.Source.SERVER).awaitResult()
                    if (!d.exists() || !need.all { t -> d.getBoolean("isTerm${t}Activated") == true }) { all = false; break }
                }
                if (all && MyRequestsStore.updateStatus(ctx, uid, r.id, "completed", "")) {
                    notifyDone(ctx, r.retry.size)
                }
            }
            Result.success()
        } catch (e: Throwable) {
            Result.retry()
        }
    }

    private fun notifyDone(ctx: Context, n: Int) {
        try {
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) return
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(NotificationChannel("activation_done", "تفعيل الأقسام", NotificationManager.IMPORTANCE_HIGH))
            val launch = ctx.packageManager.getLaunchIntentForPackage(ctx.packageName)
            val pi = PendingIntent.getActivity(ctx, 1, launch ?: android.content.Intent(), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val text = (if (n > 1) "تم تفعيل أقسامك ($n)." else "تم تفعيل قسمك.") + " افتح التطبيق وأنت متصل بالإنترنت ثم صفحة النتائج واختر الفصل ليختفي القفل."
            nm.notify(7002, NotificationCompat.Builder(ctx, "activation_done")
                .setSmallIcon(android.R.drawable.stat_notify_chat)
                .setContentTitle("تم التفعيل ✅")
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true).setContentIntent(pi).build())
        } catch (_: Throwable) {}
    }
}

object UserActivationPoll {
    private const val WORK_NAME = "user_activation_poll"
    fun schedule(context: Context) {
        try {
            val req = PeriodicWorkRequestBuilder<UserActivationWorker>(15, TimeUnit.MINUTES)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, req)
        } catch (_: Throwable) {}
    }
    fun cancel(context: Context) {
        try { WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME) } catch (_: Throwable) {}
    }
}

private suspend fun <T> com.google.android.gms.tasks.Task<T>.awaitResult(): T =
    suspendCancellableCoroutine { c ->
        addOnSuccessListener { c.resume(it) }
        addOnFailureListener { c.resumeWithException(it) }
    }
