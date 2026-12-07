package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.LocalPhone
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ForceAgencyItem
import com.example.model.HomeOrgItem
import com.example.ui.components.BdGovtLogoEmblem
import com.example.ui.components.OrganizationLogoView
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.categoryIconByKey
import com.example.ui.components.formatStatCount
import com.example.ui.components.isLikelyGovtEntity
import com.example.ui.theme.LocalGovBdColors

data class QuickAccessJumpItem(
    val id: String,
    val labelBn: String,
    val labelEn: String,
    val icon: ImageVector,
    val colorKey: String,
    val onClick: () -> Unit
)

@Composable
fun HomeQuickAccessStrip(
    isBangla: Boolean,
    items: List<QuickAccessJumpItem>,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("home_quick_access_strip"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { entry ->
            val style = categoryColorStyle(entry.colorKey)
            Surface(
                onClick = entry.onClick,
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("quick_access_${entry.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(style.circleBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = entry.icon,
                            contentDescription = null,
                            tint = style.iconTint,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = if (isBangla) entry.labelBn else entry.labelEn,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
fun HomeUnifiedListPanel(
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = LocalGovBdColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor ?: ext.cardBorder),
        shadowElevation = if (ext.isDark) 0.dp else 1.5.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
fun HomePopularHorizontalStrip(
    portals: List<PopularPortalSpec>,
    isBangla: Boolean,
    onOpenUrl: (title: String, url: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("home_popular_strip"),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        portals.forEach { portal ->
            val title = if (isBangla) portal.titleBn else portal.titleEn
            val desc = if (isBangla) portal.descBn else portal.descEn
            val style = categoryColorStyle(portal.colorKey)
            val topTint = if (ext.isDark) style.circleBg else style.chipBg
            Surface(
                onClick = { onOpenUrl(title, portal.url) },
                shape = RoundedCornerShape(14.dp),
                color = Color.Transparent,
                border = BorderStroke(
                    1.dp,
                    style.iconTint.copy(alpha = if (ext.isDark) 0.36f else 0.26f)
                ),
                shadowElevation = if (ext.isDark) 0.dp else 2.dp,
                modifier = Modifier
                    .width(204.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("home_pop_row_${portal.id}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(topTint, MaterialTheme.colorScheme.surface)
                            )
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.5.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(style.iconGradStart, style.iconGradEnd)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.padding(11.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            OrganizationLogoView(
                                logoUrl = "",
                                fallbackIcon = categoryIconByKey(portal.iconKey),
                                colorKey = portal.colorKey,
                                contentDescription = title,
                                size = 36.dp,
                                isGovtEntity = true,
                                itemId = portal.id,
                                portalUrl = portal.url
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        lineHeight = 16.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = RoundedCornerShape(5.dp),
                                    color = ext.verifiedText.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = portal.domainDisplay,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = ext.verifiedText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeCitizenCompactPanel(
    items: List<HomeTileSpec>,
    isBangla: Boolean,
    gridCols: Int,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val greenAccent = categoryColorStyle("green").iconTint
    val rows = items.chunked(gridCols)
    HomeUnifiedListPanel(
        modifier = modifier.testTag("home_citizen_compact_panel"),
        borderColor = greenAccent.copy(alpha = if (ext.isDark) 0.32f else 0.24f)
    ) {
        rows.forEachIndexed { rIdx, rowItems ->
            if (rIdx > 0) {
                HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.75f), thickness = 0.7.dp)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
            ) {
                rowItems.forEachIndexed { cIdx, spec ->
                    if (cIdx > 0) {
                        VerticalDivider(
                            color = ext.cardBorder.copy(alpha = 0.75f),
                            thickness = 0.7.dp,
                            modifier = Modifier.fillMaxHeight()
                        )
                    }
                    val style = categoryColorStyle(spec.colorKey)
                    val title = if (isBangla) spec.titleBn else spec.titleEn
                    val subtitle = if (isBangla) spec.subtitleBn else spec.subtitleEn
                    val cellWash = if (ext.isDark) style.circleBg.copy(alpha = 0.45f) else style.chipBg.copy(alpha = 0.72f)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(cellWash)
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = spec.onClick)
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                            .testTag("home_tile_${spec.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        val cellUrl = spec.portalUrl
                        if (!cellUrl.isNullOrBlank()) {
                            OrganizationLogoView(
                                logoUrl = "",
                                fallbackIcon = categoryIconByKey(spec.iconKey),
                                colorKey = spec.colorKey,
                                contentDescription = title,
                                size = 36.dp,
                                isGovtEntity = true,
                                itemId = spec.id,
                                portalUrl = cellUrl
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(style.iconGradStart, style.iconGradEnd)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = categoryIconByKey(spec.iconKey),
                                    contentDescription = title,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp,
                                    lineHeight = 16.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!subtitle.isNullOrBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                repeat(gridCols - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeForcesPreviewGrid(
    forces: List<ForceAgencyItem>,
    isBangla: Boolean,
    pinnedIdsSet: Set<String>,
    gridCols: Int,
    onOpenDetail: (ForceAgencyItem) -> Unit,
    onTogglePin: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    val indigoStyle = categoryColorStyle("indigo")
    val cols = if (gridCols >= 3) 4 else 2
    val rows = forces.chunked(cols)

    HomeUnifiedListPanel(
        modifier = modifier.testTag("home_forces_preview_panel"),
        borderColor = indigoStyle.iconTint.copy(alpha = if (ext.isDark) 0.34f else 0.24f)
    ) {
        rows.forEachIndexed { rIdx, rowForces ->
            if (rIdx > 0) {
                HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.75f), thickness = 0.7.dp)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
            ) {
                rowForces.forEachIndexed { cIdx, force ->
                    if (cIdx > 0) {
                        VerticalDivider(
                            color = ext.cardBorder.copy(alpha = 0.75f),
                            thickness = 0.7.dp,
                            modifier = Modifier.fillMaxHeight()
                        )
                    }
                    val pinId = "force_${force.id}"
                    val isPinned = pinId in pinnedIdsSet
                    val title = if (isBangla) force.nameBn else force.nameEn
                    val linksCount = force.links.size.coerceAtLeast(1)
                    val unitsCount = force.relatedUnitIds.size
                    val metaText = when {
                        unitsCount > 0 && isBangla -> "${formatStatCount(unitsCount, true)} ইউনিট"
                        unitsCount > 0 -> "$unitsCount units"
                        isBangla -> "${formatStatCount(linksCount, true)} পোর্টাল"
                        else -> "$linksCount portals"
                    }
                    val topTint = if (ext.isDark) indigoStyle.circleBg.copy(alpha = 0.55f) else indigoStyle.chipBg

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(topTint, MaterialTheme.colorScheme.surface)
                                )
                            )
                            .combinedClickable(
                                onClick = { onOpenDetail(force) },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onTogglePin(pinId)
                                }
                            )
                            .padding(horizontal = 10.dp, vertical = 12.dp)
                            .testTag("home_force_row_${force.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, indigoStyle.iconTint.copy(alpha = 0.22f)),
                            shadowElevation = if (ext.isDark) 0.dp else 1.5.dp,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                                OrganizationLogoView(
                                    logoUrl = force.logoUrl,
                                    fallbackIcon = Icons.Rounded.Shield,
                                    colorKey = "indigo",
                                    contentDescription = title,
                                    size = 44.dp,
                                    isGovtEntity = isLikelyGovtEntity(force.website, "forces"),
                                    itemId = pinId,
                                    portalUrl = force.website
                                )
                            }
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                lineHeight = 16.sp
                            ),
                            color = if (isPinned) ext.amberText else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = indigoStyle.circleBg,
                            border = BorderStroke(1.dp, indigoStyle.iconTint.copy(alpha = 0.20f))
                        ) {
                            Text(
                                text = metaText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = indigoStyle.iconTint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                            )
                        }
                    }
                }
                repeat(cols - rowForces.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeBankUnifiedRow(
    item: HomeOrgItem,
    isBangla: Boolean,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onOpenPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val blueStyle = categoryColorStyle("blue")
    val haptic = LocalHapticFeedback.current
    val title = if (isBangla) item.nameBn else item.nameEn

    Row(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .combinedClickable(
                onClick = onOpenPortal,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePin()
                }
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("bank_card_${item.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = blueStyle.chipBg,
            border = BorderStroke(1.dp, blueStyle.iconTint.copy(alpha = 0.20f)),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(2.dp)) {
                OrganizationLogoView(
                    logoUrl = item.logoUrl,
                    fallbackIcon = Icons.Rounded.AccountBalance,
                    colorKey = "blue",
                    contentDescription = title,
                    size = 38.dp,
                    isGovtEntity = true,
                    itemId = item.id,
                    portalUrl = item.url
                )
            }
        }

        Spacer(modifier = Modifier.width(11.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.domainDisplay,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.5.sp
                ),
                color = ext.verifiedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        IconButton(
            onClick = onTogglePin,
            modifier = Modifier
                .size(40.dp)
                .testTag("pin_btn_${item.id}")
        ) {
            Icon(
                imageVector = if (isPinned) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                contentDescription = if (isPinned) "Unpin" else "Pin",
                tint = if (isPinned) ext.amberText else ext.textMuted,
                modifier = Modifier.size(18.dp)
            )
        }

        Surface(
            onClick = onOpenPortal,
            shape = RoundedCornerShape(9.dp),
            color = blueStyle.circleBg,
            modifier = Modifier
                .size(34.dp)
                .testTag("bank_open_${item.id}")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = title,
                    tint = blueStyle.iconTint,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun HomePoliceUnitsChipsStrip(
    units: List<ForceAgencyItem>,
    isBangla: Boolean,
    onOpenDetail: (ForceAgencyItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val indigoStyle = categoryColorStyle("indigo")
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("home_police_law_chips_strip"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        units.forEach { unit ->
            val title = if (isBangla) unit.nameBn else unit.nameEn
            Surface(
                onClick = { onOpenDetail(unit) },
                shape = RoundedCornerShape(12.dp),
                color = if (ext.isDark) indigoStyle.circleBg else indigoStyle.chipBg,
                border = BorderStroke(1.dp, indigoStyle.iconTint.copy(alpha = if (ext.isDark) 0.34f else 0.24f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("home_tile_pol_unit_${unit.id}")
            ) {
                Row(
                    modifier = Modifier.padding(start = 8.dp, end = 11.dp, top = 7.dp, bottom = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OrganizationLogoView(
                        logoUrl = unit.logoUrl,
                        fallbackIcon = Icons.Rounded.Shield,
                        colorKey = "indigo",
                        contentDescription = title,
                        size = 28.dp,
                        isGovtEntity = isLikelyGovtEntity(unit.website, "forces"),
                        itemId = "force_${unit.id}",
                        portalUrl = unit.website
                    )
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = unit.domainDisplay,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.5.sp
                            ),
                            color = ext.verifiedText,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeDirectoryListRow(
    title: String,
    subtitle: String? = null,
    badgeText: String? = null,
    icon: ImageVector,
    colorKey: String,
    isPhoneAction: Boolean = false,
    itemId: String = "",
    portalUrl: String = "",
    useLogoView: Boolean = false,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val style = categoryColorStyle(colorKey)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (useLogoView) {
            OrganizationLogoView(
                logoUrl = "",
                fallbackIcon = icon,
                colorKey = colorKey,
                contentDescription = title,
                size = 38.dp,
                isGovtEntity = true,
                itemId = itemId,
                portalUrl = portalUrl
            )
        } else {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(style.iconGradStart, style.iconGradEnd)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(11.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    lineHeight = 17.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (!badgeText.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(7.dp),
                color = if (isPhoneAction) ext.emergencyBg else style.circleBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isPhoneAction) {
                        Icon(
                            imageVector = Icons.Rounded.LocalPhone,
                            contentDescription = null,
                            tint = ext.emergencyAccent,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp
                        ),
                        color = if (isPhoneAction) ext.emergencyAccent else style.iconTint,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeForceDirectoryRow(
    force: ForceAgencyItem,
    isBangla: Boolean,
    isPinned: Boolean,
    onOpenDetail: () -> Unit,
    onOpenOfficialUrl: () -> Unit,
    onTogglePin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    val style = categoryColorStyle("indigo")
    val title = if (isBangla) force.nameBn else force.nameEn
    val linksCount = force.links.size.coerceAtLeast(1)
    val unitsCount = force.relatedUnitIds.size

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (isPinned) 1.5.dp else 1.dp,
            if (isPinned) ext.amberText.copy(alpha = 0.65f) else ext.cardBorder
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(
                onClick = onOpenDetail,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePin()
                }
            )
            .testTag("home_force_row_${force.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OrganizationLogoView(
                logoUrl = force.logoUrl,
                fallbackIcon = Icons.Rounded.Shield,
                colorKey = "indigo",
                contentDescription = title,
                size = 42.dp,
                isGovtEntity = isLikelyGovtEntity(force.website, "forces"),
                itemId = "force_${force.id}",
                portalUrl = force.website
            )

            Spacer(modifier = Modifier.width(11.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isBangla) force.summaryBn else force.summaryEn,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = force.domainDisplay,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.5.sp
                        ),
                        color = ext.verifiedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (unitsCount > 0) {
                        Text(
                            text = if (isBangla) {
                                "• ${formatStatCount(unitsCount, true)} ইউনিট"
                            } else {
                                "• $unitsCount units"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.5.sp
                            ),
                            color = style.iconTint,
                            maxLines = 1,
                            softWrap = false
                        )
                    } else if (linksCount > 1) {
                        Text(
                            text = if (isBangla) {
                                "• ${formatStatCount(linksCount, true)} পোর্টাল"
                            } else {
                                "• $linksCount links"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.5.sp
                            ),
                            color = style.iconTint,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Surface(
                onClick = onOpenOfficialUrl,
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("home_force_open_${force.id}")
            ) {
                Box(
                    modifier = Modifier.padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = title,
                        tint = ext.brandPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun HomeCompactServiceRow(
    title: String,
    description: String,
    domain: String,
    iconKey: String,
    colorKey: String,
    actionLabel: String,
    isPhoneAction: Boolean = false,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val style = categoryColorStyle(colorKey)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(style.circleBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIconByKey(iconKey),
                    contentDescription = title,
                    tint = style.iconTint,
                    modifier = Modifier.size(19.dp)
                )
            }

            Spacer(modifier = Modifier.width(11.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (domain.isNotBlank()) {
                    Text(
                        text = domain,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.5.sp
                        ),
                        color = if (isPhoneAction) style.iconTint else ext.verifiedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isPhoneAction) ext.emergencyBg else style.circleBg,
                border = BorderStroke(0.8.dp, ext.cardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isPhoneAction) {
                        Icon(
                            imageVector = Icons.Rounded.LocalPhone,
                            contentDescription = null,
                            tint = ext.emergencyAccent,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = if (isPhoneAction) ext.emergencyAccent else ext.brandPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
fun HomeMinimalSourceFooter(
    isBangla: Boolean,
    onOpenSource: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    Surface(
        onClick = onOpenSource,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_minimal_source_footer")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BdGovtLogoEmblem(size = 28.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBangla) {
                        "তথ্যসূত্র: bangladesh.gov.bd ও সংশ্লিষ্ট সরকারি পোর্টাল"
                    } else {
                        "Sources: bangladesh.gov.bd & official govt portals"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isBangla) {
                        "পাবলিক ডিরেক্টরি • বিস্তারিত উৎস সংস্থার পেজ ও সেটিংসে"
                    } else {
                        "Public directory • Full reference in Organization Detail & Settings"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = "Open bangladesh.gov.bd",
                tint = ext.brandPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
