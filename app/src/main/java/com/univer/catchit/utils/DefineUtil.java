package com.univer.catchit.utils;

import android.graphics.Typeface;

import com.univer.catchit.R;

import droom.daro.core.model.DaroLightPopupAd;

/**
 * Created by wonderland on 16. 6. 17..
 */
public class DefineUtil {

    public static DaroLightPopupAd mainLightAd;

    public static String BUZZVIL_APP_ID = "547037128802069"; //  356314399273862
    public static String BUZZVIL_FEED_ID = "124241204534956";//258147785851461
    public static String BUZZVIL_PEDOMETER_NATIVE_ID = "332767359133550";//34409172234527
    public static String BUZZVIL_POINT_NATIVE_ID = "517213196583610";//415647900370717



    public static int MAX_STREBHTH = 12;
    public static int MAX_SPEED = 30;
    public static int MAX_POWER = 100;

    public static float DESTINY;

    public static int PHONE_W;
    public static int PHONE_H;

    public static Typeface boldFont;
    public static Typeface regularFont;
    public static Typeface mediumFont;
    public static Typeface semiboldFont;
    public static Typeface extraboldFont;

    public static Typeface lineseedsanskrboldFont;
    public static Typeface lineseedsanskrregularFont;
    public static Typeface lineseedsanskrthinFont;

    public static String AD_START_DATE = "2024-11-27"; //2024-11-27
    public static String AD_END_DATE = "2025-01-27";

    public static String TIME_FORMAT = "a hh시 mm분";
    public static String TIME_FORMAT2 = "yyyy년 MM월 dd일";
    public static boolean IS_KOREA = true;
    public static String SELECT_PET_ID = "";
    public static String SELECT_PET_IMAGE_URL = "";
    public static String SELECT_PET_NAME = "";

    public static int[] AD_MOVE_APP_START_RES = {
            R.drawable.ad1_app_start,
            R.drawable.ad2_app_start,
            R.drawable.ad3_app_start};
    public static int[] AD_MOVE_APP_FINISH_RES = {
            R.drawable.ad1_app_finish,
            R.drawable.ad2_app_finish,
            R.drawable.ad3_app_finish};
    public static int[] AD_MOVE_APP_BENEFIT_BANNER_RES = {
            R.drawable.ad1_app_benefit_banner,
            R.drawable.ad2_app_benefit_banner,
            R.drawable.ad3_app_benefit_banner};

    public static String[] AD_MOVE_APP_START_URL = {
            "https://bank1s.co.kr/scash/join?siteCode=SC&ctgCode=1",
            "https://thepetcare.kr/web/join?siteCode=BB&ctgCode=1",
            "https://safemyinfo.kr/myinfo/join?siteCode=GD&ctgCode=1"};
    public static String[] AD_MOVE_APP_FINISH_URL = {
            "https://bank1s.co.kr/scash/join?siteCode=SC&ctgCode=2",
            "https://thepetcare.kr/web/join?siteCode=BB&ctgCode=1",
            "https://safemyinfo.kr/myinfo/join?siteCode=GD&ctgCode=2"};
    public static String[] AD_MOVE_APP_BENEFIT_BANNER_URL = {
            "https://bank1s.co.kr/scash/join?siteCode=SC&ctgCode=3",
            "https://thepetcare.kr/web/join?siteCode=BB&ctgCode=1",
            "https://safemyinfo.kr/myinfo/join?siteCode=GD&ctgCode=3"};



    public interface BELONG_TYPE{
        String BELONG_TYPE_SKMA = "100";
        String BELONG_TYPE_OTHER_COMPANY = "200";
    }

    public interface PET_SKILL_TYPE{
        String SKILL_TYPE_STRENGTH = "strength";
        String SKILL_TYPE_SPEED = "speed";
        String SKILL_TYPE_POWER = "power";
    }

    public interface JOIN_TYPE{
        String JOIN_TYPE_BASIC = "basic";
        String JOIN_TYPE_NAVER = "naver";
        String JOIN_TYPE_KAKAO = "kakao";
        String JOIN_TYPE_GOOGLE = "google";
    }



    public interface PREFKEY {
        String FIRST_SNED_PET_NOTIFICATION_PERMISSION = "FIRST_SNED_PET_NOTIFICATION_PERMISSION";
        String FIRST_NOTIFICATION_PERMISSION = "FIRST_NOTIFICATION_PERMISSION";
        String RECOMMAND_USER_ID = "RECOMMAND_USER_ID";
        String USER_TOKEN = "USER_TOKEN";              // 사용자 토큰 값
        String USER_INFO  = "USER_INFO";
        String SERVICE_INFO ="SERVICE_INFO";
        String PUSH_TOKEN = "PUSH_TOKEN";
        String AUTO_LOGIN = "AUTO_LOGIN";
        String SERVICE_CONTS_INFO = "SERVICE_CONTS_INFO";
        String LAST_LAT = "LAST_LAT";
        String LAST_LON = "LAST_LON";
        String LAST_LOGIN_TITLE = "LAST_LOGIN_TITLE";
        String PEDOMETER_ON_OFF = "PEDOMETER_ON_OFF";
        String PEDOMETER_MEASURE_DATE = "PEDOMETER_MEASURE_DATE";
        String PEDOMETER_INIT_STEP = "PEDOMETER_INIT_STEP";
        String PEDOMETER_START_FRAG = "PEDOMETER_START_FRAG";
        String PEDOMETER_TODAY_STEP = "PEDOMETER_TODAY_STEP";
        String PEDOMETER_TODAY_STEP_TMP = "PEDOMETER_TODAY_STEP_TMP";
        String PEDOMETER_TODAY_STEP_TMP2= "PEDOMETER_TODAY_STEP_TMP2";

        String PUSH_TYPE = "PUSH_TYPE";
        String REFER_ID = "REFER_ID";
        String ARRIVE_ID_SET = "ARRIVE_ID_SET";
        String TODAY_FOOT_INFO = "TODAY_FOOT_INFO";

        String PET_PRESENT_ALARM_DATE = "PET_PRESENT_ALARM_DATE";
        String MARKER_LAST_UPDATE = "MARKER_LAST_UPDATE";
    }







    public interface INTENT_KEY {

        String DATA = "DATA";
        String SUB_TYPE = "SUB_TYPE";
        String MAIN_TYPE = "MAIN_TYPE";
        String LOGIN_TYPE= "LOGIN_TYPE";
        String IS_ALL_DISPLAY = "IS_ALL_DISPLAY";
        String IS_TUTORIAL = "IS_TUTORIAL";


    }
    public interface NATION_TYPE{
        int KOREA = 1;
        int NO_KOREA = 2;
    }
    public interface MAIN_TYPE{
        int BUS_SELECT = 1;
        int REQUEST_OPTION_SELECT = 2;
    }

    public interface SUB_TYPE {

        int MY_ALARM_SETTING = 1;
        int MY_FRIEND_INVITE = 2;

        int MY_ACCOUNT_SETTING = 3;
        int MY_SERVICE_INFO = 4;
        int MY_NOTICE = 5;
        int MY_POINT_BREAKDOWN = 6;
        int MY_INQUIRY = 7;
        int MY_INQUIRY_WRITE = 71;
        int MY_INQUIRY_EMAIL_INPUT = 72;
        int MY_PAYMENT_BREAKDOWN = 8;
        int MY_WITHDRAWAL = 9;
        int MY_WITHDRAWAL_REASON = 10;
        int PEDOMETER_INFORMATION = 11;
        int WEBVIEW_MOBILE_AUTH = 12;
        int BASIC_SELECT_COMPLETE = 13;
        int PRODUCT_DETAIL = 14;
        int MY_PRODUCT = 15;
        int GIFTCON = 16;
        int MY_PRODUCT_DETAIL = 17;
        int GIFTCON_SEARCH = 18;
        int PEDOMETER = 19;
        int SHOP_AUTH_START = 20;
        int SHOP_AUTH_FINAL = 21;
        int POINT_PRODUCT = 22;

        int INQUIRY_MANAGE = 7;
        int FAQ = 23;
        int TODAY_REWORD_STATE = 24;
        int MAP_POINT_MISSION = 25;
        int MY_ATTEND_INFO = 26;
        int MY_ATTEND_REWORD_HISTORY = 27;
        int MAIN_PET_MENU = 28;
        int MY_FRIEND_INVITE_INPUT = 29;
        int MY_FRIEND_INVITE_LIST = 30;
        int MY_ONE_HUNDRED = 31;
        int ONE_HUNDRED_INFO = 32;
        int CHRISTMASBELL_DASHBOARD = 33;
        int CHRISTMASBELL_SKININFO = 34;

        int BUTTON_PRESS = 35;
        int EXPLORATION_INFO = 40;
    }
    public interface LOGIN_TYPE{
        int LOGIN_SELECT = 1;
        int MOBILE_LOGIN_AUTH_REQUEST = 2;
        int MOBILE_CHANGE_AUTH_REQUEST = 21;
        int MOBILE_FIND_AUTH_REQUEST = 22;
        int MOBILE_LOGIN_AUTH_CHECK = 3;
        int MOBILE_CHANGE_AUTH_CHECK = 31;
        int MOBILE_FIND_AUTH_CHECK = 32;
        int MOBILE_LOGIN_BIRTH_DAY = 4;
        int MOBILE_CHANGE_BIRTH_DAY = 41;
        int MOBILE_FIND_BIRTH_DAY = 42;
        int MOBILE_LOGIN_NAME = 5;

        int LOGIN = 1;
        int JOIN_SELECT = 2;

        int JOIN =4;
        int TERM_AGREE = 5;
        int WELCOME = 6;
        int FIND_ID_PW = 7;
        int INQUIRY =8;
        int NATION_SELECT = 9;


    }


    public interface RUN_STATE{
        String RUN_REQUEST = "100";
        String RUN_REQUEST_FAIL = "101";
        String RUN_COMPLETE = "200";
        String RUN_BOARDING_COMPLETE = "300";
        String RUN_BOARDING_ALIGHT = "400";
        String RUN_BOARDING_STOP_OVER = "401";
        String RUN_CANCEL_PRE_COMPLETE = "1000";
        String RUN_CANCEL_AFTER_COMPLETE = "1001";
        String RUN_CANCEL_AFTER_COMPLETE_BY_DRIVER = "2001";
        String RUN_CANCEL_AFTER_COMPLETE_BY_ADMIN = "3001";
        String RUN_CANCEL_AFTER_BOARDING_BY_ADMIN = "3002";
    }
    public interface NOTIFICATION_ID {
        int GPS_ON = 101;
        int ABOUT_CARPOOL = 600;    //푸시에서 매칭요청, 매칭취소 오는경우
        int ABOUT_LUXIPOOL = 500;

    }


    public interface INTENT_ACTION {
        String GPS_CHANGE = "com.airfactory.gps.change";
        String GPS_OFF = "com.airfactory.gps.off";
        String GPS_ON = "com.airfactory.gps.on";
        String NETWORK_NOT_CONNECTED = "kr.luxi.network_not_connected";
        String NETWORK_CONNECTED = "kr.luxi.network_connected";
    }




}


