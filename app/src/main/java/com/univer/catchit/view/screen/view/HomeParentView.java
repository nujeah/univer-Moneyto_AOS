package com.univer.catchit.view.screen.view;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.network.CallRetrofit;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;


public class HomeParentView extends FrameLayout implements CallRetrofit.NetworkCallback{

    public CallRetrofit callRetrofit;
    private boolean isAnimation = false;
    public HomeParentView(Context context) {
        super(context);
        viewInit();
    }

    public HomeParentView(Context context, AttributeSet attrs) {
        super(context, attrs);
        viewInit();
    }

    public HomeParentView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        viewInit();
    }

    public void viewInit(){
        callRetrofit = new CallRetrofit(this,getContext());
    }

    // 뷰를 아래로 사라지게 하는 애니메이션
    public void dismissView() {
        isAnimation = true;
        ObjectAnimator animator = ObjectAnimator.ofFloat(this, "translationY", this.getHeight());
        animator.setDuration(300);
        animator.start();
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                isAnimation = false;
                setVisibility(View.GONE);  // 애니메이션이 끝나면 뷰를 숨김
            }
        });
    }

    // 원래 위치로 돌아가는 애니메이션
    public void resetPosition() {
        ObjectAnimator animator = ObjectAnimator.ofFloat(this, "translationY", 0);
        animator.setDuration(300);
        animator.start();
        setVisibility(View.VISIBLE);
    }

    public void open(NetworkData data) {

    }
    public void open(ArrayList<NetworkData> list) {

    }
    public void uiRefresh(){}

    @Override
    public void onNetworkStart(int networkCode) {

    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultJson) {

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultJson) {

    }

    public boolean isAnimation() {
        return isAnimation;
    }
}
