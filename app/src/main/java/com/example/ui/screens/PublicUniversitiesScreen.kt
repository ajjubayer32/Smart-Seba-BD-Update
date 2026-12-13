package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GovDirectoryRepository
import com.example.model.PublicUniversityCategoryGroup
import com.example.model.PublicUniversityDirectoryData
import com.example.model.PublicUniversityItem
import com.example.ui.components.OrganizationLogoView
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.formatStatCount
import com.example.ui.theme.LocalGovBdColors

@Immutable
private data class UniversityCategoryVisual(
    val colorKey: String,
    val icon: ImageVector,
    val chipShortBn: String,
    val chipShortEn: String
)

@Immutable
data class PublicUniversityDirectoryMemo(
    val visibleCategories: List<PublicUniversityCategoryGroup>
)

@Composable
fun rememberPublicUniversityDirectoryMemo(
    universityDirectory: PublicUniversityDirectoryData?,
    query: String,
    selectedCategoryKey: String,
    enableTypoTolerantSearch: Boolean
): PublicUniversityDirectoryMemo {
    val visibleCategories = remember(universityDirectory, query, selectedCategoryKey, enableTypoTolerantSearch) {
        universityDirectory?.categories?.mapNotNull { cat ->
            if (selectedCategoryKey != "all" && cat.categoryId != selectedCategoryKey) {
                return@mapNotNull null
            }
            val filteredItems = if (query.isBlank()) {
                cat.items
            } else {
                cat.items.filter { item ->
                    GovDirectoryRepository.matchesPublicUniversitySearch(
                        item = item,
                        rawQuery = query,
                        enableTypoTolerance = enableTypoTolerantSearch
                    )
                }
            }
            if (filteredItems.isEmpty()) null else cat.copy(items = filteredItems)
        }.orEmpty()
    }
    return remember(visibleCategories) {
        PublicUniversityDirectoryMemo(visibleCategories = visibleCategories)
    }
}

private fun universityCategoryVisual(categoryId: String): UniversityCategoryVisual = when (categoryId) {
    "general_university" -> UniversityCategoryVisual(
        colorKey = "blue",
        icon = Icons.Rounded.AccountBalance,
        chipShortBn = "সাধারণ",
        chipShortEn = "General"
    )
    "science_and_technology" -> UniversityCategoryVisual(
        colorKey = "purple",
        icon = Icons.Rounded.Biotech,
        chipShortBn = "বিজ্ঞান ও প্রযুক্তি",
        chipShortEn = "Science & Tech"
    )
    "engineering_and_technology" -> UniversityCategoryVisual(
        colorKey = "indigo",
        icon = Icons.Rounded.Engineering,
        chipShortBn = "প্রকৌশল ও প্রযুক্তি",
        chipShortEn = "Engineering"
    )
    "agricultural_and_veterinary" -> UniversityCategoryVisual(
        colorKey = "green",
        icon = Icons.Rounded.Spa,
        chipShortBn = "কৃষি ও ভেটেরিনারি",
        chipShortEn = "Agri & Vet"
    )
    "medical_university" -> UniversityCategoryVisual(
        colorKey = "pink",
        icon = Icons.Rounded.LocalHospital,
        chipShortBn = "মেডিকেল",
        chipShortEn = "Medical"
    )
    "specialized_university" -> UniversityCategoryVisual(
        colorKey = "teal",
        icon = Icons.Rounded.School,
        chipShortBn = "বিশেষায়িত",
        chipShortEn = "Specialized"
    )
    else -> UniversityCategoryVisual(
        colorKey = "blue",
        icon = Icons.Rounded.School,
        chipShortBn = "বিশ্ববিদ্যালয়",
        chipShortEn = "University"
    )
}

fun LazyListScope.renderPublicUniversitiesDirectory(
    universityDirectory: PublicUniversityDirectoryData?,
    precomputedMemo: PublicUniversityDirectoryMemo? = null,
    query: String,
    selectedCategoryKey: String,
    onSelectCategoryKey: (String) -> Unit,
    enableTypoTolerantSearch: Boolean,
    isBangla: Boolean,
    pinnedSet: Set<String>,
    onTogglePin: (String) -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit
) {
    if (universityDirectory == null) {
        item(key = "pub_univ_loading", contentType = "pub_univ_loading") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, LocalGovBdColors.current.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isBangla) "পাবলিক বিশ্ববিদ্যালয়ের তথ্য লোড হচ্ছে..." else "Loading Public Universities...",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        return
    }

    item(key = "pub_univ_overview_banner", contentType = "pub_univ_overview_banner") {
        PublicUniversitiesOverviewBanner(
            directory = universityDirectory,
            isBangla = isBangla
        )
    }

    item(key = "pub_univ_category_filter_row", contentType = "pub_univ_category_filter_row") {
        PublicUniversityCategoryFilterRow(
            directory = universityDirectory,
            selectedCategoryKey = selectedCategoryKey,
            onSelectCategoryKey = onSelectCategoryKey,
            isBangla = isBangla
        )
    }

    val visibleCategories = precomputedMemo?.visibleCategories
        ?: universityDirectory.categories.mapNotNull { cat ->
            if (selectedCategoryKey != "all" && cat.categoryId != selectedCategoryKey) {
                return@mapNotNull null
            }
            val filteredItems = if (query.isBlank()) {
                cat.items
            } else {
                cat.items.filter { item ->
                    GovDirectoryRepository.matchesPublicUniversitySearch(
                        item = item,
                        rawQuery = query,
                        enableTypoTolerance = enableTypoTolerantSearch
                    )
                }
            }
            if (filteredItems.isEmpty()) null else cat.copy(items = filteredItems)
        }

    if (visibleCategories.isEmpty()) {
        item(key = "pub_univ_empty_state", contentType = "pub_univ_empty_state") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, LocalGovBdColors.current.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pub_univ_empty_filter")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isBangla) {
                            "এই ক্যাটাগরি বা অনুসন্ধানে কোনো পাবলিক বিশ্ববিদ্যালয় পাওয়া যায়নি"
                        } else {
                            "No matching public university found"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        return
    }

    visibleCategories.forEach { categoryGroup ->
        val visual = universityCategoryVisual(categoryGroup.categoryId)
        item(key = "pub_univ_grp_hdr_${categoryGroup.categoryId}", contentType = "pub_univ_section_header") {
            PublicUniversityCategoryHeaderCard(
                group = categoryGroup,
                visual = visual,
                isBangla = isBangla
            )
        }
        itemsIndexed(
            items = categoryGroup.items,
            key = { _, it -> "pub_univ_${it.id}" },
            contentType = { _, _ -> "public_university_card" }
        ) { index, univ ->
            PublicUniversityCard(
                serialNumber = index + 1,
                item = univ,
                colorKey = visual.colorKey,
                isBangla = isBangla,
                isPinned = univ.id in pinnedSet,
                onTogglePin = { onTogglePin(univ.id) },
                onOpenPortal = {
                    onOpenUrl(if (isBangla) univ.nameBn else univ.nameEn, univ.website)
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PublicUniversitiesOverviewBanner(
    directory: PublicUniversityDirectoryData,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    val bannerBrush = remember(ext.isDark) {
        val gradientColors = if (ext.isDark) {
            listOf(Color(0xFF0A3229), Color(0xFF0E4B3D), Color(0xFF135E4B))
        } else {
            listOf(Color(0xFF005A43), Color(0xFF007A5B), Color(0xFF0F9B76))
        }
        Brush.linearGradient(colors = gradientColors)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.2.dp, Color(0xFF2FA887).copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pub_univ_overview_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(bannerBrush)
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
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isBangla) {
                                "বাংলাদেশের পাবলিক বিশ্ববিদ্যালয়সমূহ"
                            } else {
                                "Public Universities of Bangladesh"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Normal,
                                fontSize = 16.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = if (isBangla) {
                                "${formatStatCount(directory.categories.size, true)}টি ক্যাটাগরিতে মোট ${formatStatCount(directory.totalCount, true)}টি সরকারি বিশ্ববিদ্যালয় ও অফিসিয়াল ওয়েবসাইট"
                            } else {
                                "${directory.totalCount} Public Universities organized across ${directory.categories.size} categories"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.90f),
                            textAlign = TextAlign.Justify
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    directory.categories.forEach { cat ->
                        val visual = universityCategoryVisual(cat.categoryId)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.30f))
                        ) {
                            Text(
                                text = if (isBangla) {
                                    "${visual.chipShortBn} (${formatStatCount(cat.count, true)})"
                                } else {
                                    "${visual.chipShortEn} (${cat.count})"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 10.5.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PublicUniversityCategoryFilterRow(
    directory: PublicUniversityDirectoryData,
    selectedCategoryKey: String,
    onSelectCategoryKey: (String) -> Unit,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("pub_univ_category_filter_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val allSelected = selectedCategoryKey == "all"
        Surface(
            onClick = { onSelectCategoryKey("all") },
            shape = RoundedCornerShape(50),
            color = if (allSelected) ext.brandPrimary else MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, if (allSelected) ext.brandPrimary else ext.cardBorder),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("pub_univ_filter_all")
        ) {
            Text(
                text = if (isBangla) {
                    "সব ক্যাটাগরি (${formatStatCount(directory.totalCount, true)})"
                } else {
                    "All (${directory.totalCount})"
                },
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                color = if (allSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            )
        }

        directory.categories.forEach { cat ->
            val selected = selectedCategoryKey == cat.categoryId
            val style = categoryColorStyle(universityCategoryVisual(cat.categoryId).colorKey)
            Surface(
                onClick = { onSelectCategoryKey(cat.categoryId) },
                shape = RoundedCornerShape(50),
                color = if (selected) style.iconTint else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (selected) style.iconTint else style.iconTint.copy(alpha = 0.28f)
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("pub_univ_filter_${cat.categoryId}")
            ) {
                Text(
                    text = if (isBangla) {
                        "${cat.categoryBn} (${formatStatCount(cat.count, true)})"
                    } else {
                        "${cat.categoryEn} (${cat.count})"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun PublicUniversityCategoryHeaderCard(
    group: PublicUniversityCategoryGroup,
    visual: UniversityCategoryVisual,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    val style = categoryColorStyle(visual.colorKey)
    val iconBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.linearGradient(colors = listOf(style.iconGradStart, style.iconGradEnd))
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (ext.isDark) style.chipBg else style.circleBg.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, style.iconTint.copy(alpha = 0.26f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .testTag("pub_univ_section_${group.categoryId}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBangla) group.categoryBn else group.categoryEn,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isBangla) group.categoryEn else group.categoryBn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.8.dp, style.iconTint.copy(alpha = 0.30f))
            ) {
                Text(
                    text = if (isBangla) "${formatStatCount(group.items.size, true)}টি" else "${group.items.size}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                    color = style.iconTint,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun PublicUniversityCard(
    serialNumber: Int,
    item: PublicUniversityItem,
    colorKey: String,
    isBangla: Boolean,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onOpenPortal: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    val style = categoryColorStyle(colorKey)
    val title = if (isBangla) item.nameBn else item.nameEn
    val subtitle = if (isBangla) item.nameEn else item.nameBn

    val borderTint = if (isPinned) {
        ext.amberText.copy(alpha = 0.65f)
    } else {
        style.iconTint.copy(alpha = if (ext.isDark) 0.28f else 0.18f)
    }
    val surfaceColor = MaterialTheme.colorScheme.surface
    val cardWash = if (ext.isDark) style.chipBg.copy(alpha = 0.50f) else style.chipBg.copy(alpha = 0.55f)
    val cardBgBrush = remember(cardWash, surfaceColor) {
        Brush.verticalGradient(colors = listOf(cardWash, surfaceColor))
    }
    val topBarBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.horizontalGradient(colors = listOf(style.iconGradStart, style.iconGradEnd))
    }

    Surface(
        shape = RoundedCornerShape(15.dp),
        color = surfaceColor,
        border = BorderStroke(if (isPinned) 1.5.dp else 1.dp, borderTint),
        shadowElevation = if (ext.isDark) 0.dp else 1.5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .combinedClickable(
                onClick = onOpenPortal,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePin()
                }
            )
            .testTag("pub_univ_card_${item.id}")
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
                    .background(topBarBrush)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    OrganizationLogoView(
                        logoUrl = "",
                        fallbackIcon = Icons.Rounded.School,
                        colorKey = colorKey,
                        contentDescription = title,
                        size = 44.dp,
                        isGovtEntity = false,
                        itemId = item.id,
                        portalUrl = item.website
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (subtitle.isNotBlank() && subtitle != title) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onTogglePin,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("pub_univ_pin_${item.id}")
                    ) {
                        Icon(
                            imageVector = if (isPinned) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                            contentDescription = if (isBangla) "পিন করুন" else "Pin university",
                            tint = if (isPinned) ext.amberText else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = style.circleBg,
                        modifier = Modifier.testTag("pub_univ_serial_${item.id}")
                    ) {
                        Text(
                            text = "#${formatStatCount(serialNumber, isBangla)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Normal,
                                fontSize = 10.5.sp
                            ),
                            color = style.iconTint,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }

                    if (item.shortName.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = style.circleBg
                        ) {
                            Text(
                                text = item.shortName,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 10.5.sp
                                ),
                                color = style.iconTint,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }

                    if (item.location.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = style.iconTint,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = item.location,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 10.5.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ext.softMintBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = ext.verifiedText,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = item.domainDisplay,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 10.sp
                                ),
                                color = ext.verifiedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onOpenPortal,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = style.iconTint,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pub_univ_open_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBangla) "পোর্টাল ভিজিট করুন" else "Visit Portal",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal)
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
    }
}
