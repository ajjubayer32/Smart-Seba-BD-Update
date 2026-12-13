package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ForceAgencyItem
import com.example.model.OrganizationLink
import com.example.model.WebsiteLinkType
import com.example.ui.GovBdUiState
import com.example.ui.components.OrganizationLogoView
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.formatStatCount
import com.example.ui.components.isLikelyGovtEntity
import com.example.ui.theme.LocalGovBdColors

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
fun LazyListScope.renderForceOrganizationDetail(
    force: ForceAgencyItem,
    uiState: GovBdUiState,
    isBangla: Boolean,
    isPinned: Boolean,
    onTogglePin: (String) -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit,
    onSelectUnit: (ForceAgencyItem) -> Unit
) {
    val forcePinId = "force_${force.id}"
    val displayLinks = force.links.ifEmpty {
        listOf(
            OrganizationLink(
                titleBn = force.nameBn,
                titleEn = force.nameEn,
                url = force.website,
                type = WebsiteLinkType.OFFICIAL_WEBSITE
            )
        )
    }
    val relatedUnits = force.relatedUnitIds.mapNotNull { unitId ->
        uiState.forcesAgencies.firstOrNull { it.id == unitId }
    }

    item(key = "org_detail_hero_${force.id}", contentType = "org_detail_hero") {
        OrganizationDetailHeroCard(
            force = force,
            isBangla = isBangla,
            isPinned = isPinned,
            linkCount = displayLinks.size,
            unitCount = relatedUnits.size,
            onTogglePin = { onTogglePin(forcePinId) }
        )
    }

    item(key = "org_detail_links_header_${force.id}", contentType = "detail_section_label") {
        DetailSectionLabel(
            title = if (isBangla) {
                "অফিসিয়াল ওয়েবসাইট ও পোর্টাল (${formatStatCount(displayLinks.size, true)})"
            } else {
                "Official Websites & Portals (${displayLinks.size})"
            }
        )
    }

    itemsIndexed(
        items = displayLinks,
        key = { idx, link -> "org_detail_link_${force.id}_${idx}_${link.url}" },
        contentType = { _, _ -> "org_typed_link_card" }
    ) { idx, link ->
        OrganizationTypedLinkCard(
            link = link,
            index = idx,
            isBangla = isBangla,
            onOpen = {
                val label = if (isBangla) "${force.nameBn} — ${link.titleBn}" else "${force.nameEn} — ${link.titleEn}"
                onOpenUrl(label, link.url)
            }
        )
    }

    if (relatedUnits.isNotEmpty()) {
        item(key = "org_detail_units_header_${force.id}", contentType = "detail_section_label") {
            DetailSectionLabel(
                title = if (isBangla) {
                    "বিশেষায়িত ইউনিট ও অধীনস্থ বিভাগ (${formatStatCount(relatedUnits.size, true)})"
                } else {
                    "Specialized Units & Departments (${relatedUnits.size})"
                },
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(
            items = relatedUnits,
            key = { unit -> "org_detail_unit_${force.id}_${unit.id}" },
            contentType = { "related_unit_row_card" }
        ) { unit ->
            val unitPinId = "force_${unit.id}"
            RelatedUnitRowCard(
                unit = unit,
                isBangla = isBangla,
                isPinned = unitPinId in uiState.pinnedIdsSet,
                onSelectUnit = { onSelectUnit(unit) },
                onTogglePin = { onTogglePin(unitPinId) },
                onOpenWebsite = {
                    onOpenUrl(if (isBangla) unit.nameBn else unit.nameEn, unit.website)
                }
            )
        }
    }

    item(key = "org_detail_source_ref_${force.id}", contentType = "org_data_source_ref") {
        OrganizationDataSourceRefCard(
            uiState = uiState,
            isBangla = isBangla,
            onOpenSource = {
                onOpenUrl("Bangladesh National Portal", uiState.appInfo?.primarySource ?: "https://bangladesh.gov.bd")
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OrganizationDetailHeroCard(
    force: ForceAgencyItem,
    isBangla: Boolean,
    isPinned: Boolean,
    linkCount: Int,
    unitCount: Int,
    onTogglePin: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val style = categoryColorStyle("indigo")
    val primaryTitle = if (isBangla) force.nameBn else force.nameEn
    val secondaryTitle = if (isBangla) force.nameEn else force.nameBn
    val summary = if (isBangla) force.summaryBn else force.summaryEn
    val categoryLabel = if (isBangla) force.categoryBn else force.categoryEn
    val isGovt = isLikelyGovtEntity(force.website, "forces")

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("org_detail_hero_card_${force.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                OrganizationLogoView(
                    logoUrl = force.logoUrl,
                    fallbackIcon = Icons.Rounded.Shield,
                    colorKey = "indigo",
                    contentDescription = primaryTitle,
                    size = 56.dp,
                    isGovtEntity = isGovt,
                    itemId = "force_${force.id}",
                    portalUrl = force.website
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = style.circleBg
                    ) {
                        Text(
                            text = categoryLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Normal,
                                fontSize = 10.5.sp
                            ),
                            color = style.iconTint,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = primaryTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 17.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (secondaryTitle.isNotBlank() && secondaryTitle != primaryTitle) {
                        Text(
                            text = secondaryTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    onClick = onTogglePin,
                    shape = RoundedCornerShape(8.dp),
                    color = if (isPinned) ext.amberBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        1.dp,
                        if (isPinned) ext.amberText.copy(alpha = 0.45f) else ext.cardBorder
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("pin_btn_force_${force.id}")
                ) {
                    Box(
                        modifier = Modifier.size(38.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPinned) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                            contentDescription = if (isPinned) "Unpin" else "Pin",
                            tint = if (isPinned) ext.amberText else ext.textMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (summary.isNotBlank()) {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Justify
                )
            }

            HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.6.dp)

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ext.softMintBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = ext.verifiedText,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (isBangla) {
                                "${formatStatCount(linkCount, true)}টি সরকারি লিংক"
                            } else {
                                "$linkCount Official Links"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                            color = ext.verifiedText,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                if (unitCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = style.circleBg
                    ) {
                        Text(
                            text = if (isBangla) {
                                "${formatStatCount(unitCount, true)}টি বিশেষায়িত ইউনিট"
                            } else {
                                "$unitCount Specialized Units"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                            color = style.iconTint,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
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
private fun DetailSectionLabel(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp
        ),
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier.padding(top = 4.dp, bottom = 2.dp)
    )
}

@Composable
private fun OrganizationTypedLinkCard(
    link: OrganizationLink,
    index: Int,
    isBangla: Boolean,
    onOpen: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val badgeColorKey = when (link.type) {
        WebsiteLinkType.OFFICIAL_WEBSITE -> "blue"
        WebsiteLinkType.GOVERNMENT_PORTAL -> "teal"
        WebsiteLinkType.RECRUITMENT_JOIN -> "green"
        WebsiteLinkType.ONLINE_APPLICATION, WebsiteLinkType.E_SERVICE -> "indigo"
        WebsiteLinkType.EMERGENCY_SERVICE -> "red"
        else -> "amber"
    }
    val style = categoryColorStyle(badgeColorKey)
    val linkTitle = if (isBangla) link.titleBn else link.titleEn
    val typeLabel = if (isBangla) link.type.labelBn else link.type.labelEn

    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("org_link_card_$index")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(style.circleBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Language,
                    contentDescription = null,
                    tint = style.iconTint,
                    modifier = Modifier.size(19.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = style.circleBg,
                    modifier = Modifier.testTag("org_link_type_badge_$index")
                ) {
                    Text(
                        text = typeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 10.sp
                        ),
                        color = style.iconTint,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Text(
                    text = linkTitle,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = link.domainDisplay,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp
                    ),
                    color = ext.verifiedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                onClick = onOpen,
                shape = RoundedCornerShape(8.dp),
                color = ext.brandPrimary,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("org_link_open_$index")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isBangla) "ভিজিট" else "Visit",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = linkTitle,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RelatedUnitRowCard(
    unit: ForceAgencyItem,
    isBangla: Boolean,
    isPinned: Boolean,
    onSelectUnit: () -> Unit,
    onTogglePin: () -> Unit,
    onOpenWebsite: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    val title = if (isBangla) unit.nameBn else unit.nameEn
    val summary = if (isBangla) unit.summaryBn else unit.summaryEn

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (isPinned) 1.5.dp else 1.dp,
            if (isPinned) ext.amberText.copy(alpha = 0.65f) else ext.cardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(
                onClick = onSelectUnit,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePin()
                }
            )
            .testTag("detail_unit_card_${unit.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OrganizationLogoView(
                logoUrl = unit.logoUrl,
                fallbackIcon = Icons.Rounded.Shield,
                colorKey = "indigo",
                contentDescription = title,
                size = 42.dp,
                isGovtEntity = true,
                itemId = "force_${unit.id}",
                portalUrl = unit.website
            )
            Spacer(modifier = Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Justify,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = unit.domainDisplay,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.verifiedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
                onClick = onOpenWebsite,
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("detail_unit_open_${unit.id}")
            ) {
                Box(
                    modifier = Modifier.padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = title,
                        tint = ext.brandPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OrganizationDataSourceRefCard(
    uiState: GovBdUiState,
    isBangla: Boolean,
    onOpenSource: () -> Unit
) {
    val ext = LocalGovBdColors.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    val refText = remember(uiState.appInfo, isBangla) {
        if (isBangla) {
            uiState.appInfo?.sourceDataRefBn
                ?: "সকল সরকারি তথ্যের জন্য বাংলাদেশ সরকারের অফিসিয়াল ওয়েবসাইট ও সংশ্লিষ্ট দপ্তরের পোর্টাল মূল উৎস হিসেবে ব্যবহৃত হয়েছে।"
        } else {
            uiState.appInfo?.sourceDataRefEn
                ?: "Official government websites and national portals serve as the primary verification reference."
        }
    }

    Card(
        onClick = { expanded = !expanded },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("org_detail_source_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isBangla) "তথ্যসূত্র ও যাচাই রেফারেন্স" else "Data Source & Verification Reference",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = refText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Justify
                    )
                    Surface(
                        onClick = onOpenSource,
                        shape = RoundedCornerShape(8.dp),
                        color = ext.softMintBg,
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "bangladesh.gov.bd",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Normal
                                ),
                                color = ext.verifiedText
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Open bangladesh.gov.bd",
                                tint = ext.verifiedText,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
