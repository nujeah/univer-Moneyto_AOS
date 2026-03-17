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
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgAlertIconSelect2Binding;
import com.univer.catchit.databinding.DlgAlertShopAuthImageConfirmBinding;
import com.univer.catchit.listener.DialogListener;

import java.io.File;


public class DlgAlertShopAuthImageConfirm extends BaseDlgFragment {


    private DlgAlertShopAuthImageConfirmBinding binding;
    public DialogListener dlgListener;

    private File file;

    public void setDialogSetting(DialogListener listener,
                                 File file) {
        this.dlgListener    =   listener;
        this.file = file;

    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgAlertShopAuthImageConfirmBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    @Override
    public void init() {



        /*
        이미지 설정
         */
        Picasso.get().load(file).into(binding.imgShopAuth);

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
        binding.txtCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CANCEL;
                if(dlgListener!=null) dlgListener.onSendDlgData(dlgData);
            }
        });

        binding.llContent.setOnClickListener(new View.OnClickListener() {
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
