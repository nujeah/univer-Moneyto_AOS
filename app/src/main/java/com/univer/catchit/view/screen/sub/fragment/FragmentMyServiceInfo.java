package com.univer.catchit.view.screen.sub.fragment;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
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
import com.univer.catchit.databinding.FragmentMyFriendInviteBinding;
import com.univer.catchit.databinding.FragmentMyServiceInfoBinding;
import com.univer.catchit.network.RetrofitClient;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.InfoOfAppUtil;
import com.univer.catchit.utils.MoveUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class FragmentMyServiceInfo extends BaseFragment {


    private FragmentMyServiceInfoBinding binding;
    private BaseActivity baseActivity;
    private NetworkData serviceInfo;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMyServiceInfoBinding.inflate(inflater, container, false);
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
        binding.viewTitle.txtTitle.setText("서비스 정보");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        /*
        버전 정보 처리
         */
        Debug.showDebug("현재 버전명---------------->>"+ InfoOfAppUtil.getVersionName(baseActivity));
        Debug.showDebug("현재 버전코드---------------->>"+ InfoOfAppUtil.getVersionCode(baseActivity));
        String versionTitle = InfoOfAppUtil.getVersionName(baseActivity);
        NetworkJson serviceInfoJson = ProjectManager.getServiceInfo();
        if(serviceInfoJson!=null && serviceInfoJson.data!=null){
            serviceInfo = ProjectManager.getServiceInfo().data;
            Debug.showDebug("서버 버전코드 ---------------->>"+ serviceInfo.current_version);
            int currentVersion = TextUtil.getStringToInt(serviceInfo.current_version , -1);
            int appVersion = InfoOfAppUtil.getVersionCode(baseActivity);
            if(currentVersion>appVersion) versionTitle += "(업데이트)";
            else versionTitle += "(최신)";
        }
        binding.txtServiceInfo.setText(versionTitle);
        if(!TextUtil.isNull(versionTitle) && versionTitle.contains("업데이트")){
            binding.llVersionCheck.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    String installUrl = serviceInfo.donwload_url;
                    if (TextUtil.isNull(installUrl)) installUrl = "market://details?id=com.univer.catchit";
                    Intent marketLaunch = new Intent(Intent.ACTION_VIEW);
                    marketLaunch.setData(Uri.parse(installUrl));
                    startActivity(marketLaunch);
                }
            });
        }

        /*
        클릭 처리
         */
        binding.llServiceRuleGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                MoveUtil.doExternalInternetConnectionIntent(baseActivity, RetrofitClient.SERVICE_RULE_URL);
            }
        });
        binding.llPrivacyRuleGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                MoveUtil.doExternalInternetConnectionIntent(baseActivity, RetrofitClient.PRIVACY_RULE_URL);
            }
        });


        TextUtil.setTextViewColorPartial(binding.txtFooter, binding.txtFooter.getText().toString(),"주식회사 유니버", "#9295A1",DefineUtil.lineseedsanskrboldFont,false);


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

    }

}



