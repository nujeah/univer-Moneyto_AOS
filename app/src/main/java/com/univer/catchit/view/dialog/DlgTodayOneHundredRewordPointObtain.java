package com.univer.catchit.view.dialog;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import com.buzzvil.buzzbenefit.BuzzAdError;
import com.buzzvil.buzzbenefit.DefaultBuzzCtaView;
import com.buzzvil.buzzbenefit.buzznative.BuzzNative;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAd;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAdView;
import com.buzzvil.buzzbenefit.buzznative.BuzzMediaView;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeRefreshEventsListener;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeViewBinder;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgTodayOneHundredRewordPointObtainBinding;
import com.univer.catchit.listener.AdLoadListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;

import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroViewAd;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;


public class DlgTodayOneHundredRewordPointObtain extends BaseDlgFragment {


    private DlgTodayOneHundredRewordPointObtainBinding binding;
    public DialogListener dlgListener;
    private NetworkData pointInfo;


    public void setDialogSetting(DialogListener listener, NetworkData pointInfo) {
        this.dlgListener = listener;
        this.pointInfo = pointInfo;
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);
        setCancelable(false);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgTodayOneHundredRewordPointObtainBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        if(!ProjectManager.isDaro()){
//            binding.llNativeToFeedLayout.setNativeUnitId(DefineUtil.BUZZVIL_POINT_NATIVE_ID);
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

    private boolean isGoogle = false;
    private boolean isBuzzvil = false;

    private void bottomButtonVisibleCheck() {

        if (isGoogle && isBuzzvil) {
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    binding.spinKit1.setVisibility(View.GONE);
                    binding.spinKit2.setVisibility(View.GONE);
                    binding.txtClose.setVisibility(View.VISIBLE);
                    binding.llConfirm2.setVisibility(View.VISIBLE);
                }
            }, 500);

        } else {
            binding.txtClose.setVisibility(View.GONE);
            binding.llConfirm2.setVisibility(View.GONE);
            binding.spinKit1.setVisibility(View.VISIBLE);
            binding.spinKit2.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if(daroBannerAdView1!=null)daroBannerAdView1.destroy();
        if(daroBannerAdView2!=null)daroBannerAdView2.destroy();
    }

    private DaroBannerAdView daroBannerAdView1;
    private DaroBannerAdView daroBannerAdView2;

    @Override
    public void init() {
        bottomButtonVisibleCheck();



        /*
        광고 설정
         */
        binding.llDaroView.setVisibility(View.GONE);
        binding.llBuzzvilView.setVisibility(View.GONE);
        if(ProjectManager.isDaro()){
            binding.llDaroView.setVisibility(View.VISIBLE);
            daroBannerAdView1 = ProjectManager.setDaroBanner(baseActivity, binding.llAdView,
                    "0177dca3-c8dc-49b6-8135-f269d0739bbc",
                    "moneyto_aos_banner_popup_top",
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
                            Debug.showDebug("onAdLoadSuccess[llAdView1]");
                            isGoogle = true;
                            bottomButtonVisibleCheck();
                        }

                        @Override
                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                            Debug.showDebug("daroAdLoadError[llAdView1] ------->>"+daroAdLoadError.getMessage());
                            isGoogle = true;
                            bottomButtonVisibleCheck();
                        }
                    }
            );

            daroBannerAdView2 = ProjectManager.setDaroBanner(baseActivity, binding.llAdViewMrec,
                    "63c15597-81c7-47ac-a7ff-8fce3510a20a",
                    "moneyto_aos_mrec_popup_middle",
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
                            isBuzzvil =  true;
                            bottomButtonVisibleCheck();
                        }

                        @Override
                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                            Debug.showDebug("daroAdLoadError ------->>"+daroAdLoadError.getMessage());
                            isBuzzvil =  true;
                            bottomButtonVisibleCheck();
                        }
                    }
            );
        }
        else{
            binding.llBuzzvilView.setVisibility(View.VISIBLE);
            ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView, 2, new AdLoadListener() {
                @Override
                public void loadComplete() {
                    isGoogle = true;
                    bottomButtonVisibleCheck();
                }

                @Override
                public void loadFail() {
                    isGoogle = true;
                    bottomButtonVisibleCheck();
                }
            });

            BuzzNativeAdView nativeAd2View = binding.llNativeAdView;
            BuzzMediaView mediaView = binding.mediaView;
            TextView titleTextView = binding.textTitle;
            TextView descriptionTextView = binding.textDescription;
            ImageView iconImageView = binding.imageIcon;
            DefaultBuzzCtaView ctaView = binding.ctaView;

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
                    isBuzzvil = true;
                    bottomButtonVisibleCheck();
                }

                @Override
                public void onFailure(@NonNull BuzzAdError buzzAdError) {
                    isBuzzvil = true;
                    bottomButtonVisibleCheck();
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
//                    isBuzzvil = true;
//                    bottomButtonVisibleCheck();
//                }
//
//                @Override
//                public void onComplete() {
//                    // 더 이상 갱신할 수 있는 광고가 없을 때 호출됩니다.
//                    // 로딩 화면 등을 구현한 경우, 여기에서 로딩을 종료합니다.
//                    //Toast.makeText(baseActivity, "onComplete", Toast.LENGTH_SHORT).show();
//                    isBuzzvil = true;
//                    bottomButtonVisibleCheck();
//                }
//
//                @Override
//                public void onError(AdError adError) {
//                    // 최초 광고 할당에 실패하면 호출됩니다.
//                    // 로딩 화면 등을 구현한 경우, 여기에서 로딩을 종료합니다.
//                    //Toast.makeText(baseActivity, "onError: " + adError.getAdErrorType().name(), Toast.LENGTH_SHORT).show();
//                    isBuzzvil = true;
//                    bottomButtonVisibleCheck();
//                }
//            });
//
//            // 광고 할당 및 표시를 자동으로 수행합니다.
//            binder.bind();
        }




        /*4초 뒤에 광고둘다 false일 경우 */
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if(!isGoogle || !isBuzzvil){
                    isGoogle = true;
                    isBuzzvil =true;
                    bottomButtonVisibleCheck();
                }
            }
        },4000);

        /*
        버튼 설정
         */
        binding.txtClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(binding.spinKit1.getVisibility() == View.VISIBLE || binding.spinKit2.getVisibility() == View.VISIBLE) return;
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CANCEL;
                if (dlgListener != null) dlgListener.onSendDlgData(dlgData);
            }
        });

        binding.llConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(binding.spinKit1.getVisibility() == View.VISIBLE || binding.spinKit2.getVisibility() == View.VISIBLE) return;
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                if (dlgListener != null) dlgListener.onSendDlgData(dlgData);
            }
        });

        if (pointInfo != null && !TextUtil.isNull(pointInfo.point_val)) {
            if (pointInfo.point_val.equals("1")) {
                binding.txtOneHundredPoint.setText("1포인트 당첨!");
                binding.txtOneHundredPoint.setTextColor(Color.parseColor("#333D4B"));
                binding.txtOneHundredComment.setText("\uD83C\uDF40곧 큰 행운이 찾아올 거예요\uD83C\uDF40");
                binding.imgOneHundred.setBackgroundResource(R.drawable.icon_point_bronze_small);
            } else if (pointInfo.point_val.equals("100")) {
                binding.txtOneHundredPoint.setText("100포인트 당첨!");
                binding.txtOneHundredPoint.setTextColor(Color.parseColor("#3CA1DD"));
                binding.txtOneHundredComment.setText("\uD83C\uDF40 축하해요 \uD83C\uDF40");
                binding.imgOneHundred.setBackgroundResource(R.drawable.icon_point_diamond_small);
            }
        }

        int todayTryAbleCount = TextUtil.getStringToInt(pointInfo.today_try_able_count, 0);
        int todayTryCount = TextUtil.getStringToInt(pointInfo.today_try_count, 0);
        int todayTryRemainCount = todayTryAbleCount - todayTryCount;
        todayTryRemainCount = todayTryRemainCount - 1;
        Animation startAnimation = AnimationUtils.loadAnimation(getActivity(), R.anim.ani_fade_in2);
        startAnimation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
                binding.viewPetBubble.getRoot().setVisibility(View.VISIBLE);
            }

            @Override
            public void onAnimationEnd(Animation animation) {

            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
        binding.viewPetBubble.txtBubbleMessage.setText("남은 기회: " + todayTryRemainCount + "번");
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                binding.viewPetBubble.getRoot().startAnimation(startAnimation);
            }
        }, 500);

        binding.llConfirm.setEnabled(true);
//        binding.imgConfirm.setVisibility(View.VISIBLE);
        binding.txtConfirm.setText("추가 선물 뽑기");
        if (todayTryRemainCount == 0) {
            binding.llConfirm.setEnabled(false);
            binding.imgConfirm.setVisibility(View.GONE);
            binding.txtConfirm.setText("내일 다시 만나요");
        }


    }

    @Override
    public void dataUpdate() {

    }

    @Override
    public void uiRefresh() {

    }

    @Override
    public void dlgDismiss() {
//        DlgData dlgData = new DlgData();
//        dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
//        if(dlgListener!=null) dlgListener.onSendDlgData(dlgData);
    }

    @Override
    public void dlgCancel() {

    }

    @Override
    public void onNetworkStart(int networkCode) {

    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {

    }

    @Override
    public void onActivityCreated(Bundle arg0) {
        super.onActivityCreated(arg0);
        getDialog().getWindow()
                .getAttributes().windowAnimations = R.style.DialogAnimation;
    }

}
