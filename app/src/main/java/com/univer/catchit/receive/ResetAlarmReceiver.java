package com.univer.catchit.receive;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.network.CallRetrofit;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.service.AlarmScheduler;
import com.univer.catchit.service.StepCounterForegroundService;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;

import java.util.Calendar;

public class ResetAlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        // 걸음 수 초기화 로직
        resetStepCount(context);
    }

    private void resetStepCount(Context context) {

        ProjectManager.serverLogSave(context,"------------>>resetStepCount 호출됨 : "
                +TimeUtil.calToDateString(Calendar.getInstance(),"yyyy-MM-dd HH:mm:ss")+" , 기본정보 :"+ProjectManager.getUserDefaulLog(context));


        String savedDate = PrefUtil.getInstance().getStringPreference(DefineUtil.PREFKEY.PEDOMETER_MEASURE_DATE);
        String today     = TimeUtil.calToDateString(Calendar.getInstance());

        ProjectManager.serverLogSave(context,"------------>>resetStepCount 호출됨 : 저장되있는 날짜 : "
                +savedDate
                +" , 현재 날짜 :"+today
                +" , 현재 시각 : "
                +TimeUtil.calToDateString(Calendar.getInstance(),"yyyy-MM-dd HH:mm:ss")
                +" , 기본정보 :"+ProjectManager.getUserDefaulLog(context));

        // 저장되어 있는 날짜와 현재 날짜를 비교하여 틀릴 경우
        if(!TextUtil.isNull(savedDate) && !savedDate.equals(today)){
            ProjectManager.serverLogSave(context,"------------>>resetStepCount 초기화 작업 진행  : "
                    +TimeUtil.calToDateString(Calendar.getInstance(),"yyyy-MM-dd HH:mm:ss")+" , 기본정보 :"+ProjectManager.getUserDefaulLog(context));
            //금일 측정된 값 추출
            int currentStepCount = PrefUtil.getInstance().getIntPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP);
            //초기에 저장된 값 추출
            int initStepCount = PrefUtil.getInstance().getIntPreference(DefineUtil.PREFKEY.PEDOMETER_INIT_STEP);

            ProjectManager.serverLogSave(context,"------------>>resetStepCount 초기화 작업 진행 중  : "
                    +TimeUtil.calToDateString(Calendar.getInstance(),"yyyy-MM-dd HH:mm:ss")
                    +"| 초기값 :"+initStepCount
                    +"| 현재까지 측정된 걸음수 :"+currentStepCount
                    +" , 기본정보 :"+ProjectManager.getUserDefaulLog(context));

            //초기값에 금일 측정된 값과 초기에 저장된 + 해서 저장
            PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_INIT_STEP, (currentStepCount + initStepCount));
            //현재 날짜를 저장 해주기
            PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_MEASURE_DATE, today);
            PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP,0);
            PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP_TMP,0);
        }

        if(ProjectManager.isLogin() && ProjectManager.isPedometerFrag()){
            ProjectManager.serverLogSave(context,"------------>>resetStepCount 서비스 실행  : "
                    +TimeUtil.calToDateString(Calendar.getInstance(),"yyyy-MM-dd HH:mm:ss") +" , 기본정보 :"+ProjectManager.getUserDefaulLog(context));
            // 서비스 시작
            Intent serviceIntent = new Intent(context, StepCounterForegroundService.class);
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent);
                } else {
                    context.startService(serviceIntent);
                }
            }catch (Exception err){
                ProjectManager.serverLogSave(context,"------------>>resetStepCount 초기화 작업 진행중 에러발생  : "
                        +TimeUtil.calToDateString(Calendar.getInstance(),"yyyy-MM-dd HH:mm:ss") +"--"+err.toString());
            }
        }


        AlarmScheduler.scheduleDailyResetAlarm(context);

    }





}
