package com.brainsait.bilab.data

object BadgeLogic {

    fun current(xp: Int): BadgeDef =
        Catalog.badges.lastOrNull { xp >= it.xpNeeded } ?: Catalog.badges.first()

    fun next(xp: Int): BadgeDef? =
        Catalog.badges.firstOrNull { it.xpNeeded > xp }

    fun newlyEarned(previousXp: Int, newXp: Int): List<BadgeDef> =
        Catalog.badges.filter { it.xpNeeded > previousXp && it.xpNeeded <= newXp }

    /** 0..100 progress inside the current badge band; 100 when at the top of the ladder. */
    fun progressPercent(xp: Int): Int {
        val cur = current(xp)
        val next = next(xp) ?: return 100
        val span = next.xpNeeded - cur.xpNeeded
        if (span <= 0) return 100
        return (((xp - cur.xpNeeded) * 100) / span).coerceIn(0, 100)
    }
}
