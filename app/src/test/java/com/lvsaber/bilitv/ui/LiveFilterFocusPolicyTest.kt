package com.lvsaber.bilitv.ui

import com.lvsaber.bilitv.ui.PgcFocusDirection.*
import org.junit.Assert.assertEquals
import org.junit.Test

class LiveFilterFocusPolicyTest {
    private fun move(column: Int, row: Int, direction: PgcFocusDirection) =
        LiveFilterFocusPolicy.move(LiveFilterFocus(column, row), direction, listOf(4, 8, 2), listOf(2, 5, 0))

    @Test fun advanceToSelectedChildThenApply() {
        assertEquals(LiveFilterFocus(1, 5), move(0, 2, RIGHT))
        assertEquals(LiveFilterFocus(2, 0), move(1, 5, RIGHT))
    }

    @Test fun returnFromCancelViaSelectedChild() {
        assertEquals(LiveFilterFocus(1, 5), move(2, 1, LEFT))
        assertEquals(LiveFilterFocus(0, 2), move(1, 5, LEFT))
    }

    @Test fun verticalMovementStaysInColumn() {
        listOf(3, 7, 1).forEachIndexed { column, last ->
            assertEquals(LiveFilterFocus(column, 0), move(column, 0, UP))
            assertEquals(LiveFilterFocus(column, last), move(column, last, DOWN))
            assertEquals(LiveFilterFocus(column, 1), move(column, 0, DOWN))
            assertEquals(LiveFilterFocus(column, 0), move(column, 1, UP))
        }
    }

    @Test fun horizontalEdgesStayInsidePanel() {
        assertEquals(LiveFilterFocus(0, 1), move(0, 1, LEFT))
        assertEquals(LiveFilterFocus(2, 1), move(2, 1, RIGHT))
    }
}
