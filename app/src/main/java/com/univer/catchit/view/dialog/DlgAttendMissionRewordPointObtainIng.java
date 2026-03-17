package com.univer.catchit.view.dialog;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgTodayRewordPointObtainIngBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.view.adapter.RandomPointAdapter;
import com.univer.catchit.view.adapter.decoration.OverlapItemDecoration;

import java.util.ArrayList;


public class DlgAttendMissionRewordPointObtainIng extends BaseDlgFragment {


    private DlgTodayRewordPointObtainIngBinding binding;
    public DialogListener dlgListener;
    private NetworkData pointInfo;
    private RandomPointAdapter randomPointAdapter;
    private ArrayList<NetworkData> randomPointList;
    private LinearLayoutManager layoutManager;
    private int centerPosition = -1;
    private boolean isMove = true;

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

    }

    @Override
    public void init() {



        randomPointList = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            NetworkData data = new NetworkData();
            data.point = ""+(100 * (i + 1));
            randomPointList.add(data);
        }

        NetworkData data1 = new NetworkData();
        data1.point = "5000";
        randomPointList.add(data1);

        NetworkData data2 = new NetworkData();
        data2.point = "10000";
        randomPointList.add(data2);
        /*
        광고 설정
         */

        if (BaseActivity.popupAdview != null && BaseActivity.popupAdview.length > 1 && BaseActivity.popupAdview[1] != null) {
            ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView, BaseActivity.popupAdview[1]);
        } else {
            ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView, 1);
        }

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
        binding.listRandomPoint.postDelayed(new Runnable() {
            @Override
            public void run() {
                if(isMove){
                    binding.listRandomPoint.smoothScrollBy(0, 1000);
                    binding.listRandomPoint.postDelayed(this, 50);
                }

            }
        }, 50);

        // 스크롤 이벤트로 중앙 position 계산
        binding.listRandomPoint.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                calculateCenterPosition();
            }
        });

        startCountdown();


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

    @Override
    public void uiRefresh() {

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

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {

    }

    @Override
    public void onActivityCreated(Bundle arg0) {
        super.onActivityCreated(arg0);
        getDialog().getWindow()
                .getAttributes().windowAnimations = R.style.DialogAnimation;
    }

    private CountDownTimer countDownTimer;
    private boolean isCountDown = false;
    public void startCountdown() {
        if(isCountDown)return;
        isCountDown = true;
//        binding.txtObtainPointCounter.setText("3");
//        binding.circularPetProgressBar.setProgress(0);

        // 3초부터 시작, 1초 간격으로 tick
        countDownTimer = new CountDownTimer(5000, 1000) { // 총 3초, 1초 간격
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
        // 카운트다운 완료 시 실행할 작업

        if (!isRewordBonusPointNetwork) {
            isRewordBonusPointNetwork = true;
            String point = pointInfo.point_val;
            isMove = false;
            binding.listRandomPoint.setVisibility(View.GONE);
            binding.txtRandomPoint.setText(point+"P");
            binding.txtRandomPoint.setVisibility(View.VISIBLE);

            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    dismiss();
                    DlgData dlgData = new DlgData();
                    dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                    if (dlgListener != null) dlgListener.onSendDlgData(dlgData);
                }
            },1000);
        }


    }
}
