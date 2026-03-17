package com.univer.catchit.view.screen.image.activity;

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
import com.univer.catchit.databinding.ActivityImageBinding;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.view.screen.image.fragment.FragmentImage;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;


public class ImageActivity extends BaseActivity {

    private ActivityImageBinding binding;
    private MyPagerAdapter pagerAdapter;

    private ArrayList<NetworkData> imageList;
    private NetworkData imageData;
    private int selectPosition =-1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        binding = ActivityImageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        imageData = (NetworkData) getIntent().getSerializableExtra(DefineUtil.INTENT_KEY.DATA);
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

        binding.imgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        if(imageList==null)imageList = new ArrayList<>();


        if(imageData!=null && imageData.file_list!=null && imageData.file_list.size()>0){
            Debug.showDebug("이미지 선택된 POS : ------------------------------------>>"+ imageData.selectPos);
            selectPosition = imageData.selectPos;
            imageList = imageData.file_list;
        }
        else if(imageData!=null){
            imageList.add(imageData);
        }

        pagerAdapter = new MyPagerAdapter(getSupportFragmentManager());
        binding.listImage.setAdapter(pagerAdapter);
        binding.listImage.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }
            @Override
            public void onPageSelected(int position) {
                pageSelect();
            }
            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });

        if(selectPosition >0){
            binding.listImage.setCurrentItem(selectPosition,true);
        }

        pageSelect();

    }


    private void pageSelect(){
        binding.txtTitle.setVisibility(View.GONE);
        int totalCount = imageList.size();
        if(totalCount>1){
            binding.txtTitle.setVisibility(View.VISIBLE);
            binding.txtTitle.setText((binding.listImage.getCurrentItem()+1)+" / "+ totalCount);
        }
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
            int count = imageList.size();
            return count;
        }

        @Override
        public Fragment getItem(int position) {
            FragmentImage image = new FragmentImage();
            image.setImageData(imageList.get(position));
            return  image;
        }


    }

    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.NETWORK_CONNECT_FAIL){
            //showNetrworkErrorPopup();
        }
    }
}