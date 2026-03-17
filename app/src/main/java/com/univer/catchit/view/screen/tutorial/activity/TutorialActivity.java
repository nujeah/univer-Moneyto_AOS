package com.univer.catchit.view.screen.tutorial.activity;

import android.os.Build;
import android.os.Bundle;
import android.view.View;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.ActivityTutorialBinding;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.screen.tutorial.fragment.FragmentTutorialPage;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class TutorialActivity extends BaseActivity {

    private ActivityTutorialBinding binding;
    private MyPagerAdapter pagerAdapter;
    private View[] viewIndicatorArr;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        binding = ActivityTutorialBinding.inflate(getLayoutInflater());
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

        pagerAdapter = new MyPagerAdapter(getSupportFragmentManager());
        binding.pager.setAdapter(pagerAdapter);
        binding.pager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                if(position==0) {
                    updateStatusBarColor("#ffffff");
                }
                else {
                    updateStatusBarColor("#f8f8f8");
                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });


        binding.txtTutorialSkip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.pager.setCurrentItem(5,true);
            }
        });

    }




    @Override
    public void dataUpdate() {

    }

    @Override
    public void uiRefresh() {

    }


    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {

    }

    @Override
    public void onNetworkStart(int networkCode) {

    }


    @Override
    public void onNetworkFail(int networkCode, NetworkJson data) {


    }

    // 뷰 페이저 어답터
    public class MyPagerAdapter extends FragmentPagerAdapter {

        public MyPagerAdapter(FragmentManager fm) {
            super(fm);
        }


        @Override
        public int getCount() {
            int count = 6;
            return count;
        }

        @Override
        public Fragment getItem(int position) {
            FragmentTutorialPage fragment = new FragmentTutorialPage();
            fragment.setPosition(position);
            return fragment;
        }


    }
    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.PAGE_CLICK_NEXT || event.getEvent() == EventData.EVENTBUS_TYPE.PAGE_CLICK_PREV){
            int page = (int) event.getData();
            binding.pager.setCurrentItem(page,true);
        }else if(event.getEvent() == EventData.EVENTBUS_TYPE.PAGE_CLICK_LAST){
            tutorialFinish();
        }else if(event.getEvent() == EventData.EVENTBUS_TYPE.NETWORK_CONNECT_FAIL){
            //showNetrworkErrorPopup();
        }
    }


    private void tutorialFinish(){
        NetworkData userInfo = ProjectManager.getUserInfo();
        if(userInfo!=null &&
                !TextUtil.isNull(userInfo.my_basic_pet_receive_yn) &&
                userInfo.my_basic_pet_receive_yn.equals("n")){
            goOnBoardingAct();
        }else{
            goMain();
        }
    }
}