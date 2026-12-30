package com.lvsaber.bilitv.ui

import android.app.Activity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import androidx.recyclerview.widget.RecyclerView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "w960dp-h540dp-land-mdpi")
class SearchFocusPolicyTest {
    @Test fun touchGridFitsPhoneAndTabletWidths() {
        val controller = Robolectric.buildActivity(Activity::class.java).setup()
        fun exact(size: Int) = View.MeasureSpec.makeMeasureSpec(size, View.MeasureSpec.EXACTLY)
        for ((width, columns) in listOf(320 to 2, 540 to 3, 800 to 4)) {
            val grid = SearchGrid(controller.get())
            grid.measure(exact(width), exact(600))
            assertEquals(columns, grid.columns)
            assertEquals(width, grid.measuredWidth)
            assertEquals(8, grid.columnGap)
            assertEquals(12, grid.rowGap)
            assertEquals(0, grid.measuredHeight % (grid.cardHeight + grid.rowGap))
        }
        controller.pause().stop().destroy()
    }

    @Test fun resultsOverrideSuggestionsUntilBack() {
        val controller = Robolectric.buildActivity(Activity::class.java).setup()
        val activity = controller.get()
        val input = EditText(activity)
        val submit = Button(activity)
        val history = Button(activity)
        val grid = RecyclerView(activity)
        fun connect() = SearchFocusPolicy.connect(input, submit, emptyList(), listOf(history), grid)
        connect()
        assertEquals(grid.id, input.nextFocusDownId)
        grid.visibility = View.GONE
        connect()
        assertEquals(history.id, input.nextFocusDownId)
        assertEquals(input.id, history.nextFocusUpId)
        assertEquals(history.id, history.nextFocusDownId)
        controller.pause().stop().destroy()
    }

    @Test fun onlyFirstRowReturnsToInput() {
        for (columns in 2..5) {
            assertEquals(42, SearchFocusPolicy.upTarget(columns - 1, columns, 42))
            assertEquals(View.NO_ID, SearchFocusPolicy.upTarget(columns, columns, 42))
        }
    }
    @Test fun searchInputHotwordsHistoryAndResultsHaveExplicitDpadRoutes() {
        val controller = Robolectric.buildActivity(Activity::class.java).setup()
        val activity = controller.get()
        val root = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL; isFocusable = true; isFocusableInTouchMode = true }
        val tab = Button(activity)
        val input = EditText(activity)
        val submit = Button(activity)
        val hot = listOf(Button(activity), Button(activity), Button(activity)).onEach { it.tag = "hot" }
        val history = listOf(Button(activity), Button(activity))
        val results = RecyclerView(activity).apply { visibility = View.GONE }
        listOf<View>(tab, input, submit, *hot.toTypedArray(), *history.toTypedArray(), results).forEach(root::addView)
        activity.setContentView(root)
        SearchFocusPolicy.connect(input, submit, hot, history, results, tab)

        assertEquals(tab.id, input.nextFocusUpId)
        assertEquals(input.id, tab.nextFocusDownId)
        assertEquals(hot.first().id, input.nextFocusDownId)
        assertEquals(hot[1].id, hot[0].nextFocusRightId)
        assertEquals(input.id, hot[0].nextFocusUpId)
        assertEquals(history[0].id, hot[0].nextFocusDownId)
        assertEquals(history[1].id, hot[2].nextFocusDownId)
        assertEquals(input.id, results.nextFocusUpId)
        assertNotEquals(View.NO_ID, results.id)
        assertSame(results, root.findViewById<View>(results.id))

        controller.pause().stop().destroy()
    }
}
