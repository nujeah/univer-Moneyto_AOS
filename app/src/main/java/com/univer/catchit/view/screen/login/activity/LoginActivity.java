package com.univer.catchit.view.screen.login.activity;

import android.os.Bundle;


import androidx.activity.OnBackPressedCallback;

import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.ActivityLoginBinding;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.view.screen.login.fragment.FragmentBirthdayInput;
import com.univer.catchit.view.screen.login.fragment.FragmentLoginSelect;
import com.univer.catchit.view.screen.login.fragment.FragmentMobileAuthCheck;
import com.univer.catchit.view.screen.login.fragment.FragmentMobileAuthRequest;
import com.univer.catchit.view.screen.login.fragment.FragmentNameInput;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class LoginActivity extends BaseActivity {

    private ActivityLoginBinding binding;
    private int loginType;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        loginType = getIntent().getIntExtra(DefineUtil.INTENT_KEY.LOGIN_TYPE, -1);

        init();


    }

    @Override
    public void init() {
        switch (loginType){
            case DefineUtil.LOGIN_TYPE.LOGIN_SELECT:
                //로그인 화면
                switchContent(new FragmentLoginSelect(), R.id.container, false, false);
                break;
            case DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_AUTH_REQUEST:
            case DefineUtil.LOGIN_TYPE.MOBILE_CHANGE_AUTH_REQUEST:
            case DefineUtil.LOGIN_TYPE.MOBILE_FIND_AUTH_REQUEST:
                // 휴대폰 로그인 -> 문자 인증 요청
                FragmentMobileAuthRequest fragmentMobileAuthRequest = new FragmentMobileAuthRequest();
                fragmentMobileAuthRequest.setLoginType(loginType);
                fragmentMobileAuthRequest.setData((NetworkData) getIntent().getSerializableExtra(DefineUtil.INTENT_KEY.DATA));
                switchContent(fragmentMobileAuthRequest, R.id.container, false, false);
                break;
            case DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_AUTH_CHECK:
            case DefineUtil.LOGIN_TYPE.MOBILE_CHANGE_AUTH_CHECK:
            case DefineUtil.LOGIN_TYPE.MOBILE_FIND_AUTH_CHECK:
                // 휴대폰 로그인 -> 문자 인증 체크
                FragmentMobileAuthCheck fragmentMobileAuthCheck = new FragmentMobileAuthCheck();
                fragmentMobileAuthCheck.setLoginType(loginType);
                fragmentMobileAuthCheck.setData((NetworkData) getIntent().getSerializableExtra(DefineUtil.INTENT_KEY.DATA));
                switchContent(fragmentMobileAuthCheck, R.id.container, false, false);
                break;
            case DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_BIRTH_DAY:
            case DefineUtil.LOGIN_TYPE.MOBILE_CHANGE_BIRTH_DAY:
            case DefineUtil.LOGIN_TYPE.MOBILE_FIND_BIRTH_DAY:
                // 휴대폰 로그인 -> 생년월일 입력
                FragmentBirthdayInput fragmentBirthdayInput = new FragmentBirthdayInput();
                fragmentBirthdayInput.setLoginType(loginType);
                fragmentBirthdayInput.setData((NetworkData) getIntent().getSerializableExtra(DefineUtil.INTENT_KEY.DATA));
                switchContent(fragmentBirthdayInput, R.id.container, false, false);
                break;
            case DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_NAME:
                // 휴대폰 로그인 -> 이름 입력
                FragmentNameInput fragmentNameInput = new FragmentNameInput();
                fragmentNameInput.setLoginType(loginType);
                fragmentNameInput.setData((NetworkData) getIntent().getSerializableExtra(DefineUtil.INTENT_KEY.DATA));
                switchContent(fragmentNameInput, R.id.container, false, false);
                break;
        }

    }

    @Override
    public void dataUpdate() {

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this);
    }

    @Override
    public void uiRefresh() {



    }


    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);
    }

    @Override
    public void onNetworkStart(int networkCode) {
        super.onNetworkStart(networkCode);
    }


    @Override
    public void onNetworkFail(int networkCode, NetworkJson data) {
        super.onNetworkFail(networkCode, data);

    }
    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.LOGIN_COMPLETE || event.getEvent() == EventData.EVENTBUS_TYPE.JOIN_COMPLETE){
            finish();
        }if(event.getEvent() == EventData.EVENTBUS_TYPE.MOBILE_AUTH_COMPLETE){
            NetworkData authData = (NetworkData) event.getData();
            if(isNaverLogin){
                naverData.auth_di = authData.userDi;
                naverData.auth_gender = authData.gender;
                naverData.auth_birthdate = authData.birthdate;
                naverData.auth_mobile = authData.phoneNumber;
                naverData.func_type = "join";
                naverData.child_yn = "y";
                naverData.birth_date = naverData.birth_date.substring(2);
                callRetrofit.sns(NetworkConstant.SNS_JOIN, naverData);
            }
            if(isKakaoLogin){
                snsKakaoData.auth_di = authData.userDi;
                snsKakaoData.auth_gender = authData.gender;
                snsKakaoData.auth_birthdate = authData.birthdate;
                snsKakaoData.auth_mobile = authData.phoneNumber;
                snsKakaoData.func_type = "join";
                snsKakaoData.child_yn = "y";
                snsKakaoData.birth_date = snsKakaoData.birth_date.substring(2);
                callRetrofit.sns(NetworkConstant.SNS_JOIN, snsKakaoData);
            }
        }
        if(event.getEvent() == EventData.EVENTBUS_TYPE.NETWORK_CONNECT_FAIL){
            //showNetrworkErrorPopup();
        }
    }
}