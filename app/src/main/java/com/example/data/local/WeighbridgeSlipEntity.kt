package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object SlipStatus {
    const val PENDING = "PENDING"
    const val COMPLETED = "COMPLETED"
}

@Entity(
    tableName = "weighbridge_slips",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["status"]),
        Index(value = ["createdAt"])
    ]
)
data class WeighbridgeSlipEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val companyId: Long,
    val companyName: String,
    val companyAddress: String,
    val companyPhones: String,
    val rstNo: String,
    val partyName: String,
    val vehicleNo: String,
    val material: String,
    val grossWeightKg: Long?,
    val tareWeightKg: Long?,
    val netWeightKg: Long?,
    val grossDateTime: String,
    val tareDateTime: String,
    val chargesRs: Double,
    val status: String,
    val slipDateIso: String, // YYYY-MM-DD for exact date filtering
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isPending: Boolean
        get() = status == SlipStatus.PENDING
}
