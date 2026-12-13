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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalPostOffice
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PostOfficeDirectoryData
import com.example.model.PostOfficeItem
import com.example.model.PostalDistrictGroup
import com.example.model.PostalDivisionGroup
import com.example.model.PostalUpazilaGroup
import com.example.ui.components.OrganizationLogoView
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.formatStatCount
import com.example.ui.theme.LocalGovBdColors

@Immutable
data class PostOfficeDirectoryMemo(
    val normalizedQuery: String,
    val selectedDivision: PostalDivisionGroup?,
    val selectedDistrict: PostalDistrictGroup?,
    val filteredDivisions: List<PostalDivisionGroup>,
    val filteredOfficeTotal: Int,
    val filteredUpzTotal: Int,
    val filteredDistTotal: Int
)

@Composable
fun rememberPostOfficeDirectoryMemo(
    postOfficeDirectory: PostOfficeDirectoryData?,
    query: String,
    selectedDivisionKey: String,
    selectedDistrictKey: String,
    selectedUpazilaKey: String
): PostOfficeDirectoryMemo? {
    val normalizedQuery = remember(query) { normalizeBanglaDigitsForPostSearch(query.trim()) }
    val selectedDivision = remember(postOfficeDirectory, selectedDivisionKey) {
        if (postOfficeDirectory == null || selectedDivisionKey == "all") {
            null
        } else {
            postOfficeDirectory.divisions.firstOrNull {
                it.id == selectedDivisionKey || it.divisionEn.equals(selectedDivisionKey, ignoreCase = true)
            }
        }
    }
    val selectedDistrict = remember(selectedDivision, selectedDistrictKey) {
        if (selectedDivision != null && selectedDistrictKey != "all") {
            selectedDivision.districts.firstOrNull { it.id == selectedDistrictKey }
        } else {
            null
        }
    }
    return remember(postOfficeDirectory, normalizedQuery, selectedDivision, selectedDistrict, selectedUpazilaKey) {
        postOfficeDirectory?.let { dir ->
            val hasQuery = normalizedQuery.isNotBlank()
            val filteredDivisions = dir.divisions
                .filter { div -> selectedDivision == null || div.id == selectedDivision.id }
                .mapNotNull { div ->
                    val filteredDists = div.districts
                        .filter { dist -> selectedDistrict == null || dist.id == selectedDistrict.id }
                        .mapNotNull { dist ->
                            val filteredUpzs = dist.upazilas
                                .filter { upz -> selectedUpazilaKey == "all" || upz.id == selectedUpazilaKey }
                                .mapNotNull { upz ->
                                    if (!hasQuery) {
                                        upz
                                    } else {
                                        val distMatches = dist.districtPostalBn.contains(normalizedQuery, true) ||
                                            dist.districtPostalEn.contains(normalizedQuery, true) ||
                                            div.divisionBn.contains(normalizedQuery, true) ||
                                            div.divisionEn.contains(normalizedQuery, true)
                                        val upzMatches = upz.postalThanaBn.contains(normalizedQuery, true) ||
                                            upz.postalThanaEn.contains(normalizedQuery, true)
                                        if (distMatches || upzMatches) {
                                            upz
                                        } else {
                                            val matchingOffices = upz.postOffices.filter { matchesPostOfficeQuery(it, normalizedQuery) }
                                            if (matchingOffices.isNotEmpty()) upz.copy(postOffices = matchingOffices) else null
                                        }
                                    }
                                }
                            if (filteredUpzs.isNotEmpty()) dist.copy(upazilas = filteredUpzs) else null
                        }
                    if (filteredDists.isNotEmpty()) div.copy(districts = filteredDists) else null
                }
            PostOfficeDirectoryMemo(
                normalizedQuery = normalizedQuery,
                selectedDivision = selectedDivision,
                selectedDistrict = selectedDistrict,
                filteredDivisions = filteredDivisions,
                filteredOfficeTotal = filteredDivisions.sumOf { it.totalPostOfficesCount },
                filteredUpzTotal = filteredDivisions.sumOf { it.totalUpazilasCount },
                filteredDistTotal = filteredDivisions.sumOf { it.districts.size }
            )
        }
    }
}

fun LazyListScope.renderPostOfficeDirectory(
    postOfficeDirectory: PostOfficeDirectoryData?,
    precomputedMemo: PostOfficeDirectoryMemo? = null,
    query: String,
    selectedDivisionKey: String,
    onSelectDivisionKey: (String) -> Unit,
    selectedDistrictKey: String,
    onSelectDistrictKey: (String) -> Unit,
    selectedUpazilaKey: String,
    onSelectUpazilaKey: (String) -> Unit,
    expandedDistrictIds: Set<String>,
    onToggleDistrictExpanded: (String) -> Unit,
    disclaimerExpanded: Boolean,
    onToggleDisclaimerExpanded: () -> Unit,
    isBangla: Boolean,
    onCopyText: (label: String, text: String) -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit
) {
    if (postOfficeDirectory == null) {
        item(key = "post_loading_empty", contentType = "post_loading_empty") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, LocalGovBdColors.current.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isBangla) "পোস্ট অফিস তালিকা লোড হচ্ছে..." else "Loading post office directory...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(20.dp)
                )
            }
        }
        return
    }

    val normalizedQuery = precomputedMemo?.normalizedQuery ?: normalizeBanglaDigitsForPostSearch(query.trim())
    val hasQuery = normalizedQuery.isNotBlank()

    item(key = "post_hero_banner", contentType = "post_hero_banner") {
        PostOfficeHeroBanner(
            data = postOfficeDirectory,
            isBangla = isBangla,
            onOpenOfficialPortal = {
                onOpenUrl(
                    if (isBangla) "বাংলাদেশ ডাক বিভাগ" else "Bangladesh Post Office",
                    "https://bdpost.gov.bd"
                )
            }
        )
    }

    item(key = "post_disclaimer_card", contentType = "post_disclaimer_card") {
        PostOfficeDisclaimerCard(
            data = postOfficeDirectory,
            expanded = disclaimerExpanded,
            onToggleExpand = onToggleDisclaimerExpanded,
            isBangla = isBangla,
            onOpenUrl = onOpenUrl
        )
    }

    item(key = "post_division_filters", contentType = "post_division_filters") {
        PostDivisionFilterRow(
            data = postOfficeDirectory,
            selectedDivisionKey = selectedDivisionKey,
            onSelectDivisionKey = onSelectDivisionKey,
            isBangla = isBangla
        )
    }

    val selectedDivision = precomputedMemo?.selectedDivision ?: if (selectedDivisionKey == "all") {
        null
    } else {
        postOfficeDirectory.divisions.firstOrNull {
            it.id == selectedDivisionKey || it.divisionEn.equals(selectedDivisionKey, ignoreCase = true)
        }
    }

    if (selectedDivision != null) {
        item(key = "post_district_filters_${selectedDivision.id}", contentType = "post_district_filters") {
            PostDistrictFilterRow(
                division = selectedDivision,
                selectedDistrictKey = selectedDistrictKey,
                onSelectDistrictKey = onSelectDistrictKey,
                isBangla = isBangla
            )
        }
    }

    val selectedDistrict = precomputedMemo?.selectedDistrict ?: if (selectedDivision != null && selectedDistrictKey != "all") {
        selectedDivision.districts.firstOrNull { it.id == selectedDistrictKey }
    } else {
        null
    }

    if (selectedDistrict != null) {
        item(key = "post_upazila_filters_${selectedDistrict.id}", contentType = "post_upazila_filters") {
            PostUpazilaFilterRow(
                district = selectedDistrict,
                selectedUpazilaKey = selectedUpazilaKey,
                onSelectUpazilaKey = onSelectUpazilaKey,
                isBangla = isBangla
            )
        }
    }

    val filteredDivisions = precomputedMemo?.filteredDivisions ?: postOfficeDirectory.divisions
        .filter { div ->
            selectedDivision == null || div.id == selectedDivision.id
        }
        .mapNotNull { div ->
            val filteredDists = div.districts
                .filter { dist -> selectedDistrict == null || dist.id == selectedDistrict.id }
                .mapNotNull { dist ->
                    val filteredUpzs = dist.upazilas
                        .filter { upz -> selectedUpazilaKey == "all" || upz.id == selectedUpazilaKey }
                        .mapNotNull { upz ->
                            if (!hasQuery) {
                                upz
                            } else {
                                val distMatches = dist.districtPostalBn.contains(normalizedQuery, true) ||
                                    dist.districtPostalEn.contains(normalizedQuery, true) ||
                                    div.divisionBn.contains(normalizedQuery, true) ||
                                    div.divisionEn.contains(normalizedQuery, true)
                                val upzMatches = upz.postalThanaBn.contains(normalizedQuery, true) ||
                                    upz.postalThanaEn.contains(normalizedQuery, true)
                                if (distMatches || upzMatches) {
                                    upz
                                } else {
                                    val matchingOffices = upz.postOffices.filter { matchesPostOfficeQuery(it, normalizedQuery) }
                                    if (matchingOffices.isNotEmpty()) upz.copy(postOffices = matchingOffices) else null
                                }
                            }
                        }
                    if (filteredUpzs.isNotEmpty()) dist.copy(upazilas = filteredUpzs) else null
                }
            if (filteredDists.isNotEmpty()) div.copy(districts = filteredDists) else null
        }

    if (filteredDivisions.isEmpty()) {
        item(key = "post_empty_result", contentType = "post_empty_result") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, LocalGovBdColors.current.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("post_empty_state")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isBangla) {
                            "এই অনুসন্ধানে কোনো পোস্ট অফিস বা পোস্টকোড পাওয়া যায়নি"
                        } else {
                            "No matching post office or postcode found"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        return
    }

    val filteredOfficeTotal = precomputedMemo?.filteredOfficeTotal ?: filteredDivisions.sumOf { it.totalPostOfficesCount }
    val filteredUpzTotal = precomputedMemo?.filteredUpzTotal ?: filteredDivisions.sumOf { it.totalUpazilasCount }
    val filteredDistTotal = precomputedMemo?.filteredDistTotal ?: filteredDivisions.sumOf { it.districts.size }

    item(key = "post_results_summary", contentType = "post_results_summary") {
        val redStyle = categoryColorStyle("red")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isBangla) {
                    "বিভাগ → জেলা → উপজেলা তালিকা"
                } else {
                    "Division → District → Upazila Directory"
                },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                color = MaterialTheme.colorScheme.onBackground
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = redStyle.chipBg,
                border = BorderStroke(0.8.dp, redStyle.cardBorder)
            ) {
                Text(
                    text = if (isBangla) {
                        "${formatStatCount(filteredDistTotal, true)} জেলা • ${formatStatCount(filteredUpzTotal, true)} উপজেলা • ${formatStatCount(filteredOfficeTotal, true)} ডাকঘর"
                    } else {
                        "$filteredDistTotal Dist • $filteredUpzTotal Upz • $filteredOfficeTotal Offices"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                    color = redStyle.iconTint,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }

    filteredDivisions.forEach { division ->
        item(key = "post_div_hdr_${division.id}", contentType = "post_div_hdr") {
            PostalDivisionHeaderCard(
                division = division,
                isBangla = isBangla
            )
        }

        division.districts.forEach { district ->
            val autoExpand = hasQuery ||
                selectedDistrict != null ||
                district.id in expandedDistrictIds

            item(key = "post_dist_card_${district.id}", contentType = "post_dist_card") {
                PostalDistrictCardHeader(
                    district = district,
                    expanded = autoExpand,
                    onToggleExpand = { onToggleDistrictExpanded(district.id) },
                    isBangla = isBangla
                )
            }

            if (autoExpand) {
                district.upazilas.forEach { upazila ->
                    item(key = "post_upz_hdr_${upazila.id}", contentType = "post_upz_hdr") {
                        PostalUpazilaSectionHeader(
                            upazila = upazila,
                            district = district,
                            isBangla = isBangla
                        )
                    }

                    items(
                        items = upazila.postOffices,
                        key = { office -> office.id },
                        contentType = { "post_office_row" }
                    ) { office ->
                        PostOfficeRowCard(
                            office = office,
                            isBangla = isBangla,
                            onCopyCode = {
                                val label = if (isBangla) office.postOfficeBn else office.postOfficeEn
                                onCopyText(label, office.postCode)
                            },
                            onOpenSource = {
                                if (office.source.startsWith("http")) {
                                    onOpenUrl(
                                        if (isBangla) office.postOfficeBn else office.postOfficeEn,
                                        office.source
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun normalizeBanglaDigitsForPostSearch(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
        when (ch) {
            '০' -> sb.append('0')
            '১' -> sb.append('1')
            '২' -> sb.append('2')
            '৩' -> sb.append('3')
            '৪' -> sb.append('4')
            '৫' -> sb.append('5')
            '৬' -> sb.append('6')
            '৭' -> sb.append('7')
            '৮' -> sb.append('8')
            '৯' -> sb.append('9')
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}

private fun matchesPostOfficeQuery(item: PostOfficeItem, normalizedQuery: String): Boolean {
    if (normalizedQuery.isBlank()) return true
    return item.postOfficeBn.contains(normalizedQuery, true) ||
        item.postOfficeEn.contains(normalizedQuery, true) ||
        item.postCode.contains(normalizedQuery, true) ||
        item.postalThanaBn.contains(normalizedQuery, true) ||
        item.postalThanaEn.contains(normalizedQuery, true) ||
        item.districtPostalBn.contains(normalizedQuery, true) ||
        item.districtPostalEn.contains(normalizedQuery, true) ||
        item.divisionBn.contains(normalizedQuery, true) ||
        item.divisionEn.contains(normalizedQuery, true) ||
        item.verificationNoteBn.contains(normalizedQuery, true)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PostOfficeHeroBanner(
    data: PostOfficeDirectoryData,
    isBangla: Boolean,
    onOpenOfficialPortal: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val redStyle = categoryColorStyle("red")
    val heroBrush = remember(ext.isDark) {
        Brush.linearGradient(
            colors = if (ext.isDark) {
                listOf(Color(0xFF4A1018), Color(0xFF3E1828), Color(0xFF0E3C2F))
            } else {
                listOf(Color(0xFFB71C1C), Color(0xFF881337), Color(0xFF006A4E))
            }
        )
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, redStyle.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("post_hero_banner")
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
                    fallbackIcon = Icons.Rounded.LocalPostOffice,
                    colorKey = "red",
                    contentDescription = if (isBangla) "বাংলাদেশ ডাক বিভাগ" else "Bangladesh Post Office",
                    size = 56.dp,
                    isGovtEntity = true,
                    itemId = "bangladesh_post",
                    portalUrl = "https://bdpost.gov.bd"
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isBangla) {
                            "বাংলাদেশ ডাক বিভাগ ও পোস্ট অফিস তালিকা"
                        } else {
                            "Bangladesh Post Offices Directory"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 16.5.sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = if (isBangla) {
                            "বিভাগ → জেলা → উপজেলা অনুযায়ী সকল পোস্ট অফিস ও পোস্টকোড"
                        } else {
                            "All post offices & postal codes grouped by Division → District → Upazila"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Justify
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    if (isBangla) "${formatStatCount(data.totalDivisions, true)} বিভাগ" else "${data.totalDivisions} Divisions",
                    if (isBangla) "${formatStatCount(data.totalDistricts, true)} জেলা" else "${data.totalDistricts} Districts",
                    if (isBangla) "${formatStatCount(data.totalUpazilas, true)} উপজেলা" else "${data.totalUpazilas} Upazilas",
                    if (isBangla) "${formatStatCount(data.totalPostOffices, true)}টি ডাকঘর" else "${data.totalPostOffices} Post Offices"
                ).forEach { badge ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.17f),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.30f))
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

            Button(
                onClick = onOpenOfficialPortal,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF991B1B)
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("post_official_portal_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Public,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBangla) {
                        "পোর্টাল ভিজিট করুন (bdpost.gov.bd)"
                    } else {
                        "Visit Official Portal (bdpost.gov.bd)"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PostOfficeDisclaimerCard(
    data: PostOfficeDirectoryData,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    isBangla: Boolean,
    onOpenUrl: (title: String, url: String) -> Unit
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
            .testTag("post_disclaimer_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onToggleExpand)
                    .testTag("post_disclaimer_toggle_btn"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = if (isBangla) "গুরুত্বপূর্ণ তথ্য" else "Notice",
                    tint = amberIcon,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isBangla) {
                            "তথ্যসূত্র, ডাক-জেলা ও যাচাই নির্দেশিকা"
                        } else {
                            "Coverage, Postal District & Verification Notice"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isBangla) {
                            if (expanded) "বিস্তারিত লুকাতে ট্যাপ করুন" else "সম্পূর্ণ নোট ও সরকারি সূত্র দেখতে ট্যাপ করুন"
                        } else {
                            if (expanded) "Tap to collapse notes" else "Tap to read disclaimers & official sources"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = amberIcon
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = amberIcon
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = amberBorder.copy(alpha = 0.6f), thickness = 0.8.dp)
                    listOf(
                        data.coverageDisclaimerBn,
                        data.districtDisclaimerBn,
                        data.verificationDisclaimerBn
                    ).filter { it.isNotBlank() }.forEach { note ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = amberIcon,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f),
                                textAlign = TextAlign.Justify
                            )
                        }
                    }

                    if (data.sourceUrls.isNotEmpty()) {
                        Text(
                            text = if (isBangla) "তথ্যসূত্র লিংক:" else "Reference Sources:",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            data.sourceUrls.forEachIndexed { idx, url ->
                                val host = url
                                    .removePrefix("https://")
                                    .removePrefix("http://")
                                    .removePrefix("www.")
                                    .substringBefore("/")
                                Surface(
                                    onClick = { onOpenUrl(host, url) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(0.8.dp, amberBorder),
                                    modifier = Modifier.heightIn(min = 40.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = null,
                                            tint = amberIcon,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = if (idx == 0) host else "$host (${idx + 1})",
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
                }
            }
        }
    }
}

@Composable
private fun PostDivisionFilterRow(
    data: PostOfficeDirectoryData,
    selectedDivisionKey: String,
    onSelectDivisionKey: (String) -> Unit,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    val items = listOf("all" to (if (isBangla) "সব বিভাগ (${formatStatCount(data.totalDivisions, true)})" else "All Divisions (${data.totalDivisions})")) +
        data.divisions.map { div ->
            div.id to (if (isBangla) div.divisionBn else div.divisionEn)
        }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { (key, label) ->
            val selected = selectedDivisionKey == key
            Surface(
                onClick = { onSelectDivisionKey(key) },
                shape = RoundedCornerShape(50),
                color = if (selected) ext.brandPrimary else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (selected) ext.brandPrimary else ext.cardBorder),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("post_div_chip_$key")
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
private fun PostDistrictFilterRow(
    division: PostalDivisionGroup,
    selectedDistrictKey: String,
    onSelectDistrictKey: (String) -> Unit,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    val items = listOf("all" to (if (isBangla) "সব জেলা (${formatStatCount(division.districts.size, true)})" else "All Districts (${division.districts.size})")) +
        division.districts.map { dist ->
            dist.id to (if (isBangla) dist.districtPostalBn else dist.districtPostalEn)
        }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { (key, label) ->
            val selected = selectedDistrictKey == key
            Surface(
                onClick = { onSelectDistrictKey(key) },
                shape = RoundedCornerShape(50),
                color = if (selected) ext.softMintBg else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (selected) ext.brandPrimary else ext.cardBorder),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("post_dist_chip_$key")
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
private fun PostUpazilaFilterRow(
    district: PostalDistrictGroup,
    selectedUpazilaKey: String,
    onSelectUpazilaKey: (String) -> Unit,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    val redStyle = categoryColorStyle("red")
    val items = listOf("all" to (if (isBangla) "সব উপজেলা (${formatStatCount(district.upazilas.size, true)})" else "All Upazilas (${district.upazilas.size})")) +
        district.upazilas.map { upz ->
            upz.id to (if (isBangla) upz.postalThanaBn else upz.postalThanaEn)
        }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { (key, label) ->
            val selected = selectedUpazilaKey == key
            Surface(
                onClick = { onSelectUpazilaKey(key) },
                shape = RoundedCornerShape(50),
                color = if (selected) redStyle.chipBg else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (selected) redStyle.iconTint else ext.cardBorder),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("post_upz_chip_$key")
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
                        color = if (selected) redStyle.iconTint else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PostalDivisionHeaderCard(
    division: PostalDivisionGroup,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ext.softMintBg,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .testTag("post_div_hdr_${division.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = ext.brandPrimary,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = if (isBangla) "${division.divisionBn} বিভাগ" else "${division.divisionEn} Division",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                    color = ext.brandPrimary
                )
            }
            Text(
                text = if (isBangla) {
                    "${formatStatCount(division.districts.size, true)} জেলা • ${formatStatCount(division.totalPostOfficesCount, true)} ডাকঘর"
                } else {
                    "${division.districts.size} Districts • ${division.totalPostOfficesCount} Offices"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                color = ext.softMintText
            )
        }
    }
}

@Composable
private fun PostalDistrictCardHeader(
    district: PostalDistrictGroup,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    val redStyle = categoryColorStyle("red")

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (expanded) 1.3.dp else 1.dp, if (expanded) redStyle.cardBorder else ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("post_dist_card_${district.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onToggleExpand)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OrganizationLogoView(
                logoUrl = "",
                fallbackIcon = Icons.Rounded.LocalPostOffice,
                colorKey = "red",
                contentDescription = if (isBangla) district.districtPostalBn else district.districtPostalEn,
                size = 44.dp,
                isGovtEntity = true,
                itemId = "bangladesh_post",
                portalUrl = "https://bdpost.gov.bd"
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isBangla) {
                        "${district.districtPostalBn} জেলা (${district.districtPostalEn})"
                    } else {
                        "${district.districtPostalEn} District (${district.districtPostalBn})"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isBangla) {
                        "${formatStatCount(district.upazilas.size, true)}টি উপজেলা/থানা • ${formatStatCount(district.totalPostOfficesCount, true)}টি পোস্ট অফিস"
                    } else {
                        "${district.upazilas.size} Upazilas/Thanas • ${district.totalPostOfficesCount} Post Offices"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = redStyle.iconTint
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (isBangla) "উপজেলা ও পোস্ট অফিস দেখুন" else "Toggle upazilas",
                tint = ext.brandPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun PostalUpazilaSectionHeader(
    upazila: PostalUpazilaGroup,
    district: PostalDistrictGroup,
    isBangla: Boolean
) {
    val redStyle = categoryColorStyle("red")
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = redStyle.chipBg.copy(alpha = 0.6f),
        border = BorderStroke(0.6.dp, redStyle.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, top = 2.dp)
            .testTag("post_upz_hdr_${upazila.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationCity,
                    contentDescription = null,
                    tint = redStyle.iconTint,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isBangla) {
                        "${upazila.postalThanaBn} (${upazila.postalThanaEn})"
                    } else {
                        "${upazila.postalThanaEn} (${upazila.postalThanaBn})"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = if (isBangla) {
                    "${district.districtPostalBn} • ${formatStatCount(upazila.postOffices.size, true)}টি"
                } else {
                    "${district.districtPostalEn} • ${upazila.postOffices.size}"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                color = redStyle.iconTint
            )
        }
    }
}

@Composable
private fun PostOfficeRowCard(
    office: PostOfficeItem,
    isBangla: Boolean,
    onCopyCode: () -> Unit,
    onOpenSource: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val redStyle = categoryColorStyle("red")
    val amberBg = if (ext.isDark) Color(0xFF33220A) else Color(0xFFFFF8E6)
    val amberBorder = if (ext.isDark) Color(0xFF7A5218) else Color(0xFFF3CA73)
    val amberText = if (ext.isDark) Color(0xFFFFCA58) else Color(0xFFB45309)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.9.dp, if (office.hasCustomVerificationNote) amberBorder else ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp)
            .testTag("post_item_${office.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OrganizationLogoView(
                    logoUrl = "",
                    fallbackIcon = Icons.Rounded.LocalPostOffice,
                    colorKey = "red",
                    contentDescription = if (isBangla) office.postOfficeBn else office.postOfficeEn,
                    size = 38.dp,
                    isGovtEntity = true,
                    itemId = office.id,
                    portalUrl = "https://bdpost.gov.bd"
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isBangla) office.postOfficeBn else office.postOfficeEn,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isBangla) office.postOfficeEn else office.postOfficeBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (isBangla) {
                            "${office.postalThanaBn} • ${office.districtPostalBn} • ${office.divisionBn} বিভাগ"
                        } else {
                            "${office.postalThanaEn} • ${office.districtPostalEn} • ${office.divisionEn} Division"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.textMuted
                    )
                }
                Surface(
                    onClick = onCopyCode,
                    shape = RoundedCornerShape(12.dp),
                    color = redStyle.chipBg,
                    border = BorderStroke(1.dp, redStyle.cardBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("post_copy_${office.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = office.postCode,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Normal
                            ),
                            color = redStyle.iconTint
                        )
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = if (isBangla) "পোস্টকোড কপি করুন" else "Copy postcode",
                            tint = redStyle.iconTint,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            if (office.hasCustomVerificationNote) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = amberBg,
                    border = BorderStroke(0.8.dp, amberBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = amberText,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = office.verificationNoteBn,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Justify
                        )
                    }
                }
            } else if (office.verificationNoteBn.isNotBlank() || office.source.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = office.verificationNoteBn,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (office.source.startsWith("http")) {
                        val sourceHost = office.source
                            .removePrefix("https://")
                            .removePrefix("http://")
                            .removePrefix("www.")
                            .substringBefore("/")
                        Surface(
                            onClick = onOpenSource,
                            shape = RoundedCornerShape(8.dp),
                            color = ext.softMintBg,
                            modifier = Modifier.padding(start = 8.dp)
                        ) {
                            Text(
                                text = sourceHost,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = ext.brandPrimary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
