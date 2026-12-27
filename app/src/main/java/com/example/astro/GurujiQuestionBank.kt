package com.example.astro

data class MasterlistSection(
    val number: Int,
    val title: String,
    val totalInMasterlist: Int,
    val domain: QuestionDomain,
    val chartFocus: String,
    val questions: List<String>
)

/**
 * Engine 3 Knowledge Framework: All 20 sections (434 total question slots) from the user's
 * Complete Life & Astrology Question Masterlist, mapped to exact divisional charts and houses.
 */
object GurujiQuestionBank {
    const val TOTAL_MASTERLIST_COUNT = 434

    val sections: List<MasterlistSection> = listOf(
        MasterlistSection(
            1, "Marriage, Life Partner & Relationship", 84, QuestionDomain.MARRIAGE, "D1 + D9 + DK + UL (No Chandra Lagna)",
            listOf(
                "Kya meri love marriage hogi, arranged marriage hogi, ya love-cum-arranged marriage ke chances zyada hain?",
                "Meri future wife ka overall nature kaisa ho sakta hai?",
                "Woh emotionally expressive hogi ya apni feelings kam express karegi?",
                "Kya woh caring, loyal, patient aur understanding nature ki ho sakti hai?",
                "Uska temperament calm hoga ya short-tempered?",
                "Uski communication style kaisi ho sakti hai — introvert, ambivert ya extrovert?",
                "Future wife ki approximate height, build, smile aur grooming habits kaisi ho sakti hain?",
                "Uska educational background aur career field kis taraf ho sakta hai?",
                "Uski family ka social, educational aur financial background kaisa ho sakta hai?",
                "Humari pehli mulaqat kis situation mein ho sakti hai — studies, workplace, friends ya online?",
                "Kya relationship mein family approval milne mein difficulty aa sakti hai?",
                "Humare married life ka overall emotional environment aur romance kaisa rahega?",
                "Uski love language kya ho sakti hai aur kya hum ek doosre ke best friend ban sakenge?",
                "Kya wife meri family ke saath adjust kar payegi aur in-laws ke saath bond kaisa hoga?",
                "Meri shaadi ki approximate age range aur supportive dasha window kya ho sakti hai?",
                "Kya shaadi mein delay ke indications hain, aur unke possible reasons kya hain?",
                "Shaadi ke baad meri career growth, wealth aur assets par kya impact ho sakta hai?",
                "Future spouse ke nature ko D1, D9, Darakaraka aur Upapada Lagna se cross-check karke bataiye."
            )
        ),
        MasterlistSection(
            2, "Career, Job, Profession & Education", 42, QuestionDomain.CAREER, "D1 + D10 + D24 + MD/AD/PD",
            listOf(
                "Meri life ka overall career direction kis field ki taraf ja sakta hai?",
                "Kya government job ke chances hain ya private sector zyada suitable ho sakta hai?",
                "Kya IT, software, data, AI ya computer-related field mein growth ho sakti hai?",
                "Kya finance, banking, law, healthcare ya management mere liye better hain?",
                "Kya career mein early stability milegi ya struggle ke baad growth hogi?",
                "Meri first job ya major breakthrough kis broad window mein mil sakta hai?",
                "Kya competitive exams clear karne ke supportive indications hain?",
                "Kya higher education ya foreign university se PG karne ke chances hain?",
                "Kya mujhe career ke liye hometown chhodna pad sakta hai?",
                "Kya job ke saath side income ya freelance work kar sakta hoon?",
                "Kya long-term mein leadership, management ya senior executive role mil sakta hai?"
            )
        ),
        MasterlistSection(
            3, "Business, Entrepreneurship & Independent Work", 27, QuestionDomain.BUSINESS, "D1 (7H/10H/11H) + D10 + D2",
            listOf(
                "Kya meri kundali mein business karne ke supportive indications hain?",
                "Kya job ke mukable business mere liye zyada suitable ho sakta hai?",
                "Kya main solo business karunga ya partnership mein?",
                "Kis type ka business mere skills aur chart indicators se better align ho sakta hai?",
                "Kya technology, online services ya digital business ka scope ho sakta hai?",
                "Kya business ko profitable hone mein kitna samay lag sakta hai?",
                "Kya business partnership mein trust aur profit-sharing issues aa sakte hain?",
                "Kya business mein foreign customers ya export/import ka role ho sakta hai?"
            )
        ),
        MasterlistSection(
            4, "Money, Wealth, Income & Savings", 29, QuestionDomain.WEALTH, "D1 (2H/11H/5H/9H) + D2 Hora",
            listOf(
                "Meri life ka overall financial status kaisa develop ho sakta hai?",
                "Kya main financially comfortable, affluent ya wealthy lifestyle achieve kar sakta hoon?",
                "Kya meri wealth mainly salary, business, investments, property ya multiple sources se banegi?",
                "Meri earning capacity ka strongest phase kis age range mein ho sakta hai?",
                "Kya main apne dam par wealth create karunga ya family support bhi important hoga?",
                "Kya savings habit strong rahegi ya income ke saath expenses bhi badhenge?",
                "Kya meri wealth mein marriage ke baad improvement ke indications hain?",
                "Kya D1 aur D2 Hora ke wealth indicators ek doosre ko confirm karte hain?"
            )
        ),
        MasterlistSection(
            5, "Investments, Debt, Losses & Financial Risk", 21, QuestionDomain.INVESTMENT_RISK, "D1 (6H/8H/12H) + D2",
            listOf(
                "Kya life mein loan lene ki situation aa sakti hai, aur repay capacity kaisi rahegi?",
                "Kya partnership ya lending ke kaaran paisa atakne ka risk ho sakta hai?",
                "Kya impulsive investment decisions se nuksan ho sakta hai?",
                "Kya long-term diversified investing mere temperament ke liye zyada suitable hai?",
                "Kya trading aur short-term speculation mere liye risky ho sakte hain?",
                "Kya wealth ko preserve karne ki ability earning capacity jitni strong hogi?"
            )
        ),
        MasterlistSection(
            6, "House, Home, Residence & Living Environment", 20, QuestionDomain.HOME, "D1 (4H) + D4 Chaturthamsa",
            listOf(
                "Kya main apna khud ka ghar kharid paunga ya banwa paunga?",
                "First independent house lene ki approximate age window kya ho sakti hai?",
                "Kya pehla ghar hometown mein hoga ya career city mein?",
                "Kya married life ke baad separate home establish karne ke chances hain?",
                "Kya ghar ka environment peaceful aur family-friendly rahega?",
                "Kya D4 chart property, residence aur fixed assets ke indications ko support karta hai?"
            )
        ),
        MasterlistSection(
            7, "Property, Land & Real Estate", 16, QuestionDomain.PROPERTY, "D1 (4H/4L) + Mars/Saturn + D4",
            listOf(
                "Kya meri life mein land ya real estate assets accumulate karne ke chances hain?",
                "Kya mujhe ancestral property ka share mil sakta hai ya sab self-earned hoga?",
                "Kya property investment se rental income generate ho sakti hai?",
                "Kya property purchase ya inheritance mein documentation issues ka risk hai?",
                "Kya future mein ek se zyada plots ya commercial properties own kar sakta hoon?"
            )
        ),
        MasterlistSection(
            8, "Vehicles, Luxury & Lifestyle", 15, QuestionDomain.VEHICLES, "D1 (4H/Venus/11H/12H) + D2/D4",
            listOf(
                "Kya main apni first car kis broad age range mein afford kar sakta hoon?",
                "Kya life mein multiple ya premium vehicles own karne ke chances hain?",
                "Kya meri lifestyle simple, balanced ya luxury-oriented ho sakti hai?",
                "Kya main luxury aur comfort ke saath savings aur investments maintain kar paunga?"
            )
        ),
        MasterlistSection(
            9, "Travel, Relocation & Life Away From Hometown", 16, QuestionDomain.TRAVEL_RELOCATION, "D1 (3H/4H/9H/12H) + D4",
            listOf(
                "Kya mujhe education ya career ke liye hometown chhodna pad sakta hai?",
                "Kya main apne birth city se long-term doosre city mein settle ho sakta hoon?",
                "Kya marriage ke baad spouse ke hometown ya career city mein shift hona pad sakta hai?",
                "Kya relocation temporary hoga ya multiple shifts ke indications hain?"
            )
        ),
        MasterlistSection(
            10, "Foreign Travel, Abroad Career & Settlement", 17, QuestionDomain.FOREIGN, "D1 (9H/12H/4H) + D4 + D10",
            listOf(
                "Kya meri kundali mein foreign travel ke supportive indications hain?",
                "Kya main higher studies ya job ke liye abroad ja sakta hoon?",
                "Kya permanent foreign settlement ke indications hain, ya India se connection stronger rahega?",
                "Kya international company ke saath India se remote kaam karne ka scope hai?",
                "Kya visa ya admission process mein delays aa sakte hain?"
            )
        ),
        MasterlistSection(
            11, "Children, Progeny & Parenting", 20, QuestionDomain.CHILDREN, "D1 (5H/Jupiter) + D7 Saptamsha",
            listOf(
                "Kya meri life mein children ke yog hain, aur D1/D7 se kaise cross-check hote hain?",
                "Children ke liye favourable broad timing window kaise assess ki ja sakti hai?",
                "Mera apne children ke saath emotional bond aur parenting style kaisa ho sakta hai?",
                "Kya children ke education aur upbringing mein hometown se bahar ya abroad jaane ke themes hain?"
            )
        ),
        MasterlistSection(
            12, "Health, Fitness, Injury & Recovery", 18, QuestionDomain.HEALTH, "D1 (1H/6H/8H/12H) + D30 Caution",
            listOf(
                "Meri overall vitality aur physical stamina ko chart mein broad roop se kaise dekhein?",
                "Kya stress ka physical health, sleep aur concentration par impact ho sakta hai?",
                "Kya digestion, routine fitness aur recovery discipline mere liye extra important rahegi?",
                "Kya work/study pressure ke dauran burnout se bachne ke liye habits suggest kar sakte hain?"
            )
        ),
        MasterlistSection(
            13, "Longevity, Ageing & End-of-Life Planning", 10, QuestionDomain.LONGEVITY, "Ethical Framework + 1H/8H Limits",
            listOf(
                "Kya astrology se exact death date ya age batana possible hai, aur iski limitations kya hain?",
                "Ageing ke saath active, secure aur independent lifestyle ke liye kya practical focus rakhein?",
                "Retirement ke baad financial aur healthcare planning ko kaise balance karein?"
            )
        ),
        MasterlistSection(
            14, "Parents, Siblings & Family Responsibilities", 16, QuestionDomain.FAMILY, "D1 (2H/3H/4H/9H) + D12",
            listOf(
                "Mere parents ke saath long-term emotional relationship aur responsibilities kaisi rahengi?",
                "Kya siblings ke saath bond supportive rahega ya disagreements aa sakte hain?",
                "Kya marriage ke baad parents aur spouse ke beech healthy boundaries maintain kar paunga?",
                "Kya ancestral home ya family decisions mein meri role time ke saath badhegi?"
            )
        ),
        MasterlistSection(
            15, "Friends, Social Circle & Reputation", 15, QuestionDomain.SOCIAL, "D1 (3H/7H/10H/11H)",
            listOf(
                "Mera social circle small aur close-knit hoga ya large network hoga?",
                "Kya networking aur mentors career opportunities create kar sakti hain?",
                "Kya public image positive aur respected ho sakti hai — ya misunderstandings ka risk hai?",
                "Kya online platforms par recognition paa sakta hoon?"
            )
        ),
        MasterlistSection(
            16, "Spirituality, Beliefs & Personal Growth", 14, QuestionDomain.SPIRITUALITY, "D1 (9H/12H/5H/8H) + D9",
            listOf(
                "Kya meri life mein spirituality, philosophy ya self-inquiry ka interest develop ho sakta hai?",
                "Kya meditation, mantra ya yoga mujhe emotional stability de sakti hai?",
                "Kya life mein kisi mentor, teacher ya guru ka important role ho sakta hai?",
                "Kya main apni ambitions aur inner peace ke beech balance rakh paunga?"
            )
        ),
        MasterlistSection(
            17, "Major Life Events, Turning Points & Overall Pattern", 14, QuestionDomain.TURNING_POINTS, "D1/D9/D10 + MD/AD/PD + Gochar",
            listOf(
                "Meri life ke major turning points kis broad age range mein aa sakte hain?",
                "Kya 30 ke baad life zyada stable feel ho sakti hai?",
                "Kya difficult periods ke baad recovery aur growth ke patterns dikhte hain?",
                "Chart ke supportive aur challenging dono sides explain karke mera realistic outlook batayein."
            )
        ),
        MasterlistSection(
            18, "Legal Matters, Disputes & Public Responsibilities", 9, QuestionDomain.LEGAL, "D1 (6H/7H/8H/10H)",
            listOf(
                "Kya life mein legal documentation ya contract-related matters par extra dhyan dena hoga?",
                "Kya property, partnership ya inheritance se related dispute ka risk ho sakta hai?",
                "Kya leadership ke saath public accountability badh sakti hai?"
            )
        ),
        MasterlistSection(
            19, "Creativity, Hobbies, Skills & Personal Interests", 10, QuestionDomain.CREATIVITY, "D1 (3H/5H/10H/11H)",
            listOf(
                "Kya mujhme writing, speaking, music, art, design ya performance ka creative talent hai?",
                "Kya hobbies future mein profession ya side income ban sakti hain?",
                "Kya technology aur creative skills ko combine karke unique work kar sakta hoon?"
            )
        ),
        MasterlistSection(
            20, "Astrological Methodology & Chart Verification", 21, QuestionDomain.METHODOLOGY, "Lahiri + Whole-Sign + Jaimini Audit",
            listOf(
                "Kya meri chart calculation sidereal Lahiri ayanamsha aur whole-sign Parashari par consistent hai?",
                "Kya birth time 1–2 minute change hone par kaun se divisional charts shift ho sakte hain?",
                "Kya Atmakaraka, Darakaraka, Upapada Lagna aur Arudha indicators verify kiye gaye hain?",
                "Meri reading mein chart facts, classical rules, interpretation aur uncertainty alag-alag batayein."
            )
        )
    )
}
