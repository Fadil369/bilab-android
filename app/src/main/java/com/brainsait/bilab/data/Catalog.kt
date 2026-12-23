package com.brainsait.bilab.data

/**
 * Static, bilingual catalog for the B.I.Lab app.
 * Content mirrors the 10 program pages published at fadil369.github.io/bilab/programs.
 */
object Catalog {

    val tracks: List<Track> = listOf(
        Track("iot", Localized("IoT", "إنترنت الأشياء"), "#2E6BE6"),
        Track("embedded", Localized("Embedded", "إلكترونيات مدمجة"), "#2DBFA8"),
        Track("mobile", Localized("Mobile", "جوال"), "#8B5CF6"),
        Track("ai", Localized("AI", "ذكاء اصطناعي"), "#5EEAD4"),
        Track("data", Localized("Data", "بيانات"), "#ECC232"),
        Track("security", Localized("Security", "أمن"), "#FF6B01"),
        Track("robotics", Localized("Robotics", "روبوتات"), "#3DDC84"),
        Track("executive", Localized("Executive", "تنفيذي"), "#F472B6")
    )

    val badges: List<BadgeDef> = listOf(
        BadgeDef("maker", Localized("Maker", "صانع"), 0, "#8C96B0"),
        BadgeDef("builder", Localized("Builder", "باني"), 400, "#6793AC"),
        BadgeDef("clinical", Localized("Clinical Builder", "باني سريري"), 1000, "#3D6FE0"),
        BadgeDef("lead", Localized("Lead", "قائد"), 1800, "#ECC232"),
        BadgeDef("fellow", Localized("Fellow", "زميل"), 2800, "#FF6B01")
    )

    val challenges: List<Challenge> = listOf(
        Challenge(
            id = "bedsense",
            trackId = "iot",
            title = Localized("BedSense: Arduino Bed-Care Monitor", "بيد سينس: مراقبة السرير بالأردوينو"),
            summary = Localized(
                "Build a bed-care monitor: presence sensing, vitals gateway, and nurse-call alerts on Arduino.",
                "ابنِ مراقب رعاية سرير: استشعار الحضور، بوابة للعلامات الحيوية، وتنبيه الممرض عبر أردوينو."
            ),
            detail = Localized(
                "Design and assemble an Arduino-based bedside unit that detects patient presence, relays pulse-oximetry readings, and raises nurse-call alerts over Wi-Fi — with fail-safe behaviour when the link drops.",
                "صمّم وركّب وحدة سرير قائمة على أردوينو تكتشف حضور المريض، وتمرّر قراءات تأكسج النبض، وتطلق تنبيهات نداء الممرض عبر الواي فاي — مع سلوك آمن عند انقطاع الاتصال."
            ),
            outcomes = listOf(
                Localized("Wire and debounce presence and vitals sensors", "توصيل وتثبيت مستشعرات الحضور والعلامات الحيوية"),
                Localized("Stream readings to a local gateway with retry", "بث القراءات إلى بوابة محلية مع إعادة المحاولة"),
                Localized("Trigger and acknowledge nurse-call alerts", "إطلاق تنبيهات نداء الممرض وتأكيد استلامها")
            ),
            weeks = 6,
            xp = 300
        ),
        Challenge(
            id = "clinical-edge",
            trackId = "embedded",
            title = Localized("Clinical Edge: Raspberry Pi Embedded Linux", "الحافة السريرية: لينكس المدمج على Raspberry Pi"),
            summary = Localized(
                "Hardened embedded Linux at the bedside: services, watchdogs, OTA updates, and offline-first storage.",
                "لينكس مدمج متين بجانب السرير: خدمات، مراقب استقرار، تحديثات OTA، وتخزين يعمل دون اتصال أولًا."
            ),
            detail = Localized(
                "Turn a Raspberry Pi into a clinical edge node: systemd services, a hardware watchdog, signed over-the-air updates, and a local store that keeps working when the network does not.",
                "حوّل Raspberry Pi إلى عقدة حافة سريرية: خدمات systemd، مراقب عتادي للاستقرار، تحديثات OTA موقّعة، ومخزن محلي يعمل حين لا تعمل الشبكة."
            ),
            outcomes = listOf(
                Localized("Package a service with restart and watchdog policies", "تغليف خدمة بسياسات إعادة تشغيل ومراقبة"),
                Localized("Ship a signed OTA update channel", "تشغيل قناة تحديثات OTA موقّعة"),
                Localized("Keep the last known vitals locally", "الاحتفاظ بآخر قراءات حيوية محليًا")
            ),
            weeks = 8,
            xp = 350
        ),
        Challenge(
            id = "android-clinicians",
            trackId = "mobile",
            title = Localized("Android for Clinicians: Doctor & Patient Apps", "أندرويد للممارسين: تطبيقات الأطباء والمرضى"),
            summary = Localized(
                "Ship integrated Android apps for doctors and patients, with secure sessions and offline charts.",
                "أطلق تطبيقات أندرويد مدمجة للأطباء والمرضى بجلسات آمنة وسجلات تعمل دون اتصال."
            ),
            detail = Localized(
                "Build a paired doctor and patient experience on Android: authenticated sessions, offline-first clinical notes, and a shared timeline that stays consistent when devices reconnect.",
                "ابنِ تجربة متكاملة للطبيب والمريض على أندرويد: جلسات موثّقة، ملاحظات سريرية تعمل دون اتصال، وخط زمني مشترك يبقى متسقًا عند عودة الاتصال."
            ),
            outcomes = listOf(
                Localized("Design a role-aware navigation shell", "تصميم هيكل تنقل يدرك الدور"),
                Localized("Store clinical notes offline and sync safely", "تخزين الملاحظات السريرية دون اتصال ومزامنتها بأمان"),
                Localized("Add accessible bilingual UI with RTL support", "إضافة واجهة ثنائية اللغة سهلة الوصول تدعم RTL")
            ),
            weeks = 7,
            xp = 300
        ),
        Challenge(
            id = "voice-front-desk",
            trackId = "ai",
            title = Localized("Smart Arabic Voice Front Desk", "استقبال صوتي عربي ذكي"),
            summary = Localized(
                "An Arabic voice receptionist for busy waiting rooms: triage, booking, and escalation to humans.",
                "موظف استقبال صوتي عربي لقاعات انتظار مزدحمة: فرز، حجز مواعيد، وتحويل للإنسان عند الحاجة."
            ),
            detail = Localized(
                "Prototype an Arabic-speaking front desk agent that greets callers, triages intent, books appointments, and hands off to a human with a clean summary — designed for noisy waiting rooms.",
                "طوّر نموذجًا لموظف استقبال ناطق بالعربية يستقبل المتصلين، ويفرز النية، ويحجز المواعيد، ويحوّل للإنسان مع ملخص واضح — مصمم لقاعات انتظار صاخبة."
            ),
            outcomes = listOf(
                Localized("Handle dialect variation in greetings and intents", "التعامل مع تنوع اللهجات في التحية والنوايا"),
                Localized("Book, reschedule, and confirm appointments", "حجز المواعيد وإعادة جدولتها وتأكيدها"),
                Localized("Escalate to a human with context", "التحويل إلى موظف بشري مع سياق المحادثة")
            ),
            weeks = 6,
            xp = 300
        ),
        Challenge(
            id = "bpr",
            trackId = "data",
            title = Localized("BPR Provider Registry Engineering", "هندسة سجل مقدمي الرعاية BPR"),
            summary = Localized(
                "Engineer a signed provider registry: Ed25519 credentials, hash-chained audit, FHIR R4 endpoints.",
                "هندس سجل مقدم رعاية موقّعًا: شهادات Ed25519، تدقيق بسلسلة تجزئة، وواجهات FHIR R4."
            ),
            detail = Localized(
                "Model a provider registry that can prove itself: Ed25519-signed credentials, an append-only hash-chained audit log, and FHIR R4 endpoints that downstream systems can verify.",
                "ابنِ سجل مقدمي رعاية قابلًا للإثبات: شهادات موقّعة بـ Ed25519، وسجل تدقيق بسلسلة تجزئة للإضافة فقط، وواجهات FHIR R4 يمكن للأنظمة الأخرى التحقق منها."
            ),
            outcomes = listOf(
                Localized("Issue and verify signed provider credentials", "إصدار شهادات مقدمي رعاية موقّعة والتحقق منها"),
                Localized("Write an append-only hash-chained audit", "كتابة سجل تدقيق بسلسلة تجزئة للإضافة فقط"),
                Localized("Expose FHIR R4 Practitioner endpoints", "نشر واجهات FHIR R4 للممارسين")
            ),
            weeks = 8,
            xp = 350
        ),
        Challenge(
            id = "health-ai",
            trackId = "ai",
            title = Localized("Health AI Engineering: FHIR & NPHIES", "هندسة الذكاء الصحي: FHIR وNPHIES"),
            summary = Localized(
                "Clinical AI over interoperable data: FHIR R4 pipelines and NPHIES rejection-letter tooling.",
                "ذكاء سريري فوق بيانات قابلة للتشغيل: مسارات FHIR R4 وأدوات رسائل رفض نفيس."
            ),
            detail = Localized(
                "Build a clinical AI feature that runs on interoperable data: ingest FHIR R4 resources, generate explainable outputs, and turn NPHIES rejection codes into actionable fixes.",
                "ابنِ ميزة ذكاء سريري تعمل على بيانات قابلة للتشغيل: استقبل موارد FHIR R4، وأنتج مخرجات قابلة للتفسير، وحوّل رموز رفض نفيس إلى إصلاحات عملية."
            ),
            outcomes = listOf(
                Localized("Ingest and validate FHIR R4 bundles", "استقبال حزم FHIR R4 والتحقق منها"),
                Localized("Produce explainable, auditable AI outputs", "إنتاج مخرجات ذكاء قابلة للتفسير والتدقيق"),
                Localized("Map NPHIES rejections to fixes", "ربط رفض نفيس بالإصلاحات المناسبة")
            ),
            weeks = 8,
            xp = 400
        ),
        Challenge(
            id = "arabic-nlp",
            trackId = "ai",
            title = Localized("Arabic Clinical NLP & Medical LLM", "المعالجة اللغوية السريرية العربية وLLM الطبي"),
            summary = Localized(
                "Arabic clinical NLP: dialect-aware intake, entity extraction, and guarded medical LLM use.",
                "معالجة سريرية عربية تراعي اللهجة: استقبال، استخراج كيانات، واستخدام محروس للنماذج الطبية."
            ),
            detail = Localized(
                "Work with real Arabic clinical text: normalize dialects, extract symptoms and medications, and wrap a medical LLM with guardrails, citations, and a human-review step.",
                "اعمل على نصوص سريرية عربية حقيقية: وحّد اللهجات، واستخرج الأعراض والأدوية، وغلّف نموذجًا طبيًا بضوابط ومراجع وخطوة مراجعة بشرية."
            ),
            outcomes = listOf(
                Localized("Extract symptoms, drugs, and dosages", "استخراج الأعراض والأدوية والجرعات"),
                Localized("Add guardrails and refusal behaviour", "إضافة ضوابط وسلوك رفض آمن"),
                Localized("Route uncertain output to human review", "تحويل المخرجات غير المؤكدة للمراجعة البشرية")
            ),
            weeks = 8,
            xp = 400
        ),
        Challenge(
            id = "pdpl",
            trackId = "security",
            title = Localized("PDPL Health Data Governance & Cybersecurity", "حوكمة بيانات الصحة PDPL والأمن السيبراني"),
            summary = Localized(
                "Govern health data under Saudi PDPL: consent, minimization, breach drills, and audit trails.",
                "حاكم بيانات الصحة وفق نظام حماية البيانات السعودي: موافقة، تقليل، تمرينات تسريب، ومسارات تدقيق."
            ),
            detail = Localized(
                "Run a health data protection review end to end: map data flows, apply minimization and consent, rehearse a breach response, and leave evidence an auditor can follow.",
                "نفّذ مراجعة كاملة لحماية بيانات الصحة: ارسم مسارات البيانات، وطبّق التقليل والموافقة، وتدرّب على الاستجابة للتسريب، واترك أدلة يمكن للمدقق تتبعها."
            ),
            outcomes = listOf(
                Localized("Map data flows and classify PHI", "رسم مسارات البيانات وتصنيف المعلومات الصحية"),
                Localized("Run a tabletop breach drill", "تنفيذ تمرين محاكاة لتسريب البيانات"),
                Localized("Produce an audit-ready evidence pack", "إنتاج حزمة أدلة جاهزة للتدقيق")
            ),
            weeks = 4,
            xp = 200
        ),
        Challenge(
            id = "robotics",
            trackId = "robotics",
            title = Localized("Clinical Robotics: Care Assistants", "الروبوتات السريرية: مساعدو الرعاية"),
            summary = Localized(
                "Care-assistant robots: navigation, telepresence, medication delivery, and ethical boundaries.",
                "روبوتات مساعدة في الرعاية: تنقل، حضور عن بُعد، توصيل أدوية، وحدود أخلاقية واضحة."
            ),
            detail = Localized(
                "Design a care-assistant robot workflow: safe indoor navigation, telepresence with a clinician, medication delivery confirmation, and explicit ethical limits.",
                "صمّم سير عمل روبوت مساعد في الرعاية: تنقل داخلي آمن، حضور عن بُعد مع طبيب، تأكيد توصيل الأدوية، وحدود أخلاقية صريحة."
            ),
            outcomes = listOf(
                Localized("Plan safe navigation and obstacle handling", "تخطيط تنقل آمن والتعامل مع العوائق"),
                Localized("Confirm medication delivery end to end", "تأكيد توصيل الدواء من البداية للنهاية"),
                Localized("Document ethical and safety limits", "توثيق الحدود الأخلاقية وحدود السلامة")
            ),
            weeks = 10,
            xp = 450
        ),
        Challenge(
            id = "transformation",
            trackId = "executive",
            title = Localized("Health Digital Transformation (Executive)", "التحول الرقمي الصحي (تنفيذي)"),
            summary = Localized(
                "Executive pathway: value case, change management, and roadmap for a hospital digital program.",
                "مسار تنفيذي: حالة القيمة، إدارة التغيير، وخارطة طريق لبرنامج رقمي في مستشفى."
            ),
            detail = Localized(
                "Build an executive-grade transformation plan: quantify the value case, sequence the roadmap, design change management, and define measures that prove impact.",
                "ابنِ خطة تحول بمستوى تنفيذي: قدّر حالة القيمة، ورتّب خارطة الطريق، وصمّم إدارة التغيير، وحدّد مؤشرات تثبت الأثر."
            ),
            outcomes = listOf(
                Localized("Quantify the value case in SAR", "تقدير حالة القيمة بالريال"),
                Localized("Sequence a 12-month roadmap", "ترتيب خارطة طريق لاثني عشر شهرًا"),
                Localized("Define adoption and impact measures", "تحديد مقاييس التبنّي والأثر")
            ),
            weeks = 4,
            xp = 250
        )
    )

    fun trackById(id: String): Track? = tracks.firstOrNull { it.id == id }

    fun challengeById(id: String): Challenge? = challenges.firstOrNull { it.id == id }

    fun totalXp(): Int = challenges.sumOf { it.xp }
}
