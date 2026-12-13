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
import com.example.model.FireDistrictGroup
import com.example.model.FireDivisionGroup
import com.example.model.FireStationDirectoryData
import com.example.model.FireStationItem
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
import com.example.model.MfsContacts
import com.example.model.MfsInfoEntry
import com.example.model.MfsQuickGuide
import com.example.model.MfsQuickLink
import com.example.model.MfsServiceProvider
import com.example.model.MobileOperatorCustomerCare
import com.example.model.MobileOperatorItem
import com.example.model.MobileOperatorUssdCode
import com.example.model.MobileOperatorsData
import com.example.model.MinistriesDirectoryData
import com.example.model.MinistryDepartmentGroup
import com.example.model.MinistryDirectoryItem
import com.example.model.NagorikSebaItem
import com.example.model.NagorikSebaTopic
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
import com.example.model.ProfessionalInstituteItem
import com.example.model.RelatedServiceItem
import com.example.model.SearchSuggestion
import com.example.model.SearchSuggestionTarget
import com.example.model.CollegeSchoolInstituteItem
import com.example.model.GovtTechnicalInstituteItem
import com.example.model.MadrasahInstituteItem
import com.example.model.SchoolInstituteItem
import com.example.model.TechnicalInstituteItem
import com.example.model.ThanaDirectoryData
import com.example.model.ThanaGlobalSearchMatch
import com.example.model.ThanaStationItem
import com.example.model.WebsiteLinkType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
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

    suspend fun loadFireStationDirectory(): FireStationDirectoryData = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("fire_stations.json")
            .bufferedReader()
            .use { it.readText() }
        val arr = JSONArray(jsonText)
        val allStations = buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val divBn = obj.optString("division", "").trim()
                val distBn = obj.optString("district", "").trim()
                val serial = obj.optString("serial", "").trim()
                val stationName = obj.optString("station_name", "").trim()
                val phone = obj.optString("phone", "").trim()
                add(
                    FireStationItem(
                        id = "fire_${i}_${serial}_${phone}",
                        divisionBn = divBn,
                        divisionEn = fireDivisionBnToEn(divBn),
                        districtBn = distBn,
                        districtEn = fireDistrictBnToEn(distBn),
                        serial = serial,
                        stationName = stationName,
                        phone = phone
                    )
                )
            }
        }

        val divisionOrder = listOf(
            "Dhaka", "Chattogram", "Rajshahi", "Khulna",
            "Barishal", "Sylhet", "Rangpur", "Mymensingh"
        ).withIndex().associate { it.value.lowercase() to it.index }

        val divisions = allStations
            .groupBy { it.divisionBn }
            .entries
            .sortedWith(compareBy({ divisionOrder[fireDivisionBnToEn(it.key).lowercase()] ?: Int.MAX_VALUE }, { it.key }))
            .mapIndexed { divIdx, (divBn, divItems) ->
                val divEn = fireDivisionBnToEn(divBn)
                val divSlug = divEn.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "div_$divIdx" }
                val districts = divItems
                    .groupBy { it.districtBn }
                    .entries
                    .mapIndexed { distIdx, (distBn, distItems) ->
                        val distEn = fireDistrictBnToEn(distBn)
                        val distSlug = distEn.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "dist_$distIdx" }
                        FireDistrictGroup(
                            id = "fire_dist_${divSlug}_${distSlug}_$distIdx",
                            divisionBn = divBn,
                            divisionEn = divEn,
                            districtBn = distBn,
                            districtEn = distEn,
                            stations = distItems.sortedBy { it.serial.toIntOrNull() ?: Int.MAX_VALUE }
                        )
                    }
                FireDivisionGroup(
                    id = "fire_div_$divSlug",
                    divisionBn = divBn,
                    divisionEn = divEn,
                    districts = districts
                )
            }

        FireStationDirectoryData(
            totalDivisions = divisions.size,
            totalDistricts = divisions.sumOf { it.totalDistrictsCount },
            totalStations = allStations.size,
            divisions = divisions,
            allStations = allStations
        )
    }

    private fun fireDivisionBnToEn(divBn: String): String = when {
        divBn.contains("ঢাকা") -> "Dhaka"
        divBn.contains("চট্টগ্রাম") -> "Chattogram"
        divBn.contains("রাজশাহী") -> "Rajshahi"
        divBn.contains("খুলনা") -> "Khulna"
        divBn.contains("বরিশাল") -> "Barishal"
        divBn.contains("সিলেট") -> "Sylhet"
        divBn.contains("রংপুর") -> "Rangpur"
        divBn.contains("ময়মনসিংহ") || divBn.contains("ময়মনসিংহ") -> "Mymensingh"
        else -> divBn
    }

    private fun fireDistrictBnToEn(distBn: String): String = when {
        distBn.contains("চট্টগ্রাম") && distBn.contains("জোন-১") -> "Chattogram (Zone-1)"
        distBn.contains("চট্টগ্রাম") && distBn.contains("জোন-২") -> "Chattogram (Zone-2)"
        distBn.contains("চট্টগ্রাম") && distBn.contains("জোন-৩") -> "Chattogram (Zone-3)"
        distBn.contains("চট্টগ্রাম") && distBn.contains("জোন-৪") -> "Chattogram (Zone-4)"
        distBn.contains("ঢাকা") -> "Dhaka"
        distBn.contains("গাজীপুর") -> "Gazipur"
        distBn.contains("নারায়ণগঞ্জ") || distBn.contains("নারায়ণগঞ্জ") -> "Narayanganj"
        distBn.contains("টাঙ্গাইল") -> "Tangail"
        distBn.contains("কিশোরগঞ্জ") -> "Kishoreganj"
        distBn.contains("মানিকগঞ্জ") -> "Manikganj"
        distBn.contains("মুন্সীগঞ্জ") -> "Munshiganj"
        distBn.contains("নরসিংদী") -> "Narsingdi"
        distBn.contains("ফরিদপুর") -> "Faridpur"
        distBn.contains("গোপালগঞ্জ") -> "Gopalganj"
        distBn.contains("মাদারীপুর") -> "Madaripur"
        distBn.contains("রাজবাড়ী") -> "Rajbari"
        distBn.contains("শরীয়তপুর") -> "Shariatpur"
        distBn.contains("চট্টগ্রাম") -> "Chattogram"
        distBn.contains("কক্সবাজার") -> "Cox's Bazar"
        distBn.contains("কুমিল্লা") -> "Cumilla"
        distBn.contains("ব্রাহ্মণবাড়িয়া") -> "Brahmanbaria"
        distBn.contains("চাঁদপুর") -> "Chandpur"
        distBn.contains("ফেনী") -> "Feni"
        distBn.contains("লক্ষ্মীপুর") -> "Lakshmipur"
        distBn.contains("নোয়াখালী") -> "Noakhali"
        distBn.contains("রাঙ্গামাটি") -> "Rangamati"
        distBn.contains("খাগড়াছড়ি") -> "Khagrachhari"
        distBn.contains("বান্দরবান") -> "Bandarban"
        distBn.contains("রাজশাহী") -> "Rajshahi"
        distBn.contains("বগুড়া") -> "Bogura"
        distBn.contains("পাবনা") -> "Pabna"
        distBn.contains("সিরাজগঞ্জ") -> "Sirajganj"
        distBn.contains("নাটোর") -> "Natore"
        distBn.contains("নওগাঁ") -> "Naogaon"
        distBn.contains("চাঁপাইনবাবগঞ্জ") -> "Chapainawabganj"
        distBn.contains("জয়পুরহাট") -> "Joypurhat"
        distBn.contains("খুলনা") -> "Khulna"
        distBn.contains("যশোর") -> "Jashore"
        distBn.contains("সাতক্ষীরা") -> "Satkhira"
        distBn.contains("বাগেরহাট") -> "Bagerhat"
        distBn.contains("কুষ্টিয়া") -> "Kushtia"
        distBn.contains("ঝিনাইদহ") -> "Jhenaidah"
        distBn.contains("চুয়াডাংগা") || distBn.contains("চুয়াডাঙ্গা") -> "Chuadanga"
        distBn.contains("মাগুরা") -> "Magura"
        distBn.contains("মেহেরপুর") -> "Meherpur"
        distBn.contains("নড়াইল") -> "Narail"
        distBn.contains("বরিশাল") -> "Barishal"
        distBn.contains("পটুয়াখালী") -> "Patuakhali"
        distBn.contains("ভোলা") -> "Bhola"
        distBn.contains("বরগুনা") -> "Barguna"
        distBn.contains("পিরোজপুর") -> "Pirojpur"
        distBn.contains("ঝালকাঠী") || distBn.contains("ঝালকাঠি") -> "Jhalokati"
        distBn.contains("সিলেট") -> "Sylhet"
        distBn.contains("সুনামগঞ্জ") -> "Sunamganj"
        distBn.contains("হবিগঞ্জ") -> "Habiganj"
        distBn.contains("মৌলভীবাজার") -> "Moulvibazar"
        distBn.contains("রংপুর") -> "Rangpur"
        distBn.contains("দিনাজপুর") -> "Dinajpur"
        distBn.contains("গাইবান্ধা") -> "Gaibandha"
        distBn.contains("কুড়িগ্রাম") -> "Kurigram"
        distBn.contains("লালমনিরহাট") -> "Lalmonirhat"
        distBn.contains("নীলফামারী") -> "Nilphamari"
        distBn.contains("পঞ্চগড়") -> "Panchagarh"
        distBn.contains("ঠাকুরগাঁও") -> "Thakurgaon"
        distBn.contains("ময়মনসিংহ") || distBn.contains("ময়মনসিংহ") -> "Mymensingh"
        distBn.contains("জামালপুর") -> "Jamalpur"
        distBn.contains("নেত্রকোণা") || distBn.contains("নেত্রকোনা") -> "Netrokona"
        distBn.contains("শেরপুর") -> "Sherpur"
        else -> distBn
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

    suspend fun loadMfsServices(): List<MfsServiceProvider> = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("mfs_services.json")
            .bufferedReader()
            .use { it.readText() }
        val root = JSONObject(jsonText)
        val servicesArr = root.optJSONArray("services") ?: JSONArray()
        buildList(servicesArr.length()) {
            for (i in 0 until servicesArr.length()) {
                val obj = servicesArr.getJSONObject(i)
                val contactsObj = obj.optJSONObject("contacts") ?: JSONObject()
                val altPhoneArr = contactsObj.optJSONArray("alt_phone") ?: JSONArray()
                val altPhones = buildList(altPhoneArr.length()) {
                    for (k in 0 until altPhoneArr.length()) {
                        val phone = altPhoneArr.optString(k, "").trim()
                        if (phone.isNotEmpty()) add(phone)
                    }
                }
                val contacts = MfsContacts(
                    hotline = contactsObj.optString("hotline", "").trim(),
                    altPhone = altPhones,
                    email = contactsObj.optString("email", "").trim(),
                    website = contactsObj.optString("website", "").trim()
                )

                val quickLinksArr = obj.optJSONArray("quick_links") ?: JSONArray()
                val quickLinks = buildList(quickLinksArr.length()) {
                    for (k in 0 until quickLinksArr.length()) {
                        val lObj = quickLinksArr.getJSONObject(k)
                        add(
                            MfsQuickLink(
                                id = lObj.optString("id", "").trim(),
                                titleBn = lObj.optString("title_bn", "").trim(),
                                titleEn = lObj.optString("title_en", "").trim(),
                                descBn = lObj.optString("desc_bn", "").trim(),
                                icon = lObj.optString("icon", "language").trim(),
                                url = lObj.optString("url", "").trim()
                            )
                        )
                    }
                }

                val chargesObj = obj.optJSONObject("charges_summary_bn") ?: JSONObject()
                val charges = buildList {
                    val keys = chargesObj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val value = chargesObj.optString(key, "").trim()
                        if (value.isNotEmpty()) {
                            val (labelBn, labelEn) = mfsInfoLabelPair(key)
                            add(MfsInfoEntry(key = key, labelBn = labelBn, labelEn = labelEn, valueBn = value))
                        }
                    }
                }

                val limitsObj = obj.optJSONObject("limits_summary_bn") ?: JSONObject()
                val limits = buildList {
                    val keys = limitsObj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val value = limitsObj.optString(key, "").trim()
                        if (value.isNotEmpty()) {
                            val (labelBn, labelEn) = mfsInfoLabelPair(key)
                            add(MfsInfoEntry(key = key, labelBn = labelBn, labelEn = labelEn, valueBn = value))
                        }
                    }
                }

                val guidesArr = obj.optJSONArray("quick_guides_bn") ?: JSONArray()
                val guides = buildList(guidesArr.length()) {
                    for (k in 0 until guidesArr.length()) {
                        val gObj = guidesArr.getJSONObject(k)
                        val stepsArr = gObj.optJSONArray("steps") ?: JSONArray()
                        val steps = buildList(stepsArr.length()) {
                            for (s in 0 until stepsArr.length()) {
                                val step = stepsArr.optString(s, "").trim()
                                if (step.isNotEmpty()) add(step)
                            }
                        }
                        add(
                            MfsQuickGuide(
                                title = gObj.optString("title", "").trim(),
                                steps = steps
                            )
                        )
                    }
                }

                val tagsArr = obj.optJSONArray("tags") ?: JSONArray()
                val tags = buildList(tagsArr.length()) {
                    for (k in 0 until tagsArr.length()) {
                        val t = tagsArr.optString(k, "").trim()
                        if (t.isNotEmpty()) add(t)
                    }
                }

                add(
                    MfsServiceProvider(
                        serviceId = obj.optString("service_id", "").trim(),
                        provider = obj.optString("provider", "").trim(),
                        nameBn = obj.optString("name_bn", "").trim(),
                        nameEn = obj.optString("name_en", "").trim(),
                        category = obj.optString("category", "mobile_banking").trim(),
                        is247 = obj.optBoolean("is_24_7", true),
                        ussdCode = obj.optString("ussd_code", "").trim(),
                        contacts = contacts,
                        quickLinks = quickLinks,
                        chargesSummaryBn = charges,
                        limitsSummaryBn = limits,
                        quickGuidesBn = guides,
                        disclaimerBn = obj.optString("disclaimer_bn", "").trim(),
                        tags = tags
                    )
                )
            }
        }
    }

    private fun mfsInfoLabelPair(key: String): Pair<String, String> = when (key) {
        "cash_out_priyo_agent_per_1k" -> "প্রিয় এজেন্ট ক্যাশ আউট (প্রতি ১,০০০৳)" to "Priyo Agent Cash Out (per 1k)"
        "cash_out_priyo_uddookta_per_1k" -> "প্রিয় উদ্যোক্তা ক্যাশ আউট (প্রতি ১,০০০৳)" to "Priyo Uddokta Cash Out (per 1k)"
        "cash_out_normal_per_1k" -> "সাধারণ ক্যাশ আউট (প্রতি ১,০০০৳)" to "Regular Cash Out (per 1k)"
        "cash_out_atm_per_1k" -> "ATM ক্যাশ আউট (প্রতি ১,০০০৳)" to "ATM Cash Out (per 1k)"
        "cash_out_agent_per_1k" -> "এজেন্ট ক্যাশ আউট (প্রতি ১,০০০৳)" to "Agent Cash Out (per 1k)"
        "send_money_note" -> "সেন্ড মানি" to "Send Money"
        "daily_send_money" -> "দৈনিক সেন্ড মানি সীমা" to "Daily Send Money Limit"
        "monthly_send_money" -> "মাসিক সেন্ড মানি সীমা" to "Monthly Send Money Limit"
        "daily_cash_out" -> "দৈনিক ক্যাশ আউট সীমা" to "Daily Cash Out Limit"
        "monthly_cash_out" -> "মাসিক ক্যাশ আউট সীমা" to "Monthly Cash Out Limit"
        "max_balance" -> "সর্বোচ্চ অ্যাকাউন্ট ব্যালেন্স" to "Maximum Balance"
        else -> key.replace('_', ' ') to key.replace('_', ' ')
    }

    suspend fun loadMobileOperators(): MobileOperatorsData = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("mobile_operators.json")
            .bufferedReader()
            .use { it.readText() }
        val root = JSONObject(jsonText)
        val operatorsArr = root.optJSONArray("operators") ?: JSONArray()
        val operators = buildList(operatorsArr.length()) {
            for (i in 0 until operatorsArr.length()) {
                val obj = operatorsArr.getJSONObject(i)
                val careObj = obj.optJSONObject("customer_care") ?: JSONObject()
                val altPhoneArr = careObj.optJSONArray("alt_phone") ?: JSONArray()
                val altPhones = buildList(altPhoneArr.length()) {
                    for (k in 0 until altPhoneArr.length()) {
                        val p = altPhoneArr.optString(k, "").trim()
                        if (p.isNotEmpty()) add(p)
                    }
                }
                val emailArr = careObj.optJSONArray("email") ?: JSONArray()
                val emails = buildList(emailArr.length()) {
                    for (k in 0 until emailArr.length()) {
                        val e = emailArr.optString(k, "").trim()
                        if (e.isNotEmpty()) add(e)
                    }
                }
                val customerCare = MobileOperatorCustomerCare(
                    hotline = careObj.optString("hotline", "").trim(),
                    altPhone = altPhones,
                    email = emails,
                    careInfoBn = careObj.optString("care_info_bn", "").trim()
                )

                val ussdArr = obj.optJSONArray("ussd_codes_bn") ?: JSONArray()
                val ussdCodes = buildList(ussdArr.length()) {
                    for (k in 0 until ussdArr.length()) {
                        val uObj = ussdArr.getJSONObject(k)
                        add(
                            MobileOperatorUssdCode(
                                title = uObj.optString("title", "").trim(),
                                code = uObj.optString("code", "").trim()
                            )
                        )
                    }
                }

                val linksArr = obj.optJSONArray("quick_links") ?: JSONArray()
                val quickLinks = buildList(linksArr.length()) {
                    for (k in 0 until linksArr.length()) {
                        val lObj = linksArr.getJSONObject(k)
                        add(
                            MfsQuickLink(
                                id = lObj.optString("id", "").trim(),
                                titleBn = lObj.optString("title_bn", "").trim(),
                                titleEn = lObj.optString("title_en", "").trim(),
                                descBn = lObj.optString("desc_bn", "").trim(),
                                icon = lObj.optString("icon", "language").trim(),
                                url = lObj.optString("url", "").trim()
                            )
                        )
                    }
                }

                val opTagsArr = obj.optJSONArray("tags") ?: JSONArray()
                val opTags = buildList(opTagsArr.length()) {
                    for (k in 0 until opTagsArr.length()) {
                        val t = opTagsArr.optString(k, "").trim()
                        if (t.isNotEmpty()) add(t)
                    }
                }

                add(
                    MobileOperatorItem(
                        serviceId = obj.optString("service_id", "").trim(),
                        provider = obj.optString("provider", "").trim(),
                        nameBn = obj.optString("name_bn", "").trim(),
                        nameEn = obj.optString("name_en", "").trim(),
                        is247 = obj.optBoolean("is_24_7", true),
                        customerCare = customerCare,
                        ussdCodesBn = ussdCodes,
                        quickLinks = quickLinks,
                        noteBn = obj.optString("note_bn", "").trim(),
                        tags = opTags
                    )
                )
            }
        }

        val guidesArr = root.optJSONArray("common_guides_bn") ?: JSONArray()
        val guides = buildList(guidesArr.length()) {
            for (k in 0 until guidesArr.length()) {
                val gObj = guidesArr.getJSONObject(k)
                val stepsArr = gObj.optJSONArray("steps") ?: JSONArray()
                val steps = buildList(stepsArr.length()) {
                    for (s in 0 until stepsArr.length()) {
                        val step = stepsArr.optString(s, "").trim()
                        if (step.isNotEmpty()) add(step)
                    }
                }
                add(
                    MfsQuickGuide(
                        title = gObj.optString("title", "").trim(),
                        steps = steps
                    )
                )
            }
        }

        val rootTagsArr = root.optJSONArray("tags") ?: JSONArray()
        val rootTags = buildList(rootTagsArr.length()) {
            for (k in 0 until rootTagsArr.length()) {
                val t = rootTagsArr.optString(k, "").trim()
                if (t.isNotEmpty()) add(t)
            }
        }

        MobileOperatorsData(
            section = root.optString("section", "mobile_operators").trim(),
            category = root.optString("category", "telecom_services").trim(),
            operators = operators,
            commonGuidesBn = guides,
            disclaimerBn = root.optString("disclaimer_bn", "").trim(),
            tags = rootTags
        )
    }

    suspend fun loadProfessionalInstitutes(): List<ProfessionalInstituteItem> = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("professional_institutes.json")
            .bufferedReader()
            .use { it.readText() }
        val root = JSONObject(jsonText)
        val arr = root.optJSONArray("institutes") ?: JSONArray()
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    ProfessionalInstituteItem(
                        eiinNo = obj.optString("EIIN_NO", ""),
                        instituteName = obj.optString("INSTITUTE_NAME", ""),
                        divisionName = obj.optString("DIVISION_NAME", ""),
                        districtName = obj.optString("DISTRICT_NAME", ""),
                        thanaName = obj.optString("THANA_NAME", ""),
                        postOfficeName = obj.optString("POST_OFFICE_NAME", ""),
                        instituteTypeName = obj.optString("INSTITUTE_TYPE_NAME", ""),
                        educationLevelName = obj.optString("EDUCATION_LEVEL_NAME", ""),
                        email = obj.optString("EMAIL", ""),
                        managementName = obj.optString("MANAGEMENT_NAME", ""),
                        isMpo = obj.optString("IS_MPO", ""),
                        instituteForWhom = obj.optString("INSTITUTE_FOR_WHOM", ""),
                        geographicalPositionName = obj.optString("GEOGRAPHICAL_POSITION_NAME", ""),
                        areaStatusName = obj.optString("AREA_STATUS_NAME", "")
                    )
                )
            }
        }
    }

    suspend fun loadTechnicalInstitutes(): List<TechnicalInstituteItem> = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("technical_institutes.json")
            .bufferedReader()
            .use { it.readText() }
        val root = JSONObject(jsonText)
        val arr = root.optJSONArray("institutes") ?: JSONArray()
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    TechnicalInstituteItem(
                        eiinNo = obj.optString("EIIN_NO", ""),
                        instituteName = obj.optString("INSTITUTE_NAME", ""),
                        divisionName = obj.optString("DIVISION_NAME", ""),
                        districtName = obj.optString("DISTRICT_NAME", ""),
                        thanaName = obj.optString("THANA_NAME", ""),
                        postOfficeName = obj.optString("POST_OFFICE_NAME", ""),
                        instituteTypeName = obj.optString("INSTITUTE_TYPE_NAME", ""),
                        educationLevelName = obj.optString("EDUCATION_LEVEL_NAME", ""),
                        email = obj.optString("EMAIL", ""),
                        managementName = obj.optString("MANAGEMENT_NAME", ""),
                        isMpo = obj.optString("IS_MPO", ""),
                        instituteForWhom = obj.optString("INSTITUTE_FOR_WHOM", ""),
                        geographicalPositionName = obj.optString("GEOGRAPHICAL_POSITION_NAME", ""),
                        areaStatusName = obj.optString("AREA_STATUS_NAME", "")
                    )
                )
            }
        }
    }

    suspend fun loadGovtTechnicalInstitutes(): List<GovtTechnicalInstituteItem> = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("govt_technical_institutes.json")
            .bufferedReader()
            .use { it.readText() }
        val root = JSONObject(jsonText)
        val arr = root.optJSONArray("institutes") ?: JSONArray()
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    GovtTechnicalInstituteItem(
                        eiinNo = obj.optString("EIIN_NO", ""),
                        instituteName = obj.optString("INSTITUTE_NAME", ""),
                        divisionName = obj.optString("DIVISION_NAME", ""),
                        districtName = obj.optString("DISTRICT_NAME", ""),
                        thanaName = obj.optString("THANA_NAME", ""),
                        postOfficeName = obj.optString("POST_OFFICE_NAME", ""),
                        instituteTypeName = obj.optString("INSTITUTE_TYPE_NAME", ""),
                        educationLevelName = obj.optString("EDUCATION_LEVEL_NAME", ""),
                        email = obj.optString("EMAIL", ""),
                        managementName = obj.optString("MANAGEMENT_NAME", ""),
                        isMpo = obj.optString("IS_MPO", ""),
                        instituteForWhom = obj.optString("INSTITUTE_FOR_WHOM", ""),
                        geographicalPositionName = obj.optString("GEOGRAPHICAL_POSITION_NAME", ""),
                        areaStatusName = obj.optString("AREA_STATUS_NAME", "")
                    )
                )
            }
        }
    }

    suspend fun loadCollegeSchoolInstitutes(): List<CollegeSchoolInstituteItem> = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("college_school_institutes.json")
            .bufferedReader()
            .use { it.readText() }
        val root = JSONObject(jsonText)
        val arr = root.optJSONArray("institutes") ?: JSONArray()
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    CollegeSchoolInstituteItem(
                        eiinNo = obj.optString("EIIN_NO", ""),
                        instituteName = obj.optString("INSTITUTE_NAME", ""),
                        divisionName = obj.optString("DIVISION_NAME", ""),
                        districtName = obj.optString("DISTRICT_NAME", ""),
                        thanaName = obj.optString("THANA_NAME", ""),
                        postOfficeName = obj.optString("POST_OFFICE_NAME", ""),
                        instituteTypeName = obj.optString("INSTITUTE_TYPE_NAME", ""),
                        educationLevelName = obj.optString("EDUCATION_LEVEL_NAME", ""),
                        email = obj.optString("EMAIL", ""),
                        managementName = obj.optString("MANAGEMENT_NAME", ""),
                        isMpo = obj.optString("IS_MPO", ""),
                        instituteForWhom = obj.optString("INSTITUTE_FOR_WHOM", ""),
                        geographicalPositionName = obj.optString("GEOGRAPHICAL_POSITION_NAME", ""),
                        areaStatusName = obj.optString("AREA_STATUS_NAME", "")
                    )
                )
            }
        }
    }

    suspend fun loadMadrasahInstitutes(): List<MadrasahInstituteItem> = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("madrasah_institutes.json")
            .bufferedReader()
            .use { it.readText() }
        val root = JSONObject(jsonText)
        val arr = root.optJSONArray("institutes") ?: JSONArray()
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    MadrasahInstituteItem(
                        eiinNo = obj.optString("EIIN_NO", ""),
                        instituteName = obj.optString("INSTITUTE_NAME", ""),
                        divisionName = obj.optString("DIVISION_NAME", ""),
                        districtName = obj.optString("DISTRICT_NAME", ""),
                        thanaName = obj.optString("THANA_NAME", ""),
                        postOfficeName = obj.optString("POST_OFFICE_NAME", ""),
                        instituteTypeName = obj.optString("INSTITUTE_TYPE_NAME", ""),
                        educationLevelName = obj.optString("EDUCATION_LEVEL_NAME", ""),
                        email = obj.optString("EMAIL", ""),
                        managementName = obj.optString("MANAGEMENT_NAME", ""),
                        isMpo = obj.optString("IS_MPO", ""),
                        instituteForWhom = obj.optString("INSTITUTE_FOR_WHOM", ""),
                        geographicalPositionName = obj.optString("GEOGRAPHICAL_POSITION_NAME", ""),
                        areaStatusName = obj.optString("AREA_STATUS_NAME", "")
                    )
                )
            }
        }
    }

    suspend fun loadSchoolInstitutes(): List<SchoolInstituteItem> = withContext(Dispatchers.IO) {
        val schools = ArrayList<SchoolInstituteItem>(20_000)
        var headerIndexMap: Map<String, Int>? = null
        context.assets.open("school_2024.csv")
            .let { java.io.BufferedReader(java.io.InputStreamReader(it, Charsets.UTF_8), 32 * 1024) }
            .use { reader ->
                parseCsvRecords(reader) { row ->
                    if (headerIndexMap == null) {
                        val candidate = row.mapIndexed { idx, col ->
                            col.trim().uppercase() to idx
                        }.toMap()
                        if ("INSTITUTE_NAME" in candidate && "EIIN_NO" in candidate) {
                            headerIndexMap = candidate
                        }
                        return@parseCsvRecords
                    }
                    val map = headerIndexMap ?: return@parseCsvRecords
                    fun field(key: String): String {
                        val idx = map[key] ?: return ""
                        return if (idx in row.indices) row[idx].trim() else ""
                    }
                    val eiin = field("EIIN_NO")
                    val name = field("INSTITUTE_NAME")
                    if (eiin.isEmpty() && name.isEmpty()) return@parseCsvRecords
                    schools.add(
                        SchoolInstituteItem(
                            eiinNo = eiin,
                            instituteName = name,
                            divisionName = field("DIVISION_NAME"),
                            districtName = field("DISTRICT_NAME"),
                            thanaName = field("THANA_NAME"),
                            postOfficeName = field("POST_OFFICE_NAME"),
                            instituteTypeName = field("INSTITUTE_TYPE_NAME"),
                            educationLevelName = field("EDUCATION_LEVEL_NAME"),
                            email = field("EMAIL"),
                            managementName = field("MANAGEMENT_NAME"),
                            isMpo = field("IS_MPO"),
                            instituteForWhom = field("INSTITUTE_FOR_WHOM"),
                            geographicalPositionName = field("GEOGRAPHICAL_POSITION_NAME"),
                            areaStatusName = field("AREA_STATUS_NAME")
                        )
                    )
                }
            }
        schools
    }

    private inline fun parseCsvRecords(
        reader: BufferedReader,
        onRecord: (List<String>) -> Unit
    ) {
        val field = StringBuilder(64)
        var row = ArrayList<String>(16)
        var inQuotes = false
        var isFirstChar = true
        var pendingCr = false

        while (true) {
            val code = reader.read()
            if (code == -1) break
            var ch = code.toChar()
            if (isFirstChar) {
                isFirstChar = false
                if (ch == '\uFEFF') continue
            }
            if (pendingCr) {
                pendingCr = false
                if (ch == '\n') continue
            }

            if (inQuotes) {
                if (ch == '"') {
                    reader.mark(1)
                    val nextCode = reader.read()
                    if (nextCode == '"'.code) {
                        field.append('"')
                    } else {
                        inQuotes = false
                        if (nextCode != -1) {
                            reader.reset()
                        }
                    }
                } else {
                    field.append(ch)
                }
            } else {
                when (ch) {
                    '"' -> inQuotes = true
                    ',' -> {
                        row.add(field.toString())
                        field.setLength(0)
                    }
                    '\r', '\n' -> {
                        if (ch == '\r') pendingCr = true
                        row.add(field.toString())
                        field.setLength(0)
                        if (row.size > 1 || row[0].isNotEmpty()) {
                            onRecord(row)
                        }
                        row = ArrayList(16)
                    }
                    else -> field.append(ch)
                }
            }
        }

        if (field.isNotEmpty() || row.isNotEmpty()) {
            row.add(field.toString())
            if (row.size > 1 || row[0].isNotEmpty()) {
                onRecord(row)
            }
        }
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
        val NAGORIK_SEBA_CATALOG: List<NagorikSebaItem> = listOf(
            // 1. পরিচয় ও নিবন্ধন (Identity & Registration)
            NagorikSebaItem(
                id = "ns_nid",
                nameBn = "জাতীয় পরিচয়পত্র সেবা (NID)",
                nameEn = "National Identity Card (NID) Services",
                providerBn = "বাংলাদেশ নির্বাচন কমিশন",
                providerEn = "Bangladesh Election Commission",
                descBn = "নতুন এনআইডি, স্মার্ট কার্ড স্ট্যাটাস, তথ্য সংশোধন ও অনলাইন কপি ডাউনলোড",
                descEn = "New NID application, smart card tracking, correction & online copy",
                topic = NagorikSebaTopic.IDENTITY,
                isPrivate = false,
                url = "https://services.nidw.gov.bd",
                hotline = "105",
                logoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Election_Commission_Logo.svg?width=300",
                badgeBn = "পরিচয়পত্র",
                badgeEn = "NID Card",
                keywords = listOf("nid", "nidw", "smart card", "voter", "এনআইডি", "ভোটার", "জাতীয় পরিচয়পত্র", "স্মার্ট কার্ড")
            ),
            NagorikSebaItem(
                id = "ns_bdris",
                nameBn = "জন্ম ও মৃত্যু নিবন্ধন (BDRIS)",
                nameEn = "Birth & Death Registration (BDRIS)",
                providerBn = "রেজিস্ট্রার জেনারেলের কার্যালয়, স্থানীয় সরকার বিভাগ",
                providerEn = "Office of the Registrar General, LGD",
                descBn = "নতুন জন্ম/মৃত্যু সনদ আবেদন, ১৭ ডিজিটের সনদ যাচাই ও সংশোধন",
                descEn = "Apply for birth or death certificate, 17-digit verification & correction",
                topic = NagorikSebaTopic.IDENTITY,
                isPrivate = false,
                url = "https://bdris.gov.bd",
                logoUrl = "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_Office_of_the_Registrar_General%2C_Birth_%26_Death_Registration.svg?width=300",
                badgeBn = "জন্ম নিবন্ধন",
                badgeEn = "Birth Cert",
                keywords = listOf("birth", "death", "bdris", "জন্ম", "মৃত্যু", "নিবন্ধন", "jonmo", "nibondhon")
            ),
            NagorikSebaItem(
                id = "ns_epassport",
                nameBn = "ই-পাসপোর্ট সেবা (e-Passport)",
                nameEn = "e-Passport & Immigration Portal",
                providerBn = "ইমিগ্রেশন ও পাসপোর্ট অধিদপ্তর (DIP)",
                providerEn = "Department of Immigration & Passports",
                descBn = "অনলাইন ই-পাসপোর্ট আবেদন, বায়োমেট্রিক অ্যাপয়েন্টমেন্ট ও স্ট্যাটাস ট্র্যাকিং",
                descEn = "Online e-Passport application, appointment booking & application tracking",
                topic = NagorikSebaTopic.IDENTITY,
                isPrivate = false,
                url = "https://www.epassport.gov.bd",
                hotline = "16445",
                logoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Department_of_Immigration_%26_Passports_Seal.svg?width=300",
                badgeBn = "পাসপোর্ট",
                badgeEn = "Passport",
                keywords = listOf("passport", "epassport", "dip", "visa", "পাসপোর্ট", "ই-পাসপোর্ট", "pasport")
            ),
            NagorikSebaItem(
                id = "ns_prottoyon",
                nameBn = "নাগরিক ও উত্তরাধিকার সনদ (প্রত্যয়ন)",
                nameEn = "Citizen & Inheritance Certificate (Prottoyon)",
                providerBn = "স্থানীয় সরকার বিভাগ (ইউনিয়ন/পৌর/সিটি)",
                providerEn = "Local Government Division (Prottoyon)",
                descBn = "অনলাইনে নাগরিকত্ব সনদ, ওয়ারিশান সনদ, চারিত্রিক সনদ ও অন্যান্য প্রত্যয়ন",
                descEn = "Online citizen certificate, warishan inheritance & character certificates",
                topic = NagorikSebaTopic.IDENTITY,
                isPrivate = false,
                url = "https://prottoyon.gov.bd",
                badgeBn = "নাগরিক সনদ",
                badgeEn = "Certificate",
                keywords = listOf("prottoyon", "citizen certificate", "warishan", "নাগরিক সনদ", "প্রত্যয়ন", "ওয়ারিশান", "চারিত্রিক সনদ", "সনদ")
            ),
            NagorikSebaItem(
                id = "ns_pcc",
                nameBn = "পুলিশ ক্লিয়ারেন্স সার্টিফিকেট (PCC)",
                nameEn = "Police Clearance Certificate",
                providerBn = "বাংলাদেশ পুলিশ, স্বরাষ্ট্র মন্ত্রণালয়",
                providerEn = "Bangladesh Police, Ministry of Home Affairs",
                descBn = "বিদেশ যাত্রা, ভিসা বা চাকরির জন্য অনলাইন পুলিশ ক্লিয়ারেন্স আবেদন ও যাচাই",
                descEn = "Online police clearance certificate application and status verification",
                topic = NagorikSebaTopic.IDENTITY,
                isPrivate = false,
                url = "https://pcc.police.gov.bd",
                hotline = "999",
                logoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Bangladesh_Police_Insignia_Patch.svg?width=300",
                badgeBn = "পুলিশ ক্লিয়ারেন্স",
                badgeEn = "PCC",
                keywords = listOf("pcc", "police clearance", "পুলিশ ক্লিয়ারেন্স", "ক্লিয়ারেন্স", "সার্টিফিকেট")
            ),
            NagorikSebaItem(
                id = "ns_online_gd",
                nameBn = "অনলাইন জিডি ও হারানো রিপোর্ট",
                nameEn = "Bangladesh Police Online GD",
                providerBn = "বাংলাদেশ পুলিশ",
                providerEn = "Bangladesh Police",
                descBn = "হারানো কাগজপত্র, মোবাইল, এনআইডি বা যেকোনো সাধারণ ডায়েরি অনলাইনে করুন",
                descEn = "File general diary online for lost documents, phones or security reports",
                topic = NagorikSebaTopic.IDENTITY,
                isPrivate = false,
                url = "https://gd.police.gov.bd",
                hotline = "999",
                logoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Bangladesh_Police_Insignia_Patch.svg?width=300",
                badgeBn = "অনলাইন জিডি",
                badgeEn = "Online GD",
                keywords = listOf("gd", "online gd", "lost", "police", "জিডি", "থানা", "হারানো")
            ),
            NagorikSebaItem(
                id = "ns_mygov",
                nameBn = "মাইগভ এক ঠিকানায় সব সেবা (myGov)",
                nameEn = "myGov All-in-One Citizen Portal",
                providerBn = "এটুআই (a2i), আইসিটি বিভাগ",
                providerEn = "a2i, ICT Division",
                descBn = "এক অ্যাকাউন্টেই শত শত সরকারি আবেদন, সনদ ও সেবা গ্রহণ ও ট্র্যাকিং",
                descEn = "Single unified portal for hundreds of online govt applications & tracking",
                topic = NagorikSebaTopic.IDENTITY,
                isPrivate = false,
                url = "https://www.mygov.bd",
                hotline = "333",
                logoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/MyGov_logo.svg?width=300",
                badgeBn = "সমন্বিত সেবা",
                badgeEn = "Unified Hub",
                keywords = listOf("mygov", "333", "a2i", "মাইগভ", "সমন্বিত", "সব সেবা", "নাগরিক সেবা")
            ),

            // 2. ভূমি ও ট্যাক্স সেবা (Land & Tax)
            NagorikSebaItem(
                id = "ns_ereturn",
                nameBn = "অনলাইন আয়কর রিটার্ন ও ট্যাক্স (e-Return)",
                nameEn = "Online Income Tax Return (e-Return)",
                providerBn = "জাতীয় রাজস্ব বোর্ড (NBR)",
                providerEn = "National Board of Revenue (NBR)",
                descBn = "ঘরে বসেই বার্ষিক আয়কর রিটার্ন দাখিল, ট্যাক্স ক্যালকুলেশন ও প্রত্যয়নপত্র",
                descEn = "Submit annual income tax return online & download tax acknowledgement",
                topic = NagorikSebaTopic.LAND_TAX,
                isPrivate = false,
                url = "https://etaxnbr.gov.bd",
                logoUrl = "https://en.wikipedia.org/wiki/Special:FilePath/NBR_logo.svg?width=300",
                badgeBn = "আয়কর / ট্যাক্স",
                badgeEn = "e-Return",
                keywords = listOf("tax", "ereturn", "etax", "income tax", "nbr", "ট্যাক্স", "আয়কর", "রিটার্ন", "কর")
            ),
            NagorikSebaItem(
                id = "ns_etin",
                nameBn = "ই-টিআইএন নিবন্ধন ও সনদ (e-TIN)",
                nameEn = "e-TIN Registration & Certificate",
                providerBn = "জাতীয় রাজস্ব বোর্ড (NBR)",
                providerEn = "National Board of Revenue (NBR)",
                descBn = "তাৎক্ষণিক ১২ ডিজিটের টিআইএন নম্বর নিবন্ধন ও টিআইএন সার্টিফিকেট ডাউনলোড",
                descEn = "Instant 12-digit Taxpayer Identification Number registration & download",
                topic = NagorikSebaTopic.LAND_TAX,
                isPrivate = false,
                url = "https://secure.incometax.gov.bd",
                logoUrl = "https://en.wikipedia.org/wiki/Special:FilePath/NBR_logo.svg?width=300",
                badgeBn = "ই-টিআইএন",
                badgeEn = "e-TIN",
                keywords = listOf("tin", "etin", "incometax", "tax", "টিআইএন", "ই-টিআইএন", "ট্যাক্স")
            ),
            NagorikSebaItem(
                id = "ns_nbr",
                nameBn = "জাতীয় রাজস্ব বোর্ড (NBR - কর ও ভ্যাট)",
                nameEn = "National Board of Revenue (Tax & VAT)",
                providerBn = "অভ্যন্তরীণ সম্পদ বিভাগ, অর্থ মন্ত্রণালয়",
                providerEn = "Internal Resources Division, Finance",
                descBn = "আয়কর, ভ্যাট, শুল্ক, কর আইন, ফর্ম ও বিআইএন/ভ্যাট অনলাইন সেবা",
                descEn = "Income tax, VAT, customs regulations, forms & BIN verification",
                topic = NagorikSebaTopic.LAND_TAX,
                isPrivate = false,
                url = "https://nbr.gov.bd/",
                logoUrl = "https://en.wikipedia.org/wiki/Special:FilePath/NBR_logo.svg?width=300",
                badgeBn = "ভ্যাট ও কর",
                badgeEn = "Tax & VAT",
                keywords = listOf("nbr", "vat", "customs", "tax", "এনবিআর", "ভ্যাট", "ট্যাক্স", "কর")
            ),
            NagorikSebaItem(
                id = "ns_achallan",
                nameBn = "এ-চালান (সরকারি ফি ও ট্যাক্স জমা)",
                nameEn = "Automated Challan (A-Challan)",
                providerBn = "অর্থ বিভাগ, অর্থ মন্ত্রণালয়",
                providerEn = "Finance Division, Ministry of Finance",
                descBn = "পাসপোর্ট ফি, ভ্যাট, আয়কর, পুলিশ ক্লিয়ারেন্স ও সব সরকারি চালান পেমেন্ট",
                descEn = "Pay passport fees, PCC fees, tax, VAT & treasury challans online",
                topic = NagorikSebaTopic.LAND_TAX,
                isPrivate = false,
                url = "https://ibas.finance.gov.bd/",
                logoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/IBAS_logo.svg?width=300",
                badgeBn = "এ-চালান",
                badgeEn = "Govt Fee",
                keywords = listOf("achallan", "challan", "fee", "treasury", "এ-চালান", "চালান", "সরকারি ফি")
            ),
            NagorikSebaItem(
                id = "ns_smart_land",
                nameBn = "স্মার্ট ভূমি সেবা ও ই-নামজারি",
                nameEn = "Smart Land Portal & e-Mutation",
                providerBn = "ভূমি মন্ত্রণালয়",
                providerEn = "Ministry of Land",
                descBn = "অনলাইনে জমির নামজারি আবেদন, জমা-খারিজ, মিউটেশন স্ট্যাটাস ও ভূমি সেবা",
                descEn = "Online land mutation application, khatian update & smart land services",
                topic = NagorikSebaTopic.LAND_TAX,
                isPrivate = false,
                url = "https://land.gov.bd",
                hotline = "16122",
                badgeBn = "ভূমি / নামজারি",
                badgeEn = "Land Portal",
                keywords = listOf("land", "namjari", "mutation", "bhumi", "jomi", "ভূমি", "জমি", "নামজারি", "16122")
            ),
            NagorikSebaItem(
                id = "ns_eporcha",
                nameBn = "ই-পর্চা, খতিয়ান ও মৌজা ম্যাপ",
                nameEn = "e-Porcha, Khatian & Mouza Map",
                providerBn = "ভূমি রেকর্ড ও জরিপ অধিদপ্তর (DLRS)",
                providerEn = "Department of Land Records & Surveys",
                descBn = "সিএস, এসএ, আরএস ও বিএস খতিয়ান অনুসন্ধান ও সত্যায়িত পর্চা আবেদন",
                descEn = "Search CS, SA, RS, BS khatian records & apply for certified porcha",
                topic = NagorikSebaTopic.LAND_TAX,
                isPrivate = false,
                url = "https://dlrms.land.gov.bd/",
                hotline = "16122",
                badgeBn = "ই-পর্চা",
                badgeEn = "e-Porcha",
                keywords = listOf("eporcha", "porcha", "khatian", "mouza", "land", "পর্চা", "খতিয়ান", "মৌজা")
            ),
            NagorikSebaItem(
                id = "ns_ldtax",
                nameBn = "অনলাইন ভূমি উন্নয়ন কর (খাজনা ও দাখিলা)",
                nameEn = "Land Development Tax (e-Khajna)",
                providerBn = "ভূমি সংস্কার বোর্ড",
                providerEn = "Land Reform Board",
                descBn = "অনলাইনে জমির খাজনা পরিশোধ ও কিউআর কোডযুক্ত দাখিলা সংগ্রহ",
                descEn = "Pay annual land development tax online & get QR-verified dakhila",
                topic = NagorikSebaTopic.LAND_TAX,
                isPrivate = false,
                url = "https://ldtax.gov.bd",
                hotline = "16122",
                badgeBn = "খাজনা",
                badgeEn = "e-Khajna",
                keywords = listOf("ldtax", "khajna", "dakhila", "land tax", "খাজনা", "দাখিলা", "ভূমি কর")
            ),

            // 3. বিল, পরিবহন ও যাতায়াত (Bills & Transport)
            NagorikSebaItem(
                id = "ns_brta",
                nameBn = "বিআরটিএ ড্রাইভিং লাইসেন্স ও যানবাহন (BSP)",
                nameEn = "BRTA Driving License & Vehicle Portal",
                providerBn = "বাংলাদেশ সড়ক পরিবহন কর্তৃপক্ষ (BRTA)",
                providerEn = "Bangladesh Road Transport Authority",
                descBn = "লার্নার কার্ড, স্মার্ট ড্রাইভিং লাইসেন্স, ট্যাক্স টোকেন ও ফিটনেস নবায়ন",
                descEn = "Learner permit, smart driving license, tax token & fitness renewal",
                topic = NagorikSebaTopic.UTILITY_TRANSPORT,
                isPrivate = false,
                url = "https://bsp.brta.gov.bd",
                hotline = "16107",
                logoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Emblem_of_Bangladesh_Road_Transport_Authority_(BRTA).svg?width=300",
                badgeBn = "ড্রাইভিং / গাড়ি",
                badgeEn = "BRTA BSP",
                keywords = listOf("brta", "bsp", "driving", "license", "vehicle", "বিআরটিএ", "ড্রাইভিং", "লাইসেন্স", "গাড়ি")
            ),
            NagorikSebaItem(
                id = "ns_railway",
                nameBn = "বাংলাদেশ রেলওয়ে ই-টিকিট",
                nameEn = "Bangladesh Railway e-Ticket",
                providerBn = "বাংলাদেশ রেলওয়ে, রেলপথ মন্ত্রণালয়",
                providerEn = "Bangladesh Railway",
                descBn = "সারা দেশের আন্তঃনগর ট্রেনের অনলাইন টিকিট বুকিং ও টিকিট ভেরিফিকেশন",
                descEn = "Book intercity train tickets online & verify Bangladesh Railway tickets",
                topic = NagorikSebaTopic.UTILITY_TRANSPORT,
                isPrivate = false,
                url = "https://eticket.railway.gov.bd",
                logoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Bangladesh_Railway_Logo.svg?width=300",
                badgeBn = "ট্রেন টিকিট",
                badgeEn = "Train Ticket",
                keywords = listOf("railway", "train", "eticket", "ticket", "রেলওয়ে", "ট্রেন", "টিকিট")
            ),
            NagorikSebaItem(
                id = "ns_ekpay",
                nameBn = "একপে (EkPay) বিল পেমেন্ট",
                nameEn = "EkPay Unified Bill Payment",
                providerBn = "এটুআই (a2i), আইসিটি বিভাগ",
                providerEn = "a2i, ICT Division",
                descBn = "বিদ্যুৎ, গ্যাস, পানি, পাসপোর্ট ফি ও সকল সরকারি-বেসরকারি বিল পরিশোধ",
                descEn = "Pay electricity, gas, water, municipality & govt fees in one place",
                topic = NagorikSebaTopic.UTILITY_TRANSPORT,
                isPrivate = false,
                url = "https://www.ekpay.gov.bd",
                badgeBn = "বিল পেমেন্ট",
                badgeEn = "EkPay Bill",
                keywords = listOf("ekpay", "bill", "utility", "electricity", "gas", "water", "একপে", "বিল", "বিদ্যুৎ")
            ),
            NagorikSebaItem(
                id = "ns_desco",
                nameBn = "ডেসকো প্রিপেইড ও বিদ্যুৎ বিল (DESCO)",
                nameEn = "DESCO Electricity & Prepaid Token",
                providerBn = "ঢাকা ইলেকট্রিক সাপ্লাই কোম্পানি লিমিটেড",
                providerEn = "Dhaka Electric Supply Company Ltd.",
                descBn = "ঢাকা উত্তর এলাকার বিদ্যুৎ বিল চেক, প্রিপেইড মিটার রিচার্জ ও অভিযোগ",
                descEn = "Check electricity bills, recharge prepaid meter & file complaints",
                topic = NagorikSebaTopic.UTILITY_TRANSPORT,
                isPrivate = false,
                url = "https://desco.gov.bd/",
                hotline = "16120",
                logoUrl = "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_DESCO.svg?width=300",
                badgeBn = "বিদ্যুৎ বিল",
                badgeEn = "DESCO",
                keywords = listOf("desco", "electricity", "power", "prepaid", "ডেসকো", "বিদ্যুৎ", "বিল")
            ),
            NagorikSebaItem(
                id = "ns_breb",
                nameBn = "পল্লী বিদ্যুতায়ন বোর্ড (BREB)",
                nameEn = "Rural Electrification Board (Palli Bidyut)",
                providerBn = "বাংলাদেশ পল্লী বিদ্যুতায়ন বোর্ড",
                providerEn = "Bangladesh Rural Electrification Board",
                descBn = "সারা দেশের পল্লী বিদ্যুৎ নতুন সংযোগ আবেদন, বিল ও প্রিপেইড সেবা",
                descEn = "New electricity connection, bill inquiry & Palli Bidyut Samity services",
                topic = NagorikSebaTopic.UTILITY_TRANSPORT,
                isPrivate = false,
                url = "https://reb.gov.bd",
                badgeBn = "পল্লী বিদ্যুৎ",
                badgeEn = "Palli Bidyut",
                keywords = listOf("breb", "reb", "palli bidyut", "electricity", "পল্লী বিদ্যুৎ", "বিদ্যুৎ")
            ),
            NagorikSebaItem(
                id = "ns_titas",
                nameBn = "তিতাস গ্যাস সেবা ও বিল (Titas Gas)",
                nameEn = "Titas Gas Transmission & Distribution",
                providerBn = "জ্বালানি ও খনিজ সম্পদ বিভাগ",
                providerEn = "Energy & Mineral Resources Division",
                descBn = "আবাসিক ও বাণিজ্যিক গ্যাস সংযোগ, বিল তথ্য, প্রিপেইড মিটার ও জরুরি সেবা",
                descEn = "Gas bill info, prepaid gas meter services & emergency leak reporting",
                topic = NagorikSebaTopic.UTILITY_TRANSPORT,
                isPrivate = false,
                url = "https://titasgas.gov.bd/",
                hotline = "16496",
                logoUrl = "https://en.wikipedia.org/wiki/Special:FilePath/Titas_Gas_logo.png?width=300",
                badgeBn = "গ্যাস সেবা",
                badgeEn = "Titas Gas",
                keywords = listOf("titas", "gas", "bill", "তিতাস", "গ্যাস", "বিল")
            ),
            NagorikSebaItem(
                id = "ns_dwasa",
                nameBn = "ঢাকা ওয়াসা পানি বিল ও সেবা",
                nameEn = "Dhaka WASA Water Bill & Services",
                providerBn = "ঢাকা ওয়াসা, স্থানীয় সরকার বিভাগ",
                providerEn = "Dhaka WASA",
                descBn = "অনলাইন পানির বিল পরিশোধ, নতুন সংযোগ আবেদন ও ওয়াসা অভিযোগ কেন্দ্র",
                descEn = "Pay water bills online, new connection requests & helpline support",
                topic = NagorikSebaTopic.UTILITY_TRANSPORT,
                isPrivate = false,
                url = "https://dwasa.org.bd",
                hotline = "16162",
                logoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Seal_of_Dhaka_Water_Supply_and_Sewerage_Authority.svg?width=300",
                badgeBn = "পানি সেবা",
                badgeEn = "WASA",
                keywords = listOf("wasa", "dwasa", "water", "bill", "ওয়াসা", "পানি", "বিল")
            ),
            NagorikSebaItem(
                id = "ns_shohoz",
                nameBn = "সহজ বাস, লঞ্চ ও ইভেন্ট টিকিট (Shohoz)",
                nameEn = "Shohoz Bus, Launch & Travel Tickets",
                providerBn = "সহজ লিমিটেড (বেসরকারি সেবা)",
                providerEn = "Shohoz Ltd. (Private Platform)",
                descBn = "বাস ও লঞ্চের টিকিট বুকিং, সিট নির্বাচন ও অনলাইন ট্রাভেল টিকিটিং",
                descEn = "Book inter-district bus & launch tickets online across Bangladesh",
                topic = NagorikSebaTopic.UTILITY_TRANSPORT,
                isPrivate = true,
                url = "https://www.shohoz.com",
                hotline = "16374",
                badgeBn = "বাস/লঞ্চ টিকিট",
                badgeEn = "Bus Ticket",
                keywords = listOf("shohoz", "bus", "launch", "ticket", "travel", "সহজ", "বাস", "লঞ্চ", "টিকিট")
            ),
            NagorikSebaItem(
                id = "ns_pathao",
                nameBn = "পাঠাও রাইড, ফুড ও কুরিয়ার (Pathao)",
                nameEn = "Pathao Ride, Food & Parcel Delivery",
                providerBn = "পাঠাও লিমিটেড (বেসরকারি সেবা)",
                providerEn = "Pathao Ltd. (Private Platform)",
                descBn = "শহরের দৈনন্দিন যাতায়াত, রাইড শেয়ারিং, খাবার ও জরুরি পার্সেল ডেলিভারি",
                descEn = "Daily city ride-sharing, food delivery & on-demand courier service",
                topic = NagorikSebaTopic.UTILITY_TRANSPORT,
                isPrivate = true,
                url = "https://pathao.com",
                badgeBn = "রাইড ও ডেলিভারি",
                badgeEn = "Ride & Parcel",
                keywords = listOf("pathao", "ride", "bike", "car", "food", "parcel", "পাঠাও", "রাইড", "ডেলিভারি")
            ),
            NagorikSebaItem(
                id = "ns_usbangla",
                nameBn = "ইউএস-বাংলা এয়ারলাইন্স (অভ্যন্তরীণ ও আন্তর্জাতিক)",
                nameEn = "US-Bangla Airlines Flight Booking",
                providerBn = "ইউএস-বাংলা এয়ারলাইন্স (বেসরকারি)",
                providerEn = "US-Bangla Airlines (Private)",
                descBn = "ঢাকা-চট্টগ্রাম-সিলেট-কক্সবাজারসহ অভ্যন্তরীণ ও আন্তর্জাতিক ফ্লাইট টিকিট",
                descEn = "Domestic & international air ticket booking and flight schedules",
                topic = NagorikSebaTopic.UTILITY_TRANSPORT,
                isPrivate = true,
                url = "https://usbair.com",
                hotline = "13605",
                badgeBn = "বিমান টিকিট",
                badgeEn = "Airlines",
                keywords = listOf("us bangla", "flight", "air", "ticket", "বিমান", "ফ্লাইট", "টিকিট")
            ),

            // 4. আর্থিক, MFS ও কুরিয়ার (Finance, MFS & Courier)
            NagorikSebaItem(
                id = "ns_bkash",
                nameBn = "বিকাশ (bKash - পেমেন্ট, বিল ও রেমিট্যান্স)",
                nameEn = "bKash Mobile Financial Services",
                providerBn = "বিকাশ লিমিটেড (বেসরকারি MFS)",
                providerEn = "bKash Limited (Private MFS)",
                descBn = "ডায়াল *247# — বিল পেমেন্ট, সরকারি ফি, মোবাইল রিচার্জ, সেন্ড মানি ও রেমিট্যান্স",
                descEn = "Dial *247# — Pay utility & govt bills, send money, recharge & remittance",
                topic = NagorikSebaTopic.FINANCE_COURIER,
                isPrivate = true,
                url = "https://www.bkash.com",
                hotline = "16247",
                badgeBn = "MFS / *247#",
                badgeEn = "MFS / *247#",
                keywords = listOf("bkash", "mfs", "247", "send money", "bill", "বিকাশ", "মোবাইল ব্যাংকিং", "টাকা")
            ),
            NagorikSebaItem(
                id = "ns_nagad",
                nameBn = "নগদ (Nagad - ডিজিটাল আর্থিক ও ভাতা সেবা)",
                nameEn = "Nagad Digital Financial Service",
                providerBn = "বাংলাদেশ ডাক বিভাগের ডিজিটাল ফিন্যান্সিয়াল সার্ভিস",
                providerEn = "Bangladesh Post Office DFS",
                descBn = "ডায়াল *167# — সরকারি ভাতা, উপবৃত্তি গ্রহণ, বিল পেমেন্ট ও কম খরচে ক্যাশ আউট",
                descEn = "Dial *167# — Receive govt allowances, stipends, pay bills & transfer money",
                topic = NagorikSebaTopic.FINANCE_COURIER,
                isPrivate = true,
                url = "https://nagad.com.bd",
                hotline = "16167",
                badgeBn = "MFS / *167#",
                badgeEn = "MFS / *167#",
                keywords = listOf("nagad", "mfs", "167", "bhata", "stipend", "নগদ", "ভাতা", "উপবৃত্তি")
            ),
            NagorikSebaItem(
                id = "ns_rocket",
                nameBn = "রকেট (Rocket - ডাচ-বাংলা মোবাইল ব্যাংকিং)",
                nameEn = "Rocket Mobile Banking (DBBL)",
                providerBn = "ডাচ-বাংলা ব্যাংক পিএলসি (বেসরকারি)",
                providerEn = "Dutch-Bangla Bank PLC (Private)",
                descBn = "ডায়াল *322# — এটিএম ক্যাশ আউট, বিল পে, টিউশন ফি ও রেমিট্যান্স সেবা",
                descEn = "Dial *322# — ATM cashout, utility bills, tuition fees & banking transfers",
                topic = NagorikSebaTopic.FINANCE_COURIER,
                isPrivate = true,
                url = "https://www.dutchbanglabank.com/rocket/rocket.html",
                hotline = "16216",
                badgeBn = "MFS / *322#",
                badgeEn = "MFS / *322#",
                keywords = listOf("rocket", "dbbl", "mfs", "322", "রকেট", "ডাচ বাংলা")
            ),
            NagorikSebaItem(
                id = "ns_sonali_bank",
                nameBn = "সোনালী ব্যাংক ও অনলাইন সরকারি ফি (Sonali Pay)",
                nameEn = "Sonali Bank PLC & Govt Payment",
                providerBn = "সোনালী ব্যাংক পিএলসি (রাষ্ট্রায়ত্ত ব্যাংক)",
                providerEn = "Sonali Bank PLC (State-Owned)",
                descBn = "ভর্তি ফি, সরকারি চালান, ট্রেজারি পেমেন্ট ও দেশব্যাপী ব্যাংকিং সেবা",
                descEn = "Pay govt fees, university admission fees, treasury & public banking",
                topic = NagorikSebaTopic.FINANCE_COURIER,
                isPrivate = false,
                url = "https://www.sonalibank.com.bd",
                badgeBn = "সরকারি ব্যাংক",
                badgeEn = "Govt Bank",
                keywords = listOf("sonali", "bank", "sonali pay", "fee", "সোনালী", "ব্যাংক", "সরকারি ফি")
            ),
            NagorikSebaItem(
                id = "ns_steadfast",
                nameBn = "স্টেডফাস্ট কুরিয়ার (Steadfast Courier)",
                nameEn = "Steadfast Courier & Parcel Tracking",
                providerBn = "স্টেডফাস্ট কুরিয়ার লিমিটেড (বেসরকারি)",
                providerEn = "Steadfast Courier Ltd. (Private)",
                descBn = "দেশব্যাপী হোম ডেলিভারি, অনলাইন পার্সেল ট্র্যাকিং ও ক্যাশ অন ডেলিভারি",
                descEn = "Nationwide home parcel delivery, tracking & cash-on-delivery service",
                topic = NagorikSebaTopic.FINANCE_COURIER,
                isPrivate = true,
                url = "https://steadfast.com.bd",
                badgeBn = "কুরিয়ার",
                badgeEn = "Courier",
                keywords = listOf("steadfast", "courier", "parcel", "delivery", "স্টেডফাস্ট", "কুরিয়ার", "পার্সেল")
            ),
            NagorikSebaItem(
                id = "ns_sundarban",
                nameBn = "সুন্দরবন কুরিয়ার সার্ভিস",
                nameEn = "Sundarban Courier Service",
                providerBn = "সুন্দরবন কুরিয়ার সার্ভিস (বেসরকারি)",
                providerEn = "Sundarban Courier Service (Private)",
                descBn = "জেলা-উপজেলায় জরুরি ডকুমেন্ট ও পার্সেল প্রেরণ ও কনসাইনমেন্ট ট্র্যাকিং",
                descEn = "Nationwide document & parcel courier with branch tracking",
                topic = NagorikSebaTopic.FINANCE_COURIER,
                isPrivate = true,
                url = "https://www.sundarbancourierltd.com",
                badgeBn = "কুরিয়ার",
                badgeEn = "Courier",
                keywords = listOf("sundarban", "courier", "parcel", "সুন্দরবন", "কুরিয়ার", "পার্সেল")
            ),
            NagorikSebaItem(
                id = "ns_bd_post",
                nameBn = "বাংলাদেশ ডাক বিভাগ (e-Post & ইএমএস)",
                nameEn = "Bangladesh Post Office",
                providerBn = "ডাক ও টেলিযোগাযোগ বিভাগ",
                providerEn = "Posts and Telecommunications Division",
                descBn = "রেজিস্টার্ড ডাক, ইএমএস পার্সেল, সঞ্চয়পত্র ও ডাক জীবন বীমা সেবা",
                descEn = "Registered mail, EMS international parcel, postal savings & tracking",
                topic = NagorikSebaTopic.FINANCE_COURIER,
                isPrivate = false,
                url = "https://bangladeshpost.gov.bd",
                badgeBn = "ডাক বিভাগ",
                badgeEn = "Post Office",
                keywords = listOf("post", "postal", "ems", "dak", "ডাক", "পোস্ট", "পার্সেল")
            ),

            // 5. স্বাস্থ্য, সামাজিক ও প্রবাসী (Health, Social & Expat)
            NagorikSebaItem(
                id = "ns_shastho_batayon",
                nameBn = "স্বাস্থ্য বাতায়ন (১৬২৬৩ টেলিমেডিসিন)",
                nameEn = "Shastho Batayon (16263 Health Desk)",
                providerBn = "স্বাস্থ্য অধিদপ্তর (DGHS)",
                providerEn = "Directorate General of Health Services",
                descBn = "২৪ ঘণ্টা সরকারি ডাক্তারের পরামর্শ, হাসপাতাল তথ্য ও জরুরি চিকিৎসা সহায়তা",
                descEn = "24/7 government doctor consultation, hospital info & medical helpline",
                topic = NagorikSebaTopic.HEALTH_SOCIAL,
                isPrivate = false,
                url = "https://16263.dghs.gov.bd",
                hotline = "16263",
                logoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Directorate_General_of_Health_Services(DGHS).svg?width=300",
                badgeBn = "টেলিমেডিসিন",
                badgeEn = "16263 Health",
                keywords = listOf("health", "doctor", "16263", "shastho", "স্বাস্থ্য", "ডাক্তার", "টেলিমেডিসিন")
            ),
            NagorikSebaItem(
                id = "ns_surokkha",
                nameBn = "সুরক্ষা টিকা নিবন্ধন ও সনদ (Surokkha)",
                nameEn = "Surokkha Vaccine Registration & Certificate",
                providerBn = "স্বাস্থ্য অধিদপ্তর ও আইসিটি বিভাগ",
                providerEn = "DGHS & ICT Division",
                descBn = "টিকা নিবন্ধন, ভ্যাকসিন কার্ড ও কিউআর কোডযুক্ত টিকা সনদ ডাউনলোড",
                descEn = "Vaccine registration, card status & QR-verified certificate download",
                topic = NagorikSebaTopic.HEALTH_SOCIAL,
                isPrivate = false,
                url = "https://surokkha.gov.bd",
                badgeBn = "টিকা সনদ",
                badgeEn = "Vaccine",
                keywords = listOf("surokkha", "vaccine", "tika", "টিকা", "সুরক্ষা", "ভ্যাকসিন")
            ),
            NagorikSebaItem(
                id = "ns_social_allowance",
                nameBn = "সামাজিক নিরাপত্তা ভাতা (বয়স্ক, বিধবা ও প্রতিবন্ধী)",
                nameEn = "Social Safety Allowance Portal (DSS)",
                providerBn = "সমাজসেবা অধিদপ্তর (DSS)",
                providerEn = "Department of Social Services",
                descBn = "বয়স্ক ভাতা, বিধবা ভাতা, প্রতিবন্ধী ভাতা ও শিক্ষা উপবৃত্তি অনলাইন আবেদন",
                descEn = "Apply & track old-age, widow, disability allowances & social safety",
                topic = NagorikSebaTopic.HEALTH_SOCIAL,
                isPrivate = false,
                url = "https://dss.bhata.gov.bd/",
                badgeBn = "সরকারি ভাতা",
                badgeEn = "Allowance",
                keywords = listOf("allowance", "bhata", "dss", "social", "ভাতা", "বয়স্ক", "বিধবা", "প্রতিবন্ধী", "সমাজসেবা")
            ),
            NagorikSebaItem(
                id = "ns_tcb",
                nameBn = "টিসিবি (TCB - ফ্যামিলি কার্ড ও ন্যায্যমূল্য)",
                nameEn = "Trading Corporation of Bangladesh (TCB)",
                providerBn = "বাণিজ্য মন্ত্রণালয়",
                providerEn = "Ministry of Commerce",
                descBn = "স্মার্ট ফ্যামিলি কার্ড ও ন্যায্যমূল্যে নিত্যপণ্য বিক্রয় তথ্য",
                descEn = "Smart Family Card details & subsidized essential commodities program",
                topic = NagorikSebaTopic.HEALTH_SOCIAL,
                isPrivate = false,
                url = "https://tcb.gov.bd",
                badgeBn = "ফ্যামিলি কার্ড",
                badgeEn = "TCB Card",
                keywords = listOf("tcb", "family card", "ration", "টিসিবি", "ফ্যামিলি কার্ড", "রেশন")
            ),
            NagorikSebaItem(
                id = "ns_amiprobashi",
                nameBn = "আমি প্রবাসী (বিদেশ যাত্রা ও বিএমইটি সেবা)",
                nameEn = "Ami Probashi Expatriate Portal",
                providerBn = "প্রবাসী কল্যাণ ও বৈদেশিক কর্মসংস্থান মন্ত্রণালয় অনুমোদিত",
                providerEn = "Approved by Ministry of Expatriates' Welfare",
                descBn = "বিএমইটি রেজিস্ট্রেশন, পিডিও সেশন বুকিং, বিএমইটি স্মার্ট কার্ড ও ক্লিয়ারেন্স",
                descEn = "BMET registration, PDO booking, smart card & emigration clearance",
                topic = NagorikSebaTopic.HEALTH_SOCIAL,
                isPrivate = true,
                url = "https://www.amiprobashi.com",
                badgeBn = "প্রবাসী সেবা",
                badgeEn = "Expatriate",
                keywords = listOf("probashi", "amiprobashi", "bmet", "abroad", "প্রবাসী", "আমি প্রবাসী", "বিদেশ")
            ),
            NagorikSebaItem(
                id = "ns_bmet",
                nameBn = "বিএমইটি প্রবাসী নিবন্ধন ও ক্লিয়ারেন্স",
                nameEn = "BMET Overseas Employment & Clearance",
                providerBn = "জনশক্তি কর্মসংস্থান ও প্রশিক্ষণ ব্যুরো",
                providerEn = "Bureau of Manpower, Employment & Training",
                descBn = "বৈদেশিক কর্মসংস্থান নিবন্ধন, প্রশিক্ষণ কেন্দ্র ও ইমিগ্রেশন ক্লিয়ারেন্স যাচাই",
                descEn = "Official overseas manpower registration, training & clearance check",
                topic = NagorikSebaTopic.HEALTH_SOCIAL,
                isPrivate = false,
                url = "http://www.bmet.gov.bd",
                hotline = "16135",
                logoUrl = "https://en.wikipedia.org/wiki/Special:FilePath/Bureau_of_Manpower_Employment_and_Training.png?width=300",
                badgeBn = "বিএমইটি",
                badgeEn = "BMET",
                keywords = listOf("bmet", "probashi", "clearance", "বিএমইটি", "প্রবাসী", "জনশক্তি")
            ),
            NagorikSebaItem(
                id = "ns_doctime",
                nameBn = "ডকটাইম (DocTime - ২৪/৭ ভিডিও ডাক্তার)",
                nameEn = "DocTime Online Doctor & Diagnostics",
                providerBn = "ডকটাইম (বেসরকারি টেলিমেডিসিন সেবা)",
                providerEn = "DocTime (Private Telemedicine)",
                descBn = "মোবাইলে বিশেষজ্ঞ ডাক্তারের ভিডিও কনসাল্টেশন, ই-প্রেসক্রিপশন ও টেস্ট",
                descEn = "24/7 video doctor consultation, e-prescription & lab sample pickup",
                topic = NagorikSebaTopic.HEALTH_SOCIAL,
                isPrivate = true,
                url = "https://doctime.com.bd",
                badgeBn = "ভিডিও ডাক্তার",
                badgeEn = "Telemedicine",
                keywords = listOf("doctime", "doctor", "telemedicine", "health", "ডকটাইম", "ডাক্তার", "টেলিমেডিসিন")
            ),
            NagorikSebaItem(
                id = "ns_labaid",
                nameBn = "ল্যাবএইড হাসপাতাল ও ডায়াগনস্টিক",
                nameEn = "Labaid Hospital & Diagnostic Services",
                providerBn = "ল্যাবএইড গ্রুপ (বেসরকারি স্বাস্থ্যসেবা)",
                providerEn = "Labaid Group (Private Healthcare)",
                descBn = "ডাক্তার অ্যাপয়েন্টমেন্ট, ডায়াগনস্টিক রিপোর্ট ডাউনলোড ও হাসপাতাল শাখা",
                descEn = "Doctor serial booking, online lab report download & diagnostic care",
                topic = NagorikSebaTopic.HEALTH_SOCIAL,
                isPrivate = true,
                url = "https://labaidgroup.com",
                hotline = "10606",
                badgeBn = "বেসরকারি হাসপাতাল",
                badgeEn = "Private Clinic",
                keywords = listOf("labaid", "hospital", "diagnostic", "doctor", "ল্যাবএইড", "হাসপাতাল", "ডাক্তার")
            ),

            // 6. শিক্ষা, চাকরি ও অভিযোগ (Education, Jobs & Legal)
            NagorikSebaItem(
                id = "ns_board_result",
                nameBn = "শিক্ষা বোর্ড পরীক্ষার ফলাফল (SSC/HSC)",
                nameEn = "Education Board Exam Results",
                providerBn = "মাধ্যমিক ও উচ্চমাধ্যমিক শিক্ষা বোর্ড",
                providerEn = "Board of Intermediate & Secondary Education",
                descBn = "এসএসসি, এইচএসসি, দাখিল, আলিম ও সমমান পরীক্ষার অফিসিয়াল ফলাফল ও মার্কশিট",
                descEn = "Official SSC, HSC, Dakhil & Alim exam results with marksheet",
                topic = NagorikSebaTopic.EDUCATION_LEGAL,
                isPrivate = false,
                url = "http://www.educationboardresults.gov.bd",
                badgeBn = "পরীক্ষার ফল",
                badgeEn = "Board Result",
                keywords = listOf("result", "ssc", "hsc", "board", "ফলাফল", "রেজাল্ট", "বোর্ড", "শিক্ষা")
            ),
            NagorikSebaItem(
                id = "ns_nu",
                nameBn = "জাতীয় বিশ্ববিদ্যালয় ও ভর্তি পোর্টাল (NU)",
                nameEn = "National University & Admission Portal",
                providerBn = "জাতীয় বিশ্ববিদ্যালয়, বাংলাদেশ",
                providerEn = "National University, Bangladesh",
                descBn = "অনার্স/ডিগ্রি ভর্তি আবেদন, পরীক্ষার রুটিন, নোটিশ ও সনদ যাচাই",
                descEn = "Honours & degree admission, exam routine, notices & results",
                topic = NagorikSebaTopic.EDUCATION_LEGAL,
                isPrivate = false,
                url = "https://www.nu.ac.bd",
                logoUrl = "https://en.wikipedia.org/wiki/Special:FilePath/National_University%2C_Bangladesh_crest.svg?width=300",
                badgeBn = "জাতীয় বিশ্ববিদ্যালয়",
                badgeEn = "NU Portal",
                keywords = listOf("nu", "national university", "admission", "জাতীয় বিশ্ববিদ্যালয়", "ভর্তি", "কলেজ")
            ),
            NagorikSebaItem(
                id = "ns_grs",
                nameBn = "সরকারি অভিযোগ প্রতিকার ব্যবস্থা (GRS)",
                nameEn = "Grievance Redress System (GRS)",
                providerBn = "মন্ত্রিপরিষদ বিভাগ",
                providerEn = "Cabinet Division, Govt of Bangladesh",
                descBn = "যেকোনো সরকারি দপ্তরের সেবা সংক্রান্ত অভিযোগ অনলাইনে দাখিল ও ট্র্যাকিং",
                descEn = "Submit & track formal citizen grievances against any public office",
                topic = NagorikSebaTopic.EDUCATION_LEGAL,
                isPrivate = false,
                url = "https://www.grs.gov.bd",
                badgeBn = "অভিযোগ প্রতিকার",
                badgeEn = "GRS Portal",
                keywords = listOf("grs", "complaint", "grievance", "অভিযোগ", "প্রতিকার", "জিআরএস")
            ),
            NagorikSebaItem(
                id = "ns_dncrp",
                nameBn = "ভোক্তা অধিকার সংরক্ষণ ও অভিযোগ (DNCRP)",
                nameEn = "Consumer Rights Complaint Portal",
                providerBn = "জাতীয় ভোক্তা-অধিকার সংরক্ষণ অধিদপ্তর",
                providerEn = "DNCRP, Ministry of Commerce",
                descBn = "পণ্যের বাড়তি দাম, ভেজাল বা প্রতারণার বিরুদ্ধে অনলাইনে অভিযোগ করুন",
                descEn = "Report overpricing, adulteration or consumer fraud online",
                topic = NagorikSebaTopic.EDUCATION_LEGAL,
                isPrivate = false,
                url = "https://dncrp.gov.bd",
                hotline = "16121",
                badgeBn = "ভোক্তা অধিকার",
                badgeEn = "Consumer",
                keywords = listOf("dncrp", "consumer", "complaint", "16121", "ভোক্তা", "অভিযোগ", "দাম")
            ),
            NagorikSebaItem(
                id = "ns_alljobs",
                nameBn = "অল জবস সরকারি চাকরি পোর্টাল (Teletalk)",
                nameEn = "All Jobs Government Recruitment (Teletalk)",
                providerBn = "টেলিটক বাংলাদেশ লিমিটেড",
                providerEn = "Teletalk Bangladesh Ltd.",
                descBn = "এক জায়গায় সব সরকারি চাকরির বিজ্ঞপ্তি, আবেদন, অ্যাডমিট কার্ড ও কমন সিভি",
                descEn = "Central govt job notices, common CV application & admit cards",
                topic = NagorikSebaTopic.EDUCATION_LEGAL,
                isPrivate = false,
                url = "https://alljobs.teletalk.com.bd",
                badgeBn = "সরকারি চাকরি",
                badgeEn = "Govt Jobs",
                keywords = listOf("alljobs", "teletalk", "job", "govt job", "চাকরি", "নিয়োগ", "টেলিটক")
            ),
            NagorikSebaItem(
                id = "ns_bdjobs",
                nameBn = "বিডিজবস (Bdjobs - বেসরকারি ও কর্পোরেট চাকরি)",
                nameEn = "Bdjobs Private & Corporate Career Portal",
                providerBn = "বিডিজবস ডটকম লিমিটেড (বেসরকারি)",
                providerEn = "Bdjobs.com Ltd. (Private)",
                descBn = "দেশের শীর্ষ বেসরকারি প্রতিষ্ঠান, ব্যাংক, এনজিও ও টেক চাকরির সুযোগ",
                descEn = "Search private sector, corporate, NGO, bank & tech jobs across BD",
                topic = NagorikSebaTopic.EDUCATION_LEGAL,
                isPrivate = true,
                url = "https://www.bdjobs.com",
                badgeBn = "বেসরকারি চাকরি",
                badgeEn = "Private Jobs",
                keywords = listOf("bdjobs", "job", "career", "private job", "cv", "বিডিজবস", "চাকরি", "বেসরকারি")
            ),
            NagorikSebaItem(
                id = "ns_10ms",
                nameBn = "১০ মিনিট স্কুল (অনলাইন ক্লাস ও স্কিল)",
                nameEn = "10 Minute School Online Learning",
                providerBn = "১০ মিনিট স্কুল (বেসরকারি এডটেক)",
                providerEn = "10 Minute School (Private EdTech)",
                descBn = "একাডেমিক ক্লাস, ভর্তি প্রস্তুতি, বিসিএস-চাকরি ও ভাষা-স্কিল কোর্স",
                descEn = "Academic classes, admission prep, BCS job prep & skill courses",
                topic = NagorikSebaTopic.EDUCATION_LEGAL,
                isPrivate = true,
                url = "https://10minuteschool.com",
                badgeBn = "অনলাইন শিক্ষা",
                badgeEn = "EdTech",
                keywords = listOf("10 minute school", "education", "course", "skill", "স্কুল", "কোর্স", "শিক্ষা")
            )
        )

        fun matchesNagorikSebaSearch(
            item: NagorikSebaItem,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): Boolean {
            val normalizedQuery = normalizeSearchDigits(rawQuery)
            val tokens = expandBanglishTokens(normalizedQuery)
            if (tokens.isEmpty()) return true
            val haystack = buildString {
                append(item.nameBn.lowercase()).append(' ')
                append(item.nameEn.lowercase()).append(' ')
                append(item.providerBn.lowercase()).append(' ')
                append(item.providerEn.lowercase()).append(' ')
                append(item.descBn.lowercase()).append(' ')
                append(item.descEn.lowercase()).append(' ')
                append(item.topic.labelBn.lowercase()).append(' ')
                append(item.topic.labelEn.lowercase()).append(' ')
                append(item.badgeBn.lowercase()).append(' ')
                append(item.badgeEn.lowercase()).append(' ')
                append(if (item.isPrivate) "বেসরকারি private " else "সরকারি government govt public ")
                append(item.hotline.lowercase()).append(' ')
                append(item.url.lowercase()).append(' ')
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
            val q = normalizeSearchDigits(rawQuery)
            val tokens = expandBanglishTokens(q)
            if (directory == null || tokens.isEmpty()) return emptyList()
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
                    val distMatched = matchesAdminName(dist.nameEn, dist.nameBn, q)
                    for (upz in dist.upazilas) {
                        if (distMatched || matchesAdminName(upz.nameEn, upz.nameBn, q)) {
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
                            val unionLower = unionName.lowercase()
                            val unionHit = unionLower.contains(q) ||
                                tokens.all { grp -> grp.any { v -> unionLower.contains(v) } }
                            if (unionHit) {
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

        fun matchesMfsSearch(
            item: MfsServiceProvider,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): Boolean {
            val tokens = expandBanglishTokens(rawQuery)
            if (tokens.isEmpty()) return true
            val haystack = buildString {
                append(item.provider.lowercase()).append(' ')
                append(item.nameBn.lowercase()).append(' ')
                append(item.nameEn.lowercase()).append(' ')
                append(item.ussdCode.lowercase()).append(' ')
                append(item.contacts.hotline.lowercase()).append(' ')
                append(item.contacts.altPhone.joinToString(" ").lowercase()).append(' ')
                append(item.contacts.email.lowercase()).append(' ')
                append(item.contacts.website.lowercase()).append(' ')
                append(item.tags.joinToString(" ").lowercase()).append(' ')
                item.quickLinks.forEach { link ->
                    append(link.titleBn.lowercase()).append(' ')
                    append(link.titleEn.lowercase()).append(' ')
                    append(link.descBn.lowercase()).append(' ')
                }
                item.chargesSummaryBn.forEach { entry ->
                    append(entry.labelBn.lowercase()).append(' ')
                    append(entry.valueBn.lowercase()).append(' ')
                }
                item.limitsSummaryBn.forEach { entry ->
                    append(entry.labelBn.lowercase()).append(' ')
                    append(entry.valueBn.lowercase()).append(' ')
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

        fun matchesMobileOperatorSearch(
            item: MobileOperatorItem,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): Boolean {
            val tokens = expandBanglishTokens(rawQuery)
            if (tokens.isEmpty()) return true
            val haystack = buildString {
                append(item.provider.lowercase()).append(' ')
                append(item.nameBn.lowercase()).append(' ')
                append(item.nameEn.lowercase()).append(' ')
                append(item.customerCare.hotline.lowercase()).append(' ')
                append(item.customerCare.altPhone.joinToString(" ").lowercase()).append(' ')
                append(item.customerCare.email.joinToString(" ").lowercase()).append(' ')
                append(item.customerCare.careInfoBn.lowercase()).append(' ')
                append(item.noteBn.lowercase()).append(' ')
                append(item.tags.joinToString(" ").lowercase()).append(' ')
                item.ussdCodesBn.forEach { u ->
                    append(u.title.lowercase()).append(' ')
                    append(u.code.lowercase()).append(' ')
                }
                item.quickLinks.forEach { l ->
                    append(l.titleBn.lowercase()).append(' ')
                    append(l.titleEn.lowercase()).append(' ')
                    append(l.descBn.lowercase()).append(' ')
                    append(l.url.lowercase()).append(' ')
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

        fun matchesProfessionalInstituteSearch(
            item: ProfessionalInstituteItem,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): Boolean {
            val normalizedQuery = normalizeSearchDigits(rawQuery)
            if (normalizedQuery.isBlank()) return true
            val tokens = expandBanglishTokens(normalizedQuery)
            if (tokens.isEmpty()) return true
            val haystack = buildString {
                append(item.instituteName.lowercase()).append(' ')
                append(item.eiinNo.lowercase()).append(' ')
                append(item.divisionName.lowercase()).append(' ')
                append(item.districtName.lowercase()).append(' ')
                append(item.thanaName.lowercase()).append(' ')
                append(item.postOfficeName.lowercase()).append(' ')
                append(item.instituteTypeName.lowercase()).append(' ')
                append(item.educationLevelName.lowercase()).append(' ')
                append(item.email.lowercase()).append(' ')
                append(item.managementName.lowercase()).append(' ')
                append(item.isMpo.lowercase()).append(' ')
                append(item.instituteForWhom.lowercase()).append(' ')
                append(item.geographicalPositionName.lowercase()).append(' ')
                append(item.areaStatusName.lowercase())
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

        fun matchesTechnicalInstituteSearch(
            item: TechnicalInstituteItem,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): Boolean {
            val normalizedQuery = normalizeSearchDigits(rawQuery)
            if (normalizedQuery.isBlank()) return true
            val tokens = expandBanglishTokens(normalizedQuery)
            if (tokens.isEmpty()) return true
            val haystack = buildString {
                append(item.instituteName.lowercase()).append(' ')
                append(item.eiinNo.lowercase()).append(' ')
                append(item.divisionName.lowercase()).append(' ')
                append(item.districtName.lowercase()).append(' ')
                append(item.thanaName.lowercase()).append(' ')
                append(item.postOfficeName.lowercase()).append(' ')
                append(item.instituteTypeName.lowercase()).append(' ')
                append(item.educationLevelName.lowercase()).append(' ')
                append(item.email.lowercase()).append(' ')
                append(item.managementName.lowercase()).append(' ')
                append(item.isMpo.lowercase()).append(' ')
                append(item.instituteForWhom.lowercase()).append(' ')
                append(item.geographicalPositionName.lowercase()).append(' ')
                append(item.areaStatusName.lowercase())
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

        fun matchesGovtTechnicalInstituteSearch(
            item: GovtTechnicalInstituteItem,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): Boolean {
            val normalizedQuery = normalizeSearchDigits(rawQuery)
            if (normalizedQuery.isBlank()) return true
            val tokens = expandBanglishTokens(normalizedQuery)
            if (tokens.isEmpty()) return true
            val haystack = buildString {
                append(item.instituteName.lowercase()).append(' ')
                append(item.eiinNo.lowercase()).append(' ')
                append(item.divisionName.lowercase()).append(' ')
                append(item.districtName.lowercase()).append(' ')
                append(item.thanaName.lowercase()).append(' ')
                append(item.postOfficeName.lowercase()).append(' ')
                append(item.instituteTypeName.lowercase()).append(' ')
                append(item.educationLevelName.lowercase()).append(' ')
                append(item.email.lowercase()).append(' ')
                append(item.managementName.lowercase()).append(' ')
                append(item.isMpo.lowercase()).append(' ')
                append(item.instituteForWhom.lowercase()).append(' ')
                append(item.geographicalPositionName.lowercase()).append(' ')
                append(item.areaStatusName.lowercase())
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

        fun matchesCollegeSchoolInstituteSearch(
            item: CollegeSchoolInstituteItem,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): Boolean {
            val normalizedQuery = normalizeSearchDigits(rawQuery)
            if (normalizedQuery.isBlank()) return true
            val tokens = expandBanglishTokens(normalizedQuery)
            if (tokens.isEmpty()) return true
            val haystack = buildString {
                append(item.instituteName.lowercase()).append(' ')
                append(item.eiinNo.lowercase()).append(' ')
                append(item.divisionName.lowercase()).append(' ')
                append(item.districtName.lowercase()).append(' ')
                append(item.thanaName.lowercase()).append(' ')
                append(item.postOfficeName.lowercase()).append(' ')
                append(item.instituteTypeName.lowercase()).append(' ')
                append(item.educationLevelName.lowercase()).append(' ')
                append(item.email.lowercase()).append(' ')
                append(item.managementName.lowercase()).append(' ')
                append(item.isMpo.lowercase()).append(' ')
                append(item.instituteForWhom.lowercase()).append(' ')
                append(item.geographicalPositionName.lowercase()).append(' ')
                append(item.areaStatusName.lowercase())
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

        fun matchesMadrasahInstituteSearch(
            item: MadrasahInstituteItem,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): Boolean {
            val normalizedQuery = normalizeSearchDigits(rawQuery)
            if (normalizedQuery.isBlank()) return true
            val tokens = expandBanglishTokens(normalizedQuery)
            if (tokens.isEmpty()) return true
            val haystack = buildString {
                append(item.instituteName.lowercase()).append(' ')
                append(item.eiinNo.lowercase()).append(' ')
                append(item.divisionName.lowercase()).append(' ')
                append(item.districtName.lowercase()).append(' ')
                append(item.thanaName.lowercase()).append(' ')
                append(item.postOfficeName.lowercase()).append(' ')
                append(item.instituteTypeName.lowercase()).append(' ')
                append(item.educationLevelName.lowercase()).append(' ')
                append(item.email.lowercase()).append(' ')
                append(item.managementName.lowercase()).append(' ')
                append(item.isMpo.lowercase()).append(' ')
                append(item.instituteForWhom.lowercase()).append(' ')
                append(item.geographicalPositionName.lowercase()).append(' ')
                append(item.areaStatusName.lowercase())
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

        private val schoolWordSplitRegex = Regex("[\\s/.,()\\-:]+")

        fun matchesSchoolInstituteSearch(
            item: SchoolInstituteItem,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): Boolean {
            val normalizedQuery = normalizeSearchDigits(rawQuery)
            if (normalizedQuery.isBlank()) return true
            val tokens = expandBanglishTokens(normalizedQuery)
            if (tokens.isEmpty()) return true
            return matchesSchoolTokens(item, tokens, enableTypoTolerance)
        }

        fun searchSchoolInstitutes(
            items: List<SchoolInstituteItem>,
            rawQuery: String,
            enableTypoTolerance: Boolean = true
        ): List<SchoolInstituteItem> {
            val normalizedQuery = normalizeSearchDigits(rawQuery)
            if (normalizedQuery.isBlank()) return items
            val tokens = expandBanglishTokens(normalizedQuery)
            if (tokens.isEmpty()) return items
            return items.filter { matchesSchoolTokens(it, tokens, enableTypoTolerance) }
        }

        private fun matchesSchoolTokens(
            item: SchoolInstituteItem,
            tokens: List<List<String>>,
            enableTypoTolerance: Boolean
        ): Boolean {
            fun containsAnyField(variant: String): Boolean =
                item.instituteName.contains(variant, ignoreCase = true) ||
                    item.eiinNo.contains(variant, ignoreCase = true) ||
                    item.divisionName.contains(variant, ignoreCase = true) ||
                    item.districtName.contains(variant, ignoreCase = true) ||
                    item.thanaName.contains(variant, ignoreCase = true) ||
                    item.postOfficeName.contains(variant, ignoreCase = true) ||
                    item.instituteTypeName.contains(variant, ignoreCase = true) ||
                    item.educationLevelName.contains(variant, ignoreCase = true) ||
                    item.email.contains(variant, ignoreCase = true) ||
                    item.managementName.contains(variant, ignoreCase = true) ||
                    item.isMpo.contains(variant, ignoreCase = true) ||
                    item.instituteForWhom.contains(variant, ignoreCase = true) ||
                    item.geographicalPositionName.contains(variant, ignoreCase = true) ||
                    item.areaStatusName.contains(variant, ignoreCase = true)

            if (tokens.all { grp -> grp.any { containsAnyField(it) } }) {
                return true
            }
            if (!enableTypoTolerance) return false

            val canFuzzy = tokens.any { grp ->
                grp.any { v -> v.length >= 4 && v.all { it.code in 97..122 } }
            }
            if (!canFuzzy) return false

            val fuzzyWords = buildList {
                addAll(item.instituteName.lowercase().split(schoolWordSplitRegex))
                addAll(item.districtName.lowercase().split(schoolWordSplitRegex))
                addAll(item.thanaName.lowercase().split(schoolWordSplitRegex))
                addAll(item.divisionName.lowercase().split(schoolWordSplitRegex))
            }.filter { it.length >= 3 && it.all { c -> c.code in 97..122 } }

            return tokens.all { tokenGroup ->
                tokenGroup.any { variant ->
                    containsAnyField(variant) || (
                        variant.length >= 4 &&
                            variant.all { it.code in 97..122 } &&
                            fuzzyWords.any { w -> isFuzzyWordMatch(variant, w) }
                        )
                }
            }
        }

        private fun normalizeSearchDigits(raw: String): String {
            val sb = StringBuilder(raw.length)
            raw.forEach { ch ->
                when (ch) {
                    '০' -> sb.append('0')
                    '১' -> sb.append('1')
                    '২' -> sb.append('2')
                    '৩' -> sb.append('3')
                    '৪' -> sb.append('4')
                    '৫' -> sb.append('5')
                    '৬' -> sb.append('6')
                    '৭' -> sb.append('7')
                    '৮' -> sb.append('8')
                    '৯' -> sb.append('9')
                    else -> sb.append(ch)
                }
            }
            return sb.toString().trim().lowercase()
        }

        fun searchGlobalThanas(
            thanaDir: ThanaDirectoryData?,
            rawQuery: String,
            limit: Int = 25
        ): List<ThanaGlobalSearchMatch> {
            val tokens = expandBanglishTokens(rawQuery)
            if (thanaDir == null || tokens.isEmpty()) return emptyList()
            val results = mutableListOf<ThanaGlobalSearchMatch>()
            val seen = mutableSetOf<String>()

            for (metro in thanaDir.metropolitanUnits) {
                val metroHay = "${metro.nameBn.lowercase()} ${metro.nameEn.lowercase()} ${metro.districtBn.lowercase()} ${metro.districtEn.lowercase()} ${metro.code.lowercase()} থানা police station"
                for (thana in metro.thanas) {
                    val fullHay = "$metroHay ${thana.thanaBn.lowercase()} ${thana.thanaEn.lowercase()}"
                    val stationMatch = tokens.all { grp -> grp.any { fullHay.contains(it) } }
                    if (stationMatch && seen.add(thana.id)) {
                        results.add(
                            ThanaGlobalSearchMatch(
                                id = thana.id,
                                nameBn = "${thana.thanaBn} থানা",
                                nameEn = "${thana.thanaEn} Police Station",
                                subtitleBn = "${metro.nameBn} • ${metro.districtBn}",
                                subtitleEn = "${metro.nameEn} • ${metro.districtEn}",
                                website = thana.website?.takeIf { it.isNotBlank() } ?: metro.website,
                                isMetropolitan = true,
                                metroCode = metro.code
                            )
                        )
                        if (results.size >= limit) return results
                    }
                }
            }

            for (div in thanaDir.divisions) {
                for (dist in div.districts) {
                    val distHay = "${dist.districtBn.lowercase()} ${dist.districtEn.lowercase()} ${div.divisionBn.lowercase()} ${div.divisionEn.lowercase()} থানা police station"
                    for (thana in dist.upazilaThanas) {
                        val fullHay = "$distHay ${thana.thanaBn.lowercase()} ${thana.thanaEn.lowercase()}"
                        val stationMatch = tokens.all { grp -> grp.any { fullHay.contains(it) } }
                        if (stationMatch && seen.add(thana.id)) {
                            results.add(
                                ThanaGlobalSearchMatch(
                                    id = thana.id,
                                    nameBn = "${thana.thanaBn} থানা",
                                    nameEn = "${thana.thanaEn} Police Station",
                                    subtitleBn = "${dist.districtBn} জেলা পুলিশ • ${div.divisionBn}",
                                    subtitleEn = "${dist.districtEn} District Police • ${div.divisionEn}",
                                    website = thana.website?.takeIf { it.isNotBlank() }
                                        ?: dist.districtPoliceWebsite.orEmpty(),
                                    isMetropolitan = false
                                )
                            )
                            if (results.size >= limit) return results
                        }
                    }
                }
            }
            return results
        }

        fun searchGlobalPostOffices(
            postDir: PostOfficeDirectoryData?,
            rawQuery: String,
            limit: Int = 25
        ): List<PostOfficeItem> {
            val tokens = expandBanglishTokens(rawQuery)
            if (postDir == null || tokens.isEmpty()) return emptyList()
            val results = mutableListOf<PostOfficeItem>()
            for (div in postDir.divisions) {
                for (dist in div.districts) {
                    for (upz in dist.upazilas) {
                        for (po in upz.postOffices) {
                            val hay = buildString {
                                append(po.postOfficeBn.lowercase()).append(' ')
                                append(po.postOfficeEn.lowercase()).append(' ')
                                append(po.postCode.lowercase()).append(' ')
                                append(po.postalThanaBn.lowercase()).append(' ')
                                append(po.postalThanaEn.lowercase()).append(' ')
                                append(po.districtPostalBn.lowercase()).append(' ')
                                append(po.districtPostalEn.lowercase()).append(' ')
                                append(po.divisionBn.lowercase()).append(' ')
                                append(po.divisionEn.lowercase()).append(' ')
                                append("post office postcode ডাকঘর পোস্ট")
                            }
                            val hit = tokens.all { grp -> grp.any { hay.contains(it) } }
                            if (hit) {
                                results.add(po)
                                if (results.size >= limit) return results
                            }
                        }
                    }
                }
            }
            return results
        }

        fun normalizeBanglaNukta(input: String): String = input
            .replace("\u09AF\u09BC", "\u09DF") // য + ় -> য়
            .replace("\u09A1\u09BC", "\u09DC") // ড + ় -> ড়
            .replace("\u09A2\u09BC", "\u09DD") // ঢ + ় -> ঢ়

        fun matchesFireStationSearch(
            item: FireStationItem,
            rawQuery: String
        ): Boolean {
            val tokens = expandBanglishTokens(rawQuery)
            if (tokens.isEmpty()) return true
            val hay = normalizeBanglaNukta(
                buildString {
                    append(item.stationName.lowercase()).append(' ')
                    append(item.districtBn.lowercase()).append(' ')
                    append(item.districtEn.lowercase()).append(' ')
                    append(item.divisionBn.lowercase()).append(' ')
                    append(item.divisionEn.lowercase()).append(' ')
                    append(item.phone.lowercase()).append(' ')
                    append(item.serial.lowercase()).append(' ')
                    append("ফায়ার স্টেশন ফায়ার সার্ভিস সিভিল ডিফেন্স দমকল fire station fire service fscd 16163")
                }
            )
            return tokens.all { grp -> grp.any { hay.contains(normalizeBanglaNukta(it)) } }
        }

        fun searchGlobalFireStations(
            fireDir: FireStationDirectoryData?,
            rawQuery: String,
            limit: Int = 25
        ): List<FireStationItem> {
            val tokens = expandBanglishTokens(rawQuery)
            if (fireDir == null || tokens.isEmpty()) return emptyList()
            val results = mutableListOf<FireStationItem>()
            for (station in fireDir.allStations) {
                if (matchesFireStationSearch(station, rawQuery)) {
                    results.add(station)
                    if (results.size >= limit) return results
                }
            }
            return results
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
            publicUniversityDirectory: PublicUniversityDirectoryData? = null,
            privateInternationalUniversityDirectory: PrivateInternationalUniversityDirectoryData? = null,
            mfsServices: List<MfsServiceProvider> = emptyList(),
            mobileOperators: List<MobileOperatorItem> = emptyList(),
            thanaDirectory: ThanaDirectoryData? = null,
            postOfficeDirectory: PostOfficeDirectoryData? = null,
            fireStationDirectory: FireStationDirectoryData? = null,
            professionalInstitutes: List<ProfessionalInstituteItem> = emptyList(),
            technicalInstitutes: List<TechnicalInstituteItem> = emptyList(),
            govtTechnicalInstitutes: List<GovtTechnicalInstituteItem> = emptyList(),
            collegeSchoolInstitutes: List<CollegeSchoolInstituteItem> = emptyList(),
            madrasahInstitutes: List<MadrasahInstituteItem> = emptyList(),
            schoolInstitutes: List<SchoolInstituteItem> = emptyList(),
            isBangla: Boolean,
            enableTypoTolerance: Boolean = true,
            limit: Int = 8
        ): List<SearchSuggestion> {
            val q = normalizeSearchDigits(rawQuery)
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

            // 1D. Matching Nagorik Seba Category & Daily Public/Private Services
            if (q.contains("নাগরিক") || q.contains("nagorik") || q.contains("citizen") ||
                q.contains("daily") || q.contains("সনদ") || q.contains("প্রত্যয়ন")
            ) {
                val catKey = "cat_nagorik_seba"
                if (seenIds.add(catKey)) {
                    results.add(
                        SearchSuggestion(
                            id = catKey,
                            title = if (isBangla) "নাগরিক সেবা (দৈনন্দিন সরকারি ও বেসরকারি)" else "Nagorik Seba (All Daily Services)",
                            subtitle = if (isBangla) {
                                "NID, জন্ম নিবন্ধন, পাসপোর্ট, নাগরিক সনদ, ট্যাক্স, ভূমি, পুলিশ ক্লিয়ারেন্স ও বিল"
                            } else {
                                "NID, Birth Cert, Passport, Tax, Land, Police Clearance & Private Services"
                            },
                            badge = if (isBangla) "ক্যাটাগরি" else "Category",
                            target = SearchSuggestionTarget.OpenCategory("nagorik_seba")
                        )
                    )
                }
            }
            NAGORIK_SEBA_CATALOG
                .filter { matchesNagorikSebaSearch(it, q, enableTypoTolerance) }
                .take(3)
                .forEach { item ->
                    val title = if (isBangla) item.nameBn else item.nameEn
                    val urlKey = "url_${normalizeUrlKey(item.url)}"
                    val alreadyHasUrl = results.any {
                        val t = it.target
                        t is SearchSuggestionTarget.OpenPortal && normalizeUrlKey(t.url) == normalizeUrlKey(item.url)
                    }
                    if (!alreadyHasUrl && seenIds.add("ns_${item.id}") && seenIds.add(urlKey)) {
                        results.add(
                            SearchSuggestion(
                                id = "ns_${item.id}",
                                title = title,
                                subtitle = "${if (isBangla) item.providerBn else item.providerEn} • ${item.domainDisplay}",
                                badge = if (isBangla) {
                                    if (item.isPrivate) "নাগরিক • বেসরকারি" else "নাগরিক • সরকারি"
                                } else {
                                    if (item.isPrivate) "Private Service" else "Govt Service"
                                },
                                target = SearchSuggestionTarget.OpenPortal(
                                    title = title,
                                    url = item.url,
                                    itemId = item.id,
                                    subtitle = if (isBangla) item.descBn else item.descEn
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

            // 5B. Matching MFS & Mobile Operators
            mfsServices.filter { matchesMfsSearch(it, q, enableTypoTolerance) }.take(2).forEach { mfs ->
                val key = "mfs_${mfs.serviceId}"
                if (seenIds.add(key)) {
                    results.add(
                        SearchSuggestion(
                            id = key,
                            title = if (isBangla) mfs.nameBn else mfs.nameEn,
                            subtitle = "USSD ${mfs.ussdCode} • Hotline ${mfs.contacts.hotline}",
                            badge = if (isBangla) "MFS সেবা" else "MFS",
                            target = SearchSuggestionTarget.OpenPortal(
                                title = if (isBangla) mfs.nameBn else mfs.nameEn,
                                url = mfs.contacts.website,
                                itemId = mfs.serviceId,
                                subtitle = "${mfs.ussdCode} • ${mfs.contacts.hotline}"
                            )
                        )
                    )
                }
            }

            mobileOperators.filter { matchesMobileOperatorSearch(it, q, enableTypoTolerance) }.take(2).forEach { op ->
                val key = "tel_${op.serviceId}"
                if (seenIds.add(key)) {
                    results.add(
                        SearchSuggestion(
                            id = key,
                            title = if (isBangla) op.nameBn else op.nameEn,
                            subtitle = "Care ${op.customerCare.hotline} • ${op.primaryUssd}",
                            badge = if (isBangla) "মোবাইল অপারেটর" else "Telecom",
                            target = SearchSuggestionTarget.OpenPortal(
                                title = if (isBangla) op.nameBn else op.nameEn,
                                url = op.primaryWebsite,
                                itemId = op.serviceId,
                                subtitle = op.customerCare.careInfoBn
                            )
                        )
                    )
                }
            }

            // 5C. Matching Public & Private/International Universities
            publicUniversityDirectory?.categories?.flatMap { it.items }
                ?.filter { matchesPublicUniversitySearch(it, q, enableTypoTolerance) }
                ?.take(2)
                ?.forEach { univ ->
                    val key = "pubu_${univ.id}"
                    if (seenIds.add(key)) {
                        results.add(
                            SearchSuggestion(
                                id = key,
                                title = if (isBangla) univ.nameBn else univ.nameEn,
                                subtitle = "${univ.shortName} • ${univ.domainDisplay}",
                                badge = if (isBangla) "পাবলিক বিশ্ববিদ্যালয়" else "Public Univ",
                                target = SearchSuggestionTarget.OpenPortal(
                                    title = if (isBangla) univ.nameBn else univ.nameEn,
                                    url = univ.website,
                                    itemId = univ.id,
                                    subtitle = univ.location
                                )
                            )
                        )
                    }
                }

            privateInternationalUniversityDirectory?.categories?.flatMap { it.items }
                ?.filter { matchesPrivateInternationalUniversitySearch(it, q, enableTypoTolerance) }
                ?.take(2)
                ?.forEach { univ ->
                    val key = "privu_${univ.id}"
                    val displayTitle = if (isBangla && univ.nameBn.isNotBlank()) univ.nameBn else univ.nameEn
                    if (seenIds.add(key)) {
                        results.add(
                            SearchSuggestion(
                                id = key,
                                title = displayTitle,
                                subtitle = "${if (isBangla) univ.categoryBn else univ.categoryEn} • ${univ.domainDisplay}",
                                badge = if (isBangla) univ.categoryBn else univ.categoryEn,
                                target = SearchSuggestionTarget.OpenPortal(
                                    title = displayTitle,
                                    url = univ.website,
                                    itemId = univ.id,
                                    subtitle = univ.nameEn
                                )
                            )
                        )
                    }
                }

            // 5D. Matching Thanas & Post Offices
            searchGlobalThanas(thanaDirectory, q, limit = 2).forEach { thana ->
                val key = "thana_${thana.id}"
                if (seenIds.add(key) && thana.website.isNotBlank()) {
                    results.add(
                        SearchSuggestion(
                            id = key,
                            title = if (isBangla) thana.nameBn else thana.nameEn,
                            subtitle = if (isBangla) thana.subtitleBn else thana.subtitleEn,
                            badge = if (isBangla) "থানা" else "Thana",
                            target = SearchSuggestionTarget.OpenPortal(
                                title = if (isBangla) thana.nameBn else thana.nameEn,
                                url = thana.website,
                                itemId = thana.id,
                                subtitle = if (isBangla) thana.subtitleBn else thana.subtitleEn
                            )
                        )
                    )
                }
            }

            searchGlobalPostOffices(postOfficeDirectory, q, limit = 2).forEach { po ->
                val key = "po_${po.id}"
                if (seenIds.add(key)) {
                    results.add(
                        SearchSuggestion(
                            id = key,
                            title = "${if (isBangla) po.postOfficeBn else po.postOfficeEn} (${po.postCode})",
                            subtitle = if (isBangla) {
                                "${po.postalThanaBn}, ${po.districtPostalBn}"
                            } else {
                                "${po.postalThanaEn}, ${po.districtPostalEn}"
                            },
                            badge = if (isBangla) "পোস্টকোড" else "Postcode",
                            target = SearchSuggestionTarget.ApplyQuery(po.postCode)
                        )
                    )
                }
            }

            // 5D2. Matching Fire Stations Directory & Stations
            val normFireQ = normalizeBanglaNukta(q)
            if (normFireQ.contains("ফায়ার") || normFireQ.contains("দমকল") || normFireQ.contains("fire") || normFireQ.contains("16163")) {
                val fireCatKey = "cat_fire_stations"
                if (seenIds.add(fireCatKey)) {
                    val totalFs = fireStationDirectory?.totalStations ?: 639
                    results.add(
                        SearchSuggestion(
                            id = fireCatKey,
                            title = if (isBangla) "ফায়ার স্টেশন ডিরেক্টরি ($totalFs)" else "Fire Stations Directory ($totalFs)",
                            subtitle = if (isBangla) "৮ বিভাগ ও ৬৪ জেলার ফায়ার স্টেশন ও ফোন নম্বর" else "All division & district fire stations",
                            badge = if (isBangla) "ফায়ার সার্ভিস" else "Fire Service",
                            target = SearchSuggestionTarget.OpenCategory("fire_station")
                        )
                    )
                }
            }
            searchGlobalFireStations(fireStationDirectory, q, limit = 2).forEach { fs ->
                val key = "fs_${fs.id}"
                if (seenIds.add(key)) {
                    results.add(
                        SearchSuggestion(
                            id = key,
                            title = fs.stationName,
                            subtitle = "${fs.districtBn} • ${fs.phone}",
                            badge = if (isBangla) "ফায়ার স্টেশন" else "Fire Station",
                            target = SearchSuggestionTarget.OpenCategory("fire_station", fs.stationName)
                        )
                    )
                }
            }

            // 5E. Matching Professional Institutes
            professionalInstitutes
                .filter { matchesProfessionalInstituteSearch(it, q, enableTypoTolerance) }
                .take(2)
                .forEach { prof ->
                    val key = "prof_${prof.eiinNo}"
                    if (seenIds.add(key)) {
                        results.add(
                            SearchSuggestion(
                                id = key,
                                title = prof.instituteName,
                                subtitle = "${prof.districtName}, ${prof.divisionName} • EIIN ${prof.eiinNo}",
                                badge = if (isBangla) "পেশাভিত্তিক" else "Professional",
                                target = SearchSuggestionTarget.ApplyQuery(prof.instituteName)
                            )
                        )
                    }
                }

            // 5F. Matching Independent Technical Institutes
            technicalInstitutes
                .filter { matchesTechnicalInstituteSearch(it, q, enableTypoTolerance) }
                .take(2)
                .forEach { tech ->
                    val key = "tech_${tech.eiinNo}"
                    if (seenIds.add(key)) {
                        results.add(
                            SearchSuggestion(
                                id = key,
                                title = tech.instituteName,
                                subtitle = "${tech.districtName}, ${tech.divisionName} • EIIN ${tech.eiinNo}",
                                badge = if (isBangla) "স্বতন্ত্র কারিগরি" else "Technical",
                                target = SearchSuggestionTarget.ApplyQuery(tech.instituteName)
                            )
                        )
                    }
                }

            // 5G. Matching Government Technical Institutes
            govtTechnicalInstitutes
                .filter { matchesGovtTechnicalInstituteSearch(it, q, enableTypoTolerance) }
                .take(2)
                .forEach { gtech ->
                    val key = "govt_tech_${gtech.eiinNo}"
                    if (seenIds.add(key)) {
                        results.add(
                            SearchSuggestion(
                                id = key,
                                title = gtech.instituteName,
                                subtitle = "${gtech.districtName}, ${gtech.divisionName} • EIIN ${gtech.eiinNo}",
                                badge = if (isBangla) "সরকারি কারিগরি" else "Govt Technical",
                                target = SearchSuggestionTarget.ApplyQuery(gtech.instituteName)
                            )
                        )
                    }
                }

            // 5H. Matching College and School-College Institutes
            collegeSchoolInstitutes
                .filter { matchesCollegeSchoolInstituteSearch(it, q, enableTypoTolerance) }
                .take(2)
                .forEach { cs ->
                    val key = "college_school_${cs.eiinNo}"
                    if (seenIds.add(key)) {
                        results.add(
                            SearchSuggestion(
                                id = key,
                                title = cs.instituteName,
                                subtitle = "${cs.districtName}, ${cs.divisionName} • EIIN ${cs.eiinNo}",
                                badge = if (isBangla) "কলেজ ও স্কুল" else "College & School",
                                target = SearchSuggestionTarget.ApplyQuery(cs.instituteName)
                            )
                        )
                    }
                }

            // 5I. Matching Madrasah Institutes
            madrasahInstitutes
                .filter { matchesMadrasahInstituteSearch(it, q, enableTypoTolerance) }
                .take(2)
                .forEach { mad ->
                    val key = "madrasah_${mad.eiinNo}"
                    if (seenIds.add(key)) {
                        results.add(
                            SearchSuggestion(
                                id = key,
                                title = mad.instituteName,
                                subtitle = "${mad.districtName}, ${mad.divisionName} • EIIN ${mad.eiinNo}",
                                badge = if (isBangla) "মাদ্রাসা" else "Madrasah",
                                target = SearchSuggestionTarget.ApplyQuery(mad.instituteName)
                            )
                        )
                    }
                }

            // 5J. Matching School Institutes
            if (schoolInstitutes.isNotEmpty()) {
                val schoolTokens = expandBanglishTokens(normalizeSearchDigits(q))
                if (schoolTokens.isNotEmpty()) {
                    schoolInstitutes
                        .asSequence()
                        .filter { matchesSchoolTokens(it, schoolTokens, enableTypoTolerance) }
                        .take(2)
                        .forEach { sch ->
                            val key = "school_${sch.eiinNo}"
                            if (seenIds.add(key)) {
                                results.add(
                                    SearchSuggestion(
                                        id = key,
                                        title = sch.instituteName,
                                        subtitle = "${sch.districtName}, ${sch.divisionName} • EIIN ${sch.eiinNo}",
                                        badge = if (isBangla) "স্কুল" else "School",
                                        target = SearchSuggestionTarget.ApplyQuery(sch.instituteName)
                                    )
                                )
                            }
                        }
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

        fun buildRelatedAndNearbyServices(
            rawQuery: String,
            websites: List<GovWebsite>,
            districts: List<DistrictPortal>,
            helplines: List<HelplineItem>,
            adminDirectory: BdAdminDirectory?,
            hospitals: List<MedicalHospitalItem> = emptyList(),
            thanaDirectory: ThanaDirectoryData? = null,
            postOfficeDirectory: PostOfficeDirectoryData? = null,
            fireStationDirectory: FireStationDirectoryData? = null,
            schoolInstitutes: List<SchoolInstituteItem> = emptyList(),
            isBangla: Boolean,
            limit: Int = 8
        ): List<RelatedServiceItem> {
            val q = normalizeSearchDigits(rawQuery)
            if (q.isEmpty()) return emptyList()
            val tokenGroups = expandBanglishTokens(q)
            val allVariants = tokenGroups.flatten().toSet()
            val results = mutableListOf<RelatedServiceItem>()
            val seen = mutableSetOf<String>()

            fun addItem(item: RelatedServiceItem) {
                if (results.size < limit && seen.add(item.id)) {
                    results.add(item)
                }
            }

            fun hasAny(vararg needles: String): Boolean =
                needles.any { needle ->
                    q.contains(needle) || allVariants.any { it.contains(needle) || needle.contains(it) }
                }

            val siteById = websites.associateBy { it.id }

            fun addSiteRelated(
                siteId: String,
                badgeBn: String,
                badgeEn: String,
                iconKey: String,
                colorKey: String,
                isNearby: Boolean = false
            ) {
                val site = siteById[siteId] ?: return
                val title = if (isBangla) site.titleBn else site.titleEn
                val sub = if (isBangla) site.descriptionBn.ifBlank { site.domainDisplay } else site.description.ifBlank { site.domainDisplay }
                addItem(
                    RelatedServiceItem(
                        id = "rel_site_${site.id}",
                        title = title,
                        subtitle = sub,
                        badge = if (isBangla) badgeBn else badgeEn,
                        iconKey = iconKey,
                        colorKey = colorKey,
                        isNearbyLocation = isNearby,
                        target = SearchSuggestionTarget.OpenPortal(
                            title = title,
                            url = site.url,
                            itemId = site.id,
                            website = site,
                            subtitle = sub
                        )
                    )
                )
            }

            fun addHelplineRelated(
                number: String,
                fallbackTitleBn: String,
                fallbackTitleEn: String,
                colorKey: String = "red",
                isNearby: Boolean = false
            ) {
                val h = helplines.firstOrNull { it.number == number }
                val numDisplay = if (isBangla) (h?.displayNumberBn ?: number) else number
                val title = "$numDisplay • ${if (isBangla) (h?.titleBn ?: fallbackTitleBn) else (h?.titleEn ?: fallbackTitleEn)}"
                val sub = if (isBangla) (h?.ministryBn ?: "জরুরি হেল্পলাইন") else (h?.ministryEn ?: "National Helpline")
                addItem(
                    RelatedServiceItem(
                        id = "rel_help_$number",
                        title = title,
                        subtitle = sub,
                        badge = if (isBangla) "কল $numDisplay" else "Call $number",
                        iconKey = "phone",
                        colorKey = colorKey,
                        isNearbyLocation = isNearby,
                        target = SearchSuggestionTarget.OpenHelpline(number)
                    )
                )
            }

            // 1. Detect local Division / District / Upazila for "আশপাশের / কাছাকাছি সেবা" (Nearby Services)
            val matchedDistrict = districts.firstOrNull { d ->
                val en = d.nameEn.lowercase()
                val bn = d.nameBn.lowercase()
                allVariants.any { v -> v.length >= 3 && (en.contains(v) || bn.contains(v)) }
            }

            val matchedAdmin = adminDirectory?.let { dir ->
                var foundDiv: BdDivisionAdmin? = null
                var foundDist: BdDistrictAdmin? = null
                var foundUpz: BdUpazilaAdmin? = null
                outer@ for (div in dir.divisions) {
                    for (dist in div.districts) {
                        for (upz in dist.upazilas) {
                            if (allVariants.any { v ->
                                    v.length >= 3 && (upz.nameEn.lowercase() == v || upz.nameBn.lowercase() == v)
                                }
                            ) {
                                foundDiv = div
                                foundDist = dist
                                foundUpz = upz
                                break@outer
                            }
                        }
                        if (allVariants.any { v ->
                                v.length >= 3 && (dist.nameEn.lowercase() == v || dist.nameBn.lowercase() == v)
                            }
                        ) {
                            foundDiv = div
                            foundDist = dist
                            break@outer
                        }
                    }
                    if (allVariants.any { v ->
                            v.length >= 3 && (div.nameEn.lowercase() == v || div.nameBn.lowercase() == v)
                        }
                    ) {
                        foundDiv = div
                        break@outer
                    }
                }
                Triple(foundDiv, foundDist, foundUpz)
            }

            // Also infer location from matching hospital / school if no explicit district token was typed
            val inferredAreaToken = matchedDistrict?.nameEn?.lowercase()
                ?: matchedAdmin?.second?.nameEn?.lowercase()
                ?: matchedAdmin?.first?.nameEn?.lowercase()
                ?: hospitals.firstOrNull { matchesHospitalSearch(it, q, false) }?.division?.lowercase()
                ?: schoolInstitutes.firstOrNull { matchesSchoolTokens(it, tokenGroups, false) }?.districtName?.lowercase()

            if (matchedDistrict != null) {
                val distTitle = if (isBangla) "${matchedDistrict.nameBn} জেলা পোর্টাল" else "${matchedDistrict.nameEn} District Portal"
                addItem(
                    RelatedServiceItem(
                        id = "nearby_dist_${matchedDistrict.id}",
                        title = distTitle,
                        subtitle = if (isBangla) "${matchedDistrict.divisionBn} বিভাগ • স্থানীয় সব সরকারি সেবা" else "${matchedDistrict.divisionEn} Division • Local govt services",
                        badge = if (isBangla) "কাছাকাছি পোর্টাল" else "Nearby Portal",
                        iconKey = "location",
                        colorKey = "teal",
                        isNearbyLocation = true,
                        target = SearchSuggestionTarget.OpenPortal(
                            title = distTitle,
                            url = matchedDistrict.url,
                            itemId = matchedDistrict.id,
                            subtitle = if (isBangla) "${matchedDistrict.divisionBn} বিভাগ" else "${matchedDistrict.divisionEn} Division"
                        )
                    )
                )
            }

            val locFilter = matchedAdmin?.third?.nameEn ?: matchedDistrict?.nameEn ?: matchedAdmin?.second?.nameEn ?: inferredAreaToken
            if (!locFilter.isNullOrBlank()) {
                val nearbyHosp = hospitals.firstOrNull { h ->
                    h.areaEn.contains(locFilter, ignoreCase = true) ||
                        h.division.contains(locFilter, ignoreCase = true) ||
                        h.nameEn.contains(locFilter, ignoreCase = true)
                }
                if (nearbyHosp != null && !q.contains(nearbyHosp.nameEn.lowercase())) {
                    val hTitle = if (isBangla) nearbyHosp.nameBn else nearbyHosp.nameEn
                    addItem(
                        RelatedServiceItem(
                            id = "nearby_hosp_${nearbyHosp.id}",
                            title = hTitle,
                            subtitle = if (isBangla) "${nearbyHosp.areaBn} • নিকটস্থ হাসপাতাল" else "${nearbyHosp.areaEn} • Nearby Hospital",
                            badge = if (isBangla) "কাছাকাছি হাসপাতাল" else "Nearby Hospital",
                            iconKey = "health",
                            colorKey = "pink",
                            isNearbyLocation = true,
                            target = SearchSuggestionTarget.OpenPortal(
                                title = hTitle,
                                url = nearbyHosp.websiteUrl,
                                itemId = nearbyHosp.id,
                                subtitle = if (isBangla) nearbyHosp.areaBn else nearbyHosp.areaEn
                            )
                        )
                    )
                }

                val nearbyThana = searchGlobalThanas(thanaDirectory, locFilter, limit = 1).firstOrNull()
                if (nearbyThana != null) {
                    val tTitle = if (isBangla) nearbyThana.nameBn else nearbyThana.nameEn
                    addItem(
                        RelatedServiceItem(
                            id = "nearby_thana_${nearbyThana.id}",
                            title = tTitle,
                            subtitle = if (isBangla) nearbyThana.subtitleBn else nearbyThana.subtitleEn,
                            badge = if (isBangla) "কাছাকাছি থানা" else "Nearby Thana",
                            iconKey = "police",
                            colorKey = "cyan",
                            isNearbyLocation = true,
                            target = if (nearbyThana.website.isNotBlank()) {
                                SearchSuggestionTarget.OpenPortal(
                                    title = tTitle,
                                    url = nearbyThana.website,
                                    itemId = nearbyThana.id,
                                    subtitle = if (isBangla) nearbyThana.subtitleBn else nearbyThana.subtitleEn
                                )
                            } else {
                                SearchSuggestionTarget.OpenCategory("thana", locFilter)
                            }
                        )
                    )
                }

                val nearbyPost = searchGlobalPostOffices(postOfficeDirectory, locFilter, limit = 1).firstOrNull()
                if (nearbyPost != null) {
                    addItem(
                        RelatedServiceItem(
                            id = "nearby_po_${nearbyPost.id}",
                            title = if (isBangla) "${nearbyPost.postOfficeBn} (${nearbyPost.postCode})" else "${nearbyPost.postOfficeEn} (${nearbyPost.postCode})",
                            subtitle = if (isBangla) "${nearbyPost.postalThanaBn}, ${nearbyPost.districtPostalBn}" else "${nearbyPost.postalThanaEn}, ${nearbyPost.districtPostalEn}",
                            badge = if (isBangla) "কাছাকাছি পোস্ট অফিস" else "Nearby Post",
                            iconKey = "post",
                            colorKey = "orange",
                            isNearbyLocation = true,
                            target = SearchSuggestionTarget.OpenCategory("post_office", locFilter)
                        )
                    )
                }

                val nearbySchoolCount = schoolInstitutes.count {
                    it.districtName.contains(locFilter, ignoreCase = true) ||
                        it.thanaName.contains(locFilter, ignoreCase = true) ||
                        it.divisionName.contains(locFilter, ignoreCase = true)
                }
                if (nearbySchoolCount > 0) {
                    addItem(
                        RelatedServiceItem(
                            id = "nearby_schools_$locFilter",
                            title = if (isBangla) "$locFilter এলাকার স্কুলসমূহ (${nearbySchoolCount}টি)" else "Schools near $locFilter ($nearbySchoolCount)",
                            subtitle = if (isBangla) "স্কুল ডিরেক্টরিতে EIIN ও বিস্তারিত দেখুন" else "View EIIN & institute details in School Directory",
                            badge = if (isBangla) "কাছাকাছি স্কুল" else "Nearby Schools",
                            iconKey = "school",
                            colorKey = "blue",
                            isNearbyLocation = true,
                            target = SearchSuggestionTarget.OpenCategory("school", locFilter)
                        )
                    )
                }

                val nearbyFire = searchGlobalFireStations(fireStationDirectory, locFilter, limit = 1).firstOrNull()
                if (nearbyFire != null) {
                    addItem(
                        RelatedServiceItem(
                            id = "nearby_fire_${nearbyFire.id}",
                            title = nearbyFire.stationName,
                            subtitle = "${nearbyFire.districtBn} • ${nearbyFire.phone}",
                            badge = if (isBangla) "কাছাকাছি ফায়ার স্টেশন" else "Nearby Fire Station",
                            iconKey = "fire",
                            colorKey = "red",
                            isNearbyLocation = true,
                            target = SearchSuggestionTarget.OpenCategory("fire_station", locFilter)
                        )
                    )
                }

                val admDiv = matchedAdmin?.first
                if (admDiv != null) {
                    val admDist = matchedAdmin.second
                    val admUpz = matchedAdmin.third
                    val locName = when {
                        admUpz != null -> if (isBangla) "${admUpz.nameBn} উপজেলা" else "${admUpz.nameEn} Upazila"
                        admDist != null -> if (isBangla) "${admDist.nameBn} জেলা" else "${admDist.nameEn} District"
                        else -> if (isBangla) "${admDiv.nameBn} বিভাগ" else "${admDiv.nameEn} Division"
                    }
                    addItem(
                        RelatedServiceItem(
                            id = "nearby_admin_${admDiv.id}_${admDist?.id.orEmpty()}_${admUpz?.id.orEmpty()}",
                            title = if (isBangla) "$locName প্রশাসন ও ইউনিয়ন" else "$locName Admin & Unions",
                            subtitle = if (isBangla) "জেলা-উপজেলা-ইউনিয়ন তথ্য বাতায়ন" else "Division, district, upazila & union explorer",
                            badge = if (isBangla) "প্রশাসনিক সেবা" else "Admin Hub",
                            iconKey = "location",
                            colorKey = "teal",
                            isNearbyLocation = true,
                            target = SearchSuggestionTarget.OpenAdminLocation(admDiv.id, admDist?.id, admUpz?.id)
                        )
                    )
                }
            }

            // 2. Contextual Related Services ("সম্পর্কিত সেবা")
            if (hasAny("passport", "epassport", "dip", "পাসপোর্ট", "visa", "ভিসা")) {
                addSiteRelated("nid_service", "সম্পর্কিত সেবা", "Related", "badge", "green")
                addSiteRelated("police_clearance", "সম্পর্কিত সেবা", "Related", "police", "cyan")
                addSiteRelated("bdris", "সম্পর্কিত সেবা", "Related", "badge", "amber")
                addSiteRelated("achallan", "ফি পরিশোধ", "Govt Fee", "finance", "indigo")
                addHelplineRelated("16135", "প্রবাসী কল্যাণ হেল্পলাইন", "Expatriate Welfare")
            }

            if (hasAny("nid", "nidw", "voter", "এনআইডি", "ভোটার", "পরিচয়পত্র")) {
                addSiteRelated("epassport", "সম্পর্কিত সেবা", "Related", "portal", "blue")
                addSiteRelated("bdris", "সম্পর্কিত সেবা", "Related", "badge", "amber")
                addSiteRelated("land_portal", "সম্পর্কিত সেবা", "Related", "location", "teal")
                addHelplineRelated("105", "এনআইডি হেল্পলাইন", "NID Helpdesk", colorKey = "blue")
            }

            if (hasAny("birth", "bdris", "জন্ম", "মৃত্যু", "নিবন্ধন")) {
                addSiteRelated("nid_service", "সম্পর্কিত সেবা", "Related", "badge", "green")
                addSiteRelated("epassport", "সম্পর্কিত সেবা", "Related", "portal", "blue")
                addItem(
                    RelatedServiceItem(
                        id = "rel_cat_school_bdris",
                        title = if (isBangla) "স্কুল ডিরেক্টরি" else "School Directory",
                        subtitle = if (isBangla) "ভর্তি ও EIIN তথ্য খুঁজুন" else "Find school EIIN & info",
                        badge = if (isBangla) "সম্পর্কিত" else "Related",
                        iconKey = "school",
                        colorKey = "indigo",
                        target = SearchSuggestionTarget.OpenCategory("school")
                    )
                )
            }

            if (hasAny("land", "eporcha", "khatian", "ldtax", "khajna", "namjari", "mutation", "ভূমি", "জমি", "খতিয়ান", "পর্চা", "নামজারি", "খাজনা")) {
                addSiteRelated("eporcha", "সম্পর্কিত সেবা", "Related", "location", "amber")
                addSiteRelated("ldtax", "সম্পর্কিত সেবা", "Related", "finance", "green")
                addSiteRelated("land_portal", "সম্পর্কিত সেবা", "Related", "location", "teal")
                addHelplineRelated("16122", "ভূমি সেবা হেল্পলাইন", "Land Helpline", colorKey = "teal")
            }

            if (hasAny("health", "hospital", "medical", "doctor", "vaccine", "surokkha", "dghs", "স্বাস্থ্য", "হাসপাতাল", "মেডিকেল", "ডাক্তার", "টিকা", "সুরক্ষা")) {
                addHelplineRelated("16263", "স্বাস্থ্য বাতায়ন", "Health Hotline", colorKey = "pink")
                addItem(
                    RelatedServiceItem(
                        id = "rel_cat_hospitals",
                        title = if (isBangla) "সব সরকারি হাসপাতাল ও মেডিকেল" else "All Govt Hospitals & Medical",
                        subtitle = if (isBangla) "বিভাগ ও এলাকা অনুযায়ী হাসপাতাল খুঁজুন" else "Browse hospitals by division & area",
                        badge = if (isBangla) "নিকটস্থ ও তালিকা" else "Directory",
                        iconKey = "health",
                        colorKey = "pink",
                        isNearbyLocation = true,
                        target = SearchSuggestionTarget.OpenCategory("hospitals")
                    )
                )
                addSiteRelated("surokkha", "সম্পর্কিত সেবা", "Related", "health", "green")
                addHelplineRelated("999", "জাতীয় জরুরি সেবা", "National Emergency")
            }

            if (hasAny("school", "college", "university", "madrasah", "technical", "polytechnic", "result", "board", "education", "স্কুল", "বিদ্যালয়", "কলেজ", "বিশ্ববিদ্যালয়", "মাদ্রাসা", "কারিগরি", "পলিটেকনিক", "রেজাল্ট", "ফলাফল", "শিক্ষা")) {
                addSiteRelated("edu_board_results", "সম্পর্কিত সেবা", "Related", "school", "amber")
                addSiteRelated("eboard_web_result", "সম্পর্কিত সেবা", "Related", "school", "blue")
                addItem(
                    RelatedServiceItem(
                        id = "rel_cat_school_dir",
                        title = if (isBangla) "স্কুল ডিরেক্টরি" else "School Directory",
                        subtitle = if (isBangla) "বিভাগ, জেলা ও থানা অনুযায়ী স্কুল" else "Filter schools by division & thana",
                        badge = if (isBangla) "নিকটস্থ স্কুল" else "Directory",
                        iconKey = "school",
                        colorKey = "teal",
                        isNearbyLocation = true,
                        target = SearchSuggestionTarget.OpenCategory("school")
                    )
                )
                addItem(
                    RelatedServiceItem(
                        id = "rel_cat_college_school",
                        title = if (isBangla) "কলেজ ও স্কুল-কলেজ" else "Colleges & School-Colleges",
                        subtitle = if (isBangla) "EIIN ও বিস্তারিত প্রতিষ্ঠান তালিকা" else "Browse colleges with EIIN",
                        badge = if (isBangla) "সম্পর্কিত" else "Related",
                        iconKey = "school",
                        colorKey = "indigo",
                        target = SearchSuggestionTarget.OpenCategory("college_school")
                    )
                )
                addItem(
                    RelatedServiceItem(
                        id = "rel_cat_pub_univ",
                        title = if (isBangla) "পাবলিক বিশ্ববিদ্যালয়সমূহ" else "Public Universities",
                        subtitle = if (isBangla) "ভর্তি ও অফিসিয়াল ওয়েবসাইট" else "Public university portals",
                        badge = if (isBangla) "সম্পর্কিত" else "Related",
                        iconKey = "school",
                        colorKey = "green",
                        target = SearchSuggestionTarget.OpenCategory("public_univ")
                    )
                )
            }

            if (hasAny("bank", "bkash", "nagad", "rocket", "upay", "tax", "tin", "etin", "challan", "achallan", "ব্যাংক", "বিকাশ", "নগদ", "রকেট", "উপায়", "ট্যাক্স", "আয়কর", "চালান", "টিআইএন")) {
                addItem(
                    RelatedServiceItem(
                        id = "rel_cat_mfs",
                        title = if (isBangla) "সব MFS সেবা (বিকাশ, নগদ, রকেট)" else "All MFS Providers",
                        subtitle = if (isBangla) "USSD কোড, চার্জ ও হেল্পলাইন" else "USSD codes, charges & support",
                        badge = if (isBangla) "সম্পর্কিত" else "Related",
                        iconKey = "finance",
                        colorKey = "pink",
                        target = SearchSuggestionTarget.OpenCategory("mfs")
                    )
                )
                addItem(
                    RelatedServiceItem(
                        id = "rel_cat_banks",
                        title = if (isBangla) "সকল সরকারি ব্যাংক" else "All Govt Banks",
                        subtitle = if (isBangla) "SWIFT কোড ও পোর্টাল" else "SWIFT codes & portals",
                        badge = if (isBangla) "সম্পর্কিত" else "Related",
                        iconKey = "finance",
                        colorKey = "blue",
                        target = SearchSuggestionTarget.OpenCategory("govt_banks")
                    )
                )
                addSiteRelated("achallan", "সরকারি ফি", "Govt Fee", "finance", "indigo")
                addSiteRelated("etin", "সম্পর্কিত সেবা", "Related", "finance", "amber")
            }

            if (hasAny("police", "thana", "gd", "pcc", "rab", "fire", "emergency", "999", "পুলিশ", "থানা", "ফায়ার", "দমকল", "জরুরি", "৯৯৯")) {
                addHelplineRelated("999", "জাতীয় জরুরি সেবা", "National Emergency")
                addItem(
                    RelatedServiceItem(
                        id = "rel_cat_thana",
                        title = if (isBangla) "সব থানা ও পুলিশ ডিরেক্টরি" else "All Police Stations & Thanas",
                        subtitle = if (isBangla) "মেট্রোপলিটন ও জেলা পুলিশ ওয়েবসাইট" else "Metro & district police stations",
                        badge = if (isBangla) "কাছাকাছি থানা" else "Nearby Thanas",
                        iconKey = "police",
                        colorKey = "cyan",
                        isNearbyLocation = true,
                        target = SearchSuggestionTarget.OpenCategory("thana")
                    )
                )
                addSiteRelated("police_clearance", "সম্পর্কিত সেবা", "Related", "police", "blue")
                addItem(
                    RelatedServiceItem(
                        id = "rel_cat_fire_stations",
                        title = if (isBangla) "ফায়ার স্টেশন ও ফায়ার সার্ভিস" else "Fire Stations & Fire Service",
                        subtitle = if (isBangla) "বিভাগ ও জেলাভিত্তিক স্টেশন ও ফোন নম্বর" else "Division & district fire station numbers",
                        badge = if (isBangla) "জরুরি সেবা" else "Fire Service",
                        iconKey = "fire",
                        colorKey = "red",
                        isNearbyLocation = true,
                        target = SearchSuggestionTarget.OpenCategory("fire_station")
                    )
                )
                addHelplineRelated("102", "ফায়ার সার্ভিস ও সিভিল ডিফেন্স", "Fire Service")
                addHelplineRelated("16163", "ফায়ার সার্ভিস হটলাইন", "Fire Service Hotline")
                addHelplineRelated("109", "নারী ও শিশু নির্যাতন প্রতিরোধ", "Women & Child Safety")
            }

            if (hasAny("brta", "driving", "license", "railway", "train", "ticket", "vehicle", "বিআরটিএ", "ড্রাইভিং", "লাইসেন্স", "রেল", "ট্রেন", "টিকিট", "গাড়ি")) {
                addSiteRelated("brta", "সম্পর্কিত সেবা", "Related", "transport", "cyan")
                addSiteRelated("eticket_railway", "সম্পর্কিত সেবা", "Related", "transport", "green")
                addSiteRelated("achallan", "ফি পরিশোধ", "Govt Fee", "finance", "indigo")
                addHelplineRelated("16107", "বিআরটিএ ও সড়ক সহায়তা", "BRTA Support", colorKey = "blue")
            }

            if (hasAny("sim", "mobile", "grameenphone", "robi", "banglalink", "airtel", "teletalk", "সিম", "মোবাইল", "গ্রামীণফোন", "রবি", "বাংলালিংক", "টেলিটক")) {
                addItem(
                    RelatedServiceItem(
                        id = "rel_cat_telecom",
                        title = if (isBangla) "সব মোবাইল অপারেটর ও USSD কোড" else "All Mobile Operators & USSD",
                        subtitle = if (isBangla) "কাস্টমার কেয়ার, ব্যালেন্স ও সিম সেবা" else "Customer care & USSD codes",
                        badge = if (isBangla) "সম্পর্কিত" else "Related",
                        iconKey = "phone",
                        colorKey = "teal",
                        target = SearchSuggestionTarget.OpenCategory("telecom")
                    )
                )
                addHelplineRelated("100", "বিটিআরসি অভিযোগ কেন্দ্র", "BTRC Helpdesk", colorKey = "blue")
                addSiteRelated("nid_service", "সিম নিবন্ধন যাচাই", "SIM & NID", "badge", "green")
            }

            if (hasAny("post", "postal", "postcode", "ডাক", "পোস্ট", "পোস্টকোড")) {
                addItem(
                    RelatedServiceItem(
                        id = "rel_cat_post",
                        title = if (isBangla) "সারা দেশের পোস্ট অফিস ও কোড" else "Post Office & Postcode Directory",
                        subtitle = if (isBangla) "জেলা ও থানা অনুযায়ী পোস্টকোড" else "Search postcodes across Bangladesh",
                        badge = if (isBangla) "কাছাকাছি পোস্ট" else "Nearby Post",
                        iconKey = "post",
                        colorKey = "orange",
                        isNearbyLocation = true,
                        target = SearchSuggestionTarget.OpenCategory("post_office")
                    )
                )
            }

            // 2B. Contextual bridge into "নাগরিক সেবা" for daily citizen queries
            if (hasAny(
                    "nagorik", "citizen", "nid", "passport", "birth", "prottoyon", "sonod",
                    "tax", "tin", "land", "porcha", "pcc", "clearance", "bill", "ekpay", "courier",
                    "নাগরিক", "সনদ", "প্রত্যয়ন", "পাসপোর্ট", "এনআইডি", "জন্ম", "ট্যাক্স", "ভূমি", "ক্লিয়ারেন্স", "কুরিয়ার", "বিল"
                )
            ) {
                addItem(
                    RelatedServiceItem(
                        id = "rel_cat_nagorik_seba",
                        title = if (isBangla) "নাগরিক সেবা (সরকারি ও বেসরকারি)" else "Nagorik Seba (Daily Services)",
                        subtitle = if (isBangla) {
                            "NID, জন্ম নিবন্ধন, পাসপোর্ট, সনদ, ট্যাক্স, ভূমি, ক্লিয়ারেন্স ও দৈনন্দিন বিল"
                        } else {
                            "NID, Birth Cert, Passport, Tax, Land, Clearance & daily bills"
                        },
                        badge = if (isBangla) "নাগরিক সেবা" else "Citizen Hub",
                        iconKey = "badge",
                        colorKey = "green",
                        target = SearchSuggestionTarget.OpenCategory("nagorik_seba")
                    )
                )
            }

            // 3. Universal helpful bridge if results are sparse
            if (results.size < 3) {
                addSiteRelated("mygov", "সমন্বিত সেবা", "All-in-One", "portal", "green")
                addHelplineRelated("333", "জাতীয় তথ্য সেবা", "National Info Desk", colorKey = "teal")
                addItem(
                    RelatedServiceItem(
                        id = "rel_cat_all_bangladesh",
                        title = if (isBangla) "বিভাগ, জেলা ও উপজেলা ডিরেক্টরি" else "Bangladesh Admin Explorer",
                        subtitle = if (isBangla) "আপনার এলাকার কাছাকাছি সরকারি বাতায়ন" else "Find nearby division, district & upazila portals",
                        badge = if (isBangla) "কাছাকাছি সেবা" else "Nearby",
                        iconKey = "location",
                        colorKey = "teal",
                        isNearbyLocation = true,
                        target = SearchSuggestionTarget.OpenCategory("bangladesh")
                    )
                )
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
            val cleaned = normalizeBanglaNukta(normalizeSearchDigits(rawQuery))
                .replace(Regex("[।,;|/]+"), " ")
                .trim()
            if (cleaned.isEmpty()) return emptyList()
            val words = cleaned.split(Regex("\\s+")).filter { it.isNotBlank() }
            return words.map { word ->
                val variants = mutableSetOf(word)
                banglishSynonyms[word]?.let { variants.addAll(it) }
                banglishSynonyms.forEach { (key, syns) ->
                    if (word.length >= 2 && key.startsWith(word)) {
                        variants.addAll(syns)
                    } else if (word.length >= 4 && syns.any { it == word }) {
                        variants.add(key)
                        variants.addAll(syns)
                    }
                }
                variants.toList()
            }
        }

        private val banglishSynonyms = mapOf(
            // Bangla prefixes & full words -> English & Bangla synonyms
            "পাস" to listOf("পাসপোর্ট", "passport", "epassport", "dip"),
            "পাসপোর্ট" to listOf("passport", "epassport", "dip", "immigration", "পাসপোর্ট"),
            "এনআই" to listOf("এনআইডি", "nid", "nidw"),
            "এনআইডি" to listOf("nid", "nidw", "national", "voter", "smart", "পরিচয়পত্র"),
            "ভোটার" to listOf("voter", "nid", "nidw", "election", "ভোটার"),
            "পরিচয়পত্র" to listOf("nid", "nidw", "national", "smart"),
            "জন্" to listOf("জন্ম", "birth", "bdris"),
            "জন্ম" to listOf("birth", "bdris", "registration", "জন্ম"),
            "মৃত্যু" to listOf("death", "bdris", "registration", "মৃত্যু"),
            "নিবন্ধন" to listOf("registration", "bdris", "birth", "নিবন্ধন"),
            "পুল" to listOf("পুলিশ", "police", "pcc", "gd"),
            "পুলিশ" to listOf("police", "pcc", "clearance", "gd", "thana", "rab", "পুলিশ"),
            "থানা" to listOf("thana", "police", "station", "মেট্রো", "থানা"),
            "র‍্যাব" to listOf("rab", "rapid", "police", "র‍্যাব"),
            "ফায়ার" to listOf("fire", "fscd", "102", "16163", "দমকল", "ফায়ার"),
            "ফায়ার" to listOf("fire", "fscd", "102", "16163", "দমকল", "ফায়ার"),
            "fire" to listOf("fire", "fscd", "102", "16163", "দমকল", "ফায়ার"),
            "স্টেশন" to listOf("station", "স্টেশন"),
            "station" to listOf("station", "স্টেশন", "থানা"),
            "দমকল" to listOf("fire", "fscd", "102", "16163", "ফায়ার"),
            "জরুরি" to listOf("emergency", "999", "urgent", "জরুরি"),
            "চাক" to listOf("চাকরি", "job", "alljobs", "bpsc"),
            "চাকরি" to listOf("job", "alljobs", "bpsc", "bcs", "recruitment", "চাকরি"),
            "বিসিএস" to listOf("bcs", "bpsc", "বিসিএস"),
            "ব্যাং" to listOf("ব্যাংক", "bank"),
            "ব্যাংক" to listOf("bank", "bb", "sonali", "rupali", "agrani", "janata", "krishi", "ব্যাংক"),
            "সোনালী" to listOf("sonali", "bank", "সোনালী"),
            "রূপালী" to listOf("rupali", "bank", "রূপালী"),
            "অগ্রণী" to listOf("agrani", "bank", "অগ্রণী"),
            "জনতা" to listOf("janata", "bank", "জনতা"),
            "বিকাশ" to listOf("bkash", "mfs", "16247", "বিকাশ"),
            "নগদ" to listOf("nagad", "mfs", "16167", "নগদ"),
            "রকেট" to listOf("rocket", "dbbl", "mfs", "16216", "রকেট"),
            "উপায়" to listOf("upay", "mfs", "16268", "উপায়"),
            "উপায়" to listOf("upay", "mfs", "16268", "উপায়"),
            "মোবাইল" to listOf("mobile", "telecom", "sim", "mfs", "মোবাইল"),
            "সিম" to listOf("sim", "telecom", "mobile", "grameenphone", "robi", "banglalink", "teletalk"),
            "গ্রামীণফোন" to listOf("grameenphone", "gp", "গ্রামীণফোন"),
            "রবি" to listOf("robi", "airtel", "রবি"),
            "বাংলালিংক" to listOf("banglalink", "bl", "বাংলালিংক"),
            "টেলিটক" to listOf("teletalk", "alljobs", "টেলিটক"),
            "স্বা" to listOf("স্বাস্থ্য", "health", "dghs"),
            "স্বাস্থ্য" to listOf("health", "dghs", "mohfw", "hospital", "medical", "16263", "স্বাস্থ্য"),
            "হাসপাতাল" to listOf("hospital", "medical", "clinic", "health", "হাসপাতাল"),
            "মেডিকেল" to listOf("medical", "hospital", "college", "মেডিকেল"),
            "ডাক্তার" to listOf("doctor", "health", "hospital", "16263", "ডাক্তার"),
            "টিকা" to listOf("vaccine", "surokkha", "টিকা"),
            "সুরক্ষা" to listOf("surokkha", "vaccine", "সুরক্ষা"),
            "ঔষধ" to listOf("medicine", "drug", "dgda", "pharmacy", "ঔষধ"),
            "শিক্" to listOf("শিক্ষা", "education"),
            "শিক্ষা" to listOf("education", "moedu", "dshe", "dpe", "banbeis", "board", "শিক্ষা"),
            "স্কুল" to listOf("school", "high school", "secondary", "primary", "junior", "বিদ্যালয়", "স্কুল"),
            "বিদ্যালয়" to listOf("school", "high school", "secondary", "primary", "বিদ্যালয়"),
            "বিদ্যালয়" to listOf("school", "high school", "secondary", "primary", "বিদ্যালয়"),
            "উচ্চ" to listOf("high", "secondary", "higher", "উচ্চ"),
            "প্রাথমিক" to listOf("primary", "dpe", "প্রাথমিক"),
            "কলেজ" to listOf("college", "higher secondary", "degree", "কলেজ"),
            "বিশ্ববিদ্যালয়" to listOf("university", "varsity", "ugc", "বিশ্ববিদ্যালয়"),
            "বিশ্ববিদ্যালয়" to listOf("university", "varsity", "ugc", "বিশ্ববিদ্যালয়"),
            "মাদ্রাসা" to listOf("madrasah", "madrasa", "dakhil", "alim", "fazil", "kamil", "মাদ্রাসা"),
            "কারিগরি" to listOf("technical", "polytechnic", "vocational", "bteb", "কারিগরি"),
            "পলিটেকনিক" to listOf("polytechnic", "technical", "diploma", "পলিটেকনিক"),
            "পেশাভিত্তিক" to listOf("professional", "medical", "nursing", "law", "পেশাভিত্তিক"),
            "নার্সিং" to listOf("nursing", "medical", "নার্সিং"),
            "বালিকা" to listOf("girls", "female", "women", "বালিকা"),
            "বালক" to listOf("boys", "male", "বালক"),
            "সহশিক্ষা" to listOf("co-education", "co-ed", "both"),
            "সরকারি" to listOf("government", "govt", "public", "national", "সরকারি"),
            "বেসরকারি" to listOf("non-government", "private", "বেসরকারি"),
            "এমপিও" to listOf("mpo", "yes", "এমপিও"),
            "রেজাল্ট" to listOf("result", "educationboardresults", "eboardresults", "ফলাফল"),
            "ফলাফল" to listOf("result", "educationboardresults", "eboardresults", "রেজাল্ট"),
            "বোর্ড" to listOf("board", "education", "বোর্ড"),
            "বাং" to listOf("বাংলাদেশ", "bangladesh"),
            "ভূ" to listOf("ভূমি", "land"),
            "ভূমি" to listOf("land", "eporcha", "khatian", "ldtax", "mutation", "ভূমি"),
            "জমি" to listOf("land", "khatian", "eporcha", "ldtax", "mutation", "জমি"),
            "পর্চা" to listOf("eporcha", "porcha", "khatian", "land", "পর্চা"),
            "খতিয়ান" to listOf("khatian", "eporcha", "land", "খতিয়ান"),
            "খাজনা" to listOf("ldtax", "khajna", "land", "খাজনা"),
            "নামজারি" to listOf("mutation", "namjari", "land", "নামজারি"),
            "আয়কর" to listOf("tax", "incometax", "nbr", "etin", "ereturn", "আয়কর"),
            "ট্যাক্স" to listOf("tax", "nbr", "etin", "ereturn", "vat", "ট্যাক্স"),
            "চালান" to listOf("achallan", "challan", "fee", "চালান"),
            "রেল" to listOf("railway", "train", "eticket", "রেল"),
            "ট্রেন" to listOf("train", "railway", "eticket", "ট্রেন"),
            "বিআরটিএ" to listOf("brta", "bsp", "driving", "license", "vehicle", "বিআরটিএ"),
            "ড্রাইভিং" to listOf("driving", "license", "brta", "ড্রাইভিং"),
            "লাইসেন্স" to listOf("license", "brta", "driving", "লাইসেন্স"),
            "গাড়ি" to listOf("vehicle", "car", "brta", "গাড়ি"),
            "বিমান" to listOf("biman", "airlines", "aviation", "flight", "বিমান"),
            "বিদ্যুৎ" to listOf("electricity", "power", "bpdb", "reb", "desco", "dpdc", "nesco", "wzpdcl", "বিদ্যুৎ"),
            "গ্যাস" to listOf("gas", "titas", "petrobangla", "bakhrabad", "গ্যাস"),
            "পানি" to listOf("water", "wasa", "dwasa", "পানি"),
            "ডাক" to listOf("post", "postal", "postcode", "bangladeshpost", "ডাক"),
            "পোস্ট" to listOf("post", "postal", "postcode", "পোস্ট"),
            "পোস্টকোড" to listOf("postcode", "postal", "post", "পোস্টকোড"),
            "কৃষি" to listOf("agriculture", "dae", "barc", "krishi", "কৃষি"),
            "আবহাওয়া" to listOf("weather", "bmd", "meteorological", "আবহাওয়া"),
            "আদালত" to listOf("court", "supreme", "law", "justice", "আদালত"),
            "দুদক" to listOf("acc", "106", "anti-corruption", "দুদক"),
            "মন্ত্রণালয়" to listOf("ministry", "মন্ত্রণালয়"),
            "অধিদপ্তর" to listOf("directorate", "department", "অধিদপ্তর"),
            "বিভাগ" to listOf("division", "বিভাগ"),
            "জেলা" to listOf("district", "zila", "jela", "জেলা"),
            "উপজেলা" to listOf("upazila", "thana", "উপজেলা"),
            "পেনশন" to listOf("pension", "upension", "16131", "পেনশন"),
            "প্রবাসী" to listOf("bmet", "probashi", "expatriate", "16135", "প্রবাসী"),

            // 8 Divisions & 64 Districts (Bangla <-> English)
            "ঢাকা" to listOf("dhaka", "daka", "ঢাকা"),
            "dhaka" to listOf("dhaka", "ঢাকা"),
            "চট্টগ্রাম" to listOf("chattogram", "chittagong", "ctg", "চট্টগ্রাম"),
            "chittagong" to listOf("chattogram", "chittagong", "চট্টগ্রাম"),
            "chattogram" to listOf("chittagong", "chattogram", "চট্টগ্রাম"),
            "রাজশাহী" to listOf("rajshahi", "রাজশাহী"),
            "rajshahi" to listOf("rajshahi", "রাজশাহী"),
            "খুলনা" to listOf("khulna", "খুলনা"),
            "khulna" to listOf("khulna", "খুলনা"),
            "বরিশাল" to listOf("barishal", "barisal", "বরিশাল"),
            "barisal" to listOf("barishal", "barisal", "বরিশাল"),
            "barishal" to listOf("barisal", "barishal", "বরিশাল"),
            "সিলেট" to listOf("sylhet", "সিলেট"),
            "sylhet" to listOf("sylhet", "সিলেট"),
            "রংপুর" to listOf("rangpur", "রংপুর"),
            "rangpur" to listOf("rangpur", "রংপুর"),
            "ময়মনসিংহ" to listOf("mymensingh", "ময়মনসিংহ"),
            "ময়মনসিংহ" to listOf("mymensingh", "ময়মনসিংহ"),
            "mymensingh" to listOf("mymensingh", "ময়মনসিংহ"),
            "কুমিল্লা" to listOf("cumilla", "comilla", "কুমিল্লা"),
            "comilla" to listOf("cumilla", "comilla", "কুমিল্লা"),
            "cumilla" to listOf("comilla", "cumilla", "কুমিল্লা"),
            "বগুড়া" to listOf("bogura", "bogra", "বগুড়া"),
            "bogra" to listOf("bogura", "bogra", "বগুড়া"),
            "bogura" to listOf("bogra", "bogura", "বগুড়া"),
            "যশোর" to listOf("jashore", "jessore", "যশোর"),
            "jessore" to listOf("jashore", "jessore", "যশোর"),
            "jashore" to listOf("jessore", "jashore", "যশোর"),
            "গাজীপুর" to listOf("gazipur", "গাজীপুর"),
            "gazipur" to listOf("gazipur", "গাজীপুর"),
            "নারায়ণগঞ্জ" to listOf("narayanganj", "নারায়ণগঞ্জ"),
            "নারায়ণগঞ্জ" to listOf("narayanganj", "নারায়ণগঞ্জ"),
            "narayanganj" to listOf("narayanganj", "নারায়ণগঞ্জ"),
            "টাঙ্গাইল" to listOf("tangail", "টাঙ্গাইল"),
            "tangail" to listOf("tangail", "টাঙ্গাইল"),
            "ফরিদপুর" to listOf("faridpur", "ফরিদপুর"),
            "faridpur" to listOf("faridpur", "ফরিদপুর"),
            "মাদারীপুর" to listOf("madaripur", "মাদারীপুর"),
            "শরীয়তপুর" to listOf("shariatpur", "শরীয়তপুর"),
            "গোপালগঞ্জ" to listOf("gopalganj", "গোপালগঞ্জ"),
            "রাজবাড়ী" to listOf("rajbari", "রাজবাড়ী"),
            "মুন্সীগঞ্জ" to listOf("munshiganj", "মুন্সীগঞ্জ"),
            "মানিকগঞ্জ" to listOf("manikganj", "মানিকগঞ্জ"),
            "নরসিংদী" to listOf("narsingdi", "নরসিংদী"),
            "কিশোরগঞ্জ" to listOf("kishoreganj", "কিশোরগঞ্জ"),
            "জামালপুর" to listOf("jamalpur", "জামালপুর"),
            "শেরপুর" to listOf("sherpur", "শেরপুর"),
            "নেত্রকোণা" to listOf("netrokona", "নেত্রকোণা"),
            "নেত্রকোনা" to listOf("netrokona", "নেত্রকোণা"),
            "ব্রাহ্মণবাড়িয়া" to listOf("brahmanbaria", "ব্রাহ্মণবাড়িয়া"),
            "চাঁদপুর" to listOf("chandpur", "চাঁদপুর"),
            "লক্ষ্মীপুর" to listOf("lakshmipur", "লক্ষ্মীপুর"),
            "নোয়াখালী" to listOf("noakhali", "নোয়াখালী"),
            "ফেনী" to listOf("feni", "ফেনী"),
            "কক্সবাজার" to listOf("cox", "cox's bazar", "coxs bazar", "কক্সবাজার"),
            "রাঙ্গামাটি" to listOf("rangamati", "রাঙ্গামাটি"),
            "খাগড়াছড়ি" to listOf("khagrachhari", "khagrachari", "খাগড়াছড়ি"),
            "বান্দরবান" to listOf("bandarban", "বান্দরবান"),
            "পাবনা" to listOf("pabna", "পাবনা"),
            "সিরাজগঞ্জ" to listOf("sirajganj", "সিরাজগঞ্জ"),
            "নাটোর" to listOf("natore", "নাটোর"),
            "নওগাঁ" to listOf("naogaon", "নওগাঁ"),
            "চাঁপাইনবাবগঞ্জ" to listOf("chapainawabganj", "chapai", "চাঁপাইনবাবগঞ্জ"),
            "জয়পুরহাট" to listOf("joypurhat", "জয়পুরহাট"),
            "দিনাজপুর" to listOf("dinajpur", "দিনাজপুর"),
            "ঠাকুরগাঁও" to listOf("thakurgaon", "ঠাকুরগাঁও"),
            "পঞ্চগড়" to listOf("panchagarh", "পঞ্চগড়"),
            "নীলফামারী" to listOf("nilphamari", "নীলফামারী"),
            "লালমনিরহাট" to listOf("lalmonirhat", "লালমনিরহাট"),
            "কুড়িগ্রাম" to listOf("kurigram", "কুড়িগ্রাম"),
            "গাইবান্ধা" to listOf("gaibandha", "গাইবান্ধা"),
            "সাতক্ষীরা" to listOf("satkhira", "সাতক্ষীরা"),
            "বাগেরহাট" to listOf("bagerhat", "বাগেরহাট"),
            "নড়াইল" to listOf("narail", "নড়াইল"),
            "মাগুরা" to listOf("magura", "মাগুরা"),
            "ঝিনাইদহ" to listOf("jhenaidah", "ঝিনাইদহ"),
            "কুষ্টিয়া" to listOf("kushtia", "কুষ্টিয়া"),
            "চুয়াডাঙ্গা" to listOf("chuadanga", "চুয়াডাঙ্গা"),
            "মেহেরপুর" to listOf("meherpur", "মেহেরপুর"),
            "ভোলা" to listOf("bhola", "ভোলা"),
            "পটুয়াখালী" to listOf("patuakhali", "পটুয়াখালী"),
            "বরগুনা" to listOf("barguna", "বরগুনা"),
            "পিরোজপুর" to listOf("pirojpur", "পিরোজপুর"),
            "ঝালকাঠি" to listOf("jhalokati", "jhalokathi", "ঝালকাঠি"),
            "হবিগঞ্জ" to listOf("habiganj", "হবিগঞ্জ"),
            "মৌলভীবাজার" to listOf("moulvibazar", "মৌলভীবাজার"),
            "সুনামগঞ্জ" to listOf("sunamganj", "সুনামগঞ্জ"),

            // Popular Dhaka / Metro Thana & Area names & Banglish service keys
            "মিরপুর" to listOf("mirpur", "মিরপুর"),
            "ধানমন্ডি" to listOf("dhanmondi", "ধানমন্ডি"),
            "উত্তরা" to listOf("uttara", "উত্তরা"),
            "গুলশান" to listOf("gulshan", "গুলশান"),
            "মোহাম্মদপুর" to listOf("mohammadpur", "মোহাম্মদপুর"),
            "বনানী" to listOf("banani", "বনানী"),
            "মতিঝিল" to listOf("motijheel", "মতিঝিল"),
            "সাভার" to listOf("savar", "সাভার"),
            "আমতলী" to listOf("amtali", "আমতলী"),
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
            "license" to listOf("brta", "driving", "লাইসেন্স"),
            "rail" to listOf("railway", "train", "রেলওয়ে"),
            "train" to listOf("railway", "eticket", "ট্রেন"),
            "chakri" to listOf("job", "bpsc", "alljobs", "চাকরি"),
            "bcs" to listOf("bpsc", "bcs", "বিসিএস"),
            "voter" to listOf("nid", "nidw", "ভোটার"),
            "smart" to listOf("nid", "smart", "land"),
            "result" to listOf("result", "educationboardresults", "eboardresults", "ফলাফল", "রেজাল্ট"),
            "rezult" to listOf("result", "ফলাফল"),
            "shikkha" to listOf("education", "moedu", "dshe", "শিক্ষা"),
            "school" to listOf("school", "স্কুল", "বিদ্যালয়", "high school"),
            "iskul" to listOf("school", "স্কুল"),
            "college" to listOf("college", "কলেজ"),
            "kolej" to listOf("college", "কলেজ"),
            "madrasa" to listOf("madrasah", "madrasa", "মাদ্রাসা"),
            "madrasah" to listOf("madrasah", "মাদ্রাসা"),
            "varsity" to listOf("university", "বিশ্ববিদ্যালয়"),
            "university" to listOf("university", "বিশ্ববিদ্যালয়"),
            "karigori" to listOf("technical", "polytechnic", "কারিগরি"),
            "technical" to listOf("technical", "কারিগরি"),
            "tax" to listOf("tax", "nbr", "etin", "ereturn", "ট্যাক্স", "আয়কর"),
            "kor" to listOf("tax", "nbr", "আয়কর", "কর"),
            "tin" to listOf("etin", "incometax", "টিআইএন"),
            "challan" to listOf("achallan", "challan", "চালান"),
            "chalan" to listOf("achallan", "challan", "চালান"),
            "bank" to listOf("bank", "bb", "ব্যাংক"),
            "bkash" to listOf("bkash", "বিকাশ", "mfs"),
            "nagad" to listOf("nagad", "নগদ", "mfs"),
            "rocket" to listOf("rocket", "রকেট", "mfs"),
            "upay" to listOf("upay", "উপায়", "mfs"),
            "biman" to listOf("biman", "airlines", "বিমান"),
            "sena" to listOf("army", "defense", "সেনাবাহিনী"),
            "police" to listOf("police", "rab", "পুলিশ", "থানা"),
            "thana" to listOf("thana", "police", "থানা"),
            "court" to listOf("court", "law", "সুপ্রিম কোর্ট", "আদালত"),
            "zila" to listOf("district", "জেলা"),
            "jela" to listOf("district", "জেলা"),
            "bivag" to listOf("division", "বিভাগ"),
            "vibhag" to listOf("division", "বিভাগ"),
            "passport" to listOf("passport", "epassport", "পাসপোর্ট"),
            "pasport" to listOf("passport", "epassport", "পাসপোর্ট"),
            "nid" to listOf("nid", "nidw", "এনআইডি", "ভোটার"),
            "birth" to listOf("birth", "bdris", "জন্ম"),
            "নাগরিক" to listOf("citizen", "nagorik", "prottoyon", "নাগরিক"),
            "nagorik" to listOf("citizen", "nagorik", "prottoyon", "নাগরিক"),
            "citizen" to listOf("citizen", "nagorik", "নাগরিক"),
            "সনদ" to listOf("certificate", "prottoyon", "sonod", "সনদ"),
            "sonod" to listOf("certificate", "prottoyon", "সনদ"),
            "প্রত্যয়ন" to listOf("prottoyon", "certificate", "নাগরিক সনদ", "প্রত্যয়ন"),
            "প্রত্যয়ন" to listOf("prottoyon", "certificate", "নাগরিক সনদ", "প্রত্যয়ন"),
            "prottoyon" to listOf("prottoyon", "certificate", "প্রত্যয়ন", "নাগরিক সনদ"),
            "ক্লিয়ারেন্স" to listOf("clearance", "pcc", "police", "ক্লিয়ারেন্স"),
            "ক্লিয়ারেন্স" to listOf("clearance", "pcc", "police", "ক্লিয়ারেন্স"),
            "clearance" to listOf("clearance", "pcc", "ক্লিয়ারেন্স"),
            "কুরিয়ার" to listOf("courier", "parcel", "steadfast", "sundarban", "কুরিয়ার"),
            "কুরিয়ার" to listOf("courier", "parcel", "steadfast", "sundarban", "কুরিয়ার"),
            "courier" to listOf("courier", "parcel", "কুরিয়ার"),
            "বিল" to listOf("bill", "ekpay", "desco", "gas", "wasa", "বিল"),
            "bill" to listOf("bill", "ekpay", "বিল"),
            "টিকিট" to listOf("ticket", "eticket", "shohoz", "railway", "টিকিট"),
            "ticket" to listOf("ticket", "eticket", "টিকিট"),
            "টিসিবি" to listOf("tcb", "family card", "টিসিবি"),
            "tcb" to listOf("tcb", "টিসিবি"),
            "ভাতা" to listOf("allowance", "bhata", "dss", "ভাতা"),
            "allowance" to listOf("allowance", "bhata", "ভাতা"),
            "টেলিমেডিসিন" to listOf("telemedicine", "doctime", "16263", "টেলিমেডিসিন")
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
