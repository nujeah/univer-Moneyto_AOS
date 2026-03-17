package com.univer.catchit.view.screen.login.fragment;

import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.skydoves.balloon.Balloon;
import com.skydoves.balloon.BalloonAnimation;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentLoginSelectBinding;
import com.univer.catchit.network.RetrofitClient;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.MoveUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.ArrayList;


public class FragmentLoginSelect extends BaseFragment {


    private FragmentLoginSelectBinding binding;
    private BaseActivity baseActivity;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginSelectBinding.inflate(inflater, container, false);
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
        ArrayList<String> points = new ArrayList<>();
        points.add("펫");
        points.add("돈");
       TextUtil.setTextViewColorPartial(binding.txtLoginCopyright,binding.txtLoginCopyright.getText().toString(),
               points,"#222222", DefineUtil.boldFont,false);


       /*
       약관 및 개인정보
        */
        String message = binding.txtLoginRuleComment.getText().toString();
        SpannableString content = new SpannableString(message);


        int targetStartIndex1 = message.indexOf("서비스 이용약관");
        int targetEndIndex1 = targetStartIndex1 + ("서비스 이용약관").length();

        int targetStartIndex2 = message.indexOf("개인정보 정책");
        int targetEndIndex2 = targetStartIndex2 + ("개인정보 정책").length();

        content.setSpan(new ClickableSpan() {

            @Override
            public void onClick(View widget) {
                // 이용약관
                MoveUtil.doExternalInternetConnectionIntent(baseActivity, RetrofitClient.SERVICE_RULE_URL);
            }
        }, targetStartIndex1, targetEndIndex1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        content.setSpan(new ClickableSpan() {

            @Override
            public void onClick(View widget) {
                // 개인정보 취급방침
                MoveUtil.doExternalInternetConnectionIntent(baseActivity, RetrofitClient.PRIVACY_RULE_URL);
            }
        }, targetStartIndex2, targetEndIndex2, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        binding.txtLoginRuleComment.setMovementMethod(LinkMovementMethod.getInstance());
        binding.txtLoginRuleComment.setText(content);


        /*
        현재 떨어져 있는 포인트
         */
        NetworkData serviceInfo = ProjectManager.getServiceInfo().data;
        String title = "지금 주변에 "+TextUtil.makeStringWithComma(serviceInfo.current_total_point,false)+"P 떨어져 있어요!";
        TextUtil.setTextViewColorPartial(binding.txtLoginPoint,title,
                TextUtil.makeStringWithComma(serviceInfo.current_total_point,false)+"P","#222222", DefineUtil.boldFont,false);
        Animation fadeIn = AnimationUtils.loadAnimation(baseActivity, R.anim.ani_fade_in);
        fadeIn.setDuration(1000);
        fadeIn.setStartOffset(500);
        binding.llLoginPoint.startAnimation(fadeIn);


        /*
        휴대폰 로그인 클릭
         */
        binding.imgMobileLoginGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goLoginAct(DefineUtil.LOGIN_TYPE.MOBILE_LOGIN_AUTH_REQUEST);
            }
        });
        binding.txtAccountFind.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goLoginAct(DefineUtil.LOGIN_TYPE.MOBILE_FIND_AUTH_REQUEST);
            }
        });


        binding.llGoogleLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!baseActivity.isSnsButtonClick)baseActivity.googleLogin();

            }
        });
        binding.llNaverLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!baseActivity.isSnsButtonClick)baseActivity.naverLogin();
            }
        });
        binding.llKakao.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!baseActivity.isSnsButtonClick)baseActivity.kakaoLogin();
            }
        });

        /*
        마지막 로그인 토스트 띄어주기
         */
        String lastLoginTitle = PrefUtil.getInstance().getStringPreference(DefineUtil.PREFKEY.LAST_LOGIN_TITLE);
        if(!TextUtil.isNull(lastLoginTitle)){
            String toastMessage = "";
            if(lastLoginTitle.equals("카카오톡"))toastMessage = lastLoginTitle +"으로 마지막 로그인 했어요.";
            else toastMessage = lastLoginTitle +"로 마지막 로그인 했어요.";
            Debug.customPushToast(baseActivity, toastMessage, lastLoginTitle, Gravity.CENTER,0);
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
        if(event.getEvent() == EventData.EVENTBUS_TYPE.JOIN_COMPLETE
                || event.getEvent() == EventData.EVENTBUS_TYPE.LOGIN_COMPLETE){
            baseActivity.finish();
        }
    }

}



