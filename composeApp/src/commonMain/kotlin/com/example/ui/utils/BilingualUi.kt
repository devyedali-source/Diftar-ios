package com.example.ui.utils

import com.example.compat.*
import kotlinx.coroutines.IO
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

/**
 * واجهة ثنائية اللغة: العربية هي الأساس، والفرنسية تحتها بحجم أصغر (لمعلمي الفرنسية غير الناطقين بالعربية).
 * القاعدة: لا تُترجم الأرقام ولا الأسماء ولا البيانات، فقط عبارات الواجهة.
 */
/** true داخل التخطيط السنوي والتحاضير والامتحانات والسبورة: المحتوى بلغة مادته فقط، لا علاقة له بلغة التطبيق. */
val LocalKeepContent = androidx.compose.runtime.compositionLocalOf { false }

object BiFr {
    /** زر «Traduire»: إذا كان مفعّلاً تظهر الفرنسية تحت العربية في الواجهات والكشوف، وإلا تبقى كما كانت. */
    var enabled by mutableStateOf(false)

    private val emojiRegex = Regex("[\\u2190-\\u2BFF\\uFE0F\\u200D]|[\\uD83C-\\uD83E][\\uDC00-\\uDFFF]")

    private fun norm(s: String): String =
        s.replace(emojiRegex, "").replace(Regex("\\s+"), " ").trim()

    private val extra: Map<String, String> = mapOf(
        "دفتر التحضير: اختر اللغة" to "Cahier de préparation : choisir la langue",
        "دفتر الدوران: اختر اللغة" to "Cahier de roulement : choisir la langue",
        "دفتر دوران عربي" to "Cahier de roulement arabe",
        "دفتر دوران فرنسي" to "Cahier de roulement français",
        "دفتر الدوران (عربي)" to "Cahier de roulement (arabe)",
        "دفتر الدوران (فرنسي)" to "Cahier de roulement (français)",
        "دفتر الدوران (100 صفحة)" to "Cahier de roulement (100 pages)",
        "إضافة غلاف بمعلوماتي لدفتر الدوران" to "Ajouter une couverture avec mes informations",
        "دفتر تحضير عربي" to "Cahier de préparation arabe",
        "دفتر تحضير فرنسي" to "Cahier de préparation français",
        "دفتر التحضير (عربي)" to "Cahier de préparation (arabe)",
        "دفتر التحضير (فرنسي)" to "Cahier de préparation (français)",
        "سحب الدفتر 📥" to "Télécharger le cahier 📥",
        "رجوع" to "Retour",
        "قفل الأمان" to "Verrouillage de sécurité",
        "بوابة الحماية والأمان 🔒" to "Portail de protection et de sécurité 🔒",
        "تطبيق المعلم المساعد محمّي لمنع الوصول غير المصرح به لبيانات التلاميذ ودرجاتهم" to "L'application est protégée contre l'accès non autorisé aux données et aux notes des élèves",
        "إعادة المحاولة / تأكيد الهوية 🔑" to "Réessayer / Confirmer l'identité 🔑",
        "إغلاق التطبيق ❌" to "Fermer l'application ❌",
        "التحقق من الهوية 🔒" to "Vérification d'identité 🔒",
        "تحديث جديد" to "Nouvelle mise à jour",
        "يتوفر إصدار جديد" to "Nouvelle version disponible",
        "يتوفر إصدار جديد من تطبيق دفتر المعلم. ننصح بالتحديث للحصول على أحدث التحسينات والإصلاحات." to "Une nouvelle version de l'application est disponible. Nous conseillons de la mettre à jour pour profiter des dernières améliorations.",
        "لاحقًا" to "Plus tard",
        "تحديث الآن" to "Mettre à jour",
        "تم تنزيل التحديث الجديد." to "La mise à jour a été téléchargée.",
        "جاهز للتثبيت لتطبيق أحدث الميزات والإصلاحات" to "Prêt à installer pour appliquer les dernières fonctions",
        "تثبيت الآن" to "Installer",
        "إنشاء وتخصيص ختم وطابع المدرسة 🖋️" to "Créer et personnaliser le cachet de l'école 🖋️",
        "👨‍🏫 ختم المعلم" to "Cachet de l'enseignant",
        "👔 ختم المدير" to "Cachet du directeur",
        "إظهار الطابع في كشوف الدرجات والنتائج التفصيلية ✔️" to "Afficher le cachet sur les relevés de notes ✔️",
        "تعديل بيانات الطابع ✏️" to "Modifier les données du cachet ✏️",
        "مسح الطابع" to "Effacer le cachet",
        "حفظ واعتماد الطابع 💾" to "Enregistrer et valider le cachet 💾",
        "إلغاء" to "Annuler",
        "صورة الطابع الرسمية المعتمدة في كشوف الدرجات:" to "Image officielle du cachet sur les relevés :",
        "الطابع مفعل ويظهر تلقائياً أسفل توقيع المعلم في الكشوف." to "Le cachet est activé et s'affiche sous la signature de l'enseignant.",
        "الطابع مفعل ويظهر تلقائياً أسفل توقيع المدير في الكشوف." to "Le cachet est activé et s'affiche sous la signature du directeur.",
        "الطابع مخفي حالياً من الكشوف المطبوعة." to "Le cachet est actuellement masqué des relevés imprimés.",
        "معاينة حية لطابع المعلم (كما يظهر على كشوف الدرجات):" to "Aperçu du cachet de l'enseignant (tel qu'il apparaît sur les relevés) :",
        "معاينة حية لطابع المدير (كما يظهر على كشوف الدرجات):" to "Aperçu du cachet du directeur (tel qu'il apparaît sur les relevés) :",
        "يظهر أسفل توقيع المعلم في كافة الكشوف المطبوعة والنتائج التفصيلية." to "S'affiche sous la signature de l'enseignant sur tous les relevés imprimés.",
        "يظهر أسفل توقيع المدير في كافة الكشوف المطبوعة والنتائج التفصيلية." to "S'affiche sous la signature du directeur sur tous les relevés imprimés.",
        "مثال: سيدى سالم" to "Ex : Sidi Salem",
        "مثال: عبد الله أحمد" to "Ex : Abdallah Ahmed",
        "مدارس {0} ({1})" to "Écoles de {0} ({1})",
        "كفاية {0}" to "Compétence {0}",
        "الكفاية • {0} / {1}" to "Compétence • {0} / {1}",
        "{0} أوقية" to "{0} MRU",
        "المبلغ: {0} أوقية" to "Montant : {0} MRU",
        "− {0} أوقية" to "− {0} MRU",
        "المحفظة: {0}" to "Portefeuille : {0}",
        "عدد الأقسام: {0}" to "Nombre de classes : {0}",
        "المدة: {0} يومًا من لحظة التفعيل" to "Durée : {0} jours à partir de l'activation",
        "الخدمة: {0}" to "Service : {0}",
        "أقسام مجانية: {0}" to "Classes gratuites : {0}",
        "بريدك: {0}" to "Votre e-mail : {0}",
        "غياب الصباح: {0}" to "Absents le matin : {0}",
        "غياب المساء: {0}" to "Absents l'après-midi : {0}",
        "اختر التلاميذ ({0})" to "Choisir les élèves ({0})",
        "العدد: {0}" to "Nombre : {0}",
        "غير موزّعين: {0}" to "Non répartis : {0}",
        "نقل: {0}" to "Déplacer : {0}",
        "الأولاد: {0} البنات: {1}" to "Garçons : {0}  Filles : {1}",
        "بدون تاريخ ميلاد: {0}" to "Sans date de naissance : {0}",
        "أصغر سن: {0} سنة" to "Plus jeune : {0} ans",
        "أكبر سن: {0} سنة" to "Plus âgé : {0} ans",
        "{0} أقسام دراسية مسجلة" to "{0} classes enregistrées",
        "العام الدراسي: {0}" to "Année scolaire : {0}",
        "السنة الدراسية: {0}" to "Année scolaire : {0}",
        "إصدار التطبيق: {0}" to "Version de l'application : {0}",
        "وُجد {0} تلميذاً — المحدد للحفظ: {1}. راجع الأسماء وعدّلها إن لزم، وحدّد الجنس لكل تلميذ." to "{0} élèves trouvés — sélectionnés pour l'enregistrement : {1}. Vérifiez et modifiez les noms si besoin, et indiquez le sexe de chaque élève.",
        "الحالي: {0}" to "Actuel : {0}",
        "المدرسة بالعربية: {0}" to "École en arabe : {0}",
        "توقيت الفترة المسائية: {0} ← {1}" to "Horaire de l'après-midi : {0} → {1}",
        "هل أنت متأكد تماماً من حذف القسم ({0}) وجميع تلاميذه ودرجاتهم نهائياً؟" to "Êtes-vous absolument sûr de supprimer définitivement la classe ({0}) avec tous ses élèves et leurs notes ?",
        "السبب: {0}" to "Motif : {0}",
        "المدرسة الحالية: {0}" to "École actuelle : {0}",
        "المدرسة المطلوبة: {0}" to "École demandée : {0}",
        "المعلم: {0}" to "Enseignant : {0}",
        "تاريخ الطلب: {0}" to "Date de la demande : {0}",
        "تصحيحات مباشرة سابقة: {0}" to "Corrections directes précédentes : {0}",
        "ابحث عن مدرستك" to "Cherchez votre école",
        "اختيار من قائمة المدارس" to "Choisir dans la liste des écoles",
        "قائمة المدارس غير متوفرة لهذه المقاطعة" to "Liste des écoles indisponible pour cette moughataa",
        "لا توجد نتيجة. ارجع واختر «مدرستي غير موجودة»." to "Aucun résultat. Revenez et choisissez « Mon école n'existe pas ».",
        "مدرستي غير موجودة؟ اكتب الاسم" to "Mon école n'existe pas ? Écrivez son nom",
        "الأسماء الموجودة في القسم أصلًا لا تُسجَّل مرتين." to "Les noms déjà présents dans la classe ne sont pas enregistrés deux fois.",
        "لا توجد أقسام عندك. أنشئ القسم أولًا ثم أعد الرفع." to "Vous n'avez aucune classe. Créez d'abord la classe puis réimportez.",
        "الجاري" to "En cours",
        "تم الإنجاز" to "Terminé",
        "لا توجد دروس مقررة في هذا المجال." to "Aucune leçon prévue dans ce domaine.",
        "لا توجد عناوين مفضلة بعد. اضغط على النجمة ⭐ بجانب أي عنوان لإضافته." to "Aucun titre favori pour l'instant. Touchez l'étoile ⭐ à côté d'un titre pour l'ajouter.",
        "لا توجد كفايات لهذا المجال." to "Aucune compétence pour ce domaine.",
        "لا توجد مجالات مقررة لهذه المادة في هذا الفصل." to "Aucun domaine prévu pour cette matière ce trimestre.",
        "لا توجد مواد مقررة في هذا الفصل." to "Aucune matière prévue ce trimestre.",
        "مفتشية التعليم الأساسي" to "Inspection de l'enseignement fondamental",
        "هذا الفصل غير مفعّل." to "Ce trimestre n'est pas activé.",
        "تنتهي كفاية: أجرِ تقويمًا" to "Une compétence se termine : faites une évaluation",
        "محطة: اقتراحات الإدماج والتقويم والعلاج" to "Station : propositions d'intégration, d'évaluation et de remédiation",
        "بعد الإرسال سيُفتح الواتساب لتنبيه المدير بالطلب." to "Après l'envoi, WhatsApp s'ouvrira pour avertir le directeur de la demande.",
        "تأكيد التصحيح" to "Confirmer la correction",
        "تصحيح بيانات القسم" to "Corriger les données de la classe",
        "راجع المدرسة القديمة والجديدة والسبب، ثم وافق أو ارفض." to "Vérifiez l'ancienne et la nouvelle école et le motif, puis acceptez ou refusez.",
        "رفض" to "Refuser",
        "رفض الطلب" to "Refuser la demande",
        "سبب التصحيح" to "Motif de la correction",
        "سيصل المعلم إشعار بالرفض. يمكنك كتابة ملاحظة له (اختياري)." to "L'enseignant sera averti du refus. Vous pouvez lui écrire une note (facultatif).",
        "طلب تصحيح بيانات قسم" to "Demande de correction des données d'une classe",
        "طلبات تصحيح بيانات الأقسام" to "Demandes de correction des données des classes",
        "لا توجد طلبات تصحيح معلّقة" to "Aucune demande de correction en attente",
        "مثال: كتبت اسم المدرسة بشكل خاطئ" to "Exemple : j'ai mal écrit le nom de l'école",
        "ملاحظة للمعلم" to "Note pour l'enseignant",
        "ملاحظة للمعلم (اختياري)" to "Note pour l'enseignant (facultatif)",
        "موافقة" to "Approuver",
        "نعم، احفظ" to "Oui, enregistrer",
        "الدليل المالي" to "Guide financier",
        "بصمة أو رمز قفل الهاتف" to "Empreinte ou code de verrouillage du téléphone",
        "بوابة الحماية والأمان" to "Portail de protection et de sécurité",
        "ملاحظة: يلزم أن يكون في هاتفك قفل شاشة (بصمة أو رمز) من إعدادات الهاتف." to "Remarque : votre téléphone doit avoir un verrouillage d'écran (empreinte ou code) dans ses paramètres.",
        "حماية شاشة التطبيق" to "Protection de l'écran de l'application",
        "بعد التسجيل في الدورة لا تحتاج إلى انترنت: يمكنك المذاكرة والتدرّب بدونه، حتى في البوادي والأرياف." to "Après l'inscription au cours, vous n'avez plus besoin d'internet : vous pouvez réviser et vous entraîner hors ligne, même en brousse.",
        "+ طلب تفعيل جديد" to "+ Nouvelle demande d'activation",
        "افتح صفحة النتائج واختر الفصل وأنت متصل بالإنترنت حتى يختفي القفل." to "Ouvrez la page des résultats et choisissez le trimestre en étant connecté à internet pour faire disparaître le verrou.",
        "سيتحقق موظف التفعيل من الدفع ثم يفعّل الخدمة." to "L'agent d'activation vérifiera le paiement puis activera le service.",
        "لا توجد طلبات بعد.\nاضغط «طلب تفعيل جديد» لتفعيل فصول أقسامك دفعة واحدة." to "Aucune demande pour l'instant.\nTouchez « Nouvelle demande d'activation » pour activer les trimestres de vos classes en une fois.",
        "أكبر سن / أصغر سن: غير متوفر" to "Plus âgé / plus jeune : non disponible",
        "الأشهر تُحسب من تاريخ التفعيل المسجَّل ابتداءً من هذه النسخة؛ ما فُعِّل قبلها يُقسَّم بين أكتوبر ونوفمبر." to "Les mois sont calculés à partir de la date d'activation enregistrée depuis cette version ; ce qui a été activé avant est réparti entre octobre et novembre.",
        "المبلغ = مجموع تفعيلات الولاية (ولاية كوركول مجانية: يظهر عدد تفعيلاتها فقط ولا تدخل في المجموع)" to "Montant = total des activations de la wilaya (Gorgol est gratuite : seul le nombre d'activations s'affiche, sans entrer dans le total)",
        "موقع كتبي (المعهد التربوي الوطني)" to "Site Kutubi (Institut pédagogique national)",
        "مزامنة الآن" to "Synchroniser maintenant",
        "التواصل مع المطور (لإضافة مزايا أو أي خدمات تخدم المعلم)\nأو إبداء أي ملاحظات لعرضها على فريق إدارة التطبيق" to "Contacter le développeur (pour ajouter des fonctions ou services utiles à l'enseignant)\nou donner vos remarques à l'équipe de l'application",
        "اختر التلاميذ" to "Choisir les élèves",
        "اختر ما تريد تغيير تصميمه. التصميم يغيّر الزخرفة فقط ولا يغيّر أي معلومة. «الوضع الأصلي» هو التلقائي ويمكن الرجوع إليه في أي وقت." to "Choisissez ce dont vous voulez changer le design. Le design ne change que la décoration, jamais l'information. « Mode d'origine » est le mode automatique, auquel vous pouvez revenir à tout moment.",
        "اختر السؤال الذي يشغلك:" to "Choisissez la question qui vous préoccupe :",
        "فهمت" to "Compris",
        "الأسئلة" to "Questions",
        "مرّر للأسفل لرؤية المزيد" to "Faites défiler vers le bas pour voir plus",
        "سحب جميع الأشهر (PDF)" to "Télécharger tous les mois (PDF)",
        "سحب دفتر فارغ (60 سطراً)" to "Télécharger un cahier vide (60 lignes)",
        "اختر أقسامك والفصل، ثم اضغط الزر الأخضر: يُنشأ طلب واحد لكل الأقسام ويفتح واتساب برسالة جاهزة فيها رابط التفعيل، فأرسلها إلى موظف التفعيل." to "Choisissez vos classes et le trimestre, puis touchez le bouton vert : une seule demande est créée pour toutes les classes et WhatsApp s'ouvre avec un message prêt contenant le lien d'activation ; envoyez-le à l'agent d'activation.",
        "المبلغ المطلوب" to "Montant demandé",
        "تحديد الكل / إلغاء التحديد" to "Tout sélectionner / Tout désélectionner",
        "تم إرسال طلبك" to "Votre demande a été envoyée",
        "رقم المعاملة (أرقام فقط بلا مسافات، حتى 21 رقمًا)" to "Numéro de transaction (chiffres seulement, sans espaces, jusqu'à 21 chiffres)",
        "رقم هاتفك الذي حوّلت منه (8 أرقام)" to "Votre numéro de téléphone d'où vous avez transféré (8 chiffres)",
        "عرض صفحة التفعيل" to "Afficher la page d'activation",
        "قيد الانتظار" to "En attente",
        "كل أقسامك وفصولها مفعّلة أو قيد الانتظار" to "Toutes vos classes et trimestres sont activés ou en attente",
        "لا توجد أقسام جاهزة للتفعيل. تأكد من اتصالك بالإنترنت ومن وصول أقسامك إلى الخادم." to "Aucune classe prête à activer. Vérifiez votre connexion internet et que vos classes ont atteint le serveur.",
        "لقطة شاشة رسالة التحويل:" to "Capture d'écran du message de transfert :",
        "مفعّل" to "Activé",
        "نسخ" to "Copier",
        "يرجى ملء المعلومات بشكل صحيح حتى تكون هذه الاستمارة دليلًا بين الإدارة وموظف التفعيل." to "Veuillez remplir correctement les informations afin que ce formulaire serve de preuve entre l'administration et l'agent d'activation.",
        "هذه الاستمارة تحتاج إلى إنترنت لإرسالها." to "Ce formulaire nécessite internet pour être envoyé.",
        "المعلمون والعاملون" to "Enseignants et personnel",
        "المراسلات والمنشورات" to "Correspondance et circulaires",
        "المدرسة والقسم" to "École et classe",
        "سجل قيد الأشخاص" to "Cahier matricule du personnel",
        "ملف العاملين في المدرسة: تسجّل فيه بيانات كل معلم وإداري (الاسم، الدليل، الوظيفة، الرتبة، الدرجة) وتاريخ وصوله إلى المدرسة وذهابه عنها." to "Dossier du personnel de l'école : on y note les données de chaque enseignant et administratif (nom, matricule, fonction, grade, échelon) ainsi que sa date d'arrivée à l'école et de départ.",
        "تسجّل فيه حضور المعلمين كل يوم: ساعة البدء وساعة المغادرة والتوقيع. تكتب أسماء المعلمين مرة واحدة ثم يُسحب الدفتر (60 صفحة)." to "On y note chaque jour la présence des enseignants : heure d'arrivée, heure de départ et signature. Écrivez les noms une seule fois, puis téléchargez le cahier (60 pages).",
        "سجل الاستدعاء لجلسات المعلمين" to "Registre des convocations aux réunions",
        "يثبت أنك استدعيت كل معلم إلى اجتماع محدد وفي أي موعد وبأي موضوع، وتوقيع المعلم يثبت أنه استلم الاستدعاء." to "Prouve que vous avez convoqué chaque enseignant à une réunion précise (date et objet) ; sa signature prouve qu'il a reçu la convocation.",
        "سجل تقرير العلامات الإدارية للمعلمين" to "Registre des notes administratives des maîtres",
        "تدوّن فيه علامة المدير الإدارية لكل معلم من 20 مع ملاحظاتك وتوقيع المعلم، ويُرجع إليه عند التقييم." to "On y note la note administrative du directeur pour chaque enseignant sur 20, avec vos observations et la signature de l'enseignant ; on s'y réfère lors de l'évaluation.",
        "دفتر محاضر اجتماع المعلمين" to "Cahier des procès-verbaux des réunions des maîtres",
        "تكتب فيه محضر كل اجتماع: الحاضرون والغائبون وجدول الأعمال والمشاكل والقرارات المتخذة، مع توقيع سكرتير الجلسة والمدير." to "Vous y rédigez le procès-verbal de chaque réunion : présents, absents, ordre du jour, problèmes et décisions prises, avec la signature du secrétaire de séance et du directeur.",
        "سجل المراسلات" to "Registre de correspondance",
        "يجمع مراسلات المدرسة الرسمية مع الجهات الأخرى (المفتشية، الإدارة الجهوية، أولياء الأمور…) حسب التاريخ والموضوع." to "Rassemble la correspondance officielle de l'école avec les autres organismes (inspection, direction régionale, parents…) par date et objet.",
        "سجل الصادرات" to "Registre du courrier départ",
        "تسجّل فيه كل رسالة أو وثيقة تخرج من المدرسة: إلى من أُرسلت ومتى وفي أي موضوع. يثبت أن المدرسة أرسلتها." to "On y note chaque lettre ou document qui sort de l'école : à qui, quand et sur quel sujet. Prouve que l'école l'a envoyé.",
        "سجل الواردات" to "Registre du courrier arrivée",
        "تسجّل فيه كل رسالة أو وثيقة تصل إلى المدرسة: من أرسلها ومتى وصلت وما الإجراء المتخذ بشأنها." to "On y note chaque lettre ou document reçu par l'école : l'expéditeur, la date d'arrivée et la suite donnée.",
        "سجل المنشورات والتعليمات" to "Registre des circulaires et instructions",
        "يحفظ المنشورات والتعليمات الرسمية الواردة من الجهات العليا مع مصدرها ورقمها وتاريخها، ليرجع إليها المدير والمعلمون." to "Conserve les circulaires et instructions officielles des autorités supérieures, avec leur source, numéro et date, pour que le directeur et les enseignants s'y réfèrent.",
        "سجل التعاون مع الشركاء" to "Registre de coopération avec les partenaires",
        "يدوّن أنشطة التعاون بين المدرسة وجهات خارجية (جمعية آباء، منظمة، مؤسسة…): من الشريك وما نوع التعاون وما النتائج." to "Consigne les activités de coopération entre l'école et des partenaires extérieurs (association de parents, organisation, institution…) : le partenaire, le type de coopération et les résultats.",
        "دفتر أثاث القسم" to "Cahier d'inventaire de la classe",
        "جرد أثاث القسم: اسم كل قطعة ووضعيتها (جيدة/متوسطة/رديئة) وعددها وتاريخ وصولها." to "Inventaire du mobilier de la classe : nom de chaque pièce, son état (bon/moyen/mauvais), son nombre et sa date d'arrivée.",
        "دفتر زيارات المدرسة" to "Cahier des visites de l'école",
        "يسجّل فيه كل زائر للمدرسة (مفتش، مسؤول، ولي أمر…): تاريخ الزيارة واسمه ووظيفته وهدفه وملاحظاته وتوقيعه." to "On y note chaque visiteur de l'école (inspecteur, responsable, parent…) : date de la visite, nom, fonction, objet, observations et signature.",
        "سجل التأخير داخل القسم" to "Registre des retards",
        "يدوّن من تأخر عن الدخول إلى القسم: من هو وفي أي ساعة وصل وما السبب وما الإجراء المتخذ." to "Consigne qui est arrivé en retard en classe : son identité, l'heure d'arrivée, le motif et la mesure prise.",
        "سجل العمل التربوي" to "Registre du travail pédagogique",
        "صفحة متابعة تبيّن حال المدرسة تربويًا: التجهيزات الموجودة وما يطبقه المعلمون (التخطيط، التمارين، التقييمات، الامتحانات) ونتائج التلاميذ، مع الإجراءات المقترحة وتوقيع المدير والمفتش." to "Page de suivi montrant la situation pédagogique de l'école : équipements existants, pratiques des enseignants (planification, exercices, évaluations, examens) et résultats des élèves, avec les mesures proposées et la signature du directeur et de l'inspecteur.",
        "إضافة معلم" to "Ajouter un enseignant",
        "اسم المعلم" to "Nom de l'enseignant",
        "اكتب اسم كل معلم في سطر مستقل. ستُحفظ الأسماء لهذه المدرسة." to "Écrivez le nom de chaque enseignant sur une ligne. Les noms seront enregistrés pour cette école.",
        "اسم المدرسة بالفرنسية (صحّحه إن كان النقل غير صحيح):" to "Nom de l'école en français (corrigez-le s'il est incorrect) :",
        "اسم المدرسة بالفرنسية (غير موجود في قاموس، صحّحه إن كان النقل غير صحيح):" to "Nom de l'école en français (absent du dictionnaire, corrigez-le s'il est incorrect) :",
        "الوثيقة مزدوجة (عربي + فرنسي)" to "Document bilingue (arabe + français)",
        "سحب الوثيقة" to "Télécharger le document",
        "تفعيل جماعي" to "Activation groupée",
        "التفعيل" to "Activation",
        "دفاتر المعلم" to "Cahiers de l'enseignant",
        "دفتر التحضير (100 صفحة)" to "Cahier de préparation (100 pages)",
        "إضافة غلاف بمعلوماتي لدفتر التحضير" to "Ajouter une couverture avec mes informations",
        "إضافة الطابع (ختم المعلم) تحت توقيع المعلم في كل الصفحات" to "Ajouter le cachet de l'enseignant sous sa signature sur toutes les pages",
        "كل دفتر يُسحب فارغًا وبغلاف جاهز، لتطبعه وتملأ بياناته بخط اليد." to "Chaque cahier est téléchargé vide, avec une couverture prête, à imprimer et à remplir à la main.",
        "يوجد المزيد من الدفاتر في الأسفل" to "Plus de cahiers en bas",
        "وثائق المدير" to "Documents du directeur",
        "دفتر غياب المعلمين" to "Cahier de présence des maîtres",
        "إنشاء الدفتر" to "Créer le cahier",
        "سحب الدفتر" to "Télécharger le cahier",
        "نموذج توضيحي" to "Aperçu",
        "موافق" to "D'accord",
        "لا" to "Non",
        "إحصائيات التلاميذ" to "Statistiques des élèves",
        "المجموع العام" to "Total général",
        "مداخيل كل شهر" to "Revenus de chaque mois",
        "تنبيه قبل المزامنة" to "Avertissement avant la synchronisation",
        "متابعة المزامنة" to "Continuer la synchronisation",
        "تأكيد أخير" to "Dernière confirmation",
        "إذا كنت لا تفهم واجهة العربية اضغط للترجمة" to "Si vous ne comprenez pas l'interface arabe, touchez pour traduire",
        "أريد التحكم في المجموعات بنفسي" to "Je veux gérer les groupes moi-même",
        "أنشئ مجموعاتك وأضف التلاميذ إلى كل مجموعة. التلميذ غير المضاف لا يظهر في اللائحة." to "Créez vos groupes et ajoutez les élèves à chacun. Un élève non ajouté n'apparaît pas dans la liste.",
        "إخراج" to "Retirer",
        "إضافة" to "Ajouter",
        "إلغاء المجموعة" to "Supprimer le groupe",
        "إلغاء المجموعة؟" to "Supprimer le groupe ?",
        "اختر المجموعة التي تريد نقله إليها:" to "Choisissez le groupe où le déplacer :",
        "اسم المجموعة" to "Nom du groupe",
        "المجموعات تلقائية: يوزّع التطبيق التلاميذ بنفسه." to "Groupes automatiques : l'application répartit les élèves.",
        "تُلغى المجموعة فقط، ويبقى جميع تلاميذها في القسم دون مجموعة، ويمكنك إضافتهم لمجموعة أخرى." to "Seul le groupe est supprimé ; ses élèves restent dans la classe sans groupe et peuvent être ajoutés à un autre.",
        "حفظ فقط" to "Enregistrer seulement",
        "حفظ وسحب" to "Enregistrer et télécharger",
        "كل التلاميذ موزّعون على مجموعات." to "Tous les élèves sont répartis en groupes.",
        "نعم، ألغِ المجموعة" to "Oui, supprimer le groupe",
        "نقل" to "Déplacer",
        "إضافة تلاميذ" to "Ajouter des élèves",
        "إضافة مجموعة" to "Ajouter un groupe",
        "التلاميذ المكرَّرون (موجودون في القسم) غير محدَّدين." to "Les élèves en double (déjà dans la classe) ne sont pas sélectionnés.",
        "الملف بلا أرقام نداء" to "Fichier sans numéros d'appel",
        "لا، إلغاء" to "Non, annuler",
        "هذا الملف لا يحتوي أرقام نداء. هل توافق أن يعطي التطبيق التلاميذ أرقام نداء حسب ترتيبهم في الملف، بعد التلاميذ المسجلين في القسم؟" to "Ce fichier ne contient pas de numéros d'appel. Acceptez-vous que l'application en attribue selon l'ordre du fichier, après les élèves déjà inscrits ?",
        "إبقاء كما هو" to "Garder tel quel",
        "اسم المدرسة بالفرنسية" to "Nom de l'école en français",
        "هذا الاسم سيظهر في رأسية اللوائح والكشوف. الكتابة التلقائية قد لا تكون صحيحة؛ صحّحها إن أردت." to "Ce nom apparaîtra dans l'en-tête des listes et relevés. La transcription automatique peut être incorrecte ; corrigez-la si besoin.",
        "إزالة الصورة" to "Retirer l'image",
        "اسم المعلم(ة)" to "Nom de l'enseignant(e)",
        "اضغط على الغلاف الذي يعجبك." to "Touchez la couverture que vous aimez.",
        "اعتماد الغلاف وسحب الدفتر" to "Valider la couverture et télécharger le cahier",
        "التالي: اختيار التصميم" to "Suivant : choisir le design",
        "المدرسة والقسم والسنة الدراسية تؤخذ تلقائيًا من إعدادات القسم. اترك أي خانة فارغة إن أردت كتابتها بالقلم." to "L'école, la classe et l'année scolaire sont repris des paramètres de la classe. Laissez une case vide pour l'écrire à la main.",
        "تعذّر قراءة الصورة." to "Impossible de lire l'image.",
        "رقم الهاتف" to "Numéro de téléphone",
        "غلاف الدفتر" to "Couverture du cahier",
        "إضافة يوم السبت إلى الدفتر" to "Ajouter le samedi au cahier",
        "الترجمة تضيف الفرنسية تحت العربية في الرأسية والعناوين. اضغط على الشكل الذي تريده:" to "La traduction ajoute le français sous l'arabe dans l'en-tête et les titres. Touchez la forme voulue :",
        "هل تريد سحب الدفتر مع الترجمة؟" to "Voulez-vous télécharger le cahier avec la traduction ?",
        "إضافة غلاف (صفحة أولى) في أول الدفتر" to "Ajouter une couverture (première page) au début du cahier",
        "سحب الاسم بالفرنسية مع العربية (سطر ثانٍ تحت الاسم العربي)" to "Afficher le nom en français avec l'arabe (deuxième ligne sous le nom arabe)",
        "اختر شكل الجدول" to "Choisissez la forme de l'emploi du temps",
        "اختر اليوم الذي تُدرَّس فيه الفرنسية:" to "Choisissez le jour où le français est enseigné :",
        "تطبيق" to "Appliquer",
        "جمع حصص الفرنسية في يوم واحد" to "Regrouper le français en un seul jour",
        "جدول عربي (بدون حصص الفرنسية)" to "Emploi du temps arabe (sans le français)",
        "جدول كامل (عربي + فرنسي)" to "Emploi du temps complet (arabe + français)",
        "حصص الفرنسية فقط" to "Séances de français seulement",
        "اختر شكل الشهادة" to "Choisissez la forme du certificat",
        "سحب الشهادات" to "Télécharger les certificats",
        "شهادة عربية" to "Certificat arabe",
        "شهادة مزدوجة (عربي + فرنسي)" to "Certificat bilingue (arabe + français)",
        "اختر شكل اللائحة" to "Choisissez la forme de la liste",
        "سجل أثاث القسم" to "Registre du mobilier de la classe",
        "الرقم (التسلسلي) يظهر دائماً. الاسم:" to "Le numéro (de série) s'affiche toujours. Nom :",
        "الملاحظات الصحية" to "Remarques de santé",
        "باقي الأعمدة:" to "Autres colonnes :",
        "سحب اللائحة" to "Exporter la liste",
        "طالب جديد" to "Nouvel élève",
        "ما الذي تريد إظهاره في اللائحة؟" to "Que voulez-vous afficher dans la liste ?",
        "هاتف الوكيل 1" to "Téléphone du tuteur 1",
        "هاتف الوكيل 2" to "Téléphone du tuteur 2",
        // الشريط السفلي
        "الطلاب" to "Élèves",
        "النتائج" to "Résultats",
        "الكشوف" to "Relevés",
        "التخطيط السنوي" to "Planif. annuelle",
        "الجدول الزمني" to "Emploi du temps",
        // الصفحة الرئيسية
        "إنشاء قسم" to "Créer classe",
        "دفتر المعلم" to "Cahier de l'enseignant",
        "دفتر المعلم - اختيار السنة الدراسية" to "Cahier de l'enseignant – Choix de l'année scolaire",
        "اختر السنة الدراسية للعمل عليها" to "Choisissez l'année scolaire de travail",
        "العام الدراسي" to "Année scolaire",
        "العام الدراسي:" to "Année scolaire :",
        "السنة الدراسية" to "Année scolaire",
        "السنة الدراسية:" to "Année scolaire :",
        "جارية" to "En cours",
        "أقسام دراسية مسجلة" to "classes enregistrées",
        "تطبيقي المدرسي" to "Mon application scolaire",
        "لوحة تسيير مدير الأقسام" to "Tableau de gestion des classes",
        // عناوين الأقسام الخارجية
        "تبادل المعلمين (بين الولايات)" to "Échanges d'enseignants (entre wilayas)",
        "تبادلات المعلمين (بين الولايات)" to "Échanges d'enseignants (entre wilayas)",
        "حول التطبيق" to "À propos de l'application",
        "التشريع المدرسي" to "Législation scolaire",
        "دورة تحضير مسابقات المعلمين" to "Concours des enseignants",
        // القائمة الجانبية
        "القائمة الجانبية للتطبيق" to "Menu de l'application",
        "الصفحة الرئيسية والأقسام" to "Accueil et classes",
        "تصميم اللوائح والكشوف" to "Design des listes et relevés",
        "كتبي" to "Mes livres",
        "تسجيل الخروج" to "Se déconnecter",
        // الجدول الزمني
        "الجدول الزمني للقسم" to "Emploi du temps de la classe",
        "رسمي" to "Officiel",
        "شخصي" to "Personnel",
        "الفترة الصباحية الأولى" to "Première période du matin",
        "الفترة الصباحية الثانية" to "Deuxième période du matin",
        "الفترة المسائية" to "Période de l'après-midi",
        "مشاركة PDF" to "Partager en PDF",
        "تحميل PDF" to "Télécharger le PDF",
        "العودة للجدول الرسمي" to "Retour à l'emploi du temps officiel",
        "عدّل التاريخ الهجري بعد انتهاء كل اجتماع للجنة الأهلة ليبقى التاريخ الهجري صحيحًا ومحليًا دون إنترنت" to
            "Ajustez la date hégirienne après chaque réunion du comité des croissants pour qu'elle reste exacte, en local et sans internet",
        "استراحة مبرمجة بيداغوجياً" to "Récréation programmée",
        "لا توجد حصص مبرمجة في هذه الفترة" to "Aucune séance programmée dans cette période",
        "لا توجد حصص مبرمجة في الفترة المسائية" to "Aucune séance programmée l'après-midi",
        "15 دقيقة" to "15 min",
        "الإثنين" to "Lundi",
        "الثلاثاء" to "Mardi",
        "الأربعاء" to "Mercredi",
        "الخميس" to "Jeudi",
        "الجمعة" to "Vendredi",
        "السبت" to "Samedi",
        "الأحد" to "Dimanche"
    )

    private val subjects: Map<String, String> = mapOf(
        "التربية الإسلامية" to "Éducation islamique",
        "القرآن الكريم" to "Coran",
        "الأخلاق" to "Morale",
        "الحديث الشريف" to "Hadith",
        "السيرة النبوية" to "Biographie du Prophète",
        "العبادات" to "Cultes",
        "العقيدة" to "Dogme",
        "العقيدة / الأخلاق" to "Dogme / Morale",
        "التاريخ" to "Histoire",
        "الجغرافيا" to "Géographie",
        "التاريخ والجغرافيا" to "Histoire et géographie",
        "التربية البدنية" to "Éducation physique",
        "التربية العلمية والتكنولوجية" to "Éducation scientifique et technologique",
        "التقنيات" to "Techniques",
        "تقنيات الإعلام والاتصال" to "TIC",
        "التربية الفنية" to "Éducation artistique",
        "الأعمال اليدوية والرسم" to "Travaux manuels et dessin",
        "الرسم / الأعمال اليدوية" to "Dessin / Travaux manuels",
        "التربية المدنية" to "Éducation civique",
        "التربية على المواطنة" to "Éducation à la citoyenneté",
        "السلوك المدني" to "Comportement civique",
        "السلوك المدني / المهارات الحياتية" to "Comportement civique / Compétences de vie",
        "المهارات الحياتية" to "Compétences de vie",
        "الرياضيات" to "Mathématiques",
        "الحساب" to "Calcul",
        "القياس" to "Mesure",
        "الهندسة" to "Géométrie",
        "العلوم" to "Sciences",
        "العلوم الطبيعية" to "Sciences naturelles",
        "البيئة" to "Environnement",
        "البيئة / التجريب" to "Environnement / Expérimentation",
        "الصحة" to "Santé",
        "الصحة والتغذية" to "Santé et nutrition",
        "قواعد السلامة" to "Règles de sécurité",
        "اللغة العربية" to "Langue arabe",
        "الإملاء والخط العربي" to "Dictée et calligraphie arabe",
        "التعبير" to "Expression",
        "القراءة" to "Lecture",
        "القراءة والفهم" to "Lecture et compréhension",
        "الكتابة" to "Écriture",
        "قواعد النحو والصرف" to "Grammaire arabe"
    )

    /** أسماء الولايات والمقاطعات بالفرنسية (حسب القائمة الرسمية). */
    private val geo: Map<String, String> = mapOf(
        "الحوض الشرقي" to "Hodh Ech Chargui", "الحوض الغربي" to "Hodh El Gharbi", "لعصابه" to "Assaba",
        "كوركول" to "Gorgol", "لبراكنه" to "Brakna", "اترارزه" to "Trarza", "آدرار" to "Adrar",
        "داخلت نواذيبو" to "Dakhlet Nouadhibou", "تكانت" to "Tagant", "كيدي ماغا" to "Guidimagha",
        "تيرس زمور" to "Tiris Zemmour", "إنشيري" to "Inchiri", "باماكو" to "Bamako",
        "نواكشوط الشمالية" to "Nouakchott-Nord", "نواكشوط الغربية" to "Nouakchott-Ouest", "نواكشوط الجنوبية" to "Nouakchott-Sud",
        "النعمة" to "Néma", "تمبدغة" to "Timbédra", "آمرج" to "Amourj", "باسكنو" to "Bassikounou", "جكني" to "Djigueni",
        "ولاته" to "Oualata", "عدل بكرو" to "Adel Bagrou", "انبيكت لحواش" to "N'Beiket Lehwach",
        "لعيون" to "Aïoun", "الطينطان" to "Tintane", "كوبني" to "Koubenni", "تامشكط" to "Tamchekett", "اطويل" to "Touil",
        "كيفه" to "Kiffa", "كرو" to "Guerou", "كنكوصة" to "Kankossa", "بومديد" to "Boumdeid", "باركيول" to "Barkéol",
        "كيهيدي" to "Kaédi", "مونغل" to "Monguel", "مقامة" to "Maghama", "إمبود" to "M'Bout", "لكصيبة" to "Lexeiba",
        "ألاك" to "Aleg", "بوكى" to "Boghé", "بابابى" to "Bababé", "مبان" to "M'Bagne", "مقطع لحجار" to "Magta Lahjar", "مال" to "Male",
        "روصو" to "Rosso", "بوتلميت" to "Boutilimit", "المذرذرة" to "Méderdra", "واد الناقة" to "Ouad Naga",
        "اركيز" to "R'Kiz", "كرمسين" to "Keur Macène", "انتيكان" to "Tékane",
        "أطار" to "Atar", "شنقيط" to "Chinguetti", "وادان" to "Ouadane", "أوجفت" to "Aoujeft",
        "نواذيبو" to "Nouadhibou", "الشامي" to "Chami",
        "تجكجة" to "Tidjikja", "المجرية" to "Moudjéria", "تيشيت" to "Tichitt",
        "سيلبابي" to "Sélibaby", "ولد ينجة" to "Ould Yengé", "غابو" to "Ghabou", "ومبو" to "Wompou",
        "ازويرات" to "Zouérate", "فديرك" to "F'Déirick", "بير أم اكرين" to "Bir Moghrein",
        "أكجوجت" to "Akjoujt", "بنشاب" to "Bénichab",
        "دار النعيم" to "Dar Naïm", "تيارت" to "Teyarett", "توجنين" to "Toujounine",
        "تفرغ زينة" to "Tevragh Zeina", "لكصر" to "Ksar", "السبخة" to "Sebkha",
        "عرفات" to "Arafat", "الميناء" to "El Mina", "الرياض" to "Riyad"
    )

    /** الاسم الفرنسي لولاية أو مقاطعة إن عُرف. */
    fun geoFr(ar: String): String? {
        val t = ar.trim()
        geo[t]?.let { return it }
        // أرقام لاحقة مثل «لكصيبه 1»: نترجم الاسم ونُبقي الرقم
        val m = Regex("^(.*?)\\s*([0-9٠-٩]+)$").find(t)
        val base = m?.groupValues?.get(1)?.trim() ?: t
        val suffix = m?.groupValues?.get(2)
        val hit = geoNorm[geoKey(base)] ?: return null
        return if (suffix != null) "$hit $suffix" else hit
    }

    private fun geoKey(s: String): String =
        s.trim().replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا').replace('ة', 'ه').replace('ى', 'ي')

    private val geoAliases: Map<String, String> = mapOf(
        "غوركل" to "Gorgol",
        // كتابات أسماء المقاطعات في دليل المدارس الرسمي
        "باسكن" to "Bassikounou", "امورج" to "Amourj", "بوامديد" to "Boumdeid", "تشيت" to "Tichitt",
        "امباي" to "M'Bagne", "افديريك" to "F'Déirick", "انواذيب" to "Nouadhibou", "ولد ينج" to "Ould Yengé",
        "بتلميت" to "Boutilimit", "ودان" to "Ouadane", "امبود" to "M'Bout", "منكل" to "Monguel",
        "أظهر" to "Adhar", "اظهر" to "Adhar"
    )

    private val geoNorm: Map<String, String> by lazy {
        val m = HashMap<String, String>()
        for ((k, v) in geo) m[geoKey(k)] = v
        for ((k, v) in geoAliases) m[geoKey(k)] = v
        m
    }

    /** الاسم الفرنسي لمادة إن عُرف. */
    fun subjectFr(ar: String): String? = subjects[norm(ar)]

    /** هل النص اسم مادة معروف (بعد إزالة الرموز التعبيرية)؟ */
    fun isSubject(ar: String): Boolean {
        val k = norm(ar)
        if (subjects.containsKey(k)) return true
        val bare = k.filter { it.isLetterOrDigit() || it.isWhitespace() }.trim().replace(Regex("\\s+"), " ")
        return subjects.containsKey(bare)
    }

    /** «الحوض الشرقي - Hodh Ech Chargui»؛ وإن لم يوجد اسم فرنسي يبقى العربي وحده. */
    fun geoLabel(ar: String): String {
        if (!enabled) return ar
        return geoFr(ar) ?: ar
    }

    /** الترجمة الفرنسية لعبارة واجهة عربية، أو null إن لم تتوفر (فيظهر العربي وحده). */
    /** قوالب فيها {0} {1}: تُطابَق مع النصوص المركّبة وقت التشغيل (أرقام وأسماء داخل الجملة). */
    private class Tpl(val prefix: String, val rx: Regex, val fr: String)
    private val templates: List<Tpl> by lazy {
        val out = ArrayList<Tpl>()
        val all = LinkedHashMap<String, String>()
        all.putAll(UiFrench.map)
        all.putAll(UiFrenchExtra.map)
        all.putAll(extra)
        val ph = Regex("\\{\\d\\}")
        for ((k0, fr) in all) {
            if (!ph.containsMatchIn(k0)) continue
            val k = norm(k0)
            val parts = k.split(ph)
            if (parts.sumOf { it.length } < 3) continue
            val rx = Regex("^" + parts.joinToString("(.+?)") { Regex.escape(it) } + "$")
            out.add(Tpl(parts.first(), rx, fr))
        }
        out
    }

    private fun templated(k: String): String? {
        if (k.length > 400) return null
        for (t in templates) {
            if (t.prefix.isNotEmpty() && !k.startsWith(t.prefix)) continue
            val m = t.rx.find(k) ?: continue
            var out = t.fr
            for (i in 1 until m.groupValues.size) out = out.replace("{" + (i - 1) + "}", m.groupValues[i])
            return out
        }
        return null
    }

    private fun bilingualLatinPart(raw: String): String? {
        val parts = raw.split(Regex("\\n|\\s/\\s|\\|"))
        if (parts.size < 2) return null
        val lat = parts.map { it.trim() }.filter { p ->
            p.none { it in '\u0600'..'\u06FF' } && p.count { it.isLetter() } >= 3
        }
        if (lat.isEmpty() || lat.size == parts.size) return null
        return lat.joinToString("\n")
    }

    fun of(ar: String): String? {
        val k = norm(ar)
        if (k.isEmpty()) return null
        // نص فيه حروف لاتينية أصلاً (مثل Français) لا يُترجم
        if (k.none { it in '\u0600'..'\u06FF' }) return null
        // نص مزدوج جاهز «عربي\nFrançais» أو «عربي / Français» أو «عربي|Français»: نعرض الجزء الفرنسي وحده
        if (k.any { it in 'A'..'z' || it in 'À'..'ÿ' }) bilingualLatinPart(ar)?.let { return it }
        // «اسم المادة - Nom français»: المادة معروفة ← نعرض الفرنسي وحده
        Regex("^(.+?)\\s+-\\s+([A-Za-zÀ-ÿ][^\\u0600-\\u06FF]*)$").find(k)?.let { m ->
            val left = m.groupValues[1]
            if (subjects.containsKey(norm(left)) || left.none { it in 'A'..'z' || it in 'À'..'ÿ' }) return m.groupValues[2].trim()
        }
        val direct = extra[k] ?: subjects[k] ?: UiFrench.map[ar] ?: UiFrench.map[k] ?: UiFrenchExtra.map[ar] ?: UiFrenchExtra.map[k]
        if (direct != null) return direct
        templated(k)?.let { return it }
        // اسم ولاية أو مقاطعة (يظهر في القوائم والبطاقات) ← بالفرنسية
        geoFr(k)?.let { return it }
        // العبارة قد تنتهي برمز تعبيري (🏫 🎨 ...): نبحث بدونه
        val bare = k.filter { it.isLetterOrDigit() || it.isWhitespace() || it in "()[]:،,.-/'؟?!" }
            .trim().replace(Regex("\\s+"), " ")
        if (bare.isEmpty() || bare == k) return null
        geoFr(bare)?.let { return it }
        return extra[bare] ?: subjects[bare] ?: UiFrench.map[bare] ?: UiFrenchExtra.map[bare]
    }

    /** اسم القسم بحروف لاتينية: «الطلحاية1 - س4 (4AP) [2026-2027]» ← «El Talhaya 1 - Cl. 4 (4AP)» (بدون تكرار السنة). */
    fun className(ar: String): String {
        var s = ar.replace(Regex("\\s*\\[.*?\\]"), "").trim()
        s = s.replace(Regex("(?<![\\p{L}])س\\s*(\\d)"), "Cl. $1")
        return com.example.ui.BiHtml.translitName(s)
    }

    /** اسم المدرسة للعرض: في وضع الفرنسية بحروف لاتينية (أو الجزء اللاتيني إن كُتب «عربي - Français»)، وإلا كما هو. */
    fun school(name: String): String {
        if (!enabled) return name
        val t = name.trim()
        if (t.none { it in '\u0600'..'\u06FF' }) return t
        val latin = Regex("[-–—]\\s*([A-Za-zÀ-ÿ][A-Za-zÀ-ÿ0-9 '’.\\-]*)$").find(t)
        if (latin != null) return latin.groupValues[1].trim()
        return com.example.ui.BiHtml.translitName(t)
    }

    /** نفس of لكن لنصوص فيها متغيرات {0} {1} ... */
    fun f(ar: String, vararg args: Any?): String? {
        var out = of(ar) ?: return null
        args.forEachIndexed { i, a -> out = out.replace("{" + i + "}", a?.toString() ?: "") }
        return out
    }

    /** اسم المادة مع فرعها بالفرنسية: «Éducation islamique (Coran)» */
    fun subjectLine(subject: String, branch: String): String? {
        val s = subjects[norm(subject)] ?: return null
        val b = branch.trim()
        if (b.isEmpty() || b == subject.trim()) return s
        val fb = subjects[norm(b)] ?: return s
        return "$s ($fb)"
    }

    private val frMonths = listOf(
        "janvier", "février", "mars", "avril", "mai", "juin",
        "juillet", "août", "septembre", "octobre", "novembre", "décembre"
    )
    private val frDays = listOf("Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche")
    private val frHijriMonths = listOf(
        "Mouharram", "Safar", "Rabi' al-awwal", "Rabi' ath-thani",
        "Joumada al-oula", "Joumada ath-thania", "Rajab", "Chaabane",
        "Ramadan", "Chawwal", "Dhou al-qi'da", "Dhou al-hijja"
    )

    /** «Lundi 26 octobre 2026» (الأرقام كما هي). */
    fun gregorian(d: LocalDate): String =
        "${frDays[d.dayOfWeek.value - 1]} ${d.dayOfMonth} ${frMonths[d.monthValue - 1]} ${d.year}"

    /** «15 Joumada al-oula 1448 H». */
    fun hijri(day: Int, month: Int, year: Int): String =
        "$day ${frHijriMonths.getOrElse(month - 1) { month.toString() }} $year H"
}

/**
 * نص عربي أساسي وتحته الفرنسية بحجم أصغر. إن لم توجد ترجمة يظهر العربي وحده.
 * [fr] يُمرَّر يدوياً للنصوص الديناميكية (التواريخ مثلاً).
 */
@Composable
fun BiText(
    ar: String,
    modifier: Modifier = Modifier,
    fr: String? = BiFr.of(ar),
    fontSize: TextUnit = 14.sp,
    frSize: TextUnit = fontSize * 0.72f,
    fontWeight: FontWeight? = null,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    center: Boolean = false
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(0.dp),
        horizontalAlignment = if (center) Alignment.CenterHorizontally else Alignment.Start
    ) {
        // وضع الفرنسية: الترجمة وحدها تحلّ محلّ العربية؛ وإلا العربية كما هي
        val showFr = BiFr.enabled && !LocalKeepContent.current && !fr.isNullOrBlank()
        Text(
            text = if (showFr) fr!! else ar,
            fontSize = fontSize,
            fontWeight = fontWeight,
            color = color,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (center) TextAlign.Center else null
        )
    }
}

/** مثل BiText لكن يرث حجم الخط من السياق إن لم يُحدَّد (للتحويل التلقائي للأزرار والنصوص). */
@Composable
fun BiTextA(
    ar: String,
    modifier: Modifier = Modifier,
    fr: String? = BiFr.of(ar),
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    center: Boolean = false
) {
    val base = if (fontSize != TextUnit.Unspecified) fontSize
        else androidx.compose.material3.LocalTextStyle.current.fontSize.let { if (it == TextUnit.Unspecified) 14.sp else it }
    BiText(
        ar = ar, modifier = modifier, fr = fr, fontSize = base, frSize = base * 0.72f,
        fontWeight = fontWeight, color = color, maxLines = maxLines, center = center
    )
}
