package com.univer.catchit.view.screen.main.fragment;


import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMainPetGrowingBinding;
import com.univer.catchit.databinding.FragmentMainPetInfoBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.ViewUtil;
import com.univer.catchit.view.dialog.DlgAlertPetLevelUp;
import com.univer.catchit.view.dialog.DlgPetMenuHelp;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroViewAd;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;


public class FragmentMainPetGrowing extends BaseFragment {


    private FragmentMainPetGrowingBinding binding;
    private BaseActivity baseActivity;
    private NetworkData petInfo;


    public void setPetInfo(NetworkData petInfo){
        this.petInfo = petInfo;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMainPetGrowingBinding.inflate(inflater, container, false);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);

        init();


        return binding.getRoot();
    }

    @Override
    public void onStart() {
        super.onStart();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this);

        if(daroBannerAdView!=null)daroBannerAdView.destroy();
    }

    private DaroBannerAdView daroBannerAdView;

    @Override
    public void init() {
        if(ProjectManager.isDaro()){
            daroBannerAdView = ProjectManager.setDaroBanner(baseActivity, binding.llAdView,
                    "28cd133f-ea2c-4d81-bad3-2a3d6b7b5797",
                    "moneyto_aos_banner_page",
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
                            Debug.showDebug("onAdLoadSuccess");
                        }

                        @Override
                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                            Debug.showDebug("daroAdLoadError ------->>"+daroAdLoadError.getMessage());
                        }
                    }
            );
        }else{
            ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView,0);
        }


        /*
        클릭 설정
         */
        binding.txtPetLevelUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(petInfo == null)return;
                NetworkData myPetInfo = petInfo.my_pet_info;
                if(myPetInfo == null)return;

                NetworkData params = new NetworkData();
                params.func_type = "pet_level_up";
                params.user_pet_id = myPetInfo.user_pet_id;
                callRetrofit.pet(NetworkConstant.PET_LEVEL_UP, params);

            }
        });
        binding.llMenuHelp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DlgPetMenuHelp dlgPetMenuHelp = new DlgPetMenuHelp();
                dlgPetMenuHelp.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {

                    }
                });
                baseActivity.dialogShow(dlgPetMenuHelp,"DLG_PET_MENU_HELP");
            }
        });

        uiRefresh();
    }



    @Override
    public void dataUpdate() {

    }




    @Override
    public void uiRefresh() {
        binding.txtNextLevelStrength.setText(null);
        binding.txtNextLevelSpeed.setText(null);
        binding.txtNextLevelPower.setText(null);
        binding.txtPetCurrentLevel.setText(null);
        binding.txtPetSendCount.setText(null);
        binding.txtPetFootValue.setText(null);
        binding.txtPetPoint.setText(null);
        binding.txtPetLevelUp.setText(null);
        binding.txtPetLevelUp.setEnabled(false);
        binding.llLevelupBenefit.setVisibility(View.GONE);
        binding.llLevelupBenefitNo.setVisibility(View.GONE);

        if(petInfo!=null){
            /*
            다음 레벨 설정
             */
            NetworkData myPetInfo = petInfo.my_pet_info;
            if(myPetInfo!=null){

                String level = "Lv."+myPetInfo.level;

                binding.txtPetCurrentLevel.setText("현재 레벨 "+level);
                TextUtil.setTextViewColorPartial(binding.txtPetCurrentLevel,
                        binding.txtPetCurrentLevel.getText().toString(),
                        level,
                        petInfo.main_color, null,false);


                NetworkData nextLevelInfo = myPetInfo.next_level_info;
                if(nextLevelInfo!=null){
                    //다음 레벨이 있을 경우
                    binding.llLevelupBenefit.setVisibility(View.VISIBLE);
                    String level2 = "Lv."+nextLevelInfo.level;
                    binding.txtNextLevelTitle.setText(level2+"가 되면 이렇게 좋아져요");

                    binding.txtNextLevelTitle1.setText(level2);
                    binding.txtNextLevelTitle2.setText(level2);
                    binding.txtNextLevelTitle3.setText(level2);


                    binding.txtCurrentLevelStrength.setText(TextUtil.makeStringWithComma(petInfo.strength_new,false)+"걸음");
                    binding.txtCurrentLevelSpeed.setText("분당 "+TextUtil.makeStringWithComma(petInfo.speed_new,false)+"걸음");
                    binding.txtCurrentLevelPower.setText("최대 "+TextUtil.makeStringWithComma(petInfo.power,false)+"P");

                    binding.txtNextLevelStrength.setText(TextUtil.makeStringWithComma(nextLevelInfo.strength_new,false)+"걸음");
                    binding.txtNextLevelSpeed.setText("분당 "+TextUtil.makeStringWithComma(nextLevelInfo.speed_new,false)+"걸음");
                    binding.txtNextLevelPower.setText("최대 "+TextUtil.makeStringWithComma(nextLevelInfo.power,false)+"P");


                    binding.txtNextLevelStrength.setTextColor(Color.parseColor(petInfo.main_color));
                    binding.txtNextLevelSpeed.setTextColor(Color.parseColor(petInfo.main_color));
                    binding.txtNextLevelPower.setTextColor(Color.parseColor(petInfo.main_color));


                    binding.txtPetLevelUp.setText(level2+"로 레벨업하기");

                }
                else{
                    //다음 레벨이 없을 경우
                    binding.llLevelupBenefitNo.setVisibility(View.VISIBLE);


                    //binding.txtPetCurrentLevel2.setText("현재 등급 Lv."+myPetInfo.level);
                    /*
                    펫 능력 표시
                    */
                    int strength = TextUtil.getStringToInt(petInfo.strength_new,-1);
                    int speed = TextUtil.getStringToInt(petInfo.speed_new,-1);
                    int power = TextUtil.getStringToInt(petInfo.power,-1);

                    binding.txtStrengthValue.setText(TextUtil.makeStringWithComma(petInfo.strength_new,false)+"걸음");
                    binding.txtSpeedValue.setText("분당 "+TextUtil.makeStringWithComma(petInfo.speed_new,false)+"걸음");
                    binding.txtPowerValue.setText("최대 "+TextUtil.makeStringWithComma(petInfo.power,false)+"P");

                    ViewUtil.setRadiusBg(binding.txtStrengthValue, petInfo.main_color, 10);
                    ViewUtil.setRadiusBg(binding.txtSpeedValue, petInfo.main_color, 10);
                    ViewUtil.setRadiusBg(binding.txtPowerValue, petInfo.main_color, 10);


                    int levelInt = TextUtil.getStringToInt(myPetInfo.level,1);
                    binding.txtStrengthLevel.setText(ProjectManager.getPetSkillComment(strength, DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_STRENGTH,levelInt));
                    binding.txtSpeedLevel.setText(ProjectManager.getPetSkillComment(speed, DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_SPEED,levelInt));
                    binding.txtPowerLevel.setText(ProjectManager.getPetSkillComment(power, DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_POWER,levelInt));

                    ProjectManager.settingPetSkillComment(binding.txtStrengthLevel);
                    ProjectManager.settingPetSkillComment(binding.txtSpeedLevel);
                    ProjectManager.settingPetSkillComment(binding.txtPowerLevel);

//                    binding.txtStrengthComment.setText(ProjectManager.getPetSkillComment(strength, DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_STRENGTH,1));
//                    binding.txtSpeedComment.setText(ProjectManager.getPetSkillComment(speed, DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_SPEED,1));
//                    binding.txtPowerComment.setText(ProjectManager.getPetSkillComment(power, DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_POWER,1));
//                    binding.txtStrength.setText(strength+"Km");
//                    binding.txtSpeed.setText(speed+"Km/h");
//                    binding.txtPower.setText(power+"P");
//
//                    FrameLayout.LayoutParams strengthParams = (FrameLayout.LayoutParams) binding.llStrength.getLayoutParams();
//                    strengthParams.width = ((int) ((DefineUtil.PHONE_W - (97 * DefineUtil.DESTINY)) * strength) / DefineUtil.MAX_STREBHTH);
//                    binding.llStrength.setLayoutParams(strengthParams);
//
//                    FrameLayout.LayoutParams speedParams = (FrameLayout.LayoutParams) binding.llSpeed.getLayoutParams();
//                    speedParams.width = ((int) ((DefineUtil.PHONE_W - (97 * DefineUtil.DESTINY)) * speed) / DefineUtil.MAX_SPEED);
//                    binding.llSpeed.setLayoutParams(speedParams);
//
//                    FrameLayout.LayoutParams powerParams = (FrameLayout.LayoutParams) binding.llPower.getLayoutParams();
//                    powerParams.width = ((int) ((DefineUtil.PHONE_W - (97 * DefineUtil.DESTINY)) * power) / DefineUtil.MAX_POWER);
//                    binding.llPower.setLayoutParams(powerParams);

                    setPrgressBg(petInfo.main_color);


                }

                NetworkData nextLevelConditionInfo = myPetInfo.next_level_condition_info;
                if(nextLevelConditionInfo!=null && nextLevelInfo!=null){

                    int sendCondition = TextUtil.getStringToInt(nextLevelConditionInfo.pet_send_condition,0);
                    int footValueCondition = TextUtil.getStringToInt(nextLevelConditionInfo.pet_foot_value_condition,0);
                    int pointCondition = TextUtil.getStringToInt(nextLevelConditionInfo.point,0) ;

                    NetworkData petStatInfo = myPetInfo.pet_stat_info;
                    if(petStatInfo!=null){
                        int currentSendValue = TextUtil.getStringToInt(petStatInfo.total_pet_send_count,0);
                        int currentFootValue = TextUtil.getStringToInt(petStatInfo.total_pet_foot_value,0);
                        int currentPoint = TextUtil.getStringToInt(petStatInfo.total_point,0);


                        if(currentSendValue>=sendCondition && currentFootValue>=footValueCondition && currentPoint>=pointCondition){
                            binding.txtPetLevelUp.setEnabled(true);
                        }

                        binding.txtPetSendCount.setText(TextUtil.makeStringWithComma(petStatInfo.total_pet_send_count,false)+" / "+TextUtil.makeStringWithComma(nextLevelConditionInfo.pet_send_condition,false)+"회");
                        binding.txtPetFootValue.setText(TextUtil.makeStringWithComma(petStatInfo.total_pet_foot_value,false)+" / "+TextUtil.makeStringWithComma(nextLevelConditionInfo.pet_foot_value_condition,false)+"보");
                        binding.txtPetPoint.setText(TextUtil.makeStringWithComma(petStatInfo.total_point,false)+" / "+TextUtil.makeStringWithComma(nextLevelConditionInfo.point,false)+"포인트");

                        /*
                         펫 경험치
                        */

                        boolean isMax = false;
                        FrameLayout.LayoutParams sendParams = (FrameLayout.LayoutParams) binding.llPetSendCount.getLayoutParams();
                        sendParams.width = ((int) ((DefineUtil.PHONE_W - (32 * DefineUtil.DESTINY)) * currentSendValue) / sendCondition);
                        if(sendParams.width>=(int)(DefineUtil.PHONE_W - (32 * DefineUtil.DESTINY))){
                            isMax = true;
                            sendParams.width = (int) (DefineUtil.PHONE_W - (32 * DefineUtil.DESTINY));
                        }
                        binding.llPetSendCount.setLayoutParams(sendParams);


                        FrameLayout.LayoutParams sendBallParams = (FrameLayout.LayoutParams) binding.viewPetSendCountBall.getLayoutParams();
                        int margin = (int) (sendParams.width - (DefineUtil.DESTINY * 12));
                        if(margin<0)margin = 0;
                        else if(isMax) margin = (int) (sendParams.width - (DefineUtil.DESTINY * 24));
                        sendBallParams.leftMargin = margin;
                        binding.viewPetSendCountBall.setLayoutParams(sendBallParams);


                        isMax = false;
                        FrameLayout.LayoutParams footParams = (FrameLayout.LayoutParams) binding.llPetFootCount.getLayoutParams();
                        footParams.width = ((int) ((DefineUtil.PHONE_W - (32 * DefineUtil.DESTINY)) * currentFootValue) / footValueCondition);
                        if(footParams.width>=(int)(DefineUtil.PHONE_W - (32 * DefineUtil.DESTINY))){
                            isMax = true;
                            footParams.width = (int) (DefineUtil.PHONE_W - (32 * DefineUtil.DESTINY));
                        }
                        binding.llPetFootCount.setLayoutParams(footParams);


                        FrameLayout.LayoutParams footBallParams = (FrameLayout.LayoutParams) binding.viewPetFootCountBall.getLayoutParams();
                        margin = (int) (footParams.width - (DefineUtil.DESTINY * 12));
                        if(margin<0)margin = 0;
                        else if(isMax) margin = (int) (footParams.width - (DefineUtil.DESTINY * 24));
                        footBallParams.leftMargin = margin;
                        binding.viewPetFootCountBall.setLayoutParams(footBallParams);

                        isMax = false;
                        FrameLayout.LayoutParams pointParams = (FrameLayout.LayoutParams) binding.llPetPoint.getLayoutParams();
                        pointParams.width = ((int) ((DefineUtil.PHONE_W - (32 * DefineUtil.DESTINY)) * currentPoint) / pointCondition);
                        if(pointParams.width>=(int)(DefineUtil.PHONE_W - (32 * DefineUtil.DESTINY))){
                            isMax = true;
                            pointParams.width = (int) (DefineUtil.PHONE_W - (32 * DefineUtil.DESTINY));
                        }

                        binding.llPetPoint.setLayoutParams(pointParams);

                        FrameLayout.LayoutParams pointBallParams = (FrameLayout.LayoutParams) binding.viewPetPointBall.getLayoutParams();
                        margin = (int) (pointParams.width - (DefineUtil.DESTINY * 12));
                        if(margin<0)margin = 0;
                        else if(isMax) margin = (int) (pointParams.width - (DefineUtil.DESTINY * 24));
                        pointBallParams.leftMargin = margin;
                        binding.viewPetPointBall.setLayoutParams(pointBallParams);


                        setPrgressBg(petInfo.main_color);
                    }
                }
            }

        }

    }

    private void setPrgressBg(String color){
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE); // 사각형 모양 설정
        drawable.setColor(Color.parseColor(color)); // 배경색 설정 (0xFF + 색상 코드)
        drawable.setCornerRadius(999f); // 모서리를 둥글게 설정 (반지름)

        binding.llPetSendCount.setBackground(drawable);
        binding.llPetFootCount.setBackground(drawable);
        binding.llPetPoint.setBackground(drawable);
        binding.llStrength.setBackground(drawable);
        binding.llSpeed.setBackground(drawable);
        binding.llPower.setBackground(drawable);

        GradientDrawable drawable1 = new GradientDrawable();
        drawable1.setShape(GradientDrawable.RECTANGLE); // 사각형 모양 설정
        drawable1.setColor(Color.parseColor(color)); // 배경색 설정 (0xFF + 색상 코드)
//        drawable1.setCornerRadius(DefineUtil.DESTINY * 6); // 모서리를 둥글게 설정 (반지름)

    }
    @Override
    public void onBack() {

    }

    @Override
    public void onNetworkStart(int networkCode) {
        super.onNetworkStart(networkCode);

    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);
        if(networkCode == NetworkConstant.PET_LEVEL_UP){
            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PAYMENT_COMPLETE_GO_PET,resultData.data));
            DlgAlertPetLevelUp dlgAlertPetLevelUp = new DlgAlertPetLevelUp();
            dlgAlertPetLevelUp.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            },resultData.data);
            baseActivity.dialogShow(dlgAlertPetLevelUp,"DLG_ALERT_PET_LEVEL_UP");
        }


    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);
        if(networkCode == NetworkConstant.PET_LEVEL_UP){
            baseActivity.showAlert2(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                }
            },"닫기",resultData.error_message,true);
        }

    }

    @Subscribe
    public void onEvent(final EventData event) {

    }



}



