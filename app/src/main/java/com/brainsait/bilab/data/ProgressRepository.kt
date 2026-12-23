package com.brainsait.bilab.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class ProgressState(
    val completedIds: Set<String> = emptySet(),
    val xp: Int = 0,
    val name: String = "",
    val dialect: Dialect = Dialect.MSA,
    val badgeEarnedAt: Map<String, Long> = emptyMap()
) {
    fun isDone(id: String): Boolean = id in completedIds
}

/**
 * Single source of truth for learner progress. Persists to private SharedPreferences
 * as JSON; corrupt or partial data falls back to an empty state instead of crashing.
 */
class ProgressRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val lock = Any()

    private val _state = MutableStateFlow(load())
    val state: StateFlow<ProgressState> = _state.asStateFlow()

    /** Marks a challenge complete. Returns badges newly earned by this action. */
    fun complete(challengeId: String): List<BadgeDef> = synchronized(lock) {
        val cur = _state.value
        if (challengeId in cur.completedIds) return emptyList()
        val challenge = Catalog.challengeById(challengeId) ?: return emptyList()

        val newXp = cur.xp + challenge.xp
        val earned = BadgeLogic.newlyEarned(cur.xp, newXp)
        val stamps = cur.badgeEarnedAt.toMutableMap()
        val now = System.currentTimeMillis()
        earned.forEach { stamps[it.id] = now }

        val next = cur.copy(
            completedIds = cur.completedIds + challengeId,
            xp = newXp,
            badgeEarnedAt = stamps
        )
        _state.value = next
        persist(next)
        earned
    }

    fun setDialect(dialect: Dialect) = synchronized(lock) {
        val next = _state.value.copy(dialect = dialect)
        _state.value = next
        persist(next)
    }

    fun setName(name: String) = synchronized(lock) {
        val clean = name.trim().take(24)
        val next = _state.value.copy(name = clean)
        _state.value = next
        persist(next)
    }

    fun reset() = synchronized(lock) {
        val next = _state.value.copy(completedIds = emptySet(), xp = 0, badgeEarnedAt = emptyMap())
        _state.value = next
        persist(next)
    }

    private fun persist(s: ProgressState) {
        val badges = JSONObject()
        s.badgeEarnedAt.forEach { (k, v) -> badges.put(k, v) }
        val obj = JSONObject()
            .put("completed", JSONArray(s.completedIds.toList()))
            .put("name", s.name)
            .put("dialect", s.dialect.name)
            .put("badgeEarnedAt", badges)
        prefs.edit().putString(KEY_STATE, obj.toString()).apply()
    }

    private fun load(): ProgressState {
        val raw = prefs.getString(KEY_STATE, null) ?: return ProgressState()
        return runCatching {
            val obj = JSONObject(raw)

            val completed = mutableSetOf<String>()
            val arr = obj.optJSONArray("completed") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (Catalog.challengeById(id) != null) completed.add(id)
            }

            val dialect = runCatching { Dialect.valueOf(obj.optString("dialect", "MSA")) }
                .getOrDefault(Dialect.MSA)

            val stamps = mutableMapOf<String, Long>()
            obj.optJSONObject("badgeEarnedAt")?.let { b ->
                val keys = b.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    stamps[k] = b.optLong(k)
                }
            }

            // XP is derived from completed challenges so it can never drift out of sync.
            val xp = completed.sumOf { Catalog.challengeById(it)?.xp ?: 0 }

            ProgressState(
                completedIds = completed,
                xp = xp,
                name = obj.optString("name", "").take(24),
                dialect = dialect,
                badgeEarnedAt = stamps
            )
        }.getOrElse { ProgressState() }
    }

    private companion object {
        const val PREFS = "bilab_state_v2"
        const val KEY_STATE = "state"
    }
}
