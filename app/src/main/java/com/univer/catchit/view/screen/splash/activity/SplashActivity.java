package com.univer.catchit.view.screen.splash.activity;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;
import com.gun0912.tedpermission.PermissionListener;
import com.gun0912.tedpermission.TedPermission;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.database.AppDatabase;
import com.univer.catchit.database.MarkerEntity;
import com.univer.catchit.databinding.ActivitySplashBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.receive.AppSignatureHelper;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.InfoOfAppUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;
import com.univer.catchit.view.dialog.DlgAdIng;
import com.univer.catchit.view.dialog.DlgMapDownloadIng;
import com.univer.catchit.view.dialog.DlgPermissionNotification;
import com.univer.catchit.view.dialog.DlgPermissionNotificationWarning;
import com.univer.catchit.view.dialog.DlgPermissionNotificationWarning2;
import com.univer.catchit.view.screen.main.activity.MainActivity;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.Executors;

import droom.daro.core.listener.DaroLightPopupAdListener;
import droom.daro.core.listener.DaroLightPopupAdLoaderListener;
import droom.daro.core.model.DaroAdDisplayFailError;
import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroLightPopupAd;


public class SplashActivity extends BaseActivity {

    private ActivitySplashBinding binding;
    private DlgMapDownloadIng dlgMapDownloadIng;

    @Override
    public void init() {

        //ㄷㅏ로 라이트 팝업 로드
//        ProjectManager.setDaroLightPopup(this,
//                "0fd8708a-b5d9-41ec-8ed0-e888dcf78101",
//                "moneyto_aos_lightpopup", new DaroLightPopupAdLoaderListener() {
//                    @Override
//                    public void onAdLoadSuccess(@NonNull DaroLightPopupAd ad, @NonNull DaroAdInfo daroAdInfo) {
//                        Debug.showDebug("lightpopup - success splash");
//                        ad.setListener(new DaroLightPopupAdListener() {
//                            @Override
//                            public void onAdImpression(DaroAdInfo adInfo) {
//                                Debug.showDebug("lightpopup - impression splash");
//                            }
//
//                            @Override
//                            public void onAdClicked(DaroAdInfo adInfo) {
//                                Debug.showDebug("lightpopup - clicked splash");
//                            }
//
//                            @Override
//                            public void onShown(DaroAdInfo adInfo) {
//                                Debug.showDebug("lightpopup - onShown splash");
//                            }
//
//                            @Override
//                            public void onFailedToShow(DaroAdInfo adInfo, DaroAdDisplayFailError error) {
//                                Debug.showDebug("lightpopup - onFailedToShow splash");
//                            }
//
//                            @Override
//                            public void onDismiss(DaroAdInfo adInfo) {
//                                Debug.showDebug("lightpopup - onDismiss splash");
//                                ad.destroy();
//                            }
//                        });
//
//                        DefineUtil.mainLightAd = ad;
//                        checkPermission();
//                    }
//
//                    @Override
//                    public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
//                        Debug.showDebug("lightpopup - splash fail : " + daroAdLoadError.getMessage());
//                        checkPermission();
//                    }
//                });


        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                checkPermission();
            }
        },1000);
    }

    @Override
    public void dataUpdate() {

    }

    @Override
    public void uiRefresh() {

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        /*
        펫 선택 초기화
         */
        DefineUtil.SELECT_PET_ID = "";

        Intent intent = getIntent();
        if (Intent.ACTION_VIEW.equals(intent.getAction())) {
            Uri uri = intent.getData();

            if(uri != null) {
                String when = uri.getQueryParameter("when");
                String message = uri.getQueryParameter("message");
                Debug.showDebug("when"+when+"message"+message);
            }

        }
        init();




    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this);
    }

    private void checkPermission(){

        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            NotificationChannel mCannel = new NotificationChannel("MoneyTo","MoneyToPush", NotificationManager.IMPORTANCE_HIGH);
            nm.createNotificationChannel(mCannel);
        }
// || !checkMediaPermission()
        if(!checkLocationPermission() && !checkActivityRecognitionPermission() && !checkNotificationPermission()){
            DlgPermissionNotification dlgPermissionNotification = new DlgPermissionNotification();
            dlgPermissionNotification.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                        locationPermissionCheckStart();
                    }
                }
            });
            dialogShow(dlgPermissionNotification,"DLG_PERMISSION_NOTIFICATION");
        }
        else if(!checkLocationPermission() || !checkActivityRecognitionPermission() || !checkNotificationPermission()){
            locationPermissionCheckStart();
        }
        else{
            startGPSService();
            checkFcmToken();
        }

    }






    @Override
    protected void onResume() {
        super.onResume();
    }

    // FCM푸시키 저장 처리
    private void checkFcmToken() {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(new OnCompleteListener<String>() {
                    @Override
                    public void onComplete(@NonNull Task<String> task) {

                        String appSignatures = AppSignatureHelper.getAppSignatures(SplashActivity.this);
                        if (!task.isSuccessful()) {
                            callRetrofit.version(appSignatures);
                            return;
                        }
                        String token = task.getResult();
                        Debug.showDebug(">>> token >>> " + token);
                        PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PUSH_TOKEN, token);
                        callRetrofit.version(appSignatures);
                    }
                });
    }


    /*
    버전 체크 하기
     */
    private void versionCheck(NetworkData data) {
        int minVersion = Integer.parseInt(data.min_version);
        int currentVersion = Integer.parseInt(data.current_version);
        installUrl = data.donwload_url;
        if (TextUtil.isNull(installUrl)) installUrl = "market://details?id=com.univer.catchit";


        if (!TextUtil.isNull(data.check_yn) && data.check_yn.equals("y")) {
            /// 서버 점검중 -> 앱 이용 불가
            String comment = "";
            if (!TextUtil.isNull(data.check_comment)) comment = data.check_comment;
            else comment = "서비스 점검중입니다.\n불편을 끼쳐드려 죄송합니다.";

            showAlert(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    finish();
                }
            },"확인","알림",comment,true);
        } else if (InfoOfAppUtil.getVersionCode(this) < minVersion) {
            /// 강제 업데이트
            showAlert(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    Intent marketLaunch = new Intent(Intent.ACTION_VIEW);
                    marketLaunch.setData(Uri.parse(installUrl));
                    startActivity(marketLaunch);
                    finish();
                }
            },"업데이트","알림","새로운 버전이 있습니다.\n(업데이트 후 서비스 이용가능)\n업데이트 하시겠습니까?",true);
        } else if (InfoOfAppUtil.getVersionCode(this) < currentVersion) {
            /// 유도 업데이트
            showAlertSelect(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    if (dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM) {
                        Intent marketLaunch = new Intent(Intent.ACTION_VIEW);
                        marketLaunch.setData(Uri.parse(installUrl));
                        startActivity(marketLaunch);
                        finish();
                    } else {
                       // loginCheck();
                        checkInitialData();
                    }
                }
            },"취소","업데이트","알림","새로운 버전이 있습니다.\n업데이트 하시겠습니까?","");

        } else {
//            loginCheck();
            checkInitialData();
        }
    }

    private void checkInitialData(){
        Executors.newSingleThreadExecutor().execute(() -> {
            int count = db.markerDao().getMarkerCount();
            if (count == 0) {
                Debug.showDebug("------------>데이터베이스 데이터 없음");
                // UI 스레드에서 메시지 변경
                runOnUiThread(this::showLoading);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        mapDownloadShow();
                        NetworkData params = new NetworkData();
                        params.func_type = "all_marker_info";
                        callRetrofit.marker(NetworkConstant.MARKER_ALL_INFO, params);
                    }
                });
            } else {
                runOnUiThread(this::loginCheck);
            }
        });
    }

    private void loginCheck(){
        if(!ProjectManager.isLogin()){
            goLoginAct(DefineUtil.LOGIN_TYPE.LOGIN_SELECT);
            finish();
        }else{
            // 토큰 -> 프로필 조회
            NetworkData params = new NetworkData();
            params.func_type = "valid_token";
            callRetrofit.profile(NetworkConstant.PROFILE_VALID_TOKEN, params);
        }
    }

    @Override
    public void onNetworkStart(int networkCode) {
        super.onNetworkStart(networkCode);
    }

    private String installUrl;

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultJson) {
        super.onNetworkEnd(networkCode, resultJson);
        if(networkCode == NetworkConstant.VERSION){
            ProjectManager.saveServiceInfo(resultJson);
            ProjectManager.setContsValue(resultJson);
            versionCheck(resultJson.data);
        }else if(networkCode == NetworkConstant.PROFILE_VALID_TOKEN){
            Debug.showDebug("메인으로이동");
            ProjectManager.saveNetworkUserInfo(resultJson);
            NetworkData userInfo = ProjectManager.getUserInfo();
            if(!TextUtil.isNull(userInfo.state) && userInfo.state.equals("blacklist")) {
                ProjectManager.removeUserInfo();
                goLoginAct(DefineUtil.LOGIN_TYPE.LOGIN_SELECT);
                finish();
            }else{
//                goOnBoardingAct();
                if(!TextUtil.isNull(userInfo.my_basic_pet_receive_yn) &&
                        userInfo.my_basic_pet_receive_yn.equals("n")){
                    goOnBoardingAct();
                }else{
                    goMain();
                }
//                goOnBoardingAct();
            }

        }else if (networkCode == NetworkConstant.MARKER_ALL_INFO) {
            if (resultJson.list != null && !resultJson.list.isEmpty()) {
                ArrayList<MarkerEntity> markerList = new ArrayList<>();

                for (NetworkData data : resultJson.list) {
                    MarkerEntity marker = new MarkerEntity();

                    // 모든 값을 String으로 직접 매핑
                    marker.markerId = data.marker_id;
                    marker.name = data.name;
                    marker.latitude = data.latitude;
                    marker.longitude = data.longitude;
                    marker.address = data.address;
                    marker.addressDetail = data.address_detail;
                    marker.postCode = data.post_code;
                    marker.markerType = data.marker_type;
                    marker.christmasbellYn = data.christmasbell_yn;
                    marker.state = data.state;
                    marker.registerType = data.register_type;
                    marker.point = data.point;
                    marker.startDate = data.start_date;
                    marker.endDate = data.end_date;
                    marker.maxPerson = data.max_person;
                    marker.maxPet = data.max_pet;
                    marker.personPoint = data.person_point;
                    marker.petPoint = data.pet_point;
                    marker.business = data.business;
                    marker.storeUrl = data.store_url;
                    marker.offerwallUrl = data.offerwall_url;
                    marker.storeLogoImageId = data.store_logo_image_id;
                    marker.storeMainImageIds = data.store_main_image_ids;
                    marker.storeInformationImageId = data.store_information_image_id;
                    marker.storeInformation = data.store_information;
                    marker.storeTimeInfo = data.store_time_info;
                    marker.storeHolidayInfo = data.store_holiday_info;
                    marker.firstimage = data.firstimage;
                    marker.memo = data.memo;
                    marker.regDate = data.reg_date;
                    marker.uptDate = data.upt_date;
                    marker.useYn = data.use_yn;
                    marker.firstimage2 = data.firstimage2;
                    marker.contentid = data.contentid;
                    marker.migrationYn = data.migration_yn;

                    markerList.add(marker);
                }

                saveMarkersToLocal(markerList);
            }
        }
    }

    private void saveMarkersToLocal(List<MarkerEntity> markerList) {


        // 2. Room 작업은 반드시 별도 스레드에서 진행
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                // 3. DB에 리스트 통째로 삽입 (REPLACE 전략으로 기존 데이터 업데이트 겸용)
                db.markerDao().insertMarkers(markerList);
                Debug.showDebug("마커 저장 완료: " + markerList.size() + "건");

                String lastUpdate = TimeUtil.calToDateString(Calendar.getInstance(),"yyyy-MM-dd HH:mm:ss");
                PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.MARKER_LAST_UPDATE,lastUpdate);

                // 4. 저장 완료 후 메인 스레드에서 로그인 체크 로직으로 진입
                runOnUiThread(() -> {
                    mapDownloadFinish();
                    // 로딩 UI 숨기기 등이 필요하면 여기서 수행
                    hideLoading();
                    loginCheck();
                });

            } catch (Exception e) {
                Debug.showDebug("마커 저장 중 오류 발생: " + e.getMessage());
                // 에러 발생 시 처리 (예: 재시도 팝업 또는 그냥 메인으로 진입)
                runOnUiThread(() -> {
                    hideLoading();
                    // 실패해도 앱은 돌아가야 하므로 일단 보낼지 결정 필요
                    loginCheck();
                });
            }
        });
    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson data) {
        super.onNetworkFail(networkCode,data);
        if(networkCode == NetworkConstant.PROFILE_VALID_TOKEN){
            ProjectManager.removeUserInfo();
            goLoginAct(DefineUtil.LOGIN_TYPE.LOGIN);
            finish();
        }
    }

    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.LOGIN_COMPLETE || event.getEvent() == EventData.EVENTBUS_TYPE.JOIN_COMPLETE){
            finish();
        }
        else if(event.getEvent() == EventData.EVENTBUS_TYPE.NETWORK_CONNECT_FAIL){
            showNetrworkErrorPopup();
        }
    }


    private void etcPermissionCheckStart(){
        if(android.os.Build.VERSION.SDK_INT >= 33){
            TedPermission.with(SplashActivity.this)
                    .setPermissionListener(new PermissionListener(
                    ) {
                        @Override
                        public void onPermissionGranted() {
                            checkFcmToken();
                        }

                        @Override
                        public void onPermissionDenied(List<String> deniedPermissions) {
                            checkFcmToken();
                        }
                    })
                    .setPermissions(Manifest.permission.READ_MEDIA_IMAGES,
                            Manifest.permission.READ_MEDIA_VIDEO,
                            Manifest.permission.READ_MEDIA_AUDIO
                            )
                    .check();
        }else{
            TedPermission.with(SplashActivity.this)
                    .setPermissionListener(new PermissionListener(
                    ) {
                        @Override
                        public void onPermissionGranted() {
                            checkFcmToken();
                        }

                        @Override
                        public void onPermissionDenied(List<String> deniedPermissions) {
                            checkFcmToken();
                        }
                    })
                    .setPermissions(Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE)
                    .check();

        }
    }

    // 활동 인식 권한 확인
    private boolean checkMediaPermission() {
        if(android.os.Build.VERSION.SDK_INT >= 33){
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
                    && ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED
                    && ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_AUDIO) == PackageManager.PERMISSION_GRANTED;
        }else{
            return ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
                    && ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        }

    }



    private static final int ACTIVITY_RECOGNITION_PERMISSION_REQUEST_CODE = 102;
    private void recognitionCheckStart(){
        // 안드로이드 10 이상에서 활동 인식 권한 요청
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (!checkActivityRecognitionPermission()) {
                requestActivityRecognitionPermission();
            } else {
                notificationPermissionCheckStart();
            }
        } else {
            notificationPermissionCheckStart();
        }
    }
    // 활동 인식 권한 확인
    private boolean checkActivityRecognitionPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION)
                == PackageManager.PERMISSION_GRANTED;
    }

    // 활동 인식 권한 요청
    private void requestActivityRecognitionPermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.ACTIVITY_RECOGNITION},
                ACTIVITY_RECOGNITION_PERMISSION_REQUEST_CODE);
    }


    //알림 권한 확인
    private void notificationPermissionCheckStart(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // 안드로이드 13 이상에서 알림 권한 요청
            if (!checkNotificationPermission()) {
                requestNotificationPermission();
                /*
                boolean isFirstNotification = PrefUtil.getInstance().getBooleanPreference(DefineUtil.PREFKEY.FIRST_NOTIFICATION_PERMISSION);
                if(!isFirstNotification){
                    PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.FIRST_NOTIFICATION_PERMISSION,true);
                    requestNotificationPermission();
                }else{
                    DlgPermissionNotificationWarning2 dlgPermissionNotificationWarning = new DlgPermissionNotificationWarning2();
                    dlgPermissionNotificationWarning.setDialogSetting(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {
                            if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                                if (ActivityCompat.shouldShowRequestPermissionRationale(SplashActivity.this, Manifest.permission.POST_NOTIFICATIONS)) {
                                    // 권한이 거부되었지만 "다시 묻지 않음"을 체크하지 않은 경우
                                    requestNotificationPermission();

                                } else {
                                    // "다시 묻지 않음" 체크됨: 설정 화면으로 유도
                                    finish();
                                    openAppSettings();
                                }

                            }else if(dlgData !=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                                checkFcmToken();
                            }
                        }
                    });
                    dialogShow(dlgPermissionNotificationWarning,"DLG_PERMISSION_NOTIFICATION_WARNING");
                }
                 */
            }else{
                checkFcmToken();
                //etcPermissionCheckStart();
            }
        } else {
            checkFcmToken();
            // 안드로이드 12 이하에서는 알림 권한이 자동으로 부여됨
            //etcPermissionCheckStart();

        }
    }

    // 알림 권한 확인
    private static final int NOTIFICATION_PERMISSION_REQUEST_CODE = 101;
    private boolean checkNotificationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    // 알림 권한 요청
    private void requestNotificationPermission() {
        // 권한이 거부되었지만 "다시 묻지 않음"을 체크하지 않은 경우
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.POST_NOTIFICATIONS},
                NOTIFICATION_PERMISSION_REQUEST_CODE);
    }


    // 위치 권한 확인
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;


    //알림 권한 확인
    private void locationPermissionCheckStart(){
        if(!checkLocationPermission()){
            requestLocationPermission();
        }else{
            recognitionCheckStart();
        }
    }

    private boolean checkLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    // 위치 권한 요청
    private void requestLocationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // 안드로이드 10 이상에서는 백그라운드 위치 권한도 요청
            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION
                    },
                    LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            // 안드로이드 10 미만은 백그라운드 권한 없이 FINE_LOCATION만 요청
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getPackageName(), null);
        intent.setData(uri);
        startActivity(intent);
    }

    // 권한 요청 결과 처리
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startGPSService();
                // 권한이 허용된 경우
                recognitionCheckStart();
            } else {
                // 권한이 거부된 경우
                // 사용자에게 권한 필요성 설명
                DlgPermissionNotificationWarning dlgPermissionNotificationWarning = new DlgPermissionNotificationWarning();
                dlgPermissionNotificationWarning.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                            if (ActivityCompat.shouldShowRequestPermissionRationale(SplashActivity.this, Manifest.permission.ACCESS_FINE_LOCATION)) {
                                // 권한이 거부되었지만 "다시 묻지 않음"을 체크하지 않은 경우
                                requestLocationPermission();

                            } else {
                                // "다시 묻지 않음" 체크됨: 설정 화면으로 유도
                                finish();
                                openAppSettings();
                            }

                        }
                    }
                },"위치 정보(필수) 권한을 거부할 경우\n" +
                        "서비스 이용이 불가합니다.","위치 정보 필수권한을 허용해주세요.","위치 정보 필수권한 허용","");
                dialogShow(dlgPermissionNotificationWarning,"DLG_PERMISSION_NOTIFICATION_WARNING");
            }
        }else if (requestCode == NOTIFICATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // 권한이 허용된 경우
//                etcPermissionCheckStart();
                checkFcmToken();
            } else {
                // 권한이 거부된 경우
                // 사용자에게 권한 필요성 설명

                DlgPermissionNotificationWarning2 dlgPermissionNotificationWarning = new DlgPermissionNotificationWarning2();
                dlgPermissionNotificationWarning.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                            if (ActivityCompat.shouldShowRequestPermissionRationale(SplashActivity.this, Manifest.permission.POST_NOTIFICATIONS)) {
                                // 권한이 거부되었지만 "다시 묻지 않음"을 체크하지 않은 경우
                                requestNotificationPermission();

                            } else {
                                // "다시 묻지 않음" 체크됨: 설정 화면으로 유도
                                finish();
                                openAppSettings();
                            }

                        }else if(dlgData !=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                            checkFcmToken();
                        }
                    }
                });
                dialogShow(dlgPermissionNotificationWarning,"DLG_PERMISSION_NOTIFICATION_WARNING");

                /*
                DlgPermissionNotificationWarning dlgPermissionNotificationWarning = new DlgPermissionNotificationWarning();
                dlgPermissionNotificationWarning.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                            if (ActivityCompat.shouldShowRequestPermissionRationale(SplashActivity.this, Manifest.permission.POST_NOTIFICATIONS)) {
                                // 권한이 거부되었지만 "다시 묻지 않음"을 체크하지 않은 경우
                                requestNotificationPermission();

                            } else {
                                // "다시 묻지 않음" 체크됨: 설정 화면으로 유도
                                finish();
                                openAppSettings();
                            }

                        }else if(dlgData !=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                            checkFcmToken();
                        }
                    }
                },"알림 수신 동의를 거부할 경우\n" +
                        "포인트 획득여부와 기프티콘 구매 정보를\n받아 보실 수 없어요","알림 수신을 허용해주세요.","알림 수신 허용","닫기");
                dialogShow(dlgPermissionNotificationWarning,"DLG_PERMISSION_NOTIFICATION_WARNING");
                 */
            }
        }else if (requestCode == ACTIVITY_RECOGNITION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                notificationPermissionCheckStart();
            } else {
                // 권한이 거부된 경우, 권한 필요성 안내
                DlgPermissionNotificationWarning dlgPermissionNotificationWarning = new DlgPermissionNotificationWarning();
                dlgPermissionNotificationWarning.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                            if (ActivityCompat.shouldShowRequestPermissionRationale(SplashActivity.this, Manifest.permission.ACTIVITY_RECOGNITION)) {
                                // 권한이 거부되었지만 "다시 묻지 않음"을 체크하지 않은 경우
                                requestActivityRecognitionPermission();
                            } else {
                                // "다시 묻지 않음" 체크됨: 설정 화면으로 유도
                                finish();
                                openAppSettings();
                            }

                        }
                    }
                },"신체 활동(필수) 권한을 거부할 경우\n" +
                        "서비스 이용이 불가합니다.","신체 활동 필수권한을 허용해주세요.","신체 활동 권한 허용","");
                dialogShow(dlgPermissionNotificationWarning,"DLG_PERMISSION_NOTIFICATION_WARNING");
            }
        }
    }

    private void mapDownloadShow() {
        if(dlgMapDownloadIng ==null){
            dlgMapDownloadIng = new DlgMapDownloadIng();
            dlgMapDownloadIng.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            });
        }
        dialogShow(dlgMapDownloadIng, "DLG_AD_ING");
    }

    private void mapDownloadFinish() {
        if (dlgMapDownloadIng != null) {
            dlgMapDownloadIng.dismissAllowingStateLoss();
            dlgMapDownloadIng = null;
        }
    }


}