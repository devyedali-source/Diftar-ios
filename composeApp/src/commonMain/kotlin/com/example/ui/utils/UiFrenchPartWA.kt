package com.example.ui.utils

/** ترجمات فرنسية (الجزء WA): مشاركة الكشوف مع الأولياء عبر واتساب. */
internal fun frPartWA(m: MutableMap<String, String>) {
    fun a(k: String, v: String) { if (!m.containsKey(k)) m[k] = v }
    a("مشاركة الكشوف مع الأولياء", "Partager les relevés avec les parents")
    a("مشاركة مع ولي الأمر", "Partager avec le parent")
    a("أُرسل", "Envoyé")
    a("لم يُرسل", "Non envoyé")
    a("بقي", "Restants")
    a("بلا واتساب", "Sans WhatsApp")
    a("المجموع", "Total")
    a("لم يُرسل بعد", "Pas encore envoyé")
    a("تم الإرسال", "Envoyé")
    a("معتمد", "Choisi")
    a("غير معتمد", "Non choisi")
    a("رقم غير صالح", "Numéro invalide")
    a("ليس عليه واتساب", "Pas sur WhatsApp")
    a("الرقم ليس عليه واتساب", "Ce numéro n'est pas sur WhatsApp")
    a("لا واتساب عند هذا الوكيل", "Pas de WhatsApp pour ce tuteur")
    a("لا يوجد رقم للوكيل", "Aucun numéro de tuteur")
    a("رقم الوكيل غير صالح", "Numéro du tuteur invalide")
    a("الرقم ليس عليه واتساب", "Ce numéro n'est pas sur WhatsApp")
    a("اكتب رقم الوكيل صحيحًا أولًا (8 أرقام)", "Saisissez d'abord un numéro valide (8 chiffres)")
    a("رقم الوكيل غير صالح، عدّله من زر التعديل", "Numéro du tuteur invalide, modifiez-le avec le bouton Modifier")
    a("هل أُرسل كشف «{0}» إلى وليّه؟", "Le relevé de « {0} » a-t-il été envoyé à son tuteur ?")
    a("إن ظهرت لك في واتساب رسالة تدعو الرقم إلى استعمال واتساب فهذا يعني أن الرقم ليس عليه واتساب.", "Si WhatsApp vous propose d'inviter ce numéro à utiliser WhatsApp, cela signifie que ce numéro n'est pas sur WhatsApp.")
    a("إرسال الكشف التالي: {0}", "Envoyer le relevé suivant : {0}")
    a("وصلت الكشوف إلى جميع الأولياء ✓", "Les relevés ont été envoyés à tous les tuteurs ✓")
    a("أُرسلت كل الكشوف الممكنة. بقي {0} تلميذ بلا واتساب للوكيل (راجع القائمة).", "Tous les relevés possibles ont été envoyés. {0} élève(s) sans WhatsApp de tuteur (voir la liste).")
    a("في كل محادثة تُفتح اضغط زر الإرسال في واتساب ثم ارجع إلى هنا لتأكيد الإرسال.", "Dans chaque conversation ouverte, appuyez sur Envoyer dans WhatsApp puis revenez ici pour confirmer l'envoi.")
    a("أُرسل كشف هذا التلميذ إلى وليّه ✓", "Le relevé de cet élève a été envoyé à son tuteur ✓")
    a("تعذّر تجهيز الكشف", "Impossible de préparer le relevé")
}
