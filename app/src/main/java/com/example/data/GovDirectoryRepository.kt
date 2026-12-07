package com.example.data

import android.content.Context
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
import com.example.model.HomeOrgSubItem
import com.example.model.LogoPolicy
import com.example.model.MedicalHospitalItem
import com.example.model.MinistriesDirectoryData
import com.example.model.MinistryDepartmentGroup
import com.example.model.MinistryDirectoryItem
import com.example.model.OfficesDirectoryData
import com.example.model.OrganizationLink
import com.example.model.DistrictPoliceGroup
import com.example.model.DivisionPoliceGroup
import com.example.model.MetropolitanPoliceUnit
import com.example.model.PostOfficeDirectoryData
import com.example.model.PostOfficeItem
import com.example.model.PostalDistrictGroup
import com.example.model.PostalDivisionGroup
import com.example.model.PostalUpazilaGroup
import com.example.model.PublicUniversityCategoryGroup
import com.example.model.PublicUniversityDirectoryData
import com.example.model.PublicUniversityItem
import com.example.model.PrivateInternationalUniversityCategoryGroup
import com.example.model.PrivateInternationalUniversityDirectoryData
import com.example.model.PrivateInternationalUniversityItem
import com.example.model.SearchSuggestion
import com.example.model.SearchSuggestionTarget
import com.example.model.ThanaDirectoryData
import com.example.model.ThanaStationItem
import com.example.model.WebsiteLinkType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.min

class GovDirectoryRepository(private val context: Context) {

    suspend fun loadDirectoryData(): GovDirectoryData = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("govbd_websites.json")
            .bufferedReader()
            .use { it.readText() }

        val root = JSONObject(jsonText)
        val appInfoObj = root.getJSONObject("app_info")
        val logoPolicyObj = appInfoObj.optJSONObject("logo_policy")
        val logoPolicy = LogoPolicy(
            ownLogoValue = logoPolicyObj?.optString("own_logo_value", "own_logo") ?: "own_logo",
            fallbackLogoValue = logoPolicyObj?.optString("fallback_logo_value", "bd_govt_logo") ?: "bd_govt_logo",
            rule = logoPolicyObj?.optString("rule", "") ?: ""
        )
        val appInfo = AppInfo(
            appName = appInfoObj.getString("app_name"),
            isOfficialGovernmentApp = appInfoObj.getBoolean("is_official_government_app"),
            disclaimerEn = appInfoObj.getString("disclaimer_en"),
            disclaimerBn = appInfoObj.getString("disclaimer_bn"),
            primarySource = appInfoObj.getString("primary_source"),
            logoPolicy = logoPolicy
        )

        val categoriesArray = root.getJSONArray("categories")
        val categories = mutableListOf<GovCategory>()
        val allWebsites = mutableListOf<GovWebsite>()

        for (i in 0 until categoriesArray.length()) {
            val catObj = categoriesArray.getJSONObject(i)
            val catId = catObj.getString("id")
            val catNameEn = catObj.getString("name_en")
            val catNameBn = catObj.getString("name_bn")
            val websitesArray = catObj.getJSONArray("websites")
            val websites = mutableListOf<GovWebsite>()

            for (j in 0 until websitesArray.length()) {
                val siteObj = websitesArray.getJSONObject(j)
                val siteId = siteObj.getString("id")
                val keywordsArr = siteObj.getJSONArray("keywords")
                val keywords = buildList {
                    for (k in 0 until keywordsArr.length()) {
                        add(keywordsArr.getString(k))
                    }
                }
                val hasOwnLogo = siteObj.optBoolean("has_own_logo", false)
                val logoType = siteObj.optString(
                    "logo_type",
                    if (hasOwnLogo) logoPolicy.ownLogoValue else logoPolicy.fallbackLogoValue
                )
                val meta = siteDisplayMetadata(siteId, catNameEn, catNameBn)
                val website = GovWebsite(
                    id = siteId,
                    categoryId = catId,
                    categoryNameEn = catNameEn,
                    categoryNameBn = catNameBn,
                    titleEn = siteObj.getString("title_en"),
                    titleBn = siteObj.getString("title_bn"),
                    description = siteObj.getString("description"),
                    descriptionBn = meta.descriptionBn ?: siteObj.getString("title_bn"),
                    url = siteObj.getString("url"),
                    keywords = keywords,
                    popular = siteObj.optBoolean("popular", false),
                    hasOwnLogo = hasOwnLogo,
                    logoType = logoType,
                    badgeText = meta.badgeEn,
                    badgeTextBn = meta.badgeBn,
                    authorityLabel = meta.authorityEn,
                    authorityLabelBn = meta.authorityBn,
                    isAmberAccent = meta.isAmber
                )
                websites.add(website)
                allWebsites.add(website)
            }

            val catSummary = categoryShortSummary(catId)
            categories.add(
                GovCategory(
                    id = catId,
                    nameEn = catNameEn,
                    nameBn = catNameBn,
                    shortDescEn = catSummary.first,
                    shortDescBn = catSummary.second,
                    websites = websites,
                    isAmberAccent = i % 2 == 1,
                    isOfficeDirectory = false
                )
            )
        }

        val divisionsArray = root.getJSONArray("divisions_and_districts")
        val divisions = mutableListOf<DivisionGroup>()
        val allDistricts = mutableListOf<DistrictPortal>()

        for (i in 0 until divisionsArray.length()) {
            val divObj = divisionsArray.getJSONObject(i)
            val divEn = divObj.getString("division_en")
            val divBn = divObj.getString("division_bn")
            val divUrl = divObj.getString("division_url")
            val divHasOwnLogo = divObj.optBoolean("has_own_logo", false)
            val divLogoType = divObj.optString("logo_type", logoPolicy.fallbackLogoValue)
            val divId = "div_${divEn.lowercase().replace(" ", "_")}"
            val districtsArr = divObj.getJSONArray("districts")
            val districts = mutableListOf<DistrictPortal>()

            for (d in 0 until districtsArr.length()) {
                val distObj = districtsArr.getJSONObject(d)
                val nameEn = distObj.getString("name_en")
                val nameBn = distObj.getString("name_bn")
                val url = distObj.getString("url")
                val distHasOwnLogo = distObj.optBoolean("has_own_logo", false)
                val distLogoType = distObj.optString("logo_type", logoPolicy.fallbackLogoValue)
                val distPortal = DistrictPortal(
                    id = "dist_${nameEn.lowercase().replace(" ", "_").replace("'", "")}",
                    divisionId = divId,
                    divisionEn = divEn,
                    divisionBn = divBn,
                    nameEn = nameEn,
                    nameBn = nameBn,
                    url = url,
                    hasOwnLogo = distHasOwnLogo,
                    logoType = distLogoType
                )
                districts.add(distPortal)
                allDistricts.add(distPortal)
            }

            divisions.add(
                DivisionGroup(
                    id = divId,
                    divisionEn = divEn,
                    divisionBn = divBn,
                    divisionUrl = divUrl,
                    hasOwnLogo = divHasOwnLogo,
                    logoType = divLogoType,
                    districts = districts
                )
            )
        }

        GovDirectoryData(
            appInfo = appInfo,
            categories = categories,
            divisions = divisions,
            allWebsites = allWebsites,
            allDistricts = allDistricts
        )
    }

    suspend fun loadOfficesDirectory(): OfficesDirectoryData = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("bangladesh_govt_offices_directory.json")
            .bufferedReader()
            .use { it.readText() }

        val root = JSONObject(jsonText)
        val categoriesArr = root.getJSONArray("categories")
        val categories = mutableListOf<GovCategory>()
        val allOffices = mutableListOf<GovWebsite>()

        for (i in 0 until categoriesArr.length()) {
            val catObj = categoriesArr.getJSONObject(i)
            val rawCatId = catObj.getString("id")
            val catId = "office_$rawCatId"
            val catNameEn = catObj.getString("category")
            val catNameBn = catObj.getString("category_bn")
            val itemsArr = catObj.getJSONArray("items")
            val websites = mutableListOf<GovWebsite>()

            for (j in 0 until itemsArr.length()) {
                val itemObj = itemsArr.getJSONObject(j)
                val nameEn = itemObj.getString("name")
                val nameBn = itemObj.getString("name_bn")
                val url = itemObj.getString("url")
                val slug = nameEn.lowercase()
                    .replace(Regex("[^a-z0-9]+"), "_")
                    .trim('_')
                    .take(28)
                val siteId = "office_${rawCatId}_${j}_$slug"
                val derivedKeywords = deriveOfficeKeywords(nameEn, nameBn, catNameEn, catNameBn, url)

                val officeSite = GovWebsite(
                    id = siteId,
                    categoryId = catId,
                    categoryNameEn = catNameEn,
                    categoryNameBn = catNameBn,
                    titleEn = nameEn,
                    titleBn = nameBn,
                    description = "Official portal of $nameEn under $catNameEn.",
                    descriptionBn = "$catNameBn বিভাগের অধীনস্থ $nameBn-এর অফিসিয়াল পোর্টাল।",
                    url = url,
                    keywords = derivedKeywords,
                    popular = false,
                    hasOwnLogo = false,
                    logoType = "bd_govt_logo",
                    badgeText = "Official Office",
                    badgeTextBn = "সরকারি দপ্তর",
                    authorityLabel = catNameEn,
                    authorityLabelBn = catNameBn,
                    isAmberAccent = i % 2 == 1
                )
                websites.add(officeSite)
                allOffices.add(officeSite)
            }

            val shortDesc = officeCategorySummary(rawCatId, websites.size)
            categories.add(
                GovCategory(
                    id = catId,
                    nameEn = catNameEn,
                    nameBn = catNameBn,
                    shortDescEn = shortDesc.first,
                    shortDescBn = shortDesc.second,
                    websites = websites,
                    isAmberAccent = i % 2 == 1,
                    isOfficeDirectory = true
                )
            )
        }

        OfficesDirectoryData(
            directoryNameEn = root.optString("directory_name", "Bangladesh Government Websites Directory"),
            directoryNameBn = root.optString("directory_name_bn", "বাংলাদেশ সরকারি ওয়েবসাইট ডিরেক্টরি"),
            categories = categories,
            allOffices = allOffices,
            totalCategories = root.optInt("total_categories", categories.size),
            totalOffices = root.optInt("total_offices", allOffices.size)
        )
    }

    suspend fun loadBdAdminDirectory(): BdAdminDirectory = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("bangladesh_admin_units.json")
            .bufferedReader()
            .use { it.readText() }

        val root = JSONObject(jsonText)
        val divisionsArray = root.getJSONArray("divisions")
        val divisions = mutableListOf<BdDivisionAdmin>()

        for (i in 0 until divisionsArray.length()) {
            val divObj = divisionsArray.getJSONObject(i)
            val divId = divObj.getString("id")
            val divNameEn = divObj.getString("name")
            val divNameBn = divObj.getString("name_bn")
            val districtsArr = divObj.getJSONArray("districts")
            val districts = mutableListOf<BdDistrictAdmin>()

            for (d in 0 until districtsArr.length()) {
                val distObj = districtsArr.getJSONObject(d)
                val distId = distObj.getString("id")
                val distNameEn = distObj.getString("name")
                val distNameBn = distObj.getString("name_bn")
                val upazilasArr = distObj.getJSONArray("upazilas")
                val upazilas = mutableListOf<BdUpazilaAdmin>()

                for (u in 0 until upazilasArr.length()) {
                    val upzObj = upazilasArr.getJSONObject(u)
                    val upzNameEn = upzObj.getString("name")
                    val upzNameBn = upzObj.getString("name_bn")
                    val upzUrl = upzObj.optString("url", "")
                    val unionsArr = upzObj.getJSONArray("unions")
                    val unions = buildList(unionsArr.length()) {
                        for (un in 0 until unionsArr.length()) {
                            add(unionsArr.getString(un))
                        }
                    }
                    upazilas.add(
                        BdUpazilaAdmin(
                            id = "upz_${distId}_$u",
                            nameEn = upzNameEn,
                            nameBn = upzNameBn,
                            unions = unions,
                            url = upzUrl
                        )
                    )
                }

                districts.add(
                    BdDistrictAdmin(
                        id = distId,
                        nameEn = distNameEn,
                        nameBn = distNameBn,
                        upazilas = upazilas
                    )
                )
            }

            divisions.add(
                BdDivisionAdmin(
                    id = divId,
                    nameEn = divNameEn,
                    nameBn = divNameBn,
                    districts = districts
                )
            )
        }

        BdAdminDirectory(
            countryEn = root.optString("country", "Bangladesh"),
            countryBn = root.optString("country_bn", "বাংলাদেশ"),
            totalDivisions = root.optInt("total_divisions", divisions.size),
            totalDistricts = root.optInt("total_districts", divisions.sumOf { it.districtCount }),
            totalUpazilas = root.optInt("total_upazilas", divisions.sumOf { it.upazilaCount }),
            totalUnionsListed = root.optInt("total_unions_listed", divisions.sumOf { it.unionCount }),
            totalUnionsNational = root.optInt("total_unions_national", 4568),
            officialSource = root.optString("official_source", "https://bangladesh.gov.bd/"),
            divisions = divisions
        )
    }

    suspend fun loadCitizenServices(): List<CitizenServiceCategory> = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("citizen_services.json")
            .bufferedReader()
            .use { it.readText() }
        val root = JSONObject(jsonText)
        val categoriesArr = root.getJSONArray("categories")
        buildList(categoriesArr.length()) {
            for (i in 0 until categoriesArr.length()) {
                val catObj = categoriesArr.getJSONObject(i)
                val catId = catObj.getString("id")
                val catBn = catObj.getString("category_bn")
                val catEn = catObj.getString("category_en")
                val urgent = catObj.optBoolean("urgent", false)
                val servicesArr = catObj.getJSONArray("services")
                val services = buildList(servicesArr.length()) {
                    for (j in 0 until servicesArr.length()) {
                        val sObj = servicesArr.getJSONObject(j)
                        add(
                            CitizenServiceItem(
                                id = "citsvc_${catId}_$j",
                                categoryId = catId,
                                categoryBn = catBn,
                                categoryEn = catEn,
                                nameBn = sObj.getString("name_bn"),
                                nameEn = sObj.getString("name_en"),
                                departmentBn = sObj.optString("department_bn", ""),
                                departmentEn = sObj.optString("department_en", ""),
                                url = sObj.getString("url"),
                                hotline = sObj.optString("hotline", ""),
                                logoUrl = sObj.optString("logo_url", ""),
                                buttonLabelBn = sObj.optString("button_label_bn", ""),
                                buttonLabelEn = sObj.optString("button_label_en", ""),
                                orderIndex = j
                            )
                        )
                    }
                }
                add(
                    CitizenServiceCategory(
                        id = catId,
                        categoryBn = catBn,
                        categoryEn = catEn,
                        urgent = urgent,
                        orderIndex = i,
                        services = services
                    )
                )
            }
        }
    }

    suspend fun loadThanaDirectory(): ThanaDirectoryData = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("bangladesh_thanas_directory.json")
            .bufferedReader()
            .use { it.readText() }
        val root = JSONObject(jsonText)
        val meta = root.optJSONObject("metadata")
        val divsArr = root.getJSONArray("divisions")
        val allMetros = mutableListOf<MetropolitanPoliceUnit>()

        val divisions = buildList(divsArr.length()) {
            for (i in 0 until divsArr.length()) {
                val divObj = divsArr.getJSONObject(i)
                val divEn = divObj.getString("division_en")
                val divBn = divObj.getString("division_bn")
                val distsArr = divObj.getJSONArray("districts")

                val districts = buildList(distsArr.length()) {
                    for (j in 0 until distsArr.length()) {
                        val distObj = distsArr.getJSONObject(j)
                        val distEn = distObj.getString("district_en")
                        val distBn = distObj.getString("district_bn")
                        val distSlug = distEn.lowercase().replace(Regex("[^a-z0-9]+"), "_")
                        val distWebsite = distObj.optString("district_police_website", "")
                            .takeIf { it.isNotBlank() && !distObj.isNull("district_police_website") }

                        val muObj = distObj.optJSONObject("metropolitan_unit")
                        val metroUnit = if (muObj != null) {
                            val rawCode = muObj.getString("code")
                            val code = rawCode.lowercase()
                            val mThanasArr = muObj.getJSONArray("thanas")
                            val mThanas = buildList(mThanasArr.length()) {
                                for (k in 0 until mThanasArr.length()) {
                                    val tObj = mThanasArr.getJSONObject(k)
                                    val tEn = tObj.getString("thana_en")
                                    val tBn = tObj.getString("thana_bn")
                                    val tWeb = tObj.optString("website", "")
                                        .takeIf { it.isNotBlank() && !tObj.isNull("website") }
                                    add(
                                        ThanaStationItem(
                                            id = "thana_${code}_${k}_$distSlug",
                                            thanaEn = tEn,
                                            thanaBn = tBn,
                                            isMetropolitan = true,
                                            metroCode = rawCode,
                                            website = tWeb
                                        )
                                    )
                                }
                            }
                            MetropolitanPoliceUnit(
                                id = "metro_$code",
                                code = rawCode,
                                nameEn = muObj.getString("name_en"),
                                nameBn = muObj.getString("name_bn"),
                                districtEn = distEn,
                                districtBn = distBn,
                                divisionEn = divEn,
                                divisionBn = divBn,
                                website = muObj.getString("website"),
                                thanas = mThanas
                            ).also { allMetros.add(it) }
                        } else null

                        val upzArr = distObj.getJSONArray("upazila_thanas")
                        val upzThanas = buildList(upzArr.length()) {
                            for (k in 0 until upzArr.length()) {
                                val tObj = upzArr.getJSONObject(k)
                                val tEn = tObj.getString("thana_en")
                                val tBn = tObj.getString("thana_bn")
                                val tWeb = tObj.optString("website", "")
                                    .takeIf { it.isNotBlank() && !tObj.isNull("website") }
                                add(
                                    ThanaStationItem(
                                        id = "thana_dist_${distSlug}_$k",
                                        thanaEn = tEn,
                                        thanaBn = tBn,
                                        isMetropolitan = false,
                                        metroCode = null,
                                        website = tWeb
                                    )
                                )
                            }
                        }

                        add(
                            DistrictPoliceGroup(
                                id = "dist_police_$distSlug",
                                districtEn = distEn,
                                districtBn = distBn,
                                divisionEn = divEn,
                                divisionBn = divBn,
                                districtPoliceWebsite = distWebsite,
                                metropolitanUnit = metroUnit,
                                upazilaThanas = upzThanas
                            )
                        )
                    }
                }

                add(
                    DivisionPoliceGroup(
                        divisionEn = divEn,
                        divisionBn = divBn,
                        districts = districts
                    )
                )
            }
        }

        val totalThanas = divisions.sumOf { it.totalThanasCount }
        ThanaDirectoryData(
            totalDivisions = divisions.size,
            totalDistricts = divisions.sumOf { it.districts.size },
            totalMetropolitanUnits = allMetros.size,
            totalThanas = totalThanas,
            reportEmail = meta?.optString("report_email", "iamjubayer@gmail.com") ?: "iamjubayer@gmail.com",
            divisions = divisions,
            metropolitanUnits = allMetros
        )
    }

    suspend fun loadPostOfficeDirectory(): PostOfficeDirectoryData = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("bangladesh_post_offices.json")
            .bufferedReader()
            .use { it.readText() }
        val root = JSONObject(jsonText)
        val meta = root.getJSONObject("metadata")
        val sourceUrlsArr = meta.optJSONArray("source_urls") ?: JSONArray()
        val sourceUrls = buildList(sourceUrlsArr.length()) {
            for (i in 0 until sourceUrlsArr.length()) {
                val u = sourceUrlsArr.optString(i, "").trim()
                if (u.isNotEmpty()) add(u)
            }
        }

        val officesArr = root.getJSONArray("post_offices")
        val allItems = buildList(officesArr.length()) {
            for (i in 0 until officesArr.length()) {
                val obj = officesArr.getJSONObject(i)
                add(
                    PostOfficeItem(
                        id = "post_office_${i}_${obj.optString("post_code", "").trim()}",
                        divisionBn = obj.optString("division_bn", ""),
                        divisionEn = obj.optString("division_en", ""),
                        districtPostalBn = obj.optString("district_postal_bn", ""),
                        districtPostalEn = obj.optString("district_postal_en", ""),
                        postalThanaBn = obj.optString("postal_thana_bn", ""),
                        postalThanaEn = obj.optString("postal_thana_en", ""),
                        postOfficeBn = obj.optString("post_office_bn", ""),
                        postOfficeEn = obj.optString("post_office_en", ""),
                        postCode = obj.optString("post_code", ""),
                        verificationNoteBn = obj.optString("verification_note_bn", ""),
                        source = obj.optString("source", "")
                    )
                )
            }
        }

        val divisionOrder = listOf(
            "Dhaka", "Chittagong", "Rajshahi", "Khulna",
            "Barisal", "Sylhet", "Rangpur", "Mymensingh"
        ).withIndex().associate { it.value.lowercase() to it.index }

        val divisions = allItems
            .groupBy { it.divisionEn }
            .entries
            .sortedWith(compareBy({ divisionOrder[it.key.lowercase()] ?: Int.MAX_VALUE }, { it.key }))
            .map { (divEn, divItems) ->
                val divBn = divItems.firstOrNull { it.divisionBn.isNotBlank() }?.divisionBn ?: divEn
                val divSlug = divEn.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')

                val districts = divItems
                    .groupBy { it.districtPostalBn }
                    .entries
                    .mapIndexed { distIdx, (distBn, distItems) ->
                        val dominantDistEn = distItems
                            .groupingBy { it.districtPostalEn }
                            .eachCount()
                            .maxByOrNull { it.value }
                            ?.key
                            .orEmpty()
                        val distSlug = dominantDistEn.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')

                        val upazilas = distItems
                            .groupBy { it.postalThanaBn }
                            .entries
                            .mapIndexed { upzIdx, (thanaBn, thanaItems) ->
                                val dominantThanaEn = thanaItems
                                    .groupingBy { it.postalThanaEn }
                                    .eachCount()
                                    .maxByOrNull { it.value }
                                    ?.key
                                    .orEmpty()
                                PostalUpazilaGroup(
                                    id = "post_upz_${divSlug}_${distSlug}_${distIdx}_$upzIdx",
                                    postalThanaBn = thanaBn,
                                    postalThanaEn = dominantThanaEn,
                                    postOffices = thanaItems
                                )
                            }

                        PostalDistrictGroup(
                            id = "post_dist_${divSlug}_${distSlug}_$distIdx",
                            districtPostalBn = distBn,
                            districtPostalEn = dominantDistEn,
                            divisionBn = divBn,
                            divisionEn = divEn,
                            upazilas = upazilas
                        )
                    }

                PostalDivisionGroup(
                    id = "post_div_$divSlug",
                    divisionBn = divBn,
                    divisionEn = divEn,
                    districts = districts
                )
            }

        PostOfficeDirectoryData(
            title = meta.optString("title", "Bangladesh Post Offices Directory"),
            createdDate = meta.optString("created_date", ""),
            recordCount = meta.optInt("record_count", allItems.size),
            coverageDisclaimerBn = meta.optString("coverage_disclaimer_bn", ""),
            districtDisclaimerBn = meta.optString("district_disclaimer_bn", ""),
            verificationDisclaimerBn = meta.optString("verification_disclaimer_bn", ""),
            sourceUrls = sourceUrls,
            divisions = divisions
        )
    }

    suspend fun loadPublicUniversityDirectory(): PublicUniversityDirectoryData = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("public_universities.json")
            .bufferedReader()
            .use { it.readText() }
        val root = JSONObject(jsonText)
        val categoriesArr = root.optJSONArray("categories") ?: JSONArray()
        val categories = buildList(categoriesArr.length()) {
            for (i in 0 until categoriesArr.length()) {
                val catObj = categoriesArr.getJSONObject(i)
                val catId = catObj.optString("category_id", "").trim()
                val catBn = catObj.optString("category_bn", "").trim()
                val catEn = catObj.optString("category_en", "").trim()
                val itemsArr = catObj.optJSONArray("items") ?: JSONArray()
                val items = buildList(itemsArr.length()) {
                    for (j in 0 until itemsArr.length()) {
                        val obj = itemsArr.getJSONObject(j)
                        val numericId = obj.optInt("id", j + 1)
                        add(
                            PublicUniversityItem(
                                id = "pub_univ_$numericId",
                                numericId = numericId,
                                categoryId = catId,
                                categoryBn = catBn,
                                categoryEn = catEn,
                                nameBn = obj.optString("name_bn", "").trim(),
                                nameEn = obj.optString("name_en", "").trim(),
                                shortName = obj.optString("short_name", "").trim(),
                                location = obj.optString("location", "").trim(),
                                website = obj.optString("website", "").trim()
                            )
                        )
                    }
                }
                add(
                    PublicUniversityCategoryGroup(
                        categoryId = catId,
                        categoryBn = catBn,
                        categoryEn = catEn,
                        count = catObj.optInt("count", items.size),
                        items = items
                    )
                )
            }
        }
        PublicUniversityDirectoryData(
            country = root.optString("country", "Bangladesh"),
            type = root.optString("type", "Public Universities"),
            totalCount = root.optInt("total_count", categories.sumOf { it.items.size }),
            categories = categories
        )
    }

    suspend fun loadPrivateInternationalUniversityDirectory(): PrivateInternationalUniversityDirectoryData =
        withContext(Dispatchers.IO) {
            val jsonText = context.assets.open("private_international_universities.json")
                .bufferedReader()
                .use { it.readText() }
            val root = JSONObject(jsonText)
            val categoriesArr = root.optJSONArray("categories") ?: JSONArray()
            val categories = buildList(categoriesArr.length()) {
                for (i in 0 until categoriesArr.length()) {
                    val catObj = categoriesArr.getJSONObject(i)
                    val catId = catObj.optString("category_id", "").trim()
                    val catBn = catObj.optString("category_bn", "").trim()
                    val catEn = catObj.optString("category_en", "").trim()
                    val source = catObj.optString("source", "UGC Bangladesh").trim()
                    val itemsArr = catObj.optJSONArray("items") ?: JSONArray()
                    val items = buildList(itemsArr.length()) {
                        for (j in 0 until itemsArr.length()) {
                            val obj = itemsArr.getJSONObject(j)
                            val serial = obj.optInt("serial", j + 1)
                            val itemId = obj.optString("id", "").trim()
                                .ifBlank { "${catId}_$serial" }
                            add(
                                PrivateInternationalUniversityItem(
                                    id = itemId,
                                    serial = serial,
                                    categoryId = catId,
                                    categoryBn = catBn,
                                    categoryEn = catEn,
                                    nameBn = obj.optString("name_bn", "").trim(),
                                    nameEn = obj.optString("name_en", "").trim(),
                                    website = obj.optString("website", "").trim(),
                                    logoUrl = obj.optString("logo_url", "").trim()
                                )
                            )
                        }
                    }
                    add(
                        PrivateInternationalUniversityCategoryGroup(
                            categoryId = catId,
                            categoryBn = catBn,
                            categoryEn = catEn,
                            source = source,
                            count = catObj.optInt("count", items.size),
                            items = items
                        )
                    )
                }
            }
            PrivateInternationalUniversityDirectoryData(
                country = root.optString("country", "Bangladesh"),
                totalCount = root.optInt("total_count", categories.sumOf { it.items.size }),
                categories = categories
            )
        }

    suspend fun loadForcesAgencies(): List<ForceAgencyItem> = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("forces_agencies.json")
            .bufferedReader()
            .use { it.readText() }
        val array = JSONArray(jsonText)
        buildList(array.length()) {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val linksArr = obj.optJSONArray("links")
                val links = if (linksArr != null) {
                    buildList(linksArr.length()) {
                        for (k in 0 until linksArr.length()) {
                            val lObj = linksArr.getJSONObject(k)
                            add(
                                OrganizationLink(
                                    titleBn = lObj.optString("title_bn", ""),
                                    titleEn = lObj.optString("title_en", ""),
                                    url = lObj.optString("url", ""),
                                    type = WebsiteLinkType.fromKey(lObj.optString("type", "official_website"))
                                )
                            )
                        }
                    }
                } else emptyList()
                val relatedArr = obj.optJSONArray("related_unit_ids")
                val relatedUnitIds = if (relatedArr != null) {
                    buildList(relatedArr.length()) {
                        for (r in 0 until relatedArr.length()) {
                            add(relatedArr.getInt(r))
                        }
                    }
                } else emptyList()
                add(
                    ForceAgencyItem(
                        id = obj.getInt("id"),
                        categoryBn = obj.getString("category_bn"),
                        categoryEn = obj.getString("category_en"),
                        nameBn = obj.getString("name_bn"),
                        nameEn = obj.getString("name_en"),
                        summaryBn = obj.optString("summary_bn", ""),
                        summaryEn = obj.optString("summary_en", ""),
                        website = obj.getString("website"),
                        logoUrl = obj.optString("logo", ""),
                        cardImageUrl = obj.optString("card_image", ""),
                        buttonLabelBn = obj.optString("button_label_bn", ""),
                        buttonLabelEn = obj.optString("button_label_en", ""),
                        orderIndex = i,
                        links = links,
                        relatedUnitIds = relatedUnitIds
                    )
                )
            }
        }
    }

    suspend fun loadMinistriesDirectory(): MinistriesDirectoryData = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("ministries_departments.json")
            .bufferedReader()
            .use { it.readText() }
        val root = JSONObject(jsonText)

        val ministriesArr = root.getJSONArray("ministries")
        val ministries = buildList(ministriesArr.length()) {
            for (i in 0 until ministriesArr.length()) {
                val obj = ministriesArr.getJSONObject(i)
                add(
                    MinistryDirectoryItem(
                        id = "min_${i + 1}",
                        nameBn = obj.getString("name_bn"),
                        nameEn = obj.getString("name_en"),
                        url = obj.getString("url")
                    )
                )
            }
        }

        val deptGroupsArr = root.getJSONArray("ministry_departments")
        val deptGroups = buildList(deptGroupsArr.length()) {
            for (i in 0 until deptGroupsArr.length()) {
                val obj = deptGroupsArr.getJSONObject(i)
                val ministryBn = obj.getString("ministry_bn")
                val ministryEn = obj.getString("ministry_en")
                val ministryUrl = obj.getString("url")
                val deptsArr = obj.getJSONArray("departments")
                val depts = buildList(deptsArr.length()) {
                    for (j in 0 until deptsArr.length()) {
                        val dObj = deptsArr.getJSONObject(j)
                        add(
                            DepartmentUnit(
                                id = "mdept_${i + 1}_${j + 1}",
                                parentMinistryBn = ministryBn,
                                parentMinistryEn = ministryEn,
                                nameBn = dObj.getString("name_bn"),
                                nameEn = dObj.getString("name_en"),
                                url = dObj.getString("url")
                            )
                        )
                    }
                }
                add(
                    MinistryDepartmentGroup(
                        id = "mgroup_${i + 1}",
                        ministryBn = ministryBn,
                        ministryEn = ministryEn,
                        url = ministryUrl,
                        departments = depts
                    )
                )
            }
        }

        MinistriesDirectoryData(
            ministries = ministries,
            ministryDepartmentGroups = deptGroups
        )
    }

    suspend fun loadHomeDirectoryCatalog(): HomeDirectoryCatalog = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("home_directory_catalog.json")
            .bufferedReader()
            .use { it.readText() }
        val root = JSONObject(jsonText)

        fun parseOrgItems(arr: JSONArray, categoryId: String): List<HomeOrgItem> = buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val kwArr = obj.optJSONArray("keywords")
                val kws = if (kwArr != null) {
                    buildList(kwArr.length()) {
                        for (k in 0 until kwArr.length()) add(kwArr.getString(k))
                    }
                } else emptyList()
                val subArr = obj.optJSONArray("sub_items")
                val subItems = if (subArr != null) {
                    buildList(subArr.length()) {
                        for (s in 0 until subArr.length()) {
                            val sObj = subArr.getJSONObject(s)
                            add(
                                HomeOrgSubItem(
                                    nameBn = sObj.optString("name_bn", ""),
                                    nameEn = sObj.optString("name_en", ""),
                                    url = sObj.optString("url", "")
                                )
                            )
                        }
                    }
                } else emptyList()
                add(
                    HomeOrgItem(
                        id = obj.getString("id"),
                        categoryId = categoryId,
                        nameBn = obj.getString("name_bn"),
                        nameEn = obj.getString("name_en"),
                        descBn = obj.optString("desc_bn", ""),
                        descEn = obj.optString("desc_en", ""),
                        url = obj.getString("url"),
                        logoUrl = obj.optString("logo_url", ""),
                        badgeBn = obj.optString("badge_bn", ""),
                        badgeEn = obj.optString("badge_en", ""),
                        hotline = obj.optString("hotline", ""),
                        keywords = kws,
                        subItems = subItems,
                        bankCategory = obj.optString("bank_category", ""),
                        swiftCode = obj.optString("swift_code", ""),
                        appName = obj.optString("app_name", ""),
                        isNonScheduled = obj.optBoolean("is_non_scheduled", false)
                    )
                )
            }
        }

        val govtBanks = parseOrgItems(root.optJSONArray("govt_banks") ?: JSONArray(), "org_banks_finance")

        val orgCatsArr = root.optJSONArray("org_categories") ?: JSONArray()
        val orgCategories = buildList(orgCatsArr.length()) {
            for (i in 0 until orgCatsArr.length()) {
                val catObj = orgCatsArr.getJSONObject(i)
                val catId = catObj.getString("id")
                val parsedItems = parseOrgItems(catObj.optJSONArray("items") ?: JSONArray(), catId)
                val finalItems = if (catId == "org_banks_finance" && parsedItems.isEmpty()) {
                    govtBanks
                } else {
                    parsedItems
                }
                add(
                    HomeOrgCategory(
                        id = catId,
                        nameBn = catObj.getString("name_bn"),
                        nameEn = catObj.getString("name_en"),
                        totalCount = catObj.optInt("total_count", finalItems.size),
                        colorKey = catObj.optString("color_key", "blue"),
                        iconKey = catObj.optString("icon_key", "business"),
                        items = finalItems
                    )
                )
            }
        }

        val lawArr = root.optJSONArray("law_justice_groups") ?: JSONArray()
        val lawJusticeGroups = buildList(lawArr.length()) {
            for (i in 0 until lawArr.length()) {
                val catObj = lawArr.getJSONObject(i)
                val catId = catObj.getString("id")
                val items = parseOrgItems(catObj.optJSONArray("items") ?: JSONArray(), catId)
                add(
                    HomeOrgCategory(
                        id = catId,
                        nameBn = catObj.getString("name_bn"),
                        nameEn = catObj.getString("name_en"),
                        totalCount = catObj.optInt("total_count", items.size),
                        colorKey = catObj.optString("color_key", "indigo"),
                        iconKey = catObj.optString("icon_key", "gavel"),
                        items = items
                    )
                )
            }
        }

        HomeDirectoryCatalog(
            orgCategories = orgCategories,
            govtBanks = govtBanks,
            lawJusticeGroups = lawJusticeGroups
        )
    }

    suspend fun loadMedicalHospitals(): List<MedicalHospitalItem> = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("medical_hospitals.json")
            .bufferedReader()
            .use { it.readText() }
        val root = JSONObject(jsonText)
        val arr = root.getJSONArray("hospitals")
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val kwArr = obj.optJSONArray("keywords")
                val kws = if (kwArr != null) {
                    buildList(kwArr.length()) {
                        for (k in 0 until kwArr.length()) add(kwArr.getString(k))
                    }
                } else emptyList()
                add(
                    MedicalHospitalItem(
                        id = obj.getString("id"),
                        category = obj.getString("category"),
                        division = obj.getString("division"),
                        areaBn = obj.optString("area_bn", ""),
                        areaEn = obj.optString("area_en", ""),
                        nameBn = obj.getString("name_bn"),
                        nameEn = obj.getString("name_en"),
                        logoUrl = obj.optString("logo_url", ""),
                        websiteUrl = obj.getString("website_url"),
                        linkType = obj.optString("link_type", "official"),
                        hotline = obj.optString("hotline", ""),
                        keywords = kws
                    )
                )
            }
        }
    }

    fun getHelplines(): List<HelplineItem> = listOf(
        // TIER 1 — অতি জরুরি ও জীবনরক্ষাকারী হেল্পলাইন (Priority Urgent First)
        HelplineItem(
            number = "999",
            numberBn = "৯৯৯",
            titleBn = "জাতীয় জরুরি সেবা",
            titleEn = "National Emergency Service",
            ministryBn = "বাংলাদেশ পুলিশ",
            ministryEn = "Bangladesh Police",
            descriptionBn = "পুলিশ, ফায়ার সার্ভিস ও অ্যাম্বুলেন্স সেবার জন্য দেশের সবচেয়ে জরুরি টোল-ফ্রি ২৪/৭ নম্বর।",
            descriptionEn = "Immediate 24/7 toll-free national emergency response for Police, Fire Service, and Ambulance.",
            badgeLeftBn = "জাতীয় জরুরি সেবা",
            badgeLeftEn = "National Emergency",
            badgeRightBn = "টোল-ফ্রি ২৪/৭",
            badgeRightEn = "Toll-Free 24/7",
            footerInfoBn = "দিনরাত ২৪ ঘণ্টা • বিনা মূল্যে",
            footerInfoEn = "Active 24/7 • Toll-Free",
            ctaBn = "কল করুন ৯৯৯ (Call 999 Now)",
            ctaEn = "Call 999 Now (Toll-Free)",
            filterGroup = HelplineFilter.EMERGENCY,
            isHeroEmergency = true,
            isUrgentPriority = true,
            websiteUrl = "https://999.gov.bd",
            sectorKey = "emergency",
            detailsBn = "যেকোনো পরিস্থিতিতে এখন সবচেয়ে জরুরি নম্বর হলো ৯৯৯। এটি দেশের জাতীয় জরুরি সেবা নম্বর। যেকোনো দুর্ঘটনার মুখোমুখি হলে জরুরি সেবা পেতে দেশের যেকোনো স্থান থেকে যে কেউ এই নম্বরে ফোন করতে পারেন। পুলিশের অধীনে এই কল সেন্টার পরিচালিত হচ্ছে। এই নম্বরে ফোন করে পুলিশ, ফায়ার সার্ভিস ও অ্যাম্বুলেন্স সেবা কিংবা এ-সংক্রান্ত তথ্য পাওয়া যাবে। দিনরাত ২৪ ঘণ্টা এ কল সেন্টার চালু থাকে এবং যেকোনো ফোন থেকে বিনা মূল্যে কল করা যায়।",
            detailsEn = "Bangladesh's primary 24/7 toll-free National Emergency Service operated under Bangladesh Police, connecting citizens to Police, Fire Service, and Ambulance support nationwide.",
            subTagsBn = listOf("পুলিশ (Police)", "ফায়ার সার্ভিস (Fire)", "অ্যাম্বুলেন্স (Medical)"),
            subTagsEn = listOf("Police", "Fire Service", "Ambulance"),
            keywords = listOf("999", "৯৯৯", "police", "fire", "ambulance", "emergency", "জরুরি", "পুলিশ", "অ্যাম্বুলেন্স")
        ),
        HelplineItem(
            number = "102",
            numberBn = "১০২",
            titleBn = "ফায়ার সার্ভিস ও সিভিল ডিফেন্স",
            titleEn = "Fire Service & Civil Defence",
            ministryBn = "ফায়ার সার্ভিস ও সিভিল ডিফেন্স",
            ministryEn = "Fire Service & Civil Defence",
            descriptionBn = "অগ্নিকাণ্ড, উদ্ধার অভিযান ও জরুরি দুর্যোগ মোকাবিলায় ঢাকা কেন্দ্রীয় নিয়ন্ত্রণ কক্ষের ৩ ডিজিটের হটলাইন।",
            descriptionEn = "3-digit emergency fire, rescue, and disaster control hotline reachable from all operators.",
            badgeLeftBn = "ফায়ার সার্ভিস",
            badgeLeftEn = "Fire & Rescue",
            badgeRightBn = "জরুরি ২৪/৭",
            badgeRightEn = "Emergency 24/7",
            footerInfoBn = "সকল অপারেটর • ২৪/৭ সচল",
            footerInfoEn = "All Operators • 24/7 Active",
            ctaBn = "কল করুন ১০২",
            ctaEn = "Call 102",
            filterGroup = HelplineFilter.EMERGENCY,
            isUrgentPriority = true,
            websiteUrl = "https://fireservice.gov.bd",
            altNumbersBn = "নিয়ন্ত্রণ কক্ষ: ০২২২৩৩৫৫৫৫৫",
            sectorKey = "fire",
            detailsBn = "ফায়ার সার্ভিস ও সিভিল ডিফেন্স অধিদপ্তরের ঢাকা কেন্দ্রীয় নিয়ন্ত্রণ কক্ষে চালু হয়েছে নতুন হটলাইন নম্বর ১০২। যেকোনো জরুরি সেবা গ্রহণের জন্য সকল অপারেটর থেকে এই নম্বরে ফোন করা যাবে। পাশাপাশি পূর্বে চালু থাকা ০২২২৩৩৫৫৫৫৫ নম্বরটিও সচল রয়েছে।",
            detailsEn = "Central control room emergency hotline (102) for Bangladesh Fire Service & Civil Defence, reachable across all mobile operators alongside 02223355555.",
            keywords = listOf("102", "১০২", "02223355555", "fire", "rescue", "ফায়ার", "অগ্নিকাণ্ড", "দমকল")
        ),
        HelplineItem(
            number = "16263",
            numberBn = "১৬২৬৩",
            titleBn = "স্বাস্থ্য বাতায়ন",
            titleEn = "Shastho Batayon (Health Helpline)",
            ministryBn = "স্বাস্থ্য অধিদপ্তর (DGHS)",
            ministryEn = "DGHS Bangladesh",
            descriptionBn = "রেজিস্টার্ড এমবিবিএস ডাক্তারের পরামর্শ, অ্যাম্বুলেন্স সন্ধান ও সরকারি হাসপাতাল তথ্য সেবা।",
            descriptionEn = "24/7 MBBS doctor telemedicine consultation, ambulance coordination, and hospital directory.",
            badgeLeftBn = "স্বাস্থ্য অধিদপ্তর (DGHS)",
            badgeLeftEn = "DGHS Health",
            badgeRightBn = "টেলিমেডিসিন",
            badgeRightEn = "Telemedicine",
            footerInfoBn = "২৪/৭ সরকারি টেলি-মেডিসিন",
            footerInfoEn = "24/7 Govt Tele-Medicine",
            ctaBn = "কল করুন ১৬২৬৩",
            ctaEn = "Call 16263",
            filterGroup = HelplineFilter.HEALTH_LEGAL,
            isUrgentPriority = true,
            websiteUrl = "https://16263.dghs.gov.bd",
            sectorKey = "health",
            detailsBn = "স্বাস্থ্য ও পরিবার কল্যাণ মন্ত্রণালয় এবং স্বাস্থ্য অধিদপ্তরের অধীনে পরিচালিত জাতীয় স্বাস্থ্য হেল্পলাইন ১৬২৬৩। দিনরাত ২৪ ঘণ্টা এমবিবিএস চিকিৎসকের প্রাথমিক চিকিৎসা পরামর্শ, অ্যাম্বুলেন্স সহায়তা এবং নিকটস্থ সরকারি হাসপাতালের তথ্য পাওয়া যায়।",
            detailsEn = "National 24/7 telemedicine and emergency medical advice hotline operated by the Directorate General of Health Services (DGHS).",
            keywords = listOf("16263", "১৬২৬৩", "health", "doctor", "hospital", "ambulance", "স্বাস্থ্য", "ডাক্তার", "চিকিৎসা")
        ),
        HelplineItem(
            number = "109",
            numberBn = "১০৯",
            titleBn = "নারী ও শিশু নির্যাতন প্রতিরোধ সেল",
            titleEn = "Women & Children Support Cell",
            ministryBn = "মহিলা ও শিশু বিষয়ক মন্ত্রণালয়",
            ministryEn = "Ministry of Women & Children Affairs",
            descriptionBn = "নারী ও শিশু নির্যাতন প্রতিরোধে জরুরি উদ্ধার, আইনি দিকনির্দেশনা ও মনোসামাজিক কাউন্সেলিং।",
            descriptionEn = "24/7 toll-free rescue, legal guidance, and psychosocial counseling for women and children.",
            badgeLeftBn = "মহিলা ও শিশু বিষয়ক মন্ত্রণালয়",
            badgeLeftEn = "Women & Children Affairs",
            badgeRightBn = "টোল-ফ্রি ২৪/৭",
            badgeRightEn = "Toll-Free 24/7",
            footerInfoBn = "২৪/৭ টোল-ফ্রি ও সম্পূর্ণ গোপনীয়",
            footerInfoEn = "24/7 Toll-Free & Confidential",
            ctaBn = "কল করুন ১০৯",
            ctaEn = "Call 109",
            filterGroup = HelplineFilter.EMERGENCY,
            isUrgentPriority = true,
            websiteUrl = "https://mowca.gov.bd",
            sectorKey = "women_child",
            detailsBn = "বাংলাদেশ সরকার ও ডেনমার্ক সরকারের যৌথ উদ্যোগে পরিচালিত মহিলা ও শিশু বিষয়ক মন্ত্রণালয়ের অধীন নারী নির্যাতন প্রতিরোধে ন্যাশনাল হেল্পলাইন সেন্টার প্রতিষ্ঠা করা হয়েছে। এর মাধ্যমে নির্যাতনের শিকার নারী ও শিশুকে আইনি দিকনির্দেশনা, মনোসামাজিক কাউন্সেলিং এবং উদ্ধারে সহায়তা প্রদান করা হয়।",
            detailsEn = "National Helpline Centre for Violence Against Women and Children under MoWCA, offering legal guidance, psychosocial counseling, and rescue coordination.",
            keywords = listOf("109", "১০৯", "women", "child", "mowca", "নারী", "শিশু", "নির্যাতন")
        ),
        HelplineItem(
            number = "1098",
            numberBn = "১০৯৮",
            titleBn = "চাইল্ড হেল্পলাইন বাংলাদেশ",
            titleEn = "Child Helpline Bangladesh (Toll Free)",
            ministryBn = "সমাজসেবা অধিদপ্তর",
            ministryEn = "Dept. of Social Services",
            descriptionBn = "শিশু সুরক্ষা, সহিংসতা ও শোষণ প্রতিরোধ এবং জরুরি উদ্ধারে ২৪ ঘণ্টা বিনামূল্যে সহায়তা।",
            descriptionEn = "24/7 free emergency child protection, rescue, and anti-abuse hotline with UNICEF support.",
            badgeLeftBn = "সমাজসেবা অধিদপ্তর",
            badgeLeftEn = "Social Services",
            badgeRightBn = "টোল-ফ্রি ২৪/৭",
            badgeRightEn = "Toll-Free 24/7",
            footerInfoBn = "২৪ ঘণ্টা বিনামূল্যে সচল",
            footerInfoEn = "Active 24 Hours Free",
            ctaBn = "কল করুন ১০৯৮",
            ctaEn = "Call 1098",
            filterGroup = HelplineFilter.EMERGENCY,
            isUrgentPriority = true,
            websiteUrl = "https://msw.gov.bd",
            sectorKey = "child",
            detailsBn = "শিশুদের সুরক্ষায় সমাজসেবা অধিদপ্তরের অধীনে ইউনিসেফের সহায়তায় চাইল্ড হেল্পলাইন ১০৯৮ চালু হয়েছে। কোনো শিশু সহিংসতা, নির্যাতন ও শোষণের শিকার হলে বিনামূল্যে ১০৯৮ নম্বরে ফোন করে ২৪ ঘণ্টা সহায়তা চাওয়া যাবে।",
            detailsEn = "Toll-free 24/7 Child Helpline 1098 under the Department of Social Services (supported by UNICEF) for protecting children facing abuse or exploitation.",
            keywords = listOf("1098", "১০৯৮", "child", "shishu", "dss", "msw", "সমাজসেবা", "শিশু")
        ),
        HelplineItem(
            number = "1090",
            numberBn = "১০৯০",
            titleBn = "দুর্যোগ আগাম বার্তা (IVR)",
            titleEn = "Disaster Early Warning & Weather Alerts",
            ministryBn = "দুর্যোগ ব্যবস্থাপনা ও ত্রাণ মন্ত্রণালয়",
            ministryEn = "Ministry of Disaster Management",
            descriptionBn = "ঘূর্ণিঝড়, বন্যা, নদী বন্দর সতর্ক সংকেত, সমুদ্রগামী জেলে বার্তা ও দৈনন্দিন আবহাওয়া তথ্য।",
            descriptionEn = "Toll-free IVR weather alerts, cyclone warnings, river port signals, and flood updates.",
            badgeLeftBn = "দুর্যোগ ব্যবস্থাপনা",
            badgeLeftEn = "Disaster Mgmt",
            badgeRightBn = "টোল-ফ্রি IVR",
            badgeRightEn = "Toll-Free IVR",
            footerInfoBn = "টোল-ফ্রি • ২৪/৭ আবহাওয়া বার্তা",
            footerInfoEn = "Toll-Free • 24/7 Weather IVR",
            ctaBn = "কল করুন ১০৯০",
            ctaEn = "Call 1090",
            filterGroup = HelplineFilter.EMERGENCY,
            isUrgentPriority = true,
            websiteUrl = "https://ddm.gov.bd",
            sectorKey = "disaster",
            detailsBn = "দুর্যোগ ও ত্রাণ মন্ত্রণালয়ের উদ্যোগে মোবাইল ফোনের মাধ্যমে দুর্যোগের আগাম বার্তা চাহিদা মোতাবেক অবহিতকরণের জন্য টোল-ফ্রি Interactive Voice Response (IVR) পদ্ধতি চালু করা হয়েছে। ১০৯০ নম্বরে ডায়াল করে সমুদ্রগামী জেলেদের বার্তা, নদী বন্দরের সতর্ক সংকেত, দৈনন্দিন আবহাওয়া, ঘূর্ণিঝড়ের সংকেত ও বন্যার তথ্য জানা যাবে।",
            detailsEn = "Toll-free IVR early warning line providing fishermen alerts, river port danger signals, daily forecasts, cyclone warnings, and flood bulletins.",
            keywords = listOf("1090", "১০৯০", "weather", "cyclone", "flood", "disaster", "ddm", "আবহাওয়া", "দুর্যোগ", "বন্যা")
        ),
        HelplineItem(
            number = "16111",
            numberBn = "১৬১১১",
            titleBn = "বাংলাদেশ কোস্ট গার্ড হেল্পলাইন",
            titleEn = "Bangladesh Coast Guard Emergency",
            ministryBn = "বাংলাদেশ কোস্ট গার্ড",
            ministryEn = "Bangladesh Coast Guard",
            descriptionBn = "দেশের উপকূল, সমুদ্র এলাকা ও নৌপথে যেকোনো জরুরি উদ্ধার ও নিরাপত্তা সহায়তা।",
            descriptionEn = "24/7 emergency maritime, coastal, and riverine rescue & security assistance.",
            badgeLeftBn = "কোস্ট গার্ড",
            badgeLeftEn = "Coast Guard",
            badgeRightBn = "নৌ ও উপকূল ২৪/৭",
            badgeRightEn = "Maritime 24/7",
            footerInfoBn = "দিনরাত ২৪ ঘণ্টা সচল",
            footerInfoEn = "Active 24 Hours Daily",
            ctaBn = "কল করুন ১৬১১১",
            ctaEn = "Call 16111",
            filterGroup = HelplineFilter.EMERGENCY,
            isUrgentPriority = true,
            websiteUrl = "https://www.coastguard.gov.bd",
            altNumbersBn = "স্যাটেলাইট ফোন: +৮৮০৯৬১০৯১৬১১১",
            sectorKey = "coastguard",
            detailsBn = "দেশের উপকূল, সমুদ্র এলাকা ও নৌপথে যেকোনো জরুরি সেবা ও তথ্য প্রদানের জন্য বাংলাদেশ কোস্ট গার্ডের নম্বর ১৬১১১ (স্যাটেলাইট ফোনে +৮৮০৯৬১০৯১৬১১১) দিনরাত ২৪ ঘণ্টা চালু রয়েছে।",
            detailsEn = "Bangladesh Coast Guard 24/7 hotline for maritime emergencies, coastal distress, and inland waterway rescue (+8809610916111 on satellite phones).",
            keywords = listOf("16111", "১৬১১১", "coastguard", "sea", "river", "rescue", "কোস্ট গার্ড", "সমুদ্র", "উপকূল")
        ),
        HelplineItem(
            number = "+8801908888888",
            numberBn = "+৮৮ ০১৯০৮৮৮৮৮৮৮",
            titleBn = "মাদকদ্রব্য নিয়ন্ত্রণ অধিদপ্তর হটলাইন",
            titleEn = "Narcotics Control Hotline (DNC)",
            ministryBn = "মাদকদ্রব্য নিয়ন্ত্রণ অধিদপ্তর",
            ministryEn = "Dept. of Narcotics Control",
            descriptionBn = "মাদক কারবার ও চোরাচালান সংক্রান্ত তথ্য প্রদান এবং নিয়মিত সেবা গ্রহণের হটলাইন।",
            descriptionEn = "Report illegal narcotics activity to field officers or access DNC services.",
            badgeLeftBn = "মাদকদ্রব্য নিয়ন্ত্রণ",
            badgeLeftEn = "Narcotics Control",
            badgeRightBn = "জরুরি তথ্য",
            badgeRightEn = "Direct Line",
            footerInfoBn = "মাঠ পর্যায়ের কর্মকর্তা সংযোগ",
            footerInfoEn = "Field Officer Direct Line",
            ctaBn = "কল করুন",
            ctaEn = "Call DNC",
            filterGroup = HelplineFilter.EMERGENCY,
            isUrgentPriority = true,
            websiteUrl = "https://dnc.gov.bd",
            sectorKey = "narcotics",
            detailsBn = "মাদকদ্রব্য নিয়ন্ত্রণ অধিদপ্তরের মাঠ পর্যায়ের কর্মকর্তাদের কাছে মাদক ব্যবসায়ী সম্পর্কে তথ্য সরবরাহ এবং অধিদপ্তরের নিয়মিত সেবা গ্রহণের জন্য এই হটলাইন নম্বরটি চালু করা হয়েছে।",
            detailsEn = "Direct hotline for reporting narcotics dealers to Department of Narcotics Control field units and accessing departmental services.",
            keywords = listOf("01908888888", "০১৯০৮৮৮৮৮৮৮", "dnc", "narcotics", "drug", "মাদক", "মাদকদ্রব্য")
        ),

        // TIER 2 — জাতীয় নাগরিক তথ্য হাব ও জরুরি আইনি সহায়তা
        HelplineItem(
            number = "333",
            numberBn = "৩৩৩",
            titleBn = "সরকারি তথ্য ও সেবা (৩৩৩)",
            titleEn = "National Info & Citizen Service (333)",
            ministryBn = "এটুআই (a2i) • আইসিটি বিভাগ",
            ministryEn = "a2i / ICT Division",
            descriptionBn = "সরকারি সেবা প্রাপ্তির পদ্ধতি, জনপ্রতিনিধি ও কর্মকর্তা তথ্য, পর্যটন, জেলা তথ্য এবং সামাজিক সমস্যা প্রতিকার।",
            descriptionEn = "Official 24/7 hotline for public service procedures, official contacts, DC/UNO complaints, and disaster requests.",
            badgeLeftBn = "সরকারি তথ্য ও সেবা",
            badgeLeftEn = "Govt Info & Service",
            badgeRightBn = "২৪ ঘণ্টা সেবা",
            badgeRightEn = "24/7 Service",
            footerInfoBn = "২৪ ঘণ্টা • প্রবাসী: ০৯৬৬৬৭৮৯৩৩৩",
            footerInfoEn = "24/7 • Overseas: 09666789333",
            ctaBn = "কল করুন ৩৩৩ (Call 333 - Free)",
            ctaEn = "Call 333 (Citizen Info)",
            filterGroup = HelplineFilter.CITIZEN_INFO,
            isHeroCitizen = true,
            websiteUrl = "https://333.gov.bd/",
            altNumbersBn = "প্রবাসী কল: ০৯৬৬৬৭৮৯৩৩৩",
            sectorKey = "citizen",
            detailsBn = "দেশের নাগরিকেরা ৩৩৩ এবং প্রবাসীরা ০৯৬৬৬৭৮৯৩৩৩ নম্বরে কল করে সরকারি সেবা প্রাপ্তির পদ্ধতি, জনপ্রতিনিধি ও সরকারি কর্মচারীদের সঙ্গে যোগাযোগের তথ্য, বিভিন্ন এলাকার পর্যটনের স্থানসমূহ এবং বিভিন্ন জেলা সম্পর্কিত বিস্তারিত তথ্য জানতে পারবেন। ‘সরকারি তথ্য ও সেবা সব সময়’ স্লোগানে চালু কল সেন্টারের মাধ্যমে সামাজিক সমস্যার প্রতিকার ও দুর্যোগের সময় সাহায্যের জন্য জেলা প্রশাসক ও উপজেলা নির্বাহী অফিসারের কাছে অভিযোগ ও আবেদন জানানো যাবে।",
            detailsEn = "National 24/7 call centre (333 locally, 09666789333 abroad) for government service procedures, district info, DC/UNO grievance reporting, and disaster aid.",
            keywords = listOf("333", "৩৩৩", "09666789333", "info", "citizen", "a2i", "dc", "uno", "নাগরিক", "তথ্য")
        ),
        HelplineItem(
            number = "103",
            numberBn = "১০৩",
            titleBn = "বাংলাদেশ সুপ্রীম কোর্ট হেল্পলাইন",
            titleEn = "Supreme Court of Bangladesh Helpline",
            ministryBn = "বাংলাদেশ সুপ্রীম কোর্ট",
            ministryEn = "Supreme Court of Bangladesh",
            descriptionBn = "আদালত-সংক্রান্ত তথ্য, আইনি পরামর্শ, অভিযোগ দাখিল ও হোয়াটসঅ্যাপ সাপোর্ট সেবা।",
            descriptionEn = "Legal information, court guidance, and complaint filing via 103 or official WhatsApp numbers.",
            badgeLeftBn = "সুপ্রীম কোর্ট",
            badgeLeftEn = "Supreme Court",
            badgeRightBn = "আইনি ও আদালত সেবা",
            badgeRightEn = "Court Helpline",
            footerInfoBn = "সরাসরি কল ও হোয়াটসঅ্যাপ সেবা",
            footerInfoEn = "Direct Call & WhatsApp",
            ctaBn = "কল করুন ১০৩",
            ctaEn = "Call 103",
            filterGroup = HelplineFilter.HEALTH_LEGAL,
            websiteUrl = "https://supremecourt.gov.bd",
            altNumbersBn = "হোয়াটসঅ্যাপ: ০১৩১৬১৫৪২১৬, ০১৭৯৫৩৭৩৬৮০",
            sectorKey = "legal",
            detailsBn = "বাংলাদেশ সুপ্রীম কোর্ট, সুইডেন সরকার এবং ইউএনডিপি-এর যৌথ উদ্যোগে দেশের জনগণকে আইনি সেবা, পরামর্শ এবং আদালত-সংক্রান্ত তথ্য সহজে পৌঁছে দিতে সুপ্রীম কোর্ট হেল্পলাইন চালু করা হয়েছে। সেবাপ্রার্থী জনগণ হেল্পলাইন-১০৩ নম্বরে সরাসরি কল করতে পারবেন এবং হোয়াটসঅ্যাপ নম্বর ০১৩১৬১৫৪২১৬ ও ০১৭৯৫৩৭৩৬৮০-এর মাধ্যমে অভিযোগ দাখিল ও তথ্য সেবা নিতে পারবেন।",
            detailsEn = "Joint initiative of the Supreme Court of Bangladesh, Sweden, and UNDP delivering accessible court info and complaint filing via 103 and WhatsApp.",
            keywords = listOf("103", "১০৩", "supreme", "court", "law", "legal", "whatsapp", "সুপ্রীম কোর্ট", "আদালত", "আইনি")
        ),
        HelplineItem(
            number = "16699",
            numberBn = "১৬৬৯৯",
            titleBn = "জাতীয় আইনগত সহায়তা (লিগ্যাল এইড)",
            titleEn = "National Legal Aid Services (NLASO)",
            ministryBn = "জাতীয় আইনগত সহায়তা প্রদান সংস্থা",
            ministryEn = "Law & Justice Division (NLASO)",
            descriptionBn = "অসহায়, দরিদ্র ও নির্যাতিত নাগরিকদের সরকারি খরচে বিনামূল্যে আইনি পরামর্শ ও মামলা সহায়তা।",
            descriptionEn = "Toll-free government legal counseling and representation for disadvantaged citizens.",
            badgeLeftBn = "লিগ্যাল এইড (NLASO)",
            badgeLeftEn = "Legal Aid",
            badgeRightBn = "টোল-ফ্রি",
            badgeRightEn = "Toll-Free",
            footerInfoBn = "লংকোড: +৮৮০৯৬১২৩১৬৪৩০",
            footerInfoEn = "Longcode: +8809612316430",
            ctaBn = "কল করুন ১৬৬৯৯",
            ctaEn = "Call 16699",
            filterGroup = HelplineFilter.HEALTH_LEGAL,
            websiteUrl = "https://nlaso.gov.bd",
            altNumbersBn = "লংকোড: +৮৮০৯৬১২৩১৬৪৩০",
            sectorKey = "legal",
            detailsBn = "অসহায়, দরিদ্র ও নির্যাতিত মানুষের সরকারি আইনি সেবা নিশ্চিত করতে জাতীয় আইনগত সহায়তা প্রদান সংস্থার টোল-ফ্রি শর্টকোড ১৬৬৯৯ এবং লংকোড +৮৮০৯৬১২৩১৬৪৩০ চালু রয়েছে।",
            detailsEn = "Toll-free shortcode 16699 and longcode +8809612316430 operated by NLASO providing free legal advice and representation.",
            keywords = listOf("16699", "১৬৬৯৯", "16430", "+8809612316430", "legal", "law", "aid", "nlaso", "আইন", "আইনি সহায়তা")
        ),

        // TIER 3 — নাগরিক সেবা, পাসপোর্ট, প্রবাসী ও ইউটিলিটি হেল্পলাইন
        HelplineItem(
            number = "106",
            numberBn = "১০৬",
            titleBn = "দুর্নীতি দমন কমিশন (দুদক) হটলাইন",
            titleEn = "Anti-Corruption Commission (ACC) Hotline",
            ministryBn = "দুর্নীতি দমন কমিশন (দুদক)",
            ministryEn = "Anti-Corruption Commission",
            descriptionBn = "দুর্নীতি ও অনিয়মের তথ্য অফিস চলাকালীন যেকোনো মোবাইল বা টেলিফোন থেকে বিনা খরচে জানান।",
            descriptionEn = "Free hotline to report bribery, corruption, or irregularities during office hours.",
            badgeLeftBn = "দুদক (ACC)",
            badgeLeftEn = "ACC Hotline",
            badgeRightBn = "টোল-ফ্রি",
            badgeRightEn = "Free Call",
            footerInfoBn = "অফিস সময়: সকাল ৯টা - বিকেল ৫টা",
            footerInfoEn = "9:00 AM - 5:00 PM (Office Hours)",
            ctaBn = "কল করুন ১০৬",
            ctaEn = "Call 106",
            filterGroup = HelplineFilter.CITIZEN_INFO,
            websiteUrl = "https://acc.org.bd",
            sectorKey = "anti_corruption",
            detailsBn = "দুর্নীতি ও অনিয়মের তথ্য সরাসরি জানাতে চালু হয়েছে দুর্নীতি দমন কমিশনের (দুদক) হটলাইন ‘১০৬’। বিনা খরচে যেকোনো মোবাইল বা টেলিফোন থেকে অফিস চলাকালীন সকাল ৯টা থেকে বিকাল ৫টা পর্যন্ত এই নম্বরে ফ্রি কল করে দুর্নীতির তথ্য জানানো যাবে।",
            detailsEn = "Free Anti-Corruption Commission hotline (106) active 9:00 AM to 5:00 PM from any mobile or landline for reporting corruption.",
            keywords = listOf("106", "১০৬", "acc", "dudok", "corruption", "দুদক", "দুর্নীতি")
        ),
        HelplineItem(
            number = "16122",
            numberBn = "১৬১২২",
            titleBn = "নাগরিক ভূমিসেবা হটলাইন",
            titleEn = "Land Service & e-Namzari Helpline",
            ministryBn = "ভূমি মন্ত্রণালয়",
            ministryEn = "Ministry of Land",
            descriptionBn = "ই-নামজারি, খতিয়ান ও ম্যাপের আবেদন, অনলাইন ভূমি উন্নয়ন কর এবং ভূমি সংক্রান্ত আইনি পরামর্শ।",
            descriptionEn = "Official helpline for e-Namzari, Khatian/map applications, online land tax, and legal land guidance.",
            badgeLeftBn = "ভূমি মন্ত্রণালয়",
            badgeLeftEn = "Ministry of Land",
            badgeRightBn = "ভূমিসেবা",
            badgeRightEn = "Land Support",
            footerInfoBn = "বিদেশ থেকে: +৮৮০ ৯৬১২৩ ১৬১২২",
            footerInfoEn = "Abroad: +880 96123 16122",
            ctaBn = "কল করুন ১৬১২২",
            ctaEn = "Call 16122",
            filterGroup = HelplineFilter.CITIZEN_INFO,
            websiteUrl = "https://land.gov.bd",
            altNumbersBn = "বিদেশ থেকে: +৮৮০ ৯৬১২৩ ১৬১২২",
            sectorKey = "land",
            detailsBn = "হেল্পলাইন ১৬১২২ (বিদেশ থেকে +৮৮০ ৯৬১২৩ ১৬১২২) নম্বরে কল করে ভূমি সম্পর্কিত আইনি পরামর্শ, ই-নামজারি, খতিয়ান ও ম্যাপের আবেদন এবং ভূমি উন্নয়ন কর অনলাইনে প্রদানসহ যাবতীয় ভূমিসেবা ও অভিযোগ জানানো যাবে।",
            detailsEn = "Call 16122 (or +880 96123 16122 abroad) for legal land advice, e-Namzari, Khatian, maps, and online land tax support.",
            keywords = listOf("16122", "১৬১২২", "land", "namzari", "khajna", "khatian", "ভূমি", "নামজারি", "খতিয়ান")
        ),
        HelplineItem(
            number = "16445",
            numberBn = "১৬৪৪৫",
            titleBn = "পাসপোর্ট ও ই-পাসপোর্ট হেল্পলাইন",
            titleEn = "Passport & Immigration Helpline (DIP)",
            ministryBn = "ইমিগ্রেশন ও পাসপোর্ট অধিদপ্তর",
            ministryEn = "Dept. of Immigration & Passports",
            descriptionBn = "এমআরপি, এমআরভি ও ই-পাসপোর্টের আবেদন সংক্রান্ত হালনাগাদ তথ্য সপ্তাহে ৭ দিন ২৪ ঘণ্টা।",
            descriptionEn = "24/7 updates on MRP, MRV, and e-Passport applications locally and from abroad.",
            badgeLeftBn = "পাসপোর্ট অধিদপ্তর",
            badgeLeftEn = "Passport (DIP)",
            badgeRightBn = "২৪/৭ সচল",
            badgeRightEn = "24/7 Active",
            footerInfoBn = "২৪/৭ • বিদেশ থেকে: ০৯৬৬৬৭১৬৪৪৫",
            footerInfoEn = "24/7 • Abroad: 09666716445",
            ctaBn = "কল করুন ১৬৪৪৫",
            ctaEn = "Call 16445",
            filterGroup = HelplineFilter.CITIZEN_INFO,
            websiteUrl = "https://dip.gov.bd",
            altNumbersBn = "বিদেশ থেকে: ০৯৬৬৬৭১৬৪৪৫",
            sectorKey = "passport",
            detailsBn = "দেশের অভ্যন্তরে ১৬৪৪৫ নম্বরে এবং বিদেশ থেকে ০৯৬৬৬৭১৬৪৪৫ নম্বরে কল করলে এমআরপি, এমআরভি ও ই-পাসপোর্টের আবেদনসংক্রান্ত হালনাগাদ তথ্য সপ্তাহে ৭ দিন ২৪ ঘণ্টা পাওয়া যাবে।",
            detailsEn = "24/7 official passport helpline (16445 in BD, 09666716445 from abroad) for MRP, MRV, and e-Passport tracking.",
            keywords = listOf("16445", "১৬৪৪৫", "09666716445", "passport", "epassport", "dip", "পাসপোর্ট", "ই-পাসপোর্ট")
        ),
        HelplineItem(
            number = "16135",
            numberBn = "১৬১৩৫",
            titleBn = "প্রবাসী কল সেন্টার হেল্পলাইন",
            titleEn = "Probashi Expatriates Call Centre",
            ministryBn = "প্রবাসী কল্যাণ ও বৈদেশিক কর্মসংস্থান",
            ministryEn = "Ministry of Expatriates' Welfare",
            descriptionBn = "প্রবাসী কর্মী ও পরিবারের সমস্যা সমাধান, বৈদেশিক কর্মসংস্থান ও ঋণ সহায়তার টোল-ফ্রি তথ্য সেবা।",
            descriptionEn = "24/7 toll-free assistance for expatriate workers, families, overseas jobs, and loans.",
            badgeLeftBn = "প্রবাসী কল্যাণ",
            badgeLeftEn = "Expatriates Welfare",
            badgeRightBn = "টোল-ফ্রি ২৪/৭",
            badgeRightEn = "Toll-Free 24/7",
            footerInfoBn = "২৪ ঘণ্টা • বিদেশ: +৮৮০৯৬১০১০২০৩০",
            footerInfoEn = "24/7 • Abroad: +8809610102030",
            ctaBn = "কল করুন ১৬১৩৫",
            ctaEn = "Call 16135",
            filterGroup = HelplineFilter.CITIZEN_INFO,
            websiteUrl = "https://probashi.gov.bd",
            altNumbersBn = "বিদেশ থেকে: +৮৮০৯৬১০১০২০৩০",
            sectorKey = "expatriate",
            detailsBn = "প্রবাসী বাংলাদেশি কর্মী ও তাঁদের পরিবারের সমস্যা সমাধান, বৈদেশিক কর্মসংস্থান ও ঋণ সহায়তার তথ্যের জন্য প্রবাসী কল সেন্টারের টোল-ফ্রি নম্বর ১৬১৩৫ (বিদেশ থেকে +৮৮০৯৬১০১০২০৩০) ২৪ ঘণ্টা চালু রয়েছে।",
            detailsEn = "24/7 toll-free call centre (16135 locally, +8809610102030 abroad) supporting Bangladeshi expatriates and their families.",
            keywords = listOf("16135", "১৬১৩৫", "probashi", "expatriate", "migrant", "প্রবাসী", "বিদেশ")
        ),
        HelplineItem(
            number = "16999",
            numberBn = "১৬৯৯৯",
            titleBn = "বিদ্যুৎ বিভাগ গ্রাহক অভিযোগ হটলাইন",
            titleEn = "Power Division Customer Hotline",
            ministryBn = "বিদ্যুৎ বিভাগ",
            ministryEn = "Power Division",
            descriptionBn = "বিদ্যুৎ সংযোগ, বিল ও সেবা সংক্রান্ত যেকোনো অভিযোগ ও তথ্য জানান সপ্তাহে ৭ দিন ২৪ ঘণ্টা।",
            descriptionEn = "24/7 central electricity & power utility consumer complaint and service line.",
            badgeLeftBn = "বিদ্যুৎ বিভাগ",
            badgeLeftEn = "Power Division",
            badgeRightBn = "২৪/৭ অভিযোগ",
            badgeRightEn = "24/7 Support",
            footerInfoBn = "সপ্তাহে ৭ দিন ২৪ ঘণ্টা চালু",
            footerInfoEn = "Active 24 Hours, 7 Days",
            ctaBn = "কল করুন ১৬৯৯৯",
            ctaEn = "Call 16999",
            filterGroup = HelplineFilter.CITIZEN_INFO,
            websiteUrl = "https://powerdivision.gov.bd",
            sectorKey = "power",
            detailsBn = "বিদ্যুৎ বিভাগ সেবা সংক্রান্ত যেকোনো অভিযোগ এবং তথ্য জানাতে গ্রাহক অভিযোগ হটলাইন (১৬৯৯৯) সপ্তাহে ৭ দিন ২৪ ঘণ্টা চালু রয়েছে।",
            detailsEn = "24/7 customer grievance and information hotline (16999) for Power Division electricity services.",
            keywords = listOf("16999", "১৬৯৯৯", "power", "electricity", "bpdb", "বিদ্যুৎ")
        ),
        HelplineItem(
            number = "100",
            numberBn = "১০০",
            titleBn = "বিটিআরসি গ্রাহক অভিযোগ হটলাইন",
            titleEn = "BTRC Telecom Complaint Hotline",
            ministryBn = "বিটিআরসি (BTRC)",
            ministryEn = "BTRC Bangladesh",
            descriptionBn = "মোবাইল অপারেটর, ইন্টারনেট ও টেলিযোগাযোগ সেবা সংক্রান্ত অভিযোগ ও তথ্য সেবা।",
            descriptionEn = "24/7 consumer helpline for telecom, mobile network, and internet complaints.",
            badgeLeftBn = "বিটিআরসি (BTRC)",
            badgeLeftEn = "BTRC Telecom",
            badgeRightBn = "২৪/৭ সচল",
            badgeRightEn = "24/7 Active",
            footerInfoBn = "সপ্তাহে ৭ দিন ২৪ ঘণ্টা চালু",
            footerInfoEn = "Active 24 Hours, 7 Days",
            ctaBn = "কল করুন ১০০",
            ctaEn = "Call 100",
            filterGroup = HelplineFilter.CITIZEN_INFO,
            websiteUrl = "https://btrc.gov.bd",
            sectorKey = "telecom",
            detailsBn = "টেলিযোগাযোগ সেবা সংক্রান্ত যেকোনো অভিযোগ ও তথ্যের জন্য বিটিআরসি গ্রাহক অভিযোগ হটলাইন (১০০) সপ্তাহে ৭ দিন ২৪ ঘণ্টা চালু রয়েছে।",
            detailsEn = "BTRC 24/7 short-code (100) for submitting telecommunication and broadband service complaints.",
            keywords = listOf("100", "১০০", "btrc", "telecom", "internet", "sim", "বিটিআরসি", "টেলিযোগাযোগ", "ইন্টারনেট")
        ),
        HelplineItem(
            number = "16113",
            numberBn = "১৬১১৩",
            titleBn = "বিআইডব্লিউটিএ নৌ-যাত্রীসেবা হটলাইন",
            titleEn = "BIWTA Inland Water Transport Hotline",
            ministryBn = "বিআইডব্লিউটিএ (BIWTA)",
            ministryEn = "BIWTA Bangladesh",
            descriptionBn = "নৌ-পরিবহন যাত্রীদের পরিষেবা সংক্রান্ত প্রশ্ন, ঘাট-টার্মিনাল ও অন্যান্য জরুরি তথ্য সেবা।",
            descriptionEn = "Official helpline for river transport passengers, ferry/launch queries, and alerts.",
            badgeLeftBn = "বিআইডব্লিউটিএ",
            badgeLeftEn = "BIWTA",
            badgeRightBn = "নৌ-পরিবহন",
            badgeRightEn = "Water Transport",
            footerInfoBn = "যাত্রীসেবা ও জরুরি তথ্য",
            footerInfoEn = "Passenger Queries & Info",
            ctaBn = "কল করুন ১৬১১৩",
            ctaEn = "Call 16113",
            filterGroup = HelplineFilter.CITIZEN_INFO,
            websiteUrl = "https://biwta.gov.bd",
            sectorKey = "transport",
            detailsBn = "বাংলাদেশ অভ্যন্তরীণ নৌ-পরিবহন কর্তৃপক্ষ (BIWTA) যাত্রীদের পরিষেবা সংক্রান্ত প্রশ্ন এবং অন্যান্য জরুরি তথ্যের জন্য হটলাইন নম্বর ১৬১১৩ চালু করেছে।",
            detailsEn = "BIWTA passenger helpline 16113 for inland water transport inquiries and terminal alerts.",
            keywords = listOf("16113", "১৬১১৩", "biwta", "launch", "ferry", "river", "নৌ", "লঞ্চ", "বিআইডব্লিউটিএ")
        ),
        HelplineItem(
            number = "16131",
            numberBn = "১৬১৩১",
            titleBn = "সর্বজনীন পেনশন কর্তৃপক্ষ হেল্পলাইন",
            titleEn = "Universal Pension Authority (NPA)",
            ministryBn = "জাতীয় পেনশন কর্তৃপক্ষ",
            ministryEn = "National Pension Authority",
            descriptionBn = "সর্বজনীন পেনশন স্কিমে রেজিস্ট্রেশন থেকে সাবস্ক্রিপশন প্রদান সংক্রান্ত তাৎক্ষণিক প্রশ্ন ও সমাধান।",
            descriptionEn = "Instant support for Universal Pension registration, installments, and scheme rules.",
            badgeLeftBn = "পেনশন কর্তৃপক্ষ",
            badgeLeftEn = "Pension Authority",
            badgeRightBn = "শর্টকোড ১৬১৩১",
            badgeRightEn = "Shortcode 16131",
            footerInfoBn = "রেজিস্ট্রেশন ও কিস্তি সহায়তা",
            footerInfoEn = "Registration & Installment Help",
            ctaBn = "কল করুন ১৬১৩১",
            ctaEn = "Call 16131",
            filterGroup = HelplineFilter.CITIZEN_INFO,
            websiteUrl = "https://www.npa.gov.bd",
            sectorKey = "pension",
            detailsBn = "সর্বজনীন পেনশন স্কিমে রেজিস্ট্রেশন থেকে সাবস্ক্রিপশন প্রদান সংক্রান্ত তাৎক্ষণিক প্রশ্নের উত্তর প্রদানের জন্য জাতীয় পেনশন কর্তৃপক্ষ ৫ ডিজিটের শর্টকোড ১৬১৩১ চালু করেছে।",
            detailsEn = "5-digit helpline 16131 operated by the National Pension Authority for Universal Pension registration and payment queries.",
            keywords = listOf("16131", "১৬১৩১", "pension", "npa", "upension", "পেনশন", "সর্বজনীন")
        ),
        HelplineItem(
            number = "16109",
            numberBn = "১৬১০৯",
            titleBn = "বাংলাদেশ কর্মচারী কল্যাণ বোর্ড",
            titleEn = "Bangladesh Employees Welfare Board (BKKB)",
            ministryBn = "কর্মচারী কল্যাণ বোর্ড (BKKB)",
            ministryEn = "BKKB Bangladesh",
            descriptionBn = "সরকারি কর্মচারীদের কল্যাণ ভাতা, চিকিৎসা ও শিক্ষাবৃত্তি সেবা সম্পর্কিত তথ্য ও হেল্পলাইন।",
            descriptionEn = "Help desk for government employee welfare grants, medical aid, and stipends.",
            badgeLeftBn = "কর্মচারী কল্যাণ বোর্ড",
            badgeLeftEn = "BKKB",
            badgeRightBn = "অফিস সময়",
            badgeRightEn = "Office Hours",
            footerInfoBn = "সকাল ৯টা - বিকেল ৪টা • +৮৮০৯৬৩৯৬৬৬৩৩৩",
            footerInfoEn = "9 AM - 4 PM • +8809639666333",
            ctaBn = "কল করুন ১৬১০৯",
            ctaEn = "Call 16109",
            filterGroup = HelplineFilter.CITIZEN_INFO,
            websiteUrl = "https://bkkb.gov.bd",
            altNumbersBn = "সার্ভিস নম্বর: +৮৮০৯৬৩৯৬৬৬৩৩৩",
            sectorKey = "welfare",
            detailsBn = "বাংলাদেশ কর্মচারী কল্যাণ বোর্ডের সেবা সম্পর্কিত বিভিন্ন তথ্য পেতে হেল্পলাইন সার্ভিস নম্বর +৮৮০৯৬৩৯৬৬৬৩৩৩ ও হটলাইন নম্বর ১৬১০৯ (অফিস চলাকালীন সময় সকাল ৯টা থেকে বিকেল ৪টা) চালু রয়েছে।",
            detailsEn = "BKKB support lines 16109 and +8809639666333 (9:00 AM - 4:00 PM) for employee welfare benefits.",
            keywords = listOf("16109", "১৬১০৯", "+8809639666333", "bkkb", "employee", "welfare", "কর্মচারী", "কল্যাণ")
        ),
        HelplineItem(
            number = "16171",
            numberBn = "১৬১৭১",
            titleBn = "মুক্তিযোদ্ধা কল্যাণ ট্রাস্ট হেল্পলাইন",
            titleEn = "Freedom Fighter Welfare Trust (BFFWT)",
            ministryBn = "বাংলাদেশ মুক্তিযোদ্ধা কল্যাণ ট্রাস্ট",
            ministryEn = "BFFWT Bangladesh",
            descriptionBn = "রাষ্ট্রীয় সম্মানী ভাতা, অনলাইন তথ্য ফরম পূরণ ও ব্যাংক একাউন্ট সংক্রান্ত সহায়তা।",
            descriptionEn = "Office-hours support for freedom fighter honorarium forms and bank account updates.",
            badgeLeftBn = "মুক্তিযোদ্ধা কল্যাণ ট্রাস্ট",
            badgeLeftEn = "BFFWT",
            badgeRightBn = "ভাতা সহায়তা",
            badgeRightEn = "Honorarium Info",
            footerInfoBn = "অফিস চলাকালীন সময় সচল",
            footerInfoEn = "Active During Office Hours",
            ctaBn = "কল করুন ১৬১৭১",
            ctaEn = "Call 16171",
            filterGroup = HelplineFilter.CITIZEN_INFO,
            websiteUrl = "https://bffwt.gov.bd",
            sectorKey = "welfare",
            detailsBn = "বাংলাদেশ মুক্তিযোদ্ধা কল্যাণ ট্রাস্ট হতে রাষ্ট্রীয় সম্মানী ভাতাপ্রাপ্তদের অনলাইন তথ্য ফরম পূরণ এবং ভাতাপ্রাপ্তির ব্যাংক একাউন্ট নম্বর সংক্রান্ত তথ্যের জন্য অফিস চলাকালীন সময়ে ১৬১৭১ নম্বরে যোগাযোগ করা যাবে।",
            detailsEn = "Office-hours helpline 16171 for state honorarium recipients under Bangladesh Freedom Fighter Welfare Trust.",
            keywords = listOf("16171", "১৬১৭১", "bffwt", "freedom", "ভাতা", "মুক্তিযোদ্ধা")
        ),
        HelplineItem(
            number = "16575",
            numberBn = "১৬৫৭৫",
            titleBn = "ই-জিপি (e-GP) সরকারি ক্রয় হেল্পলাইন",
            titleEn = "e-GP Public Procurement Help Desk",
            ministryBn = "বিপিপিএ (BPPA / e-GP)",
            ministryEn = "BPPA (e-GP)",
            descriptionBn = "ই-জিপি ওয়েব পোর্টালের মাধ্যমে দরপত্র ও সরকারি ক্রয় সংক্রান্ত কার্যক্রমে ২৪/৭ সহায়তা।",
            descriptionEn = "24/7 technical assistance for e-GP electronic government procurement and tenders.",
            badgeLeftBn = "ই-জিপি পোর্টাল",
            badgeLeftEn = "e-GP Portal",
            badgeRightBn = "২৪/৭ হেল্পলাইন",
            badgeRightEn = "24/7 Help Desk",
            footerInfoBn = "২৪ ঘণ্টা ই-জিপি সহায়তা",
            footerInfoEn = "24 Hours e-GP Assistance",
            ctaBn = "কল করুন ১৬৫৭৫",
            ctaEn = "Call 16575",
            filterGroup = HelplineFilter.CITIZEN_INFO,
            websiteUrl = "https://eprocure.gov.bd",
            sectorKey = "procurement",
            detailsBn = "ই-জিপি (e-GP) ওয়েব পোর্টালের মাধ্যমে ক্রয়কারী সংস্থা ও দরদাতাদের ক্রয় সংক্রান্ত কার্যক্রমে সহায়তার জন্য ই-জিপি হেল্পলাইন নম্বর ১৬৫৭৫-এর ২৪ ঘণ্টা কার্যক্রম চালু থাকে।",
            detailsEn = "24/7 e-GP help desk (16575) supporting procuring entities and bidders across Bangladesh.",
            keywords = listOf("16575", "১৬৫৭৫", "egp", "e-gp", "eprocure", "tender", "bppa", "দরপত্র", "ই-জিপি")
        ),
        HelplineItem(
            number = "16357",
            numberBn = "১৬৩৫৭",
            titleBn = "তথ্য কমিশন হেল্পলাইন",
            titleEn = "Information Commission Bangladesh",
            ministryBn = "তথ্য কমিশন বাংলাদেশ",
            ministryEn = "Information Commission",
            descriptionBn = "তথ্য অধিকার আইন ও তথ্য কমিশন সংক্রান্ত যোগাযোগ এবং তথ্য প্রাপ্তি সহায়তা।",
            descriptionEn = "Official helpline for the Right to Information Act and Information Commission queries.",
            badgeLeftBn = "তথ্য কমিশন",
            badgeLeftEn = "Info Commission",
            badgeRightBn = "তথ্য অধিকার",
            badgeRightEn = "RTI Support",
            footerInfoBn = "তথ্য অধিকার ও অফিস সহায়তা",
            footerInfoEn = "RTI Inquiry Support",
            ctaBn = "কল করুন ১৬৩৫৭",
            ctaEn = "Call 16357",
            filterGroup = HelplineFilter.CITIZEN_INFO,
            websiteUrl = "https://www.infocom.gov.bd",
            sectorKey = "info",
            detailsBn = "তথ্য অধিকার আইন অনুযায়ী নাগরিকদের তথ্য প্রাপ্তি ও তথ্য কমিশন বাংলাদেশ সংক্রান্ত প্রয়োজনীয় যোগাযোগের জন্য অফিসিয়াল হেল্পলাইন নম্বর ১৬৩৫৭ ব্যবহার করা হয়।",
            detailsEn = "Official helpline 16357 of the Information Commission Bangladesh for Right to Information inquiries.",
            keywords = listOf("16357", "১৬৩৫৭", "infocom", "rti", "information", "তথ্য কমিশন", "তথ্য")
        )
    )

    fun getCitizenTips(): List<CitizenTip> = listOf(
        CitizenTip(
            titleEn = "Universal Smart NID & Voter Services",
            titleBn = "স্মার্ট এনআইডি ও অনলাইন কপি",
            bodyEn = "Check your 10-digit Smart NID card status, request corrections, or download voter info directly via services.nidw.gov.bd.",
            bodyBn = "আপনার স্মার্ট এনআইডি কার্ডের অবস্থা, তথ্য সংশোধন ও অনলাইন কপি ডাউনলোড করুন সরাসরি services.nidw.gov.bd পোর্টালে।",
            targetUrl = "https://services.nidw.gov.bd",
            targetTitle = "NID Service (Election Commission)"
        ),
        CitizenTip(
            titleEn = "e-Porcha & Online Khajna (Land Tax)",
            titleBn = "ই-পর্চা ও অনলাইন ভূমি কর (খাজনা)",
            bodyEn = "Apply for certified RS/CS/BS Khatian copies or pay Land Development Tax (Dakhila) from home on land.gov.bd.",
            bodyBn = "ঘরে বসেই খতিয়ানের সত্যায়িত কপি আবেদন ও অনলাইন দাখিলা পরিশোধ করুন land.gov.bd পোর্টালে।",
            targetUrl = "https://land.gov.bd",
            targetTitle = "Smart Land Service Portal"
        ),
        CitizenTip(
            titleEn = "Dial 333 for Any Public Info",
            titleBn = "যেকোনো সরকারি তথ্যের জন্য ডায়াল ৩৩৩",
            bodyEn = "Need a DC/UNO contact number or civic service procedure? Call 333 toll-free 24/7 from any mobile network.",
            bodyBn = "জেলা প্রশাসক বা সরকারি সেবার নিয়মকানুন জানতে যেকোনো মোবাইল থেকে ২৪/৭ টোল-ফ্রি কল করুন ৩৩৩ নম্বরে।",
            targetUrl = "https://bangladesh.gov.bd",
            targetTitle = "Bangladesh National Portal"
        )
    )

    fun matchesSearch(website: GovWebsite, rawQuery: String): Boolean =
        Companion.matchesSearch(website, rawQuery)

    fun matchesDistrictSearch(district: DistrictPortal, rawQuery: String): Boolean =
        Companion.matchesDistrictSearch(district, rawQuery)

    fun matchesHelplineSearch(helpline: HelplineItem, rawQuery: String): Boolean =
        Companion.matchesHelplineSearch(helpline, rawQuery)

    companion object {
        fun normalizeUrlKey(url: String): String =
            url.trim()
                .lowercase()
                .removePrefix("https://")
                .removePrefix("http://")
                .removePrefix("www.")
                .trimEnd('/')

        fun matchesSearch(
            website: GovWebsite,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): Boolean {
            val tokens = expandBanglishTokens(rawQuery)
            if (tokens.isEmpty()) return true
            val haystack = buildString {
                append(website.titleEn.lowercase()).append(' ')
                append(website.titleBn.lowercase()).append(' ')
                append(website.description.lowercase()).append(' ')
                append(website.descriptionBn.lowercase()).append(' ')
                append(website.url.lowercase()).append(' ')
                append(website.categoryNameEn.lowercase()).append(' ')
                append(website.categoryNameBn.lowercase()).append(' ')
                append(website.authorityLabel.lowercase()).append(' ')
                append(website.authorityLabelBn.lowercase()).append(' ')
                website.keywords.forEach { append(it.lowercase()).append(' ') }
            }
            val haystackWords = if (enableTypoTolerance) {
                haystack.split(Regex("[\\s/.,()\\-:]+")).filter { it.length >= 3 }
            } else {
                emptyList()
            }

            return tokens.all { tokenGroup ->
                tokenGroup.any { variant ->
                    haystack.contains(variant) || (
                        enableTypoTolerance &&
                            variant.length >= 4 &&
                            variant.all { it.code in 97..122 } &&
                            haystackWords.any { word ->
                                word.all { it.code in 97..122 } &&
                                    isFuzzyWordMatch(variant, word)
                            }
                        )
                }
            }
        }

        fun matchesDistrictSearch(
            district: DistrictPortal,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): Boolean {
            val tokens = expandBanglishTokens(rawQuery)
            if (tokens.isEmpty()) return true
            val haystack = buildString {
                append(district.nameEn.lowercase()).append(' ')
                append(district.nameBn.lowercase()).append(' ')
                append(district.divisionEn.lowercase()).append(' ')
                append(district.divisionBn.lowercase()).append(' ')
                append(district.url.lowercase()).append(' ')
                append("district zila jela বিভাগ জেলা")
            }
            val words = if (enableTypoTolerance) {
                haystack.split(Regex("[\\s/.,()\\-:]+")).filter { it.length >= 3 }
            } else emptyList()

            return tokens.all { tokenGroup ->
                tokenGroup.any { variant ->
                    haystack.contains(variant) || (
                        enableTypoTolerance &&
                            variant.length >= 4 &&
                            variant.all { it.code in 97..122 } &&
                            words.any { w -> w.all { it.code in 97..122 } && isFuzzyWordMatch(variant, w) }
                        )
                }
            }
        }

        fun matchesHelplineSearch(helpline: HelplineItem, rawQuery: String): Boolean {
            val tokens = expandBanglishTokens(rawQuery)
            if (tokens.isEmpty()) return true
            val haystack = buildString {
                append(helpline.number.lowercase()).append(' ')
                append(helpline.numberBn.lowercase()).append(' ')
                append(helpline.altNumbersBn.lowercase()).append(' ')
                append(helpline.websiteUrl.lowercase()).append(' ')
                append(helpline.titleBn.lowercase()).append(' ')
                append(helpline.titleEn.lowercase()).append(' ')
                append(helpline.ministryBn.lowercase()).append(' ')
                append(helpline.ministryEn.lowercase()).append(' ')
                append(helpline.descriptionBn.lowercase()).append(' ')
                append(helpline.descriptionEn.lowercase()).append(' ')
                append(helpline.detailsBn.lowercase()).append(' ')
                append(helpline.detailsEn.lowercase()).append(' ')
                helpline.keywords.forEach { append(it.lowercase()).append(' ') }
            }
            return tokens.all { tokenGroup ->
                tokenGroup.any { variant -> haystack.contains(variant) }
            }
        }

        fun matchesAdminName(nameEn: String, nameBn: String, rawQuery: String): Boolean {
            val tokens = expandBanglishTokens(rawQuery)
            if (tokens.isEmpty()) return true
            val haystack = "${nameEn.lowercase()} ${nameBn.lowercase()}"
            return tokens.all { tokenGroup ->
                tokenGroup.any { variant -> haystack.contains(variant) }
            }
        }

        fun matchesForceSearch(
            item: ForceAgencyItem,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): Boolean {
            val tokens = expandBanglishTokens(rawQuery)
            if (tokens.isEmpty()) return true
            val haystack = buildString {
                append(item.nameBn.lowercase()).append(' ')
                append(item.nameEn.lowercase()).append(' ')
                append(item.categoryBn.lowercase()).append(' ')
                append(item.categoryEn.lowercase()).append(' ')
                append(item.summaryBn.lowercase()).append(' ')
                append(item.summaryEn.lowercase()).append(' ')
                append(item.website.lowercase()).append(' ')
            }
            val words = if (enableTypoTolerance) {
                haystack.split(Regex("[\\s/.,()\\-:]+")).filter { it.length >= 3 }
            } else emptyList()

            return tokens.all { tokenGroup ->
                tokenGroup.any { variant ->
                    haystack.contains(variant) || (
                        enableTypoTolerance &&
                            variant.length >= 4 &&
                            variant.all { it.code in 97..122 } &&
                            words.any { w -> w.all { it.code in 97..122 } && isFuzzyWordMatch(variant, w) }
                        )
                }
            }
        }

        fun matchesMinistrySearch(item: MinistryDirectoryItem, rawQuery: String): Boolean {
            val tokens = expandBanglishTokens(rawQuery)
            if (tokens.isEmpty()) return true
            val haystack = "${item.nameBn.lowercase()} ${item.nameEn.lowercase()} ${item.url.lowercase()}"
            return tokens.all { tokenGroup ->
                tokenGroup.any { variant -> haystack.contains(variant) }
            }
        }

        fun matchesDepartmentUnitSearch(item: DepartmentUnit, rawQuery: String): Boolean {
            val tokens = expandBanglishTokens(rawQuery)
            if (tokens.isEmpty()) return true
            val haystack = buildString {
                append(item.nameBn.lowercase()).append(' ')
                append(item.nameEn.lowercase()).append(' ')
                append(item.parentMinistryBn.lowercase()).append(' ')
                append(item.parentMinistryEn.lowercase()).append(' ')
                append(item.url.lowercase())
            }
            return tokens.all { tokenGroup ->
                tokenGroup.any { variant -> haystack.contains(variant) }
            }
        }

        fun matchesCitizenServiceSearch(
            item: CitizenServiceItem,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): Boolean {
            val tokens = expandBanglishTokens(rawQuery)
            if (tokens.isEmpty()) return true
            val haystack = buildString {
                append(item.nameBn.lowercase()).append(' ')
                append(item.nameEn.lowercase()).append(' ')
                append(item.departmentBn.lowercase()).append(' ')
                append(item.departmentEn.lowercase()).append(' ')
                append(item.categoryBn.lowercase()).append(' ')
                append(item.categoryEn.lowercase()).append(' ')
                append(item.hotline.lowercase()).append(' ')
                append(item.url.lowercase())
            }
            val words = if (enableTypoTolerance) {
                haystack.split(Regex("[\\s/.,()\\-:]+")).filter { it.length >= 3 }
            } else emptyList()

            return tokens.all { tokenGroup ->
                tokenGroup.any { variant ->
                    haystack.contains(variant) || (
                        enableTypoTolerance &&
                            variant.length >= 4 &&
                            variant.all { it.code in 97..122 } &&
                            words.any { w -> w.all { it.code in 97..122 } && isFuzzyWordMatch(variant, w) }
                        )
                }
            }
        }

        fun searchGlobalAdminUnits(
            directory: BdAdminDirectory?,
            rawQuery: String,
            limit: Int = 36
        ): List<GlobalAdminSearchMatch> {
            val q = rawQuery.trim()
            if (directory == null || q.isBlank()) return emptyList()
            val matches = mutableListOf<GlobalAdminSearchMatch>()
            outer@ for (div in directory.divisions) {
                if (matchesAdminName(div.nameEn, div.nameBn, q)) {
                    matches.add(
                        GlobalAdminSearchMatch(
                            id = "g_div_${div.id}",
                            typeLabelEn = "Division",
                            typeLabelBn = "বিভাগ",
                            titleEn = "${div.nameEn} Division",
                            titleBn = "${div.nameBn} বিভাগ",
                            subtitleEn = "${div.districtCount} Districts • ${div.upazilaCount} Upazilas",
                            subtitleBn = "${div.districtCount}টি জেলা • ${div.upazilaCount}টি উপজেলা",
                            divisionId = div.id
                        )
                    )
                }
                if (matches.size >= limit) break@outer
                for (dist in div.districts) {
                    for (upz in dist.upazilas) {
                        if (matchesAdminName(upz.nameEn, upz.nameBn, q)) {
                            val domainSuffix = if (upz.domainDisplay.isNotBlank()) " • ${upz.domainDisplay}" else ""
                            matches.add(
                                GlobalAdminSearchMatch(
                                    id = "g_upz_${upz.id}",
                                    typeLabelEn = "Upazila",
                                    typeLabelBn = "উপজেলা",
                                    titleEn = "${upz.nameEn} Upazila",
                                    titleBn = "${upz.nameBn} উপজেলা",
                                    subtitleEn = "${dist.nameEn}, ${div.nameEn}$domainSuffix",
                                    subtitleBn = "${dist.nameBn}, ${div.nameBn}$domainSuffix",
                                    divisionId = div.id,
                                    districtId = dist.id,
                                    upazilaId = upz.id,
                                    url = upz.url.takeIf { it.isNotBlank() }
                                )
                            )
                        }
                        if (matches.size >= limit) break@outer
                        for ((uIdx, unionName) in upz.unions.withIndex()) {
                            if (unionName.contains(q, ignoreCase = true)) {
                                matches.add(
                                    GlobalAdminSearchMatch(
                                        id = "g_union_${upz.id}_$uIdx",
                                        typeLabelEn = "Union",
                                        typeLabelBn = "ইউনিয়ন",
                                        titleEn = unionName,
                                        titleBn = unionName,
                                        subtitleEn = "${upz.nameEn} Upazila • ${dist.nameEn} District",
                                        subtitleBn = "${upz.nameBn} উপজেলা • ${dist.nameBn} জেলা",
                                        divisionId = div.id,
                                        districtId = dist.id,
                                        upazilaId = upz.id
                                    )
                                )
                                if (matches.size >= limit) break@outer
                            }
                        }
                    }
                }
            }
            return matches
        }

        fun rankSearchWebsites(
            websites: List<GovWebsite>,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): List<GovWebsite> {
            val q = rawQuery.trim().lowercase()
            if (q.isEmpty()) return websites
            return websites
                .filter { matchesSearch(it, q, enableTypoTolerance) }
                .sortedByDescending { site ->
                    var score = 0
                    val tEn = site.titleEn.lowercase()
                    val tBn = site.titleBn.lowercase()
                    val catEn = site.categoryNameEn.lowercase()
                    val catBn = site.categoryNameBn.lowercase()
                    if (tEn.startsWith(q) || tBn.startsWith(q)) score += 140
                    else if (tEn.split(' ', '-').any { it.startsWith(q) } || tBn.split(' ', '-').any { it.startsWith(q) }) score += 110
                    else if (tEn.contains(q) || tBn.contains(q)) score += 80
                    if (site.keywords.any { it.lowercase() == q }) score += 95
                    else if (site.keywords.any { it.lowercase().startsWith(q) }) score += 65
                    else if (site.keywords.any { it.lowercase().contains(q) }) score += 35
                    if (catEn.contains(q) || catBn.contains(q)) score += 25
                    if (site.domainDisplay.lowercase().contains(q)) score += 30
                    if (site.popular) score += 12
                    score
                }
        }

        fun matchesHomeOrgSearch(
            item: HomeOrgItem,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): Boolean {
            val tokens = expandBanglishTokens(rawQuery)
            if (tokens.isEmpty()) return true
            val haystack = buildString {
                append(item.nameBn.lowercase()).append(' ')
                append(item.nameEn.lowercase()).append(' ')
                append(item.descBn.lowercase()).append(' ')
                append(item.descEn.lowercase()).append(' ')
                append(item.badgeBn.lowercase()).append(' ')
                append(item.badgeEn.lowercase()).append(' ')
                append(item.hotline.lowercase()).append(' ')
                append(item.swiftCode.lowercase()).append(' ')
                append(item.appName.lowercase()).append(' ')
                append(item.bankCategory.lowercase()).append(' ')
                append(item.url.lowercase()).append(' ')
                item.keywords.forEach { append(it.lowercase()).append(' ') }
                item.subItems.forEach {
                    append(it.nameBn.lowercase()).append(' ')
                    append(it.nameEn.lowercase()).append(' ')
                    append(it.url.lowercase()).append(' ')
                }
            }
            val words = if (enableTypoTolerance) {
                haystack.split(Regex("[\\s/.,()\\-:]+")).filter { it.length >= 3 }
            } else emptyList()

            return tokens.all { tokenGroup ->
                tokenGroup.any { variant ->
                    haystack.contains(variant) || (
                        enableTypoTolerance &&
                            variant.length >= 4 &&
                            variant.all { it.code in 97..122 } &&
                            words.any { w -> w.all { it.code in 97..122 } && isFuzzyWordMatch(variant, w) }
                        )
                }
            }
        }

        fun rankSearchHomeOrgItems(
            items: List<HomeOrgItem>,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): List<HomeOrgItem> {
            val q = rawQuery.trim().lowercase()
            if (q.isEmpty()) return items
            return items
                .filter { matchesHomeOrgSearch(it, q, enableTypoTolerance) }
                .sortedByDescending { item ->
                    var score = 0
                    val nBn = item.nameBn.lowercase()
                    val nEn = item.nameEn.lowercase()
                    if (nBn.startsWith(q) || nEn.startsWith(q)) score += 140
                    else if (nBn.contains(q) || nEn.contains(q)) score += 90
                    if (item.swiftCode.equals(q, ignoreCase = true)) score += 150
                    else if (item.swiftCode.isNotBlank() && item.swiftCode.lowercase().contains(q)) score += 95
                    if (item.hotline == q) score += 130
                    if (item.appName.isNotBlank() && item.appName.lowercase().contains(q)) score += 90
                    if (item.keywords.any { it.lowercase() == q }) score += 80
                    else if (item.keywords.any { it.lowercase().contains(q) }) score += 45
                    if (item.domainDisplay.lowercase().contains(q)) score += 30
                    if (item.logoUrl.isNotBlank()) score += 8
                    score
                }
        }

        fun matchesHospitalSearch(
            item: MedicalHospitalItem,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): Boolean {
            val tokens = expandBanglishTokens(rawQuery)
            if (tokens.isEmpty()) return true
            val haystack = buildString {
                append(item.nameBn.lowercase()).append(' ')
                append(item.nameEn.lowercase()).append(' ')
                append(item.areaBn.lowercase()).append(' ')
                append(item.areaEn.lowercase()).append(' ')
                append(item.division.lowercase()).append(' ')
                append(item.category.lowercase()).append(' ')
                append(item.websiteUrl.lowercase()).append(' ')
                append(item.hotline.lowercase()).append(' ')
                item.keywords.forEach { append(it.lowercase()).append(' ') }
            }
            val words = if (enableTypoTolerance) {
                haystack.split(Regex("[\\s/.,()\\-:]+")).filter { it.length >= 3 }
            } else emptyList()
            return tokens.all { tokenGroup ->
                tokenGroup.any { variant ->
                    haystack.contains(variant) || (
                        enableTypoTolerance &&
                            variant.length >= 4 &&
                            variant.all { it.code in 97..122 } &&
                            words.any { w -> w.all { it.code in 97..122 } && isFuzzyWordMatch(variant, w) }
                        )
                }
            }
        }

        fun matchesPublicUniversitySearch(
            item: PublicUniversityItem,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): Boolean {
            val tokens = expandBanglishTokens(rawQuery)
            if (tokens.isEmpty()) return true
            val haystack = buildString {
                append(item.nameBn.lowercase()).append(' ')
                append(item.nameEn.lowercase()).append(' ')
                append(item.shortName.lowercase()).append(' ')
                append(item.location.lowercase()).append(' ')
                append(item.website.lowercase()).append(' ')
                append(item.categoryBn.lowercase()).append(' ')
                append(item.categoryEn.lowercase()).append(' ')
            }
            val words = if (enableTypoTolerance) {
                haystack.split(Regex("[\\s/.,()\\-:]+")).filter { it.length >= 3 }
            } else emptyList()
            return tokens.all { tokenGroup ->
                tokenGroup.any { variant ->
                    haystack.contains(variant) || (
                        enableTypoTolerance &&
                            variant.length >= 4 &&
                            variant.all { it.code in 97..122 } &&
                            words.any { w -> w.all { it.code in 97..122 } && isFuzzyWordMatch(variant, w) }
                        )
                }
            }
        }

        fun matchesPrivateInternationalUniversitySearch(
            item: PrivateInternationalUniversityItem,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): Boolean {
            val tokens = expandBanglishTokens(rawQuery)
            if (tokens.isEmpty()) return true
            val haystack = buildString {
                append(item.nameBn.lowercase()).append(' ')
                append(item.nameEn.lowercase()).append(' ')
                append(item.website.lowercase()).append(' ')
                append(item.categoryBn.lowercase()).append(' ')
                append(item.categoryEn.lowercase()).append(' ')
                append(item.serial.toString())
            }
            val words = if (enableTypoTolerance) {
                haystack.split(Regex("[\\s/.,()\\-:]+")).filter { it.length >= 3 }
            } else emptyList()
            return tokens.all { tokenGroup ->
                tokenGroup.any { variant ->
                    haystack.contains(variant) || (
                        enableTypoTolerance &&
                            variant.length >= 4 &&
                            variant.all { it.code in 97..122 } &&
                            words.any { w -> w.all { it.code in 97..122 } && isFuzzyWordMatch(variant, w) }
                        )
                }
            }
        }

        fun buildSearchSuggestions(
            rawQuery: String,
            websites: List<GovWebsite>,
            districts: List<DistrictPortal>,
            helplines: List<HelplineItem>,
            adminDirectory: BdAdminDirectory?,
            customSuggestions: List<CustomSearchSuggestion> = emptyList(),
            forcesAgencies: List<ForceAgencyItem> = emptyList(),
            ministries: List<MinistryDirectoryItem> = emptyList(),
            departmentGroups: List<MinistryDepartmentGroup> = emptyList(),
            citizenServices: List<CitizenServiceItem> = emptyList(),
            homeOrgItems: List<HomeOrgItem> = emptyList(),
            isBangla: Boolean,
            enableTypoTolerance: Boolean = true,
            limit: Int = 8
        ): List<SearchSuggestion> {
            val q = rawQuery.trim().lowercase()
            if (q.isEmpty()) return emptyList()
            val results = mutableListOf<SearchSuggestion>()
            val seenIds = mutableSetOf<String>()

            // 0. Admin-configured custom suggestions first
            customSuggestions.filter { cs ->
                val hay = "${cs.keyword} ${cs.titleEn} ${cs.titleBn} ${cs.subtitleEn} ${cs.subtitleBn}".lowercase()
                hay.contains(q) || expandBanglishTokens(q).all { grp -> grp.any { hay.contains(it) } }
            }.take(3).forEach { cs ->
                val title = if (isBangla) cs.titleBn else cs.titleEn
                val key = "custom_sug_${cs.id}"
                if (seenIds.add(key)) {
                    results.add(
                        SearchSuggestion(
                            id = key,
                            title = title,
                            subtitle = if (isBangla) cs.subtitleBn else cs.subtitleEn,
                            badge = if (isBangla) cs.badgeBn else cs.badgeEn,
                            target = SearchSuggestionTarget.OpenPortal(
                                title = title,
                                url = cs.targetUrl,
                                itemId = null,
                                subtitle = if (isBangla) cs.subtitleBn else cs.subtitleEn
                            )
                        )
                    )
                }
            }

            // 1. Top matching websites & government offices
            rankSearchWebsites(websites, q, enableTypoTolerance).take(4).forEach { site ->
                val title = if (isBangla) site.titleBn else site.titleEn
                val key = "site_${site.id}"
                if (seenIds.add(key)) {
                    results.add(
                        SearchSuggestion(
                            id = key,
                            title = title,
                            subtitle = "${if (isBangla) site.categoryNameBn else site.categoryNameEn} • ${site.domainDisplay}",
                            badge = if (isBangla) site.badgeTextBn else site.badgeText,
                            target = SearchSuggestionTarget.OpenPortal(
                                title = title,
                                url = site.url,
                                itemId = site.id,
                                website = site,
                                subtitle = if (isBangla) site.descriptionBn else site.description
                            )
                        )
                    )
                }
            }

            // 1B. Top matching Home Catalog Organizations (Banks, Education Boards, Corporations, Commissions, etc.)
            rankSearchHomeOrgItems(homeOrgItems, q, enableTypoTolerance)
                .take(3)
                .forEach { org ->
                    val title = if (isBangla) org.nameBn else org.nameEn
                    val key = "org_${org.id}"
                    if (seenIds.add(key)) {
                        results.add(
                            SearchSuggestion(
                                id = key,
                                title = title,
                                subtitle = org.domainDisplay,
                                badge = if (isBangla) {
                                    org.badgeBn.ifBlank { "সরকারি প্রতিষ্ঠান" }
                                } else {
                                    org.badgeEn.ifBlank { "Organization" }
                                },
                                target = SearchSuggestionTarget.OpenPortal(
                                    title = title,
                                    url = org.url,
                                    itemId = org.id,
                                    subtitle = if (isBangla) org.descBn else org.descEn
                                )
                            )
                        )
                    }
                }

            // 1C. Top matching Citizen Services & City Corporations
            citizenServices.filter { matchesCitizenServiceSearch(it, q, enableTypoTolerance) }
                .take(3)
                .forEach { svc ->
                    val title = if (isBangla) svc.nameBn else svc.nameEn
                    val key = "citsvc_${svc.id}"
                    if (seenIds.add(key)) {
                        results.add(
                            SearchSuggestion(
                                id = key,
                                title = title,
                                subtitle = "${if (isBangla) svc.categoryBn else svc.categoryEn} • ${svc.domainDisplay}",
                                badge = if (isBangla) "নাগরিক সেবা" else "Citizen",
                                target = SearchSuggestionTarget.OpenPortal(
                                    title = title,
                                    url = svc.url,
                                    itemId = null,
                                    subtitle = if (isBangla) svc.departmentBn else svc.departmentEn
                                )
                            )
                        )
                    }
                }

            // 2. Top matching Forces & Agencies
            forcesAgencies.filter { matchesForceSearch(it, q, enableTypoTolerance) }.take(2).forEach { force ->
                val title = if (isBangla) force.nameBn else force.nameEn
                val key = "force_${force.id}"
                if (seenIds.add(key)) {
                    results.add(
                        SearchSuggestion(
                            id = key,
                            title = title,
                            subtitle = "${if (isBangla) force.categoryBn else force.categoryEn} • ${force.domainDisplay}",
                            badge = if (isBangla) "বাহিনী" else "Force",
                            target = SearchSuggestionTarget.OpenPortal(
                                title = title,
                                url = force.website,
                                itemId = key,
                                subtitle = if (isBangla) force.summaryBn else force.summaryEn
                            )
                        )
                    )
                }
            }

            // 3. Top matching Ministries & Sub-Departments
            departmentGroups.flatMap { it.departments }
                .filter { matchesDepartmentUnitSearch(it, q) }
                .take(2)
                .forEach { dept ->
                    val title = if (isBangla) dept.nameBn else dept.nameEn
                    val key = "dept_${dept.id}"
                    if (seenIds.add(key)) {
                        results.add(
                            SearchSuggestion(
                                id = key,
                                title = title,
                                subtitle = "${if (isBangla) dept.parentMinistryBn else dept.parentMinistryEn} • ${dept.domainDisplay}",
                                badge = if (isBangla) "বিভাগ" else "Division",
                                target = SearchSuggestionTarget.OpenPortal(
                                    title = title,
                                    url = dept.url,
                                    itemId = key,
                                    subtitle = if (isBangla) dept.parentMinistryBn else dept.parentMinistryEn
                                )
                            )
                        )
                    }
                }

            ministries.filter { matchesMinistrySearch(it, q) }.take(2).forEach { min ->
                val title = if (isBangla) min.nameBn else min.nameEn
                val key = "min_${min.id}"
                if (seenIds.add(key)) {
                    results.add(
                        SearchSuggestion(
                            id = key,
                            title = title,
                            subtitle = min.domainDisplay,
                            badge = if (isBangla) "মন্ত্রণালয়" else "Ministry",
                            target = SearchSuggestionTarget.OpenPortal(
                                title = title,
                                url = min.url,
                                itemId = key,
                                subtitle = if (isBangla) min.nameEn else min.nameBn
                            )
                        )
                    )
                }
            }

            // 4. Top matching districts
            districts.filter { matchesDistrictSearch(it, q, enableTypoTolerance) }.take(2).forEach { dist ->
                val title = if (isBangla) "${dist.nameBn} জেলা পোর্টাল" else "${dist.nameEn} District Portal"
                val key = "dist_${dist.id}"
                if (seenIds.add(key)) {
                    results.add(
                        SearchSuggestion(
                            id = key,
                            title = title,
                            subtitle = dist.domainDisplay,
                            badge = if (isBangla) "জেলা" else "District",
                            target = SearchSuggestionTarget.OpenPortal(
                                title = title,
                                url = dist.url,
                                itemId = dist.id,
                                subtitle = if (isBangla) "${dist.divisionBn} বিভাগ" else "${dist.divisionEn} Division"
                            )
                        )
                    )
                }
            }

            // 5. Matching helplines
            helplines.filter { matchesHelplineSearch(it, q) }.take(2).forEach { item ->
                val key = "help_${item.number}"
                if (seenIds.add(key)) {
                    results.add(
                        SearchSuggestion(
                            id = key,
                            title = "${item.number} • ${if (isBangla) item.titleBn else item.titleEn}",
                            subtitle = if (isBangla) item.ministryBn else item.ministryEn,
                            badge = if (isBangla) "হেল্পলাইন" else "Helpline",
                            target = SearchSuggestionTarget.OpenHelpline(item.number)
                        )
                    )
                }
            }

            // 6. Matching BD divisions/upazilas if slots remain
            if (results.size < limit && adminDirectory != null) {
                outer@ for (div in adminDirectory.divisions) {
                    if (matchesAdminName(div.nameEn, div.nameBn, q)) {
                        val key = "bddiv_${div.id}"
                        if (seenIds.add(key)) {
                            results.add(
                                SearchSuggestion(
                                    id = key,
                                    title = if (isBangla) "${div.nameBn} বিভাগ" else "${div.nameEn} Division",
                                    subtitle = if (isBangla) "${div.districtCount}টি জেলা" else "${div.districtCount} Districts",
                                    badge = if (isBangla) "বিভাগ" else "Division",
                                    target = SearchSuggestionTarget.OpenAdminLocation(div.id)
                                )
                            )
                        }
                    }
                    if (results.size >= limit) break@outer
                    for (dist in div.districts) {
                        for (upz in dist.upazilas) {
                            if (matchesAdminName(upz.nameEn, upz.nameBn, q)) {
                                val key = "bdupz_${upz.id}"
                                if (seenIds.add(key)) {
                                    val domainSuffix = if (upz.domainDisplay.isNotBlank()) " • ${upz.domainDisplay}" else ""
                                    results.add(
                                        SearchSuggestion(
                                            id = key,
                                            title = if (isBangla) "${upz.nameBn} উপজেলা" else "${upz.nameEn} Upazila",
                                            subtitle = if (isBangla) {
                                                "${dist.nameBn}, ${div.nameBn}$domainSuffix"
                                            } else {
                                                "${dist.nameEn}, ${div.nameEn}$domainSuffix"
                                            },
                                            badge = if (isBangla) "উপজেলা" else "Upazila",
                                            target = SearchSuggestionTarget.OpenAdminLocation(div.id, dist.id, upz.id)
                                        )
                                    )
                                }
                            }
                            if (results.size >= limit) break@outer
                        }
                    }
                }
            }

            return results.take(limit)
        }

        private fun isFuzzyWordMatch(queryWord: String, targetWord: String): Boolean {
            if (targetWord.startsWith(queryWord)) return true
            val maxDist = if (queryWord.length >= 7) 2 else 1
            if (abs(queryWord.length - targetWord.length) > maxDist) {
                // Also compare against prefix of targetWord for prefix typos
                val prefixLen = min(targetWord.length, queryWord.length)
                if (prefixLen >= 4) {
                    return editDistance(queryWord, targetWord.substring(0, prefixLen)) <= 1
                }
                return false
            }
            return editDistance(queryWord, targetWord) <= maxDist
        }

        private fun editDistance(a: String, b: String): Int {
            val n = a.length
            val m = b.length
            var prev = IntArray(m + 1) { it }
            var curr = IntArray(m + 1)
            for (i in 1..n) {
                curr[0] = i
                for (j in 1..m) {
                    val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                    curr[j] = min(
                        min(curr[j - 1] + 1, prev[j] + 1),
                        prev[j - 1] + cost
                    )
                }
                val tmp = prev
                prev = curr
                curr = tmp
            }
            return prev[m]
        }

        private fun expandBanglishTokens(rawQuery: String): List<List<String>> {
            val cleaned = rawQuery.trim().lowercase()
            if (cleaned.isEmpty()) return emptyList()
            val words = cleaned.split(Regex("\\s+")).filter { it.isNotBlank() }
            return words.map { word ->
                val variants = mutableSetOf(word)
                banglishSynonyms[word]?.let { variants.addAll(it) }
                banglishSynonyms.forEach { (key, syns) ->
                    if (key.startsWith(word) && word.length >= 2) {
                        variants.addAll(syns)
                    }
                }
                variants.toList()
            }
        }

        private val banglishSynonyms = mapOf(
            "পাস" to listOf("পাসপোর্ট", "passport", "epassport", "dip"),
            "এনআই" to listOf("এনআইডি", "nid", "nidw"),
            "জন্" to listOf("জন্ম", "birth", "bdris"),
            "পুল" to listOf("পুলিশ", "police", "pcc", "gd"),
            "চাক" to listOf("চাকরি", "job", "alljobs", "bpsc"),
            "ব্যাং" to listOf("ব্যাংক", "bank"),
            "স্বা" to listOf("স্বাস্থ্য", "health", "dghs"),
            "শিক্" to listOf("শিক্ষা", "education"),
            "বাং" to listOf("বাংলাদেশ", "bangladesh"),
            "ভূ" to listOf("ভূমি", "land"),
            "jonmo" to listOf("birth", "bdris", "জন্ম"),
            "nibondhon" to listOf("birth", "registration", "নিবন্ধন"),
            "bhumi" to listOf("land", "namjari", "ভূমি"),
            "jomi" to listOf("land", "khatian", "eporcha", "জমি"),
            "porcha" to listOf("eporcha", "khatian", "পর্চা"),
            "khatian" to listOf("eporcha", "khatian", "খতিয়ান"),
            "khajna" to listOf("ldtax", "khajna", "land", "খাজনা"),
            "namjari" to listOf("land", "mutation", "নামজারি"),
            "tika" to listOf("vaccine", "surokkha", "টিকা"),
            "shastho" to listOf("health", "dghs", "mohfw", "স্বাস্থ্য"),
            "sastho" to listOf("health", "dghs", "mohfw", "স্বাস্থ্য"),
            "haspatal" to listOf("hospital", "medical", "হাসপাতাল", "মেডিকেল"),
            "hospital" to listOf("hospital", "medical", "হাসপাতাল", "মেডিকেল"),
            "medical" to listOf("medical", "hospital", "মেডিকেল", "হাসপাতাল"),
            "daktar" to listOf("health", "16263", "doctor", "hospital", "ডাক্তার"),
            "gari" to listOf("brta", "driving", "vehicle", "গাড়ি"),
            "gadi" to listOf("brta", "driving", "vehicle", "গাড়ি"),
            "license" to listOf("brta", "driving"),
            "rail" to listOf("railway", "train", "রেলওয়ে"),
            "train" to listOf("railway", "eticket", "ট্রেন"),
            "chakri" to listOf("job", "bpsc", "alljobs", "চাকরি"),
            "bcs" to listOf("bpsc", "bcs", "বিসিএস"),
            "voter" to listOf("nid", "nidw", "ভোটার"),
            "smart" to listOf("nid", "smart", "land"),
            "result" to listOf("result", "educationboardresults", "eboardresults", "ফলাফল", "রেজাল্ট"),
            "rezult" to listOf("result", "ফলাফল"),
            "shikkha" to listOf("education", "moedu", "dshe", "শিক্ষা"),
            "tax" to listOf("tax", "nbr", "etin", "ereturn", "ট্যাক্স", "আয়কর"),
            "kor" to listOf("tax", "nbr", "আয়কর", "কর"),
            "tin" to listOf("etin", "incometax", "টিআইএন"),
            "challan" to listOf("achallan", "challan", "চালান"),
            "chalan" to listOf("achallan", "challan", "চালান"),
            "bank" to listOf("bank", "bb", "ব্যাংক"),
            "biman" to listOf("biman", "airlines", "বিমান"),
            "sena" to listOf("army", "defense", "সেনাবাহিনী"),
            "police" to listOf("police", "rab", "পুলিশ"),
            "court" to listOf("court", "law", "সুপ্রিম কোর্ট"),
            "zila" to listOf("district", "জেলা"),
            "jela" to listOf("district", "জেলা"),
            "bivag" to listOf("division", "বিভাগ"),
            "vibhag" to listOf("division", "বিভাগ"),
            "chittagong" to listOf("chattogram", "chittagong"),
            "chattogram" to listOf("chittagong", "chattogram"),
            "comilla" to listOf("cumilla", "comilla"),
            "cumilla" to listOf("comilla", "cumilla"),
            "bogra" to listOf("bogura", "bogra"),
            "bogura" to listOf("bogra", "bogura"),
            "jessore" to listOf("jashore", "jessore"),
            "jashore" to listOf("jessore", "jashore"),
            "barisal" to listOf("barishal", "barisal"),
            "barishal" to listOf("barisal", "barishal")
        )
    }

    private fun deriveOfficeKeywords(
        nameEn: String,
        nameBn: String,
        catEn: String,
        catBn: String,
        url: String
    ): List<String> {
        val kws = mutableSetOf<String>()
        val parenMatches = Regex("\\(([A-Za-z0-9]+)\\)").findAll(nameEn)
        parenMatches.forEach { kws.add(it.groupValues[1].lowercase()) }
        val parenBnMatches = Regex("\\(([^)]+)\\)").findAll(nameBn)
        parenBnMatches.forEach { kws.add(it.groupValues[1].lowercase()) }

        // Extract uppercase acronyms like BUET, RAJUK, SPARRSO, BEPZA, BTRC, BANBEIS
        nameEn.split(Regex("\\s+")).forEach { token ->
            val clean = token.trim('(', ')', ',', '.')
            if (clean.length in 2..10 && clean.all { it.isUpperCase() || it.isDigit() }) {
                kws.add(clean.lowercase())
            }
        }
        // Hostname keyword
        val host = url.removePrefix("https://").removePrefix("http://").removePrefix("www.")
            .substringBefore(".")
        if (host.isNotBlank()) kws.add(host.lowercase())
        kws.add(catEn.lowercase())
        kws.add(catBn.lowercase())
        return kws.toList()
    }

    private fun officeCategorySummary(rawCatId: String, itemCount: Int): Pair<String, String> =
        when (rawCatId) {
            "cat_1" -> "President, PMO, Cabinet, EC, BPSC, ACC" to "রাষ্ট্রপতি, মন্ত্রিপরিষদ, সংসদ, নির্বাচন কমিশন"
            "cat_2" -> "Finance, Bangladesh Bank, NBR, BBS" to "অর্থ মন্ত্রণালয়, বাংলাদেশ ব্যাংক, এনবিআর"
            "cat_3" -> "LGD, LGED, Land, RAJUK, Railway, BRTA" to "স্থানীয় সরকার, ভূমি, রাজউক, রেলওয়ে ও বিআরটিএ"
            "cat_4" -> "Education, DSHE, UGC, DU, BUET, ICT, a2i" to "শিক্ষা, বিশ্ববিদ্যালয়, আইসিটি ও এটুআই"
            "cat_5" -> "Agriculture, Fisheries, Environment, Forest" to "কৃষি, মৎস্য, প্রাণিসম্পদ ও পরিবেশ অধিদপ্তর"
            "cat_6" -> "Home, Police, Defense, Law, Supreme Court, MOFA" to "স্বরাষ্ট্র, পুলিশ, প্রতিরক্ষা, আইন ও পররাষ্ট্র"
            "cat_7" -> "MOHFW, DGHS, Family Planning, DGDA" to "স্বাস্থ্য মন্ত্রণালয়, স্বাস্থ্য ও ঔষধ প্রশাসন"
            "cat_8" -> "Commerce, Power, Tourism, Posts, BTRC" to "বাণিজ্য, বিদ্যুৎ, পর্যটন, ডাক ও বিটিআরসি"
            else -> "$itemCount Offices" to "${itemCount}টি দপ্তর"
        }

    private data class SiteDisplayMeta(
        val badgeEn: String,
        val badgeBn: String,
        val authorityEn: String,
        val authorityBn: String,
        val descriptionBn: String? = null,
        val isAmber: Boolean = false
    )

    private fun siteDisplayMetadata(id: String, catEn: String, catBn: String): SiteDisplayMeta =
        when (id) {
            "bangladesh_portal" -> SiteDisplayMeta(
                "Central Hub", "কেন্দ্রীয় পোর্টাল",
                "Cabinet / ICT Div", "মন্ত্রিপরিষদ / এটুআই",
                "বাংলাদেশ সরকারের সকল মন্ত্রণালয়, বিভাগ ও জেলার মূল তথ্য বাতায়ন।",
                isAmber = false
            )
            "mygov" -> SiteDisplayMeta(
                "All-in-One", "সমন্বিত সেবা",
                "a2i / ICT Division", "এটুআই / আইসিটি বিভাগ",
                "অনলাইনে সকল সরকারি আবেদন ও নাগরিক সেবার একক প্ল্যাটফর্ম।",
                isAmber = true
            )
            "nid_service" -> SiteDisplayMeta(
                "Online Copy", "অনলাইন কপি",
                "Election Commission BD", "নির্বাচন কমিশন",
                "নতুন এনআইডি, স্মার্ট কার্ড স্ট্যাটাস, সংশোধন ও অনলাইন কপি ডাউনলোড।",
                isAmber = false
            )
            "epassport" -> SiteDisplayMeta(
                "Track Status", "স্ট্যাটাস যাচাই",
                "DIP / Immigration", "পাসপোর্ট অধিদপ্তর",
                "অনলাইনে ই-পাসপোর্ট আবেদন, বায়োমেট্রিক অ্যাপয়েন্টমেন্ট ও স্ট্যাটাস।",
                isAmber = false
            )
            "bdris" -> SiteDisplayMeta(
                "Instant Verify", "তাৎক্ষণিক যাচাই",
                "Local Govt Division", "স্থানীয় সরকার বিভাগ",
                "১৭ ডিজিটের জন্ম ও মৃত্যু নিবন্ধন সনদ যাচাই, আবেদন ও সংশোধন।",
                isAmber = true
            )
            "police_clearance" -> SiteDisplayMeta(
                "PCC Portal", "পিসিসি পোর্টাল",
                "Bangladesh Police", "বাংলাদেশ পুলিশ",
                "বিদেশ যাত্রা বা দাপ্তরিক কাজের জন্য অনলাইন পুলিশ ক্লিয়ারেন্স আবেদন।",
                isAmber = false
            )
            "land_portal" -> SiteDisplayMeta(
                "e-Mutation", "ই-নামজারি",
                "Ministry of Land", "ভূমি মন্ত্রণালয়",
                "ই-নামজারি, ভূমি উন্নয়ন কর, মৌজা ম্যাপ ও স্মার্ট ভূমিসেবা পোর্টাল।",
                isAmber = false
            )
            "eporcha" -> SiteDisplayMeta(
                "e-Porcha", "ই-পর্চা",
                "Ministry of Land", "ভূমি মন্ত্রণালয়",
                "সিএস, এসএ, আরএস ও বিএস খতিয়ান ও মৌজা ম্যাপ অনলাইন আবেদন।",
                isAmber = true
            )
            "ldtax" -> SiteDisplayMeta(
                "e-Khajna", "ই-খাজনা",
                "Land Reform Board", "ভূমি সংস্কার বোর্ড",
                "অনলাইনে জমির খাজনা পরিশোধ ও কিউআর কোডযুক্ত দাখিলা সংগ্রহ।",
                isAmber = false
            )
            "edu_board_results" -> SiteDisplayMeta(
                "Mark Sheet", "মার্কশিট",
                "Ministry of Education", "শিক্ষা মন্ত্রণালয়",
                "এসএসসি, এইচএসসি, দাখিল ও আলিম পরীক্ষার অফিসিয়াল ফলাফল।",
                isAmber = true
            )
            "eboard_web_result" -> SiteDisplayMeta(
                "Full Result", "বিস্তারিত ফল",
                "Education Boards", "শিক্ষা বোর্ডসমূহ",
                "নম্বরপত্রসহ বোর্ড ও প্রতিষ্ঠানভিত্তিক বিস্তারিত পরীক্ষার ফলাফল।",
                isAmber = false
            )
            "etin" -> SiteDisplayMeta(
                "Instant TIN", "তাৎক্ষণিক টিআইএন",
                "NBR Income Tax", "জাতীয় রাজস্ব বোর্ড",
                "অনলাইনে ই-টিআইএন নিবন্ধন ও সনদপত্র ডাউনলোড পোর্টাল।",
                isAmber = true
            )
            "ereturn" -> SiteDisplayMeta(
                "e-Return", "ই-রিটার্ন",
                "NBR e-Tax", "জাতীয় রাজস্ব বোর্ড",
                "অনলাইনে বার্ষিক আয়কর রিটার্ন দাখিল ও প্রাপ্তি স্বীকারপত্র।",
                isAmber = false
            )
            "achallan" -> SiteDisplayMeta(
                "Govt Fee", "সরকারি ফি",
                "Finance Division", "অর্থ বিভাগ",
                "পাসপোর্ট, ভ্যাট, কর ও সকল সরকারি ফি অনলাইনে চালানে জমা।",
                isAmber = false
            )
            "brta" -> SiteDisplayMeta(
                "BSP Portal", "বিএসপি পোর্টাল",
                "BRTA Road Transport", "বিআরটিএ",
                "ড্রাইভিং লাইসেন্স, লার্নার কার্ড, ট্যাক্স টোকেন ও ফিটনেস নবায়ন।",
                isAmber = false
            )
            "eticket_railway" -> SiteDisplayMeta(
                "e-Ticket", "ই-টিকিট",
                "Bangladesh Railway", "বাংলাদেশ রেলওয়ে",
                "বাংলাদেশ রেলওয়ের ট্রেনের টিকিট অনলাইন বুকিং ও যাচাই।",
                isAmber = true
            )
            "surokkha" -> SiteDisplayMeta(
                "DGHS Live", "সুরক্ষা",
                "ICT / DGHS", "স্বাস্থ্য অধিদপ্তর",
                "ভ্যাকসিন নিবন্ধন ও টিকা সনদ অনলাইনে যাচাই ও ডাউনলোড।",
                isAmber = false
            )
            else -> SiteDisplayMeta(
                badgeEn = "Verified",
                badgeBn = "যাচাইকৃত",
                authorityEn = catEn,
                authorityBn = catBn,
                descriptionBn = null,
                isAmber = id.hashCode() % 2 != 0
            )
        }

    private fun categoryShortSummary(catId: String): Pair<String, String> = when (catId) {
        "cat_essential" -> "NID, Passport, Birth, Police" to "এনআইডি, পাসপোর্ট, জন্ম নিবন্ধন"
        "cat_land" -> "Mutation, e-Porcha, Land Tax" to "নামজারি, পর্চা ও খাজনা"
        "cat_education" -> "Board Results, NU, Admissions" to "বোর্ড রেজাল্ট, ভর্তি ও শিক্ষা"
        "cat_finance_tax" -> "e-TIN, e-Return, A-Challan" to "ই-টিআইএন, রিটার্ন ও এ-চালান"
        "cat_health" -> "DGHS, Surokkha, Medicine" to "স্বাস্থ্য অধিদপ্তর, সুরক্ষা ও ঔষধ"
        "cat_transport_jobs" -> "BRTA, Railway, BCS, Police" to "বিআরটিএ, রেলওয়ে, বিসিএস ও পুলিশ"
        "cat_ministries" -> "PMO, Cabinet, Finance, ICT" to "প্রধান উপদেষ্টা, মন্ত্রিপরিষদ ও বিভাগ"
        else -> "Official Services" to "সরকারি সেবা"
    }
}
