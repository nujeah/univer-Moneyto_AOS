package com.univer.catchit.view.screen.sub.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;
import com.skydoves.balloon.Balloon;
import com.skydoves.balloon.BalloonAnimation;
import com.squareup.picasso.Picasso;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentGiftconBrandListBinding;
import com.univer.catchit.databinding.FragmentGiftconListBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.GiftconBrandAdapter;
import com.univer.catchit.view.adapter.GiftconProductAdapter;
import com.univer.catchit.view.adapter.decoration.TwoGridSpacesItemDecoration;
import com.univer.catchit.view.screen.view.GiftOrderbyView;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;


public class FragmentGiftconBrandList extends BaseFragment {

    public Handler uiHandler;
    private FragmentGiftconBrandListBinding binding;
    private BaseActivity baseActivity;
    private GiftconBrandAdapter giftconBrandAdapter;
    private ArrayList<NetworkData> giftBrandList;


    private NetworkData recentOrderInfo;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
        uiHandler = new Handler();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentGiftconBrandListBinding.inflate(inflater, container, false);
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
        giftconBrandAdapter = new GiftconBrandAdapter(getActivity());
        giftconBrandAdapter.setParentAct((BaseActivity) getActivity());
        giftconBrandAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                NetworkData giftInfo = giftBrandList.get(position);
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.GIFTCON_SEARCH, giftInfo, false);
            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        binding.listGiftcon.setNestedScrollingEnabled(false);
        binding.listGiftcon.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.listGiftcon.setAdapter(giftconBrandAdapter);

        /*
        클릭 설정
         */
        binding.llRecentOrderInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.PRODUCT_DETAIL, recentOrderInfo, false);
            }
        });


        NetworkData params = new NetworkData();
        params.func_type = "brand_kt";
        callRetrofit.gift(NetworkConstant.GIFT_BRAND ,params);
        dataUpdate();

        NetworkData params1 = new NetworkData();
        params1.func_type = "recent_my_payment_info_kt";
        callRetrofit.gift(NetworkConstant.GIFT_RECENT_MY_PAYMENT_INFO,params1);




    }


    @Override
    public void onStart() {
        super.onStart();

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
//        if(networkCode == NetworkConstant.GIFT_LIST){
//            super.onNetworkStart(networkCode);
//        }
    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);
        if(networkCode == NetworkConstant.GIFT_BRAND){
            giftBrandList = resultData.list;
            giftconBrandAdapter.setArrayList(giftBrandList);
            giftconBrandAdapter.notifyDataSetChanged();
        }
        else if(networkCode == NetworkConstant.GIFT_RECENT_MY_PAYMENT_INFO){
            NetworkData info = resultData.data;
            if(info!=null){
                binding.llRecentOrderInfo.setVisibility(View.VISIBLE);
                settingRecentOrderInfo(info);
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


    private void settingRecentOrderInfo(NetworkData recentOrderInfo){
        this.recentOrderInfo = recentOrderInfo;
        binding.txtRecentBrandName.setText(recentOrderInfo.brand_name);
        binding.txtRecentProductName.setText(recentOrderInfo.goods_name);
        binding.txtRecentProductPoint.setText(TextUtil.makeStringWithComma(recentOrderInfo.sale_price,false)+"P");
        if(!TextUtil.isNull(recentOrderInfo.goods_img_s)){
            Picasso.get().load(recentOrderInfo.goods_img_s).into(binding.imgRecentGiftcon);
        }
    }

}



