package com.univer.catchit.view.screen.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;

import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.ViewFootStatePopupBinding;
import com.univer.catchit.databinding.ViewSendPetPopupBinding;
import com.univer.catchit.gps.GPSService;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class FootStatePopupView extends HomeParentView {


    private ViewFootStatePopupBinding binding;
    private BaseActivity baseActivity;
    private NetworkData markerInfo;


    public void setBaseActivity(BaseActivity baseActivity){
        this.baseActivity = baseActivity;
    }



    public FootStatePopupView(Context context) {
        super(context);
        init();
    }

    public FootStatePopupView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public FootStatePopupView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }


    public void init() {

        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        LayoutInflater inflater = (LayoutInflater)
                getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        binding = ViewFootStatePopupBinding.inflate(inflater);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        binding.getRoot().setLayoutParams(params);
        addView(binding.getRoot());

        binding.txtFootPageGo.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PEDOMETER_DETAIL_GO, markerInfo));
            }
        });
    }





    @Subscribe
    public void onEvent(final EventData event) {

    }


    @Override
    public void open(NetworkData data) {
        super.open(data);
        markerInfo = data;
        resetPosition();
        uiRefresh();

        /*
        오늘 걸음수 정보 가져오기
        */
        NetworkData params = new NetworkData();
        params.func_type = "today_foot";
        callRetrofit.profile(NetworkConstant.PROFILE_TODAY_FOOT, params);

    }

    @Override
    public void uiRefresh() {
        super.uiRefresh();

        NetworkData footInfo = ProjectManager.getTodayFootInfo();
        if(footInfo!=null){
            int todayTotalFootValue = 0;
            int todayUserTotalFootValue = 0;
            int todayPetTotalFootValue = 0;
            int todayUserStepCount = ProjectManager.getTodayFootStepValue();

            todayPetTotalFootValue = TextUtil.getStringToInt(footInfo.today_pet_foot_value.replace(",", ""), 0);
            todayUserTotalFootValue = todayUserStepCount;
            todayTotalFootValue = todayUserTotalFootValue + todayPetTotalFootValue;

            binding.txtTodayTotalStepCount.setText(TextUtil.makeStringWithComma(""+todayTotalFootValue,false)+" 걸음");
            binding.txtTodayUserStepCount.setText("내 걸음 수 "+TextUtil.makeStringWithComma(""+todayUserTotalFootValue,false) +" 걸음");
            binding.txtTodayPetStepCount.setText("펫 걸음 수 "+TextUtil.makeStringWithComma(""+todayPetTotalFootValue,false) +" 걸음");
        }
    }


    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultJson) {
        super.onNetworkEnd(networkCode, resultJson);
        if(networkCode == NetworkConstant.PROFILE_TODAY_FOOT){
            ProjectManager.saveTodayFootInfo(resultJson.data);
            uiRefresh();
        }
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
