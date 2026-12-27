package com.example.astro

import java.util.Locale

/**
 * A structured, topic-indexed Jyotish predictive Skill Pack distilled from authentic
 * classical Vedic astrology treatises (Granthas). Injected selectively by [GurujiIntelligenceEngine]
 * matching the active [TopicRoute] (RAG / Skill Conditioning — never dumps unrelated rules).
 */
data class JyotishSkillPack(
    val id: String,
    val title: String,
    val tradition: String,
    val domains: List<QuestionDomain>,
    val sourceGranthas: List<String>,
    val coreRules: List<String>,
    val decisionChecklist: List<String>,
    val exceptionsAndNuances: List<String>,
    val samplePrompt: String
) {
    fun toPromptBlock(): String = buildString {
        appendLine("Skill Pack: $title ($tradition)")
        appendLine("Classical Sources (distilled principles): ${sourceGranthas.joinToString(", ")}")
        appendLine("Core Predictive Rules:")
        coreRules.forEach { appendLine("  • $it") }
        appendLine("Reasoning Checklist (apply internally, answer naturally):")
        decisionChecklist.forEach { appendLine("  → $it") }
        appendLine("Exceptions & Nuances:")
        exceptionsAndNuances.forEach { appendLine("  ⚠ $it") }
    }.trimEnd()
}

object JyotishSkillLibrary {

    val CLASSICAL_CANON_COUNT = 64

    val SKILL_PACKS: List<JyotishSkillPack> = listOf(
        JyotishSkillPack(
            id = "marriage_harmony",
            title = "Marriage, Spouse & Upapada Analysis",
            tradition = "Parashari + Jaimini",
            domains = listOf(QuestionDomain.MARRIAGE),
            sourceGranthas = listOf(
                "Brihat Parashara Hora Shastra (BPHS)",
                "Jaimini Sutras (Maharishi Jaimini)",
                "Phaladeepika (Mantreswara)",
                "Sarvartha Chintamani (Venkatesha)",
                "Uttara Kalamrita (Kalidasa)"
            ),
            coreRules = listOf(
                "Never declare marriage quality from 7th house alone — always triangulate D1 7H/7L, Venus (karaka), Jupiter (grace), D9 Lagna/7H/7L, Darakaraka (DK), and Upapada Lagna (UL).",
                "Per Jaimini Sutras, UL reveals how the marriage visibly enters life and its social container; the 2nd house from UL shows sustenance & nourishment of the marital bond.",
                "D1 shows the outer circumstance/promise of marriage; D9 Navamsa reveals the inner reality, emotional warmth, and partner's true nature after maturity (post age 28–30).",
                "Evaluate Manglik / Saturn-on-7th carefully: Saturn brings patience, maturity, and careful evaluation — NOT automatic denial or divorce."
            ),
            decisionChecklist = listOf(
                "First confirm marital promise (strong 7L/Venus/Jupiter/D9 backing vs heavy affliction).",
                "Separate Love vs Arranged (5H–7H lord link, conjunction, or mutual aspect + Venus/Rahu flavor).",
                "Read spouse temperament from 7L sign/nakshatra + DK + D9 7th house; never blend Chandra Lagna.",
                "Check timing ONLY when asked: Vimshottari MD/AD/PD touching 7L/7H/Ve/Ju/DK/UL + Jupiter (5/7/9) & Saturn (3/7/10) double transit."
            ),
            exceptionsAndNuances = listOf(
                "A benefic aspecting 7H or sitting in 2nd from UL heavily shields marital longevity even when Saturn/Mars touch 7H.",
                "If Venus is combust/debilitated in D1 yet exalted/own-sign in D9, inner affection improves significantly over time."
            ),
            samplePrompt = "Meri future wife ka nature aur marriage life kaisi hogi? Sirf relevant D1, D9, DK aur UL se samjhao."
        ),
        JyotishSkillPack(
            id = "love_romance",
            title = "Love, Attraction & Emotional Bonds",
            tradition = "Parashari + Saravali",
            domains = listOf(QuestionDomain.LOVE_ROMANCE),
            sourceGranthas = listOf(
                "Saravali (Kalyana Varma)",
                "Brihat Jataka (Varahamihira)",
                "BPHS",
                "Bhavartha Ratnakara"
            ),
            coreRules = listOf(
                "5th house governs romance, affection, and dating; 7th house governs committed partnership. A clean 5L–7L linkage converts romance into lasting commitment.",
                "Venus shows style of affection and aesthetic pull; Moon (only when emotional behavior is asked) reveals attachment security and responsiveness.",
                "Rahu–Venus or Rahu–5H adds magnetic, unconventional, or intense infatuation — verify Jupiter/Saturn grounding before calling it permanent."
            ),
            decisionChecklist = listOf(
                "Distinguish attraction/crush phase (5H/Venus) from serious commitment promise (7H/D9).",
                "Note whether relationship communication feels steady (benefic aspects) or push-pull (malefic/nodal axis).",
                "Keep the answer focused on romance dynamics — do NOT dump full marriage/UL forecasts unless asked."
            ),
            exceptionsAndNuances = listOf(
                "Ketu on 5H/Venus creates soulful selectivity or sudden cooling if expectations feel superficial.",
                "Retrograde Venus intensifies longing and revisits past relationship lessons rather than denying love."
            ),
            samplePrompt = "Meri love life aur romantic compatibility patterns kaise rehte hain?"
        ),
        JyotishSkillPack(
            id = "career_dashamsha",
            title = "Career, Status & Dashamsha Mastery",
            tradition = "Parashari + BNN + Dasha",
            domains = listOf(QuestionDomain.CAREER),
            sourceGranthas = listOf(
                "BPHS (Dashamsha Varga)",
                "Laghu Parashari (Jataka Chandrika)",
                "Bhrigu Nandi Nadi (R.G. Rao)",
                "Jataka Parijata (Vaidyanatha Dikshita)",
                "Hora Sara (Prithuyasas)"
            ),
            coreRules = listOf(
                "Per Laghu Parashari, Yogakaraka (same lord of Kendra + Trikona) and Dharma-Karmadhipati (9L + 10L) drive major institutional elevation during their Dashas.",
                "Per Bhrigu Nandi Nadi, Saturn is natural Karma-karaka: planets conjunct, trine (1/5/9), or opposite Saturn strongly color the exact nature of daily work & profession.",
                "Read D1 6H (service/job), 10H (status/authority), 2H/11H (salary/rewards) alongside D10 Lagna and D10 10H/10L to confirm career stability vs frequent shifts."
            ),
            decisionChecklist = listOf(
                "Classify natural work style: Job/Service (6H strong), Leadership/Govt (Sun+10H+Saturn), Tech/Analytics (Mercury/Saturn/Rahu), Advisory/Teaching (Jupiter).",
                "Check D1 vs D10 Lagna shift to explain gap between inner passion and workplace reality.",
                "Evaluate career turning points using 10L/6L/D10 lord Dashas + Jupiter/Saturn transits over 10H/6H (only if timing asked)."
            ),
            exceptionsAndNuances = listOf(
                "10th lord in 6H/8H/12H does NOT ruin career — it often channels talent into competitive service, research/finance/audit, or MNC/overseas/backend roles.",
                "Never suggest marriage charts (D9/DK/UL) for pure career questions."
            ),
            samplePrompt = "Mere liye best career direction, job stability aur next growth window kya hai?"
        ),
        JyotishSkillPack(
            id = "business_enterprise",
            title = "Business, Trade & Entrepreneurial Risk",
            tradition = "Parashari + Tajaka",
            domains = listOf(QuestionDomain.BUSINESS),
            sourceGranthas = listOf(
                "BPHS",
                "Tajaka Neelakanthi (Neelakantha)",
                "Sarvartha Chintamani",
                "Chamatkara Chintamani"
            ),
            coreRules = listOf(
                "Business needs BOTH commercial vision (7H trade + 10H karma) AND execution grit (3H enterprise/risk appetite + 11H recurring cashflow).",
                "Strong Mercury gives pricing, negotiation, and trade intelligence; Saturn gives operations and longevity; Rahu gives scalable modern/digital reach.",
                "Compare solo venture (1H/3H/10H dominant) vs partnership (7H clean & dignified vs afflicted by 6H/8H)."
            ),
            decisionChecklist = listOf(
                "Evaluate job vs business ratio (6H service comfort vs 3H/7H/10H risk ownership).",
                "Verify cashflow resilience (2H/11H vs 6H debt / 12H burn) using D2 Hora only when finances/capital are asked.",
                "Flag partnership caution honestly if 7L sits in dusthana or collides with harsh malefics."
            ),
            exceptionsAndNuances = listOf(
                "A chart strong for consulting/freelance isn't automatically suited for capital-heavy inventory or leveraged partnerships."
            ),
            samplePrompt = "Kya mere chart mein business ya independent startup suit karta hai? Solo ya partnership?"
        ),
        JyotishSkillPack(
            id = "wealth_dhana",
            title = "Wealth, Dhana Yogas & D2 Hora",
            tradition = "Parashari + Bhavartha Ratnakara",
            domains = listOf(QuestionDomain.WEALTH, QuestionDomain.INVESTMENT_RISK),
            sourceGranthas = listOf(
                "Bhavartha Ratnakara",
                "Sarvartha Chintamani",
                "BPHS (Dhana Yogas)",
                "Ashtakavarga Mahanibandhana",
                "Phaladeepika"
            ),
            coreRules = listOf(
                "True wealth requires TWO separate engines: Earning flow (10H/11H) AND Wealth retention (2H savings vs 12H outflow).",
                "Classic Dhana Yogas form via connection (conjunction, aspect, or Parivartana exchange) among lords of 2, 5, 9, and 11 — activated primarily during their Dashas.",
                "Per Ashtakavarga, SAV 28+ in 2H/11H supports resilient income; SAV > 12H spending house favors net accumulation."
            ),
            decisionChecklist = listOf(
                "Distinguish steady compounding wealth (Saturn/Jupiter) from sudden/volatile spikes (Rahu/8H/5H).",
                "Cross-check D2 Hora (Sun Hora = self-driven earning; Moon Hora = flowing/public wealth) cleanly.",
                "For debt/investment risk questions, examine 6H (debt), 8H (volatility), and 12H (leakage) + advise real financial planning."
            ),
            exceptionsAndNuances = listOf(
                "2nd lord in 12th doesn't mean lifelong poverty — it often funnels money into overseas earnings, investments, or automatic SIP discipline."
            ),
            samplePrompt = "Meri income aur wealth saving potential kaisi hai? Financial mistakes se kaise bachun?"
        ),
        JyotishSkillPack(
            id = "property_home_vehicles",
            title = "Property, Residence & Vehicles (D4 / D16)",
            tradition = "Parashari + Vastu Context",
            domains = listOf(QuestionDomain.PROPERTY, QuestionDomain.HOME, QuestionDomain.VEHICLES),
            sourceGranthas = listOf(
                "BPHS (D4 Chaturthamsha & D16 Shodashamsha)",
                "Mansagari",
                "Sanketa Nidhi",
                "Brihat Samhita (Varahamihira)"
            ),
            coreRules = listOf(
                "D1 4H/4L + D4 Chaturthamsha confirm real estate, land, and permanent residence; Mars rules land/construction, Saturn rules older/heavy structures.",
                "For vehicles & lifestyle comforts, use D1 4H + Venus + D16 Shodashamsha rather than mixing marriage charts.",
                "Separate ownership (4H + 11H gains) from comfortable residence (4H + benefic support) and ancestral property (2H/8H)."
            ),
            decisionChecklist = listOf(
                "Check fixed vs movable signs on 4H/4L to distinguish hometown stability vs relocation/multiple cities.",
                "Flag documentation/loan due-diligence if 6H/8H/Mars/Saturn touch 4L.",
                "Read acquisition timing via 4L/11L/Mars/Venus Dashas + Jupiter/Saturn transits on 4H (only if timing asked)."
            ),
            exceptionsAndNuances = listOf(
                "4th lord in 12th frequently indicates property or peaceful living away from birthplace or overseas rather than denial."
            ),
            samplePrompt = "Mera apna ghar aur property banne ka yog kaisa hai? D1 aur D4 se batao."
        ),
        JyotishSkillPack(
            id = "education_exams",
            title = "Education, Degrees & Competitive Selection",
            tradition = "Parashari + D24 Siddhamsha",
            domains = listOf(QuestionDomain.EDUCATION, QuestionDomain.EXAMS_SELECTION),
            sourceGranthas = listOf(
                "BPHS (D24 Siddhamsha)",
                "Jataka Parijata",
                "Phaladeepika",
                "Garga Hora"
            ),
            coreRules = listOf(
                "4H represents foundational schooling/memory, 5H represents analytical intellect/creativity, and 9H represents higher education & research.",
                "Mercury governs speed, quantitative skill, and communication; Jupiter governs conceptual depth, law, teaching, and wisdom.",
                "Competitive exam selection relies heavily on 6H (beating competition), 3H (sustained effort), 5H (recall under pressure), 10H/11H (rank/result), confirmed in D24."
            ),
            decisionChecklist = listOf(
                "Match learning style & subject families (Mercury/Saturn = tech/audit/commerce, Sun/Jupiter/Mars = medicine/law/admin, Venus/Moon = design/humanities).",
                "Keep D10 OUT unless user explicitly asks about post-exam job or career transition.",
                "Never guarantee exam selection from one favorable placement — focus on exam-window readiness and discipline."
            ),
            exceptionsAndNuances = listOf(
                "Retrograde Mercury or Saturn in 5H/9H can produce deep late mastery after an initial change of stream or re-attempt."
            ),
            samplePrompt = "Meri education, concentration aur competitive exams ke liye chart kya dikhata hai?"
        ),
        JyotishSkillPack(
            id = "children_saptamsha",
            title = "Children & Progeny (D7 Saptamsha)",
            tradition = "Parashari Varga Shastra",
            domains = listOf(QuestionDomain.CHILDREN),
            sourceGranthas = listOf(
                "BPHS (D7 Saptamsha)",
                "Uttara Kalamrita",
                "Phaladeepika",
                "Saravali"
            ),
            coreRules = listOf(
                "Judge progeny STRICTLY via D1 5H/5L, Jupiter (Putrakaraka), and D7 Saptamsha (Lagna, 5H, 5L) — NEVER substitute D9 for D7.",
                "Evaluate emotional parenting style, bonding warmth, and child-growth environment honestly alongside any delay/patience themes (Saturn).",
                "Always uphold ethical boundaries: NEVER predict child gender as certain or replace doctors/fertility specialists."
            ),
            decisionChecklist = listOf(
                "Verify D1 5H promise first, then confirm strength & benefic support inside D7.",
                "Check 5L/Jupiter dignity for ease vs patience themes in planning.",
                "Address timing only through supportive MD/AD/PD + Jupiter transit over 5H/5L (broad windows only)."
            ),
            exceptionsAndNuances = listOf(
                "Saturn on 5H indicates thoughtful, mature timing and responsible parenting rather than denial."
            ),
            samplePrompt = "Children aur parenting ke baare mein D1 aur D7 Saptamsha kya indicate karte hain?"
        ),
        JyotishSkillPack(
            id = "foreign_relocation",
            title = "Foreign Travel, Abroad Career & Settlement",
            tradition = "Parashari + Rahu-Axis",
            domains = listOf(QuestionDomain.FOREIGN, QuestionDomain.TRAVEL_RELOCATION),
            sourceGranthas = listOf(
                "BPHS",
                "Uttara Kalamrita",
                "Deva Keralam (Chandra Kala Nadi)",
                "Prashna Marga"
            ),
            coreRules = listOf(
                "Separate travel (9H long trips) from residence away from birthplace (12H) and pulling away from roots (4H weakness or movable sign dominance).",
                "Rahu activates cross-cultural and overseas curiosity; strong 9L/12L/7L connection helps turn travel into actual work or long stay.",
                "Add D4 ONLY for settlement/PR residence, D10 ONLY for foreign job/career, and D9 ONLY if relocation is via marriage."
            ),
            decisionChecklist = listOf(
                "Clarify: short travel vs study/work abroad vs long-term settlement.",
                "Compare strength of 4H hometown pull vs 9H/12H/Rahu pull.",
                "Avoid equating every single 12th-house planet with guaranteed permanent foreign settlement."
            ),
            exceptionsAndNuances = listOf(
                "Modern remote MNC work can also fulfill strong 12H/Rahu signatures without permanent physical migration."
            ),
            samplePrompt = "Kya mere chart mein foreign travel, abroad job ya settlement ke strong yog hain?"
        ),
        JyotishSkillPack(
            id = "health_ayurjyotisha",
            title = "Health, Vitality & Preventive Themes",
            tradition = "Ayurjyotisha (Medical Ethics)",
            domains = listOf(QuestionDomain.HEALTH, QuestionDomain.LONGEVITY),
            sourceGranthas = listOf(
                "Brihat Jataka (Prakriti / Dosha)",
                "Sarvartha Chintamani",
                "BPHS (D30 Trimshamsha)",
                "Sushruta-Jyotish Parallels"
            ),
            coreRules = listOf(
                "1H/1L reveals general vitality and recovery power; 6H reveals daily routine & acute stressors; 8H/12H reflect rest, sleep, and hidden fatigue.",
                "Classical temperament mapping: Sun/Mars (Pitta — heat/inflammation), Moon/Venus/Jupiter (Kapha — fluid/metabolic), Saturn/Mercury/Rahu (Vata — nerves/dryness/sleep).",
                "ABSOLUTE SAFETY: NEVER diagnose diseases, promise medical cures, or predict death date, fixed lifespan, or cause of death."
            ),
            decisionChecklist = listOf(
                "Discuss only broad lifestyle/wellbeing tendencies (sleep, stress, hydration, pacing, digestion habits).",
                "Always encourage qualified doctors, check-ups, and evidence-based care for any real symptoms.",
                "For longevity questions, state ethical limits kindly and redirect to healthy habits and practical planning."
            ),
            exceptionsAndNuances = listOf(
                "High 6H strength with strong Lagna lord actually supports strong recovery & fitness discipline."
            ),
            samplePrompt = "Vitality, stress triggers aur healthy daily routine ke liye mera chart kya suggest karta hai?"
        ),
        JyotishSkillPack(
            id = "spirituality_vimshamsha",
            title = "Spirituality, Intuition & Inner Growth (D20)",
            tradition = "Parashari + Moksha Shastra",
            domains = listOf(QuestionDomain.SPIRITUALITY),
            sourceGranthas = listOf(
                "BPHS (D20 Vimshamsha)",
                "Jaimini Sutras (Karakamsa)",
                "Jataka Parijata",
                "Yavanajataka (Sphujidhwaja)"
            ),
            coreRules = listOf(
                "Use D1 5H (mantra/bhakti), 9H (dharma/guru), 12H (meditation/solitude) alongside D20 Vimshamsha — NOT D9/D10/D2.",
                "Jupiter brings sattvic devotion and wise mentorship; Ketu brings contemplative detachment and intuitive clarity; Saturn supports disciplined sadhana.",
                "Per Jaimini Sutras, Atmakaraka (AK) highlights the soul's recurring inner lesson across life chapters."
            ),
            decisionChecklist = listOf(
                "Match spiritual temperament: Bhakti/devotion (Moon/Venus/Jupiter), Jnana/study (Mercury/Jupiter), Dhyana/solitude (Saturn/Ketu/12H), Karma-yoga/service (Sun/Saturn/6H).",
                "Keep advice grounded, practical, and balanced with everyday duties."
            ),
            exceptionsAndNuances = listOf(
                "Strong 12H/Ketu doesn't require abandoning worldly life — it thrives through quiet morning reflection, creativity, and selfless service."
            ),
            samplePrompt = "Meri spiritual growth aur inner peace ke liye D1 aur D20 Vimshamsha kya batate hain?"
        ),
        JyotishSkillPack(
            id = "social_family_legal",
            title = "Networks, Family, Legal & Practical Karma",
            tradition = "Parashari + Prashna + Lal Kitab",
            domains = listOf(QuestionDomain.SOCIAL, QuestionDomain.FAMILY, QuestionDomain.LEGAL, QuestionDomain.CREATIVITY),
            sourceGranthas = listOf(
                "Prashna Marga",
                "Muhurta Chintamani (Daivajna Rama)",
                "Lal Kitab (Roop Chand Joshi)",
                "BPHS (D12 Dwadashamsha)",
                "Ashtakavarga Principles"
            ),
            coreRules = listOf(
                "Friends & social circle are judged from 3H (peers/communication), 11H (networks/gains), and A11 (Arudha Labha) — keep marriage charts out.",
                "Parents & lineage use D1 4H (mother), 9H (father), 2H/3H (family/siblings), and D12 Dwadashamsha.",
                "Legal disputes center on 6H (conflict), 7H (contracts), 8H/10H (outcomes); always emphasize proper documentation and qualified legal counsel.",
                "Lal Kitab remedies focus on simple, low-cost, ethical daily habits, seva, and directional clarity rather than fear or expensive rituals."
            ),
            decisionChecklist = listOf(
                "Answer ONLY the specific life area asked (friends vs parents vs legal vs creativity).",
                "Offer grounded behavioral wisdom & gentle optional Lal Kitab / sattvic Upayas when helpful."
            ),
            exceptionsAndNuances = listOf(
                "Never label a friend, sibling, or relative definitively 'fake' or 'disloyal' from a single house placement."
            ),
            samplePrompt = "Mere social circle, networks aur A11 se mujhe kaisi support milti hai?"
        ),
        JyotishSkillPack(
            id = "timing_dasha_gochar",
            title = "Event Timing: Vimshottari, Double Transit & Shuddhi",
            tradition = "Parashari + Tajaka + Muhurta",
            domains = listOf(QuestionDomain.TURNING_POINTS, QuestionDomain.METHODOLOGY, QuestionDomain.GENERAL),
            sourceGranthas = listOf(
                "BPHS (Vimshottari Dasha)",
                "Laghu Parashari",
                "Tajaka Neelakanthi",
                "Muhurta Chintamani",
                "KP Readers (kept strictly separate)"
            ),
            coreRules = listOf(
                "Golden Timing Rule: Natal Promise (D1 + relevant Varga) MUST exist first; Vimshottari MD/AD/PD gives the window of readiness; Transit triggers delivery.",
                "Strict Agreed Transit Rule: Apply Jupiter 5/7/9 and Saturn 3/7/10 aspects ONLY. Double Transit onto the relevant house or its lord marks high-probability activation windows. Do NOT apply Rahu-Ketu transit aspects.",
                "Separate Parashari, Jaimini, and KP cleanly — never blend KP sub-lords silently into Parashari whole-sign readings.",
                "Use honest broad windows (Strongly supportive / Moderately supportive / Watchful / Uncertain) — never guarantee exact dates."
            ),
            decisionChecklist = listOf(
                "Verify chart facts (Lahiri Ayanamsha, whole-sign D1, relevant Varga) before making any claim.",
                "Reconcile D1 vs Varga contradictions openly using Promise vs Quality vs Timing.",
                "Keep concise and warm for general questions — avoid dumping every divisional chart when not needed."
            ),
            exceptionsAndNuances = listOf(
                "A planet running its own Mahadasha delivers the houses it rules, sits in, and aspects — modified by its dignity and nakshatra lord.",
                "Retrograde dual-house influence is an interpretive convention, NOT universal dogma."
            ),
            samplePrompt = "Meri current MD/AD/PD aur Jupiter-Saturn transits abhi kis life area ko activate kar rahe hain?"
        ),
        JyotishSkillPack(
            id = "remedies_upayas",
            title = "Safe Vedic & Lal Kitab Remedial Shastra",
            tradition = "Parashari + Lal Kitab + Mantra Shastra",
            domains = listOf(),
            sourceGranthas = listOf(
                "Lal Kitab (Action-Based Upaya)",
                "Mantra Mahodadhi (classical principles)",
                "Phaladeepika",
                "Brihat Samhita (Ratna Adhyaya)"
            ),
            coreRules = listOf(
                "Remedies align habits, mindset, and karma — they NEVER override free will, medical care, legal action, or hard work.",
                "Always prioritize SAFE, zero-harm practices first: daily routine discipline, charity (Daan), Beej/Nama mantra, respectful speech, meditation, and volunteering.",
                "Gemstones (Ratna) amplify a planet — NEVER recommend powerful gems (like Blue Sapphire/Neelam, Hessonite/Gomed, Cat's Eye/Lehsuniya) blindly for functional malefics without trial and qualified review."
            ),
            decisionChecklist = listOf(
                "Tie every Upaya directly to a relevant house/planet from the user's question.",
                "Offer 2–3 gentle, practical, low-cost remedies instead of overwhelming rituals."
            ),
            exceptionsAndNuances = listOf(
                "Avoid fear-based remedies or expensive promises — authentic Jyotish empowers calm clarity."
            ),
            samplePrompt = "Mere chart ke hisaab se simple, safe aur practical daily Upayas kya honge?"
        ),
        JyotishSkillPack(
            id = "chamatkara_hora_sara_bhava",
            title = "Planet-in-House Phalita Classics",
            tradition = "Parashari + Kerala Classical",
            domains = listOf(QuestionDomain.GENERAL, QuestionDomain.CREATIVITY),
            sourceGranthas = listOf(
                "Chamatkara Chintamani (Narayana Bhatta)",
                "Hora Sara (Prithuyasas)",
                "Mansagari (Janardan Harji)",
                "Sanketa Nidhi (Kamalakara Bhatta)",
                "Jataka Desha Marga (Podumanai Somayaji)",
                "Hora Ratnam (Balabhadra)"
            ),
            coreRules = listOf(
                "Chamatkara Chintamani reads crisp, observable real-life outcomes for each Graha across all 12 houses — always blend sign dignity and lordship so textbook lines become living insight.",
                "Hora Sara prioritizes functional nature and planetary strength (Bala): a dignified planet delivers full promise; an afflicted/combust planet gives delayed or partial fruit.",
                "Jataka Desha Marga (Kerala canon) cross-checks both Lagna and house-lord dispositor strength before confirming life-stage outcomes.",
                "Mansagari links Raja Yogas directly to Kendra-Trikona conjunctions, mutual exchanges (Parivartana), and aspectual purity."
            ),
            decisionChecklist = listOf(
                "State the clear real-life manifestation first instead of listing raw textbook keywords.",
                "Cross-check dispositor strength and natural karaka before rating a placement strong or weak."
            ),
            exceptionsAndNuances = listOf(
                "A planet placed in a Dusthana (6/8/12) still gives resilience, research, foreign gains, or mastery when dignified or forming Vipreet Raja Yoga."
            ),
            samplePrompt = "Mere Lagna aur 1st house ke planets meri real-life personality aur life path kaise shape karte hain?"
        ),
        JyotishSkillPack(
            id = "kp_stellar_sublord",
            title = "KP Stellar Sub-Lord & Ruling Planets",
            tradition = "KP (Krishnamurti Paddhati)",
            domains = listOf(QuestionDomain.TURNING_POINTS, QuestionDomain.CAREER, QuestionDomain.MARRIAGE),
            sourceGranthas = listOf(
                "KP Reader I–VI (Prof. K.S. Krishnamurti principles)",
                "Nakshatra Chintamani",
                "Surya Siddhanta (stellar foundation)",
                "Garga Samhita (Nakshatra lore)"
            ),
            coreRules = listOf(
                "In stellar astrology, the Sign Lord gives the backdrop, the Star (Nakshatra) Lord shows what the planet signifies, and the Sub-Lord decides whether the event actually succeeds or gets delayed.",
                "Always read a planet together with its Nakshatra Lord — a planet placed in a strong house can still give unexpected results if its Star Lord rules 6/8/12.",
                "Event confirmation combines house-group significators: e.g., Marriage = 2-7-11, Career rise = 2-6-10-11, Property = 4-11-12, Foreign = 3-9-12."
            ),
            decisionChecklist = listOf(
                "Note the Nakshatra Lord of key planets when timing or explaining surprising twists.",
                "Label KP principles clearly as a supportive timing lens rather than mixing blindly with Parashari Yogas."
            ),
            exceptionsAndNuances = listOf(
                "Exact Placidus cuspal Sub-Lord degrees require exact birth-time precision down to the minute; when birth time may be approximate, speak in honest ranges."
            ),
            samplePrompt = "Nakshatra lord ke hisaab se mere career aur major events ka exact nature aur timing kaisa dikh raha hai?"
        ),
        JyotishSkillPack(
            id = "varshaphala_tajika_annual",
            title = "Varshaphala, Muntha & Tajika Annual",
            tradition = "Tajaka (Annual Horoscopy)",
            domains = listOf(QuestionDomain.TURNING_POINTS, QuestionDomain.GENERAL),
            sourceGranthas = listOf(
                "Tajika Neelakanthi (Nilakantha)",
                "Varshaphala (Suryakanta / Classical Tajaka)",
                "Tajika Sara",
                "Hayana Ratna (Balabhadra)"
            ),
            coreRules = listOf(
                "Muntha progresses 1 sign per completed year of life from natal Lagna — Muntha in 1/2/5/9/10/11 supports growth; 6/8/12 calls for patience, health care, and smart budgeting.",
                "Itthasala (applying orb aspect) between Lagnesha and Karyesha signals an event closing positively within the year; Ishrafa (separating) signals missed or already-passed momentum.",
                "Sahams (Punya, Vivaha, Yasha, Roga) sharpen the theme of the year when cross-checked against active Vimshottari Antardasha."
            ),
            decisionChecklist = listOf(
                "Highlight the person's core theme for the next 12 months cleanly before listing supporting planets.",
                "Always combine annual signals with the active Vimshottari MD/AD/PD so timing remains anchored."
            ),
            exceptionsAndNuances = listOf(
                "Never override a strong natal Dasha promise purely from one challenging annual factor."
            ),
            samplePrompt = "Aane wale 12 mahine mere liye overall kaise rahenge? Muntha aur Tajika view ke saath batao."
        ),
        JyotishSkillPack(
            id = "jaimini_chara_argala",
            title = "Jaimini Chara Dasha, Karakamsha & Argala",
            tradition = "Jaimini",
            domains = listOf(QuestionDomain.SPIRITUALITY, QuestionDomain.CAREER, QuestionDomain.MARRIAGE),
            sourceGranthas = listOf(
                "Jaimini Sutras (Maharishi Jaimini)",
                "Jaimini Padyamritam",
                "Vriddha Karika",
                "BPHS (Argala & Karaka chapters)"
            ),
            coreRules = listOf(
                "Atmakaraka (AK) shows the soul's main evolutionary lesson; Amatyakaraka (AmK) governs career status & counsel; Darakaraka (DK) describes spouse nature.",
                "Argala (intervention/support) operates from 2nd, 4th, and 11th houses (and secondary 5th); Virodhargala (obstruction) blocks from 12th, 10th, 3rd (and 9th).",
                "Arudha Lagna (A1) shows outward worldly image and status perception — distinct from Lagna (true self)."
            ),
            decisionChecklist = listOf(
                "Keep Jaimini factors (AK, AmK, DK, UL, Argala) clearly separated from Parashari house-lordship rules.",
                "Use AK/AmK/DK only for their matching domain (never force DK into career readings)."
            ),
            exceptionsAndNuances = listOf(
                "Unobstructed benefic Argala strongly sustains success even during demanding planetary periods."
            ),
            samplePrompt = "Mere Atmakaraka aur Argala ke hisaab se mera soul purpose aur career direction kya hai?"
        ),
        JyotishSkillPack(
            id = "prashna_muhurta_shastra",
            title = "Prashna Horary & Muhurta Electional",
            tradition = "Prashna + Muhurta",
            domains = listOf(QuestionDomain.TURNING_POINTS, QuestionDomain.GENERAL),
            sourceGranthas = listOf(
                "Prashna Marga (Harihara)",
                "Prashna Tantra (Nilakantha)",
                "Muhurta Chintamani (Rama Daivajna)",
                "Muhurta Martanda",
                "Narada Samhita",
                "Shatpanchashika (Prithuyasas)"
            ),
            coreRules = listOf(
                "In Muhurta, always harmonize all 5 limbs of Panchang (Tithi, Vara, Nakshatra, Yoga, Karana) plus Tara Bala and Chandra Bala relative to natal Moon.",
                "Avoid Rahu Kaal, Yamagandam, Vishti (Bhadra) Karana, and Rikta Tithis (4/9/14) for major auspicious launches, weddings, or big investments.",
                "Abhijit Muhurta (midday) acts as a powerful classical corrective window when urgent action cannot be postponed."
            ),
            decisionChecklist = listOf(
                "Name practical auspicious weekday/time principles plainly without scaring the user.",
                "Match the Muhurta recommendation directly to the task (marriage, business launch, travel, vehicle, or study)."
            ),
            exceptionsAndNuances = listOf(
                "A sincere heart and honest preparation multiply auspicious timing — Muhurta selects wind direction, not destiny."
            ),
            samplePrompt = "Koi naya kaam, job switch ya investment shuru karne ke liye mere chart ke hisaab se best Muhurta aur day kya rahega?"
        ),
        JyotishSkillPack(
            id = "vastu_samhita_shadbala",
            title = "Vastu, Shadbala & Ashtakavarga 337",
            tradition = "Samhita + Vastu + Mathematical Bala",
            domains = listOf(QuestionDomain.PROPERTY, QuestionDomain.WEALTH, QuestionDomain.HEALTH),
            sourceGranthas = listOf(
                "Mayamata (Vastu architecture)",
                "Manasara (Spatial Vastu)",
                "Brihat Samhita (Varahamihira)",
                "Viswakarma Prakash",
                "Phaladeepika (Ashtakavarga)",
                "BPHS (Shadbala & SAV 337 Bindus)"
            ),
            coreRules = listOf(
                "Sarvashtakavarga (SAV total 337 bindus): houses with 28+ bindus flourish reliably during transits; 30–36+ bindus create standout prosperity; below 25 calls for patience and budgeting.",
                "Shadbala separates potential from delivery: Sthana (dignity), Dig (direction: Ju/Me 1H, Su/Ma 10H, Sa 7H, Mo/Ve 4H), Kala, Cheshta, Naisargika, and Drik Bala.",
                "Vastu spatial alignment links NE (Ishanya/Jupiter) to clarity & prayer, SE (Agni/Venus) to kitchen & vitality, SW (Nairutya/Rahu-Earth) to stability & master room, NW (Vayu/Moon) to movement & guests."
            ),
            decisionChecklist = listOf(
                "Explain SAV bindus and Shadbala percentages in simple everyday language (e.g., high fuel vs low reserve).",
                "Keep Vastu tips practical, clutter-free, and zero-demolition."
            ),
            exceptionsAndNuances = listOf(
                "High Shadbala in a functional malefic gives endurance and grit rather than effortless luck."
            ),
            samplePrompt = "Mere ghar ka Vastu aur mere SAV bindus ke hisaab se kaunse life areas sabse strong hain?"
        )
    )

    /**
     * Select ONLY the Skill Pack(s) matching the active [TopicRoute] for RAG injection into Guruji AI.
     */
    fun skillsForRoute(route: TopicRoute): List<JyotishSkillPack> {
        val targetDomains = (listOf(route.primaryDomain) + route.crossTopics).toSet()
        val matched = SKILL_PACKS.filter { pack -> pack.domains.any { it in targetDomains } }
        return if (matched.isNotEmpty()) {
            matched.take(2)
        } else {
            listOfNotNull(SKILL_PACKS.firstOrNull { it.id == "timing_dasha_gochar" })
        }
    }

    fun search(query: String, traditionFilter: String? = null): List<JyotishSkillPack> {
        val q = query.trim().lowercase(Locale.US)
        return SKILL_PACKS.filter { pack ->
            val tradOk = traditionFilter.isNullOrBlank() || traditionFilter == "All" ||
                pack.tradition.contains(traditionFilter, ignoreCase = true)
            val queryOk = q.isBlank() ||
                pack.title.lowercase(Locale.US).contains(q) ||
                pack.tradition.lowercase(Locale.US).contains(q) ||
                pack.sourceGranthas.any { it.lowercase(Locale.US).contains(q) } ||
                pack.coreRules.any { it.lowercase(Locale.US).contains(q) }
            tradOk && queryOk
        }
    }
}
