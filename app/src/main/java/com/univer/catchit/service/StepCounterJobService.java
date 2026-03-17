package com.univer.catchit.service;

import android.app.job.JobParameters;
import android.app.job.JobService;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import com.univer.catchit.utils.Debug;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StepCounterJobService extends JobService {

    @Override
    public boolean onStartJob(JobParameters params) {
        Debug.showDebug("-------------------->> Job started");
        // ForegroundService 시작
        Intent serviceIntent = new Intent(this, StepCounterForegroundService.class);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent);
            } else {
                startService(serviceIntent);
            }

            // JobService에서 할 작업이 없으므로 바로 jobFinished 호출
            // Handler를 사용하여 jobFinished() 호출을 지연
            new android.os.Handler().postDelayed(() -> {
                jobFinished(params, false);
            }, 2000); // 2초 후에 jobFinished() 호출

            // 작업이 비동기로 수행되지 않으므로 false 반환
            return true;
        }catch (Exception err){
// 예외 발생 시 jobFinished 호출하여 작업을 종료
            jobFinished(params, true); // 작업 실패로 true 전달
            return true; // 작업 실패로 false 반환
        }


    }

    @Override
    public boolean onStopJob(JobParameters params) {
        Debug.showDebug("-------------------->> Job stopped");

        try {
            Intent serviceIntent = new Intent(this, StepCounterForegroundService.class);
            stopService(serviceIntent);
        }catch (Exception err){};


        jobFinished(params, false);

        return false;
    }

}
