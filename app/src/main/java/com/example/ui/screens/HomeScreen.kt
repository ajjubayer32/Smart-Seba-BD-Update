package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPhone
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.model.SearchSuggestion
import com.example.ui.GovBdUiState
import com.example.ui.components.BankShowcaseGridCard
import com.example.ui.components.CategoryGridTileCard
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
import com.example.ui.components.categoryIconByKey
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
            uiState.forcesAgencies.size + uiState.ministriesDirectory.size
    }

    val primaryForces = remember(uiState.forcesAgencies) {
        HomeSectionDataBuilder.selectPrimaryForces(uiState.forcesAgencies)
    }
    val policeLawUnits = remember(uiState.forcesAgencies) {
        HomeSectionDataBuilder.selectPoliceAndLawUnits(uiState.forcesAgencies)
    }
    val citizenShortcuts = remember { HomeSectionDataBuilder.buildCitizenQuickShortcuts() }
    val popularPortalRows = remember { HomeSectionDataBuilder.buildPopularPortalRows() }

    val scrollToHomeItemKey: (String, () -> Unit) -> Unit = { key, fallback ->
        val idx = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }?.index
        if (idx != null) {
            scope.launch { listState.animateScrollToItem(idx) }
        } else {
            fallback()
        }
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
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .testTag("home_list"),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Level 1A: Interactive Hero Banner with embedded Search Bar & Quick Categories
            item(key = "sec_1_hero_banner") {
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
                    onQuickPopularClick = {
                        val forcesCount = if (primaryForces.isNotEmpty()) 1 + primaryForces.size else 0
                        val citizenCount = 1 + ((citizenShortcuts.size + gridCols - 1) / gridCols)
                        val popularIdx = 2 + forcesCount + citizenCount
                        scrollToHomeItemKey("sec_4_popular_header") {
                            scope.launch { listState.animateScrollToItem(popularIdx) }
                        }
                    },
                    onQuickCitizenClick = onOpenCitizenServices,
                    onQuickForcesClick = { onOpenCategoryDetail(CategoryDetailTarget.AllForces) },
                    onQuickBanksClick = { onOpenCategoryDetail(CategoryDetailTarget.AllGovtBanks) }
                )
            }

            if (isSearchFocused && !isSearching && uiState.recentSearchQueries.isNotEmpty()) {
                item(key = "sec_1_recent_searches") {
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
                item(key = "sec_1_suggestions") {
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
                    onOpenCategoryDetail = onOpenCategoryDetail,
                    onToggleBookmark = onToggleBookmark,
                    onTogglePin = onTogglePin,
                    onOpenBangladesh = onOpenBangladesh,
                    onDialNumber = onDialNumber
                )
            } else {
                // Level 1B: 8 Essential Quick Access Shortcuts (2 cols mobile, 4 cols wide)
                item(key = "sec_1_quick_access_grid") {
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

                // Level 2.1: বাহিনী ও নিরাপত্তা (Highest priority, opens Organization Detail Page)
                if (primaryForces.isNotEmpty()) {
                    item(key = "sec_2_forces_header") {
                        HomeSectionHeader(
                            title = if (isBangla) "বাহিনী ও নিরাপত্তা" else "Forces & Security",
                            subtitle = if (isBangla) "প্রতিরক্ষা, পুলিশ, পোর্টাল ও নিয়োগ তথ্য" else "Official sites, portals & recruitment",
                            icon = Icons.Rounded.Shield,
                            colorKey = "indigo",
                            countText = formatStatCount(uiState.forcesAgencies.size, isBangla),
                            actionLabel = if (isBangla) "সব দেখুন" else "View All",
                            actionTestTag = "home_forces_view_all_btn",
                            onActionClick = { onOpenCategoryDetail(CategoryDetailTarget.AllForces) },
                            modifier = Modifier.testTag("home_forces_section_header")
                        )
                    }
                    items(primaryForces, key = { "sec_2_force_${it.id}" }) { force ->
                        val pinId = "force_${force.id}"
                        HomeForceDirectoryRow(
                            force = force,
                            isBangla = isBangla,
                            isPinned = pinId in uiState.pinnedIdsSet,
                            onOpenDetail = {
                                onOpenCategoryDetail(CategoryDetailTarget.ForceOrganizationDetail(force))
                            },
                            onOpenOfficialUrl = {
                                onOpenUrl(if (isBangla) force.nameBn else force.nameEn, force.website)
                            },
                            onTogglePin = { onTogglePin(pinId) }
                        )
                    }
                }

                // Level 2.2: নাগরিক সেবা (Practical daily service shortcuts)
                item(key = "sec_3_citizen_header") {
                    HomeSectionHeader(
                        title = if (isBangla) "নাগরিক সেবা" else "Citizen Services",
                        subtitle = if (isBangla) "দৈনন্দিন জরুরি নাগরিক পোর্টাল" else "Daily essential citizen portals",
                        icon = Icons.Rounded.Groups,
                        colorKey = "green",
                        countText = formatStatCount(uiState.allCitizenServices.size, isBangla),
                        actionLabel = if (isBangla) "সব দেখুন" else "View All",
                        actionTestTag = "home_citizen_view_all_btn",
                        onActionClick = onOpenCitizenServices,
                        modifier = Modifier.testTag("home_citizen_section_header")
                    )
                }
                val citizenTiles = citizenShortcuts.map { sc ->
                    HomeTileSpec(
                        id = sc.id,
                        titleBn = sc.titleBn,
                        titleEn = sc.titleEn,
                        subtitleBn = sc.subtitleBn,
                        subtitleEn = sc.subtitleEn,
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
                val citRows = citizenTiles.chunked(gridCols)
                items(citRows.size, key = { "sec_3_cit_row_$it" }) { idx ->
                    HomeTileGridRow(citRows[idx], isBangla, gridCols)
                }

                // Level 2.3: জনপ্রিয় সেবা (Clean scannable compact list rows)
                item(key = "sec_4_popular_header") {
                    HomeSectionHeader(
                        title = if (isBangla) "জনপ্রিয় সেবা" else "Popular Services",
                        subtitle = if (isBangla) "সর্বাধিক ব্যবহৃত সরকারি পোর্টাল" else "Most frequently used official portals",
                        icon = Icons.Rounded.Whatshot,
                        colorKey = "orange",
                        actionLabel = if (isBangla) "সব পোর্টাল" else "All Portals",
                        actionTestTag = "view_all_popular_btn",
                        onActionClick = onOpenOffices,
                        modifier = Modifier.testTag("home_popular_section_header")
                    )
                }
                items(popularPortalRows, key = { "sec_4_pop_${it.id}" }) { portal ->
                    HomeCompactServiceRow(
                        title = if (isBangla) portal.titleBn else portal.titleEn,
                        description = if (isBangla) portal.descBn else portal.descEn,
                        domain = portal.domainDisplay,
                        iconKey = portal.iconKey,
                        colorKey = portal.colorKey,
                        actionLabel = if (isBangla) "খুলুন" else "Open",
                        testTag = "home_pop_row_${portal.id}",
                        onClick = {
                            onOpenUrl(if (isBangla) portal.titleBn else portal.titleEn, portal.url)
                        }
                    )
                }

                // Level 3.1: সরকারি ব্যাংক (White-surface cards + View All)
                if (uiState.govtBanks.isNotEmpty()) {
                    item(key = "sec_5_banks_header") {
                        HomeSectionHeader(
                            title = if (isBangla) "সরকারি ব্যাংক" else "Government Banks",
                            subtitle = if (isBangla) "বাংলাদেশ ব্যাংক ও রাষ্ট্রায়ত্ত ব্যাংকসমূহ" else "Central & state-owned banks",
                            icon = Icons.Rounded.AccountBalance,
                            colorKey = "blue",
                            countText = formatStatCount(uiState.govtBanks.size, isBangla),
                            actionLabel = if (isBangla) "সব দেখুন" else "View All",
                            actionTestTag = "home_banks_view_all_btn",
                            onActionClick = { onOpenCategoryDetail(CategoryDetailTarget.AllGovtBanks) },
                            modifier = Modifier.testTag("home_banks_section_header")
                        )
                    }
                    val bankRows = uiState.govtBanks.chunked(gridCols)
                    items(bankRows.size, key = { "sec_5_bank_row_$it" }) { rIdx ->
                        val row = bankRows[rIdx]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            row.forEach { bank ->
                                BankShowcaseGridCard(
                                    item = bank,
                                    isBangla = isBangla,
                                    isPinned = bank.id in uiState.pinnedIdsSet,
                                    onTogglePin = { onTogglePin(bank.id) },
                                    onOpenPortal = { onOpenUrl(if (isBangla) bank.nameBn else bank.nameEn, bank.url) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                            repeat(gridCols - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                }

                // Level 3.2: মূল ক্যাটাগরি ও সরকারি প্রতিষ্ঠান (Concise top 8 preview + View All 19)
                if (uiState.homeOrgCategories.isNotEmpty()) {
                    item(key = "sec_6_main_cat_header") {
                        HomeSectionHeader(
                            title = if (isBangla) "মূল ক্যাটাগরি ও সরকারি প্রতিষ্ঠান" else "Main Categories & Institutions",
                            subtitle = if (isBangla) "কর্পোরেশন, কমিশন, অধিদপ্তর ও সংস্থা" else "Corporations, commissions & agencies",
                            icon = Icons.Rounded.Apps,
                            colorKey = "blue",
                            countText = formatStatCount(uiState.homeOrgCategories.size, isBangla),
                            actionLabel = if (isBangla) "সব ${formatStatCount(uiState.homeOrgCategories.size, true)}টি" else "View All",
                            actionTestTag = "home_all_main_categories_btn",
                            onActionClick = { onOpenCategoryDetail(CategoryDetailTarget.AllOrgCategories) },
                            modifier = Modifier.testTag("home_main_categories_header")
                        )
                    }
                    val catPreviewRows = uiState.homeOrgCategories.take(8).chunked(gridCols)
                    items(catPreviewRows.size, key = { "sec_6_cat_row_$it" }) { rIdx ->
                        val row = catPreviewRows[rIdx]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            row.forEach { cat ->
                                val isPlus = cat.id == "org_edu_institutions"
                                CategoryGridTileCard(
                                    title = if (isBangla) cat.nameBn else cat.nameEn,
                                    countText = formatStatCount(cat.totalCount, isBangla, isPlus),
                                    icon = categoryIconByKey(cat.iconKey),
                                    colorKey = cat.colorKey,
                                    onClick = {
                                        when (cat.id) {
                                            "org_banks_finance" -> onOpenCategoryDetail(CategoryDetailTarget.AllGovtBanks)
                                            "org_education_board" -> onOpenCategoryDetail(CategoryDetailTarget.AllEducationBoards)
                                            else -> onOpenCategoryDetail(CategoryDetailTarget.OrgCategory(cat))
                                        }
                                    },
                                    testTag = "home_cat_tile_${cat.id}",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(gridCols - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                }

                // Level 3.3: পুলিশ ও আইনশৃঙ্খলা (Specialized Police Units & Law)
                if (policeLawUnits.isNotEmpty()) {
                    item(key = "sec_7_police_law_header") {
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
                    val policeTiles = policeLawUnits.take(6).map { unit ->
                        HomeTileSpec(
                            id = "pol_unit_${unit.id}",
                            titleBn = unit.nameBn,
                            titleEn = unit.nameEn,
                            subtitleBn = unit.domainDisplay,
                            subtitleEn = unit.domainDisplay,
                            colorKey = "indigo",
                            iconKey = "shield"
                        ) {
                            onOpenCategoryDetail(CategoryDetailTarget.ForceOrganizationDetail(unit))
                        }
                    }
                    val policeRows = policeTiles.chunked(gridCols)
                    items(policeRows.size, key = { "sec_7_pol_row_$it" }) { idx ->
                        HomeTileGridRow(policeRows[idx], isBangla, gridCols)
                    }
                }

                // Level 4.1: শিক্ষা ও ১১টি শিক্ষা বোর্ড
                item(key = "sec_8_edu_header") {
                    HomeSectionHeader(
                        title = if (isBangla) "শিক্ষা ও ১১টি শিক্ষা বোর্ড" else "Education & 11 Boards",
                        icon = Icons.Rounded.School,
                        colorKey = "purple",
                        actionLabel = if (isBangla) "১১টি বোর্ড" else "11 Boards",
                        actionTestTag = "home_edu_boards_action_btn",
                        onActionClick = { onOpenCategoryDetail(CategoryDetailTarget.AllEducationBoards) }
                    )
                }
                item(key = "sec_8_edu_highlight") {
                    CategoryGridTileCard(
                        title = if (isBangla) {
                            "১১টি শিক্ষা বোর্ড (ঢাকা, রাজশাহী, কুমিল্লা, যশোর, চট্টগ্রাম, বরিশাল, সিলেট, দিনাজপুর, ময়মনসিংহ, মাদ্রাসা ও কারিগরি)"
                        } else {
                            "All 11 Bangladesh Education Boards"
                        },
                        countText = formatStatCount(uiState.educationBoards.size.coerceAtLeast(11), isBangla),
                        icon = Icons.Rounded.School,
                        colorKey = "purple",
                        onClick = { onOpenCategoryDetail(CategoryDetailTarget.AllEducationBoards) },
                        testTag = "home_edu_boards_highlight_card"
                    )
                }
                val eduTiles = listOf(
                    HomeTileSpec("edu_min", "শিক্ষা মন্ত্রণালয় ও প্রাথমিক", "Education & Primary", null, null, null, null, "blue", "school") {
                        onOpenCategoryDetail(
                            HomeSectionDataBuilder.buildCuratedTarget(
                                "edu_min", "শিক্ষা মন্ত্রণালয় ও অধিদপ্তর", "Education Ministries",
                                "শিক্ষা ও প্রাথমিক গণশিক্ষা", "Ministry & Directorates", "blue", "school", uiState,
                                listOf("education", "dshe", "dpe", "nctb", "banbeis"), listOf("cat_education", "office_cat_4"),
                                listOf("education_boards_results"), listOf("education")
                            )
                        )
                    },
                    HomeTileSpec("edu_univ", "বিশ্ববিদ্যালয় ও বৃত্তি", "Universities & Grants", null, null, null, null, "indigo", "school") {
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
                item(key = "sec_8_edu_row") { HomeTileGridRow(eduTiles, isBangla, gridCols) }

                // Level 4.2: স্বাস্থ্য ও চিকিৎসা
                item(key = "sec_9_health_header") {
                    HomeSectionHeader(
                        title = if (isBangla) "স্বাস্থ্য ও চিকিৎসা" else "Health & Medical",
                        icon = Icons.Rounded.LocalHospital,
                        colorKey = "pink"
                    )
                }
                val healthTiles = listOf(
                    HomeTileSpec("hlt_dghs", "স্বাস্থ্য মন্ত্রণালয় ও DGHS", "MOHFW & DGHS", null, null, null, null, "pink", "health") {
                        onOpenCategoryDetail(
                            HomeSectionDataBuilder.buildCuratedTarget(
                                "hlt_dghs", "স্বাস্থ্য মন্ত্রণালয় ও অধিদপ্তর", "Health Ministry & DGHS",
                                "জাতীয় স্বাস্থ্য ও পরিবার কল্যাণ সেবা", "National Health Portals", "pink", "health", uiState,
                                listOf("dghs", "health", "dgda", "iedcr", "nipssom"), listOf("cat_health", "office_cat_5"),
                                listOf("health_services"), listOf("health")
                            )
                        )
                    },
                    HomeTileSpec("hlt_vac", "টিকা, ১৬২৬৩ ও হাসপাতাল", "Vaccines, 16263 & Hospitals", null, null, null, null, "green", "health") {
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
                item(key = "sec_9_health_row") { HomeTileGridRow(healthTiles, isBangla, gridCols) }

                // Level 4.3: ভূমি ও কৃষি
                item(key = "sec_10_land_agri_header") {
                    HomeSectionHeader(
                        title = if (isBangla) "ভূমি ও কৃষি" else "Land & Agriculture",
                        icon = Icons.Rounded.Spa,
                        colorKey = "green"
                    )
                }
                val landAgriTiles = listOf(
                    HomeTileSpec("lnd_main", "ভূমিসেবা, ই-নামজারি ও পর্চা", "Land, e-Mutation & Porcha", null, null, "land.gov.bd", "land.gov.bd", "green", "public") {
                        onOpenCategoryDetail(
                            HomeSectionDataBuilder.buildCuratedTarget(
                                "lnd_main", "ভূমি ও সম্পত্তি সেবা", "Land & Property Services",
                                "নামজারি, খতিয়ান, মৌজা ও ভূমি কর", "Land Portals", "green", "public", uiState,
                                listOf("land", "mutation", "eporcha", "minland", "dlrs"), listOf("cat_land"),
                                listOf("land_property_services"), listOf("land")
                            )
                        )
                    },
                    HomeTileSpec("agr_main", "কৃষি, মৎস্য, খাদ্য ও টিসিবি", "Agriculture, Food & TCB", null, null, null, null, "amber", "agriculture") {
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
                item(key = "sec_10_land_agri_row") { HomeTileGridRow(landAgriTiles, isBangla, gridCols) }

                // Level 4.4: চাকরি ও নিয়োগ
                item(key = "sec_11_jobs_header") {
                    HomeSectionHeader(
                        title = if (isBangla) "চাকরি ও নিয়োগ" else "Jobs & Recruitment",
                        icon = Icons.Rounded.Business,
                        colorKey = "amber"
                    )
                }
                val jobsTiles = listOf(
                    HomeTileSpec("job_alljobs", "সরকারি চাকরি (AllJobs)", "Govt Jobs (AllJobs)", null, null, "alljobs.teletalk.com.bd", "alljobs.teletalk.com.bd", "amber", "business") {
                        onOpenUrl(if (isBangla) "সরকারি চাকরি (AllJobs)" else "Govt Jobs (AllJobs)", "https://alljobs.teletalk.com.bd")
                    },
                    HomeTileSpec("job_bpsc", "পিএসসি (BPSC / বিসিএস)", "BPSC (BCS Recruitment)", null, null, "bpsc.gov.bd", "bpsc.gov.bd", "blue", "verified_user") {
                        onOpenUrl(if (isBangla) "বাংলাদেশ সরকারি কর্ম কমিশন" else "Bangladesh Public Service Commission", "https://bpsc.gov.bd")
                    }
                )
                item(key = "sec_11_jobs_row") { HomeTileGridRow(jobsTiles, isBangla, gridCols) }

                // Level 4.5: জরুরি সেবা (হেল্পলাইন)
                item(key = "sec_12_emg_header") {
                    HomeSectionHeader(
                        title = if (isBangla) "জরুরি সেবা (হেল্পলাইন)" else "Emergency Helplines",
                        subtitle = if (isBangla) "টোল-ফ্রি ও সরকারি জরুরি নম্বর" else "24/7 national toll-free hotlines",
                        icon = Icons.Rounded.Emergency,
                        colorKey = "red",
                        actionLabel = if (isBangla) "সব দেখুন" else "View All",
                        actionTestTag = "home_helplines_view_all_btn",
                        onActionClick = onOpenHelplines
                    )
                }
                val emergencyRows = listOf(
                    Triple("999", "জাতীয় জরুরি সেবা ৯৯৯" to "Emergency 999", "পুলিশ, ফায়ার সার্ভিস ও অ্যাম্বুলেন্স" to "Police, Fire & Ambulance"),
                    Triple("333", "সরকারি তথ্য ও সেবা ৩৩৩" to "National Info 333", "সকল নাগরিক ও প্রশাসনিক তথ্য সহায়তা" to "Civic information & support"),
                    Triple("16263", "স্বাস্থ্য বাতায়ন ১৬২৬৩" to "Health Batayon 16263", "২৪/৭ ডাক্তার ও স্বাস্থ্য পরামর্শ" to "24/7 doctor & medical helpline"),
                    Triple("109", "নারী ও শিশু সহায়তা ১০৯" to "Women & Child 109", "নির্যাতন প্রতিরোধ ও আইনি সহায়তা" to "Safety & legal support"),
                    Triple("1090", "দুর্যোগ সতর্কবার্তা ১০৯০" to "Disaster Alert 1090", "আবহাওয়া ও দুর্যোগ আগাম বার্তা" to "Weather & cyclone warnings"),
                    Triple("106", "দুদক হটলাইন ১০৬" to "ACC Hotline 106", "দুর্নীতি দমন ও অভিযোগ" to "Anti-corruption reporting")
                )
                items(emergencyRows, key = { "sec_12_emg_${it.first}" }) { (number, titles, descs) ->
                    HomeCompactServiceRow(
                        title = if (isBangla) titles.first else titles.second,
                        description = if (isBangla) descs.first else descs.second,
                        domain = number,
                        iconKey = "emergency",
                        colorKey = "red",
                        actionLabel = if (isBangla) "কল করুন" else "Call",
                        isPhoneAction = true,
                        testTag = "home_tile_emg_$number",
                        onClick = { onDialNumber(number) }
                    )
                }

                // Level 4.6: অন্যান্য সরকারি সেবা ও প্রশাসনিক ডিরেক্টরি
                item(key = "sec_13_other_header") {
                    HomeSectionHeader(
                        title = if (isBangla) "অন্যান্য সরকারি সেবা ও প্রশাসনিক ডিরেক্টরি" else "Other Services & Admin Directory",
                        subtitle = if (isBangla) "মন্ত্রণালয়, পরিবহন, বিদ্যুৎ, পরিবেশ ও জেলা-উপজেলা" else "Ministries, transport, utilities & local govt",
                        icon = Icons.Rounded.LocationCity,
                        colorKey = "teal",
                        actionLabel = if (isBangla) "ডিরেক্টরি" else "Explorer",
                        actionTestTag = "home_location_explorer_btn",
                        onActionClick = { onOpenBangladesh(null, null, null) }
                    )
                }
                val adminDir = uiState.bdAdminDirectory
                val otherAndAdminTiles = listOf(
                    HomeTileSpec(
                        id = "oth_ministries",
                        titleBn = "মন্ত্রণালয় ও অধিদপ্তর",
                        titleEn = "Ministries & Directorates",
                        countTextBn = "${formatStatCount(uiState.ministriesDirectory.size.coerceAtLeast(43), true)}টি",
                        countTextEn = "${uiState.ministriesDirectory.size.coerceAtLeast(43)}",
                        colorKey = "amber",
                        iconKey = "account_balance"
                    ) { onOpenCategoryDetail(CategoryDetailTarget.MinistriesOverview) },
                    HomeTileSpec(
                        id = "oth_location_all",
                        titleBn = "বাংলাদেশ প্রশাসনিক ডিরেক্টরি",
                        titleEn = "Admin Directory (BD)",
                        countTextBn = "${formatStatCount(adminDir?.totalDistricts ?: 64, true)} জেলা • ${formatStatCount(adminDir?.totalUpazilas ?: 502, true)} উপজেলা",
                        countTextEn = "8 Div • 64 Dist • 502 Upz",
                        colorKey = "teal",
                        iconKey = "location"
                    ) { onOpenBangladesh(null, null, null) },
                    HomeTileSpec(
                        id = "oth_transport",
                        titleBn = "পরিবহন, বিআরটিএ ও রেল",
                        titleEn = "Transport, BRTA & Rail",
                        colorKey = "cyan",
                        iconKey = "transport"
                    ) {
                        onOpenCategoryDetail(
                            HomeSectionDataBuilder.buildCuratedTarget(
                                "trn_road", "সড়ক, বিআরটিএ, রেল ও বিমান", "Transport & Communication",
                                "BRTA, রেলওয়ে, BIWTA ও বিমান", "Transport Portals", "cyan", "transport", uiState,
                                listOf("brta", "brtc", "rhd", "railway", "bba", "biwta", "biman"), listOf("cat_transport_jobs", "office_cat_7"),
                                listOf("transport_brta"), listOf("road transport", "railways", "shipping")
                            )
                        )
                    },
                    HomeTileSpec(
                        id = "oth_energy_env",
                        titleBn = "বিদ্যুৎ, গ্যাস ও পরিবেশ",
                        titleEn = "Power, Gas & Environment",
                        colorKey = "orange",
                        iconKey = "energy"
                    ) {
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
                val otherRows = otherAndAdminTiles.chunked(gridCols)
                items(otherRows.size, key = { "sec_13_other_row_$it" }) { idx ->
                    HomeTileGridRow(otherRows[idx], isBangla, gridCols)
                }

                // Level 5: Minimal Source Attribution Footer
                item(key = "sec_14_minimal_footer") {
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

@Composable
private fun HomeTileGridRow(
    rowItems: List<HomeTileSpec>,
    isBangla: Boolean,
    gridCols: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rowItems.forEach { spec ->
            CategoryGridTileCard(
                title = if (isBangla) spec.titleBn else spec.titleEn,
                countText = if (isBangla) spec.countTextBn else spec.countTextEn,
                subtitle = if (isBangla) spec.subtitleBn else spec.subtitleEn,
                icon = categoryIconByKey(spec.iconKey),
                colorKey = spec.colorKey,
                onClick = spec.onClick,
                testTag = "home_tile_${spec.id}",
                modifier = Modifier.weight(1f)
            )
        }
        repeat(gridCols - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.renderGlobalSearchResults(
    uiState: GovBdUiState,
    isBangla: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit,
    onOpenCategoryDetail: (CategoryDetailTarget) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onOpenBangladesh: (String?, String?, String?) -> Unit,
    onDialNumber: (String) -> Unit
) {
    val orgItems = uiState.homeFilteredOrgItems
    val websites = uiState.homeFilteredWebsites
    val citizenServices = uiState.homeFilteredCitizenServices
    val forces = uiState.homeFilteredForces
    val deptUnits = uiState.homeFilteredDepartmentUnits
    val ministries = uiState.homeFilteredMinistries
    val districts = uiState.homeFilteredDistricts
    val adminUnits = uiState.homeFilteredAdminUnits
    val helplines = uiState.homeFilteredHelplines
    val total = orgItems.size + websites.size + citizenServices.size + forces.size +
        deptUnits.size + ministries.size + districts.size + adminUnits.size + helplines.size

    item(key = "home_search_summary") {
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
        item(key = "home_search_empty") {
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
        items(orgItems.take(20), key = { "gs_org_${it.id}" }) { item ->
            HomeOrgListCard(
                item = item,
                isBangla = isBangla,
                isPinned = item.id in uiState.pinnedIdsSet,
                isGovtEntity = isLikelyGovtEntity(item.url, item.categoryId),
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
        items(websites.take(20), key = { "gs_site_${it.id}" }) { site ->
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
        items(citizenServices.take(15), key = { "gs_cit_${it.id}" }) { svc ->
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

    if (forces.isNotEmpty()) {
        item { SearchGroupHeader(if (isBangla) "বাহিনী ও সংস্থা (${forces.size})" else "Forces & Agencies (${forces.size})") }
        items(forces, key = { "gs_force_${it.id}" }) { f ->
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
        items(deptUnits.take(15), key = { "gs_dept_${it.id}" }) { d ->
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
        items(ministries.take(15), key = { "gs_min_${it.id}" }) { m ->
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
        items(districts.take(15), key = { "gs_dist_${it.id}" }) { dist ->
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
        items(adminUnits.take(20), key = { "gs_adm_${it.id}" }) { match ->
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
        items(helplines, key = { "gs_help_${it.number}" }) { h ->
            CompactSearchActionRow(
                title = "${h.number} — ${if (isBangla) h.titleBn else h.titleEn}",
                subtitle = if (isBangla) h.ministryBn else h.ministryEn,
                badge = if (isBangla) "কল করুন" else "Call",
                isGovtEntity = false,
                colorKey = "red",
                fallbackIcon = Icons.Rounded.LocalPhone,
                testTag = "search_helpline_card_${h.number}"
            ) { onDialNumber(h.number) }
        }
    }
}

@Composable
private fun SearchGroupHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 4.dp)
    )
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
