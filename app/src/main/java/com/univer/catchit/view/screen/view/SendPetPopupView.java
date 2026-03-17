package com.univer.catchit.view.screen.view;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.skydoves.balloon.Balloon;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.ViewLoginMoneyBinding;
import com.univer.catchit.databinding.ViewSendPetPopupBinding;
import com.univer.catchit.gps.GPSService;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroViewAd;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;


public class SendPetPopupView extends HomeParentView {


    private ViewSendPetPopupBinding binding;
    private BaseActivity baseActivity;
    private NetworkData markerInfo;


    public void setBaseActivity(BaseActivity baseActivity){
        this.baseActivity = baseActivity;
    }



    public SendPetPopupView(Context context) {
        super(context);
        init();
    }

    public SendPetPopupView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SendPetPopupView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }


    public void init() {



        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        LayoutInflater inflater = (LayoutInflater)
                getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        binding = ViewSendPetPopupBinding.inflate(inflater);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        binding.getRoot().setLayoutParams(params);
        addView(binding.getRoot());

        binding.txtPetSendGo.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PET_SEND_GO, markerInfo));
            }
        });
    }





    @Subscribe
    public void onEvent(final EventData event) {

    }

    private DaroBannerAdView daroBannerAdView;

    @Override
    public void dismissView() {
        super.dismissView();
        if(daroBannerAdView!=null)daroBannerAdView.destroy();
    }

    @Override
    public void open(NetworkData data) {
        super.open(data);
        markerInfo = data;
        uiRefresh();
        resetPosition();

//        if(ProjectManager.isDaro()){
//            daroBannerAdView = ProjectManager.setDaroBanner(baseActivity, binding.llAdViewSendPopup,
//                    "a88c5641-b900-47fe-abda-12666fa4cbc1",
//                    "moneyto_aos_banner_bottomsheet",
//                    DaroBannerSize.Banner,
//                    new DaroAdViewListener() {
//                        @Override
//                        public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
//
//                        }
//
//                        @Override
//                        public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {
//
//                        }
//
//                        @Override
//                        public void onAdLoadSuccess(@NonNull DaroViewAd ad, @NonNull DaroAdInfo daroAdInfo) {
//                            Debug.showDebug("onAdLoadSuccess");
//                        }
//
//                        @Override
//                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
//                            Debug.showDebug("daroAdLoadError ------->>"+daroAdLoadError.getMessage());
//                        }
//                    }
//            );
//        }else{
//            ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdViewSendPopup, 0);
//        }


//        /*
//        ㅁㅏ커 상세 정보 가져오기
//         */
//        NetworkData params = new NetworkData();
//        params.func_type = "detail";
//        params.marker_id = markerInfo.marker_id;
//        if(GPSService.lastLoc!=null){
//            params.latitude = ""+GPSService.lastLoc.getLatitude();
//            params.longitude =""+GPSService.lastLoc.getLongitude();
//        }
//        callRetrofit.marker(NetworkConstant.MARKER_DETAIL,params);

    }

    @Override
    public void uiRefresh() {
        super.uiRefresh();

        binding.txtMarkerInformation.setVisibility(View.GONE);
        binding.txtSendMarkerName.setText(null);
        binding.txtSendMarkerPoint.setText(null);
        binding.txtSendMarkerFootValue.setText(null);

        if(markerInfo!=null){
            Debug.showDebug("----------------------------> 마커정보 있음");
            binding.txtSendMarkerName.setText(markerInfo.name+"에 가서");
            binding.txtSendMarkerPoint.setText(markerInfo.point+"P 받기");
            binding.txtPetSendGo.setBackgroundResource(R.drawable.btn_common_r15);
            binding.imgSendPetIcon.setBackgroundResource(R.drawable.img_point_02);
            binding.txtSendMarkerFootValue2.setVisibility(View.GONE);
            binding.txtSendMarkerFootValue.setVisibility(View.GONE);

            if(GPSService.lastLoc!=null){
                double lat = TextUtil.getStringToDouble(markerInfo.latitude, 0);
                double lon = TextUtil.getStringToDouble(markerInfo.longitude, 0);
                double latitude = GPSService.lastLoc.getLatitude();
                double longitude = GPSService.lastLoc.getLongitude();
                double distance = ProjectManager.calculateDistance(latitude, longitude, lat, lon);
                distance =Math.round(distance * 1000);
                int stepValue = ProjectManager.calculateAverageStepCount(distance);
                binding.txtSendMarkerFootValue.setText(TextUtil.makeStringWithComma(""+stepValue,false)+"걸음 적립 예정");
            }
            else
            if(!TextUtil.isNull(markerInfo.saving_expect_foot_value)){
                binding.txtSendMarkerFootValue.setText(TextUtil.makeStringWithComma(markerInfo.saving_expect_foot_value,false)+"걸음 적립 예정");
            }


            if(!TextUtil.isNull(markerInfo.christmasbell_yn) && markerInfo.christmasbell_yn.equals("y")){
                binding.txtSendMarkerName.setText(markerInfo.name+"에 나타난");
                binding.txtSendMarkerPoint.setText("크리스마스 벨 "+markerInfo.point+"P");
                binding.txtPetSendGo.setBackgroundResource(R.drawable.btn_common_r15_red);
                binding.imgSendPetIcon.setBackgroundResource(R.drawable.img_christmasbell_icon);
                binding.txtSendMarkerFootValue2.setText("100개 마다 한정판 선물 받아요");
                binding.txtSendMarkerFootValue2.setVisibility(View.VISIBLE);
            }else{
                binding.txtSendMarkerFootValue.setVisibility(View.VISIBLE);
            }



            if(!TextUtil.isNull(markerInfo.pet_auto_text_yn) && markerInfo.pet_auto_text_yn.equals("y")){
                binding.txtMarkerInformation.setVisibility(View.VISIBLE);
            }
        }
    }


    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultJson) {
        super.onNetworkEnd(networkCode, resultJson);
        if(networkCode == NetworkConstant.MARKER_DETAIL){
            markerInfo = resultJson.data;
            uiRefresh();
        }
    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultJson) {
        super.onNetworkFail(networkCode, resultJson);
    }

    @Override
    public void onNetworkStart(int networkCode) {
        super.onNetworkStart(networkCode);
    }
}
