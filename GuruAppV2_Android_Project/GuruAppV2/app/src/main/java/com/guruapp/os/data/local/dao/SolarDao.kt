package com.guruapp.os.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.guruapp.os.data.local.entities.SolarInventoryEntity
import com.guruapp.os.data.local.entities.SolarLeadEntity
import com.guruapp.os.data.local.entities.SolarProjectEntity
import com.guruapp.os.data.local.entities.SolarQuotationEntity
import com.guruapp.os.data.local.entities.SolarTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SolarDao {
    // Leads
    @Query("SELECT * FROM solar_leads ORDER BY createdAt DESC")
    fun observeLeads(): Flow<List<SolarLeadEntity>>

    @Query("SELECT * FROM solar_leads ORDER BY createdAt DESC")
    suspend fun getAllLeadsOnce(): List<SolarLeadEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLead(lead: SolarLeadEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllLeads(leads: List<SolarLeadEntity>)

    @Delete
    suspend fun deleteLead(lead: SolarLeadEntity)

    @Query("DELETE FROM solar_leads")
    suspend fun clearLeads()

    // Projects
    @Query("SELECT * FROM solar_projects ORDER BY startDate DESC")
    fun observeProjects(): Flow<List<SolarProjectEntity>>

    @Query("SELECT * FROM solar_projects ORDER BY startDate DESC")
    suspend fun getAllProjectsOnce(): List<SolarProjectEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(project: SolarProjectEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllProjects(projects: List<SolarProjectEntity>)

    @Delete
    suspend fun deleteProject(project: SolarProjectEntity)

    @Query("DELETE FROM solar_projects")
    suspend fun clearProjects()

    // Quotations
    @Query("SELECT * FROM solar_quotations ORDER BY createdAt DESC")
    fun observeQuotations(): Flow<List<SolarQuotationEntity>>

    @Query("SELECT * FROM solar_quotations ORDER BY createdAt DESC")
    suspend fun getAllQuotationsOnce(): List<SolarQuotationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuotation(quotation: SolarQuotationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllQuotations(quotations: List<SolarQuotationEntity>)

    @Delete
    suspend fun deleteQuotation(quotation: SolarQuotationEntity)

    @Query("DELETE FROM solar_quotations")
    suspend fun clearQuotations()

    // Transactions
    @Query("SELECT * FROM solar_transactions ORDER BY dateMillis DESC")
    fun observeTransactions(): Flow<List<SolarTransactionEntity>>

    @Query("SELECT * FROM solar_transactions ORDER BY dateMillis DESC")
    suspend fun getAllTransactionsOnce(): List<SolarTransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransaction(transaction: SolarTransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTransactions(transactions: List<SolarTransactionEntity>)

    @Delete
    suspend fun deleteTransaction(transaction: SolarTransactionEntity)

    @Query("DELETE FROM solar_transactions")
    suspend fun clearTransactions()

    // Inventory
    @Query("SELECT * FROM solar_inventory ORDER BY itemName ASC")
    fun observeInventory(): Flow<List<SolarInventoryEntity>>

    @Query("SELECT * FROM solar_inventory ORDER BY itemName ASC")
    suspend fun getAllInventoryOnce(): List<SolarInventoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInventory(item: SolarInventoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllInventory(items: List<SolarInventoryEntity>)

    @Update
    suspend fun updateInventory(item: SolarInventoryEntity)

    @Delete
    suspend fun deleteInventory(item: SolarInventoryEntity)

    @Query("DELETE FROM solar_inventory")
    suspend fun clearInventory()
}
