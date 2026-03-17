package com.univer.catchit.view.screen.sub.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;


import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAdView;
import com.buzzvil.buzzbenefit.buzznative.BuzzMediaView;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMapPointMissionBinding;
import com.univer.catchit.databinding.FragmentTodayRewordStateBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.MainSmallPetAdapter;
import com.univer.catchit.view.adapter.PointConditionAdapter;
import com.univer.catchit.view.adapter.RandomPointAdapter;
import com.univer.catchit.view.adapter.decoration.OverlapItemDecoration;

import org.checkerframework.checker.units.qual.A;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;

import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroViewAd;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;


public class FragmentMapPointMission extends BaseFragment {


    private FragmentMapPointMissionBinding binding;
    private BaseActivity baseActivity;
    private NetworkData mainTodayInfo;
    private ArrayList<NetworkData> conditionList;

    private ArrayList<NetworkData> basicPetList;
    private ArrayList<NetworkData> legendPetList;
    private ArrayList<NetworkData> level3PetList;
    private MainSmallPetAdapter mainSmallPetAdapter1;
    private MainSmallPetAdapter mainSmallPetAdapter2;
    private MainSmallPetAdapter mainSmallPetAdapter3;
    private PointConditionAdapter pointConditionAdapter;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMapPointMissionBinding.inflate(inflater, container, false);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);

        init();


        return binding.getRoot();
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
        /*
        광고설정
         */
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
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.txtTitle.setText("지도 포인트 미션");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        binding.txtPetObtainGoInvite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_FRIEND_INVITE, null,false);
            }
        });


        mainSmallPetAdapter1 = new MainSmallPetAdapter(getActivity());
        mainSmallPetAdapter1.setParentAct(baseActivity);
        mainSmallPetAdapter1.setBgColor("#F3F4F6");
        mainSmallPetAdapter1.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                NetworkData petInfo = basicPetList.get(position);
                if(petInfo.my_pet_info ==null && petInfo.sales_yn.equals("y")){
                    baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.PRODUCT_DETAIL,petInfo,false);
                }
            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        binding.listPetBasic.setNestedScrollingEnabled(true);
        binding.listPetBasic.setLayoutManager(new LinearLayoutManager(baseActivity, LinearLayoutManager.HORIZONTAL, false));
        binding.listPetBasic.setAdapter(mainSmallPetAdapter1);

        mainSmallPetAdapter2 = new MainSmallPetAdapter(getActivity());
        mainSmallPetAdapter2.setParentAct(baseActivity);
        mainSmallPetAdapter2.setBgColor("#FDFFD7");
        mainSmallPetAdapter2.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                NetworkData petInfo = legendPetList.get(position);
                if(petInfo.my_pet_info ==null && petInfo.sales_yn.equals("y")){
                    baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.PRODUCT_DETAIL,petInfo,false);
                }
            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        binding.listPetLegend.setNestedScrollingEnabled(true);
        binding.listPetLegend.setLayoutManager(new LinearLayoutManager(baseActivity, LinearLayoutManager.HORIZONTAL, false));
        binding.listPetLegend.setAdapter(mainSmallPetAdapter2);


        mainSmallPetAdapter3 = new MainSmallPetAdapter(getActivity());
        mainSmallPetAdapter3.setParentAct(baseActivity);
        mainSmallPetAdapter3.setBgColor("#EFFFFF");
        mainSmallPetAdapter3.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {

            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        binding.listPetBasicLevel3.setNestedScrollingEnabled(true);
        binding.listPetBasicLevel3.setLayoutManager(new LinearLayoutManager(baseActivity, LinearLayoutManager.HORIZONTAL, false));
        binding.listPetBasicLevel3.setAdapter(mainSmallPetAdapter3);


        pointConditionAdapter = new PointConditionAdapter(getActivity());
        pointConditionAdapter.setParentAct(baseActivity);
        pointConditionAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {

            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        binding.listPointCondition.setNestedScrollingEnabled(true);
        binding.listPointCondition.setLayoutManager(new LinearLayoutManager(baseActivity, LinearLayoutManager.VERTICAL, false));
        binding.listPointCondition.setAdapter(pointConditionAdapter);

    }

    @Override
    public void onResume() {
        super.onResume();

    }

    @Override
    public void onStart() {
        super.onStart();
        dataUpdate();
    }

    @Override
    public void dataUpdate() {

        NetworkData params = new NetworkData();
        params.func_type = "point_condition_info";
        callRetrofit.profile(NetworkConstant.PROFILE_CONDITION_INFO, params);

        NetworkData params1 = new NetworkData();
        params1.func_type = "pet_menu";
        callRetrofit.pet(NetworkConstant.PET_MENU,params1);

    }

    @Override
    public void uiRefresh() {
        if(mainTodayInfo == null){
            baseActivity.finish();
            return;
        }

        String todayMaxPoint = mainTodayInfo.today_max_point;
        String todayUpAbleMaxPoint = mainTodayInfo.today_up_able_max_point;

        binding.txtTodayMaxPoint.setText(TextUtil.makeStringWithComma(todayMaxPoint,false)+"P");


        int progressWidth = (int) (DefineUtil.PHONE_W - (DefineUtil.DESTINY * 16 * 2) - (DefineUtil.DESTINY * 53 * 2));

        int todayMaxPointInt =TextUtil.getStringToInt(todayMaxPoint,0);
        int todayUpAbleMaxPointInt = TextUtil.getStringToInt(todayUpAbleMaxPoint,0);
        int upAblePoint =todayUpAbleMaxPointInt - todayMaxPointInt;
        // progressWidth : todayMaxPointInt = currentWidth : obtainPoint
        // progressWidth * obtainPoint / todayMaxPointInt = currentWidth
        int currentWidth = (progressWidth * todayMaxPointInt) / todayUpAbleMaxPointInt;
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) binding.viewTodayMapObtainPoint.getLayoutParams();
        params.width = currentWidth;
        binding.viewTodayMapObtainPoint.setLayoutParams(params);

        int leftWidth = (int) ((DefineUtil.DESTINY * 53 ) + currentWidth);
        int leftMargin = (int) (leftWidth - (DefineUtil.DESTINY * (120/2)));

        if(leftMargin>0){
            LinearLayout.LayoutParams params1 = (LinearLayout.LayoutParams) binding.llTodayPointIndicator.getLayoutParams();
            params1.leftMargin = leftMargin;
            binding.llTodayPointIndicator.setLayoutParams(params1);
        }
        int checkWidth = (int) (DefineUtil.PHONE_W - (DefineUtil.DESTINY * 16 * 2));
        if((leftMargin +(DefineUtil.DESTINY * 120))>checkWidth){
            LinearLayout.LayoutParams params1 = (LinearLayout.LayoutParams) binding.llTodayPointIndicator.getLayoutParams();
            params1.leftMargin = (int) (checkWidth - (DefineUtil.DESTINY * 120));
            binding.llTodayPointIndicator.setLayoutParams(params1);
        }
        binding.txtUpAblePoint.setText(upAblePoint+"P 더 늘릴 수 있어요!");



        binding.txtLegendAddPoint.setText("현재까지 +"+mainTodayInfo.legend_add_point+"P");
        binding.txtLevel3AddPoint.setText("현재까지 +"+mainTodayInfo.level_add_point+"P");


        pointConditionAdapter.setArrayList(conditionList);
        pointConditionAdapter.notifyDataSetChanged();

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
        if(networkCode == NetworkConstant.PROFILE_CONDITION_INFO){
            conditionList = resultData.list;
            mainTodayInfo = resultData.data;

            int lastSuccessIndex = -1;
            if(conditionList!=null && conditionList.size()>0){
                for(int cnt=0; cnt< conditionList.size(); cnt++){
                    conditionList.get(cnt).ing_yn = "n";
                    if(conditionList.get(cnt).condition_type.equals("level")){
                        if(conditionList.get(cnt).success_yn.equals("y")){
                            lastSuccessIndex = cnt;
                        }
                    }
                }
            }

            int ingIndex = lastSuccessIndex+1;
            if(conditionList!=null && ingIndex< conditionList.size()-1){
                conditionList.get(ingIndex).ing_yn = "y";
            }


            uiRefresh();
        }else if(networkCode == NetworkConstant.PET_MENU){
            ArrayList<NetworkData> petList =resultData.list;
            if(petList!=null && petList.size()>0){
                basicPetList = new ArrayList<>();
                legendPetList = new ArrayList<>();
                level3PetList = new ArrayList<>();

                for(NetworkData item: petList){
                    if(item.legend_yn.equals("y")){
                        legendPetList.add(item);
                    }

                    if(item.my_pet_info!=null && item.my_pet_info.level.equals("3")){
                        level3PetList.add(item);
                    }else if(item.legend_yn.equals("n")){
                        basicPetList.add(item);
                    }
                }

                int basicPetHaveCnt = 0;
                int legendPetHaveCnt = 0;
                int level3PetHaveCnt = level3PetList.size();
                if(basicPetList!=null && basicPetList.size()>0){
                    for (NetworkData item: basicPetList){
                        if(item.my_pet_info!=null)basicPetHaveCnt++;
                    }
                }
                if(legendPetList!=null && legendPetList.size()>0){
                    for (NetworkData item: legendPetList){
                        if(item.my_pet_info!=null)legendPetHaveCnt++;
                    }
                }

                binding.txtBasicPetHaveCnt.setText("성장 중인 펫 보유 현황  "+basicPetHaveCnt+"종");
                binding.txtLevel3BasicPetHaveCnt.setText("Lv.3 펫 보유 현황 "+level3PetHaveCnt+"종");
                binding.txtLenendPetHaveCnt.setText("전설의 펫 보유 현황 "+legendPetHaveCnt+"종");
                TextUtil.setTextViewColorPartial(binding.txtLevel3BasicPetHaveCnt, binding.txtLevel3BasicPetHaveCnt.getText().toString(),
                        ""+level3PetHaveCnt,"#2CAFAC",DefineUtil.lineseedsanskrboldFont,false);
                TextUtil.setTextViewColorPartial(binding.txtLenendPetHaveCnt, binding.txtLenendPetHaveCnt.getText().toString(),
                        ""+legendPetHaveCnt,"#F0AF2A",DefineUtil.lineseedsanskrboldFont,false);


                mainSmallPetAdapter1.setArrayList(basicPetList);
                mainSmallPetAdapter1.notifyDataSetChanged();
                mainSmallPetAdapter2.setArrayList(legendPetList);
                mainSmallPetAdapter2.notifyDataSetChanged();
                mainSmallPetAdapter3.setArrayList(level3PetList);
                mainSmallPetAdapter3.notifyDataSetChanged();

            }
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);


    }

    @Subscribe
    public void onEvent(final EventData event) {

    }

}



