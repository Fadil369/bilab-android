package com.brainsait.bilab.data

object CoachEngine {

    fun greeting(lang: Lang, dialect: Dialect, name: String, hourOfDay: Int): String {
        val n = name.trim()
        val morning = hourOfDay in 4..11
        return when (lang) {
            Lang.EN -> {
                val who = if (n.isBlank()) "builder" else n
                if (morning) "Good morning, $who. Ready to ship something a hospital can trust?"
                else "Welcome back, $who. Ready to ship something a hospital can trust?"
            }
            Lang.AR -> {
                val who = if (n.isBlank()) defaultArName(dialect) else n
                when (dialect) {
                    Dialect.NAJDI -> if (morning)
                        "صباح الخير يا $who! جاهز نبني اليوم شي المستشفى يثق فيه؟"
                    else
                        "هلا فيك يا $who! جاهز نبني شي المستشفى يثق فيه؟"

                    Dialect.HIJAZI -> if (morning)
                        "صباح النور يا $who! جاهز نبني اليوم شي المستشفى يثق فيه؟"
                    else
                        "أهلين يا $who! جاهز نبني اليوم شي المستشفى يثق فيه؟"

                    Dialect.MSA -> if (morning)
                        "صباح الخير يا $who. هل أنت مستعد اليوم لبناء ما يثق به المستشفى؟"
                    else
                        "مساء الخير يا $who. هل أنت مستعد لبناء ما يثق به المستشفى؟"
                }
            }
        }
    }

    private fun defaultArName(d: Dialect): String = when (d) {
        Dialect.NAJDI, Dialect.HIJAZI -> "بطل"
        Dialect.MSA -> "أيها الباني"
    }

    private val enTips = listOf(
        "BedSense tip: keep the SpO2 cable away from the power lead — crosstalk reads as a fake desaturation.",
        "A registry is a product: version every provider record so audits can replay history.",
        "Voice front desk: design for noisy waiting rooms — a false wake-word accept costs more than a miss.",
        "FHIR first: if it doesn't serialize to R4, it doesn't ship to a hospital.",
        "Badges follow evidence: finish the challenge, capture the artefact, then claim the level."
    )

    private val msaTips = listOf(
        "نصيحة بيد سينس: أبعد كابل SpO2 عن كابل الطاقة؛ التداخل يُقرأ كهبوط مزيف.",
        "السجل منتج: رقّم كل سجل مقدم رعاية حتى يعيد التدقيق التاريخ كاملًا.",
        "استقبال الصوت: صمّم لقاعات انتظار صاخبة؛ قبول خاطئ لكلمة الاستيقاظ أغلى من فواتها.",
        "FHIR أولًا: ما لم يتسلسل إلى R4، فلا يدخل مستشفى.",
        "الشارات تتبع الدليل: أنجز التحدي، ووثّق المخرج، ثم اطلب المستوى."
    )

    private val najdiTips = listOf(
        "نصيحة بيد سينس: خلي كابل SpO2 بعيد عن كابل الكهرباء؛ التداخل يبين هبوط وهمي.",
        "السجل هو المنتج: رقّم كل سجل مقدم رعاية عشان التدقيق يعيد التاريخ.",
        "استقبال الصوت: صممه يسمع من الضجيج؛ غلط قبول كلمة الاستيقاظ أغلى من ما يفوتك.",
        "FHIR أول: إذا ما تسلسل R4، ما يدخل مستشفى.",
        "الشارات على الدليل: خلّص التحدي، وثّق المخرج، بعدين اطلب المستوى."
    )

    private val hijaziTips = listOf(
        "نصيحة بيد سينس: سوّي كابل SpO2 بعيد عن كابل الكهرباء؛ التداخل يطلّع هبوط وهمي.",
        "السجل هو المنتج: رقّمي كل سجل مقدم رعاية حتى التدقيق يعيد التاريخ.",
        "استقبال الصوت: صممه يشتغل وسط ضجيج الانتظار؛ غلط قبول كلمة الاستيقاظ أغلى من فقدانها.",
        "FHIR أول: إذا ما انسلسل R4، ما يدخل مستشفى.",
        "الشارات على الدليل: خلّصي التحدي، وثّقي المخرج، بعدين اطلبي المستوى."
    )

    fun tip(lang: Lang, dialect: Dialect, dayOfYear: Int): String {
        val pool = when (lang) {
            Lang.EN -> enTips
            Lang.AR -> when (dialect) {
                Dialect.NAJDI -> najdiTips
                Dialect.HIJAZI -> hijaziTips
                Dialect.MSA -> msaTips
            }
        }
        return pool[Math.floorMod(dayOfYear, pool.size)]
    }
}
