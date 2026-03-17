package com.univer.catchit.view.screen.main.activity;

import android.Manifest;
import android.app.Activity;
import android.app.Application;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;


import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.database.MarkerEntity;
import com.univer.catchit.databinding.ActivityMainBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.service.AlarmScheduler;
import com.univer.catchit.service.StepCounterForegroundService;
import com.univer.catchit.service.StepCounterJobService;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;
import com.univer.catchit.view.dialog.DlgAlertHomeAd;
import com.univer.catchit.view.dialog.DlgAlertHomeNotice;
import com.univer.catchit.view.dialog.DlgInitSkinReword;
import com.univer.catchit.view.dialog.DlgMarketingAlarm;
import com.univer.catchit.view.dialog.DlgPermissionNotificationWarning2;
import com.univer.catchit.view.dialog.DlgPermissionNotificationWarning3;
import com.univer.catchit.view.screen.main.fragment.FragmentMainBenefit;
import com.univer.catchit.view.screen.main.fragment.FragmentMainHome;
import com.univer.catchit.view.screen.main.fragment.FragmentMainPayment;
import com.univer.catchit.view.screen.main.fragment.FragmentMainPet;
import com.univer.catchit.view.screen.main.fragment.FragmentMainPetDogam;
import com.univer.catchit.view.screen.main.fragment.FragmentMy;
import com.univer.catchit.view.screen.main.fragment.FragmentPedometer;
import com.univer.catchit.view.screen.splash.activity.SplashActivity;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyAccountSetting;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.Executors;

import droom.daro.core.listener.DaroLightPopupAdListener;
import droom.daro.core.listener.DaroLightPopupAdLoaderListener;
import droom.daro.core.model.DaroAdDisplayFailError;
import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroLightPopupAd;


public class MainActivity extends BaseActivity {

    public static final int JOB_ID = 1;

    private LinearLayoutCompat[] bottomLayout;
    private FrameLayout[] centerLayout;

    private ActivityMainBinding binding;
    public int mainIdx = 0;

    private NetworkData mainData;
    private NetworkData paymentCompleteInfo;
    private NetworkData pushData;

    private FragmentMainHome fragmentMainHome;
    private FragmentPedometer fragmentPedometer;
    private FragmentMainPayment fragmentMainPayment;
    private FragmentMy fragmentMy;
    private FragmentMainPet fragmentMainPet;
    private FragmentMainBenefit fragmentMainBenefit;
    private FragmentMainPetDogam fragmentMainPetDogam;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        setContentView(binding.getRoot());

        /*메인진입시 걸음수 데이터 저장 처리 */
        NetworkData params = new NetworkData();
        params.func_type = "foot_tracking";
        params.foot_value = ""+ProjectManager.getTodayFootStepValue();
        callRetrofit.profile(NetworkConstant.PROFILE_FOOT_TRACKING, params);
        // 자정 알람 스케줄 설정
        AlarmScheduler.scheduleDailyResetAlarm(this);

        mainData = (NetworkData) getIntent().getSerializableExtra(DefineUtil.INTENT_KEY.DATA);

         /*
        푸시에서 왔는지 체크
         */
        pushData = (NetworkData) getIntent().getSerializableExtra("pushData");


        init();
        uiRefresh();
        checkFindMessageShow();
        if(pushData == null){
            checkExistPet();
            checkPopup();
            checkAdPopup();
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    checkMarketringAgreePopup();
                }
            },500);

        }


        if(pushData!=null && !TextUtil.isNull(pushData.push_type)){
            Debug.showDebug("--------->>"+pushData.push_type);
            if(pushData.push_type.equals("foot_menu")){
                uiHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
//                        mainIdx = 1;
//                        uiRefresh();
                        goSubTypeAct(DefineUtil.SUB_TYPE.PEDOMETER,null,false);
                    }
                },100);
            }
            else if(pushData.push_type.equals("coupang_menu")){
                uiHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
//                        mainIdx = 1;
//                        uiRefresh();
                        goSubTypeAct(DefineUtil.SUB_TYPE.BUTTON_PRESS,null,false);
                    }
                },100);
            }
            else if(pushData.push_type.equals("inquiry")){
                uiHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        NetworkData networkData = new NetworkData();
                        networkData.selectPos = 1;
                        goSubTypeAct(DefineUtil.SUB_TYPE.MY_INQUIRY, networkData,false);
                    }
                },100);

            }
            else if(pushData.push_type.equals("notice")){
                uiHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        NetworkData networkData = new NetworkData();
                        networkData.board_id =  pushData.refer_id;
                        goSubTypeAct(DefineUtil.SUB_TYPE.MY_NOTICE,networkData,false);
                        pushData = null;
                    }
                },100);

            }
            else if(pushData.push_type.equals("my_use_breakdown")){
                uiHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        goSubTypeAct(DefineUtil.SUB_TYPE.MY_PAYMENT_BREAKDOWN,null,false);
                        pushData = null;
                    }
                },100);
            }
            else if(pushData.push_type.equals("point")){
                uiHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        goSubTypeAct(DefineUtil.SUB_TYPE.MY_POINT_BREAKDOWN,null,false);
                        pushData = null;
                    }
                },100);
            }
            else if(pushData.push_type.equals("my_product")){
                uiHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        goSubTypeAct(DefineUtil.SUB_TYPE.MY_PRODUCT,null,false);
                        pushData = null;
                    }
                },100);
            }
            else if(pushData.push_type.equals("pet_menu")){
                uiHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mainIdx = 3;
                        uiRefresh();
                    }
                },100);
            }
            else if(pushData.push_type.equals("invite")){
                uiHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        goSubTypeAct(DefineUtil.SUB_TYPE.MY_FRIEND_INVITE_LIST,null,false);
                        pushData = null;
                    }
                },100);

            }
        }

        String menuMoveVal = getIntent().getStringExtra("MENU_MOVE");
        if(!TextUtil.isNull(menuMoveVal)){
            if(menuMoveVal.equals("PEDOMETER")){
                uiHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mainIdx = 1;
                        uiRefresh();
                    }
                },100);
            }
        }


        buzzilUserReg();
//        loadInterstitialAd();

// 2초 후 백그라운드 마커 전체 동기화 실행
        new Handler(Looper.getMainLooper()).postDelayed(this::startBackgroundMarkerSync, 2000);

    }

    private void startBackgroundMarkerSync() {
        String value = PrefUtil.getInstance().getStringPreference(DefineUtil.PREFKEY.MARKER_LAST_UPDATE);
        Debug.showDebug("----------------------------------------------MARKER_LAST_UPDATE>>"+value);
        if(!TextUtil.isNull(value)){
                Debug.showDebug("백그라운드 마커 동기화 시작");
                NetworkData params = new NetworkData();
                params.func_type = "update_marker_info";
                params.upt_date = value;
                // 서버에서 전체 마커 정보를 가져오는 API 호출
                callRetrofit.marker(NetworkConstant.MARKER_UPDATE_INFO, params);
        }else{
            Debug.showDebug("백그라운드 전체 마커 동기화 시작안해도됨");
        }
//        String value2 = ProjectManager.getContsValue("marker_last_update");
//        if(!TextUtil.isNull(value2)){
//            if(!value2.equals(value)){
//                Debug.showDebug("백그라운드 전체 마커 동기화 시작");
//                NetworkData params = new NetworkData();
//                params.func_type = "all_marker_info";
//                // 서버에서 전체 마커 정보를 가져오는 API 호출
//                callRetrofit.marker(NetworkConstant.MARKER_ALL_INFO, params);
//            }else{
//                Debug.showDebug("백그라운드 전체 마커 동기화 시작안해도됨");
//            }
//
//        }


    }

    private void checkExistPet(){
        NetworkData userInfo = ProjectManager.getUserInfo();
        if(userInfo!=null && !TextUtil.isNull(userInfo.my_basic_pet_receive_yn) &&
                userInfo.my_basic_pet_receive_yn.equals("n")){
            goOnBoardingAct();
        }
    }

    private void checkMarketringAgreePopup(){
        NetworkData userInfo = ProjectManager.getUserInfo();
        if(!TextUtil.isNull(userInfo.marketing_agree_confirm_yn) && userInfo.marketing_agree_confirm_yn.equals("n")){
            DlgMarketingAlarm dlgMarketingAlarm = new DlgMarketingAlarm();
            dlgMarketingAlarm.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                        NetworkData info = new NetworkData();
                        info.func_type = "update";
                        info.marketing_agree_yn = "y";
                        callRetrofit.profile(NetworkConstant.PROFILE_UPDATE,info);
                    }else if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                        NetworkData info = new NetworkData();
                        info.func_type = "update";
                        info.marketing_agree_yn = "n";
                        callRetrofit.profile(NetworkConstant.PROFILE_UPDATE,info);
                    }
                }
            });
            dialogShow(dlgMarketingAlarm,"DLG_MARKETING_ALARM");
        }
    }

    private void checkAdPopup(){
        String key = "AD_KEY_"+ TimeUtil.calToDateString(Calendar.getInstance());
        String value = PrefUtil.getInstance().getStringPreference(key);
        if(TextUtil.isNull(value)){
//            if(ProjectManager.isDaro()){
//
//            }else{
//                DlgAlertHomeAd dlgAlertHomeAd = new DlgAlertHomeAd();
//                dlgAlertHomeAd.setDialogSetting(new DialogListener() {
//                    @Override
//                    public void onSendDlgData(DlgData dlgData) {
//
//                    }
//                });
//                dialogShow(dlgAlertHomeAd,"DLG_ALERT_HOME_AD");
//            }


            if(DefineUtil.mainLightAd!=null){
                Debug.showDebug("===========================>>이미 로드");
                DefineUtil.mainLightAd.show(MainActivity.this);
            }else{
                Debug.showDebug("===========================>>신규 로드");
                ProjectManager.setDaroLightPopup(this,
                        "0fd8708a-b5d9-41ec-8ed0-e888dcf78101",
                        "moneyto_aos_lightpopup", new DaroLightPopupAdLoaderListener() {
                            @Override
                            public void onAdLoadSuccess(@NonNull DaroLightPopupAd ad, @NonNull DaroAdInfo daroAdInfo) {
                                Debug.showDebug("lightpopup - success");
                                ad.setListener(new DaroLightPopupAdListener() {
                                    @Override
                                    public void onAdImpression(DaroAdInfo adInfo) {
                                        Debug.showDebug("lightpopup - impression");
                                    }

                                    @Override
                                    public void onAdClicked(DaroAdInfo adInfo) {
                                        Debug.showDebug("lightpopup - clicked");
                                    }

                                    @Override
                                    public void onShown(DaroAdInfo adInfo) {
                                        Debug.showDebug("lightpopup - onShown");
                                    }

                                    @Override
                                    public void onFailedToShow(DaroAdInfo adInfo, DaroAdDisplayFailError error) {
                                        Debug.showDebug("lightpopup - onFailedToShow");
                                    }

                                    @Override
                                    public void onDismiss(DaroAdInfo adInfo) {
                                        Debug.showDebug("lightpopup - onDismiss");
                                        ad.destroy();
                                    }
                                });

                                ad.show(MainActivity.this);
                            }

                            @Override
                            public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                                Debug.showDebug("lightpopup - fail : " + daroAdLoadError.getMessage());
                            }
                        });
            }



        }




    }
    private void checkPopup(){
        NetworkData params = new NetworkData();
        params.func_type = "select_popup";
        params.os = "android";
        callRetrofit.board(NetworkConstant.BOARD_SELECT_POPUP, params);
    }



    private void checkFindMessageShow(){
        if(mainData!=null && mainData.isFindComplete){
            String lastLoginTitle = PrefUtil.getInstance().getStringPreference(DefineUtil.PREFKEY.LAST_LOGIN_TITLE);
            if(!TextUtil.isNull(lastLoginTitle)){
                NetworkData userInfo = ProjectManager.getUserInfo();
                String toastMessage = userInfo.name+"님";
                if(!lastLoginTitle.equals("전화번호"))toastMessage += lastLoginTitle +" 계정으로 로그인 했어요.";
                else toastMessage += lastLoginTitle +"로 로그인 했어요.";
                Debug.customPushToast(MainActivity.this, toastMessage, userInfo.name+"님", Gravity.BOTTOM,(int)(DefineUtil.DESTINY * 110));
            }
        }
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this);
    }

    @Override
    public void init() {

        // 백버튼 컨트롤을 위한 OnBackPressedCallback 설정
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (mainIdx != 0) {
                    // mainIdx가 0이 아닐 때, EventBus로 이벤트를 전송
                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.MAIN_HOME));
                }
                else {
                    fragmentMainHome.onBack();
                }
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
        bottomLayout = new LinearLayoutCompat[5];
        centerLayout = new FrameLayout[5];


        bottomLayout[0] = binding.llMenuHome;
        bottomLayout[1] = binding.llMenuBenefit;
        bottomLayout[2] = binding.llMenuPayment;
        bottomLayout[3] = binding.llMenuPet;
        bottomLayout[4] = binding.llMenuMy;

        centerLayout[0]  = binding.container;
        centerLayout[1]  = binding.container1;
        centerLayout[2]  = binding.container2;
        centerLayout[3]  = binding.container3;
        centerLayout[4]  = binding.container4;




        int idx = 0;
        for (LinearLayoutCompat layoutCompat : bottomLayout) {
            layoutCompat.setTag(""+idx);
            idx++;
        }
        for (LinearLayoutCompat layoutCompat : bottomLayout){
            layoutCompat.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    String tag = (String) view.getTag();
                    int pos = Integer.parseInt(tag);
                    if(mainIdx!=pos){
                        mainIdx = pos;
                        uiRefresh();
                    }

                }
            });
        }
        if(ProjectManager.isPedometerFrag()){
            Debug.showDebug("---------------------------->> ON");
            scheduleJob();
        }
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

        for(LinearLayoutCompat layout:bottomLayout)layout.setSelected(false);
        for(FrameLayout layout:centerLayout)layout.setVisibility(View.GONE);
        bottomLayout[mainIdx].setSelected(true);
        centerLayout[mainIdx].setVisibility(View.VISIBLE);
//        showStatusBar();
//        initView();


        switch (mainIdx){
            case 0:
                initView();
                if(fragmentMainHome == null){
                    fragmentMainHome = new FragmentMainHome();
                    fragmentMainHome.setData(pushData);
                    switchContent(fragmentMainHome, R.id.container, false, false);
                }else{
                    fragmentMainHome.resume();
                }

//                uiHandler.postDelayed(new Runnable() {
//                    @Override
//                    public void run() {
//                        initView();
//                    }
//                },300);

                break;
            case 1:
                updateStatusBarColor("#f3f4f6");
//                if(fragmentPedometer ==null){
//                    fragmentPedometer =new FragmentPedometer();
//                    switchContent(fragmentPedometer, R.id.container1, false, false);
//                }else{
//                    fragmentPedometer.onStart();
//                }
                    fragmentMainBenefit =new FragmentMainBenefit();
                    switchContent(fragmentMainBenefit, R.id.container1, false, false);
                break;
            case 2:
                updateStatusBarColor("#f3f4f6");
                if(fragmentMainPayment ==null){
                    fragmentMainPayment =new FragmentMainPayment();
                    fragmentMainPayment.setData(paymentCompleteInfo);
                    switchContent(fragmentMainPayment, R.id.container2, false, false);
                }else{
                    fragmentMainPayment.setData(paymentCompleteInfo);
                    fragmentMainPayment.onStart();
                }

                break;
            case 3:
                updateStatusBarColor("#ffffff");
                fragmentMainPetDogam = new FragmentMainPetDogam();
                switchContent(fragmentMainPetDogam, R.id.container3, false, false);
//                if(pushData!=null){
//                    paymentCompleteInfo = new NetworkData();
//                    paymentCompleteInfo.pet_id = pushData.refer_id;
//                    pushData = null;
//                }
//                updateStatusBarColor("#f8f8f8");
//                if(fragmentMainPet == null){
//                    fragmentMainPet = new FragmentMainPet();
//                    fragmentMainPet.setData(paymentCompleteInfo);
//                    switchContent(fragmentMainPet, R.id.container3, false, false);
//                }else {
//                    fragmentMainPet.setData(paymentCompleteInfo);
//                    fragmentMainPet.isRefresh = true;
//                    if(fragmentMainPet.isVisible() && paymentCompleteInfo!=null)fragmentMainPet.selectPos = -1;
//                    if(paymentCompleteInfo==null)fragmentMainPet.selectPos = -1;
//                    fragmentMainPet.onStart();
//                }
//                if(paymentCompleteInfo!=null)paymentCompleteInfo = null;
                break;
            case 4:
                updateStatusBarColor("#ffffff");
                if(fragmentMy ==null){
                    fragmentMy = new FragmentMy();
                    switchContent(fragmentMy, R.id.container4, false, false);
                }
                else{
                    fragmentMy.onStart();
                }

                break;
        }


    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        NetworkData pushData = (NetworkData) intent.getSerializableExtra("pushData");
        /*예외처리*/
        if(pushData!=null && !TextUtil.isNull(pushData.push_type) ){
            if(pushData.push_type.equals("foot_menu")){
                if(mainIdx!=1){
                    /*현재 만보기화면이 아니기 떄문에 만보기 화면으로 이동처리 */
                    uiHandler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
//                            mainIdx = 1;
//                            uiRefresh();
                            goSubTypeAct(DefineUtil.SUB_TYPE.PEDOMETER,null,false);
                        }
                    },100);
                }/*현재 만보기화면이라면 별다른 처리가 없어도됨*/
            }
            else if(pushData.push_type.equals("coupang_menu")){
                if(mainIdx!=1){
                    /*현재 만보기화면이 아니기 떄문에 만보기 화면으로 이동처리 */
                    uiHandler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
//                            mainIdx = 1;
//                            uiRefresh();
                            goSubTypeAct(DefineUtil.SUB_TYPE.BUTTON_PRESS,null,false);
                        }
                    },100);
                }/*현재 만보기화면이라면 별다른 처리가 없어도됨*/
            }
            else if(pushData.push_type.equals("inquiry")){
                uiHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        NetworkData networkData = new NetworkData();
                        networkData.selectPos = 1;
                        goSubTypeAct(DefineUtil.SUB_TYPE.MY_INQUIRY, networkData,false);
                    }
                },100);
            }
            else if(pushData.push_type.equals("notice")){
                uiHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        NetworkData networkData = new NetworkData();
                        networkData.board_id =  pushData.refer_id;
                        goSubTypeAct(DefineUtil.SUB_TYPE.MY_NOTICE,networkData,false);
                    }
                },100);
            }
            else if(pushData.push_type.equals("my_use_breakdown")){
                uiHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        goSubTypeAct(DefineUtil.SUB_TYPE.MY_PAYMENT_BREAKDOWN,null,false);
                    }
                },100);
            }
            else if(pushData.push_type.equals("point")){
                uiHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        goSubTypeAct(DefineUtil.SUB_TYPE.MY_POINT_BREAKDOWN,null,false);
                    }
                },100);
            }
            else if(pushData.push_type.equals("my_product")){
                uiHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        goSubTypeAct(DefineUtil.SUB_TYPE.MY_PRODUCT,null,false);
                    }
                },100);
            }
            else if(pushData.push_type.equals("pet_menu")){
                this.pushData = pushData;
                uiHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mainIdx = 3;
                        uiRefresh();
                    }
                },100);
            }
            else if(pushData.push_type.equals("invite")){
                this.pushData = pushData;
                uiHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        goSubTypeAct(DefineUtil.SUB_TYPE.MY_FRIEND_INVITE_LIST,null,false);
                    }
                },100);

            }
            else{
                if(mainIdx!=0){
                    this.pushData = pushData;
                    uiHandler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            mainIdx = 0;
                            uiRefresh();
                        }
                    },100);
                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PUSH_SEND,pushData));
                }else{
                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PUSH_SEND,pushData));
                }
            }

        }


    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode,resultData);
        if(networkCode == NetworkConstant.BOARD_SELECT_POPUP){
            NetworkData noticeInfo = null;
            ArrayList<NetworkData> noticeList =resultData.list;
            if(noticeList!=null && noticeList.size()>0){
                for(NetworkData item : noticeList){
                    String key = "NOTICE_KEY_"+item.board_id;
                    String reShowFlag = PrefUtil.getInstance().getStringPreference(key);
                    if(TextUtil.isNull(reShowFlag)){
                        noticeInfo = item;
                        break;
                    }
                }
                if(noticeInfo!=null){
                    DlgAlertHomeNotice dlgAlertHomeNotice = new DlgAlertHomeNotice();
                    dlgAlertHomeNotice.setDialogSetting(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {

                        }
                    },noticeInfo);
                    dialogShow(dlgAlertHomeNotice,"DLG_ALERT_HOME_NOTICE");
                }
            }
        }
        if(networkCode == NetworkConstant.MARKER_UPDATE_INFO){
            if (resultData.list != null && !resultData.list.isEmpty()) {
                String lastDate = resultData.list.get(0).upt_date;
                // DB 작업은 무거우므로 별도 스레드에서 실행
                Executors.newSingleThreadExecutor().execute(() -> {
                    // 1. NetworkData 리스트를 Entity 리스트로 변환 (기존에 만든 매핑 함수 활용)
                    List<MarkerEntity> serverEntities = convertToEntityList(resultData.list);
                    Debug.showDebug("백그라운드 동기화 개수"+ serverEntities.size());

                    // 2. DAO의 트랜잭션 메서드를 통해 변경된 건만 업데이트
                    db.markerDao().updateChangedMarkers(serverEntities);

                    Debug.showDebug("백그라운드 동기화 완료");
                    if(!TextUtil.isNull(lastDate)){
                        PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.MARKER_LAST_UPDATE,lastDate);
                    }

                    // 3. (선택사항) 현재 화면의 마커를 즉시 갱신하고 싶을 때
                    runOnUiThread(() -> {
                        Debug.showDebug("MainActivity: UI 리프레시 이벤트 전송함");
                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.MARKER_REFRESH_UI));
                    });
                });
            }else{
                Debug.showDebug("----------------------------동기화 작업할 데이터가 존재하지 않음>>");
            }
        }
        if (networkCode == NetworkConstant.MARKER_ALL_INFO) {
            PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.MARKER_LAST_UPDATE, ProjectManager.getContsValue("marker_last_update"));
            if (resultData.list != null && !resultData.list.isEmpty()) {
                // DB 작업은 무거우므로 별도 스레드에서 실행
                Executors.newSingleThreadExecutor().execute(() -> {
                    // 1. NetworkData 리스트를 Entity 리스트로 변환 (기존에 만든 매핑 함수 활용)
                    List<MarkerEntity> serverEntities = convertToEntityList(resultData.list);

                    // 2. DAO의 트랜잭션 메서드를 통해 변경된 건만 업데이트
                    db.markerDao().updateChangedMarkers(serverEntities);

                    Debug.showDebug("백그라운드 동기화 완료");

                    // 3. (선택사항) 현재 화면의 마커를 즉시 갱신하고 싶을 때
                    runOnUiThread(() -> {
                        Debug.showDebug("MainActivity: UI 리프레시 이벤트 전송함");
                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.MARKER_REFRESH_UI));
                    });
                });
            }
        }
    }
    /**
     * 서버 응답 데이터(NetworkData)를 로컬 DB 엔티티(MarkerEntity)로 변환
     */
    private List<MarkerEntity> convertToEntityList(List<NetworkData> networkList) {
        List<MarkerEntity> entityList = new ArrayList<>();
        if (networkList == null) return entityList;

        for (NetworkData data : networkList) {
            MarkerEntity entity = new MarkerEntity();

            // 1. 필수 값 및 기본 정보
            entity.markerId = data.marker_id; // PrimaryKey
            entity.name = data.name;
            entity.latitude = data.latitude;
            entity.longitude = data.longitude;
            entity.address = data.address;
            entity.addressDetail = data.address_detail;
            entity.postCode = data.post_code;
            entity.markerType = data.marker_type;
            entity.christmasbellYn = data.christmasbell_yn;
            entity.state = data.state;
            entity.registerType = data.register_type;

            // 2. 포인트 및 숫자 관련 정보 (모두 String으로 변환)
            entity.point = String.valueOf(data.point);
            entity.maxPerson = String.valueOf(data.max_person);
            entity.maxPet = String.valueOf(data.max_pet);
            entity.personPoint = String.valueOf(data.person_point);
            entity.petPoint = String.valueOf(data.pet_point);

            // 3. 날짜 및 시간 정보
            entity.startDate = data.start_date;
            entity.endDate = data.end_date;
            entity.regDate = data.reg_date;
            entity.uptDate = data.upt_date;

            // 4. 매장(Store) 및 링크 정보
            entity.business = data.business;
            entity.storeUrl = data.store_url;
            entity.offerwallUrl = data.offerwall_url;
            entity.storeLogoImageId = String.valueOf(data.store_logo_image_id);
            entity.storeMainImageIds = data.store_main_image_ids;
            entity.storeInformationImageId = String.valueOf(data.store_information_image_id);
            entity.storeInformation = data.store_information;
            entity.storeTimeInfo = data.store_time_info;
            entity.storeHolidayInfo = data.store_holiday_info;

            // 5. 기타 이미지 및 마이그레이션 정보
            entity.firstimage = data.firstimage;
            entity.firstimage2 = data.firstimage2;
            entity.memo = data.memo;
            entity.useYn = data.use_yn;
            entity.contentid = data.contentid;
            entity.migrationYn = data.migration_yn;

            entityList.add(entity);
        }
        return entityList;
    }

    @Override
    public void onNetworkStart(int networkCode) {
        if(networkCode!= NetworkConstant.MARKER_ALL_INFO && networkCode != NetworkConstant.MARKER_UPDATE_INFO){
            super.onNetworkStart(networkCode);
        }

    }


    @Override
    public void onNetworkFail(int networkCode, NetworkJson data) {
        super.onNetworkFail(networkCode,data);

    }

    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.MY_MENU_CLICK){
            int subType = (int) event.getData();
            switch (subType){
                case DefineUtil.SUB_TYPE.MY_ACCOUNT_SETTING:
                    switchContent(new FragmentMyAccountSetting(), R.id.container, true, false);
                    break;
            }

        }else if(event.getEvent() == EventData.EVENTBUS_TYPE.WITHDRAWAL_FINISH_GO_PAYMENT){
            mainIdx = 2;
            uiRefresh();
        }else if(event.getEvent() == EventData.EVENTBUS_TYPE.WITHDRAWAL_FINISH_GO_HOME){
            uiHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    mainIdx = 0;
                    uiRefresh();
                    if(fragmentMainHome!=null){
                        fragmentMainHome.showNoWithdrawalWelcome();
                    }
                }
            },100);

        }else if(event.getEvent() == EventData.EVENTBUS_TYPE.PAYMENT_COMPLETE_GO_PET){
            uiHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    mainIdx = 3;
                    paymentCompleteInfo = (NetworkData) event.getData();
                    uiRefresh();
                }
            },100);

        }
        else if(event.getEvent() == EventData.EVENTBUS_TYPE.PAYMENT_COMPLETE_GO_PET_CLOSE){
            uiHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    mainIdx = 2;
                    paymentCompleteInfo = (NetworkData) event.getData();
                    uiRefresh();
                }
            },100);

        }
        else if(event.getEvent() == EventData.EVENTBUS_TYPE.PEDOMETER_GO){
            uiHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    mainIdx = 1;
                    uiRefresh();
                }
            },100);
        }else if(event.getEvent() == EventData.EVENTBUS_TYPE.MAIN_HOME){
            uiHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    mainIdx = 0;
                    uiRefresh();
                }
            },100);
        }else if(event.getEvent() == EventData.EVENTBUS_TYPE.NETWORK_CONNECT_FAIL){
            //showNetrworkErrorPopup();
        }
    }




    public void initView(){
        //-------> 화면 전체 보여주기 처리
        int uiOption = getWindow().getDecorView().getSystemUiVisibility();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        getWindow().setStatusBarColor(getResources().getColor(android.R.color.transparent));
        uiOption |= View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
        uiOption |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        getWindow().getDecorView().setSystemUiVisibility(uiOption);
    }
    //-------> 상태바 다시 나타나게 하기 처리
    private void showStatusBar() {
        int uiOption = getWindow().getDecorView().getSystemUiVisibility();
        // 상태바 관련 플래그 제거
        uiOption &= ~View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
        uiOption &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;

        // 시스템 UI 가시성 업데이트
        getWindow().getDecorView().setSystemUiVisibility(uiOption);

        // 상태바 색상 복원 (원하는 색상으로 변경 가능)
        getWindow().setStatusBarColor(getResources().getColor(android.R.color.black)); // 또는 다른 색상
    }




    //알림 권한 확인
    public void notificationPermissionCheckStart(String petImageUrl){

        if(TextUtil.isNull(petImageUrl))return;
        boolean isFirstPetPermissionCheck = PrefUtil.getInstance().getBooleanPreference(DefineUtil.PREFKEY.FIRST_SNED_PET_NOTIFICATION_PERMISSION);
        if(!isFirstPetPermissionCheck){
            PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.FIRST_SNED_PET_NOTIFICATION_PERMISSION,true);
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        // 안드로이드 13 이상에서 알림 권한 요청
                        if (!checkNotificationPermission()) {
                            DlgPermissionNotificationWarning3 dlgPermissionNotificationWarning = new DlgPermissionNotificationWarning3();
                            dlgPermissionNotificationWarning.setDialogSetting(new DialogListener() {
                                @Override
                                public void onSendDlgData(DlgData dlgData) {
                                    if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                                        if (ActivityCompat.shouldShowRequestPermissionRationale(MainActivity.this, Manifest.permission.POST_NOTIFICATIONS)) {
                                            // 권한이 거부되었지만 "다시 묻지 않음"을 체크하지 않은 경우
                                            requestNotificationPermission();
                                        } else {
                                            // "다시 묻지 않음" 체크됨: 설정 화면으로 유도
                                            finish();
                                            openAppSettings();
                                        }

                                    }
                                }
                            },petImageUrl);
                            dialogShow(dlgPermissionNotificationWarning,"DLG_PERMISSION_NOTIFICATION_WARNING");
                        }
                    }
                }
            },1000);
        }


    }

    // 알림 권한 확인
    public static final int NOTIFICATION_PERMISSION_REQUEST_CODE = 101;
    public boolean checkNotificationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    // 알림 권한 요청
    public void requestNotificationPermission() {
        // 권한이 거부되었지만 "다시 묻지 않음"을 체크하지 않은 경우
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.POST_NOTIFICATIONS},
                NOTIFICATION_PERMISSION_REQUEST_CODE);
    }

    public void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getPackageName(), null);
        intent.setData(uri);
        startActivity(intent);
    }
}