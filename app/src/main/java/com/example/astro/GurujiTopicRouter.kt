package com.example.astro

import com.example.firebase.ChatMessage
import com.example.firebase.GurujiMode
import java.util.Locale

/**
 * Exact topic-specific chart, house, planet, karaka, timing, and exclusion plan
 * produced by [GurujiTopicRouter] BEFORE calling Gemini.
 *
 * Golden Rule:
 *   One question -> One relevant analytical framework -> Zero unrelated chart clutter.
 */
data class TopicRoute(
    val primaryDomain: QuestionDomain,
    val crossTopics: List<QuestionDomain>,
    val subFocusLabel: String,
    val selectedDivisions: List<Int>,
    val relevantHouses: List<Int>,
    val supportingHouses: List<Int>,
    val relevantPlanets: List<String>,
    val includeMarriageJaimini: Boolean, // DK + UL (+ A7 when dynamics/perception asked)
    val includeA7: Boolean,
    val includeA11: Boolean,
    val includeAK: Boolean,
    val includeChandraLagna: Boolean,
    val includeTiming: Boolean,
    val includeTransits: Boolean,
    val includeMoonBehavior: Boolean,
    val isReportRequested: Boolean,
    val isFollowUpInherited: Boolean,
    val excludedChartsNote: String,
    val routeBadgeLabel: String
)

/**
 * Dedicated Kotlin Topic Router implementing the strict Topic-Wise Chart Selection System (A–N).
 * Never dumps D1+D2+D4+D7+D9+D10+D12+D20+D24+D30+DK+UL into every answer.
 */
object GurujiTopicRouter {

    private val DIV_LABELS = mapOf(
        1 to "D1", 2 to "D2", 3 to "D3", 4 to "D4", 7 to "D7",
        9 to "D9", 10 to "D10", 12 to "D12", 16 to "D16",
        20 to "D20", 24 to "D24", 30 to "D30", 60 to "D60"
    )

    private val ALL_MAIN_DIVS = listOf(2, 4, 7, 9, 10, 12, 16, 20, 24, 30)

    fun route(
        question: String,
        history: List<ChatMessage>,
        mode: GurujiMode,
        config: GurujiMethodologyConfig
    ): TopicRoute {
        val q = question.lowercase(Locale.US)
        val scores = linkedMapOf<QuestionDomain, Int>()

        fun score(domain: QuestionDomain, weight: Int, keywords: List<String>) {
            val hits = keywords.count { kw ->
                if (kw.endsWith(" ") || kw.startsWith(" ")) q.contains(kw)
                else Regex("""\b${Regex.escape(kw)}\b""").containsMatchIn(q)
            }
            if (hits > 0) scores[domain] = (scores[domain] ?: 0) + hits * weight
        }

        // A. Marriage & Life Partner
        score(
            QuestionDomain.MARRIAGE, 5,
            listOf("wife", "husband", "spouse", "shaadi", "shadi", "marriage", "marry", "wedding", "arranged", "in-laws", "inlaws", "sasural", "patni", "pati", "engagement", "divorce", "marital", "life partner", "manglik", "lagna")
        )
        // B. Love, Romance & Relationships (separate from Marriage!)
        score(
            QuestionDomain.LOVE_ROMANCE, 5,
            listOf("love", "romance", "romantic", "girlfriend", "boyfriend", "gf", "bf", "crush", "dating", "pyaar", "pyar", "affair", "breakup", "ex", "relationship", "feelings", "soulmate", "attraction", "mohabbat")
        )
        // Special phrase: "love marriage" belongs to MARRIAGE (with 5H romantic sub-focus!)
        val isLoveMarriagePhrase = q.contains("love marriage") || q.contains("love-marriage") || q.contains("prem vivah")
        if (isLoveMarriagePhrase) {
            scores[QuestionDomain.MARRIAGE] = (scores[QuestionDomain.MARRIAGE] ?: 0) + 10
            scores.remove(QuestionDomain.LOVE_ROMANCE)
        }

        // C. Career, Job & Profession
        score(
            QuestionDomain.CAREER, 5,
            listOf("career", "job", "naukri", "profession", "promotion", "office", "boss", "salary", "workplace", "corporate", "switch", "interview", "resign", "designation", "designation", "company job")
        )
        // D. Business & Entrepreneurship
        score(
            QuestionDomain.BUSINESS, 5,
            listOf("business", "startup", "venture", "entrepreneur", "vyapar", "shop", "freelance", "agency", "self employed", "company", "client", "trade")
        )
        // E. Money, Wealth & Finances
        score(
            QuestionDomain.WEALTH, 5,
            listOf("rich", "wealth", "money", "paisa", "paise", "income", "earning", "kamai", "saving", "savings", "financial", "finance", "crorepati", "dhana", "ameer", "bank balance", "net worth", "passive income")
        )
        score(
            QuestionDomain.INVESTMENT_RISK, 5,
            listOf("loan", "debt", "karz", "udhaar", "loss", "stock", "share", "equity", "trading", "crypto", "invest", "investment", "sip", "mutual fund", "bankrupt")
        )
        // F. Property, Land & Real Estate
        score(
            QuestionDomain.PROPERTY, 5,
            listOf("property", "land", "plot", "real estate", "zameen", "commercial", "rental", "ancestral", "flat buy", "house buy", "makaan")
        )
        // G. Home, Residence & Vehicles
        score(
            QuestionDomain.HOME, 5,
            listOf("ghar", "home", "residence", "flat", "apartment", "villa", "renovation", "joint family", "nuclear", "shift home")
        )
        score(
            QuestionDomain.VEHICLES, 5,
            listOf("car", "vehicle", "bike", "gaadi", "gadi", "suv", "luxury", "conveyance", "scooter")
        )
        // H. Education & Academics (separate from Career!)
        score(
            QuestionDomain.EDUCATION, 5,
            listOf("education", "study", "studies", "padhai", "degree", "college", "university", "school", "masters", "phd", "course", "subject", "branch", "academic", "scholarship")
        )
        // I. Competitive Exams & Selection
        score(
            QuestionDomain.EXAMS_SELECTION, 6,
            listOf("exam", "exams", "upsc", "ssc", "neet", "jee", "cat", "gate", "govt job", "government job", "sarkari", "selection", "clear exam", "rank", "result", "attempt", "merit", "competitive")
        )
        // J. Children & Progeny
        score(
            QuestionDomain.CHILDREN, 5,
            listOf("child", "children", "baby", "kid", "kids", "bacha", "baccha", "bacche", "progeny", "parenting", "pregnancy", "son", "daughter", "beta", "beti", "santan")
        )
        // K. Foreign Travel & Settlement
        score(
            QuestionDomain.FOREIGN, 5,
            listOf("foreign", "abroad", "visa", "pr", "settlement", "videsh", "overseas", "canada", "usa", "uk", "australia", "europe", "germany", "dubai", "export", "import")
        )
        score(
            QuestionDomain.TRAVEL_RELOCATION, 4,
            listOf("relocate", "relocation", "shift", "hometown", "transfer", "other city", "travel", "journey", "metro", "move out")
        )
        // L. Health & Longevity
        score(
            QuestionDomain.HEALTH, 5,
            listOf("health", "disease", "sick", "illness", "injury", "recovery", "fitness", "sleep", "stress", "burnout", "medical", "digestion", "doctor", "surgery", "bimar", "bimari", "tabiyat", "mental health", "anxiety")
        )
        score(
            QuestionDomain.LONGEVITY, 7,
            listOf("death", "die", "marna", "mrityu", "lifespan", "longevity", "ayu", "age of death", "end of life", "kab marunga")
        )
        // M. Spirituality & Inner Growth
        score(
            QuestionDomain.SPIRITUALITY, 5,
            listOf("spiritual", "spirituality", "meditation", "mantra", "god", "bhakti", "moksha", "guru", "pilgrimage", "temple", "dhyan", "yoga", "sadhana", "adhyatma", "enlightenment", "inner peace")
        )
        // N. Friendship, Social Circle & Family
        score(
            QuestionDomain.SOCIAL, 5,
            listOf("friend", "friends", "dost", "dosti", "social", "circle", "group", "network", "reputation", "fame", "betrayal", "loyalty of friends")
        )
        score(
            QuestionDomain.FAMILY, 4,
            listOf("parent", "parents", "mother", "father", "maa", "mata", "papa", "pita", "sibling", "brother", "sister", "bhai", "behen", "family")
        )
        score(
            QuestionDomain.LEGAL, 5,
            listOf("legal", "court", "case", "lawsuit", "dispute", "contract", "agreement", "lawyer", "judge", "mukadma")
        )
        score(
            QuestionDomain.CREATIVITY, 4,
            listOf("creative", "creativity", "hobby", "art", "music", "writing", "design", "acting", "content", "youtube", "singing", "painting")
        )
        score(
            QuestionDomain.METHODOLOGY, 6,
            listOf("ayanamsha", "lahiri", "bhava chalit", "rectification", "methodology", "verify", "kp", "jaimini", "chandra lagna", "retrograde rule", "exact birth time", "factors analysed")
        )
        score(
            QuestionDomain.TURNING_POINTS, 2,
            listOf("turning point", "overall life", "next 12", "forecast", "bhavishya", "whole life", "complete kundali", "full kundali", "life pattern")
        )

        // Note: avoid generic word "lagna" accidentally matching marriage
        if (q.contains("lagna") && scores[QuestionDomain.MARRIAGE] == 5 &&
            listOf("wife", "husband", "spouse", "shaadi", "shadi", "marriage", "marry", "wedding", "partner").none { q.contains(it) }
        ) {
            scores.remove(QuestionDomain.MARRIAGE)
        }

        // Remove spurious "FOREIGN" hit for "pr" inside words (handled by word boundary, double-check)
        val sortedEntries = scores.entries.sortedByDescending { it.value }

        // Check for short pronoun follow-up inheriting previous user topic (e.g., "aur uska nature?", "kab hogi?", "aur detail mein")
        val isShortFollowUp = sortedEntries.isEmpty() || (
            sortedEntries.first().value <= 4 &&
                q.split(Regex("""\s+""")).size <= 8 &&
                listOf("uska", "uski", "unke", "woh", "wo ", "aur ", "she", "he", "his", "her", "their", "kab", "when", "detail", "more", "why", "kaise", "kaisa", "kaisi").any { q.contains(it) }
            )
        var inheritedDomain: QuestionDomain? = null
        if (isShortFollowUp && sortedEntries.isEmpty()) {
            val lastTopic = history.lastOrNull { !it.topic.isNullOrBlank() }?.topic
            inheritedDomain = domainFromHistoryTopic(lastTopic)
        }

        val primary: QuestionDomain = when {
            sortedEntries.isNotEmpty() -> sortedEntries.first().key
            inheritedDomain != null -> inheritedDomain
            else -> QuestionDomain.GENERAL
        }

        // Cross-topic rule: ONLY combine a secondary topic if BOTH are strongly asked (score >= 4)
        // AND it's a meaningful link (never mix unrelated domains!).
        val primaryScore = sortedEntries.firstOrNull()?.value ?: 0
        val crossTopics = sortedEntries
            .drop(1)
            .filter { (d, s) ->
                s >= 4 &&
                    d != primary &&
                    s >= (primaryScore * 0.6).toInt().coerceAtLeast(4) &&
                    !(primary == QuestionDomain.MARRIAGE && d == QuestionDomain.LOVE_ROMANCE) &&
                    !(primary == QuestionDomain.LOVE_ROMANCE && d == QuestionDomain.MARRIAGE)
            }
            .map { it.key }
            .take(1)

        val allDomains = listOf(primary) + crossTopics

        val isTiming = mode == GurujiMode.PREDICTION || listOf(
            "kab", "when", "timing", "age", "year", "month", "saal", "mahine",
            "2025", "2026", "2027", "2028", "2029", "2030", "dasha", "period",
            "window", "future", "upcoming", "aane wala", "forecast", "predict"
        ).any { q.contains(it) }

        val isReportRequested = listOf(
            "report", "factors analysed", "factors analyzed", "breakdown",
            "full analysis", "detail analysis", "deep analysis", "sab factors", "which charts"
        ).any { q.contains(it) }

        // Build exact topic-wise chart, house, planet, and karaka selection
        val divs = linkedSetOf(1)
        val houses = linkedSetOf<Int>()
        val supportHouses = linkedSetOf<Int>()
        val planets = linkedSetOf<String>()
        var includeMarriageJaimini = false
        var includeA7 = false
        var includeA11 = false
        var includeAK = false
        var includeMoonBehavior = false
        var subFocus = primary.title

        fun applyDomain(d: QuestionDomain, isPrimary: Boolean) {
            when (d) {
                QuestionDomain.MARRIAGE -> {
                    divs += listOf(1, 9)
                    houses += listOf(7)
                    planets += listOf("Venus", "Jupiter")
                    includeMarriageJaimini = true
                    if (isLoveMarriagePhrase || q.contains("love") || q.contains("romance")) {
                        houses += 5
                        subFocus = "Love vs Arranged Marriage & Partner Promise"
                    } else if (q.contains("profession") || q.contains("job") || q.contains("career") || q.contains("kamati") || q.contains("kamata")) {
                        // Wife/spouse profession: derived house from 7th = 4th (10th from 7th), optional D10 labeled as inference
                        supportHouses += listOf(4, 10)
                        divs += 10
                        subFocus = "Spouse Profession & Background (D1+D9; D10 only as spouse-career inference)"
                    } else if (q.contains("kab") || q.contains("when") || q.contains("timing") || q.contains("age")) {
                        subFocus = "Marriage Timing (Promise first, then MD/AD/PD & transits)"
                    } else if (q.contains("nature") || q.contains("kaisi") || q.contains("kaisa") || q.contains("look") || q.contains("appearance") || q.contains("behaviour") || q.contains("behavior") || q.contains("loyalty")) {
                        subFocus = "Future Spouse Nature, Bond & Background"
                    } else if (q.contains("in-law") || q.contains("inlaw") || q.contains("sasural")) {
                        supportHouses += listOf(2, 8)
                        subFocus = "Marital Home & In-Laws Dynamics"
                    }
                    if (listOf("dynamic", "perception", "public", "meeting", "mulaqat", "image", "bond").any { q.contains(it) }) {
                        includeA7 = true
                    }
                }
                QuestionDomain.LOVE_ROMANCE -> {
                    divs += listOf(1, 9)
                    houses += listOf(5, 7)
                    planets += listOf("Venus")
                    // Do NOT automatically add UL / full marriage prediction for pure love/romance questions!
                    includeMarriageJaimini = q.contains("wife") || q.contains("husband") || q.contains("shaadi")
                    if (listOf("emotion", "feel", "mood", "mind", "dil", "man", "attach").any { q.contains(it) }) {
                        includeMoonBehavior = true
                        planets += "Moon"
                    }
                    if (listOf("obsession", "toxic", "breakup", "cheat", "unconventional", "ex").any { q.contains(it) }) {
                        planets += listOf("Rahu", "Ketu")
                    }
                    if (isPrimary) subFocus = "Love, Romance & Relationship Dynamics (not full marriage forecast)"
                }
                QuestionDomain.CAREER -> {
                    divs += listOf(1, 10)
                    houses += listOf(10, 6, 2, 11)
                    supportHouses += 1
                    planets += listOf("Sun", "Saturn", "Mercury", "Jupiter")
                    if (q.contains("promotion") || q.contains("switch") || q.contains("change")) {
                        subFocus = "Career Growth, Switch & Promotion"
                    } else if (q.contains("field") || q.contains("konsa") || q.contains("kaunsa") || q.contains("suitable")) {
                        subFocus = "Best-Fit Career Fields & Role Style"
                    }
                }
                QuestionDomain.BUSINESS -> {
                    divs += listOf(1, 10)
                    houses += listOf(7, 10, 2, 11)
                    supportHouses += 3
                    planets += listOf("Mercury", "Saturn")
                    if (listOf("capital", "fund", "profit", "money", "paisa", "finance", "revenue", "resource").any { q.contains(it) }) {
                        divs += 2
                    }
                }
                QuestionDomain.WEALTH -> {
                    divs += listOf(1, 2)
                    houses += listOf(2, 11, 5, 9, 10)
                    supportHouses += 1
                    planets += listOf("Jupiter", "Venus", "Mercury")
                    if (q.contains("property") || q.contains("asset") || q.contains("real estate") || q.contains("ghar")) {
                        divs += 4
                        houses += 4
                    }
                    if (q.contains("kab") || q.contains("badhegi") || q.contains("when")) {
                        subFocus = "Income Growth & Wealth Timing (D1 + D2)"
                    }
                }
                QuestionDomain.INVESTMENT_RISK -> {
                    divs += listOf(1, 2)
                    houses += listOf(6, 8, 12, 2, 11)
                    planets += listOf("Mercury", "Saturn", "Rahu")
                }
                QuestionDomain.PROPERTY -> {
                    divs += listOf(1, 4)
                    houses += listOf(4, 2, 11)
                    planets += listOf("Mars", "Venus")
                    if (q.contains("dispute") || q.contains("case") || q.contains("ancestral")) {
                        supportHouses += listOf(6, 8)
                    }
                }
                QuestionDomain.HOME -> {
                    divs += listOf(1, 4)
                    houses += 4
                    supportHouses += listOf(2, 12)
                    planets += listOf("Moon", "Venus")
                }
                QuestionDomain.VEHICLES -> {
                    divs += listOf(1, 4, 16)
                    houses += 4
                    supportHouses += listOf(11, 12)
                    planets += "Venus"
                    if (isPrimary) subFocus = "Vehicles, Comforts & Conveyance (D1 + D4 + D16)"
                }
                QuestionDomain.EDUCATION -> {
                    divs += listOf(1, 24)
                    houses += listOf(4, 5, 9)
                    supportHouses += 1
                    planets += listOf("Mercury", "Jupiter")
                    if (listOf("career", "job", "placement", "profession").any { q.contains(it) }) {
                        divs += 10
                        houses += 10
                    }
                }
                QuestionDomain.EXAMS_SELECTION -> {
                    divs += listOf(1, 24)
                    houses += listOf(3, 5, 6, 9, 10, 11)
                    planets += listOf("Sun", "Mercury", "Jupiter", "Saturn")
                    if (listOf("job", "career", "post", "govt", "government", "officer", "ias", "ips").any { q.contains(it) }) {
                        divs += 10
                    }
                }
                QuestionDomain.CHILDREN -> {
                    divs += listOf(1, 7)
                    houses += 5
                    supportHouses += listOf(9, 11)
                    planets += "Jupiter"
                }
                QuestionDomain.FOREIGN -> {
                    divs += 1
                    houses += listOf(9, 12, 7, 4)
                    planets += "Rahu"
                    if (listOf("settle", "settlement", "pr", "stay", "residence", "home").any { q.contains(it) }) {
                        divs += 4
                    }
                    if (listOf("job", "career", "work", "company", "mnc", "office").any { q.contains(it) }) {
                        divs += 10
                        houses += 10
                    }
                    if (listOf("marriage", "wife", "husband", "spouse", "shaadi").any { q.contains(it) }) {
                        divs += 9
                        includeMarriageJaimini = true
                    }
                }
                QuestionDomain.TRAVEL_RELOCATION -> {
                    divs += listOf(1, 4)
                    houses += listOf(3, 4, 9, 12)
                    planets += listOf("Moon", "Rahu")
                }
                QuestionDomain.HEALTH -> {
                    divs += listOf(1, 30)
                    houses += listOf(1, 6, 8, 12)
                    planets += listOf("Sun", "Saturn", "Mars")
                }
                QuestionDomain.LONGEVITY -> {
                    divs += 1
                    houses += listOf(1, 8, 3)
                    planets += "Saturn"
                }
                QuestionDomain.FAMILY -> {
                    divs += listOf(1, 12)
                    houses += listOf(2, 3, 4, 9)
                    planets += listOf("Moon", "Sun")
                }
                QuestionDomain.SOCIAL -> {
                    divs += 1
                    houses += listOf(3, 11, 7)
                    planets += listOf("Mercury", "Jupiter")
                    includeA11 = true
                }
                QuestionDomain.SPIRITUALITY -> {
                    divs += listOf(1, 20)
                    houses += listOf(5, 9, 12)
                    planets += listOf("Jupiter", "Ketu")
                    includeAK = true
                }
                QuestionDomain.LEGAL -> {
                    divs += listOf(1, 30)
                    houses += listOf(6, 7, 8, 10)
                    planets += listOf("Mars", "Saturn", "Mercury")
                }
                QuestionDomain.CREATIVITY -> {
                    divs += 1
                    houses += listOf(3, 5, 11)
                    planets += listOf("Venus", "Mercury", "Moon")
                }
                QuestionDomain.METHODOLOGY -> {
                    divs += listOf(1, 9, 10)
                    houses += listOf(1, 7, 9, 10)
                    includeMarriageJaimini = true
                    includeAK = true
                }
                QuestionDomain.TURNING_POINTS -> {
                    divs += listOf(1, 9, 10)
                    houses += listOf(1, 5, 9, 10, 11)
                    includeAK = true
                }
                QuestionDomain.GENERAL -> {
                    divs += 1
                    houses += listOf(1, 2, 5, 7, 9, 10, 11)
                    includeAK = true
                }
            }
        }

        allDomains.forEachIndexed { idx, d -> applyDomain(d, idx == 0) }

        val selectedDivs = divs.toList().sorted()
        val excludedDivs = ALL_MAIN_DIVS.filter { it !in selectedDivs }
        val isMarriageTopic = primary == QuestionDomain.MARRIAGE || primary == QuestionDomain.LOVE_ROMANCE
        val excludeChandra = isMarriageTopic && config.excludeChandraLagnaInMarriage

        val excludedNote = buildString {
            if (excludedDivs.isNotEmpty()) {
                append("DO NOT use or mention: ${excludedDivs.joinToString(", ") { "D$it" }}")
            }
            if (!includeMarriageJaimini) {
                if (isNotEmpty()) append(" | ")
                append("DO NOT use DK, UL, or marriage indicators")
            }
            if (excludeChandra) {
                if (isNotEmpty()) append(" | ")
                append("DO NOT use Chandra Lagna / Chandra Kundali")
            }
        }

        val badgeParts = buildList {
            add(primary.title.substringBefore(",").substringBefore("&").trim())
            add(selectedDivs.joinToString("+") { DIV_LABELS[it] ?: "D$it" })
            if (includeMarriageJaimini) add("DK+UL")
            if (includeA7) add("A7")
            if (includeA11) add("A11")
            if (isTiming) add("MD/AD/PD")
        }

        return TopicRoute(
            primaryDomain = primary,
            crossTopics = crossTopics,
            subFocusLabel = if (crossTopics.isNotEmpty()) {
                "$subFocus + ${crossTopics.joinToString { it.title }}"
            } else subFocus,
            selectedDivisions = selectedDivs,
            relevantHouses = houses.toList().sorted(),
            supportingHouses = supportHouses.filter { it !in houses }.sorted(),
            relevantPlanets = planets.toList(),
            includeMarriageJaimini = includeMarriageJaimini,
            includeA7 = includeA7,
            includeA11 = includeA11,
            includeAK = includeAK,
            includeChandraLagna = !excludeChandra && (primary != QuestionDomain.MARRIAGE || !config.excludeChandraLagnaInMarriage),
            includeTiming = isTiming,
            includeTransits = isTiming,
            includeMoonBehavior = includeMoonBehavior,
            isReportRequested = isReportRequested,
            isFollowUpInherited = inheritedDomain != null,
            excludedChartsNote = excludedNote,
            routeBadgeLabel = badgeParts.joinToString(" · ")
        )
    }

    private fun domainFromHistoryTopic(topic: String?): QuestionDomain? {
        if (topic.isNullOrBlank()) return null
        val t = topic.lowercase(Locale.US)
        return when {
            t.contains("marriage") || t.contains("spouse") || t.contains("wife") -> QuestionDomain.MARRIAGE
            t.contains("love") || t.contains("romance") -> QuestionDomain.LOVE_ROMANCE
            t.contains("career") || t.contains("job") -> QuestionDomain.CAREER
            t.contains("business") -> QuestionDomain.BUSINESS
            t.contains("wealth") || t.contains("money") -> QuestionDomain.WEALTH
            t.contains("property") -> QuestionDomain.PROPERTY
            t.contains("home") -> QuestionDomain.HOME
            t.contains("education") -> QuestionDomain.EDUCATION
            t.contains("exam") -> QuestionDomain.EXAMS_SELECTION
            t.contains("child") -> QuestionDomain.CHILDREN
            t.contains("foreign") -> QuestionDomain.FOREIGN
            t.contains("health") -> QuestionDomain.HEALTH
            t.contains("spiritual") -> QuestionDomain.SPIRITUALITY
            t.contains("friend") || t.contains("social") -> QuestionDomain.SOCIAL
            else -> null
        }
    }
}
