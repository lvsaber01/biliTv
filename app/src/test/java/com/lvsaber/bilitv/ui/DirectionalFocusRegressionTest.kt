package com.lvsaber.bilitv.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DirectionalFocusRegressionTest {
    @Test fun horizontalFocusCannotEscapeItsVideoRail() {
        assertEquals(true, shouldBlockHorizontalRailEscape(android.view.View.FOCUS_LEFT, targetInsideRail = false))
        assertEquals(true, shouldBlockHorizontalRailEscape(android.view.View.FOCUS_RIGHT, targetInsideRail = false))
        assertEquals(false, shouldBlockHorizontalRailEscape(android.view.View.FOCUS_RIGHT, targetInsideRail = true))
        assertEquals(false, shouldBlockHorizontalRailEscape(android.view.View.FOCUS_DOWN, targetInsideRail = false))
    }

    @Test fun pgcEpisodeGridPreservesRowsAndReturnsToTheCorrectSelector() {
        assertEquals(
            PgcDetailFocusTarget.Episode(6),
            PgcDetailFocusPolicy.episode(7, 24, 8, PgcFocusDirection.LEFT, 2, 3, 1, 2),
        )
        assertEquals(
            PgcDetailFocusTarget.Stay,
            PgcDetailFocusPolicy.episode(7, 24, 8, PgcFocusDirection.RIGHT, 2, 3, 1, 2),
        ) // Right edge cannot wrap into the next visual row.
        assertEquals(
            PgcDetailFocusTarget.Range(1),
            PgcDetailFocusPolicy.episode(2, 24, 8, PgcFocusDirection.UP, 2, 3, 1, 2),
        )
        assertEquals(
            PgcDetailFocusTarget.Season(2),
            PgcDetailFocusPolicy.episode(2, 24, 8, PgcFocusDirection.UP, 1, 3, 0, 2),
        )
        assertEquals(
            PgcDetailFocusTarget.Play,
            PgcDetailFocusPolicy.episode(2, 4, 8, PgcFocusDirection.UP, 1, 1, 0, 0),
        )
        assertEquals(
            PgcDetailFocusTarget.Stay,
            PgcDetailFocusPolicy.episode(3, 4, 2, PgcFocusDirection.DOWN, 1, 1, 0, 0),
        ) // Bottom edge remains within the selector.
    }

    @Test fun pgcSeasonAndRangeRowsHavePredictableParentChildRoutes() {
        assertEquals(PgcDetailFocusTarget.Season(1), PgcDetailFocusPolicy.range(0, 3, 2, 1, PgcFocusDirection.UP))
        assertEquals(PgcDetailFocusTarget.Episode(0), PgcDetailFocusPolicy.range(2, 3, 1, 0, PgcFocusDirection.DOWN))
        assertEquals(PgcDetailFocusTarget.Range(1), PgcDetailFocusPolicy.season(1, 3, 3, 1, PgcFocusDirection.DOWN))
        assertEquals(PgcDetailFocusTarget.Play, PgcDetailFocusPolicy.season(0, 3, 1, 0, PgcFocusDirection.UP))
        assertEquals(PgcDetailFocusTarget.Season(0), PgcDetailFocusPolicy.firstSelector(4, 2, 3, 0))
    }

    @Test fun liveFilterFocusNeverFallsOutAtListEnds() {
        fun move(column: Int, row: Int, direction: PgcFocusDirection) =
            LiveFilterFocusPolicy.move(LiveFilterFocus(column, row), direction, listOf(3, 4, 2), listOf(1, 0, 0))
        assertEquals(LiveFilterFocus(0, 0), move(0, 0, PgcFocusDirection.UP))
        assertEquals(LiveFilterFocus(0, 2), move(0, 1, PgcFocusDirection.DOWN))
        assertEquals(LiveFilterFocus(0, 2), move(0, 2, PgcFocusDirection.DOWN))
        assertEquals(LiveFilterFocus(1, 0), move(1, 0, PgcFocusDirection.UP))
        assertEquals(LiveFilterFocus(1, 3), move(1, 3, PgcFocusDirection.DOWN))
        assertEquals(LiveFilterFocus(0, 1), move(1, 0, PgcFocusDirection.LEFT))
    }

    @Test fun bangumiRankingAndIndexUseOneShotFirstCardFocus() {
        val gate = BangumiInitialGridFocusGate()
        gate.pageSelected("ranking", enteringPage = true)
        assertEquals(true, gate.consume("ranking", hasItems = true))
        assertNull(gate.consume("ranking", hasItems = true))

        gate.pageSelected("index", enteringPage = true)
        assertEquals(false, gate.consume("index", hasItems = false))
        gate.pageSelected("recommend", enteringPage = true)
        assertNull(gate.consume("recommend", hasItems = true))
        gate.pageSelected("index", enteringPage = false)
        assertNull(gate.consume("index", hasItems = true))
    }
}
