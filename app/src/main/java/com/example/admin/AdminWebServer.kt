package com.example.admin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.example.R
import com.example.data.PreferencesRepository
import com.example.model.AdminDeleteKeys
import com.example.model.BdDistrictAdmin
import com.example.model.BdDivisionAdmin
import com.example.model.BdUpazilaAdmin
import com.example.model.CitizenServiceCategory
import com.example.model.CitizenServiceItem
import com.example.model.CustomSearchSuggestion
import com.example.model.DepartmentUnit
import com.example.model.ForceAgencyItem
import com.example.model.GovCategory
import com.example.model.GovWebsite
import com.example.model.HelplineFilter
import com.example.model.HelplineItem
import com.example.model.MinistryDepartmentGroup
import com.example.model.MinistryDirectoryItem
import com.example.ui.GovBdUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketTimeoutException
import java.security.SecureRandom
import java.util.concurrent.ConcurrentHashMap

class AdminWebServer(
    private val context: Context,
    private val preferencesRepository: PreferencesRepository,
    private val stateProvider: () -> GovBdUiState,
    private val onStateMutated: () -> Unit = {}
) {
    private var scope: CoroutineScope? = null
    private var serverSocket: ServerSocket? = null
    private var acceptJob: Job? = null
    private val activeTokens = ConcurrentHashMap<String, Long>()
    private val random = SecureRandom()

    @Volatile
    var actualPort: Int = 0
        private set

    val isRunning: Boolean
        get() = serverSocket?.isClosed == false && actualPort > 0

    fun start(preferredPort: Int = 8080): Boolean {
        if (isRunning) return true
        val socket = openAvailableSocket(preferredPort) ?: return false
        serverSocket = socket
        actualPort = socket.localPort
        val exceptionHandler = CoroutineExceptionHandler { _, _ -> }
        val serverScope = CoroutineScope(SupervisorJob() + Dispatchers.IO + exceptionHandler)
        scope = serverScope
        acceptJob = serverScope.launch {
            while (!socket.isClosed) {
                val client = runCatching { socket.accept() }.getOrNull() ?: break
                serverScope.launch { handleClient(client) }
            }
        }
        return true
    }

    fun stop() {
        actualPort = 0
        runCatching { serverSocket?.close() }
        serverSocket = null
        acceptJob?.cancel()
        acceptJob = null
        scope?.cancel()
        scope = null
        activeTokens.clear()
    }

    fun getLocalUrls(): Pair<String, String> {
        val port = if (actualPort > 0) actualPort else 8080
        val lanIp = detectLanIpv4Address()
        val lanUrl = if (lanIp != null) "http://$lanIp:$port" else "http://127.0.0.1:$port"
        val loopbackUrl = "http://127.0.0.1:$port"
        return lanUrl to loopbackUrl
    }

    private fun openAvailableSocket(preferredPort: Int): ServerSocket? {
        if (preferredPort == 0) {
            return runCatching {
                ServerSocket(0, 50, InetAddress.getByName("0.0.0.0"))
            }.getOrNull()
        }
        for (port in preferredPort..(preferredPort + 19)) {
            val s = runCatching {
                ServerSocket(port, 50, InetAddress.getByName("0.0.0.0"))
            }.getOrNull()
            if (s != null) return s
        }
        return runCatching {
            ServerSocket(0, 50, InetAddress.getByName("0.0.0.0"))
        }.getOrNull()
    }

    private fun detectLanIpv4Address(): String? = runCatching {
        val interfaces = NetworkInterface.getNetworkInterfaces() ?: return null
        val candidates = mutableListOf<String>()
        while (interfaces.hasMoreElements()) {
            val nif = interfaces.nextElement()
            if (!nif.isUp || nif.isLoopback || nif.isVirtual) continue
            val addrs = nif.inetAddresses
            while (addrs.hasMoreElements()) {
                val addr = addrs.nextElement()
                if (addr is Inet4Address && !addr.isLoopbackAddress && addr.isSiteLocalAddress) {
                    val host = addr.hostAddress ?: continue
                    candidates.add(host)
                }
            }
        }
        candidates.firstOrNull { !it.startsWith("10.0.2.") } ?: candidates.firstOrNull()
    }.getOrNull()

    private fun handleClient(socket: Socket) {
        try {
            socket.use { client ->
                client.soTimeout = 15_000
                val input = BufferedInputStream(client.getInputStream())
                val req = readHttpRequest(input) ?: return

            if (req.method == "OPTIONS") {
                writeResponse(client, 204, "text/plain", ByteArray(0))
                return
            }

            val path = req.path.substringBefore("?")

            // Public static routes
            if (req.method == "GET" && path in setOf("/", "/index.html", "/admin", "/portal", "/smart-seba-admin")) {
                writeResponse(client, 200, "text/html; charset=utf-8", DASHBOARD_HTML.toByteArray(Charsets.UTF_8))
                return
            }
            if (req.method == "GET" && (path == "/cloud" || path == "/cloud-admin")) {
                val htmlBytes = readCloudPortalAsset()
                if (htmlBytes != null) {
                    writeResponse(client, 200, "text/html; charset=utf-8", htmlBytes)
                } else {
                    writeJsonError(client, 404, "Cloud admin portal asset missing")
                }
                return
            }
            if (req.method == "GET" && path == "/api/download-cloud-portal") {
                val htmlBytes = readCloudPortalAsset()
                if (htmlBytes != null) {
                    writeResponse(
                        client,
                        200,
                        "text/html; charset=utf-8",
                        htmlBytes,
                        mapOf("Content-Disposition" to "attachment; filename=\"SmartSebaBD-Cloud-Admin.html\"")
                    )
                } else {
                    writeJsonError(client, 404, "Cloud admin portal asset missing")
                }
                return
            }
            if (req.method == "GET" && (path == "/assets/app-logo.png" || path == "/favicon.ico")) {
                val bytes = readLogoPngBytes(stateProvider().brandingPatch.customAppLogoPath, R.drawable.ic_govbd_app_logo)
                writeResponse(client, 200, "image/png", bytes)
                return
            }
            if (req.method == "GET" && path == "/assets/govt-seal.png") {
                val bytes = readLogoPngBytes(stateProvider().brandingPatch.customGovtSealPath, R.drawable.ic_bd_govt_seal)
                writeResponse(client, 200, "image/png", bytes)
                return
            }
            if (req.method == "GET" && path == "/api/health") {
                val payload = JSONObject()
                    .put("ok", true)
                    .put("port", actualPort)
                    .put("routes", JSONArray(listOf("/", "/admin", "/portal", "/smart-seba-admin", "/cloud")))
                    .toString()
                writeResponse(client, 200, "application/json; charset=utf-8", payload.toByteArray(Charsets.UTF_8))
                return
            }
            if (req.method == "GET" && path.startsWith("/uploads/")) {
                val fileName = path.removePrefix("/uploads/").substringAfterLast('/')
                val file = File(File(context.filesDir, "admin_uploads"), fileName)
                if (file.exists() && file.isFile) {
                    val mime = when {
                        fileName.endsWith(".jpg", true) || fileName.endsWith(".jpeg", true) -> "image/jpeg"
                        fileName.endsWith(".webp", true) -> "image/webp"
                        else -> "image/png"
                    }
                    writeResponse(client, 200, mime, file.readBytes())
                } else {
                    writeJsonError(client, 404, "File not found")
                }
                return
            }

            // Auth routes
            if (req.method == "POST" && path == "/api/login") {
                val body = runCatching { JSONObject(req.body) }.getOrNull()
                val userId = body?.optString("userId", "")?.trim().orEmpty()
                val password = body?.optString("password", "").orEmpty()
                val ok = runBlocking { preferencesRepository.verifyAdminLogin(userId, password) }
                if (!ok) {
                    writeJsonError(client, 401, "Invalid user ID or password")
                    return
                }
                val token = generateToken()
                activeTokens[token] = System.currentTimeMillis()
                val resp = JSONObject().put("ok", true).put("token", token).put("userId", userId)
                writeJsonOk(client, resp)
                return
            }

            // Protected API routes
            val token = extractToken(req.headers)
            if (token == null || !activeTokens.containsKey(token)) {
                writeJsonError(client, 401, "Unauthorized")
                return
            }

            if (req.method == "POST" && path == "/api/logout") {
                activeTokens.remove(token)
                writeJsonOk(client, JSONObject().put("ok", true))
                return
            }

            runCatching {
                when {
                    req.method == "GET" && path == "/api/state" -> {
                        writeJsonOk(client, buildStateJson(stateProvider()))
                    }
                    req.method == "GET" && path == "/api/backup/export" -> {
                        val json = runBlocking { preferencesRepository.exportAdminBackupJson() }
                        writeResponse(
                            client,
                            200,
                            "application/json; charset=utf-8",
                            json.toByteArray(Charsets.UTF_8)
                        )
                    }
                    req.method == "POST" && path == "/api/backup/import" -> {
                        val body = JSONObject(req.body)
                        val rawJson = body.optString("json", req.body)
                        val ok = runBlocking { preferencesRepository.importAdminBackupJson(rawJson) }
                        if (ok) {
                            onStateMutated()
                            writeJsonOk(client, JSONObject().put("ok", true))
                        } else {
                            writeJsonError(client, 400, "Invalid backup JSON")
                        }
                    }
                    req.method == "POST" && path == "/api/reset" -> {
                        runBlocking { preferencesRepository.resetAllAdminCustomizations() }
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/branding" -> {
                        handleSaveBranding(JSONObject(req.body))
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/upload-image" -> {
                        val pathSaved = handleUploadImage(JSONObject(req.body))
                        if (pathSaved != null) {
                            onStateMutated()
                            writeJsonOk(client, JSONObject().put("ok", true).put("path", pathSaved))
                        } else {
                            writeJsonError(client, 400, "Invalid image data")
                        }
                    }
                    req.method == "POST" && path == "/api/logo/reset" -> {
                        val target = JSONObject(req.body).optString("target", "app")
                        runBlocking {
                            preferencesRepository.updateAppBrandingPatch { cur ->
                                if (target == "seal") cur.copy(customGovtSealPath = null)
                                else cur.copy(customAppLogoPath = null)
                            }
                        }
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/citizen-category/save" -> {
                        handleSaveCitizenCategory(JSONObject(req.body))
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/citizen-category/delete" -> {
                        val id = JSONObject(req.body).getString("id")
                        runBlocking { preferencesRepository.markEntityDeleted(AdminDeleteKeys.citizenCategory(id)) }
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/citizen-service/save" -> {
                        handleSaveCitizenService(JSONObject(req.body))
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/citizen-service/delete" -> {
                        val id = JSONObject(req.body).getString("id")
                        runBlocking { preferencesRepository.markEntityDeleted(AdminDeleteKeys.citizenService(id)) }
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/category/save" -> {
                        handleSaveGovCategory(JSONObject(req.body))
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/category/delete" -> {
                        val id = JSONObject(req.body).getString("id")
                        runBlocking { preferencesRepository.markEntityDeleted(AdminDeleteKeys.category(id)) }
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/website/save" -> {
                        handleSaveWebsite(JSONObject(req.body))
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/website/delete" -> {
                        val id = JSONObject(req.body).getString("id")
                        runBlocking { preferencesRepository.markEntityDeleted(AdminDeleteKeys.website(id)) }
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/force/save" -> {
                        handleSaveForce(JSONObject(req.body))
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/force/delete" -> {
                        val id = JSONObject(req.body).getInt("id")
                        runBlocking { preferencesRepository.markEntityDeleted(AdminDeleteKeys.force(id)) }
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/ministry/save" -> {
                        handleSaveMinistry(JSONObject(req.body))
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/ministry/delete" -> {
                        val id = JSONObject(req.body).getString("id")
                        runBlocking { preferencesRepository.markEntityDeleted(AdminDeleteKeys.ministry(id)) }
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/ministry-group/save" -> {
                        handleSaveMinistryGroup(JSONObject(req.body))
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/ministry-group/delete" -> {
                        val id = JSONObject(req.body).getString("id")
                        runBlocking { preferencesRepository.markEntityDeleted(AdminDeleteKeys.ministryGroup(id)) }
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/admin-unit/save" -> {
                        handleSaveAdminUnit(JSONObject(req.body))
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/admin-unit/delete" -> {
                        val key = JSONObject(req.body).getString("deleteKey")
                        runBlocking { preferencesRepository.markEntityDeleted(key) }
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/helpline/save" -> {
                        handleSaveHelpline(JSONObject(req.body))
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/helpline/delete" -> {
                        val number = JSONObject(req.body).getString("number")
                        runBlocking { preferencesRepository.markEntityDeleted(AdminDeleteKeys.helpline(number)) }
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/suggestion/save" -> {
                        handleSaveSuggestion(JSONObject(req.body))
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/suggestion/delete" -> {
                        val id = JSONObject(req.body).getString("id")
                        runBlocking { preferencesRepository.markEntityDeleted(AdminDeleteKeys.suggestion(id)) }
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/reorder" -> {
                        handleReorder(JSONObject(req.body))
                        onStateMutated()
                        writeJsonOk(client, JSONObject().put("ok", true))
                    }
                    req.method == "POST" && path == "/api/credentials" -> {
                        val o = JSONObject(req.body)
                        val curPass = o.getString("currentPassword")
                        val newUser = o.getString("newUserId")
                        val newPass = o.getString("newPassword")
                        val ok = runBlocking { preferencesRepository.updateAdminCredentials(curPass, newUser, newPass) }
                        if (ok) writeJsonOk(client, JSONObject().put("ok", true))
                        else writeJsonError(client, 400, "Credential update failed (check current password & min 4 char password)")
                    }
                    else -> writeJsonError(client, 404, "Endpoint not found")
                }
            }.onFailure { err ->
                runCatching {
                    if (!client.isClosed) {
                        writeJsonError(client, 400, err.localizedMessage ?: "Bad request")
                    }
                }
            }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            // Client timed out or closed connection early; safe to ignore
        } catch (_: Throwable) {
            // Isolate unexpected client handling failures from crashing the app
        }
    }

    private fun handleSaveBranding(o: JSONObject) {
        fun clean(key: String): String? = o.optString(key, "").trim().takeIf { it.isNotBlank() }
        val newBnFont = clean("banglaFontKey")
        val newEnFont = clean("englishFontKey")
        runBlocking {
            preferencesRepository.updateAppBrandingPatch { cur ->
                cur.copy(
                    appNameEn = clean("appNameEn") ?: cur.appNameEn,
                    appNameBn = clean("appNameBn") ?: cur.appNameBn,
                    taglineEn = clean("taglineEn") ?: cur.taglineEn,
                    taglineBn = clean("taglineBn") ?: cur.taglineBn,
                    disclaimerEn = clean("disclaimerEn") ?: cur.disclaimerEn,
                    disclaimerBn = clean("disclaimerBn") ?: cur.disclaimerBn,
                    primarySourceUrl = clean("primarySourceUrl") ?: cur.primarySourceUrl,
                    sourceDataDescBn = clean("sourceDataDescBn") ?: cur.sourceDataDescBn,
                    sourceDataDescEn = clean("sourceDataDescEn") ?: cur.sourceDataDescEn,
                    sourceDataRefBn = clean("sourceDataRefBn") ?: cur.sourceDataRefBn,
                    sourceDataRefEn = clean("sourceDataRefEn") ?: cur.sourceDataRefEn,
                    banglaFontKey = newBnFont ?: cur.banglaFontKey,
                    englishFontKey = newEnFont ?: cur.englishFontKey
                )
            }
            if (newBnFont != null) preferencesRepository.setSelectedBanglaFont(newBnFont)
            if (newEnFont != null) preferencesRepository.setSelectedEnglishFont(newEnFont)
        }
    }

    private fun handleUploadImage(o: JSONObject): String? {
        val targetType = o.optString("targetType", "app_logo") // app_logo | govt_seal | force_logo | force_card
        val forceId = o.optInt("forceId", -1)
        val rawB64 = o.optString("base64", "")
            .substringAfter("base64,", o.optString("base64", ""))
            .trim()
        if (rawB64.isBlank()) return null

        val bytes = runCatching { Base64.decode(rawB64, Base64.DEFAULT) }.getOrNull() ?: return null
        if (bytes.isEmpty() || bytes.size > 4 * 1024 * 1024) return null

        val dir = File(context.filesDir, "admin_uploads").apply { mkdirs() }
        val ext = o.optString("ext", "png").lowercase().takeIf { it in listOf("png", "jpg", "jpeg", "webp") } ?: "png"
        val fileName = "${targetType}_${System.currentTimeMillis()}.$ext"
        val outFile = File(dir, fileName)
        outFile.writeBytes(bytes)
        val absPath = outFile.absolutePath

        runBlocking {
            when (targetType) {
                "govt_seal" -> preferencesRepository.updateAppBrandingPatch { it.copy(customGovtSealPath = absPath) }
                "app_logo" -> preferencesRepository.updateAppBrandingPatch { it.copy(customAppLogoPath = absPath) }
                "force_logo", "force_card" -> {
                    if (forceId > 0) {
                        val existing = stateProvider().forcesAgencies.firstOrNull { it.id == forceId }
                        if (existing != null) {
                            val updated = if (targetType == "force_logo") {
                                existing.copy(logoUrl = absPath)
                            } else {
                                existing.copy(cardImageUrl = absPath)
                            }
                            preferencesRepository.upsertCustomForce(updated)
                        }
                    }
                }
            }
        }
        return absPath
    }

    private fun handleSaveCitizenCategory(o: JSONObject) {
        val id = o.optString("id", "").trim().ifBlank { "citcat_${System.currentTimeMillis()}" }
        val cat = CitizenServiceCategory(
            id = id,
            categoryBn = o.getString("categoryBn").trim(),
            categoryEn = o.optString("categoryEn", "").trim().ifBlank { o.getString("categoryBn").trim() },
            urgent = o.optBoolean("urgent", false),
            orderIndex = o.optInt("orderIndex", 0)
        )
        runBlocking { preferencesRepository.upsertCustomCitizenCategory(cat) }
    }

    private fun handleSaveCitizenService(o: JSONObject) {
        val id = o.optString("id", "").trim().ifBlank { "citsvc_${System.currentTimeMillis()}" }
        val catId = o.getString("categoryId").trim()
        val state = stateProvider()
        val cat = state.citizenServiceCategories.firstOrNull { it.id == catId }
        val item = CitizenServiceItem(
            id = id,
            categoryId = catId,
            categoryBn = o.optString("categoryBn", cat?.categoryBn ?: "").trim(),
            categoryEn = o.optString("categoryEn", cat?.categoryEn ?: "").trim(),
            nameBn = o.getString("nameBn").trim(),
            nameEn = o.optString("nameEn", "").trim().ifBlank { o.getString("nameBn").trim() },
            departmentBn = o.optString("departmentBn", "").trim(),
            departmentEn = o.optString("departmentEn", "").trim(),
            url = normalizeUrl(o.getString("url")),
            hotline = o.optString("hotline", "").trim(),
            buttonLabelBn = o.optString("buttonLabelBn", "").trim(),
            buttonLabelEn = o.optString("buttonLabelEn", "").trim(),
            orderIndex = o.optInt("orderIndex", 0)
        )
        runBlocking { preferencesRepository.upsertCustomCitizenService(item) }
    }

    private fun handleSaveGovCategory(o: JSONObject) {
        val id = o.optString("id", "").trim().ifBlank { "cat_custom_${System.currentTimeMillis()}" }
        val cat = GovCategory(
            id = id,
            nameEn = o.getString("nameEn").trim(),
            nameBn = o.optString("nameBn", "").trim().ifBlank { o.getString("nameEn").trim() },
            shortDescEn = o.optString("shortDescEn", "Public Services").trim(),
            shortDescBn = o.optString("shortDescBn", "সরকারি সেবা").trim(),
            websites = emptyList(),
            isAmberAccent = o.optBoolean("isAmberAccent", false),
            isOfficeDirectory = o.optBoolean("isOfficeDirectory", true)
        )
        runBlocking { preferencesRepository.upsertCustomCategory(cat) }
    }

    private fun handleSaveWebsite(o: JSONObject) {
        val id = o.optString("id", "").trim().ifBlank { "site_custom_${System.currentTimeMillis()}" }
        val catId = o.getString("categoryId").trim()
        val cat = stateProvider().categories.firstOrNull { it.id == catId }
        val kwRaw = o.optString("keywords", "")
        val keywords = kwRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val site = GovWebsite(
            id = id,
            categoryId = catId,
            categoryNameEn = cat?.nameEn ?: o.optString("categoryNameEn", "Directory"),
            categoryNameBn = cat?.nameBn ?: o.optString("categoryNameBn", "দপ্তরসমূহ"),
            titleEn = o.getString("titleEn").trim(),
            titleBn = o.optString("titleBn", "").trim().ifBlank { o.getString("titleEn").trim() },
            description = o.optString("description", o.getString("titleEn")).trim(),
            descriptionBn = o.optString("descriptionBn", o.optString("titleBn", o.getString("titleEn"))).trim(),
            url = normalizeUrl(o.getString("url")),
            keywords = keywords,
            popular = o.optBoolean("popular", false),
            hasOwnLogo = false,
            logoType = "bd_govt_logo",
            badgeText = o.optString("badgeText", "Official"),
            badgeTextBn = o.optString("badgeTextBn", "দপ্তর"),
            authorityLabel = cat?.nameEn ?: "Public Portal",
            authorityLabelBn = cat?.nameBn ?: "সরকারি পোর্টাল"
        )
        runBlocking { preferencesRepository.upsertCustomWebsite(site) }
    }

    private fun handleSaveForce(o: JSONObject) {
        val state = stateProvider()
        val providedId = o.optInt("id", 0)
        val id = if (providedId > 0) providedId else ((state.forcesAgencies.maxOfOrNull { it.id } ?: 25) + 1)
        val existing = state.forcesAgencies.firstOrNull { it.id == id }
        val item = ForceAgencyItem(
            id = id,
            categoryBn = o.optString("categoryBn", existing?.categoryBn ?: "জাতীয় নিরাপত্তা ও সেবা").trim(),
            categoryEn = o.optString("categoryEn", existing?.categoryEn ?: "Security & Public Agency").trim(),
            nameBn = o.getString("nameBn").trim(),
            nameEn = o.optString("nameEn", "").trim().ifBlank { o.getString("nameBn").trim() },
            summaryBn = o.optString("summaryBn", existing?.summaryBn ?: "").trim(),
            summaryEn = o.optString("summaryEn", existing?.summaryEn ?: "").trim(),
            website = normalizeUrl(o.getString("website")),
            logoUrl = o.optString("logoUrl", existing?.logoUrl ?: "").trim(),
            cardImageUrl = o.optString("cardImageUrl", existing?.cardImageUrl ?: "").trim(),
            buttonLabelBn = o.optString("buttonLabelBn", existing?.buttonLabelBn ?: "").trim(),
            buttonLabelEn = o.optString("buttonLabelEn", existing?.buttonLabelEn ?: "").trim(),
            orderIndex = o.optInt("orderIndex", existing?.orderIndex ?: id)
        )
        runBlocking { preferencesRepository.upsertCustomForce(item) }
    }

    private fun handleSaveMinistry(o: JSONObject) {
        val id = o.optString("id", "").trim().ifBlank { "min_custom_${System.currentTimeMillis()}" }
        val item = MinistryDirectoryItem(
            id = id,
            nameBn = o.getString("nameBn").trim(),
            nameEn = o.optString("nameEn", "").trim().ifBlank { o.getString("nameBn").trim() },
            url = normalizeUrl(o.getString("url")),
            orderIndex = o.optInt("orderIndex", 0)
        )
        runBlocking { preferencesRepository.upsertCustomMinistry(item) }
    }

    private fun handleSaveMinistryGroup(o: JSONObject) {
        val id = o.optString("id", "").trim().ifBlank { "mgroup_custom_${System.currentTimeMillis()}" }
        val mBn = o.getString("ministryBn").trim()
        val mEn = o.optString("ministryEn", "").trim().ifBlank { mBn }
        val deptsArr = o.optJSONArray("departments") ?: JSONArray()
        val depts = buildList {
            for (i in 0 until deptsArr.length()) {
                val d = deptsArr.getJSONObject(i)
                add(
                    DepartmentUnit(
                        id = d.optString("id", "").ifBlank { "${id}_d_$i" },
                        parentMinistryBn = mBn,
                        parentMinistryEn = mEn,
                        nameBn = d.getString("nameBn").trim(),
                        nameEn = d.optString("nameEn", "").trim().ifBlank { d.getString("nameBn").trim() },
                        url = normalizeUrl(d.getString("url"))
                    )
                )
            }
        }
        val group = MinistryDepartmentGroup(
            id = id,
            ministryBn = mBn,
            ministryEn = mEn,
            url = normalizeUrl(o.getString("url")),
            departments = depts,
            orderIndex = o.optInt("orderIndex", 0)
        )
        runBlocking { preferencesRepository.upsertCustomMinistryGroup(group) }
    }

    private fun handleSaveAdminUnit(o: JSONObject) {
        when (o.getString("type")) {
            "division" -> {
                val id = o.optString("id", "").ifBlank { "div_custom_${System.currentTimeMillis()}" }
                runBlocking {
                    preferencesRepository.addBdDivision(
                        BdDivisionAdmin(id, o.getString("nameEn").trim(), o.getString("nameBn").trim(), emptyList())
                    )
                }
            }
            "district" -> {
                val id = o.optString("id", "").ifBlank { "dist_bd_custom_${System.currentTimeMillis()}" }
                runBlocking {
                    preferencesRepository.addBdDistrict(
                        o.getString("divisionId").trim(),
                        BdDistrictAdmin(id, o.getString("nameEn").trim(), o.getString("nameBn").trim(), emptyList())
                    )
                }
            }
            "upazila_add" -> {
                val id = o.optString("id", "").ifBlank { "upz_custom_${System.currentTimeMillis()}" }
                val rawUrl = o.optString("url", "").trim()
                val url = if (rawUrl.isBlank()) "" else normalizeUrl(rawUrl)
                runBlocking {
                    preferencesRepository.addBdUpazila(
                        o.getString("districtId").trim(),
                        BdUpazilaAdmin(id, o.getString("nameEn").trim(), o.getString("nameBn").trim(), emptyList(), url)
                    )
                }
            }
            "upazila_update" -> {
                val districtId = o.getString("districtId").trim()
                val upazilaId = o.getString("upazilaId").trim()
                val existing = stateProvider().bdAdminDirectory
                    ?.divisions
                    ?.flatMap { it.districts }
                    ?.firstOrNull { it.id == districtId }
                    ?.upazilas
                    ?.firstOrNull { it.id == upazilaId }
                val rawUrl = o.optString("url", existing?.url ?: "").trim()
                val url = if (rawUrl.isBlank()) "" else normalizeUrl(rawUrl)
                val updated = BdUpazilaAdmin(
                    id = upazilaId,
                    nameEn = o.optString("nameEn", existing?.nameEn ?: "").trim(),
                    nameBn = o.optString("nameBn", existing?.nameBn ?: "").trim(),
                    unions = existing?.unions ?: emptyList(),
                    url = url
                )
                runBlocking { preferencesRepository.updateBdUpazila(districtId, updated) }
            }
            "union" -> {
                runBlocking {
                    preferencesRepository.addBdUnion(o.getString("upazilaId").trim(), o.getString("unionName").trim())
                }
            }
        }
    }

    private fun handleSaveHelpline(o: JSONObject) {
        val number = o.getString("number").trim()
        val filter = runCatching { HelplineFilter.valueOf(o.optString("filterGroup", "CITIZEN_INFO")) }
            .getOrDefault(HelplineFilter.CITIZEN_INFO)
        val item = HelplineItem(
            number = number,
            titleBn = o.optString("titleBn", "").trim().ifBlank { o.getString("titleEn").trim() },
            titleEn = o.getString("titleEn").trim(),
            ministryBn = o.optString("ministryBn", "সরকারি সেবা").trim(),
            ministryEn = o.optString("ministryEn", "Public Service").trim(),
            descriptionBn = o.optString("descriptionBn", "").trim(),
            descriptionEn = o.optString("descriptionEn", "").trim(),
            badgeLeftBn = o.optString("ministryBn", "সরকারি সেবা").trim(),
            badgeLeftEn = o.optString("ministryEn", "Public Service").trim(),
            badgeRightBn = "হেল্পলাইন",
            badgeRightEn = "Helpline",
            footerInfoBn = "যোগাযোগ নম্বর: $number",
            footerInfoEn = "Support Helpline: $number",
            ctaBn = "কল করুন $number",
            ctaEn = "Call $number",
            filterGroup = filter,
            keywords = listOf(number, o.getString("titleEn").lowercase(), o.optString("titleBn", ""))
        )
        runBlocking { preferencesRepository.upsertCustomHelpline(item) }
    }

    private fun handleSaveSuggestion(o: JSONObject) {
        val id = o.optString("id", "").trim().ifBlank { "sug_${System.currentTimeMillis()}" }
        val url = normalizeUrl(o.getString("targetUrl"))
        val sug = CustomSearchSuggestion(
            id = id,
            keyword = o.getString("keyword").trim(),
            titleEn = o.getString("titleEn").trim(),
            titleBn = o.optString("titleBn", "").trim().ifBlank { o.getString("titleEn").trim() },
            subtitleEn = o.optString("subtitleEn", url).trim(),
            subtitleBn = o.optString("subtitleBn", url).trim(),
            targetUrl = url,
            badgeEn = o.optString("badgeEn", "Suggested"),
            badgeBn = o.optString("badgeBn", "সাজেশন")
        )
        runBlocking { preferencesRepository.upsertCustomSuggestion(sug) }
    }

    private fun handleReorder(o: JSONObject) {
        val section = o.getString("section")
        val idsArr = o.getJSONArray("ids")
        val strIds = buildList { for (i in 0 until idsArr.length()) add(idsArr.getString(i)) }
        runBlocking {
            preferencesRepository.updateOrderPatch { cur ->
                when (section) {
                    "categories" -> cur.copy(categoryOrder = strIds)
                    "websites" -> cur.copy(websiteOrder = strIds)
                    "citizen_categories" -> cur.copy(citizenCategoryOrder = strIds)
                    "citizen_services" -> cur.copy(citizenServiceOrder = strIds)
                    "forces" -> cur.copy(forceOrder = strIds.mapNotNull { it.toIntOrNull() })
                    "ministries" -> cur.copy(ministryOrder = strIds)
                    else -> cur
                }
            }
        }
    }

    private fun buildStateJson(state: GovBdUiState): JSONObject {
        val root = JSONObject()
        val branding = JSONObject().apply {
            put("appNameEn", state.effectiveAppNameEn)
            put("appNameBn", state.effectiveAppNameBn)
            put("taglineEn", state.effectiveTaglineEn)
            put("taglineBn", state.effectiveTaglineBn)
            put("disclaimerEn", state.appInfo?.disclaimerEn ?: "")
            put("disclaimerBn", state.appInfo?.disclaimerBn ?: "")
            put("primarySourceUrl", state.appInfo?.primarySource ?: "https://bangladesh.gov.bd")
            put("sourceDataDescBn", state.appInfo?.sourceDataDescBn ?: "")
            put("sourceDataDescEn", state.appInfo?.sourceDataDescEn ?: "")
            put("sourceDataRefBn", state.appInfo?.sourceDataRefBn ?: "")
            put("sourceDataRefEn", state.appInfo?.sourceDataRefEn ?: "")
            put("customAppLogoPath", state.brandingPatch.customAppLogoPath ?: "")
            put("customGovtSealPath", state.brandingPatch.customGovtSealPath ?: "")
            put("banglaFontKey", state.effectiveBanglaFontKey)
            put("englishFontKey", state.effectiveEnglishFontKey)
        }
        root.put("branding", branding)
        root.put("adminUserId", state.adminUserId)
        root.put("hasCustomizations", state.hasAdminCustomizations)

        val stats = JSONObject().apply {
            put("portals", state.allEditableWebsites.size)
            put("categories", state.categories.size)
            put("citizenCategories", state.citizenServiceCategories.size)
            put("citizenServices", state.allCitizenServices.size)
            put("forces", state.forcesAgencies.size)
            put("ministries", state.ministriesDirectory.size)
            put("divisions", state.bdAdminDirectory?.totalDivisions ?: 8)
            put("districts", state.bdAdminDirectory?.totalDistricts ?: 64)
            put("upazilas", state.bdAdminDirectory?.totalUpazilas ?: 502)
            put("unionsNational", state.bdAdminDirectory?.totalUnionsNational ?: 4568)
        }
        root.put("stats", stats)

        val citCats = JSONArray()
        state.citizenServiceCategories.forEach { cat ->
            val sArr = JSONArray()
            cat.services.forEach { s ->
                sArr.put(JSONObject().apply {
                    put("id", s.id)
                    put("categoryId", s.categoryId)
                    put("nameBn", s.nameBn)
                    put("nameEn", s.nameEn)
                    put("departmentBn", s.departmentBn)
                    put("departmentEn", s.departmentEn)
                    put("url", s.url)
                    put("hotline", s.hotline)
                    put("buttonLabelBn", s.buttonLabelBn)
                    put("buttonLabelEn", s.buttonLabelEn)
                })
            }
            citCats.put(JSONObject().apply {
                put("id", cat.id)
                put("categoryBn", cat.categoryBn)
                put("categoryEn", cat.categoryEn)
                put("urgent", cat.urgent)
                put("services", sArr)
            })
        }
        root.put("citizenCategories", citCats)

        val catsArr = JSONArray()
        state.categories.forEach { c ->
            catsArr.put(JSONObject().apply {
                put("id", c.id)
                put("nameEn", c.nameEn)
                put("nameBn", c.nameBn)
                put("shortDescEn", c.shortDescEn)
                put("shortDescBn", c.shortDescBn)
                put("isOfficeDirectory", c.isOfficeDirectory)
                put("count", c.websites.size)
            })
        }
        root.put("categories", catsArr)

        val sitesArr = JSONArray()
        state.allEditableWebsites.forEach { w ->
            sitesArr.put(JSONObject().apply {
                put("id", w.id)
                put("categoryId", w.categoryId)
                put("categoryNameBn", w.categoryNameBn)
                put("titleEn", w.titleEn)
                put("titleBn", w.titleBn)
                put("description", w.description)
                put("descriptionBn", w.descriptionBn)
                put("url", w.url)
                put("popular", w.popular)
                put("keywords", w.keywords.joinToString(", "))
            })
        }
        root.put("websites", sitesArr)

        val forcesArr = JSONArray()
        state.forcesAgencies.forEach { f ->
            forcesArr.put(JSONObject().apply {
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
            })
        }
        root.put("forces", forcesArr)

        val minsArr = JSONArray()
        state.ministriesDirectory.forEach { m ->
            minsArr.put(JSONObject().apply {
                put("id", m.id)
                put("nameBn", m.nameBn)
                put("nameEn", m.nameEn)
                put("url", m.url)
            })
        }
        root.put("ministries", minsArr)

        val helplinesArr = JSONArray()
        state.helplines.forEach { h ->
            helplinesArr.put(JSONObject().apply {
                put("number", h.number)
                put("titleBn", h.titleBn)
                put("titleEn", h.titleEn)
                put("ministryBn", h.ministryBn)
                put("ministryEn", h.ministryEn)
                put("descriptionBn", h.descriptionBn)
                put("descriptionEn", h.descriptionEn)
                put("filterGroup", h.filterGroup.name)
            })
        }
        root.put("helplines", helplinesArr)

        val sugsArr = JSONArray()
        state.customSuggestions.forEach { s ->
            sugsArr.put(JSONObject().apply {
                put("id", s.id)
                put("keyword", s.keyword)
                put("titleBn", s.titleBn)
                put("titleEn", s.titleEn)
                put("targetUrl", s.targetUrl)
            })
        }
        root.put("suggestions", sugsArr)

        val divsArr = JSONArray()
        state.bdAdminDirectory?.divisions?.forEach { div ->
            val dArr = JSONArray()
            div.districts.forEach { dist ->
                val uArr = JSONArray()
                dist.upazilas.forEach { upz ->
                    uArr.put(JSONObject().apply {
                        put("id", upz.id)
                        put("nameBn", upz.nameBn)
                        put("nameEn", upz.nameEn)
                        put("url", upz.url)
                        put("unionCount", upz.unions.size)
                    })
                }
                dArr.put(JSONObject().apply {
                    put("id", dist.id)
                    put("nameBn", dist.nameBn)
                    put("nameEn", dist.nameEn)
                    put("upazilas", uArr)
                })
            }
            divsArr.put(JSONObject().apply {
                put("id", div.id)
                put("nameBn", div.nameBn)
                put("nameEn", div.nameEn)
                put("districts", dArr)
            })
        }
        root.put("adminUnits", divsArr)
        return root
    }

    private fun normalizeUrl(raw: String): String {
        val trimmed = raw.trim()
        return if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    private fun extractToken(headers: Map<String, String>): String? {
        val auth = headers["authorization"]
        if (!auth.isNullOrBlank() && auth.startsWith("Bearer ", ignoreCase = true)) {
            return auth.substring(7).trim()
        }
        return headers["x-admin-token"]?.trim()?.takeIf { it.isNotBlank() }
    }

    private fun generateToken(): String {
        val bytes = ByteArray(24)
        random.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private data class HttpRequest(
        val method: String,
        val path: String,
        val headers: Map<String, String>,
        val body: String
    )

    private fun readHttpRequest(input: BufferedInputStream): HttpRequest? {
        return try {
            val headerBytes = ByteArrayOutputStream()
            var prev3 = 0
            var prev2 = 0
            var prev1 = 0
            var readCount = 0
            while (readCount < 65_536) {
                val b = input.read()
                if (b == -1) return null
                headerBytes.write(b)
                readCount++
                if (prev3 == '\r'.code && prev2 == '\n'.code && prev1 == '\r'.code && b == '\n'.code) {
                    break
                }
                prev3 = prev2
                prev2 = prev1
                prev1 = b
            }
            val headerStr = headerBytes.toString(Charsets.UTF_8.name())
            val lines = headerStr.split("\r\n").filter { it.isNotEmpty() }
            if (lines.isEmpty()) return null
            val requestParts = lines[0].split(" ")
            if (requestParts.size < 2) return null
            val method = requestParts[0].uppercase()
            val path = requestParts[1]

            val headers = mutableMapOf<String, String>()
            for (i in 1 until lines.size) {
                val idx = lines[i].indexOf(':')
                if (idx > 0) {
                    headers[lines[i].substring(0, idx).trim().lowercase()] = lines[i].substring(idx + 1).trim()
                }
            }

            val contentLength = headers["content-length"]?.toIntOrNull()?.coerceIn(0, 8 * 1024 * 1024) ?: 0
            val body = if (contentLength > 0) {
                val buf = ByteArray(contentLength)
                var offset = 0
                while (offset < contentLength) {
                    val n = input.read(buf, offset, contentLength - offset)
                    if (n <= 0) break
                    offset += n
                }
                String(buf, 0, offset, Charsets.UTF_8)
            } else {
                ""
            }
            HttpRequest(method, path, headers, body)
        } catch (_: SocketTimeoutException) {
            null
        } catch (_: IOException) {
            null
        }
    }

    private fun writeJsonOk(socket: Socket, json: JSONObject) {
        writeResponse(socket, 200, "application/json; charset=utf-8", json.toString().toByteArray(Charsets.UTF_8))
    }

    private fun writeJsonError(socket: Socket, status: Int, message: String) {
        val payload = JSONObject().put("ok", false).put("error", message).toString()
        writeResponse(socket, status, "application/json; charset=utf-8", payload.toByteArray(Charsets.UTF_8))
    }

    private fun readCloudPortalAsset(): ByteArray? = runCatching {
        context.assets.open("cloud_admin_portal.html").use { it.readBytes() }
    }.getOrNull()

    private fun readLogoPngBytes(customPath: String?, fallbackDrawableRes: Int): ByteArray {
        val trimmed = customPath?.trim().orEmpty()
        if (trimmed.startsWith("data:image", true) && trimmed.contains("base64,")) {
            val decoded = runCatching {
                Base64.decode(trimmed.substringAfter("base64,"), Base64.DEFAULT)
            }.getOrNull()
            if (decoded != null && decoded.isNotEmpty()) return decoded
        } else if (trimmed.isNotBlank() && !trimmed.startsWith("http", true)) {
            val f = File(trimmed)
            if (f.exists() && f.isFile) {
                val bytes = runCatching { f.readBytes() }.getOrNull()
                if (bytes != null && bytes.isNotEmpty()) return bytes
            }
        }
        return runCatching {
            val bmp = BitmapFactory.decodeResource(context.resources, fallbackDrawableRes)
            val baos = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.PNG, 95, baos)
            baos.toByteArray()
        }.getOrDefault(ByteArray(0))
    }

    private fun writeResponse(
        socket: Socket,
        status: Int,
        contentType: String,
        body: ByteArray,
        extraHeaders: Map<String, String> = emptyMap()
    ) {
        val statusText = when (status) {
            200 -> "OK"
            204 -> "No Content"
            400 -> "Bad Request"
            401 -> "Unauthorized"
            404 -> "Not Found"
            else -> "Error"
        }
        val headers = buildString {
            append("HTTP/1.1 $status $statusText\r\n")
            append("Content-Type: $contentType\r\n")
            append("Content-Length: ${body.size}\r\n")
            append("Access-Control-Allow-Origin: *\r\n")
            append("Access-Control-Allow-Headers: Content-Type, Authorization, X-Admin-Token\r\n")
            append("Access-Control-Allow-Methods: GET, POST, OPTIONS\r\n")
            append("Cache-Control: no-store\r\n")
            extraHeaders.forEach { (k, v) -> append("$k: $v\r\n") }
            append("Connection: close\r\n\r\n")
        }.toByteArray(Charsets.UTF_8)

        val out = socket.getOutputStream()
        out.write(headers)
        if (body.isNotEmpty()) out.write(body)
        out.flush()
    }

    companion object {
        private val DASHBOARD_HTML = """
<!DOCTYPE html>
<html lang="bn">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>Smart Seba BD — Browser Admin Portal</title>
<link rel="icon" type="image/png" href="/assets/app-logo.png">
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Baloo+Da+2:wght@500;700&family=Hind+Siliguri:wght@400;600;700&family=Inter:wght@400;600;700&family=Noto+Sans+Bengali:wght@400;600;700&family=Plus+Jakarta+Sans:wght@500;700&family=Poppins:wght@500;700&family=Roboto:wght@400;500;700&family=Tiro+Bangla&display=swap" rel="stylesheet">
<style>
:root{
  --bg:#f1f5fb;--card:#ffffff;--ink:#0f172a;--muted:#5b6b82;
  --brand:#0b4a9f;--brand2:#006A4E;--red:#dc2626;--border:#dde5f0;--soft:#eef4ff;
  --shadow:0 10px 30px rgba(11,59,140,.08)
}
*{box-sizing:border-box;font-family:"Noto Sans Bengali","Plus Jakarta Sans",system-ui,-apple-system,"Segoe UI",Roboto,sans-serif}
body{margin:0;background:radial-gradient(circle at top right,#e3edff 0%,var(--bg) 42%,#edf7f3 100%);min-height:100vh;color:var(--ink)}
header{
  background:linear-gradient(125deg,#092c6b 0%,#0b4a9f 55%,#006A4E 100%);
  color:#fff;padding:16px 24px;display:flex;align-items:center;justify-content:space-between;
  flex-wrap:wrap;gap:14px;box-shadow:0 6px 24px rgba(9,44,107,.18)
}
.brandWrap{display:flex;align-items:center;gap:12px}
.brandLogoImg{
  width:46px;height:46px;border-radius:13px;object-fit:contain;
  background:#fff;padding:3px;border:1.5px solid rgba(255,255,255,.45);
  box-shadow:0 4px 12px rgba(0,0,0,.18)
}
header h1{margin:0;font-size:19px;letter-spacing:-.2px}
header small{opacity:.9;display:block;font-size:12px;margin-top:2px}
.livePill{
  display:inline-flex;align-items:center;gap:6px;padding:6px 12px;border-radius:999px;
  background:rgba(255,255,255,.15);border:1px solid rgba(255,255,255,.26);font-size:11.5px;font-weight:600
}
.liveDot{width:8px;height:8px;border-radius:50%;background:#4ade80;box-shadow:0 0 0 3px rgba(74,222,128,.25)}
.hdrBtn{
  display:inline-flex;align-items:center;gap:6px;padding:7px 12px;border-radius:10px;
  background:rgba(255,255,255,.16);color:#fff;text-decoration:none;font-size:12px;font-weight:600;
  border:1px solid rgba(255,255,255,.28);transition:background .15s
}
.hdrBtn:hover{background:rgba(255,255,255,.26)}
.wrap{max-width:1220px;margin:24px auto;padding:0 16px}
.card{background:var(--card);border:1px solid var(--border);border-radius:18px;padding:22px;margin-bottom:18px;box-shadow:var(--shadow)}
.loginCard{max-width:450px;margin:48px auto;padding:0;overflow:hidden;border:1px solid #d5e1f2}
.loginHero{
  background:linear-gradient(135deg,#0b3b8c,#006A4E);color:#fff;padding:26px 24px 22px;text-align:center
}
.loginLogo{
  width:68px;height:68px;margin:0 auto 12px;border-radius:18px;
  background:#fff;padding:5px;border:2px solid rgba(255,255,255,.45);
  box-shadow:0 8px 20px rgba(0,0,0,.22);object-fit:contain;display:block
}
.loginHero h2{margin:0;font-size:20px}
.loginHero p{margin:6px 0 0;font-size:12.5px;opacity:.92}
.loginBody{padding:22px 24px 24px}
.passWrap{position:relative}
.passToggle{
  position:absolute;right:8px;top:50%;transform:translateY(-50%);
  background:#eef4ff;color:var(--brand);padding:5px 9px;font-size:11.5px;border-radius:8px
}
.grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(240px,1fr));gap:14px}
.stats{display:grid;grid-template-columns:repeat(auto-fit,minmax(150px,1fr));gap:12px;margin-bottom:18px}
.stat{
  background:#fff;border:1px solid var(--border);border-top:3px solid var(--brand);
  border-radius:14px;padding:14px;box-shadow:0 4px 14px rgba(15,23,42,.04);font-size:12.5px;color:var(--muted)
}
.stat:nth-child(even){border-top-color:var(--brand2)}
.stat b{font-size:24px;color:var(--brand);display:block;margin-bottom:2px}
.tabs{display:flex;flex-wrap:wrap;gap:8px;margin-bottom:18px}
.tab{
  border:1px solid var(--border);background:#fff;color:var(--ink);
  padding:9px 15px;border-radius:999px;cursor:pointer;font-weight:600;font-size:13px;transition:all .15s ease
}
.tab:hover{border-color:var(--brand);color:var(--brand)}
.tab.active{background:linear-gradient(135deg,#0b4a9f,#006A4E);color:#fff;border-color:transparent;box-shadow:0 4px 12px rgba(11,74,159,.22)}
input,select,textarea{
  width:100%;padding:10px 12px;border:1px solid var(--border);border-radius:11px;
  font-size:13.5px;background:#fafcff;color:var(--ink);outline:none;transition:border-color .15s,box-shadow .15s
}
input:focus,select:focus,textarea:focus{border-color:var(--brand);background:#fff;box-shadow:0 0 0 3px rgba(11,74,159,.12)}
label{display:block;font-size:12px;font-weight:600;color:var(--muted);margin:10px 0 5px}
button{
  background:linear-gradient(135deg,#0b4a9f,#0d5cc7);color:#fff;border:none;border-radius:11px;
  padding:10px 16px;font-weight:600;cursor:pointer;font-size:13px;transition:opacity .15s,transform .1s
}
button:hover{opacity:.94}
button:active{transform:scale(.99)}
button.sec{background:#eef4ff;color:var(--brand);border:1px solid #d5e3f8}
button.danger{background:#fef2f2;color:var(--red);border:1px solid #fecaca}
.row{display:flex;gap:8px;align-items:center;flex-wrap:wrap}
table{width:100%;border-collapse:collapse;font-size:13px}
th,td{text-align:left;padding:10px 9px;border-bottom:1px solid var(--border);vertical-align:middle}
th{color:var(--muted);font-size:11.5px;text-transform:uppercase;letter-spacing:.4px;background:#f8fafd}
tbody tr:hover{background:#f8fbff}
img.thumb{width:38px;height:38px;object-fit:contain;border-radius:9px;background:#fff;border:1px solid var(--border);padding:2px}
.logoPreviewCard{
  display:flex;align-items:center;gap:12px;padding:12px;border:1px solid var(--border);
  border-radius:14px;background:#f8fbff;margin-top:6px
}
.logoPreviewCard img{
  width:54px;height:54px;border-radius:12px;object-fit:contain;background:#fff;border:1px solid var(--border);padding:4px
}
.fontPreviewBox{
  margin-top:10px;padding:14px 16px;border-radius:14px;background:linear-gradient(135deg,#eef4ff,#edf9f4);
  border:1px solid #d4e3f8
}
.badge{display:inline-block;padding:3px 9px;border-radius:999px;font-size:11px;background:var(--soft);color:var(--brand);font-weight:600}
.toast{
  position:fixed;right:18px;bottom:18px;background:#0b2447;color:#fff;padding:12px 18px;
  border-radius:12px;display:none;z-index:99;box-shadow:0 12px 28px rgba(0,0,0,.22);font-size:13px;font-weight:600
}
.hidden{display:none!important}
</style>
</head>
<body>
<header>
  <div class="brandWrap">
    <img class="brandLogoImg" id="hdrAppLogo" src="/assets/app-logo.png" alt="Smart Seba BD Logo">
    <div>
      <h1>Smart Seba BD — Browser Admin Portal</h1>
      <small>লাইভ অ্যাপ কন্ট্রোল প্যানেল • ব্রাউজার থেকে সব পরিবর্তন সাথে সাথে অ্যাপে আপডেট হয়</small>
    </div>
  </div>
  <div class="row">
    <span class="livePill"><span class="liveDot"></span>Live Sync Active</span>
    <a class="hdrBtn" href="/cloud" target="_blank">🌐 Cloud Admin Portal</a>
    <a class="hdrBtn" href="/api/download-cloud-portal" download="smart_seba_cloud_admin.html">⬇ Cloud HTML</a>
    <div class="row" id="headerActions" style="display:none">
      <button class="sec" onclick="loadState()">রিফ্রেশ</button>
      <button class="danger" onclick="logout()">লগআউট</button>
    </div>
  </div>
</header>

<div class="wrap">
  <div id="loginBox" class="card loginCard">
    <div class="loginHero">
      <img class="loginLogo" src="/assets/app-logo.png" alt="Smart Seba BD">
      <h2>স্মার্ট সেবা বিডি • অ্যাডমিন লগইন</h2>
      <p>নিরাপদ ব্রাউজার পোর্টাল থেকে অ্যাপের সকল সেবা, লোগো, ফন্ট ও তথ্য পরিচালনা করুন</p>
    </div>
    <div class="loginBody">
      <label>Admin User ID</label>
      <input id="loginUser" placeholder="User ID" onkeydown="if(event.key==='Enter')login()">
      <label>Password</label>
      <div class="passWrap">
        <input id="loginPass" type="password" placeholder="Password" style="padding-right:64px" onkeydown="if(event.key==='Enter')login()">
        <button type="button" class="passToggle" onclick="const p=document.getElementById('loginPass');p.type=p.type==='password'?'text':'password';this.textContent=p.type==='password'?'দেখুন':'লুকান'">দেখুন</button>
      </div>
      <div id="loginErr" style="color:var(--red);font-size:12px;margin-top:8px;min-height:16px"></div>
      <div style="margin-top:14px">
        <button style="width:100%;padding:12px" onclick="login()">অ্যাডমিন প্যানেলে প্রবেশ করুন</button>
      </div>
      <div style="margin-top:12px;text-align:center;font-size:12px;color:var(--muted)">
        যেকোনো জায়গা থেকে ক্লাউড সিংক করতে <a href="/cloud" target="_blank" style="color:var(--brand);font-weight:600">Cloud Web Admin Portal</a> খুলুন
      </div>
    </div>
  </div>

  <div id="dashBox" class="hidden">
    <div class="stats" id="statsBar"></div>
    <div class="tabs" id="tabBar">
      <button class="tab active" onclick="showTab('branding',this)">ব্র্যান্ডিং, লোগো ও ফন্ট</button>
      <button class="tab" onclick="showTab('citizen',this)">নাগরিক সেবা</button>
      <button class="tab" onclick="showTab('forces',this)">বাহিনী ও সংস্থা</button>
      <button class="tab" onclick="showTab('portals',this)">দপ্তর ও পোর্টাল</button>
      <button class="tab" onclick="showTab('ministries',this)">মন্ত্রণালয়</button>
      <button class="tab" onclick="showTab('adminUnits',this)">বিভাগ/জেলা/উপজেলা</button>
      <button class="tab" onclick="showTab('helplines',this)">হেল্পলাইন ও সাজেশন</button>
      <button class="tab" onclick="showTab('backup',this)">ব্যাকআপ ও পাসওয়ার্ড</button>
    </div>

    <div id="tab_branding" class="tabPane card">
      <h3>অ্যাপ ব্র্যান্ডিং, ফন্ট ও কাস্টম লোগো</h3>
      <div class="grid">
        <div><label>অ্যাপের নাম (বাংলা)</label><input id="b_appNameBn"></div>
        <div><label>App Name (English)</label><input id="b_appNameEn"></div>
        <div><label>ট্যাগলাইন (বাংলা)</label><input id="b_taglineBn"></div>
        <div><label>Tagline (English)</label><input id="b_taglineEn"></div>
        <div><label>মূল সরকারি সোর্স URL</label><input id="b_primarySource"></div>
      </div>
      <div class="grid" style="margin-top:8px">
        <div>
          <label>বাংলা ফন্ট (App Bangla Font)</label>
          <select id="b_banglaFont" onchange="updateFontPreview()">
            <option value="noto_sans_bengali">Noto Sans Bengali (নোটো স্যান্স বাংলা)</option>
            <option value="hind_siliguri">Hind Siliguri (হিন্দ শিলিগুড়ি)</option>
            <option value="baloo_da_2">Baloo Da 2 (বালু দা ২ — আধুনিক)</option>
            <option value="tiro_bangla">Tiro Bangla (তিরো বাংলা — ক্লাসিক)</option>
          </select>
        </div>
        <div>
          <label>ইংরেজি ফন্ট (App English Font)</label>
          <select id="b_englishFont" onchange="updateFontPreview()">
            <option value="plus_jakarta_sans">Plus Jakarta Sans (Default Modern)</option>
            <option value="roboto">Roboto (Material Classic)</option>
            <option value="inter">Inter (Clean UI)</option>
            <option value="poppins">Poppins (Geometric)</option>
          </select>
        </div>
      </div>
      <div class="fontPreviewBox">
        <div id="fontPreviewBn" style="font-size:16px;font-weight:700;color:#0b4a9f">স্মার্ট সেবা বিডি — সকল সরকারি সেবা হাতের মুঠোয়</div>
        <div id="fontPreviewEn" style="font-size:13.5px;color:#006A4E;margin-top:4px;font-weight:600">Smart Seba BD — All Bangladesh Government Portals in One Place</div>
      </div>
      <div class="grid" style="margin-top:6px">
        <div><label>Disclaimer (বাংলা)</label><textarea id="b_discBn" rows="2"></textarea></div>
        <div><label>Disclaimer (English)</label><textarea id="b_discEn" rows="2"></textarea></div>
      </div>
      <div class="row" style="margin-top:12px">
        <button onclick="saveBranding()">ব্র্যান্ডিং ও ফন্ট সেভ করুন</button>
      </div>
      <hr style="border:none;border-top:1px solid var(--border);margin:18px 0">
      <div class="grid">
        <div>
          <label>অ্যাপ লোগো আপলোড (PNG/JPG)</label>
          <div class="logoPreviewCard">
            <img id="previewAppLogo" src="/assets/app-logo.png" alt="App Logo">
            <div style="flex:1">
              <input type="file" accept="image/*" onchange="uploadImage(this,'app_logo',0)">
              <div style="margin-top:8px"><button class="sec" onclick="resetLogo('app')">ডিফল্ট লোগো</button></div>
            </div>
          </div>
        </div>
        <div>
          <label>বাংলাদেশ সরকার সিল/লোগো আপলোড</label>
          <div class="logoPreviewCard">
            <img id="previewGovtSeal" src="/assets/govt-seal.png" alt="Govt Seal">
            <div style="flex:1">
              <input type="file" accept="image/*" onchange="uploadImage(this,'govt_seal',0)">
              <div style="margin-top:8px"><button class="sec" onclick="resetLogo('seal')">ডিফল্ট সিল</button></div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div id="tab_citizen" class="tabPane card hidden">
      <h3>নাগরিক সেবা ও ক্যাটাগরি ম্যানেজার</h3>
      <div class="grid">
        <div>
          <h4>নতুন নাগরিক সেবা ক্যাটাগরি</h4>
          <label>নাম (বাংলা)</label><input id="cc_bn">
          <label>Name (English)</label><input id="cc_en">
          <label><input type="checkbox" id="cc_urgent" style="width:auto"> জরুরি ক্যাটাগরি</label>
          <button style="margin-top:8px" onclick="saveCitizenCategory()">ক্যাটাগরি যোগ করুন</button>
        </div>
        <div>
          <h4>নতুন / আপডেট নাগরিক সেবা</h4>
          <label>ক্যাটাগরি</label><select id="cs_cat"></select>
          <label>সেবার নাম (বাংলা)</label><input id="cs_bn">
          <label>Service Name (English)</label><input id="cs_en">
          <label>দপ্তর / সংস্থা (বাংলা)</label><input id="cs_deptBn">
          <label>Website URL</label><input id="cs_url" placeholder="https://...">
          <label>Hotline (ঐচ্ছিক)</label><input id="cs_hotline">
          <label>বাটন টেক্সট (ঐচ্ছিক)</label><input id="cs_btnBn" placeholder="যেমন: সেবা দেখুন">
          <input type="hidden" id="cs_id">
          <div class="row" style="margin-top:8px">
            <button onclick="saveCitizenService()">সেবা সেভ করুন</button>
            <button class="sec" onclick="clearCitizenForm()">ক্লিয়ার</button>
          </div>
        </div>
      </div>
      <div style="overflow:auto;margin-top:16px"><table><thead><tr><th>ক্যাটাগরি</th><th>সেবার নাম</th><th>লিংক / হটলাইন</th><th>অ্যাকশন</th></tr></thead><tbody id="citizenTbody"></tbody></table></div>
    </div>

    <div id="tab_forces" class="tabPane card hidden">
      <h3>বাহিনী ও সংস্থা (লোগো, কার্ড ইমেজ, বাটন ও ক্রম)</h3>
      <div class="grid">
        <div><label>নাম (বাংলা)</label><input id="f_bn"></div>
        <div><label>Name (English)</label><input id="f_en"></div>
        <div><label>ক্যাটাগরি (বাংলা)</label><input id="f_catBn"></div>
        <div><label>Website URL</label><input id="f_url"></div>
        <div><label>Logo Image URL</label><input id="f_logoUrl"></div>
        <div><label>Card Banner URL (ঐচ্ছিক)</label><input id="f_cardImgUrl"></div>
        <div><label>বাটন টেক্সট (বাংলা)</label><input id="f_btnBn" placeholder="ওয়েবসাইট"></div>
        <div><label>সারসংক্ষেপ (বাংলা)</label><input id="f_sumBn"></div>
      </div>
      <input type="hidden" id="f_id">
      <div class="row" style="margin-top:10px">
        <button onclick="saveForce()">বাহিনী সেভ করুন</button>
        <button class="sec" onclick="clearForceForm()">ক্লিয়ার</button>
      </div>
      <div style="overflow:auto;margin-top:14px"><table><thead><tr><th>ক্রম</th><th>লোগো</th><th>নাম</th><th>ওয়েবসাইট</th><th>ছবি আপলোড</th><th>অ্যাকশন</th></tr></thead><tbody id="forcesTbody"></tbody></table></div>
    </div>

    <div id="tab_portals" class="tabPane card hidden">
      <h3>দপ্তর ও সরকারি পোর্টাল ম্যানেজার</h3>
      <div class="grid">
        <div>
          <h4>নতুন ক্যাটাগরি</h4>
          <label>নাম (বাংলা)</label><input id="gc_bn">
          <label>Name (English)</label><input id="gc_en">
          <button style="margin-top:8px" onclick="saveGovCat()">ক্যাটাগরি যোগ করুন</button>
        </div>
        <div>
          <h4>পোর্টাল যোগ / আপডেট</h4>
          <label>ক্যাটাগরি</label><select id="gw_cat"></select>
          <label>শিরোনাম (বাংলা)</label><input id="gw_bn">
          <label>Title (English)</label><input id="gw_en">
          <label>URL</label><input id="gw_url" placeholder="https://...">
          <label>Keywords (কমা দিয়ে)</label><input id="gw_kw">
          <input type="hidden" id="gw_id">
          <div class="row" style="margin-top:8px">
            <button onclick="saveWebsite()">পোর্টাল সেভ করুন</button>
            <button class="sec" onclick="clearWebsiteForm()">ক্লিয়ার</button>
          </div>
        </div>
      </div>
      <label style="margin-top:14px">পোর্টাল খুঁজুন</label>
      <input id="gw_filter" oninput="renderWebsites()" placeholder="নাম বা ডোমেইন লিখে ফিল্টার করুন...">
      <div style="overflow:auto;margin-top:10px"><table><thead><tr><th>নাম</th><th>ক্যাটাগরি</th><th>লিংক</th><th>অ্যাকশন</th></tr></thead><tbody id="websitesTbody"></tbody></table></div>
    </div>

    <div id="tab_ministries" class="tabPane card hidden">
      <h3>মন্ত্রণালয় ও বিভাগ</h3>
      <div class="grid">
        <div><label>নাম (বাংলা)</label><input id="m_bn"></div>
        <div><label>Name (English)</label><input id="m_en"></div>
        <div><label>Website URL</label><input id="m_url"></div>
      </div>
      <input type="hidden" id="m_id">
      <div class="row" style="margin-top:8px"><button onclick="saveMinistry()">মন্ত্রণালয় সেভ করুন</button></div>
      <div style="overflow:auto;margin-top:14px"><table><thead><tr><th>মন্ত্রণালয়</th><th>ওয়েবসাইট</th><th>অ্যাকশন</th></tr></thead><tbody id="ministryTbody"></tbody></table></div>
    </div>

    <div id="tab_adminUnits" class="tabPane card hidden">
      <h3>বিভাগ, জেলা ও ৫০২ উপজেলা ম্যানেজার</h3>
      <div class="grid">
        <div><label>বিভাগ বাছুন</label><select id="au_div" onchange="onDivChange()"></select></div>
        <div><label>জেলা বাছুন</label><select id="au_dist" onchange="renderUpazilas()"></select></div>
        <div><label>উপজেলা খুঁজুন</label><input id="au_search" oninput="renderUpazilas()" placeholder="উপজেলার নাম..."></div>
      </div>
      <div id="auEditBox" class="card hidden" style="margin-top:12px;background:var(--soft)">
        <h4 style="margin-top:0">উপজেলা সম্পাদনা</h4>
        <div class="grid">
          <div><label>নাম (বাংলা)</label><input id="upz_bn"></div>
          <div><label>Name (English)</label><input id="upz_en"></div>
          <div><label>ওয়েবসাইট URL</label><input id="upz_url"></div>
        </div>
        <input type="hidden" id="upz_distId"><input type="hidden" id="upz_id">
        <div class="row" style="margin-top:8px">
          <button onclick="saveUpazilaUpdate()">আপডেট সেভ করুন</button>
          <button class="sec" onclick="document.getElementById('auEditBox').classList.add('hidden')">বাতিল</button>
        </div>
      </div>
      <div style="overflow:auto;margin-top:12px"><table><thead><tr><th>উপজেলা (বাংলা)</th><th>English</th><th>ওয়েবসাইট</th><th>ইউনিয়ন</th><th>অ্যাকশন</th></tr></thead><tbody id="upazilaTbody"></tbody></table></div>
    </div>

    <div id="tab_helplines" class="tabPane card hidden">
      <h3>হেল্পলাইন ও সার্চ সাজেশন</h3>
      <div class="grid">
        <div>
          <h4>হেল্পলাইন যোগ/আপডেট</h4>
          <label>নম্বর</label><input id="h_num">
          <label>শিরোনাম (বাংলা)</label><input id="h_bn">
          <label>Title (English)</label><input id="h_en">
          <label>মন্ত্রণালয়/দপ্তর (বাংলা)</label><input id="h_minBn">
          <label>গ্রুপ</label>
          <select id="h_grp"><option value="EMERGENCY">Emergency</option><option value="CITIZEN_INFO">Citizen Info</option><option value="HEALTH_LEGAL">Health & Legal</option></select>
          <button style="margin-top:8px" onclick="saveHelpline()">হেল্পলাইন সেভ</button>
        </div>
        <div>
          <h4>সার্চ সাজেশন যোগ</h4>
          <label>Keyword</label><input id="s_kw">
          <label>শিরোনাম (বাংলা)</label><input id="s_bn">
          <label>Title (English)</label><input id="s_en">
          <label>Target URL</label><input id="s_url">
          <button style="margin-top:8px" onclick="saveSuggestion()">সাজেশন যোগ</button>
        </div>
      </div>
      <div style="overflow:auto;margin-top:14px"><table><thead><tr><th>নম্বর</th><th>শিরোনাম</th><th>মন্ত্রণালয়</th><th>অ্যাকশন</th></tr></thead><tbody id="helplineTbody"></tbody></table></div>
    </div>

    <div id="tab_backup" class="tabPane card hidden">
      <h3>JSON ব্যাকআপ / রিস্টোর ও অ্যাডমিন পাসওয়ার্ড</h3>
      <div class="grid">
        <div>
          <h4>JSON ব্যাকআপ</h4>
          <div class="row">
            <button onclick="downloadBackup()">JSON এক্সপোর্ট</button>
            <button class="danger" onclick="resetAll()">সব কাস্টমাইজেশন রিসেট</button>
          </div>
          <label style="margin-top:12px">JSON ইম্পোর্ট (পেস্ট করুন)</label>
          <textarea id="bk_json" rows="5" placeholder='{"version":2,...}'></textarea>
          <button style="margin-top:8px" onclick="importBackup()">ইম্পোর্ট করুন</button>
        </div>
        <div>
          <h4>পাসওয়ার্ড ও User ID পরিবর্তন</h4>
          <label>বর্তমান পাসওয়ার্ড</label><input id="c_cur" type="password">
          <label>নতুন User ID</label><input id="c_user">
          <label>নতুন পাসওয়ার্ড (কমপক্ষে ৪ অক্ষর)</label><input id="c_pass" type="password">
          <button style="margin-top:8px" onclick="changeCreds()">পাসওয়ার্ড আপডেট করুন</button>
        </div>
      </div>
    </div>
  </div>
</div>
<div class="toast" id="toast"></div>

<script>
let TOKEN = sessionStorage.getItem('ssbd_token') || '';
let STATE = null;
const BN_FONT_CSS = {
  noto_sans_bengali: '"Noto Sans Bengali",sans-serif',
  hind_siliguri: '"Hind Siliguri",sans-serif',
  baloo_da_2: '"Baloo Da 2",sans-serif',
  tiro_bangla: '"Tiro Bangla",serif'
};
const EN_FONT_CSS = {
  plus_jakarta_sans: '"Plus Jakarta Sans",sans-serif',
  roboto: '"Roboto",sans-serif',
  inter: '"Inter",sans-serif',
  poppins: '"Poppins",sans-serif'
};

function updateFontPreview(){
  const bn = document.getElementById('b_banglaFont').value;
  const en = document.getElementById('b_englishFont').value;
  document.getElementById('fontPreviewBn').style.fontFamily = BN_FONT_CSS[bn] || BN_FONT_CSS.noto_sans_bengali;
  document.getElementById('fontPreviewEn').style.fontFamily = EN_FONT_CSS[en] || EN_FONT_CSS.plus_jakarta_sans;
}
function toast(msg){
  const el=document.getElementById('toast');
  el.textContent=msg;el.style.display='block';
  setTimeout(()=>el.style.display='none',2600);
}
async function api(path, opts={}){
  const headers = Object.assign({'Content-Type':'application/json'}, opts.headers||{});
  if(TOKEN) headers['Authorization']='Bearer '+TOKEN;
  const res = await fetch(path, Object.assign({}, opts, {headers}));
  if(res.status===401){ TOKEN=''; sessionStorage.removeItem('ssbd_token'); showLogin(); throw new Error('Unauthorized'); }
  return res.json();
}
function showLogin(){
  document.getElementById('loginBox').classList.remove('hidden');
  document.getElementById('dashBox').classList.add('hidden');
  document.getElementById('headerActions').style.display='none';
}
function showDash(){
  document.getElementById('loginBox').classList.add('hidden');
  document.getElementById('dashBox').classList.remove('hidden');
  document.getElementById('headerActions').style.display='flex';
}
async function login(){
  const userId=document.getElementById('loginUser').value.trim();
  const password=document.getElementById('loginPass').value;
  const res = await fetch('/api/login',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({userId,password})});
  const data = await res.json();
  if(!res.ok || !data.ok){ document.getElementById('loginErr').textContent=data.error||'লগইন ব্যর্থ হয়েছে'; return; }
  TOKEN = data.token; sessionStorage.setItem('ssbd_token', TOKEN);
  document.getElementById('loginErr').textContent='';
  showDash();
  await loadState();
}
async function logout(){
  await api('/api/logout',{method:'POST'}).catch(()=>{});
  TOKEN=''; sessionStorage.removeItem('ssbd_token'); showLogin();
}
function showTab(name, btn){
  document.querySelectorAll('.tabPane').forEach(p=>p.classList.add('hidden'));
  document.querySelectorAll('.tab').forEach(b=>b.classList.remove('active'));
  document.getElementById('tab_'+name).classList.remove('hidden');
  if(btn) btn.classList.add('active');
}
async function loadState(){
  STATE = await api('/api/state');
  renderAll();
}
function esc(s){return String(s||'').replace(/&/g,'&amp;').replace(/"/g,'&quot;').replace(/'/g,'&#39;').replace(/</g,'&lt;').replace(/>/g,'&gt;');}
function escJs(s){return String(s||'').replace(/\\/g,'\\\\').replace(/'/g,"\\'").replace(/"/g,'&quot;');}
function escHtml(s){return String(s||'').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');}
function imgSrcFor(raw){
  const u=String(raw||'').trim();
  if(!u) return '';
  if(u.startsWith('http://')||u.startsWith('https://')||u.startsWith('data:image')) return u;
  return '/uploads/'+encodeURIComponent(u.split('/').pop());
}
function renderAll(){
  const s=STATE.stats;
  document.getElementById('statsBar').innerHTML=
    '<div class="stat"><b>'+s.citizenServices+'</b>নাগরিক সেবা</div>'+
    '<div class="stat"><b>'+s.portals+'</b>দপ্তর ও পোর্টাল</div>'+
    '<div class="stat"><b>'+s.forces+'</b>বাহিনী ও সংস্থা</div>'+
    '<div class="stat"><b>'+s.ministries+'</b>মন্ত্রণালয়</div>'+
    '<div class="stat"><b>'+s.upazilas+'</b>উপজেলা</div>'+
    '<div class="stat"><b>'+s.unionsNational+'</b>জাতীয় ইউনিয়ন</div>';

  const b=STATE.branding;
  b_appNameBn.value=b.appNameBn||''; b_appNameEn.value=b.appNameEn||'';
  b_taglineBn.value=b.taglineBn||''; b_taglineEn.value=b.taglineEn||'';
  b_primarySource.value=b.primarySourceUrl||'';
  b_discBn.value=b.disclaimerBn||''; b_discEn.value=b.disclaimerEn||'';
  if(b.banglaFontKey) b_banglaFont.value=b.banglaFontKey;
  if(b.englishFontKey) b_englishFont.value=b.englishFontKey;
  updateFontPreview();
  const stamp = Date.now();
  document.getElementById('hdrAppLogo').src = '/assets/app-logo.png?t=' + stamp;
  document.getElementById('previewAppLogo').src = '/assets/app-logo.png?t=' + stamp;
  document.getElementById('previewGovtSeal').src = '/assets/govt-seal.png?t=' + stamp;
  c_user.value=STATE.adminUserId||'';

  cs_cat.innerHTML = STATE.citizenCategories.map(c=>'<option value="'+esc(c.id)+'">'+escHtml(c.categoryBn)+'</option>').join('');
  citizenTbody.innerHTML = STATE.citizenCategories.flatMap(c=>c.services.map(sv=>'<tr>'+
    '<td><span class="badge">'+escHtml(c.categoryBn)+'</span></td>'+
    '<td><b>'+escHtml(sv.nameBn)+'</b><br><small>'+escHtml(sv.nameEn)+'</small></td>'+
    '<td><small>'+escHtml(sv.url)+'</small>'+(sv.hotline?'<br><b>'+escHtml(sv.hotline)+'</b>':'')+'</td>'+
    '<td><button class="sec" onclick="editCitizenById(\''+escJs(sv.id)+'\')">Edit</button> <button class="danger" onclick="delEntity(\'/api/citizen-service/delete\',\''+escJs(sv.id)+'\')">Del</button></td>'+
  '</tr>')).join('');

  forcesTbody.innerHTML = STATE.forces.map((f,idx)=>'<tr>'+
    '<td><button class="sec" onclick="moveForce('+idx+',-1)">↑</button> <button class="sec" onclick="moveForce('+idx+',1)">↓</button></td>'+
    '<td>'+(f.logoUrl?'<img class="thumb" src="'+esc(imgSrcFor(f.logoUrl))+'">':'')+'</td>'+
    '<td><b>'+escHtml(f.nameBn)+'</b><br><small>'+escHtml(f.nameEn)+'</small></td>'+
    '<td><small>'+escHtml(f.website)+'</small></td>'+
    '<td>'+
      '<small>Logo:</small><input type="file" accept="image/*" onchange="uploadImage(this,\'force_logo\','+f.id+')">'+
      '<small>Banner:</small><input type="file" accept="image/*" onchange="uploadImage(this,\'force_card\','+f.id+')">'+
    '</td>'+
    '<td><button class="sec" onclick="editForceById('+f.id+')">Edit</button> <button class="danger" onclick="delEntity(\'/api/force/delete\','+f.id+')">Del</button></td>'+
  '</tr>').join('');

  gw_cat.innerHTML = STATE.categories.map(c=>'<option value="'+esc(c.id)+'">'+escHtml(c.nameBn)+'</option>').join('');
  renderWebsites();

  ministryTbody.innerHTML = STATE.ministries.map(m=>'<tr>'+
    '<td><b>'+escHtml(m.nameBn)+'</b><br><small>'+escHtml(m.nameEn)+'</small></td>'+
    '<td><small>'+escHtml(m.url)+'</small></td>'+
    '<td><button class="sec" onclick="editMinistryById(\''+escJs(m.id)+'\')">Edit</button> <button class="danger" onclick="delEntity(\'/api/ministry/delete\',\''+escJs(m.id)+'\')">Del</button></td>'+
  '</tr>').join('');

  helplineTbody.innerHTML = STATE.helplines.map(h=>'<tr>'+
    '<td><b>'+escHtml(h.number)+'</b></td><td>'+escHtml(h.titleBn)+'<br><small>'+escHtml(h.titleEn)+'</small></td><td>'+escHtml(h.ministryBn)+'</td>'+
    '<td><button class="danger" onclick="delHelpline(\''+escJs(h.number)+'\')">Del</button></td>'+
  '</tr>').join('');

  au_div.innerHTML = STATE.adminUnits.map(d=>'<option value="'+esc(d.id)+'">'+escHtml(d.nameBn)+' ('+d.districts.length+')</option>').join('');
  onDivChange();
}
function renderWebsites(){
  const q=(gw_filter.value||'').toLowerCase();
  const list=STATE.websites.filter(w=>!q||w.titleBn.toLowerCase().includes(q)||w.titleEn.toLowerCase().includes(q)||w.url.toLowerCase().includes(q)).slice(0,120);
  websitesTbody.innerHTML = list.map(w=>'<tr>'+
    '<td><b>'+escHtml(w.titleBn)+'</b><br><small>'+escHtml(w.titleEn)+'</small></td>'+
    '<td><span class="badge">'+escHtml(w.categoryNameBn)+'</span></td>'+
    '<td><small>'+escHtml(w.url)+'</small></td>'+
    '<td><button class="sec" onclick="editWebsiteById(\''+escJs(w.id)+'\')">Edit</button> <button class="danger" onclick="delEntity(\'/api/website/delete\',\''+escJs(w.id)+'\')">Del</button></td>'+
  '</tr>').join('');
}
function onDivChange(){
  const div = STATE.adminUnits.find(d=>d.id===au_div.value) || STATE.adminUnits[0];
  if(!div) return;
  au_dist.innerHTML = div.districts.map(ds=>'<option value="'+esc(ds.id)+'">'+escHtml(ds.nameBn)+' ('+ds.upazilas.length+')</option>').join('');
  renderUpazilas();
}
function renderUpazilas(){
  const div = STATE.adminUnits.find(d=>d.id===au_div.value);
  const dist = div?.districts.find(ds=>ds.id===au_dist.value);
  if(!dist) { upazilaTbody.innerHTML=''; return; }
  const q=(au_search.value||'').toLowerCase();
  const list = dist.upazilas.filter(u=>!q||u.nameBn.toLowerCase().includes(q)||u.nameEn.toLowerCase().includes(q));
  upazilaTbody.innerHTML = list.map(u=>'<tr>'+
    '<td><b>'+escHtml(u.nameBn)+'</b></td><td>'+escHtml(u.nameEn)+'</td><td><small>'+escHtml(u.url||'-')+'</small></td><td>'+u.unionCount+'</td>'+
    '<td><button class="sec" onclick="editUpazilaById(\''+escJs(dist.id)+'\',\''+escJs(u.id)+'\')">Edit</button></td>'+
  '</tr>').join('');
}
async function saveBranding(){
  await api('/api/branding',{method:'POST',body:JSON.stringify({
    appNameBn:b_appNameBn.value, appNameEn:b_appNameEn.value,
    taglineBn:b_taglineBn.value, taglineEn:b_taglineEn.value,
    primarySourceUrl:b_primarySource.value,
    disclaimerBn:b_discBn.value, disclaimerEn:b_discEn.value,
    banglaFontKey:b_banglaFont.value, englishFontKey:b_englishFont.value
  })});
  toast('ব্র্যান্ডিং ও ফন্ট আপডেট হয়েছে'); await loadState();
}
function uploadImage(input, targetType, forceId){
  const file=input.files[0]; if(!file) return;
  const reader=new FileReader();
  reader.onload=async ()=>{
    const ext=(file.name.split('.').pop()||'png');
    await api('/api/upload-image',{method:'POST',body:JSON.stringify({targetType,forceId,ext,base64:reader.result})});
    toast('ছবি আপলোড ও সেভ সম্পন্ন'); await loadState();
  };
  reader.readAsDataURL(file);
}
async function resetLogo(target){ await api('/api/logo/reset',{method:'POST',body:JSON.stringify({target})}); toast('ডিফল্ট লোগো রিসেট হয়েছে'); await loadState(); }
async function saveCitizenCategory(){ await api('/api/citizen-category/save',{method:'POST',body:JSON.stringify({categoryBn:cc_bn.value,categoryEn:cc_en.value,urgent:cc_urgent.checked})}); cc_bn.value=''; cc_en.value=''; toast('ক্যাটাগরি যোগ হয়েছে'); await loadState(); }
function editCitizenById(id){
  for(const c of (STATE?.citizenCategories||[])){
    const s = c.services.find(x=>x.id===id);
    if(s){ editCitizen(s); return; }
  }
}
function editCitizen(s){ cs_id.value=s.id; cs_cat.value=s.categoryId; cs_bn.value=s.nameBn; cs_en.value=s.nameEn; cs_deptBn.value=s.departmentBn; cs_url.value=s.url; cs_hotline.value=s.hotline||''; cs_btnBn.value=s.buttonLabelBn||''; cs_bn.scrollIntoView({behavior:'smooth',block:'center'}); }
function clearCitizenForm(){ cs_id.value=''; cs_bn.value=''; cs_en.value=''; cs_deptBn.value=''; cs_url.value=''; cs_hotline.value=''; cs_btnBn.value=''; }
async function saveCitizenService(){ await api('/api/citizen-service/save',{method:'POST',body:JSON.stringify({id:cs_id.value,categoryId:cs_cat.value,nameBn:cs_bn.value,nameEn:cs_en.value,departmentBn:cs_deptBn.value,url:cs_url.value,hotline:cs_hotline.value,buttonLabelBn:cs_btnBn.value})}); clearCitizenForm(); toast('নাগরিক সেবা সেভ হয়েছে'); await loadState(); }
function editForceById(id){
  const f = (STATE?.forces||[]).find(x=>x.id===id);
  if(f) editForce(f);
}
function editForce(f){ f_id.value=f.id; f_bn.value=f.nameBn; f_en.value=f.nameEn; f_catBn.value=f.categoryBn; f_url.value=f.website; f_logoUrl.value=f.logoUrl; f_cardImgUrl.value=f.cardImageUrl||''; f_btnBn.value=f.buttonLabelBn||''; f_sumBn.value=f.summaryBn; f_bn.scrollIntoView({behavior:'smooth',block:'center'}); }
function clearForceForm(){ f_id.value=''; f_bn.value=''; f_en.value=''; f_catBn.value=''; f_url.value=''; f_logoUrl.value=''; f_cardImgUrl.value=''; f_btnBn.value=''; f_sumBn.value=''; }
async function saveForce(){ await api('/api/force/save',{method:'POST',body:JSON.stringify({id:Number(f_id.value||0),nameBn:f_bn.value,nameEn:f_en.value,categoryBn:f_catBn.value,website:f_url.value,logoUrl:f_logoUrl.value,cardImageUrl:f_cardImgUrl.value,buttonLabelBn:f_btnBn.value,summaryBn:f_sumBn.value})}); clearForceForm(); toast('বাহিনী সেভ হয়েছে'); await loadState(); }
async function moveForce(idx,delta){
  const ids=STATE.forces.map(f=>String(f.id)); const ni=idx+delta; if(ni<0||ni>=ids.length) return;
  const tmp=ids[idx]; ids[idx]=ids[ni]; ids[ni]=tmp;
  await api('/api/reorder',{method:'POST',body:JSON.stringify({section:'forces',ids})}); toast('ক্রম পরিবর্তন হয়েছে'); await loadState();
}
async function saveGovCat(){ await api('/api/category/save',{method:'POST',body:JSON.stringify({nameBn:gc_bn.value,nameEn:gc_en.value})}); gc_bn.value=''; gc_en.value=''; toast('ক্যাটাগরি যোগ হয়েছে'); await loadState(); }
function editWebsiteById(id){
  const w = (STATE?.websites||[]).find(x=>x.id===id);
  if(w) editWebsite(w);
}
function editWebsite(w){ gw_id.value=w.id; gw_cat.value=w.categoryId; gw_bn.value=w.titleBn; gw_en.value=w.titleEn; gw_url.value=w.url; gw_kw.value=w.keywords||''; gw_bn.scrollIntoView({behavior:'smooth',block:'center'}); }
function clearWebsiteForm(){ gw_id.value=''; gw_bn.value=''; gw_en.value=''; gw_url.value=''; gw_kw.value=''; }
async function saveWebsite(){ await api('/api/website/save',{method:'POST',body:JSON.stringify({id:gw_id.value,categoryId:gw_cat.value,titleBn:gw_bn.value,titleEn:gw_en.value,url:gw_url.value,keywords:gw_kw.value})}); clearWebsiteForm(); toast('পোর্টাল সেভ হয়েছে'); await loadState(); }
function editMinistryById(id){
  const m = (STATE?.ministries||[]).find(x=>x.id===id);
  if(m) editMinistry(m);
}
function editMinistry(m){ m_id.value=m.id; m_bn.value=m.nameBn; m_en.value=m.nameEn; m_url.value=m.url; m_bn.scrollIntoView({behavior:'smooth',block:'center'}); }
async function saveMinistry(){ await api('/api/ministry/save',{method:'POST',body:JSON.stringify({id:m_id.value,nameBn:m_bn.value,nameEn:m_en.value,url:m_url.value})}); m_id.value=''; m_bn.value=''; m_en.value=''; m_url.value=''; toast('মন্ত্রণালয় সেভ হয়েছে'); await loadState(); }
function editUpazilaById(distId, upzId){
  for(const dv of (STATE?.adminUnits||[])){
    const ds = dv.districts.find(d=>d.id===distId);
    if(ds){
      const u = ds.upazilas.find(x=>x.id===upzId);
      if(u){ editUpazila(distId, u); return; }
    }
  }
}
function editUpazila(distId,u){ upz_distId.value=distId; upz_id.value=u.id; upz_bn.value=u.nameBn; upz_en.value=u.nameEn; upz_url.value=u.url||''; document.getElementById('auEditBox').classList.remove('hidden'); document.getElementById('auEditBox').scrollIntoView({behavior:'smooth',block:'center'}); }
async function saveUpazilaUpdate(){ await api('/api/admin-unit/save',{method:'POST',body:JSON.stringify({type:'upazila_update',districtId:upz_distId.value,upazilaId:upz_id.value,nameBn:upz_bn.value,nameEn:upz_en.value,url:upz_url.value})}); document.getElementById('auEditBox').classList.add('hidden'); toast('উপজেলা আপডেট হয়েছে'); await loadState(); }
async function saveHelpline(){ await api('/api/helpline/save',{method:'POST',body:JSON.stringify({number:h_num.value,titleBn:h_bn.value,titleEn:h_en.value,ministryBn:h_minBn.value,filterGroup:h_grp.value})}); toast('হেল্পলাইন সেভ হয়েছে'); await loadState(); }
async function saveSuggestion(){ await api('/api/suggestion/save',{method:'POST',body:JSON.stringify({keyword:s_kw.value,titleBn:s_bn.value,titleEn:s_en.value,targetUrl:s_url.value})}); toast('সাজেশন যোগ হয়েছে'); await loadState(); }
async function delEntity(path,id){ await api(path,{method:'POST',body:JSON.stringify({id})}); toast('মুছে ফেলা হয়েছে'); await loadState(); }
async function delHelpline(number){ await api('/api/helpline/delete',{method:'POST',body:JSON.stringify({number})}); toast('মুছে ফেলা হয়েছে'); await loadState(); }
async function downloadBackup(){
  const headers={'Authorization':'Bearer '+TOKEN};
  const r=await fetch('/api/backup/export',{headers}); const txt=await r.text();
  const a=document.createElement('a'); a.href=URL.createObjectURL(new Blob([txt],{type:'application/json'})); a.download='smart_seba_bd_backup.json'; a.click();
}
async function importBackup(){ await api('/api/backup/import',{method:'POST',body:JSON.stringify({json:bk_json.value})}); toast('ব্যাকআপ ইম্পোর্ট হয়েছে'); await loadState(); }
async function resetAll(){ if(!confirm('সব কাস্টমাইজেশন রিসেট করতে চান?')) return; await api('/api/reset',{method:'POST',body:'{}'}); toast('রিসেট সম্পন্ন'); await loadState(); }
async function changeCreds(){ await api('/api/credentials',{method:'POST',body:JSON.stringify({currentPassword:c_cur.value,newUserId:c_user.value,newPassword:c_pass.value})}); c_cur.value=''; c_pass.value=''; toast('পাসওয়ার্ড আপডেট হয়েছে'); }

if(TOKEN){ showDash(); loadState().catch(()=>showLogin()); }
</script>
</body>
</html>
        """.trimIndent()
    }
}
