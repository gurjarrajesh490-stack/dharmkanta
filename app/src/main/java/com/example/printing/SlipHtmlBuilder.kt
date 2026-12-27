package com.example.printing

import com.example.data.local.PrintCalibrationConfig
import com.example.data.local.WeighbridgeSlipEntity
import com.example.util.SlipDateTimeUtils
import java.util.Locale

object SlipHtmlBuilder {

    /**
     * Generates the exact classic Indian Weighbridge Dot-Matrix Kanta Parchi layout:
     * - Crisp uniform-stroke monospace ('Liberation Mono' / 'DejaVu Sans Mono' / 'Consolas') at weight 500
     *   so dot-matrix pins never drop thin hairline strokes or cut letters in half
     * - No outer box border; only classic horizontal ---- dashed divider lines
     * - Exact 2-column RST/Vehicle + Party/Material, Gross/Tare/Net with Date & Time, Charges, and centered Ph footer
     * - Compact auto height with zero bottom padding/margin so printer stops right after the last line
     */
    fun buildHalfPageHtml(
        slip: WeighbridgeSlipEntity,
        config: PrintCalibrationConfig
    ): String {
        val pageRule = config.cssPageRule()
        val basePt = config.fontSizePt.coerceIn(10, 16)
        val titlePt = basePt + 2
        val addrPt = (basePt - 1).coerceAtLeast(10)

        val grossWt = SlipDateTimeUtils.formatWeightDotMatrix(slip.grossWeightKg)
        val tareWt = SlipDateTimeUtils.formatWeightDotMatrix(slip.tareWeightKg)
        val netWt = SlipDateTimeUtils.formatWeightDotMatrix(slip.netWeightKg)

        val (grossDate, grossTime) = SlipDateTimeUtils.splitDateAndTime(slip.grossDateTime)
        val (tareDate, tareTime) = SlipDateTimeUtils.splitDateAndTime(slip.tareDateTime)

        val chargesPlain = SlipDateTimeUtils.formatChargesPlain(slip.chargesRs)

        // Format multi-line address cleanly (supports newlines or splitting long comma-separated address)
        val addressHtml = slip.companyAddress
            .trim()
            .lines()
            .filter { it.isNotBlank() }
            .joinToString("<br/>") { escapeHtml(it.trim().uppercase(Locale.US)) }

        val phoneLine = slip.companyPhones.trim()

        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8" />
              <title>Kanta Parchi ${escapeHtml(slip.rstNo)}</title>
              <style>
                $pageRule
                * {
                  box-sizing: border-box;
                  margin: 0;
                  padding: 0;
                }
                html, body {
                  width: 100%;
                  height: auto !important;
                  min-height: 0 !important;
                  background: #FFFFFF;
                  color: #000000;
                  font-family: 'Liberation Mono', 'DejaVu Sans Mono', 'Consolas', 'Lucida Console', 'Roboto Mono', monospace;
                  font-size: ${basePt}pt;
                  font-weight: 500;
                  line-height: 1.44;
                  text-rendering: optimizeLegibility;
                }
                .slip-sheet {
                  width: 100%;
                  height: auto;
                  border: none;
                  padding: 2px 0 0 0;
                  margin: 0;
                  page-break-inside: avoid;
                  break-inside: avoid;
                  page-break-after: avoid;
                  break-after: avoid;
                }
                .header {
                  text-align: center;
                  margin-bottom: 4px;
                }
                .company-name {
                  font-size: ${titlePt}pt;
                  font-weight: 600;
                  letter-spacing: 1.2px;
                  text-transform: uppercase;
                  color: #000000;
                  overflow-wrap: break-word;
                }
                .company-address {
                  font-size: ${addrPt}pt;
                  font-weight: 500;
                  letter-spacing: 0.3px;
                  margin-top: 2px;
                  color: #000000;
                  overflow-wrap: break-word;
                }
                .dash-line {
                  width: 100%;
                  border: none;
                  border-top: 1px dashed #000000;
                  margin: 5px 0;
                  height: 0;
                }
                table {
                  width: 100%;
                  border-collapse: collapse;
                  table-layout: fixed;
                  border: none;
                }
                td {
                  border: none;
                  padding: 2px 2px;
                  vertical-align: top;
                  font-weight: 500;
                  color: #000000;
                  white-space: nowrap;
                }
                .meta-lbl {
                  width: 18%;
                }
                .meta-colon {
                  width: 2%;
                }
                .meta-val {
                  width: 30%;
                  white-space: normal;
                  overflow-wrap: break-word;
                  word-break: break-word;
                  padding-right: 8px;
                }
                .wt-lbl {
                  width: 11%;
                }
                .wt-colon {
                  width: 2%;
                }
                .wt-val {
                  width: 23%;
                  text-align: right;
                  padding-right: 14px;
                }
                .wt-date {
                  width: 35%;
                }
                .wt-time {
                  width: 29%;
                }
                .charges-row {
                  padding: 2px 2px;
                }
                .phone-footer {
                  text-align: center;
                  padding-top: 2px;
                  padding-bottom: 0;
                  margin-bottom: 0;
                  font-weight: 500;
                  color: #000000;
                  overflow-wrap: break-word;
                }
              </style>
            </head>
            <body>
              <div class="slip-sheet">
                <div class="header">
                  <div class="company-name">${escapeHtml(slip.companyName.uppercase(Locale.US))}</div>
                  ${if (addressHtml.isNotBlank()) "<div class=\"company-address\">$addressHtml</div>" else ""}
                </div>

                <div class="dash-line"></div>

                <table>
                  <tr>
                    <td class="meta-lbl">RST No.</td>
                    <td class="meta-colon">:</td>
                    <td class="meta-val">${escapeHtml(slip.rstNo)}</td>
                    <td class="meta-lbl">Vehicle No.</td>
                    <td class="meta-colon">:</td>
                    <td class="meta-val">${escapeHtml(slip.vehicleNo.uppercase(Locale.US).ifBlank { "---" })}</td>
                  </tr>
                  <tr>
                    <td class="meta-lbl">Party name</td>
                    <td class="meta-colon">:</td>
                    <td class="meta-val">${escapeHtml(slip.partyName.uppercase(Locale.US).ifBlank { "---" })}</td>
                    <td class="meta-lbl">MATERIAL</td>
                    <td class="meta-colon">:</td>
                    <td class="meta-val">${escapeHtml(slip.material.uppercase(Locale.US).ifBlank { "---" })}</td>
                  </tr>
                </table>

                <div class="dash-line"></div>

                <table>
                  <tr>
                    <td class="wt-lbl">Gross</td>
                    <td class="wt-colon">:</td>
                    <td class="wt-val">${escapeHtml(grossWt)}</td>
                    <td class="wt-date">${if (grossDate.isNotBlank()) "Date: ${escapeHtml(grossDate)}" else ""}</td>
                    <td class="wt-time">${if (grossTime.isNotBlank()) "Time: ${escapeHtml(grossTime)}" else ""}</td>
                  </tr>
                  <tr>
                    <td class="wt-lbl">Tare</td>
                    <td class="wt-colon">:</td>
                    <td class="wt-val">${escapeHtml(tareWt)}</td>
                    <td class="wt-date">${if (tareDate.isNotBlank()) "Date: ${escapeHtml(tareDate)}" else ""}</td>
                    <td class="wt-time">${if (tareTime.isNotBlank()) "Time: ${escapeHtml(tareTime)}" else ""}</td>
                  </tr>
                  <tr>
                    <td class="wt-lbl">Net</td>
                    <td class="wt-colon">:</td>
                    <td class="wt-val">${escapeHtml(netWt)}</td>
                    <td class="wt-date"></td>
                    <td class="wt-time"></td>
                  </tr>
                </table>

                <div class="dash-line"></div>

                <table>
                  <tr>
                    <td class="meta-lbl charges-row">Charges</td>
                    <td class="meta-colon charges-row">:</td>
                    <td class="charges-row">Rs &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;${escapeHtml(chargesPlain)}</td>
                  </tr>
                </table>

                <div class="dash-line"></div>

                ${if (phoneLine.isNotBlank()) "<div class=\"phone-footer\">Ph : ${escapeHtml(phoneLine)}</div>" else ""}
              </div>
            </body>
            </html>
        """.trimIndent()
    }

    /**
     * Exact 64-column plain text Kanta Parchi matching classic dot-matrix output.
     * Ends with a single newline (NO form-feed \f) so raw dot-matrix printers stop on the next line.
     */
    fun buildPlainTextReceipt(
        slip: WeighbridgeSlipEntity,
        @Suppress("UNUSED_PARAMETER") config: PrintCalibrationConfig
    ): String {
        val width = 64
        val dashes = "-".repeat(width)
        val (grossDate, grossTime) = SlipDateTimeUtils.splitDateAndTime(slip.grossDateTime)
        val (tareDate, tareTime) = SlipDateTimeUtils.splitDateAndTime(slip.tareDateTime)

        fun center(text: String): String {
            val t = text.trim()
            if (t.length >= width) return t
            val pad = (width - t.length) / 2
            return " ".repeat(pad) + t
        }

        val sb = StringBuilder()
        sb.appendLine(center(slip.companyName.uppercase(Locale.US)))
        slip.companyAddress.trim().lines().filter { it.isNotBlank() }.forEach { line ->
            sb.appendLine(center(line.trim().uppercase(Locale.US)))
        }
        sb.appendLine(dashes)
        sb.appendLine(
            String.format(
                Locale.US,
                "%-11s : %-18s %-11s : %s",
                "RST No.", slip.rstNo,
                "Vehicle No.", slip.vehicleNo.uppercase(Locale.US).ifBlank { "---" }
            )
        )
        sb.appendLine(
            String.format(
                Locale.US,
                "%-11s : %-18s %-11s : %s",
                "Party name", slip.partyName.uppercase(Locale.US).ifBlank { "---" },
                "MATERIAL", slip.material.uppercase(Locale.US).ifBlank { "---" }
            )
        )
        sb.appendLine(dashes)
        val grossWt = SlipDateTimeUtils.formatWeightDotMatrix(slip.grossWeightKg)
        val tareWt = SlipDateTimeUtils.formatWeightDotMatrix(slip.tareWeightKg)
        val netWt = SlipDateTimeUtils.formatWeightDotMatrix(slip.netWeightKg)
        sb.appendLine(
            String.format(
                Locale.US,
                "%-5s : %11s   %-16s   %s",
                "Gross", grossWt,
                if (grossDate.isNotBlank()) "Date: $grossDate" else "",
                if (grossTime.isNotBlank()) "Time: $grossTime" else ""
            ).trimEnd()
        )
        sb.appendLine(
            String.format(
                Locale.US,
                "%-5s : %11s   %-16s   %s",
                "Tare", tareWt,
                if (tareDate.isNotBlank()) "Date: $tareDate" else "",
                if (tareTime.isNotBlank()) "Time: $tareTime" else ""
            ).trimEnd()
        )
        sb.appendLine(String.format(Locale.US, "%-5s : %11s", "Net", netWt))
        sb.appendLine(dashes)
        sb.appendLine(
            String.format(
                Locale.US,
                "%-11s : Rs %10s",
                "Charges",
                SlipDateTimeUtils.formatChargesPlain(slip.chargesRs)
            )
        )
        sb.appendLine(dashes)
        if (slip.companyPhones.isNotBlank()) {
            sb.appendLine(center("Ph : ${slip.companyPhones.trim()}"))
        }
        return sb.toString()
    }

    private fun escapeHtml(input: String): String {
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")
    }
}
