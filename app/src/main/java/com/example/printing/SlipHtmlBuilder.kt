package com.example.printing

import com.example.data.local.PrintCalibrationConfig
import com.example.data.local.SlipStatus
import com.example.data.local.WeighbridgeSlipEntity
import com.example.util.SlipDateTimeUtils
import java.util.Locale

object SlipHtmlBuilder {

    fun buildHalfPageHtml(
        slip: WeighbridgeSlipEntity,
        config: PrintCalibrationConfig
    ): String {
        val pageRule = config.cssPageRule()
        val usableHeightIn = (config.activeHeightInches - (config.marginInches * 2.0)).coerceAtLeast(3.5)
        val usableHeightStr = String.format(Locale.US, "%.2fin", usableHeightIn)
        val basePt = config.fontSizePt.coerceIn(11, 20)
        val titlePt = basePt + 6
        val weightPt = basePt + 3
        val netPt = basePt + 5
        val smallPt = (basePt - 2).coerceAtLeast(10)

        val grossStr = SlipDateTimeUtils.formatWeightKg(slip.grossWeightKg)
        val tareStr = SlipDateTimeUtils.formatWeightKg(slip.tareWeightKg)
        val netStr = SlipDateTimeUtils.formatWeightKg(slip.netWeightKg)
        val netMt = if (slip.netWeightKg != null) SlipDateTimeUtils.formatTonnes(slip.netWeightKg) else ""
        val chargesStr = SlipDateTimeUtils.formatCharges(slip.chargesRs)
        val grossDt = slip.grossDateTime.ifBlank { "---" }
        val tareDt = slip.tareDateTime.ifBlank { "---" }
        val statusBadge = if (slip.status == SlipStatus.PENDING) " [PENDING 1ST WEIGHT]" else ""

        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8" />
              <title>Weight Slip ${escapeHtml(slip.rstNo)}</title>
              <style>
                $pageRule
                * {
                  box-sizing: border-box;
                  margin: 0;
                  padding: 0;
                }
                html, body {
                  width: 100%;
                  background: #FFFFFF;
                  color: #000000;
                  font-family: Arial, Helvetica, 'Segoe UI', sans-serif;
                  font-size: ${basePt}pt;
                  font-weight: 600;
                  line-height: 1.4;
                  -webkit-print-color-adjust: exact;
                  print-color-adjust: exact;
                }
                .slip-sheet {
                  width: 100%;
                  max-height: $usableHeightStr;
                  overflow: hidden;
                  border: none;
                  padding: 0.08in 0.14in;
                  page-break-inside: avoid;
                  break-inside: avoid;
                  page-break-after: avoid;
                }
                .header {
                  text-align: center;
                  padding-bottom: 8px;
                }
                .company-name {
                  font-size: ${titlePt}pt;
                  font-weight: 800;
                  letter-spacing: 0.6px;
                  text-transform: uppercase;
                  color: #000000;
                }
                .company-address {
                  font-size: ${smallPt}pt;
                  font-weight: 600;
                  margin-top: 3px;
                  color: #000000;
                }
                .slip-title-row {
                  display: flex;
                  justify-content: space-between;
                  align-items: center;
                  margin-top: 8px;
                  padding: 6px 0;
                  font-weight: 800;
                  font-size: ${basePt}pt;
                }
                .meta-grid {
                  width: 100%;
                  border-collapse: collapse;
                  margin-top: 6px;
                }
                .meta-grid td {
                  padding: 4px 4px;
                  vertical-align: top;
                  font-size: ${basePt}pt;
                }
                .lbl {
                  font-weight: 700;
                  width: 19%;
                  white-space: nowrap;
                }
                .val {
                  width: 31%;
                  font-weight: 700;
                }
                .weights-table {
                  width: 100%;
                  border-collapse: collapse;
                  margin-top: 10px;
                }
                .weights-table th, .weights-table td {
                  padding: 6px 6px;
                  text-align: left;
                }
                .weights-table th {
                  font-size: ${smallPt}pt;
                  font-weight: 800;
                  text-transform: uppercase;
                  padding-bottom: 6px;
                }
                .wt-num {
                  text-align: right;
                  font-family: 'Courier New', Consolas, monospace;
                  font-size: ${weightPt}pt;
                  font-weight: 800;
                  white-space: nowrap;
                }
                .dt-col {
                  padding-left: 16px;
                  font-size: ${smallPt}pt;
                  font-weight: 700;
                }
                .net-row td {
                  padding-top: 10px;
                  padding-bottom: 8px;
                  font-size: ${netPt}pt;
                  font-weight: 800;
                }
                .net-row .wt-num {
                  font-size: ${netPt}pt;
                }
                .footer {
                  padding-top: 14px;
                }
                .signatures {
                  display: flex;
                  justify-content: space-between;
                  margin-top: 16px;
                  margin-bottom: 8px;
                  font-size: ${smallPt}pt;
                  font-weight: 700;
                }
                .sig-item {
                  min-width: 2in;
                  text-align: center;
                }
                .contact-bar {
                  text-align: center;
                  font-size: ${smallPt}pt;
                  font-weight: 700;
                  padding-top: 6px;
                }
              </style>
            </head>
            <body>
              <div class="slip-sheet">
                <div class="header">
                  <div class="company-name">${escapeHtml(slip.companyName)}</div>
                  <div class="company-address">${escapeHtml(slip.companyAddress)}</div>
                  <div class="slip-title-row">
                    <span>WEIGHBRIDGE SLIP (KANTA PARCHI)$statusBadge</span>
                    <span>RST NO: ${escapeHtml(slip.rstNo)}</span>
                  </div>
                </div>

                <table class="meta-grid">
                  <tr>
                    <td class="lbl">VEHICLE NO :</td>
                    <td class="val">${escapeHtml(slip.vehicleNo.ifBlank { "---" })}</td>
                    <td class="lbl">PARTY NAME :</td>
                    <td class="val">${escapeHtml(slip.partyName.ifBlank { "---" })}</td>
                  </tr>
                  <tr>
                    <td class="lbl">MATERIAL :</td>
                    <td class="val">${escapeHtml(slip.material.ifBlank { "---" })}</td>
                    <td class="lbl">CHARGES :</td>
                    <td class="val">${escapeHtml(chargesStr)}</td>
                  </tr>
                </table>

                <table class="weights-table">
                  <thead>
                    <tr>
                      <th style="width: 25%;">PARTICULARS</th>
                      <th style="width: 31%; text-align: right;">WEIGHT (KG)</th>
                      <th style="width: 44%; padding-left: 16px;">DATE &amp; TIME</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr>
                      <td>GROSS WEIGHT</td>
                      <td class="wt-num">${escapeHtml(grossStr)}</td>
                      <td class="dt-col">${escapeHtml(grossDt)}</td>
                    </tr>
                    <tr>
                      <td>TARE WEIGHT</td>
                      <td class="wt-num">${escapeHtml(tareStr)}</td>
                      <td class="dt-col">${escapeHtml(tareDt)}</td>
                    </tr>
                    <tr class="net-row">
                      <td>NET WEIGHT</td>
                      <td class="wt-num">${escapeHtml(netStr)}</td>
                      <td class="dt-col">${escapeHtml(netMt)}</td>
                    </tr>
                  </tbody>
                </table>

                <div class="footer">
                  <div class="signatures">
                    <div class="sig-item">Driver / Party Signature</div>
                    <div class="sig-item">Weighbridge Operator</div>
                  </div>
                  <div class="contact-bar">
                    Ph: ${escapeHtml(slip.companyPhones.ifBlank { "N/A" })} &nbsp;|&nbsp; Please verify weight before leaving
                  </div>
                </div>
              </div>
            </body>
            </html>
        """.trimIndent()
    }

    fun buildPlainTextReceipt(
        slip: WeighbridgeSlipEntity,
        config: PrintCalibrationConfig
    ): String {
        val sb = StringBuilder()
        sb.appendLine(slip.companyName.uppercase(Locale.US))
        if (slip.companyAddress.isNotBlank()) sb.appendLine(slip.companyAddress)
        sb.appendLine()
        sb.appendLine("WEIGHBRIDGE SLIP (KANTA PARCHI)")
        sb.appendLine("RST No.     : ${slip.rstNo}")
        sb.appendLine("Status      : ${if (slip.isPending) "PENDING (1st Weight)" else "COMPLETED"}")
        sb.appendLine("Vehicle No. : ${slip.vehicleNo.ifBlank { "---" }}")
        sb.appendLine("Party Name  : ${slip.partyName.ifBlank { "---" }}")
        sb.appendLine("Material    : ${slip.material.ifBlank { "---" }}")
        sb.appendLine()
        sb.appendLine("Gross Wt.   : ${SlipDateTimeUtils.formatWeightKg(slip.grossWeightKg)}  (${slip.grossDateTime.ifBlank { "---" }})")
        sb.appendLine("Tare Wt.    : ${SlipDateTimeUtils.formatWeightKg(slip.tareWeightKg)}  (${slip.tareDateTime.ifBlank { "---" }})")
        sb.appendLine("NET WEIGHT  : ${SlipDateTimeUtils.formatWeightKg(slip.netWeightKg)}")
        if (slip.netWeightKg != null) {
            sb.appendLine("In Tonnes   : ${SlipDateTimeUtils.formatTonnes(slip.netWeightKg)}")
        }
        sb.appendLine("Charges     : ${SlipDateTimeUtils.formatCharges(slip.chargesRs)}")
        sb.appendLine()
        if (slip.companyPhones.isNotBlank()) {
            sb.appendLine("Contact: ${slip.companyPhones}")
        }
        sb.appendLine("Format : ${config.formattedDimensionsBadge()}")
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
