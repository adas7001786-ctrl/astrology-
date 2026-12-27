package com.example.astro

import androidx.compose.ui.graphics.Color

data class RashiInfo(
    val index: Int,
    val english: String,
    val sanskrit: String,
    val glyph: String,
    val element: String,
    val modality: String,
    val lord: String,
    val dateRange: String,
    val trait: String
)

data class NakshatraInfo(
    val index: Int,
    val name: String,
    val lord: String,
    val deity: String,
    val gana: String,
    val yoni: String,
    val nadi: String,
    val symbol: String
)

data class GrahaMeta(
    val code: String,
    val english: String,
    val sanskrit: String,
    val glyph: String,
    val color: Color,
    val gemstone: String,
    val sanskritGem: String,
    val uparatna: String,
    val metal: String,
    val finger: String,
    val day: String,
    val mantra: String,
    val exaltSign: Int,
    val debilSign: Int,
    val ownSigns: List<Int>,
    val friendship: Map<String, Int>, // 1 friendly, 0 neutral, -1 enemy
    val charity: String,
    val deity: String
)

data class TarotCardInfo(
    val id: Int,
    val roman: String,
    val name: String,
    val planetOrSign: String,
    val vedicTheme: String,
    val uprightMeaning: String,
    val reversedMeaning: String,
    val affirmation: String
)

data class BirthCity(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneHours: Double
)

object AstroConstants {

    val RASHIS = listOf(
        RashiInfo(0, "Aries", "Mesha", "♈", "Fire", "Movable", "Mars", "Mar 21 – Apr 19", "Courageous, pioneering, direct"),
        RashiInfo(1, "Taurus", "Vrishabha", "♉", "Earth", "Fixed", "Venus", "Apr 20 – May 20", "Steadfast, sensual, resourceful"),
        RashiInfo(2, "Gemini", "Mithuna", "♊", "Air", "Dual", "Mercury", "May 21 – Jun 20", "Curious, articulate, adaptable"),
        RashiInfo(3, "Cancer", "Karka", "♋", "Water", "Movable", "Moon", "Jun 21 – Jul 22", "Nurturing, intuitive, protective"),
        RashiInfo(4, "Leo", "Simha", "♌", "Fire", "Fixed", "Sun", "Jul 23 – Aug 22", "Radiant, dignified, generous"),
        RashiInfo(5, "Virgo", "Kanya", "♍", "Earth", "Dual", "Mercury", "Aug 23 – Sep 22", "Analytical, discerning, devoted"),
        RashiInfo(6, "Libra", "Tula", "♎", "Air", "Movable", "Venus", "Sep 23 – Oct 22", "Harmonious, graceful, diplomatic"),
        RashiInfo(7, "Scorpio", "Vrishchika", "♏", "Water", "Fixed", "Mars", "Oct 23 – Nov 21", "Deep, transformative, resilient"),
        RashiInfo(8, "Sagittarius", "Dhanu", "♐", "Fire", "Dual", "Jupiter", "Nov 22 – Dec 21", "Philosophical, hopeful, expansive"),
        RashiInfo(9, "Capricorn", "Makara", "♑", "Earth", "Movable", "Saturn", "Dec 22 – Jan 19", "Disciplined, enduring, ambitious"),
        RashiInfo(10, "Aquarius", "Kumbha", "♒", "Air", "Fixed", "Saturn", "Jan 20 – Feb 18", "Visionary, humanitarian, original"),
        RashiInfo(11, "Pisces", "Meena", "♓", "Water", "Dual", "Jupiter", "Feb 19 – Mar 20", "Compassionate, mystical, poetic")
    )

    val NAKSHATRAS = listOf(
        NakshatraInfo(0, "Ashwini", "Ketu", "Ashwini Kumaras", "Deva", "Horse", "Adi", "Horse's Head"),
        NakshatraInfo(1, "Bharani", "Venus", "Yama", "Manushya", "Elephant", "Madhya", "Yoni / Vessel"),
        NakshatraInfo(2, "Krittika", "Sun", "Agni", "Rakshasa", "Sheep", "Antya", "Flame / Razor"),
        NakshatraInfo(3, "Rohini", "Moon", "Brahma", "Manushya", "Serpent", "Antya", "Chariot / Lotus"),
        NakshatraInfo(4, "Mrigashira", "Mars", "Soma", "Deva", "Serpent", "Madhya", "Deer's Head"),
        NakshatraInfo(5, "Ardra", "Rahu", "Rudra", "Manushya", "Dog", "Adi", "Teardrop / Diamond"),
        NakshatraInfo(6, "Punarvasu", "Jupiter", "Aditi", "Deva", "Cat", "Adi", "Bow & Quiver"),
        NakshatraInfo(7, "Pushya", "Saturn", "Brihaspati", "Deva", "Sheep", "Madhya", "Lotus / Udder"),
        NakshatraInfo(8, "Ashlesha", "Mercury", "Nagas", "Rakshasa", "Cat", "Antya", "Coiled Serpent"),
        NakshatraInfo(9, "Magha", "Ketu", "Pitrs", "Rakshasa", "Rat", "Antya", "Royal Throne"),
        NakshatraInfo(10, "Purva Phalguni", "Venus", "Bhaga", "Manushya", "Rat", "Madhya", "Front Bed Legs"),
        NakshatraInfo(11, "Uttara Phalguni", "Sun", "Aryaman", "Manushya", "Cow", "Adi", "Back Bed Legs"),
        NakshatraInfo(12, "Hasta", "Moon", "Savitr", "Deva", "Buffalo", "Adi", "Open Hand"),
        NakshatraInfo(13, "Chitra", "Mars", "Tvashtar", "Rakshasa", "Tiger", "Madhya", "Bright Jewel"),
        NakshatraInfo(14, "Swati", "Rahu", "Vayu", "Deva", "Buffalo", "Antya", "Young Shoot"),
        NakshatraInfo(15, "Vishakha", "Jupiter", "Indragni", "Rakshasa", "Tiger", "Antya", "Triumphal Arch"),
        NakshatraInfo(16, "Anuradha", "Saturn", "Mitra", "Deva", "Deer", "Madhya", "Lotus / Staff"),
        NakshatraInfo(17, "Jyeshtha", "Mercury", "Indra", "Rakshasa", "Deer", "Adi", "Earring / Umbrella"),
        NakshatraInfo(18, "Mula", "Ketu", "Nirriti", "Rakshasa", "Dog", "Adi", "Tied Roots"),
        NakshatraInfo(19, "Purva Ashadha", "Venus", "Apas", "Manushya", "Monkey", "Madhya", "Fan / Tusk"),
        NakshatraInfo(20, "Uttara Ashadha", "Sun", "Vishvadevas", "Manushya", "Mongoose", "Antya", "Elephant Tusk"),
        NakshatraInfo(21, "Shravana", "Moon", "Vishnu", "Deva", "Monkey", "Antya", "Ear / Three Steps"),
        NakshatraInfo(22, "Dhanishta", "Mars", "Vasus", "Rakshasa", "Lion", "Madhya", "Mridanga Drum"),
        NakshatraInfo(23, "Shatabhisha", "Rahu", "Varuna", "Rakshasa", "Horse", "Adi", "Empty Circle"),
        NakshatraInfo(24, "Purva Bhadrapada", "Jupiter", "Aja Ekapada", "Manushya", "Lion", "Adi", "Front Funeral Cot"),
        NakshatraInfo(25, "Uttara Bhadrapada", "Saturn", "Ahir Budhnya", "Manushya", "Cow", "Madhya", "Twin Stars"),
        NakshatraInfo(26, "Revati", "Mercury", "Pushan", "Deva", "Elephant", "Antya", "Fish / Drum")
    )

    val VIMSHOTTARI_ORDER = listOf(
        "Ketu" to 7.0,
        "Venus" to 20.0,
        "Sun" to 6.0,
        "Moon" to 10.0,
        "Mars" to 7.0,
        "Rahu" to 18.0,
        "Jupiter" to 16.0,
        "Saturn" to 19.0,
        "Mercury" to 17.0
    )

    val GRAHAS = mapOf(
        "Sun" to GrahaMeta(
            code = "Su", english = "Sun", sanskrit = "Surya", glyph = "☉",
            color = Color(0xFFFFB74D), gemstone = "Ruby", sanskritGem = "Manikya",
            uparatna = "Red Garnet / Spinel", metal = "Gold or Copper",
            finger = "Ring finger (Right hand)", day = "Sunday",
            mantra = "Om Hram Hreem Hroum Sah Suryaya Namah",
            exaltSign = 0, debilSign = 6, ownSigns = listOf(4),
            friendship = mapOf("Moon" to 1, "Mars" to 1, "Jupiter" to 1, "Mercury" to 0, "Venus" to -1, "Saturn" to -1),
            charity = "Wheat, jaggery, copper vessels", deity = "Lord Surya / Lord Rama"
        ),
        "Moon" to GrahaMeta(
            code = "Mo", english = "Moon", sanskrit = "Chandra", glyph = "☽",
            color = Color(0xFFD6E6FF), gemstone = "Natural Pearl", sanskritGem = "Moti",
            uparatna = "Moonstone", metal = "Silver",
            finger = "Little finger (Right hand)", day = "Monday",
            mantra = "Om Shram Shreem Shroum Sah Chandraya Namah",
            exaltSign = 1, debilSign = 7, ownSigns = listOf(3),
            friendship = mapOf("Sun" to 1, "Mercury" to 1, "Mars" to 0, "Jupiter" to 0, "Venus" to 0, "Saturn" to 0),
            charity = "White rice, milk, silver, white cloth", deity = "Lord Shiva / Goddess Parvati"
        ),
        "Mars" to GrahaMeta(
            code = "Ma", english = "Mars", sanskrit = "Mangala", glyph = "♂",
            color = Color(0xFFFF6B57), gemstone = "Red Coral", sanskritGem = "Moonga",
            uparatna = "Carnelian", metal = "Copper or Gold",
            finger = "Ring finger (Right hand)", day = "Tuesday",
            mantra = "Om Kram Kreem Kroum Sah Bhaumaya Namah",
            exaltSign = 9, debilSign = 3, ownSigns = listOf(0, 7),
            friendship = mapOf("Sun" to 1, "Moon" to 1, "Jupiter" to 1, "Venus" to 0, "Saturn" to 0, "Mercury" to -1),
            charity = "Red lentils (masoor dal), jaggery", deity = "Lord Hanuman / Kartikeya"
        ),
        "Mercury" to GrahaMeta(
            code = "Me", english = "Mercury", sanskrit = "Budha", glyph = "☿",
            color = Color(0xFF4CD99A), gemstone = "Emerald", sanskritGem = "Panna",
            uparatna = "Peridot / Green Onyx", metal = "Gold or Silver",
            finger = "Little finger (Right hand)", day = "Wednesday",
            mantra = "Om Bram Breem Broum Sah Budhaya Namah",
            exaltSign = 5, debilSign = 11, ownSigns = listOf(2, 5),
            friendship = mapOf("Sun" to 1, "Venus" to 1, "Mars" to 0, "Jupiter" to 0, "Saturn" to 0, "Moon" to -1),
            charity = "Green moong dal, books for students", deity = "Lord Vishnu / Ganesha"
        ),
        "Jupiter" to GrahaMeta(
            code = "Ju", english = "Jupiter", sanskrit = "Brihaspati", glyph = "♃",
            color = Color(0xFFF2C14E), gemstone = "Yellow Sapphire", sanskritGem = "Pukhraj",
            uparatna = "Citrine (Sunela)", metal = "Gold",
            finger = "Index finger (Right hand)", day = "Thursday",
            mantra = "Om Gram Greem Groum Sah Gurave Namah",
            exaltSign = 3, debilSign = 9, ownSigns = listOf(8, 11),
            friendship = mapOf("Sun" to 1, "Moon" to 1, "Mars" to 1, "Saturn" to 0, "Mercury" to -1, "Venus" to -1),
            charity = "Turmeric, yellow gram dal, bananas", deity = "Dakshinamurthy / Lord Vishnu"
        ),
        "Venus" to GrahaMeta(
            code = "Ve", english = "Venus", sanskrit = "Shukra", glyph = "♀",
            color = Color(0xFFF48FB1), gemstone = "Diamond / White Sapphire", sanskritGem = "Heera",
            uparatna = "Opal / White Zircon", metal = "Silver or Platinum",
            finger = "Middle or Ring finger", day = "Friday",
            mantra = "Om Dram Dreem Droum Sah Shukraya Namah",
            exaltSign = 11, debilSign = 5, ownSigns = listOf(1, 6),
            friendship = mapOf("Mercury" to 1, "Saturn" to 1, "Mars" to 0, "Jupiter" to 0, "Sun" to -1, "Moon" to -1),
            charity = "White sweets, curd, sandalwood", deity = "Goddess Lakshmi"
        ),
        "Saturn" to GrahaMeta(
            code = "Sa", english = "Saturn", sanskrit = "Shani", glyph = "♄",
            color = Color(0xFF7CA7FF), gemstone = "Blue Sapphire", sanskritGem = "Neelam",
            uparatna = "Amethyst / Iolite", metal = "Silver or Iron",
            finger = "Middle finger (Right hand)", day = "Saturday",
            mantra = "Om Pram Preem Proum Sah Shanaye Namah",
            exaltSign = 6, debilSign = 0, ownSigns = listOf(9, 10),
            friendship = mapOf("Mercury" to 1, "Venus" to 1, "Jupiter" to 0, "Sun" to -1, "Moon" to -1, "Mars" to -1),
            charity = "Black sesame, mustard oil, warm blankets", deity = "Shani Dev / Lord Hanuman"
        ),
        "Rahu" to GrahaMeta(
            code = "Ra", english = "Rahu", sanskrit = "Rahu", glyph = "☊",
            color = Color(0xFF9F84FF), gemstone = "Hessonite Garnet", sanskritGem = "Gomed",
            uparatna = "Orange Zircon", metal = "Silver (Panchdhatu)",
            finger = "Middle finger (Right hand)", day = "Saturday evening",
            mantra = "Om Bhram Bhreem Bhroum Sah Rahave Namah",
            exaltSign = 1, debilSign = 7, ownSigns = listOf(10),
            friendship = mapOf("Mercury" to 1, "Venus" to 1, "Saturn" to 1, "Jupiter" to 0, "Sun" to -1, "Moon" to -1, "Mars" to -1),
            charity = "Urad dal, coconut, feeding street dogs", deity = "Goddess Durga"
        ),
        "Ketu" to GrahaMeta(
            code = "Ke", english = "Ketu", sanskrit = "Ketu", glyph = "☋",
            color = Color(0xFF43C6AC), gemstone = "Cat's Eye", sanskritGem = "Lehsuniya",
            uparatna = "Tiger's Eye", metal = "Silver",
            finger = "Little or Ring finger", day = "Tuesday or Thursday",
            mantra = "Om Sram Sreem Sroum Sah Ketave Namah",
            exaltSign = 7, debilSign = 1, ownSigns = listOf(7),
            friendship = mapOf("Mars" to 1, "Jupiter" to 1, "Venus" to 0, "Mercury" to 0, "Saturn" to 0, "Sun" to -1, "Moon" to -1),
            charity = "Sesame seeds, multicolored blankets", deity = "Lord Ganesha"
        )
    )

    val TITHI_NAMES = listOf(
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
        "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
        "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi", "Purnima",
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
        "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
        "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi", "Amavasya"
    )

    val NITYA_YOGAS = listOf(
        "Vishkambha", "Priti", "Ayushman", "Saubhagya", "Shobhana",
        "Atiganda", "Sukarma", "Dhriti", "Shula", "Ganda",
        "Vriddhi", "Dhruva", "Vyaghata", "Harshana", "Vajra",
        "Siddhi", "Vyatipata", "Variyan", "Parigha", "Shiva",
        "Siddha", "Sadhya", "Shubha", "Shukla", "Brahma", "Indra", "Vaidhriti"
    )

    val KARANA_NAMES = listOf(
        "Bava", "Balava", "Kaulava", "Taitila", "Garaja", "Vanija", "Vishti (Bhadra)"
    )

    val MAJOR_ARCANA = listOf(
        TarotCardInfo(0, "0", "The Fool", "Uranus / Ketu", "New Karmic Leap", "Trust a bold fresh beginning with light heart and beginner's wisdom.", "Pause before leaping; gather grounding facts first.", "I step lightly toward what is meant for me."),
        TarotCardInfo(1, "I", "The Magician", "Mercury (Budha)", "Sankalpa & Skill", "Your tools, speech, and timing align. Channel focus into one clear goal.", "Watch scattered energy or unspoken hesitation.", "My thoughts and actions move in harmony."),
        TarotCardInfo(2, "II", "The High Priestess", "Moon (Chandra)", "Antar-Gyana (Intuition)", "Silence reveals what noise hides. Listen to dreams and quiet gut feelings.", "Give hidden anxieties room to breathe before judging.", "Stillness is my clearest oracle."),
        TarotCardInfo(3, "III", "The Empress", "Venus (Shukra)", "Shakti & Abundance", "Creativity, warmth, and nurturing relationships flourish around you.", "Tend to your own rest before pouring into others.", "I receive nourishment with gratitude."),
        TarotCardInfo(4, "IV", "The Emperor", "Mars / Aries", "Dharma & Structure", "Build dependable routines and lead calmly with steady boundaries.", "Soften rigid control; strength works best with mercy.", "Order frees my highest potential."),
        TarotCardInfo(5, "V", "The Hierophant", "Jupiter / Taurus", "Guru & Tradition", "Seek counsel from trusted mentors, sacred study, or proven wisdom.", "Keep the spirit of wisdom while questioning stale habits.", "Timeless truth guides my path."),
        TarotCardInfo(6, "VI", "The Lovers", "Mercury / Gemini", "Sacred Union & Choice", "Deep mutual harmony or a meaningful heart-aligned choice arrives.", "Restore inner alignment before seeking agreement outside.", "I choose with love and clarity."),
        TarotCardInfo(7, "VII", "The Chariot", "Moon / Cancer", "Focused Victory", "Steady willpower guides competing emotions toward real progress.", "Rebalance your pace; rushing drains momentum.", "With steady reins, I move forward."),
        TarotCardInfo(8, "VIII", "Strength", "Sun / Leo", "Sattvic Courage", "Gentle compassion conquers what force cannot. Lead with calm dignity.", "Offer yourself forgiveness when energy feels low.", "Quiet grace is my truest power."),
        TarotCardInfo(9, "IX", "The Hermit", "Mercury / Virgo", "Tapasya & Reflection", "Step back briefly to light your own lamp. Inner clarity precedes action.", "Re-enter community once solitude has restored you.", "Wisdom glows within my silence."),
        TarotCardInfo(10, "X", "Wheel of Fortune", "Jupiter (Guru)", "Chakra of Destiny", "A supportive cycle turns in your favor. Stay nimble and gracious.", "Honor passing delays as protective recalibrations.", "I dance calmly with changing tides."),
        TarotCardInfo(11, "XI", "Justice", "Venus / Libra", "Karma & Balance", "Fairness, honest speech, and transparent choices yield lasting peace.", "Notice subtle biases and reset equilibrium kindly.", "Truth brings serene balance."),
        TarotCardInfo(12, "XII", "The Hanged Man", "Neptune / Pisces", "Surrender & New View", "Pause forcing outcomes; viewing the issue upside down reveals a gift.", "Release unnecessary delay once the lesson is clear.", "In surrender, insight blooms."),
        TarotCardInfo(13, "XIII", "Death", "Mars / Scorpio", "Transformation (Pralaya)", "Release an outgrown chapter so radiant renewal can enter your life.", "Let go gently rather than clinging to past shells.", "Every ending clears fertile ground."),
        TarotCardInfo(14, "XIV", "Temperance", "Jupiter / Sagittarius", "Madhyama (Moderation)", "Blend patience, health, and purpose like alchemy. Healing unfolds steadily.", "Pull back from extremes and return to rhythm.", "Harmony multiplies my strength."),
        TarotCardInfo(15, "XV", "The Devil", "Saturn / Capricorn", "Maya & Attachment", "Name one tempting loop or limiting belief—awareness already breaks it.", "Celebrate steady release from old patterns.", "I am freer than my habits."),
        TarotCardInfo(16, "XVI", "The Tower", "Mars (Mangala)", "Lightning Awakening", "Sudden honesty shakes weak foundations so truer shelter can be built.", "Welcome gentle course corrections early.", "What endures is built on truth."),
        TarotCardInfo(17, "XVII", "The Star", "Saturn / Aquarius", "Grace & Renewal", "Calm optimism returns after storm clouds. Hope and inspiration shine.", "Reconnect with simple daily joys to restore faith.", "Quiet stars guide me home."),
        TarotCardInfo(18, "XVIII", "The Moon", "Jupiter / Pisces", "Mystic Tide & Subconscious", "Navigate misty emotions slowly. Not every shadow deserves fear.", "Clarity is rising; allow illusions to dissolve.", "I walk gently through mystery."),
        TarotCardInfo(19, "XIX", "The Sun", "Sun (Surya)", "Tejas & Joy", "Warm vitality, recognition, laughter, and clear progress bless your day.", "Keep confidence radiant yet humble and thankful.", "Light shines freely through me."),
        TarotCardInfo(20, "XX", "Judgement", "Fire / Ketu", "Awakening Call", "Forgive old versions of yourself and answer a higher calling with vigor.", "Silence harsh self-critique; renewal belongs to you.", "I rise renewed into my dharma."),
        TarotCardInfo(21, "XXI", "The World", "Saturn (Shani)", "Purnata (Completion)", "A major cycle completes gracefully, opening wider horizons ahead.", "Tie up one last loose thread to feel truly free.", "I am whole, grateful, and ready.")
    )

    val POPULAR_CITIES = listOf(
        BirthCity("New Delhi, India", 28.6139, 77.2090, 5.5),
        BirthCity("Mumbai, India", 19.0760, 72.8777, 5.5),
        BirthCity("Bengaluru, India", 12.9716, 77.5946, 5.5),
        BirthCity("Kolkata, India", 22.5726, 88.3639, 5.5),
        BirthCity("Chennai, India", 13.0827, 80.2707, 5.5),
        BirthCity("Hyderabad, India", 17.3850, 78.4867, 5.5),
        BirthCity("Jaipur, India", 26.9124, 75.7873, 5.5),
        BirthCity("Varanasi, India", 25.3176, 82.9739, 5.5),
        BirthCity("Pune, India", 18.5204, 73.8567, 5.5),
        BirthCity("Ahmedabad, India", 23.0225, 72.5714, 5.5),
        BirthCity("Lucknow, India", 26.8467, 80.9462, 5.5),
        BirthCity("Ujjain, India", 23.1765, 75.7885, 5.5),
        BirthCity("Rishikesh, India", 30.0869, 78.2676, 5.5),
        BirthCity("Guwahati, India", 26.1445, 91.7362, 5.5),
        BirthCity("Kochi, India", 9.9312, 76.2673, 5.5),
        BirthCity("Amritsar, India", 31.6340, 74.8723, 5.5),
        BirthCity("Kathmandu, Nepal", 27.7172, 85.3240, 5.75),
        BirthCity("Colombo, Sri Lanka", 6.9271, 79.8612, 5.5),
        BirthCity("London, UK", 51.5072, -0.1276, 0.0),
        BirthCity("New York, USA", 40.7128, -74.0060, -5.0),
        BirthCity("San Francisco, USA", 37.7749, -122.4194, -8.0),
        BirthCity("Chicago, USA", 41.8781, -87.6298, -6.0),
        BirthCity("Toronto, Canada", 43.6532, -79.3832, -5.0),
        BirthCity("Dubai, UAE", 25.2048, 55.2708, 4.0),
        BirthCity("Singapore", 1.3521, 103.8198, 8.0),
        BirthCity("Sydney, Australia", -33.8688, 151.2093, 10.0),
        BirthCity("Tokyo, Japan", 35.6762, 139.6503, 9.0),
        BirthCity("Paris, France", 48.8566, 2.3522, 1.0),
        BirthCity("Berlin, Germany", 52.5200, 13.4050, 1.0),
        BirthCity("Johannesburg, SA", -26.2041, 28.0473, 2.0)
    )
}
