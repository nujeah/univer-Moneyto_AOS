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
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SnapHelper;
import androidx.viewpager.widget.ViewPager;

import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMainPetBinding;
import com.univer.catchit.databinding.FragmentMainPetInfoBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.ViewUtil;
import com.univer.catchit.view.adapter.MainPetAdapter;
import com.univer.catchit.view.dialog.DlgPetMenuHelp;
import com.univer.catchit.view.screen.sub.fragment.FragmentGiftconList;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;

import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroViewAd;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;


public class FragmentMainPetInfo extends BaseFragment {


    private FragmentMainPetInfoBinding binding;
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
        binding = FragmentMainPetInfoBinding.inflate(inflater, container, false);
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
        binding.llPetMenuHelp.setOnClickListener(new View.OnClickListener() {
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

        binding.txtPetTitle.setText(null);
        binding.txtPetCurrentLevel.setText(null);
        if(petInfo !=null){
            binding.txtPetTitle.setText(petInfo.title);
            binding.txtPetPointTitle.setText(petInfo.name +"가 모은 포인트");
            binding.txtPetFootValueTItle.setText(petInfo.name +" 누적 걸음 수");


            NetworkData myPetInfo = petInfo.my_pet_info;
            if(myPetInfo!=null){
                binding.txtPetCurrentLevel.setText("현재 등급 Lv."+myPetInfo.level);
                NetworkData petStatInfo = myPetInfo.pet_stat_info;
                binding.txtPetPoint.setText(TextUtil.makeStringWithComma(petStatInfo.total_point,false)+"P");
                binding.txtPetFootValue.setText(TextUtil.makeStringWithComma(petStatInfo.total_pet_foot_value,false)+"걸음");
            }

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

            int level =1;
            if(myPetInfo!=null) level = TextUtil.getStringToInt(myPetInfo.level,1);
            binding.txtStrengthLevel.setText(ProjectManager.getPetSkillComment(strength, DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_STRENGTH,level));
            binding.txtSpeedLevel.setText(ProjectManager.getPetSkillComment(speed, DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_SPEED,level));
            binding.txtPowerLevel.setText(ProjectManager.getPetSkillComment(power, DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_POWER,level));

            ProjectManager.settingPetSkillComment(binding.txtStrengthLevel);
            ProjectManager.settingPetSkillComment(binding.txtSpeedLevel);
            ProjectManager.settingPetSkillComment(binding.txtPowerLevel);



//            binding.txtStrengthComment.setText(ProjectManager.getPetSkillComment(strength, DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_STRENGTH,1));
//            binding.txtSpeedComment.setText(ProjectManager.getPetSkillComment(speed, DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_SPEED,1));
//            binding.txtPowerComment.setText(ProjectManager.getPetSkillComment(power, DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_POWER,1));
//            binding.txtStrength.setText(strength+"Km");
//            binding.txtSpeed.setText(speed+"Km/h");
//            binding.txtPower.setText(power+"P");
//
//            FrameLayout.LayoutParams strengthParams = (FrameLayout.LayoutParams) binding.llStrength.getLayoutParams();
//            strengthParams.width = ((int) ((DefineUtil.PHONE_W - (105 * DefineUtil.DESTINY)) * strength) / DefineUtil.MAX_STREBHTH);
//            binding.llStrength.setLayoutParams(strengthParams);
//
//            FrameLayout.LayoutParams speedParams = (FrameLayout.LayoutParams) binding.llSpeed.getLayoutParams();
//            speedParams.width = ((int) ((DefineUtil.PHONE_W - (105 * DefineUtil.DESTINY)) * speed) / DefineUtil.MAX_SPEED);
//            binding.llSpeed.setLayoutParams(speedParams);
//
//            FrameLayout.LayoutParams powerParams = (FrameLayout.LayoutParams) binding.llPower.getLayoutParams();
//            powerParams.width = ((int) ((DefineUtil.PHONE_W - (105 * DefineUtil.DESTINY)) * power) / DefineUtil.MAX_POWER);
//            binding.llPower.setLayoutParams(powerParams);

            setPrgressBg(petInfo.main_color);
        }


    }
    private void setPrgressBg(String color){
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE); // 사각형 모양 설정
        drawable.setColor(Color.parseColor(color)); // 배경색 설정 (0xFF + 색상 코드)
        drawable.setCornerRadius(999f); // 모서리를 둥글게 설정 (반지름)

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


    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);



    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);


    }

    @Subscribe
    public void onEvent(final EventData event) {

    }



}



