package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DistrictPoliceGroup
import com.example.model.DivisionPoliceGroup
import com.example.model.MetropolitanPoliceUnit
import com.example.model.ThanaDirectoryData
import com.example.model.ThanaStationItem
import com.example.ui.components.OrganizationLogoView
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.formatStatCount
import com.example.ui.theme.LocalGovBdColors

@Immutable
data class ThanaDirectoryMemo(
    val visibleMetros: List<MetropolitanPoliceUnit>,
    val filteredMetroThanasById: Map<String, List<ThanaStationItem>>,
    val visibleDivisions: List<DivisionPoliceGroup>,
    val totalDistCount: Int,
    val totalUpzThanaCount: Int
)

@Composable
fun rememberThanaDirectoryMemo(
    thanaDirectory: ThanaDirectoryData?,
    query: String,
    selectedScopeKey: String,
    selectedDivisionKey: String
): ThanaDirectoryMemo? {
    val cleanQuery = remember(query) { query.trim() }
    return remember(thanaDirectory, cleanQuery, selectedScopeKey, selectedDivisionKey) {
        thanaDirectory?.let { dir ->
            val hasQuery = cleanQuery.isNotBlank()
            val showMetroSection = selectedScopeKey == "all" || selectedScopeKey == "metro"
            val showDistrictSection = selectedScopeKey == "all" || selectedScopeKey == "district"
            val divisionMatches: (String) -> Boolean = { divEn ->
                selectedDivisionKey == "all" || divEn.equals(selectedDivisionKey, ignoreCase = true)
            }

            val visibleMetros = if (!showMetroSection) {
                emptyList()
            } else {
                dir.metropolitanUnits.filter { unit ->
                    divisionMatches(unit.divisionEn) && matchesMetroQuery(unit, cleanQuery)
                }
            }

            val filteredMetroThanasById = buildMap(visibleMetros.size) {
                for (unit in visibleMetros) {
                    val thanas = if (!hasQuery ||
                        unit.nameBn.contains(cleanQuery, true) ||
                        unit.nameEn.contains(cleanQuery, true) ||
                        unit.code.contains(cleanQuery, true) ||
                        unit.districtBn.contains(cleanQuery, true) ||
                        unit.districtEn.contains(cleanQuery, true)
                    ) {
                        unit.thanas
                    } else {
                        unit.thanas.filter { matchesSingleThana(it, cleanQuery) }
                    }
                    put(unit.id, thanas)
                }
            }

            val visibleDivisions = if (!showDistrictSection) {
                emptyList()
            } else {
                dir.divisions
                    .filter { divisionMatches(it.divisionEn) }
                    .mapNotNull { div ->
                        val filteredDistricts = div.districts.mapNotNull { dist ->
                            filterDistrictByQuery(dist, cleanQuery)
                        }
                        if (filteredDistricts.isEmpty()) null else div.copy(districts = filteredDistricts)
                    }
            }

            ThanaDirectoryMemo(
                visibleMetros = visibleMetros,
                filteredMetroThanasById = filteredMetroThanasById,
                visibleDivisions = visibleDivisions,
                totalDistCount = visibleDivisions.sumOf { it.districts.size },
                totalUpzThanaCount = visibleDivisions.sumOf { d -> d.districts.sumOf { it.upazilaThanas.size } }
            )
        }
    }
}

fun LazyListScope.renderThanaDirectory(
    thanaDirectory: ThanaDirectoryData?,
    precomputedMemo: ThanaDirectoryMemo? = null,
    query: String,
    selectedScopeKey: String,
    onSelectScopeKey: (String) -> Unit,
    selectedDivisionKey: String,
    onSelectDivisionKey: (String) -> Unit,
    expandedMetroIds: Set<String>,
    onToggleMetroExpanded: (String) -> Unit,
    expandedDistrictIds: Set<String>,
    onToggleDistrictExpanded: (String) -> Unit,
    isBangla: Boolean,
    onOpenUrl: (title: String, url: String) -> Unit,
    onSendEmail: (String) -> Unit
) {
    if (thanaDirectory == null) {
        item(key = "thana_loading_empty", contentType = "thana_loading_empty") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, LocalGovBdColors.current.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isBangla) "থানা তালিকা লোড হচ্ছে..." else "Loading thana directory...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(20.dp)
                )
            }
        }
        return
    }

    val cleanQuery = query.trim()
    val hasQuery = cleanQuery.isNotBlank()

    item(key = "thana_overview_banner", contentType = "thana_overview_banner") {
        ThanaOverviewHeroCard(
            data = thanaDirectory,
            isBangla = isBangla
        )
    }

    item(key = "thana_missing_warning_card", contentType = "thana_missing_warning_card") {
        ThanaMissingWarningCard(
            reportEmail = thanaDirectory.reportEmail,
            isBangla = isBangla,
            onSendEmail = { onSendEmail(thanaDirectory.reportEmail) }
        )
    }

    item(key = "thana_scope_filters", contentType = "thana_scope_filters") {
        ThanaScopeFilterRow(
            data = thanaDirectory,
            selectedScopeKey = selectedScopeKey,
            onSelectScopeKey = onSelectScopeKey,
            isBangla = isBangla
        )
    }

    item(key = "thana_division_filters", contentType = "thana_division_filters") {
        ThanaDivisionFilterRow(
            data = thanaDirectory,
            selectedDivisionKey = selectedDivisionKey,
            onSelectDivisionKey = onSelectDivisionKey,
            isBangla = isBangla
        )
    }

    val visibleMetros = precomputedMemo?.visibleMetros ?: run {
        val showMetroSection = selectedScopeKey == "all" || selectedScopeKey == "metro"
        if (!showMetroSection) {
            emptyList()
        } else {
            thanaDirectory.metropolitanUnits.filter { unit ->
                (selectedDivisionKey == "all" || unit.divisionEn.equals(selectedDivisionKey, ignoreCase = true)) &&
                    matchesMetroQuery(unit, cleanQuery)
            }
        }
    }

    val visibleDivisions = precomputedMemo?.visibleDivisions ?: run {
        val showDistrictSection = selectedScopeKey == "all" || selectedScopeKey == "district"
        if (!showDistrictSection) {
            emptyList()
        } else {
            thanaDirectory.divisions
                .filter { selectedDivisionKey == "all" || it.divisionEn.equals(selectedDivisionKey, ignoreCase = true) }
                .mapNotNull { div ->
                    val filteredDistricts = div.districts.mapNotNull { dist ->
                        filterDistrictByQuery(dist, cleanQuery)
                    }
                    if (filteredDistricts.isEmpty()) null else div.copy(districts = filteredDistricts)
                }
        }
    }

    if (visibleMetros.isEmpty() && visibleDivisions.isEmpty()) {
        item(key = "thana_empty_result", contentType = "thana_empty_result") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, LocalGovBdColors.current.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("thana_empty_state")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isBangla) {
                            "এই অনুসন্ধানে কোনো থানা বা পুলিশ ইউনিট পাওয়া যায়নি"
                        } else {
                            "No matching police stations or units found"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        return
    }

    if (visibleMetros.isNotEmpty()) {
        item(key = "thana_metro_section_hdr", contentType = "thana_section_hdr") {
            ThanaSectionHeader(
                title = if (isBangla) "সকল মেট্রোপলিটন পুলিশ" else "All Metropolitan Police",
                subtitle = if (isBangla) {
                    "দেশের ৮টি মেট্রোপলিটন পুলিশের নিজস্ব লোগো, অফিসিয়াল ওয়েবসাইট ও থানাসমূহ"
                } else {
                    "8 Metropolitan Police units with official logos, verified portals & thanas"
                },
                countText = if (isBangla) {
                    "${formatStatCount(visibleMetros.size, true)}টি ইউনিট"
                } else {
                    "${visibleMetros.size} Units"
                },
                colorKey = "indigo",
                isMetro = true
            )
        }

        items(
            items = visibleMetros,
            key = { "thana_metro_${it.id}" },
            contentType = { "thana_metro_card" }
        ) { unit ->
            val filteredThanas = precomputedMemo?.filteredMetroThanasById?.get(unit.id) ?: if (!hasQuery ||
                unit.nameBn.contains(cleanQuery, true) ||
                unit.nameEn.contains(cleanQuery, true) ||
                unit.code.contains(cleanQuery, true) ||
                unit.districtBn.contains(cleanQuery, true) ||
                unit.districtEn.contains(cleanQuery, true)
            ) {
                unit.thanas
            } else {
                unit.thanas.filter { matchesSingleThana(it, cleanQuery) }
            }
            val expanded = hasQuery || unit.id in expandedMetroIds
            MetropolitanPoliceCard(
                unit = unit,
                visibleThanas = filteredThanas,
                expanded = expanded,
                onToggleExpand = { onToggleMetroExpanded(unit.id) },
                isBangla = isBangla,
                onOpenWebsite = {
                    onOpenUrl(if (isBangla) unit.nameBn else unit.nameEn, unit.website)
                }
            )
        }
    }

    if (visibleDivisions.isNotEmpty()) {
        val totalDistCount = precomputedMemo?.totalDistCount ?: visibleDivisions.sumOf { it.districts.size }
        val totalUpzThanaCount = precomputedMemo?.totalUpzThanaCount ?: visibleDivisions.sumOf { d -> d.districts.sumOf { it.upazilaThanas.size } }
        item(key = "thana_district_section_hdr", contentType = "thana_section_hdr") {
            ThanaSectionHeader(
                title = if (isBangla) "জেলা পুলিশ ও উপজেলা থানা" else "District Police & Upazila Thanas",
                subtitle = if (isBangla) {
                    "৬৪ জেলার থানাসমূহ — ভেরিফায়েড জেলা পুলিশ পোর্টাল সহ (একক থানার আলাদা ওয়েবসাইট নেই)"
                } else {
                    "District & upazila police stations across 64 districts with verified SP portals"
                },
                countText = if (isBangla) {
                    "${formatStatCount(totalDistCount, true)} জেলা • ${formatStatCount(totalUpzThanaCount, true)} থানা"
                } else {
                    "$totalDistCount Districts • $totalUpzThanaCount Thanas"
                },
                colorKey = "cyan",
                isMetro = false
            )
        }

        visibleDivisions.forEach { division ->
            item(key = "thana_div_hdr_${division.divisionEn}", contentType = "thana_div_hdr") {
                DivisionDividerHeader(
                    divisionBn = division.divisionBn,
                    divisionEn = division.divisionEn,
                    districtCount = division.districts.size,
                    thanaCount = division.districts.sumOf { it.upazilaThanas.size },
                    isBangla = isBangla
                )
            }

            items(
                items = division.districts,
                key = { "thana_dist_${it.id}" },
                contentType = { "thana_district_card" }
            ) { dist ->
                val expanded = hasQuery || dist.id in expandedDistrictIds
                DistrictPoliceCard(
                    district = dist,
                    expanded = expanded,
                    onToggleExpand = { onToggleDistrictExpanded(dist.id) },
                    isBangla = isBangla,
                    onOpenDistrictPortal = { url ->
                        onOpenUrl(
                            if (isBangla) "${dist.districtBn} জেলা পুলিশ" else "${dist.districtEn} District Police",
                            url
                        )
                    }
                )
            }
        }
    }
}

private fun matchesSingleThana(thana: ThanaStationItem, query: String): Boolean {
    if (query.isBlank()) return true
    return thana.thanaBn.contains(query, ignoreCase = true) ||
        thana.thanaEn.contains(query, ignoreCase = true)
}

private fun matchesMetroQuery(unit: MetropolitanPoliceUnit, query: String): Boolean {
    if (query.isBlank()) return true
    return unit.nameBn.contains(query, true) ||
        unit.nameEn.contains(query, true) ||
        unit.code.contains(query, true) ||
        unit.districtBn.contains(query, true) ||
        unit.districtEn.contains(query, true) ||
        unit.divisionBn.contains(query, true) ||
        unit.divisionEn.contains(query, true) ||
        unit.thanas.any { matchesSingleThana(it, query) }
}

private fun filterDistrictByQuery(dist: DistrictPoliceGroup, query: String): DistrictPoliceGroup? {
    if (query.isBlank()) return dist
    val distMatch = dist.districtBn.contains(query, true) ||
        dist.districtEn.contains(query, true) ||
        dist.divisionBn.contains(query, true) ||
        dist.divisionEn.contains(query, true)
    if (distMatch) return dist
    val matchingUpz = dist.upazilaThanas.filter { matchesSingleThana(it, query) }
    return if (matchingUpz.isNotEmpty()) dist.copy(upazilaThanas = matchingUpz) else null
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ThanaOverviewHeroCard(
    data: ThanaDirectoryData,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    val cyanStyle = categoryColorStyle("cyan")
    val heroBrush = remember(ext.isDark) {
        Brush.linearGradient(
            colors = if (ext.isDark) {
                listOf(Color(0xFF0A2143), Color(0xFF0B3B48), Color(0xFF0D4A3A))
            } else {
                listOf(Color(0xFF0B2F6B), Color(0xFF0B5D6B), Color(0xFF006A4E))
            }
        )
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, cyanStyle.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("thana_hero_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(heroBrush)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OrganizationLogoView(
                    logoUrl = "",
                    fallbackIcon = Icons.Rounded.LocalPolice,
                    colorKey = "cyan",
                    contentDescription = if (isBangla) "বাংলাদেশ পুলিশ" else "Bangladesh Police",
                    size = 54.dp,
                    isGovtEntity = true,
                    itemId = "force_7",
                    portalUrl = "https://www.police.gov.bd/"
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isBangla) {
                            "বাংলাদেশ পুলিশ ও সকল থানার তালিকা"
                        } else {
                            "Bangladesh Police & Thana Directory"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 16.5.sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = if (isBangla) {
                            "৮টি মেট্রোপলিটন পুলিশ ইউনিটের নিজস্ব লোগো, অফিসিয়াল ওয়েবসাইট ও ৬৪ জেলার থানাসমূহ"
                        } else {
                            "8 Metropolitan Police units with emblems, portals & 64 districts' police stations"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f),
                        textAlign = TextAlign.Justify
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    if (isBangla) "${formatStatCount(data.totalMetropolitanUnits, true)} মেট্রোপলিটন" else "${data.totalMetropolitanUnits} Metro Units",
                    if (isBangla) "${formatStatCount(data.totalDistricts, true)} জেলা" else "${data.totalDistricts} Districts",
                    if (isBangla) "${formatStatCount(data.totalThanas, true)} থানা" else "${data.totalThanas} Thanas",
                    if (isBangla) "${formatStatCount(data.totalDivisions, true)} বিভাগ" else "${data.totalDivisions} Divisions"
                ).forEach { badge ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.28f))
                    ) {
                        Text(
                            text = badge,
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

@Composable
private fun ThanaMissingWarningCard(
    reportEmail: String,
    isBangla: Boolean,
    onSendEmail: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val amberBg = if (ext.isDark) Color(0xFF33220A) else Color(0xFFFFF8E6)
    val amberBorder = if (ext.isDark) Color(0xFF7A5218) else Color(0xFFF3CA73)
    val amberIcon = if (ext.isDark) Color(0xFFFFCA58) else Color(0xFFB45309)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = amberBg),
        border = BorderStroke(1.dp, amberBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("thana_missing_warning_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = if (isBangla) "সতর্কবার্তা" else "Notice",
                    tint = amberIcon,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(22.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isBangla) "গুরুত্বপূর্ণ তথ্য ও সতর্কবার্তা" else "Important Notice",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isBangla) {
                            "এখানে বাংলাদেশের সকল থানা বা পুলিশ স্টেশন নাও থাকতে পারে। যদি কোনো থানা বাদ পড়ে থাকে বা কোনো তথ্য সংশোধনের প্রয়োজন হয়, অনুগ্রহ করে আমাদেরকে জানান বা মেইল করুন। এছাড়া একক থানার আলাদা ওয়েবসাইট না থাকায় কেবল যাচাইকৃত মেট্রোপলিটন ও জেলা পুলিশ ওয়েবসাইট যুক্ত করা হয়েছে।"
                        } else {
                            "Some police stations across Bangladesh may not be listed here yet. If any thana is missing or needs correction, please notify us via email. Because individual thanas lack standalone websites, only verified Metropolitan and District Police portals are linked."
                        },
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                        textAlign = TextAlign.Justify
                    )
                }
            }

            OutlinedButton(
                onClick = onSendEmail,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, amberBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    contentColor = amberIcon
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("thana_report_email_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Email,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBangla) {
                        "আমাদের জানান / মেইল করুন ($reportEmail)"
                    } else {
                        "Report Missing Thana ($reportEmail)"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ThanaScopeFilterRow(
    data: ThanaDirectoryData,
    selectedScopeKey: String,
    onSelectScopeKey: (String) -> Unit,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    val options = listOf(
        Triple("all", if (isBangla) "সব (${formatStatCount(data.totalThanas, true)})" else "All (${data.totalThanas})", "thana_filter_all"),
        Triple("metro", if (isBangla) "মেট্রোপলিটন (${formatStatCount(data.totalMetropolitanUnits, true)})" else "Metropolitan (${data.totalMetropolitanUnits})", "thana_filter_metro"),
        Triple("district", if (isBangla) "জেলা ও থানা (${formatStatCount(data.totalDistricts, true)})" else "Districts (${data.totalDistricts})", "thana_filter_district")
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (key, label, tag) ->
            val selected = selectedScopeKey == key
            Surface(
                onClick = { onSelectScopeKey(key) },
                shape = RoundedCornerShape(50),
                color = if (selected) ext.brandPrimary else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (selected) ext.brandPrimary else ext.cardBorder
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(tag)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                        color = if (selected) ext.brandOnPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun ThanaDivisionFilterRow(
    data: ThanaDirectoryData,
    selectedDivisionKey: String,
    onSelectDivisionKey: (String) -> Unit,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    val items = listOf("all" to (if (isBangla) "সব বিভাগ" else "All Divisions")) +
        data.divisions.map { it.divisionEn to (if (isBangla) it.divisionBn else it.divisionEn) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { (key, label) ->
            val selected = selectedDivisionKey.equals(key, ignoreCase = true)
            Surface(
                onClick = { onSelectDivisionKey(key) },
                shape = RoundedCornerShape(50),
                color = if (selected) ext.softMintBg else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (selected) ext.brandPrimary else ext.cardBorder
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("thana_div_${key.lowercase()}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Normal
                        ),
                        color = if (selected) ext.brandPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ThanaSectionHeader(
    title: String,
    subtitle: String,
    countText: String,
    colorKey: String,
    isMetro: Boolean
) {
    val style = categoryColorStyle(colorKey)
    val badgeBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.linearGradient(listOf(style.iconGradStart, style.iconGradEnd))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(badgeBrush),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isMetro) Icons.Rounded.LocationCity else Icons.Rounded.LocalPolice,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            shape = RoundedCornerShape(50),
            color = style.chipBg,
            border = BorderStroke(0.8.dp, style.cardBorder)
        ) {
            Text(
                text = countText,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                color = style.iconTint,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MetropolitanPoliceCard(
    unit: MetropolitanPoliceUnit,
    visibleThanas: List<ThanaStationItem>,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    isBangla: Boolean,
    onOpenWebsite: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val indigoStyle = categoryColorStyle("indigo")

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, indigoStyle.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("thana_metro_card_${unit.code.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OrganizationLogoView(
                    logoUrl = "",
                    fallbackIcon = Icons.Rounded.LocalPolice,
                    colorKey = "indigo",
                    contentDescription = if (isBangla) unit.nameBn else unit.nameEn,
                    size = 50.dp,
                    isGovtEntity = true,
                    itemId = unit.id,
                    portalUrl = unit.website
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = if (isBangla) unit.nameBn else unit.nameEn,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 15.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isBangla) {
                            "${unit.districtBn} • ${unit.divisionBn} বিভাগ"
                        } else {
                            "${unit.districtEn} • ${unit.divisionEn} Division"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = indigoStyle.chipBg
                        ) {
                            Text(
                                text = unit.code,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = indigoStyle.iconTint,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ext.softMintBg
                        ) {
                            Text(
                                text = if (isBangla) {
                                    "${formatStatCount(unit.thanas.size, true)}টি থানা"
                                } else {
                                    "${unit.thanas.size} Thanas"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = ext.brandPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onOpenWebsite,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.brandPrimary,
                        contentColor = ext.brandOnPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("thana_metro_open_${unit.code.lowercase()}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBangla) "পোর্টাল ভিজিট করুন" else "Visit Portal",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onToggleExpand,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("thana_metro_expand_${unit.code.lowercase()}")
                ) {
                    Text(
                        text = if (isBangla) {
                            if (expanded) "বন্ধ করুন" else "থানাসমূহ (${formatStatCount(visibleThanas.size, true)})"
                        } else {
                            if (expanded) "Hide" else "Thanas (${visibleThanas.size})"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                        color = ext.brandPrimary,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = ext.brandPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            AnimatedVisibility(visible = expanded && visibleThanas.isNotEmpty()) {
                Column(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HorizontalDivider(color = ext.cardBorder, thickness = 0.8.dp)
                    Text(
                        text = if (isBangla) {
                            "${unit.code} অধীনস্থ থানাসমূহ (একক থানার আলাদা ওয়েবসাইট নেই)"
                        } else {
                            "${unit.code} Police Stations (No separate station websites)"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    visibleThanas.forEach { thana ->
                        ThanaStationRow(
                            thana = thana,
                            parentUnitId = unit.id,
                            parentPortalUrl = unit.website,
                            isBangla = isBangla
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DivisionDividerHeader(
    divisionBn: String,
    divisionEn: String,
    districtCount: Int,
    thanaCount: Int,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ext.softMintBg,
        border = BorderStroke(0.8.dp, ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = ext.brandPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isBangla) "$divisionBn বিভাগ" else "$divisionEn Division",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                    color = ext.brandPrimary
                )
            }
            Text(
                text = if (isBangla) {
                    "${formatStatCount(districtCount, true)} জেলা • ${formatStatCount(thanaCount, true)} থানা"
                } else {
                    "$districtCount Districts • $thanaCount Thanas"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                color = ext.softMintText
            )
        }
    }
}

@Composable
private fun DistrictPoliceCard(
    district: DistrictPoliceGroup,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    isBangla: Boolean,
    onOpenDistrictPortal: (String) -> Unit
) {
    val ext = LocalGovBdColors.current
    val cyanStyle = categoryColorStyle("cyan")

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("thana_district_card_${district.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onToggleExpand),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OrganizationLogoView(
                    logoUrl = "",
                    fallbackIcon = Icons.Rounded.LocalPolice,
                    colorKey = "cyan",
                    contentDescription = if (isBangla) district.districtBn else district.districtEn,
                    size = 44.dp,
                    isGovtEntity = true,
                    itemId = district.id,
                    portalUrl = district.districtPoliceWebsite ?: "https://www.police.gov.bd/"
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isBangla) "${district.districtBn} জেলা পুলিশ" else "${district.districtEn} District Police",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = buildString {
                            if (isBangla) {
                                append("${formatStatCount(district.upazilaThanas.size, true)}টি উপজেলা/জেলা থানা")
                                if (district.metropolitanUnit != null) {
                                    append(" • +${district.metropolitanUnit.code} মেট্রো")
                                }
                            } else {
                                append("${district.upazilaThanas.size} District Thanas")
                                if (district.metropolitanUnit != null) {
                                    append(" • +${district.metropolitanUnit.code} Metro")
                                }
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = cyanStyle.iconTint
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isBangla) "থানা তালিকা দেখুন" else "Toggle thanas",
                    tint = ext.brandPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }

            if (!district.districtPoliceWebsite.isNullOrBlank()) {
                OutlinedButton(
                    onClick = { onOpenDistrictPortal(district.districtPoliceWebsite) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, cyanStyle.cardBorder),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("thana_dist_open_${district.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = ext.brandPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBangla) {
                            "পোর্টাল ভিজিট করুন (${district.districtPortalDomain})"
                        } else {
                            "Visit Portal (${district.districtPortalDomain})"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                        color = ext.brandPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            AnimatedVisibility(visible = expanded && district.upazilaThanas.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    HorizontalDivider(color = ext.cardBorder, thickness = 0.8.dp)
                    district.upazilaThanas.forEach { thana ->
                        ThanaStationRow(
                            thana = thana,
                            parentUnitId = district.id,
                            parentPortalUrl = "https://www.police.gov.bd/",
                            isBangla = isBangla
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThanaStationRow(
    thana: ThanaStationItem,
    parentUnitId: String,
    parentPortalUrl: String,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (ext.isDark) 0.25f else 0.4f),
        border = BorderStroke(0.6.dp, ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("thana_row_${thana.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OrganizationLogoView(
                logoUrl = "",
                fallbackIcon = Icons.Rounded.LocalPolice,
                colorKey = if (thana.isMetropolitan) "indigo" else "cyan",
                contentDescription = if (isBangla) thana.thanaBn else thana.thanaEn,
                size = 34.dp,
                isGovtEntity = true,
                itemId = thana.id,
                portalUrl = parentPortalUrl
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBangla) "${thana.thanaBn} থানা" else "${thana.thanaEn} Police Station",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isBangla) thana.thanaEn else thana.thanaBn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            val indigoStyle = categoryColorStyle("indigo")
            Surface(
                shape = RoundedCornerShape(50),
                color = if (thana.isMetropolitan) {
                    indigoStyle.chipBg
                } else {
                    ext.softMintBg
                }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = if (thana.isMetropolitan) {
                            indigoStyle.iconTint
                        } else {
                            ext.brandPrimary
                        },
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = if (thana.isMetropolitan) {
                            thana.metroCode ?: if (isBangla) "মেট্রো" else "Metro"
                        } else {
                            if (isBangla) "থানা" else "Station"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                        color = if (thana.isMetropolitan) {
                            indigoStyle.iconTint
                        } else {
                            ext.brandPrimary
                        }
                    )
                }
            }
        }
    }
}
