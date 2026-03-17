package com.univer.catchit.view.dialog;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.fragment.app.DialogFragment;

import com.squareup.picasso.Picasso;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgAlertProductShortagePointBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;


public class DlgAlertProductShortagePoint extends BaseDlgFragment {


    private DlgAlertProductShortagePointBinding binding;
    public DialogListener dlgListener;
    private NetworkData petInfo;

    public void setDialogSetting(DialogListener listener, NetworkData petInfo) {
        this.dlgListener    =   listener;
        this.petInfo        =   petInfo;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgAlertProductShortagePointBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    @Override
    public void init() {

        /*
        이미지 설정
         */
        if(petInfo!=null && !TextUtil.isNull(petInfo.cry_image_path_no_bg)){
            LinearLayoutCompat.LayoutParams params = (LinearLayoutCompat.LayoutParams) binding.imgPet.getLayoutParams();
            params.width = (int) (150 * DefineUtil.DESTINY);
            params.height = (int) (150 * DefineUtil.DESTINY);
            binding.imgPet.setLayoutParams(params);
            Picasso.get().load(petInfo.cry_image_path_no_bg).into(binding.imgPet);
        }else {
            NetworkData basicPetInfo = null;
            NetworkData userInfo = ProjectManager.getUserInfo();
            if(userInfo!=null && userInfo.my_pet_list!=null && userInfo.my_pet_list.size()>0){
                for (NetworkData item : userInfo.my_pet_list){
                    if(item.basic_yn.equals("y")){
                        basicPetInfo = item;
                        break;
                    }
                }
            }
            if(basicPetInfo!=null){
                LinearLayoutCompat.LayoutParams params = (LinearLayoutCompat.LayoutParams) binding.imgPet.getLayoutParams();
                params.width = (int) (150 * DefineUtil.DESTINY);
                params.height = (int) (150 * DefineUtil.DESTINY);
                binding.imgPet.setLayoutParams(params);
                Picasso.get().load(basicPetInfo.cry_image_path_no_bg).into(binding.imgPet);
            }else{
                binding.imgPet.setBackgroundResource(R.drawable.img_pop_deer_021);
            }

        }

        /*
        클릭 설정
         */
        binding.imgPopupClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        binding.txtConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                dlgListener.onSendDlgData(dlgData);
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
