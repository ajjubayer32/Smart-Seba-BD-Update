package com.example.ui

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.model.RelatedServiceItem
import com.example.model.SearchSuggestion
import com.example.model.SearchSuggestionTarget
import com.example.ui.components.CustomLogoPaths
import com.example.ui.components.GovBdBottomBar
import com.example.ui.components.GovBdTopAppBar
import com.example.ui.components.LocalCustomLogos
import com.example.ui.components.MainTab
import com.example.ui.components.PortalDetailBottomSheet
import com.example.ui.screens.BangladeshScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CategoryDetailScreen
import com.example.ui.screens.CategoryDetailTarget
import com.example.ui.screens.CitizenServicesScreen
import com.example.ui.screens.GovBdSplashScreen
import com.example.ui.screens.HelplinesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OtherHubScreen
import com.example.ui.screens.PrivateDirectoryScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WebViewScreen
import com.example.ui.theme.GovBdTheme
import com.example.ui.theme.LocalGovBdColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object GovBdRoutes {
    const val MAIN = "main"
    const val SAVED = "saved"
    const val SETTINGS = "settings"
    const val ADMIN_WEBVIEW = "admin_webview"
}

private sealed interface SecondaryDestination {
    data class CategoryDetail(val target: CategoryDetailTarget) : SecondaryDestination
    data object CitizenServices : SecondaryDestination
    data object Offices : SecondaryDestination
    data object Bangladesh : SecondaryDestination
    data object Helplines : SecondaryDestination
}

@Composable
fun GovBdApp(
    viewModel: GovBdViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = !uiState.isDarkMode
            }
        }
    }

    GovBdTheme(
        darkTheme = uiState.isDarkMode
    ) {
        CompositionLocalProvider(
            LocalCustomLogos provides CustomLogoPaths(
                appLogoPath = uiState.brandingPatch.customAppLogoPath,
                govtSealPath = uiState.brandingPatch.customGovtSealPath
            )
        ) {
            val ext = LocalGovBdColors.current
            val navController = rememberNavController()
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val snackbarHostState = remember { SnackbarHostState() }

            var currentTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
            var secondaryStack by remember { mutableStateOf<List<SecondaryDestination>>(emptyList()) }
            var showSplash by rememberSaveable { mutableStateOf(true) }
            var activeSuggestionDetail by remember { mutableStateOf<SearchSuggestionTarget.OpenPortal?>(null) }

            val homeListState = rememberLazyListState()
            val citizenListState = rememberLazyListState()
            val otherHubListState = rememberLazyListState()
            val privateListState = rememberLazyListState()
            val savedListState = rememberLazyListState()
            val officesListState = rememberLazyListState()
            val bangladeshListState = rememberLazyListState()
            val helplinesListState = rememberLazyListState()
            val settingsListState = rememberLazyListState()
            val detailListStates = remember { mutableStateMapOf<String, LazyListState>() }
            val detailQueries = remember { mutableStateMapOf<String, String>() }

            val searchFocusRequester = remember { FocusRequester() }
            var pendingSearchFocus by remember { mutableStateOf(false) }

            val appTitle = if (uiState.isBangla) uiState.effectiveAppNameBn else uiState.effectiveAppNameEn
            val appTagline = if (uiState.isBangla) uiState.effectiveTaglineBn else uiState.effectiveTaglineEn

            LaunchedEffect(showSplash) {
                if (showSplash) {
                    delay(1600L)
                    showSplash = false
                }
            }

            LaunchedEffect(currentTab, secondaryStack, pendingSearchFocus) {
                if (pendingSearchFocus && currentTab == MainTab.HOME && secondaryStack.isEmpty()) {
                    delay(80L)
                    runCatching { searchFocusRequester.requestFocus() }
                    pendingSearchFocus = false
                }
            }

            LaunchedEffect(uiState.cloudSyncMessage) {
                val msg = uiState.cloudSyncMessage ?: return@LaunchedEffect
                snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
                viewModel.clearCloudSyncMessage()
            }

            val currentUiState by rememberUpdatedState(uiState)
            val currentTabState by rememberUpdatedState(currentTab)
            val currentSecondaryStack by rememberUpdatedState(secondaryStack)

            val openExternalBrowser: (String) -> Unit = remember(context, scope, snackbarHostState) {
                { rawUrl ->
                    val trimmed = rawUrl.trim()
                    val normalizedUrl = if (
                        trimmed.startsWith("http://", ignoreCase = true) ||
                        trimmed.startsWith("https://", ignoreCase = true) ||
                        trimmed.startsWith("mailto:", ignoreCase = true) ||
                        trimmed.startsWith("tel:", ignoreCase = true)
                    ) {
                        trimmed
                    } else {
                        "https://$trimmed"
                    }
                    runCatching {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalizedUrl)).apply {
                            addCategory(Intent.CATEGORY_BROWSABLE)
                            if (context !is Activity) {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                        }
                        context.startActivity(intent)
                    }.onFailure {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                if (currentUiState.isBangla) {
                                    "এক্সটার্নাল ব্রাউজারে লিংকটি খোলা যায়নি"
                                } else {
                                    "Unable to open link in external browser"
                                }
                            )
                        }
                    }
                }
            }

            var inAppWebTitle by rememberSaveable { mutableStateOf("Smart Seba BD Admin Portal") }
            var inAppWebUrl by rememberSaveable { mutableStateOf("") }

            val openInAppWebView: (title: String, url: String) -> Unit = remember(navController) {
                { title, url ->
                    val trimmed = url.trim()
                    val normalizedUrl = if (
                        trimmed.startsWith("http://", ignoreCase = true) ||
                        trimmed.startsWith("https://", ignoreCase = true)
                    ) {
                        trimmed
                    } else {
                        "https://$trimmed"
                    }
                    inAppWebTitle = title.ifBlank {
                        if (currentUiState.isBangla) "সরকারি স্বাস্থ্য পোর্টাল" else "Govt Health Portal"
                    }
                    inAppWebUrl = normalizedUrl
                    navController.navigate(GovBdRoutes.ADMIN_WEBVIEW) { launchSingleTop = true }
                }
            }

            val openPortal: (title: String, url: String, itemId: String?) -> Unit = remember(navController, openExternalBrowser) {
                { title, url, _ ->
                    val trimmed = url.trim()
                    val isLocalAdminTarget = (
                        trimmed.contains("://127.0.0.1", ignoreCase = true) ||
                            trimmed.contains("://localhost", ignoreCase = true) ||
                            trimmed.contains("://10.0.2.", ignoreCase = true)
                        ) && !trimmed.contains("/api/download-cloud-portal", ignoreCase = true)
                    if (isLocalAdminTarget) {
                        val normalizedLocal = trimmed.replace(
                            Regex("https?://10\\.0\\.2\\.\\d+"),
                            "http://127.0.0.1"
                        )
                        inAppWebTitle = title.ifBlank {
                            if (currentUiState.isBangla) "ব্রাউজার অ্যাডমিন পোর্টাল" else "Browser Admin Portal"
                        }
                        inAppWebUrl = normalizedLocal
                        navController.navigate(GovBdRoutes.ADMIN_WEBVIEW) { launchSingleTop = true }
                    } else {
                        openExternalBrowser(url)
                    }
                }
            }

            val handleTogglePin: (String, String?) -> Unit = remember(viewModel, scope, snackbarHostState) {
                { id, label ->
                    val stateSnapshot = currentUiState
                    val willPin = id !in stateSnapshot.pinnedIdsSet
                    viewModel.togglePinItem(id)
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        val msg = if (stateSnapshot.isBangla) {
                            if (willPin) {
                                if (!label.isNullOrBlank()) "★ \"$label\" পিন করা হয়েছে" else "★ সেভড তালিকায় পিন করা হয়েছে"
                            } else {
                                if (!label.isNullOrBlank()) "\"$label\" আনপিন করা হয়েছে" else "পিন সরানো হয়েছে"
                            }
                        } else {
                            if (willPin) {
                                if (!label.isNullOrBlank()) "★ Pinned \"$label\"" else "★ Pinned to Saved"
                            } else {
                                if (!label.isNullOrBlank()) "Unpinned \"$label\"" else "Removed from Pinned"
                            }
                        }
                        snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
                    }
                }
            }

            val copyText: (String, String) -> Unit = remember(context, scope, snackbarHostState) {
                { label, text ->
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        val isBanglaNow = currentUiState.isBangla
                        val msg = when {
                            label.equals("SWIFT", ignoreCase = true) && isBanglaNow ->
                                "SWIFT কোড $text কপি হয়েছে — ব্যবহারের আগে ব্যাংকের শাখায় নিশ্চিত হয়ে নিন"
                            label.equals("SWIFT", ignoreCase = true) ->
                                "SWIFT $text copied — confirm exact branch SWIFT with your bank before transfer"
                            isBanglaNow -> "$text কপি করা হয়েছে"
                            else -> "Copied $text to clipboard"
                        }
                        snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
                    }
                }
            }

            val handleSuggestionTarget: (SearchSuggestionTarget) -> Unit = remember(viewModel, detailQueries) {
                { target ->
                    val stateSnapshot = currentUiState
                    val activeTab = currentTabState
                    val activeQuery = if (activeTab == MainTab.HOME) {
                        stateSnapshot.homeSearchQuery
                    } else {
                        stateSnapshot.directorySearchQuery
                    }
                    if (activeQuery.isNotBlank()) {
                        viewModel.recordSearchQuery(activeQuery)
                    }
                    when (target) {
                        is SearchSuggestionTarget.OpenPortal -> {
                            activeSuggestionDetail = target
                        }
                        is SearchSuggestionTarget.ApplyQuery -> {
                            if (activeTab == MainTab.HOME) {
                                viewModel.setHomeSearchQuery(target.query)
                            } else {
                                viewModel.setDirectorySearchQuery(target.query)
                            }
                        }
                        is SearchSuggestionTarget.OpenHelpline -> {
                            viewModel.setHelplineSearchQuery(target.number)
                            secondaryStack = listOf(SecondaryDestination.Helplines)
                        }
                        is SearchSuggestionTarget.OpenAdminLocation -> {
                            secondaryStack = listOf(SecondaryDestination.Bangladesh)
                            when {
                                target.upazilaId != null && target.districtId != null -> {
                                    viewModel.selectAdminUpazila(target.divisionId, target.districtId, target.upazilaId)
                                }
                                target.districtId != null -> {
                                    viewModel.selectAdminDistrict(target.divisionId, target.districtId)
                                }
                                else -> {
                                    viewModel.selectAdminDivision(target.divisionId)
                                }
                            }
                        }
                        is SearchSuggestionTarget.OpenCategory -> {
                            if (target.categoryKey == "bangladesh") {
                                secondaryStack = listOf(SecondaryDestination.Bangladesh)
                            } else {
                                val detailTarget = when (target.categoryKey) {
                                    "nagorik_seba" -> CategoryDetailTarget.NagorikSeba
                                    "school" -> CategoryDetailTarget.SchoolInstitutes
                                    "college_school" -> CategoryDetailTarget.CollegeSchoolInstitutes
                                    "technical" -> CategoryDetailTarget.TechnicalInstitutes
                                    "govt_technical" -> CategoryDetailTarget.GovtTechnicalInstitutes
                                    "madrasah" -> CategoryDetailTarget.MadrasahInstitutes
                                    "professional" -> CategoryDetailTarget.ProfessionalInstitutes
                                    "public_univ" -> CategoryDetailTarget.PublicUniversities
                                    "priv_univ" -> CategoryDetailTarget.PrivateInternationalUniversities
                                    "hospitals" -> CategoryDetailTarget.GovernmentHospitals
                                    "thana" -> CategoryDetailTarget.ThanaDirectory
                                    "post_office" -> CategoryDetailTarget.PostOfficeDirectory
                                    "fire_station" -> CategoryDetailTarget.FireStationDirectory
                                    "mfs" -> CategoryDetailTarget.MfsServices
                                    "telecom" -> CategoryDetailTarget.MobileOperators
                                    "govt_banks" -> CategoryDetailTarget.AllGovtBanks
                                    else -> CategoryDetailTarget.AllOrgCategories
                                }
                                if (!target.initialQuery.isNullOrBlank()) {
                                    detailQueries[detailTarget.stateKey] = target.initialQuery
                                }
                                secondaryStack = listOf(SecondaryDestination.CategoryDetail(detailTarget))
                            }
                        }
                    }
                }
            }

            val handleSuggestionClick: (SearchSuggestion) -> Unit = remember(handleSuggestionTarget) {
                { suggestion -> handleSuggestionTarget(suggestion.target) }
            }

            val handleRelatedClick: (RelatedServiceItem) -> Unit = remember(handleSuggestionTarget) {
                { item -> handleSuggestionTarget(item.target) }
            }

            val dialNumber: (String) -> Unit = remember(context, scope, snackbarHostState) {
                { number ->
                    runCatching {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
                        context.startActivity(intent)
                    }.onFailure {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                if (currentUiState.isBangla) "ডায়ালার খোলা যায়নি" else "Unable to open phone dialer"
                            )
                        }
                    }
                }
            }

            val sendEmail: (String) -> Unit = remember(context, scope, snackbarHostState) {
                { emailAddress ->
                    runCatching {
                        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$emailAddress")).apply {
                            putExtra(Intent.EXTRA_EMAIL, arrayOf(emailAddress))
                            if (context !is Activity) {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                        }
                        context.startActivity(intent)
                    }.onFailure {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                if (currentUiState.isBangla) "ইমেইল অ্যাপ খোলা যায়নি" else "Unable to open email app"
                            )
                        }
                    }
                }
            }

            val shareText: (String, String) -> Unit = remember(context) {
                { subject, body ->
                    runCatching {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, subject)
                            putExtra(Intent.EXTRA_TEXT, body)
                        }
                        context.startActivity(Intent.createChooser(intent, subject))
                    }
                }
            }

            val openBangladeshLocation: (String?, String?, String?) -> Unit = remember(viewModel) {
                { divId, distId, upzId ->
                    secondaryStack = currentSecondaryStack + SecondaryDestination.Bangladesh
                    when {
                        upzId != null && distId != null && divId != null -> viewModel.selectAdminUpazila(divId, distId, upzId)
                        distId != null && divId != null -> viewModel.selectAdminDistrict(divId, distId)
                        divId != null -> viewModel.selectAdminDivision(divId)
                        else -> viewModel.resetAdminExplorer()
                    }
                }
            }

            val popSecondary: () -> Unit = remember(viewModel) {
                {
                    val stack = currentSecondaryStack
                    if (stack.isNotEmpty()) {
                        val currentTop = stack.last()
                        if (currentTop == SecondaryDestination.Bangladesh && currentUiState.selectedAdminDivision != null) {
                            viewModel.navigateAdminUp()
                        } else {
                            secondaryStack = stack.dropLast(1)
                        }
                    }
                }
            }

            val selectBottomTab: (MainTab) -> Unit = remember(scope, homeListState, citizenListState, otherHubListState, privateListState, helplinesListState) {
                { tab ->
                    if (tab == currentTabState && currentSecondaryStack.isEmpty()) {
                        scope.launch {
                            when (tab) {
                                MainTab.HOME -> homeListState.animateScrollToItem(0)
                                MainTab.CITIZEN_SERVICES -> citizenListState.animateScrollToItem(0)
                                MainTab.OTHER -> otherHubListState.animateScrollToItem(0)
                                MainTab.PRIVATE -> privateListState.animateScrollToItem(0)
                                MainTab.HELPLINES -> helplinesListState.animateScrollToItem(0)
                            }
                        }
                    } else {
                        secondaryStack = emptyList()
                        currentTab = tab
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = GovBdRoutes.MAIN
                ) {
                    composable(GovBdRoutes.MAIN) {
                        BackHandler(enabled = secondaryStack.isNotEmpty() || currentTab != MainTab.HOME) {
                            if (secondaryStack.isNotEmpty()) {
                                popSecondary()
                            } else {
                                currentTab = MainTab.HOME
                            }
                        }

                        Box(modifier = Modifier.fillMaxSize()) {
                            Scaffold(
                                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                                topBar = {
                                    GovBdTopAppBar(
                                        isBangla = uiState.isBangla,
                                        pinnedCount = uiState.totalPinnedAndSavedCount,
                                        onSearchClick = {
                                            secondaryStack = emptyList()
                                            currentTab = MainTab.HOME
                                            pendingSearchFocus = true
                                        },
                                        onOpenSaved = {
                                            navController.navigate(GovBdRoutes.SAVED) { launchSingleTop = true }
                                        },
                                        onOpenSettings = {
                                            navController.navigate(GovBdRoutes.SETTINGS) { launchSingleTop = true }
                                        },
                                        appTitle = appTitle,
                                        appTagline = appTagline
                                    )
                                },
                                bottomBar = {
                                    GovBdBottomBar(
                                        currentTab = currentTab,
                                        isBangla = uiState.isBangla,
                                        onSelectTab = selectBottomTab
                                    )
                                }
                            ) { innerPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        when {
                                            uiState.isLoading -> {
                                                Box(
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    CircularProgressIndicator(color = ext.brandPrimary)
                                                }
                                            }
                                            uiState.errorMessage != null -> {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .padding(24.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = uiState.errorMessage ?: "Error loading directory",
                                                        color = MaterialTheme.colorScheme.error
                                                    )
                                                }
                                            }
                                            secondaryStack.isNotEmpty() -> {
                                                when (val active = secondaryStack.last()) {
                                                    is SecondaryDestination.CategoryDetail -> {
                                                        val stateKey = active.target.stateKey
                                                        val detailState = detailListStates.getOrPut(stateKey) { LazyListState() }
                                                        CategoryDetailScreen(
                                                            target = active.target,
                                                            uiState = uiState,
                                                            onBack = popSecondary,
                                                            onSelectSubTarget = { nextTarget ->
                                                                secondaryStack = secondaryStack + SecondaryDestination.CategoryDetail(nextTarget)
                                                            },
                                                            onOpenUrl = { title, url -> openPortal(title, url, null) },
                                                            onOpenInAppUrl = openInAppWebView,
                                                            onTogglePin = { id -> handleTogglePin(id, null) },
                                                            onDialNumber = dialNumber,
                                                            onCopyText = copyText,
                                                            onSendEmail = sendEmail,
                                                            listState = detailState,
                                                            searchQuery = detailQueries[stateKey].orEmpty(),
                                                            onSearchQueryChange = { detailQueries[stateKey] = it }
                                                        )
                                                    }
                                                    SecondaryDestination.CitizenServices -> {
                                                        Column(modifier = Modifier.fillMaxSize()) {
                                                            SecondaryTopStrip(
                                                                title = if (uiState.isBangla) "নাগরিক সেবা ডিরেক্টরি" else "Citizen Services",
                                                                isBangla = uiState.isBangla,
                                                                onBack = popSecondary
                                                            )
                                                            CitizenServicesScreen(
                                                                uiState = uiState,
                                                                onSearchQueryChange = viewModel::setCitizenSearchQuery,
                                                                onSelectCategory = viewModel::selectCitizenCategory,
                                                                onOpenUrl = { title, url -> openPortal(title, url, null) },
                                                                onDialNumber = dialNumber,
                                                                onTogglePin = handleTogglePin,
                                                                listState = citizenListState,
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                    }
                                                    SecondaryDestination.Offices -> {
                                                        Column(modifier = Modifier.fillMaxSize()) {
                                                            SecondaryTopStrip(
                                                                title = if (uiState.isBangla) "দপ্তরসমূহ ও মন্ত্রণালয়" else "Offices & Ministries",
                                                                isBangla = uiState.isBangla,
                                                                onBack = popSecondary
                                                            )
                                                            CategoriesScreen(
                                                                uiState = uiState,
                                                                onSearchQueryChange = viewModel::setDirectorySearchQuery,
                                                                onSuggestionClick = handleSuggestionClick,
                                                                onSelectCategory = viewModel::selectCategory,
                                                                onCycleSortOrder = viewModel::cycleSortOrder,
                                                                onToggleDivisionExpanded = viewModel::toggleDivisionExpanded,
                                                                onOpenUrl = { title, url -> openPortal(title, url, null) },
                                                                onToggleBookmark = viewModel::toggleBookmark,
                                                                onOpenHelplines = {
                                                                    secondaryStack = secondaryStack + SecondaryDestination.Helplines
                                                                },
                                                                onTogglePin = handleTogglePin,
                                                                listState = officesListState,
                                                                onSearchSubmit = viewModel::recordSearchQuery,
                                                                onSelectRecentSearch = viewModel::recordSearchQuery,
                                                                onRemoveRecentSearch = viewModel::removeRecentSearchQuery,
                                                                onClearRecentSearches = viewModel::clearRecentSearchQueries,
                                                                onRelatedClick = handleRelatedClick,
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                    }
                                                    SecondaryDestination.Bangladesh -> {
                                                        Column(modifier = Modifier.fillMaxSize()) {
                                                            SecondaryTopStrip(
                                                                title = if (uiState.isBangla) "বাংলাদেশ প্রশাসনিক ডিরেক্টরি" else "Bangladesh Explorer",
                                                                isBangla = uiState.isBangla,
                                                                onBack = { secondaryStack = secondaryStack.dropLast(1) }
                                                            )
                                                            BangladeshScreen(
                                                                uiState = uiState,
                                                                onSearchQueryChange = viewModel::setAdminSearchQuery,
                                                                onResetExplorer = viewModel::resetAdminExplorer,
                                                                onSelectDivision = { divId -> viewModel.selectAdminDivision(divId) },
                                                                onSelectDistrict = viewModel::selectAdminDistrict,
                                                                onSelectUpazila = viewModel::selectAdminUpazila,
                                                                onNavigateUp = viewModel::navigateAdminUp,
                                                                onOpenUrl = { title, url -> openPortal(title, url, null) },
                                                                onTogglePin = handleTogglePin,
                                                                listState = bangladeshListState,
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                    }
                                                    SecondaryDestination.Helplines -> {
                                                        Column(modifier = Modifier.fillMaxSize()) {
                                                            SecondaryTopStrip(
                                                                title = if (uiState.isBangla) "জাতীয় জরুরি হেল্পলাইন" else "Emergency Helplines",
                                                                isBangla = uiState.isBangla,
                                                                onBack = popSecondary
                                                            )
                                                            HelplinesScreen(
                                                                uiState = uiState,
                                                                onSearchQueryChange = viewModel::setHelplineSearchQuery,
                                                                onSelectFilter = viewModel::selectHelplineFilter,
                                                                onDialNumber = dialNumber,
                                                                onCopyNumber = { num -> copyText("Helpline", num) },
                                                                onOpenUrl = { title, url -> openPortal(title, url, null) },
                                                                listState = helplinesListState,
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            else -> {
                                                when (currentTab) {
                                                    MainTab.HOME -> HomeScreen(
                                                        uiState = uiState,
                                                        onSearchQueryChange = viewModel::setHomeSearchQuery,
                                                        onSuggestionClick = handleSuggestionClick,
                                                        onOpenUrl = { title, url -> openPortal(title, url, null) },
                                                        onOpenInAppUrl = openInAppWebView,
                                                        onToggleBookmark = viewModel::toggleBookmark,
                                                        onTogglePin = { id -> handleTogglePin(id, null) },
                                                        onOpenCategoryDetail = { target ->
                                                            secondaryStack = listOf(SecondaryDestination.CategoryDetail(target))
                                                        },
                                                        onOpenCitizenServices = {
                                                            secondaryStack = listOf(SecondaryDestination.CitizenServices)
                                                        },
                                                        onOpenOffices = {
                                                            viewModel.selectCategory(GovBdUiState.CATEGORY_ALL)
                                                            secondaryStack = listOf(SecondaryDestination.Offices)
                                                        },
                                                        onOpenBangladesh = openBangladeshLocation,
                                                        onOpenHelplines = {
                                                            secondaryStack = listOf(SecondaryDestination.Helplines)
                                                        },
                                                        onDialNumber = dialNumber,
                                                        onCopyText = copyText,
                                                        searchFocusRequester = searchFocusRequester,
                                                        listState = homeListState,
                                                        onSearchSubmit = viewModel::recordSearchQuery,
                                                        onSelectRecentSearch = viewModel::recordSearchQuery,
                                                        onRemoveRecentSearch = viewModel::removeRecentSearchQuery,
                                                        onClearRecentSearches = viewModel::clearRecentSearchQueries,
                                                        onRelatedClick = handleRelatedClick
                                                    )

                                                    MainTab.CITIZEN_SERVICES -> CitizenServicesScreen(
                                                        uiState = uiState,
                                                        onSearchQueryChange = viewModel::setCitizenSearchQuery,
                                                        onSelectCategory = viewModel::selectCitizenCategory,
                                                        onOpenUrl = { title, url -> openPortal(title, url, null) },
                                                        onDialNumber = dialNumber,
                                                        onTogglePin = handleTogglePin,
                                                        listState = citizenListState
                                                    )

                                                    MainTab.OTHER -> OtherHubScreen(
                                                        uiState = uiState,
                                                        onOpenOffices = {
                                                            viewModel.selectCategory(GovBdUiState.CATEGORY_ALL)
                                                            secondaryStack = listOf(SecondaryDestination.Offices)
                                                        },
                                                        onOpenBangladesh = {
                                                            viewModel.resetAdminExplorer()
                                                            secondaryStack = listOf(SecondaryDestination.Bangladesh)
                                                        },
                                                        onOpenHelplines = {
                                                            secondaryStack = listOf(SecondaryDestination.Helplines)
                                                        },
                                                        onOpenCategoryDetail = { target ->
                                                            secondaryStack = listOf(SecondaryDestination.CategoryDetail(target))
                                                        },
                                                        onOpenUrl = { title, url -> openPortal(title, url, null) },
                                                        onOpenNagorikSeba = { initialQuery ->
                                                            detailQueries[CategoryDetailTarget.NagorikSeba.stateKey] = initialQuery.orEmpty()
                                                            secondaryStack = listOf(SecondaryDestination.CategoryDetail(CategoryDetailTarget.NagorikSeba))
                                                        },
                                                        listState = otherHubListState
                                                    )

                                                    MainTab.PRIVATE -> PrivateDirectoryScreen(
                                                        uiState = uiState,
                                                        onOpenCategoryDetail = { target ->
                                                            secondaryStack = listOf(SecondaryDestination.CategoryDetail(target))
                                                        },
                                                        onOpenUrl = { title, url -> openPortal(title, url, null) },
                                                        onTogglePin = handleTogglePin,
                                                        onDialNumber = dialNumber,
                                                        onCopyText = copyText,
                                                        listState = privateListState
                                                    )

                                                    MainTab.HELPLINES -> HelplinesScreen(
                                                        uiState = uiState,
                                                        onSearchQueryChange = viewModel::setHelplineSearchQuery,
                                                        onSelectFilter = viewModel::selectHelplineFilter,
                                                        onDialNumber = dialNumber,
                                                        onCopyNumber = { num -> copyText("Helpline", num) },
                                                        onOpenUrl = { title, url -> openPortal(title, url, null) },
                                                        listState = helplinesListState
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    composable(GovBdRoutes.SAVED) {
                        Scaffold(
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                            topBar = {
                                GovBdTopAppBar(
                                    isBangla = uiState.isBangla,
                                    pinnedCount = uiState.totalPinnedAndSavedCount,
                                    onSearchClick = {
                                        navController.popBackStack(GovBdRoutes.MAIN, inclusive = false)
                                        secondaryStack = emptyList()
                                        currentTab = MainTab.HOME
                                        pendingSearchFocus = true
                                    },
                                    onOpenSaved = {},
                                    onOpenSettings = {
                                        navController.navigate(GovBdRoutes.SETTINGS) { launchSingleTop = true }
                                    },
                                    appTitle = appTitle,
                                    appTagline = appTagline
                                )
                            }
                        ) { innerPadding ->
                            SavedScreen(
                                uiState = uiState,
                                onSearchQueryChange = viewModel::setSavedSearchQuery,
                                onSelectSavedFilter = viewModel::selectSavedFilter,
                                onOpenUrl = { title, url -> openPortal(title, url, null) },
                                onToggleBookmark = viewModel::toggleBookmark,
                                onTogglePin = viewModel::togglePinItem,
                                onMovePinnedItem = viewModel::movePinnedItem,
                                onBrowseAllServices = {
                                    currentTab = MainTab.HOME
                                    secondaryStack = listOf(SecondaryDestination.CategoryDetail(CategoryDetailTarget.AllOrgCategories))
                                    navController.popBackStack()
                                },
                                onBack = { navController.popBackStack() },
                                listState = savedListState,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }

                    composable(GovBdRoutes.SETTINGS) {
                        Scaffold(
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                            topBar = {
                                GovBdTopAppBar(
                                    isBangla = uiState.isBangla,
                                    pinnedCount = uiState.totalPinnedAndSavedCount,
                                    onSearchClick = {
                                        navController.popBackStack(GovBdRoutes.MAIN, inclusive = false)
                                        secondaryStack = emptyList()
                                        currentTab = MainTab.HOME
                                        pendingSearchFocus = true
                                    },
                                    onOpenSaved = {
                                        navController.navigate(GovBdRoutes.SAVED) {
                                            popUpTo(GovBdRoutes.SETTINGS) { inclusive = true }
                                            launchSingleTop = true
                                        }
                                    },
                                    onOpenSettings = {},
                                    appTitle = appTitle,
                                    appTagline = appTagline
                                )
                            }
                        ) { innerPadding ->
                            SettingsScreen(
                                uiState = uiState,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onToggleDarkMode = viewModel::toggleDarkMode,
                                onSetNotificationsEnabled = viewModel::setNotificationsEnabled,
                                onSetEnableLiveSuggestions = viewModel::setEnableLiveSuggestions,
                                onSetEnableTypoTolerantSearch = viewModel::setEnableTypoTolerantSearch,
                                onSetShowQuickHelplines = viewModel::setShowQuickHelplines,
                                onRefreshData = {
                                    viewModel.refreshDirectoryData()
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (uiState.isBangla) {
                                                "সরকারি তথ্য ও দপ্তর তালিকা হালনাগাদ করা হয়েছে"
                                            } else {
                                                "Government directory refreshed (${uiState.allWebsites.size} portals)"
                                            }
                                        )
                                    }
                                },
                                onClearCache = {
                                    viewModel.clearAppCache()
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (uiState.isBangla) "অ্যাপ ক্যাশ পরিষ্কার করা হয়েছে" else "App cache cleared"
                                        )
                                    }
                                },
                                onClearAllBookmarks = {
                                    viewModel.clearAllBookmarks()
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (uiState.isBangla) "সব পিন ও বুকমার্ক মুছে ফেলা হয়েছে" else "All pins and bookmarks cleared"
                                        )
                                    }
                                },
                                onOpenSaved = {
                                    navController.navigate(GovBdRoutes.SAVED) {
                                        popUpTo(GovBdRoutes.SETTINGS) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                },
                                onToggleAdminServer = viewModel::toggleAdminServer,
                                onGoogleSignInResult = viewModel::onCloudUserSignedIn,
                                onGoogleSignOut = viewModel::signOutCloud,
                                onPushCloudSync = viewModel::pushLocalAdminToCloud,
                                onCopyText = copyText,
                                onOpenUrl = { title, url -> openPortal(title, url, null) },
                                onOpenExternalUrl = openExternalBrowser,
                                onSendEmail = sendEmail,
                                onDialNumber = dialNumber,
                                onRateApp = {
                                    runCatching {
                                        val intent = Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("market://details?id=${context.packageName}")
                                        )
                                        context.startActivity(intent)
                                    }.onFailure {
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                if (uiState.isBangla) "আপনার মূল্যবান মতামতের জন্য ধন্যবাদ!" else "Thank you for rating Smart Seba BD!"
                                            )
                                        }
                                    }
                                },
                                onShareApp = {
                                    shareText(
                                        "Smart Seba BD - Bangladesh Citizen Portal Directory",
                                        "Access Bangladesh government websites, citizen services, 8 divisions, 64 districts & 502 upazilas in one free app. Source: https://bangladesh.gov.bd"
                                    )
                                },
                                onBack = { navController.popBackStack() },
                                listState = settingsListState,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }

                    composable(GovBdRoutes.ADMIN_WEBVIEW) {
                        val fallbackUrl = uiState.adminLocalUrl.ifBlank { "http://127.0.0.1:8080/admin" }
                        WebViewScreen(
                            initialTitle = inAppWebTitle,
                            initialUrl = inAppWebUrl.ifBlank { fallbackUrl },
                            isBangla = uiState.isBangla,
                            isBookmarked = null,
                            onToggleBookmark = null,
                            onClose = { navController.popBackStack() },
                            onOpenExternal = openExternalBrowser,
                            onShareUrl = shareText,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Portal Details Sheet when user taps a Search Suggestion
                val detailTarget = activeSuggestionDetail
                if (detailTarget != null) {
                    val website = detailTarget.website
                        ?: uiState.allWebsites.firstOrNull { it.id == detailTarget.itemId }
                    val itemId = detailTarget.itemId ?: website?.id
                    val isBookmarked = itemId?.let { it in uiState.bookmarkedIds }
                    val categoryLabel = website?.let {
                        if (uiState.isBangla) it.categoryNameBn else it.categoryNameEn
                    }
                    val subtitle = detailTarget.subtitle?.takeIf { it.isNotBlank() }
                        ?: website?.let { if (uiState.isBangla) it.descriptionBn else it.description }
                        ?: ""

                    PortalDetailBottomSheet(
                        title = detailTarget.title,
                        subtitle = subtitle,
                        categoryLabel = categoryLabel,
                        url = detailTarget.url,
                        website = website,
                        isBookmarked = isBookmarked,
                        isBangla = uiState.isBangla,
                        onToggleBookmark = itemId?.let { id -> { viewModel.toggleBookmark(id) } },
                        onOpenExternal = { url -> openPortal(detailTarget.title, url, itemId) },
                        onCopyUrl = { url -> copyText("Portal URL", url) },
                        onDismiss = { activeSuggestionDetail = null }
                    )
                }

                AnimatedVisibility(
                    visible = showSplash,
                    exit = fadeOut(animationSpec = tween(durationMillis = 350))
                ) {
                    GovBdSplashScreen()
                }
            }
        }
    }
}

@Composable
private fun SecondaryTopStrip(
    title: String,
    isBangla: Boolean,
    onBack: () -> Unit
) {
    val ext = LocalGovBdColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("secondary_back_btn"),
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
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
        HorizontalDivider(color = ext.cardBorder, thickness = 0.8.dp)
    }
}
