package com.univer.catchit.view.screen.view;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;

import com.skydoves.balloon.Balloon;
import com.skydoves.balloon.BalloonAnimation;
import com.squareup.picasso.Picasso;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.ViewSendAdPopupBinding;
import com.univer.catchit.gps.GPSService;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.MoveUtil;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.image.CircleTransform;
import com.univer.catchit.view.custom.RadiusImageView;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.ArrayList;


public class SendAdPopupView extends HomeParentView {


    private ViewSendAdPopupBinding binding;
    private BaseActivity baseActivity;
    private NetworkData markerInfo;
    private RadiusImageView[] radiusImageViews;



    public void setBaseActivity(BaseActivity baseActivity){
        this.baseActivity = baseActivity;
    }



    public SendAdPopupView(Context context) {
        super(context);
        init();
    }

    public SendAdPopupView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SendAdPopupView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }


    public void init() {

        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        LayoutInflater inflater = (LayoutInflater)
                getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        binding = ViewSendAdPopupBinding.inflate(inflater);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        binding.getRoot().setLayoutParams(params);
        addView(binding.getRoot());


        binding.txtMoreInfo.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.AD_EXPAND,markerInfo));
            }
        });
        binding.txtPetPoint.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                NetworkData myAdPetActInfo = markerInfo.my_ad_pet_act_info;
                if(myAdPetActInfo!=null && myAdPetActInfo.state.equals("finish")){
                    baseActivity.showAlert2(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {

                        }
                    },"닫기","오늘 펫이 이미 다녀온 곳이에요! 다른 곳으로 보내볼까요?",false);
                }else{
                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PET_SEND_GO, markerInfo));
                }

            }
        });

        binding.txtShopVisitAuthGo.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                NetworkData myAdUserActInfo = markerInfo.my_ad_user_act_info;
                if(myAdUserActInfo!=null && myAdUserActInfo.state.equals("finish")){
                    baseActivity.showAlert2(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {

                        }
                    },"닫기","영수증이 이미 등록되었어요.",false);
                }else{
                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.AD_VISIT_AUTH_START,markerInfo));
                }

            }
        });

        binding.imgLogoShop.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!TextUtil.isNull(markerInfo.offerwall_url)){
                    MoveUtil.doExternalInternetConnectionIntent(getContext(), markerInfo.offerwall_url);
                }
            }
        });

        radiusImageViews = new RadiusImageView[3];
        radiusImageViews[0] = binding.imgShopMain1;
        radiusImageViews[1] = binding.imgShopMain2;
        radiusImageViews[2] = binding.imgShopMain3;
        for (RadiusImageView imageView: radiusImageViews){
            imageView.setImageBitmap(null);
            imageView.setVisibility(INVISIBLE);
        }


    }





    @Subscribe
    public void onEvent(final EventData event) {

    }


    @Override
    public void open(NetworkData data) {
        super.open(data);
        markerInfo = data;
        uiRefresh();
        resetPosition();

        /*
        ㅁㅏ커 상세 정보 가져오기
         */
        NetworkData params = new NetworkData();
        params.func_type = "detail";
        params.marker_id = markerInfo.marker_id;
        if(GPSService.lastLoc!=null){
            params.latitude = ""+GPSService.lastLoc.getLatitude();
            params.longitude =""+GPSService.lastLoc.getLongitude();
        }
        callRetrofit.marker(NetworkConstant.MARKER_DETAIL,params);

    }

    @Override
    public void uiRefresh() {
        super.uiRefresh();

        /*초기화*/
        binding.txtShopName.setText(null);
        binding.txtShopBusiness.setText(null);
        binding.txtPetFootValue.setText(null);
        binding.txtPetPoint.setText(null);
        binding.txtShopVisitAuthGo.setText(null);
        binding.imgLogoShop.setImageBitmap(null);
        for (RadiusImageView imageView: radiusImageViews) {
            imageView.setImageBitmap(null);
            imageView.setVisibility(INVISIBLE);
        }
        if(markerInfo == null)return;

        binding.txtShopName.setText(markerInfo.name);
        binding.txtShopBusiness.setText(markerInfo.business);
        binding.txtPetFootValue.setText(TextUtil.makeStringWithComma(markerInfo.saving_expect_foot_value,false)+"걸음 적립 예정");
        binding.txtPetPoint.setText("펫 보내고 "+TextUtil.makeStringWithComma(markerInfo.pet_point,false)+"P");
        binding.txtShopVisitAuthGo.setText("매장 방문하고 "+TextUtil.makeStringWithComma(markerInfo.person_point,false)+"P");

        if(!TextUtil.isNull(markerInfo.store_logo_file_url)){
            Picasso.get().load(markerInfo.store_logo_file_url).transform(new CircleTransform()).into(binding.imgLogoShop);
        }else if(markerInfo.store_logo_file_info!=null){
            Picasso.get().load(markerInfo.store_logo_file_info.file_url).transform(new CircleTransform()).into(binding.imgLogoShop);
        }

        ArrayList<NetworkData> storeMainFileList = markerInfo.store_main_file_list;
        if(storeMainFileList!=null && storeMainFileList.size()>0){
            for (int cnt = 0;cnt< storeMainFileList.size(); cnt++){
                NetworkData fileInfo = storeMainFileList.get(cnt);
                radiusImageViews[cnt].setVisibility(View.VISIBLE);
                if(!TextUtil.isNull(fileInfo.file_url)){
                    Picasso.get().load(fileInfo.file_url).into(radiusImageViews[cnt]);
                }
            }
        }

        binding.viewPetBubble1.getRoot().setVisibility(View.GONE);
        binding.viewPetBubble2.getRoot().setVisibility(View.GONE);
        binding.viewPetBubbleWarning1.getRoot().setVisibility(View.GONE);
        binding.viewPetBubbleWarning2.getRoot().setVisibility(View.GONE);
        NetworkData currentActInfo = markerInfo.current_act_info;
        if(currentActInfo!=null){
            int maxPerson = TextUtil.getStringToInt(markerInfo.max_person,0);
            int maxPet = TextUtil.getStringToInt(markerInfo.max_pet,0);
            int remainPetCount = TextUtil.getStringToInt(currentActInfo.remain_pet_count,0);
            int remainUserCount = TextUtil.getStringToInt(currentActInfo.remain_user_count,0);

            if(remainUserCount<=10){
                binding.viewPetBubbleWarning2.txtRemainCount.setText("잔여 "+TextUtil.makeStringWithComma(""+remainUserCount,false)+"명");
                binding.viewPetBubbleWarning2.getRoot().setVisibility(View.VISIBLE);
            }else{
                binding.viewPetBubble2.txtBubbleMessage.setText("선착순 "+TextUtil.makeStringWithComma(""+maxPerson,false)+"명");
                binding.viewPetBubble2.getRoot().setVisibility(View.VISIBLE);
            }

            if(remainPetCount<=10){
                binding.viewPetBubbleWarning1.txtRemainCount.setText("잔여 "+TextUtil.makeStringWithComma(""+remainPetCount,false)+"명");
                binding.viewPetBubbleWarning1.getRoot().setVisibility(View.VISIBLE);
            }else{
                /*펫 보내기 툴팁 처리 */
                binding.viewPetBubble1.txtBubbleMessage.setText("선착순 "+TextUtil.makeStringWithComma(""+maxPet,false)+"명");
                binding.viewPetBubble1.getRoot().setVisibility(View.VISIBLE);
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
