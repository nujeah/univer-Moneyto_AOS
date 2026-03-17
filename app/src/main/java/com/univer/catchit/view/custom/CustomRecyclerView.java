package com.univer.catchit.view.custom;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

public class CustomRecyclerView extends RecyclerView {
    private static final int MAX_FLING_VELOCITY = 1000;  // 최대 플링 속도 제한값

    public CustomRecyclerView(@NonNull Context context) {
        super(context);
    }

    public CustomRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public CustomRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    @Override
    public boolean fling(int velocityX, int velocityY) {
        // 플링 속도를 제한하여 제어
        velocityX = (int) (Math.signum(velocityX) * Math.min(Math.abs(velocityX), MAX_FLING_VELOCITY));
        velocityY = (int) (Math.signum(velocityY) * Math.min(Math.abs(velocityY), MAX_FLING_VELOCITY));

        return super.fling(velocityX, velocityY);
    }
}

