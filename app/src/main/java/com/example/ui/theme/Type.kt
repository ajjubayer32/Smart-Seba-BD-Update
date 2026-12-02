package com.example.ui.theme

import androidx.annotation.FontRes
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

enum class BanglaFontOption(
    val key: String,
    val labelBn: String,
    val labelEn: String,
    val sampleBn: String,
    @FontRes val fontRes: Int
) {
    NOTO_SANS_BENGALI(
        key = "noto_sans_bengali",
        labelBn = "নোটো স্যান্স বাংলা",
        labelEn = "Noto Sans Bengali",
        sampleBn = "স্মার্ট সেবা বিডি — সকল সরকারি সেবা",
        fontRes = R.font.noto_sans_bengali
    ),
    HIND_SILIGURI(
        key = "hind_siliguri",
        labelBn = "হিন্দ শিলিগুড়ি",
        labelEn = "Hind Siliguri",
        sampleBn = "স্মার্ট সেবা বিডি — সকল সরকারি সেবা",
        fontRes = R.font.hind_siliguri
    ),
    BALOO_DA_2(
        key = "baloo_da_2",
        labelBn = "বালু দা ২ (আধুনিক)",
        labelEn = "Baloo Da 2",
        sampleBn = "স্মার্ট সেবা বিডি — সকল সরকারি সেবা",
        fontRes = R.font.baloo_da_2
    ),
    TIRO_BANGLA(
        key = "tiro_bangla",
        labelBn = "তিরো বাংলা (ক্লাসিক)",
        labelEn = "Tiro Bangla",
        sampleBn = "স্মার্ট সেবা বিডি — সকল সরকারি সেবা",
        fontRes = R.font.tiro_bangla
    );

    companion object {
        fun fromKey(key: String?): BanglaFontOption =
            entries.firstOrNull { it.key == key } ?: NOTO_SANS_BENGALI
    }
}

enum class EnglishFontOption(
    val key: String,
    val labelEn: String,
    val labelBn: String,
    val sampleEn: String,
    @FontRes val fontRes: Int
) {
    PLUS_JAKARTA_SANS(
        key = "plus_jakarta_sans",
        labelEn = "Plus Jakarta Sans",
        labelBn = "প্লাস জাকার্তা স্যান্স",
        sampleEn = "Smart Seba BD — Public Directory",
        fontRes = R.font.plus_jakarta_sans
    ),
    ROBOTO(
        key = "roboto",
        labelEn = "Roboto",
        labelBn = "রোবোটো",
        sampleEn = "Smart Seba BD — Public Directory",
        fontRes = R.font.roboto
    ),
    INTER(
        key = "inter",
        labelEn = "Inter",
        labelBn = "ইন্টার",
        sampleEn = "Smart Seba BD — Public Directory",
        fontRes = R.font.inter
    ),
    POPPINS(
        key = "poppins",
        labelEn = "Poppins",
        labelBn = "পপিন্স",
        sampleEn = "Smart Seba BD — Public Directory",
        fontRes = R.font.poppins
    );

    companion object {
        fun fromKey(key: String?): EnglishFontOption =
            entries.firstOrNull { it.key == key } ?: PLUS_JAKARTA_SANS
    }
}

fun fontFamilyForRes(@FontRes fontRes: Int): FontFamily = FontFamily(
    Font(fontRes, FontWeight.Normal),
    Font(fontRes, FontWeight.Medium),
    Font(fontRes, FontWeight.SemiBold),
    Font(fontRes, FontWeight.Bold)
)

fun banglaFontFamilyFor(key: String?): FontFamily =
    fontFamilyForRes(BanglaFontOption.fromKey(key).fontRes)

fun englishFontFamilyFor(key: String?): FontFamily =
    fontFamilyForRes(EnglishFontOption.fromKey(key).fontRes)

val RobotoFamily = englishFontFamilyFor(EnglishFontOption.PLUS_JAKARTA_SANS.key)
val NotoSansBengaliFamily = banglaFontFamilyFor(BanglaFontOption.NOTO_SANS_BENGALI.key)

private fun buildGovBdTypography(fontFamily: FontFamily): Typography = Typography(
    headlineLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    bodySmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

fun govBdTypographyFor(
    isBangla: Boolean,
    banglaFontKey: String?,
    englishFontKey: String?
): Typography {
    val family = if (isBangla) {
        banglaFontFamilyFor(banglaFontKey)
    } else {
        englishFontFamilyFor(englishFontKey)
    }
    return buildGovBdTypography(family)
}

val GovBdEnglishTypography = buildGovBdTypography(RobotoFamily)
val GovBdBanglaTypography = buildGovBdTypography(NotoSansBengaliFamily)
val GovBdTypography = GovBdEnglishTypography
