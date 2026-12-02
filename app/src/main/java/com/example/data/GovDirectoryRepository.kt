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
import com.example.model.MinistriesDirectoryData
import com.example.model.MinistryDepartmentGroup
import com.example.model.MinistryDirectoryItem
import com.example.model.OfficesDirectoryData
import com.example.model.OrganizationLink
import com.example.model.SearchSuggestion
import com.example.model.SearchSuggestionTarget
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
                        subItems = subItems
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

    fun getHelplines(): List<HelplineItem> = listOf(
        HelplineItem(
            number = "999",
            titleBn = "জাতীয় জরুরি সেবা",
            titleEn = "National Emergency Service",
            ministryBn = "বাংলাদেশ পুলিশ",
            ministryEn = "Bangladesh Police",
            descriptionBn = "বাংলাদেশ পুলিশ, ফায়ার সার্ভিস ও অ্যাম্বুলেন্স সেবার জন্য তাৎক্ষণিক ২৪/৭ সংযোগ।",
            descriptionEn = "Immediate 24/7 response for Bangladesh Police, Fire Service, and Ambulance.",
            badgeLeftBn = "জাতীয় জরুরি সেবা",
            badgeLeftEn = "National Emergency",
            badgeRightBn = "টোল-ফ্রি ২৪/৭",
            badgeRightEn = "Toll-Free 24/7",
            footerInfoBn = "সারাদেশে ২৪ ঘণ্টা সচল",
            footerInfoEn = "Active 24/7 Nationwide",
            ctaBn = "কল করুন ৯৯৯ (Call 999 Now)",
            ctaEn = "Call 999 Now (Toll-Free)",
            filterGroup = HelplineFilter.EMERGENCY,
            isHeroEmergency = true,
            subTagsBn = listOf("পুলিশ (Police)", "ফায়ার সার্ভিস (Fire)", "অ্যাম্বুলেন্স (Medical)"),
            subTagsEn = listOf("Police", "Fire Service", "Ambulance"),
            keywords = listOf("999", "police", "fire", "ambulance", "emergency", "জরুরি", "পুলিশ")
        ),
        HelplineItem(
            number = "333",
            titleBn = "নাগরিক বাতায়ন",
            titleEn = "National Citizen Info Hub",
            ministryBn = "এটুআই (a2i)",
            ministryEn = "a2i / ICT Division",
            descriptionBn = "সরকারি কর্মকর্তাদের তথ্য, সামাজিক সমস্যা প্রতিকার, প্রত্যয়ন ও নাগরিক সেবা নির্দেশিকা।",
            descriptionEn = "Government officer contacts, civic service guidance, and social complaint support.",
            badgeLeftBn = "সরকারি তথ্য ও নাগরিক সেবা",
            badgeLeftEn = "Citizen Info & Govt Services",
            badgeRightBn = "এটুআই (a2i)",
            badgeRightEn = "a2i Program",
            footerInfoBn = "শর্টকাট ডায়াল: ১ চাপুন তথ্যের জন্য, ২ জরুরি সহায়তায়",
            footerInfoEn = "Shortcut: Press 1 for Info, 2 for Urgent Assistance",
            ctaBn = "কল করুন ৩৩৩ (Call 333 - Free)",
            ctaEn = "Call 333 (Citizen Info)",
            filterGroup = HelplineFilter.CITIZEN_INFO,
            isHeroCitizen = true,
            keywords = listOf("333", "info", "citizen", "a2i", "নাগরিক", "তথ্য")
        ),
        HelplineItem(
            number = "109",
            titleBn = "নারী ও শিশু সেল",
            titleEn = "Women & Children Support Cell",
            ministryBn = "মহিলা ও শিশু বিষয়ক মন্ত্রণালয়",
            ministryEn = "Ministry of Women & Children Affairs",
            descriptionBn = "পারিবারিক সহিংসতা, নির্যাতন ও যৌন হয়রানি প্রতিরোধে তাৎক্ষণিক পুলিশি সাহায্য, আইনি পরামর্শ ও মনস্তাত্ত্বিক কাউন্সেলিং।",
            descriptionEn = "Immediate police help, legal advice, and counseling against violence towards women and children.",
            badgeLeftBn = "মহিলা ও শিশু বিষয়ক মন্ত্রণালয়",
            badgeLeftEn = "Women & Children Affairs",
            badgeRightBn = "টোল-ফ্রি",
            badgeRightEn = "Toll-Free",
            footerInfoBn = "২৪/৭ টোল-ফ্রি ও সম্পূর্ণ গোপনীয়",
            footerInfoEn = "24/7 Toll-Free & Confidential",
            ctaBn = "কল করুন",
            ctaEn = "Call 109",
            filterGroup = HelplineFilter.EMERGENCY,
            keywords = listOf("109", "women", "child", "narishishu", "নারী", "শিশু")
        ),
        HelplineItem(
            number = "106",
            titleBn = "দুদক হটলাইন",
            titleEn = "Anti-Corruption Commission Helpline",
            ministryBn = "দুদক (ACC)",
            ministryEn = "Anti-Corruption Commission",
            descriptionBn = "সরকারি দপ্তরে ঘুষ গ্রহণ, দুর্নীতি, অর্থ পাচার ও চাঁদাবাজির তথ্য সরাসরি অভিযোগ জানান। পরিচয় সুরক্ষিত রাখা হয়।",
            descriptionEn = "Report bribery, corruption, or extortion in government offices directly with identity protection.",
            badgeLeftBn = "দুদক (ACC)",
            badgeLeftEn = "ACC Hotline",
            badgeRightBn = "গোপনীয়",
            badgeRightEn = "Confidential",
            footerInfoBn = "সকাল ৯টা - বিকেল ৫টা (কর্মদিবস)",
            footerInfoEn = "9:00 AM - 5:00 PM (Working Days)",
            ctaBn = "অভিযোগ করুন",
            ctaEn = "Report (106)",
            filterGroup = HelplineFilter.CITIZEN_INFO,
            keywords = listOf("106", "acc", "dudok", "corruption", "দুদক", "দুর্নীতি")
        ),
        HelplineItem(
            number = "16122",
            titleBn = "ভূমিসেবা হটলাইন",
            titleEn = "Citizen Land Service & e-Namzari Support",
            ministryBn = "ভূমি মন্ত্রণালয়",
            ministryEn = "Ministry of Land",
            descriptionBn = "ই-নামজারি, খতিয়ান প্রাপ্তি, ভূমি উন্নয়ন কর (খাজনা) পরিশোধ এবং জমিজমা বিরোধ নিষ্পত্তির সরকারি পরামর্শ।",
            descriptionEn = "Official support for e-Namzari mutation, Khatian copies, and land tax payment.",
            badgeLeftBn = "ভূমি মন্ত্রণালয়",
            badgeLeftEn = "Ministry of Land",
            badgeRightBn = "ভূমিসেবা",
            badgeRightEn = "Land Support",
            footerInfoBn = "২৪ ঘণ্টা খোলা (টোল-ফ্রি)",
            footerInfoEn = "Open 24 Hours (Toll-Free)",
            ctaBn = "কল করুন",
            ctaEn = "Call 16122",
            filterGroup = HelplineFilter.CITIZEN_INFO,
            keywords = listOf("16122", "land", "namzari", "khajna", "khatian", "ভূমি", "নামজারি")
        ),
        HelplineItem(
            number = "16263",
            titleBn = "স্বাস্থ্য বাতায়ন",
            titleEn = "National Telemedicine & Health Helpline",
            ministryBn = "স্বাস্থ্য অধিদপ্তর (DGHS)",
            ministryEn = "DGHS Bangladesh",
            descriptionBn = "রেজিস্টার্ড এমবিবিএস ডাক্তারের সাথে সরাসরি কথা বলে প্রাথমিক চিকিৎসা পরামর্শ, অ্যাম্বুলেন্স সন্ধান ও হাসপাতাল তথ্য।",
            descriptionEn = "Speak directly with registered MBBS doctors for medical guidance, ambulance & hospital info.",
            badgeLeftBn = "স্বাস্থ্য অধিদপ্তর (DGHS)",
            badgeLeftEn = "DGHS Health",
            badgeRightBn = "টেলিমেডিসিন",
            badgeRightEn = "Telemedicine",
            footerInfoBn = "২৪/৭ সরকারি টেলি-মেডিসিন",
            footerInfoEn = "24/7 Govt Tele-Medicine",
            ctaBn = "ডাক্তার কল",
            ctaEn = "Call Doctor",
            filterGroup = HelplineFilter.HEALTH_LEGAL,
            keywords = listOf("16263", "health", "doctor", "hospital", "স্বাস্থ্য", "ডাক্তার")
        ),
        HelplineItem(
            number = "16430",
            titleBn = "আইনি সহায়তা",
            titleEn = "National Legal Aid Services Organization",
            ministryBn = "আইন ও বিচার বিভাগ",
            ministryEn = "Law and Justice Division",
            descriptionBn = "অসহায়, দরিদ্র ও প্রান্তিক নাগরিকদের জন্য সরকারি খরচে মামলা পরিচালনা, পরামর্শ ও বিনামূল্যে আইনজীবী নিয়োগ সহায়তা।",
            descriptionEn = "Free legal counseling and government-funded legal representation for eligible citizens.",
            badgeLeftBn = "আইন ও বিচার বিভাগ",
            badgeLeftEn = "Law & Justice Div",
            badgeRightBn = "ফ্রি আইনি সেবা",
            badgeRightEn = "Free Legal Aid",
            footerInfoBn = "টোল-ফ্রি সরকারি আইনি সেবা",
            footerInfoEn = "Toll-Free Govt Legal Aid",
            ctaBn = "পরামর্শ নিন",
            ctaEn = "Legal Advice",
            filterGroup = HelplineFilter.HEALTH_LEGAL,
            keywords = listOf("16430", "legal", "law", "aid", "আইন", "আইনি সহায়তা")
        ),
        HelplineItem(
            number = "1098",
            titleBn = "চাইল্ড হেল্পলাইন",
            titleEn = "Child Helpline Bangladesh (Toll Free)",
            ministryBn = "সমাজসেবা অধিদপ্তর",
            ministryEn = "Dept. of Social Services",
            descriptionBn = "ঝুঁকিপূর্ণ বা পথশিশুদের পুনর্বাসন, বাল্যবিয়ে প্রতিরোধ, শিশু নির্যাতন ও নিখোঁজ শিশুর জরুরি সুরক্ষায় তাৎক্ষণিক ব্যবস্থা।",
            descriptionEn = "Emergency protection for children, preventing child marriage, abuse, and missing child rescue.",
            badgeLeftBn = "সমাজসেবা অধিদপ্তর",
            badgeLeftEn = "Social Services",
            badgeRightBn = "টোল-ফ্রি",
            badgeRightEn = "Toll-Free",
            footerInfoBn = "২৪ ঘণ্টা বিনামূল্যে সচল",
            footerInfoEn = "Active 24 Hours Free",
            ctaBn = "কল করুন",
            ctaEn = "Call 1098",
            filterGroup = HelplineFilter.EMERGENCY,
            keywords = listOf("1098", "child", "shishu", "সমাজসেবা", "শিশু")
        ),
        HelplineItem(
            number = "1090",
            titleBn = "দুর্যোগ আগাম বার্তা",
            titleEn = "Disaster Early Warning & Weather Alerts (IVR)",
            ministryBn = "দুর্যোগ ব্যবস্থাপনা মন্ত্রণালয়",
            ministryEn = "Ministry of Disaster Management",
            descriptionBn = "ঘূর্ণিঝড়, জলোচ্ছ্বাস, নদ-নদীর বন্যা ও সমুদ্র বন্দরের সতর্কতা সংকেত সম্পর্কে ইন্টারেক্টিভ ভয়েস রেসপন্স (IVR) বার্তা।",
            descriptionEn = "Interactive Voice Response (IVR) alerts for cyclones, floods, and maritime warning signals.",
            badgeLeftBn = "দুর্যোগ ব্যবস্থাপনা",
            badgeLeftEn = "Disaster Mgmt",
            badgeRightBn = "IVR আবহাওয়া",
            badgeRightEn = "Weather IVR",
            footerInfoBn = "স্বয়ংক্রিয় ভয়েস আবহাওয়া তথ্য",
            footerInfoEn = "Automated Weather Voice Alert",
            ctaBn = "সংকেত শুনুন",
            ctaEn = "Listen Alert",
            filterGroup = HelplineFilter.HEALTH_LEGAL,
            keywords = listOf("1090", "weather", "cyclone", "flood", "disaster", "আবহাওয়া", "দুর্যোগ")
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
                append(helpline.titleBn.lowercase()).append(' ')
                append(helpline.titleEn.lowercase()).append(' ')
                append(helpline.ministryBn.lowercase()).append(' ')
                append(helpline.ministryEn.lowercase()).append(' ')
                append(helpline.descriptionBn.lowercase()).append(' ')
                append(helpline.descriptionEn.lowercase()).append(' ')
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
                    if (item.keywords.any { it.lowercase() == q }) score += 80
                    else if (item.keywords.any { it.lowercase().contains(q) }) score += 45
                    if (item.domainDisplay.lowercase().contains(q)) score += 30
                    if (item.logoUrl.isNotBlank()) score += 8
                    score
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
            "daktar" to listOf("health", "16263", "doctor", "ডাক্তার"),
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
