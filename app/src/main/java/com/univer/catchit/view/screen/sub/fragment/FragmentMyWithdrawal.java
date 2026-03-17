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
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMyWithdrawalBinding;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.CustomTypefaceSpan;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class FragmentMyWithdrawal extends BaseFragment {


    private FragmentMyWithdrawalBinding binding;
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
        binding = FragmentMyWithdrawalBinding.inflate(inflater, container, false);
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
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.txtTitle.setText("회원탈퇴");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        /*
        클릭 설정
         */
        binding.txtWithdrawalContinueGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_WITHDRAWAL_REASON, null,false);
            }
        });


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
        binding.txtWithdrawalTitle.setText(null);
        binding.txtTotalPoint.setText(null);
        binding.txtTotalAccumulatePoint.setText(null);
        binding.txtWithdrawalComment.setText(null);

        /*
        UI데이터 넣어주기
         */
        binding.txtWithdrawalTitle.setText(userInfo.name + "님\n" +
                "정말 떠나시려고요..?");
        binding.txtTotalPoint.setText(TextUtil.makeStringWithComma(userInfo.total_point,false)+"P");
        binding.txtTotalAccumulatePoint.setText(TextUtil.makeStringWithComma(userInfo.total_accumulate_point,false)+"P");

        String pointTitle = "남아있는 "+TextUtil.makeStringWithComma(userInfo.total_point,false) +"P";
        String comment = "계정을 삭제하면 "+pointTitle+"는 더 이상 사용할 수 없게 됩니다.  지금 포인트 사용하러 가기";
        binding.txtWithdrawalComment.setText(comment);


        /*
        텍스트 Style처리
         */
        /*
       약관 및 개인정보
        */
        String message = binding.txtWithdrawalComment.getText().toString();
        SpannableString content = new SpannableString(message);


        int targetStartIndex1 = message.indexOf(pointTitle);
        int targetEndIndex1 = targetStartIndex1 + (pointTitle).length();

        int targetStartIndex2 = message.indexOf("지금 포인트 사용하러 가기");
        int targetEndIndex2 = targetStartIndex2 + ("지금 포인트 사용하러 가기").length();


        content.setSpan(new ForegroundColorSpan(Color.parseColor("#222222")), targetStartIndex1, targetEndIndex1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        content.setSpan(new CustomTypefaceSpan("", DefineUtil.boldFont), targetStartIndex1, targetEndIndex1, Spannable.SPAN_EXCLUSIVE_INCLUSIVE);

        content.setSpan(new ForegroundColorSpan(Color.parseColor("#2cafac")), targetStartIndex2, targetEndIndex2, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        content.setSpan(new CustomTypefaceSpan("", DefineUtil.boldFont), targetStartIndex2, targetEndIndex2, Spannable.SPAN_EXCLUSIVE_INCLUSIVE);
        content.setSpan(new ClickableSpan() {

            @Override
            public void onClick(View widget) {
                // 지금 포인트 사용하러 가기
                baseActivity.finish();
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.WITHDRAWAL_FINISH_GO_PAYMENT));
            }
        }, targetStartIndex2, targetEndIndex2, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        binding.txtWithdrawalComment.setMovementMethod(LinkMovementMethod.getInstance());
        binding.txtWithdrawalComment.setText(content);

        /*
        클릭 설정
         */
        binding.txtWithdrawalStop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.finish();
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.WITHDRAWAL_FINISH_GO_HOME));
            }
        });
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
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);


    }

    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.WITHDRAWAL_FINISH_GO_HOME){
            baseActivity.finish();
        }
    }

}



