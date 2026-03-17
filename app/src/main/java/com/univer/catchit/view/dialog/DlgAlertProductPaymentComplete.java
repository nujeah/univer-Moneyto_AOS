package com.univer.catchit.view.dialog;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.fragment.app.DialogFragment;

import com.squareup.picasso.Picasso;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgAlertProductPaymentCompleteBinding;
import com.univer.catchit.databinding.DlgAlertProductShortagePointBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.TextUtil;


public class DlgAlertProductPaymentComplete extends BaseDlgFragment {


    private DlgAlertProductPaymentCompleteBinding binding;
    public DialogListener dlgListener;
    public NetworkData productCompleteInfo;

    public void setDialogSetting(DialogListener listener, NetworkData productCompleteInfo) {
        this.dlgListener    =   listener;
        this.productCompleteInfo = productCompleteInfo;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgAlertProductPaymentCompleteBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    @Override
    public void init() {


        /*
        클릭 설정
         */

        binding.txtConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                dlgListener.onSendDlgData(dlgData);
            }
        });
        binding.txtCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CANCEL;
                dlgListener.onSendDlgData(dlgData);
            }
        });
        binding.llContent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CANCEL;
                dlgListener.onSendDlgData(dlgData);
            }
        });


        /*
        UI설정
         */
        boolean isPetProduct = false;
        boolean isGiftProduct = false;
        if(productCompleteInfo!=null && !TextUtil.isNull(productCompleteInfo.pet_image_id)) isPetProduct = true;
        if(productCompleteInfo!=null && !TextUtil.isNull(productCompleteInfo.gift_id)) isGiftProduct = true;

        if(isPetProduct){
            binding.txtProductBrandTitle.setText(productCompleteInfo.name);
            binding.txtProductName.setText(productCompleteInfo.pet_image_name);
            if(!TextUtil.isNull(productCompleteInfo.basic_image_path)){
                Picasso.get().load(productCompleteInfo.basic_image_path).into(binding.imgProduct);
            }
            if(productCompleteInfo.upgrade_yn.equals("y")){
                binding.txtConfirm.setText("펫 스킨 보러가기");
                binding.txtProductNotiMessage.setText("언제든지 구매한 스킨을 장착할 수 있어요.");
            }else{
                binding.txtConfirm.setText("펫 보러 가기");
                binding.txtProductNotiMessage.setText("지금부터 "+productCompleteInfo.pet_image_name+"와 함께 포인트를 수집할 수 있어요!");
            }

        }
        if(isGiftProduct){
            binding.txtProductBrandTitle.setText(productCompleteInfo.brand_name);
            if(!TextUtil.isNull(productCompleteInfo.goods_img_b)){
                Picasso.get().load(productCompleteInfo.goods_img_b).into(binding.imgProduct);
            }

            binding.txtProductName.setText(productCompleteInfo.goods_name);

            binding.txtConfirm.setText("내 상품 가기");
            binding.txtProductNotiMessage.setText("구매하신 제품의 쿠폰을 메시지로 보내드렸어요.\n구매 내역은 [내 상품]에서도 확인이 가능해요");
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

    }

    @Override
    public void dlgCancel() {
        DlgData dlgData = new DlgData();
        dlgData.dlgBtnType = DlgData.DLG_SELECT.CANCEL;
        dlgListener.onSendDlgData(dlgData);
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
