package com.example.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.AndroidFont
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import com.example.R

/**
 * Builds a single native Typeface chain pairing Poppins Regular (English/digits/punctuation)
 * with Hind Siliguri Regular as custom script fallback (Bengali), avoiding Compose FontMatcher's
 * single-font-per-weight limitation. Always uses Normal (400) weight with zero bolding.
 */
internal fun buildAppDualScriptTypeface(context: Context): android.graphics.Typeface? {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val customFallback = runCatching {
            val normalStyle = android.graphics.fonts.FontStyle(
                android.graphics.fonts.FontStyle.FONT_WEIGHT_NORMAL,
                android.graphics.fonts.FontStyle.FONT_SLANT_UPRIGHT
            )
            val poppinsFont = android.graphics.fonts.Font.Builder(context.resources, R.font.poppins)
                .setWeight(android.graphics.fonts.FontStyle.FONT_WEIGHT_NORMAL)
                .setSlant(android.graphics.fonts.FontStyle.FONT_SLANT_UPRIGHT)
                .build()
            val hindSiliguriFont = android.graphics.fonts.Font.Builder(context.resources, R.font.hind_siliguri)
                .setWeight(android.graphics.fonts.FontStyle.FONT_WEIGHT_NORMAL)
                .setSlant(android.graphics.fonts.FontStyle.FONT_SLANT_UPRIGHT)
                .build()
            val poppinsFamily = android.graphics.fonts.FontFamily.Builder(poppinsFont).build()
            val hindFamily = android.graphics.fonts.FontFamily.Builder(hindSiliguriFont).build()
            android.graphics.Typeface.CustomFallbackBuilder(poppinsFamily)
                .addCustomFallback(hindFamily)
                .setStyle(normalStyle)
                .build()
        }.getOrNull()
        if (customFallback != null) {
            return customFallback
        }
    }
    return runCatching {
        ResourcesCompat.getFont(context, R.font.hind_siliguri)
            ?: ResourcesCompat.getFont(context, R.font.poppins)
    }.getOrNull()
}

private object DualScriptTypefaceLoader : AndroidFont.TypefaceLoader {
    @Volatile
    private var cachedTypeface: android.graphics.Typeface? = null

    override fun loadBlocking(
        context: Context,
        font: AndroidFont
    ): android.graphics.Typeface? {
        cachedTypeface?.let { return it }
        return synchronized(this) {
            cachedTypeface ?: buildAppDualScriptTypeface(context)?.also {
                cachedTypeface = it
            }
        }
    }

    override suspend fun awaitLoad(
        context: Context,
        font: AndroidFont
    ): android.graphics.Typeface? = loadBlocking(context, font)
}

private class DualScriptNormalFont(
    override val weight: FontWeight,
    override val style: FontStyle = FontStyle.Normal
) : AndroidFont(
    loadingStrategy = FontLoadingStrategy.Blocking,
    typefaceLoader = DualScriptTypefaceLoader,
    variationSettings = FontVariation.Settings()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DualScriptNormalFont) return false
        return weight == other.weight && style == other.style
    }

    override fun hashCode(): Int {
        return 31 * weight.hashCode() + style.hashCode()
    }
}

/**
 * Permanent dual-script FontFamily across the entire app:
 * Poppins Regular (English/digits) + Hind Siliguri Regular fallback (Bengali).
 * Mapped across all requested weights to Normal (400) so no text ever renders bold.
 */
val AppFontFamily = FontFamily(
    listOf(
        FontWeight.Thin,
        FontWeight.ExtraLight,
        FontWeight.Light,
        FontWeight.Normal,
        FontWeight.Medium,
        FontWeight.SemiBold,
        FontWeight.Bold,
        FontWeight.ExtraBold,
        FontWeight.Black
    ).flatMap { fontWeight ->
        listOf(
            DualScriptNormalFont(weight = fontWeight, style = FontStyle.Normal),
            DualScriptNormalFont(weight = fontWeight, style = FontStyle.Italic)
        )
    }
)

val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSynthesis = FontSynthesis.None,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = (-0.25).sp
    ),
    displayMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSynthesis = FontSynthesis.None,
        fontSize = 45.sp,
        lineHeight = 52.sp
    ),
    displaySmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSynthesis = FontSynthesis.None,
        fontSize = 36.sp,
        lineHeight = 44.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSynthesis = FontSynthesis.None,
        fontSize = 26.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSynthesis = FontSynthesis.None,
        fontSize = 22.sp,
        lineHeight = 30.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSynthesis = FontSynthesis.None,
        fontSize = 19.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSynthesis = FontSynthesis.None,
        fontSize = 18.sp,
        lineHeight = 25.sp
    ),
    titleMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSynthesis = FontSynthesis.None,
        fontSize = 16.sp,
        lineHeight = 23.sp
    ),
    titleSmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSynthesis = FontSynthesis.None,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSynthesis = FontSynthesis.None,
        fontSize = 15.sp,
        lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSynthesis = FontSynthesis.None,
        fontSize = 13.5.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSynthesis = FontSynthesis.None,
        fontSize = 12.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSynthesis = FontSynthesis.None,
        fontSize = 14.sp,
        lineHeight = 19.sp
    ),
    labelMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSynthesis = FontSynthesis.None,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSynthesis = FontSynthesis.None,
        fontSize = 11.sp,
        lineHeight = 15.sp
    )
)

val GovBdTypography = AppTypography
