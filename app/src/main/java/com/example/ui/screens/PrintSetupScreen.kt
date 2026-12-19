package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.PaperPreset
import com.example.data.local.PaperUnit
import com.example.data.local.PrintCalibrationConfig
import com.example.data.local.PrintInkShade
import com.example.data.local.PrintOrientation
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalKantaExtraColors
import java.util.Locale

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.widthIn

private val MARGIN_OPTIONS_IN = listOf(0.15, 0.25, 0.35, 0.50)
private val FONT_SIZE_PRESETS = listOf(
    11 to "11pt",
    12 to "12pt",
    13 to "13pt",
    14 to "14pt",
    15 to "15pt"
)

@Composable
fun PrintSetupScreen(
    config: PrintCalibrationConfig,
    onSelectPreset: (PaperPreset) -> Unit,
    onSelectUnit: (PaperUnit) -> Unit,
    onSelectOrientation: (PrintOrientation) -> Unit,
    onSelectInkShade: (PrintInkShade) -> Unit,
    onApplyCustomDimensions: (width: Double, height: Double, unit: PaperUnit) -> Unit,
    onSelectMargin: (Double) -> Unit,
    onChangeFontSize: (Int) -> Unit,
    onToggleTearLine: (Boolean) -> Unit,
    onPrintTestSlip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extraColors = LocalKantaExtraColors.current

    var customWidthText by remember { mutableStateOf("") }
    var customHeightText by remember { mutableStateOf("") }

    LaunchedEffect(config.customWidthInches, config.customHeightInches, config.unit) {
        if (config.unit == PaperUnit.MILLIMETERS) {
            customWidthText = String.format(Locale.US, "%.0f", config.customWidthInches * 25.4)
            customHeightText = String.format(Locale.US, "%.0f", config.customHeightInches * 25.4)
        } else {
            customWidthText = String.format(Locale.US, "%.2f", config.customWidthInches).trimEnd('0').trimEnd('.')
            customHeightText = String.format(Locale.US, "%.2f", config.customHeightInches).trimEnd('0').trimEnd('.')
        }
    }

    val controlsContent: @Composable () -> Unit = {
        // Paper Format Presets Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Straighten,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CONTINUOUS PAPER HALF-PAGE FORMAT",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                PaperPreset.entries.forEach { preset ->
                    val selected = config.preset == preset
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectPreset(preset) }
                            .testTag("preset_${preset.name.lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        },
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { onSelectPreset(preset) }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = preset.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Selected preset",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Custom Width / Height Controls
                if (config.preset == PaperPreset.CUSTOM) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Units:",
                            style = MaterialTheme.typography.titleSmall
                        )
                        PaperUnit.entries.forEach { unit ->
                            FilterChip(
                                selected = config.unit == unit,
                                onClick = { onSelectUnit(unit) },
                                label = {
                                    Text(if (unit == PaperUnit.INCHES) "Inches (in)" else "Millimeters (mm)")
                                },
                                modifier = Modifier.testTag("unit_chip_${unit.label}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = customWidthText,
                            onValueChange = { customWidthText = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Width (${config.unit.label})") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("custom_width_input")
                        )
                        OutlinedTextField(
                            value = customHeightText,
                            onValueChange = { customHeightText = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Half Height (${config.unit.label})") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("custom_height_input")
                        )
                    }

                    Button(
                        onClick = {
                            val w = customWidthText.toDoubleOrNull() ?: return@Button
                            val h = customHeightText.toDoubleOrNull() ?: return@Button
                            onApplyCustomDimensions(w, h, config.unit)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("apply_custom_size_button")
                    ) {
                        Text("Apply Custom Half-Page Size")
                    }
                }
            }
        }

        // 3. Margin, Font Size & Perforation Guide Settings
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
                    text = "PRINT ALIGNMENT & MARGINS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                // Margin Chips
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Page Margin (Default 0.25 in)",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MARGIN_OPTIONS_IN.forEach { margin ->
                            val isSelected = kotlin.math.abs(config.marginInches - margin) < 0.01
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectMargin(margin) },
                                label = { Text("${margin}\"") },
                                modifier = Modifier.testTag("margin_chip_${(margin * 100).toInt()}")
                            )
                        }
                    }
                }

                // Print Orientation & Next-Line Stop Selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Print Orientation & Page Stop",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = config.orientation.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(PrintOrientation.AUTO, PrintOrientation.PORTRAIT).forEach { orient ->
                            FilterChip(
                                selected = config.orientation == orient,
                                onClick = { onSelectOrientation(orient) },
                                label = {
                                    Text(if (orient == PrintOrientation.AUTO) "Auto (P/L)" else "Portrait")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("orientation_chip_${orient.name.lowercase()}")
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(PrintOrientation.LANDSCAPE, PrintOrientation.COMPACT_STOP).forEach { orient ->
                            FilterChip(
                                selected = config.orientation == orient,
                                onClick = { onSelectOrientation(orient) },
                                label = {
                                    Text(if (orient == PrintOrientation.LANDSCAPE) "Landscape" else "Next-Line Stop")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("orientation_chip_${orient.name.lowercase()}")
                            )
                        }
                    }
                }

                // Regular Monospace Print Font Size Presets + Fine Stepper
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Print Font Size (Regular Monospace)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Clean thin dot-matrix font (${config.fontSizePt}pt — Recommended 13pt)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onChangeFontSize(config.fontSizePt - 1) },
                                enabled = config.fontSizePt > 10,
                                modifier = Modifier.testTag("decrease_font_size_button")
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease font size")
                            }
                            Text(
                                text = "${config.fontSizePt}pt",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            IconButton(
                                onClick = { onChangeFontSize(config.fontSizePt + 1) },
                                enabled = config.fontSizePt < 16,
                                modifier = Modifier.testTag("increase_font_size_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase font size")
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FONT_SIZE_PRESETS.forEach { (pt, label) ->
                            FilterChip(
                                selected = config.fontSizePt == pt,
                                onClick = { onChangeFontSize(pt) },
                                label = { Text(label, fontSize = 11.sp) },
                                modifier = Modifier.testTag("font_preset_$pt")
                            )
                        }
                    }
                }

                // Print Darkness / Ink Shade (Light / Soft / Dark)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Print Darkness / Ink Shade",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = config.inkShade.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PrintInkShade.entries.forEach { shade ->
                            FilterChip(
                                selected = config.inkShade == shade,
                                onClick = { onSelectInkShade(shade) },
                                label = { Text(shade.shortLabel) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ink_shade_chip_${shade.name.lowercase()}")
                            )
                        }
                    }
                }

                // Show Tear Line Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Show 6\" Perforation Guide in Preview",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Visualizes cut boundary on screen (never printed)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = config.showTearLineInPreview,
                        onCheckedChange = onToggleTearLine,
                        modifier = Modifier.testTag("toggle_tear_line_switch")
                    )
                }
            }
        }
    }

    val diagramAndCssContent: @Composable () -> Unit = {
        // Visual 10" x 12" Half-Page Continuous Sheet Diagram
        ContinuousSheetCalibrationDiagram(config = config)

        // Active @page CSS Inspector Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = extraColors.ledBackground
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "ACTIVE PRINT CSS CALIBRATION RULE",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = extraColors.ledLabel
                )
                Text(
                    text = config.cssPageRule(),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = extraColors.ledEmeraldDigit
                )
                Text(
                    text = "Android PrintAttributes MediaSize: ${config.widthMils} × ${config.heightMils} mils (${config.activeWidthMm}mm × ${config.activeHeightMm}mm)",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = extraColors.ledAmberDigit
                )
            }
        }

        // Test Calibration Print CTA
        Button(
            onClick = onPrintTestSlip,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ),
            contentPadding = PaddingValues(vertical = 15.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("print_test_slip_button")
        ) {
            Icon(
                imageVector = Icons.Default.Print,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.action_print_test_slip),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isDesktopLayout = maxWidth >= 840.dp
        if (isDesktopLayout) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1180.dp)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    controlsContent()
                    Spacer(modifier = Modifier.height(16.dp))
                }
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    diagramAndCssContent()
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ContinuousSheetCalibrationDiagram(config = config)
                controlsContent()
                // Active @page CSS Inspector Card & Test Button on mobile
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = extraColors.ledBackground
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "ACTIVE PRINT CSS CALIBRATION RULE",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = extraColors.ledLabel
                        )
                        Text(
                            text = config.cssPageRule(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = extraColors.ledEmeraldDigit
                        )
                        Text(
                            text = "Android PrintAttributes MediaSize: ${config.widthMils} × ${config.heightMils} mils (${config.activeWidthMm}mm × ${config.activeHeightMm}mm)",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = extraColors.ledAmberDigit
                        )
                    }
                }
                Button(
                    onClick = onPrintTestSlip,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    contentPadding = PaddingValues(vertical = 15.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("print_test_slip_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Print,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_print_test_slip),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ContinuousSheetCalibrationDiagram(config: PrintCalibrationConfig) {
    val extraColors = LocalKantaExtraColors.current
    val fullHeightInches = config.activeHeightInches * 2.0
    val fullHeightStr = String.format(Locale.US, "%.1f", fullHeightInches).trimEnd('0').trimEnd('.')
    val widthStr = String.format(Locale.US, "%.1f", config.activeWidthInches).trimEnd('0').trimEnd('.')
    val halfHeightStr = String.format(Locale.US, "%.1f", config.activeHeightInches).trimEnd('0').trimEnd('.')

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "CONTINUOUS FANFOLD SHEET MAP ($widthStr\" × $fullHeightStr\" FULL)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Top Half (Active Print Area)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = extraColors.fanfoldPaper,
                        shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)
                    )
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "TOP HALF — ACTIVE SLIP PRINT AREA",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = extraColors.completedOnContainer
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "$widthStr\" wide × $halfHeightStr\" high  (${config.activeWidthMm}mm × ${config.activeHeightMm}mm)",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.5.sp,
                        color = extraColors.fanfoldInk
                    )
                    Text(
                        text = "Printer prints cleanly inside this zone & stops at perforation",
                        style = MaterialTheme.typography.bodySmall,
                        color = extraColors.fanfoldInkMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Perforation Cut Line
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(extraColors.perforationSoft)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCut,
                    contentDescription = null,
                    tint = extraColors.perforationLine,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "$halfHeightStr\" HALF-PAGE PERFORATION / TEAR MARK",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    color = extraColors.perforationLine
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
            ) {
                drawLine(
                    color = extraColors.perforationLine,
                    start = Offset(0f, 1f),
                    end = Offset(size.width, 1f),
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                )
            }

            // Bottom Half (Safe Blank Area)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp)
                    )
                    .padding(vertical = 12.dp, horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "BOTTOM HALF ($widthStr\" × $halfHeightStr\") — STRICTLY BLANK / ZERO OVERFLOW",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
