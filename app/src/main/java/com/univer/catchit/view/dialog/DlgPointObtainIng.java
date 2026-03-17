package com.univer.catchit.view.dialog;

import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import com.buzzvil.buzzbenefit.BuzzAdError;
import com.buzzvil.buzzbenefit.DefaultBuzzCtaView;
import com.buzzvil.buzzbenefit.buzznative.BuzzNative;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAd;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAdView;
import com.buzzvil.buzzbenefit.buzznative.BuzzMediaView;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeRefreshEventsListener;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeViewBinder;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgPointObtainIngBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;

import droom.daro.view.DaroBannerAdView;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;

public class DlgPointObtainIng extends BaseDlgFragment {

    private DlgPointObtainIngBinding binding;
    public DialogListener dlgListener;
    private NetworkData pointInfo;

    private CountDownTimer countDownTimer;
    private boolean isCountDown = false;
    private int step = 1;
    private boolean isFragmentActive = true;

    // 남은 시간을 저장할 변수 (기본값 3초)
    private long timeLeftInMillis = 3000;

    // ========== 개선: 타이머 재개 상태 추적 ==========
    private boolean wasCountingDownBeforePause = false; // onPause 직전 카운트다운 진행 여부
    // ==============================================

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
        binding = DlgPointObtainIngBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        init();
        return binding.getRoot();
    }

    @Override
    public void init() {
        /* 광고 설정 */
        binding.llDaroView.setVisibility(View.GONE);
        binding.llBuzzvilView.setVisibility(View.VISIBLE);
        ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView, 1);

        BuzzNativeAdView nativeAd2View = binding.llNativeAdView;
        BuzzMediaView mediaView = binding.mediaView;
        TextView titleTextView = binding.textTitle;
        TextView descriptionTextView = binding.textDescription;
        ImageView iconImageView = binding.imageIcon;
        DefaultBuzzCtaView ctaView = binding.ctaView;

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
                nativeAd -> {
                    binder.bind(buzzNative);
                    return Unit.INSTANCE;
                },
                adError -> Unit.INSTANCE
        );

        /* 버튼 설정 */
        binding.txtCancel.setOnClickListener(view -> {
            dismiss();
            DlgData dlgData = new DlgData();
            dlgData.dlgBtnType = DlgData.DLG_SELECT.CANCEL;
            if (dlgListener != null) dlgListener.onSendDlgData(dlgData);
        });

        binding.llConfirm.setOnClickListener(view -> {
            dismiss();
            DlgData dlgData = new DlgData();
            dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
            if (dlgListener != null) dlgListener.onSendDlgData(dlgData);
        });

        uiRefresh();
    }

    @Override
    public void uiRefresh() {
        binding.llIng.setVisibility(View.GONE);
        binding.llResult.setVisibility(View.GONE);
        if (step == 1) {
            binding.llIng.setVisibility(View.VISIBLE);
            if (pointInfo != null && !TextUtil.isNull(pointInfo.point)) {
                if (!TextUtil.isNull(pointInfo.pet_image_name)) {
                    binding.txtObtainPoint.setText(pointInfo.pet_image_name + "가 " + TextUtil.makeStringWithComma(pointInfo.point, false) + "P를 옮기고 있어요");
                } else {
                    binding.txtObtainPoint.setText(TextUtil.makeStringWithComma(pointInfo.point, false) + "P를 옮기고 있어요");
                }
            }
            // 현재 저장된 남은 시간으로 카운트다운 시작
            startCountdown(timeLeftInMillis);
        } else {
            binding.llResult.setVisibility(View.VISIBLE);
            if (pointInfo != null && !TextUtil.isNull(pointInfo.point)) {
                binding.txtObtainPoint2.setText(TextUtil.makeStringWithComma(pointInfo.point, false) + "포인트 받았어요");
            }
            if (pointInfo != null) {
                if (!TextUtil.isNull(pointInfo.condition)) {
                    binding.txtTotalAccumulatePoint2.setText(TextUtil.makeStringWithComma(pointInfo.condition, false) + "걸음 걷기 성공!");
                } else {
                    if (!TextUtil.isNull(pointInfo.total_accumulate_point)) {
                        binding.txtTotalAccumulatePoint2.setText("지금까지 " + TextUtil.makeStringWithComma(pointInfo.total_accumulate_point, false) + "P 벌었어요");
                    } else {
                        NetworkData userInfo = ProjectManager.getUserInfo();
                        binding.txtTotalAccumulatePoint2.setText("지금까지 " + TextUtil.makeStringWithComma(userInfo.total_accumulate_point, false) + "P 벌었어요");
                    }
                }

                if (ProjectManager.isChristmasBell(pointInfo)) {
                    binding.txtTotalAccumulatePoint2.setTextColor(Color.parseColor("#E1766E"));
                    binding.llConfirmParent.setBackgroundResource(R.drawable.btn_common_r15_red);
                    binding.imgConfirm.setBackgroundResource(R.drawable.img_christmasbell_icon);
                    binding.txtConfirm.setText("1벨 받기");
                } else {
                    binding.txtTotalAccumulatePoint2.setTextColor(Color.parseColor("#2cafac"));
                    binding.llConfirmParent.setBackgroundResource(R.drawable.btn_common_r15);
                    binding.imgConfirm.setBackgroundResource(R.drawable.ico_play);
                    binding.txtConfirm.setText("추가 선물 뽑기");
                    String bonusMaxPoint = ProjectManager.getContsValue("bonus_max_point");
                    binding.viewPetBubble.txtBubbleMessage.setText("최대 " + TextUtil.makeStringWithComma(bonusMaxPoint, false) + "P");
                }
            }
        }
    }

    public void startCountdown(long millisInFuture) {
        if (isCountDown && countDownTimer != null) return;
        isCountDown = true;

        // 간격을 100ms로 조정하여 onPause 시 남은 시간의 오차를 줄입니다.
        countDownTimer = new CountDownTimer(millisInFuture, 100) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished; // 남은 시간 실시간 업데이트
                int secondsRemaining = (int) Math.ceil(millisUntilFinished / 1000.0); // 초 단위 반올림 표시
                onCountdownTick(secondsRemaining);
            }

            @Override
            public void onFinish() {
                isCountDown = false;
                timeLeftInMillis = 0;
                // ========== 개선: 타이머 완료 상태 업데이트 ==========
                wasCountingDownBeforePause = false;
                // ==================================================
                new Handler(Looper.getMainLooper()).postDelayed(() -> onCountdownFinished(), 500);
            }
        }.start();
    }

    private void onCountdownTick(int seconds) {
        binding.txtObtainPointCounter.setText(String.valueOf(seconds));
        // 전체 3초 기준 진행률 표시
        float progress = 100.0f - (100.0f * (seconds / 3.0f));
        binding.circularPetProgressBar.setProgressWithAnimation(progress);
    }

    private void onCountdownFinished() {
        if (isFragmentActive && isAdded() && getActivity() != null) {
            step = 2;
            uiRefresh();
        }
    }

    // ========== 개선: onPause 타이머 중지 로직 ==========
    @Override
    public void onPause() {
        super.onPause();
        isFragmentActive = false;

        // 현재 카운트다운 진행 중인지 저장
        wasCountingDownBeforePause = isCountDown && timeLeftInMillis > 0 && step == 1;

        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }

        // 타이머 중지 상태로 변경 (중요!)
        isCountDown = false;

        Debug.showDebug( "onPause - wasCountingDown: " + wasCountingDownBeforePause
                + ", timeLeft: " + timeLeftInMillis + "ms, step: " + step);
    }
    // ==================================================

    // ========== 개선: onResume 타이머 재개 로직 ==========
    @Override
    public void onResume() {
        super.onResume();
        isFragmentActive = true;

        Debug.showDebug("onResume - wasCountingDown: " + wasCountingDownBeforePause
                + ", timeLeft: " + timeLeftInMillis + "ms, step: " + step);

        // onPause 이전에 카운트다운 중이었고, 시간이 남아있으며, step이 1이면 재개
        if (wasCountingDownBeforePause && timeLeftInMillis > 0 && step == 1) {
            Debug.showDebug( "타이머 재개 - 남은 시간: " + timeLeftInMillis + "ms");
            startCountdown(timeLeftInMillis);
            wasCountingDownBeforePause = false; // 재개 완료 후 플래그 리셋
        }
    }
    // ==================================================

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
        // ========== 개선: 상태 초기화 ==========
        isCountDown = false;
        wasCountingDownBeforePause = false;
        // =====================================
    }

    @Override public void dataUpdate() {}
    @Override public void dlgDismiss() {}
    @Override public void dlgCancel() {}
    @Override public void onNetworkStart(int networkCode) {}
    @Override public void onNetworkEnd(int networkCode, NetworkJson resultData) {}
    @Override public void onNetworkFail(int networkCode, NetworkJson resultData) {}

    @Override
    public void onActivityCreated(Bundle arg0) {
        super.onActivityCreated(arg0);
        getDialog().getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
    }
}
