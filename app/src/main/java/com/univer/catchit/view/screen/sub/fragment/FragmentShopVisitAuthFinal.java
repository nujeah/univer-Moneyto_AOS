package com.univer.catchit.view.screen.sub.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.squareup.picasso.Picasso;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentShopVisitAuthFinalBinding;
import com.univer.catchit.gps.GPSService;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.TextUtil;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class FragmentShopVisitAuthFinal extends BaseFragment {


    private FragmentShopVisitAuthFinalBinding binding;
    private BaseActivity baseActivity;
    private NetworkData markerInfo;


    public void setData(NetworkData markerInfo){
        this.markerInfo = markerInfo;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentShopVisitAuthFinalBinding.inflate(inflater, container, false);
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
    public void onStart() {
        super.onStart();
        dataUpdate();
    }

    @Override
    public void init() {


        /*
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.txtTitle.setText("영수증 인증");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        binding.txtShopVisitAuthFinalSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.finish();
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.AD_VISIT_AUTH_FINISH));
            }
        });

        /*
        이미지 설정
         */
        if(markerInfo.store_information_file_info!=null){
            Picasso.get().load(markerInfo.store_information_file_info.file_url).into(binding.imgShopAuth);
        }


        /*
        상단 타이틀 설정
         */
        binding.txtShopNameTitle.setText(markerInfo.name+"을 \n방문해주셔서 감사해요 :)");
        /*
        매장 정보 텍스트 설정
         */
        binding.txtShopInformation.setText(markerInfo.store_information);
        /*
        하단 포인트 문구 설정
         */
        binding.txtShopVisitAuthFinalSend.setText(TextUtil.makeStringWithComma(markerInfo.person_point,false)+"P 받기 (관리자 확인 후 적립)");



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
        super.onNetworkStart(networkCode);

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



