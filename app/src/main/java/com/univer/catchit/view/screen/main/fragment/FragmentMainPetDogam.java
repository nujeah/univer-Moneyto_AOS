package com.univer.catchit.view.screen.main.fragment;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMainPetDogamBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.view.adapter.PetDogamAdapter;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.ArrayList;

import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroViewAd;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;


public class FragmentMainPetDogam extends BaseFragment {


    private FragmentMainPetDogamBinding binding;
    private BaseActivity baseActivity;
    private ArrayList<NetworkData> petDogamList;
    private PetDogamAdapter petDogamAdapter;



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMainPetDogamBinding.inflate(inflater, container, false);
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
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.txtTitle.setText("펫 도감");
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
        petDogamAdapter = new PetDogamAdapter(baseActivity);
        petDogamAdapter.setParentAct(baseActivity);
        petDogamAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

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
        binding.listPetDogam.setNestedScrollingEnabled(true);
        binding.listPetDogam.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.listPetDogam.setAdapter(petDogamAdapter);





        dataUpdate();

    }



    @Override
    public void dataUpdate() {
        NetworkData params = new NetworkData();
        params.func_type = "dogam";
        callRetrofit.pet(NetworkConstant.PET_DOGAM,params);
    }




    @Override
    public void uiRefresh() {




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
        if(networkCode == NetworkConstant.PET_DOGAM){
            petDogamList = resultData.list;
            petDogamAdapter.setArrayList(petDogamList);
            petDogamAdapter.notifyDataSetChanged();
        }


    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);


    }

    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.PAYMENT_COMPLETE){
            dataUpdate();
        }
    }



}



