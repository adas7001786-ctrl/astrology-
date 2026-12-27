package com.example.astro

import com.example.firebase.KundaliChart
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

data class PlanetPosition(
    val name: String,
    val code: String,
    val sanskrit: String,
    val glyph: String,
    val siderealLon: Double,
    val signIndex: Int,
    val degreeInSign: Double,
    val nakshatraIndex: Int,
    val pada: Int,
    val house: Int,
    val retrograde: Boolean,
    val dignity: String,
    val combust: Boolean
) {
    val signName: String get() = AstroConstants.RASHIS[signIndex].english
    val signSanskrit: String get() = AstroConstants.RASHIS[signIndex].sanskrit
    val nakshatraName: String get() = AstroConstants.NAKSHATRAS[nakshatraIndex].name
    val nakshatraLord: String get() = AstroConstants.NAKSHATRAS[nakshatraIndex].lord

    fun formattedDegree(): String {
        val d = degreeInSign.toInt()
        val m = ((degreeInSign - d) * 60.0).toInt()
        return String.format(Locale.US, "%02d°%02d'", d, m)
    }
}

data class DashaPeriod(
    val lord: String,
    val startYear: Double,
    val endYear: Double,
    val years: Double,
    val isCurrent: Boolean
)

data class YogaResult(
    val name: String,
    val category: String,
    val isPresent: Boolean,
    val summary: String,
    val classicalSource: String
)

data class DoshaResult(
    val name: String,
    val severity: String, // "None", "Mild", "Moderate", "Active"
    val isActive: Boolean,
    val summary: String,
    val remedy: String
)

data class HouseDetail(
    val house: Int,
    val signIndex: Int,
    val signName: String,
    val signSanskrit: String,
    val lord: String,
    val lordPlacedHouse: Int,
    val theme: String,
    val occupants: List<String>,
    val aspectedBy: List<String>,
    val ashtakavargaBindus: Int
)

data class ComputedKundali(
    val chart: KundaliChart,
    val ascendantLon: Double,
    val ascendantSign: Int,
    val ascendantDeg: Double,
    val ayanamshaDeg: Double,
    val planets: List<PlanetPosition>,
    val moonSignIndex: Int,
    val sunSignIndex: Int,
    val moonNakshatraIndex: Int,
    val moonPada: Int,
    val mahadashas: List<DashaPeriod>,
    val currentMahadasha: String,
    val currentAntardasha: String,
    val currentPratyantardasha: String,
    val yogas: List<YogaResult>,
    val doshas: List<DoshaResult>,
    val shadbalaPercent: Map<String, Int>,
    val ashtakavargaByHouse: List<Int>,
    val atmakaraka: String,
    val houseDetails: List<HouseDetail>
) {
    val lagnaName: String get() = AstroConstants.RASHIS[ascendantSign].english
    val moonSignName: String get() = AstroConstants.RASHIS[moonSignIndex].english
    val sunSignName: String get() = AstroConstants.RASHIS[sunSignIndex].english
    val moonNakshatraName: String get() = AstroConstants.NAKSHATRAS[moonNakshatraIndex].name

    fun divisionalPlacements(divisor: Int): Map<String, Int> {
        val result = linkedMapOf<String, Int>()
        result["Lagna"] = VedicEphemeris.divisionalSign(ascendantLon, divisor)
        for (p in planets) {
            result[p.name] = VedicEphemeris.divisionalSign(p.siderealLon, divisor)
        }
        return result
    }

    fun toPromptContext(): String = buildString {
        appendLine("Name: ${chart.name} | Born: ${chart.birthYear}-${chart.birthMonth}-${chart.birthDay} at ${String.format(Locale.US, "%02d:%02d", chart.birthHour, chart.birthMinute)} in ${chart.birthPlace} (TZ UTC+${chart.timezoneOffsetHours}, Ayanamsha: ${chart.ayanamsha} ${String.format(Locale.US, "%.2f°", ayanamshaDeg)})")
        appendLine("Lagna (Ascendant): $lagnaName (${AstroConstants.RASHIS[ascendantSign].sanskrit}) ${String.format(Locale.US, "%.1f°", ascendantDeg)}")
        appendLine("Chandra Rashi (Moon Sign): $moonSignName | Janma Nakshatra: $moonNakshatraName Pada $moonPada")
        appendLine("Surya Rashi (Sun Sign): $sunSignName | Atmakaraka: $atmakaraka")
        appendLine("Active Vimshottari Timing: $currentMahadasha MD / $currentAntardasha AD / $currentPratyantardasha PD")
        appendLine("D1 Sidereal Planetary Placements:")
        for (p in planets) {
            val retro = if (p.retrograde) " [R]" else ""
            val comb = if (p.combust) " [Combust]" else ""
            appendLine("  - ${p.name} (${p.sanskrit}): ${p.signName} ${p.formattedDegree()} in H${p.house}, ${p.nakshatraName} P${p.pada}, ${p.dignity}$retro$comb")
        }
        val activeYogas = yogas.filter { it.isPresent }.joinToString { it.name }
        if (activeYogas.isNotBlank()) appendLine("Active Classical Yogas: $activeYogas")
        val activeDoshas = doshas.filter { it.isActive }.joinToString { "${it.name} (${it.severity})" }
        if (activeDoshas.isNotBlank()) appendLine("Dosha Notes: $activeDoshas")
    }

    fun toDeepPredictionContext(): String = buildString {
        appendLine(toPromptContext())
        val d9 = divisionalPlacements(9)
        val d10 = divisionalPlacements(10)
        appendLine("Navamsa (D9 - Marriage/Dharma/Strength):")
        appendLine("  " + d9.entries.joinToString(" | ") { "${it.key}: ${AstroConstants.RASHIS[it.value].english}" })
        appendLine("Dasamsa (D10 - Career/Status):")
        appendLine("  " + d10.entries.joinToString(" | ") { "${it.key}: ${AstroConstants.RASHIS[it.value].english}" })
        appendLine("House-by-House Lords, Occupants, Aspects & Ashtakavarga:")
        for (h in houseDetails) {
            val occ = h.occupants.ifEmpty { listOf("Empty") }.joinToString(",")
            val asp = h.aspectedBy.ifEmpty { listOf("None") }.joinToString(",")
            appendLine("  - H${h.house} (${h.signName}, ${h.theme}): Lord ${h.lord} in H${h.lordPlacedHouse} | Occ: [$occ] | Drishti: [$asp] | SAV: ${h.ashtakavargaBindus}")
        }
        appendLine("Shadbala Strength Estimates: " + shadbalaPercent.entries.joinToString { "${it.key} ${it.value}%" })
        val num = VedicEphemeris.computeNumerology(
            chart.name,
            chart.birthYear.toInt(),
            chart.birthMonth.toInt(),
            chart.birthDay.toInt()
        )
        appendLine("Numerology: Life Path ${num.lifePath}, Mulank ${num.mulank}, Bhagyank ${num.bhagyank}, Chaldean ${num.chaldeanNumber}")
    }
}

data class PanchangInfo(
    val dateLabel: String,
    val vara: String,
    val varaLord: String,
    val tithiName: String,
    val paksha: String,
    val tithiIndex: Int,
    val nakshatraName: String,
    val nakshatraLord: String,
    val yogaName: String,
    val karanaName: String,
    val moonPhaseName: String,
    val moonIllumination: Double, // 0..1
    val moonAgeDays: Double,
    val rahuKaal: String,
    val yamagandam: String,
    val abhijitMuhurta: String,
    val transitPlanets: List<PlanetPosition>
) {
    fun toPromptContext(): String = buildString {
        appendLine("Date: $dateLabel ($vara, ruled by $varaLord)")
        appendLine("Panchang: $paksha $tithiName | Nakshatra: $nakshatraName | Yoga: $yogaName | Karana: $karanaName")
        appendLine("Moon Phase: $moonPhaseName (${(moonIllumination * 100).roundToInt()}% illuminated, age ${String.format(Locale.US, "%.1f", moonAgeDays)}d)")
        appendLine("Rahu Kaal: $rahuKaal | Abhijit Muhurta: $abhijitMuhurta")
        appendLine("Sidereal Transits (Gochar):")
        for (p in transitPlanets) {
            val retro = if (p.retrograde) " [Retrograde]" else ""
            appendLine("  - ${p.name}: ${p.signName} ${p.formattedDegree()} (${p.nakshatraName})$retro")
        }
    }
}

data class CosmicEvent(
    val id: Int,
    val title: String,
    val category: String, // "Moon Phase", "Retrograde", "Transit", "Alignment"
    val dateLabel: String,
    val daysAway: Int,
    val timestampMs: Long,
    val affectedSigns: String,
    val description: String
)

data class GunaKootaScore(
    val name: String,
    val earned: Double,
    val max: Double,
    val note: String
)

data class AshtakootaResult(
    val signA: String,
    val signB: String,
    val totalScore: Int,
    val verdict: String,
    val kootas: List<GunaKootaScore>
)

data class NumerologyProfile(
    val lifePath: Int,
    val mulank: Int,
    val bhagyank: Int,
    val expressionNumber: Int,
    val chaldeanNumber: Int,
    val loShuGrid: Map<Int, Int>,
    val luckyDay: String,
    val rulingPlanet: String
)

object VedicEphemeris {

    private const val DEG2RAD = PI / 180.0
    private const val RAD2DEG = 180.0 / PI

    private fun norm360(deg: Double): Double {
        var x = deg % 360.0
        if (x < 0) x += 360.0
        return x
    }

    private fun sinD(deg: Double) = sin(deg * DEG2RAD)
    private fun cosD(deg: Double) = cos(deg * DEG2RAD)
    private fun tanD(deg: Double) = tan(deg * DEG2RAD)

    fun julianDay(year: Int, month: Int, day: Int, utHour: Double): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = y / 100
        val b = 2 - a + a / 4
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + utHour / 24.0 + b - 1524.5
    }

    fun ayanamsha(jd: Double, type: String = "Lahiri"): Double {
        val yearsFrom2000 = (jd - 2451545.0) / 365.25
        val base = when {
            type.contains("Raman", ignoreCase = true) -> 22.4167
            type.contains("KP", ignoreCase = true) -> 23.857
            else -> 23.8531 // Lahiri Chitrapaksha at J2000
        }
        return base + yearsFrom2000 * (50.290966 / 3600.0)
    }

    private fun solveKepler(meanAnomalyDeg: Double, e: Double): Double {
        val m = meanAnomalyDeg * DEG2RAD
        var eAnom = m + e * sin(m) * (1.0 + e * cos(m))
        repeat(4) {
            val delta = (eAnom - e * sin(eAnom) - m) / (1.0 - e * cos(eAnom))
            eAnom -= delta
        }
        return eAnom
    }

    private data class Orbit(
        val n: Double, val i: Double, val w: Double,
        val a: Double, val e: Double, val m: Double
    )

    private fun geocentricTropicalLon(planet: String, jd: Double): Double {
        val d = jd - 2451543.5
        val earthW = norm360(282.9404 + 4.70935e-5 * d)
        val earthE = 0.016709 - 1.151e-9 * d
        val earthM = norm360(356.0470 + 0.9856002585 * d)
        val ea = solveKepler(earthM, earthE)
        val xv = cos(ea) - earthE
        val yv = sqrt(1.0 - earthE * earthE) * sin(ea)
        val vSun = atan2(yv, xv) * RAD2DEG
        val rSun = sqrt(xv * xv + yv * yv)
        val sunLon = norm360(vSun + earthW)
        if (planet == "Sun") return sunLon

        if (planet == "Moon") {
            val l0 = norm360(218.3165 + 13.17639648 * d)
            val mMoon = norm360(134.9634 + 13.06499295 * d)
            val f = norm360(93.2721 + 13.22935024 * d)
            val dd = norm360(297.8502 + 12.19074912 * d)
            return norm360(
                l0 +
                    6.2888 * sinD(mMoon) +
                    1.2740 * sinD(2 * dd - mMoon) +
                    0.6583 * sinD(2 * dd) +
                    0.2136 * sinD(2 * mMoon) -
                    0.1851 * sinD(earthM) -
                    0.1143 * sinD(2 * f)
            )
        }

        if (planet == "Rahu") {
            return norm360(125.0445 - 0.05295376 * d)
        }
        if (planet == "Ketu") {
            return norm360(125.0445 - 0.05295376 * d + 180.0)
        }

        val orbit = when (planet) {
            "Mercury" -> Orbit(48.3313 + 3.24587e-5 * d, 7.0047, 29.1241 + 1.01444e-5 * d, 0.387098, 0.205635 + 5.59e-10 * d, 168.6562 + 4.0923344368 * d)
            "Venus" -> Orbit(76.6799 + 2.46590e-5 * d, 3.3946, 54.8910 + 1.38374e-5 * d, 0.723330, 0.006773 - 1.302e-9 * d, 48.0052 + 1.6021302244 * d)
            "Mars" -> Orbit(49.5574 + 2.11081e-5 * d, 1.8497, 286.5016 + 2.92961e-5 * d, 1.523688, 0.093405 + 2.516e-9 * d, 18.6021 + 0.5240207766 * d)
            "Jupiter" -> Orbit(100.4542 + 2.76854e-5 * d, 1.3030, 273.8777 + 1.64505e-5 * d, 5.20256, 0.048498 + 4.469e-9 * d, 19.8950 + 0.0830853001 * d)
            "Saturn" -> Orbit(113.6634 + 2.38980e-5 * d, 2.4886, 339.3939 + 2.97661e-5 * d, 9.55475, 0.055546 - 9.499e-9 * d, 316.9670 + 0.0334442282 * d)
            else -> return sunLon
        }

        val eAnom = solveKepler(norm360(orbit.m), orbit.e)
        val px = orbit.a * (cos(eAnom) - orbit.e)
        val py = orbit.a * sqrt(1.0 - orbit.e * orbit.e) * sin(eAnom)
        val v = atan2(py, px) * RAD2DEG
        val r = sqrt(px * px + py * py)
        val vw = v + orbit.w
        val xh = r * (cosD(orbit.n) * cosD(vw) - sinD(orbit.n) * sinD(vw) * cosD(orbit.i))
        val yh = r * (sinD(orbit.n) * cosD(vw) + cosD(orbit.n) * sinD(vw) * cosD(orbit.i))
        val xs = rSun * cosD(sunLon)
        val ys = rSun * sinD(sunLon)
        return norm360(atan2(yh + ys, xh + xs) * RAD2DEG)
    }

    fun computeAscendantSidereal(jd: Double, lat: Double, lon: Double, ayanType: String): Double {
        val d = jd - 2451545.0
        val gmst = norm360(280.46061837 + 360.98564736629 * d)
        val lst = norm360(gmst + lon)
        val obl = 23.4392911 - 0.00000036 * d
        val num = cosD(lst)
        val den = -sinD(lst) * cosD(obl) - tanD(lat.coerceIn(-66.0, 66.0)) * sinD(obl)
        val tropAsc = norm360(atan2(num, den) * RAD2DEG)
        return norm360(tropAsc - ayanamsha(jd, ayanType))
    }

    private fun shortestAngleDiff(a: Double, b: Double): Double {
        var diff = abs(a - b) % 360.0
        if (diff > 180.0) diff = 360.0 - diff
        return diff
    }

    private fun dignityFor(planet: String, sign: Int): String {
        val meta = AstroConstants.GRAHAS[planet] ?: return "Neutral"
        return when {
            sign == meta.exaltSign -> "Exalted"
            sign == meta.debilSign -> "Debilitated"
            sign in meta.ownSigns -> "Own Sign"
            else -> {
                val lord = AstroConstants.RASHIS[sign].lord
                when (meta.friendship[lord]) {
                    1 -> "Friendly"
                    -1 -> "Challenging"
                    else -> "Neutral"
                }
            }
        }
    }

    fun computePositionsAtJd(jd: Double, ayanType: String, lagnaSign: Int): List<PlanetPosition> {
        val ayan = ayanamsha(jd, ayanType)
        val sunLon = norm360(geocentricTropicalLon("Sun", jd) - ayan)
        val names = listOf("Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn", "Rahu", "Ketu")
        return names.map { name ->
            val sidLon = norm360(geocentricTropicalLon(name, jd) - ayan)
            val nextSidLon = norm360(geocentricTropicalLon(name, jd + 1.0) - ayan)
            var motion = nextSidLon - sidLon
            if (motion > 180.0) motion -= 360.0
            if (motion < -180.0) motion += 360.0
            val isRetro = name == "Rahu" || name == "Ketu" || (name != "Sun" && name != "Moon" && motion < 0.0)
            val signIdx = (sidLon / 30.0).toInt().coerceIn(0, 11)
            val degInSign = sidLon % 30.0
            val nakFloat = sidLon / (360.0 / 27.0)
            val nakIdx = nakFloat.toInt().coerceIn(0, 26)
            val pada = (((nakFloat - nakIdx) * 4.0).toInt() + 1).coerceIn(1, 4)
            val house = ((signIdx - lagnaSign + 12) % 12) + 1
            val meta = AstroConstants.GRAHAS.getValue(name)
            val combust = when (name) {
                "Moon" -> shortestAngleDiff(sidLon, sunLon) < 12.0
                "Mars" -> shortestAngleDiff(sidLon, sunLon) < 17.0
                "Mercury" -> shortestAngleDiff(sidLon, sunLon) < (if (isRetro) 12.0 else 14.0)
                "Jupiter" -> shortestAngleDiff(sidLon, sunLon) < 11.0
                "Venus" -> shortestAngleDiff(sidLon, sunLon) < (if (isRetro) 8.0 else 10.0)
                "Saturn" -> shortestAngleDiff(sidLon, sunLon) < 15.0
                else -> false
            }
            PlanetPosition(
                name = name,
                code = meta.code,
                sanskrit = meta.sanskrit,
                glyph = meta.glyph,
                siderealLon = sidLon,
                signIndex = signIdx,
                degreeInSign = degInSign,
                nakshatraIndex = nakIdx,
                pada = pada,
                house = house,
                retrograde = isRetro,
                dignity = dignityFor(name, signIdx),
                combust = combust
            )
        }
    }

    fun divisionalSign(lon: Double, divisor: Int): Int {
        val sign = (lon / 30.0).toInt().coerceIn(0, 11)
        val deg = lon % 30.0
        val part = (deg / (30.0 / divisor)).toInt().coerceIn(0, divisor - 1)
        return when (divisor) {
            1 -> sign
            2 -> {
                val odd = sign % 2 == 0
                if (odd) (if (deg < 15.0) 4 else 3) else (if (deg < 15.0) 3 else 4)
            }
            3 -> (sign + part * 4) % 12
            4 -> (sign + part * 3) % 12
            7 -> if (sign % 2 == 0) (sign + part) % 12 else (sign + 6 + part) % 12
            9 -> {
                val start = when (sign % 4) {
                    0 -> 0 // Fire -> Aries
                    1 -> 9 // Earth -> Capricorn
                    2 -> 6 // Air -> Libra
                    else -> 3 // Water -> Cancer
                }
                (start + part) % 12
            }
            10 -> if (sign % 2 == 0) (sign + part) % 12 else (sign + 8 + part) % 12
            12 -> (sign + part) % 12
            16 -> {
                val start = when (sign % 3) { 0 -> 0; 1 -> 4; else -> 8 }
                (start + part) % 12
            }
            20 -> {
                val start = when (sign % 3) { 0 -> 0; 1 -> 8; else -> 4 }
                (start + part) % 12
            }
            24 -> if (sign % 2 == 0) (4 + part) % 12 else (3 + part) % 12
            30 -> {
                if (sign % 2 == 0) {
                    when { deg < 5 -> 0; deg < 10 -> 10; deg < 18 -> 8; deg < 25 -> 2; else -> 6 }
                } else {
                    when { deg < 5 -> 1; deg < 12 -> 5; deg < 20 -> 11; deg < 25 -> 9; else -> 7 }
                }
            }
            60 -> (sign * 60 + part) % 12
            else -> (sign + part) % 12
        }
    }

    fun computeKundali(chart: KundaliChart): ComputedKundali {
        val utHour = (chart.birthHour + chart.birthMinute / 60.0) - chart.timezoneOffsetHours
        val jd = julianDay(chart.birthYear.toInt(), chart.birthMonth.toInt(), chart.birthDay.toInt(), utHour)
        val ayan = ayanamsha(jd, chart.ayanamsha)
        val ascLon = computeAscendantSidereal(jd, chart.latitude, chart.longitude, chart.ayanamsha)
        val ascSign = (ascLon / 30.0).toInt().coerceIn(0, 11)
        val ascDeg = ascLon % 30.0
        val planets = computePositionsAtJd(jd, chart.ayanamsha, ascSign)
        val moon = planets.first { it.name == "Moon" }
        val sun = planets.first { it.name == "Sun" }

        // Vimshottari Mahadasha sequence
        val nakSpan = 360.0 / 27.0
        val elapsedInNak = (moon.siderealLon % nakSpan) / nakSpan
        val remainingFraction = (1.0 - elapsedInNak).coerceIn(0.01, 1.0)
        val startOrderIdx = moon.nakshatraIndex % 9
        val birthDecimalYear = chart.birthYear + (chart.birthMonth - 1) / 12.0 + (chart.birthDay - 1) / 365.25
        val nowCal = Calendar.getInstance()
        val currentDecimalYear = nowCal.get(Calendar.YEAR) + (nowCal.get(Calendar.DAY_OF_YEAR) / 365.25)

        val dashas = mutableListOf<DashaPeriod>()
        var cursor = birthDecimalYear
        for (offset in 0 until 9) {
            val (lord, fullYears) = AstroConstants.VIMSHOTTARI_ORDER[(startOrderIdx + offset) % 9]
            val dur = if (offset == 0) fullYears * remainingFraction else fullYears
            val end = cursor + dur
            dashas.add(
                DashaPeriod(
                    lord = lord,
                    startYear = cursor,
                    endYear = end,
                    years = dur,
                    isCurrent = currentDecimalYear in cursor..end
                )
            )
            cursor = end
        }
        val activeMaha = dashas.firstOrNull { it.isCurrent } ?: dashas.first()
        val activeMahaIdx = AstroConstants.VIMSHOTTARI_ORDER.indexOfFirst { it.first == activeMaha.lord }.coerceAtLeast(0)
        var antarCursor = activeMaha.startYear
        var activeAntar = activeMaha.lord
        var activeAntarStart = activeMaha.startYear
        var activeAntarDur = 1.0
        val fullMahaYears = AstroConstants.VIMSHOTTARI_ORDER[activeMahaIdx].second
        for (i in 0 until 9) {
            val (aLord, aYears) = AstroConstants.VIMSHOTTARI_ORDER[(activeMahaIdx + i) % 9]
            val durYears = (aYears / 120.0) * fullMahaYears
            val aEnd = antarCursor + durYears
            if (currentDecimalYear in antarCursor..aEnd) {
                activeAntar = aLord
                activeAntarStart = antarCursor
                activeAntarDur = durYears
                break
            }
            antarCursor = aEnd
        }

        // 3rd-level Pratyantardasha inside active Antardasha
        val activeAntarIdx = AstroConstants.VIMSHOTTARI_ORDER.indexOfFirst { it.first == activeAntar }.coerceAtLeast(0)
        var pratyCursor = activeAntarStart
        var activePraty = activeAntar
        for (i in 0 until 9) {
            val (pLord, pYears) = AstroConstants.VIMSHOTTARI_ORDER[(activeAntarIdx + i) % 9]
            val pDur = (pYears / 120.0) * activeAntarDur
            val pEnd = pratyCursor + pDur
            if (currentDecimalYear in pratyCursor..pEnd) {
                activePraty = pLord
                break
            }
            pratyCursor = pEnd
        }

        val yogas = computeYogas(planets, ascSign)
        val doshas = computeDoshas(planets, moon.signIndex)
        val shadbala = computeShadbala(planets)
        val sav = computeSarvashtakavarga(planets, ascSign)
        val atmakaraka = planets.filter { it.name !in listOf("Rahu", "Ketu") }
            .maxByOrNull { it.degreeInSign }?.name ?: "Sun"

        val houseThemes = listOf(
            "Self, Body & Vitality",
            "Wealth, Family & Speech",
            "Courage, Siblings & Effort",
            "Home, Mother & Peace",
            "Intellect, Romance & Children",
            "Health, Service & Discipline",
            "Marriage, Partner & Trade",
            "Transformation, Occult & Longevity",
            "Fortune, Dharma & Guru",
            "Career, Karma & Status",
            "Gains, Income & Network",
            "Spirituality, Foreign & Rest"
        )
        val planetsByName = planets.associateBy { it.name }
        val houseDetails = (1..12).map { h ->
            val signIdx = (ascSign + h - 1) % 12
            val rashi = AstroConstants.RASHIS[signIdx]
            val lordPos = planetsByName[rashi.lord]
            val occupants = planets.filter { it.house == h }.map { it.name }
            val aspects = planets.filter { p -> h in aspectedHouses(p) }.map { it.name }
            HouseDetail(
                house = h,
                signIndex = signIdx,
                signName = rashi.english,
                signSanskrit = rashi.sanskrit,
                lord = rashi.lord,
                lordPlacedHouse = lordPos?.house ?: h,
                theme = houseThemes[h - 1],
                occupants = occupants,
                aspectedBy = aspects,
                ashtakavargaBindus = sav.getOrElse(h - 1) { 26 }
            )
        }

        return ComputedKundali(
            chart = chart,
            ascendantLon = ascLon,
            ascendantSign = ascSign,
            ascendantDeg = ascDeg,
            ayanamshaDeg = ayan,
            planets = planets,
            moonSignIndex = moon.signIndex,
            sunSignIndex = sun.signIndex,
            moonNakshatraIndex = moon.nakshatraIndex,
            moonPada = moon.pada,
            mahadashas = dashas,
            currentMahadasha = activeMaha.lord,
            currentAntardasha = activeAntar,
            currentPratyantardasha = activePraty,
            yogas = yogas,
            doshas = doshas,
            shadbalaPercent = shadbala,
            ashtakavargaByHouse = sav,
            atmakaraka = atmakaraka,
            houseDetails = houseDetails
        )
    }

    /** Classical Parashari Whole-Sign Graha Drishti (aspects). */
    fun aspectedHouses(planet: PlanetPosition): Set<Int> {
        val offsets = when (planet.name) {
            "Mars" -> listOf(4, 7, 8)
            "Jupiter", "Rahu", "Ketu" -> listOf(5, 7, 9)
            "Saturn" -> listOf(3, 7, 10)
            else -> listOf(7)
        }
        return offsets.map { offset -> ((planet.house - 1 + offset - 1) % 12) + 1 }.toSet()
    }

    private fun computeYogas(planets: List<PlanetPosition>, lagnaSign: Int): List<YogaResult> {
        val byName = planets.associateBy { it.name }
        val moon = byName.getValue("Moon")
        val jup = byName.getValue("Jupiter")
        val sun = byName.getValue("Sun")
        val merc = byName.getValue("Mercury")
        val mars = byName.getValue("Mars")
        val venus = byName.getValue("Venus")
        val sat = byName.getValue("Saturn")

        val kendras = setOf(1, 4, 7, 10)
        val jupFromMoon = ((jup.signIndex - moon.signIndex + 12) % 12) + 1
        val gajakesari = jupFromMoon in kendras
        val budhaditya = sun.signIndex == merc.signIndex
        val chandraMangal = moon.signIndex == mars.signIndex || ((mars.signIndex - moon.signIndex + 12) % 12) == 6
        val hamsa = jup.house in kendras && (jup.dignity == "Exalted" || jup.dignity == "Own Sign")
        val malavya = venus.house in kendras && (venus.dignity == "Exalted" || venus.dignity == "Own Sign")
        val ruchaka = mars.house in kendras && (mars.dignity == "Exalted" || mars.dignity == "Own Sign")
        val bhadra = merc.house in kendras && (merc.dignity == "Exalted" || merc.dignity == "Own Sign")
        val sasa = sat.house in kendras && (sat.dignity == "Exalted" || sat.dignity == "Own Sign")

        val ninthLord = AstroConstants.RASHIS[(lagnaSign + 8) % 12].lord
        val tenthLord = AstroConstants.RASHIS[(lagnaSign + 9) % 12].lord
        val ninthPos = byName[ninthLord]
        val tenthPos = byName[tenthLord]
        val dharmakarma = ninthPos != null && tenthPos != null &&
            (ninthPos.signIndex == tenthPos.signIndex || ninthPos.house == 10 || tenthPos.house == 9)

        return listOf(
            YogaResult("Gajakesari Yoga", "Wisdom & Grace", gajakesari, "Jupiter in a Kendra from Moon bestows lasting dignity, sharp intellect, and protective grace.", "Phaladeepika Ch. 6"),
            YogaResult("Budhaditya Yoga", "Intellect", budhaditya, "Sun-Mercury conjunction sharpens analytical speech, scholarship, and leadership discernment.", "Brihat Parashara Hora Shastra"),
            YogaResult("Dharma-Karmadhipati Yoga", "Raj Yoga", dharmakarma, "Harmony between 9th (fortune) and 10th (karma) lords elevates purposeful career growth.", "BPHS Raj Yoga Adhyaya"),
            YogaResult("Chandra-Mangal Yoga", "Prosperity", chandraMangal, "Moon and Mars link emotional grit with enterprise, fueling self-made wealth.", "Saravali"),
            YogaResult("Hamsa Mahapurusha", "Pancha Mahapurusha", hamsa, "Strong Jupiter in a Kendra grants noble ethics, spiritual curiosity, and honored counsel.", "Jataka Parijata"),
            YogaResult("Malavya Mahapurusha", "Pancha Mahapurusha", malavya, "Strong Venus in a Kendra brings artistic polish, joyful relationships, and aesthetic comfort.", "Jataka Parijata"),
            YogaResult("Ruchaka Mahapurusha", "Pancha Mahapurusha", ruchaka, "Strong Mars in a Kendra confers fearless initiative, vitality, and executive command.", "Jataka Parijata"),
            YogaResult("Bhadra Mahapurusha", "Pancha Mahapurusha", bhadra, "Strong Mercury in a Kendra sharpens business acumen, eloquence, and lifelong learning.", "Jataka Parijata"),
            YogaResult("Sasa Mahapurusha", "Pancha Mahapurusha", sasa, "Strong Saturn in a Kendra builds enduring discipline, service leadership, and late-blooming mastery.", "Jataka Parijata")
        )
    }

    private fun computeDoshas(planets: List<PlanetPosition>, moonSign: Int): List<DoshaResult> {
        val byName = planets.associateBy { it.name }
        val mars = byName.getValue("Mars")
        val rahu = byName.getValue("Rahu")
        val ketu = byName.getValue("Ketu")
        val moon = byName.getValue("Moon")
        val sun = byName.getValue("Sun")
        val sat = byName.getValue("Saturn")

        val mangalHouses = setOf(1, 2, 4, 7, 8, 12)
        val mangalActive = mars.house in mangalHouses
        val mangalSeverity = when {
            !mangalActive -> "None"
            mars.house in setOf(1, 7, 8) -> "Moderate"
            else -> "Mild"
        }

        val rLon = rahu.siderealLon
        val others = planets.filter { it.name !in listOf("Rahu", "Ketu") }
        val allOneSide = others.all { norm360(it.siderealLon - rLon) < 180.0 } ||
            others.all { norm360(it.siderealLon - rLon) > 180.0 }

        val transitNow = computePositionsAtJd(currentJd(), "Lahiri", 0)
        val transitSatSign = transitNow.first { it.name == "Saturn" }.signIndex
        val satDist = (transitSatSign - moonSign + 12) % 12
        val sadeSati = satDist in setOf(11, 0, 1)

        val sunRahu = sun.signIndex == rahu.signIndex || sun.signIndex == ketu.signIndex
        val moonRahu = moon.signIndex == rahu.signIndex || moon.signIndex == ketu.signIndex
        val grahan = sunRahu || moonRahu
        val pitra = sun.house == 9 && (sun.signIndex == rahu.signIndex || sun.signIndex == sat.signIndex)

        val adjOccupied = others.any {
            it.name != "Moon" && ((it.signIndex - moonSign + 12) % 12 in setOf(1, 11))
        }
        val kemadruma = !adjOccupied

        return listOf(
            DoshaResult("Mangal (Kuja) Dosha", mangalSeverity, mangalActive, "Mars placed in house ${mars.house} indicates passionate drive requiring patience in partnerships.", "Recite Hanuman Chalisa on Tuesdays and practice calm dialogue."),
            DoshaResult("Kaal Sarp Yoga", if (allOneSide) "Active" else "None", allOneSide, if (allOneSide) "All seven classical planets rest on one side of the Rahu-Ketu axis, intensifying karmic focus." else "Balanced planetary spread across the nodal axis.", "Monday Shiva abhishekam and steady grounding meditation."),
            DoshaResult("Shani Sade Sati (Live)", if (sadeSati) "Active" else "None", sadeSati, if (sadeSati) "Transit Saturn is moving near your natal Moon, inviting maturity, patience, and karmic clearing." else "Transit Saturn is currently outside your 12th/1st/2nd Moon houses.", "Offer mustard oil lamp on Saturdays and serve elders kindly."),
            DoshaResult("Grahan Dosha", if (grahan) "Mild" else "None", grahan, if (grahan) "Luminary shares a sign with Rahu or Ketu, calling for clarity around self-trust and emotions." else "Sun and Moon are free from nodal conjunction.", "Morning Surya Arghya water offering and journaling."),
            DoshaResult("Pitra Dosha", if (pitra) "Mild" else "None", pitra, if (pitra) "9th house solar-nodal or Saturn link asks to honor ancestral roots with gratitude." else "No strong ancestral strain flagged on the 9th house.", "Offer water to ancestors on Amavasya and support education."),
            DoshaResult("Kemadruma Yoga", if (kemadruma) "Mild" else "None", kemadruma, if (kemadruma) "Quiet flanking houses around Moon invite self-reliance and conscious emotional support." else "Moon receives flanking planetary warmth.", "Wear Silver/Pearl only if suitable; nourish daily routine.")
        )
    }

    private fun computeShadbala(planets: List<PlanetPosition>): Map<String, Int> {
        val map = linkedMapOf<String, Int>()
        for (p in planets.filter { it.name !in listOf("Rahu", "Ketu") }) {
            var score = 58
            score += when (p.dignity) {
                "Exalted" -> 28
                "Own Sign" -> 22
                "Friendly" -> 12
                "Debilitated" -> -16
                "Challenging" -> -8
                else -> 4
            }
            if (p.house in setOf(1, 4, 7, 10)) score += 9
            if (p.house in setOf(5, 9)) score += 7
            if (p.retrograde) score += 6
            if (p.combust) score -= 12
            map[p.name] = score.coerceIn(28, 98)
        }
        return map
    }

    private fun computeSarvashtakavarga(planets: List<PlanetPosition>, lagnaSign: Int): List<Int> {
        val bins = IntArray(12) { 24 }
        for (p in planets) {
            val h = ((p.signIndex - lagnaSign + 12) % 12)
            bins[h] += if (p.name in listOf("Jupiter", "Venus", "Mercury", "Moon")) 3 else 2
            bins[(h + 4) % 12] += 1
            bins[(h + 6) % 12] += 1
            bins[(h + 10) % 12] += 1
        }
        return bins.map { it.coerceIn(18, 42) }
    }

    fun currentJd(): Double {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        val ut = cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60.0 + cal.get(Calendar.SECOND) / 3600.0
        return julianDay(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH), ut)
    }

    fun computePanchangNow(): PanchangInfo {
        val cal = Calendar.getInstance()
        val jd = currentJd()
        val transits = computePositionsAtJd(jd, "Lahiri", 0)
        val sun = transits.first { it.name == "Sun" }
        val moon = transits.first { it.name == "Moon" }
        val elong = norm360(moon.siderealLon - sun.siderealLon)
        val tithiIdx = (elong / 12.0).toInt().coerceIn(0, 29)
        val paksha = if (tithiIdx < 15) "Shukla Paksha" else "Krishna Paksha"
        val tithiName = AstroConstants.TITHI_NAMES[tithiIdx]
        val yogaIdx = (norm360(sun.siderealLon + moon.siderealLon) / (360.0 / 27.0)).toInt().coerceIn(0, 26)
        val karanaIdx = ((elong / 6.0).toInt()) % 7
        val illum = (1.0 - cosD(elong)) / 2.0
        val moonAge = (elong / 360.0) * 29.53059
        val phaseName = when {
            moonAge < 1.8 || moonAge > 27.7 -> "New Moon (Amavasya)"
            moonAge < 6.4 -> "Waxing Crescent"
            moonAge < 8.4 -> "First Quarter"
            moonAge < 13.7 -> "Waxing Gibbous"
            moonAge < 15.8 -> "Full Moon (Purnima)"
            moonAge < 21.1 -> "Waning Gibbous"
            moonAge < 23.1 -> "Last Quarter"
            else -> "Waning Crescent"
        }

        val dow = cal.get(Calendar.DAY_OF_WEEK) // 1 Sun .. 7 Sat
        val varaPairs = listOf(
            "Ravivara (Sun)" to "Sun",
            "Somavara (Mon)" to "Moon",
            "Mangalavara (Tue)" to "Mars",
            "Budhavara (Wed)" to "Mercury",
            "Guruvara (Thu)" to "Jupiter",
            "Shukravara (Fri)" to "Venus",
            "Shanivara (Sat)" to "Saturn"
        )
        val (vara, varaLord) = varaPairs[(dow - 1).coerceIn(0, 6)]
        val rahuMap = listOf(
            "4:30 PM – 6:00 PM", "7:30 AM – 9:00 AM", "3:00 PM – 4:30 PM",
            "12:00 PM – 1:30 PM", "1:30 PM – 3:00 PM", "10:30 AM – 12:00 PM", "9:00 AM – 10:30 AM"
        )
        val yamaMap = listOf(
            "12:00 PM – 1:30 PM", "10:30 AM – 12:00 PM", "9:00 AM – 10:30 AM",
            "7:30 AM – 9:00 AM", "6:00 AM – 7:30 AM", "3:00 PM – 4:30 PM", "1:30 PM – 3:00 PM"
        )
        val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        val dateLabel = "${monthNames[cal.get(Calendar.MONTH)]} ${cal.get(Calendar.DAY_OF_MONTH)}, ${cal.get(Calendar.YEAR)}"

        return PanchangInfo(
            dateLabel = dateLabel,
            vara = vara,
            varaLord = varaLord,
            tithiName = tithiName,
            paksha = paksha,
            tithiIndex = tithiIdx + 1,
            nakshatraName = moon.nakshatraName,
            nakshatraLord = moon.nakshatraLord,
            yogaName = AstroConstants.NITYA_YOGAS[yogaIdx],
            karanaName = AstroConstants.KARANA_NAMES[karanaIdx],
            moonPhaseName = phaseName,
            moonIllumination = illum,
            moonAgeDays = moonAge,
            rahuKaal = rahuMap[(dow - 1).coerceIn(0, 6)],
            yamagandam = yamaMap[(dow - 1).coerceIn(0, 6)],
            abhijitMuhurta = "11:52 AM – 12:40 PM",
            transitPlanets = transits
        )
    }

    fun computeUpcomingCosmicEvents(): List<CosmicEvent> {
        val baseJd = currentJd()
        val nowMs = System.currentTimeMillis()
        val events = mutableListOf<CosmicEvent>()
        val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        var prev = computePositionsAtJd(baseJd, "Lahiri", 0).associateBy { it.name }
        var idCounter = 1

        for (dayOffset in 1..90) {
            val jd = baseJd + dayOffset
            val currList = computePositionsAtJd(jd, "Lahiri", 0)
            val curr = currList.associateBy { it.name }
            val cal = Calendar.getInstance().apply { timeInMillis = nowMs + dayOffset * 86_400_000L }
            val label = "${monthNames[cal.get(Calendar.MONTH)]} ${cal.get(Calendar.DAY_OF_MONTH)}"

            // Moon phase full / new moons
            val pElong = norm360(prev.getValue("Moon").siderealLon - prev.getValue("Sun").siderealLon)
            val cElong = norm360(curr.getValue("Moon").siderealLon - curr.getValue("Sun").siderealLon)
            if (pElong < 180.0 && cElong >= 180.0) {
                val mSign = curr.getValue("Moon").signName
                events.add(CosmicEvent(idCounter++, "Full Moon (Purnima) in $mSign", "Moon Phase", label, dayOffset, cal.timeInMillis, "$mSign & opposite axis", "Peak emotional illumination and gratitude ritual timing."))
            }
            if (pElong > 300.0 && cElong < 60.0) {
                val sSign = curr.getValue("Sun").signName
                events.add(CosmicEvent(idCounter++, "New Moon (Amavasya) in $sSign", "Moon Phase", label, dayOffset, cal.timeInMillis, "$sSign & all water signs", "Quiet reset for setting new intentions and honoring roots."))
            }

            // Planetary ingresses & retrogrades
            for (pName in listOf("Sun", "Mars", "Mercury", "Jupiter", "Venus", "Saturn")) {
                val oldP = prev.getValue(pName)
                val newP = curr.getValue(pName)
                if (oldP.signIndex != newP.signIndex) {
                    val eventTitle = if (pName == "Sun") "${newP.signSanskrit} Sankranti (Sun in ${newP.signName})" else "$pName enters ${newP.signName}"
                    events.add(CosmicEvent(idCounter++, eventTitle, "Transit", label, dayOffset, cal.timeInMillis, "${newP.signName} & ${oldP.signName}", "Significant Gochar shift reshaping themes of ${newP.signName}."))
                }
                if (!oldP.retrograde && newP.retrograde) {
                    events.add(CosmicEvent(idCounter++, "$pName turns Retrograde (Vakri)", "Retrograde", label, dayOffset, cal.timeInMillis, "All signs (focus: ${newP.signName})", "Review, refine, and pause hasty commitments under $pName."))
                }
                if (oldP.retrograde && !newP.retrograde) {
                    events.add(CosmicEvent(idCounter++, "$pName turns Direct (Margi)", "Retrograde", label, dayOffset, cal.timeInMillis, "All signs (focus: ${newP.signName})", "Momentum clears and stalled decisions move smoothly forward."))
                }
            }
            prev = curr
            if (events.size >= 16) break
        }
        return events.sortedBy { it.daysAway }.take(12)
    }

    fun computeAshtakoota(signAIndex: Int, signBIndex: Int): AshtakootaResult {
        val signA = AstroConstants.RASHIS[signAIndex.coerceIn(0, 11)]
        val signB = AstroConstants.RASHIS[signBIndex.coerceIn(0, 11)]
        val diff = (signBIndex - signAIndex + 12) % 12
        val symDiff = minOf(diff, 12 - diff)

        val varna = if (signA.element == signB.element || symDiff in setOf(0, 2, 4)) 1.0 else 0.5
        val vashya = when {
            signA.element == signB.element -> 2.0
            symDiff in setOf(2, 4) -> 1.5
            symDiff == 5 -> 0.5
            else -> 1.0
        }
        val tara = when (symDiff) { 0, 2, 4 -> 3.0; 1, 3 -> 2.0; else -> 1.5 }
        val yoni = when {
            signA.index == signB.index -> 4.0
            signA.element == signB.element -> 3.5
            symDiff in setOf(2, 4) -> 3.0
            symDiff == 6 -> 2.0
            else -> 2.5
        }
        val maitri = when {
            signA.lord == signB.lord -> 5.0
            AstroConstants.GRAHAS[signA.lord]?.friendship?.get(signB.lord) == 1 -> 4.5
            AstroConstants.GRAHAS[signA.lord]?.friendship?.get(signB.lord) == -1 -> 2.0
            else -> 3.5
        }
        val gana = when {
            signA.modality == signB.modality -> 6.0
            symDiff in setOf(2, 4, 6) -> 5.0
            else -> 3.0
        }
        val bhakoot = when (symDiff) {
            0, 2, 3, 4 -> 7.0
            6 -> 5.0
            5 -> 2.0
            else -> 4.0
        }
        val nadi = if (diff == 0 || diff == 5) 4.0 else 8.0

        val kootas = listOf(
            GunaKootaScore("Varna (Work & Ego)", varna, 1.0, "Spiritual temperament match"),
            GunaKootaScore("Vashya (Mutual Pull)", vashya, 2.0, "Natural magnetism & harmony"),
            GunaKootaScore("Tara (Destiny)", tara, 3.0, "Health & luck resonance"),
            GunaKootaScore("Yoni (Intimacy)", yoni, 4.0, "Physical & tender instinct"),
            GunaKootaScore("Graha Maitri (Mind)", maitri, 5.0, "Friendship between sign lords"),
            GunaKootaScore("Gana (Temperament)", gana, 6.0, "Emotional rhythm & lifestyle"),
            GunaKootaScore("Bhakoot (Prosperity)", bhakoot, 7.0, "Family growth & wealth flow"),
            GunaKootaScore("Nadi (Vitality)", nadi, 8.0, "Long-term energy & balance")
        )
        val total = kootas.sumOf { it.earned }.roundToInt().coerceIn(0, 36)
        val verdict = when {
            total >= 28 -> "Uttam (Radiant Harmony)"
            total >= 21 -> "Madhyam (Strong Match)"
            total >= 18 -> "Shubha (Workable & Caring)"
            else -> "Requires Conscious Care"
        }
        return AshtakootaResult(signA.english, signB.english, total, verdict, kootas)
    }

    private fun reduceDigit(n: Int): Int {
        var v = abs(n)
        while (v > 9) {
            v = v.toString().sumOf { it - '0' }
        }
        return if (v == 0) 9 else v
    }

    fun computeNumerology(name: String, year: Int, month: Int, day: Int): NumerologyProfile {
        val mulank = reduceDigit(day)
        val bhagyank = reduceDigit(year + month + day)
        val lifePath = reduceDigit(reduceDigit(year) + reduceDigit(month) + reduceDigit(day))

        val pythagorean = mapOf(
            'A' to 1, 'J' to 1, 'S' to 1, 'B' to 2, 'K' to 2, 'T' to 2,
            'C' to 3, 'L' to 3, 'U' to 3, 'D' to 4, 'M' to 4, 'V' to 4,
            'E' to 5, 'N' to 5, 'W' to 5, 'F' to 6, 'O' to 6, 'X' to 6,
            'G' to 7, 'P' to 7, 'Y' to 7, 'H' to 8, 'Q' to 8, 'Z' to 8, 'I' to 9, 'R' to 9
        )
        val chaldean = mapOf(
            'A' to 1, 'I' to 1, 'J' to 1, 'Q' to 1, 'Y' to 1,
            'B' to 2, 'K' to 2, 'R' to 2,
            'C' to 3, 'G' to 3, 'L' to 3, 'S' to 3,
            'D' to 4, 'M' to 4, 'T' to 4,
            'E' to 5, 'H' to 5, 'N' to 5, 'X' to 5,
            'U' to 6, 'V' to 6, 'W' to 6,
            'O' to 7, 'Z' to 7,
            'F' to 8, 'P' to 8
        )
        val upper = name.uppercase(Locale.US)
        val expr = reduceDigit(upper.sumOf { pythagorean[it] ?: 0 })
        val chald = reduceDigit(upper.sumOf { chaldean[it] ?: 0 })

        val loShu = mutableMapOf<Int, Int>()
        val digits = String.format(Locale.US, "%02d%02d%04d", day, month, year)
        for (c in digits) {
            val d = c - '0'
            if (d in 1..9) loShu[d] = (loShu[d] ?: 0) + 1
        }
        val planetByNum = mapOf(
            1 to ("Sun" to "Sunday"), 2 to ("Moon" to "Monday"), 3 to ("Jupiter" to "Thursday"),
            4 to ("Rahu" to "Saturday"), 5 to ("Mercury" to "Wednesday"), 6 to ("Venus" to "Friday"),
            7 to ("Ketu" to "Tuesday"), 8 to ("Saturn" to "Saturday"), 9 to ("Mars" to "Tuesday")
        )
        val (ruling, dayName) = planetByNum[lifePath] ?: ("Jupiter" to "Thursday")
        return NumerologyProfile(lifePath, mulank, bhagyank, expr, chald, loShu, dayName, ruling)
    }
}
