package com.example.astro

import java.util.Locale

data class HouseVerdictSummary(
    val strengthScore: Int, // 0..100
    val strengthLabel: String, // "Strong & Blessed", "Steady & Capable", "Mixed / Karmic", "Needs Patience"
    val oneLineVerdict: String,
    val realLifeSnapshot: String,
    val keyDriverLabel: String
)

data class LordPlacementDeepDetail(
    val dispositorName: String,
    val dispositorHouse: Int,
    val dispositorSign: String,
    val dispositorDignity: String,
    val dispositorSummary: String,
    val parivartanaNote: String?, // Mutual sign exchange!
    val secondaryRuledHouse: Int?,
    val secondaryHouseBridge: String?,
    val coTenantsWithLord: List<String>,
    val coTenantSummary: String?,
    val aspectsOnLord: List<String>,
    val aspectsOnLordSummary: String?,
    val d9ComparisonNote: String?, // Shown on D1 only
    val realLifeUnfolding: String
)

data class MutualAspectReading(
    val planetA: String,
    val houseA: Int,
    val aspectFromAToB: Int,
    val planetB: String,
    val houseB: Int,
    val aspectFromBToA: Int,
    val relationship: String, // "Natural Friends", "Natural Neutral", "Natural Tension"
    val isOpposition: Boolean,
    val involvesHouseLord: Boolean,
    val yogaTitle: String,
    val realLifeDynamic: String,
    val masteryTip: String
)

data class OutgoingAspectBridge(
    val fromPlanet: String,
    val aspectNumber: Int,
    val targetHouse: Int,
    val targetTitle: String,
    val targetOccupants: List<String>
)

data class ConjunctionDeepMeta(
    val relationship: String,
    val captainPlanet: String,
    val houseContextNote: String,
    val activationTiming: String
)

object HouseDeepSynthesisHelper {

    private val NATURAL_BENEFICS = setOf("Jupiter", "Venus", "Moon", "Mercury")
    private val NATURAL_MALEFICS = setOf("Saturn", "Mars", "Sun", "Rahu", "Ketu")

    private val PLANET_ORDER = listOf(
        "Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn", "Rahu", "Ketu"
    )

    private fun aspectOffsets(planet: String): List<Int> = when (planet) {
        "Mars" -> listOf(4, 7, 8)
        "Jupiter", "Rahu", "Ketu" -> listOf(5, 7, 9)
        "Saturn" -> listOf(3, 7, 10)
        else -> listOf(7)
    }

    private fun friendshipScore(a: String, b: String): Int {
        val mA = AstroConstants.GRAHAS[a]?.friendship?.get(b) ?: 0
        val mB = AstroConstants.GRAHAS[b]?.friendship?.get(a) ?: 0
        return mA + mB
    }

    fun friendshipLabel(a: String, b: String): String {
        if (a == "Rahu" || a == "Ketu" || b == "Rahu" || b == "Ketu") {
            return "Karmic / Nodal"
        }
        val score = friendshipScore(a, b)
        return when {
            score >= 1 -> "Natural Friends"
            score <= -1 -> "Natural Tension"
            else -> "Neutral / Mixed"
        }
    }

    fun isBeneficNature(planet: String): Boolean = planet in NATURAL_BENEFICS

    fun aspectToneLabel(planet: String, functionalNature: String): String = when {
        planet in listOf("Jupiter", "Venus") -> "Supportive · Protective"
        functionalNature.contains("Yogakaraka", true) || functionalNature.contains("Benefic", true) -> "Constructive · Elevating"
        planet in listOf("Saturn", "Mars") -> "Disciplining · Energizing"
        planet in listOf("Rahu", "Ketu") -> "Karmic · Amplifying"
        else -> "Balanced · Clarifying"
    }

    fun buildConjunctionDeepMeta(
        planetA: String,
        planetB: String,
        house: Int,
        houseTitle: String,
        kundali: ComputedKundali,
        divisor: Int
    ): ConjunctionDeepMeta {
        val rel = friendshipLabel(planetA, planetB)
        val sA = kundali.shadbalaPercent[planetA] ?: 62
        val sB = kundali.shadbalaPercent[planetB] ?: 62
        val pA = kundali.planets.firstOrNull { it.name == planetA }
        val pB = kundali.planets.firstOrNull { it.name == planetB }
        val captain = when {
            planetA in listOf("Rahu", "Ketu") && planetB !in listOf("Rahu", "Ketu") -> "$planetB (with nodal amplifier $planetA)"
            planetB in listOf("Rahu", "Ketu") && planetA !in listOf("Rahu", "Ketu") -> "$planetA (with nodal amplifier $planetB)"
            divisor == 1 && pA != null && pB != null && pA.dignity == "Exalted" && pB.dignity != "Exalted" -> planetA
            divisor == 1 && pA != null && pB != null && pB.dignity == "Exalted" && pA.dignity != "Exalted" -> planetB
            sA >= sB -> planetA
            else -> planetB
        }

        val houseNote = "Inside H$house ($houseTitle), $planetA + $planetB fuse their energies directly into everyday choices around ${houseTitle.lowercase(Locale.US)}. " +
            when {
                rel == "Natural Friends" -> "Because they cooperate naturally, this yuti feels fluid, supportive, and easier to monetize or harmonize in real life."
                rel == "Natural Tension" -> "Because their temperaments pull in opposite directions, real life brings growth through conscious balance rather than effortless comfort."
                rel == "Karmic / Nodal" -> "The nodal partner exaggerates or detaches expectations around H$house, making grounded routines and honest clarity essential."
                else -> "Their output stays situational — dignity, active Dasha, and aspects tilt whether this feels uplifting or demanding."
            }

        val timing = "This yuti peaks during $planetA or $planetB Mahadasha/Antardasha, or whenever transit Jupiter/Saturn aspects H$house."
        return ConjunctionDeepMeta(
            relationship = rel,
            captainPlanet = captain,
            houseContextNote = houseNote,
            activationTiming = timing
        )
    }

    fun buildLordDeepDetail(
        house: Int,
        lordName: String,
        lordPlacedHouse: Int,
        lordPlacedSignIndex: Int,
        lordDignity: String,
        lordFunctionalNature: String,
        divLagna: Int,
        planetHouses: Map<String, Int>,
        planetSigns: Map<String, Int>,
        kundali: ComputedKundali,
        divisor: Int
    ): LordPlacementDeepDetail {
        val lordPlacedRashi = AstroConstants.RASHIS[lordPlacedSignIndex]
        val dispositorName = lordPlacedRashi.lord
        val dispositorHouse = planetHouses[dispositorName] ?: lordPlacedHouse
        val dispositorSignIdx = planetSigns[dispositorName] ?: lordPlacedSignIndex
        val dispositorSign = AstroConstants.RASHIS[dispositorSignIdx].english
        val dispositorDignity = HouseDeepReadingEngine.dignityInSign(dispositorName, dispositorSignIdx)

        val dispositorSummary = if (dispositorName == lordName) {
            "$lordName is its own dispositor (Swakshetra in ${lordPlacedRashi.english}) — self-reliant and able to protect H$house matters directly without depending on another planet."
        } else {
            "$lordName sits in ${lordPlacedRashi.english}, ruled by $dispositorName (placed in H$dispositorHouse, $dispositorSign, $dispositorDignity). Think of $dispositorName as the 'landlord' holding the final keys: when $dispositorName is strong, H$house delivers smoothly; when stretched, results come after patience."
        }

        // Check Parivartana Yoga (mutual sign exchange)
        val houseSignIndex = (divLagna + house - 1) % 12
        val parivartanaNote = if (dispositorName != lordName && dispositorHouse == house) {
            val type = when {
                house in setOf(6, 8, 12) && lordPlacedHouse in setOf(6, 8, 12) -> "Khala / Vipreet-style Parivartana"
                house in setOf(6, 8, 12) || lordPlacedHouse in setOf(6, 8, 12) -> "Dainya Parivartana (growth through solving friction)"
                else -> "Maha Parivartana Yoga (rare powerhouse exchange!)"
            }
            "$type between H$house ($lordName) and H$lordPlacedHouse ($dispositorName)! In real life, both houses powerfully trade strengths and pull each other forward whenever either Dasha runs."
        } else {
            val houseLordSign = planetSigns[lordName]
            val dispSign = planetSigns[dispositorName]
            if (houseLordSign != null && dispSign != null && dispositorName != lordName &&
                AstroConstants.RASHIS[dispSign].lord == lordName &&
                AstroConstants.RASHIS[houseLordSign].lord == dispositorName &&
                houseSignIndex != lordPlacedSignIndex
            ) {
                "Indirect Sign Exchange (Parivartana) links $lordName and $dispositorName — strong karmic teamwork across life chapters."
            } else null
        }

        // Secondary ruled house bridge (for planets ruling 2 signs)
        val owned = HouseLordKnowledge.ownedHousesFor(divLagna, lordName)
        val secondaryHouse = owned.firstOrNull { it != house }
        val secondaryBridge = secondaryHouse?.let { secH ->
            val secTitle = HouseLordKnowledge.metaFor(secH).englishTitle
            "$lordName also governs H$secH ($secTitle). In real life, events in H$house and H$secH naturally interlink — progress or shifts in one often trigger action in the other."
        }

        // Co-tenants sitting with the lord
        val coTenants = PLANET_ORDER.filter { it != lordName && planetHouses[it] == lordPlacedHouse }
        val coTenantSummary = if (coTenants.isNotEmpty()) {
            val benefitCount = coTenants.count { it in NATURAL_BENEFICS }
            val tone = when {
                benefitCount == coTenants.size -> "supportive, protective company"
                benefitCount == 0 -> "intense, high-drive or demanding company"
                else -> "a mix of blessing and sharp real-world pressure"
            }
            "Sitting alongside ${coTenants.joinToString(", ")} in H$lordPlacedHouse gives $lordName $tone — blending their life domains right into how H$house outcomes manifest."
        } else null

        // Aspects falling on the house lord
        val aspectsOnLord = buildList {
            for (other in PLANET_ORDER) {
                if (other == lordName) continue
                val oHouse = planetHouses[other] ?: continue
                if (oHouse == lordPlacedHouse) continue
                val match = aspectOffsets(other).firstOrNull { off -> ((oHouse - 1 + off - 1) % 12) + 1 == lordPlacedHouse }
                if (match != null) add("$other (${match}th from H$oHouse)")
            }
        }
        val aspectsOnLordSummary = if (aspectsOnLord.isNotEmpty()) {
            "In H$lordPlacedHouse, $lordName is actively watched by ${aspectsOnLord.joinToString(", ")}. Even if H$house itself looks quiet, these aspects shape how reliably the lord delivers in real life."
        } else null

        // D1 vs D9 comparison (for D1 view)
        val d9Note = if (divisor == 1) {
            val d9Placements = kundali.divisionalPlacements(9)
            val d9SignIdx = d9Placements[lordName]
            if (d9SignIdx != null) {
                val d9Sign = AstroConstants.RASHIS[d9SignIdx].english
                val d9Dignity = HouseDeepReadingEngine.dignityInSign(lordName, d9SignIdx)
                val verdict = when {
                    d9SignIdx == lordPlacedSignIndex -> "Vargottama! Same sign ($d9Sign) in both D1 and D9 — rare lasting consistency."
                    d9Dignity in setOf("Exalted", "Own Sign") && lordDignity in setOf("Debilitated", "Enemy") ->
                        "Major Navamsa Upgrade! $lordName struggles early in D1 ($lordDignity) yet blooms strongly in D9 ($d9Dignity in $d9Sign) — results visibly improve with maturity."
                    d9Dignity in setOf("Debilitated", "Enemy") && lordDignity in setOf("Exalted", "Own Sign") ->
                        "Outer promise vs inner care: strong D1 start ($lordDignity), but D9 ($d9Dignity in $d9Sign) asks for conscious humility and patience to sustain long-term peace."
                    else -> "D9 Navamsa places $lordName in $d9Sign ($d9Dignity), confirming its inner emotional durability."
                }
                verdict
            } else null
        } else null

        val placedTitle = HouseLordKnowledge.metaFor(lordPlacedHouse).englishTitle
        val sourceTitle = HouseLordKnowledge.metaFor(house).englishTitle
        val unfolding = "Because the lord of H$house ($sourceTitle) travels into H$lordPlacedHouse ($placedTitle), life repeatedly funnels your H$house experiences through $placedTitle situations — especially during $lordName or $dispositorName Dashas." +
            if (lordFunctionalNature.contains("Yogakaraka", true)) " As a Yogakaraka, this placement carries real elevation potential." else ""

        return LordPlacementDeepDetail(
            dispositorName = dispositorName,
            dispositorHouse = dispositorHouse,
            dispositorSign = dispositorSign,
            dispositorDignity = dispositorDignity,
            dispositorSummary = dispositorSummary,
            parivartanaNote = parivartanaNote,
            secondaryRuledHouse = secondaryHouse,
            secondaryHouseBridge = secondaryBridge,
            coTenantsWithLord = coTenants,
            coTenantSummary = coTenantSummary,
            aspectsOnLord = aspectsOnLord,
            aspectsOnLordSummary = aspectsOnLordSummary,
            d9ComparisonNote = d9Note,
            realLifeUnfolding = unfolding
        )
    }

    /**
     * Finds ALL Mutual Aspects (Paraspara Drishti) involving:
     * (1) any planet occupying [house], OR
     * (2) the lord of [house] (even when placed elsewhere).
     */
    fun buildMutualAspects(
        house: Int,
        lordName: String,
        occupantNames: List<String>,
        planetHouses: Map<String, Int>
    ): List<MutualAspectReading> {
        val focusPlanets = (occupantNames + lordName).distinct()
        val seenPairs = mutableSetOf<String>()
        val results = mutableListOf<MutualAspectReading>()

        for (a in focusPlanets) {
            val hA = planetHouses[a] ?: continue
            for (b in PLANET_ORDER) {
                if (a == b) continue
                val hB = planetHouses[b] ?: continue
                if (hA == hB) continue
                val pairKey = if (a < b) "${a}_$b" else "${b}_$a"
                if (pairKey in seenPairs) continue

                val offAB = aspectOffsets(a).firstOrNull { off -> ((hA - 1 + off - 1) % 12) + 1 == hB } ?: continue
                val offBA = aspectOffsets(b).firstOrNull { off -> ((hB - 1 + off - 1) % 12) + 1 == hA } ?: continue
                seenPairs.add(pairKey)

                val isOpp = offAB == 7 && offBA == 7
                val involvesLord = a == lordName || b == lordName
                val rel = friendshipLabel(a, b)
                val (yogaTitle, dynamic, tip) = mutualAspectStory(a, b, hA, hB, isOpp, rel)

                results.add(
                    MutualAspectReading(
                        planetA = a,
                        houseA = hA,
                        aspectFromAToB = offAB,
                        planetB = b,
                        houseB = hB,
                        aspectFromBToA = offBA,
                        relationship = rel,
                        isOpposition = isOpp,
                        involvesHouseLord = involvesLord,
                        yogaTitle = yogaTitle,
                        realLifeDynamic = dynamic,
                        masteryTip = tip
                    )
                )
            }
        }
        return results
    }

    private fun mutualAspectStory(
        a: String,
        b: String,
        hA: Int,
        hB: Int,
        isOpp: Boolean,
        rel: String
    ): Triple<String, String, String> {
        val sorted = listOf(a, b).sorted()
        val key = "${sorted[0]}+${sorted[1]}"
        val axis = if (isOpp) "direct 7th–7th mirror axis" else "special mutual gaze"
        return when (key) {
            "Jupiter+Moon" -> Triple(
                "Gajakesari Mirror (Wisdom ↔ Mind)",
                "Across H$hA ↔ H$hB ($axis), heart and wisdom constantly uplift each other. In real life this brings emotional buoyancy, helpful mentors, respected judgment, and recovery after setbacks.",
                "Trust your steady intuition and invest time in teaching, mentoring, or lifelong learning."
            )
            "Mars+Moon" -> Triple(
                "Chandra-Mangal Axis (Drive ↔ Emotion)",
                "Across H$hA ↔ H$hB ($axis), feelings fuel fearless action — great for earning power, entrepreneurship, and bold ambition, though moods can flare fast when provoked.",
                "Pause for 10 breaths before big replies; channel fire into fitness or building wealth."
            )
            "Jupiter+Saturn" -> Triple(
                "Dharma-Karma Axis (Expansion ↔ Structure)",
                "One of the most mature mutual exchanges in Jyotish (H$hA ↔ H$hB): optimism meets realism. Life may feel slow initially, yet every achievement built under this axis lasts decades.",
                "Combine big vision (Jupiter) with weekly disciplined milestones (Saturn)."
            )
            "Mars+Saturn" -> Triple(
                "Steel & Fire Tension (Speed ↔ Brake)",
                "Across H$hA ↔ H$hB ($axis), urgent desire pushes against cautious reality. Real life feels like pressing gas and brake together — frustrating if rushed, unstoppable once channeled patiently.",
                "Break large battles into structured sprints; watch joint strain, road speed, and heated debates."
            )
            "Saturn+Sun" -> Triple(
                "Authority vs Duty Mirror",
                "Across H$hA ↔ H$hB ($axis), personal pride/leadership faces humble accountability. Relationships with elders, bosses, or father figures teach self-mastery and earned respect.",
                "Lead through quiet consistency rather than seeking instant applause."
            )
            "Jupiter+Venus" -> Triple(
                "Twin Benefic Grace",
                "Across H$hA ↔ H$hB ($axis), wisdom and warmth reinforce comfort, taste, generosity, learning, and harmonious ties. Watch only mild indulgence or over-promising.",
                "Pair enjoyment with clear boundaries and mindful spending."
            )
            "Mercury+Sun" -> Triple(
                "Radiant Intellect Axis",
                "Across H$hA ↔ H$hB ($axis), sharp analytical speech backs visible confidence — helpful for advisory, tech, writing, and leadership communication.",
                "Listen as carefully as you speak so cleverness stays warm."
            )
            "Mars+Venus" -> Triple(
                "Passion & Magnetism Axis",
                "Across H$hA ↔ H$hB ($axis), desire and aesthetic charm amplify romance, creative flair, and strong interpersonal chemistry — balance intensity with tenderness.",
                "Keep creative or relational sparks respectful rather than impulsive."
            )
            "Moon+Saturn" -> Triple(
                "Vish-like Reflective Axis (Mind ↔ Patience)",
                "Across H$hA ↔ H$hB ($axis), emotions take responsibilities seriously — making you dependable and deeply thoughtful, though prone to overthinking during low-energy weeks.",
                "Protect sleep, sunlight, and light joyful routines to keep the mind buoyant."
            )
            else -> {
                val tone = when (rel) {
                    "Natural Friends" -> "supportive two-way dialogue that helps H$hA and H$hB cooperate smoothly in real life."
                    "Natural Tension" -> "dynamic tug-of-war connecting H$hA and H$hB, sharpening awareness through conscious balance."
                    else -> "continuous mutual linkage connecting real-life events of H$hA and H$hB."
                }
                Triple(
                    "Paraspara Drishti ($a ↔ $b)",
                    "Because $a (H$hA) and $b (H$hB) directly exchange glances ($axis), decisions in one house ripple into the other — creating a $tone",
                    "Whenever $a or $b Dasha runs, consciously balance priorities of both H$hA and H$hB."
                )
            }
        }
    }

    fun buildOutgoingAspectBridges(
        occupantNames: List<String>,
        planetHouses: Map<String, Int>
    ): List<OutgoingAspectBridge> {
        val out = mutableListOf<OutgoingAspectBridge>()
        for (p in occupantNames) {
            val h = planetHouses[p] ?: continue
            for (off in aspectOffsets(p)) {
                val targetH = ((h - 1 + off - 1) % 12) + 1
                val targetOcc = PLANET_ORDER.filter { planetHouses[it] == targetH }
                out.add(
                    OutgoingAspectBridge(
                        fromPlanet = p,
                        aspectNumber = off,
                        targetHouse = targetH,
                        targetTitle = HouseLordKnowledge.metaFor(targetH).englishTitle,
                        targetOccupants = targetOcc
                    )
                )
            }
        }
        return out
    }

    fun buildVerdictSummary(
        house: Int,
        lordName: String,
        lordPlacedHouse: Int,
        lordDignity: String,
        lordFn: String,
        occupantNames: List<String>,
        aspectPlanets: List<String>,
        savBindus: Int?,
        hasParivartana: Boolean,
        mutualAspectCount: Int
    ): HouseVerdictSummary {
        var score = 58
        score += when (lordDignity) {
            "Exalted" -> 16
            "Own Sign" -> 13
            "Friendly" -> 7
            "Enemy" -> -6
            "Debilitated" -> -11
            else -> 2
        }
        if (lordPlacedHouse in setOf(1, 4, 5, 7, 9, 10, 11)) score += 6
        if (lordPlacedHouse in setOf(6, 8, 12)) score -= 6
        if (lordFn.contains("Yogakaraka", true)) score += 7
        if (hasParivartana) score += 8
        savBindus?.let { b ->
            score += when {
                b >= 32 -> 10
                b >= 28 -> 6
                b <= 23 -> -7
                else -> 0
            }
        }
        score += occupantNames.count { it in NATURAL_BENEFICS } * 4
        score -= occupantNames.count { it in setOf("Saturn", "Rahu", "Ketu") } * 2
        score += aspectPlanets.count { it in setOf("Jupiter", "Venus") } * 4
        score = score.coerceIn(28, 97)

        val label = when {
            score >= 82 -> "Strong & Blessed"
            score >= 67 -> "Steady & Capable"
            score >= 50 -> "Mixed / Karmic"
            else -> "Needs Patience"
        }
        val driver = when {
            hasParivartana -> "Parivartana Exchange"
            occupantNames.size >= 3 -> "Stellium Focus"
            occupantNames.isNotEmpty() -> "${occupantNames.joinToString("+")} Inside"
            mutualAspectCount > 0 -> "Mutual Aspect Axis"
            else -> "Lord $lordName → H$lordPlacedHouse"
        }
        val meta = HouseLordKnowledge.metaFor(house)
        val oneLine = "Your ${meta.englishTitle} (${house}H) runs as $label ($score/100) — steered mainly by $driver."
        val snapshot = if (occupantNames.isEmpty()) {
            "Quiet house directly managed by $lordName from H$lordPlacedHouse. Real-world outcomes unfold steadily through $lordName's condition, aspects, and active Dasha."
        } else {
            "Active house energized by ${occupantNames.joinToString(", ")}. In everyday life, events here feel tangible, noticeable, and tightly tied to ${HouseLordKnowledge.metaFor(lordPlacedHouse).englishTitle} via lord $lordName."
        }
        return HouseVerdictSummary(score, label, oneLine, snapshot, driver)
    }
}
