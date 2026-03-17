package com.univer.catchit.service;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;

import com.univer.catchit.receive.ResetAlarmReceiver;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TimeUtil;

import java.util.Calendar;

public class AlarmScheduler {

    public static void scheduleDailyResetAlarm(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        // 자정 시간 설정
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        // 이미 자정을 지났다면 다음 날 자정으로 설정
        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        // PendingIntent 생성
        Intent intent = new Intent(context, ResetAlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // 정확한 알람 등록
        try {
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    pendingIntent
            );
            ProjectManager.serverLogSave(context,"[scheduleDailyResetAlarm]Alarm Register Success - Register Time :" +
                    "" +calendar.getTime()
                 +",Current Time : "   + TimeUtil.calToDateString(Calendar.getInstance(),"yyyy-MM-dd HH:mm:ss"));
        } catch (SecurityException e) {
            ProjectManager.serverLogSave(context,"[scheduleDailyResetAlarm]Alarm Register Fail - Error Message :" +
                    "" +e.getMessage()
                    +",Current Time : "   + TimeUtil.calToDateString(Calendar.getInstance(),"yyyy-MM-dd HH:mm:ss"));
//            Intent systemIntent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
//            context.startActivity(systemIntent); // 사용자 설정 화면으로 이동
        }

    }




}
