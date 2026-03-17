package com.univer.catchit.view.screen.sub.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMyAccountSettingBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.dialog.DlgAlertIconSelect;
import com.univer.catchit.view.screen.main.activity.MainActivity;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class FragmentMyAccountSetting extends BaseFragment {


    private FragmentMyAccountSettingBinding binding;
    private BaseActivity baseActivity;
    private NetworkData userInfo;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMyAccountSettingBinding.inflate(inflater, container, false);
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
        binding.viewTitle.txtTitle.setText("계정 설정");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });


        /*
        버튼 설정
         */
        binding.txtLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DlgAlertIconSelect dlgAlertIconSelect = new DlgAlertIconSelect();
                dlgAlertIconSelect.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                            NetworkData params = new NetworkData();
                            params.func_type = "logout";
                            callRetrofit.profile(NetworkConstant.PROFILE_LOGOUT , params);
                        }
                    }
                },"네","아니요","정말 로그아웃 할까요?","지금 로그아웃하면 접속할 때\n" +
                        "다시 로그인 해야 해요!", R.drawable.img_caution, true, true,false);
                baseActivity.dialogShow(dlgAlertIconSelect,"DLG_ALERT_ICON_SELECT");
            }
        });

        binding.txtWithdrawal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_WITHDRAWAL, null, false);
            }
        });
        binding.llMobileChangeGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goLoginAct(DefineUtil.LOGIN_TYPE.MOBILE_CHANGE_AUTH_REQUEST);
            }
        });


    }

    @Override
    public void onStart() {
        super.onStart();
        dataUpdate();
    }

    @Override
    public void dataUpdate() {
        NetworkData params = new NetworkData();
        params.func_type = "select";
        callRetrofit.profile(NetworkConstant.PROFILE_SELECT, params);

    }

    @Override
    public void uiRefresh() {

/*
        사용자 정보 가져오기
         */
        userInfo = ProjectManager.getUserInfo();

        /*
        UI초기화
         */
        binding.txtUserName.setText(null);
        binding.txtUserMobile.setText(null);
        binding.txtJoinTypeComment.setText(null);
        binding.txtAccountTitle.setText(null);


        /*
        UI데이터 넣어주기
         */
        binding.txtUserName.setText(userInfo.name);
        binding.txtUserMobile.setText(TextUtil.formatPhoneNumber(userInfo.mobile));
        if(!TextUtil.isNull(userInfo.email)) binding.txtAccountTitle.setText(userInfo.email);
        else if(!TextUtil.isNull(userInfo.mobile)) binding.txtAccountTitle.setText(TextUtil.formatPhoneNumber(userInfo.mobile));
        switch (userInfo.join_type){
            case DefineUtil.JOIN_TYPE.JOIN_TYPE_BASIC:
                binding.txtJoinTypeComment.setText("휴대폰 번호 로그인");
                break;
            case DefineUtil.JOIN_TYPE.JOIN_TYPE_NAVER:
                binding.txtJoinTypeComment.setText("네이버 로그인");
                break;
            case DefineUtil.JOIN_TYPE.JOIN_TYPE_GOOGLE:
                binding.txtJoinTypeComment.setText("구글 로그인");
                break;
            case DefineUtil.JOIN_TYPE.JOIN_TYPE_KAKAO:
                binding.txtJoinTypeComment.setText("카카오 로그인");
                break;
        }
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
        if(networkCode == NetworkConstant.PROFILE_SELECT){
            ProjectManager.saveNetworkUserInfo(resultData);
            uiRefresh();
        }else if(networkCode == NetworkConstant.PROFILE_LOGOUT){
            baseActivity.stopJob();
            baseActivity.stopPedometerService();
            ProjectManager.removeUserInfo();
            BaseActivity.allActivityClose();
            baseActivity.goLoginAct(DefineUtil.LOGIN_TYPE.LOGIN);
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);


    }

    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.WITHDRAWAL_FINISH_GO_PAYMENT ||
            event.getEvent() == EventData.EVENTBUS_TYPE.WITHDRAWAL_FINISH_GO_HOME){
            baseActivity.finish();
        }
    }

}



