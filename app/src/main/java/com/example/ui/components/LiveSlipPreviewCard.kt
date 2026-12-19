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
    val ink = Color(android.graphics.Color.parseColor(config.inkShade.hexColor))
    val dashInk = Color(android.graphics.Color.parseColor(config.inkShade.dashHexColor))
    val (grossDate, grossTime) = SlipDateTimeUtils.splitDateAndTime(slip.grossDateTime)
    val (tareDate, tareTime) = SlipDateTimeUtils.splitDateAndTime(slip.tareDateTime)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
            .background(extraColors.fanfoldPaper)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.Top
        ) {
            TractorFeedStrip(holeColor = extraColors.fanfoldEdge)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp)
            ) {
                // Company Name & Address (Centered, Regular Crisp Monospace)
                Text(
                    text = slip.companyName.uppercase(Locale.US).ifBlank { "COMPANY NAME" },
                    fontFamily = monoFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    letterSpacing = 1.sp,
                    color = ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (slip.companyAddress.isNotBlank()) {
                    Text(
                        text = slip.companyAddress.uppercase(Locale.US),
                        fontFamily = monoFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 9.5.sp,
                        color = ink,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                ClassicDashedLine(color = dashInk)
                Spacer(modifier = Modifier.height(4.dp))

                // 2-Column Metadata: RST No. / Vehicle No. & Party name / MATERIAL
                ClassicMetaRow(
                    leftLabel = "RST No.",
                    leftValue = slip.rstNo.ifBlank { "---" },
                    rightLabel = "Vehicle No.",
                    rightValue = slip.vehicleNo.uppercase(Locale.US).ifBlank { "---" },
                    ink = ink
                )
                ClassicMetaRow(
                    leftLabel = "Party name",
                    leftValue = slip.partyName.uppercase(Locale.US).ifBlank { "---" },
                    rightLabel = "MATERIAL",
                    rightValue = slip.material.uppercase(Locale.US).ifBlank { "---" },
                    ink = ink
                )

                Spacer(modifier = Modifier.height(4.dp))
                ClassicDashedLine(color = dashInk)
                Spacer(modifier = Modifier.height(4.dp))

                // Gross / Tare / Net with Date & Time
                ClassicWeightRow(
                    label = "Gross",
                    weightText = SlipDateTimeUtils.formatWeightDotMatrix(slip.grossWeightKg),
                    dateText = grossDate,
                    timeText = grossTime,
                    ink = ink
                )
                ClassicWeightRow(
                    label = "Tare",
                    weightText = SlipDateTimeUtils.formatWeightDotMatrix(slip.tareWeightKg),
                    dateText = tareDate,
                    timeText = tareTime,
                    ink = ink
                )
                ClassicWeightRow(
                    label = "Net",
                    weightText = SlipDateTimeUtils.formatWeightDotMatrix(slip.netWeightKg),
                    dateText = "",
                    timeText = "",
                    ink = ink
                )

                Spacer(modifier = Modifier.height(4.dp))
                ClassicDashedLine(color = dashInk)
                Spacer(modifier = Modifier.height(4.dp))

                // Charges Row
                Text(
                    text = "Charges     : Rs     ${SlipDateTimeUtils.formatChargesPlain(slip.chargesRs)}",
                    fontFamily = monoFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 9.5.sp,
                    color = ink
                )

                Spacer(modifier = Modifier.height(4.dp))
                ClassicDashedLine(color = dashInk)

                if (slip.companyPhones.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ph : ${slip.companyPhones.trim()}",
                        fontFamily = monoFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 9.5.sp,
                        color = ink,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            TractorFeedStrip(holeColor = extraColors.fanfoldEdge)
        }

        if (showPerforationFooter) {
            PerforationTearBoundary(
                label = "NEXT-LINE STOP • ${config.fontSizePt}pt REGULAR MONO • ${config.orientation.displayName.uppercase()}"
            )
        }
    }
}

@Composable
private fun ClassicDashedLine(color: Color) {
    Text(
        text = "-".repeat(96),
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 9.sp,
        lineHeight = 10.sp,
        letterSpacing = 0.sp,
        color = color,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ClassicMetaRow(
    leftLabel: String,
    leftValue: String,
    rightLabel: String,
    rightValue: String,
    ink: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "$leftLabel : $leftValue",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 9.sp,
            color = ink,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "$rightLabel : $rightValue",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 9.sp,
            color = ink,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ClassicWeightRow(
    label: String,
    weightText: String,
    dateText: String,
    timeText: String,
    ink: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label :",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 9.5.sp,
            color = ink,
            modifier = Modifier.weight(0.20f),
            maxLines = 1
        )
        Text(
            text = weightText,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 9.5.sp,
            color = ink,
            textAlign = TextAlign.End,
            modifier = Modifier
                .weight(0.28f)
                .padding(end = 6.dp),
            maxLines = 1
        )
        Text(
            text = if (dateText.isNotBlank()) "Date:$dateText" else "",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 8.5.sp,
            color = ink,
            modifier = Modifier.weight(0.32f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = if (timeText.isNotBlank()) "Time:$timeText" else "",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 8.5.sp,
            color = ink,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.20f),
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
                        Text("Share Parchi")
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
