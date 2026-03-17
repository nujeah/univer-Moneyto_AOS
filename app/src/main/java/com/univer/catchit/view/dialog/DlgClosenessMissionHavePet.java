package com.univer.catchit.view.dialog;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.fragment.app.DialogFragment;

import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgClosenessMissionHavePetBinding;
import com.univer.catchit.databinding.DlgClosenessMissionNotReadyBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;

public class DlgClosenessMissionHavePet extends BaseDlgFragment {


    private DlgClosenessMissionHavePetBinding binding;
    public DialogListener dlgListener;
    private NetworkData closenessMission;


    public void setDialogSetting(DialogListener listener, NetworkData closenessMission) {
        this.dlgListener    =   listener;
        this.closenessMission = closenessMission;
    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgClosenessMissionHavePetBinding.inflate(inflater, container, false);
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


        binding.txtConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });



        uiRefresh();
    }







    @Override
    public void dataUpdate() {

    }

    @Override
    public void uiRefresh() {



        TextUtil.setTextViewColorPartial(binding.txtTitle, binding.txtTitle.getText().toString(),"100P", "#FED336", DefineUtil.lineseedsanskrboldFont,false);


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
