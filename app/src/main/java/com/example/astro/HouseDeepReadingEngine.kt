package com.example.astro

import java.util.Locale
import kotlin.math.abs

data class GroupInfo(
    val name: String,
    val meaning: String
)

data class OccupantReading(
    val name: String,
    val code: String,
    val glyph: String,
    val signName: String,
    val formattedDegree: String,
    val nakshatraSummary: String,
    val dignity: String,
    val functionalNature: String,
    val retrograde: Boolean,
    val combust: Boolean,
    val vargottama: Boolean,
    val karakaBadge: String?, // "AK", "DK", or null
    val result: String,
    val how: String,
    val caution: String
)

data class ConjunctionReading(
    val planetA: String,
    val planetB: String,
    val yogaName: String,
    val closenessLabel: String?, // e.g., "Exact 0.8° (Graha Yuddha!)" in D1
    val isCombustPair: Boolean,
    val combinedResult: String,
    val watchOut: String,
    val relationship: String = "Neutral / Mixed",
    val captainPlanet: String = "",
    val houseContextNote: String = "",
    val activationTiming: String = ""
)

data class AspectReading(
    val planet: String,
    val fromHouse: Int,
    val aspectNumber: Int, // e.g. 3, 4, 5, 7, 8, 9, 10
    val isDualTraditionNode: Boolean,
    val houseEffect: String,
    val occupantEffects: List<String>,
    val toneLabel: String = "Balanced · Clarifying",
    val aspectorRoleSummary: String = ""
)

data class HouseReadingReport(
    val divisor: Int,
    val chartLabel: String,
    val house: Int,
    val signIndex: Int,
    val signName: String,
    val signSanskrit: String,
    val signTrait: String,
    val sanskritName: String,
    val englishTitle: String,
    val karaka: String,
    val groups: List<GroupInfo>,
    val purusharthaName: String,
    val purusharthaMeaning: String,
    val represents: String,
    val savBindus: Int?, // non-null for D1
    val lordName: String,
    val lordPlacedHouse: Int,
    val lordPlacedSign: String,
    val lordDignity: String,
    val lordFunctionalNature: String,
    val lordFunctionalNote: String,
    val lordRetrograde: Boolean,
    val lordCombust: Boolean,
    val lordVargottama: Boolean,
    val lordCombinedReading: String,
    val occupants: List<OccupantReading>,
    val emptyHouseNote: String?,
    val conjunctions: List<ConjunctionReading>,
    val stelliumNote: String?,
    val aspects: List<AspectReading>,
    val gurujiPrompt: String,
    val verdictSummary: HouseVerdictSummary? = null,
    val lordDeepDetail: LordPlacementDeepDetail? = null,
    val mutualAspects: List<MutualAspectReading> = emptyList(),
    val outgoingAspects: List<OutgoingAspectBridge> = emptyList()
)

data class RuledHouseSummary(
    val house: Int,
    val houseTitle: String,
    val signName: String,
    val bhaveshaReading: String
)

data class PlanetAspectCast(
    val targetHouse: Int,
    val aspectNumber: Int,
    val houseTitle: String,
    val occupants: List<String>,
    val isDualTraditionNode: Boolean
)

data class PlanetReadingReport(
    val divisor: Int,
    val chartLabel: String,
    val name: String,
    val sanskrit: String,
    val code: String,
    val glyph: String,
    val signName: String,
    val signSanskrit: String,
    val placedHouse: Int,
    val formattedDegree: String,
    val nakshatraSummary: String,
    val dignity: String,
    val dignityExplanation: String,
    val functionalNature: String,
    val functionalNote: String,
    val retrograde: Boolean,
    val combust: Boolean,
    val vargottama: Boolean,
    val karakaBadge: String?,
    val shadbalaPercent: Int,
    val coreTheme: String,
    val houseResult: String,
    val houseHow: String,
    val houseCaution: String,
    val ruledHouses: List<RuledHouseSummary>,
    val conjunctions: List<ConjunctionReading>,
    val aspectsReceived: List<AspectReading>,
    val aspectsCast: List<PlanetAspectCast>,
    val maturationAge: Int,
    val dashaPeriodLabel: String,
    val dashaTimingStatus: String,
    val timingExplanation: String,
    val remedySummary: String,
    val gemstoneSummary: String,
    val mantra: String,
    val day: String,
    val gurujiPrompt: String
)

object HouseDeepReadingEngine {

    private val PLANET_ORDER = listOf(
        "Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn", "Rahu", "Ketu"
    )

    fun divisionalLabel(divisor: Int): String = when (divisor) {
        1 -> "D1 Lagna"
        2 -> "D2 Hora"
        3 -> "D3 Drekkana"
        7 -> "D7 Saptamsha"
        9 -> "D9 Navamsa"
        10 -> "D10 Dashamsha"
        12 -> "D12 Dwadashamsha"
        24 -> "D24 Siddhamsha"
        30 -> "D30 Trimshamsha"
        60 -> "D60 Shashtiamsha"
        else -> "D$divisor"
    }

    fun dignityInSign(planet: String, signIndex: Int): String {
        val meta = AstroConstants.GRAHAS[planet] ?: return "Neutral"
        if (signIndex == meta.exaltSign) return "Exalted"
        if (signIndex == meta.debilSign) return "Debilitated"
        if (signIndex in meta.ownSigns) return "Own Sign"
        val lord = AstroConstants.RASHIS[signIndex].lord
        return when (meta.friendship[lord] ?: 0) {
            1 -> "Friendly"
            -1 -> "Enemy"
            else -> "Neutral"
        }
    }

    private fun dignityMeaning(dignity: String, retrograde: Boolean, combust: Boolean, vargottama: Boolean): String {
        val base = when (dignity) {
            "Exalted" -> "Uchha (Exalted): Planet ko peak power aur smooth, generous expression milti hai."
            "Own Sign" -> "Swakshetra (Own Sign): Planet apne ghar mein comfortable aur reliable results deta hai."
            "Friendly" -> "Mitra Rashi (Friendly): Supportive environment — results comparatively asaani se deliver hote hain."
            "Neutral" -> "Sama Rashi (Neutral): Balanced result — zyada impact lordship, aspect aur dasha se aata hai."
            "Enemy" -> "Shatru Rashi (Enemy): Thoda friction ya internal adjustment lagta hai before stable output."
            "Debilitated" -> "Neecha (Debilitated): Early struggles ya unconventional lessons deta hai — Neecha Bhanga / D9 strength check karna zaroori hai."
            else -> "Balanced dignity."
        }
        val mods = buildList {
            if (retrograde) add("Vakri (Retrograde): Internalized, intense focus aur revisit-then-master energy (dual convention note: benefic/malefic reversal debates exist).")
            if (combust) add("Asta (Combust): Sun ke bahut close hone se external expression slightly overshadowed ya ego-filtered ho sakti hai.")
            if (vargottama) add("Vargottama (D1 = D9 same sign): Extra-strong inner backing aur reliable life-long delivery.")
        }
        return if (mods.isEmpty()) base else "$base ${mods.joinToString(" ")}"
    }

    private fun aspectOffsets(planet: String): List<Int> = when (planet) {
        "Mars" -> listOf(4, 7, 8)
        "Jupiter", "Rahu", "Ketu" -> listOf(5, 7, 9)
        "Saturn" -> listOf(3, 7, 10)
        else -> listOf(7)
    }

    private fun shortestDegreeGap(lonA: Double, lonB: Double): Double {
        val diff = abs(lonA - lonB) % 360.0
        return if (diff > 180.0) 360.0 - diff else diff
    }

    private fun vargottamaSet(kundali: ComputedKundali): Set<String> {
        val d9 = kundali.divisionalPlacements(9)
        return kundali.planets.filter { d9[it.name] == it.signIndex }.map { it.name }.toSet()
    }

    private fun karakaBadgeFor(kundali: ComputedKundali, planetName: String): String? {
        val dk = GurujiIntelligenceEngine.computeDarakaraka(kundali)?.name
        return when (planetName) {
            kundali.atmakaraka -> "AK"
            dk -> "DK"
            else -> null
        }
    }

    private fun houseOf(signIndex: Int, lagnaSign: Int): Int =
        ((signIndex - lagnaSign + 12) % 12) + 1

    fun buildHouseReport(
        kundali: ComputedKundali,
        house: Int,
        divisor: Int
    ): HouseReadingReport {
        val safeHouse = house.coerceIn(1, 12)
        val divPlacements = kundali.divisionalPlacements(divisor)
        val divLagna = divPlacements["Lagna"] ?: kundali.ascendantSign
        val signIndex = (divLagna + safeHouse - 1) % 12
        val rashi = AstroConstants.RASHIS[signIndex]
        val meta = HouseLordKnowledge.metaFor(safeHouse)
        val chartLabel = divisionalLabel(divisor)
        val vargottamas = vargottamaSet(kundali)
        val d1ByName = kundali.planets.associateBy { it.name }

        // Planet -> divisional house mapping
        val planetHouses: Map<String, Int> = PLANET_ORDER.associateWith { name ->
            val s = divPlacements[name] ?: d1ByName[name]?.signIndex ?: 0
            houseOf(s, divLagna)
        }
        val planetSigns: Map<String, Int> = PLANET_ORDER.associateWith { name ->
            divPlacements[name] ?: d1ByName[name]?.signIndex ?: 0
        }

        // Lord details in the ACTIVE divisional chart
        val lordName = rashi.lord
        val lordD1 = d1ByName[lordName]
        val lordPlacedHouse = planetHouses[lordName] ?: safeHouse
        val lordPlacedSignIdx = planetSigns[lordName] ?: signIndex
        val lordPlacedSign = AstroConstants.RASHIS[lordPlacedSignIdx].english
        val lordDignity = if (divisor == 1) {
            lordD1?.dignity ?: dignityInSign(lordName, lordPlacedSignIdx)
        } else {
            dignityInSign(lordName, lordPlacedSignIdx)
        }
        val (lordFn, lordFnNote) = HouseLordKnowledge.functionalNature(divLagna, lordName)
        val lordRetro = lordD1?.retrograde == true && lordName !in listOf("Rahu", "Ketu")
        val lordCombust = divisor == 1 && lordD1?.combust == true
        val lordVargottama = lordName in vargottamas

        val lordBaseReading = HouseLordKnowledge.houseLordInHouseReading(safeHouse, lordPlacedHouse, lordName, divisor)
        val lordStrengthLine = dignityMeaning(lordDignity, lordRetro, lordCombust, lordVargottama)
        val lordCombined = "$lordBaseReading\n• Placement strength: $lordStrengthLine"

        // Occupants in active divisional chart
        val occupantNames = PLANET_ORDER.filter { planetHouses[it] == safeHouse }
        val occupants = occupantNames.map { pName ->
            val pD1 = d1ByName[pName]
            val pSignIdx = planetSigns[pName] ?: signIndex
            val pSign = AstroConstants.RASHIS[pSignIdx].english
            val pDignity = if (divisor == 1) pD1?.dignity ?: dignityInSign(pName, pSignIdx) else dignityInSign(pName, pSignIdx)
            val (fnLabel, _) = HouseLordKnowledge.functionalNature(divLagna, pName)
            val isRetro = pD1?.retrograde == true && pName !in listOf("Rahu", "Ketu")
            val isCombust = divisor == 1 && pD1?.combust == true
            val isVarg = pName in vargottamas
            val insight = PlanetYutiKnowledge.planetInHouse(pName, safeHouse)

            val dignityNuance = when (pDignity) {
                "Exalted" -> " (Exalted hone se positive results magnified & high quality milte hain.)"
                "Own Sign" -> " (Own sign mein strong, consistent & protected results.)"
                "Debilitated" -> " (Debilitated hone se pehle friction/learning curve; D9 support & remedies check karein.)"
                "Enemy" -> " (Enemy sign mein extra effort/patience ke baad result milta hai.)"
                else -> ""
            }
            val retroNuance = if (isRetro) " Retrograde hone se yeh energy deeply internalized hoti hai aur life mein revisit/re-master themes laati hai." else ""
            val combNuance = if (isCombust) " Combust hone se Sun iska visibility/comfort thoda filter karta hai." else ""

            val nakSummary = if (divisor == 1 && pD1 != null) {
                "${pD1.nakshatraName} P${pD1.pada} (${pD1.nakshatraLord})"
            } else {
                "D1: ${pD1?.signName ?: "-"} ${pD1?.formattedDegree() ?: ""} → D$divisor: $pSign"
            }
            val divPrefix = when (divisor) {
                9 -> "D9 Navamsa mein "
                10 -> "D10 Dashamsha (career) mein "
                else -> ""
            }
            val gm = AstroConstants.GRAHAS[pName]
            OccupantReading(
                name = pName,
                code = gm?.code ?: pName.take(2),
                glyph = gm?.glyph ?: "✦",
                signName = pSign,
                formattedDegree = if (divisor == 1) pD1?.formattedDegree().orEmpty() else "H$safeHouse",
                nakshatraSummary = nakSummary,
                dignity = pDignity,
                functionalNature = fnLabel,
                retrograde = isRetro,
                combust = isCombust,
                vargottama = isVarg,
                karakaBadge = karakaBadgeFor(kundali, pName),
                result = "$divPrefix${insight.result}$dignityNuance",
                how = "${insight.how}$retroNuance$combNuance",
                caution = insight.caution
            )
        }

        val emptyHouseNote = if (occupants.isEmpty()) {
            "Yeh house $chartLabel mein khali (unoccupied) hai — par bilkul weak ya blank nahi hota! " +
                "Vedic Jyotish mein empty house apne Lord ($lordName in H$lordPlacedHouse), Karaka (${meta.karaka}), " +
                "aur is par padne wali Graha Drishti ke through full results deta hai." +
                if (divisor == 1) " Aapka SAV score (${kundali.ashtakavargaByHouse.getOrElse(safeHouse - 1) { 26 }} bindus) bhi is house ki natural support dikhata hai." else ""
        } else null

        // Conjunctions (all pairs among occupants) with dominance, friendship & house context
        val conjunctions = buildConjunctionsForHouse(
            occupantNames = occupantNames,
            d1ByName = d1ByName,
            divisor = divisor,
            house = safeHouse,
            houseTitle = meta.englishTitle,
            kundali = kundali
        )
        val stelliumNote = if (occupantNames.size >= 3) {
            val beneficCount = occupantNames.count { HouseDeepSynthesisHelper.isBeneficNature(it) }
            val maleficCount = occupantNames.size - beneficCount
            val lead = occupantNames.maxByOrNull { kundali.shadbalaPercent[it] ?: 60 } ?: occupantNames.first()
            "Stellium Alert (${occupantNames.size} planets: ${occupantNames.joinToString(", ")}): " +
                "Itne planets ek saath H$safeHouse mein hone se poori kundali ka main karmic focus is house par shift ho jaata hai. " +
                "Cluster lead: $lead · Balance: $beneficCount benefic / $maleficCount fiery-karmic. " +
                "In real life, decisions here feel intense — pace yourself and let $lead's house strengths steer the cluster."
        } else null

        // Aspects falling onto safeHouse in active divisional chart
        val aspects = buildList {
            for (pName in PLANET_ORDER) {
                val pHouse = planetHouses[pName] ?: continue
                if (pHouse == safeHouse) continue
                val offsets = aspectOffsets(pName)
                val matchOffset = offsets.firstOrNull { off -> ((pHouse - 1 + off - 1) % 12) + 1 == safeHouse }
                if (matchOffset != null) {
                    val isNode = pName == "Rahu" || pName == "Ketu"
                    val (fnLabel, _) = HouseLordKnowledge.functionalNature(divLagna, pName)
                    val ruled = HouseLordKnowledge.ownedHousesFor(divLagna, pName)
                    val roleSummary = if (ruled.isNotEmpty()) {
                        "$fnLabel · Rules ${ruled.joinToString(" & ") { "H$it" }}"
                    } else {
                        "$fnLabel · Nodal amplifier"
                    }
                    add(
                        AspectReading(
                            planet = pName,
                            fromHouse = pHouse,
                            aspectNumber = matchOffset,
                            isDualTraditionNode = isNode,
                            houseEffect = PlanetYutiKnowledge.aspectEffectSummary(pName, safeHouse),
                            occupantEffects = occupantNames.map { occ ->
                                PlanetYutiKnowledge.aspectOnOccupantNote(pName, occ)
                            },
                            toneLabel = HouseDeepSynthesisHelper.aspectToneLabel(pName, fnLabel),
                            aspectorRoleSummary = roleSummary
                        )
                    )
                }
            }
        }

        // Deep Lord Placement chain, Parivartana, Mutual Aspects & Outgoing Aspect Web
        val lordDeep = HouseDeepSynthesisHelper.buildLordDeepDetail(
            house = safeHouse,
            lordName = lordName,
            lordPlacedHouse = lordPlacedHouse,
            lordPlacedSignIndex = lordPlacedSignIdx,
            lordDignity = lordDignity,
            lordFunctionalNature = lordFn,
            divLagna = divLagna,
            planetHouses = planetHouses,
            planetSigns = planetSigns,
            kundali = kundali,
            divisor = divisor
        )
        val mutualAspects = HouseDeepSynthesisHelper.buildMutualAspects(
            house = safeHouse,
            lordName = lordName,
            occupantNames = occupantNames,
            planetHouses = planetHouses
        )
        val outgoingAspects = HouseDeepSynthesisHelper.buildOutgoingAspectBridges(
            occupantNames = occupantNames,
            planetHouses = planetHouses
        )
        val savVal = if (divisor == 1) kundali.ashtakavargaByHouse.getOrElse(safeHouse - 1) { 26 } else null
        val verdictSummary = HouseDeepSynthesisHelper.buildVerdictSummary(
            house = safeHouse,
            lordName = lordName,
            lordPlacedHouse = lordPlacedHouse,
            lordDignity = lordDignity,
            lordFn = lordFn,
            occupantNames = occupantNames,
            aspectPlanets = aspects.map { it.planet },
            savBindus = savVal,
            hasParivartana = lordDeep.parivartanaNote != null,
            mutualAspectCount = mutualAspects.size
        )

        val groups = meta.groups.map { gName ->
            GroupInfo(gName, HouseLordKnowledge.GROUP_MEANINGS[gName].orEmpty())
        }
        val represents = HouseLordKnowledge.divisionalHouseFocus(divisor, safeHouse)

        val prompt = buildString {
            append("Perform a deep human-style consultation reading for my $chartLabel House $safeHouse ")
            append("(${rashi.english} / ${meta.sanskritName}, theme: ${meta.englishTitle}). ")
            append("Its lord $lordName sits in H$lordPlacedHouse ($lordPlacedSign, $lordDignity, $lordFn), dispositor ${lordDeep.dispositorName} in H${lordDeep.dispositorHouse}. ")
            lordDeep.parivartanaNote?.let { append("Parivartana present! ") }
            append("Occupants: ${occupantNames.ifEmpty { listOf("Empty") }.joinToString(", ")}. ")
            if (conjunctions.isNotEmpty()) {
                append("Conjunctions: ${conjunctions.joinToString("; ") { "${it.planetA}+${it.planetB} (${it.yogaName}, ${it.relationship})" }}. ")
            }
            if (mutualAspects.isNotEmpty()) {
                append("Mutual aspects: ${mutualAspects.joinToString("; ") { "${it.planetA}<->${it.planetB} (${it.yogaTitle})" }}. ")
            }
            append("Aspects received: ${aspects.ifEmpty { emptyList() }.joinToString(", ") { "${it.planet} (${it.aspectNumber}th)" }.ifBlank { "None" }}. ")
            append("Explain in real-life terms what results to expect, how they manifest, and active timing/remedies.")
        }

        return HouseReadingReport(
            divisor = divisor,
            chartLabel = chartLabel,
            house = safeHouse,
            signIndex = signIndex,
            signName = rashi.english,
            signSanskrit = rashi.sanskrit,
            signTrait = rashi.trait,
            sanskritName = meta.sanskritName,
            englishTitle = meta.englishTitle,
            karaka = meta.karaka,
            groups = groups,
            purusharthaName = meta.purushartha,
            purusharthaMeaning = HouseLordKnowledge.PURUSHARTHA_MEANINGS[meta.purushartha].orEmpty(),
            represents = represents,
            savBindus = if (divisor == 1) kundali.ashtakavargaByHouse.getOrElse(safeHouse - 1) { 26 } else null,
            lordName = lordName,
            lordPlacedHouse = lordPlacedHouse,
            lordPlacedSign = lordPlacedSign,
            lordDignity = lordDignity,
            lordFunctionalNature = lordFn,
            lordFunctionalNote = lordFnNote,
            lordRetrograde = lordRetro,
            lordCombust = lordCombust,
            lordVargottama = lordVargottama,
            lordCombinedReading = lordCombined,
            occupants = occupants,
            emptyHouseNote = emptyHouseNote,
            conjunctions = conjunctions,
            stelliumNote = stelliumNote,
            aspects = aspects,
            gurujiPrompt = prompt,
            verdictSummary = verdictSummary,
            lordDeepDetail = lordDeep,
            mutualAspects = mutualAspects,
            outgoingAspects = outgoingAspects
        )
    }

    private fun buildConjunctionsForHouse(
        occupantNames: List<String>,
        d1ByName: Map<String, PlanetPosition>,
        divisor: Int,
        house: Int = 1,
        houseTitle: String = "",
        kundali: ComputedKundali? = null
    ): List<ConjunctionReading> {
        if (occupantNames.size < 2) return emptyList()
        val list = mutableListOf<ConjunctionReading>()
        for (i in 0 until occupantNames.size) {
            for (j in i + 1 until occupantNames.size) {
                val a = occupantNames[i]
                val b = occupantNames[j]
                val pair = PlanetYutiKnowledge.conjunctionInsight(a, b)
                val pA = d1ByName[a]
                val pB = d1ByName[b]
                var closeLabel: String? = null
                var combustPair = false
                if (divisor == 1 && pA != null && pB != null) {
                    val gap = shortestDegreeGap(pA.siderealLon, pB.siderealLon)
                    val gapStr = String.format(Locale.US, "%.1f°", gap)
                    val isSunPair = a == "Sun" || b == "Sun"
                    val isNodePair = a in listOf("Rahu", "Ketu") || b in listOf("Rahu", "Ketu")
                    closeLabel = when {
                        !isSunPair && !isNodePair && a != "Moon" && b != "Moon" && gap < 1.0 ->
                            "Graha Yuddha ($gapStr apart!)"
                        isSunPair && !isNodePair && gap < 10.0 -> {
                            combustPair = true
                            "Close / Combust ($gapStr from Sun)"
                        }
                        gap < 4.0 -> "Very Tight ($gapStr)"
                        gap < 10.0 -> "Close ($gapStr)"
                        else -> "Wide same-sign ($gapStr)"
                    }
                }
                val deepMeta = if (kundali != null && houseTitle.isNotBlank()) {
                    HouseDeepSynthesisHelper.buildConjunctionDeepMeta(a, b, house, houseTitle, kundali, divisor)
                } else null
                list.add(
                    ConjunctionReading(
                        planetA = a,
                        planetB = b,
                        yogaName = pair.yogaName,
                        closenessLabel = closeLabel,
                        isCombustPair = combustPair,
                        combinedResult = pair.combinedResult,
                        watchOut = pair.watchOut,
                        relationship = deepMeta?.relationship ?: HouseDeepSynthesisHelper.friendshipLabel(a, b),
                        captainPlanet = deepMeta?.captainPlanet.orEmpty(),
                        houseContextNote = deepMeta?.houseContextNote.orEmpty(),
                        activationTiming = deepMeta?.activationTiming.orEmpty()
                    )
                )
            }
        }
        return list
    }

    fun buildPlanetReport(
        kundali: ComputedKundali,
        planetName: String,
        divisor: Int
    ): PlanetReadingReport {
        val pD1 = kundali.planets.firstOrNull { it.name == planetName } ?: kundali.planets.first()
        val divPlacements = kundali.divisionalPlacements(divisor)
        val divLagna = divPlacements["Lagna"] ?: kundali.ascendantSign
        val chartLabel = divisionalLabel(divisor)
        val vargottamas = vargottamaSet(kundali)
        val d1ByName = kundali.planets.associateBy { it.name }

        val planetHouses = PLANET_ORDER.associateWith { name ->
            val s = divPlacements[name] ?: d1ByName[name]?.signIndex ?: 0
            houseOf(s, divLagna)
        }
        val signIndex = divPlacements[pD1.name] ?: pD1.signIndex
        val rashi = AstroConstants.RASHIS[signIndex]
        val placedHouse = planetHouses[pD1.name] ?: pD1.house
        val dignity = if (divisor == 1) pD1.dignity else dignityInSign(pD1.name, signIndex)
        val (fnLabel, fnNote) = HouseLordKnowledge.functionalNature(divLagna, pD1.name)
        val isRetro = pD1.retrograde && pD1.name !in listOf("Rahu", "Ketu")
        val isCombust = divisor == 1 && pD1.combust
        val isVarg = pD1.name in vargottamas

        val insight = PlanetYutiKnowledge.planetInHouse(pD1.name, placedHouse)
        val owned = HouseLordKnowledge.ownedHousesFor(divLagna, pD1.name)
        val ruledSummaries = owned.map { h ->
            val hSignIdx = (divLagna + h - 1) % 12
            val hMeta = HouseLordKnowledge.metaFor(h)
            RuledHouseSummary(
                house = h,
                houseTitle = hMeta.englishTitle,
                signName = AstroConstants.RASHIS[hSignIdx].english,
                bhaveshaReading = HouseLordKnowledge.houseLordInHouseReading(h, placedHouse, pD1.name, divisor)
            )
        }

        val coOccupants = PLANET_ORDER.filter { planetHouses[it] == placedHouse }
        val conjunctions = buildConjunctionsForHouse(coOccupants, d1ByName, divisor)
            .filter { it.planetA == pD1.name || it.planetB == pD1.name }

        val aspectsReceived = buildList {
            for (other in PLANET_ORDER) {
                if (other == pD1.name) continue
                val oHouse = planetHouses[other] ?: continue
                val off = aspectOffsets(other).firstOrNull { o -> ((oHouse - 1 + o - 1) % 12) + 1 == placedHouse }
                if (off != null) {
                    add(
                        AspectReading(
                            planet = other,
                            fromHouse = oHouse,
                            aspectNumber = off,
                            isDualTraditionNode = other == "Rahu" || other == "Ketu",
                            houseEffect = PlanetYutiKnowledge.aspectOnOccupantNote(other, pD1.name),
                            occupantEffects = emptyList()
                        )
                    )
                }
            }
        }

        val aspectsCast = aspectOffsets(pD1.name).map { off ->
            val targetH = ((placedHouse - 1 + off - 1) % 12) + 1
            val hMeta = HouseLordKnowledge.metaFor(targetH)
            PlanetAspectCast(
                targetHouse = targetH,
                aspectNumber = off,
                houseTitle = hMeta.englishTitle,
                occupants = PLANET_ORDER.filter { planetHouses[it] == targetH },
                isDualTraditionNode = pD1.name == "Rahu" || pD1.name == "Ketu"
            )
        }

        // Timing: Maturation Age + Vimshottari MD / AD / PD
        val matAge = PlanetYutiKnowledge.MATURATION_AGES[pD1.name] ?: 32
        val dashaPeriod = kundali.mahadashas.firstOrNull { it.lord == pD1.name }
        val dashaLabel = if (dashaPeriod != null) {
            "${dashaPeriod.startYear.toInt()} – ${dashaPeriod.endYear.toInt()} (${String.format(Locale.US, "%.0f", dashaPeriod.years)} yrs)"
        } else {
            "Vimshottari Cycle"
        }
        val isMD = kundali.currentMahadasha == pD1.name
        val isAD = kundali.currentAntardasha == pD1.name
        val isPD = kundali.currentPratyantardasha == pD1.name
        val timingStatus = when {
            isMD -> "ACTIVE MAHADASHA NOW"
            isAD -> "ACTIVE ANTARDASHA NOW"
            isPD -> "ACTIVE PRATYANTARDASHA NOW"
            dashaPeriod?.isCurrent == true -> "CURRENT CYCLE"
            else -> "MD ${kundali.currentMahadasha.take(3)} / AD ${kundali.currentAntardasha.take(3)} / PD ${kundali.currentPratyantardasha.take(3)}"
        }
        val timingExplanation = buildString {
            append("${pD1.name} ki classical maturation age ~$matAge years hai — is age ke aas-paas aur baad iske results zyada stable aur mature ho jaate hain. ")
            if (isMD || isAD || isPD) {
                append("Abhi iski active dasha window chal rahi hai, isliye H$placedHouse (${HouseLordKnowledge.metaFor(placedHouse).englishTitle})")
                if (owned.isNotEmpty()) append(" aur iske ruled houses (${owned.joinToString { "H$it" }})")
                append(" directly life mein events activate kar rahe hain.")
            } else {
                append("Iska full event delivery iski Mahadasha ($dashaLabel), Antardasha/Pratyantardasha, ya jab transit Jupiter/Saturn is house/planet ko touch kare tab trigger hota hai.")
            }
        }

        val gm = AstroConstants.GRAHAS[pD1.name]
        val nakSummary = if (divisor == 1) {
            "${pD1.nakshatraName} Pada ${pD1.pada} (Lord: ${pD1.nakshatraLord})"
        } else {
            "D1: ${pD1.signName} ${pD1.formattedDegree()} · ${pD1.nakshatraName} P${pD1.pada}"
        }
        val remedy = if (gm != null) {
            "${gm.day} ko ${gm.deity} ki prarthana, daan: ${gm.charity}."
        } else {
            "Mindful discipline aur gratitude practice."
        }
        val gem = if (gm != null) {
            "${gm.gemstone} (${gm.sanskritGem}) / Alt: ${gm.uparatna} · ${gm.metal} (${gm.finger})"
        } else {
            "Consult astrologer before wearing any gemstone."
        }
        val prompt = "Give me a complete human-level Vedic astrologer reading for my ${pD1.name} in $chartLabel House $placedHouse (${rashi.english}, $dignity, $fnLabel). " +
            "Ruled houses: ${owned.ifEmpty { listOf() }.joinToString { "H$it" }.ifBlank { "None (node)" }}. " +
            "Current Dasha: ${kundali.currentMahadasha}/${kundali.currentAntardasha}/${kundali.currentPratyantardasha}, ${pD1.name} maturation age ~$matAge. " +
            "Explain real-life results, how they unfold, timing windows, and practical remedies."

        return PlanetReadingReport(
            divisor = divisor,
            chartLabel = chartLabel,
            name = pD1.name,
            sanskrit = pD1.sanskrit,
            code = pD1.code,
            glyph = pD1.glyph,
            signName = rashi.english,
            signSanskrit = rashi.sanskrit,
            placedHouse = placedHouse,
            formattedDegree = if (divisor == 1) pD1.formattedDegree() else "D$divisor",
            nakshatraSummary = nakSummary,
            dignity = dignity,
            dignityExplanation = dignityMeaning(dignity, isRetro, isCombust, isVarg),
            functionalNature = fnLabel,
            functionalNote = fnNote,
            retrograde = isRetro,
            combust = isCombust,
            vargottama = isVarg,
            karakaBadge = karakaBadgeFor(kundali, pD1.name),
            shadbalaPercent = kundali.shadbalaPercent[pD1.name] ?: 75,
            coreTheme = PlanetYutiKnowledge.PLANET_CORE_THEMES[pD1.name].orEmpty(),
            houseResult = insight.result,
            houseHow = insight.how,
            houseCaution = insight.caution,
            ruledHouses = ruledSummaries,
            conjunctions = conjunctions,
            aspectsReceived = aspectsReceived,
            aspectsCast = aspectsCast,
            maturationAge = matAge,
            dashaPeriodLabel = dashaLabel,
            dashaTimingStatus = timingStatus,
            timingExplanation = timingExplanation,
            remedySummary = remedy,
            gemstoneSummary = gem,
            mantra = gm?.mantra.orEmpty(),
            day = gm?.day.orEmpty(),
            gurujiPrompt = prompt
        )
    }
}
