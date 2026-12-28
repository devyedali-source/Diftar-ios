package com.example.ui.utils

import kotlinx.coroutines.IO
import com.example.compat.*
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import com.google.firebase.firestore.DocumentReference
import java.util.concurrent.atomic.AtomicBoolean

/**
 * يرسل طلب التفعيل إلى الخادم ولا يُكمل (فتح الواتساب) إلا بعد أن يؤكد الخادم الاستلام،
 * حتى لا يصل المدير رابط لطلب غير موجود. إذا لم يصل الطلب خلال مهلة قصيرة يُلغى ولا يبقى معلّقًا.
 */
object ActivationRequestSender {
    private const val TIMEOUT_MS = 20000L
    const val MSG_NO_NET = "لا يوجد اتصال بالإنترنت. لم يُرسل الطلب، أعد المحاولة عند توفر الشبكة."
    const val MSG_WEAK_NET = "الإنترنت ضعيف، لم يصل الطلب إلى الخادم. أعد المحاولة عند توفر الشبكة."

    const val MSG_AUTH = "رفض الخادم الطلب لأن حسابك غير معرَّف لديه حاليًا (ليست مشكلة إنترنت). سجّل الخروج من «معلوماتي الشخصية والحساب» ثم الدخول من جديد وأعد المحاولة."

    private fun failMessage(e: Exception?): String {
        val code = (e as? com.google.firebase.firestore.FirebaseFirestoreException)?.code
        return when (code) {
            com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED,
            com.google.firebase.firestore.FirebaseFirestoreException.Code.UNAUTHENTICATED -> "$MSG_AUTH (رمز: ${code.name})"
            null -> MSG_WEAK_NET + (if (e != null) " (رمز: ${e.javaClass.simpleName})" else "")
            else -> "$MSG_WEAK_NET (رمز: ${code.name})"
        }
    }

    private fun isOnline(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val caps = cm.getNetworkCapabilities(cm.activeNetwork)
            caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (e: Exception) {
            true
        }
    }

    /** يجب استدعاؤها من الخيط الرئيسي. */
    fun send(
        context: Context,
        docRef: DocumentReference,
        data: Map<String, Any?>,
        timeoutMs: Long = TIMEOUT_MS,
        onSending: (Boolean) -> Unit,
        onSuccess: () -> Unit,
        onFail: (String) -> Unit
    ) {
        if (!isOnline(context)) {
            onFail(MSG_NO_NET)
            return
        }
        if ((data["userId"] as? String).isNullOrBlank()) {
            onFail("لم يتعرّف التطبيق على حسابك. سجّل الخروج ثم الدخول من جديد وأعد المحاولة.")
            return
        }
        onSending(true)
        val done = AtomicBoolean(false)
        val handler = Handler(Looper.getMainLooper())
        val timeout = Runnable {
            if (done.compareAndSet(false, true)) {
                // نلغي الطلب المعلّق حتى لا يصل لاحقًا دون علم المستخدم
                try { docRef.delete() } catch (e: Exception) { }
                onSending(false)
                onFail("$MSG_WEAK_NET (رمز: TIMEOUT)")
            }
        }
        handler.postDelayed(timeout, timeoutMs)
        try {
            docRef.set(data).addOnCompleteListener { task ->
                if (done.compareAndSet(false, true)) {
                    handler.removeCallbacks(timeout)
                    onSending(false)
                    if (task.isSuccessful) { onSuccess(); return@addOnCompleteListener }
                    val ex = task.exception as? com.google.firebase.firestore.FirebaseFirestoreException
                    if (ex?.code == com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                        // معرّف الطلب ثابت (حساب+قسم+فصل+سنة): إن وُجد طلب سابق بنفس المعرّف رفضت القاعدة إعادة كتابته.
                        // لذلك نقرأه: معلّق → نعتبره مُرسلًا (الرابط صالح)؛ مرفوض/منفّذ → نحذفه ونرسل طلبًا جديدًا.
                        onSending(true)
                        docRef.get().addOnCompleteListener { g ->
                            val snap = g.result
                            if (!g.isSuccessful || snap == null || !snap.exists()) {
                                onSending(false); onFail(failMessage(ex)); return@addOnCompleteListener
                            }
                            if (snap.getString("status") == "pending") {
                                onSending(false); onSuccess(); return@addOnCompleteListener
                            }
                            docRef.delete().addOnCompleteListener { d ->
                                if (!d.isSuccessful) { onSending(false); onFail(failMessage(d.exception)); return@addOnCompleteListener }
                                docRef.set(data).addOnCompleteListener { t2 ->
                                    onSending(false)
                                    if (t2.isSuccessful) onSuccess() else onFail(failMessage(t2.exception))
                                }
                            }
                        }
                    } else onFail(failMessage(task.exception))
                }
            }
        } catch (e: Exception) {
            if (done.compareAndSet(false, true)) {
                handler.removeCallbacks(timeout)
                onSending(false)
                onFail(failMessage(e))
            }
        }
    }
}
