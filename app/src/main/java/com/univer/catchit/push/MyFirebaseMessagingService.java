package com.univer.catchit.push;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.os.Build;
import android.os.Vibrator;

import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.univer.catchit.R;
import com.univer.catchit.service.StepCounterForegroundService;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;
import com.univer.catchit.view.screen.main.activity.BridgeActivity;
import com.univer.catchit.view.screen.main.activity.MainActivity;
import com.univer.catchit.view.screen.splash.activity.SplashActivity;


import org.greenrobot.eventbus.EventBus;

import java.util.Calendar;
import java.util.Map;


/**
 * Created by luxi on 2017. 9. 4..
 */

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private String message;
    private String pushType;
    private int notificationId;
    private String title;
    private String referId;


    @Override
    public void onCreate() {
        super.onCreate();


    }

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        notificationId = (int) System.currentTimeMillis();

        if(remoteMessage == null) {
            return;
        }
        Debug.showDebug("---------------------------->> "+ remoteMessage.toString());
        Map<String, String> data = remoteMessage.getData();
        message     = null;
        pushType    = null;
        title       = null;
        referId     = null;

        if(data.containsKey("message")) message = data.get("message");
        if(data.containsKey("title")) title = data.get("title");
        if(data.containsKey("pushType")) pushType = data.get("pushType");
        if(data.containsKey("referId")) referId = data.get("referId");

        Debug.showDebug("--------------------------pushType>>"+pushType);
        Debug.showDebug("--------------------------referId>>"+referId);

//        if(!TextUtil.isNull(pushType) && pushType.equals("LIVE")){
//            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.LIVE_PUSH));
//        }

        if(!TextUtil.isNull(pushType) && pushType.equals("foot_init")){
            String today     = TimeUtil.calToDateString(Calendar.getInstance());
            //걸음수 초기화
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

            if(ProjectManager.isLogin() && ProjectManager.isPedometerFrag()){
                ProjectManager.serverLogSaveForce(this,"[푸시 걸음수 초기화]"
                        +" , 현재 시각 : "
                        +TimeUtil.calToDateString(Calendar.getInstance(),"yyyy-MM-dd HH:mm:ss")
                        +" , 기본정보 :"+ProjectManager.getUserDefaulLog(this));
                // 서비스 시작
                Intent serviceIntent = new Intent(this, StepCounterForegroundService.class);
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(serviceIntent);
                    } else {
                        startService(serviceIntent);
                    }
                }catch (Exception err){
                    ProjectManager.serverLogSaveForce(this,"[푸시 걸음수 초기화 에러]"
                            + err.toString()
                            +" , 현재 시각 : "
                            +TimeUtil.calToDateString(Calendar.getInstance(),"yyyy-MM-dd HH:mm:ss")
                            +" , 기본정보 :"+ProjectManager.getUserDefaulLog(this));
                }
            }
        }else{
            sendNotification();
        }
    }


    NotificationManager nm;
    private NotificationCompat.Builder mCompatBuilder;
    private NotificationCompat.BigPictureStyle bigStyle;
    private NotificationCompat.BigTextStyle bigTextStyle;

    private void sendNotification() {

//        try {
//            Vibrator vib = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
//            vib.vibrate(1000);
//        }catch (Exception err){
//        }
//        Ringtone r = RingtoneManager.getRingtone(MyFirebaseMessagingService.this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION));
//        r.play();

        nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if(Build.VERSION.SDK_INT >=26){
            NotificationChannel mCannel = new NotificationChannel("MoneyToAlarm","MoneyToPushAlarm", NotificationManager.IMPORTANCE_HIGH);
            nm.createNotificationChannel(mCannel);
            mCompatBuilder = new NotificationCompat.Builder(MyFirebaseMessagingService.this,mCannel.getId());
        }else{
            mCompatBuilder = new NotificationCompat.Builder(MyFirebaseMessagingService.this, "MoneyToAlarm");
        }
        mCompatBuilder.setSmallIcon(R.mipmap.ic_launcher);
        mCompatBuilder.setTicker(getString(R.string.app_name));
        mCompatBuilder.setContentTitle(title);
        mCompatBuilder.setWhen(System.currentTimeMillis());
        mCompatBuilder.setDefaults(Notification.DEFAULT_ALL);

        mCompatBuilder.setContentIntent(getPendingIntent());
        mCompatBuilder.setAutoCancel(true);
        mCompatBuilder.setContentText(message);
        mCompatBuilder.setPriority(Notification.PRIORITY_HIGH);
        bigTextStyle = new NotificationCompat.BigTextStyle(mCompatBuilder);
        bigTextStyle.bigText(message);
        mCompatBuilder.setStyle(bigTextStyle);
        nm.notify(notificationId, mCompatBuilder.build());
    }

    public PendingIntent getPendingIntent() {
        Intent intent = null;
        if(!TextUtil.isNull(pushType) &&
                (pushType.equals("main") ||
                        pushType.equals("main_point") ||
                        pushType.equals("inquiry") ||
                        pushType.equals("notice") ||
                        pushType.equals("foot_menu") ||
                        pushType.equals("coupang_menu") ||
                        pushType.equals("pet_menu") ||
                        pushType.equals("my_product") ||
                        pushType.equals("my_use_breakdown") ||
                        pushType.equals("point") ||
                        pushType.equals("invite")
                )
        ){
            Debug.showDebug("-------------------------->> main");
            Debug.showDebug("-------------------------->> main : " +pushType);
            Debug.showDebug("-------------------------->> main : " +referId);
            intent = new Intent(this, BridgeActivity.class);
            intent.putExtra("PUSH_TYPE",pushType);
            intent.putExtra("REFER_ID",referId);
        }else{
            Debug.showDebug("-------------------------->> spalsh");
            intent = new Intent(this, SplashActivity.class);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, (int) System.currentTimeMillis(), intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        return pendingIntent;
    }




}
