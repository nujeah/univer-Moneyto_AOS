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
import com.univer.catchit.databinding.DlgAlertSelect2Binding;
import com.univer.catchit.databinding.DlgAlertSelectBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;


public class DlgAlertSelect2 extends BaseDlgFragment {


    private DlgAlertSelect2Binding binding;
    public DialogListener dlgListener;

    private String btnMessageCancel;
    private String btnMessageOk;
    private String title;
    private String message;
    private String pointMessage;

    public void setDialogSetting(DialogListener listener, String btnMessageCancel, String btnMessageOk,String title, String message, String pointMessage) {
        this.dlgListener    =   listener;
        this.btnMessageOk = btnMessageOk;
        this.btnMessageCancel = btnMessageCancel;
        this.title = title;
        this.message = message;
        this.pointMessage = pointMessage;

    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgAlertSelect2Binding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        dataUpdate();
        uiRefresh();

        return binding.getRoot();
    }


    @Override
    public void init() {

        binding.txtAlertTitle.setText(title);
        binding.txtAlertMessage.setText(message);
        if(!TextUtil.isNull(pointMessage)){
            TextUtil.setTextViewColorPartial(binding.txtAlertMessage,binding.txtAlertMessage.getText().toString(),pointMessage,"#f62307", DefineUtil.boldFont,false);
        }
        binding.txtConfirm.setText(btnMessageOk);
        binding.txtCancel.setText(btnMessageCancel);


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
