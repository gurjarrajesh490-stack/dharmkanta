package com.example.util

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.Locale

data class ParsedSlipData(
    val rstNo: String? = null,
    val vehicleNo: String? = null,
    val partyName: String? = null,
    val material: String? = null,
    val grossWeightKg: Long? = null,
    val tareWeightKg: Long? = null,
    val grossDateTime: String? = null,
    val tareDateTime: String? = null,
    val chargesRs: String? = null
) {
    val detectedFieldCount: Int
        get() = listOfNotNull(
            rstNo,
            vehicleNo,
            partyName,
            material,
            grossWeightKg,
            tareWeightKg,
            chargesRs
        ).size
}

/**
 * Offline on-device OCR + parser for Indian Weighbridge Weight Slips (Kanta Parchi).
 * Uses zero-permission Photo Picker URIs + ML Kit Text Recognition (no Firebase, no login, no network).
 */
object SlipPhotoParser {

    fun scanSlipPhotoUri(
        context: Context,
        uri: Uri,
        onResult: (ParsedSlipData) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val image = InputImage.fromFilePath(context, uri)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    val parsed = parseRawSlipText(visionText.text)
                    recognizer.close()
                    onResult(parsed)
                }
                .addOnFailureListener { ex ->
                    recognizer.close()
                    onError(ex.message ?: "Unable to read text from photo.")
                }
        } catch (e: Exception) {
            onError(e.message ?: "Unable to open selected photo.")
        }
    }

    fun parseRawSlipText(rawText: String): ParsedSlipData {
        val cleaned = rawText
            .replace("\r\n", "\n")
            .replace("\r", "\n")
        val lines = cleaned.lines().map { it.trim() }.filter { it.isNotBlank() }

        // 1. RST / Slip No.
        val rstNo = Regex(
            """(?i)(?:RST|SLIP|SR)\s*\.?\s*(?:NO\.?)?\s*[:=\-]?\s*([A-Z0-9\-/]{1,18})"""
        ).find(cleaned)?.groupValues?.getOrNull(1)?.trim()

        // 2. Vehicle No. (labeled first, then Indian plate pattern fallback)
        val labeledVehicle = Regex(
            """(?i)VEHICLE\s*(?:NO\.?)?\s*[:=\-]?\s*([A-Z]{2}[\s\-]?\d{1,2}[\s\-]?[A-Z]{1,3}[\s\-]?\d{3,4})"""
        ).find(cleaned)?.groupValues?.getOrNull(1)
        val fallbackVehicle = Regex(
            """\b([A-Z]{2}\s*-?\s*\d{1,2}\s*-?\s*[A-Z]{1,3}\s*-?\s*\d{3,4})\b"""
        ).find(cleaned.uppercase(Locale.US))?.groupValues?.getOrNull(1)
        val vehicleNo = (labeledVehicle ?: fallbackVehicle)
            ?.uppercase(Locale.US)
            ?.replace(Regex("\\s+"), "")

        // 3. Party Name (stop before MATERIAL or VEHICLE on same line)
        val partyName = Regex(
            """(?im)PARTY\s*(?:NAME)?\s*[:=\-]\s*([^\n]+)"""
        ).find(cleaned)?.groupValues?.getOrNull(1)
            ?.split(Regex("(?i)\\b(?:MATERIAL|VEHICLE|RST)\\b"))
            ?.firstOrNull()
            ?.trim()
            ?.takeIf { it.isNotBlank() && it != "---" }

        // 4. Material
        val material = Regex(
            """(?im)MATERIAL\s*[:=\-]\s*([^\n]+)"""
        ).find(cleaned)?.groupValues?.getOrNull(1)
            ?.split(Regex("(?i)\\b(?:CHARGES|GROSS|TARE|VEHICLE|PARTY)\\b"))
            ?.firstOrNull()
            ?.trim()
            ?.takeIf { it.isNotBlank() && it != "---" }

        // 5. Gross Weight + Gross Date/Time
        val grossLine = lines.firstOrNull { Regex("""(?i)\bGROSS\b""").containsMatchIn(it) }
        val grossWeightKg = extractWeightFromLine(grossLine, "GROSS", cleaned)
        val grossDateTime = extractDateTimeFromLine(grossLine)

        // 6. Tare Weight + Tare Date/Time
        val tareLine = lines.firstOrNull { Regex("""(?i)\bTARE\b""").containsMatchIn(it) }
        val tareWeightKg = extractWeightFromLine(tareLine, "TARE", cleaned)
        val tareDateTime = extractDateTimeFromLine(tareLine)

        // 7. Charges
        val chargesRs = Regex(
            """(?i)CHARGES?\s*[:=\-]?\s*(?:RS\.?|₹)?\s*(\d+(?:\.\d{1,2})?)"""
        ).find(cleaned)?.groupValues?.getOrNull(1)?.trim()

        return ParsedSlipData(
            rstNo = rstNo,
            vehicleNo = vehicleNo,
            partyName = partyName,
            material = material,
            grossWeightKg = grossWeightKg,
            tareWeightKg = tareWeightKg,
            grossDateTime = grossDateTime,
            tareDateTime = tareDateTime,
            chargesRs = chargesRs
        )
    }

    private fun extractWeightFromLine(line: String?, label: String, fullText: String): Long? {
        val pattern = Regex("""(?i)\b$label\s*(?:WT\.?|WEIGHT)?\s*[:=\-]?\s*(\d[\d,]{1,7})\s*(?:KG)?""")
        val raw = (line?.let { pattern.find(it) } ?: pattern.find(fullText))
            ?.groupValues?.getOrNull(1)
            ?.replace(",", "")
        return raw?.toLongOrNull()
    }

    private fun extractDateTimeFromLine(line: String?): String? {
        if (line.isNullOrBlank()) return null
        val date = Regex("""(\d{1,2}[/\-]\d{1,2}[/\-]\d{2,4})""").find(line)?.groupValues?.getOrNull(1)
        val time = Regex("""(?i)(?:TIME\s*[:=\-]?\s*)?(\d{1,2}[:.]\d{2}(?:\s*[AP]M)?)""")
            .find(line.substringAfter(date ?: "", line))
            ?.groupValues?.getOrNull(1)
            ?.replace('.', ':')
        return when {
            date != null && time != null -> "${date.replace('-', '/')} $time"
            date != null -> date.replace('-', '/')
            else -> null
        }
    }
}
