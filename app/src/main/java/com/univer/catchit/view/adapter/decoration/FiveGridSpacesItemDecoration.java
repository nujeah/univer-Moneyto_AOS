package com.univer.catchit.view.adapter.decoration;


import android.content.Context;
import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;


public class FiveGridSpacesItemDecoration extends RecyclerView.ItemDecoration {
    private int bSpace;
    private Context context;

    public FiveGridSpacesItemDecoration(int bSpace, Context context) {
        this.context = context;
        this.bSpace = bSpace;
    }

    @Override
    public void getItemOffsets(Rect outRect, View view,
                               RecyclerView parent, RecyclerView.State state) {

        outRect.bottom = bSpace;
    }
}