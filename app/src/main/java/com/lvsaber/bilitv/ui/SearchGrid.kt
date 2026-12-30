package com.lvsaber.bilitv.ui

import android.content.Context
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

internal class SearchGrid(context: Context) : RecyclerView(context) {
    private val grid = GridLayoutManager(context, 1)
    val columns get() = grid.spanCount
    private var stride = 1
    val rowGap = Ui.dp(context, 12)
    val columnGap = Ui.dp(context, 8)
    val cardHeight get() = stride - rowGap

    init {
        layoutManager = grid
        itemAnimator = null
        descendantFocusability = FOCUS_AFTER_DESCENDANTS
    }

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        val width = MeasureSpec.getSize(widthSpec)
        val height = MeasureSpec.getSize(heightSpec)
        grid.spanCount = Ui.videoColumns(context, if (Ui.isTelevision(context)) resources.displayMetrics.widthPixels else width)
        val railWidth = (width - Ui.dp(context, 16)) / columns - columnGap
        // Keep the original poster and text metrics. Narrow the rail if three TV rows need it.
        val overhead = Ui.cardHeight(context, Ui.dp(context, 12)) + rowGap
        val limit = Ui.dp(context, 12) + (height / 3 - overhead) * 16 / 9
        val cardWidth = if (Ui.isTelevision(context) && limit >= Ui.dp(context, 120))
            minOf(railWidth, limit) else railWidth
        stride = Ui.cardHeight(context, cardWidth) + rowGap
        val inset = (width - columns * (cardWidth + columnGap)) / 2
        setPadding(inset, 0, inset, 0)
        super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(
            if (height >= stride) height / stride * stride else height, MeasureSpec.EXACTLY))
    }

    override fun onScrollStateChanged(state: Int) {
        super.onScrollStateChanged(state)
        if (state == SCROLL_STATE_IDLE) {
            val first = grid.findViewByPosition(grid.findFirstVisibleItemPosition()) ?: return
            val offset = -grid.getDecoratedTop(first)
            if (offset in 1 until stride) scrollBy(0, if (offset * 2 >= stride) stride - offset else -offset)
        }
    }
}
