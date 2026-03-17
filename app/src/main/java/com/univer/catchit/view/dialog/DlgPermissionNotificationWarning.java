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
import com.univer.catchit.databinding.DlgPermissionNotificationBinding;
import com.univer.catchit.databinding.DlgPermissionNotificationWarningBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.TextUtil;


public class DlgPermissionNotificationWarning extends BaseDlgFragment {


    private DlgPermissionNotificationWarningBinding binding;
    public DialogListener dlgListener;
    private String title;
    private String message;
    private String okTitle;
    private String cancelTitle;




    public void setDialogSetting(DialogListener listener, String title, String message, String okTitle, String cancelTitle) {
        this.dlgListener    =   listener;
        this.title = title;
        this.message = message;
        this.okTitle = okTitle;
        this.cancelTitle =cancelTitle;
    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgPermissionNotificationWarningBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    @Override
    public void init() {
        setCancelable(false);

        /*
        UI설정
         */
        binding.txtCancel.setText(cancelTitle);
        binding.txtConfirm.setText(okTitle);
        binding.txtAlertTitle.setText(title);
        binding.txtAlertMessage.setText(message);
        if(TextUtil.isNull(cancelTitle))binding.txtCancel.setVisibility(View.GONE);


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
        binding.txtCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CANCEL;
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
                .getAttributes().windowAnimations = R.style.DialogAnimation2;
    }
}
