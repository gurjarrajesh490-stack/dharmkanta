package com.example.printing

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.local.PrintCalibrationConfig
import com.example.data.local.PrintOrientation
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

                    // Use full continuous sheet in Portrait (e.g. 10" x 12") by default so
                    // Portrait prints upright in the top 6" half and NEVER forces Landscape!
                    val attrBuilder = PrintAttributes.Builder()
                        .setResolution(PrintAttributes.Resolution("kanta_300dpi", "300 DPI", 300, 300))
                        .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                        .setColorMode(PrintAttributes.COLOR_MODE_MONOCHROME)

                    when (config.orientation) {
                        PrintOrientation.AUTO -> {
                            // Standard Portrait default that lets user switch Portrait/Landscape freely in Print Dialog
                            attrBuilder.setMediaSize(PrintAttributes.MediaSize.ISO_A4.asPortrait())
                        }
                        PrintOrientation.PORTRAIT -> {
                            val wMils = config.widthMils.coerceAtLeast(4000)
                            val fullHMils = config.fullSheetHeightMils.coerceAtLeast(wMils)
                            val portraitSheet = PrintAttributes.MediaSize(
                                "KANTA_FANFOLD_PORTRAIT_${wMils}x${fullHMils}",
                                "${config.activeWidthInches.toInt()}x${config.fullSheetHeightInches.toInt()} Portrait",
                                minOf(wMils, fullHMils),
                                maxOf(wMils, fullHMils)
                            ).asPortrait()
                            attrBuilder.setMediaSize(portraitSheet)
                        }
                        PrintOrientation.LANDSCAPE -> {
                            val wMils = config.widthMils.coerceAtLeast(4000)
                            val hMils = config.heightMils.coerceAtLeast(3000)
                            val landscapeSheet = PrintAttributes.MediaSize(
                                "KANTA_FANFOLD_LANDSCAPE_${wMils}x${hMils}",
                                config.formattedDimensionsBadge(),
                                minOf(wMils, hMils),
                                maxOf(wMils, hMils)
                            ).asLandscape()
                            attrBuilder.setMediaSize(landscapeSheet)
                        }
                        PrintOrientation.COMPACT_STOP -> {
                            val compactSheet = PrintAttributes.MediaSize(
                                "KANTA_COMPACT_STOP_8000x3800",
                                "Next-Line Stop (8\" x 3.8\")",
                                3800,
                                8000
                            ).asLandscape()
                            attrBuilder.setMediaSize(compactSheet)
                        }
                    }

                    val printAdapter = webView.createPrintDocumentAdapter(jobName)
                    printManager.print(jobName, printAdapter, attrBuilder.build())
                    activePrintWebView = null
                }
            }

            webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
        } catch (e: Exception) {
            activePrintWebView = null
            onError(e.message ?: "Unable to launch print dialog.")
        }
    }

    fun shareSlipImage(
        context: Context,
        slip: WeighbridgeSlipEntity,
        config: PrintCalibrationConfig = PrintCalibrationConfig(),
        onError: (String) -> Unit = {}
    ) {
        try {
            val pngFile = SlipImageRenderer.renderSlipToPngFile(context, slip, config.inkShade)
            val uri = androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pngFile
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                clipData = android.content.ClipData.newRawUri("Kanta Parchi", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(sendIntent, "Share Kanta Parchi"))
        } catch (e: Exception) {
            onError(e.message ?: "Unable to share Kanta Parchi.")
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
            putExtra(Intent.EXTRA_SUBJECT, "Kanta Parchi ${slip.rstNo}")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share Kanta Parchi"))
    }
}
