package com.univer.catchit.receive;

import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.univer.catchit.service.AlarmScheduler;
import com.univer.catchit.service.StepCounterForegroundService;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.ProjectManager;

public class BootInitWorker extends Worker {

    public BootInitWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        try {
            // 1) 부팅 후 내부 상태 초기화
            PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_INIT_STEP, 0);
            int todayStepCount = ProjectManager.getTodayFootStepValue();
            PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP_TMP, todayStepCount);
            PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP, 0);

            if (ProjectManager.isUserSendLog()) {
                ProjectManager.serverLogSave(
                        context,
                        ProjectManager.getUserDefaulLog(context) + "|" + "부팅되어 걸음 초기값과 오늘 누적된값 초기화(워커)"
                );
            }

            // 2) 매일 리셋 알람 스케줄
            AlarmScheduler.scheduleDailyResetAlarm(context);

            // 3) (선택) 서비스 자동 시작 조건
            //    - 로그인 + 페도미터 화면 여부 유지
            //    - Android 15(API 35)+: BOOT_COMPLETED 경로에서 FGS 시작 금지 → 시작하지 않음
            if (ProjectManager.isLogin() && ProjectManager.isPedometerFrag()) {
                if (Build.VERSION.SDK_INT < 35) {
                    // Android 14 이하에서만 기존처럼 서비스 시작 허용
                    try {
                        Intent serviceIntent = new Intent(context, StepCounterForegroundService.class);
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            context.startForegroundService(serviceIntent);
                        } else {
                            context.startService(serviceIntent);
                        }
                    } catch (Exception ignore) { /* 안전장치 */ }
                }
                // API 35+는 아무 것도 하지 않음 (정책 상 금지)
            }

            return Result.success();
        } catch (Exception e) {
            return Result.retry();
        }
    }
}
