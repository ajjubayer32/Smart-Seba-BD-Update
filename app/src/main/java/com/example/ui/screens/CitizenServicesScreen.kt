package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalPhone
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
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
import com.example.model.CitizenServiceCategory
import com.example.model.CitizenServiceItem
import com.example.ui.GovBdUiState
import com.example.ui.components.OrganizationLogoView
import com.example.ui.components.SearchPillBar
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.formatStatCount
import com.example.ui.theme.LocalGovBdColors

private val CITIZEN_PALETTE_KEYS = listOf("green", "blue", "teal", "indigo", "purple", "cyan", "amber")

private fun citizenCategoryColorKey(category: CitizenServiceCategory, index: Int): String = when {
    category.urgent -> "red"
    category.id == "city_corporations" -> "amber"
    else -> CITIZEN_PALETTE_KEYS[index % CITIZEN_PALETTE_KEYS.size]
}

@Composable
fun CitizenServicesScreen(
    uiState: GovBdUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit,
    onDialNumber: (String) -> Unit,
    onTogglePin: (id: String, title: String?) -> Unit = { _, _ -> },
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val isBangla = uiState.isBangla
    val filteredCategories = uiState.filteredCitizenCategories
    val totalServices = uiState.allCitizenServices.size
    val pinnedSet = uiState.pinnedIdsSet

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        val columns = if (maxWidth >= 600.dp) 2 else 1
        val sectionedCategories = remember(filteredCategories, uiState.citizenServiceCategories, columns) {
            filteredCategories.mapIndexed { catIndex, category ->
                val globalCatIdx = uiState.citizenServiceCategories.indexOfFirst { it.id == category.id }
                    .takeIf { it >= 0 } ?: catIndex
                val colorKey = citizenCategoryColorKey(category, globalCatIdx)
                Triple(category, colorKey, category.services.chunked(columns))
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .testTag("citizen_services_list"),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "citizen_hero", contentType = "citizen_hero") {
                val heroBrush = remember(ext.isDark) {
                    Brush.linearGradient(
                        colors = if (ext.isDark) {
                            listOf(Color(0xFF0A2A4A), Color(0xFF0A4738), Color(0xFF0E5E4B))
                        } else {
                            listOf(Color(0xFF0A3A84), Color(0xFF006A4E), Color(0xFF0C8A68))
                        }
                    )
                }
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(brush = heroBrush)
                            .drawBehind {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.08f),
                                    radius = size.height * 0.65f,
                                    center = Offset(size.width * 0.92f, size.height * 0.15f)
                                )
                                drawCircle(
                                    color = Color(0xFFFFD54F).copy(alpha = 0.10f),
                                    radius = size.height * 0.35f,
                                    center = Offset(size.width * 0.78f, size.height * 0.88f)
                                )
                            }
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                    modifier = Modifier.size(46.dp)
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
                                        text = if (isBangla) "নাগরিক সেবা ও সিটি কর্পোরেশন" else "Citizen Services & City Corps",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 16.5.sp
                                        ),
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (isBangla) {
                                            "জরুরি সকল সরকারি সেবা ও ১২টি সিটি কর্পোরেশনের সরাসরি পোর্টাল"
                                        } else {
                                            "Essential public portals & all 12 City Corporations"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.88f),
                                        textAlign = TextAlign.Justify
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ext.yellowAccent
                                ) {
                                    Text(
                                        text = if (isBangla) {
                                            "${formatStatCount(totalServices, true)}টি নাগরিক সেবা"
                                        } else {
                                            "$totalServices Citizen Services"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                        color = Color(0xFF0A2458),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.16f),
                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.30f))
                                ) {
                                    Text(
                                        text = if (isBangla) {
                                            "${formatStatCount(uiState.citizenServiceCategories.size, true)}টি বিভাগ"
                                        } else {
                                            "${uiState.citizenServiceCategories.size} Categories"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "citizen_search", contentType = "search_bar") {
                SearchPillBar(
                    query = uiState.citizenSearchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = if (isBangla) {
                        "নাগরিক সেবা খুঁজুন (যেমন: এনআইডি, পাসপোর্ট, সিটি কর্পোরেশন)..."
                    } else {
                        "Search citizen services (NID, Passport, City Corp)..."
                    },
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .testTag("citizen_search_bar"),
                    trailingIcon = if (uiState.citizenSearchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = if (isBangla) "সার্চ মুছুন" else "Clear search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else null
                )
            }

            item(key = "citizen_filters", contentType = "filter_row") {
                LazyRow(
                    modifier = Modifier.testTag("citizen_filters_row"),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "filter_all", contentType = "citizen_filter_chip") {
                        val selected = uiState.selectedCitizenCategoryId == GovBdUiState.CATEGORY_ALL
                        val greenStyle = categoryColorStyle("green")
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(GovBdUiState.CATEGORY_ALL) },
                            label = {
                                Text(
                                    text = if (isBangla) {
                                        "সব সেবা (${formatStatCount(uiState.allCitizenServices.size, true)})"
                                    } else {
                                        "All (${uiState.allCitizenServices.size})"
                                    },
                                    fontWeight = FontWeight.Normal
                                )
                            },
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = greenStyle.iconTint.copy(alpha = 0.25f)
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = greenStyle.chipBg,
                                labelColor = greenStyle.iconTint,
                                selectedContainerColor = greenStyle.iconGradEnd,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("citizen_filter_all")
                        )
                    }
                    item(key = "filter_urgent", contentType = "citizen_filter_chip") {
                        val selected = uiState.selectedCitizenCategoryId == GovBdUiState.CATEGORY_CITIZEN_URGENT
                        val redStyle = categoryColorStyle("red")
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(GovBdUiState.CATEGORY_CITIZEN_URGENT) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = if (isBangla) "অতি জরুরি সেবা" else "Urgent Services",
                                    fontWeight = FontWeight.Normal
                                )
                            },
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = redStyle.iconTint.copy(alpha = 0.30f)
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = redStyle.chipBg,
                                labelColor = redStyle.iconTint,
                                iconColor = redStyle.iconTint,
                                selectedContainerColor = redStyle.iconGradEnd,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            ),
                            modifier = Modifier.testTag("citizen_filter_urgent")
                        )
                    }
                    itemsIndexed(
                        items = uiState.citizenServiceCategories,
                        key = { _, cat -> "chip_${cat.id}" },
                        contentType = { _, _ -> "citizen_filter_chip" }
                    ) { index, cat ->
                        val selected = uiState.selectedCitizenCategoryId == cat.id
                        val chipStyle = categoryColorStyle(citizenCategoryColorKey(cat, index))
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(cat.id) },
                            label = {
                                Text(
                                    text = if (isBangla) cat.categoryBn else cat.categoryEn,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = FontWeight.Normal
                                )
                            },
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = chipStyle.iconTint.copy(alpha = 0.24f)
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = chipStyle.chipBg,
                                labelColor = MaterialTheme.colorScheme.onSurface,
                                selectedContainerColor = chipStyle.iconGradEnd,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("citizen_filter_${cat.id}")
                        )
                    }
                }
            }

            if (sectionedCategories.isEmpty()) {
                item(key = "citizen_empty", contentType = "citizen_empty") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isBangla) "কোনো নাগরিক সেবা পাওয়া যায়নি" else "No matching citizen services found",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal)
                            )
                            OutlinedButton(onClick = {
                                onSearchQueryChange("")
                                onSelectCategory(GovBdUiState.CATEGORY_ALL)
                            }) {
                                Text(if (isBangla) "সব সেবা দেখুন" else "Show all services")
                            }
                        }
                    }
                }
            } else {
                sectionedCategories.forEach { (category, colorKey, chunkedServices) ->
                    item(key = "header_${category.id}", contentType = "citizen_category_header") {
                        CitizenCategoryHeader(
                            category = category,
                            colorKey = colorKey,
                            isBangla = isBangla
                        )
                    }
                    items(
                        items = chunkedServices,
                        key = { row -> "row_${category.id}_${row.first().id}" },
                        contentType = { "citizen_service_row" }
                    ) { rowItems ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { service ->
                                val svcTitle = if (isBangla) service.nameBn else service.nameEn
                                CitizenServiceCard(
                                    service = service,
                                    colorKey = colorKey,
                                    isBangla = isBangla,
                                    isPinned = service.id in pinnedSet,
                                    onTogglePin = { onTogglePin(service.id, svcTitle) },
                                    onOpenUrl = onOpenUrl,
                                    onDialNumber = onDialNumber,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowItems.size == 1 && columns == 2) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CitizenCategoryHeader(
    category: CitizenServiceCategory,
    colorKey: String,
    isBangla: Boolean
) {
    val style = categoryColorStyle(colorKey)
    val isCityCorp = category.id == "city_corporations"
    val iconBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.linearGradient(colors = listOf(style.iconGradStart, style.iconGradEnd))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        category.urgent -> Icons.Rounded.Bolt
                        isCityCorp -> Icons.Rounded.LocationCity
                        else -> Icons.Rounded.Public
                    },
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = if (isBangla) category.categoryBn else category.categoryEn,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Normal,
                    fontSize = 15.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(50),
            color = style.circleBg,
            border = BorderStroke(1.dp, style.iconTint.copy(alpha = 0.24f))
        ) {
            Text(
                text = if (isBangla) {
                    val countBn = formatStatCount(category.services.size, true)
                    if (category.urgent) "জরুরি • ${countBn}টি" else "${countBn}টি"
                } else {
                    if (category.urgent) "Urgent • ${category.services.size}" else "${category.services.size}"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                color = style.iconTint,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun CitizenServiceCard(
    service: CitizenServiceItem,
    colorKey: String,
    isBangla: Boolean,
    isPinned: Boolean = false,
    onTogglePin: () -> Unit = {},
    onOpenUrl: (title: String, url: String) -> Unit,
    onDialNumber: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    val style = categoryColorStyle(colorKey)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val cardWash = if (ext.isDark) style.chipBg.copy(alpha = 0.55f) else style.chipBg
    val cardBgBrush = remember(cardWash, surfaceColor) {
        Brush.verticalGradient(colors = listOf(cardWash, surfaceColor))
    }
    val topBarBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.horizontalGradient(colors = listOf(style.iconGradStart, style.iconGradEnd))
    }

    val title = if (isBangla) service.nameBn else service.nameEn
    val department = if (isBangla) service.departmentBn else service.departmentEn
    val buttonLabel = if (isBangla) {
        service.buttonLabelBn.ifBlank { "সেবায় যান" }
    } else {
        service.buttonLabelEn.ifBlank { "Go to Service" }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = surfaceColor,
        border = BorderStroke(
            if (isPinned) 1.5.dp else 1.dp,
            if (isPinned) ext.amberText.copy(alpha = 0.65f) else style.iconTint.copy(alpha = if (ext.isDark) 0.30f else 0.22f)
        ),
        shadowElevation = if (ext.isDark) 0.dp else 1.5.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                onClick = { onOpenUrl(title, service.url) },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePin()
                }
            )
            .testTag("citizen_service_card_${service.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBgBrush)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(topBarBrush)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OrganizationLogoView(
                        logoUrl = service.logoUrl,
                        fallbackIcon = Icons.Rounded.Public,
                        colorKey = colorKey,
                        contentDescription = title,
                        size = 44.dp,
                        isGovtEntity = true,
                        itemId = service.id,
                        portalUrl = service.url
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Normal,
                                fontSize = 14.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (department.isNotBlank()) {
                            Text(
                                text = department,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        onClick = onTogglePin,
                        shape = RoundedCornerShape(10.dp),
                        color = if (isPinned) ext.amberBg else style.circleBg,
                        border = BorderStroke(
                            1.dp,
                            if (isPinned) ext.amberText.copy(alpha = 0.45f) else style.iconTint.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("pin_btn_${service.id}")
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPinned) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                contentDescription = if (isPinned) "Unpin" else "Pin",
                                tint = if (isPinned) ext.amberText else style.iconTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = style.circleBg
                    ) {
                        Text(
                            text = if (isBangla) "অফিসিয়াল ওয়েবসাইট" else "Official Website",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            color = style.iconTint,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = service.domainDisplay,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.verifiedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (service.hotline.isNotBlank()) {
                        OutlinedButton(
                            onClick = { onDialNumber(service.hotline) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, style.iconTint.copy(alpha = 0.35f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = style.circleBg,
                                contentColor = style.iconTint
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalPhone,
                                contentDescription = if (isBangla) "হটলাইন কল" else "Call Hotline",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = service.hotline,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Button(
                        onClick = { onOpenUrl(title, service.url) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = style.iconGradEnd,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = buttonLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

