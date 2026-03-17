package com.univer.catchit.view.dialog;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.fragment.app.DialogFragment;

import com.skydoves.balloon.Balloon;
import com.skydoves.balloon.BalloonAnimation;
import com.squareup.picasso.Picasso;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgPointObtainAdBinding;
import com.univer.catchit.databinding.DlgPointObtainBinding;
import com.univer.catchit.gps.GPSService;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.screen.view.BubbleShopFinishWarningView;
import com.univer.catchit.view.screen.view.BubbleTextView;

import org.greenrobot.eventbus.EventBus;


public class DlgPointObtainAd extends BaseDlgFragment {


    private DlgPointObtainAdBinding binding;
    public DialogListener dlgListener;
    private NetworkData pointInfo;
    private NetworkData markerInfo;
    private Balloon balloon;

    public void setDialogSetting(DialogListener listener, NetworkData pointInfo) {
        this.dlgListener    =   listener;
        this.pointInfo = pointInfo;
    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgPointObtainAdBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    @Override
    public void init() {

        /*
        버튼 설정
         */
        binding.txtConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                if(dlgListener!=null) dlgListener.onSendDlgData(dlgData);
            }
        });
        binding.llContent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        binding.llShopUserAuthGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                if(dlgListener!=null) dlgListener.onSendDlgData(dlgData);
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.AD_VISIT_AUTH_START,markerInfo));
                    }
                },1000);

            }
        });

         /*
        ㅁㅏ커 상세 정보 가져오기
         */
        NetworkData params = new NetworkData();
        params.func_type = "detail";
        params.marker_id = pointInfo.marker_id;
        if(GPSService.lastLoc!=null){
            params.latitude = ""+GPSService.lastLoc.getLatitude();
            params.longitude =""+GPSService.lastLoc.getLongitude();
        }
        callRetrofit.marker(NetworkConstant.MARKER_DETAIL,params);

    }

    @Override
    public void dataUpdate() {

    }

    @Override
    public void uiRefresh() {
        binding.txtShopNameTitle.setText(markerInfo.name+"에서 알려드려요!");
        binding.txtShopInformation.setText(markerInfo.store_information);
        binding.txtShopUserAuthGo.setText("매장 방문하고 "+TextUtil.makeStringWithComma(markerInfo.person_point,false)+"P");
        /*이미지 설정*/
        if(markerInfo.store_information_file_info!=null){
            Picasso.get().load(markerInfo.store_information_file_info.file_url).into(binding.imgShopAuth);
        }


        NetworkData currentActInfo = markerInfo.current_act_info;
        if(currentActInfo!=null){
            int remainUserCount = TextUtil.getStringToInt(currentActInfo.remain_user_count,0);

            if(remainUserCount<=1000000){
                /*매장 방문 툴팁 처리 */
                BubbleShopFinishWarningView popupView = new BubbleShopFinishWarningView(baseActivity);
                popupView.setBaseActivity(baseActivity);
                popupView.settting("잔여 "+TextUtil.makeStringWithComma(""+remainUserCount,false)+"명", new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        balloon.dismiss();
                    }
                });
                balloon = null;
                balloon = new Balloon.Builder(baseActivity)
                        .setBackgroundColor(Color.parseColor("#00000000"))
                        .setLayout(popupView)
                        .setAutoDismissDuration(3000)
                        .setBalloonAnimation(BalloonAnimation.FADE)
                        .setIsVisibleArrow(false)
                        .build();
                balloon.showAlignTop(binding.viewShopUserAuthGo);
            }





        }
    }

    @Override
    public void dlgDismiss() {
        DlgData dlgData = new DlgData();
        dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
        if(dlgListener!=null) dlgListener.onSendDlgData(dlgData);
    }

    @Override
    public void dlgCancel() {

    }

    @Override
    public void onNetworkStart(int networkCode) {

    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        if(networkCode == NetworkConstant.MARKER_DETAIL){
            markerInfo = resultData.data;
            uiRefresh();
        }
    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {

    }

    @Override
    public void onActivityCreated(Bundle arg0) {
        super.onActivityCreated(arg0);
        getDialog().getWindow()
                .getAttributes().windowAnimations = R.style.DialogAnimation;
    }
}
