package com.northfield.yieldhawk.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface DealDao {

    @Query("SELECT * FROM property_deals ORDER BY isPinned DESC, updatedAtEpochMs DESC")
    fun observeDeals(): Flow<List<DealEntity>>

    @Query("SELECT * FROM property_deals ORDER BY isPinned DESC, updatedAtEpochMs DESC")
    suspend fun getAllDealsOnce(): List<DealEntity>

    @Query("SELECT * FROM rehab_items ORDER BY dealId, category, title")
    fun observeAllRehabItems(): Flow<List<RehabItemEntity>>

    @Query("SELECT * FROM rehab_items WHERE dealId = :dealId")
    suspend fun getRehabItemsForDeal(dealId: String): List<RehabItemEntity>

    @Query("SELECT COUNT(*) FROM property_deals")
    suspend fun countDeals(): Int

    @Upsert
    suspend fun upsertDeal(deal: DealEntity)

    @Upsert
    suspend fun upsertDeals(deals: List<DealEntity>)

    @Upsert
    suspend fun upsertRehabItem(item: RehabItemEntity)

    @Upsert
    suspend fun upsertRehabItems(items: List<RehabItemEntity>)

    @Query("DELETE FROM property_deals WHERE id = :dealId")
    suspend fun deleteDealById(dealId: String)

    @Query("DELETE FROM rehab_items WHERE id = :itemId")
    suspend fun deleteRehabItemById(itemId: String)

    @Query("DELETE FROM rehab_items WHERE dealId = :dealId")
    suspend fun deleteRehabItemsForDeal(dealId: String)

    @Transaction
    suspend fun replaceRehabItemsForDeal(
        dealId: String,
        items: List<RehabItemEntity>,
    ) {
        deleteRehabItemsForDeal(dealId)
        if (items.isNotEmpty()) {
            upsertRehabItems(items)
        }
    }

    @Transaction
    suspend fun restorePortfolio(
        deals: List<DealEntity>,
        items: List<RehabItemEntity>,
    ) {
        if (deals.isNotEmpty()) {
            upsertDeals(deals)
        }
        val validDealIds = deals.mapTo(mutableSetOf()) { it.id }
        val existingIds = getAllDealsOnce().mapTo(mutableSetOf()) { it.id }
        validDealIds += existingIds
        val safeItems = items.filter { it.dealId in validDealIds }
        if (safeItems.isNotEmpty()) {
            upsertRehabItems(safeItems)
        }
    }
}
