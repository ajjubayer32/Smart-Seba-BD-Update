package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPhone
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.LocalPostOffice
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GovDirectoryRepository
import com.example.ui.GovBdUiState
import com.example.ui.components.BdGovtLogoEmblem
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.formatStatCount
import com.example.ui.theme.LocalGovBdColors

@Composable
fun OtherHubScreen(
    uiState: GovBdUiState,
    onOpenOffices: () -> Unit,
    onOpenBangladesh: () -> Unit,
    onOpenHelplines: () -> Unit,
    onOpenCategoryDetail: (CategoryDetailTarget) -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit,
    onOpenNagorikSeba: (initialQuery: String?) -> Unit = { onOpenCategoryDetail(CategoryDetailTarget.NagorikSeba) },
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

        val nagorikServices = GovDirectoryRepository.NAGORIK_SEBA_CATALOG
        val nagorikTotalCount = nagorikServices.size

        val primaryDirectories = remember(
            isBangla,
            nagorikTotalCount,
            uiState.officeDirectoryPortalsCount,
            uiState.ministriesDirectory.size,
            uiState.helplines.size,
            uiState.fireStationDirectory?.totalStations
        ) {
            listOf(
            HubDirectorySpec(
                id = "hub_nagorik_seba_tile",
                title = if (isBangla) "নাগরিক সেবা" else "Citizen Services",
                subtitle = if (isBangla) "NID, জন্ম নিবন্ধন, পাসপোর্ট, নাগরিক সনদ ও ট্যাক্স" else "NID, Birth Reg, Passport, Certs & Tax",
                badge = if (isBangla) "নাগরিক সেবা" else "Citizen",
                count = formatStatCount(nagorikTotalCount, isBangla),
                icon = Icons.Rounded.VerifiedUser,
                colorKey = "teal",
                onClick = { onOpenNagorikSeba(null) }
            ),
            HubDirectorySpec(
                id = "hub_offices_ministries",
                title = if (isBangla) "দপ্তরসমূহ ও মন্ত্রণালয়" else "Offices & Ministries",
                subtitle = if (isBangla) "মন্ত্রণালয়, অধিদপ্তর ও সরকারি পোর্টাল" else "Ministries, directorates & govt portals",
                badge = if (isBangla) "দপ্তর" else "Offices",
                count = formatStatCount(uiState.officeDirectoryPortalsCount + uiState.ministriesDirectory.size, isBangla, true),
                icon = Icons.Rounded.AccountBalance,
                iconRes = R.drawable.ic_bd_govt_seal,
                colorKey = "amber",
                onClick = onOpenOffices
            ),
            HubDirectorySpec(
                id = "hub_helplines",
                title = if (isBangla) "জরুরি হেল্পলাইন" else "Emergency Helplines",
                subtitle = if (isBangla) "৯৯৯, ৩৩৩ ও জাতীয় জরুরি কল সেবা" else "999, 333 & national hotlines",
                badge = if (isBangla) "জরুরি কল" else "Hotline",
                count = formatStatCount(uiState.helplines.size, isBangla),
                icon = Icons.Rounded.LocalPhone,
                colorKey = "red",
                onClick = onOpenHelplines
            ),
            HubDirectorySpec(
                id = "hub_fire_stations",
                title = if (isBangla) "ফায়ার স্টেশন" else "Fire Stations",
                subtitle = if (isBangla) "বিভাগ ও জেলাভিত্তিক ফায়ার সার্ভিস ও ফোন নম্বর" else "Division & district fire stations & phones",
                badge = if (isBangla) "ফায়ার সার্ভিস" else "Fire Service",
                count = formatStatCount(uiState.fireStationDirectory?.totalStations ?: 639, isBangla),
                icon = Icons.Rounded.LocalFireDepartment,
                iconRes = R.drawable.logo_force_fire_service,
                colorKey = "red",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.FireStationDirectory) }
            )
        )
        }

        val specializedDirectories = remember(
            isBangla,
            uiState.medicalHospitals.size,
            uiState.homeOrgCategories.size,
            uiState.govtBanks.size,
            uiState.mfsServices.size,
            uiState.mobileOperatorsData?.operators?.size,
            uiState.educationBoards.size,
            uiState.forcesAgencies.size,
            uiState.thanaDirectory?.totalThanas,
            uiState.postOfficeDirectory?.totalPostOffices,
            uiState.ministriesDirectory.size,
            uiState.publicUniversityDirectory?.totalCount,
            uiState.privateInternationalUniversityDirectory?.totalCount
        ) {
            listOf(
            HubDirectorySpec(
                id = "hub_medical_hospitals",
                title = if (isBangla) "সরকারি হাসপাতাল ও মেডিকেল" else "Govt Hospitals & Medical",
                subtitle = if (isBangla) "বিভাগ, জেলা ও বিশেষায়িত হাসপাতাল" else "Division, district & specialized care",
                badge = if (isBangla) "স্বাস্থ্য" else "Medical",
                count = formatStatCount(uiState.medicalHospitals.size, isBangla),
                icon = Icons.Rounded.LocalHospital,
                iconRes = R.drawable.cat_icon_hospital,
                colorKey = "pink",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.GovernmentHospitals) }
            ),
            HubDirectorySpec(
                id = "hub_all_categories",
                title = if (isBangla) "সকল মূল ক্যাটাগরি" else "All 19 Categories",
                subtitle = if (isBangla) "১৯টি মূল সরকারি সেবা ও প্রতিষ্ঠান" else "All 19 primary service categories",
                badge = if (isBangla) "মূল তালিকা" else "Categories",
                count = formatStatCount(uiState.homeOrgCategories.size, isBangla),
                icon = Icons.Rounded.Apps,
                colorKey = "blue",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.AllOrgCategories) }
            ),
            HubDirectorySpec(
                id = "hub_govt_banks",
                title = if (isBangla) "সকল ব্যাংক ও আর্থিক সেবা" else "All Bangladesh Banks",
                subtitle = if (isBangla) "সরকারি, বেসরকারি, বিদেশি ও বিশেষায়িত" else "Govt, private, foreign & specialized",
                badge = if (isBangla) "ব্যাংকিং" else "Banking",
                count = formatStatCount(uiState.govtBanks.size, isBangla),
                icon = Icons.Rounded.AccountBalance,
                iconRes = R.drawable.cat_icon_banks,
                colorKey = "indigo",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.AllGovtBanks) }
            ),
            HubDirectorySpec(
                id = "hub_mfs_services",
                title = if (isBangla) "MFS সেবা" else "MFS Services",
                subtitle = if (isBangla) "বিকাশ, নগদ, রকেট ও উপায় USSD" else "bKash, Nagad, Rocket & Upay USSD",
                badge = if (isBangla) "মোবাইল মানি" else "MFS",
                count = formatStatCount(uiState.mfsServices.size.coerceAtLeast(4), isBangla),
                icon = Icons.Rounded.AccountBalanceWallet,
                iconRes = R.drawable.logo_mfs_bkash,
                colorKey = "pink",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.MfsServices) }
            ),
            HubDirectorySpec(
                id = "hub_mobile_operators",
                title = if (isBangla) "মোবাইল অপারেটর ও সিম সেবা" else "Mobile Operators",
                subtitle = if (isBangla) "USSD কোড, হেল্পলাইন ও সিম তথ্য" else "USSD codes, support & SIM guides",
                badge = if (isBangla) "টেলিকম" else "Telecom",
                count = formatStatCount(uiState.mobileOperatorsData?.operators?.size?.coerceAtLeast(5) ?: 5, isBangla),
                icon = Icons.Rounded.SimCard,
                colorKey = "teal",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.MobileOperators) }
            ),
            HubDirectorySpec(
                id = "hub_edu_boards",
                title = if (isBangla) "১১টি শিক্ষা বোর্ড" else "11 Education Boards",
                subtitle = if (isBangla) "সাধারণ, মাদ্রাসা ও কারিগরি বোর্ড" else "General, Madrasah & Technical boards",
                badge = if (isBangla) "শিক্ষা বোর্ড" else "Boards",
                count = formatStatCount(uiState.educationBoards.size, isBangla),
                icon = Icons.Rounded.School,
                iconRes = R.drawable.cat_icon_education_board,
                colorKey = "purple",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.AllEducationBoards) }
            ),
            HubDirectorySpec(
                id = "hub_forces",
                title = if (isBangla) "বাহিনী ও নিরাপত্তা" else "Forces & Security",
                subtitle = if (isBangla) "সেনা, নৌ, বিমান, র‍্যাব ও আনসার" else "Army, Navy, Air Force, RAB & Ansar",
                badge = if (isBangla) "নিরাপত্তা" else "Security",
                count = formatStatCount(uiState.forcesAgencies.size, isBangla),
                icon = Icons.Rounded.Shield,
                colorKey = "cyan",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.AllForces) }
            ),
            HubDirectorySpec(
                id = "hub_thana_directory",
                title = if (isBangla) "থানা ও মেট্রো পুলিশ" else "Thanas & Metro Police",
                subtitle = if (isBangla) "মেট্রোপলিটন ও জেলা থানা ডিরেক্টরি" else "Metro & district police stations",
                badge = if (isBangla) "পুলিশ" else "Police",
                count = formatStatCount(uiState.thanaDirectory?.totalThanas ?: 636, isBangla, true),
                icon = Icons.Rounded.LocalPolice,
                iconRes = R.drawable.cat_icon_police,
                colorKey = "teal",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.ThanaDirectory) }
            ),
            HubDirectorySpec(
                id = "hub_post_office_directory",
                title = if (isBangla) "পোস্ট অফিস ও পোস্টকোড" else "Post Offices & Codes",
                subtitle = if (isBangla) "বিভাগ, জেলা ও উপজেলাভিত্তিক পোস্টকোড" else "Postcodes by division, district & thana",
                badge = if (isBangla) "ডাক সেবা" else "Postal",
                count = formatStatCount(uiState.postOfficeDirectory?.totalPostOffices ?: 1348, isBangla, true),
                icon = Icons.Rounded.LocalPostOffice,
                iconRes = R.drawable.cat_icon_post_office,
                colorKey = "red",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.PostOfficeDirectory) }
            ),
            HubDirectorySpec(
                id = "hub_ministries_tree",
                title = if (isBangla) "মন্ত্রণালয় ও অধীন বিভাগ" else "Ministries Tree",
                subtitle = if (isBangla) "সকল মন্ত্রণালয় ও সংযুক্ত দপ্তরসমূহ" else "All ministries & attached departments",
                badge = if (isBangla) "মন্ত্রণালয়" else "Ministries",
                count = formatStatCount(uiState.ministriesDirectory.size, isBangla),
                icon = Icons.Rounded.AccountBalance,
                iconRes = R.drawable.ic_bd_govt_seal,
                colorKey = "orange",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.MinistriesOverview) }
            ),
            HubDirectorySpec(
                id = "hub_public_universities",
                title = if (isBangla) "পাবলিক বিশ্ববিদ্যালয়" else "Public Universities",
                subtitle = if (isBangla) "সাধারণ, বিজ্ঞান ও প্রযুক্তি, প্রকৌশল" else "General, S&T, Engineering & Agri",
                badge = if (isBangla) "পাবলিক" else "Public",
                count = formatStatCount(uiState.publicUniversityDirectory?.totalCount ?: 61, isBangla),
                icon = Icons.Rounded.School,
                colorKey = "green",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.PublicUniversities) }
            ),
            HubDirectorySpec(
                id = "hub_private_international_universities",
                title = if (isBangla) "প্রাইভেট ও আন্তর্জাতিক বিশ্ববিদ্যালয়" else "Private & Intl Universities",
                subtitle = if (isBangla) "অনুমোদিত বেসরকারি ও আন্তর্জাতিক" else "UGC approved private & international",
                badge = if (isBangla) "প্রাইভেট" else "Private",
                count = formatStatCount(uiState.privateInternationalUniversityDirectory?.totalCount ?: 119, isBangla),
                icon = Icons.Rounded.School,
                colorKey = "purple",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.PrivateInternationalUniversities) }
            )
        )
        }

        val educationInstitutesDirectories = remember(
            isBangla,
            uiState.professionalInstitutes.size,
            uiState.technicalInstitutes.size,
            uiState.govtTechnicalInstitutes.size,
            uiState.collegeSchoolInstitutes.size,
            uiState.madrasahInstitutes.size,
            uiState.schoolInstitutes.size
        ) {
            listOf(
            HubDirectorySpec(
                id = "hub_professional_institutes",
                title = if (isBangla) "পেশাভিত্তিক শিক্ষা প্রতিষ্ঠান" else "Professional Institutes",
                subtitle = if (isBangla) "মেডিকেল, নার্সিং, ল ও বিশেষায়িত" else "Medical, Nursing, Law & Specialized",
                badge = if (isBangla) "পেশাভিত্তিক" else "Professional",
                count = formatStatCount(uiState.professionalInstitutes.size.coerceAtLeast(173), isBangla),
                icon = Icons.Rounded.Verified,
                colorKey = "teal",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.ProfessionalInstitutes) }
            ),
            HubDirectorySpec(
                id = "hub_technical_institutes",
                title = if (isBangla) "স্বতন্ত্র কারিগরি" else "Independent Technical",
                subtitle = if (isBangla) "বেসরকারি কারিগরি ও ভোকেশনাল" else "Independent Technical & Vocational",
                badge = if (isBangla) "কারিগরি" else "Technical",
                count = formatStatCount(uiState.technicalInstitutes.size.coerceAtLeast(2353), isBangla),
                icon = Icons.Rounded.Engineering,
                colorKey = "indigo",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.TechnicalInstitutes) }
            ),
            HubDirectorySpec(
                id = "hub_govt_technical_institutes",
                title = if (isBangla) "সরকারি কারিগরি" else "Government Technical",
                subtitle = if (isBangla) "পলিটেকনিক, টিএসসি ও সরকারি প্রতিষ্ঠান" else "Polytechnic, TSC & Govt Institutes",
                badge = if (isBangla) "সরকারি" else "Government",
                count = formatStatCount(uiState.govtTechnicalInstitutes.size.coerceAtLeast(328), isBangla),
                icon = Icons.Rounded.Engineering,
                colorKey = "green",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.GovtTechnicalInstitutes) }
            ),
            HubDirectorySpec(
                id = "hub_college_school_institutes",
                title = if (isBangla) "কলেজ এবং স্কুল এন্ড কলেজ" else "Colleges & School-Colleges",
                subtitle = if (isBangla) "ডিগ্রি, অনার্স ও উচ্চমাধ্যমিক" else "Degree, Honours & Higher Secondary",
                badge = if (isBangla) "কলেজ" else "College",
                count = formatStatCount(uiState.collegeSchoolInstitutes.size.coerceAtLeast(4876), isBangla),
                icon = Icons.Rounded.Apartment,
                colorKey = "blue",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.CollegeSchoolInstitutes) }
            ),
            HubDirectorySpec(
                id = "hub_madrasah_institutes",
                title = if (isBangla) "মাদ্রাসা" else "Madrasahs",
                subtitle = if (isBangla) "দাখিল, আলিম, ফাজিল ও কামিল" else "Dakhil, Alim, Fazil & Kamil",
                badge = if (isBangla) "মাদ্রাসা" else "Madrasah",
                count = formatStatCount(uiState.madrasahInstitutes.size.coerceAtLeast(9259), isBangla),
                icon = Icons.Rounded.MenuBook,
                colorKey = "amber",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.MadrasahInstitutes) }
            ),
            HubDirectorySpec(
                id = "hub_school_institutes",
                title = if (isBangla) "স্কুল" else "Schools",
                subtitle = if (isBangla) "নিম্ন মাধ্যমিক ও মাধ্যমিক বিদ্যালয়" else "Junior & Secondary Schools",
                badge = if (isBangla) "স্কুল ২০২৪" else "School 2024",
                count = formatStatCount(uiState.schoolInstitutes.size.coerceAtLeast(19718), isBangla),
                icon = Icons.Rounded.School,
                colorKey = "cyan",
                onClick = { onOpenCategoryDetail(CategoryDetailTarget.SchoolInstitutes) }
            )
        )
        }
        val primaryRows = remember(primaryDirectories, gridCols) { primaryDirectories.chunked(gridCols) }
        val specialRows = remember(specializedDirectories, gridCols) { specializedDirectories.chunked(gridCols) }
        val eduRows = remember(educationInstitutesDirectories, gridCols) { educationInstitutesDirectories.chunked(gridCols) }
        val heroBgBrush = remember(ext.isDark) {
            Brush.linearGradient(
                colors = if (ext.isDark) {
                    listOf(Color(0xFF0A2444), Color(0xFF0A3D31), Color(0xFF105542))
                } else {
                    listOf(Color(0xFF0A3A84), Color(0xFF006A4E), Color(0xFF0D8B6A))
                }
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .testTag("other_hub_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Featured Bangladesh Administrative Structure Card aligned with School Hero Style
            item(key = "other_bangladesh_featured", contentType = "other_featured_banner") {
                Card(
                    onClick = onOpenBangladesh,
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 3.5.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hub_bangladesh_admin")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(heroBgBrush)
                            .drawBehind {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.08f),
                                    radius = size.height * 0.68f,
                                    center = Offset(size.width * 0.92f, size.height * 0.14f)
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.14f),
                                    radius = size.height * 0.48f,
                                    center = Offset(size.width * 0.90f, size.height * 0.16f),
                                    style = Stroke(width = 1.5.dp.toPx())
                                )
                                drawCircle(
                                    color = Color(0xFFFFD54F).copy(alpha = 0.10f),
                                    radius = size.height * 0.36f,
                                    center = Offset(size.width * 0.12f, size.height * 0.90f)
                                )
                            }
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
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
                                            imageVector = Icons.Rounded.Public,
                                            contentDescription = null,
                                            tint = Color(0xFFFFE082),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = if (isBangla) "জাতীয় প্রশাসনিক মানচিত্র" else "NATIONAL ADMIN STRUCTURE",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Normal,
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
                                    color = ext.yellowAccent
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (isBangla) "প্রবেশ করুন" else "Explore",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.5.sp,
                                                letterSpacing = 0.2.sp
                                            ),
                                            color = Color(0xFF0A2458),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = if (isBangla) "খুলুন" else "Open",
                                            tint = Color(0xFF0A2458),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(13.dp)
                            ) {
                                BdGovtLogoEmblem(size = 56.dp)
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (isBangla) "বাংলাদেশ প্রশাসনিক কাঠামো" else "Bangladesh Administrative Structure",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 17.5.sp,
                                            lineHeight = 23.sp,
                                            letterSpacing = (-0.15).sp
                                        ),
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (isBangla) {
                                            "বিভাগ → জেলা → উপজেলা → ইউনিয়ন পর্যায়ের সকল ওয়েবসাইট"
                                        } else {
                                            "Browse Division → District → Upazila → Union portals"
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 12.sp,
                                            lineHeight = 16.5.sp
                                        ),
                                        color = Color.White.copy(alpha = 0.90f),
                                        textAlign = TextAlign.Justify
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.14f),
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.24f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val adminStats = listOf(
                                    Pair(
                                        if (isBangla) "বিভাগ" else "Divisions",
                                        formatStatCount(adminDir?.totalDivisions ?: 8, isBangla)
                                    ),
                                    Pair(
                                        if (isBangla) "জেলা" else "Districts",
                                        formatStatCount(adminDir?.totalDistricts ?: 64, isBangla)
                                    ),
                                    Pair(
                                        if (isBangla) "উপজেলা" else "Upazilas",
                                        formatStatCount(adminDir?.totalUpazilas ?: 502, isBangla)
                                    ),
                                    Pair(
                                        if (isBangla) "ইউনিয়ন" else "Unions",
                                        formatStatCount(adminDir?.totalUnionsNational ?: 4568, isBangla)
                                    )
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    adminStats.forEachIndexed { idx, (label, value) ->
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = value,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontSize = 14.5.sp,
                                                    lineHeight = 18.sp
                                                ),
                                                color = Color.White,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.sp
                                                ),
                                                color = Color.White.copy(alpha = 0.86f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (idx < adminStats.lastIndex) {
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

            item(key = "other_primary_header", contentType = "hub_section_header") {
                HubSectionBannerHeader(
                    title = if (isBangla) "প্রধান সেবাসমূহ" else "Primary Services",
                    subtitle = if (isBangla) "নাগরিক সেবা, সরকারি দপ্তর, জরুরি হেল্পলাইন ও ফায়ার স্টেশন" else "Citizen services, govt offices, hotlines & fire stations",
                    icon = Icons.Rounded.Public,
                    colorKey = "blue",
                    countText = if (isBangla) "${formatStatCount(primaryDirectories.size, true)}টি" else "${primaryDirectories.size}"
                )
            }

            items(
                items = primaryRows,
                key = { row -> "hub_prim_${row.first().id}" },
                contentType = { "hub_grid_row" }
            ) { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { spec ->
                        SchoolStyledHubCard(
                            spec = spec,
                            isBangla = isBangla,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                    repeat(gridCols - row.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item(key = "other_special_header", contentType = "hub_section_header") {
                HubSectionBannerHeader(
                    title = if (isBangla) "বিশেষায়িত তালিকা" else "Specialized Directories",
                    subtitle = if (isBangla) "সরকারি হাসপাতাল, MFS সেবা, বিশ্ববিদ্যালয়, ব্যাংক, থানা ও ডাক" else "Hospitals, MFS services, universities, banks, thanas & posts",
                    icon = Icons.Rounded.Apps,
                    colorKey = "indigo",
                    countText = if (isBangla) "${formatStatCount(specializedDirectories.size, true)}টি" else "${specializedDirectories.size}"
                )
            }

            items(
                items = specialRows,
                key = { row -> "hub_spec_${row.first().id}" },
                contentType = { "hub_grid_row" }
            ) { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { spec ->
                        SchoolStyledHubCard(
                            spec = spec,
                            isBangla = isBangla,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                    repeat(gridCols - row.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item(key = "other_education_institutes_header", contentType = "hub_section_header") {
                HubSectionBannerHeader(
                    title = if (isBangla) "শিক্ষা প্রতিষ্ঠান ডিরেক্টরি (EIIN)" else "Educational Institutes Directory (EIIN)",
                    subtitle = if (isBangla) "পেশাভিত্তিক, কারিগরি, কলেজ, মাদ্রাসা ও স্কুল — বিভাগ ও জেলা ফিল্টারসহ" else "Professional, technical, college, madrasah & school EIIN records",
                    icon = Icons.Rounded.School,
                    colorKey = "teal",
                    countText = if (isBangla) "${formatStatCount(educationInstitutesDirectories.size, true)}টি" else "${educationInstitutesDirectories.size}"
                )
            }

            items(
                items = eduRows,
                key = { row -> "hub_edu_${row.first().id}" },
                contentType = { "hub_grid_row" }
            ) { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { spec ->
                        SchoolStyledHubCard(
                            spec = spec,
                            isBangla = isBangla,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                    repeat(gridCols - row.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item(key = "other_bottom_spacer", contentType = "spacer") { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun HubSectionBannerHeader(
    title: String,
    subtitle: String,
    icon: ImageVector,
    colorKey: String,
    countText: String
) {
    val ext = LocalGovBdColors.current
    val style = categoryColorStyle(colorKey)
    val accentBarBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.verticalGradient(colors = listOf(style.iconGradStart, style.iconGradEnd))
    }
    val iconBoxBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.linearGradient(colors = listOf(style.iconGradStart, style.iconGradEnd))
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = style.circleBg.copy(alpha = if (ext.isDark) 0.34f else 0.50f),
        border = BorderStroke(0.9.dp, style.iconTint.copy(alpha = if (ext.isDark) 0.28f else 0.20f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(26.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accentBarBrush)
            )
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBoxBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 14.5.sp,
                        lineHeight = 19.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        lineHeight = 14.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.8.dp, style.cardBorder)
            ) {
                Text(
                    text = countText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        letterSpacing = 0.2.sp
                    ),
                    color = style.iconTint,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp)
                )
            }
        }
    }
}

@Composable
private fun SchoolStyledHubCard(
    spec: HubDirectorySpec,
    isBangla: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val style = categoryColorStyle(spec.colorKey)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val tintTop = if (ext.isDark) style.chipBg.copy(alpha = 0.68f) else style.circleBg.copy(alpha = 0.56f)
    val footerWash = if (ext.isDark) style.chipBg.copy(alpha = 0.28f) else style.circleBg.copy(alpha = 0.36f)
    val cardBgBrush = remember(tintTop, surfaceColor) {
        Brush.linearGradient(
            colors = listOf(tintTop, surfaceColor, surfaceColor),
            start = Offset.Zero,
            end = Offset(440f, 360f)
        )
    }
    val accentBarBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.verticalGradient(colors = listOf(style.iconGradStart, style.iconGradEnd))
    }
    val iconBoxBrush = remember(style.iconGradStart, style.iconGradEnd) {
        Brush.linearGradient(colors = listOf(style.iconGradStart, style.iconGradEnd))
    }

    Card(
        onClick = spec.onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(1.dp, style.iconTint.copy(alpha = if (ext.isDark) 0.34f else 0.22f)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 2.5.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 154.dp)
            .testTag(spec.id)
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
                        color = style.iconTint.copy(alpha = if (ext.isDark) 0.11f else 0.07f),
                        radius = size.minDimension * 0.46f,
                        center = Offset(size.width * 0.92f, size.height * 0.14f)
                    )
                    drawCircle(
                        color = style.iconGradEnd.copy(alpha = if (ext.isDark) 0.14f else 0.10f),
                        radius = size.minDimension * 0.28f,
                        center = Offset(size.width * 0.88f, size.height * 0.16f),
                        style = Stroke(width = 1.4.dp.toPx())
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
                        .padding(start = 13.dp, end = 11.dp, top = 12.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        if (spec.iconRes != null) {
                            Surface(
                                shape = RoundedCornerShape(13.dp),
                                color = Color.White,
                                border = BorderStroke(0.9.dp, style.iconTint.copy(alpha = 0.28f)),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = spec.iconRes),
                                    contentDescription = spec.title,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(3.dp)
                                        .testTag("${spec.id}_img")
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(iconBoxBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = spec.icon,
                                    contentDescription = spec.title,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = style.circleBg,
                            border = BorderStroke(0.8.dp, style.iconTint.copy(alpha = 0.25f)),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Text(
                                text = spec.badge,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.2.sp
                                ),
                                color = style.iconTint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = spec.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 14.sp,
                                lineHeight = 19.sp,
                                letterSpacing = (-0.1).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = spec.subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Justify
                        )
                    }
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        color = style.iconTint.copy(alpha = if (ext.isDark) 0.16f else 0.12f),
                        thickness = 0.8.dp
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(footerWash)
                            .padding(horizontal = 11.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = surfaceColor,
                            border = BorderStroke(0.8.dp, style.iconTint.copy(alpha = 0.26f)),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Text(
                                text = if (isBangla) "${spec.count}টি" else spec.count,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.5.sp,
                                    letterSpacing = 0.15.sp
                                ),
                                color = style.iconTint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = style.iconGradEnd
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = if (isBangla) "দেখুন" else "Open",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        letterSpacing = 0.2.sp
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(11.5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Immutable
private data class HubDirectorySpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val count: String,
    val icon: ImageVector,
    @DrawableRes val iconRes: Int? = null,
    val colorKey: String,
    val onClick: () -> Unit
)
