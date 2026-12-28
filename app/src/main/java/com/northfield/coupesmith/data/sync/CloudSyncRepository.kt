package com.northfield.coupesmith.data.sync

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.coupesmith.BuildConfig
import com.northfield.coupesmith.domain.model.BarBottle
import com.northfield.coupesmith.domain.model.CocktailSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class CloudAccountState(
    val isFirebaseConfigured: Boolean = false,
    val isSignedIn: Boolean = false,
    val userEmail: String? = null,
    val userId: String? = null,
    val tenantId: String = BuildConfig.FIREBASE_TENANT_ID,
    val databaseId: String = BuildConfig.FIRESTORE_DATABASE_ID,
    val isSyncing: Boolean = false,
    val statusText: String = "",
)

class CloudSyncRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _accountState = MutableStateFlow(
        CloudAccountState(
            isFirebaseConfigured = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false),
        ),
    )
    val accountState: StateFlow<CloudAccountState> = _accountState.asStateFlow()

    private fun authOrNull(): FirebaseAuth? {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }

    private fun firestoreOrNull(): FirebaseFirestore? {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        return runCatching {
            FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)
        }.getOrNull()
    }

    fun refreshSession() {
        val auth = authOrNull()
        val user = auth?.currentUser
        _accountState.value = _accountState.value.copy(
            isFirebaseConfigured = auth != null,
            isSignedIn = user != null,
            userEmail = user?.email,
            userId = user?.uid,
        )
    }

    suspend fun signInWithGoogle(activityContext: Context): Boolean = withContext(Dispatchers.IO) {
        val auth = authOrNull()
        if (auth == null) {
            _accountState.value = _accountState.value.copy(
                statusText = "Cloud sync is in offline preview mode until Firebase config is active.",
            )
            return@withContext false
        }

        val webClientResId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        if (webClientResId == 0) {
            _accountState.value = _accountState.value.copy(
                statusText = "Google OAuth web client ID not bundled yet; using local bar storage.",
            )
            return@withContext false
        }

        val webClientId = context.getString(webClientResId)
        return@withContext runCatching {
            val credentialManager = CredentialManager.create(activityContext)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(activityContext, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleToken = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleToken.idToken, null)
                val authResult = auth.signInWithCredential(firebaseCred).await()
                val user = authResult.user
                _accountState.value = _accountState.value.copy(
                    isSignedIn = user != null,
                    userEmail = user?.email,
                    userId = user?.uid,
                    statusText = "Signed in to tenant ${BuildConfig.FIREBASE_TENANT_ID}.",
                )
                user != null
            } else {
                false
            }
        }.getOrElse { err ->
            _accountState.value = _accountState.value.copy(
                statusText = err.localizedMessage ?: "Google Sign-In canceled.",
            )
            false
        }
    }

    fun signOut() {
        authOrNull()?.signOut()
        _accountState.value = _accountState.value.copy(
            isSignedIn = false,
            userEmail = null,
            userId = null,
            statusText = "Signed out of cloud sync.",
        )
    }

    suspend fun pushBackupSnapshot(
        bottles: List<BarBottle>,
        specs: List<CocktailSpec>,
        useDynamicColor: Boolean,
        preferOz: Boolean,
    ): Boolean = withContext(Dispatchers.IO) {
        val auth = authOrNull()
        val db = firestoreOrNull()
        val uid = auth?.currentUser?.uid
        if (auth == null || db == null || uid == null) {
            _accountState.value = _accountState.value.copy(
                statusText = "Saved locally. Sign in with Google on a configured build to sync to Firestore " +
                    "(${BuildConfig.FIRESTORE_DATABASE_ID}).",
            )
            return@withContext false
        }

        _accountState.value = _accountState.value.copy(isSyncing = true)
        return@withContext runCatching {
            val userRoot = db.collection("users").document(uid)
            val batch = db.batch()
            bottles.take(100).forEach { bottle ->
                val ref = userRoot.collection("records").document("bar_bottles")
                    .collection("items").document(bottle.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to bottle.id,
                        "ingredientKey" to bottle.ingredientKey,
                        "name" to bottle.name,
                        "category" to bottle.category.name,
                        "abvPercent" to bottle.abvPercent,
                        "inStock" to bottle.inStock,
                    ),
                    SetOptions.merge(),
                )
            }
            specs.filter { it.isCustom }.take(100).forEach { spec ->
                val ref = userRoot.collection("records").document("cocktail_specs")
                    .collection("items").document(spec.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to spec.id,
                        "name" to spec.name,
                        "payloadJson" to json.encodeToString(spec),
                        "updatedAtEpochMs" to spec.updatedAtEpochMs,
                    ),
                    SetOptions.merge(),
                )
            }
            val prefRef = userRoot.collection("preferences").document("app")
            batch.set(
                prefRef,
                mapOf(
                    "useDynamicColor" to useDynamicColor,
                    "preferOzUnits" to preferOz,
                    "updatedAtEpochMs" to System.currentTimeMillis(),
                ),
                SetOptions.merge(),
            )
            batch.commit().await()
            _accountState.value = _accountState.value.copy(
                isSyncing = false,
                statusText = "Synced ${bottles.count { it.inStock }} bottles & " +
                    "${specs.count { it.isCustom }} custom specs.",
            )
            true
        }.getOrElse { err ->
            _accountState.value = _accountState.value.copy(
                isSyncing = false,
                statusText = err.localizedMessage ?: "Cloud sync failed; local data preserved.",
            )
            false
        }
    }
}
