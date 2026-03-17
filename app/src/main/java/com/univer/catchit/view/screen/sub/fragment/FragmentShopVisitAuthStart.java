package com.univer.catchit.view.screen.sub.fragment;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentShopVisitAuthStartBinding;
import com.univer.catchit.gps.GPSService;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.listener.TakePictureListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.FileUtil;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.dialog.DlgAlertShopAuthImageConfirm;
import com.univer.catchit.view.dialog.DlgMediaSelect;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.io.File;


public class FragmentShopVisitAuthStart extends BaseFragment {


    private FragmentShopVisitAuthStartBinding binding;
    private BaseActivity baseActivity;
    private NetworkData markerInfo;
    private File file;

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
        binding = FragmentShopVisitAuthStartBinding.inflate(inflater, container, false);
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



        binding.txtShopVisitAuthTakeCameraGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                DlgMediaSelect dlgMediaSelect = new DlgMediaSelect();
                dlgMediaSelect.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData == null)return;
                        baseActivity.setTakePictureListener(new TakePictureListener() {
                            @Override
                            public void takePicture(Bitmap bm) {

                            }

                            @Override
                            public void takePicture(Bitmap bm, String imageFilePath) {
                                // binding.imgFile1.setImageBitmap(bm);
                                String imageFileName = System.currentTimeMillis() + "_shopauth.png";
                                file = new File(getActivity().getFilesDir(), imageFileName);
                                String newPath = file.getAbsolutePath();
                                try {
                                    FileUtil.filecopy(imageFilePath, newPath);
                                } catch (Exception err) {

                                }

                                DlgAlertShopAuthImageConfirm dlgAlertShopAuthImageConfirm = new DlgAlertShopAuthImageConfirm();
                                dlgAlertShopAuthImageConfirm.setDialogSetting(new DialogListener() {
                                    @Override
                                    public void onSendDlgData(DlgData dlgData) {
                                        if(dlgData==null)return;
                                        if(dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                                            binding.txtShopVisitAuthTakeCameraGo.performClick();
                                        }else if(dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                                            markerInfo.file = file;


                                            NetworkData params = new NetworkData();
                                            params.func_type = "get_point";
                                            params.marker_id = markerInfo.marker_id;
                                            if (GPSService.lastLoc != null) {
                                                params.latitude = "" + GPSService.lastLoc.getLatitude();
                                                params.longitude = "" + GPSService.lastLoc.getLongitude();
                                            }
                                            callRetrofit.marker(params, markerInfo.file);


                                        }
                                    }
                                },file);
                                baseActivity.dialogShow(dlgAlertShopAuthImageConfirm,"DLG_ALERT_SHOP_AUTH_IMAGE_CONFIRM");
                            }

                            @Override
                            public void takeFile(String filePath, String mimeType) {
                                if (TextUtil.isNull(filePath)) return;
                            }
                        });
                        if(dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM)baseActivity.camera();
                        if(dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL)baseActivity.album();

                    }
                });
                baseActivity.dialogShow(dlgMediaSelect,"DLG_MEDIA_SELECT");



            }
        });


        binding.txtShopNameTitle.setText(markerInfo.name+"에 가서\n방문 영수증을 인증하면 포인트를 얻어요 :)");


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
        if(networkCode== NetworkConstant.MARKER_GET_POINT){
            baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.SHOP_AUTH_FINAL, markerInfo, true);
        }
    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);


    }

    @Subscribe
    public void onEvent(final EventData event) {

    }

}



