package com.univer.catchit.view.screen.sub.activity;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.WindowManager;

import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.ActivitySubBinding;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.view.screen.main.fragment.FragmentMainPet;
import com.univer.catchit.view.screen.main.fragment.FragmentPedometer;
import com.univer.catchit.view.screen.sub.fragment.FragmentBasicSelectComplete;
import com.univer.catchit.view.screen.sub.fragment.FragmentButtonPress;
import com.univer.catchit.view.screen.sub.fragment.FragmentChristmasBellDashboard;
import com.univer.catchit.view.screen.sub.fragment.FragmentChristmasSkinInfo;
import com.univer.catchit.view.screen.sub.fragment.FragmentFaq;
import com.univer.catchit.view.screen.sub.fragment.FragmentGiftcon;
import com.univer.catchit.view.screen.sub.fragment.FragmentGiftconSearchList;
import com.univer.catchit.view.screen.sub.fragment.FragmentInquiryEmailInput;
import com.univer.catchit.view.screen.sub.fragment.FragmentMapPointMission;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyAccountSetting;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyAttendHistory;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyAttendInfo;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyFriendInvite;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyAlarmSetting;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyFriendInviteInput;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyInquiryManage;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyInquiryWrite;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyInviteBreakdown;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyNotice;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyOneHundredChallenge;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyPaymentBreakdown;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyPointBreakdown;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyProduct;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyProductDetail;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyServiceInfo;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyWithdrawal;
import com.univer.catchit.view.screen.sub.fragment.FragmentMyWithdrawalReason;
import com.univer.catchit.view.screen.sub.fragment.FragmentOneHundredChallengeInfo;
import com.univer.catchit.view.screen.sub.fragment.FragmentPedometerInformation;
import com.univer.catchit.view.screen.sub.fragment.FragmentMobileAuthWebview;
import com.univer.catchit.view.screen.sub.fragment.FragmentPetExplorationInfo;
import com.univer.catchit.view.screen.sub.fragment.FragmentPointProduct;
import com.univer.catchit.view.screen.sub.fragment.FragmentProductDetail;
import com.univer.catchit.view.screen.sub.fragment.FragmentShopVisitAuthFinal;
import com.univer.catchit.view.screen.sub.fragment.FragmentShopVisitAuthStart;
import com.univer.catchit.view.screen.sub.fragment.FragmentTodayRewordState;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class SubActivity extends BaseActivity {

    private ActivitySubBinding binding;
    private int subType;
    private NetworkData intentData;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        binding = ActivitySubBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        subType = getIntent().getIntExtra(DefineUtil.INTENT_KEY.SUB_TYPE, -1);
        intentData = (NetworkData) getIntent().getSerializableExtra(DefineUtil.INTENT_KEY.DATA);

        init();
        dataUpdate();
        uiRefresh();

    }

    @Override
    public void init() {
        if (subType == -1) {
            finish();
            return;
        }
        switch (subType) {
            case DefineUtil.SUB_TYPE.MY_ALARM_SETTING:
                FragmentMyAlarmSetting fragmentMyAlarmSetting = new FragmentMyAlarmSetting();
                switchContent(fragmentMyAlarmSetting, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MY_FRIEND_INVITE:

                //-------> 화면 전체 보여주기 처리
                int uiOption = getWindow().getDecorView().getSystemUiVisibility();
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
                getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                getWindow().setStatusBarColor(getResources().getColor(android.R.color.transparent));
                uiOption |= View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                uiOption |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                getWindow().getDecorView().setSystemUiVisibility(uiOption);

//                new Handler().postDelayed(new Runnable() {
//                    @Override
//                    public void run() {
//                        updateStatusBarColor("#F2FAFD");
//                    }
//                },100);
                FragmentMyFriendInvite fragmentFriendRecommand = new FragmentMyFriendInvite();
                switchContent(fragmentFriendRecommand, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MY_ACCOUNT_SETTING:
                FragmentMyAccountSetting fragmentMyAccountSetting = new FragmentMyAccountSetting();
                switchContent(fragmentMyAccountSetting, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MY_SERVICE_INFO:
                FragmentMyServiceInfo fragmentMyServiceInfo = new FragmentMyServiceInfo();
                switchContent(fragmentMyServiceInfo, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MY_NOTICE:
                FragmentMyNotice fragmentMyNotice = new FragmentMyNotice();
                fragmentMyNotice.setData((NetworkData) getIntent().getSerializableExtra(DefineUtil.INTENT_KEY.DATA));
                switchContent(fragmentMyNotice, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.FAQ:
                FragmentFaq fragmentFaq = new FragmentFaq();
                fragmentFaq.setData((NetworkData) getIntent().getSerializableExtra(DefineUtil.INTENT_KEY.DATA));
                switchContent(fragmentFaq, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MY_POINT_BREAKDOWN:
                FragmentMyPointBreakdown fragmentMyPointBreakdown = new FragmentMyPointBreakdown();
                switchContent(fragmentMyPointBreakdown, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MY_INQUIRY:
                getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
                FragmentMyInquiryManage fragmentMyInquiryManage = new FragmentMyInquiryManage();
                fragmentMyInquiryManage.setData((NetworkData) getIntent().getSerializableExtra(DefineUtil.INTENT_KEY.DATA));
                switchContent(fragmentMyInquiryManage, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MY_INQUIRY_EMAIL_INPUT:
                getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
                FragmentInquiryEmailInput fragmentInquiryEmailInput = new FragmentInquiryEmailInput();
                fragmentInquiryEmailInput.setData((NetworkData) getIntent().getSerializableExtra(DefineUtil.INTENT_KEY.DATA));
                switchContent(fragmentInquiryEmailInput, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MY_INQUIRY_WRITE:
                getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
                FragmentMyInquiryWrite fragmentMyInquiryWrite = new FragmentMyInquiryWrite();
                switchContent(fragmentMyInquiryWrite, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MY_PAYMENT_BREAKDOWN:
                FragmentMyPaymentBreakdown fragmentMyPaymentBreakdown = new FragmentMyPaymentBreakdown();
                switchContent(fragmentMyPaymentBreakdown, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MY_WITHDRAWAL:
                FragmentMyWithdrawal fragmentMyWithdrawal = new FragmentMyWithdrawal();
                switchContent(fragmentMyWithdrawal, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MY_WITHDRAWAL_REASON:
                FragmentMyWithdrawalReason fragmentMyWithdrawalReason = new FragmentMyWithdrawalReason();
                switchContent(fragmentMyWithdrawalReason, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.PEDOMETER_INFORMATION:
                FragmentPedometerInformation fragmentPedometerInformation = new FragmentPedometerInformation();
                switchContent(fragmentPedometerInformation, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.WEBVIEW_MOBILE_AUTH:
                FragmentMobileAuthWebview fragmentWebview = new FragmentMobileAuthWebview();
                switchContent(fragmentWebview, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.BASIC_SELECT_COMPLETE:
                FragmentBasicSelectComplete fragmentBasicSelectComplete = new FragmentBasicSelectComplete();
                fragmentBasicSelectComplete.setData((NetworkData) getIntent().getSerializableExtra(DefineUtil.INTENT_KEY.DATA));
                switchContent(fragmentBasicSelectComplete, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.PRODUCT_DETAIL:
                FragmentProductDetail fragmentProductDetail = new FragmentProductDetail();
                fragmentProductDetail.setData((NetworkData) getIntent().getSerializableExtra(DefineUtil.INTENT_KEY.DATA));
                switchContent(fragmentProductDetail, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MY_PRODUCT:
                updateStatusBarColor("#f8f8f8");
                FragmentMyProduct fragmentMyProduct = new FragmentMyProduct();
                switchContent(fragmentMyProduct, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.GIFTCON:
                FragmentGiftcon fragmentGiftcon = new FragmentGiftcon();
                switchContent(fragmentGiftcon, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MY_PRODUCT_DETAIL:
                FragmentMyProductDetail fragmentMyProductDetail = new FragmentMyProductDetail();
                fragmentMyProductDetail.setData((NetworkData) getIntent().getSerializableExtra(DefineUtil.INTENT_KEY.DATA));
                switchContent(fragmentMyProductDetail, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.GIFTCON_SEARCH:
                FragmentGiftconSearchList fragmentGiftconSearchList = new FragmentGiftconSearchList();
                fragmentGiftconSearchList.setData((NetworkData) getIntent().getSerializableExtra(DefineUtil.INTENT_KEY.DATA));
                switchContent(fragmentGiftconSearchList, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.PEDOMETER:
                updateStatusBarColor("#f8f8f8");
                FragmentPedometer fragmentPedometer =new FragmentPedometer();
                switchContent(fragmentPedometer, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.SHOP_AUTH_START:
                FragmentShopVisitAuthStart fragmentShopVisitAuthStart = new FragmentShopVisitAuthStart();
                fragmentShopVisitAuthStart.setData((NetworkData) getIntent().getSerializableExtra(DefineUtil.INTENT_KEY.DATA));
                switchContent(fragmentShopVisitAuthStart, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.SHOP_AUTH_FINAL:
                FragmentShopVisitAuthFinal fragmentShopVisitAuthFinal = new FragmentShopVisitAuthFinal();
                fragmentShopVisitAuthFinal.setData((NetworkData) getIntent().getSerializableExtra(DefineUtil.INTENT_KEY.DATA));
                switchContent(fragmentShopVisitAuthFinal, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.POINT_PRODUCT:
                FragmentPointProduct fragmentPointProduct = new FragmentPointProduct();
                switchContent(fragmentPointProduct, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.TODAY_REWORD_STATE:
                updateStatusBarColor("#f3f4f6");
                FragmentTodayRewordState fragmentTodayRewordState = new FragmentTodayRewordState();
                switchContent(fragmentTodayRewordState, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MAP_POINT_MISSION:
                updateStatusBarColor("#f3f4f6");
                FragmentMapPointMission fragmentMapPointMission = new FragmentMapPointMission();
                switchContent(fragmentMapPointMission, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MY_ATTEND_INFO:

                //-------> 화면 전체 보여주기 처리
                uiOption = getWindow().getDecorView().getSystemUiVisibility();
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
                getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                getWindow().setStatusBarColor(getResources().getColor(android.R.color.transparent));
                uiOption |= View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                uiOption |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                getWindow().getDecorView().setSystemUiVisibility(uiOption);

                FragmentMyAttendInfo fragmentMyAttendInfo = new FragmentMyAttendInfo();
                switchContent(fragmentMyAttendInfo, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MY_ATTEND_REWORD_HISTORY:
                updateStatusBarColor("#F3F4F6");
                FragmentMyAttendHistory fragmentMyAttendHistory = new FragmentMyAttendHistory();
                switchContent(fragmentMyAttendHistory, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MAIN_PET_MENU:
                FragmentMainPet fragmentMainPet = new FragmentMainPet();
                fragmentMainPet.setData((NetworkData) getIntent().getSerializableExtra(DefineUtil.INTENT_KEY.DATA));
                switchContent(fragmentMainPet, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MY_FRIEND_INVITE_INPUT:
                getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
                FragmentMyFriendInviteInput fragmentMyFriendInviteInput = new FragmentMyFriendInviteInput();
                switchContent(fragmentMyFriendInviteInput, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MY_FRIEND_INVITE_LIST:
                updateStatusBarColor("#F3F4F6");
                FragmentMyInviteBreakdown fragmentMyInviteBreakdown = new FragmentMyInviteBreakdown();
                switchContent(fragmentMyInviteBreakdown, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.MY_ONE_HUNDRED:
                FragmentMyOneHundredChallenge fragmentMyOneHundredChallenge = new FragmentMyOneHundredChallenge();
                switchContent(fragmentMyOneHundredChallenge, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.ONE_HUNDRED_INFO:
                FragmentOneHundredChallengeInfo fragmentOneHundredChallengeInfo = new FragmentOneHundredChallengeInfo();
                switchContent(fragmentOneHundredChallengeInfo, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.CHRISTMASBELL_DASHBOARD:
                updateStatusBarColor("#FFEFEF");
                FragmentChristmasBellDashboard fragmentChristmasBellDashboard = new FragmentChristmasBellDashboard();
                switchContent(fragmentChristmasBellDashboard, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.CHRISTMASBELL_SKININFO:
                updateStatusBarColor("#FFEFEF");
                FragmentChristmasSkinInfo fragmentChristmasSkinInfo = new FragmentChristmasSkinInfo();
                switchContent(fragmentChristmasSkinInfo, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.BUTTON_PRESS:
                updateStatusBarColor("#f8f8f8");
                FragmentButtonPress fragmentButtonPress = new FragmentButtonPress();
                switchContent(fragmentButtonPress, R.id.container, false, false);
                break;
            case DefineUtil.SUB_TYPE.EXPLORATION_INFO:
                FragmentPetExplorationInfo fragmentPetExplorationInfo = new FragmentPetExplorationInfo();
                switchContent(fragmentPetExplorationInfo, R.id.container, false, false);
                break;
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
        super.onNetworkEnd(networkCode,resultData);
    }

    @Override
    public void onNetworkStart(int networkCode) {
        super.onNetworkStart(networkCode);
    }


    @Override
    public void onNetworkFail(int networkCode, NetworkJson data) {
        super.onNetworkFail(networkCode,data);

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this);
    }

    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.NETWORK_CONNECT_FAIL){
            //showNetrworkErrorPopup();
        }
    }

    public void initView(){
        //-------> 화면 전체 보여주기 처리
        int uiOption = getWindow().getDecorView().getSystemUiVisibility();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        getWindow().setStatusBarColor(getResources().getColor(android.R.color.transparent));
        uiOption |= View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
        uiOption |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        getWindow().getDecorView().setSystemUiVisibility(uiOption);
    }
}