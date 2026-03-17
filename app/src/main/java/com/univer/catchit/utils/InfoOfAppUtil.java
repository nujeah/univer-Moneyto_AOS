package com.univer.catchit.utils;


import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageInfo;

import java.util.List;

public class InfoOfAppUtil {


    /**
     * 버전 코드 추출
     *
     * @param context
     * @return
     */
    public static int getVersionCode(Context context) {
        int versionCode = 0;
        if (context == null)
            return versionCode;
        try {
            PackageInfo i = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            versionCode = i.versionCode;
            i = null;
        } catch (Exception e) {
        }
        return versionCode;
    }

    /**
     * 버전 정보 추출
     *
     * @param context
     * @return
     */
    public static String getVersionName(Context context) {
        String versionName = null;
        if (context == null)
            return versionName;
        try {
            PackageInfo i = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            versionName = i.versionName;
            i = null;
        } catch (Exception e) {
        }

        return versionName;
    }

    public static boolean isAppForegroundRunning(Context context, String packageName) {
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningTaskInfo> runningTaskInfo = manager.getRunningTasks(1);
        if(runningTaskInfo != null && runningTaskInfo.size() != 0){
            ComponentName componentInfo = runningTaskInfo.get(0).topActivity;
            return componentInfo.getPackageName().equals(packageName);
        } else {
            return false;
        }
    }
}
