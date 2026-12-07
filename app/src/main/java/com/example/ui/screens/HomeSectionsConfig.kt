package com.example.ui.screens

import com.example.model.CitizenServiceCategory
import com.example.model.ForceAgencyItem
import com.example.model.HomeOrgItem
import com.example.ui.GovBdUiState

data class HomeTileSpec(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val countTextBn: String? = null,
    val countTextEn: String? = null,
    val subtitleBn: String? = null,
    val subtitleEn: String? = null,
    val portalUrl: String? = null,
    val colorKey: String,
    val iconKey: String,
    val onClick: () -> Unit
)

data class PopularPortalSpec(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val descBn: String,
    val descEn: String,
    val url: String,
    val colorKey: String,
    val iconKey: String
) {
    val domainDisplay: String
        get() = url
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
}

data class CitizenShortcutSpec(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val subtitleBn: String,
    val subtitleEn: String,
    val url: String? = null,
    val citizenCategoryId: String? = null,
    val colorKey: String,
    val iconKey: String
)

object HomeSectionDataBuilder {

    fun filterOrgItems(items: List<HomeOrgItem>, keywords: List<String>): List<HomeOrgItem> {
        if (keywords.isEmpty()) return emptyList()
        return items.filter { item ->
            val blob = "${item.id} ${item.nameBn} ${item.nameEn} ${item.descBn} ${item.descEn} ${item.keywords.joinToString(" ")}".lowercase()
            keywords.any { blob.contains(it.lowercase()) }
        }.distinctBy { it.id }
    }

    fun fromForces(forces: List<ForceAgencyItem>, catKeyword: String): List<HomeOrgItem> =
        forces.filter {
            it.categoryBn.contains(catKeyword, true) || it.categoryEn.contains(catKeyword, true)
        }.map { f ->
            HomeOrgItem(
                id = "force_${f.id}",
                categoryId = "forces",
                nameBn = f.nameBn,
                nameEn = f.nameEn,
                descBn = f.summaryBn,
                descEn = f.summaryEn,
                url = f.website,
                logoUrl = f.logoUrl
            )
        }

    fun fromCitizenCategory(cat: CitizenServiceCategory): List<HomeOrgItem> =
        cat.services.map { s ->
            HomeOrgItem(
                id = s.id,
                categoryId = s.categoryId,
                nameBn = s.nameBn,
                nameEn = s.nameEn,
                descBn = s.departmentBn,
                descEn = s.departmentEn,
                url = s.url,
                logoUrl = s.logoUrl,
                hotline = s.hotline
            )
        }

    fun buildCuratedTarget(
        id: String,
        titleBn: String,
        titleEn: String,
        subtitleBn: String,
        subtitleEn: String,
        colorKey: String,
        iconKey: String,
        uiState: GovBdUiState,
        orgKeywords: List<String>,
        websiteCategoryIds: List<String> = emptyList(),
        citizenCategoryIds: List<String> = emptyList(),
        ministryKeywords: List<String> = emptyList()
    ): CategoryDetailTarget.CuratedSection {
        val orgMatches = filterOrgItems(uiState.allHomeOrgItems, orgKeywords)
        val siteMatches = uiState.allWebsites
            .filter { w ->
                w.categoryId in websiteCategoryIds ||
                    orgKeywords.any { k ->
                        w.titleEn.contains(k, true) || w.titleBn.contains(k, true) || w.url.contains(k, true)
                    }
            }
            .map { w ->
                HomeOrgItem(
                    id = w.id,
                    categoryId = w.categoryId,
                    nameBn = w.titleBn,
                    nameEn = w.titleEn,
                    descBn = w.descriptionBn,
                    descEn = w.description,
                    url = w.url
                )
            }
        val citMatches = uiState.citizenServiceCategories
            .filter { it.id in citizenCategoryIds }
            .flatMap { fromCitizenCategory(it) }
        val minMatches = uiState.ministriesDirectory
            .filter { m ->
                ministryKeywords.any { k -> m.nameEn.contains(k, true) || m.nameBn.contains(k, true) }
            }
            .map { m ->
                HomeOrgItem(
                    id = m.id,
                    categoryId = "ministries",
                    nameBn = m.nameBn,
                    nameEn = m.nameEn,
                    descBn = "বাংলাদেশ সরকার • মন্ত্রণালয় ও বিভাগ",
                    descEn = "Government of Bangladesh • Ministry Portal",
                    url = m.url
                )
            }

        val combined = (orgMatches + citMatches + minMatches + siteMatches)
            .distinctBy { it.url.trimEnd('/').lowercase() }

        return CategoryDetailTarget.CuratedSection(
            id = id,
            titleBn = titleBn,
            titleEn = titleEn,
            subtitleBn = subtitleBn,
            subtitleEn = subtitleEn,
            colorKey = colorKey,
            iconKey = iconKey,
            items = combined
        )
    }

    fun selectPrimaryForces(forces: List<ForceAgencyItem>): List<ForceAgencyItem> {
        val coreIds = listOf(7, 1, 2, 3, 4, 5, 6)
        val matched = coreIds.mapNotNull { id -> forces.firstOrNull { it.id == id } }
        return if (matched.isNotEmpty()) matched else forces.take(7)
    }

    fun selectHomePreviewForces(forces: List<ForceAgencyItem>): List<ForceAgencyItem> {
        // Bangladesh Police, Bangladesh Army, Bangladesh Navy, Bangladesh Air Force
        val previewIds = listOf(7, 1, 2, 3)
        val matched = previewIds.mapNotNull { id -> forces.firstOrNull { it.id == id } }
        return if (matched.isNotEmpty()) matched else forces.take(4)
    }

    fun selectHomePreviewBanks(banks: List<HomeOrgItem>): List<HomeOrgItem> {
        val keyBankIds = listOf(
            "bank_bb",
            "bank_sonali",
            "bank_janata",
            "bank_agrani",
            "bank_rupali",
            "bank_krishi"
        )
        val matched = keyBankIds.mapNotNull { id -> banks.firstOrNull { it.id == id } }
        return if (matched.isNotEmpty()) matched else banks.take(6)
    }

    fun selectPoliceAndLawUnits(forces: List<ForceAgencyItem>): List<ForceAgencyItem> {
        val unitIds = listOf(13, 16, 9, 10, 12, 8, 17, 11)
        val matched = unitIds.mapNotNull { id -> forces.firstOrNull { it.id == id } }
        return if (matched.isNotEmpty()) matched else forces.filter { it.categoryEn.contains("Police", true) }.take(8)
    }

    fun buildCitizenQuickShortcuts(): List<CitizenShortcutSpec> = listOf(
        CitizenShortcutSpec(
            id = "cit_nid",
            titleBn = "এনআইডি (NID সেবা)",
            titleEn = "NID Service",
            subtitleBn = "ভোটার ও জাতীয় পরিচয়পত্র",
            subtitleEn = "Voter & National ID",
            url = "https://services.nidw.gov.bd",
            colorKey = "blue",
            iconKey = "verified_user"
        ),
        CitizenShortcutSpec(
            id = "cit_bdris",
            titleBn = "জন্ম নিবন্ধন (BDRIS)",
            titleEn = "Birth Reg (BDRIS)",
            subtitleBn = "জন্ম ও মৃত্যু নিবন্ধন",
            subtitleEn = "Birth & Death Registry",
            url = "https://bdris.gov.bd",
            colorKey = "teal",
            iconKey = "groups"
        ),
        CitizenShortcutSpec(
            id = "cit_passport",
            titleBn = "ই-পাসপোর্ট",
            titleEn = "e-Passport",
            subtitleBn = "আবেদন ও স্ট্যাটাস চেক",
            subtitleEn = "Application & Status",
            url = "https://epassport.gov.bd",
            colorKey = "indigo",
            iconKey = "assignment"
        ),
        CitizenShortcutSpec(
            id = "cit_pcc",
            titleBn = "পুলিশ ক্লিয়ারেন্স",
            titleEn = "Police Clearance",
            subtitleBn = "অনলাইন পুলিশ ক্লিয়ারেন্স",
            subtitleEn = "Online PCC Portal",
            url = "https://pcc.police.gov.bd",
            colorKey = "cyan",
            iconKey = "security"
        ),
        CitizenShortcutSpec(
            id = "cit_land",
            titleBn = "ভূমিসেবা / ই-পর্চা",
            titleEn = "Land / e-Porcha",
            subtitleBn = "নামজারি, খতিয়ান ও কর",
            subtitleEn = "Mutation & Land Tax",
            url = "https://land.gov.bd",
            colorKey = "green",
            iconKey = "public"
        ),
        CitizenShortcutSpec(
            id = "cit_jobs",
            titleBn = "সরকারি চাকরি",
            titleEn = "Govt Jobs",
            subtitleBn = "টেলিটক অলজবস পোর্টাল",
            subtitleEn = "AllJobs Teletalk",
            url = "https://alljobs.teletalk.com.bd",
            colorKey = "amber",
            iconKey = "business"
        ),
        CitizenShortcutSpec(
            id = "cit_results",
            titleBn = "শিক্ষা ও ফলাফল",
            titleEn = "Education Results",
            subtitleBn = "বোর্ড পরীক্ষার ফলাফল",
            subtitleEn = "Board Exam Results",
            url = "https://educationboardresults.gov.bd",
            colorKey = "purple",
            iconKey = "school"
        ),
        CitizenShortcutSpec(
            id = "cit_health",
            titleBn = "স্বাস্থ্য বাতায়ন",
            titleEn = "Shastho Batayon",
            subtitleBn = "স্বাস্থ্য ও ১৬২৬৩ তথ্য",
            subtitleEn = "Health & 16263 Portal",
            url = "https://16263.dghs.gov.bd",
            colorKey = "pink",
            iconKey = "health"
        ),
        CitizenShortcutSpec(
            id = "cit_utility",
            titleBn = "বিদ্যুৎ, গ্যাস ও পানি",
            titleEn = "Power, Gas & Water",
            subtitleBn = "বিল ও ইউটিলিটি সেবা",
            subtitleEn = "Utility Bill Portals",
            citizenCategoryId = "utility_bills",
            colorKey = "amber",
            iconKey = "energy"
        ),
        CitizenShortcutSpec(
            id = "cit_tax",
            titleBn = "কর ও ই-রিটার্ন",
            titleEn = "Tax & e-Return",
            subtitleBn = "ই-টিন ও আয়কর দাখিল",
            subtitleEn = "e-TIN & Income Tax",
            url = "https://etaxnbr.gov.bd",
            colorKey = "orange",
            iconKey = "balance"
        ),
        CitizenShortcutSpec(
            id = "cit_social",
            titleBn = "সামাজিক নিরাপত্তা",
            titleEn = "Social Safety Net",
            subtitleBn = "ভাতা, পেনশন ও সহায়তা",
            subtitleEn = "Allowances & Pensions",
            citizenCategoryId = "social_safety",
            colorKey = "teal",
            iconKey = "volunteer"
        ),
        CitizenShortcutSpec(
            id = "cit_probashi",
            titleBn = "প্রবাসী ও কর্মসংস্থান",
            titleEn = "Expatriate & BMET",
            subtitleBn = "বিএমইটি ও আমি প্রবাসী",
            subtitleEn = "BMET & Ami Probashi",
            citizenCategoryId = "expatriate_services",
            colorKey = "blue",
            iconKey = "public"
        )
    )

    fun buildPopularPortalRows(): List<PopularPortalSpec> = listOf(
        PopularPortalSpec(
            id = "pop_mygov",
            titleBn = "মাইগভ (myGov) সেবা পোর্টাল",
            titleEn = "myGov Unified Portal",
            descBn = "সকল সরকারি ই-সেবার সমন্বিত নাগরিক প্ল্যাটফর্ম",
            descEn = "Unified national government e-service platform",
            url = "https://mygov.bd",
            colorKey = "blue",
            iconKey = "apps"
        ),
        PopularPortalSpec(
            id = "pop_nid",
            titleBn = "জাতীয় পরিচয়পত্র সেবা (NID)",
            titleEn = "NID Application Portal",
            descBn = "এনআইডি সংশোধন, কার্ড ডাউনলোড ও তথ্য যাচাই",
            descEn = "National ID correction, card download & status",
            url = "https://services.nidw.gov.bd",
            colorKey = "blue",
            iconKey = "verified_user"
        ),
        PopularPortalSpec(
            id = "pop_passport",
            titleBn = "বাংলাদেশ ই-পাসপোর্ট পোর্টাল",
            titleEn = "Bangladesh e-Passport",
            descBn = "অনলাইন পাসপোর্ট আবেদন ও অবস্থা যাচাই",
            descEn = "Online passport application & status check",
            url = "https://epassport.gov.bd",
            colorKey = "indigo",
            iconKey = "assignment"
        ),
        PopularPortalSpec(
            id = "pop_bdris",
            titleBn = "জন্ম ও মৃত্যু নিবন্ধন (BDRIS)",
            titleEn = "Birth & Death Registration",
            descBn = "অনলাইন জন্ম নিবন্ধন আবেদন, সংশোধন ও যাচাই",
            descEn = "Online birth certificate application & verify",
            url = "https://bdris.gov.bd",
            colorKey = "teal",
            iconKey = "groups"
        ),
        PopularPortalSpec(
            id = "pop_land",
            titleBn = "স্মার্ট ভূমিসেবা (Land Portal)",
            titleEn = "Smart Land Portal",
            descBn = "ই-নামজারি, খতিয়ান, ই-পর্চা ও ভূমি উন্নয়ন কর",
            descEn = "e-Mutation, e-Porcha & Land Development Tax",
            url = "https://land.gov.bd",
            colorKey = "green",
            iconKey = "public"
        ),
        PopularPortalSpec(
            id = "pop_police",
            titleBn = "অনলাইন পুলিশ ক্লিয়ারেন্স",
            titleEn = "Online Police Clearance",
            descBn = "বিদেশ গমন ও চাকরির জন্য পুলিশ ক্লিয়ারেন্স",
            descEn = "Police clearance certificate application",
            url = "https://pcc.police.gov.bd",
            colorKey = "cyan",
            iconKey = "security"
        ),
        PopularPortalSpec(
            id = "pop_result",
            titleBn = "শিক্ষা বোর্ড ফলাফল পোর্টাল",
            titleEn = "Education Board Results",
            descBn = "এসএসসি, এইচএসসি ও সমমান পরীক্ষার ফলাফল",
            descEn = "SSC, HSC & equivalent public exam results",
            url = "https://educationboardresults.gov.bd",
            colorKey = "purple",
            iconKey = "school"
        ),
        PopularPortalSpec(
            id = "pop_rail",
            titleBn = "বাংলাদেশ রেলওয়ে ই-টিকিট",
            titleEn = "Bangladesh Railway e-Ticket",
            descBn = "অনলাইন ট্রেন টিকিট বুকিং ও সময়সূচি",
            descEn = "Official online railway ticket & schedule",
            url = "https://eticket.railway.gov.bd",
            colorKey = "green",
            iconKey = "transport"
        )
    )
}
