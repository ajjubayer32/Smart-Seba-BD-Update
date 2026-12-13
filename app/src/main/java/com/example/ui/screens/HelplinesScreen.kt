package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPhone
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HelplineFilter
import com.example.model.HelplineItem
import com.example.ui.GovBdUiState
import com.example.ui.components.OrganizationLogoView
import com.example.ui.components.SearchPillBar
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.formatStatCount
import com.example.ui.theme.LocalGovBdColors

private data class HelplineSectorVisual(
    val icon: ImageVector,
    val colorKey: String
)

private fun helplineSectorVisual(item: HelplineItem, index: Int): HelplineSectorVisual =
    when (item.sectorKey.trim().lowercase()) {
        "emergency" -> HelplineSectorVisual(Icons.Rounded.Shield, "red")
        "fire" -> HelplineSectorVisual(Icons.Rounded.LocalFireDepartment, "orange")
        "health" -> HelplineSectorVisual(Icons.Rounded.LocalHospital, "cyan")
        "women_child" -> HelplineSectorVisual(Icons.Rounded.Shield, "pink")
        "child" -> HelplineSectorVisual(Icons.Rounded.ChildCare, "red")
        "disaster" -> HelplineSectorVisual(Icons.Rounded.Thunderstorm, "amber")
        "coastguard" -> HelplineSectorVisual(Icons.Rounded.DirectionsBoat, "indigo")
        "narcotics" -> HelplineSectorVisual(Icons.Rounded.Security, "red")
        "citizen" -> HelplineSectorVisual(Icons.Rounded.SupportAgent, "green")
        "legal" -> HelplineSectorVisual(Icons.Rounded.Gavel, "purple")
        "anti_corruption" -> HelplineSectorVisual(Icons.Rounded.VerifiedUser, "amber")
        "land" -> HelplineSectorVisual(Icons.Rounded.Landscape, "teal")
        "passport" -> HelplineSectorVisual(Icons.Rounded.Badge, "indigo")
        "expatriate" -> HelplineSectorVisual(Icons.Rounded.FlightTakeoff, "teal")
        "power" -> HelplineSectorVisual(Icons.Rounded.Bolt, "amber")
        "telecom" -> HelplineSectorVisual(Icons.Rounded.Wifi, "blue")
        "transport" -> HelplineSectorVisual(Icons.Rounded.DirectionsBoat, "cyan")
        "pension" -> HelplineSectorVisual(Icons.Rounded.Savings, "green")
        "welfare" -> HelplineSectorVisual(Icons.Rounded.Groups, "purple")
        "procurement" -> HelplineSectorVisual(Icons.Rounded.ReceiptLong, "blue")
        "info" -> HelplineSectorVisual(Icons.Rounded.Info, "indigo")
        else -> {
            val palette = listOf("blue", "amber", "purple", "teal", "indigo", "green")
            HelplineSectorVisual(Icons.Rounded.LocalPhone, palette[index % palette.size])
        }
    }

@Composable
fun HelplinesScreen(
    uiState: GovBdUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (HelplineFilter) -> Unit,
    onDialNumber: (String) -> Unit,
    onCopyNumber: (String) -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit = { _, _ -> },
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val isBangla = uiState.isBangla
    val helplines = uiState.filteredHelplines

    // Urgent Priority First: 999 -> Urgent emergency lines (102, 16263, 109, 1098, 1090, 16111, DNC) -> 333 -> Department helplines
    val heroEmergency999 = remember(helplines) { helplines.firstOrNull { it.isHeroEmergency } }
    val urgentHelplines = remember(helplines) { helplines.filter { it.isUrgentPriority && !it.isHeroEmergency } }
    val heroCitizen333 = remember(helplines) { helplines.firstOrNull { it.isHeroCitizen } }
    val citizenHelplines = remember(helplines) { helplines.filter { !it.isHeroEmergency && !it.isHeroCitizen && !it.isUrgentPriority } }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .testTag("helplines_lazy_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Atmospheric Emergency & Hotline Hero Banner
            item(key = "helplines_hero", contentType = "helplines_hero") {
                val heroBgBrush = remember(ext.isDark) {
                    Brush.linearGradient(
                        colors = if (ext.isDark) {
                            listOf(Color(0xFF4A1216), Color(0xFF17274F), Color(0xFF0A4738))
                        } else {
                            listOf(Color(0xFF9E1C24), Color(0xFF173B8C), Color(0xFF006A4E))
                        }
                    )
                }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(heroBgBrush)
                            .drawBehind {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.08f),
                                    radius = size.height * 0.65f,
                                    center = Offset(size.width * 0.92f, size.height * 0.18f)
                                )
                                drawCircle(
                                    color = Color(0xFFFFD54F).copy(alpha = 0.11f),
                                    radius = size.height * 0.34f,
                                    center = Offset(size.width * 0.78f, size.height * 0.88f)
                                )
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.16f),
                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.30f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF4ADE80))
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = if (isBangla) {
                                                "${formatStatCount(uiState.helplines.size, true)}টি জাতীয় হেল্পলাইন • ২৪/৭"
                                            } else {
                                                "${uiState.helplines.size} National Helplines • 24/7"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                            color = Color.White
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = ext.yellowAccent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isBangla) "অফিসিয়াল ডিরেক্টরি" else "Official Directory",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                        color = Color.White.copy(alpha = 0.90f)
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalPhone,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isBangla) "জরুরি ও সরকারি হেল্পলাইন" else "Emergency & Govt Helplines",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 16.5.sp
                                        ),
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (isBangla) {
                                            "টোল-ফ্রি, জরুরি উদ্ধার ও নাগরিক সেবা হটলাইন ও বিস্তারিত তথ্য"
                                        } else {
                                            "Urgent rescue, toll-free hotlines & service details"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.88f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Search Bar
            item(key = "helpline_search", contentType = "helpline_search") {
                SearchPillBar(
                    query = uiState.helplineSearchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = if (isBangla) {
                        "হটলাইন খুঁজুন (৯৯৯, ১০২, স্বাস্থ্য, ভূমি, সুপ্রীম কোর্ট)..."
                    } else {
                        "Search hotline (999, 102, fire, health, land, legal)..."
                    },
                    testTag = "helpline_search_input"
                )
            }

            // Filter Chips
            item(key = "helpline_filters", contentType = "helpline_filters") {
                val filters = remember(isBangla) {
                    listOf(
                        Triple(HelplineFilter.ALL, if (isBangla) "সকল হেল্পলাইন (All)" else "All Helplines", "blue"),
                        Triple(HelplineFilter.EMERGENCY, if (isBangla) "অতি জরুরি সেবা" else "Urgent Emergency", "red"),
                        Triple(HelplineFilter.CITIZEN_INFO, if (isBangla) "নাগরিক ও বিভাগীয় (333)" else "Citizen & Dept (333)", "green"),
                        Triple(HelplineFilter.HEALTH_LEGAL, if (isBangla) "স্বাস্থ্য ও আইনি" else "Health & Legal", "purple")
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    filters.forEach { (filter, label, colorKey) ->
                            val selected = uiState.selectedHelplineFilter == filter
                            val chipStyle = categoryColorStyle(colorKey)
                            Surface(
                                onClick = { onSelectFilter(filter) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) chipStyle.iconGradEnd else chipStyle.chipBg,
                                border = if (selected) null else BorderStroke(1.dp, chipStyle.iconTint.copy(alpha = 0.25f)),
                                modifier = Modifier.testTag("helpline_filter_${filter.name.lowercase()}")
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Normal
                                    ),
                                    color = if (selected) Color.White else chipStyle.iconTint,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
            }

            // TIER 1: Hero 999 Card (Highest Emergency Priority)
            if (heroEmergency999 != null) {
                item(key = "hero_999", contentType = "hero_999") {
                    HeroEmergency999Card(
                        item = heroEmergency999,
                        isBangla = isBangla,
                        onDial = { onDialNumber(heroEmergency999.number) },
                        onCopy = { onCopyNumber(heroEmergency999.number) },
                        onOpenPortal = {
                            if (heroEmergency999.websiteUrl.isNotBlank()) {
                                onOpenUrl(
                                    if (isBangla) heroEmergency999.titleBn else heroEmergency999.titleEn,
                                    heroEmergency999.websiteUrl
                                )
                            }
                        }
                    )
                }
            }

            // TIER 1B: Urgent Life-Saving & Rescue Helplines (102, 16263, 109, 1098, 1090, 16111, DNC)
            if (urgentHelplines.isNotEmpty()) {
                item(key = "urgent_section_header", contentType = "section_header") {
                    HelplineSectionHeader(
                        title = if (isBangla) "অতি জরুরি ও জীবনরক্ষাকারী হেল্পলাইন" else "Urgent & Life-Saving Helplines",
                        badge = if (isBangla) {
                            "${formatStatCount(urgentHelplines.size, true)}টি জরুরি"
                        } else {
                            "${urgentHelplines.size} Urgent"
                        },
                        icon = Icons.Rounded.WarningAmber,
                        colorKey = "red"
                    )
                }

                itemsIndexed(
                    items = urgentHelplines,
                    key = { _, it -> "urgent_helpline_${it.number}" },
                    contentType = { _, _ -> "helpline_card" }
                ) { index, item ->
                    val visual = helplineSectorVisual(item, index)
                    StandardHelplineCard(
                        item = item,
                        sectorIcon = visual.icon,
                        colorKey = visual.colorKey,
                        isBangla = isBangla,
                        onDial = { onDialNumber(item.number) },
                        onCopy = { onCopyNumber(item.number) },
                        onOpenPortal = {
                            if (item.websiteUrl.isNotBlank()) {
                                onOpenUrl(if (isBangla) item.titleBn else item.titleEn, item.websiteUrl)
                            }
                        }
                    )
                }
            }

            // TIER 2: Hero 333 + Citizen & Department Helplines
            if (heroCitizen333 != null || citizenHelplines.isNotEmpty()) {
                item(key = "citizen_section_header", contentType = "section_header") {
                    val count = (if (heroCitizen333 != null) 1 else 0) + citizenHelplines.size
                    HelplineSectionHeader(
                        title = if (isBangla) "নাগরিক সেবা ও বিভাগীয় হেল্পলাইন" else "Citizen & Departmental Helplines",
                        badge = if (isBangla) {
                            "${formatStatCount(count, true)}টি হেল্পলাইন"
                        } else {
                            "$count Hotlines"
                        },
                        icon = Icons.Rounded.SupportAgent,
                        colorKey = "blue"
                    )
                }
            }

            if (heroCitizen333 != null) {
                item(key = "hero_333", contentType = "hero_333") {
                    HeroCitizen333Card(
                        item = heroCitizen333,
                        isBangla = isBangla,
                        onDial = { onDialNumber(heroCitizen333.number) },
                        onCopy = { onCopyNumber(heroCitizen333.number) },
                        onOpenPortal = {
                            if (heroCitizen333.websiteUrl.isNotBlank()) {
                                onOpenUrl(
                                    if (isBangla) heroCitizen333.titleBn else heroCitizen333.titleEn,
                                    heroCitizen333.websiteUrl
                                )
                            }
                        }
                    )
                }
            }

            if (citizenHelplines.isNotEmpty()) {
                itemsIndexed(
                    items = citizenHelplines,
                    key = { _, it -> "citizen_helpline_${it.number}" },
                    contentType = { _, _ -> "helpline_card" }
                ) { index, item ->
                    val visual = helplineSectorVisual(item, index)
                    StandardHelplineCard(
                        item = item,
                        sectorIcon = visual.icon,
                        colorKey = visual.colorKey,
                        isBangla = isBangla,
                        onDial = { onDialNumber(item.number) },
                        onCopy = { onCopyNumber(item.number) },
                        onOpenPortal = {
                            if (item.websiteUrl.isNotBlank()) {
                                onOpenUrl(if (isBangla) item.titleBn else item.titleEn, item.websiteUrl)
                            }
                        }
                    )
                }
            }

            // Misuse Warning Card
            item(key = "helpline_misuse_warning", contentType = "helpline_warning") {
                val amberStyle = categoryColorStyle("amber")
                val surfaceColor = MaterialTheme.colorScheme.surface
                val cardWash = if (ext.isDark) amberStyle.chipBg.copy(alpha = 0.55f) else amberStyle.chipBg
                val warningWashBrush = remember(cardWash, surfaceColor) {
                    Brush.verticalGradient(colors = listOf(cardWash, surfaceColor))
                }
                val warningIconBrush = remember(amberStyle.iconGradStart, amberStyle.iconGradEnd) {
                    Brush.linearGradient(colors = listOf(amberStyle.iconGradStart, amberStyle.iconGradEnd))
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = surfaceColor,
                    border = BorderStroke(1.dp, amberStyle.iconTint.copy(alpha = 0.26f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(warningWashBrush)
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(warningIconBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBangla) "জরুরি নম্বরের অপব্যবহার দণ্ডনীয় অপরাধ" else "Misuse of Emergency Numbers is Punishable",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isBangla) {
                                        "জরুরি হেল্পলাইনে মিথ্যা বা হয়রানিমূলক কল করা আইনত দণ্ডনীয় অপরাধ। প্রকৃত প্রয়োজনে অন্যকে সেবা পেতে সহায়তা করুন।"
                                    } else {
                                        "Making false or prank calls to national emergency hotlines is punishable by law. Please keep lines free for citizens in real need."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Justify
                                )
                            }
                        }
                    }
                }
            }

            item(key = "helpline_bottom_spacer", contentType = "spacer") { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun HelplineSectionHeader(
    title: String,
    badge: String,
    icon: ImageVector,
    colorKey: String
) {
    val style = categoryColorStyle(colorKey)
    val iconBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.linearGradient(colors = listOf(style.iconGradStart, style.iconGradEnd))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Normal,
                    fontSize = 15.5.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(50),
            color = style.circleBg,
            border = BorderStroke(1.dp, style.iconTint.copy(alpha = 0.24f))
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                color = style.iconTint,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HotlineDetailsPanel(
    item: HelplineItem,
    colorKey: String,
    isBangla: Boolean
) {
    val ext = LocalGovBdColors.current
    val style = categoryColorStyle(colorKey)
    val panelBg = if (ext.isDark) style.circleBg.copy(alpha = 0.42f) else style.circleBg.copy(alpha = 0.68f)
    val detailBody = if (isBangla) {
        item.detailsBn.ifBlank { item.descriptionBn }
    } else {
        item.detailsEn.ifBlank { item.descriptionEn }
    }
    val displayNum = if (isBangla) item.displayNumberBn else item.number

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = panelBg,
        border = BorderStroke(1.dp, style.iconTint.copy(alpha = 0.20f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("helpline_details_${item.number}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = style.iconTint,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (isBangla) "হটলাইন বিস্তারিত" else "Hotline Details",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                        color = style.iconTint
                    )
                }
                val scheduleText = if (isBangla) item.footerInfoBn else item.footerInfoEn
                if (scheduleText.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = scheduleText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(
                thickness = 0.6.dp,
                color = style.iconTint.copy(alpha = 0.16f)
            )

            // Primary Hotline & Alt/Abroad/WhatsApp numbers (full display without truncation)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Dialpad,
                    contentDescription = null,
                    tint = style.iconTint,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(14.dp)
                )
                Text(
                    text = if (isBangla) "হটলাইন নম্বর: $displayNum" else "Hotline: $displayNum",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }

            if (item.altNumbersBn.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalPhone,
                        contentDescription = null,
                        tint = style.iconTint,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(14.dp)
                    )
                    Text(
                        text = item.altNumbersBn,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (item.domainDisplay.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        tint = style.iconTint,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(14.dp)
                    )
                    Text(
                        text = if (isBangla) {
                            "ওয়েবসাইট: ${item.domainDisplay}"
                        } else {
                            "Website: ${item.domainDisplay}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                        color = style.iconTint,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Text(
                text = detailBody,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.5.sp,
                    lineHeight = 18.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Justify
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroEmergency999Card(
    item: HelplineItem,
    isBangla: Boolean,
    onDial: () -> Unit,
    onCopy: () -> Unit,
    onOpenPortal: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val redStyle = categoryColorStyle("red")
    val surfaceColor = MaterialTheme.colorScheme.surface
    val cardWash = if (ext.isDark) redStyle.chipBg.copy(alpha = 0.65f) else redStyle.chipBg
    val washBrush = remember(cardWash, surfaceColor) {
        Brush.verticalGradient(colors = listOf(cardWash, surfaceColor))
    }
    val topBarBrush = remember(redStyle.iconGradStart, redStyle.iconGradEnd) {
        Brush.horizontalGradient(colors = listOf(redStyle.iconGradStart, redStyle.iconGradEnd))
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(1.5.dp, ext.emergencyBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("helpline_card_999")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(washBrush)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(topBarBrush)
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FlowRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ext.emergencyBg,
                            border = BorderStroke(0.8.dp, ext.emergencyBorder)
                        ) {
                            Text(
                                text = if (isBangla) item.badgeLeftBn else item.badgeLeftEn,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = ext.emergencyAccent,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ext.amberBg,
                            border = BorderStroke(0.8.dp, ext.amberText.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = if (isBangla) item.badgeRightBn else item.badgeRightEn,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = ext.amberText,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.testTag("copy_999_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "Copy 999",
                            tint = ext.emergencyAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val heroNumber = if (isBangla) item.displayNumberBn else item.number
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val compactHero = maxWidth < 310.dp || heroNumber.length > 6
                    if (compactHero) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OrganizationLogoView(
                                    logoUrl = item.logoUrl,
                                    fallbackIcon = Icons.Rounded.Shield,
                                    colorKey = "red",
                                    contentDescription = if (isBangla) item.titleBn else item.titleEn,
                                    size = 50.dp,
                                    isGovtEntity = false,
                                    itemId = "helpline_${item.number}",
                                    portalUrl = item.websiteUrl
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isBangla) item.titleBn else item.titleEn,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isBangla) item.ministryBn else item.ministryEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ext.emergencyBg,
                                border = BorderStroke(1.dp, ext.emergencyBorder)
                            ) {
                                Text(
                                    text = heroNumber,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Normal
                                    ),
                                    color = ext.emergencyAccent,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OrganizationLogoView(
                                logoUrl = item.logoUrl,
                                fallbackIcon = Icons.Rounded.Shield,
                                colorKey = "red",
                                contentDescription = if (isBangla) item.titleBn else item.titleEn,
                                size = 52.dp,
                                isGovtEntity = false,
                                itemId = "helpline_${item.number}",
                                portalUrl = item.websiteUrl
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBangla) item.titleBn else item.titleEn,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isBangla) item.ministryBn else item.ministryEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = heroNumber,
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Normal
                                ),
                                color = ext.emergencyAccent,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val tags = if (isBangla) item.subTagsBn else item.subTagsEn
                if (tags.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        tags.forEachIndexed { index, tag ->
                            val (tagIcon, tagStyleKey) = when (index) {
                                0 -> Icons.Rounded.LocalPolice to "indigo"
                                1 -> Icons.Rounded.LocalFireDepartment to "orange"
                                else -> Icons.Rounded.LocalHospital to "red"
                            }
                            val tagStyle = categoryColorStyle(tagStyleKey)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = tagStyle.circleBg,
                                border = BorderStroke(1.dp, tagStyle.iconTint.copy(alpha = 0.22f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = tagIcon,
                                        contentDescription = null,
                                        tint = tagStyle.iconTint,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                HotlineDetailsPanel(
                    item = item,
                    colorKey = "red",
                    isBangla = isBangla
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onDial,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFC02626),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("call_999_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalPhone,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isBangla) item.ctaBn else item.ctaEn,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                        maxLines = 2
                    )
                }

                if (item.websiteUrl.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onOpenPortal,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, redStyle.iconTint.copy(alpha = 0.36f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = redStyle.iconTint),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("helpline_portal_${item.number}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBangla) "পোর্টাল ভিজিট করুন" else "Visit Portal",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroCitizen333Card(
    item: HelplineItem,
    isBangla: Boolean,
    onDial: () -> Unit,
    onCopy: () -> Unit,
    onOpenPortal: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val greenStyle = categoryColorStyle("green")
    val surfaceColor = MaterialTheme.colorScheme.surface
    val cardWash = if (ext.isDark) greenStyle.chipBg.copy(alpha = 0.65f) else greenStyle.chipBg
    val washBrush = remember(cardWash, surfaceColor) {
        Brush.verticalGradient(colors = listOf(cardWash, surfaceColor))
    }
    val topBarBrush = remember(greenStyle.iconGradStart, greenStyle.iconGradEnd) {
        Brush.horizontalGradient(colors = listOf(greenStyle.iconGradStart, greenStyle.iconGradEnd))
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(1.5.dp, greenStyle.iconTint.copy(alpha = if (ext.isDark) 0.42f else 0.32f)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("helpline_card_333")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(washBrush)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(topBarBrush)
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FlowRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ext.softMintBg,
                            border = BorderStroke(0.8.dp, greenStyle.iconTint.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = if (isBangla) item.badgeLeftBn else item.badgeLeftEn,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = ext.softMintText,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = greenStyle.circleBg,
                            border = BorderStroke(0.8.dp, greenStyle.iconTint.copy(alpha = 0.20f))
                        ) {
                            Text(
                                text = if (isBangla) item.badgeRightBn else item.badgeRightEn,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = greenStyle.iconTint,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.testTag("copy_333_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "Copy 333",
                            tint = greenStyle.iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val heroNumber = if (isBangla) item.displayNumberBn else item.number
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val compactHero = maxWidth < 310.dp || heroNumber.length > 6
                    if (compactHero) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OrganizationLogoView(
                                    logoUrl = item.logoUrl,
                                    fallbackIcon = Icons.Rounded.SupportAgent,
                                    colorKey = "green",
                                    contentDescription = if (isBangla) item.titleBn else item.titleEn,
                                    size = 50.dp,
                                    isGovtEntity = false,
                                    itemId = "helpline_${item.number}",
                                    portalUrl = item.websiteUrl
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isBangla) item.titleBn else item.titleEn,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isBangla) item.ministryBn else item.ministryEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ext.softMintBg,
                                border = BorderStroke(1.dp, greenStyle.iconTint.copy(alpha = 0.28f))
                            ) {
                                Text(
                                    text = heroNumber,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Normal
                                    ),
                                    color = ext.brandPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OrganizationLogoView(
                                logoUrl = item.logoUrl,
                                fallbackIcon = Icons.Rounded.SupportAgent,
                                colorKey = "green",
                                contentDescription = if (isBangla) item.titleBn else item.titleEn,
                                size = 52.dp,
                                isGovtEntity = false,
                                itemId = "helpline_${item.number}",
                                portalUrl = item.websiteUrl
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBangla) item.titleBn else item.titleEn,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isBangla) item.ministryBn else item.ministryEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = heroNumber,
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Normal
                                ),
                                color = ext.brandPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                HotlineDetailsPanel(
                    item = item,
                    colorKey = "green",
                    isBangla = isBangla
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onDial,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = greenStyle.iconGradEnd,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("call_333_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalPhone,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isBangla) item.ctaBn else item.ctaEn,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                        maxLines = 2
                    )
                }

                if (item.websiteUrl.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onOpenPortal,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, greenStyle.iconTint.copy(alpha = 0.36f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = greenStyle.iconTint),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("helpline_portal_${item.number}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBangla) "পোর্টাল ভিজিট করুন" else "Visit Portal",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StandardHelplineCard(
    item: HelplineItem,
    sectorIcon: ImageVector,
    colorKey: String,
    isBangla: Boolean,
    onDial: () -> Unit,
    onCopy: () -> Unit,
    onOpenPortal: () -> Unit
) {
    val ext = LocalGovBdColors.current
    val style = categoryColorStyle(colorKey)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val cardWash = if (ext.isDark) style.chipBg.copy(alpha = 0.55f) else style.chipBg
    val washBrush = remember(cardWash, surfaceColor) {
        Brush.verticalGradient(colors = listOf(cardWash, surfaceColor))
    }
    val topBarBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.horizontalGradient(colors = listOf(style.iconGradStart, style.iconGradEnd))
    }
    val numberText = if (isBangla) item.displayNumberBn else item.number

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(
            width = if (item.isUrgentPriority) 1.3.dp else 1.dp,
            color = style.iconTint.copy(alpha = if (item.isUrgentPriority) 0.42f else if (ext.isDark) 0.30f else 0.22f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 1.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("helpline_card_${item.number}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(washBrush)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(topBarBrush)
            )
            Column(modifier = Modifier.padding(14.dp)) {
                // Row 1: Logo + Ministry + Title + Copy icon (clean mobile spacing)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    OrganizationLogoView(
                        logoUrl = item.logoUrl,
                        fallbackIcon = sectorIcon,
                        colorKey = colorKey,
                        contentDescription = if (isBangla) item.titleBn else item.titleEn,
                        size = 48.dp,
                        isGovtEntity = false,
                        itemId = "helpline_${item.number}",
                        portalUrl = item.websiteUrl
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = style.circleBg
                        ) {
                            Text(
                                text = if (isBangla) item.ministryBn else item.ministryEn,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = style.iconTint,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = if (isBangla) item.titleBn else item.titleEn,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Normal,
                                fontSize = 15.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isBangla) item.titleEn else item.titleBn,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.testTag("copy_${item.number}_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "Copy ${item.number}",
                            tint = style.iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Row 2: Full-width dedicated Helpline Number bar so even long numbers (+8801...) never clip
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = style.circleBg.copy(alpha = if (ext.isDark) 0.50f else 0.72f),
                    border = BorderStroke(1.dp, style.iconTint.copy(alpha = 0.24f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = style.iconGradEnd,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalPhone,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = numberText,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 14.sp,
                                        letterSpacing = 0.3.sp
                                    ),
                                    color = Color.White,
                                    softWrap = true
                                )
                            }
                        }

                        if (item.isUrgentPriority) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ext.emergencyBg,
                                border = BorderStroke(0.6.dp, ext.emergencyBorder),
                                modifier = Modifier.align(Alignment.CenterVertically)
                            ) {
                                Text(
                                    text = if (isBangla) "অতি জরুরি" else "Urgent",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                    color = ext.emergencyAccent,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        val rightBadge = if (isBangla) item.badgeRightBn else item.badgeRightEn
                        if (rightBadge.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.6.dp, style.iconTint.copy(alpha = 0.22f)),
                                modifier = Modifier.align(Alignment.CenterVertically)
                            ) {
                                Text(
                                    text = rightBadge,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                    color = style.iconTint,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                HotlineDetailsPanel(
                    item = item,
                    colorKey = colorKey,
                    isBangla = isBangla
                )

                Spacer(modifier = Modifier.height(12.dp))

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val hasPortal = item.websiteUrl.isNotBlank()
                    val useStacked = hasPortal && maxWidth < 360.dp
                    if (!hasPortal) {
                        Button(
                            onClick = onDial,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = style.iconGradEnd,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("call_${item.number}_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalPhone,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBangla) item.ctaBn else item.ctaEn,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                                maxLines = 2
                            )
                        }
                    } else if (useStacked) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenPortal,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, style.iconTint.copy(alpha = 0.35f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = style.iconTint),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("helpline_portal_${item.number}")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isBangla) "পোর্টাল ভিজিট করুন" else "Visit Portal",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                                    maxLines = 2
                                )
                            }
                            Button(
                                onClick = onDial,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = style.iconGradEnd,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("call_${item.number}_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalPhone,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isBangla) item.ctaBn else item.ctaEn,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                                    maxLines = 2
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = onOpenPortal,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, style.iconTint.copy(alpha = 0.35f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = style.iconTint),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("helpline_portal_${item.number}")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isBangla) "পোর্টাল ভিজিট করুন" else "Visit Portal",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 2
                                )
                            }

                            Button(
                                onClick = onDial,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = style.iconGradEnd,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("call_${item.number}_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalPhone,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isBangla) item.ctaBn else item.ctaEn,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
