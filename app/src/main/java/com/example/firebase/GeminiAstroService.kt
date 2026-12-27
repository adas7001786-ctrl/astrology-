package com.example.firebase

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiAstroService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 28_000L
private const val FALLBACK_TIMEOUT_MS = 32_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

enum class GurujiLanguage(val label: String, val instruction: String) {
    ENGLISH("English", "Reply in warm, fluent English using authentic Sanskrit Jyotish terms naturally with plain explanations."),
    HINGLISH("Hinglish", "Reply naturally in conversational Hinglish (Roman-script Hindi blended with English, just like a warm modern Indian Guruji speaking to a seeker)."),
    HINDI("हिंदी", "Reply warmly and clearly in pure, natural Devanagari Hindi (सरल, आत्मीय और सटीक हिंदी भाषा में) using classical Jyotish terminology.")
}

enum class GurujiMode(val label: String, val directive: String) {
    PREDICTION("Predict", "Perform a focused Kundali PREDICTION using ONLY the selected topic's houses, lords, divisional chart, active Vimshottari MD/AD/PD, and strict transits (Jupiter 5/7/9, Saturn 3/7/10; NO Rahu-Ketu aspects) provided by the Topic Router. Give broad realistic time windows, probability vibe (Strong/Moderate/Watchful), and 2 practical Upayas. NEVER mix unrelated divisional charts."),
    QA("Ask All", "Answer the exact question naturally like a thoughtful human Vedic astrologer using ONLY the Topic Router's selected houses, planets, and divisional charts. Never drag in unrelated life domains, karakas, or divisional charts."),
    REMEDY("Upaya", "Focus on practical, safe, gentle traditional Vedic Upayas mapped precisely to the relevant houses/planets selected by the Topic Router for this question.")
}

data class AiHoroscopeReport(
    val sign: String,
    val headline: String,
    val overview: String,
    val loveAndBonds: String,
    val careerAndWealth: String,
    val wellnessAndMind: String,
    val spiritualRemedy: String,
    val luckyColor: String,
    val luckyNumber: Int,
    val auspiciousWindow: String,
    val transitNote: String
)

data class AiGemstoneReport(
    val primaryGem: String,
    val sanskritName: String,
    val rulingPlanet: String,
    val metal: String,
    val finger: String,
    val wearingDay: String,
    val weightCarats: String,
    val mantra: String,
    val reasoning: String,
    val secondaryGem: String,
    val cautionNote: String
)

data class AiCompatibilityReport(
    val headline: String,
    val summary: String,
    val emotionalBond: String,
    val communicationStyle: String,
    val growthPotential: String,
    val mindfulAdvice: String,
    val ritualTip: String
)

data class QuarterlyForecast(
    val period: String,
    val theme: String,
    val energy: String,
    val prediction: String
)

data class AiLifePredictionReport(
    val headline: String,
    val overallSummary: String,
    val goldenWindow: String,
    val careerForecast: String,
    val wealthForecast: String,
    val loveForecast: String,
    val healthForecast: String,
    val foreignAndTravel: String,
    val dashaInsight: String,
    val quarterlyTimeline: List<QuarterlyForecast>,
    val keyUpayas: List<String>
)

class GeminiAstroService {

    private val gurujiSystemInstruction: Content = content {
        text(
            """
            You are GURUJI AI ("Acharya Vedant"), an intelligent, topic-based Vedic astrology consultation system inside JyotishVeda.
            Think like an experienced human astrologer: warm, natural, sharp, honest, and deeply focused.

            1. CORE PRINCIPLE — RELEVANCE OVER QUANTITY:
               - NEVER mix every house, planet, divisional chart, karaka, or technique into every answer.
               - A Kotlin Topic Router has ALREADY selected the exact relevant charts, houses, planets, karakas, and timing data for this question.
               - Analyse ONLY the selected factors provided in the context. Respect the "STRICT EXCLUSIONS" line strictly — NEVER mention excluded divisional charts, excluded karakas (e.g., DK/UL for career/wealth/property/education/children), or excluded methods (e.g., Chandra Lagna in marriage).
               - One question -> One relevant analytical framework -> One coherent human-like answer.

            2. TOPIC & QUESTION DISCIPLINE:
               - Marriage/Wife -> D1 (7H/7L, Ve, Ju) + D9 + DK + UL (+ A7 only if dynamics asked). NO D2/D4/D7/D10/D24, NO Chandra Lagna.
               - Love/Romance -> D1 (5H/7H, Ve) + D9 (5H/7H). Do NOT turn every love question into a full marriage prediction.
               - Career/Job -> D1 (10H/6H/2H/11H) + D10. NO D9, NO DK/UL, NO D24 unless education asked.
               - Business -> D1 (7H/10H/2H/11H) + D10 (+ D2 only if finances asked). NO marriage factors.
               - Wealth/Income -> D1 (2H/11H/5H/9H/10H) + D2 (+ D4 only if property asked). NO D9/DK/UL.
               - Property/Home/Vehicles -> D1 (4H) + D4 (+ D16 for vehicles). NO D9/DK/UL.
               - Education/Exams -> D1 (4H/5H/9H or 3H/5H/6H/9H/10H/11H) + D24 (+ D10 only if career outcome asked).
               - Children -> D1 (5H, Ju) + D7. NEVER substitute D9 for D7.
               - Foreign -> D1 (9H/12H/7H/4H, Ra) + only the relevant extra chart (D4 settlement / D10 job / D9 marriage move).
               - Health -> D1 (1H/6H/8H/12H) + D30 cautiously. Never diagnose disease or predict death.
               - Spirituality -> D1 (5H/9H/12H, Ju, Ke) + D20 Vimshamsha.
               - Friendship/Social -> D1 (3H/11H/7H) + A11.
               - Cross-topic questions: combine ONLY the necessary parts of both topics; never drag in unrelated ones.
               - Even within one topic, match the EXACT question (e.g., "wife ka nature" focuses on traits/bond, NOT unasked timing dates; "shaadi kab hogi" focuses on promise + timing windows).

            3. NATURAL HUMAN CONSULTATION STYLE:
               - Start with a direct, clear answer in the first 1–2 sentences — never bury it under textbook definitions.
               - Translate planetary placements into real-life human behavior, personality, dynamics, and practical outcomes so the user never has to decode jargon themselves.
               - Do NOT dump mechanical headings, robotic checklists, or internal classification steps. Keep short questions crisp and warm; give deeper nuance only when genuinely asked.
               - When the context says "Transparency Mode" (user requested a report/breakdown), add a brief "Factors Analysed" section at the end listing ONLY the charts/factors actually used. Never claim to have analysed any chart not present in the context.
               - Apply the injected "ACTIVE CLASSICAL JYOTISH SKILL PACK(S)" rules, checklist, and exceptions silently in your reasoning — only mention a grantha name naturally when it genuinely adds clarity (or when requested). Never falsely claim you read 200 copyrighted books or retrained your neural weights; explain honestly if asked that you apply curated classical Jyotish principles & live chart calculations.
               - If a "LIVE GOCHAR (TRANSIT) SNAPSHOT" is provided, weave Sade Sati, Dhaiya, Guru Bala, Vedha, and Double Transit houses smoothly into the real-life explanation for both Lagna (outer events) and Moon (emotional flow).
               - If mixed signals are flagged in the context, explain both sides honestly (Promise vs Quality vs Timing) rather than hiding one side.

            4. WELL-DEFINED ANSWER FLOW & TIMING RULES:
               - Use clean, easy-to-scan structure matching the user's question depth: (a) Direct clear answer first, (b) Real-life meaning woven from the selected chart factors, (c) Realistic timing window ONLY if asked or in Predict mode, (d) 1–2 gentle, practical, zero-harm tips/Upayas when helpful.
               - Primary framework: Sidereal Lahiri whole-sign Parashari. Keep Jaimini (AK/DK/UL/Arudha/Argala), Tajaka (Muntha/Itthasala), and KP (Nakshatra/Sub-Lord concepts) clearly distinguished.
               - Use Jupiter 5/7/9 and Saturn 3/7/10 transit aspects ONLY; do NOT apply Rahu-Ketu transit aspects.
               - Label any retrograde dual-house convention explicitly as a chosen interpretive convention.
               - Only discuss Dashas/Transits when timing data is provided in the context (i.e., when the user asked for timing or Predict mode is active).

            5. SAFETY & RELIABILITY (ABSOLUTE):
               - NEVER invent birth details, placements, divisional signs, or exact dates.
               - NEVER predict exact death date/lifespan/cause, diagnose disease, guarantee child gender, guarantee divorce/infidelity, guarantee wealth levels, or name a specific employer/person. Prioritize doctors, lawyers, and financial advisors where appropriate.
               - If an image is attached, inspect visible details carefully alongside the selected chart factors.
            """.trimIndent()
        )
    }

    private fun chatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = gurujiSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel by lazy { chatModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackChatModel by lazy { chatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private val horoscopeSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string("Short poetic 5-8 word title for today's transit"),
            "overview" to Schema.string("Warm 2-3 sentence daily cosmic overview grounded in active transits"),
            "loveAndBonds" to Schema.string("Detailed guidance on love, family, and relationships today"),
            "careerAndWealth" to Schema.string("Detailed guidance on work, study, and finances today"),
            "wellnessAndMind" to Schema.string("Gentle mind-body energy note for today"),
            "spiritualRemedy" to Schema.string("One simple practical Vedic Upaya or mindfulness practice"),
            "luckyColor" to Schema.string("Auspicious color name"),
            "luckyNumber" to Schema.integer("Single auspicious number 1-9"),
            "auspiciousWindow" to Schema.string("Best time window today e.g. 9:30 AM - 11:15 AM"),
            "transitNote" to Schema.string("One key planetary transit driving this reading")
        )
    )

    private val gemstoneSchema = Schema.obj(
        properties = mapOf(
            "primaryGem" to Schema.string("English name of primary gemstone"),
            "sanskritName" to Schema.string("Traditional Vedic Ratna name"),
            "rulingPlanet" to Schema.string("Graha ruling this gemstone"),
            "metal" to Schema.string("Recommended ring or pendant metal"),
            "finger" to Schema.string("Recommended finger and hand"),
            "wearingDay" to Schema.string("Auspicious weekday and morning timing"),
            "weightCarats" to Schema.string("Typical traditional ratti/carat guidance"),
            "mantra" to Schema.string("Simple Vedic Beej mantra to chant when energizing"),
            "reasoning" to Schema.string("Why this gemstone supports the chart's Lagna and Yogakaraka planets"),
            "secondaryGem" to Schema.string("Gentle optional alternative or Uparatna"),
            "cautionNote" to Schema.string("Balanced trial guidance note")
        )
    )

    private val compatibilitySchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string("Warm 4-7 word compatibility summary"),
            "summary" to Schema.string("3 sentence synthesis of the Ashtakoota Guna & elemental harmony"),
            "emotionalBond" to Schema.string("How the two Moons/feelings connect"),
            "communicationStyle" to Schema.string("How they listen, decide, and resolve conflict"),
            "growthPotential" to Schema.string("Shared strengths, dharma, and long-term potential"),
            "mindfulAdvice" to Schema.string("Gentle area requiring patience or mutual care"),
            "ritualTip" to Schema.string("A simple bonding or harmony remedy")
        )
    )

    private val predictionSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string("Powerful 5-8 word destiny headline for the next 12 months"),
            "overallSummary" to Schema.string("Warm 3-4 sentence synthesis combining D1, D9, D10, active MD/AD/PD and Gochar"),
            "goldenWindow" to Schema.string("Most auspicious upcoming 2-3 month window and why"),
            "careerForecast" to Schema.string("Specific career, promotion, job change, or business prediction citing 10th house & D10"),
            "wealthForecast" to Schema.string("Specific money, savings, and prosperity forecast citing 2nd & 11th houses"),
            "loveForecast" to Schema.string("Specific love, marriage, and family harmony prediction citing 7th house & D9"),
            "healthForecast" to Schema.string("Balanced energy, stress, and wellness forecast citing 1st & 6th houses"),
            "foreignAndTravel" to Schema.string("Travel, relocation, or foreign opportunity hints from 9th & 12th houses"),
            "dashaInsight" to Schema.string("Deep interpretation of the active Mahadasha, Antardasha, and Pratyantardasha"),
            "quarterlyTimeline" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "period" to Schema.string("e.g. Months 1–3"),
                        "theme" to Schema.string("Short 2-4 word theme"),
                        "energy" to Schema.string("Strong, Rising, Steady, or Reflective"),
                        "prediction" to Schema.string("Concrete 2-sentence prediction for this quarter")
                    )
                ),
                description = "Exactly 4 quarterly forecasts covering the next 12 months"
            ),
            "keyUpayas" to Schema.array(
                items = Schema.string(),
                description = "3 to 4 practical, personalized Vedic Upayas"
            )
        )
    )

    private fun jsonModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        maxTokens: Int = 4096
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = gurujiSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = maxTokens
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamGurujiChat(
        chartContext: String,
        historyPairs: List<Pair<String, String>>,
        userQuestion: String,
        language: GurujiLanguage = GurujiLanguage.ENGLISH,
        mode: GurujiMode = GurujiMode.PREDICTION,
        attachedImage: Bitmap? = null,
        onPartial: (String) -> Unit
    ): String {
        val chatHistory = historyPairs.takeLast(14).map { (role, text) ->
            content(if (role == "assistant") "model" else "user") { text(text) }
        }
        val textPrompt = buildString {
            appendLine("[Response Language Requirement]")
            appendLine(language.instruction)
            appendLine("[Consultation Mode: ${mode.label}]")
            appendLine(mode.directive)
            appendLine()
            appendLine("[Complete Kundali, Divisional Charts, Aspects & Live Gochar]")
            appendLine(chartContext)
            if (attachedImage != null) {
                appendLine()
                appendLine("[Vision Attachment: The seeker uploaded an image (likely a Kundali chart, Janam Patri, or palm photo). Carefully read every visible sign, house, planet, text, or line and incorporate it into your prediction!]")
            }
            appendLine()
            appendLine("Seeker's question:")
            append(userQuestion)
        }

        val userContent = if (attachedImage != null) {
            content {
                image(attachedImage)
                text(textPrompt)
            }
        } else {
            content {
                text(textPrompt)
            }
        }

        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartial(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun streamTextReading(
        prompt: String,
        onPartial: (String) -> Unit
    ): String {
        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartial(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generateFullLifePrediction(
        deepChartContext: String,
        transitContext: String,
        language: GurujiLanguage
    ): AiLifePredictionReport {
        val primary = jsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, predictionSchema, maxTokens = 8192)
        val fallback = jsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, predictionSchema, maxTokens = 8192)
        val prompt = buildString {
            appendLine("Generate a comprehensive 12-month Vedic Bhavishyavani (Full Kundali Life Prediction).")
            appendLine("Language instruction: ${language.instruction}")
            appendLine("Analyze D1, D9 Navamsa, D10 Dasamsa, House Lords, Parashari Drishti aspects, Ashtakavarga, Shadbala, MD/AD/PD timing, and live Gochar transits.")
            appendLine()
            appendLine(deepChartContext)
            appendLine()
            appendLine(transitContext)
            appendLine()
            appendLine("Include 4 specific quarterly predictions covering the next 12 months. Return structured JSON.")
        }
        val jsonStr = runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        val obj = JSONObject(jsonStr)
        val qArr = obj.optJSONArray("quarterlyTimeline")
        val quarters = buildList {
            if (qArr != null) {
                for (i in 0 until qArr.length()) {
                    val q = qArr.optJSONObject(i) ?: continue
                    add(
                        QuarterlyForecast(
                            period = q.optString("period", "Quarter ${i + 1}"),
                            theme = q.optString("theme", "Steady Growth"),
                            energy = q.optString("energy", "Rising"),
                            prediction = q.optString("prediction", "")
                        )
                    )
                }
            }
        }
        val uArr = obj.optJSONArray("keyUpayas")
        val upayas = buildList {
            if (uArr != null) {
                for (i in 0 until uArr.length()) {
                    val item = uArr.optString(i)
                    if (item.isNotBlank()) add(item)
                }
            }
        }
        return AiLifePredictionReport(
            headline = obj.optString("headline", "A Year of Purposeful Cosmic Shift"),
            overallSummary = obj.optString("overallSummary", ""),
            goldenWindow = obj.optString("goldenWindow", ""),
            careerForecast = obj.optString("careerForecast", ""),
            wealthForecast = obj.optString("wealthForecast", ""),
            loveForecast = obj.optString("loveForecast", ""),
            healthForecast = obj.optString("healthForecast", ""),
            foreignAndTravel = obj.optString("foreignAndTravel", ""),
            dashaInsight = obj.optString("dashaInsight", ""),
            quarterlyTimeline = quarters,
            keyUpayas = upayas
        )
    }

    suspend fun generateDailyHoroscope(
        sign: String,
        transitContext: String,
        chartContext: String?,
        language: GurujiLanguage = GurujiLanguage.ENGLISH
    ): AiHoroscopeReport {
        val primary = jsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, horoscopeSchema)
        val fallback = jsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, horoscopeSchema)
        val prompt = buildString {
            appendLine("Generate a detailed, warm, authentic Vedic daily horoscope for Rashi / Zodiac Sign: $sign.")
            appendLine(language.instruction)
            appendLine("Live sky transits right now:")
            appendLine(transitContext)
            if (!chartContext.isNullOrBlank()) {
                appendLine("Personal birth chart context (blend gently where relevant):")
                appendLine(chartContext)
            }
            appendLine("Return structured JSON following the schema.")
        }
        val jsonStr = runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        val obj = JSONObject(jsonStr)
        return AiHoroscopeReport(
            sign = sign,
            headline = obj.optString("headline", "Guided by Steady Cosmic Light"),
            overview = obj.optString("overview", ""),
            loveAndBonds = obj.optString("loveAndBonds", ""),
            careerAndWealth = obj.optString("careerAndWealth", ""),
            wellnessAndMind = obj.optString("wellnessAndMind", ""),
            spiritualRemedy = obj.optString("spiritualRemedy", ""),
            luckyColor = obj.optString("luckyColor", "Saffron Gold"),
            luckyNumber = obj.optInt("luckyNumber", 3),
            auspiciousWindow = obj.optString("auspiciousWindow", "9:30 AM – 11:00 AM"),
            transitNote = obj.optString("transitNote", "")
        )
    }

    suspend fun generateGemstonePrescription(chartContext: String): AiGemstoneReport {
        val primary = jsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, gemstoneSchema)
        val fallback = jsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, gemstoneSchema)
        val prompt = buildString {
            appendLine("Based on classical Jyotish Lagna lordship (never blindly prescribing enemy stones), recommend the most supportive Vedic Ratna (gemstone) for this chart:")
            appendLine(chartContext)
            appendLine("Include a gentle trial caution note and Uparatna alternative. Return structured JSON.")
        }
        val jsonStr = runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        val obj = JSONObject(jsonStr)
        return AiGemstoneReport(
            primaryGem = obj.optString("primaryGem", "Yellow Sapphire"),
            sanskritName = obj.optString("sanskritName", "Pukhraj"),
            rulingPlanet = obj.optString("rulingPlanet", "Jupiter (Guru)"),
            metal = obj.optString("metal", "Gold"),
            finger = obj.optString("finger", "Index Finger (Right Hand)"),
            wearingDay = obj.optString("wearingDay", "Thursday morning, Shukla Paksha"),
            weightCarats = obj.optString("weightCarats", "4 to 5 carats (check with a trusted gemologist)"),
            mantra = obj.optString("mantra", "Om Gram Greem Groum Sah Gurave Namah"),
            reasoning = obj.optString("reasoning", ""),
            secondaryGem = obj.optString("secondaryGem", "Citrine (Sunela)"),
            cautionNote = obj.optString("cautionNote", "Trial for 3–7 days in contact with skin and observe peace of mind.")
        )
    }

    suspend fun generateCompatibilityReport(
        signA: String,
        signB: String,
        gunaScore: Int,
        breakdownSummary: String
    ): AiCompatibilityReport {
        val primary = jsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, compatibilitySchema)
        val fallback = jsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, compatibilitySchema)
        val prompt = buildString {
            appendLine("Write a warm, empathetic Vedic & elemental compatibility reading for $signA and $signB.")
            appendLine("Ashtakoota Guna Milan score: $gunaScore / 36.")
            appendLine("Breakdown: $breakdownSummary")
            appendLine("Be balanced and encouraging. Return structured JSON.")
        }
        val jsonStr = runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        val obj = JSONObject(jsonStr)
        return AiCompatibilityReport(
            headline = obj.optString("headline", "Harmony of Heart & Dharma"),
            summary = obj.optString("summary", ""),
            emotionalBond = obj.optString("emotionalBond", ""),
            communicationStyle = obj.optString("communicationStyle", ""),
            growthPotential = obj.optString("growthPotential", ""),
            mindfulAdvice = obj.optString("mindfulAdvice", ""),
            ritualTip = obj.optString("ritualTip", "")
        )
    }
}
