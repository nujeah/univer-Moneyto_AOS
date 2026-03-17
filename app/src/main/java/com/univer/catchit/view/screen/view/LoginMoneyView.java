package com.univer.catchit.view.screen.view;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;


import com.skydoves.balloon.Balloon;
import com.skydoves.balloon.BalloonAnimation;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.databinding.ViewLoginMoneyBinding;
import com.univer.catchit.utils.DefineUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class LoginMoneyView extends FrameLayout {


    private ViewLoginMoneyBinding binding;
    private BaseActivity baseActivity;
    private NetworkData data;
    private Balloon balloon;

    public void settting(NetworkData data){
        this.data = data;





    }
    public void setBalloon(Balloon balloon){
        this.balloon = balloon;
    }
    public void setData(NetworkData data){this.data = data;};
    public void setBaseActivity(BaseActivity baseActivity){
        this.baseActivity = baseActivity;
    }



    public LoginMoneyView(Context context) {
        super(context);
        init();
    }

    public LoginMoneyView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public LoginMoneyView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }









    public void init() {

        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        LayoutInflater inflater = (LayoutInflater)
                getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        binding = ViewLoginMoneyBinding.inflate(inflater);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        binding.getRoot().setLayoutParams(params);
        addView(binding.getRoot());





    }





    @Subscribe
    public void onEvent(final EventData event) {

    }





}
