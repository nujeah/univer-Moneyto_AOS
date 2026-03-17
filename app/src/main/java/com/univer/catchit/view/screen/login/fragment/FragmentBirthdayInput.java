package com.univer.catchit.view.screen.login.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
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
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class FragmentBirthdayInput extends BaseFragment {


    private FragmentBirthdayInputBinding binding;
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
        binding = FragmentBirthdayInputBinding.inflate(inflater, container, false);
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
        if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_BIRTH_DAY)step =4;
        if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_CHANGE_BIRTH_DAY || loginType == DefineUtil.LOGIN_TYPE.MOBILE_FIND_BIRTH_DAY)step =3;
        int width = DefineUtil.PHONE_W / step * 3;
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) binding.viewIndicator.getLayoutParams();
        params.width = width;
        binding.viewIndicator.setLayoutParams(params);

        /*
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        switch (loginType){
            case DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_BIRTH_DAY:
                if(receiveData!=null && !TextUtil.isNull(receiveData.join_type) && !receiveData.join_type.equals("basic")){
                    binding.viewTitle.txtTitle.setText("소셜 로그인 회원가입");
                }else {
                    binding.viewTitle.txtTitle.setText("휴대폰 번호로 로그인");
                }

                binding.txtConfirm.setText("다음");
                break;
            case DefineUtil.LOGIN_TYPE.MOBILE_CHANGE_BIRTH_DAY:
                binding.viewTitle.txtTitle.setText("휴대폰 번호 변경");
                binding.txtConfirm.setText("완료");
                break;
            case DefineUtil.LOGIN_TYPE.MOBILE_FIND_BIRTH_DAY:
                binding.viewTitle.txtTitle.setText("계정찾기");
                binding.txtConfirm.setText("완료");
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
                if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_CHANGE_BIRTH_DAY){
                    NetworkData updateMobileData = new NetworkData();
                    updateMobileData.func_type = "mobile_update";
                    updateMobileData.mobile_auth_id = receiveData.mobile_auth_id;
                    updateMobileData.mobile = receiveData.mobile;
                    updateMobileData.birth_date = binding.viewBirthday.getString().substring(2);
                    callRetrofit.profile(NetworkConstant.PROFILE_MOBILE_UPDATE, updateMobileData);
                }
                else if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_FIND_BIRTH_DAY){
                    binding.txtFindFailInquiry.setVisibility(View.GONE);
                    NetworkData findData = new NetworkData();
                    findData.func_type = "find_id";
                    findData.mobile_auth_id = receiveData.mobile_auth_id;
                    findData.mobile = receiveData.mobile;
                    findData.birth_date = binding.viewBirthday.getString().substring(2);
                    callRetrofit.find(NetworkConstant.FIND_ID, findData);
                }
                else{
                    if(receiveData!=null && !TextUtil.isNull(receiveData.join_type) && !receiveData.join_type.equals("basic")){
                        receiveData.birth_date = binding.viewBirthday.getString();
                        baseActivity.goLoginAct(DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_NAME,receiveData);
                    }else{
                        NetworkData checkJoinData = new NetworkData();
                        checkJoinData.func_type = "check";
                        checkJoinData.mobile_auth_id = receiveData.mobile_auth_id;
                        checkJoinData.mobile = receiveData.mobile;
                        checkJoinData.birth_date = binding.viewBirthday.getString().substring(2);
                        callRetrofit.join(NetworkConstant.JOIN_CHECK, checkJoinData);
                    }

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
                if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_BIRTH_DAY){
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
                }else if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_CHANGE_BIRTH_DAY){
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
                }else if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_FIND_BIRTH_DAY){
                    baseActivity.showAlertSelect2(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {
                            if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.MOBILE_CHANGE_STOP));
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
        키보드 올리기
         */
        binding.viewBirthday.showKeyboard(baseActivity);

         /*
        입력창 컨트롤
         */
        btnCheck();

        /*
        계정 찾기 실패시 문구 Style처리
         */
        /*
       약관 및 개인정보
        */
        String message = binding.txtFindFailInquiry.getText().toString();
        SpannableString content = new SpannableString(message);


        int targetStartIndex1 = message.indexOf("고객센터");
        int targetEndIndex1 = targetStartIndex1 + ("고객센터").length();

        content.setSpan(new ForegroundColorSpan(Color.parseColor("#ff0000")), targetStartIndex1, targetEndIndex1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        content.setSpan(new ClickableSpan() {

            @Override
            public void onClick(View widget) {
                // 문의 하러 가기
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_INQUIRY_WRITE, null,false);
            }
        }, targetStartIndex1, targetEndIndex1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);


        binding.txtFindFailInquiry.setMovementMethod(LinkMovementMethod.getInstance());
        binding.txtFindFailInquiry.setText(content);

        TextUtil.setTextViewColorPartial(binding.txtBirthWarning, binding.txtBirthWarning.getText().toString(),"반드시 내 생년월일을 정확하게 입력해주세요."
                ,"#222222", DefineUtil.lineseedsanskrboldFont,false);


    }

    private void btnCheck(){
        binding.txtBirthdayWarningTitle.setVisibility(View.GONE);
        binding.txtConfirm.setEnabled(false);
        String birthday = binding.viewBirthday.getString();
        if(!TextUtil.isNull(birthday) && birthday.length() == 8 && TextUtil.isValidBirthDate(birthday)){
            binding.txtConfirm.setEnabled(true);
        }
        if(!TextUtil.isNull(birthday) && birthday.length() == 8&& !TextUtil.isValidBirthDate(birthday)){
            binding.txtBirthdayWarningTitle.setVisibility(View.VISIBLE);
            binding.txtBirthdayWarningTitle.setText("생년월일을 정확하게 입력해주세요.");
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
        if(networkCode == NetworkConstant.JOIN_CHECK){
            NetworkData userInfo = resultData.data;
            if(!TextUtil.isNull(userInfo.state) && userInfo.state.equals("blacklist")){
                String reason = (!TextUtil.isNull(userInfo.blacklist_resaon) && userInfo.blacklist_resaon.equals("기타 (메모 기록)")) ? userInfo.memo : userInfo.blacklist_resaon;
                binding.txtBirthdayWarningTitle.setVisibility(View.VISIBLE);
                binding.txtBirthdayWarningTitle.setText(reason+" 사유로 해당 계정은 이용 제한 조치 상태입니다. 관련 문의 사항의 경우 고객센터로 문의하시기 바랍니다.");
                String message = binding.txtBirthdayWarningTitle.getText().toString();
                SpannableString content = new SpannableString(message);


                int targetStartIndex1 = message.indexOf("고객센터");
                int targetEndIndex1 = targetStartIndex1 + ("고객센터").length();

                content.setSpan(new ForegroundColorSpan(Color.parseColor("#ff0000")), targetStartIndex1, targetEndIndex1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                content.setSpan(new ClickableSpan() {

                    @Override
                    public void onClick(View widget) {
                        // 문의 하러 가기
                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.MOBILE_CHANGE_COMPLETE));
                        baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.INQUIRY_MANAGE, null,false);
                    }
                }, targetStartIndex1, targetEndIndex1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);


                binding.txtBirthdayWarningTitle.setMovementMethod(LinkMovementMethod.getInstance());
                binding.txtBirthdayWarningTitle.setText(content);
            }else{
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.LOGIN_COMPLETE));
                PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.LAST_LOGIN_TITLE,"전화번호");
                ProjectManager.saveNetworkUserInfo(resultData);
                baseActivity.goMain();
            }
        }else if(networkCode == NetworkConstant.PROFILE_MOBILE_UPDATE){

            NetworkData info = resultData.data;
            if(info.birthdate_not_matching_yn.equals("n")){
                binding.txtBirthdayWarningTitle.setVisibility(View.VISIBLE);
                binding.txtBirthdayWarningTitle.setText("생년월일이 일치하지 않습니다.\n휴대폰 번호 변경에 어려움이 있으실 경우 고객센터로 문의해주세요.");
                String message = binding.txtBirthdayWarningTitle.getText().toString();
                SpannableString content = new SpannableString(message);


                int targetStartIndex1 = message.indexOf("고객센터");
                int targetEndIndex1 = targetStartIndex1 + ("고객센터").length();

                content.setSpan(new ForegroundColorSpan(Color.parseColor("#ff0000")), targetStartIndex1, targetEndIndex1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                content.setSpan(new ClickableSpan() {

                    @Override
                    public void onClick(View widget) {
                        // 문의 하러 가기
                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.MOBILE_CHANGE_COMPLETE));
                        baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.INQUIRY_MANAGE, null,false);
                    }
                }, targetStartIndex1, targetEndIndex1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);


                binding.txtBirthdayWarningTitle.setMovementMethod(LinkMovementMethod.getInstance());
                binding.txtBirthdayWarningTitle.setText(content);
            }
            else if(info.mobile_change_success_yn.equals("n")){
                baseActivity.showAlert(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.MOBILE_CHANGE_COMPLETE));
                    }
                },"확인","휴대폰 번호 변경","이미 동일한 정보로 가입된 계정이 존재합니다.",true);
            }
            else if(info.mobile_change_success_yn.equals("y")){
                baseActivity.showAlert(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.MOBILE_CHANGE_COMPLETE));
                    }
                },"확인","휴대폰 번호 변경","휴대폰 번호가 변경되었습니다.",true);
            }



        }else if(networkCode == NetworkConstant.FIND_ID){
            if(resultData.data!=null && !TextUtil.isNull(resultData.data.name)){
                // 로그인 실시
                NetworkData loginData = new NetworkData();
                loginData.mobile_auth_id = receiveData.mobile_auth_id;
                loginData.mobile = receiveData.mobile;
                loginData.name = resultData.data.name;
                loginData.birth_date = binding.viewBirthday.getString().substring(2);
                callRetrofit.login(NetworkConstant.LOGIN, loginData);
            }
        }else if(networkCode == NetworkConstant.LOGIN){
            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.LOGIN_COMPLETE));
            ProjectManager.saveNetworkUserInfo(resultData);
            NetworkData userInfo = ProjectManager.getUserInfo();
            if(userInfo.join_type.equals(DefineUtil.JOIN_TYPE.JOIN_TYPE_BASIC)) PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.LAST_LOGIN_TITLE,"전화번호");
            if(userInfo.join_type.equals(DefineUtil.JOIN_TYPE.JOIN_TYPE_KAKAO)) PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.LAST_LOGIN_TITLE,"카카오톡");
            if(userInfo.join_type.equals(DefineUtil.JOIN_TYPE.JOIN_TYPE_GOOGLE)) PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.LAST_LOGIN_TITLE,"구글");
            if(userInfo.join_type.equals(DefineUtil.JOIN_TYPE.JOIN_TYPE_NAVER)) PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.LAST_LOGIN_TITLE,"네이버");

            NetworkData mainData = new NetworkData();
            mainData.isFindComplete = true;
            baseActivity.goMain(mainData);
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);
        if(networkCode == NetworkConstant.JOIN_CHECK){
            if(resultData.result_code == NetworkConstant.ResultCode.RESULT_NOT_EXSIT_USER){
                // 회원가입 진행되어야함
                receiveData.birth_date = binding.viewBirthday.getString();
                baseActivity.goLoginAct(DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_NAME,receiveData);
            }else if(resultData.result_code == NetworkConstant.ResultCode.RESULT_NOT_MATCHING_BIRTHDAY){
                binding.txtBirthdayWarningTitle.setVisibility(View.VISIBLE);
                binding.txtBirthdayWarningTitle.setText("생년월일이 일치하지 않습니다.\n로그인에 어려움이 있으실 경우 고객센터로 문의해주세요.");
                String message = binding.txtBirthdayWarningTitle.getText().toString();
                SpannableString content = new SpannableString(message);


                int targetStartIndex1 = message.indexOf("고객센터");
                int targetEndIndex1 = targetStartIndex1 + ("고객센터").length();

                content.setSpan(new ForegroundColorSpan(Color.parseColor("#ff0000")), targetStartIndex1, targetEndIndex1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                content.setSpan(new ClickableSpan() {

                    @Override
                    public void onClick(View widget) {
                        // 문의 하러 가기
                        baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_INQUIRY_WRITE, null,false);
                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.JOIN_STOP));
                    }
                }, targetStartIndex1, targetEndIndex1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);


                binding.txtBirthdayWarningTitle.setMovementMethod(LinkMovementMethod.getInstance());
                binding.txtBirthdayWarningTitle.setText(content);
            }
        }else if(networkCode == NetworkConstant.FIND_ID){
            if(resultData.result_code == NetworkConstant.ResultCode.RESULT_NOT_EXSIT_USER){
                // 일치하는 계정이 없음
                findFail(resultData.error_message);
            }
        }

    }

    private void findFail(String message){
        baseActivity.showAlert2(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData) {

            }
        },"닫기",message,false);
        binding.txtFindFailInquiry.setVisibility(View.VISIBLE);

    }

    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.EDIT_INPUT_START){
            btnCheck();
        }else if(event.getEvent() == EventData.EVENTBUS_TYPE.JOIN_STOP
                || event.getEvent() == EventData.EVENTBUS_TYPE.JOIN_COMPLETE
        ||event.getEvent() == EventData.EVENTBUS_TYPE.MOBILE_CHANGE_STOP
        || event.getEvent() == EventData.EVENTBUS_TYPE.MOBILE_CHANGE_COMPLETE
                ||event.getEvent() == EventData.EVENTBUS_TYPE.FIND_STOP
                || event.getEvent() == EventData.EVENTBUS_TYPE.FIND_COMPLETE
        || event.getEvent() == EventData.EVENTBUS_TYPE.INQUIRY_REG_COMPLETE_NO_LOGIN){
            baseActivity.finish();
        }
    }

}



