package com.univer.catchit.view.custom;

import android.graphics.PointF;
import android.util.DisplayMetrics;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearSmoothScroller;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class FastPagerSnapHelper extends PagerSnapHelper {

    private final float msPerInch;

    /**
     * @param msPerInch 인치당 이동 시간(ms). 낮을수록 더 빠르게 스냅됨. (기본 LinearSmoothScroller는 25f)
     */
    public FastPagerSnapHelper(float msPerInch) {
        this.msPerInch = msPerInch;
    }

    public FastPagerSnapHelper() {
        this(10f); // 기본값: 10f (기본보다 빠르게)
    }

    @Nullable
    @Override
    protected LinearSmoothScroller createSnapScroller(@NonNull RecyclerView.LayoutManager layoutManager) {
        if (!(layoutManager instanceof RecyclerView.SmoothScroller.ScrollVectorProvider)) {
            return null;
        }
        return new LinearSmoothScroller(((RecyclerView) layoutManager.getChildAt(0).getParent()).getContext()) {
            @Override
            protected float calculateSpeedPerPixel(DisplayMetrics displayMetrics) {
                return msPerInch / displayMetrics.densityDpi;
            }

            @Override
            protected int calculateTimeForDeceleration(int dx) {
                // 더 빠르게 붙이고 싶으면 기본값보다 작은 배율 곱하기
                int base = super.calculateTimeForDeceleration(dx);
                return (int) (base * 0.8f); // 20% 더 빠르게
            }
        };
    }
}

