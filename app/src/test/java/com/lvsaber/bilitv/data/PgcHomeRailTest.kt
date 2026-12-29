package com.lvsaber.bilitv.data

import org.junit.Assert.*
import org.junit.Test

class PgcHomeRailTest {
    private fun season(id: Long) = PgcSeason(id, title = "$id", category = PgcCategory.JAPANESE_ANIME)

    @Test fun partialRankingAndUnevenRows() {
        val row = listOf(season(1), season(3), season(4))
        assertEquals(row, PgcHomeFeedPolicy.interleave(listOf(emptyList(), row)))
        assertEquals(listOf(1L, 2L, 3L, 4L), PgcHomeFeedPolicy.interleave(
            listOf(row, listOf(season(2), season(3)))
        ).map { it.seasonId })
    }

    @Test fun freshRankingSkipsFetchAndSurvivesFailedRefresh() {
        val key = "test:ranking"
        val items = listOf(PgcHomeFeedItem(season(1), 0L, ""))
        PgcHomeFeedCache.put(key, items, 0)
        fun refresh(now: Long) = PgcHomeFeedCache.refreshIfStale(
            key, { it.run() }, { error("offline") }, onComplete = { assertTrue(it.isFailure) }, nowMs = now
        )
        assertFalse(refresh(1))
        assertTrue(refresh(Long.MAX_VALUE))
        assertEquals(items, PgcHomeFeedCache.get(key, 2))
    }
}
