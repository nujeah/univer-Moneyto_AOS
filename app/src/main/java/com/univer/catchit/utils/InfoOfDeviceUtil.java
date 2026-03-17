package com.univer.catchit.utils;


import android.content.Context;
import android.os.Build;
import android.provider.Settings;

import java.util.Locale;

public class InfoOfDeviceUtil {


    public static String getDisplayCountryInfo(Context context){
        Locale locale = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            locale = context.getResources().getConfiguration().getLocales().get(0);
        } else {
            locale = context.getResources().getConfiguration().locale;
        }
        String displayCountry =  locale.getDisplayCountry();
        return displayCountry;
    }
    public static String getCountryInfo(Context context){
        Locale locale = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            locale = context.getResources().getConfiguration().getLocales().get(0);
        } else {
            locale = context.getResources().getConfiguration().locale;
        }
        String displayCountry =  locale.getCountry();
        return displayCountry;
    }
    public static String getLanguageInfo(Context context){
        Locale locale = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            locale = context.getResources().getConfiguration().getLocales().get(0);
        } else {
            locale = context.getResources().getConfiguration().locale;
        }
        String displayCountry =  locale.getLanguage();
        return displayCountry;
    }
    /**
     * 디바이스 모델명 가져오기
     */
    public static String getDeviceModel() {
        String model_name = null;
        model_name = Build.MODEL;
        model_name = model_name.replaceAll("\\p{Space}", "");
        return model_name;
    }
    public static String getDeviceId(Context context){
        String android_id = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
        return android_id;
    }
}
