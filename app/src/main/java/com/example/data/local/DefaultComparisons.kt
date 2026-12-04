package com.example.data.local

object DefaultComparisons {
    fun createInitialEntities(): List<ComparisonEntity> = listOf(
        ComparisonEntity(
            title = "الطقس والمناخ",
            category = "مناخ",
            conceptOneName = "الطقس",
            conceptOneTraits = listOf(
                "وصف حالة الجو في فترة قصيرة",
                "قصيرة المدى (يوم أو أيام)",
                "متغيرة باستمرار",
            ).encodeTraits(),
            conceptTwoName = "المناخ",
            conceptTwoTraits = listOf(
                "متوسط عناصر الجو لفترة طويلة",
                "طويلة المدى (فصول أو سنوات)",
                "دائم ومستقر نسبيًا",
            ).encodeTraits(),
            essentialDifference = "الطقس حالة جوية مؤقتة قصيرة المدى، بينما المناخ متوسط طويل المدى.",
            isCustom = false,
        ),
        ComparisonEntity(
            title = "نسيم البر ونسيم البحر",
            category = "مناخ",
            conceptOneName = "نسيم البحر",
            conceptOneTraits = listOf(
                "يحدث نهارًا بعد سطوع الشمس",
                "هواء بارد من البحر نحو اليابس",
                "اليابس أدفأ والبحر أبرد نسبيًا",
            ).encodeTraits(),
            conceptTwoName = "نسيم البر",
            conceptTwoTraits = listOf(
                "يحدث ليلًا بعد غروب الشمس",
                "هواء بارد من اليابس نحو البحر",
                "اليابس يبرد أسرع من الماء",
            ).encodeTraits(),
            essentialDifference = "نسيم البحر يهب نهارًا من البحر لليابس، ونسيم البر يهب ليلًا من اليابس للبحر.",
            isCustom = false,
        ),
        ComparisonEntity(
            title = "الموقع المركزي والهامشي",
            category = "موقع",
            conceptOneName = "الموقع المركزي",
            conceptOneTraits = listOf(
                "يتوسط محيطًا واسعًا من الدول أو الطرق",
                "يسهّل الاتصال والتبادل التجاري",
                "يرتبط بشبكات حركة متعددة",
            ).encodeTraits(),
            conceptTwoName = "الموقع الهامشي",
            conceptTwoTraits = listOf(
                "يقع على أطراف اليابس أو بعيدًا عن المحاور",
                "قد يقلل سرعة الاتصال المباشر",
                "يتميز أحيانًا بانعزال نسبي",
            ).encodeTraits(),
            essentialDifference = "الموقع المركزي يتوسط محيطه ويسهّل التواصل، بينما الهامشي يقع على الأطراف.",
            isCustom = false,
        ),
        ComparisonEntity(
            title = "نسيم الجبل ونسيم الوادي",
            category = "تضاريس",
            conceptOneName = "نسيم الوادي",
            conceptOneTraits = listOf(
                "يحدث نهارًا مع تسخين السفوح",
                "يصعد الهواء الدافئ لأعلى المنحدرات",
                "يرتبط بدفء الوادي نهارًا",
            ).encodeTraits(),
            conceptTwoName = "نسيم الجبل",
            conceptTwoTraits = listOf(
                "يحدث ليلًا مع تبريد القمم بسرعة",
                "يهبط الهواء البارد نحو الوادي",
                "يرتبط ببرودة القمم ليلًا",
            ).encodeTraits(),
            essentialDifference = "نسيم الوادي يصعد نهارًا على السفوح، ونسيم الجبل يهبط ليلًا نحو الوادي.",
            isCustom = false,
        ),
        ComparisonEntity(
            title = "التبخر والنتح",
            category = "مياه",
            conceptOneName = "التبخر",
            conceptOneTraits = listOf(
                "تحول الماء من سائل إلى بخار",
                "يحدث من المسطحات المائية والتربة",
                "يعتمد على حرارة الشمس والرياح",
            ).encodeTraits(),
            conceptTwoName = "النتح",
            conceptTwoTraits = listOf(
                "خروج الماء بخارًا من النبات",
                "يتم عبر ثغور أوراق النباتات",
                "يرتبط بالغطاء النباتي",
            ).encodeTraits(),
            essentialDifference = "التبخر يحدث من المسطحات المائية والتربة، بينما النتح يخرج من أوراق النباتات.",
            isCustom = false,
        ),
    )
}
