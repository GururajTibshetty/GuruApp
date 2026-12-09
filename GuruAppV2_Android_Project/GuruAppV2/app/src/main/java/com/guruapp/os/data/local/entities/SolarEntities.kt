package com.guruapp.os.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "solar_leads")
data class SolarLeadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerName: String,
    val phone: String,
    val email: String = "",
    val address: String = "",
    val systemSizeKw: Double = 3.0,
    val status: String = "New", // New, Contacted, Site Survey, Quoted, Converted, Lost
    val followUpDate: Long? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "solar_projects")
data class SolarProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectName: String,
    val customerName: String,
    val phone: String = "",
    val capacityKw: Double = 5.0,
    val panelDetails: String = "",
    val inverterDetails: String = "",
    val status: String = "Active", // Active, Completed, On Hold
    val installationStage: String = "Survey", // Survey, Design, Material Dispatch, Installation, Commissioning, Completed
    val totalValue: Double = 0.0,
    val amountPaid: Double = 0.0,
    val startDate: Long = System.currentTimeMillis(),
    val completionDate: Long? = null
)

@Entity(tableName = "solar_quotations")
data class SolarQuotationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerName: String,
    val systemSizeKw: Double = 3.0,
    val quotedAmount: Double = 0.0,
    val status: String = "Pending", // Pending, Sent, Approved, Rejected
    val validUntil: Long = System.currentTimeMillis() + 15L * 86_400_000L,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "solar_transactions")
data class SolarTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String = "INCOME", // INCOME, EXPENSE
    val category: String = "Project Payment",
    val amount: Double = 0.0,
    val projectId: Long? = null,
    val dateMillis: Long = System.currentTimeMillis(),
    val notes: String = ""
)

@Entity(tableName = "solar_inventory")
data class SolarInventoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemName: String,
    val category: String = "Solar Panel", // Solar Panel, Inverter, Structure, Cable, ACDB/DCDB, Other
    val brandModel: String = "",
    val quantity: Int = 0,
    val unit: String = "pcs",
    val reorderLevel: Int = 5,
    val unitPrice: Double = 0.0
)
