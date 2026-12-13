package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Museum
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import kotlin.math.roundToInt
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.HomeOrgItem
import com.example.model.PinnedServiceEntry
import com.example.ui.theme.LocalGovBdColors
import java.io.File

data class CategoryColorStyle(
    val circleBg: Color,
    val iconTint: Color,
    val chipBg: Color,
    val cardBgStart: Color,
    val cardBgEnd: Color,
    val cardBorder: Color,
    val iconGradStart: Color,
    val iconGradEnd: Color
)

@Composable
fun categoryColorStyle(colorKey: String): CategoryColorStyle {
    val ext = LocalGovBdColors.current
    val isDark = ext.isDark
    val neutralSurface = MaterialTheme.colorScheme.surface
    val neutralBorder = ext.cardBorder
    return remember(colorKey, isDark, neutralSurface, neutralBorder) {
        when (colorKey.lowercase()) {
            "amber" -> CategoryColorStyle(
                circleBg = if (isDark) Color(0xFF2B2314) else Color(0xFFFEF6E7),
                iconTint = if (isDark) Color(0xFFFBBF24) else Color(0xFF9A5B08),
                chipBg = if (isDark) Color(0xFF231C10) else Color(0xFFFDF8EE),
                cardBgStart = neutralSurface,
                cardBgEnd = neutralSurface,
                cardBorder = neutralBorder,
                iconGradStart = Color(0xFFB45309),
                iconGradEnd = Color(0xFF9A5006)
            )
            "indigo" -> CategoryColorStyle(
                circleBg = if (isDark) Color(0xFF1B2142) else Color(0xFFEEF1FB),
                iconTint = if (isDark) Color(0xFFA5B4FC) else Color(0xFF314299),
                chipBg = if (isDark) Color(0xFF161B36) else Color(0xFFF4F6FC),
                cardBgStart = neutralSurface,
                cardBgEnd = neutralSurface,
                cardBorder = neutralBorder,
                iconGradStart = Color(0xFF3949AB),
                iconGradEnd = Color(0xFF283593)
            )
            "green" -> CategoryColorStyle(
                circleBg = if (isDark) Color(0xFF102E22) else Color(0xFFE9F7F1),
                iconTint = if (isDark) Color(0xFF34D399) else Color(0xFF0A6B4D),
                chipBg = if (isDark) Color(0xFF0D251B) else Color(0xFFF1FAF6),
                cardBgStart = neutralSurface,
                cardBgEnd = neutralSurface,
                cardBorder = neutralBorder,
                iconGradStart = Color(0xFF0E7C5B),
                iconGradEnd = Color(0xFF095D44)
            )
            "teal" -> CategoryColorStyle(
                circleBg = if (isDark) Color(0xFF102E31) else Color(0xFFE8F6F5),
                iconTint = if (isDark) Color(0xFF2DD4BF) else Color(0xFF0D6962),
                chipBg = if (isDark) Color(0xFF0D2427) else Color(0xFFF0F9F8),
                cardBgStart = neutralSurface,
                cardBgEnd = neutralSurface,
                cardBorder = neutralBorder,
                iconGradStart = Color(0xFF0F766E),
                iconGradEnd = Color(0xFF0B5B55)
            )
            "purple" -> CategoryColorStyle(
                circleBg = if (isDark) Color(0xFF251A3B) else Color(0xFFF3EEFC),
                iconTint = if (isDark) Color(0xFFC084FC) else Color(0xFF6B21A8),
                chipBg = if (isDark) Color(0xFF1E1530) else Color(0xFFF7F4FD),
                cardBgStart = neutralSurface,
                cardBgEnd = neutralSurface,
                cardBorder = neutralBorder,
                iconGradStart = Color(0xFF7E22CE),
                iconGradEnd = Color(0xFF6319A3)
            )
            "cyan" -> CategoryColorStyle(
                circleBg = if (isDark) Color(0xFF102B3B) else Color(0xFFEAF5FC),
                iconTint = if (isDark) Color(0xFF38BDF8) else Color(0xFF036094),
                chipBg = if (isDark) Color(0xFF0D2330) else Color(0xFFF2F9FD),
                cardBgStart = neutralSurface,
                cardBgEnd = neutralSurface,
                cardBorder = neutralBorder,
                iconGradStart = Color(0xFF0284C7),
                iconGradEnd = Color(0xFF0369A1)
            )
            "orange" -> CategoryColorStyle(
                circleBg = if (isDark) Color(0xFF2E1D10) else Color(0xFFFEF1E6),
                iconTint = if (isDark) Color(0xFFFB923C) else Color(0xFFB4430B),
                chipBg = if (isDark) Color(0xFF24170D) else Color(0xFFFFF6EE),
                cardBgStart = neutralSurface,
                cardBgEnd = neutralSurface,
                cardBorder = neutralBorder,
                iconGradStart = Color(0xFFD9531E),
                iconGradEnd = Color(0xFFB4430B)
            )
            "pink", "coral" -> CategoryColorStyle(
                circleBg = if (isDark) Color(0xFF331823) else Color(0xFFFDEEF3),
                iconTint = if (isDark) Color(0xFFFB7185) else Color(0xFFA9193A),
                chipBg = if (isDark) Color(0xFF28131C) else Color(0xFFFEF4F7),
                cardBgStart = neutralSurface,
                cardBgEnd = neutralSurface,
                cardBorder = neutralBorder,
                iconGradStart = Color(0xFFBE123C),
                iconGradEnd = Color(0xFF9F1239)
            )
            "red" -> CategoryColorStyle(
                circleBg = if (isDark) Color(0xFF361618) else Color(0xFFFDECEC),
                iconTint = if (isDark) Color(0xFFF87171) else Color(0xFFB32020),
                chipBg = if (isDark) Color(0xFF2A1113) else Color(0xFFFEF3F3),
                cardBgStart = neutralSurface,
                cardBgEnd = neutralSurface,
                cardBorder = neutralBorder,
                iconGradStart = Color(0xFFC62828),
                iconGradEnd = Color(0xFFB71C1C)
            )
            else -> CategoryColorStyle(
                circleBg = if (isDark) Color(0xFF15294A) else Color(0xFFEDF3FC),
                iconTint = if (isDark) Color(0xFF60A5FA) else Color(0xFF0F4C9E),
                chipBg = if (isDark) Color(0xFF11213B) else Color(0xFFF4F8FE),
                cardBgStart = neutralSurface,
                cardBgEnd = neutralSurface,
                cardBorder = neutralBorder,
                iconGradStart = Color(0xFF1356B8),
                iconGradEnd = Color(0xFF0A3D91)
            )
        }
    }
}

fun categoryIconByKey(iconKey: String): ImageVector = when (iconKey.lowercase()) {
    "business" -> Icons.Rounded.Business
    "balance" -> Icons.Rounded.Balance
    "apartment" -> Icons.Rounded.Apartment
    "verified", "verified_user" -> Icons.Rounded.VerifiedUser
    "groups", "citizen" -> Icons.Rounded.Groups
    "gavel" -> Icons.Rounded.Gavel
    "volunteer" -> Icons.Rounded.VolunteerActivism
    "museum" -> Icons.Rounded.Museum
    "handshake" -> Icons.Rounded.Handshake
    "menu_book" -> Icons.AutoMirrored.Rounded.MenuBook
    "account_balance" -> Icons.Rounded.AccountBalance
    "assignment" -> Icons.AutoMirrored.Rounded.Assignment
    "science" -> Icons.Rounded.Science
    "public" -> Icons.Rounded.Public
    "analytics" -> Icons.Rounded.Analytics
    "school" -> Icons.Rounded.School
    "health" -> Icons.Rounded.LocalHospital
    "agriculture" -> Icons.Rounded.Spa
    "transport" -> Icons.Rounded.DirectionsBus
    "energy" -> Icons.Rounded.Bolt
    "eco" -> Icons.Rounded.Park
    "emergency" -> Icons.Rounded.Emergency
    "fire" -> Icons.Rounded.LocalFireDepartment
    "security" -> Icons.Rounded.Security
    "shield" -> Icons.Rounded.Shield
    "location" -> Icons.Rounded.LocationOn
    "trending" -> Icons.AutoMirrored.Rounded.TrendingUp
    "star" -> Icons.Rounded.Star
    else -> Icons.Rounded.Apps
}

fun toBanglaDigits(number: Int): String {
    val raw = number.toString()
    val digits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return buildString(raw.length) {
        for (c in raw) {
            if (c in '0'..'9') append(digits[c - '0']) else append(c)
        }
    }
}

fun formatStatCount(count: Int, isBangla: Boolean, suffixPlus: Boolean = false): String {
    val formatted = if (isBangla) {
        if (count >= 1000) {
            val thousands = count / 1000
            val remainder = (count % 1000).toString().padStart(3, '0')
            "${toBanglaDigits(thousands)},${remainder.map { '০' + (it - '0') }.joinToString("")}"
        } else {
            toBanglaDigits(count)
        }
    } else {
        if (count >= 1000) {
            String.format(java.util.Locale.US, "%,d", count)
        } else {
            count.toString()
        }
    }
    return if (suffixPlus) "$formatted+" else formatted
}

@Composable
fun BangladeshDirectoryHeroBanner(
    isBangla: Boolean,
    totalPortalsCount: Int,
    onExploreAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val isDark = ext.isDark
    val bannerBg = remember(isDark) {
        Brush.horizontalGradient(
            colors = if (isDark) {
                listOf(Color(0xFF0A2454), Color(0xFF0D3373), Color(0xFF0D4D4A))
            } else {
                listOf(Color(0xFF0A3A84), Color(0xFF1152AD), Color(0xFF0E6251))
            }
        )
    }

    Card(
        onClick = onExploreAllClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0A3A84)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_featured_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(bannerBg)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_bd_govt_seal),
                            contentDescription = if (isBangla) "বাংলাদেশ সরকারি পোর্টাল" else "Bangladesh Portal",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = if (isBangla) "সরকারি সেবা ও তথ্য ডিরেক্টরি" else "Bangladesh Govt Service Directory",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 15.5.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isBangla) {
                            "বাহিনী, নাগরিক সেবা, মন্ত্রণালয়, ব্যাংক ও অফিসিয়াল পোর্টাল এক জায়গায়"
                        } else {
                            "Forces, citizen services, ministries, banks & official portals"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = Color.White.copy(alpha = 0.86f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Justify
                    )
                }

                Surface(
                    onClick = onExploreAllClick,
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("banner_explore_all_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isBangla) {
                                "${formatStatCount(totalPortalsCount, true, true)}"
                            } else {
                                "$totalPortalsCount+"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Normal,
                                fontSize = 11.5.sp
                            ),
                            color = Color(0xFF0A3A84),
                            maxLines = 1,
                            softWrap = false
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = if (isBangla) "সব দেখুন" else "Explore All",
                            tint = Color(0xFF0A3A84),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeSectionHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    colorKey: String = "blue",
    countText: String? = null,
    actionLabel: String? = null,
    actionTestTag: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val style = categoryColorStyle(colorKey)
    val headerIconBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.linearGradient(colors = listOf(style.iconGradStart, style.iconGradEnd))
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(headerIconBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 15.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!countText.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = style.circleBg,
                            border = BorderStroke(1.dp, style.iconTint.copy(alpha = 0.20f))
                        ) {
                            Text(
                                text = countText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 10.5.sp
                                ),
                                color = style.iconTint,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (actionLabel != null && onActionClick != null) {
            Surface(
                onClick = onActionClick,
                shape = RoundedCornerShape(50),
                color = style.chipBg,
                border = BorderStroke(1.dp, style.iconTint.copy(alpha = 0.25f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .let { base -> if (actionTestTag != null) base.testTag(actionTestTag) else base }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 11.5.sp
                        ),
                        color = style.iconTint,
                        maxLines = 1,
                        softWrap = false
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = style.iconTint,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryGridTileCard(
    title: String,
    subtitle: String? = null,
    countText: String? = null,
    icon: ImageVector,
    colorKey: String,
    onClick: () -> Unit,
    testTag: String,
    @DrawableRes iconRes: Int? = null,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val style = categoryColorStyle(colorKey)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val cardTint = if (ext.isDark) style.chipBg else style.circleBg.copy(alpha = 0.72f)
    val cardBgBrush = remember(cardTint, surfaceColor) {
        Brush.linearGradient(colors = listOf(cardTint, surfaceColor))
    }
    val iconBoxBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.linearGradient(colors = listOf(style.iconGradStart, style.iconGradEnd))
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(1.dp, style.iconTint.copy(alpha = if (ext.isDark) 0.30f else 0.22f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 70.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(cardBgBrush)
                .padding(horizontal = 11.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (iconRes != null) {
                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = Color.White,
                    border = BorderStroke(0.8.dp, style.iconTint.copy(alpha = 0.24f)),
                    modifier = Modifier.size(42.dp)
                ) {
                    Image(
                        painter = painterResource(id = iconRes),
                        contentDescription = title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(2.dp)
                            .testTag("${testTag}_img")
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(iconBoxBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.5.sp,
                        lineHeight = 16.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!countText.isNullOrBlank() || !subtitle.isNullOrBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (!countText.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = style.circleBg
                            ) {
                                Text(
                                    text = countText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 10.sp
                                    ),
                                    color = style.iconTint,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                )
                            }
                        }
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(style.circleBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = style.iconTint,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

private val STATUTORY_GOVT_NON_GOV_DOMAINS = listOf(
    "petrobangla.org.bd", "acc.org.bd", "nhrc.org.bd", "berc.org.bd",
    "lawcommissionbangladesh.org", "teletalk.com.bd", "biman-airlines.com",
    "gtcl.org.bd", "bapex.com.bd", "dwasa.org.bd", "idra.org.bd",
    "bmdc.org.bd", "pksf.org.bd", "sdfbd.org", "bb.org.bd",
    "sonalibank.com.bd", "janatabank-bd.com", "agranibank.org",
    "rupalibank.com.bd", "bdbl.com.bd", "basicbanklimited.com",
    "krishibank.org.bd", "rakub.org.bd", "probashibank.com.bd",
    "karmasangsthanbank.gov.bd", "ansarvdpbank.gov.bd", "bhl.com.bd",
    "grameenbank-bd.org", "icb.org.bd", "bsec.gov.bd", "mygov.bd"
)

private val NON_GOVT_ENTITY_CATEGORIES = setOf(
    "org_federation",
    "org_edu_institutions",
    "org_museum"
)

private val GOVT_ENTITY_CATEGORIES = setOf(
    "forces",
    "ministries",
    "divisions_districts",
    "city_corporations",
    "org_education_board",
    "org_banks_finance",
    "org_corporation",
    "org_commission",
    "org_authority",
    "org_department",
    "org_board",
    "org_bureau",
    "cat_essential",
    "cat_land",
    "cat_education",
    "cat_finance_tax",
    "cat_health",
    "cat_transport_jobs",
    "cat_ministries"
)

private val PRIVATE_BANK_CATEGORIES = setOf("private_conventional", "private_islamic")

fun isLikelyGovtEntity(url: String, categoryId: String): Boolean {
    val lowerUrl = url.lowercase()
    val lowerCat = categoryId.lowercase()
    if (lowerUrl.contains(".gov.bd") || lowerUrl.contains(".mil.bd")) return true
    if (STATUTORY_GOVT_NON_GOV_DOMAINS.any { lowerUrl.contains(it) }) return true
    if (lowerCat in NON_GOVT_ENTITY_CATEGORIES) return false
    if (lowerCat in GOVT_ENTITY_CATEGORIES) return true
    return false
}

fun isLikelyGovtEntity(item: com.example.model.HomeOrgItem): Boolean {
    if (item.bankCategory in PRIVATE_BANK_CATEGORIES || item.id == "bank_grameen") {
        return false
    }
    return isLikelyGovtEntity(item.url, item.categoryId)
}

@Composable
private fun OrganizationLogoFallbackBadge(
    isGovtEntity: Boolean,
    govtSealPath: String?,
    contentDescription: String,
    style: CategoryColorStyle,
    fallbackIcon: ImageVector,
    size: Dp
) {
    if (isGovtEntity) {
        com.example.ui.components.CustomOrBundledLogoImage(
            pathOrUrl = govtSealPath,
            fallbackRes = R.drawable.ic_bd_govt_seal,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .let { if (!govtSealPath.isNullOrBlank()) it.clip(CircleShape) else it }
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(10.dp))
                .background(style.circleBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = fallbackIcon,
                contentDescription = contentDescription,
                tint = style.iconTint,
                modifier = Modifier.size(size * 0.52f)
            )
        }
    }
}

@Composable
fun OrganizationLogoView(
    logoUrl: String,
    fallbackIcon: ImageVector,
    colorKey: String = "blue",
    contentDescription: String,
    size: Dp = 46.dp,
    isGovtEntity: Boolean = true,
    itemId: String = "",
    portalUrl: String = "",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val sizePx = remember(density, size) {
        with(density) { size.toPx().roundToInt().coerceAtLeast(64) }
    }
    val style = categoryColorStyle(colorKey)
    val govtSealPath = LocalCustomLogos.current.govtSealPath
    val bundledLogoRes = remember(itemId, portalUrl, logoUrl) {
        resolveBundledLogoRes(id = itemId, url = portalUrl, logoUrl = logoUrl)
    }
    val resolvedLogoUrl = remember(itemId, portalUrl, logoUrl, isGovtEntity, bundledLogoRes) {
        if (bundledLogoRes != null) {
            null
        } else {
            val cachedAsset = resolveCachedAssetLogoUri(id = itemId, url = portalUrl, logoUrl = logoUrl)
            if (!cachedAsset.isNullOrBlank()) {
                cachedAsset
            } else {
                val official = resolveOfficialLogoUrl(id = itemId, url = portalUrl, logoUrl = logoUrl)
                if (!official.isNullOrBlank()) {
                    official
                } else {
                    val normalized = normalizeOfficialLogoUrl(logoUrl)
                    if (normalized.isNotBlank() && !(isGovtEntity && isGenericFaviconUrl(normalized))) {
                        normalized
                    } else {
                        null
                    }
                }
            }
        }
    }
    val modelData: Any? = remember(resolvedLogoUrl) {
        val trimmed = resolvedLogoUrl?.trim().orEmpty()
        when {
            trimmed.isBlank() -> null
            trimmed.startsWith("http://", true) ||
                trimmed.startsWith("https://", true) ||
                trimmed.startsWith("file:///android_asset/", true) -> trimmed
            trimmed.startsWith("data:image", true) && trimmed.contains("base64,") -> {
                runCatching {
                    android.util.Base64.decode(trimmed.substringAfter("base64,"), android.util.Base64.DEFAULT)
                }.getOrNull()
            }
            else -> File(trimmed)
        }
    }
    val imageRequest = remember(context, modelData, sizePx) {
        if (modelData == null) {
            null
        } else {
            ImageRequest.Builder(context)
                .data(modelData)
                .size(sizePx, sizePx)
                .apply {
                    if (modelData is String &&
                        (modelData.startsWith("http://", true) || modelData.startsWith("https://", true))
                    ) {
                        addHeader(
                            "User-Agent",
                            "SmartSebaBD/1.0 (https://bangladesh.gov.bd; Android)"
                        )
                    }
                }
                .crossfade(false)
                .build()
        }
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = when {
            bundledLogoRes != null || modelData != null -> Color.White
            isGovtEntity -> style.circleBg
            else -> Color.Transparent
        },
        border = BorderStroke(1.dp, style.cardBorder),
        modifier = modifier.size(size)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    when {
                        !isGovtEntity && bundledLogoRes == null && modelData == null -> 0.dp
                        size >= 40.dp -> 5.dp
                        else -> 4.dp
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                bundledLogoRes != null -> {
                    Image(
                        painter = painterResource(id = bundledLogoRes),
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                imageRequest != null -> {
                    SubcomposeAsyncImage(
                        model = imageRequest,
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Fit,
                        loading = {
                            OrganizationLogoFallbackBadge(
                                isGovtEntity = isGovtEntity,
                                govtSealPath = govtSealPath,
                                contentDescription = contentDescription,
                                style = style,
                                fallbackIcon = fallbackIcon,
                                size = size
                            )
                        },
                        error = {
                            OrganizationLogoFallbackBadge(
                                isGovtEntity = isGovtEntity,
                                govtSealPath = govtSealPath,
                                contentDescription = contentDescription,
                                style = style,
                                fallbackIcon = fallbackIcon,
                                size = size
                            )
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    OrganizationLogoFallbackBadge(
                        isGovtEntity = isGovtEntity,
                        govtSealPath = govtSealPath,
                        contentDescription = contentDescription,
                        style = style,
                        fallbackIcon = fallbackIcon,
                        size = size
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun HomeOrgListCard(
    item: HomeOrgItem,
    isBangla: Boolean,
    isPinned: Boolean,
    colorKey: String = "blue",
    fallbackIcon: ImageVector = Icons.Rounded.Public,
    isGovtEntity: Boolean = isLikelyGovtEntity(item),
    onTogglePin: () -> Unit,
    onOpenPortal: () -> Unit,
    modifier: Modifier = Modifier,
    logoItemIdOverride: String? = null
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    val style = categoryColorStyle(colorKey)
    val title = if (isBangla) item.nameBn else item.nameEn
    val subtitle = if (isBangla) item.descBn else item.descEn

    val borderTint = if (isPinned) {
        ext.amberText.copy(alpha = 0.65f)
    } else {
        style.iconTint.copy(alpha = if (ext.isDark) 0.28f else 0.18f)
    }
    val surfaceColor = MaterialTheme.colorScheme.surface
    val cardWash = if (ext.isDark) style.chipBg.copy(alpha = 0.55f) else style.chipBg
    val cardWashBrush = remember(cardWash, surfaceColor) {
        Brush.verticalGradient(colors = listOf(cardWash, surfaceColor))
    }
    val accentBarBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.horizontalGradient(colors = listOf(style.iconGradStart, style.iconGradEnd))
    }

    Surface(
        shape = RoundedCornerShape(15.dp),
        color = surfaceColor,
        border = BorderStroke(if (isPinned) 1.5.dp else 1.dp, borderTint),
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .combinedClickable(
                onClick = onOpenPortal,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePin()
                }
            )
            .testTag("org_card_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardWashBrush)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(accentBarBrush)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                OrganizationLogoView(
                    logoUrl = item.logoUrl,
                    fallbackIcon = fallbackIcon,
                    colorKey = colorKey,
                    contentDescription = title,
                    size = 44.dp,
                    isGovtEntity = isGovtEntity,
                    itemId = logoItemIdOverride ?: item.id,
                    portalUrl = if (logoItemIdOverride != null) "" else item.url
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    val altName = if (isBangla) item.nameEn else item.nameBn
                    if (altName.isNotBlank() && altName != title) {
                        Text(
                            text = altName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (subtitle.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Justify
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isGovtEntity) ext.softMintBg else style.circleBg,
                    modifier = Modifier.testTag("official_badge_${item.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = if (isGovtEntity) ext.verifiedText else style.iconTint,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = if (isBangla) "অফিসিয়াল ওয়েবসাইট" else "Official Website",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Normal,
                                fontSize = 10.5.sp
                            ),
                            color = if (isGovtEntity) ext.verifiedText else style.iconTint,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                if (item.hotline.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ext.emergencyBg
                    ) {
                        Text(
                            text = if (isBangla) "হটলাইন: ${item.hotline}" else "Hotline: ${item.hotline}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Normal,
                                fontSize = 10.5.sp
                            ),
                            color = ext.emergencyAccent,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = style.cardBorder.copy(alpha = 0.7f), thickness = 0.6.dp)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.domainDisplay,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = ext.verifiedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = onTogglePin,
                        shape = RoundedCornerShape(8.dp),
                        color = if (isPinned) ext.amberBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = BorderStroke(
                            1.dp,
                            if (isPinned) ext.amberText.copy(alpha = 0.45f) else style.cardBorder
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("pin_btn_${item.id}")
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPinned) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                contentDescription = if (isPinned) "Unpin" else "Pin",
                                tint = if (isPinned) ext.amberText else ext.textMuted,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenPortal,
                        shape = RoundedCornerShape(8.dp),
                        color = style.iconGradEnd,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("org_open_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isBangla) "খুলুন" else "Open",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = Color.White,
                                maxLines = 1
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = if (isBangla) "$title খুলুন" else "Open $title",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BankShowcaseGridCard(
    item: HomeOrgItem,
    isBangla: Boolean,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onOpenPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    val style = categoryColorStyle("blue")
    val title = if (isBangla) item.nameBn else item.nameEn

    val surfaceColor = MaterialTheme.colorScheme.surface
    val cardWash = if (ext.isDark) style.chipBg.copy(alpha = 0.55f) else style.chipBg
    val cardBgBrush = remember(cardWash, surfaceColor) {
        Brush.verticalGradient(colors = listOf(cardWash, surfaceColor))
    }

    Surface(
        shape = RoundedCornerShape(15.dp),
        color = surfaceColor,
        border = BorderStroke(
            if (isPinned) 1.5.dp else 1.dp,
            if (isPinned) ext.amberText.copy(alpha = 0.65f) else style.iconTint.copy(alpha = if (ext.isDark) 0.28f else 0.20f)
        ),
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .combinedClickable(
                onClick = onOpenPortal,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePin()
                }
            )
            .testTag("bank_card_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(cardBgBrush)
                .padding(11.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    OrganizationLogoView(
                        logoUrl = item.logoUrl,
                        fallbackIcon = Icons.Rounded.AccountBalance,
                        colorKey = "blue",
                        contentDescription = title,
                        size = 40.dp,
                        isGovtEntity = true,
                        itemId = item.id,
                        portalUrl = item.url
                    )

                    IconButton(
                        onClick = onTogglePin,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("pin_btn_${item.id}")
                    ) {
                        Icon(
                            imageVector = if (isPinned) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                            contentDescription = if (isPinned) "Unpin" else "Pin",
                            tint = if (isPinned) ext.amberText else ext.textMuted,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.5.sp,
                        lineHeight = 16.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = item.domainDisplay,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp
                    ),
                    color = ext.verifiedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                onClick = onOpenPortal,
                shape = RoundedCornerShape(8.dp),
                color = ext.softMintBg,
                border = BorderStroke(0.8.dp, style.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bank_open_${item.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isBangla) "ভিজিট করুন" else "Visit",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                        color = ext.brandPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = ext.brandPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PinnedHomeShortcutCard(
    entry: PinnedServiceEntry,
    index: Int,
    totalCount: Int,
    isBangla: Boolean,
    onOpen: () -> Unit,
    onUnpin: () -> Unit,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val title = if (isBangla) entry.titleBn else entry.titleEn
    val subtitle = if (isBangla) entry.subtitleBn else entry.subtitleEn

    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.brandPrimary.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("pinned_home_card_${entry.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OrganizationLogoView(
                    logoUrl = entry.logoUrl,
                    fallbackIcon = categoryIconByKey(entry.iconKey),
                    colorKey = entry.colorKey,
                    contentDescription = title,
                    size = 36.dp,
                    itemId = entry.id,
                    portalUrl = entry.url
                )
                IconButton(
                    onClick = onUnpin,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("unpin_home_${entry.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = if (isBangla) "পিন সরান" else "Unpin",
                        tint = ext.amberText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.5.sp,
                    lineHeight = 16.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (totalCount > 1) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onMoveLeft,
                        enabled = index > 0,
                        shape = RoundedCornerShape(8.dp),
                        color = if (index > 0) ext.softMintBg else Color.Transparent,
                        modifier = Modifier
                            .size(30.dp)
                            .testTag("move_left_${entry.id}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Move Left",
                                tint = if (index > 0) ext.brandPrimary else ext.textMuted.copy(alpha = 0.35f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = onMoveRight,
                        enabled = index < totalCount - 1,
                        shape = RoundedCornerShape(8.dp),
                        color = if (index < totalCount - 1) ext.softMintBg else Color.Transparent,
                        modifier = Modifier
                            .size(30.dp)
                            .testTag("move_right_${entry.id}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Move Right",
                                tint = if (index < totalCount - 1) ext.brandPrimary else ext.textMuted.copy(alpha = 0.35f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
