package com.example.ui.components

import androidx.annotation.DrawableRes
import com.example.R

private fun matchesDomain(text: String, domain: String): Boolean {
    if (text.isBlank()) return false
    val escaped = Regex.escape(domain.lowercase())
    return Regex("(?:^|[/@.])$escaped(?:/|\\?|#|$|\\s)").containsMatchIn(text.lowercase())
}

@DrawableRes
fun resolveBundledLogoRes(
    id: String = "",
    url: String = "",
    logoUrl: String = ""
): Int? {
    val cleanId = id.trim().lowercase()
    val urlBundle = "${url.trim().lowercase()} ${logoUrl.trim().lowercase()}"

    return when {
        // 12 Official City Corporations
        cleanId == "citsvc_city_corporations_0" ||
            cleanId == "dncc" ||
            matchesDomain(urlBundle, "dncc.gov.bd") -> R.drawable.logo_cc_dhaka_north
        cleanId == "citsvc_city_corporations_1" ||
            cleanId == "dscc" ||
            matchesDomain(urlBundle, "dscc.gov.bd") -> R.drawable.logo_cc_dhaka_south
        cleanId == "citsvc_city_corporations_2" ||
            matchesDomain(urlBundle, "ccc.gov.bd") -> R.drawable.logo_cc_chattogram
        cleanId == "citsvc_city_corporations_3" ||
            matchesDomain(urlBundle, "khulnacity.gov.bd") -> R.drawable.logo_cc_khulna
        cleanId == "citsvc_city_corporations_4" ||
            matchesDomain(urlBundle, "erajshahi.portal.gov.bd") ||
            matchesDomain(urlBundle, "erajshahi.gov.bd") -> R.drawable.logo_cc_rajshahi
        cleanId == "citsvc_city_corporations_5" ||
            matchesDomain(urlBundle, "scc.gov.bd") -> R.drawable.logo_cc_sylhet
        cleanId == "citsvc_city_corporations_6" ||
            matchesDomain(urlBundle, "rpcc.gov.bd") -> R.drawable.logo_cc_rangpur
        cleanId == "citsvc_city_corporations_7" ||
            matchesDomain(urlBundle, "ncc.gov.bd") -> R.drawable.logo_cc_narayanganj
        cleanId == "citsvc_city_corporations_8" ||
            matchesDomain(urlBundle, "gcc.gov.bd") -> R.drawable.logo_cc_gazipur
        cleanId == "citsvc_city_corporations_9" ||
            matchesDomain(urlBundle, "cocc.portal.gov.bd") ||
            matchesDomain(urlBundle, "cocc.gov.bd") -> R.drawable.logo_cc_cumilla
        cleanId == "citsvc_city_corporations_10" ||
            matchesDomain(urlBundle, "mcc.gov.bd") -> R.drawable.logo_cc_mymensingh
        cleanId == "citsvc_city_corporations_11" ||
            matchesDomain(urlBundle, "barishalcity.gov.bd") -> R.drawable.logo_cc_barishal

        // 13 Official Central, State-Owned & Specialized Banks
        cleanId == "bank_bb" ||
            cleanId == "bangladesh_bank" ||
            matchesDomain(urlBundle, "bb.org.bd") -> R.drawable.logo_bank_bangladesh_bank
        cleanId == "bank_sonali" ||
            matchesDomain(urlBundle, "sonalibank.com.bd") -> R.drawable.logo_bank_sonali
        cleanId == "bank_janata" ||
            matchesDomain(urlBundle, "jb.com.bd") ||
            matchesDomain(urlBundle, "janatabank-bd.com") -> R.drawable.logo_bank_janata
        cleanId == "bank_agrani" ||
            matchesDomain(urlBundle, "agranibank.org") -> R.drawable.logo_bank_agrani
        cleanId == "bank_rupali" ||
            matchesDomain(urlBundle, "rupalibank.org") ||
            matchesDomain(urlBundle, "rupalibank.com.bd") -> R.drawable.logo_bank_rupali
        cleanId == "bank_basic" ||
            matchesDomain(urlBundle, "basicbankplc.com") ||
            matchesDomain(urlBundle, "basicbanklimited.com") -> R.drawable.logo_bank_basic
        cleanId == "bank_bdbl" ||
            matchesDomain(urlBundle, "bdbl.com.bd") -> R.drawable.logo_bank_bdbl
        cleanId == "bank_krishi" ||
            cleanId == "fin_4" ||
            matchesDomain(urlBundle, "krishibank.org.bd") ||
            matchesDomain(urlBundle, "krishibank.gov.bd") -> R.drawable.logo_bank_krishi
        cleanId == "bank_rakub" ||
            matchesDomain(urlBundle, "rakub.org.bd") -> R.drawable.logo_bank_rakub
        cleanId == "bank_pkb" ||
            matchesDomain(urlBundle, "pkb.gov.bd") ||
            matchesDomain(urlBundle, "probashibank.com.bd") -> R.drawable.logo_bank_probashi
        cleanId == "bank_kb" ||
            matchesDomain(urlBundle, "kb.gov.bd") ||
            matchesDomain(urlBundle, "karmasangsthanbank.gov.bd") -> R.drawable.logo_bank_karmasangsthan
        cleanId == "bank_ansarvdp" ||
            matchesDomain(urlBundle, "ansarvdpbank.gov.bd") -> R.drawable.logo_bank_ansar_vdp
        cleanId == "bank_palli_sanchay" ||
            cleanId == "fin_6" ||
            matchesDomain(urlBundle, "pallisanchaybank.gov.bd") -> R.drawable.logo_bank_palli_sanchay

        // 16 User-Provided Official Organization & Agency Logos + Verified Crisp Portals
        cleanId == "brd_bpdb" ||
            matchesDomain(urlBundle, "bpdb.gov.bd") -> R.drawable.logo_org_bpdb
        cleanId == "brd_bwdb" ||
            matchesDomain(urlBundle, "bwdb.gov.bd") -> R.drawable.logo_org_bwdb
        cleanId == "brd_reb" ||
            matchesDomain(urlBundle, "reb.gov.bd") ||
            matchesDomain(urlBundle, "breb.gov.bd") -> R.drawable.logo_org_breb
        cleanId == "brd_lrb" ||
            matchesDomain(urlBundle, "lrb.gov.bd") -> R.drawable.logo_org_lrb
        cleanId == "brd_bttb_teaboard" ||
            matchesDomain(urlBundle, "teaboard.gov.bd") ||
            matchesDomain(urlBundle, "pduteaboard.gov.bd") -> R.drawable.logo_org_tea_board
        cleanId == "brd_nbsb" ||
            matchesDomain(urlBundle, "scouts.gov.bd") ||
            matchesDomain(urlBundle, "air.scouts.gov.bd") -> R.drawable.logo_org_scouts
        cleanId in setOf("eb_madrasah", "bmeb", "citsvc_education_boards_results_5") ||
            matchesDomain(urlBundle, "bmeb.gov.bd") -> R.drawable.logo_org_bmeb
        cleanId in setOf("land", "minland", "home_tile_lnd_main", "cit_land", "pop_land") ||
            matchesDomain(urlBundle, "land.gov.bd") ||
            matchesDomain(urlBundle, "minland.gov.bd") ||
            matchesDomain(urlBundle, "dlrms.land.gov.bd") ||
            matchesDomain(urlBundle, "ldtax.gov.bd") ||
            matchesDomain(urlBundle, "mutation.land.gov.bd") ||
            matchesDomain(urlBundle, "eporcha.gov.bd") -> R.drawable.logo_org_vumi
        cleanId in setOf("helpline_1098") ||
            matchesDomain(urlBundle, "dss.gov.bd") ||
            matchesDomain(urlBundle, "dss.bhata.gov.bd") -> R.drawable.logo_org_dss
        cleanId == "force_17" ||
            matchesDomain(urlBundle, "iphq.police.gov.bd") ||
            matchesDomain(urlBundle, "industrialpolice.gov.bd") -> R.drawable.logo_force_industrial_police
        cleanId == "comp_14" ||
            matchesDomain(urlBundle, "boesl.gov.bd") -> R.drawable.logo_org_boesl
        cleanId == "force_23" ||
            matchesDomain(urlBundle, "fireservice.gov.bd") ||
            matchesDomain(urlBundle, "fireservicetc.portal.gov.bd") -> R.drawable.logo_force_fire_service
        cleanId in setOf("comm_acc", "force_21") ||
            matchesDomain(urlBundle, "acc.org.bd") -> R.drawable.logo_org_acc
        matchesDomain(urlBundle, "dncrp.gov.bd") -> R.drawable.logo_org_dncrp
        matchesDomain(urlBundle, "dgfp.gov.bd") -> R.drawable.logo_org_dgfp
        matchesDomain(urlBundle, "grs.gov.bd") -> R.drawable.logo_org_grs
        matchesDomain(urlBundle, "amiprobashi.com") -> R.drawable.logo_org_amiprobashi
        cleanId == "home_tile_job_alljobs" ||
            matchesDomain(urlBundle, "alljobs.teletalk.com.bd") -> R.drawable.logo_org_alljobs
        cleanId == "helpline_333" ||
            matchesDomain(urlBundle, "333.gov.bd") -> R.drawable.logo_helpline_333

        // User-Provided Reference Logos: Ministry of Health & Family Welfare (MoHFW), Bangladesh Railway & Bangladesh Post
        cleanId in setOf("mohfw", "min_mohfw", "ministry_health") ||
            matchesDomain(urlBundle, "mohfw.gov.bd") ||
            matchesDomain(urlBundle, "mohfw.portal.gov.bd") -> R.drawable.logo_org_mohfw
        cleanId in setOf("pop_rail", "eticket_railway", "railway") ||
            matchesDomain(urlBundle, "railway.gov.bd") ||
            matchesDomain(urlBundle, "eticket.railway.gov.bd") -> R.drawable.logo_org_railway
        cleanId == "bangladesh_post" ||
            cleanId.startsWith("post_office_") ||
            matchesDomain(urlBundle, "bdpost.gov.bd") ||
            matchesDomain(urlBundle, "pmgmetro.bdpost.gov.bd") ||
            matchesDomain(urlBundle, "bangladeshpost.gov.bd") ||
            matchesDomain(urlBundle, "bpo.gov.bd") -> R.drawable.logo_org_bangladesh_post

        // 8 Official Metropolitan Police Units & Metropolitan Thanas (individual emblems)
        cleanId == "metro_dmp" || cleanId.startsWith("thana_dmp_") -> R.drawable.logo_police_dmp
        cleanId == "metro_cmp" || cleanId.startsWith("thana_cmp_") ||
            matchesDomain(urlBundle, "cmp.gov.bd") -> R.drawable.logo_police_cmp
        cleanId == "metro_gmp" || cleanId.startsWith("thana_gmp_") ||
            matchesDomain(urlBundle, "gmp.gov.bd") -> R.drawable.logo_police_gmp
        cleanId == "metro_rmp" || cleanId.startsWith("thana_rmp_") ||
            matchesDomain(urlBundle, "rmp.gov.bd") -> R.drawable.logo_police_rmp
        cleanId == "metro_kmp" || cleanId.startsWith("thana_kmp_") ||
            matchesDomain(urlBundle, "kmp.police.gov.bd") -> R.drawable.logo_police_kmp
        cleanId == "metro_bmp" || cleanId.startsWith("thana_bmp_") ||
            matchesDomain(urlBundle, "bmp.police.gov.bd") -> R.drawable.logo_police_bmp
        cleanId == "metro_smp" || cleanId.startsWith("thana_smp_") ||
            matchesDomain(urlBundle, "smp.police.gov.bd") -> R.drawable.logo_police_smp
        cleanId == "metro_rpmp" || cleanId.startsWith("thana_rpmp_") ||
            matchesDomain(urlBundle, "rpmp.gov.bd") -> R.drawable.logo_police_rpmp

        // District Police & Upazila Thanas + Bangladesh Police Core (excluding specialized units)
        cleanId.startsWith("thana_dist_") ||
            cleanId.startsWith("dist_police_") ||
            cleanId in setOf("pcc", "cit_pcc", "pop_police", "force_7") ||
            matchesDomain(urlBundle, "pcc.police.gov.bd") ||
            matchesDomain(urlBundle, "gd.police.gov.bd") ||
            matchesDomain(urlBundle, "police.teletalk.com.bd") ||
            matchesDomain(urlBundle, "sru.police.gov.bd") ||
            matchesDomain(urlBundle, "telecom-police.portal.gov.bd") ||
            (matchesDomain(urlBundle, "police.gov.bd") &&
                cleanId !in setOf("force_13", "force_14", "force_15", "force_16", "force_17")) ->
            R.drawable.logo_police_bangladesh

        else -> null
    }
}

fun isGenericFaviconUrl(url: String): Boolean {
    val lower = url.trim().lowercase()
    return lower.contains("google.com/s2/favicons") ||
        lower.contains("gstatic.com/favicon") ||
        lower.contains("icons.duckduckgo.com")
}

fun normalizeOfficialLogoUrl(rawUrl: String): String {
    val trimmed = rawUrl.trim()
    if (trimmed.isBlank()) return ""
    return trimmed
        .replace("https://thumb.wikimedia.org/", "https://upload.wikimedia.org/", ignoreCase = true)
        .replace("http://thumb.wikimedia.org/", "https://upload.wikimedia.org/", ignoreCase = true)
}

/**
 * Resolves verified official institutional logo URLs (raster PNG/JPG/GIF or Wikimedia Special:FilePath?width=300).
 * Entities without their own official logo (such as BMEB or ministries without standalone emblems)
 * intentionally return null so OrganizationLogoView/PortalLogoView display the official Bangladesh Govt Seal.
 */
fun resolveOfficialLogoUrl(
    id: String = "",
    url: String = "",
    logoUrl: String = ""
): String? {
    val cleanId = id.trim().lowercase()
    val normalizedExplicit = normalizeOfficialLogoUrl(logoUrl)
    if (normalizedExplicit.startsWith("/") ||
        normalizedExplicit.startsWith("file:", ignoreCase = true) ||
        normalizedExplicit.startsWith("data:image", ignoreCase = true)
    ) {
        return normalizedExplicit
    }
    val lowerUrl = url.trim().lowercase()
    fun hasDomain(domain: String): Boolean = matchesDomain(lowerUrl, domain)

    val canonical: String? = when {
        // Bangladesh Election Commission / NID
        cleanId in setOf("nid", "cit_nid", "pop_nid", "ep_nid", "nidw", "ec", "citsvc_identity_registration_0") ||
            hasDomain("nidw.gov.bd") ||
            hasDomain("services.nidw.gov.bd") ||
            hasDomain("ecs.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Election_Commission_Logo.svg?width=300"

        // Department of Immigration & Passports (DIP) / e-Passport
        cleanId in setOf("passport", "cit_passport", "pop_passport", "epassport", "dip", "citsvc_identity_registration_2") ||
            hasDomain("epassport.gov.bd") ||
            hasDomain("passport.gov.bd") ||
            hasDomain("dip.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Department_of_Immigration_%26_Passports_Seal.svg?width=300"

        // Office of the Registrar General, Birth & Death Registration (BDRIS)
        cleanId in setOf("bdris", "cit_bdris", "pop_bdris", "orgbdr", "citsvc_identity_registration_1") ||
            hasDomain("bdris.gov.bd") ||
            hasDomain("orgbdr.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_Office_of_the_Registrar_General%2C_Birth_%26_Death_Registration.svg?width=300"

        // Directorate General of Health Services (DGHS)
        cleanId in setOf("health", "cit_health", "home_tile_hlt_dghs", "dghs", "citsvc_health_services_0", "citsvc_health_services_2") ||
            hasDomain("dghs.gov.bd") ||
            hasDomain("16263.dghs.gov.bd") ||
            hasDomain("pmr.dghs.gov.bd") ||
            hasDomain("dc.dghs.gov.bd") ||
            hasDomain("iphn.dghs.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Directorate_General_of_Health_Services(DGHS).svg?width=300"

        // Directorate of Primary Education (DPE)
        cleanId in setOf("dpe", "dept_dpe", "citsvc_education_boards_results_4") ||
            hasDomain("dpe.gov.bd") ||
            hasDomain("dpe.teletalk.com.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Directorate_of_Primary_Education_logo.svg?width=300"

        // Directorate of Secondary & Higher Education (DSHE)
        cleanId in setOf("dshe", "dept_dshe", "home_tile_edu_min", "citsvc_education_boards_results_3") ||
            hasDomain("dshe.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_Directorate_of_Secondary_and_Higher_Education.svg?width=300"

        // Bangladesh Technical Education Board (BTEB)
        cleanId in setOf("eb_technical", "bteb", "citsvc_education_boards_results_6") ||
            hasDomain("bteb.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Bangladesh_Technical_Education_Board_Emblem.svg?width=300"

        // Bangladesh Madrasah Education Board (BMEB) -> Handled via bundled drawable in UI; null keeps Seal contract for resolveOfficialLogoUrl
        cleanId in setOf("eb_madrasah", "bmeb", "citsvc_education_boards_results_5") ||
            hasDomain("bmeb.gov.bd") -> null

        // 9 General Education Boards
        cleanId == "eb_dhaka" || hasDomain("dhakaeducationboard.gov.bd") ->
            "https://upload.wikimedia.org/wikipedia/commons/thumb/5/58/Education_Board_Dhaka.jpg/330px-Education_Board_Dhaka.jpg"
        cleanId == "eb_rajshahi" || hasDomain("rajshahieducationboard.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Board_of_Intermediate_and_Secondary_Education-Rajshahi_Logo.jpg?width=300"
        cleanId == "eb_cumilla" || hasDomain("comillaboard.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Cumilla_Board_Logo.png?width=300"
        cleanId == "eb_jashore" || hasDomain("jessoreboard.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Board_of_Intermediate_and_Secondary_Education%2C_Jessore.png?width=300"
        cleanId == "eb_chattogram" || hasDomain("bise-ctg.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_Board_of_Intermediate_and_Secondary_Education%2C_Chattogram.png?width=300"
        cleanId == "eb_barishal" || hasDomain("barisalboard.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Board_of_Intermediate_and_Secondary_Education%2C_Barisal.gif"
        cleanId == "eb_sylhet" || hasDomain("sylhetboard.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_Board_of_Intermediate_and_Secondary_Education%2C_Sylhet.png?width=300"
        cleanId == "eb_dinajpur" || hasDomain("dinajpureducationboard.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Seal_of_the_Board_of_Intermediate_and_Secondary_Education%2C_Dinajpur.svg?width=300"
        cleanId == "eb_mymensingh" || hasDomain("mymensingheducationboard.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Mymensingh_Education_Board_logo.png?width=300"

        // Specialized Police Units MUST be checked BEFORE generic police.gov.bd / police.portal.gov.bd
        cleanId == "force_17" || hasDomain("iphq.police.gov.bd") || hasDomain("industrialpolice.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Industrial_Police_(Bangladesh).jpg?width=300"

        cleanId == "force_13" || hasDomain("highwaypolice.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Highway_Police_(Bangladesh).jpg?width=300"

        cleanId == "force_14" || hasDomain("riverpolice.portal.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Bangladesh_River_Police.jpg?width=300"

        cleanId == "force_16" || hasDomain("touristpolice.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Tourist_Police_Bangladesh.jpg?width=300"

        cleanId == "force_11" || hasDomain("2apbn.gov.bd") || hasDomain("airportarmedpolice.portal.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Armed_Police_Battalion_Monogram.svg?width=300"

        cleanId == "force_12" || hasDomain("dmp.gov.bd") || hasDomain("dmp.portal.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Counter_Terrorism_and_Transnational_Crime_Emblem.svg?width=300"

        cleanId == "force_15" || (hasDomain("police.portal.gov.bd") && !hasDomain("telecom-police.portal.gov.bd")) ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Railway_Police_(Bangladesh).jpg?width=300"

        cleanId == "force_18" || hasDomain("specialbranch.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/SpecialBranch.png?width=300"

        cleanId in setOf("pcc", "cit_pcc", "pop_police", "force_7") ||
            hasDomain("pcc.police.gov.bd") ||
            hasDomain("gd.police.gov.bd") ||
            hasDomain("police.teletalk.com.bd") ||
            hasDomain("sru.police.gov.bd") ||
            hasDomain("telecom-police.portal.gov.bd") ||
            hasDomain("police.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Bangladesh_Police_Insignia_Patch.svg?width=300"

        cleanId == "force_8" || hasDomain("rab.portal.gov.bd") || hasDomain("rab.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Rapid_Action_Battalion_(RAB)_Emblem.svg?width=300"

        cleanId == "force_9" || hasDomain("cid.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Emblem_of_the_Criminal_Investigation_Department_(Bangladesh).png?width=300"

        cleanId == "force_10" || hasDomain("pbi.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Police_Bureau_of_Investigation_(PBI)_BD_Emblem.svg?width=300"

        cleanId == "force_1" || hasDomain("army.mil.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Roundel_of_Bangladesh_%E2%80%93_Army_Aviation.svg?width=300"

        cleanId == "force_2" || hasDomain("navy.mil.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Emblem_of_the_Bangladesh_Navy.svg?width=300"

        cleanId == "force_3" || hasDomain("baf.mil.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Seal_of_the_Bangladesh_Air_Force_(BAF).svg?width=300"

        cleanId == "force_4" || hasDomain("bgb.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Roundel_of_Bangladesh_%E2%80%93_Border_Guard.svg?width=300"

        cleanId == "force_5" || hasDomain("coastguard.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE%E0%A6%A6%E0%A7%87%E0%A6%B6_%E0%A6%95%E0%A7%8B%E0%A6%B8%E0%A7%8D%E0%A6%9F_%E0%A6%97%E0%A6%BE%E0%A6%B0%E0%A7%8D%E0%A6%A1%E0%A7%87%E0%A6%B0_%E0%A6%AA%E0%A7%8D%E0%A6%B0%E0%A6%A4%E0%A7%80%E0%A6%95.svg?width=300"

        cleanId == "force_6" || hasDomain("ansarvdp.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Bangladesh_Ansar_Emblem.svg?width=300"

        cleanId == "force_19" || hasDomain("ssf.portal.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Seal_of_the_Special_Security_Force_(SSF).svg?width=300"

        cleanId in setOf("comm_acc", "force_21") || hasDomain("acc.org.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Seal_of_the_Anti-Corruption_Commission_(Bangladesh).svg?width=300"

        cleanId == "force_22" || hasDomain("dnc.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Seal_of_Department_of_Narcotics_Control.svg?width=300"

        cleanId == "force_23" || hasDomain("fireservice.gov.bd") || hasDomain("fireservicetc.portal.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Bangladesh_Fire_Service_%26_Civil_Defence_Logo.png?width=300"

        cleanId == "force_24" || hasDomain("prison.gov.bd") || hasDomain("hpsu.prison.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Bangladesh_Jail_Logo.png?width=300"

        cleanId == "force_25" || hasDomain("bforest.gov.bd") || hasDomain("wccu.bforest.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Forest_Department_(Bangladesh)_logo.svg?width=300"

        hasDomain("supremecourt.gov.bd") || hasDomain("supremecourt.portal.gov.bd") || hasDomain("judiciary.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Logo_of_the_Supreme_Court_of_Bangladesh.svg?width=300"

        cleanId == "pop_rail" || hasDomain("railway.gov.bd") || hasDomain("eticket.railway.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Bangladesh_Railway_Logo.svg?width=300"

        hasDomain("dmtcl.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Dhaka_Mass_Transit_Company_Limited_logo.svg?width=300"

        hasDomain("brta.gov.bd") || hasDomain("bsp.brta.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Emblem_of_Bangladesh_Road_Transport_Authority_(BRTA).svg?width=300"

        hasDomain("brtc.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/BRTC_official_logo.png?width=300"

        hasDomain("biwta.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE%E0%A6%A6%E0%A7%87%E0%A6%B6_%E0%A6%85%E0%A6%AD%E0%A7%8D%E0%A6%AF%E0%A6%A8%E0%A7%8D%E0%A6%A4%E0%A6%B0%E0%A7%80%E0%A6%A3_%E0%A6%A8%E0%A7%8C-%E0%A6%AA%E0%A6%B0%E0%A6%BF%E0%A6%AC%E0%A6%B9%E0%A6%A8_%E0%A6%95%E0%A6%B0%E0%A7%8D%E0%A6%A4%E0%A7%83%E0%A6%AA%E0%A6%95%E0%A7%8D%E0%A6%B7_%E0%A6%8F%E0%A6%B0_%E0%A6%AE%E0%A6%A8%E0%A7%8B%E0%A6%97%E0%A7%8D%E0%A6%B0%E0%A6%BE%E0%A6%AE.png?width=300"

        hasDomain("caab.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE%E0%A6%A6%E0%A7%87%E0%A6%B6_%E0%A6%AC%E0%A7%87%E0%A6%B8%E0%A6%BE%E0%A6%AE%E0%A6%B0%E0%A6%BF%E0%A6%95_%E0%A6%AC%E0%A6%BF%E0%A6%AE%E0%A6%BE%E0%A6%A8_%E0%A6%9A%E0%A6%B2%E0%A6%BE%E0%A6%9A%E0%A6%B2_%E0%A6%95%E0%A6%B0%E0%A7%8D%E0%A6%A4%E0%A7%83%E0%A6%AA%E0%A6%95%E0%A7%8D%E0%A6%B7%E0%A7%87%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.svg?width=300"

        hasDomain("biman.gov.bd") || hasDomain("biman-airlines.com") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Biman_Bangladesh_Airlines_logo.svg?width=300"

        hasDomain("bangladeshpost.gov.bd") || hasDomain("bpo.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Bangladesh_Post_Office_logo.svg?width=300"

        hasDomain("betar.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Bangladesh_Betar_logo.svg?width=300"

        hasDomain("btv.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/BangladeshTelevision.svg?width=300"

        hasDomain("btrc.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE%E0%A6%A6%E0%A7%87%E0%A6%B6_%E0%A6%9F%E0%A7%87%E0%A6%B2%E0%A6%BF%E0%A6%AF%E0%A7%8B%E0%A6%97%E0%A6%BE%E0%A6%AF%E0%A7%8B%E0%A6%97_%E0%A6%A8%E0%A6%BF%E0%A6%AF%E0%A6%BC%E0%A6%A8%E0%A7%8D%E0%A6%A4%E0%A7%8D%E0%A6%B0%E0%A6%A3_%E0%A6%95%E0%A6%AE%E0%A6%BF%E0%A6%B6%E0%A6%A8.png?width=300"

        cleanId == "cit_tax" || hasDomain("nbr.gov.bd") || hasDomain("etaxnbr.gov.bd") || hasDomain("nbr-dhk.portal.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/NBR_logo.svg?width=300"

        hasDomain("sec.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Bangladesh_Securities_and_Exchange_Commission_logo.png?width=300"

        hasDomain("dsebd.org") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/%E0%A6%A2%E0%A6%BE%E0%A6%95%E0%A6%BE_%E0%A6%B8%E0%A7%8D%E0%A6%9F%E0%A6%95_%E0%A6%8F%E0%A6%95%E0%A7%8D%E0%A6%B8%E0%A6%9A%E0%A7%87%E0%A6%9E%E0%A7%8D%E0%A6%9C-%E0%A6%8F%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.svg?width=300"

        cleanId == "bank_icb" || hasDomain("icb.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%87%E0%A6%A8%E0%A6%AD%E0%A7%87%E0%A6%B8%E0%A7%8D%E0%A6%9F%E0%A6%AE%E0%A7%87%E0%A6%A8%E0%A7%8D%E0%A6%9F_%E0%A6%95%E0%A6%B0%E0%A7%8D%E0%A6%AA%E0%A7%8B%E0%A6%B0%E0%A7%87%E0%A6%B6%E0%A6%A8_%E0%A6%85%E0%A6%AC_%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE%E0%A6%A6%E0%A7%87%E0%A6%B6%E0%A7%87%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.svg?width=300"

        cleanId == "bank_jiban_bima" || hasDomain("jbc.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Jiban_Bima_Corporation_logo.svg?width=300"

        hasDomain("sbc.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Sadharan_Bima_Corporation_logo.png?width=300"

        hasDomain("desco.gov.bd") || hasDomain("desco.org.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_DESCO.svg?width=300"

        hasDomain("dpdc.gov.bd") || hasDomain("dpdc.org.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%A2%E0%A6%BE%E0%A6%95%E0%A6%BE_%E0%A6%AA%E0%A6%BE%E0%A6%93%E0%A6%AF%E0%A6%BC%E0%A6%BE%E0%A6%B0_%E0%A6%A1%E0%A6%BF%E0%A6%B8%E0%A7%8D%E0%A6%9F%E0%A7%8D%E0%A6%B0%E0%A6%BF%E0%A6%AC%E0%A6%BF%E0%A6%89%E0%A6%B6%E0%A6%A8_%E0%A6%95%E0%A7%8B%E0%A6%AE%E0%A7%8D%E0%A6%AA%E0%A6%BE%E0%A6%A8%E0%A6%BF_%E0%A6%B2%E0%A6%BF%E0%A6%AE%E0%A6%BF%E0%A6%9F%E0%A7%87%E0%A6%A1_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.png?width=300"

        hasDomain("bpdb.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Bangladesh_Power_Development_Board_Logo.svg?width=300"

        hasDomain("reb.gov.bd") || hasDomain("breb.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE%E0%A6%A6%E0%A7%87%E0%A6%B6_%E0%A6%AA%E0%A6%B2%E0%A7%8D%E0%A6%B2%E0%A7%80_%E0%A6%AC%E0%A6%BF%E0%A6%A6%E0%A7%8D%E0%A6%AF%E0%A7%81%E0%A6%A4%E0%A6%BE%E0%A6%AF%E0%A6%BC%E0%A6%A8_%E0%A6%AC%E0%A7%8B%E0%A6%B0%E0%A7%8D%E0%A6%A1%E0%A7%87%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.png?width=300"

        hasDomain("pgcb.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%AA%E0%A6%BE%E0%A6%93%E0%A6%AF%E0%A6%BC%E0%A6%BE%E0%A6%B0_%E0%A6%97%E0%A7%8D%E0%A6%B0%E0%A6%BF%E0%A6%A1_%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE%E0%A6%A6%E0%A7%87%E0%A6%B6_%E0%A6%AA%E0%A6%BF%E0%A6%8F%E0%A6%B2%E0%A6%B8%E0%A6%BF%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.png?width=300"

        hasDomain("petrobangla.org.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/Seal_of_Petrobangla.svg?width=300"

        hasDomain("bpc.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Bangladesh_Petroleum_Corporation.svg?width=300"

        hasDomain("titasgas.gov.bd") || hasDomain("titasgas.org.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Titas_Gas_logo.png?width=300"

        hasDomain("dwasa.gov.bd") || hasDomain("dwasa.org.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Seal_of_Dhaka_Water_Supply_and_Sewerage_Authority.svg?width=300"

        hasDomain("cwasa.org.bd") || hasDomain("cwasa.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Chattogram_WASA_logo_(2).png?width=300"

        hasDomain("kwasa.org.bd") || hasDomain("kwasa.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_KWASA.png?width=300"

        hasDomain("nesco.gov.bd") ->
            "https://upload.wikimedia.org/wikipedia/commons/4/45/Logo_of_NESCO.png"

        hasDomain("bwdb.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Bangladesh_Water_Development_Board_logo.png?width=300"

        hasDomain("badc.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE%E0%A6%A6%E0%A7%87%E0%A6%B6_%E0%A6%95%E0%A7%83%E0%A6%B7%E0%A6%BF_%E0%A6%89%E0%A6%A8%E0%A7%8D%E0%A6%A8%E0%A6%AF%E0%A6%BC%E0%A6%A8_%E0%A6%95%E0%A6%B0%E0%A7%8D%E0%A6%AA%E0%A7%8B%E0%A6%B0%E0%A7%87%E0%A6%B6%E0%A6%A8%E0%A7%87%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.png?width=300"

        hasDomain("bsti.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/BSTI_Logo.svg?width=300"

        hasDomain("baec.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE%E0%A6%A6%E0%A7%87%E0%A6%B6_%E0%A6%AA%E0%A6%B0%E0%A6%AE%E0%A6%BE%E0%A6%A3%E0%A7%81_%E0%A6%B6%E0%A6%95%E0%A7%8D%E0%A6%A4%E0%A6%BF_%E0%A6%95%E0%A6%AE%E0%A6%BF%E0%A6%B6%E0%A6%A8%E0%A7%87%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.svg?width=300"

        hasDomain("sparrso.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Sparrso_logo.jpg?width=300"

        hasDomain("bmd.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE%E0%A6%A6%E0%A7%87%E0%A6%B6_%E0%A6%86%E0%A6%AC%E0%A6%B9%E0%A6%BE%E0%A6%93%E0%A6%AF%E0%A6%BC%E0%A6%BE_%E0%A6%85%E0%A6%A7%E0%A6%BF%E0%A6%A6%E0%A6%AA%E0%A7%8D%E0%A6%A4%E0%A6%B0%E0%A7%87%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.jpg?width=300"

        hasDomain("bmet.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Bureau_of_Manpower_Employment_and_Training.png?width=300"

        hasDomain("pksf.org.bd") || hasDomain("pksf.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_PKSF.svg?width=300"

        hasDomain("banglaacademy.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Bangla_Academy_Logo.svg?width=300"

        hasDomain("bsa.gov.bd") || hasDomain("shilpakala.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Seal_of_Bangladesh_Shilpakala_Academy.svg?width=300"

        hasDomain("islamicfoundation.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_Islamic_Foundation.svg?width=300"

        hasDomain("ugc.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE%E0%A6%A6%E0%A7%87%E0%A6%B6_%E0%A6%AC%E0%A6%BF%E0%A6%B6%E0%A7%8D%E0%A6%AC%E0%A6%AC%E0%A6%BF%E0%A6%A6%E0%A7%8D%E0%A6%AF%E0%A6%BE%E0%A6%B2%E0%A7%9F_%E0%A6%AE%E0%A6%9E%E0%A7%8D%E0%A6%9C%E0%A7%81%E0%A6%B0%E0%A7%80_%E0%A6%95%E0%A6%AE%E0%A6%BF%E0%A6%B6%E0%A6%A8%E0%A7%87%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.svg?width=300"

        hasDomain("nctb.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%9C%E0%A6%BE%E0%A6%A4%E0%A7%80%E0%A7%9F_%E0%A6%B6%E0%A6%BF%E0%A6%95%E0%A7%8D%E0%A6%B7%E0%A6%BE%E0%A6%95%E0%A7%8D%E0%A6%B0%E0%A6%AE_%E0%A6%93_%E0%A6%AA%E0%A6%BE%E0%A6%A0%E0%A7%8D%E0%A6%AF%E0%A6%AA%E0%A7%81%E0%A6%B8%E0%A7%8D%E0%A6%A4%E0%A6%95_%E0%A6%AC%E0%A7%8B%E0%A6%B0%E0%A7%8D%E0%A6%A1-%E0%A6%8F%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.svg?width=300"

        // Public Universities & Institutes
        hasDomain("du.ac.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Dhaka_University_logo.svg?width=300"
        hasDomain("buet.ac.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/BUET_LOGO.svg?width=300"
        hasDomain("cu.ac.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/University_of_Chittagong_logo.svg?width=300"
        hasDomain("ru.ac.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/%E0%A6%B0%E0%A6%BE%E0%A6%9C%E0%A6%B6%E0%A6%BE%E0%A6%B9%E0%A7%80_%E0%A6%AC%E0%A6%BF%E0%A6%B6%E0%A7%8D%E0%A6%AC%E0%A6%AC%E0%A6%BF%E0%A6%A6%E0%A7%8D%E0%A6%AF%E0%A6%BE%E0%A6%B2%E0%A7%9F%E0%A7%87%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.svg?width=300"
        hasDomain("juniv.edu") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Jahangirnagar_University_Logo.svg?width=300"
        hasDomain("ku.ac.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Khulna_University_Logo.svg?width=300"
        hasDomain("sust.edu") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Shahjalal_University_of_Science_and_Technology_logo.png?width=300"
        hasDomain("bup.edu.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Bangladesh_University_of_Professionals_(BUP)_Logo.svg?width=300"
        hasDomain("nu.ac.bd") || hasDomain("nu.edu.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/National_University%2C_Bangladesh_crest.svg?width=300"
        hasDomain("bou.ac.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Seal_of_the_Bangladesh_Open_University_(BOU).svg?width=300"
        hasDomain("bau.edu.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Bangladesh_Agriculture_University_logo.svg?width=300"
        hasDomain("jnu.ac.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_Jagannath_University.svg?width=300"
        hasDomain("kuet.ac.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_KUET.svg?width=300"
        hasDomain("ruet.ac.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/RUET_logo.svg?width=300"
        hasDomain("cuet.ac.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/CUET_Vector_Logo.svg?width=300"
        hasDomain("mist.ac.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Military_Institute_of_Science_and_Technology_Monogram.svg?width=300"
        hasDomain("iutoic-dhaka.edu") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Islamic_University_of_Technology_(coat_of_arms).png?width=300"
        hasDomain("asian-university.org") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_Asian_University_for_Women.png?width=300"
        hasDomain("sau.int") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%A6%E0%A6%95%E0%A7%8D%E0%A6%B7%E0%A6%BF%E0%A6%A3_%E0%A6%8F%E0%A6%B6%E0%A7%80%E0%A6%AF%E0%A6%BC_%E0%A6%AC%E0%A6%BF%E0%A6%B6%E0%A7%8D%E0%A6%AC%E0%A6%AC%E0%A6%BF%E0%A6%A6%E0%A7%8D%E0%A6%AF%E0%A6%BE%E0%A6%B2%E0%A6%AF%E0%A6%BC%E0%A7%87%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.png?width=300"
        hasDomain("northsouth.edu") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/North_South_University_Monogram.svg?width=300"
        hasDomain("bracu.ac.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/BRAC_University_monogram.svg?width=300"
        hasDomain("aiub.ac.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/American_International_University-Bangladesh_Monogram.svg?width=300"
        hasDomain("daffodilvarsity.edu.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Daffodil_International_University_Monogram.svg?width=300"
        hasDomain("iu.ac.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Islamic_University%2C_Bangladesh_logo.svg?width=300"
        hasDomain("icddrb.org") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_ICDDR%2CB.png?width=300"

        cleanId == "edu_iub" || hasDomain("iau.edu.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Islamic_Arabic_University.png?width=300"

        // Portals, Commissions, Authorities, Corporations & Research Institutes
        cleanId in setOf("pop_mygov") || hasDomain("mygov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/MyGov_logo.svg?width=300"

        hasDomain("wewb.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/WEWB.jpg?width=300"

        cleanId in setOf("comm_bpsc", "home_tile_job_bpsc") ||
            hasDomain("bpsc.gov.bd") ||
            hasDomain("bpsc.teletalk.com.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Bangladesh_Public_Service_Commission_Word_Mark.svg?width=300"

        hasDomain("ntrca.gov.bd") || hasDomain("ntrca.teletalk.com.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Non-Government_Teachers%27_Registration_and_Certification_Authority_logo.jpeg?width=300"

        hasDomain("pmeat.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Pmeat.svg?width=300"

        hasDomain("bidaquickserv.org") || hasDomain("investbangladesh.gov.bd") || hasDomain("bida.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/BIDA_Official_Logo.svg?width=300"

        cleanId == "auth_rajuk" || hasDomain("rajuk.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Rajdhani_Unnayan_Kartripakkha_Logo.jpg?width=300"

        cleanId == "corp_tcb" || hasDomain("tcb.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Trading_Corporation_of_Bangladesh_logo.jpeg?width=300"

        cleanId == "bur_bbs" || hasDomain("bbs.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE%E0%A6%A6%E0%A7%87%E0%A6%B6_%E0%A6%AA%E0%A6%B0%E0%A6%BF%E0%A6%B8%E0%A6%82%E0%A6%96%E0%A7%8D%E0%A6%AF%E0%A6%BE%E0%A6%A8_%E0%A6%AC%E0%A7%8D%E0%A6%AF%E0%A7%81%E0%A6%B0%E0%A7%8B%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.svg?width=300"

        cleanId == "dept_12" || hasDomain("bcc.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Bangladesh_Computer_Council_Logo.svg?width=300"

        hasDomain("a2i.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Aspire_to_Innovate_Seal.svg?width=300"

        cleanId == "auth_bhtpa" || hasDomain("bhtpa.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Bangladesh_Hi-Tech_Park_Authority_Emblem.svg?width=300"

        hasDomain("cirt.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/BGD_e-Gov_CIRT_Emblem.svg?width=300"

        hasDomain("doict.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Department_of_Information_and_Communication_Technology_(DoICT).svg?width=300"

        hasDomain("ictd.gov.bd") || hasDomain("ictd.portal.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Information_and_Communication_Technology_Division.svg?width=300"

        hasDomain("cabinet.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Cabinet_Division.svg?width=300"

        hasDomain("ibas.finance.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/IBAS_logo.svg?width=300"

        cleanId == "auth_31" || hasDomain("upension.gov.bd") || hasDomain("npa.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/UPensionLogo.svg?width=300"

        cleanId == "corp_bcic" || hasDomain("bcic.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Seal_of_Bangladesh_Chemical_Industries_Corporation_(BCIC).svg?width=300"

        cleanId == "corp_parjatan" || hasDomain("parjatan.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Bangladesh_Parjatan_Corporation_Logo.svg?width=300"

        cleanId == "corp_bscic" || hasDomain("bscic.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/BSCIC_logo.svg?width=300"

        cleanId == "corp_bfdc_film" || hasDomain("fdc.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Bangladesh_Film_Development_Corporation_Seal.svg?width=300"

        cleanId == "corp_hbbfc" || hasDomain("bhbfc.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/BHBFC-logo.jpg?width=300"

        cleanId == "corp_biwtc" || hasDomain("biwtc.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE%E0%A6%A6%E0%A7%87%E0%A6%B6_%E0%A6%85%E0%A6%AD%E0%A7%8D%E0%A6%AF%E0%A6%A8%E0%A7%8D%E0%A6%A4%E0%A6%B0%E0%A7%80%E0%A6%A3_%E0%A6%A8%E0%A7%8C-%E0%A6%AA%E0%A6%B0%E0%A6%BF%E0%A6%AC%E0%A6%B9%E0%A6%A8_%E0%A6%95%E0%A6%B0%E0%A6%AA%E0%A7%8B%E0%A6%B0%E0%A7%87%E0%A6%B6%E0%A6%A8_%E0%A6%8F%E0%A6%B0_%E0%A6%AE%E0%A6%A8%E0%A7%8B%E0%A6%97%E0%A7%8D%E0%A6%B0%E0%A6%BE%E0%A6%AE.png?width=300"

        cleanId == "auth_bba" || hasDomain("bba.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE%E0%A6%A6%E0%A7%87%E0%A6%B6_%E0%A6%B8%E0%A7%87%E0%A6%A4%E0%A7%81_%E0%A6%95%E0%A6%B0%E0%A7%8D%E0%A6%A4%E0%A7%83%E0%A6%AA%E0%A6%95%E0%A7%8D%E0%A6%B7_%E0%A6%8F%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.jpeg?width=300"

        cleanId == "auth_34" || hasDomain("pppa.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/%E0%A6%B8%E0%A6%B0%E0%A6%95%E0%A6%BE%E0%A6%B0%E0%A6%BF-%E0%A6%AC%E0%A7%87%E0%A6%B8%E0%A6%B0%E0%A6%95%E0%A6%BE%E0%A6%B0%E0%A6%BF_%E0%A6%85%E0%A6%82%E0%A6%B6%E0%A7%80%E0%A6%A6%E0%A6%BE%E0%A6%B0%E0%A6%BF%E0%A6%A4%E0%A7%8D%E0%A6%AC_%E0%A6%95%E0%A6%B0%E0%A7%8D%E0%A6%A4%E0%A7%83%E0%A6%AA%E0%A6%95%E0%A7%8D%E0%A6%B7%E0%A7%87%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.png?width=300"

        cleanId == "inst_iedcr" || hasDomain("iedcr.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/IEDCR_Logo.jpeg?width=300"

        cleanId == "inst_bari" || hasDomain("bari.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE%E0%A6%A6%E0%A7%87%E0%A6%B6_%E0%A6%95%E0%A7%83%E0%A6%B7%E0%A6%BF_%E0%A6%97%E0%A6%AC%E0%A7%87%E0%A6%B7%E0%A6%A3%E0%A6%BE_%E0%A6%87%E0%A6%A8%E0%A6%B8%E0%A7%8D%E0%A6%9F%E0%A6%BF%E0%A6%9F%E0%A6%BF%E0%A6%89%E0%A6%9F_%E0%A6%8F%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.png?width=300"

        cleanId == "inst_bina" || hasDomain("bina.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE%E0%A6%A6%E0%A7%87%E0%A6%B6_%E0%A6%AA%E0%A6%B0%E0%A6%AE%E0%A6%BE%E0%A6%A3%E0%A7%81_%E0%A6%95%E0%A7%83%E0%A6%B7%E0%A6%BF_%E0%A6%97%E0%A6%AC%E0%A7%87%E0%A6%B7%E0%A6%A3%E0%A6%BE_%E0%A6%87%E0%A6%A8%E0%A6%B8%E0%A7%8D%E0%A6%9F%E0%A6%BF%E0%A6%9F%E0%A6%BF%E0%A6%89%E0%A6%9F_%E0%A6%8F%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.jpg?width=300"

        cleanId == "acad_bard" || hasDomain("bard.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/BARD_logo.png?width=300"

        hasDomain("barcouncil.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Bangladesh_Bar_Council_logo.png?width=300"

        hasDomain("btcl.gov.bd") || hasDomain("btcl.com.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Bangladesh_Telecommunications_Company_Limited_Emblem.svg?width=300"

        hasDomain("cag.org.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Logo_of_Comptroller_and_Auditor_General_of_Bangladesh.svg?width=300"

        hasDomain("pressinform.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/PID_logo.svg?width=300"

        hasDomain("ptd.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Seal_of_Posts_and_Telecommunications_Division_(PTD).svg?width=300"

        hasDomain("bfiu.org.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Seal_of_the_Bangladesh_Financial_Intelligence_Unit.svg?width=300"

        hasDomain("nationalsavings.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/NSD_logo.svg?width=300"

        hasDomain("ntmc.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/National_Telecommunication_Monitoring_Centre_logo.jpg?width=300"

        hasDomain("ispr.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/ISPR.svg?width=300"

        hasDomain("999.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/National_Emergency_Service_of_Bangladesh_logo.svg?width=300"

        hasDomain("eprocure.gov.bd") || hasDomain("bppa.gov.bd") ->
            "https://bppa.gov.bd/upload/logo/logo_bppa.png"

        // Medical Universities, Specialized Hospitals & Govt Medical Colleges
        cleanId == "hosp_bmu" || hasDomain("bmu.ac.bd") || hasDomain("bsmmu.ac.bd") || hasDomain("bsmmu.edu.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Bangladesh_Medical_University_Logo.png?width=300"
        cleanId == "hosp_cmu" || hasDomain("cmu.edu.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%9A%E0%A6%9F%E0%A7%8D%E0%A6%9F%E0%A6%97%E0%A7%8D%E0%A6%B0%E0%A6%BE%E0%A6%AE_%E0%A6%AE%E0%A7%87%E0%A6%A1%E0%A6%BF%E0%A6%95%E0%A7%87%E0%A6%B2_%E0%A6%AC%E0%A6%BF%E0%A6%B6%E0%A7%8D%E0%A6%AC%E0%A6%AC%E0%A6%BF%E0%A6%A6%E0%A7%8D%E0%A6%AF%E0%A6%BE%E0%A6%B2%E0%A6%AF%E0%A6%BC%E0%A7%87%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.png?width=300"
        cleanId == "hosp_rmu" || hasDomain("rmu.edu.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Rajshahi_Medical_University_logo.png?width=300"
        cleanId == "hosp_smu" || hasDomain("smu.edu.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_Sylhet_Medical_University.png?width=300"
        cleanId == "hosp_kmu" || hasDomain("kmu.ac.bd") || hasDomain("shmu.ac.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Khulna_Medical_University_logo.png?width=300"
        cleanId == "hosp_spec_nins" || hasDomain("nins.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%A8%E0%A7%8D%E0%A6%AF%E0%A6%BE%E0%A6%B6%E0%A6%A8%E0%A6%BE%E0%A6%B2_%E0%A6%87%E0%A6%A8%E0%A6%B8%E0%A7%8D%E0%A6%9F%E0%A6%BF%E0%A6%9F%E0%A6%BF%E0%A6%89%E0%A6%9F_%E0%A6%85%E0%A6%AC_%E0%A6%A8%E0%A6%BF%E0%A6%89%E0%A6%B0%E0%A7%8B%E0%A6%B8%E0%A6%BE%E0%A7%87%E0%A6%A8%E0%A7%8D%E0%A6%B8%E0%A7%87%E0%A6%B8_%E0%A6%93_%E0%A6%B9%E0%A6%BE%E0%A6%B8%E0%A6%AA%E0%A6%BE%E0%A6%A4%E0%A6%BE%E0%A6%B2%E0%A7%87%E0%A6%B0_%E0%A6%AE%E0%A6%A8%E0%A7%8B%E0%A6%97%E0%A7%8D%E0%A6%B0%E0%A6%BE%E0%A6%AE.jpg?width=300"
        cleanId == "hosp_spec_nibps" || hasDomain("nibps.gov.bd") || hasDomain("shbni.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/National_Institute_of_Burn_and_Plastic_Surgery_Logo.png?width=300"
        cleanId == "hosp_spec_nicrh" || hasDomain("nicrh.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/NICRH_logo.png?width=300"
        cleanId == "hosp_spec_nidch" || hasDomain("nidch.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/NIDCH_logo.png?width=300"
        cleanId == "hosp_spec_nimh" || hasDomain("nimh.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%9C%E0%A6%BE%E0%A6%A4%E0%A7%80%E0%A6%AF%E0%A6%BC_%E0%A6%AE%E0%A6%BE%E0%A6%A8%E0%A6%B8%E0%A6%BF%E0%A6%95_%E0%A6%B8%E0%A7%8D%E0%A6%AC%E0%A6%BE%E0%A6%B8%E0%A7%8D%E0%A6%A5%E0%A7%8D%E0%A6%AF_%E0%A6%87%E0%A6%A8%E0%A6%B8%E0%A7%8D%E0%A6%9F%E0%A6%BF%E0%A6%9F%E0%A6%BF%E0%A6%89%E0%A6%9F_%E0%A6%93_%E0%A6%B9%E0%A6%BE%E0%A6%B8%E0%A6%AA%E0%A6%BE%E0%A6%A4%E0%A6%BE%E0%A6%B2%E0%A7%87%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.png?width=300"
        cleanId == "hosp_mc_dmc" || hasDomain("dmc.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Morogram_of_Dhaka_Medical_College.svg?width=300"
        cleanId == "hosp_mc_ssmc" || hasDomain("ssmc.gov.bd") || hasDomain("ssmcbd.net") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Sir_Salimullah_Medical_College_Logo.svg?width=300"
        cleanId == "hosp_mc_shsmc" || hasDomain("shsmc.gov.bd") || hasDomain("shsmc.college.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%B6%E0%A6%B9%E0%A7%80%E0%A6%A6%E0%A6%B8%E0%A7%8B%E0%A6%B9%E0%A7%8D%E2%80%8C%E0%A6%B0%E0%A6%BE%E0%A6%93%E0%A6%AF%E0%A6%BC%E0%A6%BE%E0%A6%B0%E0%A7%8D%E0%A6%A6%E0%A7%80%E0%A6%AE%E0%A7%87%E0%A6%A1%E0%A6%BF%E0%A6%95%E0%A7%87%E0%A6%B2%E0%A6%95%E0%A6%B2%E0%A7%87%E0%A6%9C-%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.jpg?width=300"
        cleanId == "hosp_mc_mugda" || hasDomain("mumc.gov.bd") || hasDomain("mumch.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%AE%E0%A7%81%E0%A6%97%E0%A6%A6%E0%A6%BE_%E0%A6%AE%E0%A7%87%E0%A6%A1%E0%A6%BF%E0%A6%95%E0%A7%87%E0%A6%B2_%E0%A6%95%E0%A6%B2%E0%A7%87%E0%A6%9C%E0%A7%87%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.png?width=300"
        cleanId == "hosp_mc_dental" || hasDomain("dhakadental.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Dhaka_Dental_College_logo.png?width=300"
        cleanId == "hosp_mc_afmc" || hasDomain("afmc.edu.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Armed_Forces_Medical_College_(Bangladesh)_Monogram.svg?width=300"
        cleanId == "hosp_mc_cmc" || hasDomain("cmc.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Chittagong_Medical_College_logo.png?width=300"
        cleanId == "hosp_mc_cumilla" || hasDomain("comc.college.gov.bd") || hasDomain("comillamedicalcollege.edu.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Comilla_Medical_College_Logo.png?width=300"
        cleanId == "hosp_mc_rmc" || hasDomain("rmc.gov.bd") || hasDomain("rmc.college.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Rajshahi_Medical_College_logo.png?width=300"
        cleanId == "hosp_mc_szmc" || hasDomain("szmc.gov.bd") || hasDomain("szmc.college.gov.bd") || hasDomain("szrmch.portal.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Shaheed_Ziaur_Rahman_Medical_College_logo.png?width=300"
        cleanId == "hosp_mc_kmc" || hasDomain("kmc.college.gov.bd") || hasDomain("kmc.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Khulna_Medical_College_(emblem).jpg?width=300"
        cleanId == "hosp_mc_rpmc" || hasDomain("rpmc.gov.bd") || hasDomain("rpmc.edu.bd") || hasDomain("rpmc.college.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_Rangpur_Medical_College.svg?width=300"
        cleanId == "hosp_mc_sbmc" || hasDomain("sbmc.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Sher_e_Bangla_Medical_College_Logo.jpg?width=300"
        cleanId == "hosp_mc_somc" || hasDomain("somc.gov.bd") || hasDomain("somc.college.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/MAG_Osmani_Medical_College_logo.png?width=300"
        cleanId == "hosp_mc_mmc" || hasDomain("mmc.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/MMC_Emblem.png?width=300"
        cleanId == "hosp_mc_jashore" || hasDomain("jmc.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/JMC_Logo_Official.png?width=300"
        cleanId == "hosp_mc_pabna" || hasDomain("pmc.edu.bd") || hasDomain("pabnamc.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Pabna_Medical_College_Logo.png?width=300"
        cleanId == "hosp_mc_kushtia" || hasDomain("kumc.edu.bd") || hasDomain("kushmc.gov.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Kushtia_Medical_College_logo.png?width=300"
        cleanId == "hosp_mc_cox" || hasDomain("coxmc.edu.bd") || hasDomain("coxsbmc.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/CoxMC_Logo.jpg?width=300"
        cleanId == "hosp_mc_nilphamari" || hasDomain("nilphamarimc.gov.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Logo_of_Nilphamari_Medical_College.jpg?width=300"
        cleanId == "hosp_mc_dinajpur" || hasDomain("djmc.edu.bd") || hasDomain("madmc.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%A6%E0%A6%BF%E0%A6%A8%E0%A6%BE%E0%A6%9C%E0%A6%AA%E0%A7%81%E0%A6%B0_%E0%A6%AE%E0%A7%87%E0%A6%A1%E0%A6%BF%E0%A6%95%E0%A7%87%E0%A6%B2_%E0%A6%95%E0%A6%B2%E0%A7%87%E0%A6%9C_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.jpeg?width=300"
        cleanId == "hosp_mc_gopalganj" || hasDomain("ssmcgop.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%97%E0%A7%8B%E0%A6%AA%E0%A6%BE%E0%A6%B2%E0%A6%97%E0%A6%9E%E0%A7%8D%E0%A6%9C_%E0%A6%AE%E0%A7%87%E0%A6%A1%E0%A6%BF%E0%A6%95%E0%A7%87%E0%A6%B2_%E0%A6%95%E0%A6%B2%E0%A7%87%E0%A6%9C_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.jpg?width=300"
        cleanId == "hosp_mc_patuakhali" || hasDomain("pkmc.college.gov.bd") || hasDomain("pkmc.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%AA%E0%A6%9F%E0%A7%81%E0%A6%AF%E0%A6%BC%E0%A6%BE%E0%A6%96%E0%A6%BE%E0%A6%B2%E0%A7%80_%E0%A6%AE%E0%A7%87%E0%A6%A1%E0%A6%BF%E0%A6%95%E0%A7%87%E0%A6%B2_%E0%A6%95%E0%A6%B2%E0%A7%87%E0%A6%9C%E0%A7%87%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.jpg?width=300"
        cleanId == "hosp_mc_jamalpur" || hasDomain("jpmc.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/JPMC_Logo.png?width=300"
        cleanId == "hosp_mc_chandpur" || hasDomain("chandpurmc.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%9A%E0%A6%BE%E0%A6%81%E0%A6%A6%E0%A6%AA%E0%A7%81%E0%A6%B0_%E0%A6%AE%E0%A7%87%E0%A6%A1%E0%A6%BF%E0%A6%95%E0%A7%87%E0%A6%B2_%E0%A6%95%E0%A6%B2%E0%A7%87%E0%A6%9C_%E0%A6%8F%E0%A6%B0_%E0%A6%AE%E0%A6%A8%E0%A7%8B%E0%A6%97%E0%A7%8D%E0%A6%B0%E0%A6%BE%E0%A6%AE.jpeg?width=300"
        cleanId == "hosp_mc_rangamati" || hasDomain("rangamatimc.college.gov.bd") || hasDomain("rmmc.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%B0%E0%A6%BE%E0%A6%99%E0%A7%8D%E0%A6%97%E0%A6%BE%E0%A6%AE%E0%A6%BE%E0%A6%9F%E0%A6%BF_%E0%A6%AE%E0%A7%87%E0%A6%A1%E0%A6%BF%E0%A6%95%E0%A7%87%E0%A6%B2_%E0%A6%95%E0%A6%B2%E0%A7%87%E0%A6%9C%E0%A7%87%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.png?width=300"
        cleanId == "hosp_mc_netrokona" ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%A8%E0%A7%87%E0%A6%A4%E0%A7%8D%E0%A6%B0%E0%A6%95%E0%A7%8B%E0%A6%A3%E0%A6%BE_%E0%A6%AE%E0%A7%87%E0%A6%A1%E0%A6%BF%E0%A6%95%E0%A7%87%E0%A6%B2_%E0%A6%95%E0%A6%B2%E0%A7%87%E0%A6%9C_%E0%A6%8F%E0%A6%B0_%E0%A6%AE%E0%A6%A8%E0%A7%8B%E0%A6%97%E0%A7%8D%E0%A6%B0%E0%A6%BE%E0%A6%AE.png?width=300"
        cleanId == "hosp_mc_naogaon" || hasDomain("namc.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%A8%E0%A6%93%E0%A6%97%E0%A6%BE%E0%A6%81_%E0%A6%AE%E0%A7%87%E0%A6%A1%E0%A6%BF%E0%A6%95%E0%A7%87%E0%A6%B2_%E0%A6%95%E0%A6%B2%E0%A7%87%E0%A6%9C-%E0%A6%8F%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.png?width=300"
        cleanId == "hosp_mc_magura" || hasDomain("maguramc.college.gov.bd") || hasDomain("maguramc.gov.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%AE%E0%A6%BE%E0%A6%97%E0%A7%81%E0%A6%B0%E0%A6%BE_%E0%A6%AE%E0%A7%87%E0%A6%A1%E0%A6%BF%E0%A6%95%E0%A7%87%E0%A6%B2_%E0%A6%95%E0%A6%B2%E0%A7%87%E0%A6%9C%E0%A7%87%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.png?width=300"
        cleanId == "hosp_mc_tajuddin" || hasDomain("stamc.edu.bd") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%B6%E0%A6%B9%E0%A7%80%E0%A6%A6_%E0%A6%A4%E0%A6%BE%E0%A6%9C%E0%A6%89%E0%A6%A6%E0%A7%8D%E0%A6%A6%E0%A7%80%E0%A6%A8_%E0%A6%86%E0%A6%B9%E0%A6%AE%E0%A6%A6_%E0%A6%AE%E0%A7%87%E0%A6%A1%E0%A6%BF%E0%A6%95%E0%A7%87%E0%A6%B2_%E0%A6%95%E0%A6%B2%E0%A7%87%E0%A6%9C%E0%A7%87%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.png?width=300"


        // Specialized Non-Scheduled & Private Commercial / Islamic Banks
        cleanId == "bank_grameen" || hasDomain("grameenbank.org.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Grameen_Bank_logo.svg?width=300"
        cleanId == "bank_ab" || hasDomain("abbl.com") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Logo_of_AB_Bank.svg?width=300"
        cleanId == "bank_bcb" || hasDomain("bcblbd.com") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE%E0%A6%A6%E0%A7%87%E0%A6%B6_%E0%A6%95%E0%A6%AE%E0%A6%BE%E0%A6%B0%E0%A7%8D%E0%A6%B8_%E0%A6%AC%E0%A7%8D%E0%A6%AF%E0%A6%BE%E0%A6%82%E0%A6%95_%E0%A6%B2%E0%A6%BF%E0%A6%AE%E0%A6%BF%E0%A6%9F%E0%A7%87%E0%A6%A1.jpg?width=300"
        cleanId == "bank_asia" || hasDomain("bankasia-bd.com") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Logo_of_Bank_Asia.svg?width=300"
        cleanId == "bank_bengal" || hasDomain("bgcb.com.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Logo_of_Bengal_Commercial_Bank.svg?width=300"
        cleanId == "bank_brac" || hasDomain("bracbank.com") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/BRAC_Bank_Limited_Logo.svg?width=300"
        cleanId == "bank_citizens" || hasDomain("citizensbankbd.com") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%B8%E0%A6%BF%E0%A6%9F%E0%A6%BF%E0%A6%9C%E0%A7%87%E0%A6%A8%E0%A6%B8_%E0%A6%AC%E0%A7%8D%E0%A6%AF%E0%A6%BE%E0%A6%82%E0%A6%95_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.png?width=300"
        cleanId == "bank_city" || hasDomain("thecitybank.com") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_City_Bank_(Bangladesh).svg?width=300"
        cleanId == "bank_community" || hasDomain("communitybankbd.com") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/%E0%A6%95%E0%A6%AE%E0%A6%BF%E0%A6%89%E0%A6%A8%E0%A6%BF%E0%A6%9F%E0%A6%BF_%E0%A6%AC%E0%A7%8D%E0%A6%AF%E0%A6%BE%E0%A6%82%E0%A6%95_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.png?width=300"
        cleanId == "bank_dhaka" || hasDomain("dhakabankltd.com") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_Dhaka_Bank.svg?width=300"
        cleanId == "bank_dbbl" || hasDomain("dutchbanglabank.com") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Dutch-bangla-bank-ltd.svg?width=300"
        cleanId == "bank_ebl" || hasDomain("ebl.com.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Eastern_Bank_Logo_color.svg?width=300"
        cleanId == "bank_ific" || hasDomain("ificbank.com.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Logo_of_IFIC_Bank.svg?width=300"
        cleanId == "bank_jamuna" || hasDomain("jamunabankbd.com") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Logo_of_Jamuna_Bank.svg?width=300"
        cleanId == "bank_meghna" || hasDomain("meghnabank.com.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Meghna-Bank_Logo_JPG.jpg?width=300"
        cleanId == "bank_mercantile" || hasDomain("mblbd.com") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%AE%E0%A6%BE%E0%A6%B0%E0%A7%8D%E0%A6%95%E0%A7%87%E0%A6%A8%E0%A7%8D%E0%A6%9F%E0%A6%BE%E0%A6%87%E0%A6%B2_%E0%A6%AC%E0%A7%8D%E0%A6%AF%E0%A6%BE%E0%A6%82%E0%A6%95_%E0%A6%B2%E0%A6%BF%E0%A6%AE%E0%A6%BF%E0%A6%9F%E0%A7%87%E0%A6%A1.jpg?width=300"
        cleanId == "bank_midland" || hasDomain("midlandbankbd.net") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Logo_of_Midland_Bank.svg?width=300"
        cleanId == "bank_modhumoti" || hasDomain("modhumotibankplc.com") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Logo_of_Modhumoti_Bank-en.svg?width=300"
        cleanId == "bank_mtb" || hasDomain("mutualtrustbank.com") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Mutual_Trust_Bank_PLC_Logo.jpg?width=300"
        cleanId == "bank_nbl" || hasDomain("nblbd.com") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/NBL_Logo_New_(2).jpg?width=300"
        cleanId == "bank_ncc" || hasDomain("nccbank.com.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/NCC_bank_logo.png?width=300"
        cleanId == "bank_nrb" || hasDomain("nrbbankbd.com") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Logo_of_NRB_Bank.svg?width=300"
        cleanId == "bank_nrbc" || hasDomain("nrbcommercialbank.com") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/NRBC_Bank_logo.svg?width=300"
        cleanId == "bank_one" || hasDomain("onebank.com.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Logo_of_ONE_Bank-bn.svg?width=300"
        cleanId == "bank_padma" || hasDomain("padmabankbd.com") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Logo_of_Padma_Bank.svg?width=300"
        cleanId == "bank_prime" || hasDomain("primebank.com.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Logo_of_Prime_Bank.svg?width=300"
        cleanId == "bank_pubali" || hasDomain("pubalibangla.com") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_Pubali_Bank.svg?width=300"
        cleanId == "bank_sbac" || hasDomain("sbacbank.com") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/SBAC_Bank_Ltd.png?width=300"
        cleanId == "bank_shimanto" || hasDomain("shimantobank.com") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%B8%E0%A7%80%E0%A6%AE%E0%A6%BE%E0%A6%A8%E0%A7%8D%E0%A6%A4_%E0%A6%AC%E0%A7%8D%E0%A6%AF%E0%A6%BE%E0%A6%82%E0%A6%95.png?width=300"
        cleanId == "bank_southeast" || hasDomain("southeastbank.com.bd") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Logo_of_Southeast_Bank.svg?width=300"
        cleanId == "bank_premier" || hasDomain("thepremierbankplc.com") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Logo_of_Premier_Bank-en.svg?width=300"
        cleanId == "bank_trust" || hasDomain("tblbd.com") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%9F%E0%A7%8D%E0%A6%B0%E0%A6%BE%E0%A6%B8%E0%A7%8D%E0%A6%9F_%E0%A6%AC%E0%A7%8D%E0%A6%AF%E0%A6%BE%E0%A6%82%E0%A6%95%E0%A7%87%E0%A6%B0_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.svg?width=300"
        cleanId == "bank_ucb" || hasDomain("ucb.com.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_United_Commercial_Bank.svg?width=300"
        cleanId == "bank_uttara" || hasDomain("uttarabank-bd.com") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Logo_of_Uttara_Bank.svg?width=300"
        cleanId == "bank_alarafah" || hasDomain("al-arafahbank.com") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_Al-Arafah_Islami_Bank_PLC.png?width=300"
        cleanId == "bank_exim" || hasDomain("eximbankbd.com") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Logo_of_Exim_Bank_(Bangladesh).svg?width=300"
        cleanId == "bank_fsib" || hasDomain("fsiblbd.com") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/First_Security_Islami_Bank_PLC.png?width=300"
        cleanId == "bank_gib" || hasDomain("globalislamibankbd.com") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_Global_Islami_Bank.svg?width=300"
        cleanId == "bank_icb_islamic" || hasDomain("icbislamic-bd.com") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/ICB_Islamic_Bank_Logo.svg?width=300"
        cleanId == "bank_ibbl" || hasDomain("islamibankbd.com") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_Islami_Bank_Bangladesh.svg?width=300"
        cleanId == "bank_sjibl" || hasDomain("sjiblbd.com") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/SJIBPLC_Logo_blue-01.jpg?width=300"
        cleanId == "bank_sibl" || hasDomain("siblbd.com") ->
            "https://commons.wikimedia.org/wiki/Special:FilePath/Social_Islami_Bank_Limited.png?width=300"
        cleanId == "bank_sammilito" || hasDomain("sammilitobankbd.com") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_Sammilito_Islami_Bank_PLC.svg?width=300"
        cleanId == "bank_standard" || hasDomain("standardbankbd.com") ->
            "https://bn.wikipedia.org/wiki/Special:FilePath/%E0%A6%B8%E0%A7%8D%E0%A6%9F%E0%A7%8D%E0%A6%AF%E0%A6%BE%E0%A6%A8%E0%A7%8D%E0%A6%A1%E0%A6%BE%E0%A6%B0%E0%A7%8D%E0%A6%A1_%E0%A6%AC%E0%A7%8D%E0%A6%AF%E0%A6%BE%E0%A6%82%E0%A6%95_%E0%A6%AA%E0%A6%BF%E0%A6%8F%E0%A6%B2%E0%A6%B8%E0%A6%BF_%E0%A6%B2%E0%A7%8B%E0%A6%97%E0%A7%8B.png?width=300"
        cleanId == "bank_union" || hasDomain("unionbank.com.bd") ->
            "https://en.wikipedia.org/wiki/Special:FilePath/Logo_of_Union_Bank_(Bangladesh).png?width=300"

        else -> null
    }
    if (canonical != null) return canonical
    // Explicitly return null for entities with intentional Govt Seal fallback
    if (cleanId in setOf("eb_madrasah", "bmeb", "citsvc_education_boards_results_5") || hasDomain("bmeb.gov.bd")) {
        return null
    }
    return if (normalizedExplicit.isNotBlank() && !isGenericFaviconUrl(normalizedExplicit)) {
        normalizedExplicit
    } else {
        null
    }
}

