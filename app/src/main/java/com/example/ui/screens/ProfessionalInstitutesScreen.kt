package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items as lazyRowItems
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalLibrary
import androidx.compose.material.icons.rounded.LocalPostOffice
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.data.GovDirectoryRepository
import com.example.model.CollegeSchoolInstituteItem
import com.example.model.GovtTechnicalInstituteItem
import com.example.model.MadrasahInstituteItem
import com.example.model.ProfessionalInstituteItem
import com.example.model.SchoolInstituteItem
import com.example.model.TechnicalInstituteItem
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.formatStatCount
import com.example.ui.components.resolveBundledLogoRes
import com.example.ui.theme.LocalGovBdColors

internal fun TechnicalInstituteItem.toInstituteRecord(): ProfessionalInstituteItem =
    ProfessionalInstituteItem(
        eiinNo = eiinNo,
        instituteName = instituteName,
        divisionName = divisionName,
        districtName = districtName,
        thanaName = thanaName,
        postOfficeName = postOfficeName,
        instituteTypeName = instituteTypeName,
        educationLevelName = educationLevelName,
        email = email,
        managementName = managementName,
        isMpo = isMpo,
        instituteForWhom = instituteForWhom,
        geographicalPositionName = geographicalPositionName,
        areaStatusName = areaStatusName
    )

internal fun GovtTechnicalInstituteItem.toInstituteRecord(): ProfessionalInstituteItem =
    ProfessionalInstituteItem(
        eiinNo = eiinNo,
        instituteName = instituteName,
        divisionName = divisionName,
        districtName = districtName,
        thanaName = thanaName,
        postOfficeName = postOfficeName,
        instituteTypeName = instituteTypeName,
        educationLevelName = educationLevelName,
        email = email,
        managementName = managementName,
        isMpo = isMpo,
        instituteForWhom = instituteForWhom,
        geographicalPositionName = geographicalPositionName,
        areaStatusName = areaStatusName
    )

internal fun CollegeSchoolInstituteItem.toInstituteRecord(): ProfessionalInstituteItem =
    ProfessionalInstituteItem(
        eiinNo = eiinNo,
        instituteName = instituteName,
        divisionName = divisionName,
        districtName = districtName,
        thanaName = thanaName,
        postOfficeName = postOfficeName,
        instituteTypeName = instituteTypeName,
        educationLevelName = educationLevelName,
        email = email,
        managementName = managementName,
        isMpo = isMpo,
        instituteForWhom = instituteForWhom,
        geographicalPositionName = geographicalPositionName,
        areaStatusName = areaStatusName
    )

internal fun MadrasahInstituteItem.toInstituteRecord(): ProfessionalInstituteItem =
    ProfessionalInstituteItem(
        eiinNo = eiinNo,
        instituteName = instituteName,
        divisionName = divisionName,
        districtName = districtName,
        thanaName = thanaName,
        postOfficeName = postOfficeName,
        instituteTypeName = instituteTypeName,
        educationLevelName = educationLevelName,
        email = email,
        managementName = managementName,
        isMpo = isMpo,
        instituteForWhom = instituteForWhom,
        geographicalPositionName = geographicalPositionName,
        areaStatusName = areaStatusName
    )

internal fun SchoolInstituteItem.toInstituteRecord(): ProfessionalInstituteItem =
    ProfessionalInstituteItem(
        eiinNo = eiinNo,
        instituteName = instituteName,
        divisionName = divisionName,
        districtName = districtName,
        thanaName = thanaName,
        postOfficeName = postOfficeName,
        instituteTypeName = instituteTypeName,
        educationLevelName = educationLevelName,
        email = email,
        managementName = managementName,
        isMpo = isMpo,
        instituteForWhom = instituteForWhom,
        geographicalPositionName = geographicalPositionName,
        areaStatusName = areaStatusName
    )

@Immutable
data class InstituteDirectoryMemo(
    val totalCount: Int,
    val distinctDistrictCount: Int,
    val divisions: List<String>,
    val districts: List<String>,
    val thanas: List<String>,
    val instituteTypes: List<String>,
    val educationLevels: List<String>,
    val filtered: List<ProfessionalInstituteItem>
)

@Immutable
data class MappedInstituteDirectoryMemo<T>(
    val rawByEiin: Map<String, T>,
    val memo: InstituteDirectoryMemo
)

@Composable
fun rememberSchoolDirectoryMemo(
    allInstitutes: List<SchoolInstituteItem>,
    query: String,
    selectedDivision: String,
    selectedDistrict: String,
    selectedThana: String,
    selectedEducationLevel: String,
    enableTypoTolerantSearch: Boolean
): InstituteDirectoryMemo {
    val baseSummary = remember(allInstitutes) {
        val divs = LinkedHashSet<String>(16)
        val dists = LinkedHashSet<String>(80)
        val types = LinkedHashSet<String>(8)
        val levels = LinkedHashSet<String>(16)
        for (item in allInstitutes) {
            val div = item.divisionName.trim()
            if (div.isNotEmpty()) divs.add(div)
            val dist = item.districtName.trim()
            if (dist.isNotEmpty()) dists.add(dist)
            val tp = item.instituteTypeName.trim()
            if (tp.isNotEmpty()) types.add(tp)
            val lvl = item.educationLevelName.trim()
            if (lvl.isNotEmpty()) levels.add(lvl)
        }
        Triple(
            divs.sorted(),
            dists.size,
            types.sorted() to levels.sorted()
        )
    }

    val divisionScoped = remember(allInstitutes, selectedDivision) {
        if (selectedDivision == "all") allInstitutes
        else allInstitutes.filter { it.divisionName.equals(selectedDivision, ignoreCase = true) }
    }

    val districts = remember(divisionScoped) {
        divisionScoped.asSequence()
            .map { it.districtName.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()
            .toList()
    }

    val districtScoped = remember(divisionScoped, selectedDistrict) {
        if (selectedDistrict == "all") divisionScoped
        else divisionScoped.filter { it.districtName.equals(selectedDistrict, ignoreCase = true) }
    }

    val thanas = remember(districtScoped) {
        districtScoped.asSequence()
            .map { normalizeProfFilterSpace(it.thanaName) }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()
            .toList()
    }

    val thanaScoped = remember(districtScoped, selectedThana) {
        if (selectedThana == "all") districtScoped
        else {
            val normTarget = normalizeProfFilterSpace(selectedThana)
            districtScoped.filter {
                normalizeProfFilterSpace(it.thanaName).equals(normTarget, ignoreCase = true)
            }
        }
    }

    val levelScoped = remember(thanaScoped, selectedEducationLevel) {
        if (selectedEducationLevel == "all") thanaScoped
        else thanaScoped.filter { it.educationLevelName.equals(selectedEducationLevel, ignoreCase = true) }
    }

    val filteredRecords = remember(levelScoped, query, enableTypoTolerantSearch) {
        val matched = if (query.isBlank()) {
            levelScoped
        } else {
            GovDirectoryRepository.searchSchoolInstitutes(
                items = levelScoped,
                rawQuery = query,
                enableTypoTolerance = enableTypoTolerantSearch
            )
        }
        matched.map { it.toInstituteRecord() }
    }

    return remember(
        allInstitutes.size,
        baseSummary,
        districts,
        thanas,
        filteredRecords
    ) {
        InstituteDirectoryMemo(
            totalCount = allInstitutes.size,
            distinctDistrictCount = baseSummary.second,
            divisions = baseSummary.first,
            districts = districts,
            thanas = thanas,
            instituteTypes = baseSummary.third.first,
            educationLevels = baseSummary.third.second,
            filtered = filteredRecords
        )
    }
}

@Composable
fun rememberInstituteDirectoryMemo(
    allInstitutes: List<ProfessionalInstituteItem>,
    query: String,
    selectedDivision: String,
    selectedDistrict: String,
    selectedThana: String,
    selectedEducationLevel: String,
    enableTypoTolerantSearch: Boolean
): InstituteDirectoryMemo {
    val baseSummary = remember(allInstitutes) {
        val divs = LinkedHashSet<String>(16)
        val dists = LinkedHashSet<String>(80)
        val types = LinkedHashSet<String>(8)
        val levels = LinkedHashSet<String>(16)
        for (item in allInstitutes) {
            val div = item.divisionName.trim()
            if (div.isNotEmpty()) divs.add(div)
            val dist = item.districtName.trim()
            if (dist.isNotEmpty()) dists.add(dist)
            val tp = item.instituteTypeName.trim()
            if (tp.isNotEmpty()) types.add(tp)
            val lvl = item.educationLevelName.trim()
            if (lvl.isNotEmpty()) levels.add(lvl)
        }
        Triple(
            divs.sorted(),
            dists.size,
            types.sorted() to levels.sorted()
        )
    }

    val divisionScoped = remember(allInstitutes, selectedDivision) {
        if (selectedDivision == "all") allInstitutes
        else allInstitutes.filter { it.divisionName.equals(selectedDivision, ignoreCase = true) }
    }

    val districts = remember(divisionScoped) {
        divisionScoped.asSequence()
            .map { it.districtName.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()
            .toList()
    }

    val districtScoped = remember(divisionScoped, selectedDistrict) {
        if (selectedDistrict == "all") divisionScoped
        else divisionScoped.filter { it.districtName.equals(selectedDistrict, ignoreCase = true) }
    }

    val thanas = remember(districtScoped) {
        districtScoped.asSequence()
            .map { normalizeProfFilterSpace(it.thanaName) }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()
            .toList()
    }

    val thanaScoped = remember(districtScoped, selectedThana) {
        if (selectedThana == "all") districtScoped
        else {
            val normTarget = normalizeProfFilterSpace(selectedThana)
            districtScoped.filter {
                normalizeProfFilterSpace(it.thanaName).equals(normTarget, ignoreCase = true)
            }
        }
    }

    val levelScoped = remember(thanaScoped, selectedEducationLevel) {
        if (selectedEducationLevel == "all") thanaScoped
        else thanaScoped.filter { it.educationLevelName.equals(selectedEducationLevel, ignoreCase = true) }
    }

    val filteredRecords = remember(levelScoped, query, enableTypoTolerantSearch) {
        if (query.isBlank()) {
            levelScoped
        } else {
            levelScoped.filter {
                GovDirectoryRepository.matchesProfessionalInstituteSearch(
                    item = it,
                    rawQuery = query,
                    enableTypoTolerance = enableTypoTolerantSearch
                )
            }
        }
    }

    return remember(
        allInstitutes.size,
        baseSummary,
        districts,
        thanas,
        filteredRecords
    ) {
        InstituteDirectoryMemo(
            totalCount = allInstitutes.size,
            distinctDistrictCount = baseSummary.second,
            divisions = baseSummary.first,
            districts = districts,
            thanas = thanas,
            instituteTypes = baseSummary.third.first,
            educationLevels = baseSummary.third.second,
            filtered = filteredRecords
        )
    }
}

@Composable
fun <T> rememberMappedInstituteDirectoryMemo(
    allInstitutes: List<T>,
    toRecord: (T) -> ProfessionalInstituteItem,
    getEiin: (T) -> String,
    query: String,
    selectedDivision: String,
    selectedDistrict: String,
    selectedThana: String,
    selectedEducationLevel: String,
    enableTypoTolerantSearch: Boolean
): MappedInstituteDirectoryMemo<T> {
    val mapped = remember(allInstitutes) {
        val records = ArrayList<ProfessionalInstituteItem>(allInstitutes.size)
        val byEiin = HashMap<String, T>(allInstitutes.size)
        for (item in allInstitutes) {
            records.add(toRecord(item))
            byEiin[getEiin(item)] = item
        }
        records to byEiin
    }
    val memo = rememberInstituteDirectoryMemo(
        allInstitutes = mapped.first,
        query = query,
        selectedDivision = selectedDivision,
        selectedDistrict = selectedDistrict,
        selectedThana = selectedThana,
        selectedEducationLevel = selectedEducationLevel,
        enableTypoTolerantSearch = enableTypoTolerantSearch
    )
    return remember(mapped.second, memo) {
        MappedInstituteDirectoryMemo(
            rawByEiin = mapped.second,
            memo = memo
        )
    }
}

internal fun normalizeProfFilterSpace(value: String): String =
    value.trim().replace(Regex("\\s+"), " ")

internal data class ProfessionalDisciplineVisual(
    val icon: ImageVector,
    val colorKey: String
)

internal fun professionalDisciplineVisual(item: ProfessionalInstituteItem): ProfessionalDisciplineVisual {
    val combined = "${item.educationLevelName} ${item.instituteName}".uppercase()
    return when {
        combined.contains("HOMOEOPATHIC") ||
            combined.contains("HOMEOPATHIC") ||
            combined.contains("UNANI") ||
            combined.contains("AYURVEDIC") ||
            combined.contains("AUVEDIC") ||
            combined.contains("MEDICAL") ||
            combined.contains("DENTAL") -> ProfessionalDisciplineVisual(
            icon = Icons.Rounded.LocalHospital,
            colorKey = "pink"
        )
        combined.contains("NURSING") ||
            combined.contains("NURSHING") ||
            combined.contains("MIDWIFERY") ||
            combined.contains("HEALTH") ||
            combined.contains("PARAMEDICAL") -> ProfessionalDisciplineVisual(
            icon = Icons.Rounded.MedicalServices,
            colorKey = "pink"
        )
        combined.contains("LAW") -> ProfessionalDisciplineVisual(
            icon = Icons.Rounded.Gavel,
            colorKey = "amber"
        )
        combined.contains("ART") ||
            combined.contains("SHILPA") ||
            combined.contains("MUSIC") -> ProfessionalDisciplineVisual(
            icon = Icons.Rounded.Palette,
            colorKey = "purple"
        )
        combined.contains("TEXTILE") ||
            combined.contains("ENGINEERING") ||
            combined.contains("TECHNICAL") ||
            combined.contains("POLYTECHNIC") ||
            combined.contains("COMPUTER") ||
            combined.contains("TECHNOLOGY") ||
            combined.contains("TELECOM") -> ProfessionalDisciplineVisual(
            icon = Icons.Rounded.Engineering,
            colorKey = "indigo"
        )
        combined.contains("AGRICULTURE") ||
            combined.contains("FISHER") ||
            combined.contains("FOREST") ||
            combined.contains("VETERINARY") ||
            combined.contains("LIVESTOCK") -> ProfessionalDisciplineVisual(
            icon = Icons.Rounded.Agriculture,
            colorKey = "green"
        )
        combined.contains("LIBRARY") -> ProfessionalDisciplineVisual(
            icon = Icons.Rounded.LocalLibrary,
            colorKey = "teal"
        )
        combined.contains("MANAGEMENT") ||
            combined.contains("BUSINESS") ||
            combined.contains("COMMERCE") -> ProfessionalDisciplineVisual(
            icon = Icons.Rounded.AccountBalance,
            colorKey = "blue"
        )
        else -> ProfessionalDisciplineVisual(
            icon = Icons.Rounded.School,
            colorKey = "cyan"
        )
    }
}

@Composable
internal fun ProfessionalInstituteBadge(
    item: ProfessionalInstituteItem,
    size: Dp = 46.dp,
    itemId: String = item.id
) {
    val visual = professionalDisciplineVisual(item)
    val style = categoryColorStyle(visual.colorKey)
    val bundledRes = resolveBundledLogoRes(id = itemId)

    if (bundledRes != null) {
        Surface(
            shape = RoundedCornerShape(13.dp),
            color = Color.White,
            border = BorderStroke(1.dp, style.cardBorder),
            modifier = Modifier.size(size)
        ) {
            Image(
                painter = painterResource(id = bundledRes),
                contentDescription = item.instituteName,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
            )
        }
    } else {
        val badgeBrush = remember(style.iconGradStart, style.iconGradEnd) {
            Brush.linearGradient(colors = listOf(style.iconGradStart, style.iconGradEnd))
        }
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(13.dp))
                .background(badgeBrush),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = visual.icon,
                contentDescription = item.instituteName,
                tint = Color.White,
                modifier = Modifier.size(size * 0.52f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.renderProfessionalInstitutesDirectory(
    allInstitutes: List<ProfessionalInstituteItem>,
    precomputedMemo: InstituteDirectoryMemo? = null,
    query: String,
    selectedDivision: String,
    onSelectDivision: (String) -> Unit,
    selectedDistrict: String,
    onSelectDistrict: (String) -> Unit,
    selectedThana: String,
    onSelectThana: (String) -> Unit,
    selectedEducationLevel: String,
    onSelectEducationLevel: (String) -> Unit,
    onResetFilters: () -> Unit,
    enableTypoTolerantSearch: Boolean,
    isBangla: Boolean,
    pinnedSet: Set<String>,
    onTogglePin: (String) -> Unit,
    onSelectInstitute: (ProfessionalInstituteItem) -> Unit
) {
    renderInstituteDirectoryInternal(
        allInstitutes = if (precomputedMemo != null) emptyList() else allInstitutes,
        precomputedMemo = precomputedMemo,
        idPrefix = "prof",
        bannerTitleBn = "পেশাভিত্তিক শিক্ষা প্রতিষ্ঠান",
        bannerTitleEn = "Professional Education Institutes",
        bannerSubtitleBn = "প্রতিষ্ঠানের EIIN, বিভাগ, জেলা, থানা, পোস্ট অফিস, ইমেইল ও ধরন",
        bannerSubtitleEn = "Browse verified EIIN, division, district, thana, email & type",
        bannerGradientDark = listOf(Color(0xFF0A2838), Color(0xFF0E4554), Color(0xFF12636F)),
        bannerGradientLight = listOf(Color(0xFF0A4D68), Color(0xFF0E7490), Color(0xFF0D9488)),
        overviewIcon = Icons.Rounded.School,
        accentColorKey = "teal",
        query = query,
        selectedDivision = selectedDivision,
        onSelectDivision = onSelectDivision,
        selectedDistrict = selectedDistrict,
        onSelectDistrict = onSelectDistrict,
        selectedThana = selectedThana,
        onSelectThana = onSelectThana,
        selectedEducationLevel = selectedEducationLevel,
        onSelectEducationLevel = onSelectEducationLevel,
        onResetFilters = onResetFilters,
        enableTypoTolerantSearch = enableTypoTolerantSearch,
        isBangla = isBangla,
        pinnedSet = pinnedSet,
        onTogglePin = onTogglePin,
        onSelectInstitute = onSelectInstitute
    )
}

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.renderTechnicalInstitutesDirectory(
    allInstitutes: List<TechnicalInstituteItem>,
    precomputedMapped: MappedInstituteDirectoryMemo<TechnicalInstituteItem>? = null,
    query: String,
    selectedDivision: String,
    onSelectDivision: (String) -> Unit,
    selectedDistrict: String,
    onSelectDistrict: (String) -> Unit,
    selectedThana: String,
    onSelectThana: (String) -> Unit,
    selectedEducationLevel: String,
    onSelectEducationLevel: (String) -> Unit,
    onResetFilters: () -> Unit,
    enableTypoTolerantSearch: Boolean,
    isBangla: Boolean,
    pinnedSet: Set<String>,
    onTogglePin: (String) -> Unit,
    onSelectInstitute: (TechnicalInstituteItem) -> Unit
) {
    val mapped = if (precomputedMapped != null) emptyList() else allInstitutes.map { it.toInstituteRecord() }
    val rawByEiin = precomputedMapped?.rawByEiin ?: allInstitutes.associateBy { it.eiinNo }
    renderInstituteDirectoryInternal(
        allInstitutes = mapped,
        precomputedMemo = precomputedMapped?.memo,
        idPrefix = "tech",
        bannerTitleBn = "স্বতন্ত্র কারিগরি",
        bannerTitleEn = "Independent Technical Institutes",
        bannerSubtitleBn = "সকল স্বতন্ত্র কারিগরি প্রতিষ্ঠানের EIIN, বিভাগ, জেলা, থানা, স্তর ও বিস্তারিত তথ্য",
        bannerSubtitleEn = "Browse verified technical institutes by EIIN, division, district, thana & level",
        bannerGradientDark = listOf(Color(0xFF1B1F4B), Color(0xFF283593), Color(0xFF3949AB)),
        bannerGradientLight = listOf(Color(0xFF283593), Color(0xFF3949AB), Color(0xFF1E88E5)),
        overviewIcon = Icons.Rounded.Engineering,
        accentColorKey = "indigo",
        query = query,
        selectedDivision = selectedDivision,
        onSelectDivision = onSelectDivision,
        selectedDistrict = selectedDistrict,
        onSelectDistrict = onSelectDistrict,
        selectedThana = selectedThana,
        onSelectThana = onSelectThana,
        selectedEducationLevel = selectedEducationLevel,
        onSelectEducationLevel = onSelectEducationLevel,
        onResetFilters = onResetFilters,
        enableTypoTolerantSearch = enableTypoTolerantSearch,
        isBangla = isBangla,
        pinnedSet = pinnedSet,
        onTogglePin = onTogglePin,
        onSelectInstitute = { record ->
            rawByEiin[record.eiinNo]?.let(onSelectInstitute)
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.renderGovtTechnicalInstitutesDirectory(
    allInstitutes: List<GovtTechnicalInstituteItem>,
    precomputedMapped: MappedInstituteDirectoryMemo<GovtTechnicalInstituteItem>? = null,
    query: String,
    selectedDivision: String,
    onSelectDivision: (String) -> Unit,
    selectedDistrict: String,
    onSelectDistrict: (String) -> Unit,
    selectedThana: String,
    onSelectThana: (String) -> Unit,
    selectedEducationLevel: String,
    onSelectEducationLevel: (String) -> Unit,
    onResetFilters: () -> Unit,
    enableTypoTolerantSearch: Boolean,
    isBangla: Boolean,
    pinnedSet: Set<String>,
    onTogglePin: (String) -> Unit,
    onSelectInstitute: (GovtTechnicalInstituteItem) -> Unit
) {
    val mapped = if (precomputedMapped != null) emptyList() else allInstitutes.map { it.toInstituteRecord() }
    val rawByEiin = precomputedMapped?.rawByEiin ?: allInstitutes.associateBy { it.eiinNo }
    renderInstituteDirectoryInternal(
        allInstitutes = mapped,
        precomputedMemo = precomputedMapped?.memo,
        idPrefix = "govt_tech",
        bannerTitleBn = "সরকারি কারিগরি",
        bannerTitleEn = "Government Technical Institutes",
        bannerSubtitleBn = "সকল সরকারি কারিগরি প্রতিষ্ঠানের EIIN, বিভাগ, জেলা, থানা, স্তর ও বিস্তারিত তথ্য",
        bannerSubtitleEn = "Browse verified govt technical institutes by EIIN, division, district, thana & level",
        bannerGradientDark = listOf(Color(0xFF063226), Color(0xFF0B4F3C), Color(0xFF126B50)),
        bannerGradientLight = listOf(Color(0xFF005B41), Color(0xFF00815D), Color(0xFF0F9D75)),
        overviewIcon = Icons.Rounded.Engineering,
        accentColorKey = "green",
        query = query,
        selectedDivision = selectedDivision,
        onSelectDivision = onSelectDivision,
        selectedDistrict = selectedDistrict,
        onSelectDistrict = onSelectDistrict,
        selectedThana = selectedThana,
        onSelectThana = onSelectThana,
        selectedEducationLevel = selectedEducationLevel,
        onSelectEducationLevel = onSelectEducationLevel,
        onResetFilters = onResetFilters,
        enableTypoTolerantSearch = enableTypoTolerantSearch,
        isBangla = isBangla,
        pinnedSet = pinnedSet,
        onTogglePin = onTogglePin,
        onSelectInstitute = { record ->
            rawByEiin[record.eiinNo]?.let(onSelectInstitute)
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.renderCollegeSchoolInstitutesDirectory(
    allInstitutes: List<CollegeSchoolInstituteItem>,
    precomputedMapped: MappedInstituteDirectoryMemo<CollegeSchoolInstituteItem>? = null,
    query: String,
    selectedDivision: String,
    onSelectDivision: (String) -> Unit,
    selectedDistrict: String,
    onSelectDistrict: (String) -> Unit,
    selectedThana: String,
    onSelectThana: (String) -> Unit,
    selectedEducationLevel: String,
    onSelectEducationLevel: (String) -> Unit,
    onResetFilters: () -> Unit,
    enableTypoTolerantSearch: Boolean,
    isBangla: Boolean,
    pinnedSet: Set<String>,
    onTogglePin: (String) -> Unit,
    onSelectInstitute: (CollegeSchoolInstituteItem) -> Unit
) {
    val mapped = if (precomputedMapped != null) emptyList() else allInstitutes.map { it.toInstituteRecord() }
    val rawByEiin = precomputedMapped?.rawByEiin ?: allInstitutes.associateBy { it.eiinNo }
    renderInstituteDirectoryInternal(
        allInstitutes = mapped,
        precomputedMemo = precomputedMapped?.memo,
        idPrefix = "college_school",
        bannerTitleBn = "কলেজ এবং স্কুল এন্ড কলেজ",
        bannerTitleEn = "Colleges & School-Colleges",
        bannerSubtitleBn = "সকল কলেজ ও স্কুল এন্ড কলেজের EIIN, বিভাগ, জেলা, থানা, স্তর ও বিস্তারিত তথ্য",
        bannerSubtitleEn = "Browse verified colleges & school-colleges by EIIN, division, district, thana & level",
        bannerGradientDark = listOf(Color(0xFF0E294B), Color(0xFF163D6E), Color(0xFF1D5596)),
        bannerGradientLight = listOf(Color(0xFF1557B0), Color(0xFF1A73E8), Color(0xFF3388F5)),
        overviewIcon = Icons.Rounded.School,
        accentColorKey = "blue",
        query = query,
        selectedDivision = selectedDivision,
        onSelectDivision = onSelectDivision,
        selectedDistrict = selectedDistrict,
        onSelectDistrict = onSelectDistrict,
        selectedThana = selectedThana,
        onSelectThana = onSelectThana,
        selectedEducationLevel = selectedEducationLevel,
        onSelectEducationLevel = onSelectEducationLevel,
        onResetFilters = onResetFilters,
        enableTypoTolerantSearch = enableTypoTolerantSearch,
        isBangla = isBangla,
        pinnedSet = pinnedSet,
        onTogglePin = onTogglePin,
        onSelectInstitute = { record ->
            rawByEiin[record.eiinNo]?.let(onSelectInstitute)
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.renderMadrasahInstitutesDirectory(
    allInstitutes: List<MadrasahInstituteItem>,
    precomputedMapped: MappedInstituteDirectoryMemo<MadrasahInstituteItem>? = null,
    query: String,
    selectedDivision: String,
    onSelectDivision: (String) -> Unit,
    selectedDistrict: String,
    onSelectDistrict: (String) -> Unit,
    selectedThana: String,
    onSelectThana: (String) -> Unit,
    selectedEducationLevel: String,
    onSelectEducationLevel: (String) -> Unit,
    onResetFilters: () -> Unit,
    enableTypoTolerantSearch: Boolean,
    isBangla: Boolean,
    pinnedSet: Set<String>,
    onTogglePin: (String) -> Unit,
    onSelectInstitute: (MadrasahInstituteItem) -> Unit
) {
    val mapped = if (precomputedMapped != null) emptyList() else allInstitutes.map { it.toInstituteRecord() }
    val rawByEiin = precomputedMapped?.rawByEiin ?: allInstitutes.associateBy { it.eiinNo }
    renderInstituteDirectoryInternal(
        allInstitutes = mapped,
        precomputedMemo = precomputedMapped?.memo,
        idPrefix = "madrasah",
        bannerTitleBn = "মাদ্রাসা",
        bannerTitleEn = "Madrasahs",
        bannerSubtitleBn = "দেশের সকল মাদ্রাসার EIIN, বিভাগ, জেলা, থানা, স্তর ও বিস্তারিত তথ্য",
        bannerSubtitleEn = "Browse verified madrasahs by EIIN, division, district, thana, level & details",
        bannerGradientDark = listOf(Color(0xFF422006), Color(0xFF713F12), Color(0xFF9A5B08)),
        bannerGradientLight = listOf(Color(0xFF9A5B08), Color(0xFFB45309), Color(0xFFD97706)),
        overviewIcon = Icons.Rounded.MenuBook,
        accentColorKey = "amber",
        query = query,
        selectedDivision = selectedDivision,
        onSelectDivision = onSelectDivision,
        selectedDistrict = selectedDistrict,
        onSelectDistrict = onSelectDistrict,
        selectedThana = selectedThana,
        onSelectThana = onSelectThana,
        selectedEducationLevel = selectedEducationLevel,
        onSelectEducationLevel = onSelectEducationLevel,
        onResetFilters = onResetFilters,
        enableTypoTolerantSearch = enableTypoTolerantSearch,
        isBangla = isBangla,
        pinnedSet = pinnedSet,
        onTogglePin = onTogglePin,
        onSelectInstitute = { record ->
            rawByEiin[record.eiinNo]?.let(onSelectInstitute)
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.renderSchoolInstitutesDirectory(
    allInstitutes: List<SchoolInstituteItem>,
    memo: InstituteDirectoryMemo,
    rawByEiin: Map<String, SchoolInstituteItem>? = null,
    visibleLimit: Int,
    onLoadMore: () -> Unit,
    query: String,
    selectedDivision: String,
    onSelectDivision: (String) -> Unit,
    selectedDistrict: String,
    onSelectDistrict: (String) -> Unit,
    selectedThana: String,
    onSelectThana: (String) -> Unit,
    selectedEducationLevel: String,
    onSelectEducationLevel: (String) -> Unit,
    onResetFilters: () -> Unit,
    enableTypoTolerantSearch: Boolean,
    isBangla: Boolean,
    pinnedSet: Set<String>,
    onTogglePin: (String) -> Unit,
    onSelectInstitute: (SchoolInstituteItem) -> Unit
) {
    val resolvedRawByEiin = rawByEiin ?: allInstitutes.associateBy { it.eiinNo }
    renderInstituteDirectoryInternal(
        allInstitutes = emptyList(),
        precomputedMemo = memo,
        visibleLimit = visibleLimit,
        onLoadMore = onLoadMore,
        idPrefix = "school",
        bannerTitleBn = "স্কুল ডিরেক্টরি",
        bannerTitleEn = "Schools Directory",
        bannerSubtitleBn = "দেশের সকল স্কুলের EIIN, বিভাগ, জেলা, থানা, স্তর ও বিস্তারিত তথ্য",
        bannerSubtitleEn = "Browse schools by EIIN, division, district, thana, level & details",
        bannerGradientDark = listOf(Color(0xFF072338), Color(0xFF0B4666), Color(0xFF0F6B8A)),
        bannerGradientLight = listOf(Color(0xFF0A4D68), Color(0xFF0284C7), Color(0xFF00ACC1)),
        overviewIcon = Icons.Rounded.School,
        accentColorKey = "cyan",
        query = query,
        selectedDivision = selectedDivision,
        onSelectDivision = onSelectDivision,
        selectedDistrict = selectedDistrict,
        onSelectDistrict = onSelectDistrict,
        selectedThana = selectedThana,
        onSelectThana = onSelectThana,
        selectedEducationLevel = selectedEducationLevel,
        onSelectEducationLevel = onSelectEducationLevel,
        onResetFilters = onResetFilters,
        enableTypoTolerantSearch = enableTypoTolerantSearch,
        isBangla = isBangla,
        pinnedSet = pinnedSet,
        onTogglePin = onTogglePin,
        onSelectInstitute = { record ->
            resolvedRawByEiin[record.eiinNo]?.let(onSelectInstitute)
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
private fun LazyListScope.renderInstituteDirectoryInternal(
    allInstitutes: List<ProfessionalInstituteItem>,
    precomputedMemo: InstituteDirectoryMemo? = null,
    visibleLimit: Int = Int.MAX_VALUE,
    onLoadMore: (() -> Unit)? = null,
    idPrefix: String,
    bannerTitleBn: String,
    bannerTitleEn: String,
    bannerSubtitleBn: String,
    bannerSubtitleEn: String,
    bannerGradientDark: List<Color>,
    bannerGradientLight: List<Color>,
    overviewIcon: ImageVector,
    accentColorKey: String,
    query: String,
    selectedDivision: String,
    onSelectDivision: (String) -> Unit,
    selectedDistrict: String,
    onSelectDistrict: (String) -> Unit,
    selectedThana: String,
    onSelectThana: (String) -> Unit,
    selectedEducationLevel: String,
    onSelectEducationLevel: (String) -> Unit,
    onResetFilters: () -> Unit,
    enableTypoTolerantSearch: Boolean,
    isBangla: Boolean,
    pinnedSet: Set<String>,
    onTogglePin: (String) -> Unit,
    onSelectInstitute: (ProfessionalInstituteItem) -> Unit
) {
    val divisions: List<String>
    val districts: List<String>
    val thanas: List<String>
    val instituteTypes: List<String>
    val educationLevels: List<String>
    val filtered: List<ProfessionalInstituteItem>
    val totalInstitutesCount: Int
    val distinctDistCount: Int

    if (precomputedMemo != null) {
        divisions = precomputedMemo.divisions
        districts = precomputedMemo.districts
        thanas = precomputedMemo.thanas
        instituteTypes = precomputedMemo.instituteTypes
        educationLevels = precomputedMemo.educationLevels
        filtered = precomputedMemo.filtered
        totalInstitutesCount = precomputedMemo.totalCount
        distinctDistCount = precomputedMemo.distinctDistrictCount
    } else {
        divisions = allInstitutes
            .map { it.divisionName.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()

        val divisionScoped = if (selectedDivision == "all") {
            allInstitutes
        } else {
            allInstitutes.filter { it.divisionName.equals(selectedDivision, ignoreCase = true) }
        }

        districts = divisionScoped
            .map { it.districtName.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()

        val districtScoped = if (selectedDistrict == "all") {
            divisionScoped
        } else {
            divisionScoped.filter { it.districtName.equals(selectedDistrict, ignoreCase = true) }
        }

        thanas = districtScoped
            .map { normalizeProfFilterSpace(it.thanaName) }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()

        val thanaScoped = if (selectedThana == "all") {
            districtScoped
        } else {
            val normTarget = normalizeProfFilterSpace(selectedThana)
            districtScoped.filter {
                normalizeProfFilterSpace(it.thanaName).equals(normTarget, ignoreCase = true)
            }
        }

        instituteTypes = allInstitutes
            .map { it.instituteTypeName.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()

        educationLevels = allInstitutes
            .map { it.educationLevelName.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()

        val levelScoped = if (selectedEducationLevel == "all") {
            thanaScoped
        } else {
            thanaScoped.filter { it.educationLevelName.equals(selectedEducationLevel, ignoreCase = true) }
        }

        filtered = if (query.isBlank()) {
            levelScoped
        } else {
            levelScoped.filter {
                GovDirectoryRepository.matchesProfessionalInstituteSearch(
                    item = it,
                    rawQuery = query,
                    enableTypoTolerance = enableTypoTolerantSearch
                )
            }
        }

        totalInstitutesCount = allInstitutes.size
        distinctDistCount = allInstitutes.map { it.districtName.trim() }.distinct().size
    }

    val hasActiveFilters = selectedDivision != "all" ||
        selectedDistrict != "all" ||
        selectedThana != "all" ||
        selectedEducationLevel != "all"

    // Overview Banner
    item(key = "${idPrefix}_overview_banner", contentType = "institute_overview_banner") {
        val ext = LocalGovBdColors.current
        val distinctLevelCount = educationLevels.size
        val eyebrowText = when {
            idPrefix == "school" && isBangla -> "ভেরিফাইড স্কুল ডিরেক্টরি • ২০২৪"
            idPrefix == "school" -> "BANBEIS • SCHOOL 2024"
            isBangla -> "ভেরিফাইড EIIN ডিরেক্টরি"
            else -> "BANBEIS • EIIN VERIFIED"
        }
        val bannerBrush = remember(ext.isDark, bannerGradientDark, bannerGradientLight) {
            Brush.linearGradient(
                colors = if (ext.isDark) bannerGradientDark else bannerGradientLight
            )
        }

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
            elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("${idPrefix}_overview_banner")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bannerBrush)
                    .drawBehind {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = size.height * 0.74f,
                            center = Offset(size.width * 0.94f, size.height * 0.12f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.14f),
                            radius = size.height * 0.52f,
                            center = Offset(size.width * 0.92f, size.height * 0.16f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        drawCircle(
                            color = Color(0xFFFFD54F).copy(alpha = 0.11f),
                            radius = size.height * 0.36f,
                            center = Offset(size.width * 0.12f, size.height * 0.92f)
                        )
                    }
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.30f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = Color(0xFFFFE082),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = eyebrowText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 10.5.sp,
                                        letterSpacing = 0.45.sp
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFFFD54F).copy(alpha = 0.22f),
                            border = BorderStroke(0.8.dp, Color(0xFFFFE082).copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = if (isBangla) "${formatStatCount(totalInstitutesCount, true)}টি" else "$totalInstitutesCount+",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 11.5.sp,
                                    letterSpacing = 0.3.sp
                                ),
                                color = Color(0xFFFFF8E1),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.5.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.20f),
                            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.36f)),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = overviewIcon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(29.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isBangla) bannerTitleBn else bannerTitleEn,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 19.sp,
                                    lineHeight = 25.sp,
                                    letterSpacing = (-0.2).sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = if (isBangla) bannerSubtitleBn else bannerSubtitleEn,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.5.sp,
                                    lineHeight = 17.5.sp
                                ),
                                color = Color.White.copy(alpha = 0.92f),
                                textAlign = TextAlign.Justify
                            )
                        }
                    }

                    // Frosted Quick Stats Strip
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.24f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val statColumns = listOf(
                            Pair(
                                if (isBangla) "প্রতিষ্ঠান" else "Institutes",
                                formatStatCount(totalInstitutesCount, isBangla)
                            ),
                            Pair(
                                if (isBangla) "বিভাগ" else "Divisions",
                                formatStatCount(divisions.size, isBangla)
                            ),
                            Pair(
                                if (isBangla) "জেলা" else "Districts",
                                formatStatCount(distinctDistCount, isBangla)
                            ),
                            Pair(
                                if (isBangla) "স্তর" else "Levels",
                                formatStatCount(distinctLevelCount, isBangla)
                            )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            statColumns.forEachIndexed { idx, (label, value) ->
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = value,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontSize = 15.sp,
                                            lineHeight = 19.sp
                                        ),
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.5.sp,
                                            letterSpacing = 0.3.sp
                                        ),
                                        color = Color.White.copy(alpha = 0.82f),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                if (idx < statColumns.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .width(0.8.dp)
                                            .height(24.dp)
                                            .background(Color.White.copy(alpha = 0.24f))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Cascading Filters Card
    item(key = "${idPrefix}_filters_card", contentType = "institute_filters_card") {
        val ext = LocalGovBdColors.current
        val filterAccentStyle = categoryColorStyle(accentColorKey)
        val activeFilterCount = listOf(
            selectedDivision != "all",
            selectedDistrict != "all",
            selectedThana != "all",
            selectedEducationLevel != "all"
        ).count { it }
        val innerContainerBg = if (ext.isDark) {
            ext.softMintBg.copy(alpha = 0.38f)
        } else {
            filterAccentStyle.circleBg.copy(alpha = 0.24f)
        }
        val surfaceColor = MaterialTheme.colorScheme.surface
        val filterHeaderBrush = remember(ext.isDark, filterAccentStyle.circleBg, surfaceColor) {
            Brush.horizontalGradient(
                colors = listOf(
                    filterAccentStyle.circleBg.copy(alpha = if (ext.isDark) 0.45f else 0.72f),
                    surfaceColor
                )
            )
        }
        val filterIconBrush = remember(filterAccentStyle.iconGradStart, filterAccentStyle.iconGradEnd) {
            Brush.linearGradient(
                colors = listOf(filterAccentStyle.iconGradStart, filterAccentStyle.iconGradEnd)
            )
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = surfaceColor),
            border = BorderStroke(1.dp, filterAccentStyle.iconTint.copy(alpha = if (ext.isDark) 0.28f else 0.18f)),
            elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 1.5.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(filterHeaderBrush)
                        .padding(horizontal = 14.dp, vertical = 11.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(filterIconBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FilterList,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = if (isBangla) "এলাকা ও স্তর অনুযায়ী ফিল্টার" else "Filter by Area & Level",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (activeFilterCount > 0) {
                                        if (isBangla) "${formatStatCount(activeFilterCount, true)}টি ফিল্টার সক্রিয়" else "$activeFilterCount active filters"
                                    } else {
                                        if (isBangla) "বিভাগ, জেলা, থানা ও শিক্ষার স্তর" else "Division, district, thana & level"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (hasActiveFilters) {
                            Surface(
                                onClick = onResetFilters,
                                shape = RoundedCornerShape(50),
                                color = ext.emergencyBg,
                                border = BorderStroke(0.8.dp, ext.emergencyAccent.copy(alpha = 0.35f)),
                                modifier = Modifier.testTag("${idPrefix}_filter_reset_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RestartAlt,
                                        contentDescription = null,
                                        tint = ext.emergencyAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (isBangla) "রিসেট" else "Reset",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                        color = ext.emergencyAccent,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    // 1. Division Filter
                    Surface(
                        shape = RoundedCornerShape(13.dp),
                        color = innerContainerBg,
                        border = BorderStroke(0.8.dp, ext.cardBorder.copy(alpha = 0.8f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            ProfFilterDropdownHeader(
                                label = if (isBangla) "বিভাগ (Division)" else "Division",
                                selectedValue = if (selectedDivision == "all") (if (isBangla) "সকল বিভাগ" else "All Divisions") else selectedDivision,
                                allLabel = if (isBangla) "সকল বিভাগ" else "All Divisions",
                                allSelected = selectedDivision == "all",
                                options = divisions,
                                isSelected = { div -> selectedDivision.equals(div, ignoreCase = true) },
                                onSelectAll = { onSelectDivision("all") },
                                onSelectOption = onSelectDivision,
                                colorKey = accentColorKey,
                                dropdownTag = "${idPrefix}_div_dropdown"
                            )
                            ProfFilterChipRow(
                                rowTag = "${idPrefix}_filter_division_row",
                                allLabel = if (isBangla) "সকল বিভাগ" else "All Divisions",
                                allSelected = selectedDivision == "all",
                                allTag = "${idPrefix}_div_all",
                                onSelectAll = { onSelectDivision("all") },
                                options = divisions,
                                isSelected = { div -> selectedDivision.equals(div, ignoreCase = true) },
                                optionTag = { div -> "${idPrefix}_div_$div" },
                                onSelectOption = onSelectDivision,
                                colorKey = accentColorKey
                            )
                        }
                    }

                    // 2. District Filter (scoped by Division)
                    Surface(
                        shape = RoundedCornerShape(13.dp),
                        color = innerContainerBg,
                        border = BorderStroke(0.8.dp, ext.cardBorder.copy(alpha = 0.8f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            ProfFilterDropdownHeader(
                                label = if (isBangla) "জেলা (District)" else "District",
                                selectedValue = if (selectedDistrict == "all") (if (isBangla) "সকল জেলা (${districts.size})" else "All Districts (${districts.size})") else selectedDistrict,
                                allLabel = if (isBangla) "সকল জেলা (${districts.size})" else "All Districts (${districts.size})",
                                allSelected = selectedDistrict == "all",
                                options = districts,
                                isSelected = { dist -> selectedDistrict.equals(dist, ignoreCase = true) },
                                onSelectAll = { onSelectDistrict("all") },
                                onSelectOption = onSelectDistrict,
                                colorKey = "blue",
                                dropdownTag = "${idPrefix}_dist_dropdown"
                            )
                            ProfFilterChipRow(
                                rowTag = "${idPrefix}_filter_district_row",
                                allLabel = if (isBangla) "সকল জেলা (${districts.size})" else "All Districts (${districts.size})",
                                allSelected = selectedDistrict == "all",
                                allTag = "${idPrefix}_dist_all",
                                onSelectAll = { onSelectDistrict("all") },
                                options = districts,
                                isSelected = { dist -> selectedDistrict.equals(dist, ignoreCase = true) },
                                optionTag = { dist -> "${idPrefix}_dist_$dist" },
                                onSelectOption = onSelectDistrict,
                                colorKey = "blue"
                            )
                        }
                    }

                    // 3. Thana / Upazila Filter (scoped by Division & District)
                    Surface(
                        shape = RoundedCornerShape(13.dp),
                        color = innerContainerBg,
                        border = BorderStroke(0.8.dp, ext.cardBorder.copy(alpha = 0.8f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            ProfFilterDropdownHeader(
                                label = if (isBangla) "থানা / উপজেলা (Thana)" else "Thana / Upazila",
                                selectedValue = if (selectedThana == "all") (if (isBangla) "সকল থানা (${thanas.size})" else "All Thanas (${thanas.size})") else selectedThana,
                                allLabel = if (isBangla) "সকল থানা (${thanas.size})" else "All Thanas (${thanas.size})",
                                allSelected = selectedThana == "all",
                                options = thanas,
                                isSelected = { thana ->
                                    normalizeProfFilterSpace(selectedThana).equals(thana, ignoreCase = true)
                                },
                                onSelectAll = { onSelectThana("all") },
                                onSelectOption = onSelectThana,
                                colorKey = "indigo",
                                dropdownTag = "${idPrefix}_thana_dropdown"
                            )
                            ProfFilterChipRow(
                                rowTag = "${idPrefix}_filter_thana_row",
                                allLabel = if (isBangla) "সকল থানা (${thanas.size})" else "All Thanas (${thanas.size})",
                                allSelected = selectedThana == "all",
                                allTag = "${idPrefix}_thana_all",
                                onSelectAll = { onSelectThana("all") },
                                options = thanas,
                                isSelected = { thana ->
                                    normalizeProfFilterSpace(selectedThana).equals(thana, ignoreCase = true)
                                },
                                optionTag = { thana -> "${idPrefix}_thana_$thana" },
                                onSelectOption = onSelectThana,
                                colorKey = "indigo"
                            )
                        }
                    }

                    // 4. Institute Type & Education Level Filter
                    Surface(
                        shape = RoundedCornerShape(13.dp),
                        color = innerContainerBg,
                        border = BorderStroke(0.8.dp, ext.cardBorder.copy(alpha = 0.8f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                ProfFilterLabel(
                                    text = if (isBangla) {
                                        "প্রতিষ্ঠানের ধরন ও শিক্ষার স্তর"
                                    } else {
                                        "Institute Type & Education Level"
                                    }
                                )
                                if (instituteTypes.isNotEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = ext.softMintBg,
                                        border = BorderStroke(0.8.dp, ext.cardBorder)
                                    ) {
                                        Text(
                                            text = instituteTypes.joinToString(" / "),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                            color = ext.brandPrimary,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            ProfFilterChipRow(
                                rowTag = "${idPrefix}_filter_level_row",
                                allLabel = if (isBangla) "সকল স্তর" else "All Levels",
                                allSelected = selectedEducationLevel == "all",
                                allTag = "${idPrefix}_level_all",
                                onSelectAll = { onSelectEducationLevel("all") },
                                options = educationLevels,
                                isSelected = { level -> selectedEducationLevel.equals(level, ignoreCase = true) },
                                optionTag = { level -> "${idPrefix}_level_$level" },
                                onSelectOption = onSelectEducationLevel,
                                colorKey = "purple"
                            )
                        }
                    }
                }
            }
        }
    }

    // Result Count Header
    item(key = "${idPrefix}_result_count", contentType = "institute_result_count") {
        val ext = LocalGovBdColors.current
        val headerStyle = categoryColorStyle(accentColorKey)
        val barBrush = remember(headerStyle.iconGradStart, headerStyle.iconGradEnd) {
            Brush.verticalGradient(
                colors = listOf(headerStyle.iconGradStart, headerStyle.iconGradEnd)
            )
        }
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = headerStyle.circleBg.copy(alpha = if (ext.isDark) 0.35f else 0.48f),
            border = BorderStroke(0.8.dp, headerStyle.iconTint.copy(alpha = 0.22f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(18.dp)
                            .clip(RoundedCornerShape(50))
                            .background(barBrush)
                    )
                    Text(
                        text = if (isBangla) {
                            "তালিকাভুক্ত প্রতিষ্ঠান (${formatStatCount(filtered.size, true)})"
                        } else {
                            "Listed Institutes (${filtered.size})"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, headerStyle.cardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isBangla) "বিস্তারিত দেখুন" else "Tap for details",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                            color = headerStyle.iconTint,
                            maxLines = 1,
                            softWrap = false
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = headerStyle.iconTint,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }

    if (filtered.isEmpty()) {
        item(key = "${idPrefix}_empty_filter", contentType = "institute_empty") {
            val ext = LocalGovBdColors.current
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${idPrefix}_empty_filter")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SearchOff,
                        contentDescription = null,
                        tint = ext.textMuted,
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = if (isBangla) {
                            "এই ফিল্টার বা অনুসন্ধানে কোনো প্রতিষ্ঠান পাওয়া যায়নি"
                        } else {
                            "No institutes match the selected search or filters"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (hasActiveFilters) {
                        OutlinedButton(onClick = onResetFilters) {
                            Text(
                                text = if (isBangla) "ফিল্টার রিসেট করুন" else "Reset Filters",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal)
                            )
                        }
                    }
                }
            }
        }
    } else {
        val visibleItems = if (filtered.size > visibleLimit) filtered.take(visibleLimit) else filtered
        itemsIndexed(
            items = visibleItems,
            key = { _, inst -> "${idPrefix}_inst_${inst.eiinNo}" },
            contentType = { _, _ -> "institute_card" }
        ) { index, inst ->
            val pinKey = "${idPrefix}_${inst.eiinNo}"
            ProfessionalInstituteListCard(
                serialNumber = index + 1,
                idPrefix = idPrefix,
                item = inst,
                isBangla = isBangla,
                isPinned = pinKey in pinnedSet,
                onTogglePin = { onTogglePin(pinKey) },
                onClick = { onSelectInstitute(inst) }
            )
        }
        if (filtered.size > visibleItems.size && onLoadMore != null) {
            val remaining = filtered.size - visibleItems.size
            item(key = "${idPrefix}_load_more", contentType = "institute_load_more") {
                val ext = LocalGovBdColors.current
                val btnStyle = categoryColorStyle(accentColorKey)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isBangla) {
                                "প্রদর্শিত: ${formatStatCount(visibleItems.size, true)} / ${formatStatCount(filtered.size, true)}টি প্রতিষ্ঠান"
                            } else {
                                "Showing ${visibleItems.size} of ${filtered.size} institutes"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onLoadMore,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = btnStyle.iconGradEnd),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("${idPrefix}_load_more_btn")
                        ) {
                            Text(
                                text = if (isBangla) {
                                    "আরো দেখুন (${formatStatCount(remaining, true)}টি বাকি)"
                                } else {
                                    "Load More ($remaining remaining)"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun ProfessionalInstituteListCard(
    serialNumber: Int,
    idPrefix: String,
    item: ProfessionalInstituteItem,
    isBangla: Boolean,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onClick: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    val visual = professionalDisciplineVisual(item)
    val style = categoryColorStyle(visual.colorKey)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val cardTopWash = if (ext.isDark) style.chipBg.copy(alpha = 0.58f) else style.circleBg.copy(alpha = 0.50f)
    val footerWash = if (ext.isDark) style.chipBg.copy(alpha = 0.28f) else style.circleBg.copy(alpha = 0.34f)
    val isMpoApproved = item.isMpo.equals("YES", ignoreCase = true)
    val isNonMpo = item.isMpo.equals("NO", ignoreCase = true)
    val hasMpoField = item.isMpo.isNotBlank() && !item.isMpo.equals("None", ignoreCase = true)
    val hasForWhom = item.instituteForWhom.isNotBlank() && !item.instituteForWhom.equals("None", ignoreCase = true)
    val hasPostOrArea = (item.postOfficeName.isNotBlank() && !item.postOfficeName.equals("None", ignoreCase = true)) ||
        (item.areaStatusName.isNotBlank() && !item.areaStatusName.equals("None", ignoreCase = true))

    val cardTopBrush = remember(cardTopWash, surfaceColor) {
        Brush.linearGradient(
            colors = listOf(cardTopWash, surfaceColor, surfaceColor),
            start = Offset.Zero,
            end = Offset(520f, 300f)
        )
    }
    val accentBarBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.verticalGradient(
            colors = listOf(style.iconGradStart, style.iconGradEnd)
        )
    }
    val circleTint = remember(style.iconTint, ext.isDark) {
        style.iconTint.copy(alpha = if (ext.isDark) 0.11f else 0.07f)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(
            if (isPinned) 1.5.dp else 1.dp,
            if (isPinned) ext.amberText.copy(alpha = 0.65f) else style.iconTint.copy(alpha = if (ext.isDark) 0.30f else 0.20f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 2.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePin()
                }
            )
            .testTag("${idPrefix}_card_${item.eiinNo}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardTopBrush)
                    .drawBehind {
                        val accentBarWidth = 4.dp.toPx()
                        val accentBarMargin = 14.dp.toPx()
                        drawRoundRect(
                            brush = accentBarBrush,
                            topLeft = Offset(0f, accentBarMargin),
                            size = Size(accentBarWidth, (size.height - accentBarMargin * 2).coerceAtLeast(16f)),
                            cornerRadius = CornerRadius(accentBarWidth, accentBarWidth)
                        )
                        drawCircle(
                            color = circleTint,
                            radius = size.minDimension * 0.44f,
                            center = Offset(size.width * 0.94f, size.height * 0.16f)
                        )
                    }
                    .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Top Metadata Eyebrow Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = style.circleBg,
                                border = BorderStroke(0.8.dp, style.iconTint.copy(alpha = 0.28f)),
                                modifier = Modifier
                                    .widthIn(min = 30.dp)
                                    .testTag("${idPrefix}_serial_${item.eiinNo}")
                            ) {
                                Text(
                                    text = "${formatStatCount(serialNumber, isBangla)}.",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp
                                    ),
                                    color = style.iconTint,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = style.chipBg,
                                border = BorderStroke(0.8.dp, style.iconTint.copy(alpha = 0.24f))
                            ) {
                                Text(
                                    text = "EIIN • ${item.eiinNo}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        letterSpacing = 0.35.sp
                                    ),
                                    color = style.iconTint,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }

                            if (hasMpoField) {
                                val mpoBg = when {
                                    isMpoApproved -> ext.softMintBg
                                    isNonMpo -> ext.amberBg
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
                                }
                                val mpoTextColor = when {
                                    isMpoApproved -> ext.verifiedText
                                    isNonMpo -> ext.amberText
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                val mpoBorderColor = when {
                                    isMpoApproved -> ext.verifiedText.copy(alpha = 0.35f)
                                    isNonMpo -> ext.amberText.copy(alpha = 0.32f)
                                    else -> ext.cardBorder
                                }
                                val mpoLabel = when {
                                    isMpoApproved && isBangla -> "MPO ভুক্ত"
                                    isMpoApproved -> "MPO Approved"
                                    isNonMpo && isBangla -> "নন-এমপিও"
                                    isNonMpo -> "Non-MPO"
                                    isBangla -> "MPO প্রযোজ্য নয়"
                                    else -> "MPO N/A"
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = mpoBg,
                                    border = BorderStroke(0.8.dp, mpoBorderColor)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (isMpoApproved) {
                                            Icon(
                                                imageVector = Icons.Rounded.Verified,
                                                contentDescription = null,
                                                tint = mpoTextColor,
                                                modifier = Modifier.size(11.dp)
                                            )
                                        }
                                        Text(
                                            text = mpoLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                letterSpacing = 0.2.sp
                                            ),
                                            color = mpoTextColor,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }

                        IconButton(
                            onClick = onTogglePin,
                            modifier = Modifier.testTag("${idPrefix}_pin_${item.eiinNo}")
                        ) {
                            Icon(
                                imageVector = if (isPinned) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                contentDescription = if (isPinned) {
                                    if (isBangla) "আনপিন করুন" else "Unpin"
                                } else {
                                    if (isBangla) "পিন করুন" else "Pin"
                                },
                                tint = if (isPinned) ext.amberText else ext.textMuted
                            )
                        }
                    }

                    // Main Identity Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ProfessionalInstituteBadge(
                            item = item,
                            size = 50.dp,
                            itemId = "${idPrefix}_${item.eiinNo}"
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = item.instituteName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 16.sp,
                                    lineHeight = 22.sp,
                                    letterSpacing = (-0.15).sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = style.iconTint,
                                    modifier = Modifier.size(13.5.dp)
                                )
                                Text(
                                    text = "${item.thanaName}, ${item.districtName} • ${item.divisionName}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.5.sp,
                                        lineHeight = 17.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (hasPostOrArea) {
                                val secondaryLine = listOfNotNull(
                                    item.postOfficeName.takeIf { it.isNotBlank() && !it.equals("None", ignoreCase = true) }?.let {
                                        if (isBangla) "পোস্ট: $it" else "P.O: $it"
                                    },
                                    item.areaStatusName.takeIf { it.isNotBlank() && !it.equals("None", ignoreCase = true) }
                                ).joinToString(" • ")

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalPostOffice,
                                        contentDescription = null,
                                        tint = ext.textMuted,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = secondaryLine,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.sp
                                        ),
                                        color = ext.textMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(
                color = style.iconTint.copy(alpha = if (ext.isDark) 0.16f else 0.12f),
                thickness = 0.8.dp
            )

            // Tinted Footer Strip with Education Level, Management & Detail Cue
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(footerWash)
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (item.educationLevelName.isNotBlank() && !item.educationLevelName.equals("None", ignoreCase = true)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = surfaceColor,
                            border = BorderStroke(0.8.dp, style.iconTint.copy(alpha = 0.28f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Layers,
                                    contentDescription = null,
                                    tint = style.iconTint,
                                    modifier = Modifier.size(11.5.dp)
                                )
                                Text(
                                    text = item.educationLevelName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = style.iconTint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (item.managementName.isNotBlank() && !item.managementName.equals("None", ignoreCase = true)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = surfaceColor.copy(alpha = 0.85f),
                            border = BorderStroke(0.7.dp, ext.cardBorder)
                        ) {
                            Text(
                                text = item.managementName,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                            )
                        }
                    }
                    if (hasForWhom) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = style.circleBg.copy(alpha = 0.8f)
                        ) {
                            Text(
                                text = item.instituteForWhom,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                color = style.iconTint,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = style.iconGradEnd,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isBangla) "বিস্তারিত" else "Details",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                letterSpacing = 0.2.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = item.instituteName,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.renderProfessionalInstituteDetail(
    institute: ProfessionalInstituteItem,
    isBangla: Boolean,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onCopyText: (label: String, text: String) -> Unit,
    onSendEmail: (String) -> Unit
) {
    renderInstituteDetailInternal(
        idPrefix = "prof",
        institute = institute,
        isBangla = isBangla,
        isPinned = isPinned,
        onTogglePin = onTogglePin,
        onCopyText = onCopyText,
        onSendEmail = onSendEmail
    )
}

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.renderGovtTechnicalInstituteDetail(
    institute: GovtTechnicalInstituteItem,
    isBangla: Boolean,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onCopyText: (label: String, text: String) -> Unit,
    onSendEmail: (String) -> Unit
) {
    renderInstituteDetailInternal(
        idPrefix = "govt_tech",
        institute = institute.toInstituteRecord(),
        isBangla = isBangla,
        isPinned = isPinned,
        onTogglePin = onTogglePin,
        onCopyText = onCopyText,
        onSendEmail = onSendEmail
    )
}

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.renderTechnicalInstituteDetail(
    institute: TechnicalInstituteItem,
    isBangla: Boolean,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onCopyText: (label: String, text: String) -> Unit,
    onSendEmail: (String) -> Unit
) {
    renderInstituteDetailInternal(
        idPrefix = "tech",
        institute = institute.toInstituteRecord(),
        isBangla = isBangla,
        isPinned = isPinned,
        onTogglePin = onTogglePin,
        onCopyText = onCopyText,
        onSendEmail = onSendEmail
    )
}

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.renderCollegeSchoolInstituteDetail(
    institute: CollegeSchoolInstituteItem,
    isBangla: Boolean,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onCopyText: (label: String, text: String) -> Unit,
    onSendEmail: (String) -> Unit
) {
    renderInstituteDetailInternal(
        idPrefix = "college_school",
        institute = institute.toInstituteRecord(),
        isBangla = isBangla,
        isPinned = isPinned,
        onTogglePin = onTogglePin,
        onCopyText = onCopyText,
        onSendEmail = onSendEmail
    )
}

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.renderMadrasahInstituteDetail(
    institute: MadrasahInstituteItem,
    isBangla: Boolean,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onCopyText: (label: String, text: String) -> Unit,
    onSendEmail: (String) -> Unit
) {
    renderInstituteDetailInternal(
        idPrefix = "madrasah",
        institute = institute.toInstituteRecord(),
        isBangla = isBangla,
        isPinned = isPinned,
        onTogglePin = onTogglePin,
        onCopyText = onCopyText,
        onSendEmail = onSendEmail
    )
}

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.renderSchoolInstituteDetail(
    institute: SchoolInstituteItem,
    isBangla: Boolean,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onCopyText: (label: String, text: String) -> Unit,
    onSendEmail: (String) -> Unit
) {
    renderInstituteDetailInternal(
        idPrefix = "school",
        institute = institute.toInstituteRecord(),
        isBangla = isBangla,
        isPinned = isPinned,
        onTogglePin = onTogglePin,
        onCopyText = onCopyText,
        onSendEmail = onSendEmail
    )
}

@OptIn(ExperimentalLayoutApi::class)
private fun LazyListScope.renderInstituteDetailInternal(
    idPrefix: String,
    institute: ProfessionalInstituteItem,
    isBangla: Boolean,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onCopyText: (label: String, text: String) -> Unit,
    onSendEmail: (String) -> Unit
) {
    val visual = professionalDisciplineVisual(institute)
    val hasEmail = institute.email.isNotBlank() &&
        !institute.email.equals("None", ignoreCase = true) &&
        institute.email.contains("@")
    val isMpoApproved = institute.isMpo.equals("YES", ignoreCase = true)
    val isNonMpo = institute.isMpo.equals("NO", ignoreCase = true)
    val hasMpoStatus = institute.isMpo.isNotBlank() && !institute.isMpo.equals("None", ignoreCase = true)

    // Hero Card
    item(key = "${idPrefix}_detail_hero", contentType = "institute_detail_hero") {
        val ext = LocalGovBdColors.current
        val style = categoryColorStyle(visual.colorKey)
        val heroGradLight = remember(idPrefix, style.iconGradStart, style.iconGradEnd) {
            when (idPrefix) {
                "school" -> listOf(Color(0xFF0A4D68), Color(0xFF0284C7), Color(0xFF00ACC1))
                "prof" -> listOf(Color(0xFF0A4D68), Color(0xFF0E7490), Color(0xFF0D9488))
                "tech" -> listOf(Color(0xFF283593), Color(0xFF3949AB), Color(0xFF1E88E5))
                "govt_tech" -> listOf(Color(0xFF005B41), Color(0xFF00815D), Color(0xFF0F9D75))
                "college_school" -> listOf(Color(0xFF1557B0), Color(0xFF1A73E8), Color(0xFF3388F5))
                "madrasah" -> listOf(Color(0xFF9A5B08), Color(0xFFB45309), Color(0xFFD97706))
                else -> listOf(style.iconGradStart, style.iconGradEnd)
            }
        }
        val heroGradDark = remember(idPrefix, style.iconGradStart, style.iconGradEnd) {
            when (idPrefix) {
                "school" -> listOf(Color(0xFF072338), Color(0xFF0B4666), Color(0xFF0F6B8A))
                "prof" -> listOf(Color(0xFF0A2838), Color(0xFF0E4554), Color(0xFF12636F))
                "tech" -> listOf(Color(0xFF1B1F4B), Color(0xFF283593), Color(0xFF3949AB))
                "govt_tech" -> listOf(Color(0xFF063226), Color(0xFF0B4F3C), Color(0xFF126B50))
                "college_school" -> listOf(Color(0xFF0E294B), Color(0xFF163D6E), Color(0xFF1D5596))
                "madrasah" -> listOf(Color(0xFF422006), Color(0xFF713F12), Color(0xFF9A5B08))
                else -> listOf(style.iconGradStart, style.iconGradEnd)
            }
        }
        val heroBrush = remember(ext.isDark, heroGradDark, heroGradLight) {
            Brush.linearGradient(colors = if (ext.isDark) heroGradDark else heroGradLight)
        }

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
            elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 5.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("${idPrefix}_detail_hero_${institute.eiinNo}")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(heroBrush)
                    .drawBehind {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.10f),
                            radius = size.height * 0.68f,
                            center = Offset(size.width * 0.92f, size.height * 0.12f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.15f),
                            radius = size.height * 0.46f,
                            center = Offset(size.width * 0.90f, size.height * 0.15f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        drawCircle(
                            color = Color(0xFFFFD54F).copy(alpha = 0.11f),
                            radius = size.height * 0.30f,
                            center = Offset(size.width * 0.10f, size.height * 0.90f)
                        )
                    }
                    .padding(18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.18f),
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.34f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = Color(0xFFFFE082),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "EIIN #${institute.eiinNo}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.sp,
                                            letterSpacing = 0.45.sp
                                        ),
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            if (hasMpoStatus) {
                                val mpoHeroBg = when {
                                    isMpoApproved -> Color(0xFF10B981).copy(alpha = 0.28f)
                                    isNonMpo -> Color(0xFFF59E0B).copy(alpha = 0.28f)
                                    else -> Color.White.copy(alpha = 0.16f)
                                }
                                val mpoHeroBorder = when {
                                    isMpoApproved -> Color(0xFF6EE7B7).copy(alpha = 0.55f)
                                    isNonMpo -> Color(0xFFFCD34D).copy(alpha = 0.55f)
                                    else -> Color.White.copy(alpha = 0.30f)
                                }
                                val mpoHeroLabel = when {
                                    isMpoApproved && isBangla -> "MPO ভুক্ত"
                                    isMpoApproved -> "MPO Approved"
                                    isNonMpo && isBangla -> "নন-এমপিও"
                                    isNonMpo -> "Non-MPO"
                                    isBangla -> "MPO প্রযোজ্য নয়"
                                    else -> "MPO N/A"
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = mpoHeroBg,
                                    border = BorderStroke(0.8.dp, mpoHeroBorder)
                                ) {
                                    Text(
                                        text = mpoHeroLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.5.sp,
                                            letterSpacing = 0.25.sp
                                        ),
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.18f),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.30f))
                        ) {
                            IconButton(
                                onClick = onTogglePin,
                                modifier = Modifier.testTag("${idPrefix}_detail_pin_${institute.eiinNo}")
                            ) {
                                Icon(
                                    imageVector = if (isPinned) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                    contentDescription = if (isPinned) "Unpin" else "Pin",
                                    tint = if (isPinned) Color(0xFFFFE082) else Color.White
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(alpha = 0.22f),
                            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.38f)),
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                ProfessionalInstituteBadge(
                                    item = institute,
                                    size = 56.dp,
                                    itemId = "${idPrefix}_${institute.eiinNo}"
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = institute.instituteName,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 19.sp,
                                    lineHeight = 25.5.sp,
                                    letterSpacing = (-0.2).sp
                                ),
                                color = Color.White
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = Color(0xFFFFE082),
                                    modifier = Modifier.size(14.5.dp)
                                )
                                Text(
                                    text = "${institute.thanaName}, ${institute.districtName} • ${institute.divisionName}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.5.sp,
                                        lineHeight = 17.sp
                                    ),
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }
                    }

                    // Education Level, Type, Management & Target Group Chips
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (institute.educationLevelName.isNotBlank() && !institute.educationLevelName.equals("None", ignoreCase = true)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.22f),
                                border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.42f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Layers,
                                        contentDescription = null,
                                        tint = Color(0xFFFFE082),
                                        modifier = Modifier.size(12.5.dp)
                                    )
                                    Text(
                                        text = institute.educationLevelName,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                        listOf(
                            institute.instituteTypeName,
                            institute.managementName,
                            institute.instituteForWhom
                        ).filter { it.isNotBlank() && !it.equals("None", ignoreCase = true) }
                            .forEach { badgeLabel ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.14f),
                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.26f))
                                ) {
                                    Text(
                                        text = badgeLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.5.dp)
                                    )
                                }
                            }
                    }

                    // Frosted Quick Overview Bar
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.13f),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val quickMetrics = listOf(
                            Triple(
                                if (isBangla) "থানা / উপজেলা" else "THANA",
                                institute.thanaName.ifBlank { "-" },
                                Icons.Rounded.LocationOn
                            ),
                            Triple(
                                if (isBangla) "পোস্ট অফিস" else "POST OFFICE",
                                institute.postOfficeName.ifBlank { "-" },
                                Icons.Rounded.LocalPostOffice
                            ),
                            Triple(
                                if (isBangla) "এলাকা" else "AREA STATUS",
                                institute.areaStatusName.ifBlank { "-" },
                                Icons.Rounded.Public
                            )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            quickMetrics.forEachIndexed { idx, (caption, value, _) ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = caption,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.5.sp,
                                            letterSpacing = 0.45.sp
                                        ),
                                        color = Color.White.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Text(
                                        text = value,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 12.sp
                                        ),
                                        color = Color.White,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (idx < quickMetrics.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .width(0.8.dp)
                                            .height(24.dp)
                                            .background(Color.White.copy(alpha = 0.22f))
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onCopyText("EIIN", institute.eiinNo) },
                            shape = RoundedCornerShape(13.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = style.iconGradEnd
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("${idPrefix}_copy_eiin_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBangla) "EIIN কপি" else "Copy EIIN",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        if (hasEmail) {
                            OutlinedButton(
                                onClick = { onSendEmail(institute.email) },
                                shape = RoundedCornerShape(13.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White.copy(alpha = 0.14f),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("${idPrefix}_email_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Email,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBangla) "ইমেইল পাঠান" else "Send Email",
                                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Complete 14-Field Details Card
    item(key = "${idPrefix}_detail_fields", contentType = "institute_detail_fields") {
        val ext = LocalGovBdColors.current
        val style = categoryColorStyle(visual.colorKey)
        val identityTint = if (ext.isDark) style.chipBg.copy(alpha = 0.38f) else style.circleBg.copy(alpha = 0.44f)
        val locationTint = if (ext.isDark) ext.softMintBg.copy(alpha = 0.36f) else ext.softMintBg.copy(alpha = 0.68f)
        val adminTint = if (ext.isDark) style.circleBg.copy(alpha = 0.25f) else style.chipBg.copy(alpha = 0.50f)
        val headerBadgeBrush = remember(style.iconGradStart, style.iconGradEnd) {
            Brush.linearGradient(colors = listOf(style.iconGradStart, style.iconGradEnd))
        }

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, style.iconTint.copy(alpha = if (ext.isDark) 0.28f else 0.18f)),
            elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 2.5.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("${idPrefix}_detail_fields_${institute.eiinNo}")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(headerBadgeBrush),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = if (isBangla) "প্রতিষ্ঠানের পূর্ণাঙ্গ তথ্য" else "Complete Institute Information",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 15.sp,
                                    lineHeight = 20.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isBangla) "সকল যাচাইকৃত সরকারি ডেটা" else "Verified government directory record",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = style.circleBg,
                        border = BorderStroke(0.8.dp, style.iconTint.copy(alpha = 0.24f))
                    ) {
                        Text(
                            text = if (isBangla) "১৪টি তথ্য" else "14 Fields",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                letterSpacing = 0.2.sp
                            ),
                            color = style.iconTint,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Group 1: Institute Identity
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = identityTint,
                    border = BorderStroke(0.8.dp, style.iconTint.copy(alpha = 0.16f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(13.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(style.iconTint)
                            )
                            Text(
                                text = if (isBangla) "প্রতিষ্ঠান পরিচিতি" else "Institute Identity",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 12.5.sp,
                                    letterSpacing = 0.3.sp
                                ),
                                color = style.iconTint
                            )
                        }
                        HorizontalDivider(color = style.iconTint.copy(alpha = 0.16f), thickness = 0.8.dp)

                        ProfDetailFieldRow(
                            icon = Icons.Rounded.School,
                            iconTint = style.iconTint,
                            label = "Institute Name — প্রতিষ্ঠানের নাম",
                            value = institute.instituteName
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.55f), thickness = 0.6.dp)

                        ProfDetailFieldRow(
                            icon = Icons.Rounded.Badge,
                            iconTint = style.iconTint,
                            label = "EIIN No — ইআইআইএন নম্বর",
                            value = institute.eiinNo,
                            trailingAction = {
                                IconButton(
                                    onClick = { onCopyText("EIIN", institute.eiinNo) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ContentCopy,
                                        contentDescription = "Copy EIIN",
                                        tint = style.iconTint,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.55f), thickness = 0.6.dp)

                        ProfDetailFieldRow(
                            icon = Icons.Rounded.Category,
                            iconTint = style.iconTint,
                            label = "Institute Type Name — প্রতিষ্ঠানের ধরন",
                            value = institute.instituteTypeName
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.55f), thickness = 0.6.dp)

                        ProfDetailFieldRow(
                            icon = Icons.Rounded.Layers,
                            iconTint = style.iconTint,
                            label = "Education Level Name — শিক্ষার স্তর",
                            value = institute.educationLevelName
                        )
                    }
                }

                // Group 2: Location & Address
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = locationTint,
                    border = BorderStroke(0.8.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(13.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(ext.brandPrimary)
                            )
                            Text(
                                text = if (isBangla) "অবস্থান ও ঠিকানা" else "Location & Address",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 12.5.sp,
                                    letterSpacing = 0.3.sp
                                ),
                                color = ext.brandPrimary
                            )
                        }
                        HorizontalDivider(color = ext.brandPrimary.copy(alpha = 0.16f), thickness = 0.8.dp)

                        ProfDetailFieldRow(
                            icon = Icons.Rounded.Map,
                            iconTint = ext.brandPrimary,
                            label = "Division Name — বিভাগ",
                            value = institute.divisionName
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.55f), thickness = 0.6.dp)

                        ProfDetailFieldRow(
                            icon = Icons.Rounded.LocationCity,
                            iconTint = ext.brandPrimary,
                            label = "District Name — জেলা",
                            value = institute.districtName
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.55f), thickness = 0.6.dp)

                        ProfDetailFieldRow(
                            icon = Icons.Rounded.LocationOn,
                            iconTint = ext.brandPrimary,
                            label = "Thana Name — থানা/উপজেলা",
                            value = institute.thanaName
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.55f), thickness = 0.6.dp)

                        ProfDetailFieldRow(
                            icon = Icons.Rounded.LocalPostOffice,
                            iconTint = ext.brandPrimary,
                            label = "Post Office Name — পোস্ট অফিস",
                            value = institute.postOfficeName
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.55f), thickness = 0.6.dp)

                        ProfDetailFieldRow(
                            icon = Icons.Rounded.Terrain,
                            iconTint = ext.brandPrimary,
                            label = "Geographical Position Name — ভৌগোলিক অবস্থান",
                            value = institute.geographicalPositionName
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.55f), thickness = 0.6.dp)

                        ProfDetailFieldRow(
                            icon = Icons.Rounded.Public,
                            iconTint = ext.brandPrimary,
                            label = "Area Status Name — এলাকার ধরন",
                            value = institute.areaStatusName
                        )
                    }
                }

                // Group 3: Administration & Contact
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = adminTint,
                    border = BorderStroke(0.8.dp, style.iconTint.copy(alpha = 0.16f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(13.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(style.iconTint)
                            )
                            Text(
                                text = if (isBangla) "প্রশাসন ও যোগাযোগ" else "Administration & Contact",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 12.5.sp,
                                    letterSpacing = 0.3.sp
                                ),
                                color = style.iconTint
                            )
                        }
                        HorizontalDivider(color = style.iconTint.copy(alpha = 0.16f), thickness = 0.8.dp)

                        ProfDetailFieldRow(
                            icon = Icons.Rounded.Apartment,
                            iconTint = style.iconTint,
                            label = "Management Name — ব্যবস্থাপনা",
                            value = institute.managementName
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.55f), thickness = 0.6.dp)

                        ProfDetailFieldRow(
                            icon = Icons.Rounded.Verified,
                            iconTint = if (isMpoApproved) ext.verifiedText else if (isNonMpo) ext.amberText else style.iconTint,
                            label = "Is MPO — এমপিওভুক্ত কি না",
                            value = institute.isMpo
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.55f), thickness = 0.6.dp)

                        ProfDetailFieldRow(
                            icon = Icons.Rounded.Groups,
                            iconTint = style.iconTint,
                            label = "Institute For Whom — কাদের জন্য প্রতিষ্ঠান",
                            value = institute.instituteForWhom
                        )
                        HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.55f), thickness = 0.6.dp)

                        ProfDetailFieldRow(
                            icon = Icons.Rounded.Email,
                            iconTint = style.iconTint,
                            label = "Email — ইমেইল",
                            value = institute.email,
                            onValueClick = if (hasEmail) {
                                { onSendEmail(institute.email) }
                            } else null,
                            trailingAction = if (hasEmail) {
                                {
                                    IconButton(
                                        onClick = { onCopyText("Email", institute.email) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("${idPrefix}_copy_email_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ContentCopy,
                                            contentDescription = "Copy Email",
                                            tint = style.iconTint,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            } else null
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfDetailFieldRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    onValueClick: (() -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(11.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.8.dp, iconTint.copy(alpha = 0.28f)),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .then(
                    if (onValueClick != null) {
                        Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onValueClick)
                    } else {
                        Modifier
                    }
                ),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    letterSpacing = 0.2.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 15.sp,
                    lineHeight = 21.sp
                ),
                color = if (onValueClick != null) iconTint else MaterialTheme.colorScheme.onSurface
            )
        }

        if (trailingAction != null) {
            trailingAction()
        }
    }
}

@Composable
private fun ProfFilterLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun ProfFilterDropdownHeader(
    label: String,
    selectedValue: String,
    allLabel: String,
    allSelected: Boolean,
    options: List<String>,
    isSelected: (String) -> Boolean,
    onSelectAll: () -> Unit,
    onSelectOption: (String) -> Unit,
    colorKey: String,
    dropdownTag: String
) {
    val ext = LocalGovBdColors.current
    val style = categoryColorStyle(colorKey)
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ProfFilterLabel(text = label)
        Box {
            Surface(
                onClick = { expanded = true },
                shape = RoundedCornerShape(50),
                color = if (allSelected) ext.softMintBg else style.chipBg,
                border = BorderStroke(0.8.dp, if (allSelected) ext.cardBorder else style.cardBorder),
                modifier = Modifier.testTag(dropdownTag)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = selectedValue,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                        color = if (allSelected) MaterialTheme.colorScheme.onSurface else style.iconTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 170.dp)
                    )
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = label,
                        tint = if (allSelected) MaterialTheme.colorScheme.onSurfaceVariant else style.iconTint,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .widthIn(min = 190.dp, max = 280.dp)
                    .heightIn(max = 320.dp)
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = allLabel,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal),
                            color = if (allSelected) style.iconTint else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    trailingIcon = if (allSelected) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = style.iconTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else null,
                    onClick = {
                        expanded = false
                        onSelectAll()
                    }
                )
                options.forEach { option ->
                    val chosen = isSelected(option)
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal),
                                color = if (chosen) style.iconTint else MaterialTheme.colorScheme.onSurface
                            )
                        },
                        trailingIcon = if (chosen) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = style.iconTint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else null,
                        onClick = {
                            expanded = false
                            onSelectOption(option)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfFilterChipRow(
    rowTag: String,
    allLabel: String,
    allSelected: Boolean,
    allTag: String,
    onSelectAll: () -> Unit,
    options: List<String>,
    isSelected: (String) -> Boolean,
    optionTag: (String) -> String,
    onSelectOption: (String) -> Unit,
    colorKey: String
) {
    if (options.size <= 30) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .testTag(rowTag),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ProfFilterChip(
                label = allLabel,
                selected = allSelected,
                colorKey = colorKey,
                testTag = allTag,
                onClick = onSelectAll
            )
            options.forEach { option ->
                ProfFilterChip(
                    label = option,
                    selected = isSelected(option),
                    colorKey = colorKey,
                    testTag = optionTag(option),
                    onClick = { onSelectOption(option) }
                )
            }
        }
    } else {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag(rowTag),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item(key = allTag, contentType = "filter_chip") {
                ProfFilterChip(
                    label = allLabel,
                    selected = allSelected,
                    colorKey = colorKey,
                    testTag = allTag,
                    onClick = onSelectAll
                )
            }
            lazyRowItems(
                items = options,
                key = { option -> optionTag(option) },
                contentType = { "filter_chip" }
            ) { option ->
                ProfFilterChip(
                    label = option,
                    selected = isSelected(option),
                    colorKey = colorKey,
                    testTag = optionTag(option),
                    onClick = { onSelectOption(option) }
                )
            }
        }
    }
}

@Composable
private fun ProfFilterChip(
    label: String,
    selected: Boolean,
    colorKey: String,
    testTag: String,
    onClick: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val style = categoryColorStyle(colorKey)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) style.iconGradEnd else ext.softMintBg,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) style.iconGradEnd else ext.cardBorder
        ),
        modifier = Modifier.testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
