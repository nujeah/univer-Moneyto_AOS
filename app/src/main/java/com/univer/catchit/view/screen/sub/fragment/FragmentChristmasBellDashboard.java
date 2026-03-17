package com.univer.catchit.view.screen.sub.fragment;

import android.os.Bundle;
import android.os.Handler;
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


import com.buzzvil.buzzbenefit.BuzzAdError;
import com.buzzvil.buzzbenefit.DefaultBuzzCtaView;
import com.buzzvil.buzzbenefit.buzznative.BuzzNative;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAd;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAdView;
import com.buzzvil.buzzbenefit.buzznative.BuzzMediaView;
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
import com.univer.catchit.databinding.FragmentChristmasBellDashboardBinding;
import com.univer.catchit.databinding.FragmentMyOneHundredChallengeBinding;
import com.univer.catchit.listener.AdLoadListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.dialog.DlgAdIng;
import com.univer.catchit.view.dialog.DlgChristmasBoxPetSuccess;
import com.univer.catchit.view.dialog.DlgChristmasBoxSuccess;
import com.univer.catchit.view.dialog.DlgTodayOneHundredRewordPointObtain;
import com.univer.catchit.view.dialog.DlgTodayRewordPointObtainIng;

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
import kotlin.Unit;
import kotlin.jvm.functions.Function1;


public class FragmentChristmasBellDashboard extends BaseFragment {

    private FragmentChristmasBellDashboardBinding binding;
    private BaseActivity baseActivity;

    private NetworkData christmasDashboardInfo;
    private boolean isBoxExchangeNetworking = false;
    private boolean isBoxOpenNetworking = false;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentChristmasBellDashboardBinding.inflate(inflater, container, false);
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


    }

    @Override
    public void onResume() {
        super.onResume();
//        binding.llNativeToFeedLayout.setNativeUnitId(DefineUtil.BUZZVIL_PEDOMETER_NATIVE_ID);
//        BuzzAdBenefit.getBaseRewardManager().getAvailableFeedBaseReward(DefineUtil.BUZZVIL_FEED_ID, new BaseRewardManager.BaseRewardListener() {
//            @Override
//            public void onBaseRewardLoaded(int reward) {
//                if (reward < 1) {
//                    binding.nativeToFeedText.setText("더 많은 참여 기회 보기");
//                } else {
//                    binding.nativeToFeedText.setText(reward + " 포인트 받고 더 많은 참여 기회 보기");
//                }
//            }
//        });

    }

    @Override
    public void onStart() {
        super.onStart();
        dataUpdate();
    }


    @Override
    public void init() {


        /*
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        /*
        버즈빌 설정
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
//        binder.addNativeAd2StateChangedListener(new NativeAd2StateChangedListener() {
//            @Override
//            public void onRequested() {
//                // 광고 할당을 요청한 상태입니다.
//                // 이후에는 onNext(), onComplete(), onError() 중 하나가 호출됩니다.
//                // 광고 자동 갱신을 시도할 때마다 반복적으로 호출됩니다.
//                // 로딩 화면 등을 구현할 수 있습니다.
//                //Toast.makeText(baseActivity, "onRequested", Toast.LENGTH_SHORT).show();
//            }
//
//            @Override
//            public void onNext(NativeAd2 nativeAd2) {
//                // 광고 할당에 성공하면 호출됩니다.
//                // 이후에 광고 갱신 시 onRequested()가 다시 호출됩니다.
//                // 광고 자동 갱신을 성공할 때마다 반복적으로 호출됩니다.
//                // 로딩 화면 등을 구현한 경우, 여기에서 로딩을 종료합니다.
//                //Toast.makeText(baseActivity, "onNext", Toast.LENGTH_SHORT).show();
//            }
//
//            @Override
//            public void onComplete() {
//                // 더 이상 갱신할 수 있는 광고가 없을 때 호출됩니다.
//                // 로딩 화면 등을 구현한 경우, 여기에서 로딩을 종료합니다.
//                //Toast.makeText(baseActivity, "onComplete", Toast.LENGTH_SHORT).show();
//            }
//
//            @Override
//            public void onError(AdError adError) {
//                // 최초 광고 할당에 실패하면 호출됩니다.
//                // 로딩 화면 등을 구현한 경우, 여기에서 로딩을 종료합니다.
//                //Toast.makeText(baseActivity, "onError: " + adError.getAdErrorType().name(), Toast.LENGTH_SHORT).show();
//            }
//        });
//
//// 광고 할당 및 표시를 자동으로 수행합니다.
//        binder.bind();


        binding.llBoxOpen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (christmasDashboardInfo == null) return;
                if (christmasDashboardInfo.no_open_box_list == null) return;
                if (christmasDashboardInfo.no_open_box_list.size() == 0) return;

                if (isBoxOpenNetworking) return;
                isBoxOpenNetworking = true;
                showLoading();
                ProjectManager.setDaroRewordAd(
                        baseActivity,
                        "8ce74931-f024-489f-843b-125e1baa9aff",
                        "moneyto_aos_rv",
                        new DaroRewardedAdLoaderListener() {
                            @Override
                            public void onAdLoadSuccess(@NonNull DaroRewardedAd ad, @NonNull DaroAdInfo daroAdInfo) {
                                Debug.showDebug("rewarded - success");
                                ad.setListener(new DaroRewardedAdListener() {
                                    @Override
                                    public void onShown(@NonNull DaroAdInfo daroAdInfo) {
                                        Debug.showDebug("rewarded - onShown");
                                    }

                                    @Override
                                    public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
                                        Debug.showDebug("rewarded - onFailedToShow");
                                        openBox();
                                    }

                                    @Override
                                    public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
                                        Debug.showDebug("rewarded - onDismiss");
                                        ad.destroy();
                                        openBox();
                                    }

                                    @Override
                                    public void onEarnedReward(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroRewardedAd.DaroRewardedItem daroRewardedItem) {
                                        Debug.showDebug("rewarded - onEarnedReward");
                                    }

                                    @Override
                                    public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {

                                    }

                                    @Override
                                    public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                                    }
                                });

                                // user_id, custom_data 는 미리 선언된 String 이라고 가정했습니다.
                                Daro.INSTANCE.setUserId(
                                        /* context = */ baseActivity,
                                        /* userId  = */ ProjectManager.getUserInfo().user_id
                                );

                                ad.setCustomData(ProjectManager.getUserInfo().user_id);
                                ad.show(baseActivity);
                            }

                            @Override
                            public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                                Debug.showDebug("rewarded - fail : " + daroAdLoadError.getMessage());
                                openBox();
                            }
                        });

            }
        });

        binding.llBoxExchage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (isBoxExchangeNetworking) return;
                isBoxExchangeNetworking = true;
                showLoading();
                ProjectManager.setDaroRewordAd(
                        baseActivity,
                        "8ce74931-f024-489f-843b-125e1baa9aff",
                        "moneyto_aos_rv",
                        new DaroRewardedAdLoaderListener() {
                            @Override
                            public void onAdLoadSuccess(@NonNull DaroRewardedAd ad, @NonNull DaroAdInfo daroAdInfo) {
                                Debug.showDebug("rewarded - success");
                                ad.setListener(new DaroRewardedAdListener() {
                                    @Override
                                    public void onShown(@NonNull DaroAdInfo daroAdInfo) {
                                        Debug.showDebug("rewarded - onShown");
                                    }

                                    @Override
                                    public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
                                        Debug.showDebug("rewarded - onFailedToShow");
                                        exchageBellToBox();
                                    }

                                    @Override
                                    public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
                                        Debug.showDebug("rewarded - onDismiss");
                                        ad.destroy();
                                        exchageBellToBox();
                                    }

                                    @Override
                                    public void onEarnedReward(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroRewardedAd.DaroRewardedItem daroRewardedItem) {
                                        Debug.showDebug("rewarded - onEarnedReward");
                                    }

                                    @Override
                                    public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {

                                    }

                                    @Override
                                    public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                                    }
                                });

                                // user_id, custom_data 는 미리 선언된 String 이라고 가정했습니다.
                                Daro.INSTANCE.setUserId(
                                        /* context = */ baseActivity,
                                        /* userId  = */ ProjectManager.getUserInfo().user_id
                                );

                                ad.setCustomData(ProjectManager.getUserInfo().user_id);
                                ad.show(baseActivity);
                            }

                            @Override
                            public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                                Debug.showDebug("rewarded - fail : " + daroAdLoadError.getMessage());
                                exchageBellToBox();
                            }
                        });
            }
        });

        binding.llChristmasSkinInfoGO.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.CHRISTMASBELL_SKININFO, null, false);
            }
        });


    }


    private void exchageBellToBox() {
        hideLoading();
        NetworkData params = new NetworkData();
        params.func_type = "box_exchange";
        callRetrofit.christmasbell(NetworkConstant.CHRISTMASSBELL_BOXEXCHANGE, params);
    }

    private void openBox() {
        hideLoading();
        if (christmasDashboardInfo == null || christmasDashboardInfo.no_open_box_list == null || christmasDashboardInfo.no_open_box_list.size() == 0) {
            isBoxOpenNetworking = false;
            return;
        }

        NetworkData params = new NetworkData();
        params.func_type = "box_open";
        params.christmasbox_id = christmasDashboardInfo.no_open_box_list.get(0).christmasbox_id;
        callRetrofit.christmasbell(NetworkConstant.CHRISTMASSBELL_BOXOPEN, params);


    }


    @Override
    public void dataUpdate() {

        /*크리스마스 벨 대시보드 춫출 */
        NetworkData params = new NetworkData();
        params.func_type = "dashboard";
        callRetrofit.christmasbell(NetworkConstant.CHRISTMASSBELL_DASHBOARD, params);

    }


    @Override
    public void uiRefresh() {
        if (christmasDashboardInfo == null) {
            baseActivity.finish();
            return;
        }
        /*상단 벨 설정*/
        int currentBellCount = TextUtil.getStringToInt(christmasDashboardInfo.total_bell_count, 0);
        int exchageBoxCount = currentBellCount / 100;

        //도전횟수 그래프 그리기!~
        //16, 18, 24, 66, 16,16
        int progressWidth = (int) (DefineUtil.PHONE_W - DefineUtil.DESTINY * 156);
        int currentWidth = (int) ((progressWidth * currentBellCount) / 100);
        Debug.showDebug("------------------>>" + progressWidth);
        Debug.showDebug("------------------>>" + currentWidth);
        if (currentWidth < 0) currentWidth = 0;
        if (currentWidth > progressWidth) currentWidth = progressWidth;

        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) binding.viewMissionValue.getLayoutParams();
        layoutParams.width = currentWidth;
        binding.viewMissionValue.setLayoutParams(layoutParams);

        binding.txtChristmasBellMissionValue.setText(currentBellCount + "/100");
        binding.txtChristmasBellCurrentCount.setText(currentBellCount + " 벨");

        binding.llBoxExchage.setEnabled(false);
        binding.txtBoxExchage.setText("100개가 되면 선물 상자로 교환돼요");
        if (exchageBoxCount > 0) {
            binding.llBoxExchage.setEnabled(true);
            binding.txtBoxExchage.setText("선물 상자 " + exchageBoxCount + "개로 교환하기");
        }

        /*진행중 */
        int currentIngCount = TextUtil.getStringToInt(christmasDashboardInfo.total_ing_count, 0);
        binding.txtChristmasBoxIngCount.setText(currentIngCount + "개");


        /*한정판 선물 박스*/
        int boxCount = 0;
        if (christmasDashboardInfo.no_open_box_list != null)
            boxCount = christmasDashboardInfo.no_open_box_list.size();

        binding.txtBoxCount.setText("현재 " + boxCount + "개");
        binding.llBoxOpen.setEnabled(false);
        binding.txtBoxOpen.setText("크리스마스 벨을 먼저 모아주세요");
        if (boxCount > 0) {
            binding.llBoxOpen.setEnabled(true);
            binding.txtBoxOpen.setText("선물 상자 열기");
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

        if (networkCode == NetworkConstant.CHRISTMASSBELL_DASHBOARD) {
            christmasDashboardInfo = resultData.data;
            uiRefresh();
        } else if (networkCode == NetworkConstant.CHRISTMASSBELL_BOXEXCHANGE) {
            isBoxExchangeNetworking = false;
            dataUpdate();
            DlgChristmasBoxSuccess dlgChristmasBoxSuccess = new DlgChristmasBoxSuccess();
            dlgChristmasBoxSuccess.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            }, resultData.data);
            baseActivity.dialogShow(dlgChristmasBoxSuccess, "DLG_CHRISTMAS_BOX_SUCCESS");
        } else if (networkCode == NetworkConstant.CHRISTMASSBELL_BOXOPEN) {
            isBoxOpenNetworking = false;
            dataUpdate();
            DlgChristmasBoxPetSuccess dlgChristmasBoxPetSuccess = new DlgChristmasBoxPetSuccess();
            dlgChristmasBoxPetSuccess.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            }, resultData.data);
            baseActivity.dialogShow(dlgChristmasBoxPetSuccess, "DLG_CHRISTMAS_BOX_PET_SUCCESS");
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);
        if (networkCode == NetworkConstant.CHRISTMASSBELL_BOXEXCHANGE) {
            isBoxExchangeNetworking = false;
        }
        if (networkCode == NetworkConstant.CHRISTMASSBELL_BOXOPEN) {
            isBoxOpenNetworking = false;
        }


    }

    @Subscribe
    public void onEvent(final EventData event) {

    }

}



