package com.univer.catchit.view.screen.onboarding.activity;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SnapHelper;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.ActivityOnboardingBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.ViewUtil;
import com.univer.catchit.view.adapter.OnBoardingPetAdapter;
import com.univer.catchit.view.custom.CustomSpeedLinearLayoutManager;
import com.univer.catchit.view.custom.FastPagerSnapHelper;
import com.univer.catchit.view.dialog.DlgAlertIconSelect2;
import com.univer.catchit.view.dialog.DlgOnboardingHelp;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.ArrayList;


public class OnBoardingActivity extends BaseActivity {

    private ActivityOnboardingBinding binding;
    private OnBoardingPetAdapter onBoardingPetAdapter;
    private ArrayList<NetworkData> petList;
    private LinearLayoutCompat[] recommandLayouts;
    private AppCompatTextView[] recommandTextViews;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        init();


    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this);
    }


    @Override
    public void init() {

        /*
        클릭 설정
         */
        binding.llOnboardingHelp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DlgOnboardingHelp dlgOnboardingHelp = new DlgOnboardingHelp();
                dlgOnboardingHelp.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {

                    }
                });
                dialogShow(dlgOnboardingHelp,"DLG_ON_BOARDING_HELP");
            }
        });

        binding.txtPetSelect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(petInfo==null)return;
                DlgAlertIconSelect2 dlgAlertIconSelect = new DlgAlertIconSelect2();
                dlgAlertIconSelect.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                            NetworkData params = new NetworkData();
                            params.func_type = "basic_select";
                            params.pet_id = petInfo.pet_id;
                            callRetrofit.pet(NetworkConstant.PET_BASIC_SELECT, params);
                        }
                    }
                },"다시 고르기","선택하기",
                        petInfo.name+"를 선택할까요?",petInfo.basic_image_path_no_bg, true, true,false);
                dialogShow(dlgAlertIconSelect,"DLG_ALERT_ICON_SELECT");
            }
        });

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

        dataUpdate();

    }

    NetworkData petInfo = null;
    private void onPageSnapped(int pos){
        int realPos = pos % petList.size();
        petInfo = petList.get(realPos);
        Debug.showDebug("onPageSnapped-------------------->> "+realPos);

        binding.txtPetName.setText(null);
        binding.txtPetTitle.setText(null);
        binding.txtPetSelect.setText(null);

        for (LinearLayoutCompat linearLayoutCompat: recommandLayouts)linearLayoutCompat.setVisibility(View.GONE);


        binding.txtPetName.setText(petInfo.name);
        binding.txtPetTitle.setText(petInfo.title);


        if(petInfo.onboarding_select_yn.equals("y")){
            binding.txtPetSelect.setTextColor(Color.parseColor("#FFFFFF"));
            binding.txtPetSelect.setText(petInfo.name +" 선택하기");
//            binding.txtPetSelect.setAlpha(1);
            binding.txtPetSelect.setEnabled(true);
        }
        else{
            binding.txtPetSelect.setTextColor(Color.parseColor("#919191"));
            String title = ProjectManager.getPetButtonText(petInfo,"onboarding");
            if(TextUtil.isNull(title)){
                if (!TextUtil.isNull(petInfo.onboarding_not_title)) {
                    binding.txtPetSelect.setText(petInfo.name + "는 " + petInfo.onboarding_not_title);
                } else {
                    binding.txtPetSelect.setText(petInfo.name + "는 친구 초대를 통해서만 획득할 수 있어요");
                }
            }else{
                binding.txtPetSelect.setText(title);
            }


//            binding.txtPetSelect.setAlpha(0.5f);
            binding.txtPetSelect.setEnabled(false);
        }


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
        Animation animation1 = AnimationUtils.loadAnimation(this, R.anim.left);

        FrameLayout.LayoutParams speedParams = (FrameLayout.LayoutParams) binding.llSpeed.getLayoutParams();
        speedParams.width = ((int) ((DefineUtil.PHONE_W - (105 * DefineUtil.DESTINY)) * speed) / DefineUtil.MAX_SPEED);
        binding.llSpeed.setLayoutParams(speedParams);

        FrameLayout.LayoutParams powerParams = (FrameLayout.LayoutParams) binding.llPower.getLayoutParams();
        powerParams.width = ((int) ((DefineUtil.PHONE_W - (105 * DefineUtil.DESTINY)) * power) / DefineUtil.MAX_POWER);
        binding.llPower.setLayoutParams(powerParams);
         */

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


        setPrgressBg(petInfo.main_color);
    }


    @Override
    public void dataUpdate() {
        NetworkData params = new NetworkData();
        params.func_type = "onboarding";
        //params.exclude_yn = "y";
        callRetrofit.pet(NetworkConstant.PET_ONBOARDING,params);
    }

    @Override
    public void uiRefresh() {
        if(petList==null || petList.size()==0){
            finish();
            return;
        }
        /*
        어답터 설정
         */
        onBoardingPetAdapter = new OnBoardingPetAdapter(this);
        onBoardingPetAdapter.setParentAct(this);
        onBoardingPetAdapter.setArrayList(petList);
        onBoardingPetAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                Debug.showDebug("------------------------>>"+position);
                binding.listOnBoardingPet.smoothScrollToPosition(position);
                onPageSnapped(position);
            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        binding.listOnBoardingPet.setPadding((int)(DefineUtil.PHONE_W*0.17),0,(int)(DefineUtil.PHONE_W*0.17),0);
        binding.listOnBoardingPet.setNestedScrollingEnabled(true);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
//        CustomSpeedLinearLayoutManager layoutManager = new CustomSpeedLinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        binding.listOnBoardingPet.setLayoutManager(layoutManager);
        binding.listOnBoardingPet.setAdapter(onBoardingPetAdapter);


        // SnapHelper 사용
//        SnapHelper snapHelper = new LinearSnapHelper();
//        snapHelper.attachToRecyclerView(binding.listOnBoardingPet);


        FastPagerSnapHelper snapHelper = new FastPagerSnapHelper(10f);
        snapHelper.attachToRecyclerView(binding.listOnBoardingPet);

        // RecyclerView의 스크롤 리스너 추가
        binding.listOnBoardingPet.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                // 스크롤이 멈췄을 때 (SCROLL_STATE_IDLE)
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    View snappedView = snapHelper.findSnapView(layoutManager);
                    if (snappedView != null) {
                        // 스냅된 뷰의 위치를 얻음
                        int position = layoutManager.getPosition(snappedView);
                        // 콜백 처리: 페이지가 멈췄을 때 호출
                        onPageSnapped(position);
                    }
                }
            }
        });


        // 초기 위치를 중간으로 설정하여 양쪽으로 스크롤 가능하게 함

        int currentPosition =-1;
        int middlePosition = Integer.MAX_VALUE / 2;
        for(int i=0; i<petList.size(); i++){
            int position = middlePosition+i;
            if(position % petList.size() == 0){
                currentPosition= position;
                break;
            }
        }


        binding.listOnBoardingPet.scrollToPosition(currentPosition);
        onPageSnapped(currentPosition);
    }


    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode,resultData);
        if(networkCode == NetworkConstant.PET_ONBOARDING){
            petList = null;
            petList = resultData.list;
            uiRefresh();
        }else if(networkCode == NetworkConstant.PET_BASIC_SELECT){
            goSubTypeAct(DefineUtil.SUB_TYPE.BASIC_SELECT_COMPLETE, null,true);
        }
    }

    @Override
    public void onNetworkStart(int networkCode) {
        super.onNetworkStart(networkCode);
    }


    @Override
    public void onNetworkFail(int networkCode, NetworkJson data) {
        super.onNetworkFail(networkCode,data);

    }


    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.NETWORK_CONNECT_FAIL){
            //showNetrworkErrorPopup();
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

        drawable1.setCornerRadius(DefineUtil.DESTINY * 15); // 모서리를 둥글게 설정 (반지름)

        if(petInfo.onboarding_select_yn.equals("y")){
            drawable1.setColor(Color.parseColor(color)); // 배경색 설정 (0xFF + 색상 코드)
        }else{
            drawable1.setColor(Color.parseColor("#EEEEEE")); // 배경색 설정 (0xFF + 색상 코드)
        }
        binding.txtPetSelect.setBackground(drawable1);
    }


}