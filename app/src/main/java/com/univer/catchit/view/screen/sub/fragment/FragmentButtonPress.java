package com.univer.catchit.view.screen.sub.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.buzzvil.buzzbenefit.BuzzAdError;
import com.buzzvil.buzzbenefit.DefaultBuzzCtaView;
import com.buzzvil.buzzbenefit.buzznative.BuzzMediaView;
import com.buzzvil.buzzbenefit.buzznative.BuzzNative;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAd;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAdView;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeRefreshEventsListener;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeViewBinder;
import com.kakao.sdk.template.model.Button;
import com.kakao.sdk.template.model.Content;
import com.kakao.sdk.template.model.FeedTemplate;
import com.kakao.sdk.template.model.Link;
import com.kakao.sdk.user.UserApiClient;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentButtonPressBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.MoveUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;
import com.univer.catchit.view.dialog.DlgButtonPressTime;
import com.univer.catchit.view.dialog.DlgCoupangRewordPointObtain;
import com.univer.catchit.view.dialog.DlgPointObtain;
import com.univer.catchit.view.dialog.DlgPointObtainNew;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import droom.daro.Daro;
import droom.daro.core.listener.DaroInterstitialAdListener;
import droom.daro.core.listener.DaroInterstitialAdLoaderListener;
import droom.daro.core.listener.DaroRewardedAdListener;
import droom.daro.core.listener.DaroRewardedAdLoaderListener;
import droom.daro.core.model.DaroAdDisplayFailError;
import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroInterstitialAd;
import droom.daro.core.model.DaroRewardedAd;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;


public class FragmentButtonPress extends BaseFragment {


    private FragmentButtonPressBinding binding;
    private BaseActivity baseActivity;

    private ArrayList<NetworkData> missionList;
    private NetworkData selectMissionInfo;
    private String missionId;

    private ConstraintLayout[] llMissionArr;
    private LinearLayoutCompat[] llMissionBgArr;
    private AppCompatImageView[] imgMissionOkArr;
    private AppCompatTextView[] txtMissionConditionArr;
    private AppCompatTextView[] txtMissionPointArr;


    private boolean isMissionNetworking = false;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentButtonPressBinding.inflate(inflater, container, false);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);

        init();


        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    private boolean isAllAd = false;
    @Override
    public void onResume() {
        super.onResume();
        boolean isAdProcess = false;
        if(isMissionNetworking && selectMissionInfo!=null && selectMissionInfo.startTimeLong>0 && !isAllAd){
            selectMissionInfo.endTimeLong = System.currentTimeMillis();
            long diffMillis = selectMissionInfo.endTimeLong - selectMissionInfo.startTimeLong;
            long diffSeconds = diffMillis / 1000;
            if(diffSeconds>=5){
                isAdProcess = true;
            }
        }

        if(!isAdProcess){
            isMissionNetworking = false;
            selectMissionInfo = null;
        }else{

            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    NetworkData params = new NetworkData();
                    params.func_type = "coupang_reword";
                    params.mission_id = selectMissionInfo.mission_id;
                    callRetrofit.coupang(NetworkConstant.COUPANG_REWORD,params);
                }
            },1000);

        }
    }

    @Override
    public void onStart() {
        super.onStart();
        dataUpdate();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this);
    }


    @Override
    public void init() {


        /*
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.txtTitle.setText("쿠팡");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });
//        /*
//        백버튼 컨트롤
//         */
//        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
//            @Override
//            public void handleOnBackPressed() {
//                if(mainActivity.mainIdx !=0)EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.MAIN_HOME));
//                else baseActivity.finish();
//
//            }
//        };
//        // getOnBackPressedDispatcher()를 통해 콜백 추가
//        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);

        binding.viewTitle.imgGuide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.PEDOMETER_INFORMATION, null, false);
            }
        });

        binding.llKakaoShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                kakaoShare();
            }
        });


        /*
        미션 뷰 설정
         */
        llMissionArr            = new ConstraintLayout[3];
        llMissionBgArr          = new LinearLayoutCompat[3];
        imgMissionOkArr         = new AppCompatImageView[3];
        txtMissionConditionArr  = new AppCompatTextView[3];
        txtMissionPointArr      = new AppCompatTextView[3];

        llMissionBgArr[0] = binding.llMissionBg1;
        llMissionBgArr[1] = binding.llMissionBg2;
        llMissionBgArr[2] = binding.llMissionBg3;

        imgMissionOkArr[0] = binding.imgMissionOk1;
        imgMissionOkArr[1] = binding.imgMissionOk2;
        imgMissionOkArr[2] = binding.imgMissionOk3;

        txtMissionConditionArr[0]  = binding.txtMissionCondition1;
        txtMissionConditionArr[1]  = binding.txtMissionCondition2;
        txtMissionConditionArr[2]  = binding.txtMissionCondition3;

        txtMissionPointArr[0] = binding.txtMissionPoint1;
        txtMissionPointArr[1] = binding.txtMissionPoint2;
        txtMissionPointArr[2] = binding.txtMissionPoint3;

        llMissionArr[0] = binding.llMission1;
        llMissionArr[1] = binding.llMission2;
        llMissionArr[2] = binding.llMission3;

        /*
        버튼 누르고 포인트 받기 알림
         */
        NetworkData userInfo = ProjectManager.getUserInfo();
        if(!TextUtil.isNull(userInfo.coupang_alarm_yn) && userInfo.coupang_alarm_yn.equals("y"))binding.imgPushOnOff.setSelected(true);
        else binding.imgPushOnOff.setSelected(false);


        /*
        클릭 설정
         */
        binding.imgPushOnOff.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String yn = "n";
                if(view.isSelected()){
                    yn = "n";
                    binding.imgPushOnOff.setSelected(false);
                }else{
                    yn = "y";
                    binding.imgPushOnOff.setSelected(true);
                }
                NetworkData params = new NetworkData();
                params.func_type = "alarm_setting";
                params.coupang_alarm_yn = yn;
                callRetrofit.coupang(NetworkConstant.COUPANG_ALARM_SETTING,params);
            }
        });

        binding.llMission1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isMissionNetworking)return;
                if(missionList == null || missionList.size()==0) return;
                isMissionNetworking = true;
                missionId = (String) view.getTag();
                for (NetworkData item: missionList){
                    if(item.mission_id.equals(missionId)){
                        selectMissionInfo = item;
                        break;
                    }
                }

                goPoint();



            }
        });
        binding.llMission2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isMissionNetworking)return;
                if(missionList == null || missionList.size()==0) return;
                isMissionNetworking = true;
                missionId = (String) view.getTag();
                for (NetworkData item: missionList){
                    if(item.mission_id.equals(missionId)){
                        selectMissionInfo = item;
                        break;
                    }
                }
                goPoint();



            }
        });
        binding.llMission3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isMissionNetworking)return;
                if(missionList == null || missionList.size()==0) return;
                isMissionNetworking = true;
                missionId = (String) view.getTag();
                for (NetworkData item: missionList){
                    if(item.mission_id.equals(missionId)){
                        selectMissionInfo = item;
                        break;
                    }
                }
               goPoint();
            }
        });


        binding.llButtonPressTimeGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DlgButtonPressTime dlgButtonPressTime = new DlgButtonPressTime();
                baseActivity.dialogShow(dlgButtonPressTime,"DLG_BUTTON_PRESS_TIME");

            }
        });


        /*
        스와이프
         */
        binding.swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                dataUpdate();
            }
        });


        /*
        버즈빌 광고 설정
         */
        BuzzNativeAdView nativeAd2View = binding.llNativeAdView;
        BuzzMediaView mediaView = binding.mediaView;
        TextView titleTextView = binding.textTitle;
        TextView descriptionTextView = binding.textDescription;
        ImageView iconImageView = binding.imageIcon;
        DefaultBuzzCtaView ctaView = binding.ctaView;


// 광고 레이아웃을 설정합니다.
        BuzzNativeViewBinder binder = new BuzzNativeViewBinder.Builder()
                .buzzNativeAdView(nativeAd2View)
                .buzzMediaView(mediaView)
                .titleTextView(titleTextView)
                .descriptionTextView(descriptionTextView)
                .iconImageView(iconImageView)
                .buzzCtaView(ctaView)
                .build();

        BuzzNative buzzNative = new BuzzNative(DefineUtil.BUZZVIL_POINT_NATIVE_ID);
        buzzNative.load(
                new Function1<BuzzNativeAd, Unit>() {
                    @Override
                    public Unit invoke(BuzzNativeAd nativeAd) {
                        binder.bind(buzzNative);
                        return Unit.INSTANCE;
                    }
                },
                new Function1<BuzzAdError, Unit>() {
                    @Override
                    public Unit invoke(BuzzAdError adError) {
                        return Unit.INSTANCE;
                    }
                }
        );

        buzzNative.setRefreshEventsListener(new BuzzNativeRefreshEventsListener() {
            @Override
            public void onRequest() {

            }

            @Override
            public void onSuccess(@NonNull BuzzNativeAd buzzNativeAd) {

            }

            @Override
            public void onFailure(@NonNull BuzzAdError buzzAdError) {

            }
        });
    }


    private void goPoint(){
        if(selectMissionInfo.receive_yn.equals("y")){
            isMissionNetworking = false;
            return;
        }
        boolean isReceiveAble  = TimeUtil.isRewardAvailable(selectMissionInfo.start_time, selectMissionInfo.end_time);
        if(!isReceiveAble){
            isMissionNetworking = false;
            String message = selectMissionInfo.mission_id +"번째 버튼은";
            if(selectMissionInfo.mission_id.equals("1"))message +=" 밤 12시 ~ 낮 11시 59분";
            if(selectMissionInfo.mission_id.equals("2"))message +=" 낮 12시 ~ 저녁 18시 59분";
            if(selectMissionInfo.mission_id.equals("3"))message +=" 저녁 19시 ~ 밤 11시 59분";
            message+= " 사이에만 포인트를 획득할 수 있어요";

            baseActivity.showAlert2(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            },"닫기",message,false);
            return;
        }
        String link = ProjectManager.getContsValue("coupang_link");
        selectMissionInfo.startTimeLong = System.currentTimeMillis();
        MoveUtil.doExternalInternetConnectionIntent(baseActivity, link);


    }


    public void startPointAd(){
        showLoading();
        ProjectManager.showDaroInterstitialAd(baseActivity,
                "e30f19f0-43f8-4dc2-97dd-3e7aa0c9bc93",
                "moneyto_aos_interstitial",
                new DaroInterstitialAdLoaderListener() {
                    @Override
                    public void onAdLoadSuccess(@NonNull DaroInterstitialAd ad, @NonNull DaroAdInfo daroAdInfo) {
                        ad.setListener(new DaroInterstitialAdListener() {
                            @Override
                            public void onShown(@NonNull DaroAdInfo daroAdInfo) {
                                Debug.showDebug( "interstitial - onShown");
                            }

                            @Override
                            public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
                                Debug.showDebug( "interstitial - onFailedToShow");
                                int todayStepCount = ProjectManager.getTodayFootStepValue();
                                NetworkData params = new NetworkData();
                                params.func_type = "today_foot_mission";
                                params.mission_id = missionId;
                                params.foot_value = ""+todayStepCount;
                                callRetrofit.profile(NetworkConstant.PROFILE_TODAY_FOOT_MISSION, params);
                            }

                            @Override
                            public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
                                Debug.showDebug( "rewarded - onDismiss");
                                ad.destroy();
                                int todayStepCount = ProjectManager.getTodayFootStepValue();
                                NetworkData params = new NetworkData();
                                params.func_type = "today_foot_mission";
                                params.mission_id = missionId;
                                params.foot_value = ""+todayStepCount;
                                callRetrofit.profile(NetworkConstant.PROFILE_TODAY_FOOT_MISSION, params);
                            }

                            @Override
                            public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
                            }

                            @Override
                            public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                            }
                        });
                        hideLoading();
                        ad.show(baseActivity);

                    }

                    @Override
                    public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                        hideLoading();
                        Debug.showDebug("interstitial - fail : " + daroAdLoadError.getMessage());
                        int todayStepCount = ProjectManager.getTodayFootStepValue();
                        NetworkData params = new NetworkData();
                        params.func_type = "today_foot_mission";
                        params.mission_id = missionId;
                        params.foot_value = ""+todayStepCount;
                        callRetrofit.profile(NetworkConstant.PROFILE_TODAY_FOOT_MISSION, params);
                    }
                });
    }


    private void pointObtainSuccess(){
        if(selectMissionInfo == null)return;


        NetworkData pointInfo = new NetworkData();
        pointInfo.point = selectMissionInfo.point;
        pointInfo.condition = selectMissionInfo.condition;
        pointInfo.is_push_alarm = true;
        showPointObtainPopup(pointInfo);
//        DlgPointObtain dlgPointObtain = new DlgPointObtain();
//        dlgPointObtain.setDialogSetting(new DialogListener() {
//            @Override
//            public void onSendDlgData(DlgData dlgData) {
//
//            }
//        },pointInfo);
//        baseActivity.dialogShow(dlgPointObtain,"DLG_POINT_OBTAIN");



        /*만보기 포인트 푸시 토스트 출력*/
        String receivePoint ="만보기 포인트 "+selectMissionInfo.point+"P 받았어요";
        Debug.customPointPushToast(baseActivity,receivePoint);
    }

    private void showPointObtainPopup(NetworkData pointInfo){
        DlgPointObtainNew dlgPointObtain = new DlgPointObtainNew();
        dlgPointObtain.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData2) {
                if(dlgData2!=null && dlgData2.dlgBtnType == DlgData.DLG_SELECT.CANCEL){

                }else if(dlgData2!=null && dlgData2.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                    showLoading();

                    ProjectManager.showDaroInterstitialAd(baseActivity,
                            "e30f19f0-43f8-4dc2-97dd-3e7aa0c9bc93",
                            "moneyto_aos_interstitial",
                            new DaroInterstitialAdLoaderListener() {
                                @Override
                                public void onAdLoadSuccess(@NonNull DaroInterstitialAd ad, @NonNull DaroAdInfo daroAdInfo) {
                                    ad.setListener(new DaroInterstitialAdListener() {
                                        @Override
                                        public void onShown(@NonNull DaroAdInfo daroAdInfo) {
                                            Debug.showDebug( "interstitial - onShown");
                                        }

                                        @Override
                                        public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
                                            Debug.showDebug( "interstitial - onFailedToShow");
                                            NetworkData info = new NetworkData();
                                            info.is_google_ad = true;
                                            info.is_bonus_fail = true;
                                            showFinalPointObtainPopup(info);
                                        }

                                        @Override
                                        public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
                                            Debug.showDebug( "rewarded - onDismiss");
                                            ad.destroy();
                                            NetworkData bonusPointParams = new NetworkData();
                                            bonusPointParams.func_type = "get_bonus_point";
                                            callRetrofit.marker(NetworkConstant.MARKER_GET_BONUS_POINT, bonusPointParams);
                                        }

                                        @Override
                                        public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
                                        }

                                        @Override
                                        public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                                        }
                                    });
                                    hideLoading();
                                    ad.show(baseActivity);

                                }

                                @Override
                                public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                                    hideLoading();
                                    Debug.showDebug("interstitial - fail : " + daroAdLoadError.getMessage());
                                    NetworkData info = new NetworkData();
                                    info.is_google_ad = true;
                                    info.is_bonus_fail = true;
                                    showFinalPointObtainPopup(info);
                                }
                            });
                }
            }
        }, pointInfo);
        if(!baseActivity.getSupportFragmentManager().isStateSaved()){
            if (getActivity() != null && !getActivity().isFinishing() && !getActivity().isDestroyed()) {
                baseActivity.dialogShow(dlgPointObtain, "DLG_POINT_OBTAIN");
            }
        }
    }

    private void showFinalPointObtainPopup(NetworkData pointInfo){
        DlgPointObtain dlgPointObtain = new DlgPointObtain();
        dlgPointObtain.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData2) {
                if(dlgData2!=null && dlgData2.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){

                }
            }
        }, pointInfo);
        if(!baseActivity.getSupportFragmentManager().isStateSaved()){
            if (getActivity() != null && !getActivity().isFinishing() && !getActivity().isDestroyed()) {
                baseActivity.dialogShow(dlgPointObtain, "DLG_FINAL_POINT_OBTAIN");
            }
        }
    }


    @Override
    public void dataUpdate() {

        NetworkData params = new NetworkData();
        params.func_type = "mission_info";
        callRetrofit.coupang(NetworkConstant.COUPANG_MISSION_INFO,params);

    }

    @Override
    public void uiRefresh() {
        if(missionList ==null || missionList.size() ==0){
            baseActivity.finish();
            return;
        }

        /*
        미션 정보 설정
         */
        if(missionList!=null && missionList.size()>0){
            for(int cnt=0; cnt< missionList.size(); cnt++){
                NetworkData info = missionList.get(cnt);

                llMissionArr[cnt].setTag(info.mission_id);
                imgMissionOkArr[cnt].setVisibility(View.GONE);
                txtMissionPointArr[cnt].setText(TextUtil.makeStringWithComma(info.point,false)+"P");
                //txtMissionConditionArr[cnt].setText(TextUtil.makeStringWithComma(info.condition,false)+"걸음");

                if(info.receive_yn.equals("y")){
                    imgMissionOkArr[cnt].setVisibility(View.VISIBLE);
                    llMissionBgArr[cnt].setBackgroundResource(R.drawable.bg_ffd804_oval);
                    txtMissionPointArr[cnt].setTextColor(Color.parseColor("#ffffff"));
                    txtMissionConditionArr[cnt].setTextColor(Color.parseColor("#ffffff"));
                }else{
                    boolean isReceiveAble= TimeUtil.isRewardAvailable(info.start_time, info.end_time);
                    if(isReceiveAble){
                        llMissionBgArr[cnt].setBackgroundResource(R.drawable.bg_2accc8_oval);
                        txtMissionPointArr[cnt].setTextColor(Color.parseColor("#0c7c7a"));
                        txtMissionConditionArr[cnt].setTextColor(Color.parseColor("#0c7c7a"));
                    }else{
                        llMissionBgArr[cnt].setBackgroundResource(R.drawable.bg_f1f1f1_oval);
                        txtMissionPointArr[cnt].setTextColor(Color.parseColor("#cecece"));
                        txtMissionConditionArr[cnt].setTextColor(Color.parseColor("#cecece"));
                    }
                }

            }
        }




    }

    @Override
    public void onBack() {

    }

    @Override
    public void onNetworkStart(int networkCode) {
        if(networkCode == NetworkConstant.COUPANG_MISSION_INFO ||
        networkCode == NetworkConstant.COUPANG_REWORD
        || networkCode == NetworkConstant.MARKER_GET_BONUS_POINT
                || networkCode == NetworkConstant.MARKER_GET_BONUS_POINT2){
            super.onNetworkStart(networkCode);
        }
    }


    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);
       if(networkCode == NetworkConstant.COUPANG_MISSION_INFO){
            missionList = resultData.list;
            uiRefresh();
        }
       else if(networkCode == NetworkConstant.COUPANG_REWORD){
           String receivePoint ="버튼 누르기 포인트 "+selectMissionInfo.point+"P 받았어요";
           Debug.customPointPushToast(baseActivity,receivePoint);

           dataUpdate();
           selectMissionInfo.is_coupang_mission = true;
           DlgPointObtainNew dlgPointObtain = new DlgPointObtainNew();
           dlgPointObtain.setDialogSetting(new DialogListener() {
               @Override
               public void onSendDlgData(DlgData dlgData2) {
                   if(dlgData2!=null && dlgData2.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                       isAllAd =false;
                        isMissionNetworking = false;
                   }else if(dlgData2!=null && dlgData2.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                       isAllAd =true;
                       showLoading();
                       ProjectManager.showDaroInterstitialAd(baseActivity,
                               "e30f19f0-43f8-4dc2-97dd-3e7aa0c9bc93",
                               "moneyto_aos_interstitial",
                               new DaroInterstitialAdLoaderListener() {
                                   @Override
                                   public void onAdLoadSuccess(@NonNull DaroInterstitialAd ad, @NonNull DaroAdInfo daroAdInfo) {
                                       ad.setListener(new DaroInterstitialAdListener() {
                                           @Override
                                           public void onShown(@NonNull DaroAdInfo daroAdInfo) {
                                               Debug.showDebug( "interstitial - onShown");
                                           }

                                           @Override
                                           public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
                                               Debug.showDebug( "interstitial - onFailedToShow");
                                               NetworkData bonusPointParams = new NetworkData();
                                               bonusPointParams.func_type = "get_bonus_point";
                                               callRetrofit.marker(NetworkConstant.MARKER_GET_BONUS_POINT, bonusPointParams);
                                           }

                                           @Override
                                           public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
                                               Debug.showDebug( "rewarded - onDismiss");
                                               ad.destroy();
                                               NetworkData bonusPointParams = new NetworkData();
                                               bonusPointParams.func_type = "get_bonus_point";
                                               callRetrofit.marker(NetworkConstant.MARKER_GET_BONUS_POINT, bonusPointParams);
                                           }

                                           @Override
                                           public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
                                           }

                                           @Override
                                           public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                                           }
                                       });
                                       hideLoading();
                                       ad.show(baseActivity);

                                   }

                                   @Override
                                   public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                                       hideLoading();
                                       Debug.showDebug("interstitial - fail : " + daroAdLoadError.getMessage());
                                       NetworkData bonusPointParams = new NetworkData();
                                       bonusPointParams.func_type = "get_bonus_point";
                                       callRetrofit.marker(NetworkConstant.MARKER_GET_BONUS_POINT, bonusPointParams);
                                   }
                               });
                   }
               }
           }, selectMissionInfo);
           if(!baseActivity.getSupportFragmentManager().isStateSaved()){
               if (getActivity() != null && !getActivity().isFinishing() && !getActivity().isDestroyed()) {
                   baseActivity.dialogShow(dlgPointObtain, "DLG_POINT_OBTAIN");
               }
           }

       }
       else if(networkCode == NetworkConstant.MARKER_GET_BONUS_POINT){
           resultData.data.is_bonus_point =true;
           DlgCoupangRewordPointObtain dlgCoupangRewordPointObtain = new DlgCoupangRewordPointObtain();
           dlgCoupangRewordPointObtain.setDialogSetting(new DialogListener() {
               @Override
               public void onSendDlgData(DlgData dlgData) {
                    if(dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                        showLoading();
                        isAllAd =true;
                        ProjectManager.showDaroInterstitialAd(baseActivity,
                                "e30f19f0-43f8-4dc2-97dd-3e7aa0c9bc93",
                                "moneyto_aos_interstitial",
                                new DaroInterstitialAdLoaderListener() {
                                    @Override
                                    public void onAdLoadSuccess(@NonNull DaroInterstitialAd ad, @NonNull DaroAdInfo daroAdInfo) {
                                        ad.setListener(new DaroInterstitialAdListener() {
                                            @Override
                                            public void onShown(@NonNull DaroAdInfo daroAdInfo) {
                                                Debug.showDebug( "interstitial - onShown");
                                            }

                                            @Override
                                            public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
                                                Debug.showDebug( "interstitial - onFailedToShow");
                                                NetworkData bonusPointParams = new NetworkData();
                                                bonusPointParams.func_type = "get_bonus_point";
                                                callRetrofit.marker(NetworkConstant.MARKER_GET_BONUS_POINT2, bonusPointParams);
                                            }

                                            @Override
                                            public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
                                                Debug.showDebug( "rewarded - onDismiss");
                                                ad.destroy();
                                                NetworkData bonusPointParams = new NetworkData();
                                                bonusPointParams.func_type = "get_bonus_point";
                                                callRetrofit.marker(NetworkConstant.MARKER_GET_BONUS_POINT2, bonusPointParams);
                                            }

                                            @Override
                                            public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
                                            }

                                            @Override
                                            public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                                            }
                                        });
                                        hideLoading();
                                        ad.show(baseActivity);

                                    }

                                    @Override
                                    public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                                        hideLoading();
                                        Debug.showDebug("interstitial - fail : " + daroAdLoadError.getMessage());
                                        NetworkData bonusPointParams = new NetworkData();
                                        bonusPointParams.func_type = "get_bonus_point";
                                        callRetrofit.marker(NetworkConstant.MARKER_GET_BONUS_POINT2, bonusPointParams);
                                    }
                                });
                    }
               }
           }, resultData.data);
           baseActivity.dialogShow(dlgCoupangRewordPointObtain,"DLG_COUPON_REWORD_POINT_OBTAIN");

        }
       else if(networkCode == NetworkConstant.MARKER_GET_BONUS_POINT2){
           isAllAd =false;
           isMissionNetworking =false;
           resultData.data.is_bonus_point =false;
           DlgCoupangRewordPointObtain dlgCoupangRewordPointObtain = new DlgCoupangRewordPointObtain();
           dlgCoupangRewordPointObtain.setDialogSetting(new DialogListener() {
               @Override
               public void onSendDlgData(DlgData dlgData) {

               }
           }, resultData.data);
           baseActivity.dialogShow(dlgCoupangRewordPointObtain,"DLG_COUPON_REWORD_POINT_OBTAIN");

       }
       else if(networkCode == NetworkConstant.COUPANG_ALARM_SETTING){
           ProjectManager.saveNetworkUserInfo(resultData);
       }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);
        if(networkCode == NetworkConstant.COUPANG_REWORD){
            isAllAd =false;
            isMissionNetworking = false;
            baseActivity.showAlert2(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            },"닫기",resultData.error_message,false);
        }if(networkCode == NetworkConstant.COUPANG_MISSION_INFO){
            binding.swipeRefreshLayout.setRefreshing(false);
        }
        if(networkCode == NetworkConstant.MARKER_GET_BONUS_POINT
        || networkCode == NetworkConstant.MARKER_GET_BONUS_POINT2){
            isAllAd =false;
            isMissionNetworking = false;
        }

    }

    @Subscribe
    public void onEvent(final EventData event) {

    }

    private void kakaoShare() {
        NetworkData userInfo = ProjectManager.getUserInfo();

        Map<String, String> androidParams = new HashMap<>();
        androidParams.put("code", userInfo.invite_code);   // 예: 딥링크 or 라우트 키

        Map<String, String> iosParams = new HashMap<>();
        iosParams.put("code", userInfo.invite_code);

        Link link = new Link(
                "https://moneyto.site/share/" + userInfo.invite_code, // webUrl
                "https://moneyto.site/share/" + userInfo.invite_code, // mobileWebUrl
                androidParams, // Android execution params
                iosParams  // iOS execution params
        );

        List<Button> buttons = Arrays.asList(
                new Button("친구와 함께 머니또 시작하기", link)
        );

        String imageUrl = "https://s3.ap-northeast-2.amazonaws.com/catcit.co.kr/kakao_invite.png";

        Content content = new Content(
                "\uD83C\uDF81 친구 코드: " + userInfo.invite_code,
                imageUrl,
                link,
                "가입 후 24시간 내에 머니또 앱 하단의 [MY] > [초대코드]에서 초대코드를 입력해주세요"
        );
        FeedTemplate defaultFeed = new FeedTemplate(content, null, null, buttons);

        if (UserApiClient.getInstance().isKakaoTalkLoginAvailable(baseActivity)) {
            baseActivity.kakaoLink(defaultFeed);
        } else {
            baseActivity.webKakaoLink(defaultFeed);
        }
    }



}



