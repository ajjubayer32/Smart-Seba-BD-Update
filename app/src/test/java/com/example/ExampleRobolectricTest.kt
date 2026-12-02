package com.example

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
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
import com.example.ui.components.resolveBundledLogoRes
import com.example.ui.screens.formatDeveloperCopyrightYears
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
    assertEquals(15, homeCatalog.govtBanks.size)
    assertEquals(8, homeCatalog.lawJusticeGroups.size)
    val eduBoards = homeCatalog.orgCategories.first { it.id == "org_education_board" }
    assertEquals(11, eduBoards.items.size)
    assertTrue(homeCatalog.govtBanks.all { it.url.startsWith("https://") && (it.logoUrl.isBlank() || it.logoUrl.startsWith("https://")) })
    assertTrue(homeCatalog.govtBanks.count { it.logoUrl.startsWith("https://") } >= 7)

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
    composeTestRule.onNodeWithTag("banner_explore_all_btn").performClick()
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
      .performScrollToNode(hasTestTag("bank_card_bank_palli_sanchay"))
    composeTestRule.onNodeWithTag("bank_card_bank_palli_sanchay").assertIsDisplayed()
    composeTestRule.onNodeWithTag("bank_open_bank_palli_sanchay").performClick()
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
    composeTestRule.onNodeWithText("Smart Seba BD").assertIsDisplayed()
    composeTestRule.onNodeWithText("সব সরকারি সেবা,", substring = true).assertIsDisplayed()
    composeTestRule.onNodeWithText("সরকারি সেবা খুঁজুন", substring = true).assertIsDisplayed()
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
}
