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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.LocalPhone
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CitizenServiceCategory
import com.example.model.CitizenServiceItem
import com.example.ui.GovBdUiState
import com.example.ui.components.OrganizationLogoView
import com.example.ui.components.SearchPillBar
import com.example.ui.components.categoryColorStyle
import com.example.ui.theme.LocalGovBdColors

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

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 600.dp) 2 else 1

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("citizen_services_list"),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "citizen_hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF004F39), Color(0xFF006A4E), Color(0xFF0A8564))
                            ),
                            shape = RoundedCornerShape(22.dp)
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBangla) "নাগরিক সেবা ও সিটি কর্পোরেশন" else "Citizen Services & City Corps",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = if (isBangla) {
                                        "জরুরি সকল সরকারি সেবা ও ১২টি সিটি কর্পোরেশনের সরাসরি পোর্টাল (${totalServices}টি সেবা)"
                                    } else {
                                        "Essential public portals & all 12 City Corporations ($totalServices services)"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                        }
                    }
                }
            }

            item(key = "citizen_search") {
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

            item(key = "citizen_filters") {
                LazyRow(
                    modifier = Modifier.testTag("citizen_filters_row"),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "filter_all") {
                        val selected = uiState.selectedCitizenCategoryId == GovBdUiState.CATEGORY_ALL
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(GovBdUiState.CATEGORY_ALL) },
                            label = {
                                Text(if (isBangla) "সব সেবা (${uiState.allCitizenServices.size})" else "All (${uiState.allCitizenServices.size})")
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ext.brandPrimary,
                                selectedLabelColor = ext.brandOnPrimary
                            ),
                            modifier = Modifier.testTag("citizen_filter_all")
                        )
                    }
                    item(key = "filter_urgent") {
                        val selected = uiState.selectedCitizenCategoryId == GovBdUiState.CATEGORY_CITIZEN_URGENT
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
                            label = { Text(if (isBangla) "অতি জরুরি সেবা" else "Urgent Services") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFB3261E),
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            ),
                            modifier = Modifier.testTag("citizen_filter_urgent")
                        )
                    }
                    items(uiState.citizenServiceCategories, key = { "chip_${it.id}" }) { cat ->
                        val selected = uiState.selectedCitizenCategoryId == cat.id
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(cat.id) },
                            label = {
                                Text(
                                    text = if (isBangla) cat.categoryBn else cat.categoryEn,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ext.brandPrimary,
                                selectedLabelColor = ext.brandOnPrimary
                            ),
                            modifier = Modifier.testTag("citizen_filter_${cat.id}")
                        )
                    }
                }
            }

            if (filteredCategories.isEmpty()) {
                item(key = "citizen_empty") {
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
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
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
                filteredCategories.forEach { category ->
                    item(key = "header_${category.id}") {
                        CitizenCategoryHeader(category = category, isBangla = isBangla)
                    }
                    val chunkedServices = category.services.chunked(columns)
                    items(chunkedServices, key = { row -> "row_${category.id}_${row.first().id}" }) { rowItems ->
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
                                    isBangla = isBangla,
                                    isUrgentCategory = category.urgent,
                                    isCityCorpCategory = category.id == "city_corporations",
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
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    val isCityCorp = category.id == "city_corporations"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = when {
                    category.urgent -> Color(0xFFFDECEC)
                    isCityCorp -> ext.amberBg
                    else -> ext.softMintBg
                }
            ) {
                Icon(
                    imageVector = when {
                        category.urgent -> Icons.Rounded.Bolt
                        isCityCorp -> Icons.Rounded.LocationCity
                        else -> Icons.Rounded.Public
                    },
                    contentDescription = null,
                    tint = when {
                        category.urgent -> Color(0xFFC62828)
                        isCityCorp -> ext.amberText
                        else -> ext.brandPrimary
                    },
                    modifier = Modifier
                        .padding(6.dp)
                        .size(18.dp)
                )
            }
            Text(
                text = if (isBangla) category.categoryBn else category.categoryEn,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Surface(
            shape = RoundedCornerShape(50),
            color = if (category.urgent) Color(0xFFFDECEC) else ext.softMintBg
        ) {
            Text(
                text = if (isBangla) {
                    if (category.urgent) "জরুরি • ${category.services.size}টি" else "${category.services.size}টি"
                } else {
                    if (category.urgent) "Urgent • ${category.services.size}" else "${category.services.size}"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (category.urgent) Color(0xFFC62828) else ext.brandPrimary,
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
    isBangla: Boolean,
    isUrgentCategory: Boolean,
    isCityCorpCategory: Boolean,
    isPinned: Boolean = false,
    onTogglePin: () -> Unit = {},
    onOpenUrl: (title: String, url: String) -> Unit,
    onDialNumber: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    val style = categoryColorStyle(
        when {
            isUrgentCategory -> "red"
            isCityCorpCategory -> "amber"
            else -> "green"
        }
    )
    val title = if (isBangla) service.nameBn else service.nameEn
    val department = if (isBangla) service.departmentBn else service.departmentEn
    val buttonLabel = if (isBangla) {
        service.buttonLabelBn.ifBlank { "অফিসিয়াল সেবা দেখুন" }
    } else {
        service.buttonLabelEn.ifBlank { "Open Official Portal" }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(
            if (isPinned) 1.5.dp else 1.dp,
            if (isPinned) ext.amberText.copy(alpha = 0.65f) else style.cardBorder
        ),
        shadowElevation = 1.dp,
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
                .background(Brush.linearGradient(colors = listOf(style.cardBgStart, style.cardBgEnd)))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val colorKey = when {
                isUrgentCategory -> "red"
                isCityCorpCategory -> "amber"
                else -> "green"
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OrganizationLogoView(
                    logoUrl = "",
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
                            fontWeight = FontWeight.Bold,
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
                    color = if (isPinned) ext.amberBg else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    border = BorderStroke(
                        1.dp,
                        if (isPinned) ext.amberText.copy(alpha = 0.45f) else style.cardBorder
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
                            tint = if (isPinned) ext.amberText else ext.textMuted,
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
                    color = ext.softMintBg
                ) {
                    Text(
                        text = if (isBangla) "অফিসিয়াল ওয়েবসাইট" else "Official Website",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = ext.verifiedText,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = service.domainDisplay,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.textMuted,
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
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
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
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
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
