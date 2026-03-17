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
import com.univer.catchit.databinding.DlgChristmasBoxPetSuccessBinding;
import com.univer.catchit.databinding.DlgChristmasBoxSuccessBinding;
import com.univer.catchit.listener.DialogListener;


public class DlgChristmasBoxPetSuccess extends BaseDlgFragment {


    private DlgChristmasBoxPetSuccessBinding binding;
    public DialogListener dlgListener;

    private NetworkData dlgInfo;

    public void setDialogSetting(DialogListener listener,
                                 NetworkData dlgInfo) {
        this.dlgListener    =   listener;
        this.dlgInfo = dlgInfo;

    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgChristmasBoxPetSuccessBinding.inflate(inflater, container, false);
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
                if(dlgListener!=null) dlgListener.onSendDlgData(dlgData);
            }
        });
        binding.txtMessage.setText(dlgInfo.pet_image_name+" 획득");
        Picasso.get().load(dlgInfo.smile_image_path_no_bg).into(binding.imgPetIcon);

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
