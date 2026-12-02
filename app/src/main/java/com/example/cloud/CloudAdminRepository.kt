package com.example.cloud

import android.content.Context
import android.util.Log
import com.example.R
import com.example.model.AdminOrderPatch
import com.example.model.AdminUnitPatch
import com.example.model.AppBrandingPatch
import com.example.model.BdUpazilaAdmin
import com.example.model.CitizenServiceCategory
import com.example.model.CitizenServiceItem
import com.example.model.CustomSearchSuggestion
import com.example.model.ForceAgencyItem
import com.example.model.GovCategory
import com.example.model.GovWebsite
import com.example.model.HelplineItem
import com.example.model.MinistryDirectoryItem
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date

data class CloudAdminSnapshot(
    val config: CloudPortalConfig? = null,
    val entries: List<CloudPortalEntry> = emptyList()
)

class CloudAdminRepository(
    private val db: FirebaseFirestore?
) {
    constructor(context: Context) : this(createFirestoreOrNull(context))

    fun isAvailable(): Boolean = db != null

    fun observeLivePortalConfig(): Flow<CloudPortalConfig?> {
        val firestore = db ?: return emptyFlow()
        val path = "$COLLECTION_CONFIG/$DOC_LIVE_DIRECTORY"
        return firestore.collection(COLLECTION_CONFIG)
            .document(DOC_LIVE_DIRECTORY)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) snapshot.toObject(CloudPortalConfig::class.java) else null
            }
            .catch { cause ->
                val firestoreErr = (cause as? CancellationException)?.cause as? FirebaseFirestoreException
                    ?: cause as? FirebaseFirestoreException
                if (firestoreErr != null) {
                    Log.w("CloudAdminRepo", "Config listener error on $path: ${firestoreErr.message}")
                    emit(null)
                } else if (cause is CancellationException) {
                    throw cause
                } else {
                    Log.w("CloudAdminRepo", "Unexpected config stream error: ${cause.message}")
                    emit(null)
                }
            }
    }

    fun observeLivePortalEntries(): Flow<List<CloudPortalEntry>> {
        val firestore = db ?: return emptyFlow()
        return firestore.collection(COLLECTION_ENTRIES)
            .whereEqualTo("active", true)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(CloudPortalEntry::class.java)
                }
            }
            .catch { cause ->
                val firestoreErr = (cause as? CancellationException)?.cause as? FirebaseFirestoreException
                    ?: cause as? FirebaseFirestoreException
                if (firestoreErr != null) {
                    Log.w("CloudAdminRepo", "Entries listener error: ${firestoreErr.message}")
                    emit(emptyList())
                } else if (cause is CancellationException) {
                    throw cause
                } else {
                    Log.w("CloudAdminRepo", "Unexpected entries stream error: ${cause.message}")
                    emit(emptyList())
                }
            }
    }

    fun observeUserProfile(uid: String): Flow<CloudUserProfile?> {
        val firestore = db ?: return emptyFlow()
        if (uid.isBlank()) return emptyFlow()
        return firestore.collection(COLLECTION_USERS)
            .document(uid)
            .snapshots()
            .map { snap -> if (snap.exists()) snap.toObject(CloudUserProfile::class.java) else null }
            .catch { cause ->
                if (cause is CancellationException && cause.cause !is FirebaseFirestoreException) throw cause
                Log.w("CloudAdminRepo", "User profile listener error: ${cause.message}")
                emit(null)
            }
    }

    suspend fun hasAdminRoleRecord(uid: String): Boolean {
        val firestore = db ?: return false
        if (uid.isBlank()) return false
        return runCatching {
            firestore.collection(COLLECTION_ADMINS).document(uid).get().await().exists()
        }.getOrDefault(false)
    }

    suspend fun syncUserProfile(
        uid: String,
        email: String?,
        displayName: String?,
        banglaFontKey: String?,
        englishFontKey: String?,
        pinnedIds: List<String>,
        bookmarkedIds: List<String>
    ): Result<Unit> {
        val firestore = db ?: return Result.failure(IllegalStateException("Firestore unavailable"))
        val path = "$COLLECTION_USERS/$uid"
        return try {
            val docRef = firestore.collection(COLLECTION_USERS).document(uid)
            val existing = docRef.get().await()
            val existingCreatedAt = existing.getDate("createdAt")
            val profile = CloudUserProfile(
                userId = uid,
                email = email?.take(256),
                displayName = displayName?.take(120),
                banglaFontKey = banglaFontKey?.takeIf { it in VALID_BANGLA_FONTS },
                englishFontKey = englishFontKey?.takeIf { it in VALID_ENGLISH_FONTS },
                pinnedIds = pinnedIds.take(100),
                bookmarkedIds = bookmarkedIds.take(300)
            )
            docRef.set(profile.toFirestoreMap(existingCreatedAt)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("CloudAdminRepo", "Failed syncing user profile $path", e)
            Result.failure(e)
        }
    }

    suspend fun publishAdminBundle(
        adminUid: String,
        branding: AppBrandingPatch,
        orderPatch: AdminOrderPatch,
        deletedKeys: Set<String>,
        customCategories: List<GovCategory>,
        customWebsites: List<GovWebsite>,
        customCitizenCategories: List<CitizenServiceCategory>,
        customCitizenServices: List<CitizenServiceItem>,
        customForces: List<ForceAgencyItem>,
        customMinistries: List<MinistryDirectoryItem>,
        customHelplines: List<HelplineItem>,
        customSuggestions: List<CustomSearchSuggestion>,
        adminUnitPatch: AdminUnitPatch
    ): Result<Int> {
        val firestore = db ?: return Result.failure(IllegalStateException("Firestore unavailable"))
        if (adminUid.isBlank()) {
            return Result.failure(IllegalStateException("Google Admin sign-in required"))
        }

        val configPath = "$COLLECTION_CONFIG/$DOC_LIVE_DIRECTORY"
        return try {
            val configRef = firestore.collection(COLLECTION_CONFIG).document(DOC_LIVE_DIRECTORY)
            val existingConfigSnap = configRef.get().await()
            val existingCreatedAt = existingConfigSnap.getDate("createdAt")
            val nextVersion = (existingConfigSnap.getLong("version") ?: 0L) + 1L

            val banglaKey = branding.banglaFontKey?.takeIf { it in VALID_BANGLA_FONTS } ?: "noto_sans_bengali"
            val englishKey = branding.englishFontKey?.takeIf { it in VALID_ENGLISH_FONTS } ?: "plus_jakarta_sans"

            val logoForCloud = branding.customAppLogoPath?.takeIf {
                (it.startsWith("http://", true) || it.startsWith("https://", true) || it.startsWith("data:image", true)) &&
                    it.length <= 240_000
            }
            val sealForCloud = branding.customGovtSealUrlSafe(branding.customGovtSealPath)

            val config = CloudPortalConfig(
                updatedByUid = adminUid,
                version = nextVersion,
                appNameBn = branding.appNameBn?.take(120),
                appNameEn = branding.appNameEn?.take(120),
                taglineBn = branding.taglineBn?.take(200),
                taglineEn = branding.taglineEn?.take(200),
                disclaimerBn = branding.disclaimerBn?.take(2500),
                disclaimerEn = branding.disclaimerEn?.take(2500),
                primarySourceUrl = branding.primarySourceUrl?.take(300),
                sourceDataDescBn = branding.sourceDataDescBn?.take(1500),
                sourceDataDescEn = branding.sourceDataDescEn?.take(1500),
                sourceDataRefBn = branding.sourceDataRefBn?.take(1500),
                sourceDataRefEn = branding.sourceDataRefEn?.take(1500),
                banglaFontKey = banglaKey,
                englishFontKey = englishKey,
                customAppLogoUrl = logoForCloud,
                customGovtSealUrl = sealForCloud,
                deletedKeys = deletedKeys.take(500),
                categoryOrder = orderPatch.categoryOrder.take(100),
                websiteOrder = orderPatch.websiteOrder.take(500),
                citizenCategoryOrder = orderPatch.citizenCategoryOrder.take(100),
                citizenServiceOrder = orderPatch.citizenServiceOrder.take(300),
                forceOrder = orderPatch.forceOrder.take(100),
                ministryOrder = orderPatch.ministryOrder.take(150)
            )
            configRef.set(config.toFirestoreMap(existingCreatedAt)).await()

            val desiredEntries = buildCloudEntries(
                adminUid = adminUid,
                customCategories = customCategories,
                customWebsites = customWebsites,
                customCitizenCategories = customCitizenCategories,
                customCitizenServices = customCitizenServices,
                customForces = customForces,
                customMinistries = customMinistries,
                customHelplines = customHelplines,
                customSuggestions = customSuggestions,
                adminUnitPatch = adminUnitPatch
            )

            val existingSnap = firestore.collection(COLLECTION_ENTRIES).get().await()
            val existingById = existingSnap.documents.associateBy { it.id }

            // Upsert active entries in batches
            val batch = firestore.batch()
            var ops = 0
            for ((docId, entry) in desiredEntries) {
                val createdAt: Date? = existingById[docId]?.getDate("createdAt")
                val ref = firestore.collection(COLLECTION_ENTRIES).document(docId)
                batch.set(ref, entry.toFirestoreMap(createdAt))
                ops++
                if (ops >= 400) break
            }
            // Remove entries no longer present locally
            for ((docId, _) in existingById) {
                if (docId !in desiredEntries && ops < 450) {
                    batch.delete(firestore.collection(COLLECTION_ENTRIES).document(docId))
                    ops++
                }
            }
            if (ops > 0) {
                batch.commit().await()
            }
            Result.success(desiredEntries.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("CloudAdminRepo", "Publish failed at $configPath", e)
            Result.failure(e)
        }
    }

    private fun AppBrandingPatch.customGovtSealUrlSafe(path: String?): String? =
        path?.takeIf {
            (it.startsWith("http://", true) || it.startsWith("https://", true) || it.startsWith("data:image", true)) &&
                it.length <= 240_000
        }

    private fun buildCloudEntries(
        adminUid: String,
        customCategories: List<GovCategory>,
        customWebsites: List<GovWebsite>,
        customCitizenCategories: List<CitizenServiceCategory>,
        customCitizenServices: List<CitizenServiceItem>,
        customForces: List<ForceAgencyItem>,
        customMinistries: List<MinistryDirectoryItem>,
        customHelplines: List<HelplineItem>,
        customSuggestions: List<CustomSearchSuggestion>,
        adminUnitPatch: AdminUnitPatch
    ): Map<String, CloudPortalEntry> {
        val out = linkedMapOf<String, CloudPortalEntry>()

        fun docId(prefix: String, raw: String): String {
            val clean = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            return "${prefix}_$clean".take(128)
        }

        customCategories.forEach { c ->
            val id = docId("cat", c.id)
            out[id] = CloudPortalEntry(
                entryType = "category",
                entityId = c.id.take(128),
                titleBn = c.nameBn.take(250),
                titleEn = c.nameEn.take(250),
                subtitleBn = c.shortDescBn.take(500),
                subtitleEn = c.shortDescEn.take(500),
                urgent = c.isAmberAccent,
                officeDirectory = c.isOfficeDirectory,
                active = true,
                updatedByUid = adminUid
            )
        }

        customWebsites.forEach { w ->
            val id = docId("site", w.id)
            out[id] = CloudPortalEntry(
                entryType = "website",
                entityId = w.id.take(128),
                parentId = w.categoryId.take(128),
                titleBn = w.titleBn.take(250),
                titleEn = w.titleEn.take(250),
                subtitleBn = w.descriptionBn.take(500),
                subtitleEn = w.description.take(500),
                categoryBn = w.categoryNameBn.take(120),
                categoryEn = w.categoryNameEn.take(120),
                url = w.url.take(500),
                keywords = w.keywords.take(30),
                popular = w.popular,
                urgent = w.isAmberAccent,
                active = true,
                updatedByUid = adminUid
            )
        }

        customCitizenCategories.forEach { c ->
            val id = docId("citcat", c.id)
            out[id] = CloudPortalEntry(
                entryType = "citizen_category",
                entityId = c.id.take(128),
                titleBn = c.categoryBn.take(250),
                titleEn = c.categoryEn.take(250),
                urgent = c.urgent,
                orderIndex = c.orderIndex.coerceIn(0, 100000),
                active = true,
                updatedByUid = adminUid
            )
        }

        customCitizenServices.forEach { s ->
            val id = docId("citsvc", s.id)
            out[id] = CloudPortalEntry(
                entryType = "citizen_service",
                entityId = s.id.take(128),
                parentId = s.categoryId.take(128),
                titleBn = s.nameBn.take(250),
                titleEn = s.nameEn.take(250),
                subtitleBn = s.departmentBn.take(500),
                subtitleEn = s.departmentEn.take(500),
                categoryBn = s.categoryBn.take(120),
                categoryEn = s.categoryEn.take(120),
                url = s.url.take(500),
                hotline = s.hotline.takeIf { it.isNotBlank() }?.take(60),
                buttonLabelBn = s.buttonLabelBn.takeIf { it.isNotBlank() }?.take(60),
                buttonLabelEn = s.buttonLabelEn.takeIf { it.isNotBlank() }?.take(60),
                orderIndex = s.orderIndex.coerceIn(0, 100000),
                active = true,
                updatedByUid = adminUid
            )
        }

        customForces.forEach { f ->
            val id = docId("force", f.id.toString())
            out[id] = CloudPortalEntry(
                entryType = "force",
                entityId = f.id.toString(),
                titleBn = f.nameBn.take(250),
                titleEn = f.nameEn.take(250),
                subtitleBn = f.summaryBn.take(500),
                subtitleEn = f.summaryEn.take(500),
                categoryBn = f.categoryBn.take(120),
                categoryEn = f.categoryEn.take(120),
                url = f.website.take(500),
                logoUrl = f.logoUrl.takeIf { it.startsWith("http") || it.startsWith("data:image") }?.take(240_000),
                cardImageUrl = f.cardImageUrl.takeIf { it.startsWith("http") || it.startsWith("data:image") }?.take(240_000),
                buttonLabelBn = f.buttonLabelBn.takeIf { it.isNotBlank() }?.take(60),
                buttonLabelEn = f.buttonLabelEn.takeIf { it.isNotBlank() }?.take(60),
                orderIndex = f.orderIndex.coerceIn(0, 100000),
                active = true,
                updatedByUid = adminUid
            )
        }

        customMinistries.forEach { m ->
            val id = docId("min", m.id)
            out[id] = CloudPortalEntry(
                entryType = "ministry",
                entityId = m.id.take(128),
                titleBn = m.nameBn.take(250),
                titleEn = m.nameEn.take(250),
                url = m.url.take(500),
                orderIndex = m.orderIndex.coerceIn(0, 100000),
                active = true,
                updatedByUid = adminUid
            )
        }

        customHelplines.forEach { h ->
            val id = docId("helpline", h.number)
            out[id] = CloudPortalEntry(
                entryType = "helpline",
                entityId = h.number.take(128),
                titleBn = h.titleBn.take(250),
                titleEn = h.titleEn.take(250),
                subtitleBn = h.descriptionBn.take(500),
                subtitleEn = h.descriptionEn.take(500),
                categoryBn = h.ministryBn.take(120),
                categoryEn = h.ministryEn.take(120),
                hotline = h.number.take(60),
                filterGroup = h.filterGroup.name.take(40),
                keywords = h.keywords.take(30),
                active = true,
                updatedByUid = adminUid
            )
        }

        customSuggestions.forEach { s ->
            val id = docId("sug", s.id)
            out[id] = CloudPortalEntry(
                entryType = "suggestion",
                entityId = s.id.take(128),
                titleBn = s.titleBn.take(250),
                titleEn = s.titleEn.take(250),
                subtitleBn = s.subtitleBn.take(500),
                subtitleEn = s.subtitleEn.take(500),
                url = s.targetUrl.take(500),
                buttonLabelBn = s.badgeBn.take(60),
                buttonLabelEn = s.badgeEn.take(60),
                keywords = listOf(s.keyword.take(60)),
                active = true,
                updatedByUid = adminUid
            )
        }

        adminUnitPatch.upazilaOverrides.forEach { (_, u) ->
            val id = docId("upzov", u.id)
            out[id] = CloudPortalEntry(
                entryType = "upazila_override",
                entityId = u.id.take(128),
                titleBn = u.nameBn.take(250),
                titleEn = u.nameEn.take(250),
                url = u.url.take(500),
                keywords = u.unions.take(30),
                active = true,
                updatedByUid = adminUid
            )
        }

        adminUnitPatch.addedUpazilas.forEach { (distId, list) ->
            list.forEach { u ->
                val id = docId("upzadd", u.id)
                out[id] = CloudPortalEntry(
                    entryType = "upazila_add",
                    entityId = u.id.take(128),
                    parentId = distId.take(128),
                    titleBn = u.nameBn.take(250),
                    titleEn = u.nameEn.take(250),
                    url = u.url.take(500),
                    active = true,
                    updatedByUid = adminUid
                )
            }
        }

        return out
    }

    companion object {
        const val COLLECTION_CONFIG = "public_portal_config"
        const val DOC_LIVE_DIRECTORY = "live_directory"
        const val COLLECTION_ENTRIES = "public_portal_entries"
        const val COLLECTION_ADMINS = "admins"
        const val COLLECTION_USERS = "users"

        val VALID_BANGLA_FONTS = setOf(
            "noto_sans_bengali",
            "hind_siliguri",
            "baloo_da_2",
            "tiro_bangla"
        )
        val VALID_ENGLISH_FONTS = setOf(
            "plus_jakarta_sans",
            "roboto",
            "inter",
            "poppins"
        )

        fun createFirestoreOrNull(context: Context): FirebaseFirestore? = runCatching {
            val appCtx = context.applicationContext
            if (FirebaseApp.getApps(appCtx).isEmpty()) {
                FirebaseApp.initializeApp(appCtx)
            }
            val dbId = appCtx.getString(R.string.firestore_database_id)
            FirebaseFirestore.getInstance(dbId)
        }.getOrNull()
    }
}
