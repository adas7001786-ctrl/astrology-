package com.example.astro

import com.example.firebase.ChatMessage
import com.example.firebase.GurujiMode
import java.util.Locale

/**
 * User-configurable astrological methodology preferences kept consistent across every Guruji consultation.
 */
data class GurujiMethodologyConfig(
    val ayanamsha: String = "Lahiri (Sidereal Whole-Sign Parashari)",
    val excludeChandraLagnaInMarriage: Boolean = true,
    val strictJupiterSaturnTransitsOnly: Boolean = true, // Jupiter 5/7/9, Saturn 3/7/10; NO Rahu/Ketu aspects
    val keepKpSeparate: Boolean = true,
    val includeJaiminiAsSupporting: Boolean = true,
    val useRetrogradeDualConvention: Boolean = true,
    val avoidShadbalaAsDecider: Boolean = true
) {
    fun toPromptBlock(): String = buildString {
        appendLine("• Primary Framework: $ayanamsha")
        appendLine("• Marriage Rule: ${if (excludeChandraLagnaInMarriage) "EXCLUDE Chandra Lagna/Kundali; rely on D1 + D9 + DK + UL." else "May include Chandra Lagna as secondary reference."}")
        appendLine("• Transit Rule: ${if (strictJupiterSaturnTransitsOnly) "Jupiter aspects 5th/7th/9th ONLY; Saturn aspects 3rd/7th/10th ONLY. Do NOT apply Rahu-Ketu transit aspects." else "Standard Parashari transit aspects."}")
        appendLine("• KP System: ${if (keepKpSeparate) "Keep strictly separate; mention ONLY if user explicitly requests KP." else "May reference alongside Parashari."}")
        appendLine("• Retrograde Convention: ${if (useRetrogradeDualConvention) "Label dual-house retrograde readings explicitly as a chosen convention, never universal doctrine." else "Standard dignity interpretation only."}")
        appendLine("• Shadbala Rule: ${if (avoidShadbalaAsDecider) "Do NOT make Shadbala the deciding factor unless user explicitly asks." else "Include Shadbala prominently."}")
    }
}

enum class QuestionDomain(
    val code: String,
    val title: String,
    val requiredDivisions: List<Int>,
    val primaryHouses: List<Int>,
    val keyIndicators: String,
    val safetyNote: String? = null
) {
    MARRIAGE("A", "Marriage & Life Partner", listOf(1, 9), listOf(7), "D1 7H/7L, Venus, Jupiter, D9 Lagna/7H/7L, DK & UL. EXCLUDE Chandra Lagna.", "Never guarantee marriage to a specific person, exact wedding date, infidelity, or divorce."),
    LOVE_ROMANCE("B", "Love, Romance & Relationships", listOf(1, 9), listOf(5, 7), "D1 5H/7H, Venus, D9 5H/7H connections. Do NOT turn into full marriage forecast.", "Avoid labeling feelings or fidelity as guaranteed outcomes."),
    CAREER("C", "Career, Job & Profession", listOf(1, 10), listOf(10, 6, 2, 11), "D1 10H/10L/6H/2H/11H, D10 Lagna/10H/10L, Sun/Saturn/Mercury/Jupiter.", "Suggest realistic career families instead of promising a specific employer."),
    BUSINESS("D", "Business & Entrepreneurship", listOf(1, 10), listOf(7, 10, 2, 11), "D1 7H/10H/2H/11H, D10 (+ D2 only if finances asked).", "Distinguish entrepreneurial aptitude from execution risk; no profit guarantees."),
    WEALTH("E", "Money, Wealth & Finances", listOf(1, 2), listOf(2, 11, 5, 9, 10), "D1 2H/11H/5H/9H/10H & D2 Hora (+ D4 only if property asked).", "Never guarantee wealth levels or recommend speculative investments."),
    INVESTMENT_RISK("E-", "Debt, Investments & Financial Risk", listOf(1, 2), listOf(6, 8, 12, 2, 11), "D1 6H/8H/12H/2H/11H & D2 Hora.", "Prioritize qualified financial advisors over astrology for investments."),
    PROPERTY("F", "Property, Land & Real Estate", listOf(1, 4), listOf(4, 2, 11), "D1 4H/4L/2H/11H, D4 Chaturthamsha, Mars & Venus.", "Highlight legal due diligence; never guarantee appreciation."),
    HOME("G", "Home, Residence & Living Environment", listOf(1, 4), listOf(4), "D1 4H/4L, D4 Chaturthamsha, Moon & Venus.", "Separate ownership vs residence clearly."),
    VEHICLES("G+", "Vehicles & Comforts", listOf(1, 4, 16), listOf(4), "D1 4H, Venus, D4 & D16 Shodashamsha.", "Frame lifestyle balance responsibly."),
    EDUCATION("H", "Education & Academics", listOf(1, 24), listOf(4, 5, 9), "D1 4H/5H/9H, Mercury, Jupiter & D24 Siddhamsha.", "Do not inject D10 unless professional career outcomes are asked."),
    EXAMS_SELECTION("I", "Competitive Exams & Selection", listOf(1, 24), listOf(3, 5, 6, 9, 10, 11), "D1 3H/5H/6H/9H/10H/11H & D24 (+ D10 only if career transition asked).", "Never claim selection solely from one favourable placement."),
    CHILDREN("J", "Children & Progeny", listOf(1, 7), listOf(5), "D1 5H/5L, Jupiter & D7 Saptamsha. Do NOT substitute D9 for D7.", "NEVER predict child gender as certain or replace medical/fertility guidance."),
    FOREIGN("K", "Foreign Travel & Settlement", listOf(1), listOf(9, 12, 7, 4), "D1 9H/12H/7H/4H & Rahu (+ D4 settlement, D10 foreign job, D9 only if marriage move).", "Do not equate every 12H placement with permanent settlement."),
    TRAVEL_RELOCATION("K-", "Travel & Relocation", listOf(1, 4), listOf(3, 4, 9, 12), "D1 3H/4H/9H/12H & D4.", "Separate temporary travel from permanent relocation."),
    HEALTH("L", "Health & Physical Well-Being", listOf(1, 30), listOf(1, 6, 8, 12), "D1 1H/6H/8H/12H (+ D30 cautiously as traditional themes only).", "NEVER diagnose diseases, predict certain death, or replace medical advice."),
    LONGEVITY("L!", "Longevity & Ageing Planning", listOf(1), listOf(1, 8, 3), "Ethical limits — no death date or lifespan claims.", "STRICT: NEVER predict death date, fixed lifespan, or cause of death."),
    SPIRITUALITY("M", "Spirituality & Personal Growth", listOf(1, 20), listOf(5, 9, 12), "D1 5H/9H/12H, Jupiter, Ketu & D20 Vimshamsha.", "Encourage grounded reflection and balanced personal growth."),
    SOCIAL("N", "Friendship & Social Circle", listOf(1), listOf(3, 11, 7), "D1 3H/11H/7H & A11 Arudha Labha.", "Avoid labeling anyone definitively loyal or disloyal from one placement."),
    FAMILY("H+", "Parents, Siblings & Family", listOf(1, 12), listOf(2, 3, 4, 9), "D1 2H/3H/4H/9H & D12 Dwadashamsha.", "Focus on healthy boundaries, communication, and mutual support."),
    TURNING_POINTS("C+", "Major Life Turning Points", listOf(1, 9, 10), listOf(1, 5, 9, 10, 11), "D1/D9/D10 + Vimshottari MD/AD/PD + Jupiter/Saturn transits.", "Use broad timing windows; separate Promise from Timing."),
    LEGAL("M+", "Legal Matters & Disputes", listOf(1, 30), listOf(6, 7, 8, 10), "D1 6H/7H/8H/10H & Mars/Saturn/Mercury.", "Always advise qualified legal counsel and proper documentation."),
    CREATIVITY("N+", "Creativity, Hobbies & Skills", listOf(1), listOf(3, 5, 11), "D1 3H/5H/11H, Venus, Mercury & Moon.", "Connect talent with practical consistency."),
    METHODOLOGY("N*", "Methodology & Chart Verification", listOf(1, 9, 10), listOf(1, 7, 9, 10), "Verify Lahiri Ayanamsha, whole-sign D1, relevant D-charts & rules.", "Clearly separate facts, rules, interpretation, and uncertainty."),
    GENERAL("N", "General Life Consultation", listOf(1), listOf(1, 2, 5, 7, 9, 10, 11), "Focused D1 synthesis matching the user's question.", "Match depth to the user's question; stay concise and human.")
}

data class QuestionIntelligenceBrief(
    val primaryDomain: QuestionDomain,
    val secondaryDomains: List<QuestionDomain>,
    val topicRoute: TopicRoute,
    val isTimingAsked: Boolean,
    val isKpRequested: Boolean,
    val isShadbalaRequested: Boolean,
    val isMultiQuestion: Boolean,
    val liveThinkingStatus: String,
    val synthesisContext: String
)

/**
 * Intelligent Topic-Based Synthesis Engine:
 * Runs [GurujiTopicRouter] FIRST, then constructs a STRICTLY FILTERED chart context
 * containing ONLY the houses, planets, divisional charts, karakas, and timing relevant to the question.
 */
object GurujiIntelligenceEngine {

    fun computeDarakaraka(kundali: ComputedKundali): PlanetPosition? =
        kundali.planets
            .filter { it.name in setOf("Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn") }
            .minByOrNull { it.degreeInSign }

    fun computeUpapadaLagna(kundali: ComputedKundali): String {
        val arudhas = AdvancedJyotishEngine.computeArudhaPadas(kundali)
        val ul = arudhas.firstOrNull { it.first.startsWith("UL") }
        return if (ul != null) "H${ul.second} (${ul.third})" else "Unavailable"
    }

    private fun computeArudhaByCode(kundali: ComputedKundali, prefix: String): String? {
        val arudhas = AdvancedJyotishEngine.computeArudhaPadas(kundali)
        val match = arudhas.firstOrNull { it.first.startsWith(prefix) }
        return match?.let { "${it.first}: H${it.second} (${it.third})" }
    }

    private fun buildStrictTransitBlock(
        kundali: ComputedKundali,
        panchang: PanchangInfo,
        targetHouses: Set<Int>
    ): String = buildString {
        appendLine("Live Transits (Relevant to Selected Houses ONLY — Jupiter 5/7/9, Saturn 3/7/10; NO Rahu-Ketu aspects):")
        panchang.transitPlanets
            .filter { it.name in setOf("Jupiter", "Saturn", "Rahu", "Ketu") }
            .forEach { tp ->
                val houseFromLagna = ((tp.signIndex - kundali.ascendantSign + 12) % 12) + 1
                val aspectNote = when (tp.name) {
                    "Jupiter" -> {
                        val targets = listOf(5, 7, 9).map { ((houseFromLagna + it - 2) % 12) + 1 }
                        val hit = targets.filter { it in targetHouses }
                        " | Aspects: ${targets.joinToString { "H$it" }}${if (hit.isNotEmpty()) " (hits topic: ${hit.joinToString { "H$it" }})" else ""}"
                    }
                    "Saturn" -> {
                        val targets = listOf(3, 7, 10).map { ((houseFromLagna + it - 2) % 12) + 1 }
                        val hit = targets.filter { it in targetHouses }
                        " | Aspects: ${targets.joinToString { "H$it" }}${if (hit.isNotEmpty()) " (hits topic: ${hit.joinToString { "H$it" }})" else ""}"
                    }
                    else -> " | Placement only (NO transit aspects applied)"
                }
                appendLine("  - ${tp.name}: ${tp.signName} (H$houseFromLagna from Lagna)${if (tp.retrograde) " [R]" else ""}$aspectNote")
            }
        val doubleTransit = AdvancedJyotishEngine.computeDoubleTransitHouses(kundali, panchang)
            .filter { it in targetHouses }
        if (doubleTransit.isNotEmpty()) {
            appendLine("  - Double Transit (Jupiter+Saturn) on topic houses: ${doubleTransit.joinToString { "H$it" }}")
        }
    }

    /**
     * Format ONLY the relevant divisional houses & planets for a chosen Varga chart
     * (never dumping unrequested divisional placements!).
     */
    private fun formatSelectiveDivisional(
        kundali: ComputedKundali,
        divisor: Int,
        route: TopicRoute
    ): String {
        val map = kundali.divisionalPlacements(divisor)
        val divLagna = map["Lagna"] ?: kundali.ascendantSign
        val divLabel = when (divisor) {
            2 -> "D2 Hora (Wealth)"
            4 -> "D4 Chaturthamsha (Property/Home)"
            7 -> "D7 Saptamsha (Children)"
            9 -> "D9 Navamsa (Marriage/Relationships)"
            10 -> "D10 Dashamsha (Career/Profession)"
            12 -> "D12 Dwadashamsha (Parents/Ancestry)"
            16 -> "D16 Shodashamsha (Vehicles/Comforts)"
            20 -> "D20 Vimshamsha (Spirituality)"
            24 -> "D24 Siddhamsha (Education/Learning)"
            30 -> "D30 Trimshamsha (Afflictions/Caution)"
            else -> "D$divisor"
        }

        val targetDivHouses = when (divisor) {
            9 -> if (route.primaryDomain == QuestionDomain.LOVE_ROMANCE) listOf(1, 5, 7) else listOf(1, 7)
            10 -> listOf(1, 10)
            7 -> listOf(1, 5)
            2 -> listOf(1, 2, 11)
            4 -> listOf(1, 4)
            16 -> listOf(1, 4)
            20 -> listOf(1, 5, 9, 12)
            24 -> listOf(1, 4, 5, 9)
            12 -> listOf(1, 4, 9)
            30 -> listOf(1, 6, 8)
            else -> listOf(1)
        }

        return buildString {
            appendLine("  [$divLabel] Lagna: ${AstroConstants.RASHIS[divLagna].english}")
            targetDivHouses.forEach { h ->
                val sIdx = (divLagna + h - 1) % 12
                val rashi = AstroConstants.RASHIS[sIdx]
                val lord = rashi.lord
                val lordSignIdx = map[lord] ?: sIdx
                val lordHouse = ((lordSignIdx - divLagna + 12) % 12) + 1
                val lordDig = HouseDeepReadingEngine.dignityInSign(lord, lordSignIdx)
                val occ = map.filterKeys { it != "Lagna" }
                    .filterValues { it == sIdx }
                    .keys
                    .ifEmpty { listOf("Empty") }
                    .joinToString(",")
                appendLine("    - D$divisor H$h (${rashi.english}): Lord $lord in H$lordHouse (${AstroConstants.RASHIS[lordSignIdx].english}, $lordDig) | Occ: [$occ]")
            }
            val keyPlanets = route.relevantPlanets.filter { it in map.keys }.distinct()
            if (keyPlanets.isNotEmpty()) {
                val pLine = keyPlanets.joinToString(" | ") { pName ->
                    val sIdx = map.getValue(pName)
                    val pHouse = ((sIdx - divLagna + 12) % 12) + 1
                    val dig = HouseDeepReadingEngine.dignityInSign(pName, sIdx)
                    "$pName: ${AstroConstants.RASHIS[sIdx].english} (H$pHouse, $dig)"
                }
                appendLine("    - Key Significators in D$divisor: $pLine")
            }
        }.trimEnd()
    }

    /**
     * Selective Memory Engine: keeps continuity strictly within the SAME topic
     * so an old marriage chat never contaminates a fresh career/wealth/education question!
     */
    private fun buildTopicFilteredMemoryBrief(
        history: List<ChatMessage>,
        route: TopicRoute
    ): String {
        val primaryTag = route.primaryDomain.title.substringBefore(",").substringBefore("&").trim().lowercase(Locale.US)
        val sameTopicMsgs = history.filter { msg ->
            msg.role == "assistant" && (
                msg.topic?.lowercase(Locale.US)?.contains(primaryTag.take(5)) == true ||
                    route.isFollowUpInherited
                )
        }.takeLast(2)
        if (sameTopicMsgs.isEmpty()) {
            return "No prior consultation on this exact topic — give a fresh, focused answer strictly using the selected factors above."
        }
        return buildString {
            appendLine("Prior SAME-TOPIC continuity (stay consistent; do not mix other topics):")
            sameTopicMsgs.forEach { msg ->
                val snippet = msg.text.replace('\n', ' ').trim().take(200)
                appendLine("  • \"$snippet…\"")
            }
        }.trimEnd()
    }

    private fun detectFocusedContradictions(
        kundali: ComputedKundali,
        route: TopicRoute
    ): List<String> {
        val notes = mutableListOf<String>()
        val d9 = kundali.divisionalPlacements(9)
        val d10 = kundali.divisionalPlacements(10)

        if (route.primaryDomain == QuestionDomain.MARRIAGE) {
            val h7 = kundali.houseDetails.firstOrNull { it.house == 7 }
            val venus = kundali.planets.firstOrNull { it.name == "Venus" }
            if (h7?.occupants?.contains("Saturn") == true || h7?.aspectedBy?.contains("Saturn") == true) {
                notes += "Saturn influences H7: brings maturity, patience, or careful partner choice — do NOT predict denial or divorce."
            }
            if (venus?.dignity?.contains("Debilitated", true) == true) {
                val d9V = d9["Venus"]?.let { AstroConstants.RASHIS[it].english } ?: "-"
                notes += "D1 Venus is ${venus.signName} (sensitive/adjustment); compare with D9 Venus in $d9V (Promise vs Quality)."
            }
        }
        if (route.primaryDomain == QuestionDomain.CAREER && 10 in route.selectedDivisions) {
            val h10 = kundali.houseDetails.firstOrNull { it.house == 10 }
            if (h10 != null && h10.lordPlacedHouse in setOf(6, 8, 12)) {
                notes += "10th lord ${h10.lord} sits in H${h10.lordPlacedHouse} (dusthana): separate career skill from shifts, service roles, or backend/overseas work."
            }
            val d10Lagna = d10["Lagna"]
            if (d10Lagna != null && d10Lagna != kundali.ascendantSign) {
                notes += "D1 Lagna (${kundali.lagnaName}) differs from D10 Lagna (${AstroConstants.RASHIS[d10Lagna].english}): distinguish inner nature vs workplace persona."
            }
        }
        return notes
    }

    /**
     * Main entry point: runs [GurujiTopicRouter] and builds a clean, distraction-free synthesis brief.
     */
    fun analyzeAndBuildBrief(
        kundali: ComputedKundali,
        panchang: PanchangInfo,
        userQuestion: String,
        history: List<ChatMessage>,
        config: GurujiMethodologyConfig,
        mode: GurujiMode = GurujiMode.QA
    ): QuestionIntelligenceBrief {
        val qLower = userQuestion.lowercase(Locale.US)
        val route = GurujiTopicRouter.route(userQuestion, history, mode, config)
        val isKp = listOf("kp ", "krishnamurti", "sub-lord", "sublord", "horary").any { it in qLower }
        val isShadbala = qLower.contains("shadbala")
        val isMulti = Regex("""\?.*\?|\n\s*\d+[\.\)]""").containsMatchIn(userQuestion)

        val selectedHouseSet = (route.relevantHouses + route.supportingHouses).toSet()
        val selectedHouseDetails = kundali.houseDetails.filter { it.house in selectedHouseSet }

        // Gather ONLY relevant planets: topic significators + lords of selected houses + occupants of selected houses
        val planetNamesNeeded = linkedSetOf<String>()
        planetNamesNeeded += route.relevantPlanets
        selectedHouseDetails.forEach { h ->
            planetNamesNeeded += h.lord
            planetNamesNeeded += h.occupants
        }
        if (route.includeAK) planetNamesNeeded += kundali.atmakaraka
        val dk = if (route.includeMarriageJaimini) computeDarakaraka(kundali) else null
        if (dk != null) planetNamesNeeded += dk.name
        val ul = if (route.includeMarriageJaimini) computeUpapadaLagna(kundali) else null
        val a7 = if (route.includeA7) computeArudhaByCode(kundali, "A7") else null
        val a11 = if (route.includeA11) computeArudhaByCode(kundali, "A11") else null

        val vargottamaRelevant = if (9 in route.selectedDivisions) {
            AdvancedJyotishEngine.computeVargottama(kundali).filter { it in planetNamesNeeded }
        } else emptyList()

        val contradictions = detectFocusedContradictions(kundali, route)
        val activeSkills = JyotishSkillLibrary.skillsForRoute(route)

        val synthesis = buildString {
            appendLine("=== TOPIC ROUTER DECISION (DO NOT DUMP UNLISTED CHARTS) ===")
            appendLine("Primary Topic: [${route.primaryDomain.code}] ${route.primaryDomain.title}")
            appendLine("Specific Focus: ${route.subFocusLabel}")
            if (route.crossTopics.isNotEmpty()) {
                appendLine("Linked Cross-Topic: ${route.crossTopics.joinToString { "[${it.code}] ${it.title}" }}")
            }
            if (route.isFollowUpInherited) {
                appendLine("Follow-up Note: Inherited active topic from the immediately preceding message.")
            }
            appendLine("Selected Charts ONLY: ${route.selectedDivisions.joinToString(" + ") { "D$it" }}")
            appendLine("STRICT EXCLUSIONS: ${route.excludedChartsNote}")
            if (route.isReportRequested) {
                appendLine("Transparency Mode: Include a concise 'Factors Analysed' list at the end naming ONLY the charts/factors below.")
            } else {
                appendLine("Voice Mode: Answer directly like a warm human astrologer. Do NOT display internal classification headers or dump 'Factors Analysed' unless asked.")
            }
            if (isMulti) appendLine("Multi-Question Mode: Number each sub-question clearly and answer every single one.")
            route.primaryDomain.safetyNote?.let { appendLine("Safety Rule: $it") }

            appendLine()
            appendLine("=== ACTIVE CLASSICAL JYOTISH SKILL PACK(S) (${JyotishSkillLibrary.SKILL_PACKS.size} Packs · ${JyotishSkillLibrary.CLASSICAL_CANON_COUNT}+ Canons) ===")
            activeSkills.forEach { pack ->
                appendLine(pack.toPromptBlock())
            }

            if (route.includeTiming || userQuestion.contains(Regex("transit|gochar|sade sati|dhaiya|abhi|today|currently|this month|this year|shani|guru", RegexOption.IGNORE_CASE))) {
                val gochar = TransitGocharEngine.computeTransitOverview(kundali)
                appendLine()
                appendLine("=== LIVE GOCHAR (TRANSIT) SNAPSHOT (${gochar.dateLabel}) ===")
                appendLine("Lagna: ${gochar.lagnaSignName} | Moon: ${gochar.moonSignName}")
                gochar.sadeSatiPhase?.let { appendLine("Sade Sati ACTIVE: $it") }
                gochar.dhaiyaStatus?.let { appendLine("Dhaiya ACTIVE: $it") }
                appendLine("Guru Bala: ${if (gochar.guruBalaActive) "Strong" else "Moderate"} — ${gochar.guruBalaNote}")
                if (gochar.doubleTransitHousesFromLagna.isNotEmpty()) {
                    appendLine("Double Transit (Ju+Sa) from Lagna: ${gochar.doubleTransitHousesFromLagna.sorted().joinToString { "H$it" }}")
                }
                if (gochar.doubleTransitHousesFromMoon.isNotEmpty()) {
                    appendLine("Double Transit (Ju+Sa) from Moon: ${gochar.doubleTransitHousesFromMoon.sorted().joinToString { "H$it" }}")
                }
                gochar.planets.filter { it.planet.name in setOf("Saturn", "Jupiter", "Rahu", "Ketu", "Mars", "Sun") }.forEach { t ->
                    val vedha = t.vedhaBlockedBy?.let { " [Vedha: $it]" } ?: ""
                    appendLine("  - ${t.planet.name} in ${t.planet.signName} ${t.planet.formattedDegree()}: H${t.houseFromLagna} Lagna / H${t.houseFromMoon} Moon (${t.favorabilityFromMoon.label})$vedha")
                }
            }

            appendLine()
            appendLine("=== SELECTED KUNDALI FACTS (FILTERED FOR THIS QUESTION ONLY) ===")
            appendLine("Name: ${kundali.chart.name} | Ayanamsha: ${kundali.chart.ayanamsha} (${String.format(Locale.US, "%.2f°", kundali.ayanamshaDeg)}) | D1 Lagna: ${kundali.lagnaName} (${String.format(Locale.US, "%.1f°", kundali.ascendantDeg)})")
            if (route.includeChandraLagna && route.includeMoonBehavior) {
                appendLine("Moon (Emotional behavior only): ${kundali.moonSignName} | ${kundali.moonNakshatraName} P${kundali.moonPada}")
            } else if (!route.includeChandraLagna) {
                appendLine("Chandra Lagna: EXCLUDED (per marriage methodology rule).")
            }

            appendLine()
            appendLine("Relevant D1 Houses (ONLY these houses belong to this question):")
            selectedHouseDetails.forEach { h ->
                val tag = if (h.house in route.relevantHouses) "Primary" else "Supporting"
                val occ = h.occupants.ifEmpty { listOf("Empty") }.joinToString(",")
                val asp = h.aspectedBy.filter { it !in listOf("Rahu", "Ketu") || !config.strictJupiterSaturnTransitsOnly }
                    .ifEmpty { listOf("None") }.joinToString(",")
                appendLine("  - H${h.house} [$tag] (${h.signName}): Lord ${h.lord} in H${h.lordPlacedHouse} | Occ: [$occ] | Drishti: [$asp]")
            }

            appendLine()
            appendLine("Relevant D1 Planets (ONLY significators, lords & occupants above):")
            kundali.planets.filter { it.name in planetNamesNeeded }.forEach { p ->
                val flags = buildList {
                    if (p.retrograde && p.name !in listOf("Rahu", "Ketu")) add("R")
                    if (p.combust) add("Combust")
                }.joinToString(",")
                appendLine("  - ${p.name}: ${p.signName} ${p.formattedDegree()} in H${p.house} | ${p.nakshatraName} P${p.pada} (Lord: ${p.nakshatraLord}) | ${p.dignity}${if (flags.isNotEmpty()) " [$flags]" else ""}")
            }

            val subDivs = route.selectedDivisions.filter { it != 1 }
            if (subDivs.isNotEmpty()) {
                appendLine()
                appendLine("Selected Divisional Charts (ONLY these Vargas):")
                subDivs.forEach { div ->
                    appendLine(formatSelectiveDivisional(kundali, div, route))
                }
            }

            if (route.includeMarriageJaimini || route.includeAK || route.includeA7 || route.includeA11) {
                appendLine()
                appendLine("Selected Jaimini Supporting Indicators (SEPARATE from Parashari):")
                if (route.includeAK) appendLine("  - Atmakaraka (AK): ${kundali.atmakaraka}")
                if (dk != null) appendLine("  - Darakaraka (DK): ${dk.name} (${dk.signName} ${dk.formattedDegree()}, H${dk.house})")
                if (ul != null) appendLine("  - Upapada Lagna (UL): $ul")
                if (a7 != null) appendLine("  - $a7 (relationship dynamics/perception)")
                if (a11 != null) appendLine("  - $a11 (social network/gains)")
                if (vargottamaRelevant.isNotEmpty()) appendLine("  - Vargottama (D1=D9 among relevant planets): ${vargottamaRelevant.joinToString()}")
            }

            if (route.includeTiming) {
                appendLine()
                appendLine("Timing Data (Requested / Predict Mode):")
                appendLine("  - Active Vimshottari: ${kundali.currentMahadasha} MD / ${kundali.currentAntardasha} AD / ${kundali.currentPratyantardasha} PD")
                appendLine(buildStrictTransitBlock(kundali, panchang, selectedHouseSet))
            } else {
                appendLine()
                appendLine("Timing Note: User did NOT ask for timing — focus on promise, traits, dynamics & real-life guidance without dumping dates/transits.")
            }

            if (isKp) {
                val ascKp = AdvancedJyotishEngine.kpForLongitude(kundali.ascendantLon)
                appendLine()
                appendLine("KP System (Explicitly Requested — keep separate): Asc Star/Sub = ${ascKp.starLord}/${ascKp.subLord}")
            }
            if (isShadbala) {
                appendLine()
                appendLine("Shadbala (Explicitly Requested): " + kundali.shadbalaPercent.filterKeys { it in planetNamesNeeded }.entries.joinToString { "${it.key} ${it.value}%" })
            }

            if (contradictions.isNotEmpty()) {
                appendLine()
                appendLine("Mixed Signals to Address Honestly:")
                contradictions.forEach { appendLine("  ⚠ $it") }
            }

            appendLine()
            appendLine("=== METHODOLOGY & CONTINUITY ===")
            appendLine(config.toPromptBlock())
            appendLine(buildTopicFilteredMemoryBrief(history, route))
        }

        return QuestionIntelligenceBrief(
            primaryDomain = route.primaryDomain,
            secondaryDomains = route.crossTopics,
            topicRoute = route,
            isTimingAsked = route.includeTiming,
            isKpRequested = isKp,
            isShadbalaRequested = isShadbala,
            isMultiQuestion = isMulti,
            liveThinkingStatus = route.routeBadgeLabel,
            synthesisContext = synthesis
        )
    }
}
