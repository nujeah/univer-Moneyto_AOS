package com.univer.catchit.network;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.univer.catchit.BuildConfig;
import com.univer.catchit.utils.Debug;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

public class RetrofitClient {
    public static final String BASE_URL = "https://moneyto.kr/api/app/";
    public static String MQTT_SERVER_IP = "tcp://moneyto.info:1883";
    public static final String MOBILE_AUTH_URL = "http://moneyto.info/nice/auth_main";


    public static final String SERVICE_RULE_URL = "https://moneyto.kr/rule/01.html";
    public static final String PRIVACY_RULE_URL = "https://moneyto.kr/rule/02.html";
    public static final String PG_URL = "https://moneyto.kr/pg/checkout";
//    public static final String PG_URL = "https://mntmnt.shop/pg_test/checkout";



    public static RetrofitAPI getApiService(){return getInstance().create(RetrofitAPI.class);}


    private static Retrofit RetrofitClient() {
        //로그를 보기 위한 Interceptor
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor(new HttpLoggingInterceptor.Logger() {
            @Override
            public void log(@NonNull String s) {
                Debug.showDebug(s);
            }
        });
        interceptor.setLevel(BuildConfig.DEBUG ? HttpLoggingInterceptor.Level.BODY : HttpLoggingInterceptor.Level.NONE);
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(1, TimeUnit.MINUTES)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(interceptor)
                .build();

        Gson gson = new GsonBuilder().setLenient().create();
        //retrofit 설정
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(ScalarsConverterFactory.create())
                .addConverterFactory(GsonConverterFactory.create(gson))
                .client(client) //로그 기능 추가
                .build();
        return  retrofit;
    }

    private static Retrofit instance;

    private static synchronized Retrofit getInstance(){
        if(instance == null){
            instance = RetrofitClient();
        }
        return instance;
    }
}
