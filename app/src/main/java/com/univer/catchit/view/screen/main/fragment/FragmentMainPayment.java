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
import com.univer.catchit.databinding.FragmentMainPaymentBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.PaymentPetAdapter;
import com.univer.catchit.view.adapter.PetProductAdapter;
import com.univer.catchit.view.adapter.decoration.FiveGridSpacesItemDecoration;
import com.univer.catchit.view.adapter.decoration.TwoGridSpacesItemDecoration;
import com.univer.catchit.view.screen.main.activity.MainActivity;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.ArrayList;

import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroViewAd;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;


public class FragmentMainPayment extends BaseFragment {


    private FragmentMainPaymentBinding binding;
    private BaseActivity baseActivity;
    private ArrayList<NetworkData> petList;
    private ArrayList<NetworkData> basicList;
    private ArrayList<NetworkData> decorateList;
    private NetworkData userInfo;
    private PaymentPetAdapter paymentPetAdapter;
    private PetProductAdapter petProductAdapter1;
    private PetProductAdapter petProductAdapter2;
    private int selectIndex = 0;
    private MainActivity mainActivity;

    private NetworkData receiveData;
    public void setData(NetworkData receiveData){
        this.receiveData = receiveData;
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
        mainActivity = (MainActivity) baseActivity;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMainPaymentBinding.inflate(inflater, container, false);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);

        init();


        return binding.getRoot();
    }

    @Override
    public void onStart() {
        super.onStart();
        dataUpdate();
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

        if(daroBannerAdView!=null)daroBannerAdView.destroy();
    }


    private DaroBannerAdView daroBannerAdView;
    @Override
    public void init() {
        /*
        광고설정
         */
        if(ProjectManager.isDaro()){
            daroBannerAdView = ProjectManager.setDaroBanner(baseActivity, binding.llAdView,
                    "28cd133f-ea2c-4d81-bad3-2a3d6b7b5797",
                    "moneyto_aos_banner_page",
                    DaroBannerSize.Banner,
                    new DaroAdViewListener() {
                        @Override
                        public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {

                        }

                        @Override
                        public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                        }
                        @Override
                        public void onAdLoadSuccess(@NonNull DaroViewAd ad, @NonNull DaroAdInfo daroAdInfo) {
                            Debug.showDebug("onAdLoadSuccess");
                        }
                        @Override
                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                            Debug.showDebug("daroAdLoadError ------->>"+daroAdLoadError.getMessage());
                        }
                    }
            );
        }else{
            ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView,0);
        }

        /*
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.txtTitle.setText("구매");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });
        binding.txtPointPaymentGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.POINT_PRODUCT,null,false);
            }
        });
        binding.imgPointTipClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.llPointTip.setVisibility(View.GONE);
            }
        });
//        /*
//        백버튼 컨트롤
//         */
//        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
//            @Override
//            public void handleOnBackPressed() {
//                if(mainActivity.mainIdx !=0) EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.MAIN_HOME));
//                baseActivity.finish();
//
//            }
//        };
//        // getOnBackPressedDispatcher()를 통해 콜백 추가
//        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);


        /*
        클릭 설정
         */
        binding.llPointBreakdownGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_POINT_BREAKDOWN,null,false);
            }
        });
        binding.txtMyProductGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_PRODUCT, null,false);
            }
        });
        binding.llGiftconGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.GIFTCON, null,false);
            }
        });

        /*
        어답터 설정
         */
        paymentPetAdapter = new PaymentPetAdapter(baseActivity);
        paymentPetAdapter.setParentAct(baseActivity);
        paymentPetAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                selectIndex = position;
                for (int cnt=0; cnt< petList.size(); cnt++){
                    if(selectIndex == cnt)petList.get(cnt).isSelect = true;
                    else petList.get(cnt).isSelect = false;
                }
                paymentPetAdapter.notifyDataSetChanged();
                bottomRefresh();
            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });

        int bSpace = (int) (5 * DefineUtil.DESTINY);
        binding.listPet.setNestedScrollingEnabled(true);
//        LinearLayoutManager layoutManager = new LinearLayoutManager(baseActivity, LinearLayoutManager.HORIZONTAL, false);
//        binding.listPet.setLayoutManager(layoutManager);
        binding.listPet.setLayoutManager(new GridLayoutManager(getActivity(), 5));
        binding.listPet.addItemDecoration(new FiveGridSpacesItemDecoration(bSpace,getActivity()));
        binding.listPet.setAdapter(paymentPetAdapter);


        petProductAdapter1 = new PetProductAdapter(getActivity());
        petProductAdapter1.setParentAct((BaseActivity) getActivity());
        petProductAdapter1.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                NetworkData productInfo = decorateList.get(position);
                if(!TextUtil.isNull(productInfo.skin_user_get_yn) && productInfo.skin_user_get_yn.equals("n")){
                    baseActivity.showAlert2(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {
                        }
                    },"닫기","크리스마스 벨 이벤트로 한정판으로만 획득할 수 있어요.",true);
                }
                else if(!TextUtil.isNull(productInfo.have_yn)
                        && productInfo.have_yn.equals("n")){
                    baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.PRODUCT_DETAIL,productInfo,false);
                }else{
                    baseActivity.showAlert2(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {
                        }
                    },"닫기","이미 가지고 있는 스킨이에요!",true);
                }

            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        int space = (int) (16 * DefineUtil.DESTINY);
        bSpace = (int) (10 * DefineUtil.DESTINY);
        binding.listPetSkin.setNestedScrollingEnabled(false);
        binding.listPetSkin.setLayoutManager(new GridLayoutManager(getActivity(), 2));
        binding.listPetSkin.addItemDecoration(new TwoGridSpacesItemDecoration(space,bSpace,getActivity()));
        binding.listPetSkin.setAdapter(petProductAdapter1);


        petProductAdapter2 = new PetProductAdapter(getActivity());
        petProductAdapter2.setParentAct((BaseActivity) getActivity());
        petProductAdapter2.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                NetworkData productInfo = basicList.get(position);
                if(!TextUtil.isNull(productInfo.have_yn)
                        && productInfo.have_yn.equals("n")
                        && productInfo.sales_yn.equals("y")){
                    baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.PRODUCT_DETAIL,productInfo,false);
                }else if(!TextUtil.isNull(productInfo.have_yn)
                        && productInfo.have_yn.equals("y")){
                    baseActivity.showAlert2(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {
                        }
                    },"닫기","이미 가지고 있는 펫이에요!",true);
                }else if(!TextUtil.isNull(productInfo.invite_select_yn)
                        && productInfo.invite_select_yn.equals("y")){
                    baseActivity.showAlert2(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {
                        }
                    },"닫기",productInfo.name+"는 친구를 초대해서 획득할 수 있어요. 친구를 초대하려면 마이페이지에서 노란색 친구 초대 버튼을 눌러보세요!",true);
                }else if(!TextUtil.isNull(productInfo.invite_select_yn)
                        && productInfo.invite_select_yn.equals("n")){
                    baseActivity.showAlert2(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {
                        }
                    },"닫기",productInfo.name+"는 한정된 기간에만 획득할 수 있는 특별한 펫이에요. 현재는 획득할 수 없지만, 곧 "+productInfo.name+"가 찾아올지도 몰라요!",true);
                }
            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        binding.listPetBasic.setNestedScrollingEnabled(false);
        binding.listPetBasic.setLayoutManager(new GridLayoutManager(getActivity(), 2));
        binding.listPetBasic.addItemDecoration(new TwoGridSpacesItemDecoration(space,bSpace,getActivity()));
        binding.listPetBasic.setAdapter(petProductAdapter2);





    }





    @Override
    public void dataUpdate() {
        if(callRetrofit!=null){
            NetworkData params1 = new NetworkData();
            params1.func_type = "onboarding";
            callRetrofit.pet(NetworkConstant.PET_ONBOARDING,params1);

            NetworkData params2 = new NetworkData();
            params2.func_type = "select";
            callRetrofit.profile(NetworkConstant.PROFILE_SELECT, params2);
        }


    }

    private void bottomRefresh(){
        NetworkData selectPetInfo = petList.get(selectIndex);

        NetworkData params = new NetworkData();
        params.func_type = "list";
        params.pet_id = selectPetInfo.pet_id;
        callRetrofit.product(NetworkConstant.PRODUCT_LIST,params);
    }


    @Override
    public void uiRefresh() {


        /*
        상단 포인트 영역 설정
         */
        userInfo = ProjectManager.getUserInfo();
        if(userInfo!=null){
            binding.txtTotalPoint.setText(TextUtil.makeStringWithComma(userInfo.total_point,false)+"P");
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
        if(networkCode ==NetworkConstant.PET_ONBOARDING){
            petList = null;
            petList = new ArrayList<NetworkData>();
//            for (NetworkData item: resultData.list){
//                if(item.sales_yn.equals("y")) {
//                    petList.add(item);
//                }
//            }
            petList = resultData.list;
            if(receiveData!=null && !TextUtil.isNull(receiveData.pet_id)){
                for(int cnt=0; cnt< petList.size(); cnt++){
                    if(receiveData.pet_id.equals(petList.get(cnt).pet_id)){
                        selectIndex = cnt;
                        break;
                    }
                }
                receiveData = null;
            }

            for(int cnt=0; cnt< petList.size(); cnt++){
                petList.get(cnt).isSelect = false;
                if(cnt == selectIndex){
                    petList.get(cnt).isSelect = true;
                }
            }
            paymentPetAdapter.setArrayList(petList);
            paymentPetAdapter.notifyDataSetChanged();
            bottomRefresh();
        }
        else if(networkCode == NetworkConstant.PROFILE_SELECT){
            ProjectManager.saveNetworkUserInfo(resultData);
            uiRefresh();
        }
        else if(networkCode == NetworkConstant.PRODUCT_LIST){
            basicList = resultData.data.basic_list;
            decorateList = resultData.data.decorate_list;

            petProductAdapter1.setArrayList(decorateList);
            petProductAdapter1.notifyDataSetChanged();
            petProductAdapter2.setArrayList(basicList);
            petProductAdapter2.notifyDataSetChanged();

            binding.llPetSkin.setVisibility(View.VISIBLE);
            if(decorateList==null || decorateList.size()==0){
                binding.llPetSkin.setVisibility(View.GONE);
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



