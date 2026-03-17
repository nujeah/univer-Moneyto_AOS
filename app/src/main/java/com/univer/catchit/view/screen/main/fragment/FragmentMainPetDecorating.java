package com.univer.catchit.view.screen.main.fragment;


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
import com.univer.catchit.databinding.FragmentMainPetDecoratingBinding;
import com.univer.catchit.databinding.FragmentMainPetGrowingBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.PetProductAdapter;
import com.univer.catchit.view.adapter.PetSkinProductAdapter;
import com.univer.catchit.view.adapter.decoration.ThreeGridSpacesItemDecoration;
import com.univer.catchit.view.adapter.decoration.TwoGridSpacesItemDecoration;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;


public class FragmentMainPetDecorating extends BaseFragment {


    private FragmentMainPetDecoratingBinding binding;
    private BaseActivity baseActivity;

    private NetworkData petInfo;
    private PetSkinProductAdapter petSkinProductAdapter;
    private ArrayList<NetworkData> skinList;


    public void setPetInfo(NetworkData petInfo) {
        this.petInfo = petInfo;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMainPetDecoratingBinding.inflate(inflater, container, false);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);

        init();


        return binding.getRoot();
    }

    @Override
    public void onStart() {
        super.onStart();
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


        petSkinProductAdapter = new PetSkinProductAdapter(getActivity());
        petSkinProductAdapter.setParentAct((BaseActivity) getActivity());
        petSkinProductAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                if(skinList == null || position>=skinList.size()) return;
                for (NetworkData item : skinList) item.isSelect = false;
                skinList.get(position).isSelect = true;
                petSkinProductAdapter.notifyDataSetChanged();
                checkPaymentGo();

            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        int space = (int) (15 * DefineUtil.DESTINY);
        int bSpace = (int) (8 * DefineUtil.DESTINY);
        binding.listPetSkin.setNestedScrollingEnabled(false);
        binding.listPetSkin.setLayoutManager(new GridLayoutManager(getActivity(), 3));
        binding.listPetSkin.addItemDecoration(new ThreeGridSpacesItemDecoration(space, bSpace, getActivity()));
        binding.listPetSkin.setAdapter(petSkinProductAdapter);

        /*
        클릭 설정
         */
        FragmentMainPet.txtPayment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int selectPos = -1;
                for (int cnt = 0; cnt < skinList.size(); cnt++) {
                    if (skinList.get(cnt).isSelect) {
                        selectPos = cnt;
                        break;
                    }
                }
                if (selectPos > -1) {
                    if (FragmentMainPet.txtPayment.getText().toString().equals("장착하기")) {
                        NetworkData params = new NetworkData();
                        params.func_type = "pet_skin_change";
                        params.user_pet_id = petInfo.my_pet_info.user_pet_id;
                        params.pet_image_id = skinList.get(selectPos).pet_image_id;
                        callRetrofit.pet(NetworkConstant.PET_SKIN_CHANGE, params);
                    } else {
                        NetworkData paymentInfo = skinList.get(selectPos);
                        baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.PRODUCT_DETAIL, paymentInfo, false);
                    }

                }
            }
        });

        uiRefresh();
    }

    private void checkPaymentGo() {
        FragmentMainPet.llPayment.setVisibility(View.GONE);
        int selectPos = -1;
        for (int cnt = 0; cnt < skinList.size(); cnt++) {
            if (skinList.get(cnt).isSelect) {
                selectPos = cnt;
                break;
            }
        }
        if (selectPos >= 0) {
            if (skinList.get(selectPos).new_payment_able_yn.equals("y")) {
                if(skinList.get(selectPos).skin_user_get_yn.equals("y")){
                    FragmentMainPet.llPayment.setVisibility(View.VISIBLE);
                    FragmentMainPet.txtPayment.setEnabled(true);
                    FragmentMainPet.txtPayment.setText(skinList.get(selectPos).pet_image_name + " 구매하러 가기");
                }else{
                    FragmentMainPet.llPayment.setVisibility(View.VISIBLE);
                    FragmentMainPet.txtPayment.setEnabled(false);
                    FragmentMainPet.txtPayment.setText("크리스마스 벨 이벤트를 통해서만 얻을 수 있습니다");
                }

            } else if (skinList.get(selectPos).isCurrentSkin) {
                FragmentMainPet.llPayment.setVisibility(View.VISIBLE);
                FragmentMainPet.txtPayment.setEnabled(false);
                FragmentMainPet.txtPayment.setText("현재 장착하고 있는 스킨이에요");
            } else {
                FragmentMainPet.txtPayment.setEnabled(true);
                FragmentMainPet.llPayment.setVisibility(View.VISIBLE);
                FragmentMainPet.txtPayment.setText("장착하기");
            }
        }
    }


    @Override
    public void dataUpdate() {

    }


    @Override
    public void uiRefresh() {
        skinList = null;

        if (petInfo != null) {
            NetworkData myPetInfo = petInfo.my_pet_info;
            if (myPetInfo != null) {
                skinList = myPetInfo.pet_skin_list;
                for (NetworkData item : skinList) {
                    if (item.pet_image_id.equals(myPetInfo.pet_image_id)) {
                        item.isSelect = true;
                        item.isCurrentSkin = true;
                    } else {
                        item.isSelect = false;
                        item.isCurrentSkin = false;
                    }
                }
                petSkinProductAdapter.setArrayList(skinList);
                petSkinProductAdapter.notifyDataSetChanged();
                checkPaymentGo();
            }
        }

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
        if(networkCode == NetworkConstant.PET_SKIN_CHANGE){
            baseActivity.showAlert2(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            },"닫기",resultData.error_message,false);
            petInfo.upgrade_yn = "y";
            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PAYMENT_COMPLETE_GO_PET1,petInfo));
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



