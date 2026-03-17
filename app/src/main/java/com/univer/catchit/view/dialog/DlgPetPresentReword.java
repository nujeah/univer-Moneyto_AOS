package com.univer.catchit.view.dialog;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import com.squareup.picasso.Picasso;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgPetPresentAlarmBinding;
import com.univer.catchit.databinding.DlgPetPresentRewordBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;

import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroViewAd;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;


public class DlgPetPresentReword extends BaseDlgFragment {


    private DlgPetPresentRewordBinding binding;
    public DialogListener dlgListener;
    private NetworkData rewordInfo;
    private NetworkData attendMissionInfo;



    public void setDialogSetting(DialogListener listener, NetworkData rewordInfo, NetworkData attendMissionInfo) {
        this.dlgListener    =   listener;
        this.rewordInfo = rewordInfo;
        this.attendMissionInfo = attendMissionInfo;
    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgPetPresentRewordBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if(daroBannerAdView!=null)daroBannerAdView.destroy();
    }

    private DaroBannerAdView daroBannerAdView;
    @Override
    public void init() {
//


        if(ProjectManager.isDaro()){
            daroBannerAdView = ProjectManager.setDaroBanner(baseActivity, binding.llAdView,
                    "0179cd24-38da-44c3-811c-a1793511a970",
                    "moneyto_aos_banner_popup",
                    DaroBannerSize.Banner,
                    new DaroAdViewListener() {
                        @Override
                        public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {

                        }

                        @Override
                        public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                        }

                        @Override
                        public void onAdLoadSuccess(@NonNull DaroViewAd ad, @NonNull DaroAdInfo daroAdInfo) {
                            Debug.showDebug("onAdLoadSuccess[llAdView1]");
                        }

                        @Override
                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                            Debug.showDebug("daroAdLoadError[llAdView1] ------->>"+daroAdLoadError.getMessage());
                        }
                    }
            );
        }else{
            ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView, 0);
        }



        binding.llContent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CANCEL;
                if(dlgListener!=null) dlgListener.onSendDlgData(dlgData);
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


        if(rewordInfo!=null && !TextUtil.isNull(rewordInfo.attend_day)){
            binding.txtPetPresentReword2.setText(rewordInfo.attend_day+"일 연속 방문 성공!");
            if(rewordInfo.attend_day.equals("10"))binding.imgAttend10Notification.setVisibility(View.VISIBLE);

            if(rewordInfo.attend_day.equals("20") && attendMissionInfo.mission_cycle.equals("1"))binding.imgAttend20Notification1Cycle.setVisibility(View.VISIBLE);
            if(rewordInfo.attend_day.equals("20") && !attendMissionInfo.mission_cycle.equals("1"))binding.imgAttend20Notification.setVisibility(View.VISIBLE);

            if(rewordInfo.attend_day.equals("30"))binding.imgAttend30Notification.setVisibility(View.VISIBLE);
        }
        else if(attendMissionInfo!=null && !TextUtil.isNull(attendMissionInfo.closeness_mission_id)){
            binding.txtPetPresentReword2.setText("펫 친밀도 미션 성공!");
            binding.imgCloseNessNotification.setVisibility(View.VISIBLE);
        }
        else{
            binding.imgPresentNotification.setVisibility(View.VISIBLE);
            if(attendMissionInfo!=null){
                binding.txtPetPresentReword2.setText("연속 "+attendMissionInfo.total_days+"일 달성!");
            }
        }


        binding.imgPetPresentReword.setVisibility(View.GONE);
        binding.imgPetPresentReword2.setVisibility(View.GONE);
        binding.llBonusPoint.setVisibility(View.GONE);
        if(rewordInfo!=null){
            if(rewordInfo.reword_type.equals("point")){
                binding.imgPetPresentReword.setVisibility(View.VISIBLE);
                binding.txtPetPresentReword.setText(TextUtil.makeStringWithComma(rewordInfo.point_val,false) +"포인트 받았어요");
                binding.txtCancel.setText("기본 보상만 받기");
            }else{
                NetworkData petInfo = rewordInfo.reword_info;
                binding.imgPetPresentReword2.setVisibility(View.VISIBLE);
                Picasso.get().load(petInfo.smile_image_path_no_bg).into(binding.imgPetPresentReword2);
                if(rewordInfo.reword_type.equals("pet")){
                    binding.txtPetPresentReword.setText("새로운 펫, "+petInfo.pet_image_name+"가 찾아왔어요!");
                    TextUtil.setTextViewColorPartial(binding.txtPetPresentReword, binding.txtPetPresentReword.getText().toString(),petInfo.pet_image_name,
                            petInfo.main_color, DefineUtil.lineseedsanskrboldFont, false);
                    binding.txtCancel.setText("펫만 받기");
                }else{
                    binding.txtPetPresentReword.setText(petInfo.pet_image_name+" 스킨을 받았어요!");
                    binding.txtCancel.setText("스킨만 받기");
                }
            }


            if(!TextUtil.isNull(rewordInfo.bonus_point)){
                binding.llBonusPoint.setVisibility(View.VISIBLE);
                binding.txtBonusPoint.setText(rewordInfo.bonus_point+"P도 함께 받았어요");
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
