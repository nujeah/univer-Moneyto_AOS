package com.univer.catchit.view.screen.main.fragment;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMainPetDecoratingBinding;
import com.univer.catchit.databinding.FragmentMainPetMyBinding;
import com.univer.catchit.utils.DefineUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class FragmentMainPetMy extends BaseFragment {


    private FragmentMainPetMyBinding binding;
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
        binding = FragmentMainPetMyBinding.inflate(inflater, container, false);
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
        버튼 설정
         */
        binding.llTab1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pagerSelect(0);
            }
        });
        binding.llTab2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pagerSelect(1);
            }
        });
        binding.llTab3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pagerSelect(2);
            }
        });

        if(petInfo!=null && petInfo.selectPos == 2) pagerSelect(2);
        else pagerSelect(0);


    }

    public void pagerSelect(int position){

        if(FragmentMainPet.llPayment!=null) FragmentMainPet.llPayment.setVisibility(View.GONE);
        binding.llTab1.setSelected(false);
        binding.llTab2.setSelected(false);
        binding.llTab3.setSelected(false);
        binding.viewTab1.setVisibility(View.GONE);
        binding.viewTab2.setVisibility(View.GONE);
        binding.viewTab3.setVisibility(View.GONE);
        binding.txtTab1.setTypeface(DefineUtil.lineseedsanskrregularFont);
        binding.txtTab2.setTypeface(DefineUtil.lineseedsanskrregularFont);
        binding.txtTab3.setTypeface(DefineUtil.lineseedsanskrregularFont);
        if(position ==0){
            binding.llTab1.setSelected(true);
            binding.viewTab1.setVisibility(View.VISIBLE);
            binding.txtTab1.setTypeface(DefineUtil.lineseedsanskrboldFont);
        }
        else if(position == 1){
            binding.llTab2.setSelected(true);
            binding.viewTab2.setVisibility(View.VISIBLE);
            binding.txtTab2.setTypeface(DefineUtil.lineseedsanskrboldFont);
        }
        else{
            binding.llTab3.setSelected(true);
            binding.viewTab3.setVisibility(View.VISIBLE);
            binding.txtTab3.setTypeface(DefineUtil.lineseedsanskrboldFont);
        }


        switch (position){
            case 0:
                FragmentMainPetInfo fragmentMainPetInfo = new FragmentMainPetInfo();
                fragmentMainPetInfo.setPetInfo(petInfo);
                baseActivity.switchContent(fragmentMainPetInfo, R.id.llBottomContent2, false, false);
                break;
            case 1:
                FragmentMainPetGrowing fragmentMainPetGrowing = new FragmentMainPetGrowing();
                fragmentMainPetGrowing.setPetInfo(petInfo);
                baseActivity.switchContent(fragmentMainPetGrowing, R.id.llBottomContent2, false, false);
                break;
            case 2:
                FragmentMainPetDecorating fragmentMainPetDecorating = new FragmentMainPetDecorating();
                fragmentMainPetDecorating.setPetInfo(petInfo);
                baseActivity.switchContent(fragmentMainPetDecorating, R.id.llBottomContent2, false, false);
                break;
        }

    }

    @Override
    public void dataUpdate() {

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



    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);


    }

    @Subscribe
    public void onEvent(final EventData event) {

    }



}



