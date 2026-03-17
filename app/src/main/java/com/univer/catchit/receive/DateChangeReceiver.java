package com.univer.catchit.receive;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.network.CallRetrofit;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.service.StepCounterForegroundService;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;

import java.util.Calendar;

public class DateChangeReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_DATE_CHANGED.equals(intent.getAction())) {
            // 디바이스의 날짜가 변경될때 호출되는 리시버

            /*사용자 로그 남기기*/
            if(ProjectManager.isUserSendLog() ){
                NetworkData params = new NetworkData();
                params.func_type = "log_save";
                params.log_comment = ProjectManager.getUserDefaulLog(context)+"|"+"onReceive() 날짜 변경 감지되어 날짜변경2";
                CallRetrofit callRetrofit = new CallRetrofit(new CallRetrofit.NetworkCallback() {
                    @Override
                    public void onNetworkStart(int networkCode) {

                    }

                    @Override
                    public void onNetworkEnd(int networkCode, NetworkJson resultJson) {

                    }

                    @Override
                    public void onNetworkFail(int networkCode, NetworkJson resultJson) {

                    }
                },context);
                callRetrofit.profile(NetworkConstant.PROFILE_LOG_SAVE, params);
            }

            String savedDate = PrefUtil.getInstance().getStringPreference(DefineUtil.PREFKEY.PEDOMETER_MEASURE_DATE);
            String today     = TimeUtil.calToDateString(Calendar.getInstance());

            // 저장되어 있는 날짜와 현재 날짜를 비교하여 틀릴 경우
            if(!TextUtil.isNull(savedDate) && !savedDate.equals(today)){
                //금일 측정된 값 추출
                int currentStepCount = PrefUtil.getInstance().getIntPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP);
                //초기에 저장된 값 추출
                int initStepCount = PrefUtil.getInstance().getIntPreference(DefineUtil.PREFKEY.PEDOMETER_INIT_STEP);
                //초기값에 금일 측정된 값과 초기에 저장된 + 해서 저장
                PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_INIT_STEP, (currentStepCount + initStepCount));
                //현재 날짜를 저장 해주기
                PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_MEASURE_DATE, today);
                PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP,0);
                PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP_TMP,0);
                PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP_TMP2, 0);
            }

        }
    }
}