package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "companies")
data class CompanyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val address: String,
    val phoneNumbers: String,
    val rstPrefix: String = "",
    val startingSerial: Int = 1001,
    val nextSerial: Int = 1001,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun formattedNextRst(): String {
        val cleanPrefix = rstPrefix.trim()
        return if (cleanPrefix.isEmpty()) {
            nextSerial.toString()
        } else {
            "$cleanPrefix$nextSerial"
        }
    }
}
