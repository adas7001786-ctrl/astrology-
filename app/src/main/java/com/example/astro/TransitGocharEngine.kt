package com.example.astro

import java.util.Calendar
import java.util.Locale

enum class TransitReference(val label: String, val shortLabel: String) {
    LAGNA("Lagna Sign", "Lagna"),
    MOON("Moon Sign", "Moon")
}

enum class TransitFavorability(val label: String) {
    FAVORABLE("Favorable"),
    MIXED("Balanced"),
    CAUTION("Watchful")
}

data class TransitPlanetAnalysis(
    val planet: PlanetPosition,
    val houseFromLagna: Int,
    val houseFromMoon: Int,
    val isShubhaFromMoon: Boolean,
    val isShubhaFromLagna: Boolean,
    val vedhaBlockedBy: String?, // e.g., "Saturn in H12" or null
    val favorabilityFromMoon: TransitFavorability,
    val favorabilityFromLagna: TransitFavorability,
    val lagnaHeadline: String,
    val lagnaRealLifeEffect: String,
    val moonHeadline: String,
    val moonRealLifeEffect: String,
    val lifeAreaTag: String,
    val howItManifests: String,
    val practicalAdvice: String,
    val gurujiPrompt: String
) {
    fun houseFor(ref: TransitReference): Int =
        if (ref == TransitReference.LAGNA) houseFromLagna else houseFromMoon

    fun favorabilityFor(ref: TransitReference): TransitFavorability =
        if (ref == TransitReference.LAGNA) favorabilityFromLagna else favorabilityFromMoon

    fun headlineFor(ref: TransitReference): String =
        if (ref == TransitReference.LAGNA) lagnaHeadline else moonHeadline

    fun realLifeEffectFor(ref: TransitReference): String =
        if (ref == TransitReference.LAGNA) lagnaRealLifeEffect else moonRealLifeEffect
}

data class TransitHouseReport(
    val reference: TransitReference,
    val referenceSignIndex: Int,
    val house: Int,
    val signIndex: Int,
    val signName: String,
    val signSanskrit: String,
    val houseTheme: String,
    val houseSanskrit: String,
    val occupants: List<TransitPlanetAnalysis>,
    val aspectedBy: List<String>, // e.g. "Jupiter (5th)"
    val isDoubleTransitActive: Boolean,
    val savBindus: Int?,
    val combinedSummary: String,
    val gurujiPrompt: String
)

data class TransitIngressEvent(
    val id: Int,
    val planetName: String,
    val fromSignIndex: Int,
    val toSignIndex: Int,
    val fromSignName: String,
    val toSignName: String,
    val toSignSanskrit: String,
    val houseFromLagna: Int,
    val houseFromMoon: Int,
    val dateLabel: String,
    val daysAway: Int,
    val timestampMs: Long,
    val isMajorSlowPlanet: Boolean,
    val favorabilityFromMoon: TransitFavorability,
    val headline: String,
    val notificationBody: String
)

data class TransitOverview(
    val dateLabel: String,
    val lagnaSignIndex: Int,
    val moonSignIndex: Int,
    val lagnaSignName: String,
    val moonSignName: String,
    val planets: List<TransitPlanetAnalysis>,
    val doubleTransitHousesFromLagna: Set<Int>,
    val doubleTransitHousesFromMoon: Set<Int>,
    val sadeSatiPhase: String?, // e.g., "Peak Phase (2nd Stage — H1 from Moon)"
    val dhaiyaStatus: String?,   // e.g., "Kantaka Shani (H4 from Moon)"
    val guruBalaActive: Boolean,
    val guruBalaNote: String,
    val upcomingIngresses: List<TransitIngressEvent>
) {
    fun houseMapFor(ref: TransitReference): Map<Int, List<String>> {
        val m = mutableMapOf<Int, MutableList<String>>()
        for (item in planets) {
            val h = item.houseFor(ref)
            val base = item.planet.code
            val code = if (item.planet.retrograde && item.planet.name !in listOf("Rahu", "Ketu")) "$base*" else base
            m.getOrPut(h) { mutableListOf() }.add(code)
        }
        return m
    }

    fun southSignMap(): Map<Int, List<String>> {
        val m = mutableMapOf<Int, MutableList<String>>()
        for (item in planets) {
            val base = item.planet.code
            val code = if (item.planet.retrograde && item.planet.name !in listOf("Rahu", "Ketu")) "$base*" else base
            m.getOrPut(item.planet.signIndex) { mutableListOf() }.add(code)
        }
        return m
    }
}

object TransitGocharEngine {

    private val HOUSE_THEMES = listOf(
        "Self, Health & Vitality" to "Tanu Bhava",
        "Wealth, Family & Speech" to "Dhana Bhava",
        "Courage, Siblings & Skills" to "Sahaja Bhava",
        "Home, Mother & Peace" to "Sukha Bhava",
        "Love, Intellect & Children" to "Putra Bhava",
        "Routine, Work & Health" to "Ari Bhava",
        "Marriage, Partner & Trade" to "Yuvati Bhava",
        "Transformation & Hidden Gains" to "Randhra Bhava",
        "Luck, Dharma & Long Travel" to "Dharma Bhava",
        "Career, Status & Karma" to "Karma Bhava",
        "Income, Gains & Network" to "Labha Bhava",
        "Expenses, Foreign & Rest" to "Vyaya Bhava"
    )

    // Classical auspicious Gochar houses counted from natal Moon (Phaladeepika Ch. 26)
    private val SHUBHA_FROM_MOON: Map<String, Set<Int>> = mapOf(
        "Sun" to setOf(3, 6, 10, 11),
        "Moon" to setOf(1, 3, 6, 7, 10, 11),
        "Mars" to setOf(3, 6, 11),
        "Mercury" to setOf(2, 4, 6, 8, 10, 11),
        "Jupiter" to setOf(2, 5, 7, 9, 11),
        "Venus" to setOf(1, 2, 3, 4, 5, 8, 9, 11, 12),
        "Saturn" to setOf(3, 6, 11),
        "Rahu" to setOf(3, 6, 11),
        "Ketu" to setOf(3, 6, 11)
    )

    // Houses generally supportive from Lagna (functional growth, gains, trikona, kendra, upachaya)
    private val FAVORABLE_FROM_LAGNA: Map<String, Set<Int>> = mapOf(
        "Sun" to setOf(1, 3, 6, 9, 10, 11),
        "Moon" to setOf(1, 2, 4, 5, 7, 9, 10, 11),
        "Mars" to setOf(3, 6, 10, 11),
        "Mercury" to setOf(1, 2, 4, 5, 9, 10, 11),
        "Jupiter" to setOf(1, 2, 4, 5, 7, 9, 10, 11),
        "Venus" to setOf(1, 2, 4, 5, 7, 9, 10, 11),
        "Saturn" to setOf(3, 6, 10, 11),
        "Rahu" to setOf(3, 6, 10, 11),
        "Ketu" to setOf(3, 6, 9, 11, 12)
    )

    // Classical Vedha pairs: (shubhaHouse -> obstructingHouse)
    private val VEDHA_PAIRS: Map<String, Map<Int, Int>> = mapOf(
        "Sun" to mapOf(3 to 9, 6 to 12, 10 to 4, 11 to 5),
        "Moon" to mapOf(1 to 5, 3 to 9, 6 to 12, 7 to 2, 10 to 4, 11 to 8),
        "Mars" to mapOf(3 to 12, 6 to 9, 11 to 5),
        "Mercury" to mapOf(2 to 5, 4 to 3, 6 to 9, 8 to 1, 10 to 8, 11 to 12),
        "Jupiter" to mapOf(2 to 12, 5 to 4, 7 to 3, 9 to 10, 11 to 8),
        "Venus" to mapOf(1 to 8, 2 to 7, 3 to 1, 4 to 10, 5 to 9, 8 to 5, 9 to 11, 11 to 6, 12 to 3),
        "Saturn" to mapOf(3 to 12, 6 to 9, 11 to 5),
        "Rahu" to mapOf(3 to 12, 6 to 9, 11 to 5),
        "Ketu" to mapOf(3 to 12, 6 to 9, 11 to 5)
    )

    // Exceptions where Vedha does not apply classically (father-son pairs)
    private fun isVedhaException(planet: String, blocker: String): Boolean =
        (planet == "Sun" && blocker == "Saturn") ||
            (planet == "Saturn" && blocker == "Sun") ||
            (planet == "Moon" && blocker == "Mercury") ||
            (planet == "Mercury" && blocker == "Moon")

    fun computeTransitOverview(kundali: ComputedKundali): TransitOverview {
        val panchang = VedicEphemeris.computePanchangNow()
        val lagnaSign = kundali.ascendantSign
        val moonSign = kundali.moonSignIndex
        val livePlanets = panchang.transitPlanets

        val moonHouseMap = livePlanets.associate { p ->
            p.name to (((p.signIndex - moonSign + 12) % 12) + 1)
        }
        val lagnaHouseMap = livePlanets.associate { p ->
            p.name to (((p.signIndex - lagnaSign + 12) % 12) + 1)
        }

        // Compute Double Transit activation (houses both Saturn & Jupiter occupy or aspect)
        val satTransit = livePlanets.first { it.name == "Saturn" }
        val jupTransit = livePlanets.first { it.name == "Jupiter" }

        val satLagna = satTransit.copy(house = lagnaHouseMap.getValue("Saturn"))
        val jupLagna = jupTransit.copy(house = lagnaHouseMap.getValue("Jupiter"))
        val satLagnaReach = VedicEphemeris.aspectedHouses(satLagna) + satLagna.house
        val jupLagnaReach = VedicEphemeris.aspectedHouses(jupLagna) + jupLagna.house
        val doubleLagna = satLagnaReach.intersect(jupLagnaReach)

        val satMoon = satTransit.copy(house = moonHouseMap.getValue("Saturn"))
        val jupMoon = jupTransit.copy(house = moonHouseMap.getValue("Jupiter"))
        val satMoonReach = VedicEphemeris.aspectedHouses(satMoon) + satMoon.house
        val jupMoonReach = VedicEphemeris.aspectedHouses(jupMoon) + jupMoon.house
        val doubleMoon = satMoonReach.intersect(jupMoonReach)

        // Sade Sati / Dhaiya / Guru Bala
        val satHFromMoon = moonHouseMap.getValue("Saturn")
        val sadeSatiPhase = when (satHFromMoon) {
            12 -> "Rising Phase (Udaya) · 1st Stage (H12 from Moon)"
            1 -> "Peak Phase (Shikhara) · 2nd Stage (H1 from Moon)"
            2 -> "Setting Phase (Astam) · 3rd Stage (H2 from Moon)"
            else -> null
        }
        val dhaiyaStatus = when (satHFromMoon) {
            4 -> "Kantaka Shani / Dhaiya (H4 from Moon)"
            8 -> "Ashtama Shani / Dhaiya (H8 from Moon)"
            else -> null
        }
        val jupHFromMoon = moonHouseMap.getValue("Jupiter")
        val guruBalaActive = jupHFromMoon in setOf(2, 5, 7, 9, 11)
        val guruBalaNote = if (guruBalaActive) {
            "Jupiter in H$jupHFromMoon from Moon gives strong Guru Bala — auspicious for growth, marriage talks, education, and divine protection."
        } else {
            "Jupiter in H$jupHFromMoon from Moon asks for patience and steady effort; inner wisdom deepens before outward reward."
        }

        val analyses = livePlanets.map { p ->
            val hLagna = lagnaHouseMap.getValue(p.name)
            val hMoon = moonHouseMap.getValue(p.name)
            val shubhaMoon = hMoon in (SHUBHA_FROM_MOON[p.name] ?: emptySet())
            val shubhaLagna = hLagna in (FAVORABLE_FROM_LAGNA[p.name] ?: emptySet())

            val vedhaHouse = if (shubhaMoon) VEDHA_PAIRS[p.name]?.get(hMoon) else null
            val blocker = if (vedhaHouse != null) {
                livePlanets.firstOrNull { other ->
                    other.name != p.name &&
                        moonHouseMap[other.name] == vedhaHouse &&
                        !isVedhaException(p.name, other.name)
                }?.let { "${it.name} in H$vedhaHouse" }
            } else null

            val favMoon = when {
                shubhaMoon && blocker == null -> TransitFavorability.FAVORABLE
                shubhaMoon && blocker != null -> TransitFavorability.MIXED
                p.name in listOf("Jupiter", "Venus", "Mercury") && hMoon in setOf(1, 4, 10) -> TransitFavorability.MIXED
                else -> TransitFavorability.CAUTION
            }
            val favLagna = when {
                shubhaLagna && p.dignity != "Debilitated" -> TransitFavorability.FAVORABLE
                shubhaLagna || hLagna in setOf(1, 4, 7, 10) -> TransitFavorability.MIXED
                else -> TransitFavorability.CAUTION
            }

            val (lagnaHead, lagnaEffect) = lagnaInterpretation(p, hLagna)
            val (moonHead, moonEffect) = moonInterpretation(p, hMoon, blocker)
            val advice = transitAdvice(p, hLagna, hMoon, favMoon)
            val prompt = "Explain my live ${p.name} transit in ${p.signName} (${p.formattedDegree()}, ${p.nakshatraName}) — it is in House $hLagna from my ${kundali.lagnaName} Lagna and House $hMoon from my ${kundali.moonSignName} Moon${if (blocker != null) " (Vedha by $blocker)" else ""}. What exact real-life results will it give me and what should I do?"

            TransitPlanetAnalysis(
                planet = p,
                houseFromLagna = hLagna,
                houseFromMoon = hMoon,
                isShubhaFromMoon = shubhaMoon,
                isShubhaFromLagna = shubhaLagna,
                vedhaBlockedBy = blocker,
                favorabilityFromMoon = favMoon,
                favorabilityFromLagna = favLagna,
                lagnaHeadline = lagnaHead,
                lagnaRealLifeEffect = lagnaEffect,
                moonHeadline = moonHead,
                moonRealLifeEffect = moonEffect,
                lifeAreaTag = HOUSE_THEMES[hLagna - 1].first,
                howItManifests = manifestStyle(p, hLagna, hMoon),
                practicalAdvice = advice,
                gurujiPrompt = prompt
            )
        }

        val upcoming = computeUpcomingIngresses(lagnaSign, moonSign)

        return TransitOverview(
            dateLabel = panchang.dateLabel,
            lagnaSignIndex = lagnaSign,
            moonSignIndex = moonSign,
            lagnaSignName = kundali.lagnaName,
            moonSignName = kundali.moonSignName,
            planets = analyses,
            doubleTransitHousesFromLagna = doubleLagna,
            doubleTransitHousesFromMoon = doubleMoon,
            sadeSatiPhase = sadeSatiPhase,
            dhaiyaStatus = dhaiyaStatus,
            guruBalaActive = guruBalaActive,
            guruBalaNote = guruBalaNote,
            upcomingIngresses = upcoming
        )
    }

    fun buildTransitHouseReport(
        overview: TransitOverview,
        kundali: ComputedKundali,
        ref: TransitReference,
        house: Int
    ): TransitHouseReport {
        val h = house.coerceIn(1, 12)
        val refSign = if (ref == TransitReference.LAGNA) overview.lagnaSignIndex else overview.moonSignIndex
        val signIdx = (refSign + h - 1) % 12
        val rashi = AstroConstants.RASHIS[signIdx]
        val (theme, sanskrit) = HOUSE_THEMES[h - 1]
        val occupants = overview.planets.filter { it.houseFor(ref) == h }

        val aspects = overview.planets.mapNotNull { item ->
            val pHouse = item.houseFor(ref)
            val offsets = when (item.planet.name) {
                "Mars" -> listOf(4, 7, 8)
                "Jupiter", "Rahu", "Ketu" -> listOf(5, 7, 9)
                "Saturn" -> listOf(3, 7, 10)
                else -> listOf(7)
            }
            val matched = offsets.firstOrNull { offset -> ((pHouse - 1 + offset - 1) % 12) + 1 == h }
            matched?.let { "${item.planet.name} (${it}th)" }
        }

        val doubleActive = if (ref == TransitReference.LAGNA) {
            h in overview.doubleTransitHousesFromLagna
        } else {
            h in overview.doubleTransitHousesFromMoon
        }
        val sav = if (ref == TransitReference.LAGNA) {
            kundali.ashtakavargaByHouse.getOrNull(h - 1)
        } else null

        val summary = buildString {
            if (occupants.isEmpty()) {
                append("No transiting planet is currently sitting in H$h ($theme) from your ${ref.label}. ")
                if (aspects.isNotEmpty()) {
                    append("However, transit aspect(s) from ${aspects.joinToString(", ")} are quietly activating this house in daily life. ")
                } else {
                    append("This house remains calm right now — results flow mainly from your natal Dasha and house lord placement.")
                }
            } else {
                append("${occupants.joinToString(" + ") { it.planet.name }} transiting H$h from your ${ref.label} directly activates $theme. ")
                append(occupants.first().realLifeEffectFor(ref))
            }
            if (doubleActive) {
                append(" ★ Saturn-Jupiter Double Transit is active on this house — major real-life events here tend to materialize now.")
            }
        }

        val prompt = "Analyze transit House $h (${rashi.english} — $theme) counted from my ${ref.label} (${AstroConstants.RASHIS[refSign].english}). Transiting occupants: ${occupants.map { it.planet.name }.ifEmpty { listOf("None") }.joinToString(", ")}. Aspects: ${aspects.ifEmpty { listOf("None") }.joinToString(", ")}. What real-life results should I expect right now?"

        return TransitHouseReport(
            reference = ref,
            referenceSignIndex = refSign,
            house = h,
            signIndex = signIdx,
            signName = rashi.english,
            signSanskrit = rashi.sanskrit,
            houseTheme = theme,
            houseSanskrit = sanskrit,
            occupants = occupants,
            aspectedBy = aspects,
            isDoubleTransitActive = doubleActive,
            savBindus = sav,
            combinedSummary = summary,
            gurujiPrompt = prompt
        )
    }

    /**
     * Computes exact upcoming planetary sign transits (Gochar / Rashi Parivartan)
     * across fast & slow planets with personalized Lagna & Moon house impact.
     */
    fun computeUpcomingIngresses(lagnaSign: Int, moonSign: Int): List<TransitIngressEvent> {
        val baseJd = VedicEphemeris.currentJd()
        val nowMs = System.currentTimeMillis()
        val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        val results = mutableListOf<TransitIngressEvent>()
        var prev = VedicEphemeris.computePositionsAtJd(baseJd, "Lahiri", lagnaSign).associateBy { it.name }
        var idCounter = 500
        val foundSlow = mutableSetOf<String>()

        // Day-by-day scan for next 120 days (captures Moon, Sun, Mercury, Venus, Mars & any imminent slow shift)
        for (dayOffset in 1..120) {
            val jd = baseJd + dayOffset
            val curr = VedicEphemeris.computePositionsAtJd(jd, "Lahiri", lagnaSign).associateBy { it.name }
            val cal = Calendar.getInstance().apply { timeInMillis = nowMs + dayOffset * 86_400_000L }
            val dateLabel = "${monthNames[cal.get(Calendar.MONTH)]} ${cal.get(Calendar.DAY_OF_MONTH)}, ${cal.get(Calendar.YEAR)}"

            for (pName in listOf("Sun", "Mars", "Mercury", "Venus", "Jupiter", "Saturn", "Rahu", "Ketu", "Moon")) {
                // Keep only the next 1 Moon transit so the feed stays meaningful
                if (pName == "Moon" && dayOffset > 4) continue
                val oldP = prev.getValue(pName)
                val newP = curr.getValue(pName)
                if (oldP.signIndex != newP.signIndex) {
                    val hLagna = ((newP.signIndex - lagnaSign + 12) % 12) + 1
                    val hMoon = ((newP.signIndex - moonSign + 12) % 12) + 1
                    val isSlow = pName in setOf("Jupiter", "Saturn", "Rahu", "Ketu")
                    if (isSlow) foundSlow.add(pName)
                    val fav = if (hMoon in (SHUBHA_FROM_MOON[pName] ?: emptySet())) {
                        TransitFavorability.FAVORABLE
                    } else {
                        TransitFavorability.CAUTION
                    }
                    val headline = if (pName == "Sun") {
                        "${newP.signSanskrit} Sankranti · Sun → ${newP.signName}"
                    } else {
                        "$pName transits into ${newP.signName}"
                    }
                    val body = "Enters H$hLagna from your Lagna & H$hMoon from your Moon (${HOUSE_THEMES[hLagna - 1].first}). Tap to see real-life effects."
                    results.add(
                        TransitIngressEvent(
                            id = idCounter++,
                            planetName = pName,
                            fromSignIndex = oldP.signIndex,
                            toSignIndex = newP.signIndex,
                            fromSignName = oldP.signName,
                            toSignName = newP.signName,
                            toSignSanskrit = newP.signSanskrit,
                            houseFromLagna = hLagna,
                            houseFromMoon = hMoon,
                            dateLabel = dateLabel,
                            daysAway = dayOffset,
                            timestampMs = cal.timeInMillis,
                            isMajorSlowPlanet = isSlow,
                            favorabilityFromMoon = fav,
                            headline = headline,
                            notificationBody = body
                        )
                    )
                }
            }
            prev = curr
        }

        // Also check next major slow planet ingress (up to 480 days, weekly step) if missing
        val slowRemaining = listOf("Jupiter", "Saturn", "Rahu").filter { it !in foundSlow }
        if (slowRemaining.isNotEmpty()) {
            var slowPrev = VedicEphemeris.computePositionsAtJd(baseJd + 120, "Lahiri", lagnaSign).associateBy { it.name }
            var day = 127
            while (day <= 480 && slowRemaining.any { it !in foundSlow }) {
                val curr = VedicEphemeris.computePositionsAtJd(baseJd + day, "Lahiri", lagnaSign).associateBy { it.name }
                val cal = Calendar.getInstance().apply { timeInMillis = nowMs + day * 86_400_000L }
                val dateLabel = "${monthNames[cal.get(Calendar.MONTH)]} ${cal.get(Calendar.DAY_OF_MONTH)}, ${cal.get(Calendar.YEAR)}"
                for (pName in slowRemaining) {
                    if (pName in foundSlow) continue
                    val oldP = slowPrev.getValue(pName)
                    val newP = curr.getValue(pName)
                    if (oldP.signIndex != newP.signIndex) {
                        foundSlow.add(pName)
                        val hLagna = ((newP.signIndex - lagnaSign + 12) % 12) + 1
                        val hMoon = ((newP.signIndex - moonSign + 12) % 12) + 1
                        val fav = if (hMoon in (SHUBHA_FROM_MOON[pName] ?: emptySet())) {
                            TransitFavorability.FAVORABLE
                        } else {
                            TransitFavorability.CAUTION
                        }
                        results.add(
                            TransitIngressEvent(
                                id = idCounter++,
                                planetName = pName,
                                fromSignIndex = oldP.signIndex,
                                toSignIndex = newP.signIndex,
                                fromSignName = oldP.signName,
                                toSignName = newP.signName,
                                toSignSanskrit = newP.signSanskrit,
                                houseFromLagna = hLagna,
                                houseFromMoon = hMoon,
                                dateLabel = dateLabel,
                                daysAway = day,
                                timestampMs = cal.timeInMillis,
                                isMajorSlowPlanet = true,
                                favorabilityFromMoon = fav,
                                headline = "$pName major shift → ${newP.signName}",
                                notificationBody = "Long-term Gochar into H$hLagna (Lagna) & H$hMoon (Moon). Focus: ${HOUSE_THEMES[hLagna - 1].first}."
                            )
                        )
                    }
                }
                slowPrev = curr
                day += 7
            }
        }

        return results.sortedBy { it.daysAway }.distinctBy { "${it.planetName}_${it.toSignIndex}" }.take(14)
    }

    private fun lagnaInterpretation(p: PlanetPosition, house: Int): Pair<String, String> {
        val sign = p.signName
        val retroNote = if (p.retrograde && p.name !in listOf("Rahu", "Ketu")) " Because it is retrograde, results revisit older pending matters before settling." else ""
        val effect = when (p.name) {
            "Sun" -> when (house) {
                1 -> "Visibility & Vital Reset" to "Leadership energy rises and people notice your presence. Watch ego clashes, headaches, or heat-related fatigue.$retroNote"
                2 -> "Income & Direct Speech" to "Focus shifts to cashflow, family duties, and speaking boldly. Keep tone warm to avoid misunderstandings with elders."
                3 -> "Bold Initiative & Short Trips" to "Courage, confidence, and sibling/media activity surge. Great window to pitch ideas, sign short contracts, or launch a skill."
                4 -> "Home & Inner Restlessness" to "Attention turns to home repairs, property, or parents' wellbeing. Avoid work stress spilling onto family peace."
                5 -> "Creative Spotlight & Study" to "Sharp intellect and romantic clarity emerge; favorable for recognition in exams, creative projects, or leadership."
                6 -> "Victory Over Obstacles" to "One of Sun's best transits: stamina improves, rivals step back, pending work clears, and job routines stabilize."
                7 -> "Partnership Focus" to "Business partners or spouse take center stage. Compromise calmly instead of trying to dominate decisions."
                8 -> "Deep Research & Caution" to "Sudden bills, tax/insurance matters, or low energy can surface. Drive safely and avoid risky shortcuts."
                9 -> "Fortune, Mentors & Travel" to "Teachers, bosses, or father-figures matter more. Long travel, higher learning, or spiritual reflection feels rewarding."
                10 -> "Career Peak & Recognition" to "Prime time for promotions, authority, government/client respect, and taking visible ownership at work."
                11 -> "Gains & Influential Network" to "Strongest wealth-boosting solar month: bonuses, supportive friends, and long-awaited goals move toward completion."
                else -> "Rest, Expenses & Foreign Links" to "Sleep needs rise and unexpected spending appears. Great for behind-the-scenes planning, travel abroad, or retreat."
            }
            "Moon" -> when (house) {
                1 -> "Fresh Mood & Self-Care" to "Emotions stay sensitive and intuitive for the next ~2.25 days. Prioritize rest, appearance, and heart-led decisions."
                2 -> "Family Meals & Spending" to "Comfort food, family chats, and small financial choices color your mood. Save rather than impulse-buying."
                3 -> "Expressive & Restless Energy" to "Quick messages, short commutes, and creative curiosity flow easily. Great day to connect with friends or siblings."
                4 -> "Cozy Home Mood" to "Strong pull toward home, mother, and emotional security. Work from a calm space and honor quiet time."
                5 -> "Playful & Romantic Vibe" to "Heart feels expressive and inspired; good for art, dates, brainstorming, and joyful time with children."
                6 -> "Productive Clearing" to "Practical mood helps clear to-do lists, health checkups, and small conflicts efficiently."
                7 -> "Social & Partner Flow" to "Sweet window for dates, client meetings, and harmonious teamwork. People respond warmly to you."
                8 -> "Sensitive & Reflective" to "Minor mood swings or fatigue can appear; avoid heavy arguments, late nights, or high-risk choices."
                9 -> "Optimistic & Spiritual" to "Faith, gratitude, and big-picture thinking lift your spirits. Wonderful for prayer, learning, or trip planning."
                10 -> "Public Work Focus" to "Emotional satisfaction comes from progress at work and being appreciated by elders or managers."
                11 -> "Cheerful Gains & Friends" to "Good news, small financial inflows, or enjoyable gatherings bring easy smiles."
                else -> "Quiet Recharge & Dreams" to "Energy turns inward; expenses or vivid dreams rise. Sleep well and avoid over-committing socially."
            }
            "Mars" -> when (house) {
                1 -> "High Drive & Impatience" to "Physical energy and courage peak, making you decisive—but guard against anger, burns, or rushing.$retroNote"
                2 -> "Sharp Speech & Expenses" to "Money moves fast in and out; blunt words can spark family friction. Channel drive into earning, not arguing.$retroNote"
                3 -> "Unstoppable Courage" to "Classic winner transit: bold action, fitness, competitive exams, sales, and sibling support surge forward.$retroNote"
                4 -> "Property Action & Home Heat" to "Buying/renovating home or vehicle themes heat up. Keep patience with mother and household stress.$retroNote"
                5 -> "Passionate Ideas & Risk" to "Bold romance and competitive sports/coding energy grow. Avoid impulsive speculation or sharp words with loved ones.$retroNote"
                6 -> "Crushing Pending Battles" to "One of Mars's strongest houses: energy beats laziness, rivals lose steam, debts/tasks clear rapidly.$retroNote"
                7 -> "Sparks in Partnerships" to "Passion and impatience both rise with spouse or business partners. Channel heat into shared goals, not ego fights.$retroNote"
                8 -> "Sudden Shifts & Safety" to "Drive carefully and watch unexpected repairs or inflammation. Powerful for research, surgery recovery, or occult study.$retroNote"
                9 -> "Strong Convictions & Travel" to "Assertive drive pushes higher study, legal resolution, or adventure travel. Respect mentors' views calmly.$retroNote"
                10 -> "Ambitious Career Push" to "Career momentum accelerates; take bold leadership roles, apply for dream jobs, and deliver tough targets.$retroNote"
                11 -> "Big Wins & Rapid Gains" to "Excellent transit for financial leaps, project launches, networking wins, and achieving bold physical/career targets.$retroNote"
                else -> "Hidden Drain & Foreign Action" to "Behind-the-scenes expenses, disrupted sleep, or foreign-work pushes occur. Great for gym, therapy, or solo discipline.$retroNote"
            }
            "Mercury" -> when (house) {
                1 -> "Sharp Mind & Eloquence" to "Communication, learning, and charm sharpen. Ideal for interviews, writing, negotiation, and personal branding.$retroNote"
                2 -> "Smart Financial Talk" to "Great period for salary talks, invoicing, budgeting, and persuasive family discussions.$retroNote"
                3 -> "Busy Inbox & Learning" to "Calls, short trips, coding/writing sprints, and sibling conversations multiply rapidly.$retroNote"
                4 -> "Home Planning & Study" to "Property paperwork, remote work setup, and comfortable study routines flow smoothly.$retroNote"
                5 -> "Witty & Analytical Spark" to "Brilliant for exams, coding, investments analysis, clever banter, and creative storytelling.$retroNote"
                6 -> "Problem-Solving Mastery" to "Details jump right out — ideal for audits, clearing tickets, fixing health routines, and winning debates.$retroNote"
                7 -> "Deals & Dialogue" to "Clear agreements with spouse or clients become easier. Sign smart contracts and communicate needs openly.$retroNote"
                8 -> "Deep Investigation" to "Sharp eye for hidden clauses, taxes, psychology, and research data. Double-check fine print.$retroNote"
                9 -> "Publishing & Big Ideas" to "Higher learning, travel bookings, mentoring, and legal clarity open doors gracefully.$retroNote"
                10 -> "Strategic Career Moves" to "Presentations, meetings with leaders, and smart workflow upgrades boost professional reputation.$retroNote"
                11 -> "Profitable Networking" to "Fresh collaborations, online income ideas, and helpful friends deliver tangible gains.$retroNote"
                else -> "Quiet Research & Planning" to "Mind prefers solitude, journaling, foreign communication, or late-night creative ideas; watch misplaced items.$retroNote"
            }
            "Jupiter" -> when (house) {
                1 -> "Blessing, Growth & Wisdom" to "Confidence, optimism, protection, and fresh life chapters bloom. Great for health recovery, learning, and big commitments.$retroNote"
                2 -> "Wealth & Family Warmth" to "Major blessing for savings, salary rises, wise speech, and joyous family occasions or weddings.$retroNote"
                3 -> "Helpful Contacts & Skills" to "Teaching, writing, consulting, and short journeys expand your horizons through supportive peers.$retroNote"
                4 -> "Home Expansion & Peace" to "Buying/upgrading a home, vehicle, or emotional contentment receives divine grace.$retroNote"
                5 -> "Golden Creativity & Joy" to "One of Jupiter's best transits: love, childbirth/children, exams, wise investments, and spiritual clarity flourish.$retroNote"
                6 -> "Service Growth & Balance" to "Work duties grow and legal/health issues resolve with smart discipline. Watch sugar, weight, or over-promising.$retroNote"
                7 -> "Marriage & Partnership Grace" to "Prime window for marriage proposals, loyal alliances, business expansion, and public goodwill.$retroNote"
                8 -> "Hidden Grace & Research" to "Sudden support in crisis, inheritance/insurance settlement, or deep occult & spiritual breakthroughs emerge.$retroNote"
                9 -> "Peak Fortune (Bhagyodaya)" to "Luck, guru guidance, higher education, overseas travel, and dharmic purpose align beautifully.$retroNote"
                10 -> "Career Elevation & Respect" to "Status, promotions, leadership trust, and meaningful long-term career expansion accelerate.$retroNote"
                11 -> "Abundant Gains & Wishes" to "Classic wealth & fulfillment transit: income rises, mentors appear, and cherished ambitions materialize.$retroNote"
                else -> "Spiritual Retreat & Foreign" to "Foreign travel, charity, meditation, and peaceful healing deepen; big spending turns purposeful.$retroNote"
            }
            "Venus" -> when (house) {
                1 -> "Charm, Glow & Harmony" to "Magnetism, style, kindness, and romantic appeal shine. Wonderful for self-care, dates, and creative expression.$retroNote"
                2 -> "Luxury & Sweet Speech" to "Money comfort, lovely family moments, delicious meals, and persuasive grace bless this house.$retroNote"
                3 -> "Creative Flow & Flirting" to "Social messages, art, photography, short getaways, and affectionate sibling bonds feel lighter.$retroNote"
                4 -> "Beautiful Home Vibes" to "Strong urge to decorate home, buy comforts/vehicle, and relax with loved ones.$retroNote"
                5 -> "Romance & Artistic Bliss" to "One of Venus's happiest placements: love blossoms, creative joy peaks, and entertainment feels magical.$retroNote"
                6 -> "Polite Boundaries Needed" to "Small friction over comfort or office romance; keep health sweets balanced and treat coworkers warmly.$retroNote"
                7 -> "Love & Social Magnetism" to "Sweet harmony in marriage, joyful dating prospects, and profitable client relationships flourish.$retroNote"
                8 -> "Intimate Depth & Gifts" to "Partner finances, gifts, deep emotional bonding, or soothing wellness routines come into focus.$retroNote"
                9 -> "Romantic Travel & Grace" to "Long trips, cultural beauty, higher studies, and blessings from elders bring peaceful joy.$retroNote"
                10 -> "Public Appeal & Creative Win" to "Charm boosts workplace image; design, media, client-facing, and luxury-linked efforts thrive.$retroNote"
                11 -> "Joyful Gains & Friendships" to "Social invitations, bonuses, fulfilled wishes, and supportive female/creative friends shine brightly.$retroNote"
                else -> "Pleasure, Travel & Rest" to "Indulgent spending, dreamy romance, spa/rest retreats, or foreign comforts arrive effortlessly.$retroNote"
            }
            "Saturn" -> when (house) {
                1 -> "Karmic Maturity & Discipline" to "Life asks for serious structure, patience, and health discipline. Slow steady effort builds unshakeable self-respect.$retroNote"
                2 -> "Careful Wealth Building" to "Expenses feel tight at first, forcing wise budgeting and mature speech; long-term savings strengthen solidly.$retroNote"
                3 -> "Steady Effort Pays Big" to "Classic Saturn superpower: relentless consistency conquers competition, builds durable skills, and brings earned success.$retroNote"
                4 -> "Home & Career Duty Load" to "Heavy responsibility around property, parents, or moving home. Stay patient — foundations built now last decades.$retroNote"
                5 -> "Serious Creativity & Focus" to "Love and study demand maturity rather than shortcuts. Great for disciplined mastery, slower for risky bets.$retroNote"
                6 -> "Victory Through Grit" to "Top-tier Saturn transit: debts, rivals, and chronic slumps yield steadily to daily routine and hard work.$retroNote"
                7 -> "Committed Relationships" to "Marriage and business ties get tested for realism. Loyal partnerships deepen; shaky ones require honest boundaries.$retroNote"
                8 -> "Deep Restructuring" to "Old habits, fear, or shared-finance baggage get cleared systematically. Prioritize regular sleep and calm checkups.$retroNote"
                9 -> "Earned Wisdom & Duty" to "Luck arrives after honest perseverance rather than luck alone. Values mature and mentors test your patience.$retroNote"
                10 -> "Heavy Climb, High Throne" to "Workloads rise sharply, yet sustained integrity delivers lasting authority, career stability, and major respect.$retroNote"
                11 -> "Lasting Wealth & Gains" to "One of Saturn's finest transits: slow efforts compound into durable income, loyal circles, and solid milestones.$retroNote"
                else -> "Inner Clearing & Foreign" to "Energy retreats behind the scenes; unexpected duties, sleep shifts, or overseas relocation restructure your routine.$retroNote"
            }
            "Rahu" -> when (house) {
                1 -> "Bold Reinvention & Ambition" to "Intense hunger to stand out, upgrade your image, and break old molds. Stay grounded so illusions don't sway choices."
                2 -> "Unconventional Income" to "Sharp focus on modern income streams, bold speech, and wealth expansion; avoid risky financial promises."
                3 -> "Fearless Media & Tech Push" to "One of Rahu's strongest spots: viral reach, daring entrepreneurship, coding, and bold action thrive!"
                4 -> "Desire for Bigger Home" to "Restlessness at home pushes relocation, luxury upgrades, or remote/foreign living dreams."
                5 -> "Magnetic Passion & Tech" to "Strong creative obsession, intense romance, or AI/speculative curiosity. Verify facts before big financial bets."
                6 -> "Outsmarting All Odds" to "Classic Rahu powerhouse: breaks stubborn obstacles, wins competitive battles, and thrives in unconventional work."
                7 -> "Unusual Alliances" to "Attraction to different cultures, intense partnerships, or high-profile collaborations. Keep communication transparent."
                8 -> "Sudden Breakthroughs" to "Powerful for research, hidden tech, occult wisdom, and sudden transformations; protect peace and sleep."
                9 -> "Breaking Old Dogmas" to "Draw toward foreign cultures, modern philosophy, or unconventional mentors; honor core ethics."
                10 -> "Sky-High Career Ambition" to "Strong pull toward fame, tech leadership, foreign companies, or major status jumps — balance workaholism."
                11 -> "Massive Network & Gains" to "Prime Rahu transit for big income spikes, huge social reach, and ambitious goals clicking unexpectedly."
                else -> "Foreign Horizons & Surrender" to "Strong pull toward overseas travel, isolated deep focus, or late-night creativity; keep spending budgeted."
            }
            else -> when (house) { // Ketu
                1 -> "Spiritual Detachment" to "Less interest in shallow praise; deeper authenticity, intuition, and inner peace guide your identity."
                2 -> "Minimalist Values" to "Letting go of flashy spending and unnecessary words brings clarity around true family priorities."
                3 -> "Focused Skill Mastery" to "Strong spiritual courage and surgical focus on niche writing, research, or inner strength."
                4 -> "Seeking Inner Home" to "Outward comforts feel quieter as your soul craves peaceful solitude, simplicity, or ancestral reflection."
                5 -> "Intuitive Genius" to "Brilliant flashes of intuition and past-life insight; detachment in romance asks for gentle warmth."
                6 -> "Healing & Letting Go" to "Strong transit for overcoming subtle health drains, quiet enemies, and draining daily habits."
                7 -> "Soul Lessons in Love" to "Expectations in partnerships soften; focus on genuine trust rather than control or perfection."
                8 -> "Mystical Awakening" to "Intense curiosity for Jyotish, meditation, healing, and deep inner release of old anxieties."
                9 -> "Pilgrimage & Inner Guru" to "Real wisdom comes from silence, reflection, or sacred journeys rather than external show."
                10 -> "Purpose Beyond Status" to "Detachment from office politics helps you pivot toward genuinely meaningful, soul-aligned work."
                11 -> "Quality Over Quantity" to "Superficial friendships fade while authentic, spiritually aligned allies step closer."
                else -> "Moksha & Peaceful Rest" to "Powerful 12th-house Ketu window for meditation, lucid dreams, release, healing retreats, and spiritual liberation."
            }
        }
        return effect
    }

    private fun moonInterpretation(p: PlanetPosition, hMoon: Int, vedhaBy: String?): Pair<String, String> {
        val shubha = hMoon in (SHUBHA_FROM_MOON[p.name] ?: emptySet())
        val vedhaNote = if (vedhaBy != null) " (Classical Vedha from $vedhaBy softens the full boost until it moves.)" else ""
        val tag = when {
            shubha && vedhaBy == null -> "Shubha Gochar · H$hMoon from Moon"
            shubha && vedhaBy != null -> "Mixed (Vedha) · H$hMoon from Moon"
            else -> "Mindful Gochar · H$hMoon from Moon"
        }
        val body = when (p.name) {
            "Saturn" -> when (hMoon) {
                12 -> "Sade Sati Rising (1st phase): emotional alertness rises, sleep/spending need care, and inner preparation begins."
                1 -> "Sade Sati Peak (2nd phase): tests emotional resilience directly — slow down, stay humble, and protect mental peace."
                2 -> "Sade Sati Setting (3rd phase): pressure eases gradually while finances and family priorities settle into mature order."
                4 -> "Kantaka Shani (Dhaiya): heart feels heavier around home, comfort, or work load; steady routines heal anxiety."
                8 -> "Ashtama Shani (Dhaiya): deep mental transformation — patience, health checkups, and calm honesty keep you safe."
                3, 6, 11 -> "Classic Golden Saturn Gochar! Mind feels steady, obstacles melt with effort, and tangible respect/gains arrive.$vedhaNote"
                else -> "Neutral-to-serious emotional tone; practical structure and patience keep mind clear and progress steady."
            }
            "Jupiter" -> when (hMoon) {
                2, 5, 7, 9, 11 -> "Strong Guru Bala! Emotional optimism, blessings, auspicious news, supportive people, and inner faith bloom.$vedhaNote"
                1 -> "Janma Guru: mind turns reflective and dignified; avoid overthinking or heavy spending, lean into wisdom."
                4, 8, 12 -> "Internal growth phase: quiet spiritual strength grows even if external recognition feels slightly delayed."
                else -> "Steady learning period; stay humble with teachers/peers and consistent effort will pay off next ingress."
            }
            else -> if (shubha) {
                "Classical auspicious transit from your Moon sign — mind feels confident, cooperative energy flows, and daily results land more smoothly in ${HOUSE_THEMES[hMoon - 1].first.lowercase(Locale.US)}.$vedhaNote"
            } else {
                "Challenging emotional angle from Moon — stay patient, avoid impulsive reactions in ${HOUSE_THEMES[hMoon - 1].first.lowercase(Locale.US)}, and focus on steady self-care until this shift clears."
            }
        }
        return tag to body
    }

    private fun manifestStyle(p: PlanetPosition, hLagna: Int, hMoon: Int): String =
        "Your Lagna shows *where* the physical event appears (H$hLagna: ${HOUSE_THEMES[hLagna - 1].first}), while your Moon shows *how* it feels emotionally (H$hMoon: ${HOUSE_THEMES[hMoon - 1].first}). Combine both with your current Mahadasha/Antardasha for exact real-life timing."

    private fun transitAdvice(p: PlanetPosition, hLagna: Int, hMoon: Int, favMoon: TransitFavorability): String =
        when (favMoon) {
            TransitFavorability.FAVORABLE -> "Lean into opportunities in H$hLagna (${HOUSE_THEMES[hLagna - 1].first}) right now — take clear action while ${p.name} supports you."
            TransitFavorability.MIXED -> "Move forward thoughtfully in H$hLagna while pacing expectations emotionally (H$hMoon from Moon); double-check details."
            TransitFavorability.CAUTION -> when (p.name) {
                "Saturn" -> "Stay patient, honor daily routine, offer kindness to elders/workers on Saturdays, and avoid rushing big commitments."
                "Mars" -> "Channel extra heat into exercise or finishing pending tasks; pause before reacting sharply in arguments."
                "Rahu", "Ketu" -> "Stay grounded with breathwork, sleep hygiene, and double-check promises before trusting hype."
                "Sun" -> "Offer morning water (Arghya) to Sun, hydrate well, and lead with humility rather than pride."
                else -> "Keep decisions simple around H$hMoon themes, nurture calm sleep, and let temporary friction pass gracefully."
            }
        }
}
