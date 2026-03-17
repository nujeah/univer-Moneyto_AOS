package com.univer.catchit.view.screen.main.activity;

import android.app.ActivityManager;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;

import androidx.appcompat.widget.LinearLayoutCompat;

import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.ActivityMainBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.service.StepCounterJobService;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;
import com.univer.catchit.view.dialog.DlgAlertHomeAd;
import com.univer.catchit.view.dialog.DlgAlertHomeNotice;
import com.univer.catchit.view.screen.main.fragment.FragmentMainHome;
import com.univer.catchit.view.screen.main.fragment.FragmentMainPayment;
import com.univer.catchit.view.screen.main.fragment.FragmentMainPet;
import com.univer.catchit.view.screen.main.fragment.FragmentMy;
import com.univer.catchit.view.screen.main.fragment.FragmentPedometer;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyAccountSetting;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;


public class BridgeActivity extends BaseActivity {



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

         /*
        푸시에서 왔는지 체크
         */
        String pushType = getIntent().getStringExtra("PUSH_TYPE");
        String referId  =   getIntent().getStringExtra("REFER_ID");

        Debug.showDebug("---------------------BridgeActivity.push_type>>"+pushType);
        Debug.showDebug("---------------------BridgeActivity.refer_id>>"+referId);

        NetworkData pushInfo = new NetworkData();
        pushInfo.push_type = pushType;
        pushInfo.refer_id = referId;



        if(activityList!=null
                && activityList.size()>1
                && activityList.get(activityList.size()-1) instanceof  BridgeActivity){

            int prevIdx = activityList.size()-2;
            if(activityList.get(prevIdx) instanceof MainActivity){
                Intent intent = new Intent(this, MainActivity.class);
                intent.putExtra("pushData", pushInfo);
                intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }else{
                // MainActivity가 실행 중이지 않을 때
                Intent intent = new Intent(this, MainActivity.class);
                intent.putExtra("pushData", pushInfo);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        }else{
            // MainActivity가 실행 중이지 않을 때
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("pushData", pushInfo);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        }


        finish();
    }








    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void init() {


    }

    @Override
    protected void onResume() {
        super.onResume();

    }

    @Override
    public void dataUpdate() {

    }

    @Override
    public void uiRefresh() {


    }


    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {

    }

    @Override
    public void onNetworkStart(int networkCode) {

    }


    @Override
    public void onNetworkFail(int networkCode, NetworkJson data) {


    }

    @Subscribe
    public void onEvent(final EventData event) {

    }




}