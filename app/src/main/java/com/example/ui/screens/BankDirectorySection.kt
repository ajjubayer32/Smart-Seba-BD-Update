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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.LocalPhone
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HomeOrgItem
import com.example.ui.components.OrganizationLogoView
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.formatStatCount
import com.example.ui.components.isLikelyGovtEntity
import com.example.ui.theme.LocalGovBdColors

@Immutable
data class BankCategoryGroupSpec(
    val key: String,
    val chipBn: String,
    val chipEn: String,
    val titleBn: String,
    val titleEn: String,
    val subtitleBn: String,
    val subtitleEn: String,
    val colorKey: String
)

@Immutable
data class BankDirectoryMemo(
    val categoryCounts: Map<String, Int>,
    val visibleBanks: List<HomeOrgItem>,
    val grouped: List<Pair<BankCategoryGroupSpec, List<HomeOrgItem>>>,
    val uncategorized: List<HomeOrgItem>
)

@Composable
fun rememberBankDirectoryMemo(
    allBanks: List<HomeOrgItem>,
    filteredBanks: List<HomeOrgItem>,
    selectedCategoryKey: String
): BankDirectoryMemo {
    val categoryCounts = remember(allBanks) {
        allBanks.groupingBy { it.bankCategory }.eachCount()
    }
    val visibleBanks = remember(filteredBanks, selectedCategoryKey) {
        if (selectedCategoryKey == "all") {
            filteredBanks
        } else {
            filteredBanks.filter { it.bankCategory == selectedCategoryKey }
        }
    }
    val (grouped, uncategorized) = remember(visibleBanks, selectedCategoryKey) {
        if (selectedCategoryKey != "all" || visibleBanks.isEmpty()) {
            emptyList<Pair<BankCategoryGroupSpec, List<HomeOrgItem>>>() to emptyList()
        } else {
            val g = BANK_CATEGORY_GROUPS.mapNotNull { spec ->
                val groupItems = visibleBanks.filter { it.bankCategory == spec.key }
                if (groupItems.isEmpty()) null else spec to groupItems
            }
            val uncat = visibleBanks.filter { b -> BANK_CATEGORY_GROUPS.none { it.key == b.bankCategory } }
            g to uncat
        }
    }
    return remember(categoryCounts, visibleBanks, grouped, uncategorized) {
        BankDirectoryMemo(
            categoryCounts = categoryCounts,
            visibleBanks = visibleBanks,
            grouped = grouped,
            uncategorized = uncategorized
        )
    }
}

val BANK_CATEGORY_GROUPS: List<BankCategoryGroupSpec> = listOf(
    BankCategoryGroupSpec(
        key = "central",
        chipBn = "কেন্দ্রীয় ব্যাংক",
        chipEn = "Central Bank",
        titleBn = "বাংলাদেশের কেন্দ্রীয় ব্যাংক (Central Bank)",
        titleEn = "Central Bank of Bangladesh",
        subtitleBn = "মুদ্রানীতি, বৈদেশিক মুদ্রা ও ব্যাংকিং খাত নিয়ন্ত্রক",
        subtitleEn = "Monetary policy & banking regulator",
        colorKey = "teal"
    ),
    BankCategoryGroupSpec(
        key = "state_commercial",
        chipBn = "রাষ্ট্রায়ত্ত বাণিজ্যিক",
        chipEn = "State Commercial",
        titleBn = "রাষ্ট্রায়ত্ত বাণিজ্যিক ব্যাংক (State Owned Commercial)",
        titleEn = "State Owned Commercial Banks",
        subtitleBn = "সরকারি মালিকানাধীন তফসিলি বাণিজ্যিক ব্যাংকসমূহ",
        subtitleEn = "Government-owned scheduled commercial banks",
        colorKey = "blue"
    ),
    BankCategoryGroupSpec(
        key = "state_specialized",
        chipBn = "বিশেষায়িত ব্যাংক",
        chipEn = "Specialized",
        titleBn = "রাষ্ট্রায়ত্ত ও বিশেষায়িত ব্যাংক (Specialized)",
        titleEn = "State & Non-Scheduled Specialized Banks",
        subtitleBn = "কৃষি, প্রবাসী, কর্মসংস্থান ও অতফসিলি বিশেষায়িত ব্যাংক",
        subtitleEn = "Scheduled & non-scheduled specialized banks",
        colorKey = "indigo"
    ),
    BankCategoryGroupSpec(
        key = "private_conventional",
        chipBn = "বেসরকারি সাধারণ",
        chipEn = "Private Conventional",
        titleBn = "বেসরকারি বাণিজ্যিক ব্যাংক (Private Conventional)",
        titleEn = "Private Commercial Banks (Conventional)",
        subtitleBn = "দেশের সাধারণ বেসরকারি তফসিলি বাণিজ্যিক ব্যাংকসমূহ",
        subtitleEn = "Conventional private scheduled commercial banks",
        colorKey = "cyan"
    ),
    BankCategoryGroupSpec(
        key = "private_islamic",
        chipBn = "বেসরকারি ইসলামী",
        chipEn = "Private Islamic",
        titleBn = "বেসরকারি ইসলামী ব্যাংক (Shariah-Based)",
        titleEn = "Private Islamic Shariah-Based Banks",
        subtitleBn = "পূর্ণাঙ্গ শরিয়াহভিত্তিক বেসরকারি ইসলামী ব্যাংকসমূহ",
        subtitleEn = "Full-fledged Shariah-based private banks",
        colorKey = "green"
    ),
    BankCategoryGroupSpec(
        key = "financial_insurance",
        chipBn = "আর্থিক ও বীমা",
        chipEn = "Finance & Insurance",
        titleBn = "রাষ্ট্রীয় আর্থিক ও বীমা প্রতিষ্ঠান",
        titleEn = "State Financial & Insurance Institutions",
        subtitleBn = "বিনিয়োগ ও জীবন/সাধারণ বীমা কর্পোরেশন",
        subtitleEn = "Investment & state insurance corporations",
        colorKey = "amber"
    )
)

fun bankGroupColorKey(categoryKey: String): String =
    BANK_CATEGORY_GROUPS.firstOrNull { it.key == categoryKey }?.colorKey ?: "blue"

fun LazyListScope.renderCategorizedBankDirectory(
    allBanks: List<HomeOrgItem>,
    filteredBanks: List<HomeOrgItem>,
    precomputedMemo: BankDirectoryMemo? = null,
    selectedCategoryKey: String,
    onSelectCategoryKey: (String) -> Unit,
    isBangla: Boolean,
    pinnedSet: Set<String>,
    onTogglePin: (String) -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit,
    onDialNumber: (String) -> Unit,
    onCopyText: (label: String, text: String) -> Unit
) {
    val memo = precomputedMemo ?: run {
        val visible = if (selectedCategoryKey == "all") {
            filteredBanks
        } else {
            filteredBanks.filter { it.bankCategory == selectedCategoryKey }
        }
        val grouped = if (selectedCategoryKey == "all" && visible.isNotEmpty()) {
            BANK_CATEGORY_GROUPS.mapNotNull { spec ->
                val groupItems = visible.filter { it.bankCategory == spec.key }
                if (groupItems.isEmpty()) null else spec to groupItems
            }
        } else emptyList()
        val uncategorized = if (selectedCategoryKey == "all" && visible.isNotEmpty()) {
            visible.filter { b -> BANK_CATEGORY_GROUPS.none { it.key == b.bankCategory } }
        } else emptyList()
        BankDirectoryMemo(
            categoryCounts = allBanks.groupingBy { it.bankCategory }.eachCount(),
            visibleBanks = visible,
            grouped = grouped,
            uncategorized = uncategorized
        )
    }

    // 1. Category Filter Strip (Mobile responsive horizontal scroll)
    item(key = "bank_category_filter_strip", contentType = "bank_category_filter_strip") {
        BankCategoryFilterRow(
            allBanksCount = allBanks.size,
            categoryCounts = memo.categoryCounts,
            selectedCategoryKey = selectedCategoryKey,
            onSelectCategoryKey = onSelectCategoryKey,
            isBangla = isBangla
        )
    }

    // 2. Prominent SWIFT Confirmation Warning Banner
    item(key = "bank_swift_warning_banner", contentType = "bank_swift_warning_banner") {
        SwiftVerificationWarningCard(isBangla = isBangla)
    }

    val visibleBanks = memo.visibleBanks

    if (visibleBanks.isEmpty()) {
        item(key = "bank_empty_filter", contentType = "bank_empty_filter") {
            EmptyBankFilterCard(isBangla = isBangla)
        }
        return
    }

    if (selectedCategoryKey == "all") {
        memo.grouped.forEach { (spec, groupItems) ->
            item(key = "bank_grp_hdr_${spec.key}", contentType = "bank_section_header") {
                BankSectionHeaderCard(
                    spec = spec,
                    count = groupItems.size,
                    isBangla = isBangla
                )
            }
            items(
                items = groupItems,
                key = { "detail_bank_${it.id}" },
                contentType = { "bank_detail_card" }
            ) { bank ->
                BankDetailCard(
                    item = bank,
                    colorKey = spec.colorKey,
                    isBangla = isBangla,
                    isPinned = bank.id in pinnedSet,
                    onTogglePin = { onTogglePin(bank.id) },
                    onOpenPortal = { onOpenUrl(if (isBangla) bank.nameBn else bank.nameEn, bank.url) },
                    onDialNumber = onDialNumber,
                    onCopySwift = { swift -> onCopyText("SWIFT", swift) }
                )
            }
        }

        if (memo.uncategorized.isNotEmpty()) {
            items(
                items = memo.uncategorized,
                key = { "detail_bank_${it.id}" },
                contentType = { "bank_detail_card" }
            ) { bank ->
                BankDetailCard(
                    item = bank,
                    colorKey = "blue",
                    isBangla = isBangla,
                    isPinned = bank.id in pinnedSet,
                    onTogglePin = { onTogglePin(bank.id) },
                    onOpenPortal = { onOpenUrl(if (isBangla) bank.nameBn else bank.nameEn, bank.url) },
                    onDialNumber = onDialNumber,
                    onCopySwift = { swift -> onCopyText("SWIFT", swift) }
                )
            }
        }
    } else {
        val activeSpec = BANK_CATEGORY_GROUPS.firstOrNull { it.key == selectedCategoryKey }
        if (activeSpec != null) {
            item(key = "bank_grp_hdr_${activeSpec.key}", contentType = "bank_section_header") {
                BankSectionHeaderCard(
                    spec = activeSpec,
                    count = visibleBanks.size,
                    isBangla = isBangla
                )
            }
        }
        items(
            items = visibleBanks,
            key = { "detail_bank_${it.id}" },
            contentType = { "bank_detail_card" }
        ) { bank ->
            BankDetailCard(
                item = bank,
                colorKey = bankGroupColorKey(bank.bankCategory),
                isBangla = isBangla,
                isPinned = bank.id in pinnedSet,
                onTogglePin = { onTogglePin(bank.id) },
                onOpenPortal = { onOpenUrl(if (isBangla) bank.nameBn else bank.nameEn, bank.url) },
                onDialNumber = onDialNumber,
                onCopySwift = { swift -> onCopyText("SWIFT", swift) }
            )
        }
    }
}

@Composable
private fun BankCategoryFilterRow(
    allBanksCount: Int,
    categoryCounts: Map<String, Int>,
    selectedCategoryKey: String,
    onSelectCategoryKey: (String) -> Unit,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("bank_category_filter_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val allSelected = selectedCategoryKey == "all"
        BankFilterChipPill(
            label = if (isBangla) {
                "সবগুলো (${formatStatCount(allBanksCount, true)})"
            } else {
                "All ($allBanksCount)"
            },
            selected = allSelected,
            accentColor = ext.brandPrimary,
            onClick = { onSelectCategoryKey("all") },
            testTag = "bank_filter_all"
        )

        BANK_CATEGORY_GROUPS.forEach { spec ->
            val count = categoryCounts[spec.key] ?: 0
            if (count > 0) {
                val style = categoryColorStyle(spec.colorKey)
                val isSelected = selectedCategoryKey == spec.key
                BankFilterChipPill(
                    label = if (isBangla) {
                        "${spec.chipBn} (${formatStatCount(count, true)})"
                    } else {
                        "${spec.chipEn} ($count)"
                    },
                    selected = isSelected,
                    accentColor = style.iconTint,
                    onClick = { onSelectCategoryKey(spec.key) },
                    testTag = "bank_filter_${spec.key}"
                )
            }
        }
    }
}

@Composable
private fun BankFilterChipPill(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val ext = LocalGovBdColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) accentColor else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 0.dp else 1.dp,
            color = if (selected) accentColor else ext.cardBorder
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.5.sp
                ),
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun SwiftVerificationWarningCard(isBangla: Boolean) {
    val ext = LocalGovBdColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ext.amberBg,
        border = BorderStroke(1.dp, ext.amberText.copy(alpha = 0.40f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bank_swift_warning_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = if (isBangla) "সতর্কতা" else "Warning",
                tint = ext.amberText,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(20.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = if (isBangla) {
                        "সতর্কতা: SWIFT কোড ব্যবহারের আগে নিশ্চিত হয়ে নিন"
                    } else {
                        "Notice: Confirm SWIFT Code Before Transfers"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp
                    ),
                    color = ext.amberText
                )
                Text(
                    text = if (isBangla) {
                        "আন্তর্জাতিক রেমিট্যান্স বা ওয়্যার ট্রান্সফারে প্রদত্ত SWIFT কোড বসানোর আগে আপনার সংশ্লিষ্ট ব্যাংক বা শাখার সাথে (বিশেষত শাখা কোডের শেষ ৩ অক্ষর) সরাসরি যাচাই করে নিন।"
                    } else {
                        "Before entering any SWIFT/BIC code for remittance or international transfers, verify the exact code (especially branch-specific suffix characters) with your bank branch."
                    },
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Justify
                )
            }
        }
    }
}

@Composable
private fun BankSectionHeaderCard(
    spec: BankCategoryGroupSpec,
    count: Int,
    isBangla: Boolean
) {
    val style = categoryColorStyle(spec.colorKey)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp)
            .testTag("bank_section_${spec.key}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 4.dp, height = 28.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(style.iconTint)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isBangla) spec.titleBn else spec.titleEn,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.5.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isBangla) spec.subtitleBn else spec.subtitleEn,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Surface(
            shape = RoundedCornerShape(50),
            color = style.circleBg,
            border = BorderStroke(1.dp, style.iconTint.copy(alpha = 0.25f))
        ) {
            Text(
                text = formatStatCount(count, isBangla),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                color = style.iconTint,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
internal fun BankDetailCard(
    item: HomeOrgItem,
    colorKey: String,
    isBangla: Boolean,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onOpenPortal: () -> Unit,
    onDialNumber: (String) -> Unit,
    onCopySwift: (String) -> Unit
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    val style = categoryColorStyle(colorKey)
    val title = if (isBangla) item.nameBn else item.nameEn
    val altTitle = if (isBangla) item.nameEn else item.nameBn
    val desc = if (isBangla) item.descBn else item.descEn
    val isGovt = isLikelyGovtEntity(item)

    val borderTint = if (isPinned) {
        ext.amberText.copy(alpha = 0.70f)
    } else {
        style.iconTint.copy(alpha = if (ext.isDark) 0.28f else 0.18f)
    }
    val surfaceColor = MaterialTheme.colorScheme.surface
    val cardWash = if (ext.isDark) style.chipBg.copy(alpha = 0.45f) else style.chipBg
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
            .testTag("org_card_${item.id}")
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
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    OrganizationLogoView(
                        logoUrl = item.logoUrl,
                        fallbackIcon = Icons.Rounded.AccountBalance,
                        colorKey = colorKey,
                        contentDescription = title,
                        size = 48.dp,
                        isGovtEntity = isGovt,
                        itemId = item.id,
                        portalUrl = item.url
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (altTitle.isNotBlank() && altTitle != title) {
                            Text(
                                text = altTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (desc.isNotBlank()) {
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Justify
                            )
                        }
                    }
                }

                // Category badge + SWIFT + Hotline + App name (wraps gracefully on small screens)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val categoryBadge = if (isBangla) item.badgeBn else item.badgeEn
                    if (categoryBadge.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = if (item.isNonScheduled) ext.amberBg else style.circleBg
                        ) {
                            Text(
                                text = categoryBadge,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 10.5.sp
                                ),
                                color = if (item.isNonScheduled) ext.amberText else style.iconTint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (item.swiftCode.isNotBlank()) {
                        Surface(
                            onClick = { onCopySwift(item.swiftCode) },
                            shape = RoundedCornerShape(7.dp),
                            color = ext.amberBg,
                            border = BorderStroke(0.8.dp, ext.amberText.copy(alpha = 0.35f)),
                            modifier = Modifier.testTag("bank_swift_${item.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "SWIFT: ${item.swiftCode}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 11.sp
                                    ),
                                    color = ext.amberText,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = if (isBangla) "SWIFT কোড কপি করুন" else "Copy SWIFT code",
                                    tint = ext.amberText,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }

                    if (item.hotline.isNotBlank()) {
                        Surface(
                            onClick = { onDialNumber(item.hotline) },
                            shape = RoundedCornerShape(7.dp),
                            color = ext.emergencyBg,
                            border = BorderStroke(0.8.dp, ext.emergencyBorder),
                            modifier = Modifier.testTag("bank_hotline_${item.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalPhone,
                                    contentDescription = null,
                                    tint = ext.emergencyAccent,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (isBangla) "হটলাইন: ${item.hotline}" else "Hotline: ${item.hotline}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 11.sp
                                    ),
                                    color = ext.emergencyAccent,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    if (item.appName.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = ext.softMintBg,
                            border = BorderStroke(0.8.dp, ext.verifiedText.copy(alpha = 0.25f)),
                            modifier = Modifier.testTag("bank_app_${item.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Smartphone,
                                    contentDescription = null,
                                    tint = ext.verifiedText,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = item.appName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 11.sp
                                    ),
                                    color = ext.verifiedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = style.cardBorder.copy(alpha = 0.7f), thickness = 0.6.dp)

                // Footer: domain + Pin + Open button (48dp touch targets)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.domainDisplay,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        color = ext.verifiedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = onTogglePin,
                            shape = RoundedCornerShape(8.dp),
                            color = if (isPinned) ext.amberBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            border = BorderStroke(
                                1.dp,
                                if (isPinned) ext.amberText.copy(alpha = 0.45f) else style.cardBorder
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("pin_btn_${item.id}")
                        ) {
                            Box(
                                modifier = Modifier.size(36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPinned) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                    contentDescription = if (isPinned) "Unpin" else "Pin",
                                    tint = if (isPinned) ext.amberText else ext.textMuted,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        Surface(
                            onClick = onOpenPortal,
                            shape = RoundedCornerShape(8.dp),
                            color = style.iconGradEnd,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("org_open_${item.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (isBangla) "ভিজিট করুন" else "Visit",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = if (isBangla) "$title খুলুন" else "Open $title",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyBankFilterCard(isBangla: Boolean) {
    val ext = LocalGovBdColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isBangla) "এই ক্যাটাগরিতে কোনো ব্যাংক পাওয়া যায়নি" else "No matching banks found in this category",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
