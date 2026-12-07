package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.admin.AdminWebServer
import com.example.cloud.CloudAdminRepository
import com.example.cloud.CloudAuthUser
import com.example.cloud.GoogleAuthHelper
import com.example.data.GovDirectoryRepository
import com.example.data.PreferencesRepository
import com.example.model.AdminDeleteKeys
import com.example.model.AdminOrderPatch
import com.example.model.AdminUnitPatch
import com.example.model.AppBrandingPatch
import com.example.model.AppInfo
import com.example.model.BdAdminDirectory
import com.example.model.BdDistrictAdmin
import com.example.model.BdDivisionAdmin
import com.example.model.BdUpazilaAdmin
import com.example.model.CitizenServiceCategory
import com.example.model.CitizenServiceItem
import com.example.model.CitizenTip
import com.example.model.CustomSearchSuggestion
import com.example.model.DepartmentUnit
import com.example.model.DistrictPortal
import com.example.model.DivisionGroup
import com.example.model.ForceAgencyItem
import com.example.model.GlobalAdminSearchMatch
import com.example.model.GovCategory
import com.example.model.GovDirectoryData
import com.example.model.GovWebsite
import com.example.model.HelplineFilter
import com.example.model.HelplineItem
import com.example.model.HomeDirectoryCatalog
import com.example.model.HomeOrgCategory
import com.example.model.HomeOrgItem
import com.example.model.MedicalHospitalItem
import com.example.model.MinistriesDirectoryData
import com.example.model.MinistryDepartmentGroup
import com.example.model.MinistryDirectoryItem
import com.example.model.OfficesDirectoryData
import com.example.model.PinnedServiceEntry
import com.example.model.PostOfficeDirectoryData
import com.example.model.PrivateInternationalUniversityDirectoryData
import com.example.model.PublicUniversityDirectoryData
import com.example.model.SearchSuggestion
import com.example.model.ThanaDirectoryData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class PortalSortOrder {
    DEFAULT,
    POPULAR_FIRST,
    ALPHABETICAL
}

enum class SavedFilter {
    ALL,
    PORTALS,
    DISTRICTS
}

private data class BaseDirectoryBundle(
    val directoryData: GovDirectoryData,
    val officesData: OfficesDirectoryData,
    val citizenCategories: List<CitizenServiceCategory>,
    val adminDirectory: BdAdminDirectory,
    val forcesAgencies: List<ForceAgencyItem>,
    val ministriesData: MinistriesDirectoryData,
    val homeCatalog: HomeDirectoryCatalog,
    val medicalHospitals: List<MedicalHospitalItem>,
    val helplines: List<HelplineItem>,
    val tips: List<CitizenTip>,
    val thanaDirectory: ThanaDirectoryData? = null,
    val postOfficeDirectory: PostOfficeDirectoryData? = null,
    val publicUniversityDirectory: PublicUniversityDirectoryData? = null,
    val privateInternationalUniversityDirectory: PrivateInternationalUniversityDirectoryData? = null,
    val loadedAtMillis: Long = System.currentTimeMillis()
)

private data class PrefsSummary(
    val bookmarks: Set<String>,
    val orderedPinnedIds: List<String>,
    val isBangla: Boolean,
    val isDarkMode: Boolean,
    val openInAppBrowser: Boolean,
    val showQuickHelplines: Boolean,
    val notificationsEnabled: Boolean,
    val enableLiveSuggestions: Boolean,
    val enableTypoTolerantSearch: Boolean,
    val recentSearchQueries: List<String> = emptyList(),
    val selectedBanglaFontKey: String = "",
    val selectedEnglishFontKey: String = ""
)

private data class AdminCustomizationBundle(
    val customCategories: List<GovCategory> = emptyList(),
    val customWebsites: List<GovWebsite> = emptyList(),
    val customDistricts: List<DistrictPortal> = emptyList(),
    val customHelplines: List<HelplineItem> = emptyList(),
    val customSuggestions: List<CustomSearchSuggestion> = emptyList(),
    val customCitizenServices: List<CitizenServiceItem> = emptyList(),
    val customCitizenCategories: List<CitizenServiceCategory> = emptyList(),
    val customForces: List<ForceAgencyItem> = emptyList(),
    val customMinistries: List<MinistryDirectoryItem> = emptyList(),
    val customMinistryGroups: List<MinistryDepartmentGroup> = emptyList(),
    val orderPatch: AdminOrderPatch = AdminOrderPatch(),
    val brandingPatch: AppBrandingPatch = AppBrandingPatch(),
    val adminUnitPatch: AdminUnitPatch = AdminUnitPatch(),
    val deletedKeys: Set<String> = emptySet()
)

data class GovBdUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val appInfo: AppInfo? = null,
    val brandingPatch: AppBrandingPatch = AppBrandingPatch(),
    val isBangla: Boolean = true,
    val isDarkMode: Boolean = false,
    val openInAppBrowser: Boolean = false,
    val showQuickHelplines: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val enableLiveSuggestions: Boolean = true,
    val enableTypoTolerantSearch: Boolean = true,
    val lastRefreshedMillis: Long = 0L,
    val adminUserId: String = PreferencesRepository.DEFAULT_ADMIN_USER_ID,
    val adminServerRunning: Boolean = false,
    val adminServerUrl: String = "",
    val adminLocalUrl: String = "",
    val homeSearchQuery: String = "",
    val citizenSearchQuery: String = "",
    val directorySearchQuery: String = "",
    val savedSearchQuery: String = "",
    val helplineSearchQuery: String = "",
    val selectedCategoryId: String = CATEGORY_ALL,
    val selectedCitizenCategoryId: String = CATEGORY_ALL,
    val selectedSavedFilter: SavedFilter = SavedFilter.ALL,
    val selectedHelplineFilter: HelplineFilter = HelplineFilter.ALL,
    val sortOrder: PortalSortOrder = PortalSortOrder.DEFAULT,
    val expandedDivisionIds: Set<String> = setOf("div_dhaka_division"),
    val categories: List<GovCategory> = emptyList(),
    val citizenServiceCategories: List<CitizenServiceCategory> = emptyList(),
    val allCitizenServices: List<CitizenServiceItem> = emptyList(),
    val officeDirectoryCategoriesCount: Int = 0,
    val officeDirectoryPortalsCount: Int = 0,
    val divisions: List<DivisionGroup> = emptyList(),
    val allWebsites: List<GovWebsite> = emptyList(),
    val allEditableWebsites: List<GovWebsite> = emptyList(),
    val allDistricts: List<DistrictPortal> = emptyList(),
    val forcesAgencies: List<ForceAgencyItem> = emptyList(),
    val ministriesDirectory: List<MinistryDirectoryItem> = emptyList(),
    val ministryDepartmentGroups: List<MinistryDepartmentGroup> = emptyList(),
    val homeOrgCategories: List<HomeOrgCategory> = emptyList(),
    val govtBanks: List<HomeOrgItem> = emptyList(),
    val lawJusticeGroups: List<HomeOrgCategory> = emptyList(),
    val medicalHospitals: List<MedicalHospitalItem> = emptyList(),
    val helplines: List<HelplineItem> = emptyList(),
    val customSuggestions: List<CustomSearchSuggestion> = emptyList(),
    val tips: List<CitizenTip> = emptyList(),
    val activeTipIndex: Int = 0,
    val bookmarkedIds: Set<String> = emptySet(),
    val orderedPinnedIds: List<String> = emptyList(),
    val bdAdminDirectory: BdAdminDirectory? = null,
    val thanaDirectory: ThanaDirectoryData? = null,
    val postOfficeDirectory: PostOfficeDirectoryData? = null,
    val publicUniversityDirectory: PublicUniversityDirectoryData? = null,
    val privateInternationalUniversityDirectory: PrivateInternationalUniversityDirectoryData? = null,
    val adminSearchQuery: String = "",
    val adminSelectedDivisionId: String? = null,
    val adminSelectedDistrictId: String? = null,
    val adminSelectedUpazilaId: String? = null,
    val hasAdminCustomizations: Boolean = false,
    val recentSearchQueries: List<String> = emptyList(),
    val selectedBanglaFontKey: String = "",
    val selectedEnglishFontKey: String = "",
    val cloudUser: CloudAuthUser? = null,
    val cloudSyncActive: Boolean = false,
    val cloudSyncBusy: Boolean = false,
    val cloudSyncMessage: String? = null,
    val cloudVersion: Long = 0L
) {
    val effectiveBanglaFontKey: String
        get() = selectedBanglaFontKey.ifBlank { brandingPatch.banglaFontKey ?: "noto_sans_bengali" }

    val effectiveEnglishFontKey: String
        get() = selectedEnglishFontKey.ifBlank { brandingPatch.englishFontKey ?: "plus_jakarta_sans" }

    val effectiveAppNameEn: String
        get() = brandingPatch.appNameEn?.takeIf { it.isNotBlank() } ?: (appInfo?.appName ?: "Smart Seba BD")

    val effectiveAppNameBn: String
        get() = brandingPatch.appNameBn?.takeIf { it.isNotBlank() } ?: (appInfo?.appNameBn ?: "স্মার্ট সেবা বিডি")

    val effectiveTaglineEn: String
        get() = brandingPatch.taglineEn?.takeIf { it.isNotBlank() } ?: (appInfo?.taglineEn ?: "All Govt Services at Your Fingertips")

    val effectiveTaglineBn: String
        get() = brandingPatch.taglineBn?.takeIf { it.isNotBlank() } ?: (appInfo?.taglineBn ?: "সকল সরকারি সেবা হাতের মুঠোয়")

    val selectedAdminDivision: BdDivisionAdmin?
        get() = bdAdminDirectory?.divisions?.firstOrNull { it.id == adminSelectedDivisionId }

    val selectedAdminDistrict: BdDistrictAdmin?
        get() = selectedAdminDivision?.districts?.firstOrNull { it.id == adminSelectedDistrictId }

    val selectedAdminUpazila: BdUpazilaAdmin?
        get() = selectedAdminDistrict?.upazilas?.firstOrNull { it.id == adminSelectedUpazilaId }

    val popularWebsites: List<GovWebsite>
        get() = allWebsites.filter { it.popular }

    val homeFilteredWebsites: List<GovWebsite>
        get() = if (homeSearchQuery.isBlank()) emptyList()
        else GovDirectoryRepository.rankSearchWebsites(allWebsites, homeSearchQuery, enableTypoTolerantSearch)

    val homeFilteredForces: List<ForceAgencyItem>
        get() = if (homeSearchQuery.isBlank()) emptyList()
        else forcesAgencies.filter {
            GovDirectoryRepository.matchesForceSearch(it, homeSearchQuery, enableTypoTolerantSearch)
        }

    val homeFilteredMinistries: List<MinistryDirectoryItem>
        get() = if (homeSearchQuery.isBlank()) emptyList()
        else ministriesDirectory.filter {
            GovDirectoryRepository.matchesMinistrySearch(it, homeSearchQuery)
        }

    val homeFilteredDepartmentUnits: List<DepartmentUnit>
        get() = if (homeSearchQuery.isBlank()) emptyList()
        else ministryDepartmentGroups.flatMap { it.departments }.filter {
            GovDirectoryRepository.matchesDepartmentUnitSearch(it, homeSearchQuery)
        }

    val homeFilteredDistricts: List<DistrictPortal>
        get() = if (homeSearchQuery.isBlank()) emptyList()
        else allDistricts.filter {
            GovDirectoryRepository.matchesDistrictSearch(it, homeSearchQuery, enableTypoTolerantSearch)
        }

    val homeFilteredAdminUnits: List<GlobalAdminSearchMatch>
        get() = if (homeSearchQuery.isBlank()) emptyList()
        else GovDirectoryRepository.searchGlobalAdminUnits(bdAdminDirectory, homeSearchQuery, limit = 36)

    val homeFilteredCitizenServices: List<CitizenServiceItem>
        get() = if (homeSearchQuery.isBlank()) emptyList()
        else allCitizenServices.filter {
            GovDirectoryRepository.matchesCitizenServiceSearch(it, homeSearchQuery, enableTypoTolerantSearch)
        }

    val filteredCitizenCategories: List<CitizenServiceCategory>
        get() {
            val baseCats = when (selectedCitizenCategoryId) {
                CATEGORY_ALL -> citizenServiceCategories
                CATEGORY_CITIZEN_URGENT -> citizenServiceCategories.filter { it.urgent }
                else -> citizenServiceCategories.filter { it.id == selectedCitizenCategoryId }
            }
            if (citizenSearchQuery.isBlank()) return baseCats
            return baseCats.mapNotNull { cat ->
                val catMatches = cat.categoryBn.contains(citizenSearchQuery, ignoreCase = true) ||
                    cat.categoryEn.contains(citizenSearchQuery, ignoreCase = true)
                val matchingServices = if (catMatches) cat.services
                else cat.services.filter {
                    GovDirectoryRepository.matchesCitizenServiceSearch(it, citizenSearchQuery, enableTypoTolerantSearch)
                }
                if (matchingServices.isNotEmpty()) cat.copy(services = matchingServices) else null
            }
        }

    val homeFilteredHelplines: List<HelplineItem>
        get() = if (homeSearchQuery.isBlank()) emptyList()
        else helplines.filter { GovDirectoryRepository.matchesHelplineSearch(it, homeSearchQuery) }

    val allHomeOrgItems: List<HomeOrgItem>
        get() = (homeOrgCategories.flatMap { it.items } + govtBanks + lawJusticeGroups.flatMap { it.items })
            .distinctBy { it.id }

    val educationBoards: List<HomeOrgItem>
        get() = homeOrgCategories.firstOrNull { it.id == "org_education_board" }?.items.orEmpty()

    val homeFilteredOrgItems: List<HomeOrgItem>
        get() = if (homeSearchQuery.isBlank()) emptyList()
        else GovDirectoryRepository.rankSearchHomeOrgItems(allHomeOrgItems, homeSearchQuery, enableTypoTolerantSearch)

    val homeFilteredHospitals: List<MedicalHospitalItem>
        get() = if (homeSearchQuery.isBlank()) emptyList()
        else medicalHospitals.filter {
            GovDirectoryRepository.matchesHospitalSearch(it, homeSearchQuery, enableTypoTolerantSearch)
        }

    val pinnedIdsSet: Set<String>
        get() = orderedPinnedIds.toSet()

    val pinnedServiceEntries: List<PinnedServiceEntry>
        get() {
            if (orderedPinnedIds.isEmpty()) return emptyList()
            val orgMap = allHomeOrgItems.associateBy { it.id }
            val hospMap = medicalHospitals.associateBy { it.id }
            val pubUnivMap = publicUniversityDirectory?.categories
                ?.flatMap { it.items }
                ?.associateBy { it.id }
                .orEmpty()
            val privIntlUnivMap = privateInternationalUniversityDirectory?.categories
                ?.flatMap { it.items }
                ?.associateBy { it.id }
                .orEmpty()
            val siteMap = allEditableWebsites.associateBy { it.id }
            val citMap = allCitizenServices.associateBy { it.id }
            val forceMap = forcesAgencies.associateBy { "force_${it.id}" }
            val minMap = ministriesDirectory.associateBy { it.id }
            val mgroupMap = ministryDepartmentGroups.associateBy { it.id }
            val deptMap = ministryDepartmentGroups.flatMap { it.departments }.associateBy { it.id }
            val distMap = allDistricts.associateBy { it.id }
            val admDivMap = bdAdminDirectory?.divisions?.associateBy { "adm_div_${it.id}" }.orEmpty()
            val admDistMap = bdAdminDirectory?.divisions
                ?.flatMap { div -> div.districts.map { d -> "adm_dist_${d.id}" to (div to d) } }
                ?.toMap().orEmpty()
            val admUpzMap = bdAdminDirectory?.divisions
                ?.flatMap { div ->
                    div.districts.flatMap { d ->
                        d.upazilas.map { upz -> upz.id to Triple(div, d, upz) }
                    }
                }?.toMap().orEmpty()

            return orderedPinnedIds.mapNotNull { id ->
                orgMap[id]?.let {
                    PinnedServiceEntry(
                        id = it.id,
                        titleBn = it.nameBn,
                        titleEn = it.nameEn,
                        subtitleBn = it.descBn.ifBlank { it.domainDisplay },
                        subtitleEn = it.descEn.ifBlank { it.domainDisplay },
                        url = it.url,
                        logoUrl = it.logoUrl,
                        iconKey = "verified",
                        colorKey = "blue",
                        categoryId = it.categoryId
                    )
                } ?: siteMap[id]?.let {
                    PinnedServiceEntry(
                        id = it.id,
                        titleBn = it.titleBn,
                        titleEn = it.titleEn,
                        subtitleBn = it.descriptionBn.ifBlank { it.domainDisplay },
                        subtitleEn = it.description.ifBlank { it.domainDisplay },
                        url = it.url,
                        iconKey = "public",
                        colorKey = "blue",
                        categoryId = it.categoryId
                    )
                } ?: citMap[id]?.let {
                    PinnedServiceEntry(
                        id = it.id,
                        titleBn = it.nameBn,
                        titleEn = it.nameEn,
                        subtitleBn = it.categoryBn,
                        subtitleEn = it.categoryEn,
                        url = it.url,
                        iconKey = "citizen",
                        colorKey = "green",
                        categoryId = it.categoryId
                    )
                } ?: forceMap[id]?.let {
                    PinnedServiceEntry(
                        id = "force_${it.id}",
                        titleBn = it.nameBn,
                        titleEn = it.nameEn,
                        subtitleBn = it.categoryBn,
                        subtitleEn = it.categoryEn,
                        url = it.website,
                        logoUrl = it.logoUrl,
                        iconKey = "shield",
                        colorKey = "indigo"
                    )
                } ?: minMap[id]?.let {
                    PinnedServiceEntry(
                        id = it.id,
                        titleBn = it.nameBn,
                        titleEn = it.nameEn,
                        subtitleBn = it.domainDisplay,
                        subtitleEn = it.domainDisplay,
                        url = it.url,
                        iconKey = "account_balance",
                        colorKey = "amber"
                    )
                } ?: mgroupMap[id]?.let {
                    PinnedServiceEntry(
                        id = it.id,
                        titleBn = it.ministryBn,
                        titleEn = it.ministryEn,
                        subtitleBn = it.domainDisplay,
                        subtitleEn = it.domainDisplay,
                        url = it.url,
                        iconKey = "account_balance",
                        colorKey = "amber"
                    )
                } ?: deptMap[id]?.let {
                    PinnedServiceEntry(
                        id = it.id,
                        titleBn = it.nameBn,
                        titleEn = it.nameEn,
                        subtitleBn = it.parentMinistryBn,
                        subtitleEn = it.parentMinistryEn,
                        url = it.url,
                        iconKey = "account_balance",
                        colorKey = "blue"
                    )
                } ?: distMap[id]?.let {
                    PinnedServiceEntry(
                        id = it.id,
                        titleBn = "${it.nameBn} জেলা পোর্টাল",
                        titleEn = "${it.nameEn} District Portal",
                        subtitleBn = it.divisionBn,
                        subtitleEn = it.divisionEn,
                        url = it.url,
                        iconKey = "location",
                        colorKey = "teal"
                    )
                } ?: admUpzMap[id]?.let { (div, d, upz) ->
                    PinnedServiceEntry(
                        id = upz.id,
                        titleBn = "${upz.nameBn} উপজেলা",
                        titleEn = "${upz.nameEn} Upazila",
                        subtitleBn = "${d.nameBn} জেলা • ${div.nameBn} বিভাগ",
                        subtitleEn = "${d.nameEn} District • ${div.nameEn} Division",
                        url = upz.url,
                        iconKey = "location",
                        colorKey = "teal"
                    )
                } ?: admDistMap[id]?.let { (div, d) ->
                    PinnedServiceEntry(
                        id = "adm_dist_${d.id}",
                        titleBn = "${d.nameBn} জেলা",
                        titleEn = "${d.nameEn} District",
                        subtitleBn = "${div.nameBn} বিভাগ",
                        subtitleEn = "${div.nameEn} Division",
                        url = d.upazilas.firstOrNull { it.url.isNotBlank() }?.url ?: "https://bangladesh.gov.bd",
                        iconKey = "location",
                        colorKey = "teal"
                    )
                } ?: admDivMap[id]?.let { div ->
                    PinnedServiceEntry(
                        id = "adm_div_${div.id}",
                        titleBn = "${div.nameBn} বিভাগ",
                        titleEn = "${div.nameEn} Division",
                        subtitleBn = "${div.districtCount}টি জেলা • বাংলাদেশ",
                        subtitleEn = "${div.districtCount} Districts • Bangladesh",
                        url = div.districts.flatMap { it.upazilas }.firstOrNull { it.url.isNotBlank() }?.url
                            ?: "https://bangladesh.gov.bd",
                        iconKey = "location",
                        colorKey = "teal"
                    )
                } ?: hospMap[id]?.let { hosp ->
                    PinnedServiceEntry(
                        id = hosp.id,
                        titleBn = hosp.nameBn,
                        titleEn = hosp.nameEn,
                        subtitleBn = hosp.areaBn.ifBlank { hosp.domainDisplay },
                        subtitleEn = hosp.areaEn.ifBlank { hosp.domainDisplay },
                        url = hosp.websiteUrl,
                        logoUrl = hosp.logoUrl,
                        iconKey = "health",
                        colorKey = "pink"
                    )
                } ?: pubUnivMap[id]?.let { univ ->
                    PinnedServiceEntry(
                        id = univ.id,
                        titleBn = univ.nameBn,
                        titleEn = univ.nameEn,
                        subtitleBn = "${univ.shortName} • ${univ.location}",
                        subtitleEn = "${univ.shortName} • ${univ.location}",
                        url = univ.website,
                        iconKey = "school",
                        colorKey = "green"
                    )
                } ?: privIntlUnivMap[id]?.let { univ ->
                    PinnedServiceEntry(
                        id = univ.id,
                        titleBn = univ.nameBn.ifBlank { univ.nameEn },
                        titleEn = univ.nameEn,
                        subtitleBn = univ.categoryBn,
                        subtitleEn = univ.categoryEn,
                        url = univ.website,
                        logoUrl = univ.logoUrl,
                        iconKey = "school",
                        colorKey = "indigo"
                    )
                }
            }
        }

    val homeSearchSuggestions: List<SearchSuggestion>
        get() = if (!enableLiveSuggestions) emptyList() else GovDirectoryRepository.buildSearchSuggestions(
            rawQuery = homeSearchQuery,
            websites = allWebsites,
            districts = allDistricts,
            helplines = helplines,
            adminDirectory = bdAdminDirectory,
            customSuggestions = customSuggestions,
            forcesAgencies = forcesAgencies,
            ministries = ministriesDirectory,
            departmentGroups = ministryDepartmentGroups,
            citizenServices = allCitizenServices,
            homeOrgItems = allHomeOrgItems,
            isBangla = isBangla,
            enableTypoTolerance = enableTypoTolerantSearch,
            limit = 8
        )

    val directorySearchSuggestions: List<SearchSuggestion>
        get() = if (!enableLiveSuggestions) emptyList() else GovDirectoryRepository.buildSearchSuggestions(
            rawQuery = directorySearchQuery,
            websites = allWebsites,
            districts = allDistricts,
            helplines = emptyList(),
            adminDirectory = null,
            customSuggestions = customSuggestions,
            forcesAgencies = forcesAgencies,
            ministries = ministriesDirectory,
            departmentGroups = ministryDepartmentGroups,
            citizenServices = allCitizenServices,
            isBangla = isBangla,
            enableTypoTolerance = enableTypoTolerantSearch,
            limit = 6
        )

    val directoryFilteredDepartmentGroups: List<MinistryDepartmentGroup>
        get() {
            val showMinistries = selectedCategoryId == CATEGORY_ALL ||
                selectedCategoryId == CATEGORY_MINISTRIES_DIVISIONS ||
                directorySearchQuery.isNotBlank()
            if (!showMinistries) return emptyList()
            if (directorySearchQuery.isBlank()) return ministryDepartmentGroups
            return ministryDepartmentGroups.mapNotNull { group ->
                val parentMatches = group.ministryBn.contains(directorySearchQuery, ignoreCase = true) ||
                    group.ministryEn.contains(directorySearchQuery, ignoreCase = true) ||
                    group.url.contains(directorySearchQuery, ignoreCase = true)
                val matchingDepts = if (parentMatches) group.departments
                else group.departments.filter {
                    GovDirectoryRepository.matchesDepartmentUnitSearch(it, directorySearchQuery)
                }
                if (parentMatches || matchingDepts.isNotEmpty()) {
                    group.copy(departments = matchingDepts)
                } else null
            }
        }

    val directoryFilteredMinistries: List<MinistryDirectoryItem>
        get() {
            val showMinistries = selectedCategoryId == CATEGORY_ALL ||
                selectedCategoryId == CATEGORY_MINISTRIES_DIVISIONS ||
                directorySearchQuery.isNotBlank()
            if (!showMinistries) return emptyList()
            val base = if (directorySearchQuery.isBlank()) ministriesDirectory
            else ministriesDirectory.filter {
                GovDirectoryRepository.matchesMinistrySearch(it, directorySearchQuery)
            }
            return when (sortOrder) {
                PortalSortOrder.ALPHABETICAL -> base.sortedBy { if (isBangla) it.nameBn else it.nameEn }
                else -> base
            }
        }

    val directoryFilteredWebsites: List<GovWebsite>
        get() {
            if (selectedCategoryId == CATEGORY_DIVISIONS || selectedCategoryId == CATEGORY_MINISTRIES_DIVISIONS) {
                return emptyList()
            }
            val base = when (selectedCategoryId) {
                CATEGORY_ALL -> allWebsites
                CATEGORY_OFFICES_ONLY -> categories.filter { it.isOfficeDirectory }.flatMap { it.websites }
                else -> categories.firstOrNull { it.id == selectedCategoryId }?.websites
                    ?: allWebsites.filter { it.categoryId == selectedCategoryId }
            }
            val searched = if (directorySearchQuery.isBlank()) base
            else GovDirectoryRepository.rankSearchWebsites(base, directorySearchQuery, enableTypoTolerantSearch)

            return when (sortOrder) {
                PortalSortOrder.DEFAULT -> searched
                PortalSortOrder.POPULAR_FIRST -> searched.sortedByDescending { it.popular }
                PortalSortOrder.ALPHABETICAL -> searched.sortedBy {
                    if (isBangla) it.titleBn else it.titleEn
                }
            }
        }

    val directoryFilteredDivisions: List<DivisionGroup>
        get() {
            val showDivisions = selectedCategoryId == CATEGORY_DIVISIONS ||
                (selectedCategoryId == CATEGORY_ALL && directorySearchQuery.isNotBlank())
            if (!showDivisions) return emptyList()
            if (directorySearchQuery.isBlank()) return divisions
            return divisions.mapNotNull { div ->
                val divMatches = div.divisionEn.contains(directorySearchQuery, ignoreCase = true) ||
                    div.divisionBn.contains(directorySearchQuery, ignoreCase = true)
                val matchingDistricts = if (divMatches) div.districts
                else div.districts.filter {
                    GovDirectoryRepository.matchesDistrictSearch(it, directorySearchQuery, enableTypoTolerantSearch)
                }
                if (divMatches || matchingDistricts.isNotEmpty()) {
                    div.copy(districts = matchingDistricts)
                } else null
            }
        }

    val savedWebsites: List<GovWebsite>
        get() {
            val saved = allEditableWebsites.filter { it.id in bookmarkedIds }
                .distinctBy { GovDirectoryRepository.normalizeUrlKey(it.url) }
            if (savedSearchQuery.isBlank()) return saved
            return saved.filter {
                GovDirectoryRepository.matchesSearch(it, savedSearchQuery, enableTypoTolerantSearch)
            }
        }

    val savedDistricts: List<DistrictPortal>
        get() {
            val saved = allDistricts.filter { it.id in bookmarkedIds }
            if (savedSearchQuery.isBlank()) return saved
            return saved.filter {
                GovDirectoryRepository.matchesDistrictSearch(it, savedSearchQuery, enableTypoTolerantSearch)
            }
        }

    val totalSavedCount: Int
        get() = allEditableWebsites
            .filter { it.id in bookmarkedIds }
            .distinctBy { GovDirectoryRepository.normalizeUrlKey(it.url) }
            .size + allDistricts.count { it.id in bookmarkedIds }

    val totalPinnedAndSavedCount: Int
        get() = pinnedServiceEntries.size + totalSavedCount

    val filteredHelplines: List<HelplineItem>
        get() = helplines.filter { item ->
            val groupMatch = selectedHelplineFilter == HelplineFilter.ALL ||
                item.filterGroup == selectedHelplineFilter
            val queryMatch = GovDirectoryRepository.matchesHelplineSearch(item, helplineSearchQuery)
            groupMatch && queryMatch
        }

    companion object {
        const val CATEGORY_ALL = "all"
        const val CATEGORY_CITIZEN_URGENT = "urgent_only"
        const val CATEGORY_MINISTRIES_DIVISIONS = "ministries_divisions"
        const val CATEGORY_OFFICES_ONLY = "offices_99"
        const val CATEGORY_DIVISIONS = "divisions_districts"
    }
}

class GovBdViewModel(application: Application) : AndroidViewModel(application) {

    private val directoryRepository = GovDirectoryRepository(application)
    private val preferencesRepository = PreferencesRepository(application)
    private val cloudAdminRepo = CloudAdminRepository(application)

    private val baseDataFlow = MutableStateFlow<BaseDirectoryBundle?>(null)
    private val _uiState = MutableStateFlow(GovBdUiState())
    val uiState: StateFlow<GovBdUiState> = _uiState.asStateFlow()
    private var homeSearchSaveJob: Job? = null
    private var directorySearchSaveJob: Job? = null

    private val adminWebServer = AdminWebServer(
        context = application,
        preferencesRepository = preferencesRepository,
        stateProvider = { _uiState.value },
        onStateMutated = {
            if (_uiState.value.cloudUser?.isAdmin == true) {
                viewModelScope.launch {
                    pushLocalAdminToCloudInternal(silent = true)
                }
            }
        }
    )

    init {
        loadData()
        observeState()
        observeCloudLayer()
        startAdminServer()
    }

    override fun onCleared() {
        adminWebServer.stop()
        super.onCleared()
    }

    fun startAdminServer() {
        val started = adminWebServer.start(8080)
        val (lanUrl, localUrl) = adminWebServer.getLocalUrls()
        _uiState.update {
            it.copy(
                adminServerRunning = started || adminWebServer.isRunning,
                adminServerUrl = if (started || adminWebServer.isRunning) lanUrl else "",
                adminLocalUrl = if (started || adminWebServer.isRunning) localUrl else ""
            )
        }
    }

    fun stopAdminServer() {
        adminWebServer.stop()
        _uiState.update {
            it.copy(
                adminServerRunning = false,
                adminServerUrl = "",
                adminLocalUrl = ""
            )
        }
    }

    fun toggleAdminServer(enabled: Boolean) {
        if (enabled) startAdminServer() else stopAdminServer()
    }

    private fun loadData() {
        viewModelScope.launch {
            runCatching {
                val data = directoryRepository.loadDirectoryData()
                val officesData = directoryRepository.loadOfficesDirectory()
                val citizenCategories = directoryRepository.loadCitizenServices()
                val adminDirectory = directoryRepository.loadBdAdminDirectory()
                val forcesAgencies = directoryRepository.loadForcesAgencies()
                val ministriesData = directoryRepository.loadMinistriesDirectory()
                val homeCatalog = directoryRepository.loadHomeDirectoryCatalog()
                val medicalHospitals = directoryRepository.loadMedicalHospitals()
                val thanaDirectory = directoryRepository.loadThanaDirectory()
                val postOfficeDirectory = directoryRepository.loadPostOfficeDirectory()
                val publicUniversityDirectory = directoryRepository.loadPublicUniversityDirectory()
                val privateInternationalUniversityDirectory =
                    directoryRepository.loadPrivateInternationalUniversityDirectory()
                val helplines = directoryRepository.getHelplines()
                val tips = directoryRepository.getCitizenTips()
                baseDataFlow.value = BaseDirectoryBundle(
                    directoryData = data,
                    officesData = officesData,
                    citizenCategories = citizenCategories,
                    adminDirectory = adminDirectory,
                    forcesAgencies = forcesAgencies,
                    ministriesData = ministriesData,
                    homeCatalog = homeCatalog,
                    medicalHospitals = medicalHospitals,
                    helplines = helplines,
                    tips = tips,
                    thanaDirectory = thanaDirectory,
                    postOfficeDirectory = postOfficeDirectory,
                    publicUniversityDirectory = publicUniversityDirectory,
                    privateInternationalUniversityDirectory = privateInternationalUniversityDirectory,
                    loadedAtMillis = System.currentTimeMillis()
                )
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.localizedMessage ?: "Failed to load directory."
                    )
                }
            }
        }
    }

    fun refreshDirectoryData() {
        loadData()
    }

    private fun observeState() {
        val prefsSummaryFlow = combine(
            preferencesRepository.bookmarkedIdsFlow,
            preferencesRepository.orderedPinnedIdsFlow,
            preferencesRepository.isBanglaFlow,
            preferencesRepository.isDarkModeFlow,
            preferencesRepository.openInAppBrowserFlow,
            preferencesRepository.showQuickHelplinesFlow,
            preferencesRepository.notificationsEnabledFlow,
            preferencesRepository.enableLiveSuggestionsFlow,
            preferencesRepository.enableTypoTolerantSearchFlow,
            preferencesRepository.recentSearchQueriesFlow,
            preferencesRepository.selectedBanglaFontFlow,
            preferencesRepository.selectedEnglishFontFlow
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            PrefsSummary(
                bookmarks = values[0] as Set<String>,
                orderedPinnedIds = values[1] as List<String>,
                isBangla = values[2] as Boolean,
                isDarkMode = values[3] as Boolean,
                openInAppBrowser = values[4] as Boolean,
                showQuickHelplines = values[5] as Boolean,
                notificationsEnabled = values[6] as Boolean,
                enableLiveSuggestions = values[7] as Boolean,
                enableTypoTolerantSearch = values[8] as Boolean,
                recentSearchQueries = values[9] as List<String>,
                selectedBanglaFontKey = values[10] as String,
                selectedEnglishFontKey = values[11] as String
            )
        }

        val adminPrimaryFlow = combine(
            preferencesRepository.customCategoriesFlow,
            preferencesRepository.customWebsitesFlow,
            preferencesRepository.customDistrictsFlow,
            preferencesRepository.customHelplinesFlow,
            preferencesRepository.customSuggestionsFlow,
            preferencesRepository.appBrandingPatchFlow,
            preferencesRepository.adminUnitPatchFlow,
            preferencesRepository.deletedEntityKeysFlow
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            AdminCustomizationBundle(
                customCategories = values[0] as List<GovCategory>,
                customWebsites = values[1] as List<GovWebsite>,
                customDistricts = values[2] as List<DistrictPortal>,
                customHelplines = values[3] as List<HelplineItem>,
                customSuggestions = values[4] as List<CustomSearchSuggestion>,
                brandingPatch = values[5] as AppBrandingPatch,
                adminUnitPatch = values[6] as AdminUnitPatch,
                deletedKeys = values[7] as Set<String>
            )
        }

        val adminExtendedFlow = combine(
            preferencesRepository.customCitizenServicesFlow,
            preferencesRepository.customCitizenCategoriesFlow,
            preferencesRepository.customForcesFlow,
            preferencesRepository.customMinistriesFlow,
            preferencesRepository.customMinistryGroupsFlow,
            preferencesRepository.adminOrderPatchFlow
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            AdminCustomizationBundle(
                customCitizenServices = values[0] as List<CitizenServiceItem>,
                customCitizenCategories = values[1] as List<CitizenServiceCategory>,
                customForces = values[2] as List<ForceAgencyItem>,
                customMinistries = values[3] as List<MinistryDirectoryItem>,
                customMinistryGroups = values[4] as List<MinistryDepartmentGroup>,
                orderPatch = values[5] as AdminOrderPatch
            )
        }

        val adminBundleFlow = combine(adminPrimaryFlow, adminExtendedFlow) { primary, ext ->
            primary.copy(
                customCitizenServices = ext.customCitizenServices,
                customCitizenCategories = ext.customCitizenCategories,
                customForces = ext.customForces,
                customMinistries = ext.customMinistries,
                customMinistryGroups = ext.customMinistryGroups,
                orderPatch = ext.orderPatch
            )
        }

        viewModelScope.launch {
            combine(
                baseDataFlow,
                prefsSummaryFlow,
                preferencesRepository.adminUserIdFlow,
                adminBundleFlow
            ) { base, prefs, adminUserId, custom ->
                if (base == null) {
                    _uiState.value.copy(
                        isBangla = prefs.isBangla,
                        isDarkMode = prefs.isDarkMode,
                        openInAppBrowser = prefs.openInAppBrowser,
                        showQuickHelplines = prefs.showQuickHelplines,
                        notificationsEnabled = prefs.notificationsEnabled,
                        enableLiveSuggestions = prefs.enableLiveSuggestions,
                        enableTypoTolerantSearch = prefs.enableTypoTolerantSearch,
                        adminUserId = adminUserId,
                        bookmarkedIds = prefs.bookmarks,
                        orderedPinnedIds = prefs.orderedPinnedIds,
                        recentSearchQueries = prefs.recentSearchQueries,
                        selectedBanglaFontKey = prefs.selectedBanglaFontKey,
                        selectedEnglishFontKey = prefs.selectedEnglishFontKey
                    )
                } else {
                    mergeBundleIntoState(
                        current = _uiState.value,
                        base = base,
                        custom = custom,
                        prefs = prefs,
                        adminUserId = adminUserId
                    )
                }
            }.collect { merged ->
                _uiState.value = merged
            }
        }
    }

    private fun observeCloudLayer() {
        viewModelScope.launch {
            runCatching {
                GoogleAuthHelper.attemptAutoSignIn(getApplication())
            }
        }

        viewModelScope.launch {
            runCatching {
                GoogleAuthHelper.authStateFlow(getApplication()).collect { authUser ->
                    if (authUser == null) {
                        _uiState.update { it.copy(cloudUser = null) }
                    } else {
                        val hasAdminRole = cloudAdminRepo.hasAdminRoleRecord(authUser.uid)
                        _uiState.update {
                            it.copy(cloudUser = authUser.copy(isAdmin = authUser.isAdmin || hasAdminRole))
                        }
                    }
                }
            }
        }

        if (!cloudAdminRepo.isAvailable()) return

        viewModelScope.launch {
            runCatching {
                combine(
                    cloudAdminRepo.observeLivePortalConfig(),
                    cloudAdminRepo.observeLivePortalEntries()
                ) { cfg, entries -> cfg to entries }.collect { (cfg, entries) ->
                    if (cfg != null || entries.isNotEmpty()) {
                        preferencesRepository.applyCloudAdminSnapshot(cfg, entries)
                        _uiState.update {
                            it.copy(
                                cloudSyncActive = true,
                                cloudVersion = cfg?.version ?: it.cloudVersion
                            )
                        }
                    } else {
                        _uiState.update { it.copy(cloudSyncActive = true) }
                    }
                }
            }
        }
    }

    private fun mergeBundleIntoState(
        current: GovBdUiState,
        base: BaseDirectoryBundle,
        custom: AdminCustomizationBundle,
        prefs: PrefsSummary,
        adminUserId: String
    ): GovBdUiState {
        val deleted = custom.deletedKeys
        val branding = custom.brandingPatch

        val effectiveAppInfo = base.directoryData.appInfo.copy(
            appName = branding.appNameEn ?: base.directoryData.appInfo.appName,
            appNameBn = branding.appNameBn ?: base.directoryData.appInfo.appNameBn,
            taglineEn = branding.taglineEn ?: base.directoryData.appInfo.taglineEn,
            taglineBn = branding.taglineBn ?: base.directoryData.appInfo.taglineBn,
            disclaimerEn = branding.disclaimerEn ?: base.directoryData.appInfo.disclaimerEn,
            disclaimerBn = branding.disclaimerBn ?: base.directoryData.appInfo.disclaimerBn,
            primarySource = branding.primarySourceUrl ?: base.directoryData.appInfo.primarySource,
            sourceDataDescBn = branding.sourceDataDescBn ?: base.directoryData.appInfo.sourceDataDescBn,
            sourceDataDescEn = branding.sourceDataDescEn ?: base.directoryData.appInfo.sourceDataDescEn,
            sourceDataRefBn = branding.sourceDataRefBn ?: base.directoryData.appInfo.sourceDataRefBn,
            sourceDataRefEn = branding.sourceDataRefEn ?: base.directoryData.appInfo.sourceDataRefEn
        )

        // Merge Categories: custom overrides base on matching ID; preserve both citizen service categories + 8 official office categories
        val customCatById = custom.customCategories.associateBy { it.id }
        val baseCatsMerged = (base.directoryData.categories + base.officesData.categories).map { baseCat ->
            customCatById[baseCat.id]?.copy(isOfficeDirectory = baseCat.isOfficeDirectory) ?: baseCat
        }
        val baseCatIds = baseCatsMerged.map { it.id }.toSet()
        val newlyAddedCats = custom.customCategories.filter { it.id !in baseCatIds }
        val mergedCategoriesRaw = (baseCatsMerged + newlyAddedCats)
            .filter { AdminDeleteKeys.category(it.id) !in deleted }
        val activeCatIds = mergedCategoriesRaw.map { it.id }.toSet()

        // Merge Websites: custom overrides base on matching ID
        val customSiteById = custom.customWebsites.associateBy { it.id }
        val baseSitesCombined = (base.directoryData.allWebsites + base.officesData.allOffices).map { baseSite ->
            customSiteById[baseSite.id] ?: baseSite
        }
        val baseSiteIds = baseSitesCombined.map { it.id }.toSet()
        val newlyAddedSites = custom.customWebsites.filter { it.id !in baseSiteIds }

        val allEditableWebsites = (baseSitesCombined + newlyAddedSites)
            .distinctBy { it.id }
            .filter { site ->
                AdminDeleteKeys.website(site.id) !in deleted &&
                    site.categoryId in activeCatIds
            }

        val websitesByCat = allEditableWebsites.groupBy { it.categoryId }
        val mergedCategories = mergedCategoriesRaw.map { cat ->
            cat.copy(websites = websitesByCat[cat.id].orEmpty())
        }

        // Deduplicate by normalized URL for global search / "All Services" listing (prioritizing base/custom rich portals first)
        val mergedSearchableWebsites = allEditableWebsites.distinctBy {
            GovDirectoryRepository.normalizeUrlKey(it.url)
        }

        // Merge District Portals (custom overrides by ID)
        val customDistById = custom.customDistricts.associateBy { it.id }
        val customDistAddedByDiv = custom.customDistricts
            .filter { dist -> base.directoryData.allDistricts.none { it.id == dist.id } }
            .groupBy { it.divisionId }

        val mergedDivisions = base.directoryData.divisions.map { div ->
            val updatedBaseDistricts = div.districts.map { customDistById[it.id] ?: it }
            val combinedDistricts = (updatedBaseDistricts + customDistAddedByDiv[div.id].orEmpty())
                .distinctBy { it.id }
                .filter { AdminDeleteKeys.districtPortal(it.id) !in deleted }
            div.copy(districts = combinedDistricts)
        }
        val mergedAllDistricts = mergedDivisions.flatMap { it.districts }

        // Merge Helplines (custom overrides by number)
        val customHelpByNumber = custom.customHelplines.associateBy { it.number }
        val updatedBaseHelplines = base.helplines.map { customHelpByNumber[it.number] ?: it }
        val baseHelpNums = base.helplines.map { it.number }.toSet()
        val newHelplines = custom.customHelplines.filter { it.number !in baseHelpNums }
        val mergedHelplines = (updatedBaseHelplines + newHelplines)
            .distinctBy { it.number }
            .filter { AdminDeleteKeys.helpline(it.number) !in deleted }

        val mergedSuggestions = custom.customSuggestions
            .filter { AdminDeleteKeys.suggestion(it.id) !in deleted }

        // Merge Citizen Service Categories & Services
        val orderPatch = custom.orderPatch
        val customCitCatById = custom.customCitizenCategories.associateBy { it.id }
        val baseCitCatsMerged = base.citizenCategories.map { cat ->
            customCitCatById[cat.id]?.copy(services = cat.services) ?: cat
        }
        val baseCitCatIds = baseCitCatsMerged.map { it.id }.toSet()
        val newCitCats = custom.customCitizenCategories.filter { it.id !in baseCitCatIds }
        val allCitCatsRaw = (baseCitCatsMerged + newCitCats)
            .filter { AdminDeleteKeys.citizenCategory(it.id) !in deleted }
        val orderedCitCats = applyStringOrder(allCitCatsRaw, orderPatch.citizenCategoryOrder) { it.id }

        val customCitSvcById = custom.customCitizenServices.associateBy { it.id }
        val baseCitServices = base.citizenCategories.flatMap { it.services }.map { svc ->
            customCitSvcById[svc.id] ?: svc
        }
        val baseCitSvcIds = baseCitServices.map { it.id }.toSet()
        val newCitServices = custom.customCitizenServices.filter { it.id !in baseCitSvcIds }
        val activeCitCatIds = orderedCitCats.map { it.id }.toSet()
        val mergedCitizenServices = applyStringOrder(
            (baseCitServices + newCitServices)
                .distinctBy { it.id }
                .filter { AdminDeleteKeys.citizenService(it.id) !in deleted && it.categoryId in activeCitCatIds },
            orderPatch.citizenServiceOrder
        ) { it.id }
        val servicesByCitCat = mergedCitizenServices.groupBy { it.categoryId }
        val mergedCitizenCategories = orderedCitCats.map { cat ->
            cat.copy(services = servicesByCitCat[cat.id].orEmpty())
        }

        // Merge Forces & Agencies
        val customForcesById = custom.customForces.associateBy { it.id }
        val baseForcesMerged = base.forcesAgencies.map { customForcesById[it.id] ?: it }
        val baseForceIds = baseForcesMerged.map { it.id }.toSet()
        val newForces = custom.customForces.filter { it.id !in baseForceIds }
        val mergedForces = applyIntOrder(
            (baseForcesMerged + newForces)
                .distinctBy { it.id }
                .filter { AdminDeleteKeys.force(it.id) !in deleted },
            orderPatch.forceOrder
        ) { it.id }

        // Merge Ministries & Department Groups
        val customMinById = custom.customMinistries.associateBy { it.id }
        val baseMinMerged = base.ministriesData.ministries.map { customMinById[it.id] ?: it }
        val baseMinIds = baseMinMerged.map { it.id }.toSet()
        val newMins = custom.customMinistries.filter { it.id !in baseMinIds }
        val mergedMinistries = applyStringOrder(
            (baseMinMerged + newMins)
                .distinctBy { it.id }
                .filter { AdminDeleteKeys.ministry(it.id) !in deleted },
            orderPatch.ministryOrder
        ) { it.id }

        val customGrpById = custom.customMinistryGroups.associateBy { it.id }
        val baseGrpMerged = base.ministriesData.ministryDepartmentGroups.map { customGrpById[it.id] ?: it }
        val baseGrpIds = baseGrpMerged.map { it.id }.toSet()
        val newGrps = custom.customMinistryGroups.filter { it.id !in baseGrpIds }
        val mergedMinistryGroups = (baseGrpMerged + newGrps)
            .distinctBy { it.id }
            .filter { AdminDeleteKeys.ministryGroup(it.id) !in deleted }

        // Merge Bangladesh Administrative Units (including upazilaOverrides)
        val patch = custom.adminUnitPatch
        val combinedAdminDivisions = (base.adminDirectory.divisions + patch.addedDivisions)
            .distinctBy { it.id }
            .filter { AdminDeleteKeys.bdDivision(it.id) !in deleted }
            .map { div ->
                val combinedDistricts = (div.districts + patch.addedDistricts[div.id].orEmpty())
                    .distinctBy { it.id }
                    .filter { AdminDeleteKeys.bdDistrict(it.id) !in deleted }
                    .map { dist ->
                        val combinedUpazilas = (dist.upazilas + patch.addedUpazilas[dist.id].orEmpty())
                            .distinctBy { it.id }
                            .filter { AdminDeleteKeys.bdUpazila(it.id) !in deleted }
                            .map { baseUpz ->
                                val upz = patch.upazilaOverrides[baseUpz.id]?.let { ov ->
                                    baseUpz.copy(
                                        nameEn = ov.nameEn.ifBlank { baseUpz.nameEn },
                                        nameBn = ov.nameBn.ifBlank { baseUpz.nameBn },
                                        url = ov.url,
                                        unions = if (ov.unions.isNotEmpty()) ov.unions else baseUpz.unions
                                    )
                                } ?: baseUpz
                                val combinedUnions = (upz.unions + patch.addedUnions[upz.id].orEmpty())
                                    .distinct()
                                    .filter { unionName ->
                                        AdminDeleteKeys.bdUnion(upz.id, unionName) !in deleted
                                    }
                                upz.copy(unions = combinedUnions)
                            }
                        dist.copy(upazilas = combinedUpazilas)
                    }
                div.copy(districts = combinedDistricts)
            }

        val mergedAdminDir = BdAdminDirectory(
            countryEn = base.adminDirectory.countryEn,
            countryBn = base.adminDirectory.countryBn,
            totalDivisions = combinedAdminDivisions.size,
            totalDistricts = combinedAdminDivisions.sumOf { it.districtCount },
            totalUpazilas = combinedAdminDivisions.sumOf { it.upazilaCount },
            totalUnionsListed = combinedAdminDivisions.sumOf { it.unionCount },
            totalUnionsNational = base.adminDirectory.totalUnionsNational,
            officialSource = base.adminDirectory.officialSource,
            divisions = combinedAdminDivisions
        )

        val orderedMergedCategories = applyStringOrder(mergedCategories, orderPatch.categoryOrder) { it.id }
        val orderedSearchableWebsites = applyStringOrder(mergedSearchableWebsites, orderPatch.websiteOrder) { it.id }
        val officeCats = orderedMergedCategories.filter { it.isOfficeDirectory }
        val hasAnyCustom = deleted.isNotEmpty() ||
            custom.customCategories.isNotEmpty() ||
            custom.customWebsites.isNotEmpty() ||
            custom.customDistricts.isNotEmpty() ||
            custom.customHelplines.isNotEmpty() ||
            custom.customSuggestions.isNotEmpty() ||
            custom.customCitizenServices.isNotEmpty() ||
            custom.customCitizenCategories.isNotEmpty() ||
            custom.customForces.isNotEmpty() ||
            custom.customMinistries.isNotEmpty() ||
            custom.customMinistryGroups.isNotEmpty() ||
            orderPatch != AdminOrderPatch() ||
            branding != AppBrandingPatch() ||
            patch != AdminUnitPatch()

        return current.copy(
            isLoading = false,
            errorMessage = null,
            appInfo = effectiveAppInfo,
            brandingPatch = branding,
            categories = orderedMergedCategories,
            citizenServiceCategories = mergedCitizenCategories,
            allCitizenServices = mergedCitizenServices,
            officeDirectoryCategoriesCount = officeCats.size,
            officeDirectoryPortalsCount = officeCats.sumOf { it.websites.size },
            divisions = mergedDivisions,
            allWebsites = orderedSearchableWebsites,
            allEditableWebsites = allEditableWebsites,
            allDistricts = mergedAllDistricts,
            forcesAgencies = mergedForces,
            ministriesDirectory = mergedMinistries,
            ministryDepartmentGroups = mergedMinistryGroups,
            homeOrgCategories = base.homeCatalog.orgCategories,
            govtBanks = base.homeCatalog.govtBanks,
            lawJusticeGroups = base.homeCatalog.lawJusticeGroups,
            medicalHospitals = base.medicalHospitals,
            helplines = mergedHelplines,
            customSuggestions = mergedSuggestions,
            tips = base.tips,
            bdAdminDirectory = mergedAdminDir,
            thanaDirectory = base.thanaDirectory,
            postOfficeDirectory = base.postOfficeDirectory,
            publicUniversityDirectory = base.publicUniversityDirectory,
            privateInternationalUniversityDirectory = base.privateInternationalUniversityDirectory,
            bookmarkedIds = prefs.bookmarks,
            orderedPinnedIds = prefs.orderedPinnedIds,
            isBangla = prefs.isBangla,
            isDarkMode = prefs.isDarkMode,
            openInAppBrowser = prefs.openInAppBrowser,
            showQuickHelplines = prefs.showQuickHelplines,
            notificationsEnabled = prefs.notificationsEnabled,
            enableLiveSuggestions = prefs.enableLiveSuggestions,
            enableTypoTolerantSearch = prefs.enableTypoTolerantSearch,
            lastRefreshedMillis = base.loadedAtMillis,
            adminUserId = adminUserId,
            hasAdminCustomizations = hasAnyCustom,
            recentSearchQueries = prefs.recentSearchQueries,
            selectedBanglaFontKey = prefs.selectedBanglaFontKey,
            selectedEnglishFontKey = prefs.selectedEnglishFontKey
        )
    }

    private fun <T> applyStringOrder(list: List<T>, order: List<String>, idSelector: (T) -> String): List<T> {
        if (order.isEmpty()) return list
        val posMap = order.withIndex().associate { it.value to it.index }
        return list.sortedWith(compareBy<T> { posMap[idSelector(it)] ?: Int.MAX_VALUE })
    }

    private fun <T> applyIntOrder(list: List<T>, order: List<Int>, idSelector: (T) -> Int): List<T> {
        if (order.isEmpty()) return list
        val posMap = order.withIndex().associate { it.value to it.index }
        return list.sortedWith(compareBy<T> { posMap[idSelector(it)] ?: Int.MAX_VALUE })
    }

    fun setHomeSearchQuery(query: String) {
        _uiState.update { it.copy(homeSearchQuery = query) }
        homeSearchSaveJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length >= 2) {
            homeSearchSaveJob = viewModelScope.launch {
                delay(900L)
                preferencesRepository.addRecentSearchQuery(trimmed)
            }
        }
    }

    fun setDirectorySearchQuery(query: String) {
        _uiState.update { it.copy(directorySearchQuery = query) }
        directorySearchSaveJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length >= 2) {
            directorySearchSaveJob = viewModelScope.launch {
                delay(900L)
                preferencesRepository.addRecentSearchQuery(trimmed)
            }
        }
    }

    fun recordSearchQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return
        homeSearchSaveJob?.cancel()
        directorySearchSaveJob?.cancel()
        viewModelScope.launch {
            preferencesRepository.addRecentSearchQuery(trimmed)
        }
    }

    fun removeRecentSearchQuery(query: String) {
        viewModelScope.launch {
            preferencesRepository.removeRecentSearchQuery(query)
        }
    }

    fun clearRecentSearchQueries() {
        viewModelScope.launch {
            preferencesRepository.clearRecentSearchQueries()
        }
    }

    fun setCitizenSearchQuery(query: String) {
        _uiState.update { it.copy(citizenSearchQuery = query) }
    }

    fun selectCitizenCategory(categoryId: String) {
        _uiState.update { it.copy(selectedCitizenCategoryId = categoryId) }
    }

    fun setSavedSearchQuery(query: String) {
        _uiState.update { it.copy(savedSearchQuery = query) }
    }

    fun setHelplineSearchQuery(query: String) {
        _uiState.update { it.copy(helplineSearchQuery = query) }
    }

    fun selectCategory(categoryId: String) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun selectSavedFilter(filter: SavedFilter) {
        _uiState.update { it.copy(selectedSavedFilter = filter) }
    }

    fun selectHelplineFilter(filter: HelplineFilter) {
        _uiState.update { it.copy(selectedHelplineFilter = filter) }
    }

    fun cycleSortOrder() {
        _uiState.update { state ->
            val next = when (state.sortOrder) {
                PortalSortOrder.DEFAULT -> PortalSortOrder.POPULAR_FIRST
                PortalSortOrder.POPULAR_FIRST -> PortalSortOrder.ALPHABETICAL
                PortalSortOrder.ALPHABETICAL -> PortalSortOrder.DEFAULT
            }
            state.copy(sortOrder = next)
        }
    }

    fun toggleDivisionExpanded(divisionId: String) {
        _uiState.update { state ->
            val updated = if (divisionId in state.expandedDivisionIds) {
                state.expandedDivisionIds - divisionId
            } else {
                state.expandedDivisionIds + divisionId
            }
            state.copy(expandedDivisionIds = updated)
        }
    }

    fun nextCitizenTip() {
        _uiState.update { state ->
            val size = state.tips.size.coerceAtLeast(1)
            state.copy(activeTipIndex = (state.activeTipIndex + 1) % size)
        }
    }

    fun toggleLanguage(bangla: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setBanglaMode(bangla)
        }
    }

    fun setBanglaFont(fontKey: String) {
        viewModelScope.launch {
            preferencesRepository.setSelectedBanglaFont(fontKey)
            preferencesRepository.updateAppBrandingPatch { it.copy(banglaFontKey = fontKey) }
            val user = _uiState.value.cloudUser
            if (user != null) {
                cloudAdminRepo.syncUserProfile(
                    uid = user.uid,
                    email = user.email,
                    displayName = user.displayName,
                    banglaFontKey = fontKey,
                    englishFontKey = _uiState.value.effectiveEnglishFontKey,
                    pinnedIds = _uiState.value.orderedPinnedIds,
                    bookmarkedIds = _uiState.value.bookmarkedIds.toList()
                )
            }
        }
    }

    fun setEnglishFont(fontKey: String) {
        viewModelScope.launch {
            preferencesRepository.setSelectedEnglishFont(fontKey)
            preferencesRepository.updateAppBrandingPatch { it.copy(englishFontKey = fontKey) }
            val user = _uiState.value.cloudUser
            if (user != null) {
                cloudAdminRepo.syncUserProfile(
                    uid = user.uid,
                    email = user.email,
                    displayName = user.displayName,
                    banglaFontKey = _uiState.value.effectiveBanglaFontKey,
                    englishFontKey = fontKey,
                    pinnedIds = _uiState.value.orderedPinnedIds,
                    bookmarkedIds = _uiState.value.bookmarkedIds.toList()
                )
            }
        }
    }

    fun onCloudUserSignedIn(user: CloudAuthUser) {
        viewModelScope.launch {
            val hasRole = cloudAdminRepo.hasAdminRoleRecord(user.uid)
            val resolved = user.copy(isAdmin = user.isAdmin || hasRole)
            _uiState.update {
                it.copy(
                    cloudUser = resolved,
                    cloudSyncMessage = if (resolved.isAdmin) {
                        if (it.isBangla) "গুগল অ্যাডমিন অ্যাকাউন্ট সংযুক্ত হয়েছে" else "Google Admin account connected"
                    } else {
                        if (it.isBangla) "গুগল অ্যাকাউন্ট সংযুক্ত হয়েছে" else "Google account signed in"
                    }
                )
            }
            cloudAdminRepo.syncUserProfile(
                uid = resolved.uid,
                email = resolved.email,
                displayName = resolved.displayName,
                banglaFontKey = _uiState.value.effectiveBanglaFontKey,
                englishFontKey = _uiState.value.effectiveEnglishFontKey,
                pinnedIds = _uiState.value.orderedPinnedIds,
                bookmarkedIds = _uiState.value.bookmarkedIds.toList()
            )
        }
    }

    fun signOutCloud() {
        viewModelScope.launch {
            GoogleAuthHelper.signOut(getApplication())
            _uiState.update {
                it.copy(
                    cloudUser = null,
                    cloudSyncMessage = if (it.isBangla) "সাইন আউট সম্পন্ন" else "Signed out"
                )
            }
        }
    }

    fun pushLocalAdminToCloud() {
        viewModelScope.launch {
            pushLocalAdminToCloudInternal(silent = false)
        }
    }

    fun clearCloudSyncMessage() {
        _uiState.update { it.copy(cloudSyncMessage = null) }
    }

    private suspend fun pushLocalAdminToCloudInternal(silent: Boolean) {
        val user = _uiState.value.cloudUser
        if (user == null || !user.isAdmin) {
            if (!silent) {
                _uiState.update {
                    it.copy(
                        cloudSyncMessage = if (it.isBangla) {
                            "ক্লাউড সিংক করতে অ্যাডমিন গুগল অ্যাকাউন্ট দিয়ে সাইন ইন করুন"
                        } else {
                            "Sign in with your Admin Google account to push live cloud updates"
                        }
                    )
                }
            }
            return
        }
        _uiState.update { it.copy(cloudSyncBusy = true) }
        val result = cloudAdminRepo.publishAdminBundle(
            adminUid = user.uid,
            branding = preferencesRepository.appBrandingPatchFlow.first(),
            orderPatch = preferencesRepository.adminOrderPatchFlow.first(),
            deletedKeys = preferencesRepository.deletedEntityKeysFlow.first(),
            customCategories = preferencesRepository.customCategoriesFlow.first(),
            customWebsites = preferencesRepository.customWebsitesFlow.first(),
            customCitizenCategories = preferencesRepository.customCitizenCategoriesFlow.first(),
            customCitizenServices = preferencesRepository.customCitizenServicesFlow.first(),
            customForces = preferencesRepository.customForcesFlow.first(),
            customMinistries = preferencesRepository.customMinistriesFlow.first(),
            customHelplines = preferencesRepository.customHelplinesFlow.first(),
            customSuggestions = preferencesRepository.customSuggestionsFlow.first(),
            adminUnitPatch = preferencesRepository.adminUnitPatchFlow.first()
        )
        _uiState.update { state ->
            val msg = if (result.isSuccess) {
                val count = result.getOrDefault(0)
                if (state.isBangla) "লাইভ ক্লাউড সিংক সফল ($count এন্ট্রি)" else "Live Cloud Sync Complete ($count entries)"
            } else {
                val err = result.exceptionOrNull()?.localizedMessage ?: "Sync error"
                if (state.isBangla) "ক্লাউড সিংক ব্যর্থ: $err" else "Cloud sync failed: $err"
            }
            state.copy(
                cloudSyncBusy = false,
                cloudSyncMessage = if (silent && result.isSuccess) state.cloudSyncMessage else msg
            )
        }
    }

    fun toggleDarkMode(dark: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDarkMode(dark)
        }
    }

    fun setOpenInAppBrowser(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setOpenInAppBrowser(enabled)
        }
    }

    fun setShowQuickHelplines(visible: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setShowQuickHelplines(visible)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setNotificationsEnabled(enabled)
        }
    }

    fun setEnableLiveSuggestions(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setEnableLiveSuggestions(enabled)
        }
    }

    fun setEnableTypoTolerantSearch(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setEnableTypoTolerantSearch(enabled)
        }
    }

    fun clearAllBookmarks() {
        viewModelScope.launch {
            preferencesRepository.clearAllBookmarks()
        }
    }

    fun clearAppCache() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                getApplication<Application>().cacheDir.deleteRecursively()
                getApplication<Application>().cacheDir.mkdirs()
            }
            _uiState.update {
                it.copy(
                    homeSearchQuery = "",
                    directorySearchQuery = "",
                    savedSearchQuery = "",
                    helplineSearchQuery = "",
                    adminSearchQuery = ""
                )
            }
        }
    }

    fun toggleBookmark(id: String) {
        viewModelScope.launch {
            preferencesRepository.toggleBookmark(id)
        }
    }

    fun togglePinItem(id: String) {
        viewModelScope.launch {
            preferencesRepository.togglePinnedId(id)
        }
    }

    fun movePinnedItem(id: String, delta: Int) {
        viewModelScope.launch {
            preferencesRepository.movePinnedId(id, delta)
        }
    }

    fun clearAllPinnedItems() {
        viewModelScope.launch {
            preferencesRepository.clearAllPinnedIds()
        }
    }

    fun setAdminSearchQuery(query: String) {
        _uiState.update { it.copy(adminSearchQuery = query) }
    }

    fun resetAdminExplorer() {
        _uiState.update {
            it.copy(
                adminSearchQuery = "",
                adminSelectedDivisionId = null,
                adminSelectedDistrictId = null,
                adminSelectedUpazilaId = null
            )
        }
    }

    fun selectAdminDivision(divisionId: String?) {
        _uiState.update {
            it.copy(
                adminSearchQuery = "",
                adminSelectedDivisionId = divisionId,
                adminSelectedDistrictId = null,
                adminSelectedUpazilaId = null
            )
        }
    }

    fun selectAdminDistrict(divisionId: String, districtId: String?) {
        _uiState.update {
            it.copy(
                adminSearchQuery = "",
                adminSelectedDivisionId = divisionId,
                adminSelectedDistrictId = districtId,
                adminSelectedUpazilaId = null
            )
        }
    }

    fun selectAdminUpazila(divisionId: String, districtId: String, upazilaId: String?) {
        _uiState.update {
            it.copy(
                adminSearchQuery = "",
                adminSelectedDivisionId = divisionId,
                adminSelectedDistrictId = districtId,
                adminSelectedUpazilaId = upazilaId
            )
        }
    }

    fun navigateAdminUp() {
        _uiState.update { state ->
            when {
                state.adminSelectedUpazilaId != null -> state.copy(adminSelectedUpazilaId = null)
                state.adminSelectedDistrictId != null -> state.copy(adminSelectedDistrictId = null)
                state.adminSelectedDivisionId != null -> state.copy(adminSelectedDivisionId = null)
                else -> state
            }
        }
    }

    // --- Admin Portal Operations ---

    suspend fun verifyAdminLogin(userId: String, password: String): Boolean =
        preferencesRepository.verifyAdminLogin(userId, password)

    suspend fun updateAdminCredentials(
        currentPassword: String,
        newUserId: String,
        newPassword: String
    ): Boolean = preferencesRepository.updateAdminCredentials(currentPassword, newUserId, newPassword)

    fun saveAdminCategory(
        existingId: String?,
        nameEn: String,
        nameBn: String,
        shortDescEn: String,
        shortDescBn: String,
        isOfficeDirectory: Boolean = true
    ) {
        val id = existingId ?: "cat_custom_${System.currentTimeMillis()}"
        viewModelScope.launch {
            preferencesRepository.upsertCustomCategory(
                GovCategory(
                    id = id,
                    nameEn = nameEn.trim(),
                    nameBn = nameBn.trim().ifBlank { nameEn.trim() },
                    shortDescEn = shortDescEn.trim().ifBlank { "Department & Services" },
                    shortDescBn = shortDescBn.trim().ifBlank { "দপ্তর ও নাগরিক সেবা" },
                    websites = emptyList(),
                    isAmberAccent = false,
                    isOfficeDirectory = isOfficeDirectory
                )
            )
        }
    }

    fun deleteAdminCategory(categoryId: String) {
        viewModelScope.launch {
            preferencesRepository.markEntityDeleted(AdminDeleteKeys.category(categoryId))
        }
    }

    fun saveAdminWebsite(
        existingId: String?,
        category: GovCategory,
        titleEn: String,
        titleBn: String,
        descriptionEn: String,
        descriptionBn: String,
        url: String,
        keywordsRaw: String,
        popular: Boolean,
        hasOwnLogo: Boolean = false
    ) {
        val normalizedUrl = if (url.trim().startsWith("http://") || url.trim().startsWith("https://")) {
            url.trim()
        } else {
            "https://${url.trim()}"
        }
        val keywords = keywordsRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val id = existingId ?: "site_custom_${System.currentTimeMillis()}"
        viewModelScope.launch {
            preferencesRepository.upsertCustomWebsite(
                GovWebsite(
                    id = id,
                    categoryId = category.id,
                    categoryNameEn = category.nameEn,
                    categoryNameBn = category.nameBn,
                    titleEn = titleEn.trim(),
                    titleBn = titleBn.trim().ifBlank { titleEn.trim() },
                    description = descriptionEn.trim().ifBlank { titleEn.trim() },
                    descriptionBn = descriptionBn.trim().ifBlank { titleBn.trim().ifBlank { titleEn.trim() } },
                    url = normalizedUrl,
                    keywords = keywords,
                    popular = popular,
                    hasOwnLogo = hasOwnLogo,
                    logoType = if (hasOwnLogo) "own_logo" else "bd_govt_logo",
                    badgeText = if (existingId != null) "Updated" else "Official",
                    badgeTextBn = if (existingId != null) "আপডেট" else "দপ্তর",
                    authorityLabel = category.nameEn,
                    authorityLabelBn = category.nameBn
                )
            )
        }
    }

    fun deleteAdminWebsite(siteId: String) {
        viewModelScope.launch {
            preferencesRepository.markEntityDeleted(AdminDeleteKeys.website(siteId))
        }
    }

    fun saveAdminDistrictPortal(
        existingId: String?,
        division: DivisionGroup,
        nameEn: String,
        nameBn: String,
        url: String
    ) {
        val normalizedUrl = if (url.trim().startsWith("http://") || url.trim().startsWith("https://")) {
            url.trim()
        } else {
            "https://${url.trim()}"
        }
        val id = existingId ?: "dist_custom_${System.currentTimeMillis()}"
        viewModelScope.launch {
            preferencesRepository.upsertCustomDistrictPortal(
                DistrictPortal(
                    id = id,
                    divisionId = division.id,
                    divisionEn = division.divisionEn,
                    divisionBn = division.divisionBn,
                    nameEn = nameEn.trim(),
                    nameBn = nameBn.trim().ifBlank { nameEn.trim() },
                    url = normalizedUrl,
                    hasOwnLogo = false,
                    logoType = "bd_govt_logo"
                )
            )
        }
    }

    fun deleteAdminDistrictPortal(districtId: String) {
        viewModelScope.launch {
            preferencesRepository.markEntityDeleted(AdminDeleteKeys.districtPortal(districtId))
        }
    }

    fun saveAdminHelpline(
        number: String,
        titleEn: String,
        titleBn: String,
        ministryEn: String,
        ministryBn: String,
        descriptionEn: String,
        descriptionBn: String,
        filterGroup: HelplineFilter
    ) {
        val num = number.trim()
        viewModelScope.launch {
            preferencesRepository.upsertCustomHelpline(
                HelplineItem(
                    number = num,
                    titleBn = titleBn.trim().ifBlank { titleEn.trim() },
                    titleEn = titleEn.trim(),
                    ministryBn = ministryBn.trim().ifBlank { ministryEn.trim() },
                    ministryEn = ministryEn.trim(),
                    descriptionBn = descriptionBn.trim().ifBlank { titleBn.trim() },
                    descriptionEn = descriptionEn.trim().ifBlank { titleEn.trim() },
                    badgeLeftBn = ministryBn.trim().ifBlank { "সরকারি সেবা" },
                    badgeLeftEn = ministryEn.trim().ifBlank { "Public Service" },
                    badgeRightBn = "হেল্পলাইন",
                    badgeRightEn = "Helpline",
                    footerInfoBn = "যোগাযোগ নম্বর: $num",
                    footerInfoEn = "Support Helpline: $num",
                    ctaBn = "কল করুন $num",
                    ctaEn = "Call $num",
                    filterGroup = filterGroup,
                    keywords = listOf(num, titleEn.lowercase(), titleBn)
                )
            )
        }
    }

    fun deleteAdminHelpline(number: String) {
        viewModelScope.launch {
            preferencesRepository.markEntityDeleted(AdminDeleteKeys.helpline(number))
        }
    }

    fun saveAdminSuggestion(
        existingId: String?,
        keyword: String,
        titleEn: String,
        titleBn: String,
        subtitleEn: String,
        subtitleBn: String,
        targetUrl: String
    ) {
        val normalizedUrl = if (targetUrl.trim().startsWith("http://") || targetUrl.trim().startsWith("https://")) {
            targetUrl.trim()
        } else {
            "https://${targetUrl.trim()}"
        }
        val id = existingId ?: "sug_${System.currentTimeMillis()}"
        viewModelScope.launch {
            preferencesRepository.upsertCustomSuggestion(
                CustomSearchSuggestion(
                    id = id,
                    keyword = keyword.trim(),
                    titleEn = titleEn.trim(),
                    titleBn = titleBn.trim().ifBlank { titleEn.trim() },
                    subtitleEn = subtitleEn.trim().ifBlank { normalizedUrl },
                    subtitleBn = subtitleBn.trim().ifBlank { normalizedUrl },
                    targetUrl = normalizedUrl
                )
            )
        }
    }

    fun deleteAdminSuggestion(suggestionId: String) {
        viewModelScope.launch {
            preferencesRepository.markEntityDeleted(AdminDeleteKeys.suggestion(suggestionId))
        }
    }

    fun updateAppAndSourceInfo(
        appNameEn: String,
        appNameBn: String,
        taglineEn: String,
        taglineBn: String,
        disclaimerEn: String,
        disclaimerBn: String,
        primarySourceUrl: String,
        sourceDataDescBn: String,
        sourceDataDescEn: String,
        sourceDataRefBn: String,
        sourceDataRefEn: String
    ) {
        viewModelScope.launch {
            preferencesRepository.updateAppBrandingPatch { current ->
                current.copy(
                    appNameEn = appNameEn.trim().takeIf { it.isNotBlank() },
                    appNameBn = appNameBn.trim().takeIf { it.isNotBlank() },
                    taglineEn = taglineEn.trim().takeIf { it.isNotBlank() },
                    taglineBn = taglineBn.trim().takeIf { it.isNotBlank() },
                    disclaimerEn = disclaimerEn.trim().takeIf { it.isNotBlank() },
                    disclaimerBn = disclaimerBn.trim().takeIf { it.isNotBlank() },
                    primarySourceUrl = primarySourceUrl.trim().takeIf { it.isNotBlank() },
                    sourceDataDescBn = sourceDataDescBn.trim().takeIf { it.isNotBlank() },
                    sourceDataDescEn = sourceDataDescEn.trim().takeIf { it.isNotBlank() },
                    sourceDataRefBn = sourceDataRefBn.trim().takeIf { it.isNotBlank() },
                    sourceDataRefEn = sourceDataRefEn.trim().takeIf { it.isNotBlank() }
                )
            }
        }
    }

    fun updateCustomLogoFromUri(isGovtSeal: Boolean, uri: Uri) {
        viewModelScope.launch {
            val fileName = if (isGovtSeal) "custom_govt_seal_${System.currentTimeMillis()}.png"
            else "custom_app_logo_${System.currentTimeMillis()}.png"
            val savedPath = withContext(Dispatchers.IO) {
                runCatching {
                    val destFile = File(getApplication<Application>().filesDir, fileName)
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { input ->
                        destFile.outputStream().use { output -> input.copyTo(output) }
                    }
                    if (destFile.exists() && destFile.length() > 0L) destFile.absolutePath else null
                }.getOrNull()
            }
            if (savedPath != null) {
                preferencesRepository.updateAppBrandingPatch { current ->
                    if (isGovtSeal) current.copy(customGovtSealPath = savedPath)
                    else current.copy(customAppLogoPath = savedPath)
                }
            }
        }
    }

    fun resetCustomLogo(isGovtSeal: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateAppBrandingPatch { current ->
                if (isGovtSeal) current.copy(customGovtSealPath = null)
                else current.copy(customAppLogoPath = null)
            }
        }
    }

    fun addBdDivision(nameEn: String, nameBn: String) {
        val id = "div_custom_${System.currentTimeMillis()}"
        viewModelScope.launch {
            preferencesRepository.addBdDivision(
                BdDivisionAdmin(
                    id = id,
                    nameEn = nameEn.trim(),
                    nameBn = nameBn.trim().ifBlank { nameEn.trim() },
                    districts = emptyList()
                )
            )
        }
    }

    fun deleteBdDivision(divisionId: String) {
        viewModelScope.launch {
            preferencesRepository.markEntityDeleted(AdminDeleteKeys.bdDivision(divisionId))
        }
    }

    fun addBdDistrict(divisionId: String, nameEn: String, nameBn: String) {
        val id = "dist_bd_custom_${System.currentTimeMillis()}"
        viewModelScope.launch {
            preferencesRepository.addBdDistrict(
                divisionId = divisionId,
                district = BdDistrictAdmin(
                    id = id,
                    nameEn = nameEn.trim(),
                    nameBn = nameBn.trim().ifBlank { nameEn.trim() },
                    upazilas = emptyList()
                )
            )
        }
    }

    fun deleteBdDistrict(districtId: String) {
        viewModelScope.launch {
            preferencesRepository.markEntityDeleted(AdminDeleteKeys.bdDistrict(districtId))
        }
    }

    fun addBdUpazila(districtId: String, nameEn: String, nameBn: String, url: String = "") {
        val id = "upz_custom_${System.currentTimeMillis()}"
        viewModelScope.launch {
            preferencesRepository.addBdUpazila(
                districtId = districtId,
                upazila = BdUpazilaAdmin(
                    id = id,
                    nameEn = nameEn.trim(),
                    nameBn = nameBn.trim().ifBlank { nameEn.trim() },
                    unions = emptyList(),
                    url = url.trim()
                )
            )
        }
    }

    fun deleteBdUpazila(upazilaId: String) {
        viewModelScope.launch {
            preferencesRepository.markEntityDeleted(AdminDeleteKeys.bdUpazila(upazilaId))
        }
    }

    fun addBdUnion(upazilaId: String, unionName: String) {
        viewModelScope.launch {
            preferencesRepository.addBdUnion(upazilaId, unionName)
        }
    }

    fun deleteBdUnion(upazilaId: String, unionName: String) {
        viewModelScope.launch {
            preferencesRepository.markEntityDeleted(AdminDeleteKeys.bdUnion(upazilaId, unionName))
        }
    }

    suspend fun exportAdminBackupJson(): String = preferencesRepository.exportAdminBackupJson()

    suspend fun importAdminBackupJson(jsonText: String): Boolean =
        preferencesRepository.importAdminBackupJson(jsonText)

    fun resetAllAdminCustomizations() {
        viewModelScope.launch {
            preferencesRepository.resetAllAdminCustomizations()
        }
    }
}
