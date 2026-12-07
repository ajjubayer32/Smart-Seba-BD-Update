package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AdminOrderPatch
import com.example.model.AdminUnitPatch
import com.example.model.AppBrandingPatch
import com.example.model.BdDistrictAdmin
import com.example.model.BdDivisionAdmin
import com.example.model.BdUpazilaAdmin
import com.example.model.CitizenServiceCategory
import com.example.model.CitizenServiceItem
import com.example.model.CustomSearchSuggestion
import com.example.model.DepartmentUnit
import com.example.model.DistrictPortal
import com.example.model.ForceAgencyItem
import com.example.model.GovCategory
import com.example.model.GovWebsite
import com.example.model.HelplineFilter
import com.example.model.HelplineItem
import com.example.model.MinistryDepartmentGroup
import com.example.model.MinistryDirectoryItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom

private val Context.govBdDataStore by preferencesDataStore(name = "govbd_preferences")

class PreferencesRepository(private val context: Context) {

    private val keyBookmarks = stringSetPreferencesKey("bookmarked_portal_ids")
    private val keyIsBangla = booleanPreferencesKey("is_bangla_mode")
    private val keyIsDarkMode = booleanPreferencesKey("is_dark_mode")
    private val keyOpenInAppBrowser = booleanPreferencesKey("open_in_app_browser")
    private val keyShowQuickHelplines = booleanPreferencesKey("show_quick_helplines")
    private val keyNotificationsEnabled = booleanPreferencesKey("notifications_enabled")
    private val keyLiveSuggestions = booleanPreferencesKey("enable_live_suggestions")
    private val keyTypoTolerant = booleanPreferencesKey("enable_typo_tolerant_search")

    private val keyAdminUserId = stringPreferencesKey("admin_user_id")
    private val keyAdminPassSalt = stringPreferencesKey("admin_pass_salt")
    private val keyAdminPassHash = stringPreferencesKey("admin_pass_hash")

    private val keyCustomCategories = stringPreferencesKey("admin_custom_categories_json")
    private val keyCustomWebsites = stringPreferencesKey("admin_custom_websites_json")
    private val keyCustomDistricts = stringPreferencesKey("admin_custom_districts_json")
    private val keyCustomHelplines = stringPreferencesKey("admin_custom_helplines_json")
    private val keyCustomSuggestions = stringPreferencesKey("admin_custom_suggestions_json")
    private val keyBrandingPatch = stringPreferencesKey("admin_branding_patch_json")
    private val keyAdminUnitPatch = stringPreferencesKey("admin_unit_patch_json")
    private val keyCustomCitizenServices = stringPreferencesKey("admin_custom_citizen_services_json")
    private val keyCustomCitizenCategories = stringPreferencesKey("admin_custom_citizen_categories_json")
    private val keyCustomForces = stringPreferencesKey("admin_custom_forces_json")
    private val keyCustomMinistries = stringPreferencesKey("admin_custom_ministries_json")
    private val keyCustomMinistryGroups = stringPreferencesKey("admin_custom_ministry_groups_json")
    private val keyOrderPatch = stringPreferencesKey("admin_order_patch_json")
    private val keyDeletedEntityKeys = stringSetPreferencesKey("admin_deleted_entity_keys")
    private val keyRecentSearches = stringPreferencesKey("recent_search_queries_json")
    private val keyOrderedPinnedIds = stringPreferencesKey("ordered_pinned_service_ids_json")
    private val keySelectedBanglaFont = stringPreferencesKey("selected_bangla_font_key")
    private val keySelectedEnglishFont = stringPreferencesKey("selected_english_font_key")

    val bookmarkedIdsFlow: Flow<Set<String>> = context.govBdDataStore.data.map { prefs ->
        prefs[keyBookmarks] ?: emptySet()
    }

    val orderedPinnedIdsFlow: Flow<List<String>> = context.govBdDataStore.data.map { prefs ->
        parseStringList(prefs[keyOrderedPinnedIds])
    }

    // Default language is Bangla as requested
    val isBanglaFlow: Flow<Boolean> = context.govBdDataStore.data.map { prefs ->
        prefs[keyIsBangla] ?: true
    }

    val isDarkModeFlow: Flow<Boolean> = context.govBdDataStore.data.map { prefs ->
        prefs[keyIsDarkMode] ?: false
    }

    // Default false -> opens links directly in External Browser as requested
    val openInAppBrowserFlow: Flow<Boolean> = context.govBdDataStore.data.map { prefs ->
        prefs[keyOpenInAppBrowser] ?: false
    }

    val showQuickHelplinesFlow: Flow<Boolean> = context.govBdDataStore.data.map { prefs ->
        prefs[keyShowQuickHelplines] ?: true
    }

    val notificationsEnabledFlow: Flow<Boolean> = context.govBdDataStore.data.map { prefs ->
        prefs[keyNotificationsEnabled] ?: true
    }

    val enableLiveSuggestionsFlow: Flow<Boolean> = context.govBdDataStore.data.map { prefs ->
        prefs[keyLiveSuggestions] ?: true
    }

    val enableTypoTolerantSearchFlow: Flow<Boolean> = context.govBdDataStore.data.map { prefs ->
        prefs[keyTypoTolerant] ?: true
    }

    val adminUserIdFlow: Flow<String> = context.govBdDataStore.data.map { prefs ->
        prefs[keyAdminUserId]?.takeIf { it.isNotBlank() } ?: DEFAULT_ADMIN_USER_ID
    }

    val customCategoriesFlow: Flow<List<GovCategory>> = context.govBdDataStore.data.map { prefs ->
        parseCategories(prefs[keyCustomCategories])
    }

    val customWebsitesFlow: Flow<List<GovWebsite>> = context.govBdDataStore.data.map { prefs ->
        parseWebsites(prefs[keyCustomWebsites])
    }

    val customDistrictsFlow: Flow<List<DistrictPortal>> = context.govBdDataStore.data.map { prefs ->
        parseDistricts(prefs[keyCustomDistricts])
    }

    val customHelplinesFlow: Flow<List<HelplineItem>> = context.govBdDataStore.data.map { prefs ->
        parseHelplines(prefs[keyCustomHelplines])
    }

    val customSuggestionsFlow: Flow<List<CustomSearchSuggestion>> = context.govBdDataStore.data.map { prefs ->
        parseSuggestions(prefs[keyCustomSuggestions])
    }

    val appBrandingPatchFlow: Flow<AppBrandingPatch> = context.govBdDataStore.data.map { prefs ->
        parseBrandingPatch(prefs[keyBrandingPatch])
    }

    val adminUnitPatchFlow: Flow<AdminUnitPatch> = context.govBdDataStore.data.map { prefs ->
        parseAdminUnitPatch(prefs[keyAdminUnitPatch])
    }

    val customCitizenServicesFlow: Flow<List<CitizenServiceItem>> = context.govBdDataStore.data.map { prefs ->
        parseCitizenServices(prefs[keyCustomCitizenServices])
    }

    val customCitizenCategoriesFlow: Flow<List<CitizenServiceCategory>> = context.govBdDataStore.data.map { prefs ->
        parseCitizenCategories(prefs[keyCustomCitizenCategories])
    }

    val customForcesFlow: Flow<List<ForceAgencyItem>> = context.govBdDataStore.data.map { prefs ->
        parseForces(prefs[keyCustomForces])
    }

    val customMinistriesFlow: Flow<List<MinistryDirectoryItem>> = context.govBdDataStore.data.map { prefs ->
        parseMinistries(prefs[keyCustomMinistries])
    }

    val customMinistryGroupsFlow: Flow<List<MinistryDepartmentGroup>> = context.govBdDataStore.data.map { prefs ->
        parseMinistryGroups(prefs[keyCustomMinistryGroups])
    }

    val adminOrderPatchFlow: Flow<AdminOrderPatch> = context.govBdDataStore.data.map { prefs ->
        parseOrderPatch(prefs[keyOrderPatch])
    }

    val deletedEntityKeysFlow: Flow<Set<String>> = context.govBdDataStore.data.map { prefs ->
        prefs[keyDeletedEntityKeys] ?: emptySet()
    }

    val recentSearchQueriesFlow: Flow<List<String>> = context.govBdDataStore.data.map { prefs ->
        parseStringList(prefs[keyRecentSearches])
    }

    val selectedBanglaFontFlow: Flow<String> = context.govBdDataStore.data.map { prefs ->
        prefs[keySelectedBanglaFont].orEmpty()
    }

    val selectedEnglishFontFlow: Flow<String> = context.govBdDataStore.data.map { prefs ->
        prefs[keySelectedEnglishFont].orEmpty()
    }

    suspend fun toggleBookmark(id: String) {
        context.govBdDataStore.edit { prefs ->
            val current = prefs[keyBookmarks] ?: emptySet()
            prefs[keyBookmarks] = if (id in current) current - id else current + id
        }
    }

    suspend fun setBookmark(id: String, bookmarked: Boolean) {
        context.govBdDataStore.edit { prefs ->
            val current = prefs[keyBookmarks] ?: emptySet()
            prefs[keyBookmarks] = if (bookmarked) current + id else current - id
        }
    }

    suspend fun clearAllBookmarks() {
        context.govBdDataStore.edit { prefs ->
            prefs[keyBookmarks] = emptySet()
            prefs.remove(keyOrderedPinnedIds)
        }
    }

    suspend fun togglePinnedId(id: String) {
        val clean = id.trim()
        if (clean.isEmpty()) return
        context.govBdDataStore.edit { prefs ->
            val current = parseStringList(prefs[keyOrderedPinnedIds]).toMutableList()
            if (clean in current) {
                current.remove(clean)
            } else {
                current.add(0, clean)
            }
            if (current.isEmpty()) {
                prefs.remove(keyOrderedPinnedIds)
            } else {
                prefs[keyOrderedPinnedIds] = serializeStringList(current)
            }
        }
    }

    suspend fun movePinnedId(id: String, delta: Int) {
        if (delta == 0) return
        context.govBdDataStore.edit { prefs ->
            val current = parseStringList(prefs[keyOrderedPinnedIds]).toMutableList()
            val idx = current.indexOf(id)
            if (idx < 0) return@edit
            val target = (idx + delta).coerceIn(0, current.lastIndex)
            if (target != idx) {
                val item = current.removeAt(idx)
                current.add(target, item)
                prefs[keyOrderedPinnedIds] = serializeStringList(current)
            }
        }
    }

    suspend fun clearAllPinnedIds() {
        context.govBdDataStore.edit { prefs ->
            prefs.remove(keyOrderedPinnedIds)
        }
    }

    suspend fun setBanglaMode(isBangla: Boolean) {
        context.govBdDataStore.edit { prefs ->
            prefs[keyIsBangla] = isBangla
        }
    }

    suspend fun setDarkMode(isDark: Boolean) {
        context.govBdDataStore.edit { prefs ->
            prefs[keyIsDarkMode] = isDark
        }
    }

    suspend fun setOpenInAppBrowser(enabled: Boolean) {
        context.govBdDataStore.edit { prefs ->
            prefs[keyOpenInAppBrowser] = enabled
        }
    }

    suspend fun setShowQuickHelplines(visible: Boolean) {
        context.govBdDataStore.edit { prefs ->
            prefs[keyShowQuickHelplines] = visible
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.govBdDataStore.edit { prefs ->
            prefs[keyNotificationsEnabled] = enabled
        }
    }

    suspend fun setEnableLiveSuggestions(enabled: Boolean) {
        context.govBdDataStore.edit { prefs ->
            prefs[keyLiveSuggestions] = enabled
        }
    }

    suspend fun setEnableTypoTolerantSearch(enabled: Boolean) {
        context.govBdDataStore.edit { prefs ->
            prefs[keyTypoTolerant] = enabled
        }
    }

    suspend fun setSelectedBanglaFont(fontKey: String) {
        val clean = fontKey.trim()
        context.govBdDataStore.edit { prefs ->
            if (clean.isEmpty()) prefs.remove(keySelectedBanglaFont)
            else prefs[keySelectedBanglaFont] = clean
        }
    }

    suspend fun setSelectedEnglishFont(fontKey: String) {
        val clean = fontKey.trim()
        context.govBdDataStore.edit { prefs ->
            if (clean.isEmpty()) prefs.remove(keySelectedEnglishFont)
            else prefs[keySelectedEnglishFont] = clean
        }
    }

    suspend fun addRecentSearchQuery(query: String) {
        val clean = query.trim()
        if (clean.length < 2) return
        context.govBdDataStore.edit { prefs ->
            val current = parseStringList(prefs[keyRecentSearches]).toMutableList()
            current.removeAll { it.equals(clean, ignoreCase = true) }
            current.add(0, clean)
            prefs[keyRecentSearches] = serializeStringList(current.take(MAX_RECENT_SEARCHES))
        }
    }

    suspend fun removeRecentSearchQuery(query: String) {
        val clean = query.trim()
        context.govBdDataStore.edit { prefs ->
            val updated = parseStringList(prefs[keyRecentSearches])
                .filterNot { it.equals(clean, ignoreCase = true) }
            if (updated.isEmpty()) {
                prefs.remove(keyRecentSearches)
            } else {
                prefs[keyRecentSearches] = serializeStringList(updated)
            }
        }
    }

    suspend fun clearRecentSearchQueries() {
        context.govBdDataStore.edit { prefs ->
            prefs.remove(keyRecentSearches)
        }
    }

    suspend fun verifyAdminLogin(userId: String, password: String): Boolean {
        val prefs = context.govBdDataStore.data.first()
        val storedId = prefs[keyAdminUserId]?.takeIf { it.isNotBlank() } ?: DEFAULT_ADMIN_USER_ID
        val storedSalt = prefs[keyAdminPassSalt]
        val storedHash = prefs[keyAdminPassHash]

        if (userId.trim() != storedId) return false
        return if (!storedSalt.isNullOrBlank() && !storedHash.isNullOrBlank()) {
            sha256("$storedSalt:$password") == storedHash
        } else {
            sha256("$DEFAULT_ADMIN_SALT:$password") == DEFAULT_ADMIN_PASS_HASH
        }
    }

    suspend fun updateAdminCredentials(
        currentPassword: String,
        newUserId: String,
        newPassword: String
    ): Boolean {
        val trimmedId = newUserId.trim()
        if (trimmedId.isBlank() || newPassword.length < 4) return false

        val prefs = context.govBdDataStore.data.first()
        val currentId = prefs[keyAdminUserId]?.takeIf { it.isNotBlank() } ?: DEFAULT_ADMIN_USER_ID
        if (!verifyAdminLogin(currentId, currentPassword)) return false

        val newSalt = generateSalt()
        val newHash = sha256("$newSalt:$newPassword")

        context.govBdDataStore.edit { editPrefs ->
            editPrefs[keyAdminUserId] = trimmedId
            editPrefs[keyAdminPassSalt] = newSalt
            editPrefs[keyAdminPassHash] = newHash
        }
        return true
    }

    suspend fun upsertCustomCategory(category: GovCategory) {
        context.govBdDataStore.edit { prefs ->
            val current = parseCategories(prefs[keyCustomCategories]).toMutableList()
            current.removeAll { it.id == category.id }
            current.add(category)
            prefs[keyCustomCategories] = serializeCategories(current)
            val deleted = prefs[keyDeletedEntityKeys] ?: emptySet()
            prefs[keyDeletedEntityKeys] = deleted - "cat:${category.id}"
        }
    }

    suspend fun upsertCustomWebsite(website: GovWebsite) {
        context.govBdDataStore.edit { prefs ->
            val current = parseWebsites(prefs[keyCustomWebsites]).toMutableList()
            current.removeAll { it.id == website.id }
            current.add(website)
            prefs[keyCustomWebsites] = serializeWebsites(current)
            val deleted = prefs[keyDeletedEntityKeys] ?: emptySet()
            prefs[keyDeletedEntityKeys] = deleted - "site:${website.id}"
        }
    }

    suspend fun upsertCustomDistrictPortal(district: DistrictPortal) {
        context.govBdDataStore.edit { prefs ->
            val current = parseDistricts(prefs[keyCustomDistricts]).toMutableList()
            current.removeAll { it.id == district.id }
            current.add(district)
            prefs[keyCustomDistricts] = serializeDistricts(current)
            val deleted = prefs[keyDeletedEntityKeys] ?: emptySet()
            prefs[keyDeletedEntityKeys] = deleted - "distportal:${district.id}"
        }
    }

    suspend fun upsertCustomHelpline(helpline: HelplineItem) {
        context.govBdDataStore.edit { prefs ->
            val current = parseHelplines(prefs[keyCustomHelplines]).toMutableList()
            current.removeAll { it.number == helpline.number }
            current.add(helpline)
            prefs[keyCustomHelplines] = serializeHelplines(current)
            val deleted = prefs[keyDeletedEntityKeys] ?: emptySet()
            prefs[keyDeletedEntityKeys] = deleted - "helpline:${helpline.number}"
        }
    }

    suspend fun upsertCustomSuggestion(suggestion: CustomSearchSuggestion) {
        context.govBdDataStore.edit { prefs ->
            val current = parseSuggestions(prefs[keyCustomSuggestions]).toMutableList()
            current.removeAll { it.id == suggestion.id }
            current.add(suggestion)
            prefs[keyCustomSuggestions] = serializeSuggestions(current)
            val deleted = prefs[keyDeletedEntityKeys] ?: emptySet()
            prefs[keyDeletedEntityKeys] = deleted - "sug:${suggestion.id}"
        }
    }

    suspend fun updateAppBrandingPatch(transform: (AppBrandingPatch) -> AppBrandingPatch) {
        context.govBdDataStore.edit { prefs ->
            val current = parseBrandingPatch(prefs[keyBrandingPatch])
            val updated = transform(current)
            prefs[keyBrandingPatch] = serializeBrandingPatch(updated)
        }
    }

    suspend fun addBdDivision(division: BdDivisionAdmin) {
        context.govBdDataStore.edit { prefs ->
            val patch = parseAdminUnitPatch(prefs[keyAdminUnitPatch])
            val updatedDivisions = patch.addedDivisions.toMutableList().apply {
                removeAll { it.id == division.id }
                add(division)
            }
            prefs[keyAdminUnitPatch] = serializeAdminUnitPatch(patch.copy(addedDivisions = updatedDivisions))
            val deleted = prefs[keyDeletedEntityKeys] ?: emptySet()
            prefs[keyDeletedEntityKeys] = deleted - "bddiv:${division.id}"
        }
    }

    suspend fun addBdDistrict(divisionId: String, district: BdDistrictAdmin) {
        context.govBdDataStore.edit { prefs ->
            val patch = parseAdminUnitPatch(prefs[keyAdminUnitPatch])
            val map = patch.addedDistricts.toMutableMap()
            val list = (map[divisionId] ?: emptyList()).toMutableList().apply {
                removeAll { it.id == district.id }
                add(district)
            }
            map[divisionId] = list
            prefs[keyAdminUnitPatch] = serializeAdminUnitPatch(patch.copy(addedDistricts = map))
            val deleted = prefs[keyDeletedEntityKeys] ?: emptySet()
            prefs[keyDeletedEntityKeys] = deleted - "bddist:${district.id}"
        }
    }

    suspend fun addBdUpazila(districtId: String, upazila: BdUpazilaAdmin) {
        context.govBdDataStore.edit { prefs ->
            val patch = parseAdminUnitPatch(prefs[keyAdminUnitPatch])
            val map = patch.addedUpazilas.toMutableMap()
            val list = (map[districtId] ?: emptyList()).toMutableList().apply {
                removeAll { it.id == upazila.id }
                add(upazila)
            }
            map[districtId] = list
            prefs[keyAdminUnitPatch] = serializeAdminUnitPatch(patch.copy(addedUpazilas = map))
            val deleted = prefs[keyDeletedEntityKeys] ?: emptySet()
            prefs[keyDeletedEntityKeys] = deleted - "bdupz:${upazila.id}"
        }
    }

    suspend fun addBdUnion(upazilaId: String, unionName: String) {
        val trimmed = unionName.trim()
        if (trimmed.isBlank()) return
        context.govBdDataStore.edit { prefs ->
            val patch = parseAdminUnitPatch(prefs[keyAdminUnitPatch])
            val map = patch.addedUnions.toMutableMap()
            val list = (map[upazilaId] ?: emptyList()).toMutableList()
            if (trimmed !in list) list.add(trimmed)
            map[upazilaId] = list
            prefs[keyAdminUnitPatch] = serializeAdminUnitPatch(patch.copy(addedUnions = map))
            val deleted = prefs[keyDeletedEntityKeys] ?: emptySet()
            prefs[keyDeletedEntityKeys] = deleted - "bdunion:$upazilaId:$trimmed"
        }
    }

    suspend fun updateBdUpazila(districtId: String, upazila: BdUpazilaAdmin) {
        context.govBdDataStore.edit { prefs ->
            val patch = parseAdminUnitPatch(prefs[keyAdminUnitPatch])
            val overrides = patch.upazilaOverrides.toMutableMap()
            overrides[upazila.id] = upazila
            val addedMap = patch.addedUpazilas.toMutableMap()
            val addedList = addedMap[districtId]?.toMutableList()
            if (addedList != null && addedList.any { it.id == upazila.id }) {
                addedList.removeAll { it.id == upazila.id }
                addedList.add(upazila)
                addedMap[districtId] = addedList
            }
            prefs[keyAdminUnitPatch] = serializeAdminUnitPatch(
                patch.copy(addedUpazilas = addedMap, upazilaOverrides = overrides)
            )
            val deleted = prefs[keyDeletedEntityKeys] ?: emptySet()
            prefs[keyDeletedEntityKeys] = deleted - "bdupz:${upazila.id}"
        }
    }

    suspend fun upsertCustomCitizenService(item: CitizenServiceItem) {
        context.govBdDataStore.edit { prefs ->
            val current = parseCitizenServices(prefs[keyCustomCitizenServices]).toMutableList()
            current.removeAll { it.id == item.id }
            current.add(item)
            prefs[keyCustomCitizenServices] = serializeCitizenServices(current)
            val deleted = prefs[keyDeletedEntityKeys] ?: emptySet()
            prefs[keyDeletedEntityKeys] = deleted - "citsvc:${item.id}"
        }
    }

    suspend fun upsertCustomCitizenCategory(category: CitizenServiceCategory) {
        context.govBdDataStore.edit { prefs ->
            val current = parseCitizenCategories(prefs[keyCustomCitizenCategories]).toMutableList()
            current.removeAll { it.id == category.id }
            current.add(category)
            prefs[keyCustomCitizenCategories] = serializeCitizenCategories(current)
            val deleted = prefs[keyDeletedEntityKeys] ?: emptySet()
            prefs[keyDeletedEntityKeys] = deleted - "citcat:${category.id}"
        }
    }

    suspend fun upsertCustomForce(force: ForceAgencyItem) {
        context.govBdDataStore.edit { prefs ->
            val current = parseForces(prefs[keyCustomForces]).toMutableList()
            current.removeAll { it.id == force.id }
            current.add(force)
            prefs[keyCustomForces] = serializeForces(current)
            val deleted = prefs[keyDeletedEntityKeys] ?: emptySet()
            prefs[keyDeletedEntityKeys] = deleted - "force:${force.id}"
        }
    }

    suspend fun upsertCustomMinistry(ministry: MinistryDirectoryItem) {
        context.govBdDataStore.edit { prefs ->
            val current = parseMinistries(prefs[keyCustomMinistries]).toMutableList()
            current.removeAll { it.id == ministry.id }
            current.add(ministry)
            prefs[keyCustomMinistries] = serializeMinistries(current)
            val deleted = prefs[keyDeletedEntityKeys] ?: emptySet()
            prefs[keyDeletedEntityKeys] = deleted - "min:${ministry.id}"
        }
    }

    suspend fun upsertCustomMinistryGroup(group: MinistryDepartmentGroup) {
        context.govBdDataStore.edit { prefs ->
            val current = parseMinistryGroups(prefs[keyCustomMinistryGroups]).toMutableList()
            current.removeAll { it.id == group.id }
            current.add(group)
            prefs[keyCustomMinistryGroups] = serializeMinistryGroups(current)
            val deleted = prefs[keyDeletedEntityKeys] ?: emptySet()
            prefs[keyDeletedEntityKeys] = deleted - "mgrp:${group.id}"
        }
    }

    suspend fun updateOrderPatch(transform: (AdminOrderPatch) -> AdminOrderPatch) {
        context.govBdDataStore.edit { prefs ->
            val current = parseOrderPatch(prefs[keyOrderPatch])
            prefs[keyOrderPatch] = serializeOrderPatch(transform(current))
        }
    }

    suspend fun markEntityDeleted(deleteKey: String) {
        context.govBdDataStore.edit { prefs ->
            val current = prefs[keyDeletedEntityKeys] ?: emptySet()
            prefs[keyDeletedEntityKeys] = current + deleteKey

            when {
                deleteKey.startsWith("site:") -> {
                    val id = deleteKey.removePrefix("site:")
                    val updated = parseWebsites(prefs[keyCustomWebsites]).filterNot { it.id == id }
                    prefs[keyCustomWebsites] = serializeWebsites(updated)
                }
                deleteKey.startsWith("cat:") -> {
                    val id = deleteKey.removePrefix("cat:")
                    val updated = parseCategories(prefs[keyCustomCategories]).filterNot { it.id == id }
                    prefs[keyCustomCategories] = serializeCategories(updated)
                }
                deleteKey.startsWith("distportal:") -> {
                    val id = deleteKey.removePrefix("distportal:")
                    val updated = parseDistricts(prefs[keyCustomDistricts]).filterNot { it.id == id }
                    prefs[keyCustomDistricts] = serializeDistricts(updated)
                }
                deleteKey.startsWith("helpline:") -> {
                    val number = deleteKey.removePrefix("helpline:")
                    val updated = parseHelplines(prefs[keyCustomHelplines]).filterNot { it.number == number }
                    prefs[keyCustomHelplines] = serializeHelplines(updated)
                }
                deleteKey.startsWith("sug:") -> {
                    val id = deleteKey.removePrefix("sug:")
                    val updated = parseSuggestions(prefs[keyCustomSuggestions]).filterNot { it.id == id }
                    prefs[keyCustomSuggestions] = serializeSuggestions(updated)
                }
                deleteKey.startsWith("citsvc:") -> {
                    val id = deleteKey.removePrefix("citsvc:")
                    val updated = parseCitizenServices(prefs[keyCustomCitizenServices]).filterNot { it.id == id }
                    prefs[keyCustomCitizenServices] = serializeCitizenServices(updated)
                }
                deleteKey.startsWith("citcat:") -> {
                    val id = deleteKey.removePrefix("citcat:")
                    val updated = parseCitizenCategories(prefs[keyCustomCitizenCategories]).filterNot { it.id == id }
                    prefs[keyCustomCitizenCategories] = serializeCitizenCategories(updated)
                }
                deleteKey.startsWith("force:") -> {
                    val id = deleteKey.removePrefix("force:").toIntOrNull()
                    if (id != null) {
                        val updated = parseForces(prefs[keyCustomForces]).filterNot { it.id == id }
                        prefs[keyCustomForces] = serializeForces(updated)
                    }
                }
                deleteKey.startsWith("min:") -> {
                    val id = deleteKey.removePrefix("min:")
                    val updated = parseMinistries(prefs[keyCustomMinistries]).filterNot { it.id == id }
                    prefs[keyCustomMinistries] = serializeMinistries(updated)
                }
                deleteKey.startsWith("mgrp:") -> {
                    val id = deleteKey.removePrefix("mgrp:")
                    val updated = parseMinistryGroups(prefs[keyCustomMinistryGroups]).filterNot { it.id == id }
                    prefs[keyCustomMinistryGroups] = serializeMinistryGroups(updated)
                }
            }
        }
    }

    suspend fun exportAdminBackupJson(): String {
        val prefs = context.govBdDataStore.data.first()
        return JSONObject().apply {
            put("version", 2)
            put("categories", JSONArray(prefs[keyCustomCategories] ?: "[]"))
            put("websites", JSONArray(prefs[keyCustomWebsites] ?: "[]"))
            put("districts", JSONArray(prefs[keyCustomDistricts] ?: "[]"))
            put("helplines", JSONArray(prefs[keyCustomHelplines] ?: "[]"))
            put("suggestions", JSONArray(prefs[keyCustomSuggestions] ?: "[]"))
            put("citizenServices", JSONArray(prefs[keyCustomCitizenServices] ?: "[]"))
            put("citizenCategories", JSONArray(prefs[keyCustomCitizenCategories] ?: "[]"))
            put("forces", JSONArray(prefs[keyCustomForces] ?: "[]"))
            put("ministries", JSONArray(prefs[keyCustomMinistries] ?: "[]"))
            put("ministryGroups", JSONArray(prefs[keyCustomMinistryGroups] ?: "[]"))
            put("orderPatch", JSONObject(prefs[keyOrderPatch] ?: "{}"))
            put("branding", JSONObject(prefs[keyBrandingPatch] ?: "{}"))
            put("adminUnits", JSONObject(prefs[keyAdminUnitPatch] ?: "{}"))
            put("deletedKeys", JSONArray((prefs[keyDeletedEntityKeys] ?: emptySet()).toList()))
        }.toString(2)
    }

    suspend fun importAdminBackupJson(jsonText: String): Boolean = runCatching {
        val root = JSONObject(jsonText)
        context.govBdDataStore.edit { prefs ->
            if (root.has("categories")) prefs[keyCustomCategories] = root.getJSONArray("categories").toString()
            if (root.has("websites")) prefs[keyCustomWebsites] = root.getJSONArray("websites").toString()
            if (root.has("districts")) prefs[keyCustomDistricts] = root.getJSONArray("districts").toString()
            if (root.has("helplines")) prefs[keyCustomHelplines] = root.getJSONArray("helplines").toString()
            if (root.has("suggestions")) prefs[keyCustomSuggestions] = root.getJSONArray("suggestions").toString()
            if (root.has("citizenServices")) prefs[keyCustomCitizenServices] = root.getJSONArray("citizenServices").toString()
            if (root.has("citizenCategories")) prefs[keyCustomCitizenCategories] = root.getJSONArray("citizenCategories").toString()
            if (root.has("forces")) prefs[keyCustomForces] = root.getJSONArray("forces").toString()
            if (root.has("ministries")) prefs[keyCustomMinistries] = root.getJSONArray("ministries").toString()
            if (root.has("ministryGroups")) prefs[keyCustomMinistryGroups] = root.getJSONArray("ministryGroups").toString()
            if (root.has("orderPatch")) prefs[keyOrderPatch] = root.getJSONObject("orderPatch").toString()
            if (root.has("branding")) prefs[keyBrandingPatch] = root.getJSONObject("branding").toString()
            if (root.has("adminUnits")) prefs[keyAdminUnitPatch] = root.getJSONObject("adminUnits").toString()
            if (root.has("deletedKeys")) {
                val arr = root.getJSONArray("deletedKeys")
                prefs[keyDeletedEntityKeys] = buildSet {
                    for (i in 0 until arr.length()) add(arr.getString(i))
                }
            }
        }
        true
    }.getOrDefault(false)

    suspend fun resetAllAdminCustomizations() {
        context.govBdDataStore.edit { prefs ->
            prefs.remove(keyCustomCategories)
            prefs.remove(keyCustomWebsites)
            prefs.remove(keyCustomDistricts)
            prefs.remove(keyCustomHelplines)
            prefs.remove(keyCustomSuggestions)
            prefs.remove(keyCustomCitizenServices)
            prefs.remove(keyCustomCitizenCategories)
            prefs.remove(keyCustomForces)
            prefs.remove(keyCustomMinistries)
            prefs.remove(keyCustomMinistryGroups)
            prefs.remove(keyOrderPatch)
            prefs.remove(keyBrandingPatch)
            prefs.remove(keyAdminUnitPatch)
            prefs[keyDeletedEntityKeys] = emptySet()
        }
        runCatching {
            File(context.filesDir, "admin_uploads").deleteRecursively()
            context.filesDir.listFiles()?.forEach { file ->
                if (file.name.startsWith("custom_govt_seal_") || file.name.startsWith("custom_app_logo_")) {
                    file.delete()
                }
            }
        }
    }

    suspend fun applyCloudAdminSnapshot(
        config: com.example.cloud.CloudPortalConfig?,
        entries: List<com.example.cloud.CloudPortalEntry>
    ) {
        if (config == null && entries.isEmpty()) return
        context.govBdDataStore.edit { prefs ->
            if (config != null) {
                val curBrand = parseBrandingPatch(prefs[keyBrandingPatch])
                val updatedBrand = curBrand.copy(
                    appNameEn = config.appNameEn?.takeIf { it.isNotBlank() } ?: curBrand.appNameEn,
                    appNameBn = config.appNameBn?.takeIf { it.isNotBlank() } ?: curBrand.appNameBn,
                    taglineEn = config.taglineEn?.takeIf { it.isNotBlank() } ?: curBrand.taglineEn,
                    taglineBn = config.taglineBn?.takeIf { it.isNotBlank() } ?: curBrand.taglineBn,
                    disclaimerEn = config.disclaimerEn?.takeIf { it.isNotBlank() } ?: curBrand.disclaimerEn,
                    disclaimerBn = config.disclaimerBn?.takeIf { it.isNotBlank() } ?: curBrand.disclaimerBn,
                    primarySourceUrl = config.primarySourceUrl?.takeIf { it.isNotBlank() } ?: curBrand.primarySourceUrl,
                    sourceDataDescBn = config.sourceDataDescBn?.takeIf { it.isNotBlank() } ?: curBrand.sourceDataDescBn,
                    sourceDataDescEn = config.sourceDataDescEn?.takeIf { it.isNotBlank() } ?: curBrand.sourceDataDescEn,
                    sourceDataRefBn = config.sourceDataRefBn?.takeIf { it.isNotBlank() } ?: curBrand.sourceDataRefBn,
                    sourceDataRefEn = config.sourceDataRefEn?.takeIf { it.isNotBlank() } ?: curBrand.sourceDataRefEn,
                    customAppLogoPath = config.customAppLogoUrl?.takeIf { it.isNotBlank() } ?: curBrand.customAppLogoPath,
                    customGovtSealPath = config.customGovtSealUrl?.takeIf { it.isNotBlank() } ?: curBrand.customGovtSealPath,
                    banglaFontKey = config.banglaFontKey.takeIf { it.isNotBlank() } ?: curBrand.banglaFontKey,
                    englishFontKey = config.englishFontKey.takeIf { it.isNotBlank() } ?: curBrand.englishFontKey
                )
                prefs[keyBrandingPatch] = serializeBrandingPatch(updatedBrand)

                if (config.deletedKeys.isNotEmpty()) {
                    val curDel = prefs[keyDeletedEntityKeys] ?: emptySet()
                    prefs[keyDeletedEntityKeys] = curDel + config.deletedKeys
                }

                val curOrder = parseOrderPatch(prefs[keyOrderPatch])
                val updatedOrder = curOrder.copy(
                    categoryOrder = config.categoryOrder.ifEmpty { curOrder.categoryOrder },
                    websiteOrder = config.websiteOrder.ifEmpty { curOrder.websiteOrder },
                    citizenCategoryOrder = config.citizenCategoryOrder.ifEmpty { curOrder.citizenCategoryOrder },
                    citizenServiceOrder = config.citizenServiceOrder.ifEmpty { curOrder.citizenServiceOrder },
                    forceOrder = config.forceOrder.ifEmpty { curOrder.forceOrder },
                    ministryOrder = config.ministryOrder.ifEmpty { curOrder.ministryOrder }
                )
                prefs[keyOrderPatch] = serializeOrderPatch(updatedOrder)
            }

            if (entries.isNotEmpty()) {
                val categories = parseCategories(prefs[keyCustomCategories]).toMutableList()
                val websites = parseWebsites(prefs[keyCustomWebsites]).toMutableList()
                val citizenCats = parseCitizenCategories(prefs[keyCustomCitizenCategories]).toMutableList()
                val citizenSvcs = parseCitizenServices(prefs[keyCustomCitizenServices]).toMutableList()
                val forces = parseForces(prefs[keyCustomForces]).toMutableList()
                val ministries = parseMinistries(prefs[keyCustomMinistries]).toMutableList()
                val helplines = parseHelplines(prefs[keyCustomHelplines]).toMutableList()
                val suggestions = parseSuggestions(prefs[keyCustomSuggestions]).toMutableList()
                var unitPatch = parseAdminUnitPatch(prefs[keyAdminUnitPatch])

                entries.forEach { e ->
                    when (e.entryType) {
                        "category" -> {
                            categories.removeAll { it.id == e.entityId }
                            categories.add(
                                GovCategory(
                                    id = e.entityId,
                                    nameEn = e.titleEn ?: e.titleBn.orEmpty(),
                                    nameBn = e.titleBn ?: e.titleEn.orEmpty(),
                                    shortDescEn = e.subtitleEn ?: "Public Services",
                                    shortDescBn = e.subtitleBn ?: "সরকারি সেবা",
                                    websites = emptyList(),
                                    isAmberAccent = e.urgent == true,
                                    isOfficeDirectory = e.officeDirectory != false
                                )
                            )
                        }
                        "website" -> {
                            websites.removeAll { it.id == e.entityId }
                            websites.add(
                                GovWebsite(
                                    id = e.entityId,
                                    categoryId = e.parentId.orEmpty(),
                                    categoryNameEn = e.categoryEn ?: "Directory",
                                    categoryNameBn = e.categoryBn ?: "দপ্তরসমূহ",
                                    titleEn = e.titleEn ?: e.titleBn.orEmpty(),
                                    titleBn = e.titleBn ?: e.titleEn.orEmpty(),
                                    description = e.subtitleEn ?: e.titleEn.orEmpty(),
                                    descriptionBn = e.subtitleBn ?: e.titleBn.orEmpty(),
                                    url = e.url.orEmpty(),
                                    keywords = e.keywords,
                                    popular = e.popular == true,
                                    hasOwnLogo = false,
                                    logoType = "bd_govt_logo",
                                    badgeText = e.buttonLabelEn ?: "Official",
                                    badgeTextBn = e.buttonLabelBn ?: "দপ্তর",
                                    authorityLabel = e.categoryEn ?: "Public Portal",
                                    authorityLabelBn = e.categoryBn ?: "সরকারি পোর্টাল",
                                    isAmberAccent = e.urgent == true
                                )
                            )
                        }
                        "citizen_category" -> {
                            citizenCats.removeAll { it.id == e.entityId }
                            citizenCats.add(
                                CitizenServiceCategory(
                                    id = e.entityId,
                                    categoryBn = e.titleBn ?: e.titleEn.orEmpty(),
                                    categoryEn = e.titleEn ?: e.titleBn.orEmpty(),
                                    urgent = e.urgent == true,
                                    orderIndex = e.orderIndex ?: 0
                                )
                            )
                        }
                        "citizen_service" -> {
                            citizenSvcs.removeAll { it.id == e.entityId }
                            citizenSvcs.add(
                                CitizenServiceItem(
                                    id = e.entityId,
                                    categoryId = e.parentId.orEmpty(),
                                    categoryBn = e.categoryBn.orEmpty(),
                                    categoryEn = e.categoryEn.orEmpty(),
                                    nameBn = e.titleBn ?: e.titleEn.orEmpty(),
                                    nameEn = e.titleEn ?: e.titleBn.orEmpty(),
                                    departmentBn = e.subtitleBn.orEmpty(),
                                    departmentEn = e.subtitleEn.orEmpty(),
                                    url = e.url.orEmpty(),
                                    hotline = e.hotline.orEmpty(),
                                    buttonLabelBn = e.buttonLabelBn.orEmpty(),
                                    buttonLabelEn = e.buttonLabelEn.orEmpty(),
                                    orderIndex = e.orderIndex ?: 0
                                )
                            )
                        }
                        "force" -> {
                            val fid = e.entityId.toIntOrNull()
                            if (fid != null) {
                                forces.removeAll { it.id == fid }
                                forces.add(
                                    ForceAgencyItem(
                                        id = fid,
                                        categoryBn = e.categoryBn ?: "জাতীয় নিরাপত্তা ও সেবা",
                                        categoryEn = e.categoryEn ?: "Security & Public Agency",
                                        nameBn = e.titleBn ?: e.titleEn.orEmpty(),
                                        nameEn = e.titleEn ?: e.titleBn.orEmpty(),
                                        summaryBn = e.subtitleBn.orEmpty(),
                                        summaryEn = e.subtitleEn.orEmpty(),
                                        website = e.url.orEmpty(),
                                        logoUrl = e.logoUrl.orEmpty(),
                                        cardImageUrl = e.cardImageUrl.orEmpty(),
                                        buttonLabelBn = e.buttonLabelBn.orEmpty(),
                                        buttonLabelEn = e.buttonLabelEn.orEmpty(),
                                        orderIndex = e.orderIndex ?: fid
                                    )
                                )
                            }
                        }
                        "ministry" -> {
                            ministries.removeAll { it.id == e.entityId }
                            ministries.add(
                                MinistryDirectoryItem(
                                    id = e.entityId,
                                    nameBn = e.titleBn ?: e.titleEn.orEmpty(),
                                    nameEn = e.titleEn ?: e.titleBn.orEmpty(),
                                    url = e.url.orEmpty(),
                                    orderIndex = e.orderIndex ?: 0
                                )
                            )
                        }
                        "helpline" -> {
                            val filter = runCatching {
                                HelplineFilter.valueOf(e.filterGroup ?: "CITIZEN_INFO")
                            }.getOrDefault(HelplineFilter.CITIZEN_INFO)
                            val num = e.hotline ?: e.entityId
                            helplines.removeAll { it.number == num }
                            helplines.add(
                                HelplineItem(
                                    number = num,
                                    titleBn = e.titleBn ?: e.titleEn.orEmpty(),
                                    titleEn = e.titleEn ?: e.titleBn.orEmpty(),
                                    ministryBn = e.categoryBn ?: "সরকারি সেবা",
                                    ministryEn = e.categoryEn ?: "Public Service",
                                    descriptionBn = e.subtitleBn.orEmpty(),
                                    descriptionEn = e.subtitleEn.orEmpty(),
                                    badgeLeftBn = e.categoryBn ?: "সরকারি সেবা",
                                    badgeLeftEn = e.categoryEn ?: "Public Service",
                                    badgeRightBn = "হেল্পলাইন",
                                    badgeRightEn = "Helpline",
                                    footerInfoBn = "যোগাযোগ নম্বর: $num",
                                    footerInfoEn = "Support Helpline: $num",
                                    ctaBn = "কল করুন $num",
                                    ctaEn = "Call $num",
                                    filterGroup = filter,
                                    keywords = e.keywords
                                )
                            )
                        }
                        "suggestion" -> {
                            suggestions.removeAll { it.id == e.entityId }
                            suggestions.add(
                                CustomSearchSuggestion(
                                    id = e.entityId,
                                    keyword = e.keywords.firstOrNull().orEmpty(),
                                    titleEn = e.titleEn ?: e.titleBn.orEmpty(),
                                    titleBn = e.titleBn ?: e.titleEn.orEmpty(),
                                    subtitleEn = e.subtitleEn ?: e.url.orEmpty(),
                                    subtitleBn = e.subtitleBn ?: e.url.orEmpty(),
                                    targetUrl = e.url.orEmpty(),
                                    badgeEn = e.buttonLabelEn ?: "Suggested",
                                    badgeBn = e.buttonLabelBn ?: "সাজেশন"
                                )
                            )
                        }
                        "upazila_override" -> {
                            val overrides = unitPatch.upazilaOverrides.toMutableMap()
                            overrides[e.entityId] = BdUpazilaAdmin(
                                id = e.entityId,
                                nameEn = e.titleEn.orEmpty(),
                                nameBn = e.titleBn.orEmpty(),
                                unions = e.keywords,
                                url = e.url.orEmpty()
                            )
                            unitPatch = unitPatch.copy(upazilaOverrides = overrides)
                        }
                        "upazila_add" -> {
                            val distId = e.parentId.orEmpty()
                            if (distId.isNotBlank()) {
                                val map = unitPatch.addedUpazilas.toMutableMap()
                                val list = (map[distId] ?: emptyList()).toMutableList()
                                list.removeAll { it.id == e.entityId }
                                list.add(
                                    BdUpazilaAdmin(
                                        id = e.entityId,
                                        nameEn = e.titleEn.orEmpty(),
                                        nameBn = e.titleBn.orEmpty(),
                                        unions = emptyList(),
                                        url = e.url.orEmpty()
                                    )
                                )
                                map[distId] = list
                                unitPatch = unitPatch.copy(addedUpazilas = map)
                            }
                        }
                    }
                }

                prefs[keyCustomCategories] = serializeCategories(categories)
                prefs[keyCustomWebsites] = serializeWebsites(websites)
                prefs[keyCustomCitizenCategories] = serializeCitizenCategories(citizenCats)
                prefs[keyCustomCitizenServices] = serializeCitizenServices(citizenSvcs)
                prefs[keyCustomForces] = serializeForces(forces)
                prefs[keyCustomMinistries] = serializeMinistries(ministries)
                prefs[keyCustomHelplines] = serializeHelplines(helplines)
                prefs[keyCustomSuggestions] = serializeSuggestions(suggestions)
                prefs[keyAdminUnitPatch] = serializeAdminUnitPatch(unitPatch)
            }
        }
    }

    suspend fun clearAllPreferences() {
        context.govBdDataStore.edit { it.clear() }
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun parseCategories(raw: String?): List<GovCategory> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        GovCategory(
                            id = obj.getString("id"),
                            nameEn = obj.getString("nameEn"),
                            nameBn = obj.getString("nameBn"),
                            shortDescEn = obj.optString("shortDescEn", "Public Services"),
                            shortDescBn = obj.optString("shortDescBn", "সরকারি সেবা"),
                            websites = emptyList(),
                            isAmberAccent = obj.optBoolean("isAmberAccent", false),
                            isOfficeDirectory = obj.optBoolean("isOfficeDirectory", true)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeCategories(list: List<GovCategory>): String {
        val arr = JSONArray()
        list.forEach { cat ->
            arr.put(
                JSONObject().apply {
                    put("id", cat.id)
                    put("nameEn", cat.nameEn)
                    put("nameBn", cat.nameBn)
                    put("shortDescEn", cat.shortDescEn)
                    put("shortDescBn", cat.shortDescBn)
                    put("isAmberAccent", cat.isAmberAccent)
                    put("isOfficeDirectory", cat.isOfficeDirectory)
                }
            )
        }
        return arr.toString()
    }

    private fun parseWebsites(raw: String?): List<GovWebsite> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val kwArr = obj.optJSONArray("keywords") ?: JSONArray()
                    val keywords = buildList {
                        for (k in 0 until kwArr.length()) add(kwArr.getString(k))
                    }
                    add(
                        GovWebsite(
                            id = obj.getString("id"),
                            categoryId = obj.getString("categoryId"),
                            categoryNameEn = obj.getString("categoryNameEn"),
                            categoryNameBn = obj.getString("categoryNameBn"),
                            titleEn = obj.getString("titleEn"),
                            titleBn = obj.getString("titleBn"),
                            description = obj.getString("description"),
                            descriptionBn = obj.optString("descriptionBn", obj.getString("titleBn")),
                            url = obj.getString("url"),
                            keywords = keywords,
                            popular = obj.optBoolean("popular", false),
                            hasOwnLogo = obj.optBoolean("hasOwnLogo", false),
                            logoType = obj.optString("logoType", "bd_govt_logo"),
                            badgeText = obj.optString("badgeText", "Admin Added"),
                            badgeTextBn = obj.optString("badgeTextBn", "সংযুক্ত"),
                            authorityLabel = obj.optString("authorityLabel", obj.getString("categoryNameEn")),
                            authorityLabelBn = obj.optString("authorityLabelBn", obj.getString("categoryNameBn")),
                            isAmberAccent = obj.optBoolean("isAmberAccent", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeWebsites(list: List<GovWebsite>): String {
        val arr = JSONArray()
        list.forEach { w ->
            arr.put(
                JSONObject().apply {
                    put("id", w.id)
                    put("categoryId", w.categoryId)
                    put("categoryNameEn", w.categoryNameEn)
                    put("categoryNameBn", w.categoryNameBn)
                    put("titleEn", w.titleEn)
                    put("titleBn", w.titleBn)
                    put("description", w.description)
                    put("descriptionBn", w.descriptionBn)
                    put("url", w.url)
                    put("keywords", JSONArray(w.keywords))
                    put("popular", w.popular)
                    put("hasOwnLogo", w.hasOwnLogo)
                    put("logoType", w.logoType)
                    put("badgeText", w.badgeText)
                    put("badgeTextBn", w.badgeTextBn)
                    put("authorityLabel", w.authorityLabel)
                    put("authorityLabelBn", w.authorityLabelBn)
                    put("isAmberAccent", w.isAmberAccent)
                }
            )
        }
        return arr.toString()
    }

    private fun parseDistricts(raw: String?): List<DistrictPortal> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        DistrictPortal(
                            id = obj.getString("id"),
                            divisionId = obj.getString("divisionId"),
                            divisionEn = obj.getString("divisionEn"),
                            divisionBn = obj.getString("divisionBn"),
                            nameEn = obj.getString("nameEn"),
                            nameBn = obj.getString("nameBn"),
                            url = obj.getString("url"),
                            hasOwnLogo = obj.optBoolean("hasOwnLogo", false),
                            logoType = obj.optString("logoType", "bd_govt_logo")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeDistricts(list: List<DistrictPortal>): String {
        val arr = JSONArray()
        list.forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("divisionId", d.divisionId)
                    put("divisionEn", d.divisionEn)
                    put("divisionBn", d.divisionBn)
                    put("nameEn", d.nameEn)
                    put("nameBn", d.nameBn)
                    put("url", d.url)
                    put("hasOwnLogo", d.hasOwnLogo)
                    put("logoType", d.logoType)
                }
            )
        }
        return arr.toString()
    }

    private fun parseHelplines(raw: String?): List<HelplineItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val filter = runCatching {
                        HelplineFilter.valueOf(obj.optString("filterGroup", "CITIZEN_INFO"))
                    }.getOrDefault(HelplineFilter.CITIZEN_INFO)
                    val kwArr = obj.optJSONArray("keywords") ?: JSONArray()
                    val keywords = buildList {
                        for (k in 0 until kwArr.length()) add(kwArr.getString(k))
                    }
                    add(
                        HelplineItem(
                            number = obj.getString("number"),
                            numberBn = obj.optString("numberBn", ""),
                            titleBn = obj.getString("titleBn"),
                            titleEn = obj.getString("titleEn"),
                            ministryBn = obj.getString("ministryBn"),
                            ministryEn = obj.getString("ministryEn"),
                            descriptionBn = obj.getString("descriptionBn"),
                            descriptionEn = obj.getString("descriptionEn"),
                            badgeLeftBn = obj.optString("badgeLeftBn", obj.getString("ministryBn")),
                            badgeLeftEn = obj.optString("badgeLeftEn", obj.getString("ministryEn")),
                            badgeRightBn = obj.optString("badgeRightBn", "হেল্পলাইন"),
                            badgeRightEn = obj.optString("badgeRightEn", "Helpline"),
                            footerInfoBn = obj.optString("footerInfoBn", "সরকারি সেবা সহায়তা"),
                            footerInfoEn = obj.optString("footerInfoEn", "Public Support Line"),
                            ctaBn = obj.optString("ctaBn", "কল করুন"),
                            ctaEn = obj.optString("ctaEn", "Call Now"),
                            filterGroup = filter,
                            websiteUrl = obj.optString("websiteUrl", ""),
                            logoUrl = obj.optString("logoUrl", ""),
                            altNumbersBn = obj.optString("altNumbersBn", ""),
                            detailsBn = obj.optString("detailsBn", ""),
                            detailsEn = obj.optString("detailsEn", ""),
                            sectorKey = obj.optString("sectorKey", ""),
                            isUrgentPriority = obj.optBoolean("isUrgentPriority", false),
                            keywords = keywords
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeHelplines(list: List<HelplineItem>): String {
        val arr = JSONArray()
        list.forEach { h ->
            arr.put(
                JSONObject().apply {
                    put("number", h.number)
                    put("numberBn", h.numberBn)
                    put("titleBn", h.titleBn)
                    put("titleEn", h.titleEn)
                    put("ministryBn", h.ministryBn)
                    put("ministryEn", h.ministryEn)
                    put("descriptionBn", h.descriptionBn)
                    put("descriptionEn", h.descriptionEn)
                    put("badgeLeftBn", h.badgeLeftBn)
                    put("badgeLeftEn", h.badgeLeftEn)
                    put("badgeRightBn", h.badgeRightBn)
                    put("badgeRightEn", h.badgeRightEn)
                    put("footerInfoBn", h.footerInfoBn)
                    put("footerInfoEn", h.footerInfoEn)
                    put("ctaBn", h.ctaBn)
                    put("ctaEn", h.ctaEn)
                    put("filterGroup", h.filterGroup.name)
                    put("websiteUrl", h.websiteUrl)
                    put("logoUrl", h.logoUrl)
                    put("altNumbersBn", h.altNumbersBn)
                    put("detailsBn", h.detailsBn)
                    put("detailsEn", h.detailsEn)
                    put("sectorKey", h.sectorKey)
                    put("isUrgentPriority", h.isUrgentPriority)
                    put("keywords", JSONArray(h.keywords))
                }
            )
        }
        return arr.toString()
    }

    private fun parseSuggestions(raw: String?): List<CustomSearchSuggestion> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        CustomSearchSuggestion(
                            id = o.getString("id"),
                            keyword = o.getString("keyword"),
                            titleEn = o.getString("titleEn"),
                            titleBn = o.getString("titleBn"),
                            subtitleEn = o.optString("subtitleEn", o.getString("targetUrl")),
                            subtitleBn = o.optString("subtitleBn", o.getString("targetUrl")),
                            targetUrl = o.getString("targetUrl"),
                            badgeEn = o.optString("badgeEn", "Suggested"),
                            badgeBn = o.optString("badgeBn", "সাজেশন")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeSuggestions(list: List<CustomSearchSuggestion>): String {
        val arr = JSONArray()
        list.forEach { s ->
            arr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("keyword", s.keyword)
                    put("titleEn", s.titleEn)
                    put("titleBn", s.titleBn)
                    put("subtitleEn", s.subtitleEn)
                    put("subtitleBn", s.subtitleBn)
                    put("targetUrl", s.targetUrl)
                    put("badgeEn", s.badgeEn)
                    put("badgeBn", s.badgeBn)
                }
            )
        }
        return arr.toString()
    }

    private fun parseBrandingPatch(raw: String?): AppBrandingPatch {
        if (raw.isNullOrBlank()) return AppBrandingPatch()
        return runCatching {
            val o = JSONObject(raw)
            fun optNonBlank(key: String): String? =
                if (o.has(key) && !o.isNull(key)) o.optString(key).takeIf { it.isNotBlank() } else null
            AppBrandingPatch(
                appNameEn = optNonBlank("appNameEn"),
                appNameBn = optNonBlank("appNameBn"),
                taglineEn = optNonBlank("taglineEn"),
                taglineBn = optNonBlank("taglineBn"),
                disclaimerEn = optNonBlank("disclaimerEn"),
                disclaimerBn = optNonBlank("disclaimerBn"),
                primarySourceUrl = optNonBlank("primarySourceUrl"),
                sourceDataDescBn = optNonBlank("sourceDataDescBn"),
                sourceDataDescEn = optNonBlank("sourceDataDescEn"),
                sourceDataRefBn = optNonBlank("sourceDataRefBn"),
                sourceDataRefEn = optNonBlank("sourceDataRefEn"),
                customAppLogoPath = optNonBlank("customAppLogoPath"),
                customGovtSealPath = optNonBlank("customGovtSealPath"),
                banglaFontKey = optNonBlank("banglaFontKey"),
                englishFontKey = optNonBlank("englishFontKey")
            )
        }.getOrDefault(AppBrandingPatch())
    }

    private fun serializeBrandingPatch(patch: AppBrandingPatch): String =
        JSONObject().apply {
            patch.appNameEn?.let { put("appNameEn", it) }
            patch.appNameBn?.let { put("appNameBn", it) }
            patch.taglineEn?.let { put("taglineEn", it) }
            patch.taglineBn?.let { put("taglineBn", it) }
            patch.disclaimerEn?.let { put("disclaimerEn", it) }
            patch.disclaimerBn?.let { put("disclaimerBn", it) }
            patch.primarySourceUrl?.let { put("primarySourceUrl", it) }
            patch.sourceDataDescBn?.let { put("sourceDataDescBn", it) }
            patch.sourceDataDescEn?.let { put("sourceDataDescEn", it) }
            patch.sourceDataRefBn?.let { put("sourceDataRefBn", it) }
            patch.sourceDataRefEn?.let { put("sourceDataRefEn", it) }
            patch.customAppLogoPath?.let { put("customAppLogoPath", it) }
            patch.customGovtSealPath?.let { put("customGovtSealPath", it) }
            patch.banglaFontKey?.let { put("banglaFontKey", it) }
            patch.englishFontKey?.let { put("englishFontKey", it) }
        }.toString()

    private fun parseAdminUnitPatch(raw: String?): AdminUnitPatch {
        if (raw.isNullOrBlank()) return AdminUnitPatch()
        return runCatching {
            val root = JSONObject(raw)
            val divArr = root.optJSONArray("addedDivisions") ?: JSONArray()
            val divisions = buildList {
                for (i in 0 until divArr.length()) {
                    val o = divArr.getJSONObject(i)
                    add(BdDivisionAdmin(o.getString("id"), o.getString("nameEn"), o.getString("nameBn"), emptyList()))
                }
            }
            val distObj = root.optJSONObject("addedDistricts") ?: JSONObject()
            val districtsMap = mutableMapOf<String, List<BdDistrictAdmin>>()
            distObj.keys().forEach { divId ->
                val arr = distObj.getJSONArray(divId)
                districtsMap[divId] = buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(BdDistrictAdmin(o.getString("id"), o.getString("nameEn"), o.getString("nameBn"), emptyList()))
                    }
                }
            }
            val upzObj = root.optJSONObject("addedUpazilas") ?: JSONObject()
            val upazilasMap = mutableMapOf<String, List<BdUpazilaAdmin>>()
            upzObj.keys().forEach { distId ->
                val arr = upzObj.getJSONArray(distId)
                upazilasMap[distId] = buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(BdUpazilaAdmin(o.getString("id"), o.getString("nameEn"), o.getString("nameBn"), emptyList(), o.optString("url", "")))
                    }
                }
            }
            val unionObj = root.optJSONObject("addedUnions") ?: JSONObject()
            val unionsMap = mutableMapOf<String, List<String>>()
            unionObj.keys().forEach { upzId ->
                val arr = unionObj.getJSONArray(upzId)
                unionsMap[upzId] = buildList {
                    for (i in 0 until arr.length()) add(arr.getString(i))
                }
            }
            val overridesObj = root.optJSONObject("upazilaOverrides") ?: JSONObject()
            val overridesMap = mutableMapOf<String, BdUpazilaAdmin>()
            overridesObj.keys().forEach { upzId ->
                val o = overridesObj.getJSONObject(upzId)
                val uArr = o.optJSONArray("unions") ?: JSONArray()
                val unions = buildList {
                    for (i in 0 until uArr.length()) add(uArr.getString(i))
                }
                overridesMap[upzId] = BdUpazilaAdmin(
                    id = o.optString("id", upzId),
                    nameEn = o.optString("nameEn", ""),
                    nameBn = o.optString("nameBn", ""),
                    unions = unions,
                    url = o.optString("url", "")
                )
            }
            AdminUnitPatch(divisions, districtsMap, upazilasMap, unionsMap, overridesMap)
        }.getOrDefault(AdminUnitPatch())
    }

    private fun serializeAdminUnitPatch(patch: AdminUnitPatch): String {
        val root = JSONObject()
        val divArr = JSONArray()
        patch.addedDivisions.forEach { d ->
            divArr.put(JSONObject().apply {
                put("id", d.id)
                put("nameEn", d.nameEn)
                put("nameBn", d.nameBn)
            })
        }
        root.put("addedDivisions", divArr)

        val distObj = JSONObject()
        patch.addedDistricts.forEach { (divId, list) ->
            val arr = JSONArray()
            list.forEach { d ->
                arr.put(JSONObject().apply {
                    put("id", d.id)
                    put("nameEn", d.nameEn)
                    put("nameBn", d.nameBn)
                })
            }
            distObj.put(divId, arr)
        }
        root.put("addedDistricts", distObj)

        val upzObj = JSONObject()
        patch.addedUpazilas.forEach { (distId, list) ->
            val arr = JSONArray()
            list.forEach { u ->
                arr.put(JSONObject().apply {
                    put("id", u.id)
                    put("nameEn", u.nameEn)
                    put("nameBn", u.nameBn)
                    if (u.url.isNotBlank()) put("url", u.url)
                })
            }
            upzObj.put(distId, arr)
        }
        root.put("addedUpazilas", upzObj)

        val unionObj = JSONObject()
        patch.addedUnions.forEach { (upzId, list) ->
            unionObj.put(upzId, JSONArray(list))
        }
        root.put("addedUnions", unionObj)

        val overridesObj = JSONObject()
        patch.upazilaOverrides.forEach { (upzId, u) ->
            overridesObj.put(upzId, JSONObject().apply {
                put("id", u.id)
                put("nameEn", u.nameEn)
                put("nameBn", u.nameBn)
                put("url", u.url)
                put("unions", JSONArray(u.unions))
            })
        }
        root.put("upazilaOverrides", overridesObj)
        return root.toString()
    }

    private fun parseCitizenServices(raw: String?): List<CitizenServiceItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        CitizenServiceItem(
                            id = o.getString("id"),
                            categoryId = o.getString("categoryId"),
                            categoryBn = o.optString("categoryBn", ""),
                            categoryEn = o.optString("categoryEn", ""),
                            nameBn = o.getString("nameBn"),
                            nameEn = o.getString("nameEn"),
                            departmentBn = o.optString("departmentBn", ""),
                            departmentEn = o.optString("departmentEn", ""),
                            url = o.getString("url"),
                            hotline = o.optString("hotline", ""),
                            buttonLabelBn = o.optString("buttonLabelBn", ""),
                            buttonLabelEn = o.optString("buttonLabelEn", ""),
                            orderIndex = o.optInt("orderIndex", i)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeCitizenServices(list: List<CitizenServiceItem>): String {
        val arr = JSONArray()
        list.forEach { s ->
            arr.put(JSONObject().apply {
                put("id", s.id)
                put("categoryId", s.categoryId)
                put("categoryBn", s.categoryBn)
                put("categoryEn", s.categoryEn)
                put("nameBn", s.nameBn)
                put("nameEn", s.nameEn)
                put("departmentBn", s.departmentBn)
                put("departmentEn", s.departmentEn)
                put("url", s.url)
                put("hotline", s.hotline)
                put("buttonLabelBn", s.buttonLabelBn)
                put("buttonLabelEn", s.buttonLabelEn)
                put("orderIndex", s.orderIndex)
            })
        }
        return arr.toString()
    }

    private fun parseCitizenCategories(raw: String?): List<CitizenServiceCategory> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        CitizenServiceCategory(
                            id = o.getString("id"),
                            categoryBn = o.getString("categoryBn"),
                            categoryEn = o.getString("categoryEn"),
                            urgent = o.optBoolean("urgent", false),
                            orderIndex = o.optInt("orderIndex", i),
                            services = emptyList()
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeCitizenCategories(list: List<CitizenServiceCategory>): String {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(JSONObject().apply {
                put("id", c.id)
                put("categoryBn", c.categoryBn)
                put("categoryEn", c.categoryEn)
                put("urgent", c.urgent)
                put("orderIndex", c.orderIndex)
            })
        }
        return arr.toString()
    }

    private fun parseForces(raw: String?): List<ForceAgencyItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        ForceAgencyItem(
                            id = o.getInt("id"),
                            categoryBn = o.optString("categoryBn", ""),
                            categoryEn = o.optString("categoryEn", ""),
                            nameBn = o.getString("nameBn"),
                            nameEn = o.getString("nameEn"),
                            summaryBn = o.optString("summaryBn", ""),
                            summaryEn = o.optString("summaryEn", ""),
                            website = o.getString("website"),
                            logoUrl = o.optString("logoUrl", ""),
                            cardImageUrl = o.optString("cardImageUrl", ""),
                            buttonLabelBn = o.optString("buttonLabelBn", ""),
                            buttonLabelEn = o.optString("buttonLabelEn", ""),
                            orderIndex = o.optInt("orderIndex", i)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeForces(list: List<ForceAgencyItem>): String {
        val arr = JSONArray()
        list.forEach { f ->
            arr.put(JSONObject().apply {
                put("id", f.id)
                put("categoryBn", f.categoryBn)
                put("categoryEn", f.categoryEn)
                put("nameBn", f.nameBn)
                put("nameEn", f.nameEn)
                put("summaryBn", f.summaryBn)
                put("summaryEn", f.summaryEn)
                put("website", f.website)
                put("logoUrl", f.logoUrl)
                put("cardImageUrl", f.cardImageUrl)
                put("buttonLabelBn", f.buttonLabelBn)
                put("buttonLabelEn", f.buttonLabelEn)
                put("orderIndex", f.orderIndex)
            })
        }
        return arr.toString()
    }

    private fun parseMinistries(raw: String?): List<MinistryDirectoryItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        MinistryDirectoryItem(
                            id = o.getString("id"),
                            nameBn = o.getString("nameBn"),
                            nameEn = o.getString("nameEn"),
                            url = o.getString("url"),
                            orderIndex = o.optInt("orderIndex", i)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeMinistries(list: List<MinistryDirectoryItem>): String {
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(JSONObject().apply {
                put("id", m.id)
                put("nameBn", m.nameBn)
                put("nameEn", m.nameEn)
                put("url", m.url)
                put("orderIndex", m.orderIndex)
            })
        }
        return arr.toString()
    }

    private fun parseMinistryGroups(raw: String?): List<MinistryDepartmentGroup> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val mBn = o.getString("ministryBn")
                    val mEn = o.getString("ministryEn")
                    val deptsArr = o.optJSONArray("departments") ?: JSONArray()
                    val depts = buildList {
                        for (j in 0 until deptsArr.length()) {
                            val d = deptsArr.getJSONObject(j)
                            add(
                                DepartmentUnit(
                                    id = d.getString("id"),
                                    parentMinistryBn = mBn,
                                    parentMinistryEn = mEn,
                                    nameBn = d.getString("nameBn"),
                                    nameEn = d.getString("nameEn"),
                                    url = d.getString("url")
                                )
                            )
                        }
                    }
                    add(
                        MinistryDepartmentGroup(
                            id = o.getString("id"),
                            ministryBn = mBn,
                            ministryEn = mEn,
                            url = o.getString("url"),
                            departments = depts,
                            orderIndex = o.optInt("orderIndex", i)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeMinistryGroups(list: List<MinistryDepartmentGroup>): String {
        val arr = JSONArray()
        list.forEach { g ->
            val dArr = JSONArray()
            g.departments.forEach { d ->
                dArr.put(JSONObject().apply {
                    put("id", d.id)
                    put("nameBn", d.nameBn)
                    put("nameEn", d.nameEn)
                    put("url", d.url)
                })
            }
            arr.put(JSONObject().apply {
                put("id", g.id)
                put("ministryBn", g.ministryBn)
                put("ministryEn", g.ministryEn)
                put("url", g.url)
                put("departments", dArr)
                put("orderIndex", g.orderIndex)
            })
        }
        return arr.toString()
    }

    private fun parseOrderPatch(raw: String?): AdminOrderPatch {
        if (raw.isNullOrBlank()) return AdminOrderPatch()
        return runCatching {
            val o = JSONObject(raw)
            fun strList(key: String): List<String> {
                val arr = o.optJSONArray(key) ?: return emptyList()
                return buildList { for (i in 0 until arr.length()) add(arr.getString(i)) }
            }
            fun intList(key: String): List<Int> {
                val arr = o.optJSONArray(key) ?: return emptyList()
                return buildList { for (i in 0 until arr.length()) add(arr.getInt(i)) }
            }
            AdminOrderPatch(
                categoryOrder = strList("categoryOrder"),
                websiteOrder = strList("websiteOrder"),
                citizenCategoryOrder = strList("citizenCategoryOrder"),
                citizenServiceOrder = strList("citizenServiceOrder"),
                forceOrder = intList("forceOrder"),
                ministryOrder = strList("ministryOrder")
            )
        }.getOrDefault(AdminOrderPatch())
    }

    private fun serializeOrderPatch(patch: AdminOrderPatch): String =
        JSONObject().apply {
            put("categoryOrder", JSONArray(patch.categoryOrder))
            put("websiteOrder", JSONArray(patch.websiteOrder))
            put("citizenCategoryOrder", JSONArray(patch.citizenCategoryOrder))
            put("citizenServiceOrder", JSONArray(patch.citizenServiceOrder))
            put("forceOrder", JSONArray(patch.forceOrder))
            put("ministryOrder", JSONArray(patch.ministryOrder))
        }.toString()

    private fun parseStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val value = arr.optString(i).trim()
                    if (value.isNotEmpty()) add(value)
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeStringList(list: List<String>): String =
        JSONArray().apply { list.forEach { put(it) } }.toString()

    companion object {
        const val MAX_RECENT_SEARCHES = 10
        const val DEFAULT_ADMIN_USER_ID = "GOVBDFINDERADMIN"
        private const val DEFAULT_ADMIN_SALT = "govbd_default_salt_v1"
        private val DEFAULT_ADMIN_PASS_HASH: String = run {
            val defaultSecret = String(charArrayOf('1', '2', '3', '4', '5', '6'))
            val bytes = MessageDigest.getInstance("SHA-256")
                .digest("$DEFAULT_ADMIN_SALT:$defaultSecret".toByteArray(Charsets.UTF_8))
            bytes.joinToString("") { "%02x".format(it) }
        }
    }
}
