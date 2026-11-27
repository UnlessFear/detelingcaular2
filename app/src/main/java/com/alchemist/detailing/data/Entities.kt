package com.alchemist.detailing.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chemicals")
data class ChemicalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val brand: String,
    val category: String,
    val volumeMl: Double,
    val remainingMl: Double,
    val priceTenge: Double,
    val defaultRatio: String, // e.g. "1:10", "READY", "2%"
    val notes: String = ""
)

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val chemicalId: Long?,
    val chemicalName: String,
    val totalVolumeMl: Double,
    val ratio: String,
    val concentrateMl: Double,
    val waterMl: Double,
    val costTenge: Double
)
