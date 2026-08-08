package com.example.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter

object BikramSambatConverter {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun toNepaliBs(adDateString: String): String {
        return try {
            val date = LocalDate.parse(adDateString, dateFormatter)
            val yearAD = date.year
            val monthAD = date.monthValue
            val dayAD = date.dayOfMonth

            // Approximate conversion formula for AD to BS (+56 yrs, +8 mos offset)
            var bsYear = yearAD + 56
            var bsMonth = monthAD + 8
            var bsDay = dayAD + 3

            if (bsMonth > 12) {
                bsMonth -= 12
                bsYear += 1
            }

            if (bsDay > 30) {
                bsDay -= 30
                bsMonth += 1
                if (bsMonth > 12) {
                    bsMonth -= 12
                    bsYear += 1
                }
            }

            String.format("%04d-%02d-%02d BS", bsYear, bsMonth, bsDay)
        } catch (e: Exception) {
            "2083-04-20 BS"
        }
    }
}
