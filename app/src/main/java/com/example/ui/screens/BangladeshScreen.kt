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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.HolidayVillage
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GovDirectoryRepository
import com.example.model.BdAdminDirectory
import com.example.model.BdDistrictAdmin
import com.example.model.BdDivisionAdmin
import com.example.model.BdUpazilaAdmin
import com.example.model.DistrictPortal
import com.example.model.DivisionGroup
import com.example.ui.GovBdUiState
import com.example.ui.components.BdGovtLogoEmblem
import com.example.ui.components.SearchPillBar
import com.example.ui.theme.LocalGovBdColors

private enum class AdminLevel {
    DIVISIONS,
    DISTRICTS,
    UPAZILAS,
    UNIONS
}

private data class AdminSearchMatch(
    val typeLabelEn: String,
    val typeLabelBn: String,
    val titleEn: String,
    val titleBn: String,
    val subtitleEn: String,
    val subtitleBn: String,
    val divisionId: String,
    val districtId: String? = null,
    val upazilaId: String? = null,
    val url: String? = null
)

@Composable
fun BangladeshScreen(
    uiState: GovBdUiState,
    onSearchQueryChange: (String) -> Unit,
    onResetExplorer: () -> Unit,
    onSelectDivision: (String) -> Unit,
    onSelectDistrict: (divisionId: String, districtId: String) -> Unit,
    onSelectUpazila: (divisionId: String, districtId: String, upazilaId: String) -> Unit,
    onNavigateUp: () -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit,
    onTogglePin: (id: String, title: String?) -> Unit = { _, _ -> },
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val isBangla = uiState.isBangla
    val pinnedSet = uiState.pinnedIdsSet
    val directory = uiState.bdAdminDirectory ?: return

    val selectedDivision = uiState.selectedAdminDivision
    val selectedDistrict = uiState.selectedAdminDistrict
    val selectedUpazila = uiState.selectedAdminUpazila

    val currentLevel = when {
        selectedUpazila != null -> AdminLevel.UNIONS
        selectedDistrict != null -> AdminLevel.UPAZILAS
        selectedDivision != null -> AdminLevel.DISTRICTS
        else -> AdminLevel.DIVISIONS
    }

    val selectionKey = "${uiState.adminSelectedDivisionId.orEmpty()}|${uiState.adminSelectedDistrictId.orEmpty()}|${uiState.adminSelectedUpazilaId.orEmpty()}"
    var previousSelectionKey by remember { mutableStateOf(selectionKey) }
    LaunchedEffect(selectionKey) {
        if (previousSelectionKey != selectionKey) {
            previousSelectionKey = selectionKey
            listState.scrollToItem(0)
        }
    }

    val searchQuery = uiState.adminSearchQuery.trim()
    val searchResults = remember(directory, searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else searchAdminDirectory(directory, searchQuery)
    }
    val visibleSearchResults = remember(searchResults) { searchResults.take(80) }
    val wideDivisionRows = remember(directory.divisions) { directory.divisions.chunked(2) }
    val wideDistrictRows = remember(selectedDivision) {
        selectedDivision?.districts?.chunked(2).orEmpty()
    }
    val wideUpazilaRows = remember(selectedDistrict) {
        selectedDistrict?.upazilas?.chunked(2).orEmpty()
    }
    val wideUnionRows = remember(selectedUpazila) {
        selectedUpazila?.unions?.chunked(2).orEmpty()
    }
    val matchingDivisionPortal = remember(selectedDivision, uiState.divisions) {
        selectedDivision?.let { findMatchingDivisionPortal(it, uiState.divisions) }
    }
    val matchingDistrictPortal = remember(selectedDistrict, uiState.allDistricts) {
        selectedDistrict?.let { findMatchingDistrictPortal(it, uiState.allDistricts) }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWide = maxWidth >= 600.dp

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
                    .testTag("bangladesh_admin_list"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Title with Bangladesh Government Seal
                item(key = "bd_header", contentType = "bd_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BdGovtLogoEmblem(
                            size = 48.dp,
                            modifier = Modifier.testTag("bangladesh_header_govt_seal")
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBangla) {
                                    "বাংলাদেশ প্রশাসনিক কাঠামো"
                                } else {
                                    "Bangladesh Administrative Map"
                                },
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isBangla) {
                                    "গণপ্রজাতন্ত্রী বাংলাদেশ • বিভাগ → জেলা → উপজেলা → ইউনিয়ন"
                                } else {
                                    "National Hierarchy • Division → District → Upazila → Union"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Statistical Summary Card (সংখ্যাগত হিসাব)
                item(key = "bd_stats_card", contentType = "bd_stats_card") {
                    BangladeshStatsCard(
                        directory = directory,
                        isBangla = isBangla,
                        currentLevel = currentLevel,
                        isWide = isWide,
                        onExploreDivisions = onResetExplorer
                    )
                }

                // Search Bar across Divisions, Districts, Upazilas & Unions
                item(key = "bd_search_bar", contentType = "bd_search_bar") {
                    SearchPillBar(
                        query = uiState.adminSearchQuery,
                        onQueryChange = onSearchQueryChange,
                        placeholder = if (isBangla) {
                            "বিভাগ, জেলা, উপজেলা বা ইউনিয়ন খুঁজুন..."
                        } else {
                            "Search division, district, upazila or union..."
                        },
                        testTag = "bangladesh_search_input"
                    )
                }

                // If searching, show unified instant search results
                if (searchQuery.isNotBlank()) {
                    item(key = "bd_search_header", contentType = "section_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isBangla) {
                                    "অনুসন্ধানের ফলাফল (${toBanglaDigits(searchResults.size)}টি)"
                                } else {
                                    "Search Results (${searchResults.size})"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = if (isBangla) "ট্যাপ করে দেখুন" else "Tap to explore",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.brandPrimary
                            )
                        }
                    }

                    if (searchResults.isEmpty()) {
                        item(key = "bd_search_empty", contentType = "empty_card") {
                            AdminEmptySearchCard(
                                query = searchQuery,
                                isBangla = isBangla,
                                onClear = { onSearchQueryChange("") }
                            )
                        }
                    } else {
                        itemsIndexed(
                            items = visibleSearchResults,
                            key = { idx, match ->
                                "adm_sr_${match.typeLabelEn}_${match.divisionId}_${match.districtId}_${match.upazilaId}_${match.titleEn}_$idx"
                            },
                            contentType = { _, _ -> "admin_search_result" }
                        ) { _, match ->
                            val adminPinId = match.upazilaId
                                ?: match.districtId?.let { "adm_dist_$it" }
                                ?: "adm_div_${match.divisionId}"
                            AdminSearchResultCard(
                                match = match,
                                isBangla = isBangla,
                                isPinned = adminPinId in pinnedSet,
                                onTogglePin = {
                                    onTogglePin(adminPinId, if (isBangla) match.titleBn else match.titleEn)
                                },
                                onOpenWebsite = match.url?.let { url ->
                                    {
                                        onOpenUrl(
                                            if (isBangla) match.titleBn else match.titleEn,
                                            url
                                        )
                                    }
                                },
                                onClick = {
                                    when {
                                        match.upazilaId != null && match.districtId != null -> {
                                            onSelectUpazila(match.divisionId, match.districtId, match.upazilaId)
                                        }
                                        match.districtId != null -> {
                                            onSelectDistrict(match.divisionId, match.districtId)
                                        }
                                        else -> {
                                            onSelectDivision(match.divisionId)
                                        }
                                    }
                                }
                            )
                        }
                    }
                } else {
                    // Breadcrumb Navigation & Step Indicator
                    item(key = "bd_breadcrumb", contentType = "bd_breadcrumb") {
                        AdminBreadcrumbBar(
                            isBangla = isBangla,
                            selectedDivision = selectedDivision,
                            selectedDistrict = selectedDistrict,
                            selectedUpazila = selectedUpazila,
                            onResetRoot = onResetExplorer,
                            onSelectDivision = { divId -> onSelectDivision(divId) },
                            onSelectDistrict = { divId, distId -> onSelectDistrict(divId, distId) },
                            onNavigateUp = onNavigateUp
                        )
                    }

                    // Level-specific interactive content
                    when (currentLevel) {
                        AdminLevel.DIVISIONS -> {
                            item(key = "bd_level_header_div", contentType = "level_header") {
                                LevelSectionHeader(
                                    title = if (isBangla) {
                                        "১ম ধাপ: বিভাগ নির্বাচন করুন (${toBanglaDigits(directory.divisions.size)}টি)"
                                    } else {
                                        "Step 1: Select a Division (${directory.divisions.size})"
                                    },
                                    subtitle = if (isBangla) {
                                        "যেকোনো বিভাগে ক্লিক করে জেলা, উপজেলা ও ইউনিয়ন দেখুন"
                                    } else {
                                        "Tap any division to explore its districts, upazilas & unions"
                                    }
                                )
                            }

                            if (isWide) {
                                itemsIndexed(
                                    items = wideDivisionRows,
                                    key = { _, row -> "div_row_${row.first().id}" },
                                    contentType = { _, _ -> "division_row" }
                                ) { rowIdx, pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        pair.forEachIndexed { colIdx, division ->
                                            val globalIdx = rowIdx * 2 + colIdx + 1
                                            val divPinId = "adm_div_${division.id}"
                                            AdminDivisionCard(
                                                indexNumber = globalIdx,
                                                division = division,
                                                isBangla = isBangla,
                                                isPinned = divPinId in pinnedSet,
                                                onTogglePin = {
                                                    onTogglePin(divPinId, if (isBangla) "${division.nameBn} বিভাগ" else "${division.nameEn} Division")
                                                },
                                                onClick = { onSelectDivision(division.id) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            } else {
                                itemsIndexed(
                                    items = directory.divisions,
                                    key = { _, div -> div.id },
                                    contentType = { _, _ -> "division_card" }
                                ) { idx, division ->
                                    val divPinId = "adm_div_${division.id}"
                                    AdminDivisionCard(
                                        indexNumber = idx + 1,
                                        division = division,
                                        isBangla = isBangla,
                                        isPinned = divPinId in pinnedSet,
                                        onTogglePin = {
                                            onTogglePin(divPinId, if (isBangla) "${division.nameBn} বিভাগ" else "${division.nameEn} Division")
                                        },
                                        onClick = { onSelectDivision(division.id) }
                                    )
                                }
                            }
                        }

                        AdminLevel.DISTRICTS -> {
                            val division = selectedDivision!!

                            item(key = "bd_parent_div_${division.id}", contentType = "parent_banner") {
                                SelectedParentContextBanner(
                                    badge = if (isBangla) "বিভাগ" else "DIVISION",
                                    title = if (isBangla) "${division.nameBn} বিভাগ" else "${division.nameEn} Division",
                                    subtitle = if (isBangla) {
                                        "${toBanglaDigits(division.districtCount)}টি জেলা • ${toBanglaDigits(division.upazilaCount)}টি উপজেলা • ${formatCountBn(division.unionCount)}টি ইউনিয়ন"
                                    } else {
                                        "${division.districtCount} Districts • ${division.upazilaCount} Upazilas • ${formatCountEn(division.unionCount)} Unions"
                                    },
                                    portalActionLabel = if (matchingDivisionPortal != null) {
                                        if (isBangla) "বিভাগীয় পোর্টাল ভিজিট করুন" else "Division Portal"
                                    } else null,
                                    onOpenPortal = matchingDivisionPortal?.let { portal ->
                                        {
                                            onOpenUrl(
                                                if (isBangla) portal.divisionBn else portal.divisionEn,
                                                portal.divisionUrl
                                            )
                                        }
                                    }
                                )
                            }

                            item(key = "bd_level_header_dist_${division.id}", contentType = "level_header") {
                                LevelSectionHeader(
                                    title = if (isBangla) {
                                        "২য় ধাপ: জেলা নির্বাচন করুন (${toBanglaDigits(division.districts.size)}টি)"
                                    } else {
                                        "Step 2: Select a District (${division.districts.size})"
                                    },
                                    subtitle = if (isBangla) {
                                        "উপজেলা ও ইউনিয়ন তালিকা দেখতে জেলায় ক্লিক করুন"
                                    } else {
                                        "Tap a district to view its upazilas and unions"
                                    }
                                )
                            }

                            if (isWide) {
                                itemsIndexed(
                                    items = wideDistrictRows,
                                    key = { _, row -> "dist_row_${row.first().id}" },
                                    contentType = { _, _ -> "district_row" }
                                ) { rowIdx, pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        pair.forEachIndexed { colIdx, district ->
                                            val globalIdx = rowIdx * 2 + colIdx + 1
                                            val distPinId = "adm_dist_${district.id}"
                                            AdminDistrictCard(
                                                indexNumber = globalIdx,
                                                district = district,
                                                isBangla = isBangla,
                                                isPinned = distPinId in pinnedSet,
                                                onTogglePin = {
                                                    onTogglePin(distPinId, if (isBangla) "${district.nameBn} জেলা" else "${district.nameEn} District")
                                                },
                                                onClick = { onSelectDistrict(division.id, district.id) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            } else {
                                itemsIndexed(
                                    items = division.districts,
                                    key = { _, dist -> dist.id },
                                    contentType = { _, _ -> "district_card" }
                                ) { idx, district ->
                                    val distPinId = "adm_dist_${district.id}"
                                    AdminDistrictCard(
                                        indexNumber = idx + 1,
                                        district = district,
                                        isBangla = isBangla,
                                        isPinned = distPinId in pinnedSet,
                                        onTogglePin = {
                                            onTogglePin(distPinId, if (isBangla) "${district.nameBn} জেলা" else "${district.nameEn} District")
                                        },
                                        onClick = { onSelectDistrict(division.id, district.id) }
                                    )
                                }
                            }
                        }

                        AdminLevel.UPAZILAS -> {
                            val division = selectedDivision!!
                            val district = selectedDistrict!!

                            item(key = "bd_parent_dist_${district.id}", contentType = "parent_banner") {
                                SelectedParentContextBanner(
                                    badge = if (isBangla) "জেলা" else "DISTRICT",
                                    title = if (isBangla) "${district.nameBn} জেলা" else "${district.nameEn} District",
                                    subtitle = if (isBangla) {
                                        "${division.nameBn} বিভাগ • ${toBanglaDigits(district.upazilaCount)}টি উপজেলা • ${formatCountBn(district.unionCount)}টি ইউনিয়ন"
                                    } else {
                                        "${division.nameEn} Division • ${district.upazilaCount} Upazilas • ${formatCountEn(district.unionCount)} Unions"
                                    },
                                    portalActionLabel = if (matchingDistrictPortal != null) {
                                        if (isBangla) "জেলা পোর্টাল খুলুন" else "Open District Portal"
                                    } else null,
                                    onOpenPortal = matchingDistrictPortal?.let { portal ->
                                        {
                                            onOpenUrl(
                                                if (isBangla) portal.nameBn else portal.nameEn,
                                                portal.url
                                            )
                                        }
                                    }
                                )
                            }

                            item(key = "bd_level_header_upz_${district.id}", contentType = "level_header") {
                                LevelSectionHeader(
                                    title = if (isBangla) {
                                        "৩য় ধাপ: উপজেলা নির্বাচন করুন (${toBanglaDigits(district.upazilas.size)}টি)"
                                    } else {
                                        "Step 3: Select an Upazila (${district.upazilas.size})"
                                    },
                                    subtitle = if (isBangla) {
                                        "সকল ইউনিয়নের তালিকা দেখতে উপজেলায় ক্লিক করুন"
                                    } else {
                                        "Tap an upazila to see its listed unions"
                                    }
                                )
                            }

                            if (isWide) {
                                itemsIndexed(
                                    items = wideUpazilaRows,
                                    key = { _, row -> "upz_row_${row.first().id}" },
                                    contentType = { _, _ -> "upazila_row" }
                                ) { rowIdx, pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        pair.forEachIndexed { colIdx, upazila ->
                                            val globalIdx = rowIdx * 2 + colIdx + 1
                                            AdminUpazilaCard(
                                                indexNumber = globalIdx,
                                                upazila = upazila,
                                                isBangla = isBangla,
                                                isPinned = upazila.id in pinnedSet,
                                                onTogglePin = {
                                                    onTogglePin(upazila.id, if (isBangla) upazila.nameBn else upazila.nameEn)
                                                },
                                                onOpenWebsite = if (upazila.url.isNotBlank()) {
                                                    {
                                                        onOpenUrl(
                                                            if (isBangla) "${upazila.nameBn} উপজেলা পোর্টাল" else "${upazila.nameEn} Upazila Portal",
                                                            upazila.url
                                                        )
                                                    }
                                                } else null,
                                                onClick = {
                                                    onSelectUpazila(division.id, district.id, upazila.id)
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            } else {
                                itemsIndexed(
                                    items = district.upazilas,
                                    key = { _, upz -> upz.id },
                                    contentType = { _, _ -> "upazila_card" }
                                ) { idx, upazila ->
                                    AdminUpazilaCard(
                                        indexNumber = idx + 1,
                                        upazila = upazila,
                                        isBangla = isBangla,
                                        isPinned = upazila.id in pinnedSet,
                                        onTogglePin = {
                                            onTogglePin(upazila.id, if (isBangla) upazila.nameBn else upazila.nameEn)
                                        },
                                        onOpenWebsite = if (upazila.url.isNotBlank()) {
                                            {
                                                onOpenUrl(
                                                    if (isBangla) "${upazila.nameBn} উপজেলা পোর্টাল" else "${upazila.nameEn} Upazila Portal",
                                                    upazila.url
                                                )
                                            }
                                        } else null,
                                        onClick = {
                                            onSelectUpazila(division.id, district.id, upazila.id)
                                        }
                                    )
                                }
                            }
                        }

                        AdminLevel.UNIONS -> {
                            val division = selectedDivision!!
                            val district = selectedDistrict!!
                            val upazila = selectedUpazila!!
                            val hasUpazilaUrl = upazila.url.isNotBlank()
                            val effectivePortalUrl = upazila.url.takeIf { it.isNotBlank() } ?: matchingDistrictPortal?.url
                            val effectivePortalTitle = if (hasUpazilaUrl) {
                                if (isBangla) "${upazila.nameBn} উপজেলা ওয়েবসাইট" else "${upazila.nameEn} Upazila Website"
                            } else {
                                if (isBangla) matchingDistrictPortal?.nameBn ?: district.nameBn else matchingDistrictPortal?.nameEn ?: district.nameEn
                            }

                            item(key = "bd_parent_upz_${upazila.id}", contentType = "parent_banner") {
                                SelectedParentContextBanner(
                                    badge = if (isBangla) "উপজেলা" else "UPAZILA",
                                    title = if (isBangla) "${upazila.nameBn} উপজেলা" else "${upazila.nameEn} Upazila",
                                    subtitle = buildString {
                                        if (isBangla) {
                                            append("${district.nameBn} জেলা, ${division.nameBn} বিভাগ • ${toBanglaDigits(upazila.unionCount)}টি ইউনিয়ন")
                                        } else {
                                            append("${district.nameEn} District, ${division.nameEn} Division • ${upazila.unionCount} Unions")
                                        }
                                        if (upazila.domainDisplay.isNotBlank()) {
                                            append(" • ${upazila.domainDisplay}")
                                        }
                                    },
                                    portalActionLabel = when {
                                        hasUpazilaUrl -> if (isBangla) "উপজেলা ওয়েবসাইট" else "Upazila Website"
                                        matchingDistrictPortal != null -> if (isBangla) "${district.nameBn} পোর্টাল" else "${district.nameEn} Portal"
                                        else -> null
                                    },
                                    onOpenPortal = effectivePortalUrl?.let { portalUrl ->
                                        { onOpenUrl(effectivePortalTitle, portalUrl) }
                                    }
                                )
                            }

                            item(key = "bd_level_header_union_${upazila.id}", contentType = "level_header") {
                                LevelSectionHeader(
                                    title = if (isBangla) {
                                        "৪র্থ ধাপ: ইউনিয়ন তালিকা (${toBanglaDigits(upazila.unions.size)}টি)"
                                    } else {
                                        "Step 4: Unions in ${upazila.nameEn} (${upazila.unions.size})"
                                    },
                                    subtitle = if (isBangla) {
                                        "${upazila.nameBn} উপজেলার তালিকাভুক্ত সকল ইউনিয়ন"
                                    } else {
                                        "All listed unions under ${upazila.nameEn} Upazila"
                                    }
                                )
                            }

                            if (upazila.unions.isEmpty()) {
                                item(key = "bd_unions_empty", contentType = "empty_card") {
                                    Card(
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, ext.cardBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (isBangla) {
                                                "এই সিটি/পৌর এলাকার জন্য কোনো ইউনিয়ন তালিকাভুক্ত নেই।"
                                            } else {
                                                "No rural unions listed for this metropolitan/municipal unit."
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    }
                                }
                            } else if (isWide) {
                                itemsIndexed(
                                    items = wideUnionRows,
                                    key = { rowIdx, _ -> "union_row_${upazila.id}_$rowIdx" },
                                    contentType = { _, _ -> "union_row" }
                                ) { rowIdx, pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEachIndexed { colIdx, unionName ->
                                            val num = rowIdx * 2 + colIdx + 1
                                            AdminUnionCard(
                                                indexNumber = num,
                                                unionName = unionName,
                                                upazilaName = if (isBangla) upazila.nameBn else upazila.nameEn,
                                                isBangla = isBangla,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            } else {
                                itemsIndexed(
                                    items = upazila.unions,
                                    key = { idx, unionName -> "union_${upazila.id}_${idx}_$unionName" },
                                    contentType = { _, _ -> "union_card" }
                                ) { idx, unionName ->
                                    AdminUnionCard(
                                        indexNumber = idx + 1,
                                        unionName = unionName,
                                        upazilaName = if (isBangla) upazila.nameBn else upazila.nameEn,
                                        isBangla = isBangla
                                    )
                                }
                            }
                        }
                    }
                }

                // Official Source Attribution Strip
                item(key = "bd_source_footer", contentType = "source_footer") {
                    val primarySource = uiState.appInfo?.primarySource ?: "https://bangladesh.gov.bd"
                    Surface(
                        onClick = { onOpenUrl("Bangladesh National Portal", primarySource) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bangladesh_source_footer")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isBangla) {
                                    "তথ্যসূত্র: bangladesh.gov.bd (জাতীয় তথ্য বাতায়ন)"
                                } else {
                                    "Source: bangladesh.gov.bd (National Web Portal)"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.verifiedText,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = if (isBangla) "উৎস দেখুন" else "Open source",
                                tint = ext.brandPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BangladeshStatsCard(
    directory: BdAdminDirectory,
    isBangla: Boolean,
    currentLevel: AdminLevel,
    isWide: Boolean,
    onExploreDivisions: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val gradientBrush = remember(ext.isDark) {
        val gradientColors = if (ext.isDark) {
            listOf(Color(0xFF0A3327), Color(0xFF104B3A))
        } else {
            listOf(Color(0xFF006A4E), Color(0xFF00513C))
        }
        Brush.linearGradient(colors = gradientColors)
    }

    Card(
        onClick = onExploreDivisions,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bangladesh_stats_summary_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradientBrush)
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        BdGovtLogoEmblem(size = 38.dp)
                        Column {
                            Text(
                                text = if (isBangla) "বাংলাদেশ • সংখ্যাগত হিসাব" else "Bangladesh • At a Glance",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 15.5.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = if (isBangla) {
                                    "ক্লিক করে বিভাগ → জেলা → উপজেলা → ইউনিয়ন দেখুন • উৎস: bangladesh.gov.bd"
                                } else {
                                    "Tap to browse Division → District → Upazila → Union • Source: bangladesh.gov.bd"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }

                    if (currentLevel != AdminLevel.DIVISIONS) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onExploreDivisions)
                        ) {
                            Text(
                                text = if (isBangla) "সব বিভাগ" else "All 8 Divs",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // 4 Statistical Tiles
                val stats = remember(directory, isBangla) {
                    listOf(
                        StatMetric(
                            labelBn = "বিভাগ",
                            labelEn = "Divisions",
                            valueText = if (isBangla) "${toBanglaDigits(directory.totalDivisions)}টি" else directory.totalDivisions.toString(),
                            icon = Icons.Rounded.Public,
                            tag = "stats_card_divisions"
                        ),
                        StatMetric(
                            labelBn = "জেলা",
                            labelEn = "Districts",
                            valueText = if (isBangla) "${toBanglaDigits(directory.totalDistricts)}টি" else directory.totalDistricts.toString(),
                            icon = Icons.Rounded.Map,
                            tag = "stats_card_districts"
                        ),
                        StatMetric(
                            labelBn = "উপজেলা",
                            labelEn = "Upazilas",
                            valueText = if (isBangla) "${toBanglaDigits(directory.totalUpazilas)}টি" else directory.totalUpazilas.toString(),
                            icon = Icons.Rounded.LocationCity,
                            tag = "stats_card_upazilas"
                        ),
                        StatMetric(
                            labelBn = "ইউনিয়ন",
                            labelEn = "Unions",
                            valueText = if (isBangla) "${formatCountBn(directory.totalUnionsNational)}টি" else formatCountEn(directory.totalUnionsNational),
                            icon = Icons.Rounded.HolidayVillage,
                            tag = "stats_card_unions"
                        )
                    )
                }

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        stats.forEach { stat ->
                            StatMetricTile(
                                stat = stat,
                                isBangla = isBangla,
                                modifier = Modifier.weight(1f),
                                onClick = onExploreDivisions
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatMetricTile(
                                stat = stats[0],
                                isBangla = isBangla,
                                modifier = Modifier.weight(1f),
                                onClick = onExploreDivisions
                            )
                            StatMetricTile(
                                stat = stats[1],
                                isBangla = isBangla,
                                modifier = Modifier.weight(1f),
                                onClick = onExploreDivisions
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatMetricTile(
                                stat = stats[2],
                                isBangla = isBangla,
                                modifier = Modifier.weight(1f),
                                onClick = onExploreDivisions
                            )
                            StatMetricTile(
                                stat = stats[3],
                                isBangla = isBangla,
                                modifier = Modifier.weight(1f),
                                onClick = onExploreDivisions
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class StatMetric(
    val labelBn: String,
    val labelEn: String,
    val valueText: String,
    val icon: ImageVector,
    val tag: String
)

@Composable
private fun StatMetricTile(
    stat: StatMetric,
    isBangla: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
        modifier = modifier.testTag(stat.tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = stat.icon,
                    contentDescription = if (isBangla) stat.labelBn else stat.labelEn,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBangla) stat.labelBn else stat.labelEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stat.valueText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Normal,
                        fontSize = 17.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun AdminBreadcrumbBar(
    isBangla: Boolean,
    selectedDivision: BdDivisionAdmin?,
    selectedDistrict: BdDistrictAdmin?,
    selectedUpazila: BdUpazilaAdmin?,
    onResetRoot: () -> Unit,
    onSelectDivision: (String) -> Unit,
    onSelectDistrict: (String, String) -> Unit,
    onNavigateUp: () -> Unit
) {
    val ext = LocalGovBdColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectedDivision != null) {
                Surface(
                    onClick = onNavigateUp,
                    shape = RoundedCornerShape(10.dp),
                    color = ext.softMintBg,
                    modifier = Modifier.testTag("admin_back_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (isBangla) "পেছনে যান" else "Back",
                            tint = ext.brandPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isBangla) "ফিরে যান" else "Back",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                            color = ext.brandPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BreadcrumbChip(
                    label = if (isBangla) "বাংলাদেশ (৮ বিভাগ)" else "Bangladesh",
                    active = selectedDivision == null,
                    onClick = onResetRoot,
                    testTag = "admin_breadcrumb_root"
                )

                if (selectedDivision != null) {
                    BreadcrumbSeparator()
                    BreadcrumbChip(
                        label = if (isBangla) selectedDivision.nameBn else selectedDivision.nameEn,
                        active = selectedDistrict == null,
                        onClick = { onSelectDivision(selectedDivision.id) },
                        testTag = "admin_breadcrumb_division"
                    )
                }

                if (selectedDivision != null && selectedDistrict != null) {
                    BreadcrumbSeparator()
                    BreadcrumbChip(
                        label = if (isBangla) selectedDistrict.nameBn else selectedDistrict.nameEn,
                        active = selectedUpazila == null,
                        onClick = { onSelectDistrict(selectedDivision.id, selectedDistrict.id) },
                        testTag = "admin_breadcrumb_district"
                    )
                }

                if (selectedUpazila != null) {
                    BreadcrumbSeparator()
                    BreadcrumbChip(
                        label = if (isBangla) selectedUpazila.nameBn else selectedUpazila.nameEn,
                        active = true,
                        onClick = {},
                        testTag = "admin_breadcrumb_upazila"
                    )
                }
            }
        }
    }
}

@Composable
private fun BreadcrumbChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val ext = LocalGovBdColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (active) ext.brandPrimary else ext.softMintBg,
        modifier = Modifier.testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Normal
            ),
            color = if (active) ext.brandOnPrimary else ext.softMintText,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            maxLines = 1
        )
    }
}

@Composable
private fun BreadcrumbSeparator() {
    Icon(
        imageVector = Icons.Rounded.ChevronRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .padding(horizontal = 2.dp)
            .size(16.dp)
    )
}

@Composable
private fun LevelSectionHeader(
    title: String,
    subtitle: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SelectedParentContextBanner(
    badge: String,
    title: String,
    subtitle: String,
    portalActionLabel: String?,
    onOpenPortal: (() -> Unit)?
) {
    val ext = LocalGovBdColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ext.softMintBg,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ext.brandPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountTree,
                        contentDescription = badge,
                        tint = ext.brandOnPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                            color = ext.brandPrimary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (portalActionLabel != null && onOpenPortal != null) {
                Surface(
                    onClick = onOpenPortal,
                    shape = RoundedCornerShape(12.dp),
                    color = ext.brandPrimary,
                    modifier = Modifier.testTag("admin_open_official_portal_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = portalActionLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                            color = ext.brandOnPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = portalActionLabel,
                            tint = ext.brandOnPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun AdminDivisionCard(
    indexNumber: Int,
    division: BdDivisionAdmin,
    isBangla: Boolean,
    isPinned: Boolean = false,
    onTogglePin: () -> Unit = {},
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (isPinned) 1.5.dp else 1.dp,
            if (isPinned) ext.amberText.copy(alpha = 0.65f) else ext.cardBorder
        ),
        shadowElevation = 0.5.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePin()
                }
            )
            .testTag("admin_division_card_${division.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ext.softMintBg,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (isBangla) toBanglaDigits(indexNumber) else indexNumber.toString(),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                            color = ext.brandPrimary
                        )
                    }
                }
                BdGovtLogoEmblem(
                    size = 36.dp,
                    modifier = Modifier.testTag("division_govt_seal_${division.id}")
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBangla) "${division.nameBn} বিভাগ" else "${division.nameEn} Division",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isBangla) division.nameEn else division.nameBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CountPill(
                        text = if (isBangla) "${toBanglaDigits(division.districtCount)} জেলা" else "${division.districtCount} Districts",
                        isAmber = false
                    )
                    CountPill(
                        text = if (isBangla) "${toBanglaDigits(division.upazilaCount)} উপজেলা" else "${division.upazilaCount} Upazilas",
                        isAmber = true
                    )
                    CountPill(
                        text = if (isBangla) "${formatCountBn(division.unionCount)} ইউনিয়ন" else "${formatCountEn(division.unionCount)} Unions",
                        isAmber = false
                    )
                }
            }

            if (isPinned) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "Pinned",
                    tint = ext.amberText,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = if (isBangla) "জেলা দেখুন" else "View districts",
                tint = ext.brandPrimary
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun AdminDistrictCard(
    indexNumber: Int,
    district: BdDistrictAdmin,
    isBangla: Boolean,
    isPinned: Boolean = false,
    onTogglePin: () -> Unit = {},
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (isPinned) 1.5.dp else 1.dp,
            if (isPinned) ext.amberText.copy(alpha = 0.65f) else ext.cardBorder
        ),
        shadowElevation = 0.5.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePin()
                }
            )
            .testTag("admin_district_card_${district.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ext.softMintBg,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (isBangla) toBanglaDigits(indexNumber) else indexNumber.toString(),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                            color = ext.brandPrimary
                        )
                    }
                }
                BdGovtLogoEmblem(
                    size = 34.dp,
                    modifier = Modifier.testTag("district_govt_seal_${district.id}")
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBangla) "${district.nameBn} জেলা" else "${district.nameEn} District",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Normal,
                        fontSize = 15.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isBangla) district.nameEn else district.nameBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CountPill(
                        text = if (isBangla) "${toBanglaDigits(district.upazilaCount)}টি উপজেলা" else "${district.upazilaCount} Upazilas",
                        isAmber = false
                    )
                    CountPill(
                        text = if (isBangla) "${formatCountBn(district.unionCount)}টি ইউনিয়ন" else "${formatCountEn(district.unionCount)} Unions",
                        isAmber = true
                    )
                }
            }

            if (isPinned) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "Pinned",
                    tint = ext.amberText,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(18.dp)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = if (isBangla) "উপজেলা দেখুন" else "View upazilas",
                tint = ext.brandPrimary
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AdminUpazilaCard(
    indexNumber: Int,
    upazila: BdUpazilaAdmin,
    isBangla: Boolean,
    isPinned: Boolean = false,
    onTogglePin: () -> Unit = {},
    onOpenWebsite: (() -> Unit)?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (isPinned) 1.5.dp else 1.dp,
            if (isPinned) ext.amberText.copy(alpha = 0.65f) else ext.cardBorder
        ),
        shadowElevation = 0.5.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePin()
                }
            )
            .testTag("admin_upazila_card_${upazila.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ext.softMintBg,
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isBangla) toBanglaDigits(indexNumber) else indexNumber.toString(),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                                color = ext.brandPrimary
                            )
                        }
                    }
                    BdGovtLogoEmblem(
                        size = 34.dp,
                        modifier = Modifier.testTag("upazila_govt_seal_${upazila.id}")
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isBangla) upazila.nameBn else upazila.nameEn,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 15.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (upazila.domainDisplay.isNotBlank()) {
                            if (isBangla) {
                                "অফিসিয়াল ওয়েবসাইট • ${upazila.domainDisplay}"
                            } else {
                                "Official Website • ${upazila.domainDisplay}"
                            }
                        } else {
                            if (isBangla) "${upazila.nameBn} উপজেলা" else "${upazila.nameEn} Upazila"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (upazila.domainDisplay.isNotBlank()) ext.verifiedText else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isPinned) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = "Pinned",
                        tint = ext.amberText,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = if (isBangla) "ইউনিয়ন দেখুন" else "View unions",
                    tint = ext.brandPrimary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CountPill(
                    text = if (isBangla) "${toBanglaDigits(upazila.unionCount)}টি ইউনিয়ন" else "${upazila.unionCount} Unions",
                    isAmber = upazila.unionCount == 0
                )

                if (onOpenWebsite != null) {
                    Surface(
                        onClick = onOpenWebsite,
                        shape = RoundedCornerShape(50),
                        color = ext.brandPrimary,
                        modifier = Modifier.testTag("admin_upazila_open_${upazila.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = if (isBangla) "ওয়েবসাইট" else "Website",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = ext.brandOnPrimary,
                                maxLines = 1
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = if (isBangla) "${upazila.nameBn} ওয়েবসাইট খুলুন" else "Open ${upazila.nameEn} website",
                                tint = ext.brandOnPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUnionCard(
    indexNumber: Int,
    unionName: String,
    upazilaName: String,
    isBangla: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_union_card_$indexNumber")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = ext.softMintBg,
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (isBangla) toBanglaDigits(indexNumber) else indexNumber.toString(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                            color = ext.brandPrimary
                        )
                    }
                }
                BdGovtLogoEmblem(
                    size = 30.dp,
                    modifier = Modifier.testTag("union_govt_seal_$indexNumber")
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = unionName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Normal,
                        fontSize = 15.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isBangla) "$unionName ইউনিয়ন • $upazilaName" else "$unionName Union • $upazilaName",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.HolidayVillage,
                contentDescription = null,
                tint = ext.softMintText,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AdminSearchResultCard(
    match: AdminSearchMatch,
    isBangla: Boolean,
    isPinned: Boolean = false,
    onTogglePin: () -> Unit = {},
    onOpenWebsite: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (isPinned) 1.5.dp else 1.dp,
            if (isPinned) ext.amberText.copy(alpha = 0.65f) else ext.cardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePin()
                }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ext.softMintBg
                    ) {
                        Text(
                            text = if (isBangla) match.typeLabelBn else match.typeLabelEn,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                            color = ext.softMintText,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (isPinned) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Pinned",
                            tint = ext.amberText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = if (isBangla) match.titleBn else match.titleEn,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isBangla) match.subtitleBn else match.subtitleEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (onOpenWebsite != null) {
                Surface(
                    onClick = onOpenWebsite,
                    shape = RoundedCornerShape(50),
                    color = ext.brandPrimary
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = if (isBangla) "ওয়েবসাইট" else "Portal",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                            color = ext.brandOnPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = if (isBangla) "ওয়েবসাইট খুলুন" else "Open website",
                            tint = ext.brandOnPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = ext.brandPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun AdminEmptySearchCard(
    query: String,
    isBangla: Boolean,
    onClear: () -> Unit
) {
    val ext = LocalGovBdColors.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (isBangla) {
                    "\"$query\" নামে কোনো বিভাগ, জেলা, উপজেলা বা ইউনিয়ন পাওয়া যায়নি।"
                } else {
                    "No division, district, upazila, or union matched \"$query\"."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                onClick = onClear,
                shape = RoundedCornerShape(50),
                color = ext.softMintBg
            ) {
                Text(
                    text = if (isBangla) "অনুসন্ধান মুছুন" else "Clear Search",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                    color = ext.brandPrimary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun CountPill(
    text: String,
    isAmber: Boolean
) {
    val ext = LocalGovBdColors.current
    Surface(
        shape = RoundedCornerShape(50),
        color = if (isAmber) ext.amberBg else ext.softMintBg
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Normal
            ),
            color = if (isAmber) ext.amberText else ext.softMintText,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            maxLines = 1,
            softWrap = false
        )
    }
}

private fun searchAdminDirectory(
    directory: BdAdminDirectory,
    query: String
): List<AdminSearchMatch> {
    val matches = mutableListOf<AdminSearchMatch>()
    for (div in directory.divisions) {
        if (GovDirectoryRepository.matchesAdminName(div.nameEn, div.nameBn, query)) {
            matches.add(
                AdminSearchMatch(
                    typeLabelEn = "Division",
                    typeLabelBn = "বিভাগ",
                    titleEn = "${div.nameEn} Division",
                    titleBn = "${div.nameBn} বিভাগ",
                    subtitleEn = "${div.districtCount} Districts • ${div.upazilaCount} Upazilas",
                    subtitleBn = "${toBanglaDigits(div.districtCount)}টি জেলা • ${toBanglaDigits(div.upazilaCount)}টি উপজেলা",
                    divisionId = div.id
                )
            )
        }
        for (dist in div.districts) {
            if (GovDirectoryRepository.matchesAdminName(dist.nameEn, dist.nameBn, query)) {
                matches.add(
                    AdminSearchMatch(
                        typeLabelEn = "District",
                        typeLabelBn = "জেলা",
                        titleEn = "${dist.nameEn} District",
                        titleBn = "${dist.nameBn} জেলা",
                        subtitleEn = "${div.nameEn} Division • ${dist.upazilaCount} Upazilas",
                        subtitleBn = "${div.nameBn} বিভাগ • ${toBanglaDigits(dist.upazilaCount)}টি উপজেলা",
                        divisionId = div.id,
                        districtId = dist.id
                    )
                )
            }
            for (upz in dist.upazilas) {
                if (GovDirectoryRepository.matchesAdminName(upz.nameEn, upz.nameBn, query)) {
                    val domainPart = if (upz.domainDisplay.isNotBlank()) " • ${upz.domainDisplay}" else ""
                    matches.add(
                        AdminSearchMatch(
                            typeLabelEn = "Upazila",
                            typeLabelBn = "উপজেলা",
                            titleEn = "${upz.nameEn} Upazila",
                            titleBn = "${upz.nameBn} উপজেলা",
                            subtitleEn = "${dist.nameEn}, ${div.nameEn} • ${upz.unionCount} Unions$domainPart",
                            subtitleBn = "${dist.nameBn}, ${div.nameBn} • ${toBanglaDigits(upz.unionCount)}টি ইউনিয়ন$domainPart",
                            divisionId = div.id,
                            districtId = dist.id,
                            upazilaId = upz.id,
                            url = upz.url.takeIf { it.isNotBlank() }
                        )
                    )
                }
                for (unionName in upz.unions) {
                    if (unionName.contains(query, ignoreCase = true)) {
                        matches.add(
                            AdminSearchMatch(
                                typeLabelEn = "Union",
                                typeLabelBn = "ইউনিয়ন",
                                titleEn = unionName,
                                titleBn = unionName,
                                subtitleEn = "${upz.nameEn} Upazila • ${dist.nameEn} District",
                                subtitleBn = "${upz.nameBn} উপজেলা • ${dist.nameBn} জেলা",
                                divisionId = div.id,
                                districtId = dist.id,
                                upazilaId = upz.id
                            )
                        )
                    }
                }
            }
        }
    }
    return matches
}

private fun findMatchingDivisionPortal(
    division: BdDivisionAdmin,
    divisionGroups: List<DivisionGroup>
): DivisionGroup? {
    val cleanDiv = division.nameEn.lowercase().trim()
    return divisionGroups.firstOrNull {
        it.divisionEn.lowercase().contains(cleanDiv) || it.divisionBn == division.nameBn
    }
}

private fun findMatchingDistrictPortal(
    district: BdDistrictAdmin,
    allDistricts: List<DistrictPortal>
): DistrictPortal? {
    val clean = normalizeDistrictKey(district.nameEn)
    return allDistricts.firstOrNull {
        normalizeDistrictKey(it.nameEn) == clean || it.nameBn == district.nameBn
    }
}

private fun normalizeDistrictKey(name: String): String =
    when (val lower = name.lowercase().replace("'", "").replace("-", "").replace(" ", "")) {
        "chittagong" -> "chattogram"
        "comilla" -> "cumilla"
        "bogra" -> "bogura"
        "jessore" -> "jashore"
        "barisal" -> "barishal"
        "chapainawabganj", "nawabganj" -> "chapainawabganj"
        "brahmanbaria" -> "brahmanbaria"
        "coxsbazar" -> "coxsbazar"
        else -> lower
    }

private fun toBanglaDigits(number: Int): String =
    toBanglaDigits(number.toString())

private fun toBanglaDigits(raw: String): String {
    val map = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return buildString(raw.length) {
        for (ch in raw) {
            if (ch in '0'..'9') append(map[ch - '0']) else append(ch)
        }
    }
}

private fun formatCountEn(n: Int): String =
    if (n >= 1000) "%,d".format(java.util.Locale.US, n) else n.toString()

private fun formatCountBn(n: Int): String =
    toBanglaDigits(formatCountEn(n))
