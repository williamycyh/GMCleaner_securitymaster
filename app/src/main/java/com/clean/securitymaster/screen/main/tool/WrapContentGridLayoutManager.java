package com.clean.securitymaster.screen.main.tool;

import android.content.Context;
import android.view.View;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class WrapContentGridLayoutManager extends GridLayoutManager {
    public WrapContentGridLayoutManager(Context context, int spanCount) {
        super(context, spanCount);
    }

    @Override
    public void onMeasure(RecyclerView.Recycler recycler,
                          RecyclerView.State state,
                          int widthSpec, int heightSpec) {
        int itemCount = getItemCount();
        if (itemCount == 0) {
            // Adapter 为空时，直接测量为 0
            setMeasuredDimension(
                    View.MeasureSpec.getSize(widthSpec),
                    0
            );
            return;
        }
        int span = getSpanCount();
        int rowCount = (itemCount + span - 1) / span;
        int totalHeight = 0;

        // 测量第一行的一个子 View 高度，假设所有行高度一致
        View child = recycler.getViewForPosition(0);
        measureChild(child, widthSpec, heightSpec);
        int rowHeight = getDecoratedMeasuredHeight(child);
        recycler.recycleView(child);

        totalHeight = rowCount * rowHeight;
        int finalHeight = View.MeasureSpec.makeMeasureSpec(totalHeight, View.MeasureSpec.EXACTLY);
        super.onMeasure(recycler, state, widthSpec, finalHeight);
    }
}

