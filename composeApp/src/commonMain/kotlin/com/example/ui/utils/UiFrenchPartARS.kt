package com.example.ui.utils

import kotlinx.coroutines.IO
import com.example.compat.*

/** ترجمات فرنسية إضافية للواجهات (الجزء ARS). */
internal fun frPartARS(m: MutableMap<String, String>) {
    m["لا يوجد اتصال بالإنترنت. لم يُرسل الطلب، أعد المحاولة عند توفر الشبكة."] = "Pas de connexion internet. La demande n'a pas été envoyée, réessayez quand le réseau sera disponible."
    m["الإنترنت ضعيف، لم يصل الطلب إلى الخادم. أعد المحاولة عند توفر الشبكة."] = "Internet est faible, la demande n'a pas atteint le serveur. Réessayez quand le réseau sera disponible."
    m["رفض الخادم الطلب لأن حسابك غير معرَّف لديه حاليًا (ليست مشكلة إنترنت). سجّل الخروج من «معلوماتي الشخصية والحساب» ثم الدخول من جديد وأعد المحاولة."] = "Le serveur a refusé la demande car votre compte n'y est pas identifié pour le moment (ce n'est pas un problème d'internet). Déconnectez-vous de « Mes informations personnelles et compte » puis reconnectez-vous et réessayez."
    m["لم يتعرّف التطبيق على حسابك. سجّل الخروج ثم الدخول من جديد وأعد المحاولة."] = "L'application n'a pas reconnu votre compte. Déconnectez-vous puis reconnectez-vous et réessayez."
}
