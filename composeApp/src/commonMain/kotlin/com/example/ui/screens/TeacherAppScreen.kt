package com.example.ui.screens

import com.example.compat.*
import kotlinx.coroutines.IO
import androidx.compose.ui.graphics.asImageBitmap
import com.example.ui.DoubleSlips
import com.example.ui.utils.verticalScrollbar
import com.example.ui.utils.uiT
import com.example.ui.utils.uiTf
import com.example.ui.utils.BiText
import com.example.ui.utils.BiTextA
import com.example.ui.utils.BiFr
import com.example.ui.utils.AppLocalization
import com.example.ui.TeacherInfo
import com.example.ui.components.OfficialStampSettingsSection
import com.example.ui.components.OfficialStampVisual
import com.example.ui.components.PaperStampSettingsIcon
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DrawerState
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.text.TextStyle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Switch
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.LedgerColumns
import com.example.ui.ParentWhatsApp
import com.example.ui.components.PrincipalSignatureGateDialog
import com.example.ui.GuardianPhoneField
import com.example.ui.GuardianNoWhatsAppRow
import com.example.ui.GuardianWhatsAppBadge
import com.example.ui.GuardianConfirmDialog
import com.example.ui.ParentShareDialog
import com.example.ui.WaState
import com.example.ui.HtmlReportHelper
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.models.ClassSection
import com.example.data.models.Grade
import com.example.data.models.Student
import com.example.data.models.Subject
import com.example.data.models.sortedByOfficialOrder
import com.example.data.models.ClassSubjectCustomization
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Refresh
import com.example.ui.StudentPerformance
import com.example.ui.TeacherViewModel
import com.example.ui.TermProgress
import com.example.ui.AnnualProgress
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import com.example.ui.theme.*
import java.util.Locale

fun getLevelArabicName(level: Int, lang: String = "ar"): String {
    if (lang == "fr") {
        return when (level) {
            1 -> "1ère Année (AF1)"
            2 -> "2ème Année (AF2)"
            3 -> "3ème Année (AF3)"
            4 -> "4ème Année (AF4)"
            5 -> "5ème Année (AF5)"
            6 -> "6ème Année (AF6)"
            else -> "${level}ème Année"
        }
    }
    return when (level) {
        1 -> "السنة الأولى"
        2 -> "السنة الثانية"
        3 -> "السنة الثالثة"
        4 -> "السنة الرابعة"
        5 -> "السنة الخامسة"
        6 -> "السنة السادسة"
        else -> "السنة $level"
    }
}

@Composable
fun CustomTopAppBar(
    title: @Composable () -> Unit,
    navigationIcon: @Composable (() -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null,
    actions: @Composable (() -> Unit)? = null,
    appLanguage: String = "ar",
    onLanguageToggle: (() -> Unit)? = null
) {
    Surface(
        color = BentoPrimary,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Navigation Menu Drawer Button (☰)
            if (onMenuClick != null) {
                IconButton(onClick = onMenuClick, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Menu,
                        contentDescription = "القائمة الجانبية",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }

            // App Logo Image at the start of the AppBar
            Image(
                painter = painterResource(id = com.example.R.drawable.img_mauritania_emblem),
                contentDescription = "شعار التطبيق",
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(8.dp))

            if (navigationIcon != null) {
                navigationIcon()
                Spacer(modifier = Modifier.width(6.dp))
            }
            Box(modifier = Modifier.weight(1f)) {
                title()
            }
            if (actions != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    actions()
                }
            }
        }
    }
}

@Composable
fun MauritaniaSeal(modifier: Modifier = Modifier) {
    BoxWithConstraints(
        modifier = modifier
            .background(Color(0xFF1B5E20), CircleShape)
            .border(2.dp, Color(0xFFD4AF37), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        val sizePx = minOf(maxWidth, maxHeight)
        val starSize = sizePx * 0.35f
        val crescentSize = sizePx * 0.45f
        val crescentOffset = sizePx * 0.08f
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            // Star
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.Star,
                contentDescription = null,
                tint = Color(0xFFD4AF37),
                modifier = Modifier.size(starSize)
            )
            
            Spacer(modifier = Modifier.height(sizePx * 0.02f))
            
            // Crescent
            Box(
                modifier = Modifier
                    .size(crescentSize)
                    .background(Color(0xFFD4AF37), CircleShape)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(y = -crescentOffset)
                        .background(Color(0xFF1B5E20), CircleShape)
                )
            }
        }
    }
}

private fun isNetworkAvailable(context: android.content.Context): Boolean {
    return try {
        val cm = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager
        if (cm != null) {
            val activeNetwork = cm.activeNetwork
            if (activeNetwork != null) {
                val capabilities = cm.getNetworkCapabilities(activeNetwork)
                capabilities != null && capabilities.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
            } else {
                false
            }
        } else {
            false
        }
    } catch (e: Exception) {
        true
    }
}

@Composable
fun TeacherAppScreen(
    viewModel: TeacherViewModel,
    deepLinkUri: android.net.Uri? = null,
    onDeepLinkConsumed: (() -> Unit)? = null
) {
    val isGlobalLoading by viewModel.isGlobalLoading.collectAsState()
    val loadingMessage by viewModel.loadingMessage.collectAsState()
    val isBackupRestoreLoading by viewModel.isBackupRestoreLoading.collectAsState()
    val driveProgressPercent by viewModel.driveProgressPercent.collectAsState()
    val driveProgressMessage by viewModel.driveProgressMessage.collectAsState()
    val showCancelLogoutButton by viewModel.showCancelLogoutButton.collectAsState()

    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as? android.app.Activity

    // Check Google Play for In-App Updates once per session after main screen loads
    androidx.compose.runtime.LaunchedEffect(Unit) {
        com.example.ui.update.InAppUpdateManager.checkForUpdatesOncePerSession(context)
    }

    // Force Right-to-Left (RTL) Layout Direction specifically for Arabic user audience
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            ) {
                InnerTeacherAppScreenContent(
                    viewModel = viewModel,
                    deepLinkUri = deepLinkUri,
                    onDeepLinkConsumed = onDeepLinkConsumed
                )
            }

            if (isGlobalLoading) {
                // Beautiful and professional loading dialog overlay
                androidx.compose.ui.window.Dialog(
                    onDismissRequest = {},
                    properties = androidx.compose.ui.window.DialogProperties(
                        dismissOnBackPress = false,
                        dismissOnClickOutside = false
                    )
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        modifier = Modifier
                            .width(280.dp)
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 4.dp,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = loadingMessage,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            if (showCancelLogoutButton) {
                                OutlinedButton(
                                    onClick = { viewModel.cancelLogout() },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    BiTextA(ar = uiT("إلغاء الخروج"), fr = BiFr.of("إلغاء الخروج"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            if (isBackupRestoreLoading) {
                UnifiedSyncProgressDialog(
                    progress = driveProgressPercent,
                    progressMessage = driveProgressMessage.ifBlank { "جاري المعالجة..." },
                    isFinished = false,
                    syncSuccess = true,
                    errorMessage = null,
                    onDismiss = {},
                    dialogTitle = "مزامنة ونسخ احتياطي (Google Drive) ☁️"
                )
            }

            // In-App Update Prompt Dialog
            if (com.example.ui.update.InAppUpdateManager.showUpdatePromptDialog) {
                com.example.ui.update.InAppUpdateDialog(
                    onUpdateNow = {
                        if (activity != null) {
                            com.example.ui.update.InAppUpdateManager.startFlexibleUpdate(activity)
                        } else {
                            com.example.ui.update.InAppUpdateManager.openPlayStore(context)
                        }
                    },
                    onLater = {
                        com.example.ui.update.InAppUpdateManager.dismissUpdateDialog()
                    }
                )
            }

            // In-App Update Downloaded Notification Banner
            if (com.example.ui.update.InAppUpdateManager.isUpdateDownloadedState) {
                com.example.ui.update.UpdateDownloadedNotificationCard(
                    onInstallNow = {
                        com.example.ui.update.InAppUpdateManager.completeUpdate()
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp)
                )
            }
        }
    }
}

@Composable
fun UnifiedSyncProgressDialog(
    progress: Int,
    progressMessage: String,
    isFinished: Boolean,
    syncSuccess: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    dialogTitle: String = "تحديث ومزامنة البيانات 🔄☁️"
) {
    LaunchedEffect(isFinished, syncSuccess) {
        if (isFinished && syncSuccess) {
            kotlinx.coroutines.delay(1000)
            onDismiss()
        }
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = { if (isFinished) onDismiss() },
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = dialogTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF1B5E20),
                    textAlign = TextAlign.Center
                )

                if (!isFinished) {
                    CircularProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.size(64.dp),
                        color = Color(0xFF1B5E20),
                        strokeWidth = 6.dp
                    )
                    Text(
                        text = "$progress%",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1B5E20)
                    )
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFF1B5E20)
                    )
                    Text(
                        text = progressMessage,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = BentoText,
                        textAlign = TextAlign.Center
                    )
                } else {
                    if (syncSuccess) {
                        Text("🟢", fontSize = 44.sp)
                        BiText(ar = uiT("100% - تمت المزامنة بنجاح!"), fr = BiFr.of("100% - تمت المزامنة بنجاح!"), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1B5E20), center = true)
                    } else {
                        Text("❌", fontSize = 44.sp)
                        Text(
                            text = errorMessage ?: "حدث خطأ أثناء المزامنة",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFFC62828),
                            textAlign = TextAlign.Center
                        )
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BiTextA(ar = uiT("إغلاق"), fr = BiFr.of("إغلاق"), fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun InnerTeacherAppScreenContent(
    viewModel: TeacherViewModel,
    deepLinkUri: android.net.Uri? = null,
    onDeepLinkConsumed: (() -> Unit)? = null
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()
    val isSyncingCloudData by viewModel.isSyncingCloudData.collectAsState()
    val syncMessage by viewModel.syncMessage.collectAsState()
    val syncUiState by viewModel.syncUiState.collectAsState()

    if (currentUser == null) {
        TeacherLoginSignupScreen(viewModel = viewModel)
    } else {
            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            val scope = rememberCoroutineScope()
            val appLanguage by viewModel.appLanguage.collectAsState()

            val rawClassSections by viewModel.classSections.collectAsState()
            val userEmail = currentUser?.email?.trim()?.lowercase() ?: ""
            val isUserAdmin = userEmail == "elyedalimoctar@gmail.com"
            val receivedVer by viewModel.receivedVersion.collectAsState()
            val classSections = remember(rawClassSections, receivedVer) { rawClassSections.filter { !viewModel.isReceivedClass(it.id) } }
            var showPrincipalInbox by remember { mutableStateOf(false) }
            if (showPrincipalInbox) PrincipalInboxDialog(viewModel = viewModel, onDismiss = { showPrincipalInbox = false })
            val subjects by viewModel.subjects.collectAsState()
            val rawStudents by viewModel.students.collectAsState()
            val students = remember(rawStudents, receivedVer) { val rc = viewModel.receivedClassIds(); if (rc.isEmpty()) rawStudents else rawStudents.filter { it.classId !in rc } }
            val grades by viewModel.grades.collectAsState()
            val customizations by viewModel.customizations.collectAsState()

            val context = LocalContext.current
            val selectedClassId by viewModel.selectedClassId.collectAsState()

            // طلبات التفعيل بالدفع: استماع لحظي للمدير فقط + تنبيه فوري عند وصول طلب جديد
            val pendingPayRequests by viewModel.pendingPayRequests.collectAsState()
            // «طلباتي»: حالة طلبات التفعيل عند المستخدم
            var showMyRequests by remember { mutableStateOf(false) }
            var showBulkActivation by remember { mutableStateOf(false) }
            var bulkClasses by remember { mutableStateOf<List<com.example.data.models.ClassSection>>(emptyList()) }
            if (showBulkActivation) {
                ActivationPaymentDialog(
                    email = userEmail,
                    classes = bulkClasses,
                    initialClassId = 0L,
                    targetTermId = 0,
                    isFinalTermOnly = false,
                    onWhatsApp = {},
                    onDismiss = { showBulkActivation = false },
                    whatsappOnly = true,
                    finalEnabled = viewModel.isFinalTermOnlyFeatureEnabled.collectAsState().value
                )
            }
            val myRequestsUnseen by viewModel.myRequestsUnseen.collectAsState()
            LaunchedEffect(userEmail) {
                if (userEmail.isNotBlank()) viewModel.refreshActivationFromServer()
                if (userEmail.isNotBlank() && PayConfig.newMethodVisible()) viewModel.refreshMyRequests()
            }
            if (showMyRequests && PayConfig.newMethodVisible()) {
                MyRequestsDialog(
                    viewModel = viewModel,
                    email = userEmail,
                    classes = classSections,
                    onDismiss = { showMyRequests = false }
                )
            }
            LaunchedEffect(isUserAdmin) {
                if (isUserAdmin) {
                    viewModel.startPayRequestsListener()
                    AdminPoll.schedule(context)
                    AdminPoll.askBatteryExemptionOnce(context)
                } else {
                    viewModel.stopPayRequestsListener()
                    AdminPoll.cancel(context)
                }
            }
            LaunchedEffect(isUserAdmin) {
                if (isUserAdmin) {
                    viewModel.newPayRequestEvent.collect { r ->
                        AdminPoll.markSeen(context, r.id)
                        AdminAlerts.notifyNewRequest(context, "${r.items.size} قسم · ${r.amountDue} أوقية · ${r.walletName}")
                        Toast.makeText(context, com.example.ui.utils.uiT("🔔 طلب تفعيل جديد ينتظرك"), Toast.LENGTH_LONG).show()
                    }
                }
            }

            var showClassManagerInside by remember { mutableStateOf(false) }
            var showUserGuide by remember { mutableStateOf(false) }
            if (showUserGuide) {
                UserGuideDialog(onDismiss = { markUserGuideSeen(context); showUserGuide = false })
            }
            var targetActivationEmail by remember { mutableStateOf<String?>(null) }
            var targetActivationClassId by remember { mutableStateOf<Long?>(null) }
            var activeActivationRequestId by remember { mutableStateOf<String?>(null) }
            var activeExchangeApprovalRequestId by remember { mutableStateOf<String?>(null) }
            var activeCourseActivationRequestId by remember { mutableStateOf<String?>(null) }
            var activeClassInfoRequestKey by remember { mutableStateOf<String?>(null) }
            var currentOuterTab by remember {
                mutableStateOf(
                    com.example.data.state.LastPlaceStore.getInt(context, "outer_tab")
                        ?.takeIf { it in listOf(0, 2, 3, 4, 5) } ?: 0
                )
            } // 0: Portal, 2: Teacher Exchange, 3: About, 4: Legislation, 5: Course
            LaunchedEffect(com.example.CiNav.outerTab) { com.example.CiNav.outerTab?.let { currentOuterTab = it } }
            LaunchedEffect(currentOuterTab) {
                com.example.data.state.LastPlaceStore.putInt(context, "outer_tab", currentOuterTab)
            }

            var isNotificationsOpen by remember { mutableStateOf(false) }
            val localNotifs by viewModel.localNotifications.collectAsState()
            val notificationsList = remember(localNotifs) {
                localNotifs.map { n ->
                    mapOf<String, Any>(
                        "notificationId" to n.id.toString(),
                        "title" to n.title,
                        "message" to n.message,
                        "read" to n.isRead,
                        "createdAt" to n.createdAt
                    )
                }
            }
            val unreadCount = remember(notificationsList) { notificationsList.count { !(it["read"] as? Boolean ?: false) } }

            val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
            ) { isGranted -> }

            val driveConsentLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                contract = androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
            ) { _ ->
                viewModel.performAutoDriveBackup(0L)
            }

            val pendingDriveConsent by viewModel.pendingDriveConsentIntent.collectAsState()

            LaunchedEffect(pendingDriveConsent) {
                val consentIntent = pendingDriveConsent
                if (consentIntent != null) {
                    viewModel.clearPendingDriveConsentIntent()
                    try {
                        driveConsentLauncher.launch(consentIntent)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }

            LaunchedEffect(currentUser?.uid) {
                if (currentUser?.uid != null) {
                    kotlinx.coroutines.delay(2000)
                    viewModel.performAutoRestoreIfEmpty { lastSyncDate ->
                        android.widget.Toast.makeText(
                            context,
                            com.example.ui.utils.uiT("تمت استعادة بياناتك من Google Drive ✅\nآخر مزامنة: $lastSyncDate"),
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }

            LaunchedEffect(currentUser?.uid) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    if (androidx.core.content.ContextCompat.checkSelfPermission(
                            context,
                            android.Manifest.permission.POST_NOTIFICATIONS
                        ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                    ) {
                        permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }

            val logoutConflict by viewModel.logoutConflictMessage.collectAsState()
            if (logoutConflict != null) {
                AlertDialog(
                    onDismissRequest = { viewModel.clearLogoutConflictMessage() },
                    title = {
                        BiTextA(ar = uiT("تعذّر حفظ نسختك ⚠️"), fr = BiFr.of("تعذّر حفظ نسختك ⚠️"), fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                    },
                    text = {
                        Column(modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = logoutConflict ?: "",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = uiT("إن خرجت الآن فستُمحى بيانات هذا الجهاز، وسيضيع منها كل ما لم يُرفع."),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD32F2F)
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                viewModel.clearLogoutConflictMessage()
                                viewModel.signOutTeacher()
                            }
                        ) {
                            BiTextA(ar = uiT("خروج على كل حال"), fr = BiFr.of("خروج على كل حال"), color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { viewModel.clearLogoutConflictMessage() }
                        ) {
                            BiTextA(ar = uiT("إلغاء"), fr = BiFr.of("إلغاء"), fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            val appLifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
            DisposableEffect(appLifecycleOwner) {
                val appObserver = androidx.lifecycle.LifecycleEventObserver { _, event ->
                    if (event == androidx.lifecycle.Lifecycle.Event.ON_START) {
                        viewModel.startNetworkWatcher()
                    }
                    if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                        viewModel.performAutoDriveBackup()
                        try {
                            viewModel.resendUnsyncedClasses()
                            viewModel.syncPendingExchangePosts()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                    if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) {
                        viewModel.performAutoDriveBackup(300000L)
                        // على الآيفون: لا يوجد WorkManager؛ النسخ الاحتياطي يتمّ عند مغادرة التطبيق (السطر أعلاه)
                    }
                }
                appLifecycleOwner.lifecycle.addObserver(appObserver)
                onDispose {
                    viewModel.stopNetworkWatcher()
                    appLifecycleOwner.lifecycle.removeObserver(appObserver)
                }
            }

            LaunchedEffect(deepLinkUri, currentUser) {
                val uri = deepLinkUri ?: return@LaunchedEffect

                if ((uri.host == "diftar-almoaalim.web.app" || uri.host == "daftarmeallim.app") && uri.path?.startsWith("/course-activate") == true) {
                    val courseReqId = uri.lastPathSegment
                    if (!courseReqId.isNullOrBlank()) {
                        activeCourseActivationRequestId = courseReqId
                        onDeepLinkConsumed?.invoke()
                        return@LaunchedEffect
                    }
                }

                if (uri.host == "diftar-almoaalim.web.app" && uri.path?.startsWith("/activate-class-info") == true) {
                    val infoKey = uri.lastPathSegment
                    if (!infoKey.isNullOrBlank()) {
                        // ننتظر تحميل المستخدم؛ وغير المدير يُرفض فتحه بصمت دون أي رسالة
                        if (currentUser == null) return@LaunchedEffect
                        if (currentUser?.email?.trim()?.lowercase() == "elyedalimoctar@gmail.com") {
                            activeClassInfoRequestKey = infoKey
                        }
                        onDeepLinkConsumed?.invoke()
                        return@LaunchedEffect
                    }
                }

                if (uri.host == "diftar-almoaalim.web.app" && uri.path?.startsWith("/activate") == true) {
                    val reqId = uri.lastPathSegment
                    if (!reqId.isNullOrBlank()) {
                        if (reqId.contains("_pay_wa_") && currentUser == null) return@LaunchedEffect
                        activeActivationRequestId = reqId
                        onDeepLinkConsumed?.invoke()
                        return@LaunchedEffect
                    }
                }

                if ((uri.host == "diftar-almoaalim.web.app" || uri.host == "daftarmeallim.app") && uri.path?.startsWith("/exchange-approve") == true) {
                    val reqId = uri.lastPathSegment
                    if (!reqId.isNullOrBlank()) {
                        activeExchangeApprovalRequestId = reqId
                        onDeepLinkConsumed?.invoke()
                        return@LaunchedEffect
                    }
                }

                val isActivationLink = (uri.host == "daftarmeallim.app" && uri.path?.startsWith("/activate") == true) ||
                        (uri.scheme == "daftarmeallim")

                if (isActivationLink) {
                    val email = uri.getQueryParameter("email")
                    val classId = uri.getQueryParameter("classId")?.toLongOrNull()

                    if (!email.isNullOrBlank() || classId != null) {
                        val loggedInEmail = currentUser?.email?.trim()?.lowercase() ?: ""
                        val isAdminUser = loggedInEmail == "elyedalimoctar@gmail.com"

                        if (currentUser != null && !isAdminUser) {
                            // User is NOT Admin -> Deny access!
                            android.widget.Toast.makeText(
                                context,
                                com.example.ui.utils.uiT("⛔ عذراً! هذا الرابط مخصص لمدير الأقسام فقط (elyedalimoctar@gmail.com).\nحسابك الحالي ليس له صلاحية مدير الأقسام."),
                                android.widget.Toast.LENGTH_LONG
                            ).show()
                            onDeepLinkConsumed?.invoke()
                        } else if (isAdminUser) {
                            // User IS Admin -> Open Admin Section activation view directly!
                            targetActivationEmail = email
                            targetActivationClassId = classId
                            showClassManagerInside = true
                            val targetInfo = if (!email.isNullOrBlank()) "المعلم: $email" else "القسم رقم: $classId"
                            android.widget.Toast.makeText(
                                context,
                                com.example.ui.utils.uiT("✨ تم التوجيه التلقائي لوجهة مدير الأقسام لتفعيل $targetInfo"),
                                android.widget.Toast.LENGTH_LONG
                            ).show()
                            onDeepLinkConsumed?.invoke()
                        }
                    }
                }
            }

            var showDrawerProfile by remember { mutableStateOf(false) }
            AccountProfileDialogs(viewModel, showDrawerProfile) { showDrawerProfile = false }
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = true,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = Color.White,
                        drawerShape = RoundedCornerShape(topEnd = 0.dp, bottomEnd = 0.dp, topStart = 24.dp, bottomStart = 24.dp),
                        modifier = Modifier.width(310.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            // Header Box with Gradient (الضغط عليه يفتح «معلوماتي الشخصية والحساب»)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showDrawerProfile = true }
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(BentoPrimary, BentoSecondary)
                                        )
                                    )
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(34.dp)) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Default.Person, contentDescription = "المعلم", tint = BentoPrimary, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                        Column {
                                            Text("دفتر المعلم", fontWeight = FontWeight.Black, fontSize = 15.sp, color = Color.White)
                                            Text(
                                                text = currentUser?.displayName?.ifBlank { "المعلم المحترم" } ?: "المعلم المحترم",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = Color.White.copy(alpha = 0.9f)
                                            )
                                        }
                                    }

                                    Surface(
                                        color = Color.White.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isUserAdmin) Icons.Default.AdminPanelSettings else Icons.Default.VerifiedUser,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = if (isUserAdmin) "مشرف النظام الرئيسي 👑" else (currentUser?.email ?: "معلم معتمد 🏅"),
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = AppLocalization.tr("menu", "القائمة الجانبية للتطبيق 📌", appLanguage) + (if (BiFr.enabled) "  ·  Menu de l'application" else ""),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = BentoPrimaryDesc,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // 1. Home / Classes (الصفحة الرئيسية والأقسام)
                            NavigationDrawerItem(
                                label = { com.example.ui.utils.BiText(ar = "الصفحة الرئيسية والأقسام 🏫", fontWeight = FontWeight.Bold, fontSize = 13.sp, frSize = 9.sp) },
                                selected = selectedClassId == null && currentOuterTab == 0 && !showClassManagerInside,
                                onClick = {
                                    viewModel.selectClass(null)
                                    showClassManagerInside = false
                                    currentOuterTab = 0
                                    scope.launch { drawerState.close() }
                                },
                                icon = { Icon(Icons.Default.Home, contentDescription = null, tint = BentoPrimary) },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                            )

                            // 3. Teacher Exchange (Between Wilayas) (تبادلات المعلمين بين الولايات)
                            NavigationDrawerItem(
                                label = {
                                    com.example.ui.utils.BiText(
                                        ar = "تبادلات المعلمين (بين الولايات) 🤝",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        frSize = 9.sp
                                    )
                                },
                                selected = selectedClassId == null && currentOuterTab == 2 && !showClassManagerInside,
                                onClick = {
                                    viewModel.selectClass(null)
                                    showClassManagerInside = false
                                    currentOuterTab = 2
                                    scope.launch { drawerState.close() }
                                },
                                icon = { Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = BentoPrimary) },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                            )

                            // 3.6. Competition Course (دورة تحضير مسابقات المعلمين)
                            NavigationDrawerItem(
                                label = {
                                    com.example.ui.utils.BiText(
                                        ar = "دورة تحضير مسابقات المعلمين 🎓",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        frSize = 9.sp
                                    )
                                },
                                selected = selectedClassId == null && currentOuterTab == 5 && !showClassManagerInside,
                                onClick = {
                                    viewModel.selectClass(null)
                                    showClassManagerInside = false
                                    currentOuterTab = 5
                                    scope.launch { drawerState.close() }
                                },
                                icon = { Icon(Icons.Default.School, contentDescription = null, tint = BentoPrimary) },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                            )

                            // 3.5. School Legislation (التشريع المدرسي)
                            NavigationDrawerItem(
                                label = {
                                    com.example.ui.utils.BiText(
                                        ar = "التشريع المدرسي ⚖️",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        frSize = 9.sp
                                    )
                                },
                                selected = selectedClassId == null && currentOuterTab == 4 && !showClassManagerInside,
                                onClick = {
                                    viewModel.selectClass(null)
                                    showClassManagerInside = false
                                    currentOuterTab = 4
                                    scope.launch { drawerState.close() }
                                },
                                icon = { Icon(Icons.Default.Assignment, contentDescription = null, tint = BentoPrimary) },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                            )

                            // 4. About App (حول التطبيق)
                            NavigationDrawerItem(
                                label = {
                                    com.example.ui.utils.BiText(
                                        ar = "حول التطبيق ℹ️",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        frSize = 9.sp
                                    )
                                },
                                selected = selectedClassId == null && currentOuterTab == 3 && !showClassManagerInside,
                                onClick = {
                                    viewModel.selectClass(null)
                                    showClassManagerInside = false
                                    currentOuterTab = 3
                                    scope.launch { drawerState.close() }
                                },
                                icon = { Icon(Icons.Default.Info, contentDescription = null, tint = BentoPrimary) },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                            )

                            // كتبي: فتح موقع الكتب المدرسية في المتصفح
                            val koutoubiContext = LocalContext.current
                            NavigationDrawerItem(
                                label = {
                                    com.example.ui.utils.BiText(
                                        ar = "موقع كتبي (المعهد التربوي الوطني) 🌐",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        frSize = 9.sp
                                    )
                                },
                                selected = false,
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    try {
                                        val intent = android.content.Intent(
                                            android.content.Intent.ACTION_VIEW,
                                            android.net.Uri.parse("https://koutoubi.mr/")
                                        )
                                        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                        koutoubiContext.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(koutoubiContext, com.example.ui.utils.uiT("تعذر فتح الرابط"), Toast.LENGTH_SHORT).show()
                                    }
                                },
                                icon = { Icon(Icons.Default.Book, contentDescription = null, tint = BentoPrimary) },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 16.dp),
                                color = BentoGrayOutline.copy(alpha = 0.5f)
                            )

                            // زر تبديل اللغة (العربية / الفرنسية) أعلى المزامنة
                            LanguageToggleChip(
                                onChange = { viewModel.setBilingual(it) },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )

                            // Google Drive Direct Sync Info in Drawer
                            val lastDriveTime by viewModel.lastDriveBackupTime.collectAsState()
                            val formattedDriveTimeStr = if (lastDriveTime > 0) {
                                val sdf = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.US)
                                sdf.format(java.util.Date(lastDriveTime))
                            } else "لم تتم المزامنة بعد"

                            val connectedDevices = remember(lastDriveTime) {
                                try {
                                    val p = context.getSharedPreferences("teacher_settings_prefs", android.content.Context.MODE_PRIVATE)
                                    val raw = p.getString("drive_devices_list", null)
                                    if (raw.isNullOrBlank()) {
                                        emptyList()
                                    } else {
                                        val arr = org.json.JSONArray(raw)
                                        val out = mutableListOf<Triple<String, String, Long>>()
                                        for (i in 0 until arr.length()) {
                                            val o = arr.getJSONObject(i)
                                            val id = o.optString("deviceId", "")
                                            if (id.isBlank()) continue
                                            out.add(Triple(id, o.optString("deviceName", ""), o.optLong("lastSyncAt", 0L)))
                                        }
                                        out.toList()
                                    }
                                } catch (e: Exception) {
                                    emptyList()
                                }
                            }

                            val thisDeviceId = remember {
                                try {
                                    android.provider.Settings.Secure.getString(
                                        context.contentResolver,
                                        android.provider.Settings.Secure.ANDROID_ID
                                    ) ?: ""
                                } catch (e: Exception) {
                                    ""
                                }
                            }

                            Surface(
                                color = Color(0xFFF1F8E9),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFF2E7D32).copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("☁️", fontSize = 16.sp)
                                        BiText(ar = uiT("مزامنة Google Drive المباشرة"), fr = BiFr.of("مزامنة Google Drive المباشرة"), fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp, color = Color(0xFF1B5E20))
                                        Spacer(Modifier.weight(1f))
                                        var showSyncGuide by remember { mutableStateOf(false) }
                                        if (showSyncGuide) UserGuideDialog(onDismiss = { showSyncGuide = false }, section = "sync")
                                        SmallGuideButton(onClick = { showSyncGuide = true })
                                    }
                                    BiText(ar = uiTf("آخر مزامنة: {0}", formattedDriveTimeStr), fr = BiFr.f("آخر مزامنة: {0}", formattedDriveTimeStr), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF33691E))
                                    val driveProblem by viewModel.driveSyncProblem.collectAsState()
                                    driveProblem?.let {
                                        Text(
                                            text = it,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFB26A00)
                                        )
                                    }

                                    val otherDevices = connectedDevices.filter { it.first != thisDeviceId }
                                    var showSyncWarn by remember { mutableStateOf(false) }
                                    val doManualSync = {
                                        viewModel.manualDriveSync(force = true) { msg ->
                                            Toast.makeText(context, com.example.ui.utils.uiT(msg), Toast.LENGTH_LONG).show()
                                        }
                                    }
                                    Button(
                                        onClick = { if (otherDevices.isNotEmpty()) showSyncWarn = true else doManualSync() },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        BiTextA(ar = uiT("🔄 مزامنة الآن"), fr = BiFr.of("🔄 مزامنة الآن"), color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                    if (showSyncWarn) {
                                        val names = otherDevices.joinToString("، ") { if (it.second.isBlank()) "جهاز غير معروف" else it.second }
                                        AlertDialog(
                                            onDismissRequest = { showSyncWarn = false },
                                            title = { Text("تنبيه قبل المزامنة ⚠️", fontWeight = FontWeight.Bold) },
                                            text = {
                                                Text(
                                                    "يوجد هاتف آخر على هذا الحساب: $names\n\n" +
                                                    "ستُرفع الآن بيانات هذا الهاتف إلى Drive. وإذا قام الهاتف الآخر بالمزامنة بعد ذلك فستصله هذه البيانات وتحل محل بياناته.\n\n" +
                                                    "تأكد أن هذا الهاتف هو الأحدث.",
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                            },
                                            confirmButton = {
                                                TextButton(onClick = { showSyncWarn = false; doManualSync() }) {
                                                    Text("متابعة المزامنة", fontWeight = FontWeight.Bold)
                                                }
                                            },
                                            dismissButton = {
                                                TextButton(onClick = { showSyncWarn = false }) { Text("إلغاء") }
                                            }
                                        )
                                    }

                                    if (connectedDevices.isNotEmpty()) {
                                        HorizontalDivider(color = Color(0xFF2E7D32).copy(alpha = 0.2f))
                                        BiText(ar = uiT("الأجهزة المتصلة بهذا الحساب:"), fr = BiFr.of("الأجهزة المتصلة بهذا الحساب:"), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1B5E20))
                                        connectedDevices.forEach { dev ->
                                            val isThisDevice = dev.first == thisDeviceId
                                            val shownName = if (dev.second.isBlank()) "جهاز غير معروف" else dev.second
                                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                                Text(
                                                    text = if (isThisDevice) "📱 $shownName (هذا الجهاز)" else "📱 $shownName",
                                                    fontSize = 9.5.sp,
                                                    fontWeight = if (isThisDevice) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                    color = Color(0xFF1B5E20)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (PayConfig.newMethodVisible()) NavigationDrawerItem(
                                label = { Text("التفعيل 🔓" + (if (myRequestsUnseen > 0) "  🔴 $myRequestsUnseen" else ""), fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = BentoPrimary) },
                                selected = false,
                                onClick = {
                                    showMyRequests = true
                                    scope.launch { drawerState.close() }
                                },
                                icon = { Icon(Icons.Default.Settings, contentDescription = null, tint = BentoPrimary) },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                            )

                            if (isUserAdmin) {
                                NavigationDrawerItem(
                                    label = { Text(AppLocalization.tr("class_manager_admin", "لوحة تسيير مدير الأقسام 👑", appLanguage) + (if (pendingPayRequests.isNotEmpty()) "  🔴 ${pendingPayRequests.size}" else ""), fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF1B5E20)) },
                                    selected = showClassManagerInside,
                                    onClick = {
                                        showClassManagerInside = true
                                        scope.launch { drawerState.close() }
                                    },
                                    icon = { Icon(Icons.Default.Settings, contentDescription = null, tint = Color(0xFF1B5E20)) },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                                )
                            }

                            Spacer(modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.height(16.dp))

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = BentoGrayOutline.copy(alpha = 0.5f)
                            )

                            // Footer: Logout & Login
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (currentUser != null) {
                                    // زر تسجيل الخروج نُقل إلى نافذة «معلوماتي الشخصية والحساب»
                                } else {
                                    Button(
                                        onClick = {
                                            scope.launch { drawerState.close() }
                                            viewModel.signOutTeacher()
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20), contentColor = Color.White),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        BiText(ar = uiT("تسجيل الدخول 🔑"), fr = BiFr.of("تسجيل الدخول 🔑"), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }

                                Text(
                                    text = AppLocalization.tr("app_footer_copyright", "دفتر المعلم - v2.5\nجميع الحقوق محفوظة © المطور: المختار اليدالي", appLanguage),
                                    fontSize = 10.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            ) {

            if (activeCourseActivationRequestId != null) {
                val isCourseLinkOwner = currentUser?.email?.trim()?.lowercase() == "elyedalimoctar@gmail.com"
                if (!isCourseLinkOwner) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("🔒", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        BiText(ar = uiT("هذه الصفحة مخصصة لمدير الأقسام فقط."), fr = BiFr.of("هذه الصفحة مخصصة لمدير الأقسام فقط."), fontWeight = FontWeight.Bold, fontSize = 16.sp, center = true)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { activeCourseActivationRequestId = null }) {
                            BiTextA(ar = uiT("إغلاق والعودة"), fr = BiFr.of("إغلاق والعودة"))
                        }
                    }
                } else {
                    CourseActivationAdminView(
                        requestId = activeCourseActivationRequestId!!,
                        onClose = { activeCourseActivationRequestId = null }
                    )
                }
            } else
            if (activeClassInfoRequestKey != null) {
                ClassInfoRequestLinkView(
                    requestKey = activeClassInfoRequestKey!!,
                    viewModel = viewModel,
                    currentUser = currentUser,
                    onClose = { activeClassInfoRequestKey = null }
                )
            } else
            if (activeActivationRequestId != null || activeExchangeApprovalRequestId != null) {
                val isLinkOwner = currentUser?.email?.trim()?.lowercase() == "elyedalimoctar@gmail.com"
                if (!isLinkOwner) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("🔒", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        BiText(ar = uiT("هذه الصفحة مخصصة لمدير الأقسام فقط."), fr = BiFr.of("هذه الصفحة مخصصة لمدير الأقسام فقط."), fontWeight = FontWeight.Bold, fontSize = 16.sp, center = true)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = {
                            activeActivationRequestId = null
                            activeExchangeApprovalRequestId = null
                        }) {
                            BiTextA(ar = uiT("إغلاق والعودة"), fr = BiFr.of("إغلاق والعودة"))
                        }
                    }
                } else if (activeActivationRequestId != null) {
                    SingleRequestActivationView(
                        requestId = activeActivationRequestId!!,
                        viewModel = viewModel,
                        currentUser = currentUser,
                        onClose = { activeActivationRequestId = null }
                    )
                } else {
                    ExchangeRequestApprovalView(
                        requestId = activeExchangeApprovalRequestId!!,
                        viewModel = viewModel,
                        currentUser = currentUser,
                        onClose = { activeExchangeApprovalRequestId = null }
                    )
                }
            } else if (isNotificationsOpen) {
                NotificationsListScreen(
                    notifications = notificationsList,
                    onClose = { isNotificationsOpen = false },
                    onMarkAsRead = { notifId ->
                        notifId.toLongOrNull()?.let { id ->
                            viewModel.markNotificationRead(id)
                        }
                    },
                    onMarkAllAsRead = {
                        viewModel.markAllNotificationsRead()
                    },
                    onDeleteAll = {
                        viewModel.deleteAllNotifications()
                    }
                )
            } else if (showClassManagerInside) {
                val email = currentUser?.email ?: ""
                val isAdmin = email.trim().lowercase() == "elyedalimoctar@gmail.com"
                SubjectsTab(
                    viewModel = viewModel,
                    subjects = subjects,
                    bypassLogin = isAdmin,
                    targetEmail = targetActivationEmail,
                    targetClassId = targetActivationClassId,
                    onClose = {
                        showClassManagerInside = false
                        targetActivationEmail = null
                        targetActivationClassId = null
                    }
                )
            } else {

            val resolvedSubjects = remember(selectedClassId, subjects, customizations, classSections) {
                val activeClass = classSections.find { it.id == selectedClassId }
                val list = if (activeClass == null) {
                    subjects
                } else {
                    val targetLevel = activeClass.level
                    viewModel.buildClassSubjects(selectedClassId ?: 0L, targetLevel, subjects, customizations)
                }
                list.sortedByOfficialOrder()
            }

            // Outer selections state
            var selectedYear by remember { mutableStateOf<String?>(null) }
            var showCreateClassDialogOuter by remember { mutableStateOf(false) }

            // زر الرجوع في الهاتف: يتراجع خطوة واحدة بدل الخروج من التطبيق.
            // الترتيب من الأعمق إلى الأعم؛ والشاشات الداخلية تسجّل معالجها بعد هذا فتأخذ الأولوية عليه.
            androidx.activity.compose.BackHandler(
                enabled = drawerState.currentValue == DrawerValue.Open ||
                    activeCourseActivationRequestId != null ||
                    activeClassInfoRequestKey != null ||
                    activeActivationRequestId != null ||
                    activeExchangeApprovalRequestId != null ||
                    isNotificationsOpen ||
                    showClassManagerInside ||
                    selectedClassId != null ||
                    currentOuterTab != 0 ||
                    selectedYear != null
            ) {
                when {
                    drawerState.currentValue == DrawerValue.Open -> scope.launch { drawerState.close() }
                    activeCourseActivationRequestId != null -> activeCourseActivationRequestId = null
                    activeClassInfoRequestKey != null -> activeClassInfoRequestKey = null
                    activeActivationRequestId != null || activeExchangeApprovalRequestId != null -> {
                        activeActivationRequestId = null
                        activeExchangeApprovalRequestId = null
                    }
                    isNotificationsOpen -> isNotificationsOpen = false
                    showClassManagerInside -> showClassManagerInside = false
                    selectedClassId != null -> viewModel.selectClass(null)
                    currentOuterTab != 0 -> currentOuterTab = 0
                    selectedYear != null -> selectedYear = null
                }
            }

            if (selectedClassId == null || viewModel.isReceivedClass(selectedClassId)) {
                // Outer Layout: Year & Section Selection stage
                val registeredYears = remember(classSections) {
                    val currentYear = viewModel.getAutomaticAcademicYear()
                    classSections.map { it.academicYear.ifBlank { "2025-2026" } }
                        .distinct()
                        .sortedWith { y1, y2 ->
                            when {
                                y1 == currentYear && y2 != currentYear -> -1
                                y1 != currentYear && y2 == currentYear -> 1
                                else -> y2.compareTo(y1)
                            }
                        }
                }

                // If year is selected but doesn't exist anymore (deleted class), clear selection
                LaunchedEffect(registeredYears) {
                    if (selectedYear != null && !registeredYears.contains(selectedYear)) {
                        selectedYear = null
                    }
                }

                Scaffold(
                    topBar = {
                      Column {
                        CustomTopAppBar(
                            appLanguage = appLanguage,
                            title = {
                                val outerTitleAr = when (currentOuterTab) {
                                    2 -> "تبادل المعلمين (بين الولايات) 🤝"
                                    3 -> "حول التطبيق ℹ️"
                                    4 -> "التشريع المدرسي ⚖️"
                                    5 -> "دورة تحضير مسابقات المعلمين 🎓"
                                    else -> if (selectedYear == null) "دفتر المعلم - اختيار السنة الدراسية 📅" else "السنة الدراسية: $selectedYear 🏫"
                                }
                                val outerTitleFr = if (currentOuterTab == 0 && selectedYear != null) "Année scolaire : $selectedYear" else com.example.ui.utils.BiFr.of(outerTitleAr)
                                com.example.ui.utils.BiText(
                                    ar = outerTitleAr,
                                    fr = outerTitleFr,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 17.sp,
                                    frSize = 11.sp,
                                    color = Color.White
                                )
                            },
                            onMenuClick = { scope.launch { drawerState.open() } },
                            navigationIcon = {
                                if (selectedYear != null && currentOuterTab == 0) {
                                    IconButton(onClick = { selectedYear = null }) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = AppLocalization.tr("back", "رجوع", appLanguage), tint = Color.White)
                                    }
                                } else if (currentOuterTab != 0) {
                                    IconButton(onClick = { currentOuterTab = 0 }) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = AppLocalization.tr("back", "رجوع", appLanguage), tint = Color.White)
                                    }
                                }
                            },
                            actions = {
                                IconButton(onClick = { isNotificationsOpen = true }) {
                                    Box {
                                        Icon(
                                            imageVector = Icons.Default.Notifications,
                                            contentDescription = "الإشعارات",
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        if (unreadCount > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .offset(x = 4.dp, y = (-4).dp)
                                                    .background(Color.Red, CircleShape)
                                                    .size(16.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = unreadCount.toString(),
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        )
                      }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                        MaterialTheme.colorScheme.background
                                    )
                                )
                            )
                    ) {
                        if (currentOuterTab == 2) {
                            TeacherExchangeScreen(viewModel = viewModel, isInterMoughataaMode = false)
                        } else if (currentOuterTab == 3) {
                            AboutAppScreen(appLanguage = appLanguage)
                        } else if (currentOuterTab == 4) {
                            SchoolLegislationScreen(context = context, appLanguage = appLanguage)
                        } else if (currentOuterTab == 5) {
                            CourseScreen()
                        } else {
                            if (selectedYear == null) {
                            // SHOW REGISTERED ACADEMIC YEARS
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                item {
                                    BentoDashboard(
                                        viewModel = viewModel,
                                        classSections = classSections,
                                        allStudents = students,
                                        showStats = false
                                    )
                                }
                                item {
                                    PrincipalInboxButton(viewModel = viewModel, onClick = { showPrincipalInbox = true })
                                }

                                item {
                                }

                                if (currentUser?.email?.trim()?.lowercase() == "elyedalimoctar@gmail.com") {
                                    item {
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { showClassManagerInside = true }
                                                .border(2.dp, Color(0xFF1B5E20), RoundedCornerShape(24.dp)),
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                                            shape = RoundedCornerShape(24.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(20.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(52.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(0xFF1B5E20)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Settings,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(28.dp)
                                                    )
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    com.example.ui.utils.BiText(
                                                        ar = "لوحة تسيير مدير الأقسام 🛠️",
                                                        fontSize = 16.sp,
                                                        frSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF1B5E20)
                                                    )
                                                    Text(
                                                        text = uiT("مرحباً بك يا مدير الأقسام! اضغط هنا لإدارة الأقسام وتسيير المواد."),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = Color(0xFF2E7D32)
                                                    )
                                                }
                                                Icon(
                                                    imageVector = Icons.Default.ArrowForward,
                                                    contentDescription = null,
                                                    tint = Color(0xFF1B5E20)
                                                )
                                            }
                                        }
                                    }
                                }

                                item {
                                    var showHomeGuide2 by remember { mutableStateOf(false) }
                                    if (showHomeGuide2) UserGuideDialog(onDismiss = { showHomeGuide2 = false }, section = "home")
                                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.weight(1f)) {
                                            com.example.ui.utils.BiText(
                                                ar = "اختر السنة الدراسية للعمل عليها 📅",
                                                fontSize = 16.sp,
                                                frSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = BentoText
                                            )
                                        }
                                    }
                                }

                                if (registeredYears.isEmpty()) {
                                    item {
                                        EmptyStateCard(
                                            title = AppLocalization.tr("no_academic_years_yet", "لا توجد سنوات دراسية مسجلة بعد", appLanguage),
                                            description = AppLocalization.tr("no_academic_years_desc", "اضغط على زر الإضافة (+) العائم أسفل الشاشة لإنشاء أول قسم دراسي والبدء فوراً.", appLanguage)
                                        )
                                    }
                                } else {
                                    items(registeredYears) { year ->
                                        val countInYear = classSections.count { (it.academicYear.ifBlank { "2025-2026" }) == year }
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { selectedYear = year }
                                                .border(1.dp, BentoGrayOutline, RoundedCornerShape(20.dp)),
                                            colors = CardDefaults.cardColors(containerColor = Color.White),
                                            shape = RoundedCornerShape(20.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(18.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    modifier = Modifier.weight(1f),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(44.dp)
                                                            .clip(CircleShape)
                                                            .background(BentoSecondaryContainer),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(Icons.Default.Book, contentDescription = null, tint = BentoSecondary)
                                                    }
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            com.example.ui.utils.BiText(
                                                                ar = "العام الدراسي: $year",
                                                                fr = "Année scolaire : $year",
                                                                fontSize = 16.sp,
                                                                frSize = 11.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = BentoText,
                                                                modifier = Modifier.weight(1f, fill = false)
                                                            )
                                                            if (year == viewModel.getAutomaticAcademicYear()) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .background(Color(0xFFE8F5E9), RoundedCornerShape(6.dp))
                                                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Row(
                                                                        verticalAlignment = Alignment.CenterVertically,
                                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                                    ) {
                                                                        Box(
                                                                            modifier = Modifier
                                                                                .size(6.dp)
                                                                                .clip(CircleShape)
                                                                                .background(Color(0xFF4CAF50))
                                                                        )
                                                                        com.example.ui.utils.BiText(
                                                                            ar = "جارية",
                                                                            fontSize = 10.sp,
                                                                            frSize = 8.sp,
                                                                            color = Color(0xFF2E7D32),
                                                                            fontWeight = FontWeight.Bold,
                                                                            maxLines = 1
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }
                                                        com.example.ui.utils.BiText(
                                                            ar = "$countInYear أقسام دراسية مسجلة",
                                                            fr = "$countInYear classes enregistrées",
                                                            fontSize = 12.sp,
                                                            frSize = 9.sp,
                                                            color = BentoPrimaryDesc
                                                        )
                                                    }
                                                }
                                                Icon(Icons.Default.ArrowForward, contentDescription = null, tint = BentoPrimaryDesc)
                                            }
                                        }
                                    }
                                }

                                item {
                                    AppFooter()
                                }
                                item {
                                    Spacer(modifier = Modifier.height(80.dp))
                                }
                            }
                        } else {
                            // SHOW CLASSES FOR THE SELECTED YEAR
                            val yearClasses = classSections.filter { (it.academicYear.ifBlank { "2025-2026" }) == selectedYear }
                            val yearStudents = students.filter { student -> yearClasses.any { it.id == student.classId } }
                            var showDirectorDocs by remember { mutableStateOf(false) }
                            if (showDirectorDocs && yearClasses.isNotEmpty()) {
                                DirectorDocsDialog(yearClasses, viewModel, onDismiss = { showDirectorDocs = false })
                            }

                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                item {
                                    var showHomeGuide by remember { mutableStateOf(false) }
                                    if (showHomeGuide) UserGuideDialog(onDismiss = { showHomeGuide = false }, section = "home")
                                    PrincipalInboxButton(viewModel = viewModel, onClick = { showPrincipalInbox = true })
                                    Spacer(Modifier.height(8.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (yearClasses.isNotEmpty()) {
                                            Button(onClick = { showDirectorDocs = true }, modifier = Modifier.weight(1f)) {
                                                Text("🗂️ وثائق المدير", fontWeight = FontWeight.Bold)
                                            }
                                        } else {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }

                                item {
                                    StudentAndClassesStatsCard(
                                        classSections = yearClasses,
                                        allStudents = yearStudents,
                                        appLanguage = appLanguage
                                    )
                                }

                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = uiTf("الأقسام المسجلة لعام {0} ({1})", selectedYear, yearClasses.size),
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.weight(1f),
                                            fontWeight = FontWeight.Bold,
                                            color = BentoText
                                        )
                                        if (yearClasses.size > 2 && yearClasses.any { c ->
                                                // الفصل الأخير بديلٌ عن الثاني والثالث (لا يُجمع معهما): إن فُعّل فلا شيء ناقص
                                                !c.isActivationExpired() && c.isSyncedToServer && !c.isTermUnlocked(4) &&
                                                    (!c.isTermUnlocked(2) || !c.isTermUnlocked(3))
                                            }) {
                                            Button(
                                                onClick = { bulkClasses = yearClasses; showBulkActivation = true },
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                                shape = RoundedCornerShape(12.dp)
                                            ) { Text("تفعيل جماعي 🔓", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                                        }
                                    }
                                }

                                if (yearClasses.isEmpty()) {
                                    item {
                                        EmptyStateCard(
                                            title = "لا توجد أقسام مسجلة لهذا العام",
                                            description = "انقر على زر \"إنشاء قسم\" بالأسفل لإضافة فصل دراسي مسجل في هذا العام."
                                        )
                                    }
                                } else {
                                    items(yearClasses) { section ->
                                        val studentCount = students.count { it.classId == section.id }
                                        
                                        // Confirm Dialog of Class deletion state
                                        var showDeleteClassConfirmDialog by remember { mutableStateOf(false) }
                                        var confirmDeleteCode by remember { mutableStateOf("") }
                                        var showFinalDeleteClassConfirm by remember { mutableStateOf(false) }
                                        var showEditClassInfoDialog by remember { mutableStateOf(false) }
                                        if (showEditClassInfoDialog) {
                                            EditClassInfoDialog(
                                                section = section,
                                                viewModel = viewModel,
                                                onDismiss = { showEditClassInfoDialog = false }
                                            )
                                        }
                                        if (showFinalDeleteClassConfirm) {
                                            AlertDialog(
                                                onDismissRequest = { showFinalDeleteClassConfirm = false; confirmDeleteCode = "" },
                                                title = { Text("⚠️ تأكيد أخير", fontWeight = FontWeight.Bold) },
                                                text = { Text("هل أنت متأكد تماماً من حذف القسم (${section.name}) وجميع تلاميذه ودرجاتهم نهائياً؟") },
                                                confirmButton = {
                                                    TextButton(onClick = {
                                                        showFinalDeleteClassConfirm = false
                                                        confirmDeleteCode = ""
                                                        viewModel.deleteClassSection(section.id) { msg ->
                                                            Toast.makeText(context, com.example.ui.utils.uiT(msg), Toast.LENGTH_LONG).show()
                                                        }
                                                    }) { Text("نعم", color = Color.Red, fontWeight = FontWeight.Bold) }
                                                },
                                                dismissButton = {
                                                    TextButton(onClick = { showFinalDeleteClassConfirm = false; confirmDeleteCode = "" }) { Text("لا") }
                                                }
                                            )
                                        }
                                        if (showDeleteClassConfirmDialog) {
                                            AlertDialog(
                                                onDismissRequest = { showDeleteClassConfirmDialog = false },
                                                title = { BiTextA(ar = uiT("تأكيد حذف القسم ⚠️"), fr = BiFr.of("تأكيد حذف القسم ⚠️"), fontWeight = FontWeight.Bold) },
                                                text = {
                                                    Column(modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                                        BiTextA(ar = uiTf("هل أنت متأكد من حذف هذا القسم الدراسي ({0}) بالكامل؟ سيؤدي ذلك أيضاً إلى حذف جميع بيانات الطلاب المرتبطين ودرجاتهم من هذا الجهاز بشكل نهائي ولا يمكن التراجع عنها!", section.name), fr = BiFr.f("هل أنت متأكد من حذف هذا القسم الدراسي ({0}) بالكامل؟ سيؤدي ذلك أيضاً إلى حذف جميع بيانات الطلاب المرتبطين ودرجاتهم من هذا الجهاز بشكل نهائي ولا يمكن التراجع عنها!", section.name))
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(
                                                            text = uiT("ادخل الرقم 9999 لحذف القسم فى الخانة:"),
                                                            fontWeight = FontWeight.Bold,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = Color(0xFFD32F2F)
                                                        )
                                                        OutlinedTextField(
                                                            value = confirmDeleteCode,
                                                            onValueChange = { confirmDeleteCode = it },
                                                            placeholder = { BiTextA(ar = uiT("أدخل 9999 هنا"), fr = BiFr.of("أدخل 9999 هنا")) },
                                                            singleLine = true,
                                                            modifier = Modifier.fillMaxWidth(),
                                                            keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                                                        )
                                                    }
                                                },
                                                confirmButton = {
                                                    if (confirmDeleteCode == "9999") {
                                                        TextButton(
                                                            onClick = {
                                                                showDeleteClassConfirmDialog = false
                                                                showFinalDeleteClassConfirm = true
                                                            }
                                                        ) {
                                                            BiTextA(ar = uiT("نعم، احذف القسم"), fr = BiFr.of("نعم، احذف القسم"), color = Color.Red, fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                },
                                                dismissButton = {
                                                    TextButton(onClick = { showDeleteClassConfirmDialog = false }) {
                                                        BiTextA(ar = uiT("إلغاء"), fr = BiFr.of("إلغاء"))
                                                    }
                                                }
                                            )
                                        }

                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { viewModel.selectClassWithLockCheck(section.id) }
                                                .border(1.dp, BentoGrayOutline, RoundedCornerShape(20.dp)),
                                            colors = CardDefaults.cardColors(containerColor = Color.White),
                                            shape = RoundedCornerShape(20.dp),
                                            elevation = CardDefaults.cardElevation(0.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(48.dp)
                                                            .clip(CircleShape)
                                                            .background(BentoSecondaryContainer),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = "${if (section.level > 0) section.level else "?"}",
                                                            color = BentoSecondary,
                                                            fontWeight = FontWeight.Black,
                                                            style = MaterialTheme.typography.titleMedium
                                                        )
                                                    }
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = section.getFormattedName(),
                                                            style = MaterialTheme.typography.titleMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = BentoText
                                                        )

                                                        Spacer(modifier = Modifier.height(4.dp))

                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            if (section.isSyncedToServer) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .background(Color(0xFFE8F5E9), RoundedCornerShape(6.dp))
                                                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    BiText(ar = uiT("✅ موثّق"), fr = BiFr.of("✅ موثّق"), color = Color(0xFF2E7D32), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                                }
                                                            } else {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .clickable {
                                                                            Toast.makeText(
                                                                                context,
                                                                                com.example.ui.utils.uiT("قسمك محفوظ في جهازك، وسيتم توثيقه تلقائياً عند توفر الإنترنت. بعد التوثيق يمكنك تفعيل فصوله."),
                                                                                Toast.LENGTH_LONG
                                                                            ).show()
                                                                        }
                                                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Text(
                                                                        text = "⏳",
                                                                        fontSize = 11.sp
                                                                    )
                                                                }
                                                            }

                                                            // Payment / Activation status badge
                                                            val paidTerms = section.getPaidTerms()
                                                            val isAnyPaid = paidTerms.isNotEmpty()
                                                            val badgeBgColor = if (isAnyPaid) Color(0xFFE8F5E9) else Color(0xFFF5F5F5)
                                                            val badgeDotColor = if (isAnyPaid) Color(0xFF4CAF50) else Color(0xFF9E9E9E)
                                                            val badgeTextColor = if (isAnyPaid) Color(0xFF2E7D32) else Color(0xFF616161)
                                                            val badgeText = if (isAnyPaid) com.example.ui.utils.uiT("مدفوع") + " (" + paidTerms.joinToString(if (BiFr.enabled) ", " else "، ") { it.toString() } + ")" else com.example.ui.utils.uiT("غير مدفوع")

                                                            Box(
                                                                modifier = Modifier
                                                                    .background(badgeBgColor, RoundedCornerShape(6.dp))
                                                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Row(
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                                ) {
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .size(6.dp)
                                                                            .clip(CircleShape)
                                                                            .background(badgeDotColor)
                                                                    )
                                                                    Text(
                                                                        text = badgeText,
                                                                        color = badgeTextColor,
                                                                        fontSize = 10.sp,
                                                                        fontWeight = FontWeight.Bold,
                                                                        maxLines = 1,
                                                                        softWrap = false
                                                                    )
                                                                }
                                                            }
                                                        }

                                                        Spacer(modifier = Modifier.height(4.dp))

                                                        Text(
                                                            text = uiTf("{0}  |  المدرسة: {1}  |  {2} تلميذ وتلميذة", getLevelArabicName(section.level), com.example.ui.utils.BiFr.school(section.schoolName), studentCount),
                                                            style = MaterialTheme.typography.bodySmall,
                                                            fontSize = 11.sp,
                                                            lineHeight = 14.sp,
                                                            color = BentoPrimaryDesc
                                                        )
                                                    }
                                                }
                                                IconButton(
                                                    onClick = { showEditClassInfoDialog = true },
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Edit,
                                                        contentDescription = "تصحيح بيانات القسم",
                                                        tint = BentoPrimary
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        confirmDeleteCode = ""
                                                        showDeleteClassConfirmDialog = true
                                                    },
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "حذف القسم",
                                                        tint = Color(0xFFD32F2F)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                item {
                                    AppFooter()
                                }
                                item {
                                    Spacer(modifier = Modifier.height(80.dp))
                                }
                            }
                        }
                    }

                        // Floating Action Button to create a class
                        if (currentOuterTab == 0) {
                            androidx.compose.material3.ExtendedFloatingActionButton(
                                onClick = { showCreateClassDialogOuter = true },
                                containerColor = BentoPrimary,
                                contentColor = Color.White,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(24.dp)
                                    .testTag("fab_create_class"),
                                icon = {
                                    Icon(Icons.Default.Add, contentDescription = "إنشاء قسم", modifier = Modifier.size(24.dp))
                                },
                                text = {
                                    com.example.ui.utils.BiText(ar = "إنشاء قسم", fr = "Créer classe", fontWeight = FontWeight.Bold, fontSize = 14.sp, frSize = 10.sp)
                                }
                            )
                        }
                    }
                }

                // Global Create Class Dialog integration
                if (showCreateClassDialogOuter) {
                    CreateClassDialog(
                        initialAcademicYear = selectedYear ?: viewModel.getAutomaticAcademicYear(),
                        autoAcademicYear = viewModel.getAutomaticAcademicYear(),
                        existingClasses = classSections,
                        onDismiss = { showCreateClassDialogOuter = false },
                        onClassCreated = { schoolName, level, sectionName, wilaya, moughataa, academicYear ->
                            val isClassCreated = viewModel.addClassSection(
                                schoolName = schoolName,
                                level = level,
                                sectionName = sectionName,
                                wilaya = wilaya,
                                moughataa = moughataa,
                                academicYear = academicYear
                            )
                            if (isClassCreated) {
                                selectedYear = academicYear
                                Toast.makeText(context, com.example.ui.utils.uiT("🎉 تم إنشاء القسم الدراسي بنجاح!"), Toast.LENGTH_LONG).show()
                            }
                        }
                    )
                }
            } else {
                // INNER LAYOUT: User has entered a specific class section!
                val activeClass = classSections.find { it.id == selectedClassId }

                if (activeClass == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                } else {
                    val classStudents = remember(students, activeClass.id) { students.filter { it.classId == activeClass.id }.sortedBy { it.id } }
                    var insideTab by remember(activeClass.id) {
                        mutableStateOf(
                            com.example.data.state.LastPlaceStore.getInt(context, "inside_tab_${activeClass.id}")
                                ?.takeIf { it in listOf(0, 1, 2, 4, 5) } ?: 0
                        )
                    } // 0: Students, 1: Grades, 2: Reports, 4: Annual Planning, 5: Timetable
                    LaunchedEffect(com.example.CiNav.insideTab) { com.example.CiNav.insideTab?.let { insideTab = it } }
                    LaunchedEffect(activeClass.id, insideTab) {
                        com.example.data.state.LastPlaceStore.putInt(context, "inside_tab_${activeClass.id}", insideTab)
                    }

                Scaffold(
                    topBar = {
                        CustomTopAppBar(
                            appLanguage = appLanguage,
                            onMenuClick = { scope.launch { drawerState.close(); drawerState.open() } },
                            title = {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                ) {
                                    Text(
                                        text = activeClass.getFormattedName().replace(Regex("\\[.*?\\]"), "").trim(),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    com.example.ui.utils.BiText(
                                        ar = "السنة الدراسية: \u2066${activeClass.academicYear.ifBlank { "2025-2026" }}\u2069 🏫",
                                        fr = "Année scolaire : \u2066${activeClass.academicYear.ifBlank { "2025-2026" }}\u2069 🏫",
                                        fontSize = 11.sp,
                                        frSize = 9.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White.copy(alpha = 0.9f),
                                        maxLines = 1
                                    )
                                }
                            },
                            actions = {
                                IconButton(onClick = { isNotificationsOpen = true }) {
                                    Box {
                                        Icon(
                                            imageVector = Icons.Default.Notifications,
                                            contentDescription = "الإشعارات",
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        if (unreadCount > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .offset(x = 4.dp, y = (-4).dp)
                                                    .background(Color.Red, CircleShape)
                                                    .size(16.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = unreadCount.toString(),
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = BentoLightLavender,
                            modifier = Modifier.border(width = 1.dp, color = BentoGrayOutline.copy(alpha = 0.5f))
                        ) {
                            NavigationBarItem(
                                selected = insideTab == 0,
                                onClick = { insideTab = 0 },
                                icon = { Icon(Icons.Default.Person, contentDescription = "تسيير الطلاب") },
                                label = { com.example.ui.utils.BiText(ar = "الطلاب", fr = "Élèves", fontSize = 9.sp, frSize = 7.sp, fontWeight = FontWeight.Bold, maxLines = 1, center = true) }
                            )
                            NavigationBarItem(
                                selected = insideTab == 1,
                                onClick = { insideTab = 1 },
                                icon = { Icon(Icons.Default.EditCalendar, contentDescription = "تسيير النتائج") },
                                label = { com.example.ui.utils.BiText(ar = "النتائج", fr = "Résultats", fontSize = 9.sp, frSize = 7.sp, fontWeight = FontWeight.Bold, maxLines = 1, center = true) }
                            )
                            NavigationBarItem(
                                selected = insideTab == 2,
                                onClick = { insideTab = 2 },
                                icon = { Icon(Icons.Default.Print, contentDescription = "سحب اللوائح والكشوف") },
                                label = { com.example.ui.utils.BiText(ar = "الكشوف", fr = "Relevés", fontSize = 9.sp, frSize = 7.sp, fontWeight = FontWeight.Bold, maxLines = 1, center = true) }
                            )
                            NavigationBarItem(
                                selected = insideTab == 4,
                                onClick = { insideTab = 4 },
                                icon = { Icon(Icons.Default.EditCalendar, contentDescription = "التخطيط السنوي") },
                                label = { com.example.ui.utils.BiText(ar = "التخطيط السنوي", fr = "Planif. annuelle", fontSize = 8.5.sp, frSize = 7.sp, fontWeight = FontWeight.Bold, maxLines = 1, center = true) }
                            )
                            NavigationBarItem(
                                selected = insideTab == 5,
                                onClick = { insideTab = 5 },
                                icon = { Icon(Icons.Default.ListAlt, contentDescription = "الجدول الزمني") },
                                label = { com.example.ui.utils.BiText(ar = "الجدول الزمني", fr = "Emploi du temps", fontSize = 8.sp, frSize = 7.sp, fontWeight = FontWeight.Bold, maxLines = 1, center = true) }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                        MaterialTheme.colorScheme.background
                                    )
                                )
                            )
                    ) {
                        when (insideTab) {
                            0 -> {
                                ClassStudentsSubview(
                                    viewModel = viewModel,
                                    activeSection = activeClass,
                                    classStudents = classStudents
                                )
                            }
                            1 -> {
                                GradesEntryTab(
                                    viewModel = viewModel,
                                    classSections = classSections,
                                    subjects = resolvedSubjects,
                                    students = students,
                                    grades = grades,
                                    insideClassMode = true
                                )
                            }
                            2 -> {
                                ReportsTab(
                                    viewModel = viewModel,
                                    classSections = classSections,
                                    subjects = resolvedSubjects,
                                    students = students
                                )
                            }
                            4 -> {
                                AnnualPlanningSubview(activeClass = activeClass, viewModel = viewModel)
                            }
                            5 -> {
                                ClassTimetableSubview(activeClass = activeClass, viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}
}
}

// AnnualPlanningSubview is now implemented in AnnualPlanningSubview.kt

@Composable
private fun PullListButton(label: String, onDismiss: () -> Unit, onClick: () -> Unit) {
    Button(
        onClick = {
            onDismiss()
            onClick()
        },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
    ) {
        Text(uiT(label), fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
fun ClassStudentsSubview(
    viewModel: TeacherViewModel,
    activeSection: ClassSection,
    classStudents: List<Student>
) {
    var studentName by remember { mutableStateOf("") }
    var studentFrenchName by remember { mutableStateOf("") }
    var studentSchoolId by remember { mutableStateOf("") }
    var studentNationalId by remember { mutableStateOf("") }
    var studentHealthNotes by remember { mutableStateOf("") }
    var studentParentPhone1 by remember { mutableStateOf("") }
    var studentParentPhone2 by remember { mutableStateOf("") }
    var studentGender by remember { mutableStateOf("ذكر") }
    var studentBirthDate by remember { mutableStateOf("") }
    var studentBirthPlace by remember { mutableStateOf("") }
    val context = LocalContext.current
    val appLanguage by viewModel.appLanguage.collectAsState()

    val isSchoolIdError = false
    val isNationalIdError = false

    // Dialog state for adding a student
    var showAddStudentDialog by remember { mutableStateOf(false) }
    var showImportStudentsDialog by remember { mutableStateOf(false) }

    // Dialog state for Editing a Student's information
    var editingStudent by remember { mutableStateOf<Student?>(null) }

    // Dialog state for Viewing a Student's details
    var viewingStudent by remember { mutableStateOf<Student?>(null) }
    androidx.activity.compose.BackHandler(enabled = viewingStudent != null) { viewingStudent = null }

    // Dialog state for confirming student deletion
    var studentToDelete by remember { mutableStateOf<Student?>(null) }

    // Search query state for student filtering
    var searchQuery by remember { mutableStateOf("") }
    var isSearchVisible by remember { mutableStateOf(false) }

    // Filtered student list by name or school number (الرقم المدرسي / الرقم التسلسلي)
    val filteredStudents = remember(classStudents, searchQuery) {
        if (searchQuery.isBlank()) {
            classStudents
        } else {
            classStudents.filter { student ->
                student.name.contains(searchQuery, ignoreCase = true) ||
                student.schoolId.contains(searchQuery, ignoreCase = true) ||
                student.frenchName.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    var pullKind by remember { mutableStateOf<String?>(null) }
    var pullWithCover by remember { mutableStateOf(false) }
    var pullNames by remember { mutableStateOf("both") }
    var showAttendance by remember { mutableStateOf(false) }
    var attPullKind by remember { mutableStateOf<String?>(null) }
    var attPullSat by remember { mutableStateOf(false) }
    attPullKind?.let { kind ->
        AttendanceScreen(
            viewModel = viewModel,
            section = activeSection,
            students = classStudents,
            onClose = { attPullKind = null },
            pullMode = kind,
            pullCover = pullWithCover,
            pullSaturday = attPullSat,
            pullNames = pullNames
        )
        return
    }
    if (showAttendance) {
        AttendanceScreen(
            viewModel = viewModel,
            section = activeSection,
            students = classStudents,
            onClose = { showAttendance = false }
        )
        return
    }

    var showCompetency by remember { mutableStateOf(false) }
    pullKind?.let { kind ->
        CompetencyAssessmentScreen(
            viewModel = viewModel,
            section = activeSection,
            students = classStudents,
            onClose = { pullKind = null },
            pullMode = kind,
            pullCover = pullWithCover,
            pullNames = pullNames
        )
        return
    }
    if (showCompetency) {
        CompetencyAssessmentScreen(
            viewModel = viewModel,
            section = activeSection,
            students = classStudents,
            onClose = { showCompetency = false }
        )
        return
    }

    var showPullMenu by remember { mutableStateOf(false) }
    var showGroupLists by remember { mutableStateOf(false) }
    var pendingFrAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showFrChoice by remember { mutableStateOf(false) }
    var showFrEntry by remember { mutableStateOf(false) }
    var showInventoryChoice by remember { mutableStateOf(false) }
    // خيارات لائحة الطلاب قبل السحب
    var showStudentListOptions by remember { mutableStateOf(false) }
    var showStudentListChoice by remember { mutableStateOf(false) }
    var showHymnsDialog by remember { mutableStateOf(false) }
    var showImportInfo by remember { mutableStateOf(false) }
    var showStudentsGuide by remember { mutableStateOf(false) }
    if (showStudentsGuide) UserGuideDialog(onDismiss = { showStudentsGuide = false }, section = "students")
    var showCleaningDialog by remember { mutableStateOf(false) }
    var optNameMode by remember { mutableStateOf("both") }
    var optSchoolId by remember { mutableStateOf(true) }
    var optNationalId by remember { mutableStateOf(true) }
    var optPhone1 by remember { mutableStateOf(true) }
    var optPhone2 by remember { mutableStateOf(true) }
    var optHealth by remember { mutableStateOf(true) }
    var optBirthDate by remember { mutableStateOf(false) }
    var optBirthPlace by remember { mutableStateOf(false) }
    var optAge by remember { mutableStateOf(false) }
    var showStudentListTypePick by remember { mutableStateOf(false) }
    var showHymnsTypePick by remember { mutableStateOf(false) }
    var showCleaningTypePick by remember { mutableStateOf(false) }
    if (showStudentListChoice) {
        AlertDialog(
            onDismissRequest = { showStudentListChoice = false },
            title = { BiTextA(ar = "لائحة الطلاب", fr = BiFr.of("لائحة الطلاب"), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { showStudentListChoice = false; showStudentListOptions = true },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("سحب لائحة الطلاب 📥") }
                    Button(
                        onClick = {
                            showStudentListChoice = false
                            com.example.ui.utils.StudentXlsxExport.share(
                                context,
                                classStudents,
                                activeSection
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("تنزيل معلومات الطلاب Excel 📊") }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showStudentListChoice = false }) { BiTextA(ar = "إلغاء", fr = BiFr.of("إلغاء")) } }
        )
    }
    if (showStudentListOptions) {
        val optPdfName = activeSection.name.replace(" ", "_")
        AlertDialog(
            onDismissRequest = { showStudentListOptions = false },
            title = { BiTextA(ar = "ما الذي تريد إظهاره في اللائحة؟", fr = BiFr.of("ما الذي تريد إظهاره في اللائحة؟"), fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    BiText(ar = "الرقم (التسلسلي) يظهر دائماً. الاسم:", fr = BiFr.of("الرقم (التسلسلي) يظهر دائماً. الاسم:"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    listOf("ar" to "الاسم بالعربية", "fr" to "الاسم بالفرنسية", "both" to "الاسم بالعربية والفرنسية معاً").forEach { (key, label) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { optNameMode = key },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = optNameMode == key, onClick = { optNameMode = key })
                            Text(label, fontSize = 14.sp)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    BiText(ar = "باقي الأعمدة:", fr = BiFr.of("باقي الأعمدة:"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(Modifier.fillMaxWidth().clickable { optNationalId = !optNationalId }, verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = optNationalId, onCheckedChange = { optNationalId = it }); BiText(ar = "الرقم الوطني", fr = BiFr.of("الرقم الوطني"), fontSize = 14.sp)
                    }
                    Row(Modifier.fillMaxWidth().clickable { optSchoolId = !optSchoolId }, verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = optSchoolId, onCheckedChange = { optSchoolId = it }); BiText(ar = "الرقم المدرسي", fr = BiFr.of("الرقم المدرسي"), fontSize = 14.sp)
                    }
                    Row(Modifier.fillMaxWidth().clickable { optPhone1 = !optPhone1 }, verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = optPhone1, onCheckedChange = { optPhone1 = it }); BiText(ar = "هاتف الوكيل 1", fr = BiFr.of("هاتف الوكيل 1"), fontSize = 14.sp)
                    }
                    Row(Modifier.fillMaxWidth().clickable { optPhone2 = !optPhone2 }, verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = optPhone2, onCheckedChange = { optPhone2 = it }); BiText(ar = "هاتف الوكيل 2", fr = BiFr.of("هاتف الوكيل 2"), fontSize = 14.sp)
                    }
                    Row(Modifier.fillMaxWidth().clickable { optBirthDate = !optBirthDate }, verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = optBirthDate, onCheckedChange = { optBirthDate = it }); BiText(ar = "تاريخ الميلاد", fr = BiFr.of("تاريخ الميلاد"), fontSize = 14.sp)
                    }
                    Row(Modifier.fillMaxWidth().clickable { optBirthPlace = !optBirthPlace }, verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = optBirthPlace, onCheckedChange = { optBirthPlace = it }); BiText(ar = "مكان الولادة", fr = BiFr.of("مكان الولادة"), fontSize = 14.sp)
                    }
                    Row(Modifier.fillMaxWidth().clickable { optAge = !optAge }, verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = optAge, onCheckedChange = { optAge = it }); BiText(ar = "السن", fr = BiFr.of("السن"), fontSize = 14.sp)
                    }
                    Row(Modifier.fillMaxWidth().clickable { optHealth = !optHealth }, verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = optHealth, onCheckedChange = { optHealth = it }); BiText(ar = "الملاحظات الصحية", fr = BiFr.of("الملاحظات الصحية"), fontSize = 14.sp)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showStudentListOptions = false
                    showStudentListTypePick = true
}) { BiTextA(ar = "سحب اللائحة", fr = BiFr.of("سحب اللائحة")) }
            },
            dismissButton = { TextButton(onClick = { showStudentListOptions = false }) { BiTextA(ar = "إلغاء", fr = BiFr.of("إلغاء")) } }
        )
    }
    if (showStudentListTypePick) {
        val optPdfName = activeSection.name.replace(" ", "_")
        SlipTypePickerDialog(
            previewPrefix = "list_students",
            title = "اختر شكل اللائحة",
            arLabel = "لائحة عربية",
            dblLabel = "لائحة مزدوجة (عربي + فرنسي)",
            confirmLabel = "سحب اللائحة",
            slipClass = activeSection,
            onDismiss = { showStudentListTypePick = false }
        ) {
            showStudentListTypePick = false
            viewModel.runWithLoading("جاري سحب وتصدير لائحة تلاميذ القسم...") {
                        val html = HtmlReportHelper.generateStudentDirectoryHtml(
                            context = context,
                            className = activeSection.name,
                            students = classStudents,
                            activeClass = activeSection,
                            viewModel = viewModel,
                            nameMode = optNameMode,
                            showSchoolId = optSchoolId,
                            showNationalId = optNationalId,
                            showPhone1 = optPhone1,
                            showPhone2 = optPhone2,
                            showHealth = optHealth,
                            showBirthDate = optBirthDate,
                            showAge = optAge,
                            showBirthPlace = optBirthPlace
                        )
                        HtmlReportHelper.shareHtmlAsPdf(context, html, "لائحة_تلاميذ_قسم_$optPdfName.pdf")
                    
            }
        }
    }
    val allSubjectsForPull by viewModel.subjects.collectAsState()
    val allCustomForPull by viewModel.customizations.collectAsState()
    if (showHymnsDialog) {
        ManualGroupsDialog(
            type = com.example.ui.utils.ManualGroups.HYMNS,
            title = "🎤 مجموعات المنشدين",
            classId = activeSection.id,
            students = classStudents,
            onGenerate = { showHymnsTypePick = true },
            onDismiss = { showHymnsDialog = false }
        )
    }
    if (showHymnsTypePick) {
        SlipTypePickerDialog(
            previewPrefix = "list_hymns", title = "اختر شكل اللائحة",
            arLabel = "لائحة عربية", dblLabel = "لائحة مزدوجة (عربي + فرنسي)",
            confirmLabel = "سحب اللائحة", slipClass = activeSection,
            onDismiss = { showHymnsTypePick = false }
        ) {
            showHymnsTypePick = false
            run {
                val fileClass = activeSection.name.replace(" ", "_")
                viewModel.runWithLoading("جاري سحب وتصدير لائحة مجموعات المنشدين...") {
                    val html = HtmlReportHelper.generateHymnsGroupsHtml(
                        context = context,
                        className = activeSection.name,
                        students = classStudents,
                        activeClass = activeSection,
                        viewModel = viewModel
                    )
                    HtmlReportHelper.shareHtmlAsPdf(context, html, "لائحة_مجموعات_المنشدين_قسم_$fileClass.pdf")
                }
            }
        }
    }
    if (showCleaningDialog) {
        ManualGroupsDialog(
            type = com.example.ui.utils.ManualGroups.CLEANING,
            title = "🧹 مجموعات الكناسة",
            classId = activeSection.id,
            students = classStudents,
            onGenerate = { showCleaningTypePick = true },
            onDismiss = { showCleaningDialog = false }
        )
    }
    if (showCleaningTypePick) {
        SlipTypePickerDialog(
            previewPrefix = "list_cleaning", title = "اختر شكل اللائحة",
            arLabel = "لائحة عربية", dblLabel = "لائحة مزدوجة (عربي + فرنسي)",
            confirmLabel = "سحب اللائحة", slipClass = activeSection,
            onDismiss = { showCleaningTypePick = false }
        ) {
            showCleaningTypePick = false
            run {
                val fileClass = activeSection.name.replace(" ", "_")
                viewModel.runWithLoading("جاري سحب وتصدير جدول النظافة والكناسة...") {
                    val html = HtmlReportHelper.generateCleaningGroupsHtml(
                        context = context,
                        className = activeSection.name,
                        students = classStudents,
                        activeClass = activeSection,
                        viewModel = viewModel
                    )
                    HtmlReportHelper.shareHtmlAsPdf(context, html, "جدول_النظافة_والكناسة_قسم_$fileClass.pdf")
                }
            }
        }
    }
    var showTeacherBooks by remember { mutableStateOf(false) }
    var prepWithCover by remember { mutableStateOf(false) }
    var prepWithStamp by remember { mutableStateOf(false) }
    var prepStage by remember { mutableStateOf(0) }
    var prepFr by remember { mutableStateOf(false) }
    var prepCoverJob by remember { mutableStateOf<((String?) -> Unit)?>(null) }
    var rotFr by remember { mutableStateOf(false) }
    var rotWithCover by remember { mutableStateOf(false) }
    var rotCoverJob by remember { mutableStateOf<((String?) -> Unit)?>(null) }
    rotCoverJob?.let { job ->
        CoverDialog(
            viewModel = viewModel,
            section = activeSection,
            bookTitle = if (rotFr) "Cahier de roulement" else "دفتر الدوران",
            french = rotFr,
            onDismiss = { rotCoverJob = null },
            onResult = { c -> rotCoverJob = null; job(c) }
        )
    }
    prepCoverJob?.let { job ->
        CoverDialog(
            viewModel = viewModel,
            section = activeSection,
            bookTitle = if (prepFr) "Cahier de préparation" else "دفتر التحضير",
            french = prepFr,
            onDismiss = { prepCoverJob = null },
            onResult = { c -> prepCoverJob = null; job(c) }
        )
    }
    if (showTeacherBooks) {
        AlertDialog(
            onDismissRequest = { showTeacherBooks = false; prepStage = 0 },
            title = { Text(when (prepStage) { 0 -> "دفاتر المعلم"; 1 -> "دفتر التحضير: اختر اللغة"; 3 -> "دفتر المتابعة"; 4 -> "سحب دفتر المتابعة"; 5 -> "دفتر الغياب"; 6 -> "سحب دفتر الغياب"; 7 -> "دفتر الدوران: اختر اللغة"; 8 -> if (rotFr) "دفتر الدوران (فرنسي)" else "دفتر الدوران (عربي)"; else -> if (prepFr) "دفتر التحضير (فرنسي)" else "دفتر التحضير (عربي)" }, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (prepStage == 0) {
                        Button(
                            onClick = { prepStage = 5 },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                        ) { Text("دفتر الغياب", fontWeight = FontWeight.Bold, color = Color.White) }
                        Button(
                            onClick = { prepStage = 3 },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                        ) { Text("دفتر المتابعة", fontWeight = FontWeight.Bold, color = Color.White) }
                        Button(
                            onClick = { prepStage = 1 },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                        ) { Text("دفتر التحضير (100 صفحة) 📥", fontWeight = FontWeight.Bold, color = Color.White) }
                        Button(
                            onClick = { prepStage = 7 },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                        ) { Text("دفتر الدوران (100 صفحة) 📥", fontWeight = FontWeight.Bold, color = Color.White) }
                    } else if (prepStage == 7) {
                        listOf(false to "دفتر دوران عربي", true to "دفتر دوران فرنسي").forEach { (isFr, label) ->
                            Button(
                                onClick = { rotFr = isFr; prepStage = 8 },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                            ) { Text(label, fontWeight = FontWeight.Bold, color = Color.White) }
                        }
                    } else if (prepStage == 8) {
                        Row(
                            Modifier.fillMaxWidth().clickable { rotWithCover = !rotWithCover },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = rotWithCover, onCheckedChange = { rotWithCover = it })
                            Text("إضافة غلاف بمعلوماتي لدفتر الدوران", fontSize = 12.sp)
                        }
                        PullListButton("سحب الدفتر 📥", onDismiss = { showTeacherBooks = false; prepStage = 0 }) {
                            val isFr = rotFr
                            val buildRot: (String?) -> Unit = { cv ->
                                viewModel.runWithLoading("جاري تجهيز دفتر الدوران (100 صفحة)...") {
                                    HtmlReportHelper.shareHtmlAsPdf(
                                        context,
                                        com.example.ui.RotationNotebook.html(100, cv, french = isFr),
                                        if (isFr) "Cahier_de_roulement_100_pages.pdf" else "دفتر_الدوران_100_صفحة.pdf"
                                    )
                                }
                            }
                            if (rotWithCover) rotCoverJob = buildRot else buildRot(null)
                        }
                    } else if (prepStage == 5) {
                        Button(
                            onClick = { prepStage = 6 },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                        ) { Text("سحب الدفتر 📥", fontWeight = FontWeight.Bold, color = Color.White) }
                        PullListButton("سجل الغياب", onDismiss = { showTeacherBooks = false; prepStage = 0 }) { showAttendance = true }
                    } else if (prepStage == 6) {
                        Row(
                            Modifier.fillMaxWidth().clickable { pullWithCover = !pullWithCover },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = pullWithCover, onCheckedChange = { pullWithCover = it })
                            Text("إضافة غلاف بمعلوماتي لأول الدفتر", fontSize = 12.sp)
                        }
                        Row(
                            Modifier.fillMaxWidth().clickable { attPullSat = !attPullSat },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = attPullSat, onCheckedChange = { attPullSat = it })
                            Text("إضافة يوم السبت إلى الدفتر", fontSize = 12.sp)
                        }
                        Text("أسماء التلاميذ في الدفتر المزدوج:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("ar" to "عربي", "fr" to "فرنسي", "both" to "معًا").forEach { (k, label) ->
                                FilterChip(
                                    selected = pullNames == k,
                                    onClick = { pullNames = k },
                                    label = { Text(label, fontSize = 12.sp, maxLines = 1) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        listOf("ar" to "دفتر عربي", "dbl" to "دفتر مزدوج (عربي + فرنسي)").forEach { (k, label) ->
                            Button(
                                onClick = { showTeacherBooks = false; prepStage = 0; attPullKind = k },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                            ) { Text(label, fontWeight = FontWeight.Bold, color = Color.White) }
                        }
                    } else if (prepStage == 3) {
                        Button(
                            onClick = { prepStage = 4 },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                        ) { Text("سحب الدفتر 📥", fontWeight = FontWeight.Bold, color = Color.White) }
                        PullListButton("سجل المتابعة", onDismiss = { showTeacherBooks = false; prepStage = 0 }) { showCompetency = true }
                    } else if (prepStage == 4) {
                        Row(
                            Modifier.fillMaxWidth().clickable { pullWithCover = !pullWithCover },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = pullWithCover, onCheckedChange = { pullWithCover = it })
                            Text("إضافة غلاف بمعلوماتي لأول الدفتر", fontSize = 12.sp)
                        }
                        Text("أسماء التلاميذ في الدفتر المزدوج والفرنسي:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("ar" to "عربي", "fr" to "فرنسي", "both" to "معًا").forEach { (k, label) ->
                                FilterChip(
                                    selected = pullNames == k,
                                    onClick = { pullNames = k },
                                    label = { Text(label, fontSize = 12.sp, maxLines = 1) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        listOf(
                            "all" to "دفتر مزدوج (جميع المواد)",
                            "ar" to "دفتر عربي (جميع المواد سوى الفرنسية)",
                            "fr" to "دفتر فرنسي (الفرنسية فقط)"
                        ).forEach { (k, label) ->
                            Button(
                                onClick = { showTeacherBooks = false; prepStage = 0; pullKind = k },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                            ) { Text(label, fontWeight = FontWeight.Bold, color = Color.White) }
                        }
                    } else if (prepStage == 1) {
                        listOf(false to "دفتر تحضير عربي", true to "دفتر تحضير فرنسي").forEach { (isFr, label) ->
                            Button(
                                onClick = { prepFr = isFr; prepStage = 2 },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                            ) { Text(label, fontWeight = FontWeight.Bold, color = Color.White) }
                        }
                    } else {
                        Row(
                            Modifier.fillMaxWidth().clickable { prepWithCover = !prepWithCover },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = prepWithCover, onCheckedChange = { prepWithCover = it })
                            Text("إضافة غلاف بمعلوماتي لدفتر التحضير", fontSize = 12.sp)
                        }
                        Row(
                            Modifier.fillMaxWidth().clickable { prepWithStamp = !prepWithStamp },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = prepWithStamp, onCheckedChange = { prepWithStamp = it })
                            Text("إضافة الطابع (ختم المعلم) تحت توقيع المعلم في كل الصفحات", fontSize = 12.sp)
                        }
                        PullListButton("سحب الدفتر 📥", onDismiss = { showTeacherBooks = false; prepStage = 0 }) {
                            val isFr = prepFr
                            val buildPrep: (String?) -> Unit = { cv ->
                                viewModel.runWithLoading("جاري تجهيز دفتر التحضير (100 صفحة)...") {
                                    val stampHtml = if (prepWithStamp) HtmlReportHelper.getTeacherStampHtml(viewModel, activeSection.schoolName, 56, force = true) else null
                                    HtmlReportHelper.shareHtmlAsPdf(
                                        context,
                                        com.example.ui.PreparationNotebook.html(100, cv, stampHtml, french = isFr),
                                        if (isFr) "Cahier_de_preparation_100_pages.pdf" else "دفتر_التحضير_100_صفحة.pdf"
                                    )
                                }
                            }
                            if (prepWithCover) prepCoverJob = buildPrep else buildPrep(null)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { when (prepStage) { 0 -> showTeacherBooks = false; 3, 5, 7 -> prepStage = 0; else -> prepStage -= 1 } }) { Text(if (prepStage == 0) "إلغاء" else "رجوع") }
            }
        )
    }
    if (showInventoryChoice) {
        val invClassName = activeSection.name.replace(" ", "_")
        AlertDialog(
            onDismissRequest = { showInventoryChoice = false },
            title = { Text("سجل أثاث القسم", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            showInventoryChoice = false
                            viewModel.runWithLoading("جاري سحب سجل أثاث القسم...") {
                                val html = HtmlReportHelper.generateClassInventoryHtml(context, activeSection, pages = 1, withCover = false, french = false)
                                HtmlReportHelper.shareHtmlAsPdf(context, html, "سجل_أثاث_القسم_$invClassName.pdf")
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                    ) { Text("سجل عربي", fontWeight = FontWeight.Bold, color = Color.White) }
                    Button(
                        onClick = {
                            showInventoryChoice = false
                            pendingFrAction = {
                                viewModel.runWithLoading("جاري سحب سجل أثاث القسم...") {
                                    val html = HtmlReportHelper.generateClassInventoryHtml(context, activeSection, pages = 1, withCover = false)
                                    HtmlReportHelper.shareHtmlAsPdf(context, html, "سجل_أثاث_القسم_$invClassName.pdf")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                    ) { Text("سجل مزدوج (عربي + فرنسي)", fontWeight = FontWeight.Bold, color = Color.White) }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showInventoryChoice = false }) { Text("إلغاء") } }
        )
    }
    pendingFrAction?.let { act ->
        FrSchoolConfirmDialog(activeSection, onDismiss = { pendingFrAction = null }) { pendingFrAction = null; act() }
    }
    if (showGroupLists) {
        val needStudentsG: (String) -> Boolean = { msg ->
            if (classStudents.isEmpty()) { Toast.makeText(context, com.example.ui.utils.uiT(msg), Toast.LENGTH_SHORT).show(); true } else false
        }
        AlertDialog(
            onDismissRequest = { showGroupLists = false },
            title = { BiTextA(ar = uiT("لوائح المجموعات"), fr = BiFr.of("لوائح المجموعات"), fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    PullListButton("🎤 المنشدين 📥", onDismiss = { showGroupLists = false }) {
                        if (!needStudentsG("الرجاء تسجيل الطلاب للقسم أولاً للتقسيم")) {
                            showHymnsDialog = true
                        }
                    }
                    PullListButton("🧹 الكناسة 📥", onDismiss = { showGroupLists = false }) {
                        if (!needStudentsG("لا توجد أسماء بالقسم لبناء جدول النظافة")) {
                            showCleaningDialog = true
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showGroupLists = false }) { BiTextA(ar = uiT("إلغاء"), fr = BiFr.of("إلغاء")) } }
        )
    }
    if (showFrChoice) {
        val frenchSubC = viewModel.buildClassSubjects(activeSection.id, activeSection.level, allSubjectsForPull, allCustomForPull)
            .find { it.id in setOf(206L, 306L, 406L, 506L, 606L) || it.name.contains("فرنسية") || it.name.lowercase().let { n -> n.contains("french") || n.contains("français") || n.contains("francais") } }
        val frMaxC = frenchSubC?.maxPoints ?: 20
        AlertDialog(
            onDismissRequest = { showFrChoice = false },
            title = { Text("📝 سجل معلم الفرنسية\nRegistre du professeur de français", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            showFrChoice = false
                            pendingFrAction = {
                                viewModel.runWithLoading("جاري سحب وتصدير لائحة رصد الفرنسية...") {
                                    val html = HtmlReportHelper.generateFrenchGradesEntryHtml(
                                        context = context, className = activeSection.name, students = classStudents,
                                        activeClass = activeSection, frenchMaxPoints = frMaxC, viewModel = viewModel
                                    )
                                    HtmlReportHelper.shareHtmlAsPdf(context, html, "لائحة_رصد_Français_قسم_${activeSection.name.replace(" ", "_")}.pdf")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                    ) { Text("📥 سحب السجل فارغًا\nTirer le registre vide", fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center) }
                    Button(
                        onClick = { showFrChoice = false; showFrEntry = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                    ) { Text("✍️ تعبئة النتائج وإرسالها\nSaisir les notes et envoyer", fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center) }
                    Text(
                        "إذا كنت معلم فرنسية: سجّل نتائج الفرنسية هنا ثم أرسل السجل عبر واتساب إلى معلم العربية المسؤول عن الكشوف.\nSi vous êtes professeur de français : saisissez les notes ici puis envoyez le registre par WhatsApp à l'enseignant d'arabe responsable des relevés.",
                        fontSize = 11.sp, color = Color(0xFF49454F)
                    )
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showFrChoice = false }) { Text("إلغاء / Annuler") } }
        )
    }
    if (showFrEntry) {
        val frenchSubE = viewModel.buildClassSubjects(activeSection.id, activeSection.level, allSubjectsForPull, allCustomForPull)
            .find { it.id in setOf(206L, 306L, 406L, 506L, 606L) || it.name.contains("فرنسية") || it.name.lowercase().let { n -> n.contains("french") || n.contains("français") || n.contains("francais") } }
        FrenchRegisterScreen(
            activeClass = activeSection, students = classStudents, maxPoints = frenchSubE?.maxPoints ?: 20,
            viewModel = viewModel, onClose = { showFrEntry = false }
        )
    }
    if (showPullMenu) {
        val pullClassName = activeSection.name.replace(" ", "_")
        val needStudents: (String) -> Boolean = { msg ->
            if (classStudents.isEmpty()) {
                Toast.makeText(context, com.example.ui.utils.uiT(msg), Toast.LENGTH_SHORT).show()
                true
            } else {
                false
            }
        }
        AlertDialog(
            onDismissRequest = { showPullMenu = false },
            title = { BiTextA(ar = uiT("سحب اللوائح"), fr = BiFr.of("سحب اللوائح"), fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    PullListButton("👥 لائحة الطلاب 📥", onDismiss = { showPullMenu = false }) {
                        if (!needStudents("الرجاء تسجيل الطلاب للقسم أولاً لسحب اللائحة")) {
                            showStudentListChoice = true
                        }
                    }
                    PullListButton("📚 دفاتر المعلم", onDismiss = { showPullMenu = false }) { showTeacherBooks = true }
                    PullListButton("🗂️ لوائح المجموعات", onDismiss = { showPullMenu = false }) { showGroupLists = true }
                    PullListButton("🪑 سجل أثاث القسم 📥", onDismiss = { showPullMenu = false }) {
                        showInventoryChoice = true
                    }
                    // السنة الأولى لا تدرس الفرنسية: لا سجل معلم فرنسية
                    if (activeSection.level != 1) PullListButton("📝 سجل معلم الفرنسية 📥", onDismiss = { showPullMenu = false }) {
                        if (!needStudents("الرجاء تسجيل الطلاب للقسم أولاً لسحب الورقة")) showFrChoice = true
                    }
                    PullListButton("🎶 أناشيد ومحفوظات السنة ${activeSection.level.coerceIn(1, 6)} 📥", onDismiss = { showPullMenu = false }) {
                        val hymnLevel = activeSection.level.coerceIn(1, 6)
                        viewModel.runWithLoading("جاري تجهيز أناشيد ومحفوظات السنة $hymnLevel...") {
                            HtmlReportHelper.shareHtmlAsPdf(
                                context, com.example.ui.utils.HymnsPdf.html(hymnLevel),
                                "أناشيد_ومحفوظات_السنة_$hymnLevel.pdf"
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showPullMenu = false }) { BiTextA(ar = uiT("إلغاء"), fr = BiFr.of("إلغاء")) } }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentPadding = PaddingValues(bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // سحب اللوائح + زر البحث في صف واحد (لا فراغ بينهما وبين الإحصائيات)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { showPullMenu = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    BiTextA(ar = uiT("سحب اللوائح"), fr = BiFr.of("سحب اللوائح"), fontWeight = FontWeight.Bold)
                }
                IconButton(
                    onClick = { showImportInfo = true },
                    modifier = Modifier
                        .size(40.dp)
                        .background(BentoLightLavender.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .border(1.dp, BentoPrimary.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = "رفع ملف التلاميذ",
                        tint = BentoPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = { isSearchVisible = !isSearchVisible },
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            if (isSearchVisible) BentoPrimary else BentoLightLavender.copy(alpha = 0.4f),
                            RoundedCornerShape(12.dp)
                        )
                        .border(
                            1.dp,
                            if (isSearchVisible) BentoPrimary else BentoPrimary.copy(alpha = 0.4f),
                            RoundedCornerShape(12.dp)
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "البحث",
                        tint = if (isSearchVisible) Color.White else BentoPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Conditionally Show Search Input Field
        if (isSearchVisible) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_search_input"),
                    placeholder = { BiTextA(ar = uiT("ابحث عن تلميذ بالاسم أو الرقم المدرسي..."), fr = BiFr.of("ابحث عن تلميذ بالاسم أو الرقم المدرسي..."), color = BentoPrimaryDesc) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "بحث",
                            tint = BentoPrimary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "مسح",
                                    tint = BentoPrimaryDesc
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoPrimary,
                        unfocusedBorderColor = BentoGrayOutline,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
            }
        }

        // Student Count and Header
        item {
            val girlsCount = classStudents.count { com.example.ui.utils.isGirlGender(it.gender) }
            val boysCount = classStudents.size - girlsCount
            androidx.compose.foundation.layout.Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (searchQuery.isBlank()) {
                        uiTf("جميع تلاميذ وتلميذات القسم ({0})", classStudents.size)
                    } else {
                        uiTf("نتائج البحث ({0} من {1})", filteredStudents.size, classStudents.size)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BentoText
                )
                Text(
                    text = uiTf("👦 عدد الأولاد: {0} | 👧 عدد البنات: {1}", boysCount, girlsCount),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = BentoPrimaryDesc
                )
            }
        }

        if (filteredStudents.isEmpty()) {
            item {
                val currentUserForDemo by viewModel.currentUser.collectAsState()
                val isAdminForDemo = currentUserForDemo?.email?.trim()?.lowercase() == "elyedalimoctar@gmail.com"
                if (isAdminForDemo && classStudents.isEmpty()) {
                    Button(
                        onClick = {
                            viewModel.selectClass(activeSection.id)
                            viewModel.fillActiveClassWithDemoStudents(
                                onSuccess = {
                                    Toast.makeText(context, com.example.ui.utils.uiT("تم ملء القسم ببيانات تجريبية كاملة"), Toast.LENGTH_LONG).show()
                                },
                                onFailure = { err ->
                                    Toast.makeText(context, com.example.ui.utils.uiT("خطأ: $err"), Toast.LENGTH_LONG).show()
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E24AA))
                    ) {
                        BiTextA(ar = uiT("🧪 ملء القسم ببيانات تجريبية"), fr = BiFr.of("🧪 ملء القسم ببيانات تجريبية"), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
            item {
                EmptyStateCard(
                    title = if (searchQuery.isBlank()) "لا يوجد تلاميذ مسجلين بالقسم" else "لم يتم العثور على نتائج",
                    description = if (searchQuery.isBlank()) {
                        "قم بتسجيل الطلاب من خلال النقر على كرت «طالب جديد ➕» بالأعلى."
                    } else {
                        "جرب البحث بكلمات أخرى أو تحقق من كتابة الاسم أو الرقم المدرسي بشكل صحيح."
                    }
                )
            }
        } else {
            items(filteredStudents) { student ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewingStudent = student }
                        .border(1.dp, BentoGrayOutline.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(if (!com.example.ui.utils.isGirlGender(student.gender)) Color(0xFFE0F2FE) else Color(0xFFFCE7F3)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (!com.example.ui.utils.isGirlGender(student.gender)) "👦" else "👧",
                                    fontSize = 14.sp
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${classStudents.indexOf(student) + 1} - ${student.name}",
                                    fontWeight = FontWeight.Bold,
                                    color = BentoText,
                                    fontSize = 13.5.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (student.frenchName.isNotBlank()) {
                                    Text(
                                        text = student.frenchName,
                                        fontWeight = FontWeight.Medium,
                                        color = BentoText.copy(alpha = 0.75f),
                                        fontSize = 11.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { viewingStudent = student },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BentoPrimary.copy(alpha = 0.08f),
                                contentColor = BentoPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.heightIn(min = 32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = "عرض",
                                modifier = Modifier.size(14.dp)
                            )
                            if (androidx.compose.ui.platform.LocalDensity.current.fontScale <= 1.3f) {
                            Spacer(modifier = Modifier.width(4.dp))
                            BiText(ar = uiT("عرض"), fr = BiFr.of("عرض"), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
        item {
            AppFooter()
        }
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }

        androidx.compose.material3.ExtendedFloatingActionButton(
            onClick = { showAddStudentDialog = true },
            containerColor = BentoPrimary,
            contentColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            icon = { Icon(Icons.Default.Add, contentDescription = "تسجيل طالب جديد", modifier = Modifier.size(24.dp)) },
            text = { BiText(ar = uiT("طالب جديد"), fr = BiFr.of("طالب جديد"), fontWeight = FontWeight.Bold, fontSize = 14.sp) }
        )
    }

    if (showImportInfo) {
        AlertDialog(
            onDismissRequest = { showImportInfo = false },
            title = { Text(uiT("📄 رفع ملف التلاميذ"), fontWeight = FontWeight.Bold) },
            text = {
                Text(uiT("إذا كان تلاميذ القسم مسجلين في ملف (Excel / PDF / CSV) فلا تكتبهم واحدًا واحدًا: اختر الملف وسيُدخل التطبيق كل التلاميذ مرة واحدة.\n\nوإذا لم يكن لديك ملف للتلاميذ، فاضغط «إلغاء» وارجع إلى زر «+ طالب جديد» في أسفل الصفحة، وسجّلهم به واحدًا واحدًا."))
            },
            confirmButton = {
                Button(onClick = { showImportInfo = false; showImportStudentsDialog = true }) { Text(uiT("📥 حمّل التلاميذ")) }
            },
            dismissButton = { TextButton(onClick = { showImportInfo = false }) { Text(uiT("إلغاء")) } }
        )
    }

    // Deletion Confirmation dialog
    if (studentToDelete != null) {
        val student = studentToDelete!!
        AlertDialog(
            onDismissRequest = { studentToDelete = null },
            title = { BiTextA(ar = uiT("تأكيد حذف التلميذ ⚠️"), fr = BiFr.of("تأكيد حذف التلميذ ⚠️"), fontWeight = FontWeight.Bold) },
            text = { BiTextA(ar = uiTf("هل أنت متأكد من حذف التلميذ ({0}) نهائياً من هذا القسم؟ سيتم حذف جميع درجاته بشكل كامل ولا يمكن استرجاع البيانات!", student.name), fr = BiFr.f("هل أنت متأكد من حذف التلميذ ({0}) نهائياً من هذا القسم؟ سيتم حذف جميع درجاته بشكل كامل ولا يمكن استرجاع البيانات!", student.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteStudent(student.id)
                        studentToDelete = null
                        if (viewingStudent?.id == student.id) {
                            viewingStudent = null
                        }
                    }
                ) {
                    BiTextA(ar = uiT("نعم، احذف الطالب"), fr = BiFr.of("نعم، احذف الطالب"), color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { studentToDelete = null }) {
                    BiTextA(ar = uiT("إلغاء"), fr = BiFr.of("إلغاء"))
                }
            }
        )
    }

    // Modal View Details dialog for student
    if (viewingStudent != null) {
        val currentViewingStudent = classStudents.find { it.id == viewingStudent!!.id }
        if (currentViewingStudent != null) {
            Dialog(onDismissRequest = { viewingStudent = null }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .heightIn(max = 560.dp)
                        .border(1.dp, BentoGrayOutline, RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Top Header Row with Edit (تعديل) and Close (إغلاق) - Delete button is moved to the bottom for safety
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            BiText(ar = uiT("بطاقة التلميذ 👤"), fr = BiFr.of("بطاقة التلميذ 👤"), fontWeight = FontWeight.Black, fontSize = 16.sp, color = BentoText)

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                // Edit button inside header
                                OutlinedButton(
                                    onClick = {
                                        editingStudent = currentViewingStudent
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = BentoPrimary
                                    ),
                                    border = BorderStroke(1.dp, BentoPrimary.copy(alpha = 0.5f)),
                                    modifier = Modifier.heightIn(min = 32.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "تعديل", modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    BiText(ar = uiT("تعديل"), fr = BiFr.of("تعديل"), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }

                                IconButton(
                                    onClick = { viewingStudent = null },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "إغلاق", tint = BentoPrimaryDesc)
                                }
                            }
                        }

                        HorizontalDivider(color = BentoGrayOutline)

                        // Student Name (Arabic & French)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(BentoLightLavender.copy(alpha = 0.2f))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(if (!com.example.ui.utils.isGirlGender(currentViewingStudent.gender)) Color(0xFFE0F2FE) else Color(0xFFFCE7F3)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (!com.example.ui.utils.isGirlGender(currentViewingStudent.gender)) "👦" else "👧",
                                    fontSize = 18.sp
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentViewingStudent.name,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoText,
                                    fontSize = 15.sp
                                )
                                if (currentViewingStudent.frenchName.isNotBlank()) {
                                    Text(
                                        text = currentViewingStudent.frenchName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BentoPrimaryDesc
                                    )
                                }
                            }
                        }

                        // Detailed fields using clean cards/items
                        DetailItem(icon = Icons.Default.Person, label = "الجنس", value = currentViewingStudent.gender)
                        
                        DetailItem(icon = Icons.Default.Info, label = "الرقم المدرسي الموحد", value = currentViewingStudent.schoolId)
                        
                        DetailItem(icon = Icons.Default.Info, label = "الرقم الوطني للتعريف", value = currentViewingStudent.nationalId)

                        if (!currentViewingStudent.birthDate.isNullOrBlank()) {
                            DetailItem(icon = Icons.Default.Info, label = "تاريخ الميلاد", value = currentViewingStudent.birthDate ?: "")
                            studentAgeText(currentViewingStudent.birthDate)?.let { ageTxt ->
                                val tooYoung = (studentAgeYears(currentViewingStudent.birthDate) ?: 99) < 6
                                DetailItem(icon = Icons.Default.Info, label = "السن (Âge)", value = ageTxt, valueColor = if (tooYoung) Color(0xFFD32F2F) else BentoText)
                            }
                        }

                        if (!currentViewingStudent.birthPlace.isNullOrBlank()) {
                            DetailItem(icon = Icons.Default.Info, label = "مكان الولادة", value = currentViewingStudent.birthPlace ?: "")
                        }

                        val waOwner = ParentWhatsApp.ownerOf(viewModel)
                        DetailItem(icon = Icons.Default.Phone, label = "هاتف الولي (الأساسي)", value = currentViewingStudent.parentPhone1,
                            trailing = { GuardianWhatsAppBadge(currentViewingStudent, waOwner, ParentWhatsApp.SLOT_1, currentViewingStudent.parentPhone1) })

                        DetailItem(icon = Icons.Default.Phone, label = "هاتف الولي (الاحتياطي)", value = currentViewingStudent.parentPhone2,
                            trailing = { GuardianWhatsAppBadge(currentViewingStudent, waOwner, ParentWhatsApp.SLOT_2, currentViewingStudent.parentPhone2) })

                        if (currentViewingStudent.parentPhone1.isNotBlank() || currentViewingStudent.parentPhone2.isNotBlank()) {
                            GuardianNoWhatsAppRow(currentViewingStudent, waOwner)
                        }

                        DetailItem(icon = Icons.Default.Warning, label = "الملاحظات الصحية / الطبية", value = currentViewingStudent.healthNotes)

                        Spacer(modifier = Modifier.height(4.dp))

                        // Action Buttons Row: Delete on the right side, Back to student list on the left (RTL)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Delete button positioned at the bottom, far from the Close 'X' in the header
                            OutlinedButton(
                                onClick = {
                                    studentToDelete = currentViewingStudent
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(0.35f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color.Red
                                ),
                                border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.5f))
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                BiText(ar = uiT("حذف"), fr = BiFr.of("حذف"), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            Button(
                                onClick = { viewingStudent = null },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(0.65f),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                            ) {
                                BiText(ar = uiT("رجوع للائحة الطلاب ↩️"), fr = BiFr.of("رجوع للائحة الطلاب ↩️"), fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Edit dialog for student
    if (editingStudent != null) {
        val student = editingStudent!!
        var editName by remember { mutableStateOf(student.name) }
        var editFrenchName by remember { mutableStateOf(student.frenchName) }
        var editSchoolId by remember { mutableStateOf(student.schoolId) }
        var editNationalId by remember { mutableStateOf(student.nationalId) }
        var editHealthNotes by remember { mutableStateOf(student.healthNotes) }
        var editParentPhone1 by remember { mutableStateOf(student.parentPhone1) }
        var editParentPhone2 by remember { mutableStateOf(student.parentPhone2) }
        var editGender by remember { mutableStateOf(com.example.ui.utils.normalizeGender(student.gender)) }
        var editBirthDate by remember { mutableStateOf(student.birthDate ?: "") }
        var editBirthPlace by remember { mutableStateOf(student.birthPlace ?: "") }

        val isEditSchoolIdError = false

        val isEditNationalIdError = false

        Dialog(onDismissRequest = { editingStudent = null }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .heightIn(max = 560.dp)
                    .border(1.dp, BentoGrayOutline, RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Fixed Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.EditCalendar, contentDescription = null, tint = BentoPrimary)
                            BiTextA(ar = uiT("تعديل معلومات الطالب ✏️"), fr = BiFr.of("تعديل معلومات الطالب ✏️"), fontWeight = FontWeight.Bold, color = BentoText)
                        }
                        IconButton(onClick = { editingStudent = null }) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = BentoPrimaryDesc)
                        }
                    }

                    HorizontalDivider(color = BentoGrayOutline)

                    // Scrollable Fields Body (takes up remaining space)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { BiTextA(ar = uiT("الاسم الكامل"), fr = BiFr.of("الاسم الكامل")) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = editFrenchName,
                            onValueChange = { editFrenchName = it },
                            label = { BiTextA(ar = uiT("الاسم بالفرنسية"), fr = BiFr.of("الاسم بالفرنسية")) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = editSchoolId,
                                onValueChange = { input ->
                                    editSchoolId = input
                                },
                                label = { BiTextA(ar = uiT("الرقم المدرسي"), fr = BiFr.of("الرقم المدرسي")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = editNationalId,
                                onValueChange = { input ->
                                    editNationalId = input
                                },
                                label = { BiTextA(ar = uiT("الرقم الوطني"), fr = BiFr.of("الرقم الوطني")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            BiText(ar = uiT("الجنس:"), fr = BiFr.of("الجنس:"), fontWeight = FontWeight.Bold, color = BentoText, fontSize = 13.sp)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BentoLightLavender),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("ذكر", "أنثى").forEach { g ->
                                    val isSel = editGender == g
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSel) BentoPrimary else Color.Transparent)
                                            .clickable { editGender = g }
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = g,
                                            color = if (isSel) Color.White else BentoText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        // الاختيار يُحفظ فور الضغط على أيقونة واتساب؛ الرقم نفسه يُحفظ بزر «حفظ التعديلات»
                        val editWaOwner = ParentWhatsApp.ownerOf(viewModel)
                        GuardianPhoneField(
                            label = uiT("هاتف ولي الأمر الأول"),
                            value = editParentPhone1,
                            onValueChange = { editParentPhone1 = it },
                            slot = ParentWhatsApp.SLOT_1,
                            student = student,
                            owner = editWaOwner
                        )

                        GuardianPhoneField(
                            label = uiT("هاتف ولي الأمر الثاني"),
                            value = editParentPhone2,
                            onValueChange = { editParentPhone2 = it },
                            slot = ParentWhatsApp.SLOT_2,
                            student = student,
                            owner = editWaOwner
                        )

                        GuardianNoWhatsAppRow(student, editWaOwner)

                        OutlinedTextField(
                            value = editBirthDate,
                            onValueChange = { editBirthDate = it },
                            label = { BiTextA(ar = uiT("تاريخ الميلاد"), fr = BiFr.of("تاريخ الميلاد")) },
                            placeholder = { Text("2018/05/21") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = editBirthPlace,
                            onValueChange = { editBirthPlace = it },
                            label = { BiTextA(ar = uiT("مكان الولادة"), fr = BiFr.of("مكان الولادة")) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = editHealthNotes,
                            onValueChange = { editHealthNotes = it },
                            label = { BiTextA(ar = uiT("ملاحظات صحية"), fr = BiFr.of("ملاحظات صحية")) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Sticky Save button (Always visible at the bottom)
                    Button(
                        onClick = {
                            if (editName.isNotBlank()) {
                                viewModel.updateStudent(
                                    id = student.id,
                                    name = editName,
                                    frenchName = editFrenchName,
                                    schoolId = editSchoolId,
                                    nationalId = editNationalId,
                                    healthNotes = editHealthNotes,
                                    parentPhone1 = editParentPhone1,
                                    parentPhone2 = editParentPhone2,
                                    gender = editGender,
                                    birthDate = editBirthDate,
                                    birthPlace = editBirthPlace
                                )
                                editingStudent = null
                                viewingStudent = null // Closes both the edit dialog and the student profile view, returning to student list
                                Toast.makeText(context, com.example.ui.utils.uiT("تم حفظ التعديلات بنجاح! 🟢"), Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = editName.isNotBlank() && !isEditSchoolIdError && !isEditNationalIdError,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                    ) {
                        BiTextA(ar = uiT("حفظ التعديلات"), fr = BiFr.of("حفظ التعديلات"), fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }

    if (showImportStudentsDialog) {
        ImportStudentsDialog(
            viewModel = viewModel,
            section = activeSection,
            existing = classStudents,
            onDismiss = { showImportStudentsDialog = false }
        )
    }

    if (showAddStudentDialog) {
        val onSaveStudent = {
            if (studentName.isNotBlank()) {
                viewModel.addStudent(
                    name = studentName,
                    classId = activeSection.id,
                    frenchName = studentFrenchName,
                    schoolId = studentSchoolId,
                    nationalId = studentNationalId,
                    healthNotes = studentHealthNotes,
                    parentPhone1 = studentParentPhone1,
                    parentPhone2 = studentParentPhone2,
                    gender = studentGender,
                    birthDate = studentBirthDate,
                    birthPlace = studentBirthPlace
                )
                // Clear fields
                studentName = ""
                studentFrenchName = ""
                studentSchoolId = ""
                studentNationalId = ""
                studentHealthNotes = ""
                studentParentPhone1 = ""
                studentParentPhone2 = ""
                studentGender = "ذكر"
                studentBirthDate = ""
                studentBirthPlace = ""
                showAddStudentDialog = false
                Toast.makeText(context, com.example.ui.utils.uiT("تم تسجيل الطالب بنجاح! 🎉"), Toast.LENGTH_SHORT).show()
            }
        }

        Dialog(onDismissRequest = { showAddStudentDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .heightIn(max = 620.dp)
                    .border(1.dp, BentoGrayOutline, RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Fixed Sticky Header (Always visible at the top)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { showAddStudentDialog = false }) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = BentoPrimaryDesc)
                        }
                        Text(
                            text = uiT("طالب جديد ➕"),
                            fontWeight = FontWeight.Bold,
                            color = BentoText,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Button(
                            onClick = onSaveStudent,
                            enabled = studentName.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BentoPrimary,
                                disabledContainerColor = BentoGrayOutline.copy(alpha = 0.5f)
                            )
                        ) {
                            BiTextA(ar = uiT("حفظ"), fr = BiFr.of("حفظ"), fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    HorizontalDivider(color = BentoGrayOutline.copy(alpha = 0.5f))

                    // Scrollable form fields container
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        OutlinedTextField(
                            value = studentName,
                            onValueChange = { studentName = it },
                            label = { BiTextA(ar = uiT("الاسم الكامل للتلميذ (بالعربية)"), fr = BiFr.of("الاسم الكامل للتلميذ (بالعربية)")) },
                            modifier = Modifier.fillMaxWidth().testTag("add_student_name_input"),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = studentFrenchName,
                            onValueChange = { studentFrenchName = it },
                            label = { BiTextA(ar = uiT("الاسم بالفرنسية (اختياري)"), fr = BiFr.of("الاسم بالفرنسية (اختياري)")) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = studentSchoolId,
                                onValueChange = { input ->
                                    studentSchoolId = input
                                },
                                label = { BiTextA(ar = uiT("الرقم المدرسي"), fr = BiFr.of("الرقم المدرسي")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = studentNationalId,
                                onValueChange = { input ->
                                    studentNationalId = input
                                },
                                label = { BiTextA(ar = uiT("الرقم الوطني"), fr = BiFr.of("الرقم الوطني")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }

                        // Gender Button Option
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            BiText(ar = uiT("الجنس:"), fr = BiFr.of("الجنس:"), fontWeight = FontWeight.Bold, color = BentoText, fontSize = 13.sp)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BentoLightLavender),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("ذكر", "أنثى").forEach { g ->
                                    val isSel = studentGender == g
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSel) BentoPrimary else Color.Transparent)
                                            .clickable { studentGender = g }
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = g,
                                            color = if (isSel) Color.White else BentoText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = studentParentPhone1,
                            onValueChange = { studentParentPhone1 = it },
                            label = { BiTextA(ar = uiT("هاتف ولي الأمر الأول"), fr = BiFr.of("هاتف ولي الأمر الأول")) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone)
                        )

                        OutlinedTextField(
                            value = studentParentPhone2,
                            onValueChange = { studentParentPhone2 = it },
                            label = { BiTextA(ar = uiT("هاتف ولي الأمر الثاني (اختياري)"), fr = BiFr.of("هاتف ولي الأمر الثاني (اختياري)")) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone)
                        )

                        OutlinedTextField(
                            value = studentBirthDate,
                            onValueChange = { studentBirthDate = it },
                            label = { BiTextA(ar = uiT("تاريخ الميلاد (اختياري)"), fr = BiFr.of("تاريخ الميلاد (اختياري)")) },
                            placeholder = { Text("2018/05/21") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = studentBirthPlace,
                            onValueChange = { studentBirthPlace = it },
                            label = { BiTextA(ar = uiT("مكان الولادة (اختياري)"), fr = BiFr.of("مكان الولادة (اختياري)")) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = studentHealthNotes,
                            onValueChange = { studentHealthNotes = it },
                            label = { BiTextA(ar = uiT("ملاحظات صحية أو صعوبات تعلم (اختياري)"), fr = BiFr.of("ملاحظات صحية أو صعوبات تعلم (اختياري)")) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    HorizontalDivider(color = BentoGrayOutline.copy(alpha = 0.5f))

                    // Fixed Sticky Footer (Always visible at the bottom)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Button(
                            onClick = onSaveStudent,
                            enabled = studentName.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BentoPrimary,
                                disabledContainerColor = BentoGrayOutline.copy(alpha = 0.5f)
                            )
                        ) {
                            BiTextA(ar = uiT("حفظ وتسجيل الطالب"), fr = BiFr.of("حفظ وتسجيل الطالب"), fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, valueColor: Color = BentoText, trailing: (@Composable () -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(BentoLightLavender.copy(alpha = 0.3f))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = BentoPrimary, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, fontSize = 11.sp, color = BentoPrimaryDesc, fontWeight = FontWeight.Normal)
            Text(text = value.ifBlank { "غير مسجل" }, fontSize = 13.5.sp, color = valueColor, fontWeight = FontWeight.Bold)
        }
        if (trailing != null) trailing()
    }
}

/** نافذة دفتر غياب المعلمين (من وثائق المدير). */
@Composable
fun TeachersRegisterDialog(section: ClassSection, viewModel: TeacherViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val regPrefs = remember(context) { context.getSharedPreferences("teacher_settings_prefs", android.content.Context.MODE_PRIVATE) }
    val regKey = "teachers_register_names_" + section.schoolName.trim()
    // جدول: كل معلم في سطر مستقل (خانة اسم واحدة) فلا يختلط على المستخدم سطر بآخر ولا تدخل مسافات أو أسطر زائدة
    val names = remember {
        val saved = (regPrefs.getString(regKey, "") ?: "").lines().map { it.trim() }.filter { it.isNotEmpty() }
        androidx.compose.runtime.mutableStateListOf<String>().apply {
            if (saved.isEmpty()) { add(""); add(""); add("") } else addAll(saved)
        }
    }
    fun clean(x: String) = x.replace(Regex("\\s+"), " ").trim()
    val regCount = names.count { clean(it).isNotEmpty() }
    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text("📒 دفتر غياب المعلمين", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("اكتب اسم كل معلم في سطر مستقل. ستُحفظ الأسماء لهذه المدرسة.", fontSize = 12.sp)
                names.forEachIndexed { i, nm ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${i + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(22.dp))
                        OutlinedTextField(
                            value = nm,
                            onValueChange = { v -> names[i] = v.replace("\n", " ") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            placeholder = { Text("اسم المعلم", fontSize = 12.sp) }
                        )
                        IconButton(onClick = { if (names.size > 1) names.removeAt(i) else names[i] = "" }) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color(0xFFD32F2F))
                        }
                    }
                }
                OutlinedButton(
                    onClick = { if (names.size < 30) names.add("") },
                    enabled = names.size < 30,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("إضافة معلم", fontWeight = FontWeight.Bold)
                }
                Text(
                    "عدد المعلمين: $regCount (الحد الأقصى 30) — بعد الأسماء 3 خانات فارغة لأسماء جديدة. الدفتر 60 صفحة. إذا تركت الأسماء فارغة يُسحب الدفتر فارغاً بـ 8 أسطر للمعلمين لتسجّلها يدوياً.",
                    fontSize = 11.sp, color = Color.Gray
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = regCount in 0..30,
                onClick = {
                    val teachersList = names.map { clean(it) }.filter { it.isNotEmpty() }
                    regPrefs.edit().putString(regKey, teachersList.joinToString("\n")).apply()
                    onDismiss()
                    viewModel.runWithLoading("جاري إنشاء دفتر غياب المعلمين (60 صفحة)...") {
                        val html = HtmlReportHelper.generateTeachersRegisterHtml(context, section, teachersList, extraRows = if (teachersList.isEmpty()) 8 else 3)
                        HtmlReportHelper.shareHtmlAsPdf(context, html, "دفتر_غياب_المعلمين_${section.schoolName.trim().replace(" ", "_")}.pdf")
                    }
                }
            ) { Text("📥 إنشاء الدفتر", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = { onDismiss() }) { Text("إلغاء") } }
    )
}

/** وثيقة في قائمة «وثائق المدير»: رمز وعنوان وشرح عملها وإجراء السحب. */
private class DirectorDoc(val icon: String, val title: String, val role: String, val action: () -> Unit)

/** نافذة «وثائق المدير»: وثائق مجمّعة في أقسام، لكل وثيقة شرح عملها قبل السحب. */
@Composable
fun DirectorDocsDialog(sections: List<ClassSection>, viewModel: TeacherViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val sec = sections.maxByOrNull { it.id }!!
    var showTeachersRegister by remember { mutableStateOf(false) }
    var pendingDoc by remember { mutableStateOf<(() -> Unit)?>(null) }
    val school = sec.schoolName.trim().replace(" ", "_")
    fun pdf(loading: String, file: String, landscape: Boolean = false, html: () -> String) {
        onDismiss()
        viewModel.runWithLoading(loading) { HtmlReportHelper.shareHtmlAsPdf(context, html(), file, landscape) }
    }
    fun adminDoc(icon: String, ar: String, fr: String, cols: List<String>, widths: List<Int>, role: String) =
        DirectorDoc(icon, ar, role) {
            pdf("جاري إنشاء $ar...", "${ar.replace(" ", "_")}_$school.pdf", cols.size > 6) {
                HtmlReportHelper.generateAdminRegisterHtml(context, sec, ar, fr, cols, widths)
            }
        }
    val groups: List<Pair<String, List<DirectorDoc>>> = listOf(
        "👥 المعلمون والعاملون" to listOf(
            adminDoc("👥", "سجل قيد الأشخاص", "Cahier matricule du personnel",
                listOf("الاسم واللقب|Noms et prénoms", "الدليل|Matricule", "الوظيفة|Fonction", "الرتبة|Grade", "الدرجة|Echelon",
                    "تاريخ الوصول إلى المدرسة|Date d'arrivée", "تاريخ الذهاب عن المدرسة|Date de départ", "الملاحظات|Observations"),
                listOf(18, 10, 14, 9, 8, 12, 13, 16),
                "ملف العاملين في المدرسة: تسجّل فيه بيانات كل معلم وإداري (الاسم، الدليل، الوظيفة، الرتبة، الدرجة) وتاريخ وصوله إلى المدرسة وذهابه عنها."),
            DirectorDoc("📒", "دفتر غياب المعلمين", "تسجّل فيه حضور المعلمين كل يوم: ساعة البدء وساعة المغادرة والتوقيع. تكتب أسماء المعلمين مرة واحدة ثم يُسحب الدفتر (60 صفحة).") { showTeachersRegister = true },
            adminDoc("📣", "سجل الاستدعاء لجلسات المعلمين", "Registre des convocations aux réunions",
                listOf("تاريخ الاستدعاء|Date de convocation", "موعد الجلسة|Date de la réunion", "الموضوع / جدول الأعمال|Objet / Ordre du jour", "المعلم المستدعى|Maître convoqué", "توقيع الاستلام|Signature de réception"), listOf(13, 13, 30, 24, 20),
                "يثبت أنك استدعيت كل معلم إلى اجتماع محدد وفي أي موعد وبأي موضوع، وتوقيع المعلم يثبت أنه استلم الاستدعاء."),
            adminDoc("📊", "سجل تقرير العلامات الإدارية للمعلمين", "Registre des notes administratives des maîtres",
                listOf("اسم المعلم|Nom du maître", "القسم|Classe", "تاريخ التقييم|Date d'évaluation", "العلامة الإدارية / 20|Note administrative / 20", "ملاحظات المدير|Observations du directeur", "توقيع المعلم|Signature du maître"), listOf(22, 10, 12, 12, 28, 16),
                "تدوّن فيه علامة المدير الإدارية لكل معلم من 20 مع ملاحظاتك وتوقيع المعلم، ويُرجع إليه عند التقييم."),
            DirectorDoc("📝", "دفتر محاضر اجتماع المعلمين", "تكتب فيه محضر كل اجتماع: الحاضرون والغائبون وجدول الأعمال والمشاكل والقرارات المتخذة، مع توقيع سكرتير الجلسة والمدير.") {
                pdf("جاري إنشاء دفتر محاضر اجتماع المعلمين...", "دفتر_محاضر_اجتماع_المعلمين_$school.pdf") { HtmlReportHelper.generateCouncilPvHtml(context, sec) }
            }
        ),
        "✉️ المراسلات والمنشورات" to listOf(
            adminDoc("✉️", "سجل المراسلات", "Registre de correspondance",
                listOf("التاريخ|Date", "الجهة|Organisme", "الموضوع|Objet", "المرجع|Référence", "الملاحظات|Observations"), listOf(12, 20, 30, 14, 24),
                "يجمع مراسلات المدرسة الرسمية مع الجهات الأخرى (المفتشية، الإدارة الجهوية، أولياء الأمور…) حسب التاريخ والموضوع."),
            adminDoc("📤", "سجل الصادرات", "Registre du courrier départ",
                listOf("التاريخ|Date", "المرسل إليه|Destinataire", "الموضوع|Objet", "المرفقات|Pièces jointes", "الملاحظات|Observations"), listOf(12, 22, 30, 14, 22),
                "تسجّل فيه كل رسالة أو وثيقة تخرج من المدرسة: إلى من أُرسلت ومتى وفي أي موضوع. يثبت أن المدرسة أرسلتها."),
            adminDoc("📥", "سجل الواردات", "Registre du courrier arrivée",
                listOf("تاريخ الوصول|Date d'arrivée", "الجهة المرسلة|Expéditeur", "رقم وتاريخ المراسلة|N° et date du courrier", "الموضوع|Objet", "الإجراء المتخذ|Suite donnée"), listOf(12, 20, 16, 28, 24),
                "تسجّل فيه كل رسالة أو وثيقة تصل إلى المدرسة: من أرسلها ومتى وصلت وما الإجراء المتخذ بشأنها."),
            adminDoc("📜", "سجل المنشورات والتعليمات", "Registre des circulaires et instructions",
                listOf("التاريخ|Date", "مصدر المنشور|Source", "رقمه وتاريخه|N° et date", "الموضوع|Objet", "ملاحظات|Observations"), listOf(11, 20, 16, 33, 20),
                "يحفظ المنشورات والتعليمات الرسمية الواردة من الجهات العليا مع مصدرها ورقمها وتاريخها، ليرجع إليها المدير والمعلمون."),
            adminDoc("🤝", "سجل التعاون مع الشركاء", "Registre de coopération avec les partenaires",
                listOf("التاريخ|Date", "الشريك|Partenaire", "نوع التعاون / النشاط|Type de coopération / Activité", "النتائج|Résultats", "الملاحظات|Observations"), listOf(11, 20, 28, 22, 19),
                "يدوّن أنشطة التعاون بين المدرسة وجهات خارجية (جمعية آباء، منظمة، مؤسسة…): من الشريك وما نوع التعاون وما النتائج.")
        ),
        "🏫 المدرسة والقسم" to listOf(
            DirectorDoc("🪑", "دفتر أثاث القسم", "جرد أثاث القسم: اسم كل قطعة ووضعيتها (جيدة/متوسطة/رديئة) وعددها وتاريخ وصولها.") {
                pdf("جاري إنشاء دفتر أثاث القسم...", "دفتر_أثاث_القسم_${sec.name.trim().replace(" ", "_")}.pdf") { HtmlReportHelper.generateClassInventoryHtml(context, sec) }
            },
            DirectorDoc("🚪", "دفتر زيارات المدرسة", "يسجّل فيه كل زائر للمدرسة (مفتش، مسؤول، ولي أمر…): تاريخ الزيارة واسمه ووظيفته وهدفه وملاحظاته وتوقيعه.") {
                pdf("جاري إنشاء دفتر زيارات المدرسة...", "دفتر_زيارات_المدرسة_$school.pdf") { HtmlReportHelper.generateSchoolVisitsHtml(context, sec) }
            },
            adminDoc("⏰", "سجل التأخير داخل القسم", "Registre des retards",
                listOf("التاريخ|Date", "الاسم|Nom", "القسم|Classe", "ساعة الوصول|Heure d'arrivée", "سبب التأخر|Motif du retard", "الإجراء المتخذ|Mesure prise"), listOf(11, 22, 10, 11, 22, 24),
                "يدوّن من تأخر عن الدخول إلى القسم: من هو وفي أي ساعة وصل وما السبب وما الإجراء المتخذ."),
            DirectorDoc("🎓", "سجل العمل التربوي", "صفحة متابعة تبيّن حال المدرسة تربويًا: التجهيزات الموجودة وما يطبقه المعلمون (التخطيط، التمارين، التقييمات، الامتحانات) ونتائج التلاميذ، مع الإجراءات المقترحة وتوقيع المدير والمفتش.") {
                pdf("جاري إنشاء سجل العمل التربوي...", "سجل_العمل_التربوي_$school.pdf") { HtmlReportHelper.generatePedagogicalWorkHtml(context, sec) }
            }
        )
    )
    pendingDoc?.let { act ->
        FrSchoolConfirmDialog(sec, onDismiss = { pendingDoc = null }) { pendingDoc = null; act() }
    }
    if (showTeachersRegister) {
        TeachersRegisterDialog(sec, viewModel, onDismiss = { showTeachersRegister = false; onDismiss() })
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🗂️ وثائق المدير", fontWeight = FontWeight.Bold) },
        text = {
            val docsScroll = rememberScrollState()
            Box {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .verticalScrollbar(docsScroll)
                    .verticalScroll(docsScroll)
                    .padding(end = 8.dp)
            ) {
                Text("كل دفتر يُسحب فارغًا وبغلاف جاهز، لتطبعه وتملأ بياناته بخط اليد.", fontSize = 12.sp, color = Color.Gray)
                groups.forEach { (groupTitle, docs) ->
                    Text(groupTitle, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
                    docs.forEach { d ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F7FA)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${d.icon} ${d.title}", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                Text(d.role, fontSize = 11.5.sp, color = Color(0xFF455A64), lineHeight = 17.sp)
                                Button(onClick = { pendingDoc = d.action }, modifier = Modifier.fillMaxWidth()) {
                                    Text("📥 سحب الدفتر", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
            if (docsScroll.canScrollForward) {
                Surface(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xE6534AB7)
                ) {
                    Text("⬇ يوجد المزيد من الدفاتر في الأسفل", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("إغلاق") } }
    )
}

/** نص الإشراف على التطبيق، يظهر في واجهة الدخول وواجهة اختيار السنة الدراسية. */
private const val APP_SUPERVISION_TEXT =
    "تَطْبِيقُ دَفْتَرِ الْمُعَلِّمِ مِنْ إِشْرَافِ مَجْمُوعَةٍ مِنْ مُفَتِّشِي التَّعْلِيمِ الْأَسَاسِيِّ، وَمُكَوِّنِي مَدَارِسِ تَكْوِينِ الْمُعَلِّمِينَ، وَالْمُهَنْدِسِينَ، لِتَسْهِيلِ عَمَلِ الْمُعَلِّمِ."

private const val APP_SUPERVISION_TEXT_FR =
    "L'application Cahier de l'enseignant est supervisée par un groupe d'inspecteurs de l'enseignement fondamental, de formateurs des écoles de formation des enseignants et d'ingénieurs, afin de faciliter le travail de l'enseignant."

/** نافذة «معلوماتي الشخصية والحساب»: تُستعمل من واجهة اختيار السنة ومن أعلى القائمة الجانبية. */
@Composable
fun AccountProfileDialogs(viewModel: TeacherViewModel, show: Boolean, onDismiss: () -> Unit) {
    var showDeleteAccountConfirmDialog by remember { mutableStateOf(false) }
    val currentUser by viewModel.currentUser.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val context = LocalContext.current

    // --- Profile Info Dialog ---
    if (show) {
        AlertDialog(
            onDismissRequest = { onDismiss() },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(com.example.ui.theme.BentoSoftPurpleContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = com.example.ui.theme.BentoSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = uiT("معلوماتي الشخصية والحساب 👤"),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = com.example.ui.theme.BentoText
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Profile Info Box
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Email
                            Column {
                                Text(
                                    text = uiT("البريد الإلكتروني 📧"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = com.example.ui.theme.BentoPrimaryDesc,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = currentUser?.email ?: "لا يوجد بريد إلكتروني",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = com.example.ui.theme.BentoText
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                            // UID
                            Column {
                                Text(
                                    text = uiT("معرف المعلم الفريد (UID) 🔑"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = com.example.ui.theme.BentoPrimaryDesc,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = currentUser?.uid ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = com.example.ui.theme.BentoText,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    IconButton(
                                        onClick = {
                                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                            val clip = android.content.ClipData.newPlainText("UID", currentUser?.uid ?: "")
                                            clipboard.setPrimaryClip(clip)
                                            Toast.makeText(context, com.example.ui.utils.uiT("تم نسخ معرف المعلم (UID)"), Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "نسخ",
                                            tint = com.example.ui.theme.BentoPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    HorizontalDivider()
                            com.example.ui.screens.AppLockCompactRow()

                    // Sign Out Button underneath info
                    Button(
                        onClick = {
                            viewModel.signOutTeacherWithCheck(
                                onBlocked = { msg ->
                                    Toast.makeText(context, com.example.ui.utils.uiT(msg), Toast.LENGTH_LONG).show()
                                },
                                onSuccess = {
                                    onDismiss()
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF57C00)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        BiTextA(ar = uiT("تسجيل الخروج من الحساب"), fr = BiFr.of("تسجيل الخروج من الحساب"), color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    // Delete Account Button
                    OutlinedButton(
                        onClick = {
                            showDeleteAccountConfirmDialog = true
                        },
                        border = BorderStroke(1.dp, Color(0xFFD32F2F)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD32F2F)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFD32F2F))
                        Spacer(modifier = Modifier.width(8.dp))
                        BiTextA(ar = uiT("حذف الحساب نهائياً ⚠️"), fr = BiFr.of("حذف الحساب نهائياً ⚠️"), fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { onDismiss() }) {
                    BiTextA(ar = uiT("إغلاق"), fr = BiFr.of("إغلاق"), fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // --- Delete Account Warning & Confirmation Dialog ---
    var deleteAccountCode by remember { mutableStateOf("") }
    LaunchedEffect(showDeleteAccountConfirmDialog) { if (!showDeleteAccountConfirmDialog) deleteAccountCode = "" }
    if (showDeleteAccountConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountConfirmDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFD32F2F))
                    BiTextA(ar = uiT("تحذير أمني هام جداً! ⚠️"), fr = BiFr.of("تحذير أمني هام جداً! ⚠️"), fontWeight = FontWeight.Black, color = Color(0xFFD32F2F))
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()), 
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BiTextA(ar = uiT("هل أنت متأكد تماماً من رغبتك في حذف حسابك الدراسي بالكامل؟"), fr = BiFr.of("هل أنت متأكد تماماً من رغبتك في حذف حسابك الدراسي بالكامل؟"), fontWeight = FontWeight.Bold, color = com.example.ui.theme.BentoText)
                    
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFFFCDD2))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BiText(ar = uiT("ما يترتب على حذف الحساب 🔴:"), fr = BiFr.of("ما يترتب على حذف الحساب 🔴:"), fontWeight = FontWeight.Bold, color = Color(0xFFC62828), fontSize = 13.sp)
                            BiText(ar = uiT("• سيتم حذف كافة الأقسام الدراسية المسجلة باسمك."), fr = BiFr.of("• سيتم حذف كافة الأقسام الدراسية المسجلة باسمك."), fontSize = 12.sp, color = Color(0xFFD32F2F))
                            BiText(ar = uiT("• سيتم مسح جميع الطلاب المسجلين ودرجاتهم وتفاصيلهم."), fr = BiFr.of("• سيتم مسح جميع الطلاب المسجلين ودرجاتهم وتفاصيلهم."), fontSize = 12.sp, color = Color(0xFFD32F2F))
                            BiText(ar = uiT("• سيتم حذف أقسامك وحالة تفعيلها وإعلاناتك من الخادم نهائياً."), fr = BiFr.of("• سيتم حذف أقسامك وحالة تفعيلها وإعلاناتك من الخادم نهائياً."), fontSize = 12.sp, color = Color(0xFFD32F2F))
                            BiText(ar = uiT("• سيتم مسح الذاكرة المحلية والملفات من هذا الهاتف بالكامل."), fr = BiFr.of("• سيتم مسح الذاكرة المحلية والملفات من هذا الهاتف بالكامل."), fontSize = 12.sp, color = Color(0xFFD32F2F))
                            BiText(ar = uiT("• لن تتمكن من استرجاع أي بيانات أو تراجع عن هذا الإجراء أبداً."), fr = BiFr.of("• لن تتمكن من استرجاع أي بيانات أو تراجع عن هذا الإجراء أبداً."), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFFC62828))
                        }
                    }
                    
                    Text(
                        text = uiT("عند التأكيد، سيتم مسح كافة ملفاتك وصورك وحسابك نهائياً من النظام."),
                        style = MaterialTheme.typography.bodySmall,
                        color = com.example.ui.theme.BentoPrimaryDesc
                    )
                    Text(
                        text = uiT("ادخل الرقم 9999 لحذف الحساب فى الخانة:"),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFD32F2F)
                    )
                    OutlinedTextField(
                        value = deleteAccountCode,
                        onValueChange = { deleteAccountCode = it.trim() },
                        placeholder = { BiTextA(ar = uiT("أدخل 9999 هنا"), fr = BiFr.of("أدخل 9999 هنا")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = deleteAccountCode == "9999",
                    onClick = {
                        showDeleteAccountConfirmDialog = false
                        onDismiss()
                        viewModel.deleteTeacherAccount { success, message ->
                            Toast.makeText(context, com.example.ui.utils.uiT(message), Toast.LENGTH_LONG).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    BiTextA(ar = uiT("نعم، احذف حسابي وبياناتي نهائياً"), fr = BiFr.of("نعم، احذف حسابي وبياناتي نهائياً"), color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountConfirmDialog = false }) {
                    BiTextA(ar = uiT("إلغاء والتراجع"), fr = BiFr.of("إلغاء والتراجع"), fontWeight = FontWeight.Bold)
                }
            }
        )
    }

}

@Composable
fun BentoDashboard(
    viewModel: TeacherViewModel,
    classSections: List<ClassSection>,
    allStudents: List<Student>,
    showStats: Boolean = false
) {
    var showProfileDialog by remember { mutableStateOf(false) }

    val currentUser by viewModel.currentUser.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val context = LocalContext.current

    AccountProfileDialogs(viewModel, showProfileDialog) { showProfileDialog = false }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Header Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showProfileDialog = true }
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(com.example.ui.theme.BentoSoftPurpleContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = com.example.ui.theme.BentoSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    val currentUserState by viewModel.currentUser.collectAsState()
                    com.example.ui.utils.BiText(
                        ar = "دفتر المعلم",
                        fontSize = 16.sp,
                        frSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = com.example.ui.theme.BentoText,
                        maxLines = 2
                    )
                }
                // شعار الدولة بعد كلمة «دفتر المعلم» بنفس حجم أيقونة الوجه
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(com.example.ui.theme.BentoSoftPurpleContainer),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.img_mauritania_emblem),
                        contentDescription = null,
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // نص الإشراف أسفل عنوان «دفتر المعلم»
        if (!BiFr.enabled) Text(
            text = APP_SUPERVISION_TEXT,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = com.example.ui.theme.BentoText.copy(alpha = 0.75f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        )
        if (BiFr.enabled) Text(
            text = APP_SUPERVISION_TEXT_FR,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            color = com.example.ui.theme.BentoText.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp)
        )

        if (showStats) {
            StudentAndClassesStatsCard(
                classSections = classSections,
                allStudents = allStudents,
                appLanguage = appLanguage
            )
        }
    }
}

@Composable
fun StudentAndClassesStatsCard(
    classSections: List<ClassSection>,
    allStudents: List<Student>,
    appLanguage: String
) {
    val femaleCount = allStudents.count { com.example.ui.utils.isGirlGender(it.gender) }
    val maleCount = allStudents.size - femaleCount

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Card A: Total registered
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, com.example.ui.theme.BentoGrayOutline, RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.BentoLightLavender),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(com.example.ui.theme.BentoPrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = com.example.ui.theme.BentoPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "${allStudents.size}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = com.example.ui.theme.BentoPrimary
                    )
                }
                Column {
                    Text(
                        text = AppLocalization.tr("total_registered_students", "الطلاب المسجلين كلياً", appLanguage),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = com.example.ui.theme.BentoPrimaryDesc
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("👦 $maleCount ${AppLocalization.tr("male_count_label", "ذكور", appLanguage)}", style = MaterialTheme.typography.bodyMedium, color = com.example.ui.theme.BentoPrimary, fontWeight = FontWeight.SemiBold)
                        Text("•", style = MaterialTheme.typography.bodyMedium, color = com.example.ui.theme.BentoPrimaryDesc)
                        Text("👧 $femaleCount ${AppLocalization.tr("female_count_label", "إناث", appLanguage)}", style = MaterialTheme.typography.bodyMedium, color = com.example.ui.theme.BentoSecondary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        var showAllStats by remember { mutableStateOf(false) }
        if (showAllStats) {
            AlertDialog(
                onDismissRequest = { showAllStats = false },
                title = { Text("📊 إحصائيات التلاميذ", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    ) {
                        classSections.forEach { section ->
                            val sts = allStudents.filter { it.classId == section.id }
                            val girls = sts.count { com.example.ui.utils.isGirlGender(it.gender) }
                            val boys = sts.size - girls
                            val ages = sts.mapNotNull { studentAgeYears(it.birthDate) }
                            val noDate = sts.count { studentAgeYears(it.birthDate) == null }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(com.example.ui.theme.BentoLightLavender.copy(alpha = 0.4f))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    section.getFormattedName().replace(Regex("\\s*\\[.*?\\]"), "").trim() + " (${sts.size})",
                                    fontWeight = FontWeight.Bold, fontSize = 13.sp
                                )
                                Text("👦 الأولاد: $boys    👧 البنات: $girls", fontSize = 12.sp)
                                if (ages.isNotEmpty()) {
                                    Text("أكبر سن: ${ages.max()} سنة", fontSize = 12.sp)
                                    Text("أصغر سن: ${ages.min()} سنة", fontSize = 12.sp)
                                } else {
                                    Text("أكبر سن / أصغر سن: غير متوفر", fontSize = 12.sp, color = Color.Gray)
                                }
                                if (noDate > 0) {
                                    Text("بدون تاريخ ميلاد: $noDate", fontSize = 12.sp, color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showAllStats = false }) { Text("إغلاق") } }
            )
        }

        // Card B: Sections Distribution / Counts per Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, com.example.ui.theme.BentoGrayOutline, RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.BentoSoftPurpleContainer),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(com.example.ui.theme.BentoSecondary.copy(alpha = 0.15f))
                            .clickable { showAllStats = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assessment,
                            contentDescription = null,
                            tint = com.example.ui.theme.BentoSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "${classSections.size} ${AppLocalization.tr("sections_count_label", "أقسام", appLanguage)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = com.example.ui.theme.BentoSecondary
                    )
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = AppLocalization.tr("students_per_section_title", "عدد الطلاب لكل قسم:", appLanguage),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = com.example.ui.theme.BentoPrimaryDesc
                    )
                    if (classSections.isEmpty()) {
                        Text(
                            text = AppLocalization.tr("no_sections_yet", "لا توجد أقسام حالياً", appLanguage),
                            style = MaterialTheme.typography.labelSmall,
                            color = com.example.ui.theme.BentoSecondary.copy(alpha = 0.7f)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            classSections.forEach { section ->
                                val count = allStudents.count { it.classId == section.id }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "• ${section.getFormattedName()}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = com.example.ui.theme.BentoText,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "$count ${if (count == 1) AppLocalization.tr("student_unit_singular", "طالب", appLanguage) else AppLocalization.tr("student_unit_plural", "طلاب", appLanguage)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = com.example.ui.theme.BentoSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClassProgressIndicatorSection(
    progress: AnnualProgress,
    modifier: Modifier = Modifier,
    appLanguage: String = "ar"
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, com.example.ui.theme.BentoGrayOutline, RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Title & Icon Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(com.example.ui.theme.BentoLightLavender),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Assessment,
                        contentDescription = null,
                        tint = com.example.ui.theme.BentoPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = AppLocalization.tr("annual_results_progress", "تقدم رصد نتائج الفصل السنوي", appLanguage),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = com.example.ui.theme.BentoText
                    )
                    Text(
                        text = AppLocalization.tr("results_progress_subtitle", "متابعة نسبية تظهر اكتمال إدخال علامات المواد والطلاب", appLanguage),
                        style = MaterialTheme.typography.bodySmall,
                        color = com.example.ui.theme.BentoPrimaryDesc
                    )
                }
            }

            // Annual Indicator Container (Highlighted in Bento Secondary Theme)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = com.example.ui.theme.BentoSecondaryContainer.copy(alpha = 0.6f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(com.example.ui.theme.BentoSecondary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${(progress.percentage * 100).toInt()}%",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = AppLocalization.tr("overall_annual_progress", "معدل التقدم السنوي العام", appLanguage),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = com.example.ui.theme.BentoSecondary
                            )
                            Text(
                                text = "${progress.totalEntered} / ${progress.totalRequired} " + AppLocalization.tr("grade_points_unit", "درجة", appLanguage),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = com.example.ui.theme.BentoPrimaryDesc
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(fraction = progress.percentage)
                                    .clip(CircleShape)
                                    .background(com.example.ui.theme.BentoSecondary)
                            )
                        }
                    }
                }
            }

            // Terms Progress row (Each term detailed)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                progress.termProgresses.forEach { termProg ->
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.BentoBg),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val termDisplayName = when (termProg.termId) {
                                1 -> AppLocalization.tr("term_1_short", "الفصل الأول", appLanguage)
                                2 -> AppLocalization.tr("term_2_short", "الفصل الثاني", appLanguage)
                                3 -> AppLocalization.tr("term_3_short", "الفصل الثالث", appLanguage)
                                else -> termProg.name
                            }
                            Text(
                                text = termDisplayName,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = com.example.ui.theme.BentoText
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${(termProg.percentage * 100).toInt()}%",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Black,
                                    color = com.example.ui.theme.BentoPrimary
                                )
                                Text(
                                    text = "${termProg.enteredCount}/${termProg.totalRequired}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = com.example.ui.theme.BentoPrimaryDesc,
                                    fontSize = 9.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(fraction = termProg.percentage)
                                        .clip(CircleShape)
                                        .background(com.example.ui.theme.BentoPrimary)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 0: CLASSES AND STUDENTS ---
// Official Administrative Order of Mauritanian Wilayas (الترتيب الإداري الرسمي لولايات الجمهورية الإسلامية الموريتانية 01-15)
val mauritanianWilayas = listOf(
    "الحوض الشرقي", // 01
    "الحوض الغربي",  // 02
    "لعصابه",        // 03
    "كوركول",        // 04
    "لبراكنه",       // 05
    "اترارزه",       // 06
    "آدرار",         // 07
    "داخلت نواذيبو",  // 08
    "تكانت",         // 09
    "كيدي ماغا",     // 10
    "تيرس زمور",     // 11
    "إنشيري",        // 12
    "نواكشوط الشمالية", // 13
    "نواكشوط الغربية",  // 14
    "نواكشوط الجنوبية"  // 15
)

val moughataasByWilaya = mapOf(
    "الحوض الشرقي" to listOf("النعمة", "تمبدغة", "آمرج", "باسكنو", "جكني", "ولاته", "عدل بكرو", "انبيكت لحواش"),
    "الحوض الغربي" to listOf("لعيون", "الطينطان", "كوبني", "تامشكط", "اطويل"),
    "لعصابه" to listOf("كيفه", "كرو", "كنكوصة", "بومديد", "باركيول"),
    "كوركول" to listOf("كيهيدي", "مونغل", "مقامة", "إمبود", "لكصيبة"),
    "لبراكنه" to listOf("ألاك", "بوكى", "بابابى", "مبان", "مقطع لحجار", "مال"),
    "اترارزه" to listOf("روصو", "بوتلميت", "المذرذرة", "واد الناقة", "اركيز", "كرمسين", "انتيكان"),
    "آدرار" to listOf("أطار", "شنقيط", "وادان", "أوجفت"),
    "داخلت نواذيبو" to listOf("نواذيبو", "الشامي"),
    "تكانت" to listOf("تجكجة", "المجرية", "تيشيت"),
    "كيدي ماغا" to listOf("سيلبابي", "ولد ينجة", "غابو", "ومبو"),
    "تيرس زمور" to listOf("ازويرات", "فديرك", "بير أم اكرين"),
    "إنشيري" to listOf("أكجوجت", "بنشاب"),
    "نواكشوط الشمالية" to listOf("دار النعيم", "تيارت", "توجنين"),
    "نواكشوط الغربية" to listOf("تفرغ زينة", "لكصر", "السبخة"),
    "نواكشوط الجنوبية" to listOf("عرفات", "الميناء", "الرياض")
)

@Composable
fun CreateClassDialog(
    initialAcademicYear: String,
    autoAcademicYear: String,
    existingClasses: List<ClassSection>,
    onDismiss: () -> Unit,
    onClassCreated: (schoolName: String, level: Int, sectionName: String, wilaya: String, moughataa: String, academicYear: String) -> Unit
) {
    // آخر قسم أنشأه المعلم: منه نأخذ الولاية والمقاطعة واسم المدرسة، فلا يعيد اختيارها لكل قسم جديد
    val lastClass = remember { existingClasses.maxByOrNull { it.id } }
    var schoolName by remember { mutableStateOf(lastClass?.schoolName?.trim().orEmpty()) }
    val dirContext = androidx.compose.ui.platform.LocalContext.current
    var selectedLevel by remember { mutableStateOf(1) }
    val defaultWilaya = remember { lastClass?.wilaya?.takeIf { it.isNotBlank() } ?: mauritanianWilayas.first() }
    val defaultMoughataa = remember { lastClass?.moughataa?.takeIf { it.isNotBlank() } ?: firstMoughataa(dirContext, defaultWilaya) }
    var selectedWilaya by remember { mutableStateOf(defaultWilaya) }
    var selectedMoughataa by remember { mutableStateOf(defaultMoughataa) }
    var academicYear by remember { mutableStateOf(initialAcademicYear.ifBlank { autoAcademicYear }) }

    var showDuplicateConfirmDialog by remember { mutableStateOf(false) }

    val existingSchools = remember(existingClasses) {
        existingClasses.map { it.schoolName.trim() }.filter { it.isNotBlank() }.distinct()
    }

    fun findNextSectionName(level: Int, baseName: String, school: String, wilaya: String, moughataa: String, year: String): String {
        val sameGroupClasses = existingClasses.filter {
            it.level == level &&
            it.wilaya.trim().equals(wilaya.trim(), ignoreCase = true) &&
            it.moughataa.trim().equals(moughataa.trim(), ignoreCase = true) &&
            it.schoolName.trim().equals(school.trim(), ignoreCase = true) &&
            it.academicYear.trim().equals(year.trim(), ignoreCase = true)
        }
        val existingNames = sameGroupClasses.map { it.sectionName.trim() }.toSet()

        if (!existingNames.contains(baseName)) {
            return baseName
        }

        var counter = 2
        while (existingNames.contains("$baseName $counter")) {
            counter++
        }
        return "$baseName $counter"
    }

    fun handleAttemptCreate() {
        val baseName = "${selectedLevel}AP"
        val hasDuplicateGroup = existingClasses.any {
            it.level == selectedLevel &&
            it.wilaya.trim().equals(selectedWilaya.trim(), ignoreCase = true) &&
            it.moughataa.trim().equals(selectedMoughataa.trim(), ignoreCase = true) &&
            it.schoolName.trim().equals(schoolName.trim(), ignoreCase = true) &&
            it.academicYear.trim().equals(academicYear.trim(), ignoreCase = true)
        }

        if (hasDuplicateGroup) {
            showDuplicateConfirmDialog = true
        } else {
            val finalSectionName = findNextSectionName(
                level = selectedLevel,
                baseName = baseName,
                school = schoolName,
                wilaya = selectedWilaya,
                moughataa = selectedMoughataa,
                year = academicYear
            )
            onClassCreated(schoolName.trim(), selectedLevel, finalSectionName, selectedWilaya, selectedMoughataa, academicYear)
            onDismiss()
        }
    }

    if (showDuplicateConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDuplicateConfirmDialog = false },
            title = {
                BiTextA(ar = uiT("تنبيه: قسم مكرر ⚠️"), fr = BiFr.of("تنبيه: قسم مكرر ⚠️"), fontWeight = FontWeight.Bold, color = BentoText)
            },
            text = {
                Text(
                    text = uiT("يوجد لديك قسم بهذا المستوى !! هل تريد اضافة قسم آخر من هذا المستوى ؟"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = BentoText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val baseName = "${selectedLevel}AP"
                        val finalSectionName = findNextSectionName(
                            level = selectedLevel,
                            baseName = baseName,
                            school = schoolName,
                            wilaya = selectedWilaya,
                            moughataa = selectedMoughataa,
                            year = academicYear
                        )
                        showDuplicateConfirmDialog = false
                        onClassCreated(schoolName.trim(), selectedLevel, finalSectionName, selectedWilaya, selectedMoughataa, academicYear)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                ) {
                    BiTextA(ar = uiT("نعم"), fr = BiFr.of("نعم"), color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDuplicateConfirmDialog = false }
                ) {
                    BiTextA(ar = uiT("إلغاء"), fr = BiFr.of("إلغاء"), fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 620.dp)
                .border(1.dp, BentoGrayOutline, RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header of Dialog
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(BentoSecondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = BentoSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = uiT("إنشاء قسم دراسي جديد"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BentoText
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "إغلاق",
                            tint = BentoPrimaryDesc
                        )
                    }
                }

                HorizontalDivider(color = BentoGrayOutline)

                // 1. Wilaya & Moughataa
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        MauritaniaDropdown(
                            label = "الولاية",
                            selectedValue = selectedWilaya,
                            options = classWilayaOptions,
                            onValueChanged = { wilaya ->
                                selectedWilaya = wilaya
                                selectedMoughataa = firstMoughataa(dirContext, wilaya)
                                schoolName = ""
                            }
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        MauritaniaDropdown(
                            label = "المقاطعة التابعة لها",
                            selectedValue = selectedMoughataa,
                            options = moughataaOptions(selectedWilaya),
                            onValueChanged = { moughataa ->
                                if (moughataa != selectedMoughataa) schoolName = ""
                                selectedMoughataa = moughataa
                            }
                        )
                    }
                }

                // 2. School Name input + Suggestions
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SchoolPickerField(
                        wilaya = selectedWilaya,
                        moughataa = selectedMoughataa,
                        schoolName = schoolName,
                        onSchoolChange = { schoolName = it }
                    )

                    if (existingSchools.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            BiText(ar = uiT("💡 المدارس المسجلة لديك (اضغط للاختيار السريع):"), fr = BiFr.of("💡 المدارس المسجلة لديك (اضغط للاختيار السريع):"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BentoPrimaryDesc)
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                contentPadding = PaddingValues(vertical = 2.dp)
                            ) {
                                items(existingSchools) { school ->
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { schoolName = school },
                                        color = BentoLightLavender,
                                        border = BorderStroke(1.dp, BentoGrayOutline)
                                    ) {
                                        Text(
                                            text = com.example.ui.utils.BiFr.school(school),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = BentoPrimary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Level selection row (1 to 6)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = uiT("المستوى الدراسي من 1 إلى 6"),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = BentoPrimaryDesc,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (1..6).forEach { lvl ->
                            val isSelected = selectedLevel == lvl
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) BentoPrimary else BentoLightLavender)
                                    .border(1.dp, if (isSelected) BentoPrimary else BentoGrayOutline, CircleShape)
                                    .clickable { selectedLevel = lvl },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$lvl",
                                    color = if (isSelected) Color.White else BentoText,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                // 4. Academic Year input
                AcademicYearSelectorDropdown(
                    label = "العام الدراسي",
                    selectedValue = academicYear,
                    onValueChanged = { academicYear = it },
                    autoYear = autoAcademicYear,
                    testTag = "dialog_academic_year_input"
                )

                Spacer(modifier = Modifier.height(4.dp))

                // 5. Submit Button
                Button(
                    onClick = {
                        if (schoolName.isNotBlank()) {
                            handleAttemptCreate()
                        }
                    },
                    enabled = schoolName.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("dialog_add_class_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BentoPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = "إنشاء القسم", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    BiTextA(ar = uiT("إنشاء القسم الدراسي الجديد"), fr = BiFr.of("إنشاء القسم الدراسي الجديد"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun MauritaniaDropdown(
    label: String,
    selectedValue: String,
    options: List<String>,
    onValueChanged: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = BentoPrimaryDesc,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(BentoLightLavender)
                .border(1.dp, BentoGrayOutline, RoundedCornerShape(12.dp))
                .clickable { expanded = true }
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = com.example.ui.utils.BiFr.geoLabel(selectedValue),
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BentoText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = BentoPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

    // نافذة اختيار مضغوطة بارتفاع محدود وتمرير، بدل القائمة التي كانت تغطي الشاشة كلها
    if (expanded) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { expanded = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = label,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = BentoPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    HorizontalDivider(color = BentoGrayOutline.copy(alpha = 0.6f))
                    androidx.compose.foundation.lazy.LazyColumn {
                        items(options.size) { i ->
                            val option = options[i]
                            val isSel = option == selectedValue
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isSel) BentoLightLavender else Color.Transparent)
                                    .clickable {
                                        onValueChanged(option)
                                        expanded = false
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = com.example.ui.utils.BiFr.geoLabel(option),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSel) BentoPrimary else BentoText,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun normalizeAcademicYear(rawYear: String?): String {
    if (rawYear.isNullOrBlank()) return "2025-2026"
    val clean = rawYear.replace(" ", "").trim()
    val regex = Regex("""(\d{4})[-_–/](\d{4})""")
    val match = regex.find(clean)
    return if (match != null) {
        "${match.groupValues[1]}-${match.groupValues[2]}"
    } else {
        if (clean.length == 4 && clean.all { it.isDigit() }) {
            val y = clean.toInt()
            "$y-${y + 1}"
        } else {
            clean.ifBlank { "2025-2026" }
        }
    }
}

@Composable
fun AcademicYearSelectorDropdown(
    label: String = "العام الدراسي",
    selectedValue: String,
    onValueChanged: (String) -> Unit,
    autoYear: String = "2025-2026",
    testTag: String = "academic_year_selector"
) {
    var expanded by remember { mutableStateOf(false) }

    val normalizedSelected = normalizeAcademicYear(selectedValue)

    // Calculate base start year from autoYear e.g. "2025-2026"
    val baseStartYear = remember(autoYear) {
        val cleanAuto = normalizeAcademicYear(autoYear)
        val parts = cleanAuto.split("-").mapNotNull { it.toIntOrNull() }
        parts.firstOrNull() ?: 2025
    }

    val currentAcademicYear = "$baseStartYear-${baseStartYear + 1}"
    val prevAcademicYear = "${baseStartYear - 1}-$baseStartYear"

    val options = listOf(
        currentAcademicYear to "العام الدراسي الحالي ($currentAcademicYear)",
        prevAcademicYear to "العام الدراسي السابق ($prevAcademicYear)"
    )

    val currentDisplayLabel = options.find { it.first == normalizedSelected }?.second
        ?: "العام الدراسي ($normalizedSelected)"

    Column(modifier = Modifier.fillMaxWidth().testTag(testTag)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = BentoPrimaryDesc,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(BentoLightLavender)
                .border(1.dp, BentoGrayOutline, RoundedCornerShape(12.dp))
                .clickable { expanded = true }
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("📅", fontSize = 16.sp)
                    Text(
                        text = currentDisplayLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = BentoText
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = BentoPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .background(Color.White)
                    .fillMaxWidth(0.85f)
            ) {
                options.forEach { (yearVal, displayTitle) ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = displayTitle,
                                    fontWeight = if (yearVal == normalizedSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (yearVal == normalizedSelected) BentoPrimary else BentoText,
                                    fontSize = 13.sp
                                )
                                if (yearVal == normalizedSelected) {
                                    Text("✓", color = BentoPrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        },
                        onClick = {
                            onValueChanged(yearVal)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AbsenceCellDisplay(kind: Int, onClick: () -> Unit) {
    val bg = if (kind == 1) Color(0xFFFFF3CD) else Color(0xFFFDE0E0)
    val fg = if (kind == 1) Color(0xFF8A6D00) else Color(0xFFB00020)
    Box(
        modifier = Modifier
            .width(85.dp)
            .height(48.dp)
            .background(bg, RoundedCornerShape(8.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (kind == 1) "غ|م" else "غ|غ|م",
            color = fg,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            maxLines = 1
        )
    }
}

@Composable
fun AbsenceLongPressBox(onLongPress: () -> Unit, content: @Composable (FocusRequester) -> Unit) {
    val fr = remember { FocusRequester() }
    val vc = androidx.compose.ui.platform.LocalViewConfiguration.current
    val latest by rememberUpdatedState(onLongPress)
    // الضغط المطول يُرصد دون استهلاك اللمس، فتبقى الخانة تعمل كالمعتاد (لوحة المفاتيح، المؤشر، المسح)
    Box(
        modifier = Modifier.pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                val start = System.currentTimeMillis()
                val up = withTimeoutOrNull(vc.longPressTimeoutMillis) {
                    waitForUpOrCancellation(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                }
                if (up == null && System.currentTimeMillis() - start >= vc.longPressTimeoutMillis - 30) {
                    latest()
                    // نستهلك بقية اللمسة حتى لا تظهر قائمة تحديد النص
                    do {
                        val ev = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                        ev.changes.forEach { it.consume() }
                    } while (ev.changes.any { it.pressed })
                }
            }
        }
    ) {
        content(fr)
    }
}

@Composable
fun AbsenceChoiceDialog(
    studentName: String,
    subjectName: String,
    currentKind: Int,
    onDismiss: () -> Unit,
    onPick: (Int) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(uiT("تسجيل غياب"), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("$studentName - $subjectName", style = MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick = { onPick(1) }, modifier = Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(uiT("غائب بمبرر (غ|م)"), fontWeight = FontWeight.Bold)
                        Text(uiT("لا تُحسب المادة في معدل الفصل ولا في المجموع."), style = MaterialTheme.typography.labelSmall)
                        Text(uiT("يُقبل مرة واحدة في السنة لكل مادة، وتكراره يُحسب بدون مبرر."), style = MaterialTheme.typography.labelSmall)
                    }
                }
                OutlinedButton(onClick = { onPick(2) }, modifier = Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(uiT("غائب بدون مبرر (غ|غ|م)"), fontWeight = FontWeight.Bold)
                        Text(uiT("تُحسب صفرًا في المادة."), style = MaterialTheme.typography.labelSmall)
                    }
                }
                if (currentKind != 0) {
                    OutlinedButton(onClick = { onPick(0) }, modifier = Modifier.fillMaxWidth()) {
                        Text(uiT("إلغاء الغياب وإدراج النتيجة"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(uiT("إخفاء")) } }
    )
}

@Composable
fun AbsenceHelpDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(uiT("استعلام عن الغياب"), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(uiT("1 - اضغط مطولًا على خانة النتيجة."))
                Text(uiT("أولًا: الأفضل إجراء امتحان متأخر"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 6.dp))
                Text(uiT("أفضل حل للتلميذ المتغيب هو أن تُجري له امتحانًا متأخرًا (استدراكيًا) في المواد التي غاب عنها، ثم ترصد درجته في الخانة نفسها. فيزول الغياب تلقائيًا ويُحسب كبقية التلاميذ، وبذلك لا تحتاج إلى أي حسابات خاصة، ويكون المعدل والرتبة عادلين."))
                Text(uiT("لا تسجّل الغياب بمبرر إلا إذا منع التلميذ مانع حقيقي من الامتحان المتأخر، كمرض طويل أو سفر اضطراري أو ظرف قاهر."))
                Text(uiT("كيف أسجّل الغياب؟"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 6.dp))
                Text(uiT("بعد الضغط المطوّل اختر:"))
                Text(uiT("1 - غائب بمبرر (غ|م): لا تُحسب المادة في المعدل ولا في المجموع. مثال: غاب عن مادة نقاطها 30، فيُحسب معدله على بقية المواد فقط."))
                Text(uiT("2 - غائب بدون مبرر (غ|غ|م): تُحسب المادة صفرًا في المعدل والمجموع."))
                Text(uiT("لإلغاء الغياب: افتح الخانة واختر «إلغاء الغياب وإدراج النتيجة»، أو اكتب الدرجة مباشرة فيزول الغياب تلقائيًا. وإذا ضغطت مطولًا بالخطأ فاختر «إخفاء»."))
                Text(uiT("قواعد العدل"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 6.dp))
                Text(uiT("- يُقبل المبرر مرة واحدة في السنة لكل مادة. إذا تكرر الغياب بمبرر عن المادة نفسها في فصل آخر فيُحسب تلقائيًا بدون مبرر (صفرًا)."))
                Text(uiT("- إذا غاب التلميذ بمبرر عن مواد مجموعها أكثر من نصف مجموع الفصل (أكثر من 100 من 200) فلا معدل له في ذلك الفصل، ويُعامل كالغائب عن كل المواد."))
                Text(uiT("- الغياب التام عن الفصل الأخير يمنع النجاح، لأن الفصل الأخير ضارب 3."))
                Text(uiT("الغائب عن كل المواد، أو عن أكثر من نصف المجموع بمبرر"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 6.dp))
                Text(uiT("- لا معدل له في ذلك الفصل، ويظهر «-»."))
                Text(uiT("- قراره في الفصل الأول والثاني «غائب»، فلا يُحسب ناجحًا ولا راسبًا."))
                Text(uiT("- في الفصل الثالث يُحسب راسبًا."))
                Text(uiT("الترتيب"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 6.dp))
                Text(uiT("1 - الناجحون بحسب المعدل."))
                Text(uiT("2 - الراسبون بحسب المعدل."))
                Text(uiT("3 - من غاب بمبرر عن أكثر من نصف المجموع (بلا معدل)."))
                Text(uiT("4 - من غاب بمبرر عن كل المواد (بلا معدل)."))
                Text(uiT("5 - من معدله 0، ومنهم الغائب بدون مبرر."))
                Text(uiT("في الكشوف واللوائح"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 6.dp))
                Text(uiT("يظهر «غ|م» و«غ|غ|م» في الخانات، ويُشرح معناهما أسفل الجدول قبل التوقيعات."))
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(uiT("حسنًا")) } }
    )
}

// --- TAB 1: GRADES ENTRY ---
@Composable
fun GradesEntryTab(
    viewModel: TeacherViewModel,
    classSections: List<ClassSection>,
    subjects: List<Subject>,
    students: List<Student>,
    grades: List<Grade>,
    insideClassMode: Boolean = true
) {
    val context = LocalContext.current
    val gradingPlaceKey = "grading_" + (viewModel.selectedClassId.value ?: 0L) + "_" + viewModel.selectedTermId.value + "_"
    var entryMode by remember {
        mutableStateOf(
            com.example.data.state.LastPlaceStore.getInt(context, gradingPlaceKey + "mode")?.takeIf { it == 0 || it == 1 } ?: 0
        )
    } // 0: By Subject for all students, 1: By Student for all subjects

    val selectedClassId by viewModel.selectedClassId.collectAsState()
    val selectedSubjectId by viewModel.selectedSubjectId.collectAsState()
    val selectedStudentId by viewModel.selectedStudentId.collectAsState()
    val activeTermId by viewModel.selectedTermId.collectAsState()
    val classProgress by viewModel.classProgress.collectAsState()
    val customizations by viewModel.customizations.collectAsState()
    val performanceList by viewModel.currentClassPerformance.collectAsState()
    val isFinalTermOnlyFeatureEnabled by viewModel.isFinalTermOnlyFeatureEnabled.collectAsState()

    val manualTermAverages by viewModel.manualTermAverages.collectAsState()
    val allAbsences by viewModel.absences.collectAsState()
    val availableSubjects = remember(subjects, activeTermId) {
        if (activeTermId == 4) {
            listOf(
                Subject(id = -101L, name = "📝 معدل الفصل الأول (لكل طالب)", level = 1, maxPoints = 20),
                Subject(id = -102L, name = "📝 معدل الفصل الثاني (لكل طالب)", level = 1, maxPoints = 20)
            ) + subjects
        } else {
            subjects
        }
    }
    val activeClass = classSections.find { it.id == selectedClassId }
    val activeSubject = availableSubjects.find { it.id == selectedSubjectId }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopActivationListener()
        }
    }

    val classStudents = remember(students, selectedClassId) { students.filter { it.classId == selectedClassId }.sortedBy { it.id } }
    val activeStudent = classStudents.find { it.id == selectedStudentId }

    val appLanguage by viewModel.appLanguage.collectAsState()

    var showSubjectDialog by remember { mutableStateOf(false) }
    var showStudentDialog by remember { mutableStateOf(false) }
    var showActivationPromoDialog by remember { mutableStateOf(false) }
    var activationViaWhatsApp by remember { mutableStateOf(false) }
    var targetTermNameForActivation by remember { mutableStateOf<String?>(null) }
    var showPullOptionsDialog by remember { mutableStateOf(false) }
    var showStudentSelectorInDialog by remember { mutableStateOf(false) }
    var shareOnSelect by remember { mutableStateOf(false) }

    var isGradingActive by remember {
        mutableStateOf(com.example.data.state.LastPlaceStore.getBoolean(context, gradingPlaceKey + "active"))
    }
    var gradingPlaceRestored by remember { mutableStateOf(false) }
    androidx.activity.compose.BackHandler(enabled = isGradingActive) { isGradingActive = false }
    LaunchedEffect(availableSubjects, classStudents) {
        if (gradingPlaceRestored) return@LaunchedEffect
        if (availableSubjects.isEmpty() && classStudents.isEmpty()) return@LaunchedEffect
        val savedSubject = com.example.data.state.LastPlaceStore.getLong(context, gradingPlaceKey + "subject")
        val savedStudent = com.example.data.state.LastPlaceStore.getLong(context, gradingPlaceKey + "student")
        if (selectedSubjectId == null && savedSubject != null && availableSubjects.any { it.id == savedSubject }) {
            viewModel.selectSubject(savedSubject)
        }
        if (selectedStudentId == null && savedStudent != null && classStudents.any { it.id == savedStudent }) {
            viewModel.selectStudent(savedStudent)
        }
        gradingPlaceRestored = true
    }
    LaunchedEffect(gradingPlaceRestored, entryMode, isGradingActive, selectedSubjectId, selectedStudentId) {
        if (!gradingPlaceRestored) return@LaunchedEffect
        val store = com.example.data.state.LastPlaceStore
        store.putInt(context, gradingPlaceKey + "mode", entryMode)
        store.putBoolean(context, gradingPlaceKey + "active", isGradingActive)
        store.putLong(context, gradingPlaceKey + "subject", selectedSubjectId)
        store.putLong(context, gradingPlaceKey + "student", selectedStudentId)
    }

    val gradingProgressInfo = remember(classStudents, subjects, grades, manualTermAverages, activeTermId, allAbsences) {
        val totalStudents = classStudents.size
        if (totalStudents == 0) return@remember Triple(0, 0, 0)

        val studentIds = classStudents.map { it.id }.toSet()
        val subjectIds = subjects.map { it.id }.toSet()
        // خانات الغياب المبرر (بلا درجة) تُعدّ مرصودة
        val justifiedCount: (Int) -> Int = { term ->
            allAbsences.count { a ->
                a.justified && a.termId == term && a.studentId in studentIds && a.subjectId in subjectIds &&
                    grades.none { g -> g.studentId == a.studentId && g.subjectId == a.subjectId && g.termId == term }
            }
        }

        if (activeTermId == 4) {
            val totalRequired = totalStudents * (subjectIds.size + 2)
            if (totalRequired == 0) return@remember Triple(0, 0, 0)

            var prevTermsEntered = 0
            classStudents.forEach { student ->
                val hasT1Manual = manualTermAverages.any { it.studentId == student.id && it.termId == 1 && it.averageScore > 0.0 }
                val t1Grades = grades.filter { it.studentId == student.id && it.termId == 1 }
                val hasT1Grades = subjectIds.isNotEmpty() && subjectIds.all { sid -> t1Grades.any { it.subjectId == sid } || allAbsences.any { a -> a.justified && a.studentId == student.id && a.termId == 1 && a.subjectId == sid } }
                if (hasT1Manual || hasT1Grades) prevTermsEntered++

                val hasT2Manual = manualTermAverages.any { it.studentId == student.id && it.termId == 2 && it.averageScore > 0.0 }
                val t2Grades = grades.filter { it.studentId == student.id && it.termId == 2 }
                val hasT2Grades = subjectIds.isNotEmpty() && subjectIds.all { sid -> t2Grades.any { it.subjectId == sid } || allAbsences.any { a -> a.justified && a.studentId == student.id && a.termId == 2 && a.subjectId == sid } }
                if (hasT2Manual || hasT2Grades) prevTermsEntered++
            }
            val normalGradesCount = grades.count { it.termId == 3 && it.studentId in studentIds && it.subjectId in subjectIds } + justifiedCount(3)

            val totalEntered = (prevTermsEntered + normalGradesCount).coerceAtMost(totalRequired)
            val percent = ((totalEntered * 100) / totalRequired).coerceIn(0, 100)
            Triple(totalEntered, totalRequired, percent)
        } else {
            val totalRequired = totalStudents * subjectIds.size
            if (totalRequired == 0) return@remember Triple(0, 0, 0)

            val totalEntered = (grades.count { it.termId == activeTermId && it.studentId in studentIds && it.subjectId in subjectIds } + justifiedCount(activeTermId)).coerceAtMost(totalRequired)
            val percent = ((totalEntered * 100) / totalRequired).coerceIn(0, 100)
            Triple(totalEntered, totalRequired, percent)
        }
    }
    val gradingProgress = gradingProgressInfo.third

    LaunchedEffect(activeClass?.isActivated) {
        if (activeClass?.isActivated == true) {
            showActivationPromoDialog = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (!isGradingActive) Modifier.verticalScroll(rememberScrollState()) else Modifier
            )
            .padding(16.dp)
    ) {
        if (isGradingActive && ((entryMode == 0 && activeSubject != null) || (entryMode == 1 && activeStudent != null))) {
            var globalSaveAction by remember { mutableStateOf<(() -> Unit)?>(null) }

            // حفظ تلقائي عند مغادرة صفحة الرصد بأي طريقة (زر الرجوع، رجوع الهاتف، تبويب آخر):
            // آخر خانة تُكتب لا يخرج منها التركيز، فلا تُحفظ إلا بزر الحفظ، فتضيع إن غادر المستخدم دونه
            val gradingLifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
            DisposableEffect(gradingLifecycleOwner) {
                // وكذلك عند خروج التطبيق إلى الخلفية (زر الرئيسية أو تبديل التطبيق) فقد يُغلقه النظام ولا يعود
                val obs = androidx.lifecycle.LifecycleEventObserver { _, event ->
                    if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) {
                        try { globalSaveAction?.invoke() } catch (e: Exception) { e.printStackTrace() }
                    }
                }
                gradingLifecycleOwner.lifecycle.addObserver(obs)
                onDispose {
                    gradingLifecycleOwner.lifecycle.removeObserver(obs)
                    try { globalSaveAction?.invoke() } catch (e: Exception) { e.printStackTrace() }
                }
            }

            // Highly compact summary header to maximize screen space for the students list
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val termText = when (activeTermId) {
                        1 -> AppLocalization.tr("term_1", "الأول", appLanguage)
                        2 -> AppLocalization.tr("term_2", "الثاني", appLanguage)
                        3 -> AppLocalization.tr("term_3", "الثالث", appLanguage)
                        4 -> "الفصل الأخير فقط ⭐"
                        else -> "$activeTermId"
                    }
                    Text(
                        text = "${AppLocalization.tr("tab_grades", "رصد الدرجات", appLanguage)} • $termText 📅",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (entryMode == 0) "${AppLocalization.tr("subject_name", "المادة", appLanguage)}: ${activeSubject?.name}" else "${AppLocalization.tr("tab_students", "الطالب", appLanguage)}: ${activeStudent?.name}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = BentoText
               ,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                var showAbsHelpX by remember { mutableStateOf(false) }
                if (showAbsHelpX) AbsenceHelpDialog(onDismiss = { showAbsHelpX = false })
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { showAbsHelpX = true }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Info, contentDescription = uiT("استعلام عن الغياب"), tint = MaterialTheme.colorScheme.primary)
                    }
                    Button(
                        onClick = { globalSaveAction?.invoke() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("save_grades_top_sticky_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "حفظ النتائج", modifier = Modifier.size(18.dp))
                    }

                    Button(
                        onClick = { isGradingActive = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", modifier = Modifier.size(18.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            if (entryMode == 0) {
                // Bulk enter grades of a single Subject for all Students in a Section
                val currentScoresInput = remember(selectedClassId, selectedSubjectId, activeTermId) {
                    mutableStateMapOf<Long, String>()
                }

                val userTouchedScoreIds = remember(selectedClassId, selectedSubjectId, activeTermId) {
                    mutableStateMapOf<Long, Boolean>()
                }

                LaunchedEffect(selectedClassId, selectedSubjectId, activeTermId, grades, classStudents, manualTermAverages) {
                    if (activeSubject != null) {
                        val currClassId = selectedClassId ?: activeClass?.id ?: 0L
                        if (activeSubject.id == -101L) {
                            classStudents.forEach { student ->
                                val effectiveAvg = viewModel.calculateStudentTermAverage(student.id, currClassId, 1)
                                val formattedScore = if (effectiveAvg > 0.0) {
                                    if (effectiveAvg % 1.0 == 0.0) effectiveAvg.toLong().toString() else String.format(Locale.US, "%.2f", effectiveAvg)
                                } else ""
                                val currentVal = currentScoresInput[student.id]
                                if (currentVal == null || currentVal.isEmpty()) {
                                    currentScoresInput[student.id] = formattedScore
                                }
                            }
                        } else if (activeSubject.id == -102L) {
                            classStudents.forEach { student ->
                                val effectiveAvg = viewModel.calculateStudentTermAverage(student.id, currClassId, 2)
                                val formattedScore = if (effectiveAvg > 0.0) {
                                    if (effectiveAvg % 1.0 == 0.0) effectiveAvg.toLong().toString() else String.format(Locale.US, "%.2f", effectiveAvg)
                                } else ""
                                val currentVal = currentScoresInput[student.id]
                                if (currentVal == null || currentVal.isEmpty()) {
                                    currentScoresInput[student.id] = formattedScore
                                }
                            }
                        } else {
                            val targetGradeTerm = if (activeTermId == 4) 3 else activeTermId
                            classStudents.forEach { student ->
                                val score = grades.find { it.studentId == student.id && it.subjectId == activeSubject.id && it.termId == targetGradeTerm }
                                if (score != null) {
                                    val formattedScore = if (score.score % 1.0 == 0.0) score.score.toLong().toString() else String.format(Locale.US, "%.1f", score.score)
                                    val currentVal = currentScoresInput[student.id]
                                    if (currentVal == null || currentVal.isEmpty()) {
                                        currentScoresInput[student.id] = formattedScore
                                    }
                                } else if (!currentScoresInput.containsKey(student.id)) {
                                    currentScoresInput[student.id] = ""
                                }
                            }
                        }
                    }
                }

                val recentlySavedSubjectStudentIds = remember { mutableStateMapOf<Long, Long>() }

                LaunchedEffect(recentlySavedSubjectStudentIds.toMap()) {
                    if (recentlySavedSubjectStudentIds.isNotEmpty()) {
                        kotlinx.coroutines.delay(1000L)
                        val now = System.currentTimeMillis()
                        val expired = recentlySavedSubjectStudentIds.filter { now - it.value >= 900L }.keys
                        expired.forEach { recentlySavedSubjectStudentIds.remove(it) }
                    }
                }

                val saveSingleStudentScoreMode0: (Long) -> Unit = { studentId ->
                    val rawVal = currentScoresInput[studentId]?.trim() ?: ""
                    if (activeSubject != null) {
                        if (activeSubject.id == -101L) {
                            if (rawVal.isNotBlank()) {
                                val p = rawVal.toDoubleOrNull()
                                if (p != null && p in 0.0..20.0) {
                                    viewModel.saveStudentManualTermAverage(studentId, 1, p)
                                    recentlySavedSubjectStudentIds[studentId] = System.currentTimeMillis()
                                } else {
                                    Toast.makeText(context, com.example.ui.utils.uiT("الرجاء كتابة معدل صحيح بين 0 و 20"), Toast.LENGTH_SHORT).show()
                                }
                            } else if (userTouchedScoreIds[studentId] == true) {
                                viewModel.deleteStudentManualTermAverage(studentId, 1)
                            }
                        } else if (activeSubject.id == -102L) {
                            if (rawVal.isNotBlank()) {
                                val p = rawVal.toDoubleOrNull()
                                if (p != null && p in 0.0..20.0) {
                                    viewModel.saveStudentManualTermAverage(studentId, 2, p)
                                    recentlySavedSubjectStudentIds[studentId] = System.currentTimeMillis()
                                } else {
                                    Toast.makeText(context, com.example.ui.utils.uiT("الرجاء كتابة معدل صحيح بين 0 و 20"), Toast.LENGTH_SHORT).show()
                                }
                            } else if (userTouchedScoreIds[studentId] == true) {
                                viewModel.deleteStudentManualTermAverage(studentId, 2)
                            }
                        } else {
                            val targetGradeTerm = if (activeTermId == 4) 3 else activeTermId
                            if (rawVal.isNotBlank()) {
                                val p = rawVal.toDoubleOrNull()
                                val limit = activeSubject.maxPoints.toDouble()
                                if (p != null && p in 0.0..limit) {
                                    viewModel.saveSingleGrade(studentId, activeSubject.id, p, targetGradeTerm)
                                    recentlySavedSubjectStudentIds[studentId] = System.currentTimeMillis()
                                } else {
                                    Toast.makeText(context, "الرجاء كتابة درجة صحيحة بين 0 و ${activeSubject.maxPoints}", Toast.LENGTH_SHORT).show()
                                }
                            } else if (userTouchedScoreIds[studentId] == true) {
                                viewModel.deleteGrade(studentId, activeSubject.id, targetGradeTerm)
                            }
                        }
                    }
                }

                val saveSubjectAction = remember(currentScoresInput, activeSubject, activeTermId, context, viewModel) {
                    {
                        if (activeSubject != null) {
                            if (activeSubject.id == -101L) {
                                val averagesMap = mutableMapOf<Long, Double>()
                                var errorFound = false
                                val savedNow = mutableListOf<Long>()
                                currentScoresInput.forEach { (studentId, value) ->
                                    if (value.isNotBlank()) {
                                        val parseVal = value.toDoubleOrNull()
                                        if (parseVal != null && parseVal in 0.0..20.0) {
                                            averagesMap[studentId] = parseVal
                                            savedNow.add(studentId)
                                        } else {
                                            errorFound = true
                                        }
                                    }
                                }
                                if (errorFound) {
                                    Toast.makeText(context, com.example.ui.utils.uiT("الرجاء كتابة معدلات صحيحة بين 0 و 20"), Toast.LENGTH_LONG).show()
                                } else {
                                    viewModel.saveManualTermAveragesBulk(1, averagesMap) {
                                        val now = System.currentTimeMillis()
                                        savedNow.forEach { id -> recentlySavedSubjectStudentIds[id] = now }
                                        Toast.makeText(context, com.example.ui.utils.uiT("تم حفظ معدلات الفصل الأول بنجاح!"), Toast.LENGTH_SHORT).show()
                                    }
                                }
                            } else if (activeSubject.id == -102L) {
                                val averagesMap = mutableMapOf<Long, Double>()
                                var errorFound = false
                                val savedNow = mutableListOf<Long>()
                                currentScoresInput.forEach { (studentId, value) ->
                                    if (value.isNotBlank()) {
                                        val parseVal = value.toDoubleOrNull()
                                        if (parseVal != null && parseVal in 0.0..20.0) {
                                            averagesMap[studentId] = parseVal
                                            savedNow.add(studentId)
                                        } else {
                                            errorFound = true
                                        }
                                    }
                                }
                                if (errorFound) {
                                    Toast.makeText(context, com.example.ui.utils.uiT("الرجاء كتابة معدلات صحيحة بين 0 و 20"), Toast.LENGTH_LONG).show()
                                } else {
                                    viewModel.saveManualTermAveragesBulk(2, averagesMap) {
                                        val now = System.currentTimeMillis()
                                        savedNow.forEach { id -> recentlySavedSubjectStudentIds[id] = now }
                                        Toast.makeText(context, com.example.ui.utils.uiT("تم حفظ معدلات الفصل الثاني بنجاح!"), Toast.LENGTH_SHORT).show()
                                    }
                                }
                            } else {
                                val targetGradeTerm = if (activeTermId == 4) 3 else activeTermId
                                val parseList = mutableListOf<Grade>()
                                var errorFound = false
                                val savedNow = mutableListOf<Long>()
                                currentScoresInput.forEach { (studentId, value) ->
                                    if (value.isNotBlank()) {
                                        val parseVal = value.toDoubleOrNull()
                                        if (parseVal != null && parseVal in 0.0..activeSubject.maxPoints.toDouble()) {
                                            parseList.add(Grade(studentId, activeSubject.id, targetGradeTerm, parseVal))
                                            savedNow.add(studentId)
                                        } else if (parseVal != null) {
                                            errorFound = true
                                        }
                                    }
                                }

                                // تُحفظ الدرجات الصحيحة دائمًا حتى لو وُجدت خانة واحدة خارج الحد (لا يضيع رصد القسم كله بسبب خانة)
                                if (parseList.isNotEmpty() && viewModel.saveGrades(parseList)) {
                                    val now = System.currentTimeMillis()
                                    savedNow.forEach { id -> recentlySavedSubjectStudentIds[id] = now }
                                    if (!errorFound) Toast.makeText(context, com.example.ui.utils.uiT("تم حفظ درجات المادة بنجاح!"), Toast.LENGTH_SHORT).show()
                                }
                                if (errorFound) {
                                    Toast.makeText(
                                        context,
                                        "الرجاء كتابة درجات صحيحة بين 0 و ${activeSubject.maxPoints}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    }
                }

                SideEffect {
                    globalSaveAction = saveSubjectAction
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val activeProgressTotal = classStudents.size
                    val progTermAbs = if (activeTermId == 4) 3 else activeTermId
                    // الغياب (بمبرر أو بدون مبرر) يُحسب بندًا مرصودًا في الشريط
                    val activeProgressCompleted = classStudents.count { st ->
                        !currentScoresInput[st.id].isNullOrBlank() ||
                            ((activeSubject?.id ?: 0L) > 0 && viewModel.absenceKind(st.id, activeSubject!!.id, progTermAbs) != 0)
                    }
                    val activeProgressPercent = if (activeProgressTotal > 0) activeProgressCompleted.toFloat() / activeProgressTotal else 0f

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp)),
                        verticalArrangement = Arrangement.Top
                    ) {
                            item {
Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.15f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                BiText(ar = uiT("شريط تقدم رصد المادة للقسم 📊"), fr = BiFr.of("شريط تقدم رصد المادة للقسم 📊"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                BiText(ar = uiTf("تم رصد {0} من {1} طالب ({2}%)", activeProgressCompleted, activeProgressTotal, (activeProgressPercent * 100).toInt()), fr = BiFr.f("تم رصد {0} من {1} طالب ({2}%)", activeProgressCompleted, activeProgressTotal, (activeProgressPercent * 100).toInt()), fontSize = 11.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.secondary)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { activeProgressPercent },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = BentoPrimary,
                                trackColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)
                            )
                        }
                    }
                            }
                        if (classStudents.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    title = "لا يوجد طلاب في هذا القسم",
                                    description = "الرجاء إضافة بعض الطلاب للقسم أولاً لتتمكن من رصد نقاطهم."
                                )
                            }
                        } else {
                            itemsIndexed(classStudents) { idx, student ->
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(if (idx % 2 == 0) Color.White else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f))
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(26.dp)
                                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${idx + 1}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = student.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = BentoText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        val isSavedVisual = recentlySavedSubjectStudentIds.containsKey(student.id) &&
                                                (System.currentTimeMillis() - (recentlySavedSubjectStudentIds[student.id] ?: 0L) < 1000L)

                                        var showAbsDlgX by remember { mutableStateOf(false) }
val absTermX = if (activeTermId == 4) 3 else activeTermId
val absKindX = remember(allAbsences, grades, student.id, activeSubject?.id, absTermX) { if ((activeSubject?.id ?: 0L) > 0) viewModel.absenceKind(student.id, activeSubject!!.id, absTermX) else 0 }
if (showAbsDlgX && activeSubject!!.id > 0) {
    AbsenceChoiceDialog(
        studentName = student.name,
        subjectName = activeSubject!!.name,
        currentKind = absKindX,
        onDismiss = { showAbsDlgX = false },
        onPick = { k ->
            showAbsDlgX = false
            viewModel.setAbsence(student.id, activeSubject!!.id, absTermX, k)
            currentScoresInput[student.id] = if (k == 2) "0" else ""
            userTouchedScoreIds.remove(student.id)
        }
    )
}
if (absKindX != 0) {
    AbsenceCellDisplay(kind = absKindX, onClick = { showAbsDlgX = true })
} else if (activeSubject!!.id < 0) {
OutlinedTextField(
                                            value = currentScoresInput[student.id] ?: "",
                                            onValueChange = { newVal ->
                                                userTouchedScoreIds[student.id] = true
                                                if (newVal.isEmpty()) {
                                                    currentScoresInput[student.id] = newVal
                                                } else {
                                                    val parseVal = newVal.toDoubleOrNull()
                                                    if (parseVal != null || newVal.endsWith(".")) {
                                                        val limit = if (activeSubject!!.id < 0) 20.0 else activeSubject!!.maxPoints.toDouble()
                                                        if (parseVal == null || parseVal <= limit) {
                                                            currentScoresInput[student.id] = newVal
                                                        }
                                                    }
                                                }
                                            },
                                            placeholder = { Text(if (activeSubject!!.id < 0) "0-20" else "0-${activeSubject!!.maxPoints}", fontSize = 11.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                                            keyboardActions = KeyboardActions(
                                                onNext = {
                                                    saveSingleStudentScoreMode0(student.id)
                                                    defaultKeyboardAction(ImeAction.Next)
                                                },
                                                onDone = {
                                                    saveSingleStudentScoreMode0(student.id)
                                                }
                                            ),
                                            shape = RoundedCornerShape(8.dp),
                                            textStyle = TextStyle(fontFamily = com.example.ui.theme.AppFonts.family, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                                            modifier = Modifier
                                                .width(85.dp)
                                                .height(48.dp)
                                                .onFocusChanged { focusState ->
                                                    if (!focusState.isFocused) {
                                                        saveSingleStudentScoreMode0(student.id)
                                                    }
                                                }
                                                .testTag("score_input_${student.id}"),
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                unfocusedBorderColor = if (isSavedVisual) Color(0xFF2E7D32) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                                focusedBorderColor = if (isSavedVisual) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                                                unfocusedContainerColor = if (isSavedVisual) Color(0xFFE8F5E9) else Color.White,
                                                focusedContainerColor = if (isSavedVisual) Color(0xFFE8F5E9) else Color.White
                                            )
                                        )
} else {
AbsenceLongPressBox(onLongPress = { showAbsDlgX = true }) { absFr ->
OutlinedTextField(
                                            value = currentScoresInput[student.id] ?: "",
                                            onValueChange = { newVal ->
                                                userTouchedScoreIds[student.id] = true
                                                if (newVal.isEmpty()) {
                                                    currentScoresInput[student.id] = newVal
                                                } else {
                                                    val parseVal = newVal.toDoubleOrNull()
                                                    if (parseVal != null || newVal.endsWith(".")) {
                                                        val limit = if (activeSubject!!.id < 0) 20.0 else activeSubject!!.maxPoints.toDouble()
                                                        if (parseVal == null || parseVal <= limit) {
                                                            currentScoresInput[student.id] = newVal
                                                        }
                                                    }
                                                }
                                            },
                                            placeholder = { Text(if (activeSubject!!.id < 0) "0-20" else "0-${activeSubject!!.maxPoints}", fontSize = 11.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                                            keyboardActions = KeyboardActions(
                                                onNext = {
                                                    saveSingleStudentScoreMode0(student.id)
                                                    defaultKeyboardAction(ImeAction.Next)
                                                },
                                                onDone = {
                                                    saveSingleStudentScoreMode0(student.id)
                                                }
                                            ),
                                            shape = RoundedCornerShape(8.dp),
                                            textStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                                            modifier = Modifier
                                                .width(85.dp)
                                                .height(48.dp)
                                                .onFocusChanged { focusState ->
                                                    if (!focusState.isFocused) {
                                                        saveSingleStudentScoreMode0(student.id)
                                                    }
                                                }
                                                .focusRequester(absFr)
.testTag("score_input_${student.id}"),
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                unfocusedBorderColor = if (isSavedVisual) Color(0xFF2E7D32) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                                focusedBorderColor = if (isSavedVisual) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                                                unfocusedContainerColor = if (isSavedVisual) Color(0xFFE8F5E9) else Color.White,
                                                focusedContainerColor = if (isSavedVisual) Color(0xFFE8F5E9) else Color.White
                                            )
                                        )
}
}
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                                }
                            }
                        }
                    }

                }
            } else {
                // Bulk enter subject results for a single Student
                if (subjects.isEmpty()) {
                    EmptyStateCard(
                        title = "لا توجد مواد مسجلة",
                        description = "مستوى المواد الدراسية فارغ. افتح تبويب المواد الدراسية وأضف المواد (مثل: الرياضيات، العربية) لرصدهم."
                    )
                } else {
                    // Gather existing grades for selected Student
                    val studentScoresInput = remember(selectedStudentId, activeTermId) {
                        mutableStateMapOf<Long, String>()
                    }
                    val term1AvgInput = remember(selectedStudentId, activeTermId) { mutableStateOf("") }
                    val term2AvgInput = remember(selectedStudentId, activeTermId) { mutableStateOf("") }
                    val userTouchedSubjectIds = remember(selectedStudentId, activeTermId) {
                        mutableStateMapOf<Long, Boolean>()
                    }
                    val userTouchedTerm1Avg = remember(selectedStudentId, activeTermId) { mutableStateOf(false) }
                    val userTouchedTerm2Avg = remember(selectedStudentId, activeTermId) { mutableStateOf(false) }
                    val targetGradeTerm = if (activeTermId == 4) 3 else activeTermId

                    LaunchedEffect(selectedStudentId, activeTermId, subjects, grades, manualTermAverages) {
                        if (activeStudent != null) {
                            if (activeTermId == 4) {
                                val effAvg1 = viewModel.calculateStudentTermAverage(activeStudent.id, activeStudent.classId, 1)
                                val effAvg2 = viewModel.calculateStudentTermAverage(activeStudent.id, activeStudent.classId, 2)
                                term1AvgInput.value = if (effAvg1 > 0.0) {
                                    if (effAvg1 % 1.0 == 0.0) effAvg1.toLong().toString() else String.format(Locale.US, "%.2f", effAvg1)
                                } else ""
                                term2AvgInput.value = if (effAvg2 > 0.0) {
                                    if (effAvg2 % 1.0 == 0.0) effAvg2.toLong().toString() else String.format(Locale.US, "%.2f", effAvg2)
                                } else ""
                            }
                            subjects.forEach { sub ->
                                val scoreItem = grades.find { it.studentId == activeStudent.id && it.subjectId == sub.id && it.termId == targetGradeTerm }
                                if (scoreItem != null) {
                                    val formattedScore = if (scoreItem.score % 1.0 == 0.0) scoreItem.score.toLong().toString() else String.format(Locale.US, "%.1f", scoreItem.score)
                                    val currentVal = studentScoresInput[sub.id]
                                    if (currentVal == null || currentVal.isEmpty()) {
                                        studentScoresInput[sub.id] = formattedScore
                                    }
                                } else if (!studentScoresInput.containsKey(sub.id)) {
                                    studentScoresInput[sub.id] = ""
                                }
                            }
                        }
                    }

                    val recentlySavedSubjectIds = remember { mutableStateMapOf<Long, Long>() }

                    LaunchedEffect(recentlySavedSubjectIds.toMap()) {
                        if (recentlySavedSubjectIds.isNotEmpty()) {
                            kotlinx.coroutines.delay(1000L)
                            val now = System.currentTimeMillis()
                            val expired = recentlySavedSubjectIds.filter { now - it.value >= 900L }.keys
                            expired.forEach { recentlySavedSubjectIds.remove(it) }
                        }
                    }

                    val saveSingleSubjectScoreMode1: (Long) -> Unit = { subjectId ->
                        val rawVal = studentScoresInput[subjectId]?.trim() ?: ""
                        val sub = subjects.find { it.id == subjectId }
                        val limit = sub?.maxPoints?.toDouble() ?: 20.0
                        val targetGradeTerm = if (activeTermId == 4) 3 else activeTermId
                        if (activeStudent != null) {
                            if (rawVal.isNotBlank()) {
                                val p = rawVal.toDoubleOrNull()
                                if (p != null && p in 0.0..limit) {
                                    viewModel.saveSingleGrade(activeStudent.id, subjectId, p, targetGradeTerm)
                                    recentlySavedSubjectIds[subjectId] = System.currentTimeMillis()
                                } else {
                                    Toast.makeText(context, com.example.ui.utils.uiT("الرجاء كتابة درجة صحيحة بين 0 و $limit"), Toast.LENGTH_SHORT).show()
                                }
                            } else if (userTouchedSubjectIds[subjectId] == true) {
                                viewModel.deleteGrade(activeStudent.id, subjectId, targetGradeTerm)
                            }
                        }
                    }

                    val saveSingleTerm1AvgMode1: () -> Unit = {
                        if (activeStudent != null) {
                            val rawVal = term1AvgInput.value.trim()
                            if (rawVal.isNotBlank()) {
                                val p = rawVal.toDoubleOrNull()
                                if (p != null && p in 0.0..20.0) {
                                    viewModel.saveStudentManualTermAverage(activeStudent.id, 1, p)
                                } else {
                                    Toast.makeText(context, com.example.ui.utils.uiT("الرجاء كتابة معدل صحيح بين 0 و 20"), Toast.LENGTH_SHORT).show()
                                }
                            } else if (userTouchedTerm1Avg.value) {
                                viewModel.deleteStudentManualTermAverage(activeStudent.id, 1)
                            }
                        }
                    }

                    val saveSingleTerm2AvgMode1: () -> Unit = {
                        if (activeStudent != null) {
                            val rawVal = term2AvgInput.value.trim()
                            if (rawVal.isNotBlank()) {
                                val p = rawVal.toDoubleOrNull()
                                if (p != null && p in 0.0..20.0) {
                                    viewModel.saveStudentManualTermAverage(activeStudent.id, 2, p)
                                } else {
                                    Toast.makeText(context, com.example.ui.utils.uiT("الرجاء كتابة معدل صحيح بين 0 و 20"), Toast.LENGTH_SHORT).show()
                                }
                            } else if (userTouchedTerm2Avg.value) {
                                viewModel.deleteStudentManualTermAverage(activeStudent.id, 2)
                            }
                        }
                    }

                    val saveStudentAction = remember(studentScoresInput, term1AvgInput.value, term2AvgInput.value, activeStudent, activeTermId, subjects, context, viewModel) {
                        {
                            val parseList = mutableListOf<Grade>()
                            var errorFound = false
                            val savedNow = mutableListOf<Long>()
                            studentScoresInput.forEach { (subjectId, value) ->
                                if (value.isNotBlank()) {
                                    val parseVal = value.toDoubleOrNull()
                                    val sub = subjects.find { it.id == subjectId }
                                    val limit = sub?.maxPoints?.toDouble() ?: 20.0
                                    if (parseVal != null && parseVal in 0.0..limit) {
                                        parseList.add(Grade(activeStudent!!.id, subjectId, targetGradeTerm, parseVal))
                                        savedNow.add(subjectId)
                                    } else if (parseVal != null) {
                                        errorFound = true
                                    }
                                }
                            }

                            if (activeTermId == 4 && activeStudent != null) {
                                val t1Val = term1AvgInput.value.trim()
                                if (t1Val.isNotEmpty()) {
                                    val p1 = t1Val.toDoubleOrNull()
                                    if (p1 != null && p1 in 0.0..20.0) {
                                        viewModel.saveStudentManualTermAverage(activeStudent.id, 1, p1)
                                    } else {
                                        errorFound = true
                                    }
                                }
                                val t2Val = term2AvgInput.value.trim()
                                if (t2Val.isNotEmpty()) {
                                    val p2 = t2Val.toDoubleOrNull()
                                    if (p2 != null && p2 in 0.0..20.0) {
                                        viewModel.saveStudentManualTermAverage(activeStudent.id, 2, p2)
                                    } else {
                                        errorFound = true
                                    }
                                }
                            }

                            // تُحفظ الدرجات الصحيحة دائمًا حتى لو وُجدت خانة واحدة خارج الحد
                            if (parseList.isNotEmpty() && viewModel.saveGrades(parseList)) {
                                val now = System.currentTimeMillis()
                                savedNow.forEach { id -> recentlySavedSubjectIds[id] = now }
                                if (!errorFound) Toast.makeText(context, com.example.ui.utils.uiT("تم حفظ درجات الطالب بنجاح!"), Toast.LENGTH_SHORT).show()
                            }
                            if (errorFound) {
                                Toast.makeText(
                                    context,
                                    com.example.ui.utils.uiT("الرجاء كتابة درجات ومعدلات صحيحة لا تتعدى الحد المسموح (0 - 20)"),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }

                    SideEffect {
                        globalSaveAction = saveStudentAction
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        val activeProgressTotal = subjects.size
                        val progTermAbs = if (activeTermId == 4) 3 else activeTermId
                        // الغياب (بمبرر أو بدون مبرر) يُحسب مادةً مرصودة في الشريط
                        val activeProgressCompleted = subjects.count { sb ->
                            !studentScoresInput[sb.id].isNullOrBlank() ||
                                (activeStudent != null && sb.id > 0 && viewModel.absenceKind(activeStudent.id, sb.id, progTermAbs) != 0)
                        }
                        val activeProgressPercent = if (activeProgressTotal > 0) activeProgressCompleted.toFloat() / activeProgressTotal else 0f

                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp)),
                            verticalArrangement = Arrangement.Top
                        ) {
                            item {
Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.15f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                    BiText(ar = uiT("شريط تقدم رصد الطالب للمواد 📊"), fr = BiFr.of("شريط تقدم رصد الطالب للمواد 📊"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                    BiText(ar = uiTf("تم رصد {0} من {1} مادة ({2}%)", activeProgressCompleted, activeProgressTotal, (activeProgressPercent * 100).toInt()), fr = BiFr.f("تم رصد {0} من {1} مادة ({2}%)", activeProgressCompleted, activeProgressTotal, (activeProgressPercent * 100).toInt()), fontSize = 11.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.secondary)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { activeProgressPercent },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = BentoPrimary,
                                    trackColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)
                                )
                            }
                        }
                            }
                            if (activeTermId == 4) {
                                item {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("⭐", fontSize = 15.sp)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                BiText(ar = uiT("معدلات الفصول السابقة (تُجلب تلقائياً أو تُدخل يدوياً)"), fr = BiFr.of("معدلات الفصول السابقة (تُجلب تلقائياً أو تُدخل يدوياً)"), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                            }
                                            val hasT1 = activeStudent != null && viewModel.hasSubjectGradesForTerm(activeStudent.id, 1)
                                            val hasT2 = activeStudent != null && viewModel.hasSubjectGradesForTerm(activeStudent.id, 2)
                                            if (hasT1 || hasT2) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                BiText(ar = uiT("✨ ملاحظة: المعدلات المحسوبة من درجات فصولك السابقة بالتطبيق تم اعتمادها تلقائياً لتوحيد النتائج."), fr = BiFr.of("✨ ملاحظة: المعدلات المحسوبة من درجات فصولك السابقة بالتطبيق تم اعتمادها تلقائياً لتوحيد النتائج."), fontSize = 10.5.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Medium)
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                OutlinedTextField(
                                                    value = term1AvgInput.value,
                                                    onValueChange = { userTouchedTerm1Avg.value = true; term1AvgInput.value = it },
                                                    label = { Text(if (hasT1) "معدل ف1 (معتمد تلقائياً)" else "معدل ف1 (من 20)", fontSize = 11.sp) },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .onFocusChanged { focusState ->
                                                            if (!focusState.isFocused) {
                                                                saveSingleTerm1AvgMode1()
                                                            }
                                                        },
                                                    singleLine = true,
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                                    keyboardActions = KeyboardActions(
                                                        onNext = {
                                                            saveSingleTerm1AvgMode1()
                                                            defaultKeyboardAction(ImeAction.Next)
                                                        }
                                                    ),
                                                    shape = RoundedCornerShape(8.dp),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        unfocusedContainerColor = if (hasT1) Color(0xFFE8F5E9) else Color.White,
                                                        focusedContainerColor = Color.White
                                                    )
                                                )
                                                OutlinedTextField(
                                                    value = term2AvgInput.value,
                                                    onValueChange = { userTouchedTerm2Avg.value = true; term2AvgInput.value = it },
                                                    label = { Text(if (hasT2) "معدل ف2 (معتمد تلقائياً)" else "معدل ف2 (من 20)", fontSize = 11.sp) },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .onFocusChanged { focusState ->
                                                            if (!focusState.isFocused) {
                                                                saveSingleTerm2AvgMode1()
                                                            }
                                                        },
                                                    singleLine = true,
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                                    keyboardActions = KeyboardActions(
                                                        onNext = {
                                                            saveSingleTerm2AvgMode1()
                                                            defaultKeyboardAction(ImeAction.Next)
                                                        }
                                                    ),
                                                    shape = RoundedCornerShape(8.dp),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        unfocusedContainerColor = if (hasT2) Color(0xFFE8F5E9) else Color.White,
                                                        focusedContainerColor = Color.White
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            itemsIndexed(subjects) { idx, subject ->
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(if (idx % 2 == 0) Color.White else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f))
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                Icons.Default.Book,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = subject.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = BentoText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        val isSavedVisual = recentlySavedSubjectIds.containsKey(subject.id) &&
                                                (System.currentTimeMillis() - (recentlySavedSubjectIds[subject.id] ?: 0L) < 1000L)

                                        var showAbsDlgX by remember { mutableStateOf(false) }
val absTermX = if (activeTermId == 4) 3 else activeTermId
val absKindX = remember(allAbsences, grades, activeStudent?.id, subject.id, absTermX) { if (subject.id > 0 && activeStudent != null) viewModel.absenceKind(activeStudent.id, subject.id, absTermX) else 0 }
if (showAbsDlgX && subject.id > 0 && activeStudent != null) {
    AbsenceChoiceDialog(
        studentName = activeStudent.name,
        subjectName = subject.name,
        currentKind = absKindX,
        onDismiss = { showAbsDlgX = false },
        onPick = { k ->
            showAbsDlgX = false
            viewModel.setAbsence(activeStudent.id, subject.id, absTermX, k)
            studentScoresInput[subject.id] = if (k == 2) "0" else ""
            userTouchedSubjectIds.remove(subject.id)
        }
    )
}
if (absKindX != 0) {
    AbsenceCellDisplay(kind = absKindX, onClick = { showAbsDlgX = true })
} else {
AbsenceLongPressBox(onLongPress = { showAbsDlgX = true }) { absFr ->
OutlinedTextField(
                                            value = studentScoresInput[subject.id] ?: "",
                                            onValueChange = { newVal ->
                                                userTouchedSubjectIds[subject.id] = true
                                                if (newVal.isEmpty()) {
                                                    studentScoresInput[subject.id] = newVal
                                                } else {
                                                    val parseVal = newVal.toDoubleOrNull()
                                                    if (parseVal != null || newVal.endsWith(".")) {
                                                        val limit = subject.maxPoints.toDouble()
                                                        if (parseVal == null || parseVal <= limit) {
                                                            studentScoresInput[subject.id] = newVal
                                                        }
                                                    }
                                                }
                                            },
                                            placeholder = { Text("0-${subject.maxPoints}", fontSize = 11.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                                            keyboardActions = KeyboardActions(
                                                onNext = {
                                                    saveSingleSubjectScoreMode1(subject.id)
                                                    defaultKeyboardAction(ImeAction.Next)
                                                },
                                                onDone = {
                                                    saveSingleSubjectScoreMode1(subject.id)
                                                }
                                            ),
                                            shape = RoundedCornerShape(8.dp),
                                            textStyle = TextStyle(fontFamily = com.example.ui.theme.AppFonts.family, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                                            modifier = Modifier
                                                .width(85.dp)
                                                .height(48.dp)
                                                .onFocusChanged { focusState ->
                                                    if (!focusState.isFocused) {
                                                        saveSingleSubjectScoreMode1(subject.id)
                                                    }
                                                }
                                                .focusRequester(absFr)
.testTag("score_input_sub_${subject.id}"),
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                unfocusedBorderColor = if (isSavedVisual) Color(0xFF2E7D32) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                                focusedBorderColor = if (isSavedVisual) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                                                unfocusedContainerColor = if (isSavedVisual) Color(0xFFE8F5E9) else Color.White,
                                                focusedContainerColor = if (isSavedVisual) Color(0xFFE8F5E9) else Color.White
                                            )
                                        )
}
}
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                                }
                            }
                        }

                    }
                }
            }
        } else {
            // STEP 1: CONFIGURATION & SELECTION VIEW
            Spacer(modifier = Modifier.height(8.dp))

            var showResultsGuide by remember { mutableStateOf(false) }
            if (showResultsGuide) UserGuideDialog(onDismiss = { showResultsGuide = false }, section = "results")
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
            BiText(ar = AppLocalization.tr("grades_entry_title", "رصد وإدخال درجات الطلاب 📝", appLanguage), fr = if (appLanguage == "fr") null else BiFr.of("رصد وإدخال درجات الطلاب 📝"), fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary, fontSize = 18.sp)
                }
            }
            BiText(ar = AppLocalization.tr("grades_entry_subtitle", "يرجى تحديد الفصل الدراسي وطريقة الإدخال ثم المادة لبدء واجهة رصد العلامات.", appLanguage), fr = if (appLanguage == "fr") null else BiFr.of("يرجى تحديد الفصل الدراسي وطريقة الإدخال ثم المادة لبدء واجهة رصد العلامات."), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            
            if (activeClass != null) {
                Spacer(modifier = Modifier.height(6.dp))
                
                val (totalEntered, totalRequired, progressPercent) = gradingProgressInfo
                val progressColor = if (progressPercent == 100) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary
                val progressTrackColor = progressColor.copy(alpha = 0.15f)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("grades_entry_progress_card"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = progressColor.copy(alpha = 0.05f)),
                    border = BorderStroke(1.dp, progressColor.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("📈", fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = uiT("شريط تقدم تسجيل النتائج 📊"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Black,
                                    color = BentoText
                                )
                            }
                            Text(
                                text = "$progressPercent%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = progressColor
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progressPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = progressColor,
                            trackColor = progressTrackColor
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        val detailsNote = if (activeTermId == 4) {
                            "تم رصد $totalEntered من أصل $totalRequired بند (درجات مواد الفصل 3 + معدلي الفصلين 1 و 2 لجميع الطلاب)."
                        } else {
                            "تم رصد $totalEntered من أصل $totalRequired درجة لجميع طلاب ومواد القسم في هذا الفصل."
                        }
                        
                        Text(
                            text = detailsNote,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Term Selector Dropdown Card
            var expandedGradeTermDropdown by remember { mutableStateOf(false) }
            val isTerm4Active = activeClass?.isTerm4Activated == true
            val isTerm3Active = activeClass?.isTerm3Activated == true

            val terms = when {
                isTerm4Active -> {
                    listOf(4 to "الفصل الأخير فقط ⭐")
                }
                isTerm3Active -> {
                    listOf(
                        1 to AppLocalization.tr("term_1", "الفصل الأول", appLanguage),
                        2 to AppLocalization.tr("term_2", "الفصل الثاني", appLanguage),
                        3 to AppLocalization.tr("term_3", "الفصل الثالث", appLanguage)
                    )
                }
                isFinalTermOnlyFeatureEnabled -> {
                    listOf(
                        1 to AppLocalization.tr("term_1", "الفصل الأول", appLanguage),
                        2 to AppLocalization.tr("term_2", "الفصل الثاني", appLanguage),
                        3 to AppLocalization.tr("term_3", "الفصل الثالث", appLanguage),
                        4 to "الفصل الأخير فقط ⭐"
                    )
                }
                else -> {
                    listOf(
                        1 to AppLocalization.tr("term_1", "الفصل الأول", appLanguage),
                        2 to AppLocalization.tr("term_2", "الفصل الثاني", appLanguage),
                        3 to AppLocalization.tr("term_3", "الفصل الثالث", appLanguage)
                    )
                }
            }

            LaunchedEffect(terms, activeTermId) {
                if (terms.none { it.first == activeTermId }) {
                    terms.firstOrNull()?.first?.let { firstTermId ->
                        viewModel.selectTerm(firstTermId)
                    }
                }
            }

            if (activeClass != null && (activeClass.level == 5 || activeClass.level == 6)) {
                val concoursOn = remember(subjects, customizations, activeClass.id) {
                    viewModel.isConcoursMode(activeClass.id, activeClass.level)
                }
                var confirmConcours by remember { mutableStateOf(false) }
                var confirmConcoursOff by remember { mutableStateOf(false) }
                if (confirmConcoursOff) {
                    AlertDialog(
                        onDismissRequest = { confirmConcoursOff = false },
                        title = { Text(uiT("إلغاء نظام تنقيط المسابقة"), fontWeight = FontWeight.Bold) },
                        text = {
                            Column(modifier = Modifier.verticalScroll(rememberScrollState())) { Text(uiT("تعود التربية الفنية والرياضة البدنية إلى الظهور في المعدل والكشوف، وتعود نقاط المواد إلى ما كانت عليه قبل التفعيل. وتعود الدرجات الأصلية كما كانت، وما رُصد أثناء التفعيل يُحوَّل بالنسبة إلى النقاط القديمة."), fontSize = 13.sp, lineHeight = 19.sp) }
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                confirmConcoursOff = false
                                viewModel.disableConcoursMode(activeClass.id) {
                                    Toast.makeText(context, com.example.ui.utils.uiT("تم إلغاء نظام المسابقة وعادت المواد كما كانت."), Toast.LENGTH_LONG).show()
                                }
                            }) { Text(uiT("إلغاء النظام")) }
                        },
                        dismissButton = { TextButton(onClick = { confirmConcoursOff = false }) { Text(uiT("تراجع")) } }
                    )
                }
                if (confirmConcours) {
                    AlertDialog(
                        onDismissRequest = { confirmConcours = false },
                        title = { Text(uiT("تفعيل نظام تنقيط المسابقة"), fontWeight = FontWeight.Bold) },
                        text = {
                            Column(modifier = Modifier.verticalScroll(rememberScrollState())) { Text(uiT(if (activeClass.level == 5) "تُعتمد نقاط الجدول الذي أرسلته بعض المفتشيات للسنة الخامسة: التربية الإسلامية 20، اللغة العربية 50، الرياضيات 50، التربية المدنية 10، Français 30، التاريخ والجغرافيا 20، العلوم الطبيعية 20 (المجموع 200). وتُخفى التربية الفنية والرياضة البدنية فلا تدخلان في المعدل ولا تظهران في الكشوف. وتُحوَّل الدرجات المرصودة سابقًا في هذه المواد بالنسبة (مثال: 15 من 30 تصير 10 من 20)، وتُحفظ الأصلية لتعود عند الإلغاء." else "تُعتمد نقاط امتحان شهادة الدروس الابتدائية: التربية الإسلامية 20، اللغة العربية 50، الرياضيات 50، التربية المدنية 10، Français 30، التاريخ والجغرافيا 20، العلوم الطبيعية 20 (المجموع 200). وتُخفى التربية الفنية والرياضة البدنية فلا تدخلان في المعدل ولا تظهران في الكشوف. وتُحوَّل الدرجات المرصودة سابقًا في هذه المواد بالنسبة (مثال: 15 من 30 تصير 10 من 20)، وتُحفظ الأصلية لتعود عند الإلغاء."), fontSize = 13.sp, lineHeight = 19.sp) }
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                confirmConcours = false
                                viewModel.enableConcoursMode(activeClass.id) { over ->
                                    Toast.makeText(
                                        context,
                                        if (over > 0) "تم تفعيل نظام المسابقة وتحويل $over درجة بالنسبة." else "تم تفعيل نظام تنقيط المسابقة.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }) { Text(uiT("تفعيل")) }
                        },
                        dismissButton = { TextButton(onClick = { confirmConcours = false }) { Text(uiT("إلغاء")) } }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            BiText(ar = uiT("🎓 نظام تنقيط المسابقة (الشهادة)"), fr = BiFr.of("🎓 نظام تنقيط المسابقة (الشهادة)"), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BentoText)
                            BiText(ar = uiT(if (activeClass.level == 5) "نقاط المواد حسب جدول بعض المفتشيات للسنة الخامسة (التربية الإسلامية 20 والرياضيات 50)، دون التربية الفنية والرياضة البدنية." else "نقاط المواد كما في امتحان شهادة الدروس الابتدائية، دون التربية الفنية والرياضة البدنية."), fr = BiFr.of(if (activeClass.level == 5) "نقاط المواد حسب جدول بعض المفتشيات للسنة الخامسة (التربية الإسلامية 20 والرياضيات 50)، دون التربية الفنية والرياضة البدنية." else "نقاط المواد كما في امتحان شهادة الدروس الابتدائية، دون التربية الفنية والرياضة البدنية."), fontSize = 11.sp, color = BentoPrimaryDesc)
                        }
                        Switch(
                            checked = concoursOn,
                            onCheckedChange = { on ->
                                if (on) confirmConcours = true
                                else confirmConcoursOff = true
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            // صفحة إدراج النتائج لا تُفتح على فصل مقفول: إن جاء الفصل المختار من صفحة الكشوف
            // (أو من حفظ سابق) ولم يكن مفعّلًا، نعيد الاختيار إلى أول فصل مفعّل.
            LaunchedEffect(activeTermId, activeClass?.id, activeClass?.isTerm2Activated, activeClass?.isTerm3Activated, activeClass?.isTerm4Activated, terms) {
                val cls = activeClass
                if (cls != null && !cls.isTermUnlocked(activeTermId)) {
                    val firstOpen = terms.firstOrNull { cls.isTermUnlocked(it.first) }
                    if (firstOpen != null && firstOpen.first != activeTermId) {
                        viewModel.selectTerm(firstOpen.first)
                    }
                }
            }

            val currentGradeTermTuple = terms.find { it.first == activeTermId } ?: terms.first()
            val isCurrentGradeTermLocked = activeClass?.isTermUnlocked(currentGradeTermTuple.first) == false
            val currentGradeTermDisplay = if (isCurrentGradeTermLocked) "${currentGradeTermTuple.second} 🔒" else currentGradeTermTuple.second

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    BiText(ar = AppLocalization.tr("select_current_term", "الفصل الدراسي", appLanguage), fr = if (appLanguage == "fr") null else BiFr.of("الفصل الدراسي"), fontWeight = FontWeight.Black, color = BentoText, fontSize = MaterialTheme.typography.titleSmall.fontSize)
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedGradeTermDropdown = true
                                    if (activeClass?.isTermUnlocked(2) == false ||
                                        activeClass?.isTermUnlocked(3) == false ||
                                        activeClass?.isTermUnlocked(4) == false
                                    ) {
                                        viewModel.startActivationListener()
                                    }
                                },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.5.dp, if (activeTermId == 4) Color(0xFFD32F2F) else Color(0xFF2E7D32)),
                            colors = CardDefaults.outlinedCardColors(
                                containerColor = if (activeTermId == 4) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("📅", fontSize = 16.sp)
                                    Text(
                                        text = currentGradeTermDisplay,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (activeTermId == 4) Color(0xFFC62828) else Color(0xFF1B5E20)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "اختر الفصل",
                                    tint = if (activeTermId == 4) Color(0xFFD32F2F) else Color(0xFF2E7D32)
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = expandedGradeTermDropdown,
                            onDismissRequest = { expandedGradeTermDropdown = false },
                            modifier = Modifier.fillMaxWidth(0.88f)
                        ) {
                            terms.forEach { (termId, termName) ->
                                val isLocked = activeClass?.isTermUnlocked(termId) == false
                                val displayName = if (isLocked) "$termName 🔒" else termName
                                val isTerm4 = (termId == 4)

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isTerm4) Color(0xFFFFEBEE) else Color(0xFFF1F8E9)
                                    ),
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (isTerm4) Color(0xFFD32F2F) else Color(0xFF2E7D32)
                                    )
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Column(modifier = Modifier.fillMaxWidth()) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = displayName,
                                                        fontWeight = if (activeTermId == termId) FontWeight.Black else FontWeight.Bold,
                                                        color = if (isTerm4) Color(0xFFC62828) else Color(0xFF1B5E20),
                                                        fontSize = 13.5.sp
                                                    )
                                                    if (activeTermId == termId) {
                                                        Text("✓", color = if (isTerm4) Color(0xFFC62828) else Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                                if (isTerm4) {
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = uiT("مخصص للوافدين الجدد الذين لم يدرجو نتائج الفصل الأول والثانى"),
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFFC62828),
                                                        lineHeight = 14.sp
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            expandedGradeTermDropdown = false
                                            // الفصل المقفول محليًا: نُظهر النتيجة فورًا دون انتظار الخادم (حتى لا يظنّ المستخدم أن التطبيق تعطّل)،
                                            // ويستمر التحقق من الخادم في الخلفية، فإن كان الفصل مفعّلًا هناك فُتح وأُغلقت النافذة تلقائيًا.
                                            val lockedLocally = activeClass != null && !activeClass.isTermUnlocked(termId)
                                            if (lockedLocally && activeClass != null) {
                                                if (!activeClass.isSyncedToServer) {
                                                    viewModel.resendUnsyncedClasses()
                                                    Toast.makeText(
                                                        context,
                                                        com.example.ui.utils.uiT("لم يصل قسمك إلى الخادم بعد. تأكد من اتصالك بالإنترنت وأعد المحاولة بعد لحظات."),
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                } else if (activeClass.isActivationExpired()) {
                                                    Toast.makeText(
                                                        context,
                                                        "هذا القسم من سنة دراسية منتهية (${activeClass.academicYear})، والتفعيل يخصّ السنة الجارية فقط. أما كشوف هذا القسم فهي متاحة لك بدون تفعيل من صفحة الكشوف.",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                } else {
                                                    targetTermNameForActivation = termName
                                                    showActivationPromoDialog = true
                                                }
                                            }
                                            viewModel.checkTermLockAndSelect(termId, activeClass?.id) { isUnlocked ->
                                                if (isUnlocked && lockedLocally) {
                                                    showActivationPromoDialog = false
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Selection Mode Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    BiText(ar = AppLocalization.tr("grading_method", "طريقة رصد العلامات 🛠️", appLanguage), fr = if (appLanguage == "fr") null else BiFr.of("طريقة رصد العلامات 🛠️"), fontWeight = FontWeight.Black, color = BentoText, fontSize = MaterialTheme.typography.titleSmall.fontSize)
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (entryMode == 0) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { entryMode = 0 }
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = AppLocalization.tr("grade_by_subject", "رصد نتيجة مادة للقسم", appLanguage),
                                color = if (entryMode == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (entryMode == 1) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { entryMode = 1 }
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = AppLocalization.tr("grade_by_student", "رصد مواد لطالب واحد", appLanguage),
                                color = if (entryMode == 1) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Subject or Student Selector Card
            if (activeClass == null) {
                EmptyStateCard(
                    title = AppLocalization.tr("select_class_first", "الرجاء اختيار قسم أولاً 🏫", appLanguage),
                    description = AppLocalization.tr("select_class_first_desc", "قم باختيار قسم دراسي لتفعيل واجهة الخيارات الإضافية.", appLanguage)
                )
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { 
                            if (entryMode == 0) showSubjectDialog = true else showStudentDialog = true 
                        },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (entryMode == 0) Icons.Default.Book else Icons.Default.Person,
                                contentDescription = null,
                                tint = BentoPrimary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (entryMode == 0) AppLocalization.tr("select_subject_prompt", "المادة الدراسية المطلوبة 📘", appLanguage) else AppLocalization.tr("select_student_prompt", "الطالب المستهدف 👨‍🎓", appLanguage),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (entryMode == 0) {
                                        activeSubject?.name ?: AppLocalization.tr("choose_subject_ph", "اختر المادة الدراسية...", appLanguage)
                                    } else {
                                        activeStudent?.name ?: AppLocalization.tr("choose_student_ph", "اختر الطالب...", appLanguage)
                                    },
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = BentoText
                                )
                            }
                        }
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val isReadyToStart = if (entryMode == 0) activeSubject != null else activeStudent != null
                Button(
                    onClick = { isGradingActive = true },
                    enabled = isReadyToStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("start_grading_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BentoPrimary,
                        disabledContainerColor = BentoPrimary.copy(alpha = 0.4f),
                        contentColor = Color.White,
                        disabledContentColor = Color.White.copy(alpha = 0.6f)
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Icon(Icons.Default.ArrowForward, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = AppLocalization.tr("start_grading_btn", "البدء في رصد الدرجات 🚀", appLanguage),
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }

    // LIST DIALOG: CHOOSE SUBJECT
    if (showSubjectDialog) {
        DialogSelection(
            title = "اختر المادة الدراسية",
            items = availableSubjects,
            itemName = { it.name },
            onItemSelected = {
                viewModel.selectSubject(it.id)
                showSubjectDialog = false
            },
            onDismiss = { showSubjectDialog = false }
        )
    }

    // LIST DIALOG: CHOOSE STUDENT
    if (showStudentDialog) {
        DialogSelection(
            title = "اختر الطالب",
            items = classStudents,
            itemName = { "${classStudents.indexOf(it) + 1} - ${it.name}" },
            onItemSelected = {
                viewModel.selectStudent(it.id)
                showStudentDialog = false
            },
            onDismiss = { showStudentDialog = false }
        )
    }

    if (showActivationPromoDialog) {
        val currentUser by viewModel.currentUser.collectAsState()
        val email = currentUser?.email ?: ""
        val classId = activeClass?.id ?: 0L
        // اسم القسم بدون تكرار السنة الدراسية [2026-2027] (تُكتب في سطر مستقل)
        val className = (activeClass?.getFormattedName() ?: "").replace(Regex("\\s*\\[\\s*\\d{4}\\s*[-/]\\s*\\d{4}\\s*\\]"), "").trim()
        val academicYear = activeClass?.academicYear?.ifBlank { "2025-2026" } ?: "2025-2026"

        val termNameForForm = targetTermNameForActivation ?: "الفصل الثاني"
        val formTermId = when {
            termNameForForm.contains("الأخير") || termNameForForm.contains("الرابع") -> 4
            termNameForForm.contains("الثالث") -> 3
            else -> 2
        }
        if (PayConfig.newMethodVisible() && !activationViaWhatsApp) {
            ActivationPaymentDialog(
                email = email,
                classes = classSections,
                initialClassId = classId,
                targetTermId = formTermId,
                isFinalTermOnly = formTermId == 4,
                onWhatsApp = { activationViaWhatsApp = true },
                onDismiss = { showActivationPromoDialog = false }
            )
        } else {
            ActivationPromoDialog(
                email = email,
                classId = classId,
                className = className,
                academicYear = academicYear,
                wilaya = activeClass?.wilaya?.trim() ?: "",
                moughataa = activeClass?.moughataa?.trim() ?: "",
                targetTermName = targetTermNameForActivation ?: "الفصل الثاني",
                isFinalTermOnlyFeatureEnabled = isFinalTermOnlyFeatureEnabled,
                onDismiss = { showActivationPromoDialog = false; activationViaWhatsApp = false }
            )
        }
    }

    var pendingSlip by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    val askSlipType: (String, () -> Unit) -> Unit = { kind, action -> pendingSlip = kind to action }
    val slipClass = activeClass
    val slipPending = pendingSlip
    if (slipClass != null && slipPending != null) {
        val kind = slipPending.first
        val action = slipPending.second
        var pickDouble by remember(kind) { mutableStateOf(false) }
        val hasPrevOption = (kind == "term" || kind == "final") && activeTermId in 2..3
        var prev by remember(kind) { mutableStateOf(true) }
        val frInit = remember(slipClass.id) { DoubleSlips.frNames(context, slipClass) }
        var frSchool by remember(slipClass.id) { mutableStateOf(frInit.school) }
        val prefix = if (kind == "term" && activeTermId >= 3) "final" else kind
        fun preview(name: String): androidx.compose.ui.graphics.ImageBitmap? = try {
            val suffix = if (kind == "term" || kind == "final") (if (hasPrevOption && prev) "_p1" else "_p0") else ""
            context.assets.open("slip_previews/${prefix}_$name$suffix.jpg").use { android.graphics.BitmapFactory.decodeStream(it) }?.asImageBitmap()
        } catch (e: Exception) { null }
        AlertDialog(
            onDismissRequest = { pendingSlip = null },
            title = { Text(if (kind.startsWith("list")) "اختر شكل اللائحة" else "اختر شكل الكشف", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        if (pickDouble == false) Button(onClick = { pickDouble = false }, modifier = Modifier.weight(1f)) { Text((if (kind.startsWith("list")) "لائحة عربية" else "كشف عربي"), fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                        else OutlinedButton(onClick = { pickDouble = false }, modifier = Modifier.weight(1f)) { Text((if (kind.startsWith("list")) "لائحة عربية" else "كشف عربي"), fontSize = 13.sp) }
                        if (pickDouble == true) Button(onClick = { pickDouble = true }, modifier = Modifier.weight(1f)) { Text((if (kind.startsWith("list")) "لائحة مزدوجة (عربي + فرنسي)" else "كشف مزدوج (عربي + فرنسي)"), fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                        else OutlinedButton(onClick = { pickDouble = true }, modifier = Modifier.weight(1f)) { Text((if (kind.startsWith("list")) "لائحة مزدوجة (عربي + فرنسي)" else "كشف مزدوج (عربي + فرنسي)"), fontSize = 13.sp) }
                    }
                    if (hasPrevOption) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                if (activeTermId == 2) "إخفاء نتائج الفصل الأول من الكشف"
                                else "إخفاء نقاط مواد الفصلين الأول والثاني (تظهر معدلاتهما والمعدل العام فقط)",
                                fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)
                            )
                            Switch(checked = !prev, onCheckedChange = { prev = !it })
                        }
                    }
                    if (pickDouble) {
                        Text("اسم المدرسة بالفرنسية (غير موجود في قاموس، صحّحه إن كان النقل غير صحيح):", fontSize = 11.sp)
                        OutlinedTextField(value = frSchool, onValueChange = { frSchool = it }, label = { Text("École (المدرسة)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                    run {
                        val bmp = remember(kind, pickDouble, prev) { preview(if (pickDouble) "dbl" else "ar") }
                        androidx.compose.material3.Card(modifier = Modifier.fillMaxWidth(), border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                if (bmp != null) androidx.compose.foundation.Image(bitmap = bmp, contentDescription = null, contentScale = androidx.compose.ui.layout.ContentScale.FillWidth, modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp))
                                Text("نموذج توضيحي", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (pickDouble) DoubleSlips.saveSchoolFr(context, slipClass, frSchool)
                    DoubleSlips.enabled = pickDouble
                    if (hasPrevOption) { DoubleSlips.showPrev = prev; DoubleSlips.printPrev = prev } else DoubleSlips.printPrev = null
                    pendingSlip = null
                    action()
                }) { Text(if (kind.startsWith("list")) "سحب اللائحة" else "سحب الكشف") }
            },
            dismissButton = { TextButton(onClick = { pendingSlip = null }) { Text("إلغاء") } }
        )
    }

    
if (showPullOptionsDialog && activeClass != null) {
        AlertDialog(
            onDismissRequest = { showPullOptionsDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Print,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    BiText(ar = uiT("سحب الكشوف والتقارير 📋"), fr = BiFr.of("سحب الكشوف والتقارير 📋"), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = uiTf("القسم: {0} | الفصل الدراسي: الفصل {1}", activeClass.name, activeTermId),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Text(
                        text = uiT("تم رصد جميع النتائج بنجاح! اختر نوع الكشف الذي ترغب في طباعته أو تصديره بصيغة PDF:"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )

                    // نوع الكشف: عربي أو مزدوج (عربي + فرنسي جنبًا إلى جنب)
                    LaunchedEffect(Unit) { DoubleSlips.enabled = false }
                    LaunchedEffect(activeTermId) { DoubleSlips.showPrev = true }
                    BiText(ar = uiT("تم رصد جميع النتائج بنجاح! اختر نوع الكشف الذي ترغب في طباعته أو تصديره بصيغة PDF:"), fr = BiFr.of("تم رصد جميع النتائج بنجاح! اختر نوع الكشف الذي ترغب في طباعته أو تصديره بصيغة PDF:"), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f), fontSize = MaterialTheme.typography.bodySmall.fontSize)

                    // نوع الكشف: عربي أو مزدوج (عربي + فرنسي جنبًا إلى جنب)
                    LaunchedEffect(Unit) { DoubleSlips.enabled = false }
                    // إظهار نتائج الفصول السابقة في كشف الفصل (الثاني: الأول، الثالث/الأخير: الأول والثاني)
                    var showPrevTerms by remember(activeTermId) { mutableStateOf(true) }
                    LaunchedEffect(activeTermId) { DoubleSlips.showPrev = true }
                    if (activeTermId >= 2) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                if (activeTermId == 2) "إخفاء نتائج الفصل الأول من الكشف"
                                else "إخفاء نقاط مواد الفصلين الأول والثاني (تظهر معدلاتهما والمعدل العام فقط)",
                                fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BentoText, modifier = Modifier.weight(1f)
                            )
                            Switch(checked = !showPrevTerms, onCheckedChange = { showPrevTerms = !it; DoubleSlips.showPrev = !it })
                        }
                    }

                    // Option 1: سحب كشوف درجات القسم
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        BiText(ar = uiT("🗒️ كشوف درجات طلاب القسم للفصل المحدد (كشفين بالصفحة)"), fr = BiFr.of("🗒️ كشوف درجات طلاب القسم للفصل المحدد (كشفين بالصفحة)"), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = BentoText)
                        Button(
                            onClick = { askSlipType("term") {
                                if (performanceList.isEmpty()) {
                                    Toast.makeText(context, com.example.ui.utils.uiT("لا توجد علامات مرصودة بالقسم للمشاركة"), Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.runWithLoading("جاري تصدير كشوف درجات الطلاب كملف PDF للمشاركة...") {
                                        val html = HtmlReportHelper.generateReportCardsHtml(
                                            context = context,
                                            className = activeClass.name,
                                            performances = performanceList,
                                            subjects = subjects,
                                            activeTermId = activeTermId,
                                            activeClass = activeClass,
                                            viewModel = viewModel
                                        )
                                        val termName = when (activeTermId) {
                                            1 -> "الأول"
                                            2 -> "الثاني"
                                            3 -> "الثالث"
                                            else -> activeTermId.toString()
                                        }
                                        HtmlReportHelper.shareHtmlAsPdf(context, html, "كشوف_درجات_قسم_${activeClass.name}_الفصل_${termName}.pdf", isLandscape = true)
                                    }
                                }
                            } },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            BiText(ar = uiT("📥 سحب ومشاركة كشوف الدرجات (PDF)"), fr = BiFr.of("📥 سحب ومشاركة كشوف الدرجات (PDF)"), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                        }
                    }

                    // Option 2: سحب لائحة نتائج القسم التفصيلية
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        BiText(ar = uiT("📊 لائحة النتائج وجدول علامات الفصل التفصيلي للقسم"), fr = BiFr.of("📊 لائحة النتائج وجدول علامات الفصل التفصيلي للقسم"), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = BentoText)
                        Button(
                            onClick = {
                                if (performanceList.isEmpty()) {
                                    Toast.makeText(context, com.example.ui.utils.uiT("لا توجد علامات مرصودة بالقسم للمشاركة"), Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.runWithLoading("جاري تصدير لائحة النتائج التفصيلية كملف PDF للمشاركة...") {
                                        val html = HtmlReportHelper.generateDetailedTermLedgerHtml(
                                            context = context,
                                            className = activeClass.name,
                                            performances = performanceList,
                                            subjects = subjects,
                                            activeTermId = activeTermId,
                                            activeClass = activeClass,
                                            viewModel = viewModel
                                        )
                                        val termName = when (activeTermId) {
                                            1 -> "الأول"
                                            2 -> "الثاني"
                                            3 -> "الثالث"
                                            else -> activeTermId.toString()
                                        }
                                        HtmlReportHelper.shareHtmlAsPdf(context, html, "لائحة_النتائج_التفصيلية_قسم_${activeClass.name}_الفصل_${termName}.pdf", isLandscape = true)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            BiText(ar = uiT("📥 سحب ومشاركة كشف النتائج التفصيلي (PDF)"), fr = BiFr.of("📥 سحب ومشاركة كشف النتائج التفصيلي (PDF)"), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                        }
                    }

                    if (activeTermId == 3 || activeTermId == 4) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        Text(
                            text = if (activeTermId == 4) "🎓 كشوف ونتائج الفصل الأخير فقط والنتائج السنوية:" else "🎓 كشوف ونتائج الفصل الثالث والنتائج السنوية:",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // 1. سحب كشوف الدرجات للفصل الثالث/الأخير مع المعدلات و المعدل العام
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(if (activeTermId == 4) "🗒️ كشف درجات الفصل الأخير مع معدلات الفصول السابقة والمعدل العام (كشفين بالصفحة)" else "🗒️ كشف درجات الفصل الثالث مع المعدلات والمعدل العام (كشفين بالصفحة)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = BentoText)
                            Button(
                                onClick = { askSlipType("final") {
                                    if (performanceList.isEmpty()) {
                                        Toast.makeText(context, com.example.ui.utils.uiT("لا توجد علامات مرصودة بالقسم للمشاركة"), Toast.LENGTH_SHORT).show()
                                    } else {
                                        val labelText = if (activeTermId == 4) "الفصل الأخير" else "الفصل الثالث"
                                        viewModel.runWithLoading("جاري تصدير كشوف درجات $labelText كملف PDF للمشاركة...") {
                                            val html = HtmlReportHelper.generateReportCardsHtml(
                                                context = context,
                                                className = activeClass.name,
                                                performances = performanceList,
                                                subjects = subjects,
                                                activeTermId = activeTermId,
                                                activeClass = activeClass,
                                                viewModel = viewModel
                                            )
                                            val fileNameSuffix = if (activeTermId == 4) "الفصل_الأخير_فقط" else "الفصل_الثالث"
                                            HtmlReportHelper.shareHtmlAsPdf(context, html, "كشوف_درجات_${fileNameSuffix}_قسم_${activeClass.name}.pdf", isLandscape = true)
                                        }
                                    }
                                } },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (activeTermId == 4) "📥 سحب ومشاركة كشوف الفصل الأخير (PDF)" else "📥 سحب ومشاركة كشوف الفصل الثالث (PDF)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                            }
                        }

                        // 2. سحب كشوف الدرجات للمعدلات و الرتبه
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            BiText(ar = uiT("📑 كشف درجات المعدلات والرتبة السنوية فقط (3 بالورقة عمودياً)"), fr = BiFr.of("📑 كشف درجات المعدلات والرتبة السنوية فقط (3 بالورقة عمودياً)"), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = BentoText)
                            Button(
                                onClick = { askSlipType("avg") {
                                    if (classStudents.isEmpty()) {
                                        Toast.makeText(context, com.example.ui.utils.uiT("القسم فارغ لا يمكن سحب الكشوف"), Toast.LENGTH_SHORT).show()
                                    } else {
                                        viewModel.runWithLoading("جاري تصدير كشوف المعدلات السنوية كملف PDF للمشاركة...") {
                                            val html = HtmlReportHelper.generateAveragesOnlyReportCardsHtml(
                                                context = context,
                                                className = activeClass.name,
                                                students = classStudents,
                                                activeClass = activeClass,
                                                viewModel = viewModel
                                            )
                                            HtmlReportHelper.shareHtmlAsPdf(context, html, "كشوف_المعدلات_فقط_قسم_${activeClass.name}.pdf", isLandscape = false)
                                        }
                                    }
                                } },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                BiText(ar = uiT("📥 سحب ومشاركة كشوف المعدلات السنوية (PDF)"), fr = BiFr.of("📥 سحب ومشاركة كشوف المعدلات السنوية (PDF)"), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                            }
                        }

                        // 3. سحب كشوف الدرجات للمواد فى جميع الفصول مع المعدل العام و الرتبه
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            BiText(ar = uiT("📊 كشوف نقاط المواد في جميع الفصول مع المعدل العام والرتبة السنوية (كشفان بالصفحة)"), fr = BiFr.of("📊 كشوف نقاط المواد في جميع الفصول مع المعدل العام والرتبة السنوية (كشفان بالصفحة)"), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = BentoText)
                            Button(
                                onClick = { askSlipType("annual") {
                                    if (classStudents.isEmpty()) {
                                        Toast.makeText(context, com.example.ui.utils.uiT("القسم فارغ لا يمكن سحب الكشوف"), Toast.LENGTH_SHORT).show()
                                    } else {
                                        viewModel.runWithLoading("جاري تصدير كشوف النقاط السنوية كملف PDF للمشاركة...") {
                                            val html = HtmlReportHelper.generateThreeTermGradesReportCardsHtml(
                                                context = context,
                                                className = activeClass.name,
                                                students = classStudents,
                                                subjects = subjects,
                                                activeClass = activeClass,
                                                viewModel = viewModel
                                            )
                                            HtmlReportHelper.shareHtmlAsPdf(context, html, "كشوف_النقاط_الفصول_الثلاثة_قسم_${activeClass.name}.pdf", isLandscape = true)
                                        }
                                    }
                                } },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                BiText(ar = uiT("📥 سحب ومشاركة كشوف النقاط السنوية (PDF)"), fr = BiFr.of("📥 سحب ومشاركة كشوف النقاط السنوية (PDF)"), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPullOptionsDialog = false }) {
                    BiTextA(ar = uiT("إغلاق"), fr = BiFr.of("إغلاق"), fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    if (showStudentSelectorInDialog && activeClass != null) {
        DialogSelection(
            title = "اختر الطالب المطلوب",
            items = classStudents,
            itemName = { "${classStudents.indexOf(it) + 1} - ${it.name}" },
            onItemSelected = { student ->
                val studentPerf = performanceList.find { it.student.id == student.id }
                if (studentPerf != null) {
                    val html = HtmlReportHelper.generateReportCardsHtml(
                        context = context,
                        className = activeClass.name,
                        performances = performanceList,
                        subjects = subjects,
                        activeTermId = activeTermId,
                        activeClass = activeClass,
                        viewModel = viewModel,
                        targetStudentId = student.id
                    )
                    if (shareOnSelect) {
                        HtmlReportHelper.shareHtmlAsPdf(context, html, "كشف_درجات_${student.name.replace(" ", "_")}.pdf", isLandscape = true)
                    } else {
                        HtmlReportHelper.printHtml(context, html, "كشف_درجات_${student.name}", isLandscape = true)
                    }
                } else {
                    Toast.makeText(context, com.example.ui.utils.uiT("الرجاء التأكد من رصد درجات هذا الطالب"), Toast.LENGTH_SHORT).show()
                }
                showStudentSelectorInDialog = false
            },
            onDismiss = { showStudentSelectorInDialog = false }
        )
    }
}

// --- TAB 2: REPORTS & LEDGERS ---
@Composable
fun ReportsTab(
    viewModel: TeacherViewModel,
    classSections: List<ClassSection>,
    subjects: List<Subject>,
    students: List<Student>
) {
    EnhancedReportsTab(viewModel, classSections, subjects, students)
}

/*
    val selectedClassId by viewModel.selectedClassId.collectAsState()
    val activeClass = classSections.find { it.id == selectedClassId }
    val classStudents = students.filter { it.classId == selectedClassId }

    val performanceList by viewModel.currentClassPerformance.collectAsState()
    val activeTermId by viewModel.selectedTermId.collectAsState()

    var reportMode by remember { mutableStateOf(0) } // 0: Student Report Card, 1: Class Full Ledger
    val selectedStudentId by viewModel.selectedStudentId.collectAsState()
    val activeStudentPerf = performanceList.find { it.student.id == selectedStudentId }

    var showClassSelectionDialog by remember { mutableStateOf(false) }
    var showStudentSelectionDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = uiT("استخراج التقارير وسحب الكشوف 📊"),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = uiT("شاهد كشوف درجات الطلاب مع احتساب المعدل والرتبة، أو اسحب اللائحة التفصيلية للقسم للفصل المحدد."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Class Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showClassSelectionDialog = true }
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                BiText(ar = uiT("المجموعة والصف"), fr = BiFr.of("المجموعة والصف"), fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                Text(
                    text = activeClass?.name ?: "الرجاء اختيار مجموعة معينة...",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Progress of grades entry
        val progressPercent = gradingProgress
        val progressColor = if (progressPercent == 100) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary
        val progressTrackColor = progressColor.copy(alpha = 0.15f)
        val progressText = if (progressPercent == 100) {
            "اكتمل إدخال النتائج: 100% ✓"
        } else {
            "تقدم إدخال النتائج: $progressPercent%"
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = progressText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = progressColor
            )
            LinearProgressIndicator(
                progress = { progressPercent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = progressColor,
                trackColor = progressTrackColor
            )
        }

        // Term Selector (الفصول الدراسية)
        val isFinalTermOnlyFeatureEnabled by viewModel.isFinalTermOnlyFeatureEnabled.collectAsState()
        val isCardTerm4Active = activeClass?.isTerm4Activated == true
        val isCardTerm3Active = activeClass?.isTerm3Activated == true

        Text(
            text = uiT("تحديد الفصل الدراسي للاستعراض والرصد 📅"),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp),
            color = BentoText
        )

        // 1. المستطيل الأخضر للفصول الثلاثة العادية
        if (!isCardTerm4Active) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9).copy(alpha = 0.6f)),
                border = BorderStroke(1.5.dp, Color(0xFF2E7D32))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    BiText(ar = uiT("فصول السنة العادية 🟢"), fr = BiFr.of("فصول السنة العادية 🟢"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20), modifier = Modifier.padding(bottom = 6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            1 to "الفصل الأول ❶",
                            2 to "الفصل الثاني ❷",
                            3 to "الفصل الثالث ❸"
                        ).forEach { (termId, termName) ->
                            val isSelected = activeTermId == termId
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) Color(0xFF2E7D32) else Color.White)
                                    .border(1.dp, if (isSelected) Color(0xFF1B5E20) else Color(0xFFA5D6A7), RoundedCornerShape(10.dp))
                                    .clickable {
                                        viewModel.selectTerm(termId)
                                    }
                                    .padding(vertical = 10.dp, horizontal = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = termName,
                                        color = if (isSelected) Color.White else Color(0xFF1B5E20),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. المستطيل الأحمر المخصص للفصل الأخير فقط
        if (!isCardTerm3Active && (isFinalTermOnlyFeatureEnabled || isCardTerm4Active)) {
            if (!isCardTerm4Active) {
                Spacer(modifier = Modifier.height(10.dp))
            }
            val isFinalSelected = activeTermId == 4
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE).copy(alpha = 0.7f)),
                border = BorderStroke(1.5.dp, Color(0xFFD32F2F))
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isFinalSelected) Color(0xFFD32F2F) else Color.White)
                            .border(1.dp, if (isFinalSelected) Color(0xFFB71C1C) else Color(0xFFEF9A9A), RoundedCornerShape(10.dp))
                            .clickable {
                                viewModel.selectTerm(4)
                            }
                            .padding(vertical = 11.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BiText(ar = uiT("الفصل الأخير فقط ⭐"), fr = BiFr.of("الفصل الأخير فقط ⭐"), color = if (isFinalSelected) Color.White else Color(0xFFC62828), fontWeight = FontWeight.Black, fontSize = 13.sp)
                        }
                    }

                    // الرسالة الصغيرة أسفل خيار الفصل الأخير فقط في مستطيله الأحمر
                    BiText(ar = uiT("💡 مخصص للوافدين الجدد الذين لم يدرجو نتائج الفصل الأول والثانى"), fr = BiFr.of("💡 مخصص للوافدين الجدد الذين لم يدرجو نتائج الفصل الأول والثانى"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828), modifier = Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (activeClass == null) {
            Spacer(modifier = Modifier.height(32.dp))
            EmptyStateCard(
                title = "لم يتم اختيار أي قسم",
                description = "الرجاء تحديد القسم المراد استخراج الكشوف والتقارير له من الأعلى."
            )
        } else {
            // Mode Selectors
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (reportMode == 0) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { reportMode = 0 }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BiText(ar = uiT("كشف درجات طالب فردي"), fr = BiFr.of("كشف درجات طالب فردي"), color = if (reportMode == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (reportMode == 1) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { reportMode = 1 }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BiText(ar = uiT("التقرير التفصيلي العام"), fr = BiFr.of("التقرير التفصيلي العام"), color = if (reportMode == 1) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (reportMode == 0) {
                // -- Option 0: Single Report Card --
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showStudentSelectionDialog = true }
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        BiText(ar = uiT("طالب كشف النقاط"), fr = BiFr.of("طالب كشف النقاط"), fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = activeStudentPerf?.student?.name ?: "اختر طالباً...",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = null)
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (activeStudentPerf == null) {
                    EmptyStateCard(
                        title = "الرجاء اختيار الطالب",
                        description = "اختر الطالب المطلوب عرض كشف درجات ومعدله وترتيبه."
                    )
                } else {
                    // Show Beautiful Mauritanian Pattern Report Card
                    val sortedStudents = remember(classStudents) { classStudents.sortedBy { it.id } }
                    val callNumber = remember(sortedStudents, activeStudentPerf) {
                        if (activeStudentPerf != null) {
                            sortedStudents.indexOfFirst { it.id == activeStudentPerf.student.id } + 1
                        } else {
                            1
                        }
                    }

                    val remarkAvg = if (activeTermId == 3 || activeTermId == 4) {
                        viewModel.calculateStudentGeneralAverage(activeStudentPerf.student.id, activeClass.id)
                    } else {
                        activeStudentPerf.averageScore
                    }
                    val remarkText = HtmlReportHelper.remarkFor(remarkAvg, viewModel, activeStudentPerf.student.id, activeClass.id, activeClass.level, activeTermId.coerceAtMost(3))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.5.dp, Color.Black),
                        elevation = CardDefaults.cardElevation(3.dp),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(12.dp)
                        ) {
                            // --- Dual-sided official header in Arabic ---
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                // Right Column (aligned right)
                                Column(
                                    modifier = Modifier.weight(1.2f),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    BiText(ar = uiT("الجمهورية الإسلامية الموريتانية"), fr = BiFr.of("الجمهورية الإسلامية الموريتانية"), fontSize = 8.5.sp, fontWeight = FontWeight.Black, color = Color.Black)
                                    BiText(ar = uiT("وزارة التربية وإصلاح النظام التعليمي"), fr = BiFr.of("وزارة التربية وإصلاح النظام التعليمي"), fontSize = 7.5.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                    Text("الإدارة الجهوية للتربية: ${activeClass.wilaya.ifBlank { "غوركل" }}", fontSize = 7.5.sp, color = Color.Black)
                                    Text("مفتشية مقاطعة: ${activeClass.moughataa.ifBlank { "لكصيبه 1" }}", fontSize = 7.5.sp, color = Color.Black)
                                    Text("المدرسة: ${activeClass.schoolName.ifBlank { "الطلحايه 1" }}", fontSize = 7.5.sp, color = Color.Black)
                                }

                                // Center Column (Emblem + Title)
                                Column(
                                    modifier = Modifier.weight(0.8f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    MauritaniaSeal(
                                        modifier = Modifier
                                            .size(75.dp)
                                            .padding(bottom = 4.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = when (activeTermId) {
                                            1 -> "نتائج الامتحان الأول"
                                            2 -> "نتائج الامتحان الثاني"
                                            else -> "نتائج الامتحان الثالث"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                // Left Column (aligned left)
                                Column(
                                    modifier = Modifier.weight(1.0f),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    BiText(ar = uiT("شرف - إخاء - عدل"), fr = BiFr.of("شرف - إخاء - عدل"), fontSize = 8.5.sp, fontWeight = FontWeight.Black, color = Color.Black)
                                    Text("السنة الدراسية: ${activeClass.academicYear.ifBlank { "2025 - 2026" }}", fontSize = 7.5.sp, color = Color.Black)
                                    BiText(ar = uiTf("القسم: {0}", HtmlReportHelper.getDisplayClassName(activeClass)), fr = BiFr.f("القسم: {0}", HtmlReportHelper.getDisplayClassName(activeClass)), fontSize = 7.5.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                    Text("الفصل: ${when(activeTermId) { 1 -> "الأول" 2 -> "الثاني" else -> "الثالث" }}", fontSize = 7.5.sp, color = Color.Black)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // --- Student ID Block ---
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                BiText(ar = uiTf("الاسم الكامل: {0}", activeStudentPerf.student.name), fr = BiFr.f("الاسم الكامل: {0}", activeStudentPerf.student.name), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                BiText(ar = uiTf("رقم النداء: {0}", callNumber), fr = BiFr.f("رقم النداء: {0}", callNumber), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                BiText(ar = uiTf("الرقم المدرسي: {0}", activeStudentPerf.student.schoolId), fr = BiFr.f("الرقم المدرسي: {0}", activeStudentPerf.student.schoolId), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // --- Official Grading Table ---
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color.Black)
                                    .height(androidx.compose.foundation.layout.IntrinsicSize.Max)
                            ) {
                                // Right 75%: Subjects, Scores, Totals, and Averages
                                Column(
                                    modifier = Modifier.weight(0.75f)
                                ) {
                                    // Header
                                    Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFF2F2F2))) {
                                        Box(
                                            modifier = Modifier
                                                .weight(2f)
                                                .border(0.5.dp, Color.Black)
                                                .padding(vertical = 4.dp, horizontal = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            BiText(ar = uiT("المادة"), fr = BiFr.of("المادة"), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .border(0.5.dp, Color.Black)
                                                .padding(vertical = 4.dp, horizontal = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            BiText(ar = uiT("النقاط"), fr = BiFr.of("النقاط"), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                        }
                                    }

                                    // Content
                                    var totalMax = 0
                                    var totalScoreValue = 0.0
                                    subjects.forEach { sub ->
                                        val score = activeStudentPerf.gradesMap[sub.id]
                                        val isJustX = sub.id in activeStudentPerf.justifiedSubjectIds
                                        val scoreStr = if (isJustX) "غ|م" else if (score != null) HtmlReportHelper.formatCleanNumber(score) else "-"
                                        if (!isJustX) totalMax += sub.maxPoints
                                        totalScoreValue += (score ?: 0.0)

                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(2f)
                                                    .border(0.5.dp, Color.Black)
                                                    .padding(vertical = 4.dp, horizontal = 6.dp),
                                                contentAlignment = Alignment.CenterStart
                                            ) {
                                                Text(sub.name, fontSize = 10.sp, modifier = Modifier.padding(start = 4.dp), color = Color.Black)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .border(0.5.dp, Color.Black)
                                                    .padding(vertical = 4.dp, horizontal = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("${sub.maxPoints} / $scoreStr", fontSize = 10.sp, color = Color.Black, style = androidx.compose.ui.text.TextStyle(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr))
                                            }
                                        }
                                    }

                                    // Total (المجموع)
                                    Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFFAFAFA))) {
                                        Box(
                                            modifier = Modifier
                                                .weight(2f)
                                                .border(0.5.dp, Color.Black)
                                                .padding(vertical = 4.dp, horizontal = 6.dp),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            BiText(ar = uiT("المجموع"), fr = BiFr.of("المجموع"), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp), color = Color.Black)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .border(0.5.dp, Color.Black)
                                                .padding(vertical = 4.dp, horizontal = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("$totalMax / ${HtmlReportHelper.formatCleanNumber(totalScoreValue)}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black, style = androidx.compose.ui.text.TextStyle(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr))
                                        }
                                    }

                                    // Averages block
                                    if (activeTermId == 3 || activeTermId == 4) {
                                        val avg1 = viewModel.calculateStudentTermAverage(activeStudentPerf.student.id, activeClass.id, 1)
                                        val avg2 = viewModel.calculateStudentTermAverage(activeStudentPerf.student.id, activeClass.id, 2)
                                        val avg3 = activeStudentPerf.averageScore
                                        val generalAverage = viewModel.calculateStudentGeneralAverage(activeStudentPerf.student.id, activeClass.id)
                                        val generalRank = viewModel.calculateStudentGeneralRank(activeStudentPerf.student.id, activeClass.id)

                                        // Exam 1 Avg
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Box(modifier = Modifier.weight(2f).border(0.5.dp, Color.Black).padding(vertical = 4.dp, horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                                                BiText(ar = uiT("معدل الامتحان الأول"), fr = BiFr.of("معدل الامتحان الأول"), fontSize = 10.sp, modifier = Modifier.padding(start = 4.dp), color = Color.Black)
                                            }
                                            Box(modifier = Modifier.weight(1f).border(0.5.dp, Color.Black).padding(vertical = 4.dp, horizontal = 6.dp), contentAlignment = Alignment.Center) {
                                                Text(if (viewModel.isTermFullyAbsent(activeStudentPerf.student.id, activeClass.id, 1)) "-" else "20 / ${HtmlReportHelper.formatCleanNumber(avg1)}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                            }
                                        }
                                        // Exam 2 Avg
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Box(modifier = Modifier.weight(2f).border(0.5.dp, Color.Black).padding(vertical = 4.dp, horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                                                BiText(ar = uiT("معدل الامتحان الثاني"), fr = BiFr.of("معدل الامتحان الثاني"), fontSize = 10.sp, modifier = Modifier.padding(start = 4.dp), color = Color.Black)
                                            }
                                            Box(modifier = Modifier.weight(1f).border(0.5.dp, Color.Black).padding(vertical = 4.dp, horizontal = 6.dp), contentAlignment = Alignment.Center) {
                                                Text(if (viewModel.isTermFullyAbsent(activeStudentPerf.student.id, activeClass.id, 2)) "-" else "20 / ${HtmlReportHelper.formatCleanNumber(avg2)}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                            }
                                        }
                                        // Exam 3 Avg
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Box(modifier = Modifier.weight(2f).border(0.5.dp, Color.Black).padding(vertical = 4.dp, horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                                                BiText(ar = uiT("معدل الامتحان الثالث"), fr = BiFr.of("معدل الامتحان الثالث"), fontSize = 10.sp, modifier = Modifier.padding(start = 4.dp), color = Color.Black)
                                            }
                                            Box(modifier = Modifier.weight(1f).border(0.5.dp, Color.Black).padding(vertical = 4.dp, horizontal = 6.dp), contentAlignment = Alignment.Center) {
                                                Text(if (activeStudentPerf.termFullyAbsent) "-" else "20 / ${HtmlReportHelper.formatCleanNumber(avg3)}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                            }
                                        }
                                        // General Average (المعدل العام)
                                        Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFE8F5E9))) {
                                            Box(modifier = Modifier.weight(2f).border(0.5.dp, Color.Black).padding(vertical = 4.dp, horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                                                BiText(ar = uiT("المعدل العام"), fr = BiFr.of("المعدل العام"), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp), color = Color.Black)
                                            }
                                            Box(modifier = Modifier.weight(1f).border(0.5.dp, Color.Black).padding(vertical = 4.dp, horizontal = 6.dp), contentAlignment = Alignment.Center) {
                                                Text(if (viewModel.isYearFullyAbsent(activeStudentPerf.student.id, activeClass.id)) "-" else "20 / ${HtmlReportHelper.formatCleanNumber(generalAverage)}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                            }
                                        }
                                        // Final status
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Box(modifier = Modifier.weight(2f).border(0.5.dp, Color.Black).padding(vertical = 4.dp, horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                                                BiText(ar = uiT("القرار"), fr = BiFr.of("القرار"), fontSize = 10.sp, modifier = Modifier.padding(start = 4.dp), color = Color.Black)
                                            }
                                            Box(modifier = Modifier.weight(1f).border(0.5.dp, Color.Black).padding(vertical = 4.dp, horizontal = 6.dp), contentAlignment = Alignment.Center) {
                                                Text(viewModel.decisionText(activeClass.id, activeClass.level, 3, (if (isOutOfTen) generalAverage / 2.0 else generalAverage) >= viewModel.getDecisionBoundForClass(activeClass.id, activeClass.level, 3) && !viewModel.passBlocked(activeStudentPerf.student.id, activeClass.id, 3)), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                            }
                                        }
                                        // Rank (الرتبة)
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Box(modifier = Modifier.weight(2f).border(0.5.dp, Color.Black).padding(vertical = 4.dp, horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                                                BiText(ar = uiT("الرتبة"), fr = BiFr.of("الرتبة"), fontSize = 10.sp, modifier = Modifier.padding(start = 4.dp), color = Color.Black)
                                            }
                                            Box(modifier = Modifier.weight(1f).border(0.5.dp, Color.Black).padding(vertical = 4.dp, horizontal = 6.dp), contentAlignment = Alignment.Center) {
                                                Text(if (generalRank > 0) "$generalRank" else "-", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                            }
                                        }
                                    } else {
                                        val avg = activeStudentPerf.averageScore
                                        val rank = activeStudentPerf.rank

                                        // Average
                                        Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFE8F5E9))) {
                                            Box(modifier = Modifier.weight(2f).border(0.5.dp, Color.Black).padding(vertical = 4.dp, horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                                                BiText(ar = uiT("المعدل"), fr = BiFr.of("المعدل"), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp), color = Color.Black)
                                            }
                                            Box(modifier = Modifier.weight(1f).border(0.5.dp, Color.Black).padding(vertical = 4.dp, horizontal = 6.dp), contentAlignment = Alignment.Center) {
                                                Text(if (activeStudentPerf.termFullyAbsent) "-" else "20 / ${HtmlReportHelper.formatCleanNumber(avg)}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                            }
                                        }
                                        // Final status
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Box(modifier = Modifier.weight(2f).border(0.5.dp, Color.Black).padding(vertical = 4.dp, horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                                                BiText(ar = uiT("النتيجة النهائية"), fr = BiFr.of("النتيجة النهائية"), fontSize = 10.sp, modifier = Modifier.padding(start = 4.dp), color = Color.Black)
                                            }
                                            Box(modifier = Modifier.weight(1f).border(0.5.dp, Color.Black).padding(vertical = 4.dp, horizontal = 6.dp), contentAlignment = Alignment.Center) {
                                                Text(viewModel.decisionText(activeClass.id, activeClass.level, activeTermId.coerceAtMost(3), (if (isOutOfTen) avg / 2.0 else avg) >= viewModel.getDecisionBoundForClass(activeClass.id, activeClass.level, activeTermId.coerceAtMost(3)) && !viewModel.passBlocked(activeStudentPerf.student.id, activeClass.id, activeTermId.coerceAtMost(3))), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                            }
                                        }
                                        // Rank (الرتبة)
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Box(modifier = Modifier.weight(2f).border(0.5.dp, Color.Black).padding(vertical = 4.dp, horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                                                BiText(ar = uiT("الرتبة"), fr = BiFr.of("الرتبة"), fontSize = 10.sp, modifier = Modifier.padding(start = 4.dp), color = Color.Black)
                                            }
                                            Box(modifier = Modifier.weight(1f).border(0.5.dp, Color.Black).padding(vertical = 4.dp, horizontal = 6.dp), contentAlignment = Alignment.Center) {
                                                Text(if (rank > 0) "$rank" else "-", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                            }
                                        }
                                    }
                                }

                                // Left 25%: Remarks Column (الملاحظات)
                                Column(
                                    modifier = Modifier
                                        .weight(0.25f)
                                        .fillMaxHeight(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    // Header
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(0.5.dp, Color.Black)
                                            .background(Color(0xFFF2F2F2))
                                            .padding(vertical = 4.dp, horizontal = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        BiText(ar = uiT("الملاحظات"), fr = BiFr.of("الملاحظات"), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                    }
                                    // Value
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .border(0.5.dp, Color.Black)
                                            .padding(4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = remarkText,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            // --- Footer Signatures ---
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 14.dp, start = 8.dp, end = 8.dp, bottom = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BiText(ar = uiT("المدير"), fr = BiFr.of("المدير"), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                BiText(ar = uiT("المعلم"), fr = BiFr.of("المعلم"), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                            // Share / Copy buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val text = viewModel.exportStudentReportCardText(
                                            activeClass.name,
                                            activeStudentPerf.student.name,
                                            performanceList,
                                            activeStudentPerf.student.id,
                                            subjects,
                                            activeTermId
                                        )
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText("كشف الدرجات", text)
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(context, com.example.ui.utils.uiT("تم نسخ كشف الدرجات للحافظة"), Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "نسخ")
                                    Spacer(modifier = Modifier.width(6.dp))
                                    BiTextA(ar = uiT("نسخ الكشف"), fr = BiFr.of("نسخ الكشف"), fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        val text = viewModel.exportStudentReportCardText(
                                            activeClass.name,
                                            activeStudentPerf.student.name,
                                            performanceList,
                                            activeStudentPerf.student.id,
                                            subjects,
                                            activeTermId
                                        )
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, text)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "مشاركة الكشف"))
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "مشاركة")
                                    Spacer(modifier = Modifier.width(6.dp))
                                    BiTextA(ar = uiT("مشاركة الكشف"), fr = BiFr.of("مشاركة الكشف"), fontWeight = FontWeight.Bold)
                                }
                            }
                }
            } else {
                // -- Option 1: GENERAL CLASS LEDGER --
                // Share Ledger buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val text = viewModel.exportClassLedgerText(activeClass.name, performanceList, subjects, activeTermId)
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                            context.startActivity(Intent.createChooser(intent, "سحب كشف النتائج التفصيلية"))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_class_ledger_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "مشاركة")
                        Spacer(modifier = Modifier.width(6.dp))
                        BiText(ar = uiT("مشاركة كشف تفصيلي"), fr = BiFr.of("مشاركة كشف تفصيلي"), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            // Let's generate a clean CSV formatted spreadsheet of Class Marks!
                            val csvBuilder = java.lang.StringBuilder()
                            csvBuilder.append("اسم الطالب,المعدل العام,الرتبة في الصف")
                            subjects.forEach { csvBuilder.append(",").append(it.name) }
                            csvBuilder.append("\n")

                            performanceList.sortedWith(
                                compareBy<StudentPerformance> { if (it.rank == 0) Int.MAX_VALUE else it.rank }
                                    .thenBy { it.student.name }
                            ).forEach { perf ->
                                csvBuilder.append(perf.student.name).append(",")
                                csvBuilder.append(String.format(Locale.US, "%.2f", perf.averageScore)).append(",")
                                csvBuilder.append(if (perf.rank > 0) perf.rank.toString() else "-")
                                subjects.forEach { sub ->
                                    val mark = perf.gradesMap[sub.id]
                                    csvBuilder.append(",").append(mark?.let { String.format(Locale.US, "%.1f", it) } ?: "-")
                                }
                                csvBuilder.append("\n")
                            }

                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/comma-separated-values"
                                putExtra(Intent.EXTRA_TEXT, csvBuilder.toString())
                            }
                            context.startActivity(Intent.createChooser(intent, "تصدير كجدول Excel / CSV"))
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Assignment, contentDescription = "CSV Excel")
                        Spacer(modifier = Modifier.width(6.dp))
                        BiText(ar = uiT("مشاركة كملف CSV"), fr = BiFr.of("مشاركة كملف CSV"), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable Ledger List
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Text(
                            text = uiTf("لائحة النتائج والترتيب للطلاب ({0})", performanceList.size),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (performanceList.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "لا توجد علامات مسجلة للطلاب",
                                description = "رتب المعلم للقسم فارغ. ارجع لرصد النقاط لتنقيط المواد الدراسية ومتابعة المعدل."
                            )
                        }
                    } else {
                        // Sort by rank ascending (first student of the class displayed on top, unranked at the bottom)
                        val sortedLedgerList = performanceList.sortedWith(
                            compareBy<StudentPerformance> { if (it.rank == 0) Int.MAX_VALUE else it.rank }
                                .thenBy { it.student.name }
                        )
                        items(sortedLedgerList) { perf ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(1.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        // Rank visual indicator badge
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    color = when (perf.rank) {
                                                        1 -> Color(0xFFFFD700) // Gold
                                                        2 -> Color(0xFFC0C0C0) // Silver
                                                        3 -> Color(0xFFCD7F32) // Bronze
                                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (perf.rank > 0) "${perf.rank}" else "-",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = if (perf.rank in 1..3) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column {
                                            Text(
                                                text = perf.student.name,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            // Quick small breakdown of grades in row style
                                            val briefGrades = subjects.mapNotNull { sub ->
                                                val m = perf.gradesMap[sub.id]
                                                if (m != null) "${sub.name}: ${HtmlReportHelper.formatCleanNumber(m)}" else null
                                            }.joinToString(" | ")

                                            if (briefGrades.isNotBlank()) {
                                                Text(
                                                    text = briefGrades,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            } else {
                                                Text(
                                                    text = uiT("لا توجد درجات مسجلة بعد"),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.outline
                                                )
                                            }
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        val totalMaxPoints = subjects.filter { it.id !in perf.justifiedSubjectIds }.sumOf { it.maxPoints }
                                        val totalAchievedPoints = perf.gradesMap.values.sum()
                                        BiText(ar = uiTf("المجموع: {0} / {1}", HtmlReportHelper.formatCleanNumber(totalAchievedPoints), totalMaxPoints), fr = BiFr.f("المجموع: {0} / {1}", HtmlReportHelper.formatCleanNumber(totalAchievedPoints), totalMaxPoints), fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        BiText(ar = uiTf("المعدل: {0}", if (perf.termFullyAbsent) "-" else HtmlReportHelper.formatCleanNumber(perf.averageScore)), fr = BiFr.f("المعدل: {0}", if (perf.termFullyAbsent) "-" else HtmlReportHelper.formatCleanNumber(perf.averageScore)), fontWeight = FontWeight.Black, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // DIALOG: CHOOSE CLASS SECTION
    if (showClassSelectionDialog) {
        DialogSelection(
            title = "انتقاء القسم الدراسي",
            items = classSections,
            itemName = { it.name },
            onItemSelected = {
                viewModel.selectClassWithLockCheck(it.id)
                viewModel.selectStudent(null) // reset student card selection when class changes
                showClassSelectionDialog = false
            },
            onDismiss = { showClassSelectionDialog = false }
        )
    }

    // DIALOG: CHOOSE INDIVIDUAL STUDENT FOR REPORT CARD
    if (showStudentSelectionDialog) {
        DialogSelection(
            title = "انتقاء الطالب",
            items = classStudents,
            itemName = { it.name },
            onItemSelected = {
                viewModel.selectStudent(it.id)
                showStudentSelectionDialog = false
            },
            onDismiss = { showStudentSelectionDialog = false }
        )
    }
}
*/

// --- TAB 3: SUBJECTS MANAGEMENT SETUP ---
@Composable
fun SubjectsTab(
    viewModel: TeacherViewModel,
    subjects: List<Subject>,
    bypassLogin: Boolean = false,
    initialTab: Int = 2,
    targetEmail: String? = null,
    targetClassId: Long? = null,
    onClose: (() -> Unit)? = null
) {
    var isLoggedIn by remember { mutableStateOf(bypassLogin) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf(false) }

    if (!isLoggedIn) {
        // LOGIN FORM FOR THE CLASS MANAGER SECTION
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (onClose != null) {
                OutlinedButton(
                    onClick = onClose,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BentoPrimary),
                    border = BorderStroke(1.dp, BentoPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    BiText(ar = uiT("العودة إلى بوابة تسجيل المعلمين 🏫"), fr = BiFr.of("العودة إلى بوابة تسجيل المعلمين 🏫"), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BentoGrayOutline, RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(BentoSecondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = BentoSecondary,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Text(
                        text = uiT("مدير الأقسام"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = BentoPrimary
                    )

                    Text(
                        text = uiT("هذه الصفحة محمية وخاصة بمدير الأقسام فقط. الرجاء إدخال اسم المستخدم وكلمة السر."),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = BentoPrimaryDesc
                    )

                    OutlinedTextField(
                        value = username,
                        onValueChange = { 
                            username = it
                            loginError = false
                        },
                        label = { BiTextA(ar = uiT("اسم المستخدم"), fr = BiFr.of("اسم المستخدم")) },
                        placeholder = { Text("") },
                        modifier = Modifier.fillMaxWidth().testTag("admin_login_username"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = BentoPrimary)
                        }
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { 
                            password = it
                            loginError = false
                        },
                        label = { BiTextA(ar = uiT("كلمة السر"), fr = BiFr.of("كلمة السر")) },
                        modifier = Modifier.fillMaxWidth().testTag("admin_login_password"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = BentoPrimary)
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = BentoPrimary
                                )
                            }
                        }
                    )

                    if (loginError) {
                        Text(
                            text = uiT("اسم المستخدم أو كلمة السر غير صحيحة!"),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Red,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = {
                            val currentEmailForLogin = viewModel.currentUser.value?.email?.trim()?.lowercase() ?: ""
                            if (currentEmailForLogin == "elyedalimoctar@gmail.com") {
                                isLoggedIn = true
                                loginError = false
                            } else {
                                loginError = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_login_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BentoPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        BiTextA(ar = uiT("تسجيل الدخول الآمن"), fr = BiFr.of("تسجيل الدخول الآمن"), fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    } else {
        // ADMIN DASHBOARD
        val pendingPayCount = viewModel.pendingPayRequests.collectAsState().value.size
        var adminTab by remember { mutableStateOf(2).also { AdminNav.openPayTab = false } } // 2: الإحصائيات, 4: إظهار الفصل الأخير, 5: التصحيح, 6: طلبات التفعيل

        var adminClassToDeleteFor9999 by remember { mutableStateOf<com.example.data.models.ClassSection?>(null) }
        var adminConfirmDeleteClassCode by remember { mutableStateOf("") }

        val context = LocalContext.current
        val scope = rememberCoroutineScope()

        val sharedPrefs = remember(context) { context.getSharedPreferences("teacher_settings_prefs", android.content.Context.MODE_PRIVATE) }
        var subjectName by remember { mutableStateOf("") }
        var selectedLevel by remember { mutableStateOf(sharedPrefs.getInt("last_subject_level", 1)) }
        var maxPoints by remember { mutableStateOf("20") }
        var editingSubjectId by remember { mutableStateOf<Long?>(null) }
        var filterLevelTab by remember { mutableStateOf(sharedPrefs.getInt("last_filter_level", 1)) }

        val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
        val allClasses by viewModel.allClassesForStats.collectAsState()

        LaunchedEffect(isLoggedIn) {
            if (isLoggedIn) {
                viewModel.loadStatsData()
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiT("صفحة مدير الأقسام 🛠️"),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = BentoPrimary
                        )
                        Text(
                            text = uiT("إضافة وتعديل كل مواد الأقسام ومجموع نقاطها."),
                            style = MaterialTheme.typography.bodySmall,
                            color = BentoPrimaryDesc
                        )
                    }
                    Button(
                        onClick = { 
                            isLoggedIn = false
                            username = ""
                            password = ""
                            onClose?.invoke()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Red.copy(alpha = 0.1f),
                            contentColor = Color.Red
                        )
                    ) {
                        BiTextA(ar = uiT("خروج"), fr = BiFr.of("خروج"), fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val pendingInfoRequestsCount = viewModel.classInfoRequests.collectAsState().value.size
                        listOf(
                            "تفعيل بالكود 🔑" to 6,
                            "الإحصائيات 📊" to 2,
                            (if (pendingInfoRequestsCount > 0) "طلبات التصحيح ✏️ ($pendingInfoRequestsCount)" else "طلبات التصحيح ✏️") to 5
                        ).forEach { (title, idx) ->
                            val isSel = adminTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSel) BentoPrimary else BentoLightLavender)
                                    .clickable { adminTab = idx },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = title,
                                    color = if (isSel) Color.White else BentoText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            if (adminTab == 2) {
                item {
                    AdminStatsTabContent(viewModel = viewModel)
                }
            }

            if (adminTab == 6) {
                item {
                    AdminActivateByCodeTab(viewModel = viewModel)
                }
            }

            if (adminTab == 5) {
                item {
                    AdminClassInfoRequestsTab(viewModel = viewModel)
                }
            }

            item {
                AppFooter()
            }
        }

        Unit
    }
}

@Composable
fun PersonalClassSubjectsEditor(
    viewModel: TeacherViewModel,
    activeClass: ClassSection,
    onClose: () -> Unit
) {
    val subjects by viewModel.subjects.collectAsState()
    val allCustomizations by viewModel.customizations.collectAsState()
    val allGradesForHide by viewModel.grades.collectAsState()
    val allStudentsForHide by viewModel.students.collectAsState()
    var subjectToHideConfirm by remember { mutableStateOf<Subject?>(null) }
    var subjectToHideCount by remember { mutableStateOf(0) }
    
    val targetLevel = activeClass.level
    val levelSubjects = remember(subjects, allCustomizations, targetLevel, activeClass.id) {
        viewModel.buildClassSubjects(activeClass.id, targetLevel, subjects, allCustomizations)
    }
    val classCusts = remember(allCustomizations, activeClass.id) {
        allCustomizations.filter { it.classId == activeClass.id }.associateBy { it.subjectId }
    }
    val hiddenSubjects = remember(subjects, allCustomizations, targetLevel, activeClass.id) {
        val hiddenIds = allCustomizations.filter { it.classId == activeClass.id && it.isHidden }.map { it.subjectId }.toSet()
        subjects.filter { it.level == targetLevel && (it.classId == 0L || it.classId == activeClass.id) && it.id in hiddenIds }
    }
    
    var showEditDialog by remember { mutableStateOf<Subject?>(null) }
    var editName by remember { mutableStateOf("") }
    var editMaxPoints by remember { mutableStateOf("20") }
    var subjectToDeleteFor9999 by remember { mutableStateOf<Subject?>(null) }
    var confirmDeleteSubjectCode by remember { mutableStateOf("") }
    var resetSubject by remember { mutableStateOf<Subject?>(null) }
    var resetOldPoints by remember { mutableStateOf(0) }
    var resetNewPoints by remember { mutableStateOf(0) }
    var resetAffectedCount by remember { mutableStateOf(0) }
    var rescaleSubject by remember { mutableStateOf<Subject?>(null) }
    var rescaleNewName by remember { mutableStateOf("") }
    var rescaleOldPoints by remember { mutableStateOf(0) }
    var rescaleNewPoints by remember { mutableStateOf(0) }
    var rescaleAffectedCount by remember { mutableStateOf(0) }
    
    var showAddSubjectDialog by remember { mutableStateOf(false) }
    var newSubjectName by remember { mutableStateOf("") }
    var newSubjectMaxPoints by remember { mutableStateOf("20") }
    
    val context = LocalContext.current
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = BentoPrimary.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiTf("تعديل مواد القسم: {0} 📚", activeClass.getFormattedName()),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = BentoPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiT("يمكنك تعديل أسماء المواد والدرجات القصوى لقسمك بشكل شخصي لتظهر في الكشوف والتقارير."),
                        style = MaterialTheme.typography.bodySmall,
                        color = BentoPrimaryDesc
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .background(BentoPrimary.copy(alpha = 0.1f), CircleShape)
                        .size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "إغلاق",
                        tint = BentoPrimary
                    )
                }
            }
        }
        
        Button(
            onClick = {
                newSubjectName = ""
                newSubjectMaxPoints = "20"
                showAddSubjectDialog = true
            },
            colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            BiTextA(ar = uiT("إضافة مادة جديدة لهذا القسم فقط ➕"), fr = BiFr.of("إضافة مادة جديدة لهذا القسم فقط ➕"), fontWeight = FontWeight.Bold, color = Color.White)
        }
        
        if (levelSubjects.isEmpty()) {
            EmptyStateCard(
                title = "لا توجد مواد مضافة لهذا المستوى",
                description = "يمكنك إضافة مواد مخصصة للقسم بالنقر على الزر أعلاه."
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(levelSubjects) { subject ->
                    val cust = classCusts[subject.id]
                    val currentName = cust?.name ?: subject.name
                    val currentMaxPoints = cust?.maxPoints ?: subject.maxPoints
                    val isCustomized = cust != null
                    val isPersonalCustomSubject = subject.classId != 0L
                    
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = if (isPersonalCustomSubject) BentoSecondary.copy(alpha = 0.5f) 
                                        else if (isCustomized) BentoPrimary.copy(alpha = 0.3f) 
                                        else BentoGrayOutline,
                                shape = RoundedCornerShape(20.dp)
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isPersonalCustomSubject) BentoSecondaryContainer.copy(alpha = 0.3f)
                                             else if (isCustomized) BentoPrimary.copy(alpha = 0.05f) 
                                             else Color.White
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = currentName,
                                        fontWeight = FontWeight.ExtraBold,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = BentoPrimary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    if (isPersonalCustomSubject) {
                                        Box(
                                            modifier = Modifier
                                                .background(BentoSecondary, RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = uiT("مادة مخصصة جديدة"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    } else if (isCustomized) {
                                        Box(
                                            modifier = Modifier
                                                .background(BentoPrimary, RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = uiT("تم تعديلها"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = uiTf("الدرجة القصوى: {0}", currentMaxPoints),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BentoPrimaryDesc
                                )
                            }
                            
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isPersonalCustomSubject) {
                                    IconButton(
                                        onClick = {
                                            subjectToDeleteFor9999 = subject
                                            showEditDialog = null
                                        },
                                        modifier = Modifier
                                            .background(Color.Red.copy(alpha = 0.1f), CircleShape)
                                            .size(38.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "حذف المادة",
                                            tint = Color.Red
                                        )
                                    }
                                } else {
                                    if (isCustomized) {
                                        IconButton(
                                            onClick = {
                                                val custNow = allCustomizations.find { it.classId == activeClass.id && it.subjectId == subject.id }
                                                val oldPtsNow = custNow?.maxPoints ?: subject.maxPoints
                                                val newPtsNow = subject.maxPoints
                                                val classStudentIdsNow = allStudentsForHide.filter { it.classId == activeClass.id }.map { it.id }.toSet()
                                                val affectedNow = allGradesForHide.count { it.subjectId == subject.id && it.studentId in classStudentIdsNow }
                                                if (oldPtsNow != newPtsNow && affectedNow > 0) {
                                                    resetSubject = subject
                                                    resetOldPoints = oldPtsNow
                                                    resetNewPoints = newPtsNow
                                                    resetAffectedCount = affectedNow
                                                } else {
                                                    viewModel.removeSubjectCustomization(activeClass.id, subject.id)
                                                    Toast.makeText(context, com.example.ui.utils.uiT("تمت استعادة الاسم والدرجة الافتراضية بنجاح"), Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            modifier = Modifier
                                                .background(Color.DarkGray.copy(alpha = 0.1f), CircleShape)
                                                .size(38.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = "إلغاء التعديل",
                                                tint = Color.DarkGray
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            val classStudentIds = allStudentsForHide.filter { it.classId == activeClass.id }.map { it.id }.toSet()
                                            val gradesCount = allGradesForHide.count { it.subjectId == subject.id && it.studentId in classStudentIds }
                                            if (gradesCount > 0) {
                                                subjectToHideCount = gradesCount
                                                subjectToHideConfirm = subject
                                            } else {
                                            viewModel.hideSubjectInClass(activeClass.id, subject.id) {
                                                Toast.makeText(context, com.example.ui.utils.uiT("تم إخفاء المادة من هذا القسم"), Toast.LENGTH_SHORT).show()
                                            }
                                            }
                                        },
                                        modifier = Modifier
                                            .background(Color.Red.copy(alpha = 0.1f), CircleShape)
                                            .size(38.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VisibilityOff,
                                            contentDescription = "إخفاء المادة من هذا القسم",
                                            tint = Color.Red
                                        )
                                    }
                                }
                                
                                IconButton(
                                    onClick = {
                                        editName = currentName
                                        editMaxPoints = currentMaxPoints.toString()
                                        showEditDialog = subject
                                    },
                                    modifier = Modifier
                                        .background(BentoPrimary.copy(alpha = 0.1f), CircleShape)
                                        .size(38.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "تعديل المادة",
                                        tint = BentoPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                if (hiddenSubjects.isNotEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.Gray.copy(alpha = 0.08f)),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                BiText(ar = uiTf("مواد مخفية في هذا القسم ({0})", hiddenSubjects.size), fr = BiFr.f("مواد مخفية في هذا القسم ({0})", hiddenSubjects.size), fontWeight = FontWeight.Bold, color = Color.DarkGray, fontSize = 14.sp)
                                hiddenSubjects.forEach { hiddenSub ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = hiddenSub.name, color = Color.Gray, fontSize = 14.sp)
                                        TextButton(onClick = {
                                            viewModel.unhideSubjectInClass(activeClass.id, hiddenSub.id) {
                                                Toast.makeText(context, com.example.ui.utils.uiT("تمت إعادة المادة إلى هذا القسم"), Toast.LENGTH_SHORT).show()
                                            }
                                        }) {
                                            BiTextA(ar = uiT("إرجاع"), fr = BiFr.of("إرجاع"), color = BentoPrimary, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSubjectDialog) {
        AlertDialog(
            onDismissRequest = { showAddSubjectDialog = false },
            title = { BiTextA(ar = uiT("إضافة مادة جديدة لقسمك 📚"), fr = BiFr.of("إضافة مادة جديدة لقسمك 📚"), fontWeight = FontWeight.Bold, color = BentoPrimary) },
            text = {
                Column(modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    OutlinedTextField(
                        value = newSubjectName,
                        onValueChange = { newSubjectName = it },
                        label = { BiTextA(ar = uiT("اسم المادة"), fr = BiFr.of("اسم المادة")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newSubjectMaxPoints,
                        onValueChange = { newSubjectMaxPoints = it },
                        label = { BiTextA(ar = uiT("الدرجة القصوى (مثال: 20)"), fr = BiFr.of("الدرجة القصوى (مثال: 20)")) },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val points = newSubjectMaxPoints.toIntOrNull() ?: 20
                        if (newSubjectName.isNotBlank()) {
                            viewModel.addSubject(
                                name = newSubjectName,
                                level = activeClass.level,
                                maxPoints = points,
                                classId = activeClass.id,
                                onSuccess = {
                                    showAddSubjectDialog = false
                                    Toast.makeText(context, com.example.ui.utils.uiT("تمت إضافة المادة بنجاح"), Toast.LENGTH_SHORT).show()
                                },
                                onFailure = { err ->
                                    showAddSubjectDialog = false
                                    Toast.makeText(context, com.example.ui.utils.uiT("خطأ: $err"), Toast.LENGTH_SHORT).show()
                                }
                            )
                        } else {
                            Toast.makeText(context, com.example.ui.utils.uiT("الرجاء إدخال اسم المادة"), Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                ) {
                    BiTextA(ar = uiT("إضافة وحفظ"), fr = BiFr.of("إضافة وحفظ"), color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddSubjectDialog = false }) {
                    BiTextA(ar = uiT("إلغاء"), fr = BiFr.of("إلغاء"), color = Color.Gray)
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
    
    if (showEditDialog != null) {
        val subject = showEditDialog!!
        val isPersonalCustomSubject = subject.classId != 0L
        
        AlertDialog(
            onDismissRequest = { showEditDialog = null },
            title = { BiTextA(ar = uiT("تعديل معلومات المادة ✏️"), fr = BiFr.of("تعديل معلومات المادة ✏️"), fontWeight = FontWeight.Bold, color = BentoPrimary) },
            text = {
                Column(modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { BiTextA(ar = uiT("اسم المادة"), fr = BiFr.of("اسم المادة")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editMaxPoints,
                        onValueChange = { editMaxPoints = it },
                        label = { BiTextA(ar = uiT("الدرجة القصوى"), fr = BiFr.of("الدرجة القصوى")) },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val points = editMaxPoints.toIntOrNull() ?: 20
                        val oldCustPre = allCustomizations.find { it.classId == activeClass.id && it.subjectId == subject.id }
                        val oldPointsPre = oldCustPre?.maxPoints ?: subject.maxPoints
                        val classStudentIdsPre = allStudentsForHide.filter { it.classId == activeClass.id }.map { it.id }.toSet()
                        val affectedCountPre = allGradesForHide.count { it.subjectId == subject.id && it.studentId in classStudentIdsPre }
                        if (editName.isNotBlank() && points != oldPointsPre && affectedCountPre > 0) {
                            rescaleSubject = subject
                            rescaleNewName = editName
                            rescaleOldPoints = oldPointsPre
                            rescaleNewPoints = points
                            rescaleAffectedCount = affectedCountPre
                            showEditDialog = null
                        } else if (editName.isNotBlank()) {
                            val oldCust = allCustomizations.find { it.classId == activeClass.id && it.subjectId == subject.id }
                            val oldPoints = oldCust?.maxPoints ?: subject.maxPoints
                            if (isPersonalCustomSubject) {
                                viewModel.updateSubject(
                                    id = subject.id,
                                    name = editName,
                                    level = subject.level,
                                    maxPoints = points,
                                    classId = activeClass.id,
                                    onSuccess = {
                                        showEditDialog = null
                                        viewModel.rescaleGradesForSubjectInClass(
                                            classId = activeClass.id,
                                            subjectId = subject.id,
                                            oldMaxPoints = oldPoints,
                                            newMaxPoints = points
                                        ) { changed ->
                                            if (changed > 0) {
                                                Toast.makeText(context, com.example.ui.utils.uiT("تم تعديل المادة وتحويل $changed درجة إلى السلم الجديد"), Toast.LENGTH_LONG).show()
                                            } else {
                                                Toast.makeText(context, com.example.ui.utils.uiT("تم تعديل المادة بنجاح"), Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    onFailure = { err ->
                                        showEditDialog = null
                                        Toast.makeText(context, com.example.ui.utils.uiT("خطأ: $err"), Toast.LENGTH_SHORT).show()
                                    }
                                )
                            } else {
                                viewModel.saveSubjectCustomization(
                                    classId = activeClass.id,
                                    subjectId = subject.id,
                                    name = editName,
                                    maxPoints = points
                                )
                                showEditDialog = null
                                viewModel.rescaleGradesForSubjectInClass(
                                    classId = activeClass.id,
                                    subjectId = subject.id,
                                    oldMaxPoints = oldPoints,
                                    newMaxPoints = points
                                ) { changed ->
                                    if (changed > 0) {
                                        Toast.makeText(context, com.example.ui.utils.uiT("تم تعديل المادة وتحويل $changed درجة إلى السلم الجديد"), Toast.LENGTH_LONG).show()
                                    } else {
                                        Toast.makeText(context, com.example.ui.utils.uiT("تم تعديل المادة بنجاح"), Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        } else {
                            Toast.makeText(context, com.example.ui.utils.uiT("يرجى كتابة اسم المادة"), Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                ) {
                    BiTextA(ar = uiT("حفظ التعديلات"), fr = BiFr.of("حفظ التعديلات"), color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = null }) {
                    BiTextA(ar = uiT("إلغاء"), fr = BiFr.of("إلغاء"), color = Color.Gray)
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    if (rescaleSubject != null) {
        val rSubject = rescaleSubject!!
        val rIsPersonal = rSubject.classId != 0L
        AlertDialog(
            onDismissRequest = { rescaleSubject = null },
            title = { BiTextA(ar = uiT("تنبيه: ستتحوّل الدرجات ⚠️"), fr = BiFr.of("تنبيه: ستتحوّل الدرجات ⚠️"), fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BiTextA(ar = uiTf("غيّرت الدرجة القصوى لمادة ({0}) من {1} إلى {2}.", rSubject.name, rescaleOldPoints, rescaleNewPoints), fr = BiFr.f("غيّرت الدرجة القصوى لمادة ({0}) من {1} إلى {2}.", rSubject.name, rescaleOldPoints, rescaleNewPoints))
                    BiTextA(ar = uiTf("سيؤدي هذا إلى تحويل {0} درجة مرصودة لتلاميذ هذا القسم إلى السلم الجديد.", rescaleAffectedCount), fr = BiFr.f("سيؤدي هذا إلى تحويل {0} درجة مرصودة لتلاميذ هذا القسم إلى السلم الجديد.", rescaleAffectedCount))
                    BiTextA(ar = uiTf("يمكنك الرجوع لاحقاً بإعادة الدرجة القصوى إلى {0}، فتعود الدرجات كما كانت.", rescaleOldPoints), fr = BiFr.f("يمكنك الرجوع لاحقاً بإعادة الدرجة القصوى إلى {0}، فتعود الدرجات كما كانت.", rescaleOldPoints))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val rName = rescaleNewName
                        val rNew = rescaleNewPoints
                        val rOld = rescaleOldPoints
                        rescaleSubject = null
                        if (rIsPersonal) {
                            viewModel.updateSubject(
                                id = rSubject.id,
                                name = rName,
                                level = rSubject.level,
                                maxPoints = rNew,
                                classId = activeClass.id,
                                onSuccess = {
                                    viewModel.rescaleGradesForSubjectInClass(
                                        classId = activeClass.id,
                                        subjectId = rSubject.id,
                                        oldMaxPoints = rOld,
                                        newMaxPoints = rNew
                                    ) { changed ->
                                        Toast.makeText(context, com.example.ui.utils.uiT("تم تعديل المادة وتحويل $changed درجة إلى السلم الجديد"), Toast.LENGTH_LONG).show()
                                    }
                                },
                                onFailure = { err ->
                                    Toast.makeText(context, com.example.ui.utils.uiT("خطأ: $err"), Toast.LENGTH_SHORT).show()
                                }
                            )
                        } else {
                            viewModel.saveSubjectCustomization(
                                classId = activeClass.id,
                                subjectId = rSubject.id,
                                name = rName,
                                maxPoints = rNew
                            )
                            viewModel.rescaleGradesForSubjectInClass(
                                classId = activeClass.id,
                                subjectId = rSubject.id,
                                oldMaxPoints = rOld,
                                newMaxPoints = rNew
                            ) { changed ->
                                Toast.makeText(context, com.example.ui.utils.uiT("تم تعديل المادة وتحويل $changed درجة إلى السلم الجديد"), Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                ) {
                    BiTextA(ar = uiT("متابعة التحويل"), fr = BiFr.of("متابعة التحويل"), color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { rescaleSubject = null }) {
                    BiTextA(ar = uiT("إلغاء"), fr = BiFr.of("إلغاء"), color = Color.Gray)
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    if (resetSubject != null) {
        val resSubject = resetSubject!!
        AlertDialog(
            onDismissRequest = { resetSubject = null },
            title = { BiTextA(ar = uiT("تنبيه: ستتحوّل الدرجات ⚠️"), fr = BiFr.of("تنبيه: ستتحوّل الدرجات ⚠️"), fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BiTextA(ar = uiTf("ستعود مادة ({0}) إلى اسمها ودرجتها الافتراضية، فتتغير الدرجة القصوى من {1} إلى {2}.", resSubject.name, resetOldPoints, resetNewPoints), fr = BiFr.f("ستعود مادة ({0}) إلى اسمها ودرجتها الافتراضية، فتتغير الدرجة القصوى من {1} إلى {2}.", resSubject.name, resetOldPoints, resetNewPoints))
                    BiTextA(ar = uiTf("وسيتم تحويل {0} درجة مرصودة لتلاميذ هذا القسم إلى السلم الجديد حتى تبقى النتائج صحيحة.", resetAffectedCount), fr = BiFr.f("وسيتم تحويل {0} درجة مرصودة لتلاميذ هذا القسم إلى السلم الجديد حتى تبقى النتائج صحيحة.", resetAffectedCount))
                    BiTextA(ar = uiTf("يمكنك الرجوع لاحقاً بتعديل المادة وإعادة الدرجة القصوى إلى {0}.", resetOldPoints), fr = BiFr.f("يمكنك الرجوع لاحقاً بتعديل المادة وإعادة الدرجة القصوى إلى {0}.", resetOldPoints))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val rOld = resetOldPoints
                        val rNew = resetNewPoints
                        val rId = resSubject.id
                        resetSubject = null
                        viewModel.removeSubjectCustomization(activeClass.id, rId)
                        viewModel.rescaleGradesForSubjectInClass(
                            classId = activeClass.id,
                            subjectId = rId,
                            oldMaxPoints = rOld,
                            newMaxPoints = rNew
                        ) { changed ->
                            Toast.makeText(context, com.example.ui.utils.uiT("تمت الاستعادة وتحويل $changed درجة إلى السلم الجديد"), Toast.LENGTH_LONG).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                ) {
                    BiTextA(ar = uiT("متابعة الاستعادة"), fr = BiFr.of("متابعة الاستعادة"), color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { resetSubject = null }) {
                    BiTextA(ar = uiT("إلغاء"), fr = BiFr.of("إلغاء"), color = Color.Gray)
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    if (subjectToDeleteFor9999 != null) {
        val subject = subjectToDeleteFor9999!!
        AlertDialog(
            onDismissRequest = { 
                subjectToDeleteFor9999 = null
                confirmDeleteSubjectCode = ""
            },
            title = { BiTextA(ar = uiT("تأكيد حذف المادة ⚠️"), fr = BiFr.of("تأكيد حذف المادة ⚠️"), fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BiTextA(ar = uiTf("هل أنت متأكد من حذف المادة ({0}) نهائياً؟ سيؤدي هذا الإجراء إلى حذف كافة الدرجات المسجلة للتلاميذ في هذه المادة بشكل كامل ونهائي ولا يمكن استرجاعها!", subject.name), fr = BiFr.f("هل أنت متأكد من حذف المادة ({0}) نهائياً؟ سيؤدي هذا الإجراء إلى حذف كافة الدرجات المسجلة للتلاميذ في هذه المادة بشكل كامل ونهائي ولا يمكن استرجاعها!", subject.name))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiT("ادخل الرقم 9999 لحذف المادة في الخانة أدناه:"),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFD32F2F)
                    )
                    OutlinedTextField(
                        value = confirmDeleteSubjectCode,
                        onValueChange = { confirmDeleteSubjectCode = it },
                        placeholder = { BiTextA(ar = uiT("أدخل 9999 هنا"), fr = BiFr.of("أدخل 9999 هنا")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                        )
                    )
                }
            },
            confirmButton = {
                if (confirmDeleteSubjectCode == "9999") {
                    TextButton(
                        onClick = {
                            viewModel.deleteSubject(
                                id = subject.id,
                                onSuccess = {
                                    Toast.makeText(context, com.example.ui.utils.uiT("تم حذف المادة بنجاح"), Toast.LENGTH_SHORT).show()
                                },
                                onFailure = { err ->
                                    Toast.makeText(context, com.example.ui.utils.uiT("خطأ: $err"), Toast.LENGTH_SHORT).show()
                                }
                            )
                            subjectToDeleteFor9999 = null
                            confirmDeleteSubjectCode = ""
                        }
                    ) {
                        BiTextA(ar = uiT("نعم، احذف المادة"), fr = BiFr.of("نعم، احذف المادة"), color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        subjectToDeleteFor9999 = null
                        confirmDeleteSubjectCode = ""
                    }
                ) {
                    BiTextA(ar = uiT("إلغاء"), fr = BiFr.of("إلغاء"))
                }
            }
        )
    }

    subjectToHideConfirm?.let { sub ->
        AlertDialog(
            onDismissRequest = { subjectToHideConfirm = null },
            title = { BiTextA(ar = uiT("إخفاء المادة من هذا القسم"), fr = BiFr.of("إخفاء المادة من هذا القسم"), fontWeight = FontWeight.Bold) },
            text = {
                BiTextA(ar = uiTf("هذه المادة فيها {0} درجة مسجلة في هذا القسم. الإخفاء لا يحذف الدرجات، وتعود كما هي إذا أرجعت المادة.", subjectToHideCount), fr = BiFr.f("هذه المادة فيها {0} درجة مسجلة في هذا القسم. الإخفاء لا يحذف الدرجات، وتعود كما هي إذا أرجعت المادة.", subjectToHideCount))
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.hideSubjectInClass(activeClass.id, sub.id) {
                        Toast.makeText(context, com.example.ui.utils.uiT("تم إخفاء المادة من هذا القسم"), Toast.LENGTH_SHORT).show()
                    }
                    subjectToHideConfirm = null
                }) {
                    BiTextA(ar = uiT("إخفاء"), fr = BiFr.of("إخفاء"), color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { subjectToHideConfirm = null }) {
                    BiTextA(ar = uiT("إلغاء"), fr = BiFr.of("إلغاء"))
                }
            }
        )
    }
}

// --- COMMON VISUAL COMPONENTS ---

@Composable
fun EmptyStateCard(title: String, description: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

// Dialog-based item picking selection interface (greatly superior to dropdown menus on compact mobile screens)
@Composable
fun <T> DialogSelection(
    title: String,
    items: List<T>,
    itemName: (T) -> String,
    onItemSelected: (T) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredItems = items.filter { itemName(it).contains(searchQuery, ignoreCase = true) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 450.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "إغلاق")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Optional Search field if list is somewhat large (e.g. > 5 items)
                if (items.size > 5) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { BiTextA(ar = uiT("بحث..."), fr = BiFr.of("بحث...")) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // List
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (filteredItems.isEmpty()) {
                        item {
                            Text(
                                text = uiT("لا توجد نتائج مطابقة."),
                                color = MaterialTheme.colorScheme.outline,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        items(filteredItems) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onItemSelected(item) }
                                    .padding(vertical = 12.dp, horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = itemName(item),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (item is ClassSection) {
                                        val paidTerms = item.getPaidTerms()
                                        val isAnyPaid = paidTerms.isNotEmpty()
                                        val badgeText = if (isAnyPaid) com.example.ui.utils.uiT("مدفوع") + " (" + paidTerms.joinToString(if (BiFr.enabled) ", " else "، ") { it.toString() } + ")" else com.example.ui.utils.uiT("غير مدفوع")
                                        val badgeColor = if (isAnyPaid) Color(0xFF2E7D32) else Color(0xFF616161)
                                        val badgeBg = if (isAnyPaid) Color(0xFFE8F5E9) else Color(0xFFF5F5F5)
                                        Box(
                                            modifier = Modifier
                                                .background(badgeBg, RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = badgeText,
                                                color = badgeColor,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReportExportActionCard(
    title: String,
    description: String,
    containerColor: Color,
    onPrintClick: suspend () -> Unit,
    onShareClick: suspend () -> Unit,
    viewModel: TeacherViewModel,
    printButtonText: String = "📥 سحب ومشاركة كملف PDF",
    shareButtonText: String = "💚 مشاركة كملف PDF بالواتساب",
    printMessage: String = "جاري سحب وتصدير ملف الـ PDF للمشاركة...",
    shareMessage: String = "جاري سحب وتصدير ملف الـ PDF للمشاركة...",
    showPrintButton: Boolean = true
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Title
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Prominent Action Buttons in a vertical stack to prevent text clipping and maximize clarity
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (showPrintButton) {
                    Button(
                        onClick = {
                            viewModel.runWithLoading(printMessage) {
                                onShareClick() // Trigger PDF sharing instead of system print
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(14.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(printButtonText, fontWeight = FontWeight.Black, fontSize = 14.sp, color = Color.White)
                        }
                    }
                }

                Button(
                    onClick = {
                        viewModel.runWithLoading(shareMessage) {
                            onShareClick()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)), // Beautiful rich WhatsApp Green
                    shape = RoundedCornerShape(14.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(shareButtonText, fontWeight = FontWeight.Black, fontSize = 14.sp, color = Color.White)
                    }
                }
            }

            // Helper Description at the bottom - removed as requested to avoid overlapping text
        }
    }
}

@Composable
fun EnhancedReportsTab(
    viewModel: TeacherViewModel,
    classSections: List<ClassSection>,
    subjects: List<Subject>,
    students: List<Student>
) {
    val selectedClassId by viewModel.selectedClassId.collectAsState()
    val activeClass = classSections.find { it.id == selectedClassId }
    val classStudents = remember(students, selectedClassId) { students.filter { it.classId == selectedClassId }.sortedBy { it.id } }

    val performanceList by viewModel.currentClassPerformance.collectAsState()
    val activeTermId by viewModel.selectedTermId.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val isFinalTermOnlyFeatureEnabled by viewModel.isFinalTermOnlyFeatureEnabled.collectAsState()
    val allGrades by viewModel.grades.collectAsState()
    val manualTermAverages by viewModel.manualTermAverages.collectAsState()

    val isOutOfTen by viewModel.isOutOfTen.collectAsState()
    // قسم مُستلَم من معلم (واجهة المدير): لا تُعدَّل مواده ولا سلمه ولا صيغته، فقط القرار والملاحظات
    val isRcvClass = viewModel.isReceivedClass(selectedClassId)

    val failBound by viewModel.failBound.collectAsState()
    val passBound by viewModel.passBound.collectAsState()
    val acceptableBound by viewModel.acceptableBound.collectAsState()
    val goodBound by viewModel.goodBound.collectAsState()
    val veryGoodBound by viewModel.veryGoodBound.collectAsState()
    val useFinalExamFormula by viewModel.useFinalExamFormula.collectAsState()
    val failNoteExam1and2 by viewModel.failNoteExam1and2.collectAsState()

    val failBoundT1 by viewModel.failBoundT1.collectAsState()
    val passBoundT1 by viewModel.passBoundT1.collectAsState()
    val acceptableBoundT1 by viewModel.acceptableBoundT1.collectAsState()
    val goodBoundT1 by viewModel.goodBoundT1.collectAsState()
    val veryGoodBoundT1 by viewModel.veryGoodBoundT1.collectAsState()

    val failBoundT2 by viewModel.failBoundT2.collectAsState()
    val passBoundT2 by viewModel.passBoundT2.collectAsState()
    val acceptableBoundT2 by viewModel.acceptableBoundT2.collectAsState()
    val goodBoundT2 by viewModel.goodBoundT2.collectAsState()
    val veryGoodBoundT2 by viewModel.veryGoodBoundT2.collectAsState()

    val failBoundT3 by viewModel.failBoundT3.collectAsState()
    val passBoundT3 by viewModel.passBoundT3.collectAsState()
    val acceptableBoundT3 by viewModel.acceptableBoundT3.collectAsState()
    val goodBoundT3 by viewModel.goodBoundT3.collectAsState()
    val veryGoodBoundT3 by viewModel.veryGoodBoundT3.collectAsState()

    var showSettingsDialog by remember { mutableStateOf(false) }
    var showReportsGuide by remember { mutableStateOf(false) }
    if (showReportsGuide) UserGuideDialog(onDismiss = { showReportsGuide = false }, section = "reports")
    var showPrintDesignDialog by remember { mutableStateOf(false) }
    var settingsTermId by remember { mutableStateOf(if (activeTermId in 1..3) activeTermId else 3) }

    var reportMode by remember { mutableStateOf(-1) } // -1: لا شيء مختار بعد
    var individualVariant by remember { mutableStateOf(0) }
    var selectedReportTermId by remember { mutableStateOf<Int?>(null) }
    val selectedStudentId by viewModel.selectedStudentId.collectAsState()
    val activeStudentPerf = performanceList.find { it.student.id == selectedStudentId }
    val failBoundValue = remember(activeClass, isOutOfTen) {
        if (activeClass != null) {
            viewModel.getDecisionBoundForClass(activeClass.id, activeClass.level)
        } else {
            10.0
        }
    }

    var showClassSelectionDialog by remember { mutableStateOf(false) }
    var showStudentSelectionDialog by remember { mutableStateOf(false) }

    val allCustomizations by viewModel.customizations.collectAsState()

    val targetLevel = activeClass?.level ?: 1
    val resolvedSubjects = remember(subjects, allCustomizations, targetLevel, selectedClassId) {
        viewModel.buildClassSubjects(selectedClassId ?: 0L, targetLevel, subjects, allCustomizations)
            .sortedByOfficialOrder()
    }

    val missingGradesList = remember(performanceList, resolvedSubjects) {
        val missing = mutableListOf<Pair<Student, Subject>>()
        performanceList.forEach { perf ->
            resolvedSubjects.forEach { sub ->
                if (!perf.gradesMap.containsKey(sub.id) && sub.id !in perf.justifiedSubjectIds) {
                    missing.add(Pair(perf.student, sub))
                }
            }
        }
        missing
    }

    LaunchedEffect(activeTermId) {
        val validModes = when (activeTermId) {
            1 -> listOf(0, 1, 5)
            2 -> listOf(0, 1, 5)
            4 -> listOf(0, 1, 5, 6, 7)
            else -> listOf(0, 6, 7, 8)
        }
        if (reportMode !in validModes && reportMode !in listOf(2, 3, 4, 9)) {
            reportMode = if (activeTermId == 3) 7 else 1
        }
    }

    val context = LocalContext.current

    var showSubjectsManagerInsideSettings by remember { mutableStateOf(false) }
    var showStampSettingsDialog by remember { mutableStateOf(false) }
    var showSubjectsNotice by remember { mutableStateOf(false) }

    if (showSubjectsNotice) {
        AlertDialog(
            onDismissRequest = { showSubjectsNotice = false },
            title = { BiTextA(ar = uiT("تنبيه"), fr = BiFr.of("تنبيه"), fontWeight = FontWeight.ExtraBold) },
            text = { BiTextA(ar = uiT("ℹ️ تنبيه: هذه الإعدادات خاصة فقط بمن يعمل بنظام نتائج مختلف عن النظام الرسمي للوزارة. إذا كنت تعتمد النظام الرسمي فلا تغيّر شيئاً هنا."), fr = BiFr.of("ℹ️ تنبيه: هذه الإعدادات خاصة فقط بمن يعمل بنظام نتائج مختلف عن النظام الرسمي للوزارة. إذا كنت تعتمد النظام الرسمي فلا تغيّر شيئاً هنا.")) },
            confirmButton = {
                Button(onClick = {
                    showSubjectsNotice = false
                    showSettingsDialog = false
                    showSubjectsManagerInsideSettings = true
                }) { BiTextA(ar = uiT("متابعة"), fr = BiFr.of("متابعة")) }
            },
            dismissButton = {
                TextButton(onClick = { showSubjectsNotice = false }) { BiTextA(ar = uiT("إلغاء"), fr = BiFr.of("إلغاء")) }
            }
        )
    }

    if (showSubjectsManagerInsideSettings) {
        if (activeClass != null) {
            PersonalClassSubjectsEditor(
                viewModel = viewModel,
                activeClass = activeClass,
                onClose = { showSubjectsManagerInsideSettings = false }
            )
        } else {
            SubjectsTab(
                viewModel = viewModel,
                subjects = subjects,
                bypassLogin = true,
                initialTab = 1,
                onClose = { showSubjectsManagerInsideSettings = false }
            )
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = AppLocalization.tr("reports_title", "استخراج التقارير وسحب الكشوف 📊", appLanguage),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = AppLocalization.tr("reports_subtle_desc", "شاهد كشوف درجات الطلاب مع احتساب المعدل والرتبة، أو اسحب اللائحة التفصيلية للقسم للفصل المحدد.", appLanguage),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { showSettingsDialog = true },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = AppLocalization.tr("settings_and_remarks", "الإعدادات والملاحظات", appLanguage),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(
                    onClick = { showStampSettingsDialog = true },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFEBF2FF))
                        .border(1.5.dp, Color(0xFF153E90), RoundedCornerShape(10.dp))
                ) {
                    PaperStampSettingsIcon(
                        modifier = Modifier.size(26.dp),
                        tint = Color(0xFF153E90)
                    )
                }
                IconButton(
                    onClick = { showPrintDesignDialog = true },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF3EFFF))
                        .border(1.dp, Color(0xFF534AB7), RoundedCornerShape(10.dp))
                ) {
                    Text("🎨", fontSize = 20.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (showPrintDesignDialog) {
            PrintDesignDialog(onDismiss = { showPrintDesignDialog = false }, schoolName = activeClass?.schoolName ?: "")
        }

        // Settings Dialog implementation
        if (showSettingsDialog) {
            Dialog(
                onDismissRequest = { showSettingsDialog = false }
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.9f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp)
                    ) {
                        // Header with back arrow
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { showSettingsDialog = false }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "رجوع",
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = uiT("إعدادات القسم والملاحظات"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(bottom = 16.dp))

                        val settingsScroll = rememberScrollState()
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScrollbar(settingsScroll)
                                .verticalScroll(settingsScroll),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // --- Quick Subjects Editor ---
                            if (!isRcvClass) Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showSubjectsNotice = true
                                    },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = uiT("تعديل مواد القسم 📚"),
                                            fontWeight = FontWeight.ExtraBold,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = uiT("إضافة، تعديل أو حذف المواد والدرجات القصوى ومعاملاتها مباشرة للأقسام."),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.ArrowBack,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            // Toggle: هل تريد الدرجات من 10؟
                            if (!isRcvClass) Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = uiT("هل تريد الدرجات من 10؟"),
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = uiT("عند تفعيل هذا الخيار، سيتم عرض كشوف النقاط والمعدلات من 10 نقاط بدلاً من 20."),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = isOutOfTen,
                                        onCheckedChange = { viewModel.updateOutOfTen(it) }
                                    )
                                }
                            }

                            // Segmented row for term-specific remarks configuration
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(1 to "الفصل الأول", 2 to "الفصل الثاني", 3 to "الفصل الثالث").forEach { (term, label) ->
                                    val isSelected = settingsTermId == term
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                            .clickable { settingsTermId = term }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            val scaleMax = if (isOutOfTen) 10f else 20f

                            // القيم الفعلية المعتمدة في الكشوف (حدود الفصل التي عدّلها المستخدم، وإلا الافتراضية حسب المستوى)
                            var boundsVersion by remember { mutableStateOf(0) }
                            val bClassId = activeClass?.id ?: 0L
                            val bLevel = activeClass?.level ?: 1
                            val currentFail = remember(boundsVersion, settingsTermId, isOutOfTen, bClassId) { viewModel.getFailBoundForClass(bClassId, bLevel, settingsTermId).toFloat() }
                            val currentPass = remember(boundsVersion, settingsTermId, isOutOfTen, bClassId) { viewModel.getPassBoundForClass(bClassId, settingsTermId).toFloat() }
                            val currentAcceptable = remember(boundsVersion, settingsTermId, isOutOfTen, bClassId) { viewModel.getAcceptableBoundForClass(bClassId, settingsTermId).toFloat() }
                            val currentGood = remember(boundsVersion, settingsTermId, isOutOfTen, bClassId) { viewModel.getGoodBoundForClass(bClassId, settingsTermId).toFloat() }
                            val currentVeryGood = remember(boundsVersion, settingsTermId, isOutOfTen, bClassId) { viewModel.getVeryGoodBoundForClass(bClassId, settingsTermId).toFloat() }

                            val applyBounds = { i: Int, st: Float, en: Float ->
                                val bs = floatArrayOf(currentFail, currentPass, currentAcceptable, currentGood, currentVeryGood)
                                bs[i] = en
                                if (i > 0) bs[i - 1] = st
                                viewModel.updateClassTermBounds(bClassId, settingsTermId, bs[0], bs[1], bs[2], bs[3], bs[4])
                                boundsVersion++
                            }

                            val rt = { i: Int -> viewModel.getRemarkTextForClass(bClassId, bLevel, i, settingsTermId) }
                            val saveRemark = { i: Int, t: String ->
                                val def = viewModel.defaultRemarkText(bLevel, i, settingsTermId)
                                viewModel.setClassRemarkText(bClassId, settingsTermId, i, if (t.isBlank() || t == def) "" else t)
                                boundsVersion++
                            }

SettingsSectionFrame(uiT("1 - إعدادات الملاحظات"), uiT("الكلمة المكتوبة في الكشف حسب المعدل")) {
                            // راسب (من 0 إلى failBound)
                            BoundarySliderCard(
                                title = com.example.ui.utils.uiRange("0.0", String.format(Locale.US, "%.1f", currentFail), viewModel.getRemarkTextForClass(bClassId, bLevel, 0, settingsTermId)),
                                value = currentFail,
                                color = Color(0xFFE53935),
                                max = scaleMax,
                                remark = rt(0), defaultRemark = viewModel.defaultRemarkText(bLevel, 0, settingsTermId), onRemarkSave = { t -> saveRemark(0, t) },
                                start = 0f, startEditable = false, startMin = 0f, endMax = currentPass
                            ) { st, en -> applyBounds(0, st, en) }
                            // ناجح (من failBound إلى passBound)
                            BoundarySliderCard(
                                title = com.example.ui.utils.uiRange(String.format(Locale.US, "%.1f", currentFail), String.format(Locale.US, "%.1f", currentPass), rt(1)),
                                value = currentPass,
                                color = Color(0xFFFB8C00),
                                max = scaleMax,
                                remark = rt(1), defaultRemark = viewModel.defaultRemarkText(bLevel, 1, settingsTermId), onRemarkSave = { t -> saveRemark(1, t) },
                                start = currentFail, startEditable = true, startMin = 0f, endMax = currentAcceptable
                            ) { st, en -> applyBounds(1, st, en) }
                            // مقبول (من passBound إلى acceptableBound)
                            BoundarySliderCard(
                                title = com.example.ui.utils.uiRange(String.format(Locale.US, "%.1f", currentPass), String.format(Locale.US, "%.1f", currentAcceptable), rt(2)),
                                value = currentAcceptable,
                                color = Color(0xFFFBC02D),
                                max = scaleMax,
                                remark = rt(2), defaultRemark = viewModel.defaultRemarkText(bLevel, 2, settingsTermId), onRemarkSave = { t -> saveRemark(2, t) },
                                start = currentPass, startEditable = true, startMin = currentFail, endMax = currentGood
                            ) { st, en -> applyBounds(2, st, en) }
                            // جيد (من acceptableBound إلى goodBound)
                            BoundarySliderCard(
                                title = com.example.ui.utils.uiRange(String.format(Locale.US, "%.1f", currentAcceptable), String.format(Locale.US, "%.1f", currentGood), rt(3)),
                                value = currentGood,
                                color = Color(0xFF43A047),
                                max = scaleMax,
                                remark = rt(3), defaultRemark = viewModel.defaultRemarkText(bLevel, 3, settingsTermId), onRemarkSave = { t -> saveRemark(3, t) },
                                start = currentAcceptable, startEditable = true, startMin = currentPass, endMax = currentVeryGood
                            ) { st, en -> applyBounds(3, st, en) }
                            // جيد جداً (من goodBound إلى veryGoodBound)
                            BoundarySliderCard(
                                title = com.example.ui.utils.uiRange(String.format(Locale.US, "%.1f", currentGood), String.format(Locale.US, "%.1f", currentVeryGood), rt(4)),
                                value = currentVeryGood,
                                color = Color(0xFF1B5E20),
                                max = scaleMax,
                                remark = rt(4), defaultRemark = viewModel.defaultRemarkText(bLevel, 4, settingsTermId), onRemarkSave = { t -> saveRemark(4, t) },
                                start = currentGood, startEditable = true, startMin = currentAcceptable, endMax = scaleMax
                            ) { st, en -> applyBounds(4, st, en) }
                            // Range displays: ممتاز (الضغط عليه يفتح تعديل ملاحظته)
                            var showExcellentEdit by remember { mutableStateOf(false) }
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { showExcellentEdit = true },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.5.dp, Color(0xFF00ACC1).copy(alpha = 0.55f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = com.example.ui.utils.uiRange(String.format(Locale.US, "%.1f", currentVeryGood), String.format(Locale.US, "%.1f", scaleMax), rt(5)),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF00ACC1)
                                    )
                                    SettingEditPill(Color(0xFF00ACC1)) { showExcellentEdit = true }
                                }
                            }

                            if (showExcellentEdit) {
                                var exText by remember { mutableStateOf(rt(5)) }
                                val exDef = viewModel.defaultRemarkText(bLevel, 5, settingsTermId)
                                AlertDialog(
                                    onDismissRequest = { showExcellentEdit = false },
                                    title = { Text(com.example.ui.utils.uiRange(String.format(Locale.US, "%.1f", currentVeryGood), String.format(Locale.US, "%.1f", scaleMax), ""), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF00ACC1)) },
                                    text = {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            OutlinedTextField(
                                                value = exText,
                                                onValueChange = { exText = it },
                                                label = { Text("الملاحظة المكتوبة في الكشف", fontSize = 11.sp) },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            if (exText.trim() != exDef) {
                                                TextButton(onClick = { exText = exDef }) {
                                                    Text("استعادة الملاحظة الأصلية: $exDef", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    },
                                    confirmButton = {
                                        Button(onClick = { saveRemark(5, exText.trim()); showExcellentEdit = false }) { Text("حفظ", fontWeight = FontWeight.Bold) }
                                    },
                                    dismissButton = { TextButton(onClick = { showExcellentEdit = false }) { Text("إلغاء") } }
                                )
                            }

}
SettingsSectionFrame(uiT("2 - إعدادات القرار"), uiT("ناجح أو غير ناجح حسب المعدل")) {
                            val decBound = remember(boundsVersion, settingsTermId, isOutOfTen, bClassId) { viewModel.getDecisionBoundForClass(bClassId, bLevel, settingsTermId).toFloat() }
                            val decFailWord = remember(boundsVersion, settingsTermId, bClassId) { viewModel.getDecisionFailWord(bClassId, bLevel, settingsTermId) }
                            val decPassWord = remember(boundsVersion, settingsTermId, bClassId) { viewModel.getDecisionPassWord(bClassId, settingsTermId) }
                            val decFailDefault = viewModel.defaultDecisionFailWord(bLevel, settingsTermId)
                            BoundarySliderCard(
                                title = com.example.ui.utils.uiRange("0.0", String.format(Locale.US, "%.1f", decBound), decFailWord),
                                value = decBound,
                                color = Color(0xFFC62828),
                                max = scaleMax,
                                start = 0f, startEditable = false, startMin = 0f, endMax = scaleMax,
                                remark = decFailWord, remarkLabel = "كلمة القرار لغير الناجح", defaultRemark = decFailDefault,
                                onRemarkSave = { t ->
                                    viewModel.setDecisionWords(bClassId, settingsTermId, decPassWord, if (t.isBlank() || t == decFailDefault) "" else t)
                                    boundsVersion++
                                }
                            ) { _, en ->
                                viewModel.setDecisionBound(bClassId, settingsTermId, en)
                                boundsVersion++
                            }
                            var showDecPassEdit by remember { mutableStateOf(false) }
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { showDecPassEdit = true },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.5.dp, Color(0xFF2E7D32).copy(alpha = 0.55f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = com.example.ui.utils.uiRange(String.format(Locale.US, "%.1f", decBound), String.format(Locale.US, "%.1f", scaleMax), decPassWord),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF2E7D32),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    SettingEditPill(Color(0xFF2E7D32)) { showDecPassEdit = true }
                                }
                            }
                            if (showDecPassEdit) {
                                var pw by remember { mutableStateOf(decPassWord) }
                                AlertDialog(
                                    onDismissRequest = { showDecPassEdit = false },
                                    title = { Text(com.example.ui.utils.uiRange(String.format(Locale.US, "%.1f", decBound), String.format(Locale.US, "%.1f", scaleMax), ""), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF2E7D32)) },
                                    text = {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            OutlinedTextField(
                                                value = pw,
                                                onValueChange = { pw = it },
                                                label = { Text("كلمة القرار للناجح", fontSize = 11.sp) },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            if (pw.trim() != "ناجح") {
                                                TextButton(onClick = { pw = "ناجح" }) {
                                                    Text("استعادة الأصل: ناجح", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    },
                                    confirmButton = {
                                        Button(onClick = {
                                            viewModel.setDecisionWords(bClassId, settingsTermId, pw, if (decFailWord == decFailDefault) "" else decFailWord)
                                            boundsVersion++
                                            showDecPassEdit = false
                                        }) { Text("حفظ", fontWeight = FontWeight.Bold) }
                                    },
                                    dismissButton = { TextButton(onClick = { showDecPassEdit = false }) { Text("إلغاء") } }
                                )
                            }

}
if (!isRcvClass) SettingsSectionFrame(uiT("3 - استخدام صيغة الامتحان النهائي"), uiT("في الفصل الثالث: ضرب الامتحان الأول في 1 والثاني في 2 والثالث في 3")) {
Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
    Text(uiT("تفعيل الصيغة"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
    Switch(checked = useFinalExamFormula, onCheckedChange = { viewModel.updateUseFinalExamFormula(it) })
}
}
SettingsSectionFrame(uiT("4 - كلمة القرار لغير الناجحين في الامتحان الأول والثاني"), uiT("الكلمة المكتوبة في كشف الفصلين الأول والثاني فقط")) {
Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            viewModel.decisionFailPhrases.forEach { option ->
                                                val isSel = failNoteExam1and2 == option
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                                        .clickable { viewModel.updateFailNoteExam1and2(option) }
                                                        .padding(vertical = 10.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = option,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
}
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        
                        Button(
                            onClick = { showSettingsDialog = false },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            BiTextA(ar = uiT("تم وحفظ الإعدادات"), fr = BiFr.of("تم وحفظ الإعدادات"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Dedicated Official Stamp Creator Dialog
        if (showStampSettingsDialog) {
            val stampClassSection = activeClass ?: classSections.firstOrNull() ?: ClassSection(name = "القسم", academicYear = "2025-2026", level = 1, schoolName = "الطلحايه 1")
            Dialog(
                onDismissRequest = { showStampSettingsDialog = false }
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.92f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { showStampSettingsDialog = false }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "رجوع",
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = uiT("إنشاء وختم الطابع الرسمي"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(bottom = 12.dp))

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                        ) {
                            OfficialStampSettingsSection(
                                viewModel = viewModel,
                                activeClass = stampClassSection
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = { showStampSettingsDialog = false },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F4396))
                        ) {
                            BiTextA(ar = uiT("إغلاق والعودة"), fr = BiFr.of("إغلاق والعودة"), fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        var expandedReportTermDropdown by remember { mutableStateOf(false) }
            val isReportTerm4Active = activeClass?.isTerm4Activated == true
            val isReportTerm3Active = activeClass?.isTerm3Activated == true

            val rawReportTerms = when {
                isReportTerm4Active -> {
                    listOf(4 to "الفصل الأخير فقط ⭐")
                }
                isReportTerm3Active -> {
                    listOf(
                        1 to AppLocalization.tr("term_1_full", "الفصل الأول", appLanguage),
                        2 to AppLocalization.tr("term_2_full", "الفصل الثاني", appLanguage),
                        3 to AppLocalization.tr("term_3_full", "الفصل الثالث والأخير", appLanguage)
                    )
                }
                isFinalTermOnlyFeatureEnabled -> {
                    listOf(
                        1 to AppLocalization.tr("term_1_full", "الفصل الأول", appLanguage),
                        2 to AppLocalization.tr("term_2_full", "الفصل الثاني", appLanguage),
                        3 to AppLocalization.tr("term_3_full", "الفصل الثالث والأخير", appLanguage),
                        4 to "الفصل الأخير فقط ⭐"
                    )
                }
                else -> {
                    listOf(
                        1 to AppLocalization.tr("term_1_full", "الفصل الأول", appLanguage),
                        2 to AppLocalization.tr("term_2_full", "الفصل الثاني", appLanguage),
                        3 to AppLocalization.tr("term_3_full", "الفصل الثالث والأخير", appLanguage)
                    )
                }
            }
            // قسم مستلم من معلم: لا تظهر للمدير إلا الفصول التي فعّلها المعلم (أو التي وصلت لوائحها)
            val rcvAllowedTerms: Set<Int> = if (isRcvClass) (selectedClassId?.let { cid ->
                viewModel.receivedListTerms(cid).ifEmpty { viewModel.receivedUnlockedTerms(cid) }
            } ?: emptySet()) else emptySet()
            val reportTerms = if (rcvAllowedTerms.isEmpty()) rawReportTerms else rawReportTerms.filter { it.first in rcvAllowedTerms }

            LaunchedEffect(reportTerms, selectedReportTermId) {
                if (selectedReportTermId != null && reportTerms.none { it.first == selectedReportTermId }) {
                    selectedReportTermId = reportTerms.firstOrNull()?.first
                }
            }
            val currentReportTermTuple = reportTerms.find { it.first == selectedReportTermId }
            val currentReportTermDisplay = if (selectedReportTermId == null) {
                AppLocalization.tr("select_term_prompt", "اختر الفصل الدراسي...", appLanguage)
            } else {
                currentReportTermTuple?.second ?: ""
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section Header: كشوف الدرجات والنتائج التفصيلية
            Text(
                text = AppLocalization.tr("grade_slips_and_detailed_results", "كشوف الدرجات والنتائج التفصيلية", appLanguage),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = AppLocalization.tr("select_current_term", "الفصل الدراسي", appLanguage),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = BentoText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedReportTermDropdown = true },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.5.dp, if (selectedReportTermId == 4) Color(0xFFD32F2F) else Color(0xFF2E7D32)),
                            colors = CardDefaults.outlinedCardColors(
                                containerColor = if (selectedReportTermId == 4) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("📅", fontSize = 16.sp)
                                    Text(
                                        text = currentReportTermDisplay,
                                        fontWeight = if (selectedReportTermId == null) FontWeight.Medium else FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (selectedReportTermId == null) MaterialTheme.colorScheme.onSurfaceVariant else if (selectedReportTermId == 4) Color(0xFFC62828) else Color(0xFF1B5E20)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "اختر الفصل",
                                    tint = if (selectedReportTermId == 4) Color(0xFFD32F2F) else Color(0xFF2E7D32)
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = expandedReportTermDropdown,
                            onDismissRequest = { expandedReportTermDropdown = false },
                            modifier = Modifier.fillMaxWidth(0.88f)
                        ) {
                            reportTerms.forEach { (termId, termName) ->
                                val displayName = termName
                                val isTerm4 = (termId == 4)

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isTerm4) Color(0xFFFFEBEE) else Color(0xFFF1F8E9)
                                    ),
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (isTerm4) Color(0xFFD32F2F) else Color(0xFF2E7D32)
                                    )
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Column(modifier = Modifier.fillMaxWidth()) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = displayName,
                                                        fontWeight = if (selectedReportTermId == termId) FontWeight.Black else FontWeight.Bold,
                                                        color = if (isTerm4) Color(0xFFC62828) else Color(0xFF1B5E20),
                                                        fontSize = 13.5.sp
                                                    )
                                                    if (selectedReportTermId == termId) {
                                                        Text("✓", color = if (isTerm4) Color(0xFFC62828) else Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                                if (isTerm4) {
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = uiT("مخصص للوافدين الجدد الذين لم يدرجو نتائج الفصل الأول والثانى"),
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFFC62828),
                                                        lineHeight = 14.sp
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            expandedReportTermDropdown = false
                                            viewModel.selectTerm(termId)
                                            selectedReportTermId = termId
                                            if (termId in 1..2) {
                                                if (reportMode !in listOf(0, 1, 5)) {
                                                    reportMode = 1
                                                }
                                            } else if (termId == 4) {
                                                if (reportMode !in listOf(0, 1, 5, 6, 7)) {
                                                    reportMode = 1
                                                }
                                            } else {
                                                if (reportMode !in listOf(0, 6, 7, 8)) {
                                                    reportMode = 0
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (activeClass == null) {
            Spacer(modifier = Modifier.height(32.dp))
            EmptyStateCard(
                title = "لم يتم اختيار أي قسم",
                description = "الرجاء تحديد القسم المراد استخراج الكشوف والتقارير له من الأعلى."
            )
        } else if (selectedReportTermId == null) {
            // Friendly prompt to select a term before showing report selection buttons
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("👆", fontSize = 24.sp)
                    Column {
                        BiText(ar = uiT("الرجاء تحديد الفصل الدراسي أولاً"), fr = BiFr.of("الرجاء تحديد الفصل الدراسي أولاً"), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                        BiText(ar = uiT("اضغط على قائمة «الفصل الدراسي» أعلاه واختبر الفصل المطلوب لإظهار أزرار الكشوف والنتائج التفصيلية."), fr = BiFr.of("اضغط على قائمة «الفصل الدراسي» أعلاه واختبر الفصل المطلوب لإظهار أزرار الكشوف والنتائج التفصيلية."), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            // Filter missing grades/averages for the warning banner based on term
            val allAbsencesForReports by viewModel.absences.collectAsState()
            val studentMissingItems = remember(classStudents, resolvedSubjects, allGrades, manualTermAverages, selectedReportTermId, activeTermId, allAbsencesForReports) {
                val items = mutableListOf<Pair<Student, String>>()
                val currentTerm = selectedReportTermId ?: activeTermId
                val targetGradeTerm = if (currentTerm == 4) 3 else currentTerm

                classStudents.forEach { student ->
                    // 1. Check subject grades for active term
                    val studentTermGrades = allGrades.filter { it.studentId == student.id && it.termId == targetGradeTerm }
                    val studentGradedSubjectIds = studentTermGrades.map { it.subjectId }.toSet() + viewModel.justifiedSubjectIds(student.id, targetGradeTerm)
                    resolvedSubjects.forEach { sub ->
                        if (!studentGradedSubjectIds.contains(sub.id)) {
                            val termSuffix = if (currentTerm == 3) " (الفصل 3)" else ""
                            items.add(Pair(student, "درجة مادة «${sub.name}»$termSuffix"))
                        }
                    }

                    // 2. Check previous term results:
                    if (currentTerm == 4) {
                        // الفصل الثالث والأخير فقط هو الذي تظهر رسالة معدل الفصل الثاني لأنه لا يحتاج نقاط الفصل الثاني كلها
                        val hasT1Manual = manualTermAverages.any { it.studentId == student.id && it.termId == 1 && it.averageScore > 0.0 }
                        val t1Grades = allGrades.filter { it.studentId == student.id && it.termId == 1 }
                        val hasT1Grades = resolvedSubjects.isNotEmpty() && resolvedSubjects.all { sub -> t1Grades.any { it.subjectId == sub.id } || sub.id in viewModel.justifiedSubjectIds(student.id, 1) }
                        if (!hasT1Manual && !hasT1Grades) {
                            items.add(Pair(student, "نتيجة الفصل الأول"))
                        }

                        val hasT2Manual = manualTermAverages.any { it.studentId == student.id && it.termId == 2 && it.averageScore > 0.0 }
                        val t2Grades = allGrades.filter { it.studentId == student.id && it.termId == 2 }
                        val hasT2Grades = resolvedSubjects.isNotEmpty() && resolvedSubjects.all { sub -> t2Grades.any { it.subjectId == sub.id } || sub.id in viewModel.justifiedSubjectIds(student.id, 2) }
                        if (!hasT2Manual && !hasT2Grades) {
                            items.add(Pair(student, "نتيجة الفصل الثاني"))
                        }
                    } else if (currentTerm == 3) {
                        // الفصل الثالث العادي: يعتمد على درجات جميع المواد المسجلة في الفصلين 1 و 2
                        val t1Grades = allGrades.filter { it.studentId == student.id && it.termId == 1 }
                        val t1GradedIds = t1Grades.map { it.subjectId }.toSet() + viewModel.justifiedSubjectIds(student.id, 1)
                        resolvedSubjects.forEach { sub ->
                            if (!t1GradedIds.contains(sub.id)) {
                                items.add(Pair(student, "درجة مادة «${sub.name}» (الفصل 1)"))
                            }
                        }

                        val t2Grades = allGrades.filter { it.studentId == student.id && it.termId == 2 }
                        val t2GradedIds = t2Grades.map { it.subjectId }.toSet() + viewModel.justifiedSubjectIds(student.id, 2)
                        resolvedSubjects.forEach { sub ->
                            if (!t2GradedIds.contains(sub.id)) {
                                items.add(Pair(student, "درجة مادة «${sub.name}» (الفصل 2)"))
                            }
                        }
                    }
                }
                items
            }

            // Error Alert Banner for missing grades/averages (completely hides report buttons and cards until complete)
            if (studentMissingItems.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    border = BorderStroke(1.dp, Color(0xFFEF5350)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("⚠️", fontSize = 18.sp)
                            BiText(ar = uiT("تنبيه: الكشوف غير متاحة لعدم اكتمال النتائج!"), fr = BiFr.of("تنبيه: الكشوف غير متاحة لعدم اكتمال النتائج!"), fontWeight = FontWeight.Bold, color = Color(0xFFC62828), fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Column(
                            modifier = Modifier
                                .heightIn(max = 240.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            studentMissingItems.forEach { (student, missingType) ->
                                BiText(ar = uiTf("• الطالب «{0}» لم يدرج {1}", student.name, missingType), fr = BiFr.f("• الطالب «{0}» لم يدرج {1}", student.name, missingType), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB71C1C))
                            }
                        }
                    }
                }
            } else {

            // Mode Selectors - All options visible on screen
            Text(
                text = AppLocalization.tr("select_report_prompt", "اختر التقرير أو الكشف المطلوب 📋", appLanguage),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 6.dp, top = 4.dp),
                color = MaterialTheme.colorScheme.onSurface
            )

            // أعمدة لائحة النتائج التفصيلية (تبدأ كاملة في كل مرة) ونوع الإخراج: PDF أو Excel
            var ledgerCols by remember { mutableStateOf(LedgerColumns()) }
            var ledgerExcel by remember { mutableStateOf(false) }
            var ledgerPendingG by remember { mutableStateOf(-1) }

            val executeReportShareInner: suspend (Int) -> Unit = { reqMode ->
                // الفصل الثالث: كشوف الفصل تُسحب بالدالة التي تحترم زر «إظهار الفصل الأول والثاني»؛
                // عند إيقافه تظهر نتائج الفصل الثالث فقط، وعند تفعيله تظهر الفصول السابقة معه
                val mode = if (activeTermId == 3) when (reqMode) { 11 -> 10; 8 -> 1; 14 -> 13; else -> reqMode } else reqMode
                when (mode) {
                    1 -> {
                        if (performanceList.isEmpty()) {
                            Toast.makeText(context, com.example.ui.utils.uiT("لا توجد علامات مرصودة بالقسم بعد للمشاركة"), Toast.LENGTH_SHORT).show()
                        } else {
                            val html = HtmlReportHelper.generateReportCardsHtml(
                                context = context,
                                className = activeClass.name,
                                performances = performanceList,
                                subjects = resolvedSubjects,
                                activeTermId = activeTermId,
                                activeClass = activeClass,
                                viewModel = viewModel
                            )
                            val termName = when (activeTermId) {
                                1 -> "الأول"
                                2 -> "الثاني"
                                4 -> "الأخير_فقط"
                                else -> "الثالث"
                            }
                            HtmlReportHelper.shareHtmlAsPdf(context, html, "كشوف_درجات_قسم_${activeClass.name}_الفصل_${termName}.pdf", isLandscape = true)
                        }
                    }
                    10 -> {
                        if (performanceList.isEmpty()) {
                            Toast.makeText(context, com.example.ui.utils.uiT("لا توجد علامات مرصودة بالقسم بعد للمشاركة"), Toast.LENGTH_SHORT).show()
                        } else {
                            val html = HtmlReportHelper.generateReportCardsHtml(
                                context = context,
                                className = activeClass.name,
                                performances = performanceList,
                                subjects = resolvedSubjects,
                                activeTermId = activeTermId,
                                activeClass = activeClass,
                                viewModel = viewModel,
                                onePerPortraitPage = true
                            )
                            val termName = when (activeTermId) {
                                1 -> "الأول"
                                2 -> "الثاني"
                                4 -> "الأخير_فقط"
                                else -> "الثالث"
                            }
                            HtmlReportHelper.shareHtmlAsPdf(context, html, "كشوف_درجات_قسم_${activeClass.name}_الفصل_${termName}_ورقة_لكل_كشف.pdf", isLandscape = false)
                        }
                    }
                    8 -> {
                        if (classStudents.isEmpty()) {
                            Toast.makeText(context, com.example.ui.utils.uiT("القسم فارغ لا يمكن سحب الكشوف"), Toast.LENGTH_SHORT).show()
                        } else {
                            val html = HtmlReportHelper.generateThreeTermGradesReportCardsHtml(
                                context = context,
                                className = activeClass.name,
                                students = classStudents,
                                subjects = resolvedSubjects,
                                activeClass = activeClass,
                                viewModel = viewModel
                            )
                            HtmlReportHelper.shareHtmlAsPdf(context, html, "كشف_الدرجات_السنوي_قسم_${activeClass.name}.pdf", isLandscape = true)
                        }
                    }
                    11 -> {
                        if (classStudents.isEmpty()) {
                            Toast.makeText(context, com.example.ui.utils.uiT("القسم فارغ لا يمكن سحب الكشوف"), Toast.LENGTH_SHORT).show()
                        } else {
                            val html = HtmlReportHelper.generateThreeTermGradesReportCardsHtml(
                                context = context,
                                className = activeClass.name,
                                students = classStudents,
                                subjects = resolvedSubjects,
                                activeClass = activeClass,
                                viewModel = viewModel,
                                onePerPortraitPage = true
                            )
                            HtmlReportHelper.shareHtmlAsPdf(context, html, "كشف_الدرجات_السنوي_قسم_${activeClass.name}_ورقة_لكل_كشف.pdf", isLandscape = false)
                        }
                    }
                    7 -> {
                        if (classStudents.isEmpty()) {
                            Toast.makeText(context, com.example.ui.utils.uiT("القسم فارغ لا يمكن سحب الكشوف"), Toast.LENGTH_SHORT).show()
                        } else {
                            val html = HtmlReportHelper.generateAveragesOnlyReportCardsHtml(
                                context = context,
                                className = activeClass.name,
                                students = classStudents,
                                activeClass = activeClass,
                                viewModel = viewModel
                            )
                            HtmlReportHelper.shareHtmlAsPdf(context, html, "كشوف_المعدلات_فقط_قسم_${activeClass.name}.pdf", isLandscape = false)
                        }
                    }
                    5 -> {
                        if (performanceList.isEmpty()) {
                            Toast.makeText(context, com.example.ui.utils.uiT("الرجاء رصد درجات ومواد القسم للحصول على نتائج"), Toast.LENGTH_SHORT).show()
                        } else {
                            val html = HtmlReportHelper.generateDetailedTermLedgerHtml(
                                context = context,
                                className = activeClass.name,
                                performances = performanceList,
                                subjects = resolvedSubjects,
                                activeTermId = activeTermId,
                                activeClass = activeClass,
                                viewModel = viewModel
                            )
                            val termName = when (activeTermId) {
                                1 -> "الأول"
                                2 -> "الثاني"
                                3 -> "الثالث"
                                4 -> "الأخير_فقط"
                                else -> activeTermId.toString()
                            }
                            HtmlReportHelper.shareHtmlAsPdf(context, html, "لائحة_النتائج_التفصيلية_قسم_${activeClass.name}_الفصل_${termName}.pdf", isLandscape = true)
                        }
                    }
                    50 -> {
                        if (performanceList.isEmpty()) {
                            Toast.makeText(context, com.example.ui.utils.uiT("الرجاء رصد درجات ومواد القسم للحصول على نتائج"), Toast.LENGTH_SHORT).show()
                        } else {
                            val html = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                HtmlReportHelper.generateDetailedTermLedgerHtml(
                                context = context,
                                className = activeClass.name,
                                performances = performanceList,
                                subjects = resolvedSubjects,
                                activeTermId = activeTermId,
                                activeClass = activeClass,
                                viewModel = viewModel,
                                cols = ledgerCols
                            )
                            }
                            val termName = when (activeTermId) {
                                1 -> "الأول"
                                2 -> "الثاني"
                                3 -> "الثالث"
                                4 -> "الأخير_فقط"
                                else -> activeTermId.toString()
                            }
                            val termAr = when (activeTermId) { 1 -> "الفصل الأول"; 2 -> "الفصل الثاني"; 4 -> "الفصل الأخير والسنوي"; else -> "الفصل الثالث" }
                            val top = listOf(
                                "الجمهورية الإسلامية الموريتانية  -  شرف - إخاء - عدل",
                                "وزارة التربية وإصلاح النظام التعليمي",
                                "الإدارة الجهوية للتربية: ${activeClass.wilaya}      المفتشية: ${activeClass.moughataa}",
                                "المدرسة: ${activeClass.schoolName}      القسم: ${activeClass.name}      السنة الدراسية: ${activeClass.academicYear}",
                                "لائحة النتائج التفصيلية - $termAr"
                            )
                            val xlsx = com.example.ui.utils.SimpleXlsx.fromHtmlTable(html, top, "النتائج التفصيلية", sign = activeClass.isTermUnlocked(activeTermId))
                            com.example.ui.utils.SimpleXlsx.share(context, xlsx, "لائحة_النتائج_التفصيلية_قسم_${activeClass.name.replace(" ", "_")}_الفصل_${termName}.xlsx", "لائحة النتائج التفصيلية Excel")
                        }
                    }
                    13 -> {
                        if (performanceList.isEmpty()) {
                            Toast.makeText(context, com.example.ui.utils.uiT("لا توجد علامات مرصودة بالقسم بعد للمشاركة"), Toast.LENGTH_SHORT).show()
                        } else {
                            val html = HtmlReportHelper.generateReportCardsHtml(
                                context = context,
                                className = activeClass.name,
                                performances = performanceList,
                                subjects = resolvedSubjects,
                                activeTermId = activeTermId,
                                activeClass = activeClass,
                                viewModel = viewModel,
                                perPage = 3
                            )
                            val termName = when (activeTermId) {
                                1 -> "الأول"
                                2 -> "الثاني"
                                4 -> "الأخير_فقط"
                                else -> "الثالث"
                            }
                            HtmlReportHelper.shareHtmlAsPdf(context, html, "كشوف_درجات_قسم_${activeClass.name}_الفصل_${termName}_ثلاثة_في_الورقة.pdf", isLandscape = true)
                        }
                    }
                    14 -> {
                        if (classStudents.isEmpty()) {
                            Toast.makeText(context, com.example.ui.utils.uiT("القسم فارغ لا يمكن سحب الكشوف"), Toast.LENGTH_SHORT).show()
                        } else {
                            val html = HtmlReportHelper.generateThreeTermGradesReportCardsHtml(
                                context = context,
                                className = activeClass.name,
                                students = classStudents,
                                subjects = resolvedSubjects,
                                activeClass = activeClass,
                                viewModel = viewModel,
                                perPage = 3
                            )
                            HtmlReportHelper.shareHtmlAsPdf(context, html, "كشف_الدرجات_السنوي_قسم_${activeClass.name}_ثلاثة_في_الورقة.pdf", isLandscape = true)
                        }
                    }
                    12 -> {
                        if (classStudents.isEmpty()) {
                            Toast.makeText(context, com.example.ui.utils.uiT("القسم فارغ لا يمكن سحب الشهادات"), Toast.LENGTH_SHORT).show()
                        } else {
                            val html = HtmlReportHelper.generateHonorCertificatesHtml(
                                context = context,
                                activeClass = activeClass,
                                students = classStudents,
                                viewModel = viewModel,
                                bilingual = DoubleSlips.enabled
                            )
                            DoubleSlips.enabled = false
                            if (html.isBlank()) {
                                Toast.makeText(context, com.example.ui.utils.uiT("لا توجد معدلات مرصودة بعد لاستخراج الشهادات"), Toast.LENGTH_LONG).show()
                            } else {
                                HtmlReportHelper.shareHtmlAsPdf(context, html, "شهادات_التفوق_قسم_${activeClass.name}.pdf", isLandscape = true)
                            }
                        }
                    }
                    6 -> {
                        if (classStudents.isEmpty()) {
                            Toast.makeText(context, com.example.ui.utils.uiT("القسم فارغ لا يمكن سحب المعدلات"), Toast.LENGTH_SHORT).show()
                        } else {
                            val html = HtmlReportHelper.generateAnnualAveragesHtml(
                                context = context,
                                className = activeClass.name,
                                students = classStudents,
                                activeClass = activeClass,
                                viewModel = viewModel
                            )
                            HtmlReportHelper.shareHtmlAsPdf(context, html, "لائحة_المعدلات_السنوية_للسراج_قسم_${activeClass.name}.pdf", isLandscape = true)
                        }
                    }
                }
            }

            val executeReportShare: (Int) -> Unit = { mode ->
                viewModel.runWithLoading("جاري تجهيز الكشوف... قد يستغرق ذلك لحظات") {
                    kotlinx.coroutines.delay(60)
                    executeReportShareInner(mode)
                }
            }

            data class ReportGroup(val title: String, val options: List<Pair<Int, String>>)

            val reportGroups = when (activeTermId) {
                1, 2 -> listOf(
                    ReportGroup("🖨️ كشوف", listOf(
                        10 to "كشف لكل ورقة 📄",
                        1 to "كشفان في الورقة 🖨️",
                        13 to "ثلاثة كشوف في الورقة ✂️"
                    )),
                    ReportGroup("📊 لائحة النتائج التفصيلية", listOf(5 to "")),
                    ReportGroup("👤 كشف فردي", listOf(0 to ""))
                )
                4 -> listOf(
                    ReportGroup("🖨️ كشوف", listOf(
                        10 to "كشف لكل ورقة 📄",
                        1 to "كشفان في الورقة 🖨️",
                        13 to "ثلاثة كشوف في الورقة ✂️",
                        7 to "كشوف المعدلات السنوية 📑"
                    )),
                    ReportGroup("📊 لائحة النتائج التفصيلية", listOf(5 to "")),
                    ReportGroup("🏆 لائحة المعدلات السنوية للسراج", listOf(6 to "")),
                    ReportGroup("🎖️ شهادات التفوق والتكريم (الثلاثة الأوائل)", listOf(12 to "")),
                    ReportGroup("👤 كشف فردي", listOf(0 to ""))
                )
                else -> listOf(
                    ReportGroup("🖨️ كشوف", listOf(
                        11 to "كشف لكل ورقة 📄",
                        8 to "كشفان في الورقة 🖨️",
                        14 to "ثلاثة كشوف في الورقة ✂️",
                        7 to "كشوف المعدلات السنوية 📑"
                    )),
                    ReportGroup("📊 لائحة النتائج التفصيلية", listOf(5 to "")),
                    ReportGroup("🏆 لائحة المعدلات السنوية للسراج", listOf(6 to "")),
                    ReportGroup("🎖️ شهادات التفوق والتكريم (الثلاثة الأوائل)", listOf(12 to "")),
                    ReportGroup("👤 كشف فردي", listOf(0 to ""))
                )
            }

            var openGroupIndex by remember(activeTermId) { mutableStateOf(-1) }
            var busyGroupIndex by remember(activeTermId) { mutableStateOf(-1) }
            var isGeneratingPdf by remember { mutableStateOf(false) }

            var pendingSlip by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
            val askSlipType: (String, () -> Unit) -> Unit = { kind, action -> pendingSlip = kind to action }
            val slipClass = activeClass
            val slipPending = pendingSlip
            if (slipClass != null && slipPending != null) {
                val kind = slipPending.first
                val action = slipPending.second
                var pickDouble by remember(kind) { mutableStateOf(false) }
                val hasPrevOption = (kind == "term" || kind == "final") && activeTermId in 2..3
                var prev by remember(kind) { mutableStateOf(true) }
                val frInit = remember(slipClass.id) { DoubleSlips.frNames(context, slipClass) }
                var frSchool by remember(slipClass.id) { mutableStateOf(frInit.school) }
                val prefix = if (kind == "term" && activeTermId >= 3) "final" else kind
                fun preview(name: String): androidx.compose.ui.graphics.ImageBitmap? = try {
                    val suffix = if (kind == "term" || kind == "final") (if (hasPrevOption && prev) "_p1" else "_p0") else ""
                    context.assets.open("slip_previews/${prefix}_$name$suffix.jpg").use { android.graphics.BitmapFactory.decodeStream(it) }?.asImageBitmap()
                } catch (e: Exception) { null }
                AlertDialog(
                    onDismissRequest = { pendingSlip = null },
                    title = { Text(if (kind.startsWith("list")) "اختر شكل اللائحة" else if (kind == "cert") "اختر شكل الشهادة" else "اختر شكل الكشف", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                if (pickDouble == false) Button(onClick = { pickDouble = false }, modifier = Modifier.weight(1f)) { Text((if (kind.startsWith("list")) "لائحة عربية" else if (kind == "cert") "شهادة عربية" else "كشف عربي"), fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                                else OutlinedButton(onClick = { pickDouble = false }, modifier = Modifier.weight(1f)) { Text((if (kind.startsWith("list")) "لائحة عربية" else if (kind == "cert") "شهادة عربية" else "كشف عربي"), fontSize = 13.sp) }
                                if (pickDouble == true) Button(onClick = { pickDouble = true }, modifier = Modifier.weight(1f)) { Text((if (kind.startsWith("list")) "لائحة مزدوجة (عربي + فرنسي)" else if (kind == "cert") "شهادة مزدوجة (عربي + فرنسي)" else "كشف مزدوج (عربي + فرنسي)"), fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                                else OutlinedButton(onClick = { pickDouble = true }, modifier = Modifier.weight(1f)) { Text((if (kind.startsWith("list")) "لائحة مزدوجة (عربي + فرنسي)" else if (kind == "cert") "شهادة مزدوجة (عربي + فرنسي)" else "كشف مزدوج (عربي + فرنسي)"), fontSize = 13.sp) }
                            }
                            if (hasPrevOption) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        if (activeTermId == 2) "إخفاء نتائج الفصل الأول من الكشف"
                                        else "إخفاء نقاط مواد الفصلين الأول والثاني (تظهر معدلاتهما والمعدل العام فقط)",
                                        fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)
                                    )
                                    Switch(checked = !prev, onCheckedChange = { prev = !it })
                                }
                            }
                            if (pickDouble) {
                                Text("اسم المدرسة بالفرنسية (غير موجود في قاموس، صحّحه إن كان النقل غير صحيح):", fontSize = 11.sp)
                                OutlinedTextField(value = frSchool, onValueChange = { frSchool = it }, label = { Text("École (المدرسة)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            }
                            run {
                                val bmp = remember(kind, pickDouble, prev) { preview(if (pickDouble) "dbl" else "ar") }
                                androidx.compose.material3.Card(modifier = Modifier.fillMaxWidth(), border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)) {
                                    Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        if (bmp != null) androidx.compose.foundation.Image(bitmap = bmp, contentDescription = null, contentScale = androidx.compose.ui.layout.ContentScale.FillWidth, modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp))
                                        Text("نموذج توضيحي", fontSize = 10.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            if (pickDouble) DoubleSlips.saveSchoolFr(context, slipClass, frSchool)
                            DoubleSlips.enabled = pickDouble
                            if (hasPrevOption) { DoubleSlips.showPrev = prev; DoubleSlips.printPrev = prev } else DoubleSlips.printPrev = null
                            ledgerExcel = false
                            pendingSlip = null
                            action()
                        }) { Text(if (kind.startsWith("list")) "سحب اللائحة" else if (kind == "cert") "سحب الشهادات" else "سحب الكشف") }
                        if (kind == "list5") {
                            // أيقونة Excel الصغيرة: تسحب اللائحة ملف Excel بدل PDF (بعد اختيار الأعمدة)
                            Box(
                                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF1D6F42))
                                    .clickable {
                                        if (pickDouble) DoubleSlips.saveSchoolFr(context, slipClass, frSchool)
                                        DoubleSlips.enabled = pickDouble
                                        DoubleSlips.printPrev = null
                                        ledgerExcel = true
                                        pendingSlip = null
                                        action()
                                    },
                                contentAlignment = Alignment.Center
                            ) { Text("X", color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp) }
                        }
                        }
                    },
                    dismissButton = { TextButton(onClick = { pendingSlip = null }) { Text("إلغاء") } }
                )
            }

            if (ledgerPendingG >= 0) {
                AlertDialog(
                    onDismissRequest = { ledgerPendingG = -1 },
                    title = { Text("الأعمدة الظاهرة في الجدول", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                            Text("تظهر دائمًا: الرقم، الاسم، المجموع، المعدل، الرتبة، الملاحظة والقرار.", fontSize = 12.sp, color = Color.Gray)
                            Row(Modifier.fillMaxWidth().clickable { ledgerCols = ledgerCols.copy(subjects = !ledgerCols.subjects) }, verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = ledgerCols.subjects, onCheckedChange = { ledgerCols = ledgerCols.copy(subjects = it) })
                                Text("المواد (تظهر كل المواد أو تختفي كلها)", fontSize = 14.sp)
                            }
                            Row(Modifier.fillMaxWidth().clickable { ledgerCols = ledgerCols.copy(nationalId = !ledgerCols.nationalId) }, verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = ledgerCols.nationalId, onCheckedChange = { ledgerCols = ledgerCols.copy(nationalId = it) })
                                Text("الرقم الوطني", fontSize = 14.sp)
                            }
                            Row(Modifier.fillMaxWidth().clickable { ledgerCols = ledgerCols.copy(schoolId = !ledgerCols.schoolId) }, verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = ledgerCols.schoolId, onCheckedChange = { ledgerCols = ledgerCols.copy(schoolId = it) })
                                Text("الرقم المدرسي", fontSize = 14.sp)
                            }
                        }
                    },
                    confirmButton = {
                        Button(onClick = {
                            val g = ledgerPendingG
                            ledgerPendingG = -1
                            reportMode = -1
                            busyGroupIndex = g
                            executeReportShare(if (ledgerExcel) 50 else 5)
                        }) { Text(if (ledgerExcel) "سحب ملف Excel" else "سحب اللائحة") }
                    },
                    dismissButton = { TextButton(onClick = { ledgerPendingG = -1 }) { Text("إلغاء") } }
                )
            }

            // الكشوف التي لها شكلان (عربي/مزدوج): نسأل عن الشكل قبل التجهيز، وإلا ظلّ الشكل السابق
            val startReport: (Int, Int) -> Unit = { mode, gIndex ->
                val slipKind = when (mode) {
                    10, 1, 13 -> if (activeTermId == 4) "final" else "term"
                    11, 8, 14 -> "term"
                    7 -> "avg"
                    5 -> "list5"
                    6 -> "list6"
                    12 -> "cert"
                    else -> null
                }
                if (slipKind == null) {
                    DoubleSlips.enabled = false
                    reportMode = -1
                    busyGroupIndex = gIndex
                    executeReportShare(mode)
                } else {
                    askSlipType(slipKind) {
                        if (mode == 5) {
                            // لائحة النتائج التفصيلية: نسأل عن الأعمدة قبل السحب (PDF أو Excel)
                            ledgerCols = LedgerColumns()   // يبدأ دائمًا بكل الأعمدة
                            ledgerPendingG = gIndex
                        } else {
                            reportMode = -1
                            busyGroupIndex = gIndex
                            executeReportShare(mode)
                        }
                    }
                }
            }

            LaunchedEffect(isGeneratingPdf) {
                if (!isGeneratingPdf) {
                    busyGroupIndex = -1
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                reportGroups.forEachIndexed { gIndex, group ->
                    val isIndividualGroup = group.options.size == 1 && group.options.first().first == 0
                    val isGroupActive = busyGroupIndex == gIndex || (isIndividualGroup && reportMode == 0)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isGroupActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable {
                                    if (group.options.size == 1) {
                                        val optId = group.options.first().first
                                        if (optId == 0) {
                                            reportMode = 0
                                        } else {
                                            startReport(optId, gIndex)
                                        }
                                        openGroupIndex = -1
                                    } else {
                                        openGroupIndex = if (openGroupIndex == gIndex) -1 else gIndex
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = group.title,
                                color = if (isGroupActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 2
                            )
                            if (group.options.size > 1) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = if (isGroupActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = openGroupIndex == gIndex,
                            onDismissRequest = { openGroupIndex = -1 }
                        ) {
                            group.options.forEach { (idx, label) ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = label,
                                            fontWeight = if (reportMode == idx) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 13.sp
                                        )
                                    },
                                    onClick = {
                                        openGroupIndex = -1
                                        startReport(idx, gIndex)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // ---- مشاركة الكشوف مع الأولياء عبر واتساب ----
            val waOwner = ParentWhatsApp.ownerOf(viewModel)
            var waSingleConfirm by remember { mutableStateOf<Pair<Student, String>?>(null) }
            var showParentShare by remember { mutableStateOf(false) }
            // الكشوف المرسلة عبر واتساب لا يوقّعها المدير بيده: لا بد أن يكون لختمه توقيع قبل الإرسال
            var waAfterSign by remember { mutableStateOf<(() -> Unit)?>(null) }
            val withPrincipalSignature: (() -> Unit) -> Unit = { action ->
                if (viewModel.principalSignatureReady) action() else waAfterSign = action
            }
            if (waAfterSign != null) {
                PrincipalSignatureGateDialog(
                    viewModel = viewModel,
                    onDone = { val a = waAfterSign; waAfterSign = null; a?.invoke() },
                    onCancel = { waAfterSign = null }
                )
            }
            var waSlipEnabled by remember { mutableStateOf(false) }
            var waSlipPrev by remember { mutableStateOf<Boolean?>(null) }
            // كشف ورقة تامة للتلميذ (نفس خيار «كشف ورقة تامة») ثم فتح محادثة وليّه
            val sendReleveToGuardian: (Student, String, (Boolean) -> Unit) -> Unit = { st, number, cb ->
                try {
                    val html = if (activeTermId == 3) {
                        HtmlReportHelper.generateThreeTermGradesReportCardsHtml(
                            context = context,
                            className = activeClass.name,
                            students = classStudents,
                            subjects = resolvedSubjects,
                            activeClass = activeClass,
                            viewModel = viewModel,
                            targetStudentId = st.id,
                            onePerPortraitPage = true
                        )
                    } else {
                        HtmlReportHelper.generateReportCardsHtml(
                            context = context,
                            className = activeClass.name,
                            performances = performanceList,
                            subjects = resolvedSubjects,
                            activeTermId = activeTermId,
                            activeClass = activeClass,
                            viewModel = viewModel,
                            targetStudentId = st.id,
                            onePerPortraitPage = true
                        )
                    }
                    val safeName = st.name.replace(Regex("[\\\\/:*?\"<>|]"), "_")
                    HtmlReportHelper.shareHtmlAsPdf(context, html, "كشف_${safeName}_الفصل_${activeTermId}.pdf", false, number, cb)
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(context, com.example.ui.utils.uiT("تعذّر تجهيز الكشف"), Toast.LENGTH_SHORT).show()
                    cb(false)
                }
            }
            if (showParentShare) {
                ParentShareDialog(
                    students = classStudents,
                    term = activeTermId,
                    owner = waOwner,
                    sendOne = { st, number, cb ->
                        DoubleSlips.enabled = waSlipEnabled
                        DoubleSlips.printPrev = waSlipPrev
                        sendReleveToGuardian(st, number, cb)
                    },
                    onDismiss = { showParentShare = false }
                )
            }
            waSingleConfirm?.let { (st, num) ->
                GuardianConfirmDialog(student = st, term = activeTermId, number = num, owner = waOwner, onClose = { waSingleConfirm = null })
            }

            Spacer(modifier = Modifier.height(4.dp))

            when (reportMode) {
                0 -> {
                    // -- Mode 0: INDIVIDUAL STUDENT REPORT CARD --
                    if (!isRcvClass && activeClass != null) {
                        OutlinedButton(
                            onClick = {
                                viewModel.exportClassForPrincipal(activeClass.id) { f ->
                                    if (f == null) Toast.makeText(context, com.example.ui.utils.uiT("تعذّر تجهيز ملف الكشوف"), Toast.LENGTH_SHORT).show()
                                    else com.example.data.classpack.ClassPackageManager.share(context, f)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(com.example.ui.utils.uiT("📤 إرسال كشوف القسم إلى المدير"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    Button(
                        onClick = {
                            if (classStudents.isEmpty()) {
                                Toast.makeText(context, com.example.ui.utils.uiT("القسم فارغ لا يمكن سحب الكشوف"), Toast.LENGTH_SHORT).show()
                            } else {
                                withPrincipalSignature {
                                    askSlipType(if (activeTermId == 4) "final" else "term") {
                                        waSlipEnabled = DoubleSlips.enabled
                                        waSlipPrev = DoubleSlips.printPrev
                                        showParentShare = true
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(com.example.ui.utils.uiT("مشاركة الكشوف مع الأولياء"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showStudentSelectionDialog = true }
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            BiText(ar = uiT("طالب كشف النقاط"), fr = BiFr.of("طالب كشف النقاط"), fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = activeStudentPerf?.student?.name ?: "اختر طالباً...",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (activeStudentPerf == null) {
                        EmptyStateCard(
                            title = "الرجاء اختيار الطالب",
                            description = "اختر الطالب المطلوب عرض كشف درجات ومعدله وترتيبه."
                        )
                    } else {
                        // Show Beautiful Mauritanian Pattern Report Card
                        val sortedStudents = remember(classStudents) { classStudents.sortedBy { it.id } }
                        val callNumber = remember(sortedStudents, activeStudentPerf) {
                            sortedStudents.indexOfFirst { it.id == activeStudentPerf.student.id } + 1
                        }

                        val remarkAvg = if (activeTermId == 3) {
                            viewModel.calculateStudentGeneralAverage(activeStudentPerf.student.id, activeClass.id)
                        } else {
                            activeStudentPerf.averageScore
                        }
                        val remarkText = HtmlReportHelper.remarkFor(remarkAvg, viewModel, activeStudentPerf.student.id, activeClass.id, activeClass.level, activeTermId.coerceAtMost(3))

                        // Modern, elegant placeholder/summary card instead of the raw printed-sheet-like preview
                        val isOutOfTen = viewModel.isOutOfTen.value
                        val targetLevel = activeClass.level
                        val failBoundValue = viewModel.getDecisionBoundForClass(activeClass.id, activeClass.level, activeTermId.coerceAtMost(3))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Assignment,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(54.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = uiT("كشف درجات الطالب جاهز للتحميل والمشاركة"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = uiT("اختر صورة الكشف المطلوبة ليتم تجهيزها كملف PDF عالي الجودة ومصمم بشكل رسمي، جاهز للمشاركة أو الحفظ."),
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                    lineHeight = 18.sp
                                )
                                
                                Spacer(modifier = Modifier.height(14.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Spacer(modifier = Modifier.height(14.dp))

                                // Quick Student Summary Details
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(horizontalAlignment = Alignment.Start) {
                                        Text(uiT("اسم الطالب:"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                        Text(activeStudentPerf.student.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(uiT("المعدل الحالي:"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                        val displayAvg = if (activeTermId == 3 || activeTermId == 4) {
                                            viewModel.calculateStudentGeneralAverage(activeStudentPerf.student.id, activeClass.id)
                                        } else {
                                            activeStudentPerf.averageScore
                                        }
                                        Text("${String.format(Locale.US, "%.2f", displayAvg)} / 20", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(horizontalAlignment = Alignment.Start) {
                                        Text(uiT("الرقم المدرسي:"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                        Text(activeStudentPerf.student.schoolId.ifBlank { "غير مسجل" }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(uiT("الرتبة:"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                        val displayRank = if (activeTermId == 3 || activeTermId == 4) {
                                            viewModel.calculateStudentGeneralRank(activeStudentPerf.student.id, activeClass.id)
                                        } else {
                                            activeStudentPerf.rank
                                        }
                                        val rankedCount = performanceList.size
                                        val displayRankText = if (displayRank > 0) "$displayRank / $rankedCount" else "-"
                                        Text(displayRankText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(horizontalAlignment = Alignment.Start) {
                                        Text(uiT("النتيجة:"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                        val displayAvg = if (activeTermId == 3 || activeTermId == 4) {
                                            viewModel.calculateStudentGeneralAverage(activeStudentPerf.student.id, activeClass.id)
                                        } else {
                                            activeStudentPerf.averageScore
                                        }
                                        val isPass = (if (isOutOfTen) displayAvg / 2.0 else displayAvg) >= failBoundValue && !viewModel.passBlocked(activeStudentPerf.student.id, activeClass.id, activeTermId.coerceAtMost(3))
                                        val resultText = viewModel.decisionText(activeClass.id, targetLevel, activeTermId.coerceAtMost(3), isPass)
                                        val resultColor = if (isPass) Color(0xFF2E7D32) else Color.Red
                                        Text(resultText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = resultColor)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(uiT("الملاحظة السلوكية:"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                        Text(remarkText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Actions for the Individual Student Card - Share PDF
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val individualOptions = if (activeTermId == 3 || activeTermId == 4) {
                                listOf(1 to "📄 كشف ورقة تامة", 2 to "🖨️ كشف نصف ورقة", 3 to "📑 كشف المعدلات")
                            } else {
                                listOf(1 to "📄 كشف ورقة تامة", 2 to "🖨️ كشف نصف ورقة")
                            }
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                run {
                                    val waStudent = activeStudentPerf.student
                                    val waInfo = ParentWhatsApp.info(context, waOwner, waStudent, activeTermId)
                                    Button(
                                        onClick = {
                                            val num = waInfo.number
                                            if (waInfo.state == WaState.NONE || num == null) {
                                                Toast.makeText(context, com.example.ui.utils.uiT(waInfo.reason), Toast.LENGTH_LONG).show()
                                            } else {
                                                withPrincipalSignature {
                                                    askSlipType(if (activeTermId == 4) "final" else "term") {
                                                        sendReleveToGuardian(waStudent, num) { ok -> if (ok) waSingleConfirm = waStudent to num }
                                                    }
                                                }
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = if (waInfo.state == WaState.NONE) Color(0xFF9E9E9E) else Color(0xFF25D366))
                                    ) {
                                        Icon(Icons.Default.Phone, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(com.example.ui.utils.uiT("مشاركة مع ولي الأمر"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    when (waInfo.state) {
                                        WaState.SENT -> Text(com.example.ui.utils.uiT("أُرسل كشف هذا التلميذ إلى وليّه ✓"), color = Color(0xFF2E7D32), fontSize = 12.sp)
                                        WaState.NONE -> Text(com.example.ui.utils.uiT(waInfo.reason), color = Color(0xFFC62828), fontSize = 12.sp)
                                        WaState.PENDING -> {}
                                    }
                                }
                                individualOptions.forEach { (optId, optLabel) ->
                                    val isOptSel = individualVariant == optId
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isOptSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                            .clickable {
                                                individualVariant = optId
                                                askSlipType(if (optId == 3) "avg" else if (activeTermId == 4) "final" else "term") {
                                                when (optId) {
                                                    1 -> {
                                                        if (activeTermId == 3) {
                                                            val html = HtmlReportHelper.generateThreeTermGradesReportCardsHtml(
                                                                context = context,
                                                                className = activeClass.name,
                                                                students = classStudents,
                                                                subjects = resolvedSubjects,
                                                                activeClass = activeClass,
                                                                viewModel = viewModel,
                                                                targetStudentId = activeStudentPerf.student.id,
                                                                onePerPortraitPage = true
                                                            )
                                                            HtmlReportHelper.shareHtmlAsPdf(context, html, "كشف_الدرجات_السنوي_طالب_${activeStudentPerf.student.name}_ورقة_كاملة.pdf", isLandscape = false)
                                                        } else {
                                                            val html = HtmlReportHelper.generateReportCardsHtml(
                                                                context = context,
                                                                className = activeClass.name,
                                                                performances = performanceList,
                                                                subjects = resolvedSubjects,
                                                                activeTermId = activeTermId,
                                                                activeClass = activeClass,
                                                                viewModel = viewModel,
                                                                targetStudentId = activeStudentPerf.student.id,
                                                                onePerPortraitPage = true
                                                            )
                                                            val termName = when (activeTermId) {
                                                                1 -> "الأول"
                                                                2 -> "الثاني"
                                                                4 -> "الأخير_فقط"
                                                                else -> activeTermId.toString()
                                                            }
                                                            HtmlReportHelper.shareHtmlAsPdf(context, html, "كشف_درجات_طالب_${activeStudentPerf.student.name}_الفصل_${termName}_ورقة_كاملة.pdf", isLandscape = false)
                                                        }
                                                    }
                                                    2 -> {
                                                        if (activeTermId == 3) {
                                                            val html = HtmlReportHelper.generateThreeTermGradesReportCardsHtml(
                                                                context = context,
                                                                className = activeClass.name,
                                                                students = classStudents,
                                                                subjects = resolvedSubjects,
                                                                activeClass = activeClass,
                                                                viewModel = viewModel,
                                                                targetStudentId = activeStudentPerf.student.id
                                                            )
                                                            HtmlReportHelper.shareHtmlAsPdf(context, html, "كشف_الدرجات_السنوي_طالب_${activeStudentPerf.student.name}.pdf", isLandscape = true)
                                                        } else {
                                                            val html = HtmlReportHelper.generateReportCardsHtml(
                                                                context = context,
                                                                className = activeClass.name,
                                                                performances = performanceList,
                                                                subjects = resolvedSubjects,
                                                                activeTermId = activeTermId,
                                                                activeClass = activeClass,
                                                                viewModel = viewModel,
                                                                targetStudentId = activeStudentPerf.student.id
                                                            )
                                                            val termName = when (activeTermId) {
                                                                1 -> "الأول"
                                                                2 -> "الثاني"
                                                                4 -> "الأخير_فقط"
                                                                else -> activeTermId.toString()
                                                            }
                                                            HtmlReportHelper.shareHtmlAsPdf(context, html, "كشف_درجات_طالب_${activeStudentPerf.student.name}_الفصل_${termName}.pdf", isLandscape = true)
                                                        }
                                                    }
                                                    3 -> {
                                                        val html = HtmlReportHelper.generateAveragesOnlyReportCardsHtml(
                                                            context = context,
                                                            className = activeClass.name,
                                                            students = classStudents,
                                                            activeClass = activeClass,
                                                            viewModel = viewModel,
                                                            targetStudentId = activeStudentPerf.student.id
                                                        )
                                                        HtmlReportHelper.shareHtmlAsPdf(context, html, "كشف_معدلات_طالب_${activeStudentPerf.student.name}.pdf", isLandscape = false)
                                                    }
                                                }
                                                }
                                            }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = optLabel,
                                            color = if (isOptSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    // -- Mode 2: Student Directory (Excluding Parent Phone, bottom Teacher/Director signatures) --
                    ReportExportActionCard(
                        title = "📋 لائحة التلاميذ للقسم للطباعة",
                        description = "توليد لائحة رسمية لأسماء تلاميذ القسم مرتبة أبجدياً بدون أرقام الهواتف الشخصية، لعرضها في الصف أو تسليمها للإدارة مع خانات اعتماد الإدارة والمعلم بالأسفل.",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        onPrintClick = {
                            if (classStudents.isEmpty()) {
                                Toast.makeText(context, com.example.ui.utils.uiT("الرجاء تسجيل الطلاب للقسم أولاً للطباعة"), Toast.LENGTH_SHORT).show()
                            } else {
                                DoubleSlips.enabled = false
                                val html = HtmlReportHelper.generateStudentDirectoryHtml(
                                    context = context,
                                    className = activeClass.name,
                                    students = classStudents,
                                    activeClass = activeClass,
                                    viewModel = viewModel
                                )
                                HtmlReportHelper.printHtml(context, html, "لائحة_تلاميذ_قسم_${activeClass.name}")
                            }
                        },
                        onShareClick = {
                            if (classStudents.isEmpty()) {
                                Toast.makeText(context, com.example.ui.utils.uiT("الرجاء تسجيل الطلاب للقسم أولاً للمشاركة"), Toast.LENGTH_SHORT).show()
                            } else {
                                DoubleSlips.enabled = false
                                val html = HtmlReportHelper.generateStudentDirectoryHtml(
                                    context = context,
                                    className = activeClass.name,
                                    students = classStudents,
                                    activeClass = activeClass,
                                    viewModel = viewModel
                                )
                                HtmlReportHelper.shareHtmlAsPdf(context, html, "لائحة_تلاميذ_قسم_${activeClass.name}.pdf")
                            }
                        },
                        viewModel = viewModel,
                        printButtonText = "📥 تحميل لائحة التلاميذ",
                        shareButtonText = "💚 مشاركة لائحة التلاميذ",
                        printMessage = "جاري توليد وتجهيز لائحة تلاميذ القسم للطباعة...",
                        shareMessage = "جاري تصدير ومشاركة لائحة تلاميذ القسم كملف PDF..."
                    )
                }
                3 -> {
                    // -- Mode 3: Hymns/Chants Groups (5 groups, bottom Signatures) --
                    ReportExportActionCard(
                        title = "🎤 لائحة مجموعات الأناشيد الدورية",
                        description = "تقسيم تلقائي لطلاب القسم بالتساوي إلى 5 مجموعات إنشادية دورية لتقديم الأناشيد والأمداح, مع خانات اعتماد الإدارة والمعلم بالأسفل.",
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        onPrintClick = {
                            if (classStudents.isEmpty()) {
                                Toast.makeText(context, com.example.ui.utils.uiT("الرجاء تسجيل الطلاب للقسم أولاً للتقسيم والطباعة"), Toast.LENGTH_SHORT).show()
                            } else {
                                val html = HtmlReportHelper.generateHymnsGroupsHtml(
                                    context = context,
                                    className = activeClass.name,
                                    students = classStudents,
                                    activeClass = activeClass,
                                    viewModel = viewModel
                                )
                                HtmlReportHelper.printHtml(context, html, "لائحة_مجموعات_الأناشيد")
                            }
                        },
                        onShareClick = {
                            if (classStudents.isEmpty()) {
                                Toast.makeText(context, com.example.ui.utils.uiT("الرجاء تسجيل الطلاب للقسم أولاً للتقسيم"), Toast.LENGTH_SHORT).show()
                            } else {
                                val html = HtmlReportHelper.generateHymnsGroupsHtml(
                                    context = context,
                                    className = activeClass.name,
                                    students = classStudents,
                                    activeClass = activeClass,
                                    viewModel = viewModel
                                )
                                HtmlReportHelper.shareHtmlAsPdf(context, html, "لائحة_مجموعات_الأناشيد.pdf")
                            }
                        },
                        viewModel = viewModel,
                        shareButtonText = "💚 مشاركة مجموعات الأناشيد كملف PDF",
                        shareMessage = "جاري تصدير مجموعات الأناشيد كملف PDF...",
                        showPrintButton = false
                    )
                }
                4 -> {
                    // -- Mode 4: Cleaning Groups (5 groups Mon-Fri, signatures bottom) --
                    ReportExportActionCard(
                        title = "🧹 لائحة وجدول النظافة والكناسة الدوري",
                        description = "توزيع وتنظيم طلاب القسم إلى 5 مجموعات نظافة دورية على مدار أيام الأسبوع الدراسي (الاثنين إلى الجمعة)، لغرس قيم التعاون والنظافة.",
                        containerColor = Color(0xFFFFF9C4),
                        onPrintClick = {
                            if (classStudents.isEmpty()) {
                                Toast.makeText(context, com.example.ui.utils.uiT("لا توجد أسماء بالقسم لبناء جدول النظافة"), Toast.LENGTH_SHORT).show()
                            } else {
                                val html = HtmlReportHelper.generateCleaningGroupsHtml(
                                    context = context,
                                    className = activeClass.name,
                                    students = classStudents,
                                    activeClass = activeClass,
                                    viewModel = viewModel
                                )
                                HtmlReportHelper.printHtml(context, html, "جدول_النظافة_والكناسة")
                            }
                        },
                        onShareClick = {
                            if (classStudents.isEmpty()) {
                                Toast.makeText(context, com.example.ui.utils.uiT("لا توجد أسماء بالقسم لبناء جدول النظافة"), Toast.LENGTH_SHORT).show()
                            } else {
                                val html = HtmlReportHelper.generateCleaningGroupsHtml(
                                    context = context,
                                    className = activeClass.name,
                                    students = classStudents,
                                    activeClass = activeClass,
                                    viewModel = viewModel
                                )
                                HtmlReportHelper.shareHtmlAsPdf(context, html, "جدول_النظافة_والكناسة.pdf")
                            }
                        },
                        viewModel = viewModel,
                        shareButtonText = "💚 مشاركة جدول النظافة كملف PDF",
                        shareMessage = "جاري تصدير ومشاركة جدول النظافة كملف PDF...",
                        showPrintButton = false
                    )
                }

                9 -> {
                    // -- Mode 9: French Grades Entry List (portrait) --
                    val frenchSub = resolvedSubjects.find { it.id in setOf(206L, 306L, 406L, 506L, 606L) || it.name.contains("فرنسية") || it.name.lowercase().let { n -> n.contains("french") || n.contains("français") || n.contains("francais") } }
                    val frenchMaxPoints = frenchSub?.maxPoints ?: 20

                    ReportExportActionCard(
                        title = "📝 سجل معلم الفرنسية",
                        description = "توليد ورقة رصد درجات Français للقسم فارغة وتحتوي على رقم النداء والاسم بالعربية والفرنسية، ليقوم معلم الفرنسية بتسجيل العلامات عليها يدوياً وإعادتها لإدارجها في التطبيق (مجموع نقاط المادة لهذا المستوى: $frenchMaxPoints ن)",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        onPrintClick = {
                            if (classStudents.isEmpty()) {
                                Toast.makeText(context, com.example.ui.utils.uiT("لا توجد أسماء طلاب بالقسم بعد للطباعة"), Toast.LENGTH_SHORT).show()
                            } else {
                                val html = HtmlReportHelper.generateFrenchGradesEntryHtml(
                                    context = context,
                                    className = activeClass.name,
                                    students = classStudents,
                                    activeClass = activeClass,
                                    frenchMaxPoints = frenchMaxPoints,
                                    viewModel = viewModel
                                )
                                HtmlReportHelper.printHtml(context, html, "لائحة_رصد_Français_قسم_${activeClass.name.replace(" ", "_")}")
                            }
                        },
                        onShareClick = {
                            if (classStudents.isEmpty()) {
                                Toast.makeText(context, com.example.ui.utils.uiT("لا توجد أسماء طلاب بالقسم بعد للمشاركة"), Toast.LENGTH_SHORT).show()
                            } else {
                                val html = HtmlReportHelper.generateFrenchGradesEntryHtml(
                                    context = context,
                                    className = activeClass.name,
                                    students = classStudents,
                                    activeClass = activeClass,
                                    frenchMaxPoints = frenchMaxPoints,
                                    viewModel = viewModel
                                )
                                HtmlReportHelper.shareHtmlAsPdf(context, html, "لائحة_رصد_Français_قسم_${activeClass.name.replace(" ", "_")}.pdf")
                            }
                        },
                        viewModel = viewModel,
                        printButtonText = "📥 تحميل وطباعة لائحة رصد الفرنسية (PDF)",
                        shareButtonText = "💚 مشاركة لائحة الفرنسية كملف PDF",
                        printMessage = "جاري تحضير لائحة رصد علامات الفرنسية للطباعة...",
                        shareMessage = "جاري تصدير ومشاركة لائحة رصد علامات الفرنسية كملف PDF..."
                    )
                }
            }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        AppFooter()
        Spacer(modifier = Modifier.height(100.dp))
    }
}

    // DIALOG: CHOOSE CLASS SECTION
    if (showClassSelectionDialog) {
        DialogSelection(
            title = "انتقاء القسم الدراسي",
            items = classSections,
            itemName = { it.name },
            onItemSelected = {
                viewModel.selectClassWithLockCheck(it.id)
                viewModel.selectStudent(null) // reset student card selection when class changes
                showClassSelectionDialog = false
            },
            onDismiss = { showClassSelectionDialog = false }
        )
    }

    // DIALOG: CHOOSE INDIVIDUAL STUDENT FOR REPORT CARD
    if (showStudentSelectionDialog) {
        DialogSelection(
            title = "انتقاء الطالب",
            items = classStudents,
            itemName = { "${classStudents.indexOf(it) + 1} - ${it.name}" },
            onItemSelected = {
                viewModel.selectStudent(it.id)
                showStudentSelectionDialog = false
            },
            onDismiss = { showStudentSelectionDialog = false }
        )
    }
}

@Composable
fun SettingsSectionFrame(title: String, desc: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                Text(desc, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
        }
    }
}

@Composable
fun SettingEditPill(color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.6f), CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text("✏️ تعديل", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun BoundarySliderCard(
    title: String,
    value: Float,
    color: Color,
    max: Float,
    start: Float,
    startEditable: Boolean,
    startMin: Float,
    endMax: Float,
    remark: String? = null,
    remarkLabel: String = "الملاحظة المكتوبة في الكشف",
    defaultRemark: String = "",
    onRemarkSave: ((String) -> Unit)? = null,
    onApply: (Float, Float) -> Unit
) {
    var showEdit by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, color.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(14.dp)
    ) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = color,
                textAlign = TextAlign.Right,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            SettingEditPill(color) { showEdit = true }
        }
        // المؤشر للعرض فقط؛ الضغط عليه أو على زر التعديل يفتح نافذة إدخال نقطة البداية والنهاية
        Box(modifier = Modifier.fillMaxWidth()) {
            Slider(
                value = value.coerceIn(0f, max),
                onValueChange = {},
                valueRange = 0f..max,
                colors = SliderDefaults.colors(
                    thumbColor = color,
                    activeTrackColor = color,
                    inactiveTrackColor = color.copy(alpha = 0.22f)
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { showEdit = true }
            )
        }
    }
    }
    if (showEdit) {
        fun fmt(v: Float) = String.format(Locale.US, "%.1f", v)
        var startText by remember { mutableStateOf(fmt(start)) }
        var endText by remember { mutableStateOf(fmt(value)) }
        var remarkText by remember { mutableStateOf(remark ?: "") }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showEdit = false },
            title = { Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = color) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = startText,
                        onValueChange = { startText = it; error = null },
                        label = { BiText(ar = uiT("نقطة البداية"), fr = BiFr.of("نقطة البداية")) },
                        enabled = startEditable,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = endText,
                        onValueChange = { endText = it; error = null },
                        label = { BiText(ar = uiT("نقطة النهاية"), fr = BiFr.of("نقطة النهاية")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (onRemarkSave != null) {
                        OutlinedTextField(
                            value = remarkText,
                            onValueChange = { remarkText = it },
                            label = { Text(remarkLabel, fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (remarkText.trim() != defaultRemark) {
                            TextButton(onClick = { remarkText = defaultRemark }) {
                                Text("استعادة الأصل: $defaultRemark", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    if (error != null) {
                        Text(error!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    fun parse(t: String): Float? = t.trim().replace(',', '.').replace('٫', '.').toFloatOrNull()
                    val st = if (startEditable) parse(startText) else start
                    val en = parse(endText)
                    if (st == null || en == null) {
                        error = uiT("أدخل رقمًا صحيحًا")
                    } else {
                        val sR = Math.round(st * 10f) / 10f
                        val eR = Math.round(en * 10f) / 10f
                        if (sR < startMin || eR > endMax || sR > eR) {
                            error = uiT("القيم خارج المجال المسموح") + " (${fmt(startMin)} - ${fmt(endMax)})"
                        } else {
                            onApply(sR, eR)
                            onRemarkSave?.invoke(remarkText.trim())
                            showEdit = false
                        }
                    }
                }) { BiTextA(ar = uiT("حفظ"), fr = BiFr.of("حفظ"), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showEdit = false }) { BiTextA(ar = uiT("إلغاء"), fr = BiFr.of("إلغاء")) }
            }
        )
    }
}

@Composable
fun TeacherLoginSignupScreen(viewModel: TeacherViewModel) {
    val loginFrench = BiFr.enabled
    val tr = remember(loginFrench) {
        if (loginFrench) {
            mapOf(
                "title" to "Connexion de l'Enseignant",
                "welcome" to "Bienvenue à nouveau ! Connectez-vous rapidement pour lier vos données, suivre et gérer les notes et les élèves de vos classes.",
                "google_sign_in" to "Connexion rapide avec Google 🚀",
                "footer" to "Tous droits réservés © Développeur : El Moctar Yedaly 🇲🇷",
                "web_client_title" to "Configuration de la connexion Google",
                "web_client_desc" to "Pour activer la connexion directe et rapide avec Google, veuillez lier l'application à votre Web Client ID Firebase (sous les paramètres Google Sign-In).\n\n💡 Comment l'obtenir ?\n1. Allez sur la console Firebase -> Authentication -> Sign-in method -> Google.\n2. Cliquez sur Modifier pour voir le 'Web client ID'.\n3. Copiez et collez-le ci-dessous pour le sauvegarder sur l'appareil.",
                "web_client_label" to "Google Web Client ID",
                "web_client_placeholder" to "xxxxxx-xxxxxx.apps.googleusercontent.com",
                "save" to "Enregistrer",
                "cancel" to "Annuler",
                "saved_success" to "Identifiant enregistré avec succès ! Essayez de vous reconnecter 🚀",
                "auth_error_init" to "Erreur d'initialisation des services Google: "
            )
        } else {
            mapOf(
                "title" to "تسجيل دخول المعلم",
                "welcome" to "مرحباً بك مجدداً! قم بتسجيل الدخول السريع لربط بياناتك، للرصد وإدارة درجات وتلاميذ أقسامك.",
                "google_sign_in" to "الدخول السريع بحساب Google 🚀",
                "footer" to "جميع الحقوق محفوظة © المطور: المختار اليدالى 🇲🇷",
                "web_client_title" to "إعداد الدخول بحساب Google",
                "web_client_desc" to "لتفعيل ميزة تسجيل الدخول المباشر والسريع بحساب جوجل، يجب ربط التطبيق بـ Web Client ID الخاص بك من لوحة تحكم Firebase (تحت إعدادات Google Sign-In).\n\n" +
                        "💡 كيف تحصل عليه؟\n" +
                        "1. اذهب للوحة Firebase -> Authentication -> Sign-in method -> Google.\n" +
                        "2. انقر تعديل وستجد 'Web client ID' مسجلاً هناك.\n" +
                        "3. قم بنسخه ولصقه في الحقل أدناه ليتم حفظه على جهازك للاختبار، أو قم بتحديث ملف google-services.json سحابياً.",
                "web_client_label" to "Web Client ID الخاص بـ Google",
                "web_client_placeholder" to "xxxxxx-xxxxxx.apps.googleusercontent.com",
                "save" to "حفظ وتأكيد",
                "cancel" to "إلغاء",
                "saved_success" to "تم حفظ المعرّف بنجاح! جرب النقر على الدخول مجدداً 🚀",
                "auth_error_init" to "حدث خطأ في تهيئة خدمات Google: "
            )
        }
    }

    var isLoginMode by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }

    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }

    val isAuthLoading by viewModel.isAuthLoading.collectAsState()
    val authError by viewModel.authError.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    var showClassManager by remember { mutableStateOf(false) }
    
    // Forgot Password states
    var failedAttemptsCount by remember { mutableStateOf(0) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var resetEmailInput by remember { mutableStateOf("") }

    LaunchedEffect(authError) {
        if (authError != null && isLoginMode) {
            failedAttemptsCount += 1
        }
    }

    LaunchedEffect(isLoginMode) {
        failedAttemptsCount = 0
    }
    
    val context = LocalContext.current

    var lastApiExceptionInfo by remember { mutableStateOf<String?>(null) }

    val diagnosticPackageName = remember(context) { context.applicationContext.packageName }
    val diagnosticBuildConfigId = remember {
        try {
            com.example.BuildConfig.APPLICATION_ID
        } catch (e: Throwable) {
            "Unknown (Class not found/Field missing)"
        }
    }
    
    val diagnosticDefaultWebClientId = remember(context) {
        try {
            context.getString(R.string.default_web_client_id)
        } catch (e: Exception) {
            "Error: ${e.localizedMessage}"
        }
    }
    
    val diagnosticVersionCodeAndName = remember(context) {
        try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            val vCode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                packageInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                packageInfo.versionCode.toLong()
            }
            val vName = packageInfo.versionName
            "VersionCode: $vCode, VersionName: $vName"
        } catch (e: Exception) {
            "Error: ${e.localizedMessage}"
        }
    }
    
    val diagnosticSha1Signature = remember(context) {
        try {
            val packageInfo = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(
                    context.packageName,
                    android.content.pm.PackageManager.GET_SIGNATURES
                )
            }
            
            val signatures = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                packageInfo.signingInfo?.apkContentsSigners
            } else {
                @Suppress("DEPRECATION")
                packageInfo.signatures
            }

            if (signatures != null && signatures.isNotEmpty()) {
                val signature = signatures[0]
                val md = java.security.MessageDigest.getInstance("SHA-1")
                val digest = md.digest(signature.toByteArray())
                digest.joinToString(":") { String.format("%02X", it) }
            } else {
                "No signatures found"
            }
        } catch (e: Exception) {
            "Error: ${e.localizedMessage}"
        }
    }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (!isNetworkAvailable(context)) {
            val netErr = "لا يوجد اتصال بالإنترنت أو الاتصال ضعيف"
            Toast.makeText(context, com.example.ui.utils.uiT(netErr), Toast.LENGTH_LONG).show()
            lastApiExceptionInfo = netErr
            return@rememberLauncherForActivityResult
        }

        if (result.data != null) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val idToken = account?.idToken
                if (idToken != null) {
                    lastApiExceptionInfo = null
                    viewModel.clearAuthError()
                    viewModel.loginWithGoogleCredential(idToken) {
                        Toast.makeText(context, com.example.ui.utils.uiT("تم تسجيل الدخول بنجاح بحساب Google! 🎉"), Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val err = "تعذر الحصول على رمز تعريف Google (ID Token)."
                    Toast.makeText(context, com.example.ui.utils.uiT(err), Toast.LENGTH_SHORT).show()
                    lastApiExceptionInfo = err
                }
            } catch (e: ApiException) {
                val msg = (e.localizedMessage ?: "") + " " + (e.statusMessage ?: "")
                val isNet = !isNetworkAvailable(context) || e.statusCode == 7 ||
                        msg.contains("network", ignoreCase = true) ||
                        msg.contains("connection", ignoreCase = true) ||
                        msg.contains("timeout", ignoreCase = true) ||
                        msg.contains("unknownhost", ignoreCase = true)

                val userMsg = when {
                    isNet -> "لا يوجد اتصال بالإنترنت أو الاتصال ضعيف"
                    e.statusCode == 12501 || e.statusCode == 12502 || msg.contains("cancel", ignoreCase = true) -> "تم إلغاء عملية الدخول"
                    else -> "فشل تسجيل الدخول بحساب Google (رمز: ${e.statusCode})"
                }
                Toast.makeText(context, com.example.ui.utils.uiT(userMsg), Toast.LENGTH_LONG).show()
                lastApiExceptionInfo = userMsg
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: ""
                val isNet = !isNetworkAvailable(context) ||
                        msg.contains("network", ignoreCase = true) ||
                        msg.contains("connection", ignoreCase = true) ||
                        msg.contains("timeout", ignoreCase = true) ||
                        msg.contains("unknownhost", ignoreCase = true)

                val userMsg = when {
                    isNet -> "لا يوجد اتصال بالإنترنت أو الاتصال ضعيف"
                    msg.contains("cancel", ignoreCase = true) || msg.contains("12501") -> "تم إلغاء عملية الدخول"
                    else -> "حدث خطأ أثناء المصادقة: ${e.localizedMessage ?: "فشل الاتصال"}"
                }
                Toast.makeText(context, com.example.ui.utils.uiT(userMsg), Toast.LENGTH_LONG).show()
                lastApiExceptionInfo = userMsg
            }
        } else {
            val isNet = !isNetworkAvailable(context)
            val userMsg = if (isNet) {
                "لا يوجد اتصال بالإنترنت أو الاتصال ضعيف"
            } else if (result.resultCode == android.app.Activity.RESULT_CANCELED) {
                "تم إلغاء عملية الدخول"
            } else {
                "تعذر الاتصال بخدمات الدخول"
            }
            Toast.makeText(context, com.example.ui.utils.uiT(userMsg), Toast.LENGTH_SHORT).show()
            lastApiExceptionInfo = userMsg
        }
    }

    val sharedPrefs = remember(context) { context.getSharedPreferences("teacher_prefs", Context.MODE_PRIVATE) }
    var customWebClientId by remember { mutableStateOf(sharedPrefs.getString("web_client_id", "") ?: "") }
    var showClientIdDialog by remember { mutableStateOf(false) }

    val activeWebClientId = remember(customWebClientId) {
        if (customWebClientId.isNotBlank()) {
            customWebClientId
        } else {
            try {
                context.getString(R.string.default_web_client_id)
            } catch (e: Exception) {
                ""
            }
        }
    }

    // Helper validation
    fun validateInputs(): Boolean {
        var isValid = true
        
        if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailError = "الرجاء إدخال بريد إلكتروني صالح"
            isValid = false
        } else {
            emailError = null
        }

        if (password.length < 6) {
            passwordError = "يجب أن تتكون كلمة المرور من 6 أحرف على الأقل"
            isValid = false
        } else {
            passwordError = null
        }

        if (!isLoginMode && displayName.trim().isBlank()) {
            nameError = "الرجاء إدخال الاسم الكامل"
            isValid = false
        } else {
            nameError = null
        }

        return isValid
    }

    if (showClassManager) {
        SubjectsTab(
            viewModel = viewModel,
            subjects = subjects,
            onClose = { showClassManager = false }
        )
    } else {
        Scaffold { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFE8F5E9), // Light green tint
                                Color(0xFFFFFFFF)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // زر تبديل اللغة (العربية / الفرنسية)
                LanguageToggleChip(onChange = { viewModel.setBilingual(it) })

                // 2. نص الإشراف أعلى عنوان تسجيل الدخول
                Text(
                    text = if (BiFr.enabled) APP_SUPERVISION_TEXT_FR else APP_SUPERVISION_TEXT,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                // 2. App Title
                Text(
                    text = tr["title"] ?: "تسجيل دخول المعلم",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1B5E20),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = tr["welcome"] ?: "مرحباً بك مجدداً! قم بتسجيل الدخول السريع لربط بياناتك، للرصد وإدارة درجات وتلاميذ أقسامك.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                // صورة تعريفية بالتطبيق أعلى زر الدخول
                // الصور التعريفية تتبدّل تلقائياً بالتتابع مع انتقال ناعم
                val promoImages = remember {
                    listOf(
                        com.example.R.drawable.img_login_promo,
                        com.example.R.drawable.img_login_promo_2,
                        com.example.R.drawable.img_login_promo_3,
                        com.example.R.drawable.img_login_promo_4,
                        com.example.R.drawable.img_login_promo_5
                    )
                }
                var promoIndex by remember { mutableStateOf(0) }
                LaunchedEffect(Unit) {
                    while (true) {
                        delay(2000)
                        promoIndex = (promoIndex + 1) % promoImages.size
                    }
                }
                androidx.compose.animation.Crossfade(
                    targetState = promoIndex,
                    animationSpec = androidx.compose.animation.core.tween(500),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1080f / 720f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFF1B5E20).copy(alpha = 0.25f), RoundedCornerShape(16.dp)),
                    label = "loginPromo"
                ) { idx ->
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(id = promoImages[idx]),
                        contentDescription = null,
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Beautifully designed Google Sign-In button as the primary mechanism
                Button(
                    onClick = {
                        lastApiExceptionInfo = null
                        viewModel.clearAuthError()
                        if (!isNetworkAvailable(context)) {
                            val netErr = "لا يوجد اتصال بالإنترنت أو الاتصال ضعيف"
                            Toast.makeText(context, com.example.ui.utils.uiT(netErr), Toast.LENGTH_LONG).show()
                            lastApiExceptionInfo = netErr
                            return@Button
                        }
                        if (activeWebClientId.isBlank()) {
                            showClientIdDialog = true
                        } else {
                            try {
                                val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                                    .requestIdToken(activeWebClientId)
                                    .requestEmail()
                                    .requestScopes(com.google.android.gms.common.api.Scope("https://www.googleapis.com/auth/drive.file"))
                                    .build()
                                val googleSignInClient = GoogleSignIn.getClient(context, gso)
                                googleSignInClient.signOut().addOnCompleteListener {
                                    googleSignInLauncher.launch(googleSignInClient.signInIntent)
                                }
                            } catch (e: Exception) {
                                val msg = e.localizedMessage ?: "حدث خطأ في تهيئة خدمات Google"
                                val userMsg = if (msg.contains("network", ignoreCase = true) || msg.contains("connection", ignoreCase = true)) {
                                    "لا يوجد اتصال بالإنترنت أو الاتصال ضعيف"
                                } else {
                                    "${tr["auth_error_init"] ?: "حدث خطأ في تهيئة خدمات Google: "}$msg"
                                }
                                Toast.makeText(context, com.example.ui.utils.uiT(userMsg), Toast.LENGTH_LONG).show()
                                lastApiExceptionInfo = userMsg
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("google_signin_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1B5E20),
                        contentColor = Color.White
                    ),
                    enabled = !isAuthLoading
                ) {
                    if (isAuthLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.ic_google),
                                contentDescription = "Google Logo",
                                modifier = Modifier.size(24.dp),
                                tint = Color.Unspecified
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = tr["google_sign_in"] ?: "الدخول السريع بحساب Google 🚀",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                // Clean privacy-focused status & error display card
                val displayError = lastApiExceptionInfo ?: authError
                if (displayError != null) {
                    val isCancellation = displayError.contains("إلغاء") || displayError.contains("canceled", ignoreCase = true) || displayError.contains("12501")
                    val isNetworkError = displayError.contains("انترنت") || displayError.contains("إنترنت") || displayError.contains("شبكة") || displayError.contains("ضعيف") || displayError.contains("اتصال") || displayError.contains("network", ignoreCase = true) || displayError.contains("connection", ignoreCase = true)

                    val bgColor = when {
                        isCancellation -> Color(0xFFFFF8E1) // Soft amber
                        isNetworkError -> Color(0xFFFFF3E0) // Soft orange
                        else -> Color(0xFFFFEBEE) // Soft red
                    }
                    val borderColor = when {
                        isCancellation -> Color(0xFFFFB300)
                        isNetworkError -> Color(0xFFFFB74D)
                        else -> Color(0xFFEF5350)
                    }
                    val textColor = when {
                        isCancellation -> Color(0xFFE65100)
                        isNetworkError -> Color(0xFFE65100)
                        else -> Color(0xFFC62828)
                    }
                    val icon = when {
                        isCancellation -> Icons.Default.Info
                        isNetworkError -> Icons.Default.Warning
                        else -> Icons.Default.Warning
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .testTag("auth_error_card"),
                        colors = CardDefaults.cardColors(containerColor = bgColor),
                        border = BorderStroke(1.dp, borderColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = textColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = displayError,
                                color = textColor,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Text(
                    text = if (BiFr.enabled) "Version de l'application : ${diagnosticVersionCodeAndName.replace("VersionCode: ", "code ").replace("VersionName: ", "version ")}" else "إصدار التطبيق: ${diagnosticVersionCodeAndName.replace("VersionCode: ", "كود ").replace("VersionName: ", "نسخة ")}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))
                
                // Footer details
                Text(
                    text = tr["footer"] ?: "جميع الحقوق محفوظة © المطور: المختار اليدالى 🇲🇷",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showForgotPasswordDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🔑", fontSize = 20.sp)
                    BiText(ar = uiT("استعادة كلمة المرور 🔐"), fr = BiFr.of("استعادة كلمة المرور 🔐"), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1B5E20))
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()).fillMaxWidth()
                ) {
                    BiText(ar = uiT("أدخل عنوان البريد الإلكتروني المسجل وسنقوم بإرسال رابط آمن لإعادة تعيين كلمة المرور الخاصة بك."), fr = BiFr.of("أدخل عنوان البريد الإلكتروني المسجل وسنقوم بإرسال رابط آمن لإعادة تعيين كلمة المرور الخاصة بك."), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = resetEmailInput,
                        onValueChange = { resetEmailInput = it },
                        label = { BiTextA(ar = uiT("البريد الإلكتروني"), fr = BiFr.of("البريد الإلكتروني")) },
                        placeholder = { Text("email@example.com") },
                        modifier = Modifier.fillMaxWidth().testTag("reset_email_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = Color(0xFF1B5E20)
                            )
                        }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (resetEmailInput.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(resetEmailInput).matches()) {
                            android.widget.Toast.makeText(context, com.example.ui.utils.uiT("الرجاء إدخال بريد إلكتروني صالح"), android.widget.Toast.LENGTH_LONG).show()
                        } else {
                            viewModel.sendPasswordResetEmail(
                                email = resetEmailInput,
                                onSuccess = {
                                    android.widget.Toast.makeText(context, com.example.ui.utils.uiT("تم إرسال رابط استعادة كلمة المرور لبريدكم بنجاح! 📨"), android.widget.Toast.LENGTH_LONG).show()
                                    showForgotPasswordDialog = false
                                    failedAttemptsCount = 0
                                },
                                onFailure = { errorMsg ->
                                    android.widget.Toast.makeText(context, com.example.ui.utils.uiT("خطأ: $errorMsg"), android.widget.Toast.LENGTH_LONG).show()
                                }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1B5E20),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    BiTextA(ar = uiT("إرسال الرابط"), fr = BiFr.of("إرسال الرابط"), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotPasswordDialog = false }) {
                    BiTextA(ar = uiT("إلغاء"), fr = BiFr.of("إلغاء"), color = Color.Gray)
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }

    if (showClientIdDialog) {
        var tempClientId by remember { mutableStateOf(customWebClientId) }
        AlertDialog(
            onDismissRequest = { showClientIdDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("⚙️", fontSize = 20.sp)
                    Text(
                        text = tr["web_client_title"] ?: "إعداد الدخول بحساب Google",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF1B5E20)
                    )
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()).fillMaxWidth()
                ) {
                    Text(
                        text = tr["web_client_desc"] ?: "لتفعيل ميزة تسجيل الدخول المباشر والسريع بحساب جوجل، يجب ربط التطبيق بـ Web Client ID الخاص بك من لوحة تحكم Firebase (تحت إعدادات Google Sign-In).\n\n💡 كيف تحصل عليه؟\n1. اذهب للوحة Firebase -> Authentication -> Sign-in method -> Google.\n2. انقر تعديل وستجد 'Web client ID' مسجلاً هناك.\n3. قم بنسخه ولصقه في الحقل أدناه ليتم حفظه على جهازك للاختبار، أو قم بتحديث ملف google-services.json سحابياً.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                    OutlinedTextField(
                        value = tempClientId,
                        onValueChange = { tempClientId = it },
                        label = { Text(tr["web_client_label"] ?: "Web Client ID الخاص بـ Google") },
                        placeholder = { Text(tr["web_client_placeholder"] ?: "xxxxxx-xxxxxx.apps.googleusercontent.com") },
                        modifier = Modifier.fillMaxWidth().testTag("web_client_id_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = null,
                                tint = Color(0xFF1B5E20)
                            )
                        }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanId = tempClientId.trim()
                        customWebClientId = cleanId
                        sharedPrefs.edit().putString("web_client_id", cleanId).apply()
                        showClientIdDialog = false
                        if (cleanId.isNotBlank()) {
                            Toast.makeText(context, tr["saved_success"] ?: "تم حفظ المعرّف بنجاح! جرب النقر على الدخول مجدداً 🚀", Toast.LENGTH_LONG).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1B5E20),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(tr["save"] ?: "حفظ وتأكيد", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClientIdDialog = false }) {
                    Text(tr["cancel"] ?: "إلغاء", color = Color.Gray)
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}
}

@Composable
fun AdminStatsTabContent(viewModel: TeacherViewModel) {
    val allClasses by viewModel.allClassesForStats.collectAsState()
    val teachersCount by viewModel.statsTeachersCount.collectAsState()
    val classesCount by viewModel.statsClassesCount.collectAsState()
    val exchangesApproved by viewModel.statsExchangesApprovedCount.collectAsState()
    val exchangesPending by viewModel.statsExchangesPendingCount.collectAsState()
    val isLoadingCounts by viewModel.statsCountsLoading.collectAsState()
    val isLoadingStats by viewModel.isLoadingStats.collectAsState()

    // تُعرض لوحة المدير افتراضيًا على السنة الدراسية الحالية، ويمكنه اختيار «الكل» أو سنة أخرى.
    val currentAcademicYear = remember { normalizeAcademicYear(viewModel.getAutomaticAcademicYear()) }
    var selectedYearFilter by remember { mutableStateOf(currentAcademicYear) }
    val context = LocalContext.current

    var isAdminLocking by remember { mutableStateOf(false) }
    var adminLockProgressText by remember { mutableStateOf<String?>(null) }

    val currentCalendarMonth = remember {
        java.util.Calendar.getInstance().get(java.util.Calendar.MONTH) + 1
    }

    val uniqueYears = remember(allClasses, currentAcademicYear) {
        (allClasses.map { normalizeAcademicYear(it.academicYear) } + currentAcademicYear).distinct().sorted()
    }

    LaunchedEffect(Unit) {
        viewModel.loadStatsData()
        viewModel.loadStatsCounts()
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BentoGrayOutline, RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with Refresh Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("📊", fontSize = 24.sp)
                    Column {
                        Text(
                            text = uiT("إحصائيات المستخدمين والنشاط"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BentoText
                        )
                        Text(
                            text = uiT("نظرة عامة على المعلمين والصفوف وإعلانات التبادل."),
                            style = MaterialTheme.typography.bodySmall,
                            color = BentoPrimaryDesc
                        )
                    }
                }

                // Refresh Button
                TextButton(
                    onClick = {
                        viewModel.loadStatsData()
                        viewModel.loadStatsCounts()
                        android.widget.Toast.makeText(context, com.example.ui.utils.uiT("تم تحديث البيانات والإحصائيات فورياً! 🔄"), android.widget.Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.textButtonColors(contentColor = BentoPrimary)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "تحديث", modifier = Modifier.size(16.dp))
                        BiText(ar = uiT("تحديث 🔄"), fr = BiFr.of("تحديث 🔄"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            HorizontalDivider(color = BentoGrayOutline.copy(alpha = 0.5f))

            val statsError by viewModel.statsLoadError.collectAsState()
            if (statsError != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "⚠️ $statsError",
                        modifier = Modifier.padding(12.dp),
                        color = Color(0xFFC62828),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if ((isLoadingStats || isLoadingCounts) && allClasses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = BentoPrimary)
                }
            } else {
                // Main Overall Stats Grid
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = uiT("المؤشرات الإجمالية العامة 📈"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = BentoPrimary
                    )

                    // Exchange Posts Statistics
                    val totalExchangePosts = exchangesApproved + exchangesPending
                    val approvedExchangePosts = exchangesApproved
                    val pendingExchangePosts = exchangesPending

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard(
                            title = "عدد إعلانات التبادل",
                            value = "$totalExchangePosts",
                            icon = "🔄",
                            color = Color(0xFFEDE7F6),
                            textColor = BentoPrimary,
                            modifier = Modifier.weight(1f)
                        )

                        StatCard(
                            title = "إعلانات مفعلة",
                            value = "$approvedExchangePosts",
                            icon = "✅",
                            color = Color(0xFFE8F5E9),
                            textColor = Color(0xFF2E7D32),
                            modifier = Modifier.weight(1f)
                        )

                        StatCard(
                            title = "إعلانات غير مفعلة",
                            value = "$pendingExchangePosts",
                            icon = "⏳",
                            color = Color(0xFFFFF3E0),
                            textColor = Color(0xFFE65100),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // ===== إحصائيات دورة تحضير مسابقات المعلمين =====
                    val courseStats by viewModel.courseActivationStats.collectAsState()
                    val courseStatsError by viewModel.courseActivationStatsError.collectAsState()
                    var courseSpecFilter by remember { mutableStateOf<String?>(null) }
                    val nowMs = remember(courseStats) { System.currentTimeMillis() }
                    val filteredCourseStats = courseStats.filter { courseSpecFilter == null || it.specId == courseSpecFilter }
                    val courseActivationsTotal = filteredCourseStats.size
                    val courseActivationsActive = filteredCourseStats.count { it.expiresAt > nowMs }

                    Text(
                        text = uiT("دورة تحضير مسابقات المعلمين 🎓"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = BentoPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val chipOptions = listOf<Pair<String?, String>>(null to "الكل") + COURSE_SPECIALIZATIONS.map { it.id to it.title }
                        chipOptions.forEach { (specIdOption, label) ->
                            val isSel = courseSpecFilter == specIdOption
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isSel) BentoPrimary else Color(0xFFEDE7F6),
                                modifier = Modifier.clickable { courseSpecFilter = specIdOption }
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSel) Color.White else BentoPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard(
                            title = "عدد التفعيلات",
                            value = if (courseStatsError) "تعذّر" else courseActivationsTotal.toString(),
                            icon = "🎓",
                            color = Color(0xFFE8F5E9),
                            textColor = Color(0xFF2E7D32),
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "تفعيلات سارية",
                            value = if (courseStatsError) "تعذّر" else courseActivationsActive.toString(),
                            icon = "✅",
                            color = Color(0xFFE3F2FD),
                            textColor = Color(0xFF1565C0),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (courseStatsError) {
                        BiText(ar = uiT("تعذّر جلب إحصائيات الدورة من الخادم"), fr = BiFr.of("تعذّر جلب إحصائيات الدورة من الخادم"), fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                    }
                }

                HorizontalDivider(color = BentoGrayOutline.copy(alpha = 0.5f))

                // Year Filter Chips Row
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = uiT("تصفية وتفصيل الإحصائيات حسب السنة الدراسية 📅"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = BentoPrimary
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            // "الكل" Chip
                            val isAllSelected = selectedYearFilter == "الكل"
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isAllSelected) BentoPrimary else BentoLightLavender)
                                    .clickable { selectedYearFilter = "الكل" }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                BiText(ar = uiT("كل السنوات الدراسية"), fr = BiFr.of("كل السنوات الدراسية"), color = if (isAllSelected) Color.White else BentoText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        items(uniqueYears) { year ->
                            val isSelected = selectedYearFilter == year
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isSelected) BentoPrimary else BentoLightLavender)
                                    .clickable { selectedYearFilter = year }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = year,
                                    color = if (isSelected) Color.White else BentoText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Filtered Stats Card
                val filteredClasses = if (selectedYearFilter == "الكل") allClasses else allClasses.filter { normalizeAcademicYear(it.academicYear) == selectedYearFilter }
                val filteredTeachersCount = if (selectedYearFilter == "الكل") {
                    teachersCount
                } else {
                    // Count unique teacherIds present in classes of this academic year
                    filteredClasses.map { it.teacherId }.distinct().count { it.isNotBlank() }
                }

                val totalFilteredClasses = filteredClasses.size
                val term1ActivatedFilteredClasses = filteredClasses.count { it.isTermUnlocked(1) }
                val term2ActivatedFilteredClasses = filteredClasses.count { it.isTermUnlocked(2) }
                val term3ActivatedFilteredClasses = filteredClasses.count { it.isTermUnlocked(3) }
                val term4ActivatedFilteredClasses = filteredClasses.count { it.isTermUnlocked(4) }
                val activatedFilteredClasses = filteredClasses.count { it.isTermUnlocked(1) || it.isTermUnlocked(2) || it.isTermUnlocked(3) || it.isTermUnlocked(4) }
                val deactivatedFilteredClasses = filteredClasses.count { !it.isTermUnlocked(1) && !it.isTermUnlocked(2) && !it.isTermUnlocked(3) && !it.isTermUnlocked(4) }
                val term1CompletedFilteredClasses = filteredClasses.count { it.isTerm1Completed }
                val term2CompletedFilteredClasses = filteredClasses.count { it.isTerm2Completed }
                val term3CompletedFilteredClasses = filteredClasses.count { it.isTerm3Completed }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BentoGrayOutline.copy(alpha = 0.7f), RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = BentoLightLavender.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (selectedYearFilter == "الكل") "مؤشرات مجمّعة لكافة السنوات الدراسيّة" else "مؤشرات السنة الدراسية: $selectedYearFilter",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Black,
                            color = BentoSecondary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Year-specific teachers
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color.White, RoundedCornerShape(12.dp))
                                    .border(1.dp, BentoGrayOutline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                BiText(ar = uiT("المستخدمون المعلمون"), fr = BiFr.of("المستخدمون المعلمون"), fontSize = 10.sp, color = BentoPrimaryDesc, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("$filteredTeachersCount", fontSize = 18.sp, fontWeight = FontWeight.Black, color = BentoText)
                            }

                            // Year-specific total classes
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color.White, RoundedCornerShape(12.dp))
                                    .border(1.dp, BentoGrayOutline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                BiText(ar = uiT("الأقسام المسجلة"), fr = BiFr.of("الأقسام المسجلة"), fontSize = 10.sp, color = BentoPrimaryDesc, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("$totalFilteredClasses", fontSize = 18.sp, fontWeight = FontWeight.Black, color = BentoText)
                            }
                        }

                        // Activated classes per term breakdown
                        BiText(ar = uiT("🔓 عدد الأقسام المفعلة حسب الفصل الدراسي:"), fr = BiFr.of("🔓 عدد الأقسام المفعلة حسب الفصل الدراسي:"), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = BentoSecondary)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Term 1
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color(0xFFE8F5E9), RoundedCornerShape(10.dp))
                                    .border(1.dp, Color(0xFFA5D6A7), RoundedCornerShape(10.dp))
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                BiText(ar = uiT("الفصل 1"), fr = BiFr.of("الفصل 1"), fontSize = 10.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                BiText(ar = uiTf("{0} قسم", term1ActivatedFilteredClasses), fr = BiFr.f("{0} قسم", term1ActivatedFilteredClasses), fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color(0xFF2E7D32))
                            }

                            // Term 2
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color(0xFFE8F5E9), RoundedCornerShape(10.dp))
                                    .border(1.dp, Color(0xFFA5D6A7), RoundedCornerShape(10.dp))
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                BiText(ar = uiT("الفصل 2"), fr = BiFr.of("الفصل 2"), fontSize = 10.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                BiText(ar = uiTf("{0} قسم", term2ActivatedFilteredClasses), fr = BiFr.f("{0} قسم", term2ActivatedFilteredClasses), fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color(0xFF2E7D32))
                            }

                            // Term 3
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color(0xFFE8F5E9), RoundedCornerShape(10.dp))
                                    .border(1.dp, Color(0xFFA5D6A7), RoundedCornerShape(10.dp))
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                BiText(ar = uiT("الفصل 3"), fr = BiFr.of("الفصل 3"), fontSize = 10.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                BiText(ar = uiTf("{0} قسم", term3ActivatedFilteredClasses), fr = BiFr.f("{0} قسم", term3ActivatedFilteredClasses), fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color(0xFF2E7D32))
                            }

                            // Term 4 (Final Term Only)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color(0xFFFFFDE7), RoundedCornerShape(10.dp))
                                    .border(1.dp, Color(0xFFFFD54F), RoundedCornerShape(10.dp))
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                BiText(ar = uiT("الأخير فقط ⭐"), fr = BiFr.of("الأخير فقط ⭐"), fontSize = 10.sp, color = Color(0xFFE65100), fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                BiText(ar = uiTf("{0} قسم", term4ActivatedFilteredClasses), fr = BiFr.f("{0} قسم", term4ActivatedFilteredClasses), fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color(0xFFE65100))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = BentoGrayOutline.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))

                // جدول عدد الأقسام وتفعيلاتها لكل مستوى (يتبع فلتر السنة الدراسية). الفصل الأول مجاني للجميع فلا يُعدّ تفعيلًا؛ كل فصل في عمود مستقل.
                val levelStats = remember(filteredClasses) {
                    val levels = (1..6).toList() + filteredClasses.map { it.level }.filter { it !in 1..6 }.distinct().sorted()
                    levels.map { lv ->
                        val list = filteredClasses.filter { it.level == lv }
                        listOf(lv, list.size, list.count { it.isTermUnlocked(2) }, list.count { it.isTermUnlocked(3) }, list.count { it.isTermUnlocked(4) })
                    }
                }
                val levelNames = mapOf(1 to "السنة 1 (1AP)", 2 to "السنة 2 (2AP)", 3 to "السنة 3 (3AP)", 4 to "السنة 4 (4AP)", 5 to "السنة 5 (5AP)", 6 to "السنة 6 (6AP)")
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "📊 عدد الأقسام وتفعيلاتها حسب المستوى",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = BentoPrimary
                    )
                    Text(
                        text = if (selectedYearFilter == "الكل") "لجميع السنوات الدراسية. الفصل الأول مجاني للجميع، وكل فصل مفعّل في عمود مستقل." else "للسنة الدراسية \u2066$selectedYearFilter\u2069. الفصل الأول مجاني للجميع، وكل فصل مفعّل في عمود مستقل.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BentoGrayOutline, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().background(BentoSecondaryContainer).padding(vertical = 8.dp, horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("المستوى", modifier = Modifier.weight(1.5f), fontSize = 11.sp, fontWeight = FontWeight.Black, color = BentoText)
                            listOf("الأقسام", "الفصل 2", "الفصل 3", "الأخير").forEach { h ->
                                Text(h, modifier = Modifier.weight(1f), fontSize = 10.sp, fontWeight = FontWeight.Black, color = BentoText, textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 1)
                            }
                        }
                        levelStats.forEachIndexed { index, st ->
                            val lv = st[0]
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .background(if (index % 2 == 1) BentoLightLavender.copy(alpha = 0.15f) else Color.White)
                                    .padding(vertical = 9.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(levelNames[lv] ?: "المستوى $lv", modifier = Modifier.weight(1.5f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BentoText)
                                (1..4).forEach { c ->
                                    Text("${st[c]}", modifier = Modifier.weight(1f), fontSize = 13.sp, fontWeight = FontWeight.Black, color = if (c == 1) BentoPrimary else Color(0xFF2E7D32), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().background(BentoSecondaryContainer).padding(vertical = 9.dp, horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("المجموع", modifier = Modifier.weight(1.5f), fontSize = 11.sp, fontWeight = FontWeight.Black, color = BentoText)
                            (1..4).forEach { c ->
                                Text("${levelStats.sumOf { it[c] }}", modifier = Modifier.weight(1f), fontSize = 13.sp, fontWeight = FontWeight.Black, color = if (c == 1) BentoPrimary else Color(0xFF2E7D32), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                val classesByWilaya = remember(filteredClasses) {
                    filteredClasses
                        .groupBy { if (it.wilaya.trim().isBlank()) "غير محددة" else it.wilaya.trim() }
                        .mapValues { it.value.size }
                        .toList()
                        .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first })
                        .toMap()
                }

                // لكل ولاية: عدد الأقسام المفعّلة (الفصل 2 أو 3 أو الأخير) والمبلغ المستحق.
                // الأسعار: فصل 2 = 190، فصل 3 = 190، الفصلان معًا (سنوي) = 350، «الأخير فقط» = 200. الفصل الأول مجاني دائمًا.
                // ولاية كوركول مجانية: يُعرض عدد تفعيلاتها فقط ولا تدخل في المجموع.
                val wilayaStats = remember(filteredClasses) {
                    filteredClasses
                        .groupBy { if (it.wilaya.trim().isBlank()) "غير محددة" else it.wilaya.trim() }
                        .mapValues { (_, list) ->
                            var activated = 0
                            var amount = 0
                            list.forEach { c ->
                                val t2 = c.isTermUnlocked(2)
                                val t3 = c.isTermUnlocked(3)
                                val t4 = c.isTermUnlocked(4)
                                if (t2 || t3 || t4) activated++
                                amount += if (t2 && t3) 350 else (if (t2) 190 else 0) + (if (t3) 190 else 0) + (if (t4) 200 else 0)
                            }
                            Pair(activated, amount)
                        }
                }
                val freeWilayas = setOf("كوركول", "غوركل", "كوركل")
                val grandTotalAmount = wilayaStats.entries
                    .filter { it.key.replace(" ", "") !in freeWilayas }
                    .sumOf { it.value.second }

                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiT("🗺️ توزيع الأقسام حسب الولاية"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = BentoPrimary
                    )
                    Text(
                        text = "المبلغ = مجموع تفعيلات الولاية (ولاية كوركول مجانية: يظهر عدد تفعيلاتها فقط ولا تدخل في المجموع)",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    if (classesByWilaya.isEmpty()) {
                        Text(
                            text = uiT("لا توجد أقسام مسجلة تحت أي ولاية حالياً."),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BentoGrayOutline, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            classesByWilaya.entries.forEachIndexed { index, entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (index % 2 == 1) BentoLightLavender.copy(alpha = 0.15f) else Color.White)
                                        .padding(vertical = 10.dp, horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text("📍", fontSize = 14.sp)
                                        Text(
                                            text = entry.key,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = BentoText
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .background(BentoSecondaryContainer, RoundedCornerShape(8.dp))
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            BiText(ar = uiTf("{0} أقسام", entry.value), fr = BiFr.f("{0} أقسام", entry.value), fontSize = 11.sp, fontWeight = FontWeight.Black, color = BentoPrimary)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            val st = wilayaStats[entry.key] ?: Pair(0, 0)
                                            val isFree = entry.key.replace(" ", "") in freeWilayas
                                            Text(
                                                text = if (isFree) "${st.first} ت" else "${st.second} أوقية",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color(0xFF2E7D32)
                                            )
                                        }
                                    }
                                }
                                if (index < classesByWilaya.size - 1) {
                                    HorizontalDivider(color = BentoGrayOutline.copy(alpha = 0.4f))
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFE8F5E9), RoundedCornerShape(12.dp))
                                .padding(vertical = 12.dp, horizontal = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("💰 المجموع العام", fontWeight = FontWeight.Black, color = Color(0xFF1B5E20))
                            Text("$grandTotalAmount أوقية", fontWeight = FontWeight.Black, fontSize = 15.sp, color = Color(0xFF1B5E20))
                        }

                        // ===== مداخيل كل شهر (من تاريخ تفعيل كل فصل؛ التفعيلات القديمة بلا تاريخ تُجمع في سطر مستقل) =====
                        val monthlyIncome = remember(filteredClasses) {
                            val byMonth = java.util.TreeMap<String, Int>()
                            var undated = 0
                            val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
                            fun monthKey(ts: Long): String {
                                cal.timeInMillis = ts
                                return "%04d-%02d".format(cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH) + 1)
                            }
                            filteredClasses.filter { it.wilaya.replace(" ", "") !in freeWilayas }.forEach { c ->
                                // مفتاح الشهر لكل فصل مفعّل ("" = بلا تاريخ)
                                val k2 = if (c.isTermUnlocked(2)) (if (c.term2ActivatedAt > 0) monthKey(c.term2ActivatedAt) else "") else null
                                val k3 = if (c.isTermUnlocked(3)) (if (c.term3ActivatedAt > 0) monthKey(c.term3ActivatedAt) else "") else null
                                val k4 = if (c.isTermUnlocked(4)) (if (c.term4ActivatedAt > 0) monthKey(c.term4ActivatedAt) else "") else null
                                fun add(k: String, v: Int) { if (k.isEmpty()) undated += v else byMonth[k] = (byMonth[k] ?: 0) + v }
                                if (k2 != null && k3 != null && k2 == k3) add(k2, 350) else {
                                    if (k2 != null) add(k2, 190)
                                    if (k3 != null) add(k3, 190)
                                }
                                if (k4 != null) add(k4, 200)
                            }
                            Pair(byMonth.toMap(), undated)
                        }
                        val monthNames = listOf("يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر")
                        Text(
                            text = "📅 مداخيل كل شهر",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BentoPrimary
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BentoGrayOutline, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            val sy = (if (selectedYearFilter != "الكل") selectedYearFilter else filteredClasses.maxOfOrNull { normalizeAcademicYear(it.academicYear) })
                                ?.split("-")?.firstOrNull()?.trim()?.toIntOrNull() ?: 2026
                            // أشهر السنة الدراسية: أكتوبر → يونيو
                            val months = listOf(10, 11, 12, 1, 2, 3, 4, 5, 6)
                            val undated = monthlyIncome.second
                            val shown = months.map { m ->
                                val y = if (m >= 10) sy else sy + 1
                                var v = monthlyIncome.first["%04d-%02d".format(y, m)] ?: 0
                                // ما فُعِّل قبل تسجيل التواريخ يُقسَّم بين أكتوبر ونوفمبر
                                if (m == 10) v += (undated + 1) / 2
                                if (m == 11) v += undated / 2
                                Triple(monthNames[m - 1], y, v)
                            }
                            shown.forEachIndexed { i, e ->
                                Row(
                                    Modifier.fillMaxWidth().background(if (i % 2 == 1) BentoLightLavender.copy(alpha = 0.15f) else Color.White).padding(vertical = 10.dp, horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${e.first} ${e.second}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BentoText)
                                    Text("${e.third} أوقية", fontWeight = FontWeight.Black, fontSize = 13.sp, color = if (e.third > 0) Color(0xFF2E7D32) else Color.Gray)
                                }
                                if (i < shown.size - 1) HorizontalDivider(color = BentoGrayOutline.copy(alpha = 0.4f))
                            }
                        }
                        Text(
                            text = "الأشهر تُحسب من تاريخ التفعيل المسجَّل ابتداءً من هذه النسخة؛ ما فُعِّل قبلها يُقسَّم بين أكتوبر ونوفمبر.",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: String,
    color: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .border(1.dp, BentoGrayOutline.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = color),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = icon, fontSize = 20.sp)
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = textColor
                )
            }
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = textColor.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun AppFooter(modifier: Modifier = Modifier, appLanguage: String = "ar") {
    Text(
        text = AppLocalization.tr("footer", "جميع الحقوق محفوظة © المطور: المختار اليدالي 🇲🇷", appLanguage),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(14.dp)
    )
}

@Composable
fun DeveloperContactBar() {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BentoGrayOutline),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = uiT("تواصل ومتابعة جديد التطبيق 💡"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = BentoPrimary,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = uiT("يمكنك التواصل مباشرة مع المطور للمساعدة، ومتابعة جديد تحديثات دفتر المعلم عبر منصاتنا الرسمية:"),
                style = MaterialTheme.typography.bodySmall,
                color = BentoPrimaryDesc,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Gmail Button
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            try {
                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = android.net.Uri.parse("mailto:devyedali@gmail.com")
                                    putExtra(Intent.EXTRA_SUBJECT, "تطبيق دفتر المعلم - استفسار")
                                }
                                context.startActivity(Intent.createChooser(intent, "إرسال بريد إلكتروني..."))
                            } catch (e: Exception) {
                                Toast.makeText(context, com.example.ui.utils.uiT("لا يوجد تطبيق بريد إلكتروني مثبت"), Toast.LENGTH_SHORT).show()
                            }
                        },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    border = BorderStroke(1.dp, Color(0xFFFFCDD2)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(id = com.example.R.drawable.ic_gmail),
                            contentDescription = "Gmail",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = uiT("مراسلة المطور"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color(0xFFC62828),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Facebook Button
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.facebook.com/share/1D9F6VUWDY/"))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, com.example.ui.utils.uiT("تعذر فتح الرابط"), Toast.LENGTH_SHORT).show()
                            }
                        },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F0FE)),
                    border = BorderStroke(1.dp, Color(0xFFD2E3FC)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(id = com.example.R.drawable.ic_facebook),
                            contentDescription = "Facebook",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = uiT("صفحة الفيسبوك"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color(0xFF1565C0),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // WhatsApp Channel Button
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://whatsapp.com/channel/0029Vb8xtQ80AgWAQMnIao1C"))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, com.example.ui.utils.uiT("تعذر فتح الرابط"), Toast.LENGTH_SHORT).show()
                            }
                        },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    border = BorderStroke(1.dp, Color(0xFFC8E6C9)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(id = com.example.R.drawable.ic_whatsapp),
                            contentDescription = "WhatsApp Channel",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = uiT("قناة الواتساب"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color(0xFF2E7D32),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActivationPromoDialog(
    email: String,
    classId: Long,
    className: String,
    academicYear: String,
    wilaya: String = "",
    moughataa: String = "",
    targetTermName: String? = null,
    isFinalTermOnlyFeatureEnabled: Boolean = false,
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
    var selectedPlan by remember { mutableStateOf("single") }
    var sendingRequest by remember { mutableStateOf(false) }
    var sendError by remember { mutableStateOf<String?>(null) }

    val termId = remember(targetTermName) {
        when {
            targetTermName?.contains("الأول") == true || targetTermName?.contains("1") == true -> 1
            targetTermName?.contains("الثاني") == true || targetTermName?.contains("2") == true -> 2
            targetTermName?.contains("الثالث") == true || targetTermName?.contains("3") == true -> 3
            targetTermName?.contains("الرابع") == true || targetTermName?.contains("الأخير") == true || targetTermName?.contains("4") == true -> 4
            else -> 2
        }
    }

    val currentUidForRequest = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: "unknown"
    val requestId = remember(classId, termId, academicYear, selectedPlan) {
        val effectiveTermId = if (selectedPlan == "full") 23 else termId
        "${currentUidForRequest}_${classId}_${effectiveTermId}_${academicYear.replace("/", "-").replace(" ", "")}"
    }
    val activationLink = "https://diftar-almoaalim.web.app/activate/$requestId"

    val isFinalOnly = targetTermName?.contains("الأخير") == true
    val termLine = if (!targetTermName.isNullOrBlank()) "\nالفصل/الميزة المراد تفعيلها: $targetTermName" else ""

    val messageText = if (isFinalOnly) {
        "السلام عليكم،\n" +
                "أنا معلم القسم: $className\nرقم القسم الفريد: $classId\nالسنة الدراسية: $academicYear\n" +
                "أريد تفعيل مسار (استخدام الفصل الأخير فقط بـ 200 أوقية) لهذا القسم.\n\n" +
                "------------------------------------\n" +
                "رابط طلب التفعيل:\n" +
                activationLink
    } else {
        if (selectedPlan == "full") {
            "السلام عليكم،\n" +
                    "أنا معلم القسم: $className\nرقم القسم الفريد: $classId\nالسنة الدراسية: $academicYear\n" +
                    "أريد تفعيل اشتراك جميع فصول السنة (الفصل الثاني والثالث) لهذا القسم (350 أوقية)\n\n" +
                    "------------------------------------\n" +
                    "رابط طلب التفعيل:\n" +
                    activationLink
        } else {
            val termPriceNote = when (termId) {
                2 -> " (190 أوقية)"
                3 -> " (190 أوقية)"
                else -> ""
            }
            "السلام عليكم،\n" +
                    "أنا معلم القسم: $className\nرقم القسم الفريد: $classId\nالسنة الدراسية: $academicYear\n" +
                    "أريد تفعيل اشتراك هذا القسم" + termLine + termPriceNote + "\n\n" +
                    "------------------------------------\n" +
                    "رابط طلب التفعيل:\n" +
                    activationLink
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "تنبيه",
                    tint = Color(0xFFE65100),
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = if (isFinalOnly) "تفعيل مسار الفصل الأخير فقط 🔓" else "تفعيل القسم 🔓",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = BentoPrimary
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()).fillMaxWidth()
            ) {
                if (isFinalOnly) {
                    Text(
                        text = uiT("⭐ رسالة الاشتراك:\nقيمة تفعيل مسار (استخدام الفصل الأخير فقط) هي 200 أوقية جديدة للقسم.\nيرجى التواصل مع مدير الأقسام لتفعيل هذه الميزة."),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = BentoText
                    )

                    // Comparison info box only for Final Term Only
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4).copy(alpha = 0.6f)),
                        border = BorderStroke(1.dp, Color(0xFFFBC02D).copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            BiText(ar = uiT("💡 توضيح الفرق بين خياري الفصل الأخير:"), fr = BiFr.of("💡 توضيح الفرق بين خياري الفصل الأخير:"), fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Color(0xFFE65100))
                            BiText(ar = uiT("• الفصل الثالث العادي: لرصد جميع مواد الفصل 3 بالاعتماد على نقاط الفصول السابقة لحساب المعدل السنوي."), fr = BiFr.of("• الفصل الثالث العادي: لرصد جميع مواد الفصل 3 بالاعتماد على نقاط الفصول السابقة لحساب المعدل السنوي."), fontSize = 10.5.sp, color = Color(0xFF37474F))
                            BiText(ar = uiT("• الفصل الأخير فقط ⭐: لرصد مواد الفصل الأخير فقط مع إدخال معدلي ف1 وف2 مباشرة."), fr = BiFr.of("• الفصل الأخير فقط ⭐: لرصد مواد الفصل الأخير فقط مع إدخال معدلي ف1 وف2 مباشرة."), fontSize = 10.5.sp, color = Color(0xFF37474F))
                            BiText(ar = uiT("• ملاحظة: لا يمكن تفعيل الخيارين معاً لنفس القسم في الفصل الأخير، وتفعيل أحدهما يلغي الآخر تلقائياً."), fr = BiFr.of("• ملاحظة: لا يمكن تفعيل الخيارين معاً لنفس القسم في الفصل الأخير، وتفعيل أحدهما يلغي الآخر تلقائياً."), fontSize = 10.sp, color = Color(0xFFD84315), fontWeight = FontWeight.Medium)
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E5F5).copy(alpha = 0.45f)),
                        border = BorderStroke(1.dp, BentoPrimary.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("🏷️", fontSize = 16.sp)
                                BiText(ar = uiT("أسعار تفعيل فصول القسم:"), fr = BiFr.of("أسعار تفعيل فصول القسم:"), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BentoPrimary)
                            }
                            BiText(ar = uiT("• الفصل الأول: مجاني دائماً وبدون قفل 🎁"), fr = BiFr.of("• الفصل الأول: مجاني دائماً وبدون قفل 🎁"), fontSize = 12.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                            BiText(ar = uiT("• تفعيل الفصل الثاني: 190 أوقية جديدة"), fr = BiFr.of("• تفعيل الفصل الثاني: 190 أوقية جديدة"), fontSize = 12.sp, color = BentoText, fontWeight = FontWeight.Medium)
                            BiText(ar = uiT("• تفعيل الفصل الثالث: 190 أوقية جديدة"), fr = BiFr.of("• تفعيل الفصل الثالث: 190 أوقية جديدة"), fontSize = 12.sp, color = BentoText, fontWeight = FontWeight.Medium)
                            BiText(ar = uiT("• تفعيل جميع فصول السنة معاً: 350 أوقية جديدة"), fr = BiFr.of("• تفعيل جميع فصول السنة معاً: 350 أوقية جديدة"), fontSize = 12.5.sp, color = BentoPrimary, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                Text(
                    text = uiT("اضغط على زر تواصل على الواتساب الموضح بالأسفل وسيتم توجيهك مباشرة وتجهيز بيانات تفعيل الاشتراك تلقائياً."),
                    style = MaterialTheme.typography.bodySmall,
                    color = BentoPrimaryDesc
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = BentoLightLavender.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BentoGrayOutline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = uiTf("📧 البريد: {0}", email), style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(text = uiTf("🏫 القسم: {0}", className), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        val displayedTargetTerm = if (selectedPlan == "full") "جميع فصول السنة (الثاني والثالث)" else targetTermName
                        if (!displayedTargetTerm.isNullOrBlank()) {
                            Text(text = uiTf("📚 الفصل المراد تفعيله: {0}", displayedTargetTerm), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = BentoPrimary)
                        }

                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, BentoPrimary.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    BiText(ar = uiT("🔑 رقم القسم الفريد (الكود):"), fr = BiFr.of("🔑 رقم القسم الفريد (الكود):"), fontSize = 10.sp, color = BentoPrimaryDesc, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "$classId",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        color = BentoPrimary,
                                        textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(classId.toString()))
                                        android.widget.Toast.makeText(context, com.example.ui.utils.uiT("تم نسخ رقم القسم الفريد ($classId) بنجاح! 📋"), android.widget.Toast.LENGTH_SHORT).show()
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "نسخ", modifier = Modifier.size(14.dp), tint = BentoPrimary)
                                        BiText(ar = uiT("نسخ الكود 📋"), fr = BiFr.of("نسخ الكود 📋"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BentoPrimary)
                                    }
                                }
                            }
                        }
                    }
                }

                if (termId == 2 && !isFinalOnly) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, BentoPrimary.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BiText(ar = uiT("اختر نوع الاشتراك:"), fr = BiFr.of("اختر نوع الاشتراك:"), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BentoPrimary)

                            // الخيار الأول
                            Surface(
                                onClick = { selectedPlan = "single" },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selectedPlan == "single") BentoPrimary.copy(alpha = 0.08f) else Color.Transparent,
                                border = BorderStroke(
                                    width = if (selectedPlan == "single") 1.5.dp else 1.dp,
                                    color = if (selectedPlan == "single") BentoPrimary else Color.LightGray.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    androidx.compose.material3.RadioButton(
                                        selected = selectedPlan == "single",
                                        onClick = { selectedPlan = "single" },
                                        colors = androidx.compose.material3.RadioButtonDefaults.colors(
                                            selectedColor = BentoPrimary
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    BiText(ar = uiT("الفصل الثاني فقط (190 أوقية)"), fr = BiFr.of("الفصل الثاني فقط (190 أوقية)"), fontSize = 12.sp, fontWeight = if (selectedPlan == "single") FontWeight.Bold else FontWeight.Medium, color = if (selectedPlan == "single") BentoPrimary else BentoText)
                                }
                            }

                            // الخيار الثاني
                            Surface(
                                onClick = { selectedPlan = "full" },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selectedPlan == "full") BentoPrimary.copy(alpha = 0.08f) else Color.Transparent,
                                border = BorderStroke(
                                    width = if (selectedPlan == "full") 1.5.dp else 1.dp,
                                    color = if (selectedPlan == "full") BentoPrimary else Color.LightGray.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    androidx.compose.material3.RadioButton(
                                        selected = selectedPlan == "full",
                                        onClick = { selectedPlan = "full" },
                                        colors = androidx.compose.material3.RadioButtonDefaults.colors(
                                            selectedColor = BentoPrimary
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    BiText(ar = uiT("جميع فصول السنة - الثاني والثالث (350 أوقية)"), fr = BiFr.of("جميع فصول السنة - الثاني والثالث (350 أوقية)"), fontSize = 12.sp, fontWeight = if (selectedPlan == "full") FontWeight.Bold else FontWeight.Medium, color = if (selectedPlan == "full") BentoPrimary else BentoText)
                                }
                            }
                        }
                    }
                }
                com.example.ui.utils.ActivationSendStatus(sending = sendingRequest, error = sendError)
            }
        },
        confirmButton = {
            Button(
                enabled = !sendingRequest,
                onClick = {
                    val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    val currentUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
                    val requestDoc = mapOf(
                        "requestId" to requestId,
                        "userId" to currentUid,
                        "classId" to classId,
                        "termId" to termId,
                        "status" to "pending",
                        "createdAt" to System.currentTimeMillis(),
                        "className" to className,
                        "wilaya" to wilaya,
                        "moughataa" to moughataa,
                        "termName" to (targetTermName ?: "الفصل الثاني"),
                        "email" to email
                    )
                    com.example.ui.utils.ActivationRequestSender.send(
                        context = context,
                        docRef = db.collection("activation_requests").document(requestId),
                        data = requestDoc,
                        onSending = { sendingRequest = it; if (it) sendError = null },
                        onSuccess = {
                            try {
                                MyRequestsStore.add(
                                    context, currentUid,
                                    MyRequestRecord(
                                        id = requestId, kind = "class", createdAt = System.currentTimeMillis(), status = "pending",
                                        title = "تفعيل بالطريقة القديمة (واتساب)",
                                        lines = listOf("$className" + (if (wilaya.isNotBlank()) " · $wilaya" else "") + ": " + (targetTermName ?: "الفصل الثاني")),
                                        amountDue = 0, grossAmount = 0, freeCount = 0, walletName = "", txnId = "",
                                        retry = listOf(classId),
                                        retryPlan = if (selectedPlan == "full") "full" else if (termId == 4) "final" else if (termId == 3) "s3" else "s2"
                                    )
                                )
                            } catch (_: Throwable) {}
                            try {
                                val encodedMessage = android.net.Uri.encode(messageText)
                                val url = "https://api.whatsapp.com/send?phone=22237786585&text=$encodedMessage"
                                context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)))
                            } catch (e: Exception) {
                                android.widget.Toast.makeText(context, com.example.ui.utils.uiT("تم إرسال الطلب، لكن لم نتمكن من فتح الواتساب. تأكد من توفر التطبيق على جهازك."), android.widget.Toast.LENGTH_LONG).show()
                            }
                            onDismiss()
                        },
                        onFail = { msg -> sendError = msg; android.widget.Toast.makeText(context, com.example.ui.utils.uiT(msg), android.widget.Toast.LENGTH_LONG).show() }
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF25D366),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = "WhatsApp",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                BiTextA(ar = uiT(if (sendingRequest) "جاري إرسال الطلب..." else "تواصل على الواتساب"), fr = BiFr.of(if (sendingRequest) "جاري إرسال الطلب..." else "تواصل على الواتساب"), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                BiTextA(ar = uiT("إلغاء"), fr = BiFr.of("إلغاء"), color = Color.Gray)
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)

// ==========================================
// ABOUT APP SCREEN (صفحة حول التطبيق ودليل الاستخدام)
// ==========================================
@Composable
fun AboutAppScreen(
    appLanguage: String = "ar"
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. App Banner & Identity Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(76.dp),
                        shape = CircleShape,
                        color = BentoPrimary.copy(alpha = 0.1f)
                    ) {
                        Image(
                            painter = painterResource(id = com.example.R.drawable.teacher_logo),
                            contentDescription = "App Logo",
                            modifier = Modifier
                                .padding(8.dp)
                                .clip(CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    BiText(ar = uiT("دفتر المعلم - Teacher Notebook"), fr = BiFr.of("دفتر المعلم - Teacher Notebook"), fontWeight = FontWeight.Black, fontSize = 18.sp, color = BentoText)
                    BiText(ar = uiT("الإصدار المطور (2026 - 2027)"), fr = BiFr.of("الإصدار المطور (2026 - 2027)"), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BentoPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = uiT("تطبيق ذكي وشامل مخصص للمعلمين لإدارة الأقسام المدرسية، رصد الدرجات، وحساب المعدلات والنتائج السنوية بدقة، مع حفظ تلقائي للبيانات في Google Drive وإمكانيات الطباعة المباشرة."),
                        fontSize = 11.5.sp,
                        textAlign = TextAlign.Center,
                        color = BentoPrimaryDesc,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        // دليل عمل المعلم خلال السنة
        item {
            val guideFr = com.example.ui.utils.AppLocalization.lang == "fr"
            // النوع: T عنوان، S عنوان فرعي، H مرحلة، G صفحة، I بند، J بند فرعي، N ملاحظة
            var guideTab by remember { mutableStateOf("T") }
            val teacherGuide = listOf(
                Triple("T", "📋 عمل المعلم", "📋 Le travail de l'enseignant"),
                Triple("S", "لسنة دراسية ناجحة تربويًا وإداريًا", "Pour une année scolaire réussie sur le plan pédagogique et administratif"),
                Triple("H", "🌱 أولًا: افتتاح السنة", "🌱 1. Ouverture de l'année"),
                Triple("G", "1️⃣ 👥 صفحة الطلاب", "1️⃣ 👥 Page des élèves"),
                Triple("I", "✏️ تسجيل معلومات التلاميذ", "✏️ Inscrire les informations des élèves"),
                Triple("I", "📥 سحب دفاتر المعلم واللوائح اللازمة، ومنها ثلاثة دفاتر أساسية:", "📥 Exporter les cahiers et listes nécessaires, dont trois cahiers essentiels :"),
                Triple("J", "🗂️ دفتر الغياب: لإدراج الغياب اليومي للتلاميذ", "🗂️ Cahier d'absences : pour saisir les absences quotidiennes des élèves"),
                Triple("J", "📓 دفتر التحضير: لتحضير دروس المعلم، ويوقّعه المدير والمفتش في زياراتهما", "📓 Cahier de préparation : pour préparer les leçons ; le directeur et l'inspecteur le signent lors de leurs visites"),
                Triple("J", "📘 دفتر المتابعة: لإجراء تقييمات الكفايات، وتدوين الحلول المتخذة لعلاج من لم يكتسبوها، ويوقّعه المدير والمفتش في زياراتهما", "📘 Cahier de suivi : pour évaluer les compétences et noter les solutions de remédiation pour ceux qui ne les ont pas acquises ; le directeur et l'inspecteur le signent lors de leurs visites"),
                Triple("G", "2️⃣ 🕒 صفحة الجدول الزمني", "2️⃣ 🕒 Page de l'emploi du temps"),
                Triple("I", "📥 سحب الجدول الزمني الخاص بالمعلم", "📥 Exporter l'emploi du temps de l'enseignant"),
                Triple("H", "📚 ثانيًا: مواصلة التدريس", "📚 2. Poursuite de l'enseignement"),
                Triple("G", "3️⃣ 🗓️ صفحة التخطيط السنوي", "3️⃣ 🗓️ Page de la planification annuelle"),
                Triple("I", "🎯 التدريس وفق البرنامج السنوي لمفتشية التعليم الأساسي", "🎯 Enseigner selon le programme annuel de l'inspection de l'enseignement fondamental"),
                Triple("I", "📖 أسابيع التدريس: تحضير الدروس وتقديمها", "📖 Semaines d'enseignement : préparer et donner les leçons"),
                Triple("I", "🔄 أسابيع الإدماج والتقويم والعلاج:", "🔄 Semaines d'intégration, d'évaluation et de remédiation :"),
                Triple("J", "✅ إجراء تقويمات للكفايات المنتهية وإدراجها في دفتر المتابعة", "✅ Évaluer les compétences terminées et les saisir dans le cahier de suivi"),
                Triple("J", "🩹 علاج من لم يكتسبوا الكفايات", "🩹 Remédiation pour ceux qui n'ont pas acquis les compétences"),
                Triple("J", "🧩 تقديم دروس الإدماج", "🧩 Donner les leçons d'intégration"),
                Triple("I", "📝 أسابيع الامتحانات: إجراء الامتحانات واستخدام صفحة النتائج", "📝 Semaines d'examens : faire passer les examens et utiliser la page des résultats"),
                Triple("H", "🏁 ثالثًا: رصد النتائج وتسليمها (في كل فصل)", "🏁 3. Saisie et remise des résultats (à chaque trimestre)"),
                Triple("G", "4️⃣ 📊 صفحة النتائج", "4️⃣ 📊 Page des résultats"),
                Triple("I", "✅ إدراج نتائج جميع التلاميذ في كل المواد", "✅ Saisir les résultats de tous les élèves dans toutes les matières"),
                Triple("G", "5️⃣ 🧾 صفحة الكشوف", "5️⃣ 🧾 Page des relevés"),
                Triple("I", "عند اكتمال إدراج نتائج جميع المواد لجميع التلاميذ، يسحب المعلم:", "Une fois les résultats de toutes les matières saisis pour tous les élèves, l'enseignant exporte :"),
                Triple("J", "📄 كشوف النقاط (بالحجم الذي يراه مناسبًا)", "📄 Les relevés de notes (au format qu'il juge adapté)"),
                Triple("J", "📑 لائحة النتائج التفصيلية", "📑 La liste détaillée des résultats"),
                Triple("J", "🤝 ثم يسلّمها إلى الإدارة", "🤝 Puis il les remet à l'administration"),
                Triple("N", "🔁 تتكرر المراحل الثانية والثالثة في الفصل الثاني.", "🔁 Les étapes 2 et 3 se répètent au deuxième trimestre."),
                Triple("N", "🎓 في الفصل الثالث (آخر السنة): يسلّم المعلم أيضًا لائحة المعدلات السنوية مع الكشوف ولائحة النتائج التفصيلية", "🎓 Au troisième trimestre (fin d'année) : l'enseignant remet aussi la liste des moyennes annuelles avec les relevés et la liste détaillée des résultats")
            )
            val directorGuide = listOf(
                Triple("T", "🧑‍💼 عمل المدير", "🧑‍💼 Le travail du directeur"),
                Triple("S", "لسنة دراسية ناجحة تربويًا وإداريًا", "Pour une année scolaire réussie sur le plan pédagogique et administratif"),
                Triple("H", "🌱 أولًا: بداية السنة", "🌱 1. Début de l'année"),
                Triple("I", "📥 سحب دفاتر الإدارة لتسجيل المعلومات الإدارية للعام الدراسي", "📥 Exporter les cahiers de l'administration pour enregistrer les informations administratives de l'année scolaire"),
                Triple("I", "🏫 إنشاء الأقسام وتسجيل معلومات تلاميذ جميع الأقسام", "🏫 Créer les classes et enregistrer les informations des élèves de toutes les classes"),
                Triple("I", "📤 إرسال لوائح التلاميذ إلى المعلمين، وفيها المعلومات الأساسية التي يحتاجونها، مثل الاسم والرقم المدرسي اللذين يظهران في كشوف الدرجات، والملاحظات الصحية إن وجدت", "📤 Envoyer aux enseignants les listes d'élèves contenant les informations de base dont ils ont besoin, comme le nom et le numéro scolaire qui apparaissent dans les relevés de notes, ainsi que les remarques de santé le cas échéant"),
                Triple("I", "📝 سحب سجلات معلمي الفرنسية وتسليمها لهم لملء خانات النتائج، ثم تعود إلى الإدارة ليسجّلها معلم العربية في كشوف القسم", "📝 Exporter les registres des enseignants de français et les leur remettre pour remplir les cases de résultats, puis les rapporter à l'administration afin que l'enseignant d'arabe les saisisse dans les relevés de la classe"),
                Triple("I", "📲 يرفع المعلم لائحة التلاميذ التي وصلته من الإدارة في صفحة «الطلاب»، ويدرج نتائجه عليها", "📲 L'enseignant importe la liste d'élèves reçue de l'administration dans la page «Élèves» et y saisit ses résultats"),
                Triple("H", "🏁 ثانيًا: نهاية كل فصل", "🏁 2. Fin de chaque trimestre"),
                Triple("I", "✅ عند اكتمال الكشوف يسحب كل معلم كشوف قسمه ويوقّعها ويسلّمها إلى الإدارة", "✅ Une fois les relevés complets, chaque enseignant exporte les relevés de sa classe, les signe et les remet à l'administration"),
                Triple("I", "🖋️ تضع الإدارة عليها الختم والتوقيع قبل توزيعها على التلاميذ", "🖋️ L'administration y appose le cachet et la signature avant la distribution aux élèves"),
                Triple("N", "🔁 يتكرر ذلك عند كل فصل دراسي.", "🔁 Cela se répète à chaque trimestre.")
            )
            val guide = if (guideTab == "D") directorGuide else teacherGuide
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple("T", "📋 عمل المعلم", "📋 Travail de l'enseignant"),
                    Triple("D", "🧑‍💼 عمل المدير", "🧑‍💼 Travail du directeur")
                ).forEach { (k, ar, fr) ->
                    val sel = guideTab == k
                    Button(
                        onClick = { guideTab = k },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (sel) BentoPrimary else BentoPrimary.copy(alpha = 0.12f),
                            contentColor = if (sel) Color.White else BentoPrimary
                        )
                    ) {
                        Text(if (guideFr) fr else ar, fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center, maxLines = 2)
                    }
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    guide.forEach { (k, ar, fr) ->
                        val t = if (guideFr) fr else ar
                        when (k) {
                            "T" -> Text(t, fontWeight = FontWeight.Black, fontSize = 18.sp, color = BentoText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            "S" -> Text(t, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BentoPrimary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp))
                            "H" -> Surface(shape = RoundedCornerShape(10.dp), color = BentoPrimary.copy(alpha = 0.12f), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                                Text(t, fontWeight = FontWeight.Black, fontSize = 14.sp, color = BentoPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                            "G" -> Text(t, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BentoText, modifier = Modifier.padding(top = 4.dp))
                            "I" -> Text(t, fontSize = 12.5.sp, color = BentoPrimaryDesc, lineHeight = 18.sp, modifier = Modifier.padding(start = 12.dp))
                            "J" -> Text(t, fontSize = 12.sp, color = BentoPrimaryDesc, lineHeight = 17.sp, modifier = Modifier.padding(start = 28.dp))
                            else -> Text(t, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = BentoText, lineHeight = 18.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }
            }
        }

        item {
            Button(
                onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = android.net.Uri.parse("mailto:devyedali@gmail.com")
                            putExtra(Intent.EXTRA_SUBJECT, "اقتراح / ملاحظة - تطبيقي المدرسي")
                        }
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, com.example.ui.utils.uiT("لا يوجد تطبيق بريد على هذا الهاتف. راسلنا على: devyedali@gmail.com"), Toast.LENGTH_LONG).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("✉️ التواصل مع المطور (لإضافة مزايا أو أي خدمات تخدم المعلم)\nأو إبداء أي ملاحظات لعرضها على فريق إدارة التطبيق", fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
            }
        }

        // 2. Official Social Channels (قناة الواتساب وصفحة الفيسبوك)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BiText(ar = uiT("📢 التواصل والقنوات الرسمية للتطبيق"), fr = BiFr.of("📢 التواصل والقنوات الرسمية للتطبيق"), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = BentoText)
                    BiText(ar = uiT("انضم إلى مجتمع المعلمين وتابع الإعلانات والتحديثات مباشرة:"), fr = BiFr.of("انضم إلى مجتمع المعلمين وتابع الإعلانات والتحديثات مباشرة:"), fontSize = 11.5.sp, color = BentoPrimaryDesc)

                    // WhatsApp Channel Button
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://whatsapp.com/channel/0029Vb8xtQ80AgWAQMnIao1C"))
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, com.example.ui.utils.uiT("تعذر فتح الرابط"), Toast.LENGTH_SHORT).show()
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                        border = BorderStroke(1.dp, Color(0xFF2E7D32))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = com.example.R.drawable.ic_whatsapp),
                                contentDescription = "WhatsApp Channel",
                                modifier = Modifier.size(32.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                BiText(ar = uiT("قناة الواتساب الرسمية 💬"), fr = BiFr.of("قناة الواتساب الرسمية 💬"), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1B5E20))
                                BiText(ar = uiT("اضغط للانضمام ومتابعة جديد التحديثات والإرشادات"), fr = BiFr.of("اضغط للانضمام ومتابعة جديد التحديثات والإرشادات"), fontSize = 10.5.sp, color = Color(0xFF2E7D32))
                            }
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // TikTok Channel Button
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.tiktok.com/@dm625302?_r=1&_t=ZS-9Cbc1tN33sf"))
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, com.example.ui.utils.uiT("تعذر فتح الرابط"), Toast.LENGTH_SHORT).show()
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F1F1)),
                        border = BorderStroke(1.dp, Color(0xFF111111))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = com.example.R.drawable.ic_tiktok),
                                contentDescription = "TikTok Channel",
                                modifier = Modifier.size(32.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                BiText(ar = uiT("قناة التيك توك الرسمية 🎵"), fr = BiFr.of("قناة التيك توك الرسمية 🎵"), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF111111))
                                BiText(ar = uiT("اضغط لمتابعة الفيديوهات القصيرة والشروحات والتحديثات"), fr = BiFr.of("اضغط لمتابعة الفيديوهات القصيرة والشروحات والتحديثات"), fontSize = 10.5.sp, color = Color(0xFF333333))
                            }
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = Color(0xFF111111),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Facebook Page Button
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/share/1D9F6VUWDY/"))
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, com.example.ui.utils.uiT("تعذر فتح الرابط"), Toast.LENGTH_SHORT).show()
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
                        border = BorderStroke(1.dp, Color(0xFF1565C0))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = com.example.R.drawable.ic_facebook),
                                contentDescription = "Facebook Page",
                                modifier = Modifier.size(32.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                BiText(ar = uiT("صفحة الفيسبوك الرسمية 👍"), fr = BiFr.of("صفحة الفيسبوك الرسمية 👍"), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0D47A1))
                                BiText(ar = uiT("اضغط للمتابعة والتواصل وطرح المقترحات والأسئلة"), fr = BiFr.of("اضغط للمتابعة والتواصل وطرح المقترحات والأسئلة"), fontSize = 10.5.sp, color = Color(0xFF1565C0))
                            }
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = Color(0xFF1565C0),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // YouTube Channel Button
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://youtube.com/@devyedali?si=5gxsOaP5eyYMhkQz"))
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, com.example.ui.utils.uiT("تعذر فتح الرابط"), Toast.LENGTH_SHORT).show()
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        border = BorderStroke(1.dp, Color(0xFFD32F2F))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = com.example.R.drawable.ic_youtube),
                                contentDescription = "YouTube Channel",
                                modifier = Modifier.size(32.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                BiText(ar = uiT("قناة اليوتيوب الرسمية 🎥"), fr = BiFr.of("قناة اليوتيوب الرسمية 🎥"), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFB71C1C))
                                BiText(ar = uiT("اضغط لمتابعة الشروحات والتحديثات والفيديوهات التوضيحية"), fr = BiFr.of("اضغط لمتابعة الشروحات والتحديثات والفيديوهات التوضيحية"), fontSize = 10.5.sp, color = Color(0xFFC62828))
                            }
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = Color(0xFFC62828),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    // Telegram Channel Button
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/diftar_moualim"))
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, com.example.ui.utils.uiT("تعذر فتح الرابط"), Toast.LENGTH_SHORT).show()
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE1F5FE)),
                        border = BorderStroke(1.dp, Color(0xFF0288D1))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = com.example.R.drawable.ic_telegram),
                                contentDescription = "Telegram Channel",
                                modifier = Modifier.size(32.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                BiText(ar = uiT("قناة التلغرام الرسمية ✈️"), fr = BiFr.of("قناة التلغرام الرسمية ✈️"), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF01579B))
                                BiText(ar = uiT("اضغط للانضمام ومتابعة الإعلانات والملفات والتحديثات"), fr = BiFr.of("اضغط للانضمام ومتابعة الإعلانات والملفات والتحديثات"), fontSize = 10.5.sp, color = Color(0xFF0288D1))
                            }
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = Color(0xFF0288D1),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    // Official Website Button
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://diftar-almoaalim.web.app/"))
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, com.example.ui.utils.uiT("تعذر فتح الرابط"), Toast.LENGTH_SHORT).show()
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E5F5)),
                        border = BorderStroke(1.dp, Color(0xFF7B1FA2))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(32.dp),
                                shape = CircleShape,
                                color = Color(0xFF7B1FA2).copy(alpha = 0.15f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("🌐", fontSize = 18.sp)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                BiText(ar = uiT("موقع التطبيق الرسمي 🌐"), fr = BiFr.of("موقع التطبيق الرسمي 🌐"), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF4A148C))
                                Text(
                                    text = "https://diftar-almoaalim.web.app",
                                    fontSize = 10.5.sp,
                                    color = Color(0xFF7B1FA2)
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = Color(0xFF7B1FA2),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SingleRequestActivationView(
    requestId: String,
    viewModel: TeacherViewModel,
    currentUser: com.google.firebase.auth.FirebaseUser?,
    onClose: () -> Unit
) {
    if (requestId.contains("_pay_")) {
        AdminBulkRequestView(requestId = requestId, viewModel = viewModel, onClose = onClose)
        return
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    val isAdmin = currentUser?.email?.trim()?.lowercase() == "elyedalimoctar@gmail.com"

    Scaffold(
        topBar = {
            androidx.compose.material3.TopAppBar(
                title = {
                    BiText(ar = uiT("طلب تفعيل ذكي 🔓"), fr = BiFr.of("طلب تفعيل ذكي 🔓"), fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color.White)
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = Color.White
                        )
                    }
                },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = BentoPrimary
                )
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (!isAdmin) {
                // Not Admin Screen
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BentoGrayOutline, RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFEBEE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color.Red,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Text(
                            text = uiT("تنبيه الصلاحيات ⛔"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = Color.Red
                        )

                        Text(
                            text = uiT("هذا الرابط مخصص لمدير الأقسام فقط.\nيرجى تسجيل الدخول بحساب المشرف الرئيسي للتمكن من التفعيل."),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = BentoPrimaryDesc,
                            lineHeight = 22.sp
                        )

                        Button(
                            onClick = onClose,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            BiTextA(ar = uiT("العودة إلى التطبيق 🏠"), fr = BiFr.of("العودة إلى التطبيق 🏠"), fontWeight = FontWeight.Black)
                        }
                    }
                }
            } else {
                // Admin Flow
                var requestData by remember { mutableStateOf<Map<String, Any>?>(null) }
                var isLoading by remember { mutableStateOf(true) }
                var errorMessage by remember { mutableStateOf<String?>(null) }
                var isActivating by remember { mutableStateOf(false) }

                var actionMessage by remember { mutableStateOf<String?>(null) }
                var reloadKey by remember { mutableStateOf(0) }
                val activationScope = rememberCoroutineScope()

                // تحميل الطلب مع إعادة محاولة تلقائية (مناسب للشبكات الضعيفة)
                LaunchedEffect(requestId, reloadKey) {
                    isLoading = true
                    errorMessage = null
                    val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    val doc = com.example.data.net.FirestoreRetry.getDoc(
                        db.collection("activation_requests").document(requestId)
                    )
                    if (doc == null) {
                        errorMessage = "📶 الاتصال ضعيف: تعذّر تحميل تفاصيل الطلب بعد عدة محاولات. تأكد من الشبكة ثم اضغط «إعادة المحاولة»."
                    } else if (doc.exists()) {
                        requestData = doc.data
                    } else {
                        errorMessage = "📶 لم يُعثر على هذا الطلب. قد يكون المرسل في منطقة ضعيفة الشبكة ولم يصل طلبه بعد، أو أنه منتهي. اضغط «إعادة المحاولة» بعد قليل."
                    }
                    isLoading = false
                }

                if (isLoading) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = BentoSecondary)
                        BiText(ar = uiT("جاري تحميل تفاصيل طلب التفعيل..."), fr = BiFr.of("جاري تحميل تفاصيل طلب التفعيل..."), color = BentoPrimaryDesc, fontSize = 14.sp)
                    }
                } else if (errorMessage != null && requestData == null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BentoGrayOutline, RoundedCornerShape(24.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color.Red,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = uiT("خطأ في المعالجة ⚠️"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.Red
                            )
                            Text(
                                text = errorMessage ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = BentoPrimaryDesc
                            )
                            if (errorMessage?.startsWith("📶") == true) {
                                Button(
                                    onClick = { reloadKey++ },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BentoSecondary),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    BiTextA(ar = uiT("إعادة المحاولة 🔄"), fr = BiFr.of("إعادة المحاولة 🔄"), fontWeight = FontWeight.Bold)
                                }
                            }
                            Button(
                                onClick = onClose,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                BiTextA(ar = uiT("إغلاق والعودة 🏠"), fr = BiFr.of("إغلاق والعودة 🏠"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    val className = requestData?.get("className") as? String ?: "غير محدد"
                    val teacherEmail = requestData?.get("email") as? String ?: "غير محدد"
                    val reqWilaya = (requestData?.get("wilaya") as? String)?.trim().orEmpty()
                    val reqMoughataa = (requestData?.get("moughataa") as? String)?.trim().orEmpty()
                    val requestedTerm = requestData?.get("termName") as? String ?: "غير محدد"
                    val requestIdParts = requestId.split("_")
                    val isFullYearRequest = (requestIdParts.size >= 2 && requestIdParts[requestIdParts.size - 2] == "23") ||
                        ((requestData?.get("termId") as? Number)?.toInt() == 23)
                    val displayedTerm = if (isFullYearRequest) "جميع فصول السنة (الفصلان الثاني والثالث)" else requestedTerm
                    val status = requestData?.get("status") as? String ?: "pending"
                    val createdAt = requestData?.get("createdAt") as? Long ?: 0L

                    val dateStr = if (createdAt > 0L) {
                        val sdf = java.text.SimpleDateFormat("yyyy/MM/dd hh:mm a", java.util.Locale.getDefault())
                        sdf.format(java.util.Date(createdAt))
                    } else {
                        "-"
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BentoGrayOutline, RoundedCornerShape(24.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = uiT("تفاصيل طلب التفعيل 📄"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = BentoPrimary
                            )

                            HorizontalDivider(color = BentoGrayOutline.copy(alpha = 0.5f))

                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    BiText(ar = uiT("بريد المعلم:"), fr = BiFr.of("بريد المعلم:"), fontWeight = FontWeight.Bold, color = BentoPrimaryDesc, fontSize = 14.sp)
                                    Text(teacherEmail, fontWeight = FontWeight.Medium, color = BentoPrimary, fontSize = 14.sp)
                                }
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    BiText(ar = uiT("اسم القسم:"), fr = BiFr.of("اسم القسم:"), fontWeight = FontWeight.Bold, color = BentoPrimaryDesc, fontSize = 14.sp)
                                    Text(className, fontWeight = FontWeight.Medium, color = BentoPrimary, fontSize = 14.sp)
                                }
                                if (reqWilaya.isNotBlank()) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        BiText(ar = uiT("الولاية:"), fr = BiFr.of("الولاية:"), fontWeight = FontWeight.Bold, color = BentoPrimaryDesc, fontSize = 14.sp)
                                        Text(reqWilaya, fontWeight = FontWeight.Medium, color = BentoPrimary, fontSize = 14.sp)
                                    }
                                }
                                if (reqMoughataa.isNotBlank()) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        BiText(ar = uiT("المقاطعة:"), fr = BiFr.of("المقاطعة:"), fontWeight = FontWeight.Bold, color = BentoPrimaryDesc, fontSize = 14.sp)
                                        Text(reqMoughataa, fontWeight = FontWeight.Medium, color = BentoPrimary, fontSize = 14.sp)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    BiText(ar = uiT("الفصل المطلوب:"), fr = BiFr.of("الفصل المطلوب:"), fontWeight = FontWeight.Bold, color = BentoPrimaryDesc, fontSize = 14.sp)
                                    Text(displayedTerm, fontWeight = FontWeight.Medium, color = BentoPrimary, fontSize = 14.sp)
                                }
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    BiText(ar = uiT("تاريخ الطلب:"), fr = BiFr.of("تاريخ الطلب:"), fontWeight = FontWeight.Bold, color = BentoPrimaryDesc, fontSize = 14.sp)
                                    Text(dateStr, fontWeight = FontWeight.Medium, color = BentoPrimary, fontSize = 14.sp)
                                }
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    BiText(ar = uiT("حالة الطلب:"), fr = BiFr.of("حالة الطلب:"), fontWeight = FontWeight.Bold, color = BentoPrimaryDesc, fontSize = 14.sp)
                                    val isPending = status == "pending"
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isPending) Color(0xFFFFF3E0) else Color(0xFFE8F5E9))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (isPending) "قيد الانتظار ⏳" else "مكتمل ومفعّل ✅",
                                            fontWeight = FontWeight.Bold,
                                            color = if (isPending) Color(0xFFE65100) else Color(0xFF2E7D32),
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            if (status == "pending") {
                                if (actionMessage != null) {
                                    Text(
                                        text = actionMessage ?: "",
                                        color = Color(0xFFB71C1C),
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                                    )
                                }
                                Button(
                                    onClick = {
                                        isActivating = true
                                        actionMessage = null
                                        val tId = requestData?.get("userId") as? String ?: ""
                                        val cId = (requestData?.get("classId") as? Number)?.toLong() ?: 0L
                                        if (tId.isBlank() || cId == 0L) {
                                            isActivating = false
                                            actionMessage = "⚠️ بيانات الطلب ناقصة (المستخدم أو القسم). لا يمكن التفعيل من هذا الرابط؛ فعّله من قائمة طلبات التفعيل."
                                            return@Button
                                        }
                                        val termId = when (val t = requestData?.get("termId")) {
                                            is Long -> t.toInt()
                                            is Int -> t
                                            is Double -> t.toInt()
                                            else -> 2
                                        }

                                        // التفعيل آمن للتكرار (يضبط الفصل على "مفعّل" ولا يبدّله)، لذا نعيد المحاولة عند ضعف الشبكة
                                        activationScope.launch {
                                            var err: String? = "?"
                                            var attempt = 0
                                            while (err != null && attempt < 3) {
                                                attempt++
                                                // النتيجة: "" = نجاح، وأي نص آخر = سبب الفشل
                                                val outcome: String = kotlinx.coroutines.withTimeoutOrNull(25000L) {
                                                    kotlinx.coroutines.suspendCancellableCoroutine<String> { cont ->
                                                        val ok: () -> Unit = { if (cont.isActive) cont.resumeWith(Result.success("")) }
                                                        val ko: (String) -> Unit = { m -> if (cont.isActive) cont.resumeWith(Result.success(m.ifBlank { "فشل" })) }
                                                        if (isFullYearRequest) {
                                                            viewModel.activateAllYearTerms(teacherId = tId, classId = cId, onSuccess = ok, onFailure = ko)
                                                        } else {
                                                            viewModel.toggleClassTermActivation(teacherId = tId, classId = cId, termId = termId, currentTermStatus = false, onSuccess = ok, onFailure = ko)
                                                        }
                                                    }
                                                } ?: "انتهت مهلة الاتصال"
                                                err = if (outcome.isEmpty()) null else outcome
                                                if (err != null && attempt < 3) delay(2000L * attempt)
                                            }

                                            if (err != null) {
                                                isActivating = false
                                                actionMessage = "📶 لم يتأكد التفعيل بسبب ضعف الاتصال. قد يكون التفعيل تمّ فعلًا، فاضغط «تفعيل» مرة أخرى للتأكد (آمن ولا يتكرر)."
                                            } else {
                                                val marked = com.example.data.net.FirestoreRetry.updateDoc(
                                                    com.google.firebase.firestore.FirebaseFirestore.getInstance()
                                                        .collection("activation_requests").document(requestId),
                                                    mapOf("status" to "completed")
                                                )
                                                isActivating = false
                                                val updatedMap = requestData?.toMutableMap() ?: mutableMapOf()
                                                updatedMap["status"] = "completed"
                                                requestData = updatedMap
                                                if (marked) {
                                                    android.widget.Toast.makeText(context, com.example.ui.utils.uiT("تم تفعيل الاشتراك وتحديث الطلب بنجاح! 🎉"), android.widget.Toast.LENGTH_LONG).show()
                                                } else {
                                                    android.widget.Toast.makeText(context, com.example.ui.utils.uiT("✅ تم التفعيل. تعذّر فقط تحديث حالة الرابط بسبب ضعف الشبكة، ولا يؤثر ذلك على المشترك."), android.widget.Toast.LENGTH_LONG).show()
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BentoSecondary),
                                    shape = RoundedCornerShape(12.dp),
                                    enabled = !isActivating
                                ) {
                                    if (isActivating) {
                                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                                    } else {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                            BiTextA(ar = uiT("تفعيل الاشتراك الآن 🔓"), fr = BiFr.of("تفعيل الاشتراك الآن 🔓"), fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                            } else {
                                Button(
                                    onClick = onClose,
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    BiTextA(ar = uiT("تم التفعيل مسبقاً - إغلاق 🏠"), fr = BiFr.of("تم التفعيل مسبقاً - إغلاق 🏠"), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun NotificationsListScreen(
    notifications: List<Map<String, Any>>,
    onClose: () -> Unit,
    onMarkAsRead: (String) -> Unit,
    onMarkAllAsRead: () -> Unit,
    onDeleteAll: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            androidx.compose.material3.TopAppBar(
                title = {
                    BiText(ar = uiT("الإشعارات 🔔"), fr = BiFr.of("الإشعارات 🔔"), fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color.White)
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    if (notifications.any { !(it["read"] as? Boolean ?: false) }) {
                        TextButton(onClick = onMarkAllAsRead) {
                            BiText(ar = uiT("تحديد الكل كمقروء"), fr = BiFr.of("تحديد الكل كمقروء"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                    if (notifications.isNotEmpty()) {
                        TextButton(onClick = onDeleteAll) {
                            BiText(ar = uiT("مسح الكل"), fr = BiFr.of("مسح الكل"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = BentoPrimary
                )
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { paddingValues ->
        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(64.dp)
                    )
                    BiText(ar = uiT("لا توجد إشعارات بعد"), fr = BiFr.of("لا توجد إشعارات بعد"), fontWeight = FontWeight.Bold, color = BentoPrimaryDesc, fontSize = 16.sp)
                }
            }
        } else {
            androidx.compose.foundation.lazy.LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(notifications) { notif ->
                    val notifId = notif["notificationId"] as? String ?: ""
                    val title = notif["title"] as? String ?: ""
                    val message = notif["message"] as? String ?: ""
                    val isRead = notif["read"] as? Boolean ?: false
                    val createdAt = notif["createdAt"]
                    
                    val dateStr = if (createdAt is com.google.firebase.Timestamp) {
                        val sdf = java.text.SimpleDateFormat("yyyy/MM/dd hh:mm a", java.util.Locale.getDefault())
                        sdf.format(createdAt.toDate())
                    } else if (createdAt is Long && createdAt > 0L) {
                        val sdf = java.text.SimpleDateFormat("yyyy/MM/dd hh:mm a", java.util.Locale.getDefault())
                        sdf.format(java.util.Date(createdAt))
                    } else {
                        "-"
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (!isRead) {
                                    onMarkAsRead(notifId)
                                }
                            }
                            .border(
                                width = 1.dp,
                                color = if (isRead) BentoGrayOutline else BentoSecondary.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(16.dp)
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isRead) Color.White else BentoSecondary.copy(alpha = 0.05f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (isRead) Color(0xFFF1F5F9) else BentoSecondary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = if (isRead) Color.Gray else BentoSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = title,
                                        fontWeight = if (isRead) FontWeight.Bold else FontWeight.Black,
                                        fontSize = 14.sp,
                                        color = BentoPrimary
                                    )
                                    if (!isRead) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(BentoSecondary)
                                        )
                                    }
                                }
                                Text(
                                    text = message,
                                    fontSize = 13.sp,
                                    color = BentoPrimaryDesc,
                                    lineHeight = 18.sp
                                )
                                Text(
                                    text = dateStr,
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExchangeRequestApprovalView(
    requestId: String,
    viewModel: TeacherViewModel,
    currentUser: com.google.firebase.auth.FirebaseUser?,
    onClose: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val isAdmin = currentUser?.email?.trim()?.lowercase() == "elyedalimoctar@gmail.com"

    Scaffold(
        topBar = {
            androidx.compose.material3.TopAppBar(
                title = {
                    BiText(ar = uiT("طلب نشر إعلان تبادل 🤝"), fr = BiFr.of("طلب نشر إعلان تبادل 🤝"), fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color.White)
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = Color.White
                        )
                    }
                },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = BentoPrimary
                )
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (!isAdmin) {
                // Not Admin Screen
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BentoGrayOutline, RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFEBEE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color.Red,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Text(
                            text = uiT("تنبيه الصلاحيات ⛔"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = Color.Red
                        )

                        Text(
                            text = uiT("هذا الرابط مخصص لمدير الأقسام فقط للموافقة على نشر إعلان التبادل."),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = BentoPrimaryDesc,
                            lineHeight = 22.sp
                        )

                        Button(
                            onClick = onClose,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            BiTextA(ar = uiT("العودة إلى التطبيق 🏠"), fr = BiFr.of("العودة إلى التطبيق 🏠"), fontWeight = FontWeight.Black)
                        }
                    }
                }
            } else {
                // Admin Flow
                var requestData by remember { mutableStateOf<Map<String, Any>?>(null) }
                var postData by remember { mutableStateOf<Map<String, Any>?>(null) }
                var isLoading by remember { mutableStateOf(true) }
                var errorMessage by remember { mutableStateOf<String?>(null) }
                var isApproving by remember { mutableStateOf(false) }
                var actionMessage by remember { mutableStateOf<String?>(null) }
                var reloadKey by remember { mutableStateOf(0) }
                val approveScope = rememberCoroutineScope()

                LaunchedEffect(requestId, reloadKey) {
                    isLoading = true
                    errorMessage = null
                    val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    val reqDoc = com.example.data.net.FirestoreRetry.getDoc(
                        db.collection("exchange_activation_requests").document(requestId)
                    )
                    if (reqDoc == null) {
                        errorMessage = "📶 الاتصال ضعيف: تعذّر تحميل تفاصيل الطلب بعد عدة محاولات. تأكد من الشبكة ثم اضغط «إعادة المحاولة»."
                    } else if (!reqDoc.exists()) {
                        errorMessage = "📶 لم يُعثر على طلب الموافقة. قد يكون المرسل في منطقة ضعيفة الشبكة ولم يصل طلبه بعد. اضغط «إعادة المحاولة» بعد قليل."
                    } else {
                        val reqData = reqDoc.data
                        val postId = reqData?.get("exchangePostId") as? String ?: ""
                        if (postId.isBlank()) {
                            errorMessage = "معرف الإعلان المرتبط بالطلب غير صالح!"
                        } else {
                            val postDoc = com.example.data.net.FirestoreRetry.getDoc(
                                db.collection("teacher_exchanges").document(postId)
                            )
                            if (postDoc == null) {
                                errorMessage = "📶 الاتصال ضعيف: تعذّر تحميل تفاصيل الإعلان. اضغط «إعادة المحاولة»."
                            } else if (!postDoc.exists()) {
                                errorMessage = "منشور التبادل المرتبط بهذا الطلب غير موجود!"
                            } else {
                                requestData = reqData
                                postData = postDoc.data
                            }
                        }
                    }
                    isLoading = false
                }

                if (isLoading) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = BentoSecondary)
                        BiText(ar = uiT("جاري تحميل تفاصيل طلب الموافقة..."), fr = BiFr.of("جاري تحميل تفاصيل طلب الموافقة..."), color = BentoPrimaryDesc, fontSize = 14.sp)
                    }
                } else if (errorMessage != null && postData == null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BentoGrayOutline, RoundedCornerShape(24.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color.Red,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = uiT("خطأ في المعالجة ⚠️"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.Red
                            )
                            Text(
                                text = errorMessage ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = BentoPrimaryDesc
                            )
                            if (errorMessage?.startsWith("📶") == true) {
                                Button(
                                    onClick = { reloadKey++ },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BentoSecondary),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    BiTextA(ar = uiT("إعادة المحاولة 🔄"), fr = BiFr.of("إعادة المحاولة 🔄"), fontWeight = FontWeight.Bold)
                                }
                            }
                            Button(
                                onClick = onClose,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                BiTextA(ar = uiT("إغلاق والعودة 🏠"), fr = BiFr.of("إغلاق والعودة 🏠"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    val status = requestData?.get("status") as? String ?: "pending"
                    val authorName = postData?.get("authorName") as? String ?: "غير محدد"
                    val authorEmail = postData?.get("authorEmail") as? String ?: "غير محدد"
                    val offerType = postData?.get("offerType") as? String ?: "غير محدد"
                    val specialty = postData?.get("specialty") as? String ?: "غير محدد"
                    val currentWilaya = postData?.get("currentWilaya") as? String ?: "غير محدد"
                    val currentMoughataa = postData?.get("currentMoughataa") as? String ?: "غير محدد"
                    val schoolName = postData?.get("schoolName") as? String ?: "غير محدد"
                    val targetWilayas = postData?.get("targetWilayas") as? String ?: "غير محدد"
                    val postId = requestData?.get("exchangePostId") as? String ?: ""

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BentoGrayOutline, RoundedCornerShape(24.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        androidx.compose.foundation.lazy.LazyColumn(
                            modifier = Modifier.padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                Text(
                                    text = uiT("طلب الموافقة على التبادل 📄"),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Black,
                                    color = BentoPrimary
                                )
                                HorizontalDivider(color = BentoGrayOutline.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 12.dp))
                            }

                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        BiText(ar = uiT("اسم المعلم:"), fr = BiFr.of("اسم المعلم:"), fontWeight = FontWeight.Bold, color = BentoPrimaryDesc, fontSize = 14.sp)
                                        Text(authorName, fontWeight = FontWeight.Medium, color = BentoPrimary, fontSize = 14.sp)
                                    }
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        BiText(ar = uiT("بريد المعلم:"), fr = BiFr.of("بريد المعلم:"), fontWeight = FontWeight.Bold, color = BentoPrimaryDesc, fontSize = 14.sp)
                                        Text(authorEmail, fontWeight = FontWeight.Medium, color = BentoPrimary, fontSize = 14.sp)
                                    }
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        BiText(ar = uiT("نوع الإعلان:"), fr = BiFr.of("نوع الإعلان:"), fontWeight = FontWeight.Bold, color = BentoPrimaryDesc, fontSize = 14.sp)
                                        Text(offerType, fontWeight = FontWeight.Medium, color = BentoPrimary, fontSize = 14.sp)
                                    }
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        BiText(ar = uiT("التخصص:"), fr = BiFr.of("التخصص:"), fontWeight = FontWeight.Bold, color = BentoPrimaryDesc, fontSize = 14.sp)
                                        Text(specialty, fontWeight = FontWeight.Medium, color = BentoPrimary, fontSize = 14.sp)
                                    }
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        BiText(ar = uiT("الولاية الحالية:"), fr = BiFr.of("الولاية الحالية:"), fontWeight = FontWeight.Bold, color = BentoPrimaryDesc, fontSize = 14.sp)
                                        Text(currentWilaya, fontWeight = FontWeight.Medium, color = BentoPrimary, fontSize = 14.sp)
                                    }
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        BiText(ar = uiT("المقاطعة الحالية:"), fr = BiFr.of("المقاطعة الحالية:"), fontWeight = FontWeight.Bold, color = BentoPrimaryDesc, fontSize = 14.sp)
                                        Text(currentMoughataa, fontWeight = FontWeight.Medium, color = BentoPrimary, fontSize = 14.sp)
                                    }
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        BiText(ar = uiT("المدرسة:"), fr = BiFr.of("المدرسة:"), fontWeight = FontWeight.Bold, color = BentoPrimaryDesc, fontSize = 14.sp)
                                        Text(com.example.ui.utils.BiFr.school(schoolName), fontWeight = FontWeight.Medium, color = BentoPrimary, fontSize = 14.sp)
                                    }
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        BiText(ar = uiT("الولايات المستهدفة:"), fr = BiFr.of("الولايات المستهدفة:"), fontWeight = FontWeight.Bold, color = BentoPrimaryDesc, fontSize = 14.sp)
                                        Text(targetWilayas, fontWeight = FontWeight.Medium, color = BentoPrimary, fontSize = 14.sp)
                                    }
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        BiText(ar = uiT("حالة الطلب:"), fr = BiFr.of("حالة الطلب:"), fontWeight = FontWeight.Bold, color = BentoPrimaryDesc, fontSize = 14.sp)
                                        val isPending = status == "pending"
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isPending) Color(0xFFFFF3E0) else Color(0xFFE8F5E9))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = if (isPending) "قيد الانتظار ⏳" else "تمت الموافقة والنشر مسبقاً ✅",
                                                fontWeight = FontWeight.Bold,
                                                color = if (isPending) Color(0xFFE65100) else Color(0xFF2E7D32),
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            item {
                                if (status == "pending") {
                                    if (actionMessage != null) {
                                        Text(
                                            text = actionMessage ?: "",
                                            color = Color(0xFFB71C1C),
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            isApproving = true
                                            actionMessage = null
                                            approveScope.launch {
                                                // الموافقة آمنة للتكرار (تضبط isApproved=true)، لذا نعيد المحاولة عند ضعف الشبكة
                                                var err: String? = "?"
                                                var attempt = 0
                                                while (err != null && attempt < 3) {
                                                    attempt++
                                                    val outcome: String = kotlinx.coroutines.withTimeoutOrNull(30000L) {
                                                        kotlinx.coroutines.suspendCancellableCoroutine<String> { cont ->
                                                            viewModel.approveExchangePost(
                                                                postId = postId,
                                                                isApproved = true,
                                                                onSuccess = { if (cont.isActive) cont.resumeWith(Result.success("")) },
                                                                onFailure = { m -> if (cont.isActive) cont.resumeWith(Result.success(m.ifBlank { "فشل" })) }
                                                            )
                                                        }
                                                    } ?: "انتهت مهلة الاتصال"
                                                    err = if (outcome.isEmpty()) null else outcome
                                                    if (err != null && attempt < 3) delay(2000L * attempt)
                                                }

                                                if (err != null) {
                                                    isApproving = false
                                                    actionMessage = "📶 لم يتأكد النشر بسبب ضعف الاتصال، ولم يُعلَن للعامة بعد. اضغط «الموافقة» مرة أخرى عند تحسّن الشبكة (آمن ولا يتكرر)."
                                                } else {
                                                    val marked = com.example.data.net.FirestoreRetry.updateDoc(
                                                        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                                                            .collection("exchange_activation_requests").document(requestId),
                                                        mapOf("status" to "completed")
                                                    )
                                                    isApproving = false
                                                    val updatedMap = requestData?.toMutableMap() ?: mutableMapOf()
                                                    updatedMap["status"] = "completed"
                                                    requestData = updatedMap
                                                    if (marked) {
                                                        android.widget.Toast.makeText(context, com.example.ui.utils.uiT("تمت الموافقة على إعلان التبادل ونشره بنجاح! 🎉"), android.widget.Toast.LENGTH_LONG).show()
                                                    } else {
                                                        android.widget.Toast.makeText(context, com.example.ui.utils.uiT("✅ تم نشر الإعلان. تعذّر فقط تحديث حالة الرابط بسبب ضعف الشبكة، ولا يؤثر ذلك على النشر."), android.widget.Toast.LENGTH_LONG).show()
                                                    }
                                                }
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BentoSecondary),
                                        shape = RoundedCornerShape(12.dp),
                                        enabled = !isApproving
                                    ) {
                                        if (isApproving) {
                                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                                        } else {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                                BiTextA(ar = uiT("الموافقة على النشر للعامة ✅"), fr = BiFr.of("الموافقة على النشر للعامة ✅"), fontWeight = FontWeight.Black)
                                            }
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick = onClose,
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        BiTextA(ar = uiT("تم النشر مسبقاً - إغلاق 🏠"), fr = BiFr.of("تم النشر مسبقاً - إغلاق 🏠"), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** يحسب السن تلقائياً من تاريخ الميلاد المكتوب (yyyy/mm/dd أو dd/mm/yyyy بفاصل / أو - أو .). يعيد null إن تعذّرت القراءة. */
/** السن بالسنوات من تاريخ الميلاد المكتوب، أو null إن تعذّرت القراءة. */
internal fun studentAgeYears(birth: String?): Int? {
    if (birth.isNullOrBlank()) return null
    val nums = Regex("\\d+").findAll(
        birth.map { ch -> if (ch in '\u0660'..'\u0669') ('0' + (ch - '\u0660')) else if (ch in '\u06F0'..'\u06F9') ('0' + (ch - '\u06F0')) else ch }.joinToString("")
    ).map { it.value }.toList()
    if (nums.size != 3) return null
    val (y, m, d) = when {
        nums[0].length == 4 -> Triple(nums[0].toInt(), nums[1].toInt(), nums[2].toInt())
        nums[2].length == 4 -> Triple(nums[2].toInt(), nums[1].toInt(), nums[0].toInt())
        else -> return null
    }
    if (m !in 1..12 || d !in 1..31 || y < 1900) return null
    val now = java.util.Calendar.getInstance()
    var years = now.get(java.util.Calendar.YEAR) - y
    val nm = now.get(java.util.Calendar.MONTH) + 1
    val nd = now.get(java.util.Calendar.DAY_OF_MONTH)
    if (nm < m || (nm == m && nd < d)) years--
    if (years < 0) return null
    return years
}

internal fun studentAgeText(birth: String?): String? {
    val years = studentAgeYears(birth) ?: return null
    val unit = when {
        years == 1 -> "سنة واحدة"
        years == 2 -> "سنتان"
        years in 3..10 -> "$years سنوات"
        else -> "$years سنة"
    }
    return unit
}

/** نافذة اختيار شكل (عربي / مزدوج) مع صورة توضيحية لكل شكل. تضبط DoubleSlips.enabled ثم تنفّذ السحب. */
@Composable
fun SlipTypePickerDialog(
    previewPrefix: String,
    title: String,
    arLabel: String,
    dblLabel: String,
    confirmLabel: String,
    slipClass: ClassSection,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val context = LocalContext.current
    var pickDouble by remember { mutableStateOf(false) }
    val frInit = remember(slipClass.id) { DoubleSlips.frNames(context, slipClass) }
    var frSchool by remember(slipClass.id) { mutableStateOf(frInit.school) }
    fun preview(name: String): androidx.compose.ui.graphics.ImageBitmap? = try {
        context.assets.open("slip_previews/${previewPrefix}_$name.jpg").use { android.graphics.BitmapFactory.decodeStream(it) }?.asImageBitmap()
    } catch (e: Exception) { null }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                listOf(false to arLabel, true to dblLabel).forEach { (dbl, label) ->
                    val sel = pickDouble == dbl
                    val bmp = remember(dbl) { preview(if (dbl) "dbl" else "ar") }
                    androidx.compose.material3.Card(
                        onClick = { pickDouble = dbl },
                        modifier = Modifier.fillMaxWidth(),
                        border = androidx.compose.foundation.BorderStroke(if (sel) 3.dp else 1.dp, if (sel) MaterialTheme.colorScheme.primary else Color.LightGray)
                    ) {
                        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text((if (sel) "✔ " else "") + label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            if (bmp != null) androidx.compose.foundation.Image(bitmap = bmp, contentDescription = label, contentScale = androidx.compose.ui.layout.ContentScale.FillWidth, modifier = Modifier.fillMaxWidth())
                            Text("نموذج توضيحي", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
                if (pickDouble) {
                    Text("اسم المدرسة بالفرنسية (صحّحه إن كان النقل غير صحيح):", fontSize = 11.sp)
                    OutlinedTextField(value = frSchool, onValueChange = { frSchool = it }, label = { Text("École (المدرسة)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (pickDouble) DoubleSlips.saveSchoolFr(context, slipClass, frSchool)
                DoubleSlips.enabled = pickDouble
                DoubleSlips.printPrev = null
                onConfirm()
            }) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

/** نافذة تأكيد اسم المدرسة بالفرنسية قبل سحب وثيقة مزدوجة (تحفظ التصحيح لكل الوثائق). */
@Composable
fun FrSchoolConfirmDialog(slipClass: ClassSection, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    val context = LocalContext.current
    val frInit = remember(slipClass.id) { DoubleSlips.frNames(context, slipClass) }
    var frSchool by remember(slipClass.id) { mutableStateOf(frInit.school) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("الوثيقة مزدوجة (عربي + فرنسي)", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("اسم المدرسة بالفرنسية (صحّحه إن كان النقل غير صحيح):", fontSize = 12.sp)
                OutlinedTextField(value = frSchool, onValueChange = { frSchool = it }, label = { Text("École (المدرسة)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                DoubleSlips.saveSchoolFr(context, slipClass, frSchool)
                onConfirm()
            }) { Text("سحب الوثيقة") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

/** زر تبديل اللغة: «العربية» (واجهة عربية فقط) أو «Français» (الفرنسية تحت العربية / شاشة الدخول بالفرنسية). */
@Composable
fun LanguageToggleChip(onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val fr = BiFr.enabled
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFF2E7D32)),
        modifier = modifier
    ) {
        Row(modifier = Modifier.padding(2.dp), verticalAlignment = Alignment.CenterVertically) {
            @Composable
            fun seg(label: String, selected: Boolean, target: Boolean) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) Color(0xFF2E7D32) else Color.Transparent,
                    modifier = Modifier.clickable(enabled = !selected) { onChange(target) }
                ) {
                    Text(
                        text = label,
                        color = if (selected) Color.White else Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
            seg("العربية", !fr, false)
            seg("Français", fr, true)
        }
    }
}
