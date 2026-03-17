package com.univer.catchit.view.screen.main.fragment;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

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
import com.squareup.picasso.Picasso;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMainBenefitBinding;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.MoveUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;
import com.univer.catchit.view.screen.main.activity.MainActivity;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.Calendar;
import java.util.Random;

import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroViewAd;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;


public class FragmentMainBenefit extends BaseFragment {


    private FragmentMainBenefitBinding binding;
    private BaseActivity baseActivity;


    private MainActivity mainActivity;
    private int randomAdNumber;
    private String daroYn;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
        mainActivity = (MainActivity) baseActivity;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMainBenefitBinding.inflate(inflater, container, false);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);

        daroYn = ProjectManager.getContsValue("daro_ad_yn");

        init();


        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    public void onStart() {
        super.onStart();
        dataUpdate();
    }

    @Override
    public void onResume() {
        super.onResume();

        if(!TextUtil.isNull(daroYn) && daroYn.equals("y")){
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


    private DaroBannerAdView daroBannerAdView1;
    private DaroBannerAdView daroBannerAdView2;
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this);
        if(daroBannerAdView1!=null)daroBannerAdView1.destroy();
        if(daroBannerAdView2!=null)daroBannerAdView2.destroy();
    }

    @Override
    public void init() {
        /*
        광고설정
         */
        String currentDate = TimeUtil.calToDateString(Calendar.getInstance(), "yyyy-MM-dd");
        binding.llAdView.setVisibility(View.GONE);
        binding.llAdView2.setVisibility(View.GONE);
        if (TimeUtil.isDateBetween(currentDate, DefineUtil.AD_START_DATE, DefineUtil.AD_END_DATE)) {
            binding.llAdView2.setVisibility(View.VISIBLE);
            Random random = new Random();
            randomAdNumber = random.nextInt(3) + 1; // 1부터 3 사이의 숫자 생성
            Picasso.get().load(DefineUtil.AD_MOVE_APP_BENEFIT_BANNER_RES[randomAdNumber-1]).into(binding.llAdView2);

            binding.llAdView2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    String url = DefineUtil.AD_MOVE_APP_BENEFIT_BANNER_URL[randomAdNumber-1];
                    MoveUtil.doExternalInternetConnectionIntent(baseActivity, url);
                }
            });
        } else {
            binding.llAdView.setVisibility(View.VISIBLE);
            if(ProjectManager.isDaro()){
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
                                Debug.showDebug("onAdLoadSuccess11");
                            }

                            @Override
                            public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                                Debug.showDebug("daroAdLoadError ------->>"+daroAdLoadError.getMessage());
                            }
                        }
                );
            }else{
                ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView,0);
            }
        }


        binding.llDaroView.setVisibility(View.GONE);
        binding.llBuzzvilView.setVisibility(View.GONE);
        if(ProjectManager.isDaro()){
            binding.llDaroView.setVisibility(View.VISIBLE);
            daroBannerAdView2 = ProjectManager.setDaroBanner(baseActivity, binding.llAdViewMrec,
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
//// 광고 할당 및 표시를 자동으로 수행합니다.
//            binder.bind();
        }



        /*
        타이틀 설정
         */
//        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.txtTitle.setText("혜택");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });


        binding.llPedometerGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.PEDOMETER,null,false);
            }
        });


        binding.llBuzzvilGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                baseActivity.goBuzzvilAct();
                baseActivity.buzzilShow(baseActivity);
            }
        });
        binding.llMyAttendInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_ATTEND_INFO, null, false);
            }
        });
        binding.llMyFriendInviteGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_FRIEND_INVITE, null,false);
            }
        });






        binding.llOneOrHundredGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_ONE_HUNDRED,null,false);
            }
        });

        binding.llButtonPressGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.BUTTON_PRESS,null,false);
            }
        });

    }




    @Override
    public void dataUpdate() {



    }

    @Override
    public void uiRefresh() {


    }

    @Override
    public void onBack() {

    }

    @Override
    public void onNetworkStart(int networkCode) {
        super.onNetworkStart(networkCode);
    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);


    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);


    }

    @Subscribe
    public void onEvent(final EventData event) {

    }






}



