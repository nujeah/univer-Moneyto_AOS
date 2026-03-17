package com.univer.catchit.view.screen.main.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMyBinding;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.screen.main.activity.MainActivity;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroViewAd;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;


public class FragmentMy extends BaseFragment {


    private FragmentMyBinding binding;
    private BaseActivity baseActivity;
    private NetworkData userInfo;
    private MainActivity mainActivity;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
        mainActivity= (MainActivity) baseActivity;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMyBinding.inflate(inflater, container, false);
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
        if(daroBannerAdView1!=null)daroBannerAdView1.destroy();
        if(daroBannerAdView2!=null) daroBannerAdView1.destroy();
    }

    @Override
    public void onStart() {
        super.onStart();
        dataUpdate();
    }


    private DaroBannerAdView daroBannerAdView1;
    private DaroBannerAdView daroBannerAdView2;

    @Override
    public void init() {
        /*
        광고설정
         */
        String daroYn = ProjectManager.getContsValue("daro_ad_yn");
        Debug.showDebug("--------------------------------------------daroYn : "+daroYn);
        if(!TextUtil.isNull(daroYn) && daroYn.equals("y")){
            Debug.showDebug("--------------------------------------------Daro Ad");
            daroBannerAdView1 = ProjectManager.setDaroBanner(baseActivity, binding.llAdView,
                    "28cd133f-ea2c-4d81-bad3-2a3d6b7b5797",
                    "moneyto_aos_banner_page",
                    DaroBannerSize.Banner,
                    new DaroAdViewListener() {
                        @Override
                        public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {

                        }

                        @Override
                        public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                        }

                        @Override
                        public void onAdLoadSuccess(@NonNull DaroViewAd ad, @NonNull DaroAdInfo daroAdInfo) {
                            Debug.showDebug("onAdLoadSuccess");
                        }

                        @Override
                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                            Debug.showDebug("daroAdLoadError ------->>"+daroAdLoadError.getMessage());
                        }
                    }
            );

            daroBannerAdView2 = ProjectManager.setDaroBanner(baseActivity, binding.llAdView2,
                    "28cd133f-ea2c-4d81-bad3-2a3d6b7b5797",
                    "moneyto_aos_banner_page",
                    DaroBannerSize.Banner,
                    new DaroAdViewListener() {
                        @Override
                        public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {

                        }

                        @Override
                        public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                        }

                        @Override
                        public void onAdLoadSuccess(@NonNull DaroViewAd ad, @NonNull DaroAdInfo daroAdInfo) {
                            Debug.showDebug("onAdLoadSuccess");
                        }

                        @Override
                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                            Debug.showDebug("daroAdLoadError ------->>"+daroAdLoadError.getMessage());
                        }
                    }
            );
        }else{
            ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView,0);
            ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView2,0);
        }



        /*
        타이틀 설정
         */
        binding.viewTitle.imgBackWhite.setVisibility(View.VISIBLE);
        binding.viewTitle.txtTitleWhite.setText("마이페이지");
        binding.viewTitle.imgBackWhite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });
//        /*
//        백버튼 컨트롤
//         */
//        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
//            @Override
//            public void handleOnBackPressed() {
//                if(mainActivity.mainIdx!=0) EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.MAIN_HOME));
//                else baseActivity.finish();
//
//            }
//        };
//        // getOnBackPressedDispatcher()를 통해 콜백 추가
//        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);

        /*
        버튼 설정
         */
        binding.llMyAlarmSettingGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_ALARM_SETTING, null,false);
            }
        });
        binding.llMyFriendInviteGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_FRIEND_INVITE, null,false);
            }
        });
        binding.llMyFriendInviteGo2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_FRIEND_INVITE, null,false);
            }
        });
        binding.llMyFriendInviteInputGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_FRIEND_INVITE_INPUT, null,false);
            }
        });

        binding.llMyAttendInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_ATTEND_INFO, null, false);
            }
        });



        binding.llMyAccountSettingGO.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_ACCOUNT_SETTING, null,false);
            }
        });
        binding.llMyAccountSettingGO2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_ACCOUNT_SETTING, null,false);
            }
        });
        binding.llMyServiceInfoGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_SERVICE_INFO, null,false);
            }
        });
        binding.llMyServiceNoticeGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_NOTICE, null,false);
            }
        });
        binding.txtPoinBreakdownGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_POINT_BREAKDOWN,null,false);
            }
        });
        binding.llMyInuiryGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.FAQ, null,false);
            }
        });
        binding.txtPaymentBreakdownGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_PAYMENT_BREAKDOWN,null,false);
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
        binding.txtUserName.setText(null);
        binding.txtAccountTitle.setText(null);
        binding.imgJoinType.setImageBitmap(null);
        binding.txtTotalPoint.setText(null);
        binding.txtUsableTotalPoint.setText(null);

        /*
        UI데이터 넣어주기
         */
        binding.txtUserName.setText(userInfo.name);
        if(!TextUtil.isNull(userInfo.email)) binding.txtAccountTitle.setText(userInfo.email);
        else if(!TextUtil.isNull(userInfo.mobile)) binding.txtAccountTitle.setText(TextUtil.formatPhoneNumber(userInfo.mobile));
        switch (userInfo.join_type){
            case DefineUtil.JOIN_TYPE.JOIN_TYPE_BASIC:
                binding.imgJoinType.setBackgroundResource(R.drawable.icon_my_phone);
                break;
            case DefineUtil.JOIN_TYPE.JOIN_TYPE_NAVER:
                binding.imgJoinType.setBackgroundResource(R.drawable.icon_my_naver);
                break;
            case DefineUtil.JOIN_TYPE.JOIN_TYPE_GOOGLE:
                binding.imgJoinType.setBackgroundResource(R.drawable.icon_my_google);
                break;
            case DefineUtil.JOIN_TYPE.JOIN_TYPE_KAKAO:
                binding.imgJoinType.setBackgroundResource(R.drawable.icon_my_kakao);
                break;
        }
        binding.txtTotalPoint.setText(TextUtil.makeStringWithComma(userInfo.total_accumulate_point,false) +"P");
        binding.txtUsableTotalPoint.setText(TextUtil.makeStringWithComma(userInfo.total_point,false) +"P");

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

    }

}



