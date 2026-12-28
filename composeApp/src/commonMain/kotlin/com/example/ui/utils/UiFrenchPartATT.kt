package com.example.ui.utils

import kotlinx.coroutines.IO
import com.example.compat.*

/** ترجمات فرنسية إضافية للواجهات (الجزء ATT). */
internal fun frPartATT(m: MutableMap<String, String>) {
    m["الاثنين"] = "Lundi"
    m["يناير"] = "Janvier"
    m["فبراير"] = "Février"
    m["مارس"] = "Mars"
    m["أبريل"] = "Avril"
    m["ماي"] = "Mai"
    m["يونيو"] = "Juin"
    m["يوليو"] = "Juillet"
    m["أغسطس"] = "Août"
    m["سبتمبر"] = "Septembre"
    m["أكتوبر"] = "Octobre"
    m["نوفمبر"] = "Novembre"
    m["ديسمبر"] = "Décembre"
    m["سجل النداء"] = "Registre d'appel"
    m["غياب الصباح: {0} | غياب المساء: {1}"] = "Absences du matin : {0}  |  Absences du soir : {1}"
    m["التاريخ غير صالح."] = "Date invalide."
    m["السبت والأحد لا يدخلان في سجل الغياب."] = "Le samedi et le dimanche ne comptent pas dans le registre d'absences."
    m["هذا اليوم ({0}) ليس من أيام التدريس التي حددتها."] = "Ce jour ({0}) ne fait pas partie des jours d'enseignement que vous avez définis."
    m["صباحاً ومساءً"] = "Matin et soir"
    m["الشهر منتهٍ — اضغط لإعادة فتحه"] = "✔ Mois terminé — appuyez pour le rouvrir"
    m["تسجيل انتهاء الشهر (لتظهر الإحصائيات)"] = "Enregistrer la fin du mois (pour afficher les statistiques)"
    m["الحضور المتوقع"] = "Présence attendue"
    m["غياب الشهر"] = "Absences du mois"
    m["الحضور الفعلي"] = "Présence effective"
}
