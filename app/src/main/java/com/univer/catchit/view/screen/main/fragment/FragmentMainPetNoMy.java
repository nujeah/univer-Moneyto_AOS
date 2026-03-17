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
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.LinearLayoutCompat;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMainPetNoMyBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.ViewUtil;
import com.univer.catchit.view.dialog.DlgPetMenuHelp;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class FragmentMainPetNoMy extends BaseFragment {


    private FragmentMainPetNoMyBinding binding;
    private BaseActivity baseActivity;
    private NetworkData petInfo;
    private LinearLayoutCompat[] recommandLayouts;
    private AppCompatTextView[] recommandTextViews;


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
        binding = FragmentMainPetNoMyBinding.inflate(inflater, container, false);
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
    }

    @Override
    public void init() {

         /*
        추천 UI구성
         */
        recommandLayouts = new LinearLayoutCompat[3];
        recommandTextViews = new AppCompatTextView[3];
        recommandLayouts[0] = binding.llRecommand1;
        recommandLayouts[1] = binding.llRecommand2;
        recommandLayouts[2] = binding.llRecommand3;
        recommandTextViews[0] = binding.txtRecommand1;
        recommandTextViews[1] = binding.txtRecommand2;
        recommandTextViews[2] = binding.txtRecommand3;


        /*
        클릭 설정
         */
        binding.llPaymentPet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(petInfo== null)return;
                if(petInfo.sales_yn.equals("y")){
                    baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.PRODUCT_DETAIL, petInfo,false);
                }else{
                    baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_FRIEND_INVITE,null,false);
                }
            }
        });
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
        if(petInfo == null)return;
        binding.txtPetTitle.setText(null);
        binding.imgPaymentPet.setVisibility(View.GONE);

        for (LinearLayoutCompat linearLayoutCompat: recommandLayouts)linearLayoutCompat.setVisibility(View.GONE);


        if(!TextUtil.isNull(petInfo.sales_yn) && petInfo.sales_yn.equals("y")){
            binding.imgPaymentPet.setVisibility(View.VISIBLE);
            binding.txtPaymentPet.setText(TextUtil.makeStringWithComma(petInfo.point,false) +"P로 구매하러 가기");
//            binding.llPaymentPet.setAlpha(1.0f);
            binding.llPaymentPet.setEnabled(true);
        }else{
            String title = ProjectManager.getPetButtonText(petInfo,"pet_menu");
            if(!TextUtil.isNull(title)){
                binding.txtPaymentPet.setText(title);
            }else{
                if(!TextUtil.isNull(petInfo.sales_not_title))binding.txtPaymentPet.setText(petInfo.name+"는 "+petInfo.sales_not_title);
                else binding.txtPaymentPet.setText("친구 초대하고 "+petInfo.name +"받기");
            }

//            binding.llPaymentPet.setAlpha(0.5f);
            binding.llPaymentPet.setEnabled(false);
        }


        binding.txtPetTitle.setText(petInfo.title);
        if(!TextUtil.isNull(petInfo.recommand_content)){
            String recommandArr[] = petInfo.recommand_content.split("\\|");
            if(recommandArr.length>0){
                for(int i=0; i< recommandArr.length; i++){
                    recommandLayouts[i].setVisibility(View.VISIBLE);
                    recommandTextViews[i].setText(recommandArr[i]);
                }
            }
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

        binding.txtStrengthLevel.setText(ProjectManager.getPetSkillComment(strength, DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_STRENGTH,1));
        binding.txtSpeedLevel.setText(ProjectManager.getPetSkillComment(speed, DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_SPEED,1));
        binding.txtPowerLevel.setText(ProjectManager.getPetSkillComment(power, DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_POWER,1));

        ProjectManager.settingPetSkillComment(binding.txtStrengthLevel);
        ProjectManager.settingPetSkillComment(binding.txtSpeedLevel);
        ProjectManager.settingPetSkillComment(binding.txtPowerLevel);

        /*
        binding.txtStrengthComment.setText(ProjectManager.getPetSkillComment(strength, DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_STRENGTH,1));
        binding.txtSpeedComment.setText(ProjectManager.getPetSkillComment(speed, DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_SPEED,1));
        binding.txtPowerComment.setText(ProjectManager.getPetSkillComment(power, DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_POWER,1));
        binding.txtStrength.setText(strength+"Km");
        binding.txtSpeed.setText(speed+"Km/h");
        binding.txtPower.setText(power+"P");

        FrameLayout.LayoutParams strengthParams = (FrameLayout.LayoutParams) binding.llStrength.getLayoutParams();
        strengthParams.width = ((int) ((DefineUtil.PHONE_W - (105 * DefineUtil.DESTINY)) * strength) / DefineUtil.MAX_STREBHTH);
        binding.llStrength.setLayoutParams(strengthParams);

        FrameLayout.LayoutParams speedParams = (FrameLayout.LayoutParams) binding.llSpeed.getLayoutParams();
        speedParams.width = ((int) ((DefineUtil.PHONE_W - (105 * DefineUtil.DESTINY)) * speed) / DefineUtil.MAX_SPEED);
        binding.llSpeed.setLayoutParams(speedParams);

        FrameLayout.LayoutParams powerParams = (FrameLayout.LayoutParams) binding.llPower.getLayoutParams();
        powerParams.width = ((int) ((DefineUtil.PHONE_W - (105 * DefineUtil.DESTINY)) * power) / DefineUtil.MAX_POWER);
        binding.llPower.setLayoutParams(powerParams);
        */
        setPrgressBg(petInfo.main_color);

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



