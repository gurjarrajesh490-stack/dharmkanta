package com.example

import com.example.data.local.PaperPreset
import com.example.data.local.PrintCalibrationConfig
import com.example.data.local.PrintOrientation
import com.example.data.local.SlipStatus
import com.example.data.local.WeighbridgeSlipEntity
import com.example.printing.SlipHtmlBuilder
import com.example.viewmodel.SlipFormState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun defaultPrintCalibrationUnlocksPortraitAndLandscapeWithBoldFont() {
    val config = PrintCalibrationConfig()
    assertEquals(PrintOrientation.AUTO, config.orientation)
    assertEquals(14, config.fontSizePt)
    assertEquals("@page { margin: 0.25in; }", config.cssPageRule())
    assertEquals(10000, config.widthMils)
    assertEquals(6000, config.heightMils)
    assertEquals(12000, config.fullSheetHeightMils)
  }

  @Test
  fun explicitPortraitAndLandscapeOrientationRulesWork() {
    val portrait = PrintCalibrationConfig(orientation = PrintOrientation.PORTRAIT)
    assertEquals("@page { size: portrait; margin: 0.25in; }", portrait.cssPageRule())

    val landscape = PrintCalibrationConfig(orientation = PrintOrientation.LANDSCAPE)
    assertEquals("@page { size: landscape; margin: 0.25in; }", landscape.cssPageRule())
  }

  @Test
  fun fanfold11x7PresetUpdatesDimensions() {
    val config = PrintCalibrationConfig(preset = PaperPreset.FANFOLD_11X7)
    assertEquals(11000, config.widthMils)
    assertEquals(7000, config.heightMils)
    assertEquals(14000, config.fullSheetHeightMils)
  }

  @Test
  fun printHtmlIsBorderlessAndDoesNotForceLandscapeSize() {
    val slip = WeighbridgeSlipEntity(
      companyId = 1L,
      companyName = "Balaji Trading Company",
      companyAddress = "Industrial Area, NH-48",
      companyPhones = "+91 98290-11223",
      rstNo = "BTC-1001",
      partyName = "Shree Ram Agro",
      vehicleNo = "RJ-14-GA-4521",
      material = "Wheat",
      grossWeightKg = 24500L,
      tareWeightKg = 9200L,
      netWeightKg = 15300L,
      grossDateTime = "12-12-2026 10:15 AM",
      tareDateTime = "12-12-2026 11:05 AM",
      chargesRs = 100.0,
      status = SlipStatus.COMPLETED,
      slipDateIso = "2026-12-12"
    )
    val html = SlipHtmlBuilder.buildHalfPageHtml(slip, PrintCalibrationConfig())
    assertTrue(html.contains("border: none;"))
    assertFalse(html.contains("size: 10in 6in"))
    assertTrue(html.contains("font-size: 14pt;"))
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
