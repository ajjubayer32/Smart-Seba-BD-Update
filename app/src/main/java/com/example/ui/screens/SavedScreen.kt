package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DistrictPortal
import com.example.model.PinnedServiceEntry
import com.example.ui.GovBdUiState
import com.example.ui.SavedFilter
import com.example.ui.components.CompactPortalCard
import com.example.ui.components.OrganizationLogoView
import com.example.ui.components.PortalLogoView
import com.example.ui.components.SearchPillBar
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.categoryIconByKey
import com.example.ui.components.isLikelyGovtEntity
import com.example.ui.theme.LocalGovBdColors

@Composable
fun SavedScreen(
    uiState: GovBdUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectSavedFilter: (SavedFilter) -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onTogglePin: (String) -> Unit = {},
    onMovePinnedItem: (String, Int) -> Unit = { _, _ -> },
    onBrowseAllServices: () -> Unit,
    onBack: (() -> Unit)? = null,
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    val ext = LocalGovBdColors.current
    val isBangla = uiState.isBangla
    val query = uiState.savedSearchQuery.trim()
    val pinnedEntries = remember(uiState.pinnedServiceEntries, query) {
        if (query.isBlank()) {
            uiState.pinnedServiceEntries
        } else {
            uiState.pinnedServiceEntries.filter { entry ->
                entry.titleBn.contains(query, true) ||
                    entry.titleEn.contains(query, true) ||
                    entry.url.contains(query, true)
            }
        }
    }
    val savedWebsites = remember(uiState.selectedSavedFilter, uiState.savedWebsites) {
        when (uiState.selectedSavedFilter) {
            SavedFilter.DISTRICTS -> emptyList()
            else -> uiState.savedWebsites
        }
    }
    val savedDistricts = remember(uiState.selectedSavedFilter, uiState.savedDistricts) {
        when (uiState.selectedSavedFilter) {
            SavedFilter.PORTALS -> emptyList()
            else -> uiState.savedDistricts
        }
    }
    val totalAll = uiState.totalPinnedAndSavedCount

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("pinned_saved_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .testTag("pinned_saved_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "saved_header", contentType = "saved_header") {
                val amberStyle = categoryColorStyle("amber")
                val iconBrush = remember(amberStyle.iconGradStart, amberStyle.iconGradEnd) {
                    Brush.linearGradient(colors = listOf(amberStyle.iconGradStart, amberStyle.iconGradEnd))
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
                        if (onBack != null) {
                            Surface(
                                onClick = onBack,
                                shape = CircleShape,
                                color = ext.softMintBg,
                                border = BorderStroke(1.dp, ext.cardBorder),
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("saved_back_button")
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
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(iconBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBangla) "পিন করা ও সংরক্ষিত পোর্টাল" else "Pinned & Saved Portals",
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp, fontWeight = FontWeight.Normal),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isBangla) {
                                    "হোম পেজে দ্রুত অ্যাক্সেসের জন্য পিন করুন ও ক্রম সাজান"
                                } else {
                                    "Pin and reorder your most-used portals on Home"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = amberStyle.chipBg,
                        border = BorderStroke(1.dp, amberStyle.iconTint.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = "${totalAll}${if (isBangla) "টি" else " Items"}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                            color = amberStyle.iconTint,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            item(key = "saved_search", contentType = "search_bar") {
                SearchPillBar(
                    query = uiState.savedSearchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = if (isBangla) {
                        "পিন করা বা সংরক্ষিত পোর্টাল খুঁজুন..."
                    } else {
                        "Search pinned or saved portals..."
                    },
                    testTag = "saved_search_input"
                )
            }

            item(key = "saved_filters", contentType = "filter_chips") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SavedFilterChip(
                        label = if (isBangla) "সবগুলো ($totalAll)" else "All ($totalAll)",
                        selected = uiState.selectedSavedFilter == SavedFilter.ALL,
                        colorKey = "green",
                        onClick = { onSelectSavedFilter(SavedFilter.ALL) }
                    )
                    SavedFilterChip(
                        label = if (isBangla) "সেবা পোর্টাল (${uiState.savedWebsites.size})" else "Portals (${uiState.savedWebsites.size})",
                        selected = uiState.selectedSavedFilter == SavedFilter.PORTALS,
                        colorKey = "blue",
                        onClick = { onSelectSavedFilter(SavedFilter.PORTALS) }
                    )
                    SavedFilterChip(
                        label = if (isBangla) "জেলা (${uiState.savedDistricts.size})" else "Districts (${uiState.savedDistricts.size})",
                        selected = uiState.selectedSavedFilter == SavedFilter.DISTRICTS,
                        colorKey = "teal",
                        onClick = { onSelectSavedFilter(SavedFilter.DISTRICTS) }
                    )
                }
            }

            if (totalAll == 0) {
                item(key = "saved_empty", contentType = "empty_card") {
                    EmptySavedStateCard(
                        isBangla = isBangla,
                        suggestedWebsites = uiState.popularWebsites.take(5),
                        onQuickPin = onTogglePin,
                        onBrowseAll = onBrowseAllServices
                    )
                }
            } else {
                if (pinnedEntries.isNotEmpty() && uiState.selectedSavedFilter == SavedFilter.ALL) {
                    item(key = "pinned_section_title", contentType = "section_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = ext.amberText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isBangla) {
                                        "আমার পিন করা সেবা (${pinnedEntries.size})"
                                    } else {
                                        "My Pinned Services (${pinnedEntries.size})"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    itemsIndexed(
                        items = pinnedEntries,
                        key = { _, e -> "pinned_tab_${e.id}" },
                        contentType = { _, _ -> "pinned_reorder_card" }
                    ) { index, entry ->
                        PinnedReorderListCard(
                            entry = entry,
                            index = index,
                            totalCount = pinnedEntries.size,
                            isBangla = isBangla,
                            onOpen = { onOpenUrl(if (isBangla) entry.titleBn else entry.titleEn, entry.url) },
                            onUnpin = { onTogglePin(entry.id) },
                            onMoveUp = { onMovePinnedItem(entry.id, -1) },
                            onMoveDown = { onMovePinnedItem(entry.id, 1) }
                        )
                    }
                }

                if (savedWebsites.isNotEmpty()) {
                    item(key = "saved_websites_header", contentType = "section_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isBangla) {
                                    "বুকমার্ক করা সেবা (${savedWebsites.size})"
                                } else {
                                    "Bookmarked Services (${savedWebsites.size})"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(shape = RoundedCornerShape(50), color = ext.amberBg) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Security,
                                        contentDescription = null,
                                        tint = ext.amberText,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Official SSL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.amberText
                                    )
                                }
                            }
                        }
                    }

                    items(
                        items = savedWebsites,
                        key = { "saved_site_${it.id}" },
                        contentType = { "saved_website_card" }
                    ) { site ->
                        CompactPortalCard(
                            website = site,
                            isBangla = isBangla,
                            isBookmarked = true,
                            onOpenPortal = {
                                onOpenUrl(if (isBangla) site.titleBn else site.titleEn, site.url)
                            },
                            onToggleBookmark = { onToggleBookmark(site.id) }
                        )
                    }
                }

                if (savedDistricts.isNotEmpty()) {
                    item(key = "saved_districts_header", contentType = "section_header") {
                        Text(
                            text = if (isBangla) {
                                "সংরক্ষিত জেলা পোর্টাল (${savedDistricts.size})"
                            } else {
                                "Saved District Portals (${savedDistricts.size})"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    items(
                        items = savedDistricts,
                        key = { "saved_dist_${it.id}" },
                        contentType = { "saved_district_card" }
                    ) { dist ->
                        SavedDistrictCard(
                            district = dist,
                            isBangla = isBangla,
                            onOpenPortal = {
                                onOpenUrl(
                                    if (isBangla) "${dist.nameBn} জেলা পোর্টাল" else "${dist.nameEn} District Portal",
                                    dist.url
                                )
                            },
                            onRemoveBookmark = { onToggleBookmark(dist.id) }
                        )
                    }
                }

                if (pinnedEntries.isEmpty() && savedWebsites.isEmpty() && savedDistricts.isEmpty()) {
                    item(key = "saved_filter_empty", contentType = "empty_card") {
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
                                    text = if (isBangla) "এই ফিল্টারে কোনো পিন বা সেভ করা লিংক নেই" else "No items match this filter",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            item(key = "saved_bottom_spacer", contentType = "spacer") { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PinnedReorderListCard(
    entry: PinnedServiceEntry,
    index: Int,
    totalCount: Int,
    isBangla: Boolean,
    onOpen: () -> Unit,
    onUnpin: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val style = categoryColorStyle(entry.colorKey)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val cardBgBrush = remember(style.chipBg, ext.isDark, surfaceColor) {
        Brush.verticalGradient(
            colors = listOf(
                style.chipBg.copy(alpha = if (ext.isDark) 0.35f else 0.4f),
                surfaceColor
            )
        )
    }
    val barBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.horizontalGradient(listOf(style.iconGradStart, style.iconGradEnd))
    }
    val title = if (isBangla) entry.titleBn else entry.titleEn
    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(1.dp, style.iconTint.copy(alpha = if (ext.isDark) 0.30f else 0.24f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pinned_tab_card_${entry.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBgBrush)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(barBrush)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OrganizationLogoView(
                    logoUrl = entry.logoUrl,
                    fallbackIcon = categoryIconByKey(entry.iconKey),
                    colorKey = entry.colorKey,
                    contentDescription = title,
                    size = 42.dp,
                    isGovtEntity = isLikelyGovtEntity(entry.url, entry.iconKey),
                    itemId = entry.id,
                    portalUrl = entry.url
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    val sub = if (isBangla) entry.subtitleBn else entry.subtitleEn
                    if (sub.isNotBlank()) {
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = onOpen,
                    shape = RoundedCornerShape(10.dp),
                    color = ext.brandPrimary,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = title,
                            tint = ext.brandOnPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (totalCount > 1) {
                    IconButton(
                        onClick = onMoveUp,
                        enabled = index > 0,
                        modifier = Modifier.testTag("pinned_move_up_${entry.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = "Move Up",
                            tint = if (index > 0) ext.brandPrimary else ext.textMuted.copy(alpha = 0.3f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onMoveDown,
                        enabled = index < totalCount - 1,
                        modifier = Modifier.testTag("pinned_move_down_${entry.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowDownward,
                            contentDescription = "Move Down",
                            tint = if (index < totalCount - 1) ext.brandPrimary else ext.textMuted.copy(alpha = 0.3f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = onUnpin,
                    modifier = Modifier.testTag("pinned_unpin_${entry.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = if (isBangla) "পিন সরান" else "Unpin",
                        tint = ext.amberText
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun SavedFilterChip(
    label: String,
    selected: Boolean,
    colorKey: String = "green",
    onClick: () -> Unit
) {
    val style = categoryColorStyle(colorKey)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) style.iconGradEnd else style.chipBg,
        border = if (selected) null else BorderStroke(1.dp, style.iconTint.copy(alpha = 0.25f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Normal
            ),
            color = if (selected) Color.White else style.iconTint,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun SavedDistrictCard(
    district: DistrictPortal,
    isBangla: Boolean,
    onOpenPortal: () -> Unit,
    onRemoveBookmark: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val style = categoryColorStyle("teal")
    val surfaceColor = MaterialTheme.colorScheme.surface
    val cardBgBrush = remember(style.chipBg, ext.isDark, surfaceColor) {
        Brush.verticalGradient(
            colors = listOf(
                style.chipBg.copy(alpha = if (ext.isDark) 0.35f else 0.4f),
                surfaceColor
            )
        )
    }
    Card(
        onClick = onOpenPortal,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(1.dp, style.iconTint.copy(alpha = if (ext.isDark) 0.28f else 0.22f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBgBrush)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PortalLogoView(
                hasOwnLogo = district.hasOwnLogo,
                logoType = district.logoType,
                siteId = district.id,
                categoryId = "divisions_districts",
                size = 44.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBangla) "${district.nameBn} জেলা পোর্টাল" else "${district.nameEn} District Portal",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isBangla) district.divisionBn else district.divisionEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = district.domainDisplay,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.verifiedText
                )
            }
            IconButton(onClick = onRemoveBookmark) {
                Icon(
                    imageVector = Icons.Rounded.BookmarkRemove,
                    contentDescription = "Remove bookmark",
                    tint = style.iconTint
                )
            }
            Surface(
                onClick = onOpenPortal,
                shape = RoundedCornerShape(12.dp),
                color = style.iconGradEnd,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Open district portal",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmptySavedStateCard(
    isBangla: Boolean,
    suggestedWebsites: List<com.example.model.GovWebsite>,
    onQuickPin: (String) -> Unit,
    onBrowseAll: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val greenStyle = categoryColorStyle("green")
    val surfaceColor = MaterialTheme.colorScheme.surface
    val cardBgBrush = remember(greenStyle.chipBg, ext.isDark, surfaceColor) {
        Brush.verticalGradient(
            colors = listOf(
                greenStyle.chipBg.copy(alpha = if (ext.isDark) 0.35f else 0.45f),
                surfaceColor
            )
        )
    }
    val circleBrush = remember(greenStyle.iconGradStart, greenStyle.iconGradEnd) {
        Brush.linearGradient(colors = listOf(greenStyle.iconGradStart, greenStyle.iconGradEnd))
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(1.dp, greenStyle.iconTint.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("empty_saved_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBgBrush)
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(circleBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (isBangla) "এখনো কোনো সেবা পিন বা সেভ করা হয়নি" else "No Pinned or Saved Portals Yet",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isBangla) {
                    "যেসব সরকারি ওয়েবসাইট নিয়মিত ব্যবহার করেন সেগুলোতে ⭐ পিন আইকনে ট্যাপ করে এখানে দ্রুত খুঁজে পান।"
                } else {
                    "Tap the ⭐ Pin icon on any portal to keep it handy on Home and here."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            if (suggestedWebsites.isNotEmpty()) {
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = if (isBangla) "দ্রুত পিন করুন:" else "Quick Pin Popular Portals:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                    color = ext.brandPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestedWebsites.forEach { site ->
                        Surface(
                            onClick = { onQuickPin(site.id) },
                            shape = RoundedCornerShape(50),
                            color = ext.softMintBg,
                            border = BorderStroke(1.dp, ext.cardBorder),
                            modifier = Modifier.testTag("quick_save_${site.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = ext.softMintText,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isBangla) site.titleBn else site.titleEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ext.softMintText
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Surface(
                onClick = onBrowseAll,
                shape = RoundedCornerShape(50),
                color = ext.brandPrimary,
                modifier = Modifier.testTag("empty_saved_browse_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = ext.brandOnPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isBangla) "সব পোর্টাল দেখুন" else "Explore All Portals",
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.brandOnPrimary
                    )
                }
            }
        }
    }
}
