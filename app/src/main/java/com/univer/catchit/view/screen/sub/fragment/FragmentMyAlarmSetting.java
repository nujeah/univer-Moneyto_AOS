package com.univer.catchit.view.screen.sub.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMyAlarmSettingBinding;
import com.univer.catchit.databinding.FragmentMyBinding;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class FragmentMyAlarmSetting extends BaseFragment {


    private FragmentMyAlarmSettingBinding binding;
    private BaseActivity baseActivity;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMyAlarmSettingBinding.inflate(inflater, container, false);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);

        init();


        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this);
    }

    @Override
    public void init() {


        /*
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.txtTitle.setText("알림 설정");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        /*
        클릭설정
         */
        binding.llPointAlarm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                NetworkData params = new NetworkData();
                params.func_type = "update";
                params.point_alarm_yn = (view.isSelected()) ? "n" : "y";
                callRetrofit.profile(NetworkConstant.PROFILE_UPDATE, params);
                view.setSelected(!view.isSelected());
            }
        });
        binding.llProductAlarm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                NetworkData params = new NetworkData();
                params.func_type = "update";
                params.product_alarm_yn = (view.isSelected()) ? "n" : "y";
                callRetrofit.profile(NetworkConstant.PROFILE_UPDATE, params);
                view.setSelected(!view.isSelected());
            }
        });
        binding.llEventAlarm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                NetworkData params = new NetworkData();
                params.func_type = "update";
                params.event_alarm_yn = (view.isSelected()) ? "n" : "y";
                callRetrofit.profile(NetworkConstant.PROFILE_UPDATE, params);
                view.setSelected(!view.isSelected());
            }
        });
        binding.llTodayRemainAlarm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                NetworkData params = new NetworkData();
                params.func_type = "update";
                params.today_remain_alarm_yn = (view.isSelected()) ? "n" : "y";
                callRetrofit.profile(NetworkConstant.PROFILE_UPDATE, params);
                view.setSelected(!view.isSelected());
            }
        });

        binding.llPedometerAlarm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                NetworkData params = new NetworkData();
                params.func_type = "update";
                params.pedometer_alarm_yn = (view.isSelected()) ? "n" : "y";
                callRetrofit.profile(NetworkConstant.PROFILE_UPDATE, params);
                view.setSelected(!view.isSelected());
            }
        });

        binding.llUnclaimedRewardNotificationAlarm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                NetworkData params = new NetworkData();
                params.func_type = "update";
                params.unclaimed_reward_notification_yn = (view.isSelected()) ? "n" : "y";
                callRetrofit.profile(NetworkConstant.PROFILE_UPDATE, params);
                view.setSelected(!view.isSelected());
            }
        });

        binding.llTodayAttendAlarm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                NetworkData params = new NetworkData();
                params.func_type = "update";
                params.today_attend_alarm_yn = (view.isSelected()) ? "n" : "y";
                callRetrofit.profile(NetworkConstant.PROFILE_UPDATE, params);
                view.setSelected(!view.isSelected());
            }
        });



    }



    @Override
    public void dataUpdate() {
        NetworkData params = new NetworkData();
        params.func_type = "select";
        callRetrofit.profile(NetworkConstant.PROFILE_SELECT, params);
    }

    @Override
    public void onStart() {
        super.onStart();
        dataUpdate();
    }

    @Override
    public void uiRefresh() {

        /*
        사용자 정보 가져오기
         */
        NetworkData userInfo = ProjectManager.getUserInfo();

        /*
        알림 ON,OFF설정
         */
        binding.llPointAlarm.setSelected(false);
        binding.llProductAlarm.setSelected(false);
        binding.llEventAlarm.setSelected(false);
        binding.llTodayRemainAlarm.setSelected(false);
        binding.llPedometerAlarm.setSelected(false);
        binding.llUnclaimedRewardNotificationAlarm.setSelected(false);
        binding.llTodayAttendAlarm.setSelected(false);
        if(!TextUtil.isNull(userInfo.point_alarm_yn) && userInfo.point_alarm_yn.equals("y"))binding.llPointAlarm.setSelected(true);
        if(!TextUtil.isNull(userInfo.product_alarm_yn) && userInfo.product_alarm_yn.equals("y"))binding.llProductAlarm.setSelected(true);
        if(!TextUtil.isNull(userInfo.event_alarm_yn) && userInfo.event_alarm_yn.equals("y"))binding.llEventAlarm.setSelected(true);
        if(!TextUtil.isNull(userInfo.today_remain_alarm_yn) && userInfo.today_remain_alarm_yn.equals("y"))binding.llTodayRemainAlarm.setSelected(true);
        if(!TextUtil.isNull(userInfo.pedometer_alarm_yn) && userInfo.pedometer_alarm_yn.equals("y"))binding.llPedometerAlarm.setSelected(true);
        if(!TextUtil.isNull(userInfo.unclaimed_reward_notification_yn) && userInfo.unclaimed_reward_notification_yn.equals("y"))binding.llUnclaimedRewardNotificationAlarm.setSelected(true);
        if(!TextUtil.isNull(userInfo.today_attend_alarm_yn) && userInfo.today_attend_alarm_yn.equals("y"))binding.llTodayAttendAlarm.setSelected(true);

    }

    @Override
    public void onBack() {

    }

    @Override
    public void onNetworkStart(int networkCode) {


    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);
        if(networkCode == NetworkConstant.PROFILE_SELECT){
            ProjectManager.saveNetworkUserInfo(resultData);
            uiRefresh();
        }else if(networkCode == NetworkConstant.PROFILE_UPDATE){
            ProjectManager.saveNetworkUserInfo(resultData);
        }
    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);


    }

    @Subscribe
    public void onEvent(final EventData event) {

    }

}



