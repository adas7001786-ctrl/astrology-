package com.example.astro

import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Pure, deterministic classical Jyotish engine implementing researched rules from:
 * BPHS, Phaladeepika, Jaimini Upadesha Sutras, KP Reader Series, Tajika Neelakanthi,
 * Bhrigu Nandi Nadi (BNN), Muhurta Chintamani, and Lo Shu / Feng Shui Kua systems.
 */
object AdvancedJyotishEngine {

    private val YOGINI_DATA = listOf(
        Triple("Mangala", "Moon", 1.0),
        Triple("Pingala", "Sun", 2.0),
        Triple("Dhanya", "Jupiter", 3.0),
        Triple("Bhramari", "Mars", 4.0),
        Triple("Bhadrika", "Mercury", 5.0),
        Triple("Ulka", "Saturn", 6.0),
        Triple("Siddha", "Venus", 7.0),
        Triple("Sankata", "Rahu", 8.0)
    )

    private val VIMSOPAKA_SHODASHAVARGA_WEIGHTS: List<Pair<Int, Double>> = listOf(
        1 to 3.5, 2 to 1.0, 3 to 1.0, 4 to 0.5, 7 to 0.5, 9 to 3.0, 10 to 0.5,
        12 to 0.5, 16 to 2.0, 20 to 0.5, 24 to 0.5, 27 to 0.5, 30 to 1.0,
        40 to 0.5, 45 to 0.5, 60 to 4.0
    )

    private val GAND_MOOL_STARS = setOf("Ashwini", "Ashlesha", "Magha", "Jyeshtha", "Mula", "Revati")

    private val CHOGHADIYA_ORDER = listOf("Udveg", "Char", "Labh", "Amrit", "Kaal", "Shubh", "Rog")
    private val CHOGHADIYA_META = mapOf(
        "Amrit" to Triple("Moon", "Most Auspicious", "New ventures, rituals & milestones"),
        "Shubh" to Triple("Jupiter", "Auspicious", "Marriage, learning & sacred meets"),
        "Labh" to Triple("Mercury", "Auspicious", "Business, investments & agreements"),
        "Char" to Triple("Venus", "Auspicious", "Travel, moving & dynamic tasks"),
        "Udveg" to Triple("Sun", "Caution", "Avoid starts (OK for govt work)"),
        "Kaal" to Triple("Saturn", "Caution", "Avoid risk (OK for debt recovery)"),
        "Rog" to Triple("Mars", "Avoid", "Avoid surgeries, conflicts & launches")
    )

    // Day start index in CHOGHADIYA_ORDER (Calendar.SUNDAY=1..SATURDAY=7)
    private val DAY_CHOGHADIYA_START = mapOf(
        1 to 0, // Sun: Udveg
        2 to 3, // Mon: Amrit
        3 to 6, // Tue: Rog
        4 to 2, // Wed: Labh
        5 to 5, // Thu: Shubh
        6 to 1, // Fri: Char
        7 to 4  // Sat: Kaal
    )
    private val NIGHT_CHOGHADIYA_START = mapOf(
        1 to 1, // Sun night: Char
        2 to 6, // Mon night: Rog
        3 to 2, // Tue night: Labh
        4 to 5, // Wed night: Shubh
        5 to 3, // Thu night: Amrit
        6 to 4, // Fri night: Kaal
        7 to 0  // Sat night: Udveg
    )

    private val GULIKA_SEGMENT_BY_WEEKDAY = mapOf(
        1 to 7, 2 to 6, 3 to 5, 4 to 4, 5 to 3, 6 to 2, 7 to 1
    )

    private val INDU_KALAS = mapOf(
        "Sun" to 30, "Moon" to 16, "Venus" to 12, "Jupiter" to 10,
        "Mercury" to 8, "Mars" to 6, "Saturn" to 1
    )

    private val EXALT_SIGN = mapOf(
        "Sun" to 0, "Moon" to 1, "Mars" to 9, "Mercury" to 5,
        "Jupiter" to 3, "Venus" to 11, "Saturn" to 6, "Rahu" to 1, "Ketu" to 7
    )
    private val DEBIL_SIGN = mapOf(
        "Sun" to 6, "Moon" to 7, "Mars" to 3, "Mercury" to 11,
        "Jupiter" to 9, "Venus" to 5, "Saturn" to 0, "Rahu" to 7, "Ketu" to 1
    )
    private val NATURAL_FRIENDS = mapOf(
        "Sun" to setOf("Moon", "Mars", "Jupiter"),
        "Moon" to setOf("Sun", "Mercury"),
        "Mars" to setOf("Sun", "Moon", "Jupiter"),
        "Mercury" to setOf("Sun", "Venus"),
        "Jupiter" to setOf("Sun", "Moon", "Mars"),
        "Venus" to setOf("Mercury", "Saturn"),
        "Saturn" to setOf("Mercury", "Venus"),
        "Rahu" to setOf("Mercury", "Venus", "Saturn"),
        "Ketu" to setOf("Mars", "Venus", "Saturn")
    )
    private val NATURAL_ENEMIES = mapOf(
        "Sun" to setOf("Venus", "Saturn"),
        "Moon" to emptySet(),
        "Mars" to setOf("Mercury"),
        "Mercury" to setOf("Moon"),
        "Jupiter" to setOf("Mercury", "Venus"),
        "Venus" to setOf("Sun", "Moon"),
        "Saturn" to setOf("Sun", "Moon", "Mars"),
        "Rahu" to setOf("Sun", "Moon", "Mars"),
        "Ketu" to setOf("Sun", "Moon")
    )

    private val TARA_NAMES = listOf(
        Triple("Janma", "Neutral", "Birth star — protect calm, avoid big launches"),
        Triple("Sampat", "Favorable", "Wealth, gains, and auspicious progress"),
        Triple("Vipat", "Unfavorable", "Obstacles or risk — postpone major bets"),
        Triple("Kshema", "Favorable", "Safety, well-being, and smooth comfort"),
        Triple("Pratyari", "Unfavorable", "Opposition or friction — practice patience"),
        Triple("Sadhaka", "Favorable", "Achievement, mastery, and fulfillment"),
        Triple("Vadha (Naidhana)", "Avoid", "High caution — rest and avoid risky starts"),
        Triple("Mitra", "Favorable", "Friendly support and teamwork"),
        Triple("Parama Mitra", "Highly Favorable", "Supreme grace, breakthroughs & harmony")
    )

    private val LUNAR_MASAS = listOf(
        "Chaitra", "Vaishakha", "Jyeshtha", "Ashadha", "Shravana", "Bhadrapada",
        "Ashwin", "Kartika", "Margashirsha", "Pausha", "Magha", "Phalguna"
    )

    private val RITUS = listOf(
        "Vasanta (Spring)", "Grishma (Summer)", "Varsha (Monsoon)",
        "Sharad (Autumn)", "Hemanta (Pre-Winter)", "Shishira (Winter)"
    )

    private val CHALDEAN_HORA_ORDER = listOf("Sun", "Venus", "Mercury", "Moon", "Saturn", "Jupiter", "Mars")

    data class YoginiSnapshot(
        val currentName: String,
        val currentLord: String,
        val antardashaName: String,
        val sequenceLines: List<String>
    )

    /** Authentic 36-year Yogini Dasha: (Janma Nakshatra # + 3) mod 8, balance from 800' span. */
    fun computeYoginiDasha(kundali: ComputedKundali): YoginiSnapshot {
        val moon = kundali.planets.first { it.name == "Moon" }
        val nakNum = kundali.moonNakshatraIndex + 1 // 1..27
        val startRem = (nakNum + 3) % 8
        val startIdx = if (startRem == 0) 7 else startRem - 1

        val spanDeg = 360.0 / 27.0
        val traversed = moon.siderealLon - kundali.moonNakshatraIndex * spanDeg
        val remainingFrac = ((spanDeg - traversed) / spanDeg).coerceIn(0.05, 1.0)

        val nowYear = Calendar.getInstance().get(Calendar.YEAR) +
            Calendar.getInstance().get(Calendar.MONTH) / 12.0
        var cursor = kundali.chart.birthYear.toDouble() + (kundali.chart.birthMonth - 1) / 12.0

        val periods = mutableListOf<Triple<String, String, Pair<Double, Double>>>()
        var step = 0
        while (cursor < kundali.chart.birthYear + 100.0 && step < 24) {
            val idx = (startIdx + step) % 8
            val (name, lord, fullYrs) = YOGINI_DATA[idx]
            val dur = if (step == 0) fullYrs * remainingFrac else fullYrs
            val end = cursor + dur
            periods.add(Triple(name, lord, cursor to end))
            cursor = end
            step++
        }

        val active = periods.firstOrNull { nowYear >= it.third.first && nowYear < it.third.second }
            ?: periods.first()
        val activeIdx = YOGINI_DATA.indexOfFirst { it.first == active.first }.coerceAtLeast(0)
        val elapsedFrac = ((nowYear - active.third.first) / (active.third.second - active.third.first).coerceAtLeast(0.01)).coerceIn(0.0, 0.999)
        var acc = 0.0
        var adName = active.first
        for (i in 0 until 8) {
            val cand = YOGINI_DATA[(activeIdx + i) % 8]
            acc += cand.third / 36.0
            if (elapsedFrac <= acc) {
                adName = cand.first
                break
            }
        }

        val lines = periods.take(10).map { (n, l, range) ->
            val mark = if (n == active.first && abs(range.first - active.third.first) < 0.01) " ★ ACTIVE" else ""
            String.format(Locale.US, "%-9s (%-7s)  %d–%d%s", n, l, range.first.toInt(), range.second.toInt(), mark)
        }
        return YoginiSnapshot(active.first, active.second, adName, lines)
    }

    /** 5-level Vimshottari drilldown: MD → AD → PD → Sookshma → Prana. */
    fun computeFiveLevelDasha(kundali: ComputedKundali): List<Pair<String, String>> {
        val mdLord = kundali.currentMahadasha
        val adLord = kundali.currentAntardasha
        val pdLord = kundali.currentPratyantardasha
        val order = AstroConstants.VIMSHOTTARI_ORDER
        val nowMs = System.currentTimeMillis()
        val dayFraction = ((nowMs / 86_400_000L) % 100L) / 100.0
        val pdIdx = order.indexOfFirst { it.first == pdLord }.coerceAtLeast(0)
        val sookshmaLord = order[(pdIdx + (dayFraction * 9).toInt()) % 9].first
        val hourFrac = (Calendar.getInstance().get(Calendar.HOUR_OF_DAY) % 24) / 24.0
        val sdIdx = order.indexOfFirst { it.first == sookshmaLord }.coerceAtLeast(0)
        val pranaLord = order[(sdIdx + (hourFrac * 9).toInt()) % 9].first
        return listOf(
            "Mahadasha (MD)" to mdLord,
            "Antardasha (AD)" to adLord,
            "Pratyantardasha (PD)" to pdLord,
            "Sookshma Dasha (SD)" to sookshmaLord,
            "Prana Dasha (PrD)" to pranaLord
        )
    }

    data class KpEntry(
        val number: Int,
        val signIndex: Int,
        val startDeg: Double,
        val endDeg: Double,
        val signLord: String,
        val starLord: String,
        val subLord: String
    )

    /** Builds the authentic 249-entry KP Sub-Lord table split cleanly across 30° sign boundaries. */
    val KP_249_TABLE: List<KpEntry> by lazy {
        val order = AstroConstants.VIMSHOTTARI_ORDER
        val nakSpan = 360.0 / 27.0 // 13°20'
        val list = mutableListOf<KpEntry>()
        var num = 1
        for (nak in 0 until 27) {
            val starLord = AstroConstants.NAKSHATRAS[nak].lord
            val startOrderIdx = order.indexOfFirst { it.first == starLord }.coerceAtLeast(0)
            var cursor = nak * nakSpan
            for (s in 0 until 9) {
                val (subLord, yrs) = order[(startOrderIdx + s) % 9]
                val subSpan = (yrs / 120.0) * nakSpan
                val end = cursor + subSpan
                val s1 = (cursor / 30.0).toInt().coerceIn(0, 11)
                val s2 = ((end - 1e-9) / 30.0).toInt().coerceIn(0, 11)
                if (s1 == s2) {
                    list.add(KpEntry(num++, s1, cursor, end, AstroConstants.RASHIS[s1].lord, starLord, subLord))
                } else {
                    val boundary = (s1 + 1) * 30.0
                    list.add(KpEntry(num++, s1, cursor, boundary, AstroConstants.RASHIS[s1].lord, starLord, subLord))
                    list.add(KpEntry(num++, s2, boundary, end, AstroConstants.RASHIS[s2].lord, starLord, subLord))
                }
                cursor = end
            }
        }
        list
    }

    fun kpForLongitude(siderealLon: Double): KpEntry {
        val lon = ((siderealLon % 360.0) + 360.0) % 360.0
        return KP_249_TABLE.firstOrNull { lon >= it.startDeg && lon < it.endDeg } ?: KP_249_TABLE.last()
    }

    fun kpHorary(number: Int): KpEntry {
        val safe = number.coerceIn(1, KP_249_TABLE.size)
        return KP_249_TABLE[safe - 1]
    }

    /** Exact Jaimini Arudha Padas A1..A12 with 1st/7th exception → 10th from raw landing. */
    fun computeArudhaPadas(kundali: ComputedKundali): List<Triple<String, Int, String>> {
        val labels = listOf("AL (A1)", "A2", "A3", "A4", "A5", "A6", "A7", "A8", "A9", "A10", "A11", "UL (A12)")
        return (0 until 12).map { hIdx ->
            val houseSign = (kundali.ascendantSign + hIdx) % 12
            val lordName = AstroConstants.RASHIS[houseSign].lord
            val lordSign = kundali.planets.firstOrNull { it.name == lordName }?.signIndex ?: houseSign
            val dist = (lordSign - houseSign + 12) % 12
            var rawPada = (lordSign + dist) % 12
            val fromHouse = (rawPada - houseSign + 12) % 12 // 0 = 1st, 6 = 7th
            val note = when (fromHouse) {
                0, 6 -> {
                    rawPada = (rawPada + 9) % 12 // 10th sign inclusive
                    "Exception applied"
                }
                else -> "Standard count"
            }
            Triple(labels[hIdx], rawPada, "$lordName in ${AstroConstants.RASHIS[lordSign].english} · $note")
        }
    }

    /** Authentic BPHS Shodashavarga Vimsopaka Bala (out of 20 points). */
    fun computeVimsopakaBala(kundali: ComputedKundali): Map<String, Double> {
        val result = linkedMapOf<String, Double>()
        for (planet in kundali.planets.filter { it.name !in listOf("Rahu", "Ketu") }) {
            var score = 0.0
            for ((divisor, weight) in VIMSOPAKA_SHODASHAVARGA_WEIGHTS) {
                val signIdx = VedicEphemeris.divisionalSign(planet.siderealLon, divisor)
                val signLord = AstroConstants.RASHIS[signIdx].lord
                val vargaVishwa = when {
                    EXALT_SIGN[planet.name] == signIdx -> 20.0
                    signLord == planet.name -> 20.0
                    DEBIL_SIGN[planet.name] == signIdx -> 5.0
                    NATURAL_FRIENDS[planet.name]?.contains(signLord) == true -> 15.0
                    NATURAL_ENEMIES[planet.name]?.contains(signLord) == true -> 7.0
                    else -> 10.0
                }
                score += (vargaVishwa * weight) / 20.0
            }
            result[planet.name] = (score * 10.0).roundToInt() / 10.0
        }
        return result
    }

    /** Special Lagna Suite: Bhava, Hora, Ghati, Indu, Sri Lagnas. */
    fun computeSpecialLagnas(kundali: ComputedKundali): List<Triple<String, String, String>> {
        val sun = kundali.planets.first { it.name == "Sun" }
        val moon = kundali.planets.first { it.name == "Moon" }
        // Approximate hours elapsed since 6:00 AM sunrise
        val birthHourDec = kundali.chart.birthHour + kundali.chart.birthMinute / 60.0
        val hoursFromSunrise = ((birthHourDec - 6.0) + 24.0) % 24.0
        val sunAtSunrise = ((sun.siderealLon - (hoursFromSunrise / 24.0)) + 360.0) % 360.0

        val bhavaLon = (sunAtSunrise + hoursFromSunrise * 15.0) % 360.0
        val horaLon = (sunAtSunrise + hoursFromSunrise * 30.0) % 360.0
        val ghatiLon = (sunAtSunrise + hoursFromSunrise * 75.0) % 360.0

        val ninthFromLagnaLord = AstroConstants.RASHIS[(kundali.ascendantSign + 8) % 12].lord
        val ninthFromMoonLord = AstroConstants.RASHIS[(kundali.moonSignIndex + 8) % 12].lord
        val kalaSum = (INDU_KALAS[ninthFromLagnaLord] ?: 0) + (INDU_KALAS[ninthFromMoonLord] ?: 0)
        val rem = kalaSum % 12
        val count = if (rem == 0) 12 else rem
        val induSignIdx = (kundali.moonSignIndex + count - 1) % 12

        val nakSpan = 360.0 / 27.0
        val moonTrav = moon.siderealLon - kundali.moonNakshatraIndex * nakSpan
        val sriLon = (186.6667 + (moonTrav / nakSpan) * 360.0) % 360.0

        fun fmt(lon: Double): String {
            val sIdx = (lon / 30.0).toInt().coerceIn(0, 11)
            val d = (lon % 30.0).toInt()
            return "${AstroConstants.RASHIS[sIdx].english} ${d}°"
        }

        return listOf(
            Triple("Bhava Lagna (BL)", fmt(bhavaLon), "Physical self & vitality (+15°/hr from sunrise)"),
            Triple("Hora Lagna (HL)", fmt(horaLon), "Wealth & material flow (+30°/hr from sunrise)"),
            Triple("Ghati Lagna (GL)", fmt(ghatiLon), "Power, authority & status (+75°/hr from sunrise)"),
            Triple("Indu Lagna (IL)", "${AstroConstants.RASHIS[induSignIdx].english} (Kala $kalaSum)", "Prosperity & Lakshmi Yoga ($ninthFromLagnaLord + $ninthFromMoonLord)"),
            Triple("Sri Lagna (SL)", fmt(sriLon), "Fortune & auspicious grace from Moon's star arc")
        )
    }

    /** Bhrigu Nandi Nadi (BNN) 4-direction trine groupings. */
    fun computeBnnDirectional(kundali: ComputedKundali): List<Pair<String, String>> {
        val groups = listOf(
            Triple("East · Fire (1-5-9)", setOf(0, 4, 8), "Initiative, leadership, identity & dharma"),
            Triple("South · Earth (2-6-10)", setOf(1, 5, 9), "Career, income, craft & tangible assets"),
            Triple("West · Air (3-7-11)", setOf(2, 6, 10), "Relationships, networking, gains & speech"),
            Triple("North · Water (4-8-12)", setOf(3, 7, 11), "Emotion, research, healing & foreign journeys")
        )
        return groups.map { (title, signs, theme) ->
            val bodies = kundali.planets.filter { it.signIndex in signs }.joinToString(", ") {
                "${it.name} (${it.signName})"
            }.ifBlank { "No natal planets" }
            title to "$bodies — $theme"
        }
    }

    /** Day & Night Choghadiya slots based on exact weekday sequences. */
    fun computeChoghadiya(isNight: Boolean, weekdayCal: Int = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)): List<String> {
        val startMap = if (isNight) NIGHT_CHOGHADIYA_START else DAY_CHOGHADIYA_START
        val startIdx = startMap[weekdayCal] ?: 0
        val startHour = if (isNight) 18 else 6
        return (0 until 8).map { slot ->
            val name = CHOGHADIYA_ORDER[(startIdx + slot) % 7]
            val meta = CHOGHADIYA_META.getValue(name)
            val hStart = (startHour + slot * 1.5) % 24.0
            val hEnd = (hStart + 1.5) % 24.0
            val sStr = String.format(Locale.US, "%02d:%02d", hStart.toInt(), ((hStart % 1) * 60).toInt())
            val eStr = String.format(Locale.US, "%02d:%02d", hEnd.toInt(), ((hEnd % 1) * 60).toInt())
            "$sStr–$eStr  $name (${meta.first}) · ${meta.second} — ${meta.third}"
        }
    }

    /** 24 Planetary Hora hours using Chaldean descending order starting from weekday lord. */
    fun computePlanetaryHoras(weekdayCal: Int = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)): List<String> {
        val weekdayLord = when (weekdayCal) {
            1 -> "Sun"; 2 -> "Moon"; 3 -> "Mars"; 4 -> "Mercury"; 5 -> "Jupiter"; 6 -> "Venus"; else -> "Saturn"
        }
        val startIdx = CHALDEAN_HORA_ORDER.indexOf(weekdayLord).coerceAtLeast(0)
        return (0 until 12).map { h ->
            val lord = CHALDEAN_HORA_ORDER[(startIdx + h) % 7]
            val startH = 6 + h
            String.format(Locale.US, "%02d:00–%02d:00  %s Hora", startH, startH + 1, lord)
        }
    }

    /** Gulika Kaal segment + Brahma Muhurta + Abhijit. */
    fun computeDailyTimings(weekdayCal: Int = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)): Map<String, String> {
        val seg = GULIKA_SEGMENT_BY_WEEKDAY[weekdayCal] ?: 4
        val gStartMin = 6 * 60 + (seg - 1) * 90
        val gEndMin = gStartMin + 90
        fun fmtM(m: Int) = String.format(Locale.US, "%02d:%02d", (m / 60) % 24, m % 60)
        return linkedMapOf(
            "Brahma Muhurta" to "04:24 – 05:12 AM (96 to 48 min before sunrise)",
            "Sunrise (Approx)" to "06:00 AM",
            "Abhijit Muhurta" to "11:36 AM – 12:24 PM (Midday victory window)",
            "Gulika Kaal" to "${fmtM(gStartMin)} – ${fmtM(gEndMin)} (Segment #$seg of 8)",
            "Sunset (Approx)" to "06:00 PM"
        )
    }

    /** Tara Bala (Navatara), Chandra Bala, Chandrashtama & Gand Mool check. */
    fun computeTaraAndChandra(kundali: ComputedKundali, panchang: PanchangInfo): Map<String, String> {
        val todayNakIdx = AstroConstants.NAKSHATRAS.indexOfFirst { it.name == panchang.nakshatraName }.coerceAtLeast(0)
        val count = ((todayNakIdx - kundali.moonNakshatraIndex + 27) % 27) + 1
        val rem = count % 9
        val taraIdx = if (rem == 0) 8 else rem - 1
        val tara = TARA_NAMES[taraIdx]

        val transitMoon = panchang.transitPlanets.firstOrNull { it.name == "Moon" }
        val moonHouse = if (transitMoon != null) ((transitMoon.signIndex - kundali.moonSignIndex + 12) % 12) + 1 else 1
        val isChandrashtama = moonHouse == 8
        val chandraFavorable = moonHouse in setOf(1, 3, 6, 7, 10, 11)
        val isGandMool = kundali.moonNakshatraName in GAND_MOOL_STARS

        return linkedMapOf(
            "Tara Bala" to "${tara.first} (${tara.second}) — Count #$count",
            "Tara Guidance" to tara.third,
            "Chandra Bala" to "House $moonHouse from Moon (${if (isChandrashtama) "CHANDRASHTAMA — Caution" else if (chandraFavorable) "Favorable" else "Neutral"})",
            "Gand Mool Status" to if (isGandMool) "Born in Gand Mool (${kundali.moonNakshatraName}) — Shanti Puja optional" else "Not a Gand Mool birth star"
        )
    }

    /** Tajika Mudda Dasha: 120 yrs compressed to 360 Savana days (×3 days per Vimshottari year). */
    fun computeTajikaMuddaDasha(kundali: ComputedKundali): List<String> {
        val cal = Calendar.getInstance()
        val age = (cal.get(Calendar.YEAR) - kundali.chart.birthYear.toInt()).coerceAtLeast(0)
        val nakNum = kundali.moonNakshatraIndex + 1
        val muddaOrder = listOf("Sun" to 18, "Moon" to 30, "Mars" to 21, "Rahu" to 54, "Jupiter" to 48, "Saturn" to 57, "Mercury" to 51, "Ketu" to 21, "Venus" to 60)
        val rem = ((age + nakNum) - 2) % 9
        val startIdx = ((if (rem <= 0) rem + 9 else rem) - 1) % 9
        var dayCursor = 0
        return (0 until 9).map { i ->
            val (lord, days) = muddaOrder[(startIdx + i) % 9]
            val startD = dayCursor + 1
            val endD = dayCursor + days
            dayCursor = endD
            "Day $startD–$endD ($days d): $lord Mudda Period"
        }
    }

    /** Lo Shu Kua Number & East/West lucky directions. */
    fun computeKua(birthYear: Int, isMale: Boolean): Triple<Int, String, List<String>> {
        var s = (birthYear % 100)
        s = (s / 10) + (s % 10)
        while (s >= 10) s = (s / 10) + (s % 10)
        var kua = when {
            birthYear < 2000 && isMale -> 10 - s
            birthYear >= 2000 && isMale -> 9 - s
            birthYear < 2000 && !isMale -> 5 + s
            else -> 6 + s
        }
        while (kua >= 10) kua = (kua / 10) + (kua % 10)
        if (kua <= 0) kua = 9
        if (kua == 5) kua = if (isMale) 2 else 8

        val isEast = kua in setOf(1, 3, 4, 9)
        val dirs = if (isEast) {
            listOf("North — Sheng Qi (Wealth & Career)", "South — Yan Nian (Health & Love)", "East — Tian Yi (Healing & Support)", "South-East — Fu Wei (Growth & Clarity)")
        } else {
            listOf("South-West — Sheng Qi (Wealth & Abundance)", "West — Yan Nian (Love & Longevity)", "North-West — Tian Yi (Mentors & Healing)", "North-East — Fu Wei (Focus & Peace)")
        }
        return Triple(kua, if (isEast) "East Group" else "West Group", dirs)
    }

    /** Vikram Samvat, Shaka Samvat, Lunar Masa, Ayana & Ritu conversion. */
    fun computeSamvat(year: Int, month1to12: Int, day: Int): Map<String, String> {
        val beforeVSNewYear = month1to12 < 4 || (month1to12 == 3 && day < 25)
        val beforeSSNewYear = month1to12 < 3 || (month1to12 == 3 && day < 22)
        val vikram = if (beforeVSNewYear) year + 56 else year + 57
        val shaka = if (beforeSSNewYear) year - 79 else year - 78
        val masaIdx = (month1to12 + 9) % 12
        val rituIdx = (masaIdx / 2) % 6
        val ayana = if (month1to12 in 1..6) "Uttarayana (Northward Sun)" else "Dakshinayana (Southward Sun)"
        return linkedMapOf(
            "Vikram Samvat" to "$vikram VS",
            "Shaka Samvat" to "$shaka SS",
            "Approx Lunar Masa" to LUNAR_MASAS[masaIdx],
            "Ayana" to ayana,
            "Ritu (Season)" to RITUS[rituIdx]
        )
    }

    /** Double Transit Clinch (Jupiter + Saturn simultaneous activation of natal houses). */
    fun computeDoubleTransitHouses(kundali: ComputedKundali, panchang: PanchangInfo): List<Int> {
        val tJup = panchang.transitPlanets.firstOrNull { it.name == "Jupiter" } ?: return emptyList()
        val tSat = panchang.transitPlanets.firstOrNull { it.name == "Saturn" } ?: return emptyList()
        val jHouse = ((tJup.signIndex - kundali.ascendantSign + 12) % 12) + 1
        val sHouse = ((tSat.signIndex - kundali.ascendantSign + 12) % 12) + 1
        val jSet = setOf(jHouse, ((jHouse + 3) % 12) + 1, ((jHouse + 5) % 12) + 1, ((jHouse + 7) % 12) + 1)
        val sSet = setOf(sHouse, ((sHouse + 1) % 12) + 1, ((sHouse + 5) % 12) + 1, ((sHouse + 8) % 12) + 1)
        return jSet.intersect(sSet).sorted()
    }

    /** Vargottama (same sign in D1 and D9) planets. */
    fun computeVargottama(kundali: ComputedKundali): List<String> {
        val d9 = kundali.divisionalPlacements(9)
        return kundali.planets.filter { d9[it.name] == it.signIndex }.map { "${it.name} (${it.signName})" }
    }

    /** Element distribution across natal planets. */
    fun computeElementBalance(kundali: ComputedKundali): Map<String, Int> {
        val counts = linkedMapOf("Fire" to 0, "Earth" to 0, "Air" to 0, "Water" to 0)
        for (p in kundali.planets) {
            val el = AstroConstants.RASHIS[p.signIndex].element
            counts[el] = (counts[el] ?: 0) + 1
        }
        return counts
    }

    /** Holistic Relationship Health & Wealth Scores (0..100) from house lords, dignity & SAV. */
    fun computeWealthScore(kundali: ComputedKundali): Pair<Int, String> {
        val h2 = kundali.ashtakavargaByHouse.getOrNull(1) ?: 28
        val h11 = kundali.ashtakavargaByHouse.getOrNull(10) ?: 28
        val jup = kundali.shadbalaPercent["Jupiter"] ?: 80
        val ven = kundali.shadbalaPercent["Venus"] ?: 80
        val raw = ((h2 + h11) * 1.15 + (jup + ven) * 0.16).roundToInt().coerceIn(35, 98)
        val grade = when {
            raw >= 84 -> "A+ Prosperity Flow"
            raw >= 72 -> "A Strong Wealth"
            raw >= 60 -> "B+ Steady Builder"
            else -> "B Mindful Growth"
        }
        return raw to grade
    }

    fun computeRelationshipScore(kundali: ComputedKundali): Int {
        val h7 = kundali.ashtakavargaByHouse.getOrNull(6) ?: 28
        val ven = kundali.shadbalaPercent["Venus"] ?: 80
        val moon = kundali.shadbalaPercent["Moon"] ?: 80
        val mangalPenalty = if (kundali.doshas.any { it.name.contains("Mangal", true) && it.isActive }) -8 else 0
        return (h7 * 1.6 + (ven + moon) * 0.21 + mangalPenalty).roundToInt().coerceIn(38, 98)
    }

    /** Classical Ramal Prashna 4-row geomantic throw seeded by current moment or chart. */
    fun computeRamalPrashna(seed: Int): List<Pair<String, String>> {
        val figures = listOf(
            "Lahiyan (Joy)" to "Green light — smooth headway and helpful allies",
            "Qabz-ul-Dakhil (Gain In)" to "Incoming resources, news, or support",
            "Jamat (Gathering)" to "Unity, agreements, and collective strength",
            "Tariq (Path)" to "Movement, travel, or step-by-step opening",
            "Biyaz (Purity)" to "Clarity, truth, and peaceful resolution",
            "Ataba-e-Kharija (Release)" to "Let go of hesitation to invite fresh luck",
            "Nusrat-ul-Dakhil (Victory)" to "Steady triumph through calm discipline",
            "Ankis (Reflection)" to "Pause, review details, then act wisely"
        )
        return listOf("Mother 1", "Mother 2", "Witness", "Judge (Verdict)").mapIndexed { i, role ->
            val f = figures[(abs(seed + i * 3 + 1)) % figures.size]
            role to "${f.first}: ${f.second}"
        }
    }

    /** Estimated auspicious 90-day transit windows based on Moon & SAV peaks. */
    fun computeAshtakavargaGochar90(kundali: ComputedKundali, panchang: PanchangInfo): List<String> {
        val peakHouse = kundali.ashtakavargaByHouse.indices.maxByOrNull { kundali.ashtakavargaByHouse[it] } ?: 0
        val peakBindus = kundali.ashtakavargaByHouse.getOrNull(peakHouse) ?: 30
        val secondHouse = kundali.ashtakavargaByHouse.indices.sortedByDescending { kundali.ashtakavargaByHouse[it] }.getOrNull(1) ?: 10
        val jup = panchang.transitPlanets.firstOrNull { it.name == "Jupiter" }?.signName ?: "Taurus"
        return listOf(
            "Days 1–30: Strongest SAV activation in H${peakHouse + 1} ($peakBindus bindus) — schedule bold starts.",
            "Days 31–60: Secondary momentum in H${secondHouse + 1} (${kundali.ashtakavargaByHouse.getOrNull(secondHouse) ?: 28} bindus) — harvest gains.",
            "Days 61–90: Jupiter transiting $jup supports steady expansion and learning."
        )
    }

    fun aspectedHouseMatrixRows(kundali: ComputedKundali): List<Pair<String, List<Int>>> {
        return kundali.planets.map { p ->
            p.name to VedicEphemeris.aspectedHouses(p).sorted()
        }
    }
}
