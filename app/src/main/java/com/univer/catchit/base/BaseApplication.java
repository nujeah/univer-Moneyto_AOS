package com.univer.catchit.base;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;

import com.buzzvil.buzzbenefit.BuzzBenefitConfig;
import com.buzzvil.sdk.BuzzvilSdk;
import com.kakao.sdk.common.KakaoSdk;
import com.univer.catchit.R;
import com.univer.catchit.utils.DefineUtil;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

import droom.daro.Daro;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;


public class BaseApplication extends Application {

    public static BaseApplication mContext;
    private static volatile BaseApplication instance = null;
    private static volatile Activity currentActivity = null;

    private Thread.UncaughtExceptionHandler defaultUncaughtExceptionHandler;
    private static ArrayList<String> activityCalledStack;
    public BaseApplication() {
        super();
        mContext = this;

    }


    public static Context getContext() {
        return mContext;
    }

    public static Activity getCurrentActivity() {
        return currentActivity;
    }



    public static void setCurrentActivity(Activity currentActivity) {
        BaseApplication.currentActivity = currentActivity;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        instance = this;
        /** hashkey **/
        KakaoSdk.init(this, getString(R.string.kakao_app_key));
        registerActivityLifecycleCallbacks(new MyActivityLifecycleCallbacks());
        Daro.INSTANCE.init(this,false);


        // Feed(베네핏허브) 설정
//        FeedConfig feedConfig = new FeedConfig.Builder(DefineUtil.BUZZVIL_FEED_ID)
//                .build();

        // BuzzBenefit 설정
//        BuzzAdBenefitConfig buzzAdBenefitConfig = new BuzzAdBenefitConfig.Builder(DefineUtil.BUZZVIL_APP_ID)
//                .setDefaultFeedConfig(feedConfig)
//                .build();

        BuzzBenefitConfig buzzBenefitConfig =
                new BuzzBenefitConfig.Builder(DefineUtil.BUZZVIL_APP_ID)
                        .build();

        // Buzzvil SDK 초기화
//        BuzzvilSdk.initialize(
//                this, // application = this@App
//                buzzAdBenefitConfig
//        );

        BuzzvilSdk.initialize(this, buzzBenefitConfig, new Function0<Unit>() {
            @Override
            public Unit invoke() {
                return null;
            }
        });
    }





    AppStatus mAppStatus;

    public AppStatus getAppStatus() {
        return mAppStatus;
    }

    public boolean isReturnedForground() {
        return mAppStatus.ordinal() == AppStatus.RETURNED_TO_FOREGROUND.ordinal();
    }

    public enum AppStatus {
        BACKGROUND,
        RETURNED_TO_FOREGROUND,
        FOREGROUND;
    }

    public class MyActivityLifecycleCallbacks implements ActivityLifecycleCallbacks {



        private int running = 0;



        @Override

        public void onActivityCreated(Activity activity, Bundle bundle) {



        }



        @Override

        public void onActivityStarted(Activity activity) {

            if (++running == 1) {

                mAppStatus = AppStatus.RETURNED_TO_FOREGROUND;

            } else if (running > 1) {

                mAppStatus = AppStatus.FOREGROUND;

            }

        }



        @Override

        public void onActivityResumed(Activity activity) {

        }



        @Override

        public void onActivityPaused(Activity activity) {

        }



        @Override

        public void onActivityStopped(Activity activity) {

            if (--running == 0) {

                mAppStatus = AppStatus.BACKGROUND;

            }

        }



        @Override

        public void onActivitySaveInstanceState(Activity activity, Bundle bundle) {

        }



        @Override

        public void onActivityDestroyed(Activity activity) {

        }

    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);

    }
}
