package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPhone
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SearchSuggestion
import com.example.ui.GovBdUiState
import com.example.ui.components.CompactPortalCard
import com.example.ui.components.HomeOrgListCard
import com.example.ui.components.HomeSectionHeader
import com.example.ui.components.OrganizationLogoView
import com.example.ui.components.QuickAccessServiceGrid
import com.example.ui.components.RecentSearchesPanel
import com.example.ui.components.SearchSuggestionsPanel
import com.example.ui.components.SmartSebaHeroBanner
import com.example.ui.components.buildDefaultQuickAccessShortcuts
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.formatStatCount
import com.example.ui.components.isLikelyGovtEntity
import com.example.ui.theme.LocalGovBdColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    uiState: GovBdUiState,
    onSearchQueryChange: (String) -> Unit,
    onSuggestionClick: (SearchSuggestion) -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit,
    onOpenInAppUrl: (title: String, url: String) -> Unit = onOpenUrl,
    onToggleBookmark: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onOpenCategoryDetail: (CategoryDetailTarget) -> Unit,
    onOpenCitizenServices: () -> Unit,
    onOpenOffices: () -> Unit,
    onOpenBangladesh: (divisionId: String?, districtId: String?, upazilaId: String?) -> Unit,
    onOpenHelplines: () -> Unit,
    onDialNumber: (String) -> Unit,
    searchFocusRequester: FocusRequester,
    listState: LazyListState = rememberLazyListState(),
    onSearchSubmit: (String) -> Unit = {},
    onSelectRecentSearch: (String) -> Unit = {},
    onRemoveRecentSearch: (String) -> Unit = {},
    onClearRecentSearches: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isBangla = uiState.isBangla
    val isSearching = uiState.homeSearchQuery.isNotBlank()
    var isSearchFocused by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val totalPortalsCount = remember(uiState) {
        uiState.allHomeOrgItems.size + uiState.allWebsites.size + uiState.allCitizenServices.size +
            uiState.forcesAgencies.size + uiState.ministriesDirectory.size + uiState.medicalHospitals.size
    }

    val previewForces = remember(uiState.forcesAgencies) {
        HomeSectionDataBuilder.selectHomePreviewForces(uiState.forcesAgencies)
    }
    val previewBanks = remember(uiState.govtBanks) {
        HomeSectionDataBuilder.selectHomePreviewBanks(uiState.govtBanks)
    }
    val policeLawUnits = remember(uiState.forcesAgencies) {
        HomeSectionDataBuilder.selectPoliceAndLawUnits(uiState.forcesAgencies)
    }
    val citizenShortcuts = remember {
        HomeSectionDataBuilder.buildCitizenQuickShortcuts().take(6)
    }
    val popularPortalRows = remember { HomeSectionDataBuilder.buildPopularPortalRows() }

    val scrollToHomeItemKey: (String, Int) -> Unit = { key, fallbackIdx ->
        val idx = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }?.index ?: fallbackIdx
        scope.launch { listState.animateScrollToItem(idx) }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        val gridCols = if (maxWidth >= 600.dp) 3 else 2

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_list"),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Full-width, edge-to-edge 16:9 Hero Banner
            item(key = "sec_0_hero_banner") {
                SmartSebaHeroBanner(
                    isBangla = isBangla,
                    isSearching = isSearching,
                    query = uiState.homeSearchQuery,
                    onQueryChange = onSearchQueryChange,
                    onSearchSubmit = { onSearchSubmit(uiState.homeSearchQuery) },
                    onFocusChanged = { isSearchFocused = it },
                    searchFocusRequester = searchFocusRequester,
                    totalPortalsCount = totalPortalsCount,
                    onExploreAllClick = { onOpenCategoryDetail(CategoryDetailTarget.AllOrgCategories) },
                    onQuickPopularClick = { scrollToHomeItemKey("sec_1_popular_header", 2) },
                    onQuickCitizenClick = onOpenCitizenServices,
                    onQuickForcesClick = { onOpenCategoryDetail(CategoryDetailTarget.AllForces) },
                    onQuickBanksClick = { onOpenCategoryDetail(CategoryDetailTarget.AllGovtBanks) }
                )
            }

            if (isSearchFocused && !isSearching && uiState.recentSearchQueries.isNotEmpty()) {
                homeItem(key = "sec_0_recent_searches") {
                    RecentSearchesPanel(
                        recentSearches = uiState.recentSearchQueries,
                        isBangla = isBangla,
                        onSelectQuery = { q ->
                            onSearchQueryChange(q)
                            onSelectRecentSearch(q)
                        },
                        onRemoveQuery = onRemoveRecentSearch,
                        onClearAll = onClearRecentSearches
                    )
                }
            }

            if (isSearching && uiState.homeSearchSuggestions.isNotEmpty()) {
                homeItem(key = "sec_0_suggestions") {
                    SearchSuggestionsPanel(
                        suggestions = uiState.homeSearchSuggestions,
                        isBangla = isBangla,
                        onSuggestionClick = onSuggestionClick
                    )
                }
            }

            if (isSearching) {
                renderGlobalSearchResults(
                    uiState = uiState,
                    isBangla = isBangla,
                    onSearchQueryChange = onSearchQueryChange,
                    onSearchSubmit = onSearchSubmit,
                    onOpenUrl = onOpenUrl,
                    onOpenInAppUrl = onOpenInAppUrl,
                    onOpenCategoryDetail = onOpenCategoryDetail,
                    onToggleBookmark = onToggleBookmark,
                    onTogglePin = onTogglePin,
                    onOpenBangladesh = onOpenBangladesh,
                    onDialNumber = onDialNumber
                )
            } else {
                // Quick Access unified 8-shortcut table
                homeItem(key = "sec_0_quick_access_grid") {
                    QuickAccessServiceGrid(
                        isBangla = isBangla,
                        isWideScreen = gridCols >= 3,
                        shortcuts = buildDefaultQuickAccessShortcuts(
                            onOpenUrl = onOpenUrl,
                            onOpenAllCategories = { onOpenCategoryDetail(CategoryDetailTarget.AllOrgCategories) },
                            onOpenHealth = {
                                onOpenCategoryDetail(
                                    HomeSectionDataBuilder.buildCuratedTarget(
                                        "hlt_dghs", "স্বাস্থ্য মন্ত্রণালয় ও অধিদপ্তর", "Health Ministry & DGHS",
                                        "জাতীয় স্বাস্থ্য ও পরিবার কল্যাণ সেবা", "National Health Portals", "pink", "health", uiState,
                                        listOf("dghs", "health", "dgda", "iedcr", "nipssom"), listOf("cat_health", "office_cat_5"),
                                        listOf("health_services"), listOf("health")
                                    )
                                )
                            },
                            onOpenEducation = {
                                onOpenCategoryDetail(
                                    HomeSectionDataBuilder.buildCuratedTarget(
                                        "edu_min", "শিক্ষা মন্ত্রণালয় ও অধিদপ্তর", "Education Ministries",
                                        "শিক্ষা ও প্রাথমিক গণশিক্ষা", "Ministry & Directorates", "blue", "school", uiState,
                                        listOf("education", "dshe", "dpe", "nctb", "banbeis"), listOf("cat_education", "office_cat_4"),
                                        listOf("education_boards_results"), listOf("education")
                                    )
                                )
                            }
                        )
                    )
                }

                // 1. জনপ্রিয় সেবা (Popular Services — Horizontal scrollable strip)
                homeItem(key = "sec_1_popular_header") {
                    HomeSectionHeader(
                        title = if (isBangla) "জনপ্রিয় সেবা" else "Popular Services",
                        subtitle = if (isBangla) "সর্বাধিক ব্যবহৃত সরকারি পোর্টাল" else "Most frequently used official portals",
                        icon = Icons.Rounded.Whatshot,
                        colorKey = "orange",
                        actionLabel = if (isBangla) "সব দেখুন" else "View All",
                        actionTestTag = "view_all_popular_btn",
                        onActionClick = onOpenOffices,
                        modifier = Modifier.testTag("home_popular_section_header")
                    )
                }
                homeItem(key = "sec_1_popular_strip") {
                    HomePopularHorizontalStrip(
                        portals = popularPortalRows,
                        isBangla = isBangla,
                        onOpenUrl = onOpenUrl
                    )
                }

                // 2. নাগরিক সেবা (Citizen Services — Unified 6-item directory table + View All)
                homeItem(key = "sec_2_citizen_header") {
                    HomeSectionHeader(
                        title = if (isBangla) "নাগরিক সেবা" else "Citizen Services",
                        subtitle = if (isBangla) "এনআইডি, জন্ম নিবন্ধন, পাসপোর্ট ও ভূমিসেবা" else "Daily essential citizen portals",
                        icon = Icons.Rounded.Groups,
                        colorKey = "green",
                        countText = formatStatCount(uiState.allCitizenServices.size, isBangla),
                        actionLabel = if (isBangla) "সব নাগরিক সেবা" else "View All",
                        actionTestTag = "home_citizen_view_all_btn",
                        onActionClick = onOpenCitizenServices,
                        modifier = Modifier.testTag("home_citizen_section_header")
                    )
                }
                homeItem(key = "sec_2_citizen_panel") {
                    val citizenTiles = citizenShortcuts.map { sc ->
                        HomeTileSpec(
                            id = sc.id,
                            titleBn = sc.titleBn,
                            titleEn = sc.titleEn,
                            subtitleBn = sc.subtitleBn,
                            subtitleEn = sc.subtitleEn,
                            portalUrl = sc.url,
                            colorKey = sc.colorKey,
                            iconKey = sc.iconKey
                        ) {
                            val url = sc.url
                            val catId = sc.citizenCategoryId
                            when {
                                url != null -> onOpenUrl(if (isBangla) sc.titleBn else sc.titleEn, url)
                                catId != null -> {
                                    val cat = uiState.citizenServiceCategories.firstOrNull { it.id == catId }
                                    if (cat != null) {
                                        onOpenCategoryDetail(CategoryDetailTarget.CitizenCategoryDetail(cat))
                                    } else {
                                        onOpenCitizenServices()
                                    }
                                }
                                else -> onOpenCitizenServices()
                            }
                        }
                    }
                    HomeCitizenCompactPanel(
                        items = citizenTiles,
                        isBangla = isBangla,
                        gridCols = gridCols
                    )
                }

                // 3. বাহিনী (Forces — [Police] [Army] [Navy] [Air Force] with original logos + View All)
                if (previewForces.isNotEmpty()) {
                    homeItem(key = "sec_3_forces_header") {
                        HomeSectionHeader(
                            title = if (isBangla) "বাহিনী" else "Forces",
                            subtitle = if (isBangla) "প্রতিষ্ঠানের বিস্তারিত পোর্টাল, ইউনিট ও নিয়োগ" else "Official websites, units & recruitment",
                            icon = Icons.Rounded.Shield,
                            colorKey = "indigo",
                            countText = formatStatCount(uiState.forcesAgencies.size, isBangla),
                            actionLabel = if (isBangla) "সব বাহিনী দেখুন" else "View All",
                            actionTestTag = "home_forces_view_all_btn",
                            onActionClick = { onOpenCategoryDetail(CategoryDetailTarget.AllForces) },
                            modifier = Modifier.testTag("home_forces_section_header")
                        )
                    }
                    homeItem(key = "sec_3_forces_preview") {
                        HomeForcesPreviewGrid(
                            forces = previewForces,
                            isBangla = isBangla,
                            pinnedIdsSet = uiState.pinnedIdsSet,
                            gridCols = gridCols,
                            onOpenDetail = { force ->
                                onOpenCategoryDetail(CategoryDetailTarget.ForceOrganizationDetail(force))
                            },
                            onTogglePin = onTogglePin
                        )
                    }
                }

                // 4. সরকারি ব্যাংক (Government Banks — Unified key-bank list with original logos + View All)
                if (previewBanks.isNotEmpty()) {
                    homeItem(key = "sec_4_banks_header") {
                        HomeSectionHeader(
                            title = if (isBangla) "ব্যাংক ও আর্থিক সেবা" else "Banks & Finance",
                            subtitle = if (isBangla) "কেন্দ্রীয়, রাষ্ট্রায়ত্ত, বিশেষায়িত ও বেসরকারি ব্যাংক" else "Central, state, specialized & private banks",
                            icon = Icons.Rounded.AccountBalance,
                            colorKey = "blue",
                            countText = formatStatCount(uiState.govtBanks.size, isBangla),
                            actionLabel = if (isBangla) "সব ব্যাংক দেখুন" else "View All",
                            actionTestTag = "home_banks_view_all_btn",
                            onActionClick = { onOpenCategoryDetail(CategoryDetailTarget.AllGovtBanks) },
                            modifier = Modifier.testTag("home_banks_section_header")
                        )
                    }
                    homeItem(key = "sec_4_banks_panel") {
                        val ext = LocalGovBdColors.current
                        val blueAccent = categoryColorStyle("blue").iconTint
                        HomeUnifiedListPanel(
                            modifier = Modifier.testTag("home_banks_unified_panel"),
                            borderColor = blueAccent.copy(alpha = if (ext.isDark) 0.32f else 0.22f)
                        ) {
                            previewBanks.forEachIndexed { idx, bank ->
                                if (idx > 0) {
                                    HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.7.dp)
                                }
                                HomeBankUnifiedRow(
                                    item = bank,
                                    isBangla = isBangla,
                                    isPinned = bank.id in uiState.pinnedIdsSet,
                                    onTogglePin = { onTogglePin(bank.id) },
                                    onOpenPortal = {
                                        onOpenUrl(if (isBangla) bank.nameBn else bank.nameEn, bank.url)
                                    }
                                )
                            }
                        }
                    }
                }

                // 5. পুলিশ ও আইনশৃঙ্খলা (Police & Law Enforcement — Compact horizontal official logo chips)
                if (policeLawUnits.isNotEmpty()) {
                    homeItem(key = "sec_5_police_law_header") {
                        HomeSectionHeader(
                            title = if (isBangla) "পুলিশ ও আইনশৃঙ্খলা" else "Police & Law Enforcement",
                            subtitle = if (isBangla) "হাইওয়ে, ট্যুরিস্ট, সিআইডি, পিবিআই, সিটিটিসি ও র‍্যাব" else "Highway, Tourist, CID, PBI, CTTC & RAB",
                            icon = Icons.Rounded.Balance,
                            colorKey = "indigo",
                            actionLabel = if (isBangla) "সব দেখুন" else "View All",
                            actionTestTag = "home_police_law_view_all_btn",
                            onActionClick = { onOpenCategoryDetail(CategoryDetailTarget.AllForces) }
                        )
                    }
                    homeItem(key = "sec_5_police_law_chips") {
                        HomePoliceUnitsChipsStrip(
                            units = policeLawUnits.take(6),
                            isBangla = isBangla,
                            onOpenDetail = { unit ->
                                onOpenCategoryDetail(CategoryDetailTarget.ForceOrganizationDetail(unit))
                            }
                        )
                    }
                }

                // 6. শিক্ষা (Education — Unified list panel)
                homeItem(key = "sec_6_edu_header") {
                    HomeSectionHeader(
                        title = if (isBangla) "শিক্ষা" else "Education",
                        icon = Icons.Rounded.School,
                        colorKey = "purple",
                        actionLabel = if (isBangla) "১১টি বোর্ড" else "11 Boards",
                        actionTestTag = "home_edu_boards_action_btn",
                        onActionClick = { onOpenCategoryDetail(CategoryDetailTarget.AllEducationBoards) }
                    )
                }
                homeItem(key = "sec_6_edu_panel") {
                    val ext = LocalGovBdColors.current
                    val purpleAccent = categoryColorStyle("purple").iconTint
                    HomeUnifiedListPanel(
                        borderColor = purpleAccent.copy(alpha = if (ext.isDark) 0.32f else 0.22f)
                    ) {
                        HomeDirectoryListRow(
                            title = if (isBangla) "১১টি শিক্ষা বোর্ড" else "All 11 Bangladesh Education Boards",
                            subtitle = if (isBangla) "ঢাকা, রাজশাহী, কুমিল্লা, যশোর, চট্টগ্রাম, বরিশাল, সিলেট, দিনাজপুর, ময়মনসিংহ, মাদ্রাসা ও কারিগরি" else "General, Madrasah & Technical Boards",
                            badgeText = formatStatCount(uiState.educationBoards.size.coerceAtLeast(11), isBangla),
                            icon = Icons.Rounded.School,
                            colorKey = "purple",
                            testTag = "home_edu_boards_highlight_card",
                            onClick = { onOpenCategoryDetail(CategoryDetailTarget.AllEducationBoards) }
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.7.dp)
                        HomeDirectoryListRow(
                            title = if (isBangla) "শিক্ষা মন্ত্রণালয় ও প্রাথমিক" else "Education & Primary Ministries",
                            subtitle = if (isBangla) "মাধ্যমিক, উচ্চশিক্ষা ও প্রাথমিক গণশিক্ষা" else "DSHE, DPE, NCTB & BANBEIS",
                            icon = Icons.Rounded.School,
                            colorKey = "blue",
                            itemId = "home_tile_edu_min",
                            portalUrl = "https://dshe.gov.bd",
                            useLogoView = true,
                            testTag = "home_tile_edu_min",
                            onClick = {
                                onOpenCategoryDetail(
                                    HomeSectionDataBuilder.buildCuratedTarget(
                                        "edu_min", "শিক্ষা মন্ত্রণালয় ও অধিদপ্তর", "Education Ministries",
                                        "শিক্ষা ও প্রাথমিক গণশিক্ষা", "Ministry & Directorates", "blue", "school", uiState,
                                        listOf("education", "dshe", "dpe", "nctb", "banbeis"), listOf("cat_education", "office_cat_4"),
                                        listOf("education_boards_results"), listOf("education")
                                    )
                                )
                            }
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.7.dp)
                        HomeDirectoryListRow(
                            title = if (isBangla) "বিশ্ববিদ্যালয় ও বৃত্তি" else "Universities & Grants",
                            subtitle = if (isBangla) "ইউজিসি, জাতীয় ও উন্মুক্ত বিশ্ববিদ্যালয়" else "UGC, National & Open University",
                            icon = Icons.Rounded.School,
                            colorKey = "indigo",
                            itemId = "home_tile_edu_univ",
                            portalUrl = "https://ugc.gov.bd",
                            useLogoView = true,
                            testTag = "home_tile_edu_univ",
                            onClick = {
                                onOpenCategoryDetail(
                                    HomeSectionDataBuilder.buildCuratedTarget(
                                        "edu_univ", "বিশ্ববিদ্যালয় ও বৃত্তি সেবা", "Universities & UGC",
                                        "ইউজিসি, জাতীয় ও উন্মুক্ত বিশ্ববিদ্যালয়", "Higher Education Portals", "indigo", "school", uiState,
                                        listOf("ugc", "nu.ac", "bou", "du.ac", "buet", "sust"), emptyList(),
                                        listOf("higher_education_scholarships")
                                    )
                                )
                            }
                        )
                    }
                }

                // 7. স্বাস্থ্য (Health — Unified list panel)
                homeItem(key = "sec_7_health_header") {
                    HomeSectionHeader(
                        title = if (isBangla) "স্বাস্থ্য" else "Health",
                        icon = Icons.Rounded.LocalHospital,
                        colorKey = "pink"
                    )
                }
                homeItem(key = "sec_7_health_panel") {
                    val ext = LocalGovBdColors.current
                    val pinkAccent = categoryColorStyle("pink").iconTint
                    HomeUnifiedListPanel(
                        borderColor = pinkAccent.copy(alpha = if (ext.isDark) 0.32f else 0.22f)
                    ) {
                        HomeDirectoryListRow(
                            title = if (isBangla) "স্বাস্থ্য মন্ত্রণালয় ও DGHS" else "MOHFW & DGHS",
                            subtitle = if (isBangla) "জাতীয় স্বাস্থ্য অধিদপ্তর, ঔষধ প্রশাসন ও গবেষণা" else "National health directorates & services",
                            icon = Icons.Rounded.LocalHospital,
                            colorKey = "pink",
                            itemId = "home_tile_hlt_dghs",
                            portalUrl = "https://dghs.gov.bd",
                            useLogoView = true,
                            testTag = "home_tile_hlt_dghs",
                            onClick = {
                                onOpenCategoryDetail(
                                    HomeSectionDataBuilder.buildCuratedTarget(
                                        "hlt_dghs", "স্বাস্থ্য মন্ত্রণালয় ও অধিদপ্তর", "Health Ministry & DGHS",
                                        "জাতীয় স্বাস্থ্য ও পরিবার কল্যাণ সেবা", "National Health Portals", "pink", "health", uiState,
                                        listOf("dghs", "health", "dgda", "iedcr", "nipssom"), listOf("cat_health", "office_cat_5"),
                                        listOf("health_services"), listOf("health")
                                    )
                                )
                            }
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.7.dp)
                        HomeDirectoryListRow(
                            title = if (isBangla) "টিকা, ১৬২৬৩ ও হাসপাতাল" else "Vaccines, 16263 & Hospitals",
                            subtitle = if (isBangla) "সুরক্ষা, স্বাস্থ্য বাতায়ন ও বিশেষায়িত হাসপাতাল" else "Surokkha, 16263 & Medical Portals",
                            icon = Icons.Rounded.LocalHospital,
                            colorKey = "green",
                            testTag = "home_tile_hlt_vac",
                            onClick = {
                                onOpenCategoryDetail(
                                    HomeSectionDataBuilder.buildCuratedTarget(
                                        "hlt_vac", "টিকা ও হাসপাতাল সেবা", "Vaccines & Hospitals",
                                        "সুরক্ষা, স্বাস্থ্য বাতায়ন ও ঔষধ প্রশাসন", "Medical Portals", "green", "health", uiState,
                                        listOf("surokkha", "16263", "dgda", "bsmmu", "icddrb"), listOf("cat_health"),
                                        listOf("health_services")
                                    )
                                )
                            }
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.7.dp)
                        HomeDirectoryListRow(
                            title = if (isBangla) "সরকারি হাসপাতাল ও মেডিকেল কলেজ" else "Government Hospitals & Medical Colleges",
                            subtitle = if (isBangla) "মেডিকেল বিশ্ববিদ্যালয়, বিশেষায়িত, মেডিকেল কলেজ ও জেনারেল হাসপাতাল" else "Medical Universities, Specialized, Colleges & General Hospitals",
                            badgeText = if (uiState.medicalHospitals.isNotEmpty()) formatStatCount(uiState.medicalHospitals.size, isBangla) else null,
                            icon = Icons.Rounded.LocalHospital,
                            colorKey = "pink",
                            itemId = "home_tile_hlt_hospitals",
                            portalUrl = "https://dghs.gov.bd",
                            useLogoView = true,
                            testTag = "home_tile_hlt_hospitals",
                            onClick = { onOpenCategoryDetail(CategoryDetailTarget.GovernmentHospitals) }
                        )
                    }
                }

                // 8. ভূমি ও কৃষি (Land & Agriculture — Unified list panel)
                homeItem(key = "sec_8_land_agri_header") {
                    HomeSectionHeader(
                        title = if (isBangla) "ভূমি ও কৃষি" else "Land & Agriculture",
                        icon = Icons.Rounded.Spa,
                        colorKey = "green"
                    )
                }
                homeItem(key = "sec_8_land_agri_panel") {
                    val ext = LocalGovBdColors.current
                    val greenAccent = categoryColorStyle("green").iconTint
                    HomeUnifiedListPanel(
                        borderColor = greenAccent.copy(alpha = if (ext.isDark) 0.32f else 0.22f)
                    ) {
                        HomeDirectoryListRow(
                            title = if (isBangla) "ভূমিসেবা, ই-নামজারি ও পর্চা" else "Land, e-Mutation & Porcha",
                            subtitle = if (isBangla) "নামজারি, খতিয়ান, মৌজা ও ভূমি উন্নয়ন কর" else "land.gov.bd",
                            icon = Icons.Rounded.Public,
                            colorKey = "green",
                            itemId = "home_tile_lnd_main",
                            portalUrl = "https://land.gov.bd",
                            useLogoView = true,
                            testTag = "home_tile_lnd_main",
                            onClick = {
                                onOpenCategoryDetail(
                                    HomeSectionDataBuilder.buildCuratedTarget(
                                        "lnd_main", "ভূমি ও সম্পত্তি সেবা", "Land & Property Services",
                                        "নামজারি, খতিয়ান, মৌজা ও ভূমি কর", "Land Portals", "green", "public", uiState,
                                        listOf("land", "mutation", "eporcha", "minland", "dlrs"), listOf("cat_land"),
                                        listOf("land_property_services"), listOf("land")
                                    )
                                )
                            }
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.7.dp)
                        HomeDirectoryListRow(
                            title = if (isBangla) "কৃষি, মৎস্য, খাদ্য ও টিসিবি" else "Agriculture, Food & TCB",
                            subtitle = if (isBangla) "BADC, DAE, BARI, খাদ্য ও প্রাণিসম্পদ" else "Agricultural Institutions & Food",
                            icon = Icons.Rounded.Spa,
                            colorKey = "amber",
                            itemId = "home_tile_agr_main",
                            portalUrl = "https://badc.gov.bd",
                            useLogoView = true,
                            testTag = "home_tile_agr_main",
                            onClick = {
                                onOpenCategoryDetail(
                                    HomeSectionDataBuilder.buildCuratedTarget(
                                        "agr_main", "কৃষি ও খাদ্য সেবা", "Agriculture & Food",
                                        "BADC, DAE, BARI, খাদ্য ও টিসিবি", "Agricultural Institutions", "amber", "agriculture", uiState,
                                        listOf("agri", "badc", "bari", "brri", "dae", "fisheries", "livestock", "tcb", "food"),
                                        listOf("office_cat_6"), listOf("business_trade_agriculture"), listOf("agriculture", "food", "fisheries")
                                    )
                                )
                            }
                        )
                    }
                }

                // 9. চাকরি ও নিয়োগ (Jobs & Recruitment — Unified list panel)
                homeItem(key = "sec_9_jobs_header") {
                    HomeSectionHeader(
                        title = if (isBangla) "চাকরি ও নিয়োগ" else "Jobs & Recruitment",
                        icon = Icons.Rounded.Business,
                        colorKey = "amber"
                    )
                }
                homeItem(key = "sec_9_jobs_panel") {
                    val ext = LocalGovBdColors.current
                    val amberAccent = categoryColorStyle("amber").iconTint
                    HomeUnifiedListPanel(
                        borderColor = amberAccent.copy(alpha = if (ext.isDark) 0.32f else 0.22f)
                    ) {
                        HomeDirectoryListRow(
                            title = if (isBangla) "সরকারি চাকরি (AllJobs)" else "Govt Jobs (AllJobs)",
                            subtitle = "alljobs.teletalk.com.bd",
                            badgeText = if (isBangla) "আবেদন" else "Apply",
                            icon = Icons.Rounded.Business,
                            colorKey = "amber",
                            itemId = "home_tile_job_alljobs",
                            portalUrl = "https://alljobs.teletalk.com.bd",
                            useLogoView = true,
                            testTag = "home_tile_job_alljobs",
                            onClick = {
                                onOpenUrl(if (isBangla) "সরকারি চাকরি (AllJobs)" else "Govt Jobs (AllJobs)", "https://alljobs.teletalk.com.bd")
                            }
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.7.dp)
                        HomeDirectoryListRow(
                            title = if (isBangla) "পিএসসি (BPSC / বিসিএস)" else "BPSC (BCS Recruitment)",
                            subtitle = "bpsc.gov.bd",
                            badgeText = if (isBangla) "বিসিএস" else "BCS",
                            icon = Icons.Rounded.VerifiedUser,
                            colorKey = "blue",
                            itemId = "home_tile_job_bpsc",
                            portalUrl = "https://bpsc.gov.bd",
                            useLogoView = true,
                            testTag = "home_tile_job_bpsc",
                            onClick = {
                                onOpenUrl(if (isBangla) "বাংলাদেশ সরকারি কর্ম কমিশন" else "Bangladesh Public Service Commission", "https://bpsc.gov.bd")
                            }
                        )
                    }
                }

                // 10. অন্যান্য সরকারি সেবা (Other Govt Services, Admin Directory, Ministries & Emergency Helplines)
                homeItem(key = "sec_10_other_header") {
                    HomeSectionHeader(
                        title = if (isBangla) "অন্যান্য সরকারি সেবা" else "Other Govt Services",
                        subtitle = if (isBangla) "মূল ক্যাটাগরি, মন্ত্রণালয়, ডিরেক্টরি ও হেল্পলাইন" else "Categories, ministries, admin & helplines",
                        icon = Icons.Rounded.Apps,
                        colorKey = "teal",
                        actionLabel = if (isBangla) "ডিরেক্টরি" else "Explorer",
                        actionTestTag = "home_location_explorer_btn",
                        onActionClick = { onOpenBangladesh(null, null, null) }
                    )
                }
                homeItem(key = "sec_10_quick_helplines_strip") {
                    val ext = LocalGovBdColors.current
                    val hotlines = listOf(
                        "999" to (if (isBangla) "৯৯৯ জরুরি" else "999 Emergency"),
                        "333" to (if (isBangla) "৩৩৩ তথ্য" else "333 Info"),
                        "16263" to (if (isBangla) "১৬২৬৩ স্বাস্থ্য" else "16263 Health"),
                        "109" to (if (isBangla) "১০৯ নারী-শিশু" else "109 Safety"),
                        "106" to (if (isBangla) "১০৬ দুদক" else "106 ACC")
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        hotlines.forEach { (num, label) ->
                            Surface(
                                onClick = { onDialNumber(num) },
                                shape = RoundedCornerShape(50),
                                color = ext.emergencyBg,
                                border = BorderStroke(1.dp, ext.emergencyBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_tile_emg_$num")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalPhone,
                                        contentDescription = label,
                                        tint = ext.emergencyAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp
                                        ),
                                        color = ext.emergencyAccent,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
                homeItem(key = "sec_10_other_panel") {
                    val ext = LocalGovBdColors.current
                    val tealAccent = categoryColorStyle("teal").iconTint
                    val adminDir = uiState.bdAdminDirectory
                    HomeUnifiedListPanel(
                        borderColor = tealAccent.copy(alpha = if (ext.isDark) 0.32f else 0.22f)
                    ) {
                        HomeDirectoryListRow(
                            title = if (isBangla) "সকল মূল ক্যাটাগরি ও প্রতিষ্ঠান" else "All Main Categories & Institutions",
                            subtitle = if (isBangla) "কর্পোরেশন, কমিশন, অধিদপ্তর ও সংস্থা" else "Corporations, commissions & agencies",
                            badgeText = if (isBangla) "${formatStatCount(uiState.homeOrgCategories.size, true)}টি" else "${uiState.homeOrgCategories.size}",
                            icon = Icons.Rounded.Apps,
                            colorKey = "blue",
                            testTag = "home_all_main_categories_btn",
                            onClick = { onOpenCategoryDetail(CategoryDetailTarget.AllOrgCategories) }
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.7.dp)
                        HomeDirectoryListRow(
                            title = if (isBangla) "মন্ত্রণালয় ও অধিদপ্তর" else "Ministries & Directorates",
                            subtitle = if (isBangla) "বাংলাদেশ সরকারের মন্ত্রণালয় ও বিভাগসমূহ" else "All government ministries & divisions",
                            badgeText = if (isBangla) "${formatStatCount(uiState.ministriesDirectory.size.coerceAtLeast(43), true)}টি" else "${uiState.ministriesDirectory.size.coerceAtLeast(43)}",
                            icon = Icons.Rounded.AccountBalance,
                            colorKey = "amber",
                            itemId = "home_tile_oth_ministries",
                            portalUrl = "https://bangladesh.gov.bd",
                            useLogoView = true,
                            testTag = "home_tile_oth_ministries",
                            onClick = { onOpenCategoryDetail(CategoryDetailTarget.MinistriesOverview) }
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.7.dp)
                        HomeDirectoryListRow(
                            title = if (isBangla) "বাংলাদেশ প্রশাসনিক ডিরেক্টরি" else "Bangladesh Admin Directory",
                            subtitle = if (isBangla) {
                                "${formatStatCount(adminDir?.totalDistricts ?: 64, true)} জেলা • ${formatStatCount(adminDir?.totalUpazilas ?: 502, true)} উপজেলা ও ইউনিয়ন"
                            } else {
                                "8 Divisions • 64 Districts • 502 Upazilas"
                            },
                            icon = Icons.Rounded.LocationOn,
                            colorKey = "teal",
                            testTag = "home_tile_oth_location_all",
                            onClick = { onOpenBangladesh(null, null, null) }
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.7.dp)
                        HomeDirectoryListRow(
                            title = if (isBangla) "সব জরুরি হেল্পলাইন দেখুন" else "All Emergency Helplines",
                            subtitle = if (isBangla) "২৪/৭ টোল-ফ্রি ও জরুরি সেবা নম্বরসমূহ" else "Complete list of national toll-free numbers",
                            badgeText = if (isBangla) "হটলাইন" else "Helplines",
                            icon = Icons.Rounded.Emergency,
                            colorKey = "red",
                            isPhoneAction = true,
                            testTag = "home_helplines_view_all_btn",
                            onClick = onOpenHelplines
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.7.dp)
                        HomeDirectoryListRow(
                            title = if (isBangla) "পরিবহন, বিআরটিএ ও রেল" else "Transport, BRTA & Rail",
                            subtitle = if (isBangla) "BRTA, রেলওয়ে ই-টিকিট, BIWTA ও বিমান" else "BRTA, Bangladesh Railway & Transport",
                            icon = Icons.Rounded.DirectionsBus,
                            colorKey = "cyan",
                            itemId = "home_tile_oth_transport",
                            portalUrl = "https://eticket.railway.gov.bd",
                            useLogoView = true,
                            testTag = "home_tile_oth_transport",
                            onClick = {
                                onOpenCategoryDetail(
                                    HomeSectionDataBuilder.buildCuratedTarget(
                                        "trn_road", "সড়ক, বিআরটিএ, রেল ও বিমান", "Transport & Communication",
                                        "BRTA, রেলওয়ে, BIWTA ও বিমান", "Transport Portals", "cyan", "transport", uiState,
                                        listOf("brta", "brtc", "rhd", "railway", "bba", "biwta", "biman"), listOf("cat_transport_jobs", "office_cat_7"),
                                        listOf("transport_brta"), listOf("road transport", "railways", "shipping")
                                    )
                                )
                            }
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.7.dp)
                        HomeDirectoryListRow(
                            title = if (isBangla) "বিদ্যুৎ, গ্যাস ও পরিবেশ" else "Power, Gas & Environment",
                            subtitle = if (isBangla) "BPDB, DESCO, পেট্রোবাংলা, DOE ও আবহাওয়া" else "Power, Gas & Environment Utilities",
                            icon = Icons.Rounded.Bolt,
                            colorKey = "orange",
                            itemId = "home_tile_oth_energy_env",
                            portalUrl = "https://bpdb.gov.bd",
                            useLogoView = true,
                            testTag = "home_tile_oth_energy_env",
                            onClick = {
                                onOpenCategoryDetail(
                                    HomeSectionDataBuilder.buildCuratedTarget(
                                        "eng_power", "বিদ্যুৎ, গ্যাস ও পরিবেশ", "Power, Gas & Environment",
                                        "BPDB, DESCO, পেট্রোবাংলা, DOE ও BMD", "Utilities & Environment", "orange", "energy", uiState,
                                        listOf("bpdb", "desco", "dpdc", "petrobangla", "titas", "doe", "bmd", "ddm"), emptyList(),
                                        listOf("utility_bills"), listOf("power, energy", "environment", "disaster")
                                    )
                                )
                            }
                        )
                    }
                }

                // Minimal Source Attribution Footer
                homeItem(key = "sec_11_minimal_footer") {
                    HomeMinimalSourceFooter(
                        isBangla = isBangla,
                        onOpenSource = {
                            onOpenUrl(
                                "Bangladesh National Portal",
                                uiState.appInfo?.primarySource ?: "https://bangladesh.gov.bd"
                            )
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.renderGlobalSearchResults(
    uiState: GovBdUiState,
    isBangla: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit,
    onOpenInAppUrl: (title: String, url: String) -> Unit,
    onOpenCategoryDetail: (CategoryDetailTarget) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onOpenBangladesh: (String?, String?, String?) -> Unit,
    onDialNumber: (String) -> Unit
) {
    val orgItems = uiState.homeFilteredOrgItems
    val websites = uiState.homeFilteredWebsites
    val citizenServices = uiState.homeFilteredCitizenServices
    val hospitals = uiState.homeFilteredHospitals
    val forces = uiState.homeFilteredForces
    val deptUnits = uiState.homeFilteredDepartmentUnits
    val ministries = uiState.homeFilteredMinistries
    val districts = uiState.homeFilteredDistricts
    val adminUnits = uiState.homeFilteredAdminUnits
    val helplines = uiState.homeFilteredHelplines
    val total = orgItems.size + websites.size + citizenServices.size + hospitals.size + forces.size +
        deptUnits.size + ministries.size + districts.size + adminUnits.size + helplines.size

    homeItem(key = "home_search_summary") {
        val ext = LocalGovBdColors.current
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isBangla) "সারা অ্যাপে ফলাফল ($total)" else "App-Wide Results ($total)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (isBangla) "মুছুন" else "Clear",
                style = MaterialTheme.typography.labelLarge,
                color = ext.brandPrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSearchQueryChange("") }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }

    if (total == 0) {
        homeItem(key = "home_search_empty") {
            val ext = LocalGovBdColors.current
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.SearchOff, contentDescription = null, tint = ext.textMuted, modifier = Modifier.size(34.dp))
                    Text(
                        text = if (isBangla) "কোনো ফলাফল পাওয়া যায়নি" else "No matching portals found",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }
        return
    }

    if (orgItems.isNotEmpty()) {
        item { SearchGroupHeader(if (isBangla) "প্রতিষ্ঠান, বোর্ড ও ব্যাংক (${orgItems.size})" else "Organizations, Boards & Banks (${orgItems.size})") }
        homeItems(orgItems.take(20), key = { "gs_org_${it.id}" }) { item ->
            HomeOrgListCard(
                item = item,
                isBangla = isBangla,
                isPinned = item.id in uiState.pinnedIdsSet,
                isGovtEntity = isLikelyGovtEntity(item),
                onTogglePin = { onTogglePin(item.id) },
                onOpenPortal = {
                    onSearchSubmit(uiState.homeSearchQuery)
                    onOpenUrl(if (isBangla) item.nameBn else item.nameEn, item.url)
                }
            )
        }
    }

    if (websites.isNotEmpty()) {
        item { SearchGroupHeader(if (isBangla) "সরকারি সেবা ও দপ্তর (${websites.size})" else "Portals & Offices (${websites.size})") }
        homeItems(websites.take(20), key = { "gs_site_${it.id}" }) { site ->
            CompactPortalCard(
                website = site,
                isBangla = isBangla,
                isBookmarked = site.id in uiState.bookmarkedIds,
                isPinned = site.id in uiState.pinnedIdsSet,
                onTogglePin = { onTogglePin(site.id) },
                onOpenPortal = {
                    onSearchSubmit(uiState.homeSearchQuery)
                    onOpenUrl(if (isBangla) site.titleBn else site.titleEn, site.url)
                },
                onToggleBookmark = { onToggleBookmark(site.id) }
            )
        }
    }

    if (citizenServices.isNotEmpty()) {
        item { SearchGroupHeader(if (isBangla) "নাগরিক সেবা (${citizenServices.size})" else "Citizen Services (${citizenServices.size})") }
        homeItems(citizenServices.take(15), key = { "gs_cit_${it.id}" }) { svc ->
            CompactSearchActionRow(
                title = if (isBangla) svc.nameBn else svc.nameEn,
                subtitle = if (isBangla) svc.departmentBn else svc.departmentEn,
                badge = if (isBangla) "অফিসিয়াল ওয়েবসাইট" else "Official Website",
                itemId = svc.id,
                portalUrl = svc.url,
                isGovtEntity = isLikelyGovtEntity(svc.url, svc.categoryId),
                colorKey = "green",
                fallbackIcon = Icons.Rounded.Groups,
                testTag = "search_citsvc_card_${svc.id}",
                isPinned = svc.id in uiState.pinnedIdsSet,
                onTogglePin = { onTogglePin(svc.id) }
            ) {
                onSearchSubmit(uiState.homeSearchQuery)
                onOpenUrl(if (isBangla) svc.nameBn else svc.nameEn, svc.url)
            }
        }
    }

    if (hospitals.isNotEmpty()) {
        item { SearchGroupHeader(if (isBangla) "সরকারি হাসপাতাল ও মেডিকেল (${hospitals.size})" else "Govt Hospitals & Medical (${hospitals.size})") }
        homeItems(hospitals.take(20), key = { "gs_hosp_${it.id}" }) { hosp ->
            val title = if (isBangla) hosp.nameBn else hosp.nameEn
            val badgeText = if (hosp.isOfficialWebsite) {
                if (isBangla) "অফিসিয়াল ওয়েবসাইট • ${hosp.domainDisplay}" else "Official Website • ${hosp.domainDisplay}"
            } else {
                if (isBangla) "পোর্টাল ভিজিট করুন • ${hosp.domainDisplay}" else "Visit Portal • ${hosp.domainDisplay}"
            }
            CompactSearchActionRow(
                title = title,
                subtitle = "${if (isBangla) hosp.areaBn else hosp.areaEn} • ${hospitalDivisionLabel(hosp.division, isBangla)}",
                badge = badgeText,
                logoUrl = hosp.logoUrl.ifBlank { "https://commons.wikimedia.org/wiki/Special:FilePath/Directorate_General_of_Health_Services(DGHS).svg?width=300" },
                itemId = hosp.id,
                portalUrl = hosp.websiteUrl,
                isGovtEntity = true,
                colorKey = hospitalCategoryColorKey(hosp.category),
                fallbackIcon = Icons.Rounded.LocalHospital,
                testTag = "search_hosp_card_${hosp.id}",
                isPinned = hosp.id in uiState.pinnedIdsSet,
                onTogglePin = { onTogglePin(hosp.id) }
            ) {
                onSearchSubmit(uiState.homeSearchQuery)
                onOpenInAppUrl(title, hosp.websiteUrl)
            }
        }
    }

    if (forces.isNotEmpty()) {
        item { SearchGroupHeader(if (isBangla) "বাহিনী ও সংস্থা (${forces.size})" else "Forces & Agencies (${forces.size})") }
        homeItems(forces, key = { "gs_force_${it.id}" }) { f ->
            val forcePinId = "force_${f.id}"
            CompactSearchActionRow(
                title = if (isBangla) f.nameBn else f.nameEn,
                subtitle = if (isBangla) f.summaryBn else f.summaryEn,
                badge = f.domainDisplay,
                logoUrl = f.logoUrl,
                itemId = forcePinId,
                portalUrl = f.website,
                isGovtEntity = isLikelyGovtEntity(f.website, "forces"),
                colorKey = "indigo",
                fallbackIcon = Icons.Rounded.Shield,
                testTag = "force_card_${f.id}",
                isPinned = forcePinId in uiState.pinnedIdsSet,
                onTogglePin = { onTogglePin(forcePinId) }
            ) {
                onSearchSubmit(uiState.homeSearchQuery)
                onOpenCategoryDetail(CategoryDetailTarget.ForceOrganizationDetail(f))
            }
        }
    }

    if (deptUnits.isNotEmpty() || ministries.isNotEmpty()) {
        item { SearchGroupHeader(if (isBangla) "মন্ত্রণালয় ও বিভাগ (${deptUnits.size + ministries.size})" else "Ministries & Divisions (${deptUnits.size + ministries.size})") }
        homeItems(deptUnits.take(15), key = { "gs_dept_${it.id}" }) { d ->
            CompactSearchActionRow(
                title = if (isBangla) d.nameBn else d.nameEn,
                subtitle = if (isBangla) d.parentMinistryBn else d.parentMinistryEn,
                badge = d.domainDisplay,
                itemId = d.id,
                portalUrl = d.url,
                isGovtEntity = true,
                colorKey = "amber",
                fallbackIcon = Icons.Rounded.AccountBalance,
                testTag = "search_dept_card_${d.id}",
                isPinned = d.id in uiState.pinnedIdsSet,
                onTogglePin = { onTogglePin(d.id) }
            ) {
                onSearchSubmit(uiState.homeSearchQuery)
                onOpenUrl(if (isBangla) d.nameBn else d.nameEn, d.url)
            }
        }
        homeItems(ministries.take(15), key = { "gs_min_${it.id}" }) { m ->
            CompactSearchActionRow(
                title = if (isBangla) m.nameBn else m.nameEn,
                subtitle = m.domainDisplay,
                badge = if (isBangla) "মন্ত্রণালয়" else "Ministry",
                itemId = m.id,
                portalUrl = m.url,
                isGovtEntity = true,
                colorKey = "amber",
                fallbackIcon = Icons.Rounded.AccountBalance,
                testTag = "search_min_card_${m.id}",
                isPinned = m.id in uiState.pinnedIdsSet,
                onTogglePin = { onTogglePin(m.id) }
            ) {
                onSearchSubmit(uiState.homeSearchQuery)
                onOpenUrl(if (isBangla) m.nameBn else m.nameEn, m.url)
            }
        }
    }

    if (districts.isNotEmpty() || adminUnits.isNotEmpty()) {
        item { SearchGroupHeader(if (isBangla) "বিভাগ, জেলা, উপজেলা ও ইউনিয়ন" else "Divisions, Districts & Upazilas") }
        homeItems(districts.take(15), key = { "gs_dist_${it.id}" }) { dist ->
            CompactSearchActionRow(
                title = if (isBangla) "${dist.nameBn} জেলা পোর্টাল" else "${dist.nameEn} District Portal",
                subtitle = if (isBangla) dist.divisionBn else dist.divisionEn,
                badge = dist.domainDisplay,
                itemId = dist.id,
                portalUrl = dist.url,
                isGovtEntity = true,
                colorKey = "teal",
                fallbackIcon = Icons.Rounded.LocationCity,
                testTag = "search_dist_card_${dist.id}",
                isPinned = dist.id in uiState.pinnedIdsSet,
                onTogglePin = { onTogglePin(dist.id) }
            ) {
                onSearchSubmit(uiState.homeSearchQuery)
                onOpenUrl(if (isBangla) dist.nameBn else dist.nameEn, dist.url)
            }
        }
        homeItems(adminUnits.take(20), key = { "gs_adm_${it.id}" }) { match ->
            val adminPinId = match.upazilaId ?: match.districtId?.let { "adm_dist_$it" } ?: "adm_div_${match.divisionId}"
            CompactSearchActionRow(
                title = if (isBangla) match.titleBn else match.titleEn,
                subtitle = if (isBangla) match.subtitleBn else match.subtitleEn,
                badge = if (isBangla) match.typeLabelBn else match.typeLabelEn,
                itemId = adminPinId,
                portalUrl = match.url.orEmpty(),
                isGovtEntity = true,
                colorKey = "teal",
                fallbackIcon = Icons.Rounded.LocationCity,
                testTag = "search_admin_card_${match.id}",
                isPinned = adminPinId in uiState.pinnedIdsSet,
                onTogglePin = { onTogglePin(adminPinId) }
            ) {
                onSearchSubmit(uiState.homeSearchQuery)
                if (!match.url.isNullOrBlank()) {
                    onOpenUrl(if (isBangla) match.titleBn else match.titleEn, match.url)
                } else {
                    onOpenBangladesh(match.divisionId, match.districtId, match.upazilaId)
                }
            }
        }
    }

    if (helplines.isNotEmpty()) {
        item { SearchGroupHeader(if (isBangla) "জরুরি হেল্পলাইন (${helplines.size})" else "Helplines (${helplines.size})") }
        homeItems(helplines, key = { "gs_help_${it.number}" }) { h ->
            val numDisplay = if (isBangla) h.displayNumberBn else h.number
            CompactSearchActionRow(
                title = "$numDisplay — ${if (isBangla) h.titleBn else h.titleEn}",
                subtitle = if (isBangla) h.ministryBn else h.ministryEn,
                badge = if (isBangla) "কল করুন" else "Call",
                logoUrl = h.logoUrl,
                itemId = "helpline_${h.number}",
                portalUrl = h.websiteUrl,
                isGovtEntity = false,
                colorKey = if (h.isUrgentPriority) "red" else "blue",
                fallbackIcon = Icons.Rounded.LocalPhone,
                testTag = "search_helpline_card_${h.number}"
            ) { onDialNumber(h.number) }
        }
    }
}

@Composable
private fun HomeContentFrame(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            content()
        }
    }
}

private fun LazyListScope.homeItem(
    key: Any? = null,
    content: @Composable () -> Unit
) {
    item(key = key) {
        HomeContentFrame(content)
    }
}

private inline fun <T> LazyListScope.homeItems(
    items: List<T>,
    noinline key: ((T) -> Any)? = null,
    crossinline itemContent: @Composable (T) -> Unit
) {
    items(items = items, key = key) { item ->
        HomeContentFrame {
            itemContent(item)
        }
    }
}

@Composable
private fun SearchGroupHeader(title: String) {
    HomeContentFrame {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CompactSearchActionRow(
    title: String,
    subtitle: String,
    badge: String,
    testTag: String,
    logoUrl: String = "",
    itemId: String = "",
    portalUrl: String = "",
    isGovtEntity: Boolean = true,
    colorKey: String = "blue",
    fallbackIcon: ImageVector = Icons.Rounded.Public,
    isPinned: Boolean = false,
    onTogglePin: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    val style = categoryColorStyle(colorKey)
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (isPinned) 1.5.dp else 1.dp, if (isPinned) ext.amberText.copy(alpha = 0.65f) else ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    if (onTogglePin != null) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTogglePin()
                    }
                }
            )
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OrganizationLogoView(
                logoUrl = logoUrl,
                fallbackIcon = fallbackIcon,
                colorKey = colorKey,
                contentDescription = title,
                size = 40.dp,
                isGovtEntity = isGovtEntity,
                itemId = itemId,
                portalUrl = portalUrl
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isGovtEntity) ext.verifiedText else style.iconTint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isPinned) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "Pinned",
                    tint = ext.amberText,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = title, tint = style.iconTint, modifier = Modifier.size(18.dp))
        }
    }
}
