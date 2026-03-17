package com.univer.catchit.view.adapter.decoration;


import android.content.Context;
import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;


public class ThreeGridSpacesItemDecoration extends RecyclerView.ItemDecoration {
    private int space;
    private int bSpace;
    private Context context;

    public ThreeGridSpacesItemDecoration(int space, int bSpace, Context context) {
        this.space = space;
        this.context = context;
        this.bSpace = bSpace;
    }

    @Override
    public void getItemOffsets(Rect outRect, View view,
                               RecyclerView parent, RecyclerView.State state) {


//        outRect.right = space / 2;
//        outRect.left = space / 2;
//        outRect.bottom = bSpace;
    }
}