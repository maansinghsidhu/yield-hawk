package com.northfield.yieldhawk

import android.app.Application
import com.google.firebase.FirebaseApp
import com.northfield.yieldhawk.data.DealRepository
import com.northfield.yieldhawk.data.ai.ListingBidAnalyzer
import com.northfield.yieldhawk.data.billing.BillingManager
import com.northfield.yieldhawk.data.sync.CloudSyncRepository

class YieldHawkApplication : Application() {

    lateinit var dealRepository: DealRepository
        private set
    lateinit var billingManager: BillingManager
        private set
    lateinit var listingBidAnalyzer: ListingBidAnalyzer
        private set
    lateinit var cloudSyncRepository: CloudSyncRepository
        private set

    override fun onCreate() {
        super.onCreate()
        runCatching { FirebaseApp.initializeApp(this) }
        dealRepository = DealRepository(this)
        billingManager = BillingManager(this)
        listingBidAnalyzer = ListingBidAnalyzer(this)
        cloudSyncRepository = CloudSyncRepository(this)
    }
}
