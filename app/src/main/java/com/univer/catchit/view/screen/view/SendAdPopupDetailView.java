package com.univer.catchit.view.screen.view;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;

import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SnapHelper;

import com.skydoves.balloon.Balloon;
import com.skydoves.balloon.BalloonAnimation;
import com.squareup.picasso.Picasso;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.ViewSendAdPopupDetailBinding;
import com.univer.catchit.gps.GPSService;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;
import com.univer.catchit.utils.image.CircleTransform;
import com.univer.catchit.view.adapter.GalleryAdapter;
import com.univer.catchit.view.adapter.GalleryLargeAdapter;
import com.univer.catchit.view.adapter.MenuAdapter;
import com.univer.catchit.view.adapter.MenuLargeAdapter;
import com.univer.catchit.view.adapter.ShopSalesInfoAdapter;
import com.univer.catchit.view.adapter.decoration.ThreeGridSpacesItemDecoration;
import com.univer.catchit.view.custom.CustomSpeedLinearLayoutManager;
import com.univer.catchit.view.custom.WrapContentLinearLayoutManager;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.ArrayList;
import java.util.Calendar;


public class SendAdPopupDetailView extends HomeParentView {


    private ViewSendAdPopupDetailBinding binding;
    private BaseActivity baseActivity;
    private NetworkData markerInfo;
    private int pos = 0;
    private MenuAdapter menuAdapter;
    private MenuLargeAdapter menuLargeAdapter;
    private GalleryAdapter galleryAdapter;
    private GalleryLargeAdapter galleryLargeAdapter;
    private ShopSalesInfoAdapter shopSalesInfoAdapter;
    private ArrayList<NetworkData> menuList;
    private ArrayList<NetworkData> galleryList;
    private ArrayList<NetworkData> storeTimeInfoList;

    public void setBaseActivity(BaseActivity baseActivity){
        this.baseActivity = baseActivity;
    }



    public SendAdPopupDetailView(Context context) {
        super(context);
        init();
    }

    public SendAdPopupDetailView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SendAdPopupDetailView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }


    public void init() {

        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        LayoutInflater inflater = (LayoutInflater)
                getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        binding = ViewSendAdPopupDetailBinding.inflate(inflater);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        binding.getRoot().setLayoutParams(params);
        addView(binding.getRoot());


        binding.txtShopInfo.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.AD_COLLAPSED,markerInfo));
            }
        });

        binding.txtPetPoint.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                if(markerInfo.my_ad_pet_act_yn.equals("y")){
                    baseActivity.showAlert2(new DialogListener() {
                        @Override
                        public void onSendDlgData(DlgData dlgData) {

                        }
                    },"닫기","오늘 펫이 이미 다녀온 곳이에요! 다른 곳으로 보내볼까요?",false);
                }else{
                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PET_SEND_GO, markerInfo));
                }

            }
        });

        binding.txtShopVisitAuthGo.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.AD_VISIT_AUTH_START,markerInfo));
            }
        });

        binding.txtMenu.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                pos = 0;
                pageRefresh();
            }
        });
        binding.txtGallery.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                pos = 1;
                pageRefresh();
            }
        });
        binding.imgMenuClose.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.llMenuDetail.setVisibility(View.GONE);
            }
        });
        binding.imgGallerClose.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.llGalleryDetail.setVisibility(View.GONE);
            }
        });

        binding.llStoreTimeSummaryInfo.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                if(binding.llStoreTimeSummaryInfo.isSelected()){
                    binding.listShopSalesInfo.setVisibility(View.GONE);
                }else{
                    binding.listShopSalesInfo.setVisibility(View.VISIBLE);
                }
                view.setSelected(!view.isSelected());

            }
        });

        menuLargeAdapter = new MenuLargeAdapter(getContext());
        menuLargeAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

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
        binding.listMenuLarge.setNestedScrollingEnabled(true);
//        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
        CustomSpeedLinearLayoutManager layoutManager = new CustomSpeedLinearLayoutManager(baseActivity, LinearLayoutManager.HORIZONTAL, false);
//        WrapContentLinearLayoutManager layoutManager = new WrapContentLinearLayoutManager(getContext());
//        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);
        binding.listMenuLarge.setLayoutManager(layoutManager);
        binding.listMenuLarge.setAdapter(menuLargeAdapter);


        // SnapHelper 사용
        SnapHelper snapHelper = new LinearSnapHelper();
        snapHelper.attachToRecyclerView(binding.listMenuLarge);

        // RecyclerView의 스크롤 리스너 추가
        binding.listMenuLarge.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                // 스크롤이 멈췄을 때 (SCROLL_STATE_IDLE)
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    View snappedView = snapHelper.findSnapView(layoutManager);
                    if (snappedView != null) {
                        // 스냅된 뷰의 위치를 얻음
                        int position = layoutManager.getPosition(snappedView);
                        // 콜백 처리: 페이지가 멈췄을 때 호출
                        onMenuPageSnapped(position);
                    }
                }
            }
        });


        menuAdapter = new MenuAdapter(getContext());
        menuAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                binding.llMenuDetail.setVisibility(View.VISIBLE);
                onMenuPageSnapped(position);
                binding.listMenuLarge.scrollToPosition(position);
            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        binding.listShopMenu.setNestedScrollingEnabled(true);
        binding.listShopMenu.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.listShopMenu.setAdapter(menuAdapter);



        galleryAdapter = new GalleryAdapter(getContext());
        galleryAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                binding.llGalleryDetail.setVisibility(View.VISIBLE);
                onGalleryPageSnapped(position);
                binding.listGalleryLarge.scrollToPosition(position);

            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        int space = (int) (5 * DefineUtil.DESTINY);
        int bSpace = (int) (10 * DefineUtil.DESTINY);
        binding.listGallery.setNestedScrollingEnabled(false);
        binding.listGallery.setLayoutManager(new GridLayoutManager(getContext(), 3));
        binding.listGallery.addItemDecoration(new ThreeGridSpacesItemDecoration(space, bSpace, getContext()));
        binding.listGallery.setAdapter(galleryAdapter);


        galleryLargeAdapter = new GalleryLargeAdapter(getContext());
        galleryLargeAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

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
        binding.listGalleryLarge.setNestedScrollingEnabled(true);
//        LinearLayoutManager layoutManager2 = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
        CustomSpeedLinearLayoutManager layoutManager2 = new CustomSpeedLinearLayoutManager(baseActivity, LinearLayoutManager.HORIZONTAL, false);
        binding.listGalleryLarge.setLayoutManager(layoutManager2);
        binding.listGalleryLarge.setAdapter(galleryLargeAdapter);


        // SnapHelper 사용
        SnapHelper snapHelper2 = new LinearSnapHelper();
        snapHelper2.attachToRecyclerView(binding.listGalleryLarge);

        // RecyclerView의 스크롤 리스너 추가
        binding.listGalleryLarge.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                // 스크롤이 멈췄을 때 (SCROLL_STATE_IDLE)
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    View snappedView = snapHelper.findSnapView(layoutManager2);
                    if (snappedView != null) {
                        // 스냅된 뷰의 위치를 얻음
                        int position = layoutManager2.getPosition(snappedView);
                        // 콜백 처리: 페이지가 멈췄을 때 호출
                        onGalleryPageSnapped(position);
                    }
                }
            }
        });


        shopSalesInfoAdapter = new ShopSalesInfoAdapter(getContext());
        shopSalesInfoAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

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
        binding.listShopSalesInfo.setNestedScrollingEnabled(true);
        binding.listShopSalesInfo.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.listShopSalesInfo.setAdapter(shopSalesInfoAdapter);

    }



    private void pageRefresh(){
        binding.listShopMenu.setVisibility(View.GONE);
        binding.listGallery.setVisibility(View.GONE);
        binding.txtMenu.setSelected(false);
        binding.txtGallery.setSelected(false);
        if(pos ==0){
            binding.listShopMenu.setVisibility(View.VISIBLE);
            binding.txtMenu.setSelected(true);
        }else if(pos == 1){
            binding.listGallery.setVisibility(View.VISIBLE);
            binding.txtGallery.setSelected(true);
        }
    }


    @Subscribe
    public void onEvent(final EventData event) {

    }


    @Override
    public void open(NetworkData data) {
        super.open(data);
        markerInfo = data;
        uiRefresh();
        resetPosition();

        /*
        ㅁㅏ커 상세 정보 가져오기
         */
        NetworkData params = new NetworkData();
        params.func_type = "detail";
        params.marker_id = markerInfo.marker_id;
        if(GPSService.lastLoc!=null){
            params.latitude = ""+GPSService.lastLoc.getLatitude();
            params.longitude =""+GPSService.lastLoc.getLongitude();
        }
        callRetrofit.marker(NetworkConstant.MARKER_DETAIL,params);

    }

    @Override
    public void uiRefresh() {
        super.uiRefresh();

        /*초기화*/
        binding.txtShopName.setText(null);
        binding.txtShopBusiness.setText(null);
        binding.txtPetPoint.setText(null);
        binding.txtShopVisitAuthGo.setText(null);
        binding.imgLogoShop.setImageBitmap(null);
        if(markerInfo == null)return;

        binding.txtShopName.setText(markerInfo.name);
        binding.txtShopBusiness.setText(markerInfo.business);
        binding.txtPetPoint.setText("펫 보내고 "+TextUtil.makeStringWithComma(markerInfo.pet_point,false)+"P");
        binding.txtShopVisitAuthGo.setText("매장 방문하고 "+TextUtil.makeStringWithComma(markerInfo.person_point,false)+"P");

        if(!TextUtil.isNull(markerInfo.store_logo_file_url)){
            Picasso.get().load(markerInfo.store_logo_file_url).transform(new CircleTransform()).into(binding.imgLogoShop);
        }else if(markerInfo.store_logo_file_info!=null){
            Picasso.get().load(markerInfo.store_logo_file_info.file_url).transform(new CircleTransform()).into(binding.imgLogoShop);
        }

        menuList = markerInfo.menu_list;
        galleryList = markerInfo.gallery_list;
        storeTimeInfoList = markerInfo.store_time_info_obj;

        menuAdapter.setArrayList(menuList);
        menuAdapter.notifyDataSetChanged();

        menuLargeAdapter.setArrayList(menuList);
        menuLargeAdapter.notifyDataSetChanged();

        galleryAdapter.setArrayList(galleryList);
        galleryAdapter.notifyDataSetChanged();

        galleryLargeAdapter.setArrayList(galleryList);
        galleryLargeAdapter.notifyDataSetChanged();

        shopSalesInfoAdapter.setArrayList(storeTimeInfoList);
        shopSalesInfoAdapter.notifyDataSetChanged();

        /*오늘 날짜 영업정보 찾기*/
        Calendar calendar = Calendar.getInstance();
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        int currentHour = calendar.get(Calendar.HOUR_OF_DAY);
        int currentMin = calendar.get(Calendar.MINUTE);
        NetworkData todayTimeInfo = null;
        if(storeTimeInfoList!=null && storeTimeInfoList.size()>0){
            for (NetworkData info : storeTimeInfoList){
                String yoil = info.day_of_week.replace("요일","");
                if(yoil.equals(TimeUtil.getDayOfWeekString(dayOfWeek))){
                    todayTimeInfo = info;
                    break;
                }
            }
        }
        if(todayTimeInfo!=null){
            if(!TextUtil.isNull(todayTimeInfo.sales_yn) && todayTimeInfo.sales_yn.equals("n")){
                binding.txtTodayTimeInfo.setText("정기휴무");
            }else{
                binding.txtTodayTimeInfo.setText(todayTimeInfo.open_time+"~"+todayTimeInfo.close_time);

                String formattedHour = String.format("%02d", currentHour);
                String formattedMinute = String.format("%02d", currentMin);
                String currentTime = formattedHour+":"+formattedMinute;

                int currentTimeInt = Integer.parseInt(currentTime.replace(":",""));
                int openTimeInt = Integer.parseInt(todayTimeInfo.open_time.replace(":",""));
                int closeTimeInt = Integer.parseInt(todayTimeInfo.close_time.replace(":",""));

                if(currentTimeInt>= openTimeInt && currentTimeInt <=closeTimeInt){
                    binding.txtTodayTimeState.setText("영업 중");
                }else{
                    binding.txtTodayTimeState.setText("영업 종료");
                }

            }
        }

        binding.viewPetBubble1.getRoot().setVisibility(View.GONE);
        binding.viewPetBubble2.getRoot().setVisibility(View.GONE);
        binding.viewPetBubbleWarning1.getRoot().setVisibility(View.GONE);
        binding.viewPetBubbleWarning2.getRoot().setVisibility(View.GONE);
        NetworkData currentActInfo = markerInfo.current_act_info;
        if(currentActInfo!=null){
            int maxPerson = TextUtil.getStringToInt(markerInfo.max_person,0);
            int maxPet = TextUtil.getStringToInt(markerInfo.max_pet,0);
            int remainPetCount = TextUtil.getStringToInt(currentActInfo.remain_pet_count,0);
            int remainUserCount = TextUtil.getStringToInt(currentActInfo.remain_user_count,0);

            if(remainUserCount<=10){
                binding.viewPetBubbleWarning2.txtRemainCount.setText("잔여 "+TextUtil.makeStringWithComma(""+remainUserCount,false)+"명");
                binding.viewPetBubbleWarning2.getRoot().setVisibility(View.VISIBLE);
            }else{
                binding.viewPetBubble2.txtBubbleMessage.setText("선착순 "+TextUtil.makeStringWithComma(""+maxPerson,false)+"명");
                binding.viewPetBubble2.getRoot().setVisibility(View.VISIBLE);
            }

            if(remainPetCount<=10){
                binding.viewPetBubbleWarning1.txtRemainCount.setText("잔여 "+TextUtil.makeStringWithComma(""+remainPetCount,false)+"명");
                binding.viewPetBubbleWarning1.getRoot().setVisibility(View.VISIBLE);
            }else{
                /*펫 보내기 툴팁 처리 */
                binding.viewPetBubble1.txtBubbleMessage.setText("선착순 "+TextUtil.makeStringWithComma(""+maxPet,false)+"명");
                binding.viewPetBubble1.getRoot().setVisibility(View.VISIBLE);
            }
        }

        pageRefresh();
    }


    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultJson) {
        super.onNetworkEnd(networkCode, resultJson);
        if(networkCode == NetworkConstant.MARKER_DETAIL){
            markerInfo = resultJson.data;
            uiRefresh();
        }
    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultJson) {
        super.onNetworkFail(networkCode, resultJson);
    }

    @Override
    public void onNetworkStart(int networkCode) {
        super.onNetworkStart(networkCode);
    }


    private void onMenuPageSnapped(int pos){
        if(menuList ==null)return;
        if(pos>= menuList.size()) return;
        NetworkData menuInfo = menuList.get(pos);
        binding.txtMenuTitle.setText(menuInfo.name);
        binding.txtMenuContent.setText(menuInfo.comment);
        binding.txtMenuPrice.setText(TextUtil.makeStringWithComma(menuInfo.price,false)+"원");
        binding.txtMenuIndicator.setText((pos+1)+"/"+ menuList.size());

        NetworkData fileInfo =menuInfo.file_info;
        int originalWidth = Integer.parseInt(fileInfo.width);
        int originalHeight = Integer.parseInt(fileInfo.height);
        int newWidth = (int) (DefineUtil.PHONE_W - (DefineUtil.DESTINY * 24));
        int newHeight = (originalHeight * newWidth) / originalWidth;
        Debug.showDebug("--------------------newWidth >> "+newWidth);
        Debug.showDebug("--------------------newHeight >> "+newHeight);
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams)binding.listMenuLarge.getLayoutParams();
        layoutParams.width = LayoutParams.MATCH_PARENT;
        layoutParams.height = newHeight;
        binding.listMenuLarge.setLayoutParams(layoutParams);

    }
    private void onGalleryPageSnapped(int pos){
        if(galleryList ==null)return;
        if(pos>= galleryList.size()) return;
        NetworkData galleryInfo = galleryList.get(pos);
        binding.txtGalleryContent.setText(galleryInfo.comment);
        binding.txtGalleryIndicator.setText((pos+1)+"/"+ galleryList.size());

        NetworkData fileInfo =galleryInfo.file_info;
        int originalWidth = Integer.parseInt(fileInfo.width);
        int originalHeight = Integer.parseInt(fileInfo.height);
        int newWidth = (int) (DefineUtil.PHONE_W - (DefineUtil.DESTINY * 24));
        int newHeight = (originalHeight * newWidth) / originalWidth;
        Debug.showDebug("--------------------newWidth >> "+newWidth);
        Debug.showDebug("--------------------newHeight >> "+newHeight);
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams)binding.listGalleryLarge.getLayoutParams();
        layoutParams.width = LayoutParams.MATCH_PARENT;
        layoutParams.height = newHeight;
        binding.listGalleryLarge.setLayoutParams(layoutParams);
    }
}
