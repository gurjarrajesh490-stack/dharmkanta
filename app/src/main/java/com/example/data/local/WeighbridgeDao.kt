package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WeighbridgeDao {

    // Companies
    @Query("SELECT * FROM companies ORDER BY id ASC")
    fun observeCompanies(): Flow<List<CompanyEntity>>

    @Query("SELECT COUNT(*) FROM companies")
    suspend fun getCompanyCount(): Int

    @Query("SELECT * FROM companies WHERE id = :id LIMIT 1")
    suspend fun getCompanyById(id: Long): CompanyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompany(company: CompanyEntity): Long

    @Update
    suspend fun updateCompany(company: CompanyEntity)

    @Delete
    suspend fun deleteCompany(company: CompanyEntity)

    @Query("UPDATE companies SET nextSerial = :newNextSerial WHERE id = :companyId")
    suspend fun updateCompanyNextSerial(companyId: Long, newNextSerial: Int)

    // Weighbridge Slips
    @Query("SELECT * FROM weighbridge_slips ORDER BY updatedAt DESC, id DESC")
    fun observeAllSlips(): Flow<List<WeighbridgeSlipEntity>>

    @Query("SELECT * FROM weighbridge_slips WHERE status = 'PENDING' ORDER BY updatedAt DESC")
    fun observePendingSlips(): Flow<List<WeighbridgeSlipEntity>>

    @Query("SELECT * FROM weighbridge_slips WHERE id = :id LIMIT 1")
    suspend fun getSlipById(id: Long): WeighbridgeSlipEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlip(slip: WeighbridgeSlipEntity): Long

    @Update
    suspend fun updateSlip(slip: WeighbridgeSlipEntity)

    @Query("DELETE FROM weighbridge_slips WHERE id = :id")
    suspend fun deleteSlipById(id: Long)
}
