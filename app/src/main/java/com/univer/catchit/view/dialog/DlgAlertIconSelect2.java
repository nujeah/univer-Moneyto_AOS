package com.univer.catchit.view.dialog;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.LinearLayout;

import androidx.fragment.app.DialogFragment;

import com.squareup.picasso.Picasso;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgAlertIconSelect2Binding;
import com.univer.catchit.databinding.DlgAlertIconSelectBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;


public class DlgAlertIconSelect2 extends BaseDlgFragment {


    private DlgAlertIconSelect2Binding binding;
    public DialogListener dlgListener;

    private String btnMessageCancel;
    private String btnMessageOk;
    private String title;
    private boolean isCancel;
    private boolean isOk;
    private String imageUrl;
    private boolean isBackCancel;

    public void setDialogSetting(DialogListener listener,
                                 String btnMessageCancel,
                                 String btnMessageOk,
                                 String title,
                                 String imageUrl,
                                 boolean isCancel,
                                 boolean isOk,
                                 boolean isBackCancel) {
        this.dlgListener    =   listener;
        this.btnMessageOk = btnMessageOk;
        this.btnMessageCancel = btnMessageCancel;
        this.title = title;
        this.isCancel = isCancel;
        this.isOk = isOk;
        this.imageUrl = imageUrl;
        this.isBackCancel = isBackCancel;

    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgAlertIconSelect2Binding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    @Override
    public void init() {

        /*
        초기값 설정
         */
        binding.txtAlertTitle.setText(title);
        binding.txtConfirm.setText(btnMessageOk);
        binding.txtCancel.setText(btnMessageCancel);

        binding.txtCancel.setVisibility(View.GONE);
        binding.txtConfirm.setVisibility(View.GONE);
        binding.viewDiv.setVisibility(View.GONE);
        if(isOk && isCancel)binding.viewDiv.setVisibility(View.VISIBLE);
        if(isOk)binding.txtConfirm.setVisibility(View.VISIBLE);
        if(isCancel)binding.txtCancel.setVisibility(View.VISIBLE);
        if(isBackCancel){
            setCancelable(false);
        }

        /*
        이미지 설정
         */
        Picasso.get().load(imageUrl).into(binding.imgAlertIcon);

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
