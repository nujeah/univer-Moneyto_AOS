package com.univer.catchit.view.dialog;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgAlertProductConfirmBinding;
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


public class DlgAlertProductConfirm extends BaseDlgFragment {


    private DlgAlertProductConfirmBinding binding;
    public DialogListener dlgListener;
    private NetworkData productInfo;

    public void setDialogSetting(DialogListener listener, NetworkData productInfo) {
        this.dlgListener    =   listener;
        this.productInfo    = productInfo;
    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgAlertProductConfirmBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if(daroBannerAdView!=null)daroBannerAdView.destroy();
    }

    private DaroBannerAdView daroBannerAdView;
    @Override
    public void init() {


        if(ProjectManager.isDaro()){
            daroBannerAdView = ProjectManager.setDaroBanner(baseActivity, binding.llAdView,
                    "0179cd24-38da-44c3-811c-a1793511a970",
                    "moneyto_aos_banner_popup",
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
        }else{
            if (BaseActivity.popupAdview != null && BaseActivity.popupAdview.length > 1 && BaseActivity.popupAdview[1] != null) {
                ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView, BaseActivity.popupAdview[1]);
            } else {
                ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView, 1);
            }
        }


        boolean isPetProduct = false;
        boolean isGiftProduct = false;
        if(productInfo!=null && !TextUtil.isNull(productInfo.pet_id)) isPetProduct = true;
        if(productInfo!=null && !TextUtil.isNull(productInfo.gift_id)) isGiftProduct = true;

        /*
        사용자 정보에서 포인트 정보 가져오기
         */
        NetworkData userInfo = ProjectManager.getUserInfo();
        int totalPoint = TextUtil.getStringToInt(userInfo.total_point, 0);
        int productPoint = 0;
        int remainPoint = 0;

        if(isPetProduct){
            binding.txtProductBrandTitle.setText(productInfo.name);
            binding.txtProductName.setText(productInfo.pet_image_name);
            binding.txtProductPoint.setText(TextUtil.makeStringWithComma(productInfo.point,false)+"포인트");
            productPoint = TextUtil.getStringToInt(productInfo.point,0);
        }
        if(isGiftProduct){
            binding.txtProductBrandTitle.setText(productInfo.brand_name);
            binding.txtProductName.setText(productInfo.goods_name);
            binding.txtProductPoint.setText(TextUtil.makeStringWithComma(productInfo.sale_price,false)+"포인트");
            productPoint = TextUtil.getStringToInt(productInfo.sale_price,0);
        }

        remainPoint = totalPoint - productPoint;


        binding.llPointEnough.setVisibility(View.GONE);
        binding.txtNoEnoughPoint.setVisibility(View.GONE);
        binding.llPointEnoughBtn.setVisibility(View.GONE);
        binding.txtPointPaymentGo.setVisibility(View.GONE);
        binding.txtPointNoEnough.setVisibility(View.GONE);

        binding.txtTotalPoint.setText(TextUtil.makeStringWithComma(""+totalPoint,false)+" 포인트");
        binding.txtAfterRemainPoint.setText(TextUtil.makeStringWithComma(""+remainPoint,false)+" 포인트");
        if(remainPoint<0){
            binding.txtAfterRemainPoint.setTextColor(Color.parseColor("#f62424"));
            binding.txtNoEnoughPoint.setVisibility(View.VISIBLE);
            //binding.txtPointPaymentGo.setVisibility(View.VISIBLE);
            binding.txtPointNoEnough.setVisibility(View.VISIBLE);
            String remainPointStr = TextUtil.makeStringWithComma(""+Math.abs(remainPoint),false)+"P";
            binding.txtNoEnoughPoint.setText(remainPointStr+"만 더 추가하면 살 수 있어요.");
            TextUtil.setTextViewColorPartial(binding.txtNoEnoughPoint, binding.txtNoEnoughPoint.getText().toString(),remainPointStr,"#2accc8", DefineUtil.boldFont,false);
        }else{
//            binding.llPointEnough.setVisibility(View.VISIBLE);
            binding.llPointEnoughBtn.setVisibility(View.VISIBLE);
        }


        /*
        클릭 설정
         */
        binding.txtCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        binding.txtConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                dlgListener.onSendDlgData(dlgData);
            }
        });
        binding.llContent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        binding.txtPointPaymentGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM2;
                dlgListener.onSendDlgData(dlgData);
            }
        });
        binding.txtPointNoEnough.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        binding.llPointEnough.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM2;
                dlgListener.onSendDlgData(dlgData);
            }
        });
        binding.txtNoEnoughPoint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM2;
                dlgListener.onSendDlgData(dlgData);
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
