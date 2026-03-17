package com.univer.catchit.view.custom;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.recyclerview.widget.RecyclerView;

public class NonScrollableRecyclerView extends RecyclerView {

    public NonScrollableRecyclerView(Context context) {
        super(context);
    }

    public NonScrollableRecyclerView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public NonScrollableRecyclerView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent e) {
        // 스크롤 동작만 차단하고 나머지 이벤트는 전달
        if (e.getAction() == MotionEvent.ACTION_MOVE) {
            return true;  // 스크롤을 차단
        }
        return super.onInterceptTouchEvent(e);  // 다른 이벤트는 부모에게 전달
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        // 스크롤 외의 다른 이벤트는 그대로 처리
        if (e.getAction() == MotionEvent.ACTION_MOVE) {
            return false;  // 스크롤을 차단
        }
        return super.onTouchEvent(e);  // 다른 이벤트는 처리
    }
}

