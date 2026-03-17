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
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgAlertNoSendPetBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.TextUtil;


public class DlgAlertNoSendPet extends BaseDlgFragment {


    private DlgAlertNoSendPetBinding binding;
    public DialogListener dlgListener;
    private NetworkData info;


    public void setDialogSetting(DialogListener listener,
                                 NetworkData info) {
        this.dlgListener    =   listener;
        this.info = info;
    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgAlertNoSendPetBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    @Override
    public void init() {
        if(info == null){
            dismiss();
            return;
        }

        binding.txtDlgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        binding.llMenuBenefitGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                dlgListener.onSendDlgData(dlgData);
            }
        });


        binding.txtTodayMaxPoint.setText("현재 지도에 있는 포인트는\n" +
                "하루에 "+ TextUtil.makeStringWithComma(info.today_max_point,false) +"P까지 받을 수 있어요.");
        binding.txtTodayRemainPoint.setText(TextUtil.makeStringWithComma(info.remain_point,false)+"P");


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
