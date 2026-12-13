package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GovDirectoryRepository
import com.example.ui.GovBdUiState
import com.example.ui.components.HomeSectionHeader
import com.example.ui.components.SearchPillBar
import com.example.ui.components.categoryColorStyle
import com.example.ui.components.formatStatCount
import com.example.ui.theme.LocalGovBdColors

private enum class PrivateSectorFilter {
    ALL,
    MFS_SERVICES,
    MOBILE_OPERATORS,
    PRIVATE_BANKS,
    PRIVATE_UNIVERSITIES,
    INTERNATIONAL_UNIVERSITIES
}

@Composable
fun PrivateDirectoryScreen(
    uiState: GovBdUiState,
    onOpenCategoryDetail: (CategoryDetailTarget) -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit,
    onTogglePin: (id: String, title: String?) -> Unit,
    onDialNumber: (String) -> Unit,
    onCopyText: (label: String, text: String) -> Unit,
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val ext = LocalGovBdColors.current
    val isBangla = uiState.isBangla
    val pinnedSet = uiState.pinnedIdsSet

    var query by rememberSaveable { mutableStateOf("") }
    var activeFilter by rememberSaveable { mutableStateOf(PrivateSectorFilter.ALL) }

    val allPrivateBanks = remember(uiState.govtBanks) {
        uiState.govtBanks.filter {
            it.bankCategory == "private_conventional" || it.bankCategory == "private_islamic"
        }
    }
    val allPrivIntlUniversities = remember(uiState.privateInternationalUniversityDirectory) {
        uiState.privateInternationalUniversityDirectory?.categories?.flatMap { cat ->
            cat.items.map { cat.categoryId to it }
        }.orEmpty()
    }
    val privateUniversitiesCount = remember(allPrivIntlUniversities) {
        allPrivIntlUniversities.count { it.first != "international_universities" }
    }
    val intlUniversitiesCount = remember(allPrivIntlUniversities) {
        allPrivIntlUniversities.count { it.first == "international_universities" }
    }

    val allMfsServices = uiState.mfsServices
    val filteredMfsServices = remember(allMfsServices, query, activeFilter, uiState.enableTypoTolerantSearch) {
        if (activeFilter != PrivateSectorFilter.ALL && activeFilter != PrivateSectorFilter.MFS_SERVICES) {
            emptyList()
        } else if (query.isBlank()) {
            allMfsServices
        } else {
            allMfsServices.filter { provider ->
                GovDirectoryRepository.matchesMfsSearch(
                    item = provider,
                    rawQuery = query,
                    enableTypoTolerance = uiState.enableTypoTolerantSearch
                )
            }
        }
    }

    val allMobileOperators = uiState.mobileOperatorsData?.operators.orEmpty()
    val filteredMobileOperators = remember(allMobileOperators, query, activeFilter, uiState.enableTypoTolerantSearch) {
        if (activeFilter != PrivateSectorFilter.ALL && activeFilter != PrivateSectorFilter.MOBILE_OPERATORS) {
            emptyList()
        } else if (query.isBlank()) {
            allMobileOperators
        } else {
            allMobileOperators.filter { operator ->
                GovDirectoryRepository.matchesMobileOperatorSearch(
                    item = operator,
                    rawQuery = query,
                    enableTypoTolerance = uiState.enableTypoTolerantSearch
                )
            }
        }
    }

    val filteredBanks = remember(allPrivateBanks, query, activeFilter, uiState.enableTypoTolerantSearch) {
        if (activeFilter != PrivateSectorFilter.ALL && activeFilter != PrivateSectorFilter.PRIVATE_BANKS) {
            emptyList()
        } else if (query.isBlank()) {
            allPrivateBanks
        } else {
            allPrivateBanks.filter { bank ->
                GovDirectoryRepository.matchesHomeOrgSearch(
                    item = bank,
                    rawQuery = query,
                    enableTypoTolerance = uiState.enableTypoTolerantSearch
                )
            }
        }
    }

    val filteredUniversities = remember(allPrivIntlUniversities, query, activeFilter, uiState.enableTypoTolerantSearch) {
        val byFilter = when (activeFilter) {
            PrivateSectorFilter.ALL -> allPrivIntlUniversities
            PrivateSectorFilter.MFS_SERVICES,
            PrivateSectorFilter.MOBILE_OPERATORS,
            PrivateSectorFilter.PRIVATE_BANKS -> emptyList()
            PrivateSectorFilter.PRIVATE_UNIVERSITIES -> allPrivIntlUniversities.filter { it.first != "international_universities" }
            PrivateSectorFilter.INTERNATIONAL_UNIVERSITIES -> allPrivIntlUniversities.filter { it.first == "international_universities" }
        }
        if (query.isBlank()) {
            byFilter
        } else {
            byFilter.filter { (_, item) ->
                GovDirectoryRepository.matchesPrivateInternationalUniversitySearch(
                    item = item,
                    rawQuery = query,
                    enableTypoTolerance = uiState.enableTypoTolerantSearch
                )
            }
        }
    }

    val totalCount = remember(
        allPrivateBanks.size,
        allPrivIntlUniversities.size,
        allMfsServices.size,
        allMobileOperators.size
    ) {
        allPrivateBanks.size + allPrivIntlUniversities.size + allMfsServices.size + allMobileOperators.size
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("private_directory_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .testTag("private_directory_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "private_hero_banner", contentType = "private_hero_banner") {
                val heroBrush = remember(ext.isDark) {
                    Brush.linearGradient(
                        colors = if (ext.isDark) {
                            listOf(Color(0xFF1E293B), Color(0xFF0F4C3A), Color(0xFF134E4A))
                        } else {
                            listOf(Color(0xFF1E3A8A), Color(0xFF057A55), Color(0xFF0D9488))
                        }
                    )
                }
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(brush = heroBrush)
                            .drawBehind {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.08f),
                                    radius = size.height * 0.65f,
                                    center = Offset(size.width * 0.92f, size.height * 0.15f)
                                )
                                drawCircle(
                                    color = Color(0xFFFFD54F).copy(alpha = 0.10f),
                                    radius = size.height * 0.35f,
                                    center = Offset(size.width * 0.78f, size.height * 0.88f)
                                )
                            }
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Business,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isBangla) "বেসরকারি প্রতিষ্ঠান, MFS ও ব্যাংক" else "Private Institutions, MFS & Banks",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 17.sp
                                        ),
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (isBangla) {
                                            "MFS সেবা, প্রাইভেট ও আন্তর্জাতিক বিশ্ববিদ্যালয় এবং বেসরকারি ব্যাংক (${formatStatCount(totalCount, true)}টি)"
                                        } else {
                                            "MFS services, private & international universities and private banks ($totalCount)"
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                                        color = Color.White.copy(alpha = 0.88f),
                                        textAlign = TextAlign.Justify
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PrivateQuickAccessChip(
                                    label = if (isBangla) "সকল বিশ্ববিদ্যালয় তালিকা" else "Full Universities Directory",
                                    icon = Icons.Rounded.School,
                                    onClick = {
                                        onOpenCategoryDetail(CategoryDetailTarget.PrivateInternationalUniversities)
                                    },
                                    testTag = "private_open_all_universities_btn",
                                    modifier = Modifier.weight(1f)
                                )
                                PrivateQuickAccessChip(
                                    label = if (isBangla) "সকল ব্যাংক ডিরেক্টরি" else "All Banks Directory",
                                    icon = Icons.Rounded.AccountBalance,
                                    onClick = {
                                        onOpenCategoryDetail(CategoryDetailTarget.AllGovtBanks)
                                    },
                                    testTag = "private_open_all_banks_btn",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PrivateQuickAccessChip(
                                    label = if (isBangla) "MFS সেবা ডিরেক্টরি" else "MFS Services",
                                    icon = Icons.Rounded.AccountBalanceWallet,
                                    onClick = {
                                        onOpenCategoryDetail(CategoryDetailTarget.MfsServices)
                                    },
                                    testTag = "private_open_mfs_services_btn",
                                    modifier = Modifier.weight(1f)
                                )
                                PrivateQuickAccessChip(
                                    label = if (isBangla) "মোবাইল অপারেটর ও সিম" else "Mobile Operators",
                                    icon = Icons.Rounded.SimCard,
                                    onClick = {
                                        onOpenCategoryDetail(CategoryDetailTarget.MobileOperators)
                                    },
                                    testTag = "private_open_mobile_operators_btn",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            item(key = "private_search_bar", contentType = "search_bar") {
                SearchPillBar(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = if (isBangla) {
                        "MFS, মোবাইল অপারেটর (GP, Robi), বিশ্ববিদ্যালয় বা ব্যাংক খুঁজুন..."
                    } else {
                        "Search MFS, mobile operators, universities or banks..."
                    },
                    testTag = "private_search_input"
                )
            }

            item(key = "private_filter_row", contentType = "filter_row") {
                val pinkAccent = categoryColorStyle("pink").iconTint
                val tealAccent = categoryColorStyle("teal").iconTint
                val purpleAccent = categoryColorStyle("purple").iconTint
                val cyanAccent = categoryColorStyle("cyan").iconTint
                val indigoAccent = categoryColorStyle("indigo").iconTint
                val chips = remember(
                    isBangla,
                    totalCount,
                    allMfsServices.size,
                    allMobileOperators.size,
                    privateUniversitiesCount,
                    allPrivateBanks.size,
                    intlUniversitiesCount,
                    ext.brandPrimary,
                    pinkAccent,
                    tealAccent,
                    purpleAccent,
                    cyanAccent,
                    indigoAccent
                ) {
                    listOf(
                        Triple(
                            PrivateSectorFilter.ALL,
                            if (isBangla) "সবগুলো (${formatStatCount(totalCount, true)})" else "All ($totalCount)",
                            ext.brandPrimary
                        ),
                        Triple(
                            PrivateSectorFilter.MFS_SERVICES,
                            if (isBangla) "MFS সেবা (${formatStatCount(allMfsServices.size, true)})" else "MFS Services (${allMfsServices.size})",
                            pinkAccent
                        ),
                        Triple(
                            PrivateSectorFilter.MOBILE_OPERATORS,
                            if (isBangla) "মোবাইল অপারেটর (${formatStatCount(allMobileOperators.size, true)})" else "Operators (${allMobileOperators.size})",
                            tealAccent
                        ),
                        Triple(
                            PrivateSectorFilter.PRIVATE_UNIVERSITIES,
                            if (isBangla) "প্রাইভেট বিশ্ববিদ্যালয় (${formatStatCount(privateUniversitiesCount, true)})" else "Private Universities ($privateUniversitiesCount)",
                            purpleAccent
                        ),
                        Triple(
                            PrivateSectorFilter.PRIVATE_BANKS,
                            if (isBangla) "বেসরকারি ব্যাংক (${formatStatCount(allPrivateBanks.size, true)})" else "Private Banks (${allPrivateBanks.size})",
                            cyanAccent
                        ),
                        Triple(
                            PrivateSectorFilter.INTERNATIONAL_UNIVERSITIES,
                            if (isBangla) "আন্তর্জাতিক বিশ্ববিদ্যালয় (${formatStatCount(intlUniversitiesCount, true)})" else "International ($intlUniversitiesCount)",
                            indigoAccent
                        )
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .testTag("private_filter_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chips.forEach { (filter, label, accent) ->
                        val selected = activeFilter == filter
                        Surface(
                            onClick = { activeFilter = filter },
                            shape = RoundedCornerShape(50),
                            color = if (selected) accent else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) accent else ext.cardBorder
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("private_filter_${filter.name.lowercase()}")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Normal
                                ),
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            if (filteredMfsServices.isEmpty() && filteredMobileOperators.isEmpty() && filteredUniversities.isEmpty() && filteredBanks.isEmpty()) {
                item(key = "private_empty_state", contentType = "empty_state") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SearchOff,
                                contentDescription = null,
                                tint = ext.textMuted,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = if (isBangla) "কোনো বেসরকারি প্রতিষ্ঠান পাওয়া যায়নি" else "No private institutions matched",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            } else {
                if (filteredMfsServices.isNotEmpty()) {
                    item(key = "private_mfs_header", contentType = "section_header") {
                        HomeSectionHeader(
                            title = if (isBangla) "MFS সেবা (মোবাইল ব্যাংকিং)" else "MFS Services (Mobile Banking)",
                            subtitle = if (isBangla) "বিকাশ, নগদ, রকেট ও উপায় — ইউএসএসডি, হটলাইন ও সেবাসমূহ" else "bKash, Nagad, Rocket & upay — USSD, hotlines & services",
                            icon = Icons.Rounded.AccountBalanceWallet,
                            colorKey = "pink",
                            countText = if (isBangla) "${formatStatCount(filteredMfsServices.size, true)}টি" else "${filteredMfsServices.size}",
                            actionLabel = if (isBangla) "MFS ডিরেক্টরি" else "MFS Directory",
                            onActionClick = {
                                onOpenCategoryDetail(CategoryDetailTarget.MfsServices)
                            }
                        )
                    }
                    item(key = "private_mfs_warning_banner", contentType = "mfs_warning_banner") {
                        MfsOfficialWarningBanner(
                            isBangla = isBangla,
                            testTag = "private_mfs_warning_banner"
                        )
                    }
                    items(
                        items = filteredMfsServices,
                        key = { mfs -> "priv_tab_mfs_${mfs.serviceId}" },
                        contentType = { "mfs_provider_card" }
                    ) { provider ->
                        MfsProviderSummaryCard(
                            provider = provider,
                            isBangla = isBangla,
                            isPinned = provider.serviceId in pinnedSet,
                            cardTestTag = "priv_mfs_card_${provider.serviceId}",
                            ussdTestTag = "priv_mfs_ussd_${provider.serviceId}",
                            callTestTag = "priv_mfs_call_${provider.serviceId}",
                            openTestTag = "priv_mfs_open_${provider.serviceId}",
                            onTogglePin = {
                                onTogglePin(
                                    provider.serviceId,
                                    if (isBangla) provider.nameBn else provider.nameEn
                                )
                            },
                            onSelectProvider = {
                                onOpenCategoryDetail(CategoryDetailTarget.MfsProviderDetail(provider))
                            },
                            onDialHotline = { onDialNumber(provider.contacts.hotline) },
                            onCopyUssd = { onCopyText("USSD (${provider.provider})", provider.ussdCode) }
                        )
                    }
                }

                if (filteredMobileOperators.isNotEmpty()) {
                    item(key = "private_mobile_operators_header", contentType = "section_header") {
                        HomeSectionHeader(
                            title = if (isBangla) "মোবাইল অপারেটর ও সিম সেবা" else "Mobile Operators & SIM Services",
                            subtitle = if (isBangla) "গ্রামীণফোন, রবি, সার্কেল, বাংলালিংক ও টেলিটক — USSD ও কাস্টমার কেয়ার" else "GP, Robi, Cirkle, Banglalink & Teletalk — USSD & care",
                            icon = Icons.Rounded.SimCard,
                            colorKey = "teal",
                            countText = if (isBangla) "${formatStatCount(filteredMobileOperators.size, true)}টি" else "${filteredMobileOperators.size}",
                            actionLabel = if (isBangla) "সব অপারেটর" else "Operators",
                            onActionClick = {
                                onOpenCategoryDetail(CategoryDetailTarget.MobileOperators)
                            }
                        )
                    }
                    items(
                        items = filteredMobileOperators,
                        key = { op -> "priv_tab_tel_${op.serviceId}" },
                        contentType = { "mobile_operator_card" }
                    ) { operator ->
                        MobileOperatorSummaryCard(
                            operator = operator,
                            isBangla = isBangla,
                            isPinned = operator.serviceId in pinnedSet,
                            cardTestTag = "priv_tel_card_${operator.serviceId}",
                            ussdTestTag = "priv_tel_ussd_${operator.serviceId}",
                            callTestTag = "priv_tel_call_${operator.serviceId}",
                            openTestTag = "priv_tel_open_${operator.serviceId}",
                            onTogglePin = {
                                onTogglePin(
                                    operator.serviceId,
                                    if (isBangla) operator.nameBn else operator.nameEn
                                )
                            },
                            onSelectOperator = {
                                onOpenCategoryDetail(CategoryDetailTarget.MobileOperatorDetail(operator))
                            },
                            onDialHotline = { onDialNumber(operator.customerCare.hotline) },
                            onCopyUssd = {
                                if (operator.primaryUssd.isNotBlank()) {
                                    onCopyText("USSD (${operator.provider})", operator.primaryUssd)
                                }
                            }
                        )
                    }
                }

                if (filteredUniversities.isNotEmpty()) {
                    item(key = "private_univ_header", contentType = "section_header") {
                        HomeSectionHeader(
                            title = if (isBangla) "প্রাইভেট ও আন্তর্জাতিক বিশ্ববিদ্যালয়" else "Private & International Universities",
                            subtitle = if (isBangla) "ইউজিসি অনুমোদিত বিশ্ববিদ্যালয়সমূহ" else "UGC-approved private & international universities",
                            icon = Icons.Rounded.School,
                            colorKey = "purple",
                            countText = if (isBangla) "${formatStatCount(filteredUniversities.size, true)}টি" else "${filteredUniversities.size}",
                            actionLabel = if (isBangla) "ক্যাটাগরি দেখুন" else "Categories",
                            onActionClick = {
                                onOpenCategoryDetail(CategoryDetailTarget.PrivateInternationalUniversities)
                            }
                        )
                    }
                    items(
                        items = filteredUniversities,
                        key = { (_, item) -> "priv_tab_univ_${item.id}" },
                        contentType = { "priv_intl_university_card" }
                    ) { (categoryId, item) ->
                        val visual = privIntlCategoryVisual(categoryId)
                        PrivateInternationalUniversityCard(
                            item = item,
                            visual = visual,
                            isBangla = isBangla,
                            isPinned = item.id in pinnedSet,
                            onTogglePin = { onTogglePin(item.id, if (isBangla && item.nameBn.isNotBlank()) item.nameBn else item.nameEn) },
                            onOpenPortal = {
                                val title = if (isBangla && item.nameBn.isNotBlank()) item.nameBn else item.nameEn
                                onOpenUrl(title, item.website)
                            }
                        )
                    }
                }

                if (filteredBanks.isNotEmpty()) {
                    item(key = "private_banks_header", contentType = "section_header") {
                        HomeSectionHeader(
                            title = if (isBangla) "বেসরকারি বাণিজ্যিক ও ইসলামী ব্যাংক" else "Private Commercial & Islamic Banks",
                            subtitle = if (isBangla) "ওয়েবসাইট, হটলাইন ও SWIFT কোড" else "Official websites, hotlines & SWIFT codes",
                            icon = Icons.Rounded.AccountBalance,
                            colorKey = "cyan",
                            countText = if (isBangla) "${formatStatCount(filteredBanks.size, true)}টি" else "${filteredBanks.size}",
                            actionLabel = if (isBangla) "সব ব্যাংক" else "All Banks",
                            onActionClick = {
                                onOpenCategoryDetail(CategoryDetailTarget.AllGovtBanks)
                            }
                        )
                    }
                    items(
                        items = filteredBanks,
                        key = { bank -> "priv_tab_bank_${bank.id}" },
                        contentType = { "bank_detail_card" }
                    ) { bank ->
                        BankDetailCard(
                            item = bank,
                            colorKey = bankGroupColorKey(bank.bankCategory),
                            isBangla = isBangla,
                            isPinned = bank.id in pinnedSet,
                            onTogglePin = { onTogglePin(bank.id, if (isBangla) bank.nameBn else bank.nameEn) },
                            onOpenPortal = { onOpenUrl(if (isBangla) bank.nameBn else bank.nameEn, bank.url) },
                            onDialNumber = onDialNumber,
                            onCopySwift = { swift -> onCopyText("SWIFT", swift) }
                        )
                    }
                }
            }

            item(key = "private_bottom_spacer", contentType = "bottom_spacer") { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PrivateQuickAccessChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.16f),
        border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.28f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                color = Color.White,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
