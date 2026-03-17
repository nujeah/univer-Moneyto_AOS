package com.univer.catchit.utils;


import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;


public class ViewUtil {


    public static int getResourceById(String aString, Activity activity,String defType) {
        String packageName = activity.getPackageName();
        int resId = activity.getResources().getIdentifier(aString, defType, packageName);
        return resId;
    }

    public static void setRadiusBg(View view, String color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE); // 사각형 모양 설정
        drawable.setColor(Color.parseColor(color)); // 배경색 설정 (0xFF + 색상 코드)
        drawable.setCornerRadius(DefineUtil.DESTINY * radius); // 모서리를 둥글게 설정 (반지름)

        view.setBackground(drawable);

    }


}