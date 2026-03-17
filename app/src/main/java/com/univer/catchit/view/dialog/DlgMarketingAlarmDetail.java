package com.univer.catchit.view.dialog;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.fragment.app.DialogFragment;

import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgMarketingAlarmBinding;
import com.univer.catchit.databinding.DlgMarketingAlarmDetailBinding;
import com.univer.catchit.listener.DialogListener;


public class DlgMarketingAlarmDetail extends BaseDlgFragment {


    private DlgMarketingAlarmDetailBinding binding;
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
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgMarketingAlarmDetailBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    @Override
    public void init() {
        setCancelable(false);

        binding.viewTitle.imgClose.setVisibility(View.VISIBLE);
        binding.viewTitle.imgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        binding.txtAgreeContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType =DlgData.DLG_SELECT.CONFIRM;
                if(dlgListener!=null) dlgListener.onSendDlgData(dlgData);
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
