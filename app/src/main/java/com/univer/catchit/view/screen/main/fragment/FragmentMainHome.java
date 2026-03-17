package com.univer.catchit.view.screen.main.fragment;


import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.TypeEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.IntentSender;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.PointF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.OvalShape;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.transition.TransitionManager;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewbinding.ViewBinding;

import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsStatusCodes;
import com.google.android.gms.location.SettingsClient;
import com.google.gson.Gson;
import com.naver.maps.geometry.LatLng;
import com.naver.maps.geometry.LatLngBounds;
import com.naver.maps.map.CameraAnimation;
import com.naver.maps.map.CameraPosition;
import com.naver.maps.map.CameraUpdate;
import com.naver.maps.map.LocationTrackingMode;
import com.naver.maps.map.MapFragment;
import com.naver.maps.map.NaverMap;
import com.naver.maps.map.OnMapReadyCallback;
import com.naver.maps.map.Projection;
import com.naver.maps.map.UiSettings;
import com.naver.maps.map.overlay.Marker;
import com.naver.maps.map.overlay.OverlayImage;
import com.naver.maps.map.overlay.PathOverlay;
import com.naver.maps.map.util.FusedLocationSource;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Target;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.database.AppDatabase;
import com.univer.catchit.database.MarkerEntity;
import com.univer.catchit.databinding.FragmentMainHomeBinding;
import com.univer.catchit.databinding.ViewIngPetMarkerBinding;
import com.univer.catchit.databinding.ViewPointMarkerAdBinding;
import com.univer.catchit.databinding.ViewPointMarkerAdSelectBinding;
import com.univer.catchit.databinding.ViewPointMarkerArriveAdBinding;
import com.univer.catchit.databinding.ViewPointMarkerArriveBinding;
import com.univer.catchit.databinding.ViewPointMarkerBasicBinding;
import com.univer.catchit.databinding.ViewPointMarkerFinishBinding;
import com.univer.catchit.databinding.ViewPointMarkerSelectBinding;
import com.univer.catchit.gps.GPSService;
import com.univer.catchit.listener.AdLoadListener;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.listener.SwipeDismissListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.network.RetrofitClient;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;
import com.univer.catchit.utils.image.CircleTransform;
import com.univer.catchit.view.adapter.IngExplorationPetAdapter;
import com.univer.catchit.view.adapter.IngPetAdapter;
import com.univer.catchit.view.adapter.MainPetAdapter;
import com.univer.catchit.view.custom.CustomSpeedLinearLayoutManager;
import com.univer.catchit.view.custom.SwipeDismissTouchListener;
import com.univer.catchit.view.dialog.DlgAdIng;
import com.univer.catchit.view.dialog.DlgAlertHomeFinishAd;
import com.univer.catchit.view.dialog.DlgAlertNoSendPet;
import com.univer.catchit.view.dialog.DlgChristmasResult;
import com.univer.catchit.view.dialog.DlgExplorationFinish;
import com.univer.catchit.view.dialog.DlgExplorationTimeReduce;
import com.univer.catchit.view.dialog.DlgInitSkinReword;
import com.univer.catchit.view.dialog.DlgInitSkinRewordComplete;
import com.univer.catchit.view.dialog.DlgPointObtain;
import com.univer.catchit.view.dialog.DlgPointObtainAd;
import com.univer.catchit.view.dialog.DlgPointObtainIng;
import com.univer.catchit.view.dialog.DlgPointObtainNew;
import com.univer.catchit.view.dialog.DlgTodayNoSend;
import com.univer.catchit.view.dialog.DlgTodayRewordPointObtain;
import com.univer.catchit.view.dialog.DlgTodayRewordPointObtainIng;
import com.univer.catchit.view.screen.main.activity.MainActivity;

import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import droom.daro.Daro;
import droom.daro.core.listener.DaroInterstitialAdListener;
import droom.daro.core.listener.DaroInterstitialAdLoaderListener;
import droom.daro.core.listener.DaroRewardedAdListener;
import droom.daro.core.listener.DaroRewardedAdLoaderListener;
import droom.daro.core.model.DaroAdDisplayFailError;
import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroInterstitialAd;
import droom.daro.core.model.DaroRewardedAd;


public class FragmentMainHome extends BaseFragment {


    private FragmentMainHomeBinding binding;
    private BaseActivity baseActivity;
    private MainActivity mainActivity;
    private NetworkData userInfo;
    private ArrayList<NetworkData> markerList;
    private HashMap<String, String> markerMap;
    private MqttClient mqttClient = null;
    private IngPetAdapter ingPetAdapter;
    private IngExplorationPetAdapter ingExplorationPetAdapter;
    private ArrayList<NetworkData> ingActionList;
    private ArrayList<NetworkData> ingExplorationActionList;
    private boolean isMapInit = false;
    private NetworkData pushInfo;
    public boolean isSendPetNetworkIng = false;
    private AppDatabase db;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
        mainActivity = (MainActivity) baseActivity;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMainHomeBinding.inflate(inflater, container, false);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);

        init();

//        todayCheck();


//        NetworkData params = new NetworkData();
//        params.func_type = "today_check";
//        callRetrofit.main(NetworkConstant.MAIN_TODAY_CHECK2,params);




        return binding.getRoot();
    }

    public void setData(NetworkData pushInfo) {
        this.pushInfo = pushInfo;
    }

    @Override
    public void onStart() {
        super.onStart();
        //subscribe();

        resume();

    }

    public void resume(){
        /*상단 리워드*/
        NetworkData params = new NetworkData();
        params.func_type = "today_check";
        callRetrofit.main(NetworkConstant.MAIN_TODAY_CHECK2,params);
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
        PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.ARRIVE_ID_SET, arriveShowgActIds);
    }

    @Override
    public void init() {

        arriveShowgActIds = PrefUtil.getInstance().getStringSetPreference(DefineUtil.PREFKEY.ARRIVE_ID_SET);

        // BaseActivity를 상속받았다면 바로 가져올 수 있습니다.
        if (getActivity() instanceof BaseActivity) {
            db = ((BaseActivity) getActivity()).db;
        }


        /*

         */
        bottomPopupInit();
        /*
        맵 초기 설정
         */
        mapInit();

        /*
        상단 걸음 수정보 측정
         */
        topRefresh();

        /*
        상단 리워드 정보
         */
        topRewordRefresh();

        /*
        탐험 정보
         */
        getExplorationIngList();



        /*
        어답터 설정
         */
        ingPetAdapter = new IngPetAdapter(baseActivity);
        ingPetAdapter.setParentAct(baseActivity);
        ingPetAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                if(ingActionList==null || ingActionList.size() ==0)return;
                if(position >= ingActionList.size())return;
                NetworkData actInfo = ingActionList.get(position);
                if (actInfo.state.equals("ing")) {
                    bottomPopupInit();
                    petSendingPopupShow(actInfo,true);
                } else if (actInfo.state.equals("arrive")) {
                    bottomPopupInit();
                    Marker marker = findMarker(actInfo);
                    if(marker!=null){
                        NetworkData markerInfo = (NetworkData) marker.getTag();
                        actInfo.marker_type = markerInfo.marker_type;
                        actInfo.name = markerInfo.name;
                    }
                    binding.viewPetPointPopup.open(actInfo);

                    if (marker != null) {
                        double lat1 = marker.getPosition().latitude;
                        double lon1 = marker.getPosition().longitude;
                        if (lat1 > 0 && lon1 > 0) {
                            moveCamera(lat1, lon1);
                        }
                    }


                }
            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        binding.listIngPet.setNestedScrollingEnabled(true);
        LinearLayoutManager layoutManager = new LinearLayoutManager(baseActivity, LinearLayoutManager.HORIZONTAL, false);
        binding.listIngPet.setLayoutManager(layoutManager);
        binding.listIngPet.setAdapter(ingPetAdapter);


          /*
        어답터 설정
         */
        ingExplorationPetAdapter = new IngExplorationPetAdapter(baseActivity);
        ingExplorationPetAdapter.setParentAct(baseActivity);
        ingExplorationPetAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                if(ingExplorationActionList==null || ingExplorationActionList.isEmpty())return;
                if(position >= ingExplorationActionList.size())return;
                NetworkData explorationInfo = ingExplorationActionList.get(position);
                binding.viewSendExplorationDetailPopup.open(explorationInfo);

            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        binding.listExplorationIngPet.setNestedScrollingEnabled(true);
        LinearLayoutManager layoutManager2 = new LinearLayoutManager(baseActivity, LinearLayoutManager.HORIZONTAL, false);
        binding.listExplorationIngPet.setLayoutManager(layoutManager2);
        binding.listExplorationIngPet.setAdapter(ingExplorationPetAdapter);

        /*
        하단 팝업 생성
         */
        binding.viewSendPetPopup.setBaseActivity(baseActivity);
        binding.viewSendPetPopup.setOnTouchListener(new SwipeDismissTouchListener(binding.viewSendPetPopup, new SwipeDismissListener() {
            @Override
            public void onSwipeDissmiss() {
                markerInit();
            }
        }));

        binding.viewSendExplorationPetPopup.setBaseActivity(baseActivity);
        binding.viewSendExplorationPetPopup.setOnTouchListener(new SwipeDismissTouchListener(binding.viewSendExplorationPetPopup, new SwipeDismissListener() {
            @Override
            public void onSwipeDissmiss() {

            }
        }));

        binding.viewSendExplorationDetailPopup.setBaseActivity(baseActivity);
        binding.viewSendExplorationDetailPopup.setOnTouchListener(new SwipeDismissTouchListener(binding.viewSendExplorationDetailPopup, new SwipeDismissListener() {
            @Override
            public void onSwipeDissmiss() {

            }
        }));


        binding.viewUserFootPointPopup.setBaseActivity(baseActivity);
        binding.viewUserFootPointPopup.setOnTouchListener(new SwipeDismissTouchListener(binding.viewUserFootPointPopup, new SwipeDismissListener() {
            @Override
            public void onSwipeDissmiss() {

            }
        }));

        binding.viewSendingPetPopup.setBaseActivity(baseActivity);
        binding.viewSendingPetPopup.setOnTouchListener(new SwipeDismissTouchListener(binding.viewSendingPetPopup, new SwipeDismissListener() {
            @Override
            public void onSwipeDissmiss() {
                markerInit();
            }
        }));
        binding.viewPetPointPopup.setOnTouchListener(new SwipeDismissTouchListener(binding.viewPetPointPopup, new SwipeDismissListener() {
            @Override
            public void onSwipeDissmiss() {

            }
        }));
        binding.viewSendPetSelectPopup.setBaseActivity(baseActivity);
        binding.viewSendPetSelectPopup.setOnTouchListener(new SwipeDismissTouchListener(binding.viewSendPetSelectPopup, new SwipeDismissListener() {
            @Override
            public void onSwipeDissmiss() {

            }
        }));

        binding.viewNoWithwalWelcome.setOnTouchListener(new SwipeDismissTouchListener(binding.viewNoWithwalWelcome, new SwipeDismissListener() {
            @Override
            public void onSwipeDissmiss() {

            }
        }));

        binding.viewSendAdPopup.setOnTouchListener(new SwipeDismissTouchListener(binding.viewSendAdPopup, new SwipeDismissListener() {
            @Override
            public void onSwipeDissmiss() {
                markerInit();
            }
        }));
        binding.viewSendAdPopupDetail.setOnTouchListener(new SwipeDismissTouchListener(binding.viewSendAdPopupDetail, new SwipeDismissListener() {
            @Override
            public void onSwipeDissmiss() {
                markerInit();
            }
        }));

        binding.viewRewordObtainMissionPopup.setOnTouchListener(new SwipeDismissTouchListener(binding.viewRewordObtainMissionPopup, new SwipeDismissListener() {
            @Override
            public void onSwipeDissmiss() {
                topRewordRefresh();
            }
        }));
        binding.viewFootStatePopup.setOnTouchListener(new SwipeDismissTouchListener(binding.viewFootStatePopup, new SwipeDismissListener() {
            @Override
            public void onSwipeDissmiss() {

            }
        }));


        /*
        클릭 설정
         */
        binding.txtRemainPoint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.TODAY_REWORD_STATE, null,false);
            }
        });

        binding.llPedometerGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PEDOMETER_GO));
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.PEDOMETER,null,false);
            }
        });
        binding.imgMainFoot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bottomPopupInit();
                NetworkData item = new NetworkData();
                binding.viewFootStatePopup.open(item);
            }
        });
        binding.imgMainChristmasBell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.CHRISTMASBELL_DASHBOARD,null,false);
            }
        });

        binding.imgExploration.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NetworkData params = new NetworkData();
                params.func_type = "pet_exploration";
                callRetrofit.pet(NetworkConstant.PET_EXPLORATION, params);


            }
        });

        binding.llMyLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (GPSService.lastLoc != null)
                    moveCamera(GPSService.lastLoc.getLatitude(), GPSService.lastLoc.getLongitude());

            }
        });

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {

            }
        },300);


//          /*
//        백버튼 컨트롤
//         */
//        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
//            @Override
//            public void handleOnBackPressed() {
//                // 뒤로가기 버튼이 눌렸을 때 수행할 작업
//                if(isOpenBottomPopup())bottomPopupInit();
//                else baseActivity.finish();
//            }
//        };
//        // getOnBackPressedDispatcher()를 통해 콜백 추가
//        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);
    }


    @Override
    public void dataUpdate() {

        /*


        NetworkData params = new NetworkData();
//        params.func_type = "home_new";
//        params.func_type = "home2";
        params.func_type = "home";
        params.latitude = "" + lat;
        params.longitude = "" + lng;
//        params.distance = ""+getRadius();
        if (GPSService.lastLoc != null) {
            params.my_latitude = "" + GPSService.lastLoc.getLatitude();
            params.my_longitude = "" + GPSService.lastLoc.getLongitude();
        }
        callRetrofit.marker(NetworkConstant.MARKER_HOME, params);
 */

        if (nvMap == null) return;

        // 1. 현재 지도의 가시 영역(Bounds) 가져오기
        LatLngBounds bounds = nvMap.getContentBounds();
        LatLng center = nvMap.getCameraPosition().target; // 중심 좌표 가져오기
        double minLat = bounds.getSouthWest().latitude;
        double maxLat = bounds.getNorthEast().latitude;
        double minLon = bounds.getSouthWest().longitude;
        double maxLon = bounds.getNorthEast().longitude;
        // 현재 중심 좌표
        double centerLat = center.latitude;
        double centerLon = center.longitude;
        String today = TimeUtil.calToDateString(Calendar.getInstance(), "yyyy-MM-dd");

        // 2. 비동기로 로컬 DB 조회
        Executors.newSingleThreadExecutor().execute(() -> {
            List<MarkerEntity> localMarkers = db.markerDao().getMarkersInBoundary(
                    minLat, maxLat, minLon, maxLon, centerLat, centerLon, today);

            if (localMarkers != null && !localMarkers.isEmpty()) {
                // 로컬에 데이터가 있으면 바로 UI 반영
                Debug.showDebug("로컬 DB에서 마커 로드: " + localMarkers.size() + "건");

                // MarkerEntity를 기존에 사용하던 NetworkData 형태로 변환
                ArrayList<NetworkData> convertedList = convertToNetworkData(localMarkers);

                baseActivity.runOnUiThread(() -> {
                    updateMapWithData(convertedList);
                });
            } else {
                // 로컬에 데이터가 없으면 서버 호출 (기존 로직 유지)
                Debug.showDebug("로컬에 데이터 없음 -> 서버 요청");
                requestMarkersFromServer();
            }
        });

    }
    // MarkerEntity 리스트를 기존 NetworkData 리스트로 변환하는 헬퍼 메서드
    private ArrayList<NetworkData> convertToNetworkData(List<MarkerEntity> entities) {
        ArrayList<NetworkData> list = new ArrayList<>();
        for (MarkerEntity entity : entities) {
            NetworkData data = new NetworkData();
            // 기본 정보
            data.marker_id = entity.markerId;
            data.name = entity.name;
            data.latitude = entity.latitude;
            data.longitude = entity.longitude;
            data.address = entity.address;
            data.address_detail = entity.addressDetail;
            data.post_code = entity.postCode;
            data.marker_type = entity.markerType;
            data.christmasbell_yn ="n";
            data.state = entity.state;
            data.register_type = entity.registerType;

            // 포인트 및 수량 (NetworkData가 int일 경우를 대비해 TextUtil 사용)
            data.point =entity.point;
            data.max_person =entity.maxPerson;
            data.max_pet = entity.maxPet;
            data.person_point =entity.personPoint;
            data.pet_point = entity.petPoint;

            // 날짜 및 상세 정보
            data.start_date = entity.startDate;
            data.end_date = entity.endDate;
            data.reg_date = entity.regDate;
            data.upt_date = entity.uptDate;
            data.business = entity.business;
            data.store_url = entity.storeUrl;
            data.offerwall_url = entity.offerwallUrl;

            // 이미지 ID 및 경로
            data.store_logo_image_id =entity.storeLogoImageId;
            data.store_main_image_ids = entity.storeMainImageIds;
            data.store_information_image_id = entity.storeInformationImageId;
            data.store_information = entity.storeInformation;
            data.store_time_info = entity.storeTimeInfo;
            data.store_holiday_info = entity.storeHolidayInfo;
            data.firstimage = entity.firstimage;
            data.firstimage2 = entity.firstimage2;

            // 기타 상태값
            data.memo = entity.memo;
            data.use_yn = entity.useYn;
            data.contentid = entity.contentid;
            data.migration_yn = entity.migrationYn;

            // 지도 표시를 위한 초기값 세팅 (DB 저장값이 아님)
            data.near_yn = "n";
            data.my_today_act_yn = "n";
            list.add(data);
        }
        return list;
    }

    // 서버 요청 로직 분리
    private void requestMarkersFromServer() {
        NetworkData params = new NetworkData();
        params.func_type = "home";
        params.latitude = "" + lat;
        params.longitude = "" + lng;
        if (GPSService.lastLoc != null) {
            params.my_latitude = "" + GPSService.lastLoc.getLatitude();
            params.my_longitude = "" + GPSService.lastLoc.getLongitude();
        }
        callRetrofit.marker(NetworkConstant.MARKER_HOME, params);
    }

    // 마커 리스트를 지도에 뿌리는 공통 로직 (기존 onNetworkEnd 코드를 재활용하기 쉽게 분리)
//    private void updateMapWithData(ArrayList<NetworkData> newList) {
//        if (markerList == null) markerList = new ArrayList<>();
//        if (markerMap == null) markerMap = new HashMap<>();
//
//        for (NetworkData item : newList) {
//            if (!markerMap.containsKey(item.marker_id)) {
//                // 1. 신규 마커인 경우
//                markerMap.put(item.marker_id, item.marker_id);
//                markerList.add(item);
//            } else {
//                // 2. 기존 마커가 이미 리스트에 있는 경우 (사용자 요청하신 갱신 로직)
//                for (int cnt = 0; cnt < markerList.size(); cnt++) {
//                    if (markerList.get(cnt).marker_id.equals(item.marker_id)) {
//                        markerList.set(cnt, item); // 새로운 데이터로 갱신 (서버/DB 최신 데이터 반영)
//                        break;
//                    }
//                }
//            }
//        }
//
//        // UI 반영 (마커 그리기)
//        baseActivity.runOnUiThread(() -> {
//            mapAddMarkerAsync();
//            mainIngUpdate();
//        });
//    }
//    private void updateMapWithData(ArrayList<NetworkData> newList) {
//        if (newList == null || newList.isEmpty()) return;
//        if (markerList == null) markerList = new ArrayList<>();
//        if (markerMap == null) markerMap = new HashMap<>();
//
//        // 1. 현재 지도의 가시 영역 확보
//        LatLngBounds currentBounds = nvMap.getContentBounds();
//
//        // 2. [최적화] 화면 밖의 마커 제거 (메모리 및 렌더링 부하 감소)
//        if (markers != null && !markers.isEmpty()) {
//            List<Marker> toRemove = new ArrayList<>();
//            for (Marker m : markers) {
//                // 현재 화면 영역에 포함되지 않는 마커는 제거
//                if (!currentBounds.contains(m.getPosition())) {
//                    m.setMap(null); // 지도에서 연결 해제
//                    toRemove.add(m);
//
//                    // 관리용 맵과 세트에서도 제거하여 다시 진입 시 새로 그릴 수 있게 함
//                    NetworkData d = (NetworkData) m.getTag();
//                    if (d != null) {
//                        markerMap.remove(d.marker_id);
//                        existingMarkerIds.remove(d.marker_id);
//                        // markerList에서도 제거 (루프 효율을 위해)
//                        for (int i = 0; i < markerList.size(); i++) {
//                            if (markerList.get(i).marker_id.equals(d.marker_id)) {
//                                markerList.remove(i);
//                                break;
//                            }
//                        }
//                    }
//                }
//            }
//            markers.removeAll(toRemove);
//        }
//
//        // 3. 신규 데이터 추가 및 기존 데이터 갱신
//        for (NetworkData item : newList) {
//            if (!markerMap.containsKey(item.marker_id)) {
//                // 신규 마커 추가
//                markerMap.put(item.marker_id, item.marker_id);
//                markerList.add(item);
//            } else {
//                // 기존 마커 데이터 최신화 (포인트 등 정보 갱신 대비)
//                for (int cnt = 0; cnt < markerList.size(); cnt++) {
//                    if (markerList.get(cnt).marker_id.equals(item.marker_id)) {
//                        markerList.set(cnt, item);
//                        break;
//                    }
//                }
//            }
//        }
//
//        // 4. UI 반영
//        baseActivity.runOnUiThread(() -> {
//            mapAddMarkerAsync();
//            mainIngUpdate();
//        });
//    }

    private void updateMapWithData(ArrayList<NetworkData> newList) {
        if (newList == null || newList.isEmpty()) return;
        if (markerList == null) markerList = new ArrayList<>();
        if (markerMap == null) markerMap = new HashMap<>();

        LatLngBounds currentBounds = nvMap.getContentBounds();

        // 1. 화면 밖 마커 정리 (단, 진행 중인 마커는 제외)
        if (markers != null && !markers.isEmpty()) {
            List<Marker> toRemove = new ArrayList<>();
            for (Marker m : markers) {
                NetworkData d = (NetworkData) m.getTag();

                // 영역 밖에 있는가?
                if (!currentBounds.contains(m.getPosition())) {

                    // [핵심] 예외 조건 체크: 진행 중이거나 도착한 펫 정보가 있다면 지우지 않음
                    boolean isPlaying = false;
                    if (d != null && d.my_ing_act_info != null) {
                        String state = d.my_ing_act_info.state;
                        if ("ing".equals(state) || "arrive".equals(state) || "finish".equals(state)) {
                            isPlaying = true;
                        }
                    }

                    // 진행 중이 아닐 때만 삭제 리스트에 추가
                    if (!isPlaying) {
                        m.setMap(null);
                        toRemove.add(m);
                        if (d != null) {
                            markerMap.remove(d.marker_id);
                            existingMarkerIds.remove(d.marker_id);
                            // 리스트에서 제거
                            for (int i = 0; i < markerList.size(); i++) {
                                if (markerList.get(i).marker_id.equals(d.marker_id)) {
                                    markerList.remove(i);
                                    break;
                                }
                            }
                        }
                    }
                }
            }
            markers.removeAll(toRemove);
        }

        // 2. 신규 데이터 추가 및 기존 데이터 갱신
        for (NetworkData item : newList) {
            if (!markerMap.containsKey(item.marker_id)) {
                markerMap.put(item.marker_id, item.marker_id);
                markerList.add(item);
            } else {
                for (int cnt = 0; cnt < markerList.size(); cnt++) {
                    if (markerList.get(cnt).marker_id.equals(item.marker_id)) {
                        markerList.set(cnt, item);
                        break;
                    }
                }
            }
        }

        baseActivity.runOnUiThread(() -> {
            mapAddMarkerAsync();
            mainIngUpdate();
        });
    }

    private void mainIngUpdate() {
        NetworkData params = new NetworkData();
        params.func_type = "pet_current_ing_act";
        params.finish_yn = "y";
        callRetrofit.main(NetworkConstant.MAIN_PET_CURRENT_ING_ACT, params);
    }


    @Override
    public void uiRefresh() {


    }


    @Override
    public void onBack() {
        if (isOpenBottomPopup()) bottomPopupInit();
        else{
            DlgAlertHomeFinishAd dlgAlertHomeFinishAd = new DlgAlertHomeFinishAd();
            dlgAlertHomeFinishAd.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                        baseActivity.finish();
                    }
                }
            });
            baseActivity.dialogShow(dlgAlertHomeFinishAd, "DLG_ALERT_HOME_FINISH_AD");

        }
    }

    @Override
    public void onNetworkStart(int networkCode) {
        if (networkCode == NetworkConstant.PET_MAIN
                || networkCode == NetworkConstant.PET_EXPLORATION
            || networkCode == NetworkConstant.PET_EXPLORATION_GO) {
            super.onNetworkStart(networkCode);
        }

    }

    private void startChristmasBellStep3(){
        hideLoading();
        selectPointInfo.bellStep = 3;
        NetworkData christmasBellParams = new NetworkData();
        christmasBellParams.func_type = "add";
        christmasBellParams.bell_count = ""+selectPointInfo.bellStep;
        christmasBellParams.marker_id = selectPointInfo.marker_id;
        callRetrofit.christmasbell(NetworkConstant.CHRISTMASSBELL_ADD, christmasBellParams);
    }


    private void getExplorationIngList(){
        NetworkData params = new NetworkData();
        params.func_type = "pet_exploration_ing_list";
        callRetrofit.pet(NetworkConstant.PET_EXPLORATION_ING_LIST, params);
    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);
        if (networkCode == NetworkConstant.PROFILE_TODAY_FOOT) {
            todayFootInfo = resultData.data;
            missionList = resultData.list;
            topRefresh();
            ProjectManager.saveTodayFootInfo(todayFootInfo);
        }
        else if(networkCode == NetworkConstant.PET_EXPLORATION_TIME_REDUCE){
            getExplorationIngList();
            DlgExplorationTimeReduce dlgExplorationTimeReduce = new DlgExplorationTimeReduce();
            dlgExplorationTimeReduce.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            },selectExplorationInfo);
            baseActivity.dialogShow(dlgExplorationTimeReduce,"DLG_EXPLORATION_TIME_REDUCE");
        }
        else if(networkCode == NetworkConstant.PET_EXPLORATION_FINISH){
            getExplorationIngList();
            DlgExplorationFinish dlgExplorationFinish = new DlgExplorationFinish();
            dlgExplorationFinish.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    if(dlgData == null) return;
                    if(dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                        todayCheck();
                    }
                }
            },resultData.data);
            baseActivity.dialogShow(dlgExplorationFinish,"DLG_EXPLORATION_FINISH");
        }
        else if(networkCode == NetworkConstant.PET_EXPLORATION_GO){
            resume();
            getExplorationIngList();
        }
        else if(networkCode == NetworkConstant.PET_EXPLORATION_ING_LIST){
            ingExplorationActionList = resultData.list;
            ingExplorationPetAdapter.setArrayList(ingExplorationActionList);
            ingExplorationPetAdapter.notifyDataSetChanged();
        }
        else if(networkCode == NetworkConstant.CHRISTMASSBELL_ADD){

            DlgChristmasResult dlgChristmasResult = new DlgChristmasResult();
            dlgChristmasResult.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                        todayCheck();
                    }else{
                        showLoading();
                        ProjectManager.setDaroRewordAd(
                                baseActivity,
                                "8ce74931-f024-489f-843b-125e1baa9aff",
                                "moneyto_aos_rv",
                                new DaroRewardedAdLoaderListener() {
                                    @Override
                                    public void onAdLoadSuccess(@NonNull DaroRewardedAd ad, @NonNull DaroAdInfo daroAdInfo) {
                                        Debug.showDebug("rewarded - success");
                                        ad.setListener(new DaroRewardedAdListener() {
                                            @Override
                                            public void onShown(@NonNull DaroAdInfo daroAdInfo) {
                                                Debug.showDebug("rewarded - onShown");
                                            }

                                            @Override
                                            public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
                                                Debug.showDebug("rewarded - onFailedToShow");
                                                startChristmasBellStep3();
                                            }

                                            @Override
                                            public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
                                                Debug.showDebug("rewarded - onDismiss");
                                                ad.destroy();
                                                startChristmasBellStep3();
                                            }

                                            @Override
                                            public void onEarnedReward(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroRewardedAd.DaroRewardedItem daroRewardedItem) {
                                                Debug.showDebug("rewarded - onEarnedReward");
                                                // TODO: 여기에서 실제 리워드 지급 처리
                                            }

                                            @Override
                                            public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {

                                            }

                                            @Override
                                            public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                                            }
                                        });

                                        // user_id, custom_data 는 미리 선언된 String 이라고 가정했습니다.
                                        Daro.INSTANCE.setUserId(
                                                /* context = */ baseActivity,
                                                /* userId  = */ ProjectManager.getUserInfo().user_id
                                        );

                                        ad.setCustomData(ProjectManager.getUserInfo().user_id);
                                        ad.show(baseActivity);
                                    }

                                    @Override
                                    public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                                        Debug.showDebug("rewarded - fail : " + daroAdLoadError.getMessage());
                                        startChristmasBellStep3();
                                    }
                                });
                    }
                }
            },selectPointInfo);
            baseActivity.dialogShow(dlgChristmasResult,"DLG_CHRISTMAS_RESULT");

        }
        else if(networkCode == NetworkConstant.MARKER_GET_TODAY_MISSION_BONUS_POINT){
            isRewordBonusPointNetwork = false;
            showTodayRewordFinal(resultData.data);
            /*
            오늘의 리워드 정보 가져오기
            */
            NetworkData params1 = new NetworkData();
            params1.func_type = "today_reword_info";
            callRetrofit.profile(NetworkConstant.PROFILE_TODAY_REWORD_INFO, params1);
        }
        else  if (networkCode == NetworkConstant.PROFILE_TODAY_REWORD_INFO) {
            todayRewordInfo = resultData.data;
            todayRewordList = resultData.list;
            topRewordRefresh();
        }
        else if (networkCode == NetworkConstant.MARKER_HOME) {
//            if (markerList == null || markerList.size() == 0) {
//                markerList = resultData.list;
//                if (markerMap == null) markerMap = new HashMap<>();
//                for (NetworkData item : markerList) {
//                    markerMap.put(item.marker_id, item.marker_id);
//                }
//
//            } else {
//                for (NetworkData item : resultData.list) {
//                    if (!markerMap.containsKey(item.marker_id)) {
//                        markerMap.put(item.marker_id, item.marker_id);
//                        markerList.add(item);
//                    } else {
//                        for (int cnt = 0; cnt < markerList.size(); cnt++) {
//                            if (markerList.get(cnt).marker_id.equals(item.marker_id)) {
//                                markerList.set(cnt, item);  // 새로운 데이터로 갱신
//                                break;
//                            }
//                        }
//                    }
//                }
//            }
            // 지도 UI 갱신
            updateMapWithData(resultData.list);
        }
        else if(networkCode == NetworkConstant.MARKER_GET_BONUS_POINT){
            resultData.data.is_google_ad = false;
            resultData.data.is_bonus_point = true;
            showFinalPointObtainPopup(resultData.data);
        }
        else if (networkCode == NetworkConstant.PET_MAIN) {
            NetworkData data = resultData.data;
            if(data!=null && !TextUtil.isNull(data.today_able_point_yn) && data.today_able_point_yn.equals("n")){
                showNoSendPetPopup(data);
            }else{
                binding.viewSendPetSelectPopup.open(resultData.list);
            }
            isSendPetNetworkIng = false;
        }
        else if (networkCode == NetworkConstant.MARKER_SEND_PET) {
            resume();
            Debug.showDebug("---------------->> SEND_PET(1)-------->"+resultData.data.end_expect_time);
            Debug.showDebug("---------------->> SEND_PET(2)-------->"+resultData.data.basic_image_path_no_bg);
            String message = resultData.data.pet_name+"가 리워드 위치로 출발했어요";
            message += "\n"+TimeUtil.timeConvert(resultData.data.end_expect_time,"yyyy-MM-dd HH:mm:ss", "a hh시 mm분")+"에 도착해요";


            ProjectManager.setOvalBg(resultData.data.main_color, binding.llSendPetPush);
            binding.llCardSendPetPush.setVisibility(View.VISIBLE);
            binding.txtSendPetPush.setText(message);
            binding.txtSendPetPush.post(() -> {
                Shader shader = new LinearGradient(
                        0, 0, binding.txtSendPetPush.getWidth(), 0,
                        new int[]{Color.parseColor("#0C7C7A"), Color.parseColor("#1C9593"),Color.parseColor("#2CAFAC")},
                        null,
                        Shader.TileMode.CLAMP
                );
                binding.txtSendPetPush.getPaint().setShader(shader);
                binding.txtSendPetPush.invalidate();
            });
            Picasso.get().load(resultData.data.basic_image_path_no_bg).into(binding.imgSendPetPush);
            Animation animation  = AnimationUtils.loadAnimation(baseActivity, R.anim.down_ani);
            binding.llCardSendPetPush.startAnimation(animation);
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if(binding.llCardSendPetPush.getVisibility() == View.VISIBLE){
                        Animation animation  = AnimationUtils.loadAnimation(baseActivity, R.anim.up_ani);
                        animation.setAnimationListener(new Animation.AnimationListener() {
                            @Override
                            public void onAnimationStart(Animation animation) {

                            }

                            @Override
                            public void onAnimationEnd(Animation animation) {
                                binding.llCardSendPetPush.setVisibility(View.GONE);
                            }

                            @Override
                            public void onAnimationRepeat(Animation animation) {

                            }
                        });
                        binding.llCardSendPetPush.startAnimation(animation);
                    }
                }
            },2500);



            //연동끝
            isSendPetNetworkIng = false;
            mainIngUpdate();
        }
        else if (networkCode == NetworkConstant.MARKER_GET_PET_POINT) {

            NetworkData pointInfo = new NetworkData();
            pointInfo.point = resultData.data.point;
            pointInfo.pet_image_name = resultData.data.pet_image_name;
            pointInfo.foot_value = resultData.data.foot_value;
            pointInfo.total_accumulate_point = resultData.data.total_accumulate_point;
            pointInfo.marker_id = resultData.data.marker_id;
            pointInfo.christmasbell_yn = resultData.data.christmasbell_yn;
            pointInfo.act_id = resultData.data.act_id;

            if(!TextUtil.isNull(resultData.data.marker_type)
                    && resultData.data.marker_type.equals("ad")){
                DlgPointObtainAd dlgPointObtainAd = new DlgPointObtainAd();
                dlgPointObtainAd.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                            todayCheck();
                        }
                    }
                }, pointInfo);
                if(!baseActivity.getSupportFragmentManager().isStateSaved()){
                    if (getActivity() != null && !getActivity().isFinishing() && !getActivity().isDestroyed()) {
                        baseActivity.dialogShow(dlgPointObtainAd, "DLG_POINT_OBTAIN");
                    }
                }
            }else{
//                if(!ProjectManager.isDaro()){
//                    baseActivity.loadInterstitialAd(null);
//                }

                selectPointInfo = pointInfo;
                selectPointInfo.bellStep = 1;
                pointInfo.is_push_alarm =true;
                //  포인트 얻기 진행중 팝업
                DlgPointObtainIng dlgPointObtainIng = new DlgPointObtainIng();
                dlgPointObtainIng.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
//                        if(dlgData!=null &&
//                                dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
//                            showPointObtainPopup(pointInfo);
//                        }

                        if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                            todayCheck();
                        }else if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                            missionAdShow();
//                            showLoading();
                            ProjectManager.showDaroInterstitialAd(baseActivity,
                                    "e30f19f0-43f8-4dc2-97dd-3e7aa0c9bc93",
                                    "moneyto_aos_interstitial",
                                    new DaroInterstitialAdLoaderListener() {
                                        @Override
                                        public void onAdLoadSuccess(@NonNull DaroInterstitialAd ad, @NonNull DaroAdInfo daroAdInfo) {
                                            ad.setListener(new DaroInterstitialAdListener() {
                                                @Override
                                                public void onShown(@NonNull DaroAdInfo daroAdInfo) {
                                                    Debug.showDebug( "interstitial - onShown");
                                                }

                                                @Override
                                                public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
                                                    Debug.showDebug( "interstitial - onFailedToShow");
                                                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
                                                }

                                                @Override
                                                public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
                                                    Debug.showDebug( "rewarded - onDismiss");
                                                    ad.destroy();
                                                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FINISH));
                                                }

                                                @Override
                                                public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
                                                }

                                                @Override
                                                public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                                                }
                                            });
//                                            hideLoading();
                                            missionAdFinish();
                                            ad.show(baseActivity);

                                        }

                                        @Override
                                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
//                                            hideLoading();
                                            missionAdFinish();
                                            Debug.showDebug("interstitial - fail : " + daroAdLoadError.getMessage());
                                            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
                                        }
                                    });


//                            if(ProjectManager.isDaro()){
//                                ProjectManager.setDaroRewordAd(
//                                        baseActivity,
//                                        "8ce74931-f024-489f-843b-125e1baa9aff",
//                                        "moneyto_aos_rv",
//                                        new DaroRewardedAdLoaderListener() {
//                                            @Override
//                                            public void onAdLoadSuccess(@NonNull DaroRewardedAd ad, @NonNull DaroAdInfo daroAdInfo) {
//                                                Debug.showDebug("rewarded - success");
//                                                ad.setListener(new DaroRewardedAdListener() {
//                                                    @Override
//                                                    public void onShown(@NonNull DaroAdInfo daroAdInfo) {
//                                                        Debug.showDebug( "rewarded - onShown");
//                                                    }
//
//                                                    @Override
//                                                    public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
//                                                        Debug.showDebug( "rewarded - onFailedToShow");
//                                                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
//                                                    }
//
//                                                    @Override
//                                                    public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
//                                                        Debug.showDebug( "rewarded - onDismiss");
//                                                        ad.destroy();
//                                                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FINISH));
//                                                    }
//
//                                                    @Override
//                                                    public void onEarnedReward(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroRewardedAd.DaroRewardedItem daroRewardedItem) {
//                                                        Debug.showDebug( "rewarded - onEarnedReward");
//                                                        // TODO: 여기에서 실제 리워드 지급 처리
//                                                    }
//
//                                                    @Override
//                                                    public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
//
//                                                    }
//
//                                                    @Override
//                                                    public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {
//
//                                                    }
//                                                });
//
//                                                // user_id, custom_data 는 미리 선언된 String 이라고 가정했습니다.
//                                                Daro.INSTANCE.setUserId(
//                                                        /* context = */ baseActivity,
//                                                        /* userId  = */ ProjectManager.getUserInfo().user_id
//                                                );
//
//                                                ad.setCustomData(ProjectManager.getUserInfo().user_id);
//                                                ad.show(baseActivity);
//                                            }
//
//                                            @Override
//                                            public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
//                                                Debug.showDebug("rewarded - fail : " + daroAdLoadError.getMessage());
//                                                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
//                                            }
//                                        });
//                            }else{
//                                baseActivity.showInterstitialAd();
//                            }

                        }

                    }
                }, pointInfo);
                if(!baseActivity.getSupportFragmentManager().isStateSaved()){
                    baseActivity.dialogShow(dlgPointObtainIng, "DLG_POINT_OBTAIN_ING");
                }

                //Debug.customPointPushToast(baseActivity,"지도 포인트 "+selectPointInfo.point+"P 받았어요");

                /*
                DlgPointObtain dlgPointObtain = new DlgPointObtain();
                dlgPointObtain.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                            todayCheck();
                            baseActivity.showInterstitialAd();
                        }
                    }
                }, pointInfo);
                if(!baseActivity.getSupportFragmentManager().isStateSaved()){
                    if (getActivity() != null && !getActivity().isFinishing() && !getActivity().isDestroyed()) {
                        baseActivity.dialogShow(dlgPointObtain, "DLG_POINT_OBTAIN");
                    }
                }
                 */
            }




            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    // 현재 선택된 마커 찾기 후 종료마커 처리 하기
                    Marker finishMarker = findMarker(resultData.data);
                    if (finishMarker!= null){
                        NetworkData markerInfo = (NetworkData) finishMarker.getTag();
                        if (markerInfo!=null){
                            markerInfo.my_ing_act_info = resultData.data;
                            finishMarker.setTag(markerInfo);
                            finishMarker(finishMarker);
                        }
                    }


                     /*
                    오늘 걸음수 정보 가져오기
                    */
                    NetworkData params = new NetworkData();
                    params.func_type = "today_foot";
                    callRetrofit.profile(NetworkConstant.PROFILE_TODAY_FOOT, params);

                    /*
                    오늘의 리워드 정보 가져오기
                     */
                    NetworkData params1 = new NetworkData();
                    params1.func_type = "today_reword_info";
                    callRetrofit.profile(NetworkConstant.PROFILE_TODAY_REWORD_INFO, params1);

                    /*
                    진척도 리스트 구하기
                     */
                    mainIngUpdate();
                }
            },300);




        }
        else if (networkCode == NetworkConstant.MARKER_GET_POINT) {
            resume();

            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    // 현재 선택된 마커 찾기 후 종료마커 처리 하기
                    Marker finishMarker = findMarker(resultData.data);
                    if (finishMarker!=null){
                        NetworkData markerInfo = (NetworkData) finishMarker.getTag();
                        if(markerInfo!=null){
                            markerInfo.my_today_act_yn = "y";
                            markerInfo.my_ing_act_info = resultData.data;
                            finishMarker.setTag(markerInfo);
                            finishMarker(finishMarker);
                        }
                    }
                     /*
                    오늘 걸음수 정보 가져오기
                    */
                    NetworkData params = new NetworkData();
                    params.func_type = "today_foot";
                    callRetrofit.profile(NetworkConstant.PROFILE_TODAY_FOOT, params);

                    /*
                    오늘의 리워드 정보 가져오기
                     */
                    NetworkData params1 = new NetworkData();
                    params1.func_type = "today_reword_info";
                    callRetrofit.profile(NetworkConstant.PROFILE_TODAY_REWORD_INFO, params1);

                    /*
                    진척도 리스트 가져오기
                     */
                    mainIngUpdate();


                }
            },300);

            /*
            포인트 팝업 보여주기
             */
            NetworkData pointInfo = new NetworkData();
            pointInfo.point = resultData.data.point;
            pointInfo.total_accumulate_point = resultData.data.total_accumulate_point;
            pointInfo.act_id = resultData.data.act_id;
            pointInfo.marker_id = resultData.data.marker_id;
            pointInfo.christmasbell_yn = resultData.data.christmasbell_yn;
//            DlgPointObtain dlgPointObtain = new DlgPointObtain();
//            dlgPointObtain.setDialogSetting(new DialogListener() {
//                @Override
//                public void onSendDlgData(DlgData dlgData) {
//                    if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
//                        todayCheck();
//                    }
//                }
//            }, pointInfo);
//            if(!baseActivity.getSupportFragmentManager().isStateSaved()){
//                if (getActivity() != null && !getActivity().isFinishing() && !getActivity().isDestroyed()) {
//                    baseActivity.dialogShow(dlgPointObtain, "DLG_POINT_OBTAIN");
//                }
//            }

            selectPointInfo = pointInfo;
            selectPointInfo.bellStep = 1;
            pointInfo.is_push_alarm = true;
//            if(!ProjectManager.isDaro()){
//                baseActivity.loadInterstitialAd(null);
//            }

            //  포인트 얻기 진행중 팝업
            DlgPointObtainIng dlgPointObtainIng = new DlgPointObtainIng();
            dlgPointObtainIng.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
//                    if(dlgData!=null &&
//                            dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
//                        showPointObtainPopup(pointInfo);
//                    }


                    if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                        todayCheck();
                    }else if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
//                        showLoading();
//                        missionAdShow();
                        ProjectManager.showDaroInterstitialAd(baseActivity,
                                "e30f19f0-43f8-4dc2-97dd-3e7aa0c9bc93",
                                "moneyto_aos_interstitial",
                                new DaroInterstitialAdLoaderListener() {
                                    @Override
                                    public void onAdLoadSuccess(@NonNull DaroInterstitialAd ad, @NonNull DaroAdInfo daroAdInfo) {
                                        ad.setListener(new DaroInterstitialAdListener() {
                                            @Override
                                            public void onShown(@NonNull DaroAdInfo daroAdInfo) {
                                                Debug.showDebug( "interstitial - onShown");
                                            }

                                            @Override
                                            public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
                                                Debug.showDebug( "interstitial - onFailedToShow");
                                                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
                                            }

                                            @Override
                                            public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
                                                Debug.showDebug( "rewarded - onDismiss");
                                                ad.destroy();
                                                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FINISH));
                                            }

                                            @Override
                                            public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
                                            }

                                            @Override
                                            public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                                            }
                                        });
//                                        missionAdShow();
//                                        hideLoading();
                                        ad.show(baseActivity);
                                    }

                                    @Override
                                    public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
//                                        missionAdShow();
                                        hideLoading();
                                        Debug.showDebug("interstitial - fail : " + daroAdLoadError.getMessage());
                                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
                                    }
                                });
//                        if(ProjectManager.isDaro()){
//
//                            ProjectManager.setDaroRewordAd(
//                                    baseActivity,
//                                    "8ce74931-f024-489f-843b-125e1baa9aff",
//                                    "moneyto_aos_rv",
//                                    new DaroRewardedAdLoaderListener() {
//                                        @Override
//                                        public void onAdLoadSuccess(@NonNull DaroRewardedAd ad, @NonNull DaroAdInfo daroAdInfo) {
//                                            Debug.showDebug("rewarded - success");
//                                            ad.setListener(new DaroRewardedAdListener() {
//                                                @Override
//                                                public void onShown(@NonNull DaroAdInfo daroAdInfo) {
//                                                    Debug.showDebug( "rewarded - onShown");
//                                                }
//
//                                                @Override
//                                                public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
//                                                    Debug.showDebug( "rewarded - onFailedToShow");
//                                                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
//                                                }
//
//                                                @Override
//                                                public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
//                                                    Debug.showDebug( "rewarded - onDismiss");
//                                                    ad.destroy();
//                                                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FINISH));
//                                                }
//
//                                                @Override
//                                                public void onEarnedReward(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroRewardedAd.DaroRewardedItem daroRewardedItem) {
//                                                    Debug.showDebug( "rewarded - onEarnedReward");
//                                                    // TODO: 여기에서 실제 리워드 지급 처리
//                                                }
//
//                                                @Override
//                                                public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
//
//                                                }
//
//                                                @Override
//                                                public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {
//
//                                                }
//                                            });
//
//                                            // user_id, custom_data 는 미리 선언된 String 이라고 가정했습니다.
//                                            Daro.INSTANCE.setUserId(
//                                                    /* context = */ baseActivity,
//                                                    /* userId  = */ ProjectManager.getUserInfo().user_id
//                                            );
//
//                                            ad.setCustomData(ProjectManager.getUserInfo().user_id);
//                                            ad.show(baseActivity);
//                                        }
//
//                                        @Override
//                                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
//                                            Debug.showDebug("rewarded - fail : " + daroAdLoadError.getMessage());
//                                            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
//                                        }
//                                    });
//
//                        }else{
//                            baseActivity.showInterstitialAd();
//                        }

                    }
                }
            }, pointInfo);
            if(!baseActivity.getSupportFragmentManager().isStateSaved()){
                baseActivity.dialogShow(dlgPointObtainIng, "DLG_POINT_OBTAIN_ING");
            }

            //Debug.customPointPushToast(baseActivity,"지도 포인트 "+selectPointInfo.point+"P 받았어요");



        }
        else if (networkCode == NetworkConstant.MAIN_PET_CURRENT_ING_ACT) {
            if(ingActionList!=null){
                ingActionList.clear();
                ingActionList = null;
            }
            if(ingActionList == null)ingActionList = new ArrayList<>();

            for(NetworkData item: resultData.list){
                if (!item.state.equals("finish")) {
                    ingActionList.add(item);
                }
            }
//            ingActionList = resultData.list;
            if (ingActionList == null || ingActionList.size() == 0)
                ingPetAdapter.setAdapterArrayListNull();
            else ingPetAdapter.setArrayList(ingActionList);

            ingPetAdapter.notifyDataSetChanged();
            if (resultData.list != null && resultData.list.size() > 0) {
                for (NetworkData item : resultData.list) {
                    if (item.state.equals("ing")) {
                        baseActivity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PET_SEND_ING_REFRESH, item));
                                settingActPath(item);
                            }
                        });

                        Marker ingMarker = findMarker(item);
                        if (ingMarker!= null){
                            NetworkData markerInfo = (NetworkData) ingMarker.getTag();
                            if (markerInfo!=null){
                                markerInfo.my_ing_act_info = item;
                                ingMarker.setTag(markerInfo);
                                ingMarker(ingMarker);
                            }
                        }
                    }
                    // ========== 개선: finish 상태 중복 체크 추가 ==========
                    else if(item.state.equals("finish")){
                        // 현재 선택된 마커 찾기 후 종료마커 처리 하기
                        Marker finishMarker = findMarker(item);
                        if (finishMarker!= null){
                            NetworkData markerInfo = (NetworkData) finishMarker.getTag();
                            if (markerInfo!=null){
                                // ✅ 핵심: 이미 finish 상태인지 확인
                                boolean alreadyFinished = markerInfo.my_ing_act_info != null
                                        && "finish".equals(markerInfo.my_ing_act_info.state)
                                        && markerInfo.my_ing_act_info.act_id.equals(item.act_id);

                                if (alreadyFinished) {
                                    Debug.showDebug("이미 완료된 마커 - 스킵 (깜빡임 방지)");
                                    continue; // ✅ 재그리기 방지
                                }

                                // 새로 finish 상태가 된 경우에만 업데이트
                                Debug.showDebug("새롭게 finish 상태로 변경");
                                markerInfo.my_ing_act_info = item;
                                markerInfo.my_today_act_yn = "y";
                                finishMarker.setTag(markerInfo);
                                finishMarker(finishMarker);
                            }
                        }
                    }
                    // ========== 개선: arrive 상태 중복 체크 추가 ==========
                    else if(item.state.equals("arrive")) {
                        Marker arriveMarker = findMarker(item);
                        if (arriveMarker!= null){
                            NetworkData markerInfo = (NetworkData) arriveMarker.getTag();
                            if (markerInfo!=null){
                                // ✅ 핵심: 이미 arrive 상태인지 확인
                                boolean alreadyArrived = markerInfo.my_ing_act_info != null
                                        && "arrive".equals(markerInfo.my_ing_act_info.state)
                                        && markerInfo.my_ing_act_info.act_id.equals(item.act_id);

                                if (alreadyArrived) {
                                    Debug.showDebug("이미 도착 마커 - 스킵 (깜빡임 방지)");
                                    continue; // ✅ 재그리기 방지
                                }

                                // 새로 arrive 상태가 된 경우에만 업데이트
                                Debug.showDebug("새롭게 arrive 상태로 변경");
                                markerInfo.my_ing_act_info = item;
                                arriveMarker.setTag(markerInfo);
                                arriveMarker(arriveMarker, null);
                            }
                        }

                    }
                    // ====================================================
                }
            }
            if(ingActionList!=null && ingActionList.size()>0){
                startTimer();
            }
        }
        else if(networkCode == NetworkConstant.PROFILE_SELECT){
            ProjectManager.saveNetworkUserInfo(resultData);
            NetworkData userInfo = ProjectManager.getUserInfo();
            if(!TextUtil.isNull(userInfo.state) && userInfo.state.equals("blacklist")){
                baseActivity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        baseActivity.stopJob();
                        baseActivity.stopPedometerService();
                        ProjectManager.removeUserInfo();
                        BaseActivity.allActivityClose();
                        baseActivity.goLoginAct(DefineUtil.LOGIN_TYPE.LOGIN);
                    }
                });


            }
        }
        else if(networkCode == NetworkConstant.MAIN_TODAY_CHECK){
            if(resultData!=null
                    && resultData.data!=null
                    && resultData.data.add_able_point!=null
                    && resultData.data.add_able_point>0){
//                String toastMessage = "오늘 "+resultData.data.add_able_point+"P 더 받을 수 있어요. 포인트를 찾아보세요!";
//                Debug.customHomePushToast(baseActivity, toastMessage, resultData.data.add_able_point+"P", Gravity.BOTTOM,(int)(DefineUtil.DESTINY * 72));
                showTodayCheck(resultData.data.add_able_point);
            }

            if(resultData!=null
                    && resultData.data!=null
                    && !TextUtil.isNull(resultData.data.skin_present_show_yn)
                    && resultData.data.skin_present_show_yn.equals("y")){
                checkInitSkinRewordPopup();
            }
        }
        else if(networkCode == NetworkConstant.PROFILE_INIT_SKIN_REWORD){
            if(resultData!=null &&
                    resultData.data!=null){
                checkInitSkinRewordCompletePopup(resultData.data);
            }
        }
        else if(networkCode == NetworkConstant.MAIN_TODAY_CHECK2){
            if(resultData!=null
                    && resultData.data!=null
                    && resultData.data.add_able_point!=null){
//                String toastMessage = "오늘 "+resultData.data.add_able_point+"P 더 받을 수 있어요. 포인트를 찾아보세요!";
//                Debug.customHomePushToast(baseActivity, toastMessage, resultData.data.add_able_point+"P", Gravity.BOTTOM,(int)(DefineUtil.DESTINY * 72));

                String addAblePoint ="오늘 남은 지도 포인트 "+TextUtil.makeStringWithComma(""+resultData.data.add_able_point,false)+"P >";
                binding.txtRemainPoint.setText(addAblePoint);
            }
        }
        else if(networkCode == NetworkConstant.PET_EXPLORATION){
            if(resultData.list!=null && resultData.list.size()>0){
                NetworkData info = new NetworkData();
                info.pet_list = resultData.list;
                binding.viewSendExplorationPetPopup.open(info);
            }

        }
    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);
        if (networkCode == NetworkConstant.MARKER_SEND_PET) {
            isSendPetNetworkIng = false;
            if(resultData.result_code == NetworkConstant.ResultCode.RESULT_TODAY_NO_SEND_TOMORROW){
                DlgTodayNoSend dlgTodayNoSend = new DlgTodayNoSend();
                dlgTodayNoSend.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {

                    }
                });
                baseActivity.dialogShow(dlgTodayNoSend,"DLG_TODAY_NO_SEND");
            }else{
                baseActivity.showAlert2(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {

                    }
                }, "닫기", resultData.error_message, false);
            }
        }
        else if(networkCode == NetworkConstant.CHRISTMASSBELL_ADD){
            if(selectPointInfo.bellStep ==3){
                selectPointInfo = null;
            }
            baseActivity.showAlert2(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            }, "닫기", resultData.error_message, false);
        }
        else if (networkCode == NetworkConstant.MARKER_GET_POINT) {
            NetworkData data =resultData.data;
            if(data!=null && !TextUtil.isNull(data.today_able_point_yn) && data.today_able_point_yn.equals("n")){
                showNoSendPetPopup(data);
            }else{
                baseActivity.showAlert2(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {

                    }
                }, "닫기", resultData.error_message, false);
            }

        }  else if(networkCode == NetworkConstant.MARKER_GET_TODAY_MISSION_BONUS_POINT) {
            isRewordBonusPointNetwork = false;
        }
    }

    private void reduceTimeExploration(){
        NetworkData params = new NetworkData();
        params.func_type = "pet_exploration_time_reduce";
        params.exploration_id = selectExplorationInfo.exploration_id;
        callRetrofit.pet(NetworkConstant.PET_EXPLORATION_TIME_REDUCE, params);
    }
    private void finishExploration(){
        NetworkData params = new NetworkData();
        params.func_type = "pet_exploration_finish";
        params.exploration_id = selectExplorationInfo.exploration_id;
        callRetrofit.pet(NetworkConstant.PET_EXPLORATION_FINISH, params);
    }

    private Set<String> nearByOpenMarkerIds = new HashSet<>();
    private NetworkData selectMarkerInfo;
    private NetworkData selectRewordInfo;
    private NetworkData selectExplorationInfo;
    @Subscribe
    public void onEvent(final EventData event) {
        if (event.getEvent() == EventData.EVENTBUS_TYPE.PEDOMETER_STEP_TRACKING) {
            topRefresh();
        }
        else if(event.getEvent() == EventData.EVENTBUS_TYPE.PEDOMETER_DETAIL_GO){
            baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.PEDOMETER,null,false);
        }
        if (event.getEvent() == EventData.EVENTBUS_TYPE.MARKER_REFRESH_UI) {
            // 1. 프래그먼트 유효성 및 뷰 존재 여부 체크 (필수)
            if (!isAdded() || getContext() == null || nvMap == null) {
                Debug.showDebug("리프레시 취소: 프래그먼트가 첨부되지 않았거나 맵이 없습니다.");
                return;
            }

            Debug.showDebug("마커 UI 리프레시 시작");

            // 2. 기존 마커 물리적 제거 (지도에서 떼어내기)
            if (markers != null) {
                for (Marker m : markers) {
                    m.setMap(null);
                }
                markers.clear();
            }

            // 3. 관리 변수들 초기화
            if (existingMarkerIds != null) existingMarkerIds.clear();
            if (markerMap != null) markerMap.clear();
            if (markerList != null) markerList.clear();

            // 4. [수정] 딜레이 없이 즉시 데이터 업데이트 호출
            Debug.showDebug("초기화 완료 -> 즉시 dataUpdate() 호출");
            dataUpdate();
        }
        else if(event.getEvent() == EventData.EVENTBUS_TYPE.ALL_AD_FINISH){
            if(!isVisible())return;
            if(selectRewordInfo!=null){
                showTodayRewordShow();
            }else{
                if(selectPointInfo!=null && ProjectManager.isChristmasBell(selectPointInfo)){
                    NetworkData christmasBellParams = new NetworkData();
                    christmasBellParams.func_type = "add";
                    christmasBellParams.bell_count = ""+selectPointInfo.bellStep;
                    christmasBellParams.marker_id = selectPointInfo.marker_id;
                    callRetrofit.christmasbell(NetworkConstant.CHRISTMASSBELL_ADD, christmasBellParams);
                }else{
                    NetworkData bonusPointParams = new NetworkData();
                    bonusPointParams.func_type = "get_bonus_point";
                    if(selectPointInfo!=null) bonusPointParams.act_id = selectPointInfo.act_id;
                    callRetrofit.marker(NetworkConstant.MARKER_GET_BONUS_POINT, bonusPointParams);
                }

            }

        }
        else if(event.getEvent() == EventData.EVENTBUS_TYPE.ALL_AD_FAIL){
            if(!isVisible())return;
            if(selectRewordInfo!=null){
                selectRewordInfo = null;
            }else{
                selectPointInfo.is_google_ad = false;
                selectPointInfo.is_bonus_fail = true;
                showFinalPointObtainPopup(selectPointInfo);
            }

        }
        else if (event.getEvent() == EventData.EVENTBUS_TYPE.PET_ARRIVE) {

            NetworkData actInfo = (NetworkData) event.getData();
            arrivePetShowPopup(actInfo);

        }
        else if (event.getEvent() == EventData.EVENTBUS_TYPE.PUSH_SEND) {
            NetworkData pushInfo = (NetworkData) event.getData();

            if (markers != null && markers.size() > 0) {
                for (Marker m : markers) {
                    NetworkData markerInfo = (NetworkData) m.getTag();
                    NetworkData myActInfo = markerInfo.my_ing_act_info;
                    if (myActInfo != null) {
                        myActInfo.name = markerInfo.name;
                        myActInfo.marker_type = markerInfo.marker_type;
                        Debug.showDebug("--------------------myActInfo.act_id>>" + myActInfo.act_id);
                        Debug.showDebug("--------------------pushInfo.push_type>>" + pushInfo.push_type);
                        Debug.showDebug("--------------------pushInfo.refer_id>>" + pushInfo.refer_id);
                    }
                    Debug.showDebug("--------------------markerInfo.marker_id>>" + markerInfo.marker_id);
                    if (pushInfo.push_type.equals("main_point")
                            && myActInfo != null
                            && markerInfo.marker_id.equals(pushInfo.refer_id)) {
                        Debug.showDebug("--------------------마커 포인트");
                        if (myActInfo.state.equals("arrive")) {
                            baseActivity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    new Handler().postDelayed(new Runnable() {
                                        @Override
                                        public void run() {
                                            bottomPopupInit();
                                            binding.viewPetPointPopup.open(myActInfo);
                                            double lat1 = TextUtil.getStringToDouble(markerInfo.latitude, 0);
                                            double lon1 = TextUtil.getStringToDouble(markerInfo.longitude, 0);
                                            if (lat1 > 0 && lon1 > 0) {
                                                moveCamera(lat1, lon1);
                                            }
                                        }
                                    }, 300);
                                }
                            });

                        } else if (myActInfo.state.equals("ing")) {
                            baseActivity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    new Handler().postDelayed(new Runnable() {
                                        @Override
                                        public void run() {
                                            petSendingPopupShow(myActInfo,true);
                                        }
                                    }, 300);
                                }
                            });
                        }
                        break;
                    } else if (pushInfo.push_type.equals("main") && myActInfo != null && myActInfo.act_id.equals(pushInfo.refer_id)) {
                        if (myActInfo.state.equals("arrive")) {
                            baseActivity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    new Handler().postDelayed(new Runnable() {
                                        @Override
                                        public void run() {
                                            bottomPopupInit();
                                            if(markerInfo!=null){
                                                myActInfo.name = markerInfo.name;
                                                myActInfo.marker_type = markerInfo.marker_type;
                                            }
                                            binding.viewPetPointPopup.open(myActInfo);
                                            double lat1 = TextUtil.getStringToDouble(markerInfo.latitude, 0);
                                            double lon1 = TextUtil.getStringToDouble(markerInfo.longitude, 0);
                                            if (lat1 > 0 && lon1 > 0) {
                                                moveCamera(lat1, lon1);
                                            }
                                        }
                                    }, 300);
                                }
                            });
                        } else if (myActInfo.state.equals("ing")) {
                            baseActivity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    new Handler().postDelayed(new Runnable() {
                                        @Override
                                        public void run() {
                                            petSendingPopupShow(myActInfo,true);
                                        }
                                    }, 300);
                                }
                            });
                        }
                        break;
                    }


                }
            }


        }
        else if (event.getEvent() == EventData.EVENTBUS_TYPE.FRIEND_INVITE_GO) {
            baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_FRIEND_INVITE, null, false);
        }
        else if (event.getEvent() == EventData.EVENTBUS_TYPE.PET_PRODUCT_GO) {
            baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.PRODUCT_DETAIL, (NetworkData) event.getData(), false);
        }
        else if(event.getEvent() == EventData.EVENTBUS_TYPE.PET_EXPLORATION_SEND_INFORMATION_GO){
            baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.EXPLORATION_INFO, null, false);
        }
        else if(event.getEvent() == EventData.EVENTBUS_TYPE.PET_EXPLORATION_SEND_GO){
            if(binding.viewSendExplorationPetPopup.getVisibility() == View.VISIBLE){
                binding.viewSendExplorationPetPopup.dismissView();
            }
            //탑험 보내기
            NetworkData petInfo = (NetworkData) event.getData();
            NetworkData params = new NetworkData();
            params.func_type = "pet_exploration_go";
            params.user_pet_id = petInfo.user_pet_id;
            callRetrofit.pet(NetworkConstant.PET_EXPLORATION_GO,params);
        }
        else if(event.getEvent() == EventData.EVENTBUS_TYPE.PET_EXPLORATION_FUNC_GO){
            if(binding.viewSendExplorationDetailPopup.getVisibility() == View.VISIBLE){
                binding.viewSendExplorationDetailPopup.dismissView();
            }
            selectExplorationInfo = (NetworkData) event.getData();

            //광고
            missionAdShow();
            ProjectManager.showDaroInterstitialAd(baseActivity,
                    "e30f19f0-43f8-4dc2-97dd-3e7aa0c9bc93",
                    "moneyto_aos_interstitial",
                    new DaroInterstitialAdLoaderListener() {
                        @Override
                        public void onAdLoadSuccess(@NonNull DaroInterstitialAd ad, @NonNull DaroAdInfo daroAdInfo) {
                            ad.setListener(new DaroInterstitialAdListener() {
                                @Override
                                public void onShown(@NonNull DaroAdInfo daroAdInfo) {
                                    Debug.showDebug( "interstitial - onShown");
                                }

                                @Override
                                public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
                                    Debug.showDebug( "interstitial - onFailedToShow");
                                    if(selectExplorationInfo.state.equals("ing")){
                                        reduceTimeExploration();
                                    }
                                    else{
                                        finishExploration();
                                    }

                                }

                                @Override
                                public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
                                    Debug.showDebug( "rewarded - onDismiss");
                                    ad.destroy();
                                    //광고 닫기
                                    if(selectExplorationInfo.state.equals("ing")){
                                        reduceTimeExploration();
                                    }
                                    else{
                                        finishExploration();
                                    }

                                }

                                @Override
                                public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
                                }

                                @Override
                                public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                                }
                            });
                            missionAdFinish();
                            ad.show(baseActivity);
                        }

                        @Override
                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                            missionAdFinish();
                            Debug.showDebug("interstitial - fail : " + daroAdLoadError.getMessage());
                            if(selectExplorationInfo.state.equals("ing")){
                                reduceTimeExploration();
                            }
                            else{
                                finishExploration();
                            }
                        }
                    });



        }
        else if (event.getEvent() == EventData.EVENTBUS_TYPE.PET_SEND_GO) {
            selectMarkerInfo = null;
            selectMarkerInfo = (NetworkData) event.getData();
            if (binding.viewSendPetPopup.getVisibility() == View.VISIBLE) {
                binding.viewSendPetPopup.dismissView();
                markerInit();
            }
            if(binding.viewSendAdPopup.getVisibility() == View.VISIBLE){
                binding.viewSendAdPopup.dismissView();
                markerInit();
            }
            if(binding.viewSendAdPopupDetail.getVisibility() == View.VISIBLE){
                binding.viewSendAdPopupDetail.dismissView();
                markerInit();
            }

            if(checkLocationProvidersStatus()){
                NetworkData params = new NetworkData();
                params.func_type = "main_new";
                params.marker_id = selectMarkerInfo.marker_id;
                if (GPSService.lastLoc != null) {
                    params.latitude = "" + GPSService.lastLoc.getLatitude();
                    params.longitude = "" + GPSService.lastLoc.getLongitude();
                }
                callRetrofit.pet(NetworkConstant.PET_MAIN, params);
            }


        }
        else if (event.getEvent() == EventData.EVENTBUS_TYPE.PET_SEND_GO2) {

            NetworkData petInfo = (NetworkData) event.getData();
            if (binding.viewSendPetSelectPopup.getVisibility() == View.VISIBLE) {
                binding.viewSendPetSelectPopup.dismissView();
            }
            Debug.showDebug("---------------->> SEND_PET0");
            if(isSendPetNetworkIng){
                return;
            }
            isSendPetNetworkIng = true;
            Debug.showDebug("---------------->> SEND_PET1");
            NetworkData params = new NetworkData();
            params.func_type = "send_pet";
            params.marker_id = selectMarkerInfo.marker_id;
            params.user_pet_id = petInfo.user_pet_id;
            if (GPSService.lastLoc != null) {
                params.latitude = "" + GPSService.lastLoc.getLatitude();
                params.longitude = "" + GPSService.lastLoc.getLongitude();
            }
            callRetrofit.marker(NetworkConstant.MARKER_SEND_PET, params);

        }
        else if (event.getEvent() == EventData.EVENTBUS_TYPE.PET_GET_POINT) {
            // 펫 마커위치 도착, 포인트 받기 클릭 시
            NetworkData actInfo = (NetworkData) event.getData();
            arriveShowgActIds.add(actInfo.act_id);
            if (binding.viewPetPointPopup.getVisibility() == View.VISIBLE) {
                binding.viewPetPointPopup.dismissView();
            }

            // 현재 선택된 마커 찾기 후 종료마커 처리 하기
            Marker finishMarker = findMarker(actInfo);
            finishMarker(finishMarker);

            NetworkData params = new NetworkData();
            params.func_type = "get_pet_point";
            params.act_id = actInfo.act_id;
            callRetrofit.marker(NetworkConstant.MARKER_GET_PET_POINT, params);
        }
        else if (event.getEvent() == EventData.EVENTBUS_TYPE.USER_GET_POINT) {
            NetworkData markerInfo = (NetworkData) event.getData();
            if (binding.viewUserFootPointPopup.getVisibility() == View.VISIBLE) {
                binding.viewUserFootPointPopup.dismissView();
            }

            NetworkData params = new NetworkData();
            params.func_type = "get_point";
            params.marker_id = markerInfo.marker_id;
            if (GPSService.lastLoc != null) {
                params.latitude = "" + GPSService.lastLoc.getLatitude();
                params.longitude = "" + GPSService.lastLoc.getLongitude();
            }
            callRetrofit.marker(NetworkConstant.MARKER_GET_POINT, params);
        }
        else if (event.getEvent() == EventData.EVENTBUS_TYPE.GPS_CHANGE) {
            if (GPSService.lastLoc == null) return;
            double latitude = GPSService.lastLoc.getLatitude();
            double longitude = GPSService.lastLoc.getLongitude();
            Marker nearMarker = null;
            if (markers != null && markers.size() > 0) {
                for (Marker m : markers) {
                    NetworkData markerInfo = (NetworkData) m.getTag();
                    if(markerInfo!=null){
                        NetworkData actInfo = markerInfo.my_ing_act_info;
                        if(actInfo ==null){

                        }

                        if (markerInfo.my_today_act_yn.equals("n") && actInfo ==null) {

                            // 금일 활동내역이 없어야함
                            double lat = TextUtil.getStringToDouble(markerInfo.latitude, 0);
                            double lon = TextUtil.getStringToDouble(markerInfo.longitude, 0);
                            if (lat > 0 && lon > 0) {
                                double distance = ProjectManager.calculateDistance(latitude, longitude, lat, lon);
                                if (distance < 0.05) {
                                    if (nearMarker == null && !nearByOpenMarkerIds.contains(markerInfo.marker_id)) {
                                        // 한번 띄어주면 다시는 안띄어 줌
                                        nearByOpenMarkerIds.add(markerInfo.marker_id);
                                        nearMarker = m;
                                    }
                                    markerInfo.near_yn = "y";
//                                    ViewPointMarkerSelectBinding selectBinding = ViewPointMarkerSelectBinding.inflate(getLayoutInflater());
//                                    AppCompatTextView pointText = ((ViewPointMarkerSelectBinding) selectBinding).txtMarkerPoint;
//                                    AppCompatImageView imgMarkerBg = ((ViewPointMarkerSelectBinding) selectBinding).imgMarkerBg;
//                                    pointText.setText(markerInfo.point);
//                                    imgMarkerBg.setBackgroundResource(ProjectManager.getPointMarkerBg(markerInfo.point));

                                    ViewPointMarkerSelectBinding selectBinding = ViewPointMarkerSelectBinding.inflate(getLayoutInflater());
                                    FrameLayout llMarkerBasic = ((ViewPointMarkerSelectBinding) selectBinding).llMarkerBasic;
                                    FrameLayout llMarkerBasicChristmas = ((ViewPointMarkerSelectBinding) selectBinding).llMarkerBasicChristmas;

                                    AppCompatTextView pointText = ((ViewPointMarkerSelectBinding) selectBinding).txtMarkerPoint;
                                    AppCompatImageView imgMarkerBg = ((ViewPointMarkerSelectBinding) selectBinding).imgMarkerBg;

                                    llMarkerBasicChristmas.setVisibility(View.GONE);
                                    llMarkerBasic.setVisibility(View.GONE);
                                    if(ProjectManager.isChristmasBell(markerInfo)){
                                        llMarkerBasicChristmas.setVisibility(View.VISIBLE);
                                    }else{
                                        llMarkerBasic.setVisibility(View.VISIBLE);
                                        pointText.setText(markerInfo.point);
                                        imgMarkerBg.setBackgroundResource(ProjectManager.getPointMarkerBg(markerInfo.point));
                                    }




                                    m.setIcon(OverlayImage.fromView(selectBinding.getRoot()));
                                } else {
                                    if (markerInfo.near_yn.equals("y")) {
                                        // 다시 원상 복귀로
                                        ViewPointMarkerBasicBinding basicBinding = ViewPointMarkerBasicBinding.inflate(getLayoutInflater());
                                        AppCompatTextView pointText = ((ViewPointMarkerBasicBinding) basicBinding).txtMarkerPoint;
                                        AppCompatImageView imgMarkerBg = ((ViewPointMarkerBasicBinding) basicBinding).imgMarkerBg;

                                        if(ProjectManager.isChristmasBell(markerInfo)){
                                            imgMarkerBg.setBackgroundResource(R.drawable.img_christmasbell_icon);
                                        }else{
                                            pointText.setText(markerInfo.point);
                                            imgMarkerBg.setBackgroundResource(ProjectManager.getPointMarkerBg(markerInfo.point));
                                        }

                                        m.setIcon(OverlayImage.fromView(basicBinding.getRoot()));
                                    }
                                    markerInfo.near_yn = "n";
                                }
                                m.setTag(markerInfo);
                            }
                        }
                    }
                }
            }
            /*
            하단 팝업 자동으로 올리는 로직 제거, 카메라 이동 제거
            if (nearMarker != null) {

                bottomPopupInit();
                NetworkData markerInfo = (NetworkData) nearMarker.getTag();
                binding.viewUserFootPointPopup.open(markerInfo);
                double lat = TextUtil.getStringToDouble(markerInfo.latitude, 0);
                double lon = TextUtil.getStringToDouble(markerInfo
                        .longitude, 0);
                if (lat > 0 && lon > 0) {
                    moveCamera(lat, lon);
                }
            }
             */
        }
        else if(event.getEvent() == EventData.EVENTBUS_TYPE.AD_EXPAND){
            //togglePopupView(true);
            bottomPopupInit();
            binding.viewSendAdPopupDetail.setBaseActivity(baseActivity);
            binding.viewSendAdPopupDetail.open((NetworkData) event.getData());
        }
        else if(event.getEvent() == EventData.EVENTBUS_TYPE.AD_COLLAPSED){
            //togglePopupView(false);
            bottomPopupInit();
            binding.viewSendAdPopup.setBaseActivity(baseActivity);
            binding.viewSendAdPopup.open((NetworkData) event.getData());
        }
        else if(event.getEvent() == EventData.EVENTBUS_TYPE.AD_VISIT_AUTH_START){
            bottomPopupInit();
            NetworkData markerInfo = (NetworkData) event.getData();
            baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.SHOP_AUTH_START, markerInfo,false);
        }
        else if(event.getEvent() == EventData.EVENTBUS_TYPE.AD_VISIT_AUTH_FINISH){
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    binding.llAdMarkerFinish.setVisibility(View.VISIBLE);
                    Animation animation  = AnimationUtils.loadAnimation(baseActivity, R.anim.ani_fade_in2);
                    binding.llAdMarkerFinish.startAnimation(animation);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            Animation animation  = AnimationUtils.loadAnimation(baseActivity, R.anim.ani_fade_out2);
                            animation.setAnimationListener(new Animation.AnimationListener() {
                                @Override
                                public void onAnimationStart(Animation animation) {

                                }

                                @Override
                                public void onAnimationEnd(Animation animation) {
                                    binding.llAdMarkerFinish.setVisibility(View.GONE);
                                }

                                @Override
                                public void onAnimationRepeat(Animation animation) {

                                }
                            });
                            binding.llAdMarkerFinish.startAnimation(animation);
                        }
                    },3000);
                }
            },1000);

        }
        else if(event.getEvent() == EventData.EVENTBUS_TYPE.REWORD_OBTAIN_START){
            selectRewordInfo = (NetworkData) event.getData();
            if(binding.viewRewordObtainMissionPopup.getVisibility() == View.VISIBLE){
                binding.viewRewordObtainMissionPopup.dismissView();
            }
            //showTodayRewordShow();
            showLoading();
            ProjectManager.showDaroInterstitialAd(baseActivity,
                    "e30f19f0-43f8-4dc2-97dd-3e7aa0c9bc93",
                    "moneyto_aos_interstitial",
                    new DaroInterstitialAdLoaderListener() {
                        @Override
                        public void onAdLoadSuccess(@NonNull DaroInterstitialAd ad, @NonNull DaroAdInfo daroAdInfo) {
                            ad.setListener(new DaroInterstitialAdListener() {
                                @Override
                                public void onShown(@NonNull DaroAdInfo daroAdInfo) {
                                    Debug.showDebug( "interstitial - onShown");
                                }

                                @Override
                                public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
                                    Debug.showDebug( "interstitial - onFailedToShow");
                                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
                                }

                                @Override
                                public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
                                    Debug.showDebug( "rewarded - onDismiss");
                                    ad.destroy();
                                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FINISH));
                                }

                                @Override
                                public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
                                }

                                @Override
                                public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                                }
                            });
                            hideLoading();
                            ad.show(baseActivity);

                        }

                        @Override
                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                            hideLoading();
                            Debug.showDebug("interstitial - fail : " + daroAdLoadError.getMessage());
                            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
                        }
                    });

//            if(ProjectManager.isDaro()){
//                ProjectManager.setDaroRewordAd(
//                        baseActivity,
//                        "8ce74931-f024-489f-843b-125e1baa9aff",
//                        "moneyto_aos_rv",
//                        new DaroRewardedAdLoaderListener() {
//                            @Override
//                            public void onAdLoadSuccess(@NonNull DaroRewardedAd ad, @NonNull DaroAdInfo daroAdInfo) {
//                                Debug.showDebug("rewarded - success");
//                                ad.setListener(new DaroRewardedAdListener() {
//                                    @Override
//                                    public void onShown(@NonNull DaroAdInfo daroAdInfo) {
//                                        Debug.showDebug( "rewarded - onShown");
//                                        hideLoading();
//                                    }
//
//                                    @Override
//                                    public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
//                                        Debug.showDebug( "rewarded - onFailedToShow");
//                                        hideLoading();
//                                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
//                                    }
//
//                                    @Override
//                                    public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
//                                        Debug.showDebug( "rewarded - onDismiss");
//                                        ad.destroy();
//                                        hideLoading();
//                                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FINISH));
//                                    }
//
//                                    @Override
//                                    public void onEarnedReward(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroRewardedAd.DaroRewardedItem daroRewardedItem) {
//                                        Debug.showDebug( "rewarded - onEarnedReward");
//                                        // TODO: 여기에서 실제 리워드 지급 처리
//
////
//                                    }
//
//                                    @Override
//                                    public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
//
//                                    }
//
//                                    @Override
//                                    public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {
//
//                                    }
//                                });
//
//                                // user_id, custom_data 는 미리 선언된 String 이라고 가정했습니다.
//                                Daro.INSTANCE.setUserId(
//                                        /* context = */ baseActivity,
//                                        /* userId  = */ ProjectManager.getUserInfo().user_id
//                                );
//
//                                ad.setCustomData(ProjectManager.getUserInfo().user_id);
//                                ad.show(baseActivity);
//                            }
//
//                            @Override
//                            public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
//                                Debug.showDebug("rewarded - fail : " + daroAdLoadError.getMessage());
//                                hideLoading();
//                                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
//                            }
//                        });
//            }
//            else{
//                baseActivity.loadInterstitialAd(new AdLoadListener() {
//                    @Override
//                    public void loadComplete() {
//                        hideLoading();
//                        baseActivity.showInterstitialAd();
//                    }
//
//                    @Override
//                    public void loadFail() {
//                        hideLoading();
//                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
//                    }
//                });
//            }

        }
    }

    private ArrayList<NetworkData> todayRewordList;
    private NetworkData todayRewordInfo;
    private View[] rewordViews;
    private void topRewordRefresh(){
        if(rewordViews == null){
            rewordViews = new View[10];
            rewordViews[0] = binding.viewReword1.getRoot();
            rewordViews[1] = binding.viewReword2.getRoot();
            rewordViews[2] = binding.viewReword3.getRoot();
            rewordViews[3] = binding.viewReword4.getRoot();
            rewordViews[4] = binding.viewReword5.getRoot();
            rewordViews[5] = binding.viewReword6.getRoot();
            rewordViews[6] = binding.viewReword7.getRoot();
            rewordViews[7] = binding.viewReword8.getRoot();
            rewordViews[8] = binding.viewReword9.getRoot();
            rewordViews[9] = binding.viewReword10.getRoot();

            for (View view : rewordViews){
                view.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        String tag = (String) view.getTag();
                        String[] tagArr = tag.split("@");
                        if(tagArr.length == 2){
                            String number = tagArr[0];
                            String ableValue = tagArr[1];
                            if(ableValue.equals("Y")){
                                // 보너스 리워드 실행
                                NetworkData info = new NetworkData();
                                info.number = number;
                                bottomPopupInit();
                                binding.viewRewordObtainMissionPopup.open(info);
                                int index = TextUtil.getStringToInt(number,0);
                                if(index>0){
                                    index = index -1;
                                    AppCompatImageView imgRewordPress = rewordViews[index].findViewById(R.id.imgRewordPress);
                                    imgRewordPress.setVisibility(View.GONE);
                                }
                            }
                        }
                    }
                });
            }
        }

        int sendCount = 0;
        if(todayRewordInfo!=null){
            sendCount = TextUtil.getStringToInt(todayRewordInfo.today_send_count,0);
        }
        Debug.showDebug("---------------------sendCount>>"+sendCount);


        //초기화
        int cnt = 1;
        for(View view: rewordViews){
            AppCompatTextView txtNumber = view.findViewById(R.id.txtNumber);
            LinearLayout llRewordNumber = view.findViewById(R.id.llRewordNumber);
            AppCompatImageView imgRewordNumberNoMargin = view.findViewById(R.id.imgRewordNumberNoMargin);
            AppCompatTextView txtRewordPoint = view.findViewById(R.id.txtRewordPoint);
            AppCompatImageView imgNumberComplete = view.findViewById(R.id.imgNumberComplete);
            AppCompatImageView imgRewordComplete = view.findViewById(R.id.imgRewordComplete);
            AppCompatImageView imgRewordPress  = view.findViewById(R.id.imgRewordPress);

            view.setTag(""+cnt+"@"+"N");
            txtNumber.setVisibility(View.GONE);
            llRewordNumber.setVisibility(View.GONE);
            imgRewordNumberNoMargin.setVisibility(View.GONE);
            txtRewordPoint.setVisibility(View.GONE);
            imgRewordComplete.setVisibility(View.GONE);
            imgRewordPress.setVisibility(View.GONE);

            if(cnt == 4 || cnt ==7 || cnt ==10 ){
                if((cnt-1)<sendCount){
                    llRewordNumber.setVisibility(View.VISIBLE);
                }else{
                    imgRewordNumberNoMargin.setVisibility(View.VISIBLE);
                }
                txtRewordPoint.setVisibility(View.VISIBLE);
                txtRewordPoint.setText("?");
            }else{
                txtNumber.setVisibility(View.VISIBLE);
                txtNumber.setText(""+cnt);
            }



            if((cnt-1)<sendCount){
                imgNumberComplete.setVisibility(View.VISIBLE);
                NetworkData completInfo = null;
                if(cnt == 4 || cnt ==7 || cnt ==10 ){
                    if(todayRewordList!=null && todayRewordList.size()>0){
                        for (NetworkData info : todayRewordList){
                            if(info.number.equals(""+cnt)){
                                //해당 리워드가 존재함
                                completInfo = info;
                                break;
                            }
                        }
                    }
                    if(completInfo == null){
                        imgRewordPress.setVisibility(View.VISIBLE);
                        view.setTag(""+cnt+"@"+"Y");
                    }else{
                        txtRewordPoint.setText(""+completInfo.amout);
                        imgRewordComplete.setVisibility(View.VISIBLE);
                    }

                }
            }




            cnt++;


        }


        if(todayRewordInfo ==null){
            /*
          오늘의 리워드 정보 가져오기
         */
            NetworkData params1 = new NetworkData();
            params1.func_type = "today_reword_info";
            callRetrofit.profile(NetworkConstant.PROFILE_TODAY_REWORD_INFO, params1);
        }

    }

    private boolean isRewordBonusPointNetwork = false;
    private void showTodayRewordShow(){
        DlgTodayRewordPointObtainIng dlgTodayRewordPointObtainIng = new DlgTodayRewordPointObtainIng();
        dlgTodayRewordPointObtainIng.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData) {
                if(dlgData== null)return;
                /*
                 오늘의 리워드 정보 가져오기
                  */
                NetworkData params1 = new NetworkData();
                params1.func_type = "today_reword_info";
                callRetrofit.profile(NetworkConstant.PROFILE_TODAY_REWORD_INFO, params1);
                if(dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
//                    Debug.showDebug("---------------------------point>>"+dlgData.selectData.point);
//                    showTodayRewordFinal(dlgData.selectData);


//                    if(!isRewordBonusPointNetwork){
//                        isRewordBonusPointNetwork = true;
//                        NetworkData params = new NetworkData();
//                        params.number = selectRewordInfo.number;
//                        params.func_type = "get_reword_bonus_point";
//                        callRetrofit.marker(NetworkConstant.MARKER_GET_TODAY_MISSION_BONUS_POINT, params);
//                    }
                    selectRewordInfo =null;
                    selectPointInfo = null;
                    showLoading();
                    ProjectManager.showDaroInterstitialAd(baseActivity,
                            "e30f19f0-43f8-4dc2-97dd-3e7aa0c9bc93",
                            "moneyto_aos_interstitial",
                            new DaroInterstitialAdLoaderListener() {
                                @Override
                                public void onAdLoadSuccess(@NonNull DaroInterstitialAd ad, @NonNull DaroAdInfo daroAdInfo) {
                                    ad.setListener(new DaroInterstitialAdListener() {
                                        @Override
                                        public void onShown(@NonNull DaroAdInfo daroAdInfo) {
                                            Debug.showDebug( "interstitial - onShown");
                                        }

                                        @Override
                                        public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
                                            Debug.showDebug( "interstitial - onFailedToShow");
                                            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
                                        }

                                        @Override
                                        public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
                                            Debug.showDebug( "rewarded - onDismiss");
                                            ad.destroy();
                                            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FINISH));
                                        }

                                        @Override
                                        public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
                                        }

                                        @Override
                                        public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                                        }
                                    });
                                    hideLoading();
                                    ad.show(baseActivity);

                                }

                                @Override
                                public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                                    hideLoading();
                                    Debug.showDebug("interstitial - fail : " + daroAdLoadError.getMessage());
                                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
                                }
                            });

                }
            }
        },selectRewordInfo);
        baseActivity.dialogShow(dlgTodayRewordPointObtainIng,"DLG_TODAY_REWORD_POINT_OBTAIN_ING");
    }

    private void showTodayRewordFinal(NetworkData resultInfo){
        selectRewordInfo =null;
        DlgTodayRewordPointObtain dlgTodayRewordPointObtain = new DlgTodayRewordPointObtain();
        dlgTodayRewordPointObtain.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData) {
                if(dlgData == null)return;
                if(dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                    showLoading();
                    if(ProjectManager.isDaro()){
                        ProjectManager.setDaroRewordAd(
                                baseActivity,
                                "8ce74931-f024-489f-843b-125e1baa9aff",
                                "moneyto_aos_rv",
                                new DaroRewardedAdLoaderListener() {
                                    @Override
                                    public void onAdLoadSuccess(@NonNull DaroRewardedAd ad, @NonNull DaroAdInfo daroAdInfo) {
                                        Debug.showDebug("rewarded - success");
                                        ad.setListener(new DaroRewardedAdListener() {
                                            @Override
                                            public void onShown(@NonNull DaroAdInfo daroAdInfo) {
                                                Debug.showDebug( "rewarded - onShown");
                                                hideLoading();
                                            }

                                            @Override
                                            public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
                                                Debug.showDebug( "rewarded - onFailedToShow");
                                                hideLoading();
                                                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
                                            }

                                            @Override
                                            public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
                                                Debug.showDebug( "rewarded - onDismiss");
                                                ad.destroy();
                                                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FINISH));
                                            }

                                            @Override
                                            public void onEarnedReward(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroRewardedAd.DaroRewardedItem daroRewardedItem) {
                                                Debug.showDebug( "rewarded - onEarnedReward");
                                                // TODO: 여기에서 실제 리워드 지급 처리

//
                                            }

                                            @Override
                                            public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {

                                            }

                                            @Override
                                            public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                                            }
                                        });

                                        // user_id, custom_data 는 미리 선언된 String 이라고 가정했습니다.
                                        Daro.INSTANCE.setUserId(
                                                /* context = */ baseActivity,
                                                /* userId  = */ ProjectManager.getUserInfo().user_id
                                        );

                                        ad.setCustomData(ProjectManager.getUserInfo().user_id);
                                        ad.show(baseActivity);
                                    }

                                    @Override
                                    public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                                        Debug.showDebug("rewarded - fail : " + daroAdLoadError.getMessage());
                                        hideLoading();
                                    }
                                });
                    }else{
                        baseActivity.loadInterstitialAd(new AdLoadListener() {
                            @Override
                            public void loadComplete() {
                                hideLoading();
                                baseActivity.showInterstitialAd();
                            }

                            @Override
                            public void loadFail() {
                                hideLoading();
                            }
                        });
                    }

                }
            }
        },resultInfo);
        baseActivity.dialogShow(dlgTodayRewordPointObtain,"DLG_TODAY_REWORD_POINT_OBTAIN");
    }


    private ArrayList<NetworkData> missionList;
    private NetworkData todayFootInfo;

    private void topRefresh() {
        int todayTotalFootValue = 0;
        int todayUserTotalFootValue = 0;
        int todayPetTotalFootValue = 0;
        int todayUserStepCount = ProjectManager.getTodayFootStepValue();
        if (todayFootInfo != null) {
            todayPetTotalFootValue = TextUtil.getStringToInt(todayFootInfo.today_pet_foot_value.replace(",", ""), 0);
            todayUserTotalFootValue = todayUserStepCount;
            todayTotalFootValue = todayUserTotalFootValue + todayPetTotalFootValue;
        }

        /*
        미션 정보 설정
         */
        int ablePointCount = 0;
        if (missionList != null && missionList.size() > 0) {
            for (int cnt = 0; cnt < missionList.size(); cnt++) {
                NetworkData info = missionList.get(cnt);
                int condition = TextUtil.getStringToInt(info.condition, -1);
                if (info.receive_yn.equals("y")) {

                } else if (info.receive_able_yn.equals("y")) {
                    ablePointCount += TextUtil.getStringToInt(info.point, 0);
                } else {
                    if (todayTotalFootValue >= condition) {
                        ablePointCount += TextUtil.getStringToInt(info.point, 0);
                    }
                }
            }
        }

        binding.txtTodayUserStepCount.setText(TextUtil.makeStringWithComma("" + todayUserStepCount, false) + " 걸음");
        binding.txtTodayPetStepCount.setText(TextUtil.makeStringWithComma("" + todayPetTotalFootValue, false) + " 걸음");
        binding.txtReceiveAblePoint.setText("만보기 " + TextUtil.makeStringWithComma("" + ablePointCount, false) + "P");

        if (missionList == null || todayFootInfo == null) {
              /*
             오늘 걸음수 정보 가져오기
             */
            NetworkData params = new NetworkData();
            params.func_type = "today_foot";
            callRetrofit.profile(NetworkConstant.PROFILE_TODAY_FOOT, params);
        }


    }


    //-------------------------------------------------------->>
    public NaverMap nvMap;

    private void mapInit() {
        FragmentManager fm = getChildFragmentManager();
        MapFragment mapFragment = (MapFragment) fm.findFragmentById(R.id.map_fragment);
        mapFragment.getMapAsync(new OnMapReadyCallback() {
            @Override
            public void onMapReady(@NonNull NaverMap naverMap) {
                nvMap = naverMap;
                initMap();
            }
        });

    }

    public int reason;
    private Location currentLatLng;
    private double lat;
    private double lng;

    public void initMap() {

        UiSettings uiSettings = nvMap.getUiSettings();
        uiSettings.setZoomControlEnabled(false);
        uiSettings.setLogoClickEnabled(false);
        uiSettings.setLogoGravity(Gravity.BOTTOM | Gravity.LEFT);
        uiSettings.setLogoMargin(10, 0, 0, 10);


        nvMap.setMinZoom(13.0);
        nvMap.setMaxZoom(21.0);


        nvMap.setLocationSource(new FusedLocationSource(baseActivity, 10000));
        nvMap.setOnMapClickListener(new NaverMap.OnMapClickListener() {
            @Override
            public void onMapClick(@NonNull PointF pointF, @NonNull LatLng latLng) {
                bottomPopupInit();

            }
        });
        nvMap.addOnCameraChangeListener(new NaverMap.OnCameraChangeListener() {
            @Override
            public void onCameraChange(int i, boolean b) {
                reason = i;
                if (i == CameraUpdate.REASON_GESTURE) {
                    // 사용자가 지도를 드래그하거나 제스처로 카메라를 이동시킬 때 호출
                    bottomPopupInit();
                }
            }
        });
//        nvMap.addOnCameraChangeListener((reason, animated) -> {
//            this.reason = reason;
//        });
//        nvMap.addOnCameraIdleListener(new NaverMap.OnCameraIdleListener() {
//            @Override
//            public void onCameraIdle() {
//
//
//                Projection projection = nvMap.getProjection();
//                double metersPerPixel = projection.getMetersPerPixel(); // 미터/픽셀 단위
//                double metersPerDp = projection.getMetersPerDp();       // 미터/DP 단위
//
//
//                LatLng center = nvMap.getCameraPosition().target;  // 지도 중심 좌표
//                LatLngBounds bounds = nvMap.getContentBounds();    // 지도 화면 경계 좌표
//                LatLng northEast = bounds.getNorthEast();          // 북동쪽 좌표
//
//                float[] result = new float[1];
//
//                // 중심 좌표와 북동쪽 경계 사이의 거리 계산
//                Location.distanceBetween(center.latitude, center.longitude,
//                        northEast.latitude, northEast.longitude, result);
//
//                float radius = result[0] / 1000;  // 반경(KM 단위)
//                Debug.showDebug("반경: " + radius + "미터");
//
//
//                if (reason != CameraUpdate.REASON_DEVELOPER) {
//                    CameraPosition cameraPosition = nvMap.getCameraPosition();
//                    LatLng latLng = cameraPosition.target;
//                    lat = latLng.latitude;
//                    lng = latLng.longitude;
//                    dataUpdate();
//                }
//
//            }
//        });

        nvMap.addOnCameraIdleListener(new NaverMap.OnCameraIdleListener() {
            @Override
            public void onCameraIdle() {
                // 1. 현재 중심 좌표 및 경계 좌표 업데이트
                CameraPosition cameraPosition = nvMap.getCameraPosition();
                LatLng target = cameraPosition.target;
                lat = target.latitude;
                lng = target.longitude;

                // 2. 데이터 업데이트 호출
                // REASON_DEVELOPER 조건문을 제거하거나, 특정 케이스를 제외하고 모두 실행하게 변경합니다.
                // 보통은 애니메이션이 끝난 후(Idle) 데이터를 가져오는 것이 정석입니다.
                dataUpdate();

                // 디버깅용 반경 계산 로직 (유지)
                LatLngBounds bounds = nvMap.getContentBounds();
                LatLng northEast = bounds.getNorthEast();
                float[] result = new float[1];
                Location.distanceBetween(lat, lng, northEast.latitude, northEast.longitude, result);
                Debug.showDebug("카메라 정지 - 반경: " + result[0] + "미터 (업데이트 실행)");
            }
        });



        if (GPSService.lastLoc != null) {
            currentLatLng = GPSService.lastLoc;
            lat = GPSService.lastLoc.getLatitude();
            lng = GPSService.lastLoc.getLongitude();
        } else {
            String latStr = PrefUtil.getInstance().getStringPreference(DefineUtil.PREFKEY.LAST_LAT);
            String lngStr = PrefUtil.getInstance().getStringPreference(DefineUtil.PREFKEY.LAST_LON);
            if (TextUtil.isNull(latStr) || TextUtil.isNull(lngStr)) {
                lat = 35.196181;
                lng = 129.208736;
            } else {
                lat = Double.parseDouble(latStr);
                lng = Double.parseDouble(lngStr);
            }
        }
        isMapInit = true;
        moveCamera();
        dataUpdate();

        try {
            if (nvMap != null) nvMap.setLocationTrackingMode(LocationTrackingMode.NoFollow);
        } catch (Exception err) {
        }
        ;
    }

    public void moveCamera(double latitude, double longitude) {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                CameraUpdate cameraUpdate = CameraUpdate.scrollTo(new LatLng(latitude, longitude)).animate(CameraAnimation.Easing, 1000)
                        .finishCallback(() -> {
                            CameraPosition cameraPosition = nvMap.getCameraPosition();
                            LatLng latLng = cameraPosition.target;
                            lat = latLng.latitude;
                            lng = latLng.longitude;

                        })
                        .cancelCallback(() -> {

                        });
                nvMap.moveCamera(cameraUpdate);
            }
        }, 100);
    }

    public void moveCamera() {
        CameraUpdate cameraUpdate = CameraUpdate.scrollTo(new LatLng(lat, lng)).animate(CameraAnimation.None)
                .finishCallback(() -> {
                    CameraPosition cameraPosition = nvMap.getCameraPosition();
                    LatLng latLng = cameraPosition.target;
                    lat = latLng.latitude;
                    lng = latLng.longitude;

                })
                .cancelCallback(() -> {

                });
        nvMap.moveCamera(cameraUpdate);
    }

    private ArrayList<Marker> markers;
    private int selectMargerPos = -1;
    private Set<String> existingMarkerIds = new HashSet<>();  // 이미 그려진 마커들의 ID 저장
    private ExecutorService executorService = Executors.newSingleThreadExecutor();  // 비동기 처리용 스레드

//    private void mapAddMarkerAsync() {
//        if (existingMarkerIds == null) existingMarkerIds = new HashSet<>();
//        executorService.submit(() -> {
//            if (isDetached()) return;
//            if (markerList == null || markerList.size() == 0) return;
//
//            List<Marker> tempMarkers = new ArrayList<>();  // 임시 마커 리스트
//
//            for (int cnt = 0; cnt < markerList.size(); cnt++) {
//                NetworkData info = markerList.get(cnt);
//                String markerId = info.marker_id;  // 마커를 구분할 고유 ID
//
//                // 이미 그려진 마커인지 확인
//                if (existingMarkerIds.contains(markerId)) {
    ////                    Marker tmpMarker = findMarker(info);
    ////                    tmpMarker.setTag(info);
//                    continue;  // 이미 그려진 마커는 건너뜀
//                }
//
//                double lat = Double.parseDouble(info.latitude);
//                double lon = Double.parseDouble(info.longitude);
//
//                Marker marker = new Marker();
//                marker.setPosition(new LatLng(lat, lon));
//
//                boolean isMarkerDraw = true;
//                ViewBinding viewBinding = null;
//                if (viewBinding == null) {
//                    if (info.my_ing_act_info != null) {
//                        NetworkData myIngActInfo = info.my_ing_act_info;
//                        if (myIngActInfo.state.equals("arrive")) {
//                            isMarkerDraw = false;
//                            baseActivity.runOnUiThread(new Runnable() {
//                                @Override
//                                public void run() {
//                                    arriveMarker(null, info);
//                                }
//                            });
//
//                        } else if(info.marker_type.equals("basic")){
//                            viewBinding = ViewPointMarkerBasicBinding.inflate(getLayoutInflater());
//                            AppCompatTextView pointText = ((ViewPointMarkerBasicBinding) viewBinding).txtMarkerPoint;
//                            AppCompatImageView imgMarkerBg = ((ViewPointMarkerBasicBinding) viewBinding).imgMarkerBg;
//
//                            if(ProjectManager.isChristmasBell(info)){
//                                imgMarkerBg.setBackgroundResource(R.drawable.img_christmasbell_icon);
//                            }else{
//                                imgMarkerBg.setBackgroundResource(ProjectManager.getPointMarkerBg(info.point));
//                                pointText.setText(info.point);
//                            }
//
//                        }else{
//                            isMarkerDraw = false;
//                            baseActivity.runOnUiThread(new Runnable() {
//                                @Override
//                                public void run() {
//                                    adMarker(null, info, "init",null);
//                                }
//                            });
//                        }
//                    }
//                    else if (!TextUtil.isNull(info.my_today_act_yn) && info.my_today_act_yn.equals("y") && !info.marker_type.equals("ad")) {
//                        viewBinding = ViewPointMarkerFinishBinding.inflate(getLayoutInflater());
//                        AppCompatTextView pointText = ((ViewPointMarkerFinishBinding) viewBinding).txtMarkerPoint;
//                        AppCompatImageView imgMarkerBgFinish =  ((ViewPointMarkerFinishBinding) viewBinding).imgMarkerBgFinish;
//
//                        if(ProjectManager.isChristmasBell(info)){
//                            imgMarkerBgFinish.setBackgroundResource(R.drawable.ic_main_christmasbell_disable);
//                        }else{
//                            pointText.setText(info.point);
//                            imgMarkerBgFinish.setBackgroundResource(ProjectManager.getPointMarkerFinishBg(info.point));
//                        }
//
//                    } else {
//                        if(info.marker_type.equals("ad")){
//                            isMarkerDraw = false;
//                            baseActivity.runOnUiThread(new Runnable() {
//                                @Override
//                                public void run() {
//                                    adMarker(null, info, "init",null);
//                                }
//                            });
//                        }else{
//                            viewBinding = ViewPointMarkerBasicBinding.inflate(getLayoutInflater());
//                            AppCompatTextView pointText = ((ViewPointMarkerBasicBinding) viewBinding).txtMarkerPoint;
//                            AppCompatImageView imgMarkerBg = ((ViewPointMarkerBasicBinding) viewBinding).imgMarkerBg;
//
//                            if(ProjectManager.isChristmasBell(info))imgMarkerBg.setBackgroundResource(R.drawable.img_christmasbell_icon);
//                            else{
//                                imgMarkerBg.setBackgroundResource(ProjectManager.getPointMarkerBg(info.point));
//                                pointText.setText(info.point);
//                            }
//                        }
//
//                    }
//                }
//
//                if (isMarkerDraw) {
//                    marker.setTag(info);
//                    marker.setIcon(OverlayImage.fromView(viewBinding.getRoot()));
//                    tempMarkers.add(marker);  // 임시 마커 리스트에 추가
//                    existingMarkerIds.add(markerId);  // 마커 ID 저장
//                }
//
//            }
//
//            // 메인 스레드에서 UI 갱신
//            baseActivity.runOnUiThread(() -> {
//                for (Marker marker : tempMarkers) {
//                    marker.setMap(nvMap);
//                    marker.setOnClickListener(overlay -> {
//                        bottomPopupInit();
//                        Marker clickedMarker = (Marker) overlay;
//                        NetworkData item = (NetworkData) clickedMarker.getTag();
//                        if (TextUtil.isNull(item.my_today_act_yn) || item.my_today_act_yn.equals("n")) {
//                            NetworkData actInfo = item.my_ing_act_info;
//                            if (actInfo != null && actInfo.state.equals("arrive")) {
//                                actInfo.name = item.name;
//                                actInfo.marker_type = item.marker_type;
//                                binding.viewPetPointPopup.open(actInfo);
//                                double lat = TextUtil.getStringToDouble(item.latitude, 0);
//                                double lon = TextUtil.getStringToDouble(item.longitude, 0);
//                                if (lat > 0 && lon > 0) {
//                                    moveCamera(lat, lon);
//                                }
//                            } else if (actInfo != null && actInfo.state.equals("ing")) {
//                                binding.viewSendingPetPopup.open(actInfo);
//                                ArrayList<NetworkData> pathList = actInfo.path_list;
//                                int position = TextUtil.getStringToInt(actInfo.path_current_position, 0);
//                                if (position >= pathList.size()) position = pathList.size() - 1;
//                                NetworkData locInfo = pathList.get(position);
//
//                                double lat = TextUtil.getStringToDouble(locInfo.latitude, 0);
//                                double lon = TextUtil.getStringToDouble(locInfo.longitude, 0);
//                                if (lat > 0 && lon > 0) {
//                                    moveCamera(lat, lon);
//                                }
//                                handleMarkerClick(clickedMarker, true);
//                            } else {
//                                boolean isNearBy = false;
//                                if (GPSService.lastLoc != null) {
//                                    double latitude1 = GPSService.lastLoc.getLatitude();
//                                    double longitude1 = GPSService.lastLoc.getLongitude();
//                                    double lat = TextUtil.getStringToDouble(item.latitude, 0);
//                                    double lon = TextUtil.getStringToDouble(item.longitude, 0);
//                                    double distance = ProjectManager.calculateDistance(latitude1, longitude1, lat, lon);
//                                    if (distance < 0.05) {
//                                        isNearBy = true;
//                                    }
//                                }
//
//                                if ((!TextUtil.isNull(item.near_yn) && item.near_yn.equals("y")) || isNearBy) {
//                                    binding.viewUserFootPointPopup.open(item);
//                                    double lat = TextUtil.getStringToDouble(item.latitude, 0);
//                                    double lon = TextUtil.getStringToDouble(item.longitude, 0);
//                                    if (lat > 0 && lon > 0) {
//                                        moveCamera(lat, lon);
//                                    }
//                                } else {
//                                    binding.viewSendPetPopup.open(item);
//                                    handleMarkerClick(clickedMarker, true);
//                                }
//                            }
//                        }
//                        // 클릭 이벤트 처리
//                        return true;
//                    });
//
//
//                    if (pushInfo != null) {
//                        NetworkData markerInfo = (NetworkData) marker.getTag();
//                        if (markerInfo != null) {
//                            NetworkData myIngActInfo = markerInfo.my_ing_act_info;
//                            if (myIngActInfo != null) {
//                                myIngActInfo.name = markerInfo.name;
//                                myIngActInfo.marker_type = markerInfo.marker_type;
//                                if (pushInfo.push_type.equals("main")) {
//                                    if (myIngActInfo.state.equals("arrive") && myIngActInfo.act_id.equals(pushInfo.refer_id)) {
//                                        pushInfo = null;
//                                        new Handler().postDelayed(new Runnable() {
//                                            @Override
//                                            public void run() {
//                                                bottomPopupInit();
//                                                binding.viewPetPointPopup.open(myIngActInfo);
//                                                double lat1 = TextUtil.getStringToDouble(markerInfo.latitude, 0);
//                                                double lon1 = TextUtil.getStringToDouble(markerInfo.longitude, 0);
//                                                if (lat1 > 0 && lon1 > 0) {
//                                                    moveCamera(lat1, lon1);
//                                                }
//                                            }
//                                        }, 300);
//                                    } else if (myIngActInfo.state.equals("ing") && myIngActInfo.act_id.equals(pushInfo.refer_id)) {
//                                        pushInfo = null;
//                                        new Handler().postDelayed(new Runnable() {
//                                            @Override
//                                            public void run() {
//                                                petSendingPopupShow(myIngActInfo,true);
//                                            }
//                                        }, 300);
//                                    }
//
//                                } else if (pushInfo.push_type.equals("main_point")) {
//                                    if (myIngActInfo.state.equals("arrive") && markerInfo.marker_id.equals(pushInfo.refer_id)) {
//                                        pushInfo = null;
//                                        myIngActInfo.marker_type = markerInfo.marker_type;
//                                        myIngActInfo.name = markerInfo.name;
//                                        new Handler().postDelayed(new Runnable() {
//                                            @Override
//                                            public void run() {
//                                                bottomPopupInit();
//                                                binding.viewPetPointPopup.open(myIngActInfo);
//                                                double lat1 = TextUtil.getStringToDouble(markerInfo.latitude, 0);
//                                                double lon1 = TextUtil.getStringToDouble(markerInfo.longitude, 0);
//                                                if (lat1 > 0 && lon1 > 0) {
//                                                    moveCamera(lat1, lon1);
//                                                }
//                                            }
//                                        }, 300);
//                                    } else if (myIngActInfo.state.equals("ing") && markerInfo.marker_id.equals(pushInfo.refer_id)) {
//                                        pushInfo = null;
//                                        new Handler().postDelayed(new Runnable() {
//                                            @Override
//                                            public void run() {
//                                                petSendingPopupShow(myIngActInfo,true);
//                                            }
//                                        }, 300);
//                                    }
//                                }
//
//                            }
//                        }
//                    }
//                }
//
//                if (markers == null) {
//                    markers = new ArrayList<>();
//                }
//                markers.addAll(tempMarkers);  // markers 리스트에 추가
//            });
//        });
//    }
    private final HashMap<String, OverlayImage> iconCache = new HashMap<>();
    private OverlayImage getCachedMarkerIcon(NetworkData info) {
        // 1. 마커의 상태를 조합해 고유한 키를 만듭니다. (예: "basic_10_n")
        String markerKey = info.marker_type + "_" + info.point + "_" + info.my_today_act_yn;

        // 2. 이미 바구니(캐시)에 똑같은 이미지가 있다면 바로 반환합니다. (CPU 절약 핵심)
        if (iconCache.containsKey(markerKey)) {
            return iconCache.get(markerKey);
        }

        // 3. 바구니에 없다면 딱 한 번만 새로 만듭니다.
        ViewBinding viewBinding;
        if (info.my_today_act_yn.equals("y") && !info.marker_type.equals("ad")) {
            // 종료된 마커 뷰 생성
            ViewPointMarkerFinishBinding finishBinding = ViewPointMarkerFinishBinding.inflate(getLayoutInflater());
            if (ProjectManager.isChristmasBell(info)) {
                finishBinding.imgMarkerBgFinish.setBackgroundResource(R.drawable.ic_main_christmasbell_disable);
            } else {
                finishBinding.txtMarkerPoint.setText(info.point);
                finishBinding.imgMarkerBgFinish.setBackgroundResource(ProjectManager.getPointMarkerFinishBg(info.point));
            }
            viewBinding = finishBinding;
        } else {
            // 일반 마커 뷰 생성
            ViewPointMarkerBasicBinding basicBinding = ViewPointMarkerBasicBinding.inflate(getLayoutInflater());
            if (ProjectManager.isChristmasBell(info)) {
                basicBinding.imgMarkerBg.setBackgroundResource(R.drawable.img_christmasbell_icon);
            } else {
                basicBinding.txtMarkerPoint.setText(info.point);
                basicBinding.imgMarkerBg.setBackgroundResource(ProjectManager.getPointMarkerBg(info.point));
            }
            viewBinding = basicBinding;
        }

        // 4. 뷰를 이미지로 굽습니다. (이 작업이 가장 무겁습니다)
        OverlayImage overlayImage = OverlayImage.fromView(viewBinding.getRoot());

        // 5. 다음에 또 쓰기 위해 바구니에 넣어둡니다.
        iconCache.put(markerKey, overlayImage);

        return overlayImage;
    }

    private void mapAddMarkerAsync() {
        if (existingMarkerIds == null) existingMarkerIds = new HashSet<>();

        // [최적화] 매번 생성하지 않고 클래스 멤버로 선언된 executorService를 사용하세요.
        executorService.submit(() -> {
            if (isDetached()) return;
            if (markerList == null || markerList.size() == 0) return;

            List<Marker> tempMarkers = new ArrayList<>();
            // ConcurrentModificationException 방지를 위한 복사본 사용
            List<NetworkData> copyList = new ArrayList<>(markerList);

            for (NetworkData info : copyList) {
                String markerId = info.marker_id;

                // 1. 이미 그려진 마커는 건너뜀
                if (existingMarkerIds.contains(markerId)) {
                    continue;
                }

                // 2. 광고 마커는 기존 방식대로 비동기 Picasso 로직 수행 (별도 메서드 유지)
                if ("ad".equals(info.marker_type)) {
                    baseActivity.runOnUiThread(() -> adMarker(null, info, "init", null));
                    continue;
                }

                // 3. 일반 마커 생성 및 캐시된 아이콘 적용
                double lat = TextUtil.getStringToDouble(info.latitude, 0);
                double lon = TextUtil.getStringToDouble(info.longitude, 0);

                Marker marker = new Marker();
                marker.setPosition(new LatLng(lat, lon));
                marker.setTag(info);

                // [핵심 최적화] 앞서 만든 캐싱 함수를 호출하여 비트맵 재사용
                marker.setIcon(getCachedMarkerIcon(info));

                tempMarkers.add(marker);
                existingMarkerIds.add(markerId);
            }

            // 4. 메인 스레드에서 지도에 추가 및 클릭 리스너 설정
            baseActivity.runOnUiThread(() -> {
                for (Marker marker : tempMarkers) {
                    marker.setMap(nvMap);
                    marker.setOnClickListener(overlay -> {
                        bottomPopupInit();
                        Marker clickedMarker = (Marker) overlay;
                        NetworkData item = (NetworkData) clickedMarker.getTag();
                        if (item == null) return true;

                        // 마커 클릭 시의 상세 로직 수행
                        onMarkerClickedLogic(clickedMarker, item);
                        return true;
                    });

                    // 푸시 알림으로 진입한 경우 해당 마커 팝업 자동 오픈 처리
                    checkPushSelection(marker);
                }

                if (markers == null) markers = new ArrayList<>();
                markers.addAll(tempMarkers);
            });
        });
    }

    /**
     * 푸시 알림 데이터와 일치하는 마커 자동 선택 처리
     */
    /**
     * 푸시 알림 데이터(pushInfo)와 일치하는 마커를 찾아 자동 선택 및 카메라 이동 처리
     * @param marker 방금 지도에 추가된 마커 객체
     */
    private void checkPushSelection(Marker marker) {
        if (pushInfo == null) return; // 대기 중인 푸시 정보가 없으면 종료

        NetworkData markerInfo = (NetworkData) marker.getTag();
        if (markerInfo == null) return;

        NetworkData myIngActInfo = markerInfo.my_ing_act_info;
        String pushType = pushInfo.push_type;
        String referId = pushInfo.refer_id; // 푸시 알림에 실려온 관련 ID

        boolean isMatched = false;

        // 1. 일반 활동 푸시 (refer_id가 act_id인 경우)
        if ("main".equals(pushType)) {
            if (myIngActInfo != null && referId.equals(myIngActInfo.act_id)) {
                isMatched = true;
            }
        }
        // 2. 마커 포인트 푸시 (refer_id가 marker_id인 경우)
        else if ("main_point".equals(pushType)) {
            if (referId.equals(markerInfo.marker_id)) {
                isMatched = true;
            }
        }

        // 일치하는 마커를 찾았을 때의 처리
        if (isMatched && myIngActInfo != null) {
            // 중복 실행 방지를 위해 푸시 정보 초기화
            pushInfo = null;

            // UI 작업이므로 약간의 딜레이를 주어 지도가 완전히 안정된 후 실행
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (!isAdded()) return;

                bottomPopupInit(); // 기존 열린 팝업 닫기

                // 활동 정보에 마커 기본 정보 매핑 (팝업 표시용)
                myIngActInfo.name = markerInfo.name;
                myIngActInfo.marker_type = markerInfo.marker_type;

                if ("arrive".equals(myIngActInfo.state)) {
                    // 도착 상태면 포인트 획득 팝업
                    binding.viewPetPointPopup.open(myIngActInfo);
                    moveCamera(marker.getPosition().latitude, marker.getPosition().longitude);
                } else if ("ing".equals(myIngActInfo.state)) {
                    // 진행 중 상태면 진행 현황 팝업
                    petSendingPopupShow(myIngActInfo, true);
                }

                Debug.showDebug("푸시 매칭 성공: " + pushType + " / ID: " + referId);
            }, 500);
        }
    }

    /**
     * 마커 클릭 시 상태별 팝업 노출 로직 (가독성을 위해 분리)
     */
    private void onMarkerClickedLogic(Marker clickedMarker, NetworkData item) {
        if (!"y".equals(item.my_today_act_yn)) {
            NetworkData actInfo = item.my_ing_act_info;
            if (actInfo != null && "arrive".equals(actInfo.state)) {
                actInfo.name = item.name;
                actInfo.marker_type = item.marker_type;
                binding.viewPetPointPopup.open(actInfo);
                moveCamera(clickedMarker.getPosition().latitude, clickedMarker.getPosition().longitude);
            } else if (actInfo != null && "ing".equals(actInfo.state)) {
                binding.viewSendingPetPopup.open(actInfo);
                // 진행 중인 펫 위치로 카메라 이동
                int pos = TextUtil.getStringToInt(actInfo.path_current_position, 0);
                if (actInfo.path_list != null && pos < actInfo.path_list.size()) {
                    NetworkData loc = actInfo.path_list.get(pos);
                    moveCamera(TextUtil.getStringToDouble(loc.latitude, 0), TextUtil.getStringToDouble(loc.longitude, 0));
                }
                handleMarkerClick(clickedMarker, true);
            } else {
                // 근접 여부 체크 및 팝업
                if ("y".equals(item.near_yn)) {
                    binding.viewUserFootPointPopup.open(item);
                } else {
                    binding.viewSendPetPopup.open(item);
                    handleMarkerClick(clickedMarker, true);
                }
                moveCamera(clickedMarker.getPosition().latitude, clickedMarker.getPosition().longitude);
            }
        }
    }

    private void petSendingPopupShow(NetworkData actInfo, boolean isMove) {
        binding.viewSendingPetPopup.open(actInfo);
        ArrayList<NetworkData> pathList = actInfo.path_list;
        int pos = TextUtil.getStringToInt(actInfo.path_current_position, 0);
        if (pos >= actInfo.path_list.size()) pos = actInfo.path_list.size() - 1;
        if(pos<0)return;
        NetworkData locInfo = pathList.get(pos);

        double lat = TextUtil.getStringToDouble(locInfo.latitude, 0);
        double lon = TextUtil.getStringToDouble(locInfo.longitude, 0);
        if (lat > 0 && lon > 0 && isMove) {
            moveCamera(lat, lon);
        }

//        Marker marker = findMarker(actInfo);
//        if (marker != null) {
//            handleMarkerClick(marker, false);
//        }

    }

    private int getRadius() {
        if (nvMap == null) return 0;
        LatLng center = nvMap.getCameraPosition().target;  // 지도 중심 좌표
        LatLngBounds bounds = nvMap.getContentBounds();    // 지도 화면 경계 좌표
        LatLng northEast = bounds.getNorthEast();          // 북동쪽 좌표

        float[] result = new float[1];

        // 중심 좌표와 북동쪽 경계 사이의 거리 계산
        Location.distanceBetween(center.latitude, center.longitude,
                northEast.latitude, northEast.longitude, result);

        float radius = result[0] / 1000;  // 반경(KM 단위)
        Debug.showDebug("반경: " + radius + "미터");
        return (int) (radius * 2);
    }


    private void markerInit() {
        if(isAdded() && getContext() !=null){
            if (selectedMarker != null) {
                NetworkData markerInfo = (NetworkData) selectedMarker.getTag();

                if(markerInfo!=null && !markerInfo.marker_type.equals("ad")){
                    // 기존 선택된 마커를 기본 뷰로 복원
                    ViewPointMarkerBasicBinding basicBinding = ViewPointMarkerBasicBinding.inflate(getLayoutInflater());
                    AppCompatTextView pointText = ((ViewPointMarkerBasicBinding) basicBinding).txtMarkerPoint;
                    AppCompatImageView imgMarkerBg = ((ViewPointMarkerBasicBinding) basicBinding).imgMarkerBg;

                    if(ProjectManager.isChristmasBell(markerInfo)){
                        imgMarkerBg.setBackgroundResource(R.drawable.img_christmasbell_icon);
                    }else{
                        pointText.setText(markerInfo.point);
                        imgMarkerBg.setBackgroundResource(ProjectManager.getPointMarkerBg(markerInfo.point));
                    }

                    selectedMarker.setIcon(OverlayImage.fromView(basicBinding.getRoot()));
                }else{
                    adMarker(selectedMarker,null,"no_select",null);
                }
                selectedMarker = null;

            }
        }

    }

    // 선택된 마커를 저장할 변수
    private Marker selectedMarker = null;

    private void handleMarkerClick(Marker clickedMarker, boolean isMove) {
        if(!isAdded())return;
        // 기존 선택된 마커가 있다면 기본 뷰로 되돌리기
        if (selectedMarker != null && selectedMarker != clickedMarker) {
            NetworkData markerInfo = (NetworkData) selectedMarker.getTag();
            if(markerInfo.marker_type.equals("ad")){
                adMarker(selectedMarker, null,"no_select",null);
            }else{
                // 기존 선택된 마커를 기본 뷰로 복원
                ViewPointMarkerBasicBinding basicBinding = ViewPointMarkerBasicBinding.inflate(getLayoutInflater());
                AppCompatTextView pointText = ((ViewPointMarkerBasicBinding) basicBinding).txtMarkerPoint;
                AppCompatImageView imgMarkerBg = ((ViewPointMarkerBasicBinding) basicBinding).imgMarkerBg;

                if(ProjectManager.isChristmasBell(markerInfo)){
                    imgMarkerBg.setBackgroundResource(R.drawable.img_christmasbell_icon);
                }else{
                    pointText.setText(markerInfo.point);
                    imgMarkerBg.setBackgroundResource(ProjectManager.getPointMarkerBg(markerInfo.point));
                }

                selectedMarker.setIcon(OverlayImage.fromView(basicBinding.getRoot()));
            }

        }

        // 새로 클릭된 마커를 선택된 뷰로 변경
        if (selectedMarker != clickedMarker) {
            NetworkData markerInfo = (NetworkData) clickedMarker.getTag();

            Debug.showDebug("--------------------handleMarkerClick >> "+ markerInfo.marker_type);
            Debug.showDebug("--------------------handleMarkerClick >> "+ markerInfo.christmasbell_yn);

            if(markerInfo.marker_type.equals("ad")){
                selectedMarker = clickedMarker;
                adMarker(selectedMarker,null,"select",null);
            }else{
                ViewPointMarkerSelectBinding selectBinding = ViewPointMarkerSelectBinding.inflate(getLayoutInflater());
                FrameLayout llMarkerBasic = ((ViewPointMarkerSelectBinding) selectBinding).llMarkerBasic;
                FrameLayout llMarkerBasicChristmas = ((ViewPointMarkerSelectBinding) selectBinding).llMarkerBasicChristmas;

                AppCompatTextView pointText = ((ViewPointMarkerSelectBinding) selectBinding).txtMarkerPoint;
                AppCompatImageView imgMarkerBg = ((ViewPointMarkerSelectBinding) selectBinding).imgMarkerBg;

                llMarkerBasicChristmas.setVisibility(View.GONE);
                llMarkerBasic.setVisibility(View.GONE);
                if(ProjectManager.isChristmasBell(markerInfo)){
                    llMarkerBasicChristmas.setVisibility(View.VISIBLE);
                }else{
                    llMarkerBasic.setVisibility(View.VISIBLE);
                    pointText.setText(markerInfo.point);
                    imgMarkerBg.setBackgroundResource(ProjectManager.getPointMarkerBg(markerInfo.point));
                }




                clickedMarker.setIcon(OverlayImage.fromView(selectBinding.getRoot()));
                selectedMarker = clickedMarker; // 새롭게 선택된 마커를 저장
            }


            if (isMove) {
                Double moveLat = TextUtil.getStringToDouble(markerInfo.latitude, 0);
                Double moveLng = TextUtil.getStringToDouble(markerInfo.longitude, 0);
                Debug.showDebug("------------------------moveLat>>" + moveLat);
                Debug.showDebug("------------------------moveLng>>" + moveLng);
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        CameraUpdate cameraUpdate = CameraUpdate.scrollTo(new LatLng(moveLat, moveLng)).animate(CameraAnimation.Easing, 1000)
                                .finishCallback(() -> {
                                    CameraPosition cameraPosition = nvMap.getCameraPosition();
                                    LatLng latLng = cameraPosition.target;
                                    lat = latLng.latitude;
                                    lng = latLng.longitude;

                                })
                                .cancelCallback(() -> {

                                });
                        nvMap.moveCamera(cameraUpdate);
                    }
                }, 100);
            }

        }
    }

    private void bottomPopupInit() {
        if (binding.viewSendPetPopup.getVisibility() == View.VISIBLE) {
            binding.viewSendPetPopup.setVisibility(View.GONE);
            markerInit();
        }
        if(binding.viewSendExplorationPetPopup.getVisibility() == View.VISIBLE){
            binding.viewSendExplorationPetPopup.setVisibility(View.GONE);
        }
        if(binding.viewSendExplorationDetailPopup.getVisibility() == View.VISIBLE){
            binding.viewSendExplorationDetailPopup.setVisibility(View.GONE);
        }
        if (binding.viewSendPetSelectPopup.getVisibility() == View.VISIBLE) {
            binding.viewSendPetSelectPopup.setVisibility(View.GONE);
        }
        if (binding.viewPetPointPopup.getVisibility() == View.VISIBLE) {
            binding.viewPetPointPopup.setVisibility(View.GONE);
        }
        if (binding.viewSendingPetPopup.getVisibility() == View.VISIBLE) {
            binding.viewSendingPetPopup.setVisibility(View.GONE);
            markerInit();
        }
        if (binding.viewUserFootPointPopup.getVisibility() == View.VISIBLE) {
            binding.viewUserFootPointPopup.setVisibility(View.GONE);
        }
        if (binding.viewNoWithwalWelcome.getVisibility() == View.VISIBLE) {
            binding.viewNoWithwalWelcome.setVisibility(View.GONE);
        }
        if(binding.viewSendAdPopup.getVisibility() == View.VISIBLE){
            binding.viewSendAdPopup.setVisibility(View.GONE);
            markerInit();
        }
        if(binding.viewSendAdPopupDetail.getVisibility() == View.VISIBLE){
            binding.viewSendAdPopupDetail.setVisibility(View.GONE);
            markerInit();
        }
        if(binding.viewRewordObtainMissionPopup.getVisibility() == View.VISIBLE){
            binding.viewRewordObtainMissionPopup.setVisibility(View.GONE);
            topRewordRefresh();
        }
        if(binding.viewFootStatePopup.getVisibility() == View.VISIBLE){
            binding.viewFootStatePopup.setVisibility(View.GONE);
        }
    }


    public void showNoWithdrawalWelcome() {
        bottomPopupInit();
        if (binding.viewNoWithwalWelcome.getVisibility() == View.GONE) {
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {

                    ObjectAnimator animator = ObjectAnimator.ofFloat(binding.viewNoWithwalWelcome, "translationY", 0);
                    animator.setDuration(300);
                    animator.start();
                    binding.viewNoWithwalWelcome.setVisibility(View.VISIBLE);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            hiddenNoWithdrawalWelcome();
                        }
                    }, 3000);
                }
            }, 100);

        }


    }

    public void hiddenNoWithdrawalWelcome() {
        if (binding.viewNoWithwalWelcome.getVisibility() == View.VISIBLE) {
            ObjectAnimator animator = ObjectAnimator.ofFloat(binding.viewNoWithwalWelcome, "translationY", binding.viewNoWithwalWelcome.getHeight());
            animator.setDuration(300);
            animator.start();
            animator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    binding.viewNoWithwalWelcome.setVisibility(View.GONE);  // 애니메이션이 끝나면 뷰를 숨김
                }
            });
        }

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        //unSubscribe();
    }


    private boolean isOpenBottomPopup() {
        boolean isShow = false;
        if (binding.viewSendPetPopup.getVisibility() == View.VISIBLE ||
                binding.viewSendExplorationPetPopup.getVisibility() == View.VISIBLE ||
                binding.viewSendPetSelectPopup.getVisibility() == View.VISIBLE ||
                binding.viewPetPointPopup.getVisibility() == View.VISIBLE ||
                binding.viewSendingPetPopup.getVisibility() == View.VISIBLE ||
                binding.viewUserFootPointPopup.getVisibility() == View.VISIBLE ||
                binding.viewSendAdPopup.getVisibility() == View.VISIBLE ||
                binding.viewSendAdPopupDetail.getVisibility() == View.VISIBLE ||
                binding.viewRewordObtainMissionPopup.getVisibility() == View.VISIBLE) {
            isShow = true;
        }
        return isShow;
    }


    private void unSubscribe() {
        if (mqttClient != null && mqttClient.isConnected()) {
            try {
                mqttClient.disconnect();
            } catch (Exception err) {

            }

        }
    }

    private void subscribe() {
        NetworkData userInfo = ProjectManager.getUserInfo();

        new Thread(new Runnable() {
            @Override
            public void run() {
                if (mqttClient != null && mqttClient.isConnected()) {
                    try {
                        mqttClient.close(true);
                        mqttClient = null;
                    } catch (Exception err) {
                    }
                    ;

                }
                try {

                    mqttClient = new MqttClient(RetrofitClient.MQTT_SERVER_IP, "MONEYTO_USER_" + ProjectManager.getAccessToken(), null);
                    mqttClient.connect();
                    String[] filters = {"PET_ACT_INFO_" + userInfo.user_id,
                            "FOOT_INFO_" + userInfo.user_id,
                            "USER_REFRESH_" + userInfo.user_id,
                            "MARKER_REFRESH_" + userInfo.user_id};
                    mqttClient.subscribe(filters);
                    mqttClient.setCallback(new MqttCallback() {
                        @Override
                        public void connectionLost(Throwable throwable) {
                            Debug.showDebug("MQTTService ===== Connection Lost ===== " + throwable.toString());
                        }

                        @Override
                        public void messageArrived(String s, MqttMessage mqttMessage) throws Exception {
                            Debug.showDebug("---------------------------------------->> " + s);
                            if (nvMap == null || !isMapInit) return;
                            if (s.startsWith("PET_ACT_INFO_")) {
//                        Debug.showDebug("---------------------------------------->> " + mqttMessage.toString());
//                                Gson gson = new Gson();
//                                NetworkData actInfo = gson.fromJson(mqttMessage.toString(), NetworkData.class);
//                                if (actInfo != null && actInfo.state.equals("arrive")) {
//                                    baseActivity.runOnUiThread(new Runnable() {
//                                        @Override
//                                        public void run() {
//                                            arrivePetShowPopup(actInfo);
//                                        }
//                                    });
//                                }
//                                else if (actInfo != null && actInfo.state.equals("ing")) {
//                                    baseActivity.runOnUiThread(new Runnable() {
//                                        @Override
//                                        public void run() {
//                                            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PET_SEND_ING_REFRESH, actInfo));
//                                            settingActPath(actInfo);
//                                            mainActivity.notificationPermissionCheckStart(actInfo.smile_image_path_no_bg);
//                                        }
//                                    });
//                                }
//
//                                baseActivity.runOnUiThread(new Runnable() {
//                                    @Override
//                                    public void run() {
//                                        if (actInfo != null) {
//                                            if (ingActionList != null) {
//                                                for (int cnt = 0; cnt < ingActionList.size(); cnt++) {
//                                                    if (ingActionList.get(cnt).act_id.equals(actInfo.act_id)) {
//                                                        ingActionList.set(cnt, actInfo);
//                                                        break;
//                                                    }
//                                                }
//                                            }
//                                            ingPetAdapter.notifyDataSetChanged();
//                                        }
//                                    }
//                                });

                            } else if (s.startsWith("MARKER_REFRESH_")) {
                                Debug.showDebug("---------------------->>MARKER_REFRESH_");
                                Gson gson = new Gson();
                                NetworkData markerInfo = gson.fromJson(mqttMessage.toString(), NetworkData.class);
                                Marker checkMarker = findMarker(markerInfo);
                                if (checkMarker != null) {
                                    Debug.showDebug("---------------------->>마커업데이트");
                                    checkMarker.setTag(markerInfo);
                                }
                            } else if(s.startsWith("USER_REFRESH_")){
                                NetworkData params = new NetworkData();
                                params.func_type = "select";
                                callRetrofit.profile(NetworkConstant.PROFILE_SELECT, params);
                            }


                        }

                        @Override
                        public void deliveryComplete(IMqttDeliveryToken iMqttDeliveryToken) {
                            Debug.showDebug("MQTTService ===== Delivery Complete");
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    Debug.showDebug("------------------------------>" + e.toString());
                }
            }
        }).start();


    }


    private Set<String> arriveShowgActIds = null;

    private void arrivePetShowPopup(NetworkData actInfo) {
        if (actInfo == null) return;

        //펫보내기 경로 오버레이 및 펫 이미지 마커의 경우에는 사라지게함
        PathOverlay pathOverlay = findPathOverlay(actInfo);
        PathOverlay pathOverlay2 = findPathOverlay2(actInfo);
        Marker ingMarker = findIngMarker(actInfo);
        if (pathOverlay != null) pathOverlay.setMap(null);
        if (pathOverlay2 != null) pathOverlay2.setMap(null);
        if (ingMarker != null) ingMarker.setMap(null);

        Marker marker = findMarker(actInfo);

        if (marker != null) {

            NetworkData savedMarkerInfo = (NetworkData) marker.getTag();
            if (savedMarkerInfo != null && savedMarkerInfo.my_ing_act_info != null && savedMarkerInfo.my_ing_act_info.state.equals("finish"))
                return;

            // 현재 마커 정보에 활동 정보 저장
            NetworkData networkData = (NetworkData) marker.getTag();
            actInfo.name = networkData.name;
            actInfo.marker_type = networkData.marker_type;
            networkData.my_ing_act_info = actInfo;
            marker.setTag(networkData);

            if (!arriveShowgActIds.contains(actInfo.act_id)) {
                arriveShowgActIds.add(actInfo.act_id);

                if (binding.viewPetPointPopup.getVisibility() == View.GONE) {
                    bottomPopupInit();
                    binding.viewPetPointPopup.open(actInfo);
                    double lat1 = marker.getPosition().latitude;
                    double lon1 = marker.getPosition().longitude;
                    if (lat1 > 0 && lon1 > 0) {
                        moveCamera(lat1, lon1);
                    }
                }

            }
            // 도착마커 체크
            arriveMarker(marker, null);
        }

    }

    private void shopMarker(NetworkData info) {
        // 이미지를 비동기로 다운로드하고 마커에 설정
        Picasso.get().load(info.store_logo_file_url).into(new Target() {
            @Override
            public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom from) {
                ViewPointMarkerAdBinding basicBinding = ViewPointMarkerAdBinding.inflate(getLayoutInflater());
                AppCompatImageView imgLogoShop = basicBinding.imgLogoShop;
                imgLogoShop.setImageBitmap(bitmap);

                Marker marker1 = new Marker();
                double lat = Double.parseDouble(info.latitude);
                double lon = Double.parseDouble(info.longitude);
                marker1.setPosition(new LatLng(lat, lon));
                marker1.setTag(info);
                marker1.setIcon(OverlayImage.fromView(basicBinding.getRoot()));
                existingMarkerIds.add(info.marker_id);  // 마커 ID 저장

                marker1.setMap(nvMap);
                marker1.setOnClickListener(overlay -> {
                    Marker clickedMarker = (Marker) overlay;
                    NetworkData item = (NetworkData) clickedMarker.getTag();
                    NetworkData actInfo = item.my_ing_act_info;
                    if (actInfo != null && actInfo.state.equals("arrive")) {
                        bottomPopupInit();
                        binding.viewPetPointPopup.open(actInfo);
                        double lat1 = TextUtil.getStringToDouble(item.latitude, 0);
                        double lon1 = TextUtil.getStringToDouble(item.longitude, 0);
                        if (lat1 > 0 && lon1 > 0) {
                            moveCamera(lat1, lon1);
                        }
                    } else {
                        binding.viewSendPetPopup.open(item);
                        handleMarkerClick(clickedMarker, true);
                    }
                    // 클릭 이벤트 처리
                    return true;
                });
                if (markers == null) markers = new ArrayList<>();
                markers.add(marker1);  // markers 리스트에 추가

            }

            @Override
            public void onBitmapFailed(Exception e, Drawable errorDrawable) {
                // 에러 처리
            }

            @Override
            public void onPrepareLoad(Drawable placeHolderDrawable) {
                // 로딩 준비 중 처리
            }
        });
    }


    private void arriveMarker(Marker marker, NetworkData info) {
        NetworkData markerInfo = (marker == null) ? info : (NetworkData) marker.getTag();
        Debug.showDebug("---->도착 마커 찾음2");
        if (markerInfo == null) return;

        NetworkData actInfo = markerInfo.my_ing_act_info;
        Debug.showDebug("---->도착 마커 찾음3");
        if (actInfo == null) return;
        Debug.showDebug("---->도착 마커 찾음4 : "+actInfo.state);
        if (!actInfo.state.equals("arrive")) return;

        Debug.showDebug("-------------------------->>" + actInfo.smile_image_path_no_bg);
        // 이미지를 비동기로 다운로드하고 마커에 설정
        Picasso.get().load(actInfo.smile_image_path_no_bg).into(new Target() {
            @Override
            public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom from) {
                if(!isAdded())return;

                ViewBinding viewBinding = null;
                if(markerInfo.marker_type.equals("basic")){
                    ViewPointMarkerArriveBinding basicBinding = ViewPointMarkerArriveBinding.inflate(getLayoutInflater());
                    AppCompatTextView pointText = basicBinding.txtMarkerPoint;
                    AppCompatImageView imgMarkerBg = basicBinding.imgMarkerBg;

                    FrameLayout llMarkerBasic = basicBinding.llMarkerBasic;
                    FrameLayout llMarkerBasicChristmas = basicBinding.llMarkerBasicChristmas;

                    llMarkerBasic.setVisibility(View.GONE);
                    llMarkerBasicChristmas.setVisibility(View.GONE);
                    if(ProjectManager.isChristmasBell(markerInfo)){
                        llMarkerBasicChristmas.setVisibility(View.VISIBLE);
                        imgMarkerBg.setBackgroundResource(R.drawable.img_christmasbell_icon);
                    }else{
                        llMarkerBasic.setVisibility(View.VISIBLE);
                        imgMarkerBg.setBackgroundResource(ProjectManager.getPointMarkerBg(markerInfo.point));
                        pointText.setText(markerInfo.point);
                    }


                    AppCompatImageView imgPet = basicBinding.imgPet;
                    imgPet.setImageBitmap(bitmap);
                    viewBinding = basicBinding;
                }else{
                    adMarker(marker,info,"arrive",bitmap);
                    return;
                }


                Marker checkMarker = findMarker(info);
                if (checkMarker != null) {
                    NetworkData checkMarkerInfo = (NetworkData) checkMarker.getTag();
                    if(checkMarkerInfo == null)return;
                    NetworkData checkMyActInfo = checkMarkerInfo.my_ing_act_info;
                    if (checkMyActInfo.state.equals("arrive")) return;
                }

                if (marker == null) {
                    Debug.showDebug("------------------------>> 도착 마커뷰 새로 그리기");
                    Marker marker1 = new Marker();
                    double lat = Double.parseDouble(markerInfo.latitude);
                    double lon = Double.parseDouble(markerInfo.longitude);
                    marker1.setPosition(new LatLng(lat, lon));
                    marker1.setTag(markerInfo);
                    marker1.setIcon(OverlayImage.fromView(viewBinding.getRoot()));
                    existingMarkerIds.add(markerInfo.marker_id);  // 마커 ID 저장

                    marker1.setMap(nvMap);
                    marker1.setOnClickListener(overlay -> {
                        bottomPopupInit();
                        Marker clickedMarker = (Marker) overlay;
                        NetworkData item = (NetworkData) clickedMarker.getTag();
                        if (item!=null && item.my_today_act_yn.equals("n")) {

                            NetworkData actInfo = item.my_ing_act_info;
                            if (actInfo != null && actInfo.state.equals("arrive")) {
                                bottomPopupInit();
                                actInfo.name = item.name;
                                actInfo.marker_type = item.marker_type;
                                binding.viewPetPointPopup.open(actInfo);
                                double lat1 = TextUtil.getStringToDouble(item.latitude, 0);
                                double lon1 = TextUtil.getStringToDouble(item.longitude, 0);
                                if (lat1 > 0 && lon1 > 0) {
                                    moveCamera(lat1, lon1);
                                }
                            } else {
                                binding.viewSendPetPopup.open(item);
                                handleMarkerClick(clickedMarker, true);
                            }
                        }
                        // 클릭 이벤트 처리
                        return true;
                    });

                    if (markers == null) markers = new ArrayList<>();
                    markers.add(marker1);  // markers 리스트에 추가

                    if (pushInfo != null) {
                        NetworkData markerInfo = (NetworkData) marker1.getTag();
                        if (markerInfo != null) {
                            NetworkData myIngActInfo = markerInfo.my_ing_act_info;
                            if (myIngActInfo != null) {
                                if (pushInfo.push_type.equals("main")) {
                                    if (myIngActInfo.state.equals("arrive") && myIngActInfo.act_id.equals(pushInfo.refer_id)) {
                                        pushInfo = null;
                                        new Handler().postDelayed(new Runnable() {
                                            @Override
                                            public void run() {
                                                bottomPopupInit();
                                                myIngActInfo.name = markerInfo.name;
                                                myIngActInfo.marker_type = markerInfo.marker_type;
                                                binding.viewPetPointPopup.open(myIngActInfo);
                                                double lat1 = TextUtil.getStringToDouble(markerInfo.latitude, 0);
                                                double lon1 = TextUtil.getStringToDouble(markerInfo.longitude, 0);
                                                if (lat1 > 0 && lon1 > 0) {
                                                    moveCamera(lat1, lon1);
                                                }
                                            }
                                        }, 300);
                                    } else if (myIngActInfo.state.equals("ing") && myIngActInfo.act_id.equals(pushInfo.refer_id)) {
                                        pushInfo = null;
                                        new Handler().postDelayed(new Runnable() {
                                            @Override
                                            public void run() {
                                                petSendingPopupShow(myIngActInfo,true);
                                            }
                                        }, 300);
                                    }

                                } else if (pushInfo.push_type.equals("main_point")) {
                                    if (myIngActInfo.state.equals("arrive") && markerInfo.marker_id.equals(pushInfo.refer_id)) {
                                        pushInfo = null;
                                        new Handler().postDelayed(new Runnable() {
                                            @Override
                                            public void run() {
                                                bottomPopupInit();
                                                binding.viewPetPointPopup.open(myIngActInfo);
                                                double lat1 = TextUtil.getStringToDouble(markerInfo.latitude, 0);
                                                double lon1 = TextUtil.getStringToDouble(markerInfo.longitude, 0);
                                                if (lat1 > 0 && lon1 > 0) {
                                                    moveCamera(lat1, lon1);
                                                }
                                            }
                                        }, 300);
                                    } else if (myIngActInfo.state.equals("ing") && markerInfo.marker_id.equals(pushInfo.refer_id)) {
                                        pushInfo = null;
                                        new Handler().postDelayed(new Runnable() {
                                            @Override
                                            public void run() {
                                                petSendingPopupShow(myIngActInfo,true);
                                            }
                                        }, 300);
                                    }
                                }

                            }
                        }
                    }


                } else {
                    Debug.showDebug("------------------------>> 도착 마커뷰만 그리기");
                    marker.setIcon(OverlayImage.fromView(viewBinding.getRoot()));

                }

            }

            @Override
            public void onBitmapFailed(Exception e, Drawable errorDrawable) {
                // 에러 처리
            }

            @Override
            public void onPrepareLoad(Drawable placeHolderDrawable) {
                // 로딩 준비 중 처리
            }
        });
    }

    private List<Target> imageTargets = new ArrayList<>();

    private void adMarker(Marker marker, NetworkData info,String type,Bitmap bm) {
        Debug.showDebug("------------------------------>> 광고 마커 그리기 시작");
        NetworkData markerInfo = (marker == null) ? info : (NetworkData) marker.getTag();
        if (markerInfo == null) return;


        Target target = new Target() {
            @Override
            public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom from) {
                Debug.showDebug("------------------------------>> onBitmapLoaded");
                if(!isAdded())return;

                ViewBinding viewBinding = null;
                if(type.equals("arrive")){
                    ViewPointMarkerArriveAdBinding basicBinding = ViewPointMarkerArriveAdBinding.inflate(getLayoutInflater());
                    AppCompatImageView imgPet = basicBinding.imgPet;
                    AppCompatImageView imgLogoShop = basicBinding.imgLogoShop;
                    imgPet.setImageBitmap(bm);
                    imgLogoShop.setImageBitmap(bitmap);
                    viewBinding = basicBinding;
                }
                else if(type.equals("select")){
                    ViewPointMarkerAdSelectBinding adSelectBinding = ViewPointMarkerAdSelectBinding.inflate(getLayoutInflater());
                    /*광고마커 매장 로고 설정*/
                    AppCompatImageView imgPet = adSelectBinding.imgLogoShop;
                    imgPet.setImageBitmap(bitmap);
                    viewBinding = adSelectBinding;
                }else{
                    /*광고마커 뷰 가져오기*/
                    ViewPointMarkerAdBinding adBinding = ViewPointMarkerAdBinding.inflate(getLayoutInflater());

                    /*포인트이미지, 문구생성*/
                    AppCompatTextView txtPointValue = adBinding.txtPointValue;
                    AppCompatImageView imgPointValue = adBinding.imgPointValue;

                    int personPoint  = TextUtil.getStringToInt(markerInfo.person_point,0);
                    int petPoint = TextUtil.getStringToInt(markerInfo.pet_point,0);
                    int benefitPoint = personPoint + petPoint;

                    int maxPerson = TextUtil.getStringToInt(markerInfo.max_person,0);
                    int maxPet = TextUtil.getStringToInt(markerInfo.max_pet,0);

                    int petActCount = TextUtil.getStringToInt(markerInfo.pet_act_count,0);
                    int userActCount = TextUtil.getStringToInt(markerInfo.user_act_count,0);

                    int remainPetCount= maxPet - petActCount;
                    int remainUserCount = maxPerson - userActCount;
                    if(remainUserCount<10){
                        imgPointValue.setBackgroundResource(R.drawable.icon_time);
                        txtPointValue.setText("잔여 "+TextUtil.makeStringWithComma(""+remainUserCount,false)+"명");
                    }else if(remainPetCount<10){
                        imgPointValue.setBackgroundResource(R.drawable.icon_time);
                        txtPointValue.setText("잔여 "+TextUtil.makeStringWithComma(""+remainPetCount,false)+"명");
                    }else{
                        imgPointValue.setBackgroundResource(R.drawable.img_point_ad);
                        txtPointValue.setText(TextUtil.makeStringWithComma(""+benefitPoint,false));
                    }
                    /*광고마커 매장 로고 설정*/
                    AppCompatImageView imgPet = adBinding.imgLogoShop;
                    imgPet.setImageBitmap(bitmap);
                    viewBinding = adBinding;
                }







                if (marker == null) {
                    Debug.showDebug("------------------------>> 현재 지도에 없는 마커이기 때문에 마커를 로드");

                    Marker marker1 = new Marker();
                    double lat = Double.parseDouble(markerInfo.latitude);
                    double lon = Double.parseDouble(markerInfo.longitude);
                    marker1.setPosition(new LatLng(lat, lon));
                    marker1.setTag(markerInfo);
                    marker1.setIcon(OverlayImage.fromView(viewBinding.getRoot()));
                    existingMarkerIds.add(markerInfo.marker_id);  // 마커 ID 저장

                    marker1.setMap(nvMap);
                    marker1.setOnClickListener(overlay -> {

                        bottomPopupInit();
                        Marker clickedMarker = (Marker) overlay;
                        NetworkData item = (NetworkData) clickedMarker.getTag();
                        NetworkData actInfo = item.my_ing_act_info;
                        if (actInfo != null && actInfo.state.equals("arrive")) {
                            binding.viewPetPointPopup.open(actInfo);
                            double lat1 = TextUtil.getStringToDouble(item.latitude, 0);
                            double lon1 = TextUtil.getStringToDouble(item.longitude, 0);
                            if (lat1 > 0 && lon1 > 0) {
                                moveCamera(lat1, lon1);
                            }
                        }
                        else if(actInfo!=null && actInfo.state.equals("ing")){
                            binding.viewSendingPetPopup.open(item);
                            handleMarkerClick(clickedMarker, true);
                        }
                        else {
                            binding.viewSendAdPopup.setBaseActivity(baseActivity);
                            binding.viewSendAdPopup.open(item);
                            handleMarkerClick(clickedMarker, true);
                        }
                        return true;
                    });

                    if (markers == null) markers = new ArrayList<>();
                    markers.add(marker1);  // markers 리스트에 추가
//                    new Handler().postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//                            marker1.setMap(nvMap);
//                        }
//                    },2000);
//                    baseActivity.runOnUiThread(new Runnable() {
//                        @Override
//                        public void run() {
//                            marker1.setMap(nvMap);
//                        }
//                    });





                } else {
                    Debug.showDebug("------------------------>> 도착 마커뷰만 그리기");
                    marker.setIcon(OverlayImage.fromView(viewBinding.getRoot()));

                }
                imageTargets.remove(this);  // Target 객체 제거

            }

            @Override
            public void onBitmapFailed(Exception e, Drawable errorDrawable) {
                // 에러 처리
                Debug.showDebug("------------------------------>> onBitmapFailed");
            }

            @Override
            public void onPrepareLoad(Drawable placeHolderDrawable) {
                // 로딩 준비 중 처리
                Debug.showDebug("------------------------------>> onPrepareLoad");
            }
        };

        // Target 객체를 리스트에 추가해 강한 참조 유지
        imageTargets.add(target);
        /*이미지를 비동기로 다운로드하고 마커에 설정*/
        Picasso.get().load(markerInfo.store_logo_file_url).transform(new CircleTransform()).into(target);
    }


    private void ingMarker(Marker marker) {
        if(!isAdded())return;
        Debug.showDebug("---------------------------->> FINISH MARKER");
        if (marker != null) {
            NetworkData info = (NetworkData) marker.getTag();
            if(!info.marker_type.equals("ad")){
                Debug.showDebug("---------------------------->> FINISH MARKER1");
                // 기존 선택된 마커를 기본 뷰로 복원
                ViewPointMarkerSelectBinding selectBinding = ViewPointMarkerSelectBinding.inflate(getLayoutInflater());
                FrameLayout llMarkerBasic = ((ViewPointMarkerSelectBinding) selectBinding).llMarkerBasic;
                FrameLayout llMarkerBasicChristmas = ((ViewPointMarkerSelectBinding) selectBinding).llMarkerBasicChristmas;

                AppCompatTextView pointText = ((ViewPointMarkerSelectBinding) selectBinding).txtMarkerPoint;
                AppCompatImageView imgMarkerBg = ((ViewPointMarkerSelectBinding) selectBinding).imgMarkerBg;

                llMarkerBasicChristmas.setVisibility(View.GONE);
                llMarkerBasic.setVisibility(View.GONE);
                if(ProjectManager.isChristmasBell(info)){
                    llMarkerBasicChristmas.setVisibility(View.VISIBLE);
                }else{
                    llMarkerBasic.setVisibility(View.VISIBLE);
                    pointText.setText(info.point);
                    imgMarkerBg.setBackgroundResource(ProjectManager.getPointMarkerBg(info.point));
                }


                marker.setIcon(OverlayImage.fromView(selectBinding.getRoot()));
            }else{
                adMarker(marker,null,"init",null);
            }

        }
    }

    private void finishMarker(Marker marker) {
        if(!isAdded())return;
        Debug.showDebug("---------------------------->> FINISH MARKER");
        if (marker != null) {
            NetworkData info = (NetworkData) marker.getTag();
            if(!info.marker_type.equals("ad")){
                Debug.showDebug("---------------------------->> FINISH MARKER1");
                // 기존 선택된 마커를 기본 뷰로 복원
                ViewPointMarkerFinishBinding basicBinding = ViewPointMarkerFinishBinding.inflate(getLayoutInflater());
                AppCompatTextView pointText = ((ViewPointMarkerFinishBinding) basicBinding).txtMarkerPoint;
                AppCompatImageView imgMarkerBgFinish = ((ViewPointMarkerFinishBinding) basicBinding).imgMarkerBgFinish;

                if(ProjectManager.isChristmasBell(info)){
                    imgMarkerBgFinish.setBackgroundResource(R.drawable.ic_main_christmasbell_disable);
                }else{
                    pointText.setText(info.point);
                    imgMarkerBgFinish.setBackgroundResource(ProjectManager.getPointMarkerFinishBg(info.point));
                }


                marker.setIcon(OverlayImage.fromView(basicBinding.getRoot()));
            }else{
                adMarker(marker,null,"init",null);
            }

        }
    }


    private Marker findIngMarker(NetworkData info) {
        Marker selectMarker = null;
        if (ingMarkers != null && ingMarkers.size() > 0) {
            for (Marker m : ingMarkers) {
                NetworkData tagInfo = (NetworkData) m.getTag();
                if (tagInfo.act_id.equals(info.act_id)) {
                    selectMarker = m;
                    break;
                }
            }
        }
        return selectMarker;
    }

    private Marker findMarker(NetworkData info) {
        try {
            Marker selectMarker = null;
            if (markers != null && markers.size() > 0) {
                for (Marker m : markers) {
                    NetworkData tagInfo = (NetworkData) m.getTag();
                    if (tagInfo != null
                            && !TextUtil.isNull(tagInfo.marker_id) && tagInfo.marker_id.equals(info.marker_id)) {
                        selectMarker = m;
                        break;
                    }
                }
            }
            return selectMarker;
        } catch (Exception err) {
            return null;
        }

    }


    private PathOverlay findPathOverlay(NetworkData info) {
        PathOverlay selectPathOverlay = null;
        if (pathOverlays != null && pathOverlays.size() > 0) {
            for (PathOverlay p : pathOverlays) {
                NetworkData tagInfo = (NetworkData) p.getTag();
                if (tagInfo.act_id.equals(info.act_id)) {
                    selectPathOverlay = p;
                    break;
                }
            }
        }
        return selectPathOverlay;
    }

    private PathOverlay findPathOverlay2(NetworkData info) {
        PathOverlay selectPathOverlay = null;
        if (pathOverlayPasss != null && pathOverlayPasss.size() > 0) {
            for (PathOverlay p : pathOverlayPasss) {
                NetworkData tagInfo = (NetworkData) p.getTag();
                if (tagInfo.act_id.equals(info.act_id)) {
                    selectPathOverlay = p;
                    break;
                }
            }
        }
        return selectPathOverlay;
    }

    private Set<String> ingShowgActIds = new HashSet<>();
    private ArrayList<PathOverlay> pathOverlays;
    private ArrayList<PathOverlay> pathOverlayPasss;
    private ArrayList<Marker> pathMarkers;

    private void settingActPath(NetworkData actInfo) {

        try {
            PathOverlay path = findPathOverlay(actInfo);
            if (path != null) {
                path.setMap(null);
                pathOverlays.remove(path);
            }

            //
            int currentPos = TextUtil.getStringToInt(actInfo.path_current_position, 0);

            if (currentPos >= 0) {
                Marker marker = findMarker(actInfo);
                if(marker!=null){
                    NetworkData markerInfo = (NetworkData) marker.getTag();
                    if(markerInfo!=null){
                        markerInfo.my_ing_act_info = actInfo;
                        marker.setTag(markerInfo);
                    }


                }

                // 진행 시작시 최초1회만 진행 팝업 노출되게 하기위해
                if (currentPos >= actInfo.path_list.size()) currentPos = actInfo.path_list.size() - 1;
                NetworkData selectPathInfo = actInfo.path_list.get(currentPos);
                double lat = TextUtil.getStringToDouble(selectPathInfo.latitude, 0);
                double lon = TextUtil.getStringToDouble(selectPathInfo.longitude, 0);
                LatLng latLng = new LatLng(lat, lon);
                addMarkerWithRemoteImage(actInfo, latLng);
                if (currentPos == 0 && !ingShowgActIds.contains(actInfo.act_id)) {
                    ingShowgActIds.add(actInfo.act_id);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            bottomPopupInit();
                            petSendingPopupShow(actInfo,false);
                        }
                    }, 1000);
                }
            }

            path = new PathOverlay();
            path.setTag(actInfo);
            path.setWidth((int) (5 * DefineUtil.DESTINY));
            path.setColor(Color.parseColor(actInfo.main_color));
            path.setOutlineColor(Color.parseColor(actInfo.main_color));

//        path.setPassedColor(Color.GRAY);
//        path.setPatternImage(OverlayImage.fromResource(R.drawable.path_pattern));
//        path.setPatternInterval(10);

            LatLngBounds.Builder builder = new LatLngBounds.Builder();
            List<LatLng> coords = new ArrayList<LatLng>();
            if (actInfo.path_list.size() > 0) {
                for (int cnt = 0; cnt < currentPos; cnt++) {
                    NetworkData item = actInfo.path_list.get(cnt);
                    double lat = Double.parseDouble(item.latitude);
                    double lon = Double.parseDouble(item.longitude);
                    LatLng latLng = new LatLng(lat, lon);
                    coords.add(latLng);
                    builder.include(latLng);
                }
            }
            if (coords != null && coords.size() > 2) {
                path.setCoords(coords);
                path.setMap(nvMap);
                if (pathOverlays == null) pathOverlays = new ArrayList<>();
                pathOverlays.add(path);
            }


            PathOverlay path2 = findPathOverlay2(actInfo);
            if (path2 != null) {
                path2.setMap(null);
                pathOverlayPasss.remove(path2);
            }


            Drawable roundDotDrawable = createRoundDotDrawable(Color.parseColor(actInfo.main_color));
            Bitmap patternBitmap = drawableToBitmap(roundDotDrawable);

            path2 = new PathOverlay();
            path2.setTag(actInfo);
            path2.setWidth((int) (15 * DefineUtil.DESTINY));
            path2.setColor(Color.TRANSPARENT);
            path2.setOutlineColor(Color.TRANSPARENT);


//        path.setPassedColor(Color.GRAY);
            path2.setPatternImage(OverlayImage.fromBitmap(patternBitmap));
            path.setPatternInterval(3);

            builder = new LatLngBounds.Builder();
            coords = new ArrayList<LatLng>();
            if (actInfo.path_list!=null && actInfo.path_list.size() > 0) {
                for (int cnt = currentPos; cnt < actInfo.path_list.size(); cnt++) {
                    if(cnt<actInfo.path_list.size()-1){
                        NetworkData item = actInfo.path_list.get(cnt);
                        double lat = Double.parseDouble(item.latitude);
                        double lon = Double.parseDouble(item.longitude);
                        LatLng latLng = new LatLng(lat, lon);
                        coords.add(latLng);
                        builder.include(latLng);
                    }

                }
            }

            if (coords.size() > 2) {
                path2.setCoords(coords);
                path2.setMap(nvMap);
                if (pathOverlayPasss == null) pathOverlayPasss = new ArrayList<>();
                pathOverlayPasss.add(path2);
            }
        }catch (Exception err){};



    }

    // 라운드 점 모양의 Drawable을 생성하는 메서드
    private Drawable createRoundDotDrawable(int color) {
        ShapeDrawable drawable = new ShapeDrawable(new OvalShape());
        drawable.setIntrinsicWidth((int) (DefineUtil.DESTINY * 10));  // 점의 너비
        drawable.setIntrinsicHeight((int) (DefineUtil.DESTINY * 12)); // 점의 높이
        drawable.getPaint().setColor(color);  // 점의 색상 설정
        return drawable;
    }

    // Drawable을 Bitmap으로 변환하는 메서드
    private Bitmap drawableToBitmap(Drawable drawable) {
        Bitmap bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmap;
    }


    private ArrayList<Marker> ingMarkers;
    private HashMap<String, NetworkData> actInfoMap = new HashMap<>();

    // Glide로 원격지에서 이미지 다운로드 후 마커에 적용하는 메서드
    private void addMarkerWithRemoteImage(NetworkData actInfo, LatLng position) {
        try {
            double preLat = 0;
            double preLng= 0;
            Marker marker = findIngMarker(actInfo);
            if (marker != null){
                marker.setMap(null);
                preLat = marker.getPosition().latitude;
                preLng = marker.getPosition().longitude;
            }
            else {
                marker = new Marker();
                if (ingMarkers == null) ingMarkers = new ArrayList<>();
                ingMarkers.add(marker);
            }

            marker.setPosition(position);
            marker.setTag(actInfo);
            NetworkData savedActInfo = actInfoMap.get(actInfo.act_id);
            if (savedActInfo != null && savedActInfo.bitmapPet != null) {
                ViewIngPetMarkerBinding petMarkerBinding = ViewIngPetMarkerBinding.inflate(getLayoutInflater());
                petMarkerBinding.imgPet.setImageBitmap(savedActInfo.bitmapPet);
                marker.setIcon(OverlayImage.fromView(petMarkerBinding.getRoot()));
                marker.setMap(nvMap);
                marker.setOnClickListener(overlay -> {

                    bottomPopupInit();
                    Marker clickedMarker = (Marker) overlay;
                    NetworkData item = (NetworkData) clickedMarker.getTag();
                    petSendingPopupShow(item,true);
                    // 클릭 이벤트 처리
                    return true;
                });
                markerAnimation(preLat,preLng,marker);
            } else {
                // 이미지를 비동기로 다운로드하고 마커에 설정
                Marker finalMarker = marker;
                double finalPreLat = preLat;
                double finalPreLng = preLng;
                Picasso.get().load(actInfo.basic_image_path_no_bg).into(new Target() {
                    @Override
                    public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom from) {
                        if(isAdded()){
                            actInfo.bitmapPet = bitmap;
                            actInfoMap.put(actInfo.act_id, actInfo);
                            ViewIngPetMarkerBinding petMarkerBinding = ViewIngPetMarkerBinding.inflate(getLayoutInflater());
                            petMarkerBinding.imgPet.setImageBitmap(bitmap);
                            finalMarker.setIcon(OverlayImage.fromView(petMarkerBinding.getRoot()));
                            finalMarker.setMap(nvMap);
                            finalMarker.setOnClickListener(overlay -> {

                                bottomPopupInit();
                                Marker clickedMarker = (Marker) overlay;
                                NetworkData item = (NetworkData) clickedMarker.getTag();
                                petSendingPopupShow(item,true);
                                // 클릭 이벤트 처리
                                return true;
                            });
                            markerAnimation(finalPreLat, finalPreLng,finalMarker);
                        }
                    }

                    @Override
                    public void onBitmapFailed(Exception e, Drawable errorDrawable) {
                        // 에러 처리
                    }

                    @Override
                    public void onPrepareLoad(Drawable placeHolderDrawable) {
                        // 로딩 준비 중 처리
                    }
                });
            }
        } catch (Exception err) {

        }


    }

    private void markerAnimation(double preLat, double preLon, Marker marker) {
        if (preLat > 0 && preLon > 0) {
            // 애니메이션 시작 위치
            LatLng startPosition = new LatLng(preLat, preLon);
            // 애니메이션 종료 위치
            LatLng endPosition = marker.getPosition();

            // 애니메이션 시간
            long duration = 1000;

            // 애니메이션 속성
            PropertyValuesHolder positionHolder = PropertyValuesHolder.ofObject(
                    "position",
                    new LatLngEvaluator(),
                    startPosition,
                    endPosition);

            // 애니메이션 객체 생성
            ValueAnimator animator = ValueAnimator.ofPropertyValuesHolder(positionHolder);

            // 애니메이션 시간 설정
            animator.setDuration(duration);

            // 애니메이션 리스너 설정
            animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    marker.setPosition((LatLng) animation.getAnimatedValue());
                }
            });

            // 애니메이션 시작
            animator.start();
        }
    }

    public class LatLngEvaluator implements TypeEvaluator<LatLng> {
        @Override
        public LatLng evaluate(float fraction, LatLng startValue, LatLng endValue) {
            double lat = startValue.latitude + fraction * (endValue.latitude - startValue.latitude);
            double lng = startValue.longitude + fraction * (endValue.longitude - startValue.longitude);
            return new LatLng(lat, lng);
        }
    }

    private LocationManager locationManager;

    // GPS 및 네트워크 위치 제공자 상태를 한번에 체크하는 메서드
    private boolean checkLocationProvidersStatus() {
        if(locationManager ==null)        locationManager = (LocationManager)baseActivity. getSystemService(Context.LOCATION_SERVICE);

        boolean isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        boolean isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

        // 위치 제공자 상태에 따라 메시지 출력
        if (!isGpsEnabled && !isNetworkEnabled) {
            baseActivity.showAlertSelect(new DialogListener() {
                                             @Override
                                             public void onSendDlgData(DlgData dlgData) {
                                                 if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                                                     baseActivity.checkLocationSetting();
                                                 }
                                             }
                                         },"취소","확인",
                    "알림",
                    "휴대폰 위치 옵션을 켜야 펫을 보낼 수 있어요.\n위치 옵션을 켜주세요!",null);


            return false;
        }

        return true;
    }


    private void checkInitSkinRewordPopup(){
        Debug.showDebug("------------------checkInitSkinRewordPopup");
        DlgInitSkinReword dlgInitSkinReword = new DlgInitSkinReword();
        dlgInitSkinReword.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData) {
                if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                    NetworkData params = new NetworkData();
                    params.func_type = "init_skin_reword";
                    callRetrofit.profile(NetworkConstant.PROFILE_INIT_SKIN_REWORD, params);
                }
            }
        });
        baseActivity.dialogShow(dlgInitSkinReword, "DLG_INIT_SKIN_REWORD");
    }
    private void checkInitSkinRewordCompletePopup(NetworkData rewordInfo){
        DlgInitSkinRewordComplete dlgInitSkinRewordComplete = new DlgInitSkinRewordComplete();
        dlgInitSkinRewordComplete.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData) {
                if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                    baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_FRIEND_INVITE, null,false);
                }
            }
        },rewordInfo);
        baseActivity.dialogShow(dlgInitSkinRewordComplete, "DLG_INIT_SKIN_REWORD_COMPLETE");
    }

    /*금일 적립 가능 포인트 가져오기*/
    private void todayCheck(){

        NetworkData params = new NetworkData();
        params.func_type = "today_check";
        callRetrofit.main(NetworkConstant.MAIN_TODAY_CHECK,params);
    }


    private void showTodayCheck(int ablePoint){
        String toastMessage = "오늘 "+ablePoint+"P 더 받을 수 있어요. 포인트를 찾아보세요!";
        binding.txtToastMessage.setText(toastMessage);
        TextUtil.setTextViewColorPartial(binding.txtToastMessage, binding.txtToastMessage.getText().toString(), ""+ablePoint+"P", "#2cafac",DefineUtil.boldFont,false);

        binding.llCardTodayCheck.setVisibility(View.VISIBLE);
        Animation animation  = AnimationUtils.loadAnimation(baseActivity, R.anim.ani_fade_in2);
        binding.llCardTodayCheck.startAnimation(animation);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                hiddenTodayCheck();
            }
        },3000);

        String addAblePoint ="오늘 남은 지도 포인트 "+TextUtil.makeStringWithComma(""+ablePoint,false)+"P >";
        binding.txtRemainPoint.setText(addAblePoint);

    }

    private void hiddenTodayCheck(){
        if(binding.llCardTodayCheck.getVisibility() == View.VISIBLE){
            Animation animation  = AnimationUtils.loadAnimation(baseActivity, R.anim.ani_fade_out2);
            animation.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {

                }

                @Override
                public void onAnimationEnd(Animation animation) {
                    binding.llCardTodayCheck.setVisibility(View.GONE);
                }

                @Override
                public void onAnimationRepeat(Animation animation) {

                }
            });
            binding.llCardTodayCheck.startAnimation(animation);
        }
    }



    /*광고뷰 관련*/
// SendAdPopupView가 접힌 상태에서의 ConstraintSet 설정
    private void setCollapsedConstraints() {
        ConstraintSet constraintSet = new ConstraintSet();
        constraintSet.clone(binding.constraintLayout);

        // 접힌 상태 설정
        constraintSet.connect(R.id.viewSendAdPopup, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START);
        constraintSet.connect(R.id.viewSendAdPopup, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END);
        constraintSet.connect(R.id.viewSendAdPopup, ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM);
        constraintSet.constrainWidth(R.id.viewSendAdPopup, ConstraintSet.MATCH_CONSTRAINT);
        constraintSet.constrainHeight(R.id.viewSendAdPopup, ConstraintSet.WRAP_CONTENT);

        constraintSet.applyTo(binding.constraintLayout);
    }

    // SendAdPopupView가 펼쳐진 상태에서의 ConstraintSet 설정
    private void setExpandedConstraints() {
        ConstraintSet constraintSet = new ConstraintSet();
        constraintSet.clone(binding.constraintLayout);

        // 펼쳐진 상태 설정
        constraintSet.connect(R.id.viewSendAdPopup, ConstraintSet.TOP, R.id.llTop, ConstraintSet.BOTTOM);
        constraintSet.connect(R.id.viewSendAdPopup, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START);
        constraintSet.connect(R.id.viewSendAdPopup, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END);
        constraintSet.connect(R.id.viewSendAdPopup, ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM);
        constraintSet.constrainWidth(R.id.viewSendAdPopup, ConstraintSet.MATCH_CONSTRAINT);
        constraintSet.constrainHeight(R.id.viewSendAdPopup, ConstraintSet.MATCH_CONSTRAINT);

        constraintSet.applyTo(binding.constraintLayout);
    }

    // 접기/펼치기 상태 변경 메서드
    private void togglePopupView(boolean isExpanded) {
        TransitionManager.beginDelayedTransition(binding.constraintLayout); // 애니메이션 추가

        if (isExpanded) {
            Debug.showDebug("------------------isExpanded");
            setExpandedConstraints(); // 펼친 상태 적용
        } else {
            Debug.showDebug("------------------isExpanded Nota");
            setCollapsedConstraints(); // 접힌 상태 적용
        }
        binding.constraintLayout.requestLayout(); // 강제 레이아웃 갱신
    }



    private NetworkData selectPointInfo;
    /*펫보내기 포인트 완료 팝업 노출*/
    private void showPointObtainPopup(NetworkData pointInfo){
        DlgPointObtainNew dlgPointObtain = new DlgPointObtainNew();
        dlgPointObtain.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData2) {
                if(dlgData2!=null && dlgData2.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                    todayCheck();
                }else if(dlgData2!=null && dlgData2.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                    if(ProjectManager.isDaro()){
                        ProjectManager.setDaroRewordAd(
                                baseActivity,
                                "8ce74931-f024-489f-843b-125e1baa9aff",
                                "moneyto_aos_rv",
                                new DaroRewardedAdLoaderListener() {
                                    @Override
                                    public void onAdLoadSuccess(@NonNull DaroRewardedAd ad, @NonNull DaroAdInfo daroAdInfo) {
                                        Debug.showDebug("rewarded - success");
                                        ad.setListener(new DaroRewardedAdListener() {
                                            @Override
                                            public void onShown(@NonNull DaroAdInfo daroAdInfo) {
                                                Debug.showDebug( "rewarded - onShown");
                                            }

                                            @Override
                                            public void onFailedToShow(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroAdDisplayFailError daroAdDisplayFailError) {
                                                Debug.showDebug( "rewarded - onFailedToShow");
                                                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
                                            }

                                            @Override
                                            public void onDismiss(@NonNull DaroAdInfo daroAdInfo) {
                                                Debug.showDebug( "rewarded - onDismiss");
                                                ad.destroy();
                                                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FINISH));
                                            }

                                            @Override
                                            public void onEarnedReward(@NonNull DaroAdInfo daroAdInfo, @NonNull DaroRewardedAd.DaroRewardedItem daroRewardedItem) {
                                                Debug.showDebug( "rewarded - onEarnedReward");
                                                // TODO: 여기에서 실제 리워드 지급 처리
                                            }

                                            @Override
                                            public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {

                                            }

                                            @Override
                                            public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {

                                            }
                                        });

                                        // user_id, custom_data 는 미리 선언된 String 이라고 가정했습니다.
                                        Daro.INSTANCE.setUserId(
                                                /* context = */ baseActivity,
                                                /* userId  = */ ProjectManager.getUserInfo().user_id
                                        );

                                        ad.setCustomData(ProjectManager.getUserInfo().user_id);
                                        ad.show(baseActivity);
                                    }

                                    @Override
                                    public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
                                        Debug.showDebug("rewarded - fail : " + daroAdLoadError.getMessage());
                                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.ALL_AD_FAIL));
                                    }
                                });

                    }else{
                        baseActivity.showInterstitialAd();
                    }

                }
            }
        }, pointInfo);
        if(!baseActivity.getSupportFragmentManager().isStateSaved()){
            if (getActivity() != null && !getActivity().isFinishing() && !getActivity().isDestroyed()) {
                baseActivity.dialogShow(dlgPointObtain, "DLG_POINT_OBTAIN");
            }
        }
    }

    /*펫보내기 포인트 최종 완료 팝업 노출*/
    private void showFinalPointObtainPopup(NetworkData pointInfo){
        DlgPointObtain dlgPointObtain = new DlgPointObtain();
        dlgPointObtain.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData2) {
                if(dlgData2!=null && dlgData2.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                    todayCheck();
                }
            }
        }, pointInfo);
        if(!baseActivity.getSupportFragmentManager().isStateSaved()){
            if (getActivity() != null && !getActivity().isFinishing() && !getActivity().isDestroyed()) {
                baseActivity.dialogShow(dlgPointObtain, "DLG_FINAL_POINT_OBTAIN");
            }
        }
    }


    private Timer timer;
    private void startTimer(){
        if(ingActionList == null)return;
        int ingCount = 0;
        for (NetworkData item: ingActionList){
            if(item.state.equals("ing")) ingCount++;
        }
        if(ingCount ==0){
            endTimer();
            return;
        }
        if(timer!=null){
            timer.cancel();
            timer = null;
        }

        timer = new Timer();
        TimerTask timerTask = new TimerTask() {
            @Override
            public void run() {
                // UI 업데이트는 메인 스레드에서 수행해야 하므로 Handler 사용
                baseActivity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        String currdate = TimeUtil.calToDateString(Calendar.getInstance(),"yyyy-MM-dd HH:mm:ss");
                        for (NetworkData info : ingActionList){
                            if(info.state.equals("ing")){
                                long remainTimeSecond = TimeUtil.differSec(info.end_expect_time, currdate);
//                                Debug.showDebug("------------------------remainTimeSecond>>"+ remainTimeSecond);
                                if(remainTimeSecond<=0){
                                    info.state = "arrive";
                                }else{
                                    int totalSecond = TextUtil.getStringToInt(info.total_second,-1);
                                    int pathCount = info.path_list.size();
                                    int currentPosition = (int) ((double) pathCount * remainTimeSecond / totalSecond);
                                    int pathCurrentPosition = pathCount - (int) Math.round(currentPosition);
                                    int pathTotalPosition = pathCount;
                                    info.path_current_position = ""+pathCurrentPosition;
                                    info.path_total_position = ""+pathTotalPosition;

//                                    Debug.showDebug("------------------------totalSecond>>"+ totalSecond);
//                                    Debug.showDebug("------------------------pathCount>>"+ pathCount);
//                                    Debug.showDebug("------------------------currentPosition>>"+ currentPosition);
                                }

                                if (info != null && info.state.equals("arrive")) {
                                    baseActivity.runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            arrivePetShowPopup(info);
                                        }
                                    });
                                }
                                else if (info != null && info.state.equals("ing")) {
                                    baseActivity.runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PET_SEND_ING_REFRESH, info));
                                            settingActPath(info);
                                            mainActivity.notificationPermissionCheckStart(info.smile_image_path_no_bg);
                                        }
                                    });
                                }
                                if (info != null) {
                                    if (ingActionList != null) {
                                        for (int cnt = 0; cnt < ingActionList.size(); cnt++) {
                                            if (ingActionList.get(cnt).act_id.equals(info.act_id)) {
                                                ingActionList.set(cnt, info);
                                                break;
                                            }
                                        }
                                    }
                                    ingPetAdapter.notifyDataSetChanged();
                                }
                            }




                        }

                    }
                });
            }
        };

        // 1초(1000ms)마다 TimerTask를 실행
        timer.schedule(timerTask, 0, 1000);
    }
    private void endTimer(){
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }


    /*포인트 상한선 안내 팝업*/
    private void showNoSendPetPopup(NetworkData info){
        DlgAlertNoSendPet dlgAlertNoSendPet = new DlgAlertNoSendPet();
        dlgAlertNoSendPet.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData) {
                if(dlgData == null) return;
                if(dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                    //EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PEDOMETER_GO));
                    baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MAP_POINT_MISSION, null,false);
                }
            }
        },info);
        baseActivity.dialogShow(dlgAlertNoSendPet,"DLG_ALERT_NO_SEND_PET");
    }


    DlgAdIng dlgAdIng =null;
    private void missionAdShow() {
        if(dlgAdIng ==null){
            dlgAdIng = new DlgAdIng();
            dlgAdIng.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            });
        }
        baseActivity.dialogShow(dlgAdIng, "DLG_AD_ING");
    }

    private void missionAdFinish() {
        if (dlgAdIng != null) {
            dlgAdIng.dismissAllowingStateLoss();
            dlgAdIng = null;
        }
    }

}



