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
import com.univer.catchit.databinding.FragmentFaqBinding;
import com.univer.catchit.databinding.FragmentMyNoticeBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.NoticeAdapter;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;


public class FragmentFaq extends BaseFragment {


    private FragmentFaqBinding binding;
    private BaseActivity baseActivity;
    private NoticeAdapter faqAdapter;
    private ArrayList<NetworkData> faqList;
    private NetworkData receiveData;

    public void setData(NetworkData receiveData){
        this.receiveData = receiveData;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFaqBinding.inflate(inflater, container, false);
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
        binding.viewTitle.txtTitle.setText("자주 묻는 질문");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        /*
        어답터 설정
         */
        faqAdapter = new NoticeAdapter(getActivity());
        faqAdapter.setParentAct(baseActivity);
        faqAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                faqList.get(position).isOpen = !faqList.get(position).isOpen;
                faqAdapter.notifyDataSetChanged();
            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        binding.listNotice.setNestedScrollingEnabled(true);
        binding.listNotice.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.listNotice.setAdapter(faqAdapter);

        binding.txtInquiryGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_INQUIRY, null, false);
            }
        });

    }



    @Override
    public void dataUpdate() {

        NetworkData params = new NetworkData();
        params.func_type = "select";
        params.board_type = "faq";
        params.os = "android";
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
            faqList = null;
            faqList = resultData.list;
            int selectPos = -1;
            if(receiveData!=null && !TextUtil.isNull(receiveData.board_id)){
                if(faqList!=null && faqList.size()>0){
                    for(int cnt=0; cnt<faqList.size(); cnt++){
                        if(faqList.get(cnt).board_id.equals(receiveData.board_id)){
                            selectPos = cnt;
                            faqList.get(cnt).isOpen = true;
                        }
                    }
                }
            }
            faqAdapter.setArrayList(faqList);
            faqAdapter.notifyDataSetChanged();
            if(selectPos>=0){
                binding.listNotice.smoothScrollToPosition(selectPos);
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



