package com.univer.catchit.view.screen.sub.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;


import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAdView;
import com.buzzvil.buzzbenefit.buzznative.BuzzMediaView;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentChristmasBellDashboardBinding;
import com.univer.catchit.databinding.FragmentChristmasSkinInfoBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.ChristmasPetAdapter;
import com.univer.catchit.view.adapter.DogamPetAdapter;
import com.univer.catchit.view.adapter.decoration.ThreeGridSpacesItemDecoration;
import com.univer.catchit.view.dialog.DlgChristmasBoxPetSuccess;
import com.univer.catchit.view.dialog.DlgChristmasBoxSuccess;
import com.univer.catchit.view.dialog.DlgChristmasRewordSuccess;
import com.univer.catchit.view.dialog.DlgPetPresentIng;
import com.univer.catchit.view.dialog.DlgPetPresentReword;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;

import droom.daro.Daro;
import droom.daro.core.listener.DaroRewardedAdListener;
import droom.daro.core.listener.DaroRewardedAdLoaderListener;
import droom.daro.core.model.DaroAdDisplayFailError;
import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroRewardedAd;


public class FragmentChristmasSkinInfo extends BaseFragment {

    private FragmentChristmasSkinInfoBinding binding;
    private BaseActivity baseActivity;

    private ArrayList<NetworkData> christmasSkinList;
    private NetworkData christmasSkinInfo;
    private ChristmasPetAdapter christmasPetAdapter;
    private boolean isFinalRewordNetworking = false;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentChristmasSkinInfoBinding.inflate(inflater, container, false);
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
    public void onResume() {
        super.onResume();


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
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        christmasPetAdapter = new ChristmasPetAdapter(baseActivity);
        christmasPetAdapter.setParentAct(baseActivity);
        christmasPetAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {


            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        int space = (int) (14 * DefineUtil.DESTINY);
        int bSpace = (int) (10 * DefineUtil.DESTINY);
        binding.listPetSkin.setNestedScrollingEnabled(false);
        binding.listPetSkin.setLayoutManager(new GridLayoutManager(baseActivity, 3));
        binding.listPetSkin.addItemDecoration(new ThreeGridSpacesItemDecoration(space, bSpace, baseActivity));
        binding.listPetSkin.setAdapter(christmasPetAdapter);


        binding.llFinalReword.setEnabled(false);
        binding.llFinalReword.setText("한정판 스킨 모두 모으고 5만 포인트 획득");

        binding.llFinalReword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isFinalRewordNetworking) return;
                isFinalRewordNetworking = true;
                showLoading();
                ProjectManager.setDaroRewordAd(
                        baseActivity,
                        "8ce74931-f024-489f-843b-125e1baa9aff",
                        "moneyto_aos_rv",
                        new DaroRewardedAdLoaderListener() {
                            @Override
                            public void onAdLoadSuccess(@NonNull DaroRewardedAd ad, @NonNull DaroAdInfo daroAdInfo) {
                                Debug.showDebug("rewarded - success");
                                ad.setListener(new DaroRewardedAdListener() {
                                    @Override
                                    public void onShown(@NonNull DaroAdInfo daroAdInfo) {
                                        Debug.showDebug("rewarded - onShown");
                                    }

                                    @Override
                                    public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
                                        Debug.showDebug("rewarded - onFailedToShow");
                                        finalRewordStart();
                                    }

                                    @Override
                                    public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
                                        Debug.showDebug("rewarded - onDismiss");
                                        ad.destroy();
                                        finalRewordStart();
                                    }

                                    @Override
                                    public void onEarnedReward(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroRewardedAd.DaroRewardedItem daroRewardedItem) {
                                        Debug.showDebug("rewarded - onEarnedReward");
                                    }

                                    @Override
                                    public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {

                                    }

                                    @Override
                                    public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                                    }
                                });

                                // user_id, custom_data 는 미리 선언된 String 이라고 가정했습니다.
                                Daro.INSTANCE.setUserId(
                                        /* context = */ baseActivity,
                                        /* userId  = */ ProjectManager.getUserInfo().user_id
                                );

                                ad.setCustomData(ProjectManager.getUserInfo().user_id);
                                ad.show(baseActivity);
                            }

                            @Override
                            public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                                Debug.showDebug("rewarded - fail : " + daroAdLoadError.getMessage());
                                finalRewordStart();
                            }
                        });

            }
        });

    }


    private void finalReword() {
        NetworkData params = new NetworkData();
        params.func_type = "final_reword";
        callRetrofit.christmasbell(NetworkConstant.CHRISTMASSBELL_FINALREWORD, params);
    }

    private void finalRewordStart() {
        hideLoading();
        DlgPetPresentIng dlgPetPresentIng = new DlgPetPresentIng();
        dlgPetPresentIng.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData) {
                if (dlgData != null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM) {
                    finalReword();
                }
            }
        });
        baseActivity.dialogShow(dlgPetPresentIng,"DLG_PET_PRESENT_ING");
    }


    @Override
    public void dataUpdate() {

        /*크리스마스 벨 대시보드 춫출 */
        NetworkData params = new NetworkData();
        params.func_type = "skin_info";
        callRetrofit.christmasbell(NetworkConstant.CHRISTMASSBELL_SKININFO, params);

    }


    @Override
    public void uiRefresh() {
        if (christmasSkinInfo == null) {
            baseActivity.finish();
            return;
        }

        binding.llFinalReword.setEnabled(false);
        binding.llFinalReword.setText("한정판 스킨 모두 모으고 5만 포인트 획득");
        if (!TextUtil.isNull(christmasSkinInfo.reword_able_yn)
                && christmasSkinInfo.reword_able_yn.equals("y")) {
            binding.llFinalReword.setEnabled(true);
            binding.llFinalReword.setText("크리스마스 5만 포인트 받기");
        }
//        if(!TextUtil.isNull(christmasSkinInfo.reword_receive_yn)
//            && christmasSkinInfo.reword_receive_yn.equals("y")){
//            binding.llFinalReword.setEnabled(false);
//            binding.llFinalReword.setText("크리스마스 5만 포인트 획득 완료!");
//        }

    }

    @Override
    public void onBack() {

    }

    @Override
    public void onNetworkStart(int networkCode) {
        if (networkCode != NetworkConstant.PROFILE_SELECT) {
            super.onNetworkStart(networkCode);
        }
    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);

        if (networkCode == NetworkConstant.CHRISTMASSBELL_SKININFO) {
            christmasSkinList = resultData.list;
            christmasSkinInfo = resultData.data;
            christmasPetAdapter.setArrayList(christmasSkinList);
            christmasPetAdapter.notifyDataSetChanged();
            uiRefresh();
        } else if (networkCode == NetworkConstant.CHRISTMASSBELL_FINALREWORD) {
            isFinalRewordNetworking = false;
            dataUpdate();
            DlgChristmasRewordSuccess dlgChristmasRewordSuccess = new DlgChristmasRewordSuccess();
            dlgChristmasRewordSuccess.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            });
            baseActivity.dialogShow(dlgChristmasRewordSuccess,"DLG_CHRISTMAS_REWORD_SUCCESS");

        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);

        if (networkCode == NetworkConstant.CHRISTMASSBELL_FINALREWORD) {
            isFinalRewordNetworking = false;
            baseActivity.showAlert2(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                }
            },"닫기",resultData.error_message,true);
        }


    }

    @Subscribe
    public void onEvent(final EventData event) {

    }

}



