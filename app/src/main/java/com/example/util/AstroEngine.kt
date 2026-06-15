package com.example.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import kotlin.math.floor
import kotlin.math.sin

data class NakshatraInfo(
    val id: Int, // 1-based
    val nameEn: String,
    val nameTa: String,
    val symbol: String,
    val planet: String
)

data class MonthInfo(
    val id: Int, // 0-based
    val nameEn: String,
    val nameTa: String,
    val signEn: String
)

data class RasiInfo(
    val id: Int, // 1-based
    val nameEn: String,
    val nameTa: String,
    val symbolEn: String,
    val symbolTa: String
)

object AstroEngine {

    val RASIS = listOf(
        RasiInfo(1, "Mesham", "மேஷம்", "Ram", "ஆடு"),
        RasiInfo(2, "Rishabham", "ரிஷபம்", "Bull", "காளை"),
        RasiInfo(3, "Mithunam", "மிதுனம்", "Twins", "இரட்டையர்"),
        RasiInfo(4, "Katakam", "கடகம்", "Crab", "நண்டு"),
        RasiInfo(5, "Simham", "சிம்மம்", "Lion", "சிங்கம்"),
        RasiInfo(6, "Kanni", "கன்னி", "Virgin", "கன்னி"),
        RasiInfo(7, "Thulam", "துலாம்", "Balance", "தராசு"),
        RasiInfo(8, "Vrishchikam", "விருச்சிகம்", "Scorpion", "தேள்"),
        RasiInfo(9, "Dhanusu", "தனுசு", "Archer", "வில்"),
        RasiInfo(10, "Makaram", "மகரம்", "Sea-Goat", "மகரம்"),
        RasiInfo(11, "Kumbham", "கும்பம்", "Pot", "குடம்"),
        RasiInfo(12, "Meenam", "மீனம்", "Fish", "மீன்")
    )

    val NAKSHATRAS = listOf(
        NakshatraInfo(1, "Ashwini", "அஸ்வினி", "Horse's head", "Ketu"),
        NakshatraInfo(2, "Bharani", "பரணி", "Yoni (womb)", "Venus"),
        NakshatraInfo(3, "Krittika", "கார்த்திகை", "Razor / Flame", "Sun"),
        NakshatraInfo(4, "Rohini", "ரோகிணி", "Cart / Chariot", "Moon"),
        NakshatraInfo(5, "Mrigashira", "மிருகசீரிடம்", "Deer's head", "Mars"),
        NakshatraInfo(6, "Ardra", "திருவாதிரை", "Teardrop / Diamond", "Rahu"),
        NakshatraInfo(7, "Punarvasu", "புனர்பூசம்", "Bow & quiver", "Jupiter"),
        NakshatraInfo(8, "Pushya", "பூசம்", "Flower / Circle", "Saturn"),
        NakshatraInfo(9, "Ashlesha", "ஆயில்யம்", "Serpent", "Mercury"),
        NakshatraInfo(10, "Magha", "மகம்", "Royal throne", "Ketu"),
        NakshatraInfo(11, "Purva Phalguni", "பூரம்", "Hammock / Fireplace", "Venus"),
        NakshatraInfo(12, "Uttara Phalguni", "உத்திரம்", "Bed / Cot", "Sun"),
        NakshatraInfo(13, "Hasta", "அஸ்தம்", "Open hand / Fist", "Moon"),
        NakshatraInfo(14, "Chitra", "சித்திரை", "Pearl / Bright jewel", "Mars"),
        NakshatraInfo(15, "Swati", "சுவாதி", "Coral / Sword", "Rahu"),
        NakshatraInfo(16, "Vishakha", "விசாகம்", "Triumphal arch", "Jupiter"),
        NakshatraInfo(17, "Anuradha", "அனுஷம்", "Lotus flower", "Saturn"),
        NakshatraInfo(18, "Jyeshtha", "கேட்டை", "Circular amulet", "Mercury"),
        NakshatraInfo(19, "Mula", "மூலம்", "Bunch of roots", "Ketu"),
        NakshatraInfo(20, "Purva Ashadha", "பூராடம்", "Elephant tusk / Fan", "Venus"),
        NakshatraInfo(21, "Uttara Ashadha", "உத்திராடம்", "Elephant tusk / Planks", "Sun"),
        NakshatraInfo(22, "Shravana", "திருவோணம்", "Ear / Three footprints", "Moon"),
        NakshatraInfo(23, "Dhanishtha", "அவிட்டம்", "Drum / Flute", "Mars"),
        NakshatraInfo(24, "Shatabhisha", "சதயம்", "Empty circle / 1000 stars", "Rahu"),
        NakshatraInfo(25, "Purva Bhadrapada", "பூரட்டாதி", "Funeral cot / Swords", "Jupiter"),
        NakshatraInfo(26, "Uttara Bhadrapada", "உத்திரட்டாதி", "Twins / Back legs of cot", "Saturn"),
        NakshatraInfo(27, "Revati", "ரேவதி", "Drum / Pair of fish", "Mercury")
    )

    val TAMIL_MONTHS = listOf(
        MonthInfo(0, "Chittirai", "சித்திரை", "Aries"),
        MonthInfo(1, "Vaigasi", "வைகாசி", "Taurus"),
        MonthInfo(2, "Aani", "ஆனி", "Gemini"),
        MonthInfo(3, "Aadi", "ஆடி", "Cancer"),
        MonthInfo(4, "Aavani", "ஆவணி", "Leo"),
        MonthInfo(5, "Purattasi", "புரட்டாசி", "Virgo"),
        MonthInfo(6, "Aippasi", "ஐப்பசி", "Libra"),
        MonthInfo(7, "Karthigai", "கார்த்திகை", "Scorpio"),
        MonthInfo(8, "Margazhi", "மார்கழி", "Sagittarius"),
        MonthInfo(9, "Thai", "தை", "Capricorn"),
        MonthInfo(10, "Maasi", "மாசி", "Aquarius"),
        MonthInfo(11, "Panguni", "பங்குனி", "Pisces")
    )

    // Calculate Julian Day
    fun calculateJulianDay(year: Int, month: Int, day: Int, hour: Int = 12, minute: Int = 0): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        val jd = floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
        val fractionalDay = (hour + minute / 60.0) / 24.0
        return jd + fractionalDay
    }

    private fun degreesToRadians(deg: Double): Double = deg * Math.PI / 180.0

    // Get Lahiri Ayanamsa for J2000 Julian Day
    fun calculateAyanamsa(jd: Double): Double {
        val t = (jd - 2451545.0) / 365.25
        return 23.85 + 0.01396967 * t
    }

    // Safe positive modulo to prevent negative degrees/angles in Kotlin/Java (%)
    private fun positiveMod(value: Double, mod: Double): Double {
        val result = value % mod
        return if (result < 0.0) result + mod else result
    }

    // Get Moon's Sidereal Longitude and corresponding Nakshatra (0-26)
    fun calculateMoonSiderealLongitude(jd: Double): Double {
        val d = jd - 2451545.0

        // Moon Mean Longitude
        val l = positiveMod(218.316 + 13.176396 * d, 360.0)
        // Moon Mean Anomaly
        val m = positiveMod(134.963 + 13.064993 * d, 360.0)
        // Argument of Latitude
        val f = positiveMod(93.272 + 13.229350 * d, 360.0)
        // Mean Elongation
        val elong = positiveMod(297.850 + 12.190749 * d, 360.0)

        // Sun Mean Anomaly for perturbation
        val mSun = positiveMod(357.529 + 0.985600 * d, 360.0)

        // Primary perturbations in degrees
        val perturbation = 6.289 * sin(degreesToRadians(m)) +
                1.274 * sin(degreesToRadians(2.0 * elong - m)) +
                0.658 * sin(degreesToRadians(2.0 * elong)) +
                0.214 * sin(degreesToRadians(2.0 * m)) -
                0.186 * sin(degreesToRadians(mSun)) -
                0.114 * sin(degreesToRadians(2.0 * f))

        val tropicalLongitude = positiveMod(l + perturbation, 360.0)
        val ayanamsa = calculateAyanamsa(jd)

        return positiveMod(tropicalLongitude - ayanamsa, 360.0)
    }

    // Get Sun's Sidereal Longitude and Tamil Month (0-11)
    fun calculateSunSiderealLongitude(jd: Double): Double {
        val d = jd - 2451545.0

        // Mean longitude of the Sun
        val lSun = positiveMod(280.466 + 0.985647 * d, 360.0)
        // Mean anomaly of the Sun
        val mSun = positiveMod(357.529 + 0.985600 * d, 360.0)

        // Perturbations
        val path = 1.915 * sin(degreesToRadians(mSun)) + 0.020 * sin(degreesToRadians(2.0 * mSun))
        val tropicalLongitude = positiveMod(lSun + path, 360.0)
        val ayanamsa = calculateAyanamsa(jd)

        return positiveMod(tropicalLongitude - ayanamsa, 360.0)
    }

    // Determine Nakshatra Index (0-26) from Julian Day
    fun getNakshatraIndex(jd: Double): Int {
        val siderealLong = calculateMoonSiderealLongitude(jd)
        var idx = floor(siderealLong / (360.0 / 27.0)).toInt()
        if (idx < 0) idx = 0
        if (idx > 26) idx = 26
        return idx
    }

    // Determine Tamil Month Index (0-11) from Julian Day
    fun getTamilMonthIndex(jd: Double): Int {
        val siderealLong = calculateSunSiderealLongitude(jd)
        var idx = floor(siderealLong / 30.0).toInt()
        if (idx < 0) idx = 0
        if (idx > 11) idx = 11
        return idx
    }

    // Determine Rasi Index (0-11) from Julian Day
    fun getRasiIndex(jd: Double): Int {
        val siderealLong = calculateMoonSiderealLongitude(jd)
        var idx = floor(siderealLong / 30.0).toInt()
        if (idx < 0) idx = 0
        if (idx > 11) idx = 11
        return idx
    }

    // Get Rasi Info dynamically for any date of birth and optional time of birth
    fun getRasiForBirth(dateStr: String, timeStr: String?): RasiInfo {
        try {
            val date = LocalDate.parse(dateStr)
            var hour = 12
            var minute = 0
            if (!timeStr.isNullOrBlank()) {
                try {
                    val cleanTime = timeStr.trim().uppercase()
                    val isPm = cleanTime.contains("PM")
                    val isAm = cleanTime.contains("AM")
                    val digitsOnly = cleanTime.replace("AM", "").replace("PM", "").trim()
                    val parts = digitsOnly.split(":")
                    var parsedHour = parts.getOrNull(0)?.toIntOrNull() ?: 12
                    val parsedMinute = parts.getOrNull(1)?.toIntOrNull() ?: 0

                    if (isPm && parsedHour < 12) {
                        parsedHour += 12
                    } else if (isAm && parsedHour == 12) {
                        parsedHour = 0
                    }

                    hour = parsedHour.coerceIn(0, 23)
                    minute = parsedMinute.coerceIn(0, 59)
                } catch (e: Exception) {
                    hour = 12
                    minute = 0
                }
            }

            val localDateTime = LocalDateTime.of(date.year, date.monthValue, date.dayOfMonth, hour, minute)
            val istOffset = ZoneOffset.ofHoursMinutes(5, 30)
            val utcDateTime = localDateTime.atOffset(istOffset).withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime()

            val jd = calculateJulianDay(
                utcDateTime.year,
                utcDateTime.monthValue,
                utcDateTime.dayOfMonth,
                utcDateTime.hour,
                utcDateTime.minute
            )
            val rasiIdx = getRasiIndex(jd)
            return RASIS[rasiIdx]
        } catch (e: Exception) {
            return RASIS[0]
        }
    }

    // Convert Gregorian Date to Birth Star and Birth Month, taking optional birth time (HH:MM in local Indian IST timezone)
    fun calculateBirthDetails(date: LocalDate, timeStr: String? = null): Pair<NakshatraInfo, MonthInfo> {
        var hour = 12
        var minute = 0
        if (!timeStr.isNullOrBlank()) {
            try {
                val cleanTime = timeStr.trim().uppercase()
                val isPm = cleanTime.contains("PM")
                val isAm = cleanTime.contains("AM")
                val digitsOnly = cleanTime.replace("AM", "").replace("PM", "").trim()
                val parts = digitsOnly.split(":")
                var parsedHour = parts.getOrNull(0)?.toIntOrNull() ?: 12
                val parsedMinute = parts.getOrNull(1)?.toIntOrNull() ?: 0

                if (isPm && parsedHour < 12) {
                    parsedHour += 12
                } else if (isAm && parsedHour == 12) {
                    parsedHour = 0
                }

                hour = parsedHour.coerceIn(0, 23)
                minute = parsedMinute.coerceIn(0, 59)
            } catch (e: Exception) {
                hour = 12
                minute = 0
            }
        }

        // Convert local IST (+5:30) time to UTC
        val localDateTime = LocalDateTime.of(date.year, date.monthValue, date.dayOfMonth, hour, minute)
        val istOffset = ZoneOffset.ofHoursMinutes(5, 30)
        val utcDateTime = localDateTime.atOffset(istOffset).withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime()

        val jd = calculateJulianDay(
            utcDateTime.year,
            utcDateTime.monthValue,
            utcDateTime.dayOfMonth,
            utcDateTime.hour,
            utcDateTime.minute
        )
        val nakshatraIdx = getNakshatraIndex(jd)
        val monthIdx = getTamilMonthIndex(jd)
        return Pair(NAKSHATRAS[nakshatraIdx], TAMIL_MONTHS[monthIdx])
    }

    // Find the Gregorian date when the Moon is in the birth nakshatra during the same Tamil Birth Month in a target year.
    fun findNakshatraBirthdayForYear(birthNakshatraId: Int, birthTamilMonthId: Int, targetYear: Int): LocalDate {
        var bestDate = LocalDate.of(targetYear, 1, 1)
        var minDiff = Double.MAX_VALUE

        // Scan every day of the target year at local noon (12:00 IST is 06:30 UTC)
        var currentDate = LocalDate.of(targetYear, 1, 1)
        val endYearDate = LocalDate.of(targetYear + 1, 1, 1)

        val targetNakIndex = birthNakshatraId - 1

        while (currentDate.isBefore(endYearDate)) {
            val jd = calculateJulianDay(currentDate.year, currentDate.monthValue, currentDate.dayOfMonth, 6, 30)
            val currentMonthIdx = getTamilMonthIndex(jd)

            if (currentMonthIdx == birthTamilMonthId) {
                // We are in the correct Tamil Month of the target year! Let's find when the moon is closest to the birth Nakshatra
                val moonSidLong = calculateMoonSiderealLongitude(jd)
                val birthNakStartDeg = targetNakIndex * (360.0 / 27.0)
                val birthNakCenterDeg = birthNakStartDeg + (180.0 / 27.0)

                // Calculate circular difference
                var diff = Math.abs(moonSidLong - birthNakCenterDeg)
                if (diff > 180.0) diff = 360.0 - diff

                if (diff < minDiff) {
                    minDiff = diff
                    bestDate = currentDate
                }
            }
            currentDate = currentDate.plusDays(1)
        }

        return bestDate
    }

    data class LunisolarCycleResult(
        val targetDate: LocalDate,
        val upcomingDate: LocalDate,
        val daysDiff: Long,
        val jsonString: String
    )

    private fun getDayOfWeekName(date: LocalDate): String {
        return when (date.dayOfWeek.value) {
            1 -> "Monday"
            2 -> "Tuesday"
            3 -> "Wednesday"
            4 -> "Thursday"
            5 -> "Friday"
            6 -> "Saturday"
            7 -> "Sunday"
            else -> "Day"
        }
    }

    fun calculateLunisolarCycle(monthId: Int, nakshatraId: Int, targetYear: Int): LunisolarCycleResult {
        val targetDate = findNakshatraBirthdayForYear(nakshatraId, monthId, targetYear)
        val upcomingDate = findNakshatraBirthdayForYear(nakshatraId, monthId, targetYear + 1)
        val daysDiff = upcomingDate.toEpochDay() - targetDate.toEpochDay()

        val month = TAMIL_MONTHS.getOrNull(monthId) ?: TAMIL_MONTHS[0]
        val nakshatra = NAKSHATRAS.getOrNull(nakshatraId - 1) ?: NAKSHATRAS[0]

        val targetDayOfWeek = getDayOfWeekName(targetDate)
        val upcomingDayOfWeek = getDayOfWeekName(upcomingDate)

        val shiftDays = daysDiff - 365
        val shiftDir = if (shiftDays < 0) "backward" else "forward"
        val absShift = Math.abs(shiftDays)

        val astroNote = "In the lunisolar calendar, a Janma Nakshatra birthday represents the Moon transiting through ${nakshatra.nameEn} (${nakshatra.nameTa}) during the solar month of ${month.nameEn} (${month.nameTa}). Because a lunar year (~354 days) is ~11 days shorter than the solar Gregorian year (~365.25 days), this combination shifts $shiftDir by $absShift days in this specific cycle (spanning a total of $daysDiff days between occurrences). When the drift becomes too large, the system adds a leap month (adhika masa) to realign with the seasons."

        val json = """{
  "input_requested": {
    "month": "${month.nameEn} (${month.nameTa})",
    "nakshatra": "${nakshatra.nameEn} (${nakshatra.nameTa})"
  },
  "current_target_year_birthday": {
    "date": "$targetDate",
    "day_of_week": "$targetDayOfWeek",
    "tamil_month_details": "${month.nameTa} (${month.nameEn}) corresponding to solar ${month.signEn} sign"
  },
  "upcoming_cycle_birthday": {
    "date": "$upcomingDate",
    "day_of_week": "$upcomingDayOfWeek",
    "days_difference": "$daysDiff"
  },
  "astrological_note": "$astroNote"
}"""

        return LunisolarCycleResult(targetDate, upcomingDate, daysDiff, json)
    }
}
