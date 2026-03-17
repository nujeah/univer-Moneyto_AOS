package com.univer.catchit.view.screen.sub.fragment;

import static com.univer.catchit.base.BaseApplication.getContext;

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
import com.univer.catchit.databinding.FragmentMyInquiryListBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.view.adapter.InquiryAdapter;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;


public class FragmentMyInquiryList extends BaseFragment {


    private FragmentMyInquiryListBinding binding;
    private BaseActivity baseActivity;
    private InquiryAdapter inquiryAdapter;
    private ArrayList<NetworkData> inquiryList;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMyInquiryListBinding.inflate(inflater, container, false);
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
        inquiryAdapter = new InquiryAdapter(getActivity());
        inquiryAdapter.setParentAct(baseActivity);
        inquiryAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                inquiryList.get(position).isOpen = !inquiryList.get(position).isOpen;
                inquiryAdapter.notifyItemChanged(position);
            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        //binding.listInquiry.setNestedScrollingEnabled(true);
        binding.listInquiry.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.listInquiry.setAdapter(inquiryAdapter);

        dataUpdate();
    }

    @Override
    public void onStart() {
        super.onStart();

    }

    @Override
    public void dataUpdate() {
        NetworkData params = new NetworkData();
        params.func_type = "select";
        params.board_type = "inquiry";
        callRetrofit.board(NetworkConstant.BOARD_SELECT , params);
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
        if(networkCode == NetworkConstant.BOARD_SELECT){
            inquiryList = null;
            inquiryList = resultData.list;
            inquiryAdapter.setArrayList(inquiryList);
            inquiryAdapter.notifyDataSetChanged();

            binding.txtEmpty.setVisibility(View.GONE);
            binding.listInquiry.setVisibility(View.GONE);
            if(inquiryList == null || inquiryList.size() ==0) binding.txtEmpty.setVisibility(View.VISIBLE);
            else binding.listInquiry.setVisibility(View.VISIBLE);
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);

    }

    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.INQUIRY_REG_COMPLETE){
            dataUpdate();
        }
    }

}



