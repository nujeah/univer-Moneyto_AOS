package com.univer.catchit.view.dialog;

import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import com.squareup.picasso.Picasso;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgPetPatCompleteBinding;
import com.univer.catchit.listener.AdLoadListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;

import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroViewAd;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;


public class DlgPetPatComplete extends BaseDlgFragment {


    private DlgPetPatCompleteBinding binding;
    public DialogListener dlgListener;
    private NetworkData petPatInfo;
    private boolean isGoogle =false;

    public void setDialogSetting(DialogListener listener,NetworkData petPatInfo) {
        this.dlgListener    =   listener;
        this.petPatInfo =petPatInfo;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgPetPatCompleteBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }

    private void bottomButtonVisibleCheck(){


        if(isGoogle){
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
//                    binding.spinKit1.setVisibility(View.GONE);
                    binding.txtConfirm.setVisibility(View.VISIBLE);
                }
            },500);

        }else{
            binding.txtConfirm.setVisibility(View.GONE);
//            binding.spinKit1.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if(daroBannerAdView!=null)daroBannerAdView.destroy();
    }

    private DaroBannerAdView daroBannerAdView;
    @Override
    public void init() {
        //bottomButtonVisibleCheck();


//        if(ProjectManager.isDaro()){
//            daroBannerAdView = ProjectManager.setDaroBanner(baseActivity, binding.llAdView,
//                    "0179cd24-38da-44c3-811c-a1793511a970",
//                    "moneyto_aos_banner_popup",
//                    DaroBannerSize.Banner,
//                    new DaroAdViewListener() {
//                        @Override
//                        public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
//
//                        }
//
//                        @Override
//                        public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {
//
//                        }
//
//                        @Override
//                        public void onAdLoadSuccess(@NonNull DaroViewAd ad, @NonNull DaroAdInfo daroAdInfo) {
//                            Debug.showDebug("onAdLoadSuccess[llAdView1]");
//                            isGoogle = true;
//                            bottomButtonVisibleCheck();
//                        }
//
//                        @Override
//                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
//                            Debug.showDebug("daroAdLoadError[llAdView1] ------->>"+daroAdLoadError.getMessage());
//                            isGoogle = true;
//                            bottomButtonVisibleCheck();
//                        }
//                    }
//            );
//        }
//        else{
//            ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView, 1, new AdLoadListener() {
//                @Override
//                public void loadComplete() {
//                    isGoogle = true;
//                    bottomButtonVisibleCheck();
//                }
//
//                @Override
//                public void loadFail() {
//                    isGoogle = true;
//                    bottomButtonVisibleCheck();
//                }
//            });
//        }

        /*4초 뒤에 광고둘다 false일 경우 */
//        new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                if(!isGoogle){
//                    isGoogle = true;
//                    bottomButtonVisibleCheck();
//                }
//            }
//        },4000);





//        binding.llContent.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                dismiss();
//            }
//        });

        /*
        버튼 설정
         */
        binding.txtConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                if(dlgListener!=null) dlgListener.onSendDlgData(dlgData);
            }
        });



        uiRefresh();
    }







    @Override
    public void dataUpdate() {

    }

    @Override
    public void uiRefresh() {
        if(petPatInfo ==null)return;



        binding.txtPatPetTitle.setText(petPatInfo.pet_image_name+" 쓰다듬기 성공!");


        binding.llClosenessExistValue.setVisibility(View.GONE);
        binding.llClosenessNoExistValue.setVisibility(View.GONE);
        if(TextUtil.isNull(petPatInfo.add_value) || petPatInfo.add_value.equals("-1")){
            binding.llClosenessNoExistValue.setVisibility(View.VISIBLE);
        }else{
            binding.llClosenessExistValue.setVisibility(View.VISIBLE);
        }
        binding.txtPatPetSubTitle.setText(petPatInfo.pet_image_name+" 쓰다듬기로 +"+petPatInfo.add_value);
        binding.txtTotalProgressValue.setText(""+petPatInfo.total_value);
        Picasso.get().load(petPatInfo.smile_image_path_no_bg).into(binding.imgPatPet);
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
