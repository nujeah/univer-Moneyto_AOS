package com.univer.catchit.receive;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;

import androidx.work.OneTimeWorkRequest;
import androidx.work.OutOfQuotaPolicy;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

import com.univer.catchit.receive.BootInitWorker;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || TextUtils.isEmpty(intent.getAction())) return;
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;

        // 부팅 직후: 워커로 위임 (시스템 안착 시간 고려해 약간 지연)
        OneTimeWorkRequest work = new OneTimeWorkRequest.Builder(BootInitWorker.class)
                .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST) // 쿼터 부족 시 일반 작업으로
                .build();

        WorkManager.getInstance(context).enqueue(work);
    }
}
