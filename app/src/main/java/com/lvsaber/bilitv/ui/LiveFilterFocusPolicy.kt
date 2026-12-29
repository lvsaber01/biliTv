package com.lvsaber.bilitv.ui

internal data class LiveFilterFocus(val column: Int, val row: Int)

internal object LiveFilterFocusPolicy {
    // Transpose PgcIndexFilterPanel.wireFocusGraph for vertical groups. TODO share
    // the group traversal when PGC supports returning to the selected item.
    fun move(from: LiveFilterFocus, direction: PgcFocusDirection, sizes: List<Int>, selected: List<Int>): LiveFilterFocus {
        val (column, row) = from
        val target = when (direction) {
            PgcFocusDirection.UP -> from.copy(row = row - 1)
            PgcFocusDirection.DOWN -> from.copy(row = row + 1)
            PgcFocusDirection.LEFT, PgcFocusDirection.RIGHT -> {
                val next = column + if (direction == PgcFocusDirection.LEFT) -1 else 1
                LiveFilterFocus(next, selected.getOrNull(next) ?: 0)
            }
        }
        return if (target.row in 0 until (sizes.getOrNull(target.column) ?: 0)) target else from
    }
}
