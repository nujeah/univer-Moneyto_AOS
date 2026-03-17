package com.univer.catchit.view.dialog;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.fragment.app.DialogFragment;
import androidx.webkit.internal.ApiFeature;

import com.squareup.picasso.Picasso;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgAlertPetNoSendInformationBinding;
import com.univer.catchit.databinding.DlgInitSkinRewordBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;

import java.util.ArrayList;


public class DlgInitSkinReword extends BaseDlgFragment {


    private DlgInitSkinRewordBinding binding;
    public DialogListener dlgListener;
    private int step =1;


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
        binding = DlgInitSkinRewordBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    @Override
    public void init() {

        NetworkData userInfo = ProjectManager.getUserInfo();
        if(userInfo == null){
            dismiss();
            return;
        }
        ArrayList<NetworkData> myPetList = userInfo.my_pet_list;
        if(myPetList == null || myPetList.size() ==0){
            dismiss();
            return;
        }
        NetworkData basicPetInfo = null;
        for (NetworkData item: myPetList){
            if(item.basic_yn.equals("y")){
                basicPetInfo = item;
                break;
            }
        }
        if(basicPetInfo == null){
            dismiss();
            return;
        }

        String welCome = "처음 만난 "+userInfo.name+"님을 위해\n"+basicPetInfo.name+"가 선물을 가져왔어요!";
        binding.txtInitSkinWelcome.setText(welCome);
        Picasso.get().load(basicPetInfo.basic_image_path_no_bg).into(binding.imgPet);

        binding.llStep1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                step = 2;
                uiRefresh();
            }
        });
        binding.llStep2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                dlgListener.onSendDlgData(dlgData);
            }
        });


        uiRefresh();



    }



    @Override
    public void dataUpdate() {

    }

    @Override
    public void uiRefresh() {
        binding.llStep1.setVisibility(View.GONE);
        binding.llStep2.setVisibility(View.GONE);
        if(step == 1){
            binding.llStep1.setVisibility(View.VISIBLE);
        }
        if(step == 2){
            binding.llStep2.setVisibility(View.VISIBLE);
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
