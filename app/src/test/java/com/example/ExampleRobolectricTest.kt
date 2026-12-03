package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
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
    assertEquals("TerraPlots", appName)
  }

  @Test
  fun `sq yard conversion and emi calculations are accurate`() {
    val oneAcreInSqYards = com.example.util.LandUnit.ACRES.sqYardsPerUnit
    assertEquals(4840.0, oneAcreInSqYards, 0.001)
    assertEquals("₹1.34 Cr", com.example.util.Formatters.formatCompactPrice(13_440_000.0))
    val emi = com.example.util.Formatters.calculateMonthlyEmi(1_000_000.0, 8.9, 15)
    assert(emi in 9500.0..10500.0)
  }
}
