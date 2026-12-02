package com.example.model

data class LogoPolicy(
    val ownLogoValue: String = "own_logo",
    val fallbackLogoValue: String = "bd_govt_logo",
    val rule: String = ""
)

data class AppInfo(
    val appName: String,
    val appNameBn: String = "স্মার্ট সেবা বিডি",
    val taglineEn: String = "All Govt Services at Your Fingertips",
    val taglineBn: String = "সকল সরকারি সেবা হাতের মুঠোয়",
    val isOfficialGovernmentApp: Boolean,
    val disclaimerEn: String,
    val disclaimerBn: String,
    val primarySource: String,
    val sourceDataDescBn: String = "বাংলাদেশ সরকারের বিভিন্ন সরকারি দপ্তর, অধিদপ্তর, মন্ত্রণালয় ও সরকারি প্রতিষ্ঠানের অফিসিয়াল তথ্য ও ওয়েবসাইটের ভিত্তিতে অ্যাপের তথ্য সংগ্রহ ও সাজানো হয়েছে।",
    val sourceDataDescEn: String = "Directory data is curated from publicly available official Bangladesh government ministries, directorates, divisions, and institutional portals.",
    val sourceDataRefBn: String = "অ্যাপের Department, Upazila এবং অন্যান্য সরকারি তথ্যের জন্য বাংলাদেশ সরকারের অফিসিয়াল ওয়েবসাইট ও সংশ্লিষ্ট সরকারি উৎস ব্যবহার করা হয়েছে। তথ্যের পরিবর্তন বা আপডেটের ক্ষেত্রে সংশ্লিষ্ট সরকারি ওয়েবসাইটকে মূল reference হিসেবে বিবেচনা করা হবে।",
    val sourceDataRefEn: String = "Official government websites and national portals serve as the primary reference for all departments, upazilas, and civic service updates.",
    val logoPolicy: LogoPolicy = LogoPolicy()
)

data class GovWebsite(
    val id: String,
    val categoryId: String,
    val categoryNameEn: String,
    val categoryNameBn: String,
    val titleEn: String,
    val titleBn: String,
    val description: String,
    val descriptionBn: String,
    val url: String,
    val keywords: List<String>,
    val popular: Boolean,
    val hasOwnLogo: Boolean,
    val logoType: String,
    val badgeText: String,
    val badgeTextBn: String,
    val authorityLabel: String,
    val authorityLabelBn: String,
    val isAmberAccent: Boolean = false
) {
    val domainDisplay: String
        get() = url
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
}

data class GovCategory(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val shortDescEn: String,
    val shortDescBn: String,
    val websites: List<GovWebsite>,
    val isAmberAccent: Boolean = false,
    val isOfficeDirectory: Boolean = false
)

data class DistrictPortal(
    val id: String,
    val divisionId: String,
    val divisionEn: String,
    val divisionBn: String,
    val nameEn: String,
    val nameBn: String,
    val url: String,
    val hasOwnLogo: Boolean = false,
    val logoType: String = "bd_govt_logo"
) {
    val domainDisplay: String
        get() = url
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
}

data class DivisionGroup(
    val id: String,
    val divisionEn: String,
    val divisionBn: String,
    val divisionUrl: String,
    val hasOwnLogo: Boolean = false,
    val logoType: String = "bd_govt_logo",
    val districts: List<DistrictPortal>
) {
    val domainDisplay: String
        get() = divisionUrl
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
}

data class GovDirectoryData(
    val appInfo: AppInfo,
    val categories: List<GovCategory>,
    val divisions: List<DivisionGroup>,
    val allWebsites: List<GovWebsite>,
    val allDistricts: List<DistrictPortal>
)

data class OfficesDirectoryData(
    val directoryNameEn: String,
    val directoryNameBn: String,
    val categories: List<GovCategory>,
    val allOffices: List<GovWebsite>,
    val totalCategories: Int,
    val totalOffices: Int
)

enum class HelplineFilter {
    ALL,
    EMERGENCY,
    CITIZEN_INFO,
    HEALTH_LEGAL
}

data class HelplineItem(
    val number: String,
    val titleBn: String,
    val titleEn: String,
    val ministryBn: String,
    val ministryEn: String,
    val descriptionBn: String,
    val descriptionEn: String,
    val badgeLeftBn: String,
    val badgeLeftEn: String,
    val badgeRightBn: String,
    val badgeRightEn: String,
    val footerInfoBn: String,
    val footerInfoEn: String,
    val ctaBn: String,
    val ctaEn: String,
    val filterGroup: HelplineFilter,
    val isHeroEmergency: Boolean = false,
    val isHeroCitizen: Boolean = false,
    val subTagsBn: List<String> = emptyList(),
    val subTagsEn: List<String> = emptyList(),
    val keywords: List<String> = emptyList()
)

data class CitizenTip(
    val titleEn: String,
    val titleBn: String,
    val bodyEn: String,
    val bodyBn: String,
    val targetUrl: String,
    val targetTitle: String
)

data class BdUpazilaAdmin(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val unions: List<String>,
    val url: String = ""
) {
    val unionCount: Int
        get() = unions.size

    val domainDisplay: String
        get() = url
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
}

data class BdDistrictAdmin(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val upazilas: List<BdUpazilaAdmin>
) {
    val upazilaCount: Int
        get() = upazilas.size

    val unionCount: Int
        get() = upazilas.sumOf { it.unions.size }
}

data class BdDivisionAdmin(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val districts: List<BdDistrictAdmin>
) {
    val districtCount: Int
        get() = districts.size

    val upazilaCount: Int
        get() = districts.sumOf { it.upazilas.size }

    val unionCount: Int
        get() = districts.sumOf { it.unionCount }
}

data class BdAdminDirectory(
    val countryEn: String,
    val countryBn: String,
    val totalDivisions: Int,
    val totalDistricts: Int,
    val totalUpazilas: Int,
    val totalUnionsListed: Int,
    val totalUnionsNational: Int = 4568,
    val officialSource: String = "https://bangladesh.gov.bd/",
    val divisions: List<BdDivisionAdmin>
)

enum class WebsiteLinkType(val labelBn: String, val labelEn: String) {
    OFFICIAL_WEBSITE("অফিসিয়াল ওয়েবসাইট", "Official Website"),
    GOVERNMENT_PORTAL("সরকারি পোর্টাল", "Government Portal"),
    DEPARTMENT_WEBSITE("দপ্তর ওয়েবসাইট", "Department Website"),
    SERVICE_PORTAL("সার্ভিস পোর্টাল", "Service Portal"),
    RECRUITMENT_JOIN("নিয়োগ ও যোগদান", "Recruitment / Join"),
    ONLINE_APPLICATION("অনলাইন আবেদন", "Online Application"),
    E_SERVICE("ই-সেবা", "E-Service"),
    INFORMATION_PORTAL("তথ্য পোর্টাল", "Information Portal"),
    EMERGENCY_SERVICE("জরুরি সেবা", "Emergency Service"),
    OTHER_OFFICIAL_LINK("অন্যান্য অফিসিয়াল লিংক", "Other Official Link");

    companion object {
        fun fromKey(raw: String): WebsiteLinkType = when (raw.trim().lowercase()) {
            "official_website", "official", "main" -> OFFICIAL_WEBSITE
            "government_portal", "portal", "govt_portal" -> GOVERNMENT_PORTAL
            "department_website", "department", "unit" -> DEPARTMENT_WEBSITE
            "service_portal", "service" -> SERVICE_PORTAL
            "recruitment_join", "recruitment", "join", "jobs" -> RECRUITMENT_JOIN
            "online_application", "application", "apply" -> ONLINE_APPLICATION
            "e_service", "eservice" -> E_SERVICE
            "information_portal", "info", "information" -> INFORMATION_PORTAL
            "emergency_service", "emergency" -> EMERGENCY_SERVICE
            else -> OTHER_OFFICIAL_LINK
        }
    }
}

data class OrganizationLink(
    val titleBn: String,
    val titleEn: String,
    val url: String,
    val type: WebsiteLinkType = WebsiteLinkType.OFFICIAL_WEBSITE
) {
    val domainDisplay: String
        get() = url
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
}

data class ForceAgencyItem(
    val id: Int,
    val categoryBn: String,
    val categoryEn: String,
    val nameBn: String,
    val nameEn: String,
    val summaryBn: String,
    val summaryEn: String,
    val website: String,
    val logoUrl: String,
    val cardImageUrl: String = "",
    val buttonLabelBn: String = "",
    val buttonLabelEn: String = "",
    val orderIndex: Int = 0,
    val links: List<OrganizationLink> = emptyList(),
    val relatedUnitIds: List<Int> = emptyList()
) {
    val domainDisplay: String
        get() = website
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
}

data class MinistryDirectoryItem(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val url: String,
    val orderIndex: Int = 0
) {
    val domainDisplay: String
        get() = url
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
}

data class DepartmentUnit(
    val id: String,
    val parentMinistryBn: String,
    val parentMinistryEn: String,
    val nameBn: String,
    val nameEn: String,
    val url: String
) {
    val domainDisplay: String
        get() = url
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
}

data class MinistryDepartmentGroup(
    val id: String,
    val ministryBn: String,
    val ministryEn: String,
    val url: String,
    val departments: List<DepartmentUnit>,
    val orderIndex: Int = 0
) {
    val domainDisplay: String
        get() = url
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
}

data class MinistriesDirectoryData(
    val ministries: List<MinistryDirectoryItem>,
    val ministryDepartmentGroups: List<MinistryDepartmentGroup>
)

data class CitizenServiceItem(
    val id: String,
    val categoryId: String,
    val categoryBn: String,
    val categoryEn: String,
    val nameBn: String,
    val nameEn: String,
    val departmentBn: String,
    val departmentEn: String,
    val url: String,
    val hotline: String = "",
    val buttonLabelBn: String = "",
    val buttonLabelEn: String = "",
    val orderIndex: Int = 0
) {
    val domainDisplay: String
        get() = url
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
}

data class CitizenServiceCategory(
    val id: String,
    val categoryBn: String,
    val categoryEn: String,
    val urgent: Boolean = false,
    val orderIndex: Int = 0,
    val services: List<CitizenServiceItem> = emptyList()
)

data class GlobalAdminSearchMatch(
    val id: String,
    val typeLabelEn: String,
    val typeLabelBn: String,
    val titleEn: String,
    val titleBn: String,
    val subtitleEn: String,
    val subtitleBn: String,
    val divisionId: String,
    val districtId: String? = null,
    val upazilaId: String? = null,
    val url: String? = null
)

data class HomeOrgSubItem(
    val nameBn: String,
    val nameEn: String,
    val url: String
) {
    val domainDisplay: String
        get() = url
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
}

data class HomeOrgItem(
    val id: String,
    val categoryId: String,
    val nameBn: String,
    val nameEn: String,
    val descBn: String,
    val descEn: String,
    val url: String,
    val logoUrl: String = "",
    val badgeBn: String = "",
    val badgeEn: String = "",
    val hotline: String = "",
    val keywords: List<String> = emptyList(),
    val subItems: List<HomeOrgSubItem> = emptyList(),
    val links: List<OrganizationLink> = emptyList()
) {
    val domainDisplay: String
        get() = url
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
}

data class HomeOrgCategory(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val totalCount: Int,
    val colorKey: String,
    val iconKey: String,
    val items: List<HomeOrgItem>
)

data class HomeDirectoryCatalog(
    val orgCategories: List<HomeOrgCategory>,
    val govtBanks: List<HomeOrgItem>,
    val lawJusticeGroups: List<HomeOrgCategory>
)

data class PinnedServiceEntry(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val subtitleBn: String,
    val subtitleEn: String,
    val url: String,
    val logoUrl: String = "",
    val iconKey: String = "star",
    val colorKey: String = "blue",
    val categoryId: String? = null
)

