package com.univer.catchit.view.adapter.decoration;


import android.content.Context;
import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;


public class TwoGridSpacesItemDecoration extends RecyclerView.ItemDecoration {
    private int space;
    private int bSpace;
    private Context context;

    public TwoGridSpacesItemDecoration(int space, int bSpace, Context context) {
        this.space = space;
        this.context = context;
        this.bSpace = bSpace;
    }

    @Override
    public void getItemOffsets(Rect outRect, View view,
                               RecyclerView parent, RecyclerView.State state) {


        if (parent.getChildAdapterPosition(view) % 2 == 0) {
            outRect.right = space / 2;
            outRect.left = space;

        } else if (parent.getChildAdapterPosition(view) % 2 == 1) {
            outRect.left = space / 2;
            outRect.right = space;
        }

        outRect.bottom = bSpace;
    }
}