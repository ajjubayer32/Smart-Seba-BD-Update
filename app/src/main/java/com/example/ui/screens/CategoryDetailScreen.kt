package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.LocalPhone
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GovDirectoryRepository
import com.example.model.CitizenServiceCategory
import com.example.model.CitizenServiceItem
import com.example.model.ForceAgencyItem
import com.example.model.HomeOrgCategory
import com.example.model.HomeOrgItem
import com.example.model.MinistryDepartmentGroup
import com.example.ui.GovBdUiState
import com.example.ui.components.BdGovtLogoEmblem
import com.example.ui.components.CategoryGridTileCard
import com.example.ui.components.HomeOrgListCard
import com.example.ui.components.OrganizationLogoView
import com.example.ui.components.SearchPillBar
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.categoryIconByKey
import com.example.ui.components.formatStatCount
import com.example.ui.components.isLikelyGovtEntity
import com.example.ui.theme.LocalGovBdColors

sealed interface CategoryDetailTarget {
    val stateKey: String

    data class OrgCategory(val category: HomeOrgCategory) : CategoryDetailTarget {
        override val stateKey: String get() = "org_${category.id}"
    }
    data object AllOrgCategories : CategoryDetailTarget {
        override val stateKey: String get() = "all_org_categories"
    }
    data object AllGovtBanks : CategoryDetailTarget {
        override val stateKey: String get() = "all_govt_banks"
    }
    data object AllEducationBoards : CategoryDetailTarget {
        override val stateKey: String get() = "all_education_boards"
    }
    data object AllForces : CategoryDetailTarget {
        override val stateKey: String get() = "all_forces"
    }
    data object GovernmentHospitals : CategoryDetailTarget {
        override val stateKey: String get() = "government_hospitals"
    }
    data class ForceOrganizationDetail(val force: ForceAgencyItem) : CategoryDetailTarget {
        override val stateKey: String get() = "force_org_${force.id}"
    }
    data object MinistriesOverview : CategoryDetailTarget {
        override val stateKey: String get() = "ministries_overview"
    }
    data class MinistryGroupDetail(val group: MinistryDepartmentGroup) : CategoryDetailTarget {
        override val stateKey: String get() = "min_grp_${group.id}"
    }
    data class LawGroupDetail(val group: HomeOrgCategory) : CategoryDetailTarget {
        override val stateKey: String get() = "law_grp_${group.id}"
    }
    data class CitizenCategoryDetail(val category: CitizenServiceCategory) : CategoryDetailTarget {
        override val stateKey: String get() = "cit_cat_${category.id}"
    }
    data class CuratedSection(
        val id: String,
        val titleBn: String,
        val titleEn: String,
        val subtitleBn: String,
        val subtitleEn: String,
        val colorKey: String,
        val iconKey: String,
        val items: List<HomeOrgItem>
    ) : CategoryDetailTarget {
        override val stateKey: String get() = "curated_$id"
    }
    data object ThanaDirectory : CategoryDetailTarget {
        override val stateKey: String get() = "thana_directory"
    }
    data object PostOfficeDirectory : CategoryDetailTarget {
        override val stateKey: String get() = "post_office_directory"
    }
    data object PublicUniversities : CategoryDetailTarget {
        override val stateKey: String get() = "public_universities"
    }
    data object PrivateInternationalUniversities : CategoryDetailTarget {
        override val stateKey: String get() = "private_international_universities"
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CategoryDetailScreen(
    target: CategoryDetailTarget,
    uiState: GovBdUiState,
    onBack: () -> Unit,
    onSelectSubTarget: (CategoryDetailTarget) -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit,
    onOpenInAppUrl: (title: String, url: String) -> Unit = onOpenUrl,
    onTogglePin: (String) -> Unit,
    onDialNumber: (String) -> Unit,
    onCopyText: (label: String, text: String) -> Unit = { _, _ -> },
    onSendEmail: (String) -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    searchQuery: String? = null,
    onSearchQueryChange: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    val isBangla = uiState.isBangla
    val pinnedSet = uiState.pinnedIdsSet
    var localQuery by rememberSaveable(target.stateKey) { mutableStateOf("") }
    var selectedBankCategory by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedHospitalCategory by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedHospitalDivision by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedThanaScope by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedThanaDivision by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var expandedMetroIds by rememberSaveable(target.stateKey) { mutableStateOf(listOf("metro_dmp")) }
    var expandedDistrictIds by rememberSaveable(target.stateKey) { mutableStateOf(emptyList<String>()) }
    var selectedPostDivision by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedPostDistrict by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedPostUpazila by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var expandedPostDistrictIds by rememberSaveable(target.stateKey) { mutableStateOf(emptyList<String>()) }
    var postDisclaimerExpanded by rememberSaveable(target.stateKey) { mutableStateOf(false) }
    var selectedUniversityCategory by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedPrivIntlUniversityCategory by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    val query = searchQuery ?: localQuery
    val updateQuery: (String) -> Unit = { next ->
        if (onSearchQueryChange != null) {
            onSearchQueryChange(next)
        } else {
            localQuery = next
        }
    }

    val headerInfo = remember(target, isBangla) {
        when (target) {
            is CategoryDetailTarget.OrgCategory -> Triple(
                if (isBangla) target.category.nameBn else target.category.nameEn,
                if (isBangla) "মোট তালিকাভুক্ত ${formatStatCount(target.category.totalCount, true)}টি" else "${target.category.totalCount} Listed",
                target.category.colorKey
            )
            CategoryDetailTarget.AllOrgCategories -> Triple(
                if (isBangla) "সকল মূল ক্যাটাগরি" else "All Main Categories",
                if (isBangla) "১৯টি সরকারি প্রতিষ্ঠান ক্যাটাগরি" else "19 Government Organization Categories",
                "blue"
            )
            CategoryDetailTarget.AllGovtBanks -> Triple(
                if (isBangla) "বাংলাদেশের সকল ব্যাংক" else "All Bangladesh Banks",
                if (isBangla) "কেন্দ্রীয়, রাষ্ট্রায়ত্ত, বিশেষায়িত ও বেসরকারি ব্যাংক" else "Central, State-Owned, Specialized & Private Banks",
                "blue"
            )
            CategoryDetailTarget.AllEducationBoards -> Triple(
                if (isBangla) "বাংলাদেশের সকল শিক্ষা বোর্ড" else "All Bangladesh Education Boards",
                if (isBangla) "৯টি সাধারণ, ১টি মাদ্রাসা ও ১টি কারিগরি বোর্ড" else "9 General, 1 Madrasah & 1 Technical Board",
                "purple"
            )
            CategoryDetailTarget.AllForces -> Triple(
                if (isBangla) "বাহিনী ও নিরাপত্তা সংস্থাসমূহ" else "Forces & Security Agencies",
                if (isBangla) "প্রতিরক্ষা, পুলিশ, র‍্যাব, বিজিবি ও জরুরি সেবা" else "Defence, Police, RAB, BGB & Rescue",
                "indigo"
            )
            CategoryDetailTarget.GovernmentHospitals -> Triple(
                if (isBangla) "সরকারি হাসপাতাল ও মেডিকেল কলেজ" else "Government Hospitals & Medical Colleges",
                if (isBangla) "মেডিকেল বিশ্ববিদ্যালয়, বিশেষায়িত, মেডিকেল কলেজ ও জেনারেল হাসপাতাল" else "Medical Universities, Specialized, Colleges & General Hospitals",
                "pink"
            )
            is CategoryDetailTarget.ForceOrganizationDetail -> Triple(
                if (isBangla) target.force.nameBn else target.force.nameEn,
                if (isBangla) target.force.categoryBn else target.force.categoryEn,
                "indigo"
            )
            CategoryDetailTarget.MinistriesOverview -> Triple(
                if (isBangla) "মন্ত্রণালয় ও অধিদপ্তর" else "Ministries & Directorates",
                if (isBangla) "৪৩টি মন্ত্রণালয় ও অধীনস্থ দপ্তরসমূহ" else "43 Ministries & Subordinate Departments",
                "amber"
            )
            is CategoryDetailTarget.MinistryGroupDetail -> Triple(
                if (isBangla) target.group.ministryBn else target.group.ministryEn,
                if (isBangla) "মন্ত্রণালয় ও অধীনস্থ দপ্তরসমূহ" else "Ministry & Subordinate Departments",
                "amber"
            )
            is CategoryDetailTarget.LawGroupDetail -> Triple(
                if (isBangla) target.group.nameBn else target.group.nameEn,
                if (isBangla) "আইন, আদালত ও নিরাপত্তা পোর্টাল" else "Law, Courts & Security Portals",
                target.group.colorKey
            )
            is CategoryDetailTarget.CitizenCategoryDetail -> Triple(
                if (isBangla) target.category.categoryBn else target.category.categoryEn,
                if (isBangla) "নাগরিক ও জরুরি সেবা" else "Citizen & Public Services",
                "green"
            )
            is CategoryDetailTarget.CuratedSection -> Triple(
                if (isBangla) target.titleBn else target.titleEn,
                if (isBangla) target.subtitleBn else target.subtitleEn,
                target.colorKey
            )
            CategoryDetailTarget.ThanaDirectory -> Triple(
                if (isBangla) "থানা ও মেট্রোপলিটন পুলিশ" else "Police Stations & Metro Police",
                if (isBangla) "৮ মেট্রোপলিটন ও ৬৪ জেলার ৬৩৬টি থানা" else "8 Metropolitan Police Units & 636 Thanas",
                "cyan"
            )
            CategoryDetailTarget.PostOfficeDirectory -> Triple(
                if (isBangla) "পোস্ট অফিস ও পোস্টকোড ডিরেক্টরি" else "Post Offices & Postcodes",
                if (isBangla) "৮ বিভাগ • ৬৪ জেলা • ১,৩৪৮টি ডাকঘর" else "8 Divisions • 64 Districts • 1,348 Post Offices",
                "red"
            )
            CategoryDetailTarget.PublicUniversities -> Triple(
                if (isBangla) "পাবলিক বিশ্ববিদ্যালয়" else "Public Universities",
                if (isBangla) "৬টি ক্যাটাগরি • ৬১টি সরকারি বিশ্ববিদ্যালয়" else "6 Categories • 61 Public Universities",
                "green"
            )
            CategoryDetailTarget.PrivateInternationalUniversities -> Triple(
                if (isBangla) "প্রাইভেট ও আন্তর্জাতিক বিশ্ববিদ্যালয়" else "Private & International Universities",
                if (isBangla) "২টি ক্যাটাগরি • ১১৯টি বিশ্ববিদ্যালয়" else "2 Categories • 119 Universities",
                "purple"
            )
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("category_detail_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        val gridCols = if (maxWidth >= 600.dp) 3 else 2

        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .testTag("category_detail_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Back Header
            item(key = "cat_detail_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = ext.softMintBg,
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("category_detail_back_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = if (isBangla) "ফিরে যান" else "Back",
                                tint = ext.brandPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = headerInfo.first,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = headerInfo.second,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Internal Search Bar (hidden on single-organization detail screen)
            if (target !is CategoryDetailTarget.ForceOrganizationDetail) {
                item(key = "cat_detail_search") {
                    SearchPillBar(
                        query = query,
                        onQueryChange = updateQuery,
                        placeholder = when (target) {
                            CategoryDetailTarget.PostOfficeDirectory -> if (isBangla) {
                                "পোস্ট অফিস, পোস্টকোড (যেমন 1000), উপজেলা বা জেলা খুঁজুন..."
                            } else {
                                "Search post office, postcode (e.g. 1000), upazila or district..."
                            }
                            CategoryDetailTarget.PublicUniversities -> if (isBangla) {
                                "বিশ্ববিদ্যালয়, সংক্ষিপ্ত নাম (যেমন DU, BUET) বা জেলা খুঁজুন..."
                            } else {
                                "Search university, short name (e.g. DU, BUET) or location..."
                            }
                            CategoryDetailTarget.PrivateInternationalUniversities -> if (isBangla) {
                                "প্রাইভেট বা আন্তর্জাতিক বিশ্ববিদ্যালয় বা ওয়েবসাইট খুঁজুন..."
                            } else {
                                "Search private or international university or website..."
                            }
                            else -> if (isBangla) {
                                "এই তালিকায় প্রতিষ্ঠান বা ওয়েবসাইট খুঁজুন..."
                            } else {
                                "Search within this category..."
                            }
                        },
                        testTag = "category_detail_search"
                    )
                }
            }

            when (target) {
                CategoryDetailTarget.AllOrgCategories -> {
                    val filtered = uiState.homeOrgCategories.filter { cat ->
                        query.isBlank() ||
                            cat.nameBn.contains(query, true) ||
                            cat.nameEn.contains(query, true) ||
                            cat.items.any {
                                it.nameBn.contains(query, true) || it.nameEn.contains(query, true)
                            }
                    }
                    val rows = filtered.chunked(gridCols)
                    items(rows.size, key = { "all_cat_row_$it" }) { idx ->
                        val row = rows[idx]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            row.forEach { cat ->
                                val catIconRes = when (cat.id) {
                                    "org_banks_finance" -> R.drawable.cat_icon_banks
                                    "org_education_board" -> R.drawable.cat_icon_education_board
                                    else -> null
                                }
                                CategoryGridTileCard(
                                    title = if (isBangla) cat.nameBn else cat.nameEn,
                                    countText = formatStatCount(cat.totalCount, isBangla),
                                    icon = categoryIconByKey(cat.iconKey),
                                    colorKey = cat.colorKey,
                                    onClick = {
                                        if (cat.id == "org_banks_finance") {
                                            onSelectSubTarget(CategoryDetailTarget.AllGovtBanks)
                                        } else {
                                            onSelectSubTarget(CategoryDetailTarget.OrgCategory(cat))
                                        }
                                    },
                                    testTag = "detail_cat_tile_${cat.id}",
                                    iconRes = catIconRes,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(gridCols - row.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                is CategoryDetailTarget.OrgCategory -> {
                    val itemsList = target.category.items.filter { item ->
                        matchesQueryHomeOrg(item, query)
                    }
                    if (itemsList.isEmpty()) {
                        item { EmptyCategoryFilterMessage(isBangla) }
                    } else {
                        items(itemsList, key = { "detail_org_${it.id}" }) { item ->
                            HomeOrgListCard(
                                item = item,
                                isBangla = isBangla,
                                isPinned = item.id in pinnedSet,
                                colorKey = target.category.colorKey,
                                fallbackIcon = categoryIconByKey(target.category.iconKey),
                                onTogglePin = { onTogglePin(item.id) },
                                onOpenPortal = {
                                    onOpenUrl(if (isBangla) item.nameBn else item.nameEn, item.url)
                                }
                            )
                        }
                    }
                }

                CategoryDetailTarget.AllGovtBanks -> {
                    val banks = uiState.govtBanks.filter { matchesQueryHomeOrg(it, query) }
                    renderCategorizedBankDirectory(
                        allBanks = uiState.govtBanks,
                        filteredBanks = banks,
                        selectedCategoryKey = selectedBankCategory,
                        onSelectCategoryKey = { selectedBankCategory = it },
                        isBangla = isBangla,
                        pinnedSet = pinnedSet,
                        onTogglePin = onTogglePin,
                        onOpenUrl = onOpenUrl,
                        onDialNumber = onDialNumber,
                        onCopyText = onCopyText
                    )
                }

                CategoryDetailTarget.AllEducationBoards -> {
                    val boards = uiState.educationBoards.filter { matchesQueryHomeOrg(it, query) }
                    if (boards.isEmpty()) {
                        item { EmptyCategoryFilterMessage(isBangla) }
                    } else {
                        items(boards, key = { "detail_eduboard_${it.id}" }) { board ->
                            HomeOrgListCard(
                                item = board,
                                isBangla = isBangla,
                                isPinned = board.id in pinnedSet,
                                colorKey = "purple",
                                fallbackIcon = Icons.Rounded.School,
                                onTogglePin = { onTogglePin(board.id) },
                                onOpenPortal = {
                                    onOpenUrl(if (isBangla) board.nameBn else board.nameEn, board.url)
                                }
                            )
                        }
                    }
                }

                CategoryDetailTarget.AllForces -> {
                    val forces = uiState.forcesAgencies.filter { f ->
                        query.isBlank() ||
                            f.nameBn.contains(query, true) ||
                            f.nameEn.contains(query, true) ||
                            f.summaryBn.contains(query, true) ||
                            f.website.contains(query, true)
                    }
                    if (forces.isEmpty()) {
                        item { EmptyCategoryFilterMessage(isBangla) }
                    } else {
                        items(forces, key = { "detail_force_${it.id}" }) { force ->
                            ForceDetailRowCard(
                                item = force,
                                isBangla = isBangla,
                                isPinned = "force_${force.id}" in pinnedSet,
                                onTogglePin = { onTogglePin("force_${force.id}") },
                                onSelectForce = {
                                    onSelectSubTarget(CategoryDetailTarget.ForceOrganizationDetail(force))
                                },
                                onOpenPortal = {
                                    onOpenUrl(if (isBangla) force.nameBn else force.nameEn, force.website)
                                }
                            )
                        }
                    }
                }

                CategoryDetailTarget.GovernmentHospitals -> {
                    val filteredHospitals = uiState.medicalHospitals.filter { hosp ->
                        GovDirectoryRepository.matchesHospitalSearch(hosp, query, uiState.enableTypoTolerantSearch)
                    }
                    renderMedicalHospitalsDirectory(
                        allHospitals = uiState.medicalHospitals,
                        filteredHospitals = filteredHospitals,
                        selectedCategoryKey = selectedHospitalCategory,
                        onSelectCategoryKey = { selectedHospitalCategory = it },
                        selectedDivisionKey = selectedHospitalDivision,
                        onSelectDivisionKey = { selectedHospitalDivision = it },
                        isBangla = isBangla,
                        pinnedSet = pinnedSet,
                        onTogglePin = onTogglePin,
                        onOpenInAppUrl = onOpenInAppUrl,
                        onDialNumber = onDialNumber
                    )
                }

                CategoryDetailTarget.ThanaDirectory -> {
                    renderThanaDirectory(
                        thanaDirectory = uiState.thanaDirectory,
                        query = query,
                        selectedScopeKey = selectedThanaScope,
                        onSelectScopeKey = { selectedThanaScope = it },
                        selectedDivisionKey = selectedThanaDivision,
                        onSelectDivisionKey = { selectedThanaDivision = it },
                        expandedMetroIds = expandedMetroIds.toSet(),
                        onToggleMetroExpanded = { id ->
                            expandedMetroIds = if (id in expandedMetroIds) {
                                expandedMetroIds - id
                            } else {
                                expandedMetroIds + id
                            }
                        },
                        expandedDistrictIds = expandedDistrictIds.toSet(),
                        onToggleDistrictExpanded = { id ->
                            expandedDistrictIds = if (id in expandedDistrictIds) {
                                expandedDistrictIds - id
                            } else {
                                expandedDistrictIds + id
                            }
                        },
                        isBangla = isBangla,
                        onOpenUrl = onOpenUrl,
                        onSendEmail = onSendEmail
                    )
                }

                CategoryDetailTarget.PostOfficeDirectory -> {
                    renderPostOfficeDirectory(
                        postOfficeDirectory = uiState.postOfficeDirectory,
                        query = query,
                        selectedDivisionKey = selectedPostDivision,
                        onSelectDivisionKey = { divKey ->
                            selectedPostDivision = divKey
                            selectedPostDistrict = "all"
                            selectedPostUpazila = "all"
                        },
                        selectedDistrictKey = selectedPostDistrict,
                        onSelectDistrictKey = { distKey ->
                            selectedPostDistrict = distKey
                            selectedPostUpazila = "all"
                        },
                        selectedUpazilaKey = selectedPostUpazila,
                        onSelectUpazilaKey = { selectedPostUpazila = it },
                        expandedDistrictIds = expandedPostDistrictIds.toSet(),
                        onToggleDistrictExpanded = { id ->
                            expandedPostDistrictIds = if (id in expandedPostDistrictIds) {
                                expandedPostDistrictIds - id
                            } else {
                                expandedPostDistrictIds + id
                            }
                        },
                        disclaimerExpanded = postDisclaimerExpanded,
                        onToggleDisclaimerExpanded = { postDisclaimerExpanded = !postDisclaimerExpanded },
                        isBangla = isBangla,
                        onCopyText = onCopyText,
                        onOpenUrl = onOpenUrl
                    )
                }

                CategoryDetailTarget.PublicUniversities -> {
                    renderPublicUniversitiesDirectory(
                        universityDirectory = uiState.publicUniversityDirectory,
                        query = query,
                        selectedCategoryKey = selectedUniversityCategory,
                        onSelectCategoryKey = { selectedUniversityCategory = it },
                        enableTypoTolerantSearch = uiState.enableTypoTolerantSearch,
                        isBangla = isBangla,
                        pinnedSet = pinnedSet,
                        onTogglePin = onTogglePin,
                        onOpenUrl = onOpenUrl
                    )
                }

                CategoryDetailTarget.PrivateInternationalUniversities -> {
                    renderPrivateInternationalUniversitiesDirectory(
                        directory = uiState.privateInternationalUniversityDirectory,
                        query = query,
                        selectedCategoryKey = selectedPrivIntlUniversityCategory,
                        onSelectCategoryKey = { selectedPrivIntlUniversityCategory = it },
                        enableTypoTolerantSearch = uiState.enableTypoTolerantSearch,
                        isBangla = isBangla,
                        pinnedSet = pinnedSet,
                        onTogglePin = onTogglePin,
                        onOpenUrl = onOpenUrl
                    )
                }

                is CategoryDetailTarget.ForceOrganizationDetail -> {
                    renderForceOrganizationDetail(
                        force = target.force,
                        uiState = uiState,
                        isBangla = isBangla,
                        isPinned = "force_${target.force.id}" in pinnedSet,
                        onTogglePin = onTogglePin,
                        onOpenUrl = onOpenUrl,
                        onSelectUnit = { unit ->
                            onSelectSubTarget(CategoryDetailTarget.ForceOrganizationDetail(unit))
                        }
                    )
                }

                CategoryDetailTarget.MinistriesOverview -> {
                    val groups = uiState.ministryDepartmentGroups.filter { g ->
                        query.isBlank() ||
                            g.ministryBn.contains(query, true) ||
                            g.ministryEn.contains(query, true) ||
                            g.departments.any { it.nameBn.contains(query, true) || it.nameEn.contains(query, true) }
                    }
                    val ministries = uiState.ministriesDirectory.filter { m ->
                        query.isBlank() || m.nameBn.contains(query, true) || m.nameEn.contains(query, true)
                    }
                    if (groups.isNotEmpty()) {
                        item {
                            Text(
                                text = if (isBangla) "মন্ত্রণালয় ও অধীনস্থ বিভাগ (${groups.size})" else "Ministries & Departments (${groups.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = ext.brandPrimary
                            )
                        }
                        items(groups, key = { "detail_mgroup_${it.id}" }) { grp ->
                            val grpStyle = categoryColorStyle("amber")
                            val grpPinned = grp.id in pinnedSet
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    if (grpPinned) 1.5.dp else 1.dp,
                                    if (grpPinned) ext.amberText.copy(alpha = 0.65f) else ext.cardBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .combinedClickable(
                                        onClick = { onSelectSubTarget(CategoryDetailTarget.MinistryGroupDetail(grp)) },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onTogglePin(grp.id)
                                        }
                                    )
                                    .testTag("detail_ministry_group_${grp.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OrganizationLogoView(
                                        logoUrl = "",
                                        fallbackIcon = Icons.Rounded.AccountBalance,
                                        colorKey = "amber",
                                        contentDescription = if (isBangla) grp.ministryBn else grp.ministryEn,
                                        size = 42.dp,
                                        isGovtEntity = true,
                                        itemId = grp.id,
                                        portalUrl = grp.url
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isBangla) grp.ministryBn else grp.ministryEn,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (isBangla) {
                                                "${formatStatCount(grp.departments.size, true)}টি অধীনস্থ দপ্তর"
                                            } else {
                                                "${grp.departments.size} Departments"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = grpStyle.iconTint
                                        )
                                    }
                                    if (grpPinned) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = "Pinned",
                                            tint = ext.amberText,
                                            modifier = Modifier
                                                .padding(end = 6.dp)
                                                .size(18.dp)
                                        )
                                    }
                                    Surface(
                                        onClick = {
                                            onOpenUrl(if (isBangla) grp.ministryBn else grp.ministryEn, grp.url)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = grpStyle.iconGradEnd
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = "Open Ministry",
                                            tint = Color.White,
                                            modifier = Modifier.padding(8.dp).size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (ministries.isNotEmpty()) {
                        item {
                            Text(
                                text = if (isBangla) "সকল মন্ত্রণালয় ও বিভাগ (${ministries.size})" else "All Ministries (${ministries.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        items(ministries, key = { "detail_min_${it.id}" }) { min ->
                            HomeOrgListCard(
                                item = HomeOrgItem(
                                    id = min.id,
                                    categoryId = "ministries",
                                    nameBn = min.nameBn,
                                    nameEn = min.nameEn,
                                    descBn = "বাংলাদেশ সরকার • অফিসিয়াল মন্ত্রণালয় পোর্টাল",
                                    descEn = "Government of Bangladesh • Official Ministry Portal",
                                    url = min.url
                                ),
                                isBangla = isBangla,
                                isPinned = min.id in pinnedSet,
                                colorKey = "amber",
                                fallbackIcon = Icons.Rounded.AccountBalance,
                                onTogglePin = { onTogglePin(min.id) },
                                onOpenPortal = { onOpenUrl(if (isBangla) min.nameBn else min.nameEn, min.url) }
                            )
                        }
                    }
                }

                is CategoryDetailTarget.MinistryGroupDetail -> {
                    item {
                        HomeOrgListCard(
                            item = HomeOrgItem(
                                id = target.group.id,
                                categoryId = "ministries",
                                nameBn = target.group.ministryBn,
                                nameEn = target.group.ministryEn,
                                descBn = "মূল মন্ত্রণালয় ওয়েবসাইট",
                                descEn = "Parent Ministry Official Website",
                                url = target.group.url
                            ),
                            isBangla = isBangla,
                            isPinned = target.group.id in pinnedSet,
                            colorKey = "amber",
                            fallbackIcon = Icons.Rounded.AccountBalance,
                            onTogglePin = { onTogglePin(target.group.id) },
                            onOpenPortal = {
                                onOpenUrl(if (isBangla) target.group.ministryBn else target.group.ministryEn, target.group.url)
                            }
                        )
                    }
                    val depts = target.group.departments.filter { d ->
                        query.isBlank() || d.nameBn.contains(query, true) || d.nameEn.contains(query, true)
                    }
                    items(depts, key = { "detail_mdept_${it.id}" }) { dept ->
                        HomeOrgListCard(
                            item = HomeOrgItem(
                                id = dept.id,
                                categoryId = "ministries",
                                nameBn = dept.nameBn,
                                nameEn = dept.nameEn,
                                descBn = dept.parentMinistryBn,
                                descEn = dept.parentMinistryEn,
                                url = dept.url
                            ),
                            isBangla = isBangla,
                            isPinned = dept.id in pinnedSet,
                            colorKey = "blue",
                            fallbackIcon = Icons.Rounded.AccountBalance,
                            onTogglePin = { onTogglePin(dept.id) },
                            onOpenPortal = {
                                onOpenUrl(if (isBangla) dept.nameBn else dept.nameEn, dept.url)
                            }
                        )
                    }
                }

                is CategoryDetailTarget.LawGroupDetail -> {
                    val itemsList = target.group.items.filter { matchesQueryHomeOrg(it, query) }
                    if (itemsList.isEmpty()) {
                        item { EmptyCategoryFilterMessage(isBangla) }
                    } else {
                        items(itemsList, key = { "detail_law_${it.id}" }) { item ->
                            HomeOrgListCard(
                                item = item,
                                isBangla = isBangla,
                                isPinned = item.id in pinnedSet,
                                colorKey = target.group.colorKey,
                                fallbackIcon = categoryIconByKey(target.group.iconKey),
                                onTogglePin = { onTogglePin(item.id) },
                                onOpenPortal = {
                                    onOpenUrl(if (isBangla) item.nameBn else item.nameEn, item.url)
                                }
                            )
                        }
                    }
                }

                is CategoryDetailTarget.CitizenCategoryDetail -> {
                    val services = target.category.services.filter { svc ->
                        query.isBlank() ||
                            svc.nameBn.contains(query, true) ||
                            svc.nameEn.contains(query, true) ||
                            svc.departmentBn.contains(query, true) ||
                            svc.url.contains(query, true)
                    }
                    if (services.isEmpty()) {
                        item { EmptyCategoryFilterMessage(isBangla) }
                    } else {
                        items(services, key = { "detail_citsvc_${it.id}" }) { svc ->
                            CitizenDetailRowCard(
                                item = svc,
                                isBangla = isBangla,
                                isPinned = svc.id in pinnedSet,
                                onTogglePin = { onTogglePin(svc.id) },
                                onOpenPortal = { onOpenUrl(if (isBangla) svc.nameBn else svc.nameEn, svc.url) },
                                onDial = onDialNumber
                            )
                        }
                    }
                }

                is CategoryDetailTarget.CuratedSection -> {
                    val itemsList = target.items.filter { matchesQueryHomeOrg(it, query) }
                    if (itemsList.isEmpty()) {
                        item { EmptyCategoryFilterMessage(isBangla) }
                    } else {
                        items(itemsList, key = { "detail_curated_${it.id}" }) { item ->
                            HomeOrgListCard(
                                item = item,
                                isBangla = isBangla,
                                isPinned = item.id in pinnedSet,
                                colorKey = target.colorKey,
                                fallbackIcon = categoryIconByKey(target.iconKey),
                                onTogglePin = { onTogglePin(item.id) },
                                onOpenPortal = {
                                    onOpenUrl(if (isBangla) item.nameBn else item.nameEn, item.url)
                                }
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

private fun matchesQueryHomeOrg(item: HomeOrgItem, query: String): Boolean {
    if (query.isBlank()) return true
    val q = query.trim()
    return item.nameBn.contains(q, true) ||
        item.nameEn.contains(q, true) ||
        item.descBn.contains(q, true) ||
        item.descEn.contains(q, true) ||
        item.badgeBn.contains(q, true) ||
        item.badgeEn.contains(q, true) ||
        item.hotline.contains(q, true) ||
        item.swiftCode.contains(q, true) ||
        item.appName.contains(q, true) ||
        item.url.contains(q, true) ||
        item.keywords.any { it.contains(q, true) }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ForceDetailRowCard(
    item: ForceAgencyItem,
    isBangla: Boolean,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onSelectForce: () -> Unit,
    onOpenPortal: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    val style = categoryColorStyle("indigo")
    val title = if (isBangla) item.nameBn else item.nameEn
    val isGovt = isLikelyGovtEntity(item.website, "forces")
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
                onClick = onSelectForce,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePin()
                }
            )
            .testTag("detail_force_card_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OrganizationLogoView(
                logoUrl = item.logoUrl,
                fallbackIcon = Icons.Rounded.Shield,
                colorKey = "indigo",
                contentDescription = title,
                size = 46.dp,
                isGovtEntity = isGovt,
                itemId = "force_${item.id}",
                portalUrl = item.website
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isBangla) item.summaryBn else item.summaryEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.domainDisplay,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = ext.verifiedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.links.size > 1 || item.relatedUnitIds.isNotEmpty()) {
                        Text(
                            text = if (isBangla) {
                                "• ${formatStatCount(maxOf(item.links.size, 1), true)} লিংক"
                            } else {
                                "• ${maxOf(item.links.size, 1)} links"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = style.iconTint,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
            IconButton(onClick = onTogglePin) {
                Icon(
                    imageVector = if (isPinned) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                    contentDescription = if (isPinned) "Unpin" else "Pin",
                    tint = if (isPinned) ext.amberText else ext.textMuted
                )
            }
            Surface(
                onClick = onOpenPortal,
                shape = RoundedCornerShape(8.dp),
                color = ext.brandPrimary,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("detail_force_open_${item.id}")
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

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun CitizenDetailRowCard(
    item: CitizenServiceItem,
    isBangla: Boolean,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onOpenPortal: () -> Unit,
    onDial: (String) -> Unit
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    val style = categoryColorStyle("green")
    val title = if (isBangla) item.nameBn else item.nameEn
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
                onClick = onOpenPortal,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePin()
                }
            )
            .testTag("detail_citsvc_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OrganizationLogoView(
                logoUrl = item.logoUrl,
                fallbackIcon = Icons.Rounded.Public,
                colorKey = "green",
                contentDescription = title,
                size = 44.dp,
                isGovtEntity = true,
                itemId = item.id,
                portalUrl = item.url
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isBangla) item.departmentBn else item.departmentEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = item.domainDisplay,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = ext.verifiedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.hotline.isNotBlank()) {
                        Surface(
                            onClick = { onDial(item.hotline) },
                            shape = RoundedCornerShape(50),
                            color = ext.emergencyBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalPhone,
                                    contentDescription = null,
                                    tint = ext.emergencyAccent,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = item.hotline,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ext.emergencyAccent,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
            IconButton(onClick = onTogglePin) {
                Icon(
                    imageVector = if (isPinned) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                    contentDescription = if (isPinned) "Unpin" else "Pin",
                    tint = if (isPinned) ext.amberText else ext.textMuted
                )
            }
            Surface(
                onClick = onOpenPortal,
                shape = RoundedCornerShape(10.dp),
                color = style.iconGradEnd,
                modifier = Modifier.minimumInteractiveComponentSize()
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
private fun EmptyCategoryFilterMessage(isBangla: Boolean) {
    val ext = LocalGovBdColors.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                text = if (isBangla) "কোনো প্রতিষ্ঠান বা পোর্টাল পাওয়া যায়নি" else "No matching organizations found",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
