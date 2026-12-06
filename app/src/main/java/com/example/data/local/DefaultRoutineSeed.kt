package com.example.data.local

object DefaultRoutineSeed {

    private val ictNames = mapOf(
        1 to "সংখ্যা পদ্ধতির ইতিহাস",
        2 to "সংখ্যা রূপান্তর",
        3 to "দশমিকে রূপান্তর",
        4 to "রূপান্তর ও বাইনারি যোগ",
        5 to "বাইনারি বিয়োগ ও পরিপূরক",
        6 to "কোড, আসকি, ইউনিকোড",
        7 to "বুলিয়ান বীজগণিত",
        8 to "বুলিয়ান ফাংশন ও লজিক গেট",
        9 to "NAND গেট",
        10 to "NOR গেট ও সার্কিট",
        11 to "লজিক সরলীকরণ",
        12 to "হাফ ও ফুল অ্যাডার",
        13 to "ফুল অ্যাডার",
        14 to "ল্যাচ ও ফ্লিপফ্লপ",
        15 to "রেজিস্টার ও কাউন্টার",
        16 to "সৃজনশীল প্রশ্ন",
        17 to "ডেটা কমিউনিকেশন",
        18 to "ওয়্যারলেস মাধ্যম",
        19 to "তারযুক্ত মাধ্যম",
        20 to "নেটওয়ার্ক ডিভাইস",
        21 to "আইসিটি ও বাংলাদেশ",
        22 to "বায়োমেট্রিক্স ও জিন",
        23 to "প্রোগ্রামিং ভাষা",
        24 to "কম্পাইলার",
        25 to "অ্যালগরিদম ও ফ্লোচার্ট",
        26 to "অ্যালগরিদমের উদাহরণ",
        27 to "সি-প্রোগ্রামিং",
        28 to "অপারেটর",
        29 to "টারনারি ও কীওয়ার্ড",
        30 to "ইনপুট/আউটপুট",
        31 to "কন্ট্রোল স্টেটমেন্ট",
        32 to "সুইচ-কেস",
        33 to "লুপ",
        34 to "অ্যারে",
        35 to "অ্যারে (১ডি, ২ডি, ৩ডি)",
        36 to "স্ট্রিং",
        37 to "ফাংশন",
        38 to "চলকের ক্ষেত্র",
        39 to "ইন্টারনেট ও ওয়েব",
        40 to "ওয়েবসাইটের গঠন",
        41 to "এইচটিএমএল",
        42 to "বডি ট্যাগ",
        43 to "সিএসএস",
        44 to "হাইপারলিংক ও তালিকা",
        45 to "টেবিল ও ফর্ম",
        46 to "সিম্যান্টিক এলিমেন্ট",
        47 to "ডেটাবেজ",
        48 to "ডেটাবেজ সংরক্ষণ",
        49 to "টেবিল ও ফিল্ড",
        50 to "রিলেশনাল ডেটাবেজ",
        51 to "প্রাইমারি ও ফরেন কী",
        52 to "রিলেশন ও ERD",
        53 to "SQL",
        54 to "ডেটা নিরাপত্তা"
    )

    private val ictWeeks = listOf(
        listOf(21, 22, 17),
        listOf(18, 19, 20),
        listOf(1, 2, 3),
        listOf(39, 40, 41),
        listOf(23, 24, 25),
        listOf(42, 43, 44),
        listOf(4, 5, 6),
        listOf(26, 27, 28),
        listOf(45, 46, 47),
        listOf(7, 8, 9),
        listOf(29, 30, 31),
        listOf(48, 49, 50),
        listOf(10, 11, 12),
        listOf(32, 33, 34),
        listOf(51, 52, 53),
        listOf(13, 14, 15),
        listOf(35, 36, 37),
        listOf(38, 54, 16)
    )

    private val englishNames = mapOf(
        1 to "Education & Life (L-1)",
        2 to "Sentence structure",
        3 to "Education & Life (L-2)",
        4 to "Noun & Determiner",
        5 to "Education & Life (L-3)",
        6 to "Gap Filling (Article)",
        7 to "Education & Life (L-4)",
        8 to "Pronoun & classification",
        9 to "Art & Craft (L-1,2)",
        10 to "Pronoun reference",
        11 to "Art & Craft (L-3)",
        12 to "Adjective & Adverb; inversion",
        13 to "Art & Craft (L-4)",
        14 to "Degree of Comparison",
        15 to "Myths & Literature (L-1,3)",
        16 to "Preposition vs Conjunction",
        17 to "Myths & Literature (L-2,4)",
        18 to "Gap Filling (Prep.); Report",
        19 to "History (L-1)",
        20 to "Right form of verb",
        21 to "History (L-2)",
        22 to "Subject-Verb (Part-1)",
        23 to "Human Rights (L-4)",
        24 to "Subject-Verb (Part-2)",
        25 to "Human Rights (L-5)",
        26 to "Phrase vs Clause",
        27 to "Dreams (L-1)",
        28 to "Sentence Transformation 1",
        29 to "Youthful Achievers (L-1,2)",
        30 to "Sentence Transformation 2",
        31 to "Youthful Achievers (L-3)",
        32 to "Modifier (Part-1)",
        33 to "Relationships (L-1)",
        34 to "Modifier (Part-2)",
        35 to "Relationships (L-3)",
        36 to "Connector (Part-1)",
        37 to "Relationships (L-4)",
        38 to "Connector (Part-2)",
        39 to "Adolescence (L-1)",
        40 to "Completing sentence (phrases)",
        41 to "Adolescence (L-2)",
        42 to "Completing sentence (no clues)",
        43 to "Adolescence (L-3)",
        44 to "Transformation (other 5)",
        45 to "Adolescence (L-4); Lifestyle (L-2)",
        46 to "Punctuation & Capitalization",
        47 to "Lifestyle (L-3)",
        48 to "Voice change",
        49 to "Lifestyle (L-4,5)",
        50 to "Narrative Style (Part-1)",
        51 to "Peace & Conflict (L-2,3)",
        52 to "Narrative Style (Part-2)",
        53 to "Environment & Nature (L-1,2)",
        54 to "Transformation (Aff. to Neg.)",
        55 to "Environment & Nature (L-3,4,5)",
        56 to "History (July Uprising); Synonym & Antonym"
    )

    private val hardEnglish = setOf(20, 22, 24, 28, 30, 36, 38, 44, 48, 50, 52, 54)
    private val easyEnglish = setOf(
        1, 3, 5, 7, 9, 11, 13, 15, 17, 19, 21, 23, 25, 27, 29,
        31, 33, 35, 37, 39, 41, 43, 45, 47, 49, 51, 53, 55, 56
    )

    private fun ictDifficulty(n: Int): Int = when {
        n == 1 -> 1
        n <= 6 -> 2
        n <= 15 -> 3
        n == 16 -> 2
        n <= 22 -> 1
        n <= 26 -> 2
        n <= 38 -> 3
        n <= 44 -> 1
        n == 45 -> 2
        n <= 49 -> 1
        n <= 53 -> 2
        else -> 1
    }

    private fun englishDifficulty(n: Int): Int = when {
        n in hardEnglish -> 3
        n in easyEnglish -> 1
        else -> 2
    }

    data class SeedTopic(val title: String, val difficulty: Int)
    data class SeedSubject(val name: String, val colorIndex: Int, val topics: List<SeedTopic>)
    data class SeedWeek(val title: String, val subjects: List<SeedSubject>)

    fun buildDefaultWeeks(): List<SeedWeek> {
        val weeks = mutableListOf<SeedWeek>()
        for (w in 1..18) {
            val ictTopics = ictWeeks[w - 1].map { n ->
                SeedTopic("ICT-$n · ${ictNames[n].orEmpty()}", ictDifficulty(n))
            }
            val engTopics = (0..2).map { k ->
                val n = 3 * w - 2 + k
                SeedTopic("E-$n · ${englishNames[n].orEmpty()}", englishDifficulty(n))
            }
            val banTopics = (0..2).map { k ->
                val n = 3 * w - 2 + k
                SeedTopic("বাংলা লেকচার $n", 0)
            }
            val hardCount = (ictTopics + engTopics).count { it.difficulty == 3 }
            val title = when {
                hardCount == 0 -> "🌱 হালকা সপ্তাহ"
                hardCount <= 1 -> "⚖️ সহজ-কঠিন মিশেল"
                else -> "🔥 চ্যালেঞ্জ সপ্তাহ"
            }
            weeks.add(
                SeedWeek(
                    title = title,
                    subjects = listOf(
                        SeedSubject("💻 আইসিটি", 0, ictTopics),
                        SeedSubject("✍️ ইংরেজি", 1, engTopics),
                        SeedSubject("📖 বাংলা", 2, banTopics)
                    )
                )
            )
        }

        weeks.add(
            SeedWeek(
                title = "🔁 রিভিশন সপ্তাহ",
                subjects = listOf(
                    SeedSubject(
                        "💻 আইসিটি",
                        0,
                        listOf(
                            SeedTopic("রিভিশন: লজিক গেট ও সি-প্রোগ্রামিং", 3),
                            SeedTopic("রিভিশন: ডেটাবেজ ও SQL", 2)
                        )
                    ),
                    SeedSubject(
                        "✍️ ইংরেজি",
                        1,
                        listOf(
                            SeedTopic("E-55 · ${englishNames[55]}", 1),
                            SeedTopic("Lecture-56 · ${englishNames[56]}", 1)
                        )
                    ),
                    SeedSubject(
                        "📖 বাংলা",
                        2,
                        listOf(SeedTopic("বাংলার বাকি লেকচার ও রিভিশন", 0))
                    )
                )
            )
        )

        weeks.add(
            SeedWeek(
                title = "🏁 ফাইনাল রিভিশন ও মডেল টেস্ট",
                subjects = listOf(
                    SeedSubject(
                        "💻 আইসিটি",
                        0,
                        listOf(SeedTopic("সব অধ্যায়ের সৃজনশীল ও MCQ প্র্যাকটিস", 2))
                    ),
                    SeedSubject(
                        "✍️ ইংরেজি",
                        1,
                        listOf(SeedTopic("গ্রামার ও ট্রান্সফরমেশন ঝালাই", 2))
                    ),
                    SeedSubject(
                        "📖 বাংলা",
                        2,
                        listOf(SeedTopic("পূর্ণ রিভিশন", 0))
                    )
                )
            )
        )
        return weeks
    }

    fun buildDefaultRewards(): List<RewardEntity> = listOf(
        RewardEntity(orderIndex = 0, emoji = "☕", title = "১৫ মিনিট ব্রেক", cost = 30),
        RewardEntity(orderIndex = 1, emoji = "🎮", title = "৩০ মিনিট গেম/ভিডিও", cost = 80),
        RewardEntity(orderIndex = 2, emoji = "🍦", title = "পছন্দের খাবার", cost = 150),
        RewardEntity(orderIndex = 3, emoji = "🎁", title = "নিজের জন্য গিফট", cost = 400)
    )
}
