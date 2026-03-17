package com.univer.catchit.view.screen.sub.fragment;

import android.os.Bundle;
import android.os.Handler;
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
import com.univer.catchit.databinding.FragmentMyPointBreakdownBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.PointBreakdownAdapter;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.ArrayList;


public class FragmentMyPointBreakdown extends BaseFragment {


    private FragmentMyPointBreakdownBinding binding;
    private BaseActivity baseActivity;
    private PointBreakdownAdapter pointBreakdownAdapter;
    private NetworkData pointBreakdownInfo;
    private ArrayList<NetworkData> pointBreakdownlist;
    final int THRESHOLD_PX = 100; // 바닥까지 남은 px가 100 이하일 때 호출


    //---------->> 페이징 설정관련
    private boolean isLoading = false;
    private boolean isLastPage = false;
    private int page = 1;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMyPointBreakdownBinding.inflate(inflater, container, false);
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
    public void onStart() {
        super.onStart();
        dataUpdate();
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
        binding.viewTitle.txtTitle.setText("적립 내역");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        /*
        어답터 설정
         */
        if(pointBreakdownlist == null)pointBreakdownlist = new ArrayList<>();
        pointBreakdownAdapter = new PointBreakdownAdapter(getActivity());
        pointBreakdownAdapter.setParentAct(baseActivity);
        pointBreakdownAdapter.setArrayList(pointBreakdownlist);
        pointBreakdownAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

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
        binding.listPointBreakdown.setNestedScrollingEnabled(true);
        binding.listPointBreakdown.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.listPointBreakdown.setAdapter(pointBreakdownAdapter);


        binding.nestedScrollView.getViewTreeObserver().addOnScrollChangedListener(() -> {
            View child = binding.nestedScrollView.getChildAt(0);
            int diff = child.getBottom() - (binding.nestedScrollView.getScrollY() + binding.nestedScrollView.getHeight());

            if (diff <= THRESHOLD_PX && !isLoading && !isLastPage) {
                isLoading = true;
                page ++;
                dataUpdate();
            }
        });

    }



    @Override
    public void dataUpdate() {
        NetworkData params =new NetworkData();
        params.func_type = "point_breakdown";
        params.page =""+page;
        params.limit = "50";
        callRetrofit.profile(NetworkConstant.PROFILE_POINT_BREAKDOWN, params);
    }

    @Override
    public void uiRefresh() {
        binding.txtTotalAccumulatePoint.setText(null);
        binding.txtTotalPoint.setText(null);
        binding.txtTotalAccumulatePointByFoot.setText(null);
        binding.txtTotalAccumulatePointByMap.setText(null);
        binding.txtEmpty.setVisibility(View.GONE);

        if(pointBreakdownInfo!=null){
            binding.txtTotalAccumulatePoint.setText(TextUtil.makeStringWithComma(pointBreakdownInfo.total_accumulate_point,false)+"P");
            binding.txtTotalPoint.setText(TextUtil.makeStringWithComma(pointBreakdownInfo.total_point,false)+"P");
            binding.txtTotalAccumulatePointByFoot.setText(TextUtil.makeStringWithComma(pointBreakdownInfo.total_foot_accumulate_point,false)+"P");
            binding.txtTotalAccumulatePointByMap.setText(TextUtil.makeStringWithComma(pointBreakdownInfo.total_map_accumulate_point,false)+"P");
        }

        if(pointBreakdownlist!=null && pointBreakdownlist.size()>0){
            pointBreakdownAdapter.setArrayList(pointBreakdownlist);
            pointBreakdownAdapter.notifyItemRangeChanged(0, pointBreakdownlist.size());
        }
        if(pointBreakdownlist== null || pointBreakdownlist.size() == 0){
            binding.txtEmpty.setVisibility(View.VISIBLE);
        }

        if(isLastPage){
            binding.progressSmall.setVisibility(View.GONE);
        }else{
            binding.progressSmall.setVisibility(View.VISIBLE);
        }

    }

    @Override
    public void onBack() {

    }

    @Override
    public void onNetworkStart(int networkCode) {
        if(networkCode == NetworkConstant.PROFILE_POINT_BREAKDOWN){
            if(pointBreakdownlist ==null || pointBreakdownlist.size() ==0)super.onNetworkStart(networkCode);
        }
    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);
        if(networkCode == NetworkConstant.PROFILE_POINT_BREAKDOWN){
            isLoading = false;

            pointBreakdownInfo = resultData.data;

            //------------------>> 마지막 페이지인지 검사
            if(resultData.list ==null || resultData.list.size() ==0) isLastPage =true;
            else if(resultData.list.size()<50)isLastPage =true;

            boolean isScorll = true;
            if(pointBreakdownlist.size()==0){
                isScorll = false;
            }
            pointBreakdownlist.addAll(resultData.list);
            uiRefresh();

            if(isScorll){
                binding.nestedScrollView.post(() -> {
                    // 현재 스크롤 위치에서 100px 아래로 이동
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            binding.nestedScrollView.smoothScrollBy(0, 100);
                        }
                    },300);

                });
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



