package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CompanyEntity
import com.example.data.local.WeighbridgeSlipEntity
import com.example.ui.theme.JetBrainsMonoFontFamily

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.widthIn

@Composable
fun CompaniesScreen(
    companies: List<CompanyEntity>,
    selectedCompanyId: Long,
    allSlips: List<WeighbridgeSlipEntity>,
    onSelectAndUseCompany: (CompanyEntity) -> Unit,
    onAddCompany: (name: String, address: String, phones: String, prefix: String, startSerial: Int) -> Unit,
    onUpdateCompany: (existing: CompanyEntity, name: String, address: String, phones: String, prefix: String, startSerial: Int, nextSerial: Int) -> Unit,
    onDeleteCompany: (CompanyEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingCompany by remember { mutableStateOf<CompanyEntity?>(null) }
    var deletingCompany by remember { mutableStateOf<CompanyEntity?>(null) }

    val slipCountByCompany = remember(allSlips) {
        allSlips.groupingBy { it.companyId }.eachCount()
    }

    if (showAddDialog) {
        CompanyEditorDialog(
            existing = null,
            onDismiss = { showAddDialog = false },
            onSave = { name, address, phones, prefix, startSerial, _ ->
                onAddCompany(name, address, phones, prefix, startSerial)
                showAddDialog = false
            }
        )
    }

    editingCompany?.let { target ->
        CompanyEditorDialog(
            existing = target,
            onDismiss = { editingCompany = null },
            onSave = { name, address, phones, prefix, startSerial, nextSerial ->
                onUpdateCompany(target, name, address, phones, prefix, startSerial, nextSerial)
                editingCompany = null
            }
        )
    }

    deletingCompany?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingCompany = null },
            title = { Text("Delete Company?") },
            text = {
                Text(
                    "Remove \"${target.name}\"? Existing slips already saved in History will remain preserved with their original company header."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteCompany(target)
                        deletingCompany = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingCompany = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isTwoColumn = maxWidth >= 840.dp
        val companyRows = remember(companies) { companies.chunked(2) }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1120.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Hero Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isTwoColumn) 156.dp else 132.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_weighbridge_banner_1797059849818),
                                contentDescription = stringResource(R.string.cd_weighbridge_banner),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Multi-Company Weighbridge Firms",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "${companies.size} registered firm(s) with independent RST numbering",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { showAddDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                ),
                                modifier = Modifier.testTag("add_company_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.action_add_company))
                            }
                        }
                    }
                }
            }

            if (isTwoColumn) {
                items(companyRows) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        pair.forEach { company ->
                            Box(modifier = Modifier.weight(1f)) {
                                CompanyCard(
                                    company = company,
                                    isSelected = company.id == selectedCompanyId,
                                    slipCount = slipCountByCompany[company.id] ?: 0,
                                    canDelete = companies.size > 1,
                                    onUseClick = { onSelectAndUseCompany(company) },
                                    onEditClick = { editingCompany = company },
                                    onDeleteClick = { deletingCompany = company }
                                )
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(companies, key = { it.id }) { company ->
                    CompanyCard(
                        company = company,
                        isSelected = company.id == selectedCompanyId,
                        slipCount = slipCountByCompany[company.id] ?: 0,
                        canDelete = companies.size > 1,
                        onUseClick = { onSelectAndUseCompany(company) },
                        onEditClick = { editingCompany = company },
                        onDeleteClick = { deletingCompany = company }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun CompanyCard(
    company: CompanyEntity,
    isSelected: Boolean,
    slipCount: Int,
    canDelete: Boolean,
    onUseClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("company_card_${company.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = if (isSelected) 3.dp else 1.dp,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Business,
                            contentDescription = null,
                            tint = if (isSelected) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = company.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isSelected) {
                                Text(
                                    text = "ACTIVE FIRM",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "$slipCount slips issued",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.testTag("edit_company_${company.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = stringResource(R.string.cd_edit_item)
                        )
                    }
                    if (canDelete) {
                        IconButton(
                            onClick = onDeleteClick,
                            modifier = Modifier.testTag("delete_company_${company.id}")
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

            if (company.address.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = company.address,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (company.phoneNumbers.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = company.phoneNumbers,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Tag,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Prefix: ${company.rstPrefix.ifBlank { "(None)" }}  •  Next RST: ${company.formattedNextRst()}",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    FilledTonalButton(
                        onClick = onUseClick,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("use_company_${company.id}")
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Create Slip")
                        } else {
                            Text("Select Firm")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompanyEditorDialog(
    existing: CompanyEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, address: String, phones: String, prefix: String, startSerial: Int, nextSerial: Int) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var address by remember { mutableStateOf(existing?.address ?: "") }
    var phones by remember { mutableStateOf(existing?.phoneNumbers ?: "") }
    var prefix by remember { mutableStateOf(existing?.rstPrefix ?: "") }
    var startSerialText by remember { mutableStateOf((existing?.startingSerial ?: 1001).toString()) }
    var nextSerialText by remember { mutableStateOf((existing?.nextSerial ?: 1001).toString()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (existing == null) "Add New Company / Firm" else "Edit Company Details")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorText = null
                    },
                    label = { Text("Company / Firm Name *") },
                    placeholder = { Text("e.g. Balaji Trading Company") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("company_name_input")
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Full Address") },
                    placeholder = { Text("Plot / Mandi / Highway Address") },
                    maxLines = 2,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("company_address_input")
                )

                OutlinedTextField(
                    value = phones,
                    onValueChange = { phones = it },
                    label = { Text("Phone Numbers (Slip Footer)") },
                    placeholder = { Text("+91 98290-11223 / +91 94140-55667") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("company_phone_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = prefix,
                        onValueChange = { prefix = it.uppercase().take(10) },
                        label = { Text("RST Prefix") },
                        placeholder = { Text("BTC-") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("company_prefix_input")
                    )

                    OutlinedTextField(
                        value = startSerialText,
                        onValueChange = { startSerialText = it.filter { ch -> ch.isDigit() }.take(7) },
                        label = { Text("Start Serial") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("company_start_serial_input")
                    )
                }

                if (existing != null) {
                    OutlinedTextField(
                        value = nextSerialText,
                        onValueChange = { nextSerialText = it.filter { ch -> ch.isDigit() }.take(7) },
                        label = { Text("Next RST Serial Number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        supportingText = {
                            val previewNum = nextSerialText.toIntOrNull() ?: existing.nextSerial
                            Text("Next slip will be: ${prefix.trim()}$previewNum")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("company_next_serial_input")
                    )
                }

                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.trim().isEmpty()) {
                        errorText = "Company name is required."
                        return@Button
                    }
                    val startNum = startSerialText.toIntOrNull()?.coerceAtLeast(1) ?: 1001
                    val nextNum = if (existing == null) {
                        startNum
                    } else {
                        nextSerialText.toIntOrNull()?.coerceAtLeast(1) ?: startNum
                    }
                    onSave(name, address, phones, prefix, startNum, nextNum)
                },
                modifier = Modifier.testTag("save_company_dialog_button")
            ) {
                Text(if (existing == null) "Add Firm" else "Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
