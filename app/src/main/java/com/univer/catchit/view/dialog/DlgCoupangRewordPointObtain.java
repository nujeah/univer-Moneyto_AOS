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
import com.buzzvil.buzzbenefit.buzznative.BuzzMediaView;
import com.buzzvil.buzzbenefit.buzznative.BuzzNative;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAd;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAdView;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeRefreshEventsListener;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeViewBinder;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgCoupangRewordPointObtainBinding;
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


public class DlgCoupangRewordPointObtain extends BaseDlgFragment {


    private DlgCoupangRewordPointObtainBinding binding;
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
        binding = DlgCoupangRewordPointObtainBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();

    }

    private boolean isBuzzvil = false;

    private void bottomButtonVisibleCheck() {

        if ( isBuzzvil) {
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

    }



    @Override
    public void init() {
        bottomButtonVisibleCheck();



        /*
        광고 설정
         */

            binding.llBuzzvilView.setVisibility(View.VISIBLE);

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
                    isBuzzvil = true;
                    bottomButtonVisibleCheck();
                }

                @Override
                public void onFailure(@NonNull BuzzAdError buzzAdError) {
                    isBuzzvil = true;
                    bottomButtonVisibleCheck();
                }
            });




        /*4초 뒤에 광고둘다 false일 경우 */
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if( !isBuzzvil){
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

        binding.txtObtainPoint.setText(TextUtil.makeStringWithComma(pointInfo.point, false) + "포인트 추가 획득!");
        binding.txtTotalAccumulatePoint.setText("지금까지 " + TextUtil.makeStringWithComma(pointInfo.total_accumulate_point, false) + "P 벌었어요");

        binding.llClose.setVisibility(View.VISIBLE);
//        binding.imgConfirm.setVisibility(View.VISIBLE);
        binding.txtConfirm.setText("추가 선물 뽑기");
        if (!pointInfo.is_bonus_point) {
            binding.llClose.setVisibility(View.INVISIBLE);
            binding.imgConfirm.setVisibility(View.GONE);
            binding.txtConfirm.setText("확인");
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
