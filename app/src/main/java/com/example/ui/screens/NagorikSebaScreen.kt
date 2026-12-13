package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPhone
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GovDirectoryRepository
import com.example.model.NagorikSebaItem
import com.example.model.NagorikSebaTopic
import com.example.ui.components.OrganizationLogoView
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.formatStatCount
import com.example.ui.theme.LocalGovBdColors

private data class NagorikQuickPrompt(
    val labelBn: String,
    val labelEn: String,
    val query: String,
    val icon: ImageVector
)

private val NAGORIK_QUICK_PROMPTS = listOf(
    NagorikQuickPrompt("NID সেবা", "NID", "NID", Icons.Rounded.Badge),
    NagorikQuickPrompt("জন্ম নিবন্ধন", "Birth Cert", "জন্ম নিবন্ধন", Icons.Rounded.VerifiedUser),
    NagorikQuickPrompt("পাসপোর্ট", "Passport", "পাসপোর্ট", Icons.Rounded.Public),
    NagorikQuickPrompt("নাগরিক সনদ", "Citizen Cert", "নাগরিক সনদ", Icons.Rounded.ReceiptLong),
    NagorikQuickPrompt("ট্যাক্স / e-TIN", "Tax / e-TIN", "ট্যাক্স", Icons.Rounded.AccountBalance),
    NagorikQuickPrompt("ভূমি সেবা", "Land", "ভূমি", Icons.Rounded.Map),
    NagorikQuickPrompt("পুলিশ ক্লিয়ারেন্স", "PCC", "পুলিশ ক্লিয়ারেন্স", Icons.Rounded.LocalPolice),
    NagorikQuickPrompt("বিল / বিকাশ", "Bills / MFS", "বিল", Icons.Rounded.AccountBalanceWallet)
)

private fun nagorikTopicIcon(topic: NagorikSebaTopic): ImageVector = when (topic) {
    NagorikSebaTopic.IDENTITY -> Icons.Rounded.Badge
    NagorikSebaTopic.LAND_TAX -> Icons.Rounded.Map
    NagorikSebaTopic.UTILITY_TRANSPORT -> Icons.Rounded.DirectionsCar
    NagorikSebaTopic.FINANCE_COURIER -> Icons.Rounded.AccountBalanceWallet
    NagorikSebaTopic.HEALTH_SOCIAL -> Icons.Rounded.LocalHospital
    NagorikSebaTopic.EDUCATION_LEGAL -> Icons.Rounded.School
}

@Immutable
data class NagorikSebaDirectoryMemo(
    val totalCount: Int,
    val govtCount: Int,
    val privateCount: Int,
    val filtered: List<NagorikSebaItem>,
    val rows: List<List<NagorikSebaItem>>,
    val hasActiveFilter: Boolean
)

@Composable
fun rememberNagorikSebaDirectoryMemo(
    allItems: List<NagorikSebaItem>,
    query: String,
    selectedScope: String,
    selectedTopicId: String,
    enableTypoTolerantSearch: Boolean,
    isWide: Boolean
): NagorikSebaDirectoryMemo {
    val counts = remember(allItems) {
        val total = allItems.size
        val govt = allItems.count { !it.isPrivate }
        val priv = total - govt
        Triple(total, govt, priv)
    }
    val filtered = remember(allItems, query, selectedScope, selectedTopicId, enableTypoTolerantSearch) {
        val scopedItems = when (selectedScope) {
            "govt" -> allItems.filter { !it.isPrivate }
            "private" -> allItems.filter { it.isPrivate }
            else -> allItems
        }
        val topicScoped = if (selectedTopicId == "all") {
            scopedItems
        } else {
            scopedItems.filter { it.topic.id == selectedTopicId }
        }
        if (query.isBlank()) {
            topicScoped
        } else {
            topicScoped.filter {
                GovDirectoryRepository.matchesNagorikSebaSearch(
                    item = it,
                    rawQuery = query,
                    enableTypoTolerance = enableTypoTolerantSearch
                )
            }
        }
    }
    val rows = remember(filtered, isWide) {
        filtered.chunked(if (isWide) 2 else 1)
    }
    val hasActiveFilter = selectedScope != "all" || selectedTopicId != "all" || query.isNotBlank()
    return remember(counts, filtered, rows, hasActiveFilter) {
        NagorikSebaDirectoryMemo(
            totalCount = counts.first,
            govtCount = counts.second,
            privateCount = counts.third,
            filtered = filtered,
            rows = rows,
            hasActiveFilter = hasActiveFilter
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.renderNagorikSebaDirectory(
    allItems: List<NagorikSebaItem>,
    precomputedMemo: NagorikSebaDirectoryMemo? = null,
    query: String,
    onQuickQuery: (String) -> Unit,
    selectedScope: String, // "all", "govt", "private"
    onSelectScope: (String) -> Unit,
    selectedTopicId: String, // "all" or NagorikSebaTopic.id
    onSelectTopicId: (String) -> Unit,
    onResetFilters: () -> Unit,
    enableTypoTolerantSearch: Boolean,
    isBangla: Boolean,
    isWide: Boolean,
    pinnedSet: Set<String>,
    onTogglePin: (String) -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit,
    onDialNumber: (String) -> Unit
) {
    val totalCount = precomputedMemo?.totalCount ?: allItems.size
    val govtCount = precomputedMemo?.govtCount ?: allItems.count { !it.isPrivate }
    val privateCount = precomputedMemo?.privateCount ?: allItems.count { it.isPrivate }

    val filtered = precomputedMemo?.filtered ?: run {
        val scopedItems = when (selectedScope) {
            "govt" -> allItems.filter { !it.isPrivate }
            "private" -> allItems.filter { it.isPrivate }
            else -> allItems
        }
        val topicScoped = if (selectedTopicId == "all") {
            scopedItems
        } else {
            scopedItems.filter { it.topic.id == selectedTopicId }
        }
        if (query.isBlank()) {
            topicScoped
        } else {
            topicScoped.filter {
                GovDirectoryRepository.matchesNagorikSebaSearch(
                    item = it,
                    rawQuery = query,
                    enableTypoTolerance = enableTypoTolerantSearch
                )
            }
        }
    }
    val hasActiveFilter = precomputedMemo?.hasActiveFilter ?: (selectedScope != "all" || selectedTopicId != "all" || query.isNotBlank())

    // 1. Hero Overview Banner (matching School / Hub style)
    item(key = "nagorik_hero_banner", contentType = "nagorik_hero_banner") {
        val ext = LocalGovBdColors.current
        val heroBrush = remember(ext.isDark) {
            Brush.linearGradient(
                colors = if (ext.isDark) {
                    listOf(Color(0xFF062C2B), Color(0xFF0A4D43), Color(0xFF0F6B5D))
                } else {
                    listOf(Color(0xFF005B4F), Color(0xFF00796B), Color(0xFF0284C7))
                }
            )
        }

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
            elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("nagorik_seba_overview_banner")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(heroBrush)
                    .drawBehind {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = size.height * 0.76f,
                            center = Offset(size.width * 0.94f, size.height * 0.12f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.15f),
                            radius = size.height * 0.52f,
                            center = Offset(size.width * 0.90f, size.height * 0.16f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        drawCircle(
                            color = Color(0xFFFFD54F).copy(alpha = 0.12f),
                            radius = size.height * 0.36f,
                            center = Offset(size.width * 0.12f, size.height * 0.90f)
                        )
                    }
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.30f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = Color(0xFFFFE082),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (isBangla) "নাগরিক পোর্টাল • সরকারি ও বেসরকারি" else "CITIZEN HUB • GOVT & PRIVATE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.5.sp,
                                        letterSpacing = 0.4.sp
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFFFD54F).copy(alpha = 0.22f),
                            border = BorderStroke(0.8.dp, Color(0xFFFFE082).copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = if (isBangla) "${formatStatCount(totalCount, true)}টি সেবা" else "$totalCount Services",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = Color(0xFFFFF8E1),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.5.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.20f),
                            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.36f)),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isBangla) "নাগরিক সেবা ডিরেক্টরি" else "Citizen Daily Services",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 19.sp,
                                    lineHeight = 25.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = if (isBangla) {
                                    "NID, জন্ম নিবন্ধন, পাসপোর্ট, সনদ, ট্যাক্স, ভূমি, পুলিশ ক্লিয়ারেন্স ও দৈনন্দিন সরকারি-বেসরকারি সেবা"
                                } else {
                                    "NID, Birth Registration, Passport, Certificates, Tax, Land, Police Clearance & daily portals"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp
                                ),
                                color = Color.White.copy(alpha = 0.92f),
                                textAlign = TextAlign.Justify
                            )
                        }
                    }

                    // Frosted Stats Strip
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.24f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val stats = listOf(
                            Triple(if (isBangla) "মোট সেবা" else "Total", formatStatCount(totalCount, isBangla), Icons.Rounded.Apps),
                            Triple(if (isBangla) "সরকারি" else "Govt", formatStatCount(govtCount, isBangla), Icons.Rounded.AccountBalance),
                            Triple(if (isBangla) "বেসরকারি" else "Private", formatStatCount(privateCount, isBangla), Icons.Rounded.Bolt)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            stats.forEachIndexed { idx, (label, value, _) ->
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = value,
                                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                        color = Color.White.copy(alpha = 0.88f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                if (idx < stats.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .width(0.8.dp)
                                            .height(22.dp)
                                            .background(Color.White.copy(alpha = 0.24f))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 2. Quick-Access Popular Daily Services Strip
    item(key = "nagorik_quick_strip", contentType = "nagorik_quick_strip") {
        val ext = LocalGovBdColors.current
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = ext.brandPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isBangla) "দ্রুত জনপ্রিয় নাগরিক সেবা" else "Quick Daily Services",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NAGORIK_QUICK_PROMPTS.forEach { prompt ->
                    val label = if (isBangla) prompt.labelBn else prompt.labelEn
                    val active = query.equals(prompt.query, ignoreCase = true)
                    Surface(
                        onClick = {
                            onQuickQuery(if (active) "" else prompt.query)
                        },
                        shape = RoundedCornerShape(50),
                        color = if (active) ext.brandPrimary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (active) ext.brandPrimary else ext.cardBorder
                        ),
                        modifier = Modifier.testTag("nagorik_quick_${prompt.query}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = prompt.icon,
                                contentDescription = null,
                                tint = if (active) Color.White else ext.brandPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }

    // 3. Scope (All / Govt / Private) & Topic Filter Card (matching School filter panel)
    item(key = "nagorik_filters_card", contentType = "nagorik_filters_card") {
        val ext = LocalGovBdColors.current
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, ext.cardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FilterList,
                            contentDescription = null,
                            tint = ext.brandPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = if (isBangla) "সেবার ধরন ও ক্যাটাগরি ফিল্টার" else "Filter by Type & Category",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Normal,
                                fontSize = 13.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (hasActiveFilter) {
                        Surface(
                            onClick = {
                                onResetFilters()
                                onQuickQuery("")
                            },
                            shape = RoundedCornerShape(50),
                            color = ext.softMintBg,
                            border = BorderStroke(0.8.dp, ext.brandPrimary.copy(alpha = 0.28f)),
                            modifier = Modifier.testTag("nagorik_filter_reset")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestartAlt,
                                    contentDescription = null,
                                    tint = ext.brandPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (isBangla) "রিসেট" else "Reset",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.brandPrimary
                                )
                            }
                        }
                    }
                }

                // Govt / Private Scope Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val scopeOptions = listOf(
                        Triple("all", if (isBangla) "সব সেবা ($totalCount)" else "All ($totalCount)", "teal"),
                        Triple("govt", if (isBangla) "সরকারি ($govtCount)" else "Govt ($govtCount)", "blue"),
                        Triple("private", if (isBangla) "বেসরকারি ($privateCount)" else "Private ($privateCount)", "purple")
                    )
                    scopeOptions.forEach { (id, label, colorKey) ->
                        val style = categoryColorStyle(colorKey)
                        val selected = selectedScope == id
                        Surface(
                            onClick = { onSelectScope(id) },
                            shape = RoundedCornerShape(50),
                            color = if (selected) style.iconGradEnd else style.circleBg.copy(alpha = if (ext.isDark) 0.35f else 0.55f),
                            border = BorderStroke(
                                1.dp,
                                if (selected) style.iconGradEnd else style.iconTint.copy(alpha = 0.28f)
                            ),
                            modifier = Modifier.testTag("nagorik_scope_$id")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                                color = if (selected) Color.White else style.iconTint,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.55f), thickness = 0.7.dp)

                // Topic Filter FlowRow
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val allSelected = selectedTopicId == "all"
                    Surface(
                        onClick = { onSelectTopicId("all") },
                        shape = RoundedCornerShape(10.dp),
                        color = if (allSelected) ext.brandPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(
                            0.8.dp,
                            if (allSelected) ext.brandPrimary else ext.cardBorder
                        )
                    ) {
                        Text(
                            text = if (isBangla) "সব বিষয়" else "All Topics",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                            color = if (allSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    NagorikSebaTopic.entries.forEach { topic ->
                        val topicStyle = categoryColorStyle(topic.colorKey)
                        val selected = selectedTopicId == topic.id
                        Surface(
                            onClick = { onSelectTopicId(if (selected) "all" else topic.id) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) topicStyle.iconGradEnd else topicStyle.circleBg.copy(alpha = if (ext.isDark) 0.3f else 0.45f),
                            border = BorderStroke(
                                0.8.dp,
                                if (selected) topicStyle.iconGradEnd else topicStyle.iconTint.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier.testTag("nagorik_topic_${topic.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = nagorikTopicIcon(topic),
                                    contentDescription = null,
                                    tint = if (selected) Color.White else topicStyle.iconTint,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (isBangla) topic.labelBn else topic.labelEn,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                    color = if (selected) Color.White else topicStyle.iconTint,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // 4. Matching Count Header
    item(key = "nagorik_results_count", contentType = "nagorik_results_count") {
        val ext = LocalGovBdColors.current
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isBangla) {
                    "পাওয়া গেছে ${formatStatCount(filtered.size, true)}টি নাগরিক সেবা"
                } else {
                    "Showing ${filtered.size} Citizen Services"
                },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                color = ext.brandPrimary
            )
            Text(
                text = if (isBangla) "ট্যাপ করে সরাসরি ভিজিট করুন" else "Tap any card to open",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    // 5. Empty State or Responsive Service Grid/List
    if (filtered.isEmpty()) {
        item(key = "nagorik_empty", contentType = "nagorik_empty") {
            val ext = LocalGovBdColors.current
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SearchOff,
                        contentDescription = null,
                        tint = ext.brandPrimary,
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = if (isBangla) "এই ফিল্টারে কোনো নাগরিক সেবা পাওয়া যায়নি" else "No matching citizen services found",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Button(
                        onClick = {
                            onResetFilters()
                            onQuickQuery("")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ext.brandPrimary)
                    ) {
                        Text(if (isBangla) "সব সেবা দেখুন" else "Show All Services")
                    }
                }
            }
        }
    } else {
        val cols = if (isWide) 2 else 1
        val rows = precomputedMemo?.rows ?: filtered.chunked(cols)
        items(
            count = rows.size,
            key = { "nagorik_row_${rows[it].first().id}" },
            contentType = { "nagorik_service_row" }
        ) { rowIdx ->
            val row = rows[rowIdx]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { item ->
                    NagorikSebaCard(
                        item = item,
                        isBangla = isBangla,
                        isPinned = item.id in pinnedSet,
                        onTogglePin = { onTogglePin(item.id) },
                        onOpen = { onOpenUrl(if (isBangla) item.nameBn else item.nameEn, item.url) },
                        onDial = onDialNumber,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
                repeat(cols - row.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun NagorikSebaCard(
    item: NagorikSebaItem,
    isBangla: Boolean,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onOpen: () -> Unit,
    onDial: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val haptic = LocalHapticFeedback.current
    val style = categoryColorStyle(item.topic.colorKey)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val tintTop = if (ext.isDark) style.chipBg.copy(alpha = 0.65f) else style.circleBg.copy(alpha = 0.55f)
    val footerWash = if (ext.isDark) style.chipBg.copy(alpha = 0.25f) else style.circleBg.copy(alpha = 0.34f)
    val title = if (isBangla) item.nameBn else item.nameEn
    val provider = if (isBangla) item.providerBn else item.providerEn
    val desc = if (isBangla) item.descBn else item.descEn

    val cardBgBrush = remember(tintTop, surfaceColor) {
        Brush.linearGradient(
            colors = listOf(tintTop, surfaceColor, surfaceColor),
            start = Offset.Zero,
            end = Offset(440f, 320f)
        )
    }
    val accentBarBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.verticalGradient(
            colors = listOf(style.iconGradStart, style.iconGradEnd)
        )
    }
    val circleColor = remember(style.iconTint, ext.isDark) {
        style.iconTint.copy(alpha = if (ext.isDark) 0.10f else 0.06f)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(
            if (isPinned) 1.5.dp else 1.dp,
            if (isPinned) ext.amberText.copy(alpha = 0.65f) else style.iconTint.copy(alpha = if (ext.isDark) 0.32f else 0.22f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 160.dp)
            .clip(RoundedCornerShape(20.dp))
            .combinedClickable(
                onClick = onOpen,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePin()
                }
            )
            .testTag("nagorik_card_${item.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(cardBgBrush)
                .drawBehind {
                    val accentBarWidth = 3.5.dp.toPx()
                    val accentBarMarginTop = 12.dp.toPx()
                    val accentBarMarginBottom = 46.dp.toPx()
                    drawRoundRect(
                        brush = accentBarBrush,
                        topLeft = Offset(0f, accentBarMarginTop),
                        size = Size(
                            accentBarWidth,
                            (size.height - accentBarMarginTop - accentBarMarginBottom).coerceAtLeast(16f)
                        ),
                        cornerRadius = CornerRadius(accentBarWidth, accentBarWidth)
                    )
                    drawCircle(
                        color = circleColor,
                        radius = size.minDimension * 0.44f,
                        center = Offset(size.width * 0.92f, size.height * 0.14f)
                    )
                }
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 12.dp, top = 12.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Top Row: Logo + Type Badges + Pin button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OrganizationLogoView(
                            logoUrl = item.logoUrl,
                            fallbackIcon = nagorikTopicIcon(item.topic),
                            colorKey = item.topic.colorKey,
                            contentDescription = title,
                            size = 44.dp,
                            isGovtEntity = !item.isPrivate,
                            itemId = item.id,
                            portalUrl = item.url
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val sectorStyle = categoryColorStyle(if (item.isPrivate) "purple" else "green")
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = sectorStyle.circleBg,
                                    border = BorderStroke(0.7.dp, sectorStyle.iconTint.copy(alpha = 0.25f))
                                ) {
                                    Text(
                                        text = if (isBangla) {
                                            if (item.isPrivate) "বেসরকারি" else "সরকারি"
                                        } else {
                                            if (item.isPrivate) "Private" else "Govt"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = sectorStyle.iconTint,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = style.circleBg,
                                    border = BorderStroke(0.7.dp, style.iconTint.copy(alpha = 0.22f))
                                ) {
                                    Text(
                                        text = if (isBangla) item.badgeBn.ifBlank { item.topic.labelBn } else item.badgeEn.ifBlank { item.topic.labelEn },
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = style.iconTint,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                                    )
                                }
                            }
                            Text(
                                text = provider,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = onTogglePin,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = if (isPinned) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                contentDescription = if (isPinned) "Unpin" else "Pin",
                                tint = if (isPinned) ext.amberText else ext.textMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Title & Description
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 14.5.sp,
                                lineHeight = 19.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Justify
                        )
                    }
                }

                // Bottom Footer Strip (Domain + Optional Hotline + Open CTA)
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        color = style.iconTint.copy(alpha = if (ext.isDark) 0.16f else 0.12f),
                        thickness = 0.8.dp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(footerWash)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FlowRow(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = surfaceColor,
                                border = BorderStroke(0.8.dp, style.iconTint.copy(alpha = 0.24f))
                            ) {
                                Text(
                                    text = item.domainDisplay,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                    color = ext.verifiedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                                )
                            }

                            if (item.hotline.isNotBlank()) {
                                Surface(
                                    onClick = { onDial(item.hotline) },
                                    shape = RoundedCornerShape(50),
                                    color = ext.emergencyBg,
                                    border = BorderStroke(0.7.dp, ext.emergencyBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalPhone,
                                            contentDescription = null,
                                            tint = ext.emergencyAccent,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Text(
                                            text = item.hotline,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                            color = ext.emergencyAccent,
                                            softWrap = true
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Surface(
                            onClick = onOpen,
                            shape = RoundedCornerShape(50),
                            color = style.iconGradEnd,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (isBangla) "ভিজিট" else "Open",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = title,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
