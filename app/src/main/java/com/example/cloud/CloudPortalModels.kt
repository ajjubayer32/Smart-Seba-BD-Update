package com.example.cloud

import androidx.annotation.Keep
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

@Keep
@IgnoreExtraProperties
data class CloudPortalConfig(
    @DocumentId val id: String = "",
    val updatedByUid: String = "",
    val version: Long = 1L,
    val appNameBn: String? = null,
    val appNameEn: String? = null,
    val taglineBn: String? = null,
    val taglineEn: String? = null,
    val disclaimerBn: String? = null,
    val disclaimerEn: String? = null,
    val primarySourceUrl: String? = null,
    val sourceDataDescBn: String? = null,
    val sourceDataDescEn: String? = null,
    val sourceDataRefBn: String? = null,
    val sourceDataRefEn: String? = null,
    val banglaFontKey: String = "noto_sans_bengali",
    val englishFontKey: String = "plus_jakarta_sans",
    val customAppLogoUrl: String? = null,
    val customGovtSealUrl: String? = null,
    val deletedKeys: List<String> = emptyList(),
    val categoryOrder: List<String> = emptyList(),
    val websiteOrder: List<String> = emptyList(),
    val citizenCategoryOrder: List<String> = emptyList(),
    val citizenServiceOrder: List<String> = emptyList(),
    val forceOrder: List<Int> = emptyList(),
    val ministryOrder: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Date? = null,
    @ServerTimestamp val updatedAt: Date? = null
) {
    fun toFirestoreMap(existingCreatedAt: Date?): Map<String, Any> =
        mapOf(
            "updatedByUid" to updatedByUid,
            "version" to version,
            "appNameBn" to appNameBn,
            "appNameEn" to appNameEn,
            "taglineBn" to taglineBn,
            "taglineEn" to taglineEn,
            "disclaimerBn" to disclaimerBn,
            "disclaimerEn" to disclaimerEn,
            "primarySourceUrl" to primarySourceUrl,
            "sourceDataDescBn" to sourceDataDescBn,
            "sourceDataDescEn" to sourceDataDescEn,
            "sourceDataRefBn" to sourceDataRefBn,
            "sourceDataRefEn" to sourceDataRefEn,
            "banglaFontKey" to banglaFontKey,
            "englishFontKey" to englishFontKey,
            "customAppLogoUrl" to customAppLogoUrl,
            "customGovtSealUrl" to customGovtSealUrl,
            "deletedKeys" to deletedKeys,
            "categoryOrder" to categoryOrder,
            "websiteOrder" to websiteOrder,
            "citizenCategoryOrder" to citizenCategoryOrder,
            "citizenServiceOrder" to citizenServiceOrder,
            "forceOrder" to forceOrder,
            "ministryOrder" to ministryOrder,
            "createdAt" to (existingCreatedAt ?: FieldValue.serverTimestamp()),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class CloudPortalEntry(
    @DocumentId val id: String = "",
    val entryType: String = "",
    val entityId: String = "",
    val parentId: String? = null,
    val titleBn: String? = null,
    val titleEn: String? = null,
    val subtitleBn: String? = null,
    val subtitleEn: String? = null,
    val url: String? = null,
    val logoUrl: String? = null,
    val cardImageUrl: String? = null,
    val hotline: String? = null,
    val buttonLabelBn: String? = null,
    val buttonLabelEn: String? = null,
    val categoryBn: String? = null,
    val categoryEn: String? = null,
    val filterGroup: String? = null,
    val keywords: List<String> = emptyList(),
    val urgent: Boolean? = null,
    val popular: Boolean? = null,
    val officeDirectory: Boolean? = null,
    val orderIndex: Int? = null,
    val active: Boolean = true,
    val updatedByUid: String = "",
    @ServerTimestamp val createdAt: Date? = null,
    @ServerTimestamp val updatedAt: Date? = null
) {
    fun toFirestoreMap(existingCreatedAt: Date?): Map<String, Any> =
        mapOf(
            "entryType" to entryType,
            "entityId" to entityId,
            "parentId" to parentId,
            "titleBn" to titleBn,
            "titleEn" to titleEn,
            "subtitleBn" to subtitleBn,
            "subtitleEn" to subtitleEn,
            "url" to url,
            "logoUrl" to logoUrl,
            "cardImageUrl" to cardImageUrl,
            "hotline" to hotline,
            "buttonLabelBn" to buttonLabelBn,
            "buttonLabelEn" to buttonLabelEn,
            "categoryBn" to categoryBn,
            "categoryEn" to categoryEn,
            "filterGroup" to filterGroup,
            "keywords" to keywords.take(30),
            "urgent" to urgent,
            "popular" to popular,
            "officeDirectory" to officeDirectory,
            "orderIndex" to orderIndex,
            "active" to active,
            "updatedByUid" to updatedByUid,
            "createdAt" to (existingCreatedAt ?: FieldValue.serverTimestamp()),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String? = null,
    val displayName: String? = null,
    val banglaFontKey: String? = null,
    val englishFontKey: String? = null,
    val pinnedIds: List<String> = emptyList(),
    val bookmarkedIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Date? = null,
    @ServerTimestamp val updatedAt: Date? = null
) {
    fun toFirestoreMap(existingCreatedAt: Date?): Map<String, Any> =
        mapOf(
            "userId" to userId,
            "email" to email,
            "displayName" to displayName,
            "banglaFontKey" to banglaFontKey,
            "englishFontKey" to englishFontKey,
            "pinnedIds" to pinnedIds.take(100),
            "bookmarkedIds" to bookmarkedIds.take(300),
            "createdAt" to (existingCreatedAt ?: FieldValue.serverTimestamp()),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }.mapValues { it.value!! }
}
