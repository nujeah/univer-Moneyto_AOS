package com.univer.catchit.base;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Point;
import android.media.ExifInterface;
import android.net.Uri;
import android.nfc.FormatException;
import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.tech.Ndef;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.InputMethodManager;
import android.widget.DatePicker;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.FileProvider;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.AcknowledgePurchaseResponseListener;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ConsumeParams;
import com.android.billingclient.api.ConsumeResponseListener;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.ProductDetailsResponseListener;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesResponseListener;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchasesParams;
import com.buzzvil.buzzbenefit.benefithub.BuzzBenefitHub;
import com.buzzvil.buzzbenefit.benefithub.BuzzBenefitHubConfig;
import com.buzzvil.buzzbenefit.benefithub.BuzzBenefitHubPage;
import com.buzzvil.sdk.BuzzvilSdk;
import com.buzzvil.sdk.BuzzvilSdkLoginListener;
import com.buzzvil.sdk.BuzzvilSdkUser;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsStatusCodes;
import com.google.android.gms.location.SettingsClient;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.common.collect.ImmutableList;
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks;
import com.google.firebase.dynamiclinks.PendingDynamicLinkData;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.gun0912.tedpermission.PermissionListener;
import com.gun0912.tedpermission.TedPermission;
import com.kakao.sdk.common.util.KakaoCustomTabsClient;
import com.kakao.sdk.share.ShareClient;
import com.kakao.sdk.share.WebSharerClient;
import com.kakao.sdk.template.model.FeedTemplate;
import com.kakao.sdk.user.UserApiClient;
import com.kakao.sdk.user.model.Gender;
import com.nhn.android.naverlogin.OAuthLogin;
import com.nhn.android.naverlogin.OAuthLoginHandler;
import com.univer.catchit.R;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.database.AppDatabase;
import com.univer.catchit.gps.GPSService;
import com.univer.catchit.listener.AdLoadListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.listener.TakePictureListener;
import com.univer.catchit.network.CallRetrofit;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.service.StepCounterForegroundService;
import com.univer.catchit.service.StepCounterJobService;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.FileUtil;
import com.univer.catchit.utils.InfoOfDeviceUtil;
import com.univer.catchit.utils.MoveUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;
import com.univer.catchit.view.dialog.CommonLoadingDialog;
import com.univer.catchit.view.dialog.DlgAlert;
import com.univer.catchit.view.dialog.DlgAlert2;
import com.univer.catchit.view.dialog.DlgAlertNetworkFail;
import com.univer.catchit.view.dialog.DlgAlertSelect;
import com.univer.catchit.view.dialog.DlgAlertSelect2;
import com.univer.catchit.view.dialog.DlgAlertSelect3;
import com.univer.catchit.view.dialog.DlgMarketingAlarm;
import com.univer.catchit.view.dialog.DlgPointObtain;
import com.univer.catchit.view.dialog.DlgPointObtainIng;
import com.univer.catchit.view.screen.buzzvil.activity.BuzzvilActivity;
import com.univer.catchit.view.screen.image.activity.ImageActivity;
import com.univer.catchit.view.screen.login.activity.LoginActivity;
import com.univer.catchit.view.screen.main.activity.MainActivity;
import com.univer.catchit.view.screen.onboarding.activity.OnBoardingActivity;
import com.univer.catchit.view.screen.payment.activity.WebViewActivity;
import com.univer.catchit.view.screen.splash.activity.SplashActivity;
import com.univer.catchit.view.screen.sub.activity.SubActivity;
import com.univer.catchit.view.screen.tutorial.activity.TutorialActivity;


import org.apache.commons.io.IOUtils;
import org.greenrobot.eventbus.EventBus;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;


/**
 * Created by wonderland on 16. 5. 17..
 */
public abstract class BaseActivity extends AppCompatActivity  implements CallRetrofit.NetworkCallback {

    public static ArrayList<Activity> activityList;
    public Handler uiHandler;
    public AppDatabase db; // 자식 액티비티들이 공통으로 사용
    public abstract void init(); /* 초기화 */
    public abstract void dataUpdate(); /* 데이터 업데이트 */
    public abstract void uiRefresh(); /* 화면 갱신 */
    public CallRetrofit callRetrofit;


    public Animation fadeInAnimation;
    public Animation fadeOutAnimation;
    private PendingIntent pendingIntent;
    public static AdView[] popupAdview;


    //------------>> SNS버튼 컨트롤
    public boolean isSnsButtonClick = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Force Dark 비활성화
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().getDecorView().setForceDarkAllowed(false);
        }
        loadBilling();
        setLoading(this);
        BaseApplication.setCurrentActivity(this);
        BaseApplication application = (BaseApplication) getApplication();

        callRetrofit = new CallRetrofit(this, this);
    // 싱글톤이므로 여기서 여러 번 호출해도 인스턴스는 하나만 생성됩니다.
        db = AppDatabase.getDatabase(getApplicationContext());
        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(metrics);
        DefineUtil.DESTINY = metrics.density;

        Display display = getWindowManager().getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);
        int width = size.x;
        int height = size.y;
        DefineUtil.PHONE_W = width;
        DefineUtil.PHONE_H = height;


        if(this instanceof SplashActivity){
            if(popupAdview == null){
                popupAdview = new AdView[2];
                for(int cnt=0; cnt< popupAdview.length; cnt++){
                    popupAdview[cnt] = ProjectManager.getGoogleAdMobBanner(getBaseContext(), 1);
                }
            }


        }


        uiHandler = new Handler();

        if (activityList == null)
            activityList = new ArrayList<Activity>();
        activityList.add(this);


        View view = getWindow().getDecorView();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (view != null) {
                if(this instanceof ImageActivity){

                }else{
                    view.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
                }


            }
        }




        if(DefineUtil.boldFont == null) DefineUtil.boldFont = ResourcesCompat.getFont(this, R.font.pretendard_bold);
        if(DefineUtil.mediumFont == null) DefineUtil.mediumFont = ResourcesCompat.getFont(this,R.font.pretendard_medium);
        if(DefineUtil.regularFont == null) DefineUtil.regularFont = ResourcesCompat.getFont(this,R.font.pretendard_regular);
        if(DefineUtil.semiboldFont == null) DefineUtil.semiboldFont = ResourcesCompat.getFont(this,R.font.pretendard_semibold);
        if(DefineUtil.extraboldFont ==null) DefineUtil.extraboldFont = ResourcesCompat.getFont(this,R.font.pretendard_extrabold);

        if(DefineUtil.lineseedsanskrthinFont ==null) DefineUtil.lineseedsanskrthinFont = ResourcesCompat.getFont(this,R.font.lineseedsansskr_thin);
        if(DefineUtil.lineseedsanskrregularFont ==null) DefineUtil.lineseedsanskrregularFont = ResourcesCompat.getFont(this,R.font.lineseedsansskr_regular);
        if(DefineUtil.lineseedsanskrboldFont ==null) DefineUtil.lineseedsanskrboldFont = ResourcesCompat.getFont(this,R.font.lineseedsansskr_bold);

        DefineUtil.IS_KOREA = true;
        String langCode = InfoOfDeviceUtil.getLanguageInfo(this);
        if(!TextUtil.isNull(langCode))langCode = langCode.toLowerCase();
        if(TextUtil.isNull(langCode) || !langCode.equals("ko")){
            DefineUtil.TIME_FORMAT = "a hh:mm";
            DefineUtil.TIME_FORMAT2 = "yyyy.MM.dd";
            DefineUtil.IS_KOREA = false;
        }


        fadeInAnimation = AnimationUtils.loadAnimation(this, R.anim.ani_fade_in);
        fadeOutAnimation= AnimationUtils.loadAnimation(this, R.anim.ani_fade_out);

        // ------------------------------------------------------------------------>>> NFC Adapter 가져오기
        //nfcAdapter = NfcAdapter.getDefaultAdapter(this);

        // ------------------------------------------------------------------------>>> PendingIntent 설정
        Intent intent = new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_MUTABLE);


        Debug.showDebug("------------------getCountryInfo>>"+ InfoOfDeviceUtil.getCountryInfo(this));
        Debug.showDebug("------------------getLanguageInfo>>"+ InfoOfDeviceUtil.getLanguageInfo(this));
        Debug.showDebug("------------------getDisplayCountryInfo>>"+ InfoOfDeviceUtil.getDisplayCountryInfo(this));

        new Thread(
                () -> {
                    // Initialize the Google Mobile Ads SDK on a background thread.
                    MobileAds.initialize(this, initializationStatus -> {});
                })
                .start();

        if (!(this instanceof SplashActivity)) {
            startGPSService();
        }
    }




    public void startBleService(NetworkData runInfo){
//        Intent serviceIntent = new Intent(this, BleService.class);
//        serviceIntent.putExtra(DefineUtil.INTENT_KEY.DATA, runInfo);
//        startService(serviceIntent);
    }
    public void endBleService(){
//        Intent serviceIntent = new Intent(this, BleService.class);
//        startService(serviceIntent);
    }

    public static void allActivityClose() {
        if (activityList == null) return;
        for (Activity activity : activityList) {
            if (activity != null) activity.finish();
        }

        if (activityList != null) {
            activityList.clear();
            activityList = null;
        }

    }


    public void kakaoLink(FeedTemplate feedTemplate) {
        showLoading();
        String TAG = "kakaoLink()";
        // 카카오톡으로 카카오링크 공유 가능
        ShareClient.getInstance().shareDefault(this, feedTemplate, null, (linkResult, error) -> {
            hideLoading();
            if (error != null) {
                Debug.showDebug("카카오링크 보내기 실패"+error.getMessage());
            } else if (linkResult != null) {
                startActivity(linkResult.getIntent());

                // 카카오링크 보내기에 성공했지만 아래 경고 메시지가 존재할 경우 일부 컨텐츠가 정상 동작하지 않을 수 있습니다.
                Debug.showDebug("Warning Msg:"+linkResult.getWarningMsg());
                Debug.showDebug("Argument Msg:"+linkResult.getArgumentMsg());
            }
            return null;
        });
    }
    public void webKakaoLink(FeedTemplate feedTemplate) {
        String TAG = "webKakaoLink()";

        // 카카오톡 미설치: 웹 공유 사용 권장
        // 웹 공유 예시 코드
        Uri sharerUrl = WebSharerClient.getInstance().makeDefaultUrl(feedTemplate);

        // CustomTabs으로 웹 브라우저 열기
        // 1. CustomTabs으로 Chrome 브라우저 열기
        try {
            KakaoCustomTabsClient.INSTANCE.openWithDefault(this, sharerUrl);
        } catch (UnsupportedOperationException e) {
            // Chrome 브라우저가 없을 때 예외처리
        }

        // 2. CustomTabs으로 디바이스 기본 브라우저 열기
        try {
            KakaoCustomTabsClient.INSTANCE.open(this, sharerUrl);
        } catch (ActivityNotFoundException e) {
            // 인터넷 브라우저가 없을 때 예외처리
        }
    }


    @Override
    protected void onStart() {
        super.onStart();


    }
    @Override
    protected void onPause() {
        super.onPause();
//        if (nfcAdapter != null) {
//            nfcAdapter.disableForegroundDispatch(this);
//        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (activityList != null && activityList.contains(this))
            activityList.remove(this);

    }

    @Override
    protected void onResume() {
        super.onResume();
        if (((BaseApplication) getApplication()).isReturnedForground()) {

        }
        handleDeepLink();
        checkProfile();
    }

    private void checkProfile(){
        if(ProjectManager.isLogin() && !(this instanceof SplashActivity)){
            NetworkData params = new NetworkData();
            params.func_type = "select";
            callRetrofit.profile(NetworkConstant.PROFILE_SELECT_, params);
        }
    }


    public void scheduleJob() {
        ComponentName componentName = new ComponentName(this, StepCounterJobService.class);
        JobInfo jobInfo = new JobInfo.Builder(MainActivity.JOB_ID, componentName)
                .setRequiresCharging(false)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPersisted(true)
                .setPeriodic(15 * 60 * 1000)  // 15분 주기로 실행
                .build();

        JobScheduler jobScheduler = (JobScheduler) getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if (jobScheduler != null) {
            jobScheduler.schedule(jobInfo);
        }
    }

    public void stopJob(){
        JobScheduler jobScheduler = (JobScheduler) getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if (jobScheduler != null) {
            jobScheduler.cancel(MainActivity.JOB_ID);
        }
    }

    public void stopPedometerService(){
        Intent serviceIntent = new Intent(this, StepCounterForegroundService.class);
        stopService(serviceIntent);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if(requestCode == 100 && resultCode == RESULT_OK){
            cameraResult();
        }
        else if(requestCode == 300 && resultCode == RESULT_OK && data != null &&
                data.getData() != null){
            albumResult(data);
        }else  if (requestCode == 10000) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            handleSignInResult(task);
        }
        super.onActivityResult(requestCode, resultCode, data);

    }


    public void goSplash(){
        Intent intent = new Intent(this, SplashActivity.class);
        MoveUtil.moveActivity(this, intent, -1, -1, true, false,-1);
    }
    public void goLoginAct(int type){
        Intent intent = new Intent(this, LoginActivity.class);
        intent.putExtra(DefineUtil.INTENT_KEY.LOGIN_TYPE, type);
        MoveUtil.moveActivity(this, intent, -1, -1, false, false,-1);
    }
    public void goLoginAct(int type, NetworkData data){
        Intent intent = new Intent(this, LoginActivity.class);
        intent.putExtra(DefineUtil.INTENT_KEY.LOGIN_TYPE, type);
        intent.putExtra(DefineUtil.INTENT_KEY.DATA, data);
        MoveUtil.moveActivity(this, intent, -1, -1, false, false,-1);
    }
    public void goMain(){
        Intent intent = new Intent(this, MainActivity.class);
        MoveUtil.moveActivity(this, intent, -1, -1, true, false,-1);
    }

    public void goMain(NetworkData data){
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(DefineUtil.INTENT_KEY.DATA, data);
        MoveUtil.moveActivity(this, intent, -1, -1, true, false,-1);
    }

    public void goMain(int type, NetworkData data, boolean isFinish){
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(DefineUtil.INTENT_KEY.MAIN_TYPE, type);
        intent.putExtra(DefineUtil.INTENT_KEY.DATA, data);
        MoveUtil.moveActivity(this, intent, -1, -1, isFinish, false,-1);
    }


    public void goTutorialAct(){
                Intent intent = new Intent(this, TutorialActivity.class);
        MoveUtil.moveActivity(this, intent, -1, -1, true, false,-1);
    }

    public void goOnBoardingAct(){
        Intent intent = new Intent(this, OnBoardingActivity.class);
        MoveUtil.moveActivity(this, intent, -1, -1, true, false,-1);
    }

    public void goSubTypeAct(int type, NetworkData data, boolean isFinish) {
        Intent intent = new Intent(this, SubActivity.class);
        intent.putExtra(DefineUtil.INTENT_KEY.SUB_TYPE, type);
        intent.putExtra(DefineUtil.INTENT_KEY.DATA, data);
        MoveUtil.moveActivity(this, intent, -1, -1, isFinish, false,-1);
    }

    public void goImage(NetworkData data){
        Intent intent = new Intent(this, ImageActivity.class);
        intent.putExtra(DefineUtil.INTENT_KEY.DATA, data);
        MoveUtil.moveActivity(this, intent, -1, -1, false, false,-1);
    }

    public void goBuzzvilAct(){
        Intent intent = new Intent(this, BuzzvilActivity.class);
        MoveUtil.moveActivity(this, intent, -1, -1, false, false,-1);
    }



    /************
     * keyboard
     ************/
    private InputMethodManager inputManager;

    public void showKeyboard(final EditText editText) {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                editText.setFocusableInTouchMode(true);
                editText.requestFocus();
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.showSoftInput(editText, InputMethodManager.SHOW_FORCED);
            }
        }, 300);

    }

    public void hiddenKeyboard() {
        if (inputManager == null)
            inputManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (inputManager.isActive()) {
            inputManager.hideSoftInputFromWindow(getWindow().getDecorView().getRootView().getWindowToken(), 0);
        }
        inputManager.hideSoftInputFromWindow(getWindow().getDecorView().getRootView().getWindowToken(), 0);
    }

    public void hiddenKeyboard(EditText view) {
        if (inputManager == null)
            inputManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (inputManager.isActive()) {
            inputManager.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }


    /************
     * dialog
     ************/
    private CommonLoadingDialog loading;
    public void setLoading(Activity a) {
        loading = new CommonLoadingDialog(a, true);
    }
    public void setLoading(Activity a, boolean isTransBG) {
        loading = new CommonLoadingDialog(a, isTransBG);
    }
    public void showLoading() {
        try {
            if (loading == null || loading.isShowing())
                return;
            loading.show();
        } catch (Exception e) {
        }
    }

    public void hideLoading() {
        try {
            if (loading == null)
                return;
            loading.dismiss();
        } catch (Exception e) {
        }
    }


    public void switchContent(Fragment fragment, int contentId, boolean isHistory, boolean isAni) {
        if (isFinishing()) return;

        try {
            FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
            if (isHistory)
                ft.addToBackStack(null);
            if (isAni) {
//            ft.setCustomAnimations(R.anim.left, R.anim.left2, R.anim.right2, R.anim.right);
            }
            ft.replace(contentId, fragment).commit();
        }catch (Exception err){};

    }
    /**
     * @param frag
     * @param dlgIdx
     */
    public void dialogShow(Fragment frag, String dlgIdx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            if (isDestroyed()) return;
        }
        if (isFinishing()) return;
        try {
            FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
            DialogFragment prev = (DialogFragment) getSupportFragmentManager().findFragmentByTag(dlgIdx);
            if (prev != null) {
                ft.remove(prev);
            }
//        ft.setCustomAnimations(R.anim.slide_up_ani,R.anim.slide_down_ani);
            ft.addToBackStack(null);
            ((DialogFragment) frag).show(ft, dlgIdx);
        }catch (Exception err){};

    }



    private void handleDeepLink() {
        if((this instanceof SplashActivity))return;
        FirebaseDynamicLinks.getInstance().getDynamicLink(getIntent()).addOnSuccessListener(this, new OnSuccessListener<PendingDynamicLinkData>() {
            @Override
            public void onSuccess(PendingDynamicLinkData pendingDynamicLinkData) {
                //https://frogstock.com/share?code=USER_LEADING@43@2023-04-03_18_50_15
                try {
                    if (pendingDynamicLinkData == null)return;
                    Uri deepLink = pendingDynamicLinkData.getLink();
                    Debug.showDebug("deepLink: " + deepLink);
                    if(deepLink==null) return;
                    String code = deepLink.getQueryParameter("code");
                    if(!TextUtil.isNull(code)){
                        String[] valArr = code.split("@");
                        if(valArr.length>0){
                            String action = valArr[0];
                            if(action.equals("USER")){
                                Debug.showDebug(">>>>>>> deeplink >>>>> USER");
                                String recommUserId = valArr[1];
                                if(!TextUtil.isNull(recommUserId)){
                                    Debug.showDebug(">>>>>>> deeplink >>>>> "+ recommUserId);
                                    PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.RECOMMAND_USER_ID, recommUserId);
                                }
                            }
                        }
                    }

                }catch (Exception err){

                }


            }
        }).addOnFailureListener(this, new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
            }
        });
    }


    public void showAlert(DialogListener callback, String btnMessage, String title, String message, boolean isCancel){
        DlgAlert dlgAlert = new DlgAlert();
        dlgAlert.setDialogSetting(callback,title,message,btnMessage,null,isCancel);
        dialogShow(dlgAlert,"DLG_ALERT");
    }
    public void showAlert(DialogListener callback, String btnMessage, String title, String message,String porintMessage, boolean isCancel){
        DlgAlert dlgAlert = new DlgAlert();
        dlgAlert.setDialogSetting(callback,title,message,btnMessage,porintMessage,isCancel);
        dialogShow(dlgAlert,"DLG_ALERT");
    }
    public void showAlert2(DialogListener callback, String btnMessage, String message, boolean isCancel){
        DlgAlert2 dlgAlert = new DlgAlert2();
        dlgAlert.setDialogSetting(callback,message,btnMessage,isCancel);
        dialogShow(dlgAlert,"DLG_ALERT2");
    }

    public void showAlertSelect(DialogListener callback, String btnMessageCancel, String btnMessageOk, String title, String message, String pointMessage){
        DlgAlertSelect dlgAlertSelect = new DlgAlertSelect();
        dlgAlertSelect.setDialogSetting(callback,btnMessageCancel,btnMessageOk,title,message,pointMessage);
        dialogShow(dlgAlertSelect,"DLG_ALERT_SELECT");
    }
    public void showAlertSelect2(DialogListener callback, String btnMessageCancel, String btnMessageOk, String title, String message, String pointMessage){
        DlgAlertSelect2 dlgAlertSelect = new DlgAlertSelect2();
        dlgAlertSelect.setDialogSetting(callback,btnMessageCancel,btnMessageOk,title,message,pointMessage);
        dialogShow(dlgAlertSelect,"DLG_ALERT_SELECT2");
    }

    public void showAlertSelect3(DialogListener callback, String btnMessageCancel, String btnMessageOk, String title, String message, String pointMessage){
        DlgAlertSelect3 dlgAlertSelect = new DlgAlertSelect3();
        dlgAlertSelect.setDialogSetting(callback,btnMessageCancel,btnMessageOk,title,message,pointMessage);
        dialogShow(dlgAlertSelect,"DLG_ALERT_SELECT2");
    }






    AlertDialog.Builder builder = null;
    AlertDialog dialog = null;

    /**
     * 기본 팝업 노출
     *
     * @param title
     * @param message
     * @param okMessage
     * @param cancelMessage
     * @param isOk
     * @param isCancle
     * @param listener
     */
    public void showBasicDialog(String title,
                                String message,
                                String okMessage,
                                String cancelMessage,
                                boolean isOk,
                                boolean isCancle,
                                final DialogListener listener) {


        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCancelable(false);

        if (!TextUtil.isNull(title)) {
            builder.setTitle(title);
        }
        builder.setMessage(message);
        if (isOk) {
            builder.setPositiveButton(okMessage, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                    if (listener != null) {
                        DlgData data = new DlgData();
                        data.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                        listener.onSendDlgData(data);
                    }
                }
            });
        }
        if (isCancle) {
            builder.setNegativeButton(cancelMessage, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                    if (listener != null) {
                        DlgData data = new DlgData();
                        data.dlgBtnType = DlgData.DLG_SELECT.CANCEL;
                        listener.onSendDlgData(data);
                    }
                }
            });
        }

        dialog = builder.create();
        dialog.show();
    }

    public void goPgWeb(NetworkData data){
        Intent intent = new Intent(this, WebViewActivity.class);
        intent.putExtra(DefineUtil.INTENT_KEY.DATA, data);
        MoveUtil.moveActivity(this, intent, -1, -1, false, false,-1);
    }

    /**
     * 날짜 선택 팝업 띄우기
     * @param callback
     */
    public void showDatePickerDialog(final DialogListener callback,Calendar initCal) {
        Calendar cal = null;
        if(initCal ==null){
            cal = Calendar.getInstance();
            cal.add(Calendar.DATE, -1);
        }else{
            cal = initCal;
        }
        final DatePickerDialog dialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker datePicker, int year, int monthOfYear, int dayOfMonth) {
                DlgData dlgData = new DlgData();
                Calendar c = Calendar.getInstance();
                c.set(Calendar.YEAR, year);
                c.set(Calendar.MONTH, monthOfYear);
                c.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                Date birthDate = c.getTime();
                SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
                dlgData.dlgDate = df.format(birthDate);

                if (callback != null) callback.onSendDlgData(dlgData);

            }
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));

        dialog.show();
    }

    @Override
    public void onNetworkStart(int networkCode) {
        if(networkCode!=NetworkConstant.PROFILE_SELECT_){
            showLoading();
        }

    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        hideLoading();
        if(networkCode == NetworkConstant.SNS_LOGIN){
            isSnsButtonClick = false;
            NetworkData userInfo = resultData.data;
            if(!TextUtil.isNull(userInfo.state) && userInfo.state.equals("blacklist")) {
                String reason = (!TextUtil.isNull(userInfo.blacklist_resaon) && userInfo.blacklist_resaon.equals("기타 (메모 기록)")) ? userInfo.memo : userInfo.blacklist_resaon;
                showAlert(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.MOBILE_CHANGE_COMPLETE));
                    }
                },"확인","계정 제한",reason+" 사유로 해당 계정은 이용 제한 조치 상태입니다. 관련 문의 사항의 경우 고객센터로 문의하시기 바랍니다.","고객센터",true);

            }else{
                if(isKakaoLogin) isKakaoLogin =false;
                if(isNaverLogin) isNaverLogin = false;
                if(isGoogleLogin) isGoogleLogin = false;
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.LOGIN_COMPLETE));
                PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.AUTO_LOGIN,true);
                ProjectManager.saveNetworkUserInfo(resultData);
                goMain();
            }


        }
        else if(networkCode == NetworkConstant.SNS_JOIN){
            isSnsButtonClick = false;
            ProjectManager.saveNetworkUserInfo(resultData);
            NetworkData userInfo = ProjectManager.getUserInfo();
            if(userInfo.join_type.equals("naver"))PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.LAST_LOGIN_TITLE,"네이버");
            if(userInfo.join_type.equals("kakao"))PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.LAST_LOGIN_TITLE,"카카오");
            if(userInfo.join_type.equals("google"))PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.LAST_LOGIN_TITLE,"구글");
            showMarketingAlarm();
        }
        else if(networkCode == NetworkConstant.PROFILE_SELECT_){
            NetworkData userInfo = resultData.data;
            if(!TextUtil.isNull(userInfo.state)
                    && userInfo.state.equals("blacklist")
                    && ProjectManager.isLogin()) {
                stopJob();
                stopPedometerService();
                ProjectManager.removeUserInfo();
                BaseActivity.allActivityClose();
                goLoginAct(DefineUtil.LOGIN_TYPE.LOGIN);
            }
        }
        else if(networkCode == NetworkConstant.PROFILE_INAPP_PAYMENT_AOS){
            Debug.showDebug("---------------------->>PROFILE_INAPP_PAYMENT_AOS");
            ProjectManager.saveNetworkUserInfo(resultData);
            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.STORE_PAYMENT_SUCCESS));
            showAlert2(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            }, "확인", resultData.error_message, false);
        }
    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
       hideLoading();
       if(networkCode == NetworkConstant.SNS_LOGIN){
           if(resultData.result_code == NetworkConstant.ResultCode.RESULT_NOT_EXSIT_USER){
               if(isNaverLogin){
                   try {
                       if(TimeUtil.isUnder14(naverData.birth_date,"yyyyMMdd")){
                           isSnsButtonClick = false;
                           //14세 미만 팝업
                           showAlertSelect3(new DialogListener() {
                               @Override
                               public void onSendDlgData(DlgData dlgData) {
                                   if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){

                                   }else if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                                       goSubTypeAct(DefineUtil.SUB_TYPE.WEBVIEW_MOBILE_AUTH, null,false);
                                   }
                               }
                           },"처음으로 돌아가기","보호자 인증하기","만 14세 미만이신가요?","만 14세 미만은 보호자 인증이 필요합니다.",null);
                       }else{
                           naverData.func_type = "join";
                           naverData.child_yn = "n";
                           naverData.birth_date = naverData.birth_date.substring(2);
                           callRetrofit.sns(NetworkConstant.SNS_JOIN, naverData);
                       }
                   }catch (Exception err){

                   }

               }
               if(isKakaoLogin){
                   try {
                       if(TimeUtil.isUnder14(snsKakaoData.birth_date,"yyyyMMdd")){
                           isSnsButtonClick = false;
                           //14세 미만 팝업
                           showAlertSelect3(new DialogListener() {
                               @Override
                               public void onSendDlgData(DlgData dlgData) {
                                   if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){

                                   }else if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                                       goSubTypeAct(DefineUtil.SUB_TYPE.WEBVIEW_MOBILE_AUTH, null,false);
                                   }
                               }
                           },"처음으로 돌아가기","보호자 인증하기","만 14세 미만이신가요?","만 14세 미만은 보호자 인증이 필요합니다.",null);
                       }else{
                           snsKakaoData.func_type = "join";
                           snsKakaoData.child_yn = "n";
                           snsKakaoData.birth_date = snsKakaoData.birth_date.substring(2);
                           callRetrofit.sns(NetworkConstant.SNS_JOIN, snsKakaoData);
                       }
                   }catch (Exception err){

                   }

               }
               if(isGoogleLogin){
                   isSnsButtonClick = false;
                   goLoginAct(DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_AUTH_REQUEST, googleData);
               }
           }
       }else if(networkCode == NetworkConstant.SNS_JOIN){
           isSnsButtonClick = false;
           showAlert2(new DialogListener() {
               @Override
               public void onSendDlgData(DlgData dlgData) {

               }
           },"닫기",resultData.error_message,false);
       }
        else if(networkCode == NetworkConstant.PROFILE_INAPP_PAYMENT_AOS){
            showAlert2(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            }, "확인", resultData.error_message, false);
        }
    }


    public void hideSystemUI() {
        // Enables regular immersive mode.
        // For "lean back" mode, remove SYSTEM_UI_FLAG_IMMERSIVE.
        // Or for "sticky immersive," replace it with SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        View decorView = getWindow().getDecorView();
        decorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE
                        // Set the content to appear under the system bars so that the
                        // content doesn't resize when the system bars hide and show.
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        // Hide the nav bar and status bar
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN);
    }

    // Shows the system bars by removing all the flags
    // except for the ones that make the content appear under the system bars.
    public void showSystemUI() {
        View decorView = getWindow().getDecorView();
        decorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
    }

    public void updateStatusBarColor(String color){// Color must be in hexadecimal fromat
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.parseColor(color));
            int uiOption = getWindow().getDecorView().getSystemUiVisibility();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ) {
                if(color.equals("#ffffff") || color.equals("#f8f8f8") || color.equals("#f3f4f6")
                        || color.equals("#F3F4F6") || color.equals("#F2FAFD") || color.equals("#FF0000") || color.equals("#FFEFEF") ) uiOption |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                else  uiOption &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            }
            window.getDecorView().setSystemUiVisibility(uiOption);

        }
    }
    public void showListDialog(final DialogListener callback, String[] arr) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setItems(arr, new DialogInterface.OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int which) {
                DlgData dlgData = new DlgData();
                dlgData.dlgPos = which;
                if (callback != null) callback.onSendDlgData(dlgData);
                dialog.dismiss();
            }

        });
        builder.show();
    }

    private TakePictureListener takePickerListener;

    public void setTakePictureListener(TakePictureListener listener) {
        this.takePickerListener = listener;
    }

    public void cameraResult(){
        Bitmap photo = BitmapFactory.decodeFile(photoFile.getAbsolutePath());

        ExifInterface exif = null;
        try {
            exif = new ExifInterface(photoFile.getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
        }
        int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_UNDEFINED);
        photo = rotateBitmap(photo, orientation);

        // 압축시킨다. 해상도 낮춰서
        OutputStream os;
        try {
            os = new FileOutputStream(photoFile);
            photo.compress(Bitmap.CompressFormat.JPEG, 50, os);
            os.flush();
            os.close();
        } catch (Exception e) {
        }

        photo = BitmapFactory.decodeFile(photoFile.getAbsolutePath());
        takePickerListener.takePicture(photo, photoFile.getAbsolutePath());
    }

    private File photoFile;
    public void camera(){
        TedPermission.with(this)
                .setPermissionListener(new PermissionListener(
                ) {
                    @Override
                    public void onPermissionGranted() {
                        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        if(i.resolveActivity(BaseActivity.this.getPackageManager())  != null  ){
                            // 사진의 파일명을 만들기
                            String fileName = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
                            photoFile = FileUtil.getPhotoFile(BaseActivity.this , fileName );

                            Uri fileProvider = FileProvider.getUriForFile(BaseActivity.this,
                                    "com.univer.catchit.fileprovider", photoFile);
                            i.putExtra(MediaStore.EXTRA_OUTPUT, fileProvider);
                            startActivityForResult(i, 100);
                        }
                    }

                    @Override
                    public void onPermissionDenied(List<String> deniedPermissions) {

                    }
                })
                .setDeniedMessage("접근권한 미동의 시 일부 기능이 작동하지 않을 수 있습니다.")
                .setPermissions(Manifest.permission.CAMERA)
                .check();
    }

    public void albumResult(Intent data){
        Uri albumUri = data.getData( );
        String fileName = getFileName( albumUri );
        try {

            ParcelFileDescriptor parcelFileDescriptor = getContentResolver( ).openFileDescriptor( albumUri, "r" );
            if ( parcelFileDescriptor == null ) return;
            FileInputStream inputStream = new FileInputStream( parcelFileDescriptor.getFileDescriptor( ) );
            photoFile = new File( this.getCacheDir( ), fileName );
            FileOutputStream outputStream = new FileOutputStream( photoFile );
            IOUtils.copy( inputStream, outputStream );


            // 압축시킨다. 해상도 낮춰서
            Bitmap photo = BitmapFactory.decodeFile(photoFile.getAbsolutePath());
            OutputStream os;
            try {
                os = new FileOutputStream(photoFile);
                photo.compress(Bitmap.CompressFormat.JPEG, 60, os);
                os.flush();
                os.close();
            } catch (Exception e) {
            }
            takePickerListener.takePicture(photo, photoFile.getAbsolutePath());
        } catch ( Exception e ) {
            e.printStackTrace( );
        }
    }



    public void album(){
        if(Build.VERSION.SDK_INT >= 33){
            TedPermission.with(this)
                    .setPermissionListener(new PermissionListener(
                    ) {
                        @Override
                        public void onPermissionGranted() {
                            displayFileChoose();
                        }
                        @Override
                        public void onPermissionDenied(List<String> deniedPermissions) {

                        }
                    })
                    .setDeniedMessage("접근권한 미동의 시 일부 기능이 작동하지 않을 수 있습니다.")
                    .setPermissions(Manifest.permission.READ_MEDIA_IMAGES)
                    .check();
        }else{
            TedPermission.with(this)
                    .setPermissionListener(new PermissionListener(
                    ) {
                        @Override
                        public void onPermissionGranted() {
                            displayFileChoose();
                        }
                        @Override
                        public void onPermissionDenied(List<String> deniedPermissions) {

                        }
                    })
                    .setDeniedMessage("접근권한 미동의 시 일부 기능이 작동하지 않을 수 있습니다.")
                    .setPermissions(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    .check();
        }

    }

    public void displayFileChoose() {
        Intent i = new Intent();
        i.setType("image/*");
        i.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(i, "SELECT IMAGE"), 300);
    }

    public Bitmap rotateBitmap(Bitmap bitmap, int orientation) {

        Matrix matrix = new Matrix();
        switch (orientation) {
            case ExifInterface.ORIENTATION_NORMAL:
                return bitmap;
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                matrix.setScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                matrix.setRotate(180);
                break;
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                matrix.setRotate(180);
                matrix.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_TRANSPOSE:
                matrix.setRotate(90);
                matrix.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_ROTATE_90:
                matrix.setRotate(90);
                break;
            case ExifInterface.ORIENTATION_TRANSVERSE:
                matrix.setRotate(-90);
                matrix.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                matrix.setRotate(-90);
                break;
            default:
                return bitmap;
        }
        try {
            Bitmap bmRotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            bitmap.recycle();
            return bmRotated;
        }
        catch (OutOfMemoryError e) {
            e.printStackTrace();
            return null;
        }
    }

    //앨범에서 선택한 사진이름 가져오기
    public String getFileName( Uri uri ) {
        Cursor cursor = getContentResolver( ).query( uri, null, null, null, null );
        try {
            if ( cursor == null ) return null;
            cursor.moveToFirst( );
            @SuppressLint("Range") String fileName = cursor.getString( cursor.getColumnIndex( OpenableColumns.DISPLAY_NAME ) );
            cursor.close( );
            return fileName;

        } catch ( Exception e ) {
            e.printStackTrace( );
            cursor.close( );
            return null;
        }
    }


    //---> 카카오로그인
    public NetworkData snsKakaoData;
    public boolean isKakaoLogin = false;
    public void kakaoLogin(){
        isSnsButtonClick = true;
        if(UserApiClient.getInstance().isKakaoTalkLoginAvailable(BaseActivity.this)){
            login();
        }
        else{
            accountLogin();
        }
    }
    public void login(){
        UserApiClient.getInstance().loginWithKakaoTalk(BaseActivity.this,(oAuthToken, error) -> {
            if (error != null) {
                isSnsButtonClick = false;
                if(callRetrofit!=null){
                    NetworkData params = new NetworkData();
                    params.func_type = "log_save";
                    params.log_comment = "카카오 login() 함수 실패 :"+error.getMessage();
                    callRetrofit.profile(NetworkConstant.PROFILE_LOG_SAVE, params);
                }
            } else if (oAuthToken != null) {
                getUserInfo();
            }
            return null;
        });
    }
    public void accountLogin(){
        UserApiClient.getInstance().loginWithKakaoAccount(BaseActivity.this,(oAuthToken, error) -> {
            if (error != null) {
                isSnsButtonClick = false;
                if(callRetrofit!=null){
                    NetworkData params = new NetworkData();
                    params.func_type = "log_save";
                    params.log_comment = "카카오 accountLogin() 함수 실패 :"+error.getMessage();
                    callRetrofit.profile(NetworkConstant.PROFILE_LOG_SAVE, params);
                }
            } else if (oAuthToken != null) {
                getUserInfo();
            }
            return null;
        });
    }
    public void getUserInfo(){
        UserApiClient.getInstance().me((user, meError) -> {
            boolean isError = false;
            if (meError != null) {
                isError = true;
                if(callRetrofit!=null){
                    NetworkData params = new NetworkData();
                    params.func_type = "log_save";
                    params.log_comment = "카카오 getUserInfo() 함수 사용자 정보 요청 실패1 :"+meError.getMessage();
                    callRetrofit.profile(NetworkConstant.PROFILE_LOG_SAVE, params);
                }
            } else {
                if(user.getKakaoAccount() == null){
                    isError = true;
                    if(callRetrofit!=null){
                        NetworkData params = new NetworkData();
                        params.func_type = "log_save";
                        params.log_comment = "카카오 getUserInfo() 함수 사용자 정보 요청 실패2 :"+user.toString();
                        callRetrofit.profile(NetworkConstant.PROFILE_LOG_SAVE, params);
                    }
                }else{
                    String mobile = "";
                    String snsId = "";
                    String email = "";
                    String birthDate = "";
                    String name = "";

                    isKakaoLogin        = true;
                    snsId               = ""+user.getId();

                    if(user.getKakaoAccount()!=null){
                        birthDate   = user.getKakaoAccount().getBirthyear()+user.getKakaoAccount().getBirthday();
                        mobile      = user.getKakaoAccount().getPhoneNumber();
                        if(!TextUtil.isNull(mobile)){
                            mobile = mobile.replace("+82", "0").replace(" ","").trim();
                        }
                        email       = user.getKakaoAccount().getEmail();
                        name        = user.getKakaoAccount().getName();
                    }
                    Debug.showDebug(">>> snsId >>> "+snsId);
                    Debug.showDebug(">>> email >>> "+email);
                    Debug.showDebug(">>> name >>> "+name);
                    Debug.showDebug(">>> mobile >>> "+mobile);
                    Debug.showDebug(">>> birthDate >>> "+birthDate);

                    snsKakaoData = new NetworkData();
                    snsKakaoData.sns_id = snsId;
                    snsKakaoData.func_type = "login";
                    snsKakaoData.join_type = "kakao";
                    snsKakaoData.mobile = mobile;
                    snsKakaoData.email = email;
                    snsKakaoData.name = name;
                    snsKakaoData.birth_date = birthDate;
                    callRetrofit.sns(NetworkConstant.SNS_LOGIN, snsKakaoData);
                }
            }
            if(isError){
                isSnsButtonClick = false;
            }
            return null;
        });
    }


    /// --- 네이버 로그인 관련 작업
    /**
     * client 정보를 넣어준다.
     */
    private static String OAUTH_CLIENT_ID = "AGatyl7j9g9iakNmuibr";
    private static String OAUTH_CLIENT_SECRET = "0xNzxYdhHd";
    private static String OAUTH_CLIENT_NAME = "네이버 아이디로 로그인";
    private static Context mContext;
    public boolean isNaverLogin = false;
    private static OAuthLogin mOAuthLoginInstance;
    public NetworkData naverData;

    public void naverLogin(){
        isSnsButtonClick = true;
        mContext = this;
        mOAuthLoginInstance = OAuthLogin.getInstance();
        mOAuthLoginInstance.showDevelopersLog(true);
        mOAuthLoginInstance.init(this, OAUTH_CLIENT_ID, OAUTH_CLIENT_SECRET, OAUTH_CLIENT_NAME);
        mOAuthLoginInstance.startOauthLoginActivity(BaseActivity.this, mOAuthLoginHandler);
    }

    /**
     * startOAuthLoginActivity() 호출시 인자로 넘기거나, OAuthLoginButton 에 등록해주면 인증이 종료되는 걸 알 수 있다.
     */
    private OAuthLoginHandler mOAuthLoginHandler = new OAuthLoginHandler() {
        @Override
        public void run(boolean success) {
            if (success) {
                String accessToken = mOAuthLoginInstance.getAccessToken(mContext);
                String refreshToken = mOAuthLoginInstance.getRefreshToken(mContext);
                long expiresAt = mOAuthLoginInstance.getExpiresAt(mContext);
                String tokenType = mOAuthLoginInstance.getTokenType(mContext);

                Debug.showDebug("accessToken : "+accessToken);
                Debug.showDebug("refreshToken : "+refreshToken);
                Debug.showDebug("String.valueOf(expiresAt) : "+String.valueOf(expiresAt));
                Debug.showDebug("tokenType : "+tokenType);
                Debug.showDebug("mOAuthLoginInstance.getState(mContext).toString() : "+mOAuthLoginInstance.getState(mContext).toString());
                new RequestApiTask().execute();
            } else {
                isSnsButtonClick = false;
                // 네이버 로그인 연동을 실패하거나 아무런 액션 없이 BACK했을 경우
                String errorCode = mOAuthLoginInstance.getLastErrorCode(mContext).getCode();
                String errorDesc = mOAuthLoginInstance.getLastErrorDesc(mContext);
                Debug.showDebug("errorCode:" + errorCode + ", errorDesc:" + errorDesc);
            }
        }

    };

    private class RequestApiTask extends AsyncTask<Void, Void, String> {
        @Override
        protected void onPreExecute() {

        }

        @Override
        protected String doInBackground(Void... params) {
            String url = "https://openapi.naver.com/v1/nid/me";
            String at = mOAuthLoginInstance.getAccessToken(mContext);
            return mOAuthLoginInstance.requestApi(mContext, at, url);
        }

        protected void onPostExecute(String content) {
            if(!TextUtil.isNull(content)){
                Gson gson = new Gson();
                NetworkJson networkJson = gson.fromJson(content, NetworkJson.class);
                naverData = networkJson.response;
                if(naverData!=null){
                    isNaverLogin = true;
                    naverData.sns_id = naverData.id;
                    naverData.func_type    = "login";
                    naverData.join_type    = "naver";
                    naverData.birth_date =  naverData.birthyear + naverData.birthday.replace("-","");
                    callRetrofit.sns(NetworkConstant.SNS_LOGIN, naverData);
                }
            }else{
                isSnsButtonClick = false;
            }
        }
    }



    // gps
    public void startGPSService() {
        try {
            Intent intent = new Intent(this, GPSService.class);
            intent.setAction(GPSService.GPS_START_ACTION);
            startService(intent);
        }catch (Exception err){};

    }

    public void stopGPSService() {
        try {
            Intent intent = new Intent(this, GPSService.class);
            intent.setAction(GPSService.GPS_STOP_ACTION);
            startService(intent);
        }catch (Exception err){}
    }
    // -->
    private final int GPS_ENABLE_REQUEST_CODE = 2001;
    private final long UPDATE_INTERVAL_MS = 1000 * 60;
    private final long FASTEST_UPDATE_INTERVAL_MS = 1000 * 30; // 30초 단위로 화면 갱신
    private LocationRequest locationRequest;

    public void checkLocationSetting() {
        locationRequest = LocationRequest.create();
        locationRequest.setInterval(UPDATE_INTERVAL_MS);
        locationRequest.setFastestInterval(FASTEST_UPDATE_INTERVAL_MS);
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder().addLocationRequest(locationRequest);
        SettingsClient settingsClient = LocationServices.getSettingsClient(this);
        settingsClient.checkLocationSettings(builder.build())
                .addOnSuccessListener(this, locationSettingsResponse -> {
                    startGPSService();
                })
                .addOnFailureListener(BaseActivity.this, e -> {
                    int statusCode = ((ApiException) e).getStatusCode();
                    switch (statusCode) {
                        case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:
                            try {
                                ResolvableApiException rae = (ResolvableApiException) e;
                                rae.startResolutionForResult(BaseActivity.this, GPS_ENABLE_REQUEST_CODE);
                            } catch (IntentSender.SendIntentException sie) {
                                Debug.showDebug(sie.getLocalizedMessage());
                            }
                            break;
                        case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                            Debug.showDebug("Fix in Settings.");
                    }

                });
    }

    public void locationCheck(){
        TedPermission.with(this)
                .setPermissionListener(new PermissionListener(
                ) {
                    @Override
                    public void onPermissionGranted() {
                        checkLocationSetting();
                    }
                    @Override
                    public void onPermissionDenied(List<String> deniedPermissions) {
                    }
                })
                .setDeniedMessage("접근권한 미동의 시 일부 기능이 작동하지 않을 수 있습니다.")
                .setPermissions(Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION)
                .check();
    }

    //

//    @Override
//    protected void onNewIntent(Intent intent) {
//        super.onNewIntent(intent);
//        Debug.showDebug("--------------------------------------------- Read NFC Tag");
//        // NFC 태그 읽기 작업 수행
//        String nfcText = readNfcTag(intent);
//        if (!TextUtil.isNull(nfcText)) {
//            //승차 처리 진행
//            NetworkData params = new NetworkData();
//            params.func_type = "boarding";
//            params.car_tag = nfcText;
//            callRetrofit.run(NetworkConstant.RUN_BOARDING, params);
//        }
//    }
    // NFC 태그 읽기 메서드
    private String readNfcTag(Intent intent) {
        Debug.showDebug("-------------------------------->1 : "+intent.getAction());
        if (NfcAdapter.ACTION_NDEF_DISCOVERED.equals(intent.getAction())) {
            Debug.showDebug("-------------------------------->2");
            Ndef ndef = Ndef.get((Tag)intent.getParcelableExtra(NfcAdapter.EXTRA_TAG));
            if (ndef != null) {
                Debug.showDebug("-------------------------------->3");
                try {
                    ndef.connect();
                    NdefMessage ndefMessage = ndef.getNdefMessage();
                    NdefRecord[] records = ndefMessage.getRecords();
                    if (records != null && records.length > 0) {
                        Debug.showDebug("-------------------------------->4");
                        NdefRecord record = records[0];
                        String payload = new String(record.getPayload(), StandardCharsets.UTF_8);
                        if(payload.contains("TABARA")){
                            int startIndex = payload.indexOf("TABARA");
                            Debug.showDebug("-------------------------------->5"+startIndex);
                            Debug.showDebug("-------------------------------->6"+payload.substring(startIndex));
                            payload = payload.substring(startIndex);
                        }
                        return payload;
                    }
                } catch (IOException | FormatException e) {
                    Debug.showDebug("-------------------------------->"+e.toString());
                } finally {
                    try {
                        ndef.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        return null;
    }


    private void showMarketingAlarm(){
        DlgMarketingAlarm dlgMarketingAlarm = new DlgMarketingAlarm();
        dlgMarketingAlarm.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData) {
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.JOIN_COMPLETE));
                if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                    NetworkData info = new NetworkData();
                    info.func_type = "update";
                    info.marketing_agree_yn = "y";
                    callRetrofit.profile(NetworkConstant.PROFILE_UPDATE,info);
                }
                else if(dlgData !=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                    NetworkData info = new NetworkData();
                    info.func_type = "update";
                    info.marketing_agree_yn = "n";
                    callRetrofit.profile(NetworkConstant.PROFILE_UPDATE,info);
                }
                goTutorialAct();
            }
        });
        dialogShow(dlgMarketingAlarm,"DLG_MARKETING_ALARM");
    }



    /// 구글 로그인
    GoogleSignInClient mGoogleSignInClient;
    public NetworkData googleData;
    public boolean isGoogleLogin = false;


    public void googleLogin(){
        isSnsButtonClick = true;
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
        signIn();

    }
    private void signIn() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, 10000);
    }
    private void handleSignInResult(Task<GoogleSignInAccount> completedTask) {
        try {
            GoogleSignInAccount account = completedTask.getResult(ApiException.class);

            isGoogleLogin = true;
            googleData = new NetworkData();
            googleData.sns_id = account.getId();
            googleData.email = account.getEmail();
            googleData.nickname = account.getDisplayName();
            googleData.func_type = "login";
            googleData.join_type = "google";
            if(account.getPhotoUrl()!=null){
                googleData.profile_image = account.getPhotoUrl().toString();
            }


            Debug.showDebug(">>>>>>>>>>>>>> getEmail :  "+account.getEmail());
            Debug.showDebug(">>>>>>>>>>>>>> getId : "+account.getId());
            Debug.showDebug(">>>>>>>>>>>>>> getDisplayName : "+account.getDisplayName());
            Debug.showDebug(">>>>>>>>>>>>>> getPhotoUrl : "+account.getPhotoUrl());
            callRetrofit.sns(NetworkConstant.SNS_LOGIN, googleData);
        } catch (Exception e) {
            isSnsButtonClick = false;
            Debug.showDebug(">>>>>>>>>> : "+e.toString());
            Debug.showToast(BaseActivity.this,"구글 연동에 실패하였습니다. 앱 종료 후 다시 시도해 주세요.");
        }
    }
    public void googleCancel() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
        mGoogleSignInClient.revokeAccess()
                .addOnCompleteListener(this, new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {

                    }
                });
    }


    public void buzzilShow(Context context){
//        BuzzAdFeed buzzAdFeed = new BuzzAdFeed.Builder().build();
//        buzzAdFeed.show(this);
        BuzzBenefitHubConfig benefitHubConfig =
                new BuzzBenefitHubConfig.Builder()
//                        .queryParams(BuzzBenefitHubPage.HISTORY.toRedirectQueryParams())
                        .build();
        BuzzBenefitHub.INSTANCE.show(context,benefitHubConfig);
    }
    public void buzzilUserReg(){
        NetworkData userInfo = ProjectManager.getUserInfo();
        Debug.showDebug("----------------userInfo.birth_date>>"+userInfo.birth_date);
        Debug.showDebug("----------------userInfo.gender>>"+userInfo.gender);

        int birth = 1990;
        if(!TextUtil.isNull(userInfo.birth_date)){
            Calendar calendar = TimeUtil.stringToCalendar(userInfo.birth_date,"yyyy-MM-dd");
            birth  = calendar.get(Calendar.YEAR);
        }

        BuzzvilSdkUser buzzvilSdkUser = new BuzzvilSdkUser(
                "MONEYTO" + userInfo.user_id,
               BuzzvilSdkUser.Gender.UNKNOWN , birth,null,null
        );

        BuzzvilSdk.login(buzzvilSdkUser, new BuzzvilSdkLoginListener() {
            @Override
            public void onSuccess() {

            }

            @Override
            public void onFailure(@NonNull ErrorType errorType) {

            }
        });

//        BuzzvilSdk.setUserProfile(
//                "MONEYTO" + userInfo.user_id,
//                null,
//                null,
//                null, null, new BuzzvilSetUserProfileListener() {
//                    @Override
//                    public void loggedIn() {
//                        Debug.showDebug("[BUZZVIL]---->>loggedIn");
//                    }
//
//                    @Override
//                    public void loggedOut() {
//                        Debug.showDebug("[BUZZVIL]---->>loggedOut");
//                    }
//
//                    @Override
//                    public void onSessionReady() {
//                        Debug.showDebug("[BUZZVIL]---->>onSessionReady");
//                    }
//
//                    @Override
//                    public void onFailure(@NonNull ErrorType errorType) {
//                        Debug.showDebug("[BUZZVIL]---->>onFailure : "+errorType.name());
//                    }
//                }
//        );

    }

    // 전면광고
    public InterstitialAd mInterstitialAd;

    public void loadInterstitialAd(AdLoadListener loadListener){
        AdRequest adRequest = new AdRequest.Builder().build();
        String id = "ca-app-pub-8837781914919958/3302313193";
        //id = "ca-app-pub-0475424960036103/6590948733";
        InterstitialAd.load(this,id, adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
                        mInterstitialAd = interstitialAd;
                        mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback(){
                            @Override
                            public void onAdClicked() {
                                // Called when a click is recorded for an ad.
                                Debug.showDebug("-------------------->Ad was clicked.");
                            }

                            @Override
                            public void onAdDismissedFullScreenContent() {
                                // Called when ad is dismissed.
                                // Set the ad reference to null so you don't show the ad a second time.
                                Debug.showDebug("-------------------->Ad dismissed fullscreen content.");
                                mInterstitialAd = null;
                                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FINISH));
                            }

                            @Override
                            public void onAdFailedToShowFullScreenContent(AdError adError) {
                                // Called when ad fails to show.
                                Debug.showDebug("-------------------->Ad failed to show fullscreen content.");
                                mInterstitialAd = null;
                                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
                            }

                            @Override
                            public void onAdImpression() {
                                // Called when an impression is recorded for an ad.
                                Debug.showDebug("-------------------->Ad recorded an impression.");

                            }

                            @Override
                            public void onAdShowedFullScreenContent() {
                                // Called when ad is shown.
                                Debug.showDebug("-------------------->Ad showed fullscreen content.");
                            }
                        });
                        Debug.showDebug("-------------------->onAdLoaded");
                        if(loadListener!=null)loadListener.loadComplete();
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        // Handle the error
                        mInterstitialAd = null;
                        if(loadListener!=null)loadListener.loadFail();
                        Debug.showDebug("-------------------->onAdFailedToLoad : "+loadAdError.getMessage());
                    }
                });




    }
    public void showInterstitialAd(){
        if(mInterstitialAd!=null){
            mInterstitialAd.show(this);
        }else{
            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
        }
    }

    public void loadInterstitialAd(AdLoadListener loadListener, FullScreenContentCallback fullScreenContentCallback){
        AdRequest adRequest = new AdRequest.Builder().build();
        String id = "ca-app-pub-8837781914919958/3302313193";
        //id = "ca-app-pub-0475424960036103/6590948733";
        InterstitialAd.load(this,id, adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
                        mInterstitialAd = interstitialAd;
                        mInterstitialAd.setFullScreenContentCallback(fullScreenContentCallback);
                        Debug.showDebug("-------------------->onAdLoaded");
                        if(loadListener!=null)loadListener.loadComplete();
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        // Handle the error
                        mInterstitialAd = null;
                        if(loadListener!=null)loadListener.loadFail();
                        Debug.showDebug("-------------------->onAdFailedToLoad : "+loadAdError.getMessage());
                    }
                });




    }



    // --- 인앱 결제 관련
    public static BillingClient billingClient;
    public void loadBilling(){
        if(billingClient ==null){
            billingClient = BillingClient.newBuilder(this)
                    .setListener(new PurchasesUpdatedListener() {
                        @Override
                        public void onPurchasesUpdated(@NonNull BillingResult billingResult, @Nullable List<Purchase> purchases) {
                            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK
                                    && purchases != null) {
                                for (Purchase purchase : purchases) {
                                    handleConsumablePurchase(purchase);
                                }
                            } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.USER_CANCELED) {
                                // Handle an error caused by a user cancelling the purchase flow.
                                showAlert2(new DialogListener() {
                                    @Override
                                    public void onSendDlgData(DlgData dlgData) {

                                    }
                                }, "확인", "결제 진행을 취소하였습니다.", false);
                            } else {
                                // Handle any other error codes.
                            }
                        }
                    })
                    .enablePendingPurchases()
                    .build();

        }
        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(BillingResult billingResult) {
                if (billingResult.getResponseCode() ==  BillingClient.BillingResponseCode.OK) {
                    Debug.showDebug("The BillingClient OK");
                }else{
                    Debug.showDebug("The BillingClient fail");
                }
            }
            @Override
            public void onBillingServiceDisconnected() {
                Debug.showDebug("onBillingServiceDisconnected");
            }
        });
    }

    public  List<ProductDetails> inAppProductList;
    public void getInAppItem(ArrayList<NetworkData> inAppList) {
        // 구매 가능한 상품 ID를 리스트에 추가
        List<QueryProductDetailsParams.Product> productList = new ArrayList<>();
        for (NetworkData appItem : inAppList) {
            productList.add(QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(appItem.inapp_id) // 전달받은 상품 ID
                    .setProductType(BillingClient.ProductType.INAPP) // INAPP 또는 SUBS 설정
                    .build());
        }

        // QueryProductDetailsParams 생성
        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                .setProductList(productList)
                .build();

        // queryProductDetailsAsync 호출
        billingClient.queryProductDetailsAsync(params, new ProductDetailsResponseListener() {
            @Override
            public void onProductDetailsResponse(BillingResult billingResult, List<ProductDetails> productDetailsList) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && productDetailsList != null) {
                    inAppProductList = productDetailsList;
                    for (ProductDetails productDetails : productDetailsList) {
                        // 각 상품 정보 처리
                        Debug.showDebug( "Product ID: " + productDetails.getProductId());
                        Debug.showDebug( "Title: " + productDetails.getTitle());
                        Debug.showDebug( "Description: " + productDetails.getDescription());
                        Debug.showDebug( "Price: " + productDetails.getOneTimePurchaseOfferDetails().getFormattedPrice());
                    }
                }
            }
        });
    }

    public void purchaseItem(String inAppId) {

        ProductDetails itemDetail = null;
        if(inAppProductList!=null && inAppProductList.size()>0){
            for(ProductDetails skuDetails: inAppProductList){
                if(skuDetails.getProductId().equals(inAppId)){
                    itemDetail= skuDetails;
                }
            }
        }
        if(itemDetail == null){
            showAlert2(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                        finish();
                    }
                }
            }, "확인", "결제 진행이 불가능합니다. 계속 발생 시 고객센터에 문의해 주세요.", false);
            return;
        }

        ImmutableList<BillingFlowParams.ProductDetailsParams> productDetailsParamsList =
                ImmutableList.of(
                        BillingFlowParams.ProductDetailsParams.newBuilder()
                                .setProductDetails(itemDetail)
                                .build()
                );

        // 구매 플로우 파라미터 생성
        BillingFlowParams billingFlowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(productDetailsParamsList) // 구매하려는 상품 정보
                .build();

        // 구매 플로우 실행
        BillingResult billingResult = billingClient.launchBillingFlow(this, billingFlowParams);

        // 구매 결과 처리
        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
            Debug.showDebug( "Purchase flow started successfully.");
        } else {
            Debug.showDebug("Failed to start purchase flow: " + billingResult.getDebugMessage());
            showAlert2(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                        finish();
                    }
                }
            }, "확인", "결제 진행이 불가능합니다. 계속 발생 시 고객센터에 문의해 주세요.", false);
        }
    }

    void handleConsumablePurchase(Purchase purchase) {
        // 구매 상태 확인
        if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
            // 소비 작업을 진행
            ConsumeParams consumeParams = ConsumeParams.newBuilder()
                    .setPurchaseToken(purchase.getPurchaseToken()) // 구매 토큰
                    .build();

            billingClient.consumeAsync(consumeParams, new ConsumeResponseListener() {
                @Override
                public void onConsumeResponse(BillingResult billingResult, String purchaseToken) {
                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                        // 소비 성공 처리
                        Debug.showDebug("Item consumed successfully: " + purchaseToken);
                        // 소비 성공 시 사용자에게 보상을 지급하거나 관련 작업 수행
                        grantConsumableItemReward(purchase.getOriginalJson());
                    } else {
                        // 소비 실패 처리
                        Debug.showDebug("Failed to consume item: " + billingResult.getDebugMessage());
                    }
                }
            });
        }
    }

    private void grantConsumableItemReward(String orderInfo) {
        // 소비형 아이템에 대한 보상을 지급하는 로직 구현
        Debug.showDebug("Reward granted to user!");
//        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.STORE_PAYMENT_SUCCESS,orderInfo));

        try {
            JSONObject jsonObject = new JSONObject(orderInfo);
            String productId = jsonObject.getString("productId");
            if(!TextUtil.isNull(productId)){
                if(productId.startsWith("pet_")){
                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PAYMENT_STORE_COMPLETE,orderInfo));
                }else{
                    NetworkData params = new NetworkData();
                    params.func_type = "inapp_payment_aos";
                    params.order_info = orderInfo;
                    callRetrofit.profile(NetworkConstant.PROFILE_INAPP_PAYMENT_AOS, params);
                }
            }

        }catch (Exception err){};


    }

    private DlgAlertNetworkFail dlgAlertNetworkFail;
    public void showNetrworkErrorPopup(){
        if(dlgAlertNetworkFail!=null && dlgAlertNetworkFail.isVisible()){
            return;
        }


        dlgAlertNetworkFail = new DlgAlertNetworkFail();
        dlgAlertNetworkFail.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData) {

            }
        });
        dialogShow(dlgAlertNetworkFail,"DLG_ALERT_NETWORK_FAIL");
    }



}
