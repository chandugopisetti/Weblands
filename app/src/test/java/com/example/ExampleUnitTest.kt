package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun sqYardConversionAndEmiAreAccurate() {
    assertEquals(4840.0, com.example.util.LandUnit.ACRES.sqYardsPerUnit, 0.001)
    assertEquals(121.0, com.example.util.LandUnit.GUNTAS.sqYardsPerUnit, 0.001)
    assertEquals("₹1.34 Cr", com.example.util.Formatters.formatCompactPrice(13_440_000.0))
    assertEquals("₹42.5 L", com.example.util.Formatters.formatCompactPrice(4_250_000.0))
    val emi = com.example.util.Formatters.calculateMonthlyEmi(1_000_000.0, 8.9, 15)
    assertTrue(emi in 9500.0..10500.0)
  }
}
