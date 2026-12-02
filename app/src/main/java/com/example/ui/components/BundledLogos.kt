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

        else -> null
    }
}
