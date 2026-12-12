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
        val usableHeightIn = (config.activeHeightInches - (config.marginInches * 2.0)).coerceAtLeast(2.5)
        val usableWidthIn = (config.activeWidthInches - (config.marginInches * 2.0)).coerceAtLeast(3.5)
        val usableHeightStr = String.format(Locale.US, "%.2fin", usableHeightIn)
        val usableWidthStr = String.format(Locale.US, "%.2fin", usableWidthIn)
        val fontSizePt = config.fontSizePt

        val grossStr = SlipDateTimeUtils.formatWeightKg(slip.grossWeightKg)
        val tareStr = SlipDateTimeUtils.formatWeightKg(slip.tareWeightKg)
        val netStr = SlipDateTimeUtils.formatWeightKg(slip.netWeightKg)
        val netMt = if (slip.netWeightKg != null) " (${SlipDateTimeUtils.formatTonnes(slip.netWeightKg)})" else ""
        val chargesStr = SlipDateTimeUtils.formatCharges(slip.chargesRs)
        val grossDt = slip.grossDateTime.ifBlank { "---" }
        val tareDt = slip.tareDateTime.ifBlank { "---" }
        val statusBadge = if (slip.status == SlipStatus.PENDING) " [1ST WEIGHT - PENDING]" else ""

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
                  width: $usableWidthStr;
                  max-width: $usableWidthStr;
                  height: $usableHeightStr;
                  max-height: $usableHeightStr;
                  overflow: hidden;
                  background: #FFFFFF;
                  color: #000000;
                  font-family: 'Courier New', Courier, monospace;
                  font-size: ${fontSizePt}pt;
                  line-height: 1.32;
                  -webkit-print-color-adjust: exact;
                  print-color-adjust: exact;
                }
                .slip-frame {
                  width: 100%;
                  height: 100%;
                  max-height: $usableHeightStr;
                  display: flex;
                  flex-direction: column;
                  justify-content: space-between;
                  border: 1px dashed #222222;
                  padding: 0.14in 0.22in;
                  page-break-inside: avoid;
                  break-inside: avoid;
                  page-break-after: avoid;
                }
                .header {
                  text-align: center;
                  padding-bottom: 6px;
                  border-bottom: 1.5px dashed #111111;
                }
                .company-name {
                  font-size: ${fontSizePt + 5}pt;
                  font-weight: 700;
                  letter-spacing: 1px;
                  text-transform: uppercase;
                }
                .company-address {
                  font-size: ${fontSizePt - 1}pt;
                  margin-top: 2px;
                }
                .slip-title-row {
                  display: flex;
                  justify-content: space-between;
                  align-items: center;
                  margin-top: 4px;
                  font-weight: 700;
                  font-size: ${fontSizePt}pt;
                }
                .meta-grid {
                  width: 100%;
                  border-collapse: collapse;
                  margin-top: 8px;
                }
                .meta-grid td {
                  padding: 3px 4px;
                  vertical-align: top;
                }
                .lbl {
                  font-weight: 700;
                  width: 17%;
                  white-space: nowrap;
                }
                .val {
                  width: 33%;
                }
                .weights-table {
                  width: 100%;
                  border-collapse: collapse;
                  margin-top: 8px;
                  border-top: 1.5px dashed #111111;
                  border-bottom: 1.5px dashed #111111;
                }
                .weights-table th, .weights-table td {
                  padding: 5px 6px;
                  text-align: left;
                }
                .weights-table th {
                  border-bottom: 1px dashed #444444;
                  font-size: ${fontSizePt - 1}pt;
                  text-transform: uppercase;
                }
                .num {
                  text-align: right;
                  font-weight: 700;
                  white-space: nowrap;
                }
                .net-row td {
                  border-top: 1px dashed #222222;
                  font-size: ${fontSizePt + 2}pt;
                  font-weight: 700;
                  padding-top: 7px;
                  padding-bottom: 7px;
                }
                .charges-row {
                  display: flex;
                  justify-content: space-between;
                  align-items: center;
                  margin-top: 6px;
                  font-weight: 700;
                }
                .footer {
                  border-top: 1.5px dashed #111111;
                  padding-top: 6px;
                  margin-top: 6px;
                }
                .signatures {
                  display: flex;
                  justify-content: space-between;
                  margin-top: 14px;
                  margin-bottom: 6px;
                  font-size: ${fontSizePt - 1}pt;
                }
                .sig-line {
                  border-top: 1px solid #111111;
                  padding-top: 2px;
                  min-width: 1.8in;
                  text-align: center;
                }
                .contact-bar {
                  text-align: center;
                  font-size: ${fontSizePt - 1}pt;
                  border-top: 1px dashed #555555;
                  padding-top: 4px;
                }
              </style>
            </head>
            <body>
              <div class="slip-frame">
                <div>
                  <div class="header">
                    <div class="company-name">${escapeHtml(slip.companyName)}</div>
                    <div class="company-address">${escapeHtml(slip.companyAddress)}</div>
                    <div class="slip-title-row">
                      <span>COMPUTERIZED WEIGHBRIDGE SLIP (KANTA PARCHI)$statusBadge</span>
                      <span>RST NO: ${escapeHtml(slip.rstNo)}</span>
                    </div>
                  </div>

                  <table class="meta-grid">
                    <tr>
                      <td class="lbl">VEHICLE NO :</td>
                      <td class="val"><strong>${escapeHtml(slip.vehicleNo.ifBlank { "---" })}</strong></td>
                      <td class="lbl">PARTY NAME :</td>
                      <td class="val">${escapeHtml(slip.partyName.ifBlank { "---" })}</td>
                    </tr>
                    <tr>
                      <td class="lbl">MATERIAL   :</td>
                      <td class="val">${escapeHtml(slip.material.ifBlank { "---" })}</td>
                      <td class="lbl">CHARGES    :</td>
                      <td class="val"><strong>${escapeHtml(chargesStr)}</strong></td>
                    </tr>
                  </table>

                  <table class="weights-table">
                    <thead>
                      <tr>
                        <th style="width: 24%;">PARTICULARS</th>
                        <th style="width: 30%; text-align: right;">WEIGHT (KG)</th>
                        <th style="width: 46%; padding-left: 18px;">DATE &amp; TIME</th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr>
                        <td>GROSS WEIGHT</td>
                        <td class="num">${escapeHtml(grossStr)}</td>
                        <td style="padding-left: 18px;">${escapeHtml(grossDt)}</td>
                      </tr>
                      <tr>
                        <td>TARE WEIGHT</td>
                        <td class="num">${escapeHtml(tareStr)}</td>
                        <td style="padding-left: 18px;">${escapeHtml(tareDt)}</td>
                      </tr>
                      <tr class="net-row">
                        <td>NET WEIGHT</td>
                        <td class="num">${escapeHtml(netStr)}</td>
                        <td style="padding-left: 18px; font-size: ${fontSizePt}pt;">${escapeHtml(netMt.trim())}</td>
                      </tr>
                    </tbody>
                  </table>
                </div>

                <div class="footer">
                  <div class="signatures">
                    <div class="sig-line">Driver / Party Signature</div>
                    <div class="sig-line">Weighbridge Operator</div>
                  </div>
                  <div class="contact-bar">
                    Ph: ${escapeHtml(slip.companyPhones.ifBlank { "N/A" })} &nbsp;|&nbsp; Paper: ${escapeHtml(config.formattedDimensionsBadge())} &nbsp;|&nbsp; Please verify weight before leaving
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
        val divider = "------------------------------------------------"
        val sb = StringBuilder()
        sb.appendLine(slip.companyName.uppercase(Locale.US))
        if (slip.companyAddress.isNotBlank()) sb.appendLine(slip.companyAddress)
        sb.appendLine(divider)
        sb.appendLine("WEIGHBRIDGE SLIP (KANTA PARCHI)")
        sb.appendLine("RST No.     : ${slip.rstNo}")
        sb.appendLine("Status      : ${if (slip.isPending) "PENDING (1st Weight)" else "COMPLETED"}")
        sb.appendLine("Vehicle No. : ${slip.vehicleNo.ifBlank { "---" }}")
        sb.appendLine("Party Name  : ${slip.partyName.ifBlank { "---" }}")
        sb.appendLine("Material    : ${slip.material.ifBlank { "---" }}")
        sb.appendLine(divider)
        sb.appendLine("Gross Wt.   : ${SlipDateTimeUtils.formatWeightKg(slip.grossWeightKg)}  (${slip.grossDateTime.ifBlank { "---" }})")
        sb.appendLine("Tare Wt.    : ${SlipDateTimeUtils.formatWeightKg(slip.tareWeightKg)}  (${slip.tareDateTime.ifBlank { "---" }})")
        sb.appendLine("NET WEIGHT  : ${SlipDateTimeUtils.formatWeightKg(slip.netWeightKg)}")
        if (slip.netWeightKg != null) {
            sb.appendLine("In Tonnes   : ${SlipDateTimeUtils.formatTonnes(slip.netWeightKg)}")
        }
        sb.appendLine("Charges     : ${SlipDateTimeUtils.formatCharges(slip.chargesRs)}")
        sb.appendLine(divider)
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
