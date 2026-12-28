package com.northfield.yieldhawk.data.sync

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.yieldhawk.BuildConfig
import com.northfield.yieldhawk.domain.model.CloudSyncState
import com.northfield.yieldhawk.domain.model.PropertyDeal
import com.northfield.yieldhawk.domain.model.RehabLineItem
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await

class CloudSyncRepository(
    private val context: Context,
) {
    private val appContext = context.applicationContext
    private val internalState =
        MutableStateFlow(
            CloudSyncState(
                isFirebaseConfigured = isFirebaseInitialized(),
            ),
        )
    val state: StateFlow<CloudSyncState> = internalState.asStateFlow()

    fun refreshAuthState(lastSyncedEpochMs: Long?) {
        val configured = isFirebaseInitialized()
        val user = if (configured) getTenantAuth()?.currentUser else null
        internalState.update {
            it.copy(
                isFirebaseConfigured = configured,
                isSignedIn = user != null,
                userEmail = user?.email,
                userDisplayName = user?.displayName,
                lastSyncedEpochMs = lastSyncedEpochMs ?: it.lastSyncedEpochMs,
            )
        }
    }

    suspend fun signInWithGoogle(activityContext: Context): Result<String> {
        if (!isFirebaseInitialized()) {
            val msg = "Cloud sync is unavailable in offline/unprovisioned builds."
            internalState.update { it.copy(statusMessage = msg) }
            return Result.failure(IllegalStateException(msg))
        }
        val webClientIdRes =
            appContext.resources.getIdentifier("default_web_client_id", "string", appContext.packageName)
        val webClientId = if (webClientIdRes != 0) appContext.getString(webClientIdRes) else ""
        if (webClientId.isBlank()) {
            val msg = "Google Sign-In OAuth client is not configured for this build yet."
            internalState.update { it.copy(statusMessage = msg) }
            return Result.failure(IllegalStateException(msg))
        }

        return try {
            val googleIdOption =
                GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .setAutoSelectEnabled(false)
                    .build()
            val request =
                GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()
            val credentialManager = CredentialManager.create(activityContext)
            val result = credentialManager.getCredential(activityContext, request)
            val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val auth = getTenantAuth() ?: error("FirebaseAuth unavailable")
            val authResult = auth.signInWithCredential(firebaseCred).await()
            val user = authResult.user
            internalState.update {
                it.copy(
                    isSignedIn = user != null,
                    userEmail = user?.email,
                    userDisplayName = user?.displayName,
                    statusMessage = "Signed in as ${user?.email ?: "Pro Investor"}",
                )
            }
            Result.success(user?.uid.orEmpty())
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialException) {
            handleAuthFailure(e)
        } catch (e: FirebaseException) {
            handleAuthFailure(e)
        } catch (e: IllegalStateException) {
            handleAuthFailure(e)
        }
    }

    private fun handleAuthFailure(e: Exception): Result<String> {
        val msg = e.localizedMessage ?: "Google sign-in failed."
        internalState.update { it.copy(statusMessage = msg) }
        return Result.failure(e)
    }

    fun signOut() {
        if (isFirebaseInitialized()) {
            runCatching { getTenantAuth()?.signOut() }
        }
        internalState.update {
            it.copy(
                isSignedIn = false,
                userEmail = null,
                userDisplayName = null,
                statusMessage = "Signed out of cloud sync.",
            )
        }
    }

    suspend fun syncPortfolioToCloud(
        deals: List<PropertyDeal>,
        rehabItems: List<RehabLineItem>,
        dynamicColorEnabled: Boolean,
    ): Result<Long> {
        if (!isFirebaseInitialized()) {
            val msg = "Cloud sync skipped: Firebase is unconfigured in this offline build."
            internalState.update { it.copy(statusMessage = msg) }
            return Result.failure(IllegalStateException(msg))
        }
        val auth = getTenantAuth()
        val uid = auth?.currentUser?.uid
        if (uid.isNullOrBlank()) {
            val msg = "Sign in with Google first to sync your deal room."
            internalState.update { it.copy(statusMessage = msg) }
            return Result.failure(IllegalStateException(msg))
        }

        internalState.update { it.copy(isSyncing = true, statusMessage = "Syncing ${deals.size} deals...") }
        return try {
            val db = FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)
            val userRoot = db.collection("users").document(uid)
            val now = System.currentTimeMillis()

            deals.forEach { deal ->
                val map =
                    mapOf(
                        "id" to deal.id,
                        "title" to deal.title,
                        "address" to deal.address,
                        "strategy" to deal.strategy.name,
                        "purchasePrice" to deal.purchasePrice,
                        "afterRepairValue" to deal.afterRepairValue,
                        "rehabCost" to deal.rehabCost,
                        "monthlyGrossRent" to deal.monthlyGrossRent,
                        "vacancyPct" to deal.vacancyPct,
                        "annualPropertyTax" to deal.annualPropertyTax,
                        "annualInsurance" to deal.annualInsurance,
                        "interestRatePct" to deal.interestRatePct,
                        "refiLtvPct" to deal.refiLtvPct,
                        "updatedAtEpochMs" to deal.updatedAtEpochMs,
                    )
                userRoot
                    .collection("records")
                    .document("property_deals")
                    .collection("items")
                    .document(deal.id)
                    .set(map, SetOptions.merge())
                    .await()
            }

            rehabItems.forEach { item ->
                val map =
                    mapOf(
                        "id" to item.id,
                        "dealId" to item.dealId,
                        "category" to item.category.name,
                        "title" to item.title,
                        "estimatedCost" to item.estimatedCost,
                        "quantity" to item.quantity,
                        "isCompleted" to item.isCompleted,
                    )
                userRoot
                    .collection("records")
                    .document("rehab_scopes")
                    .collection("items")
                    .document(item.id)
                    .set(map, SetOptions.merge())
                    .await()
            }

            userRoot
                .collection("preferences")
                .document("settings")
                .set(
                    mapOf(
                        "dynamicColorEnabled" to dynamicColorEnabled,
                        "lastSyncedEpochMs" to now,
                    ),
                    SetOptions.merge(),
                )
                .await()

            internalState.update {
                it.copy(
                    isSyncing = false,
                    lastSyncedEpochMs = now,
                    statusMessage = "Synced ${deals.size} deals & ${rehabItems.size} rehab lines.",
                )
            }
            Result.success(now)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseException) {
            handleSyncFailure(e)
        } catch (e: IOException) {
            handleSyncFailure(e)
        } catch (e: IllegalStateException) {
            handleSyncFailure(e)
        }
    }

    private fun handleSyncFailure(e: Exception): Result<Long> {
        internalState.update {
            it.copy(
                isSyncing = false,
                statusMessage = e.localizedMessage ?: "Cloud sync failed.",
            )
        }
        return Result.failure(e)
    }

    private fun isFirebaseInitialized(): Boolean =
        runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)

    private fun getTenantAuth(): FirebaseAuth? =
        runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
}
