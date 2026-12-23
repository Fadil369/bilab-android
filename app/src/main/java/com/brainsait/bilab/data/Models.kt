package com.brainsait.bilab.data

enum class Lang(val code: String) { EN("en"), AR("ar") }

enum class Dialect { MSA, NAJDI, HIJAZI }

data class Localized(val en: String, val ar: String) {
    fun get(lang: Lang): String = if (lang == Lang.AR) ar else en
}

data class Track(
    val id: String,
    val name: Localized,
    val colorHex: String
)

data class Challenge(
    val id: String,
    val trackId: String,
    val title: Localized,
    val summary: Localized,
    val detail: Localized,
    val outcomes: List<Localized>,
    val weeks: Int,
    val xp: Int
)

data class BadgeDef(
    val id: String,
    val name: Localized,
    val xpNeeded: Int,
    val colorHex: String
)
