package com.univer.catchit.view.screen.sub.fragment;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentGiftconBinding;
import com.univer.catchit.databinding.FragmentMyProductBinding;
import com.univer.catchit.utils.DefineUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class FragmentGiftcon extends BaseFragment {


    private FragmentGiftconBinding binding;
    private BaseActivity baseActivity;
    private MyPagerAdapter pagerAdapter;



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentGiftconBinding.inflate(inflater, container, false);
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
        타이틀 설정
         */
        binding.viewTitle.txtTitle.setText("기프트콘");
        binding.viewTitle.imgSearch.setVisibility(View.VISIBLE);
        binding.viewTitle.imgClose.setVisibility(View.VISIBLE);
        binding.viewTitle.imgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });
        binding.viewTitle.imgSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.GIFTCON_SEARCH, null,false);
            }
        });



        /*
        버튼 설정
         */
        binding.llTab1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.pager.setCurrentItem(0,true);
            }
        });
        binding.llTab2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.pager.setCurrentItem(1,true);
            }
        });


        /*
        페이지 설정
         */
        pagerAdapter = new MyPagerAdapter(getChildFragmentManager());
        binding.pager.setAdapter(pagerAdapter);
        binding.pager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                pagerSelect(position);
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
        pagerSelect(0);
    }


    public void pagerSelect(int position){

       binding.llTab1.setSelected(false);
       binding.llTab2.setSelected(false);
       binding.viewTab1.setVisibility(View.GONE);
       binding.viewTab2.setVisibility(View.GONE);
        binding.txtTab1.setTypeface(DefineUtil.regularFont);
        binding.txtTab2.setTypeface(DefineUtil.regularFont);
       if(position ==0){
           binding.llTab1.setSelected(true);
           binding.viewTab1.setVisibility(View.VISIBLE);
           binding.txtTab1.setTypeface(DefineUtil.boldFont);
       }else{
           binding.llTab2.setSelected(true);
           binding.viewTab2.setVisibility(View.VISIBLE);
           binding.txtTab2.setTypeface(DefineUtil.boldFont);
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
            if(event.getEvent() == EventData.EVENTBUS_TYPE.INQUIRY_REG_COMPLETE){
                binding.pager.setCurrentItem(1,true);
            }
    }
    public class MyPagerAdapter extends FragmentPagerAdapter {

        public MyPagerAdapter(FragmentManager fm) {
            super(fm);
        }


        @Override
        public int getCount() {
            int count = 2;
            return count;
        }

        @Override
        public Fragment getItem(int position) {
            if(position ==0){
                FragmentGiftconList fragmentGiftconList = new FragmentGiftconList();
                fragmentGiftconList.setPosition(position);
                return fragmentGiftconList;
            }
            if(position == 1){
                FragmentGiftconBrandList fragmentGiftconBrandList = new FragmentGiftconBrandList();
                return  fragmentGiftconBrandList;
            }

            return null;

        }


    }
}



