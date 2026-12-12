package com.example.printing

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.local.WeighbridgeSlipEntity
import com.example.util.SlipDateTimeUtils
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

/**
 * Renders any WeighbridgeSlipEntity into a crisp, high-resolution PNG image matching
 * the exact classic Indian dot-matrix Kanta Parchi layout, ready for 1-tap WhatsApp / Share.
 */
object SlipImageGenerator {

    fun generateShareableSlipUri(
        context: Context,
        slip: WeighbridgeSlipEntity
    ): Uri {
        val bitmap = renderClassicSlipBitmap(slip)
        val outDir = File(context.cacheDir, "shared_slips").apply { mkdirs() }
        val safeRst = slip.rstNo.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "SLIP" }
        val outFile = File(outDir, "KantaParchi_${safeRst}.png")
        FileOutputStream(outFile).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
        bitmap.recycle()
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )
    }

    fun renderClassicSlipBitmap(slip: WeighbridgeSlipEntity): Bitmap {
        val width = 1240
        val padX = 56f
        val padY = 48f
        val contentRight = width - padX
        val centerX = width / 2f

        val inkColor = Color.parseColor("#111111")
        val paperColor = Color.parseColor("#FFFFFF")

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            typeface = Typeface.MONOSPACE
            textSize = 40f
            letterSpacing = 0.08f
            textAlign = Paint.Align.CENTER
        }
        val addrPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            typeface = Typeface.MONOSPACE
            textSize = 28f
            textAlign = Paint.Align.CENTER
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            typeface = Typeface.MONOSPACE
            textSize = 30f
            textAlign = Paint.Align.LEFT
        }
        val rightNumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            typeface = Typeface.MONOSPACE
            textSize = 30f
            textAlign = Paint.Align.RIGHT
        }
        val phonePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            typeface = Typeface.MONOSPACE
            textSize = 29f
            textAlign = Paint.Align.CENTER
        }
        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#222222")
            strokeWidth = 2.5f
            style = Paint.Style.STROKE
            pathEffect = DashPathEffect(floatArrayOf(16f, 10f), 0f)
        }

        val addrLines = slip.companyAddress
            .trim()
            .lines()
            .map { it.trim().uppercase(Locale.US) }
            .filter { it.isNotBlank() }

        val phoneText = slip.companyPhones.trim()

        // Calculate exact height dynamically so there is zero wasted blank space
        val lineStep = 44f
        var estimatedHeight = padY + 46f // Company Name
        estimatedHeight += addrLines.size * 36f
        estimatedHeight += 28f // dash 1
        estimatedHeight += lineStep * 2 // RST/Vehicle + Party/Material
        estimatedHeight += 28f // dash 2
        estimatedHeight += lineStep * 3 // Gross, Tare, Net
        estimatedHeight += 28f // dash 3
        estimatedHeight += lineStep // Charges
        estimatedHeight += 28f // dash 4
        if (phoneText.isNotBlank()) {
            estimatedHeight += 42f
        }
        estimatedHeight += padY

        val bitmap = Bitmap.createBitmap(width, estimatedHeight.toInt().coerceAtLeast(360), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(paperColor)

        var y = padY + 36f

        // Header: Company Name + Address
        canvas.drawText(
            slip.companyName.uppercase(Locale.US).ifBlank { "COMPANY NAME" },
            centerX,
            y,
            titlePaint
        )
        y += 38f

        addrLines.forEach { line ->
            canvas.drawText(line, centerX, y, addrPaint)
            y += 34f
        }

        // Dash 1
        y += 8f
        canvas.drawLine(padX, y, contentRight, y, dashPaint)
        y += 36f

        // Metadata 2-Column Block
        val rightColX = padX + (contentRight - padX) * 0.52f
        canvas.drawText("RST No.    : ${slip.rstNo.ifBlank { "---" }}", padX, y, bodyPaint)
        canvas.drawText(
            "Vehicle No.: ${slip.vehicleNo.uppercase(Locale.US).ifBlank { "---" }}",
            rightColX,
            y,
            bodyPaint
        )
        y += lineStep

        canvas.drawText(
            "Party name : ${slip.partyName.uppercase(Locale.US).ifBlank { "---" }.take(20)}",
            padX,
            y,
            bodyPaint
        )
        canvas.drawText(
            "MATERIAL   : ${slip.material.uppercase(Locale.US).ifBlank { "---" }.take(18)}",
            rightColX,
            y,
            bodyPaint
        )

        // Dash 2
        y += 18f
        canvas.drawLine(padX, y, contentRight, y, dashPaint)
        y += 38f

        // Weights Block: Gross, Tare, Net with Date & Time
        val wtRightX = padX + 370f
        val dateX = padX + 420f
        val timeX = padX + 820f
        val (grossDate, grossTime) = SlipDateTimeUtils.splitDateAndTime(slip.grossDateTime)
        val (tareDate, tareTime) = SlipDateTimeUtils.splitDateAndTime(slip.tareDateTime)

        canvas.drawText("Gross :", padX, y, bodyPaint)
        canvas.drawText(SlipDateTimeUtils.formatWeightDotMatrix(slip.grossWeightKg), wtRightX, y, rightNumPaint)
        if (grossDate.isNotBlank()) canvas.drawText("Date: $grossDate", dateX, y, bodyPaint)
        if (grossTime.isNotBlank()) canvas.drawText("Time: $grossTime", timeX, y, bodyPaint)
        y += lineStep

        canvas.drawText("Tare  :", padX, y, bodyPaint)
        canvas.drawText(SlipDateTimeUtils.formatWeightDotMatrix(slip.tareWeightKg), wtRightX, y, rightNumPaint)
        if (tareDate.isNotBlank()) canvas.drawText("Date: $tareDate", dateX, y, bodyPaint)
        if (tareTime.isNotBlank()) canvas.drawText("Time: $tareTime", timeX, y, bodyPaint)
        y += lineStep

        canvas.drawText("Net   :", padX, y, bodyPaint)
        canvas.drawText(SlipDateTimeUtils.formatWeightDotMatrix(slip.netWeightKg), wtRightX, y, rightNumPaint)

        // Dash 3
        y += 18f
        canvas.drawLine(padX, y, contentRight, y, dashPaint)
        y += 38f

        // Charges Row
        val chargesPlain = SlipDateTimeUtils.formatChargesPlain(slip.chargesRs)
        canvas.drawText("Charges    : Rs      $chargesPlain", padX, y, bodyPaint)

        // Dash 4
        y += 18f
        canvas.drawLine(padX, y, contentRight, y, dashPaint)

        // Phone Footer
        if (phoneText.isNotBlank()) {
            y += 38f
            canvas.drawText("Ph : $phoneText", centerX, y, phonePaint)
        }

        return bitmap
    }
}
