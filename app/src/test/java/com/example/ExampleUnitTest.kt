package com.example

import com.example.data.local.PaperPreset
import com.example.data.local.PrintCalibrationConfig
import com.example.data.local.PrintOrientation
import com.example.data.local.SlipStatus
import com.example.data.local.WeighbridgeSlipEntity
import com.example.printing.SlipHtmlBuilder
import com.example.util.SlipDateTimeUtils
import com.example.viewmodel.SlipFormState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun defaultPrintCalibrationUsesCrispRegularFontAndZeroBottomMargin() {
    val config = PrintCalibrationConfig()
    assertEquals(PrintOrientation.AUTO, config.orientation)
    assertEquals(13, config.fontSizePt)
    assertEquals("@page { margin: 0.15in 0.25in 0in 0.25in; }", config.cssPageRule())
    assertEquals(10000, config.widthMils)
    assertEquals(6000, config.heightMils)
    assertEquals(12000, config.fullSheetHeightMils)
  }

  @Test
  fun orientationAndCompactNextLineStopRulesWork() {
    val portrait = PrintCalibrationConfig(orientation = PrintOrientation.PORTRAIT)
    assertEquals("@page { size: portrait; margin: 0.15in 0.25in 0in 0.25in; }", portrait.cssPageRule())

    val landscape = PrintCalibrationConfig(orientation = PrintOrientation.LANDSCAPE)
    assertEquals("@page { size: landscape; margin: 0.15in 0.25in 0in 0.25in; }", landscape.cssPageRule())

    val compactStop = PrintCalibrationConfig(orientation = PrintOrientation.COMPACT_STOP)
    assertEquals("@page { size: 8in 3.8in; margin: 0.1in 0.2in 0in 0.2in; }", compactStop.cssPageRule())
  }

  @Test
  fun fanfold11x7PresetUpdatesDimensions() {
    val config = PrintCalibrationConfig(preset = PaperPreset.FANFOLD_11X7)
    assertEquals(11000, config.widthMils)
    assertEquals(7000, config.heightMils)
    assertEquals(14000, config.fullSheetHeightMils)
  }

  @Test
  fun printHtmlMatchesClassicDotMatrixFormatWithRegularMonospace() {
    val slip = WeighbridgeSlipEntity(
      companyId = 1L,
      companyName = "BALAJI TRADING COMPANY",
      companyAddress = "CHANDOLI,DUDAWAS,KOTPUTLI\nDIST-JAIPUR, RAJASTHAN",
      companyPhones = "7791078814,9636864594",
      rstNo = "1334",
      partyName = "SHREE BALAJI",
      vehicleNo = "RJ32GE9192",
      material = "20MM",
      grossWeightKg = 74000L,
      tareWeightKg = 17000L,
      netWeightKg = 57000L,
      grossDateTime = "12-12-2026 06:09 AM",
      tareDateTime = "19-12-2026 04:17 PM",
      chargesRs = 0.0,
      status = SlipStatus.COMPLETED,
      slipDateIso = "2026-12-12"
    )
    val html = SlipHtmlBuilder.buildHalfPageHtml(slip, PrintCalibrationConfig())
    assertTrue(html.contains("'Liberation Mono', 'DejaVu Sans Mono', 'Consolas'"))
    assertTrue(html.contains("font-weight: 500;"))
    assertTrue(html.contains("line-height: 1.44;"))
    assertTrue(html.contains("padding: 2px 2px;"))
    assertTrue(html.contains("width: 23%;"))
    assertTrue(html.contains("color: #000000;"))
    assertTrue(html.contains("table-layout: fixed;"))
    assertTrue(html.contains("font-size: 13pt;"))
    assertTrue(html.contains("class=\"dash-line\""))
    assertTrue(html.contains("74000 Kg"))
    assertTrue(html.contains("Date: 12/12/2026"))
    assertTrue(html.contains("Time: 06:09"))
    assertTrue(html.contains("Time: 16:17"))
    assertFalse(html.contains(" AM"))
    assertFalse(html.contains(" PM"))
    assertTrue(html.contains("Ph : 7791078814,9636864594"))
    assertFalse(html.contains("font-weight: 800"))
    assertFalse(html.contains("Weighbridge Operator"))

    val (d1, t1) = SlipDateTimeUtils.splitDateAndTime("12-12-2026 06:09 AM")
    assertEquals("12/12/2026", d1)
    assertEquals("06:09", t1)
    val (d2, t2) = SlipDateTimeUtils.splitDateAndTime("19-12-2026 04:17 PM")
    assertEquals("19/12/2026", d2)
    assertEquals("16:17", t2)
    assertEquals("00:05", SlipDateTimeUtils.splitDateAndTime("19-12-2026 12:05 AM").second)
    assertEquals("12:30", SlipDateTimeUtils.splitDateAndTime("19-12-2026 12:30 PM").second)
    assertEquals("15:51", SlipDateTimeUtils.splitDateAndTime("19-12-2026 15:51").second)
    assertEquals("19-12-2026 16:17", SlipDateTimeUtils.formatDateAndTime(2026, 11, 19, 16, 17))
  }

  @Test
  fun slipFormAutoCalculatesNetWeightAndPendingState() {
    val pending = SlipFormState(grossWeightText = "24500", tareWeightText = "")
    assertTrue(pending.canSaveAsPending)
    assertFalse(pending.canSaveAsCompleted)
    assertEquals(null, pending.netWeightKg)

    val completed = pending.copy(tareWeightText = "9200")
    assertTrue(completed.canSaveAsCompleted)
    assertEquals(15300L, completed.netWeightKg)
  }
}
