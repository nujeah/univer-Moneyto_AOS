package com.univer.catchit.view.dialog;

import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Shader;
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
import android.widget.Toast;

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
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgPointObtainBinding;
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


public class DlgPointObtain extends BaseDlgFragment {


    private DlgPointObtainBinding binding;
    public DialogListener dlgListener;
    private NetworkData pointInfo;


    public void setDialogSetting(DialogListener listener, NetworkData pointInfo) {
        this.dlgListener = listener;
        this.pointInfo = pointInfo;
    }


    private boolean isGoogle = false;
    private boolean isBuzzvil = false;

    private void bottomButtonVisibleCheck() {



        if (isBuzzvil) {
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    binding.spinKit1.setVisibility(View.GONE);
                    binding.txtConfirm.setVisibility(View.VISIBLE);
                }
            }, 500);

        } else {
            binding.txtConfirm.setVisibility(View.GONE);
            binding.spinKit1.setVisibility(View.VISIBLE);
        }
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);
//        setCancelable(false);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgPointObtainBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!pointInfo.is_google_ad) {
//            if(!ProjectManager.isDaro()){
//                binding.llNativeToFeedLayout.setNativeUnitId(DefineUtil.BUZZVIL_POINT_NATIVE_ID);
//                BuzzAdBenefit.getBaseRewardManager().getAvailableFeedBaseReward(DefineUtil.BUZZVIL_FEED_ID, new BaseRewardManager.BaseRewardListener() {
//                    @Override
//                    public void onBaseRewardLoaded(int reward) {
//                        if (reward < 1) {
//                            binding.nativeToFeedText.setText("더 많은 참여 기회 보기");
//                        } else {
//                            binding.nativeToFeedText.setText(reward + " 포인트 받고 더 많은 참여 기회 보기");
//                        }
//                    }
//                });
//            }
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


    private DaroBannerAdView daroBannerAdView1;
    private DaroBannerAdView daroBannerAdView2;
    private DaroBannerAdView daroBannerAdView3;

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if(daroBannerAdView1!=null)daroBannerAdView1.destroy();
        if(daroBannerAdView2!=null)daroBannerAdView2.destroy();
        if(daroBannerAdView3!=null)daroBannerAdView3.destroy();

    }

    @Override
    public void init() {

        /*
        광고 설정
         */
        binding.llBuzzvilView.setVisibility(View.GONE);
        binding.llTotalAdView.setVisibility(View.GONE);
        binding.llAdViewMedium.setVisibility(View.GONE);
        binding.spinKit1.setVisibility(View.GONE);
        binding.llBuzzvilView2.setVisibility(View.GONE);
        if (pointInfo != null && pointInfo.is_google_ad) {

//            if (ProjectManager.isDaro()) {
//                binding.llBuzzvilView.setVisibility(View.VISIBLE);
//                daroBannerAdView1 = ProjectManager.setDaroBanner(baseActivity, binding.llAdViewMrec,
//                        "63c15597-81c7-47ac-a7ff-8fce3510a20a",
//                        "moneyto_aos_mrec_popup_middle",
//                        DaroBannerSize.MREC,
//                        new DaroAdViewListener() {
//                            @Override
//                            public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
//
//                            }
//
//                            @Override
//                            public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {
//
//                            }
//
//                            @Override
//                            public void onAdLoadSuccess(@NonNull DaroViewAd ad, @NonNull DaroAdInfo daroAdInfo) {
//                                Debug.showDebug("onAdLoadSuccess");
//                            }
//
//                            @Override
//                            public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
//                                Debug.showDebug("daroAdLoadError ------->>" + daroAdLoadError.getMessage());
//                            }
//                        }
//                );
//            } else {
//                binding.llTotalAdView.setVisibility(View.VISIBLE);
//                if (BaseActivity.popupAdview != null && BaseActivity.popupAdview.length > 1 && BaseActivity.popupAdview[1] != null) {
//                    ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView, BaseActivity.popupAdview[1]);
//                } else {
//                    ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView, 1);
//                }
//            }


        } else {
//            bottomButtonVisibleCheck();
//
//            if(ProjectManager.isDaro()){
//                binding.llAdViewMedium.setVisibility(View.VISIBLE);
//                binding.llBuzzvilView.setVisibility(View.VISIBLE);
//
//                daroBannerAdView2 = ProjectManager.setDaroBanner(baseActivity, binding.llAdViewMediumView,
//                        "0177dca3-c8dc-49b6-8135-f269d0739bbc",
//                        "moneyto_aos_banner_popup_top",
//                        DaroBannerSize.Banner,
//                        new DaroAdViewListener() {
//                            @Override
//                            public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
//
//                            }
//
//                            @Override
//                            public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {
//
//                            }
//
//                            @Override
//                            public void onAdLoadSuccess(@NonNull DaroViewAd ad, @NonNull DaroAdInfo daroAdInfo) {
//                                Debug.showDebug("onAdLoadSuccess[llAdView1]");
//                                isGoogle = true;
//                                bottomButtonVisibleCheck();
//                            }
//
//                            @Override
//                            public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
//                                Debug.showDebug("daroAdLoadError[llAdView1] ------->>" + daroAdLoadError.getMessage());
//                                isGoogle = true;
//                                bottomButtonVisibleCheck();
//                            }
//                        }
//                );
//
//                daroBannerAdView3 = ProjectManager.setDaroBanner(baseActivity, binding.llAdViewMrec,
//                        "63c15597-81c7-47ac-a7ff-8fce3510a20a",
//                        "moneyto_aos_mrec_popup_middle",
//                        DaroBannerSize.MREC,
//                        new DaroAdViewListener() {
//                            @Override
//                            public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
//
//                            }
//
//                            @Override
//                            public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {
//
//                            }
//
//                            @Override
//                            public void onAdLoadSuccess(@NonNull DaroViewAd ad, @NonNull DaroAdInfo daroAdInfo) {
//                                Debug.showDebug("onAdLoadSuccess");
//                                isBuzzvil = true;
//                                bottomButtonVisibleCheck();
//                            }
//
//                            @Override
//                            public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
//                                Debug.showDebug("daroAdLoadError ------->>" + daroAdLoadError.getMessage());
//                                isBuzzvil = true;
//                                bottomButtonVisibleCheck();
//                            }
//                        }
//                );
//            }
//            else{
//                binding.llAdViewMedium.setVisibility(View.VISIBLE);
//
//
//                ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdViewMediumView, 1, new AdLoadListener() {
//                    @Override
//                    public void loadComplete() {
//                        isGoogle = true;
//                        bottomButtonVisibleCheck();
//                    }
//
//                    @Override
//                    public void loadFail() {
//                        isGoogle = true;
//                        bottomButtonVisibleCheck();
//                    }
//                });
//
//
//            }
//
//            /*4초 뒤에 광고둘다 false일 경우 */
//            new Handler().postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    if(!isGoogle || !isBuzzvil){
//                        isGoogle = true;
//                        isBuzzvil =true;
//                        bottomButtonVisibleCheck();
//                    }
//                }
//            },4000);



        }

        if(pointInfo!=null && pointInfo.is_bonus_point){
            bottomButtonVisibleCheck();

            /*4초 뒤에 광고둘다 false일 경우 */
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if(!isBuzzvil){
                        isBuzzvil =true;
                        bottomButtonVisibleCheck();
                    }
                }
            },4000);

        }else{
            binding.txtConfirm.setVisibility(View.VISIBLE);
        }

        binding.llBuzzvilView2.setVisibility(View.VISIBLE);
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
                isBuzzvil = true;
                if(pointInfo.is_bonus_point)bottomButtonVisibleCheck();
            }

            @Override
            public void onFailure(@NonNull BuzzAdError buzzAdError) {
                isBuzzvil = true;
                if(pointInfo.is_bonus_point)bottomButtonVisibleCheck();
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
//                isBuzzvil = true;
//                if(pointInfo.is_bonus_point)bottomButtonVisibleCheck();
//            }
//
//            @Override
//            public void onComplete() {
//                // 더 이상 갱신할 수 있는 광고가 없을 때 호출됩니다.
//                // 로딩 화면 등을 구현한 경우, 여기에서 로딩을 종료합니다.
//                //Toast.makeText(baseActivity, "onComplete", Toast.LENGTH_SHORT).show();
//                isBuzzvil = true;
//                if(pointInfo.is_bonus_point)bottomButtonVisibleCheck();
//            }
//
//            @Override
//            public void onError(AdError adError) {
//                // 최초 광고 할당에 실패하면 호출됩니다.
//                // 로딩 화면 등을 구현한 경우, 여기에서 로딩을 종료합니다.
//                //Toast.makeText(baseActivity, "onError: " + adError.getAdErrorType().name(), Toast.LENGTH_SHORT).show();
//                isBuzzvil = true;
//                if(pointInfo.is_bonus_point)bottomButtonVisibleCheck();
//            }
//        });
//
//// 광고 할당 및 표시를 자동으로 수행합니다.
//        binder.bind();


        if (pointInfo.is_bonus_point) {
            binding.txtObtainPoint.setText(TextUtil.makeStringWithComma(pointInfo.point, false) + "포인트 추가 획득!");
        } else {
            binding.txtObtainPoint.setText(TextUtil.makeStringWithComma(pointInfo.point, false) + "포인트 획득");
        }
        if (TextUtil.isNull(pointInfo.point)) {
            binding.llObtainPoint.setVisibility(View.GONE);
        }

        binding.txtTotalAccumulatePoint.setVisibility(View.GONE);
        binding.txtPointObtainMessage.setVisibility(View.GONE);
        binding.llBonusFail.setVisibility(View.GONE);
        if (pointInfo.is_bonus_fail) {
            binding.llBonusFail.setVisibility(View.VISIBLE);
        } else {
            binding.txtTotalAccumulatePoint.setVisibility(View.VISIBLE);
            binding.txtPointObtainMessage.setVisibility(View.VISIBLE);
            if (!TextUtil.isNull(pointInfo.total_accumulate_point)) {
                binding.txtTotalAccumulatePoint.setText("지금까지 " + TextUtil.makeStringWithComma(pointInfo.total_accumulate_point, false) + "P 벌었어요");
            } else {
                NetworkData userInfo = ProjectManager.getUserInfo();
                binding.txtTotalAccumulatePoint.setText("지금까지 " + TextUtil.makeStringWithComma(userInfo.total_accumulate_point, false) + "P 벌었어요");
            }
            if (!TextUtil.isNull(pointInfo.pet_image_name) && !TextUtil.isNull(pointInfo.foot_value)) {
                binding.txtPointObtainMessage.setText(pointInfo.pet_image_name + "가 " + TextUtil.makeStringWithComma(pointInfo.foot_value, false) + " 걸음까지 채웠어요!");
            }
            if (pointInfo.is_bonus_point) {
                binding.txtPointObtainMessage.setVisibility(View.GONE);
                binding.txtPointObtainMessage.setText("랜덤 보상은 지도에서 포인트를 획득할 때마다 받을 수 있어요.");
            }
        }





        /*
        버튼 설정
         */
        binding.txtConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
//                DlgData dlgData = new DlgData();
//                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
//                if(dlgListener!=null) dlgListener.onSendDlgData(dlgData);
            }
        });
        binding.llContent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //dismiss();
//                DlgData dlgData = new DlgData();
//                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
//                if(dlgListener!=null) dlgListener.onSendDlgData(dlgData);
            }
        });


        if (pointInfo.is_push_alarm) {
            binding.llCardReceivePoint.setVisibility(View.VISIBLE);
            binding.txtReceivePoint.setText("만보기 포인트 " + pointInfo.point + "P 받았어요");
            binding.txtReceivePoint.post(() -> {
                Shader shader = new LinearGradient(
                        0, 0, binding.txtReceivePoint.getWidth(), 0,
                        new int[]{Color.parseColor("#0C7C7A"), Color.parseColor("#1C9593"), Color.parseColor("#2CAFAC")},
                        null,
                        Shader.TileMode.CLAMP
                );
                binding.txtReceivePoint.getPaint().setShader(shader);
                binding.txtReceivePoint.invalidate();
            });
            Animation animation = AnimationUtils.loadAnimation(baseActivity, R.anim.down_ani);
            binding.llCardReceivePoint.startAnimation(animation);
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (binding.llCardReceivePoint.getVisibility() == View.VISIBLE) {
                        Animation animation = AnimationUtils.loadAnimation(baseActivity, R.anim.up_ani);
                        animation.setAnimationListener(new Animation.AnimationListener() {
                            @Override
                            public void onAnimationStart(Animation animation) {

                            }

                            @Override
                            public void onAnimationEnd(Animation animation) {
                                binding.llCardReceivePoint.setVisibility(View.GONE);
                            }

                            @Override
                            public void onAnimationRepeat(Animation animation) {

                            }
                        });
                        binding.llCardReceivePoint.startAnimation(animation);
                    }
                }
            }, 2500);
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
        Debug.showDebug("---------------------------------DlgPointObtain1,dlgDismiss");
        DlgData dlgData = new DlgData();
        dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
        if (dlgListener != null) dlgListener.onSendDlgData(dlgData);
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
