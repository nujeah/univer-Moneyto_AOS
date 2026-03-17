package com.univer.catchit.receive;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.google.android.gms.auth.api.phone.SmsRetriever;
import com.google.android.gms.common.api.CommonStatusCodes;
import com.google.android.gms.common.api.Status;
import com.univer.catchit.data.EventData;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.TextUtil;


import org.greenrobot.eventbus.EventBus;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MySMSBroadcastReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Debug.showDebug("--onReceive--1");
        if (SmsRetriever.SMS_RETRIEVED_ACTION.equals(intent.getAction())) {
            Debug.showDebug("--onReceive--2");
            Bundle extras = intent.getExtras();
            if(extras == null)return;
            Status status = (Status) extras.get(SmsRetriever.EXTRA_STATUS);
            Debug.showDebug("--onReceive--3--"+status.getStatusCode());
            switch (status.getStatusCode()) {
                case CommonStatusCodes.SUCCESS:
                    // Get SMS message contents
                    String message = (String) extras.get(SmsRetriever.EXTRA_SMS_MESSAGE);
                    Debug.showDebug("-----ㅡmessage"+message);
                    if(!TextUtil.isNull(message)){
                        // 정규 표현식 패턴: 대괄호 안의 숫자 6자리
                        Pattern pattern = Pattern.compile("\\[([0-9]{6})\\]");
                        Matcher matcher = pattern.matcher(message);

                        if (matcher.find()) {
                            String code = matcher.group(1);
                            if(!TextUtil.isNull(code)){
                                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.SEND_SMS_CODE,code));
                            }
                        }
                    }
                    break;
                case CommonStatusCodes.TIMEOUT:
                    break;
            }
        }
    }
}