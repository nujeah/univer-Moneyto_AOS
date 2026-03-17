package com.univer.catchit.view.screen.login.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentBirthdayInputBinding;
import com.univer.catchit.databinding.FragmentNameInputBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;
import com.univer.catchit.view.dialog.DlgMarketingAlarm;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.text.ParseException;


public class FragmentNameInput extends BaseFragment {


    private FragmentNameInputBinding binding;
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
        binding = FragmentNameInputBinding.inflate(inflater, container, false);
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
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        switch (loginType){
            case DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_NAME:
                if(receiveData!=null && !TextUtil.isNull(receiveData.join_type) && !receiveData.join_type.equals("basic")){
                    binding.viewTitle.txtTitle.setText("소셜 로그인 회원가입");
                }else{
                    binding.viewTitle.txtTitle.setText("휴대폰 번호로 로그인");
                }

                break;
        }
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        /*
        다음 버튼 클릭
         */
        binding.txtConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    if(TimeUtil.isUnder14(receiveData.birth_date,"yyyyMMdd")){
                        //14세 미만 팝업
                        baseActivity.showAlertSelect3(new DialogListener() {
                            @Override
                            public void onSendDlgData(DlgData dlgData) {
                                if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.JOIN_STOP));
                                }else if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                                    baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.WEBVIEW_MOBILE_AUTH, null,false);
                                }
                            }
                        },"처음으로 돌아가기","보호자 인증하기","만 14세 미만이신가요?","만 14세 미만은 보호자 인증이 필요합니다.",null);
                    }else{
                        if(receiveData!=null && !TextUtil.isNull(receiveData.join_type) && !receiveData.join_type.equals("basic")){
                            receiveData.func_type = "join";
                            receiveData.child_yn = "n";
                            receiveData.birth_date = receiveData.birth_date.substring(2);
                            receiveData.name = binding.viewName.getString();
                            callRetrofit.sns(NetworkConstant.SNS_JOIN, receiveData);
                        }else{
                            NetworkData joinData = new NetworkData();
                            joinData.mobile_auth_id = receiveData.mobile_auth_id;
                            joinData.mobile = receiveData.mobile;
                            joinData.birth_date = receiveData.birth_date.substring(2);
                            joinData.name = binding.viewName.getString();
                            joinData.child_yn = "n";
                            callRetrofit.join(NetworkConstant.JOIN, joinData);
                        }
                    }
                } catch (Exception e) {

                }
            }
        });

        /*
        백버튼 컨트롤
         */
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // 뒤로가기 버튼이 눌렸을 때 수행할 작업
                if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_NAME){
                    baseActivity.showAlertSelect2(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {
                            if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.JOIN_STOP));
                            }
                        }
                    },"중단","계속하기","회원가입 중단","회원가입을 중단하시겠어요?\n" +
                            "중단하시면 지금까지 입력한 정보가\n" +
                            "모두 초기화돼요.",null);
                }
            }
        };
        // getOnBackPressedDispatcher()를 통해 콜백 추가
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);


        /*
        키보드 올리기
         */
        binding.viewName.showKeyboard(baseActivity);

         /*
        입력창 컨트롤
         */
        btnCheck();

    }

    private void btnCheck(){
        binding.txtConfirm.setEnabled(false);
        String name = binding.viewName.getString();
        if(!TextUtil.isNull(name) && name.length() >1){
            binding.txtConfirm.setEnabled(true);
        }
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
                }else if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                    NetworkData info = new NetworkData();
                    info.func_type = "update";
                    info.marketing_agree_yn = "n";
                    callRetrofit.profile(NetworkConstant.PROFILE_UPDATE,info);
                }
                baseActivity.goTutorialAct();
            }
        });
        baseActivity.dialogShow(dlgMarketingAlarm,"DLG_MARKETING_ALARM");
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
        if(networkCode ==  NetworkConstant.JOIN){
            PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.LAST_LOGIN_TITLE,"전화번호");
            ProjectManager.saveNetworkUserInfo(resultData);
            showMarketingAlarm();
        }else if(networkCode == NetworkConstant.SNS_JOIN){
            ProjectManager.saveNetworkUserInfo(resultData);
            NetworkData userInfo = ProjectManager.getUserInfo();
            if(userInfo.join_type.equals("naver"))PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.LAST_LOGIN_TITLE,"네이버");
            if(userInfo.join_type.equals("kakao"))PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.LAST_LOGIN_TITLE,"카카오");
            if(userInfo.join_type.equals("google"))PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.LAST_LOGIN_TITLE,"구글");
            showMarketingAlarm();
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);
        if(networkCode ==  NetworkConstant.JOIN){
            baseActivity.showAlert2(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            },"닫기",resultData.error_message,false);
        }
        else if(networkCode == NetworkConstant.SNS_JOIN){
            baseActivity.showAlert2(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            },"닫기",resultData.error_message,false);
        }
    }

    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.EDIT_INPUT_START){
            btnCheck();
        }else if(event.getEvent() == EventData.EVENTBUS_TYPE.JOIN_STOP || event.getEvent() == EventData.EVENTBUS_TYPE.JOIN_COMPLETE){
            baseActivity.finish();
        }else if(event.getEvent() == EventData.EVENTBUS_TYPE.MOBILE_AUTH_COMPLETE){
            NetworkData authData = (NetworkData) event.getData();

            if(receiveData!=null && !TextUtil.isNull(receiveData.join_type) && !receiveData.join_type.equals("basic")){
                receiveData.auth_di = authData.userDi;
                receiveData.auth_gender = authData.gender;
                receiveData.auth_birthdate = authData.birthdate;
                receiveData.auth_mobile = authData.phoneNumber;
                receiveData.func_type = "join";
                receiveData.child_yn = "y";
                receiveData.name = binding.viewName.getString();
                receiveData.birth_date = receiveData.birth_date.substring(2);
                callRetrofit.sns(NetworkConstant.SNS_JOIN, receiveData);
            }else{
                NetworkData joinData = new NetworkData();
                joinData.mobile_auth_id = receiveData.mobile_auth_id;
                joinData.mobile = receiveData.mobile;
                joinData.birth_date = receiveData.birth_date.substring(2);
                joinData.name = binding.viewName.getString();
                joinData.child_yn = "y";
                joinData.auth_di = authData.userDi;
                joinData.auth_gender = authData.gender;
                joinData.auth_birthdate = authData.birthdate;
                joinData.auth_mobile = authData.phoneNumber;

                callRetrofit.join(NetworkConstant.JOIN, joinData);
            }

        }
    }

}



