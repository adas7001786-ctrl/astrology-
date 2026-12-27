package com.example.astro

/**
 * Classical BPHS / Phaladeepika House Metadata, House Group Meanings,
 * Lagna-based Functional Nature, Divisional Chart (D9/D10/etc.) House Guides,
 * and complete 12 x 12 (144) Bhavesha Phala (House Lord in House) real-life readings.
 */
data class HouseMeta(
    val house: Int,
    val sanskritName: String,
    val englishTitle: String,
    val karaka: String,
    val groups: List<String>,
    val purushartha: String,
    val represents: String,
    val d9Meaning: String,
    val d10Meaning: String
)

object HouseLordKnowledge {

    val GROUP_MEANINGS: Map<String, String> = mapOf(
        "Kendra" to "Kendra (1, 4, 7, 10) — Vishnu Sthana: life ke chaar main pillars. Yahan placed ya ruled planets seedha action, status, stability aur visible real-world results dete hain.",
        "Trikona" to "Trikona (1, 5, 9) — Lakshmi Sthana: sabse shubh bhava. Poorva punya, natural luck, grace, intelligence aur inner protection yahin se aati hai.",
        "Dusthana" to "Dusthana (6, 8, 12) — Growth through friction: obstacles, hidden transformation, kharche ya detachment. Par Viparita Raja Yoga ya discipline se yahi houses extraordinary resilience aur breakthroughs dete hain.",
        "Upachaya" to "Upachaya (3, 6, 10, 11) — Growing houses: umar aur effort ke saath inke results better hote jaate hain. Natural malefics (Ma, Sa, Ra, Su) yahan aksar strong grit aur success dete hain.",
        "Maraka" to "Maraka (2, 7) — Transition & partnership triggers: timing mein health caution aur major life/relationship transitions (ya marriage/business activation) ke liye read kiye jaate hain.",
        "Panaphara" to "Panaphara (2, 5, 8, 11) — Sustaining houses: jo Kendra mein shuru hota hai use resources, skills, transformation aur gains ke through stabilize karte hain.",
        "Apoklima" to "Apoklima (3, 6, 9, 12) — Cadent / learning houses: effort, service, higher travel, beliefs aur release ke through growth aur life direction dete hain.",
        "Trishadaya" to "Trishadaya (3, 6, 11) — Desire & competition houses: ambition, hustle, daily battles aur material fulfillment ko fuel karte hain."
    )

    val PURUSHARTHA_MEANINGS: Map<String, String> = mapOf(
        "Dharma (1, 5, 9)" to "Identity, purpose, ethics, creative merit aur life ka true calling — bina tension ke natural flow.",
        "Artha (2, 6, 10)" to "Wealth, practical work, daily discipline, resources aur world mein aapki measurable standing.",
        "Kama (3, 7, 11)" to "Desires, courage, relationships, partnerships, social network aur ambitions ki poorti.",
        "Moksha (4, 8, 12)" to "Inner peace, emotional security, deep transformation, solitude, intuition aur liberation."
    )

    val HOUSES: List<HouseMeta> = listOf(
        HouseMeta(
            house = 1,
            sanskritName = "Tanu Bhava",
            englishTitle = "Self, Body & Life Direction",
            karaka = "Sun (Surya)",
            groups = listOf("Kendra", "Trikona"),
            purushartha = "Dharma (1, 5, 9)",
            represents = "Personality, physical appearance, vitality, temperament, childhood start, confidence, first impression aur poori kundali ka steering wheel.",
            d9Meaning = "D9 Lagna: Shaadi aur maturity (age 30+) ke baad aapka true inner nature, soul strength, self-respect aur partner ko aap kaise dikhte ho.",
            d10Meaning = "D10 Lagna: Aapka workplace persona, professional confidence, work ethic aur office/business mein log aapko kis roop mein pehchante hain."
        ),
        HouseMeta(
            house = 2,
            sanskritName = "Dhana Bhava",
            englishTitle = "Wealth, Family & Speech",
            karaka = "Jupiter (Brihaspati)",
            groups = listOf("Panaphara", "Maraka"),
            purushartha = "Artha (2, 6, 10)",
            represents = "Savings, bank balance, family background, values, speech (boli), food habits, right eye, early education aur self-worth.",
            d9Meaning = "D9 2nd House: Shaadi ke baad family values, shared financial security, spouse ke saath bolne ka tareeka aur domestic sanskar.",
            d10Meaning = "D10 2nd House: Career se jama hone wali savings, salary/fee structure, corporate speech aur client-communication impact."
        ),
        HouseMeta(
            house = 3,
            sanskritName = "Sahaja Bhava",
            englishTitle = "Courage, Skills & Siblings",
            karaka = "Mars (Mangala)",
            groups = listOf("Upachaya", "Apoklima", "Trishadaya"),
            purushartha = "Kama (3, 7, 11)",
            represents = "Self-effort (parakrama), bravery, younger siblings, hands-on skills, writing/media/marketing, short travels, neighbors aur initiative lene ki aadat.",
            d9Meaning = "D9 3rd House: Relationships mein aap kitna effort aur communication dalte ho, courage aur emotional adaptability.",
            d10Meaning = "D10 3rd House: Freelance initiative, sales/media skills, short work trips, new project pitches aur entrepreneurial hustle."
        ),
        HouseMeta(
            house = 4,
            sanskritName = "Sukha Bhava",
            englishTitle = "Home, Mother & Inner Peace",
            karaka = "Moon (Chandra)",
            groups = listOf("Kendra"),
            purushartha = "Moksha (4, 8, 12)",
            represents = "Mother, emotional peace (man ki shanti), ghar/real estate, vehicles, comfort zone, schooling foundation aur inner happiness.",
            d9Meaning = "D9 4th House: Shaadi ke baad ghar ka mahaul, domestic peace, spouse ke saath emotional comfort aur heart-level sukoon.",
            d10Meaning = "D10 4th House: Work satisfaction, base office/work-from-home stability, real-estate/corporate infrastructure aur team foundation."
        ),
        HouseMeta(
            house = 5,
            sanskritName = "Putra Bhava",
            englishTitle = "Intelligence, Love & Children",
            karaka = "Jupiter (Brihaspati)",
            groups = listOf("Trikona", "Panaphara"),
            purushartha = "Dharma (1, 5, 9)",
            represents = "Intellect, creativity, romance/dating, children, poorva punya (past-life merit), mantras, advisory skill aur speculation/investments.",
            d9Meaning = "D9 5th House: Marriage ke andar romance, warmth, children blessing, creative harmony aur poorva punya jo relationship ko bachaye.",
            d10Meaning = "D10 5th House: Strategic intelligence, creative roles, authority/recognition via merit, mentoring, advisory aur portfolio decisions."
        ),
        HouseMeta(
            house = 6,
            sanskritName = "Ari / Ripu Bhava",
            englishTitle = "Work, Health & Obstacles",
            karaka = "Mars & Saturn",
            groups = listOf("Dusthana", "Upachaya", "Apoklima", "Trishadaya"),
            purushartha = "Artha (2, 6, 10)",
            represents = "Daily routine, job/service, competition, debts, legal disputes, immunity/health habits, enemies, pets aur problem-solving grit.",
            d9Meaning = "D9 6th House: Relationships mein friction, daily adjustments, ego clashes, service mindset aur disagreements handle karne ki capacity.",
            d10Meaning = "D10 6th House: Day-to-day corporate grind, job vs business indicator, subordinates, office politics, deadlines aur competition jeetna."
        ),
        HouseMeta(
            house = 7,
            sanskritName = "Yuvati / Kalatra Bhava",
            englishTitle = "Marriage, Partner & Trade",
            karaka = "Venus (Shukra)",
            groups = listOf("Kendra", "Maraka"),
            purushartha = "Kama (3, 7, 11)",
            represents = "Spouse, marriage dynamic, business partnerships, public dealing, contracts, clients, open image aur travel/settlement away from birthplace.",
            d9Meaning = "D9 7th House: Sabse crucial house for actual spouse nature, marital attraction, respect, fairness aur shaadi ka ground-reality dynamic.",
            d10Meaning = "D10 7th House: Business partnerships, client-facing success, public reputation, brand alliances aur trade deals."
        ),
        HouseMeta(
            house = 8,
            sanskritName = "Randhra / Ayur Bhava",
            englishTitle = "Transformation, Occult & Joint Wealth",
            karaka = "Saturn (Shani)",
            groups = listOf("Dusthana", "Panaphara"),
            purushartha = "Moksha (4, 8, 12)",
            represents = "Sudden changes, deep psychology, research/occult/astrology, inheritance, joint finances, insurance, in-laws, secrets aur inner rebirth.",
            d9Meaning = "D9 8th House: Mangalya Sthana — marriage longevity, emotional vulnerability, deep trust, joint finances aur sudden turning points.",
            d10Meaning = "D10 8th House: Research, finance/tax/audit/insurance, hidden politics, sudden career pivots, layoffs or windfall breakthroughs."
        ),
        HouseMeta(
            house = 9,
            sanskritName = "Dharma / Bhagya Bhava",
            englishTitle = "Fortune, Guru & Higher Vision",
            karaka = "Jupiter & Sun",
            groups = listOf("Trikona", "Apoklima"),
            purushartha = "Dharma (1, 5, 9)",
            represents = "Luck (bhagya), higher education, mentors/gurus, father/elders, ethics, philosophy, long-distance/foreign travel aur temple/pilgrimage.",
            d9Meaning = "D9 9th House: Bhagya Uday after marriage — destiny protection, spiritual values shared with spouse aur marriage se milne wala luck.",
            d10Meaning = "D10 9th House: Career luck, senior mentors/bosses, higher qualifications, international projects aur ethical leadership."
        ),
        HouseMeta(
            house = 10,
            sanskritName = "Karma Bhava",
            englishTitle = "Career, Authority & Reputation",
            karaka = "Sun, Saturn, Mercury & Jupiter",
            groups = listOf("Kendra", "Upachaya"),
            purushartha = "Artha (2, 6, 10)",
            represents = "Profession, social status, karma in the world, authority, government/corporate rank, achievements, public name aur life legacy.",
            d9Meaning = "D9 10th House: Relationship ke through social standing, joint dharma/public identity aur mature life purpose.",
            d10Meaning = "D10 10th House: Career ka sabse highest peak! Promotion, leadership, executive power, public prestige aur signature profession."
        ),
        HouseMeta(
            house = 11,
            sanskritName = "Labha Bhava",
            englishTitle = "Gains, Income & Networks",
            karaka = "Jupiter (Brihaspati)",
            groups = listOf("Upachaya", "Panaphara", "Trishadaya"),
            purushartha = "Kama (3, 7, 11)",
            represents = "Cashflow/income, fulfillment of wishes, elder siblings, influential friends, communities, awards, passive/side income aur large networks.",
            d9Meaning = "D9 11th House: Friends/circle ka support after marriage, shared dreams ka poora hona aur emotional-material gains.",
            d10Meaning = "D10 11th House: Salary hikes, bonuses, professional awards, influential network, client pipeline aur career ambitions poori hona."
        ),
        HouseMeta(
            house = 12,
            sanskritName = "Vyaya Bhava",
            englishTitle = "Foreign Lands, Solitude & Moksha",
            karaka = "Saturn (Shani)",
            groups = listOf("Dusthana", "Apoklima"),
            purushartha = "Moksha (4, 8, 12)",
            represents = "Expenses, investments, foreign travel/settlement, sleep & dreams, isolation, hospitals/retreats, behind-the-scenes work, charity aur liberation.",
            d9Meaning = "D9 12th House: Private intimacy (Shaiya Sukha), letting go of ego in marriage, spiritual retreat ya foreign life with spouse.",
            d10Meaning = "D10 12th House: MNC/overseas career, remote/backend work, hospital/NGO/research roles, ya sudden expenses & strategic exits."
        )
    )

    fun metaFor(house: Int): HouseMeta = HOUSES[(house - 1).coerceIn(0, 11)]

    fun divisionalHouseFocus(divisor: Int, house: Int): String {
        val m = metaFor(house)
        return when (divisor) {
            1 -> m.represents
            9 -> m.d9Meaning
            10 -> m.d10Meaning
            2 -> "D2 Hora (Wealth lens) H$house: ${m.englishTitle} ke resources, money mindset aur earning/saving capacity."
            3 -> "D3 Drekkana (Courage/Siblings lens) H$house: ${m.englishTitle} ke context mein willpower, siblings aur bold initiative."
            7 -> "D7 Saptamsha (Children/Creation lens) H$house: ${m.englishTitle} ke context mein progeny, creativity aur legacy projects."
            12 -> "D12 Dwadashamsha (Parents/Roots lens) H$house: ${m.englishTitle} ke context mein maternal/paternal lineage aur ancestral karma."
            24 -> "D24 Siddhamsha (Education lens) H$house: ${m.englishTitle} ke context mein deep learning, degrees aur intellectual mastery."
            30 -> "D30 Trimshamsha (Challenges lens) H$house: ${m.englishTitle} ke context mein stress triggers, discipline aur protection needed."
            60 -> "D60 Shashtiamsha (Past-life lens) H$house: ${m.englishTitle} ke subtle karmic root patterns aur soul refinement."
            else -> m.represents
        }
    }

    /**
     * Classical Parashari Lagna-specific Functional Nature for each of the 7 main planets
     * plus nodes (shadow modifiers).
     */
    fun functionalNature(lagnaSignIndex: Int, planet: String): Pair<String, String> {
        if (planet == "Rahu") {
            return "Shadow Amplifier" to "Jis sign/lord/planet ke saath baithta hai uske results multiply karta hai aur unconventional hunger deta hai."
        }
        if (planet == "Ketu") {
            return "Shadow Detacher" to "Jis house mein hota hai wahan detachment, intuition ya mastery without craving lata hai."
        }
        val owned = ownedHousesFor(lagnaSignIndex, planet)
        val hasTrikona = owned.any { it == 1 || it == 5 || it == 9 }
        val hasKendra = owned.any { it == 4 || it == 7 || it == 10 }
        val hasOnlyDusthana = owned.all { it in setOf(6, 8, 12) }
        val hasDusthana = owned.any { it in setOf(6, 8, 12) }
        val has3611 = owned.any { it in setOf(3, 6, 11) }
        val isMaraka = owned.any { it == 2 || it == 7 }

        // Specific Yogakaraka check per BPHS (same planet rules a Kendra + a Trikona)
        if (hasKendra && hasTrikona && !owned.contains(1) && !hasDusthana) {
            return "Yogakaraka" to "Kendra + Trikona dono rule karta hai — is Lagna ka powerhouse benefic, strong life-elevation deta hai."
        }
        // Lagna lord is always functionally supportive even if second house is dusthana (e.g. Aries Ma, Libra Ve, Taurus Ve)
        if (owned.contains(1)) {
            return "Lagna Lord (Benefic)" to "Self, health aur poori chart direction ka custodian — hamesha native ke survival aur rise ke liye kaam karta hai."
        }
        if (hasTrikona && !hasDusthana && !has3611) {
            return "Functional Benefic" to "Trikona (grace/fortune) ownership ki wajah se yeh planet life mein protection, growth aur merit laata hai."
        }
        if (hasTrikona && hasDusthana) {
            return "Mixed (Trikona+Dusthana)" to "Ek side se luck/merit deta hai, doosri side se effort/delay — iski placement aur dignity decide karti hai kaunsa side dominate karega."
        }
        if (hasOnlyDusthana) {
            return "Functional Malefic" to "Dusthana houses rule karta hai — obstacles/expenses/transformation trigger karta hai, par discipline ya Viparita placement mein breakthroughs deta hai."
        }
        if (isMaraka && !hasTrikona) {
            return if (hasKendra) {
                "Neutral / Maraka" to "Kendra stability + Maraka responsibility: partnerships/wealth activate karta hai, dasha mein health moderation rakhen."
            } else {
                "Maraka / Mixed" to "Wealth/family activate karta hai par health & transitions mein alert rehna chahiye."
            }
        }
        if (has3611 && !hasTrikona && !hasKendra) {
            return "Functional Malefic" to "Trishadaya (3, 6, 11) lordship se desire, hustle aur competition badhata hai — effort se growth deta hai par friction ke saath."
        }
        if (hasKendra && hasDusthana) {
            return "Neutral / Effort" to "Stability ke saath routine challenges bhi laata hai; clean aspect aur dignity se strong pragmatic results deta hai."
        }
        if (hasKendra) {
            return "Neutral (Kendra)" to "Natural benefic ho toh Kendradhipati Dosha se thoda reserved, natural malefic ho toh practical strength & balance deta hai."
        }
        return "Mixed" to "Dignity, placement aur conjunction ke hisaab se customized results deta hai."
    }

    fun ownedHousesFor(lagnaSignIndex: Int, planet: String): List<Int> {
        if (planet == "Rahu" || planet == "Ketu") return emptyList()
        return (1..12).filter { h ->
            val sIdx = (lagnaSignIndex + h - 1) % 12
            AstroConstants.RASHIS[sIdx].lord == planet
        }
    }

    /**
     * Complete 12 x 12 Classical BPHS Bhavesha Phala (House Lord in House) real-life interpretations.
     */
    fun houseLordInHouseReading(
        lordHouse: Int,
        placedHouse: Int,
        lordPlanet: String,
        divisor: Int = 1
    ): String {
        val core = LORD_IN_HOUSE_MATRIX[lordHouse]?.get(placedHouse)
            ?: "H$lordHouse ka lord H$placedHouse mein jaakar dono houses ke karma ko jodta hai."
        val planetFlavor = when (lordPlanet) {
            "Sun" -> "Sun ki wajah se is linkage mein authority, ego clarity aur visibility aati hai."
            "Moon" -> "Moon ki wajah se emotional fluctuations, adaptability aur inner comfort ka direct role rehta hai."
            "Mars" -> "Mars speed, boldness, impatience aur hands-on execution se yeh result activate karta hai."
            "Mercury" -> "Mercury logic, speech, paperwork, trade aur communication skill ke through delivery karta hai."
            "Jupiter" -> "Jupiter wisdom, ethical expansion, mentorship aur graceful protection add karta hai."
            "Venus" -> "Venus charm, relationship harmony, luxury, comfort aur artistic sensitivity ke through manifest hota hai."
            "Saturn" -> "Saturn delay, discipline, repetition aur karmic test ke baad durable, long-term result deta hai."
            else -> ""
        }
        val divNote = when (divisor) {
            9 -> " (D9 lens: Yeh pattern specially marriage, spouse aur age 30+ inner destiny mein dikhega.)"
            10 -> " (D10 lens: Yeh linkage aapke actual career role, promotions aur workplace reputation mein dikhega.)"
            else -> ""
        }
        return "$core $planetFlavor$divNote".trim()
    }

    private val LORD_IN_HOUSE_MATRIX: Map<Int, Map<Int, String>> = mapOf(
        1 to mapOf(
            1 to "Lagna lord in 1st: Self-made personality, strong vitality aur life par natural control. Mushkilein aayein tab bhi aap khud ke dum par bounce back karte ho.",
            2 to "Lagna lord in 2nd: Aapki identity wealth, family responsibilities aur speech ke around revolve karti hai. Life mein finance aur naam apne bolne aur saving habit se banta hai.",
            3 to "Lagna lord in 3rd: Pure hustle aur courage driven life. Haath ke hunar, media, writing, siblings ya frequent short travels se rise milta hai.",
            4 to "Lagna lord in 4th: Dil ghar, maa, property aur mental peace se juda hota hai. Stability tabhi milti hai jab aap apna secure base aur inner calm bana lete ho.",
            5 to "Lagna lord in 5th: Raj Yoga hint — sharp intellect, creativity, romance, mentoring ya bacchon/investments ke zariye badi pehchan milti hai.",
            6 to "Lagna lord in 6th: Life mein competition, daily service, discipline aur problem-solving ka bada role hota hai. Health routine ignore karna nuksan deta hai; structured mehnat se aap rivals ko hara dete ho.",
            7 to "Lagna lord in 7th: Aapki personality partner, marriage aur public/client interactions ke through blossom karti hai. Door ya foreign settlement aur business partnership ke strong chances hote hain.",
            8 to "Lagna lord in 8th: Deep, transformative life journey. Sudden twists, psychology/research/occult talent, aur crisis ke baad rebirth jaisa stronger version ubharta hai.",
            9 to "Lagna lord in 9th: Bahut shubh — strong bhagya, guru/father guidance, higher study aur ethics aapko natural protection aur right-time doors khol kar dete hain.",
            10 to "Lagna lord in 10th: Classic Raj Yoga! Career aur public status hi life ka primary stage hai. Khud ke kaam aur reputation se society mein prominent position banti hai.",
            11 to "Lagna lord in 11th: Strong ambition aur gains ka yoga. Networks, influential dost aur multiple income ideas se life mein steady material expansion milta hai.",
            12 to "Lagna lord in 12th: Solitude, foreign lands, MNCs, spiritual path ya behind-the-scenes work aapki identity ko shape karte hain. Apne birthplace se door aksar zyada sukoon aur growth milti hai."
        ),
        2 to mapOf(
            1 to "2nd lord in 1st: Self-earned wealth — aap apni mehnat, personality aur boli se paise kamate ho. Family expectations ya face/speech par strong focus rehta hai.",
            2 to "2nd lord in 2nd: Wealth preservation, sweet ya firm speech aur family support strong hota hai. Savings grow karna aur assets banana natural aata hai.",
            3 to "2nd lord in 3rd: Earning through own courage, communication, sales, content, tech ya siblings ke saath collaboration. Travel aur skills se paisa aata hai.",
            4 to "2nd lord in 4th: Wealth real estate, vehicles, ghar-based ventures ya maa ke support se judta hai. Domestic peace directly earning efficiency ko boost karti hai.",
            5 to "2nd lord in 5th: Dhana Yoga! Smart investments, education, advisory, creative fields ya speculation/talent se wealth multiply hoti hai.",
            6 to "2nd lord in 6th: Paisa job/service, healthcare, law ya daily grind se aata hai — saath hi loans, family medical kharche ya litigation mein outflow se bachein.",
            7 to "2nd lord in 7th: Spouse, marriage ya business clients/partners ke baad income rise hoti hai. Public-facing trade aur consulting se strong earning.",
            8 to "2nd lord in 8th: Wealth mein sudden ups & downs, joint finances, insurance, tax, inheritance ya partner money ka role. Speech mein softness aur emergency savings zaroori hai.",
            9 to "2nd lord in 9th: Dhana + Bhagya Yoga! Wealth luck, higher learning, foreign links, teaching ya family blessings ke through smoothly flow karti hai.",
            10 to "2nd lord in 10th: Career direct wealth engine hai — professional reputation, corporate leadership ya family business se financial rise.",
            11 to "2nd lord in 11th: High wealth-multiplier Yoga! Savings, network aur multiple cashflow streams ek doosre ko boost karte hain.",
            12 to "2nd lord in 12th: Earning aur expense dono foreign, MNC, hospital, charity ya distant investments se judte hain. Automatic SIP/saving system na ho toh paisa jaldi nikalta hai."
        ),
        3 to mapOf(
            1 to "3rd lord in 1st: Fearless, energetic aur self-driven. Aap cheezon ke liye wait nahi karte — khud initiate karke skills aur travel se progress banate ho.",
            2 to "3rd lord in 2nd: Writing, speaking, media, commerce ya practical skills seedha bank balance mein convert hoti hain. Siblings ke saath money link possible.",
            3 to "3rd lord in 3rd: Exceptional courage, sharp hands-on talent, media/tech grip aur siblings ka support. Mehnat se dheere-dheere strong upward climb.",
            4 to "3rd lord in 4th: Short commutes, local property deals, home-office creative business ya siblings ke ghar se linkage. Mental restlessness manage karna zaroori hai.",
            5 to "3rd lord in 5th: Creative writing, content, design, teaching, romance ya strategic communication se popularity aur satisfaction milta hai.",
            6 to "3rd lord in 6th: Competitive fighter! Hard work, legal/debating/coding skill aur discipline se rivals par jeet; par siblings/neighbors se ego friction se bachein.",
            7 to "3rd lord in 7th: Business partnerships, active sales, client pitches, social media marketing aur active/bold spouse ka indication.",
            8 to "3rd lord in 8th: Courage deep research, troubleshooting, occult ya crisis management mein lagti hai. Risky short-cuts aur impulsive travel decisions avoid karein.",
            9 to "3rd lord in 9th: Effort + Luck combine! Higher learning, publishing, long-distance travel, online reach ya dharma-aligned ventures se breakthrough.",
            10 to "3rd lord in 10th: Self-made career rise — media, marketing, engineering, travel, sales ya entrepreneurship mein continuous hustle se status banta hai.",
            11 to "3rd lord in 11th: Upachaya synergy! Skills, online network aur consistent enterprise se income aur wishlist fulfillment time ke saath steadily grow hote hain.",
            12 to "3rd lord in 12th: Foreign/remote work, behind-the-scenes writing/editing, spiritual sadhana ya distant travels mein energy jaati hai."
        ),
        4 to mapOf(
            1 to "4th lord in 1st: Strong emotional presence, maa ke sanskar aur home/comfort se deep connection. Log aapko nurturing par emotionally sensitive samajhte hain.",
            2 to "4th lord in 2nd: Real estate, vehicles, family legacy aur mother ke through financial security. Ghar aur khane-peene ki luxury pasand hoti hai.",
            3 to "4th lord in 3rd: Home/property se related movement, short travels, siblings ka comfort par impact ya skill-based home ventures.",
            4 to "4th lord in 4th: Strong emotional foundation, peaceful home environment, property/vehicle sukha aur academic depth (especially agar benefic ho).",
            5 to "4th lord in 5th: Raja Yoga touch! Emotional peace creative talent, good higher schooling, children happiness aur advisory wisdom ke through aata hai.",
            6 to "4th lord in 6th: Ghar/maa ki responsibilities, property loans, relocation ya daily work stress se peace test hoti hai — par service sector/healthcare mein achha grip milta hai.",
            7 to "4th lord in 7th: Spouse aur marriage se emotional base aur comfort milta hai. Relocation, real estate partnership ya client-facing home/luxury business.",
            8 to "4th lord in 8th: Emotional depth aur occasional home/property shifts ya inheritance surprises. Inner peace meditation, privacy aur healthy boundaries se milti hai.",
            9 to "4th lord in 9th: Bhagya-backed comfort! Fortune, higher studies, father/guru blessings aur peaceful long journeys ya overseas home.",
            10 to "4th lord in 10th: Strong Kendra-Kendra link — career mein property, education, vehicles, management ya stability build karna. Kaam se naam aur sukh dono.",
            11 to "4th lord in 11th: Gains through real estate, family support, education, vehicles ya networks. Dreams aur lifestyle upgrades poori hone ki capacity.",
            12 to "4th lord in 12th: Apne birthplace se door ya foreign land mein zyada sukoon aur ghar banne ke yog. Privacy aur peaceful sanctuary zaroori hai."
        ),
        5 to mapOf(
            1 to "5th lord in 1st: Natural intellect, leadership charm, creative aura aur strong poorva punya. Dimag aur instincts se badi problems solve karte ho.",
            2 to "5th lord in 2nd: Dhana Yoga! Education, advisory, creative arts, finance ya children ke through wealth accumulation aur polished speech.",
            3 to "5th lord in 3rd: Sharp creative writing, communication, teaching, coding/design ya self-initiated startups. Hobbies ko skill mein badalte ho.",
            4 to "5th lord in 4th: Academic success, loving home atmosphere, emotional intelligence aur real-estate/education sector mein comfort.",
            5 to "5th lord in 5th: Brilliant intellect, artistic/mantra power, children blessings aur wise decision-making — life mein right mentorship milti hai.",
            6 to "5th lord in 6th: Intelligence problem-solving, analytics, medicine, law ya competitive exams mein chamakti hai; bas love/speculation mein overthinking & risks control karein.",
            7 to "5th lord in 7th: Love-marriage ya deeply romantic/intelligent partner ke strong yog! Creative business partnerships aur advisory roles mein success.",
            8 to "5th lord in 8th: Deep research genius — astrology, psychology, data/forensics, occult ya hidden markets mein uncanny insight. Emotional love-life aur speculation mein patience rakhein.",
            9 to "5th lord in 9th: Top-class Lakshmi-Trikona Yoga! Grace, higher studies, spiritual wisdom, foreign opportunities aur luck aapka naturally saath dete hain.",
            10 to "5th lord in 10th: Classic Raj Yoga! Career merit, intelligence, leadership, teaching, strategy ya brand creation se peak recognition dilata hai.",
            11 to "5th lord in 11th: Powerful Dhana & Wish-fulfillment Yoga! Creative projects, smart investments, mentors aur children/students ke through gains.",
            12 to "5th lord in 12th: Imagination aur intuition abroad, research labs, film/music, spirituality ya backend creative ventures mein chamakti hai."
        ),
        6 to mapOf(
            1 to "6th lord in 1st: Fighter energy — challenges aapko tough aur sharper banate hain. Immunity, stress management aur ego conflicts mein conscious balance zaroori hai.",
            2 to "6th lord in 2nd: Service/job, finance/law ya healthcare se earning. Family disputes ya sharp speech aur dental/diet issues se care rakhein.",
            3 to "6th lord in 3rd: Upachaya powerhouse! Hard work, grit aur sharp tactical communication se competition jeet jaate ho; siblings ke saath occasional rivalry.",
            4 to "6th lord in 4th: Home loan, vehicle maintenance, relocation ya workplace stress ghar ka sukoon disturb kar sakta hai — clear boundaries & routine peace protect karte hain.",
            5 to "6th lord in 5th: Competitive exams, legal/analytical intellect aur problem-solving strong. Speculation, impulsive romance aur gut-health mein caution rakhein.",
            6 to "6th lord in 6th: Strong resilience (Harsha/Viparita angle) — enemies, debts aur workplace politics ko systematized discipline se handle kar lete ho.",
            7 to "6th lord in 7th: Relationships aur business partnerships mein service, practical adjustments ya legal/ego tests aa sakte hain. Clear communication aur patience marriage bachata hai.",
            8 to "6th lord in 8th: Viparita Raja Yoga (Harsha)! Sudden obstacles, health/legal crises ke beech se hidden victory, research mastery ya recovery milti hai.",
            9 to "6th lord in 9th: Beliefs ya elders/boss ke saath ideological debates; foreign service, higher legal/medical studies aur principled struggle ke baad rise.",
            10 to "6th lord in 10th: Competitive career ladder! Corporate service, law, medicine, audit, engineering ya crisis management mein strong name milta hai.",
            11 to "6th lord in 11th: Work grind, solving client problems, service jobs aur competitive industries se consistent monetary gains milte hain.",
            12 to "6th lord in 12th: Viparita Raja Yoga (Harsha)! Rivals khud hi peeche hat jaate hain, foreign service/MNC/hospital roles suit karte hain; bas sleep & hidden expenses balance karein."
        ),
        7 to mapOf(
            1 to "7th lord in 1st: Marriage/partner aur public identity poori personality ko define karte hain. Charming, relationship-focused nature; partner ki thinking strongly influence karti hai.",
            2 to "7th lord in 2nd: Spouse ya business partner family wealth, values aur stability badhate hain. Joint finances aur family-supported marriage possible.",
            3 to "7th lord in 3rd: Partner ke saath communication, media, short trips ya shared ventures strong rehte hain; meeting siblings/friends/online network ke through ho sakti hai.",
            4 to "7th lord in 4th: Emotional comfort, property aur domestic life spouse se closely judti hai. Caring, home-oriented marriage aur local business base.",
            5 to "7th lord in 5th: Strong love-marriage / romantic chemistry yoga! Educated, creative ya intelligent spouse; partnership mein warmth aur playful vibe.",
            6 to "7th lord in 6th: Shaadi ya business partner daily routine, work, ya practical adjustments ke around revolve kar sakta hai. Ego clash se bachein; service/health field partner possible.",
            7 to "7th lord in 7th: Direct stability in partnerships! Independent trade, public respect, loyal marriage dynamic (provided no harsh malefic affliction).",
            8 to "7th lord in 8th: Intense, karmic, transformative marriage. Joint assets/in-laws important hote hain; trust, honesty aur emotional patience se rishta deeply bond karta hai.",
            9 to "7th lord in 9th: Lucky marriage! Spouse, long travel, ethical philosophy ya foreign link bhagya uday laate hain. Mentor-like supportive partner.",
            10 to "7th lord in 10th: Power-couple / career-partner yoga! Marriage ke baad status rise hota hai ya partner khud ambitious aur career-oriented hota hai.",
            11 to "7th lord in 11th: Gains through spouse, clients aur alliances! Partner social circle, friendship aur financial goals ko boost karta hai.",
            12 to "7th lord in 12th: Foreign/cross-cultural spouse, long-distance phase, overseas settlement after marriage ya intensely private spiritual bond."
        ),
        8 to mapOf(
            1 to "8th lord in 1st: Intense magnetism, deep intuition aur transformative life chapters. Health/routine discipline rakhein; research aur crisis mastery aapkii superpower hai.",
            2 to "8th lord in 2nd: Sudden shifts in savings, inheritance/insurance gains ya family secrets. Soft speech aur steady financial buffers bohot help karte hain.",
            3 to "8th lord in 3rd: Investigative writing, coding, mystery/occult media ya sudden travel shifts. Impulsive courage ki jagah calm strategy use karein.",
            4 to "8th lord in 4th: Inner transformation, property surprises/renovation, deep psychology aur emotional turbulence ke baad mature calm.",
            5 to "8th lord in 5th: Deep occult/research/data-science intellect aur unconventional creative edge. Speculation/gambling se safe distance rakhein.",
            6 to "8th lord in 6th: Viparita Raja Yoga (Sarala)! Tough challenges ke baad unexpected victory, debt-clearance ya competitors par dramatic turnaround.",
            7 to "8th lord in 7th: Deep karmic lessons in partnerships — shared finances, transparency aur emotional depth essential hai. Research/insurance/foreign trade partnerships fit well.",
            8 to "8th lord in 8th: Strong Sarala Viparita yoga — longevity, psychic/research depth, sudden inheritance ya rebirth after major setbacks.",
            9 to "8th lord in 9th: Unconventional philosophy, interest in tantra/astrology/higher mysteries, foreign transformation ya testing phases with elders/teachers.",
            10 to "8th lord in 10th: Career pivots, research/finance/audit/tech-security/crisis management roles aur deep behind-the-scenes authority.",
            11 to "8th lord in 11th: Sudden windfalls, commission/royalty/insurance/research income aur intense karmic shifts through friend circles.",
            12 to "8th lord in 12th: Viparita Raja Yoga (Sarala)! Deep spiritual awakening, foreign transformation, hidden protection during tough phases; sleep & rest protect vitality."
        ),
        9 to mapOf(
            1 to "9th lord in 1st: Blessed personality! Natural grace, ethical outlook, leadership respect aur life mein sahi time par luck ka support milta hai.",
            2 to "9th lord in 2nd: Lucky wealth & wise speech! Family blessings, higher learning, advisory ya righteous work se steady financial rise.",
            3 to "9th lord in 3rd: Fortune wakes up through self-effort, writing, publishing, media, marketing aur short/long travels. Khud ki mehnat hi bhagya banti hai.",
            4 to "9th lord in 4th: Sukha + Bhagya Yoga! Peaceful home, good property/vehicles, educated mother aur comfort-aligned luck.",
            5 to "9th lord in 5th: Elite Trikona Raj Yoga! Brilliant wisdom, creative luck, strong intuition, worthy mentors aur children blessings.",
            6 to "9th lord in 6th: Luck service, law, medicine, daily discipline ya challenges solve karke activate hoti hai. Foreign service jobs suit well.",
            7 to "9th lord in 7th: Fortunate marriage & trade! Spouse ya client alliances bhagya uday (rise) laate hain; ethical public partnerships.",
            8 to "9th lord in 8th: Deep philosophical quest, occult/astrology mastery, sudden overseas twists aur inheritance/research luck after initial tests.",
            9 to "9th lord in 9th: Strongest Dharmic protection! Higher studies, guru grace, global travels aur unshakeable optimism & integrity.",
            10 to "9th lord in 10th: Classic Dharma-Karmadhipati Raj Yoga! Luck + Career ek saath peak par — high authority, respected status aur ethical impact.",
            11 to "9th lord in 11th: Fortune + Gains jackpot! Mentors, higher knowledge, foreign connections aur networks se badi ambitions poori hoti hain.",
            12 to "9th lord in 12th: Overseas higher education/settlement, spiritual pilgrimage, Ashram/NGO connection aur unseen divine protection abroad."
        ),
        10 to mapOf(
            1 to "10th lord in 1st: Self-made career authority! Aap khud apna brand ho — leadership, entrepreneurship aur visible public identity strong hoti hai.",
            2 to "10th lord in 2nd: Career wealth-generation aur speech/finance/family business ke around ghumta hai. Salary, consulting ya assets steadily build hote hain.",
            3 to "10th lord in 3rd: Career powered by communication, tech, media, sales, marketing, design, writing ya brave solo initiatives.",
            4 to "10th lord in 4th: Career tied to real estate, architecture, vehicles, education, hospitality, management ya peaceful base stability.",
            5 to "10th lord in 5th: Strong Raj Yoga! Advisory, teaching, product/creative strategy, finance/investments ya merit-driven executive leadership.",
            6 to "10th lord in 6th: Service/job specialization! Healthcare, law, engineering, analytics, operations ya competitive corporate climbing.",
            7 to "10th lord in 7th: Client-facing career, business partnerships, consulting, diplomacy, trade ya joint ventures with spouse/partners.",
            8 to "10th lord in 8th: Research, finance, tax, insurance, cybersecurity, surgery, astrology ya major career reinventions; hidden authority.",
            9 to "10th lord in 9th: Dharma-Karmadhipati Yoga! High ethics, mentoring, higher education, law, global/travel roles aur lucky senior sponsorships.",
            10 to "10th lord in 10th: Career peak stability! Strong focus, long-lasting mastery, institutional respect aur recognizable social status.",
            11 to "10th lord in 11th: Power-Gains Yoga! Career directly high income, influential networks, promotions aur big-scale ambitions fulfil karta hai.",
            12 to "12th house career: MNCs, overseas work, remote roles, research, hospitals, retreats, cinema/arts ya behind-the-scenes leadership."
        ),
        11 to mapOf(
            1 to "11th lord in 1st: Driven by goals, social charm aur earning instincts. Khud ke charisma aur networking se opportunities kheench laate ho.",
            2 to "11th lord in 2nd: Gains convert smoothly into savings & family assets! Multiple streams of earning aur practical financial sense.",
            3 to "11th lord in 3rd: Income via communication, social media, sales, siblings, freelance skills aur brave marketing hustle.",
            4 to "11th lord in 4th: Financial gains via property, vehicles, comfort/home businesses, education aur emotional stability.",
            5 to "11th lord in 5th: Dhana Yoga! Gains from creativity, smart investments, knowledge, mentorship, entertainment ya children.",
            6 to "11th lord in 6th: Gains come through consistent service, job promotions, solving problems, healthcare/law ya competitive hustle.",
            7 to "11th lord in 7th: Income & dreams flourish through spouse, clients, contracts, trade alliances aur public popularity.",
            8 to "11th lord in 8th: Sudden/non-linear gains — commission, insurance, research, inheritance, occult ya partner funds; steady budgeting helps.",
            9 to "11th lord in 9th: Lucky gains! Higher studies, mentors, publishing, foreign contacts aur righteous networks bring abundance.",
            10 to "11th lord in 10th: Career rewards, executive promotions, awards aur influential network ek saath high status banate hain.",
            11 to "11th lord in 11th: Super strong Labha! Elder siblings, loyal circle, fulfilled goals aur compounding income growth over time.",
            12 to "12th house gains: Foreign/MNC income, digital exports, investments, spiritual/charity returns ya high lifestyle expenses balanced by global inflow."
        ),
        12 to mapOf(
            1 to "12th lord in 1st: Introspective, imaginative, spiritually inclined ya foreign-connected personality. Quiet recharge aur birthplace se door growth suit karta hai.",
            2 to "12th lord in 2nd: Expenses or income tied to foreign, investments, luxury, charity ya health. Budget automation financial peace rakhti hai.",
            3 to "12th lord in 3rd: Creative behind-the-scenes writing/editing, foreign short trips, spiritual reading ya distant siblings connection.",
            4 to "12th lord in 4th: Strong relocation / overseas home yog! Peace milta hai private, calm aur uncluttered sanctuary mein.",
            5 to "12th lord in 5th: Vivid imagination, cinema/music/poetry/spiritual mantra talent; romance aur speculation mein illusion se bachkar clarity rakhein.",
            6 to "12th lord in 6th: Viparita Raja Yoga (Vimala)! Expenses aur secret rivals control mein aate hain; foreign service, hospital, NGO ya backend job shine karti hai.",
            7 to "12th lord in 7th: Foreign/cross-cultural spouse, distance phase ya deeply private/spiritual partnership; foreign trade clients flourish.",
            8 to "12th lord in 8th: Viparita Raja Yoga (Vimala)! Deep occult/mystic intuition, protection during crises aur strong karmic release.",
            9 to "12th lord in 9th: Spiritual journeys, overseas higher study, global philosophy aur charitable mentors jo perspective badalte hain.",
            10 to "12th lord in 10th: Career tied to MNCs, overseas markets, remote tech, hospitals, retreats, research ya backend strategy.",
            11 to "12th lord in 11th: Gains via foreign networks, exports, remote clients ya charity/spiritual circles; income aati hai par smart reinvestment zaroori hai.",
            12 to "12th lord in 12th: Strong Vimala Viparita Yoga — spiritual liberation, peaceful sleep, overseas comfort aur detached mastery over expenses."
        )
    )
}
