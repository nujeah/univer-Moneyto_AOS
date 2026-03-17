package com.univer.catchit.view.screen.tutorial.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;


import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentTutorialPageBinding;
import com.univer.catchit.utils.ProjectManager;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;



public class FragmentTutorialPage extends BaseFragment {


    private FragmentTutorialPageBinding binding;
    private BaseActivity baseActivity;
    private int position;
    private AppCompatImageView[] imgIndicatorArr;

    public void setPosition(int position){
        this.position = position;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTutorialPageBinding.inflate(inflater, container, false);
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

        String title = "";
        String subTitle = "";
        int imgRes = -1;
        String colorValue = "";
        boolean isLastPage = false;
        boolean isFirstPage = false;


        binding.llLastPageMainGo.setVisibility(View.INVISIBLE);
        binding.llPageControll.setVisibility(View.INVISIBLE);
        binding.txtPrev.setVisibility(View.INVISIBLE);
        binding.txtNext.setVisibility(View.VISIBLE);

        imgIndicatorArr = new AppCompatImageView[6];
        imgIndicatorArr[0] = binding.imgIndicator1;
        imgIndicatorArr[1] = binding.imgIndicator2;
        imgIndicatorArr[2] = binding.imgIndicator3;
        imgIndicatorArr[3] = binding.imgIndicator4;
        imgIndicatorArr[4] = binding.imgIndicator5;
        imgIndicatorArr[5] = binding.imgIndicator6;
        for(AppCompatImageView imageView: imgIndicatorArr) imageView.setSelected(false);

        String name = "{유저 이름}";
        if(ProjectManager.isLogin()){
            name = ProjectManager.getUserInfo().name;
        }

        switch (position){
            case 0:
                isFirstPage = true;
                colorValue = "#ffffff";
                title = name+"님, 처음 오셨군요.\n" +
                        "정말 반가워요!";
                subTitle = "머니또를 쉽게 즐길 수 있도록 도와드릴게요.";
                imgRes = R.drawable.img_m_01;
                break;
            case 1:
                colorValue = "#f8f8f8";
                title = name+"님 주변 지도에는\n" +
                        "곳곳에 포인트가 있어요.";
                subTitle = "포인트 위치로 직접 가거나\n" +
                        "펫을 보내서 획득할 수 있어요.";
                imgRes = R.drawable.img_m_02;
                break;
            case 2:
                colorValue = "#f8f8f8";
                title = "포인트를 가져오는 펫은\n" +
                        "능력치가 서로 달라요.";
                subTitle = "나에게 맞는 펫을 고르는 것이 중요해요.";
                imgRes = R.drawable.img_m_03;
                break;
            case 3:
                colorValue = "#f8f8f8";
                title = "하나, 체력이 좋은 펫은\n" +
                        "다른 펫보다 멀리갈 수 있어요.";
                subTitle = "체력은 펫이 하루 동안\n" +
                        "이동할 수 있는 최대 거리예요.";
                imgRes = R.drawable.img_m_04;
                break;
            case 4:
                colorValue = "#f8f8f8";
                title = "둘, 힘이 좋은 펫은 더 큰 액수의\n" +
                        "포인트를 가져올 수 있어요.";
                subTitle = "힘은 펫이 한 번에 가져올 수 있는\n" +
                        "최대 포인트 액수예요.";
                imgRes = R.drawable.img_m_05;
                break;
            case 5:
                isLastPage = true;
                colorValue = "#f8f8f8";
                title = "셋, 속도가 빠른 펫은 더 빨리\n" +
                        "포인트를 가져올 수 있어요.";
                subTitle = "속도는 펫이 포인트를\n" +
                        "가져오는 속도예요.";
                imgRes = R.drawable.img_m_06;

                break;
        }
        imgIndicatorArr[position].setSelected(true);
        binding.llContent.setBackgroundColor(Color.parseColor(colorValue));
        binding.txtTutorialTitle.setText(title);
        binding.txtTutorialSubTitle.setText(subTitle);
        binding.imgTutorial.setBackgroundResource(imgRes);
        if(isLastPage)  binding.llLastPageMainGo.setVisibility(View.VISIBLE);
        else binding.llPageControll.setVisibility(View.VISIBLE);

        if(!isFirstPage)binding.txtPrev.setVisibility(View.VISIBLE);
        if(!isLastPage) binding.txtNext.setVisibility(View.VISIBLE);

        binding.txtNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PAGE_CLICK_NEXT,position+1));

            }
        });
        binding.txtPrev.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PAGE_CLICK_PREV,position-1));

            }
        });
        binding.llLastPageMainGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //기본펫이 없을 경우 기본펫 선택으로 있을 경우에는 Main으로 보내기
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PAGE_CLICK_LAST));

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



