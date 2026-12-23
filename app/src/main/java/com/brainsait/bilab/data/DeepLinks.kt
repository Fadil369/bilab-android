package com.brainsait.bilab.data

import java.net.URI
import java.net.URLDecoder

/** Destinations that a Telegram/Lark bot message, web router or QR code can open. */
sealed interface DeepLink {
    data object Coach : DeepLink
    data object Challenges : DeepLink
    data class Track(val trackId: String) : DeepLink
    data class Challenge(val id: String) : DeepLink
    data object Badges : DeepLink
    data object Profile : DeepLink
    data object Invalid : DeepLink
}

/**
 * Parses the two public link forms into app routes:
 *   bilab://open/challenge/bedsense
 *   https://fadil369.github.io/bilab/app/?to=challenge%2Fbedsense
 *   https://fadil369.github.io/bilab/app/badges
 * Everything is validated against [Catalog]; unknown targets return [DeepLink.Invalid]
 * instead of crashing or opening an empty screen.
 */
object DeepLinks {
    const val SCHEME = "bilab"
    const val HOST = "open"
    const val WEB_HOST = "fadil369.github.io"
    const val WEB_PREFIX = "/bilab/app"

    fun parse(raw: String?): DeepLink {
        val uri = runCatching { URI(raw?.trim().orEmpty()) }.getOrNull() ?: return DeepLink.Invalid
        val scheme = uri.scheme?.lowercase().orEmpty()
        val host = uri.host?.lowercase().orEmpty()
        val path = uri.path.orEmpty()

        val fromScheme = scheme == SCHEME && host == HOST
        val fromWeb = scheme == "https" && host == WEB_HOST &&
            (path == WEB_PREFIX || path.startsWith("$WEB_PREFIX/"))
        if (!fromScheme && !fromWeb) return DeepLink.Invalid

        val query = parseQuery(uri.rawQuery)
        val target = when {
            query["to"]?.isNotBlank() == true -> query.getValue("to")
            fromScheme -> path
            else -> path.removePrefix(WEB_PREFIX)
        }

        val segments = target.split('/')
            .map { decode(it).trim() }
            .filter { it.isNotEmpty() }

        return when (segments.firstOrNull()?.lowercase()) {
            null, "", "coach", "home" -> DeepLink.Coach
            "badges", "badge" -> DeepLink.Badges
            "profile", "settings" -> DeepLink.Profile
            "challenge", "program" -> {
                val id = segments.getOrNull(1)?.lowercase()
                if (id != null && Catalog.challengeById(id) != null) DeepLink.Challenge(id)
                else DeepLink.Invalid
            }
            "challenges", "programs" -> {
                val track = (query["track"] ?: segments.getOrNull(1))?.lowercase()
                if (track != null && Catalog.trackById(track) != null) DeepLink.Track(track)
                else DeepLink.Challenges
            }
            "track" -> {
                val track = segments.getOrNull(1)?.lowercase()
                if (track != null && Catalog.trackById(track) != null) DeepLink.Track(track)
                else DeepLink.Invalid
            }
            else -> DeepLink.Invalid
        }
    }

    private fun parseQuery(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split('&').mapNotNull { pair ->
            val i = pair.indexOf('=')
            if (i <= 0) null else decode(pair.substring(0, i)) to decode(pair.substring(i + 1))
        }.toMap()
    }

    private fun decode(value: String): String =
        runCatching { URLDecoder.decode(value, "UTF-8") }.getOrDefault(value)
}
