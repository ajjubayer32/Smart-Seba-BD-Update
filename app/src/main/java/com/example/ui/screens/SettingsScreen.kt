package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.StarRate
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.cloud.CloudAuthUser
import com.example.cloud.GoogleAuthHelper
import com.example.cloud.GoogleSignInButton
import com.example.ui.GovBdUiState
import com.example.ui.components.CustomOrBundledLogoImage
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.formatStatCount
import com.example.ui.theme.BanglaFontOption
import com.example.ui.theme.EnglishFontOption
import com.example.ui.theme.LocalGovBdColors
import com.example.ui.theme.banglaFontFamilyFor
import com.example.ui.theme.englishFontFamilyFor
import com.example.ui.theme.fontFamilyForRes
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

private enum class SettingsModalType {
    FONTS,
    SEARCH_PREFERENCES,
    STATISTICS,
    SECURITY,
    DISCLAIMER,
    ABOUT,
    PRIVACY_POLICY,
    TERMS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: GovBdUiState,
    onToggleLanguage: (Boolean) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSetNotificationsEnabled: (Boolean) -> Unit,
    onSetEnableLiveSuggestions: (Boolean) -> Unit,
    onSetEnableTypoTolerantSearch: (Boolean) -> Unit,
    onSetShowQuickHelplines: (Boolean) -> Unit,
    onRefreshData: () -> Unit,
    onClearCache: () -> Unit,
    onClearAllBookmarks: () -> Unit,
    onOpenSaved: () -> Unit,
    onToggleAdminServer: (Boolean) -> Unit,
    onCopyText: (label: String, text: String) -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit,
    onSendEmail: (email: String) -> Unit = {},
    onDialNumber: (String) -> Unit,
    onRateApp: () -> Unit,
    onShareApp: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    onSelectBanglaFont: (String) -> Unit = {},
    onSelectEnglishFont: (String) -> Unit = {},
    onGoogleSignInResult: (CloudAuthUser) -> Unit = {},
    onGoogleSignOut: () -> Unit = {},
    onPushCloudSync: () -> Unit = {},
    onOpenExternalUrl: (String) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val ext = LocalGovBdColors.current
    val isBangla = uiState.isBangla
    val isDarkMode = uiState.isDarkMode
    val portalCount = uiState.allWebsites.size + uiState.allDistricts.size + uiState.divisions.size
    val primarySourceUrl = uiState.appInfo?.primarySource ?: "https://bangladesh.gov.bd/"

    var activeModal by remember { mutableStateOf<SettingsModalType?>(null) }
    var isSourceExpanded by rememberSaveable { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showRateDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .testTag("settings_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Bar Header
            item(key = "settings_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBack)
                            .testTag("settings_back_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ext.softMintBg,
                            border = BorderStroke(1.dp, ext.cardBorder),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = if (isBangla) "ফিরে যান" else "Back",
                                    tint = ext.brandPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBangla) "সেটিংস ও তথ্যসূত্র" else "Settings & Preferences",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (isBangla) {
                                "দৃশ্যপট, অ্যাকাউন্ট ব্যবস্থাপনা ও তথ্যসূত্র"
                            } else {
                                "Appearance, Account & Verified Information"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Atmospheric Summary Card
            item(key = "settings_summary_banner") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = if (ext.isDark) {
                                        listOf(Color(0xFF0A2454), Color(0xFF0A3D31), Color(0xFF105542))
                                    } else {
                                        listOf(Color(0xFF0A3A84), Color(0xFF006A4E), Color(0xFF0D8B6A))
                                    }
                                )
                            )
                            .drawBehind {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.08f),
                                    radius = size.height * 0.65f,
                                    center = Offset(size.width * 0.92f, size.height * 0.16f)
                                )
                                drawCircle(
                                    color = Color(0xFFFFD54F).copy(alpha = 0.10f),
                                    radius = size.height * 0.35f,
                                    center = Offset(size.width * 0.78f, size.height * 0.88f)
                                )
                            }
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBangla) uiState.effectiveAppNameBn else uiState.effectiveAppNameEn,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.5.sp
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = if (isBangla) {
                                        "${formatStatCount(portalCount, true)}+ পোর্টাল • ${formatStatCount(uiState.officeDirectoryPortalsCount, true)} দপ্তর • ${formatStatCount(uiState.totalSavedCount, true)} সংরক্ষিত"
                                    } else {
                                        "$portalCount+ Portals • ${uiState.officeDirectoryPortalsCount} Offices • ${uiState.totalSavedCount} Saved"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ext.yellowAccent
                            ) {
                                Text(
                                    text = if (isBangla) "ফ্রি" else "FREE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color(0xFF0A2458),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // SECTION 1: APPEARANCE
            item(key = "section_appearance") {
                val purpleStyle = categoryColorStyle("purple")
                val indigoStyle = categoryColorStyle("indigo")
                val greenStyle = categoryColorStyle("green")
                val orangeStyle = categoryColorStyle("orange")
                val cyanStyle = categoryColorStyle("cyan")

                SettingsSectionHeader(
                    icon = Icons.Rounded.Palette,
                    colorKey = "purple",
                    title = if (isBangla) "দৃশ্যপট ও ভাষা" else "Appearance",
                    subtitle = if (isBangla) "থিম, ভাষা, নোটিফিকেশন ও সার্চ পছন্দ" else "Theme, language, alerts & search experience"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 1.5.dp),
                    border = BorderStroke(1.dp, purpleStyle.iconTint.copy(alpha = if (ext.isDark) 0.28f else 0.18f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_section_appearance_card")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SettingsSwitchRow(
                            icon = if (isDarkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                            colorKey = if (isDarkMode) "indigo" else "amber",
                            title = if (isBangla) {
                                if (isDarkMode) "ডার্ক মোড (চালু)" else "ডে / লাইট মোড"
                            } else {
                                if (isDarkMode) "Dark Mode" else "Light Mode"
                            },
                            subtitle = if (isBangla) {
                                "দিন ও রাতের আরামদায়ক থিম পরিবর্তন করুন"
                            } else {
                                "Switch smoothly between Light and Dark themes"
                            },
                            checked = isDarkMode,
                            onCheckedChange = onToggleDarkMode,
                            switchTestTag = "settings_theme_switch"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = ext.cardBorder.copy(alpha = 0.7f),
                            thickness = 0.8.dp
                        )

                        // Language Switcher inside Appearance Card
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(greenStyle.iconGradStart, greenStyle.iconGradEnd)
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Language,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isBangla) "অ্যাপের ভাষা" else "App Language",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isBangla) {
                                            "আপনার পছন্দের ভাষা নির্বাচন করুন"
                                        } else {
                                            "Choose your preferred language"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LanguageOptionPill(
                                    label = "বাংলা",
                                    selected = isBangla,
                                    onClick = { onToggleLanguage(true) },
                                    testTag = "settings_lang_bn",
                                    modifier = Modifier.weight(1f)
                                )
                                LanguageOptionPill(
                                    label = "English",
                                    selected = !isBangla,
                                    onClick = { onToggleLanguage(false) },
                                    testTag = "settings_lang_en",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = ext.cardBorder.copy(alpha = 0.7f),
                            thickness = 0.8.dp
                        )

                        SettingsActionRow(
                            icon = Icons.Rounded.TextFields,
                            iconTint = purpleStyle.iconTint,
                            iconBg = purpleStyle.circleBg,
                            colorKey = "purple",
                            title = if (isBangla) "ফন্ট ও টাইপোগ্রাফি (বাংলা ও ইংরেজি)" else "App Fonts & Typography",
                            subtitle = if (isBangla) {
                                "আপনার পছন্দের বাংলা ও ইংরেজি ফন্ট পরিবর্তন করুন"
                            } else {
                                "Customize Bangla and English typography"
                            },
                            onClick = { activeModal = SettingsModalType.FONTS },
                            testTag = "settings_font_picker_row"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = ext.cardBorder.copy(alpha = 0.7f),
                            thickness = 0.8.dp
                        )

                        SettingsSwitchRow(
                            icon = Icons.Rounded.Notifications,
                            colorKey = "orange",
                            title = if (isBangla) "গুরুত্বপূর্ণ আপডেট বিজ্ঞপ্তি" else "Notifications & Alerts",
                            subtitle = if (isBangla) {
                                "জরুরি সেবা ও নতুন পোর্টাল আপডেট সূচনা"
                            } else {
                                "Portal announcements and directory notices"
                            },
                            checked = uiState.notificationsEnabled,
                            onCheckedChange = onSetNotificationsEnabled,
                            switchTestTag = "settings_notifications_switch"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = ext.cardBorder.copy(alpha = 0.7f),
                            thickness = 0.8.dp
                        )

                        SettingsActionRow(
                            icon = Icons.Rounded.Tune,
                            iconTint = cyanStyle.iconTint,
                            iconBg = cyanStyle.circleBg,
                            colorKey = "cyan",
                            title = if (isBangla) "সার্চ ও ব্রাউজার পছন্দসমূহ" else "Search & Browser Preferences",
                            subtitle = if (isBangla) {
                                "লাইভ সাজেশন, বানান-সংশোধন ও এক্সটার্নাল ব্রাউজার"
                            } else {
                                "Live suggestions, typo tolerance & external browser"
                            },
                            onClick = { activeModal = SettingsModalType.SEARCH_PREFERENCES },
                            testTag = "settings_search_prefs_row"
                        )
                    }
                }
            }

            // SECTION 2: ACCOUNT & DIRECTORY MANAGEMENT
            item(key = "section_account") {
                val blueStyle = categoryColorStyle("blue")
                val amberStyle = categoryColorStyle("amber")
                val tealStyle = categoryColorStyle("teal")
                val redStyle = categoryColorStyle("red")
                val greenStyle = categoryColorStyle("green")

                SettingsSectionHeader(
                    icon = Icons.Rounded.AccountCircle,
                    colorKey = "blue",
                    title = if (isBangla) "অ্যাকাউন্ট ও ডাটা ব্যবস্থাপনা" else "Account",
                    subtitle = if (isBangla) "সংরক্ষিত পোর্টাল, অ্যাডমিন লগইন, ব্যাকআপ ও ডাটা" else "Saved portals, admin access, backup & storage"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 1.5.dp),
                    border = BorderStroke(1.dp, blueStyle.iconTint.copy(alpha = if (ext.isDark) 0.28f else 0.18f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_section_account_card")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SettingsActionRow(
                            icon = Icons.Rounded.Bookmark,
                            iconTint = blueStyle.iconTint,
                            iconBg = blueStyle.circleBg,
                            colorKey = "blue",
                            title = if (isBangla) "সংরক্ষিত পোর্টালসমূহ" else "Saved Items",
                            subtitle = if (isBangla) {
                                "মোট ${uiState.totalSavedCount}টি সেভ করা পোর্টাল ও জেলা দেখুন"
                            } else {
                                "${uiState.totalSavedCount} bookmarked portals & districts"
                            },
                            onClick = onOpenSaved,
                            testTag = "settings_saved_items_row"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = ext.cardBorder.copy(alpha = 0.7f),
                            thickness = 0.8.dp
                        )

                        BrowserAdminPortalPanel(
                            isBangla = isBangla,
                            isRunning = uiState.adminServerRunning,
                            lanUrl = uiState.adminServerUrl,
                            localUrl = uiState.adminLocalUrl,
                            customAppLogoPath = uiState.brandingPatch.customAppLogoPath,
                            cloudUser = uiState.cloudUser,
                            cloudSyncActive = uiState.cloudSyncActive,
                            cloudSyncBusy = uiState.cloudSyncBusy,
                            cloudVersion = uiState.cloudVersion,
                            onToggleServer = onToggleAdminServer,
                            onCopyIp = {
                                val isEmu = uiState.adminServerUrl.contains("10.0.2.")
                                val target = if (isEmu) {
                                    uiState.adminLocalUrl.ifBlank { uiState.adminServerUrl }
                                } else {
                                    uiState.adminServerUrl.ifBlank { uiState.adminLocalUrl }
                                }
                                if (target.isNotBlank()) {
                                    onCopyText("Admin Portal URL", "${target.trimEnd('/')}/admin")
                                }
                            },
                            onOpenInBrowser = {
                                val target = uiState.adminLocalUrl.ifBlank { uiState.adminServerUrl }
                                if (target.isNotBlank()) {
                                    onOpenUrl(
                                        if (isBangla) "অ্যাডমিন পোর্টাল" else "Admin Portal",
                                        "${target.trimEnd('/')}/admin"
                                    )
                                }
                            },
                            onOpenExternalBrowser = {
                                val target = uiState.adminLocalUrl.ifBlank { uiState.adminServerUrl }
                                if (target.isNotBlank()) {
                                    onOpenExternalUrl("${target.trimEnd('/')}/admin")
                                }
                            },
                            onOpenCloudPortal = {
                                val base = uiState.adminLocalUrl.ifBlank { uiState.adminServerUrl }
                                if (base.isNotBlank()) {
                                    onOpenUrl(
                                        if (isBangla) "ক্লাউড অ্যাডমিন পোর্টাল" else "Cloud Admin Portal",
                                        "${base.trimEnd('/')}/cloud"
                                    )
                                }
                            },
                            onDownloadCloudPortal = {
                                val base = uiState.adminLocalUrl.ifBlank { uiState.adminServerUrl }
                                if (base.isNotBlank()) {
                                    onOpenUrl(
                                        if (isBangla) "ক্লাউড HTML ডাউনলোড" else "Download Cloud Portal HTML",
                                        "${base.trimEnd('/')}/api/download-cloud-portal"
                                    )
                                }
                            },
                            onGoogleSignInResult = onGoogleSignInResult,
                            onGoogleSignOut = onGoogleSignOut,
                            onPushCloudSync = onPushCloudSync
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = ext.cardBorder.copy(alpha = 0.7f),
                            thickness = 0.8.dp
                        )

                        val unionsCount = uiState.bdAdminDirectory?.totalUnionsNational ?: 4568
                        SettingsActionRow(
                            icon = Icons.Rounded.Analytics,
                            iconTint = amberStyle.iconTint,
                            iconBg = amberStyle.circleBg,
                            colorKey = "amber",
                            title = if (isBangla) "ক্যাটাগরি ও তথ্য পরিসংখ্যান" else "Data Categories & Statistics",
                            subtitle = if (isBangla) {
                                "${uiState.categories.size}টি ক্যাটাগরি • ${portalCount}টি পোর্টাল • ৪,৫৬৮টি ইউনিয়ন"
                            } else {
                                "${uiState.categories.size} categories • $portalCount portals • $unionsCount unions"
                            },
                            onClick = { activeModal = SettingsModalType.STATISTICS },
                            testTag = "settings_stats_row"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = ext.cardBorder.copy(alpha = 0.7f),
                            thickness = 0.8.dp
                        )

                        SettingsActionRow(
                            icon = Icons.Rounded.Refresh,
                            iconTint = tealStyle.iconTint,
                            iconBg = tealStyle.circleBg,
                            colorKey = "teal",
                            title = if (isBangla) "সরকারি তথ্য রিফ্রেশ / আপডেট" else "Refresh Government Data",
                            subtitle = if (isBangla) {
                                "সব দপ্তর, পোর্টাল ও হেল্পলাইন পুনরায় লোড করুন"
                            } else {
                                "Reload all 99+ offices, portals & admin hierarchy"
                            },
                            onClick = onRefreshData,
                            testTag = "settings_refresh_data_row"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = ext.cardBorder.copy(alpha = 0.7f),
                            thickness = 0.8.dp
                        )

                        SettingsActionRow(
                            icon = Icons.Rounded.CleaningServices,
                            iconTint = redStyle.iconTint,
                            iconBg = redStyle.circleBg,
                            colorKey = "red",
                            title = if (isBangla) "ক্যাশ ও সংরক্ষিত ডাটা পরিষ্কার" else "Clear Cache / Saved Data",
                            subtitle = if (isBangla) {
                                "অস্থায়ী ক্যাশ বা বুকমার্ক তালিকা মুছুন"
                            } else {
                                "Clear temporary app cache or saved bookmarks"
                            },
                            onClick = { showClearDialog = true },
                            testTag = "settings_clear_cache_row"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = ext.cardBorder.copy(alpha = 0.7f),
                            thickness = 0.8.dp
                        )

                        SettingsActionRow(
                            icon = Icons.Rounded.Lock,
                            iconTint = greenStyle.iconTint,
                            iconBg = greenStyle.circleBg,
                            colorKey = "green",
                            title = if (isBangla) "নিরাপত্তা ও তথ্য সুরক্ষা" else "Security & Data Safety",
                            subtitle = if (isBangla) {
                                "লগইনবিহীন ও বিজ্ঞাপনমুক্ত নিরাপদ ব্যবহার"
                            } else {
                                "Zero tracking, zero citizen login, verified links"
                            },
                            onClick = { activeModal = SettingsModalType.SECURITY },
                            testTag = "settings_security_row"
                        )
                    }
                }
            }

            // SECTION 3: INFORMATION (with Expandable Source Information Card)
            item(key = "section_information") {
                val tealStyle = categoryColorStyle("teal")
                val amberStyle = categoryColorStyle("amber")
                val blueStyle = categoryColorStyle("blue")
                val indigoStyle = categoryColorStyle("indigo")
                val greenStyle = categoryColorStyle("green")

                SettingsSectionHeader(
                    icon = Icons.Rounded.Info,
                    colorKey = "teal",
                    title = if (isBangla) "তথ্যসূত্র ও নীতিমালা" else "Information",
                    subtitle = if (isBangla) "অফিসিয়াল উৎস, অস্বীকৃতি ও অ্যাপ তথ্য" else "Official sources, disclaimer, legal & sharing"
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Expandable Source Information Card
                ExpandableSourceInformationCard(
                    expanded = isSourceExpanded,
                    onToggleExpand = { isSourceExpanded = !isSourceExpanded },
                    isBangla = isBangla,
                    primarySourceUrl = primarySourceUrl,
                    sourceDescBn = uiState.appInfo?.sourceDataDescBn,
                    sourceDescEn = uiState.appInfo?.sourceDataDescEn,
                    sourceRefBn = uiState.appInfo?.sourceDataRefBn,
                    sourceRefEn = uiState.appInfo?.sourceDataRefEn,
                    onOpenUrl = onOpenUrl
                )

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 1.5.dp),
                    border = BorderStroke(1.dp, tealStyle.iconTint.copy(alpha = if (ext.isDark) 0.28f else 0.18f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_section_information_card")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SettingsActionRow(
                            icon = Icons.Rounded.Gavel,
                            iconTint = amberStyle.iconTint,
                            iconBg = amberStyle.circleBg,
                            colorKey = "amber",
                            title = if (isBangla) "অস্বীকৃতি ও নাগরিক ডিরেক্টরি" else "Disclaimer & Public Notice",
                            subtitle = if (isBangla) "কোনো সরকারি অ্যাপ নয় • বিস্তারিত পড়ুন" else "Non-official directory notice • Tap to read",
                            onClick = { activeModal = SettingsModalType.DISCLAIMER },
                            testTag = "settings_info_disclaimer"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = ext.cardBorder.copy(alpha = 0.7f),
                            thickness = 0.8.dp
                        )

                        SettingsActionRow(
                            icon = Icons.Rounded.Info,
                            iconTint = blueStyle.iconTint,
                            iconBg = blueStyle.circleBg,
                            colorKey = "blue",
                            title = if (isBangla) "অ্যাপ সম্পর্কে" else "About App",
                            subtitle = if (isBangla) "অ্যাপের লক্ষ্য, সেবা ডিরেক্টরি ও তথ্যের ব্যবহার" else "Mission, free civic access & directory info",
                            onClick = { activeModal = SettingsModalType.ABOUT },
                            testTag = "settings_info_about"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = ext.cardBorder.copy(alpha = 0.7f),
                            thickness = 0.8.dp
                        )

                        SettingsActionRow(
                            icon = Icons.Rounded.PrivacyTip,
                            iconTint = indigoStyle.iconTint,
                            iconBg = indigoStyle.circleBg,
                            colorKey = "indigo",
                            title = if (isBangla) "গোপনীয়তা নীতি (Privacy Policy)" else "Privacy Policy",
                            subtitle = if (isBangla) "নীতিমালা, অফিসিয়াল পলিসি লিংক ও সুরক্ষা" else "Privacy rules, policy link & local safety",
                            onClick = { activeModal = SettingsModalType.PRIVACY_POLICY },
                            testTag = "settings_info_privacy"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = ext.cardBorder.copy(alpha = 0.7f),
                            thickness = 0.8.dp
                        )

                        SettingsActionRow(
                            icon = Icons.Rounded.Description,
                            iconTint = tealStyle.iconTint,
                            iconBg = tealStyle.circleBg,
                            colorKey = "teal",
                            title = if (isBangla) "ব্যবহারের শর্তাবলি (Terms)" else "Terms & Conditions",
                            subtitle = if (isBangla) "ডিরেক্টরি ব্যবহারের নিয়মাবলি পড়ুন" else "Usage guidelines and external portal links",
                            onClick = { activeModal = SettingsModalType.TERMS },
                            testTag = "settings_info_terms"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = ext.cardBorder.copy(alpha = 0.7f),
                            thickness = 0.8.dp
                        )

                        SettingsActionRow(
                            icon = Icons.Rounded.StarRate,
                            iconTint = amberStyle.iconTint,
                            iconBg = amberStyle.circleBg,
                            colorKey = "amber",
                            title = if (isBangla) "অ্যাপটি রেট করুন" else "Rate App",
                            subtitle = if (isBangla) "আপনার মতামত ও রেটিং দিন" else "Share your feedback or rate Smart Seba BD",
                            onClick = { showRateDialog = true },
                            testTag = "settings_rate_app_row"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = ext.cardBorder.copy(alpha = 0.7f),
                            thickness = 0.8.dp
                        )

                        SettingsActionRow(
                            icon = Icons.Rounded.Share,
                            iconTint = greenStyle.iconTint,
                            iconBg = greenStyle.circleBg,
                            colorKey = "green",
                            title = if (isBangla) "বন্ধু ও পরিবারের সাথে শেয়ার করুন" else "Share App",
                            subtitle = if (isBangla) "Smart Seba BD ডিরেক্টরি পাঠান" else "Invite others to use Smart Seba BD",
                            onClick = onShareApp,
                            testTag = "settings_share_app_row"
                        )
                    }
                }
            }

            // Version Meta Chip between Information and Developer Studio
            item(key = "settings_footer") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ext.softMintBg.copy(alpha = if (ext.isDark) 0.35f else 0.55f),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "● ${if (isBangla) uiState.effectiveAppNameBn else uiState.effectiveAppNameEn} • v1.0",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isBangla) {
                                "১০০% ফ্রি নাগরিক সেবা ডিরেক্টরি • বাংলাদেশ পোর্টাল"
                            } else {
                                "100% Free Civic Directory • Public Portals"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // SECTION 4: DEVELOPER & STUDIO CARD (Last Card in Settings, unified header + card spacing)
            item(key = "section_developer") {
                SettingsSectionHeader(
                    icon = Icons.Rounded.Code,
                    colorKey = "amber",
                    title = if (isBangla) "ডেভেলপার ও স্টুডিও" else "Developer & Studio",
                    subtitle = if (isBangla) "অ্যাপ নির্মাতা, স্টুডিও ওয়েবসাইট ও যোগাযোগ" else "App creator, studio website & official contact"
                )
                Spacer(modifier = Modifier.height(8.dp))
                DeveloperShowcaseCard(
                    isBangla = isBangla,
                    onOpenWebsite = {
                        onOpenUrl(
                            "JUBAYER APP STUDIO",
                            DEVELOPER_COMPANY_WEBSITE
                        )
                    },
                    onSendEmail = {
                        onSendEmail(DEVELOPER_OFFICIAL_EMAIL)
                    }
                )
            }

            item(key = "settings_bottom_spacer") {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .testTag("settings_bottom_spacer")
                )
            }
        }
    }

    // Clear Cache / Bookmarks Dialog
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = {
                Text(
                    text = if (isBangla) "ক্যাশ ও ডাটা পরিষ্কার করুন" else "Clear Cache or Saved Data",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isBangla) {
                            "অ্যাপের অস্থায়ী ক্যাশ পরিষ্কার করতে পারেন অথবা সংরক্ষিত ${uiState.totalSavedCount}টি বুকমার্ক মুছে ফেলতে পারেন।"
                        } else {
                            "Choose whether to clear temporary app cache or remove your ${uiState.totalSavedCount} saved bookmarks."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedButton(
                        onClick = {
                            onClearCache()
                            showClearDialog = false
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isBangla) "শুধু ক্যাশ পরিষ্কার করুন" else "Clear App Cache Only")
                    }
                    if (uiState.totalSavedCount > 0) {
                        Button(
                            onClick = {
                                onClearAllBookmarks()
                                showClearDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ext.emergencyAccent,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isBangla) "সব বুকমার্ক মুছে ফেলুন" else "Clear Saved Bookmarks (${uiState.totalSavedCount})")
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(if (isBangla) "বন্ধ করুন" else "Close")
                }
            }
        )
    }

    // Rate App Dialog
    if (showRateDialog) {
        var selectedStars by remember { mutableIntStateOf(5) }
        AlertDialog(
            onDismissRequest = { showRateDialog = false },
            title = {
                Text(
                    text = if (isBangla) "Smart Seba BD রেটিং দিন" else "Rate Smart Seba BD",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isBangla) {
                            "অ্যাপটি আপনার দৈনন্দিন সরকারি সেবায় কতটুকু সহায়ক মনে হয়েছে?"
                        } else {
                            "How helpful has this government directory been for you?"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { selectedStars = star }) {
                                Icon(
                                    imageVector = Icons.Rounded.StarRate,
                                    contentDescription = "$star stars",
                                    tint = if (star <= selectedStars) ext.amberText else ext.textMuted,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRateDialog = false
                        onRateApp()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.brandPrimary,
                        contentColor = ext.brandOnPrimary
                    )
                ) {
                    Text(if (isBangla) "সাবমিট ও প্লে স্টোর" else "Submit & Open Store")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRateDialog = false }) {
                    Text(if (isBangla) "বাতিল" else "Cancel")
                }
            }
        )
    }

    // Modal Bottom Sheet for Search Preferences, Statistics, Security, Disclaimer, About, Privacy, Terms
    val currentModal = activeModal
    if (currentModal != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { activeModal = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            modifier = Modifier.testTag("settings_info_sheet")
        ) {
            SettingsModalContent(
                modalType = currentModal,
                uiState = uiState,
                portalCount = portalCount,
                onSelectBanglaFont = onSelectBanglaFont,
                onSelectEnglishFont = onSelectEnglishFont,
                onSetEnableLiveSuggestions = onSetEnableLiveSuggestions,
                onSetEnableTypoTolerantSearch = onSetEnableTypoTolerantSearch,
                onSetShowQuickHelplines = onSetShowQuickHelplines,
                onOpenUrl = { title, url ->
                    activeModal = null
                    onOpenUrl(title, url)
                },
                onShareApp = {
                    activeModal = null
                    onShareApp()
                },
                onClose = { activeModal = null }
            )
        }
    }
}

@Composable
private fun ExpandableSourceInformationCard(
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    isBangla: Boolean,
    primarySourceUrl: String,
    sourceDescBn: String?,
    sourceDescEn: String?,
    sourceRefBn: String?,
    sourceRefEn: String?,
    onOpenUrl: (title: String, url: String) -> Unit
) {
    val ext = LocalGovBdColors.current
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "source_chevron_rotation"
    )

    val tealStyle = categoryColorStyle("teal")
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (ext.isDark) 0.dp else if (expanded) 2.dp else 1.5.dp
        ),
        border = BorderStroke(
            width = if (expanded) 1.5.dp else 1.dp,
            color = if (expanded) {
                ext.brandPrimary.copy(alpha = 0.55f)
            } else {
                tealStyle.iconTint.copy(alpha = if (ext.isDark) 0.28f else 0.18f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_source_expandable_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("settings_info_sources"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val tealStyle = categoryColorStyle("teal")
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(tealStyle.iconGradStart, tealStyle.iconGradEnd)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isBangla) "তথ্যের উৎস ও অফিসিয়াল পোর্টাল" else "Source Information",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isBangla) {
                            if (expanded) "উৎসের বিবরণ লুকাতে ট্যাপ করুন" else "bangladesh.gov.bd ও সরকারি তথ্যের বিবরণ দেখতে ট্যাপ করুন"
                        } else {
                            if (expanded) "Tap to collapse official source details" else "Tap to expand bangladesh.gov.bd & data reference"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = if (expanded) ext.brandPrimary else ext.softMintBg,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = if (expanded) "Collapse" else "Expand",
                            tint = if (expanded) ext.brandOnPrimary else ext.brandPrimary,
                            modifier = Modifier
                                .size(20.dp)
                                .rotate(rotation)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                ),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                        .testTag("settings_source_expanded_content"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = ext.cardBorder, thickness = 0.8.dp)

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isBangla) "সরকারি তথ্যের উৎস" else "Government Data Source",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = ext.brandPrimary
                            )
                            Text(
                                text = if (isBangla) {
                                    sourceDescBn
                                        ?: "বাংলাদেশ সরকারের বিভিন্ন সরকারি দপ্তর, অধিদপ্তর, মন্ত্রণালয় ও সরকারি প্রতিষ্ঠানের অফিসিয়াল তথ্য ও ওয়েবসাইটের ভিত্তিতে অ্যাপের তথ্য সংগ্রহ ও সাজানো হয়েছে।"
                                } else {
                                    sourceDescEn
                                        ?: "Directory data is curated from publicly available official Bangladesh government ministries, directorates, divisions, and institutional portals."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = ext.verifiedText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBangla) "জাতীয় তথ্য বাতায়ন" else "National Web Portal",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = primarySourceUrl,
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = FontFamily.Monospace),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Button(
                                onClick = { onOpenUrl("Bangladesh National Portal", primarySourceUrl) },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ext.brandPrimary,
                                    contentColor = ext.brandOnPrimary
                                ),
                                modifier = Modifier.testTag("visit_bangladesh_portal_btn")
                            ) {
                                Text(
                                    text = if (isBangla) "ভিজিট" else "Open",
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ext.softMintBg,
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isBangla) "ডাটা রেফারেন্স" else "Data Reference",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = ext.softMintText
                            )
                            Text(
                                text = if (isBangla) {
                                    sourceRefBn
                                        ?: "অ্যাপের Department, Upazila এবং অন্যান্য সরকারি তথ্যের জন্য বাংলাদেশ সরকারের অফিসিয়াল ওয়েবসাইট ও সংশ্লিষ্ট সরকারি উৎস ব্যবহার করা হয়েছে। তথ্যের পরিবর্তন বা আপডেটের ক্ষেত্রে সংশ্লিষ্ট সরকারি ওয়েবসাইটকে মূল reference হিসেবে বিবেচনা করা হবে।"
                                } else {
                                    sourceRefEn
                                        ?: "Official government websites and national portals serve as the primary reference for all departments, upazilas, and civic service updates."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(
    icon: ImageVector,
    colorKey: String = "blue",
    title: String,
    subtitle: String
) {
    val style = categoryColorStyle(colorKey)
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(style.iconGradStart, style.iconGradEnd)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 0.2.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LanguageOptionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) ext.brandPrimary else ext.softMintBg.copy(alpha = 0.55f),
        border = if (selected) null else BorderStroke(1.dp, ext.brandPrimary.copy(alpha = 0.20f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = ext.brandOnPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (selected) ext.brandOnPrimary else ext.brandPrimary
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    colorKey: String = "green",
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTestTag: String
) {
    val ext = LocalGovBdColors.current
    val style = categoryColorStyle(colorKey)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(style.iconGradStart, style.iconGradEnd)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ext.brandOnPrimary,
                checkedTrackColor = ext.brandPrimary
            ),
            modifier = Modifier.testTag(switchTestTag)
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    colorKey: String? = null,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    val gradStyle = colorKey?.let { categoryColorStyle(it) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .let { base ->
                    if (gradStyle != null) {
                        base.background(
                            Brush.linearGradient(
                                colors = listOf(gradStyle.iconGradStart, gradStyle.iconGradEnd)
                            )
                        )
                    } else {
                        base.background(iconBg)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (gradStyle != null) Color.White else iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(gradStyle?.circleBg ?: iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = gradStyle?.iconTint ?: iconTint,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SettingsModalContent(
    modalType: SettingsModalType,
    uiState: GovBdUiState,
    portalCount: Int,
    onSelectBanglaFont: (String) -> Unit,
    onSelectEnglishFont: (String) -> Unit,
    onSetEnableLiveSuggestions: (Boolean) -> Unit,
    onSetEnableTypoTolerantSearch: (Boolean) -> Unit,
    onSetShowQuickHelplines: (Boolean) -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit,
    onShareApp: () -> Unit,
    onClose: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val isBangla = uiState.isBangla
    val appInfo = uiState.appInfo

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = when (modalType) {
                    SettingsModalType.FONTS -> if (isBangla) "ফন্ট ও টাইপোগ্রাফি (বাংলা ও ইংরেজি)" else "App Fonts & Typography"
                    SettingsModalType.SEARCH_PREFERENCES -> if (isBangla) "সার্চ ও ব্রাউজার সেটিংস" else "Search & Browser Preferences"
                    SettingsModalType.STATISTICS -> if (isBangla) "ক্যাটাগরি ও তথ্য পরিসংখ্যান" else "Data Categories & Statistics"
                    SettingsModalType.SECURITY -> if (isBangla) "নিরাপত্তা ও তথ্য সুরক্ষা" else "Security & Data Safety"
                    SettingsModalType.DISCLAIMER -> if (isBangla) "সতর্কীকরণ ও ডিসক্লেইমার" else "Disclaimer & Public Notice"
                    SettingsModalType.ABOUT -> if (isBangla) "অ্যাপ সম্পর্কে ও লক্ষ্য" else "About Smart Seba BD"
                    SettingsModalType.PRIVACY_POLICY -> if (isBangla) "গোপনীয়তা নীতি (Privacy Policy)" else "Privacy Policy"
                    SettingsModalType.TERMS -> if (isBangla) "ব্যবহারের শর্তাবলি" else "Terms & Conditions"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("settings_info_sheet_close")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = if (isBangla) "বন্ধ করুন" else "Close"
                )
            }
        }

        when (modalType) {
            SettingsModalType.FONTS -> {
                val activeBn = uiState.effectiveBanglaFontKey
                val activeEn = uiState.effectiveEnglishFontKey

                Text(
                    text = if (isBangla) "বাংলা ফন্ট নির্বাচন করুন" else "Select Bangla Font",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = ext.brandPrimary
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BanglaFontOption.entries.forEach { opt ->
                        val selected = activeBn == opt.key
                        val optFamily = fontFamilyForRes(opt.fontRes)
                        Surface(
                            onClick = { onSelectBanglaFont(opt.key) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) ext.softMintBg else MaterialTheme.colorScheme.background,
                            border = BorderStroke(
                                width = if (selected) 1.6.dp else 1.dp,
                                color = if (selected) ext.brandPrimary else ext.cardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("font_bn_${opt.key}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isBangla) "${opt.labelBn} (${opt.labelEn})" else "${opt.labelEn} (${opt.labelBn})",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = optFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = opt.sampleBn,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = optFamily),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = ext.brandPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isBangla) "ইংরেজি ফন্ট নির্বাচন করুন" else "Select English Font",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = ext.brandPrimary
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    EnglishFontOption.entries.forEach { opt ->
                        val selected = activeEn == opt.key
                        val optFamily = fontFamilyForRes(opt.fontRes)
                        Surface(
                            onClick = { onSelectEnglishFont(opt.key) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) ext.softMintBg else MaterialTheme.colorScheme.background,
                            border = BorderStroke(
                                width = if (selected) 1.6.dp else 1.dp,
                                color = if (selected) ext.brandPrimary else ext.cardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("font_en_${opt.key}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = opt.labelEn,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = optFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = opt.sampleEn,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = optFamily),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = ext.brandPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.softMintBg.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isBangla) "লাইভ ফন্ট প্রিভিউ" else "Live Typography Preview",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ext.softMintText
                        )
                        Text(
                            text = "স্মার্ট সেবা বিডি — সকল সরকারি সেবা হাতের মুঠোয়",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = banglaFontFamilyFor(activeBn)
                            ),
                            color = ext.brandPrimary
                        )
                        Text(
                            text = "Smart Seba BD — Verified Bangladesh Civic Directory",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = englishFontFamilyFor(activeEn)
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            SettingsModalType.SEARCH_PREFERENCES -> {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Tune,
                            title = if (isBangla) "তাৎক্ষণিক সার্চ সাজেশন" else "Live Search Suggestions",
                            subtitle = if (isBangla) "দুই অক্ষর লিখলেই সাজেশন দেখান" else "Show instant portal & office suggestions",
                            checked = uiState.enableLiveSuggestions,
                            onCheckedChange = onSetEnableLiveSuggestions,
                            switchTestTag = "settings_live_suggestions_switch"
                        )
                        HorizontalDivider(color = ext.cardBorder, thickness = 0.8.dp)
                        SettingsSwitchRow(
                            icon = Icons.Rounded.VerifiedUser,
                            title = if (isBangla) "বানান-সংশোধন ও বাংলা-ইংরেজি ম্যাচ" else "Typo-Tolerant & Banglish Search",
                            subtitle = if (isBangla) "সামান্য বানান ভুলেও সঠিক দপ্তর খুঁজুন" else "Match partial words, acronyms & phonetic terms",
                            checked = uiState.enableTypoTolerantSearch,
                            onCheckedChange = onSetEnableTypoTolerantSearch,
                            switchTestTag = "settings_typo_search_switch"
                        )
                        HorizontalDivider(color = ext.cardBorder, thickness = 0.8.dp)
                        SettingsSwitchRow(
                            icon = Icons.Rounded.SupportAgent,
                            title = if (isBangla) "হোমে ৩৩৩/৯৯৯ কুইক বার দেখান" else "Show Quick 333/999 Bar on Home",
                            subtitle = if (isBangla) "দ্রুত হেল্পলাইন স্ট্রিপ দেখান বা লুকান" else "Toggle emergency strip visibility on Home",
                            checked = uiState.showQuickHelplines,
                            onCheckedChange = onSetShowQuickHelplines,
                            switchTestTag = "settings_quick_helpline_switch"
                        )
                        HorizontalDivider(color = ext.cardBorder, thickness = 0.8.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("settings_external_browser_info"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ext.softMintBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.OpenInBrowser,
                                    contentDescription = null,
                                    tint = ext.brandPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBangla) "এক্সটার্নাল ব্রাউজার মোড" else "External Browser Mode",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isBangla) {
                                        "সব সরকারি পোর্টাল লিংক সরাসরি আপনার ফোনের এক্সটার্নাল ব্রাউজারে খুলবে"
                                    } else {
                                        "All portal links open directly in your device's external browser"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ext.softMintBg
                            ) {
                                Text(
                                    text = if (isBangla) "সক্রিয়" else "Active",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ext.softMintText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            SettingsModalType.STATISTICS -> {
                val bdDir = uiState.bdAdminDirectory
                val rows = listOf(
                    (if (isBangla) "নাগরিক সেবা (সিটি কর্পোরেশনসহ)" else "Citizen Services (incl. City Corps)") to uiState.allCitizenServices.size.toString(),
                    (if (isBangla) "মোট ভেরিফাইড পোর্টাল ও জেলা লিংক" else "Total Verified Portals & Districts") to portalCount.toString(),
                    (if (isBangla) "সরকারি দপ্তরসমূহ (অফিস ডিরেক্টরি)" else "Official Govt Offices Directory") to uiState.officeDirectoryPortalsCount.toString(),
                    (if (isBangla) "মোট সেবা ও দপ্তর ক্যাটাগরি" else "Service & Office Categories") to uiState.categories.size.toString(),
                    (if (isBangla) "বিভাগ (Divisions)" else "Divisions") to (bdDir?.totalDivisions ?: 8).toString(),
                    (if (isBangla) "জেলা (Districts)" else "Districts") to (bdDir?.totalDistricts ?: 64).toString(),
                    (if (isBangla) "উপজেলা (Upazilas)" else "Upazilas") to (bdDir?.totalUpazilas ?: 502).toString(),
                    (if (isBangla) "জাতীয় ইউনিয়ন (Unions)" else "National Unions") to (bdDir?.totalUnionsNational ?: 4568).toString(),
                    (if (isBangla) "জরুরি হেল্পলাইন নম্বর" else "Emergency & Civic Helplines") to uiState.helplines.size.toString(),
                    (if (isBangla) "ডিভাইসে সংরক্ষিত বুকমার্ক" else "Saved Bookmarks on Device") to uiState.totalSavedCount.toString()
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEachIndexed { idx, (label, value) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(shape = RoundedCornerShape(8.dp), color = ext.softMintBg) {
                                    Text(
                                        text = value,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ext.softMintText,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (idx < rows.lastIndex) {
                                HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.6f), thickness = 0.6.dp)
                            }
                        }
                    }
                }
            }

            SettingsModalType.DISCLAIMER -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = buildAnnotatedString {
                                append("Smart Seba BD is an independent, privately developed mobile application and is ")
                                withStyle(
                                    SpanStyle(
                                        color = ext.emergencyAccent,
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = TextDecoration.Underline
                                    )
                                ) {
                                    append("NOT affiliated with, endorsed by, authorized by, or officially connected")
                                }
                                append(" to the Government of Bangladesh or any of its ministries, divisions, directorates, or government agencies.\n\n")
                                append("All government website links, logos, and public service information provided in this app are publicly available on the official Bangladesh National Portal (bangladesh.gov.bd) and respective .gov.bd domains. This app simply organizes these publicly accessible links in one place for the convenience of users. We do not claim ownership of any government content or data, nor do we represent any government entity.")
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        HorizontalDivider(color = ext.cardBorder, thickness = 0.8.dp)
                        Text(
                            text = appInfo?.disclaimerBn
                                ?: "Smart Seba BD একটি স্বাধীন ও বেসরকারিভাবে তৈরি মোবাইল অ্যাপ্লিকেশন। এই অ্যাপটির সাথে বাংলাদেশ সরকার কিংবা সরকারের কোনো মন্ত্রণালয়, বিভাগ, অধিদপ্তর বা সরকারি সংস্থার কোনো ধরনের প্রাতিষ্ঠানিক সম্পর্ক, অনুমোদন বা সংযুক্তি নেই।\n\nঅ্যাপটিতে প্রদত্ত সকল সরকারি ওয়েবসাইটের লিংক, লোগো এবং জনসেবামূলক তথ্য বাংলাদেশ সরকারের অফিসিয়াল জাতীয় তথ্য বাতায়ন (bangladesh.gov.bd) এবং সংশ্লিষ্ট .gov.bd ডোমেইনগুলোতে সর্বসাধারণের জন্য উন্মুক্তভাবে উপলব্ধ। আমরা কেবল ব্যবহারকারীদের সুবিধার্থে এই উন্মুক্ত সরকারি লিংকগুলো এক জায়গায় সাজিয়ে উপস্থাপন করেছি। আমরা কোনো সরকারি তথ্য বা কনটেন্টের মালিকানা দাবি করি না এবং কোনো সরকারি সংস্থার প্রতিনিধিত্বও করি না।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            SettingsModalType.SECURITY -> {
                val points = listOf(
                    if (isBangla) "নাগরিকদের জন্য কোনো অ্যাকাউন্ট, লগইন বা নিবন্ধন প্রয়োজন নেই।" else "Zero citizen accounts, login, or registration required.",
                    if (isBangla) "কোনো বিজ্ঞাপন, পেমেন্ট বা ট্র্যাকিং নেই — ১০০% ফ্রি।" else "No advertisements, no in-app payments, and zero tracking.",
                    if (isBangla) "আপনার সংরক্ষিত বুকমার্ক শুধু আপনার ডিভাইসেই নিরাপদে থাকে।" else "All bookmarks and preferences stay strictly private on your device.",
                    if (isBangla) "সকল সরকারি ওয়েবসাইট সরাসরি আপনার নিরাপদ ব্রাউজারে ওপেন হয়।" else "External portals open directly in your device's browser over HTTPS."
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        points.forEach { pt ->
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = ext.verifiedText, modifier = Modifier.size(17.dp))
                                Text(text = pt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }

            SettingsModalType.ABOUT -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("about_app_modal_body")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isBangla) {
                                "Smart Seba BD একটি স্বাধীন ও বেসরকারিভাবে তৈরি মোবাইল অ্যাপ্লিকেশন। দেশের নাগরিক, শিক্ষার্থী, ব্যবসায়ী ও প্রবাসীদের জন্য সকল গুরুত্বপূর্ণ সরকারি দপ্তর, জাতীয় তথ্য বাতায়ন এবং বিভাগ-জেলা-উপজেলা-ইউনিয়ন পর্যায়ের সেবা লিংক এক ঠিকানায় সহজলভ্য করার উদ্দেশ্যে এটি তৈরি করা হয়েছে।"
                            } else {
                                "Smart Seba BD is an independent, privately developed public directory app built to help citizens, students, businesses, and expats quickly reach official Bangladesh portals, ministries, directorates, and division-to-union administrative websites in one clean place."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        HorizontalDivider(color = ext.cardBorder, thickness = 0.8.dp)
                        Text(
                            text = if (isBangla) {
                                "অফিসিয়াল তথ্যসূত্র: bangladesh.gov.bd • এটি কোনো সরকারি অ্যাপ নয়।"
                            } else {
                                "Primary Source: bangladesh.gov.bd • Independent citizen directory, not an official government app."
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.verifiedText
                        )
                    }
                }
                Button(
                    onClick = onShareApp,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ext.brandPrimary, contentColor = ext.brandOnPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isBangla) "Smart Seba BD শেয়ার করুন" else "Share Smart Seba BD")
                }
            }

            SettingsModalType.PRIVACY_POLICY -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isBangla) {
                                "১. Smart Seba BD ব্যবহারকারীর নাম, ফোন নম্বর, লোকেশন বা কোনো ব্যক্তিগত তথ্য সংগ্রহ বা সার্ভারে সংরক্ষণ করে না।\n২. আপনার বুকমার্ক, থিম এবং ভাষা পছন্দ কেবল আপনার ফোনের লোকাল স্টোরেজে সংরক্ষিত থাকে।\n৩. কোনো সরকারি পোর্টাল বা ওয়েবসাইট খুললে আপনি সরাসরি সংশ্লিষ্ট সরকারি প্রতিষ্ঠানের নিজস্ব ওয়েবসাইটে প্রবেশ করেন।"
                            } else {
                                "1. Smart Seba BD does not collect, store, or transmit personal user profiles, location history, or credentials.\n2. Your bookmarks, dark/light theme, and language settings remain locally on your device.\n3. Opening any portal takes you directly to that government institution's external website subject to its own privacy notice."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        HorizontalDivider(color = ext.cardBorder, thickness = 0.8.dp)
                        Text(
                            text = if (isBangla) {
                                "ডিসক্লেইমার: এই অ্যাপটি বাংলাদেশ সরকারের কোনো সরকারি অ্যাপ বা অনুমোদিত প্রতিনিধি নয়। সকল লিংক bangladesh.gov.bd ও .gov.bd থেকে জনসাধারণের সুবিধার্থে সংকলিত।"
                            } else {
                                "Disclaimer: Smart Seba BD is not affiliated with or endorsed by the Government of Bangladesh. All portal links originate from publicly available bangladesh.gov.bd and .gov.bd domains."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Button(
                    onClick = {
                        onOpenUrl(
                            if (isBangla) "গোপনীয়তা নীতি" else "Smart Seba BD Privacy Policy",
                            DEVELOPER_PRIVACY_POLICY_URL
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.brandPrimary,
                        contentColor = ext.brandOnPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("privacy_policy_external_link_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PrivacyTip,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isBangla) "অনলাইন প্রাইভেসি পলিসি পড়ুন" else "Read Full Privacy Policy Online",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            SettingsModalType.TERMS -> {
                Text(
                    text = if (isBangla) {
                        "১. এই অ্যাপটি শুধুমাত্র তথ্য ও সরকারি পোর্টালের ডিরেক্টরি সহায়তা হিসেবে বিনামূল্যে প্রদান করা হয়েছে।\n২. কোনো সরকারি সেবা ফি বা ফরম সংক্রান্ত সিদ্ধান্তের জন্য সংশ্লিষ্ট দপ্তরের মূল ওয়েবসাইটের নির্দেশনা চূড়ান্ত বলে গণ্য হবে।\n৩. সরকারি ডোমেইন পরিবর্তিত হলে অ্যাডমিন প্যানেল বা অ্যাপ আপডেটের মাধ্যমে তা সংশোধনযোগ্য।"
                    } else {
                        "1. Smart Seba BD is provided free of charge as a public informational directory to help locate official portals.\n2. All official applications, fees, and service rules are governed exclusively by the respective government authority.\n3. Portal URLs and directory details may be updated over time."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

internal const val DEVELOPER_COMPANY_WEBSITE = "https://jubayerstudiopolicy.blogspot.com"
internal const val DEVELOPER_PRIVACY_POLICY_URL =
    "https://jubayerappsstudio.blogspot.com/p/smart-seba-bd-privacy-policy.html"
internal const val DEVELOPER_OFFICIAL_EMAIL = "iamjubayer@gmail.com"

internal fun formatDeveloperCopyrightYears(
    year: Int = Calendar.getInstance().get(Calendar.YEAR)
): String {
    val startYy = year % 100
    val endYy = (year + 1) % 100
    return String.format(Locale.US, "%02d-%02d", startYy, endYy)
}

@Composable
internal fun DeveloperShowcaseCard(
    isBangla: Boolean,
    onOpenWebsite: () -> Unit,
    onSendEmail: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val developerName = if (isBangla) "আবদুল্লাহ আল জুবায়ের" else "ABDULLAH AL JUBAYER"
    val developerRole = if (isBangla) "ডেভেলপার ও ডিজাইনার" else "Developer & Designer"
    val copyrightYears = remember { formatDeveloperCopyrightYears() }

    val amberStyle = categoryColorStyle("amber")
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 1.5.dp),
        border = BorderStroke(1.dp, amberStyle.iconTint.copy(alpha = if (ext.isDark) 0.28f else 0.18f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_developer_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Atmospheric Header Banner inside Developer Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                ext.brandPrimary.copy(alpha = 0.13f),
                                ext.softMintBg.copy(alpha = 0.72f)
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBangla) "অ্যাপ স্টুডিও" else "APP STUDIO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            ),
                            color = ext.softMintText
                        )

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.8.dp, ext.verifiedText.copy(alpha = 0.28f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = ext.verifiedText,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (isBangla) "ভেরিফাইড ডেভেলপার" else "Verified Developer",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ext.softMintText,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, ext.cardBorder),
                            shadowElevation = 2.dp,
                            modifier = Modifier.size(width = 74.dp, height = 54.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_jubayer_app_studio),
                                contentDescription = "JUBAYER APP STUDIO Logo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(5.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "JUBAYER APP STUDIO",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    letterSpacing = 0.2.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(ext.brandPrimary)
                                )
                                Text(
                                    text = "Innovate. Create. Inspire",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = ext.brandPrimary
                                )
                            }

                            Text(
                                text = if (isBangla) {
                                    "মোবাইল অ্যাপ ও ডিজিটাল নাগরিক সেবা নির্মাতা"
                                } else {
                                    "Mobile Apps & Digital Civic Solutions"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Developer & Designer Name Highlight (Language-sensitive ONLY here)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.softMintBg.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, ext.brandPrimary.copy(alpha = 0.16f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("developer_designer_name_box")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = ext.brandPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(11.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = developerRole,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = ext.softMintText
                            )
                            Text(
                                text = developerName,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Clean Action Tiles (NO raw URLs exposed outside on the card)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DeveloperInfoPillRow(
                        icon = Icons.Rounded.Public,
                        iconTint = ext.brandOnPrimary,
                        iconBg = ext.brandPrimary,
                        trailingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                        label = if (isBangla) "কোম্পানি ওয়েবসাইট" else "COMPANY WEBSITE",
                        value = if (isBangla) "অফিসিয়াল স্টুডিও পোর্টাল ভিজিট করুন" else "Visit official studio portal",
                        containerColor = ext.softMintBg.copy(alpha = 0.42f),
                        onClick = onOpenWebsite,
                        testTag = "developer_website_row"
                    )

                    DeveloperInfoPillRow(
                        icon = Icons.Rounded.Email,
                        iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                        iconBg = MaterialTheme.colorScheme.surfaceVariant,
                        trailingIcon = Icons.Rounded.MailOutline,
                        label = if (isBangla) "অফিসিয়াল ইমেইল" else "OFFICIAL MAIL",
                        value = DEVELOPER_OFFICIAL_EMAIL,
                        containerColor = MaterialTheme.colorScheme.background,
                        onClick = onSendEmail,
                        testTag = "developer_email_row"
                    )
                }

                // Primary Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenWebsite,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ext.brandPrimary,
                            contentColor = ext.brandOnPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("developer_visit_website_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBangla) "ওয়েবসাইট দেখুন" else "Visit Website",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = onSendEmail,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ext.cardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ext.softMintBg.copy(alpha = 0.45f),
                            contentColor = ext.brandPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("developer_send_email_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Email,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBangla) "ইমেইল পাঠান" else "Send Email",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.8.dp)

                // Auto-Updating Copyright Notice
                Text(
                    text = if (isBangla) {
                        "© $copyrightYears JUBAYER APP STUDIO • সর্বস্বত্ব সংরক্ষিত।"
                    } else {
                        "© $copyrightYears JUBAYER APP STUDIO • All rights reserved."
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("developer_copyright_text")
                )
            }
        }
    }
}

@Composable
private fun DeveloperInfoPillRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    trailingIcon: ImageVector,
    label: String,
    value: String,
    containerColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val ext = LocalGovBdColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = iconBg,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp
                    ),
                    color = ext.textMuted
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = ext.brandPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun BrowserAdminPortalPanel(
    isBangla: Boolean,
    isRunning: Boolean,
    lanUrl: String,
    localUrl: String,
    customAppLogoPath: String?,
    cloudUser: CloudAuthUser?,
    cloudSyncActive: Boolean,
    cloudSyncBusy: Boolean,
    cloudVersion: Long,
    onToggleServer: (Boolean) -> Unit,
    onCopyIp: () -> Unit,
    onOpenInBrowser: () -> Unit,
    onOpenExternalBrowser: () -> Unit,
    onOpenCloudPortal: () -> Unit,
    onDownloadCloudPortal: () -> Unit,
    onGoogleSignInResult: (CloudAuthUser) -> Unit,
    onGoogleSignOut: () -> Unit,
    onPushCloudSync: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isEmulatorIp = lanUrl.contains("10.0.2.")
    val workingLocal = localUrl.ifBlank { "http://127.0.0.1:8080" }
    val primaryUrl = if (isEmulatorIp) workingLocal else lanUrl.ifBlank { workingLocal }
    val primaryAdminUrl = if (primaryUrl.isNotBlank()) "${primaryUrl.trimEnd('/')}/admin" else ""
    var isSigningIn by remember { mutableStateOf(false) }
    var signInError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("browser_admin_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, ext.cardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.size(44.dp)
            ) {
                CustomOrBundledLogoImage(
                    pathOrUrl = customAppLogoPath,
                    fallbackRes = R.drawable.ic_govbd_app_logo,
                    contentDescription = if (isBangla) "স্মার্ট সেবা বিডি লোগো" else "Smart Seba BD Logo",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isBangla) "ব্রাউজার অ্যাডমিন পোর্টাল (IP)" else "Browser Admin Portal (IP)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isRunning) ext.softMintBg else ext.emergencyBg
                    ) {
                        Text(
                            text = if (isRunning) {
                                if (isBangla) "চালু" else "Active"
                            } else {
                                if (isBangla) "বন্ধ" else "Stopped"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isRunning) ext.softMintText else ext.emergencyAccent,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = if (isBangla) {
                        "কম্পিউটার বা মোবাইল ব্রাউজার থেকে লোগো, ফন্ট, নাগরিক সেবা ও পোর্টাল পরিবর্তন করুন"
                    } else {
                        "Manage logos, fonts, citizen services & links directly from any browser"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = isRunning,
                onCheckedChange = onToggleServer,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ext.brandOnPrimary,
                    checkedTrackColor = ext.brandPrimary
                ),
                modifier = Modifier.testTag("browser_admin_switch")
            )
        }

        if (isRunning && primaryAdminUrl.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ext.softMintBg.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isEmulatorIp) {
                            if (isBangla) "এই ডিভাইস / Emulator অ্যাডমিন ঠিকানা:" else "This Device / Emulator Admin URL:"
                        } else {
                            if (isBangla) "অ্যাডমিন ওয়েব ঠিকানা (Network IP):" else "Admin Web Address (Network IP):"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = ext.softMintText
                    )
                    Text(
                        text = primaryAdminUrl,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        ),
                        color = ext.brandPrimary,
                        modifier = Modifier.testTag("browser_admin_ip_text")
                    )
                    if (!isEmulatorIp && workingLocal.isNotBlank() && workingLocal != primaryUrl) {
                        Text(
                            text = if (isBangla) "এই ডিভাইসে খুলুন: ${workingLocal.trimEnd('/')}/admin" else "On this device: ${workingLocal.trimEnd('/')}/admin",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ext.amberBg.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, ext.amberText.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isEmulatorIp) {
                        if (isBangla) {
                            "Google-এ সার্চ করলে বা Emulator-এর লোকাল IP (10.0.2.x / 127.0.0.1) অন্য পিসি থেকে লিখলে পাওয়া যাবে না। সরাসরি নিচের ‘অ্যাপেই খুলুন’ বাটনে চাপ দিন — অথবা যেকোনো পিসি/ফোন থেকে লাইভ আপডেট করতে নিচের ‘Cloud HTML’ ডাউনলোড করে ব্যবহার করুন।"
                        } else {
                            "Local emulator IPs cannot be found via Google Search or external PCs. Tap 'Open In App' below to open the Admin Portal immediately, or export Cloud HTML to manage from any external browser."
                        }
                    } else {
                        if (isBangla) {
                            "গুরুত্বপূর্ণ: Google-এ সার্চ না করে একই Wi-Fi-তে থাকা ব্রাউজারের Address Bar-এ http:// সহ পুরো ঠিকানা লিখুন — অথবা নিচের ‘অ্যাপেই খুলুন’ চাপুন।"
                        } else {
                            "Tip: Type the full http:// URL in your browser's address bar (not Google Search) on the same Wi-Fi, or tap 'Open In App'."
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.amberText,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCopyIp,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("browser_admin_copy_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBangla) "লিংক কপি" else "Copy URL",
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onOpenInBrowser,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.brandPrimary,
                        contentColor = ext.brandOnPrimary
                    ),
                    modifier = Modifier
                        .weight(1.45f)
                        .heightIn(min = 48.dp)
                        .testTag("browser_admin_open_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBangla) "অ্যাপেই খুলুন" else "Open In App",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenExternalBrowser,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("browser_admin_external_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInBrowser,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBangla) "Chrome ব্রাউজার" else "Chrome",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onOpenCloudPortal,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("browser_cloud_portal_open_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBangla) "ক্লাউড পোর্টাল" else "Cloud Portal",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            OutlinedButton(
                onClick = onDownloadCloudPortal,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("browser_cloud_portal_download_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isBangla) {
                        "যেকোনো ব্রাউজারে চালাতে Cloud HTML ডাউনলোড করুন"
                    } else {
                        "Download Standalone Cloud Admin HTML"
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Cloud Web Admin Sync (Firebase Firestore + Google Sign-In)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, ext.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cloud_admin_sync_card")
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDone,
                            contentDescription = null,
                            tint = if (cloudSyncActive) ext.verifiedText else ext.brandPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isBangla) "ক্লাউড লাইভ সিংক (Firebase)" else "Cloud Live Sync (Firebase)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (cloudSyncActive) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ext.softMintBg
                        ) {
                            Text(
                                text = if (cloudVersion > 0L) "v$cloudVersion" else if (isBangla) "লাইভ" else "Live",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ext.softMintText,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (cloudUser == null) {
                    Text(
                        text = if (isBangla) {
                            "যেকোনো ব্রাউজার বা AI Studio থেকে রিয়েল-টাইম আপডেট পুশ করতে গুগল অ্যাডমিন অ্যাকাউন্ট দিয়ে সাইন ইন করুন।"
                        } else {
                            "Sign in with Google Admin account to push live cloud updates across all devices."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    GoogleSignInButton(
                        label = if (isBangla) "গুগল দিয়ে অ্যাডমিন সাইন ইন" else "Sign in with Google",
                        isLoading = isSigningIn,
                        testTag = "cloud_google_sign_in_btn",
                        onClick = {
                            signInError = null
                            isSigningIn = true
                            scope.launch {
                                val res = GoogleAuthHelper.signInWithGoogle(context)
                                isSigningIn = false
                                res.onSuccess { user ->
                                    onGoogleSignInResult(user)
                                }.onFailure { err ->
                                    signInError = if (err is GetCredentialCancellationException) {
                                        if (isBangla) "সাইন-ইন বাতিল করা হয়েছে, আবার চেষ্টা করুন।"
                                        else "Sign-in was cancelled. Please select an account to continue."
                                    } else {
                                        err.localizedMessage ?: "Sign-in failed"
                                    }
                                }
                            }
                        }
                    )
                    if (!signInError.isNullOrBlank()) {
                        Text(
                            text = signInError.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.emergencyAccent
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cloudUser.email ?: cloudUser.displayName ?: cloudUser.uid,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (cloudUser.isAdmin) {
                                    if (isBangla) "অ্যাডমিন অনুমোদিত • লাইভ সিংক সক্রিয়" else "Verified Admin • Live Sync Enabled"
                                } else {
                                    if (isBangla) "সাইন ইন সম্পন্ন (Read Sync)" else "Signed In (Personal Sync)"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (cloudUser.isAdmin) ext.verifiedText else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = onGoogleSignOut,
                            modifier = Modifier.testTag("cloud_google_sign_out_btn")
                        ) {
                            Text(if (isBangla) "সাইন আউট" else "Sign Out")
                        }
                    }

                    if (cloudUser.isAdmin) {
                        Button(
                            onClick = onPushCloudSync,
                            enabled = !cloudSyncBusy,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ext.brandPrimary,
                                contentColor = ext.brandOnPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("cloud_push_sync_btn")
                        ) {
                            if (cloudSyncBusy) {
                                CircularProgressIndicator(
                                    color = ext.brandOnPrimary,
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.CloudUpload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = if (isBangla) "ক্লাউডে লাইভ আপডেট পুশ করুন" else "Push Changes to Cloud Live",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}


