package com.univer.catchit.view.screen.sub.fragment;

import android.graphics.Rect;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMyWithdrawalBinding;
import com.univer.catchit.databinding.FragmentMyWithdrawalReasonBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.PointBreakdownAdapter;
import com.univer.catchit.view.adapter.WithdrawalReasonAdapter;
import com.univer.catchit.view.dialog.DlgAlertIconSelect;
import com.univer.catchit.view.screen.main.activity.MainActivity;

import org.checkerframework.checker.units.qual.A;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;


public class FragmentMyWithdrawalReason extends BaseFragment {


    private FragmentMyWithdrawalReasonBinding binding;
    private BaseActivity baseActivity;
    private WithdrawalReasonAdapter withdrawalReasonAdapter;
    private ArrayList<NetworkData> reasonList;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMyWithdrawalReasonBinding.inflate(inflater, container, false);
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
        키보드 설정
         */
        binding.getRoot().getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect r = new Rect();
                binding.getRoot().getWindowVisibleDisplayFrame(r);
                int heightDiff = binding.getRoot().getRootView().getHeight() - r.height();
                if (heightDiff > 0.25 * binding.getRoot().getRootView().getHeight()) {
                    // 키보드가 올라온 경우
                } else {
                    // 키보드가 내려간 경우
                    binding.viewDirectInput.clearFocus();

                    // 1. 리사이클러뷰에서 1번 포지션의 ViewHolder를 가져옵니다.
                    WithdrawalReasonAdapter.ItemViewHolder holder =
                            (WithdrawalReasonAdapter.ItemViewHolder) binding.listWithdrawalReason.findViewHolderForAdapterPosition(1);

                    if (holder != null) {
                        // 2. 바인딩을 통해 해당 커스텀 뷰에 접근하여 clearFocus 호출
                        // holder.itemWithdrawalReasonBinding을 통해 레이아웃 내부 뷰에 바로 접근 가능합니다.
                        holder.itemWithdrawalReasonBinding.viewReasonSubInfo3.clearFocus();
                        // 추가 팁: 만약 커스텀 뷰 내부의 특정 EditText에 포커스가 있다면
                        // 커스텀 뷰 내부에 EditText를 반환하는 getEditText()가 있을 경우 아래처럼도 가능합니다.
                        // holder.itemWithdrawalReasonBinding.viewReasonSubInfo3.getEditText().clearFocus();
                    }


                }
            }
        });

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
        binding.txtWithdrawalGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DlgAlertIconSelect dlgAlertIconSelect = new DlgAlertIconSelect();
                dlgAlertIconSelect.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                            String subReason = "";
                            ArrayList<String> selectReasonList = new ArrayList<>();
                            boolean isPos1Select = false;

                            for(NetworkData item: reasonList){
                                if(item.isSelect){
                                    if(item.title.equals("직접 입력")){
                                        String directReason = binding.viewDirectInput.getString();
                                        if(!TextUtil.isNull(directReason))selectReasonList.add(directReason);
                                    }else{
                                        selectReasonList.add(item.title);
                                    }
                                    if(item.title.equals("잘 이용하지 않아요/쓰지 않는 앱이에요") && !isPos1Select){
                                        subReason = item.withdrawal_reason2;
                                        isPos1Select = true;
                                    }
                                }
                            }
                            if(!selectReasonList.isEmpty()){
                                if(isPos1Select && !TextUtil.isNull(subReason)){
                                    selectReasonList.add(subReason);
                                }
                                NetworkData params = new NetworkData();
                                params.func_type = "withdrawal";
                                params.withdrawal_reason = TextUtils.join(",",selectReasonList);
                                Debug.showDebug("---------------------------탈퇴사유>>"+params.withdrawal_reason);
                                callRetrofit.profile(NetworkConstant.PROFILE_WITHDRAWAL , params);
                            }
                        }
                    }
                },"아니오","탈퇴하기","회원을 탈퇴하면\n" +
                        "7일 간 재가입이 불가능해요.","그래도 탈퇴할까요?", R.drawable.img_pop_deer_02, true, true,false);
                baseActivity.dialogShow(dlgAlertIconSelect,"DLG_ALERT_ICON_SELECT");
            }
        });


        binding.txtWithdrawalStop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.finish();
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.WITHDRAWAL_FINISH_GO_HOME));
            }
        });


        /*
        탈퇴 사유 리스트 만들기
         */
        String consValue = ProjectManager.getContsValue("withdrawal_reason_new");
        if(!TextUtil.isNull(consValue)){
            reasonList = new ArrayList<>();
            String[] consValueArr = consValue.split("\\|");
            for (String reason : consValueArr) {
                NetworkData item = new NetworkData();
                item.title = reason;
                item.isSelect = false;
                reasonList.add(item);
            }
        }

        /*
        어답터 설정
         */
        withdrawalReasonAdapter = new WithdrawalReasonAdapter(getActivity());
        withdrawalReasonAdapter.setParentAct(baseActivity);
        withdrawalReasonAdapter.setArrayList(reasonList);
        withdrawalReasonAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                if(view.getId() == R.id.txtWithdrawalPointGo){
                    baseActivity.finish();
                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.WITHDRAWAL_FINISH_GO_HOME));
                }else if(view.getId() == R.id.txtWithdrawalInquiryGo){
                    baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_INQUIRY, null,false);
                }else if(view.getId() == R.id.txtWithdrawalInviteGo){
                    baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_FRIEND_INVITE, null,false);
                }
                else{
//                    int selectIdx = -1;
//                    for(int cnt = 0; cnt< reasonList.size(); cnt++){
//                        if(reasonList.get(cnt).isSelect){
//                            selectIdx = cnt;
//                        }
//                    }
//                    if(selectIdx == -1 || selectIdx != position){
//                        binding.viewDirectInput.setString(null);
//                        binding.viewDirectInput.setVisibility(View.GONE);
//                        for (NetworkData item : reasonList){
//                            item.isSelect = false;
//                        }
//                        reasonList.get(position).isSelect = !reasonList.get(position).isSelect;
//                        if(reasonList.get(position).title.equals("직접 입력") && reasonList.get(position).isSelect){
//                            binding.viewDirectInput.setVisibility(View.VISIBLE);
//                            binding.viewDirectInput.showKeyboard(baseActivity);
//                        }else{
//                            binding.viewDirectInput.hiddenKeyboard(baseActivity);
//                        }
//                        withdrawalReasonAdapter.notifyDataSetChanged();
//                        btnCheck();
//                    }


                    reasonList.get(position).isSelect = !reasonList.get(position).isSelect;


                    binding.viewDirectInput.setString(null);
                    binding.viewDirectInput.setVisibility(View.GONE);

                    for(NetworkData item : reasonList){
                        if(item.title.equals("직접 입력") && item.isSelect){
                            binding.viewDirectInput.setVisibility(View.VISIBLE);
                        }
                    }

                    if(reasonList.get(position).title.equals("직접 입력") && reasonList.get(position).isSelect){
                        binding.viewDirectInput.showKeyboard(baseActivity);
                    }else{
                        binding.viewDirectInput.hiddenKeyboard(baseActivity);
                    }
                    withdrawalReasonAdapter.notifyDataSetChanged();
                    btnCheck();
                }

            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        binding.listWithdrawalReason.setNestedScrollingEnabled(true);
        binding.listWithdrawalReason.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.listWithdrawalReason.setAdapter(withdrawalReasonAdapter);

        /*
        UI설정
         */
        NetworkData userInfo = ProjectManager.getUserInfo();
        binding.txtWithdrawalTitle.setText(userInfo.name+"님이 계정을\n" +
                "삭제하려는 이유가 궁금해요.");
        binding.viewDirectInput.setViewId("viewDirectInput");

        btnCheck();
    }

    private void btnCheck(){
        binding.txtWithdrawalGo.setVisibility(View.GONE);
        ArrayList<String> selectReasonList = new ArrayList<>();
        for(NetworkData item: reasonList){
            if(item.isSelect){
                if(item.title.equals("직접 입력")){
                    String directReason = binding.viewDirectInput.getString();
                    if(!TextUtil.isNull(directReason))selectReasonList.add(item.title);
                }else{
                    selectReasonList.add(item.title);
                }
            }
        }
        if(selectReasonList.size()>0){
            binding.txtWithdrawalGo.setVisibility(View.VISIBLE);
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
        super.onNetworkStart(networkCode);

    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);
        if(networkCode == NetworkConstant.PROFILE_WITHDRAWAL){
            DlgAlertIconSelect dlgAlertIconSelect = new DlgAlertIconSelect();
            dlgAlertIconSelect.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    baseActivity.stopJob();
                    baseActivity.stopPedometerService();
                    PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP_TMP,0);
                    PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_MEASURE_DATE,"");
                    PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP,0);
                    PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP_TMP2, 0);
                    PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_START_FRAG,false);
                    PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_ON_OFF,"");
                    ProjectManager.removeUserInfo();
                    BaseActivity.allActivityClose();
                    baseActivity.goLoginAct(DefineUtil.LOGIN_TYPE.LOGIN);
                }
            },"탈퇴하기","","다음에 또 뵙고 싶어요!","더 많은 포인트와 펫을 준비해둘게요.", R.drawable.img_pop_deer_02, true, false,true);
            baseActivity.dialogShow(dlgAlertIconSelect,"DLG_ALERT_ICON_SELECT");
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);


    }


    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.EDIT_INPUT_START){
            String viewId = event.getData().toString();
            if(!TextUtil.isNull(viewId)){
                if(viewId.equals("viewReasonSubInfo3")){
                    // 1. 리사이클러뷰에서 1번 포지션의 ViewHolder를 가져옵니다.
                    WithdrawalReasonAdapter.ItemViewHolder holder =
                            (WithdrawalReasonAdapter.ItemViewHolder) binding.listWithdrawalReason.findViewHolderForAdapterPosition(1);
                    if (holder != null) {
                        // 2. 바인딩을 통해 해당 커스텀 뷰에 접근하여 clearFocus 호출
                        String text = holder.itemWithdrawalReasonBinding.viewReasonSubInfo3.getString();
                        reasonList.get(1).withdrawal_reason2 = text;
                    }
                }else{
                    btnCheck();
                }
            }
        }

    }

}



