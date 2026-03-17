package com.univer.catchit.view.dialog;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.fragment.app.DialogFragment;

import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgAlertBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;


public class DlgAlert extends BaseDlgFragment {


    private DlgAlertBinding binding;
    public DialogListener dlgListener;
    private String btnMessage;
    private String title;
    private String message;
    private boolean isCancel;
    private String pointMessage;


    public void setDialogSetting(DialogListener listener,String title, String message, String btnMessage,String pointMessage,boolean isCancel) {
        this.dlgListener    =   listener;
        this.title = title;
        this.btnMessage = btnMessage;
        this.message = message;
        this.isCancel = isCancel;
        this.pointMessage = pointMessage;

    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgAlertBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    @Override
    public void init() {

        binding.txtAlertTitle.setText(title);
        binding.txtAlertMessage.setText(message);
        if(!TextUtil.isNull(pointMessage)){
            String message = binding.txtAlertMessage.getText().toString();
            SpannableString content = new SpannableString(message);


            int targetStartIndex1 = message.indexOf(pointMessage);
            int targetEndIndex1 = targetStartIndex1 + (pointMessage).length();

            content.setSpan(new ForegroundColorSpan(Color.parseColor("#666666")), targetStartIndex1, targetEndIndex1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            content.setSpan(new ClickableSpan() {

                @Override
                public void onClick(View widget) {
                    // 문의 하러 가기
                    dismiss();
                    baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_INQUIRY_WRITE, null,false);
                }
            }, targetStartIndex1, targetEndIndex1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);


            binding.txtAlertMessage.setMovementMethod(LinkMovementMethod.getInstance());
            binding.txtAlertMessage.setText(content);
        }
        binding.txtConfirm.setText(btnMessage);
        binding.txtConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType =DlgData.DLG_SELECT.CONFIRM;
                if(dlgListener!=null) dlgListener.onSendDlgData(dlgData);
            }
        });
        if(isCancel){
            setCancelable(false);
        }

    }







    @Override
    public void dataUpdate() {

    }

    @Override
    public void uiRefresh() {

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
    public void dlgDismiss() {

    }

    @Override
    public void dlgCancel() {

    }


    @Override
    public void onActivityCreated(Bundle arg0) {
        super.onActivityCreated(arg0);
        getDialog().getWindow()
                .getAttributes().windowAnimations = R.style.DialogAnimation;
    }
}
