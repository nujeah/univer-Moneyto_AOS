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
import com.univer.catchit.databinding.FragmentGiftconListBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.GiftconProductAdapter;
import com.univer.catchit.view.adapter.decoration.TwoGridSpacesItemDecoration;
import com.univer.catchit.view.screen.view.GiftOrderbyView;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.ArrayList;


public class FragmentGiftconList extends BaseFragment {

    public Handler uiHandler;
    private FragmentGiftconListBinding binding;
    private BaseActivity baseActivity;
    private GiftconProductAdapter giftconProductAdapter;
    private ArrayList<NetworkData> giftconList;
    private ArrayList<NetworkData> chipList;
    private ArrayList<Chip> chips;

    private int position;
    private int orderBy = 1;
    private String catId;
    private String rcompanyId;
    private int page = 1;
    private int limit = 30;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    private static final int VISIBLE_THRESHOLD = 1000; // 바닥에서 200px 전부터 로드 시작

    private Balloon balloon;
    private NetworkData recentOrderInfo;

    public void setPosition(int position){
        this.position = position;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
        uiHandler = new Handler();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentGiftconListBinding.inflate(inflater, container, false);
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
        giftconProductAdapter = new GiftconProductAdapter(getActivity());
        giftconProductAdapter.setParentAct((BaseActivity) getActivity());
        giftconProductAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                NetworkData giftconInfo = giftconList.get(position);
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.PRODUCT_DETAIL,giftconInfo, false);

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
        binding.listGiftcon.setNestedScrollingEnabled(false);
        binding.listGiftcon.setLayoutManager(new GridLayoutManager(getActivity(), 2));
        binding.listGiftcon.addItemDecoration(new TwoGridSpacesItemDecoration(space,bSpace,getActivity()));
        binding.listGiftcon.setAdapter(giftconProductAdapter);

        /*
        클릭 설정
         */
        binding.llRecentOrderInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.PRODUCT_DETAIL, recentOrderInfo, false);
            }
        });
        binding.llOrderby.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                GiftOrderbyView popupView = new GiftOrderbyView(baseActivity);
                popupView.setBaseActivity(baseActivity);
                popupView.settting(orderBy, new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        balloon.dismiss();
                        if(dlgData.dlgBtnType ==DlgData.DLG_SELECT.CONFIRM){
                            orderBy = dlgData.dlgPos;
                            settingOrderby();
                            page = 1;
                            isLastPage = false;
                            binding.viewProgress.getRoot().setVisibility(View.VISIBLE);
                            dataUpdate();
                        }
                    }
                });

                balloon = null;
                balloon = new Balloon.Builder(baseActivity)
                        .setBackgroundColor(Color.parseColor("#00000000"))
                        .setLayout(popupView)
                        .setBalloonAnimation(BalloonAnimation.FADE)
                        .setIsVisibleArrow(false)
                        .setMarginLeft((int) (DefineUtil.DESTINY * 12))
                        .build();
                balloon.showAlignBottom(view);
            }
        });
        settingOrderby();

        NetworkData params = new NetworkData();
        params.func_type = (position ==0) ? "category_kt" :"brand";
        callRetrofit.gift((position ==0) ?NetworkConstant.GIFT_CATEGORY : NetworkConstant.GIFT_BRAND,params);
        dataUpdate();

        if(position ==0){
            NetworkData params1 = new NetworkData();
            params1.func_type = "recent_my_payment_info_kt";
            callRetrofit.gift(NetworkConstant.GIFT_RECENT_MY_PAYMENT_INFO,params1);
        }


        // NestedScrollView의 스크롤 리스너 추가
        binding.nestedScrollView.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                // NestedScrollView의 스크롤 위치 확인
                // 전체 스크롤 가능한 범위에서 얼마나 스크롤되었는지 확인
                if (!v.canScrollVertically(1)) { // 스크롤이 끝에 도달했을 때
                    checkLoadMore();
                } else {
                    // 스크롤이 끝이 아니더라도 VISIBLE_THRESHOLD 범위 내일 때 호출
//                    int nestedScrollHeight = v.getChildAt(0).getMeasuredHeight();
//                    if (scrollY + v.getHeight() >= nestedScrollHeight - VISIBLE_THRESHOLD) {
//                        checkLoadMore();
//                    }
                }
            }
        });

    }

    // 데이터를 더 불러오기 위한 체크 메서드
    private void checkLoadMore() {
        if (!isLoading && !isLastPage) {
            page++;
            dataUpdate();
        }
    }

    @Override
    public void onStart() {
        super.onStart();

    }


    private void settingOrderby(){
        switch (orderBy){
            case 1:
                binding.txtOrderby.setText("추천순");
                break;
            case 2:
                binding.txtOrderby.setText("최근등록순");
                break;
            case 3:
                binding.txtOrderby.setText("가격낮은순");
                break;
            case 4:
                binding.txtOrderby.setText("가격높은순");
                break;
        }
    }
    @Override
    public void dataUpdate() {
        isLoading = true;
        NetworkData params = new NetworkData();
        params.func_type = "list_kt";
        params.goods_type_dtl_nm = catId;
        params.brand_code = rcompanyId;
        params.order_by = ""+orderBy;
        params.page = ""+page;
        params.limit = ""+limit;
        callRetrofit.gift(NetworkConstant.GIFT_LIST, params);
    }



    @Override
    public void uiRefresh() {

        if(chips !=null) chips = null;
        binding.chipGroup.removeAllViews();
        chips = new ArrayList<>();

        for(NetworkData item: chipList){
            LinearLayoutCompat linearLayoutCompat = (LinearLayoutCompat) baseActivity.getLayoutInflater().inflate(R.layout.item_chip, null, false);
            Chip mChip = linearLayoutCompat.findViewById(R.id.chip);
            if(position == 0) mChip.setText(item.goods_type_dtl_nm);
            if(position == 1) mChip.setText(item.rcompany_name);

            binding.chipGroup.addView(linearLayoutCompat);
            mChip.setTag(item);
            mChip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    for (Chip chip: chips)chip.setSelected(false);
                    view.setSelected(true);
                    NetworkData tagInfo = (NetworkData) view.getTag();
                    catId= tagInfo.goods_type_dtl_nm;
                    if(catId.equals("전체")) catId = "";

                    binding.txtSelectCategory.setText(null);
                    if(!TextUtil.isNull(catId)){
                        binding.txtSelectCategory.setText(catId+" 상품");
                    }


                    rcompanyId = tagInfo.rcompany_id;
                    page = 1;
                    isLastPage = false;
                    binding.viewProgress.getRoot().setVisibility(View.VISIBLE);
                    dataUpdate();
                }
            });
            chips.add(mChip);
        }
        chips.get(0).setSelected(true);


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
        if(networkCode == NetworkConstant.GIFT_CATEGORY || networkCode == NetworkConstant.GIFT_BRAND){
            chipList = resultData.list;
            NetworkData allChip = new NetworkData();
            if(position ==0)allChip.goods_type_dtl_nm = "전체";
            if(position ==1)allChip.rcompany_name = "전체";
            chipList.add(0,allChip);
            uiRefresh();
        }else if(networkCode == NetworkConstant.GIFT_LIST){
            isLoading = false;
            Debug.showDebug("-------------------------------->>GIFT_LIST");
            if(resultData.list==null || resultData.list.size()==0 || resultData.list.size()<limit){
                isLastPage = true;
                binding.viewProgress.getRoot().setVisibility(View.GONE);
            }

            int startPos = 0;
            if(giftconList!=null && giftconList.size()>0 && page>1){
                startPos = giftconList.size();
                giftconList.addAll(resultData.list);
                giftconProductAdapter.setArrayList(giftconList);
                giftconProductAdapter.notifyItemRangeChanged(startPos,giftconList.size()-1);


            }else{
                giftconList = resultData.list;
                giftconProductAdapter.setArrayList(giftconList);
                giftconProductAdapter.notifyDataSetChanged();
            }

        }else if(networkCode == NetworkConstant.GIFT_RECENT_MY_PAYMENT_INFO){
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



