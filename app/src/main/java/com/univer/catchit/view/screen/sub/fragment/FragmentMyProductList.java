package com.univer.catchit.view.screen.sub.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMyProductListBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.view.adapter.MyProductAdapter;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.ArrayList;


public class FragmentMyProductList extends BaseFragment {


    private FragmentMyProductListBinding binding;
    private BaseActivity baseActivity;
    private MyProductAdapter myProductAdapter;
    private ArrayList<NetworkData> myProductList;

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
        binding = FragmentMyProductListBinding.inflate(inflater, container, false);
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
        myProductAdapter = new MyProductAdapter(getActivity());
        myProductAdapter.setParentAct(baseActivity);
        myProductAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                NetworkData productInfo = myProductList.get(position);
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_PRODUCT_DETAIL, productInfo, false);
            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        //binding.listInquiry.setNestedScrollingEnabled(true);
        binding.listProduct.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.listProduct.setAdapter(myProductAdapter);

        /*
        기본 영역 설정
         */
        if(position == 0){
            binding.txtEmpty.setText("구매한 상품이 없어요");
            binding.imgEmpty.setBackgroundResource(R.drawable.img_shopping);
        }
        else{
            binding.txtEmpty.setText("사용한 상품이 없어요");
            binding.imgEmpty.setBackgroundResource(R.drawable.img_buy);
        }
        /*
        클릭 설정
         */
        binding.txtGiftGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.GIFTCON, null,true);
            }
        });

    }

    @Override
    public void onStart() {
        super.onStart();
        dataUpdate();
    }

    @Override
    public void dataUpdate() {
        NetworkData params = new NetworkData();
        params.func_type = "my_payment";
        params.use_type = (position ==0) ? "ing" :"use";
        callRetrofit.gift(NetworkConstant.GIFT_MY_PAYMENT, params);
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
        if(networkCode == NetworkConstant.GIFT_MY_PAYMENT){
            myProductList = resultData.list;
            myProductAdapter.setArrayList(myProductList);
            myProductAdapter.notifyDataSetChanged();

            binding.listProduct.setVisibility(View.GONE);
            binding.llEmpty.setVisibility(View.GONE);
            if(myProductList!=null && myProductList.size()>0){
                binding.listProduct.setVisibility(View.VISIBLE);
            }else{
                binding.llEmpty.setVisibility(View.VISIBLE);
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



