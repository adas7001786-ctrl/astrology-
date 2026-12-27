package com.example.astro

import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Deterministic classical evaluator powering all 189 routes in AstroToolsCatalog.
 * Every reading uses real birth chart placements, researched Vedic rules, and live transits.
 */
object AdvancedToolsEvaluator {

    private val MUKHI_MAP = mapOf(
        "Sun" to "1 or 12 Mukhi", "Moon" to "2 Mukhi", "Mars" to "3 Mukhi",
        "Mercury" to "4 Mukhi", "Jupiter" to "5 Mukhi", "Venus" to "6 Mukhi",
        "Saturn" to "7 Mukhi", "Rahu" to "8 Mukhi", "Ketu" to "9 Mukhi"
    )

    private val DIRECTION_MAP = mapOf(
        "Fire" to "East / South-East", "Earth" to "South / South-West",
        "Air" to "West / North-West", "Water" to "North / North-East"
    )

    fun evaluate(
        tool: AstroTool,
        kundali: ComputedKundali,
        panchang: PanchangInfo,
        partnerSignIndex: Int,
        kpHoraryNumber: Int,
        kuaIsMale: Boolean
    ): ToolOutput {
        val numerology = VedicEphemeris.computeNumerology(
            kundali.chart.name,
            kundali.chart.birthYear.toInt(),
            kundali.chart.birthMonth.toInt(),
            kundali.chart.birthDay.toInt()
        )
        val lagnaSign = AstroConstants.RASHIS[kundali.ascendantSign]
        val lagnaLord = lagnaSign.lord
        val lagnaMeta = AstroConstants.GRAHAS.getValue(lagnaLord)
        val akPos = kundali.planets.firstOrNull { it.name == kundali.atmakaraka } ?: kundali.planets.first()
        val dkPos = kundali.planets.filter { it.name !in listOf("Rahu", "Ketu") }
            .minByOrNull { it.degreeInSign } ?: akPos

        // Divisional charts (D1, D2, D4, D7, D9, D10, D11, D12, etc.)
        tool.divisor?.let { d ->
            val placements = kundali.divisionalPlacements(d)
            val divLagna = placements["Lagna"] ?: kundali.ascendantSign
            val divSign = AstroConstants.RASHIS[divLagna]
            return ToolOutput(
                headline = "${tool.title} · Lagna in ${divSign.english}",
                keyMetrics = listOf("Varga" to "D$d", "Lagna" to divSign.english, "Lord" to divSign.lord),
                details = placements.entries.take(10).map { (body, sIdx) ->
                    val s = AstroConstants.RASHIS[sIdx]
                    "$body → ${s.glyph} ${s.english} (${s.sanskrit}) · Lord ${s.lord}"
                },
                sourceBook = "Brihat Parashara Hora Shastra — Shodashavarga",
                aiPrompt = "Explain my ${tool.title} (D$d) placements warmly like a master Jyotishi, especially Lagna in ${divSign.english}.",
                visualKind = ToolVisualKind.DIVISIONAL_CHART,
                divisor = d
            )
        }

        val id = tool.id
        return when {
            id == "cv_sudarshan" -> ToolOutput(
                headline = "Sudarshan Chakra Triple Wheel",
                keyMetrics = listOf("Inner" to kundali.lagnaName, "Mid" to kundali.moonSignName, "Outer" to kundali.sunSignName),
                details = listOf(
                    "Inner ring: Lagna chart (${kundali.lagnaName}) — physical path & identity.",
                    "Middle ring: Chandra chart (${kundali.moonSignName}) — mind, emotions & public flow.",
                    "Outer ring: Surya chart (${kundali.sunSignName}) — soul purpose, vitality & authority."
                ),
                sourceBook = "BPHS — Sudarshan Chakra Adhyaya",
                aiPrompt = "Synthesize my Sudarshan Chakra aligning my Lagna (${kundali.lagnaName}), Moon (${kundali.moonSignName}), and Sun (${kundali.sunSignName}).",
                visualKind = ToolVisualKind.SUDARSHAN
            )

            id == "cv_vimsopaka" -> {
                val vim = AdvancedJyotishEngine.computeVimsopakaBala(kundali)
                val peak = vim.maxByOrNull { it.value }
                ToolOutput(
                    headline = "Peak Vimsopaka: ${peak?.key} (${peak?.value}/20)",
                    keyMetrics = listOf("Scheme" to "16 Vargas", "Top" to (peak?.key ?: "Sun"), "Score" to "${peak?.value ?: 12.0}/20"),
                    details = vim.entries.sortedByDescending { it.value }.map { (p, sc) ->
                        val tier = when {
                            sc >= 15.0 -> "Purna (Strong)"
                            sc >= 10.0 -> "Madhya (Balanced)"
                            else -> "Needs Upaya"
                        }
                        "$p: $sc / 20 — $tier"
                    },
                    sourceBook = "BPHS — Shodashavarga Vimsopaka Bala",
                    aiPrompt = "Explain my Shodashavarga Vimsopaka Bala scores (${vim.entries.joinToString { "${it.key} ${it.value}/20" }}) and which planets deliver the cleanest Dasha results."
                )
            }

            id == "cv_arudha" || id == "sy_jaimini_adv" -> {
                val padas = AdvancedJyotishEngine.computeArudhaPadas(kundali)
                val al = padas.first()
                val ul = padas.last()
                ToolOutput(
                    headline = "AL in ${AstroConstants.RASHIS[al.second].english} · UL in ${AstroConstants.RASHIS[ul.second].english}",
                    keyMetrics = listOf("AL (Image)" to AstroConstants.RASHIS[al.second].english, "UL (Spouse)" to AstroConstants.RASHIS[ul.second].english, "AK" to kundali.atmakaraka),
                    details = padas.map { (label, sIdx, note) ->
                        "$label → ${AstroConstants.RASHIS[sIdx].english} ($note)"
                    },
                    sourceBook = "Jaimini Upadesha Sutras — Arudha Adhyaya",
                    aiPrompt = "Analyze my Jaimini Arudha Lagna (${AstroConstants.RASHIS[al.second].english}) and Upapada Lagna (${AstroConstants.RASHIS[ul.second].english}) for career perception and marriage."
                )
            }

            id == "cv_vargottama" -> {
                val vg = AdvancedJyotishEngine.computeVargottama(kundali)
                ToolOutput(
                    headline = if (vg.isEmpty()) "No Vargottama Planets (Balanced)" else "${vg.size} Vargottama Planet(s) Found",
                    keyMetrics = listOf("Count" to "${vg.size}", "D1 Lagna" to kundali.lagnaName, "Status" to if (vg.isNotEmpty()) "High Stability" else "Dynamic"),
                    details = if (vg.isEmpty()) {
                        listOf("Your planets shift signs between D1 and D9, giving growth through adaptability and diverse life phases.")
                    } else {
                        vg.map { "✦ $it — occupies the exact same sign in D1 & D9, gaining extraordinary stability." }
                    },
                    sourceBook = "Phaladeepika — Vargottama Bala",
                    aiPrompt = "Explain the power of my Vargottama planets (${vg.joinToString().ifBlank { "none" }}) across life and Dasha cycles."
                )
            }

            id == "cv_ephemeris" || id == "cv_bhava_chalit" || id == "cv_cusps" -> ToolOutput(
                headline = "${tool.title} (${kundali.chart.ayanamsha} ${String.format(Locale.US, "%.2f°", kundali.ayanamshaDeg)})",
                keyMetrics = listOf("Asc" to "${String.format(Locale.US, "%.1f°", kundali.ascendantDeg)}", "Moon" to kundali.moonSignName, "Ayan" to String.format(Locale.US, "%.2f°", kundali.ayanamshaDeg)),
                details = kundali.planets.map { p ->
                    "${p.glyph} ${p.name}: ${p.signName} ${p.formattedDegree()} · H${p.house} · ${p.nakshatraName} P${p.pada}${if (p.retrograde) " [R]" else ""}${if (p.combust) " [Combust]" else ""}"
                },
                sourceBook = "Surya Siddhanta & Swiss/Lahiri Conventions",
                aiPrompt = "Analyze my exact sidereal planetary degrees and Bhava cusp alignments for subtle life turning points."
            )

            id == "cv_house_lords" || id == "cv_bhavat_bhavam" -> ToolOutput(
                headline = "All 12 House Lords (Bhavesh) Map",
                keyMetrics = listOf("Lagna Lord" to lagnaLord, "9th Lord" to AstroConstants.RASHIS[(kundali.ascendantSign + 8) % 12].lord, "10th Lord" to AstroConstants.RASHIS[(kundali.ascendantSign + 9) % 12].lord),
                details = kundali.houseDetails.map { h ->
                    val mirrorHouse = ((h.house - 1) * 2) % 12 + 1
                    "H${h.house} (${h.signName}): Lord ${h.lord} in H${h.lordPlacedHouse} | Mirror Bhavat Bhavam H$mirrorHouse | SAV ${h.ashtakavargaBindus}"
                },
                sourceBook = "BPHS — Bhavesh Phala Adhyaya",
                aiPrompt = "Highlight the 3 strongest Bhavesh placements and Bhavat Bhavam mirrors in my Kundali for wealth, career, and relationships."
            )

            id == "cv_house_ladder" || id == "sy_ashtakavarga" || id == "st_av_gochar" -> {
                val sorted = kundali.ashtakavargaByHouse.mapIndexed { idx, pts -> (idx + 1) to pts }.sortedByDescending { it.second }
                ToolOutput(
                    headline = "Peak House: H${sorted.first().first} (${sorted.first().second} Bindus)",
                    keyMetrics = listOf("Total SAV" to "${kundali.ashtakavargaByHouse.sum()}", "Top" to "H${sorted.first().first} (${sorted.first().second})", "Lowest" to "H${sorted.last().first} (${sorted.last().second})"),
                    details = sorted.map { (h, pts) ->
                        val sign = AstroConstants.RASHIS[(kundali.ascendantSign + h - 1) % 12].english
                        "H$h ($sign): $pts bindus — ${if (pts >= 30) "Powerhouse" else if (pts >= 28) "Auspicious" else if (pts >= 25) "Balanced" else "Needs Care"}"
                    },
                    sourceBook = "BPHS — Sarvashtakavarga",
                    aiPrompt = "Interpret my Sarvashtakavarga house ranking and explain how to leverage my highest-bindu houses right now.",
                    visualKind = ToolVisualKind.ASHTAKAVARGA
                )
            }

            id == "cv_ayanamsa" -> ToolOutput(
                headline = "Sidereal Offset: ${String.format(Locale.US, "%.4f°", kundali.ayanamshaDeg)}",
                keyMetrics = listOf("System" to kundali.chart.ayanamsha, "Chitrapaksha" to String.format(Locale.US, "%.2f°", kundali.ayanamshaDeg), "KP Approx" to String.format(Locale.US, "%.2f°", kundali.ayanamshaDeg - 0.10)),
                details = listOf(
                    "Lahiri (Chitrapaksha): standard Government of India official Ayanamsha.",
                    "KP New Ayanamsha: roughly 6 arc-minutes below Lahiri for fine Sub-Lord cusps.",
                    "B.V. Raman Ayanamsha: roughly 1.4° less than Lahiri, used in classical South Indian texts."
                ),
                sourceBook = "Indian Ephemeris & KP Reader I",
                aiPrompt = "Explain briefly how ${kundali.chart.ayanamsha} Ayanamsha shapes my sidereal Kundali versus tropical Western signs."
            )

            id == "dt_yogini" -> {
                val y = AdvancedJyotishEngine.computeYoginiDasha(kundali)
                ToolOutput(
                    headline = "Active Yogini: ${y.currentName} (${y.currentLord})",
                    keyMetrics = listOf("Yogini" to y.currentName, "Sub-Period" to y.antardashaName, "Cycle" to "36 Years"),
                    details = y.sequenceLines,
                    sourceBook = "Classical Yogini Dasha — (Nakshatra + 3) mod 8",
                    aiPrompt = "Read my active Yogini Dasha (${y.currentName}–${y.antardashaName}) together with my Vimshottari ${kundali.currentMahadasha}–${kundali.currentAntardasha}."
                )
            }

            id == "dt_5level" -> {
                val levels = AdvancedJyotishEngine.computeFiveLevelDasha(kundali)
                ToolOutput(
                    headline = "5-Level Timing: ${levels.joinToString("/") { it.second.take(2) }}",
                    keyMetrics = listOf("MD" to levels[0].second, "AD" to levels[1].second, "PD" to levels[2].second),
                    details = levels.map { (lvl, lord) -> "$lvl → $lord (Ruled by ${AstroConstants.GRAHAS[lord]?.sanskritGem ?: lord})" },
                    sourceBook = "BPHS — Sukshma & Prana Vimshottari",
                    aiPrompt = "Interpret the 5-level timing stack active right now: ${levels.joinToString { "${it.first}: ${it.second}" }}."
                )
            }

            id == "dt_choghadiya" -> {
                val daySlots = AdvancedJyotishEngine.computeChoghadiya(isNight = false)
                val nightSlots = AdvancedJyotishEngine.computeChoghadiya(isNight = true)
                ToolOutput(
                    headline = "${panchang.vara} Choghadiya (Day & Night)",
                    keyMetrics = listOf("Day Start" to daySlots.first().substringAfter("  ").substringBefore(" "), "Night Start" to nightSlots.first().substringAfter("  ").substringBefore(" "), "Slots" to "16 Daily"),
                    details = listOf("— DAYTIME CHOGHADIYA —") + daySlots + listOf("— NIGHTTIME CHOGHADIYA —") + nightSlots,
                    sourceBook = "Muhurta Chintamani — Choghadiya Table",
                    aiPrompt = "Pick the top 2 Choghadiya windows today for important career or personal decisions based on my chart."
                )
            }

            id == "dt_hora_muhurat" -> {
                val horas = AdvancedJyotishEngine.computePlanetaryHoras()
                ToolOutput(
                    headline = "${panchang.vara} Planetary Horas (${panchang.varaLord} Day)",
                    keyMetrics = listOf("Day Lord" to panchang.varaLord, "Order" to "Chaldean", "Count" to "12 Day Slots"),
                    details = horas,
                    sourceBook = "Classical Hora Shastra",
                    aiPrompt = "Tell me which planetary Hora today is best for meetings, finance, creativity, and rest for my ${kundali.lagnaName} Lagna."
                )
            }

            id == "dt_tara_chandra" || id == "st_tara_bala" || id == "dt_chandrashtama" || id == "dt_gand_mool" -> {
                val tc = AdvancedJyotishEngine.computeTaraAndChandra(kundali, panchang)
                ToolOutput(
                    headline = tc["Tara Bala"] ?: "Tara Bala Snapshot",
                    keyMetrics = listOf("Birth Star" to kundali.moonNakshatraName, "Today" to panchang.nakshatraName, "Chandra" to (tc["Chandra Bala"]?.substringBefore(" (") ?: "H1")),
                    details = tc.entries.map { "${it.key}: ${it.value}" },
                    sourceBook = "Muhurta Chintamani — Navatara & Chandra Bala",
                    aiPrompt = "Give me practical advice for today based on my Tara Bala (${tc["Tara Bala"]}) and Chandra Bala (${tc["Chandra Bala"]})."
                )
            }

            id == "st_tajika_mudda" || id == "dt_annual_chart" || id == "st_varshphal" || id == "dt_solar_return" || id == "dt_year_ahead" -> {
                val mudda = AdvancedJyotishEngine.computeTajikaMuddaDasha(kundali)
                val solarYear = Calendar.getInstance().get(Calendar.YEAR)
                val muntha = (kundali.ascendantSign + (solarYear - kundali.chart.birthYear.toInt()).coerceAtLeast(0)) % 12
                ToolOutput(
                    headline = "Varshaphal $solarYear · Muntha in ${AstroConstants.RASHIS[muntha].english}",
                    keyMetrics = listOf("Year" to "$solarYear", "Muntha" to AstroConstants.RASHIS[muntha].english, "Scale" to "360 Days"),
                    details = listOf("Muntha Lord: ${AstroConstants.RASHIS[muntha].lord} (Placed in H${((muntha - kundali.ascendantSign + 12) % 12) + 1} from Lagna)") + mudda,
                    sourceBook = "Tajika Neelakanthi — Mudda Dasha (×3 days/yr)",
                    aiPrompt = "Explain my $solarYear Varshaphal with Muntha in ${AstroConstants.RASHIS[muntha].english} and key Mudda Dasha turning points."
                )
            }

            id == "st_jusa_clinch" -> {
                val clinch = AdvancedJyotishEngine.computeDoubleTransitHouses(kundali, panchang)
                val houseList = if (clinch.isEmpty()) "None directly right now" else clinch.joinToString { "H$it (${AstroConstants.RASHIS[(kundali.ascendantSign + it - 1) % 12].english})" }
                ToolOutput(
                    headline = if (clinch.isNotEmpty()) "Double Transit Active on H${clinch.joinToString(", H")}" else "Steady Background Transit",
                    keyMetrics = listOf("Jupiter" to (panchang.transitPlanets.firstOrNull { it.name == "Jupiter" }?.signName ?: "—"), "Saturn" to (panchang.transitPlanets.firstOrNull { it.name == "Saturn" }?.signName ?: "—"), "Clinched" to "${clinch.size} Houses"),
                    details = listOf(
                        "Simultaneous Jupiter + Saturn clinch houses: $houseList",
                        "Classical rule (K.N. Rao): Major events manifest when BOTH Guru & Shani aspect or occupy a house/lord activated by Dasha."
                    ),
                    sourceBook = "Advanced Parashari Double Transit Principle",
                    aiPrompt = "Predict the exact real-world events triggered by my Jupiter + Saturn Double Transit on houses: $houseList."
                )
            }

            id == "kp_horary_249" -> {
                val entry = AdvancedJyotishEngine.kpHorary(kpHoraryNumber)
                val sName = AstroConstants.RASHIS[entry.signIndex].english
                ToolOutput(
                    headline = "KP #$kpHoraryNumber · $sName Sub: ${entry.subLord}",
                    keyMetrics = listOf("Sign Lord" to entry.signLord, "Star Lord" to entry.starLord, "Sub Lord" to entry.subLord),
                    details = listOf(
                        "Selected Horary Number: #$kpHoraryNumber of ${AdvancedJyotishEngine.KP_249_TABLE.size}",
                        "Zodiac Arc: ${String.format(Locale.US, "%.2f°", entry.startDeg % 30)}–${String.format(Locale.US, "%.2f°", entry.endDeg % 30)} in $sName",
                        "Sign Lord sets the stage (${entry.signLord}), Star Lord drives the event (${entry.starLord}), Sub-Lord decides YES/NO (${entry.subLord})."
                    ),
                    sourceBook = "KP Reader VI — 249 Horary Sub-Lord Table",
                    aiPrompt = "Give a clear KP Horary judgment for number #$kpHoraryNumber (Sign Lord ${entry.signLord}, Star Lord ${entry.starLord}, Sub-Lord ${entry.subLord}) related to my current question.",
                    visualKind = ToolVisualKind.KP_HORARY
                )
            }

            id == "kp_system" || id == "kp_significators" || id == "kp_judgement" || id == "kp_ruling_planets" -> {
                val rp = panchang.transitPlanets.filter { it.name in listOf("Moon", "Sun") }
                ToolOutput(
                    headline = "KP Sub-Lord Map (${kundali.chart.ayanamsha})",
                    keyMetrics = listOf("Day Lord" to panchang.varaLord, "Moon Star" to panchang.nakshatraLord, "Ayan" to String.format(Locale.US, "%.2f°", kundali.ayanamshaDeg)),
                    details = kundali.planets.map { p ->
                        val kp = AdvancedJyotishEngine.kpForLongitude(p.siderealLon)
                        "${p.name} (H${p.house}): Sign ${kp.signLord} · Star ${kp.starLord} · Sub ${kp.subLord}"
                    } + rp.map { "Live RP Transit ${it.name}: ${it.signName} (${it.nakshatraName})" },
                    sourceBook = "KP Reader Series — Sign/Star/Sub Lords",
                    aiPrompt = "Use my KP Sign, Star, and Sub-Lords to evaluate career growth and relationship timing."
                )
            }

            id == "kp_bnn" || id == "st_nadi_disha" || id == "kp_nadi" || id == "kp_raghuraman" -> {
                val groups = AdvancedJyotishEngine.computeBnnDirectional(kundali)
                ToolOutput(
                    headline = "BNN 4-Direction Trine Combinations",
                    keyMetrics = listOf("Focus" to if (id == "kp_raghuraman") "Career Lens" else "All Life", "Method" to "1-5-9 / 2-6-10", "Tradition" to "Bhrigu Nandi"),
                    details = groups.map { (title, desc) -> "$title: $desc" },
                    sourceBook = "Bhrigu Nandi Nadi (R.G. Rao / Raghuraman)",
                    aiPrompt = "Read my Bhrigu Nandi Nadi directional planetary combinations (especially Saturn for career & Jupiter for self) and predict major shifts."
                )
            }

            id == "kp_special_lagnas" -> {
                val lagnas = AdvancedJyotishEngine.computeSpecialLagnas(kundali)
                ToolOutput(
                    headline = "Five Special Lagnas (Vishesha Lagna)",
                    keyMetrics = listOf("BL" to lagnas[0].second.substringBefore(" "), "HL" to lagnas[1].second.substringBefore(" "), "IL" to lagnas[3].second.substringBefore(" ")),
                    details = lagnas.map { (n, pos, desc) -> "$n: $pos — $desc" },
                    sourceBook = "BPHS & Uttara Kalamrita — Vishesha Lagnas",
                    aiPrompt = "Synthesize my Bhava, Hora, Ghati, Indu, and Sri Lagnas for wealth, authority, and fortune."
                )
            }

            id == "kp_ramal" || id == "st_prashna_now" -> {
                val seed = (Calendar.getInstance().get(Calendar.MINUTE) + panchang.tithiIndex + kundali.moonSignIndex)
                val cast = AdvancedJyotishEngine.computeRamalPrashna(seed)
                ToolOutput(
                    headline = "Ramal Prashna · ${cast.last().second.substringBefore(":")}",
                    keyMetrics = listOf("Tithi" to panchang.tithiName, "Star" to panchang.nakshatraName, "Hora" to panchang.varaLord),
                    details = cast.map { (role, res) -> "$role → $res" },
                    sourceBook = "Classical Ramal & Prashna Shastra",
                    aiPrompt = "Interpret this Ramal Prashna cast (${cast.joinToString { "${it.first}: ${it.second}" }}) with grounded advice."
                )
            }

            id == "kp_loshu" -> {
                val missing = (1..9).filter { (numerology.loShuGrid[it] ?: 0) == 0 }
                ToolOutput(
                    headline = "Lo Shu 3×3 Grid · ${9 - missing.size}/9 Planes Active",
                    keyMetrics = listOf("Mulank" to "${numerology.mulank}", "Bhagyank" to "${numerology.bhagyank}", "Missing" to "${missing.size}"),
                    details = listOf(
                        "Active Digits: ${numerology.loShuGrid.entries.joinToString { "${it.key}×${it.value}" }}",
                        "Missing Numbers (Growth Planes): ${missing.joinToString().ifBlank { "All 9 present!" }}",
                        "Ruling Planet: ${numerology.rulingPlanet}"
                    ),
                    sourceBook = "Lo Shu Magic Square & Anka Jyotish",
                    aiPrompt = "Interpret my Lo Shu grid (missing numbers: ${missing.joinToString().ifBlank { "none" }}) and suggest gentle balance remedies.",
                    visualKind = ToolVisualKind.LO_SHU
                )
            }

            id == "lr_kua" -> {
                val (kua, group, dirs) = AdvancedJyotishEngine.computeKua(kundali.chart.birthYear.toInt(), kuaIsMale)
                ToolOutput(
                    headline = "Kua #$kua · $group",
                    keyMetrics = listOf("Kua" to "$kua", "Group" to group.substringBefore(" "), "Gender" to if (kuaIsMale) "Male" else "Female"),
                    details = dirs,
                    sourceBook = "Ba Zhai / Eight Mansions Kua Formula",
                    aiPrompt = "Give practical desk, sleep, and entrance direction tips for Kua #$kua ($group).",
                    visualKind = ToolVisualKind.KUA_GENDER
                )
            }

            id == "sy_shadbala" -> ToolOutput(
                headline = "Shadbala Peak: ${kundali.shadbalaPercent.maxByOrNull { it.value }?.key ?: "Jupiter"}",
                keyMetrics = listOf("Top" to (kundali.shadbalaPercent.maxByOrNull { it.value }?.key ?: "Jupiter"), "Peak" to "${kundali.shadbalaPercent.values.maxOrNull() ?: 80}%", "Lagna" to kundali.lagnaName),
                details = kundali.shadbalaPercent.entries.sortedByDescending { it.value }.map { (k, v) -> "$k — $v% strength" },
                sourceBook = "BPHS — Shadbala Adhyaya",
                aiPrompt = "Interpret my Shadbala planetary power bars and how to lean into my strongest planets.",
                visualKind = ToolVisualKind.SHADBALA
            )

            id == "sy_aspect_matrix" -> ToolOutput(
                headline = "Complete Parashari Drishti Matrix",
                keyMetrics = listOf("Special" to "Ma/Ju/Sa", "Nodes" to "5 / 7 / 9", "Houses" to "1–12"),
                details = AdvancedJyotishEngine.aspectedHouseMatrixRows(kundali).map { (p, hs) -> "$p aspects → ${hs.joinToString { "H$it" }}" },
                sourceBook = "BPHS — Graha Drishti Adhyaya",
                aiPrompt = "Point out the most impactful mutual or special planetary aspects (Drishti) inside my Kundali.",
                visualKind = ToolVisualKind.ASPECT_MATRIX
            )

            id == "sy_element_balance" -> {
                val eb = AdvancedJyotishEngine.computeElementBalance(kundali)
                val dominant = eb.maxByOrNull { it.value }?.key ?: "Fire"
                ToolOutput(
                    headline = "Dominant Element: $dominant",
                    keyMetrics = listOf("Fire" to "${eb["Fire"]}", "Earth" to "${eb["Earth"]}", "Air/Water" to "${eb["Air"]}/${eb["Water"]}"),
                    details = eb.entries.map { "${it.key}: ${it.value} planet(s)" } + listOf("Auspicious Balancing Direction: ${DIRECTION_MAP[dominant]}"),
                    sourceBook = "Classical Pancha Mahabhuta & Jyotish",
                    aiPrompt = "How does my elemental balance (${eb.entries.joinToString { "${it.key} ${it.value}" }}) shape my personality and wellness?"
                )
            }

            id == "pd_samvat" || id == "pd_lunar_masa" || id == "pd_ayana_ritu" || id == "pd_born_tithi" || id == "pd_born_weekday" -> {
                val cal = Calendar.getInstance()
                val sam = AdvancedJyotishEngine.computeSamvat(
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)
                )
                val birthCal = Calendar.getInstance().apply {
                    set(kundali.chart.birthYear.toInt(), (kundali.chart.birthMonth.toInt() - 1).coerceIn(0, 11), kundali.chart.birthDay.toInt())
                }
                val days = listOf("Sunday (Sun)", "Monday (Moon)", "Tuesday (Mars)", "Wednesday (Mercury)", "Thursday (Jupiter)", "Friday (Venus)", "Saturday (Saturn)")
                val birthWeekday = days[(birthCal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)]
                ToolOutput(
                    headline = "${sam["Vikram Samvat"]} · ${sam["Approx Lunar Masa"]}",
                    keyMetrics = listOf("Vikram" to (sam["Vikram Samvat"] ?: "VS"), "Shaka" to (sam["Shaka Samvat"] ?: "SS"), "Masa" to (sam["Approx Lunar Masa"] ?: "—")),
                    details = sam.entries.map { "${it.key}: ${it.value}" } + listOf("Your Born Weekday: $birthWeekday"),
                    sourceBook = "Surya Siddhanta & Indian National Calendar",
                    aiPrompt = "Share the spiritual meaning of my birth weekday ($birthWeekday) and today's ${sam["Approx Lunar Masa"]} season."
                )
            }

            id == "pd_brahma" || id == "pd_rgy" || id == "pd_abhijit" || id == "pd_rise_set" || id == "dt_muhurat_finder" || id == "dt_election" -> {
                val timings = AdvancedJyotishEngine.computeDailyTimings()
                ToolOutput(
                    headline = "Sacred Daily Timings · ${panchang.vara}",
                    keyMetrics = listOf("Brahma" to "04:24 AM", "Abhijit" to "11:36 AM", "Rahu Kaal" to panchang.rahuKaal.substringBefore(" –")),
                    details = timings.entries.map { "${it.key}: ${it.value}" } + listOf("Rahu Kaal: ${panchang.rahuKaal}", "Yamagandam: ${panchang.yamagandam}"),
                    sourceBook = "Muhurta Chintamani",
                    aiPrompt = "Suggest the best timing today to launch my top priority based on these Muhurtas and my ${kundali.moonSignName} Moon."
                )
            }

            id == "ll_wealth_score" || id == "lr_wealth" || id == "dt_wealth_windows" -> {
                val (score, grade) = AdvancedJyotishEngine.computeWealthScore(kundali)
                ToolOutput(
                    headline = "Wealth Score: $score / 100 ($grade)",
                    keyMetrics = listOf("Score" to "$score%", "H2 SAV" to "${kundali.ashtakavargaByHouse.getOrNull(1) ?: 28}", "H11 SAV" to "${kundali.ashtakavargaByHouse.getOrNull(10) ?: 28}"),
                    details = listOf(
                        "Derived from 2nd house (savings), 11th house (gains), Jupiter & Venus Shadbala.",
                        "Active Dasha (${kundali.currentMahadasha}/${kundali.currentAntardasha}) governs current wealth acceleration.",
                        "Practical note: Align savings rituals with Thursdays (Jupiter) and Fridays (Venus)."
                    ),
                    sourceBook = "BPHS — Dhana Yoga & Sarvashtakavarga",
                    aiPrompt = "Analyze my Wealth Score ($score/100, $grade) and highlight my best financial breakthrough timing."
                )
            }

            id == "ll_rel_score" || id == "lr_marriage" || id == "ll_spouse_portrait" || id == "lr_darakaraka" -> {
                val rScore = AdvancedJyotishEngine.computeRelationshipScore(kundali)
                ToolOutput(
                    headline = "Harmony Score: $rScore / 100 · DK ${dkPos.name}",
                    keyMetrics = listOf("Score" to "$rScore%", "Darakaraka" to dkPos.name, "H7 Sign" to AstroConstants.RASHIS[(kundali.ascendantSign + 6) % 12].english),
                    details = listOf(
                        "Darakaraka (lowest-degree spouse significator): ${dkPos.name} in ${dkPos.signName} (H${dkPos.house}, ${dkPos.formattedDegree()}).",
                        "7th House Lord: ${AstroConstants.RASHIS[(kundali.ascendantSign + 6) % 12].lord}.",
                        "Navamsa (D9) strengthens long-term marital depth and shared dharma."
                    ),
                    sourceBook = "Jaimini Sutras & Phaladeepika (Kalatra Bhava)",
                    aiPrompt = "Describe my spouse traits, relationship harmony ($rScore/100), and marriage timing from my Darakaraka ${dkPos.name} and 7th house."
                )
            }

            id == "st_av_90" -> {
                val w90 = AdvancedJyotishEngine.computeAshtakavargaGochar90(kundali, panchang)
                ToolOutput(
                    headline = "90-Day Ashtakavarga Windows",
                    keyMetrics = listOf("Span" to "90 Days", "Peak SAV" to "${kundali.ashtakavargaByHouse.maxOrNull() ?: 30}", "Moon" to kundali.moonSignName),
                    details = w90,
                    sourceBook = "Ashtakavarga Transit Principles",
                    aiPrompt = "Turn these 90-day Ashtakavarga peak windows into an action plan for work, money, and peace."
                )
            }

            id == "sec_wallpapers" -> ToolOutput(
                headline = "Cosmic Lucky Wallpaper · ${lagnaSign.english}",
                keyMetrics = listOf("Lagna" to kundali.lagnaName, "Moon" to kundali.moonSignName, "Color" to lagnaMeta.gemstone),
                details = listOf(
                    "Tailored to your Lagna Lord ($lagnaLord) & sacred geometry mandala.",
                    "Screenshot the glowing aura card above to set it as your phone lock screen!"
                ),
                sourceBook = "Vedic Color & Yantra Resonance",
                aiPrompt = "Suggest affirmations and sacred colors aligned with my ${kundali.lagnaName} Lagna wallpaper aura.",
                visualKind = ToolVisualKind.LUCKY_WALLPAPER
            )

            id == "lr_health_vault" || id == "st_health_scan" || id == "lr_longevity" || id == "ll_maraka_care" || id == "dt_health_alerts" -> ToolOutput(
                headline = "Wellness & Vitality Overview (${lagnaSign.element} Lagna)",
                keyMetrics = listOf("Lagna Lord" to lagnaLord, "Sun" to "${kundali.shadbalaPercent["Sun"] ?: 75}%", "Moon" to "${kundali.shadbalaPercent["Moon"] ?: 75}%"),
                details = listOf(
                    "Classical Jyotish wellness links ${lagnaSign.element} Lagna to balanced daily rhythm, sleep & stress care.",
                    "Supportive practice: Morning sunlight, hydration, and pranayama aligned with ${lagnaMeta.day}.",
                    "Gentle Note: Astrology offers reflective lifestyle awareness only and is never a medical diagnosis or lifespan certainty."
                ),
                sourceBook = "Ayurvedic Jyotish & BPHS Wellness Notes",
                aiPrompt = "Give me gentle, grounded wellness, sleep, and Ayurvedic routine ideas based on my ${kundali.lagnaName} Lagna (avoid medical diagnosis)."
            )

            id.contains("milan") || id.contains("compat") || id.contains("star_match") || id == "lr_nadi_dosha" -> {
                val match = VedicEphemeris.computeAshtakoota(kundali.moonSignIndex, partnerSignIndex)
                ToolOutput(
                    headline = "${match.totalScore}/36 Gunas — ${match.verdict}",
                    keyMetrics = listOf("Sign A" to match.signA, "Sign B" to match.signB, "Score" to "${match.totalScore}/36"),
                    details = match.kootas.map { "${it.name}: ${it.earned}/${it.max} — ${it.note}" },
                    sourceBook = "Ashtakoota Melapaka (Brihat Parashara)",
                    aiPrompt = "Analyze ${tool.title} compatibility between ${match.signA} and ${match.signB} (${match.totalScore}/36 Gunas)."
                )
            }

            id.contains("num") || id == "lr_chaldean" || id == "lr_birthday_num" || id == "lr_name_map" -> ToolOutput(
                headline = "Life Path ${numerology.lifePath} · Mulank ${numerology.mulank}",
                keyMetrics = listOf("Life Path" to "${numerology.lifePath}", "Bhagyank" to "${numerology.bhagyank}", "Chaldean" to "${numerology.chaldeanNumber}"),
                details = listOf(
                    "Ruling Planet: ${numerology.rulingPlanet} · Lucky Day: ${numerology.luckyDay}",
                    "Pythagorean Expression Number: ${numerology.expressionNumber}",
                    "Chaldean Name Number: ${numerology.chaldeanNumber}"
                ),
                sourceBook = "Anka Jyotish & Chaldean Numerology",
                aiPrompt = "Interpret ${tool.title} using my Life Path ${numerology.lifePath}, Mulank ${numerology.mulank}, Bhagyank ${numerology.bhagyank}, and Chaldean ${numerology.chaldeanNumber}."
            )

            id == "lr_gemstones" || id == "lr_rudraksha" || id == "lr_mantra" || id == "lr_daan" || id == "lr_colour" || id == "lr_remedies" || id == "kp_lal_kitab" || id == "pd_vrat_parva" || id == "pd_meditation" -> ToolOutput(
                headline = "Supportive Remedy: $lagnaLord (${lagnaMeta.sanskritGem})",
                keyMetrics = listOf("Ratna" to lagnaMeta.gemstone, "Rudraksha" to (MUKHI_MAP[lagnaLord] ?: "5 Mukhi"), "Day" to lagnaMeta.day),
                details = listOf(
                    "Primary Gemstone: ${lagnaMeta.gemstone} (${lagnaMeta.sanskritGem}) · Uparatna: ${lagnaMeta.uparatna}",
                    "Beej Mantra: ${lagnaMeta.mantra}",
                    "Charity (Daan): ${lagnaMeta.charity}",
                    "Wearing Guide: ${lagnaMeta.metal}, ${lagnaMeta.finger} (trial safely 3–7 days)."
                ),
                sourceBook = "Lal Kitab & Ratna Shastra",
                aiPrompt = "Give personalized, practical ${tool.title} recommendations for my ${kundali.lagnaName} Lagna and active ${kundali.currentMahadasha} Dasha."
            )

            id == "kp_tarot" -> {
                val seed = (kundali.moonSignIndex + panchang.tithiIndex + kundali.chart.birthDay.toInt()) % AstroConstants.MAJOR_ARCANA.size
                val c = AstroConstants.MAJOR_ARCANA[seed]
                ToolOutput(
                    headline = "${c.roman}. ${c.name} — ${c.vedicTheme}",
                    keyMetrics = listOf("Planet" to c.planetOrSign, "Arcana" to c.roman, "Theme" to c.vedicTheme.substringBefore(" ")),
                    details = listOf("Upright Message: ${c.uprightMeaning}", "Affirmation: “${c.affirmation}”"),
                    sourceBook = "Archetypal Tarot & Vedic Synthesis",
                    aiPrompt = "Weave a deep Vedic tarot interpretation for ${c.name} aligned with my ${kundali.moonSignName} Moon."
                )
            }

            id == "sec_plans" -> ToolOutput(
                headline = "JyotishVeda Full Cosmic Access",
                keyMetrics = listOf("Tools" to "${AstroToolsCatalog.ALL_TOOLS.size}", "Guruji AI" to "Unlimited", "Cloud" to "Synced"),
                details = listOf(
                    "All 189 Vedic calculators, D1–D60 charts, Sudarshan Chakra & Lo Shu Grid are unlocked.",
                    "Multimodal Guruji AI reads English, Hinglish, Hindi & attached Kundali/palm images.",
                    "Saved Kundalis, chat history & journal readings sync safely with your Google Account."
                ),
                sourceBook = "JyotishVeda App Guide",
                aiPrompt = "Briefly welcome me and recommend the top 3 tools to explore first for my ${kundali.lagnaName} Lagna."
            )

            else -> {
                // Rich contextual fallback grounded in real active chart + transit details for every remaining route
                val activeYogas = kundali.yogas.filter { it.isPresent }.joinToString { it.name }.ifBlank { "Subtle house exchanges" }
                val activeDoshas = kundali.doshas.filter { it.isActive }.joinToString { "${it.name} (${it.severity})" }.ifBlank { "No severe active dosha" }
                ToolOutput(
                    headline = "${tool.title} · ${kundali.lagnaName} Lagna",
                    keyMetrics = listOf("Moon" to kundali.moonSignName, "Star" to kundali.moonNakshatraName, "Dasha" to "${kundali.currentMahadasha.take(3)}/${kundali.currentAntardasha.take(3)}"),
                    details = listOf(
                        tool.subtitle,
                        "Active Timing: ${kundali.currentMahadasha} MD / ${kundali.currentAntardasha} AD / ${kundali.currentPratyantardasha} PD",
                        "Today's Sky: ${panchang.paksha} ${panchang.tithiName}, ${panchang.nakshatraName} (${panchang.moonPhaseName})",
                        "Yogas: $activeYogas",
                        "Dosha Check: $activeDoshas",
                        "Tap 'Ask Guruji AI to Interpret' below for a full custom prediction using D1, D9, D10 & Drishti!"
                    ),
                    sourceBook = "Classical Jyotish Corpus (BPHS, Phaladeepika, Jaimini, KP)",
                    aiPrompt = "Provide a deep, specific, human-style Vedic analysis and timing prediction for '${tool.title}' (${tool.subtitle}) using my full D1, D9, D10, Drishti, and active MD/AD/PD."
                )
            }
        }
    }
}
