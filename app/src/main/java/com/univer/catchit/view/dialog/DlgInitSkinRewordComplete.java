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
import com.univer.catchit.databinding.DlgInitSkinRewordBinding;
import com.univer.catchit.databinding.DlgInitSkinRewordCompleteBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.ProjectManager;

import java.util.ArrayList;


public class DlgInitSkinRewordComplete extends BaseDlgFragment {


    private DlgInitSkinRewordCompleteBinding binding;
    public DialogListener dlgListener;
    public NetworkData rewordInfo;

    public void setDialogSetting(DialogListener listener, NetworkData rewordInfo
    ) {
        this.dlgListener    =   listener;
        this.rewordInfo = rewordInfo;
    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgInitSkinRewordCompleteBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    @Override
    public void init() {

        binding.txtConfirm.setText("친구 초대하고 "+rewordInfo.name+" 받기");
        Picasso.get().load(rewordInfo.basic_image_path_no_bg).into(binding.imgPatPet);
        binding.txtPatPetTitle.setText("\uD83C\uDF89 "+rewordInfo.pet_image_name+" 스킨 당첨!");
        binding.llContent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        binding.txtClose.setOnClickListener(new View.OnClickListener() {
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
                dlgData.dlgBtnType =DlgData.DLG_SELECT.CONFIRM;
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
