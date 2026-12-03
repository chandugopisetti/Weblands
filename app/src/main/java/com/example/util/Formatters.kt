package com.example.util

import androidx.annotation.DrawableRes
import com.example.R
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.pow
import kotlin.math.roundToLong

object Formatters {
    private val inLocale = Locale("en", "IN")

    fun formatCompactPrice(amount: Double): String {
        return when {
            amount >= 10_000_000.0 -> {
                val cr = amount / 10_000_000.0
                "₹${String.format(Locale.US, "%.2f", cr)} Cr"
            }
            amount >= 100_000.0 -> {
                val lakhs = amount / 100_000.0
                "₹${String.format(Locale.US, "%.1f", lakhs)} L"
            }
            else -> formatExactRupees(amount)
        }
    }

    fun formatExactRupees(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(inLocale)
        return "₹${formatter.format(amount.roundToLong())}"
    }

    fun formatPerSqYard(rate: Double): String {
        val formatter = NumberFormat.getNumberInstance(inLocale)
        return "₹${formatter.format(rate.roundToLong())}/sq.yd"
    }

    fun formatNumber(value: Double, decimals: Int = 2): String {
        return String.format(Locale.US, "%.${decimals}f", value)
    }

    fun formatTimestamp(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    fun calculateMonthlyEmi(principal: Double, annualRatePct: Double, tenureYears: Int): Double {
        if (principal <= 0.0 || tenureYears <= 0) return 0.0
        val monthlyRate = annualRatePct / 12.0 / 100.0
        val months = tenureYears * 12
        if (monthlyRate <= 0.0) return principal / months
        val factor = (1 + monthlyRate).pow(months)
        return principal * monthlyRate * factor / (factor - 1)
    }
}

enum class LandUnit(val label: String, val sqYardsPerUnit: Double) {
    SQ_YARDS("Sq. Yards", 1.0),
    SQ_FEET("Sq. Feet", 1.0 / 9.0),
    SQ_METERS("Sq. Meters", 1.19599),
    GUNTAS("Guntas", 121.0),
    CENTS("Cents", 48.4),
    ACRES("Acres", 4840.0),
}

@DrawableRes
fun plotDrawableRes(imageKey: String): Int {
    return when (imageKey.lowercase()) {
        "commercial" -> R.drawable.img_plot_commercial_1796327943296
        "hillview" -> R.drawable.img_plot_hillview_1796327943650
        "farmhouse" -> R.drawable.img_plot_farmhouse_1796327944070
        else -> R.drawable.img_plot_estate_1796327943000
    }
}
