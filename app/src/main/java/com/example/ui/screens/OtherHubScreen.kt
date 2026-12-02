package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.LocalPhone
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.GovBdUiState
import com.example.ui.components.BdGovtLogoEmblem
import com.example.ui.components.CategoryGridTileCard
import com.example.ui.components.HomeSectionHeader
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.formatStatCount
import com.example.ui.theme.LocalGovBdColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OtherHubScreen(
    uiState: GovBdUiState,
    onOpenOffices: () -> Unit,
    onOpenBangladesh: () -> Unit,
    onOpenHelplines: () -> Unit,
    onOpenCategoryDetail: (CategoryDetailTarget) -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit,
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val isBangla = uiState.isBangla
    val adminDir = uiState.bdAdminDirectory

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("other_hub_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        val gridCols = if (maxWidth >= 600.dp) 3 else 2

        val primaryDirectories = listOf(
            HubTileSpec(
                id = "hub_offices_ministries",
                title = if (isBangla) "দপ্তরসমূহ ও মন্ত্রণালয়" else "Offices & Ministries",
                count = formatStatCount(uiState.officeDirectoryPortalsCount + uiState.ministriesDirectory.size, isBangla, true),
                icon = Icons.Rounded.AccountBalance,
                colorKey = "amber",
                onClick = onOpenOffices
            ),
            HubTileSpec(
                id = "hub_helplines",
                title = if (isBangla) "জরুরি হেল্পলাইন" else "Emergency Helplines",
                count = formatStatCount(uiState.helplines.size, isBangla),
                icon = Icons.Rounded.LocalPhone,
                colorKey = "red",
                onClick = onOpenHelplines
            )
        )

        val specializedDirectories = listOf(
            HubTileSpec(
                id = "hub_all_categories",
                title = if (isBangla) "সকল মূল ক্যাটাগরি" else "All 19 Categories",
                count = formatStatCount(uiState.homeOrgCategories.size, isBangla),
                icon = Icons.Rounded.Apps,
                colorKey = "blue",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.AllOrgCategories) }
            ),
            HubTileSpec(
                id = "hub_govt_banks",
                title = if (isBangla) "সরকারি ব্যাংকসমূহ" else "Government Banks",
                count = formatStatCount(uiState.govtBanks.size, isBangla),
                icon = Icons.Rounded.AccountBalance,
                colorKey = "indigo",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.AllGovtBanks) }
            ),
            HubTileSpec(
                id = "hub_edu_boards",
                title = if (isBangla) "১১টি শিক্ষা বোর্ড" else "11 Education Boards",
                count = formatStatCount(uiState.educationBoards.size, isBangla),
                icon = Icons.Rounded.School,
                colorKey = "purple",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.AllEducationBoards) }
            ),
            HubTileSpec(
                id = "hub_forces",
                title = if (isBangla) "বাহিনী ও নিরাপত্তা" else "Forces & Security",
                count = formatStatCount(uiState.forcesAgencies.size, isBangla),
                icon = Icons.Rounded.Shield,
                colorKey = "cyan",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.AllForces) }
            ),
            HubTileSpec(
                id = "hub_ministries_tree",
                title = if (isBangla) "মন্ত্রণালয় ও অধীন বিভাগ" else "Ministries Tree",
                count = formatStatCount(uiState.ministriesDirectory.size, isBangla),
                icon = Icons.Rounded.AccountBalance,
                colorKey = "orange",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.MinistriesOverview) }
            )
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .testTag("other_hub_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "other_hub_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isBangla) "অন্যান্য ডিরেক্টরি ও সেবা" else "All Directories & Explorers",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isBangla) {
                            "বাংলাদেশ প্রশাসনিক কাঠামো, দপ্তর, জরুরি কল ও বিশেষায়িত পোর্টালসমূহ"
                        } else {
                            "Bangladesh administrative map, offices, helplines & specialized directories"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Featured Bangladesh Administrative Structure Card with BD Govt Seal
            item(key = "other_bangladesh_featured") {
                val tealStyle = categoryColorStyle("teal")
                Card(
                    onClick = onOpenBangladesh,
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.2.dp, tealStyle.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hub_bangladesh_admin")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = if (ext.isDark) {
                                        listOf(Color(0xFF0A3327), Color(0xFF104F3E))
                                    } else {
                                        listOf(Color(0xFF006A4E), Color(0xFF0A8564))
                                    }
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BdGovtLogoEmblem(size = 56.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isBangla) "বাংলাদেশ প্রশাসনিক কাঠামো" else "Bangladesh Administrative Structure",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.5.sp
                                        ),
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (isBangla) {
                                            "বিভাগ → জেলা → উপজেলা → ইউনিয়ন পর্যায়ের সকল ওয়েবসাইট"
                                        } else {
                                            "Browse Division → District → Upazila → Union portals"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ext.yellowAccent
                                ) {
                                    Box(
                                        modifier = Modifier.padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = if (isBangla) "খুলুন" else "Open",
                                            tint = Color(0xFF0A2458),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            val statBadges = listOf(
                                if (isBangla) "${formatStatCount(adminDir?.totalDivisions ?: 8, true)} বিভাগ" else "${adminDir?.totalDivisions ?: 8} Divisions",
                                if (isBangla) "${formatStatCount(adminDir?.totalDistricts ?: 64, true)} জেলা" else "${adminDir?.totalDistricts ?: 64} Districts",
                                if (isBangla) "${formatStatCount(adminDir?.totalUpazilas ?: 502, true)} উপজেলা" else "${adminDir?.totalUpazilas ?: 502} Upazilas",
                                if (isBangla) "${formatStatCount(adminDir?.totalUnionsNational ?: 4568, true)} ইউনিয়ন" else "4,568 Unions"
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                statBadges.forEach { badge ->
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.White.copy(alpha = 0.16f),
                                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.30f))
                                    ) {
                                        Text(
                                            text = badge,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "other_primary_header") {
                HomeSectionHeader(
                    title = if (isBangla) "মূল ডিরেক্টরিসমূহ" else "Core Directories",
                    icon = Icons.Rounded.Public,
                    colorKey = "blue"
                )
            }

            val primaryRows = primaryDirectories.chunked(gridCols)
            items(primaryRows.size, key = { "hub_prim_$it" }) { idx ->
                val row = primaryRows[idx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { spec ->
                        CategoryGridTileCard(
                            title = spec.title,
                            countText = spec.count,
                            icon = spec.icon,
                            colorKey = spec.colorKey,
                            onClick = spec.onClick,
                            testTag = spec.id,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(gridCols - row.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item(key = "other_special_header") {
                HomeSectionHeader(
                    title = if (isBangla) "বিশেষায়িত তালিকা" else "Specialized Directories",
                    icon = Icons.Rounded.Apps,
                    colorKey = "indigo"
                )
            }

            val specialRows = specializedDirectories.chunked(gridCols)
            items(specialRows.size, key = { "hub_spec_$it" }) { idx ->
                val row = specialRows[idx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { spec ->
                        CategoryGridTileCard(
                            title = spec.title,
                            countText = spec.count,
                            icon = spec.icon,
                            colorKey = spec.colorKey,
                            onClick = spec.onClick,
                            testTag = spec.id,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(gridCols - row.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            if (uiState.adminServerRunning && (uiState.adminLocalUrl.isNotBlank() || uiState.adminServerUrl.isNotBlank())) {
                item(key = "other_admin_ip_card") {
                    val indigoStyle = categoryColorStyle("indigo")
                    val isEmulatorIp = uiState.adminServerUrl.contains("10.0.2.")
                    val targetAdminUrl = uiState.adminLocalUrl.ifBlank { uiState.adminServerUrl }
                    val shownAddress = if (isEmulatorIp) targetAdminUrl else uiState.adminServerUrl.ifBlank { targetAdminUrl }
                    Card(
                        onClick = {
                            onOpenUrl(
                                if (isBangla) "ব্রাউজার অ্যাডমিন পোর্টাল" else "Browser Admin Portal",
                                targetAdminUrl
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        border = BorderStroke(1.dp, indigoStyle.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("other_admin_ip_shortcut")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(indigoStyle.cardBgStart, indigoStyle.cardBgEnd)
                                    )
                                )
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = indigoStyle.iconTint
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBangla) "ব্রাউজার অ্যাডমিন পোর্টাল চালু আছে" else "Browser Admin Portal Active",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = shownAddress,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = indigoStyle.iconTint
                                )
                                Text(
                                    text = if (isBangla) {
                                        "অ্যাপের ভেতরে সরাসরি অ্যাডমিন পোর্টাল খুলতে এখানে ট্যাপ করুন"
                                    } else {
                                        "Tap here to open the Admin Portal directly inside the app"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

private data class HubTileSpec(
    val id: String,
    val title: String,
    val count: String?,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val colorKey: String,
    val onClick: () -> Unit
)

