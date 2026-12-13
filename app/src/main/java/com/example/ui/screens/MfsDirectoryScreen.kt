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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Rule
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalAtm
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocalPhone
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PersonPinCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Store
import androidx.compose.material.icons.rounded.Storefront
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
import com.example.model.MfsQuickLink
import com.example.model.MfsServiceProvider
import com.example.ui.components.HomeSectionHeader
import com.example.ui.components.formatStatCount
import com.example.ui.components.resolveBundledLogoRes
import com.example.ui.components.resolveCachedAssetLogoUri
import com.example.ui.components.resolveOfficialLogoUrl
import com.example.ui.theme.LocalGovBdColors

@Immutable
internal data class MfsBrandVisual(
    val gradStart: Color,
    val gradEnd: Color,
    val accent: Color,
    val chipBgLight: Color,
    val chipBgDark: Color,
    val shortBadge: String,
    val colorKey: String
)

@Immutable
data class MfsDirectoryMemo(
    val filtered: List<MfsServiceProvider>,
    val totalQuickLinks: Int
)

@Composable
fun rememberMfsDirectoryMemo(
    mfsServices: List<MfsServiceProvider>,
    query: String,
    enableTypoTolerantSearch: Boolean
): MfsDirectoryMemo {
    val totalQuickLinks = remember(mfsServices) { mfsServices.sumOf { it.quickLinks.size } }
    val filtered = remember(mfsServices, query, enableTypoTolerantSearch) {
        if (query.isBlank()) {
            mfsServices
        } else {
            mfsServices.filter {
                GovDirectoryRepository.matchesMfsSearch(it, query, enableTypoTolerantSearch)
            }
        }
    }
    return remember(filtered, totalQuickLinks) {
        MfsDirectoryMemo(filtered = filtered, totalQuickLinks = totalQuickLinks)
    }
}

@Immutable
data class MfsProviderDetailMemo(
    val filteredLinks: List<MfsQuickLink>
)

@Composable
fun rememberMfsProviderDetailMemo(
    provider: MfsServiceProvider,
    query: String
): MfsProviderDetailMemo {
    val filteredLinks = remember(provider.quickLinks, query) {
        if (query.isBlank()) {
            provider.quickLinks
        } else {
            val q = query.trim().lowercase()
            provider.quickLinks.filter {
                it.titleBn.lowercase().contains(q) ||
                    it.titleEn.lowercase().contains(q) ||
                    it.descBn.lowercase().contains(q) ||
                    it.url.lowercase().contains(q)
            }
        }
    }
    return remember(filteredLinks) {
        MfsProviderDetailMemo(filteredLinks = filteredLinks)
    }
}

internal fun mfsBrandVisual(serviceId: String): MfsBrandVisual = when (serviceId) {
    "mfs_bkash_001" -> MfsBrandVisual(
        gradStart = Color(0xFFB70953),
        gradEnd = Color(0xFFE2136E),
        accent = Color(0xFFE2136E),
        chipBgLight = Color(0xFFFDF0F6),
        chipBgDark = Color(0xFF391225),
        shortBadge = "bKash",
        colorKey = "pink"
    )
    "mfs_nagad_002" -> MfsBrandVisual(
        gradStart = Color(0xFFC8350E),
        gradEnd = Color(0xFFF16522),
        accent = Color(0xFFF16522),
        chipBgLight = Color(0xFFFFF3EC),
        chipBgDark = Color(0xFF38190E),
        shortBadge = "নগদ",
        colorKey = "orange"
    )
    "mfs_rocket_003" -> MfsBrandVisual(
        gradStart = Color(0xFF631970),
        gradEnd = Color(0xFF8C3494),
        accent = Color(0xFF8C3494),
        chipBgLight = Color(0xFFF7EFFA),
        chipBgDark = Color(0xFF2B1231),
        shortBadge = "Rocket",
        colorKey = "purple"
    )
    else -> MfsBrandVisual(
        gradStart = Color(0xFF123B7A),
        gradEnd = Color(0xFF1A4F9C),
        accent = Color(0xFF1A4F9C),
        chipBgLight = Color(0xFFEEF4FC),
        chipBgDark = Color(0xFF10223C),
        shortBadge = "upay",
        colorKey = "blue"
    )
}

private fun mfsQuickLinkIcon(iconKey: String): ImageVector = when (iconKey.trim().lowercase()) {
    "calculate" -> Icons.Rounded.Calculate
    "rule" -> Icons.AutoMirrored.Rounded.Rule
    "location_on" -> Icons.Rounded.LocationOn
    "store" -> Icons.Rounded.Store
    "storefront" -> Icons.Rounded.Storefront
    "person_pin_circle" -> Icons.Rounded.PersonPinCircle
    "local_shipping" -> Icons.Rounded.LocalShipping
    "support_agent" -> Icons.Rounded.SupportAgent
    "security" -> Icons.Rounded.Security
    "help_outline" -> Icons.AutoMirrored.Rounded.HelpOutline
    "quiz" -> Icons.Rounded.Quiz
    "local_offer" -> Icons.Rounded.LocalOffer
    "account_balance" -> Icons.Rounded.AccountBalance
    "atm" -> Icons.Rounded.LocalAtm
    else -> Icons.Rounded.Language
}

@Composable
internal fun MfsProviderLogoBadge(
    provider: MfsServiceProvider,
    size: Dp = 50.dp
) {
    val visual = mfsBrandVisual(provider.serviceId)
    val bundledRes = remember(provider.serviceId, provider.contacts.website) {
        resolveBundledLogoRes(id = provider.serviceId, url = provider.contacts.website)
    }
    val logoUrl = remember(provider.serviceId, provider.contacts.website, bundledRes) {
        if (bundledRes != null) null
        else resolveCachedAssetLogoUri(id = provider.serviceId, url = provider.contacts.website)
            ?: resolveOfficialLogoUrl(id = provider.serviceId, url = provider.contacts.website)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, visual.accent.copy(alpha = 0.25f)),
        modifier = Modifier.size(size)
    ) {
        when {
            bundledRes != null -> {
                Image(
                    painter = painterResource(id = bundledRes),
                    contentDescription = provider.nameBn,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(5.dp)
                )
            }
            !logoUrl.isNullOrBlank() -> {
                SubcomposeAsyncImage(
                    model = logoUrl,
                    contentDescription = provider.nameBn,
                    contentScale = ContentScale.Fit,
                    loading = { MfsMonogramFallback(visual = visual) },
                    error = { MfsMonogramFallback(visual = visual) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(5.dp)
                )
            }
            else -> MfsMonogramFallback(visual = visual)
        }
    }
}

@Composable
private fun MfsMonogramFallback(visual: MfsBrandVisual) {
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
fun LazyListScope.renderMfsDirectory(
    mfsServices: List<MfsServiceProvider>,
    precomputedMemo: MfsDirectoryMemo? = null,
    query: String,
    enableTypoTolerantSearch: Boolean,
    isBangla: Boolean,
    pinnedSet: Set<String>,
    onTogglePin: (String) -> Unit,
    onSelectProvider: (MfsServiceProvider) -> Unit,
    onDialNumber: (String) -> Unit,
    onCopyText: (label: String, text: String) -> Unit
) {
    val memo = precomputedMemo ?: MfsDirectoryMemo(
        filtered = if (query.isBlank()) {
            mfsServices
        } else {
            mfsServices.filter {
                GovDirectoryRepository.matchesMfsSearch(it, query, enableTypoTolerantSearch)
            }
        },
        totalQuickLinks = mfsServices.sumOf { it.quickLinks.size }
    )
    val filtered = memo.filtered
    val totalQuickLinks = memo.totalQuickLinks

    item(key = "mfs_overview_banner", contentType = "mfs_overview_banner") {
        val ext = LocalGovBdColors.current
        val bannerBrush = remember(ext.isDark) {
            Brush.linearGradient(
                colors = if (ext.isDark) {
                    listOf(Color(0xFF3E1228), Color(0xFF281948), Color(0xFF103352))
                } else {
                    listOf(Color(0xFFC2185B), Color(0xFF6A1B9A), Color(0xFF1565C0))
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
                .testTag("mfs_overview_banner")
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
                                    imageVector = Icons.Rounded.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBangla) "MFS সেবা (মোবাইল ব্যাংকিং)" else "MFS Services (Mobile Banking)",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 17.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = if (isBangla) {
                                    "বিকাশ, নগদ, রকেট ও উপায় — ইউএসএসডি, হটলাইন, চার্জ, লিমিট ও অফিসিয়াল সেবা"
                                } else {
                                    "bKash, Nagad, Rocket & upay — USSD, hotlines, charges, limits & official links"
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
                            if (isBangla) "${formatStatCount(mfsServices.size, true)}টি MFS সেবা" else "${mfsServices.size} MFS Providers",
                            if (isBangla) "${formatStatCount(totalQuickLinks, true)}টি সেবা লিংক" else "$totalQuickLinks Service Links",
                            if (isBangla) "২৪/৭ হটলাইন ও USSD" else "24/7 Hotlines & USSD"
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

    item(key = "mfs_official_warning_banner", contentType = "mfs_official_warning_banner") {
        MfsOfficialWarningBanner(
            isBangla = isBangla,
            testTag = "mfs_official_warning_banner"
        )
    }

    if (filtered.isEmpty()) {
        item(key = "mfs_empty", contentType = "mfs_empty") {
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
                        text = if (isBangla) "কোনো MFS সেবা পাওয়া যায়নি" else "No matching MFS service found",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        return
    }

    item(key = "mfs_list_header", contentType = "mfs_section_header") {
        HomeSectionHeader(
            title = if (isBangla) "মোবাইল ফাইন্যান্সিয়াল সার্ভিসসমূহ" else "Mobile Financial Providers",
            subtitle = if (isBangla) "ট্যাপ করে প্রতিটি সেবার চার্জ, লিমিট ও নির্দেশিকা দেখুন" else "Tap any provider to inspect services, charges & guides",
            icon = Icons.Rounded.AccountBalanceWallet,
            colorKey = "pink",
            countText = if (isBangla) "${formatStatCount(filtered.size, true)}টি" else "${filtered.size}"
        )
    }

    items(
        items = filtered,
        key = { "mfs_card_${it.serviceId}" },
        contentType = { "mfs_provider_summary_card" }
    ) { provider ->
        MfsProviderSummaryCard(
            provider = provider,
            isBangla = isBangla,
            isPinned = provider.serviceId in pinnedSet,
            cardTestTag = "mfs_provider_card_${provider.serviceId}",
            ussdTestTag = "mfs_ussd_copy_${provider.serviceId}",
            callTestTag = "mfs_call_${provider.serviceId}",
            openTestTag = "mfs_open_services_${provider.serviceId}",
            onTogglePin = { onTogglePin(provider.serviceId) },
            onSelectProvider = { onSelectProvider(provider) },
            onDialHotline = { onDialNumber(provider.contacts.hotline) },
            onCopyUssd = { onCopyText("USSD (${provider.provider})", provider.ussdCode) }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
internal fun MfsProviderSummaryCard(
    provider: MfsServiceProvider,
    isBangla: Boolean,
    isPinned: Boolean,
    cardTestTag: String,
    ussdTestTag: String,
    callTestTag: String,
    openTestTag: String,
    onTogglePin: () -> Unit,
    onSelectProvider: () -> Unit,
    onDialHotline: () -> Unit,
    onCopyUssd: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    val visual = mfsBrandVisual(provider.serviceId)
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
                onClick = onSelectProvider,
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
                    MfsProviderLogoBadge(provider = provider, size = 50.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isBangla) provider.nameBn else provider.nameEn,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 15.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (provider.is247) {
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
                            text = if (isBangla) provider.nameEn else provider.provider,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = provider.domainDisplay,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                            color = visual.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onTogglePin) {
                        Icon(
                            imageVector = if (isPinned) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                            contentDescription = if (isPinned) "Unpin" else "Pin",
                            tint = if (isPinned) ext.amberText else ext.textMuted
                        )
                    }
                }

                // USSD & Hotline Quick Action Row (Crisply aligned single-line pills)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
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
                                text = "USSD: ${provider.ussdCode}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                                color = visual.accent,
                                maxLines = 1,
                                softWrap = false
                            )
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = "Copy USSD ${provider.ussdCode}",
                                tint = visual.accent,
                                modifier = Modifier.size(13.dp)
                            )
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
                                contentDescription = "Call ${provider.contacts.hotline}",
                                tint = ext.emergencyAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isBangla) {
                                    "হটলাইন: ${provider.contacts.hotline}"
                                } else {
                                    "Hotline: ${provider.contacts.hotline}"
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
                                "${formatStatCount(provider.quickLinks.size, true)}টি সেবা"
                            } else {
                                "${provider.quickLinks.size} Services"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }

                // Preview of key service titles inside provider
                if (provider.quickLinks.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        provider.quickLinks.take(3).forEach { link ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.8.dp, ext.cardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = mfsQuickLinkIcon(link.icon),
                                        contentDescription = null,
                                        tint = visual.accent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (isBangla) link.titleBn else link.titleEn,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onSelectProvider,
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
                        text = if (isBangla) "সকল ${provider.provider} সেবা, চার্জ ও নির্দেশিকা দেখুন" else "View All ${provider.provider} Services & Charges",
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
fun LazyListScope.renderMfsProviderDetail(
    provider: MfsServiceProvider,
    precomputedMemo: MfsProviderDetailMemo? = null,
    query: String,
    isBangla: Boolean,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit,
    onDialNumber: (String) -> Unit,
    onCopyText: (label: String, text: String) -> Unit,
    onSendEmail: (String) -> Unit
) {
    val visual = mfsBrandVisual(provider.serviceId)

    // 1. Hero Header Card with USSD, Hotline, Email & Website
    item(key = "mfs_detail_hero_${provider.serviceId}", contentType = "mfs_detail_hero") {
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
                .testTag("mfs_detail_hero_${provider.serviceId}")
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
                        MfsProviderLogoBadge(provider = provider, size = 56.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBangla) provider.nameBn else provider.nameEn,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 18.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isBangla) provider.nameEn else provider.provider,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (provider.is247) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ext.softMintBg,
                                    border = BorderStroke(0.6.dp, ext.verifiedText.copy(alpha = 0.28f))
                                ) {
                                    Text(
                                        text = if (isBangla) "২৪/৭ গ্রাহক সেবা সচল" else "24/7 Customer Support Active",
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
                            modifier = Modifier.testTag("mfs_detail_pin_${provider.serviceId}")
                        ) {
                            Icon(
                                imageVector = if (isPinned) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                contentDescription = if (isPinned) "Unpin" else "Pin",
                                tint = if (isPinned) ext.amberText else ext.textMuted
                            )
                        }
                    }

                    // Primary USSD & Hotline Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onCopyText("USSD (${provider.provider})", provider.ussdCode) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, visual.accent.copy(alpha = 0.45f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = visual.accent),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("mfs_detail_ussd_${provider.serviceId}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Dialpad,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "USSD ${provider.ussdCode}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = { onDialNumber(provider.contacts.hotline) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = visual.gradEnd,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("mfs_detail_hotline_${provider.serviceId}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalPhone,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isBangla) "কল ${provider.contacts.hotline}" else "Call ${provider.contacts.hotline}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Contacts Details Panel (Alt Phones, Email, Official Website)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mfs_contacts_card_${provider.serviceId}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isBangla) "যোগাযোগ ও অফিসিয়াল মাধ্যম" else "Official Contacts",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                                color = visual.accent
                            )
                            HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.6.dp)

                            provider.contacts.altPhone.forEachIndexed { idx, phone ->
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
                                        text = if (isBangla) "বিকল্প ফোন: $phone" else "Alt Phone: $phone",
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
                                            .testTag("mfs_alt_phone_${provider.serviceId}_$idx")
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

                            if (provider.contacts.email.isNotBlank()) {
                                Surface(
                                    onClick = { onSendEmail(provider.contacts.email) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(0.8.dp, ext.cardBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("mfs_email_${provider.serviceId}")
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
                                            text = provider.contacts.email,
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

                            if (provider.contacts.website.isNotBlank()) {
                                Surface(
                                    onClick = {
                                        onOpenUrl(
                                            if (isBangla) provider.nameBn else provider.nameEn,
                                            provider.contacts.website
                                        )
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(0.8.dp, ext.cardBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("mfs_detail_website_${provider.serviceId}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Language,
                                            contentDescription = null,
                                            tint = ext.verifiedText,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = provider.contacts.website,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                                            color = ext.verifiedText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = "Open website",
                                            tint = ext.verifiedText,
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

    // 1B. Prominent Official Website Warning Card
    item(key = "mfs_detail_warning_${provider.serviceId}", contentType = "mfs_official_warning_banner") {
        MfsOfficialWarningBanner(
            isBangla = isBangla,
            testTag = "mfs_detail_warning_${provider.serviceId}",
            providerWebsite = provider.contacts.website,
            accent = visual.accent,
            onVisitOfficialWebsite = if (provider.contacts.website.isNotBlank()) {
                {
                    onOpenUrl(
                        if (isBangla) provider.nameBn else provider.nameEn,
                        provider.contacts.website
                    )
                }
            } else {
                null
            }
        )
    }

    // 2. Quick Links / Categorized Services
    val filteredLinks = precomputedMemo?.filteredLinks ?: if (query.isBlank()) {
        provider.quickLinks
    } else {
        val q = query.trim().lowercase()
        provider.quickLinks.filter {
            it.titleBn.lowercase().contains(q) ||
                it.titleEn.lowercase().contains(q) ||
                it.descBn.lowercase().contains(q) ||
                it.url.lowercase().contains(q)
        }
    }

    item(key = "mfs_links_header_${provider.serviceId}", contentType = "mfs_section_header") {
        HomeSectionHeader(
            title = if (isBangla) "সেবা ও গুরুত্বপূর্ণ লিংক" else "Services & Official Quick Links",
            subtitle = if (isBangla) "অফিসিয়াল পোর্টাল, চার্জ ক্যালকুলেটর, লোকেটর ও সহায়তা" else "Official portals, calculators, locators & support",
            icon = Icons.Rounded.Language,
            colorKey = visual.colorKey,
            countText = if (isBangla) "${formatStatCount(filteredLinks.size, true)}টি" else "${filteredLinks.size}"
        )
    }

    items(
        items = filteredLinks,
        key = { "mfs_link_${it.id}" },
        contentType = { "mfs_quick_link_card" }
    ) { link ->
        MfsQuickLinkCard(
            link = link,
            visual = visual,
            isBangla = isBangla,
            onOpenUrl = {
                onOpenUrl(
                    if (isBangla) "${provider.provider} — ${link.titleBn}" else "${provider.provider} — ${link.titleEn}",
                    link.url
                )
            }
        )
    }

    // 3. Charges Summary Section
    if (provider.chargesSummaryBn.isNotEmpty()) {
        item(key = "mfs_charges_${provider.serviceId}", contentType = "mfs_charges_card") {
            val ext = LocalGovBdColors.current
            val surfaceColor = MaterialTheme.colorScheme.surface
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surfaceColor),
                border = BorderStroke(1.dp, visual.accent.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mfs_charges_card_${provider.serviceId}")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Payments,
                            contentDescription = null,
                            tint = visual.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isBangla) "চার্জ ও ফি সারসংক্ষেপ" else "Charges Summary",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.6.dp)
                    provider.chargesSummaryBn.forEach { entry ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(0.8.dp, ext.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isBangla) entry.labelBn else entry.labelEn,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                                    color = visual.accent
                                )
                                Text(
                                    text = entry.valueBn,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // 4. Limits Summary Section
    if (provider.limitsSummaryBn.isNotEmpty()) {
        item(key = "mfs_limits_${provider.serviceId}", contentType = "mfs_limits_card") {
            val ext = LocalGovBdColors.current
            val surfaceColor = MaterialTheme.colorScheme.surface
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surfaceColor),
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mfs_limits_card_${provider.serviceId}")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = null,
                            tint = ext.brandPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isBangla) "লেনদেনের সীমা (লিমিট)" else "Transaction Limits Summary",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.6.dp)
                    provider.limitsSummaryBn.forEach { entry ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(0.8.dp, ext.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isBangla) entry.labelBn else entry.labelEn,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                                    color = ext.brandPrimary
                                )
                                Text(
                                    text = entry.valueBn,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // 5. Quick Guides Section
    if (provider.quickGuidesBn.isNotEmpty()) {
        item(key = "mfs_guides_header_${provider.serviceId}", contentType = "mfs_section_header") {
            HomeSectionHeader(
                title = if (isBangla) "জরুরি নির্দেশিকা ও নিরাপত্তা" else "Quick Guides & Safety",
                icon = Icons.Rounded.VerifiedUser,
                colorKey = "amber"
            )
        }
        items(
            count = provider.quickGuidesBn.size,
            key = { "mfs_guide_${provider.serviceId}_$it" },
            contentType = { "mfs_guide_card" }
        ) { idx ->
            val ext = LocalGovBdColors.current
            val surfaceColor = MaterialTheme.colorScheme.surface
            val guide = provider.quickGuidesBn[idx]
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surfaceColor),
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mfs_guide_${provider.serviceId}_$idx")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = ext.amberText,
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
                                color = ext.amberBg,
                                modifier = Modifier.size(22.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = formatStatCount(sIdx + 1, isBangla),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                        color = ext.amberText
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
                }
            }
        }
    }

    // 6. Disclaimer & Tags Footer
    item(key = "mfs_disclaimer_${provider.serviceId}", contentType = "mfs_disclaimer_card") {
        val ext = LocalGovBdColors.current
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ext.amberBg.copy(alpha = if (ext.isDark) 0.45f else 0.7f),
            border = BorderStroke(1.dp, ext.amberText.copy(alpha = 0.28f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("mfs_disclaimer_${provider.serviceId}")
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
                        text = if (isBangla) "সতর্কতা ও তথ্যসূত্র" else "Notice & Source Verification",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                        color = ext.amberText
                    )
                }
                Text(
                    text = provider.disclaimerBn,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Justify
                )
                if (provider.tags.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        provider.tags.forEach { tag ->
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
}

@Composable
private fun MfsQuickLinkCard(
    link: MfsQuickLink,
    visual: MfsBrandVisual,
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
            .testTag("mfs_quick_link_${link.id}")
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
                    imageVector = mfsQuickLinkIcon(link.icon),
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
internal fun MfsOfficialWarningBanner(
    isBangla: Boolean,
    testTag: String,
    providerWebsite: String = "",
    accent: Color? = null,
    onVisitOfficialWebsite: (() -> Unit)? = null
) {
    val ext = LocalGovBdColors.current
    val highlight = accent ?: ext.amberText
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ext.amberBg.copy(alpha = if (ext.isDark) 0.55f else 0.85f),
        border = BorderStroke(1.2.dp, ext.amberText.copy(alpha = 0.45f)),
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = ext.amberText.copy(alpha = 0.16f),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = ext.amberText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = if (isBangla) "গুরুত্বপূর্ণ সতর্কবার্তা" else "Important Notice",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                    color = ext.amberText
                )
            }
            Text(
                text = if (isBangla) {
                    "যেকোনো সেবা, চার্জ বা লেনদেন সম্পর্কে বিস্তারিত ও নির্ভুলভাবে জানতে অনুগ্রহ করে সংশ্লিষ্ট কোম্পানির অফিশিয়াল ওয়েবসাইট ভিজিট করুন।"
                } else {
                    "For accurate and up-to-date details on any service, fee, or transaction, please visit the respective company's official website."
                },
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Normal,
                    lineHeight = 19.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Justify
            )
            if (onVisitOfficialWebsite != null && providerWebsite.isNotBlank()) {
                OutlinedButton(
                    onClick = onVisitOfficialWebsite,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, highlight.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = highlight),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBangla) "অফিশিয়াল ওয়েবসাইট ভিজিট করুন" else "Visit Official Website",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
