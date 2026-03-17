package com.univer.catchit.view.screen.login.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.auth.api.phone.SmsRetriever;
import com.google.android.gms.auth.api.phone.SmsRetrieverClient;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMobileAuthCheckBinding;
import com.univer.catchit.databinding.FragmentMobileAuthRequestBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.receive.AppSignatureHelper;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.screen.splash.activity.SplashActivity;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.Timer;
import java.util.TimerTask;


public class FragmentMobileAuthCheck extends BaseFragment {

    private boolean isRetry = false;
    private FragmentMobileAuthCheckBinding binding;
    private BaseActivity baseActivity;
    private NetworkData receiveData;
    private int loginType;

    public void setData(NetworkData receiveData){
        this.receiveData = receiveData;
    }
    public void setLoginType(int loginType){
        this.loginType = loginType;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMobileAuthCheckBinding.inflate(inflater, container, false);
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


         /*
        상단 인디케이터 설정
         */
        int step = -1;
        if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_AUTH_CHECK)step =4;
        if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_CHANGE_AUTH_CHECK || loginType == DefineUtil.LOGIN_TYPE.MOBILE_FIND_AUTH_CHECK)step =3;
        int width = DefineUtil.PHONE_W / step * 2;
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) binding.viewIndicator.getLayoutParams();
        params.width = width;
        binding.viewIndicator.setLayoutParams(params);

        /*
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        switch (loginType){
            case DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_AUTH_CHECK:
                if(receiveData!=null && !TextUtil.isNull(receiveData.join_type) && !receiveData.join_type.equals("basic")){
                    binding.viewTitle.txtTitle.setText("소셜 로그인 회원가입");
                }else{
                    binding.viewTitle.txtTitle.setText("휴대폰 번호로 로그인");
                }
                break;
            case DefineUtil.LOGIN_TYPE.MOBILE_CHANGE_AUTH_CHECK:
                binding.viewTitle.txtTitle.setText("휴대폰 번호 변경");
                break;
            case DefineUtil.LOGIN_TYPE.MOBILE_FIND_AUTH_CHECK:
                binding.viewTitle.txtTitle.setText("계정찾기");
                break;
        }
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });



        /*
        휴대폰전화번호로 인증 번호 전송
         */
        if(receiveData!=null){
            String txtMobileConfirmMessage = receiveData.mobile+"로 인증번호를 보냈어요.";
            binding.txtMobileConfirmMessage.setText(txtMobileConfirmMessage);
            TextUtil.setTextViewColorPartial(binding.txtMobileConfirmMessage,txtMobileConfirmMessage,
                    receiveData.mobile,"#222222", DefineUtil.semiboldFont,false);
        }
        requestMobileAuth();

        /*
        확인 버튼 클릭
         */
        binding.txtConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkMobileAuth();
            }
        });

        /*
        인증번호 재전송
         */
        binding.txtReMobieRequest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!isRetry) isRetry = true;
                requestMobileAuth();
            }
        });

        /*
        전화번호 수정 클릭
         */
        binding.txtChangeMobileNumber.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.showAlertSelect2(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                            baseActivity.finish();
                        }
                    }
                },"닫기","전화번호 다시 입력하기","전화번호 수정","전화번호를 다시 입력할까요?\n" +
                        "전화번호를 수정하면 받은 인증번호는\n" +
                        "무효처리돼요.",null);
            }
        });

        /*
        백버튼 컨트롤
         */
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // 뒤로가기 버튼이 눌렸을 때 수행할 작업
                if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_AUTH_CHECK){
                    baseActivity.showAlertSelect2(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {
                            if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                                baseActivity.finish();
                            }
                        }
                    },"닫기","전화번호 다시 입력하기","전화번호 수정","전화번호를 다시 입력할까요?\n" +
                            "전화번호를 수정하면 받은 인증번호는\n" +
                            "무효처리돼요.",null);
                }else if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_CHANGE_AUTH_CHECK){
                    baseActivity.showAlertSelect2(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {
                            if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.MOBILE_CHANGE_STOP));
                            }
                        }
                    },"중단","계속하기","휴대폰 번호 변경 중단","휴대폰 번호 변경을 중단하시겠어요?\n" +
                            "중단하시면 지금까지 입력한 정보가 모두\n" +
                            "초기화돼요.",null);
                }else if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_FIND_AUTH_CHECK){
                    baseActivity.showAlertSelect2(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {
                            if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.FIND_STOP));
                            }
                        }
                    },"중단","계속하기","계정찾기 중단","계정찾기를 중단하시겠어요?\n" +
                            "중단하시면 지금까지 입력한 정보가 모두\n" +
                            "초기화돼요.",null);
                }
            }
        };

        // getOnBackPressedDispatcher()를 통해 콜백 추가
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);


        /*
        입력창 컨트롤
         */
        btnCheck();


    }


    private void startSmsRetriever() {
        SmsRetrieverClient client = SmsRetriever.getClient(baseActivity);
        Task<Void> task = client.startSmsRetriever();
        task.addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void aVoid) {
                Debug.showDebug("-------onSuccess");
            }
        });
        task.addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(Exception e) {
                Debug.showDebug("-------onFailure---"+e.toString());
            }
        });
    }

    private void requestMobileAuth(){
        if(receiveData ==null || TextUtil.isNull(receiveData.mobile)){
            baseActivity.finish();
            return;
        }
        /*
        문자 인증번호 입력창 초기화
         */
        binding.viewAuthNumber.setString(null);

        /*
        문자 자동 수신 리시버 등록
         */
        startSmsRetriever();

        NetworkData requestMobile = new NetworkData();
        requestMobile.func_type = "request";
        requestMobile.mobile = receiveData.mobile.replace("-","");
        requestMobile.auto_yn = "y";
        requestMobile.hash_id =  AppSignatureHelper.getAppSignatures(baseActivity);
        callRetrofit.mobile(NetworkConstant.MOBILE_REQUEST, requestMobile);
    }

    private void checkMobileAuth(){
        binding.txtMobileAuthWarningTitle.setVisibility(View.GONE);

        NetworkData checkMobile = new NetworkData();
        checkMobile.func_type = "check";
        checkMobile.mobile = receiveData.mobile.replace("-","");
        checkMobile.auth_number = binding.viewAuthNumber.getString();
        callRetrofit.mobile(NetworkConstant.MOBILE_CHECK, checkMobile);
    }

    private void btnCheck(){
        binding.txtConfirm.setEnabled(false);
        String authNumber = binding.viewAuthNumber.getString();
        if(!TextUtil.isNull(authNumber) && authNumber.length() == 6){
            binding.txtConfirm.setEnabled(true);
        }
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
        if(networkCode == NetworkConstant.MOBILE_REQUEST){
            binding.viewAuthNumber.showKeyboard(baseActivity);
            startTimer();
            if(isRetry){
                binding.txtMobileAuthWarningTitle.setText("인증번호를 다시 보냈어요.\n새로 받은 인증번호를 다시 입력하세요.");
                binding.txtMobileAuthWarningTitle.setVisibility(View.VISIBLE);
                binding.txtMobileAuthWarningTitle.setTextColor(Color.parseColor("#222222"));
            }
        }else if(networkCode == NetworkConstant.MOBILE_CHECK){
            baseActivity.showAlert2(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_AUTH_CHECK){
                        receiveData.mobile = resultData.data.mobile;
                        receiveData.mobile_auth_id = resultData.data.mobile_auth_id;
                        baseActivity.goLoginAct(DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_BIRTH_DAY,receiveData);
                    }
                    if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_CHANGE_AUTH_CHECK)baseActivity.goLoginAct(DefineUtil.LOGIN_TYPE.MOBILE_CHANGE_BIRTH_DAY, resultData.data);
                    if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_FIND_AUTH_CHECK)baseActivity.goLoginAct(DefineUtil.LOGIN_TYPE.MOBILE_FIND_BIRTH_DAY, resultData.data);
                }
            },"닫기",resultData.error_message,true);

        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);
        if(networkCode == NetworkConstant.MOBILE_CHECK){
            binding.txtMobileAuthWarningTitle.setText("입력하신 인증번호가 일치하지 않아요.\n" +
                    "인증번호를 다시 입력해주세요.");
            binding.txtMobileAuthWarningTitle.setVisibility(View.VISIBLE);
            binding.txtMobileAuthWarningTitle.setTextColor(Color.parseColor("#ff0000"));
        }

    }

    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.EDIT_INPUT_START){
            btnCheck();
        }else if(event.getEvent() == EventData.EVENTBUS_TYPE.JOIN_STOP
                || event.getEvent() == EventData.EVENTBUS_TYPE.JOIN_COMPLETE
        || event.getEvent() == EventData.EVENTBUS_TYPE.MOBILE_CHANGE_STOP
        || event.getEvent() == EventData.EVENTBUS_TYPE.MOBILE_CHANGE_COMPLETE
                || event.getEvent() == EventData.EVENTBUS_TYPE.FIND_STOP
                || event.getEvent() == EventData.EVENTBUS_TYPE.FIND_COMPLETE
        || event.getEvent() == EventData.EVENTBUS_TYPE.INQUIRY_REG_COMPLETE_NO_LOGIN){
            baseActivity.finish();
        }else if(event.getEvent() == EventData.EVENTBUS_TYPE.SEND_SMS_CODE){
            String code = (String) event.getData();
            if(!TextUtil.isNull(code)){
                binding.viewAuthNumber.setString(code);
            }
        }
    }

    /*
    타이머 관련
     */
    private final static int MAX_MIN = 0;
    private final static int MAX_SECOND = 30;
    private final static int COMMON_SECOND = 1000;
    private Timer timer;
    private TimerTaskToMeasuerTwoMin timerTaskToMeasuerTwoMin;
    private int minute;
    private int second;

    private void setTimerTv() {

        baseActivity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                String secondStr = (second<10) ? "0"+second:""+second;
                String ramainTime = "0"+minute+":"+secondStr;
                binding.viewAuthNumber.setRightTitle(ramainTime);
                if(binding.viewAuthNumber.isRightTitleVisible() == View.GONE)binding.viewAuthNumber.setRightTitleVisible(View.VISIBLE);

            }
        });

    }

    /// 타이머 시작
    private void startTimer() {
        if(binding.viewAuthNumber.isRightTitleVisible() == View.GONE)binding.viewAuthNumber.setRightTitleVisible(View.VISIBLE);
        binding.txtMobileAuthWarningTitle.setText(null);
        binding.txtMobileAuthWarningTitle.setVisibility(View.GONE);
        if (timer != null) {
            timer.cancel();
        }
        minute = 3;
        second = 0;

        timerTaskToMeasuerTwoMin = new TimerTaskToMeasuerTwoMin();
        timer = new Timer();
        timer.schedule(timerTaskToMeasuerTwoMin, 0, COMMON_SECOND);

    }

    private void endTimer() {
        if (timer != null)
            timer.cancel();

        baseActivity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                minute = MAX_MIN;
                second = MAX_SECOND;

                binding.viewAuthNumber.setString(null);
                binding.viewAuthNumber.setRightTitle("입력시간 만료");
                binding.txtMobileAuthWarningTitle.setText("인증번호 입력시간이 만료됐어요.\n" +
                        "인증번호 재전송 버튼을 눌러 새로 받은 인증번호를 다시 입력하세요.");
                binding.txtMobileAuthWarningTitle.setVisibility(View.VISIBLE);
                binding.txtMobileAuthWarningTitle.setTextColor(Color.parseColor("#ff0000"));
            }
        });


    }

    private class TimerTaskToMeasuerTwoMin extends TimerTask {
        private TimerTaskToMeasuerTwoMin() {
        }

        public void run() {
            if ((minute == 0) && (second == 1)) {
                endTimer();
                return;
            }

            if (minute > 0) {
                if (second > 0) {
                    second--;
                } else {
                    second = 59;
                    minute--;
                }
            } else {
                if (second > 0) {
                    second--;
                }
            }

            if (timer != null)
                setTimerTv();

        }
    }

}



