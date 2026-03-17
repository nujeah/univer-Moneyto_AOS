package com.univer.catchit.view.dialog;

import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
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
import com.univer.catchit.databinding.DlgChristmasResultBinding;
import com.univer.catchit.databinding.DlgPointObtainIngBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;

import droom.daro.view.DaroBannerAdView;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;


public class DlgChristmasResult extends BaseDlgFragment {


    private DlgChristmasResultBinding binding;
    public DialogListener dlgListener;
    private NetworkData pointInfo;


    public void setDialogSetting(DialogListener listener, NetworkData pointInfo) {
        this.dlgListener    =   listener;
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
        binding = DlgChristmasResultBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }



    @Override
    public void init() {

        /*
        광고 설정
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

        /*
        버튼 설정
         */
        binding.txtCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CANCEL;
                if (dlgListener != null) dlgListener.onSendDlgData(dlgData);
            }
        });

        binding.llConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                if (dlgListener != null) dlgListener.onSendDlgData(dlgData);
            }
        });
        binding.llStep3Confirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CANCEL;
                if (dlgListener != null) dlgListener.onSendDlgData(dlgData);
            }
        });

        binding.llStep1Confirm.setVisibility(View.GONE);
        binding.llStep3Confirm.setVisibility(View.GONE);
        binding.txtObtainPoint.setText("크리스마스 "+pointInfo.bellStep+"벨 획득!");
        if(pointInfo.bellStep == 1){
            binding.txtConfirm.setText("3벨 더 받기");
            binding.llStep1Confirm.setVisibility(View.VISIBLE);
        }else{
            binding.llStep3Confirm.setVisibility(View.VISIBLE);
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





    private boolean isFragmentActive = true;
    @Override
    public void onPause() {
        super.onPause();
        isFragmentActive = false;

    }

    @Override
    public void onResume() {
        super.onResume();
        isFragmentActive = true;
//        binding.llNativeToFeedLayout.setNativeUnitId(DefineUtil.BUZZVIL_POINT_NATIVE_ID);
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

}
