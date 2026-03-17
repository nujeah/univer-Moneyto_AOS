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
import com.univer.catchit.databinding.DlgAlertPetNoSendInformationBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;


public class DlgAlertNoSendPetInformation extends BaseDlgFragment {


    private DlgAlertPetNoSendInformationBinding binding;
    public DialogListener dlgListener;
    private String type;


    public void setDialogSetting(DialogListener listener, String type) {
        this.dlgListener    =   listener;
        this.type = type;
    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgAlertPetNoSendInformationBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    @Override
    public void init() {

        binding.llContent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        binding.txtDlgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        if(!TextUtil.isNull(type)){
            if(type.equals("strength")){
                binding.title1.setText("체력은 펫이 하루 동안\n" +
                        "이동할 수 있는 최대 거리예요.");
                binding.title2.setText("펫의 체력은 다음날이 되면 자동으로 충전돼요.");
                binding.img1.setBackgroundResource(R.drawable.img_popup_01);
            }else if(type.equals("power")){
                binding.title1.setText("힘은 펫이 한 번에 가져올 수 있는\n" +
                        "최대 포인트 액수예요.");
                binding.title2.setText("펫이 레벨업할수록 더 큰 포인트를 가져올 수 있어요.");
                binding.img1.setBackgroundResource(R.drawable.img_popup_02);
            }
        }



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
