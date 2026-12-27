package com.example.astro

/**
 * Classical BPHS / Saravali / Phaladeepika Planet-in-House (9 x 12 = 108),
 * Planetary Conjunction / Yuti Phala (all 36 pairs),
 * Graha Drishti (aspect) real-life effects, and Planetary Maturation Ages.
 */
data class PlanetHouseInsight(
    val result: String,
    val how: String,
    val caution: String
)

data class YutiPairInsight(
    val yogaName: String,
    val combinedResult: String,
    val watchOut: String
)

object PlanetYutiKnowledge {

    /** Classical Nisargayu / Graha Vayasa maturation ages. */
    val MATURATION_AGES: Map<String, Int> = mapOf(
        "Jupiter" to 16,
        "Sun" to 22,
        "Moon" to 24,
        "Venus" to 25,
        "Mars" to 28,
        "Mercury" to 32,
        "Saturn" to 36,
        "Rahu" to 42,
        "Ketu" to 48
    )

    val PLANET_CORE_THEMES: Map<String, String> = mapOf(
        "Sun" to "soul, ego, authority, father, vitality & leadership",
        "Moon" to "mind, emotions, mother, peace, adaptability & intuition",
        "Mars" to "action, courage, anger, land/property, execution & drive",
        "Mercury" to "intellect, speech, business, logic, writing & analysis",
        "Jupiter" to "wisdom, luck, mentors, expansion, ethics & protection",
        "Venus" to "love, spouse, luxury, arts, harmony & comfort",
        "Saturn" to "discipline, delay, karma, patience, structure & endurance",
        "Rahu" to "obsession, unconventional ambition, foreign & amplification",
        "Ketu" to "detachment, mastery, spiritual insight, past-life skill & release"
    )

    fun planetInHouse(planet: String, house: Int): PlanetHouseInsight {
        return PLANET_IN_HOUSE[planet]?.get(house) ?: PlanetHouseInsight(
            result = "$planet H$house ke topics ko activate karke apne natural themes (${PLANET_CORE_THEMES[planet] ?: "energy"}) se jodta hai.",
            how = "Is planet ki dignity, lordship aur Dasha window decide karti hai ki results kitne smooth ya challenging honge.",
            caution = "Conjunctions aur aspects ke saath mila kar hi final conclusion lein."
        )
    }

    fun conjunctionInsight(planetA: String, planetB: String): YutiPairInsight {
        val key = listOf(planetA, planetB).sorted().joinToString("+")
        return YUTI_PAIRS[key] ?: YutiPairInsight(
            yogaName = "$planetA + $planetB Yuti",
            combinedResult = "Dono planets ek hi house mein milkar ek shared life story chalate hain.",
            watchOut = "Strength aur degrees check karein ki kaunsa planet lead kar raha hai."
        )
    }

    fun aspectEffectSummary(aspectingPlanet: String, house: Int): String {
        val hName = HouseLordKnowledge.metaFor(house).englishTitle
        return when (aspectingPlanet) {
            "Jupiter" -> "Jupiter ki Drishti Amrit/protection jaisi kaam karti hai — $hName mein wisdom, right timing, ethical growth aur hidden safety cushion laati hai."
            "Saturn" -> "Saturn ki Drishti $hName mein delays, seriousness, extra responsibility aur realism laati hai — par mehnat & patience se rock-solid, durable result deti hai."
            "Mars" -> "Mars ki Drishti $hName mein urgency, raw drive, boldness aur heat add karti hai — action accelerate hota hai par impatience/ego clash control karna zaroori hai."
            "Sun" -> "Sun ki Drishti $hName ko spotlight, authority, clarity aur self-respect deti hai; ego dominance ko warmth se balance karein."
            "Moon" -> "Moon ki Drishti $hName mein emotional sensitivity, public softness aur adaptability laati hai; mood-based decisions avoid karein."
            "Mercury" -> "Mercury ki Drishti $hName mein analysis, logic, negotiation aur communication skill inject karti hai."
            "Venus" -> "Venus ki Drishti $hName ko charm, harmony, artistic refinement, comfort aur diplomatic smoothness deti hai."
            "Rahu" -> "Rahu (optional dual-tradition aspect) $hName mein out-of-the-box ambition, foreign flavor aur hunger amplify karta hai."
            "Ketu" -> "Ketu (optional dual-tradition aspect) $hName mein detachment, laser focus aur unexpected spiritual/analytical clarity laata hai."
            else -> "$aspectingPlanet ki Drishti $hName ke themes ko modify karti hai."
        }
    }

    fun aspectOnOccupantNote(aspectingPlanet: String, occupantPlanet: String): String {
        val key = listOf(aspectingPlanet, occupantPlanet).sorted().joinToString("+")
        val yoga = YUTI_PAIRS[key]?.yogaName ?: "$aspectingPlanet ↔ $occupantPlanet"
        val tone = when (aspectingPlanet) {
            "Jupiter" -> "blessings aur restraint"
            "Saturn" -> "discipline aur delay-test"
            "Mars" -> "heat aur urgency"
            "Venus" -> "grace aur comfort"
            "Mercury" -> "analysis aur clarity"
            "Sun" -> "ego clarity aur authority"
            "Moon" -> "emotional flow"
            "Rahu" -> "amplification aur curiosity"
            "Ketu" -> "detachment aur sharp focus"
            else -> "influence"
        }
        return "$aspectingPlanet → $occupantPlanet ($yoga tone): $occupantPlanet ke results mein $tone add karta hai."
    }

    private val PLANET_IN_HOUSE: Map<String, Map<Int, PlanetHouseInsight>> = mapOf(
        "Sun" to mapOf(
            1 to PlanetHouseInsight("Strong self-respect, natural leader aura aur commanding presence.", "Aap room mein bina force kiye center stage le lete ho; health/vitality strong rehti hai jab routine active ho.", "Over-ego, impatience ya hair/heat sensitivity ko humility aur hydration se balance karein."),
            2 to PlanetHouseInsight("Dignified, authoritative voice aur family status/values par garv.", "Wealth government, leadership, family legacy ya clear decisive speech se banti hai.", "Speech harsh na ho aur ego clashes family finances ko impact na karein."),
            3 to PlanetHouseInsight("Fearless initiative, brave decisions aur strong willpower.", "Marketing, media, leadership writing ya bold solo projects se rise milta hai.", "Younger siblings/neighbors ke saath dominating tone se bachein."),
            4 to PlanetHouseInsight("Home aur inner world mein authority/pride; strong self-reliance.", "Ghar ya workplace base mein aap leader/decision-maker bante ho; real estate/admin roles suit karte hain.", "Mother/home front par warmth badhayein — sirf duty nahi, softness bhi dikhayein."),
            5 to PlanetHouseInsight("Sharp dignified intellect, creative pride aur mentor mindset.", "Strategy, politics, teaching, leadership advisory ya smart merit-based work se recognition.", "Romance aur ego mein balance rakhein; bachon par expectations halka rakhein."),
            6 to PlanetHouseInsight("Classic Upachaya Sun — rivals par natural jeet aur administrative stamina.", "Government exams, medicine, law, operations ya competitive roles mein steady respect milti hai.", "Burnout, acidity/BP aur superiors se needless tug-of-war avoid karein."),
            7 to PlanetHouseInsight("Independent, proud aur ambitious partner/public image.", "Public-facing authority, corporate deals ya senior clientele ke through pehchan banti hai.", "Marriage mein 'main sahi hoon' wali battle ko mutual respect se replace karein."),
            8 to PlanetHouseInsight("Deep investigative mind, quiet resilience aur sudden leadership moments.", "Research, audit, government intelligence, occult ya inheritance/tax domains mein grip.", "Father/authority friction, stress aur eyes/vitality rest par dhyaan dein."),
            9 to PlanetHouseInsight("Righteous vision, principled father/mentor impact aur strong destiny light.", "Higher studies, law, governance, ethics, international roles ya guru lineage se growth.", "Rigid opinions ki jagah doosron ke view ko sunna bhagya double karta hai."),
            10 to PlanetHouseInsight("Digbala Sun! Peak authority, visibility, leadership aur career pride.", "Executive roles, government/admin, business ownership ya public reputation se unstoppable recognition.", "Work-life ego balance rakhein; success ko humility se hold karein."),
            11 to PlanetHouseInsight("Influential network, powerful seniors aur steady ambition fulfillment.", "Top mentors, authoritative friends aur big-ticket leadership roles se income & prestige.", "Comparison ya pride friendship ko distance na kare."),
            12 to PlanetHouseInsight("Foreign/MNC leadership, spiritual dignity aur behind-the-scenes power.", "Overseas roles, hospitals, research centers, luxury/retreat work ya solo creative authority.", "Self-doubt, sleeplessness aur father/authority distance ko mindful clarity se handle karein.")
        ),
        "Moon" to mapOf(
            1 to PlanetHouseInsight("Expressive, caring, intuitive aur emotionally magnetic personality.", "Log aapse naturally safe feel karte hain; mood & public perception directly energy shift karte hain.", "Over-sensitivity aur mood swings ko grounding morning habits se balance karein."),
            2 to PlanetHouseInsight("Sweet empathetic speech, family attachment aur flowing wealth.", "Food/hospitality, care, communication, dairy/liquids ya public-facing trade se earning.", "Emotional spending aur over-worrying about money control karein."),
            3 to PlanetHouseInsight("Creative imagination, travel love aur expressive communication.", "Writing, journalism, design, content, short commutes aur people-friendly marketing mein shine.", "Decisions mood ke bharose na chhodein; consistency superpower banegi."),
            4 to PlanetHouseInsight("Digbala Moon! Deep emotional radar, loving home longing aur nurturing aura.", "Comfort, mother bond, peaceful interiors, real estate/education ya community roles se sukoon.", "Over-attachment aur nostalgic brooding se bahar niklein."),
            5 to PlanetHouseInsight("Poetic, romantic, intuitive mind aur warm creative flair.", "Teaching, arts, counseling, storytelling, love marriage vibes aur children ke saath deep bond.", "Over-idealizing romance ya speculative stress avoid karein."),
            6 to PlanetHouseInsight("Helpful service instinct aur emotional sensitivity to daily stress.", "Healthcare, hospitality, HR, therapy, caregiving ya daily routine support roles fit best.", "Worry/anxiety digestion aur sleep ko effect na kare — daily calm walk zaroori hai."),
            7 to PlanetHouseInsight("Charming, people-loving public image aur emotionally expressive partner.", "Client care, hospitality, diplomacy, marriage focus aur frequent travel partnerships.", "Partner ke mood ko apna mood mat banne dein — healthy emotional boundaries rakhein."),
            8 to PlanetHouseInsight("Intense psychic intuition, deep empathy aur transformative emotions.", "Psychology, occult, astrology, therapy, research ya crisis care mein uncanny grasp.", "Hidden fear/overthinking aur sleep restlessness ko meditation/journaling se clear karein."),
            9 to PlanetHouseInsight("Kind philosophical mind, wanderlust aur compassionate faith.", "Higher learning, overseas journeys, teaching, cultural exchange aur spiritual devotion.", "Emotional restlessness ko structured study & mentor advice se guide karein."),
            10 to PlanetHouseInsight("Visible, adaptable aur people-centric career reputation.", "Public relations, media, hospitality, healthcare, HR, travel ya customer-led business mein chamak.", "Job/role changes frequent ho sakte hain — long-term anchor chunein."),
            11 to PlanetHouseInsight("Warm social circle, popular reputation aur flowing side-gains.", "Communities, events, women-led or public networks, trade aur creative collaborations se labh.", "Friends se over-expectations aur emotional lending avoid karein."),
            12 to PlanetHouseInsight("Rich dream life, vivid intuition, foreign connection aur peaceful solitude love.", "Overseas living, remote creative roles, therapy, hospitals, retreat/spiritual spaces suit well.", "Late-night overthinking, isolation aur escapism ko healthy sleep routine se manage karein.")
        ),
        "Mars" to mapOf(
            1 to PlanetHouseInsight("Bold, fearless, athletic aur action-first personality.", "Aap challenges ko seedha face karte ho; independent ventures, sports, tech ya leadership naturally suit.", "Anger spikes, impulsiveness aur head-injuries/heat control karein. (Manglik check)"),
            2 to PlanetHouseInsight("Direct, forceful speech aur high drive to earn & protect family.", "Property, defense, engineering, finance, tools ya bold sales ke through kamai.", "Bitter/blunt words relationships kharab kar sakte hain — pause before reacting. (Manglik check)"),
            3 to PlanetHouseInsight("Prime Upachaya Mars! Unstoppable courage, hustle aur competitive victory.", "Engineering, sports, entrepreneurship, media, coding, marketing aur decisive actions se massive rise.", "Risky speeding ya siblings se unnecessary ego fight avoid karein."),
            4 to PlanetHouseInsight("Protective, intense home drive aur strong land/vehicle desire.", "Real estate, construction, defense, interiors ya technical home/office setup se gain.", "Ghar ke andar anger/friction mat laayein; physical workout se extra energy drain karein. (Manglik check)"),
            5 to PlanetHouseInsight("Sharp, quick, competitive intellect aur passionate romantic drive.", "Tech/engineering strategy, sports, surgery, design, debate ya decisive problem solving.", "Impulsive romance, anger with kids ya risky trading/speculation se door rahein."),
            6 to PlanetHouseInsight("Super strong Upachaya Mars! Fierce fighter who crushes rivals & hurdles.", "Law, surgery, defense, coding, competitive exams, corporate turnaround aur fitness mein peak results.", "BP/inflammation, injuries aur unnecessary court/work fights manage karein."),
            7 to PlanetHouseInsight("Passionate, energetic, direct partner aur bold business alliances.", "Action-driven partnerships, real estate/machinery trade, engineering firms ya ambitious spouse.", "Marriage mein anger, dominance aur 'win the argument' habit chhod dein. (Manglik check)"),
            8 to PlanetHouseInsight("Intense transformative grit, fearless troubleshooting aur hidden drive.", "Surgery, engineering R&D, forensics, security, occult/tantra ya high-stakes crisis roles.", "Accidents, sudden anger aur joint-money fights avoid karein. (Manglik check)"),
            9 to PlanetHouseInsight("Passionate beliefs, bold adventures aur crusade-like purpose.", "Global travel, engineering/law/defense leadership, sports coaching ya principled entrepreneurship.", "Ideological arguments aur father/mentor clashes ko respect se soften karein."),
            10 to PlanetHouseInsight("Digbala Mars! Peak executive action, technical command & career conquest.", "Leadership, engineering, real estate, defense, surgery, manufacturing ya startup founding mein top status.", "Office diplomacy rakhein — blunt execution sabko handle nahi hota."),
            11 to PlanetHouseInsight("High-energy wealth hunter aur ambitious social drive.", "Real estate, tech, networks, team leadership aur bold targets se strong financial gains.", "Elder siblings/friends ke saath competitive ego control karein."),
            12 to PlanetHouseInsight("Strong energy directed behind the scenes, abroad ya physical sacrifice mein.", "Overseas engineering/defense, MNC tech, hospitals/surgery, intense yoga/martial arts.", "Suppressed anger, poor sleep aur impulsive foreign spending balance karein. (Manglik check)")
        ),
        "Mercury" to mapOf(
            1 to PlanetHouseInsight("Digbala Mercury! Quick-witted, youthful, articulate aur curious mind.", "Speech, writing, coding, commerce, humor aur networking aapki natural superpower hai.", "Overthinking, restlessness aur ek saath 5 projects kholne ki aadat control karein."),
            2 to PlanetHouseInsight("Clever persuasive speech, business instinct aur sharp financial calculations.", "Banking, accounting, trading, teaching, writing, sales aur analytical wealth planning.", "Sarcasm ya nervous double-talk avoid karein; clarity = credibility."),
            3 to PlanetHouseInsight("Master communicator, sharp hands-on skill aur restless curiosity.", "Content, media, tech, coding, software, marketing, writing, sales aur short business trips.", "Mental scatter avoid karein; depth > speed."),
            4 to PlanetHouseInsight("Intelligent home life, love for books/gadgets aur smart planning.", "Education, real estate brokerage, architecture, remote work aur analytical foundation.", "Ghar mein over-analyzing emotional issues ki jagah listening practice karein."),
            5 to PlanetHouseInsight("Brilliant strategic mind, playful wit aur rapid learning speed.", "Finance, analytics, teaching, design, product strategy, writing aur smart investing.", "Over-analysis romance/creativity ka magic na maare."),
            6 to PlanetHouseInsight("Problem-solver par excellence! Sharp diagnostics, debate aur organizing skill.", "IT, audit, law, healthcare diagnostics, corporate analytics, accounting aur service systems.", "Nerves/anxiety, sleep chatter aur perfectionist stress manage karein."),
            7 to PlanetHouseInsight("Smart, witty, communicative spouse aur business-contract mastery.", "Consulting, trade, media partnerships, brokerage, diplomatic negotiation aur youthful partner vibe.", "Partner ko har baat logic se prove karne ki jagah emotional validation dein."),
            8 to PlanetHouseInsight("Deep investigative thinker, coding/data genius aur hidden pattern detector.", "Research, finance/tax, astrology, psychology, cyber-analytics aur troubleshooting.", "Suspicious overthinking aur nervous tension ko pranayama se calm karein."),
            9 to PlanetHouseInsight("Scholarly, philosophical, multilingual mind aur love for ideas.", "Higher education, publishing, law, global tech/trade, teaching aur travel writing.", "Too much theory without action avoid karein — ek mentor/path par stick karein."),
            10 to PlanetHouseInsight("Sharp career strategy, respected intellect aur multitasking reputation.", "Business, IT, media, finance, consulting, teaching, telecom aur management mein shining growth.", "Frequent role switching se bachein; signature expertise banayein."),
            11 to PlanetHouseInsight("Profitable ideas, business friends aur sharp income networking.", "Digital commerce, startups, brokerage, communities, SaaS/tech aur multiple side streams.", "Over-promising friends/clients ya short-term chatter avoid karein."),
            12 to PlanetHouseInsight("Imaginative, foreign-linked, intuitive intellect aur backend genius.", "MNC/remote tech, writing in solitude, research, translation, foreign trade ya occult study.", "Sleep-time racing thoughts aur detail-slippage (paperwork) double-check karein.")
        ),
        "Jupiter" to mapOf(
            1 to PlanetHouseInsight("Digbala Jupiter! Natural grace, wise aura, optimism aur hidden protection.", "Log aapki advice par trust karte hain; ethics, teaching, leadership aur right-time luck milte hain.", "Weight gain, complacency ya preachy tone ko humility & fitness se balance karein."),
            2 to PlanetHouseInsight("Blessing for wealth, truthful dignified speech aur cultured family values.", "Finance, teaching, law, advisory, family legacy aur ethical savings se rich growth.", "Over-generosity bina budget check aur rich food indulgence manage karein."),
            3 to PlanetHouseInsight("Wise communication, inspiring writing aur supportive sibling karma.", "Teaching, publishing, coaching, ethical marketing, counseling aur meaningful travel.", "Over-explaining ya procrastination ki jagah sharp execution add karein."),
            4 to PlanetHouseInsight("Warm generous home, loving mother/elders aur emotional abundance.", "Real estate, education, vehicles, spiritual home environment aur peaceful inner base.", "Comfort zone mein overly settled hokar growth slow na karein."),
            5 to PlanetHouseInsight("Golden intellect, pure intentions, creative wisdom aur children grace.", "Mentorship, advisory, finance, spirituality, teaching, happy romance aur smart decisions.", "Overconfidence in speculation/advice aur rigid moralizing avoid karein."),
            6 to PlanetHouseInsight("Service mindset, healing grace aur enemies ko diplomacy se calm karna.", "Law, teaching, banking, healthcare, HR, social work aur problem-solving roles.", "Liver/weight/sugar health aur over-promising loans/guarantees se bachein."),
            7 to PlanetHouseInsight("Supportive, wise, respectable spouse aur ethical business alliances.", "High-trust partnerships, consulting, law, foreign/teaching collaborations aur marriage grace.", "Unrealistic perfectionism ya preachy expectations in relationship avoid karein."),
            8 to PlanetHouseInsight("Deep spiritual/occult wisdom, longevity shield aur graceful recovery from crises.", "Astrology, research, insurance, inheritance, psychology, tax/finance aur inner rebirth.", "Blind trust in hidden financial deals avoid karein; clarity check karein."),
            9 to PlanetHouseInsight("Peak Dharma blessing! Strong guru grace, luck, higher wisdom aur noble travel.", "Academia, law, global careers, spirituality, mentorship, publishing aur long-term luck.", "Dogmatism chhod kar practical curiosity open rakhein."),
            10 to PlanetHouseInsight("Respected, ethical, authoritative career reputation aur steady rise.", "Executive leadership, banking, law, teaching, government, consulting aur social prestige.", "Politics mein naive trust na karein; wisdom ke saath shrewdness rakhein."),
            11 to PlanetHouseInsight("Grand Labha blessing! Wise mentors, loyal network aur abundant steady gains.", "Advisory, education, finance, leadership networks aur long-term compounding wealth.", "Over-expansion ya sabko haan kehne se focus scatter na ho."),
            12 to PlanetHouseInsight("Deep spiritual merit, charitable heart, foreign blessings aur peaceful sleep.", "Overseas living, universities, NGOs, retreats, spiritual study, MNCs ya healing work.", "Over-spending on causes/comforts aur escapism se balance rakhein.")
        ),
        "Venus" to mapOf(
            1 to PlanetHouseInsight("Charming, graceful, artistic aur magnetic personality.", "Diplomacy, aesthetics, design, luxury, relationships aur polished presentation aapki taqat hai.", "Over-indulgence, vanity ya people-pleasing ko self-discipline se balance karein."),
            2 to PlanetHouseInsight("Sweet melodious voice, love for luxury/food aur wealth-attracting aura.", "Finance, arts, fashion, hospitality, jewelry, beauty, media ya family assets se kamai.", "Impulse luxury spending aur sweet/rich diet moderation zaroori hai."),
            3 to PlanetHouseInsight("Artistic flair, charming writing/content aur harmonious sibling vibe.", "Design, music, photography, fashion marketing, creative media aur joyful short trips.", "Superficial comfort ki jagah consistent skill depth banayein."),
            4 to PlanetHouseInsight("Digbala Venus! Beautiful home, luxury vehicles aur warm emotional ease.", "Interior design, real estate, hospitality, cars, arts aur peaceful domestic aesthetics.", "Over-attachment to comfort/luxury growth ko lazy na banaye."),
            5 to PlanetHouseInsight("Deeply romantic, artistic, playful heart aur charming intellect.", "Cinema, music, design, fashion, love marriage vibes, joy with kids aur smart creative wealth.", "Multiple romantic distractions ya impulsive entertainment expenses control karein."),
            6 to PlanetHouseInsight("Harmonious daily style par relationship/health balance test hota hai.", "Healthcare, beauty/wellness, HR, design service, hospitality ya client problem-solving.", "Sweet-diet/sugar/hormonal care aur office romance/gossip se door rahein."),
            7 to PlanetHouseInsight("Strong attraction, romantic marriage focus aur diplomatic trade talent.", "Luxury/client partnerships, beauty/fashion/media ventures, charming spouse & public grace.", "Partner ko idealize karke disappointment mat paalein; honesty aur equality rakhein."),
            8 to PlanetHouseInsight("Deep sensual magnetism, hidden artistic depth aur partner wealth link.", "Luxury finance, insurance, beauty transformation, psychology, tantra/music aur secret gifts.", "Hidden romantic entanglements ya reckless financial desires se door rahein."),
            9 to PlanetHouseInsight("Aesthetic dharma, love for cultural/global beauty aur fortunate grace.", "Global travel, luxury hospitality, arts/law/education, media aur supportive cultured partner.", "Blind comfort-seeking mein life goals miss na karein."),
            10 to PlanetHouseInsight("Glamorous, charismatic, client-loved career reputation.", "Design, media, luxury, hospitality, architecture, finance, PR, beauty ya diplomacy mein shine.", "Office image ke chakkar mein boundaries aur substance compromise na karein."),
            11 to PlanetHouseInsight("Stylish network, abundant comforts aur easy fulfillment of desires.", "Creative collaborations, entertainment, luxury trade, women/artist networks aur passive gains.", "Over-socializing aur luxury chasing se savings leak na ho."),
            12 to PlanetHouseInsight("Exalted-feel Venus! Rich sensual joy, foreign luxury, dreamy art aur private bliss.", "International hospitality, film/music, fashion abroad, spiritual devotion aur Shaiya Sukha.", "Fantasy relationships, secret splurges aur emotional escapism avoid karein.")
        ),
        "Saturn" to mapOf(
            1 to PlanetHouseInsight("Mature, disciplined, serious aur late-blooming resilient personality.", "Life jaldi zimmedari deti hai, par age 36 ke baad solid respect, endurance aur authority milti hai.", "Self-criticism, heaviness aur slow self-belief ko warmth & consistent pacing se lift karein."),
            2 to PlanetHouseInsight("Slow, steady, unshakeable wealth building aur measured serious speech.", "Long-term assets, engineering, real estate, finance, operations aur conservative saving power.", "Harsh dry tone ya family scarcity-mindset ko abundance gratitude se soften karein."),
            3 to PlanetHouseInsight("Prime Upachaya Saturn! Iron grit, relentless patience aur self-made climb.", "Technical mastery, coding, writing, operations, logistics aur tough discipline se late but permanent victory.", "Early hesitation aur siblings se emotional distance ko effortful care se bridge karein."),
            4 to PlanetHouseInsight("Heavy early duties toward home/mother; serious inner standards.", "Real estate, construction, manufacturing, operations ya rock-solid long-term base.", "Inner melancholy aur work-driven loneliness ko warmth, music aur rest se heal karein."),
            5 to PlanetHouseInsight("Deep analytical, serious mind; cautious love aur disciplined creativity.", "Research, law, architecture, coding, long-term value investing aur wise mentorship.", "Over-worry in romance/children aur creative self-doubt chhod dein."),
            6 to PlanetHouseInsight("Classic Upachaya Saturn! Unmatched work stamina & ability to outlast rivals.", "Law, healthcare, operations, engineering, audit, corporate service aur long-term problem solving.", "Joints/back stiffness, chronic fatigue aur overwork routine ko yoga/rest se balance karein."),
            7 to PlanetHouseInsight("Digbala Saturn! Serious, mature, loyal, long-term marriage/business style.", "Delayed par stable marriage, mature/disciplined spouse, structured long-term business contracts.", "Coldness ya duty-only marriage avoid karein — playful warmth deliberately add karein."),
            8 to PlanetHouseInsight("Deep karmic endurance, longevity strength aur research mastery.", "Insurance, audit, mining, oil/infra, occult, surgery, tax ya crisis turnaround work.", "Fear of loss, delays in inheritance aur chronic stress ko steady routine se manage karein."),
            9 to PlanetHouseInsight("Practical, tested philosophy; earned luck via integrity & hard work.", "Law, higher research, institutional governance, traditional wisdom aur structured global careers.", "Rigid orthodoxy ya father/mentor distance ko empathy se bridge karein."),
            10 to PlanetHouseInsight("Iconic Upachaya/Karma Saturn! Slow early grind → massive durable authority.", "Large institutions, engineering, government, operations, manufacturing, law ya top management.", "Shortcuts bilkul mat lein — shortcuts break, integrity cements empire."),
            11 to PlanetHouseInsight("Strong Upachaya gains! Patient, compounding wealth & loyal senior network.", "Long-term business, corporate ladder, real estate, industry networks aur lasting awards.", "Slow early cashflow dekhkar demotivate na hon — age 32–36 ke baad wave aati hai."),
            12 to PlanetHouseInsight("Deep spiritual discipline, solitude power aur foreign/backend endurance.", "Overseas long-stay, MNC backend ops, research labs, hospitals, ashram/NGO ya meditation.", "Insomnia, isolation aur unnecessary worry ko daily structure & service se lighten karein.")
        ),
        "Rahu" to mapOf(
            1 to PlanetHouseInsight("Unconventional magnetism, intense ambition aur rule-breaking curiosity.", "Aap normal path par bore ho jaate ho — brand, media, tech, foreign ya out-of-box identity chamakti hai.", "Restlessness, comparison aur image obsession ko grounded authenticity se anchor karein."),
            2 to PlanetHouseInsight("Unusual speech charm, foreign/modern earning instincts aur hunger for wealth.", "Tech, media, imports/exports, digital marketing, crypto/modern finance ya unconventional family setup.", "Exaggeration, harsh words aur junk/intoxicant habits se safe distance rakhein."),
            3 to PlanetHouseInsight("Powerhouse Rahu! Fearless viral communicator, disruptor aur bold risk-taker.", "Digital media, YouTube/content, sales, coding, startups, marketing aur foreign short trips.", "Impulsive shortcuts, gossip aur rumor traps avoid karein."),
            4 to PlanetHouseInsight("Restless mind seeking extraordinary comfort, foreign home ya modern lifestyle.", "Tech/remote work, MNC real estate, aviation, luxury imports ya birthplace se door base.", "Inner dissatisfaction aur family drama ko simplicity & peace practices se calm karein."),
            5 to PlanetHouseInsight("Genius unconventional intellect, intense creative/romantic cravings.", "AI/tech, cinema, stock analysis, gaming, design, modern advisory ya cross-cultural romance.", "Speculative gambling aur illusion-based love decisions se strictly bachein."),
            6 to PlanetHouseInsight("Classic Upachaya Rahu! Unstoppable competitor who cracks impossible problems.", "Corporate politics, medicine, IT, law, audit, crisis turnarounds aur foreign service.", "Allergies/unusual health quirks aur manipulative rivalries se clean ethics ke saath deal karein."),
            7 to PlanetHouseInsight("Strong pull toward unconventional/foreign/modern spouse aur bold business trade.", "Foreign clients, digital partnerships, cross-cultural marriage aur charismatic public appeal.", "Illusions, distrust ya boundary blurring in relationships — transparency sab bachati hai."),
            8 to PlanetHouseInsight("Extreme curiosity in hidden worlds, rapid sudden twists aur research superpower.", "Occult, astrology, cyber/data, psychology, forensics, pharma, finance ya crisis turnarounds.", "Secret shortcuts, anxiety spikes aur risky hidden deals strictly avoid karein."),
            9 to PlanetHouseInsight("Independent thinker who questions blind dogma; strong foreign/global pull.", "Overseas higher education, global tech, multicultural philosophy aur modern spirituality.", "Mentors/father se rebellion ki jagah respectful discernment rakhein."),
            10 to PlanetHouseInsight("Rocket fuel for fame, ambition, tech/media rise aur unconventional career peaks!", "Startups, digital empires, politics, cinema, MNCs, aviation, AI/data aur mass visibility roles.", "Over-ambition shortcuts aur reputation scandals se bachein — ethics protect the peak."),
            11 to PlanetHouseInsight("Top-tier Rahu! Big networks, viral growth, unconventional cashflow & massive dreams.", "Tech startups, digital commerce, foreign trade, mass media, investments aur influential friends.", "Greed aur fake/opportunistic circle se alert rahein."),
            12 to PlanetHouseInsight("Foreign settlement magnet, vivid dreams, night-owl creativity & mystical pull.", "Overseas MNCs, remote global work, cinema/editing, research, healing ya spiritual retreats.", "Sleep disturbance, addictions, hidden expenses aur escapism strictly control karein.")
        ),
        "Ketu" to mapOf(
            1 to PlanetHouseInsight("Old-soul aura, quiet detachment, sharp intuition aur independent spirit.", "Log aapko mysterious/spiritual ya deeply self-sufficient dekhte hain; research/healing glow.", "Aimlessness ya sudden low confidence ko clear grounding goals se anchor karein."),
            2 to PlanetHouseInsight("Minimalist money style, blunt honest/minimal speech aur unique family karma.", "Technical/niche advisory, spiritual teaching, research, coding ya non-materialistic work.", "Blunt detachment family mein cold na lage — warm expressiveness add karein."),
            3 to PlanetHouseInsight("Laser-focused skill mastery, fearless quiet courage aur deep writing/tech power.", "Coding, surgery, astrology, editing, research writing aur solo courageous leaps.", "Siblings ya neighbors ke saath sudden communication gaps handle karein."),
            4 to PlanetHouseInsight("Detached from loud drama; peace milta hai simplicity aur quiet space mein.", "Research from home, spiritual retreat, relocation away from birthplace ya minimal aesthetic home.", "Emotional disconnection from home/mother ko gentle presence se fill karein."),
            5 to PlanetHouseInsight("Past-life genius intuition! Mantra, coding, occult, abstract art ya deep insight.", "Spiritual practice, data/math, astrology, research, independent creative mastery.", "Over-detachment romance/children expression ko dry na kare; warm connection dikhayein."),
            6 to PlanetHouseInsight("Strong Upachaya Ketu! Quietly cuts through enemies, doubts aur daily noise.", "Diagnostics, medicine, coding, analytics, auditing, occult healing aur disciplined service.", "Mysterious allergies/fatigue aur sudden job exits se practical planning ke saath deal karein."),
            7 to PlanetHouseInsight("Spiritual, selective, unconventional approach to marriage & partnerships.", "Deep soul-level bond with calm/independent spouse, specialized consulting ya backend trade.", "Emotional withdrawal ya sudden distance ko honest check-ins se dissolve karein."),
            8 to PlanetHouseInsight("Mystic master position! Profound occult, astrology, psychology aur transformation gift.", "Deep research, surgery, energy healing, forensics, spiritual liberation aur hidden wisdom.", "Sudden unexpected shocks, surgeries ya isolation anxiety ke time calm support system rakhein."),
            9 to PlanetHouseInsight("Natural seeker, authentic guru-searcher aur pilgrimage/inner-truth focus.", "Philosophy, yoga/Vedanta, research, quiet higher study aur solo transformative journeys.", "Traditional rules se complete cutoff na karein; wisdom ko daily life mein ground karein."),
            10 to PlanetHouseInsight("Dislikes shallow hype — mastery, niche excellence aur quiet impact chase karta hai.", "Research, surgery, coding/AI, astrology, spiritual teaching, design ya specialized consulting.", "Sudden career shifts/dissatisfaction — purpose-aligned work stability deta hai."),
            11 to PlanetHouseInsight("Selective loyal circle; prefers quality over crowd; unexpected niche gains.", "Specialized tech/research income, spiritual/charity circles aur focused high-value clients.", "Friends/goals se sudden disconnect ho toh calm gratitude se pivot karein."),
            12 to PlanetHouseInsight("Classical Moksha placement! Deep meditation, vivid intuition aur spiritual release.", "Ashrams, foreign solitude, remote backend work, healing, hospitals, yoga & inner awakening.", "Excess escapism aur neglect of practical duties ko simple daily anchor se balance karein.")
        )
    )

    /**
     * All C(9,2) = 36 Classical Conjunctions (Yuti Phala) keyed by alphabetically sorted names "A+B".
     */
    private val YUTI_PAIRS: Map<String, YutiPairInsight> = mapOf(
        // Moon + others
        "Moon+Sun" to YutiPairInsight("Amavasya / Surya-Chandra Yuti", "Ego (Sun) aur emotions (Moon) ek hi ghar mein — laser-focused personality, public/authority connection aur strong parental imprint.", "Agar exact close degree ho toh mind rest aur mood stability ke liye sleep/meditation zaroori hai."),
        "Mars+Moon" to YutiPairInsight("Chandra-Mangala Yoga", "Dhana-energy combination! Emotional drive raw courage aur action ban jaata hai — enterprise, real estate, commerce ya independent earning mein power.", "Quick temper, impatience aur emotional impulsive spending control karein."),
        "Mercury+Moon" to YutiPairInsight("Budha-Chandra Yuti", "Expressive, witty, imaginative aur fast-thinking mind. Writing, media, counseling, UX/design, marketing aur diplomacy mein brilliant fluency.", "Overthinking emotions aur mood-led decisions ko simple checklist se ground karein."),
        "Jupiter+Moon" to YutiPairInsight("Gajakesari / Guru-Chandra Yoga", "Highly auspicious! Wisdom, emotional warmth, social respect, ethical magnetism aur steady stability — mushkilon mein bhi grace protect karti hai.", "Complacency, weight/sugar care ya sabko bachaane ka burden avoid karein."),
        "Moon+Venus" to YutiPairInsight("Chandra-Shukra Yuti", "Soft, charming, romantic aur deeply artistic combination. Music, design, luxury, hospitality, media aur public popularity naturally blossom karti hai.", "Over-sensitivity aur comfort/luxury spending balance rakhein."),
        "Moon+Saturn" to YutiPairInsight("Visha Yoga / Chandra-Shani", "Emotions meet realism & discipline — serious, deeply analytical, resilient aur enduring mind jo hardship se wisdom kamata hai.", "Melancholy, loneliness ya worst-case thinking ko warmth, sunlight aur routine movement se lift karein."),
        "Moon+Rahu" to YutiPairInsight("Grahan / Chandra-Rahu Yuti", "Super-vivid imagination, foreign pull, intense ambition aur hyper-intuition. Modern media, tech, psychology aur global ideas mein chamak.", "Anxiety, sleep issues, phobias ya illusion-based emotional decisions se alert rahein."),
        "Ketu+Moon" to YutiPairInsight("Chandra-Ketu Yuti", "Mystic, detached, razor-intuitive mind — astrology, meditation, coding, healing ya deep inner perception.", "Sudden mood detachment ya emotional isolation ko warm trusted circle se ground karein."),

        // Sun + others
        "Mars+Sun" to YutiPairInsight("Agnikarak / Surya-Mangala Yoga", "Pure fire! Executive leadership, defense/police/admin/sports/engineering drive aur unbeatable courage.", "Anger, ego clashes with bosses/father, acidity/BP aur impatience handle karein."),
        "Mercury+Sun" to YutiPairInsight("Budhaditya Yoga", "Classic brilliance yoga! Sharp intellect, administrative elegance, articulate speech, strategy aur reputation — business/tech/media/gov mein chamak.", "Agar Mercury Sun se bahut close ho (Combust), toh calm articulation & listening practice help karti hai."),
        "Jupiter+Sun" to YutiPairInsight("Guru-Surya / Dharma-Tejas Yoga", "Noble authority, ethical leadership, respected teacher/advisor aura aur father/guru blessings.", "Pride or moral rigidity se bachein — openness power ko multiply karti hai."),
        "Sun+Venus" to YutiPairInsight("Surya-Shukra Yuti", "Creative authority, refined luxury taste, media/entertainment/diplomacy brilliance aur radiant social appeal.", "Close combustion hone par romance/ego balance zaroori hai; spouse ko spotlight share karein."),
        "Saturn+Sun" to YutiPairInsight("Surya-Shani Yuti", "High discipline & endurance! Father/authority se lessons, late-blooming leadership, law, engineering, government ya heavy structure mastery.", "Rigid self-pressure, authority clashes aur bone/fatigue care par focus rakhein."),
        "Rahu+Sun" to YutiPairInsight("Grahan / Surya-Rahu Yuti", "Unconventional ambition, rebellious confidence, foreign/tech/politics fame aur cunning strategic reach.", "Authority/father friction, ego illusion aur BP/stress balance rakhein."),
        "Ketu+Sun" to YutiPairInsight("Surya-Ketu Yuti", "Detached authority, spiritual ego-refinement, niche mastery aur sudden career shifts jo authentic purpose tak le jaate hain.", "Self-doubt ya father/boss se unexpected distance ko clarity se handle karein."),

        // Mars + others
        "Mars+Mercury" to YutiPairInsight("Mangala-Budha Yuti", "Razor-sharp, fast, debating intellect! Engineering, surgery, coding, law, sports strategy aur direct persuasion mein top skill.", "Sarcasm, biting arguments aur restless nervous energy channel karein."),
        "Jupiter+Mars" to YutiPairInsight("Guru-Mangala Yoga", "Righteous action! Courage guided by wisdom — leadership, defense, high-level management, surgery, law ya impactful enterprise.", "Over-zealous idealism ya pushing others too hard control karein."),
        "Mars+Venus" to YutiPairInsight("Kuja-Shukra Yuti", "Intense passion, artistic fire aur magnetic chemistry! Design, cinema, luxury business, dance/music aur vibrant romance.", "Impulsive relationship decisions, jealousy ya fiery clashes ko respect se channel karein."),
        "Mars+Saturn" to YutiPairInsight("Angaraka / Shani-Mangala Yuti", "Fire + Ice! Massive grit, mechanical/engineering genius, tireless work endurance aur tough battle mastery.", "Suppressed anger, frustration, joint/injury risks aur burnout — structured workouts & patience mandatory hain."),
        "Mars+Rahu" to YutiPairInsight("Angaraka / Mars-Rahu Yuti", "Explosive ambition, fearless rule-breaker, high-voltage competitive edge — startups, tech, sports, surgery ya bold ventures.", "Sudden anger, speeding/accident caution, impulsive clashes aur high BP avoid karein."),
        "Ketu+Mars" to YutiPairInsight("Mangala-Ketu Yuti", "Surgical precision! Martial focus, technical coding/engineering/surgery genius aur sudden intense energy bursts.", "Impulsive reactions, cuts/burns caution aur erratic anger bursts control karein."),

        // Mercury + others
        "Jupiter+Mercury" to YutiPairInsight("Guru-Budha Yoga", "Scholarly brilliance! Logic + Wisdom ek saath — teaching, astrology, consulting, law, finance, writing aur ethical advisory.", "Over-analyzing decisions ya delaying action ko clear deadlines se solve karein."),
        "Mercury+Venus" to YutiPairInsight("Lakshmi-Narayana Yoga", "Classic wealth, beauty & intelligence yoga! Finance, media, luxury trade, design, diplomacy, writing aur charming communication.", "Comfort chasing ya scattered creative projects ko strong routine dein."),
        "Mercury+Saturn" to YutiPairInsight("Budha-Shani Yuti", "Measured, calculating, rock-solid intellect! Auditing, coding, law drafting, research, accounting, strategy aur long-term planning.", "Over-pessimism, dry speech aur slow hesitation ko crisp momentum dein."),
        "Mercury+Rahu" to YutiPairInsight("Budha-Rahu Yuti", "Hyper-sharp unconventional brain! Polyglot, growth-hacking, AI/tech, coding, media, trading aur out-of-the-box business insight.", "Overthinking, manipulation temptation aur nervous insomnia manage karein."),
        "Ketu+Mercury" to YutiPairInsight("Budha-Ketu Yuti", "Abstract coding/math/occult genius! Deep non-linear intuition aur cryptic/minimal sharp speech.", "Misunderstandings ya sudden detachment in conversations avoid karein."),

        // Jupiter + others
        "Jupiter+Venus" to YutiPairInsight("Guru-Shukra Yoga", "Dono Maha-benefics saath! Wealth, charm, luxury, arts, education, status aur generous refined lifestyle.", "Different priorities (ethics vs pleasure) ya excess sugar/weight/indulgence balance karein."),
        "Jupiter+Saturn" to YutiPairInsight("Brahma / Guru-Shani Yuti", "Wisdom + Discipline = Dharmic architecture! Delayed par permanent success, practical spirituality, law, governance aur institutional respect.", "Internal push-pull (expand vs restrict) ko phased realistic milestones se guide karein."),
        "Jupiter+Rahu" to YutiPairInsight("Guru-Chandala Yoga", "Unorthodox visionary wisdom! Questions blind tradition — foreign studies, modern tech+philosophy, global reach aur unique breakthroughs.", "Ethical shortcuts, blind skepticism ya controversial mentors se alert rahein."),
        "Jupiter+Ketu" to YutiPairInsight("Guru-Ketu / Ganesha Yoga", "Pure spiritual & occult wisdom! Astrology, Vedanta, meditation, deep research, healing aur selfless mentorship.", "Material neglect ya excess detachment — practical anchors aur joy keep karein."),

        // Venus + others
        "Saturn+Venus" to YutiPairInsight("Shukra-Shani Yuti", "Loyal, enduring, classic-taste combination! Architecture, luxury trade, gems, finance, steady wealth aur committed mature relationships.", "Delayed romance, dry affection ya overly serious expectations ko playful warmth dein."),
        "Rahu+Venus" to YutiPairInsight("Shukra-Rahu Yuti", "High glamour, magnetic desire, foreign luxury, media/cinema/fashion spark aur out-of-box romance.", "Obsessive desires, relationship illusions, scandals ya luxury overspending se bachein."),
        "Ketu+Venus" to YutiPairInsight("Shukra-Ketu Yuti", "Artistic depth & spiritualized love! Niche abstract aesthetics, soulful intimacy aur detachment from shallow hype.", "Sudden emotional cooling ya unrealistic expectations in marriage honest dialogue se solve karein."),

        // Saturn + Nodes / Nodes
        "Rahu+Saturn" to YutiPairInsight("Shrapit / Shani-Rahu Yuti", "Heavy karmic grit! Delays, hidden hurdles ya structural pressure early on — par deep mastery in tech, masses, infrastructure, research ya politics.", "Shortcut temptation, chronic frustration aur burnout avoid karein; patience + ethics unlock breakthrough."),
        "Ketu+Saturn" to YutiPairInsight("Shani-Ketu Yuti", "Karmic precision & ascetic endurance! Niche technical/research/spiritual mastery aur detachment from hollow corporate status.", "Frustration with rules ya feeling stuck — purposeful craft aur spiritual anchor flow laate hain."),
        "Ketu+Rahu" to YutiPairInsight("Rahu-Ketu Nodal Axis", "Rahu aur Ketu hamesha 180° opposite hote hain — ek rare axis convergence (if divisional chart places them together) intense karmic focus dikhata hai.", "Desire aur detachment ke beech grounded middle path rakhein.")
    )
}
