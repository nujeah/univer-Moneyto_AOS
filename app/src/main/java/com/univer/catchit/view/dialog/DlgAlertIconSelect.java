package com.univer.catchit.view.dialog;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.LinearLayout;

import androidx.fragment.app.DialogFragment;

import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgAlertIconSelectBinding;
import com.univer.catchit.databinding.DlgAlertSelect2Binding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;


public class DlgAlertIconSelect extends BaseDlgFragment {


    private DlgAlertIconSelectBinding binding;
    public DialogListener dlgListener;

    private String btnMessageCancel;
    private String btnMessageOk;
    private String title;
    private String message;
    private boolean isCancel;
    private boolean isOk;
    private int imgRes;
    private boolean isBackCancel;

    public void setDialogSetting(DialogListener listener,
                                 String btnMessageCancel,
                                 String btnMessageOk,
                                 String title,
                                 String message,
                                 int imgRes,
                                 boolean isCancel,
                                 boolean isOk,
                                 boolean isBackCancel) {
        this.dlgListener    =   listener;
        this.btnMessageOk = btnMessageOk;
        this.btnMessageCancel = btnMessageCancel;
        this.title = title;
        this.message = message;
        this.isCancel = isCancel;
        this.isOk = isOk;
        this.imgRes = imgRes;
        this.isBackCancel = isBackCancel;

    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgAlertIconSelectBinding.inflate(inflater, container, false);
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
        binding.txtAlertMessage.setText(message);
        binding.txtConfirm.setText(btnMessageOk);
        if(btnMessageOk.equals("탈퇴하기")){
            binding.txtConfirm.setTextColor(Color.parseColor("#222222"));
        }
        binding.txtCancel.setText(btnMessageCancel);
        binding.imgAlertIcon.setBackgroundResource(imgRes);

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
        아이콘 사이즈 설정
         */
        LinearLayout.LayoutParams imgParams = (LinearLayout.LayoutParams) binding.imgAlertIcon.getLayoutParams();
        if(imgRes == R.drawable.img_caution){
            imgParams.width = (int) (DefineUtil.DESTINY * 100);
            imgParams.height = (int) (DefineUtil.DESTINY * 100);
        }else if(imgRes == R.drawable.img_pop_deer_02){
            imgParams.width = (int) (DefineUtil.DESTINY * 74);
            imgParams.height = (int) (DefineUtil.DESTINY * 127);
        }
        binding.imgAlertIcon.setLayoutParams(imgParams);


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
