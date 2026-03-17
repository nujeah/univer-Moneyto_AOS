package com.univer.catchit.view.screen.login.fragment;

import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentLoginSelectBinding;
import com.univer.catchit.databinding.FragmentMobileAuthRequestBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;


public class FragmentMobileAuthRequest extends BaseFragment {


    private FragmentMobileAuthRequestBinding binding;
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
        binding = FragmentMobileAuthRequestBinding.inflate(inflater, container, false);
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
        if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_AUTH_REQUEST)step =4;
        if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_CHANGE_AUTH_REQUEST || loginType == DefineUtil.LOGIN_TYPE.MOBILE_FIND_AUTH_REQUEST)step =3;
        int width = DefineUtil.PHONE_W / step;
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) binding.viewIndicator.getLayoutParams();
        params.width = width;
        binding.viewIndicator.setLayoutParams(params);

        /*
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        switch (loginType){
            case DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_AUTH_REQUEST:
                if(receiveData!=null && !TextUtil.isNull(receiveData.join_type) && !receiveData.join_type.equals("basic")){
                    binding.viewTitle.txtTitle.setText("소셜 로그인 회원가입");
                }else{
                    binding.viewTitle.txtTitle.setText("휴대폰 번호로 로그인");
                }
                break;
            case DefineUtil.LOGIN_TYPE.MOBILE_CHANGE_AUTH_REQUEST:
                binding.viewTitle.txtTitle.setText("휴대폰 번호 변경");
                break;
            case DefineUtil.LOGIN_TYPE.MOBILE_FIND_AUTH_REQUEST:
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
        백버튼 컨트롤
         */
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // 뒤로가기 버튼이 눌렸을 때 수행할 작업
                if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_CHANGE_AUTH_REQUEST){
                    baseActivity.showAlertSelect2(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {
                            if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                                baseActivity.finish();
                            }
                        }
                    },"중단","계속하기","휴대폰 번호 변경 중단","휴대폰 번호 변경을 중단하시겠어요?\n" +
                            "중단하시면 지금까지 입력한 정보가 모두\n" +
                            "초기화돼요.",null);
                }
                else if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_FIND_AUTH_REQUEST){
                    baseActivity.showAlertSelect2(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {
                            if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                                baseActivity.finish();
                            }
                        }
                    },"중단","계속하기","계정찾기 중단","계정찾기를 중단하시겠어요?\n" +
                            "중단하시면 지금까지 입력한 정보가 모두\n" +
                            "초기화돼요.",null);
                }
                else{
                    baseActivity.finish();
                }

            }
        };
        // getOnBackPressedDispatcher()를 통해 콜백 추가
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);




        /*
        다음 버튼 클릭
         */
        binding.txtConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                NetworkData mobileData = new NetworkData();
                mobileData.mobile = binding.viewMobile.getString();
                if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_AUTH_REQUEST){
                    if(receiveData ==null)baseActivity.goLoginAct(DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_AUTH_CHECK, mobileData);
                    else{
                        receiveData.mobile = binding.viewMobile.getString();
                        baseActivity.goLoginAct(DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_AUTH_CHECK, receiveData);
                    }
                }
                if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_CHANGE_AUTH_REQUEST)baseActivity.goLoginAct(DefineUtil.LOGIN_TYPE.MOBILE_CHANGE_AUTH_CHECK, mobileData);
                if(loginType == DefineUtil.LOGIN_TYPE.MOBILE_FIND_AUTH_REQUEST)baseActivity.goLoginAct(DefineUtil.LOGIN_TYPE.MOBILE_FIND_AUTH_CHECK, mobileData);
            }
        });


         /*
        입력창 컨트롤
         */
        btnCheck();

        /*
        키보드 올리기
         */
        binding.viewMobile.showKeyboard(baseActivity);

    }

    private void btnCheck(){
        binding.txtConfirm.setEnabled(false);
        String moible = binding.viewMobile.getString();
        if(TextUtil.isValidCellPhoneNumber(moible)){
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


    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);


    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);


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
        }
    }

}



