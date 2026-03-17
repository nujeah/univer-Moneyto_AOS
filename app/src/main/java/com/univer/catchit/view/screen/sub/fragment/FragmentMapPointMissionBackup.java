package com.univer.catchit.view.screen.sub.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMapPointMissionBackupBinding;
import com.univer.catchit.databinding.FragmentMapPointMissionBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.MainSmallPetAdapter;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;


public class FragmentMapPointMissionBackup extends BaseFragment {


    private FragmentMapPointMissionBackupBinding binding;
    private BaseActivity baseActivity;
    private NetworkData mainTodayInfo;

    private ArrayList<NetworkData> basicPetList;
    private ArrayList<NetworkData> legendPetList;
    private MainSmallPetAdapter mainSmallPetAdapter1;
    private MainSmallPetAdapter mainSmallPetAdapter2;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMapPointMissionBackupBinding.inflate(inflater, container, false);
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
    }

    @Override
    public void init() {
        /*
        광고설정
         */
        ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView,0);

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
        mainSmallPetAdapter1.setAdapterItemClickListener(new AdapterItemClickListener() {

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
        binding.listPetBasic.setNestedScrollingEnabled(true);
        binding.listPetBasic.setLayoutManager(new LinearLayoutManager(baseActivity, LinearLayoutManager.HORIZONTAL, false));
        binding.listPetBasic.setAdapter(mainSmallPetAdapter1);

        mainSmallPetAdapter2 = new MainSmallPetAdapter(getActivity());
        mainSmallPetAdapter2.setParentAct(baseActivity);
        mainSmallPetAdapter2.setAdapterItemClickListener(new AdapterItemClickListener() {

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
        binding.listPetLegend.setNestedScrollingEnabled(true);
        binding.listPetLegend.setLayoutManager(new LinearLayoutManager(baseActivity, LinearLayoutManager.HORIZONTAL, false));
        binding.listPetLegend.setAdapter(mainSmallPetAdapter2);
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
        params.func_type = "today_check";
        callRetrofit.main(NetworkConstant.MAIN_TODAY_CHECK, params);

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

        String addAblePoint = ""+mainTodayInfo.add_able_point;
        String todayMaxPoint = mainTodayInfo.today_max_point;
        String todayMissionMaxPoint = mainTodayInfo.today_mission_max_point;
        String todayTotalPoint = mainTodayInfo.today_total_point;

        binding.txtTodayMaxPoint.setText(TextUtil.makeStringWithComma(todayMaxPoint,false)+"P");


        int progressWidth = (int) (DefineUtil.PHONE_W - (DefineUtil.DESTINY * 16 * 2) - (DefineUtil.DESTINY * 53 * 2));

        int addAblePointInt = mainTodayInfo.add_able_point;
        int todayMaxPointInt = TextUtil.getStringToInt(mainTodayInfo.today_max_point,0);
        int obtainPoint =todayMaxPointInt - addAblePointInt;
        // progressWidth : todayMaxPointInt = currentWidth : obtainPoint
        // progressWidth * obtainPoint / todayMaxPointInt = currentWidth
        int currentWidth = (progressWidth * obtainPoint) / todayMaxPointInt;
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) binding.viewTodayMapObtainPoint.getLayoutParams();
        params.width = currentWidth;
        binding.viewTodayMapObtainPoint.setLayoutParams(params);

        int leftWidth = (int) ((DefineUtil.DESTINY * 53 ) + currentWidth);
        int leftMargin = (int) (leftWidth - (DefineUtil.DESTINY * (96/2)));

        if(leftMargin>0){
            LinearLayout.LayoutParams params1 = (LinearLayout.LayoutParams) binding.llTodayPointIndicator.getLayoutParams();
            params1.leftMargin = leftMargin;
            binding.llTodayPointIndicator.setLayoutParams(params1);
        }
        int checkWidth = (int) (DefineUtil.PHONE_W - (DefineUtil.DESTINY * 16 * 2));
        if((leftMargin +(DefineUtil.DESTINY * 96))>checkWidth){
            LinearLayout.LayoutParams params1 = (LinearLayout.LayoutParams) binding.llTodayPointIndicator.getLayoutParams();
            params1.leftMargin = (int) (checkWidth - (DefineUtil.DESTINY * 96));
            binding.llTodayPointIndicator.setLayoutParams(params1);
        }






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
        if(networkCode == NetworkConstant.MAIN_TODAY_CHECK){
            mainTodayInfo = resultData.data;
            uiRefresh();
        }else if(networkCode == NetworkConstant.PET_MENU){
            ArrayList<NetworkData> petList =resultData.list;
            if(petList!=null && petList.size()>0){
                basicPetList = new ArrayList<>();
                legendPetList = new ArrayList<>();

                for(NetworkData item: petList){
                    if(item.legend_yn.equals("y")){
                        legendPetList.add(item);
                    }else{
                        basicPetList.add(item);
                    }
                }

                int basicPetHaveCnt = 0;
                int legendPetHaveCnt = 0;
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

                binding.txtBasicPetHaveCnt.setText("펫 보유 현황 "+basicPetHaveCnt+"종");
                binding.txtLenendPetHaveCnt.setText("전설의 펫 보유 현황 "+legendPetHaveCnt+"종");
                TextUtil.setTextViewColorPartial(binding.txtBasicPetHaveCnt, binding.txtBasicPetHaveCnt.getText().toString(),
                        ""+basicPetHaveCnt+"종","#2CAFAC",DefineUtil.lineseedsanskrboldFont,false);
                TextUtil.setTextViewColorPartial(binding.txtLenendPetHaveCnt, binding.txtLenendPetHaveCnt.getText().toString(),
                        ""+legendPetHaveCnt+"종","#F0AF2A",DefineUtil.lineseedsanskrboldFont,false);


                mainSmallPetAdapter1.setArrayList(basicPetList);
                mainSmallPetAdapter1.notifyDataSetChanged();
                mainSmallPetAdapter2.setArrayList(legendPetList);
                mainSmallPetAdapter2.notifyDataSetChanged();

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



