package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalPhone
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GovDirectoryRepository
import com.example.model.FireDistrictGroup
import com.example.model.FireDivisionGroup
import com.example.model.FireStationDirectoryData
import com.example.model.FireStationItem
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.formatStatCount
import com.example.ui.theme.LocalGovBdColors

@Immutable
data class FireStationDirectoryMemo(
    val selectedDivision: FireDivisionGroup?,
    val selectedDistrict: FireDistrictGroup?,
    val filteredDivisions: List<FireDivisionGroup>,
    val filteredDistrictTotal: Int,
    val filteredStationTotal: Int,
    val allVisibleDistrictIds: List<String>
)

@Composable
fun rememberFireStationDirectoryMemo(
    fireStationDirectory: FireStationDirectoryData?,
    query: String,
    selectedDivisionKey: String,
    selectedDistrictKey: String
): FireStationDirectoryMemo? {
    val cleanQuery = remember(query) { query.trim() }
    val selectedDivision = remember(fireStationDirectory, selectedDivisionKey) {
        if (fireStationDirectory == null || selectedDivisionKey == "all") {
            null
        } else {
            fireStationDirectory.divisions.firstOrNull {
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
    return remember(fireStationDirectory, cleanQuery, selectedDivision, selectedDistrict) {
        fireStationDirectory?.let { dir ->
            val hasQuery = cleanQuery.isNotBlank()
            val filteredDivisions = dir.divisions
                .filter { div -> selectedDivision == null || div.id == selectedDivision.id }
                .mapNotNull { div ->
                    val filteredDists = div.districts
                        .filter { dist -> selectedDistrict == null || dist.id == selectedDistrict.id }
                        .mapNotNull { dist ->
                            val matchingStations = if (!hasQuery) {
                                dist.stations
                            } else {
                                dist.stations.filter { station ->
                                    GovDirectoryRepository.matchesFireStationSearch(station, cleanQuery)
                                }
                            }
                            if (matchingStations.isEmpty()) null else dist.copy(stations = matchingStations)
                        }
                    if (filteredDists.isEmpty()) null else div.copy(districts = filteredDists)
                }
            FireStationDirectoryMemo(
                selectedDivision = selectedDivision,
                selectedDistrict = selectedDistrict,
                filteredDivisions = filteredDivisions,
                filteredDistrictTotal = filteredDivisions.sumOf { it.totalDistrictsCount },
                filteredStationTotal = filteredDivisions.sumOf { it.totalStationsCount },
                allVisibleDistrictIds = filteredDivisions.flatMap { div -> div.districts.map { it.id } }
            )
        }
    }
}

fun LazyListScope.renderFireStationDirectory(
    fireStationDirectory: FireStationDirectoryData?,
    precomputedMemo: FireStationDirectoryMemo? = null,
    query: String,
    selectedDivisionKey: String,
    onSelectDivisionKey: (String) -> Unit,
    selectedDistrictKey: String,
    onSelectDistrictKey: (String) -> Unit,
    expandedDistrictIds: Set<String>,
    onToggleDistrictExpanded: (String) -> Unit,
    onSetAllExpanded: (List<String>) -> Unit,
    isBangla: Boolean,
    onDialNumber: (String) -> Unit,
    onCopyText: (label: String, text: String) -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit
) {
    if (fireStationDirectory == null) {
        item(key = "fire_loading_empty", contentType = "fire_loading_empty") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, LocalGovBdColors.current.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isBangla) "ফায়ার স্টেশন তালিকা লোড হচ্ছে..." else "Loading fire stations directory...",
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

    item(key = "fire_hero_banner", contentType = "fire_hero_banner") {
        FireStationHeroBanner(
            data = fireStationDirectory,
            isBangla = isBangla,
            onDialNumber = onDialNumber,
            onOpenOfficialPortal = {
                onOpenUrl(
                    if (isBangla) "ফায়ার সার্ভিস ও সিভিল ডিফেন্স" else "Bangladesh Fire Service & Civil Defence",
                    fireStationDirectory.officialWebsite
                )
            }
        )
    }

    item(key = "fire_division_filters", contentType = "fire_division_filters") {
        FireDivisionFilterRow(
            data = fireStationDirectory,
            selectedDivisionKey = selectedDivisionKey,
            onSelectDivisionKey = onSelectDivisionKey,
            isBangla = isBangla
        )
    }

    val selectedDivision = precomputedMemo?.selectedDivision ?: if (selectedDivisionKey == "all") {
        null
    } else {
        fireStationDirectory.divisions.firstOrNull {
            it.id == selectedDivisionKey || it.divisionEn.equals(selectedDivisionKey, ignoreCase = true)
        }
    }

    if (selectedDivision != null) {
        item(key = "fire_district_filters_${selectedDivision.id}", contentType = "fire_district_filters") {
            FireDistrictFilterRow(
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

    val filteredDivisions = precomputedMemo?.filteredDivisions ?: fireStationDirectory.divisions
        .filter { div -> selectedDivision == null || div.id == selectedDivision.id }
        .mapNotNull { div ->
            val filteredDists = div.districts
                .filter { dist -> selectedDistrict == null || dist.id == selectedDistrict.id }
                .mapNotNull { dist ->
                    val matchingStations = if (!hasQuery) {
                        dist.stations
                    } else {
                        dist.stations.filter { station ->
                            GovDirectoryRepository.matchesFireStationSearch(station, cleanQuery)
                        }
                    }
                    if (matchingStations.isEmpty()) null else dist.copy(stations = matchingStations)
                }
            if (filteredDists.isEmpty()) null else div.copy(districts = filteredDists)
        }

    val filteredDistrictTotal = precomputedMemo?.filteredDistrictTotal ?: filteredDivisions.sumOf { it.totalDistrictsCount }
    val filteredStationTotal = precomputedMemo?.filteredStationTotal ?: filteredDivisions.sumOf { it.totalStationsCount }
    val allVisibleDistrictIds = precomputedMemo?.allVisibleDistrictIds ?: filteredDivisions.flatMap { div -> div.districts.map { it.id } }

    if (filteredDivisions.isEmpty()) {
        item(key = "fire_empty_result", contentType = "fire_empty_result") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, LocalGovBdColors.current.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fire_empty_state")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isBangla) {
                            "এই অনুসন্ধানে কোনো ফায়ার স্টেশন পাওয়া যায়নি"
                        } else {
                            "No matching fire stations found"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        return
    }

    item(key = "fire_result_summary_bar", contentType = "fire_result_summary_bar") {
        val redStyle = categoryColorStyle("red")
        val allExpanded = allVisibleDistrictIds.isNotEmpty() && allVisibleDistrictIds.all { it in expandedDistrictIds }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isBangla) "বিভাগ ও জেলাভিত্তিক তালিকা" else "Division & District Directory",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!hasQuery && selectedDistrict == null && allVisibleDistrictIds.size > 1) {
                    Surface(
                        onClick = {
                            if (allExpanded) onSetAllExpanded(emptyList()) else onSetAllExpanded(allVisibleDistrictIds)
                        },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.9.dp, redStyle.cardBorder),
                        modifier = Modifier.testTag("fire_expand_all_btn")
                    ) {
                        Text(
                            text = if (allExpanded) {
                                if (isBangla) "সব গুটিয়ে নিন" else "Collapse All"
                            } else {
                                if (isBangla) "সব খুলুন" else "Expand All"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                            color = redStyle.iconTint,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = redStyle.chipBg,
                    border = BorderStroke(0.8.dp, redStyle.cardBorder)
                ) {
                    Text(
                        text = if (isBangla) {
                            "${formatStatCount(filteredDistrictTotal, true)} জেলা • ${formatStatCount(filteredStationTotal, true)} স্টেশন"
                        } else {
                            "$filteredDistrictTotal Dist • $filteredStationTotal Stations"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                        color = redStyle.iconTint,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }

    filteredDivisions.forEach { division ->
        item(key = "fire_div_hdr_${division.id}", contentType = "fire_div_hdr") {
            FireDivisionHeaderCard(
                division = division,
                isBangla = isBangla
            )
        }

        division.districts.forEach { district ->
            val autoExpand = hasQuery ||
                selectedDistrict != null ||
                (selectedDivision != null && division.districts.size == 1) ||
                district.id in expandedDistrictIds

            item(key = "fire_dist_card_${district.id}", contentType = "fire_dist_card") {
                FireDistrictCardHeader(
                    district = district,
                    expanded = autoExpand,
                    onToggleExpand = { onToggleDistrictExpanded(district.id) },
                    isBangla = isBangla
                )
            }

            if (autoExpand) {
                items(
                    items = district.stations,
                    key = { station -> station.id },
                    contentType = { "fire_station_row" }
                ) { station ->
                    FireStationRowCard(
                        station = station,
                        isBangla = isBangla,
                        onDialNumber = { onDialNumber(station.phone) },
                        onCopyNumber = { onCopyText(station.stationName, station.phone) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FireStationHeroBanner(
    data: FireStationDirectoryData,
    isBangla: Boolean,
    onDialNumber: (String) -> Unit,
    onOpenOfficialPortal: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val redStyle = categoryColorStyle("red")
    val heroBrush = remember(ext.isDark) {
        Brush.linearGradient(
            colors = if (ext.isDark) {
                listOf(Color(0xFF4B0E14), Color(0xFF5A161F), Color(0xFF0E3C2F))
            } else {
                listOf(Color(0xFFB71C1C), Color(0xFFC62828), Color(0xFF006A4E))
            }
        )
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, redStyle.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fire_hero_banner")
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
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                    modifier = Modifier.size(58.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_force_fire_service),
                        contentDescription = if (isBangla) {
                            "বাংলাদেশ ফায়ার সার্ভিস ও সিভিল ডিফেন্স লোগো"
                        } else {
                            "Bangladesh Fire Service & Civil Defence Logo"
                        },
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = if (isBangla) {
                            "বাংলাদেশ ফায়ার সার্ভিস ও সিভিল ডিফেন্স"
                        } else {
                            "Fire Service & Civil Defence"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 16.5.sp,
                            lineHeight = 22.sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = if (isBangla) {
                            "দেশের ৮টি বিভাগ ও ৬৪ জেলার সকল ফায়ার স্টেশন এবং আঞ্চলিক নিয়ন্ত্রণ অফিসের সরাসরি যোগাযোগ নম্বর"
                        } else {
                            "Official contact numbers of all fire stations and regional offices across 8 divisions & 64 districts"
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
                listOf(
                    if (isBangla) "${formatStatCount(data.totalDivisions, true)} বিভাগ" else "${data.totalDivisions} Divisions",
                    if (isBangla) "${formatStatCount(data.totalDistricts, true)} জেলা ও জোন" else "${data.totalDistricts} Districts & Zones",
                    if (isBangla) "${formatStatCount(data.totalStations, true)}টি স্টেশন ও অফিস" else "${data.totalStations} Stations & Offices"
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onDialNumber("16163") },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFFB71C1C)
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("fire_hotline_16163_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBangla) "হটলাইন ১৬১৬৩" else "Hotline 16163",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = { onDialNumber("999") },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFD54F),
                        contentColor = Color(0xFF4A1018)
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("fire_hotline_999_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Emergency,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBangla) "জরুরি ৯৯৯" else "Emergency 999",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            OutlinedButton(
                onClick = onOpenOfficialPortal,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White.copy(alpha = 0.12f),
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("fire_official_portal_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Public,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBangla) {
                        "অফিসিয়াল পোর্টাল (fireservice.gov.bd)"
                    } else {
                        "Official Portal (fireservice.gov.bd)"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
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

@Composable
private fun FireDivisionFilterRow(
    data: FireStationDirectoryData,
    selectedDivisionKey: String,
    onSelectDivisionKey: (String) -> Unit,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    val redStyle = categoryColorStyle("red")

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = if (isBangla) "বিভাগ নির্বাচন করুন" else "Select Division",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val allSelected = selectedDivisionKey == "all"
            Surface(
                onClick = { onSelectDivisionKey("all") },
                shape = RoundedCornerShape(50),
                color = if (allSelected) redStyle.iconTint else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (allSelected) redStyle.iconTint else ext.cardBorder),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("fire_div_chip_all")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (isBangla) {
                            "সকল বিভাগ (${formatStatCount(data.totalStations, true)})"
                        } else {
                            "All Divisions (${data.totalStations})"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                        color = if (allSelected) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            data.divisions.forEach { div ->
                val selected = selectedDivisionKey == div.id || selectedDivisionKey.equals(div.divisionEn, ignoreCase = true)
                val label = if (isBangla) {
                    "${div.divisionBn.removeSuffix(" বিভাগ")} (${formatStatCount(div.totalStationsCount, true)})"
                } else {
                    "${div.divisionEn} (${div.totalStationsCount})"
                }
                Surface(
                    onClick = { onSelectDivisionKey(div.id) },
                    shape = RoundedCornerShape(50),
                    color = if (selected) redStyle.iconTint else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (selected) redStyle.iconTint else ext.cardBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("fire_div_chip_${div.id}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FireDistrictFilterRow(
    division: FireDivisionGroup,
    selectedDistrictKey: String,
    onSelectDistrictKey: (String) -> Unit,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    val orangeStyle = categoryColorStyle("orange")

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = if (isBangla) {
                "${division.divisionBn}-এর জেলা ও জোনসমূহ"
            } else {
                "Districts & Zones in ${division.divisionEn}"
            },
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val allDistSelected = selectedDistrictKey == "all"
            Surface(
                onClick = { onSelectDistrictKey("all") },
                shape = RoundedCornerShape(50),
                color = if (allDistSelected) orangeStyle.iconTint else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (allDistSelected) orangeStyle.iconTint else ext.cardBorder),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("fire_dist_chip_all")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (isBangla) {
                            "সব জেলা (${formatStatCount(division.totalDistrictsCount, true)})"
                        } else {
                            "All Districts (${division.totalDistrictsCount})"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                        color = if (allDistSelected) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            division.districts.forEach { dist ->
                val selected = selectedDistrictKey == dist.id
                val shortDistLabel = if (isBangla) {
                    dist.districtBn.replace(" জেলা", "")
                } else {
                    dist.districtEn
                }
                Surface(
                    onClick = { onSelectDistrictKey(dist.id) },
                    shape = RoundedCornerShape(50),
                    color = if (selected) orangeStyle.iconTint else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (selected) orangeStyle.iconTint else ext.cardBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("fire_dist_chip_${dist.id}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "$shortDistLabel (${formatStatCount(dist.totalStationsCount, isBangla)})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FireDivisionHeaderCard(
    division: FireDivisionGroup,
    isBangla: Boolean
) {
    val redStyle = categoryColorStyle("red")
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = redStyle.circleBg.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, redStyle.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .testTag("fire_div_hdr_${division.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = redStyle.iconTint,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.LocationCity,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBangla) division.divisionBn else "${division.divisionEn} Division",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isBangla) {
                        "${formatStatCount(division.totalDistrictsCount, true)}টি জেলা/জোন • ${formatStatCount(division.totalStationsCount, true)}টি ফায়ার স্টেশন ও অফিস"
                    } else {
                        "${division.totalDistrictsCount} Districts/Zones • ${division.totalStationsCount} Stations & Offices"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FireDistrictCardHeader(
    district: FireDistrictGroup,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    val redStyle = categoryColorStyle("red")

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (expanded) redStyle.iconTint.copy(alpha = 0.45f) else ext.cardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onToggleExpand)
            .testTag("fire_dist_header_${district.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = redStyle.circleBg,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = redStyle.iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isBangla) district.districtBn else district.districtEn,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isBangla) {
                        "${district.divisionBn} • ${formatStatCount(district.totalStationsCount, true)}টি স্টেশন/অফিস"
                    } else {
                        "${district.divisionEn} Division • ${district.totalStationsCount} Stations/Offices"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = redStyle.chipBg
            ) {
                Text(
                    text = if (isBangla) "${formatStatCount(district.totalStationsCount, true)}টি" else "${district.totalStationsCount}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                    color = redStyle.iconTint,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) {
                    if (isBangla) "বন্ধ করুন" else "Collapse"
                } else {
                    if (isBangla) "খুলুন" else "Expand"
                },
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FireStationRowCard(
    station: FireStationItem,
    isBangla: Boolean,
    onDialNumber: () -> Unit,
    onCopyNumber: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val redStyle = categoryColorStyle("red")
    val tealStyle = categoryColorStyle("teal")
    val serialNum = station.serial.toIntOrNull()
    val serialDisplay = if (serialNum != null && isBangla) formatStatCount(serialNum, true) else station.serial
    val isOfficer = station.isAdministrativeOfficer

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fire_station_card_${station.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isOfficer) tealStyle.circleBg else redStyle.circleBg,
                    border = BorderStroke(
                        0.8.dp,
                        if (isOfficer) tealStyle.iconTint.copy(alpha = 0.25f) else redStyle.iconTint.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isOfficer) Icons.Rounded.Shield else Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (isOfficer) tealStyle.iconTint else redStyle.iconTint,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = station.stationName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Normal,
                            lineHeight = 20.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isBangla) {
                            "${station.districtBn} • ${station.divisionBn}"
                        } else {
                            "${station.districtEn} • ${station.divisionEn} Division"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isOfficer) tealStyle.chipBg else redStyle.chipBg,
                    border = BorderStroke(
                        0.8.dp,
                        if (isOfficer) tealStyle.cardBorder else redStyle.cardBorder
                    )
                ) {
                    Text(
                        text = "#$serialDisplay",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                        color = if (isOfficer) tealStyle.iconTint else redStyle.iconTint,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.8.dp)

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = redStyle.circleBg.copy(alpha = if (ext.isDark) 0.55f else 0.7f),
                    border = BorderStroke(0.8.dp, redStyle.cardBorder),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalPhone,
                            contentDescription = null,
                            tint = redStyle.iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = station.phone,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.4.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            softWrap = true
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onCopyNumber,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ext.cardBorder),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("fire_copy_btn_${station.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = if (isBangla) "নম্বর কপি করুন" else "Copy number",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isBangla) "কপি" else "Copy",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Button(
                        onClick = onDialNumber,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = redStyle.iconTint,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("fire_call_btn_${station.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalPhone,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBangla) "কল করুন" else "Call",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal)
                        )
                    }
                }
            }
        }
    }
}
