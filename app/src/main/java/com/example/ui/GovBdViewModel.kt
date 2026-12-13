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
import com.example.model.CollegeSchoolInstituteItem
import com.example.model.CustomSearchSuggestion
import com.example.model.DepartmentUnit
import com.example.model.DistrictPortal
import com.example.model.DivisionGroup
import com.example.model.FireStationDirectoryData
import com.example.model.FireStationItem
import com.example.model.ForceAgencyItem
import com.example.model.GlobalAdminSearchMatch
import com.example.model.GovCategory
import com.example.model.GovDirectoryData
import com.example.model.GovWebsite
import com.example.model.GovtTechnicalInstituteItem
import com.example.model.HelplineFilter
import com.example.model.HelplineItem
import com.example.model.HomeDirectoryCatalog
import com.example.model.HomeOrgCategory
import com.example.model.HomeOrgItem
import com.example.model.MadrasahInstituteItem
import com.example.model.MedicalHospitalItem
import com.example.model.MfsServiceProvider
import com.example.model.MinistriesDirectoryData
import com.example.model.MinistryDepartmentGroup
import com.example.model.MinistryDirectoryItem
import com.example.model.MobileOperatorItem
import com.example.model.MobileOperatorsData
import com.example.model.NagorikSebaItem
import com.example.model.OfficesDirectoryData
import com.example.model.PinnedServiceEntry
import com.example.model.PostOfficeDirectoryData
import com.example.model.PostOfficeItem
import com.example.model.PrivateInternationalUniversityDirectoryData
import com.example.model.PrivateInternationalUniversityItem
import com.example.model.ProfessionalInstituteItem
import com.example.model.PublicUniversityDirectoryData
import com.example.model.PublicUniversityItem
import com.example.model.RelatedServiceItem
import com.example.model.SchoolInstituteItem
import com.example.model.SearchSuggestion
import com.example.model.TechnicalInstituteItem
import com.example.model.ThanaDirectoryData
import com.example.model.ThanaGlobalSearchMatch
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Immutable
enum class PortalSortOrder {
    DEFAULT,
    POPULAR_FIRST,
    ALPHABETICAL
}

@Immutable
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
    val fireStationDirectory: FireStationDirectoryData? = null,
    val publicUniversityDirectory: PublicUniversityDirectoryData? = null,
    val privateInternationalUniversityDirectory: PrivateInternationalUniversityDirectoryData? = null,
    val mfsServices: List<MfsServiceProvider> = emptyList(),
    val mobileOperatorsData: MobileOperatorsData? = null,
    val professionalInstitutes: List<ProfessionalInstituteItem> = emptyList(),
    val technicalInstitutes: List<TechnicalInstituteItem> = emptyList(),
    val govtTechnicalInstitutes: List<GovtTechnicalInstituteItem> = emptyList(),
    val collegeSchoolInstitutes: List<CollegeSchoolInstituteItem> = emptyList(),
    val madrasahInstitutes: List<MadrasahInstituteItem> = emptyList(),
    val schoolInstitutes: List<SchoolInstituteItem> = emptyList(),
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
    val recentSearchQueries: List<String> = emptyList()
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

private data class HomeSearchResultBundle(
    val query: String,
    val websites: List<GovWebsite> = emptyList(),
    val forces: List<ForceAgencyItem> = emptyList(),
    val ministries: List<MinistryDirectoryItem> = emptyList(),
    val departmentUnits: List<DepartmentUnit> = emptyList(),
    val districts: List<DistrictPortal> = emptyList(),
    val adminUnits: List<GlobalAdminSearchMatch> = emptyList(),
    val citizenServices: List<CitizenServiceItem> = emptyList(),
    val nagorikSeba: List<NagorikSebaItem> = emptyList(),
    val helplines: List<HelplineItem> = emptyList(),
    val orgItems: List<HomeOrgItem> = emptyList(),
    val hospitals: List<MedicalHospitalItem> = emptyList(),
    val mfsServices: List<MfsServiceProvider> = emptyList(),
    val mobileOperators: List<MobileOperatorItem> = emptyList(),
    val professionalInstitutes: List<ProfessionalInstituteItem> = emptyList(),
    val technicalInstitutes: List<TechnicalInstituteItem> = emptyList(),
    val govtTechnicalInstitutes: List<GovtTechnicalInstituteItem> = emptyList(),
    val collegeSchoolInstitutes: List<CollegeSchoolInstituteItem> = emptyList(),
    val madrasahInstitutes: List<MadrasahInstituteItem> = emptyList(),
    val schoolInstitutes: List<SchoolInstituteItem> = emptyList(),
    val publicUniversities: List<PublicUniversityItem> = emptyList(),
    val privIntlUniversities: List<PrivateInternationalUniversityItem> = emptyList(),
    val thanas: List<ThanaGlobalSearchMatch> = emptyList(),
    val postOffices: List<PostOfficeItem> = emptyList(),
    val fireStations: List<FireStationItem> = emptyList(),
    val suggestions: List<SearchSuggestion> = emptyList(),
    val relatedServices: List<RelatedServiceItem> = emptyList()
)

private data class DirectoryFilterKey(
    val query: String = "",
    val categoryId: String = GovBdUiState.CATEGORY_ALL,
    val sortOrder: PortalSortOrder = PortalSortOrder.DEFAULT
)

private data class DirectorySearchResultBundle(
    val key: DirectoryFilterKey,
    val suggestions: List<SearchSuggestion> = emptyList(),
    val relatedServices: List<RelatedServiceItem> = emptyList(),
    val departmentGroups: List<MinistryDepartmentGroup> = emptyList(),
    val ministries: List<MinistryDirectoryItem> = emptyList(),
    val websites: List<GovWebsite> = emptyList(),
    val divisions: List<DivisionGroup> = emptyList()
)

@Immutable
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
    val fireStationDirectory: FireStationDirectoryData? = null,
    val publicUniversityDirectory: PublicUniversityDirectoryData? = null,
    val privateInternationalUniversityDirectory: PrivateInternationalUniversityDirectoryData? = null,
    val mfsServices: List<MfsServiceProvider> = emptyList(),
    val mobileOperatorsData: MobileOperatorsData? = null,
    val professionalInstitutes: List<ProfessionalInstituteItem> = emptyList(),
    val technicalInstitutes: List<TechnicalInstituteItem> = emptyList(),
    val govtTechnicalInstitutes: List<GovtTechnicalInstituteItem> = emptyList(),
    val collegeSchoolInstitutes: List<CollegeSchoolInstituteItem> = emptyList(),
    val madrasahInstitutes: List<MadrasahInstituteItem> = emptyList(),
    val schoolInstitutes: List<SchoolInstituteItem> = emptyList(),
    val adminSearchQuery: String = "",
    val adminSelectedDivisionId: String? = null,
    val adminSelectedDistrictId: String? = null,
    val adminSelectedUpazilaId: String? = null,
    val hasAdminCustomizations: Boolean = false,
    val recentSearchQueries: List<String> = emptyList(),
    val cloudUser: CloudAuthUser? = null,
    val cloudSyncActive: Boolean = false,
    val cloudSyncBusy: Boolean = false,
    val cloudSyncMessage: String? = null,
    val cloudVersion: Long = 0L,
    // Precomputed background-derived collections (populated off UI thread)
    val popularWebsites: List<GovWebsite> = emptyList(),
    val allHomeOrgItems: List<HomeOrgItem> = emptyList(),
    val educationBoards: List<HomeOrgItem> = emptyList(),
    val pinnedIdsSet: Set<String> = emptySet(),
    val pinnedServiceEntries: List<PinnedServiceEntry> = emptyList(),
    val totalSavedCount: Int = 0,
    val totalPinnedAndSavedCount: Int = 0,
    val homeFilteredWebsites: List<GovWebsite> = emptyList(),
    val homeFilteredForces: List<ForceAgencyItem> = emptyList(),
    val homeFilteredMinistries: List<MinistryDirectoryItem> = emptyList(),
    val homeFilteredDepartmentUnits: List<DepartmentUnit> = emptyList(),
    val homeFilteredDistricts: List<DistrictPortal> = emptyList(),
    val homeFilteredAdminUnits: List<GlobalAdminSearchMatch> = emptyList(),
    val homeFilteredCitizenServices: List<CitizenServiceItem> = emptyList(),
    val homeFilteredNagorikSeba: List<NagorikSebaItem> = emptyList(),
    val filteredCitizenCategories: List<CitizenServiceCategory> = emptyList(),
    val homeFilteredHelplines: List<HelplineItem> = emptyList(),
    val homeFilteredOrgItems: List<HomeOrgItem> = emptyList(),
    val homeFilteredHospitals: List<MedicalHospitalItem> = emptyList(),
    val homeFilteredMfsServices: List<MfsServiceProvider> = emptyList(),
    val homeFilteredMobileOperators: List<MobileOperatorItem> = emptyList(),
    val homeFilteredProfessionalInstitutes: List<ProfessionalInstituteItem> = emptyList(),
    val homeFilteredTechnicalInstitutes: List<TechnicalInstituteItem> = emptyList(),
    val homeFilteredGovtTechnicalInstitutes: List<GovtTechnicalInstituteItem> = emptyList(),
    val homeFilteredCollegeSchoolInstitutes: List<CollegeSchoolInstituteItem> = emptyList(),
    val homeFilteredMadrasahInstitutes: List<MadrasahInstituteItem> = emptyList(),
    val homeFilteredSchoolInstitutes: List<SchoolInstituteItem> = emptyList(),
    val homeFilteredPublicUniversities: List<PublicUniversityItem> = emptyList(),
    val homeFilteredPrivIntlUniversities: List<PrivateInternationalUniversityItem> = emptyList(),
    val homeFilteredThanas: List<ThanaGlobalSearchMatch> = emptyList(),
    val homeFilteredPostOffices: List<PostOfficeItem> = emptyList(),
    val homeFilteredFireStations: List<FireStationItem> = emptyList(),
    val homeSearchSuggestions: List<SearchSuggestion> = emptyList(),
    val homeRelatedServices: List<RelatedServiceItem> = emptyList(),
    val directorySearchSuggestions: List<SearchSuggestion> = emptyList(),
    val directoryRelatedServices: List<RelatedServiceItem> = emptyList(),
    val directoryFilteredDepartmentGroups: List<MinistryDepartmentGroup> = emptyList(),
    val directoryFilteredMinistries: List<MinistryDirectoryItem> = emptyList(),
    val directoryFilteredWebsites: List<GovWebsite> = emptyList(),
    val directoryFilteredDivisions: List<DivisionGroup> = emptyList(),
    val savedWebsites: List<GovWebsite> = emptyList(),
    val savedDistricts: List<DistrictPortal> = emptyList(),
    val filteredHelplines: List<HelplineItem> = emptyList()
) {
    val effectiveBanglaFontKey: String
        get() = "hind_siliguri"

    val effectiveEnglishFontKey: String
        get() = "poppins"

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

    companion object {
        const val CATEGORY_ALL = "all"
        const val CATEGORY_CITIZEN_URGENT = "urgent_only"
        const val CATEGORY_MINISTRIES_DIVISIONS = "ministries_divisions"
        const val CATEGORY_OFFICES_ONLY = "offices_99"
        const val CATEGORY_DIVISIONS = "divisions_districts"
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class GovBdViewModel(application: Application) : AndroidViewModel(application) {

    private val directoryRepository = GovDirectoryRepository(application)
    private val preferencesRepository = PreferencesRepository(application)
    private val cloudAdminRepo = CloudAdminRepository(application)

    private val baseDataFlow = MutableStateFlow<BaseDirectoryBundle?>(null)
    private val mergedBaseFlow = MutableStateFlow<GovBdUiState?>(null)
    private val homeSearchQueryFlow = MutableStateFlow("")
    private val citizenFilterFlow = MutableStateFlow("" to GovBdUiState.CATEGORY_ALL)
    private val helplineFilterFlow = MutableStateFlow("" to HelplineFilter.ALL)
    private val savedSearchQueryFlow = MutableStateFlow("")
    private val directoryFilterFlow = MutableStateFlow(DirectoryFilterKey())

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
        observeSearchAndFilterPipelines()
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
                coroutineScope {
                    val schoolDeferred = async(Dispatchers.IO) { directoryRepository.loadSchoolInstitutes() }
                    val dataDeferred = async(Dispatchers.IO) { directoryRepository.loadDirectoryData() }
                    val officesDeferred = async(Dispatchers.IO) { directoryRepository.loadOfficesDirectory() }
                    val citizenDeferred = async(Dispatchers.IO) { directoryRepository.loadCitizenServices() }
                    val adminDeferred = async(Dispatchers.IO) { directoryRepository.loadBdAdminDirectory() }
                    val forcesDeferred = async(Dispatchers.IO) { directoryRepository.loadForcesAgencies() }
                    val ministriesDeferred = async(Dispatchers.IO) { directoryRepository.loadMinistriesDirectory() }
                    val homeCatalogDeferred = async(Dispatchers.IO) { directoryRepository.loadHomeDirectoryCatalog() }
                    val hospitalsDeferred = async(Dispatchers.IO) { directoryRepository.loadMedicalHospitals() }
                    val thanaDeferred = async(Dispatchers.IO) { directoryRepository.loadThanaDirectory() }
                    val postOfficeDeferred = async(Dispatchers.IO) { directoryRepository.loadPostOfficeDirectory() }
                    val fireStationDeferred = async(Dispatchers.IO) { directoryRepository.loadFireStationDirectory() }
                    val publicUnivDeferred = async(Dispatchers.IO) { directoryRepository.loadPublicUniversityDirectory() }
                    val privIntlUnivDeferred = async(Dispatchers.IO) {
                        directoryRepository.loadPrivateInternationalUniversityDirectory()
                    }
                    val mfsDeferred = async(Dispatchers.IO) { directoryRepository.loadMfsServices() }
                    val mobileOpsDeferred = async(Dispatchers.IO) { directoryRepository.loadMobileOperators() }
                    val profDeferred = async(Dispatchers.IO) { directoryRepository.loadProfessionalInstitutes() }
                    val techDeferred = async(Dispatchers.IO) { directoryRepository.loadTechnicalInstitutes() }
                    val govtTechDeferred = async(Dispatchers.IO) { directoryRepository.loadGovtTechnicalInstitutes() }
                    val collegeSchoolDeferred = async(Dispatchers.IO) { directoryRepository.loadCollegeSchoolInstitutes() }
                    val madrasahDeferred = async(Dispatchers.IO) { directoryRepository.loadMadrasahInstitutes() }
                    val helplines = directoryRepository.getHelplines()
                    val tips = directoryRepository.getCitizenTips()

                    baseDataFlow.value = BaseDirectoryBundle(
                        directoryData = dataDeferred.await(),
                        officesData = officesDeferred.await(),
                        citizenCategories = citizenDeferred.await(),
                        adminDirectory = adminDeferred.await(),
                        forcesAgencies = forcesDeferred.await(),
                        ministriesData = ministriesDeferred.await(),
                        homeCatalog = homeCatalogDeferred.await(),
                        medicalHospitals = hospitalsDeferred.await(),
                        helplines = helplines,
                        tips = tips,
                        thanaDirectory = thanaDeferred.await(),
                        postOfficeDirectory = postOfficeDeferred.await(),
                        fireStationDirectory = fireStationDeferred.await(),
                        publicUniversityDirectory = publicUnivDeferred.await(),
                        privateInternationalUniversityDirectory = privIntlUnivDeferred.await(),
                        mfsServices = mfsDeferred.await(),
                        mobileOperatorsData = mobileOpsDeferred.await(),
                        professionalInstitutes = profDeferred.await(),
                        technicalInstitutes = techDeferred.await(),
                        govtTechnicalInstitutes = govtTechDeferred.await(),
                        collegeSchoolInstitutes = collegeSchoolDeferred.await(),
                        madrasahInstitutes = madrasahDeferred.await(),
                        schoolInstitutes = schoolDeferred.await(),
                        loadedAtMillis = System.currentTimeMillis()
                    )
                }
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
            preferencesRepository.recentSearchQueriesFlow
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
                recentSearchQueries = values[9] as List<String>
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
                        recentSearchQueries = prefs.recentSearchQueries
                    ) to false
                } else {
                    mergeBundleIntoState(
                        current = _uiState.value,
                        base = base,
                        custom = custom,
                        prefs = prefs,
                        adminUserId = adminUserId
                    ) to true
                }
            }
                .flowOn(Dispatchers.Default)
                .collect { (merged, hasBase) ->
                    _uiState.update { latest ->
                        // Preserve any concurrent transient UI state updated while background merge ran
                        val keepHomeResults = latest.homeSearchQuery.isNotBlank()
                        merged.copy(
                            homeSearchQuery = latest.homeSearchQuery,
                            citizenSearchQuery = latest.citizenSearchQuery,
                            directorySearchQuery = latest.directorySearchQuery,
                            savedSearchQuery = latest.savedSearchQuery,
                            helplineSearchQuery = latest.helplineSearchQuery,
                            selectedCategoryId = latest.selectedCategoryId,
                            selectedCitizenCategoryId = latest.selectedCitizenCategoryId,
                            selectedSavedFilter = latest.selectedSavedFilter,
                            selectedHelplineFilter = latest.selectedHelplineFilter,
                            sortOrder = latest.sortOrder,
                            expandedDivisionIds = latest.expandedDivisionIds,
                            activeTipIndex = latest.activeTipIndex,
                            adminSearchQuery = latest.adminSearchQuery,
                            adminSelectedDivisionId = latest.adminSelectedDivisionId,
                            adminSelectedDistrictId = latest.adminSelectedDistrictId,
                            adminSelectedUpazilaId = latest.adminSelectedUpazilaId,
                            adminServerRunning = latest.adminServerRunning,
                            adminServerUrl = latest.adminServerUrl,
                            adminLocalUrl = latest.adminLocalUrl,
                            cloudUser = latest.cloudUser,
                            cloudSyncActive = latest.cloudSyncActive,
                            cloudSyncBusy = latest.cloudSyncBusy,
                            cloudSyncMessage = latest.cloudSyncMessage,
                            cloudVersion = latest.cloudVersion,
                            homeFilteredWebsites = if (keepHomeResults) latest.homeFilteredWebsites else emptyList(),
                            homeFilteredForces = if (keepHomeResults) latest.homeFilteredForces else emptyList(),
                            homeFilteredMinistries = if (keepHomeResults) latest.homeFilteredMinistries else emptyList(),
                            homeFilteredDepartmentUnits = if (keepHomeResults) latest.homeFilteredDepartmentUnits else emptyList(),
                            homeFilteredDistricts = if (keepHomeResults) latest.homeFilteredDistricts else emptyList(),
                            homeFilteredAdminUnits = if (keepHomeResults) latest.homeFilteredAdminUnits else emptyList(),
                            homeFilteredCitizenServices = if (keepHomeResults) latest.homeFilteredCitizenServices else emptyList(),
                            homeFilteredNagorikSeba = if (keepHomeResults) latest.homeFilteredNagorikSeba else emptyList(),
                            homeFilteredHelplines = if (keepHomeResults) latest.homeFilteredHelplines else emptyList(),
                            homeFilteredOrgItems = if (keepHomeResults) latest.homeFilteredOrgItems else emptyList(),
                            homeFilteredHospitals = if (keepHomeResults) latest.homeFilteredHospitals else emptyList(),
                            homeFilteredMfsServices = if (keepHomeResults) latest.homeFilteredMfsServices else emptyList(),
                            homeFilteredMobileOperators = if (keepHomeResults) latest.homeFilteredMobileOperators else emptyList(),
                            homeFilteredProfessionalInstitutes = if (keepHomeResults) latest.homeFilteredProfessionalInstitutes else emptyList(),
                            homeFilteredTechnicalInstitutes = if (keepHomeResults) latest.homeFilteredTechnicalInstitutes else emptyList(),
                            homeFilteredGovtTechnicalInstitutes = if (keepHomeResults) latest.homeFilteredGovtTechnicalInstitutes else emptyList(),
                            homeFilteredCollegeSchoolInstitutes = if (keepHomeResults) latest.homeFilteredCollegeSchoolInstitutes else emptyList(),
                            homeFilteredMadrasahInstitutes = if (keepHomeResults) latest.homeFilteredMadrasahInstitutes else emptyList(),
                            homeFilteredSchoolInstitutes = if (keepHomeResults) latest.homeFilteredSchoolInstitutes else emptyList(),
                            homeFilteredPublicUniversities = if (keepHomeResults) latest.homeFilteredPublicUniversities else emptyList(),
                            homeFilteredPrivIntlUniversities = if (keepHomeResults) latest.homeFilteredPrivIntlUniversities else emptyList(),
                            homeFilteredThanas = if (keepHomeResults) latest.homeFilteredThanas else emptyList(),
                            homeFilteredPostOffices = if (keepHomeResults) latest.homeFilteredPostOffices else emptyList(),
                            homeFilteredFireStations = if (keepHomeResults) latest.homeFilteredFireStations else emptyList(),
                            homeSearchSuggestions = if (keepHomeResults) latest.homeSearchSuggestions else emptyList(),
                            homeRelatedServices = if (keepHomeResults) latest.homeRelatedServices else emptyList()
                        )
                    }
                    if (hasBase) {
                        mergedBaseFlow.value = merged
                    }
                }
        }
    }

    private fun observeSearchAndFilterPipelines() {
        // 1. Home global search pipeline (cancellable on Dispatchers.Default)
        viewModelScope.launch {
            combine(
                mergedBaseFlow.filterNotNull(),
                homeSearchQueryFlow
            ) { base, query -> base to query }
                .mapLatest { (base, query) ->
                    if (query.isBlank()) {
                        HomeSearchResultBundle(query = query)
                    } else {
                        withContext(Dispatchers.Default) {
                            computeHomeSearchResults(base, query)
                        }
                    }
                }
                .collect { result ->
                    _uiState.update { state ->
                        if (state.homeSearchQuery != result.query) state
                        else state.copy(
                            homeFilteredWebsites = result.websites,
                            homeFilteredForces = result.forces,
                            homeFilteredMinistries = result.ministries,
                            homeFilteredDepartmentUnits = result.departmentUnits,
                            homeFilteredDistricts = result.districts,
                            homeFilteredAdminUnits = result.adminUnits,
                            homeFilteredCitizenServices = result.citizenServices,
                            homeFilteredNagorikSeba = result.nagorikSeba,
                            homeFilteredHelplines = result.helplines,
                            homeFilteredOrgItems = result.orgItems,
                            homeFilteredHospitals = result.hospitals,
                            homeFilteredMfsServices = result.mfsServices,
                            homeFilteredMobileOperators = result.mobileOperators,
                            homeFilteredProfessionalInstitutes = result.professionalInstitutes,
                            homeFilteredTechnicalInstitutes = result.technicalInstitutes,
                            homeFilteredGovtTechnicalInstitutes = result.govtTechnicalInstitutes,
                            homeFilteredCollegeSchoolInstitutes = result.collegeSchoolInstitutes,
                            homeFilteredMadrasahInstitutes = result.madrasahInstitutes,
                            homeFilteredSchoolInstitutes = result.schoolInstitutes,
                            homeFilteredPublicUniversities = result.publicUniversities,
                            homeFilteredPrivIntlUniversities = result.privIntlUniversities,
                            homeFilteredThanas = result.thanas,
                            homeFilteredPostOffices = result.postOffices,
                            homeFilteredFireStations = result.fireStations,
                            homeSearchSuggestions = result.suggestions,
                            homeRelatedServices = result.relatedServices
                        )
                    }
                }
        }

        // 2. Directory / Offices filter pipeline
        viewModelScope.launch {
            combine(
                mergedBaseFlow.filterNotNull(),
                directoryFilterFlow
            ) { base, filterKey -> base to filterKey }
                .mapLatest { (base, filterKey) ->
                    withContext(Dispatchers.Default) {
                        computeDirectoryResults(base, filterKey)
                    }
                }
                .collect { result ->
                    _uiState.update { state ->
                        if (state.directorySearchQuery != result.key.query ||
                            state.selectedCategoryId != result.key.categoryId ||
                            state.sortOrder != result.key.sortOrder
                        ) {
                            state
                        } else {
                            state.copy(
                                directorySearchSuggestions = result.suggestions,
                                directoryRelatedServices = result.relatedServices,
                                directoryFilteredDepartmentGroups = result.departmentGroups,
                                directoryFilteredMinistries = result.ministries,
                                directoryFilteredWebsites = result.websites,
                                directoryFilteredDivisions = result.divisions
                            )
                        }
                    }
                }
        }

        // 3. Citizen services filter pipeline
        viewModelScope.launch {
            combine(
                mergedBaseFlow.filterNotNull(),
                citizenFilterFlow
            ) { base, (query, catId) -> Triple(base, query, catId) }
                .mapLatest { (base, query, catId) ->
                    withContext(Dispatchers.Default) {
                        Triple(query, catId, computeFilteredCitizenCategories(base, query, catId))
                    }
                }
                .collect { (query, catId, categories) ->
                    _uiState.update { state ->
                        if (state.citizenSearchQuery != query || state.selectedCitizenCategoryId != catId) {
                            state
                        } else {
                            state.copy(filteredCitizenCategories = categories)
                        }
                    }
                }
        }

        // 4. Helplines filter pipeline
        viewModelScope.launch {
            combine(
                mergedBaseFlow.filterNotNull(),
                helplineFilterFlow
            ) { base, (query, filter) -> Triple(base, query, filter) }
                .mapLatest { (base, query, filter) ->
                    withContext(Dispatchers.Default) {
                        Triple(query, filter, computeFilteredHelplines(base.helplines, query, filter))
                    }
                }
                .collect { (query, filter, helplines) ->
                    _uiState.update { state ->
                        if (state.helplineSearchQuery != query || state.selectedHelplineFilter != filter) {
                            state
                        } else {
                            state.copy(filteredHelplines = helplines)
                        }
                    }
                }
        }

        // 5. Saved search filter pipeline
        viewModelScope.launch {
            combine(
                mergedBaseFlow.filterNotNull(),
                savedSearchQueryFlow
            ) { base, query -> base to query }
                .mapLatest { (base, query) ->
                    withContext(Dispatchers.Default) {
                        Triple(
                            query,
                            computeSavedWebsites(base, query),
                            computeSavedDistricts(base, query)
                        )
                    }
                }
                .collect { (query, websites, districts) ->
                    _uiState.update { state ->
                        if (state.savedSearchQuery != query) state
                        else state.copy(
                            savedWebsites = websites,
                            savedDistricts = districts
                        )
                    }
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

        val popularWebsites = orderedSearchableWebsites.filter { it.popular }
        val allHomeOrgItems = (base.homeCatalog.orgCategories.flatMap { it.items } +
            base.homeCatalog.govtBanks +
            base.homeCatalog.lawJusticeGroups.flatMap { it.items }).distinctBy { it.id }
        val educationBoards = base.homeCatalog.orgCategories
            .firstOrNull { it.id == "org_education_board" }
            ?.items
            .orEmpty()
        val pinnedIdsSet = prefs.orderedPinnedIds.toSet()

        val initialState = current.copy(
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
            fireStationDirectory = base.fireStationDirectory,
            publicUniversityDirectory = base.publicUniversityDirectory,
            privateInternationalUniversityDirectory = base.privateInternationalUniversityDirectory,
            mfsServices = base.mfsServices,
            mobileOperatorsData = base.mobileOperatorsData,
            professionalInstitutes = base.professionalInstitutes,
            technicalInstitutes = base.technicalInstitutes,
            govtTechnicalInstitutes = base.govtTechnicalInstitutes,
            collegeSchoolInstitutes = base.collegeSchoolInstitutes,
            madrasahInstitutes = base.madrasahInstitutes,
            schoolInstitutes = base.schoolInstitutes,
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
            popularWebsites = popularWebsites,
            allHomeOrgItems = allHomeOrgItems,
            educationBoards = educationBoards,
            pinnedIdsSet = pinnedIdsSet
        )

        val pinnedEntries = buildPinnedServiceEntries(initialState)
        val totalSaved = allEditableWebsites
            .filter { it.id in prefs.bookmarks }
            .distinctBy { GovDirectoryRepository.normalizeUrlKey(it.url) }
            .size + mergedAllDistricts.count { it.id in prefs.bookmarks }

        val (citQuery, citCatId) = citizenFilterFlow.value
        val (helpQuery, helpFilter) = helplineFilterFlow.value
        val savedQuery = savedSearchQueryFlow.value
        val dirKey = directoryFilterFlow.value
        val dirResults = computeDirectoryResults(initialState, dirKey)

        return initialState.copy(
            pinnedServiceEntries = pinnedEntries,
            totalSavedCount = totalSaved,
            totalPinnedAndSavedCount = pinnedEntries.size + totalSaved,
            filteredCitizenCategories = computeFilteredCitizenCategories(initialState, citQuery, citCatId),
            filteredHelplines = computeFilteredHelplines(mergedHelplines, helpQuery, helpFilter),
            savedWebsites = computeSavedWebsites(initialState, savedQuery),
            savedDistricts = computeSavedDistricts(initialState, savedQuery),
            directorySearchSuggestions = dirResults.suggestions,
            directoryRelatedServices = dirResults.relatedServices,
            directoryFilteredDepartmentGroups = dirResults.departmentGroups,
            directoryFilteredMinistries = dirResults.ministries,
            directoryFilteredWebsites = dirResults.websites,
            directoryFilteredDivisions = dirResults.divisions
        )
    }

    private fun buildPinnedServiceEntries(state: GovBdUiState): List<PinnedServiceEntry> {
        val orderedPinnedIds = state.orderedPinnedIds
        if (orderedPinnedIds.isEmpty()) return emptyList()
        val orgMap = state.allHomeOrgItems.associateBy { it.id }
        val hospMap = state.medicalHospitals.associateBy { it.id }
        val pubUnivMap = state.publicUniversityDirectory?.categories
            ?.flatMap { it.items }
            ?.associateBy { it.id }
            .orEmpty()
        val privIntlUnivMap = state.privateInternationalUniversityDirectory?.categories
            ?.flatMap { it.items }
            ?.associateBy { it.id }
            .orEmpty()
        val mfsMap = state.mfsServices.associateBy { it.serviceId }
        val mobileOpMap = state.mobileOperatorsData?.operators?.associateBy { it.serviceId }.orEmpty()
        val profMap = state.professionalInstitutes.associateBy { it.id }
        val techMap = state.technicalInstitutes.associateBy { it.id }
        val govtTechMap = state.govtTechnicalInstitutes.associateBy { it.id }
        val collegeSchoolMap = state.collegeSchoolInstitutes.associateBy { it.id }
        val madrasahMap = state.madrasahInstitutes.associateBy { it.id }
        val schoolMap = state.schoolInstitutes.associateBy { it.id }
        val nagorikMap = GovDirectoryRepository.NAGORIK_SEBA_CATALOG.associateBy { it.id }
        val siteMap = state.allEditableWebsites.associateBy { it.id }
        val citMap = state.allCitizenServices.associateBy { it.id }
        val forceMap = state.forcesAgencies.associateBy { "force_${it.id}" }
        val minMap = state.ministriesDirectory.associateBy { it.id }
        val mgroupMap = state.ministryDepartmentGroups.associateBy { it.id }
        val deptMap = state.ministryDepartmentGroups.flatMap { it.departments }.associateBy { it.id }
        val distMap = state.allDistricts.associateBy { it.id }
        val admDivMap = state.bdAdminDirectory?.divisions?.associateBy { "adm_div_${it.id}" }.orEmpty()
        val admDistMap = state.bdAdminDirectory?.divisions
            ?.flatMap { div -> div.districts.map { d -> "adm_dist_${d.id}" to (div to d) } }
            ?.toMap().orEmpty()
        val admUpzMap = state.bdAdminDirectory?.divisions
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
            } ?: mfsMap[id]?.let { mfs ->
                PinnedServiceEntry(
                    id = mfs.serviceId,
                    titleBn = mfs.nameBn,
                    titleEn = mfs.nameEn,
                    subtitleBn = "${mfs.ussdCode} • হটলাইন ${mfs.contacts.hotline}",
                    subtitleEn = "${mfs.ussdCode} • Hotline ${mfs.contacts.hotline}",
                    url = mfs.contacts.website,
                    iconKey = "verified",
                    colorKey = "pink"
                )
            } ?: mobileOpMap[id]?.let { op ->
                PinnedServiceEntry(
                    id = op.serviceId,
                    titleBn = op.nameBn,
                    titleEn = op.nameEn,
                    subtitleBn = "${op.primaryUssd} • হটলাইন ${op.customerCare.hotline}",
                    subtitleEn = "${op.primaryUssd} • Hotline ${op.customerCare.hotline}",
                    url = op.primaryWebsite,
                    iconKey = "phone",
                    colorKey = "blue"
                )
            } ?: profMap[id]?.let { prof ->
                PinnedServiceEntry(
                    id = prof.id,
                    titleBn = prof.instituteName,
                    titleEn = prof.instituteName,
                    subtitleBn = "${prof.districtName}, ${prof.divisionName} • EIIN ${prof.eiinNo}",
                    subtitleEn = "${prof.districtName}, ${prof.divisionName} • EIIN ${prof.eiinNo}",
                    url = if (prof.email.contains("@")) "mailto:${prof.email}" else "",
                    iconKey = "school",
                    colorKey = "teal"
                )
            } ?: techMap[id]?.let { tech ->
                PinnedServiceEntry(
                    id = tech.id,
                    titleBn = tech.instituteName,
                    titleEn = tech.instituteName,
                    subtitleBn = "${tech.districtName}, ${tech.divisionName} • EIIN ${tech.eiinNo}",
                    subtitleEn = "${tech.districtName}, ${tech.divisionName} • EIIN ${tech.eiinNo}",
                    url = if (tech.email.contains("@")) "mailto:${tech.email}" else "",
                    iconKey = "school",
                    colorKey = "indigo"
                )
            } ?: govtTechMap[id]?.let { gtech ->
                PinnedServiceEntry(
                    id = gtech.id,
                    titleBn = gtech.instituteName,
                    titleEn = gtech.instituteName,
                    subtitleBn = "${gtech.districtName}, ${gtech.divisionName} • EIIN ${gtech.eiinNo}",
                    subtitleEn = "${gtech.districtName}, ${gtech.divisionName} • EIIN ${gtech.eiinNo}",
                    url = if (gtech.email.contains("@")) "mailto:${gtech.email}" else "",
                    iconKey = "school",
                    colorKey = "green"
                )
            } ?: collegeSchoolMap[id]?.let { cs ->
                PinnedServiceEntry(
                    id = cs.id,
                    titleBn = cs.instituteName,
                    titleEn = cs.instituteName,
                    subtitleBn = "${cs.districtName}, ${cs.divisionName} • EIIN ${cs.eiinNo}",
                    subtitleEn = "${cs.districtName}, ${cs.divisionName} • EIIN ${cs.eiinNo}",
                    url = if (cs.email.contains("@")) "mailto:${cs.email}" else "",
                    iconKey = "school",
                    colorKey = "blue"
                )
            } ?: madrasahMap[id]?.let { mad ->
                PinnedServiceEntry(
                    id = mad.id,
                    titleBn = mad.instituteName,
                    titleEn = mad.instituteName,
                    subtitleBn = "${mad.districtName}, ${mad.divisionName} • EIIN ${mad.eiinNo}",
                    subtitleEn = "${mad.districtName}, ${mad.divisionName} • EIIN ${mad.eiinNo}",
                    url = if (mad.email.contains("@")) "mailto:${mad.email}" else "",
                    iconKey = "school",
                    colorKey = "amber"
                )
            } ?: schoolMap[id]?.let { sch ->
                PinnedServiceEntry(
                    id = sch.id,
                    titleBn = sch.instituteName,
                    titleEn = sch.instituteName,
                    subtitleBn = "${sch.districtName}, ${sch.divisionName} • EIIN ${sch.eiinNo}",
                    subtitleEn = "${sch.districtName}, ${sch.divisionName} • EIIN ${sch.eiinNo}",
                    url = if (sch.email.contains("@")) "mailto:${sch.email}" else "",
                    iconKey = "school",
                    colorKey = "cyan"
                )
            } ?: nagorikMap[id]?.let { ns ->
                PinnedServiceEntry(
                    id = ns.id,
                    titleBn = ns.nameBn,
                    titleEn = ns.nameEn,
                    subtitleBn = ns.providerBn.ifBlank { ns.domainDisplay },
                    subtitleEn = ns.providerEn.ifBlank { ns.domainDisplay },
                    url = ns.url,
                    logoUrl = ns.logoUrl,
                    iconKey = if (ns.isPrivate) "public" else "verified",
                    colorKey = ns.topic.colorKey
                )
            }
        }
    }

    private fun computeHomeSearchResults(base: GovBdUiState, query: String): HomeSearchResultBundle {
        val typo = base.enableTypoTolerantSearch
        return HomeSearchResultBundle(
            query = query,
            websites = GovDirectoryRepository.rankSearchWebsites(base.allWebsites, query, typo),
            forces = base.forcesAgencies.filter {
                GovDirectoryRepository.matchesForceSearch(it, query, typo)
            },
            ministries = base.ministriesDirectory.filter {
                GovDirectoryRepository.matchesMinistrySearch(it, query)
            },
            departmentUnits = base.ministryDepartmentGroups.flatMap { it.departments }.filter {
                GovDirectoryRepository.matchesDepartmentUnitSearch(it, query)
            },
            districts = base.allDistricts.filter {
                GovDirectoryRepository.matchesDistrictSearch(it, query, typo)
            },
            adminUnits = GovDirectoryRepository.searchGlobalAdminUnits(base.bdAdminDirectory, query, limit = 36),
            citizenServices = base.allCitizenServices.filter {
                GovDirectoryRepository.matchesCitizenServiceSearch(it, query, typo)
            },
            nagorikSeba = GovDirectoryRepository.NAGORIK_SEBA_CATALOG.filter {
                GovDirectoryRepository.matchesNagorikSebaSearch(it, query, typo)
            },
            helplines = base.helplines.filter { GovDirectoryRepository.matchesHelplineSearch(it, query) },
            orgItems = GovDirectoryRepository.rankSearchHomeOrgItems(base.allHomeOrgItems, query, typo),
            hospitals = base.medicalHospitals.filter {
                GovDirectoryRepository.matchesHospitalSearch(it, query, typo)
            },
            mfsServices = base.mfsServices.filter {
                GovDirectoryRepository.matchesMfsSearch(it, query, typo)
            },
            mobileOperators = base.mobileOperatorsData?.operators.orEmpty().filter {
                GovDirectoryRepository.matchesMobileOperatorSearch(it, query, typo)
            },
            professionalInstitutes = base.professionalInstitutes.filter {
                GovDirectoryRepository.matchesProfessionalInstituteSearch(it, query, typo)
            },
            technicalInstitutes = base.technicalInstitutes.filter {
                GovDirectoryRepository.matchesTechnicalInstituteSearch(it, query, typo)
            },
            govtTechnicalInstitutes = base.govtTechnicalInstitutes.filter {
                GovDirectoryRepository.matchesGovtTechnicalInstituteSearch(it, query, typo)
            },
            collegeSchoolInstitutes = base.collegeSchoolInstitutes.filter {
                GovDirectoryRepository.matchesCollegeSchoolInstituteSearch(it, query, typo)
            },
            madrasahInstitutes = base.madrasahInstitutes.filter {
                GovDirectoryRepository.matchesMadrasahInstituteSearch(it, query, typo)
            },
            schoolInstitutes = GovDirectoryRepository.searchSchoolInstitutes(
                items = base.schoolInstitutes,
                rawQuery = query,
                enableTypoTolerance = typo
            ),
            publicUniversities = base.publicUniversityDirectory?.categories
                ?.flatMap { it.items }
                ?.filter {
                    GovDirectoryRepository.matchesPublicUniversitySearch(it, query, typo)
                }
                .orEmpty(),
            privIntlUniversities = base.privateInternationalUniversityDirectory?.categories
                ?.flatMap { it.items }
                ?.filter {
                    GovDirectoryRepository.matchesPrivateInternationalUniversitySearch(it, query, typo)
                }
                .orEmpty(),
            thanas = GovDirectoryRepository.searchGlobalThanas(base.thanaDirectory, query, limit = 30),
            postOffices = GovDirectoryRepository.searchGlobalPostOffices(base.postOfficeDirectory, query, limit = 30),
            fireStations = GovDirectoryRepository.searchGlobalFireStations(base.fireStationDirectory, query, limit = 30),
            suggestions = if (!base.enableLiveSuggestions) emptyList() else GovDirectoryRepository.buildSearchSuggestions(
                rawQuery = query,
                websites = base.allWebsites,
                districts = base.allDistricts,
                helplines = base.helplines,
                adminDirectory = base.bdAdminDirectory,
                customSuggestions = base.customSuggestions,
                forcesAgencies = base.forcesAgencies,
                ministries = base.ministriesDirectory,
                departmentGroups = base.ministryDepartmentGroups,
                citizenServices = base.allCitizenServices,
                homeOrgItems = base.allHomeOrgItems,
                isBangla = base.isBangla,
                enableTypoTolerance = typo,
                limit = 8,
                publicUniversityDirectory = base.publicUniversityDirectory,
                privateInternationalUniversityDirectory = base.privateInternationalUniversityDirectory,
                mfsServices = base.mfsServices,
                mobileOperators = base.mobileOperatorsData?.operators.orEmpty(),
                thanaDirectory = base.thanaDirectory,
                postOfficeDirectory = base.postOfficeDirectory,
                fireStationDirectory = base.fireStationDirectory,
                professionalInstitutes = base.professionalInstitutes,
                technicalInstitutes = base.technicalInstitutes,
                govtTechnicalInstitutes = base.govtTechnicalInstitutes,
                collegeSchoolInstitutes = base.collegeSchoolInstitutes,
                madrasahInstitutes = base.madrasahInstitutes,
                schoolInstitutes = base.schoolInstitutes
            ),
            relatedServices = GovDirectoryRepository.buildRelatedAndNearbyServices(
                rawQuery = query,
                websites = base.allWebsites,
                districts = base.allDistricts,
                helplines = base.helplines,
                adminDirectory = base.bdAdminDirectory,
                hospitals = base.medicalHospitals,
                thanaDirectory = base.thanaDirectory,
                postOfficeDirectory = base.postOfficeDirectory,
                fireStationDirectory = base.fireStationDirectory,
                schoolInstitutes = base.schoolInstitutes,
                isBangla = base.isBangla,
                limit = 8
            )
        )
    }

    private fun computeDirectoryResults(
        base: GovBdUiState,
        key: DirectoryFilterKey
    ): DirectorySearchResultBundle {
        val q = key.query
        val catId = key.categoryId
        val sort = key.sortOrder
        val typo = base.enableTypoTolerantSearch

        val suggestions = if (!base.enableLiveSuggestions || q.isBlank()) {
            emptyList()
        } else {
            GovDirectoryRepository.buildSearchSuggestions(
                rawQuery = q,
                websites = base.allWebsites,
                districts = base.allDistricts,
                helplines = emptyList(),
                adminDirectory = null,
                customSuggestions = base.customSuggestions,
                forcesAgencies = base.forcesAgencies,
                ministries = base.ministriesDirectory,
                departmentGroups = base.ministryDepartmentGroups,
                citizenServices = base.allCitizenServices,
                isBangla = base.isBangla,
                enableTypoTolerance = typo,
                limit = 6
            )
        }

        val related = if (q.isBlank()) {
            emptyList()
        } else {
            GovDirectoryRepository.buildRelatedAndNearbyServices(
                rawQuery = q,
                websites = base.allWebsites,
                districts = base.allDistricts,
                helplines = base.helplines,
                adminDirectory = base.bdAdminDirectory,
                hospitals = base.medicalHospitals,
                thanaDirectory = base.thanaDirectory,
                postOfficeDirectory = base.postOfficeDirectory,
                fireStationDirectory = base.fireStationDirectory,
                schoolInstitutes = base.schoolInstitutes,
                isBangla = base.isBangla,
                limit = 6
            )
        }

        val showMinistries = catId == GovBdUiState.CATEGORY_ALL ||
            catId == GovBdUiState.CATEGORY_MINISTRIES_DIVISIONS ||
            q.isNotBlank()

        val deptGroups = if (!showMinistries) {
            emptyList()
        } else if (q.isBlank()) {
            base.ministryDepartmentGroups
        } else {
            base.ministryDepartmentGroups.mapNotNull { group ->
                val parentMatches = group.ministryBn.contains(q, ignoreCase = true) ||
                    group.ministryEn.contains(q, ignoreCase = true) ||
                    group.url.contains(q, ignoreCase = true)
                val matchingDepts = if (parentMatches) group.departments
                else group.departments.filter {
                    GovDirectoryRepository.matchesDepartmentUnitSearch(it, q)
                }
                if (parentMatches || matchingDepts.isNotEmpty()) {
                    group.copy(departments = matchingDepts)
                } else null
            }
        }

        val ministries = if (!showMinistries) {
            emptyList()
        } else {
            val searched = if (q.isBlank()) base.ministriesDirectory
            else base.ministriesDirectory.filter { GovDirectoryRepository.matchesMinistrySearch(it, q) }
            when (sort) {
                PortalSortOrder.ALPHABETICAL -> searched.sortedBy { if (base.isBangla) it.nameBn else it.nameEn }
                else -> searched
            }
        }

        val websites = if (catId == GovBdUiState.CATEGORY_DIVISIONS || catId == GovBdUiState.CATEGORY_MINISTRIES_DIVISIONS) {
            emptyList()
        } else {
            val baseSites = when (catId) {
                GovBdUiState.CATEGORY_ALL -> base.allWebsites
                GovBdUiState.CATEGORY_OFFICES_ONLY -> base.categories.filter { it.isOfficeDirectory }.flatMap { it.websites }
                else -> base.categories.firstOrNull { it.id == catId }?.websites
                    ?: base.allWebsites.filter { it.categoryId == catId }
            }
            val searched = if (q.isBlank()) baseSites
            else GovDirectoryRepository.rankSearchWebsites(baseSites, q, typo)
            when (sort) {
                PortalSortOrder.DEFAULT -> searched
                PortalSortOrder.POPULAR_FIRST -> searched.sortedByDescending { it.popular }
                PortalSortOrder.ALPHABETICAL -> searched.sortedBy {
                    if (base.isBangla) it.titleBn else it.titleEn
                }
            }
        }

        val showDivisions = catId == GovBdUiState.CATEGORY_DIVISIONS ||
            (catId == GovBdUiState.CATEGORY_ALL && q.isNotBlank())
        val divisions = if (!showDivisions) {
            emptyList()
        } else if (q.isBlank()) {
            base.divisions
        } else {
            base.divisions.mapNotNull { div ->
                val divMatches = div.divisionEn.contains(q, ignoreCase = true) ||
                    div.divisionBn.contains(q, ignoreCase = true)
                val matchingDistricts = if (divMatches) div.districts
                else div.districts.filter {
                    GovDirectoryRepository.matchesDistrictSearch(it, q, typo)
                }
                if (divMatches || matchingDistricts.isNotEmpty()) {
                    div.copy(districts = matchingDistricts)
                } else null
            }
        }

        return DirectorySearchResultBundle(
            key = key,
            suggestions = suggestions,
            relatedServices = related,
            departmentGroups = deptGroups,
            ministries = ministries,
            websites = websites,
            divisions = divisions
        )
    }

    private fun computeFilteredCitizenCategories(
        base: GovBdUiState,
        query: String,
        selectedCategoryId: String
    ): List<CitizenServiceCategory> {
        val baseCats = when (selectedCategoryId) {
            GovBdUiState.CATEGORY_ALL -> base.citizenServiceCategories
            GovBdUiState.CATEGORY_CITIZEN_URGENT -> base.citizenServiceCategories.filter { it.urgent }
            else -> base.citizenServiceCategories.filter { it.id == selectedCategoryId }
        }
        if (query.isBlank()) return baseCats
        return baseCats.mapNotNull { cat ->
            val catMatches = cat.categoryBn.contains(query, ignoreCase = true) ||
                cat.categoryEn.contains(query, ignoreCase = true)
            val matchingServices = if (catMatches) cat.services
            else cat.services.filter {
                GovDirectoryRepository.matchesCitizenServiceSearch(it, query, base.enableTypoTolerantSearch)
            }
            if (matchingServices.isNotEmpty()) cat.copy(services = matchingServices) else null
        }
    }

    private fun computeFilteredHelplines(
        helplines: List<HelplineItem>,
        query: String,
        filter: HelplineFilter
    ): List<HelplineItem> {
        return helplines.filter { item ->
            val groupMatch = filter == HelplineFilter.ALL || item.filterGroup == filter
            val queryMatch = GovDirectoryRepository.matchesHelplineSearch(item, query)
            groupMatch && queryMatch
        }
    }

    private fun computeSavedWebsites(base: GovBdUiState, query: String): List<GovWebsite> {
        val saved = base.allEditableWebsites
            .filter { it.id in base.bookmarkedIds }
            .distinctBy { GovDirectoryRepository.normalizeUrlKey(it.url) }
        if (query.isBlank()) return saved
        return saved.filter {
            GovDirectoryRepository.matchesSearch(it, query, base.enableTypoTolerantSearch)
        }
    }

    private fun computeSavedDistricts(base: GovBdUiState, query: String): List<DistrictPortal> {
        val saved = base.allDistricts.filter { it.id in base.bookmarkedIds }
        if (query.isBlank()) return saved
        return saved.filter {
            GovDirectoryRepository.matchesDistrictSearch(it, query, base.enableTypoTolerantSearch)
        }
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
        _uiState.update { state ->
            if (query.isBlank()) {
                state.copy(
                    homeSearchQuery = query,
                    homeFilteredWebsites = emptyList(),
                    homeFilteredForces = emptyList(),
                    homeFilteredMinistries = emptyList(),
                    homeFilteredDepartmentUnits = emptyList(),
                    homeFilteredDistricts = emptyList(),
                    homeFilteredAdminUnits = emptyList(),
                    homeFilteredCitizenServices = emptyList(),
                    homeFilteredNagorikSeba = emptyList(),
                    homeFilteredHelplines = emptyList(),
                    homeFilteredOrgItems = emptyList(),
                    homeFilteredHospitals = emptyList(),
                    homeFilteredMfsServices = emptyList(),
                    homeFilteredMobileOperators = emptyList(),
                    homeFilteredProfessionalInstitutes = emptyList(),
                    homeFilteredTechnicalInstitutes = emptyList(),
                    homeFilteredGovtTechnicalInstitutes = emptyList(),
                    homeFilteredCollegeSchoolInstitutes = emptyList(),
                    homeFilteredMadrasahInstitutes = emptyList(),
                    homeFilteredSchoolInstitutes = emptyList(),
                    homeFilteredPublicUniversities = emptyList(),
                    homeFilteredPrivIntlUniversities = emptyList(),
                    homeFilteredThanas = emptyList(),
                    homeFilteredPostOffices = emptyList(),
                    homeFilteredFireStations = emptyList(),
                    homeSearchSuggestions = emptyList(),
                    homeRelatedServices = emptyList()
                )
            } else {
                state.copy(homeSearchQuery = query)
            }
        }
        homeSearchQueryFlow.value = query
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
        directoryFilterFlow.update { it.copy(query = query) }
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
        citizenFilterFlow.update { query to it.second }
    }

    fun selectCitizenCategory(categoryId: String) {
        _uiState.update { it.copy(selectedCitizenCategoryId = categoryId) }
        citizenFilterFlow.update { it.first to categoryId }
    }

    fun setSavedSearchQuery(query: String) {
        _uiState.update { it.copy(savedSearchQuery = query) }
        savedSearchQueryFlow.value = query
    }

    fun setHelplineSearchQuery(query: String) {
        _uiState.update { it.copy(helplineSearchQuery = query) }
        helplineFilterFlow.update { query to it.second }
    }

    fun selectCategory(categoryId: String) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
        directoryFilterFlow.update { it.copy(categoryId = categoryId) }
    }

    fun selectSavedFilter(filter: SavedFilter) {
        _uiState.update { it.copy(selectedSavedFilter = filter) }
    }

    fun selectHelplineFilter(filter: HelplineFilter) {
        _uiState.update { it.copy(selectedHelplineFilter = filter) }
        helplineFilterFlow.update { it.first to filter }
    }

    fun cycleSortOrder() {
        var nextOrder = PortalSortOrder.DEFAULT
        _uiState.update { state ->
            nextOrder = when (state.sortOrder) {
                PortalSortOrder.DEFAULT -> PortalSortOrder.POPULAR_FIRST
                PortalSortOrder.POPULAR_FIRST -> PortalSortOrder.ALPHABETICAL
                PortalSortOrder.ALPHABETICAL -> PortalSortOrder.DEFAULT
            }
            state.copy(sortOrder = nextOrder)
        }
        directoryFilterFlow.update { it.copy(sortOrder = nextOrder) }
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
            homeSearchQueryFlow.value = ""
            directoryFilterFlow.update { it.copy(query = "") }
            savedSearchQueryFlow.value = ""
            helplineFilterFlow.update { "" to it.second }
            _uiState.update {
                it.copy(
                    homeSearchQuery = "",
                    directorySearchQuery = "",
                    savedSearchQuery = "",
                    helplineSearchQuery = "",
                    adminSearchQuery = "",
                    homeFilteredWebsites = emptyList(),
                    homeFilteredForces = emptyList(),
                    homeFilteredMinistries = emptyList(),
                    homeFilteredDepartmentUnits = emptyList(),
                    homeFilteredDistricts = emptyList(),
                    homeFilteredAdminUnits = emptyList(),
                    homeFilteredCitizenServices = emptyList(),
                    homeFilteredNagorikSeba = emptyList(),
                    homeFilteredHelplines = emptyList(),
                    homeFilteredOrgItems = emptyList(),
                    homeFilteredHospitals = emptyList(),
                    homeFilteredMfsServices = emptyList(),
                    homeFilteredMobileOperators = emptyList(),
                    homeFilteredProfessionalInstitutes = emptyList(),
                    homeFilteredTechnicalInstitutes = emptyList(),
                    homeFilteredGovtTechnicalInstitutes = emptyList(),
                    homeFilteredCollegeSchoolInstitutes = emptyList(),
                    homeFilteredMadrasahInstitutes = emptyList(),
                    homeFilteredSchoolInstitutes = emptyList(),
                    homeFilteredPublicUniversities = emptyList(),
                    homeFilteredPrivIntlUniversities = emptyList(),
                    homeFilteredThanas = emptyList(),
                    homeFilteredPostOffices = emptyList(),
                    homeFilteredFireStations = emptyList(),
                    homeSearchSuggestions = emptyList(),
                    homeRelatedServices = emptyList()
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
