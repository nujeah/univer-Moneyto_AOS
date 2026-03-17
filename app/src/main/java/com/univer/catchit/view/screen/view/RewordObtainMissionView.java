package com.univer.catchit.view.screen.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;

import com.squareup.picasso.Picasso;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.ViewRewordObtainMissionBinding;
import com.univer.catchit.databinding.ViewSendAdPopupBinding;
import com.univer.catchit.gps.GPSService;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.MoveUtil;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.image.CircleTransform;
import com.univer.catchit.view.custom.RadiusImageView;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;


public class RewordObtainMissionView extends HomeParentView {


    private ViewRewordObtainMissionBinding binding;
    private BaseActivity baseActivity;
    private NetworkData rewordInfo;



    public void setBaseActivity(BaseActivity baseActivity){
        this.baseActivity = baseActivity;
    }



    public RewordObtainMissionView(Context context) {
        super(context);
        init();
    }

    public RewordObtainMissionView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public RewordObtainMissionView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }


    public void init() {

        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        LayoutInflater inflater = (LayoutInflater)
                getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        binding = ViewRewordObtainMissionBinding.inflate(inflater);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        binding.getRoot().setLayoutParams(params);
        addView(binding.getRoot());


        TextUtil.setTextViewColorPartial(binding.txtRewordTitle,
                binding.txtRewordTitle.getText().toString(),
                "리워드 획득 미션",
                "#2cafac",
                null,
                false);

        TextUtil.setTextViewColorPartial(binding.txtRewordSubTitle,
                binding.txtRewordSubTitle.getText().toString(),
                "4번, 7번, 10번 획득",
                "#2cafac",
                DefineUtil.lineseedsanskrboldFont,
                false);

        binding.txtRewordObtainStart.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                if(rewordInfo!=null){
                    Debug.showDebug("-------------------->>txtRewordObtainStart");
                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.REWORD_OBTAIN_START,rewordInfo));
                }
            }
        });
    }





    @Subscribe
    public void onEvent(final EventData event) {

    }


    @Override
    public void open(NetworkData data) {
        super.open(data);
        this.rewordInfo = data;
        uiRefresh();
        resetPosition();


    }

    @Override
    public void uiRefresh() {
        super.uiRefresh();



    }


    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultJson) {
        super.onNetworkEnd(networkCode, resultJson);

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultJson) {
        super.onNetworkFail(networkCode, resultJson);
    }

    @Override
    public void onNetworkStart(int networkCode) {
        super.onNetworkStart(networkCode);
    }
}
