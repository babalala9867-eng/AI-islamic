package com.example.data

object ShamelaCatalog {
    val books: List<ShamelaBook> = listOf(
        // Qur'an & Tafsir
        ShamelaBook(
            id = "tafsir_ibn_kathir",
            arabicTitle = "تفسير القرآن العظيم (ابن كثير)",
            englishTitle = "Tafsir al-Qur'an al-Azim (Ibn Kathir)",
            authorArabic = "الحافظ ابن كثير",
            authorEnglish = "Al-Hafiz Ibn Kathir",
            deathHijri = "774 AH",
            category = ShamelaCategory.TAFSIR,
            summary = "Renowned classical commentary explaining the Qur'an through the Qur'an, authentic Hadith, and statements of the Companions.",
            samplePromptEn = "Explain Surah Al-Fatihah based on Tafsir Ibn Kathir.",
            samplePromptPs = "د تفسير ابن كثير پر بنسټ د سورة الفاتحې لنډ تفسير راته وليکه.",
            samplePromptAr = "اشرح سورة الفاتحة بإيجاز من تفسير ابن كثير."
        ),
        ShamelaBook(
            id = "tafsir_tabari",
            arabicTitle = "جامع البيان عن تأويل آي القرآن (الطبري)",
            englishTitle = "Tafsir al-Tabari (Jami' al-Bayan)",
            authorArabic = "الإمام محمد بن جرير الطبري",
            authorEnglish = "Imam al-Tabari",
            deathHijri = "310 AH",
            category = ShamelaCategory.TAFSIR,
            summary = "Foundational encyclopedic tafsir gathering narrated reports from the Salaf with linguistic analysis.",
            samplePromptEn = "Summarize Imam al-Tabari's interpretation of Ayat al-Kursi.",
            samplePromptPs = "د امام طبري د تفسير له مخې د آيت الکرسي معنا بيان کړه.",
            samplePromptAr = "لخص تفسير الإمام الطبري لآية الكرسي."
        ),
        ShamelaBook(
            id = "tafsir_qurtubi",
            arabicTitle = "الجامع لأحكام القرآن (القرطبي)",
            englishTitle = "Tafsir al-Qurtubi (Legal Exegesis)",
            authorArabic = "الإمام القرطبي",
            authorEnglish = "Imam al-Qurtubi",
            deathHijri = "671 AH",
            category = ShamelaCategory.TAFSIR,
            summary = "Classical commentary focused on juristic rulings derived from Qur'anic verses across the schools of fiqh.",
            samplePromptEn = "What rulings does al-Qurtubi derive from Surah Al-Baqarah 2:282?",
            samplePromptPs = "قرطبي د سورت البقرې له ۲۸۲ آيت څخه کوم فقهي احکام راوباسي؟",
            samplePromptAr = "ما الأحكام التي يستنبطها القرطبي من آية الدين؟"
        ),
        ShamelaBook(
            id = "tafsir_sadi",
            arabicTitle = "تيسير الكريم الرحمن (السعدي)",
            englishTitle = "Tafsir al-Sa'di",
            authorArabic = "الشيخ عبد الرحمن السعدي",
            authorEnglish = "Shaykh Abdur-Rahman al-Sa'di",
            deathHijri = "1376 AH",
            category = ShamelaCategory.TAFSIR,
            summary = "Clear, accessible contemporary classical commentary prized for spiritual guidance and concise clarity.",
            samplePromptEn = "Share key reflections from Tafsir al-Sa'di on Surah Al-Asr.",
            samplePromptPs = "د تفسير السعدي له مخې د سورة العصر مهمې فايدې راته وليکه.",
            samplePromptAr = "اذكر أبرز فوائد سورة العصر من تفسير السعدي."
        ),
        // Hadith
        ShamelaBook(
            id = "sahih_bukhari",
            arabicTitle = "صحيح البخاري (الجامع الصحيح)",
            englishTitle = "Sahih al-Bukhari",
            authorArabic = "الإمام محمد بن إسماعيل البخاري",
            authorEnglish = "Imam al-Bukhari",
            deathHijri = "256 AH",
            category = ShamelaCategory.HADITH,
            summary = "The most authentic collection of prophetic narrations, meticulously arranged by chapters of fiqh and faith.",
            samplePromptEn = "Cite the hadith on intentions (Innamal a'malu bin-niyyat) from Sahih al-Bukhari and explain its lessons.",
            samplePromptPs = "له صحيح البخاري څخه د نيت حديث او د هغه مهم درسونه بيان کړه.",
            samplePromptAr = "اذكر حديث «إنما الأعمال بالنيات» من صحيح البخاري وشرحه بإيجاز."
        ),
        ShamelaBook(
            id = "sahih_muslim",
            arabicTitle = "صحيح مسلم",
            englishTitle = "Sahih Muslim",
            authorArabic = "الإمام مسلم بن الحجاج",
            authorEnglish = "Imam Muslim ibn al-Hajjaj",
            deathHijri = "261 AH",
            category = ShamelaCategory.HADITH,
            summary = "Second of the two Sahihs, celebrated for meticulous chain organization and thematic clarity.",
            samplePromptEn = "Explain the Hadith of Jibril from Sahih Muslim on Islam, Iman, and Ihsan.",
            samplePromptPs = "له صحيح مسلم څخه د حضرت جبريل عليه السلام حديث (اسلام، ايمان، احسان) تشريح کړه.",
            samplePromptAr = "اشرح حديث جبريل في صحيح مسلم حول الإسلام والإيمان والإحسان."
        ),
        ShamelaBook(
            id = "sunan_abi_dawud",
            arabicTitle = "سنن أبي داود",
            englishTitle = "Sunan Abi Dawud",
            authorArabic = "الإمام أبو داود السجستاني",
            authorEnglish = "Imam Abu Dawud",
            deathHijri = "275 AH",
            category = ShamelaCategory.HADITH,
            summary = "Core Sunan collection specializing in legal narrations (Ahadith al-Ahkam) used across all madhhabs.",
            samplePromptEn = "Summarize the manners of seeking knowledge reported in Sunan Abi Dawud.",
            samplePromptPs = "په سنن أبي داود کې د علم د غوښتلو آداب څنګه بيان شوي؟",
            samplePromptAr = "لخص فضل طلب العلم وآدابه في سنن أبي داود."
        ),
        ShamelaBook(
            id = "jami_tirmidhi",
            arabicTitle = "جامع الترمذي (السنن)",
            englishTitle = "Jami' al-Tirmidhi",
            authorArabic = "الإمام أبو عيسى الترمذي",
            authorEnglish = "Imam al-Tirmidhi",
            deathHijri = "279 AH",
            category = ShamelaCategory.HADITH,
            summary = "Distinguished for grading every narration and summarizing the practice of the scholars alongside each hadith.",
            samplePromptEn = "What do the prophetic narrations on good character teach in Jami' al-Tirmidhi?",
            samplePromptPs = "په جامع الترمذي کې د ښو اخلاقو په اړه نبوي لارښوونې څه دي؟",
            samplePromptAr = "ما أبرز ما ورد في حسن الخلق في جامع الترمذي؟"
        ),
        ShamelaBook(
            id = "nawawi_40",
            arabicTitle = "الأربعون النووية",
            englishTitle = "Al-Nawawi's Forty Hadith",
            authorArabic = "الإمام يحيى بن شرف النووي",
            authorEnglish = "Imam al-Nawawi",
            deathHijri = "676 AH",
            category = ShamelaCategory.HADITH,
            summary = "Compact treasury of foundational prophetic principles encompassing Islamic creed, worship, and ethics.",
            samplePromptEn = "Explain Hadith #13 ('None of you truly believes until he loves for his brother...') from Al-Nawawi's 40.",
            samplePromptPs = "د اربعين نووي ديارلسم حديث (د ورور لپاره د خير خوښول) تشريح کړه.",
            samplePromptAr = "اشرح الحديث الثالث عشر من الأربعين النووية."
        ),
        ShamelaBook(
            id = "fath_al_bari",
            arabicTitle = "فتح الباري شرح صحيح البخاري",
            englishTitle = "Fath al-Bari",
            authorArabic = "الحافظ ابن حجر العسقلاني",
            authorEnglish = "Al-Hafiz Ibn Hajar al-Asqalani",
            deathHijri = "852 AH",
            category = ShamelaCategory.HADITH,
            summary = "Monumental commentary on Sahih al-Bukhari addressing transmission, language, fiqh, and spiritual lessons.",
            samplePromptEn = "Summarize Ibn Hajar's explanation of guarding the tongue in Fath al-Bari.",
            samplePromptPs = "په فتح الباري کې د ژبې د ساتنې په اړه د ابن حجر رحمه الله شرح څه ده؟",
            samplePromptAr = "لخص شرح ابن حجر في فتح الباري لحديث حفظ اللسان."
        ),
        // Fiqh
        ShamelaBook(
            id = "al_hidayah",
            arabicTitle = "الهداية في شرح بداية المبتدي",
            englishTitle = "Al-Hidayah (Hanafi Fiqh)",
            authorArabic = "الإمام برهان الدين المرغيناني",
            authorEnglish = "Imam al-Marghinani",
            deathHijri = "593 AH",
            category = ShamelaCategory.FIQH,
            summary = "Classic cornerstone manual of Hanafi jurisprudence presenting rulings with reasoned legal arguments.",
            samplePromptEn = "Explain the conditions and amount of Zakat al-Fitr in Hanafi fiqh according to Al-Hidayah.",
            samplePromptPs = "د الهداية پر بنسټ په حنفي فقه کې د صدقة الفطر اندازه او وخت بيان کړه.",
            samplePromptAr = "بين مقدار صدقة الفطر ووقتها في الفقه الحنفي من الهداية."
        ),
        ShamelaBook(
            id = "radd_al_muhtar",
            arabicTitle = "رد المحتار على الدر المختار (حاشية ابن عابدين)",
            englishTitle = "Radd al-Muhtar (Ibn Abidin)",
            authorArabic = "العلامة ابن عابدين",
            authorEnglish = "Allamah Ibn Abidin",
            deathHijri = "1252 AH",
            category = ShamelaCategory.FIQH,
            summary = "Authoritative encyclopedic reference for verified Hanafi fatwa and practical rulings.",
            samplePromptEn = "How does Radd al-Muhtar explain the conditions for joining or shortening prayers during travel?",
            samplePromptPs = "په رد المحتار کې د مسافر د لمانځه د قصر احکام څه ډول بيان شوي؟",
            samplePromptAr = "كيف يبين رد المحتار أحكام قصر الصلاة للمسافر؟"
        ),
        ShamelaBook(
            id = "al_majmu",
            arabicTitle = "المجموع شرح المهذب",
            englishTitle = "Al-Majmu' (Shafi'i Fiqh)",
            authorArabic = "الإمام النووي",
            authorEnglish = "Imam al-Nawawi",
            deathHijri = "676 AH",
            category = ShamelaCategory.FIQH,
            summary = "Comprehensive comparative work anchored in Shafi'i jurisprudence with rich evidence from Hadith and consensus.",
            samplePromptEn = "Outline the pillars of Wudu in Shafi'i fiqh from Al-Majmu'.",
            samplePromptPs = "د المجموع پر بنسټ په شافعي فقه کې د اودس فرائض څه دي؟",
            samplePromptAr = "اذكر فروض الوضوء في الفقه الشافعي من المجموع."
        ),
        ShamelaBook(
            id = "al_mughni",
            arabicTitle = "المغني (ابن قدامة)",
            englishTitle = "Al-Mughni (Comparative / Hanbali)",
            authorArabic = "الإمام ابن قدامة المقدسي",
            authorEnglish = "Imam Ibn Qudamah",
            deathHijri = "620 AH",
            category = ShamelaCategory.FIQH,
            summary = "Premier encyclopedia of comparative jurisprudence comparing all four Sunni schools with fairness and depth.",
            samplePromptEn = "Compare the four schools' view on reciting Al-Fatihah behind the Imam from Al-Mughni.",
            samplePromptPs = "د المغني پر بنسټ د امام تر شا د سورة الفاتحې د لوستلو په اړه د څلورو مذاهبو نظرونه پرتله کړه.",
            samplePromptAr = "قارن بين أقوال المذاهب في قراءة الفاتحة خلف الإمام من المغني."
        ),
        ShamelaBook(
            id = "al_muwatta",
            arabicTitle = "موطأ الإمام مالك",
            englishTitle = "Al-Muwatta (Imam Malik)",
            authorArabic = "الإمام مالك بن أنس",
            authorEnglish = "Imam Malik ibn Anas",
            deathHijri = "179 AH",
            category = ShamelaCategory.FIQH,
            summary = "Earliest major compilation of Hadith and Madinan legal practice forming the foundation of Maliki fiqh.",
            samplePromptEn = "Describe the rulings on Friday prayer preparation in Al-Muwatta.",
            samplePromptPs = "په موطأ امام مالک کې د جمعې د لمانځه د آدابو په اړه څه راغلي؟",
            samplePromptAr = "اذكر آداب صلاة الجمعة كما وردت في موطأ الإمام مالك."
        ),
        ShamelaBook(
            id = "bidayat_al_mujtahid",
            arabicTitle = "بداية المجتهد ونهاية المقتصد",
            englishTitle = "Bidayat al-Mujtahid (Ibn Rushd)",
            authorArabic = "الإمام ابن رشد الحفيد",
            authorEnglish = "Imam Ibn Rushd",
            deathHijri = "595 AH",
            category = ShamelaCategory.FIQH,
            summary = "Classic comparative fiqh text explaining the underlying causes of scholarly agreement and disagreement.",
            samplePromptEn = "Why do jurists differ on wiping over leather socks (mash 'ala al-khuffayn) per Bidayat al-Mujtahid?",
            samplePromptPs = "د بداية المجتهد له مخې پر موزو د مسحې په اړه د فقهاوو د اختلاف سبب څه دی؟",
            samplePromptAr = "ما سبب اختلاف الفقهاء في المسح على الخفين وفق بداية المجتهد؟"
        ),
        // Aqeedah
        ShamelaBook(
            id = "al_aqeedah_tahawiyyah",
            arabicTitle = "العقيدة الطحاوية",
            englishTitle = "Al-Aqeedah al-Tahawiyyah",
            authorArabic = "الإمام أبو جعفر الطحاوي",
            authorEnglish = "Imam al-Tahawi",
            deathHijri = "321 AH",
            category = ShamelaCategory.AQEEDAH,
            summary = "Widely embraced concise statement of classical Sunni creed agreed upon across centuries of scholarship.",
            samplePromptEn = "Explain the core beliefs about Divine Decree (Qadar) in Al-Aqeedah al-Tahawiyyah.",
            samplePromptPs = "د العقيدة الطحاوية پر بنسټ د تقدير په اړه د اهل سنت عقيده بيان کړه.",
            samplePromptAr = "اشرح مبحث القدر في العقيدة الطحاوية بإيجاز."
        ),
        ShamelaBook(
            id = "al_aqeedah_wasitiyyah",
            arabicTitle = "العقيدة الواسطية",
            englishTitle = "Al-Aqeedah al-Wasitiyyah",
            authorArabic = "شيخ الإسلام ابن تيمية",
            authorEnglish = "Ibn Taymiyyah",
            deathHijri = "728 AH",
            category = ShamelaCategory.AQEEDAH,
            summary = "Concise treatise outlining core tenets of creed with direct reliance on Qur'anic verses and Hadith.",
            samplePromptEn = "Summarize the balanced approach to the Names and Attributes of Allah in Al-Wasitiyyah.",
            samplePromptPs = "د العقيدة الواسطية پر بنسټ د الله تعالى د نومونو او صفتونو منځلارې عقيده بيان کړه.",
            samplePromptAr = "لخص منهج أهل السنة في الأسماء والصفات من العقيدة الواسطية."
        ),
        // Seerah & History
        ShamelaBook(
            id = "ar_raheeq_al_makhtum",
            arabicTitle = "الرحيق المختوم",
            englishTitle = "Al-Raheeq al-Makhtum (The Sealed Nectar)",
            authorArabic = "صفي الرحمن المباركفوري",
            authorEnglish = "Safi-ur-Rahman al-Mubarakpuri",
            deathHijri = "1427 AH",
            category = ShamelaCategory.SEERAH,
            summary = "Award-winning, accessible biography of Prophet Muhammad ﷺ detailing Makkah, Hijrah, and Madinah.",
            samplePromptEn = "Summarize the lessons from the Treaty of Hudaybiyyah in Al-Raheeq al-Makhtum.",
            samplePromptPs = "د الرحيق المختوم پر بنسټ د حديبيې له صلحې څخه مهم عبرتونه بيان کړه.",
            samplePromptAr = "لخص الدروس المستفادة من صلح الحديبية من الرحيق المختوم."
        ),
        ShamelaBook(
            id = "seerah_ibn_hisham",
            arabicTitle = "السيرة النبوية (ابن هشام)",
            englishTitle = "Al-Sirah al-Nabawiyyah (Ibn Hisham)",
            authorArabic = "عبد الملك بن هشام",
            authorEnglish = "Ibn Hisham",
            deathHijri = "218 AH",
            category = ShamelaCategory.SEERAH,
            summary = "Earliest surviving classical biography of the Prophet ﷺ based on Ibn Ishaq's foundational work.",
            samplePromptEn = "Narrate the brotherhood (Mu'akhah) established in Madinah from Sirat Ibn Hisham.",
            samplePromptPs = "په سيرة ابن هشام کې د مهاجرينو او انصارو ترمنځ ورورولي څنګه بيان شوې؟",
            samplePromptAr = "اشرح المؤاخاة بين المهاجرين والأنصار في سيرة ابن هشام."
        ),
        // Adhkar & Tazkiyah
        ShamelaBook(
            id = "riyad_as_salihin",
            arabicTitle = "رياض الصالحين",
            englishTitle = "Riyad as-Salihin",
            authorArabic = "الإمام النووي",
            authorEnglish = "Imam al-Nawawi",
            deathHijri = "676 AH",
            category = ShamelaCategory.ADHKAR,
            summary = "Beloved spiritual manual pairing Qur'anic verses and authentic Hadith on sincerity, patience, mercy, and character.",
            samplePromptEn = "Share authentic Hadith on patience (Sabr) and gratitude from Riyad as-Salihin.",
            samplePromptPs = "له رياض الصالحين څخه د صبر او شکر په اړه صحيح احاديث او نصيحت راته وليکه.",
            samplePromptAr = "اذكر أحاديث مختارة في الصبر والشكر من رياض الصالحين."
        ),
        ShamelaBook(
            id = "hisn_al_muslim",
            arabicTitle = "حصن المسلم (الأذكار)",
            englishTitle = "Hisn al-Muslim (Fortress of the Muslim)",
            authorArabic = "الشيخ سعيد بن علي القحطاني",
            authorEnglish = "Shaykh Sa'id al-Qahtani",
            deathHijri = "1440 AH",
            category = ShamelaCategory.ADHKAR,
            summary = "Authentic daily pocket compilation of morning, evening, prayer, travel, and sleep supplications.",
            samplePromptEn = "Provide authentic morning and evening adhkar with Arabic text and meaning from Hisn al-Muslim.",
            samplePromptPs = "له حصن المسلم څخه د سهار او ماښام مسنون اذکار له عربي متن او پښتو ژباړې سره راکړه.",
            samplePromptAr = "اذكر أهم أذكار الصباح والمساء من حصن المسلم."
        ),
        ShamelaBook(
            id = "al_adhkar_nawawi",
            arabicTitle = "الأذكار (الإمام النووي)",
            englishTitle = "Al-Adhkar (Imam al-Nawawi)",
            authorArabic = "الإمام النووي",
            authorEnglish = "Imam al-Nawawi",
            deathHijri = "676 AH",
            category = ShamelaCategory.ADHKAR,
            summary = "Authoritative classical encyclopedia on remembrance, prophetic supplications, and etiquette of du'a.",
            samplePromptEn = "Explain the etiquettes of making du'a from Imam al-Nawawi's Al-Adhkar.",
            samplePromptPs = "د امام نووي د الأذكار کتاب پر بنسټ د دعا آداب څه دي؟",
            samplePromptAr = "اذكر آداب الدعاء كما بينها الإمام النووي في كتاب الأذكار."
        ),
        // Usul al-Fiqh
        ShamelaBook(
            id = "ar_risalah_shafii",
            arabicTitle = "الرسالة (الإمام الشافعي)",
            englishTitle = "Al-Risalah (Imam al-Shafi'i)",
            authorArabic = "الإمام محمد بن إدريس الشافعي",
            authorEnglish = "Imam al-Shafi'i",
            deathHijri = "204 AH",
            category = ShamelaCategory.USUL,
            summary = "Pioneering founding text of Islamic legal theory (Usul al-Fiqh) codifying Qur'an, Sunnah, Ijma', and Qiyas.",
            samplePromptEn = "Explain the four primary sources of Islamic jurisprudence introduced in Al-Risalah.",
            samplePromptPs = "د امام شافعي د الرسالة پر بنسټ د اسلامي فقهې څلور اساسي سرچينې بيان کړه.",
            samplePromptAr = "اشرح مصادر التشريع الأساسية كما وردت في الرسالة للإمام الشافعي."
        ),
        ShamelaBook(
            id = "muwafaqat_shatibi",
            arabicTitle = "الموافقات في أصول الشريعة",
            englishTitle = "Al-Muwafaqat (Imam al-Shatibi)",
            authorArabic = "الإمام إبراهيم بن موسى الشاطبي",
            authorEnglish = "Imam al-Shatibi",
            deathHijri = "790 AH",
            category = ShamelaCategory.USUL,
            summary = "Masterpiece articulating the Higher Objectives of Shari'ah (Maqasid al-Shari'ah).",
            samplePromptEn = "Explain the five essential objectives (Maqasid al-Shari'ah) from Al-Muwafaqat.",
            samplePromptPs = "د امام شاطبي د الموافقات له مخې د شريعت پنځه لوی مقاصد بيان کړه.",
            samplePromptAr = "اشرح الكليات الخمس (مقاصد الشريعة) من كتاب الموافقات."
        )
    )

    fun byIds(ids: Collection<String>): List<ShamelaBook> {
        val set = ids.toSet()
        return books.filter { it.id in set }
    }

    fun search(query: String, category: ShamelaCategory): List<ShamelaBook> {
        val q = query.trim().lowercase()
        return books.filter { book ->
            val catMatch = category == ShamelaCategory.ALL || book.category == category
            val queryMatch = q.isEmpty() ||
                book.englishTitle.lowercase().contains(q) ||
                book.arabicTitle.lowercase().contains(q) ||
                book.authorEnglish.lowercase().contains(q) ||
                book.authorArabic.lowercase().contains(q) ||
                book.summary.lowercase().contains(q)
            catMatch && queryMatch
        }
    }
}
