package com.univer.catchit.view.screen.sub.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMyAttendHistoryListBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.AttendRewordHistoryAdapter;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.ArrayList;


public class FragmentMyAttendHistoryList extends BaseFragment {


    private FragmentMyAttendHistoryListBinding binding;
    private BaseActivity baseActivity;
    private AttendRewordHistoryAdapter attendRewordHistoryAdapter;
    private ArrayList<NetworkData> attendRewordHistoryList;

    private int position;


    public void setPosition(int position){
        this.position = position;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMyAttendHistoryListBinding.inflate(inflater, container, false);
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
        attendRewordHistoryAdapter = new AttendRewordHistoryAdapter(getActivity());
        attendRewordHistoryAdapter.setParentAct(baseActivity);
        attendRewordHistoryAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                NetworkData historyInfo = attendRewordHistoryList.get(position);
                if(TextUtil.isNull(historyInfo.reword_type)){
                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ATTEND_HISTORY_GO,historyInfo));
                    baseActivity.finish();
                }
            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        //binding.listInquiry.setNestedScrollingEnabled(true);
        binding.listAttendReword.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.listAttendReword.setAdapter(attendRewordHistoryAdapter);




    }

    @Override
    public void onStart() {
        super.onStart();
        dataUpdate();
    }

    @Override
    public void dataUpdate() {
        NetworkData params = new NetworkData();
        params.func_type = "attend_reword_history";
        params.receive_yn = (position ==0) ? "n" :"y";
        callRetrofit.profile(NetworkConstant.PROFILE_ATTEND_REWORD_HISTORY, params);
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
        if(networkCode == NetworkConstant.PROFILE_ATTEND_REWORD_HISTORY){
            attendRewordHistoryList = resultData.list;
            attendRewordHistoryAdapter.setArrayList(attendRewordHistoryList);
            attendRewordHistoryAdapter.notifyDataSetChanged();

            binding.listAttendReword.setVisibility(View.GONE);
            binding.llEmpty.setVisibility(View.GONE);
            if(attendRewordHistoryList == null || attendRewordHistoryList.size()==0){
                binding.llEmpty.setVisibility(View.VISIBLE);
                if(position==0) binding.txtEmpty.setText("획득 가능한 보상이\n아직 없어요");
                else binding.txtEmpty.setText("획득 완료한 보상이\n아직 없어요");
            }else{
                binding.listAttendReword.setVisibility(View.VISIBLE);
            }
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



