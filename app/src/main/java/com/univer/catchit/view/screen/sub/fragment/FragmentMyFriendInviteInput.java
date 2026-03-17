package com.univer.catchit.view.screen.sub.fragment;

import android.graphics.Rect;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMyInviteInputBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;
import com.univer.catchit.view.dialog.DlgAlertInviteConfirm;
import com.univer.catchit.view.dialog.DlgAlertInviteError;
import com.univer.catchit.view.dialog.DlgAlertInviteSuccess;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.Calendar;


public class FragmentMyFriendInviteInput extends BaseFragment {

    private FragmentMyInviteInputBinding binding;
    private BaseActivity baseActivity;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMyInviteInputBinding.inflate(inflater, container, false);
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
        키보드 설정
         */
        binding.getRoot().getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect r = new Rect();
                binding.getRoot().getWindowVisibleDisplayFrame(r);
                int heightDiff = binding.getRoot().getRootView().getHeight() - r.height();
                if (heightDiff > 0.25 * binding.getRoot().getRootView().getHeight()) {
                    // 키보드가 올라온 경우
                    binding.imgBottom.setVisibility(View.GONE);
                    binding.txtConfirm.setVisibility(View.VISIBLE);
                } else {
                    // 키보드가 내려간 경우
                    binding.imgBottom.setVisibility(View.VISIBLE);
                    binding.txtConfirm.setVisibility(View.GONE);
                    binding.viewInviteCode.clearFocus();
                }
            }
        });


        /*
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.txtTitle.setText("초대 코드");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        binding.viewInviteCodeTop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showError("코드 입력에 문제가 있어요","친구 초대 코드는\n" +
                        "회원가입 후 24시간 이내에만 입력이 가능해요.");
            }
        });
        binding.txtConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String code = binding.viewInviteCode.getString();
                DlgAlertInviteConfirm dlgAlertInviteConfirm = new DlgAlertInviteConfirm();
                dlgAlertInviteConfirm.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                            NetworkData params = new NetworkData();
                            params.func_type = "input_invite_code";
                            params.invite_code = binding.viewInviteCode.getString().trim();
                            callRetrofit.profile(NetworkConstant.PROFILE_INVITE_INPUT_CODE, params);
                        }else{
                            binding.viewInviteCode.setString(null);
                            binding.viewInviteCode.showKeyboard(baseActivity);
                        }
                    }
                },code);
                baseActivity.dialogShow(dlgAlertInviteConfirm,"DLG_ALERT_INVITE_CONFIRM");
            }
        });



        btnCheck();

    }

    private void showError(String title, String message){
        DlgAlertInviteError dlgAlertInviteError = new DlgAlertInviteError();
        dlgAlertInviteError.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData) {

            }
        },title,message);
        baseActivity.dialogShow(dlgAlertInviteError,"DLG_ALERT_INVITE_ERROR");
    }


    @Override
    public void dataUpdate() {
        NetworkData params = new NetworkData();
        params.func_type = "select";
        callRetrofit.profile(NetworkConstant.PROFILE_SELECT, params);
    }

    @Override
    public void uiRefresh() {


    }

    @Override
    public void onBack() {

    }

    @Override
    public void onNetworkStart(int networkCode) {
        if(networkCode != NetworkConstant.PROFILE_SELECT){
            super.onNetworkStart(networkCode);
        }
    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);

        if(networkCode == NetworkConstant.PROFILE_SELECT){
            ProjectManager.saveNetworkUserInfo(resultData);
            NetworkData userInfo = ProjectManager.getUserInfo();
            Debug.showDebug("----------------------가입일자>>"+userInfo.reg_date);

            String currdate = TimeUtil.calToDateString(Calendar.getInstance(), "yyyy-MM-dd HH:mm:ss");
            long hour = TimeUtil.differHour(currdate, userInfo.reg_date);
            Debug.showDebug("----------------------지난시간>>"+hour);
            if(hour<1000){
                binding.viewInviteCodeTop.setVisibility(View.GONE);
            }
        }else if(networkCode == NetworkConstant.PROFILE_INVITE_INPUT_CODE){
            binding.viewInviteCode.setString(null);
            DlgAlertInviteSuccess dlgAlertInviteSuccess = new DlgAlertInviteSuccess();
            dlgAlertInviteSuccess.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                        baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_FRIEND_INVITE, null,false);
                    }
                }
            });
            baseActivity.dialogShow(dlgAlertInviteSuccess,"DLG_ALERT_INVITE_SUCCESS");
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);
        if(networkCode == NetworkConstant.PROFILE_INVITE_INPUT_CODE){
            binding.viewInviteCode.setString(null);
            showError("코드 입력에 문제가 있어요",resultData.error_message);
        }

    }

    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.EDIT_INPUT_START){
            btnCheck();
        }
    }

    private void btnCheck(){
        binding.txtConfirm.setEnabled(false);
        String inviteCode = binding.viewInviteCode.getString();
        if(!TextUtil.isNull(inviteCode) && inviteCode.length() == 6){
            binding.txtConfirm.setEnabled(true);
        }
    }

}



