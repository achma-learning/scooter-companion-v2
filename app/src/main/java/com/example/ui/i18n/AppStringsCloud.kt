package com.example.ui.i18n

import androidx.compose.runtime.Composable

/** Trilingual UI strings for Optional Google Account & Cloud Backup (FR default / AR RTL / EN). */
data class CloudBackupStrings(
    val cardTitle: String,
    val optionalBadge: String,
    val localActiveBadge: String,
    val notConfiguredTitle: String,
    val notConfiguredBody: String,
    val notConfiguredSetupHint: String,
    val signedOutBody: String,
    val signInButton: String,
    val signingInLabel: String,
    val signedInAs: String,
    val signOutButton: String,
    val backupNowButton: String,
    val restoreFromGoogleButton: String,
    val syncingLabel: String,
    val autoBackupTitle: String,
    val autoBackupSubtitle: String,
    val noCloudBackupYet: String,
    val lastSyncFmt: (String, Int) -> String,
    val photosOmittedTag: String,
    val backupSavedFmt: (Int) -> String,
    val backupSavedNoPhotoFmt: (Int) -> String,
    val restoreSuccessFmt: (Int) -> String,
    val noCloudBackupFoundMsg: String,
    val payloadTooLargeMsg: String,
    val genericErrorMsg: String,
    val retryButton: String
)

private val FrenchCloudStrings = CloudBackupStrings(
    cardTitle = "Compte Google & Sauvegarde Cloud",
    optionalBadge = "Optionnel",
    localActiveBadge = "Sauvegarde locale active",
    notConfiguredTitle = "Sauvegarde cloud non configurée sur cette build",
    notConfiguredBody = "Vos données restent 100 % enregistrées sur cet appareil et la sauvegarde JSON locale fonctionne normalement.",
    notConfiguredSetupHint = "Configuration (build perso / fork) : ajoutez app/google-services.json et activez Google Sign-In + Firestore (ou définissez GOOGLE_WEB_CLIENT_ID).",
    signedOutBody = "Connectez votre compte Google pour conserver une copie privée de votre garage (pleins, entretiens, assurances, dépenses et documents) et la restaurer sur un autre téléphone.",
    signInButton = "Se connecter avec Google",
    signingInLabel = "Connexion au compte Google…",
    signedInAs = "Connecté",
    signOutButton = "Déconnexion",
    backupNowButton = "Sauvegarder maintenant",
    restoreFromGoogleButton = "Restaurer depuis Google",
    syncingLabel = "Synchronisation…",
    autoBackupTitle = "Sauvegarde auto",
    autoBackupSubtitle = "Synchronise en arrière-plan dès qu'une donnée change (hors-ligne sans blocage)",
    noCloudBackupYet = "Aucune sauvegarde cloud enregistrée pour ce compte.",
    lastSyncFmt = { date, count -> "Dernière synchro : $date • $count entrées" },
    photosOmittedTag = "Photo volumineuse exclue de la copie cloud",
    backupSavedFmt = { count -> "Sauvegarde cloud réussie ($count entrées)." },
    backupSavedNoPhotoFmt = { count -> "Sauvegarde cloud réussie ($count entrées). La photo du scooter a été exclue pour rester sous la limite cloud de 1 Mo ; la sauvegarde JSON locale la conserve." },
    restoreSuccessFmt = { count -> "Garage restauré depuis Google ($count entrées)." },
    noCloudBackupFoundMsg = "Aucune sauvegarde cloud trouvée pour ce compte Google.",
    payloadTooLargeMsg = "Sauvegarde trop volumineuse pour le cloud (limite 1 Mo). Utilisez l'export JSON local.",
    genericErrorMsg = "Impossible de joindre la sauvegarde cloud. Vérifiez votre connexion et réessayez.",
    retryButton = "Réessayer"
)

private val ArabicCloudStrings = CloudBackupStrings(
    cardTitle = "حساب Google والنسخ الاحتياطي السحابي",
    optionalBadge = "اختياري",
    localActiveBadge = "النسخ المحلي مفعّل",
    notConfiguredTitle = "النسخ الاحتياطي السحابي غير مُعدّ في هذا الإصدار",
    notConfiguredBody = "تبقى جميع بياناتك محفوظة محلياً على هذا الجهاز، ويعمل النسخ الاحتياطي بملف JSON بشكل طبيعي.",
    notConfiguredSetupHint = "للإعداد في نسخة مخصّصة: أضف app/google-services.json وفعّل تسجيل الدخول عبر Google وFirestore (أو اضبط GOOGLE_WEB_CLIENT_ID).",
    signedOutBody = "سجّل الدخول بحساب Google للاحتفاظ بنسخة خاصة وآمنة من مرآبك (الوقود، الصيانة، التأمين، المصاريف والوثائق) واستعادتها على أي هاتف آخر.",
    signInButton = "تسجيل الدخول عبر Google",
    signingInLabel = "جارٍ تسجيل الدخول بحساب Google…",
    signedInAs = "متصل",
    signOutButton = "تسجيل الخروج",
    backupNowButton = "نسخ احتياطي الآن",
    restoreFromGoogleButton = "استعادة من Google",
    syncingLabel = "جارٍ المزامنة…",
    autoBackupTitle = "النسخ التلقائي",
    autoBackupSubtitle = "يزامن تلقائياً في الخلفية عند تعديل البيانات (لا يعطّل العمل دون إنترنت)",
    noCloudBackupYet = "لا توجد نسخة سحابية محفوظة لهذا الحساب بعد.",
    lastSyncFmt = { date, count -> "آخر مزامنة: $date • $count سجل" },
    photosOmittedTag = "تم استثناء الصورة الكبيرة من النسخة السحابية",
    backupSavedFmt = { count -> "تم حفظ النسخة السحابية بنجاح ($count سجل)." },
    backupSavedNoPhotoFmt = { count -> "تم حفظ النسخة السحابية ($count سجل). تم استثناء صورة السكوتر للبقاء ضمن حد 1 ميغابايت، بينما يحتفظ ملف JSON المحلي بها." },
    restoreSuccessFmt = { count -> "تمت استعادة بيانات المرآب من Google ($count سجل)." },
    noCloudBackupFoundMsg = "لم يتم العثور على نسخة احتياطية سحابية لهذا الحساب.",
    payloadTooLargeMsg = "حجم النسخة يتجاوز حد التخزين السحابي (1 ميغابايت). استخدم التصدير المحلي JSON.",
    genericErrorMsg = "تعذر الاتصال بالنسخ الاحتياطي السحابي. تحقق من اتصالك وحاول مجدداً.",
    retryButton = "إعادة المحاولة"
)

private val EnglishCloudStrings = CloudBackupStrings(
    cardTitle = "Google Account & Cloud Backup",
    optionalBadge = "Optional",
    localActiveBadge = "Local backup active",
    notConfiguredTitle = "Cloud backup isn't configured on this build",
    notConfiguredBody = "Your garage stays 100% stored on this device and local JSON export/restore works offline.",
    notConfiguredSetupHint = "Setup for custom builds / forks: add app/google-services.json with Google Sign-In & Firestore enabled (or configure GOOGLE_WEB_CLIENT_ID).",
    signedOutBody = "Sign in with Google to keep a private cloud copy of your scooter logs (fuel/charges, maintenance, insurance, expenses, and documents) and restore on another phone.",
    signInButton = "Sign in with Google",
    signingInLabel = "Signing in with Google…",
    signedInAs = "Signed in",
    signOutButton = "Sign out",
    backupNowButton = "Backup now",
    restoreFromGoogleButton = "Restore from Google",
    syncingLabel = "Syncing…",
    autoBackupTitle = "Auto-backup",
    autoBackupSubtitle = "Syncs quietly in the background after edits (never blocks offline use)",
    noCloudBackupYet = "No cloud backup saved for this account yet.",
    lastSyncFmt = { date, count -> "Last sync: $date • $count records" },
    photosOmittedTag = "Large photo omitted from cloud copy",
    backupSavedFmt = { count -> "Cloud backup saved ($count records)." },
    backupSavedNoPhotoFmt = { count -> "Cloud backup saved ($count records). The large scooter photo was omitted to stay under the 1 MiB cloud limit; local JSON backup still keeps it." },
    restoreSuccessFmt = { count -> "Garage restored from Google ($count records)." },
    noCloudBackupFoundMsg = "No cloud backup found for this Google account yet.",
    payloadTooLargeMsg = "Backup exceeds the 1 MiB cloud document limit. Use local JSON export instead.",
    genericErrorMsg = "Could not reach cloud backup. Check your connection and try again.",
    retryButton = "Retry"
)

fun cloudBackupStringsFor(language: AppLanguage): CloudBackupStrings = when (language) {
    AppLanguage.FR -> FrenchCloudStrings
    AppLanguage.AR -> ArabicCloudStrings
    AppLanguage.EN -> EnglishCloudStrings
}

val cloudBackupStrings: CloudBackupStrings
    @Composable get() = cloudBackupStringsFor(LocalAppStrings.current.language)
