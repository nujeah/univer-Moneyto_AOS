package com.univer.catchit.view.screen.sub.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.FullScreenContentCallback;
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
import com.univer.catchit.databinding.FragmentMyOneHundredChallengeBinding;
import com.univer.catchit.listener.AdLoadListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.dialog.DlgAdIng;
import com.univer.catchit.view.dialog.DlgTodayOneHundredRewordPointObtain;
import com.univer.catchit.view.dialog.DlgTodayRewordPointObtainIng;
import com.univer.catchit.view.screen.main.activity.MainActivity;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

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
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroInterstitialAd;
import droom.daro.core.model.DaroRewardedAd;
import droom.daro.core.model.DaroViewAd;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;


public class FragmentMyOneHundredChallenge extends BaseFragment {

    private FragmentMyOneHundredChallengeBinding binding;
    private BaseActivity baseActivity;

    private NetworkData todayTryInfo;
    private Animation startAnimation;
    private Animation endAnimation;
    private DlgAdIng dlgAdIng;
    private int missionCount = 0;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMyOneHundredChallengeBinding.inflate(inflater, container, false);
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

        if (daroBannerAdView1 != null) daroBannerAdView1.destroy();
        if (daroBannerAdView2 != null) daroBannerAdView2.destroy();
    }

    @Override
    public void onStart() {
        super.onStart();
        dataUpdate();
    }

    private DaroBannerAdView daroBannerAdView1;
    private DaroBannerAdView daroBannerAdView2;

    @Override
    public void init() {


        /*
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.txtTitle.setText("1 또는 100 미션");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        binding.viewTitle.txtShareTitle.setText("안내");
        binding.viewTitle.txtShareTitle.setVisibility(View.VISIBLE);
        binding.viewTitle.txtShareTitle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.ONE_HUNDRED_INFO, null, false);
            }
        });

        binding.txtMissionInfoGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.ONE_HUNDRED_INFO, null, false);
            }
        });


        if (ProjectManager.isDaro()) {
            daroBannerAdView1 = ProjectManager.setDaroBanner(baseActivity, binding.llAdView,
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
                            Debug.showDebug("daroAdLoadError ------->>" + daroAdLoadError.getMessage());
                        }
                    }
            );

            daroBannerAdView2 = ProjectManager.setDaroBanner(baseActivity, binding.llTopAdView,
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
                            Debug.showDebug("daroAdLoadError ------->>" + daroAdLoadError.getMessage());
                        }
                    }
            );
        }
        else {
                   /*
        상단 큰 배너 영역(320 * 100)
         */
            ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llTopAdView, 0, new AdLoadListener() {
                @Override
                public void loadComplete() {
                }

                @Override
                public void loadFail() {
                }
            });

        /*
        하단 MREC광고 영역(300 * 250)
         */
            ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView, 3, new AdLoadListener() {
                @Override
                public void loadComplete() {
                }

                @Override
                public void loadFail() {
                }
            });
        }


        binding.llKakaoShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                kakaoShare();
            }
        });

        startAnimation = AnimationUtils.loadAnimation(getActivity(), R.anim.ani_fade_in2);
        startAnimation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                binding.viewPetBubble.getRoot().setVisibility(View.VISIBLE);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });

        endAnimation = AnimationUtils.loadAnimation(getActivity(), R.anim.ani_fade_out2);
        endAnimation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                binding.viewPetBubble.getRoot().setVisibility(View.GONE);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });

        binding.llMissionGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                missionStart();

            }
        });

//        new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                missionStartIng();
//            }
//        },500);


    }


    private void missionStartIng() {
        missionAdFinish();
        //진행
        NetworkData pointInfo = new NetworkData();
        pointInfo.is_one_hundred_point = true;
        pointInfo.missionCount = missionCount;
        pointInfo.today_try_able_count = todayTryInfo.today_try_able_count;
        pointInfo.today_try_count = todayTryInfo.today_try_count;
        DlgTodayRewordPointObtainIng dlgTodayRewordPointObtainIng = new DlgTodayRewordPointObtainIng();
        dlgTodayRewordPointObtainIng.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData) {
                if (dlgData == null) return;
                isMissionIng = false;
                if (dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL) {
                    missionCount = 0;
                } else if (dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM) {
                    missionStart();
                }

//                if (dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM) {
//                    missionCount++;
//                    showMissionFinish(dlgData.selectData);
//                }
            }
        }, pointInfo);
        baseActivity.dialogShow(dlgTodayRewordPointObtainIng, "DLG_TODAY_REWORD_POINT_OBTAIN_ING");
    }

    private void showMissionFinish(NetworkData data) {
        missionAdFinish();
        dataUpdate();
        data.missionCount = missionCount;
        data.today_try_able_count = todayTryInfo.today_try_able_count;
        data.today_try_count = todayTryInfo.today_try_count;
        DlgTodayOneHundredRewordPointObtain dlgTodayOneHundredRewordPointObtain = new DlgTodayOneHundredRewordPointObtain();
        dlgTodayOneHundredRewordPointObtain.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData) {
                isMissionIng = false;
                if (dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL) {
                    missionCount = 0;
                } else if (dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM) {
                    missionStart();
                }
            }
        }, data);
        baseActivity.dialogShow(dlgTodayOneHundredRewordPointObtain, "DLG_TODAY_ONE_HUNDRED_REWORD_OBTAIN");
    }


    private void missionAdShow() {
        if(dlgAdIng ==null){
            dlgAdIng = new DlgAdIng();
            dlgAdIng.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            });
        }
        baseActivity.dialogShow(dlgAdIng, "DLG_AD_ING");
    }

    private void missionAdFinish() {
        if (dlgAdIng != null) {
            dlgAdIng.dismissAllowingStateLoss();
            dlgAdIng = null;
        }
    }

    boolean isMissionIng = false;
    private void missionStart() {
//        missionStartIng();
        if(isMissionIng)return;
        isMissionIng = true;
        missionAdShow();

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
                                missionAdFinish();
                            }

                            @Override
                            public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
                                Debug.showDebug( "interstitial - onFailedToShow");
                                missionAdFinish();
                                missionStartIng();
                            }

                            @Override
                            public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
                                Debug.showDebug( "rewarded - onDismiss");
                                ad.destroy();
                                missionAdFinish();
                                missionStartIng();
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
                        missionAdFinish();
                        missionStartIng();
                    }
                });


//        if (ProjectManager.isDaro()) {
//            ProjectManager.setDaroRewordAd(
//                    baseActivity,
//                    "8ce74931-f024-489f-843b-125e1baa9aff",
//                    "moneyto_aos_rv",
//                    new DaroRewardedAdLoaderListener() {
//                        @Override
//                        public void onAdLoadSuccess(@NonNull DaroRewardedAd ad, @NonNull DaroAdInfo daroAdInfo) {
//                            Debug.showDebug("rewarded - success");
//                            ad.setListener(new DaroRewardedAdListener() {
//                                @Override
//                                public void onShown(@NonNull DaroAdInfo daroAdInfo) {
//                                    Debug.showDebug("rewarded - onShown");
//                                    missionAdFinish();
//                                }
//
//                                @Override
//                                public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
//                                    Debug.showDebug("rewarded - onFailedToShow");
//                                    missionAdFinish();
//                                    missionStartIng();
//                                }
//
//                                @Override
//                                public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
//                                    Debug.showDebug("rewarded - onDismiss");
//                                    ad.destroy();
//                                    missionAdFinish();
//                                    missionStartIng();
//                                }
//
//                                @Override
//                                public void onEarnedReward(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroRewardedAd.DaroRewardedItem daroRewardedItem) {
//                                    Debug.showDebug("rewarded - onEarnedReward");
//                                    // TODO: 여기에서 실제 리워드 지급 처리
//
////
//                                }
//
//                                @Override
//                                public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
//
//                                }
//
//                                @Override
//                                public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {
//
//                                }
//                            });
//
//                            // user_id, custom_data 는 미리 선언된 String 이라고 가정했습니다.
//                            Daro.INSTANCE.setUserId(
//                                    /* context = */ baseActivity,
//                                    /* userId  = */ ProjectManager.getUserInfo().user_id
//                            );
//
//                            ad.setCustomData(ProjectManager.getUserInfo().user_id);
//                            ad.show(baseActivity);
//                        }
//
//                        @Override
//                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
//                            Debug.showDebug("rewarded - fail : " + daroAdLoadError.getMessage());
//                            missionAdFinish();
//                            missionStartIng();
//                        }
//                    });
//        }
//        else {
//            baseActivity.loadInterstitialAd(new AdLoadListener() {
//                                                @Override
//                                                public void loadComplete() {
//                                                    baseActivity.showInterstitialAd();
//                                                }
//
//                                                @Override
//                                                public void loadFail() {
//                                                    missionAdFinish();
//                                                    missionStartIng();
//                                                }
//                                            },
//                    new FullScreenContentCallback() {
//                        @Override
//                        public void onAdClicked() {
//                            super.onAdClicked();
//                        }
//
//                        @Override
//                        public void onAdDismissedFullScreenContent() {
//                            super.onAdDismissedFullScreenContent();
//                            missionAdFinish();
//                            missionStartIng();
//
//                        }
//
//                        @Override
//                        public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
//                            super.onAdFailedToShowFullScreenContent(adError);
//                            missionAdFinish();
//                            missionStartIng();
//                        }
//
//                        @Override
//                        public void onAdImpression() {
//                            super.onAdImpression();
//                        }
//
//                        @Override
//                        public void onAdShowedFullScreenContent() {
//                            super.onAdShowedFullScreenContent();
//                            missionAdFinish();
//                        }
//                    });
//        }


    }


    @Override
    public void dataUpdate() {

        /*오늘 1:100 미션정보 추출*/
        NetworkData params = new NetworkData();
        params.func_type = "one_or_hundred_today_reword_info";
        callRetrofit.profile(NetworkConstant.ONE_OR_HUNDRED_TODAY_REWORD_INFO, params);

    }

    private boolean isFirstShow = false;

    @Override
    public void uiRefresh() {
        if (todayTryInfo == null) {
            baseActivity.finish();
            return;
        }


        int todayTryAbleCount = TextUtil.getStringToInt(todayTryInfo.today_try_able_count, 0);
        int todayTryCount = TextUtil.getStringToInt(todayTryInfo.today_try_count, 0);
        int todayTryRemainCount = todayTryAbleCount - todayTryCount;


        //도전횟수 그래프 그리기!~
        int progressWidth = (int) (DefineUtil.PHONE_W - DefineUtil.DESTINY * 162);
        int currentWidth = (int) ((progressWidth * todayTryCount) / todayTryAbleCount);
        Debug.showDebug("------------------>>" + progressWidth);
        Debug.showDebug("------------------>>" + currentWidth);
        if (currentWidth < 0) currentWidth = 0;
        if (currentWidth > progressWidth) currentWidth = progressWidth;

        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) binding.viewMissionValue.getLayoutParams();
        layoutParams.width = currentWidth;
        binding.viewMissionValue.setLayoutParams(layoutParams);

        binding.txtMissionValue.setText(todayTryCount + "/" + todayTryAbleCount);


        binding.llMissionGo.setEnabled(true);
        //binding.imgMissionGo.setVisibility(View.VISIBLE);
        binding.txtMissionGo.setText("행운 뽑기");
        if (todayTryRemainCount == 0) {
            binding.llMissionGo.setEnabled(false);
            binding.imgMissionGo.setVisibility(View.GONE);
            binding.txtMissionGo.setText("내일 다시 만나요");
        }


        //하단 남은 기회 애니메이션
        binding.viewPetBubble.txtBubbleMessage.setText("남은 기회: " + todayTryRemainCount + "번");
        if (!isFirstShow) {
            isFirstShow = true;
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    binding.viewPetBubble.getRoot().startAnimation(startAnimation);
//                    new Handler().postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//                            binding.viewPetBubble.getRoot().startAnimation(endAnimation);
//                        }
//                    },3000);
                }
            }, 500);
        }


    }

    @Override
    public void onBack() {

    }

    @Override
    public void onNetworkStart(int networkCode) {
        if (networkCode != NetworkConstant.PROFILE_SELECT) {
            super.onNetworkStart(networkCode);
        }
    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);

        if (networkCode == NetworkConstant.ONE_OR_HUNDRED_TODAY_REWORD_INFO) {
            //1또는 100 오늘정보
            todayTryInfo = resultData.data;
            uiRefresh();

        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);


    }

    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() ==EventData.EVENTBUS_TYPE.ONE_HUNDRED_SUCCESS){
            dataUpdate();
        }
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



