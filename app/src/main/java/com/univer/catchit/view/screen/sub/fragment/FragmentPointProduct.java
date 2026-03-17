package com.univer.catchit.view.screen.sub.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;

import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentPointProductBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.GiftconProductAdapter;
import com.univer.catchit.view.adapter.PointProductAdapter;
import com.univer.catchit.view.adapter.decoration.TwoGridSpacesItemDecoration;
import com.univer.catchit.view.dialog.DlgAlertPointWarning;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;


public class FragmentPointProduct extends BaseFragment {


    private FragmentPointProductBinding binding;
    private BaseActivity baseActivity;

    private PointProductAdapter pointProductAdapter;
    private ArrayList<NetworkData> pointProductList;




    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPointProductBinding.inflate(inflater, container, false);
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
        binding.viewTitle.txtTitle.setText("포인트 충전");
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.llCurrentPoint.setVisibility(View.VISIBLE);
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        /*
        현재 포인트 정보 추출
         */
        NetworkData userInfo = ProjectManager.getUserInfo();
        binding.viewTitle.txtCurrentPoint.setText(TextUtil.makeStringWithComma(userInfo.total_point,false) +"P");

        pointProductAdapter = new PointProductAdapter(getActivity());
        pointProductAdapter.setParentAct((BaseActivity) getActivity());
        pointProductAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                NetworkData pointProductInfo = pointProductList.get(position);
                baseActivity.purchaseItem(pointProductInfo.inapp_id);
//                baseActivity.goPgWeb(pointProductInfo);
            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        int space = (int) (12 * DefineUtil.DESTINY);
        int bSpace = (int) (20 * DefineUtil.DESTINY);
        binding.listPointProduct.setNestedScrollingEnabled(false);
        binding.listPointProduct.setLayoutManager(new GridLayoutManager(getActivity(), 2));
        binding.listPointProduct.addItemDecoration(new TwoGridSpacesItemDecoration(space,bSpace,getActivity()));
        binding.listPointProduct.setAdapter(pointProductAdapter);


        binding.txtPointWarning.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DlgAlertPointWarning dlgAlertPointWarning = new DlgAlertPointWarning();
                dlgAlertPointWarning.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {

                    }
                });
                baseActivity.dialogShow(dlgAlertPointWarning,"DLG_ALERT_POINT_WARNING");
            }
        });

        dataUpdate();
        profileSetting();
    }


    @Override
    public void dataUpdate() {

        NetworkData params = new NetworkData();
        params.func_type = "point_product_list";
        callRetrofit.product(NetworkConstant.PRODUCT_POINT_LIST, params);

    }

    private void profileSetting(){
        NetworkData params  = new NetworkData();
        params.func_type = "select";
        callRetrofit.profile(NetworkConstant.PROFILE_SELECT, params);
    }

    @Override
    public void uiRefresh() {

        pointProductAdapter.setArrayList(pointProductList);
        pointProductAdapter.notifyDataSetChanged();

    }

    @Override
    public void onBack() {

    }

    @Override
    public void onNetworkStart(int networkCode) {
        if(networkCode != NetworkConstant.PROFILE_SELECT){
            super.onNetworkStart(networkCode);
        }

    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);
        if(networkCode == NetworkConstant.PRODUCT_POINT_LIST){
            pointProductList =resultData.list;
            baseActivity.getInAppItem(pointProductList);
            uiRefresh();
        }
        else if(networkCode == NetworkConstant.PROFILE_SELECT){
            ProjectManager.saveNetworkUserInfo(resultData);
            NetworkData userInfo = ProjectManager.getUserInfo();
            binding.viewTitle.txtCurrentPoint.setText(TextUtil.makeStringWithComma(userInfo.total_point,false) +"P");
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);
    }

    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.STORE_PAYMENT_SUCCESS){
            NetworkData userInfo = ProjectManager.getUserInfo();
            binding.viewTitle.txtCurrentPoint.setText(TextUtil.makeStringWithComma(userInfo.total_point,false) +"P");
        }else if(event.getEvent() == EventData.EVENTBUS_TYPE.PAYMENT_COMPLETE){
            profileSetting();
        }
    }

}



