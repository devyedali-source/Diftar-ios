package com.example.ui.utils

import kotlinx.coroutines.IO
import com.example.compat.*

/** ترجمات فرنسية إضافية (الجزء ST): رسائل النظام والقفل والاستيراد. */
internal fun frPartST(m: MutableMap<String, String>) {
    m["تمت استعادة بياناتك من Google Drive آخر مزامنة: {0}"] = "Vos données ont été restaurées depuis Google Drive ✅\nDernière synchronisation : {0}"
    m["اضغط «الدخول السريع بحساب Google» واستعمل نفس حساب Google الذي كنت تدخل به في الهاتف القديم."] = "Appuyez sur « Connexion rapide avec Google » et utilisez le même compte Google que sur l'ancien téléphone."
    m["إذا كان عندك ملف جاهز (Excel / PDF / CSV): اضغط زر الملف ثم «حمّل التلاميذ» واختر الملف، فيدخل كل التلاميذ مرة واحدة."] = "Si vous avez un fichier prêt (Excel / PDF / CSV) : appuyez sur le bouton fichier 📄 puis « Charger les élèves » et choisissez le fichier ; tous les élèves sont ajoutés en une fois."
    m["يجب التحقق من الهوية لفتح التطبيق وتأمين بيانات التلاميذ ({0})"] = "Une vérification d'identité est nécessaire pour ouvrir l'application et protéger les données des élèves ({0})"
    m["تطبيق المعلم المساعد يحمي بيانات التلاميذ الحساسة. يرجى استخدام البصمة أو الوجه أو رمز قفل الشاشة لفتح التطبيق."] = "L'application protège les données sensibles des élèves. Utilisez l'empreinte, le visage ou le code de verrouillage pour ouvrir l'application."
    m["لا يوجد قفل شاشة (بصمة أو رمز) في هاتفك. فعّله من إعدادات الهاتف أولاً ثم أعد المحاولة."] = "Aucun verrouillage d'écran (empreinte ou code) sur votre téléphone. Activez-le d'abord dans les paramètres du téléphone puis réessayez."
    m["أكّد هويتك لتغيير حماية شاشة التطبيق."] = "Confirmez votre identité pour modifier la protection de l'application."
    m["تعذر التحقق الآن، حاول مرة أخرى."] = "Vérification impossible pour le moment, réessayez."
    m["فشل التعرف على الهوية. يرجى المحاولة مرة أخرى."] = "Échec de la reconnaissance. Veuillez réessayer."
    m["يرجى استخدام البصمة أو رمز قفل الشاشة لفتح التطبيق وتأمين بياناتك."] = "Utilisez l'empreinte ou le code de verrouillage pour ouvrir l'application et protéger vos données."
    m["لم أجد تلاميذ في هذا الملف. تأكد أن الأسماء في عمود واحد (Excel/CSV) أو أن ملف PDF نصي غير ممسوح ضوئيًا (صورة)."] = "Aucun élève trouvé dans ce fichier. Vérifiez que les noms sont dans une seule colonne (Excel/CSV) ou que le PDF est un texte et non une image scannée."
    m["الاتصال ضعيف: تعذّر جلب الطلب بعد عدة محاولات."] = "📶 Connexion faible : impossible de récupérer la demande après plusieurs essais."
    m["لم يتأكد التفعيل بسبب ضعف الاتصال. قد يكون تمّ فعلًا؛ اضغط «تفعيل» مرة أخرى للتأكد (آمن ولا يتكرر)."] = "📶 Activation non confirmée à cause d'une connexion faible. Elle a peut-être eu lieu ; appuyez de nouveau sur « Activer » pour vérifier (sans risque de doublon)."
    m["جارٍ التفعيل..."] = "Activation en cours..."
    m["تفعيل هذا التخصّص"] = "Activer cette spécialité"
    m["لا يوجد ملف"] = "Aucun fichier"
    m["جميع تلاميذ وتلميذات القسم ({0})"] = "Tous les élèves de la classe ({0})"
    m["نتائج البحث ({0} من {1})"] = "Résultats de la recherche ({0} sur {1})"
    m["📥 سحب دفتر فارغ (60 سطراً)"] = "📥 Tirer un cahier vierge (60 lignes)"
    m["القرآن الكريم · العقيدة · العبادات"] = "Coran · Dogme · Cultes"
    m["الحديث الشريف · الأخلاق · السيرة النبوية"] = "Hadith · Morale · Biographie du Prophète"
    m["+ اسم المدرسة بالفرنسية (اختياري)"] = "+ Nom de l'école en français (facultatif)"
    m["اسم المدرسة بالفرنسية (اختياري)"] = "Nom de l'école en français (facultatif)"
    m["أظهر"] = "Adhar"
    m["المدرسة"] = "École"
    m["اضغط لاختيار المدرسة ({0})"] = "Touchez pour choisir l'école ({0})"
    m["مدارس {0} ({1})"] = "Écoles de {0} ({1})"
    m["يحدد صلاحيات وزير التهذيب الوطني وإصلاح النظام التعليمي وتنظيم الإدارة المركزية لقطاعه"] = "Fixe les attributions du ministre de l'Éducation nationale et de la Réforme du système éducatif et l'organisation de l'administration centrale de son secteur"
    m["يحدد إجراءات ومعايير تعيين مديري المدارس الابتدائية"] = "Fixe les procédures et les critères de nomination des directeurs des écoles primaires"
}
