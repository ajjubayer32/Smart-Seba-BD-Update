package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalGovBdColors
import kotlin.math.roundToInt

data class QuickAccessShortcutItem(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val icon: ImageVector,
    val colorKey: String,
    val onClick: () -> Unit
)

@Composable
fun SmartSebaHeroBanner(
    isBangla: Boolean,
    isSearching: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onFocusChanged: (Boolean) -> Unit,
    searchFocusRequester: FocusRequester,
    totalPortalsCount: Int,
    onExploreAllClick: () -> Unit,
    onQuickPopularClick: () -> Unit,
    onQuickCitizenClick: () -> Unit,
    onQuickForcesClick: () -> Unit,
    onQuickBanksClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val isDark = ext.isDark
    var isFocused by remember { mutableStateOf(false) }

    val heroMotion = rememberInfiniteTransition(label = "hero_ambient_motion")
    val waveShiftState = heroMotion.animateFloat(
        initialValue = -0.06f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_wave_shift"
    )
    val livePulseState = heroMotion.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_live_pulse"
    )

    val heroBgBrush = Brush.linearGradient(
        colors = if (isDark) {
            listOf(Color(0xFF0B182E), Color(0xFF0F223F), Color(0xFF0C2A32))
        } else {
            listOf(Color(0xFFFFFFFF), Color(0xFFF3F8FE), Color(0xFFECF7F3))
        }
    )
    val heroBorder = if (isDark) Color(0xFF23395B) else Color(0xFFD6E2F1)
    val headingColor = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0A2458)
    val accentHighlight = if (isDark) Color(0xFF34D399) else Color(0xFF006A4E)
    val bodyTextColor = if (isDark) Color(0xFFB5C4DA) else Color(0xFF44566C)
    val waveTintPrimary = if (isDark) Color(0xFF14B8A6).copy(alpha = 0.09f) else Color(0xFF0A3D91).copy(alpha = 0.05f)
    val waveTintSecondary = if (isDark) Color(0xFF38BDF8).copy(alpha = 0.06f) else Color(0xFF006A4E).copy(alpha = 0.045f)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF0D1B33) else Color.White),
        border = BorderStroke(1.dp, heroBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_featured_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(heroBgBrush)
        ) {
            // Subtle non-static layered waves + radial corner glow (draw-phase only)
            Canvas(
                modifier = Modifier.matchParentSize()
            ) {
                val w = size.width
                val h = size.height
                val waveShift = waveShiftState.value
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(waveTintSecondary, Color.Transparent),
                        center = Offset(w * (0.85f + waveShift * 0.5f), h * 0.18f),
                        radius = maxOf(w, h) * 0.55f
                    ),
                    radius = maxOf(w, h) * 0.55f,
                    center = Offset(w * (0.85f + waveShift * 0.5f), h * 0.18f)
                )

                val waveBack = Path().apply {
                    moveTo(0f, h * (0.76f + waveShift * 0.35f))
                    cubicTo(
                        w * (0.28f + waveShift), h * 0.62f,
                        w * (0.68f - waveShift), h * 0.90f,
                        w, h * (0.69f - waveShift * 0.35f)
                    )
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(path = waveBack, color = waveTintPrimary)

                val waveFront = Path().apply {
                    moveTo(0f, h * (0.84f - waveShift * 0.25f))
                    cubicTo(
                        w * (0.35f - waveShift), h * 0.94f,
                        w * (0.72f + waveShift), h * 0.72f,
                        w, h * (0.82f + waveShift * 0.25f)
                    )
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(path = waveFront, color = waveTintSecondary)
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                val isWide = maxWidth >= 600.dp

                if (isWide && !isSearching && !isFocused) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1.22f),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            HeroBrandRow(
                                isBangla = isBangla,
                                isDark = isDark,
                                livePulseAlphaProvider = { livePulseState.value },
                                totalPortalsCount = totalPortalsCount,
                                onExploreAllClick = onExploreAllClick
                            )
                            HeroHeadingAndDescription(
                                isBangla = isBangla,
                                headingColor = headingColor,
                                accentHighlight = accentHighlight,
                                bodyTextColor = bodyTextColor
                            )
                            HeroMainSearchBar(
                                query = query,
                                onQueryChange = onQueryChange,
                                isBangla = isBangla,
                                isDark = isDark,
                                isFocused = isFocused,
                                onSearchSubmit = onSearchSubmit,
                                onFocusChanged = {
                                    isFocused = it
                                    onFocusChanged(it)
                                },
                                focusRequester = searchFocusRequester
                            )
                            HeroQuickCategoryRow(
                                isBangla = isBangla,
                                isDark = isDark,
                                onQuickPopularClick = onQuickPopularClick,
                                onQuickCitizenClick = onQuickCitizenClick,
                                onQuickForcesClick = onQuickForcesClick,
                                onQuickBanksClick = onQuickBanksClick
                            )
                        }

                        BangladeshHeroVisualPanel(
                            isBangla = isBangla,
                            isDark = isDark,
                            compactMobile = false,
                            modifier = Modifier
                                .weight(0.95f)
                                .height(250.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        HeroBrandRow(
                            isBangla = isBangla,
                            isDark = isDark,
                            livePulseAlphaProvider = { livePulseState.value },
                            totalPortalsCount = totalPortalsCount,
                            onExploreAllClick = onExploreAllClick
                        )

                        AnimatedVisibility(
                            visible = !isSearching && !isFocused,
                            enter = fadeIn(tween(220)) + expandVertically(),
                            exit = fadeOut(tween(150)) + shrinkVertically()
                        ) {
                            HeroHeadingAndDescription(
                                isBangla = isBangla,
                                headingColor = headingColor,
                                accentHighlight = accentHighlight,
                                bodyTextColor = bodyTextColor
                            )
                        }

                        HeroMainSearchBar(
                            query = query,
                            onQueryChange = onQueryChange,
                            isBangla = isBangla,
                            isDark = isDark,
                            isFocused = isFocused,
                            onSearchSubmit = onSearchSubmit,
                            onFocusChanged = {
                                isFocused = it
                                onFocusChanged(it)
                            },
                            focusRequester = searchFocusRequester
                        )

                        AnimatedVisibility(
                            visible = !isSearching && !isFocused,
                            enter = fadeIn(tween(220)) + expandVertically(),
                            exit = fadeOut(tween(150)) + shrinkVertically()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                HeroQuickCategoryRow(
                                    isBangla = isBangla,
                                    isDark = isDark,
                                    onQuickPopularClick = onQuickPopularClick,
                                    onQuickCitizenClick = onQuickCitizenClick,
                                    onQuickForcesClick = onQuickForcesClick,
                                    onQuickBanksClick = onQuickBanksClick
                                )

                                BangladeshHeroVisualPanel(
                                    isBangla = isBangla,
                                    isDark = isDark,
                                    compactMobile = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(82.dp)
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
private fun HeroBrandRow(
    isBangla: Boolean,
    isDark: Boolean,
    livePulseAlphaProvider: () -> Float,
    totalPortalsCount: Int,
    onExploreAllClick: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val pillBg = if (isDark) Color(0xFF152744) else Color(0xFFEAF2FC)
    val pillBorder = if (isDark) Color(0xFF28436E) else Color(0xFFCDE0F7)
    val titleTint = if (isDark) Color(0xFFE2ECFA) else Color(0xFF0A2A66)
    val liveDotTint = if (isDark) Color(0xFF34D399) else Color(0xFF006A4E)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = pillBg,
            border = BorderStroke(1.dp, pillBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                BangladeshFlagVector(modifier = Modifier.size(width = 18.dp, height = 12.dp))
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "Smart Seba BD",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            color = titleTint,
                            maxLines = 1,
                            softWrap = false
                        )
                        Canvas(modifier = Modifier.size(6.dp)) {
                            drawCircle(color = liveDotTint.copy(alpha = livePulseAlphaProvider()))
                        }
                    }
                    Text(
                        text = if (isBangla) "সকল সরকারি সেবা, এক জায়গায়" else "All Govt Services in One Place",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = if (isDark) Color(0xFF93ADC9) else Color(0xFF47607E),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Surface(
            onClick = onExploreAllClick,
            shape = RoundedCornerShape(10.dp),
            color = if (isDark) Color(0xFF132D2A) else Color(0xFFE9F6F1),
            border = BorderStroke(
                1.dp,
                if (isDark) Color(0xFF1F544C) else Color(0xFFC2E5D8)
            ),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("banner_explore_all_btn")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isBangla) {
                        "${formatStatCount(totalPortalsCount, true, true)} সেবা"
                    } else {
                        "$totalPortalsCount+ Portals"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = if (isDark) Color(0xFF5EEAD4) else ext.verifiedText,
                    maxLines = 1,
                    softWrap = false
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = if (isBangla) "সকল ক্যাটাগরি" else "Explore All Categories",
                    tint = if (isDark) Color(0xFF5EEAD4) else ext.verifiedText,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroHeadingAndDescription(
    isBangla: Boolean,
    headingColor: Color,
    accentHighlight: Color,
    bodyTextColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = buildAnnotatedString {
                if (isBangla) {
                    append("সব সরকারি সেবা,\n")
                    withStyle(SpanStyle(color = accentHighlight)) {
                        append("এক জায়গায়")
                    }
                } else {
                    append("All Bangladesh Govt Services,\n")
                    withStyle(SpanStyle(color = accentHighlight)) {
                        append("In One Place")
                    }
                }
            },
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                lineHeight = 25.sp
            ),
            color = headingColor
        )

        Text(
            text = if (isBangla) {
                "বাংলাদেশের সরকারি ওয়েবসাইট, নাগরিক সেবা, বাহিনী, ব্যাংক ও গুরুত্বপূর্ণ সরকারি তথ্য সহজে খুঁজে নিন।"
            } else {
                "Easily discover verified Bangladesh government portals, citizen services, forces, banks, and official offices."
            },
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.5.sp,
                lineHeight = 16.sp
            ),
            color = bodyTextColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HeroMainSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    isBangla: Boolean,
    isDark: Boolean,
    isFocused: Boolean,
    onSearchSubmit: () -> Unit,
    onFocusChanged: (Boolean) -> Unit,
    focusRequester: FocusRequester
) {
    val ext = LocalGovBdColors.current
    val focusManager = LocalFocusManager.current
    val barInteraction = remember { MutableInteractionSource() }
    val surfaceBg = if (isDark) Color(0xFF172640) else Color.White
    val borderCol = when {
        isFocused && isDark -> Color(0xFF34D399)
        isFocused -> Color(0xFF0A3D91)
        isDark -> Color(0xFF2E4973)
        else -> Color(0xFFC4D6EB)
    }
    val elevation by animateDpAsState(
        targetValue = if (isDark) 0.dp else if (isFocused) 6.dp else 3.dp,
        animationSpec = tween(durationMillis = 180),
        label = "search_bar_elevation"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = surfaceBg,
        border = BorderStroke(if (isFocused) 1.6.dp else 1.2.dp, borderCol),
        shadowElevation = elevation,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(interactionSource = barInteraction, indication = null) {
                focusRequester.requestFocus()
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = if (isBangla) "সার্চ" else "Search",
                tint = if (isDark) Color(0xFF60A5FA) else Color(0xFF0A3D91),
                modifier = Modifier.size(21.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = if (isBangla) {
                            "সরকারি সেবা খুঁজুন (NID, পাসপোর্ট, ভূমি...)"
                        } else {
                            "Search for Services (NID, Passport, Land...)"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                        color = if (isDark) Color(0xFF8FA4C2) else Color(0xFF5D6F85),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.5.sp
                    ),
                    cursorBrush = SolidColor(ext.brandPrimary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                            onSearchSubmit()
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged { onFocusChanged(it.isFocused) }
                        .testTag("home_search_input")
                )
            }

            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("home_search_input_clear")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (isBangla) "মুছুন" else "Clear",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Surface(
                onClick = {
                    focusManager.clearFocus()
                    onSearchSubmit()
                },
                shape = RoundedCornerShape(11.dp),
                color = if (isDark) Color(0xFF1D4ED8) else Color(0xFF0A3D91),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("hero_search_submit_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = if (isBangla) "খুঁজুন" else "Find",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isBangla) "খুঁজুন" else "Search",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroQuickCategoryRow(
    isBangla: Boolean,
    isDark: Boolean,
    onQuickPopularClick: () -> Unit,
    onQuickCitizenClick: () -> Unit,
    onQuickForcesClick: () -> Unit,
    onQuickBanksClick: () -> Unit
) {
    data class HeroQuickPill(
        val id: String,
        val labelBn: String,
        val labelEn: String,
        val icon: ImageVector,
        val tintLight: Color,
        val tintDark: Color,
        val onClick: () -> Unit
    )

    val pills = listOf(
        HeroQuickPill("popular", "জনপ্রিয় সেবা", "Popular", Icons.Rounded.Star, Color(0xFFB45309), Color(0xFFFBBF24), onQuickPopularClick),
        HeroQuickPill("citizen", "নাগরিক সেবা", "Citizen", Icons.Rounded.Groups, Color(0xFF006A4E), Color(0xFF34D399), onQuickCitizenClick),
        HeroQuickPill("forces", "বাহিনী", "Forces", Icons.Rounded.Shield, Color(0xFF1D4ED8), Color(0xFF93C5FD), onQuickForcesClick),
        HeroQuickPill("banks", "সরকারি ব্যাংক", "Banks", Icons.Rounded.AccountBalance, Color(0xFF0F766E), Color(0xFF5EEAD4), onQuickBanksClick)
    )

    val chipBg = if (isDark) Color(0xFF152540) else Color.White.copy(alpha = 0.96f)
    val chipBorder = if (isDark) Color(0xFF284066) else Color(0xFFD5E1F0)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("home_quick_access_strip"),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        pills.forEach { pill ->
            val iconTint = if (isDark) pill.tintDark else pill.tintLight
            Surface(
                onClick = pill.onClick,
                shape = RoundedCornerShape(50),
                color = chipBg,
                border = BorderStroke(1.dp, chipBorder),
                shadowElevation = if (isDark) 0.dp else 1.dp,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("quick_access_${pill.id}")
            ) {
                Row(
                    modifier = Modifier.padding(start = 7.dp, end = 11.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(21.dp)
                            .clip(CircleShape)
                            .background(iconTint.copy(alpha = if (isDark) 0.20f else 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = pill.icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = if (isBangla) pill.labelBn else pill.labelEn,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun BangladeshHeroVisualPanel(
    isBangla: Boolean,
    isDark: Boolean,
    compactMobile: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "hero_subtle_motion")
    val floatOffsetState = transition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floating_chip_offset"
    )
    val pulseAlphaState = transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "network_pulse"
    )

    val panelBg = if (isDark) Color(0xFF0E203B).copy(alpha = 0.85f) else Color(0xFFF6FAFF)
    val panelBorder = if (isDark) Color(0xFF213C63) else Color(0xFFD5E4F4)
    val mapStroke = if (isDark) Color(0xFF2DD4BF).copy(alpha = 0.34f) else Color(0xFF006A4E).copy(alpha = 0.25f)
    val mapFill = if (isDark) Color(0xFF0D9488).copy(alpha = 0.14f) else Color(0xFF006A4E).copy(alpha = 0.08f)
    val memorialColor = if (isDark) Color(0xFF93C5FD).copy(alpha = 0.36f) else Color(0xFF0A3D91).copy(alpha = 0.22f)
    val memorialHighlight = if (isDark) Color(0xFF60A5FA).copy(alpha = 0.55f) else Color(0xFF0A3D91).copy(alpha = 0.42f)
    val networkLine = if (isDark) Color(0xFF38BDF8).copy(alpha = 0.28f) else Color(0xFF0F766E).copy(alpha = 0.24f)
    val baseNodeTint = if (isDark) Color(0xFF5EEAD4) else Color(0xFF006A4E)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = panelBg,
        border = BorderStroke(1.dp, panelBorder),
        modifier = modifier.testTag("hero_bangladesh_visual")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Subtle Bangladesh map + digital network + National Martyrs' Memorial vector scene
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val nodeTint = baseNodeTint.copy(alpha = pulseAlphaState.value)

                // Stylized respectful silhouette of Bangladesh map centered on right-middle
                val mapCenterX = if (compactMobile) w * 0.72f else w * 0.54f
                val mapCenterY = h * 0.50f
                val mapScale = minOf(w, h) * 0.42f
                val bdMapPath = Path().apply {
                    moveTo(mapCenterX - mapScale * 0.38f, mapCenterY - mapScale * 0.85f)
                    lineTo(mapCenterX - mapScale * 0.05f, mapCenterY - mapScale * 0.72f)
                    lineTo(mapCenterX + mapScale * 0.32f, mapCenterY - mapScale * 0.48f)
                    lineTo(mapCenterX + mapScale * 0.58f, mapCenterY - mapScale * 0.28f)
                    lineTo(mapCenterX + mapScale * 0.36f, mapCenterY + mapScale * 0.05f)
                    lineTo(mapCenterX + mapScale * 0.48f, mapCenterY + mapScale * 0.55f)
                    lineTo(mapCenterX + mapScale * 0.34f, mapCenterY + mapScale * 0.82f)
                    lineTo(mapCenterX + mapScale * 0.14f, mapCenterY + mapScale * 0.52f)
                    lineTo(mapCenterX - mapScale * 0.12f, mapCenterY + mapScale * 0.65f)
                    lineTo(mapCenterX - mapScale * 0.42f, mapCenterY + mapScale * 0.42f)
                    lineTo(mapCenterX - mapScale * 0.34f, mapCenterY + mapScale * 0.05f)
                    lineTo(mapCenterX - mapScale * 0.55f, mapCenterY - mapScale * 0.25f)
                    lineTo(mapCenterX - mapScale * 0.30f, mapCenterY - mapScale * 0.55f)
                    close()
                }
                drawPath(path = bdMapPath, color = mapFill)
                drawPath(
                    path = bdMapPath,
                    color = mapStroke,
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Digital connection network nodes & lines around the map
                val n1 = Offset(mapCenterX - mapScale * 0.65f, h * 0.26f)
                val n2 = Offset(mapCenterX + mapScale * 0.55f, h * 0.22f)
                val n3 = Offset(mapCenterX, mapCenterY)
                val n4 = Offset(mapCenterX - mapScale * 0.50f, h * 0.76f)
                val n5 = Offset(mapCenterX + mapScale * 0.62f, h * 0.72f)
                listOf(n1 to n3, n2 to n3, n3 to n4, n3 to n5, n1 to n2).forEach { (a, b) ->
                    drawLine(color = networkLine, start = a, end = b, strokeWidth = 1.2.dp.toPx())
                }
                listOf(n1, n2, n3, n4, n5).forEachIndexed { idx, pt ->
                    drawCircle(
                        color = nodeTint,
                        radius = if (idx == 2) 4.5.dp.toPx() else 3.dp.toPx(),
                        center = pt
                    )
                }

                // Clean architectural National Martyrs' Memorial (7 symmetric triangular planes)
                val memBaseX = if (compactMobile) w * 0.22f else w * 0.50f
                val memBaseY = h * 0.88f
                val memH = h * (if (compactMobile) 0.58f else 0.44f)
                val memW = memH * 1.15f
                for (tier in 0..3) {
                    val ratio = 1f - tier * 0.21f
                    val peakH = memH * (0.48f + tier * 0.17f)
                    val halfSpan = (memW * 0.5f) * ratio
                    val spirePath = Path().apply {
                        moveTo(memBaseX - halfSpan, memBaseY)
                        lineTo(memBaseX, memBaseY - peakH)
                        lineTo(memBaseX + halfSpan, memBaseY)
                        close()
                    }
                    drawPath(
                        path = spirePath,
                        color = if (tier == 3) memorialHighlight.copy(alpha = 0.22f) else memorialColor.copy(alpha = 0.14f)
                    )
                    drawPath(
                        path = spirePath,
                        color = if (tier == 3) memorialHighlight else memorialColor,
                        style = Stroke(width = 1.3.dp.toPx(), join = StrokeJoin.Round)
                    )
                }
                // Monument stepped base line
                drawLine(
                    color = memorialHighlight,
                    start = Offset(memBaseX - memW * 0.58f, memBaseY),
                    end = Offset(memBaseX + memW * 0.58f, memBaseY),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Respectful Bangladesh Flag badge
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isDark) Color(0xFF152845).copy(alpha = 0.92f) else Color.White.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, panelBorder),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    BangladeshFlagVector(modifier = Modifier.size(width = 18.dp, height = 11.dp))
                    Text(
                        text = if (isBangla) "জাতীয় স্মৃতিসৌধ" else "Bangladesh",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // Minimal floating info chips (restrained, glass-like subtle surface)
            if (compactMobile) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 8.dp, vertical = 7.dp)
                        .offset { IntOffset(0, (floatOffsetState.value * 0.5f).roundToInt()) },
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HeroFloatingInfoChip(
                        text = if (isBangla) "ডিজিটাল সরকারি সেবা" else "Digital Govt Services",
                        isDark = isDark
                    )
                    HeroFloatingInfoChip(
                        text = if (isBangla) "যাচাইকৃত পোর্টাল" else "Verified Portals",
                        isDark = isDark
                    )
                }
            } else {
                HeroFloatingInfoChip(
                    text = if (isBangla) "ডিজিটাল সরকারি সেবা" else "Digital Govt Services",
                    isDark = isDark,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .offset { IntOffset(0, floatOffsetState.value.roundToInt()) }
                )
                HeroFloatingInfoChip(
                    text = if (isBangla) "নাগরিক সেবা" else "Citizen Services",
                    isDark = isDark,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 10.dp)
                        .offset { IntOffset(0, (-floatOffsetState.value).roundToInt()) }
                )
                HeroFloatingInfoChip(
                    text = if (isBangla) "বাহিনী ও নিরাপত্তা" else "Forces & Security",
                    isDark = isDark,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                        .offset { IntOffset(0, floatOffsetState.value.roundToInt()) }
                )
                HeroFloatingInfoChip(
                    text = if (isBangla) "সরকারি ব্যাংক" else "Govt Banks",
                    isDark = isDark,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .offset { IntOffset(0, (-floatOffsetState.value).roundToInt()) }
                )
            }
        }
    }
}

@Composable
private fun HeroFloatingInfoChip(
    text: String,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isDark) Color(0xFF152946).copy(alpha = 0.88f) else Color.White.copy(alpha = 0.90f),
        border = BorderStroke(
            0.8.dp,
            if (isDark) Color(0xFF2D4A76) else Color(0xFFCDE0F5)
        ),
        shadowElevation = if (isDark) 0.dp else 1.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(if (isDark) Color(0xFF34D399) else Color(0xFF006A4E))
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun BangladeshFlagVector(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRoundRect(
            color = Color(0xFF006A4E),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            size = Size(size.width, size.height)
        )
        drawCircle(
            color = Color(0xFFF42A41),
            radius = size.height * 0.30f,
            center = Offset(size.width * 0.44f, size.height * 0.50f)
        )
    }
}

@Composable
fun QuickAccessServiceGrid(
    isBangla: Boolean,
    shortcuts: List<QuickAccessShortcutItem>,
    isWideScreen: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val cols = if (isWideScreen) 4 else 2
    val rows = shortcuts.chunked(cols)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_quick_access_grid"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (isBangla) "দ্রুত প্রবেশ করুন" else "Quick Access",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp
            ),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 2.dp)
        )

        rows.forEachIndexed { rIdx, rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { item ->
                    val style = categoryColorStyle(item.colorKey)
                    val title = if (isBangla) item.titleBn else item.titleEn
                    Surface(
                        onClick = item.onClick,
                        shape = RoundedCornerShape(11.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.cardBorder),
                        shadowElevation = if (ext.isDark) 0.dp else 1.dp,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("quick_grid_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(style.circleBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = title,
                                    tint = style.iconTint,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                repeat(cols - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
        }
    }
}

fun buildDefaultQuickAccessShortcuts(
    onOpenUrl: (title: String, url: String) -> Unit,
    onOpenAllCategories: () -> Unit,
    onOpenHealth: () -> Unit,
    onOpenEducation: () -> Unit
): List<QuickAccessShortcutItem> = listOf(
    QuickAccessShortcutItem(
        id = "nid",
        titleBn = "NID",
        titleEn = "NID",
        icon = Icons.Rounded.Badge,
        colorKey = "blue",
        onClick = { onOpenUrl("NID Service", "https://services.nidw.gov.bd") }
    ),
    QuickAccessShortcutItem(
        id = "passport",
        titleBn = "পাসপোর্ট",
        titleEn = "Passport",
        icon = Icons.AutoMirrored.Rounded.Assignment,
        colorKey = "indigo",
        onClick = { onOpenUrl("Bangladesh e-Passport", "https://epassport.gov.bd") }
    ),
    QuickAccessShortcutItem(
        id = "pcc",
        titleBn = "পুলিশ ক্লিয়ারেন্স",
        titleEn = "Police Clearance",
        icon = Icons.Rounded.Security,
        colorKey = "cyan",
        onClick = { onOpenUrl("Police Clearance", "https://pcc.police.gov.bd") }
    ),
    QuickAccessShortcutItem(
        id = "land",
        titleBn = "ভূমি সেবা",
        titleEn = "Land Service",
        icon = Icons.Rounded.Landscape,
        colorKey = "green",
        onClick = { onOpenUrl("Smart Land Portal", "https://land.gov.bd") }
    ),
    QuickAccessShortcutItem(
        id = "jobs",
        titleBn = "চাকরি ও নিয়োগ",
        titleEn = "Jobs & Recruitment",
        icon = Icons.Rounded.Work,
        colorKey = "amber",
        onClick = { onOpenUrl("Govt Jobs (AllJobs)", "https://alljobs.teletalk.com.bd") }
    ),
    QuickAccessShortcutItem(
        id = "health",
        titleBn = "স্বাস্থ্য সেবা",
        titleEn = "Health Service",
        icon = Icons.Rounded.LocalHospital,
        colorKey = "pink",
        onClick = onOpenHealth
    ),
    QuickAccessShortcutItem(
        id = "education",
        titleBn = "শিক্ষা সেবা",
        titleEn = "Education Service",
        icon = Icons.Rounded.School,
        colorKey = "purple",
        onClick = onOpenEducation
    ),
    QuickAccessShortcutItem(
        id = "more",
        titleBn = "আরও দেখুন",
        titleEn = "See More",
        icon = Icons.Rounded.Apps,
        colorKey = "teal",
        onClick = onOpenAllCategories
    )
)
