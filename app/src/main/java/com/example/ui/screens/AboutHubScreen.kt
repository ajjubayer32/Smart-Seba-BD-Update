package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.GovBdUiState
import com.example.ui.components.BdGovtLogoEmblem
import com.example.ui.theme.LocalGovBdColors

@Composable
fun AboutHubScreen(
    uiState: GovBdUiState,
    onOpenUrl: (title: String, url: String) -> Unit,
    onSendEmail: (String) -> Unit,
    onShareApp: () -> Unit,
    onOpenSettings: () -> Unit,
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val isBangla = uiState.isBangla
    val appName = if (isBangla) uiState.effectiveAppNameBn else uiState.effectiveAppNameEn
    val sourceUrl = uiState.appInfo?.primarySource ?: "https://bangladesh.gov.bd"

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("about_hub_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .testTag("about_hub_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "about_app_overview_card", contentType = "about_overview_card") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BdGovtLogoEmblem(size = 56.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = appName,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 19.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isBangla) {
                                        "সকল সরকারি সেবা, দপ্তর ও প্রশাসনিক ডিরেক্টরি"
                                    } else {
                                        "Comprehensive Bangladesh Public Portal Directory"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.brandPrimary
                                )
                            }
                        }

                        HorizontalDivider(color = ext.cardBorder, thickness = 0.8.dp)

                        Text(
                            text = if (isBangla) {
                                "অ্যাপ সম্পর্কে ও ডিসক্লেইমার: এই অ্যাপটি বাংলাদেশ সরকারের কোনো দাপ্তরিক অ্যাপ বা অনুমোদিত প্রতিনিধি নয়। নাগরিকদের দ্রুত ও সহজে সরকারি ওয়েবসাইট খুঁজে পাওয়ার সুবিধার্থে এটি একটি স্বাধীন ও বেসরকারি উদ্যোগ।"
                            } else {
                                "About & Disclaimer: Smart Seba BD is an independent public portal directory—NOT an official government app or endorsed by any government authority."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Justify
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ext.softMintBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = ext.verifiedText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isBangla) {
                                        "তথ্যসূত্র: বাংলাদেশ জাতীয় তথ্য বাতায়ন (bangladesh.gov.bd) এবং সংশ্লিষ্ট .gov.bd পোর্টাল।"
                                    } else {
                                        "Primary Source: Bangladesh National Portal (bangladesh.gov.bd) and public .gov.bd portals."
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ext.softMintText,
                                    textAlign = TextAlign.Justify
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    onOpenUrl(
                                        if (isBangla) "গোপনীয়তা নীতি" else "Privacy Policy",
                                        DEVELOPER_PRIVACY_POLICY_URL
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ext.brandPrimary,
                                    contentColor = ext.brandOnPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("about_privacy_policy_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PrivacyTip,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBangla) "প্রাইভেসি পলিসি" else "Privacy Policy",
                                    maxLines = 1
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    onOpenUrl("Bangladesh National Portal", sourceUrl)
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ext.cardBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("about_source_portal_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = null,
                                    tint = ext.brandPrimary,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBangla) "তথ্য বাতায়ন" else "Gov Portal",
                                    color = ext.brandPrimary,
                                    maxLines = 1
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onShareApp,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ext.cardBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("about_share_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = null,
                                    tint = ext.brandPrimary,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBangla) "অ্যাপ শেয়ার" else "Share App",
                                    color = ext.brandPrimary
                                )
                            }

                            OutlinedButton(
                                onClick = onOpenSettings,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ext.cardBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("about_settings_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = null,
                                    tint = ext.brandPrimary,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBangla) "সেটিংস" else "Settings",
                                    color = ext.brandPrimary
                                )
                            }
                        }
                    }
                }
            }

            item(key = "about_developer_card", contentType = "developer_showcase_card") {
                DeveloperShowcaseCard(
                    isBangla = isBangla,
                    onOpenWebsite = {
                        onOpenUrl("JUBAYER APP STUDIO", DEVELOPER_COMPANY_WEBSITE)
                    },
                    onSendEmail = { onSendEmail(DEVELOPER_OFFICIAL_EMAIL) }
                )
            }

            item(key = "about_bottom_spacer", contentType = "bottom_spacer") { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
