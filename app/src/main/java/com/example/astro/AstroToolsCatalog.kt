package com.example.astro

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Brightness3
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Flare
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material.icons.outlined.Numbers
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.AuspiciousEmerald
import com.example.ui.theme.CelestialTeal
import com.example.ui.theme.CosmicSky
import com.example.ui.theme.DoshaCoral
import com.example.ui.theme.LotusRose
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.SaffronFlame

enum class ToolCategory(val label: String, val accent: Color) {
    CHARTS_VARGAS("Charts & Vargas", AntiqueGold),
    DASHA_TIMING("Dasha & Timing", CosmicSky),
    STRENGTH_YOGA("Strength & Yoga", DoshaCoral),
    KP_ADVANCED("KP & Advanced", MysticViolet),
    PANCHANGA_DAY("Panchanga & Day", SaffronFlame),
    LIFE_REPORTS("Life & Reports", CelestialTeal),
    LOVE_LIFE("Love & Life Suite", LotusRose),
    STANDALONE("Standalone Pro", AuspiciousEmerald),
    APP_SECTIONS("App Sections", AntiqueGold)
}

enum class ToolVisualKind {
    NONE,
    DIVISIONAL_CHART,
    SUDARSHAN,
    ASHTAKAVARGA,
    SHADBALA,
    LO_SHU,
    ASPECT_MATRIX,
    KP_HORARY,
    KUA_GENDER,
    LUCKY_WALLPAPER
}

data class AstroTool(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: ToolCategory,
    val icon: ImageVector,
    val divisor: Int? = null,
    val visualKind: ToolVisualKind = if (divisor != null) ToolVisualKind.DIVISIONAL_CHART else ToolVisualKind.NONE
)

data class ToolOutput(
    val headline: String,
    val keyMetrics: List<Pair<String, String>>,
    val details: List<String>,
    val sourceBook: String,
    val aiPrompt: String,
    val visualKind: ToolVisualKind = ToolVisualKind.NONE,
    val divisor: Int? = null
)

object AstroToolsCatalog {

    // Complete 189-route Jyotish & Multi-Tradition Calculator Hub matching the full inventory.
    val ALL_TOOLS: List<AstroTool> = listOf(
        // ==================== 1. Charts & Vargas (25) ====================
        AstroTool("cv_free_kundli", "Free Kundli", "Complete D1 Lagna birth chart", ToolCategory.CHARTS_VARGAS, Icons.Outlined.GridView, 1),
        AstroTool("cv_d9", "Navamsa (D9)", "Dharma, inner strength & spouse", ToolCategory.CHARTS_VARGAS, Icons.Outlined.Favorite, 9),
        AstroTool("cv_d9_marriage", "Navamsha D9 · Marriage", "7th house & marital harmony lens", ToolCategory.CHARTS_VARGAS, Icons.Outlined.Favorite, 9),
        AstroTool("cv_d10_career", "Dashamsha D10 · Career", "Profession, authority & vocation", ToolCategory.CHARTS_VARGAS, Icons.Outlined.WorkOutline, 10),
        AstroTool("cv_divisional", "Divisional Charts", "Shodashavarga D1–D60 explorer", ToolCategory.CHARTS_VARGAS, Icons.Outlined.GridView, 12),
        AstroTool("cv_sudarshan", "Sudarshan Chakra", "Lagna, Moon & Sun triple wheel", ToolCategory.CHARTS_VARGAS, Icons.Outlined.TrackChanges, visualKind = ToolVisualKind.SUDARSHAN),
        AstroTool("cv_bhava_chalit", "Bhava Chalit", "Degree-based cusp placement", ToolCategory.CHARTS_VARGAS, Icons.Outlined.Explore),
        AstroTool("cv_vimsopaka", "Vimsopaka Strength", "20-pt Shodashavarga dignity", ToolCategory.CHARTS_VARGAS, Icons.Outlined.Insights),
        AstroTool("cv_horoscope", "Horoscope", "Rashi & Lagna transit snapshot", ToolCategory.CHARTS_VARGAS, Icons.Outlined.WbSunny),
        AstroTool("cv_ephemeris", "Ephemeris", "Sidereal degrees & nakshatra table", ToolCategory.CHARTS_VARGAS, Icons.Outlined.Schedule),
        AstroTool("cv_arudha", "Arudha Padas", "Jaimini AL, UL & A1–A12 reflections", ToolCategory.CHARTS_VARGAS, Icons.Outlined.Star),
        AstroTool("cv_bhavat_bhavam", "Bhavat Bhavam", "House-from-house mirror analysis", ToolCategory.CHARTS_VARGAS, Icons.Outlined.Balance),
        AstroTool("cv_cusps", "Cusp Systems", "Whole Sign, Sripati & Placidus", ToolCategory.CHARTS_VARGAS, Icons.Outlined.TrackChanges),
        AstroTool("cv_ayanamsa", "Ayanamsa Calculator", "Lahiri, Raman & KP offsets", ToolCategory.CHARTS_VARGAS, Icons.Outlined.Numbers),
        AstroTool("cv_house_lords", "House Lord Report", "All 12 Bhavesh placements & results", ToolCategory.CHARTS_VARGAS, Icons.Outlined.MenuBook),
        AstroTool("cv_house_ladder", "House Strength Ladder", "Ranked 12 houses by SAV bindus", ToolCategory.CHARTS_VARGAS, Icons.Outlined.Insights, visualKind = ToolVisualKind.ASHTAKAVARGA),
        AstroTool("cv_ascendant_read", "Ascendant Read", "Rising sign personality & path", ToolCategory.CHARTS_VARGAS, Icons.Outlined.AutoAwesome),
        AstroTool("cv_moon_read", "Moon Sign Read", "Chandra Rashi emotional blueprint", ToolCategory.CHARTS_VARGAS, Icons.Outlined.Brightness3),
        AstroTool("cv_sun_read", "Sun Sign Read", "Surya Rashi soul & vitality code", ToolCategory.CHARTS_VARGAS, Icons.Outlined.WbSunny),
        AstroTool("cv_nakshatra_pred", "Nakshatra Prediction", "Janma Nakshatra destiny & gifts", ToolCategory.CHARTS_VARGAS, Icons.Outlined.Star),
        AstroTool("cv_hora_d2", "Hora D2 — Wealth Promise", "Sun & Moon wealth accumulation", ToolCategory.CHARTS_VARGAS, Icons.Outlined.Diamond, 2),
        AstroTool("cv_d4_property", "Chaturthamsa — Property Promise", "Homes, lands & fixed comforts", ToolCategory.CHARTS_VARGAS, Icons.Outlined.Explore, 4),
        AstroTool("cv_d7_children", "Saptamsa — Children Promise", "Progeny & creative legacy chart", ToolCategory.CHARTS_VARGAS, Icons.Outlined.AutoAwesome, 7),
        AstroTool("cv_d11_gains", "Ekadasamsa — Gains Promise", "Income, windfalls & alliances", ToolCategory.CHARTS_VARGAS, Icons.Outlined.Diamond, 11),
        AstroTool("cv_vargottama", "Vargottama Planets", "Planets steady in D1 & D9 signs", ToolCategory.CHARTS_VARGAS, Icons.Outlined.Shield),

        // ==================== 2. Dasha & Timing (42) ====================
        AstroTool("dt_vimshottari", "Vimshottari Dasha", "120-year planetary period map", ToolCategory.DASHA_TIMING, Icons.Outlined.HourglassTop),
        AstroTool("dt_5level", "5-Level Dasha", "MD → AD → PD → Sookshma → Prana", ToolCategory.DASHA_TIMING, Icons.Outlined.Schedule),
        AstroTool("dt_yogini", "Yogini Dasha", "36-year intuitive lunar cycle", ToolCategory.DASHA_TIMING, Icons.Outlined.Nightlight),
        AstroTool("dt_narayana", "Narayana Dasha", "Jaimini sign-based timing wheel", ToolCategory.DASHA_TIMING, Icons.Outlined.CalendarMonth),
        AstroTool("dt_timing_mc", "Timing (Marriage & Career)", "Dual window scan for key milestones", ToolCategory.DASHA_TIMING, Icons.Outlined.WorkOutline),
        AstroTool("dt_gochar", "Gochar Transit", "Live transits vs natal Moon", ToolCategory.DASHA_TIMING, Icons.Outlined.TrackChanges),
        AstroTool("dt_tara_chandra", "Tara & Chandra Bala", "9-Tara & Moon transit strength", ToolCategory.DASHA_TIMING, Icons.Outlined.Star),
        AstroTool("dt_annual_chart", "Annual Chart", "Tajika solar return overview", ToolCategory.DASHA_TIMING, Icons.Outlined.WbSunny),
        AstroTool("dt_sade_sati", "Sade Sati", "Saturn 7.5-year Moon phase check", ToolCategory.DASHA_TIMING, Icons.Outlined.Shield),
        AstroTool("dt_muhurat_finder", "Muhurat Finder", "Best auspicious windows today", ToolCategory.DASHA_TIMING, Icons.Outlined.Schedule),
        AstroTool("dt_election", "Election Muhurat", "Choosing ideal launch moments", ToolCategory.DASHA_TIMING, Icons.Outlined.CalendarMonth),
        AstroTool("dt_choghadiya", "Choghadiya", "Day & night 8-slot Muhurat table", ToolCategory.DASHA_TIMING, Icons.Outlined.Schedule),
        AstroTool("dt_hora_muhurat", "Hora Muhurat", "Chaldean planetary ruling hours", ToolCategory.DASHA_TIMING, Icons.Outlined.HourglassTop),
        AstroTool("dt_vim_tree", "Vimshottari Tree", "Nested planetary period hierarchy", ToolCategory.DASHA_TIMING, Icons.Outlined.Insights),
        AstroTool("dt_dasha_timeline", "Dasha Timeline", "Lifetime Mahadasha year range", ToolCategory.DASHA_TIMING, Icons.Outlined.CalendarMonth),
        AstroTool("dt_rahu_ketu", "Rahu–Ketu Transit", "Karmic nodal axis Gochar impact", ToolCategory.DASHA_TIMING, Icons.Outlined.TrackChanges),
        AstroTool("dt_jupiter_transit", "Jupiter Transit", "Guru Gochar blessing houses", ToolCategory.DASHA_TIMING, Icons.Outlined.AutoAwesome),
        AstroTool("dt_saturn_transit", "Saturn Transit", "Shani Gochar karmic discipline", ToolCategory.DASHA_TIMING, Icons.Outlined.Shield),
        AstroTool("dt_retro_watch", "Retrograde Watch", "Current Vakri sky alerts", ToolCategory.DASHA_TIMING, Icons.Outlined.Flare),
        AstroTool("dt_moon_today", "Moon Transit Today", "Exact Chandra sign, star & house", ToolCategory.DASHA_TIMING, Icons.Outlined.Brightness3),
        AstroTool("dt_tithi_parva", "Tithi Parva Finder", "Ekadashi, Purnima & Amavasya days", ToolCategory.DASHA_TIMING, Icons.Outlined.Nightlight),
        AstroTool("dt_gand_mool", "Gand Mool Dates", "Water–fire junction star scan", ToolCategory.DASHA_TIMING, Icons.Outlined.Flare),
        AstroTool("dt_chandrashtama", "Chandrashtama Days", "8th-house Moon caution windows", ToolCategory.DASHA_TIMING, Icons.Outlined.Nightlight),
        AstroTool("dt_dasha_pred", "Dasha Prediction", "Active MD/AD/PD life forecast", ToolCategory.DASHA_TIMING, Icons.Outlined.Psychology),
        AstroTool("dt_event_window", "Event Window Finder", "Multi-planet activation spots", ToolCategory.DASHA_TIMING, Icons.Outlined.TrackChanges),
        AstroTool("dt_planet_returns", "Planet Returns", "Saturn, Jupiter & Solar cycles", ToolCategory.DASHA_TIMING, Icons.Outlined.Schedule),
        AstroTool("dt_progressed_moon", "Progressed Moon", "Secondary lunar emotional shift", ToolCategory.DASHA_TIMING, Icons.Outlined.Brightness3),
        AstroTool("dt_foreign_win", "Foreign Settlement Window", "H9/H12 + Rahu relocation timing", ToolCategory.DASHA_TIMING, Icons.Outlined.Explore),
        AstroTool("dt_child_win", "Child Timing Window", "H5/D7 + Jupiter activation scan", ToolCategory.DASHA_TIMING, Icons.Outlined.Favorite),
        AstroTool("dt_exam_win", "Exam & Interview Windows", "Mercury/Jupiter study & success", ToolCategory.DASHA_TIMING, Icons.Outlined.MenuBook),
        AstroTool("dt_success_age", "Success Age", "Key peak milestone ages in chart", ToolCategory.DASHA_TIMING, Icons.Outlined.Star),
        AstroTool("dt_year_ahead", "Year Ahead", "12-month theme & Muntha focus", ToolCategory.DASHA_TIMING, Icons.Outlined.CalendarMonth),
        AstroTool("dt_solar_return", "Solar Return", "Birthday Sun exact return focus", ToolCategory.DASHA_TIMING, Icons.Outlined.WbSunny),
        AstroTool("dt_lunar_return", "Lunar Return", "Monthly Moon reset energy", ToolCategory.DASHA_TIMING, Icons.Outlined.Brightness3),
        AstroTool("dt_now_forecast", "Now Forecast", "Today's personal sky alignment", ToolCategory.DASHA_TIMING, Icons.Outlined.AutoAwesome),
        AstroTool("dt_30day_alerts", "30-Day Transit Alerts", "Upcoming major shifts & cautions", ToolCategory.DASHA_TIMING, Icons.Outlined.Schedule),
        AstroTool("dt_health_alerts", "Health Transit Alerts", "6th/8th/1st house vitality notes", ToolCategory.DASHA_TIMING, Icons.Outlined.HealthAndSafety),
        AstroTool("dt_wealth_windows", "Wealth Flow Windows", "2nd/11th house & Jupiter surge", ToolCategory.DASHA_TIMING, Icons.Outlined.Diamond),
        AstroTool("dt_sadesati_dasha", "Sade Sati × Dasha Alert", "Combined Shani + active period", ToolCategory.DASHA_TIMING, Icons.Outlined.Shield),
        AstroTool("dt_month_lord", "Month Lord", "Varshaphala Masapati monthly ruler", ToolCategory.DASHA_TIMING, Icons.Outlined.CalendarMonth),
        AstroTool("dt_time_sens", "Time Sensitivity", "Birth-time shift Lagna stability", ToolCategory.DASHA_TIMING, Icons.Outlined.HourglassTop),
        AstroTool("dt_tough_radar", "Tough Period Radar", "Constructive caution & Upaya guide", ToolCategory.DASHA_TIMING, Icons.Outlined.Shield),

        // ==================== 3. Strength & Yoga (17) ====================
        AstroTool("sy_shadbala", "Shadbala", "Six-fold classical planet strength", ToolCategory.STRENGTH_YOGA, Icons.Outlined.Insights, visualKind = ToolVisualKind.SHADBALA),
        AstroTool("sy_ashtakavarga", "Ashtakavarga", "Sarvashtakavarga 12-house bindus", ToolCategory.STRENGTH_YOGA, Icons.Outlined.GridView, visualKind = ToolVisualKind.ASHTAKAVARGA),
        AstroTool("sy_graha_maitri", "Graha Maitri", "Planetary friendship & enmity", ToolCategory.STRENGTH_YOGA, Icons.Outlined.Balance),
        AstroTool("sy_yoga_report", "Yoga Report", "Raj, Dhana & Mahapurusha scan", ToolCategory.STRENGTH_YOGA, Icons.Outlined.Star),
        AstroTool("sy_aspect_matrix", "Aspect Matrix", "Complete Parashari Drishti grid", ToolCategory.STRENGTH_YOGA, Icons.Outlined.GridView, visualKind = ToolVisualKind.ASPECT_MATRIX),
        AstroTool("sy_dosha_report", "Dosha Report", "Mangal, Kaal Sarp, Pitra & more", ToolCategory.STRENGTH_YOGA, Icons.Outlined.Shield),
        AstroTool("sy_jaimini", "Jaimini Astrology", "Atmakaraka & Chara Karakas", ToolCategory.STRENGTH_YOGA, Icons.Outlined.Psychology),
        AstroTool("sy_jaimini_adv", "Jaimini Advanced", "Karakamsa, UL & Arudha interplay", ToolCategory.STRENGTH_YOGA, Icons.Outlined.Star),
        AstroTool("sy_neech_bhang", "Neech Bhang", "Cancellation of debilitation yogas", ToolCategory.STRENGTH_YOGA, Icons.Outlined.AutoAwesome),
        AstroTool("sy_conjunction", "Conjunction Analyzer", "Yuti blends in shared houses", ToolCategory.STRENGTH_YOGA, Icons.Outlined.TrackChanges),
        AstroTool("sy_dignity_depth", "Dignity Depth", "Exalt, Own, Friend & Debil tiers", ToolCategory.STRENGTH_YOGA, Icons.Outlined.Insights),
        AstroTool("sy_shapa_papa", "Shapa & Papa Bala", "Affliction balance & malefic load", ToolCategory.STRENGTH_YOGA, Icons.Outlined.Shield),
        AstroTool("sy_yoga_activation", "Yoga Activation", "When your yogas peak in Dasha", ToolCategory.STRENGTH_YOGA, Icons.Outlined.Schedule),
        AstroTool("sy_element_balance", "Element Balance", "Fire, Earth, Air & Water counts", ToolCategory.STRENGTH_YOGA, Icons.Outlined.Balance),
        AstroTool("sy_combustion", "Combustion Report", "Asta planets close to the Sun", ToolCategory.STRENGTH_YOGA, Icons.Outlined.Flare),
        AstroTool("sy_born_retro", "Born Retrograde", "Vakri natal planets & mastery", ToolCategory.STRENGTH_YOGA, Icons.Outlined.Flare),
        AstroTool("sy_sun_authority", "Sun Authority", "Leadership, status & vitality scan", ToolCategory.STRENGTH_YOGA, Icons.Outlined.WbSunny),

        // ==================== 4. KP & Advanced (15) ====================
        AstroTool("kp_system", "KP System", "Sign, Star & Sub-Lord readings", ToolCategory.KP_ADVANCED, Icons.Outlined.TrackChanges),
        AstroTool("kp_horary_249", "KP Horary 1–249", "Authentic 249 Sub-Lord oracle", ToolCategory.KP_ADVANCED, Icons.Outlined.Numbers, visualKind = ToolVisualKind.KP_HORARY),
        AstroTool("kp_nadi", "Nadi Analysis", "Karma thread & planetary links", ToolCategory.KP_ADVANCED, Icons.Outlined.MenuBook),
        AstroTool("kp_bnn", "BNN · Bhrigu Nandi Nadi", "4-direction trine life reading", ToolCategory.KP_ADVANCED, Icons.Outlined.Explore),
        AstroTool("kp_lal_kitab", "Lal Kitab", "Kundali debts & practical Upayas", ToolCategory.KP_ADVANCED, Icons.Outlined.Balance),
        AstroTool("kp_phalshastra", "Phalshastra", "Classical house-result aphorisms", ToolCategory.KP_ADVANCED, Icons.Outlined.MenuBook),
        AstroTool("kp_ramal", "Ramal Prashna", "Traditional 4-row geomantic cast", ToolCategory.KP_ADVANCED, Icons.Outlined.Style),
        AstroTool("kp_tarot", "Vedic Tarot", "Major Arcana + Graha wisdom", ToolCategory.KP_ADVANCED, Icons.Outlined.Style),
        AstroTool("kp_loshu", "Lo Shu Grid", "3×3 birth-date magic square", ToolCategory.KP_ADVANCED, Icons.Outlined.GridView, visualKind = ToolVisualKind.LO_SHU),
        AstroTool("kp_significators", "KP Significators", "House & planet promise table", ToolCategory.KP_ADVANCED, Icons.Outlined.Insights),
        AstroTool("kp_judgement", "KP Judgement Flow", "Step-by-step Sub-Lord yes/no check", ToolCategory.KP_ADVANCED, Icons.Outlined.Psychology),
        AstroTool("kp_ruling_planets", "Ruling Planets", "Live RP for exact moment timing", ToolCategory.KP_ADVANCED, Icons.Outlined.Schedule),
        AstroTool("kp_karmic_axis", "Karmic Axis", "Rahu–Ketu house evolution path", ToolCategory.KP_ADVANCED, Icons.Outlined.TrackChanges),
        AstroTool("kp_special_lagnas", "Special Lagna Suite · Five Points", "BL, HL, GL, Indu & Sri Lagnas", ToolCategory.KP_ADVANCED, Icons.Outlined.Star),
        AstroTool("kp_raghuraman", "Nadi Career Lens · Raghuraman", "Saturn + Karma planet combinations", ToolCategory.KP_ADVANCED, Icons.Outlined.WorkOutline),

        // ==================== 5. Panchanga & Day (20) ====================
        AstroTool("pd_panchang", "Panchang", "Tithi, Vara, Nakshatra, Yoga, Karana", ToolCategory.PANCHANGA_DAY, Icons.Outlined.CalendarMonth),
        AstroTool("pd_horoscope", "Horoscope", "Daily transit sky reading", ToolCategory.PANCHANGA_DAY, Icons.Outlined.WbSunny),
        AstroTool("pd_eclipses_moon", "Eclipses & Moon", "Lunation age & nodal watch", ToolCategory.PANCHANGA_DAY, Icons.Outlined.Nightlight),
        AstroTool("pd_vrat_parva", "Vrat & Parva", "Weekly fasts & sacred observances", ToolCategory.PANCHANGA_DAY, Icons.Outlined.SelfImprovement),
        AstroTool("pd_meditation", "Meditation & Chants", "Daily mantra & breathing rhythm", ToolCategory.PANCHANGA_DAY, Icons.Outlined.SelfImprovement),
        AstroTool("pd_jyotish_guide", "Jyotish Guide", "Core Vedic glossary & principles", ToolCategory.PANCHANGA_DAY, Icons.Outlined.MenuBook),
        AstroTool("pd_tithi_finder", "Tithi Finder", "Active lunar day & Paksha lord", ToolCategory.PANCHANGA_DAY, Icons.Outlined.Brightness3),
        AstroTool("pd_yoga_finder", "Yoga Finder", "27 daily Panchang Nitya Yogas", ToolCategory.PANCHANGA_DAY, Icons.Outlined.AutoAwesome),
        AstroTool("pd_nakshatra_cal", "Nakshatra Calendar", "Today's ruling star & deity", ToolCategory.PANCHANGA_DAY, Icons.Outlined.Star),
        AstroTool("pd_abhijit", "Abhijit Muhurat", "Midday victory 48-min slot", ToolCategory.PANCHANGA_DAY, Icons.Outlined.WbSunny),
        AstroTool("pd_brahma", "Brahma Muhurta", "Pre-dawn meditation window", ToolCategory.PANCHANGA_DAY, Icons.Outlined.Nightlight),
        AstroTool("pd_rgy", "Rahu · Gulik · Yamaganda", "Three daily caution segments", ToolCategory.PANCHANGA_DAY, Icons.Outlined.Schedule),
        AstroTool("pd_moon_cal", "Moon Phase Calendar", "Illumination % & waxing/waning", ToolCategory.PANCHANGA_DAY, Icons.Outlined.Brightness3),
        AstroTool("pd_rise_set", "Rise & Set Times", "Solar dawn, noon & dusk timings", ToolCategory.PANCHANGA_DAY, Icons.Outlined.WbSunny),
        AstroTool("pd_lunar_masa", "Lunar Masa", "Current Vedic lunar month name", ToolCategory.PANCHANGA_DAY, Icons.Outlined.CalendarMonth),
        AstroTool("pd_ayana_ritu", "Ayana & Ritu", "Uttarayana/Dakshinayana & season", ToolCategory.PANCHANGA_DAY, Icons.Outlined.Explore),
        AstroTool("pd_born_tithi", "Born Tithi", "Natal lunar day at your birth", ToolCategory.PANCHANGA_DAY, Icons.Outlined.Brightness3),
        AstroTool("pd_born_weekday", "Born Weekday", "Natal Vara lord & character", ToolCategory.PANCHANGA_DAY, Icons.Outlined.CalendarMonth),
        AstroTool("pd_samvat", "Samvat Converter", "Gregorian ↔ Vikram & Shaka eras", ToolCategory.PANCHANGA_DAY, Icons.Outlined.Numbers),
        AstroTool("pd_eclipse_birth", "Eclipse Birth", "Sun/Moon near nodes at birth", ToolCategory.PANCHANGA_DAY, Icons.Outlined.Flare),

        // ==================== 6. Life & Reports (42) ====================
        AstroTool("lr_life_pred", "Life Prediction", "Holistic destiny & Dasha outline", ToolCategory.LIFE_REPORTS, Icons.Outlined.AutoAwesome),
        AstroTool("lr_career", "Career & Profession", "10th house, D10 & ideal fields", ToolCategory.LIFE_REPORTS, Icons.Outlined.WorkOutline),
        AstroTool("lr_milan", "Kundli Milan", "36-Guna Ashtakoota marriage match", ToolCategory.LIFE_REPORTS, Icons.Outlined.Favorite),
        AstroTool("lr_marriage", "Marriage Analysis", "7th house, Venus & D9 promises", ToolCategory.LIFE_REPORTS, Icons.Outlined.Favorite),
        AstroTool("lr_numerology", "Vedic Numerology", "Mulank, Bhagyank & Life Path", ToolCategory.LIFE_REPORTS, Icons.Outlined.Numbers),
        AstroTool("lr_palmistry", "Palmistry", "Hasta Rekha guide (+ Vision chat)", ToolCategory.LIFE_REPORTS, Icons.Outlined.Psychology),
        AstroTool("lr_gemstones", "Gemstones", "Lagna-safe Ratna & Uparatna guide", ToolCategory.LIFE_REPORTS, Icons.Outlined.Diamond),
        AstroTool("lr_vastu", "Astro Vastu & Lifestyle", "Harmonious directions & routines", ToolCategory.LIFE_REPORTS, Icons.Outlined.Explore),
        AstroTool("lr_granth", "Jyotish Granth", "Key classical sutras & treatises", ToolCategory.LIFE_REPORTS, Icons.Outlined.MenuBook),
        AstroTool("lr_knowledge", "Knowledge Hub", "Learn houses, signs & nakshatras", ToolCategory.LIFE_REPORTS, Icons.Outlined.MenuBook),
        AstroTool("lr_remedies", "Astrological Remedies", "Mantras, charity, colors & habits", ToolCategory.LIFE_REPORTS, Icons.Outlined.SelfImprovement),
        AstroTool("lr_chart_report", "Chart Report", "Executive summary of your Kundali", ToolCategory.LIFE_REPORTS, Icons.Outlined.Insights),
        AstroTool("lr_profile", "Profile", "Core cosmic identity snapshot", ToolCategory.LIFE_REPORTS, Icons.Outlined.Star),
        AstroTool("lr_wealth", "Wealth & Financial Status", "H2, H11, Indu Lagna & Dhana Yogas", ToolCategory.LIFE_REPORTS, Icons.Outlined.Diamond),
        AstroTool("lr_education", "Education & Knowledge", "H4, H5, D24 & Mercury strength", ToolCategory.LIFE_REPORTS, Icons.Outlined.MenuBook),
        AstroTool("lr_health_vault", "Health Vault", "Ayurvedic vitality & balance notes", ToolCategory.LIFE_REPORTS, Icons.Outlined.HealthAndSafety),
        AstroTool("lr_travel_foreign", "Travel & Foreign", "H3, H9, H12 & Rahu travel clues", ToolCategory.LIFE_REPORTS, Icons.Outlined.Explore),
        AstroTool("lr_child_promise", "Child Promise", "H5, Jupiter & D7 Saptamsa lens", ToolCategory.LIFE_REPORTS, Icons.Outlined.Favorite),
        AstroTool("lr_longevity", "Longevity Estimate", "Classical Ayurdaya vitality themes", ToolCategory.LIFE_REPORTS, Icons.Outlined.HealthAndSafety),
        AstroTool("lr_rashi_compat", "Rashi Compatibility", "Element & lord harmony check", ToolCategory.LIFE_REPORTS, Icons.Outlined.Favorite),
        AstroTool("lr_star_match", "Nakshatra Star Match", "Yoni, Gana & Nadi pairing notes", ToolCategory.LIFE_REPORTS, Icons.Outlined.Star),
        AstroTool("lr_num_compat", "Numerology Compatibility", "Life Path vibration pairing", ToolCategory.LIFE_REPORTS, Icons.Outlined.Numbers),
        AstroTool("lr_dasha_compat", "Dasha Compatibility", "Synchronizing timing between partners", ToolCategory.LIFE_REPORTS, Icons.Outlined.Schedule),
        AstroTool("lr_name_map", "Name Planet Map", "Letter-to-Graha vibration analysis", ToolCategory.LIFE_REPORTS, Icons.Outlined.Numbers),
        AstroTool("lr_num_muhurat", "Numerology Muhurat", "Personal lucky dates of the month", ToolCategory.LIFE_REPORTS, Icons.Outlined.CalendarMonth),
        AstroTool("lr_kua", "Kua Number & Directions", "East/West group lucky directions", ToolCategory.LIFE_REPORTS, Icons.Outlined.Explore, visualKind = ToolVisualKind.KUA_GENDER),
        AstroTool("lr_chaldean", "Chaldean Grid", "Compound name number vibration", ToolCategory.LIFE_REPORTS, Icons.Outlined.Numbers),
        AstroTool("lr_rudraksha", "Rudraksha Guide", "Sacred Mukhi bead match by Lagna", ToolCategory.LIFE_REPORTS, Icons.Outlined.SelfImprovement),
        AstroTool("lr_mantra", "Mantra Guide", "Navagraha Beej mantra handbook", ToolCategory.LIFE_REPORTS, Icons.Outlined.SelfImprovement),
        AstroTool("lr_daan", "Daan Guide", "Planetary charity & weekday gifts", ToolCategory.LIFE_REPORTS, Icons.Outlined.Favorite),
        AstroTool("lr_colour", "Colour Therapy", "Supportive wardrobe hues by chart", ToolCategory.LIFE_REPORTS, Icons.Outlined.AutoAwesome),
        AstroTool("lr_birthday_num", "Birth Day Number", "Mulank personality & ruling Graha", ToolCategory.LIFE_REPORTS, Icons.Outlined.Numbers),
        AstroTool("lr_pitra_dosha", "Pitra Dosha", "Ancestral karma & gentle Upayas", ToolCategory.LIFE_REPORTS, Icons.Outlined.Shield),
        AstroTool("lr_nadi_dosha", "Nadi Dosha", "Compatibility check & exceptions", ToolCategory.LIFE_REPORTS, Icons.Outlined.HealthAndSafety),
        AstroTool("lr_love_arranged", "Love or Arranged", "H5–H7 links for relationship style", ToolCategory.LIFE_REPORTS, Icons.Outlined.Favorite),
        AstroTool("lr_biz_job", "Business or Job", "H6 service vs H7 enterprise check", ToolCategory.LIFE_REPORTS, Icons.Outlined.WorkOutline),
        AstroTool("lr_darakaraka", "Darakaraka Spouse", "Lowest-degree planet spouse clues", ToolCategory.LIFE_REPORTS, Icons.Outlined.Favorite),
        AstroTool("lr_num_vastu", "Number Vastu", "House/flat digit vibration check", ToolCategory.LIFE_REPORTS, Icons.Outlined.Explore),
        AstroTool("lr_moon_mind", "Moon Mind Report", "Inner emotional wiring & calm tips", ToolCategory.LIFE_REPORTS, Icons.Outlined.Brightness3),
        AstroTool("lr_luck_factor", "Luck Factor", "9th house Bhagya & Jupiter index", ToolCategory.LIFE_REPORTS, Icons.Outlined.Star),
        AstroTool("lr_venus_love", "Venus Love Style", "Shukra romance, aesthetics & charm", ToolCategory.LIFE_REPORTS, Icons.Outlined.Favorite),
        AstroTool("lr_past_karma", "Past Life Karma", "Ketu, D60 & Saturn karmic lessons", ToolCategory.LIFE_REPORTS, Icons.Outlined.Psychology),

        // ==================== 7. Love & Life Suite (11) ====================
        AstroTool("ll_marriage_year", "Marriage Year Finder", "Dasha + Jupiter/Saturn trigger years", ToolCategory.LOVE_LIFE, Icons.Outlined.Favorite),
        AstroTool("ll_wedding_dates", "Wedding Dates (Vivah Muhurat)", "Auspicious marriage timing guide", ToolCategory.LOVE_LIFE, Icons.Outlined.CalendarMonth),
        AstroTool("ll_divorce_risk", "Divorce / Separation Risk", "Balanced H7 friction & harmony scan", ToolCategory.LOVE_LIFE, Icons.Outlined.Shield),
        AstroTool("ll_spouse_portrait", "Spouse Portrait", "Darakaraka, 7th lord & D9 traits", ToolCategory.LOVE_LIFE, Icons.Outlined.Favorite),
        AstroTool("ll_meet_partner", "When & Where You Meet Partner", "H7/H11/UL meeting settings & timing", ToolCategory.LOVE_LIFE, Icons.Outlined.Explore),
        AstroTool("ll_rel_score", "Relationship Health Score", "0–100 harmony index & growth notes", ToolCategory.LOVE_LIFE, Icons.Outlined.Insights),
        AstroTool("ll_how_many_children", "How Many Children", "H5, Jupiter & D7 symbolic reading", ToolCategory.LOVE_LIFE, Icons.Outlined.AutoAwesome),
        AstroTool("ll_when_abroad", "When You Go Abroad", "H9/H12 + Rahu Dasha travel windows", ToolCategory.LOVE_LIFE, Icons.Outlined.Explore),
        AstroTool("ll_retro_impact", "Retrograde Impact Calculator", "Vakri sky effect on your Lagna", ToolCategory.LOVE_LIFE, Icons.Outlined.Flare),
        AstroTool("ll_maraka_care", "Maraka & Care Windows", "Rest & wellness awareness cycles", ToolCategory.LOVE_LIFE, Icons.Outlined.HealthAndSafety),
        AstroTool("ll_wealth_score", "Wealth Score & Grade", "0–100 prosperity grade from chart", ToolCategory.LOVE_LIFE, Icons.Outlined.Diamond),

        // ==================== 8. Standalone Tools & Analyses (12) ====================
        AstroTool("st_av_gochar", "Ashtakavarga Gochar", "Transit planets scored by SAV bindus", ToolCategory.STANDALONE, Icons.Outlined.GridView, visualKind = ToolVisualKind.ASHTAKAVARGA),
        AstroTool("st_av_90", "AV Windows · 90 days", "Next 3-month high-bindu peaks", ToolCategory.STANDALONE, Icons.Outlined.CalendarMonth),
        AstroTool("st_classical_rules", "Your Classical Rules", "Live BPHS rules matched to chart", ToolCategory.STANDALONE, Icons.Outlined.MenuBook),
        AstroTool("st_classical_lib", "Classical Library", "Parashara, Jaimini, KP & Lal Kitab", ToolCategory.STANDALONE, Icons.Outlined.MenuBook),
        AstroTool("st_health_scan", "Health Scan · Medical Astrology", "Ayurvedic dosha & vitality overview", ToolCategory.STANDALONE, Icons.Outlined.HealthAndSafety),
        AstroTool("st_jusa_clinch", "Ju+Sa Clinch · Double Transit", "Active Jupiter+Saturn trigger houses", ToolCategory.STANDALONE, Icons.Outlined.TrackChanges),
        AstroTool("st_tajika_mudda", "Tajika Mudda Dasha", "360-day compressed annual periods", ToolCategory.STANDALONE, Icons.Outlined.HourglassTop),
        AstroTool("st_nadi_disha", "Nadi Disha · 4-Direction Combos", "East/South/West/North trine links", ToolCategory.STANDALONE, Icons.Outlined.Explore),
        AstroTool("st_node_karma", "Node Karma · Rahu-Ketu Axis", "Destined growth vs past mastery", ToolCategory.STANDALONE, Icons.Outlined.TrackChanges),
        AstroTool("st_prashna_now", "Prashna · Ask Now", "Instant horary snapshot from sky", ToolCategory.STANDALONE, Icons.Outlined.Psychology),
        AstroTool("st_tara_bala", "Tara Bala · Star Strength", "Navatara score for today's star", ToolCategory.STANDALONE, Icons.Outlined.Star),
        AstroTool("st_varshphal", "Varshphal", "Annual Muntha & solar return chart", ToolCategory.STANDALONE, Icons.Outlined.WbSunny),

        // ==================== 9. App Sections (5) ====================
        AstroTool("sec_grahasutra", "GrahaSutra", "Complete 189-route Jyotish suite hub", ToolCategory.APP_SECTIONS, Icons.Outlined.AutoAwesome),
        AstroTool("sec_explore", "Explore", "Highlights across all 9 categories", ToolCategory.APP_SECTIONS, Icons.Outlined.Explore),
        AstroTool("sec_calc_hub", "Calculator Hub", "Live searchable astrology studio", ToolCategory.APP_SECTIONS, Icons.Outlined.GridView),
        AstroTool("sec_plans", "Plans", "Current free full-access features", ToolCategory.APP_SECTIONS, Icons.Outlined.Diamond),
        AstroTool("sec_wallpapers", "Lucky Wallpapers", "Lagna-tuned cosmic aura backdrop", ToolCategory.APP_SECTIONS, Icons.Outlined.Wallpaper, visualKind = ToolVisualKind.LUCKY_WALLPAPER)
    )

    fun evaluate(
        tool: AstroTool,
        kundali: ComputedKundali,
        panchang: PanchangInfo,
        partnerSignIndex: Int = (kundali.moonSignIndex + 4) % 12,
        kpHoraryNumber: Int = 108,
        kuaIsMale: Boolean = true
    ): ToolOutput = AdvancedToolsEvaluator.evaluate(tool, kundali, panchang, partnerSignIndex, kpHoraryNumber, kuaIsMale)
}
