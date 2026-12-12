package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.PrintCalibrationConfig
import com.example.data.local.WeighbridgeSlipEntity
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalKantaExtraColors
import com.example.util.SlipDateTimeUtils
import java.util.Locale

@Composable
fun LiveSlipPreviewCard(
    slip: WeighbridgeSlipEntity,
    config: PrintCalibrationConfig,
    modifier: Modifier = Modifier,
    onPrintClick: (() -> Unit)? = null,
    onShareClick: (() -> Unit)? = null,
    onExpandClick: (() -> Unit)? = null
) {
    val extraColors = LocalKantaExtraColors.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top calibration header strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "LIVE FANFOLD PREVIEW",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Top Half • ${config.formattedDimensionsBadge()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (onExpandClick != null) {
                        IconButton(
                            onClick = onExpandClick,
                            modifier = Modifier.testTag("expand_preview_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fullscreen,
                                contentDescription = stringResource(R.string.cd_preview_slip)
                            )
                        }
                    }
                    if (onShareClick != null) {
                        IconButton(
                            onClick = onShareClick,
                            modifier = Modifier.testTag("share_preview_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share weight slip"
                            )
                        }
                    }
                    if (onPrintClick != null) {
                        IconButton(
                            onClick = onPrintClick,
                            modifier = Modifier.testTag("quick_print_preview_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Print,
                                contentDescription = stringResource(R.string.cd_print_slip),
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Authentic continuous fanfold paper with tractor-feed sprocket strips
            FanfoldPaperSheet(
                slip = slip,
                config = config,
                showPerforationFooter = config.showTearLineInPreview
            )

            // Subtle visual cue showing bottom half stays clean/blank
            if (config.showTearLineInPreview) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = extraColors.fanfoldEdge.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = extraColors.fanfoldEdge,
                            shape = RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp)
                        )
                        .padding(vertical = 8.dp, horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "BOTTOM HALF OF SHEET — RESERVED BLANK FOR NEXT SLIP",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = extraColors.fanfoldInkMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun FanfoldPaperSheet(
    slip: WeighbridgeSlipEntity,
    config: PrintCalibrationConfig,
    showPerforationFooter: Boolean,
    modifier: Modifier = Modifier
) {
    val extraColors = LocalKantaExtraColors.current
    val monoFont = JetBrainsMonoFontFamily
    val ink = extraColors.fanfoldInk
    val inkMuted = extraColors.fanfoldInkMuted

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
            .background(extraColors.fanfoldPaper)
            .border(
                width = 1.dp,
                color = extraColors.fanfoldEdge,
                shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Left tractor-feed sprocket holes
            TractorFeedStrip(holeColor = extraColors.fanfoldEdge)

            // Center monospaced dot-matrix print body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp)
            ) {
                // Company Header
                Text(
                    text = slip.companyName.uppercase(Locale.US).ifBlank { "COMPANY NAME" },
                    fontFamily = monoFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (slip.companyAddress.isNotBlank()) {
                    Text(
                        text = slip.companyAddress,
                        fontFamily = monoFont,
                        fontSize = 9.5.sp,
                        color = inkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                DashedReceiptDivider(color = ink)
                Spacer(modifier = Modifier.height(5.dp))

                // Title & RST Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (slip.isPending) "WEIGHT SLIP [PENDING]" else "WEIGHBRIDGE SLIP",
                        fontFamily = monoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = if (slip.isPending) extraColors.pendingOnContainer else ink
                    )
                    Text(
                        text = "RST: ${slip.rstNo.ifBlank { "---" }}",
                        fontFamily = monoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = ink
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Slip Metadata
                ReceiptKeyValueRow("VEHICLE ", slip.vehicleNo.ifBlank { "---" }, boldValue = true)
                ReceiptKeyValueRow("PARTY   ", slip.partyName.ifBlank { "---" })
                ReceiptKeyValueRow("MATERIAL", slip.material.ifBlank { "---" })
                ReceiptKeyValueRow("CHARGES ", SlipDateTimeUtils.formatCharges(slip.chargesRs), boldValue = true)

                Spacer(modifier = Modifier.height(6.dp))
                DashedReceiptDivider(color = ink)
                Spacer(modifier = Modifier.height(5.dp))

                // Weight Table Header
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "WEIGHT TYPE",
                        fontFamily = monoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = inkMuted,
                        modifier = Modifier.weight(0.32f)
                    )
                    Text(
                        text = "KG",
                        fontFamily = monoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = inkMuted,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.28f)
                    )
                    Text(
                        text = "DATE & TIME",
                        fontFamily = monoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = inkMuted,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.40f)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Gross Row
                WeightReceiptRow(
                    label = "GROSS WT",
                    weightText = SlipDateTimeUtils.formatWeightPlain(slip.grossWeightKg),
                    dateTimeText = slip.grossDateTime.ifBlank { "---" },
                    isHighlight = false
                )
                // Tare Row
                WeightReceiptRow(
                    label = "TARE WT",
                    weightText = SlipDateTimeUtils.formatWeightPlain(slip.tareWeightKg),
                    dateTimeText = slip.tareDateTime.ifBlank { "---" },
                    isHighlight = false
                )

                Spacer(modifier = Modifier.height(4.dp))
                DashedReceiptDivider(color = inkMuted)
                Spacer(modifier = Modifier.height(4.dp))

                // Net Row
                WeightReceiptRow(
                    label = "NET WT",
                    weightText = if (slip.netWeightKg != null) {
                        "${SlipDateTimeUtils.formatWeightPlain(slip.netWeightKg)} kg"
                    } else {
                        "PENDING"
                    },
                    dateTimeText = SlipDateTimeUtils.formatTonnes(slip.netWeightKg),
                    isHighlight = true
                )

                Spacer(modifier = Modifier.height(6.dp))
                DashedReceiptDivider(color = ink)
                Spacer(modifier = Modifier.height(6.dp))

                // Signatures & Contact Footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Driver Sign: ________",
                        fontFamily = monoFont,
                        fontSize = 9.sp,
                        color = inkMuted
                    )
                    Text(
                        text = "Operator: ________",
                        fontFamily = monoFont,
                        fontSize = 9.sp,
                        color = inkMuted
                    )
                }

                if (slip.companyPhones.isNotBlank()) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "Ph: ${slip.companyPhones}",
                        fontFamily = monoFont,
                        fontSize = 9.sp,
                        color = inkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Right tractor-feed sprocket holes
            TractorFeedStrip(holeColor = extraColors.fanfoldEdge)
        }

        // Exact 10" x 6" Perforation Cut Boundary
        if (showPerforationFooter) {
            PerforationTearBoundary(
                label = "TEAR / CUT MARK • ${config.formattedDimensionsBadge()} • MARGIN ${config.marginInches}\""
            )
        }
    }
}

@Composable
private fun ReceiptKeyValueRow(
    label: String,
    value: String,
    boldValue: Boolean = false
) {
    val extraColors = LocalKantaExtraColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp)
    ) {
        Text(
            text = "$label: ",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = extraColors.fanfoldInkMuted
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = if (boldValue) FontWeight.Bold else FontWeight.Normal,
            fontSize = 10.sp,
            color = extraColors.fanfoldInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WeightReceiptRow(
    label: String,
    weightText: String,
    dateTimeText: String,
    isHighlight: Boolean
) {
    val extraColors = LocalKantaExtraColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Medium,
            fontSize = if (isHighlight) 11.sp else 10.sp,
            color = extraColors.fanfoldInk,
            modifier = Modifier.weight(0.32f)
        )
        Text(
            text = weightText,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (isHighlight) 11.5.sp else 10.sp,
            color = if (isHighlight) extraColors.completedOnContainer else extraColors.fanfoldInk,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.28f),
            maxLines = 1
        )
        Text(
            text = dateTimeText,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = if (isHighlight) FontWeight.Medium else FontWeight.Normal,
            fontSize = 8.5.sp,
            color = extraColors.fanfoldInkMuted,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.40f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TractorFeedStrip(holeColor: Color) {
    Column(
        modifier = Modifier
            .width(12.dp)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        repeat(8) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(holeColor)
            )
        }
    }
}

@Composable
private fun DashedReceiptDivider(color: Color) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
    ) {
        drawLine(
            color = color.copy(alpha = 0.7f),
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            strokeWidth = 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f)
        )
    }
}

@Composable
private fun PerforationTearBoundary(label: String) {
    val extraColors = LocalKantaExtraColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(extraColors.perforationSoft.copy(alpha = 0.55f))
            .padding(vertical = 4.dp, horizontal = 8.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
        ) {
            drawLine(
                color = extraColors.perforationLine,
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), 0f)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.ContentCut,
                contentDescription = "Half-page perforation mark",
                tint = extraColors.perforationLine,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 8.5.sp,
                color = extraColors.perforationLine,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun FullSlipPreviewDialog(
    slip: WeighbridgeSlipEntity,
    config: PrintCalibrationConfig,
    onDismiss: () -> Unit,
    onPrint: () -> Unit,
    onShare: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Half-Page Print Preview",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = config.cssPageRule(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close preview"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    FanfoldPaperSheet(
                        slip = slip,
                        config = config,
                        showPerforationFooter = true,
                        modifier = Modifier.width(460.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onShare,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dialog_share_slip_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share Text")
                    }

                    Button(
                        onClick = onPrint,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("dialog_print_slip_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Print,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Print Half-Page")
                    }
                }
            }
        }
    }
}
