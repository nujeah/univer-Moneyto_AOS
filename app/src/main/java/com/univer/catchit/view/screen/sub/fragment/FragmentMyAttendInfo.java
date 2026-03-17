package com.univer.catchit.view.screen.sub.fragment;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.kakao.sdk.template.model.Button;
import com.kakao.sdk.template.model.Content;
import com.kakao.sdk.template.model.FeedTemplate;
import com.kakao.sdk.template.model.Link;
import com.kakao.sdk.user.UserApiClient;
import com.squareup.picasso.Picasso;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMyAttendInfoBinding;
import com.univer.catchit.listener.AdLoadListener;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;
import com.univer.catchit.view.adapter.MainSmall2PetAdapter;
import com.univer.catchit.view.dialog.DlgAttendMissionReword;
import com.univer.catchit.view.dialog.DlgAttendMissionRewordPointObtainIng;
import com.univer.catchit.view.dialog.DlgAttendPetSkinList;
import com.univer.catchit.view.dialog.DlgClosenessMissionHavePet;
import com.univer.catchit.view.dialog.DlgClosenessMissionNotReady;
import com.univer.catchit.view.dialog.DlgClosenessMissionReword;
import com.univer.catchit.view.dialog.DlgClosenessMissionReword2;
import com.univer.catchit.view.dialog.DlgClosenessMissionReword3;
import com.univer.catchit.view.dialog.DlgClosenessMissionRewordFinal;
import com.univer.catchit.view.dialog.DlgClosenessMissionRewordFinal2;
import com.univer.catchit.view.dialog.DlgClosenessMissionRewordFinal3;
import com.univer.catchit.view.dialog.DlgPetPatComplete;
import com.univer.catchit.view.dialog.DlgPetPatRewordInfo;
import com.univer.catchit.view.dialog.DlgPetPresentAlarm;
import com.univer.catchit.view.dialog.DlgPetPresentIng;
import com.univer.catchit.view.dialog.DlgPetPresentReword;
import com.univer.catchit.view.dialog.DlgPointObtain;
import com.univer.catchit.view.dialog.DlgPointObtainNew;
import com.univer.catchit.view.dialog.DlgTodayNoPetPat;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

import droom.daro.Daro;
import droom.daro.core.listener.DaroInterstitialAdListener;
import droom.daro.core.listener.DaroInterstitialAdLoaderListener;
import droom.daro.core.listener.DaroRewardedAdListener;
import droom.daro.core.listener.DaroRewardedAdLoaderListener;
import droom.daro.core.model.DaroAdDisplayFailError;
import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroInterstitialAd;
import droom.daro.core.model.DaroRewardedAd;
import droom.daro.core.model.DaroViewAd;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;


public class FragmentMyAttendInfo extends BaseFragment {


    private FragmentMyAttendInfoBinding binding;
    private BaseActivity baseActivity;
    private NetworkData attendInfo;
    private ArrayList<NetworkData> petList;
    private NetworkData closenessMissionInfo;
    private NetworkData attendMissionInfo;
    private ArrayList<NetworkData> attendMissionList;
    private NetworkData selectMyPetInfo;
    private NetworkData selectPetInfo;
    private int selectPos = 0;
    private boolean isPetPatLogic = false;
    private boolean isSuhoNextPopupShow = false;
    private boolean isSuhoNextPopupShow2 = false;

    private MainSmall2PetAdapter mainSmallPetAdapter;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMyAttendInfoBinding.inflate(inflater, container, false);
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
        if(daroBannerAdView2!=null)daroBannerAdView2.destroy();
        if(daroBannerAdView3!=null)daroBannerAdView3.destroy();
        if(daroBannerAdView4!=null)daroBannerAdView4.destroy();

    }

    private DaroBannerAdView daroBannerAdView1;
    private DaroBannerAdView daroBannerAdView2;
    private DaroBannerAdView daroBannerAdView3;
    private DaroBannerAdView daroBannerAdView4;

    @Override
    public void init() {

                /*
        백버튼 컨트롤
         */
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if(binding.llPetRewordStory.getVisibility() == View.VISIBLE){
                    binding.llPetRewordStory.setVisibility(View.GONE);
                }else{
                    baseActivity.finish();
                }
            }
        };
        // getOnBackPressedDispatcher()를 통해 콜백 추가
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);





         /*
        광고설정
         */


        if(ProjectManager.isDaro()){
            daroBannerAdView1 = ProjectManager.setDaroBanner(baseActivity, binding.llAdView,
                    "79793156-17bd-4dcc-9a73-f407faa92998",
                    "moneyto_aos_MREC_page",
                    DaroBannerSize.MREC,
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

            daroBannerAdView2 = ProjectManager.setDaroBanner(baseActivity, binding.llAdView1,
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
                            Debug.showDebug("onAdLoadSuccess[llAdView1]");
                        }

                        @Override
                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                            Debug.showDebug("daroAdLoadError[llAdView1] ------->>"+daroAdLoadError.getMessage());
                        }
                    }
            );

            daroBannerAdView3 = ProjectManager.setDaroBanner(baseActivity, binding.llAdView2,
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

            daroBannerAdView4 = ProjectManager.setDaroBanner(baseActivity, binding.llAdView3,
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
            if (BaseActivity.popupAdview != null && BaseActivity.popupAdview.length > 0 && BaseActivity.popupAdview[0] != null) {
                ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView, BaseActivity.popupAdview[0]);
            } else {
                ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView, 1);
            }

            ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView1, 0);
            ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView2, 0);
            ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView3, 0);
        }









        /*
        타이틀 설정
         */
        binding.viewTitle.imgShare.setVisibility(View.VISIBLE);
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.txtTitle.setText("출석 체크");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });


        mainSmallPetAdapter = new MainSmall2PetAdapter(getActivity());
        mainSmallPetAdapter.setParentAct(baseActivity);
        mainSmallPetAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                NetworkData petInfo = petList.get(position);
                if (petInfo.my_pet_info != null) {
                    for (NetworkData item : petList) item.isSelect = false;
                    petList.get(position).isSelect = true;
                    mainSmallPetAdapter.notifyDataSetChanged();
                    selectPos = position;
                    selectPetRefresh();
                }
            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        binding.listPet.setNestedScrollingEnabled(true);
        binding.listPet.setLayoutManager(new LinearLayoutManager(baseActivity, LinearLayoutManager.HORIZONTAL, false));
        binding.listPet.setAdapter(mainSmallPetAdapter);

        binding.imgSelectPet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isPetPatLogic)return;
                if (selectMyPetInfo != null) {
                    if (selectMyPetInfo.today_pat_info.pat_direct_able_yn.equals("y") &&
                            selectMyPetInfo.today_pat_info.today_pat_complete_yn.equals("n")) {
                        isPetPatLogic = true;
                        NetworkData params = new NetworkData();
                        params.func_type = "pet_pat";
                        params.user_pet_id = selectMyPetInfo.user_pet_id;
                        callRetrofit.pet(NetworkConstant.PET_PAT, params);
                    }
                }
            }
        });

        binding.txtAttendMissionDetail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_ATTEND_REWORD_HISTORY, null,false);
            }
        });



        /*출석 알람 ON/OFF 처리*/
        binding.txtAttendAlarm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showPetPresentAlarm();
            }
        });

        attendAlarmCheck();

        binding.llClosenessMissionInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(closenessMissionInfo == null){
                    DlgClosenessMissionNotReady dlgClosenessMissionNotReady = new DlgClosenessMissionNotReady();
                    dlgClosenessMissionNotReady.setDialogSetting(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {

                        }
                    });
                    baseActivity.dialogShow(dlgClosenessMissionNotReady, "DLG_CLOSENESS_MISSION_NOT_READY");
                    return;
                }
                int missionCycle = TextUtil.getStringToInt(closenessMissionInfo.mission_cycle,-1);
                String missionPetHaveYn = closenessMissionInfo.mission_pet_have_yn;
                if(missionCycle == 1 && missionPetHaveYn.equals("n")){
                    DlgClosenessMissionReword dlgClosenessMissionReword = new DlgClosenessMissionReword();
                    dlgClosenessMissionReword.setDialogSetting(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {

                        }
                    }, closenessMissionInfo);
                    baseActivity.dialogShow(dlgClosenessMissionReword, "DLG_CLOSENESS_MISSION_REWORD");
                }
                if(missionCycle == 2 && missionPetHaveYn.equals("n")){
                    DlgClosenessMissionReword2 dlgClosenessMissionReword = new DlgClosenessMissionReword2();
                    dlgClosenessMissionReword.setDialogSetting(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {

                        }
                    }, closenessMissionInfo);
                    baseActivity.dialogShow(dlgClosenessMissionReword, "DLG_CLOSENESS_MISSION_REWORD");
                }
                if(missionCycle == 3 && missionPetHaveYn.equals("n")){
                    DlgClosenessMissionReword3 dlgClosenessMissionReword = new DlgClosenessMissionReword3();
                    dlgClosenessMissionReword.setDialogSetting(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {

                        }
                    }, closenessMissionInfo);
                    baseActivity.dialogShow(dlgClosenessMissionReword, "DLG_CLOSENESS_MISSION_REWORD");
                }

                if(missionCycle == -1){
                    DlgClosenessMissionHavePet dlgClosenessMissionHavePet = new DlgClosenessMissionHavePet();
                    dlgClosenessMissionHavePet.setDialogSetting(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {

                        }
                    },closenessMissionInfo);
                    baseActivity.dialogShow(dlgClosenessMissionHavePet,"DLG_CLOSENESS_MISSION_HAVE_PET");
                }
            }
        });
         binding.txtClosenessMissionComment.setOnClickListener(new View.OnClickListener() {
             @Override
             public void onClick(View view) {
                 if(closenessMissionInfo == null)return;
                 int missionCycle = TextUtil.getStringToInt(closenessMissionInfo.mission_cycle,-1);
                 String missionPetHaveYn = closenessMissionInfo.mission_pet_have_yn;
                 if(missionCycle>0){
                     if(missionCycle == 1 && missionPetHaveYn.equals("n")){
                         DlgClosenessMissionReword dlgClosenessMissionReword = new DlgClosenessMissionReword();
                         dlgClosenessMissionReword.setDialogSetting(new DialogListener() {
                             @Override
                             public void onSendDlgData(DlgData dlgData) {

                             }
                         }, closenessMissionInfo);
                         baseActivity.dialogShow(dlgClosenessMissionReword, "DLG_CLOSENESS_MISSION_REWORD");
                     }
                     if(missionCycle == 2 && missionPetHaveYn.equals("n")){
                         DlgClosenessMissionReword2 dlgClosenessMissionReword = new DlgClosenessMissionReword2();
                         dlgClosenessMissionReword.setDialogSetting(new DialogListener() {
                             @Override
                             public void onSendDlgData(DlgData dlgData) {

                             }
                         }, closenessMissionInfo);
                         baseActivity.dialogShow(dlgClosenessMissionReword, "DLG_CLOSENESS_MISSION_REWORD");
                     }
                     if(missionPetHaveYn.equals("y")){
                         DlgClosenessMissionHavePet dlgClosenessMissionHavePet = new DlgClosenessMissionHavePet();
                         dlgClosenessMissionHavePet.setDialogSetting(new DialogListener() {
                             @Override
                             public void onSendDlgData(DlgData dlgData) {

                             }
                         },closenessMissionInfo);
                         baseActivity.dialogShow(dlgClosenessMissionHavePet,"DLG_CLOSENESS_MISSION_HAVE_PET");
                     }
                 }



//                 NetworkData params = new NetworkData();
//                 params.func_type = "closeness_mission_reword_info";
//                 callRetrofit.profile(NetworkConstant.PROFILE_CLOSENESS_MISSION_REWORD_INFO, params);
             }
         });

         binding.txtAttendMissionInfo1.setOnClickListener(new View.OnClickListener() {
             @Override
             public void onClick(View view) {
                 if(attendInfo ==null )return;
                 DlgAttendMissionReword dlgAttendMissionReword = new DlgAttendMissionReword();
                 dlgAttendMissionReword.setDialogSetting(new DialogListener() {
                     @Override
                     public void onSendDlgData(DlgData dlgData) {

                     }
                 }, attendMissionInfo, attendInfo.attend_mission_next_cycle);
                 baseActivity.dialogShow(dlgAttendMissionReword,"DLG_ATTEND_MISSION_REWORD" );
             }
         });

        binding.llPetPresentGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(selectMyPetInfo == null)return;
                //리워드를 받지 않았고 수행 완료했을 경우
                if(selectMyPetInfo.today_pat_info == null)return;
                int todayPatCount = TextUtil.getStringToInt(selectMyPetInfo.today_pat_info.today_pat_count,0);
                if(selectMyPetInfo.today_pat_info.reword_revice_yn.equals("n") && todayPatCount>0){
                    showLoading();

                    ProjectManager.showDaroInterstitialAd(baseActivity,
                            "e30f19f0-43f8-4dc2-97dd-3e7aa0c9bc93",
                            "moneyto_aos_interstitial",
                            new DaroInterstitialAdLoaderListener() {
                                @Override
                                public void onAdLoadSuccess(@NonNull DaroInterstitialAd ad, @NonNull DaroAdInfo daroAdInfo) {
                                    ad.setListener(new DaroInterstitialAdListener() {
                                        @Override
                                        public void onShown(@NonNull DaroAdInfo daroAdInfo) {
                                            Debug.showDebug( "interstitial - onShown");
                                        }

                                        @Override
                                        public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
                                            Debug.showDebug( "interstitial - onFailedToShow");
                                            petRewordStart();
                                        }

                                        @Override
                                        public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
                                            Debug.showDebug( "rewarded - onDismiss");
                                            ad.destroy();
                                            petRewordStart();
                                        }

                                        @Override
                                        public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
                                        }

                                        @Override
                                        public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                                        }
                                    });
                                    hideLoading();
                                    ad.show(baseActivity);

                                }

                                @Override
                                public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                                    hideLoading();
                                    Debug.showDebug("interstitial - fail : " + daroAdLoadError.getMessage());
                                    petRewordStart();
                                }
                            });


//                    if(ProjectManager.isDaro()){
//                        ProjectManager.setDaroRewordAd(
//                                baseActivity,
//                                "8ce74931-f024-489f-843b-125e1baa9aff",
//                                "moneyto_aos_rv",
//                                new DaroRewardedAdLoaderListener() {
//                                    @Override
//                                    public void onAdLoadSuccess(@NonNull DaroRewardedAd ad, @NonNull DaroAdInfo daroAdInfo) {
//                                        Debug.showDebug("rewarded - success");
//                                        ad.setListener(new DaroRewardedAdListener() {
//                                            @Override
//                                            public void onShown(@NonNull DaroAdInfo daroAdInfo) {
//                                                Debug.showDebug( "rewarded - onShown");
//                                                hideLoading();
//                                            }
//
//                                            @Override
//                                            public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
//                                                Debug.showDebug( "rewarded - onFailedToShow");
//                                                petRewordStart();
//                                            }
//
//                                            @Override
//                                            public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
//                                                Debug.showDebug( "rewarded - onDismiss");
//                                                ad.destroy();
//                                                petRewordStart();
//                                            }
//
//                                            @Override
//                                            public void onEarnedReward(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroRewardedAd.DaroRewardedItem daroRewardedItem) {
//                                                Debug.showDebug( "rewarded - onEarnedReward");
//                                                // TODO: 여기에서 실제 리워드 지급 처리
//
////
//                                            }
//
//                                            @Override
//                                            public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
//
//                                            }
//
//                                            @Override
//                                            public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {
//
//                                            }
//                                        });
//
//                                        // user_id, custom_data 는 미리 선언된 String 이라고 가정했습니다.
//                                        Daro.INSTANCE.setUserId(
//                                                /* context = */ baseActivity,
//                                                /* userId  = */ ProjectManager.getUserInfo().user_id
//                                        );
//
//                                        ad.setCustomData(ProjectManager.getUserInfo().user_id);
//                                        ad.show(baseActivity);
//                                    }
//
//                                    @Override
//                                    public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
//                                        Debug.showDebug("rewarded - fail : " + daroAdLoadError.getMessage());
//                                        hideLoading();
//                                        petRewordStart();
//                                    }
//                                });
//                    }
//                    else{
//                        baseActivity.loadInterstitialAd(new AdLoadListener() {
//                                                            @Override
//                                                            public void loadComplete() {
//                                                                baseActivity.showInterstitialAd();
//                                                            }
//
//                                                            @Override
//                                                            public void loadFail() {
//                                                                hideLoading();
//                                                                petRewordStart();
//                                                            }
//                                                        },
//                                new FullScreenContentCallback() {
//                                    @Override
//                                    public void onAdClicked() {
//                                        super.onAdClicked();
//                                    }
//
//                                    @Override
//                                    public void onAdDismissedFullScreenContent() {
//                                        super.onAdDismissedFullScreenContent();
//                                        petRewordStart();
//                                    }
//
//                                    @Override
//                                    public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
//                                        super.onAdFailedToShowFullScreenContent(adError);
//                                        petRewordStart();
//                                    }
//
//                                    @Override
//                                    public void onAdImpression() {
//                                        super.onAdImpression();
//                                    }
//
//                                    @Override
//                                    public void onAdShowedFullScreenContent() {
//                                        super.onAdShowedFullScreenContent();
//                                        hideLoading();
//                                    }
//                                });
//                    }

                }
                //수행 완료하지 못했을 경우
                else if(selectMyPetInfo.today_pat_info.reword_revice_yn.equals("n")){
                    DlgPetPatRewordInfo dlgPetPatRewordInfo = new DlgPetPatRewordInfo();
                    dlgPetPatRewordInfo.setDialogSetting(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {

                        }
                    });
                    baseActivity.dialogShow(dlgPetPatRewordInfo,"DLG_PET_PAT_REWORD_INFO");
                }
            }
        });

        /*펫 친밀도 보상*/
        binding.llClosenessMissionPetBg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(closenessMissionInfo == null){
                    DlgClosenessMissionNotReady dlgClosenessMissionNotReady = new DlgClosenessMissionNotReady();
                    dlgClosenessMissionNotReady.setDialogSetting(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {

                        }
                    });
                    baseActivity.dialogShow(dlgClosenessMissionNotReady, "DLG_CLOSENESS_MISSION_NOT_READY");
                }else{
                    if(!TextUtil.isNull(closenessMissionInfo.success_yn) &&
                            closenessMissionInfo.success_yn.equals("y") &&
                            TextUtil.isNull(closenessMissionInfo.reword_type) &&
                            !closenessMissionInfo.mission_cycle.equals("-1")){
                        storyStep = 1;
                        closenessMissionRewordProcess();
                    }
                    if(!TextUtil.isNull(closenessMissionInfo.success_yn) &&
                            closenessMissionInfo.success_yn.equals("y") &&
                            TextUtil.isNull(closenessMissionInfo.reword_type) &&
                            closenessMissionInfo.mission_cycle.equals("-1")){
                        NetworkData params = new NetworkData();
                        params.func_type = "closeness_mission_reword";
                        params.reword_type = "point";
                        callRetrofit.profile(NetworkConstant.PROFILE_CLOSENESS_MISSION_REWORD2, params);
                    }
                }

            }
        });

        binding.txtPetRewordStoryBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isAttendStart){
                    if(storyAttndStep == 5){
                        if(binding.llPetRewordStory.getVisibility() ==View.VISIBLE){
                            binding.llPetRewordStory.setVisibility(View.GONE);
                        }
                        NetworkData params = new NetworkData();
                        params.func_type = "attend_reword";
                        params.attend_mission_id = selectAttendMissionInfo.attend_mission_id;
                        params.attend_day = "30";
                        callRetrofit.profile(NetworkConstant.PROFILE_ATTEND_REWORD, params);
                    }else{
                        storyAttndStep++;
                        attendMissionRewordProcess();
                    }
                }else{
                    if(storyStep == 5){
                        if(binding.llPetRewordStory.getVisibility() ==View.VISIBLE){
                            binding.llPetRewordStory.setVisibility(View.GONE);
                        }
                        NetworkData params = new NetworkData();
                        params.func_type = "closeness_mission_reword";
                        callRetrofit.profile(NetworkConstant.PROFILE_CLOSENESS_MISSION_REWORD, params);
                    }else{
                        storyStep++;
                        closenessMissionRewordProcess();
                    }
                }

            }
        });

        binding.llPetSkin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                NetworkData params = new NetworkData();
                params.func_type = "pet_skin_list";
                params.pet_id = selectPetInfo.pet_id;
                callRetrofit.pet(NetworkConstant.PET_SKIN_LIST, params);
            }
        });



        binding.llAttendMissionRewordGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                if(attendMissionInfo == null)return;
//                if(attendMissionList == null || attendMissionList.size()==0) return;
//                selectAttendMissionInfo = attendMissionInfo;
//                if(!TextUtil.isNull(selectAttendMissionInfo.total_days) &&
//                !TextUtil.isNull(selectAttendMissionInfo.mission_cycle) &&
//                        (
//                                selectAttendMissionInfo.total_days.equals("10")||
//                                        selectAttendMissionInfo.total_days.equals("20")||
//                                        selectAttendMissionInfo.total_days.equals("30")
//                        )){
//                    NetworkData lastHistoryInfo =attendMissionList.get(attendMissionList.size()-1);
//                    if(TextUtil.isNull(lastHistoryInfo.reword_type)){
//                        if(selectAttendMissionInfo.total_days.equals("10") ||
//                                selectAttendMissionInfo.total_days.equals("20")){
//                            //10,20일때만 보상 받기 연동 하기
//                            NetworkData params = new NetworkData();
//                            params.func_type = "attend_reword";
//                            params.attend_mission_id = selectAttendMissionInfo.attend_mission_id;
//                            params.attend_day = selectAttendMissionInfo.total_days;
//                            callRetrofit.profile(NetworkConstant.PROFILE_ATTEND_REWORD, params);
//                        }else{
//                            if(selectAttendMissionInfo.mission_cycle.equals("1")
//                                && selectAttendMissionInfo.pet_receive_able_yn.equals("y")
//                                    && selectAttendMissionInfo.have_tino_yn.equals("n")){
//                                //30일 첫번째 사이클일때
//                                storyAttndStep=1;
//                                attendMissionRewordProcess();
//                            }else{
//                                //30일 첫번째 사이클 이후
//                                NetworkData params = new NetworkData();
//                                params.func_type = "attend_reword";
//                                params.attend_mission_id = selectAttendMissionInfo.attend_mission_id;
//                                params.attend_day = selectAttendMissionInfo.total_days;
//                                callRetrofit.profile(NetworkConstant.PROFILE_ATTEND_REWORD, params);
//                            }
//                        }
//                    }
//                }
            }
        });

        binding.llShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                NetworkData userInfo = ProjectManager.getUserInfo();
                if(userInfo!=null && !TextUtil.isNull(userInfo.deep_link)){
                    kakaoShare();
                }else{
                    NetworkData params = new NetworkData();
                    params.func_type = "make_invite_code";
                    callRetrofit.profile(NetworkConstant.PROFILE_MAKE_INVITE_CODE, params);
                }
            }
        });
        binding.viewTitle.imgShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                NetworkData userInfo = ProjectManager.getUserInfo();
                if(userInfo!=null && !TextUtil.isNull(userInfo.deep_link)){
                    kakaoShare();
                }else{
                    NetworkData params = new NetworkData();
                    params.func_type = "make_invite_code";
                    callRetrofit.profile(NetworkConstant.PROFILE_MAKE_INVITE_CODE, params);
                }

            }
        });

        binding.txtClosenessMission1StepNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.llClosenessMission1StepNext.setVisibility(View.GONE);
            }
        });
        binding.txtClosenessMission2StepNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.llClosenessMission2StepNext.setVisibility(View.GONE);
            }
        });

        binding.img3DdayWarning.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(closenessMissionInfo == null)return;
                String key = "CLOSENESS_KEY_"+closenessMissionInfo.closeness_mission_id;
                PrefUtil.getInstance().putPreference(key,true);
                binding.img3DdayWarning.setVisibility(View.GONE);
            }
        });

        binding.llOneOrHundredGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_ONE_HUNDRED,null,false);
            }
        });


    }

    private void showPetPresentAlarm(){
        DlgPetPresentAlarm dlgPetPresentAlarm = new DlgPetPresentAlarm();
        dlgPetPresentAlarm.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData) {
                if (dlgData == null) return;
                if (dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM) {
                    if (binding.llAttendAlarm.getVisibility() == View.VISIBLE) {
                        binding.llAttendAlarm.setVisibility(View.GONE);
                    }
                    NetworkData params = new NetworkData();
                    params.func_type = "update";
                    params.today_attend_alarm_yn = "y";
                    callRetrofit.profile(NetworkConstant.PROFILE_UPDATE, params);

                    binding.llAttendAlarmResult.setVisibility(View.VISIBLE);
                    Animation animation  = AnimationUtils.loadAnimation(baseActivity, R.anim.ani_fade_in2);
                    binding.llAttendAlarmResult.startAnimation(animation);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            binding.llAttendAlarmResult.setVisibility(View.GONE);
                        }
                    },3000);
                }
            }
        });
        baseActivity.dialogShow(dlgPetPresentAlarm, "DLG_PET_PRESENT_ALARM");
    }


    private void kakaoShare(){
        NetworkData userInfo = ProjectManager.getUserInfo();
        // 콘텐츠 링크 설정
        Link link = new Link(userInfo.deep_link, userInfo.deep_link);
        List<Button> buttons = Arrays.asList(
                new Button("펫 쓰다듬고 매일 보상 받기", link)
        );

        String imageUrl = "https://s3.ap-northeast-2.amazonaws.com/catcit.co.kr/kakao_send.png";

        Content content = new Content(
                "\uD83C\uDF81 매일 펫 쓰다듬고 보상 받기",
                imageUrl,
                link,
                "매일 현금 포인트와 캐릭터 보상이 쏟아져요 연속 출첵으로 보너스 보상까지 추가로 받아요"
        );
        FeedTemplate defaultFeed = new FeedTemplate(content, null, null, buttons);

        if (UserApiClient.getInstance().isKakaoTalkLoginAvailable(baseActivity)) {
            baseActivity.kakaoLink(defaultFeed);
        } else {
            baseActivity.webKakaoLink(defaultFeed);
        }
    }

    private void attendMissionRewordResultPopup(NetworkData info){
        String attendDay = info.attend_day;
        if(attendDay.equals("30")){
            if(info.reword_type.equals("point")){
                DlgAttendMissionRewordPointObtainIng dlgAttendMissionRewordPointObtainIng = new DlgAttendMissionRewordPointObtainIng();
                dlgAttendMissionRewordPointObtainIng.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData== null)return;
                        DlgPetPresentReword dlgPetPresentReword = new DlgPetPresentReword();
                        dlgPetPresentReword.setDialogSetting(new DialogListener() {
                            @Override
                            public void onSendDlgData(DlgData dlgData) {
                                dataUpdate();
                                if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                                    petRewordMore();
                                }
                            }
                        },info, selectAttendMissionInfo);
                        baseActivity.dialogShow(dlgPetPresentReword,"DLG_PET_PRESENT_REWORD");
                    }
                },info);
                baseActivity.dialogShow(dlgAttendMissionRewordPointObtainIng,"DLG_ATTEND_MISSION_REWORD_POINT_OBTAIN_ING");
            }else{
                DlgPetPresentReword dlgPetPresentReword = new DlgPetPresentReword();
                dlgPetPresentReword.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        dataUpdate();
                        if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                            petRewordMore();
                        }
                    }
                },info, selectAttendMissionInfo);
                baseActivity.dialogShow(dlgPetPresentReword,"DLG_PET_PRESENT_REWORD");
            }


        }else{
            DlgPetPresentIng dlgPetPresentIng = new DlgPetPresentIng();
            dlgPetPresentIng.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                        DlgPetPresentReword dlgPetPresentReword = new DlgPetPresentReword();
                        dlgPetPresentReword.setDialogSetting(new DialogListener() {
                            @Override
                            public void onSendDlgData(DlgData dlgData) {
                                dataUpdate();
                                if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                                    petRewordMore();
                                }
                            }
                        },info, attendMissionInfo);
                        baseActivity.dialogShow(dlgPetPresentReword,"DLG_PET_PRESENT_REWORD");
                    }
                }
            });
            if(attendDay.equals("10")) dlgPetPresentIng.setTitle("10일 연속 쓰다듬기 성공!\n특별한 보상이 나오고 있어요");
            if(attendDay.equals("20")) dlgPetPresentIng.setTitle("20일 연속 쓰다듬기 성공!\n특별한 보상이 나오고 있어요");
            if(attendDay.equals("30")) dlgPetPresentIng.setTitle("30일 연속 쓰다듬기 성공!\n특별한 보상이 나오고 있어요");
            baseActivity.dialogShow(dlgPetPresentIng,"DLG_PET_PRESENT_ING");
        }
    }



    /*펫 리워드(보상) 연동 시작*/
    private void petRewordStart() {
        if(selectMyPetInfo == null)return;
        NetworkData params = new NetworkData();
        params.func_type = "pat_reword";
        params.user_pet_id = selectMyPetInfo.user_pet_id;
        callRetrofit.profile(NetworkConstant.PROFILE_PAT_REWORD, params);
    }

    /*펫 리워드(보상) 결과 */
    private void petRewordResultPopup(NetworkData info){
        if(!info.reword_type.equals("point")){
            DlgPetPresentIng dlgPetPresentIng = new DlgPetPresentIng();
            dlgPetPresentIng.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                        DlgPetPresentReword dlgPetPresentReword = new DlgPetPresentReword();
                        dlgPetPresentReword.setDialogSetting(new DialogListener() {
                            @Override
                            public void onSendDlgData(DlgData dlgData) {
                                dataUpdate();
                                if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                                    petRewordMore();
                                }
                            }
                        },info, attendMissionInfo);
                        baseActivity.dialogShow(dlgPetPresentReword,"DLG_PET_PRESENT_REWORD");
                    }
                }
            });
            baseActivity.dialogShow(dlgPetPresentIng,"DLG_PET_PRESENT_ING");
        }else{
//            DlgPetPresentReword dlgPetPresentReword = new DlgPetPresentReword();
//            dlgPetPresentReword.setDialogSetting(new DialogListener() {
//                @Override
//                public void onSendDlgData(DlgData dlgData) {
//                    dataUpdate();
//                    if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
//                        petRewordMore();
//                    }
//                }
//            },info, attendMissionInfo);
//            baseActivity.dialogShow(dlgPetPresentReword,"DLG_PET_PRESENT_REWORD");

            DlgPointObtainNew dlgPointObtainNew = new DlgPointObtainNew();
            dlgPointObtainNew.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    dataUpdate();
                    if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                        petRewordMore();
                    }
                }
            },null);
            info.is_loading_ui = true;
            dlgPointObtainNew.settingMessionInfo(info,attendMissionInfo);
            baseActivity.dialogShow(dlgPointObtainNew,"DLG_POINT_OBTAIN_NEW");

        }
    }

    /*펫 쓰다듬기 랜덤보상 더 받기*/
    private void petRewordMore(){
                showLoading();
        ProjectManager.showDaroInterstitialAd(baseActivity,
                "e30f19f0-43f8-4dc2-97dd-3e7aa0c9bc93",
                "moneyto_aos_interstitial",
                new DaroInterstitialAdLoaderListener() {
                    @Override
                    public void onAdLoadSuccess(@NonNull DaroInterstitialAd ad, @NonNull DaroAdInfo daroAdInfo) {
                        ad.setListener(new DaroInterstitialAdListener() {
                            @Override
                            public void onShown(@NonNull DaroAdInfo daroAdInfo) {
                                Debug.showDebug( "interstitial - onShown");
                            }

                            @Override
                            public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
                                Debug.showDebug( "interstitial - onFailedToShow");
                                NetworkData info = new NetworkData();
                                info.is_google_ad = false;
                                info.is_bonus_fail = true;
                                showFinalPointObtainPopup(info);
                            }

                            @Override
                            public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
                                Debug.showDebug( "rewarded - onDismiss");
                                ad.destroy();
                                NetworkData bonusPointParams = new NetworkData();
                                bonusPointParams.func_type = "get_bonus_point";
                                callRetrofit.marker(NetworkConstant.MARKER_GET_BONUS_POINT, bonusPointParams);
                            }

                            @Override
                            public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
                            }

                            @Override
                            public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                            }
                        });
                        hideLoading();
                        ad.show(baseActivity);

                    }

                    @Override
                    public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                        hideLoading();
                        Debug.showDebug("interstitial - fail : " + daroAdLoadError.getMessage());
                        NetworkData info = new NetworkData();
                        info.is_google_ad = false;
                        info.is_bonus_fail = true;
                        showFinalPointObtainPopup(info);
                    }
                });


//                if(ProjectManager.isDaro()){
//                    ProjectManager.setDaroRewordAd(
//                            baseActivity,
//                            "8ce74931-f024-489f-843b-125e1baa9aff",
//                            "moneyto_aos_rv",
//                            new DaroRewardedAdLoaderListener() {
//                                @Override
//                                public void onAdLoadSuccess(@NonNull DaroRewardedAd ad, @NonNull DaroAdInfo daroAdInfo) {
//                                    Debug.showDebug("rewarded - success");
//                                    ad.setListener(new DaroRewardedAdListener() {
//                                        @Override
//                                        public void onShown(@NonNull DaroAdInfo daroAdInfo) {
//                                            Debug.showDebug( "rewarded - onShown");
//                                            hideLoading();
//                                        }
//
//                                        @Override
//                                        public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
//                                            Debug.showDebug( "rewarded - onFailedToShow");
//                                            NetworkData info = new NetworkData();
//                                            info.is_google_ad = false;
//                                            info.is_bonus_fail = true;
//                                            showFinalPointObtainPopup(info);
//                                        }
//
//                                        @Override
//                                        public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
//                                            Debug.showDebug( "rewarded - onDismiss");
//                                            ad.destroy();
//                                            NetworkData bonusPointParams = new NetworkData();
//                                            bonusPointParams.func_type = "get_bonus_point";
//                                            callRetrofit.marker(NetworkConstant.MARKER_GET_BONUS_POINT, bonusPointParams);
//                                        }
//
//                                        @Override
//                                        public void onEarnedReward(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroRewardedAd.DaroRewardedItem daroRewardedItem) {
//                                            Debug.showDebug( "rewarded - onEarnedReward");
//                                            // TODO: 여기에서 실제 리워드 지급 처리
//
////
//                                        }
//
//                                        @Override
//                                        public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
//
//                                        }
//
//                                        @Override
//                                        public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {
//
//                                        }
//                                    });
//
//                                    // user_id, custom_data 는 미리 선언된 String 이라고 가정했습니다.
//                                    Daro.INSTANCE.setUserId(
//                                            /* context = */ baseActivity,
//                                            /* userId  = */ ProjectManager.getUserInfo().user_id
//                                    );
//
//                                    ad.setCustomData(ProjectManager.getUserInfo().user_id);
//                                    ad.show(baseActivity);
//                                }
//
//                                @Override
//                                public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
//                                    Debug.showDebug("rewarded - fail : " + daroAdLoadError.getMessage());
//                                    hideLoading();
//                                    NetworkData info = new NetworkData();
//                                    info.is_google_ad = false;
//                                    info.is_bonus_fail = true;
//                                    showFinalPointObtainPopup(info);
//                                }
//                            });
//                }
//                else{
//                    baseActivity.loadInterstitialAd(new AdLoadListener() {
//                                                        @Override
//                                                        public void loadComplete() {
//                                                            baseActivity.showInterstitialAd();
//                                                        }
//                                                        @Override
//                                                        public void loadFail() {
//                                                            hideLoading();
//                                                            NetworkData info = new NetworkData();
//                                                            info.is_google_ad = false;
//                                                            info.is_bonus_fail = true;
//                                                            showFinalPointObtainPopup(info);
//                                                        }
//                                                    },
//                            new FullScreenContentCallback() {
//                                @Override
//                                public void onAdClicked() {
//                                    super.onAdClicked();
//                                }
//
//                                @Override
//                                public void onAdDismissedFullScreenContent() {
//                                    super.onAdDismissedFullScreenContent();
//                                    NetworkData bonusPointParams = new NetworkData();
//                                    bonusPointParams.func_type = "get_bonus_point";
//                                    callRetrofit.marker(NetworkConstant.MARKER_GET_BONUS_POINT, bonusPointParams);
//                                }
//
//                                @Override
//                                public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
//                                    super.onAdFailedToShowFullScreenContent(adError);
//                                    NetworkData info = new NetworkData();
//                                    info.is_google_ad = false;
//                                    info.is_bonus_fail = true;
//                                    showFinalPointObtainPopup(info);
//                                }
//
//                                @Override
//                                public void onAdImpression() {
//                                    super.onAdImpression();
//                                }
//
//                                @Override
//                                public void onAdShowedFullScreenContent() {
//                                    super.onAdShowedFullScreenContent();
//                                    hideLoading();
//                                }
//                            });
//                }

    }

    /*펫보내기 포인트 최종 완료 팝업 노출*/
    private void showFinalPointObtainPopup(NetworkData pointInfo){
        DlgPointObtain dlgPointObtain = new DlgPointObtain();
        dlgPointObtain.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData2) {
                Debug.showDebug("---------------------------------DlgPointObtain2");
                if(dlgData2!=null
                        && dlgData2.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                    Debug.showDebug("---------------------------------DlgPointObtain3");
                    if(isSuhoNextPopupShow){
                        Debug.showDebug("---------------------------------DlgPointObtain4");
                        isSuhoNextPopupShow = false;
                        binding.llClosenessMission1StepNext.setVisibility(View.VISIBLE);
                    }
                    if(isSuhoNextPopupShow2){
                        isSuhoNextPopupShow2 = false;
                        binding.llClosenessMission2StepNext.setVisibility(View.VISIBLE);
                    }
                }
            }
        }, pointInfo);
        if(!baseActivity.getSupportFragmentManager().isStateSaved()){
            if (getActivity() != null && !getActivity().isFinishing() && !getActivity().isDestroyed()) {
                baseActivity.dialogShow(dlgPointObtain, "DLG_FINAL_POINT_OBTAIN");
            }
        }
    }



    /*출석 알림 관련 ON/OFF 처리*/
    private void attendAlarmCheck() {
        binding.llAttendAlarm.setVisibility(View.GONE);
        NetworkData userInfo = ProjectManager.getUserInfo();
        if (userInfo == null || TextUtil.isNull(userInfo.today_attend_alarm_yn) || userInfo.today_attend_alarm_yn.equals("n")) {
            binding.llAttendAlarm.setVisibility(View.VISIBLE);
        }

    }

    private  String closenessMissionPetHaveYn;
    private int closenessMissionCycle = 0;
    private void settingSkin(){

        closenessMissionCycle = 0;
        closenessMissionPetHaveYn = "";
        String missionPetHaveYn = "n";
        int missionCycle = 0;
        if(closenessMissionInfo!=null){
            missionCycle =TextUtil.getStringToInt(closenessMissionInfo.mission_cycle, 0);
            closenessMissionCycle = missionCycle;
            closenessMissionPetHaveYn = closenessMissionInfo.mission_pet_have_yn;
            missionPetHaveYn = closenessMissionInfo.mission_pet_have_yn;
        }


        /*UI설정*/
        String pointColor = "";
        if(missionCycle ==1 && missionPetHaveYn.equals("n")){
            binding.llTotal.setBackgroundResource(R.drawable.bg_attend1);
            binding.llClosenessMissionPetBg.setBackgroundResource(R.drawable.bg_attend1_reword);
            binding.txtClosenessMissionDdayInfo.setBackgroundResource(R.drawable.bg_attend1_dday);
            binding.viewClosenessMissionValue.setBackgroundResource(R.drawable.bg_attend1_progress_bar);
            binding.txtClosenessMissionPet.setTextColor(Color.parseColor("#F47046"));
            binding.txtClosenessMissionPet.setBackgroundResource(R.drawable.bg_attend1_pet_name);
            //binding.txtClosenessMissionComment.setTextColor(Color.parseColor("#F47046"));
            binding.txtContinuityAttendCount.setTextColor(Color.parseColor("#F47046"));
            binding.txtSelectPetPatStateComment.setTextColor(Color.parseColor("#F47046"));
            binding.txtPetPresendComment.setBackgroundResource(R.drawable.bg_f47046_r15);
            binding.txtAttendMissionDetail.setBackgroundResource(R.drawable.bg_f47046_r15);
            binding.txtAttendAlarm.setBackgroundResource(R.drawable.bg_f47046_r10);
            binding.txtAttendMissionInfo1.setBackgroundResource(R.drawable.bg_attend1_progress_bar);
            binding.txtAttendMissionInfo2.setBackgroundResource(R.drawable.bg_attend1_progress_bar);
            binding.txtAttendMissionInfo3.setBackgroundResource(R.drawable.bg_attend1_progress_bar);
            binding.imgAttendMissionSuccess.setBackgroundResource(R.drawable.img_reword_touch1);
            pointColor = "#F47046";
        }else if(missionCycle == 2 && missionPetHaveYn.equals("n")){
            binding.llTotal.setBackgroundResource(R.drawable.bg_attend2);
            binding.llClosenessMissionPetBg.setBackgroundResource(R.drawable.bg_attend2_reword);
            binding.txtClosenessMissionDdayInfo.setBackgroundResource(R.drawable.bg_attend2_dday);
            binding.viewClosenessMissionValue.setBackgroundResource(R.drawable.bg_attend2_progress_bar);
            binding.txtClosenessMissionPet.setTextColor(Color.parseColor("#8BCBF1"));
            binding.txtClosenessMissionPet.setBackgroundResource(R.drawable.bg_attend2_pet_name);
            //binding.txtClosenessMissionComment.setTextColor(Color.parseColor("#8BCBF1"));
            binding.txtContinuityAttendCount.setTextColor(Color.parseColor("#8BCBF1"));
            binding.txtSelectPetPatStateComment.setTextColor(Color.parseColor("#8BCBF1"));
            binding.txtPetPresendComment.setBackgroundResource(R.drawable.bg_8bcbf1_r15);
            binding.txtAttendMissionDetail.setBackgroundResource(R.drawable.bg_8bcbf1_r15);
            binding.txtAttendAlarm.setBackgroundResource(R.drawable.bg_8bcbf1_r10);
            binding.txtAttendMissionInfo1.setBackgroundResource(R.drawable.bg_attend2_progress_bar);
            binding.txtAttendMissionInfo2.setBackgroundResource(R.drawable.bg_attend2_progress_bar);
            binding.txtAttendMissionInfo3.setBackgroundResource(R.drawable.bg_attend2_progress_bar);
            binding.imgAttendMissionSuccess.setBackgroundResource(R.drawable.img_reword_touch3);
            pointColor = "#8BCBF1";
        }
        else if(missionCycle == 3 && missionPetHaveYn.equals("n")){
            binding.llTotal.setBackgroundResource(R.drawable.bg_attend3);
            binding.llClosenessMissionPetBg.setBackgroundResource(R.drawable.bg_attend3_reword);
            binding.txtClosenessMissionDdayInfo.setBackgroundResource(R.drawable.bg_attend3_dday);
            binding.viewClosenessMissionValue.setBackgroundResource(R.drawable.bg_attend3_progress_bar);
            binding.txtClosenessMissionPet.setTextColor(Color.parseColor("#B47BE6"));
            binding.txtClosenessMissionPet.setBackgroundResource(R.drawable.bg_attend3_pet_name);
            //binding.txtClosenessMissionComment.setTextColor(Color.parseColor("#8BCBF1"));
            binding.txtContinuityAttendCount.setTextColor(Color.parseColor("#B47BE6"));
            binding.txtSelectPetPatStateComment.setTextColor(Color.parseColor("#B47BE6"));
            binding.txtPetPresendComment.setBackgroundResource(R.drawable.bg_b47be6_r15);
            binding.txtAttendMissionDetail.setBackgroundResource(R.drawable.bg_b47be6_r15);
            binding.txtAttendAlarm.setBackgroundResource(R.drawable.bg_b47be6_r10);
            binding.txtAttendMissionInfo1.setBackgroundResource(R.drawable.bg_attend3_progress_bar);
            binding.txtAttendMissionInfo2.setBackgroundResource(R.drawable.bg_attend3_progress_bar);
            binding.txtAttendMissionInfo3.setBackgroundResource(R.drawable.bg_attend3_progress_bar);
            binding.imgAttendMissionSuccess.setBackgroundResource(R.drawable.img_reword_touch3);
            pointColor = "#B47BE6";
        }
        else{
            binding.llTotal.setBackgroundResource(R.drawable.bg_attend_etc);
            binding.llClosenessMissionPetBg.setBackgroundResource(R.drawable.bg_attend_etc_reword);
            binding.txtClosenessMissionDdayInfo.setBackgroundResource(R.drawable.bg_attend_etc_dday);
            binding.viewClosenessMissionValue.setBackgroundResource(R.drawable.bg_attend_etc_progress_bar);
            binding.txtClosenessMissionPet.setTextColor(Color.parseColor("#FFFFFF"));
            binding.txtClosenessMissionPet.setBackgroundResource(R.drawable.bg_attend_etc_pet_name);
            //binding.txtClosenessMissionComment.setTextColor(Color.parseColor("#2CAFAC"));
            binding.txtContinuityAttendCount.setTextColor(Color.parseColor("#2CAFAC"));
            binding.txtSelectPetPatStateComment.setTextColor(Color.parseColor("#2CAFAC"));
            binding.txtPetPresendComment.setBackgroundResource(R.drawable.bg_2accc8_r15);
            binding.txtAttendMissionDetail.setBackgroundResource(R.drawable.bg_2accc8_r15);
            binding.txtAttendAlarm.setBackgroundResource(R.drawable.bg_2accc8_r10);
            binding.txtAttendMissionInfo1.setBackgroundResource(R.drawable.bg_attend_etc_progress_bar);
            binding.txtAttendMissionInfo2.setBackgroundResource(R.drawable.bg_attend_etc_progress_bar);
            binding.txtAttendMissionInfo3.setBackgroundResource(R.drawable.bg_attend_etc_progress_bar);
            binding.imgAttendMissionSuccess.setBackgroundResource(R.drawable.img_reword_touch2);
            pointColor = "#2CAFAC";

//            if(missionCycle>0 && missionPetHaveYn.equals("y")){
//
//            }

            binding.llClosenessMissionPetBg.setBackgroundResource(R.drawable.bg_attend_reword_have_pet);
            binding.txtClosenessMissionDdayInfo.setBackgroundResource(R.drawable.bg_attend_dday_have_pet);
            binding.viewClosenessMissionValue.setBackgroundResource(R.drawable.bg_attend_progress_bar_have_pet);
            //binding.txtClosenessMissionComment.setTextColor(Color.parseColor("#FCB718"));
            binding.txtClosenessMissionPet.setTextColor(Color.parseColor("#FCB718"));
            binding.txtClosenessMissionPet.setBackgroundResource(R.drawable.bg_attend_have_pet_name);
            binding.txtSelectPetPatStateComment.setTextColor(Color.parseColor("#5D5D5D"));
        }


        /*
        보상관련 문구
         */
        int maxProgress = 200;
        if(closenessMissionInfo!=null){
            if(missionCycle == 3) maxProgress =650;
            if(missionCycle == 2) maxProgress =300;
            if(missionCycle == 1)
                maxProgress =100;
        }
        binding.txtReword4.setText("펫 친밀도가 "+maxProgress+"이 되면 전설의 보상 받아요.");

        TextUtil.setTextViewColorPartial(binding.txtReword1, binding.txtReword1.getText().toString(), "펫이 준비한 선물", pointColor, DefineUtil.lineseedsanskrboldFont, false);
        TextUtil.setTextViewColorPartial(binding.txtReword2, binding.txtReword2.getText().toString(), "보너스 보상", pointColor, DefineUtil.lineseedsanskrboldFont, false);
        TextUtil.setTextViewColorPartial(binding.txtReword3, binding.txtReword3.getText().toString(), "스페셜 보상", pointColor, DefineUtil.lineseedsanskrboldFont, false);
        TextUtil.setTextViewColorPartial(binding.txtReword4, binding.txtReword4.getText().toString(), "전설의 보상", pointColor, DefineUtil.lineseedsanskrboldFont, false);

    }

    /*연속 방문 보너스 보상 설정*/
    private AppCompatTextView[] txtAttendMissionDays;
    private AppCompatImageView[] imgAttendMissionDays;
    private void settingAttendMissionInfo(){

        if(txtAttendMissionDays == null){
            txtAttendMissionDays = new AppCompatTextView[10];
            txtAttendMissionDays[0] = binding.txtAttendMissionDay1;
            txtAttendMissionDays[1] = binding.txtAttendMissionDay2;
            txtAttendMissionDays[2] = binding.txtAttendMissionDay3;
            txtAttendMissionDays[3] = binding.txtAttendMissionDay4;
            txtAttendMissionDays[4] = binding.txtAttendMissionDay5;
            txtAttendMissionDays[5] = binding.txtAttendMissionDay6;
            txtAttendMissionDays[6] = binding.txtAttendMissionDay7;
            txtAttendMissionDays[7] = binding.txtAttendMissionDay8;
            txtAttendMissionDays[8] = binding.txtAttendMissionDay9;
            txtAttendMissionDays[9] = binding.txtAttendMissionDay10;
        }
        if(imgAttendMissionDays == null){
            imgAttendMissionDays = new AppCompatImageView[10];
            imgAttendMissionDays[0] = binding.imgAttendMissionDay1;
            imgAttendMissionDays[1] = binding.imgAttendMissionDay2;
            imgAttendMissionDays[2] = binding.imgAttendMissionDay3;
            imgAttendMissionDays[3] = binding.imgAttendMissionDay4;
            imgAttendMissionDays[4] = binding.imgAttendMissionDay5;
            imgAttendMissionDays[5] = binding.imgAttendMissionDay6;
            imgAttendMissionDays[6] = binding.imgAttendMissionDay7;
            imgAttendMissionDays[7] = binding.imgAttendMissionDay8;
            imgAttendMissionDays[8] = binding.imgAttendMissionDay9;
            imgAttendMissionDays[9] = binding.imgAttendMissionDay10;

        }

        int index=0;
        for (AppCompatImageView imageView : imgAttendMissionDays){
            if(index<9){
                if(closenessMissionCycle==1 && closenessMissionPetHaveYn.equals("n")){
                    imageView.setBackgroundResource(R.drawable.img_reward_check1);
                }else if(closenessMissionCycle==2 && closenessMissionPetHaveYn.equals("n")){
                    imageView.setBackgroundResource(R.drawable.img_reward_check2);
                }else if(closenessMissionCycle==3 && closenessMissionPetHaveYn.equals("n")){
                    imageView.setBackgroundResource(R.drawable.img_reward_check3_1);
                }
                else{
                    imageView.setBackgroundResource(R.drawable.img_reward_check3);
                }
            }
            index++;
        }


        int totalDays = 0;
        if(attendMissionInfo!=null){
            totalDays = TextUtil.getStringToInt(attendMissionInfo.total_days,0);
        }
        int goalDays = 10;
        if(totalDays>10)goalDays = 20;
        if(totalDays>20)goalDays = 30;

        binding.txtAttendMissionTitle.setText("연속 "+goalDays+"일 도전 중");
        binding.imgAttendMissionSuccess.setVisibility(View.INVISIBLE);

        int startDay = goalDays -10;
        for(int cnt = startDay; cnt < goalDays; cnt++){
//            Debug.showDebug("-------------------->>"+(cnt+1));
            String day = ""+(cnt+1);
            txtAttendMissionDays[cnt%10].setText(""+day+"일");
            imgAttendMissionDays[cnt%10].setVisibility(View.GONE);

            if(attendMissionList!=null){
                NetworkData historyData = null;
                for (NetworkData item: attendMissionList){
                    if(item.day.equals(day)){
                        historyData = item;
                        break;
                    }
                }
                if(historyData!=null){
                    imgAttendMissionDays[cnt%10].setVisibility(View.VISIBLE);
                    if((""+goalDays).equals(day)){
                        if(TextUtil.isNull(historyData.reword_type)){
                            binding.imgAttendMissionSuccess.setVisibility(View.VISIBLE);
                        }
                    }
                }

            }
        }

        int attendMissionCycle = 1;
        if(attendMissionInfo!=null && !TextUtil.isNull(attendMissionInfo.mission_cycle)){
            attendMissionCycle = TextUtil.getStringToInt(attendMissionInfo.mission_cycle,1);
        }
        binding.llAttendMission30Recycle1.setVisibility(View.GONE);
        binding.llAttendMission30Recycle2.setVisibility(View.GONE);
        if(attendMissionCycle == 1){
            binding.llAttendMission30Recycle1.setVisibility(View.VISIBLE);
        }else{
            binding.llAttendMission30Recycle2.setVisibility(View.VISIBLE);
        }

    }

    /*친밀도 설정*/
    private NetworkData missionPetInfo;
    private void settingClosenessMissionInfo(){

        binding.llClosenessMissionProgress.setVisibility(View.GONE);
        binding.txtClosenessMissionNotComment.setVisibility(View.GONE);
        binding.txtClosenessQuestion.setVisibility(View.GONE);
        binding.txtClosenessMissionPet.setText(null);
        binding.txtClosenessMissionComment.setText(null);
        binding.imgClosenessMissionPet.setBackgroundResource(0);
        binding.imgClosenessMissionPet.setImageBitmap(null);
        binding.imgClosenessMissionPet2.setBackgroundResource(0);
        binding.imgClosenessMissionPet2.setImageBitmap(null);
        binding.imgClosenessMissionPet.setVisibility(View.GONE);
        binding.imgClosenessMissionPet2.setVisibility(View.GONE);

        binding.txtClosenessMissionDdayInfo.setVisibility(View.GONE);
        binding.txtClosenessMissionProgressValue.setText(null);
        binding.img3DdayWarning.setVisibility(View.GONE);





        if(closenessMissionInfo!=null){

            binding.txtClosenessMissionDdayInfo.setVisibility(View.VISIBLE);
            binding.llClosenessMissionProgress.setVisibility(View.VISIBLE);
            int missionCycle =TextUtil.getStringToInt(closenessMissionInfo.mission_cycle, -1);
            String missionPetHaveYn = closenessMissionInfo.mission_pet_have_yn;
            double progress =TextUtil.getStringToDouble(closenessMissionInfo.progress, 0);

            missionPetInfo = null;
            for(NetworkData petInfo : petList){
                if(petInfo.pet_id.equals(closenessMissionInfo.mission_pet_id)){
                    missionPetInfo = petInfo;
                    break;
                }
            }


            if(missionPetInfo!=null){
                if(missionPetHaveYn.equals("n")){
                    if(missionCycle == 1){
                        binding.imgClosenessMissionPet.setVisibility(View.VISIBLE);
                        binding.imgClosenessMissionPet.setBackgroundResource(R.drawable.img_reword_pet_pini);
                    }else if(missionCycle == 2){
                        binding.imgClosenessMissionPet.setVisibility(View.VISIBLE);
                        binding.imgClosenessMissionPet.setBackgroundResource(R.drawable.img_reword_pet_suho);
                    }else if(missionCycle == 3){
                        binding.imgClosenessMissionPet.setVisibility(View.VISIBLE);
                        binding.imgClosenessMissionPet.setBackgroundResource(R.drawable.img_reword_pet_unicorn);
                    }
                }
            }else{
                binding.imgClosenessMissionPet.setVisibility(View.VISIBLE);
                binding.imgClosenessMissionPet.setBackgroundResource(R.drawable.img_point03_have_pet);
            }

            int maxProgress = 200;
            if(missionCycle == 3) maxProgress =650;
            if(missionCycle == 2) maxProgress =300;
            if(missionCycle == 1)maxProgress =100;
            if(progress>=maxProgress) {
                if(missionCycle>0){
                    binding.txtClosenessMissionPet.setText("터치해서 획득");
                    binding.txtClosenessMissionComment.setText("펫 친밀도 채우고 "+missionPetInfo.name+" 받기");
                }else{
                    binding.txtClosenessMissionPet.setText("터치해서 획득");
                    binding.txtClosenessMissionComment.setText("펫 친밀도 채우고 100P 받기");
                }
                binding.llClosenessMissionPetBg.setSelected(true);
                binding.txtClosenessMissionDdayInfo.setText("미션 성공!");
            }
            else {
                if(missionCycle>0){
                    binding.txtClosenessMissionPet.setText("전설의 펫 "+missionPetInfo.name);
                    binding.txtClosenessMissionComment.setText("펫 친밀도 채우고 "+missionPetInfo.name+" 받기");
                }else{
                    binding.txtClosenessMissionPet.setText("보너스 100P");
                    binding.txtClosenessMissionComment.setText("펫 친밀도 채우고 100P 받기");
                }

                binding.llClosenessMissionPetBg.setSelected(false);
                String currdate = TimeUtil.calToDateString(Calendar.getInstance(),"yyyy-MM-dd");
                long dday = TimeUtil.differDay(closenessMissionInfo.end_date, currdate);
                if(dday ==0){
                    binding.txtClosenessMissionDdayInfo.setText("오늘 마감");
                }else{
                    binding.txtClosenessMissionDdayInfo.setText("남은 시간 "+dday+"일");
                }

                if(dday<=3){
                    String key = "CLOSENESS_KEY_"+closenessMissionInfo.closeness_mission_id;
                    boolean isHidden = PrefUtil.getInstance().getBooleanPreference(key);
                    if(!isHidden){
                        binding.img3DdayWarning.setVisibility(View.VISIBLE);
                    }
                }

            }

            binding.txtClosenessMissionProgressValue.setText(TextUtil.formatDecimal(progress)+"/"+maxProgress);

            int progressWidth = (int) (DefineUtil.PHONE_W - DefineUtil.DESTINY * 218);
            int currentWidth = (int) ((progressWidth * progress) / maxProgress);
            Debug.showDebug("------------------>>"+ progressWidth);
            Debug.showDebug("------------------>>"+ currentWidth);
            if(currentWidth<0)currentWidth = 0;
            if(currentWidth>progressWidth) currentWidth = progressWidth;

            FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) binding.viewClosenessMissionValue.getLayoutParams();
            layoutParams.width = currentWidth;
            binding.viewClosenessMissionValue.setLayoutParams(layoutParams);

        }else{
            binding.txtClosenessMissionPet.setText("준비 중");
            binding.txtClosenessMissionNotComment.setVisibility(View.VISIBLE);
            binding.txtClosenessQuestion.setVisibility(View.VISIBLE);
        }








    }



    @Override
    public void onResume() {
        super.onResume();

    }

    @Override
    public void onStart() {
        super.onStart();
        dataUpdate();
    }

    @Override
    public void dataUpdate() {

        NetworkData params = new NetworkData();
        params.func_type = "attend_info";
        callRetrofit.profile(NetworkConstant.PROFILE_ATTEND_INFO, params);


    }

    @Override
    public void uiRefresh() {


        settingSkin();
        settingClosenessMissionInfo();
        settingAttendMissionInfo();

        int bgRes = R.drawable.bg_pet_small2;
        if(closenessMissionCycle == 1 && closenessMissionPetHaveYn.equals("n")) bgRes = R.drawable.bg_pet_small;
        if(closenessMissionCycle == 2 && closenessMissionPetHaveYn.equals("n")) bgRes = R.drawable.bg_pet_small1;
        if(closenessMissionCycle == 3 && closenessMissionPetHaveYn.equals("n")) bgRes = R.drawable.bg_pet_small3;
        mainSmallPetAdapter.setBg(bgRes);
        mainSmallPetAdapter.setArrayList(petList);
        mainSmallPetAdapter.notifyDataSetChanged();

        selectPetRefresh();
        binding.txtContinuityAttendCount.setText(null);
        binding.txtContinuityAttendCount.setText("0일째");
        if (attendInfo!=null && !TextUtil.isNull(attendInfo.total_attendance_days)) {
            binding.txtContinuityAttendCount.setText(attendInfo.total_attendance_days + "일째");
        }



    }


    private void selectPetRefresh() {
        NetworkData petInfo = null;
        selectMyPetInfo = null;
        selectPetInfo = null;
        for (NetworkData item : petList) {
            if (item.isSelect) {
                selectMyPetInfo = item.my_pet_info;
                selectPetInfo = item;
                petInfo = item;
                break;
            }
        }

        endCountdown();
        binding.txtPetSkin.setText(null);
        binding.txtSelectPetPatStateComment.setText(null);
        binding.txtPetPresendComment.setText(null);
        binding.imgSelectPet.setImageBitmap(null);
        binding.llAblePatState.setVisibility(View.GONE);
        binding.llNoAblePatState.setVisibility(View.GONE);
        binding.imgPetPatPresentComplete.setVisibility(View.GONE);
        if (selectMyPetInfo != null) {
            binding.txtPetSkin.setText(petInfo.name + " 스킨");
            setPrgressBg(petInfo.main_color);
            binding.txtPetPresendComment.setText(petInfo.name + "의 선물");
            binding.imgPetPresendComment.setBackgroundResource(R.drawable.img_gift);
            NetworkData todayPatInfo = selectMyPetInfo.today_pat_info;

            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) binding.llPetStateDetail.getLayoutParams();

            if (!TextUtil.isNull(todayPatInfo.pat_direct_able_yn)
                    && todayPatInfo.pat_direct_able_yn.equals("y")) {
                binding.llAblePatState.setVisibility(View.VISIBLE);

                params.topMargin = (int) (DefineUtil.DESTINY * 240);
                binding.llPetStateDetail.setLayoutParams(params);

                Picasso.get().load(selectMyPetInfo.basic_image_path_no_bg).into(binding.imgSelectPet);
                if (todayPatInfo.today_pat_count.equals("0")) {
                    binding.txtAblePatState.setText("저를 쓰다듬으면 선물을 열 수 있어요!");
                } else {
                    binding.txtAblePatState.setText("저를 쓰다듬고 친밀도를 더 올려주세요!");
                }
                binding.txtSelectPetPatStateComment.setText("펫을 눌러 쓰다듬기 [" + todayPatInfo.today_pat_count + "/4]");
            }
            else {
                params.topMargin = (int) (DefineUtil.DESTINY * 245);
                binding.llPetStateDetail.setLayoutParams(params);

                binding.llNoAblePatState.setVisibility(View.VISIBLE);
                Picasso.get().load(selectMyPetInfo.smile_image_path_no_bg).into(binding.imgSelectPet);
                if (!TextUtil.isNull(todayPatInfo.next_pat_able_date)) {
                    binding.txtNoAblePatState.setText("쓰담쓰담 감사해요!\n저를 쓰다듬을 때마다 친밀도가 올라요");
                    binding.txtSelectPetPatStateComment.setText("다음 쓰다듬기까지 19:29 남음 [" + todayPatInfo.today_pat_count + "/4]");
                    startCountdown();
                } else {
                    binding.txtSelectPetPatStateComment.setText("내일 다시 쓰다듬기 [" + todayPatInfo.today_pat_count + "/4]");
                    binding.txtNoAblePatState.setText("쓰담쓰담 감사해요!\n오늘 친밀도가 최대로 올랐어요.");
                }
            }

            if(todayPatInfo.reword_revice_yn.equals("y")){
                binding.imgPetPresendComment.setBackgroundResource(R.drawable.img_gift_complete);
                binding.txtPetPresendComment.setBackgroundResource(R.drawable.bg_929292_r15);
                binding.txtPetPresendComment.setText("내일 다시 만나요");
            }else{
                String missionPetHaveYn = "n";
                int missionCycle = 0;
                if(closenessMissionInfo!=null){
                    missionCycle =TextUtil.getStringToInt(closenessMissionInfo.mission_cycle, 0);
                    closenessMissionCycle = missionCycle;
                    missionPetHaveYn = closenessMissionInfo.mission_pet_have_yn;
                }


                if(missionCycle==1 && missionPetHaveYn.equals("n"))binding.txtPetPresendComment.setBackgroundResource(R.drawable.bg_f47046_r15);
                else if(missionCycle==2  && missionPetHaveYn.equals("n"))binding.txtPetPresendComment.setBackgroundResource(R.drawable.bg_8bcbf1_r15);
                else if(missionCycle==3  && missionPetHaveYn.equals("n"))binding.txtPetPresendComment.setBackgroundResource(R.drawable.bg_b47be6_r15);
                else binding.txtPetPresendComment.setBackgroundResource(R.drawable.bg_2accc8_r15);

                int todayPatCount = TextUtil.getStringToInt(todayPatInfo.today_pat_count,0);
                if(todayPatCount>0){
                    binding.imgPetPatPresentComplete.setVisibility(View.VISIBLE);
                    binding.imgPetPresendComment.setBackgroundResource(R.drawable.img_gift_reword_able);
                }
            }
        }

    }

    @Override
    public void onBack() {

    }

    @Override
    public void onNetworkStart(int networkCode) {
        if (networkCode != NetworkConstant.PROFILE_UPDATE) {
            super.onNetworkStart(networkCode);
        }


    }


    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);
        if (networkCode == NetworkConstant.PROFILE_ATTEND_INFO) {

            attendInfo = resultData.data;
            attendMissionInfo = attendInfo.attend_mission_info;
            attendMissionList = attendInfo.attend_mission_list;


            closenessMissionInfo = attendInfo.closeness_mission_info;
            petList = attendInfo.pet_list;
            for (NetworkData item : petList) item.isSelect = false;
            petList.get(selectPos).isSelect = true;
            uiRefresh();
            if(isPetPatLogic) isPetPatLogic = false;
        }
        else if (networkCode == NetworkConstant.PET_PAT) {
            dataUpdate();

            //--------------------------------------------------->> 금일 출석체크 푸시 알림 유도 START
            if(binding.llAttendAlarm.getVisibility() == View.VISIBLE){
                String savedDate = PrefUtil.getInstance().getStringPreference(DefineUtil.PREFKEY.PET_PRESENT_ALARM_DATE);
                String todayDate = TimeUtil.calToDateString(Calendar.getInstance());
                if(TextUtil.isNull(savedDate) || !savedDate.equals(todayDate)){
                    PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PET_PRESENT_ALARM_DATE, todayDate);
                    showPetPresentAlarm();
                }
            }
            //--------------------------------------------------->> 금일 출석체크 푸시 알림 유도 END

            if(selectMyPetInfo!=null && resultData.data!=null){
                selectMyPetInfo.add_value = resultData.data.add_value;
                selectMyPetInfo.total_value = resultData.data.total_value;
                DlgPetPatComplete dlgPetPatComplete = new DlgPetPatComplete();
                dlgPetPatComplete.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {

                    }
                },selectMyPetInfo);
                baseActivity.dialogShow(dlgPetPatComplete,"DLG_PET_PAT_COMPLETE");
            }


        } else if (networkCode == NetworkConstant.PROFILE_UPDATE) {
            ProjectManager.saveNetworkUserInfo(resultData);
            attendAlarmCheck();
        } else if(networkCode == NetworkConstant.PROFILE_PAT_REWORD){
            petRewordResultPopup(resultData.data);
        }
        else if(networkCode == NetworkConstant.MARKER_GET_BONUS_POINT){
            resultData.data.is_google_ad = false;
            resultData.data.is_bonus_point = true;
            showFinalPointObtainPopup(resultData.data);
        }
        else if(networkCode == NetworkConstant.PROFILE_CLOSENESS_MISSION_REWORD_INFO){
//            DlgClosenessMissionReword dlgClosenessMissionReword = new DlgClosenessMissionReword();
//            dlgClosenessMissionReword.setDialogSetting(new DialogListener() {
//                @Override
//                public void onSendDlgData(DlgData dlgData) {
//
//                }
//            },rewordPetInfo, closenessMissionInfo);
//            baseActivity.dialogShow(dlgClosenessMissionReword, "DLG_CLOSENESS_MISSION_REWORD");
//            closenessMissionRewordProcess();
        }else if(networkCode == NetworkConstant.PROFILE_CLOSENESS_MISSION_REWORD){
            dataUpdate();
            int missionCycle = TextUtil.getStringToInt(closenessMissionInfo.mission_cycle,-1);
            if(missionCycle == 1 )isSuhoNextPopupShow = true;
            if(missionCycle == 2 )isSuhoNextPopupShow2 = true;

            if(missionCycle == 1){
                // 보상처리
                DlgClosenessMissionRewordFinal dlgClosenessMissionRewordFinal = new DlgClosenessMissionRewordFinal();
                dlgClosenessMissionRewordFinal.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                            petRewordMore();
                        }
                        if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                            isSuhoNextPopupShow = false;
                            binding.llClosenessMission1StepNext.setVisibility(View.VISIBLE);
                        }
                    }
                }, closenessMissionInfo);
                baseActivity.dialogShow(dlgClosenessMissionRewordFinal,"DLG_CLOSENESS_MISSION_REWORD_FINAL");
            }
            if(missionCycle == 2){
                // 보상처리
                DlgClosenessMissionRewordFinal2 dlgClosenessMissionRewordFinal = new DlgClosenessMissionRewordFinal2();
                dlgClosenessMissionRewordFinal.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                            petRewordMore();
                        }if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                            isSuhoNextPopupShow2 = false;
                            binding.llClosenessMission2StepNext.setVisibility(View.VISIBLE);
                        }
                    }
                }, closenessMissionInfo);
                baseActivity.dialogShow(dlgClosenessMissionRewordFinal,"DLG_CLOSENESS_MISSION_REWORD_FINAL2");
            }
            if(missionCycle == 3){
                // 보상처리
                DlgClosenessMissionRewordFinal3 dlgClosenessMissionRewordFinal = new DlgClosenessMissionRewordFinal3();
                dlgClosenessMissionRewordFinal.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                            petRewordMore();
                        }
                    }
                }, closenessMissionInfo);
                baseActivity.dialogShow(dlgClosenessMissionRewordFinal,"DLG_CLOSENESS_MISSION_REWORD_FINAL2");
            }

        }
        else if(networkCode == NetworkConstant.PROFILE_CLOSENESS_MISSION_REWORD2){
            /*친밀도 포인트 리워드 지급 후 노출되는 팝업*/
            /*현재 친밀도 체크*/
            int missionCycle  = 1;
            if(closenessMissionInfo!=null
                    && !TextUtil.isNull(closenessMissionInfo.mission_cycle))missionCycle = TextUtil.getStringToInt(closenessMissionInfo.mission_cycle,-1);
            if(missionCycle == 1)isSuhoNextPopupShow = true;
            if(missionCycle == 2)isSuhoNextPopupShow2 = true;

//            DlgPetPresentReword dlgPetPresentReword = new DlgPetPresentReword();
//            dlgPetPresentReword.setDialogSetting(new DialogListener() {
//                @Override
//                public void onSendDlgData(DlgData dlgData) {
//
//
//                    /*출석정보 업데이트*/
//                    dataUpdate();
//
//                    /*랜덤보상 더받기*/
//                    if(dlgData!=null
//                            && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
//                        petRewordMore();
//                    }
//
//                    /*기본보상만 받기*/
//                    if(dlgData!=null
//                            && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
//                        if(isSuhoNextPopupShow){
//                            isSuhoNextPopupShow = false;
//                            binding.llClosenessMission1StepNext.setVisibility(View.VISIBLE);
//                        }
//                        if(isSuhoNextPopupShow2){
//                            isSuhoNextPopupShow2 = false;
//                            binding.llClosenessMission2StepNext.setVisibility(View.VISIBLE);
//                        }
//                    }
//                }
//            },resultData.data, closenessMissionInfo);
//            baseActivity.dialogShow(dlgPetPresentReword,"DLG_PET_PRESENT_REWORD");


            DlgPointObtainNew dlgPointObtainNew = new DlgPointObtainNew();
            dlgPointObtainNew.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    /*출석정보 업데이트*/
                    dataUpdate();

                    /*랜덤보상 더받기*/
                    if(dlgData!=null
                            && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                        petRewordMore();
                    }

                    /*기본보상만 받기*/
                    if(dlgData!=null
                            && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                        if(isSuhoNextPopupShow){
                            isSuhoNextPopupShow = false;
                            binding.llClosenessMission1StepNext.setVisibility(View.VISIBLE);
                        }
                        if(isSuhoNextPopupShow2){
                            isSuhoNextPopupShow2 = false;
                            binding.llClosenessMission2StepNext.setVisibility(View.VISIBLE);
                        }
                    }
                }
            },null);
            dlgPointObtainNew.settingMessionInfo(resultData.data,closenessMissionInfo);
            baseActivity.dialogShow(dlgPointObtainNew,"DLG_POINT_OBTAIN_NEW");
            dataUpdate();


        }
        else if(networkCode == NetworkConstant.PET_SKIN_LIST){
            DlgAttendPetSkinList dlgAttendPetSkinList =  new DlgAttendPetSkinList();
            dlgAttendPetSkinList.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    if(dlgData == null)return;
                    if(dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                        NetworkData selectSkin = dlgData.selectData;
                        if(selectSkin.new_payment_able_yn.equals("y")){
                            //구매페이지로 이동 처리
                            baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.PRODUCT_DETAIL,selectSkin,false);
                        }else if(selectSkin.current_select_yn.equals("n")){
                            //스킨 변경
                            NetworkData params = new NetworkData();
                            params.func_type = "pet_skin_change";
                            params.user_pet_id = selectMyPetInfo.user_pet_id;
                            params.pet_image_id = selectSkin.pet_image_id;
                            callRetrofit.pet(NetworkConstant.PET_SKIN_CHANGE, params);
                        }

                    }
                }
            }, resultData.list);
            baseActivity.dialogShow(dlgAttendPetSkinList, "DLG_ATTEND_SKIN_LIST");
        }
        else if(networkCode == NetworkConstant.PET_SKIN_CHANGE){
            dataUpdate();
        }
        else if(networkCode == NetworkConstant.PROFILE_ATTEND_REWORD){
            attendMissionRewordResultPopup(resultData.data);
        }
        else if(networkCode == NetworkConstant.PROFILE_MAKE_INVITE_CODE){
            ProjectManager.saveNetworkUserInfo(resultData);
            kakaoShare();
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);
        if(networkCode == NetworkConstant.PROFILE_PAT_REWORD){
            Debug.showToast(baseActivity, resultData.error_message);
        }else if (networkCode == NetworkConstant.PET_PAT) {
            if(resultData.result_code == NetworkConstant.ResultCode.RESULT_NO_PAT_TIME){
                DlgTodayNoPetPat dlgTodayNoPetPat = new DlgTodayNoPetPat();
                dlgTodayNoPetPat.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {

                    }
                });
                baseActivity.dialogShow(dlgTodayNoPetPat,"DLG_TODAY_NO_PET_PAT");
            }else{
                if(!TextUtil.isNull(resultData.error_message)){
                    Debug.showToast(baseActivity,resultData.error_message);
                }
            }
        }

    }

    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.ATTEND_HISTORY_GO){
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    selectAttendMissionInfo = (NetworkData) event.getData();
                    if(!TextUtil.isNull(selectAttendMissionInfo.total_days) &&
                            !TextUtil.isNull(selectAttendMissionInfo.mission_cycle) &&
                            (
                                    selectAttendMissionInfo.day.equals("10")||
                                            selectAttendMissionInfo.day.equals("20")||
                                            selectAttendMissionInfo.day.equals("30")
                            )){
                        if(TextUtil.isNull(selectAttendMissionInfo.reword_type)){
                            if(selectAttendMissionInfo.day.equals("10") ||
                                    selectAttendMissionInfo.day.equals("20")){
                                //10,20일때만 보상 받기 연동 하기
                                NetworkData params = new NetworkData();
                                params.func_type = "attend_reword";
                                params.attend_mission_id = selectAttendMissionInfo.attend_mission_id;
                                params.attend_day = selectAttendMissionInfo.day;
                                callRetrofit.profile(NetworkConstant.PROFILE_ATTEND_REWORD, params);
                            }else{
                                if(selectAttendMissionInfo.mission_cycle.equals("1")
                                        && selectAttendMissionInfo.pet_receive_able_yn.equals("y")
                                        && selectAttendMissionInfo.have_tino_yn.equals("n")){
                                    //30일 첫번째 사이클일때
                                    storyAttndStep=1;
                                    attendMissionRewordProcess();
                                }else{
                                    //30일 첫번째 사이클 이후
                                    NetworkData params = new NetworkData();
                                    params.func_type = "attend_reword";
                                    params.attend_mission_id = selectAttendMissionInfo.attend_mission_id;
                                    params.attend_day = selectAttendMissionInfo.day;
                                    callRetrofit.profile(NetworkConstant.PROFILE_ATTEND_REWORD, params);
                                }
                            }
                        }
                    }
                }
            },1000);

        }
    }


    //
    private CountDownTimer countDownTimer;

    public void endCountdown() {
        if (countDownTimer != null) countDownTimer.cancel();
        countDownTimer = null;
        isCountDown = false;
    }
    private boolean isCountDown = false;
    public void startCountdown() {
        if(isCountDown)return;

        if (selectMyPetInfo == null) return;
        isCountDown = true;
        if (countDownTimer != null) countDownTimer.cancel();
        countDownTimer = null;

        String currdate = TimeUtil.calToDateString(Calendar.getInstance(), "yyyy-MM-dd HH:mm:ss");
        NetworkData todayPatInfo = selectMyPetInfo.today_pat_info;
        long sec = TimeUtil.differSec(todayPatInfo.next_pat_able_date, currdate);

        // 3초부터 시작, 1초 간격으로 tick
        countDownTimer = new CountDownTimer(sec * 1000, 1000) { // 총 3초, 1초 간격
            @Override
            public void onTick(long millisUntilFinished) {
                int secondsRemaining = (int) (millisUntilFinished / 1000); // 남은 초수 계산
                //Debug.showDebug("--------------------->>" + secondsRemaining);
                onCountdownTick(secondsRemaining); // 각 단계 처리
            }

            @Override
            public void onFinish() {
                onCountdownFinished(); // 카운트다운 완료 처리
            }
        };

        countDownTimer.start();
    }

    private void onCountdownTick(int totalSeconds) {
        if (selectMyPetInfo == null) return;
        NetworkData todayPatInfo = selectMyPetInfo.today_pat_info;
        // 각 초마다 처리할 작업
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        String remainTime = String.format("%02d:%02d", minutes, seconds);
        binding.txtSelectPetPatStateComment.setText("다음 쓰다듬기까지 " + remainTime + " 남음 [" + todayPatInfo.today_pat_count + "/4]");

        String pointColor = "";
        int missionCycle = 0;
        String missionPetHaveYn = "n";
        if(closenessMissionInfo!=null){
            missionCycle =TextUtil.getStringToInt(closenessMissionInfo.mission_cycle, 0);
            closenessMissionCycle = missionCycle;
            missionPetHaveYn =closenessMissionInfo.mission_pet_have_yn;
        }
        if(missionCycle==1 && missionPetHaveYn.equals("n"))pointColor = "#FF3E00";
        else if(missionCycle==2 && missionPetHaveYn.equals("n"))pointColor = "#00A0FF";
        else if(missionCycle==3 && missionPetHaveYn.equals("n"))pointColor = "#8800FF";
        else {
            pointColor = "#198783";
            if(missionCycle>0) pointColor = "#3F3F3F";
        }

        TextUtil.setTextViewColorPartial(binding.txtSelectPetPatStateComment, binding.txtSelectPetPatStateComment.getText().toString(),
                remainTime + " 남음", pointColor, DefineUtil.lineseedsanskrboldFont, false);
    }

    private void onCountdownFinished() {
        // 카운트다운 완료 시 실행할 작업
        if (selectMyPetInfo == null) return;
        selectMyPetInfo.today_pat_info.pat_direct_able_yn = "y";
        selectPetRefresh();
    }


    private void setPrgressBg(String color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE); // 사각형 모양 설정
        drawable.setColor(Color.parseColor(color)); // 배경색 설정 (0xFF + 색상 코드)
        drawable.setCornerRadius(DefineUtil.DESTINY * 15); // 모서리를 둥글게 설정 (반지름)

        binding.llPetSkin.setBackground(drawable);

    }

    private GradientDrawable setPrgressBg(String color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE); // 사각형 모양 설정
        drawable.setColor(Color.parseColor(color)); // 배경색 설정 (0xFF + 색상 코드)
        drawable.setCornerRadius(DefineUtil.DESTINY * radius); // 모서리를 둥글게 설정 (반지름)

        return drawable;

    }



    ///--------------------------------------->>>>>>>>>>> 친밀도 보상 시작
    private int storyStep = 1;
    private NetworkData patMaxPetInfo;
    private void closenessMissionRewordProcess(){
        isAttendStart = false;
        NetworkData userInfo = ProjectManager.getUserInfo();
        if(closenessMissionInfo == null)return;
        int missionCycle = TextUtil.getStringToInt(closenessMissionInfo.mission_cycle,0);
        if(patMaxPetInfo== null){
            for(NetworkData item: petList){
                if(item.my_pet_info!=null){
                    if(patMaxPetInfo == null){
                        patMaxPetInfo = item;
                    }else{
                        int count = TextUtil.getStringToInt(item.my_pet_info.total_pat_count,0);
                        int count2 = TextUtil.getStringToInt(patMaxPetInfo.my_pet_info.total_pat_count,0);
                        if(count>count2){
                            patMaxPetInfo = item;
                        }
                    }
                }
            }
        }

        if(binding.llPetRewordStory.getVisibility() == View.GONE){
            binding.llPetRewordStory.setVisibility(View.VISIBLE);
        }
        binding.imgPetRewordStory.setVisibility(View.VISIBLE);



        binding.imgPetRewordStory.setImageBitmap(null);
        binding.imgPetRewordStory.setBackgroundResource(0);
        binding.imgPetRewordStory2.setImageBitmap(null);
        binding.imgPetRewordStory2.setBackgroundResource(0);
        binding.imgPetRewordStoryPoint.setVisibility(View.GONE);
        switch (storyStep){
            case 1:
                Picasso.get().load(patMaxPetInfo.smile_image_path_no_bg).into(binding.imgPetRewordStory);
                binding.llPetRewordStoryComment.setBackgroundColor(Color.parseColor(patMaxPetInfo.txt_bg_color));
                binding.llPetRewordStory.setBackgroundColor(Color.parseColor(patMaxPetInfo.theme_color));
                binding.txtPetRewordStoryComment.setText("우왕...! 그 동안 매일같이 쓰담쓰담해주셔서 감사해요. 우리는 이제 영혼의 단짝이 된 것 같아요!");
                binding.txtPetRewordStoryBtn.setBackground(setPrgressBg(patMaxPetInfo.main_color, 10));
                binding.txtPetRewordStoryBtn.setText("물론이지!");
                break;
            case 2:
                Picasso.get().load(patMaxPetInfo.smile_image_path_no_bg).into(binding.imgPetRewordStory);
                binding.llPetRewordStoryComment.setBackgroundColor(Color.parseColor(patMaxPetInfo.txt_bg_color));
                binding.llPetRewordStory.setBackgroundColor(Color.parseColor(patMaxPetInfo.theme_color));
                if(missionCycle == 1){
                    binding.txtPetRewordStoryComment.setText("이제 아주 특별한 사람만 만날 수 있는 제 친구, 피니를 소개할게요!");
                    TextUtil.setTextViewColorPartial(binding.txtPetRewordStoryComment,
                            binding.txtPetRewordStoryComment.getText().toString(),"피니","#F47046", DefineUtil.lineseedsanskrboldFont,false);
                }
                if(missionCycle == 2){
                    binding.txtPetRewordStoryComment.setText("이제 아주 특별한 사람만 만날 수 있는 제 친구, 수호를 소개할게요!");
                    TextUtil.setTextViewColorPartial(binding.txtPetRewordStoryComment,
                            binding.txtPetRewordStoryComment.getText().toString(),"수호","#8BCBF1", DefineUtil.lineseedsanskrboldFont,false);
                }
                if(missionCycle == 3){
                    binding.txtPetRewordStoryComment.setText("이제 아주 특별한 사람만 만날 수 있는 제 친구, 루아를 소개할게요!");
                    TextUtil.setTextViewColorPartial(binding.txtPetRewordStoryComment,
                            binding.txtPetRewordStoryComment.getText().toString(),"루아","#B47BE6", DefineUtil.lineseedsanskrboldFont,false);
                }

                binding.txtPetRewordStoryBtn.setBackground(setPrgressBg(patMaxPetInfo.main_color, 10));
                binding.txtPetRewordStoryBtn.setText("다음");
                break;
            case 3:
                if(missionCycle == 1){
                   binding.imgPetRewordStory.setBackgroundResource(R.drawable.img_pini_large);
                    binding.llPetRewordStoryComment.setBackgroundColor(Color.parseColor("#FFEEED"));
                    binding.llPetRewordStory.setBackgroundColor(Color.parseColor("#F76E68"));
                    binding.txtPetRewordStoryComment.setText("전설로만 전해지던 불사조 피니잖아! 귀여운데 멋있어... 멋있는데 귀여워...");
                    binding.txtPetRewordStoryBtn.setBackground(setPrgressBg("#F47046", 10));
                    binding.imgPetRewordStoryPoint.setVisibility(View.VISIBLE);
                }
                if(missionCycle == 2){
                    binding.imgPetRewordStory2.setVisibility(View.VISIBLE);
                    binding.imgPetRewordStory2.setBackgroundResource(R.drawable.img_suho_story);
                    binding.llPetRewordStoryComment.setBackgroundColor(Color.parseColor("#FDFEFF"));
                    binding.llPetRewordStory.setBackgroundColor(Color.parseColor("#D9F1FF"));
                    binding.txtPetRewordStoryComment.setText("전설로만 전해지던 구미호 수호잖아! 전설의 펫 중에서도 만나기 어렵다던데...");
                    binding.txtPetRewordStoryBtn.setBackground(setPrgressBg("#8BCBF1", 10));
                }
                if(missionCycle == 3){
                    binding.imgPetRewordStory2.setVisibility(View.VISIBLE);
                    binding.imgPetRewordStory2.setBackgroundResource(R.drawable.img_unicorn_story);
                    binding.llPetRewordStoryComment.setBackgroundColor(Color.parseColor("#FDFEFF"));
                    binding.llPetRewordStory.setBackgroundColor(Color.parseColor("#E8E3FF"));
                    binding.txtPetRewordStoryComment.setText("말도 안돼! 저건...신화 속에서만 본 루아잖아? 실제로 존재하다니...신비롭다...");
                    binding.txtPetRewordStoryBtn.setBackground(setPrgressBg("#B47BE6", 10));
                }

                binding.txtPetRewordStoryBtn.setText("다음");

                break;
            case 4:
                if(missionCycle == 1){
                    binding.imgPetRewordStory.setBackgroundResource(R.drawable.img_pini_large);
                    binding.llPetRewordStoryComment.setBackgroundColor(Color.parseColor("#FFEEED"));
                    binding.llPetRewordStory.setBackgroundColor(Color.parseColor("#F76E68"));
                    binding.txtPetRewordStoryComment.setText("피니야, 만나서 반가워! 내 펫이 되어주지 않을래?");
                    binding.txtPetRewordStoryBtn.setBackground(setPrgressBg("#F47046", 10));
                    binding.imgPetRewordStoryPoint.setVisibility(View.VISIBLE);
                }
                if(missionCycle == 2){
                    binding.imgPetRewordStory2.setVisibility(View.VISIBLE);
                    binding.imgPetRewordStory2.setBackgroundResource(R.drawable.img_suho_story);
                    binding.llPetRewordStoryComment.setBackgroundColor(Color.parseColor("#FDFEFF"));
                    binding.llPetRewordStory.setBackgroundColor(Color.parseColor("#D9F1FF"));
                    binding.txtPetRewordStoryComment.setText("수호야, 만나서 반가워! 내 펫이 되어주지 않을래?");
                    binding.txtPetRewordStoryBtn.setBackground(setPrgressBg("#8BCBF1", 10));
                }
                if(missionCycle == 3){
                    binding.imgPetRewordStory2.setVisibility(View.VISIBLE);
                    binding.imgPetRewordStory2.setBackgroundResource(R.drawable.img_unicorn_story);
                    binding.llPetRewordStoryComment.setBackgroundColor(Color.parseColor("#FDFEFF"));
                    binding.llPetRewordStory.setBackgroundColor(Color.parseColor("#E8E3FF"));
                    binding.txtPetRewordStoryComment.setText("루아야, 만나서 반가워! 내 펫이 되어주지 않을래?");
                    binding.txtPetRewordStoryBtn.setBackground(setPrgressBg("#B47BE6", 10));
                }

                binding.txtPetRewordStoryBtn.setText("다음");

                break;
            case 5:
                if(missionCycle == 1){
                    binding.imgPetRewordStory.setBackgroundResource(R.drawable.img_pini_large);
                    binding.llPetRewordStoryComment.setBackgroundColor(Color.parseColor("#FFEEED"));
                    binding.llPetRewordStory.setBackgroundColor(Color.parseColor("#F76E68"));
                    binding.txtPetRewordStoryComment.setText("반가워요 "+userInfo.name+"님! 저는 피니예요. 저는 능력치가 가장 좋은 펫이에요. 이제 "+userInfo.name+"님만을 위해 일할게요.");
                    binding.txtPetRewordStoryBtn.setBackground(setPrgressBg("#F47046", 10));
                    binding.imgPetRewordStoryPoint.setVisibility(View.VISIBLE);
                }
                if(missionCycle == 2){
                    binding.imgPetRewordStory2.setVisibility(View.VISIBLE);
                    binding.imgPetRewordStory2.setBackgroundResource(R.drawable.img_suho_story);
                    binding.llPetRewordStoryComment.setBackgroundColor(Color.parseColor("#FDFEFF"));
                    binding.llPetRewordStory.setBackgroundColor(Color.parseColor("#D9F1FF"));
                    binding.txtPetRewordStoryComment.setText("반가워요 "+userInfo.name+"님! 저는 수호예요. 저는 능력치가 가장 좋은 펫이에요. 이제 "+userInfo.name+"님만을 위해 일할게요.");
                    binding.txtPetRewordStoryBtn.setBackground(setPrgressBg("#8BCBF1", 10));
                }
                if(missionCycle == 3){
                    binding.imgPetRewordStory2.setVisibility(View.VISIBLE);
                    binding.imgPetRewordStory2.setBackgroundResource(R.drawable.img_unicorn_story);
                    binding.llPetRewordStoryComment.setBackgroundColor(Color.parseColor("#FDFEFF"));
                    binding.llPetRewordStory.setBackgroundColor(Color.parseColor("#E8E3FF"));
                    binding.txtPetRewordStoryComment.setText("반가워요 "+userInfo.name+"님! 저는 루아예요. 저는 전설의 펫 중에서도 특별해요. 이제 "+userInfo.name+"님만을 위해 일할게요.");
                    binding.txtPetRewordStoryBtn.setBackground(setPrgressBg("#B47BE6", 10));
                }


                binding.txtPetRewordStoryBtn.setText("그래!");

                break;
        }




    }


    ///--------------------------------------->>>>>>>>>>> 연속 보상 시작
    private boolean isAttendStart = false;
    private int storyAttndStep = 1;
    private NetworkData selectAttendMissionInfo;
    private void attendMissionRewordProcess(){
        isAttendStart = true;
        NetworkData userInfo = ProjectManager.getUserInfo();
        if(selectAttendMissionInfo == null)return;
        int missionCycle = TextUtil.getStringToInt(selectAttendMissionInfo.mission_cycle,0);
        if(patMaxPetInfo== null){
            for(NetworkData item: petList){
                if(item.my_pet_info!=null){
                    if(patMaxPetInfo == null){
                        patMaxPetInfo = item;
                    }else{
                        int count = TextUtil.getStringToInt(item.total_pat_count,0);
                        int count2 = TextUtil.getStringToInt(patMaxPetInfo.total_pat_count,0);
                        if(count>count2){
                            patMaxPetInfo = item;
                        }
                    }
                }
            }
        }

        if(binding.llPetRewordStory.getVisibility() == View.GONE){
            binding.llPetRewordStory.setVisibility(View.VISIBLE);
        }

        binding.imgPetRewordStory.setVisibility(View.GONE);
        binding.imgPetRewordStory2.setVisibility(View.GONE);
        binding.imgPetRewordStory.setImageBitmap(null);
        binding.imgPetRewordStory.setBackgroundResource(0);
        binding.imgPetRewordStoryPoint.setVisibility(View.GONE);

        binding.imgPetRewordStoryTino.setVisibility(View.GONE);
        binding.imgPetRewordStoryTino.setImageBitmap(null);
        binding.imgPetRewordStoryTino.setBackgroundResource(0);
        switch (storyAttndStep){
            case 1:
                binding.imgPetRewordStory.setVisibility(View.VISIBLE);
                Picasso.get().load(patMaxPetInfo.smile_image_path_no_bg).into(binding.imgPetRewordStory);
                binding.llPetRewordStoryComment.setBackgroundColor(Color.parseColor(patMaxPetInfo.txt_bg_color));
                binding.llPetRewordStory.setBackgroundColor(Color.parseColor(patMaxPetInfo.theme_color));
                binding.txtPetRewordStoryComment.setText("우왕...! 그 동안 매일같이 쓰담쓰담해주셔서 감사해요. 우리는 이제 영혼의 단짝이 된 것 같아요!");
                binding.txtPetRewordStoryBtn.setBackground(setPrgressBg(patMaxPetInfo.main_color, 10));
                binding.txtPetRewordStoryBtn.setText("물론이지!");
                break;
            case 2:
                binding.imgPetRewordStory.setVisibility(View.VISIBLE);
                Picasso.get().load(patMaxPetInfo.smile_image_path_no_bg).into(binding.imgPetRewordStory);
                binding.llPetRewordStoryComment.setBackgroundColor(Color.parseColor(patMaxPetInfo.txt_bg_color));
                binding.llPetRewordStory.setBackgroundColor(Color.parseColor(patMaxPetInfo.theme_color));
                if(missionCycle == 1){
                    binding.txtPetRewordStoryComment.setText("이제 아주 특별한 사람만 만날 수 있는 제 친구, 티노를 소개할게요!");
                    TextUtil.setTextViewColorPartial(binding.txtPetRewordStoryComment,
                            binding.txtPetRewordStoryComment.getText().toString(),"티노","#00A964", DefineUtil.lineseedsanskrboldFont,false);
                }

                binding.txtPetRewordStoryBtn.setBackground(setPrgressBg(patMaxPetInfo.main_color, 10));
                binding.txtPetRewordStoryBtn.setText("다음");
                break;
            case 3:
                if(missionCycle == 1){
                    binding.imgPetRewordStoryTino.setVisibility(View.VISIBLE);
                    binding.imgPetRewordStoryTino.setBackgroundResource(R.drawable.img_tino_large);
                    binding.llPetRewordStoryComment.setBackgroundColor(Color.parseColor("#FAFAF8"));
                    binding.llPetRewordStory.setBackgroundColor(Color.parseColor("#79DB89"));
                    binding.txtPetRewordStoryComment.setText("말로만 듣던 공룡 티노잖아! 귀여운데 듬직해... 듬직한데 귀여워...");
                    binding.txtPetRewordStoryBtn.setBackground(setPrgressBg("#00A964", 10));
                }

                binding.txtPetRewordStoryBtn.setText("다음");
                binding.imgPetRewordStoryPoint.setVisibility(View.VISIBLE);
                break;
            case 4:
                if(missionCycle == 1){
                    binding.imgPetRewordStoryTino.setVisibility(View.VISIBLE);
                    binding.imgPetRewordStoryTino.setBackgroundResource(R.drawable.img_tino_large);
                    binding.llPetRewordStoryComment.setBackgroundColor(Color.parseColor("#FAFAF8"));
                    binding.llPetRewordStory.setBackgroundColor(Color.parseColor("#79DB89"));
                    binding.txtPetRewordStoryComment.setText("티노야! 만나서 반가워! 내 펫이 되어주지 않을래?");
                    binding.txtPetRewordStoryBtn.setBackground(setPrgressBg("#00A964", 10));
                }


                binding.txtPetRewordStoryBtn.setText("다음");
                binding.imgPetRewordStoryPoint.setVisibility(View.VISIBLE);
                break;
            case 5:
                if(missionCycle == 1){
                    binding.imgPetRewordStoryTino.setVisibility(View.VISIBLE);
                    binding.imgPetRewordStoryTino.setBackgroundResource(R.drawable.img_tino_large);
                    binding.llPetRewordStoryComment.setBackgroundColor(Color.parseColor("#FAFAF8"));
                    binding.llPetRewordStory.setBackgroundColor(Color.parseColor("#79DB89"));
                    binding.txtPetRewordStoryComment.setText("반가워요 "+userInfo.name+"님! 저는 티노예요. 저는 능력치가 뛰어난 특별한 펫이에요. 이제 "+userInfo.name+"님만을 위해 일할게요.");
                    binding.txtPetRewordStoryBtn.setBackground(setPrgressBg("#00A964", 10));
                }
                binding.txtPetRewordStoryBtn.setText("다음");
                binding.imgPetRewordStoryPoint.setVisibility(View.VISIBLE);
                break;
        }




    }

}



