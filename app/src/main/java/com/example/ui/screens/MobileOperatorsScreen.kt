package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalPhone
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.data.GovDirectoryRepository
import com.example.model.MfsQuickGuide
import com.example.model.MfsQuickLink
import com.example.model.MobileOperatorItem
import com.example.model.MobileOperatorUssdCode
import com.example.model.MobileOperatorsData
import com.example.ui.components.HomeSectionHeader
import com.example.ui.components.formatStatCount
import com.example.ui.components.resolveBundledLogoRes
import com.example.ui.components.resolveCachedAssetLogoUri
import com.example.ui.components.resolveOfficialLogoUrl
import com.example.ui.theme.LocalGovBdColors

@Immutable
internal data class MobileOperatorBrandVisual(
    val gradStart: Color,
    val gradEnd: Color,
    val accent: Color,
    val chipBgLight: Color,
    val chipBgDark: Color,
    val shortBadge: String,
    val colorKey: String
)

@Immutable
data class MobileOperatorsDirectoryMemo(
    val filtered: List<MobileOperatorItem>,
    val totalUssd: Int
)

@Composable
fun rememberMobileOperatorsDirectoryMemo(
    data: MobileOperatorsData?,
    query: String,
    enableTypoTolerantSearch: Boolean
): MobileOperatorsDirectoryMemo {
    val operators = data?.operators.orEmpty()
    val totalUssd = remember(operators) { operators.sumOf { it.ussdCodesBn.size } }
    val filtered = remember(operators, query, enableTypoTolerantSearch) {
        if (query.isBlank()) {
            operators
        } else {
            operators.filter {
                GovDirectoryRepository.matchesMobileOperatorSearch(it, query, enableTypoTolerantSearch)
            }
        }
    }
    return remember(filtered, totalUssd) {
        MobileOperatorsDirectoryMemo(filtered = filtered, totalUssd = totalUssd)
    }
}

@Immutable
data class MobileOperatorDetailMemo(
    val filteredUssd: List<MobileOperatorUssdCode>,
    val filteredLinks: List<MfsQuickLink>
)

@Composable
fun rememberMobileOperatorDetailMemo(
    operator: MobileOperatorItem,
    query: String
): MobileOperatorDetailMemo {
    val filteredUssd = remember(operator.ussdCodesBn, query) {
        if (query.isBlank()) {
            operator.ussdCodesBn
        } else {
            val q = query.trim().lowercase()
            operator.ussdCodesBn.filter {
                it.title.lowercase().contains(q) || it.code.lowercase().contains(q)
            }
        }
    }
    val filteredLinks = remember(operator.quickLinks, query) {
        if (query.isBlank()) {
            operator.quickLinks
        } else {
            val q = query.trim().lowercase()
            operator.quickLinks.filter {
                it.titleBn.lowercase().contains(q) ||
                    it.titleEn.lowercase().contains(q) ||
                    it.descBn.lowercase().contains(q) ||
                    it.url.lowercase().contains(q)
            }
        }
    }
    return remember(filteredUssd, filteredLinks) {
        MobileOperatorDetailMemo(filteredUssd = filteredUssd, filteredLinks = filteredLinks)
    }
}

internal fun mobileOperatorBrandVisual(serviceId: String): MobileOperatorBrandVisual = when (serviceId) {
    "tel_gp_001" -> MobileOperatorBrandVisual(
        gradStart = Color(0xFF005B9F),
        gradEnd = Color(0xFF0084D6),
        accent = Color(0xFF0078C8),
        chipBgLight = Color(0xFFEDF6FD),
        chipBgDark = Color(0xFF0E2538),
        shortBadge = "GP",
        colorKey = "blue"
    )
    "tel_robi_002" -> MobileOperatorBrandVisual(
        gradStart = Color(0xFFB5121B),
        gradEnd = Color(0xFFE31B23),
        accent = Color(0xFFD91821),
        chipBgLight = Color(0xFFFDF0F1),
        chipBgDark = Color(0xFF381215),
        shortBadge = "Robi",
        colorKey = "red"
    )
    "tel_cirkle_003" -> MobileOperatorBrandVisual(
        gradStart = Color(0xFF8E1437),
        gradEnd = Color(0xFFC81D4E),
        accent = Color(0xFFB81B47),
        chipBgLight = Color(0xFFFDF1F5),
        chipBgDark = Color(0xFF361221),
        shortBadge = "Cirkle",
        colorKey = "pink"
    )
    "tel_bl_004" -> MobileOperatorBrandVisual(
        gradStart = Color(0xFFC44D00),
        gradEnd = Color(0xFFF26D00),
        accent = Color(0xFFE46100),
        chipBgLight = Color(0xFFFFF4EA),
        chipBgDark = Color(0xFF371D0A),
        shortBadge = "BL",
        colorKey = "orange"
    )
    else -> MobileOperatorBrandVisual(
        gradStart = Color(0xFF0B6B46),
        gradEnd = Color(0xFF159360),
        accent = Color(0xFF128054),
        chipBgLight = Color(0xFFECF9F2),
        chipBgDark = Color(0xFF0E2B1F),
        shortBadge = "TT",
        colorKey = "green"
    )
}

private fun telecomQuickLinkIcon(iconKey: String): ImageVector = when (iconKey.trim().lowercase()) {
    "support_agent" -> Icons.Rounded.SupportAgent
    "location_on" -> Icons.Rounded.LocationOn
    else -> Icons.Rounded.Language
}

@Composable
internal fun MobileOperatorLogoBadge(
    operator: MobileOperatorItem,
    size: Dp = 50.dp
) {
    val visual = mobileOperatorBrandVisual(operator.serviceId)
    val bundledRes = remember(operator.serviceId, operator.primaryWebsite) {
        resolveBundledLogoRes(id = operator.serviceId, url = operator.primaryWebsite)
    }
    val logoUrl = remember(operator.serviceId, operator.primaryWebsite, bundledRes) {
        if (bundledRes != null) null
        else resolveCachedAssetLogoUri(id = operator.serviceId, url = operator.primaryWebsite)
            ?: resolveOfficialLogoUrl(id = operator.serviceId, url = operator.primaryWebsite)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, visual.accent.copy(alpha = 0.28f)),
        modifier = Modifier.size(size)
    ) {
        when {
            bundledRes != null -> {
                Image(
                    painter = painterResource(id = bundledRes),
                    contentDescription = operator.nameBn,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(5.dp)
                )
            }
            !logoUrl.isNullOrBlank() -> {
                SubcomposeAsyncImage(
                    model = logoUrl,
                    contentDescription = operator.nameBn,
                    contentScale = ContentScale.Fit,
                    loading = { TelecomMonogramFallback(visual) },
                    error = { TelecomMonogramFallback(visual) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(5.dp)
                )
            }
            else -> TelecomMonogramFallback(visual)
        }
    }
}

@Composable
private fun TelecomMonogramFallback(visual: MobileOperatorBrandVisual) {
    val fallbackBrush = remember(visual.gradStart, visual.gradEnd) {
        Brush.linearGradient(colors = listOf(visual.gradStart, visual.gradEnd))
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(fallbackBrush),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = visual.shortBadge,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp
            ),
            color = Color.White,
            maxLines = 1,
            softWrap = false
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.renderMobileOperatorsDirectory(
    data: MobileOperatorsData?,
    precomputedMemo: MobileOperatorsDirectoryMemo? = null,
    query: String,
    enableTypoTolerantSearch: Boolean,
    isBangla: Boolean,
    pinnedSet: Set<String>,
    onTogglePin: (String) -> Unit,
    onSelectOperator: (MobileOperatorItem) -> Unit,
    onDialNumber: (String) -> Unit,
    onCopyText: (label: String, text: String) -> Unit
) {
    val operators = data?.operators.orEmpty()
    val memo = precomputedMemo ?: MobileOperatorsDirectoryMemo(
        filtered = if (query.isBlank()) {
            operators
        } else {
            operators.filter {
                GovDirectoryRepository.matchesMobileOperatorSearch(it, query, enableTypoTolerantSearch)
            }
        },
        totalUssd = operators.sumOf { it.ussdCodesBn.size }
    )
    val filtered = memo.filtered
    val totalUssd = memo.totalUssd

    item(key = "tel_overview_banner", contentType = "tel_overview_banner") {
        val ext = LocalGovBdColors.current
        val bannerBrush = remember(ext.isDark) {
            Brush.linearGradient(
                colors = if (ext.isDark) {
                    listOf(Color(0xFF0A2844), Color(0xFF143C5B), Color(0xFF0B4638))
                } else {
                    listOf(Color(0xFF005B9F), Color(0xFF0078C8), Color(0xFF00897B))
                }
            )
        }
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
            elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tel_overview_banner")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bannerBrush)
                    .drawBehind {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = size.height * 0.65f,
                            center = Offset(size.width * 0.92f, size.height * 0.16f)
                        )
                        drawCircle(
                            color = Color(0xFFFFD54F).copy(alpha = 0.12f),
                            radius = size.height * 0.34f,
                            center = Offset(size.width * 0.80f, size.height * 0.88f)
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
                                    imageVector = Icons.Rounded.SimCard,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBangla) "মোবাইল অপারেটর ও কাস্টমার কেয়ার" else "Mobile Operators & Customer Care",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 17.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = if (isBangla) {
                                    "গ্রামীণফোন, রবি, সার্কেল (এয়ারটেল), বাংলালিংক ও টেলিটক — কাস্টমার কেয়ার ও USSD"
                                } else {
                                    "Grameenphone, Robi, Cirkle (Airtel), Banglalink & Teletalk — care & USSD"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                                color = Color.White.copy(alpha = 0.90f),
                                textAlign = TextAlign.Justify
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val badges = listOf(
                            if (isBangla) "${formatStatCount(operators.size, true)}টি অপারেটর" else "${operators.size} Operators",
                            if (isBangla) "${formatStatCount(totalUssd, true)}টি USSD কোড" else "$totalUssd USSD Codes",
                            if (isBangla) "সিম যাচাই: *16001#" else "SIM Verify: *16001#"
                        )
                        badges.forEach { badge ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.16f),
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.28f))
                            ) {
                                Text(
                                    text = badge,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (filtered.isEmpty()) {
        item(key = "tel_empty", contentType = "tel_empty") {
            val ext = LocalGovBdColors.current
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SearchOff,
                        contentDescription = null,
                        tint = ext.textMuted,
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = if (isBangla) "কোনো মোবাইল অপারেটর পাওয়া যায়নি" else "No matching mobile operator found",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        return
    }

    item(key = "tel_list_header", contentType = "tel_section_header") {
        HomeSectionHeader(
            title = if (isBangla) "টেলিকম অপারেটরসমূহ" else "Telecom Operators",
            subtitle = if (isBangla) "কাস্টমার কেয়ার, USSD কোড ও অফিসিয়াল সেবা লিংক" else "Tap any operator for USSD codes, care contacts & guides",
            icon = Icons.Rounded.SimCard,
            colorKey = "teal",
            countText = if (isBangla) "${formatStatCount(filtered.size, true)}টি" else "${filtered.size}"
        )
    }

    items(
        items = filtered,
        key = { "tel_card_${it.serviceId}" },
        contentType = { "mobile_operator_summary_card" }
    ) { operator ->
        MobileOperatorSummaryCard(
            operator = operator,
            isBangla = isBangla,
            isPinned = operator.serviceId in pinnedSet,
            cardTestTag = "tel_operator_card_${operator.serviceId}",
            ussdTestTag = "tel_ussd_${operator.serviceId}",
            callTestTag = "tel_call_${operator.serviceId}",
            openTestTag = "tel_open_${operator.serviceId}",
            onTogglePin = { onTogglePin(operator.serviceId) },
            onSelectOperator = { onSelectOperator(operator) },
            onDialHotline = { onDialNumber(operator.customerCare.hotline) },
            onCopyUssd = {
                if (operator.primaryUssd.isNotBlank()) {
                    onCopyText("USSD (${operator.provider})", operator.primaryUssd)
                }
            }
        )
    }

    if (data != null && data.commonGuidesBn.isNotEmpty()) {
        item(key = "tel_common_guides_card", contentType = "tel_common_guides_card") {
            MobileOperatorCommonGuidesCard(
                guides = data.commonGuidesBn,
                isBangla = isBangla,
                onCopyCode = { onCopyText("USSD (*16001#)", "*16001#") },
                onDialCode = { onDialNumber("*16001#") }
            )
        }
    }

    if (data != null && data.disclaimerBn.isNotBlank()) {
        item(key = "tel_disclaimer_card", contentType = "tel_disclaimer_card") {
            MobileOperatorDisclaimerCard(
                disclaimerBn = data.disclaimerBn,
                tags = data.tags,
                isBangla = isBangla,
                testTag = "tel_disclaimer_card"
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
internal fun MobileOperatorSummaryCard(
    operator: MobileOperatorItem,
    isBangla: Boolean,
    isPinned: Boolean,
    cardTestTag: String,
    ussdTestTag: String,
    callTestTag: String,
    openTestTag: String,
    onTogglePin: () -> Unit,
    onSelectOperator: () -> Unit,
    onDialHotline: () -> Unit,
    onCopyUssd: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    val visual = mobileOperatorBrandVisual(operator.serviceId)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val cardWash = if (ext.isDark) visual.chipBgDark.copy(alpha = 0.55f) else visual.chipBgLight
    val cardBgBrush = remember(cardWash, surfaceColor) {
        Brush.verticalGradient(colors = listOf(cardWash, surfaceColor))
    }
    val topBarBrush = remember(visual.gradStart, visual.gradEnd) {
        Brush.horizontalGradient(colors = listOf(visual.gradStart, visual.gradEnd))
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(
            width = if (isPinned) 1.5.dp else 1.dp,
            color = if (isPinned) ext.amberText.copy(alpha = 0.65f) else visual.accent.copy(alpha = if (ext.isDark) 0.34f else 0.24f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 1.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onSelectOperator,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePin()
                }
            )
            .testTag(cardTestTag)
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
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MobileOperatorLogoBadge(operator = operator, size = 50.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isBangla) operator.nameBn else operator.nameEn,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 15.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (operator.is247) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ext.softMintBg,
                                    border = BorderStroke(0.6.dp, ext.verifiedText.copy(alpha = 0.3f))
                                ) {
                                    Text(
                                        text = if (isBangla) "২৪/৭" else "24/7",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 10.sp
                                        ),
                                        color = ext.verifiedText,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (isBangla) operator.nameEn else operator.provider,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (operator.domainDisplay.isNotBlank()) {
                            Text(
                                text = operator.domainDisplay,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = visual.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(onClick = onTogglePin) {
                        Icon(
                            imageVector = if (isPinned) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                            contentDescription = if (isPinned) "Unpin" else "Pin",
                            tint = if (isPinned) ext.amberText else ext.textMuted
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (operator.primaryUssd.isNotBlank()) {
                        Surface(
                            onClick = onCopyUssd,
                            shape = RoundedCornerShape(10.dp),
                            color = if (ext.isDark) visual.chipBgDark else visual.chipBgLight,
                            border = BorderStroke(1.dp, visual.accent.copy(alpha = 0.35f)),
                            modifier = Modifier.testTag(ussdTestTag)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Dialpad,
                                    contentDescription = null,
                                    tint = visual.accent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "USSD: ${operator.primaryUssd}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                                    color = visual.accent,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = "Copy USSD",
                                    tint = visual.accent,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = onDialHotline,
                        shape = RoundedCornerShape(10.dp),
                        color = ext.emergencyBg,
                        border = BorderStroke(1.dp, ext.emergencyBorder),
                        modifier = Modifier.testTag(callTestTag)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalPhone,
                                contentDescription = "Call ${operator.customerCare.hotline}",
                                tint = ext.emergencyAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isBangla) {
                                    "কেয়ার: ${operator.customerCare.hotline}"
                                } else {
                                    "Care: ${operator.customerCare.hotline}"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                                color = ext.emergencyAccent,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, ext.cardBorder)
                    ) {
                        Text(
                            text = if (isBangla) {
                                "${formatStatCount(operator.ussdCodesBn.size, true)}টি USSD"
                            } else {
                                "${operator.ussdCodesBn.size} USSD Codes"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }

                if (operator.noteBn.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ext.amberBg.copy(alpha = if (ext.isDark) 0.45f else 0.72f),
                        border = BorderStroke(0.8.dp, ext.amberText.copy(alpha = 0.30f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = operator.noteBn,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Justify,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }

                Button(
                    onClick = onSelectOperator,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = visual.gradEnd,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag(openTestTag)
                ) {
                    Text(
                        text = if (isBangla) {
                            "${operator.provider} — USSD কোড ও কাস্টমার কেয়ার দেখুন"
                        } else {
                            "View ${operator.provider} USSD & Customer Care"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.renderMobileOperatorDetail(
    operator: MobileOperatorItem,
    commonGuidesBn: List<MfsQuickGuide>,
    disclaimerBn: String,
    precomputedMemo: MobileOperatorDetailMemo? = null,
    query: String,
    isBangla: Boolean,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit,
    onDialNumber: (String) -> Unit,
    onCopyText: (label: String, text: String) -> Unit,
    onSendEmail: (String) -> Unit
) {
    val visual = mobileOperatorBrandVisual(operator.serviceId)

    // 1. Hero Header Card
    item(key = "tel_detail_hero_${operator.serviceId}", contentType = "tel_detail_hero") {
        val ext = LocalGovBdColors.current
        val surfaceColor = MaterialTheme.colorScheme.surface
        val cardWash = if (ext.isDark) visual.chipBgDark.copy(alpha = 0.65f) else visual.chipBgLight
        val heroBgBrush = remember(cardWash, surfaceColor) {
            Brush.verticalGradient(colors = listOf(cardWash, surfaceColor))
        }
        val heroBarBrush = remember(visual.gradStart, visual.gradEnd) {
            Brush.horizontalGradient(colors = listOf(visual.gradStart, visual.gradEnd))
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = surfaceColor),
            border = BorderStroke(1.2.dp, visual.accent.copy(alpha = 0.35f)),
            elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tel_detail_hero_${operator.serviceId}")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(heroBgBrush)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(heroBarBrush)
                )
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MobileOperatorLogoBadge(operator = operator, size = 56.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBangla) operator.nameBn else operator.nameEn,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 18.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isBangla) operator.nameEn else operator.provider,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (operator.is247) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ext.softMintBg,
                                    border = BorderStroke(0.6.dp, ext.verifiedText.copy(alpha = 0.28f))
                                ) {
                                    Text(
                                        text = if (isBangla) "২৪/৭ কাস্টমার কেয়ার সচল" else "24/7 Customer Care Active",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                        color = ext.verifiedText,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = onTogglePin,
                            modifier = Modifier.testTag("tel_detail_pin_${operator.serviceId}")
                        ) {
                            Icon(
                                imageVector = if (isPinned) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                contentDescription = if (isPinned) "Unpin" else "Pin",
                                tint = if (isPinned) ext.amberText else ext.textMuted
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onDialNumber(operator.customerCare.hotline) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = visual.gradEnd,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("tel_detail_hotline_${operator.serviceId}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalPhone,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isBangla) "কল ${operator.customerCare.hotline}" else "Call ${operator.customerCare.hotline}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (operator.primaryUssd.isNotBlank()) {
                            OutlinedButton(
                                onClick = { onCopyText("USSD (${operator.provider})", operator.primaryUssd) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, visual.accent.copy(alpha = 0.45f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = visual.accent),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("tel_detail_primary_ussd_${operator.serviceId}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Dialpad,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "USSD ${operator.primaryUssd}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Customer Care Details Card
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tel_care_card_${operator.serviceId}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isBangla) "কাস্টমার কেয়ার ও যোগাযোগ" else "Customer Care & Contacts",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                                color = visual.accent
                            )
                            HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.6.dp)

                            if (operator.customerCare.careInfoBn.isNotBlank()) {
                                Text(
                                    text = operator.customerCare.careInfoBn,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Normal,
                                        lineHeight = 19.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Justify
                                )
                            }

                            operator.customerCare.altPhone.forEachIndexed { idx, phone ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalPhone,
                                        contentDescription = null,
                                        tint = visual.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isBangla) "বিকল্প নম্বর: $phone" else "Alt Phone: $phone",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        onClick = { onDialNumber(phone) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = ext.emergencyBg,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("tel_alt_phone_${operator.serviceId}_$idx")
                                    ) {
                                        Text(
                                            text = if (isBangla) "কল" else "Call",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                            color = ext.emergencyAccent,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                    IconButton(onClick = { onCopyText("Phone", phone) }) {
                                        Icon(
                                            imageVector = Icons.Outlined.ContentCopy,
                                            contentDescription = "Copy $phone",
                                            tint = visual.accent,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }

                            operator.customerCare.email.forEachIndexed { idx, email ->
                                Surface(
                                    onClick = { onSendEmail(email) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(0.8.dp, ext.cardBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("tel_email_${operator.serviceId}_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Email,
                                            contentDescription = null,
                                            tint = visual.accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = email,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = "Send email",
                                            tint = visual.accent,
                                            modifier = Modifier.size(15.dp)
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

    // 1B. Special Note (e.g., Cirkle formerly Airtel note_bn)
    if (operator.noteBn.isNotBlank()) {
        item(key = "tel_note_${operator.serviceId}", contentType = "tel_note_card") {
            val ext = LocalGovBdColors.current
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ext.amberBg.copy(alpha = if (ext.isDark) 0.50f else 0.80f),
                border = BorderStroke(1.dp, ext.amberText.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tel_note_${operator.serviceId}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = ext.amberText,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = operator.noteBn,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Normal,
                            lineHeight = 19.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    // 2. USSD Codes List
    val filteredUssd = precomputedMemo?.filteredUssd ?: if (query.isBlank()) {
        operator.ussdCodesBn
    } else {
        val q = query.trim().lowercase()
        operator.ussdCodesBn.filter {
            it.title.lowercase().contains(q) || it.code.lowercase().contains(q)
        }
    }

    if (filteredUssd.isNotEmpty()) {
        item(key = "tel_ussd_header_${operator.serviceId}", contentType = "tel_section_header") {
            HomeSectionHeader(
                title = if (isBangla) "গুরুত্বপূর্ণ USSD কোডসমূহ" else "Important USSD Codes",
                subtitle = if (isBangla) "ট্যাপ করে কোড কপি বা ডায়াল করুন" else "Tap to copy or dial USSD codes",
                icon = Icons.Rounded.Dialpad,
                colorKey = visual.colorKey,
                countText = if (isBangla) "${formatStatCount(filteredUssd.size, true)}টি" else "${filteredUssd.size}"
            )
        }

        items(
            count = filteredUssd.size,
            key = { "tel_detail_ussd_${operator.serviceId}_$it" },
            contentType = { "tel_ussd_code_card" }
        ) { idx ->
            val ussd = filteredUssd[idx]
            val ext = LocalGovBdColors.current
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tel_detail_ussd_${operator.serviceId}_$idx")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ussd.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = ussd.code,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal),
                            color = visual.accent
                        )
                    }
                    Surface(
                        onClick = { onCopyText("USSD (${ussd.title})", ussd.code) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (ext.isDark) visual.chipBgDark else visual.chipBgLight,
                        border = BorderStroke(1.dp, visual.accent.copy(alpha = 0.35f)),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = "Copy ${ussd.code}",
                                tint = visual.accent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (isBangla) "কপি" else "Copy",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = visual.accent
                            )
                        }
                    }
                    Surface(
                        onClick = { onDialNumber(ussd.code) },
                        shape = RoundedCornerShape(10.dp),
                        color = visual.gradEnd,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalPhone,
                                contentDescription = "Dial ${ussd.code}",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // 3. Official Quick Links
    val filteredLinks = precomputedMemo?.filteredLinks ?: if (query.isBlank()) {
        operator.quickLinks
    } else {
        val q = query.trim().lowercase()
        operator.quickLinks.filter {
            it.titleBn.lowercase().contains(q) ||
                it.titleEn.lowercase().contains(q) ||
                it.descBn.lowercase().contains(q) ||
                it.url.lowercase().contains(q)
        }
    }

    if (filteredLinks.isNotEmpty()) {
        item(key = "tel_links_header_${operator.serviceId}", contentType = "tel_section_header") {
            HomeSectionHeader(
                title = if (isBangla) "অফিশিয়াল ওয়েবসাইট ও সাপোর্ট লিংক" else "Official Website & Support Links",
                icon = Icons.Rounded.Language,
                colorKey = visual.colorKey,
                countText = if (isBangla) "${formatStatCount(filteredLinks.size, true)}টি" else "${filteredLinks.size}"
            )
        }

        items(
            items = filteredLinks,
            key = { "tel_link_${it.id}" },
            contentType = { "tel_quick_link_card" }
        ) { link ->
            TelecomQuickLinkCard(
                link = link,
                visual = visual,
                isBangla = isBangla,
                onOpenUrl = {
                    onOpenUrl(
                        if (isBangla) "${operator.provider} — ${link.titleBn}" else "${operator.provider} — ${link.titleEn}",
                        link.url
                    )
                }
            )
        }
    }

    // 4. Shared Common Guides (Biometric SIM Verification *16001#)
    if (commonGuidesBn.isNotEmpty()) {
        item(key = "tel_detail_common_guides_${operator.serviceId}", contentType = "tel_common_guides_card") {
            MobileOperatorCommonGuidesCard(
                guides = commonGuidesBn,
                isBangla = isBangla,
                onCopyCode = { onCopyText("USSD (*16001#)", "*16001#") },
                onDialCode = { onDialNumber("*16001#") }
            )
        }
    }

    // 5. Disclaimer & Tags Footer
    item(key = "tel_detail_disclaimer_${operator.serviceId}", contentType = "tel_disclaimer_card") {
        MobileOperatorDisclaimerCard(
            disclaimerBn = disclaimerBn,
            tags = operator.tags,
            isBangla = isBangla,
            testTag = "tel_detail_disclaimer_${operator.serviceId}"
        )
    }
}

@Composable
private fun TelecomQuickLinkCard(
    link: MfsQuickLink,
    visual: MobileOperatorBrandVisual,
    isBangla: Boolean,
    onOpenUrl: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val title = if (isBangla) link.titleBn else link.titleEn
    val iconBrush = remember(visual.gradStart, visual.gradEnd) {
        Brush.linearGradient(colors = listOf(visual.gradStart, visual.gradEnd))
    }
    Surface(
        onClick = onOpenUrl,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("tel_quick_link_${link.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(iconBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = telecomQuickLinkIcon(link.icon),
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (link.descBn.isNotBlank()) {
                    Text(
                        text = link.descBn,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Justify,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = link.domainDisplay,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                    color = ext.verifiedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = visual.gradEnd
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MobileOperatorCommonGuidesCard(
    guides: List<MfsQuickGuide>,
    isBangla: Boolean,
    onCopyCode: () -> Unit,
    onDialCode: () -> Unit
) {
    val ext = LocalGovBdColors.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.verifiedText.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tel_common_guides_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            guides.forEach { guide ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = ext.verifiedText,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = guide.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.6.dp)
                guide.steps.forEachIndexed { sIdx, stepText ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ext.softMintBg,
                            modifier = Modifier.size(22.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = formatStatCount(sIdx + 1, isBangla),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                    color = ext.verifiedText
                                )
                            }
                        }
                        Text(
                            text = stepText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Normal,
                                lineHeight = 19.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Justify,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCopyCode,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ext.verifiedText.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ext.verifiedText),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isBangla) "*16001# কপি" else "Copy *16001#",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = onDialCode,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ext.verifiedText,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalPhone,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isBangla) "*16001# ডায়াল" else "Dial *16001#",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MobileOperatorDisclaimerCard(
    disclaimerBn: String,
    tags: List<String>,
    isBangla: Boolean,
    testTag: String
) {
    val ext = LocalGovBdColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ext.amberBg.copy(alpha = if (ext.isDark) 0.45f else 0.7f),
        border = BorderStroke(1.dp, ext.amberText.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = ext.amberText,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = if (isBangla) "সতর্কতা ও তথ্যসূত্র" else "Notice & Verification",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                    color = ext.amberText
                )
            }
            if (disclaimerBn.isNotBlank()) {
                Text(
                    text = disclaimerBn,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Justify
                )
            }
            if (tags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tags.forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.6.dp, ext.cardBorder)
                        ) {
                            Text(
                                text = "#$tag",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
