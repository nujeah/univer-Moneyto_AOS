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
import com.univer.catchit.databinding.DlgAttendMissionRewordBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;

public class DlgAttendMissionReword extends BaseDlgFragment {


    private DlgAttendMissionRewordBinding binding;
    public DialogListener dlgListener;
    private NetworkData attendMissionInfo;
    private int tabStep = 1;
    private String nextMissionCycle;


    public void setDialogSetting(DialogListener listener, NetworkData attendMissionInfo, String nextMissionCycle) {
        this.dlgListener    =   listener;
        this.attendMissionInfo =attendMissionInfo;
        this.nextMissionCycle = nextMissionCycle;
    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgAttendMissionRewordBinding.inflate(inflater, container, false);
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

        binding.llTab1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                tabStep = 1;
                uiRefresh();
            }
        });
        binding.llTab2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                tabStep = 2;
                uiRefresh();
            }
        });

        TextUtil.setTextViewColorPartial(binding.txtAttendMissionContent1, binding.txtAttendMissionContent1.getText().toString(),"특별 보상","#B434CE", DefineUtil.lineseedsanskrboldFont, false);
        TextUtil.setTextViewColorPartial(binding.txtAttendMissionContent2, binding.txtAttendMissionContent2.getText().toString(),"티노","#00A964", DefineUtil.lineseedsanskrboldFont, false);



        uiRefresh();
    }







    @Override
    public void dataUpdate() {

    }

    @Override
    public void uiRefresh() {
//        if(petInfo == null)return;
        if(attendMissionInfo == null && TextUtil.isNull(nextMissionCycle))return;

        int missionCycle = (attendMissionInfo!=null) ? TextUtil.getStringToInt(attendMissionInfo.mission_cycle,1) : TextUtil.getStringToInt(nextMissionCycle,1);

        binding.llAttendMission1020Step.setVisibility(View.GONE);
        binding.llAttendMission30StepCycle1.setVisibility(View.GONE);
        binding.llAttendMission30StepCycleNot1.setVisibility(View.GONE);

        binding.txtTab1.setSelected(false);
        binding.txtTab1.setTypeface(DefineUtil.lineseedsanskrregularFont);
        binding.txtTab2.setSelected(false);
        binding.txtTab2.setTypeface(DefineUtil.lineseedsanskrregularFont);
        binding.viewTab1.setVisibility(View.GONE);
        binding.viewTab2.setVisibility(View.GONE);

        if(tabStep == 1){
            binding.txtTab1.setTypeface(DefineUtil.lineseedsanskrboldFont);
            binding.txtTab1.setSelected(true);
            binding.viewTab1.setVisibility(View.VISIBLE);
            binding.llAttendMission1020Step.setVisibility(View.VISIBLE);
        }else{
            binding.txtTab2.setTypeface(DefineUtil.lineseedsanskrboldFont);
            binding.txtTab2.setSelected(true);
            binding.viewTab2.setVisibility(View.VISIBLE);
            if(missionCycle == 1){
                binding.llAttendMission30StepCycle1.setVisibility(View.VISIBLE);
            }else{
                binding.llAttendMission30StepCycleNot1.setVisibility(View.VISIBLE);
            }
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
                .getAttributes().windowAnimations = R.style.DialogAnimation2;
    }
}
