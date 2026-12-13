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
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPhone
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.example.model.MedicalHospitalItem
import com.example.ui.components.OrganizationLogoView
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.formatStatCount
import com.example.ui.theme.LocalGovBdColors

private const val DGHS_OFFICIAL_LOGO_URL =
    "https://commons.wikimedia.org/wiki/Special:FilePath/Directorate_General_of_Health_Services(DGHS).svg?width=300"

@Immutable
data class HospitalCategoryGroupSpec(
    val key: String,
    val chipBn: String,
    val chipEn: String,
    val titleBn: String,
    val titleEn: String,
    val subtitleBn: String,
    val subtitleEn: String,
    val colorKey: String
)

val HOSPITAL_CATEGORY_GROUPS: List<HospitalCategoryGroupSpec> = listOf(
    HospitalCategoryGroupSpec(
        key = "medical_university",
        chipBn = "মেডিকেল বিশ্ববিদ্যালয়",
        chipEn = "Medical Univ.",
        titleBn = "সরকারি মেডিকেল বিশ্ববিদ্যালয়",
        titleEn = "Government Medical Universities",
        subtitleBn = "দেশের ৫টি সরকারি মেডিকেল বিশ্ববিদ্যালয় ও নিজস্ব ওয়েবসাইট",
        subtitleEn = "5 Government Medical Universities with official portals",
        colorKey = "purple"
    ),
    HospitalCategoryGroupSpec(
        key = "specialized_hospital",
        chipBn = "বিশেষায়িত হাসপাতাল",
        chipEn = "Specialized",
        titleBn = "জাতীয় বিশেষায়িত হাসপাতাল",
        titleEn = "National Specialized Hospitals",
        subtitleBn = "নিউরো, বার্ন, ক্যান্সার, হৃদরোগ, চক্ষু, কিডনি, অর্থোপেডিক ও শিশু",
        subtitleEn = "Neurosciences, Burn, Cancer, Cardiac, Eye, Kidney & Pediatrics",
        colorKey = "pink"
    ),
    HospitalCategoryGroupSpec(
        key = "medical_college",
        chipBn = "মেডিকেল কলেজ",
        chipEn = "Medical Colleges",
        titleBn = "সরকারি মেডিকেল কলেজ হাসপাতাল",
        titleEn = "Government Medical College Hospitals",
        subtitleBn = "৮টি বিভাগের অধীন সরকারি মেডিকেল কলেজ ও ডেন্টাল হাসপাতাল",
        subtitleEn = "Government Medical & Dental Colleges across all 8 divisions",
        colorKey = "teal"
    ),
    HospitalCategoryGroupSpec(
        key = "general_hospital",
        chipBn = "জেনারেল হাসপাতাল",
        chipEn = "General Hospitals",
        titleBn = "অন্যান্য প্রধান সরকারি জেনারেল হাসপাতাল",
        titleEn = "Major Government General Hospitals",
        subtitleBn = "ঢাকা ও জেলা পর্যায়ের প্রধান সরকারি সদর ও জেনারেল হাসপাতাল",
        subtitleEn = "Major Dhaka & district government general hospitals",
        colorKey = "green"
    )
)

@Immutable
data class HospitalDivisionSpec(
    val key: String,
    val labelBn: String,
    val labelEn: String
)

@Immutable
data class HospitalsDirectoryMemo(
    val officialCount: Int,
    val categoryCounts: Map<String, Int>,
    val divisionCounts: Map<String, Int>,
    val scopeTotalCount: Int,
    val showDivisionFilter: Boolean,
    val visibleHospitals: List<MedicalHospitalItem>,
    val grouped: List<Pair<HospitalCategoryGroupSpec, List<MedicalHospitalItem>>>
)

@Composable
fun rememberHospitalsDirectoryMemo(
    allHospitals: List<MedicalHospitalItem>,
    filteredHospitals: List<MedicalHospitalItem>,
    selectedCategoryKey: String,
    selectedDivisionKey: String
): HospitalsDirectoryMemo {
    val officialCount = remember(allHospitals) {
        allHospitals.count { it.isOfficialWebsite }
    }
    val categoryCounts = remember(allHospitals) {
        allHospitals.groupingBy { it.category }.eachCount()
    }
    val showDivisionFilter = selectedCategoryKey == "all" ||
        selectedCategoryKey == "medical_college" ||
        selectedCategoryKey == "general_hospital"

    val scopeHospitals = remember(filteredHospitals, selectedCategoryKey) {
        if (selectedCategoryKey == "all") {
            filteredHospitals
        } else {
            filteredHospitals.filter { it.category == selectedCategoryKey }
        }
    }
    val divisionCounts = remember(scopeHospitals) {
        scopeHospitals.groupingBy { it.division.lowercase() }.eachCount()
    }
    val visibleHospitals = remember(scopeHospitals, showDivisionFilter, selectedDivisionKey) {
        if (!showDivisionFilter || selectedDivisionKey == "all") {
            scopeHospitals
        } else {
            scopeHospitals.filter { it.division.equals(selectedDivisionKey, ignoreCase = true) }
        }
    }
    val grouped = remember(visibleHospitals, selectedCategoryKey) {
        if (selectedCategoryKey != "all" || visibleHospitals.isEmpty()) {
            emptyList()
        } else {
            HOSPITAL_CATEGORY_GROUPS.mapNotNull { spec ->
                val itemsInGroup = visibleHospitals.filter { it.category == spec.key }
                if (itemsInGroup.isEmpty()) null else spec to itemsInGroup
            }
        }
    }
    return remember(
        officialCount,
        categoryCounts,
        divisionCounts,
        scopeHospitals.size,
        showDivisionFilter,
        visibleHospitals,
        grouped
    ) {
        HospitalsDirectoryMemo(
            officialCount = officialCount,
            categoryCounts = categoryCounts,
            divisionCounts = divisionCounts,
            scopeTotalCount = scopeHospitals.size,
            showDivisionFilter = showDivisionFilter,
            visibleHospitals = visibleHospitals,
            grouped = grouped
        )
    }
}

val HOSPITAL_DIVISIONS: List<HospitalDivisionSpec> = listOf(
    HospitalDivisionSpec("all", "সব বিভাগ", "All Divisions"),
    HospitalDivisionSpec("dhaka", "ঢাকা", "Dhaka"),
    HospitalDivisionSpec("chattogram", "চট্টগ্রাম", "Chattogram"),
    HospitalDivisionSpec("rajshahi", "রাজশাহী", "Rajshahi"),
    HospitalDivisionSpec("khulna", "খুলনা", "Khulna"),
    HospitalDivisionSpec("rangpur", "রংপুর", "Rangpur"),
    HospitalDivisionSpec("barishal", "বরিশাল", "Barishal"),
    HospitalDivisionSpec("sylhet", "সিলেট", "Sylhet"),
    HospitalDivisionSpec("mymensingh", "ময়মনসিংহ", "Mymensingh")
)

fun hospitalDivisionLabel(divisionKey: String, isBangla: Boolean): String {
    val found = HOSPITAL_DIVISIONS.firstOrNull { it.key.equals(divisionKey, ignoreCase = true) }
    return if (found != null) {
        if (isBangla) found.labelBn else found.labelEn
    } else {
        divisionKey.replaceFirstChar { it.uppercase() }
    }
}

fun hospitalCategoryColorKey(categoryKey: String): String =
    HOSPITAL_CATEGORY_GROUPS.firstOrNull { it.key == categoryKey }?.colorKey ?: "pink"

fun LazyListScope.renderMedicalHospitalsDirectory(
    allHospitals: List<MedicalHospitalItem>,
    filteredHospitals: List<MedicalHospitalItem>,
    precomputedMemo: HospitalsDirectoryMemo? = null,
    selectedCategoryKey: String,
    onSelectCategoryKey: (String) -> Unit,
    selectedDivisionKey: String,
    onSelectDivisionKey: (String) -> Unit,
    isBangla: Boolean,
    pinnedSet: Set<String>,
    onTogglePin: (String) -> Unit,
    onOpenInAppUrl: (title: String, url: String) -> Unit,
    onDialNumber: (String) -> Unit
) {
    val memo = precomputedMemo ?: run {
        val showDiv = selectedCategoryKey == "all" ||
            selectedCategoryKey == "medical_college" ||
            selectedCategoryKey == "general_hospital"
        val scope = if (selectedCategoryKey == "all") {
            filteredHospitals
        } else {
            filteredHospitals.filter { it.category == selectedCategoryKey }
        }
        val visible = if (!showDiv || selectedDivisionKey == "all") {
            scope
        } else {
            scope.filter { it.division.equals(selectedDivisionKey, ignoreCase = true) }
        }
        val grp = if (selectedCategoryKey == "all" && visible.isNotEmpty()) {
            HOSPITAL_CATEGORY_GROUPS.mapNotNull { spec ->
                val itemsInGroup = visible.filter { it.category == spec.key }
                if (itemsInGroup.isEmpty()) null else spec to itemsInGroup
            }
        } else emptyList()
        HospitalsDirectoryMemo(
            officialCount = allHospitals.count { it.isOfficialWebsite },
            categoryCounts = allHospitals.groupingBy { it.category }.eachCount(),
            divisionCounts = scope.groupingBy { it.division.lowercase() }.eachCount(),
            scopeTotalCount = scope.size,
            showDivisionFilter = showDiv,
            visibleHospitals = visible,
            grouped = grp
        )
    }

    item(key = "hosp_overview_banner", contentType = "hosp_overview_banner") {
        HospitalsDirectoryOverviewCard(
            totalCount = allHospitals.size,
            officialCount = memo.officialCount,
            isBangla = isBangla
        )
    }

    item(key = "hosp_category_filter_row", contentType = "hosp_category_filter_row") {
        HospitalCategoryFilterRow(
            allHospitalsCount = allHospitals.size,
            categoryCounts = memo.categoryCounts,
            selectedCategoryKey = selectedCategoryKey,
            onSelectCategoryKey = onSelectCategoryKey,
            isBangla = isBangla
        )
    }

    if (memo.showDivisionFilter) {
        item(key = "hosp_division_filter_row", contentType = "hosp_division_filter_row") {
            HospitalDivisionFilterRow(
                scopeTotalCount = memo.scopeTotalCount,
                divisionCounts = memo.divisionCounts,
                selectedDivisionKey = selectedDivisionKey,
                onSelectDivisionKey = onSelectDivisionKey,
                isBangla = isBangla
            )
        }
    }

    val visibleHospitals = memo.visibleHospitals

    if (visibleHospitals.isEmpty()) {
        item(key = "hosp_empty_state", contentType = "hosp_empty_state") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, LocalGovBdColors.current.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hosp_empty_filter")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isBangla) {
                            "এই ফিল্টারে কোনো হাসপাতাল বা মেডিকেল কলেজ পাওয়া যায়নি"
                        } else {
                            "No matching hospitals or medical colleges found"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        return
    }

    if (selectedCategoryKey == "all") {
        memo.grouped.forEach { (spec, groupItems) ->
            item(key = "hosp_grp_hdr_${spec.key}", contentType = "hosp_section_header") {
                HospitalSectionHeaderCard(
                    spec = spec,
                    count = groupItems.size,
                    isBangla = isBangla
                )
            }
            items(
                items = groupItems,
                key = { "hosp_item_${it.id}" },
                contentType = { "hospital_card" }
            ) { hosp ->
                HospitalCard(
                    item = hosp,
                    colorKey = spec.colorKey,
                    isBangla = isBangla,
                    isPinned = hosp.id in pinnedSet,
                    onTogglePin = { onTogglePin(hosp.id) },
                    onOpenInAppUrl = {
                        onOpenInAppUrl(if (isBangla) hosp.nameBn else hosp.nameEn, hosp.websiteUrl)
                    },
                    onDialNumber = onDialNumber
                )
            }
        }
    } else {
        val activeSpec = HOSPITAL_CATEGORY_GROUPS.firstOrNull { it.key == selectedCategoryKey }
        if (activeSpec != null) {
            item(key = "hosp_grp_hdr_${activeSpec.key}", contentType = "hosp_section_header") {
                HospitalSectionHeaderCard(
                    spec = activeSpec,
                    count = visibleHospitals.size,
                    isBangla = isBangla
                )
            }
        }
        items(
            items = visibleHospitals,
            key = { "hosp_item_${it.id}" },
            contentType = { "hospital_card" }
        ) { hosp ->
            HospitalCard(
                item = hosp,
                colorKey = hospitalCategoryColorKey(hosp.category),
                isBangla = isBangla,
                isPinned = hosp.id in pinnedSet,
                onTogglePin = { onTogglePin(hosp.id) },
                onOpenInAppUrl = {
                    onOpenInAppUrl(if (isBangla) hosp.nameBn else hosp.nameEn, hosp.websiteUrl)
                },
                onDialNumber = onDialNumber
            )
        }
    }
}

@Composable
private fun HospitalsDirectoryOverviewCard(
    totalCount: Int,
    officialCount: Int,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    val pinkStyle = categoryColorStyle("pink")
    val bgBrush = remember(pinkStyle.cardBgStart, pinkStyle.cardBgEnd) {
        Brush.linearGradient(colors = listOf(pinkStyle.cardBgStart, pinkStyle.cardBgEnd))
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, pinkStyle.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hosp_overview_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgBrush)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OrganizationLogoView(
                logoUrl = DGHS_OFFICIAL_LOGO_URL,
                fallbackIcon = Icons.Rounded.LocalHospital,
                colorKey = "pink",
                contentDescription = "DGHS Bangladesh",
                size = 46.dp,
                isGovtEntity = true,
                itemId = "dghs",
                portalUrl = "https://dghs.gov.bd"
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = if (isBangla) {
                        "মোট ${formatStatCount(totalCount, true)}টি সরকারি স্বাস্থ্য প্রতিষ্ঠান"
                    } else {
                        "$totalCount Public Medical Institutions"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isBangla) {
                        "${formatStatCount(officialCount, true)}টি নিজস্ব অফিসিয়াল ওয়েবসাইট ও কেন্দ্রীয় পোর্টাল — সব লিংক অ্যাপের ভেতরেই খুলবে"
                    } else {
                        "$officialCount official websites & national portals — opens inside In-App WebView"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (ext.isDark) MaterialTheme.colorScheme.onSurfaceVariant else pinkStyle.iconTint,
                    textAlign = TextAlign.Justify
                )
            }
        }
    }
}

@Composable
private fun HospitalCategoryFilterRow(
    allHospitalsCount: Int,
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
            .testTag("hosp_category_filters"),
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
                .testTag("hosp_cat_all")
        ) {
            Text(
                text = if (isBangla) {
                    "সব (${formatStatCount(allHospitalsCount, true)})"
                } else {
                    "All ($allHospitalsCount)"
                },
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                color = if (allSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                maxLines = 1,
                softWrap = false
            )
        }

        HOSPITAL_CATEGORY_GROUPS.forEach { spec ->
            val count = categoryCounts[spec.key] ?: 0
            val selected = selectedCategoryKey == spec.key
            val style = categoryColorStyle(spec.colorKey)
            Surface(
                onClick = { onSelectCategoryKey(spec.key) },
                shape = RoundedCornerShape(50),
                color = if (selected) style.iconGradEnd else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (selected) style.iconGradEnd else ext.cardBorder),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("hosp_cat_${spec.key}")
            ) {
                Text(
                    text = if (isBangla) {
                        "${spec.chipBn} (${formatStatCount(count, true)})"
                    } else {
                        "${spec.chipEn} ($count)"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun HospitalDivisionFilterRow(
    scopeTotalCount: Int,
    divisionCounts: Map<String, Int>,
    selectedDivisionKey: String,
    onSelectDivisionKey: (String) -> Unit,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    val tealStyle = categoryColorStyle("teal")
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = if (isBangla) "বিভাগ অনুযায়ী ফিল্টার (৮ বিভাগ):" else "Filter by Division (8 Divisions):",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .testTag("hosp_division_filters"),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            HOSPITAL_DIVISIONS.forEach { div ->
                val count = if (div.key == "all") {
                    scopeTotalCount
                } else {
                    divisionCounts[div.key.lowercase()] ?: 0
                }
                val selected = selectedDivisionKey == div.key
                Surface(
                    onClick = { onSelectDivisionKey(div.key) },
                    shape = RoundedCornerShape(50),
                    color = if (selected) tealStyle.iconGradEnd else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (selected) tealStyle.iconGradEnd else tealStyle.cardBorder
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("hosp_div_${div.key}")
                ) {
                    Text(
                        text = if (isBangla) {
                            "${div.labelBn} (${formatStatCount(count, true)})"
                        } else {
                            "${div.labelEn} ($count)"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                        color = if (selected) Color.White else if (ext.isDark) MaterialTheme.colorScheme.onSurface else tealStyle.iconTint,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun HospitalSectionHeaderCard(
    spec: HospitalCategoryGroupSpec,
    count: Int,
    isBangla: Boolean
) {
    val style = categoryColorStyle(spec.colorKey)
    val bgBrush = remember(style.cardBgStart, style.cardBgEnd) {
        Brush.linearGradient(listOf(style.cardBgStart, style.cardBgEnd))
    }
    val iconBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.linearGradient(listOf(style.iconGradStart, style.iconGradEnd))
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, style.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hosp_section_hdr_${spec.key}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgBrush)
                .padding(horizontal = 14.dp, vertical = 10.dp),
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
                    imageVector = Icons.Rounded.LocalHospital,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBangla) spec.titleBn else spec.titleEn,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isBangla) spec.subtitleBn else spec.subtitleEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Justify
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = style.iconGradEnd.copy(alpha = 0.14f),
                border = BorderStroke(0.8.dp, style.cardBorder)
            ) {
                Text(
                    text = if (isBangla) "${formatStatCount(count, true)}টি" else "$count",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                    color = style.iconTint,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun HospitalCard(
    item: MedicalHospitalItem,
    colorKey: String,
    isBangla: Boolean,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onOpenInAppUrl: () -> Unit,
    onDialNumber: (String) -> Unit
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    val style = categoryColorStyle(colorKey)
    val primaryName = if (isBangla) item.nameBn else item.nameEn
    val secondaryName = if (isBangla) item.nameEn else item.nameBn
    val areaText = if (isBangla) item.areaBn else item.areaEn
    val divisionText = hospitalDivisionLabel(item.division, isBangla)
    val isOfficial = item.isOfficialWebsite

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            if (isPinned) 1.5.dp else 1.dp,
            if (isPinned) ext.amberText.copy(alpha = 0.7f) else ext.cardBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onOpenInAppUrl,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePin()
                }
            )
            .testTag("hosp_card_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OrganizationLogoView(
                    logoUrl = item.logoUrl.ifBlank { DGHS_OFFICIAL_LOGO_URL },
                    fallbackIcon = Icons.Rounded.LocalHospital,
                    colorKey = colorKey,
                    contentDescription = primaryName,
                    size = 48.dp,
                    isGovtEntity = true,
                    itemId = item.id,
                    portalUrl = item.websiteUrl
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = primaryName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = secondaryName,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onTogglePin,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("hosp_pin_${item.id}")
                ) {
                    Icon(
                        imageVector = if (isPinned) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                        contentDescription = if (isPinned) "Unpin" else "Pin",
                        tint = if (isPinned) ext.amberText else ext.textMuted
                    )
                }
            }

            // Location + Division + Link Type Badges
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (areaText.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = style.chipBg,
                        border = BorderStroke(0.7.dp, style.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = style.iconTint,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "$areaText • ${if (isBangla) "$divisionText বিভাগ" else "$divisionText Div."}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = if (ext.isDark) MaterialTheme.colorScheme.onSurface else style.iconTint
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isOfficial) ext.verifiedText.copy(alpha = 0.12f) else ext.softMintBg,
                    border = BorderStroke(
                        0.7.dp,
                        if (isOfficial) ext.verifiedText.copy(alpha = 0.28f) else ext.cardBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isOfficial) Icons.Rounded.Verified else Icons.Rounded.Public,
                            contentDescription = null,
                            tint = if (isOfficial) ext.verifiedText else ext.softMintText,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (isOfficial) {
                                if (isBangla) "নিজস্ব ওয়েবসাইট • ${item.domainDisplay}" else "Own Site • ${item.domainDisplay}"
                            } else {
                                if (isBangla) "কেন্দ্রীয় পোর্টাল • ${item.domainDisplay}" else "Govt Portal • ${item.domainDisplay}"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Normal,
                                fontSize = 10.5.sp
                            ),
                            color = if (isOfficial) ext.verifiedText else ext.softMintText
                        )
                    }
                }

                if (item.hotline.isNotBlank()) {
                    Surface(
                        onClick = { onDialNumber(item.hotline) },
                        shape = RoundedCornerShape(8.dp),
                        color = ext.emergencyBg,
                        border = BorderStroke(0.7.dp, ext.emergencyBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalPhone,
                                contentDescription = "Call ${item.hotline}",
                                tint = ext.emergencyAccent,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = item.hotline,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = ext.emergencyAccent
                            )
                        }
                    }
                }
            }

            // Smart Link Action CTA (Official Website vs View Govt Portal — always In-App WebView)
            if (isOfficial) {
                Button(
                    onClick = onOpenInAppUrl,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = style.iconGradEnd,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("hosp_open_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBangla) "সেবায় যান" else "Go to Service",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal)
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onOpenInAppUrl,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, style.iconGradEnd.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (ext.isDark) MaterialTheme.colorScheme.onSurface else style.iconTint
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("hosp_open_${item.id}")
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
                }
            }
        }
    }
}
