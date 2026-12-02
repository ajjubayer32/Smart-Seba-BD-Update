package com.example.cloud

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONObject

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE
}

fun handleFirestoreError(
    error: Exception,
    operationType: OperationType,
    path: String,
    auth: FirebaseAuth? = runCatching { FirebaseAuth.getInstance() }.getOrNull()
): Nothing {
    val currentUser = runCatching { auth?.currentUser }.getOrNull()
    val payload = JSONObject().apply {
        put("error", error.message ?: error::class.java.simpleName)
        put("operationType", operationType.name.lowercase())
        put("path", path)
        put("authInfo", JSONObject().apply {
            put("userId", currentUser?.uid ?: JSONObject.NULL)
            put("email", currentUser?.email ?: JSONObject.NULL)
            put("emailVerified", currentUser?.isEmailVerified ?: false)
            val providers = currentUser?.providerData?.map { p ->
                JSONObject().apply {
                    put("providerId", p.providerId)
                    put("uid", p.uid)
                    put("displayName", p.displayName ?: JSONObject.NULL)
                    put("email", p.email ?: JSONObject.NULL)
                }
            }.orEmpty()
            put("providerInfo", providers)
        })
    }
    Log.e("FirestoreError", payload.toString(), error)
    throw RuntimeException("FirestoreError [${operationType.name} $path]: ${error.message}", error)
}
