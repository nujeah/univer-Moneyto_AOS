package com.univer.catchit.view.screen.main.fragment;

import android.animation.ValueAnimator;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
//import com.buzzvil.buzzad.benefit.BaseRewardManager;
//import com.buzzvil.buzzad.benefit.BuzzAdBenefit;
//import com.buzzvil.buzzad.benefit.core.ad.AdError;
//import com.buzzvil.buzzad.benefit.nativead2.api.NativeAd2;
//import com.buzzvil.buzzad.benefit.nativead2.api.NativeAd2StateChangedListener;
import com.buzzvil.buzzbenefit.BuzzAdError;
import com.buzzvil.buzzbenefit.DefaultBuzzCtaView;
import com.buzzvil.buzzbenefit.buzznative.BuzzNative;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAd;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAdView;
//import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAdViewBinder;
//import com.buzzvil.buzzad.benefit.presentation.media.CtaView;
import com.buzzvil.buzzbenefit.buzznative.BuzzMediaView;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeRefreshEventsListener;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeViewBinder;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentPedometerBinding;
import com.univer.catchit.listener.AdLoadListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.dialog.DlgPointObtain;
import com.univer.catchit.view.dialog.DlgPointObtainNew;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.ArrayList;

import droom.daro.Daro;
import droom.daro.core.listener.DaroInterstitialAdListener;
import droom.daro.core.listener.DaroInterstitialAdLoaderListener;
import droom.daro.core.listener.DaroRewardedAdListener;
import droom.daro.core.listener.DaroRewardedAdLoaderListener;
import droom.daro.core.model.DaroAdDisplayFailError;
import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroInterstitialAd;
import droom.daro.core.model.DaroRewardedAd;
import droom.daro.core.model.DaroViewAd;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;


public class FragmentPedometer extends BaseFragment {


    private FragmentPedometerBinding binding;
    private BaseActivity baseActivity;

    private ArrayList<NetworkData> missionList;
    private NetworkData todayFootInfo;
    private NetworkData selectMissionInfo;
    private String missionId;

    private ConstraintLayout[] llMissionArr;
    private LinearLayoutCompat[] llMissionBgArr;
    private AppCompatImageView[] imgMissionOkArr;
    private AppCompatTextView[] txtMissionConditionArr;
    private AppCompatTextView[] txtMissionPointArr;

    private float startOffset = DefineUtil.DESTINY * 10; // 시작 시 오프셋 값
    private float endOffset = -(DefineUtil.DESTINY * 10); // 끝 시 오프셋 값
    private boolean isAnimation = false;
    private boolean isMissionNetworking = false;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPedometerBinding.inflate(inflater, container, false);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);

        init();


        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    public void onResume() {
        super.onResume();
        if(!ProjectManager.isDaro()){
//            binding.llNativeToFeedLayout.setNativeUnitId(DefineUtil.BUZZVIL_PEDOMETER_NATIVE_ID);
//            BuzzAdBenefit.getBaseRewardManager().getAvailableFeedBaseReward(DefineUtil.BUZZVIL_FEED_ID, new BaseRewardManager.BaseRewardListener() {
//                @Override
//                public void onBaseRewardLoaded(int reward) {
//                    if (reward < 1) {
//                        binding.nativeToFeedText.setText("더 많은 참여 기회 보기");
//                    } else {
//                        binding.nativeToFeedText.setText(reward + " 포인트 받고 더 많은 참여 기회 보기");
//                    }
//                }
//            });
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
        if(daroBannerAdView!=null)daroBannerAdView.destroy();
    }

    private DaroBannerAdView daroBannerAdView;

    @Override
    public void init() {
        /*
        광고설정
         */
//        ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView,0);

        /*
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.imgGuide.setVisibility(View.VISIBLE);
        binding.viewTitle.txtTitle.setText("만보기");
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
        걸음수 측정 On/Off 설정
         */
        if(ProjectManager.isPedometerFrag())binding.imgPedometerOnOff.setSelected(true);
        else binding.imgPedometerOnOff.setSelected(false);


        /*
        클릭 설정
         */
        binding.imgPedometerOnOff.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(view.isSelected()){
                    baseActivity.showAlertSelect(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {
                            if(dlgData!=null && dlgData.dlgBtnType ==DlgData.DLG_SELECT.CANCEL){
                                PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_ON_OFF, "OFF");
                                binding.imgPedometerOnOff.setSelected(false);
                                baseActivity.stopJob();
                                baseActivity.stopPedometerService();
                            }
                        }
                    },"끌게요","다음에","걸음 수 측정을 끌까요?","측정을 끄면 내 걸음 수는 적립되지 않고 펫 걸음 수만 적립돼요.","");
                }else{
                    binding.imgPedometerOnOff.setSelected(true);
                    PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_ON_OFF, "ON");
                    baseActivity.scheduleJob();
                }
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

        binding.progressCircular.setProgressBarWidth((int) (10 * DefineUtil.DESTINY));
        binding.progressCircular.setProgressPlaceHolderWidth((int) (10 * DefineUtil.DESTINY));
        binding.progressCircular.setPercent(0);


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
        펫 이미지 설정
         */
        /*
        NetworkData userInfo = ProjectManager.getUserInfo();
        NetworkData basicPetInfo = null;
        if(userInfo.my_pet_list!=null){
            for (NetworkData item: userInfo.my_pet_list){
                if(!TextUtil.isNull(item.basic_yn) && item.basic_yn.equals("y")){
                    basicPetInfo = item;
                    break;
                }
            }
        }
        if(!TextUtil.isNull(basicPetInfo.basic_image_path_no_bg)){
            Picasso.get().load(basicPetInfo.basic_image_path_no_bg).transform(new CircleTransform()).into(binding.imgPet);
        }else{
            binding.imgPet.setBackgroundResource(R.drawable.img_pet_01);
        }
         */




        binding.llDaroView.setVisibility(View.GONE);
        binding.llBuzzvilView.setVisibility(View.GONE);
        if(ProjectManager.isDaro()){
            binding.llDaroView.setVisibility(View.VISIBLE);
            daroBannerAdView = ProjectManager.setDaroBanner(baseActivity, binding.llAdViewMrec,
                    "79793156-17bd-4dcc-9a73-f407faa92998",
                    "moneyto_aos_MREC_page",
                    DaroBannerSize.MREC,
                    new DaroAdViewListener() {
                        @Override
                        public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {

                        }

                        @Override
                        public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                        }

                        @Override
                        public void onAdLoadSuccess(@NonNull DaroViewAd ad, @NonNull DaroAdInfo daroAdInfo) {
                            Debug.showDebug("onAdLoadSuccess");
                        }

                        @Override
                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                            Debug.showDebug("daroAdLoadError ------->>"+daroAdLoadError.getMessage());
                        }
                    }
            );
        }else{
            binding.llBuzzvilView.setVisibility(View.VISIBLE);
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
                        public Unit invoke(com.buzzvil.buzzbenefit.buzznative.BuzzNativeAd nativeAd) {
                            binder.bind(buzzNative);
                            return Unit.INSTANCE;
                        }
                    },
                    new Function1<com.buzzvil.buzzbenefit.BuzzAdError, Unit>() {
                        @Override
                        public Unit invoke(com.buzzvil.buzzbenefit.BuzzAdError adError) {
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
//
//// (Optional) 광고 요청 상태에 따른 UI를 구현합니다.
//            binder.addNativeAd2StateChangedListener(new NativeAd2StateChangedListener() {
//                @Override
//                public void onRequested() {
//                    // 광고 할당을 요청한 상태입니다.
//                    // 이후에는 onNext(), onComplete(), onError() 중 하나가 호출됩니다.
//                    // 광고 자동 갱신을 시도할 때마다 반복적으로 호출됩니다.
//                    // 로딩 화면 등을 구현할 수 있습니다.
//                    //Toast.makeText(baseActivity, "onRequested", Toast.LENGTH_SHORT).show();
//                }
//
//                @Override
//                public void onNext(NativeAd2 nativeAd2) {
//                    // 광고 할당에 성공하면 호출됩니다.
//                    // 이후에 광고 갱신 시 onRequested()가 다시 호출됩니다.
//                    // 광고 자동 갱신을 성공할 때마다 반복적으로 호출됩니다.
//                    // 로딩 화면 등을 구현한 경우, 여기에서 로딩을 종료합니다.
//                    //Toast.makeText(baseActivity, "onNext", Toast.LENGTH_SHORT).show();
//                }
//
//                @Override
//                public void onComplete() {
//                    // 더 이상 갱신할 수 있는 광고가 없을 때 호출됩니다.
//                    // 로딩 화면 등을 구현한 경우, 여기에서 로딩을 종료합니다.
//                    //Toast.makeText(baseActivity, "onComplete", Toast.LENGTH_SHORT).show();
//                }
//
//                @Override
//                public void onError(AdError adError) {
//                    // 최초 광고 할당에 실패하면 호출됩니다.
//                    // 로딩 화면 등을 구현한 경우, 여기에서 로딩을 종료합니다.
//                    //Toast.makeText(baseActivity, "onError: " + adError.getAdErrorType().name(), Toast.LENGTH_SHORT).show();
//                }
//            });
//
//// 광고 할당 및 표시를 자동으로 수행합니다.
//            binder.bind();
        }




    }


    private void goPoint(){
        if(selectMissionInfo.receive_yn.equals("y")){
            isMissionNetworking = false;
            return;
        }
        if(!selectMissionInfo.receive_able_yn.equals("y")){
            isMissionNetworking = false;
            return;
        }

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


//                    if(ProjectManager.isDaro()){
//                        ProjectManager.setDaroRewordAd(
//                                baseActivity,
//                                "8ce74931-f024-489f-843b-125e1baa9aff",
//                                "moneyto_aos_rv",
//                                new DaroRewardedAdLoaderListener() {
//                                    @Override
//                                    public void onAdLoadSuccess(@NonNull DaroRewardedAd ad, @NonNull DaroAdInfo daroAdInfo) {
//                                        Debug.showDebug("rewarded - success");
//                                        ad.setListener(new DaroRewardedAdListener() {
//                                            @Override
//                                            public void onShown(@NonNull DaroAdInfo daroAdInfo) {
//                                                Debug.showDebug( "rewarded - onShown");
//                                                hideLoading();
//                                            }
//
//                                            @Override
//                                            public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
//                                                Debug.showDebug( "rewarded - onFailedToShow");
//                                                NetworkData info = new NetworkData();
//                                                info.is_google_ad = true;
//                                                info.is_bonus_fail = true;
//                                                showFinalPointObtainPopup(info);
//                                            }
//
//                                            @Override
//                                            public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
//                                                Debug.showDebug( "rewarded - onDismiss");
//                                                ad.destroy();
//                                                NetworkData bonusPointParams = new NetworkData();
//                                                bonusPointParams.func_type = "get_bonus_point";
//                                                callRetrofit.marker(NetworkConstant.MARKER_GET_BONUS_POINT, bonusPointParams);
//                                            }
//
//                                            @Override
//                                            public void onEarnedReward(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroRewardedAd.DaroRewardedItem daroRewardedItem) {
//                                                Debug.showDebug( "rewarded - onEarnedReward");
//                                                // TODO: 여기에서 실제 리워드 지급 처리
//
////
//                                            }
//
//                                            @Override
//                                            public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
//
//                                            }
//
//                                            @Override
//                                            public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {
//
//                                            }
//                                        });
//
//                                        // user_id, custom_data 는 미리 선언된 String 이라고 가정했습니다.
//                                        Daro.INSTANCE.setUserId(
//                                                /* context = */ baseActivity,
//                                                /* userId  = */ ProjectManager.getUserInfo().user_id
//                                        );
//
//                                        ad.setCustomData(ProjectManager.getUserInfo().user_id);
//                                        ad.show(baseActivity);
//                                    }
//
//                                    @Override
//                                    public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
//                                        Debug.showDebug("rewarded - fail : " + daroAdLoadError.getMessage());
//                                        hideLoading();
//                                        NetworkData info = new NetworkData();
//                                        info.is_google_ad = true;
//                                        info.is_bonus_fail = true;
//                                        showFinalPointObtainPopup(info);
//                                    }
//                                });
//                    }
//                    else{
//                        baseActivity.loadInterstitialAd(new AdLoadListener() {
//                                                            @Override
//                                                            public void loadComplete() {
//                                                                baseActivity.showInterstitialAd();
//                                                            }
//                                                            @Override
//                                                            public void loadFail() {
//                                                                hideLoading();
//                                                                NetworkData info = new NetworkData();
//                                                                info.is_google_ad = true;
//                                                                info.is_bonus_fail = true;
//                                                                showFinalPointObtainPopup(info);
//                                                            }
//                                                        },
//                                new FullScreenContentCallback() {
//                                    @Override
//                                    public void onAdClicked() {
//                                        super.onAdClicked();
//                                    }
//
//                                    @Override
//                                    public void onAdDismissedFullScreenContent() {
//                                        super.onAdDismissedFullScreenContent();
//                                        NetworkData bonusPointParams = new NetworkData();
//                                        bonusPointParams.func_type = "get_bonus_point";
//                                        callRetrofit.marker(NetworkConstant.MARKER_GET_BONUS_POINT, bonusPointParams);
//                                    }
//
//                                    @Override
//                                    public void onAdFailedToShowFullScreenContent(@NonNull com.google.android.gms.ads.AdError adError) {
//                                        super.onAdFailedToShowFullScreenContent(adError);
//                                        NetworkData info = new NetworkData();
//                                        info.is_google_ad = true;
//                                        info.is_bonus_fail = true;
//                                        showFinalPointObtainPopup(info);
//                                    }
//
//                                    @Override
//                                    public void onAdImpression() {
//                                        super.onAdImpression();
//                                    }
//
//                                    @Override
//                                    public void onAdShowedFullScreenContent() {
//                                        super.onAdShowedFullScreenContent();
//                                        hideLoading();
//                                    }
//                                });
//                    }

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

        /*
        최신 트래킹 데이터 연동
         */
        int todayStepCount = ProjectManager.getTodayFootStepValue();
        NetworkData params1 = new NetworkData();
        params1.func_type = "foot_tracking";
        params1.foot_value = ""+todayStepCount;
        callRetrofit.profile(NetworkConstant.PROFILE_FOOT_TRACKING, params1);

        /*
        오늘 걸음수 정보 가져오기
         */
        NetworkData params = new NetworkData();
        params.func_type = "today_foot";
        callRetrofit.profile(NetworkConstant.PROFILE_TODAY_FOOT, params);

    }

    @Override
    public void uiRefresh() {


        int todayTotalFootValue = 0;
        int todayUserTotalFootValue = 0;
        int todayPetTotalFootValue = 0;
        int todayUserStepCount = ProjectManager.getTodayFootStepValue();
        if(todayFootInfo!=null){
            todayPetTotalFootValue = TextUtil.getStringToInt(todayFootInfo.today_pet_foot_value.replace(",",""),0);
            todayUserTotalFootValue = todayUserStepCount;
            todayTotalFootValue = todayUserTotalFootValue + todayPetTotalFootValue;
        }


        int maxGoalStepCount = -1;
        /*
        미션 정보 설정
         */
        if(missionList!=null && missionList.size()>0){
            for(int cnt=0; cnt< missionList.size(); cnt++){
                NetworkData info = missionList.get(cnt);

                llMissionArr[cnt].setTag(info.mission_id);
                imgMissionOkArr[cnt].setVisibility(View.GONE);
                txtMissionPointArr[cnt].setText(TextUtil.makeStringWithComma(info.point,false)+"P");
                txtMissionConditionArr[cnt].setText(TextUtil.makeStringWithComma(info.condition,false)+"걸음");

                if(info.receive_yn.equals("y")){
                    imgMissionOkArr[cnt].setVisibility(View.VISIBLE);
                    llMissionBgArr[cnt].setBackgroundResource(R.drawable.bg_ffd804_oval);
                    txtMissionPointArr[cnt].setTextColor(Color.parseColor("#ffffff"));
                    txtMissionConditionArr[cnt].setTextColor(Color.parseColor("#ffffff"));
                }else if(info.receive_able_yn.equals("y")){
                    llMissionBgArr[cnt].setBackgroundResource(R.drawable.bg_2accc8_oval);
                    txtMissionPointArr[cnt].setTextColor(Color.parseColor("#0c7c7a"));
                    txtMissionConditionArr[cnt].setTextColor(Color.parseColor("#0c7c7a"));
                }else{
                    int condition = TextUtil.getStringToInt(info.condition,-1);
                    if(maxGoalStepCount == -1)maxGoalStepCount =condition;

                    if(condition <= todayTotalFootValue){
                        missionList.get(cnt).receive_able_yn = "y";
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

            if(maxGoalStepCount == -1){
                maxGoalStepCount = TextUtil.getStringToInt(missionList.get(missionList.size()-1).condition,0);
            }
        }


        if(todayFootInfo!=null){
            int percent = 0;
            int uPercent = 0;
            int pPercent = 0;


            if(todayTotalFootValue>=maxGoalStepCount){
                percent = 100;
                binding.txtTotdayTotalFootGoal.setText("오늘 목표 걸음수를 모두 달성했어요!");
                binding.txtTotdayTotalFootGoal.setTextColor(Color.parseColor("#2accc8"));
            }else{
                percent = 100 * todayTotalFootValue / maxGoalStepCount;
                binding.txtTotdayTotalFootGoal.setText(TextUtil.makeStringWithComma(""+maxGoalStepCount,false)+"걸음까지 얼마 안남았어요!");
                TextUtil.setTextViewColorPartial(binding.txtTotdayTotalFootGoal, binding.txtTotdayTotalFootGoal.getText().toString(),
                        TextUtil.makeStringWithComma(""+maxGoalStepCount,false)+"걸음","#2accc8",null,false);
            }
            binding.txtMissionTotalCondition.setText(TextUtil.makeStringWithComma(""+maxGoalStepCount,false));
            binding.txtTotdayTotalFoot.setText(TextUtil.makeStringWithComma(""+todayTotalFootValue,false));
            binding.txtPetFootValue.setText(TextUtil.makeStringWithComma(todayFootInfo.today_pet_foot_value.replace(",",""),false));
            binding.txtUserFootValue.setText(TextUtil.makeStringWithComma(""+todayUserTotalFootValue,false));



            if(todayPetTotalFootValue>=maxGoalStepCount)pPercent = 100;
            else pPercent = 100 * todayPetTotalFootValue / maxGoalStepCount;
            if(pPercent>0)pPercent = percent;

            if(todayUserTotalFootValue>=maxGoalStepCount)uPercent = 100;
            else uPercent = 100 * todayUserTotalFootValue / maxGoalStepCount;

//            if(todayUserTotalFootValue>todayPetTotalFootValue){
//                binding.indicator1.bringToFront();
//            }else{
//                binding.indicator2.bringToFront();
//            }


            if(!isAnimation){
                isAnimation = true;
                binding.progressCircular.setPercentWithAnimation(percent);
                animateIndicatorTo(uPercent,binding.indicator1);
                animateIndicatorTo(pPercent,binding.indicator2);
//                animateIndicatorTo(80,binding.indicator1);
//                animateIndicatorTo(40,binding.indicator2);
            }else{
                binding.progressCircular.setPercent(percent);
                updateIndicatorPosition(uPercent,binding.indicator1);
                updateIndicatorPosition(pPercent,binding.indicator2);
            }



        }

    }

    @Override
    public void onBack() {

    }

    @Override
    public void onNetworkStart(int networkCode) {
        if(networkCode == NetworkConstant.PROFILE_TODAY_FOOT_MISSION){
            super.onNetworkStart(networkCode);
        }
    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);
        if(networkCode == NetworkConstant.PROFILE_TODAY_FOOT){
            binding.swipeRefreshLayout.setRefreshing(false);
            todayFootInfo = resultData.data;
            missionList = resultData.list;
            uiRefresh();
        }else if(networkCode == NetworkConstant.PROFILE_TODAY_FOOT_MISSION){
            isMissionNetworking = false;
            ProjectManager.saveNetworkUserInfo(resultData);
            dataUpdate();
            pointObtainSuccess();
        }else if(networkCode == NetworkConstant.MARKER_GET_BONUS_POINT){
            resultData.data.is_google_ad = false;
            resultData.data.is_bonus_point = true;
            showFinalPointObtainPopup(resultData.data);
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);
        if(networkCode == NetworkConstant.PROFILE_TODAY_FOOT_MISSION){
            isMissionNetworking = false;
            baseActivity.showAlert2(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            },"닫기",resultData.error_message,false);
        }if(networkCode == NetworkConstant.PROFILE_TODAY_FOOT){
            binding.swipeRefreshLayout.setRefreshing(false);
        }

    }

    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.PEDOMETER_STEP_TRACKING){
            uiRefresh();
        }
    }

    private void animateIndicatorTo(final int targetProgress, View indicator) {
        final int currentProgress = 0; // 시작 시 0으로 설정

        int duration = 500 * (targetProgress / 100);
        if(duration<0) return;

        ValueAnimator animator = ValueAnimator.ofInt(currentProgress, targetProgress);
        animator.setDuration(duration); // 애니메이션 지속 시간 (밀리초)
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                int animatedProgress = (int) animation.getAnimatedValue();
                updateIndicatorPosition(animatedProgress,indicator);
            }
        });
        animator.start();
    }


    private void updateIndicatorPosition(int progress, View indicator) {
        float percentage = progress / 100f; // 백분율로 변환

        // 프로그레스바의 크기와 중심 좌표를 가져옴
        int width = binding.progressCircular.getMeasuredWidth();
        int height = binding.progressCircular.getMeasuredHeight();
        Debug.showDebug("width-------------------->>"+width);
        Debug.showDebug("height-------------------->>"+height);
        int radius = width / 2;
        Debug.showDebug("radius-------------------->>"+radius);

        // 프로그레스바의 중심 좌표를 계산
        int centerX = width / 2;
        int centerY = height;

        // 진행 상태에 따른 각도 계산
        float angle = 180 * percentage; // 전체 반원의 180도 중 진행 상태에 맞는 각도

        Debug.showDebug("angle-------------------->>"+angle);

        // 각도에 따른 위치 계산
        double radian = Math.toRadians(angle);
        int x = (int) (radius * Math.cos(radian));
        int y = (int) (radius * Math.sin(radian));
        Debug.showDebug("x-------------------->>"+x);
        Debug.showDebug("y-------------------->>"+y);

        // 마진을 고려하여 LinearLayoutCompat의 위치를 조정합니다.
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) binding.progressCircular.getLayoutParams();
        int marginLeft = params.leftMargin;
        int marginTop = params.topMargin;
        Debug.showDebug("marginLeft-------------------->>"+marginLeft);
        Debug.showDebug("marginTop-------------------->>"+marginTop);

        // LinearLayoutCompat의 위치를 계산하여 설정합니다.
        FrameLayout.LayoutParams indicatorParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        indicator.setLayoutParams(indicatorParams);
        float adjustedPosition;
        if (progress <= 50) {
            // 0부터 50까지 startOffset에서 0으로 선형 보간
            adjustedPosition = startOffset - ((startOffset - 0) * (progress / 50f));
        } else {
            // 50부터 100까지 0에서 endOffset으로 선형 보간
            adjustedPosition = 0 + ((endOffset - 0) * ((progress - 50) / 50f));
        }

        Debug.showDebug("adjustedPosition---------------->>"+adjustedPosition);

        float yPos = (float) (centerY - y - marginTop + (indicator.getMeasuredHeight() /2));
        Debug.showDebug("yPos------------------------------>>"+yPos);
        if(yPos<0) yPos = 0;
        // X축과 Y축의 위치 조정
        indicator.setTranslationX(centerX - x +marginLeft - (indicator.getMeasuredWidth() /2) +adjustedPosition);
        indicator.setTranslationY(yPos);
    }

}



