package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalGovBdColors

data class QuickAccessShortcutItem(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val icon: ImageVector,
    val colorKey: String,
    val portalUrl: String = "",
    val isOfficialLogoTile: Boolean = true,
    val onClick: () -> Unit
)

@Suppress("UNUSED_PARAMETER")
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
    var isFocused by remember { mutableStateOf(false) }

    val deepNavyBase = Color(0xFF031A38)
    val deepNavySurface = Color(0xFF062347)
    val accentGold = Color(0xFFFACC15)
    val bodyTextColor = Color(0xFFE2ECF8)
    val compactBgBrush = remember(deepNavyBase, deepNavySurface) {
        Brush.horizontalGradient(colors = listOf(deepNavyBase, deepNavySurface))
    }
    val expandedBgBrush = remember(deepNavyBase) { SolidColor(deepNavyBase) }
    val scrimBrush = remember(deepNavyBase) {
        Brush.horizontalGradient(
            0.00f to deepNavyBase.copy(alpha = 0.45f),
            0.38f to deepNavyBase.copy(alpha = 0.22f),
            0.60f to Color.Transparent
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_featured_banner")
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 600.dp
            val aspect16x9Height = maxWidth * (9f / 16f)
            val compactMode = isSearching || isFocused

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (!compactMode) Modifier.heightIn(min = aspect16x9Height)
                        else Modifier
                    )
                    .background(if (compactMode) compactBgBrush else expandedBgBrush)
            ) {
                if (!compactMode) {
                    Image(
                        painter = painterResource(id = R.drawable.img_smart_seba_hero),
                        contentDescription = if (isBangla) {
                            "জাতীয় স্মৃতিসৌধ, বাংলাদেশের মানচিত্র, পতাকা ও ডিজিটাল সেবা নেটওয়ার্ক"
                        } else {
                            "National Martyrs' Memorial, Bangladesh map, flag and digital service network"
                        },
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.Center,
                        modifier = Modifier
                            .matchParentSize()
                            .testTag("hero_bangladesh_visual")
                    )

                    // Light left readability scrim that keeps the uploaded artwork, map, monument & green wave intact
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(scrimBrush)
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .widthIn(max = 840.dp)
                        .fillMaxWidth()
                        .padding(
                            horizontal = 16.dp,
                            vertical = when {
                                compactMode -> 10.dp
                                isWide -> 18.dp
                                else -> 11.dp
                            }
                        ),
                    verticalArrangement = Arrangement.spacedBy(if (isWide) 12.dp else 8.dp)
                ) {
                    if (!compactMode) {
                        Box(modifier = Modifier.fillMaxWidth(if (isWide) 0.56f else 0.66f)) {
                            HeroHeadingAndDescription(
                                isBangla = isBangla,
                                isWide = isWide,
                                accentHighlight = accentGold,
                                bodyTextColor = bodyTextColor
                            )
                        }
                    }

                    HeroMainSearchBar(
                        query = query,
                        onQueryChange = onQueryChange,
                        isBangla = isBangla,
                        isWide = isWide,
                        isFocused = isFocused,
                        onSearchSubmit = onSearchSubmit,
                        onFocusChanged = {
                            isFocused = it
                            onFocusChanged(it)
                        },
                        focusRequester = searchFocusRequester
                    )

                    if (isFocused && query.isEmpty()) {
                        HeroBilingualQuickPromptsRow(
                            isBangla = isBangla,
                            onPromptClick = { prompt ->
                                onQueryChange(prompt)
                            }
                        )
                    }

                    if (!compactMode) {
                        HeroQuickCategoryRow(
                            isBangla = isBangla,
                            isWide = isWide,
                            onQuickPopularClick = onQuickPopularClick,
                            onQuickCitizenClick = onQuickCitizenClick,
                            onQuickForcesClick = onQuickForcesClick,
                            onQuickBanksClick = onQuickBanksClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroHeadingAndDescription(
    isBangla: Boolean,
    isWide: Boolean,
    accentHighlight: Color,
    bodyTextColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = buildAnnotatedString {
                if (isBangla) {
                    append("প্রয়োজনীয় সরকারি সেবা,\nএখন ")
                    withStyle(SpanStyle(color = accentHighlight)) {
                        append("হাতের মুঠোয়")
                    }
                } else {
                    append("Essential Govt Services,\nNow ")
                    withStyle(SpanStyle(color = accentHighlight)) {
                        append("At Your Fingertips")
                    }
                }
            },
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Normal,
                fontSize = if (isWide) 23.sp else 16.sp,
                lineHeight = if (isWide) 29.sp else 20.sp
            ),
            color = Color.White
        )

        Text(
            text = if (isBangla) {
                "সরকারি ওয়েবসাইট, নাগরিক সেবা, বাহিনী, ব্যাংক ও গুরুত্বপূর্ণ সরকারি তথ্য সহজেই খুঁজে নিন।"
            } else {
                "Easily discover government portals, citizen services, forces, banks, and official information."
            },
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = if (isWide) 12.sp else 10.sp,
                lineHeight = if (isWide) 16.5.sp else 13.sp
            ),
            color = bodyTextColor,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Justify
        )
    }
}

@Composable
private fun HeroMainSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    isBangla: Boolean,
    isWide: Boolean,
    isFocused: Boolean,
    onSearchSubmit: () -> Unit,
    onFocusChanged: (Boolean) -> Unit,
    focusRequester: FocusRequester
) {
    val ext = LocalGovBdColors.current
    val focusManager = LocalFocusManager.current
    val barInteraction = remember { MutableInteractionSource() }
    val borderCol by animateColorAsState(
        targetValue = if (isFocused) Color(0xFF10B981) else Color(0xFFE2E8F0).copy(alpha = 0.92f),
        animationSpec = tween(durationMillis = 180),
        label = "search_bar_border"
    )

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color.White,
        border = BorderStroke(if (isFocused) 1.8.dp else 1.dp, borderCol),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(interactionSource = barInteraction, indication = null) {
                focusRequester.requestFocus()
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = if (isWide) 8.dp else 7.dp,
                    end = 5.dp,
                    top = 4.dp,
                    bottom = 4.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (isFocused) Color(0xFFD1FAE5) else Color(0xFFF1F5F9),
                modifier = Modifier.size(if (isWide) 36.dp else 32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = if (isBangla) "সার্চ" else "Search",
                        tint = if (isFocused) Color(0xFF047857) else Color(0xFF0A2458),
                        modifier = Modifier.size(if (isWide) 19.dp else 17.dp)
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
                        text = if (isBangla) {
                            "বাংলা বা ইংরেজিতে সেবা, জেলা বা কোড খুঁজুন..."
                        } else {
                            "Search in Bangla or English: service, district, EIIN..."
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = if (isWide) 13.sp else 11.5.sp
                        ),
                        color = Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFF0F172A),
                        fontWeight = FontWeight.Normal,
                        fontSize = if (isWide) 14.sp else 13.sp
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
                        .size(34.dp)
                        .testTag("home_search_input_clear")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = if (isBangla) "মুছুন" else "Clear",
                                tint = Color(0xFF475569),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(2.dp))
            }

            Surface(
                onClick = {
                    focusManager.clearFocus()
                    onSearchSubmit()
                },
                shape = RoundedCornerShape(50),
                color = Color(0xFF006A4E),
                modifier = Modifier
                    .height(if (isWide) 38.dp else 34.dp)
                    .testTag("hero_search_submit_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = if (isWide) 14.dp else 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (isWide) {
                        Text(
                            text = if (isBangla) "খুঁজুন" else "Search",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = if (isBangla) "খুঁজুন" else "Search",
                        tint = Color.White,
                        modifier = Modifier.size(if (isWide) 16.dp else 17.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroBilingualQuickPromptsRow(
    isBangla: Boolean,
    onPromptClick: (String) -> Unit
) {
    val prompts = remember(isBangla) {
        if (isBangla) {
            listOf("পাসপোর্ট", "NID", "হাসপাতাল", "স্কুল", "জমি ও পর্চা", "৯৯৯", "বিকাশ", "ঢাকা")
        } else {
            listOf("Passport", "এনআইডি", "Hospital", "School", "Land", "999", "bKash", "Dhaka")
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        prompts.forEach { prompt ->
            Surface(
                onClick = { onPromptClick(prompt) },
                shape = RoundedCornerShape(50),
                color = Color(0xCC06283D),
                border = BorderStroke(1.dp, Color(0x8834D399))
            ) {
                Text(
                    text = prompt,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = Color(0xFFECFDF5),
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

private data class HeroQuickPill(
    val id: String,
    val labelBn: String,
    val labelEn: String,
    val icon: ImageVector,
    val iconTint: Color,
    val onClick: () -> Unit
)

@Composable
private fun HeroQuickCategoryRow(
    isBangla: Boolean,
    isWide: Boolean,
    onQuickPopularClick: () -> Unit,
    onQuickCitizenClick: () -> Unit,
    onQuickForcesClick: () -> Unit,
    onQuickBanksClick: () -> Unit
) {
    val pills = remember(onQuickPopularClick, onQuickCitizenClick, onQuickForcesClick, onQuickBanksClick) {
        listOf(
            HeroQuickPill("popular", "জনপ্রিয় সেবা", "Popular", Icons.Rounded.Star, Color(0xFFFACC15), onQuickPopularClick),
            HeroQuickPill("citizen", "নাগরিক সেবা", "Citizen", Icons.Rounded.Groups, Color(0xFF2DD4BF), onQuickCitizenClick),
            HeroQuickPill("forces", "বাহিনী", "Forces", Icons.Rounded.Shield, Color(0xFF93C5FD), onQuickForcesClick),
            HeroQuickPill("banks", "ব্যাংকসমূহ", "Banks", Icons.Rounded.AccountBalance, Color(0xFF5EEAD4), onQuickBanksClick)
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("home_quick_access_strip"),
        horizontalArrangement = Arrangement.spacedBy(if (isWide) 8.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        pills.forEach { pill ->
            Surface(
                onClick = pill.onClick,
                shape = RoundedCornerShape(50),
                color = Color(0xB306283D),
                border = BorderStroke(1.dp, Color(0x785EEAD4)),
                modifier = Modifier
                    .heightIn(min = if (isWide) 34.dp else 30.dp)
                    .testTag("quick_access_${pill.id}")
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = if (isWide) 11.dp else 9.dp,
                        vertical = if (isWide) 6.dp else 5.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = pill.icon,
                        contentDescription = null,
                        tint = pill.iconTint,
                        modifier = Modifier.size(if (isWide) 14.dp else 13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isBangla) pill.labelBn else pill.labelEn,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = if (isWide) 11.5.sp else 10.5.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        softWrap = false
                    )
                }
            }
        }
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
    val rows = remember(shortcuts, cols) { shortcuts.chunked(cols) }
    val headerIconBrush = remember {
        Brush.linearGradient(colors = listOf(Color(0xFF006A4E), Color(0xFF0EA5E9)))
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_quick_access_grid"),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(headerIconBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = if (isBangla) "দ্রুত প্রবেশ করুন" else "Quick Access",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Normal,
                        fontSize = 15.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = ext.softMintBg,
                border = BorderStroke(1.dp, ext.brandPrimary.copy(alpha = 0.22f))
            ) {
                Text(
                    text = if (isBangla) "৮টি প্রধান সেবা" else "8 Shortcuts",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Normal,
                        fontSize = 10.5.sp
                    ),
                    color = ext.brandPrimary,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rowItems.forEach { item ->
                        val style = categoryColorStyle(item.colorKey)
                        val title = if (isBangla) item.titleBn else item.titleEn
                        val cardTopTint = if (ext.isDark) style.circleBg else style.chipBg
                        val surfaceColor = MaterialTheme.colorScheme.surface
                        val tileBgBrush = remember(cardTopTint, surfaceColor) {
                            Brush.linearGradient(colors = listOf(cardTopTint, surfaceColor))
                        }
                        val iconGradBrush = remember(style.iconGradStart, style.iconGradEnd) {
                            Brush.linearGradient(colors = listOf(style.iconGradStart, style.iconGradEnd))
                        }
                        Surface(
                            onClick = item.onClick,
                            shape = RoundedCornerShape(13.dp),
                            color = Color.Transparent,
                            border = BorderStroke(
                                1.dp,
                                style.iconTint.copy(alpha = if (ext.isDark) 0.34f else 0.24f)
                            ),
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("quick_grid_${item.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(tileBgBrush)
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                if (item.isOfficialLogoTile) {
                                    OrganizationLogoView(
                                        logoUrl = "",
                                        fallbackIcon = item.icon,
                                        colorKey = item.colorKey,
                                        contentDescription = title,
                                        size = 34.dp,
                                        isGovtEntity = true,
                                        itemId = item.id,
                                        portalUrl = item.portalUrl
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(iconGradBrush),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = title,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 12.sp,
                                        lineHeight = 15.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = style.iconTint.copy(alpha = 0.75f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                    repeat(cols - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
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
        portalUrl = "https://services.nidw.gov.bd",
        onClick = { onOpenUrl("NID Service", "https://services.nidw.gov.bd") }
    ),
    QuickAccessShortcutItem(
        id = "passport",
        titleBn = "পাসপোর্ট",
        titleEn = "Passport",
        icon = Icons.AutoMirrored.Rounded.Assignment,
        colorKey = "indigo",
        portalUrl = "https://epassport.gov.bd",
        onClick = { onOpenUrl("Bangladesh e-Passport", "https://epassport.gov.bd") }
    ),
    QuickAccessShortcutItem(
        id = "pcc",
        titleBn = "পুলিশ ক্লিয়ারেন্স",
        titleEn = "Police Clearance",
        icon = Icons.Rounded.Security,
        colorKey = "cyan",
        portalUrl = "https://pcc.police.gov.bd",
        onClick = { onOpenUrl("Police Clearance", "https://pcc.police.gov.bd") }
    ),
    QuickAccessShortcutItem(
        id = "land",
        titleBn = "ভূমি সেবা",
        titleEn = "Land Service",
        icon = Icons.Rounded.Landscape,
        colorKey = "green",
        portalUrl = "https://land.gov.bd",
        onClick = { onOpenUrl("Smart Land Portal", "https://land.gov.bd") }
    ),
    QuickAccessShortcutItem(
        id = "jobs",
        titleBn = "চাকরি ও নিয়োগ",
        titleEn = "Jobs & Recruitment",
        icon = Icons.Rounded.Work,
        colorKey = "amber",
        portalUrl = "https://alljobs.teletalk.com.bd",
        onClick = { onOpenUrl("Govt Jobs (AllJobs)", "https://alljobs.teletalk.com.bd") }
    ),
    QuickAccessShortcutItem(
        id = "health",
        titleBn = "স্বাস্থ্য সেবা",
        titleEn = "Health Service",
        icon = Icons.Rounded.LocalHospital,
        colorKey = "pink",
        portalUrl = "https://dghs.gov.bd",
        onClick = onOpenHealth
    ),
    QuickAccessShortcutItem(
        id = "education",
        titleBn = "শিক্ষা সেবা",
        titleEn = "Education Service",
        icon = Icons.Rounded.School,
        colorKey = "purple",
        portalUrl = "https://dshe.gov.bd",
        onClick = onOpenEducation
    ),
    QuickAccessShortcutItem(
        id = "more",
        titleBn = "আরও দেখুন",
        titleEn = "See More",
        icon = Icons.Rounded.Apps,
        colorKey = "teal",
        isOfficialLogoTile = false,
        onClick = onOpenAllCategories
    )
)
