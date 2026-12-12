package com.example.printing

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.local.PrintCalibrationConfig
import com.example.data.local.WeighbridgeSlipEntity

class SlipPrintHelper {
    // Hold reference while WebView renders HTML before handoff to Android PrintManager
    private var activePrintWebView: WebView? = null

    fun printSlip(
        context: Context,
        slip: WeighbridgeSlipEntity,
        config: PrintCalibrationConfig,
        onError: (String) -> Unit = {}
    ) {
        try {
            val webView = WebView(context)
            activePrintWebView = webView

            val jobName = "Kanta_Slip_${slip.rstNo.replace(Regex("[^A-Za-z0-9_-]"), "_")}"
            val html = SlipHtmlBuilder.buildHalfPageHtml(slip, config)

            webView.webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean = false

                override fun onPageFinished(view: WebView?, url: String?) {
                    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    if (printManager == null) {
                        onError("Print service is unavailable on this device.")
                        activePrintWebView = null
                        return
                    }

                    val rawWidthMils = config.widthMils.coerceAtLeast(3000)
                    val rawHeightMils = config.heightMils.coerceAtLeast(2500)
                    val baseSize = PrintAttributes.MediaSize(
                        "KANTA_FANFOLD_${rawWidthMils}x${rawHeightMils}",
                        config.formattedDimensionsBadge(),
                        minOf(rawWidthMils, rawHeightMils),
                        maxOf(rawWidthMils, rawHeightMils)
                    )
                    val orientedMediaSize = if (rawWidthMils >= rawHeightMils) {
                        baseSize.asLandscape()
                    } else {
                        baseSize.asPortrait()
                    }

                    val attributes = PrintAttributes.Builder()
                        .setMediaSize(orientedMediaSize)
                        .setResolution(PrintAttributes.Resolution("kanta_300dpi", "300 DPI", 300, 300))
                        .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                        .setColorMode(PrintAttributes.COLOR_MODE_MONOCHROME)
                        .build()

                    val printAdapter = webView.createPrintDocumentAdapter(jobName)
                    printManager.print(jobName, printAdapter, attributes)
                    activePrintWebView = null
                }
            }

            webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
        } catch (e: Exception) {
            activePrintWebView = null
            onError(e.message ?: "Unable to launch print dialog.")
        }
    }

    fun shareSlipText(
        context: Context,
        slip: WeighbridgeSlipEntity,
        config: PrintCalibrationConfig
    ) {
        val text = SlipHtmlBuilder.buildPlainTextReceipt(slip, config)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Weight Slip ${slip.rstNo} - ${slip.vehicleNo}")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share Weight Slip"))
    }
}
