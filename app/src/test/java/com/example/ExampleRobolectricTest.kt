package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PrintCalibrationConfig
import com.example.data.local.PrintOrientation
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Kanta Parchi", appName)
  }

  @Test
  fun `default print calibration unlocks portrait and landscape`() {
    val config = PrintCalibrationConfig()
    assertEquals(PrintOrientation.AUTO, config.orientation)
    assertEquals("@page { margin: 0.25in; }", config.cssPageRule())
    assertEquals(10000, config.widthMils)
    assertEquals(6000, config.heightMils)
  }
}
