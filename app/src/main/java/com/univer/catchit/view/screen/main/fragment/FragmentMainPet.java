package com.univer.catchit.view.screen.main.fragment;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SnapHelper;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMainPetBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.MainPetAdapter;
import com.univer.catchit.view.custom.CustomSpeedLinearLayoutManager;
import com.univer.catchit.view.custom.FastPagerSnapHelper;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;


public class FragmentMainPet extends BaseFragment {


    private FragmentMainPetBinding binding;
    private BaseActivity baseActivity;
    private NetworkData userInfo;
    private int selectIndex = 0;
    private ArrayList<NetworkData> petList;
    private MainPetAdapter mainPetAdapter;
    private NetworkData receiveData;
    public static AppCompatTextView txtPayment;
    public static LinearLayoutCompat llPayment;

    public void setData(NetworkData receiveData){
        this.receiveData = receiveData;
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMainPetBinding.inflate(inflater, container, false);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);

        init();


        return binding.getRoot();
    }

    @Override
    public void onStart() {
        super.onStart();
        if(isRefresh){
            isRefresh = false;
            dataUpdate();
        }else{
            selectPos= -1;
        }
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
        txtPayment = binding.txtPaymentGo;
        llPayment = binding.llPayment;
        /*
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.txtTitle.setText("펫");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });
//        /*
//        백버튼 컨트롤
//         */
//        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
//            @Override
//            public void handleOnBackPressed() {
//                if(mainActivity.mainIdx !=0)EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.MAIN_HOME));
//                else baseActivity.finish();
//
//            }
//        };
//        // getOnBackPressedDispatcher()를 통해 콜백 추가
//        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);

        /*
        어답터 설정
         */
        mainPetAdapter = new MainPetAdapter(baseActivity);
        mainPetAdapter.setParentAct(baseActivity);
        mainPetAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                Debug.showDebug("------------------------>>"+position);
                binding.listPet.smoothScrollToPosition(position);
                onPageSnapped(position);
            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        binding.listPet.setNestedScrollingEnabled(true);
//        CustomSpeedLinearLayoutManager layoutManager = new CustomSpeedLinearLayoutManager(baseActivity, LinearLayoutManager.HORIZONTAL, false);
        LinearLayoutManager layoutManager = new LinearLayoutManager(baseActivity, LinearLayoutManager.HORIZONTAL, false);
        binding.listPet.setLayoutManager(layoutManager);
        binding.listPet.setAdapter(mainPetAdapter);


        // SnapHelper 사용
//        SnapHelper snapHelper = new LinearSnapHelper();
//        snapHelper.attachToRecyclerView(binding.listPet);

        FastPagerSnapHelper snapHelper = new FastPagerSnapHelper(10f);
        snapHelper.attachToRecyclerView(binding.listPet);


        // RecyclerView의 스크롤 리스너 추가
        binding.listPet.addOnScrollListener(new RecyclerView.OnScrollListener() {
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


        /*
        스와이프
         */
        binding.swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                selectPos = -1;
                dataUpdate();
            }
        });

        binding.llDogam.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });


        dataUpdate();

    }



    @Override
    public void dataUpdate() {
        NetworkData params = new NetworkData();
        params.func_type = "pet_menu_new";
        callRetrofit.pet(NetworkConstant.PET_MENU,params);
    }




    @Override
    public void uiRefresh() {

        if(petList==null || petList.size()==0){
            return;
        }

        mainPetAdapter.setArrayList(petList);
        mainPetAdapter.notifyDataSetChanged();
        // 초기 위치를 중간으로 설정하여 양쪽으로 스크롤 가능하게 함
        if(selectPos>0){
            binding.listPet.scrollToPosition(selectPos);
            onPageSnapped(selectPos);
        }
        else if(receiveData!=null){
            String petId = receiveData.pet_id;
            int selectPos = -1;
            for(int cnt=0; cnt< petList.size(); cnt++){
                if(petList.get(cnt).pet_id.equals(petId)){
                    selectPos = cnt;
                    break;
                }
            }
            int currentPosition =-1;
            int middlePosition = Integer.MAX_VALUE / 2;
            for(int i=0; i<petList.size(); i++){
                int position = middlePosition+i;
                if(position % petList.size() == selectPos){
                    currentPosition= position;
                    break;
                }
            }

            binding.listPet.scrollToPosition(currentPosition);
            onPageSnapped(currentPosition);
        }
        else{

            int currentPosition =-1;
            int middlePosition = Integer.MAX_VALUE / 2;
            for(int i=0; i<petList.size(); i++){
                int position = middlePosition+i;
                if(position % petList.size() == 0){
                    currentPosition= position;
                    break;
                }
            }

            binding.listPet.scrollToPosition(currentPosition);
            onPageSnapped(currentPosition);
        }


    }

    NetworkData petInfo = null;
    private void onPageSnapped(int pos){
        selectPos = pos;
        int realPos = pos % petList.size();
        if(realPos<0)return;
        petInfo = petList.get(realPos);
        Debug.showDebug("onPageSnapped-------------------->> "+realPos);
        binding.txtHavePetSkinName.setVisibility(View.GONE);
        binding.txtPetRemainFootValue.setVisibility(View.GONE);
        binding.txtPetName.setText(petInfo.name);
        if(!TextUtil.isNull(petInfo.have_skin_names)){
            binding.txtHavePetSkinName.setVisibility(View.VISIBLE);
            binding.txtHavePetSkinName.setText(petInfo.have_skin_names+" 스킨을 가지고 있어요.");
        }
        llPayment.setVisibility(View.GONE);

        NetworkData myPetInfo = petInfo.my_pet_info;
        if(myPetInfo == null){
            FragmentMainPetNoMy fragmentMainPetNoMy = new FragmentMainPetNoMy();
            fragmentMainPetNoMy.setPetInfo(petInfo);
            baseActivity.switchContent(fragmentMainPetNoMy, R.id.llBottomContent, false, false);
        }else{
            binding.txtPetName.setText("Lv."+myPetInfo.level+" "+petInfo.name);
            binding.txtPetRemainFootValue.setVisibility(View.VISIBLE);

            /*
            남은 걸음수 계산
             */
            int totalPetFootValue = Integer.parseInt(myPetInfo.strength_new);
            int todayPetFootValue = 0;
            if(myPetInfo.pet_today_stat_info!=null){
                todayPetFootValue = Integer.parseInt(myPetInfo.pet_today_stat_info.total_pet_foot_value);
            }
            int remainFootValue = totalPetFootValue - todayPetFootValue;
            binding.txtPetRemainFootValue.setText("오늘 "+TextUtil.makeStringWithComma(""+remainFootValue,false)+"걸음 더 갈 수 있어요");


            FragmentMainPetMy fragmentMainPetMy = new FragmentMainPetMy();
            if(receiveData!=null && !TextUtil.isNull(receiveData.upgrade_yn) && receiveData.upgrade_yn.equals("y")){
                receiveData = null;
                petInfo.selectPos = 2;
            }
            fragmentMainPetMy.setPetInfo(petInfo);
            baseActivity.switchContent(fragmentMainPetMy, R.id.llBottomContent, false, false);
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
        binding.swipeRefreshLayout.setRefreshing(false);
        if(networkCode == NetworkConstant.PROFILE_SELECT){
            ProjectManager.saveNetworkUserInfo(resultData);
        }else if(networkCode == NetworkConstant.PET_MENU){
            petList = null;
            petList = resultData.list;
            uiRefresh();
        }


    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);
        binding.swipeRefreshLayout.setRefreshing(false);

    }

    public boolean isRefresh = false;
    public int selectPos = -1;
    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.PAYMENT_COMPLETE){
            isRefresh = true;
        }else if(event.getEvent() == EventData.EVENTBUS_TYPE.PAYMENT_COMPLETE_GO_PET1){
            receiveData = (NetworkData) event.getData();
            dataUpdate();
        }
    }



}



