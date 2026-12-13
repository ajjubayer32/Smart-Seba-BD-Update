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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GovDirectoryRepository
import com.example.model.CitizenServiceCategory
import com.example.model.CitizenServiceItem
import com.example.model.CollegeSchoolInstituteItem
import com.example.model.ForceAgencyItem
import com.example.model.GovtTechnicalInstituteItem
import com.example.model.HomeOrgCategory
import com.example.model.HomeOrgItem
import com.example.model.MadrasahInstituteItem
import com.example.model.MfsServiceProvider
import com.example.model.MinistryDepartmentGroup
import com.example.model.MobileOperatorItem
import com.example.model.ProfessionalInstituteItem
import com.example.model.SchoolInstituteItem
import com.example.model.TechnicalInstituteItem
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
    data object FireStationDirectory : CategoryDetailTarget {
        override val stateKey: String get() = "fire_station_directory"
    }
    data object PublicUniversities : CategoryDetailTarget {
        override val stateKey: String get() = "public_universities"
    }
    data object PrivateInternationalUniversities : CategoryDetailTarget {
        override val stateKey: String get() = "private_international_universities"
    }
    data object MfsServices : CategoryDetailTarget {
        override val stateKey: String get() = "mfs_services"
    }
    data class MfsProviderDetail(val provider: MfsServiceProvider) : CategoryDetailTarget {
        override val stateKey: String get() = "mfs_${provider.serviceId}"
    }
    data object MobileOperators : CategoryDetailTarget {
        override val stateKey: String get() = "mobile_operators"
    }
    data class MobileOperatorDetail(val operator: MobileOperatorItem) : CategoryDetailTarget {
        override val stateKey: String get() = "tel_${operator.serviceId}"
    }
    data object ProfessionalInstitutes : CategoryDetailTarget {
        override val stateKey: String get() = "professional_institutes"
    }
    data class ProfessionalInstituteDetail(val institute: ProfessionalInstituteItem) : CategoryDetailTarget {
        override val stateKey: String get() = "prof_${institute.eiinNo}"
    }
    data object TechnicalInstitutes : CategoryDetailTarget {
        override val stateKey: String get() = "technical_institutes"
    }
    data class TechnicalInstituteDetail(val institute: TechnicalInstituteItem) : CategoryDetailTarget {
        override val stateKey: String get() = "tech_${institute.eiinNo}"
    }
    data object GovtTechnicalInstitutes : CategoryDetailTarget {
        override val stateKey: String get() = "govt_technical_institutes"
    }
    data class GovtTechnicalInstituteDetail(val institute: GovtTechnicalInstituteItem) : CategoryDetailTarget {
        override val stateKey: String get() = "govt_tech_${institute.eiinNo}"
    }
    data object CollegeSchoolInstitutes : CategoryDetailTarget {
        override val stateKey: String get() = "college_school_institutes"
    }
    data class CollegeSchoolInstituteDetail(val institute: CollegeSchoolInstituteItem) : CategoryDetailTarget {
        override val stateKey: String get() = "college_school_${institute.eiinNo}"
    }
    data object MadrasahInstitutes : CategoryDetailTarget {
        override val stateKey: String get() = "madrasah_institutes"
    }
    data class MadrasahInstituteDetail(val institute: MadrasahInstituteItem) : CategoryDetailTarget {
        override val stateKey: String get() = "madrasah_${institute.eiinNo}"
    }
    data object SchoolInstitutes : CategoryDetailTarget {
        override val stateKey: String get() = "school_institutes"
    }
    data class SchoolInstituteDetail(val institute: SchoolInstituteItem) : CategoryDetailTarget {
        override val stateKey: String get() = "school_${institute.eiinNo}"
    }
    data object NagorikSeba : CategoryDetailTarget {
        override val stateKey: String get() = "nagorik_seba"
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
    var selectedFireDivision by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedFireDistrict by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var expandedFireDistrictIds by rememberSaveable(target.stateKey) { mutableStateOf(emptyList<String>()) }
    var selectedUniversityCategory by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedPrivIntlUniversityCategory by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedProfDivision by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedProfDistrict by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedProfThana by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedProfLevel by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedTechDivision by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedTechDistrict by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedTechThana by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedTechLevel by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedGovtTechDivision by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedGovtTechDistrict by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedGovtTechThana by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedGovtTechLevel by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedCollegeSchoolDivision by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedCollegeSchoolDistrict by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedCollegeSchoolThana by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedCollegeSchoolLevel by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedMadrasahDivision by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedMadrasahDistrict by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedMadrasahThana by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedMadrasahLevel by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedSchoolDivision by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedSchoolDistrict by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedSchoolThana by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedSchoolLevel by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var schoolVisibleLimit by rememberSaveable(target.stateKey) { mutableIntStateOf(80) }
    var selectedNagorikScope by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    var selectedNagorikTopic by rememberSaveable(target.stateKey) { mutableStateOf("all") }
    val query = searchQuery ?: localQuery
    val updateQuery: (String) -> Unit = { next ->
        schoolVisibleLimit = 80
        if (onSearchQueryChange != null) {
            onSearchQueryChange(next)
        } else {
            localQuery = next
        }
    }

    val thanaMemo = if (target == CategoryDetailTarget.ThanaDirectory) {
        rememberThanaDirectoryMemo(
            thanaDirectory = uiState.thanaDirectory,
            query = query,
            selectedScopeKey = selectedThanaScope,
            selectedDivisionKey = selectedThanaDivision
        )
    } else null

    val postMemo = if (target == CategoryDetailTarget.PostOfficeDirectory) {
        rememberPostOfficeDirectoryMemo(
            postOfficeDirectory = uiState.postOfficeDirectory,
            query = query,
            selectedDivisionKey = selectedPostDivision,
            selectedDistrictKey = selectedPostDistrict,
            selectedUpazilaKey = selectedPostUpazila
        )
    } else null

    val fireMemo = if (target == CategoryDetailTarget.FireStationDirectory) {
        rememberFireStationDirectoryMemo(
            fireStationDirectory = uiState.fireStationDirectory,
            query = query,
            selectedDivisionKey = selectedFireDivision,
            selectedDistrictKey = selectedFireDistrict
        )
    } else null

    val profMemo = if (target == CategoryDetailTarget.ProfessionalInstitutes) {
        rememberInstituteDirectoryMemo(
            allInstitutes = uiState.professionalInstitutes,
            query = query,
            selectedDivision = selectedProfDivision,
            selectedDistrict = selectedProfDistrict,
            selectedThana = selectedProfThana,
            selectedEducationLevel = selectedProfLevel,
            enableTypoTolerantSearch = uiState.enableTypoTolerantSearch
        )
    } else null

    val techMapped = if (target == CategoryDetailTarget.TechnicalInstitutes) {
        rememberMappedInstituteDirectoryMemo(
            allInstitutes = uiState.technicalInstitutes,
            toRecord = { it.toInstituteRecord() },
            getEiin = { it.eiinNo },
            query = query,
            selectedDivision = selectedTechDivision,
            selectedDistrict = selectedTechDistrict,
            selectedThana = selectedTechThana,
            selectedEducationLevel = selectedTechLevel,
            enableTypoTolerantSearch = uiState.enableTypoTolerantSearch
        )
    } else null

    val govtTechMapped = if (target == CategoryDetailTarget.GovtTechnicalInstitutes) {
        rememberMappedInstituteDirectoryMemo(
            allInstitutes = uiState.govtTechnicalInstitutes,
            toRecord = { it.toInstituteRecord() },
            getEiin = { it.eiinNo },
            query = query,
            selectedDivision = selectedGovtTechDivision,
            selectedDistrict = selectedGovtTechDistrict,
            selectedThana = selectedGovtTechThana,
            selectedEducationLevel = selectedGovtTechLevel,
            enableTypoTolerantSearch = uiState.enableTypoTolerantSearch
        )
    } else null

    val collegeSchoolMapped = if (target == CategoryDetailTarget.CollegeSchoolInstitutes) {
        rememberMappedInstituteDirectoryMemo(
            allInstitutes = uiState.collegeSchoolInstitutes,
            toRecord = { it.toInstituteRecord() },
            getEiin = { it.eiinNo },
            query = query,
            selectedDivision = selectedCollegeSchoolDivision,
            selectedDistrict = selectedCollegeSchoolDistrict,
            selectedThana = selectedCollegeSchoolThana,
            selectedEducationLevel = selectedCollegeSchoolLevel,
            enableTypoTolerantSearch = uiState.enableTypoTolerantSearch
        )
    } else null

    val madrasahMapped = if (target == CategoryDetailTarget.MadrasahInstitutes) {
        rememberMappedInstituteDirectoryMemo(
            allInstitutes = uiState.madrasahInstitutes,
            toRecord = { it.toInstituteRecord() },
            getEiin = { it.eiinNo },
            query = query,
            selectedDivision = selectedMadrasahDivision,
            selectedDistrict = selectedMadrasahDistrict,
            selectedThana = selectedMadrasahThana,
            selectedEducationLevel = selectedMadrasahLevel,
            enableTypoTolerantSearch = uiState.enableTypoTolerantSearch
        )
    } else null

    val schoolMemo = if (target == CategoryDetailTarget.SchoolInstitutes) {
        rememberSchoolDirectoryMemo(
            allInstitutes = uiState.schoolInstitutes,
            query = query,
            selectedDivision = selectedSchoolDivision,
            selectedDistrict = selectedSchoolDistrict,
            selectedThana = selectedSchoolThana,
            selectedEducationLevel = selectedSchoolLevel,
            enableTypoTolerantSearch = uiState.enableTypoTolerantSearch
        )
    } else null

    val schoolRawByEiin = if (target == CategoryDetailTarget.SchoolInstitutes) {
        remember(uiState.schoolInstitutes) {
            uiState.schoolInstitutes.associateBy { it.eiinNo }
        }
    } else null

    val orgCatFiltered = if (target is CategoryDetailTarget.OrgCategory) {
        remember(target.category.items, query) {
            target.category.items.filter { matchesQueryHomeOrg(it, query) }
        }
    } else emptyList()

    val govtBanksFiltered = if (target == CategoryDetailTarget.AllGovtBanks) {
        remember(uiState.govtBanks, query) {
            uiState.govtBanks.filter { matchesQueryHomeOrg(it, query) }
        }
    } else emptyList()

    val eduBoardsFiltered = if (target == CategoryDetailTarget.AllEducationBoards) {
        remember(uiState.educationBoards, query) {
            uiState.educationBoards.filter { matchesQueryHomeOrg(it, query) }
        }
    } else emptyList()

    val forcesFiltered = if (target == CategoryDetailTarget.AllForces) {
        remember(uiState.forcesAgencies, query) {
            uiState.forcesAgencies.filter { f ->
                query.isBlank() ||
                    f.nameBn.contains(query, true) ||
                    f.nameEn.contains(query, true) ||
                    f.summaryBn.contains(query, true) ||
                    f.website.contains(query, true)
            }
        }
    } else emptyList()

    val hospitalsFiltered = if (target == CategoryDetailTarget.GovernmentHospitals) {
        remember(uiState.medicalHospitals, query, uiState.enableTypoTolerantSearch) {
            uiState.medicalHospitals.filter { hosp ->
                GovDirectoryRepository.matchesHospitalSearch(hosp, query, uiState.enableTypoTolerantSearch)
            }
        }
    } else emptyList()

    val bankMemo = if (target == CategoryDetailTarget.AllGovtBanks) {
        rememberBankDirectoryMemo(
            allBanks = uiState.govtBanks,
            filteredBanks = govtBanksFiltered,
            selectedCategoryKey = selectedBankCategory
        )
    } else null

    val hospitalsMemo = if (target == CategoryDetailTarget.GovernmentHospitals) {
        rememberHospitalsDirectoryMemo(
            allHospitals = uiState.medicalHospitals,
            filteredHospitals = hospitalsFiltered,
            selectedCategoryKey = selectedHospitalCategory,
            selectedDivisionKey = selectedHospitalDivision
        )
    } else null

    val pubUnivMemo = if (target == CategoryDetailTarget.PublicUniversities) {
        rememberPublicUniversityDirectoryMemo(
            universityDirectory = uiState.publicUniversityDirectory,
            query = query,
            selectedCategoryKey = selectedUniversityCategory,
            enableTypoTolerantSearch = uiState.enableTypoTolerantSearch
        )
    } else null

    val privIntlUnivMemo = if (target == CategoryDetailTarget.PrivateInternationalUniversities) {
        rememberPrivIntlUniversityDirectoryMemo(
            directory = uiState.privateInternationalUniversityDirectory,
            query = query,
            selectedCategoryKey = selectedPrivIntlUniversityCategory,
            enableTypoTolerantSearch = uiState.enableTypoTolerantSearch
        )
    } else null

    val mfsMemo = if (target == CategoryDetailTarget.MfsServices) {
        rememberMfsDirectoryMemo(
            mfsServices = uiState.mfsServices,
            query = query,
            enableTypoTolerantSearch = uiState.enableTypoTolerantSearch
        )
    } else null

    val mfsDetailMemo = if (target is CategoryDetailTarget.MfsProviderDetail) {
        rememberMfsProviderDetailMemo(
            provider = target.provider,
            query = query
        )
    } else null

    val mobileOpMemo = if (target == CategoryDetailTarget.MobileOperators) {
        rememberMobileOperatorsDirectoryMemo(
            data = uiState.mobileOperatorsData,
            query = query,
            enableTypoTolerantSearch = uiState.enableTypoTolerantSearch
        )
    } else null

    val mobileOpDetailMemo = if (target is CategoryDetailTarget.MobileOperatorDetail) {
        rememberMobileOperatorDetailMemo(
            operator = target.operator,
            query = query
        )
    } else null

    val ministryGroupsFiltered = if (target == CategoryDetailTarget.MinistriesOverview) {
        remember(uiState.ministryDepartmentGroups, query) {
            uiState.ministryDepartmentGroups.filter { g ->
                query.isBlank() ||
                    g.ministryBn.contains(query, true) ||
                    g.ministryEn.contains(query, true) ||
                    g.departments.any { it.nameBn.contains(query, true) || it.nameEn.contains(query, true) }
            }
        }
    } else emptyList()

    val ministriesFiltered = if (target == CategoryDetailTarget.MinistriesOverview) {
        remember(uiState.ministriesDirectory, query) {
            uiState.ministriesDirectory.filter { m ->
                query.isBlank() || m.nameBn.contains(query, true) || m.nameEn.contains(query, true)
            }
        }
    } else emptyList()

    val ministryDeptsFiltered = if (target is CategoryDetailTarget.MinistryGroupDetail) {
        remember(target.group.departments, query) {
            target.group.departments.filter { d ->
                query.isBlank() || d.nameBn.contains(query, true) || d.nameEn.contains(query, true)
            }
        }
    } else emptyList()

    val lawItemsFiltered = if (target is CategoryDetailTarget.LawGroupDetail) {
        remember(target.group.items, query) {
            target.group.items.filter { matchesQueryHomeOrg(it, query) }
        }
    } else emptyList()

    val citizenServicesFiltered = if (target is CategoryDetailTarget.CitizenCategoryDetail) {
        remember(target.category.services, query) {
            target.category.services.filter { svc ->
                query.isBlank() ||
                    svc.nameBn.contains(query, true) ||
                    svc.nameEn.contains(query, true) ||
                    svc.departmentBn.contains(query, true) ||
                    svc.url.contains(query, true)
            }
        }
    } else emptyList()

    val curatedItemsFiltered = if (target is CategoryDetailTarget.CuratedSection) {
        remember(target.items, query) {
            target.items.filter { matchesQueryHomeOrg(it, query) }
        }
    } else emptyList()

    val headerInfo = remember(target, isBangla, uiState.fireStationDirectory) {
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
            CategoryDetailTarget.FireStationDirectory -> Triple(
                if (isBangla) "ফায়ার স্টেশন ডিরেক্টরি" else "Fire Stations Directory",
                if (isBangla) {
                    val dir = uiState.fireStationDirectory
                    val divCount = formatStatCount(dir?.totalDivisions ?: 8, true)
                    val distCount = formatStatCount(dir?.totalDistricts ?: 67, true)
                    val stCount = formatStatCount(dir?.totalStations ?: 639, true)
                    "$divCount বিভাগ • $distCount জেলা/জোন • ${stCount}টি স্টেশন ও অফিস"
                } else {
                    val dir = uiState.fireStationDirectory
                    "${dir?.totalDivisions ?: 8} Divisions • ${dir?.totalDistricts ?: 67} Districts • ${dir?.totalStations ?: 639} Stations"
                },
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
            CategoryDetailTarget.MfsServices -> Triple(
                if (isBangla) "MFS সেবা (মোবাইল ব্যাংকিং)" else "MFS Services",
                if (isBangla) "বিকাশ, নগদ, রকেট ও উপায় ডিরেক্টরি" else "bKash, Nagad, Rocket & upay Directory",
                "pink"
            )
            is CategoryDetailTarget.MfsProviderDetail -> Triple(
                if (isBangla) target.provider.nameBn else target.provider.nameEn,
                "USSD ${target.provider.ussdCode} • ${if (isBangla) "হটলাইন" else "Hotline"} ${target.provider.contacts.hotline}",
                "pink"
            )
            CategoryDetailTarget.MobileOperators -> Triple(
                if (isBangla) "মোবাইল অপারেটর ও সিম সেবা" else "Mobile Operators & SIM Services",
                if (isBangla) "গ্রামীণফোন, রবি, সার্কেল, বাংলালিংক ও টেলিটক" else "GP, Robi, Cirkle, Banglalink & Teletalk",
                "teal"
            )
            is CategoryDetailTarget.MobileOperatorDetail -> Triple(
                if (isBangla) target.operator.nameBn else target.operator.nameEn,
                "USSD ${target.operator.primaryUssd} • ${if (isBangla) "কাস্টমার কেয়ার" else "Hotline"} ${target.operator.customerCare.hotline}",
                "teal"
            )
            CategoryDetailTarget.ProfessionalInstitutes -> Triple(
                if (isBangla) "পেশাভিত্তিক শিক্ষা প্রতিষ্ঠান" else "Professional Institutes",
                if (isBangla) {
                    "${formatStatCount(uiState.professionalInstitutes.size.coerceAtLeast(173), true)}টি প্রতিষ্ঠান • EIIN ও বিস্তারিত তথ্য"
                } else {
                    "${uiState.professionalInstitutes.size.coerceAtLeast(173)} Institutes • EIIN & Details"
                },
                "teal"
            )
            is CategoryDetailTarget.ProfessionalInstituteDetail -> Triple(
                target.institute.instituteName,
                "EIIN ${target.institute.eiinNo} • ${target.institute.districtName}, ${target.institute.divisionName}",
                "teal"
            )
            CategoryDetailTarget.TechnicalInstitutes -> Triple(
                if (isBangla) "স্বতন্ত্র কারিগরি" else "Independent Technical",
                if (isBangla) {
                    "${formatStatCount(uiState.technicalInstitutes.size.coerceAtLeast(2353), true)}টি প্রতিষ্ঠান • EIIN ও বিস্তারিত তথ্য"
                } else {
                    "${uiState.technicalInstitutes.size.coerceAtLeast(2353)} Institutes • EIIN & Details"
                },
                "indigo"
            )
            is CategoryDetailTarget.TechnicalInstituteDetail -> Triple(
                target.institute.instituteName,
                "EIIN ${target.institute.eiinNo} • ${target.institute.districtName}, ${target.institute.divisionName}",
                "indigo"
            )
            CategoryDetailTarget.GovtTechnicalInstitutes -> Triple(
                if (isBangla) "সরকারি কারিগরি" else "Government Technical",
                if (isBangla) {
                    "${formatStatCount(uiState.govtTechnicalInstitutes.size.coerceAtLeast(328), true)}টি প্রতিষ্ঠান • EIIN ও বিস্তারিত তথ্য"
                } else {
                    "${uiState.govtTechnicalInstitutes.size.coerceAtLeast(328)} Institutes • EIIN & Details"
                },
                "green"
            )
            is CategoryDetailTarget.GovtTechnicalInstituteDetail -> Triple(
                target.institute.instituteName,
                "EIIN ${target.institute.eiinNo} • ${target.institute.districtName}, ${target.institute.divisionName}",
                "green"
            )
            CategoryDetailTarget.CollegeSchoolInstitutes -> Triple(
                if (isBangla) "কলেজ এবং স্কুল এন্ড কলেজ" else "Colleges & School-Colleges",
                if (isBangla) {
                    "${formatStatCount(uiState.collegeSchoolInstitutes.size.coerceAtLeast(4876), true)}টি প্রতিষ্ঠান • EIIN ও বিস্তারিত তথ্য"
                } else {
                    "${uiState.collegeSchoolInstitutes.size.coerceAtLeast(4876)} Institutes • EIIN & Details"
                },
                "blue"
            )
            is CategoryDetailTarget.CollegeSchoolInstituteDetail -> Triple(
                target.institute.instituteName,
                "EIIN ${target.institute.eiinNo} • ${target.institute.districtName}, ${target.institute.divisionName}",
                "blue"
            )
            CategoryDetailTarget.MadrasahInstitutes -> Triple(
                if (isBangla) "মাদ্রাসা" else "Madrasahs",
                if (isBangla) {
                    "${formatStatCount(uiState.madrasahInstitutes.size.coerceAtLeast(9259), true)}টি প্রতিষ্ঠান • EIIN ও বিস্তারিত তথ্য"
                } else {
                    "${uiState.madrasahInstitutes.size.coerceAtLeast(9259)} Institutes • EIIN & Details"
                },
                "amber"
            )
            is CategoryDetailTarget.MadrasahInstituteDetail -> Triple(
                target.institute.instituteName,
                "EIIN ${target.institute.eiinNo} • ${target.institute.districtName}, ${target.institute.divisionName}",
                "amber"
            )
            CategoryDetailTarget.SchoolInstitutes -> Triple(
                if (isBangla) "স্কুল" else "Schools",
                if (isBangla) {
                    "${formatStatCount(uiState.schoolInstitutes.size.coerceAtLeast(19718), true)}টি প্রতিষ্ঠান • EIIN ও বিস্তারিত তথ্য"
                } else {
                    "${uiState.schoolInstitutes.size.coerceAtLeast(19718)} Institutes • EIIN & Details"
                },
                "cyan"
            )
            is CategoryDetailTarget.SchoolInstituteDetail -> Triple(
                target.institute.instituteName,
                "EIIN ${target.institute.eiinNo} • ${target.institute.districtName}, ${target.institute.divisionName}",
                "cyan"
            )
            CategoryDetailTarget.NagorikSeba -> Triple(
                if (isBangla) "নাগরিক সেবা" else "Citizen Services",
                if (isBangla) {
                    "${formatStatCount(GovDirectoryRepository.NAGORIK_SEBA_CATALOG.size, true)}টি সরকারি ও বেসরকারি নাগরিক সেবা"
                } else {
                    "${GovDirectoryRepository.NAGORIK_SEBA_CATALOG.size} Govt & Private Citizen Services"
                },
                "teal"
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
        val isWide = maxWidth >= 600.dp

        val allCatRows = if (target == CategoryDetailTarget.AllOrgCategories) {
            remember(uiState.homeOrgCategories, query, gridCols) {
                val nagorikMatches = query.isBlank() ||
                    "নাগরিক সেবা citizen services nid birth passport certificate tax land police clearance".contains(query, ignoreCase = true) ||
                    GovDirectoryRepository.NAGORIK_SEBA_CATALOG.any { item ->
                        item.nameBn.contains(query, ignoreCase = true) ||
                            item.nameEn.contains(query, ignoreCase = true) ||
                            item.keywords.any { it.contains(query, ignoreCase = true) }
                    }
                val filtered = uiState.homeOrgCategories.filter { cat ->
                    query.isBlank() ||
                        cat.nameBn.contains(query, true) ||
                        cat.nameEn.contains(query, true) ||
                        cat.items.any {
                            it.nameBn.contains(query, true) || it.nameEn.contains(query, true)
                        }
                }
                val combinedTiles: List<HomeOrgCategory?> = buildList {
                    if (nagorikMatches) add(null)
                    addAll(filtered)
                }
                combinedTiles.chunked(gridCols)
            }
        } else emptyList()

        val nagorikMemo = if (target == CategoryDetailTarget.NagorikSeba) {
            rememberNagorikSebaDirectoryMemo(
                allItems = GovDirectoryRepository.NAGORIK_SEBA_CATALOG,
                query = query,
                selectedScope = selectedNagorikScope,
                selectedTopicId = selectedNagorikTopic,
                enableTypoTolerantSearch = uiState.enableTypoTolerantSearch,
                isWide = isWide
            )
        } else null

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
            item(key = "cat_detail_header", contentType = "cat_detail_header") {
                val headerStyle = categoryColorStyle(headerInfo.third)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = if (ext.isDark) headerStyle.chipBg else headerStyle.circleBg.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, headerStyle.iconTint.copy(alpha = 0.24f)),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("category_detail_back_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = if (isBangla) "ফিরে যান" else "Back",
                                tint = headerStyle.iconTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = headerInfo.first,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Normal,
                                fontSize = 19.sp,
                                lineHeight = 25.sp,
                                letterSpacing = (-0.2).sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = headerInfo.second,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (target is CategoryDetailTarget.SchoolInstitutes ||
                        target is CategoryDetailTarget.SchoolInstituteDetail ||
                        target is CategoryDetailTarget.NagorikSeba
                    ) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = headerStyle.chipBg,
                            border = BorderStroke(0.8.dp, headerStyle.iconTint.copy(alpha = 0.28f))
                        ) {
                            Text(
                                text = when (target) {
                                    is CategoryDetailTarget.SchoolInstitutes -> if (isBangla) "স্কুল ২০২৪" else "Schools 2024"
                                    is CategoryDetailTarget.SchoolInstituteDetail -> if (isBangla) "EIIN প্রোফাইল" else "EIIN Profile"
                                    is CategoryDetailTarget.NagorikSeba -> if (isBangla) "দৈনন্দিন সেবা" else "Citizen Hub"
                                    else -> ""
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.5.sp,
                                    letterSpacing = 0.25.sp
                                ),
                                color = headerStyle.iconTint,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Internal Search Bar (hidden on single-organization detail screen)
            if (target !is CategoryDetailTarget.ForceOrganizationDetail &&
                target !is CategoryDetailTarget.ProfessionalInstituteDetail &&
                target !is CategoryDetailTarget.TechnicalInstituteDetail &&
                target !is CategoryDetailTarget.GovtTechnicalInstituteDetail &&
                target !is CategoryDetailTarget.CollegeSchoolInstituteDetail &&
                target !is CategoryDetailTarget.MadrasahInstituteDetail &&
                target !is CategoryDetailTarget.SchoolInstituteDetail
            ) {
                item(key = "cat_detail_search", contentType = "cat_detail_search") {
                    SearchPillBar(
                        query = query,
                        onQueryChange = updateQuery,
                        placeholder = when (target) {
                            CategoryDetailTarget.PostOfficeDirectory -> if (isBangla) {
                                "পোস্ট অফিস, পোস্টকোড (যেমন 1000), উপজেলা বা জেলা খুঁজুন..."
                            } else {
                                "Search post office, postcode (e.g. 1000), upazila or district..."
                            }
                            CategoryDetailTarget.FireStationDirectory -> if (isBangla) {
                                "ফায়ার স্টেশন, জেলা, বিভাগ বা ফোন নম্বর খুঁজুন..."
                            } else {
                                "Search fire station, district, division or phone number..."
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
                            CategoryDetailTarget.MfsServices -> if (isBangla) {
                                "MFS সেবা, USSD (*247#), হটলাইন বা চার্জ খুঁজুন..."
                            } else {
                                "Search MFS, USSD (*247#), hotline or charge..."
                            }
                            is CategoryDetailTarget.MfsProviderDetail -> if (isBangla) {
                                "${target.provider.provider} সেবা লিংক খুঁজুন..."
                            } else {
                                "Search ${target.provider.provider} quick links..."
                            }
                            CategoryDetailTarget.MobileOperators -> if (isBangla) {
                                "অপারেটর, USSD কোড (*121#), হটলাইন বা ইমেইল খুঁজুন..."
                            } else {
                                "Search operator, USSD code (*121#), hotline or link..."
                            }
                            is CategoryDetailTarget.MobileOperatorDetail -> if (isBangla) {
                                "${target.operator.provider} USSD কোড বা সেবা খুঁজুন..."
                            } else {
                                "Search ${target.operator.provider} USSD or services..."
                            }
                            CategoryDetailTarget.ProfessionalInstitutes -> if (isBangla) {
                                "প্রতিষ্ঠানের নাম, EIIN, জেলা, থানা, স্তর বা ইমেইল খুঁজুন..."
                            } else {
                                "Search institute name, EIIN, district, thana, level or email..."
                            }
                            CategoryDetailTarget.TechnicalInstitutes -> if (isBangla) {
                                "স্বতন্ত্র কারিগরি প্রতিষ্ঠান, EIIN, জেলা, থানা বা স্তর খুঁজুন..."
                            } else {
                                "Search technical institute, EIIN, district, thana or level..."
                            }
                            CategoryDetailTarget.GovtTechnicalInstitutes -> if (isBangla) {
                                "সরকারি কারিগরি প্রতিষ্ঠান, EIIN, জেলা, থানা বা স্তর খুঁজুন..."
                            } else {
                                "Search government technical institute, EIIN, district, thana or level..."
                            }
                            CategoryDetailTarget.CollegeSchoolInstitutes -> if (isBangla) {
                                "কলেজ বা স্কুল এন্ড কলেজ, EIIN, জেলা, থানা বা স্তর খুঁজুন..."
                            } else {
                                "Search college or school-college, EIIN, district, thana or level..."
                            }
                            CategoryDetailTarget.MadrasahInstitutes -> if (isBangla) {
                                "মাদ্রাসার নাম, EIIN, জেলা, থানা বা স্তর খুঁজুন..."
                            } else {
                                "Search madrasah, EIIN, district, thana or level..."
                            }
                            CategoryDetailTarget.SchoolInstitutes -> if (isBangla) {
                                "স্কুলের নাম, EIIN, বিভাগ, জেলা বা থানা খুঁজুন..."
                            } else {
                                "Search school name, EIIN, division, district or thana..."
                            }
                            CategoryDetailTarget.NagorikSeba -> if (isBangla) {
                                "NID, জন্ম নিবন্ধন, পাসপোর্ট, নাগরিক সনদ, ট্যাক্স, ভূমি বা কুরিয়ার খুঁজুন..."
                            } else {
                                "Search NID, birth cert, passport, tax, land, police clearance, courier..."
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
                    if (allCatRows.isEmpty()) {
                        item(key = "all_cat_empty", contentType = "empty_category_filter") { EmptyCategoryFilterMessage(isBangla) }
                    } else {
                        items(
                            count = allCatRows.size,
                            key = { idx ->
                                val firstId = allCatRows[idx].firstOrNull()?.id ?: "nagorik_seba"
                                "all_cat_row_${idx}_$firstId"
                            },
                            contentType = { "all_cat_row" }
                        ) { idx ->
                            val row = allCatRows[idx]
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                row.forEach { cat ->
                                    if (cat == null) {
                                        CategoryGridTileCard(
                                            title = if (isBangla) "নাগরিক সেবা" else "Citizen Services",
                                            countText = formatStatCount(GovDirectoryRepository.NAGORIK_SEBA_CATALOG.size, isBangla),
                                            icon = Icons.Rounded.VerifiedUser,
                                            colorKey = "teal",
                                            onClick = { onSelectSubTarget(CategoryDetailTarget.NagorikSeba) },
                                            testTag = "detail_cat_tile_nagorik_seba",
                                            iconRes = null,
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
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
                                }
                                repeat(gridCols - row.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                is CategoryDetailTarget.OrgCategory -> {
                    if (orgCatFiltered.isEmpty()) {
                        item(key = "detail_org_empty", contentType = "empty_category_filter") { EmptyCategoryFilterMessage(isBangla) }
                    } else {
                        items(
                            items = orgCatFiltered,
                            key = { "detail_org_${it.id}" },
                            contentType = { "home_org_list_card" }
                        ) { item ->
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
                    renderCategorizedBankDirectory(
                        allBanks = uiState.govtBanks,
                        filteredBanks = govtBanksFiltered,
                        precomputedMemo = bankMemo,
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
                    if (eduBoardsFiltered.isEmpty()) {
                        item(key = "detail_eduboard_empty", contentType = "empty_category_filter") { EmptyCategoryFilterMessage(isBangla) }
                    } else {
                        items(
                            items = eduBoardsFiltered,
                            key = { "detail_eduboard_${it.id}" },
                            contentType = { "home_org_list_card" }
                        ) { board ->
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
                    if (forcesFiltered.isEmpty()) {
                        item(key = "detail_force_empty", contentType = "empty_category_filter") { EmptyCategoryFilterMessage(isBangla) }
                    } else {
                        items(
                            items = forcesFiltered,
                            key = { "detail_force_${it.id}" },
                            contentType = { "force_detail_row_card" }
                        ) { force ->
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
                    renderMedicalHospitalsDirectory(
                        allHospitals = uiState.medicalHospitals,
                        filteredHospitals = hospitalsFiltered,
                        precomputedMemo = hospitalsMemo,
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
                        precomputedMemo = thanaMemo,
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
                        precomputedMemo = postMemo,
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

                CategoryDetailTarget.FireStationDirectory -> {
                    renderFireStationDirectory(
                        fireStationDirectory = uiState.fireStationDirectory,
                        precomputedMemo = fireMemo,
                        query = query,
                        selectedDivisionKey = selectedFireDivision,
                        onSelectDivisionKey = { divKey ->
                            selectedFireDivision = divKey
                            selectedFireDistrict = "all"
                        },
                        selectedDistrictKey = selectedFireDistrict,
                        onSelectDistrictKey = { selectedFireDistrict = it },
                        expandedDistrictIds = expandedFireDistrictIds.toSet(),
                        onToggleDistrictExpanded = { id ->
                            expandedFireDistrictIds = if (id in expandedFireDistrictIds) {
                                expandedFireDistrictIds - id
                            } else {
                                expandedFireDistrictIds + id
                            }
                        },
                        onSetAllExpanded = { ids -> expandedFireDistrictIds = ids },
                        isBangla = isBangla,
                        onDialNumber = onDialNumber,
                        onCopyText = onCopyText,
                        onOpenUrl = onOpenUrl
                    )
                }

                CategoryDetailTarget.PublicUniversities -> {
                    renderPublicUniversitiesDirectory(
                        universityDirectory = uiState.publicUniversityDirectory,
                        precomputedMemo = pubUnivMemo,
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
                        precomputedMemo = privIntlUnivMemo,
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

                CategoryDetailTarget.MfsServices -> {
                    renderMfsDirectory(
                        mfsServices = uiState.mfsServices,
                        precomputedMemo = mfsMemo,
                        query = query,
                        enableTypoTolerantSearch = uiState.enableTypoTolerantSearch,
                        isBangla = isBangla,
                        pinnedSet = pinnedSet,
                        onTogglePin = onTogglePin,
                        onSelectProvider = { provider ->
                            onSelectSubTarget(CategoryDetailTarget.MfsProviderDetail(provider))
                        },
                        onDialNumber = onDialNumber,
                        onCopyText = onCopyText
                    )
                }

                is CategoryDetailTarget.MfsProviderDetail -> {
                    renderMfsProviderDetail(
                        provider = target.provider,
                        precomputedMemo = mfsDetailMemo,
                        query = query,
                        isBangla = isBangla,
                        isPinned = target.provider.serviceId in pinnedSet,
                        onTogglePin = { onTogglePin(target.provider.serviceId) },
                        onOpenUrl = onOpenUrl,
                        onDialNumber = onDialNumber,
                        onCopyText = onCopyText,
                        onSendEmail = onSendEmail
                    )
                }

                CategoryDetailTarget.MobileOperators -> {
                    renderMobileOperatorsDirectory(
                        data = uiState.mobileOperatorsData,
                        precomputedMemo = mobileOpMemo,
                        query = query,
                        enableTypoTolerantSearch = uiState.enableTypoTolerantSearch,
                        isBangla = isBangla,
                        pinnedSet = pinnedSet,
                        onTogglePin = onTogglePin,
                        onSelectOperator = { op ->
                            onSelectSubTarget(CategoryDetailTarget.MobileOperatorDetail(op))
                        },
                        onDialNumber = onDialNumber,
                        onCopyText = onCopyText
                    )
                }

                is CategoryDetailTarget.MobileOperatorDetail -> {
                    renderMobileOperatorDetail(
                        operator = target.operator,
                        commonGuidesBn = uiState.mobileOperatorsData?.commonGuidesBn.orEmpty(),
                        disclaimerBn = uiState.mobileOperatorsData?.disclaimerBn.orEmpty(),
                        precomputedMemo = mobileOpDetailMemo,
                        query = query,
                        isBangla = isBangla,
                        isPinned = target.operator.serviceId in pinnedSet,
                        onTogglePin = { onTogglePin(target.operator.serviceId) },
                        onOpenUrl = onOpenUrl,
                        onDialNumber = onDialNumber,
                        onCopyText = onCopyText,
                        onSendEmail = onSendEmail
                    )
                }

                CategoryDetailTarget.ProfessionalInstitutes -> {
                    renderProfessionalInstitutesDirectory(
                        allInstitutes = uiState.professionalInstitutes,
                        precomputedMemo = profMemo,
                        query = query,
                        selectedDivision = selectedProfDivision,
                        onSelectDivision = { div ->
                            selectedProfDivision = div
                            selectedProfDistrict = "all"
                            selectedProfThana = "all"
                        },
                        selectedDistrict = selectedProfDistrict,
                        onSelectDistrict = { dist ->
                            selectedProfDistrict = dist
                            selectedProfThana = "all"
                        },
                        selectedThana = selectedProfThana,
                        onSelectThana = { selectedProfThana = it },
                        selectedEducationLevel = selectedProfLevel,
                        onSelectEducationLevel = { selectedProfLevel = it },
                        onResetFilters = {
                            selectedProfDivision = "all"
                            selectedProfDistrict = "all"
                            selectedProfThana = "all"
                            selectedProfLevel = "all"
                        },
                        enableTypoTolerantSearch = uiState.enableTypoTolerantSearch,
                        isBangla = isBangla,
                        pinnedSet = pinnedSet,
                        onTogglePin = onTogglePin,
                        onSelectInstitute = { inst ->
                            onSelectSubTarget(CategoryDetailTarget.ProfessionalInstituteDetail(inst))
                        }
                    )
                }

                is CategoryDetailTarget.ProfessionalInstituteDetail -> {
                    renderProfessionalInstituteDetail(
                        institute = target.institute,
                        isBangla = isBangla,
                        isPinned = target.institute.id in pinnedSet,
                        onTogglePin = { onTogglePin(target.institute.id) },
                        onCopyText = onCopyText,
                        onSendEmail = onSendEmail
                    )
                }

                CategoryDetailTarget.TechnicalInstitutes -> {
                    renderTechnicalInstitutesDirectory(
                        allInstitutes = uiState.technicalInstitutes,
                        precomputedMapped = techMapped,
                        query = query,
                        selectedDivision = selectedTechDivision,
                        onSelectDivision = { div ->
                            selectedTechDivision = div
                            selectedTechDistrict = "all"
                            selectedTechThana = "all"
                        },
                        selectedDistrict = selectedTechDistrict,
                        onSelectDistrict = { dist ->
                            selectedTechDistrict = dist
                            selectedTechThana = "all"
                        },
                        selectedThana = selectedTechThana,
                        onSelectThana = { selectedTechThana = it },
                        selectedEducationLevel = selectedTechLevel,
                        onSelectEducationLevel = { selectedTechLevel = it },
                        onResetFilters = {
                            selectedTechDivision = "all"
                            selectedTechDistrict = "all"
                            selectedTechThana = "all"
                            selectedTechLevel = "all"
                        },
                        enableTypoTolerantSearch = uiState.enableTypoTolerantSearch,
                        isBangla = isBangla,
                        pinnedSet = pinnedSet,
                        onTogglePin = onTogglePin,
                        onSelectInstitute = { inst ->
                            onSelectSubTarget(CategoryDetailTarget.TechnicalInstituteDetail(inst))
                        }
                    )
                }

                is CategoryDetailTarget.TechnicalInstituteDetail -> {
                    renderTechnicalInstituteDetail(
                        institute = target.institute,
                        isBangla = isBangla,
                        isPinned = target.institute.id in pinnedSet,
                        onTogglePin = { onTogglePin(target.institute.id) },
                        onCopyText = onCopyText,
                        onSendEmail = onSendEmail
                    )
                }

                CategoryDetailTarget.GovtTechnicalInstitutes -> {
                    renderGovtTechnicalInstitutesDirectory(
                        allInstitutes = uiState.govtTechnicalInstitutes,
                        precomputedMapped = govtTechMapped,
                        query = query,
                        selectedDivision = selectedGovtTechDivision,
                        onSelectDivision = { div ->
                            selectedGovtTechDivision = div
                            selectedGovtTechDistrict = "all"
                            selectedGovtTechThana = "all"
                        },
                        selectedDistrict = selectedGovtTechDistrict,
                        onSelectDistrict = { dist ->
                            selectedGovtTechDistrict = dist
                            selectedGovtTechThana = "all"
                        },
                        selectedThana = selectedGovtTechThana,
                        onSelectThana = { selectedGovtTechThana = it },
                        selectedEducationLevel = selectedGovtTechLevel,
                        onSelectEducationLevel = { selectedGovtTechLevel = it },
                        onResetFilters = {
                            selectedGovtTechDivision = "all"
                            selectedGovtTechDistrict = "all"
                            selectedGovtTechThana = "all"
                            selectedGovtTechLevel = "all"
                        },
                        enableTypoTolerantSearch = uiState.enableTypoTolerantSearch,
                        isBangla = isBangla,
                        pinnedSet = pinnedSet,
                        onTogglePin = onTogglePin,
                        onSelectInstitute = { inst ->
                            onSelectSubTarget(CategoryDetailTarget.GovtTechnicalInstituteDetail(inst))
                        }
                    )
                }

                is CategoryDetailTarget.GovtTechnicalInstituteDetail -> {
                    renderGovtTechnicalInstituteDetail(
                        institute = target.institute,
                        isBangla = isBangla,
                        isPinned = target.institute.id in pinnedSet,
                        onTogglePin = { onTogglePin(target.institute.id) },
                        onCopyText = onCopyText,
                        onSendEmail = onSendEmail
                    )
                }

                CategoryDetailTarget.CollegeSchoolInstitutes -> {
                    renderCollegeSchoolInstitutesDirectory(
                        allInstitutes = uiState.collegeSchoolInstitutes,
                        precomputedMapped = collegeSchoolMapped,
                        query = query,
                        selectedDivision = selectedCollegeSchoolDivision,
                        onSelectDivision = { div ->
                            selectedCollegeSchoolDivision = div
                            selectedCollegeSchoolDistrict = "all"
                            selectedCollegeSchoolThana = "all"
                        },
                        selectedDistrict = selectedCollegeSchoolDistrict,
                        onSelectDistrict = { dist ->
                            selectedCollegeSchoolDistrict = dist
                            selectedCollegeSchoolThana = "all"
                        },
                        selectedThana = selectedCollegeSchoolThana,
                        onSelectThana = { selectedCollegeSchoolThana = it },
                        selectedEducationLevel = selectedCollegeSchoolLevel,
                        onSelectEducationLevel = { selectedCollegeSchoolLevel = it },
                        onResetFilters = {
                            selectedCollegeSchoolDivision = "all"
                            selectedCollegeSchoolDistrict = "all"
                            selectedCollegeSchoolThana = "all"
                            selectedCollegeSchoolLevel = "all"
                        },
                        enableTypoTolerantSearch = uiState.enableTypoTolerantSearch,
                        isBangla = isBangla,
                        pinnedSet = pinnedSet,
                        onTogglePin = onTogglePin,
                        onSelectInstitute = { inst ->
                            onSelectSubTarget(CategoryDetailTarget.CollegeSchoolInstituteDetail(inst))
                        }
                    )
                }

                is CategoryDetailTarget.CollegeSchoolInstituteDetail -> {
                    renderCollegeSchoolInstituteDetail(
                        institute = target.institute,
                        isBangla = isBangla,
                        isPinned = target.institute.id in pinnedSet,
                        onTogglePin = { onTogglePin(target.institute.id) },
                        onCopyText = onCopyText,
                        onSendEmail = onSendEmail
                    )
                }

                CategoryDetailTarget.MadrasahInstitutes -> {
                    renderMadrasahInstitutesDirectory(
                        allInstitutes = uiState.madrasahInstitutes,
                        precomputedMapped = madrasahMapped,
                        query = query,
                        selectedDivision = selectedMadrasahDivision,
                        onSelectDivision = { div ->
                            selectedMadrasahDivision = div
                            selectedMadrasahDistrict = "all"
                            selectedMadrasahThana = "all"
                        },
                        selectedDistrict = selectedMadrasahDistrict,
                        onSelectDistrict = { dist ->
                            selectedMadrasahDistrict = dist
                            selectedMadrasahThana = "all"
                        },
                        selectedThana = selectedMadrasahThana,
                        onSelectThana = { selectedMadrasahThana = it },
                        selectedEducationLevel = selectedMadrasahLevel,
                        onSelectEducationLevel = { selectedMadrasahLevel = it },
                        onResetFilters = {
                            selectedMadrasahDivision = "all"
                            selectedMadrasahDistrict = "all"
                            selectedMadrasahThana = "all"
                            selectedMadrasahLevel = "all"
                        },
                        enableTypoTolerantSearch = uiState.enableTypoTolerantSearch,
                        isBangla = isBangla,
                        pinnedSet = pinnedSet,
                        onTogglePin = onTogglePin,
                        onSelectInstitute = { inst ->
                            onSelectSubTarget(CategoryDetailTarget.MadrasahInstituteDetail(inst))
                        }
                    )
                }

                is CategoryDetailTarget.MadrasahInstituteDetail -> {
                    renderMadrasahInstituteDetail(
                        institute = target.institute,
                        isBangla = isBangla,
                        isPinned = target.institute.id in pinnedSet,
                        onTogglePin = { onTogglePin(target.institute.id) },
                        onCopyText = onCopyText,
                        onSendEmail = onSendEmail
                    )
                }

                CategoryDetailTarget.SchoolInstitutes -> {
                    val memo = schoolMemo
                    if (memo != null) {
                        renderSchoolInstitutesDirectory(
                            allInstitutes = uiState.schoolInstitutes,
                            memo = memo,
                            rawByEiin = schoolRawByEiin,
                            visibleLimit = schoolVisibleLimit,
                            onLoadMore = { schoolVisibleLimit += 80 },
                        query = query,
                        selectedDivision = selectedSchoolDivision,
                        onSelectDivision = { div ->
                            selectedSchoolDivision = div
                            selectedSchoolDistrict = "all"
                            selectedSchoolThana = "all"
                            schoolVisibleLimit = 80
                        },
                        selectedDistrict = selectedSchoolDistrict,
                        onSelectDistrict = { dist ->
                            selectedSchoolDistrict = dist
                            selectedSchoolThana = "all"
                            schoolVisibleLimit = 80
                        },
                        selectedThana = selectedSchoolThana,
                        onSelectThana = { thana ->
                            selectedSchoolThana = thana
                            schoolVisibleLimit = 80
                        },
                        selectedEducationLevel = selectedSchoolLevel,
                        onSelectEducationLevel = { lvl ->
                            selectedSchoolLevel = lvl
                            schoolVisibleLimit = 80
                        },
                        onResetFilters = {
                            selectedSchoolDivision = "all"
                            selectedSchoolDistrict = "all"
                            selectedSchoolThana = "all"
                            selectedSchoolLevel = "all"
                            schoolVisibleLimit = 80
                        },
                        enableTypoTolerantSearch = uiState.enableTypoTolerantSearch,
                        isBangla = isBangla,
                        pinnedSet = pinnedSet,
                        onTogglePin = onTogglePin,
                        onSelectInstitute = { inst ->
                            onSelectSubTarget(CategoryDetailTarget.SchoolInstituteDetail(inst))
                        }
                    )
                    }
                }

                is CategoryDetailTarget.SchoolInstituteDetail -> {
                    renderSchoolInstituteDetail(
                        institute = target.institute,
                        isBangla = isBangla,
                        isPinned = target.institute.id in pinnedSet,
                        onTogglePin = { onTogglePin(target.institute.id) },
                        onCopyText = onCopyText,
                        onSendEmail = onSendEmail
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
                    if (ministryGroupsFiltered.isNotEmpty()) {
                        item(key = "detail_mgroup_header", contentType = "section_header") {
                            Text(
                                text = if (isBangla) "মন্ত্রণালয় ও অধীনস্থ বিভাগ (${ministryGroupsFiltered.size})" else "Ministries & Departments (${ministryGroupsFiltered.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                                color = ext.brandPrimary
                            )
                        }
                        items(
                            items = ministryGroupsFiltered,
                            key = { "detail_mgroup_${it.id}" },
                            contentType = { "ministry_group_card" }
                        ) { grp ->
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
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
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
                    if (ministriesFiltered.isNotEmpty()) {
                        item(key = "detail_all_ministries_header", contentType = "section_header") {
                            Text(
                                text = if (isBangla) "সকল মন্ত্রণালয় ও বিভাগ (${ministriesFiltered.size})" else "All Ministries (${ministriesFiltered.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        items(
                            items = ministriesFiltered,
                            key = { "detail_min_${it.id}" },
                            contentType = { "home_org_list_card" }
                        ) { min ->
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
                    item(key = "detail_mgroup_parent_${target.group.id}", contentType = "home_org_list_card") {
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
                    items(
                        items = ministryDeptsFiltered,
                        key = { "detail_mdept_${it.id}" },
                        contentType = { "home_org_list_card" }
                    ) { dept ->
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
                    if (lawItemsFiltered.isEmpty()) {
                        item(key = "detail_law_empty", contentType = "empty_category_filter") { EmptyCategoryFilterMessage(isBangla) }
                    } else {
                        items(
                            items = lawItemsFiltered,
                            key = { "detail_law_${it.id}" },
                            contentType = { "home_org_list_card" }
                        ) { item ->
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
                    if (citizenServicesFiltered.isEmpty()) {
                        item(key = "detail_citsvc_empty", contentType = "empty_category_filter") { EmptyCategoryFilterMessage(isBangla) }
                    } else {
                        items(
                            items = citizenServicesFiltered,
                            key = { "detail_citsvc_${it.id}" },
                            contentType = { "citizen_detail_row_card" }
                        ) { svc ->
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
                    if (curatedItemsFiltered.isEmpty()) {
                        item(key = "detail_curated_empty", contentType = "empty_category_filter") { EmptyCategoryFilterMessage(isBangla) }
                    } else {
                        items(
                            items = curatedItemsFiltered,
                            key = { "detail_curated_${it.id}" },
                            contentType = { "home_org_list_card" }
                        ) { item ->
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

                CategoryDetailTarget.NagorikSeba -> {
                    renderNagorikSebaDirectory(
                        allItems = GovDirectoryRepository.NAGORIK_SEBA_CATALOG,
                        precomputedMemo = nagorikMemo,
                        query = query,
                        onQuickQuery = updateQuery,
                        selectedScope = selectedNagorikScope,
                        onSelectScope = { selectedNagorikScope = it },
                        selectedTopicId = selectedNagorikTopic,
                        onSelectTopicId = { selectedNagorikTopic = it },
                        onResetFilters = {
                            selectedNagorikScope = "all"
                            selectedNagorikTopic = "all"
                            updateQuery("")
                        },
                        enableTypoTolerantSearch = uiState.enableTypoTolerantSearch,
                        isBangla = isBangla,
                        isWide = isWide,
                        pinnedSet = pinnedSet,
                        onTogglePin = onTogglePin,
                        onOpenUrl = onOpenUrl,
                        onDialNumber = onDialNumber
                    )
                }
            }

            item(key = "detail_bottom_spacer", contentType = "bottom_spacer") { Spacer(modifier = Modifier.height(16.dp)) }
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
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isBangla) item.summaryBn else item.summaryEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Justify
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.domainDisplay,
                        style = MaterialTheme.typography.labelSmall,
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
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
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
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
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
                        style = MaterialTheme.typography.labelSmall,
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
