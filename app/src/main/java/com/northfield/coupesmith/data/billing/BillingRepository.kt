package com.northfield.coupesmith.data.billing

import android.app.Activity
import android.content.Context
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
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ProPlan(
    val productId: String,
    val isSubscription: Boolean,
    val fallbackPriceLabel: String,
) {
    MONTHLY("coupesmith_pro_monthly", true, "$3.99/mo"),
    YEARLY("coupesmith_pro_yearly", true, "$24.99/yr"),
    LIFETIME("coupesmith_pro_lifetime", false, "$49.99"),
}

enum class BillingNotice {
    NONE,
    PURCHASE_PENDING,
    PURCHASE_VERIFIED,
    RESTORED_PRO,
    NOTHING_TO_RESTORE,
    STORE_UNAVAILABLE,
    USER_CANCELED,
}

data class BillingSnapshot(
    val hasPlayProEntitlement: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val isStoreConnected: Boolean = false,
    val priceByProductId: Map<String, String> = ProPlan.entries.associate { it.productId to it.fallbackPriceLabel },
    val activeProductIds: Set<String> = emptySet(),
    val notice: BillingNotice = BillingNotice.NONE,
)

class BillingRepository(context: Context) : PurchasesUpdatedListener {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _snapshot = MutableStateFlow(BillingSnapshot())
    val snapshot: StateFlow<BillingSnapshot> = _snapshot.asStateFlow()

    private val productDetailsById = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    fun connectAndRefresh() {
        if (billingClient.isReady) {
            scope.launch {
                queryCatalog()
                reconcilePurchases(notifyIfEmpty = false)
            }
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            _snapshot.update { it.copy(isStoreConnected = true) }
                            scope.launch {
                                queryCatalog()
                                reconcilePurchases(notifyIfEmpty = false)
                            }
                        } else {
                            _snapshot.update { it.copy(isStoreConnected = false) }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _snapshot.update { it.copy(isStoreConnected = false) }
                    }
                },
            )
        }.onFailure {
            _snapshot.update { it.copy(isStoreConnected = false) }
        }
    }

    fun onResumeRefresh() {
        if (billingClient.isReady) {
            scope.launch { reconcilePurchases(notifyIfEmpty = false) }
        } else {
            connectAndRefresh()
        }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            _snapshot.update { it.copy(notice = BillingNotice.STORE_UNAVAILABLE) }
            connectAndRefresh()
            return
        }
        scope.launch { reconcilePurchases(notifyIfEmpty = true) }
    }

    fun clearNotice() {
        _snapshot.update { it.copy(notice = BillingNotice.NONE) }
    }

    fun launchPurchase(activity: Activity, plan: ProPlan): Boolean {
        val flowParams = buildBillingFlowParams(plan)
        if (flowParams == null) {
            _snapshot.update { it.copy(notice = BillingNotice.STORE_UNAVAILABLE) }
            if (!billingClient.isReady) connectAndRefresh()
            return false
        }
        val result = billingClient.launchBillingFlow(activity, flowParams)
        return result.responseCode == BillingClient.BillingResponseCode.OK
    }

    private fun buildBillingFlowParams(plan: ProPlan): BillingFlowParams? {
        val details = productDetailsById[plan.productId]
        val offerToken = if (plan.isSubscription) {
            details?.subscriptionOfferDetails?.firstOrNull()?.offerToken
        } else {
            null
        }
        val canLaunch = billingClient.isReady &&
            details != null &&
            (!plan.isSubscription || !offerToken.isNullOrBlank())
        return if (!canLaunch || details == null) {
            null
        } else {
            val builder = BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(details)
            if (!offerToken.isNullOrBlank()) builder.setOfferToken(offerToken)
            BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(builder.build())).build()
        }
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: List<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                scope.launch { handlePurchases(purchases.orEmpty(), notifyVerified = true) }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _snapshot.update { it.copy(notice = BillingNotice.USER_CANCELED) }
            }
            else -> {
                _snapshot.update { it.copy(notice = BillingNotice.STORE_UNAVAILABLE) }
            }
        }
    }

    private suspend fun queryCatalog() {
        val subsList = ProPlan.entries.filter { it.isSubscription }.map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it.productId)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val inAppList = ProPlan.entries.filterNot { it.isSubscription }.map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it.productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }

        val updatedPrices = _snapshot.value.priceByProductId.toMutableMap()
        if (subsList.isNotEmpty()) {
            val subsRes = billingClient.queryProductDetails(
                QueryProductDetailsParams.newBuilder().setProductList(subsList).build(),
            )
            subsRes.productDetailsList.orEmpty().forEach { details ->
                productDetailsById[details.productId] = details
                val price = details.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.firstOrNull()
                    ?.formattedPrice
                if (!price.isNullOrBlank()) updatedPrices[details.productId] = price
            }
        }
        if (inAppList.isNotEmpty()) {
            val inAppRes = billingClient.queryProductDetails(
                QueryProductDetailsParams.newBuilder().setProductList(inAppList).build(),
            )
            inAppRes.productDetailsList.orEmpty().forEach { details ->
                productDetailsById[details.productId] = details
                val price = details.oneTimePurchaseOfferDetails?.formattedPrice
                if (!price.isNullOrBlank()) updatedPrices[details.productId] = price
            }
        }
        _snapshot.update { it.copy(priceByProductId = updatedPrices) }
    }

    private suspend fun reconcilePurchases(notifyIfEmpty: Boolean) {
        val subsResult = billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build(),
        )
        val inAppResult = billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build(),
        )
        val all = subsResult.purchasesList + inAppResult.purchasesList
        handlePurchases(all, notifyVerified = notifyIfEmpty)
        if (notifyIfEmpty && all.none { it.purchaseState == Purchase.PurchaseState.PURCHASED }) {
            _snapshot.update { it.copy(notice = BillingNotice.NOTHING_TO_RESTORE) }
        }
    }

    private suspend fun handlePurchases(purchases: List<Purchase>, notifyVerified: Boolean) {
        val validIds = ProPlan.entries.map { it.productId }.toSet()
        val activeIds = mutableSetOf<String>()
        var anyPending = false

        purchases.forEach { purchase ->
            val matchedProducts = purchase.products.filter { it in validIds }
            if (matchedProducts.isNotEmpty() && processPurchaseState(purchase, matchedProducts, activeIds)) {
                anyPending = true
            }
        }

        val hasPro = activeIds.isNotEmpty()
        val nextNotice = when {
            anyPending -> BillingNotice.PURCHASE_PENDING
            hasPro && notifyVerified -> BillingNotice.RESTORED_PRO
            else -> _snapshot.value.notice
        }

        _snapshot.update {
            it.copy(
                hasPlayProEntitlement = hasPro,
                hasPendingPurchase = anyPending,
                activeProductIds = activeIds,
                notice = nextNotice,
            )
        }
    }

    private suspend fun processPurchaseState(
        purchase: Purchase,
        matchedProducts: List<String>,
        activeIds: MutableSet<String>,
    ): Boolean = when (purchase.purchaseState) {
        Purchase.PurchaseState.PURCHASED -> {
            if (ensureAcknowledged(purchase)) activeIds.addAll(matchedProducts)
            false
        }
        Purchase.PurchaseState.PENDING -> true
        else -> false
    }

    private suspend fun ensureAcknowledged(purchase: Purchase): Boolean {
        if (purchase.isAcknowledged) return true
        val ackResult = billingClient.acknowledgePurchase(
            AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build(),
        )
        return ackResult.responseCode == BillingClient.BillingResponseCode.OK
    }

    fun endConnection() {
        runCatching { billingClient.endConnection() }
    }
}
