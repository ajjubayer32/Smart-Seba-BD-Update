package com.example

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.example.admin.AdminWebServer
import com.example.data.GovDirectoryRepository
import com.example.data.PreferencesRepository
import com.example.ui.GovBdUiState
import com.example.ui.components.isGenericFaviconUrl
import com.example.ui.components.normalizeOfficialLogoUrl
import com.example.ui.components.resolveBundledLogoRes
import com.example.ui.components.resolveOfficialLogoUrl
import com.example.ui.screens.formatDeveloperCopyrightYears
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.net.HttpURLConnection
import java.net.URL

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @After
  fun tearDown() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    PreferencesRepository(context).clearAllPreferences()
  }

  private fun waitForHomeReady() {
    composeTestRule.mainClock.advanceTimeBy(2200L)
    composeTestRule.waitUntil(timeoutMillis = 8000L) {
      composeTestRule.onAllNodesWithTag("home_search_input").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.waitForIdle()
  }

  @Test
  fun `app name is Smart Seba BD`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Smart Seba BD", appName)
  }

  @Test
  fun `default language is bangla and browser preference uses external browser`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = PreferencesRepository(context)
    assertTrue(prefs.isBanglaFlow.first())
    assertFalse(prefs.openInAppBrowserFlow.first())
  }

  @Test
  fun `directory json offices json citizen services and home catalog load cleanly`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = GovDirectoryRepository(context)
    val data = repo.loadDirectoryData()
    val offices = repo.loadOfficesDirectory()
    val citizenCategories = repo.loadCitizenServices()
    val homeCatalog = repo.loadHomeDirectoryCatalog()

    assertFalse(data.appInfo.isOfficialGovernmentApp)
    assertEquals(7, data.categories.size)
    assertEquals(41, data.allWebsites.size)
    assertEquals(8, data.divisions.size)
    assertEquals(64, data.allDistricts.size)

    assertEquals(8, offices.categories.size)
    assertEquals(99, offices.allOffices.size)
    assertEquals(99, offices.categories.sumOf { it.websites.size })

    assertEquals(15, citizenCategories.size)
    val allCitizenServices = citizenCategories.flatMap { it.services }
    assertEquals(95, allCitizenServices.size)
    assertEquals(
      listOf(
        "identity_registration",
        "education_boards_results",
        "land_services",
        "tax_social_safety",
        "police_security_services",
        "expatriate_services"
      ),
      citizenCategories.take(6).map { it.id }
    )
    assertTrue(citizenCategories.take(6).all { it.urgent })
    val cityCorps = citizenCategories.first { it.id == "city_corporations" }
    assertEquals(12, cityCorps.services.size)
    assertTrue(cityCorps.services.any { it.nameEn == "Barishal City Corporation" && it.url == "https://barishalcity.gov.bd" })

    assertEquals(19, homeCatalog.orgCategories.size)
    assertEquals(60, homeCatalog.govtBanks.size)
    assertEquals(8, homeCatalog.lawJusticeGroups.size)
    val eduBoards = homeCatalog.orgCategories.first { it.id == "org_education_board" }
    assertEquals(11, eduBoards.items.size)
    assertTrue(homeCatalog.govtBanks.all { it.url.startsWith("https://") && (it.logoUrl.isBlank() || it.logoUrl.startsWith("https://")) })
    assertTrue(homeCatalog.govtBanks.count { it.logoUrl.startsWith("https://") } >= 45)

    assertTrue(data.allWebsites.any { GovDirectoryRepository.matchesSearch(it, "jonmo") })
    assertTrue(data.allWebsites.any { GovDirectoryRepository.matchesSearch(it, "pasport", enableTypoTolerance = true) })
  }

  @Test
  fun `main activity shows splash screen then transitions to redesigned bangla home screen`() {
    composeTestRule.onAllNodesWithText("স্মার্ট সেবা বিডি")[0].assertIsDisplayed()
    composeTestRule.onNodeWithText("স্মার্ট সেবা বাংলাদেশ").assertIsDisplayed()
    composeTestRule.onNodeWithText("সকল ই-সেবা ও তথ্য বাতায়ন").assertIsDisplayed()
    composeTestRule.onNodeWithText("একটি স্বতন্ত্র ও বেসরকারি তথ্য সহায়িকা উদ্যোগ").assertIsDisplayed()

    composeTestRule.mainClock.advanceTimeBy(2200L)
    composeTestRule.waitUntil(timeoutMillis = 8000L) {
      composeTestRule.onAllNodesWithTag("home_featured_banner").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.mainClock.advanceTimeBy(450L)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("curved_blue_top_header").assertIsDisplayed()
    composeTestRule.onAllNodesWithText("স্মার্ট সেবা বিডি")[0].assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_featured_banner").assertIsDisplayed()
    composeTestRule.onNodeWithText("প্রয়োজনীয় সরকারি সেবা,\nএখন হাতের মুঠোয়").assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithTag("banner_explore_all_btn").fetchSemanticsNodes().isEmpty())
    composeTestRule.onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("quick_grid_more"))
    composeTestRule.onNodeWithTag("quick_grid_more").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("category_detail_screen").assertIsDisplayed()
    composeTestRule.onNodeWithText("সকল মূল ক্যাটাগরি").assertIsDisplayed()
  }

  @Test
  fun `header actions and 4 bottom tabs work and other hub opens featured bangladesh and offices`() {
    waitForHomeReady()

    composeTestRule.onNodeWithTag("header_app_icon", useUnmergedTree = true).assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithTag("theme_toggle_button").fetchSemanticsNodes().isEmpty())
    composeTestRule.onNodeWithTag("top_search_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("top_saved_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("top_settings_button").assertIsDisplayed()

    composeTestRule.onNodeWithTag("bottom_tab_home").assertIsDisplayed()
    composeTestRule.onNodeWithTag("bottom_tab_citizen_services").assertIsDisplayed()
    composeTestRule.onNodeWithTag("bottom_tab_other").assertIsDisplayed()
    composeTestRule.onNodeWithTag("bottom_tab_helplines").assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithTag("bottom_tab_about").fetchSemanticsNodes().isEmpty())
    assertTrue(composeTestRule.onAllNodesWithTag("bottom_tab_pinned").fetchSemanticsNodes().isEmpty())

    // Open Citizen Services bottom tab and verify City Corporations filter & full-card click on Barishal
    composeTestRule.onNodeWithTag("bottom_tab_citizen_services").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("citizen_services_list").assertIsDisplayed()
    composeTestRule.onNodeWithTag("citizen_filters_row")
      .performScrollToNode(hasTestTag("citizen_filter_city_corporations"))
    composeTestRule.onNodeWithTag("citizen_filter_city_corporations").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("citizen_services_list")
      .performScrollToNode(hasTestTag("citizen_service_card_citsvc_city_corporations_11"))
    composeTestRule.onNodeWithTag("citizen_service_card_citsvc_city_corporations_11").assertIsDisplayed()
    composeTestRule.onNodeWithTag("citizen_service_card_citsvc_city_corporations_11").performClick()
    composeTestRule.waitForIdle()

    val app = ApplicationProvider.getApplicationContext<Application>()
    val barishalIntent = Shadows.shadowOf(app).nextStartedActivity
    assertEquals(Intent.ACTION_VIEW, barishalIntent?.action)
    assertEquals("https://barishalcity.gov.bd", barishalIntent?.dataString)

    // Open Other Hub tab -> verify featured Bangladesh card, absence of settings/citizen_services, and open Offices
    composeTestRule.onNodeWithTag("bottom_tab_other").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("other_hub_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("hub_bangladesh_admin").assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithTag("hub_settings").fetchSemanticsNodes().isEmpty())
    assertTrue(composeTestRule.onAllNodesWithTag("hub_citizen_services").fetchSemanticsNodes().isEmpty())

    composeTestRule.onNodeWithTag("other_hub_list")
      .performScrollToNode(hasTestTag("hub_offices_ministries"))
    composeTestRule.onNodeWithTag("hub_offices_ministries").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("দপ্তরসমূহ ও সেবাসমূহ").assertIsDisplayed()
    composeTestRule.onNodeWithTag("chip_offices_99").assertIsDisplayed()

    // Top Saved button opens Pinned & Saved screen, then Back returns to root tab bar
    composeTestRule.onNodeWithTag("top_saved_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("pinned_saved_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("saved_back_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("bottom_tab_helplines").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("helpline_card_999").assertIsDisplayed()
  }

  @Test
  fun `long pressing citizen service card and home bank card pins them to saved screen`() {
    waitForHomeReady()

    // Long-press a Citizen Service card to pin it
    composeTestRule.onNodeWithTag("bottom_tab_citizen_services").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("citizen_services_list")
      .performScrollToNode(hasTestTag("citizen_service_card_citsvc_identity_registration_0"))
    composeTestRule.onNodeWithTag("citizen_service_card_citsvc_identity_registration_0")
      .performTouchInput { longClick() }
    composeTestRule.waitForIdle()

    // Return to Home and long-press Bangladesh Bank card
    composeTestRule.onNodeWithTag("bottom_tab_home").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("bank_card_bank_bb"))
    composeTestRule.onNodeWithTag("bank_card_bank_bb")
      .performTouchInput { longClick() }
    composeTestRule.waitForIdle()

    // Verify both long-pressed items appear in Saved / Pinned screen
    composeTestRule.onNodeWithTag("top_saved_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("pinned_saved_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("pinned_saved_list")
      .performScrollToNode(hasTestTag("pinned_tab_card_citsvc_identity_registration_0"))
    composeTestRule.onNodeWithTag("pinned_tab_card_citsvc_identity_registration_0").assertIsDisplayed()
    composeTestRule.onNodeWithTag("pinned_saved_list")
      .performScrollToNode(hasTestTag("pinned_tab_card_bank_bb"))
    composeTestRule.onNodeWithTag("pinned_tab_card_bank_bb").assertIsDisplayed()
  }

  @Test
  fun `two step category drill down opens 19 categories banks and 11 education boards and top saved manages pinned items`() {
    waitForHomeReady()

    // Home should not contain inline pinned section
    assertTrue(composeTestRule.onAllNodesWithText("আমার পিন করা সেবা").fetchSemanticsNodes().isEmpty())

    // Scroll to 11 Education Boards highlight card and open it
    composeTestRule.onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("home_edu_boards_highlight_card"))
    composeTestRule.onNodeWithTag("home_edu_boards_highlight_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_edu_boards_highlight_card").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("category_detail_screen").assertIsDisplayed()
    composeTestRule.onNodeWithText("বাংলাদেশের সকল শিক্ষা বোর্ড").assertIsDisplayed()

    // Pin the Dhaka Board from inside CategoryDetailScreen and open it in external browser
    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("org_card_eb_dhaka"))
    composeTestRule.onNodeWithTag("pin_btn_eb_dhaka").performClick()
    composeTestRule.mainClock.advanceTimeBy(4500L)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("org_open_eb_dhaka").performClick()
    composeTestRule.waitForIdle()

    val app = ApplicationProvider.getApplicationContext<Application>()
    val boardIntent = Shadows.shadowOf(app).nextStartedActivity
    assertEquals(Intent.ACTION_VIEW, boardIntent?.action)
    assertTrue(boardIntent?.dataString?.contains("dhakaeducationboard") == true)

    // Back to Home, also pin Bangladesh Bank, and verify Top Saved button displays both with reorder arrows
    composeTestRule.onNodeWithTag("category_detail_list").performScrollToIndex(0)
    composeTestRule.onNodeWithTag("category_detail_back_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("bank_card_bank_bb"))
    composeTestRule.onNodeWithTag("bank_card_bank_bb").assertIsDisplayed()
    composeTestRule.onNodeWithTag("pin_btn_bank_bb", useUnmergedTree = true).performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("top_saved_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("pinned_saved_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("pinned_saved_list")
      .performScrollToNode(hasTestTag("pinned_tab_card_eb_dhaka"))
    composeTestRule.onNodeWithTag("pinned_tab_card_eb_dhaka").assertIsDisplayed()
    composeTestRule.onNodeWithTag("pinned_saved_list")
      .performScrollToNode(hasTestTag("pinned_tab_card_bank_bb"))
    composeTestRule.onNodeWithTag("pinned_tab_card_bank_bb").assertIsDisplayed()
    composeTestRule.onNodeWithTag("pinned_saved_list")
      .performScrollToNode(hasTestTag("pinned_move_up_bank_bb"))
    composeTestRule.onNodeWithTag("pinned_move_up_bank_bb").performClick()
    composeTestRule.waitForIdle()
  }

  @Test
  fun `search shows instant suggestions and tapping opens portal detail sheet`() {
    waitForHomeReady()

    composeTestRule.onNodeWithTag("home_search_input").performTextInput("ni")
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("search_suggestions_panel").assertIsDisplayed()
    composeTestRule.onNodeWithTag("suggestion_site_nid_service").assertIsDisplayed()
    composeTestRule.onNodeWithTag("suggestion_site_nid_service").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("portal_detail_bottom_sheet").assertIsDisplayed()
    composeTestRule.onNodeWithTag("portal_detail_open_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("portal_detail_close_btn").performClick()
    composeTestRule.waitForIdle()
  }

  @Test
  fun `settings screen shows browser admin ip card without in-app admin login and supports language switch`() {
    waitForHomeReady()

    composeTestRule.onNodeWithTag("top_settings_button").performClick()
    composeTestRule.waitForIdle()

    assertTrue(composeTestRule.onAllNodesWithTag("open_admin_portal_btn").fetchSemanticsNodes().isEmpty())
    assertTrue(composeTestRule.onAllNodesWithTag("admin_login_card").fetchSemanticsNodes().isEmpty())

    composeTestRule.onNodeWithTag("settings_list")
      .performScrollToNode(hasTestTag("settings_section_appearance_card"))
    composeTestRule.onNodeWithTag("settings_section_appearance_card").assertIsDisplayed()

    composeTestRule.onNodeWithTag("settings_list")
      .performScrollToNode(hasTestTag("browser_admin_card"))
    composeTestRule.onNodeWithTag("browser_admin_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("browser_admin_ip_text").assertIsDisplayed()
    composeTestRule.onNodeWithTag("browser_admin_open_btn").assertIsDisplayed()

    assertTrue(composeTestRule.onAllNodesWithTag("settings_source_expanded_content").fetchSemanticsNodes().isEmpty())
    composeTestRule.onNodeWithTag("settings_list")
      .performScrollToNode(hasTestTag("settings_info_sources"))
    composeTestRule.onNodeWithTag("settings_info_sources").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("settings_list")
      .performScrollToNode(hasTestTag("visit_bangladesh_portal_btn"))
    composeTestRule.onNodeWithTag("settings_source_expanded_content").assertIsDisplayed()
    composeTestRule.onNodeWithTag("visit_bangladesh_portal_btn").assertIsDisplayed()

    composeTestRule.onNodeWithTag("settings_list")
      .performScrollToNode(hasTestTag("settings_theme_switch"))
    composeTestRule.onNodeWithTag("settings_theme_switch").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("settings_list")
      .performScrollToNode(hasTestTag("settings_lang_en"))
    assertTrue(composeTestRule.onAllNodesWithText("Hind Siliguri", substring = true).fetchSemanticsNodes().isEmpty())
    assertTrue(composeTestRule.onAllNodesWithText("Roboto", substring = true).fetchSemanticsNodes().isEmpty())
    composeTestRule.onNodeWithTag("settings_lang_en").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5000L) {
      composeTestRule.onAllNodesWithText("App Language").fetchSemanticsNodes().isNotEmpty()
    }
    assertTrue(composeTestRule.onAllNodesWithText("Hind Siliguri", substring = true).fetchSemanticsNodes().isEmpty())
    assertTrue(composeTestRule.onAllNodesWithText("Roboto", substring = true).fetchSemanticsNodes().isEmpty())
    composeTestRule.onNodeWithTag("settings_list")
      .performScrollToNode(hasText("Settings & Preferences"))
    composeTestRule.onNodeWithText("Settings & Preferences").assertIsDisplayed()
  }

  @Test
  fun `embedded AdminWebServer authenticates and persists live branding and upazila updates`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = PreferencesRepository(context)
    val repo = GovDirectoryRepository(context)
    val adminDir = repo.loadBdAdminDirectory()
    val state = GovBdUiState(
      isLoading = false,
      bdAdminDirectory = adminDir,
      citizenServiceCategories = repo.loadCitizenServices()
    )
    val server = AdminWebServer(context, prefs, stateProvider = { state })
    assertTrue(server.start(0))
    val port = server.actualPort
    try {
      val dashConn = (URL("http://127.0.0.1:$port/").openConnection() as HttpURLConnection)
      assertEquals(200, dashConn.responseCode)
      val html = dashConn.inputStream.bufferedReader().readText()
      assertTrue(html.contains("Smart Seba BD — Browser Admin Portal"))
      dashConn.disconnect()

      val loginResp = httpPostJson(
        "http://127.0.0.1:$port/api/login",
        JSONObject().put("userId", PreferencesRepository.DEFAULT_ADMIN_USER_ID).put("password", "123456").toString()
      )
      assertTrue(loginResp.getBoolean("ok"))
      val token = loginResp.getString("token")

      val stateConn = (URL("http://127.0.0.1:$port/api/state").openConnection() as HttpURLConnection).apply {
        setRequestProperty("Authorization", "Bearer $token")
      }
      assertEquals(200, stateConn.responseCode)
      val stateJson = JSONObject(stateConn.inputStream.bufferedReader().readText())
      assertEquals(502, stateJson.getJSONObject("stats").getInt("upazilas"))
      assertEquals(4568, stateJson.getJSONObject("stats").getInt("unionsNational"))
      stateConn.disconnect()

      val brandResp = httpPostJson(
        "http://127.0.0.1:$port/api/branding",
        JSONObject().put("appNameBn", "স্মার্ট সেবা বিডি লাইভ").toString(),
        token = token
      )
      assertTrue(brandResp.getBoolean("ok"))
      assertEquals("স্মার্ট সেবা বিডি লাইভ", prefs.appBrandingPatchFlow.first().appNameBn)

      val upzResp = httpPostJson(
        "http://127.0.0.1:$port/api/admin-unit/save",
        JSONObject()
          .put("type", "upazila_update")
          .put("districtId", "101")
          .put("upazilaId", "upz_101_0")
          .put("nameEn", "Amtali")
          .put("nameBn", "আমতলী")
          .put("url", "https://amtali.barguna.gov.bd/")
          .toString(),
        token = token
      )
      assertTrue(upzResp.getBoolean("ok"))
      assertEquals(
        "https://amtali.barguna.gov.bd/",
        prefs.adminUnitPatchFlow.first().upazilaOverrides["upz_101_0"]?.url
      )

      val resetResp = httpPostJson("http://127.0.0.1:$port/api/reset", "{}", token = token)
      assertTrue(resetResp.getBoolean("ok"))
      assertEquals(null, prefs.appBrandingPatchFlow.first().appNameBn)

      java.net.Socket("127.0.0.1", port).use { raw ->
        raw.getOutputStream().write("GET /".toByteArray())
      }
      val healthConn = (URL("http://127.0.0.1:$port/api/health").openConnection() as HttpURLConnection)
      assertEquals(200, healthConn.responseCode)
      healthConn.disconnect()
    } finally {
      server.stop()
    }
  }

  private fun httpPostJson(url: String, body: String, token: String? = null): JSONObject {
    val conn = (URL(url).openConnection() as HttpURLConnection).apply {
      requestMethod = "POST"
      doOutput = true
      setRequestProperty("Content-Type", "application/json")
      if (token != null) setRequestProperty("Authorization", "Bearer $token")
    }
    conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
    val code = conn.responseCode
    val stream = if (code in 200..299) conn.inputStream else conn.errorStream
    val text = stream.bufferedReader().readText()
    conn.disconnect()
    return JSONObject(text)
  }

  @Test
  fun `bangladesh admin json loads exact 8 divisions 64 districts 502 upazilas and 4568 national unions`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = GovDirectoryRepository(context)
    val adminDir = repo.loadBdAdminDirectory()

    assertEquals(8, adminDir.totalDivisions)
    assertEquals(64, adminDir.totalDistricts)
    assertEquals(502, adminDir.totalUpazilas)
    assertEquals(4386, adminDir.totalUnionsListed)
    assertEquals(4568, adminDir.totalUnionsNational)

    assertEquals(8, adminDir.divisions.size)
    assertEquals(64, adminDir.divisions.sumOf { it.districtCount })
    assertEquals(502, adminDir.divisions.sumOf { it.upazilaCount })
    assertEquals(4386, adminDir.divisions.sumOf { it.unionCount })

    val allUpazilas = adminDir.divisions.flatMap { it.districts }.flatMap { it.upazilas }
    assertEquals(502, allUpazilas.size)
    assertTrue(allUpazilas.all { it.url.startsWith("https://") && it.url.contains("gov.bd") })
  }

  @Test
  fun `bangladesh explorer via other hub displays govt seal header 4568 unions and drills down division district upazila union`() {
    waitForHomeReady()

    composeTestRule.onNodeWithTag("bottom_tab_other").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("hub_bangladesh_admin").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("bangladesh_header_govt_seal").assertIsDisplayed()
    composeTestRule.onNodeWithTag("stats_card_divisions").assertIsDisplayed()
    composeTestRule.onNodeWithTag("stats_card_districts").assertIsDisplayed()
    composeTestRule.onNodeWithTag("bangladesh_admin_list")
      .performScrollToNode(hasTestTag("stats_card_upazilas"))
    composeTestRule.onNodeWithTag("stats_card_upazilas").assertIsDisplayed()
    composeTestRule.onNodeWithTag("bangladesh_admin_list")
      .performScrollToNode(hasTestTag("stats_card_unions"))
    composeTestRule.onNodeWithTag("stats_card_unions").assertIsDisplayed()
    composeTestRule.onNodeWithText("৪,৫৬৮টি").assertIsDisplayed()

    composeTestRule.onNodeWithTag("bangladesh_admin_list")
      .performScrollToNode(hasTestTag("admin_division_card_1"))
    composeTestRule.onNodeWithTag("division_govt_seal_1", useUnmergedTree = true).assertIsDisplayed()
    composeTestRule.onNodeWithTag("admin_division_card_1").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("bangladesh_admin_list")
      .performScrollToNode(hasText("২য় ধাপ: জেলা নির্বাচন করুন (৬টি)"))
    composeTestRule.onNodeWithText("২য় ধাপ: জেলা নির্বাচন করুন (৬টি)").assertIsDisplayed()

    composeTestRule.onNodeWithTag("bangladesh_admin_list")
      .performScrollToNode(hasTestTag("admin_district_card_101"))
    composeTestRule.onNodeWithTag("district_govt_seal_101", useUnmergedTree = true).assertIsDisplayed()
    composeTestRule.onNodeWithTag("admin_district_card_101").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("bangladesh_admin_list")
      .performScrollToNode(hasText("৩য় ধাপ: উপজেলা নির্বাচন করুন (৬টি)"))
    composeTestRule.onNodeWithText("৩য় ধাপ: উপজেলা নির্বাচন করুন (৬টি)").assertIsDisplayed()

    composeTestRule.onNodeWithTag("bangladesh_admin_list")
      .performScrollToNode(hasTestTag("admin_upazila_card_upz_101_0"))
    composeTestRule.onNodeWithTag("upazila_govt_seal_upz_101_0", useUnmergedTree = true).assertIsDisplayed()
    composeTestRule.onNodeWithTag("admin_upazila_open_upz_101_0").assertIsDisplayed()
    composeTestRule.onNodeWithTag("admin_upazila_open_upz_101_0").performClick()
    composeTestRule.waitForIdle()
    val app = ApplicationProvider.getApplicationContext<Application>()
    val upazilaIntent = Shadows.shadowOf(app).nextStartedActivity
    assertEquals(Intent.ACTION_VIEW, upazilaIntent?.action)
    assertTrue(upazilaIntent?.dataString?.contains("amtali.barguna.gov.bd") == true)

    composeTestRule.onNodeWithTag("admin_upazila_card_upz_101_0").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("bangladesh_admin_list")
      .performScrollToNode(hasText("৪র্থ ধাপ: ইউনিয়ন তালিকা (৭টি)"))
    composeTestRule.onNodeWithText("৪র্থ ধাপ: ইউনিয়ন তালিকা (৭টি)").assertIsDisplayed()
    composeTestRule.onNodeWithTag("bangladesh_admin_list")
      .performScrollToNode(hasText("Atharagashia"))
    composeTestRule.onNodeWithText("Atharagashia").assertIsDisplayed()
    composeTestRule.onNodeWithTag("union_govt_seal_1", useUnmergedTree = true).assertIsDisplayed()
  }

  @Test
  fun `search history datastore saves deduplicates removes and clears queries`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = PreferencesRepository(context)

    prefs.addRecentSearchQuery("passport")
    prefs.addRecentSearchQuery("nid")
    prefs.addRecentSearchQuery("Passport")
    assertEquals(listOf("Passport", "nid"), prefs.recentSearchQueriesFlow.first())

    prefs.removeRecentSearchQuery("nid")
    assertEquals(listOf("Passport"), prefs.recentSearchQueriesFlow.first())

    prefs.clearRecentSearchQueries()
    assertTrue(prefs.recentSearchQueriesFlow.first().isEmpty())
  }

  @Test
  fun `tapping search bar displays recent searches chips from datastore`() {
    waitForHomeReady()

    composeTestRule.onNodeWithTag("home_search_input").performTextInput("passport")
    composeTestRule.onNodeWithTag("home_search_input").performImeAction()
    composeTestRule.waitUntil(timeoutMillis = 5000L) {
      composeTestRule.onAllNodesWithTag("home_search_input_clear").fetchSemanticsNodes().isNotEmpty()
    }

    composeTestRule.onNodeWithTag("home_search_input_clear").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_search_input").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5000L) {
      composeTestRule.onAllNodesWithTag("recent_searches_panel").fetchSemanticsNodes().isNotEmpty()
    }

    composeTestRule.onNodeWithTag("recent_searches_title").assertIsDisplayed()
    composeTestRule.onNodeWithText("সাম্প্রতিক সার্চ").assertIsDisplayed()
    composeTestRule.onNodeWithTag("recent_search_chip_0").assertIsDisplayed()

    composeTestRule.onNodeWithTag("recent_search_chip_0").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5000L) {
      composeTestRule.onAllNodesWithTag("search_suggestions_panel").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("search_suggestions_panel"))
    composeTestRule.onNodeWithTag("search_suggestions_panel").assertIsDisplayed()
  }

  @Test
  fun `search result cards show Official Website indicator and open links in external browser`() {
    waitForHomeReady()

    composeTestRule.onNodeWithTag("home_search_input").performTextInput("passport")
    composeTestRule.waitUntil(timeoutMillis = 5000L) {
      composeTestRule.onAllNodesWithTag("search_suggestions_panel").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("compact_open_epassport"))
    composeTestRule.onNodeWithTag("portal_card_epassport").assertIsDisplayed()
    composeTestRule.onNodeWithTag("official_website_badge_epassport", useUnmergedTree = true).assertIsDisplayed()
    composeTestRule.onAllNodesWithText("অফিসিয়াল ওয়েবসাইট", useUnmergedTree = true).fetchSemanticsNodes().let { nodes ->
      assertTrue(nodes.isNotEmpty())
    }

    composeTestRule.onNodeWithTag("compact_open_epassport").performClick()
    composeTestRule.waitForIdle()

    val app = ApplicationProvider.getApplicationContext<Application>()
    val launchedIntent = Shadows.shadowOf(app).nextStartedActivity
    assertEquals(Intent.ACTION_VIEW, launchedIntent?.action)
    assertTrue(launchedIntent?.hasCategory(Intent.CATEGORY_BROWSABLE) == true)
    assertTrue(launchedIntent?.dataString?.startsWith("https://") == true)
    assertTrue(launchedIntent?.dataString?.contains("epassport") == true)
  }

  @Test
  fun `copyright year range auto updates each year`() {
    assertEquals("26-27", formatDeveloperCopyrightYears(2026))
    assertEquals("27-28", formatDeveloperCopyrightYears(2027))
    assertEquals("99-00", formatDeveloperCopyrightYears(2099))
  }

  @Test
  fun `settings about has no numbers privacy modal links to smart seba policy and developer card switches language`() {
    waitForHomeReady()

    composeTestRule.onNodeWithTag("top_settings_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("settings_list")
      .performScrollToNode(hasTestTag("settings_info_about"))
    composeTestRule.onNodeWithTag("settings_info_about").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("about_app_modal_body").assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithText("333", substring = true).fetchSemanticsNodes().isEmpty())
    assertTrue(composeTestRule.onAllNodesWithText("999", substring = true).fetchSemanticsNodes().isEmpty())
    composeTestRule.onNodeWithTag("settings_info_sheet_close").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("settings_list")
      .performScrollToNode(hasTestTag("settings_info_privacy"))
    composeTestRule.onNodeWithTag("settings_info_privacy").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("privacy_policy_external_link_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("privacy_policy_external_link_btn").performClick()
    composeTestRule.waitForIdle()

    val app = ApplicationProvider.getApplicationContext<Application>()
    val policyIntent = Shadows.shadowOf(app).nextStartedActivity
    assertEquals(Intent.ACTION_VIEW, policyIntent?.action)
    assertEquals(
      "https://jubayerappsstudio.blogspot.com/p/smart-seba-bd-privacy-policy.html",
      policyIntent?.dataString
    )

    composeTestRule.onNodeWithTag("settings_list")
      .performScrollToNode(hasTestTag("settings_developer_card"))
    composeTestRule.onNodeWithTag("settings_developer_card").assertIsDisplayed()
    composeTestRule.onNodeWithText("JUBAYER APP STUDIO").assertIsDisplayed()
    composeTestRule.onNodeWithText("Innovate. Create. Inspire").assertIsDisplayed()
    composeTestRule.onNodeWithText("আবদুল্লাহ আল জুবায়ের").assertIsDisplayed()
    composeTestRule.onNodeWithTag("settings_list")
      .performScrollToNode(hasTestTag("settings_bottom_spacer"))
    composeTestRule.onNodeWithText("iamjubayer@gmail.com").assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithText("https://jubayerstudiopolicy.blogspot.com").fetchSemanticsNodes().isEmpty())
    assertTrue(composeTestRule.onAllNodesWithText("https://jubayerappsstudio.blogspot.com", substring = true).fetchSemanticsNodes().isEmpty())

    composeTestRule.onNodeWithTag("settings_list")
      .performScrollToNode(hasTestTag("settings_lang_en"))
    composeTestRule.onNodeWithTag("settings_lang_en").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5000L) {
      composeTestRule.onAllNodesWithText("App Language").fetchSemanticsNodes().isNotEmpty()
    }

    composeTestRule.onNodeWithTag("settings_list")
      .performScrollToNode(hasTestTag("settings_developer_card"))
    composeTestRule.onNodeWithText("ABDULLAH AL JUBAYER").assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithText("আবদুল্লাহ আল জুবায়ের").fetchSemanticsNodes().isEmpty())
  }

  @Test
  fun `forces and ministries json assets load all 24 agencies 43 ministries and 9 nested ministry groups`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = GovDirectoryRepository(context)

    val forces = repo.loadForcesAgencies()
    assertEquals(24, forces.size)
    assertFalse(forces.any { it.id == 20 || it.website.contains("nsi.portal.gov.bd") })
    assertEquals("https://iphq.police.gov.bd/", forces.first { it.id == 17 }.website)
    assertEquals(4, forces.map { it.categoryBn }.distinct().size)
    assertTrue(forces.all { it.website.startsWith("https://") && it.logoUrl.startsWith("https://") && it.logoUrl.contains("wikimedia.org") && it.summaryBn.isNotBlank() && it.summaryEn.isNotBlank() })

    val ministriesData = repo.loadMinistriesDirectory()
    assertEquals(43, ministriesData.ministries.size)
    assertEquals(9, ministriesData.ministryDepartmentGroups.size)
    assertTrue(ministriesData.ministryDepartmentGroups.all { it.departments.isNotEmpty() && it.url.startsWith("https://") })
  }

  @Test
  fun `home global search discovers org items citizen services forces ministries nested divisions upazilas and helplines`() {
    waitForHomeReady()

    // 1. Search for an Org / Education Board ("dhaka board")
    composeTestRule.onNodeWithTag("home_search_input").performTextInput("dhaka board")
    composeTestRule.waitUntil(timeoutMillis = 5000L) {
      composeTestRule.onAllNodesWithTag("org_card_eb_dhaka").fetchSemanticsNodes().isNotEmpty() ||
        composeTestRule.onAllNodesWithTag("search_suggestions_panel").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("org_card_eb_dhaka"))
    composeTestRule.onNodeWithTag("org_card_eb_dhaka").assertIsDisplayed()

    // 2. Search for a Force / Agency ("rab")
    composeTestRule.onNodeWithTag("home_list").performScrollToIndex(0)
    composeTestRule.onNodeWithTag("home_search_input_clear").performClick()
    composeTestRule.onNodeWithTag("home_search_input").performTextInput("rab")
    composeTestRule.waitUntil(timeoutMillis = 5000L) {
      composeTestRule.onAllNodesWithTag("force_card_8").fetchSemanticsNodes().isNotEmpty() ||
        composeTestRule.onAllNodesWithTag("search_suggestions_panel").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("force_card_8"))
    composeTestRule.onNodeWithTag("force_card_8").assertIsDisplayed()

    // 3. Search for a Ministry Sub-Division ("bridges division")
    composeTestRule.onNodeWithTag("home_list").performScrollToIndex(0)
    composeTestRule.onNodeWithTag("home_search_input_clear").performClick()
    composeTestRule.onNodeWithTag("home_list").performScrollToIndex(0)
    composeTestRule.onNodeWithTag("home_search_input").performClick()
    composeTestRule.onNodeWithTag("home_search_input").performTextInput("bridges division")
    composeTestRule.waitUntil(timeoutMillis = 5000L) {
      composeTestRule.onAllNodesWithTag("search_dept_card_mdept_1_1").fetchSemanticsNodes().isNotEmpty() ||
        composeTestRule.onAllNodesWithTag("search_suggestions_panel").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("search_dept_card_mdept_1_1"))
    composeTestRule.onNodeWithTag("search_dept_card_mdept_1_1").assertIsDisplayed()

    // 4. Search for an Upazila ("amtali") and verify opening official portal
    composeTestRule.onNodeWithTag("home_list").performScrollToIndex(0)
    composeTestRule.onNodeWithTag("home_search_input_clear").performClick()
    composeTestRule.onNodeWithTag("home_list").performScrollToIndex(0)
    composeTestRule.onNodeWithTag("home_search_input").performClick()
    composeTestRule.onNodeWithTag("home_search_input").performTextInput("amtali")
    composeTestRule.waitUntil(timeoutMillis = 5000L) {
      composeTestRule.onAllNodesWithTag("search_admin_card_g_upz_upz_101_0").fetchSemanticsNodes().isNotEmpty() ||
        composeTestRule.onAllNodesWithTag("search_suggestions_panel").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("search_admin_card_g_upz_upz_101_0"))
    composeTestRule.onNodeWithTag("search_admin_card_g_upz_upz_101_0").performClick()
    composeTestRule.waitForIdle()
    val app = ApplicationProvider.getApplicationContext<Application>()
    val upzIntent = Shadows.shadowOf(app).nextStartedActivity
    assertEquals(Intent.ACTION_VIEW, upzIntent?.action)
    assertTrue(upzIntent?.dataString?.contains("amtali.barguna.gov.bd") == true)

    // 5. Search for Emergency Helpline ("999")
    composeTestRule.onNodeWithTag("home_list").performScrollToIndex(0)
    composeTestRule.onNodeWithTag("home_search_input_clear").performClick()
    composeTestRule.onNodeWithTag("home_list").performScrollToIndex(0)
    composeTestRule.onNodeWithTag("home_search_input").performClick()
    composeTestRule.onNodeWithTag("home_search_input").performTextInput("999")
    composeTestRule.waitUntil(timeoutMillis = 5000L) {
      composeTestRule.onAllNodesWithTag("search_helpline_card_999").fetchSemanticsNodes().isNotEmpty() ||
        composeTestRule.onAllNodesWithTag("search_suggestions_panel").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("search_helpline_card_999"))
    composeTestRule.onNodeWithTag("search_helpline_card_999").assertIsDisplayed()
  }

  @Test
  fun `back navigation restores category detail search and citizen filter and bangladesh hierarchy state`() {
    waitForHomeReady()

    // 1. CategoryDetailScreen: open 11 Education Boards, filter with "Sylhet", go to Settings, press Back -> query & result preserved
    composeTestRule.onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("home_edu_boards_highlight_card"))
    composeTestRule.onNodeWithTag("home_edu_boards_highlight_card").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("category_detail_search").performTextInput("sylhet")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("org_card_eb_sylhet"))
    composeTestRule.onNodeWithTag("org_card_eb_sylhet").assertIsDisplayed()

    composeTestRule.onNodeWithTag("top_settings_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("settings_back_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("category_detail_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("org_card_eb_sylhet").assertIsDisplayed()

    // 2. CitizenServicesScreen: select City Corporations, scroll to Barishal, visit Saved, press Back -> filter & item preserved
    composeTestRule.onNodeWithTag("bottom_tab_citizen_services").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("citizen_filters_row")
      .performScrollToNode(hasTestTag("citizen_filter_city_corporations"))
    composeTestRule.onNodeWithTag("citizen_filter_city_corporations").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("citizen_services_list")
      .performScrollToNode(hasTestTag("citizen_service_card_citsvc_city_corporations_11"))
    composeTestRule.onNodeWithTag("citizen_service_card_citsvc_city_corporations_11").assertIsDisplayed()

    composeTestRule.onNodeWithTag("top_saved_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("saved_back_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("citizen_services_list").assertIsDisplayed()
    composeTestRule.onNodeWithTag("citizen_service_card_citsvc_city_corporations_11").assertIsDisplayed()

    // 3. BangladeshScreen: drill down to Division 1 -> District 101, open Settings, press Back -> District level still preserved
    composeTestRule.onNodeWithTag("bottom_tab_other").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("hub_bangladesh_admin").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("bangladesh_admin_list")
      .performScrollToNode(hasTestTag("admin_division_card_1"))
    composeTestRule.onNodeWithTag("admin_division_card_1").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("top_settings_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("settings_back_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("bangladesh_admin_list")
      .performScrollToNode(hasTestTag("admin_district_card_101"))
    composeTestRule.onNodeWithTag("admin_district_card_101").assertIsDisplayed()
  }

  @Test
  fun `all 12 city corporations and 13 banks resolve to distinct bundled logos and palli sanchay bank displays on home`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = GovDirectoryRepository(context)
    val citizenCategories = repo.loadCitizenServices()
    val homeCatalog = repo.loadHomeDirectoryCatalog()

    val cityCorps = citizenCategories.first { it.id == "city_corporations" }.services
    assertEquals(12, cityCorps.size)
    val ccLogoIds = cityCorps.map { svc ->
      val resId = resolveBundledLogoRes(id = svc.id, url = svc.url)
      assertNotNull("Expected bundled logo for ${svc.id} (${svc.url})", resId)
      resId!!
    }
    assertEquals(12, ccLogoIds.toSet().size)

    val expectedBankIds = listOf(
      "bank_bb", "bank_sonali", "bank_janata", "bank_agrani", "bank_rupali",
      "bank_basic", "bank_bdbl", "bank_krishi", "bank_rakub", "bank_pkb",
      "bank_kb", "bank_ansarvdp", "bank_palli_sanchay"
    )
    val bankLogoIds = expectedBankIds.map { bankId ->
      val bank = homeCatalog.govtBanks.first { it.id == bankId }
      val resId = resolveBundledLogoRes(id = bank.id, url = bank.url, logoUrl = bank.logoUrl)
      assertNotNull("Expected bundled logo for ${bank.id} (${bank.url})", resId)
      resId!!
    }
    assertEquals(13, bankLogoIds.toSet().size)

    waitForHomeReady()
    composeTestRule.onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("home_banks_view_all_btn"))
    composeTestRule.onNodeWithTag("home_banks_view_all_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("org_card_bank_palli_sanchay"))
    composeTestRule.onNodeWithTag("org_card_bank_palli_sanchay").assertIsDisplayed()
    composeTestRule.onNodeWithTag("org_open_bank_palli_sanchay").performClick()
    composeTestRule.waitForIdle()

    val app = ApplicationProvider.getApplicationContext<Application>()
    val bankIntent = Shadows.shadowOf(app).nextStartedActivity
    assertEquals(Intent.ACTION_VIEW, bankIntent?.action)
    assertEquals("https://pallisanchaybank.gov.bd", bankIntent?.dataString)
  }

  @Test
  fun `settings font picker modal updates bangla and english font preferences`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = PreferencesRepository(context)
    waitForHomeReady()

    composeTestRule.onNodeWithTag("top_settings_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("settings_list")
      .performScrollToNode(hasTestTag("settings_font_picker_row"))
    composeTestRule.onNodeWithTag("settings_font_picker_row").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("font_bn_hind_siliguri").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("font_en_roboto").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.waitUntil(timeoutMillis = 5000L) {
      runBlocking {
        prefs.selectedBanglaFontFlow.first() == "hind_siliguri" &&
          prefs.selectedEnglishFontFlow.first() == "roboto"
      }
    }
    assertEquals("hind_siliguri", prefs.selectedBanglaFontFlow.first())
    assertEquals("roboto", prefs.selectedEnglishFontFlow.first())
  }

  @Test
  fun `admin web server serves logo pngs cloud portal routes quote-safe html and font keys`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = PreferencesRepository(context)
    val repo = GovDirectoryRepository(context)
    val state = GovBdUiState(
      isLoading = false,
      bdAdminDirectory = repo.loadBdAdminDirectory(),
      citizenServiceCategories = repo.loadCitizenServices()
    )
    val server = AdminWebServer(context, prefs, stateProvider = { state })
    assertTrue(server.start(0))
    val port = server.actualPort
    try {
      // /admin HTML & quote-safe edit handlers
      val adminConn = (URL("http://127.0.0.1:$port/admin").openConnection() as HttpURLConnection)
      assertEquals(200, adminConn.responseCode)
      val adminHtml = adminConn.inputStream.bufferedReader().readText()
      adminConn.disconnect()
      assertTrue(adminHtml.contains("/assets/app-logo.png"))
      assertFalse(adminHtml.contains("editCitizen('+JSON.stringify"))
      assertFalse(adminHtml.contains("editWebsite('+JSON.stringify"))

      // /assets/app-logo.png and /assets/govt-seal.png return valid PNG bytes
      val logoConn = (URL("http://127.0.0.1:$port/assets/app-logo.png").openConnection() as HttpURLConnection)
      assertEquals(200, logoConn.responseCode)
      assertTrue(logoConn.contentType.orEmpty().contains("image/png"))
      val logoBytes = logoConn.inputStream.readBytes()
      logoConn.disconnect()
      assertTrue(logoBytes.size > 100)
      assertEquals(0x89.toByte(), logoBytes[0])

      val sealConn = (URL("http://127.0.0.1:$port/assets/govt-seal.png").openConnection() as HttpURLConnection)
      assertEquals(200, sealConn.responseCode)
      val sealBytes = sealConn.inputStream.readBytes()
      sealConn.disconnect()
      assertTrue(sealBytes.size > 100)

      // /cloud and /api/download-cloud-portal
      val cloudConn = (URL("http://127.0.0.1:$port/cloud").openConnection() as HttpURLConnection)
      assertEquals(200, cloudConn.responseCode)
      val cloudHtml = cloudConn.inputStream.bufferedReader().readText()
      cloudConn.disconnect()
      assertTrue(cloudHtml.contains("Smart Seba BD"))
      assertTrue(cloudHtml.contains("firestore") || cloudHtml.contains("firebase"))

      val dlConn = (URL("http://127.0.0.1:$port/api/download-cloud-portal").openConnection() as HttpURLConnection)
      assertEquals(200, dlConn.responseCode)
      assertTrue(dlConn.getHeaderField("Content-Disposition").orEmpty().contains("attachment"))
      dlConn.disconnect()

      // Login & save banglaFontKey + englishFontKey
      val loginResp = httpPostJson(
        "http://127.0.0.1:$port/api/login",
        JSONObject().put("userId", PreferencesRepository.DEFAULT_ADMIN_USER_ID).put("password", "123456").toString()
      )
      val token = loginResp.getString("token")

      val fontResp = httpPostJson(
        "http://127.0.0.1:$port/api/branding",
        JSONObject()
          .put("banglaFontKey", "baloo_da_2")
          .put("englishFontKey", "poppins")
          .toString(),
        token = token
      )
      assertTrue(fontResp.getBoolean("ok"))
      assertEquals("baloo_da_2", prefs.appBrandingPatchFlow.first().banglaFontKey)
      assertEquals("poppins", prefs.appBrandingPatchFlow.first().englishFontKey)
    } finally {
      server.stop()
    }
  }

  @Test
  fun `forces json preserves exact official urls typed portal links and nested police units`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = GovDirectoryRepository(context)
    val forces = repo.loadForcesAgencies()

    val police = forces.first { it.id == 7 }
    assertEquals("https://www.police.gov.bd/", police.website)
    assertTrue(police.links.any { it.url == "https://www.police.gov.bd/" })
    assertTrue(police.links.any { it.url == "http://police.portal.gov.bd/" })
    assertTrue(police.relatedUnitIds.containsAll(listOf(13, 16, 9, 10, 12, 8, 17)))

    val army = forces.first { it.id == 1 }
    assertEquals("https://www.army.mil.bd", army.website)
    assertTrue(army.links.any { it.url == "https://army.portal.gov.bd" })
    assertTrue(army.links.any { it.url == "https://join.army.mil.bd" })

    val navy = forces.first { it.id == 2 }
    assertEquals("https://www.navy.mil.bd", navy.website)
    assertTrue(navy.links.any { it.url == "https://joinnavysailor.org" })

    val airForce = forces.first { it.id == 3 }
    assertEquals("https://baf.mil.bd/index.php", airForce.website)
    assertTrue(airForce.links.any { it.url == "https://baf.portal.gov.bd/" })
    assertTrue(airForce.links.any { it.url == "https://joinairforce.baf.mil.bd" })

    val bgb = forces.first { it.id == 4 }
    assertEquals("https://bgb.gov.bd", bgb.website)
    assertTrue(bgb.links.any { it.url == "https://joinborderguard.bgb.gov.bd" })

    val coastGuard = forces.first { it.id == 5 }
    assertEquals("https://coastguard.gov.bd/", coastGuard.website)
    assertTrue(coastGuard.links.any { it.url == "https://jobs.coastguard.gov.bd" })

    val ansar = forces.first { it.id == 6 }
    assertEquals("https://ansarvdp.gov.bd/", ansar.website)
    assertTrue(ansar.links.any { it.url == "https://recruitment.bdansarerp.gov.bd/application-circulars" })

    assertEquals("https://www.cid.gov.bd/", forces.first { it.id == 9 }.website)
    assertEquals("https://pbi.gov.bd/", forces.first { it.id == 10 }.website)
    val cttc = forces.first { it.id == 12 }
    assertEquals("https://dmp.gov.bd", cttc.website)
    assertTrue(cttc.summaryBn.contains("ডিএমপি") || cttc.summaryEn.contains("DMP"))
    assertEquals("https://www.highwaypolice.gov.bd", forces.first { it.id == 13 }.website)
    assertEquals("https://touristpolice.gov.bd", forces.first { it.id == 16 }.website)
  }

  @Test
  fun `home prioritized sections open police organization detail page with typed links and nested units and bangla prefix search matches passport`() {
    waitForHomeReady()

    // Home priority sections & quick access strip
    composeTestRule.onNodeWithTag("home_quick_access_strip").assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("home_force_row_7"))
    composeTestRule.onNodeWithTag("home_force_row_7").assertIsDisplayed()

    // Tap Bangladesh Police to open Organization Detail Page
    composeTestRule.onNodeWithTag("home_force_row_7").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("category_detail_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("org_detail_hero_card_7").assertIsDisplayed()
    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("org_link_card_0"))
    composeTestRule.onNodeWithTag("org_link_card_0").assertIsDisplayed()
    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("org_link_card_1"))
    composeTestRule.onNodeWithTag("org_link_card_1").assertIsDisplayed()
    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("detail_unit_card_13"))
    composeTestRule.onNodeWithTag("detail_unit_card_13").assertIsDisplayed()
    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("detail_unit_card_12"))
    composeTestRule.onNodeWithTag("detail_unit_card_12").assertIsDisplayed()

    // Back returns to Home
    composeTestRule.onNodeWithTag("category_detail_list").performScrollToIndex(0)
    composeTestRule.onNodeWithTag("category_detail_back_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_list").performScrollToIndex(0)

    // Bangla prefix search ("পাস") discovers e-Passport
    composeTestRule.onNodeWithTag("home_search_input").performTextInput("পাস")
    composeTestRule.waitUntil(timeoutMillis = 5000L) {
      composeTestRule.onAllNodesWithTag("search_suggestions_panel").fetchSemanticsNodes().isNotEmpty() ||
        composeTestRule.onAllNodesWithTag("portal_card_epassport").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("portal_card_epassport"))
    composeTestRule.onNodeWithTag("portal_card_epassport").assertIsDisplayed()
  }

  @Test
  fun `hero banner displays brand heading embedded search bar quick pills bangladesh visual and 8 quick access grid cards`() {
    waitForHomeReady()

    composeTestRule.onNodeWithTag("home_featured_banner").assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithTag("banner_explore_all_btn").fetchSemanticsNodes().isEmpty())
    composeTestRule.onNodeWithText("প্রয়োজনীয় সরকারি সেবা,\nএখন হাতের মুঠোয়").assertIsDisplayed()
    composeTestRule.onNodeWithText("সরকারি ওয়েবসাইট, নাগরিক সেবা,", substring = true).assertIsDisplayed()
    composeTestRule.onNodeWithText("আপনি কোন সরকারি সেবা খুঁজছেন?", substring = true).assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_search_input").assertIsDisplayed()
    composeTestRule.onNodeWithTag("hero_search_submit_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_quick_access_strip").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quick_access_popular").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quick_access_citizen").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("quick_access_forces").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("quick_access_banks").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("hero_bangladesh_visual").performScrollTo().assertIsDisplayed()

    // Quick category pill opens Forces category detail, Back returns cleanly
    composeTestRule.onNodeWithTag("quick_access_forces").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("category_detail_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("category_detail_back_btn").performClick()
    composeTestRule.waitForIdle()

    // Scroll to Quick Access 8-card grid and verify all 8 shortcuts
    composeTestRule.onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("home_quick_access_grid"))
    composeTestRule.onNodeWithTag("home_quick_access_grid").assertIsDisplayed()
    composeTestRule.onNodeWithText("দ্রুত প্রবেশ করুন").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quick_grid_nid").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quick_grid_passport").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quick_grid_pcc").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quick_grid_land").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quick_grid_jobs").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quick_grid_health").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quick_grid_education").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quick_grid_more").assertIsDisplayed()

    // Tap "আরও দেখুন" opens all main categories
    composeTestRule.onNodeWithTag("quick_grid_more").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("category_detail_screen").assertIsDisplayed()
    composeTestRule.onNodeWithText("সকল মূল ক্যাটাগরি").assertIsDisplayed()
    composeTestRule.onNodeWithTag("category_detail_back_btn").performClick()
    composeTestRule.waitForIdle()

    // Hero search button triggers search cleanly
    composeTestRule.onNodeWithTag("home_list").performScrollToIndex(0)
    composeTestRule.onNodeWithTag("home_search_input").performTextInput("passport")
    composeTestRule.onNodeWithTag("hero_search_submit_btn").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5000L) {
      composeTestRule.onAllNodesWithTag("search_suggestions_panel").fetchSemanticsNodes().isNotEmpty() ||
        composeTestRule.onAllNodesWithTag("portal_card_epassport").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("portal_card_epassport"))
    composeTestRule.onNodeWithTag("portal_card_epassport").assertIsDisplayed()
  }

  @Test
  fun `core services education boards and ministries resolve official logos or clean govt seal fallback`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = GovDirectoryRepository(context)
    val citizenCategories = repo.loadCitizenServices()
    val homeCatalog = repo.loadHomeDirectoryCatalog()

    // Core Services: EC (NID), DIP (Passport), BDRIS, DGHS, Land (BD Govt Seal fallback)
    assertTrue(resolveOfficialLogoUrl(id = "nid", url = "https://services.nidw.gov.bd/")?.contains("Election_Commission_Logo.svg") == true)
    assertTrue(resolveOfficialLogoUrl(id = "passport", url = "https://www.epassport.gov.bd/")?.contains("Department_of_Immigration_%26_Passports_Seal.svg") == true)
    assertTrue(resolveOfficialLogoUrl(id = "bdris", url = "https://bdris.gov.bd/")?.contains("Registrar_General") == true)
    assertTrue(resolveOfficialLogoUrl(id = "health", url = "https://dghs.gov.bd/")?.contains("DGHS") == true)
    assertNull(resolveOfficialLogoUrl(id = "land", url = "https://land.gov.bd/"))

    // Citizen Services JSON carries verified non-generic logo URLs
    val allCitizenItems = citizenCategories.flatMap { it.services }
    val bdrisSvc = allCitizenItems.first { it.url.contains("bdris.gov.bd") }
    assertTrue(resolveOfficialLogoUrl(bdrisSvc.id, bdrisSvc.url, bdrisSvc.logoUrl)?.contains("Registrar_General") == true)

    // Education Directorates & Boards: DPE, DSHE, BTEB, 9 General Boards, BMEB -> Govt Seal (null)
    assertTrue(resolveOfficialLogoUrl(url = "https://www.dpe.gov.bd/")?.contains("Directorate_of_Primary_Education_logo.svg") == true)
    assertTrue(resolveOfficialLogoUrl(url = "https://dshe.gov.bd/")?.contains("Directorate_of_Secondary_and_Higher_Education.svg") == true)
    assertTrue(resolveOfficialLogoUrl(id = "eb_technical", url = "https://bteb.gov.bd/")?.contains("Bangladesh_Technical_Education_Board_Emblem.svg") == true)
    assertNull(resolveOfficialLogoUrl(id = "eb_madrasah", url = "https://bmeb.gov.bd/"))

    val educationBoards = homeCatalog.orgCategories.first { it.id == "org_education_board" }.items
    val nineGeneralBoardIds = listOf(
      "eb_dhaka", "eb_rajshahi", "eb_cumilla", "eb_jashore",
      "eb_chattogram", "eb_barishal", "eb_sylhet", "eb_dinajpur", "eb_mymensingh"
    )
    nineGeneralBoardIds.forEach { boardId ->
      val item = educationBoards.first { it.id == boardId }
      val resolved = resolveOfficialLogoUrl(item.id, item.url, item.logoUrl)
      assertNotNull("Expected official logo for $boardId", resolved)
      assertFalse("Generic favicon must not be used for $boardId", isGenericFaviconUrl(resolved!!))
      assertFalse("Broken thumb.wikimedia host must be normalized for $boardId", resolved.contains("thumb.wikimedia.org"))
    }
    val dhakaResolved = normalizeOfficialLogoUrl("https://thumb.wikimedia.org/wikipedia/commons/thumb/5/58/Education_Board_Dhaka.jpg/330px-Education_Board_Dhaka.jpg")
    assertTrue(dhakaResolved.startsWith("https://upload.wikimedia.org/"))
    assertTrue(isGenericFaviconUrl("https://www.google.com/s2/favicons?domain=example.gov.bd&sz=128"))
  }

  @Test
  fun `categorized bangladesh banks include all sectors official logos swift codes hotlines and warning banner`() {
    runBlocking {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val repo = GovDirectoryRepository(context)
      val banks = repo.loadHomeDirectoryCatalog().govtBanks

      assertEquals(1, banks.count { it.bankCategory == "central" })
      assertEquals(7, banks.count { it.bankCategory == "state_commercial" })
      assertEquals(7, banks.count { it.bankCategory == "state_specialized" })
      assertEquals(33, banks.count { it.bankCategory == "private_conventional" })
      assertEquals(10, banks.count { it.bankCategory == "private_islamic" })
      assertEquals(2, banks.count { it.bankCategory == "financial_insurance" })

      // Verify corrected SWIFT & hotline values and non-scheduled markers
      val bb = banks.first { it.id == "bank_bb" }
      assertEquals("BBHOBDDH", bb.swiftCode)
      assertEquals("16236", bb.hotline)

      val premier = banks.first { it.id == "bank_premier" }
      assertEquals("PRMRBDDH", premier.swiftCode)
      assertEquals("16411", premier.hotline)

      val pubali = banks.first { it.id == "bank_pubali" }
      assertEquals("PUBABDDH", pubali.swiftCode)
      assertEquals("16253", pubali.hotline)

      val midland = banks.first { it.id == "bank_midland" }
      assertEquals("MDBLBDDH", midland.swiftCode)
      assertEquals("16596", midland.hotline)

      val padma = banks.first { it.id == "bank_padma" }
      assertEquals("FRMSBDDH", padma.swiftCode)

      val bengal = banks.first { it.id == "bank_bengal" }
      assertEquals("BCOLBDDH", bengal.swiftCode)
      assertEquals("Bengal iNSPIRE", bengal.appName)

      val citizens = banks.first { it.id == "bank_citizens" }
      assertEquals("CIZSBDDH", citizens.swiftCode)
      assertEquals("16757", citizens.hotline)

      val sammilito = banks.first { it.id == "bank_sammilito" }
      assertEquals("SMILBDDH", sammilito.swiftCode)
      assertEquals("16246", sammilito.hotline)

      val grameen = banks.first { it.id == "bank_grameen" }
      assertTrue(grameen.isNonScheduled)

      // Verify all private banks resolve non-generic official logo URLs
      banks.filter { it.bankCategory in setOf("private_conventional", "private_islamic") }.forEach { bank ->
        val logo = resolveOfficialLogoUrl(bank.id, bank.url, bank.logoUrl)
        assertNotNull("Expected official logo for ${bank.id}", logo)
        assertFalse("Generic favicon forbidden for ${bank.id}", isGenericFaviconUrl(logo!!))
        assertFalse("Broken thumb host forbidden for ${bank.id}", logo.contains("thumb.wikimedia.org"))
      }

      // UI verification: warning banner + category filter chips + SWIFT/App display
      waitForHomeReady()
      composeTestRule.onNodeWithTag("home_list")
        .performScrollToNode(hasTestTag("home_banks_view_all_btn"))
      composeTestRule.onNodeWithTag("home_banks_view_all_btn").performClick()
      composeTestRule.waitForIdle()

      composeTestRule.onNodeWithTag("bank_swift_warning_banner").assertIsDisplayed()
      composeTestRule.onNodeWithTag("bank_filter_private_islamic").performScrollTo().performClick()
      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithTag("category_detail_list")
        .performScrollToNode(hasTestTag("org_card_bank_ibbl"))
      composeTestRule.onNodeWithTag("org_card_bank_ibbl").assertIsDisplayed()
      composeTestRule.onNodeWithTag("bank_swift_bank_ibbl").performScrollTo().assertIsDisplayed()
      composeTestRule.onNodeWithTag("bank_hotline_bank_ibbl").performScrollTo().assertIsDisplayed()
      composeTestRule.onNodeWithTag("bank_app_bank_ibbl", useUnmergedTree = true)
        .performScrollTo()
        .assertIsDisplayed()
    }
  }

  @Test
  fun `brac bank sammilito bank and medical institutions resolve accurate non-broken official logos`(): Unit = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = GovDirectoryRepository(context)
    val hospitals = repo.loadMedicalHospitals()

    val bracLogo = resolveOfficialLogoUrl(id = "bank_brac", url = "https://www.bracbank.com")
    assertNotNull(bracLogo)
    assertTrue(bracLogo!!.contains("en.wikipedia.org/wiki/Special:FilePath/BRAC_Bank"))
    assertFalse(bracLogo.contains("commons.wikimedia.org/wiki/Special:FilePath/BRAC_Bank_Logo.svg"))

    val noakhaliMcLogo = resolveOfficialLogoUrl(id = "hosp_mc_noakhali", url = "https://nmc.gov.bd")
    assertNull("Noakhali MC shares nmc.gov.bd but should not inherit Netrokona monogram", noakhaliMcLogo)
    val netrokonaMcLogo = resolveOfficialLogoUrl(id = "hosp_mc_netrokona", url = "https://nmc.gov.bd")
    assertNotNull(netrokonaMcLogo)
    assertTrue(netrokonaMcLogo!!.contains("bn.wikipedia.org"))

    val tajuddinLogo = resolveOfficialLogoUrl(id = "hosp_mc_tajuddin", url = "https://stamc.edu.bd")
    assertNotNull(tajuddinLogo)
    assertTrue(tajuddinLogo!!.contains("bn.wikipedia.org"))

    val dmch = hospitals.first { it.id == "hosp_mc_dmc" }
    assertTrue(resolveOfficialLogoUrl(dmch.id, dmch.websiteUrl, dmch.logoUrl)?.contains("Dhaka_Medical") == true)
    val nins = hospitals.first { it.id == "hosp_spec_nins" }
    assertTrue(resolveOfficialLogoUrl(nins.id, nins.websiteUrl, nins.logoUrl)?.contains("bn.wikipedia.org") == true)
  }

  @Test
  fun `medical hospitals json loads 71 verified hospitals across 4 categories 8 divisions and opens in-app webview`(): Unit = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = GovDirectoryRepository(context)
    val hospitals = repo.loadMedicalHospitals()

    assertEquals(71, hospitals.size)
    assertEquals(5, hospitals.count { it.category == "medical_university" })
    assertEquals(12, hospitals.count { it.category == "specialized_hospital" })
    assertEquals(38, hospitals.count { it.category == "medical_college" })
    assertEquals(16, hospitals.count { it.category == "general_hospital" })

    val mcDivisions = hospitals.filter { it.category == "medical_college" }.map { it.division }.toSet()
    assertEquals(
      setOf("dhaka", "chattogram", "rajshahi", "khulna", "barishal", "sylhet", "rangpur", "mymensingh"),
      mcDivisions
    )
    assertFalse("Broken hospitaldghs host must never be present", hospitals.any { it.websiteUrl.contains("hospitaldghs.gov.bd") })
    assertTrue(hospitals.all { it.websiteUrl.startsWith("https://") && it.nameBn.isNotBlank() && it.nameEn.isNotBlank() })
    assertTrue(hospitals.any { it.linkType == "official" } && hospitals.any { it.linkType == "govt_portal" })

    assertTrue(GovDirectoryRepository.matchesHospitalSearch(hospitals.first { it.id == "hosp_mc_dmc" }, "ঢাকা মেডিকেল"))
    assertTrue(GovDirectoryRepository.matchesHospitalSearch(hospitals.first { it.id == "hosp_bmu" }, "pg hospital"))
    assertTrue(GovDirectoryRepository.matchesHospitalSearch(hospitals.first { it.id == "hosp_spec_nitor" }, "পঙ্গু"))

    // UI flow: Other Hub -> Government Hospitals -> filter Medical College + Sylhet -> In-App WebView
    waitForHomeReady()
    composeTestRule.onNodeWithTag("bottom_tab_other").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("other_hub_list")
      .performScrollToNode(hasTestTag("hub_medical_hospitals"))
    composeTestRule.onNodeWithTag("hub_medical_hospitals").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("hosp_overview_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("hosp_category_filters"))
    composeTestRule.onNodeWithTag("hosp_cat_medical_college").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("hosp_division_filters"))
    composeTestRule.onNodeWithTag("hosp_div_sylhet").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("hosp_open_hosp_mc_somc"))
    composeTestRule.onNodeWithTag("hosp_open_hosp_mc_somc").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("webview_close_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("webview_close_btn").performClick()
    composeTestRule.waitForIdle()

    // Verify govt_portal item renders unified "পোর্টাল ভিজিট করুন" and opens In-App WebView cleanly
    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("hosp_category_filters"))
    composeTestRule.onNodeWithTag("hosp_cat_specialized_hospital").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("hosp_open_hosp_spec_nicvd"))
    composeTestRule.onNodeWithTag("hosp_open_hosp_spec_nicvd").assertIsDisplayed()
    composeTestRule.onAllNodesWithText("পোর্টাল ভিজিট করুন", useUnmergedTree = true).onFirst().assertIsDisplayed()
    composeTestRule.onNodeWithTag("hosp_open_hosp_spec_nicvd").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("webview_close_btn").assertIsDisplayed()
  }

  @Test
  fun `newly bundled user logos specialized police and verified portals resolve cleanly`() {
    val bundledDomains = listOf(
      "https://bpdb.gov.bd",
      "https://bwdb.gov.bd",
      "https://reb.gov.bd",
      "https://lrb.gov.bd",
      "https://teaboard.gov.bd",
      "https://scouts.gov.bd",
      "https://bmeb.gov.bd",
      "https://land.gov.bd",
      "https://dss.bhata.gov.bd",
      "https://iphq.police.gov.bd",
      "https://boesl.gov.bd",
      "https://fireservice.gov.bd",
      "https://acc.org.bd",
      "https://dncrp.gov.bd",
      "https://dgfp.gov.bd",
      "https://grs.gov.bd",
      "https://www.amiprobashi.com",
      "https://alljobs.teletalk.com.bd"
    )
    bundledDomains.forEach { domain ->
      assertNotNull("Expected bundled drawable for $domain", resolveBundledLogoRes(url = domain))
    }

    val indPoliceUrl = resolveOfficialLogoUrl(url = "https://iphq.police.gov.bd")
    assertNotNull(indPoliceUrl)
    assertTrue(indPoliceUrl!!.contains("Industrial_Police"))
    assertFalse(indPoliceUrl.contains("Bangladesh_Police_Insignia_Patch"))

    val highwayPoliceUrl = resolveOfficialLogoUrl(url = "https://highwaypolice.gov.bd")
    assertNotNull(highwayPoliceUrl)
    assertTrue(highwayPoliceUrl!!.contains("Highway_Police"))

    val touristPoliceUrl = resolveOfficialLogoUrl(url = "https://touristpolice.gov.bd")
    assertNotNull(touristPoliceUrl)
    assertTrue(touristPoliceUrl!!.contains("Tourist_Police"))

    val regularPoliceUrl = resolveOfficialLogoUrl(url = "https://pcc.police.gov.bd")
    assertNotNull(regularPoliceUrl)
    assertTrue(regularPoliceUrl!!.contains("Bangladesh_Police_Insignia_Patch"))

    val verifiedPortals = listOf(
      "https://www.mygov.bd",
      "https://wewb.gov.bd",
      "https://bpsc.gov.bd",
      "https://bidaquickserv.org",
      "https://ntrca.gov.bd",
      "https://pmeat.gov.bd",
      "https://biwtc.gov.bd"
    )
    verifiedPortals.forEach { domain ->
      val resolved = resolveOfficialLogoUrl(url = domain)
      assertNotNull("Expected official logo URL for $domain", resolved)
      assertFalse("Must not fall back to generic favicon for $domain", isGenericFaviconUrl(resolved!!))
    }
  }

  @Test
  fun `helplines include 23 hotlines ordered urgently with hotline details logos and unified card CTAs`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = GovDirectoryRepository(context)
    val helplines = repo.getHelplines()

    assertEquals(23, helplines.size)
    // Verify urgent emergency lines precede 333 and department helplines
    val numbers = helplines.map { it.number }
    val idx999 = numbers.indexOf("999")
    val idx102 = numbers.indexOf("102")
    val idx16263 = numbers.indexOf("16263")
    val idx109 = numbers.indexOf("109")
    val idx1098 = numbers.indexOf("1098")
    val idx1090 = numbers.indexOf("1090")
    val idx16111 = numbers.indexOf("16111")
    val idxDnc = numbers.indexOf("+8801908888888")
    val idx333 = numbers.indexOf("333")
    val idx16357 = numbers.indexOf("16357")

    assertEquals(0, idx999)
    assertTrue(idx102 in 1 until idx333)
    assertTrue(idx16263 in 1 until idx333)
    assertTrue(idx109 in 1 until idx333)
    assertTrue(idx1098 in 1 until idx333)
    assertTrue(idx1090 in 1 until idx333)
    assertTrue(idx16111 in 1 until idx333)
    assertTrue(idxDnc in 1 until idx333)
    assertTrue(idx333 < idx16357)

    // Verify all helplines carry rich detailsBn and websiteUrl
    assertTrue(helplines.all { it.detailsBn.isNotBlank() && it.websiteUrl.startsWith("https://") })

    // Verify search matching across Bangla digits, names & departments
    assertTrue(helplines.any { GovDirectoryRepository.matchesHelplineSearch(it, "১০২") && it.number == "102" })
    assertTrue(helplines.any { GovDirectoryRepository.matchesHelplineSearch(it, "ফায়ার সার্ভিস") && it.number == "102" })
    assertTrue(helplines.any { GovDirectoryRepository.matchesHelplineSearch(it, "১৬২৬৩") && it.number == "16263" })
    assertTrue(helplines.any { GovDirectoryRepository.matchesHelplineSearch(it, "১৬১৩১") && it.number == "16131" })
    assertTrue(helplines.any { GovDirectoryRepository.matchesHelplineSearch(it, "সুপ্রীম কোর্ট") && it.number == "103" })
    assertTrue(helplines.any { GovDirectoryRepository.matchesHelplineSearch(it, "কোস্ট গার্ড") && it.number == "16111" })

    // Verify helpline logos (bundled + official online)
    assertNotNull(resolveBundledLogoRes(id = "helpline_333", url = "https://333.gov.bd/"))
    assertNotNull(resolveBundledLogoRes(id = "helpline_102", url = "https://fireservice.gov.bd"))
    assertNotNull(resolveBundledLogoRes(id = "helpline_1098", url = "https://msw.gov.bd"))
    assertNotNull(resolveOfficialLogoUrl(id = "helpline_999", url = "https://999.gov.bd"))
    assertNotNull(resolveOfficialLogoUrl(id = "helpline_16263", url = "https://16263.dghs.gov.bd"))
    assertNotNull(resolveOfficialLogoUrl(id = "helpline_16575", url = "https://eprocure.gov.bd"))

    // UI Verification: Helplines Tab displays 999 -> urgent 102 with "হটলাইন বিস্তারিত" and "পোর্টাল ভিজিট করুন"
    waitForHomeReady()
    composeTestRule.onNodeWithTag("bottom_tab_helplines").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("helpline_card_999").assertIsDisplayed()
    composeTestRule.onNodeWithTag("helpline_details_999", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
    composeTestRule.onAllNodesWithText("হটলাইন বিস্তারিত", useUnmergedTree = true).onFirst().assertIsDisplayed()
    composeTestRule.onNodeWithTag("helpline_portal_999", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
    composeTestRule.onAllNodesWithText("পোর্টাল ভিজিট করুন", useUnmergedTree = true).onFirst().assertIsDisplayed()

    composeTestRule.onNodeWithTag("helplines_lazy_list")
      .performScrollToNode(hasTestTag("helpline_card_102"))
    composeTestRule.onNodeWithTag("helpline_card_102").assertIsDisplayed()
    composeTestRule.onNodeWithTag("helpline_details_102", useUnmergedTree = true).performScrollTo().assertIsDisplayed()

    // Verify Citizen Services unified CTA text "সেবায় যান"
    composeTestRule.onNodeWithTag("bottom_tab_citizen_services").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("citizen_services_list")
      .performScrollToNode(hasTestTag("citizen_service_card_citsvc_identity_registration_0"))
    composeTestRule.onAllNodesWithText("সেবায় যান", useUnmergedTree = true).onFirst().performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `thana directory reference logos other hub without admin portal and warning email verify`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = GovDirectoryRepository(context)
    val thanaDir = runBlocking { repo.loadThanaDirectory() }

    assertEquals(8, thanaDir.totalDivisions)
    assertEquals(64, thanaDir.totalDistricts)
    assertEquals(8, thanaDir.totalMetropolitanUnits)
    assertEquals(636, thanaDir.totalThanas)
    assertEquals("iamjubayer@gmail.com", thanaDir.reportEmail)

    // Verify all 8 Metropolitan Police units have verified official websites and individual emblems
    val metroUrls = thanaDir.metropolitanUnits.associate { it.code to it.website }
    assertEquals("https://dmp.gov.bd", metroUrls["DMP"])
    assertEquals("https://www.cmp.gov.bd", metroUrls["CMP"])
    assertEquals("https://gmp.gov.bd", metroUrls["GMP"])
    assertEquals("https://rmp.gov.bd", metroUrls["RMP"])
    assertEquals("https://kmp.police.gov.bd", metroUrls["KMP"])
    assertEquals("https://bmp.police.gov.bd", metroUrls["BMP"])
    assertEquals("https://smp.police.gov.bd", metroUrls["SMP"])
    assertEquals("https://rpmp.gov.bd", metroUrls["RpMP"])

    thanaDir.metropolitanUnits.forEach { unit ->
      assertNotNull("Expected bundled emblem for ${unit.code}", resolveBundledLogoRes(id = unit.id, url = unit.website))
      assertTrue(unit.thanas.all { it.website == null })
    }

    // Verify district & upazila thanas use Bangladesh Police logo and have no standalone station URLs
    val allDistricts = thanaDir.divisions.flatMap { it.districts }
    assertTrue(allDistricts.flatMap { it.upazilaThanas }.all { it.website == null })
    assertNotNull(resolveBundledLogoRes(id = "thana_dist_dhaka_0"))
    assertNull(allDistricts.first { it.districtEn == "Joypurhat" }.districtPoliceWebsite)
    assertNull(allDistricts.first { it.districtEn == "Barguna" }.districtPoliceWebsite)
    assertNull(allDistricts.first { it.districtEn == "Pabna" }.districtPoliceWebsite)

    // Verify user-provided reference logos (MoHFW & Bangladesh Railway)
    assertNotNull(resolveBundledLogoRes(url = "https://mohfw.gov.bd"))
    assertNotNull(resolveBundledLogoRes(url = "https://railway.gov.bd"))
    assertNotNull(resolveBundledLogoRes(id = "pop_rail", url = "https://eticket.railway.gov.bd"))

    // UI Verification: OtherHubScreen hides Admin Portal card and opens Thana Directory cleanly
    waitForHomeReady()
    composeTestRule.onNodeWithTag("bottom_tab_other").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onAllNodesWithTag("other_admin_ip_shortcut", useUnmergedTree = true).assertCountEquals(0)
    composeTestRule.onNodeWithTag("other_hub_list")
      .performScrollToNode(hasTestTag("hub_thana_directory"))
    composeTestRule.onNodeWithTag("hub_thana_directory").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("thana_missing_warning_card"))
    composeTestRule.onNodeWithTag("thana_missing_warning_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("thana_report_email_btn", useUnmergedTree = true).performScrollTo().assertIsDisplayed()

    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("thana_metro_card_dmp"))
    composeTestRule.onNodeWithTag("thana_metro_card_dmp").assertIsDisplayed()
    composeTestRule.onNodeWithTag("thana_metro_open_dmp", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `post office directory preserves all 1348 records by division district upazila with official logo and search`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = GovDirectoryRepository(context)
    val postDir = runBlocking { repo.loadPostOfficeDirectory() }

    assertEquals(8, postDir.totalDivisions)
    assertEquals(64, postDir.totalDistricts)
    assertEquals(489, postDir.totalUpazilas)
    assertEquals(1348, postDir.totalPostOffices)
    assertEquals(1348, postDir.recordCount)
    assertEquals(4, postDir.sourceUrls.size)
    assertTrue(postDir.coverageDisclaimerBn.isNotBlank())
    assertTrue(postDir.districtDisclaimerBn.isNotBlank())
    assertTrue(postDir.verificationDisclaimerBn.isNotBlank())

    val allItems = postDir.divisions
      .flatMap { it.districts }
      .flatMap { it.upazilas }
      .flatMap { it.postOffices }
    assertEquals(1348, allItems.size)
    assertEquals(21, allItems.count { it.hasCustomVerificationNote })
    assertTrue(allItems.any { it.postCode == "1000" && it.postOfficeEn.contains("Dhaka GPO", ignoreCase = true) })
    assertTrue(allItems.any { it.postCode == "1236" && it.hasCustomVerificationNote })

    assertEquals(
      R.drawable.logo_org_bangladesh_post,
      resolveBundledLogoRes(id = "bangladesh_post", url = "https://bdpost.gov.bd")
    )
    assertEquals(
      R.drawable.logo_org_bangladesh_post,
      resolveBundledLogoRes(id = allItems.first().id, url = "")
    )

    // UI Verification: OtherHubScreen -> Post Office Directory -> Disclaimer + Division Filter + Search
    waitForHomeReady()
    composeTestRule.onNodeWithTag("bottom_tab_other").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("other_hub_list")
      .performScrollToNode(hasTestTag("hub_post_office_directory"))
    composeTestRule.onNodeWithTag("hub_post_office_directory").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("post_hero_banner").assertIsDisplayed()
    composeTestRule.onNodeWithTag("post_official_portal_btn", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("post_disclaimer_card"))
    composeTestRule.onNodeWithTag("post_disclaimer_toggle_btn").performClick()
    composeTestRule.mainClock.advanceTimeBy(400L)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText(postDir.districtDisclaimerBn).performScrollTo().assertIsDisplayed()

    composeTestRule.onNodeWithTag("category_detail_list").performScrollToIndex(0)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("category_detail_search").performTextInput("1000")
    composeTestRule.waitForIdle()
    val gpoItem = allItems.first { it.postCode == "1000" }
    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("post_item_${gpoItem.id}"))
    composeTestRule.onNodeWithTag("post_item_${gpoItem.id}").assertIsDisplayed()
    composeTestRule.onNodeWithTag("post_copy_${gpoItem.id}", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `other hub and category tiles display custom category images without altering item logos`() {
    // Verify individual entity logos stay distinct and are NOT replaced by category icons
    assertTrue(
      R.drawable.cat_icon_banks != resolveBundledLogoRes(id = "bank_brac", url = "https://www.bracbank.com")
    )
    assertTrue(
      R.drawable.cat_icon_education_board != resolveBundledLogoRes(id = "eb_dhaka", url = "https://dhakaeducationboard.gov.bd")
    )
    assertTrue(
      R.drawable.cat_icon_hospital != resolveBundledLogoRes(id = "dghs", url = "https://dghs.gov.bd")
    )

    waitForHomeReady()
    composeTestRule.onNodeWithTag("bottom_tab_other").performClick()
    composeTestRule.waitForIdle()

    val expectedCategoryImageTiles = listOf(
      "hub_offices_ministries",
      "hub_medical_hospitals",
      "hub_govt_banks",
      "hub_edu_boards",
      "hub_thana_directory",
      "hub_post_office_directory",
      "hub_ministries_tree"
    )
    expectedCategoryImageTiles.forEach { tileTag ->
      composeTestRule.onNodeWithTag("other_hub_list")
        .performScrollToNode(hasTestTag(tileTag))
      composeTestRule.onNodeWithTag("${tileTag}_img", useUnmergedTree = true).assertIsDisplayed()
    }

    // Vector-only tiles remain icon-based
    composeTestRule.onAllNodesWithTag("hub_helplines_img", useUnmergedTree = true).assertCountEquals(0)
    composeTestRule.onAllNodesWithTag("hub_forces_img", useUnmergedTree = true).assertCountEquals(0)

    // Verify AllOrgCategories also applies category images for Education Boards and Banks
    composeTestRule.onNodeWithTag("other_hub_list")
      .performScrollToNode(hasTestTag("hub_all_categories"))
    composeTestRule.onNodeWithTag("hub_all_categories").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("detail_cat_tile_org_education_board"))
    composeTestRule.onNodeWithTag("detail_cat_tile_org_education_board_img", useUnmergedTree = true).assertIsDisplayed()

    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("detail_cat_tile_org_banks_finance"))
    composeTestRule.onNodeWithTag("detail_cat_tile_org_banks_finance_img", useUnmergedTree = true).assertIsDisplayed()
  }

  @Test
  fun `other hub public universities displays all 61 universities grouped by 6 json categories`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = GovDirectoryRepository(context)
    val univDir = runBlocking { repo.loadPublicUniversityDirectory() }

    assertEquals(61, univDir.totalCount)
    assertEquals(6, univDir.categories.size)
    assertEquals(
      listOf(
        "general_university" to 22,
        "science_and_technology" to 16,
        "engineering_and_technology" to 5,
        "agricultural_and_veterinary" to 8,
        "medical_university" to 5,
        "specialized_university" to 5
      ),
      univDir.categories.map { it.categoryId to it.items.size }
    )
    val allUnivs = univDir.categories.flatMap { it.items }
    assertEquals(61, allUnivs.size)
    assertTrue(allUnivs.any { it.shortName == "DU" && it.website == "https://www.du.ac.bd" })
    assertTrue(allUnivs.any { it.shortName == "BUET" && it.website == "https://www.buet.ac.bd" })
    assertTrue(allUnivs.any { it.shortName == "MIST" && it.categoryId == "specialized_university" })

    // UI Verification: Bottom Tab "অন্যান্য" -> "পাবলিক বিশ্ববিদ্যালয়" -> 6 Categories -> Filter & Search -> Portal Launch
    waitForHomeReady()
    composeTestRule.onNodeWithTag("bottom_tab_other").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("other_hub_list")
      .performScrollToNode(hasTestTag("hub_public_universities"))
    composeTestRule.onNodeWithTag("hub_public_universities").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("pub_univ_overview_banner").assertIsDisplayed()
    univDir.categories.forEach { cat ->
      composeTestRule.onNodeWithTag("category_detail_list")
        .performScrollToNode(hasTestTag("pub_univ_section_${cat.categoryId}"))
      composeTestRule.onNodeWithTag("pub_univ_section_${cat.categoryId}").assertIsDisplayed()
    }

    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("pub_univ_category_filter_row"))
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("pub_univ_filter_engineering_and_technology").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("pub_univ_card_pub_univ_39"))
    composeTestRule.onNodeWithTag("pub_univ_card_pub_univ_39").assertIsDisplayed()

    composeTestRule.onNodeWithTag("category_detail_list").performScrollToIndex(0)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("category_detail_search").performTextInput("BUET")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("pub_univ_card_pub_univ_39"))
    composeTestRule.onNodeWithTag("pub_univ_open_pub_univ_39", useUnmergedTree = true).performScrollTo().performClick()
    composeTestRule.waitForIdle()

    val app = ApplicationProvider.getApplicationContext<Application>()
    val univIntent = Shadows.shadowOf(app).nextStartedActivity
    assertEquals(Intent.ACTION_VIEW, univIntent?.action)
    assertEquals("https://www.buet.ac.bd", univIntent?.dataString)
  }

  @Test
  fun `other hub private and international universities displays 119 universities with logos across 2 json categories`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = GovDirectoryRepository(context)
    val dir = runBlocking { repo.loadPrivateInternationalUniversityDirectory() }

    assertEquals(119, dir.totalCount)
    assertEquals(2, dir.categories.size)
    assertEquals(
      listOf(
        "private_universities" to 116,
        "international_universities" to 3
      ),
      dir.categories.map { it.categoryId to it.items.size }
    )
    val allUnivs = dir.categories.flatMap { it.items }
    assertEquals(119, allUnivs.size)
    assertTrue(allUnivs.all { it.logoUrl.startsWith("https://") })
    assertTrue(allUnivs.none { it.logoUrl.contains("partner/logokkbau", ignoreCase = true) })
    assertTrue(allUnivs.any { it.nameEn == "North South University" && it.website == "https://www.northsouth.edu/" })
    assertTrue(allUnivs.any { it.nameEn == "Asian University for Women" && it.categoryId == "international_universities" })

    // UI Verification: Bottom Tab "অন্যান্য" -> "প্রাইভেট ও আন্তর্জাতিক বিশ্ববিদ্যালয়" -> 2 Categories -> Filter & Search -> Portal Launch
    waitForHomeReady()
    composeTestRule.onNodeWithTag("bottom_tab_other").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("other_hub_list")
      .performScrollToNode(hasTestTag("hub_private_international_universities"))
    composeTestRule.onNodeWithTag("hub_private_international_universities").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("priv_intl_univ_overview_banner").assertIsDisplayed()
    dir.categories.forEach { cat ->
      composeTestRule.onNodeWithTag("category_detail_list")
        .performScrollToNode(hasTestTag("priv_intl_univ_section_${cat.categoryId}"))
      composeTestRule.onNodeWithTag("priv_intl_univ_section_${cat.categoryId}").assertIsDisplayed()
    }

    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("priv_intl_univ_category_filter_row"))
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("priv_intl_univ_filter_international_universities")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("priv_intl_univ_card_intl_univ_2"))
    composeTestRule.onNodeWithTag("priv_intl_univ_card_intl_univ_2").assertIsDisplayed()

    composeTestRule.onNodeWithTag("category_detail_list").performScrollToIndex(0)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("category_detail_search").performTextInput("Asian University for Women")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("category_detail_list")
      .performScrollToNode(hasTestTag("priv_intl_univ_card_intl_univ_2"))
    composeTestRule.onNodeWithTag("priv_intl_univ_open_intl_univ_2", useUnmergedTree = true)
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()

    val app = ApplicationProvider.getApplicationContext<Application>()
    val univIntent = Shadows.shadowOf(app).nextStartedActivity
    assertEquals(Intent.ACTION_VIEW, univIntent?.action)
    assertEquals("https://asian-university.org/", univIntent?.dataString)
  }

  @Test
  fun `redesigned 5 tab bottom bar shows exact Bengali labels and private tab works`() {
    waitForHomeReady()

    composeTestRule.onNodeWithTag("gov_bd_bottom_bar").assertIsDisplayed()
    composeTestRule.onNodeWithTag("bottom_tab_home").assertIsDisplayed()
    composeTestRule.onNodeWithTag("bottom_tab_citizen_services").assertIsDisplayed()
    composeTestRule.onNodeWithTag("bottom_tab_other").assertIsDisplayed()
    composeTestRule.onNodeWithTag("bottom_tab_private").assertIsDisplayed()
    composeTestRule.onNodeWithTag("bottom_tab_helplines").assertIsDisplayed()

    composeTestRule.onNodeWithText("হোম", useUnmergedTree = true).assertIsDisplayed()
    composeTestRule.onNodeWithText("সরকারি", useUnmergedTree = true).assertIsDisplayed()
    composeTestRule.onNodeWithText("সকল সেবা", useUnmergedTree = true).assertIsDisplayed()
    composeTestRule.onNodeWithText("বেসরকারি", useUnmergedTree = true).assertIsDisplayed()
    composeTestRule.onNodeWithText("হেল্পলাইন", useUnmergedTree = true).assertIsDisplayed()

    // Center raised FAB ("সকল সেবা") opens All Directories hub
    composeTestRule.onNodeWithTag("bottom_tab_other").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("other_hub_screen").assertIsDisplayed()

    // Private tab ("বেসরকারি") opens Private Institutions & Banks screen and filters private banks
    composeTestRule.onNodeWithTag("bottom_tab_private").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("private_directory_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("private_filter_private_banks").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("private_search_input").performTextInput("BRAC")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("private_directory_list")
      .performScrollToNode(hasTestTag("org_card_bank_brac"))
    composeTestRule.onNodeWithTag("org_card_bank_brac").assertIsDisplayed()

    // Back to Govt ("সরকারি") and Helplines ("হেল্পলাইন")
    composeTestRule.onNodeWithTag("bottom_tab_citizen_services").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("citizen_services_list").assertIsDisplayed()

    composeTestRule.onNodeWithTag("bottom_tab_helplines").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("helpline_card_999").assertIsDisplayed()
  }
}


