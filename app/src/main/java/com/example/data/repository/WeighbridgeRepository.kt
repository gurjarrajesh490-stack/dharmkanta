package com.example.data.repository

import com.example.data.local.CompanyEntity
import com.example.data.local.PaperPreset
import com.example.data.local.PaperUnit
import com.example.data.local.PrintCalibrationConfig
import com.example.data.local.PrintInkShade
import com.example.data.local.PrintOrientation
import com.example.data.local.PrintSettingsStore
import com.example.data.local.WeighbridgeDao
import com.example.data.local.WeighbridgeSlipEntity
import kotlinx.coroutines.flow.Flow

class WeighbridgeRepository(
    private val dao: WeighbridgeDao,
    private val printSettingsStore: PrintSettingsStore
) {
    val companies: Flow<List<CompanyEntity>> = dao.observeCompanies()
    val allSlips: Flow<List<WeighbridgeSlipEntity>> = dao.observeAllSlips()
    val pendingSlips: Flow<List<WeighbridgeSlipEntity>> = dao.observePendingSlips()
    val printConfig: Flow<PrintCalibrationConfig> = printSettingsStore.configFlow

    suspend fun ensureDefaultCompanyExists() {
        if (dao.getCompanyCount() == 0) {
            val defaultId = dao.insertCompany(
                CompanyEntity(
                    name = "Balaji Trading Company",
                    address = "Plot No. 42, Industrial Area, NH-48 Highway Road",
                    phoneNumbers = "+91 98290-11223 / +91 94140-55667",
                    rstPrefix = "BTC-",
                    startingSerial = 1001,
                    nextSerial = 1001
                )
            )
            printSettingsStore.updateSelectedCompanyId(defaultId)
        }
    }

    suspend fun addCompany(company: CompanyEntity): Long = dao.insertCompany(company)

    suspend fun updateCompany(company: CompanyEntity) = dao.updateCompany(company)

    suspend fun deleteCompany(company: CompanyEntity) = dao.deleteCompany(company)

    suspend fun saveNewSlipAndIncrementSerial(
        slip: WeighbridgeSlipEntity,
        company: CompanyEntity,
        wasAutoSerial: Boolean
    ): WeighbridgeSlipEntity {
        val insertedId = dao.insertSlip(slip)
        if (wasAutoSerial) {
            dao.updateCompanyNextSerial(company.id, company.nextSerial + 1)
        } else {
            // If manual serial equals or exceeds nextSerial numerically, advance gracefully
            val suffix = slip.rstNo.removePrefix(company.rstPrefix.trim()).trim().toIntOrNull()
            if (suffix != null && suffix >= company.nextSerial) {
                dao.updateCompanyNextSerial(company.id, suffix + 1)
            }
        }
        return slip.copy(id = insertedId)
    }

    suspend fun updateExistingSlip(slip: WeighbridgeSlipEntity): WeighbridgeSlipEntity {
        val updated = slip.copy(updatedAt = System.currentTimeMillis())
        dao.updateSlip(updated)
        return updated
    }

    suspend fun deleteSlip(slipId: Long) = dao.deleteSlipById(slipId)

    // Print calibration updates
    suspend fun setSelectedCompanyId(companyId: Long) =
        printSettingsStore.updateSelectedCompanyId(companyId)

    suspend fun setPaperPreset(preset: PaperPreset) =
        printSettingsStore.updatePreset(preset)

    suspend fun setPaperUnit(unit: PaperUnit) =
        printSettingsStore.updateUnit(unit)

    suspend fun setPrintOrientation(orientation: PrintOrientation) =
        printSettingsStore.updateOrientation(orientation)

    suspend fun setPrintInkShade(inkShade: PrintInkShade) =
        printSettingsStore.updateInkShade(inkShade)

    suspend fun setCustomDimensionsInches(widthInches: Double, heightInches: Double) =
        printSettingsStore.updateCustomDimensionsInches(widthInches, heightInches)

    suspend fun setMarginInches(marginInches: Double) =
        printSettingsStore.updateMarginInches(marginInches)

    suspend fun setFontSizePt(fontSizePt: Int) =
        printSettingsStore.updateFontSizePt(fontSizePt)

    suspend fun setShowTearLine(show: Boolean) =
        printSettingsStore.updateShowTearLine(show)
}
