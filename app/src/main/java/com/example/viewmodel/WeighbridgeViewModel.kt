package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CompanyEntity
import com.example.data.local.KantaDatabase
import com.example.data.local.PaperPreset
import com.example.data.local.PaperUnit
import com.example.data.local.PrintCalibrationConfig
import com.example.data.local.PrintOrientation
import com.example.data.local.PrintSettingsStore
import com.example.data.local.SlipStatus
import com.example.data.local.WeighbridgeSlipEntity
import com.example.data.repository.WeighbridgeRepository
import com.example.util.ParsedSlipData
import com.example.util.SlipDateTimeUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

enum class AppDestination {
    NEW_SLIP,
    HISTORY,
    COMPANIES,
    PRINT_SETUP
}

enum class HistoryStatusFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    COMPLETED("Completed")
}

data class SlipFormState(
    val editingSlipId: Long? = null,
    val editingOriginalStatus: String? = null,
    val editingCreatedAt: Long? = null,
    val editingSlipDateIso: String? = null,
    val selectedCompanyId: Long = -1L,
    val rstNo: String = "",
    val isRstManuallyEdited: Boolean = false,
    val partyName: String = "",
    val vehicleNo: String = "",
    val material: String = "",
    val grossWeightText: String = "",
    val tareWeightText: String = "",
    val grossDateTime: String = "",
    val tareDateTime: String = "",
    val chargesText: String = "100",
    val validationError: String? = null
) {
    val grossWeightKg: Long?
        get() = grossWeightText.trim().toLongOrNull()?.takeIf { it >= 0L }

    val tareWeightKg: Long?
        get() = tareWeightText.trim().toLongOrNull()?.takeIf { it >= 0L }

    val netWeightKg: Long?
        get() {
            val g = grossWeightKg ?: return null
            val t = tareWeightKg ?: return null
            return g - t
        }

    val hasNegativeNetWeight: Boolean
        get() = (netWeightKg ?: 0L) < 0L

    val canSaveAsCompleted: Boolean
        get() = grossWeightKg != null && tareWeightKg != null && !hasNegativeNetWeight

    val canSaveAsPending: Boolean
        get() = (grossWeightKg != null) xor (tareWeightKg != null)

    val isCompletingPendingSlip: Boolean
        get() = editingSlipId != null && editingOriginalStatus == SlipStatus.PENDING
}

data class HistoryFilterState(
    val companyId: Long? = null, // null = All Companies
    val statusFilter: HistoryStatusFilter = HistoryStatusFilter.ALL,
    val dateFilterIso: String? = null, // null = All Dates, else YYYY-MM-DD
    val searchQuery: String = ""
)

sealed interface UiEvent {
    data class ShowMessage(val message: String) : UiEvent
    data class TriggerPrint(val slip: WeighbridgeSlipEntity, val config: PrintCalibrationConfig) : UiEvent
}

class WeighbridgeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WeighbridgeRepository

    private val _currentDestination = MutableStateFlow(AppDestination.NEW_SLIP)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _formState = MutableStateFlow(SlipFormState())
    val formState: StateFlow<SlipFormState> = _formState.asStateFlow()

    private val _historyFilter = MutableStateFlow(HistoryFilterState())
    val historyFilter: StateFlow<HistoryFilterState> = _historyFilter.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    val companies: StateFlow<List<CompanyEntity>>
    val allSlips: StateFlow<List<WeighbridgeSlipEntity>>
    val pendingSlips: StateFlow<List<WeighbridgeSlipEntity>>
    val printConfig: StateFlow<PrintCalibrationConfig>
    val filteredSlips: StateFlow<List<WeighbridgeSlipEntity>>

    init {
        val db = KantaDatabase.getInstance(application)
        val settingsStore = PrintSettingsStore(application)
        repository = WeighbridgeRepository(db.weighbridgeDao(), settingsStore)

        companies = repository.companies.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        allSlips = repository.allSlips.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        pendingSlips = repository.pendingSlips.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        printConfig = repository.printConfig.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PrintCalibrationConfig()
        )

        filteredSlips = combine(allSlips, _historyFilter) { slips, filter ->
            val query = filter.searchQuery.trim().lowercase(Locale.US)
            slips.filter { slip ->
                val matchesCompany = filter.companyId == null || slip.companyId == filter.companyId
                val matchesStatus = when (filter.statusFilter) {
                    HistoryStatusFilter.ALL -> true
                    HistoryStatusFilter.PENDING -> slip.status == SlipStatus.PENDING
                    HistoryStatusFilter.COMPLETED -> slip.status == SlipStatus.COMPLETED
                }
                val matchesDate = filter.dateFilterIso == null || slip.slipDateIso == filter.dateFilterIso
                val matchesQuery = query.isEmpty() ||
                    slip.vehicleNo.lowercase(Locale.US).contains(query) ||
                    slip.partyName.lowercase(Locale.US).contains(query) ||
                    slip.rstNo.lowercase(Locale.US).contains(query) ||
                    slip.material.lowercase(Locale.US).contains(query) ||
                    slip.companyName.lowercase(Locale.US).contains(query)

                matchesCompany && matchesStatus && matchesDate && matchesQuery
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed default Balaji Trading Company on first run
        viewModelScope.launch {
            repository.ensureDefaultCompanyExists()
        }

        // Keep selected company and auto-RST synchronized when companies or saved company preference changes
        viewModelScope.launch {
            combine(companies, printConfig) { companyList, config ->
                companyList to config.selectedCompanyId
            }.collect { (companyList, preferredId) ->
                if (companyList.isEmpty()) return@collect
                val current = _formState.value
                // If editing an existing slip, don't override its company or RST
                if (current.editingSlipId != null) return@collect

                val targetCompany = companyList.firstOrNull { it.id == current.selectedCompanyId }
                    ?: companyList.firstOrNull { it.id == preferredId }
                    ?: companyList.first()

                val needsCompanySwitch = current.selectedCompanyId != targetCompany.id
                val needsRstSync = !current.isRstManuallyEdited || current.rstNo.isBlank()

                if (needsCompanySwitch || needsRstSync) {
                    _formState.update { state ->
                        state.copy(
                            selectedCompanyId = targetCompany.id,
                            rstNo = if (needsRstSync) targetCompany.formattedNextRst() else state.rstNo
                        )
                    }
                }
            }
        }
    }

    fun navigateTo(destination: AppDestination) {
        _currentDestination.value = destination
    }

    fun getSelectedCompany(): CompanyEntity? {
        val list = companies.value
        val selectedId = _formState.value.selectedCompanyId
        return list.firstOrNull { it.id == selectedId } ?: list.firstOrNull()
    }

    fun selectCompany(company: CompanyEntity) {
        viewModelScope.launch {
            repository.setSelectedCompanyId(company.id)
        }
        _formState.update { current ->
            val shouldUpdateRst = current.editingSlipId == null
            current.copy(
                selectedCompanyId = company.id,
                rstNo = if (shouldUpdateRst) company.formattedNextRst() else current.rstNo,
                isRstManuallyEdited = if (shouldUpdateRst) false else current.isRstManuallyEdited,
                validationError = null
            )
        }
    }

    fun updateRstNo(value: String) {
        _formState.update {
            it.copy(
                rstNo = value.uppercase(Locale.US),
                isRstManuallyEdited = true,
                validationError = null
            )
        }
    }

    fun resetRstToAuto() {
        val company = getSelectedCompany() ?: return
        _formState.update {
            it.copy(
                rstNo = company.formattedNextRst(),
                isRstManuallyEdited = false,
                validationError = null
            )
        }
    }

    fun updatePartyName(value: String) {
        _formState.update { it.copy(partyName = value, validationError = null) }
    }

    fun updateVehicleNo(value: String) {
        _formState.update { it.copy(vehicleNo = value.uppercase(Locale.US), validationError = null) }
    }

    fun updateMaterial(value: String) {
        _formState.update { it.copy(material = value, validationError = null) }
    }

    fun updateGrossWeight(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(7)
        _formState.update { state ->
            val stamped = if (digitsOnly.isNotEmpty() && state.grossDateTime.isBlank()) {
                SlipDateTimeUtils.nowDisplayDateTime()
            } else if (digitsOnly.isEmpty()) {
                ""
            } else {
                state.grossDateTime
            }
            state.copy(
                grossWeightText = digitsOnly,
                grossDateTime = stamped,
                validationError = null
            )
        }
    }

    fun updateTareWeight(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(7)
        _formState.update { state ->
            val stamped = if (digitsOnly.isNotEmpty() && state.tareDateTime.isBlank()) {
                SlipDateTimeUtils.nowDisplayDateTime()
            } else if (digitsOnly.isEmpty()) {
                ""
            } else {
                state.tareDateTime
            }
            state.copy(
                tareWeightText = digitsOnly,
                tareDateTime = stamped,
                validationError = null
            )
        }
    }

    fun stampGrossNow() {
        _formState.update { it.copy(grossDateTime = SlipDateTimeUtils.nowDisplayDateTime()) }
    }

    fun stampTareNow() {
        _formState.update { it.copy(tareDateTime = SlipDateTimeUtils.nowDisplayDateTime()) }
    }

    fun setGrossDateTime(formatted: String) {
        _formState.update { it.copy(grossDateTime = formatted) }
    }

    fun setTareDateTime(formatted: String) {
        _formState.update { it.copy(tareDateTime = formatted) }
    }

    fun updateCharges(value: String) {
        val sanitized = value.filter { it.isDigit() || it == '.' }.take(8)
        _formState.update { it.copy(chargesText = sanitized, validationError = null) }
    }

    fun clearFormForNewSlip() {
        val company = getSelectedCompany()
        _formState.value = SlipFormState(
            selectedCompanyId = company?.id ?: -1L,
            rstNo = company?.formattedNextRst() ?: "1001",
            isRstManuallyEdited = false,
            chargesText = "100"
        )
    }

    fun showTransientMessage(message: String) {
        _events.tryEmit(UiEvent.ShowMessage(message))
    }

    fun applyParsedPhotoSlip(parsed: ParsedSlipData) {
        if (parsed.detectedFieldCount == 0) {
            _events.tryEmit(UiEvent.ShowMessage("Photo uploaded, par slip text clear nahi mila. Manually fields check karein."))
            return
        }
        val nowDt = SlipDateTimeUtils.nowDisplayDateTime()
        _formState.update { current ->
            val newGrossText = parsed.grossWeightKg?.toString() ?: current.grossWeightText
            val newTareText = parsed.tareWeightKg?.toString() ?: current.tareWeightText
            current.copy(
                rstNo = parsed.rstNo?.takeIf { it.isNotBlank() } ?: current.rstNo,
                isRstManuallyEdited = if (!parsed.rstNo.isNullOrBlank()) true else current.isRstManuallyEdited,
                vehicleNo = parsed.vehicleNo?.takeIf { it.isNotBlank() } ?: current.vehicleNo,
                partyName = parsed.partyName?.takeIf { it.isNotBlank() } ?: current.partyName,
                material = parsed.material?.takeIf { it.isNotBlank() } ?: current.material,
                grossWeightText = newGrossText,
                tareWeightText = newTareText,
                grossDateTime = parsed.grossDateTime
                    ?: if (parsed.grossWeightKg != null && current.grossDateTime.isBlank()) nowDt else current.grossDateTime,
                tareDateTime = parsed.tareDateTime
                    ?: if (parsed.tareWeightKg != null && current.tareDateTime.isBlank()) nowDt else current.tareDateTime,
                chargesText = parsed.chargesRs ?: current.chargesText,
                validationError = null
            )
        }
        _events.tryEmit(
            UiEvent.ShowMessage("Slip photo se ${parsed.detectedFieldCount} fields auto-fill ho gayi! Same format ready hai.")
        )
    }

    fun loadSlipIntoForm(slip: WeighbridgeSlipEntity) {
        _formState.value = SlipFormState(
            editingSlipId = slip.id,
            editingOriginalStatus = slip.status,
            editingCreatedAt = slip.createdAt,
            editingSlipDateIso = slip.slipDateIso,
            selectedCompanyId = slip.companyId,
            rstNo = slip.rstNo,
            isRstManuallyEdited = true,
            partyName = slip.partyName,
            vehicleNo = slip.vehicleNo,
            material = slip.material,
            grossWeightText = slip.grossWeightKg?.toString() ?: "",
            tareWeightText = slip.tareWeightKg?.toString() ?: "",
            grossDateTime = slip.grossDateTime,
            tareDateTime = slip.tareDateTime,
            chargesText = if (slip.chargesRs % 1.0 == 0.0) {
                slip.chargesRs.toLong().toString()
            } else {
                slip.chargesRs.toString()
            }
        )
        _currentDestination.value = AppDestination.NEW_SLIP
    }

    fun buildLivePreviewSlip(): WeighbridgeSlipEntity {
        val form = _formState.value
        val company = getSelectedCompany()
        val isComplete = form.grossWeightKg != null && form.tareWeightKg != null
        return WeighbridgeSlipEntity(
            id = form.editingSlipId ?: 0L,
            companyId = company?.id ?: 0L,
            companyName = company?.name ?: "Select Company",
            companyAddress = company?.address ?: "",
            companyPhones = company?.phoneNumbers ?: "",
            rstNo = form.rstNo.ifBlank { company?.formattedNextRst() ?: "1001" },
            partyName = form.partyName.trim(),
            vehicleNo = form.vehicleNo.trim().uppercase(Locale.US),
            material = form.material.trim(),
            grossWeightKg = form.grossWeightKg,
            tareWeightKg = form.tareWeightKg,
            netWeightKg = form.netWeightKg,
            grossDateTime = form.grossDateTime,
            tareDateTime = form.tareDateTime,
            chargesRs = form.chargesText.toDoubleOrNull() ?: 0.0,
            status = if (isComplete) SlipStatus.COMPLETED else SlipStatus.PENDING,
            slipDateIso = form.editingSlipDateIso ?: SlipDateTimeUtils.todayIsoDate()
        )
    }

    fun saveSlip(asPending: Boolean, triggerPrintAfterSave: Boolean) {
        val form = _formState.value
        val company = getSelectedCompany()
        if (company == null) {
            _formState.update { it.copy(validationError = "Please add and select a company first.") }
            return
        }
        if (form.rstNo.trim().isEmpty()) {
            _formState.update { it.copy(validationError = "RST / Slip No. cannot be empty.") }
            return
        }
        if (form.vehicleNo.trim().isEmpty()) {
            _formState.update { it.copy(validationError = "Please enter Vehicle No.") }
            return
        }

        val gross = form.grossWeightKg
        val tare = form.tareWeightKg

        if (asPending) {
            if (gross == null && tare == null) {
                _formState.update {
                    it.copy(validationError = "Enter either Gross Weight or Tare Weight to save as Pending.")
                }
                return
            }
        } else {
            if (gross == null || tare == null) {
                _formState.update {
                    it.copy(validationError = "Enter both Gross and Tare weights, or tap 'Save Pending' for 1st weight.")
                }
                return
            }
            if (gross < tare) {
                _formState.update {
                    it.copy(validationError = "Gross Weight cannot be less than Tare Weight.")
                }
                return
            }
        }

        val finalStatus = if (!asPending && gross != null && tare != null) {
            SlipStatus.COMPLETED
        } else {
            SlipStatus.PENDING
        }

        val finalGrossDt = if (gross != null) {
            form.grossDateTime.ifBlank { SlipDateTimeUtils.nowDisplayDateTime() }
        } else {
            ""
        }
        val finalTareDt = if (tare != null) {
            form.tareDateTime.ifBlank { SlipDateTimeUtils.nowDisplayDateTime() }
        } else {
            ""
        }
        val net = if (gross != null && tare != null) gross - tare else null
        val charges = form.chargesText.toDoubleOrNull() ?: 0.0
        val nowMillis = System.currentTimeMillis()

        viewModelScope.launch {
            val savedSlip = if (form.editingSlipId != null) {
                val updatedEntity = WeighbridgeSlipEntity(
                    id = form.editingSlipId,
                    companyId = company.id,
                    companyName = company.name,
                    companyAddress = company.address,
                    companyPhones = company.phoneNumbers,
                    rstNo = form.rstNo.trim(),
                    partyName = form.partyName.trim(),
                    vehicleNo = form.vehicleNo.trim().uppercase(Locale.US),
                    material = form.material.trim(),
                    grossWeightKg = gross,
                    tareWeightKg = tare,
                    netWeightKg = net,
                    grossDateTime = finalGrossDt,
                    tareDateTime = finalTareDt,
                    chargesRs = charges,
                    status = finalStatus,
                    slipDateIso = form.editingSlipDateIso ?: SlipDateTimeUtils.todayIsoDate(),
                    createdAt = form.editingCreatedAt ?: nowMillis,
                    updatedAt = nowMillis
                )
                repository.updateExistingSlip(updatedEntity)
            } else {
                val newEntity = WeighbridgeSlipEntity(
                    companyId = company.id,
                    companyName = company.name,
                    companyAddress = company.address,
                    companyPhones = company.phoneNumbers,
                    rstNo = form.rstNo.trim(),
                    partyName = form.partyName.trim(),
                    vehicleNo = form.vehicleNo.trim().uppercase(Locale.US),
                    material = form.material.trim(),
                    grossWeightKg = gross,
                    tareWeightKg = tare,
                    netWeightKg = net,
                    grossDateTime = finalGrossDt,
                    tareDateTime = finalTareDt,
                    chargesRs = charges,
                    status = finalStatus,
                    slipDateIso = SlipDateTimeUtils.todayIsoDate(),
                    createdAt = nowMillis,
                    updatedAt = nowMillis
                )
                repository.saveNewSlipAndIncrementSerial(
                    slip = newEntity,
                    company = company,
                    wasAutoSerial = !form.isRstManuallyEdited
                )
            }

            // Prepare clean form for next vehicle
            val nextSerialPreview = if (form.editingSlipId == null) {
                val nextNum = if (!form.isRstManuallyEdited) company.nextSerial + 1 else company.nextSerial
                val prefix = company.rstPrefix.trim()
                if (prefix.isEmpty()) nextNum.toString() else "$prefix$nextNum"
            } else {
                company.formattedNextRst()
            }

            _formState.value = SlipFormState(
                selectedCompanyId = company.id,
                rstNo = nextSerialPreview,
                isRstManuallyEdited = false,
                chargesText = form.chargesText.ifBlank { "100" }
            )

            val msg = when {
                form.editingSlipId != null && finalStatus == SlipStatus.COMPLETED ->
                    "Slip ${savedSlip.rstNo} completed (Net: ${SlipDateTimeUtils.formatWeightKg(savedSlip.netWeightKg)})"
                finalStatus == SlipStatus.PENDING ->
                    "1st weight saved as Pending (${savedSlip.vehicleNo})"
                else ->
                    "Slip ${savedSlip.rstNo} saved"
            }
            _events.tryEmit(UiEvent.ShowMessage(msg))

            if (triggerPrintAfterSave) {
                _events.tryEmit(UiEvent.TriggerPrint(savedSlip, printConfig.value))
            }
        }
    }

    fun requestReprint(slip: WeighbridgeSlipEntity) {
        _events.tryEmit(UiEvent.TriggerPrint(slip, printConfig.value))
    }

    fun requestTestCalibrationPrint() {
        val company = getSelectedCompany()
        val now = SlipDateTimeUtils.nowDisplayDateTime()
        val testSlip = WeighbridgeSlipEntity(
            companyId = company?.id ?: 0L,
            companyName = company?.name ?: "Balaji Trading Company",
            companyAddress = company?.address ?: "Plot No. 42, Industrial Area, NH-48 Highway Road",
            companyPhones = company?.phoneNumbers ?: "+91 98290-11223",
            rstNo = "${company?.rstPrefix ?: "TEST-"}CAL-01",
            partyName = "Calibration Test Party",
            vehicleNo = "RJ-14-GA-0001",
            material = "Calibration Load Check",
            grossWeightKg = 28540L,
            tareWeightKg = 10220L,
            netWeightKg = 18320L,
            grossDateTime = now,
            tareDateTime = now,
            chargesRs = 100.0,
            status = SlipStatus.COMPLETED,
            slipDateIso = SlipDateTimeUtils.todayIsoDate()
        )
        _events.tryEmit(UiEvent.TriggerPrint(testSlip, printConfig.value))
    }

    fun deleteSlip(slip: WeighbridgeSlipEntity) {
        viewModelScope.launch {
            repository.deleteSlip(slip.id)
            _events.tryEmit(UiEvent.ShowMessage("Deleted slip ${slip.rstNo}"))
        }
    }

    // History Filters
    fun setHistoryCompanyFilter(companyId: Long?) {
        _historyFilter.update { it.copy(companyId = companyId) }
    }

    fun setHistoryStatusFilter(status: HistoryStatusFilter) {
        _historyFilter.update { it.copy(statusFilter = status) }
    }

    fun setHistoryDateFilter(dateIso: String?) {
        _historyFilter.update { it.copy(dateFilterIso = dateIso) }
    }

    fun setHistorySearchQuery(query: String) {
        _historyFilter.update { it.copy(searchQuery = query) }
    }

    fun clearHistoryFilters() {
        _historyFilter.value = HistoryFilterState()
    }

    // Company CRUD
    fun addCompany(
        name: String,
        address: String,
        phoneNumbers: String,
        rstPrefix: String,
        startingSerial: Int
    ) {
        viewModelScope.launch {
            val safeSerial = startingSerial.coerceAtLeast(1)
            val newId = repository.addCompany(
                CompanyEntity(
                    name = name.trim(),
                    address = address.trim(),
                    phoneNumbers = phoneNumbers.trim(),
                    rstPrefix = rstPrefix.trim().uppercase(Locale.US),
                    startingSerial = safeSerial,
                    nextSerial = safeSerial
                )
            )
            repository.setSelectedCompanyId(newId)
            _events.tryEmit(UiEvent.ShowMessage("Added ${name.trim()}"))
        }
    }

    fun updateCompany(
        existing: CompanyEntity,
        name: String,
        address: String,
        phoneNumbers: String,
        rstPrefix: String,
        startingSerial: Int,
        nextSerial: Int
    ) {
        viewModelScope.launch {
            repository.updateCompany(
                existing.copy(
                    name = name.trim(),
                    address = address.trim(),
                    phoneNumbers = phoneNumbers.trim(),
                    rstPrefix = rstPrefix.trim().uppercase(Locale.US),
                    startingSerial = startingSerial.coerceAtLeast(1),
                    nextSerial = nextSerial.coerceAtLeast(1)
                )
            )
            _events.tryEmit(UiEvent.ShowMessage("Updated ${name.trim()}"))
        }
    }

    fun deleteCompany(company: CompanyEntity) {
        if (companies.value.size <= 1) {
            _events.tryEmit(UiEvent.ShowMessage("At least one company is required."))
            return
        }
        viewModelScope.launch {
            repository.deleteCompany(company)
            _events.tryEmit(UiEvent.ShowMessage("Removed ${company.name}"))
        }
    }

    // Print Calibration Settings
    fun setPaperPreset(preset: PaperPreset) {
        viewModelScope.launch {
            repository.setPaperPreset(preset)
        }
    }

    fun setPaperUnit(unit: PaperUnit) {
        viewModelScope.launch {
            repository.setPaperUnit(unit)
        }
    }

    fun setPrintOrientation(orientation: PrintOrientation) {
        viewModelScope.launch {
            repository.setPrintOrientation(orientation)
        }
    }

    fun setCustomDimensions(width: Double, height: Double, unit: PaperUnit) {
        val widthIn = if (unit == PaperUnit.MILLIMETERS) width / 25.4 else width
        val heightIn = if (unit == PaperUnit.MILLIMETERS) height / 25.4 else height
        viewModelScope.launch {
            repository.setCustomDimensionsInches(widthIn, heightIn)
            _events.tryEmit(UiEvent.ShowMessage("Custom paper size calibrated"))
        }
    }

    fun setMarginInches(marginInches: Double) {
        viewModelScope.launch {
            repository.setMarginInches(marginInches)
        }
    }

    fun setFontSizePt(fontSizePt: Int) {
        viewModelScope.launch {
            repository.setFontSizePt(fontSizePt)
        }
    }

    fun setShowTearLine(show: Boolean) {
        viewModelScope.launch {
            repository.setShowTearLine(show)
        }
    }
}
