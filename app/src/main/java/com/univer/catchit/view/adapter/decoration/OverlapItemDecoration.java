package com.univer.catchit.view.adapter.decoration;


import android.content.Context;
import android.graphics.Rect;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


public class OverlapItemDecoration extends RecyclerView.ItemDecoration {

    private final int overlapHeight; // 겹칠 높이

    public OverlapItemDecoration(int overlapHeight) {
        this.overlapHeight = overlapHeight;
    }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view,
                               @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        // 첫 번째 아이템은 간격을 주지 않음
        if (parent.getChildAdapterPosition(view) != 0) {
            outRect.top = -overlapHeight; // 아이템 간 간격을 음수로 설정
        }
    }
}