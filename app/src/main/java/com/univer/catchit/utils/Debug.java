package com.univer.catchit.utils;


import android.content.Context;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import com.google.android.material.snackbar.Snackbar;
import com.squareup.picasso.Picasso;
import com.univer.catchit.R;


public class Debug {
    //디버그
    public static boolean IS_DEBUG_LOG = false;
    public static boolean IS_TOAST_LOG = true;
    public static String DEBUG_TAG = "CATCHIT_LOG";

    public static void showDebug(String msg) {
        if (TextUtil.isNull(msg))
            return;
        if (IS_DEBUG_LOG) {
            Log.d(DEBUG_TAG, msg);
        }
    }

    public static void showToast(Context context, int msg) {
        if (IS_TOAST_LOG) {
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show();
        }
    }

    public static Toast toast;

    public static void showToast(Context context, String msg) {
        if (IS_TOAST_LOG && context != null) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
        }
    }

    public static void showSnackbar(View view, String msg) {
        Snackbar.make(view, msg, Snackbar.LENGTH_LONG).show();


    }

    public static void customPushToast(Context context, String message, String pointMessage, int gravity, int bottomY) {

        if (toast == null) toast = new Toast(context);

        View view = View.inflate(context, R.layout.view_toast, null);


        AppCompatTextView textView = view.findViewById(R.id.txtPushTItle);
        textView.setText(message);
        textView.setGravity(Gravity.CENTER);
        TextUtil.setTextViewColorPartial(textView, textView.getText().toString(),pointMessage,"#222222", DefineUtil.boldFont,false);




        toast.setGravity(gravity, 0, bottomY);
        toast.setDuration(10);
        toast.setView(view);
        toast.show();
    }

    public static void customHomePushToast(Context context, String message, String pointMessage, int gravity, int bottomY) {

        if (toast == null) toast = new Toast(context);

        View view = View.inflate(context, R.layout.view_home_today_toast, null);


        AppCompatTextView textView = view.findViewById(R.id.txtToastMessage);
        textView.setText(message);
        textView.setGravity(Gravity.CENTER);
        TextUtil.setTextViewColorPartial(textView, textView.getText().toString(),pointMessage,"#2cafac", DefineUtil.boldFont,false);




        toast.setGravity(gravity, 0, bottomY);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setView(view);
        toast.show();
    }

    public static void customPointPushToast(Context context, String message) {

        if (toast == null) toast = new Toast(context);

        View view = View.inflate(context, R.layout.view_point_toast, null);


        AppCompatTextView textView = view.findViewById(R.id.txtReceivePoint);
        textView.setText(message);
        textView.setGravity(Gravity.CENTER);


        toast.setGravity(Gravity.TOP, 0, (int) (DefineUtil.DESTINY * 20));
        toast.setDuration(2500);
        toast.setView(view);
        toast.show();
    }




}
