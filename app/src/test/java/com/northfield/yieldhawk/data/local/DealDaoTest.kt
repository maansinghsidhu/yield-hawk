package com.northfield.yieldhawk.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.northfield.yieldhawk.domain.engine.SampleDeals
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DealDaoTest {
    private lateinit var database: YieldHawkDatabase
    private lateinit var dao: DealDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database =
            Room.inMemoryDatabaseBuilder(context, YieldHawkDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = database.dealDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun upsertDeal_preservesCascadeChildrenOnUpdate() =
        runTest {
            val deal = SampleDeals.defaultDeals().first()
            val items = SampleDeals.defaultRehabItems().filter { it.dealId == deal.id }

            dao.upsertDeal(deal.toEntity())
            dao.upsertRehabItems(items.map { it.toEntity() })

            // Upsert updated parent must NOT delete child rehab items
            dao.upsertDeal(deal.copy(title = "Updated Duplex").toEntity())

            val storedItems = dao.getRehabItemsForDeal(deal.id)
            assertEquals(items.size, storedItems.size)
        }
}
