package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CompanyEntity
import com.example.data.local.PrintCalibrationConfig
import com.example.data.local.WeighbridgeSlipEntity
import com.example.ui.components.FullSlipPreviewDialog
import com.example.ui.components.LiveSlipPreviewCard
import com.example.ui.components.SlipDateTimePickerDialog
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalKantaExtraColors
import com.example.util.SlipDateTimeUtils
import com.example.viewmodel.SlipFormState

private val QUICK_MATERIALS = listOf("Wheat", "Mustard", "Sand", "Grit", "Iron Scrap", "Cement", "Coal")
private val QUICK_CHARGES = listOf("50", "100", "150", "200")

@Composable
fun SlipFormScreen(
    companies: List<CompanyEntity>,
    selectedCompany: CompanyEntity?,
    formState: SlipFormState,
    livePreviewSlip: WeighbridgeSlipEntity,
    pendingSlips: List<WeighbridgeSlipEntity>,
    printConfig: PrintCalibrationConfig,
    onSelectCompany: (CompanyEntity) -> Unit,
    onManageCompaniesClick: () -> Unit,
    onRstChange: (String) -> Unit,
    onResetRstAuto: () -> Unit,
    onPartyChange: (String) -> Unit,
    onVehicleChange: (String) -> Unit,
    onMaterialChange: (String) -> Unit,
    onGrossWeightChange: (String) -> Unit,
    onTareWeightChange: (String) -> Unit,
    onStampGrossNow: () -> Unit,
    onStampTareNow: () -> Unit,
    onSetGrossDateTime: (String) -> Unit,
    onSetTareDateTime: (String) -> Unit,
    onChargesChange: (String) -> Unit,
    onResetForm: () -> Unit,
    onLoadPendingSlip: (WeighbridgeSlipEntity) -> Unit,
    onSavePending: () -> Unit,
    onSaveCompleted: () -> Unit,
    onSaveAndPrint: () -> Unit,
    onPrintLivePreview: () -> Unit,
    onShareLivePreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showGrossPicker by remember { mutableStateOf(false) }
    var showTarePicker by remember { mutableStateOf(false) }
    var showFullPreview by remember { mutableStateOf(false) }

    if (showGrossPicker) {
        SlipDateTimePickerDialog(
            title = "Gross Weight Date & Time",
            onDismiss = { showGrossPicker = false },
            onDateTimeSelected = { formatted ->
                onSetGrossDateTime(formatted)
                showGrossPicker = false
            }
        )
    }

    if (showTarePicker) {
        SlipDateTimePickerDialog(
            title = "Tare Weight Date & Time",
            onDismiss = { showTarePicker = false },
            onDateTimeSelected = { formatted ->
                onSetTareDateTime(formatted)
                showTarePicker = false
            }
        )
    }

    if (showFullPreview) {
        FullSlipPreviewDialog(
            slip = livePreviewSlip,
            config = printConfig,
            onDismiss = { showFullPreview = false },
            onPrint = {
                showFullPreview = false
                onPrintLivePreview()
            },
            onShare = onShareLivePreview
        )
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWideScreen = maxWidth >= 840.dp

        if (isWideScreen) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1280.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SlipFormBody(
                        companies = companies,
                        selectedCompany = selectedCompany,
                        formState = formState,
                        pendingSlips = pendingSlips,
                        onSelectCompany = onSelectCompany,
                        onManageCompaniesClick = onManageCompaniesClick,
                        onRstChange = onRstChange,
                        onResetRstAuto = onResetRstAuto,
                        onPartyChange = onPartyChange,
                        onVehicleChange = onVehicleChange,
                        onMaterialChange = onMaterialChange,
                        onGrossWeightChange = onGrossWeightChange,
                        onTareWeightChange = onTareWeightChange,
                        onStampGrossNow = onStampGrossNow,
                        onStampTareNow = onStampTareNow,
                        onOpenGrossPicker = { showGrossPicker = true },
                        onOpenTarePicker = { showTarePicker = true },
                        onChargesChange = onChargesChange,
                        onResetForm = onResetForm,
                        onLoadPendingSlip = onLoadPendingSlip,
                        onSavePending = onSavePending,
                        onSaveCompleted = onSaveCompleted,
                        onSaveAndPrint = onSaveAndPrint
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LiveSlipPreviewCard(
                        slip = livePreviewSlip,
                        config = printConfig,
                        onPrintClick = onPrintLivePreview,
                        onShareClick = onShareLivePreview,
                        onExpandClick = { showFullPreview = true }
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SlipFormBody(
                    companies = companies,
                    selectedCompany = selectedCompany,
                    formState = formState,
                    pendingSlips = pendingSlips,
                    onSelectCompany = onSelectCompany,
                    onManageCompaniesClick = onManageCompaniesClick,
                    onRstChange = onRstChange,
                    onResetRstAuto = onResetRstAuto,
                    onPartyChange = onPartyChange,
                    onVehicleChange = onVehicleChange,
                    onMaterialChange = onMaterialChange,
                    onGrossWeightChange = onGrossWeightChange,
                    onTareWeightChange = onTareWeightChange,
                    onStampGrossNow = onStampGrossNow,
                    onStampTareNow = onStampTareNow,
                    onOpenGrossPicker = { showGrossPicker = true },
                    onOpenTarePicker = { showTarePicker = true },
                    onChargesChange = onChargesChange,
                    onResetForm = onResetForm,
                    onLoadPendingSlip = onLoadPendingSlip,
                    onSavePending = onSavePending,
                    onSaveCompleted = onSaveCompleted,
                    onSaveAndPrint = onSaveAndPrint
                )

                LiveSlipPreviewCard(
                    slip = livePreviewSlip,
                    config = printConfig,
                    onPrintClick = onPrintLivePreview,
                    onShareClick = onShareLivePreview,
                    onExpandClick = { showFullPreview = true }
                )

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun SlipFormBody(
    companies: List<CompanyEntity>,
    selectedCompany: CompanyEntity?,
    formState: SlipFormState,
    pendingSlips: List<WeighbridgeSlipEntity>,
    onSelectCompany: (CompanyEntity) -> Unit,
    onManageCompaniesClick: () -> Unit,
    onRstChange: (String) -> Unit,
    onResetRstAuto: () -> Unit,
    onPartyChange: (String) -> Unit,
    onVehicleChange: (String) -> Unit,
    onMaterialChange: (String) -> Unit,
    onGrossWeightChange: (String) -> Unit,
    onTareWeightChange: (String) -> Unit,
    onStampGrossNow: () -> Unit,
    onStampTareNow: () -> Unit,
    onOpenGrossPicker: () -> Unit,
    onOpenTarePicker: () -> Unit,
    onChargesChange: (String) -> Unit,
    onResetForm: () -> Unit,
    onLoadPendingSlip: (WeighbridgeSlipEntity) -> Unit,
    onSavePending: () -> Unit,
    onSaveCompleted: () -> Unit,
    onSaveAndPrint: () -> Unit
) {
    val extraColors = LocalKantaExtraColors.current

    // 1. Quick Select Company Selector Card
    CompanyQuickSelectorCard(
        companies = companies,
        selectedCompany = selectedCompany,
        onSelectCompany = onSelectCompany,
        onManageCompaniesClick = onManageCompaniesClick
    )

    // 2. Quick Pending Vehicles Strip (2nd weight completion in 1 tap)
    if (pendingSlips.isNotEmpty() && formState.editingSlipId == null) {
        PendingVehiclesStrip(
            pendingSlips = pendingSlips,
            onSelectPending = onLoadPendingSlip
        )
    }

    // 3. Active Edit / Completing 2nd Weight Banner
    if (formState.editingSlipId != null) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = extraColors.pendingContainer,
            border = BorderStroke(1.dp, extraColors.pendingOnContainer.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PendingActions,
                        contentDescription = null,
                        tint = extraColors.pendingOnContainer,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (formState.isCompletingPendingSlip) {
                                "Completing 2nd Weight • ${formState.vehicleNo}"
                            } else {
                                "Editing Slip • ${formState.rstNo}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = extraColors.pendingOnContainer
                        )
                        Text(
                            text = "Enter remaining weight & tap Save & Print",
                            style = MaterialTheme.typography.bodySmall,
                            color = extraColors.pendingOnContainer.copy(alpha = 0.85f)
                        )
                    }
                }
                TextButton(
                    onClick = onResetForm,
                    modifier = Modifier.testTag("cancel_edit_slip_button")
                ) {
                    Text("Cancel", color = extraColors.pendingOnContainer)
                }
            }
        }
    }

    // 4. High-Contrast Digital Weighbridge LED Weight Readout
    DigitalWeighbridgeReadout(formState = formState)

    // 5. Vehicle, Party, Material, RST & Charges Form Card
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SLIP & VEHICLE DETAILS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(
                    onClick = onResetForm,
                    modifier = Modifier.testTag("reset_form_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.cd_reset_form),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // RST No. & Charges Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = formState.rstNo,
                    onValueChange = onRstChange,
                    label = { Text(stringResource(R.string.label_rst_no)) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily
                    ),
                    trailingIcon = if (formState.isRstManuallyEdited && formState.editingSlipId == null) {
                        {
                            IconButton(onClick = onResetRstAuto) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Reset RST to auto serial"
                                )
                            }
                        }
                    } else null,
                    supportingText = {
                        Text(
                            text = if (formState.isRstManuallyEdited) "Manual edit" else "Auto serial",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("rst_no_input")
                )

                OutlinedTextField(
                    value = formState.chargesText,
                    onValueChange = onChargesChange,
                    label = { Text(stringResource(R.string.label_charges)) },
                    prefix = { Text("₹ ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    supportingText = { Text("Weighment fee") },
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("charges_input")
                )
            }

            // Quick Charges Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quick ₹:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                QUICK_CHARGES.forEach { amt ->
                    AssistChip(
                        onClick = { onChargesChange(amt) },
                        label = { Text("₹$amt") },
                        modifier = Modifier.testTag("quick_charge_$amt")
                    )
                }
            }

            // Vehicle No.
            OutlinedTextField(
                value = formState.vehicleNo,
                onValueChange = onVehicleChange,
                label = { Text(stringResource(R.string.label_vehicle_no)) },
                placeholder = { Text("e.g. RJ-14-GA-4521") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.LocalShipping, contentDescription = null)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vehicle_no_input")
            )

            // Party Name
            OutlinedTextField(
                value = formState.partyName,
                onValueChange = onPartyChange,
                label = { Text(stringResource(R.string.label_party_name)) },
                placeholder = { Text("e.g. Shree Ram Agro Traders") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("party_name_input")
            )

            // Material + Quick Chips
            OutlinedTextField(
                value = formState.material,
                onValueChange = onMaterialChange,
                label = { Text(stringResource(R.string.label_material)) },
                placeholder = { Text("e.g. Wheat, Mustard, Grit, Iron Scrap") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("material_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QUICK_MATERIALS.forEach { mat ->
                    SuggestionChip(
                        onClick = { onMaterialChange(mat) },
                        label = { Text(mat) },
                        modifier = Modifier.testTag("material_chip_${mat.lowercase().replace(" ", "_")}")
                    )
                }
            }
        }
    }

    // 6. Gross & Tare Weight + Separate Date & Time Card
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "WEIGHT ENTRY & TIMESTAMPS (2-STEP SUPPORT)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            // Gross Weight Block
            WeightTimestampInputBlock(
                label = stringResource(R.string.label_gross_weight),
                weightValue = formState.grossWeightText,
                onWeightChange = onGrossWeightChange,
                dateTimeLabel = "Gross Date & Time",
                dateTimeValue = formState.grossDateTime,
                onStampNow = onStampGrossNow,
                onPickDateTime = onOpenGrossPicker,
                inputTestTag = "gross_weight_input",
                stampTestTag = "stamp_gross_now_button",
                pickerTestTag = "pick_gross_datetime_button"
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Tare Weight Block
            WeightTimestampInputBlock(
                label = stringResource(R.string.label_tare_weight),
                weightValue = formState.tareWeightText,
                onWeightChange = onTareWeightChange,
                dateTimeLabel = "Tare Date & Time",
                dateTimeValue = formState.tareDateTime,
                onStampNow = onStampTareNow,
                onPickDateTime = onOpenTarePicker,
                inputTestTag = "tare_weight_input",
                stampTestTag = "stamp_tare_now_button",
                pickerTestTag = "pick_tare_datetime_button"
            )

            // Validation Error Banner
            if (formState.validationError != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = formState.validationError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            // Primary Save / Pending / Print Actions
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onSavePending,
                        enabled = formState.grossWeightKg != null || formState.tareWeightKg != null,
                        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_pending_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_save_pending),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    FilledTonalButton(
                        onClick = onSaveCompleted,
                        enabled = formState.canSaveAsCompleted,
                        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_slip_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (formState.isCompletingPendingSlip) "Complete Slip" else stringResource(R.string.action_save_slip),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Button(
                    onClick = onSaveAndPrint,
                    enabled = formState.canSaveAsCompleted || formState.canSaveAsPending,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_and_print_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Print,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (formState.canSaveAsCompleted) {
                            "Save & Print Half-Page Slip"
                        } else {
                            "Save Pending & Print 1st Weight"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun CompanyQuickSelectorCard(
    companies: List<CompanyEntity>,
    selectedCompany: CompanyEntity?,
    onSelectCompany: (CompanyEntity) -> Unit,
    onManageCompaniesClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primary,
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.label_select_company).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                )
                TextButton(
                    onClick = onManageCompaniesClick,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.testTag("quick_add_company_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AddBusiness,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Add / Manage",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { expanded = true }
                        .testTag("select_company_dropdown"),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Business,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedCompany?.name ?: "No Company Added",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (selectedCompany != null) {
                                    Text(
                                        text = "Next RST: ${selectedCompany.formattedNextRst()} • ${selectedCompany.phoneNumbers.ifBlank { selectedCompany.address }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Switch company",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.fillMaxWidth(0.85f)
                ) {
                    companies.forEach { company ->
                        val isSelected = company.id == selectedCompany?.id
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        text = company.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                    Text(
                                        text = "Next RST: ${company.formattedNextRst()} • ${company.phoneNumbers}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            trailingIcon = if (isSelected) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            } else null,
                            onClick = {
                                expanded = false
                                onSelectCompany(company)
                            },
                            modifier = Modifier.testTag("company_option_${company.id}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PendingVehiclesStrip(
    pendingSlips: List<WeighbridgeSlipEntity>,
    onSelectPending: (WeighbridgeSlipEntity) -> Unit
) {
    val extraColors = LocalKantaExtraColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = extraColors.pendingContainer.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, extraColors.pendingOnContainer.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.PendingActions,
                    contentDescription = null,
                    tint = extraColors.pendingOnContainer,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "PENDING 2ND WEIGHT (${pendingSlips.size}) — TAP VEHICLE TO COMPLETE",
                    style = MaterialTheme.typography.labelSmall,
                    color = extraColors.pendingOnContainer,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pendingSlips.take(8).forEach { slip ->
                    val firstWt = if (slip.grossWeightKg != null) {
                        "G: ${SlipDateTimeUtils.formatWeightPlain(slip.grossWeightKg)} kg"
                    } else {
                        "T: ${SlipDateTimeUtils.formatWeightPlain(slip.tareWeightKg)} kg"
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectPending(slip) }
                            .testTag("pending_vehicle_chip_${slip.id}"),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extraColors.pendingOnContainer.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = slip.vehicleNo,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${slip.rstNo} • $firstWt",
                                style = MaterialTheme.typography.bodySmall,
                                color = extraColors.pendingOnContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DigitalWeighbridgeReadout(formState: SlipFormState) {
    val extraColors = LocalKantaExtraColors.current
    val netKg = formState.netWeightKg
    val netColor = when {
        formState.hasNegativeNetWeight -> extraColors.perforationLine
        netKg != null -> extraColors.ledEmeraldDigit
        else -> extraColors.ledAmberDigit
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = extraColors.ledBackground,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DIGITAL WEIGHBRIDGE DISPLAY",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = extraColors.ledLabel
                )
                Text(
                    text = when {
                        formState.hasNegativeNetWeight -> "ERROR: TARE > GROSS"
                        netKg != null -> SlipDateTimeUtils.formatTonnes(netKg)
                        formState.canSaveAsPending -> "1ST WEIGHT READY"
                        else -> "AWAITING WEIGHT"
                    },
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = netColor
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "NET WEIGHT (GROSS - TARE)",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = extraColors.ledLabel
                    )
                    Text(
                        text = if (netKg != null) {
                            "${SlipDateTimeUtils.formatWeightPlain(netKg)} kg"
                        } else {
                            "--- kg"
                        },
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        color = netColor,
                        maxLines = 1
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "G: ${SlipDateTimeUtils.formatWeightPlain(formState.grossWeightKg)} kg",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = extraColors.ledAmberDigit
                    )
                    Text(
                        text = "T: ${SlipDateTimeUtils.formatWeightPlain(formState.tareWeightKg)} kg",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = extraColors.ledLabel
                    )
                }
            }
        }
    }
}

@Composable
private fun WeightTimestampInputBlock(
    label: String,
    weightValue: String,
    onWeightChange: (String) -> Unit,
    dateTimeLabel: String,
    dateTimeValue: String,
    onStampNow: () -> Unit,
    onPickDateTime: () -> Unit,
    inputTestTag: String,
    stampTestTag: String,
    pickerTestTag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = weightValue,
            onValueChange = onWeightChange,
            label = { Text(label) },
            placeholder = { Text("Enter weight in kg") },
            suffix = { Text("kg") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = MaterialTheme.typography.titleLarge.copy(
                fontFamily = JetBrainsMonoFontFamily
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(inputTestTag)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dateTimeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = dateTimeValue.ifBlank { "Auto-stamped on entry" },
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = onStampNow,
                    modifier = Modifier.testTag(stampTestTag)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = stringResource(R.string.cd_stamp_now),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Now")
                }
                IconButton(
                    onClick = onPickDateTime,
                    modifier = Modifier.testTag(pickerTestTag)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = stringResource(R.string.cd_pick_date_time),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
