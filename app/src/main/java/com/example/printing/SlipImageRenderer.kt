package com.example.printing

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Typeface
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

    fun renderSlipToPngFile(context: Context, slip: WeighbridgeSlipEntity): File {
        val widthPx = 1200
        val padX = 56f
        val padTop = 52f
        val padBottom = 48f
        val usableW = widthPx - padX * 2f

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            textSize = 36f
            letterSpacing = 0.08f
            textAlign = Paint.Align.CENTER
        }
        val addrPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            textSize = 25f
            letterSpacing = 0.02f
            textAlign = Paint.Align.CENTER
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            textSize = 27f
            textAlign = Paint.Align.LEFT
        }
        val bodyRightPaint = Paint(bodyPaint).apply {
            textAlign = Paint.Align.RIGHT
        }
        val footerPaint = Paint(bodyPaint).apply {
            textAlign = Paint.Align.CENTER
        }
        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 2.2f
            pathEffect = DashPathEffect(floatArrayOf(14f, 8f), 0f)
        }

        fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
            val clean = text.trim()
            if (clean.isEmpty()) return listOf("")
            if (paint.measureText(clean) <= maxWidth) return listOf(clean)
            val result = mutableListOf<String>()
            val words = clean.split(Regex("\\s+"))
            var current = ""
            for (word in words) {
                val candidate = if (current.isEmpty()) word else "$current $word"
                if (paint.measureText(candidate) <= maxWidth) {
                    current = candidate
                } else {
                    if (current.isNotEmpty()) {
                        result.add(current)
                        current = ""
                    }
                    if (paint.measureText(word) <= maxWidth) {
                        current = word
                    } else {
                        // Break unusually long single tokens cleanly so nothing clips off edge
                        var chunk = ""
                        for (ch in word) {
                            if (paint.measureText(chunk + ch) <= maxWidth) {
                                chunk += ch
                            } else {
                                if (chunk.isNotEmpty()) result.add(chunk)
                                chunk = ch.toString()
                            }
                        }
                        current = chunk
                    }
                }
            }
            if (current.isNotEmpty()) result.add(current)
            return result
        }

        val companyLines = wrapText(
            slip.companyName.uppercase(Locale.US).ifBlank { "WEIGHBRIDGE SLIP" },
            titlePaint,
            usableW
        )
        val addrLines = slip.companyAddress
            .trim()
            .lines()
            .map { it.trim().uppercase(Locale.US) }
            .filter { it.isNotBlank() }
            .flatMap { wrapText(it, addrPaint, usableW) }

        val colGap = 24f
        val col2X = padX + usableW * 0.51f
        val metaLblWidth = bodyPaint.measureText("Party name : ")
        val leftValMaxW = (col2X - colGap) - (padX + metaLblWidth)
        val rightValMaxW = (widthPx - padX) - (col2X + metaLblWidth)

        val rstLines = wrapText(slip.rstNo.ifBlank { "---" }, bodyPaint, leftValMaxW)
        val vehLines = wrapText(slip.vehicleNo.uppercase(Locale.US).ifBlank { "---" }, bodyPaint, rightValMaxW)
        val row1Lines = maxOf(rstLines.size, vehLines.size)

        val partyLines = wrapText(slip.partyName.uppercase(Locale.US).ifBlank { "---" }, bodyPaint, leftValMaxW)
        val matLines = wrapText(slip.material.uppercase(Locale.US).ifBlank { "---" }, bodyPaint, rightValMaxW)
        val row2Lines = maxOf(partyLines.size, matLines.size)

        val phoneLines = if (slip.companyPhones.isNotBlank()) {
            wrapText("Ph : ${slip.companyPhones.trim()}", footerPaint, usableW)
        } else {
            emptyList()
        }

        val lineGap = 32f
        val dashSpaceAbove = 14f
        val dashSpaceBelow = 30f
        val dashBlock = dashSpaceAbove + dashSpaceBelow

        // Compute exact tight height including any wrapped lines
        var totalHeight = padTop + 30f
        totalHeight += companyLines.size * 40f
        totalHeight += addrLines.size * 30f
        totalHeight += dashBlock // dash 1
        totalHeight += (row1Lines + row2Lines) * lineGap
        totalHeight += dashBlock // dash 2
        totalHeight += lineGap * 3f // Gross, Tare, Net
        totalHeight += dashBlock // dash 3
        totalHeight += lineGap      // Charges
        totalHeight += dashBlock // dash 4
        if (phoneLines.isNotEmpty()) {
            totalHeight += phoneLines.size * 32f
        }
        totalHeight += padBottom - 16f

        val bitmap = Bitmap.createBitmap(widthPx, totalHeight.toInt().coerceAtLeast(240), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val centerX = widthPx / 2f
        val rightX = widthPx - padX
        var y = padTop + 30f

        fun drawDash(prevStep: Float) {
            val dashY = y - prevStep + dashSpaceAbove
            canvas.drawLine(padX, dashY, rightX, dashY, dashPaint)
            y = dashY + dashSpaceBelow
        }

        // 1. Company Header
        companyLines.forEach { line ->
            canvas.drawText(line, centerX, y, titlePaint)
            y += 40f
        }
        addrLines.forEach { line ->
            canvas.drawText(line, centerX, y, addrPaint)
            y += 30f
        }

        drawDash(if (addrLines.isNotEmpty()) 30f else 40f)

        // 2. Two-Column Metadata (Wrapped safely inside each column)
        for (i in 0 until row1Lines) {
            if (i == 0) {
                canvas.drawText("RST No.    :", padX, y, bodyPaint)
                canvas.drawText("Vehicle No.:", col2X, y, bodyPaint)
            }
            rstLines.getOrNull(i)?.let { canvas.drawText(it, padX + metaLblWidth, y, bodyPaint) }
            vehLines.getOrNull(i)?.let { canvas.drawText(it, col2X + metaLblWidth, y, bodyPaint) }
            y += lineGap
        }
        for (i in 0 until row2Lines) {
            if (i == 0) {
                canvas.drawText("Party name :", padX, y, bodyPaint)
                canvas.drawText("MATERIAL   :", col2X, y, bodyPaint)
            }
            partyLines.getOrNull(i)?.let { canvas.drawText(it, padX + metaLblWidth, y, bodyPaint) }
            matLines.getOrNull(i)?.let { canvas.drawText(it, col2X + metaLblWidth, y, bodyPaint) }
            y += lineGap
        }

        drawDash(lineGap)

        // 3. Weights (Gross, Tare, Net — compact Balaji-style vertical & horizontal spacing)
        val (grossDate, grossTime) = SlipDateTimeUtils.splitDateAndTime(slip.grossDateTime)
        val (tareDate, tareTime) = SlipDateTimeUtils.splitDateAndTime(slip.tareDateTime)
        val wtRightX = padX + 290f
        val dateX = padX + 335f
        val timeX = padX + 675f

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

        drawDash(lineGap)

        // 4. Charges
        val chargesPlain = SlipDateTimeUtils.formatChargesPlain(slip.chargesRs)
        canvas.drawText("Charges    : Rs      $chargesPlain", padX, y, bodyPaint)
        y += lineGap

        drawDash(lineGap)

        // 5. Phone Footer
        phoneLines.forEach { line ->
            canvas.drawText(line, centerX, y, footerPaint)
            y += 32f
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
