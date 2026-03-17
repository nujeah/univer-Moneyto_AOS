package com.univer.catchit.service;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import android.provider.Settings;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import com.univer.catchit.R;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.network.CallRetrofit;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;
import com.univer.catchit.view.screen.main.activity.MainActivity;
import org.greenrobot.eventbus.EventBus;
import java.util.Calendar;

public class StepCounterForegroundService extends Service implements SensorEventListener, CallRetrofit.NetworkCallback {

    private static final String CHANNEL_ID = "MoneytoChannel";
    private SensorManager sensorManager;
    private Sensor stepCounterSensor;
    public CallRetrofit callRetrofit;
    private int networkConnectCount = 0;
    private int lastSyncedStepCount = -1; // 마지막 서버 동기화 시점의 걸음수
    private DateChangeReceiver dateChangeReceiver;
    @Override
    public void onCreate() {
        super.onCreate();
        callRetrofit = new CallRetrofit(this, this);

        /*사용자 로그 남기기*/
        if(ProjectManager.isUserSendLog()){
            ProjectManager.serverLogSave(this, ProjectManager.getUserDefaulLog(this)+"|"+"StepCounterForegroundService OnCreate");
        }

        createNotificationChannel();


        // 동적으로 BroadcastReceiver 등록
        dateChangeReceiver = new DateChangeReceiver();
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_DATE_CHANGED);
        registerReceiver(dateChangeReceiver, filter);


        // AlarmManager 설정
//        scheduleRestart();

    }




    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        int stepCount = ProjectManager.getTodayFootStepValue();
        Notification notification = createNotification("걸음 수: "+stepCount);
        try {
            startForeground(1, notification);
        } catch (Exception e) {
        }

        initializeStepSensor();
        Debug.showDebug("-------------------->> Foreground service started onStartCommand");
        startForegroundWithNotification();

        /*사용자 로그 남기기*/
        if(ProjectManager.isUserSendLog()){
            ProjectManager.serverLogSave(this,ProjectManager.getUserDefaulLog(this)+"|"+"StepCounterForegroundService onStartCommand" );
        }


        return START_STICKY;
    }

    private void startForegroundWithNotification() {
        try {
            int stepCount = ProjectManager.getTodayFootStepValue();
            Notification notification = createNotification("걸음 수: "+stepCount);
            startForeground(1, notification);
//            if(stepCount ==0){
//                if(ProjectManager.isLogin()){
//                    NetworkData params = new NetworkData();
//                    params.func_type = "today_foot";
//                    callRetrofit.profile(NetworkConstant.PROFILE_TODAY_FOOT, params);
//                }
//            }

            /*사용자 로그 남기기*/
            if(ProjectManager.isUserSendLog()){
                ProjectManager.serverLogSave(this, ProjectManager.getUserDefaulLog(this)+"|"+"startForegroundService() 걸음수:"+stepCount);
            }

            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PEDOMETER_STEP_TRACKING));
        }catch (Exception err){};

    }

    private void createNotificationChannel() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel serviceChannel = new NotificationChannel(
                        CHANNEL_ID,
                        "Moneyto Step Counter Service Channel",
                        NotificationManager.IMPORTANCE_NONE
                );
                NotificationManager manager = getSystemService(NotificationManager.class);
                if (manager != null) {
                    manager.createNotificationChannel(serviceChannel);
                }
            }
        }catch (Exception err){};

    }

    private void initializeStepSensor() {
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
            if (stepCounterSensor != null) {
                sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_NORMAL);
            }
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            /*기기 부팅후 현재까지 누적된 걸음수*/
            int currentStepCount = (int) event.values[0];
            if(currentStepCount<=0) return;

            boolean isStartFrag = PrefUtil.getInstance().getBooleanPreference(DefineUtil.PREFKEY.PEDOMETER_START_FRAG);
            if(!isStartFrag){
                /*걸음수 측정서비스가 최초로 실행됨*/
                PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_START_FRAG,true); // 초기 설정 했다.!!~
                PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_INIT_STEP, currentStepCount); //현재 들어온 누적걸음수를 초기값으로 저장하자!!
                PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP, 0);// 오늘 걸음수도 초기화 하자!!
                String today = TimeUtil.calToDateString(Calendar.getInstance());
                PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_MEASURE_DATE, today); //오늘 날짜로 설정 하자!!
            }else{

                //단순 로그 저장
                String savedDate = PrefUtil.getInstance().getStringPreference(DefineUtil.PREFKEY.PEDOMETER_MEASURE_DATE);
                String today = TimeUtil.calToDateString(Calendar.getInstance());
                /*사용자 로그 남기기*/
                if(ProjectManager.isUserSendLog()){
                    ProjectManager.serverLogSave(this, ProjectManager.getUserDefaulLog(this)+"|"+"onSensorChanged() : 저장된 날짜 :"+savedDate+": 현재 날짜"+today);
                }


                //날짜 변경 시
//                if(!TextUtil.isNull(savedDate) && !savedDate.equals(today)){
//
//                    /*사용자 로그 남기기*/
//                    if(ProjectManager.isUserSendLog()){
//                        ProjectManager.serverLogSave(this,ProjectManager.getUserDefaulLog(this)+"|"+"onSensorChanged() 날짜가 변경됨" );
//                    }
//
//                    // 저장된 날짜가 있고 현재 날짜와 틀린경우에는 현재 누적으로 들어온 걸음수를 초기화 값으로 변경 처리
//                    PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_INIT_STEP, currentStepCount);
//                    // 여분값및 금일 측정된 값 초기화
//                    PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP_TMP, 0);
//                    PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP_TMP2, 0);
//                    PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP, 0);
//                    // 측정 데이터 날짜 변경
//                    PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_MEASURE_DATE, today);
//                }


                int initStepCount = PrefUtil.getInstance().getIntPreference(DefineUtil.PREFKEY.PEDOMETER_INIT_STEP);
                if(initStepCount > currentStepCount){//누적걸음수 초기화 현상
                    /*초기화로 저장된 값이 현재 들어온 값보다 크다면 부팅 후 누적걸음수가 초기화된상황임*/
                    /*기기가 초기화 됬거나 부팅으로 인해 누적걸음수가 사라진 현상이기 때문에 초기값을 0으로 서정*/
                    PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_INIT_STEP, 0);
                    initStepCount = PrefUtil.getInstance().getIntPreference(DefineUtil.PREFKEY.PEDOMETER_INIT_STEP);

                    int todayStepCount = ProjectManager.getTodayFootStepValue();
                    PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP_TMP, todayStepCount);
                    PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP,0);


                    /*사용자 로그 남기기*/
                    if(ProjectManager.isUserSendLog()){
                        ProjectManager.serverLogSave(this, ProjectManager.getUserDefaulLog(this)+"|"+"onSensorChanged() 초기값이 현재들어온값보다 커서 초기화 됨 초기값 :"+initStepCount +", 현재 들어온 값:"+currentStepCount);
                    }
                }
                /*사용자 로그 남기기*/
                if(ProjectManager.isUserSendLog()){
                    ProjectManager.serverLogSave(this, ProjectManager.getUserDefaulLog(this)+"|"+"onSensorChanged() 금일 걸음수 계산 현재 들어온 값 :"+currentStepCount +", 초기값:"+initStepCount);
                }

                /*
                현재 걸음수 계산
                 */
                int addStepCount = currentStepCount - initStepCount;
                PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP, addStepCount);


                int todayStepCount = ProjectManager.getTodayFootStepValue();
                // 알림 업데이트
                updateNotification("걸음 수: " + todayStepCount);

                /*사용자 로그 남기기*/
                if(ProjectManager.isUserSendLog()){
                    ProjectManager.serverLogSave(this, ProjectManager.getUserDefaulLog(this)+"|"+"onSensorChanged() 금일 걸음 수 최종 : "+todayStepCount);
                }

                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PEDOMETER_STEP_TRACKING));
                // 실제 걸음수 기준으로 500보 이상 변화했을 때만 서버 동기화
                if(lastSyncedStepCount < 0 || (todayStepCount - lastSyncedStepCount) >= 500){
                    lastSyncedStepCount = todayStepCount;
                    NetworkData params = new NetworkData();
                    params.func_type = "foot_tracking";
                    params.foot_value = ""+todayStepCount;
                    callRetrofit.profile(NetworkConstant.PROFILE_FOOT_TRACKING, params);
                }
            }

        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // 필요시 구현
    }




    private Notification createNotification(String contentText) {

        Intent intent = null;
        intent = new Intent(this, MainActivity.class);
        intent.putExtra("MENU_MOVE","PEDOMETER");
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 1000, intent, PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("머니또 걸음 수 측정중")
                .setContentText(contentText)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentIntent(pendingIntent)
                .setVibrate(null)  // 진동 비활성화
                .setSound(null)               // 알림 소리 비활성화
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build();
    }

    private void updateNotification(String contentText) {
        try {
            Notification notification = createNotification(contentText);
            NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (notificationManager != null) {
                notificationManager.notify(1, notification); // 기존 알림을 갱신
            }
        }catch (Exception err){};

    }



    private void scheduleRestart() {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, StepCounterForegroundService.class);
        PendingIntent pendingIntent = PendingIntent.getService(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        long interval = 10 * 60 * 1000; // 15분 주기
        long triggerAtMillis = System.currentTimeMillis() + interval;

        // 정확도가 필요하지 않은 경우
        alarmManager.setInexactRepeating(AlarmManager.RTC_WAKEUP, triggerAtMillis, interval, pendingIntent);


    }
    @Override
    public void onDestroy() {
        super.onDestroy();
        Debug.showDebug("-------------------->> Foreground service stopped");
        if(sensorManager!=null)sensorManager.unregisterListener(this);  // 센서 리스너 해제
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.cancel(1);
        }
        if(ProjectManager.isLogin()){
            int todayStepCount = ProjectManager.getTodayFootStepValue();
            NetworkData params = new NetworkData();
            params.func_type = "foot_tracking";
            params.foot_value = ""+todayStepCount;
            callRetrofit.profile(NetworkConstant.PROFILE_FOOT_TRACKING, params);
        }

//        // 서비스가 종료되었을 때 다시 시작하도록 설정
//        Intent restartServiceIntent = new Intent(getApplicationContext(), StepCounterForegroundService.class);
//        startService(restartServiceIntent);
//        // AlarmManager로 주기적 재시작 설정
//        scheduleRestart();

    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onNetworkStart(int networkCode) {

    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultJson) {
        if(networkCode == NetworkConstant.PROFILE_FOOT_TRACKING){
            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PEDOMETER_STEP_TRACKING));
        }else if(networkCode == NetworkConstant.PROFILE_TODAY_FOOT){
            if(resultJson.data!=null && !TextUtil.isNull(resultJson.data.today_user_foot_value)){
                int serverVal = TextUtil.getStringToInt(resultJson.data.today_user_foot_value.replace(",",""),0);
                PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP_TMP2,serverVal);
                try {
                    int stepCount = ProjectManager.getTodayFootStepValue();
                    Notification notification = createNotification("걸음 수: "+stepCount);
                    startForeground(1, notification);
                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PEDOMETER_STEP_TRACKING));
                }catch (Exception err){};
            }
        }
    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultJson) {

    }

    public class DateChangeReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (Intent.ACTION_DATE_CHANGED.equals(intent.getAction())) {

                /*사용자 로그 남기기*/
                if(ProjectManager.isUserSendLog()){
                    ProjectManager.serverLogSave(context, ProjectManager.getUserDefaulLog(context)+"|"+"onReceive() 날짜 변경 감지되어 날짜변경");
                }
                // 디바이스의 날짜가 변경될때 호출되는 리시버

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
                }
                startForegroundWithNotification();

            }
        }
    }
}
