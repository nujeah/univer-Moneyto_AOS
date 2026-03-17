package com.univer.catchit.utils;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;

import com.google.android.datatransport.backend.cct.BuildConfig;


public class MoveUtil {


    /**
     * this function is to move next activity from this activity
     * by parameters
     *
     * @param preAct
     * @param intent
     * @param enterAniRes
     * @param exitAniRes
     * @param isFinish
     * @param isAnimation
     */
    public static void moveActivity(Activity preAct,
                                    Intent intent,
                                    int enterAniRes,
                                    int exitAniRes,
                                    boolean isFinish,
                                    boolean isAnimation,
                                    int requestCode) {

        if (requestCode > 0)
            preAct.startActivityForResult(intent, requestCode);
        else
            preAct.startActivity(intent);

        if (isAnimation) {
            preAct.overridePendingTransition(enterAniRes, exitAniRes);
        }
        if (isFinish)
            preAct.finish();
    }





    /**
     * 외부 브라우저 연결 인텐트 메소드
     *
     * @param context
     * @param url     해당 URL값
     */
    public static void doExternalInternetConnectionIntent(Context context, String url) {
        try {
            Intent mIntent = null;
            Uri mWebUri = null;
            Context mContext = null;

            mContext = context;
            mWebUri = Uri.parse(url);
            mIntent = new Intent(Intent.ACTION_VIEW, mWebUri);
            mIntent.addCategory("android.intent.category.BROWSABLE");
            mIntent.setComponent(null);
            // forbid Intent with selector Intent
            mIntent.setSelector(null);
            mContext.startActivity(mIntent);

            mWebUri = null;
            mIntent = null;
            mContext = null;
        }catch (Exception err){};

    }

    /**
     * 앱 재시작
     * @param context
     */
    public static void reOpenApp(Context context){
        PackageManager packageManager = context.getPackageManager();
        Intent intent = packageManager.getLaunchIntentForPackage(context.getPackageName());
        ComponentName componentName = intent.getComponent(); Intent mainIntent = Intent.makeRestartActivityTask(componentName);
        context.startActivity(mainIntent);
        System.exit(0);

    }

    public static void call(Context context,  String number) {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + number));
        context.startActivity(intent);
    }

    public static void sendSms(Context context, String number){
        Uri uri = Uri.parse("smsto:"+number);
        Intent it = new Intent(Intent.ACTION_SENDTO, uri);
       // it.putExtra("sms_body", "[바닐라펫] 분양문의");
        context.startActivity(it);





    }

    public static void showDocumentFile(Uri contentUri, String fileUrl,Context context){
        Intent intent = new Intent();    intent.setAction(Intent.ACTION_VIEW);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        //
        if (fileUrl.endsWith("mp3"))     {        intent.setDataAndType(contentUri, "audio/*");    }
        else if (fileUrl.endsWith("mp4"))     {        intent.setDataAndType(contentUri, "vidio/*");    }
        else if (fileUrl.endsWith("jpg") || fileUrl.endsWith("jpeg") ||             fileUrl.endsWith("JPG") || fileUrl.endsWith("gif") ||             fileUrl.endsWith("png") || fileUrl.endsWith("bmp"))
        {        intent.setDataAndType(contentUri, "image/*");    }
        else if (fileUrl.endsWith("txt"))     {        intent.setDataAndType(contentUri, "text/*");    }
        else if (fileUrl.endsWith("doc") || fileUrl.endsWith("docx"))     {        intent.setDataAndType(contentUri, "application/msword");    }
        else if (fileUrl.endsWith("xls") || fileUrl.endsWith("xlsx"))     {        intent.setDataAndType(contentUri,                "application/vnd.ms-excel");    }
        else if (fileUrl.endsWith("ppt") || fileUrl.endsWith("pptx"))     {        intent.setDataAndType(contentUri,                "application/vnd.ms-powerpoint");    }
        else if (fileUrl.endsWith("pdf")) {        intent.setDataAndType(contentUri, "application/pdf");    }
        context.startActivity(intent);}


    public static void sendEmailToAdmin(Context context, String title, String[] receivers){
        Intent email = new Intent(Intent.ACTION_SEND);
        email.putExtra(Intent.EXTRA_SUBJECT, title);
        email.putExtra(Intent.EXTRA_EMAIL, receivers);
        email.putExtra(Intent.EXTRA_TEXT,
                String.format("App Version : %s\nDevice : %s\nAndroid(SDK) : %d(%s)\n내용 : ",
                        BuildConfig.VERSION_NAME,
                        Build.MODEL,
                        Build.VERSION.SDK_INT,
                        Build.VERSION.RELEASE));
        email.setType("message/rfc822");
        context.startActivity(email);
    }


    public static  void shareText(Context context, String title, String message, String chooserTitle) {
        try {
            Intent sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            //sendIntent.putExtra(Intent.EXTRA_SUBJECT, title);   // 제목 (이메일 등에서 사용)
            sendIntent.putExtra(Intent.EXTRA_TEXT, message);    // 공유할 본문
            sendIntent.setType("text/plain");                   // 텍스트 공유 MIME 타입

            // 앱 선택 창 띄우기
            Intent shareIntent = Intent.createChooser(sendIntent, chooserTitle);
            context.startActivity(shareIntent);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
