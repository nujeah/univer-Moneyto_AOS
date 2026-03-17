package com.univer.catchit.data;

/**
 * Created by hyojoong2 on 2017. image_12. 29..
 */

public class EventData {
    private int whatEvent;
    private Object data;

    public interface EVENTBUS_TYPE{
        int EDIT_INPUT_START = 2;
        int EDIT_INPUT_DONE =3;
        int EDIT_INPUT_RIGHT_CLICK =4;
        int LOGIN_COMPLETE = 6;
        int JOIN_COMPLETE = 7;
        int JOIN_STOP = 8;
        int MOBILE_CHANGE_STOP = 9;
        int MOBILE_CHANGE_COMPLETE = 10;
        int FIND_STOP = 11;
        int FIND_COMPLETE = 12;


        int PAGE_CLICK_NEXT = 1000;
        int PAGE_CLICK_PREV = 1001;
        int PAGE_CLICK_LAST = 1002;

        int MY_MENU_CLICK = 1003;
        int MOBILE_AUTH_COMPLETE = 2000;

        int WITHDRAWAL_FINISH_GO_PAYMENT = 2001;
        int WITHDRAWAL_FINISH_GO_HOME = 2002;

        int GIFTCON_ORDERBY_CLICK = 3001;
        int GIFTCON_ORDERBY_CLICK2 = 3002;
        int PAYMENT_COMPLETE = 4001;
        int PAYMENT_COMPLETE_GO_PET= 4002;
        int PAYMENT_COMPLETE_GO_PET1= 4003;
        int PAYMENT_STORE_COMPLETE = 4004;
        int PAYMENT_COMPLETE_GO_PET_CLOSE = 4005;

        int PEDOMETER_STEP_TRACKING = 5000;
        int PEDOMETER_GO = 5001;
        int PEDOMETER_DETAIL_GO = 5002;
        int PET_SEND_GO = 6000;
        int PET_EXPLORATION_SEND_GO = 600001;
        int PET_EXPLORATION_SEND_INFORMATION_GO = 600002;
        int PET_EXPLORATION_FUNC_GO = 600003;
        int PET_SEND_GO2 = 6001;
        int PET_GET_POINT = 6002;
        int PET_SEND_ING_REFRESH = 6003;
        int USER_GET_POINT = 6004;

        int FRIEND_INVITE_GO = 7000;
        int PET_PRODUCT_GO = 7001;

        int MAIN_HOME = 8000;
        int PUSH_SEND = 8001;
        int PET_ARRIVE = 8002;

        int CARD_REG_COMPLETE = 8;
        int CARD_DEL_COMPLETE = 9;
        int INQUIRY_REG_COMPLETE = 10;
        int INQUIRY_REG_COMPLETE_NO_LOGIN = 101;
        int REQUEST_CALL_OPTION = 11;
        int MAIN_MENU = 12;
        int BUS_SELECT_COMPELTE = 13;
        int GPS_CHANGE = 14;
        int REVIEW_WRITE_COMPLETE = 15;
        int DRIVER_TRACKING = 16;
        int RUN_BOARDING_COMPLETE = 17;
        int START_BOARDING_CLICK = 18;
        int END_BOARDING_CLICK = 19;
        int RUN_BOARDING_CANCEL = 20;
        int MAIN_REFRESH = 21;
        int SEND_SMS_CODE = 22;

        int AD_EXPAND = 20000;
        int AD_COLLAPSED = 20001;
        int AD_VISIT_AUTH_START = 20002;
        int AD_VISIT_AUTH_FINISH = 20003;
        int ALL_AD_FINISH = 20004;
        int ALL_AD_FAIL = 20005;

        int STORE_PAYMENT_SUCCESS = 20006;
        int STORE_PAYMENT_FAIL = 20007;
        int REWORD_OBTAIN_START = 20008;
        int ATTEND_HISTORY_GO = 20009;
        int NETWORK_CONNECT_FAIL = 20010;
        int ONE_HUNDRED_SUCCESS = 20011;
        int MARKER_REFRESH_UI = 20012;
    }

    public EventData(int whatEvent) {
        this.whatEvent = whatEvent;
    }

    public EventData(int whatEvent, Object data){
        this.whatEvent = whatEvent;
        this.data = data;
    }

    public int getEvent(){
        return whatEvent;
    }

    public Object getData(){
        if(data==null)	return null;
        return data;
    }
}
