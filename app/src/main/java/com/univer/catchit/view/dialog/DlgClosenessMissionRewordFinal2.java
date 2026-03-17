package com.univer.catchit.view.dialog;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.fragment.app.DialogFragment;

import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgClosenessMissionRewordFinish2Binding;
import com.univer.catchit.databinding.DlgClosenessMissionRewordFinishBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;


public class DlgClosenessMissionRewordFinal2 extends BaseDlgFragment {


    private DlgClosenessMissionRewordFinish2Binding binding;
    public DialogListener dlgListener;
    private NetworkData closenessMissionInfo;

    public void setDialogSetting(DialogListener listener,NetworkData closenessMissionInfo) {
        this.dlgListener    =   listener;
        this.closenessMissionInfo =closenessMissionInfo;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgClosenessMissionRewordFinish2Binding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    @Override
    public void init() {
        ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView, 0);

        binding.llContent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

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


        uiRefresh();
    }







    @Override
    public void dataUpdate() {

    }

    @Override
    public void uiRefresh() {
        if(closenessMissionInfo == null)return;
        int missionCycle = TextUtil.getStringToInt(closenessMissionInfo.mission_cycle, 1);
        switch (missionCycle){
            case 2:
                binding.imgClosenessMissionContent1.setBackgroundResource(R.drawable.img_smail_suho_large);
                binding.txtClosenessMissionContent1.setText("새로운 펫, 수호가 찾아왔어요!");
                TextUtil.setTextViewColorPartial(binding.txtClosenessMissionContent1, binding.txtClosenessMissionContent1.getText().toString(),"수호","#8BCBF1", DefineUtil.lineseedsanskrboldFont, false);


                break;
        }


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
