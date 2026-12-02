package com.example.model

data class AdminUnitPatch(
    val addedDivisions: List<BdDivisionAdmin> = emptyList(),
    val addedDistricts: Map<String, List<BdDistrictAdmin>> = emptyMap(),
    val addedUpazilas: Map<String, List<BdUpazilaAdmin>> = emptyMap(),
    val addedUnions: Map<String, List<String>> = emptyMap(),
    val upazilaOverrides: Map<String, BdUpazilaAdmin> = emptyMap()
)

data class AdminOrderPatch(
    val categoryOrder: List<String> = emptyList(),
    val websiteOrder: List<String> = emptyList(),
    val citizenCategoryOrder: List<String> = emptyList(),
    val citizenServiceOrder: List<String> = emptyList(),
    val forceOrder: List<Int> = emptyList(),
    val ministryOrder: List<String> = emptyList()
)

data class CustomSearchSuggestion(
    val id: String,
    val keyword: String,
    val titleEn: String,
    val titleBn: String,
    val subtitleEn: String,
    val subtitleBn: String,
    val targetUrl: String,
    val badgeEn: String = "Suggested",
    val badgeBn: String = "সাজেশন"
)

data class AppBrandingPatch(
    val appNameEn: String? = null,
    val appNameBn: String? = null,
    val taglineEn: String? = null,
    val taglineBn: String? = null,
    val disclaimerEn: String? = null,
    val disclaimerBn: String? = null,
    val primarySourceUrl: String? = null,
    val sourceDataDescBn: String? = null,
    val sourceDataDescEn: String? = null,
    val sourceDataRefBn: String? = null,
    val sourceDataRefEn: String? = null,
    val customAppLogoPath: String? = null,
    val customGovtSealPath: String? = null,
    val banglaFontKey: String? = null,
    val englishFontKey: String? = null
)

sealed interface SearchSuggestionTarget {
    data class OpenPortal(
        val title: String,
        val url: String,
        val itemId: String?,
        val website: GovWebsite? = null,
        val subtitle: String? = null
    ) : SearchSuggestionTarget

    data class ApplyQuery(val query: String) : SearchSuggestionTarget
    data class OpenHelpline(val number: String) : SearchSuggestionTarget
    data class OpenAdminLocation(
        val divisionId: String,
        val districtId: String? = null,
        val upazilaId: String? = null
    ) : SearchSuggestionTarget
}

data class SearchSuggestion(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val target: SearchSuggestionTarget
)

object AdminDeleteKeys {
    fun website(id: String) = "site:$id"
    fun category(id: String) = "cat:$id"
    fun districtPortal(id: String) = "distportal:$id"
    fun helpline(number: String) = "helpline:$number"
    fun suggestion(id: String) = "sug:$id"
    fun citizenService(id: String) = "citsvc:$id"
    fun citizenCategory(id: String) = "citcat:$id"
    fun force(id: Int) = "force:$id"
    fun ministry(id: String) = "min:$id"
    fun ministryGroup(id: String) = "mgrp:$id"
    fun bdDivision(id: String) = "bddiv:$id"
    fun bdDistrict(id: String) = "bddist:$id"
    fun bdUpazila(id: String) = "bdupz:$id"
    fun bdUnion(upazilaId: String, unionName: String) = "bdunion:$upazilaId:$unionName"
}
