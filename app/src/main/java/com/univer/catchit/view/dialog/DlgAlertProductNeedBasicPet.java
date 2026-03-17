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
import com.univer.catchit.databinding.DlgAlertProductNeedBasicPetBinding;
import com.univer.catchit.databinding.DlgAlertProductShortagePointBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.TextUtil;


public class DlgAlertProductNeedBasicPet extends BaseDlgFragment {


    private DlgAlertProductNeedBasicPetBinding binding;
    public DialogListener dlgListener;
    private String message;
    private NetworkData petInfo;

    public void setDialogSetting(DialogListener listener, NetworkData petInfo, String message) {
        this.dlgListener    =   listener;
        this.petInfo = petInfo;
        this.message = message;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgAlertProductNeedBasicPetBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    @Override
    public void init() {


        /*
        클릭 설정
         */
        binding.imgPopupClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        binding.txtConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                if(!TextUtil.isNull(petInfo.invite_select_yn) && petInfo.invite_select_yn.equals("y")){
                    DlgData dlgData = new DlgData();
                    dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                    dlgListener.onSendDlgData(dlgData);
                }

            }
        });
        binding.txtCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CANCEL;
                dlgData.selectData = petInfo;
                dlgListener.onSendDlgData(dlgData);
            }
        });

        binding.llContent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });


        /*
        데이터 설정
         */
        binding.txtCancel.setVisibility(View.GONE);
        if(!TextUtil.isNull(petInfo.sales_yn) && petInfo.sales_yn.equals("y")){
            binding.txtCancel.setText(petInfo.pet_image_name+ " 바로 구매하기");
            binding.txtCancel.setVisibility(View.VISIBLE);
        }

        if(!TextUtil.isNull(petInfo.invite_select_yn) && petInfo.invite_select_yn.equals("y")){
            binding.txtConfirm.setText("친구초대하고 펫 1종 더 받기");
        }else{
            binding.txtConfirm.setText("언제 찾아올지 몰라요");
        }


        binding.txtFailMessage.setText(message);
        if(!TextUtil.isNull(petInfo.basic_image_path_no_bg)){
            Picasso.get().load(petInfo.basic_image_path_no_bg).into(binding.imgPet);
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
