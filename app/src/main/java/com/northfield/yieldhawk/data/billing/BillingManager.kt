package com.northfield.yieldhawk.data.billing

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.yieldhawk.BuildConfig
import com.northfield.yieldhawk.domain.model.AppTier
import com.northfield.yieldhawk.domain.model.BillingPlan
import com.northfield.yieldhawk.domain.model.EntitlementState
import com.northfield.yieldhawk.domain.model.ProductOffer
import com.northfield.yieldhawk.domain.model.defaultProductOffers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class BillingManager(
    context: Context,
) : PurchasesUpdatedListener {

    private val appContext = context.applicationContext

    private val internalState = MutableStateFlow(EntitlementState())
    val state: StateFlow<EntitlementState> = internalState.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()
    private var livePlayActivePlan: BillingPlan? = null
    private var debugPreviewEnabled: Boolean = false
    private var hasPendingPurchase: Boolean = false

    private val billingClient: BillingClient? =
        if (!isPlayStoreAvailable()) {
            null
        } else {
            runCatching {
                val pendingParams =
                    PendingPurchasesParams.newBuilder()
                        .enableOneTimeProducts()
                        .enablePrepaidPlans()
                        .build()
                BillingClient.newBuilder(appContext)
                    .setListener(this)
                    .enablePendingPurchases(pendingParams)
                    .enableAutoServiceReconnection()
                    .build()
            }.getOrNull()
        }

    private fun isPlayStoreAvailable(): Boolean =
        runCatching {
            val intent =
                Intent("com.android.vending.billing.InAppBillingService.BIND")
                    .setPackage("com.android.vending")
            appContext.packageManager.resolveService(intent, 0) != null
        }.getOrDefault(false)

    fun startConnection() {
        val client = billingClient ?: return
        if (client.isReady) {
            queryAllProducts()
            refreshPurchases()
            return
        }
        runCatching {
            client.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            queryAllProducts()
                            refreshPurchases()
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        // Auto-reconnection is enabled in Billing Library 8.0.0.
                    }
                },
            )
        }
    }

    fun setDebugProPreview(enabled: Boolean) {
        debugPreviewEnabled = enabled && BuildConfig.DEBUG
        recomputeEntitlement(statusMessage = null)
    }

    fun refreshPurchases(userTriggeredRestore: Boolean = false) {
        val client = billingClient
        if (client == null || !client.isReady) {
            if (userTriggeredRestore) {
                recomputeEntitlement(
                    statusMessage = "Play Store billing unavailable offline; local preview mode remains active.",
                )
            }
            return
        }

        val collected = mutableListOf<Purchase>()
        queryPurchasesForType(client, BillingClient.ProductType.SUBS) { subsPurchases ->
            collected += subsPurchases
            queryPurchasesForType(client, BillingClient.ProductType.INAPP) { inAppPurchases ->
                collected += inAppPurchases
                processPurchases(collected, userTriggeredRestore)
            }
        }
    }

    fun launchPurchase(
        activity: Activity,
        plan: BillingPlan,
    ): String? {
        val client = billingClient
        if (client == null || !client.isReady) {
            return "Google Play Billing is not connected on this device."
        }
        val details =
            productDetailsMap[plan.productId]
                ?: return "Product ${plan.productId} is loading from Play Console."

        val productParamsBuilder =
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(details)

        if (plan != BillingPlan.LIFETIME) {
            val offerToken =
                details.subscriptionOfferDetails?.firstOrNull()?.offerToken
                    ?: return "No active subscription offer found."
            productParamsBuilder.setOfferToken(offerToken)
        }

        val flowParams =
            BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
                .build()

        val result = client.launchBillingFlow(activity, flowParams)
        return if (result.responseCode == BillingClient.BillingResponseCode.OK) {
            null
        } else {
            result.debugMessage.ifBlank { "Unable to open Google Play checkout." }
        }
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                processPurchases(purchases.orEmpty(), userTriggeredRestore = false)
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                recomputeEntitlement(statusMessage = null)
            }
            else -> {
                recomputeEntitlement(
                    statusMessage = billingResult.debugMessage.ifBlank { "Purchase update failed." },
                )
            }
        }
    }

    fun endConnection() {
        runCatching { billingClient?.endConnection() }
    }

    private fun queryAllProducts() {
        val client = billingClient ?: return
        queryProductType(
            client = client,
            productIds = listOf(BillingPlan.MONTHLY.productId, BillingPlan.YEARLY.productId),
            productType = BillingClient.ProductType.SUBS,
        )
        queryProductType(
            client = client,
            productIds = listOf(BillingPlan.LIFETIME.productId),
            productType = BillingClient.ProductType.INAPP,
        )
    }

    private fun queryProductType(
        client: BillingClient,
        productIds: List<String>,
        productType: String,
    ) {
        val products =
            productIds.map { id ->
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(id)
                    .setProductType(productType)
                    .build()
            }
        val params = QueryProductDetailsParams.newBuilder().setProductList(products).build()
        client.queryProductDetailsAsync(params) { billingResult, queryResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                queryResult.productDetailsList.forEach { details ->
                    productDetailsMap[details.productId] = details
                }
                updateOffersFromDetails()
            }
        }
    }

    private fun queryPurchasesForType(
        client: BillingClient,
        productType: String,
        onDone: (List<Purchase>) -> Unit,
    ) {
        val params = QueryPurchasesParams.newBuilder().setProductType(productType).build()
        client.queryPurchasesAsync(params) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                onDone(purchases)
            } else {
                onDone(emptyList())
            }
        }
    }

    private fun processPurchases(
        purchases: List<Purchase>,
        userTriggeredRestore: Boolean,
    ) {
        var matchedPlan: BillingPlan? = null
        var pendingFound = false

        purchases.forEach { purchase ->
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    val plan =
                        BillingPlan.entries.firstOrNull { it.productId in purchase.products }
                    if (plan != null) {
                        matchedPlan = pickHigherPriorityPlan(matchedPlan, plan)
                    }
                    if (!purchase.isAcknowledged) {
                        acknowledge(purchase)
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    pendingFound = true
                }
                else -> Unit
            }
        }

        livePlayActivePlan = matchedPlan
        hasPendingPurchase = pendingFound

        val msg =
            when {
                pendingFound -> "Purchase is pending Play verification."
                userTriggeredRestore && matchedPlan != null -> "Pro entitlement restored."
                userTriggeredRestore -> "No active Play Store Pro purchases found."
                else -> null
            }
        recomputeEntitlement(statusMessage = msg)
    }

    private fun acknowledge(purchase: Purchase) {
        val client = billingClient ?: return
        val params =
            AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
        client.acknowledgePurchase(params) { /* Acknowledged asynchronously */ }
    }

    private fun updateOffersFromDetails() {
        val defaults = defaultProductOffers()
        val merged =
            defaults.map { base ->
                val details = productDetailsMap[base.plan.productId] ?: return@map base
                val livePrice =
                    if (base.plan == BillingPlan.LIFETIME) {
                        details.oneTimePurchaseOfferDetails?.formattedPrice
                    } else {
                        details.subscriptionOfferDetails
                            ?.firstOrNull()
                            ?.pricingPhases
                            ?.pricingPhaseList
                            ?.firstOrNull()
                            ?.formattedPrice
                    }
                if (livePrice.isNullOrBlank()) {
                    base
                } else {
                    ProductOffer(
                        plan = base.plan,
                        title = details.name.ifBlank { base.title },
                        formattedPrice = livePrice,
                        billingPeriodLabel = base.billingPeriodLabel,
                        isBestValue = base.isBestValue,
                    )
                }
            }
        internalState.update { it.copy(offers = merged) }
    }

    private fun recomputeEntitlement(statusMessage: String?) {
        val activePlan = livePlayActivePlan
        val effectiveTier =
            if (activePlan != null || debugPreviewEnabled) {
                AppTier.PRO
            } else {
                AppTier.FREE
            }
        internalState.update { current ->
            current.copy(
                tier = effectiveTier,
                activePlan = activePlan,
                isDebugPreview = debugPreviewEnabled && activePlan == null,
                hasPendingPurchase = hasPendingPurchase,
                statusMessage = statusMessage,
            )
        }
    }

    private fun pickHigherPriorityPlan(
        existing: BillingPlan?,
        candidate: BillingPlan,
    ): BillingPlan =
        when {
            existing == BillingPlan.LIFETIME || candidate == BillingPlan.LIFETIME -> BillingPlan.LIFETIME
            existing == BillingPlan.YEARLY || candidate == BillingPlan.YEARLY -> BillingPlan.YEARLY
            else -> candidate
        }
}
