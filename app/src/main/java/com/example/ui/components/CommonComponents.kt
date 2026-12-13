package com.example.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalPhone
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPhone
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.LocalPostOffice
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Vaccines
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.CitizenTip
import com.example.model.GovWebsite
import com.example.model.RelatedServiceItem
import com.example.model.SearchSuggestion
import com.example.model.SearchSuggestionTarget
import com.example.ui.theme.LocalGovBdColors
import java.io.File
import kotlin.math.roundToInt

enum class MainTab {
    HOME,
    CITIZEN_SERVICES,
    OTHER,
    PRIVATE,
    HELPLINES
}

data class CustomLogoPaths(
    val appLogoPath: String? = null,
    val govtSealPath: String? = null
)

val LocalCustomLogos = compositionLocalOf { CustomLogoPaths() }

@Composable
fun rememberCustomBitmap(path: String?): ImageBitmap? {
    return remember(path) {
        val trimmed = path?.trim().orEmpty()
        if (trimmed.isBlank() || trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) {
            null
        } else if (trimmed.startsWith("data:image", ignoreCase = true) && trimmed.contains("base64,")) {
            runCatching {
                val b64 = trimmed.substringAfter("base64,")
                val bytes = Base64.decode(b64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }.getOrNull()
        } else {
            runCatching {
                val file = File(trimmed)
                if (file.exists() && file.length() > 0L) {
                    BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                } else {
                    null
                }
            }.getOrNull()
        }
    }
}

@Composable
fun CustomOrBundledLogoImage(
    pathOrUrl: String?,
    @DrawableRes fallbackRes: Int,
    contentDescription: String,
    contentScale: ContentScale = ContentScale.Fit,
    modifier: Modifier = Modifier
) {
    val trimmed = pathOrUrl?.trim().orEmpty()
    val customBitmap = rememberCustomBitmap(trimmed)
    when {
        customBitmap != null -> Image(
            bitmap = customBitmap,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
        trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true) -> AsyncImage(
            model = trimmed,
            contentDescription = contentDescription,
            contentScale = contentScale,
            error = painterResource(id = fallbackRes),
            placeholder = painterResource(id = fallbackRes),
            modifier = modifier
        )
        else -> Image(
            painter = painterResource(id = fallbackRes),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

/**
 * Official Bangladesh Government Seal Logo displayed across all directory website cards
 * and Bangladesh branding sections. Supports admin-customized seal image.
 */
@Composable
fun BdGovtLogoEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 46.dp
) {
    val ext = LocalGovBdColors.current
    val sealPath = LocalCustomLogos.current.govtSealPath
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ext.softMintBg,
        border = BorderStroke(0.8.dp, ext.cardBorder),
        modifier = modifier.size(size)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding((size.value * 0.1f).dp),
            contentAlignment = Alignment.Center
        ) {
            CustomOrBundledLogoImage(
                pathOrUrl = sealPath,
                fallbackRes = R.drawable.ic_bd_govt_seal,
                contentDescription = "Government of Bangladesh Seal",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .let { if (!sealPath.isNullOrBlank()) it.clip(CircleShape) else it }
            )
        }
    }
}

/**
 * Renders the unified Bangladesh Government Seal logo or a bundled official City Corp / Bank logo.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun PortalLogoView(
    hasOwnLogo: Boolean,
    logoType: String,
    siteId: String,
    categoryId: String,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    url: String = ""
) {
    OrganizationLogoView(
        logoUrl = "",
        fallbackIcon = Icons.Rounded.Public,
        colorKey = "blue",
        contentDescription = "Government Portal Logo",
        size = size,
        isGovtEntity = true,
        itemId = siteId,
        portalUrl = url,
        modifier = modifier
    )
}

@Composable
fun GovBdEmblemBadge(modifier: Modifier = Modifier) {
    val ext = LocalGovBdColors.current
    val appLogoPath = LocalCustomLogos.current.appLogoPath
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ext.headerStart,
        shadowElevation = 3.dp,
        border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.45f)),
        modifier = modifier
            .size(42.dp)
            .testTag("header_app_icon")
    ) {
        CustomOrBundledLogoImage(
            pathOrUrl = appLogoPath,
            fallbackRes = R.drawable.ic_govbd_app_logo,
            contentDescription = "Smart Seba BD Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun GovBdTopAppBar(
    isBangla: Boolean,
    pinnedCount: Int = 0,
    onSearchClick: () -> Unit,
    onOpenSaved: () -> Unit = {},
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    appTitle: String = "Smart Seba BD",
    appTagline: String = if (isBangla) "সকল সরকারি সেবা, হাতের মুঠোয়" else "All Govt Services at Your Fingertips"
) {
    val ext = LocalGovBdColors.current
    val headerBrush = remember(ext.headerStart, ext.headerMid, ext.headerEnd) {
        Brush.linearGradient(
            colors = listOf(
                ext.headerStart,
                ext.headerMid,
                ext.headerEnd
            ),
            start = Offset.Zero,
            end = Offset(1200f, 320f)
        )
    }
    val bottomLineBrush = remember(ext.yellowAccent) {
        Brush.horizontalGradient(
            colors = listOf(
                ext.yellowAccent.copy(alpha = 0.65f),
                Color.White.copy(alpha = 0.25f),
                Color(0xFF34D399).copy(alpha = 0.65f)
            )
        )
    }
    Surface(
        shape = RoundedCornerShape(0.dp),
        color = Color.Transparent,
        shadowElevation = 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("curved_blue_top_header")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerBrush)
                .drawBehind {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.07f),
                        radius = size.height * 0.85f,
                        center = Offset(size.width * 0.90f, size.height * 0.15f)
                    )
                    drawCircle(
                        color = ext.yellowAccent.copy(alpha = 0.09f),
                        radius = size.height * 0.42f,
                        center = Offset(size.width * 0.72f, size.height * 0.95f)
                    )
                    drawCircle(
                        color = Color(0xFF34D399).copy(alpha = 0.10f),
                        radius = size.height * 0.55f,
                        center = Offset(size.width * 0.12f, size.height * 0.92f)
                    )
                }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GovBdEmblemBadge()
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(30.dp)
                            .background(Color.White.copy(alpha = 0.36f))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        val annotatedTitle = buildAnnotatedString {
                            val sebaIdx = appTitle.indexOf("Seba")
                            if (sebaIdx >= 0) {
                                append(appTitle.substring(0, sebaIdx))
                                withStyle(SpanStyle(color = ext.yellowAccent)) {
                                    append("Seba")
                                }
                                append(appTitle.substring(sebaIdx + 4))
                            } else {
                                append(appTitle)
                            }
                        }
                        Text(
                            text = annotatedTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Normal,
                                fontSize = 17.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = appTagline,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        // Quick Search Focus Button
                        TopHeaderCircleButton(
                            icon = Icons.Rounded.Search,
                            contentDescription = if (isBangla) "খুঁজুন" else "Search",
                            onClick = onSearchClick,
                            testTag = "top_search_button"
                        )

                        // Saved / Pinned Portals Button
                        TopHeaderCircleButton(
                            icon = Icons.Rounded.Bookmark,
                            contentDescription = if (isBangla) "সংরক্ষিত ও পিন করা" else "Saved Portals",
                            badgeCount = pinnedCount,
                            onClick = onOpenSaved,
                            testTag = "top_saved_button"
                        )

                        // Settings Button
                        TopHeaderCircleButton(
                            icon = Icons.Rounded.Settings,
                            contentDescription = if (isBangla) "সেটিংস" else "Settings",
                            onClick = onOpenSettings,
                            testTag = "top_settings_button"
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(bottomLineBrush)
            )
        }
    }
}

@Composable
private fun TopHeaderCircleButton(
    icon: ImageVector,
    contentDescription: String,
    badgeCount: Int = 0,
    onClick: () -> Unit,
    testTag: String
) {
    val ext = LocalGovBdColors.current
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.16f),
            border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.28f)),
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        if (badgeCount > 0) {
            Surface(
                shape = RoundedCornerShape(50),
                color = ext.yellowAccent,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp, end = 4.dp)
            ) {
                Text(
                    text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = Color(0xFF0A2458),
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 0.5.dp)
                )
            }
        }
    }
}

private fun vectorFromSvgPath(
    name: String,
    pathData: String,
    fillColor: Color = Color.Black,
    isStroke: Boolean = false,
    strokeWidth: Float = 2f
): ImageVector {
    val nodes = PathParser().parsePathString(pathData).toNodes()
    return ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            pathData = nodes,
            fill = if (isStroke) null else SolidColor(fillColor),
            stroke = if (isStroke) SolidColor(fillColor) else null,
            strokeLineWidth = if (isStroke) strokeWidth else 0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
    }.build()
}

private fun helplineWaveIcon(): ImageVector {
    val phonePath = PathParser().parsePathString(
        "M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72c.127.96.361 1.903.7 2.81a2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45c.907.339 1.85.573 2.81.7A2 2 0 0 1 22 16.92z"
    ).toNodes()
    val waveOuter = PathParser().parsePathString("M14.5 4.2a5.3 5.3 0 0 1 5.3 5.3").toNodes()
    val waveInner = PathParser().parsePathString("M14.5 7.7a1.8 1.8 0 0 1 1.8 1.8").toNodes()
    return ImageVector.Builder(
        name = "HelplineWave",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            pathData = phonePath,
            fill = SolidColor(Color.Black),
            stroke = null
        )
        listOf(waveOuter, waveInner).forEach { nodes ->
            addPath(
                pathData = nodes,
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.15f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            )
        }
    }.build()
}

@Composable
private fun rememberBottomNavIcons(): Map<MainTab, ImageVector> = remember {
    mapOf(
        MainTab.HOME to vectorFromSvgPath(
            name = "NavHome",
            pathData = "M11.37 2.46a1 1 0 0 1 1.26 0l8.5 7.08A1 1 0 0 1 21.5 10.3V20a2 2 0 0 1-2 2h-4.75a.75.75 0 0 1-.75-.75v-5.5a2 2 0 0 0-4 0v5.5a.75.75 0 0 1-.75.75H4.5a2 2 0 0 1-2-2v-9.7a1 1 0 0 1 .37-.76l8.5-7.08z"
        ),
        MainTab.CITIZEN_SERVICES to vectorFromSvgPath(
            name = "NavGovt",
            pathData = "M12 2.5L3 7.2v1.8h18V7.2L12 2.5zM5 10.5v7h2.5v-7H5zm5.75 0v7h2.5v-7h-2.5zm5.75 0v7H19v-7h-2.5zM3 19v2h18v-2H3z"
        ),
        MainTab.OTHER to Icons.Rounded.Apps,
        MainTab.PRIVATE to vectorFromSvgPath(
            name = "NavPrivate",
            pathData = "M6 3a2 2 0 0 0-2 2v16h6v-3.5a1.5 1.5 0 0 1 1.5-1.5h1a1.5 1.5 0 0 1 1.5 1.5V21h6V5a2 2 0 0 0-2-2H6zm2.5 4h2v2h-2V7zm5 0h2v2h-2V7zm-5 4h2v2h-2v-2zm5 0h2v2h-2v-2z"
        ),
        MainTab.HELPLINES to helplineWaveIcon()
    )
}

@Composable
private fun AllServicesGridIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(24.dp)) {
        val unit = size.width / 24f
        val stroke = Stroke(
            width = 2.2f * unit,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        val radius = CornerRadius(1.5f * unit, 1.5f * unit)
        val rectSize = Size(6.5f * unit, 6.5f * unit)
        drawRoundRect(color = tint, topLeft = Offset(4f * unit, 4f * unit), size = rectSize, cornerRadius = radius, style = stroke)
        drawRoundRect(color = tint, topLeft = Offset(13.5f * unit, 4f * unit), size = rectSize, cornerRadius = radius, style = stroke)
        drawRoundRect(color = tint, topLeft = Offset(4f * unit, 13.5f * unit), size = rectSize, cornerRadius = radius, style = stroke)
        drawRoundRect(color = tint, topLeft = Offset(13.5f * unit, 13.5f * unit), size = rectSize, cornerRadius = radius, style = stroke)
    }
}

private data class BottomNavSpec(
    val tab: MainTab,
    val labelBn: String,
    val labelEn: String
)

private val BOTTOM_NAV_SPECS = listOf(
    BottomNavSpec(MainTab.HOME, "হোম", "Home"),
    BottomNavSpec(MainTab.CITIZEN_SERVICES, "সরকারি", "Govt"),
    BottomNavSpec(MainTab.OTHER, "সকল সেবা", "All Services"),
    BottomNavSpec(MainTab.PRIVATE, "বেসরকারি", "Private"),
    BottomNavSpec(MainTab.HELPLINES, "হেল্পলাইন", "Helplines")
)

@Composable
fun GovBdBottomBar(
    currentTab: MainTab,
    isBangla: Boolean,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val navIcons = rememberBottomNavIcons()
    val outerBg = MaterialTheme.colorScheme.background
    val barBg = if (ext.isDark) Color(0xFF0F172A) else Color.White
    val barBorderColor = if (ext.isDark) {
        Color(0xFF334155).copy(alpha = 0.72f)
    } else {
        Color(0xFF0F172A).copy(alpha = 0.08f)
    }
    val activeColor = if (ext.isDark) Color(0xFF34D399) else Color(0xFF047857)
    val activePillBg = if (ext.isDark) Color(0xFF064E3B).copy(alpha = 0.55f) else Color(0xFFD1FAE5).copy(alpha = 0.78f)
    val inactiveColor = if (ext.isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val centerIdleLabelColor = if (ext.isDark) MaterialTheme.colorScheme.onSurface else Color(0xFF1E293B)

    val dockBrush = remember(ext.isDark) {
        Brush.verticalGradient(
            colors = if (ext.isDark) {
                listOf(
                    Color(0xFF1E293B).copy(alpha = 0.55f),
                    Color(0xFF0F172A)
                )
            } else {
                listOf(
                    Color(0xFFFFFFFF),
                    Color(0xFFF8FAFC)
                )
            }
        )
    }
    val fabSelectedBrush = remember {
        Brush.linearGradient(colors = listOf(Color(0xFF10B981), Color(0xFF047857)))
    }
    val fabIdleBrush = remember {
        Brush.linearGradient(colors = listOf(Color(0xFF098B61), Color(0xFF046847)))
    }

    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .background(outerBg)
            .navigationBarsPadding()
            .testTag("gov_bd_bottom_bar")
    ) {
        val isWide = maxWidth >= 600.dp
        val barHeight = if (isWide) 64.dp else 62.dp
        val fabOverhang = if (isWide) 14.dp else 18.dp
        val totalHeight = barHeight + fabOverhang
        val barShape = RoundedCornerShape(if (isWide) 32.dp else 26.dp)

        Box(
            modifier = Modifier
                .then(if (isWide) Modifier.widthIn(max = 720.dp) else Modifier)
                .fillMaxWidth()
                .padding(
                    start = if (isWide) 24.dp else 10.dp,
                    end = if (isWide) 24.dp else 10.dp,
                    bottom = if (isWide) 10.dp else 6.dp
                )
                .height(totalHeight)
        ) {
            // Elevated glass-like floating dock card
            Surface(
                shape = barShape,
                color = barBg,
                border = BorderStroke(1.dp, barBorderColor),
                shadowElevation = if (ext.isDark) 10.dp else 12.dp,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(barHeight)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(dockBrush)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (isWide) 14.dp else 6.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(if (isWide) 6.dp else 2.dp)
            ) {
                BOTTOM_NAV_SPECS.forEach { spec ->
                    val label = if (isBangla) spec.labelBn else spec.labelEn
                    val isSelected = currentTab == spec.tab
                    val itemInteraction = remember { MutableInteractionSource() }

                    if (spec.tab == MainTab.OTHER) {
                        val fabColor by animateColorAsState(
                            targetValue = if (isSelected) activeColor else centerIdleLabelColor,
                            animationSpec = tween(220),
                            label = "center_label_color"
                        )
                        val fabScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.06f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "center_fab_scale"
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier
                                .weight(if (isWide) 1.15f else 1f)
                                .fillMaxHeight()
                                .clickable(
                                    interactionSource = itemInteraction,
                                    indication = null,
                                    role = Role.Tab,
                                    onClick = { onSelectTab(spec.tab) }
                                )
                                .semantics { selected = isSelected }
                                .padding(bottom = if (isWide) 8.dp else 7.dp)
                                .testTag("bottom_tab_${spec.tab.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(if (isWide) 54.dp else 52.dp)
                                    .graphicsLayer {
                                        scaleX = fabScale
                                        scaleY = fabScale
                                    }
                                    .shadow(
                                        elevation = if (isSelected) 14.dp else 8.dp,
                                        shape = CircleShape,
                                        ambientColor = Color(0xFF057A55).copy(alpha = if (isSelected) 0.55f else 0.35f),
                                        spotColor = Color(0xFF057A55).copy(alpha = if (isSelected) 0.55f else 0.35f)
                                    )
                                    .clip(CircleShape)
                                    .background(outerBg)
                                    .padding(3.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) fabSelectedBrush else fabIdleBrush)
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(
                                                width = 1.5.dp,
                                                color = Color.White.copy(alpha = 0.6f),
                                                shape = CircleShape
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                            ) {
                                AllServicesGridIcon(tint = Color.White, modifier = Modifier.size(21.dp))
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = if (isWide) 11.5.sp else 11.sp,
                                    lineHeight = 14.sp,
                                    fontWeight = FontWeight.Normal,
                                    letterSpacing = (-0.01).sp
                                ),
                                color = fabColor,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        val isHelpline = spec.tab == MainTab.HELPLINES
                        val targetTint = when {
                            isHelpline && isSelected -> ext.emergencyAccent
                            isHelpline -> ext.emergencyAccent.copy(alpha = 0.88f)
                            isSelected -> activeColor
                            else -> inactiveColor
                        }
                        val targetPillBg = when {
                            isHelpline && isSelected -> ext.emergencyBg
                            isHelpline -> ext.emergencyBg.copy(alpha = if (ext.isDark) 0.45f else 0.72f)
                            isSelected -> activePillBg
                            else -> Color.Transparent
                        }
                        val targetBorderColor = when {
                            isHelpline && isSelected -> ext.emergencyAccent.copy(alpha = 0.65f)
                            isHelpline -> ext.emergencyBorder.copy(alpha = if (ext.isDark) 0.7f else 0.85f)
                            isSelected && isWide -> activeColor.copy(alpha = 0.25f)
                            else -> Color.Transparent
                        }

                        val tint by animateColorAsState(
                            targetValue = targetTint,
                            animationSpec = tween(220),
                            label = "tab_tint_${spec.tab.name}"
                        )
                        val pillBg by animateColorAsState(
                            targetValue = targetPillBg,
                            animationSpec = tween(220),
                            label = "tab_pill_${spec.tab.name}"
                        )
                        val pillBorderColor by animateColorAsState(
                            targetValue = targetBorderColor,
                            animationSpec = tween(220),
                            label = "tab_border_${spec.tab.name}"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.07f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "tab_scale_${spec.tab.name}"
                        )
                        val iconLiftPx by animateDpAsState(
                            targetValue = if (isSelected && !isWide) (-1).dp else 0.dp,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "tab_lift_${spec.tab.name}"
                        )

                        if (isWide) {
                            // Roomy desktop/tablet horizontal pill dock item
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(barHeight)
                                    .padding(vertical = 8.dp, horizontal = 2.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(pillBg)
                                    .then(
                                        if (isHelpline || isSelected) {
                                            Modifier.border(
                                                width = if (isHelpline && isSelected) 1.2.dp else 1.dp,
                                                color = pillBorderColor,
                                                shape = RoundedCornerShape(50)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable(
                                        interactionSource = itemInteraction,
                                        indication = null,
                                        role = Role.Tab,
                                        onClick = { onSelectTab(spec.tab) }
                                    )
                                    .semantics { selected = isSelected }
                                    .testTag("bottom_tab_${spec.tab.name.lowercase()}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = navIcons.getValue(spec.tab),
                                        contentDescription = label,
                                        tint = tint,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .graphicsLayer {
                                                scaleX = iconScale
                                                scaleY = iconScale
                                            }
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 12.5.sp,
                                            lineHeight = 16.sp,
                                            fontWeight = FontWeight.Normal
                                        ),
                                        color = tint,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (isHelpline) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(ext.emergencyAccent)
                                        )
                                    }
                                }
                            }
                        } else {
                            // Crisp mobile dock item with active capsule pill behind icon
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(barHeight)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable(
                                        interactionSource = itemInteraction,
                                        indication = null,
                                        role = Role.Tab,
                                        onClick = { onSelectTab(spec.tab) }
                                    )
                                    .semantics { selected = isSelected }
                                    .padding(horizontal = 2.dp, vertical = 5.dp)
                                    .testTag("bottom_tab_${spec.tab.name.lowercase()}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(
                                            width = if (isHelpline) 50.dp else 46.dp,
                                            height = if (isHelpline) 28.dp else 27.dp
                                        )
                                        .offset { IntOffset(0, iconLiftPx.roundToPx()) }
                                        .clip(RoundedCornerShape(50))
                                        .background(pillBg)
                                        .then(
                                            if (isHelpline) {
                                                Modifier.border(
                                                    width = if (isSelected) 1.2.dp else 0.9.dp,
                                                    color = pillBorderColor,
                                                    shape = RoundedCornerShape(50)
                                                )
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        }
                                ) {
                                    Icon(
                                        imageVector = navIcons.getValue(spec.tab),
                                        contentDescription = label,
                                        tint = tint,
                                        modifier = Modifier.size(if (isHelpline) 19.dp else 20.dp)
                                    )
                                    if (isHelpline) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(top = 5.dp, end = 6.dp)
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(ext.emergencyAccent)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        lineHeight = 14.sp,
                                        fontWeight = FontWeight.Normal,
                                        letterSpacing = (-0.01).sp
                                    ),
                                    color = tint,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GovBdNavRail(
    currentTab: MainTab,
    isBangla: Boolean,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val navIcons = rememberBottomNavIcons()
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        BOTTOM_NAV_SPECS.forEach { spec ->
            val selected = currentTab == spec.tab
            val label = if (isBangla) spec.labelBn else spec.labelEn
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(spec.tab) },
                modifier = Modifier.testTag("rail_tab_${spec.tab.name.lowercase()}"),
                icon = {
                    if (spec.tab == MainTab.OTHER) {
                        AllServicesGridIcon(
                            tint = if (selected) {
                                if (ext.isDark) ext.brandOnPrimary else Color.White
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    } else {
                        Icon(
                            imageVector = navIcons.getValue(spec.tab),
                            contentDescription = label
                        )
                    }
                },
                label = {
                    Text(
                        text = label,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = if (ext.isDark) ext.brandOnPrimary else Color.White,
                    selectedTextColor = ext.brandPrimary,
                    indicatorColor = ext.brandPrimary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
fun SearchPillBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    trailingIcon: (@Composable () -> Unit)? = null,
    onFocusChanged: ((Boolean) -> Unit)? = null,
    onSearchSubmit: (() -> Unit)? = null,
    externalFocusRequester: FocusRequester? = null,
    testTag: String = "search_input"
) {
    val ext = LocalGovBdColors.current
    val focusManager = LocalFocusManager.current
    val internalFocusRequester = remember { FocusRequester() }
    val focusRequester = externalFocusRequester ?: internalFocusRequester
    val barInteractionSource = remember { MutableInteractionSource() }
    var isFocused by remember { mutableStateOf(false) }
    val animatedBorderColor by animateColorAsState(
        targetValue = if (isFocused) ext.brandPrimary else ext.cardBorder,
        animationSpec = tween(180),
        label = "pill_search_border"
    )

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (isFocused) 1.5.dp else 1.dp, animatedBorderColor),
        shadowElevation = if (ext.isDark) 0.dp else 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clickable(
                interactionSource = barInteractionSource,
                indication = null
            ) {
                focusRequester.requestFocus()
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = ext.softMintBg,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = ext.brandPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(ext.brandPrimary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            onSearchSubmit?.invoke()
                            focusManager.clearFocus()
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged {
                            isFocused = it.isFocused
                            onFocusChanged?.invoke(it.isFocused)
                        }
                        .testTag(testTag)
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.testTag("${testTag}_clear")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ext.cardBorder.copy(alpha = 0.45f),
                        modifier = Modifier.size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            } else if (trailingIcon != null) {
                trailingIcon()
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecentSearchesPanel(
    recentSearches: List<String>,
    isBangla: Boolean,
    onSelectQuery: (String) -> Unit,
    onRemoveQuery: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (recentSearches.isEmpty()) return
    val ext = LocalGovBdColors.current

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("recent_searches_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = ext.brandPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isBangla) "সাম্প্রতিক সার্চ" else "Recent Searches",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("recent_searches_title")
                    )
                }
                Text(
                    text = if (isBangla) "সব মুছুন" else "Clear",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                    color = ext.emergencyAccent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onClearAll)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("clear_recent_searches_btn")
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                recentSearches.forEachIndexed { index, query ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ext.softMintBg,
                        border = BorderStroke(1.dp, ext.cardBorder)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clickable { onSelectQuery(query) }
                                    .padding(start = 10.dp, end = 6.dp, top = 7.dp, bottom = 7.dp)
                                    .testTag("recent_search_chip_$index")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    tint = ext.brandPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = query,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .clickable { onRemoveQuery(query) }
                                    .testTag("remove_recent_search_$index")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = if (isBangla) "মুছুন $query" else "Remove $query",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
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

private fun suggestionVisualSpec(item: SearchSuggestion): Pair<ImageVector, String> {
    val badgeLower = item.badge.lowercase()
    return when (item.target) {
        is SearchSuggestionTarget.OpenHelpline -> Icons.Rounded.LocalPhone to "red"
        is SearchSuggestionTarget.OpenAdminLocation -> Icons.Rounded.LocationOn to "teal"
        is SearchSuggestionTarget.OpenCategory -> when {
            item.id.contains("school") -> Icons.Rounded.School to "indigo"
            item.id.contains("hosp") -> Icons.Rounded.LocalHospital to "pink"
            item.id.contains("thana") -> Icons.Rounded.LocalPolice to "cyan"
            else -> Icons.Rounded.Apps to "blue"
        }
        else -> when {
            badgeLower.contains("স্কুল") || badgeLower.contains("school") ||
                badgeLower.contains("কলেজ") || badgeLower.contains("college") ||
                badgeLower.contains("বিশ্ববিদ্যালয়") || badgeLower.contains("univ") ||
                badgeLower.contains("মাদ্রাসা") || badgeLower.contains("কারিগরি") ||
                badgeLower.contains("পেশাভিত্তিক") -> Icons.Rounded.School to "indigo"
            badgeLower.contains("থানা") || badgeLower.contains("thana") ||
                badgeLower.contains("বাহিনী") || badgeLower.contains("force") -> Icons.Rounded.LocalPolice to "cyan"
            badgeLower.contains("পোস্ট") || badgeLower.contains("post") -> Icons.Rounded.LocalPostOffice to "orange"
            badgeLower.contains("জেলা") || badgeLower.contains("district") ||
                badgeLower.contains("বিভাগ") || badgeLower.contains("division") ||
                badgeLower.contains("উপজেলা") -> Icons.Rounded.LocationCity to "teal"
            badgeLower.contains("মন্ত্রণালয়") || badgeLower.contains("ministry") ||
                badgeLower.contains("ব্যাংক") || badgeLower.contains("mfs") -> Icons.Rounded.AccountBalance to "amber"
            badgeLower.contains("মোবাইল") || badgeLower.contains("telecom") -> Icons.Rounded.LocalPhone to "teal"
            else -> Icons.Rounded.Public to "green"
        }
    }
}

@Composable
fun SearchSuggestionsPanel(
    suggestions: List<SearchSuggestion>,
    isBangla: Boolean,
    onSuggestionClick: (SearchSuggestion) -> Unit,
    modifier: Modifier = Modifier,
    relatedServices: List<RelatedServiceItem> = emptyList(),
    onRelatedClick: ((RelatedServiceItem) -> Unit)? = null
) {
    if (suggestions.isEmpty() && relatedServices.isEmpty()) return
    val ext = LocalGovBdColors.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("search_suggestions_panel")
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            if (suggestions.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ext.softMintBg,
                            modifier = Modifier.size(22.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = ext.brandPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Text(
                            text = if (isBangla) "তাৎক্ষণিক সাজেশন" else "Instant Suggestions",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                            color = ext.brandPrimary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ext.softMintBg
                    ) {
                        Text(
                            text = if (isBangla) "${formatStatCount(suggestions.size, true)}টি" else "${suggestions.size}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                            color = ext.softMintText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                suggestions.forEachIndexed { idx, item ->
                    val (icon, colorKey) = suggestionVisualSpec(item)
                    val style = categoryColorStyle(colorKey)
                    if (idx > 0) {
                        HorizontalDivider(
                            color = ext.cardBorder.copy(alpha = 0.5f),
                            thickness = 0.6.dp,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSuggestionClick(item) }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                            .testTag("suggestion_${item.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = style.circleBg,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = style.iconTint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = style.chipBg
                        ) {
                            Text(
                                text = item.badge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = style.iconTint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = ext.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (relatedServices.isNotEmpty() && onRelatedClick != null) {
                if (suggestions.isNotEmpty()) {
                    HorizontalDivider(
                        color = ext.cardBorder.copy(alpha = 0.7f),
                        thickness = 0.8.dp,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
                RelatedServicesInlineBlock(
                    relatedServices = relatedServices,
                    isBangla = isBangla,
                    onRelatedClick = onRelatedClick,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private fun relatedServiceIcon(iconKey: String): ImageVector = when (iconKey) {
    "phone" -> Icons.Rounded.LocalPhone
    "location" -> Icons.Rounded.LocationOn
    "health" -> Icons.Rounded.LocalHospital
    "school" -> Icons.Rounded.School
    "police" -> Icons.Rounded.LocalPolice
    "fire" -> Icons.Rounded.LocalFireDepartment
    "post" -> Icons.Rounded.LocalPostOffice
    "finance" -> Icons.Rounded.AccountBalance
    "transport" -> Icons.Rounded.DirectionsCar
    "badge" -> Icons.Rounded.Badge
    else -> Icons.Rounded.Public
}

@Composable
fun RelatedServicesInlineBlock(
    relatedServices: List<RelatedServiceItem>,
    isBangla: Boolean,
    onRelatedClick: (RelatedServiceItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (relatedServices.isEmpty()) return
    val ext = LocalGovBdColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("related_services_strip"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.NearMe,
                contentDescription = null,
                tint = ext.brandPrimary,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = if (isBangla) {
                    "সম্পর্কিত ও কাছাকাছি সেবা"
                } else {
                    "Related & Nearby Services"
                },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            relatedServices.forEach { item ->
                val style = categoryColorStyle(item.colorKey)
                Surface(
                    onClick = { onRelatedClick(item) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (item.isNearbyLocation) ext.softMintBg.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (item.isNearbyLocation) ext.brandPrimary.copy(alpha = 0.28f) else ext.cardBorder
                    ),
                    modifier = Modifier
                        .widthIn(min = 172.dp, max = 232.dp)
                        .testTag("related_service_${item.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = style.circleBg,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = relatedServiceIcon(item.iconKey),
                                    contentDescription = null,
                                    tint = style.iconTint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Normal
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.badge,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Normal
                                ),
                                color = style.iconTint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RelatedServicesSectionCard(
    relatedServices: List<RelatedServiceItem>,
    isBangla: Boolean,
    onRelatedClick: (RelatedServiceItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (relatedServices.isEmpty()) return
    val ext = LocalGovBdColors.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        RelatedServicesInlineBlock(
            relatedServices = relatedServices,
            isBangla = isBangla,
            onRelatedClick = onRelatedClick,
            modifier = Modifier.padding(14.dp)
        )
    }
}

@Composable
fun PopularServiceCard(
    website: GovWebsite,
    isBangla: Boolean,
    isBookmarked: Boolean,
    onOpenPortal: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val badgeBg = if (website.isAmberAccent) ext.amberBg else ext.softMintBg
    val badgeTextColor = if (website.isAmberAccent) ext.amberText else ext.softMintText

    Card(
        onClick = onOpenPortal,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("popular_card_${website.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            PortalLogoView(
                hasOwnLogo = website.hasOwnLogo,
                logoType = website.logoType,
                siteId = website.id,
                categoryId = website.categoryId,
                size = 48.dp,
                url = website.url
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isBangla) website.titleBn else website.titleEn,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeBg
                    ) {
                        Text(
                            text = if (isBangla) website.badgeTextBn else website.badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                            color = badgeTextColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (isBangla) {
                        "${website.descriptionBn} (${website.domainDisplay})"
                    } else {
                        "${website.description} (${website.domainDisplay})"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Justify
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = if (website.isAmberAccent) ext.amberText else ext.verifiedText,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isBangla) website.authorityLabelBn else website.authorityLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (website.isAmberAccent) ext.amberText else ext.verifiedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("bookmark_btn_${website.id}")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark portal",
                            tint = if (isBookmarked) ext.brandPrimary else ext.textMuted,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenPortal)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isBangla) "ভিজিট করুন" else "Open Portal",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                            color = ext.brandPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = ext.brandPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Clean, well-spaced Search Result / Directory card displaying:
 * Logo, Department name, Short description, Category badge,
 * Official .gov.bd indicator, Save button, and Open button without overlap.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun CompactPortalCard(
    website: GovWebsite,
    isBangla: Boolean,
    isBookmarked: Boolean,
    onOpenPortal: () -> Unit,
    onToggleBookmark: () -> Unit,
    isPinned: Boolean = false,
    onTogglePin: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    val style = categoryColorStyle(portalColorKey(website.categoryId))
    val categoryLabel = if (isBangla) website.categoryNameBn else website.categoryNameEn
    val cardBgBrush = remember(style.cardBgStart, style.cardBgEnd) {
        Brush.linearGradient(colors = listOf(style.cardBgStart, style.cardBgEnd))
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(if (isPinned) 1.4.dp else 1.dp, if (isPinned) ext.amberText.copy(alpha = 0.65f) else style.cardBorder),
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onOpenPortal,
                onLongClick = {
                    if (onTogglePin != null) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTogglePin()
                    }
                }
            )
            .testTag("portal_card_${website.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBgBrush)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                PortalLogoView(
                    hasOwnLogo = website.hasOwnLogo,
                    logoType = website.logoType,
                    siteId = website.id,
                    categoryId = website.categoryId,
                    size = 46.dp,
                    url = website.url
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isBangla) website.titleBn else website.titleEn,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = if (isBangla) website.descriptionBn else website.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Justify
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = style.circleBg
                        ) {
                            Text(
                                text = categoryLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 10.5.sp
                                ),
                                color = style.iconTint,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ext.softMintBg,
                            border = BorderStroke(0.8.dp, ext.verifiedText.copy(alpha = 0.28f)),
                            modifier = Modifier.testTag("official_website_badge_${website.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = ext.verifiedText,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = if (isBangla) "অফিসিয়াল ওয়েবসাইট" else "Official Website",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 10.5.sp
                                    ),
                                    color = ext.verifiedText,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        if (isPinned) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ext.amberBg,
                                border = BorderStroke(0.8.dp, ext.amberText.copy(alpha = 0.35f)),
                                modifier = Modifier.testTag("pinned_badge_${website.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = ext.amberText,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = if (isBangla) "পিন করা" else "Pinned",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 10.sp
                                        ),
                                        color = ext.amberText,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f), thickness = 0.6.dp)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = ext.verifiedText,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = website.domainDisplay,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        color = ext.verifiedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = onToggleBookmark,
                        shape = RoundedCornerShape(10.dp),
                        color = if (isBookmarked) ext.softMintBg else MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, if (isBookmarked) ext.brandPrimary.copy(alpha = 0.4f) else ext.cardBorder),
                        modifier = Modifier.testTag("compact_bookmark_${website.id}")
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (isBookmarked) "Remove bookmark" else "Save bookmark",
                                tint = if (isBookmarked) ext.brandPrimary else ext.textMuted,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenPortal,
                        shape = RoundedCornerShape(10.dp),
                        color = style.iconGradEnd,
                        modifier = Modifier.testTag("compact_open_${website.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isBangla) "খুলুন" else "Open",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = if (isBangla) "ওয়েবসাইট খুলুন" else "Open portal",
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortalDetailBottomSheet(
    title: String,
    subtitle: String,
    categoryLabel: String?,
    url: String,
    website: GovWebsite?,
    isBookmarked: Boolean?,
    isBangla: Boolean,
    onToggleBookmark: (() -> Unit)?,
    onOpenExternal: (String) -> Unit,
    onCopyUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val domain = url
        .removePrefix("https://")
        .removePrefix("http://")
        .removePrefix("www.")
        .substringBefore("/")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier.testTag("portal_detail_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                PortalLogoView(
                    hasOwnLogo = website?.hasOwnLogo ?: false,
                    logoType = website?.logoType ?: "govt_seal",
                    siteId = website?.id.orEmpty(),
                    categoryId = website?.categoryId.orEmpty(),
                    size = 52.dp,
                    url = url
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 17.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!categoryLabel.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ext.softMintBg
                        ) {
                            Text(
                                text = categoryLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = ext.softMintText,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("portal_detail_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (isBangla) "বন্ধ করুন" else "Close"
                    )
                }
            }

            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Justify
                )
            }

            if (website != null) {
                val altTitle = if (isBangla) website.titleEn else website.titleBn
                if (altTitle.isNotBlank() && altTitle != title) {
                    Text(
                        text = altTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = ext.verifiedText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBangla) "অফিসিয়াল ওয়েবসাইট • .gov.bd" else "Official Website • .gov.bd",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                            color = ext.verifiedText
                        )
                        Text(
                            text = url,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (onToggleBookmark != null && isBookmarked != null) {
                    OutlinedButton(
                        onClick = onToggleBookmark,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ext.cardBorder),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("portal_detail_save_btn")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            tint = ext.brandPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isBangla) {
                                if (isBookmarked) "সেভড" else "সেভ করুন"
                            } else {
                                if (isBookmarked) "Saved" else "Save"
                            },
                            color = ext.brandPrimary,
                            maxLines = 1
                        )
                    }
                }

                OutlinedButton(
                    onClick = { onCopyUrl(url) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("portal_detail_copy_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isBangla) "লিংক কপি" else "Copy",
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }

            Button(
                onClick = {
                    onDismiss()
                    onOpenExternal(url)
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ext.brandPrimary,
                    contentColor = ext.brandOnPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("portal_detail_open_btn")
            ) {
                Text(
                    text = if (isBangla) "$domain ব্রাউজারে খুলুন" else "Open $domain in Browser",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
fun DidYouKnowCard(
    tip: CitizenTip,
    isBangla: Boolean,
    onOpenTipPortal: () -> Unit,
    onNextTip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = ext.brandPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBangla) "আপনি কি জানেন?" else "Did You Know?",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = ext.softMintBg,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onNextTip)
                ) {
                    Text(
                        text = if (isBangla) "পরবর্তী টিপস →" else "Citizen Guide ↻",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                        color = ext.softMintText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenTipPortal),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BdGovtLogoEmblem(size = 64.dp)

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isBangla) tip.titleBn else tip.titleEn,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (isBangla) tip.bodyBn else tip.bodyEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Justify
                    )
                }
            }
        }
    }
}

fun portalIconFor(siteId: String, categoryId: String): ImageVector = when (siteId) {
    "nid_service" -> Icons.Rounded.Badge
    "epassport" -> Icons.AutoMirrored.Rounded.MenuBook
    "bdris" -> Icons.Rounded.ChildCare
    "police_clearance", "bd_police" -> Icons.Rounded.Security
    "land_portal", "eporcha", "ldtax" -> Icons.Rounded.Landscape
    "edu_board_results", "eboard_web_result", "nu_portal", "xi_admission", "dshe", "dpe" -> Icons.Rounded.School
    "brta" -> Icons.Rounded.DirectionsCar
    "eticket_railway" -> Icons.Rounded.Train
    "nbr", "etin", "ereturn", "achallan" -> Icons.AutoMirrored.Rounded.ReceiptLong
    "bangladesh_bank" -> Icons.Rounded.AccountBalance
    "surokkha" -> Icons.Rounded.Vaccines
    "dghs", "dgda" -> Icons.Rounded.MedicalServices
    "bpsc", "alljobs" -> Icons.Rounded.Work
    "bmd" -> Icons.Rounded.WbSunny
    "bd_post" -> Icons.Rounded.LocalPostOffice
    "consumer_rights" -> Icons.Rounded.Gavel
    else -> categoryIconFor(categoryId)
}

fun categoryIconFor(categoryId: String): ImageVector = when (categoryId) {
    "cat_essential" -> Icons.Rounded.Fingerprint
    "cat_land" -> Icons.Rounded.Landscape
    "cat_education" -> Icons.Rounded.School
    "cat_finance_tax" -> Icons.Rounded.AccountBalanceWallet
    "cat_health" -> Icons.Rounded.LocalHospital
    "cat_transport_jobs" -> Icons.Rounded.FlightTakeoff
    "cat_ministries" -> Icons.Rounded.AccountBalance
    "office_cat_1" -> Icons.Rounded.AccountBalance
    "office_cat_2" -> Icons.Rounded.Gavel
    "office_cat_3" -> Icons.Rounded.AccountBalanceWallet
    "office_cat_4" -> Icons.Rounded.School
    "office_cat_5" -> Icons.Rounded.LocalHospital
    "office_cat_6" -> Icons.Rounded.Landscape
    "office_cat_7" -> Icons.Rounded.DirectionsCar
    "office_cat_8" -> Icons.Rounded.LocationCity
    else -> Icons.Rounded.LocationCity
}

fun portalColorKey(categoryId: String): String = when (categoryId) {
    "cat_essential", "office_cat_8" -> "green"
    "cat_land", "office_cat_6" -> "teal"
    "cat_education", "office_cat_4" -> "purple"
    "cat_finance_tax", "office_cat_3" -> "blue"
    "cat_health", "office_cat_5" -> "pink"
    "cat_transport_jobs", "office_cat_7" -> "cyan"
    "cat_ministries", "office_cat_1" -> "amber"
    "office_cat_2" -> "indigo"
    else -> "blue"
}
