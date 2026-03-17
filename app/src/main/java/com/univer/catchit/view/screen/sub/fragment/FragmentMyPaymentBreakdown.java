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
import com.univer.catchit.databinding.FragmentMyNoticeBinding;
import com.univer.catchit.databinding.FragmentMyPaymentBreakdownBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.view.adapter.NoticeAdapter;
import com.univer.catchit.view.adapter.PaymentDateAdapter;

import org.checkerframework.checker.units.qual.A;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;


public class FragmentMyPaymentBreakdown extends BaseFragment {


    private FragmentMyPaymentBreakdownBinding binding;
    private BaseActivity baseActivity;
    private PaymentDateAdapter paymentDateAdapter;
    private ArrayList<NetworkData> pointUseBreakdownlist;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMyPaymentBreakdownBinding.inflate(inflater, container, false);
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
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.txtTitle.setText("구매 내역");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        /*
        어답터 설정
         */
        paymentDateAdapter = new PaymentDateAdapter(getActivity());
        paymentDateAdapter.setParentAct(baseActivity);
        paymentDateAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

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
        binding.listPaymentDate.setNestedScrollingEnabled(true);
        binding.listPaymentDate.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.listPaymentDate.setAdapter(paymentDateAdapter);

    }

    @Override
    public void onStart() {
        super.onStart();
        dataUpdate();
    }

    @Override
    public void dataUpdate() {
        NetworkData params =new NetworkData();
        params.func_type = "point_use_breakdown";
        callRetrofit.profile(NetworkConstant.PROFILE_POINT_USE_BREAKDOWN, params);

    }

    @Override
    public void uiRefresh() {

        if(pointUseBreakdownlist!=null && pointUseBreakdownlist.size()>0){
            paymentDateAdapter.setArrayList(pointUseBreakdownlist);
            paymentDateAdapter.notifyItemRangeChanged(0, pointUseBreakdownlist.size());
        }

        binding.txtEmpty.setVisibility(View.GONE);
        binding.listPaymentDate.setVisibility(View.GONE);
        if(pointUseBreakdownlist== null || pointUseBreakdownlist.size() == 0){
            binding.txtEmpty.setVisibility(View.VISIBLE);
        }else{
            binding.listPaymentDate.setVisibility(View.VISIBLE);
        }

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
        if(networkCode == NetworkConstant.PROFILE_POINT_USE_BREAKDOWN){
            pointUseBreakdownlist = null;
            pointUseBreakdownlist = resultData.list;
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



