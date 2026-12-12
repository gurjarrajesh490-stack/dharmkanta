package com.example

import com.example.data.local.PaperPreset
import com.example.data.local.PrintCalibrationConfig
import com.example.viewmodel.SlipFormState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun defaultPrintCalibrationUses10x6HalfPageRule() {
    val config = PrintCalibrationConfig()
    assertEquals("@page { size: 10in 6in; margin: 0.25in; }", config.cssPageRule())
    assertEquals(10000, config.widthMils)
    assertEquals(6000, config.heightMils)
  }

  @Test
  fun fanfold11x7PresetUpdatesDimensions() {
    val config = PrintCalibrationConfig(preset = PaperPreset.FANFOLD_11X7)
    assertEquals("@page { size: 11in 7in; margin: 0.25in; }", config.cssPageRule())
    assertEquals(11000, config.widthMils)
    assertEquals(7000, config.heightMils)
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
