package com.univer.catchit.view.screen.sub.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;


import com.buzzvil.buzzbenefit.BuzzAdError;
import com.buzzvil.buzzbenefit.DefaultBuzzCtaView;
import com.buzzvil.buzzbenefit.buzznative.BuzzNative;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAd;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAdView;
import com.buzzvil.buzzbenefit.buzznative.BuzzMediaView;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeRefreshEventsListener;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeViewBinder;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentTodayRewordStateBinding;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroViewAd;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;


public class FragmentTodayRewordState extends BaseFragment {


    private FragmentTodayRewordStateBinding binding;
    private BaseActivity baseActivity;
    private NetworkData mainTodayInfo;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTodayRewordStateBinding.inflate(inflater, container, false);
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
    public void onDestroyView() {
        super.onDestroyView();
        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this);

        if(daroBannerAdView1!=null)daroBannerAdView1.destroy();
        if(daroBannerAdView2!=null)daroBannerAdView1.destroy();
    }

    private DaroBannerAdView daroBannerAdView1;
    private DaroBannerAdView daroBannerAdView2;

    @Override
    public void init() {
        /*
        광고설정
         */
//

        binding.llBuzzvilView.setVisibility(View.GONE);
        binding.llDaroView.setVisibility(View.GONE);
        if(ProjectManager.isDaro()){
            binding.llDaroView.setVisibility(View.VISIBLE);
            daroBannerAdView1 = ProjectManager.setDaroBanner(baseActivity, binding.llAdView,
                    "28cd133f-ea2c-4d81-bad3-2a3d6b7b5797",
                    "moneyto_aos_banner_page",
                    DaroBannerSize.Banner,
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
            daroBannerAdView2 =ProjectManager.setDaroBanner(baseActivity, binding.llAdViewMrec,
                    "79793156-17bd-4dcc-9a73-f407faa92998",
                    "moneyto_aos_mrec_page",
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
            ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView,0);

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

            // (Optional) 광고 요청 상태에 따른 UI를 구현합니다.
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
//            // 광고 할당 및 표시를 자동으로 수행합니다.
//            binder.bind();
        }




        /*
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.txtTitle.setText("리워드 현황");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        binding.llFootCommentInfoMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(binding.txtFootCommentDetail.getVisibility() == View.GONE){
                    binding.txtFootCommentDetail.setVisibility(View.VISIBLE);
                    binding.txtFootCommentInfoMore.setText("접기");
                }else{
                    binding.txtFootCommentDetail.setVisibility(View.GONE);
                    binding.txtFootCommentInfoMore.setText("자세히");
                }
            }
        });

        binding.llMyPointBreakdownGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_POINT_BREAKDOWN,null,false);
            }
        });
        binding.llMapPointMissionGo2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MAP_POINT_MISSION,null,false);
            }
        });
        binding.llMapPointMissionGo1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MAP_POINT_MISSION,null,false);
            }
        });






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
    public void dataUpdate() {

        NetworkData params = new NetworkData();
        params.func_type = "today_check";
        callRetrofit.main(NetworkConstant.MAIN_TODAY_CHECK, params);

    }

    @Override
    public void uiRefresh() {
        if(mainTodayInfo == null){
            baseActivity.finish();
            return;
        }

        String addAblePoint = ""+mainTodayInfo.add_able_point;
        String todayMaxPoint = mainTodayInfo.today_max_point;
        String todayMissionMaxPoint = mainTodayInfo.today_mission_max_point;
        String todayTotalPoint = mainTodayInfo.today_total_point;

        binding.txtAddAblePoint.setText(TextUtil.makeStringWithComma(addAblePoint,false)+"P");
        binding.txtTodayMaxPoint.setText(TextUtil.makeStringWithComma(todayMaxPoint,false)+"P");
        binding.txtTodayMissionMaxPoint.setText(TextUtil.makeStringWithComma(todayMissionMaxPoint,false)+"P");
        binding.txtTodayTotalPoint.setText(TextUtil.makeStringWithComma(todayTotalPoint,false)+"P");
    }

    @Override
    public void onBack() {

    }

    @Override
    public void onNetworkStart(int networkCode) {


    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);
        if(networkCode == NetworkConstant.MAIN_TODAY_CHECK){
            mainTodayInfo = resultData.data;
            uiRefresh();
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);


    }

    @Subscribe
    public void onEvent(final EventData event) {

    }

}



