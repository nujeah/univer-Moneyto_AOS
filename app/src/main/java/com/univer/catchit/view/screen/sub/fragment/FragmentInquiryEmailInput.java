package com.univer.catchit.view.screen.sub.fragment;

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
import com.univer.catchit.databinding.FragmentInquiryEmailInputBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class FragmentInquiryEmailInput extends BaseFragment {


    private FragmentInquiryEmailInputBinding binding;
    private BaseActivity baseActivity;
    private NetworkData receiveData;

    public void setData(NetworkData receiveData){
        this.receiveData = receiveData;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInquiryEmailInputBinding.inflate(inflater, container, false);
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
        binding.viewTitle.txtTitle.setText("1:1문의");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        /*
        다음 버튼 클릭
         */
        binding.txtInquiryWrite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email = binding.viewEmail.getString();
                callRetrofit.board(receiveData.title,receiveData.comment,receiveData.file1,receiveData.file2,receiveData.file3,email);
            }
        });

        /*
        키보드 올리기
         */
        binding.viewEmail.showKeyboard(baseActivity);

         /*
        입력창 컨트롤
         */
        btnCheck();



    }

    private void btnCheck(){
        binding.txtInquiryWrite.setEnabled(false);
        String email = binding.viewEmail.getString();
        if(!TextUtil.isNull(email) && TextUtil.isEmailCheck(email)){
            binding.txtInquiryWrite.setEnabled(true);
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
        if(networkCode == NetworkConstant.INQUIRY_WRITE){
            baseActivity.showAlert(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.INQUIRY_REG_COMPLETE_NO_LOGIN));
                }
            },"확인","문의 접수 완료","답변을 적어주신 이메일로 보내드릴게요.",true);
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);


    }


    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.EDIT_INPUT_START){
            btnCheck();
        }else if(event.getEvent() == EventData.EVENTBUS_TYPE.INQUIRY_REG_COMPLETE_NO_LOGIN){
            baseActivity.finish();
        }
    }

}



