package com.example.ui.utils

import kotlinx.coroutines.IO
import com.example.compat.*

/** ترجمات فرنسية إضافية للواجهات (الجزء CIC). */
internal fun frPartCIC(m: MutableMap<String, String>) {
    m["ستُحفظ البيانات الجديدة فوراً. يمكنك تصحيحها مباشرة مرة أخرى ما دام القسم غير مفعّل، وبعد التفعيل يحتاج أي تصحيح موافقة المدير."] = "Les nouvelles données seront enregistrées immédiatement. Vous pouvez les corriger directement à nouveau tant que la classe n'est pas activée ; après l'activation, toute correction nécessite l'accord du directeur.\n\n"
    m["المدرسة: {0} الولاية: {1} المقاطعة: {2}"] = "École : {0}\nWilaya : {1}\nCirconscription : {2}"
    m["يمكنك تصحيح بيانات هذا القسم مباشرة ما دام غير مفعّل. بعد التفعيل يحتاج أي تصحيح إلى موافقة المدير."] = "Vous pouvez corriger directement les données de cette classe tant qu'elle n'est pas activée. Après l'activation, toute correction nécessite l'accord du directeur."
    m["هذا القسم مفعّل (مدفوع)، لذلك يحتاج أي تصحيح إلى موافقة المدير. اكتب البيانات الصحيحة وسبب التصحيح ثم أرسل الطلب."] = "Cette classe est activée (payée), donc toute correction nécessite l'accord du directeur. Écrivez les données exactes et le motif de la correction puis envoyez la demande."
    m["استعملت التصحيح المباشر لهذا القسم من قبل، لذلك يحتاج التصحيح الآن إلى موافقة المدير. اكتب البيانات الصحيحة وسبب التصحيح ثم أرسل الطلب."] = "Vous avez déjà utilisé la correction directe pour cette classe, donc la correction nécessite maintenant l'accord du directeur. Écrivez les données exactes et le motif de la correction puis envoyez la demande."
    m["لديك طلب قيد المراجعة (المدرسة المطلوبة: {0}). إرسال طلب جديد سيستبدله."] = "⏳ Vous avez une demande en cours d'examen (école demandée : {0}). Envoyer une nouvelle demande la remplacera."
    m["حفظ التصحيح"] = "Enregistrer la correction"
    m["إرسال الطلب للمدير"] = "Envoyer la demande au directeur 📨"
    m["• اسم المدرسة: القديم: {0} الجديد: {1}"] = "• Nom de l'école :\n   Ancien : {0}\n   Nouveau : {1}\n"
    m["}} الجديدة: {0}"] = " }}\n   Nouvelle : {0}\n"
    m["السلام عليكم،"] = "Bonjour,\n"
    m["السنة الدراسية: \\u2066{0}\\u2069"] = "Année scolaire : ⁦{0}⁩\n"
    m["أطلب تصحيح بيانات هذا القسم:"] = "Je demande la correction des données de cette classe :\n\n"
    m["تم حفظ الطلب، لكن تعذّر فتح الواتساب. سيراه المدير في لوحته."] = "La demande a été enregistrée mais WhatsApp n'a pas pu être ouvert. Le directeur la verra dans son tableau de bord."
    m["تصحيح مباشر"] = "Correction directe"
    m["طلب تمت الموافقة عليه"] = "Demande approuvée"
    m["طلب مرفوض"] = "Demande refusée"
    m["تغيير"] = "Modification"
    m["{0} • {1}: «{2}» إلى «{3}»"] = "{0} • {1} : « {2} » vers « {3} »"
    m["تم تحديث الطلبات"] = "Demandes actualisées 🔄"
    m["قسم رقم {0}"] = "Classe n° {0}"
    m["القسم مدفوع"] = "💰 Classe payée"
    m["غير مدفوع"] = "🆓 Non payée"
    m["إخفاء سجل التغييرات"] = "Masquer l'historique des modifications ▲"
    m["عرض سجل التغييرات ({0})"] = "Afficher l'historique des modifications ({0}) ▼"
    m["رابط الطلب غير صالح."] = "Lien de demande invalide."
    m["تعذّر تحميل الطلب."] = "Impossible de charger la demande."
}
