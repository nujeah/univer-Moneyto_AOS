package com.univer.catchit.utils;





import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.LinearLayoutCompat;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.gson.Gson;
import com.naver.maps.geometry.LatLng;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.listener.AdLoadListener;
import com.univer.catchit.network.CallRetrofit;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.BuildConfig;
import com.univer.catchit.network.RetrofitClient;


import java.util.ArrayList;
import java.util.Calendar;

import droom.daro.core.adunit.DaroBannerAdUnit;
import droom.daro.core.adunit.DaroInterstitialAdUnit;
import droom.daro.core.adunit.DaroLightPopupAdUnit;
import droom.daro.core.adunit.DaroRewardedAdUnit;
import droom.daro.core.listener.DaroInterstitialAdLoaderListener;
import droom.daro.core.listener.DaroLightPopupAdListener;
import droom.daro.core.listener.DaroLightPopupAdLoaderListener;
import droom.daro.core.listener.DaroRewardedAdListener;
import droom.daro.core.listener.DaroRewardedAdLoaderListener;
import droom.daro.core.model.DaroAdDisplayFailError;
import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroLightPopupAd;
import droom.daro.core.model.DaroLightPopupAdOptions;
import droom.daro.loader.DaroInterstitialAdLoader;
import droom.daro.loader.DaroLightPopupAdLoader;
import droom.daro.loader.DaroRewardedAdLoader;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;


public class ProjectManager {




    public static String getAccessToken() {
        String accessToken = PrefUtil.getInstance().getStringPreference(DefineUtil.PREFKEY.USER_TOKEN);
        if (!TextUtil.isNull(accessToken)) {
           // accessToken = "ac830eabb3fdffa8168246becf7446467ab9e02c";
//            return "dd4a46b912fd1a5aa3929f243ebaf8594cbd7939";
            return accessToken;
        } else {
            return null;
        }
    }

    public static boolean isLogin(){
        if (!TextUtil.isNull(getAccessToken())) {
            return true;
        } else {
            return false;
        }
    }
    /// 사용자 정보 삭제
    public static void removeUserInfo() {
        PrefUtil pref = PrefUtil.getInstance();
        pref.removePreference(DefineUtil.PREFKEY.USER_TOKEN);
        pref.removePreference(DefineUtil.PREFKEY.USER_INFO);
    }


    public static void saveTodayFootInfo(NetworkData data){
        if (data == null) return;
        Gson gson = new Gson();
        String infoJson = gson.toJson(data);

        /// 금일 걸음수 정보 저장
        PrefUtil pref = PrefUtil.getInstance();
        pref.putPreference(DefineUtil.PREFKEY.TODAY_FOOT_INFO, infoJson);
    }
    public static NetworkData getTodayFootInfo(){
        PrefUtil pref = PrefUtil.getInstance();
        String jsonService = pref.getStringPreference(DefineUtil.PREFKEY.TODAY_FOOT_INFO);
        Gson gson = new Gson();
        NetworkData todayFootInfo = gson.fromJson(jsonService, NetworkData.class);
        return todayFootInfo;
    }



    public static void saveNetworkUserInfo(NetworkJson json) {
        if (json.data != null) {
            ProjectManager.saveUserInfo(json.data);
            // 사용자 토큰 값이 존재할 경우
            if(!TextUtil.isNull(json.data.token)){
                PrefUtil pref = PrefUtil.getInstance();
                pref.putPreference(DefineUtil.PREFKEY.USER_TOKEN, json.data.token);
            }
        }
    }

    public static boolean isUserSendLog(){
        // 릴리스 빌드에서는 서버 로그 전송 비활성화 (서버 부하 절감)
        if(!BuildConfig.DEBUG) return false;

        if(ProjectManager.isLogin()){
            NetworkData userInfo = getUserInfo();
            if(userInfo!=null && !TextUtil.isNull(userInfo.log_send_yn) && userInfo.log_send_yn.equals("y")) return  true;
        }
        return  false;
    }

    public static void saveServiceInfo(NetworkJson json){
        if (json == null) return;
        Gson gson = new Gson();
        String serviceInfoJson = gson.toJson(json);

        /// 서비스 정보 저장
        PrefUtil pref = PrefUtil.getInstance();
        pref.putPreference(DefineUtil.PREFKEY.SERVICE_INFO, serviceInfoJson);
    }
    public static NetworkJson getServiceInfo(){
        PrefUtil pref = PrefUtil.getInstance();
        String jsonService = pref.getStringPreference(DefineUtil.PREFKEY.SERVICE_INFO);
        Gson gson = new Gson();
        NetworkJson serviceInfo = gson.fromJson(jsonService, NetworkJson.class);
        return serviceInfo;
    }


    /// 사용자 정보 저장
    public static void saveUserInfo(NetworkData data) {
        if (data == null) return;
        Gson gson = new Gson();
        String userInfoJson = gson.toJson(data);

        /// 사용자 정보 저장
        PrefUtil pref = PrefUtil.getInstance();
        if(!TextUtil.isNull(data.token)){
            pref.putPreference(DefineUtil.PREFKEY.USER_TOKEN, data.token);
        }

        pref.putPreference(DefineUtil.PREFKEY.USER_INFO, userInfoJson);


    }



    /// 사용자 정보 출력
    public static NetworkData getUserInfo() {
        PrefUtil pref = PrefUtil.getInstance();
        String jsonUserInfo = pref.getStringPreference(DefineUtil.PREFKEY.USER_INFO);
        //Debug.showDebug("사용자 정보 : "+jsonUserInfo);
        Gson gson = new Gson();
        NetworkData userInfo = gson.fromJson(jsonUserInfo, NetworkData.class);


        return userInfo;
    }




    public static void setContsValue(NetworkJson json){
        if (json == null) return;
        Gson gson = new Gson();
        String serviceInfoJson = gson.toJson(json);

        /// 서비스 정보 저장
        PrefUtil pref = PrefUtil.getInstance();
        pref.putPreference(DefineUtil.PREFKEY.SERVICE_CONTS_INFO, serviceInfoJson);
    }
    public static NetworkJson getContsValue(){
        PrefUtil pref = PrefUtil.getInstance();
        String jsonService = pref.getStringPreference(DefineUtil.PREFKEY.SERVICE_CONTS_INFO);
        Gson gson = new Gson();
        NetworkJson serviceInfo = gson.fromJson(jsonService, NetworkJson.class);
        return serviceInfo;
    }

    public static String getContsValue(String key){
        String value = "";
        NetworkJson contsInfo = getContsValue();
        ArrayList<NetworkData> list = contsInfo.list;
        if(list!=null && list.size()>0){
            for (NetworkData data: list){
                if(data.key.equals(key)){
                    value = data.value;
                    break;
                }
            }
        }
        return value;
    }

    public static String getContsMemo(String key){
        String value = "";
        NetworkJson contsInfo = getContsValue();
        ArrayList<NetworkData> list = contsInfo.list;
        if(list!=null && list.size()>0){
            for (NetworkData data: list){
                if(data.key.equals(key)){
                    value = data.memo;
                    break;
                }
            }
        }
        return value;
    }



    // 중간 지점을 계산하는 메서드
    public static LatLng getMidpoint(LatLng point1, LatLng point2) {
        double lat = (point1.latitude + point2.latitude) / 2;
        double lon = (point1.longitude + point2.longitude) / 2;
        return new LatLng(lat, lon);
    }

    // 주어진 지점을 기준으로 angle 도 만큼 회전한 지점을 계산하는 메서드
    public static LatLng getRotatedPoint(LatLng center, double angle) {
        // 각도를 라디안으로 변환
        double angleRad = Math.toRadians(angle);

        // 새로운 지점의 좌표 계산
        double x = center.longitude + Math.cos(angleRad);
        double y = center.latitude + Math.sin(angleRad);

        return new LatLng(y, x);
    }


    public static String getMqttAddr(){
        String mqttIp = getContsValue("mqtt_domain");
        if(TextUtil.isNull(mqttIp)) mqttIp = RetrofitClient.MQTT_SERVER_IP;
        else{
            mqttIp = "tcp://"+mqttIp+":1883";
        }
        return mqttIp;
    }


    public static boolean isPedometerFrag(){
        String onOffFrag = PrefUtil.getInstance().getStringPreference(DefineUtil.PREFKEY.PEDOMETER_ON_OFF);
        if(TextUtil.isNull(onOffFrag)){
            onOffFrag = "ON";
            PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.PEDOMETER_ON_OFF,onOffFrag);
        }
        if(onOffFrag.equals("ON"))return  true;
        return  false;
    }


    public static void settingPetSkillComment(TextView textView){
        String text = textView.getText().toString();
        if(text.equals("낮음")){
            textView.setTextColor(Color.parseColor("#F7666D"));
            textView.setBackgroundResource(R.drawable.bg_ffffff_b_f7666d_r10);
        }else if(text.equals("보통")){
            textView.setTextColor(Color.parseColor("#1BC47F"));
            textView.setBackgroundResource(R.drawable.bg_ffffff_b_1bc47f_r10);
        }else if(text.equals("좋음")){
            textView.setTextColor(Color.parseColor("#3CA1DD"));
            textView.setBackgroundResource(R.drawable.bg_ffffff_b_3ca1dd_r10);
        }

    }
    public static String getPetSkillComment(int value, String skillType, int level){
        if(skillType.equals(DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_STRENGTH)){
            if(level == 1){
                if(value>=0 && value<=4000)return "낮음";
                else if(value>=4001 && value<=7000)return "보통";
                else return "좋음";
            }
            else if(level == 2){
                if(value>=0 && value<=8000)return "낮음";
                else if(value>=8001 && value<=14999)return "보통";
                else return "좋음";
            }
            else if(level == 3){
                if(value>=0 && value<=9000)return "낮음";
                else if(value>=9001 && value<=16999)return "보통";
                else return "좋음";
            }
        }
        else if(skillType.equals(DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_SPEED)){
            if(level == 1){
                if(value>=0 && value<=70)return "낮음";
                else if(value>=71 && value<=140)return "보통";
                else return "좋음";
            }
            else if(level == 2){
                if(value>=0 && value<=120)return "낮음";
                else if(value>=121 && value<=399)return "보통";
                else return "좋음";
            }
            else if(level == 3){
                if(value>=0 && value<=160)return "낮음";
                else if(value>=161 && value<=500)return "보통";
                else return "좋음";
            }
        }
        else if(skillType.equals(DefineUtil.PET_SKILL_TYPE.SKILL_TYPE_POWER)){
            if(level == 1){
                if(value>=0 && value<=12)return "낮음";
                else if(value>=13 && value<=19)return "보통";
                else return "좋음";
            }
            else if(level == 2){
                if(value>=0 && value<=15)return "낮음";
                else if(value>=16 && value<=20)return "보통";
                else return "좋음";
            }
            else if(level == 3){
                if(value>=0 && value<=20)return "낮음";
                else if(value>=21 && value<=29)return "보통";
                else return "좋음";
            }
        }
        return "";
    }




    public static void setGoogleAdMobBanner(Context context, LinearLayoutCompat container,int type){
        container.removeAllViews();
        AdSize adSize = null;
        if(type == 0){
            //adSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, 320);
            adSize= AdSize.BANNER;
        }else{
            adSize = AdSize.getCurrentOrientationInlineAdaptiveBannerAdSize(context, 320);
        }
        AdView bannerView = new AdView(context);
        bannerView.setAdUnitId("ca-app-pub-8837781914919958/8687415209");
//        bannerView.setAdUnitId("ca-app-pub-0475424960036103/5114215539");
        bannerView.setAdSize(adSize);

        bannerView.setLayoutParams(new LinearLayoutCompat.LayoutParams(LinearLayoutCompat.LayoutParams.MATCH_PARENT,LinearLayoutCompat.LayoutParams.MATCH_PARENT));
        container.addView(bannerView);

        AdRequest adRequest = new AdRequest.Builder().build();
        bannerView.loadAd(adRequest);
        bannerView.setAdListener(new AdListener() {
            @Override
            public void onAdClicked() {
                super.onAdClicked();
            }
            @Override
            public void onAdClosed() {
                super.onAdClosed();
            }
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
                Debug.showDebug("----->>setGoogleAdMobBanner : "+loadAdError.getMessage());
            }
            @Override
            public void onAdImpression() {
                super.onAdImpression();
            }
            @Override
            public void onAdLoaded() {
                super.onAdLoaded();
                Debug.showDebug("----->>setGoogleAdMobBanner : onAdLoaded");
            }
            @Override
            public void onAdOpened() {
                super.onAdOpened();
                Debug.showDebug("----->>setGoogleAdMobBanner : onAdOpened");
            }
            @Override
            public void onAdSwipeGestureClicked() {
                super.onAdSwipeGestureClicked();
            }
        });

    }

    public static void setGoogleAdMobBanner(Context context, LinearLayoutCompat container, int type, AdLoadListener callback){
        container.removeAllViews();
        AdSize adSize = null;
        if(type == 0){
            //adSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, 320);
            adSize= AdSize.BANNER;
        }
        else if(type == 1){
            adSize = AdSize.getCurrentOrientationInlineAdaptiveBannerAdSize(context, 320);
        }
        else if(type == 2){
            adSize= AdSize.LARGE_BANNER;
        }
        else if(type ==3){
            adSize = AdSize.MEDIUM_RECTANGLE;
        }
        AdView bannerView = new AdView(context);
        bannerView.setAdUnitId("ca-app-pub-8837781914919958/8687415209");
//        bannerView.setAdUnitId("ca-app-pub-0475424960036103/5114215539");
        bannerView.setAdSize(adSize);

        bannerView.setLayoutParams(new LinearLayoutCompat.LayoutParams(LinearLayoutCompat.LayoutParams.MATCH_PARENT,LinearLayoutCompat.LayoutParams.MATCH_PARENT));
        container.addView(bannerView);

        AdRequest adRequest = new AdRequest.Builder().build();
        bannerView.loadAd(adRequest);
        bannerView.setAdListener(new AdListener() {
            @Override
            public void onAdClicked() {
                super.onAdClicked();
            }
            @Override
            public void onAdClosed() {
                super.onAdClosed();
            }
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
                Debug.showDebug("----->>setGoogleAdMobBanner : "+loadAdError.getMessage());
                if(callback!=null)callback.loadFail();
            }
            @Override
            public void onAdImpression() {
                super.onAdImpression();
            }
            @Override
            public void onAdLoaded() {
                super.onAdLoaded();
                Debug.showDebug("----->>setGoogleAdMobBanner : onAdLoaded");
                if(callback!=null)callback.loadComplete();
            }
            @Override
            public void onAdOpened() {
                super.onAdOpened();
                Debug.showDebug("----->>setGoogleAdMobBanner : onAdOpened");
            }
            @Override
            public void onAdSwipeGestureClicked() {
                super.onAdSwipeGestureClicked();
            }
        });

    }


    public static void setGoogleAdMobBanner(Context context, LinearLayoutCompat container,AdView adView){

        // View 객체가 이미 다른 부모를 가지고 있는지 확인
        if (adView.getParent() != null) {
            // 기존 부모에서 View를 제거
            ((ViewGroup) adView.getParent()).removeView(adView);
        }
        adView.setLayoutParams(new LinearLayoutCompat.LayoutParams(LinearLayoutCompat.LayoutParams.MATCH_PARENT,LinearLayoutCompat.LayoutParams.MATCH_PARENT));
        container.addView(adView);

    }

    public static AdView getGoogleAdMobBanner(Context context,int type){
        AdSize adSize = null;
        if(type == 0){
            adSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, 320);

        }else{
//            adSize = AdSize.getCurrentOrientationInlineAdaptiveBannerAdSize(context, 320);
            adSize= AdSize.MEDIUM_RECTANGLE;
        }
        AdView bannerView = new AdView(context);
        bannerView.setAdUnitId("ca-app-pub-8837781914919958/8687415209");
//        bannerView.setAdUnitId("ca-app-pub-0475424960036103/5114215539");
        bannerView.setAdSize(adSize);

        AdRequest adRequest = new AdRequest.Builder().build();
        bannerView.loadAd(adRequest);
        bannerView.setAdListener(new AdListener() {
            @Override
            public void onAdClicked() {
                super.onAdClicked();
            }
            @Override
            public void onAdClosed() {
                super.onAdClosed();
            }
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
                Debug.showDebug("----->>getGoogleAdMobBanner : "+loadAdError.getMessage());
            }
            @Override
            public void onAdImpression() {
                super.onAdImpression();
            }
            @Override
            public void onAdLoaded() {
                super.onAdLoaded();
                Debug.showDebug("----->>getGoogleAdMobBanner : onAdLoaded");
            }
            @Override
            public void onAdOpened() {
                super.onAdOpened();
                Debug.showDebug("----->>getGoogleAdMobBanner : onAdOpened");
            }
            @Override
            public void onAdSwipeGestureClicked() {
                super.onAdSwipeGestureClicked();
            }
        });

        return bannerView;
    }


    // 두 위경도를 받아서 km 단위의 거리를 계산하는 함수
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int EARTH_RADIUS_KM = 6371; // 지구 반지름 (단위: km)

        // 위도와 경도를 라디안으로 변환
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        // Haversine 공식
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        // 최종 거리 계산 (km)
        return EARTH_RADIUS_KM * c;
    }


    // 걸음수를 계산하는 메서드
    public static int calculateAverageStepCount(double distanceInMeters) {
        double strideLength = 0.75; // 보폭을 0.75m로 가정합니다.
        double steps = distanceInMeters / strideLength;

        // 결과를 반올림하여 정수로 반환합니다.
        return (int) Math.round(steps);
    }

    public static String getUserDefaulLog(Context context){
        String os = "android";
        String versionName = InfoOfAppUtil.getVersionName(context);
        int versionCode = InfoOfAppUtil.getVersionCode(context);
        String deviceModel= InfoOfDeviceUtil.getDeviceModel();

        String userId = "";
        String mobile ="";
        NetworkData userInfo = getUserInfo();
        if(userInfo!=null){
            userId = userInfo.user_id;
            mobile = userInfo.mobile;
        }


        return os+"|"+versionName+"|"+versionCode+"|"+deviceModel+"|"+userId+"|"+mobile;

    }


    public static int getPointMarkerBg(String point){
        int pointValue = TextUtil.getStringToInt(point,0);
        if(pointValue>=100) return R.drawable.ico_coin_diamond;
        else  if(pointValue>=21) return R.drawable.ico_coin_gold;
        else  if(pointValue>=11) return R.drawable.ico_coin_silver;
        else{
            return R.drawable.ico_coin_bronze;
        }
    }
    public static int getPointMarkerFinishBg(String point){
        int pointValue = TextUtil.getStringToInt(point,0);
        if(pointValue>=100) return R.drawable.ico_coin_diamond_get;
        else{
            return R.drawable.ico_coin_get_common;
        }
    }

    public static void serverLogSave(Context context, String comment){
        if(!Debug.IS_DEBUG_LOG)return;
        CallRetrofit callRetrofit = new CallRetrofit(new CallRetrofit.NetworkCallback() {
            @Override
            public void onNetworkStart(int networkCode) {

            }

            @Override
            public void onNetworkEnd(int networkCode, NetworkJson resultJson) {

            }

            @Override
            public void onNetworkFail(int networkCode, NetworkJson resultJson) {

            }
        },context);
        NetworkData params = new NetworkData();
        params.func_type = "log_save";
        params.log_comment = comment;
        callRetrofit.profile(NetworkConstant.PROFILE_LOG_SAVE, params);
    }

    public static void serverLogSaveForce(Context context, String comment){
        CallRetrofit callRetrofit = new CallRetrofit(new CallRetrofit.NetworkCallback() {
            @Override
            public void onNetworkStart(int networkCode) {

            }

            @Override
            public void onNetworkEnd(int networkCode, NetworkJson resultJson) {

            }

            @Override
            public void onNetworkFail(int networkCode, NetworkJson resultJson) {

            }
        },context);
        NetworkData params = new NetworkData();
        params.func_type = "log_save";
        params.log_comment = comment;
        callRetrofit.profile(NetworkConstant.PROFILE_LOG_SAVE, params);
    }

    public static void resetFootMeasureDate(){

    }


    public static int getTodayFootStepValue(){
        int todayFootStep = PrefUtil.getInstance().getIntPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP);
        int todatFootStepTmp = PrefUtil.getInstance().getIntPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP_TMP);
//        int todatFootStepTmp2 = PrefUtil.getInstance().getIntPreference(DefineUtil.PREFKEY.PEDOMETER_TODAY_STEP_TMP2);
        Debug.showDebug("--------------------------------todayFootStep >>"+ todayFootStep);
        Debug.showDebug("--------------------------------todatFootStepTmp >>"+ todatFootStepTmp);
        return todayFootStep +todatFootStepTmp;
    }


    public static String getPetButtonText(NetworkData petInfo, String enterType){
        String title = "";
        if(enterType.equals("onboarding")){
            if(petInfo.sales_yn.equals("n") && petInfo.invite_select_yn.equals("n") && petInfo.attend_receive_yn.equals("y")){
                title = petInfo.name+"는 출석체크 미션으로만 획득할 수 있어요";
            }
            if(petInfo.sales_yn.equals("y") && petInfo.invite_select_yn.equals("y") && petInfo.attend_receive_yn.equals("y")){
                title = petInfo.name+"는 친구 초대와 상점에서만 획득할 수 있어요";
            }
            if(petInfo.sales_yn.equals("y") && petInfo.invite_select_yn.equals("n") && petInfo.attend_receive_yn.equals("y")){
                title = petInfo.name+"는 상점 구매와 출석체크로 획득할 수 있어요";
            }
            if(petInfo.sales_yn.equals("n") && petInfo.invite_select_yn.equals("y") && petInfo.attend_receive_yn.equals("y")){
                title = petInfo.name+"는 친구 초대와 출석체크로만 획득할 수 있어요";
            }
        }
        else if (enterType.equals("pet_menu")){
            if(petInfo.sales_yn.equals("n") && petInfo.invite_select_yn.equals("n") && petInfo.attend_receive_yn.equals("y")){
                title = petInfo.name+"는 출석체크 미션으로만 획득할 수 있어요";
            }
            if(petInfo.sales_yn.equals("n") && petInfo.invite_select_yn.equals("y") && petInfo.attend_receive_yn.equals("y")){
                title = "친구 초대 또는 출석체크로 획득할 수 있어요";
            }
        }
        else if(enterType.equals("main")){
            if(petInfo.sales_yn.equals("n") && petInfo.invite_select_yn.equals("n") && petInfo.attend_receive_yn.equals("y")){
                title = "출석체크로만 획득 가능한 특별한 펫";
            }
            if(petInfo.sales_yn.equals("y") && petInfo.invite_select_yn.equals("y") && petInfo.attend_receive_yn.equals("y")){
                title = "한정 기간에만 획득 가능한 특별한 펫";
            }
            if(petInfo.sales_yn.equals("y") && petInfo.invite_select_yn.equals("n") && petInfo.attend_receive_yn.equals("y")){
                title = "한정 기간에만 획득 가능한 특별한 펫";
            }
            if(petInfo.sales_yn.equals("n") && petInfo.invite_select_yn.equals("y") && petInfo.attend_receive_yn.equals("y")){
                title = "친구 초대로만 획득 가능한 특별한 펫";
            }
        }
        return title;
    }

    public static void setOvalBg(String color, FrameLayout layout){
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL); // 사각형 모양 설정
        drawable.setColor(Color.parseColor("#FFFFFF")); // 배경색 설정 (0xFF + 색상 코드)
        drawable.setStroke(1,Color.parseColor(color));

        layout.setBackground(drawable);


    }

    public static boolean isDaro(){
        String daroYn = ProjectManager.getContsValue("daro_ad_yn");
        if(!TextUtil.isNull(daroYn) && daroYn.equals("y")){
            return  true;
        }
        return false;
    }

    public static DaroBannerAdView setDaroBanner(Context context,
                                     LinearLayoutCompat container,
                                     String AdUnitId,
                                     String placement,
                                     DaroBannerSize size,
                                     DaroAdViewListener daroAdViewListener){
        if(container!=null)container.removeAllViews();
        // AdUnit 생성
        DaroBannerAdUnit adUnit = new DaroBannerAdUnit(
                AdUnitId,        // key
                placement,       // placement (로그에 표시되는 이름, 공백 가능)
                size
        );
        // AdView 생성
        DaroBannerAdView adView = new DaroBannerAdView(
                context,
                adUnit
        );
        container.addView(adView);
        adView.setListener(daroAdViewListener);
        adView.loadAd();
        return adView;

    }


    public static void showDaroInterstitialAd(BaseActivity context,
                                              String AdUnitId,
                                              String placement,
                                              DaroInterstitialAdLoaderListener listener) {

        DaroInterstitialAdLoader loader =
                new DaroInterstitialAdLoader(
                        context,
                        new DaroInterstitialAdUnit(
                                AdUnitId,
                                placement
                        )
                );
        loader.setListener(listener);
        loader.load();
    }

    public static void setDaroRewordAd(BaseActivity context,
                                       String AdUnitId,
                                       String placement,
                                       DaroRewardedAdLoaderListener daroRewardedAdLoaderListener){
        DaroRewardedAdLoader adLoader = new DaroRewardedAdLoader(
                context,  // context
                new DaroRewardedAdUnit(
                        AdUnitId,     // key
                        placement     // placement
                )
        );
        adLoader.setListener(daroRewardedAdLoaderListener);
        adLoader.load();

    }

    public static void setDaroLightPopup(BaseActivity context,
                                         String AdUnitId,
                                         String placement,
                                         DaroLightPopupAdLoaderListener daroLightPopupAdLoaderListener){
        DaroLightPopupAdOptions options = new DaroLightPopupAdOptions(
                Color.parseColor("#80000000"),                          // backgroundColor  (팝업 전체 배경, 반투명 검정)
                Color.WHITE,                                            // containerColor   (카드 배경)
                Color.WHITE,                                            // adMarkLabelTextColor ("AD" 라벨 글자)
                Color.parseColor("#CC000000"),                          // adMarkLabelBackgroundColor (라벨 배경)
                Color.BLACK,                                            // titleColor       (제목 색)
                Color.DKGRAY,                                           // bodyColor        (본문 색)
                Color.parseColor("#2ACCC8"),                            // ctaBackgroundColor (CTA 버튼 배경)
                Color.WHITE,                                            // ctaTextColor     (CTA 버튼 글자)
                "닫기",                                                 // closeButtonText  (닫기 버튼 텍스트)
                Color.GRAY                                              // closeButtonColor (닫기 버튼 글자/아이콘 색)
        );
        DaroLightPopupAdLoader adLoader = new DaroLightPopupAdLoader(
                context,  // context
                new DaroLightPopupAdUnit(
                        AdUnitId,     // key
                        placement,     // placement
                        options
                )
        );
        adLoader.setListener(daroLightPopupAdLoaderListener);
        adLoader.load();

    }

    public static boolean  isChristmasBell(NetworkData info){
        if(info == null)return false;
        if(!TextUtil.isNull(info.christmasbell_yn) && info.christmasbell_yn.equals("y")) return true;
        return false;
    }



}
