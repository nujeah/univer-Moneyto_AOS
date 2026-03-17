package com.univer.catchit.view.custom;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;

import com.univer.catchit.listener.SwipeDismissListener;

public class SwipeDismissTouchListener implements View.OnTouchListener {

    private float initialY;  // 처음 터치한 Y 좌표
    private float downY;     // 터치 다운 시점의 Y 좌표
    private final View view; // 이동시킬 뷰
    private boolean isDragging = false;  // 드래그 중인지 여부
    private static final float DRAG_THRESHOLD = 10;  // 드래그 인식 최소 거리
    private static final float SWIPE_THRESHOLD = 250; // 스와이프할 때 뷰가 사라질 임계값

    private SwipeDismissListener swipeDismissListener;

    public SwipeDismissTouchListener(View view,SwipeDismissListener swipeDismissListener) {
        this.view = view;
        this.swipeDismissListener = swipeDismissListener;
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                initialY = view.getY();
                downY = event.getRawY();
                isDragging = false;
                return true;

            case MotionEvent.ACTION_MOVE:
                float currentY = event.getRawY();
                float distanceY = currentY - downY;

                // 아래로만 드래그 가능하도록 수정
                if (distanceY > 0 && Math.abs(distanceY) > DRAG_THRESHOLD) {
                    isDragging = true;
                    view.setTranslationY(distanceY);  // 뷰를 터치에 맞춰 이동
                }
                return true;

            case MotionEvent.ACTION_UP:
                if (isDragging) {
                    float totalDistanceY = event.getRawY() - downY;

                    if (totalDistanceY > SWIPE_THRESHOLD) {
                        dismissView();  // 뷰를 아래로 사라지게 함
                    } else {
                        resetPosition();  // 원래 위치로 돌아가게 함
                    }
                }
                return true;
        }
        return false;
    }

    // 뷰를 아래로 사라지게 하는 애니메이션
    private void dismissView() {
        ObjectAnimator animator = ObjectAnimator.ofFloat(view, "translationY", view.getHeight());
        animator.setDuration(300);
        animator.start();
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                view.setVisibility(View.GONE);  // 애니메이션이 끝나면 뷰를 숨김
                if(swipeDismissListener!=null)swipeDismissListener.onSwipeDissmiss();
            }
        });
    }

    // 원래 위치로 돌아가는 애니메이션
    private void resetPosition() {
        ObjectAnimator animator = ObjectAnimator.ofFloat(view, "translationY", 0);
        animator.setDuration(300);
        animator.start();
    }
}





