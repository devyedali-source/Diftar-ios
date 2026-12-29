package com.example.ui.utils

/** ترجمات فرنسية (الجزء PI): استلام كشوف الأقسام من المعلمين (واجهة المدير). */
internal fun frPartPI(m: MutableMap<String, String>) {
    fun a(k: String, v: String) { if (!m.containsKey(k)) m[k] = v }
    a("📥 كشوف الأقسام المستلمة من المعلمين", "📥 Relevés reçus des enseignants")
    a("يرسل المعلم ملف كشوف قسمه عبر واتساب، فتستلمه هنا بلا تفعيل. تفتح الكشوف وتضع عليها طابعك وتوقيعك وترسلها للأولياء. لا يمكنك تغيير معلومات القسم ولا الدرجات، وإنما القرار والملاحظات فقط.",
      "L'enseignant envoie le fichier de relevés de sa classe par WhatsApp ; vous le recevez ici sans activation. Ouvrez les relevés, apposez votre cachet et votre signature, puis envoyez-les aux parents. Vous ne pouvez modifier ni les informations de la classe ni les notes, seulement la décision et les appréciations.")
    a("📂 استلام ملف كشوف من معلم", "📂 Recevoir un fichier de relevés")
    a("لم تستلم أي قسم بعد.", "Aucune classe reçue pour le moment.")
    a("تعذّرت قراءة الملف", "Lecture du fichier impossible")
    a("هذا الملف ليس ملف كشوف صالحًا", "Ce fichier n'est pas un fichier de relevés valide")
    a("تم تحديث القسم: ", "Classe mise à jour : ")
    a("تم استلام القسم: ", "Classe reçue : ")
    a("المعلم: ", "Enseignant : ")
    a("التلاميذ: ", "Élèves : ")
    a("فتح الكشوف", "Ouvrir les relevés")
    a("حذف", "Supprimer")
    a("إعدادات التنقيط عند المعلم تختلف عن إعداداتك", "Les réglages de notation de l'enseignant diffèrent des vôtres")
    a("حتى تطابق الكشوف عندك كشوف المعلم تمامًا (سلم التنقيط وحدود الملاحظات والقرار)، يلزم أن تكون هذه الإعدادات مثل إعداداته. إن كنت تعمل أيضًا على أقسامك الخاصة فسيتغير لها هذا الإعداد.",
      "Pour que vos relevés soient identiques à ceux de l'enseignant (barème, seuils des appréciations et décision), ces réglages doivent être les mêmes. Si vous travaillez aussi sur vos propres classes, ce réglage changera pour elles.")
    a("استعمال إعدادات المعلم", "Utiliser les réglages de l'enseignant")
    a("لاحقًا", "Plus tard")
    a("تم ضبط إعداداتك على إعدادات المعلم", "Vos réglages ont été alignés sur ceux de l'enseignant")
    a("حذف القسم المستلَم؟", "Supprimer la classe reçue ?")
    a("يُحذف القسم المستلَم من جهازك فقط، ولا يتأثر قسم المعلم.", "La classe reçue est supprimée de votre appareil seulement ; celle de l'enseignant n'est pas affectée.")
    a("إلغاء", "Annuler")
    a("الفصل النهائي", "Trimestre final")
    a("📤 إرسال كشوف القسم إلى المدير", "📤 Envoyer les relevés de la classe au directeur")
    a("تعذّر تجهيز ملف الكشوف", "Impossible de préparer le fichier de relevés")
}
