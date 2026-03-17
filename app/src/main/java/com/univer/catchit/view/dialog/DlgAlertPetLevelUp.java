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
import com.univer.catchit.databinding.DlgAlertPetLevelUpBinding;
import com.univer.catchit.databinding.DlgAlertProductPaymentCompleteBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.image.CircleTransform;


public class DlgAlertPetLevelUp extends BaseDlgFragment {


    private DlgAlertPetLevelUpBinding binding;
    public DialogListener dlgListener;
    public NetworkData levelUpPetInfo;

    public void setDialogSetting(DialogListener listener, NetworkData levelUpPetInfo) {
        this.dlgListener    =   listener;
        this.levelUpPetInfo = levelUpPetInfo;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgAlertPetLevelUpBinding.inflate(inflater, container, false);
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


        /*
        UI설정
         */
        binding.txtPetLevelUpMessage.setText("LV."+levelUpPetInfo.level+" "+levelUpPetInfo.pet_image_name+"로 진화했어요!");
        binding.txtPetLevelUpMessage2.setText("펫 Lv."+levelUpPetInfo.level+" 진화 성공!");
        TextUtil.setTextViewColorPartial(binding.txtPetLevelUpMessage2, binding.txtPetLevelUpMessage2.getText().toString(),"진화 성공!","#ffffff",null,false);
        if(!TextUtil.isNull(levelUpPetInfo.basic_image_path)){
            Picasso.get().load(levelUpPetInfo.basic_image_path).into(binding.imgProduct);
            Picasso.get().load(levelUpPetInfo.basic_image_path).transform(new CircleTransform()).into(binding.imgPet2);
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
