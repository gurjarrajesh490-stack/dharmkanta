package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterListOff
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CompanyEntity
import com.example.data.local.PrintCalibrationConfig
import com.example.data.local.WeighbridgeSlipEntity
import com.example.ui.components.FilterDatePickerDialog
import com.example.ui.components.FullSlipPreviewDialog
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalKantaExtraColors
import com.example.util.SlipDateTimeUtils
import com.example.viewmodel.HistoryFilterState
import com.example.viewmodel.HistoryStatusFilter

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.verticalScroll
import com.example.ui.components.LiveSlipPreviewCard

@Composable
fun HistoryScreen(
    companies: List<CompanyEntity>,
    filteredSlips: List<WeighbridgeSlipEntity>,
    totalPendingCount: Int,
    filterState: HistoryFilterState,
    printConfig: PrintCalibrationConfig,
    onSearchQueryChange: (String) -> Unit,
    onCompanyFilterChange: (Long?) -> Unit,
    onStatusFilterChange: (HistoryStatusFilter) -> Unit,
    onDateFilterChange: (String?) -> Unit,
    onClearFilters: () -> Unit,
    onCompletePendingSlip: (WeighbridgeSlipEntity) -> Unit,
    onEditSlip: (WeighbridgeSlipEntity) -> Unit,
    onReprintSlip: (WeighbridgeSlipEntity) -> Unit,
    onShareSlip: (WeighbridgeSlipEntity) -> Unit,
    onDeleteSlip: (WeighbridgeSlipEntity) -> Unit,
    onCreateFirstSlipClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var previewSlip by remember { mutableStateOf<WeighbridgeSlipEntity?>(null) }
    var deleteCandidate by remember { mutableStateOf<WeighbridgeSlipEntity?>(null) }
    var companyMenuExpanded by remember { mutableStateOf(false) }
    var selectedDesktopSlipId by remember { mutableStateOf<Long?>(null) }

    val selectedFilterCompanyName = remember(companies, filterState.companyId) {
        if (filterState.companyId == null) {
            "All Companies"
        } else {
            companies.firstOrNull { it.id == filterState.companyId }?.name ?: "Company"
        }
    }

    val selectedDesktopSlip = remember(filteredSlips, selectedDesktopSlipId) {
        filteredSlips.firstOrNull { it.id == selectedDesktopSlipId } ?: filteredSlips.firstOrNull()
    }

    val totalNetKg = remember(filteredSlips) {
        filteredSlips.sumOf { it.netWeightKg ?: 0L }
    }
    val totalChargesRs = remember(filteredSlips) {
        filteredSlips.sumOf { it.chargesRs }
    }
    val hasActiveFilters = filterState.companyId != null ||
        filterState.statusFilter != HistoryStatusFilter.ALL ||
        filterState.dateFilterIso != null ||
        filterState.searchQuery.isNotBlank()

    if (showDatePicker) {
        FilterDatePickerDialog(
            onDismiss = { showDatePicker = false },
            onDateSelected = { isoDate ->
                onDateFilterChange(isoDate)
                showDatePicker = false
            }
        )
    }

    previewSlip?.let { slip ->
        FullSlipPreviewDialog(
            slip = slip,
            config = printConfig,
            onDismiss = { previewSlip = null },
            onPrint = {
                previewSlip = null
                onReprintSlip(slip)
            },
            onShare = { onShareSlip(slip) }
        )
    }

    deleteCandidate?.let { slip ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Delete Weight Slip?") },
            text = { Text("Permanently remove slip ${slip.rstNo} (${slip.vehicleNo}) from history?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteSlip(slip)
                        deleteCandidate = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isDesktopLayout = maxWidth >= 840.dp

        Row(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = if (isDesktopLayout) {
                    Modifier
                        .weight(1.05f)
                        .fillMaxHeight()
                } else {
                    Modifier.fillMaxSize()
                },
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
        // Search & Filter Panel
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = filterState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text("Search Vehicle No., Party, RST No., Material...") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Search, contentDescription = null)
                        },
                        trailingIcon = if (filterState.searchQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = stringResource(R.string.cd_clear_search)
                                    )
                                }
                            }
                        } else null,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_search_input")
                    )

                    // Company Filter Dropdown + Date Filter Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            FilterChip(
                                selected = filterState.companyId != null,
                                onClick = { companyMenuExpanded = true },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Business,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = selectedFilterCompanyName,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("history_company_filter_chip")
                            )

                            DropdownMenu(
                                expanded = companyMenuExpanded,
                                onDismissRequest = { companyMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("All Companies") },
                                    onClick = {
                                        companyMenuExpanded = false
                                        onCompanyFilterChange(null)
                                    }
                                )
                                companies.forEach { company ->
                                    DropdownMenuItem(
                                        text = { Text(company.name) },
                                        onClick = {
                                            companyMenuExpanded = false
                                            onCompanyFilterChange(company.id)
                                        }
                                    )
                                }
                            }
                        }

                        FilterChip(
                            selected = filterState.dateFilterIso != null,
                            onClick = { showDatePicker = true },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = if (filterState.dateFilterIso != null) {
                                        SlipDateTimeUtils.formatIsoDateReadable(filterState.dateFilterIso)
                                    } else {
                                        "Pick Date"
                                    }
                                )
                            },
                            modifier = Modifier.testTag("history_date_filter_chip")
                        )
                    }

                    // Status + Quick Date Chips Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HistoryStatusFilter.entries.forEach { status ->
                            val label = if (status == HistoryStatusFilter.PENDING && totalPendingCount > 0) {
                                "Pending ($totalPendingCount)"
                            } else {
                                status.label
                            }
                            FilterChip(
                                selected = filterState.statusFilter == status,
                                onClick = { onStatusFilterChange(status) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("status_filter_${status.name.lowercase()}")
                            )
                        }

                        val todayIso = SlipDateTimeUtils.todayIsoDate()
                        FilterChip(
                            selected = filterState.dateFilterIso == todayIso,
                            onClick = {
                                onDateFilterChange(if (filterState.dateFilterIso == todayIso) null else todayIso)
                            },
                            label = { Text("Today") },
                            modifier = Modifier.testTag("date_filter_today")
                        )

                        if (hasActiveFilters) {
                            TextButton(
                                onClick = onClearFilters,
                                modifier = Modifier.testTag("clear_history_filters_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FilterListOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset")
                            }
                        }
                    }
                }
            }
        }

        // Summary KPI Bar
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SummaryMetric(label = "SLIPS", value = filteredSlips.size.toString())
                    SummaryMetric(label = "TOTAL NET", value = SlipDateTimeUtils.formatTonnes(totalNetKg).ifBlank { "0.000 MT" })
                    SummaryMetric(label = "CHARGES", value = SlipDateTimeUtils.formatCharges(totalChargesRs))
                }
            }
        }

        // Empty State or Slip Cards
        if (filteredSlips.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_weighbridge_banner_1797059849818),
                            contentDescription = stringResource(R.string.cd_weighbridge_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Text(
                            text = if (hasActiveFilters) "No Matching Slips Found" else "No Weight Slips Saved Yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (hasActiveFilters) {
                                "Try clearing your company, date, or search filter."
                            } else {
                                "Create your first weighbridge slip or save a vehicle's 1st weight as Pending."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (hasActiveFilters) {
                            FilledTonalButton(onClick = onClearFilters) {
                                Text("Clear All Filters")
                            }
                        } else {
                            Button(
                                onClick = onCreateFirstSlipClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                )
                            ) {
                                Text("Create New Slip")
                            }
                        }
                    }
                }
            }
        } else {
            items(filteredSlips, key = { it.id }) { slip ->
                val isSelectedOnDesktop = isDesktopLayout && selectedDesktopSlip?.id == slip.id
                Box(
                    modifier = if (isDesktopLayout) {
                        Modifier.clickable { selectedDesktopSlipId = slip.id }
                    } else {
                        Modifier
                    }
                ) {
                    HistorySlipCard(
                        slip = slip,
                        isDesktopSelected = isSelectedOnDesktop,
                        onCompletePending = { onCompletePendingSlip(slip) },
                        onReprint = { onReprintSlip(slip) },
                        onShare = { onShareSlip(slip) },
                        onPreview = {
                            if (isDesktopLayout) {
                                selectedDesktopSlipId = slip.id
                            } else {
                                previewSlip = slip
                            }
                        },
                        onEdit = { onEditSlip(slip) },
                        onDelete = { deleteCandidate = slip }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
            }

            if (isDesktopLayout) {
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(top = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (selectedDesktopSlip != null) {
                        LiveSlipPreviewCard(
                            slip = selectedDesktopSlip,
                            config = printConfig,
                            onPrintClick = { onReprintSlip(selectedDesktopSlip) },
                            onShareClick = { onShareSlip(selectedDesktopSlip) },
                            onExpandClick = { previewSlip = selectedDesktopSlip }
                        )
                        Button(
                            onClick = { onReprintSlip(selectedDesktopSlip) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("desktop_reprint_selected_slip_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Print,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Reprint Selected Slip (${selectedDesktopSlip.rstNo})")
                        }
                    } else {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Half-Page Print Preview",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Select any saved slip from the list on the left to inspect its 10\" × 6\" fanfold layout and reprint.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetric(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun HistorySlipCard(
    slip: WeighbridgeSlipEntity,
    isDesktopSelected: Boolean = false,
    onCompletePending: () -> Unit,
    onReprint: () -> Unit,
    onShare: () -> Unit,
    onPreview: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val extraColors = LocalKantaExtraColors.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_slip_card_${slip.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = if (isDesktopSelected) 4.dp else 1.dp,
        border = BorderStroke(
            width = if (isDesktopSelected || slip.isPending) 2.dp else 1.dp,
            color = when {
                isDesktopSelected -> MaterialTheme.colorScheme.secondary
                slip.isPending -> extraColors.pendingOnContainer.copy(alpha = 0.45f)
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header Row: RST No + Company + Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = slip.rstNo,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = slip.companyName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (slip.isPending) extraColors.pendingContainer else extraColors.completedContainer
                ) {
                    Text(
                        text = if (slip.isPending) "PENDING 2ND WT" else "COMPLETED",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (slip.isPending) extraColors.pendingOnContainer else extraColors.completedOnContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Vehicle, Party, Material Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = slip.vehicleNo.ifBlank { "---" },
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = listOfNotNull(
                            slip.partyName.takeIf { it.isNotBlank() },
                            slip.material.takeIf { it.isNotBlank() }
                        ).joinToString(" • ").ifBlank { "No party/material specified" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = SlipDateTimeUtils.formatCharges(slip.chargesRs),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Weight Grid
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    WeightMiniCol("GROSS", SlipDateTimeUtils.formatWeightKg(slip.grossWeightKg), SlipDateTimeUtils.format24HourDateTime(slip.grossDateTime))
                    WeightMiniCol("TARE", SlipDateTimeUtils.formatWeightKg(slip.tareWeightKg), SlipDateTimeUtils.format24HourDateTime(slip.tareDateTime))
                    WeightMiniCol(
                        label = "NET WEIGHT",
                        value = SlipDateTimeUtils.formatWeightKg(slip.netWeightKg),
                        sub = SlipDateTimeUtils.formatTonnes(slip.netWeightKg),
                        highlight = !slip.isPending
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (slip.isPending) {
                    Button(
                        onClick = onCompletePending,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("complete_pending_button_${slip.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PendingActions,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_complete_second_weight), fontSize = 12.sp)
                    }
                } else {
                    Button(
                        onClick = onReprint,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("reprint_slip_button_${slip.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Print,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Half-Page Reprint", fontSize = 12.sp)
                    }
                }

                Row {
                    if (slip.isPending) {
                        IconButton(
                            onClick = onReprint,
                            modifier = Modifier.testTag("reprint_pending_button_${slip.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Print,
                                contentDescription = stringResource(R.string.cd_print_slip)
                            )
                        }
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.testTag("share_slip_button_${slip.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Kanta Parchi",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = onPreview,
                        modifier = Modifier.testTag("preview_slip_button_${slip.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = stringResource(R.string.cd_preview_slip)
                        )
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_slip_button_${slip.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = stringResource(R.string.cd_edit_item)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_slip_button_${slip.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.cd_delete_item),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeightMiniCol(
    label: String,
    value: String,
    sub: String,
    highlight: Boolean = false
) {
    val extraColors = LocalKantaExtraColors.current
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
            color = if (highlight) extraColors.completedOnContainer else MaterialTheme.colorScheme.onSurface
        )
        if (sub.isNotBlank()) {
            Text(
                text = sub,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
