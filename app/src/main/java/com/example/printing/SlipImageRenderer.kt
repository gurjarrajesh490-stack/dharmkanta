package com.example.printing

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import com.example.data.local.PrintInkShade
import com.example.data.local.WeighbridgeSlipEntity
import com.example.util.SlipDateTimeUtils
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

/**
 * Renders ONLY the classic Kanta Parchi weighbridge slip onto a clean white PNG image
 * (no app UI, no outer border box, no extra banners) ready for WhatsApp/system sharing.
 */
object SlipImageRenderer {

    fun renderSlipToPngFile(
        context: Context,
        slip: WeighbridgeSlipEntity,
        inkShade: PrintInkShade = PrintInkShade.SOFT
    ): File {
        val widthPx = 1120
        val padX = 56f
        val padTop = 52f
        val padBottom = 48f
        val inkColorInt = Color.parseColor(inkShade.hexColor)
        val dashColorInt = Color.parseColor(inkShade.dashHexColor)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColorInt
            typeface = Typeface.MONOSPACE
            textSize = 36f
            letterSpacing = 0.12f
            textAlign = Paint.Align.CENTER
        }
        val addrPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColorInt
            typeface = Typeface.MONOSPACE
            textSize = 25f
            letterSpacing = 0.04f
            textAlign = Paint.Align.CENTER
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColorInt
            typeface = Typeface.MONOSPACE
            textSize = 27f
            letterSpacing = 0.02f
            textAlign = Paint.Align.LEFT
        }
        val bodyRightPaint = Paint(bodyPaint).apply {
            textAlign = Paint.Align.RIGHT
        }
        val footerPaint = Paint(bodyPaint).apply {
            textAlign = Paint.Align.CENTER
        }
        val dashTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dashColorInt
            typeface = Typeface.MONOSPACE
            textSize = 25f
            textAlign = Paint.Align.LEFT
        }

        val addrLines = slip.companyAddress
            .trim()
            .lines()
            .map { it.trim().uppercase(Locale.US) }
            .filter { it.isNotBlank() }

        val phoneText = slip.companyPhones.trim()
        val lineGap = 46f
        val dashGap = 24f

        // Compute exact tight height so image ends cleanly right after the phone line
        var totalHeight = padTop + 44f // company name
        totalHeight += addrLines.size * 36f
        totalHeight += dashGap * 2f // dash 1
        totalHeight += lineGap * 2f // RST/Vehicle + Party/Material
        totalHeight += dashGap * 2f // dash 2
        totalHeight += lineGap * 3f // Gross, Tare, Net
        totalHeight += dashGap * 2f // dash 3
        totalHeight += lineGap      // Charges
        totalHeight += dashGap * 2f // dash 4
        if (phoneText.isNotBlank()) {
            totalHeight += 38f
        }
        totalHeight += padBottom

        val bitmap = Bitmap.createBitmap(widthPx, totalHeight.toInt(), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val centerX = widthPx / 2f
        val rightX = widthPx - padX
        val usableWidth = rightX - padX
        val singleDashW = dashTextPaint.measureText("-").coerceAtLeast(1f)
        val asciiDashLine = "-".repeat((usableWidth / singleDashW).toInt().coerceAtLeast(20))
        var y = padTop + 30f

        fun drawDash() {
            y += dashGap * 0.65f
            canvas.drawText(asciiDashLine, padX, y, dashTextPaint)
            y += dashGap * 1.35f
        }

        // 1. Company Header
        canvas.drawText(
            slip.companyName.uppercase(Locale.US).ifBlank { "WEIGHBRIDGE SLIP" },
            centerX,
            y,
            titlePaint
        )
        y += 40f
        addrLines.forEach { line ->
            canvas.drawText(line, centerX, y, addrPaint)
            y += 36f
        }

        drawDash()

        // 2. Two-Column Metadata (RST / Vehicle & Party / Material)
        val col2X = padX + usableWidth * 0.52f
        val rstVal = slip.rstNo.ifBlank { "---" }
        val vehVal = slip.vehicleNo.uppercase(Locale.US).ifBlank { "---" }
        val partyVal = slip.partyName.uppercase(Locale.US).ifBlank { "---" }
        val matVal = slip.material.uppercase(Locale.US).ifBlank { "---" }

        canvas.drawText("RST No.    : $rstVal", padX, y, bodyPaint)
        canvas.drawText("Vehicle No.: $vehVal", col2X, y, bodyPaint)
        y += lineGap

        canvas.drawText("Party name : $partyVal", padX, y, bodyPaint)
        canvas.drawText("MATERIAL   : $matVal", col2X, y, bodyPaint)
        y += 14f

        drawDash()

        // 3. Weights (Gross, Tare, Net with Date & 24-hr Time)
        val (grossDate, grossTime) = SlipDateTimeUtils.splitDateAndTime(slip.grossDateTime)
        val (tareDate, tareTime) = SlipDateTimeUtils.splitDateAndTime(slip.tareDateTime)
        val wtRightX = padX + 355f
        val dateX = padX + 425f
        val timeX = padX + 790f

        fun drawWeightRow(label: String, weightKg: Long?, dateStr: String, timeStr: String) {
            canvas.drawText(String.format(Locale.US, "%-5s :", label), padX, y, bodyPaint)
            canvas.drawText(SlipDateTimeUtils.formatWeightDotMatrix(weightKg), wtRightX, y, bodyRightPaint)
            if (dateStr.isNotBlank()) {
                canvas.drawText("Date: $dateStr", dateX, y, bodyPaint)
            }
            if (timeStr.isNotBlank()) {
                canvas.drawText("Time: $timeStr", timeX, y, bodyPaint)
            }
            y += lineGap
        }

        drawWeightRow("Gross", slip.grossWeightKg, grossDate, grossTime)
        drawWeightRow("Tare", slip.tareWeightKg, tareDate, tareTime)
        drawWeightRow("Net", slip.netWeightKg, "", "")
        y -= 26f

        drawDash()

        // 4. Charges
        val chargesPlain = SlipDateTimeUtils.formatChargesPlain(slip.chargesRs)
        canvas.drawText("Charges    : Rs      $chargesPlain", padX, y, bodyPaint)
        y += 14f

        drawDash()

        // 5. Phone Footer
        if (phoneText.isNotBlank()) {
            canvas.drawText("Ph : $phoneText", centerX, y + 6f, footerPaint)
        }

        val shareDir = File(context.cacheDir, "shared_slips").apply { mkdirs() }
        // Keep cache tidy by removing older temporary slip PNGs
        shareDir.listFiles()?.forEach { old -> old.delete() }

        val safeRst = slip.rstNo.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "SLIP" }
        val outFile = File(shareDir, "KantaParchi_$safeRst.png")
        FileOutputStream(outFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
        }
        bitmap.recycle()
        return outFile
    }
}
