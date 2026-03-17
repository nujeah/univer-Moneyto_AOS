package com.univer.catchit.view.screen.view;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;

import com.squareup.picasso.Picasso;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.ViewExplorationDetailPopupBinding;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import droom.daro.view.DaroBannerAdView;

public class SendExplorationDeatilPopupView extends HomeParentView {

    private static final int GRADE_INDEX_NORMAL   = 0;
    private static final int GRADE_INDEX_SPECIAL  = 1;
    private static final int GRADE_INDEX_RARE     = 2;
    private static final int GRADE_INDEX_LEGEND   = 3;

    private static final Map<String, Integer> GRADE_INDEX_MAP = new HashMap<String, Integer>() {{
        put("일반", GRADE_INDEX_NORMAL);
        put("특별", GRADE_INDEX_SPECIAL);
        put("희귀", GRADE_INDEX_RARE);
        put("전설", GRADE_INDEX_LEGEND);
    }};

    private ViewExplorationDetailPopupBinding binding;
    private BaseActivity baseActivity;
    private NetworkData explorationDetailInfo;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable countdownRunnable;
    private boolean isTimerRunning = false;

    private DaroBannerAdView daroBannerAdView;

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    public SendExplorationDeatilPopupView(Context context) {
        super(context);
        init();
    }

    public SendExplorationDeatilPopupView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SendExplorationDeatilPopupView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    // -------------------------------------------------------------------------
    // Init
    // -------------------------------------------------------------------------

    public void setBaseActivity(BaseActivity baseActivity) {
        this.baseActivity = baseActivity;
    }

    private void init() {
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }

        LayoutInflater inflater = LayoutInflater.from(getContext());
        binding = ViewExplorationDetailPopupBinding.inflate(inflater);
        binding.getRoot().setLayoutParams(
                new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        );
        addView(binding.getRoot());

        binding.txtExplorationFunc.setOnClickListener(v ->
                EventBus.getDefault().post(
                        new EventData(EventData.EVENTBUS_TYPE.PET_EXPLORATION_FUNC_GO, explorationDetailInfo)
                )
        );
    }

    // -------------------------------------------------------------------------
    // Lifecycle
    // -------------------------------------------------------------------------

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopTimer();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    @Override
    public void dismissView() {
        super.dismissView();
        if (daroBannerAdView != null) {
            daroBannerAdView.destroy();
        }
        stopTimer();
    }

    @Override
    public void open(NetworkData data) {
        super.open(data);
        explorationDetailInfo = data;
        Debug.showDebug("------------------>>"+explorationDetailInfo.state);
        stopTimer();
        uiRefresh();
        resetPosition();
    }

    // -------------------------------------------------------------------------
    // Timer
    // -------------------------------------------------------------------------

    private void startTimer() {
        if (isTimerRunning) return;
        isTimerRunning = true;

        countdownRunnable = new Runnable() {
            @Override
            public void run() {
                long remainSeconds = getRemainingSeconds();
                if (remainSeconds <= 0) {
                    stopTimer();
                    uiRefresh();
                } else {
                    updateRemainTimeText(remainSeconds);
                    handler.postDelayed(this, 1000);
                }
            }
        };
        handler.postDelayed(countdownRunnable, 1000);
    }

    private void stopTimer() {
        isTimerRunning = false;
        if (countdownRunnable != null) {
            handler.removeCallbacks(countdownRunnable);
            countdownRunnable = null;
        }
    }

    // -------------------------------------------------------------------------
    // UI
    // -------------------------------------------------------------------------

    @Override
    public void uiRefresh() {
        super.uiRefresh();
        if (explorationDetailInfo == null) return;

        long remainSeconds = getRemainingSeconds();

        if (remainSeconds > 0) {
            showExploringState(remainSeconds);
        } else {
            showFinishedState();
        }
    }

    private void showExploringState(long seconds) {
        explorationDetailInfo.state = "ing";
        explorationDetailInfo.reduce_value = getReduceValue();
        binding.imgExplorationPet.setVisibility(View.VISIBLE);
        binding.imgExplorationFinish.setVisibility(View.GONE);

        updateRemainTimeText(seconds);
        binding.txtExplorationTitle2.setText("어떤 것을 발견해올지 기대돼요");
        binding.txtExplorationFunc.setText("탐험 시간 " + getReduceValue() + "분 줄이기");

        Picasso.get()
                .load(explorationDetailInfo.basic_image_path_no_bg)
                .into(binding.imgExplorationPet);

        startTimer();
    }

    private void showFinishedState() {
        explorationDetailInfo.state = "arrive";
        binding.imgExplorationPet.setVisibility(View.GONE);
        binding.imgExplorationFinish.setVisibility(View.VISIBLE);

        String name = explorationDetailInfo.name;
        binding.txtExplorationTitle1.setText(name + "가 탐험에서 무사히 도착했어요");
        binding.txtExplorationTitle2.setText("무언가 굉장한 것을 가져온 것 같아요!");
        binding.txtExplorationFunc.setText(name + "가 가져온 선물 확인하기");
    }

    private void updateRemainTimeText(long seconds) {
        String remainTime = String.format("%02d:%02d:%02d",
                seconds / 3600,
                (seconds % 3600) / 60,
                seconds % 60
        );
        String fullText = "탐험 완료까지 " + remainTime + " 남았어요";
        binding.txtExplorationTitle1.setText(fullText);
        TextUtil.setTextViewColorPartial(
                binding.txtExplorationTitle1, fullText, remainTime,
                "#FF5050", DefineUtil.lineseedsanskrboldFont, false
        );
    }

    // -------------------------------------------------------------------------
    // Helper
    // -------------------------------------------------------------------------

    private long getRemainingSeconds() {
        String now = TimeUtil.calToDateString(Calendar.getInstance(), "yyyy-MM-dd HH:mm:ss");
        return TimeUtil.differSec(explorationDetailInfo.end_expect_time, now);
    }

    private String getReduceValue() {
        String consValue = ProjectManager.getContsValue("exploration_max_point_data");
        String[] consValueArr = consValue.split("\\|");
        Integer index = GRADE_INDEX_MAP.get(explorationDetailInfo.grade);
        if (index == null || index >= consValueArr.length) return "";
        return consValueArr[index].split(",")[1];
    }

    // -------------------------------------------------------------------------
    // EventBus / Network
    // -------------------------------------------------------------------------

    @Subscribe
    public void onEvent(final EventData event) { }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultJson) {
        super.onNetworkEnd(networkCode, resultJson);
    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultJson) {
        super.onNetworkFail(networkCode, resultJson);
    }

    @Override
    public void onNetworkStart(int networkCode) {
        super.onNetworkStart(networkCode);
    }
}