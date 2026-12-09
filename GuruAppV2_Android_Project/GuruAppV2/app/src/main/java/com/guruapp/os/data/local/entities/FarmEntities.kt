package com.guruapp.os.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "farm_fields")
data class FarmFieldEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fieldName: String,
    val areaAcres: Double = 1.0,
    val soilType: String = "Black Soil",
    val location: String = "",
    val currentCrop: String = "Sugarcane",
    val growthStage: String = "Vegetative", // Land Prep, Sowing, Germination, Vegetative, Flowering, Maturity, Harvested
    val sowingDate: Long? = null,
    val notes: String = ""
)

@Entity(tableName = "farm_activities")
data class FarmActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fieldId: Long? = null,
    val fieldName: String = "",
    val activityType: String = "Field Visit", // Field Visit, Irrigation, Fertilizer & Pesticide, Labour, Harvest, Seasonal Plan
    val title: String,
    val productOrMethod: String = "",
    val quantityLabel: String = "",
    val costAmount: Double = 0.0,
    val incomeAmount: Double = 0.0,
    val dateMillis: Long = System.currentTimeMillis(),
    val isReminderSet: Boolean = false,
    val notes: String = ""
)
