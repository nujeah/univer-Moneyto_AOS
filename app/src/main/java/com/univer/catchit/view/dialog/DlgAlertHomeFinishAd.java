package com.univer.catchit.view.dialog;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgAlertHomeFinishAdBinding;
import com.univer.catchit.listener.AdLoadListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.ProjectManager;

import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroViewAd;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;


public class DlgAlertHomeFinishAd extends BaseDlgFragment {


    private DlgAlertHomeFinishAdBinding binding;
    public DialogListener dlgListener;


    public void setDialogSetting(DialogListener listener) {
        this.dlgListener    =   listener;
    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if(daroBannerAdView1!=null)daroBannerAdView1.destroy();
        if(daroBannerAdView2!=null)daroBannerAdView2.destroy();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgAlertHomeFinishAdBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    private DaroBannerAdView daroBannerAdView1;
    private DaroBannerAdView daroBannerAdView2;
    @Override
    public void init() {



        if(ProjectManager.isDaro()){
            daroBannerAdView1 = ProjectManager.setDaroBanner(baseActivity, binding.llTopAdView,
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
                        }

                        @Override
                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                            Debug.showDebug("daroAdLoadError[llAdView1] ------->>"+daroAdLoadError.getMessage());
                        }
                    }
            );

            daroBannerAdView2 = ProjectManager.setDaroBanner(baseActivity, binding.llAdView,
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
                        }

                        @Override
                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                            Debug.showDebug("daroAdLoadError ------->>"+daroAdLoadError.getMessage());
                        }
                    }
            );
        }else{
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






        /*
        클릭 설정
         */
        binding.llContent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        binding.txtAppFinish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                if(dlgListener!=null) dlgListener.onSendDlgData(dlgData);
            }
        });
        binding.txtNoAppFinish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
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
    public void dlgDismiss() {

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
