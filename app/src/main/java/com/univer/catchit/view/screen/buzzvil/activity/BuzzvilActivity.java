package com.univer.catchit.view.screen.buzzvil.activity;

import android.os.Bundle;
import android.view.View;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

//import com.buzzvil.buzzad.benefit.presentation.feed.BuzzAdFeed;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.ActivityBuzzvilBinding;
import com.univer.catchit.databinding.ActivityImageBinding;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.view.screen.image.fragment.FragmentImage;

import java.util.ArrayList;


public class BuzzvilActivity extends BaseActivity {

    private ActivityBuzzvilBinding binding;

    private ArrayList<NetworkData> imageList;
    private NetworkData imageData;
    private int selectPosition =-1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBuzzvilBinding.inflate(getLayoutInflater());

        // BuzzAdFeed 설정 및 실행
//        BuzzAdFeed buzzAdFeed = new BuzzAdFeed.Builder().build();
//        buzzAdFeed.show(this);
    }



    @Override
    public void init() {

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

}