package com.univer.catchit.view.dialog;

import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.buzzvil.buzzbenefit.BuzzAdError;
import com.buzzvil.buzzbenefit.DefaultBuzzCtaView;
import com.buzzvil.buzzbenefit.buzznative.BuzzMediaView;
import com.buzzvil.buzzbenefit.buzznative.BuzzNative;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAd;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAdView;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeRefreshEventsListener;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeViewBinder;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgTodayRewordPointObtainIngBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.RandomPointAdapter;
import com.univer.catchit.view.adapter.decoration.OverlapItemDecoration;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;

import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroViewAd;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;


public class DlgTodayRewordPointObtainIng_Backup0215 extends BaseDlgFragment {


    private DlgTodayRewordPointObtainIngBinding binding;
    public DialogListener dlgListener;
    private NetworkData pointInfo;
    private NetworkData rewordInfo;
    private RandomPointAdapter randomPointAdapter;
    private ArrayList<NetworkData> randomPointList;
    private LinearLayoutManager layoutManager;
    private int centerPosition = -1;
    private boolean isMove = true;
    public int ms = 50;

    public void setDialogSetting(DialogListener listener, NetworkData pointInfo) {
        this.dlgListener = listener;
        this.pointInfo = pointInfo;
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);
        setCancelable(false);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgTodayRewordPointObtainIngBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
//        if (!ProjectManager.isDaro()) {
//
//        }
//        binding.llNativeToFeedLayout.setNativeUnitId(DefineUtil.BUZZVIL_POINT_NATIVE_ID);
//        BuzzAdBenefit.getBaseRewardManager().getAvailableFeedBaseReward(DefineUtil.BUZZVIL_FEED_ID, new BaseRewardManager.BaseRewardListener() {
//            @Override
//            public void onBaseRewardLoaded(int reward) {
//                if (reward < 1) {
//                    binding.nativeToFeedText.setText("더 많은 참여 기회 보기");
//                } else {
//                    binding.nativeToFeedText.setText(reward + " 포인트 받고 더 많은 참여 기회 보기");
//                }
//            }
//        });

    }

    private boolean isGoogle = false;
    private boolean isBuzzvil = false;

    private boolean isCountDown = false;

    private void adVisibleCheck() {
//        if (isGoogle && isBuzzvil) {
//            startCountdown();
//        }
        if (isBuzzvil) {
            startCountdown();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (daroBannerAdView1 != null) daroBannerAdView1.destroy();
        if (daroBannerAdView2 != null) daroBannerAdView2.destroy();
    }

    private DaroBannerAdView daroBannerAdView1;
    private DaroBannerAdView daroBannerAdView2;

    @Override
    public void init() {


        randomPointList = new ArrayList<>();
        if (pointInfo.is_one_hundred_point) {
            for (int i = 0; i < 1000; i++) {
                NetworkData data = new NetworkData();
                if (i % 2 == 0) data.point = "1";
                else data.point = "100";
                randomPointList.add(data);
            }
        } else {
            for (int i = 0; i < 15; i++) {
                NetworkData data = new NetworkData();
                data.point = "" + (i + 1);
                randomPointList.add(data);
            }
            NetworkData data = new NetworkData();
            data.point = "1000";
            randomPointList.add(data);
        }

        binding.llBannerView.setVisibility(View.GONE);
        if (pointInfo.is_one_hundred_point) {
            binding.llBannerView.setVisibility(View.VISIBLE);
            daroBannerAdView1 = ProjectManager.setDaroBanner(baseActivity, binding.llAdView,
                    "0177dca3-c8dc-49b6-8135-f269d0739bbc",
                    "moneyto_aos_banner_popup_top",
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
                            Debug.showDebug("daroAdLoadError[llAdView1] ------->>" + daroAdLoadError.getMessage());
                        }
                    }
            );
        }

        /*
        광고 설정
         */
        binding.llDaroView.setVisibility(View.GONE);
        binding.llBuzzvilView.setVisibility(View.GONE);
//        if (ProjectManager.isDaro()) {
//            binding.llDaroView.setVisibility(View.VISIBLE);
//            daroBannerAdView1 = ProjectManager.setDaroBanner(baseActivity, binding.llAdView,
//                    "0177dca3-c8dc-49b6-8135-f269d0739bbc",
//                    "moneyto_aos_banner_popup_top",
//                    DaroBannerSize.Banner,
//                    new DaroAdViewListener() {
//                        @Override
//                        public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
//
//                        }
//
//                        @Override
//                        public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {
//
//                        }
//
//                        @Override
//                        public void onAdLoadSuccess(@NonNull DaroViewAd ad, @NonNull DaroAdInfo daroAdInfo) {
//                            Debug.showDebug("onAdLoadSuccess[llAdView1]");
//                            isGoogle = true;
//                            adVisibleCheck();
//                        }
//
//                        @Override
//                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
//                            Debug.showDebug("daroAdLoadError[llAdView1] ------->>" + daroAdLoadError.getMessage());
//                            isGoogle = true;
//                            adVisibleCheck();
//                        }
//                    }
//            );
//            daroBannerAdView2 = ProjectManager.setDaroBanner(baseActivity, binding.llAdViewMrec,
//                    "63c15597-81c7-47ac-a7ff-8fce3510a20a",
//                    "moneyto_aos_mrec_popup_middle",
//                    DaroBannerSize.MREC,
//                    new DaroAdViewListener() {
//                        @Override
//                        public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
//
//                        }
//
//                        @Override
//                        public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {
//
//                        }
//
//                        @Override
//                        public void onAdLoadSuccess(@NonNull DaroViewAd ad, @NonNull DaroAdInfo daroAdInfo) {
//                            Debug.showDebug("onAdLoadSuccess");
//                            isBuzzvil = true;
//                            adVisibleCheck();
//                        }
//
//                        @Override
//                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
//                            Debug.showDebug("daroAdLoadError ------->>" + daroAdLoadError.getMessage());
//                            isBuzzvil = true;
//                            adVisibleCheck();
//                        }
//                    }
//            );
//        } else {
//
//            ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView, 1, new AdLoadListener() {
//                @Override
//                public void loadComplete() {
//                    isGoogle = true;
//                    adVisibleCheck();
//                }
//
//                @Override
//                public void loadFail() {
//                    isGoogle = true;
//                    adVisibleCheck();
//                }
//            });
//
//
//
//
//        }

        binding.llBuzzvilView.setVisibility(View.VISIBLE);
        BuzzNativeAdView nativeAd2View = binding.llNativeAdView;
        BuzzMediaView mediaView = binding.mediaView;
        TextView titleTextView = binding.textTitle;
        TextView descriptionTextView = binding.textDescription;
        ImageView iconImageView = binding.imageIcon;
        DefaultBuzzCtaView ctaView = binding.ctaView;

        // 광고 레이아웃을 설정합니다.
        BuzzNativeViewBinder binder = new BuzzNativeViewBinder.Builder()
                .buzzNativeAdView(nativeAd2View)
                .buzzMediaView(mediaView)
                .titleTextView(titleTextView)
                .descriptionTextView(descriptionTextView)
                .iconImageView(iconImageView)
                .buzzCtaView(ctaView)
                .build();

        BuzzNative buzzNative = new BuzzNative(DefineUtil.BUZZVIL_POINT_NATIVE_ID);
        buzzNative.load(
                new Function1<BuzzNativeAd, Unit>() {
                    @Override
                    public Unit invoke(BuzzNativeAd nativeAd) {
                        binder.bind(buzzNative);
                        return Unit.INSTANCE;
                    }
                },
                new Function1<BuzzAdError, Unit>() {
                    @Override
                    public Unit invoke(BuzzAdError adError) {
                        return Unit.INSTANCE;
                    }
                }
        );

        buzzNative.setRefreshEventsListener(new BuzzNativeRefreshEventsListener() {
            @Override
            public void onRequest() {

            }

            @Override
            public void onSuccess(@NonNull BuzzNativeAd buzzNativeAd) {
                isBuzzvil = true;
                adVisibleCheck();
            }

            @Override
            public void onFailure(@NonNull BuzzAdError buzzAdError) {
                isBuzzvil = true;
                adVisibleCheck();
            }
        });

        /*4초 뒤에 광고둘다 false일 경우 */
//        new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                if(!isGoogle || !isBuzzvil){
//                    isGoogle = true;
//                    isBuzzvil =true;
//                    adVisibleCheck();
//                }
//            }
//        },4000);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!isBuzzvil) {
                    isBuzzvil = true;
                    adVisibleCheck();
                }
            }
        }, 4000);

        uiRefresh();
    }

    private void calculateCenterPosition() {
        int center = binding.listRandomPoint.getHeight() / 2; // RecyclerView 중앙
        int firstVisiblePosition = layoutManager.findFirstVisibleItemPosition();

        for (int i = 0; i < layoutManager.getChildCount(); i++) {
            View child = layoutManager.getChildAt(i);
            if (child != null) {
                int childCenter = (child.getTop() + child.getBottom()) / 2;
                if (Math.abs(childCenter - center) < child.getHeight() / 2) {
                    int newCenterPosition = firstVisiblePosition + i;
                    if (newCenterPosition != centerPosition) {
                        centerPosition = newCenterPosition;
                        randomPointAdapter.setCenterPosition(centerPosition);
                    }
                    break;
                }
            }
        }
    }

    @Override
    public void dataUpdate() {

    }

    private int step = 1;

    @Override
    public void uiRefresh() {
        binding.llIng.setVisibility(View.GONE);
        binding.llResult.setVisibility(View.GONE);
//        binding.llResult2.setVisibility(View.GONE);
        if (step == 1) {
            binding.llIng.setVisibility(View.VISIBLE);
            randomPointAdapter = new RandomPointAdapter(getActivity());
            randomPointAdapter.setParentAct(baseActivity);
            randomPointAdapter.setArrayList(randomPointList);
            randomPointAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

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
            binding.listRandomPoint.setNestedScrollingEnabled(true);
            layoutManager = new LinearLayoutManager(baseActivity, LinearLayoutManager.VERTICAL, false);
            binding.listRandomPoint.setLayoutManager(layoutManager);
            binding.listRandomPoint.addItemDecoration(new OverlapItemDecoration(40)); // 50dp 겹치게 설정
            binding.listRandomPoint.setAdapter(randomPointAdapter);

            // 처음 위치 설정
            binding.listRandomPoint.scrollToPosition(randomPointAdapter.getItemCount() / 2);

            // 자동 스크롤

            if (pointInfo.is_one_hundred_point) ms = 500;
            binding.listRandomPoint.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (isMove) {
                        binding.listRandomPoint.smoothScrollBy(0, 1000);
                        binding.listRandomPoint.postDelayed(this, ms);
                    }

                }
            }, ms);

            // 스크롤 이벤트로 중앙 position 계산
            binding.listRandomPoint.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    calculateCenterPosition();
                }
            });

        } else if (step == 2) {
            binding.llResult.setVisibility(View.VISIBLE);
            String bonusMaxPoint = ProjectManager.getContsValue("bonus_max_point");
            binding.viewPetBubble.txtBubbleMessage.setText("최대 " + TextUtil.makeStringWithComma(bonusMaxPoint, false) + "P");
//            binding.viewPetBubble.getRoot().setVisibility(View.VISIBLE);

        /*
        버튼 설정
         */
            binding.txtCancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dismiss();
                    DlgData dlgData = new DlgData();
                    dlgData.dlgBtnType = DlgData.DLG_SELECT.CANCEL;
                    if (dlgListener != null) dlgListener.onSendDlgData(dlgData);
                }
            });

            binding.llConfirm.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dismiss();
                    DlgData dlgData = new DlgData();
                    dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                    if (dlgListener != null) dlgListener.onSendDlgData(dlgData);
                }
            });

            if (rewordInfo != null && !TextUtil.isNull(rewordInfo.point)) {
                binding.txtPoint.setText(rewordInfo.point + "포인트 당첨!");
            }
        } else if (step == 3) {
            binding.llResult2.setVisibility(View.VISIBLE);
            /*
        버튼 설정
         */
            binding.txtClose.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dismiss();
                    DlgData dlgData = new DlgData();
                    dlgData.dlgBtnType = DlgData.DLG_SELECT.CANCEL;
                    if (dlgListener != null) dlgListener.onSendDlgData(dlgData);
                }
            });

            binding.llConfirm2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dismiss();
                    DlgData dlgData = new DlgData();
                    dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                    if (dlgListener != null) dlgListener.onSendDlgData(dlgData);
                }
            });

            if (rewordInfo != null && !TextUtil.isNull(rewordInfo.point_val)) {
                if (rewordInfo.point_val.equals("1")) {
                    binding.txtOneHundredPoint.setText("1포인트 당첨!");
                    binding.txtOneHundredPoint.setTextColor(Color.parseColor("#333D4B"));
                    binding.txtOneHundredComment.setText("\uD83C\uDF40곧 큰 행운이 찾아올 거예요\uD83C\uDF40");
                    binding.imgOneHundred.setBackgroundResource(R.drawable.icon_point_bronze_small);
                } else if (rewordInfo.point_val.equals("100")) {
                    binding.txtOneHundredPoint.setText("100포인트 당첨!");
                    binding.txtOneHundredPoint.setTextColor(Color.parseColor("#3CA1DD"));
                    binding.txtOneHundredComment.setText("\uD83C\uDF40 축하해요 \uD83C\uDF40");
                    binding.imgOneHundred.setBackgroundResource(R.drawable.icon_point_diamond_small);
                }
            }

            int todayTryAbleCount = TextUtil.getStringToInt(pointInfo.today_try_able_count, 0);
            int todayTryCount = TextUtil.getStringToInt(pointInfo.today_try_count, 0);
            int todayTryRemainCount = todayTryAbleCount - todayTryCount;
            todayTryRemainCount = todayTryRemainCount - 1;
            Animation startAnimation = AnimationUtils.loadAnimation(getActivity(), R.anim.ani_fade_in2);
            startAnimation.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {
                    binding.viewPetBubble2.getRoot().setVisibility(View.VISIBLE);
                }

                @Override
                public void onAnimationEnd(Animation animation) {

                }

                @Override
                public void onAnimationRepeat(Animation animation) {

                }
            });
            binding.viewPetBubble2.txtBubbleMessage.setText("남은 기회: " + todayTryRemainCount + "번");
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    binding.viewPetBubble2.getRoot().startAnimation(startAnimation);
                }
            }, 500);

            binding.llConfirm2.setEnabled(true);
//            binding.imgConfirm.setVisibility(View.VISIBLE);
            binding.txtConfirm.setText("한 번 더 뽑기");
            if (todayTryRemainCount == 0) {
                binding.llConfirm2.setEnabled(false);
                binding.imgConfirm.setVisibility(View.GONE);
                binding.txtConfirm.setText("내일 다시 만나요");
            }
        }
    }

    @Override
    public void dlgDismiss() {
//        DlgData dlgData = new DlgData();
//        dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
//        if (dlgListener != null) dlgListener.onSendDlgData(dlgData);
    }

    @Override
    public void dlgCancel() {

    }

    @Override
    public void onNetworkStart(int networkCode) {

    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        if (networkCode == NetworkConstant.MARKER_GET_TODAY_MISSION_BONUS_POINT) {
            isRewordBonusPointNetwork = false;


            String point = resultData.data.point;
            isMove = false;
            binding.listRandomPoint.setVisibility(View.GONE);
            binding.txtRandomPoint.setText(point + "P");
            binding.txtRandomPoint.setVisibility(View.VISIBLE);

            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
//                    dismiss();
//                    DlgData dlgData = new DlgData();
//                    dlgData.selectData = resultData.data;
//
//                    dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
//                    if (dlgListener != null) dlgListener.onSendDlgData(dlgData);
                    rewordInfo = resultData.data;
                    step = 2;
                    uiRefresh();
                }
            }, 500);


        }
        if (networkCode == NetworkConstant.ONE_OR_HUNDRED_REWORD) {
            isRewordBonusPointNetwork = false;
            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ONE_HUNDRED_SUCCESS));

            String point = resultData.data.point_val;
            isMove = false;
            binding.listRandomPoint.setVisibility(View.GONE);
            binding.txtRandomPoint.setText(point + "P");
            binding.txtRandomPoint.setVisibility(View.VISIBLE);

            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
//                    dismiss();
//                    DlgData dlgData = new DlgData();
//                    dlgData.selectData = resultData.data;
//
//                    dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
//                    if (dlgListener != null) dlgListener.onSendDlgData(dlgData);
                    pointInfo.missionCount++;
                    rewordInfo = resultData.data;
                    step = 3;
                    uiRefresh();
                }
            }, 500);


        }
    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        if (networkCode == NetworkConstant.MARKER_GET_TODAY_MISSION_BONUS_POINT) {
            isRewordBonusPointNetwork = false;
        }
        if (networkCode == NetworkConstant.ONE_OR_HUNDRED_REWORD) {
            isRewordBonusPointNetwork = false;
        }
    }

    @Override
    public void onActivityCreated(Bundle arg0) {
        super.onActivityCreated(arg0);
        getDialog().getWindow()
                .getAttributes().windowAnimations = R.style.DialogAnimation;
    }

    private CountDownTimer countDownTimer;

    public void startCountdown() {
        if (isCountDown) {
            return;
        }
        isCountDown = true;
//        binding.txtObtainPointCounter.setText("3");
//        binding.circularPetProgressBar.setProgress(0);

        int ms = 3000;
        if (pointInfo.is_one_hundred_point) {
            ms = 1000;
        }
        // 3초부터 시작, 1초 간격으로 tick
        countDownTimer = new CountDownTimer(ms, 1000) { // 총 3초, 1초 간격
            @Override
            public void onTick(long millisUntilFinished) {
                int secondsRemaining = (int) (millisUntilFinished / 1000); // 남은 초수 계산
                onCountdownTick(secondsRemaining); // 각 단계 처리
            }

            @Override
            public void onFinish() {
                onCountdownFinished(); // 카운트다운 완료 처리
            }
        };

        countDownTimer.start();
    }

    private void onCountdownTick(int seconds) {
        // 각 초마다 처리할 작업
        Debug.showDebug("Tick: " + seconds);
//        binding.txtObtainPointCounter.setText(""+seconds);
//        float progress = 100.0f - (100.0f * (seconds/3.0f));
//        binding.circularPetProgressBar.setProgressWithAnimation(progress);
    }

    private boolean isRewordBonusPointNetwork = false;


    private void onCountdownFinished() {
        Debug.showDebug("onCountdownFinished");
        // 카운트다운 완료 시 실행할 작업
        if (pointInfo != null && !TextUtil.isNull(pointInfo.number)) {
            if (!isRewordBonusPointNetwork) {
                isRewordBonusPointNetwork = true;
                NetworkData params = new NetworkData();
                params.number = pointInfo.number;
                params.func_type = "get_reword_bonus_point";
                callRetrofit.marker(NetworkConstant.MARKER_GET_TODAY_MISSION_BONUS_POINT, params);
            }
        }
        if (pointInfo != null && pointInfo.is_one_hundred_point) {
            if (!isRewordBonusPointNetwork) {
                isRewordBonusPointNetwork = true;
                NetworkData params = new NetworkData();
                params.func_type = "one_or_hundred_reword";
                callRetrofit.profile(NetworkConstant.ONE_OR_HUNDRED_REWORD, params);
            }
        }
    }
}
