package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Domain
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SubdirectoryArrowRight
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DepartmentUnit
import com.example.model.DistrictPortal
import com.example.model.DivisionGroup
import com.example.model.MinistryDepartmentGroup
import com.example.model.MinistryDirectoryItem
import com.example.model.RelatedServiceItem
import com.example.model.SearchSuggestion
import com.example.ui.GovBdUiState
import com.example.ui.PortalSortOrder
import com.example.ui.components.BdGovtLogoEmblem
import com.example.ui.components.CompactPortalCard
import com.example.ui.components.OrganizationLogoView
import com.example.ui.components.PortalLogoView
import com.example.ui.components.RecentSearchesPanel
import com.example.ui.components.SearchPillBar
import com.example.ui.components.SearchSuggestionsPanel
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.categoryIconFor
import com.example.ui.theme.LocalGovBdColors

@Composable
fun CategoriesScreen(
    uiState: GovBdUiState,
    onSearchQueryChange: (String) -> Unit,
    onSuggestionClick: (SearchSuggestion) -> Unit,
    onSelectCategory: (String) -> Unit,
    onCycleSortOrder: () -> Unit,
    onToggleDivisionExpanded: (String) -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenHelplines: () -> Unit,
    onTogglePin: (id: String, title: String?) -> Unit = { _, _ -> },
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier,
    onSearchSubmit: (String) -> Unit = {},
    onSelectRecentSearch: (String) -> Unit = {},
    onRemoveRecentSearch: (String) -> Unit = {},
    onClearRecentSearches: () -> Unit = {},
    onRelatedClick: (RelatedServiceItem) -> Unit = {}
) {
    val ext = LocalGovBdColors.current
    val isBangla = uiState.isBangla
    val pinnedSet = uiState.pinnedIdsSet
    var isSearchFocused by remember { mutableStateOf(false) }
    val filteredWebsites = uiState.directoryFilteredWebsites
    val filteredDivisions = uiState.directoryFilteredDivisions
    val filteredDepartmentGroups = uiState.directoryFilteredDepartmentGroups
    val filteredMinistries = uiState.directoryFilteredMinistries
    val districtCountInResults = remember(filteredDivisions) {
        filteredDivisions.sumOf { it.districts.size }
    }
    val ministrySubDeptCount = remember(filteredDepartmentGroups, filteredMinistries) {
        filteredDepartmentGroups.sumOf { it.departments.size } + filteredMinistries.size
    }
    val totalShowing = filteredWebsites.size + districtCountInResults + ministrySubDeptCount
    val minRows = remember(filteredMinistries) { filteredMinistries.chunked(2) }
    val websiteRows = remember(filteredWebsites) { filteredWebsites.chunked(2) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val wide = maxWidth >= 600.dp

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
                    .testTag("offices_directory_list"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Row
                item(key = "cat_header", contentType = "cat_header") {
                    val headerStyle = categoryColorStyle("blue")
                    val headerIconBrush = remember(headerStyle.iconGradStart, headerStyle.iconGradEnd) {
                        Brush.linearGradient(
                            colors = listOf(headerStyle.iconGradStart, headerStyle.iconGradEnd)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(headerIconBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalance,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBangla) "দপ্তরসমূহ ও সেবাসমূহ" else "দপ্তরসমূহ • Offices & Portals",
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp, fontWeight = FontWeight.Normal),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = if (isBangla) {
                                        "সকল মন্ত্রণালয়, ${uiState.officeDirectoryPortalsCount}টি সরকারি দপ্তর ও ৬৪ জেলার পোর্টাল"
                                    } else {
                                        "Ministries, ${uiState.officeDirectoryPortalsCount} Govt Offices & 64 Districts"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            onClick = onCycleSortOrder,
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.cardBorder),
                            modifier = Modifier.testTag("directory_sort_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapVert,
                                    contentDescription = "Sort portals",
                                    tint = ext.brandPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = when (uiState.sortOrder) {
                                        PortalSortOrder.DEFAULT -> if (isBangla) "ডিফল্ট" else "Default"
                                        PortalSortOrder.POPULAR_FIRST -> if (isBangla) "জনপ্রিয়" else "Popular"
                                        PortalSortOrder.ALPHABETICAL -> "A–Z"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                                    color = ext.brandPrimary
                                )
                            }
                        }
                    }
                }

                // Search bar + Recent Searches / Instant Suggestions
                item(key = "cat_search", contentType = "cat_search") {
                    SearchPillBar(
                        query = uiState.directorySearchQuery,
                        onQueryChange = onSearchQueryChange,
                        placeholder = if (isBangla) {
                            "খুঁজুন: সেবা, দপ্তর, মন্ত্রণালয় বা জেলা..."
                        } else {
                            "Search service, office, ministry or district..."
                        },
                        onFocusChanged = { isSearchFocused = it },
                        onSearchSubmit = { onSearchSubmit(uiState.directorySearchQuery) },
                        testTag = "directory_search_input"
                    )
                }

                if (isSearchFocused && uiState.directorySearchQuery.isBlank() && uiState.recentSearchQueries.isNotEmpty()) {
                    item(key = "directory_recent_searches", contentType = "recent_searches") {
                        RecentSearchesPanel(
                            recentSearches = uiState.recentSearchQueries,
                            isBangla = isBangla,
                            onSelectQuery = { selectedQuery ->
                                onSearchQueryChange(selectedQuery)
                                onSelectRecentSearch(selectedQuery)
                            },
                            onRemoveQuery = onRemoveRecentSearch,
                            onClearAll = onClearRecentSearches
                        )
                    }
                }

                if (uiState.directorySearchQuery.isNotBlank() &&
                    (uiState.directorySearchSuggestions.isNotEmpty() || uiState.directoryRelatedServices.isNotEmpty())
                ) {
                    item(key = "directory_suggestions_panel", contentType = "suggestions_panel") {
                        SearchSuggestionsPanel(
                            suggestions = uiState.directorySearchSuggestions,
                            isBangla = isBangla,
                            onSuggestionClick = onSuggestionClick,
                            relatedServices = uiState.directoryRelatedServices,
                            onRelatedClick = onRelatedClick
                        )
                    }
                }

                // Category Chips
                item(key = "cat_filter_chips", contentType = "cat_filter_chips") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryFilterChip(
                            label = if (isBangla) "সকল সেবা" else "All Services",
                            selected = uiState.selectedCategoryId == GovBdUiState.CATEGORY_ALL,
                            icon = Icons.Rounded.Apps,
                            colorKey = "blue",
                            onClick = { onSelectCategory(GovBdUiState.CATEGORY_ALL) },
                            testTag = "chip_all_services"
                        )

                        CategoryFilterChip(
                            label = if (isBangla) {
                                "মন্ত্রণালয় ও বিভাগ (${uiState.ministriesDirectory.size})"
                            } else {
                                "Ministries & Divisions (${uiState.ministriesDirectory.size})"
                            },
                            selected = uiState.selectedCategoryId == GovBdUiState.CATEGORY_MINISTRIES_DIVISIONS,
                            icon = Icons.Rounded.AccountTree,
                            colorKey = "indigo",
                            onClick = { onSelectCategory(GovBdUiState.CATEGORY_MINISTRIES_DIVISIONS) },
                            testTag = "chip_ministries_divisions"
                        )

                        CategoryFilterChip(
                            label = if (isBangla) {
                                "দপ্তরসমূহ (${uiState.officeDirectoryPortalsCount})"
                            } else {
                                "Govt Offices (${uiState.officeDirectoryPortalsCount})"
                            },
                            selected = uiState.selectedCategoryId == GovBdUiState.CATEGORY_OFFICES_ONLY,
                            icon = Icons.Rounded.AccountBalance,
                            colorKey = "amber",
                            onClick = { onSelectCategory(GovBdUiState.CATEGORY_OFFICES_ONLY) },
                            testTag = "chip_offices_99"
                        )

                        CategoryFilterChip(
                            label = if (isBangla) "৮ বিভাগ ও ৬৪ জেলা" else "Divisions & 64 Districts",
                            selected = uiState.selectedCategoryId == GovBdUiState.CATEGORY_DIVISIONS,
                            icon = Icons.Rounded.LocationCity,
                            colorKey = "teal",
                            onClick = { onSelectCategory(GovBdUiState.CATEGORY_DIVISIONS) },
                            testTag = "chip_divisions"
                        )

                        uiState.categories.forEach { cat ->
                            CategoryFilterChip(
                                label = if (isBangla) cat.nameBn else shortCategoryLabel(cat.id, cat.nameEn),
                                selected = uiState.selectedCategoryId == cat.id,
                                icon = categoryIconFor(cat.id),
                                colorKey = directoryCategoryColorKey(cat.id),
                                onClick = { onSelectCategory(cat.id) },
                                testTag = "chip_${cat.id}"
                            )
                        }
                    }
                }

                // Count & Official SSL bar
                item(key = "cat_count_bar", contentType = "cat_count_bar") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(ext.verifiedText)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBangla) {
                                    "দেখানো হচ্ছে ${totalShowing}টি সরকারি পোর্টাল (.gov.bd)"
                                } else {
                                    "Showing $totalShowing Verified Portals (.gov.bd)"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ext.amberBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Security,
                                    contentDescription = null,
                                    tint = ext.amberText,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isBangla) "অফিশিয়াল SSL" else "Official SSL",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                    color = ext.amberText,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                // Structured Ministries with Nested Sub-Departments (মন্ত্রণালয় ও অধীন বিভাগসমূহ)
                if (filteredDepartmentGroups.isNotEmpty()) {
                    item(key = "ministry_dept_groups_header", contentType = "section_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBangla) {
                                        "মন্ত্রণালয় ও এর অধীন বিভাগসমূহ"
                                    } else {
                                        "Ministries & Nested Sub-Divisions"
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = if (isBangla) {
                                        "প্রতিটি মন্ত্রণালয়ের নিচে সংশ্লিষ্ট বিভাগ ও দপ্তরের সরাসরি পোর্টাল"
                                    } else {
                                        "Parent ministries paired with their subordinate divisions"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ext.softMintBg
                            ) {
                                Text(
                                    text = if (isBangla) {
                                        "${filteredDepartmentGroups.size}টি মন্ত্রণালয়"
                                    } else {
                                        "${filteredDepartmentGroups.size} Ministries"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                    color = ext.softMintText,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    items(
                        items = filteredDepartmentGroups,
                        key = { it.id },
                        contentType = { "ministry_dept_group" }
                    ) { group ->
                        MinistryWithDepartmentsCard(
                            group = group,
                            isBangla = isBangla,
                            pinnedIds = pinnedSet,
                            onTogglePin = onTogglePin,
                            onOpenMinistry = {
                                onOpenUrl(if (isBangla) group.ministryBn else group.ministryEn, group.url)
                            },
                            onOpenDepartment = { dept ->
                                onOpenUrl(if (isBangla) dept.nameBn else dept.nameEn, dept.url)
                            }
                        )
                    }
                }

                // All 43 Ministries & Divisions Directory
                if (filteredMinistries.isNotEmpty()) {
                    item(key = "all_ministries_header", contentType = "section_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBangla) {
                                        "সকল মন্ত্রণালয় ও স্বতন্ত্র বিভাগ"
                                    } else {
                                        "All Ministries & Independent Divisions"
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = if (isBangla) {
                                        "গণপ্রজাতন্ত্রী বাংলাদেশ সরকারের প্রধান কার্যালয় ও মন্ত্রণালয়সমূহ"
                                    } else {
                                        "Direct portals for all constitutional offices & ministries"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ext.amberBg
                            ) {
                                Text(
                                    text = if (isBangla) "${filteredMinistries.size}টি" else "${filteredMinistries.size}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                    color = ext.amberText,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    if (wide) {
                        itemsIndexed(
                            items = minRows,
                            key = { _, rowItems -> "min_row_${rowItems.first().id}" },
                            contentType = { _, _ -> "ministry_row" }
                        ) { idx, rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEachIndexed { colIdx, min ->
                                    val serial = idx * 2 + colIdx + 1
                                    val minTitle = if (isBangla) min.nameBn else min.nameEn
                                    MinistryPortalCard(
                                        indexNumber = serial,
                                        ministry = min,
                                        isBangla = isBangla,
                                        isPinned = min.id in pinnedSet,
                                        onTogglePin = { onTogglePin(min.id, minTitle) },
                                        onOpenPortal = {
                                            onOpenUrl(minTitle, min.url)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = filteredMinistries,
                            key = { _, min -> min.id },
                            contentType = { _, _ -> "ministry_card" }
                        ) { idx, min ->
                            val minTitle = if (isBangla) min.nameBn else min.nameEn
                            MinistryPortalCard(
                                indexNumber = idx + 1,
                                ministry = min,
                                isBangla = isBangla,
                                isPinned = min.id in pinnedSet,
                                onTogglePin = { onTogglePin(min.id, minTitle) },
                                onOpenPortal = {
                                    onOpenUrl(minTitle, min.url)
                                }
                            )
                        }
                    }
                }

                // Websites List
                if (filteredWebsites.isNotEmpty()) {
                    if (filteredMinistries.isNotEmpty() || filteredDepartmentGroups.isNotEmpty()) {
                        item(key = "citizen_portals_offices_header", contentType = "section_header") {
                            Text(
                                text = if (isBangla) {
                                    "সরকারি দপ্তর ও নাগরিক সেবা পোর্টাল (${filteredWebsites.size})"
                                } else {
                                    "Government Offices & Service Portals (${filteredWebsites.size})"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                    if (wide) {
                        items(
                            items = websiteRows,
                            key = { rowSites -> "site_row_${rowSites.first().id}" },
                            contentType = { "website_row" }
                        ) { rowSites ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowSites.forEach { site ->
                                    val siteTitle = if (isBangla) site.titleBn else site.titleEn
                                    CompactPortalCard(
                                        website = site,
                                        isBangla = isBangla,
                                        isBookmarked = site.id in uiState.bookmarkedIds,
                                        isPinned = site.id in pinnedSet,
                                        onTogglePin = { onTogglePin(site.id, siteTitle) },
                                        onOpenPortal = {
                                            onOpenUrl(siteTitle, site.url)
                                        },
                                        onToggleBookmark = { onToggleBookmark(site.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowSites.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        items(
                            items = filteredWebsites,
                            key = { "dir_${it.id}" },
                            contentType = { "website_card" }
                        ) { site ->
                            val siteTitle = if (isBangla) site.titleBn else site.titleEn
                            CompactPortalCard(
                                website = site,
                                isBangla = isBangla,
                                isBookmarked = site.id in uiState.bookmarkedIds,
                                isPinned = site.id in pinnedSet,
                                onTogglePin = { onTogglePin(site.id, siteTitle) },
                                onOpenPortal = {
                                    onOpenUrl(siteTitle, site.url)
                                },
                                onToggleBookmark = { onToggleBookmark(site.id) }
                            )
                        }
                    }
                }

                // Divisions & Districts Section
                if (filteredDivisions.isNotEmpty()) {
                    items(
                        items = filteredDivisions,
                        key = { "div_${it.id}" },
                        contentType = { "division_card" }
                    ) { division ->
                        DivisionExpandableCard(
                            division = division,
                            isBangla = isBangla,
                            expanded = division.id in uiState.expandedDivisionIds ||
                                uiState.directorySearchQuery.isNotBlank(),
                            bookmarkedIds = uiState.bookmarkedIds,
                            pinnedIds = pinnedSet,
                            onToggleExpand = { onToggleDivisionExpanded(division.id) },
                            onOpenDivisionPortal = {
                                onOpenUrl(
                                    if (isBangla) division.divisionBn else division.divisionEn,
                                    division.divisionUrl
                                )
                            },
                            onOpenDistrictPortal = { dist ->
                                onOpenUrl(
                                    if (isBangla) "${dist.nameBn} জেলা পোর্টাল" else "${dist.nameEn} District Portal",
                                    dist.url
                                )
                            },
                            onToggleBookmark = onToggleBookmark,
                            onTogglePin = onTogglePin
                        )
                    }
                }

                if (totalShowing == 0) {
                    item(key = "cat_empty", contentType = "cat_empty") {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, ext.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (isBangla) "কোনো পোর্টাল পাওয়া যায়নি" else "No matching portals found",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isBangla) "অন্য শব্দ দিয়ে সার্চ করুন অথবা ফিল্টার পরিবর্তন করুন।" else "Try another keyword or clear your search filter.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Directory Disclaimer Card
                item(key = "cat_disclaimer", contentType = "cat_disclaimer") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ext.softMintBg,
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Security,
                                    contentDescription = null,
                                    tint = ext.brandPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBangla) "স্বাধীন নাগরিক ডিরেক্টরি" else "Public Government Directory",
                                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isBangla) {
                                        "সকল লিংক সরাসরি উন্মুক্ত সরকারি পোর্টালে নিয়ে যায় (bangladesh.gov.bd সূত্র)।"
                                    } else {
                                        "All links open verified public .gov.bd portals directly. Independent free utility."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Justify
                                )
                            }
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = onOpenHelplines,
                shape = RoundedCornerShape(50),
                containerColor = ext.brandPrimary,
                contentColor = ext.brandOnPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 14.dp)
                    .testTag("fab_333_gov_info")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SupportAgent,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isBangla) "৩৩৩ তথ্য সেবা" else "333 Gov Info",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal)
                    )
                }
            }
        }
    }
}

private fun directoryCategoryColorKey(catId: String): String = when (catId) {
    "cat_essential", "office_cat_6" -> "green"
    "cat_land", "office_cat_8" -> "teal"
    "cat_education", "office_cat_2" -> "indigo"
    "cat_finance_tax", "office_cat_3" -> "amber"
    "cat_health", "office_cat_5" -> "red"
    "cat_transport_jobs", "office_cat_7" -> "cyan"
    "cat_ministries", "office_cat_4" -> "purple"
    else -> "blue"
}

@Composable
private fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    colorKey: String = "blue",
    onClick: () -> Unit,
    testTag: String
) {
    val style = categoryColorStyle(colorKey)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) style.iconGradEnd else style.chipBg,
        border = if (selected) null else BorderStroke(1.dp, style.iconTint.copy(alpha = 0.25f)),
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else style.iconTint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Normal
                ),
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun DivisionExpandableCard(
    division: DivisionGroup,
    isBangla: Boolean,
    expanded: Boolean,
    bookmarkedIds: Set<String>,
    pinnedIds: Set<String> = emptySet(),
    onToggleExpand: () -> Unit,
    onOpenDivisionPortal: () -> Unit,
    onOpenDistrictPortal: (DistrictPortal) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onTogglePin: (id: String, title: String?) -> Unit = { _, _ -> }
) {
    val ext = LocalGovBdColors.current
    val style = categoryColorStyle("teal")
    val haptic = LocalHapticFeedback.current
    val surfaceColor = MaterialTheme.colorScheme.surface
    val cardWashBrush = remember(style.chipBg, ext.isDark, surfaceColor) {
        Brush.verticalGradient(
            colors = listOf(
                style.chipBg.copy(alpha = if (ext.isDark) 0.35f else 0.4f),
                surfaceColor
            )
        )
    }
    val topBarBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.horizontalGradient(listOf(style.iconGradStart, style.iconGradEnd))
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(1.dp, style.iconTint.copy(alpha = if (ext.isDark) 0.28f else 0.22f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("division_card_${division.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardWashBrush)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(topBarBrush)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PortalLogoView(
                    hasOwnLogo = division.hasOwnLogo,
                    logoType = division.logoType,
                    siteId = division.id,
                    categoryId = "divisions_districts",
                    size = 44.dp
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isBangla) {
                            "${division.divisionBn} (${division.districts.size} জেলা)"
                        } else {
                            "${division.divisionEn} (${division.districts.size} Districts)"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = division.domainDisplay,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.verifiedText
                    )
                }

                Surface(
                    onClick = onOpenDivisionPortal,
                    shape = RoundedCornerShape(10.dp),
                    color = ext.softMintBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBangla) "বিভাগ" else "Portal",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                            color = ext.softMintText
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Open division portal",
                            tint = ext.softMintText,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.65f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        division.districts.forEach { district ->
                            val isSaved = district.id in bookmarkedIds
                            val isPinned = district.id in pinnedIds
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    if (isPinned) 1.5.dp else 1.dp,
                                    if (isPinned) ext.amberText.copy(alpha = 0.65f) else ext.cardBorder
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .combinedClickable(
                                        onClick = { onOpenDistrictPortal(district) },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onTogglePin(district.id, if (isBangla) district.nameBn else district.nameEn)
                                        }
                                    )
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 8.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PortalLogoView(
                                        hasOwnLogo = district.hasOwnLogo,
                                        logoType = district.logoType,
                                        siteId = district.id,
                                        categoryId = "divisions_districts",
                                        size = 30.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f, fill = false)) {
                                        Text(
                                            text = if (isBangla) district.nameBn else district.nameEn,
                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = district.domainDisplay,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(
                                        onClick = { onToggleBookmark(district.id) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                            contentDescription = "Save ${district.nameEn}",
                                            tint = if (isSaved) ext.brandPrimary else ext.textMuted,
                                            modifier = Modifier.size(16.dp)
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
}

private fun shortCategoryLabel(catId: String, fallback: String): String = when (catId) {
    "cat_essential" -> "Citizen ID & Essential"
    "cat_land" -> "Land & Property"
    "cat_education" -> "Education"
    "cat_finance_tax" -> "Tax & Banking"
    "cat_health" -> "Health"
    "cat_transport_jobs" -> "Transport & Jobs"
    "cat_ministries" -> "Ministries"
    "office_cat_1" -> "Cabinet & Constitutional"
    "office_cat_2" -> "Law, Justice & Security"
    "office_cat_3" -> "Finance & Planning"
    "office_cat_4" -> "Education & ICT"
    "office_cat_5" -> "Health & Welfare"
    "office_cat_6" -> "Agriculture & Food"
    "office_cat_7" -> "Power, Rail & Transport"
    "office_cat_8" -> "Divisions & Local Govt"
    else -> fallback
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MinistryWithDepartmentsCard(
    group: MinistryDepartmentGroup,
    isBangla: Boolean,
    pinnedIds: Set<String> = emptySet(),
    onTogglePin: (id: String, title: String?) -> Unit = { _, _ -> },
    onOpenMinistry: () -> Unit,
    onOpenDepartment: (DepartmentUnit) -> Unit
) {
    val ext = LocalGovBdColors.current
    val style = categoryColorStyle("indigo")
    val haptic = LocalHapticFeedback.current
    val isMinistryPinned = group.id in pinnedIds
    val surfaceColor = MaterialTheme.colorScheme.surface
    val cardWashBrush = remember(style.chipBg, ext.isDark, surfaceColor) {
        Brush.verticalGradient(
            colors = listOf(
                style.chipBg.copy(alpha = if (ext.isDark) 0.35f else 0.38f),
                surfaceColor
            )
        )
    }
    val topBarBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.horizontalGradient(listOf(style.iconGradStart, style.iconGradEnd))
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(
            if (isMinistryPinned) 1.5.dp else 1.dp,
            if (isMinistryPinned) ext.amberText.copy(alpha = 0.65f) else style.iconTint.copy(alpha = if (ext.isDark) 0.28f else 0.22f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ministry_group_card_${group.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardWashBrush)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(topBarBrush)
            )
            // Parent Ministry Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = onOpenMinistry,
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onTogglePin(group.id, if (isBangla) group.ministryBn else group.ministryEn)
                        }
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OrganizationLogoView(
                    logoUrl = "",
                    fallbackIcon = Icons.Rounded.AccountBalance,
                    colorKey = "amber",
                    contentDescription = if (isBangla) group.ministryBn else group.ministryEn,
                    size = 42.dp,
                    isGovtEntity = true,
                    itemId = group.id,
                    portalUrl = group.url
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ext.softMintBg
                    ) {
                        Text(
                            text = if (isBangla) "মন্ত্রণালয়" else "MINISTRY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Normal,
                                fontSize = 9.5.sp
                            ),
                            color = ext.softMintText,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.padding(top = 3.dp))
                    Text(
                        text = if (isBangla) group.ministryBn else group.ministryEn,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 15.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${if (isBangla) group.ministryEn else group.ministryBn} • ${group.domainDisplay}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.verifiedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = onOpenMinistry,
                    shape = RoundedCornerShape(10.dp),
                    color = ext.brandPrimary,
                    modifier = Modifier.testTag("ministry_group_open_${group.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isBangla) "ভিজিট" else "Open",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                            color = ext.brandOnPrimary,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = if (isBangla) "মন্ত্রণালয়ের ওয়েবসাইট খুলুন" else "Open ministry portal",
                            tint = ext.brandOnPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.8.dp)

            // Nested Sub-Departments / Divisions underneath the Ministry
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isBangla) {
                        "অধীনস্থ বিভাগ / দপ্তর (${group.departments.size}টি)"
                    } else {
                        "Subordinate Divisions (${group.departments.size})"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                group.departments.forEach { dept ->
                    val isDeptPinned = dept.id in pinnedIds
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            if (isDeptPinned) 1.5.dp else 1.dp,
                            if (isDeptPinned) ext.amberText.copy(alpha = 0.65f) else ext.cardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .combinedClickable(
                                onClick = { onOpenDepartment(dept) },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onTogglePin(dept.id, if (isBangla) dept.nameBn else dept.nameEn)
                                }
                            )
                            .testTag("ministry_dept_card_${dept.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SubdirectoryArrowRight,
                                contentDescription = null,
                                tint = ext.brandPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBangla) dept.nameBn else dept.nameEn,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 13.5.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${if (isBangla) dept.nameEn else dept.nameBn} • ${dept.domainDisplay}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ext.softMintBg
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = if (isBangla) "ভিজিট" else "Visit",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                        color = ext.softMintText
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = if (isBangla) "ওয়েবসাইট খুলুন" else "Open division portal",
                                        tint = ext.softMintText,
                                        modifier = Modifier.size(12.dp)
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MinistryPortalCard(
    indexNumber: Int,
    ministry: MinistryDirectoryItem,
    isBangla: Boolean,
    isPinned: Boolean = false,
    onTogglePin: () -> Unit = {},
    onOpenPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val style = categoryColorStyle("blue")
    val haptic = LocalHapticFeedback.current
    val surfaceColor = MaterialTheme.colorScheme.surface
    val cardWashBrush = remember(style.chipBg, ext.isDark, surfaceColor) {
        Brush.verticalGradient(
            colors = listOf(
                style.chipBg.copy(alpha = if (ext.isDark) 0.3f else 0.35f),
                surfaceColor
            )
        )
    }
    Surface(
        shape = RoundedCornerShape(15.dp),
        color = surfaceColor,
        border = BorderStroke(
            if (isPinned) 1.5.dp else 1.dp,
            if (isPinned) ext.amberText.copy(alpha = 0.65f) else style.iconTint.copy(alpha = if (ext.isDark) 0.26f else 0.20f)
        ),
        shadowElevation = 0.5.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .combinedClickable(
                onClick = onOpenPortal,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePin()
                }
            )
            .testTag("ministry_card_${ministry.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardWashBrush)
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OrganizationLogoView(
                logoUrl = "",
                fallbackIcon = Icons.Rounded.AccountBalance,
                colorKey = "blue",
                contentDescription = if (isBangla) ministry.nameBn else ministry.nameEn,
                size = 40.dp,
                isGovtEntity = true,
                itemId = ministry.id,
                portalUrl = ministry.url
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBangla) ministry.nameBn else ministry.nameEn,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isBangla) ministry.nameEn else ministry.nameBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = ext.verifiedText,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "#$indexNumber • ${ministry.domainDisplay}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.verifiedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (isPinned) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "Pinned",
                    tint = ext.amberText,
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ext.brandPrimary
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = if (isBangla) "খুলুন" else "Open",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                        color = ext.brandOnPrimary,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = if (isBangla) "ওয়েবসাইট খুলুন" else "Open ministry portal",
                        tint = ext.brandOnPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

