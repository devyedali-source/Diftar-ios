package com.example.ui.utils

import kotlinx.coroutines.IO
import com.example.compat.*

/** ترجمات فرنسية إضافية للواجهات (الجزء GD). */
internal fun frPartGD(m: MutableMap<String, String>) {
    m["لم يتم تسجيل الدخول بحساب Google. يرجى تسجيل الدخول أولاً."] = "Vous n'êtes pas connecté avec un compte Google. Veuillez d'abord vous connecter."
    m["تعذر الحصول على حساب Google لطلب تصريح Drive."] = "Impossible d'obtenir le compte Google pour demander l'autorisation Drive."
    m["تعذر الحصول على رمز وصول Google Drive (OAuth Token): {0}"] = "Impossible d'obtenir le jeton d'accès Google Drive (OAuth) : {0}"
    m["فشل البحث عن ملف النسخة الاحتياطية على Google Drive ({0}): {1}"] = "Échec de la recherche du fichier de sauvegarde sur Google Drive ({0}) : {1}"
    m["فشل إنشاء ملف النسخة الاحتياطية على Google Drive ({0}): {1}"] = "Échec de la création du fichier de sauvegarde sur Google Drive ({0}) : {1}"
    m["فشل رفع محتوى النسخة الاحتياطية على Google Drive ({0}): {1}"] = "Échec de l'envoi du contenu de la sauvegarde sur Google Drive ({0}) : {1}"
    m["فشل تنزيل ملف النسخة الاحتياطية من Google Drive ({0}): {1}"] = "Échec du téléchargement du fichier de sauvegarde depuis Google Drive ({0}) : {1}"
    m["ملف النسخة الاحتياطية فارغ"] = "Le fichier de sauvegarde est vide"
    m["عذراً، لا يوجد اتصال بالإنترنت لإجراء النسخ الاحتياطي على Google Drive."] = "Désolé, pas de connexion internet pour effectuer la sauvegarde sur Google Drive."
    m["لا توجد بيانات محلية لرفعها. تم الإبقاء على النسخة الاحتياطية الموجودة في Google Drive دون تغيير."] = "Aucune donnée locale à envoyer. La sauvegarde existante sur Google Drive est conservée sans changement."
    m["جاري الحصول على الاتصال وتفويض Google Drive..."] = "Connexion et autorisation de Google Drive en cours..."
    m["فشل التفويض لحساب Google."] = "Échec de l'autorisation du compte Google."
    m["جاري تجميع سجلاتك من الجهاز..."] = "Rassemblement de vos registres depuis l'appareil..."
    m["جاري تحزيم وتشفير بيانات النسخة الاحتياطية..."] = "Compression et chiffrement des données de sauvegarde..."
    m["جاري تجهيز الملف المخصص في Google Drive..."] = "Préparation du fichier dédié sur Google Drive..."
    m["لم يتم رفع أي شيء حفاظا على بياناتك: جهاز آخر زامن هذا الحساب بعد آخر مزامنة على هذا الجهاز. افتح التطبيق على ذلك الجهاز، أو سجّل الخروج من أحد الجهازين، حتى لا يمحو جهاز عمل جهاز آخر."] = "Rien n'a été envoyé pour protéger vos données : un autre appareil a synchronisé ce compte après la dernière synchronisation de cet appareil. Ouvrez l'application sur cet autre appareil, ou déconnectez-vous de l'un des deux appareils, afin qu'un appareil n'efface pas le travail d'un autre."
    m["جاري رفع محتوى السجلات بالسحابة..."] = "Envoi du contenu des registres vers le cloud..."
    m["تعذر التحقق من النسخة، جاري إعادة المحاولة..."] = "Vérification de la copie impossible, nouvelle tentative..."
    m["تعذر رفع نسخة سليمة إلى Google Drive بعد محاولتين. تحقق من اتصالك وأعد المحاولة."] = "Impossible d'envoyer une copie valide vers Google Drive après deux tentatives. Vérifiez votre connexion et réessayez."
    m["اكتمل الرفع بنجاح 100%!"] = "Envoi terminé avec succès 100% !"
    m["حدث خطأ غير متوقع أثناء النسخ الاحتياطي."] = "Une erreur inattendue s'est produite pendant la sauvegarde."
    m["عذراً، لا يوجد اتصال بالإنترنت لاستعادة النسخة الاحتياطية من Google Drive."] = "Désolé, pas de connexion internet pour restaurer la sauvegarde depuis Google Drive."
    m["جاري التحقق من الهوية والاتصال بحساب Google..."] = "Vérification de l'identité et connexion au compte Google..."
    m["جاري البحث عن ملف النسخة الاحتياطية الخاص بك على Google Drive..."] = "Recherche de votre fichier de sauvegarde sur Google Drive..."
    m["جاري تنزيل ملف السجلات والبيانات..."] = "Téléchargement du fichier des registres et des données..."
    m["جاري قراءة البيانات وتأكيد سلامتها..."] = "Lecture des données et vérification de leur intégrité..."
    m["ملف النسخة الاحتياطية التابع لـ Google Drive غير صالح أو تالف."] = "Le fichier de sauvegarde de Google Drive est invalide ou endommagé."
    m["تنبيه أمان: النسخة الاحتياطية الموجودة تخص حساباً آخر ({0}). لا يمكن استعادتها للحساب الحالي ({1}) لمنع تداخل بيانات الحسابين."] = "⚠️ Alerte de sécurité : la sauvegarde existante appartient à un autre compte ({0}).\\nElle ne peut pas être restaurée pour le compte actuel ({1}) afin d'éviter le mélange des données des deux comptes."
    m["جاري استعادة وتثبيت السجلات في التطبيق..."] = "Restauration et installation des registres dans l'application..."
    m["اكتملت الاستعادة بنجاح 100%!"] = "Restauration terminée avec succès 100% !"
    m["حدث خطأ أثناء استعادة النسخة الاحتياطية."] = "Une erreur s'est produite pendant la restauration de la sauvegarde."
}
