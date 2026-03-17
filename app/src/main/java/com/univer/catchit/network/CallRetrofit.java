package com.univer.catchit.network;


import android.content.Context;
import android.os.Build;

import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.InfoOfAppUtil;
import com.univer.catchit.utils.InfoOfDeviceUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;

import org.greenrobot.eventbus.EventBus;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CallRetrofit {

    private NetworkCallback callback;
    private Context context;

    private Disposable backgroundTask;


    public interface NetworkCallback{
        void onNetworkStart(int networkCode);
        void onNetworkEnd(int networkCode, NetworkJson resultJson);
        void onNetworkFail(int networkCode, NetworkJson resultJson);
    }
    public interface NetworkDownloadCallback{
        void onDownloadStart();
        void onDownloadProgress(long totalSzie,long progressSize);
        void onDownloadEnd(String downloadFilePath);
        void onDownloadFail();
    }

    public CallRetrofit(NetworkCallback callback, Context context){
        this.callback = callback;
        this.context = context;
    }

    public void version(String appSignatures){
        HashMap<String,String> form = getCommonForm();
        form.put("client_type","android");
        if(!TextUtil.isNull(appSignatures)) form.put("hash_id",appSignatures);
        api(NetworkConstant.VERSION, RetrofitClient.getApiService().version(form));
    }

    public void profile(int apiType, NetworkData data){
        HashMap<String,String> form = getCommonForm();
        form.put("func_type",data.func_type);
        if(!TextUtil.isNull(data.marketing_agree_yn)) form.put("marketing_agree_yn", data.marketing_agree_yn);
        if(!TextUtil.isNull(data.point_alarm_yn)) form.put("point_alarm_yn", data.point_alarm_yn);
        if(!TextUtil.isNull(data.product_alarm_yn)) form.put("product_alarm_yn", data.product_alarm_yn);
        if(!TextUtil.isNull(data.event_alarm_yn)) form.put("event_alarm_yn", data.event_alarm_yn);
        if(!TextUtil.isNull(data.today_remain_alarm_yn)) form.put("today_remain_alarm_yn", data.today_remain_alarm_yn);
        if(!TextUtil.isNull(data.withdrawal_reason))form.put("withdrawal_reason", data.withdrawal_reason);
        if(!TextUtil.isNull(data.unclaimed_reward_notification_yn)) form.put("unclaimed_reward_notification_yn", data.unclaimed_reward_notification_yn);
        if(!TextUtil.isNull(data.pedometer_alarm_yn)) form.put("pedometer_alarm_yn", data.pedometer_alarm_yn);
        if(!TextUtil.isNull(data.today_attend_alarm_yn)) form.put("today_attend_alarm_yn",data.today_attend_alarm_yn);

        if(!TextUtil.isNull(data.mobile))form.put("mobile", data.mobile);
        if(!TextUtil.isNull(data.mobile_auth_id))form.put("mobile_auth_id", data.mobile_auth_id);
        if(!TextUtil.isNull(data.birth_date))form.put("birth_date", data.birth_date);
        if(!TextUtil.isNull(data.mission_id))form.put("mission_id", data.mission_id);
        if(!TextUtil.isNull(data.foot_value)) form.put("foot_value",data.foot_value);
        if(!TextUtil.isNull(data.log_comment)) form.put("log_comment",data.log_comment);
        if(!TextUtil.isNull(data.order_info)) form.put("order_info",data.order_info);
        if(!TextUtil.isNull(data.user_pet_id)) form.put("user_pet_id",data.user_pet_id);
        if(!TextUtil.isNull(data.attend_mission_id)) form.put("attend_mission_id",data.attend_mission_id);
        if(!TextUtil.isNull(data.attend_day)) form.put("attend_day",data.attend_day);
        if(!TextUtil.isNull(data.receive_yn)) form.put("receive_yn",data.receive_yn);
        if(!TextUtil.isNull(data.reword_type)) form.put("reword_type",data.reword_type);
        if(!TextUtil.isNull(data.page))form.put("page",data.page);
        if(!TextUtil.isNull(data.limit))form.put("limit",data.limit);
        if(!TextUtil.isNull(data.invite_code)) form.put("invite_code",data.invite_code);
        if(!TextUtil.isNull(data.invite_id)) form.put("invite_id",data.invite_id);
        if(!TextUtil.isNull(data.pet_id)) form.put("pet_id",data.pet_id);

        api(apiType, RetrofitClient.getApiService().profile(form));
    }

    public void marker(int apiType, NetworkData data){
        HashMap<String,String> form = getCommonForm();
        form.put("func_type",data.func_type);
        if(!TextUtil.isNull(data.latitude)) form.put("latitude",data.latitude);
        if(!TextUtil.isNull(data.longitude)) form.put("longitude",data.longitude);
        if(!TextUtil.isNull(data.distance)) form.put("distance",data.distance);
        if(!TextUtil.isNull(data.marker_id))form.put("marker_id",data.marker_id);
        if(!TextUtil.isNull(data.user_pet_id))form.put("user_pet_id",data.user_pet_id);
        if(!TextUtil.isNull(data.act_id))form.put("act_id",data.act_id);
        if(!TextUtil.isNull(data.my_latitude)) form.put("my_latitude",data.my_latitude);
        if(!TextUtil.isNull(data.my_longitude)) form.put("my_longitude",data.my_longitude);
        if(!TextUtil.isNull(data.number)) form.put("number",data.number);
        if(!TextUtil.isNull(data.upt_date)) form.put("upt_date",data.upt_date);

        api(apiType, RetrofitClient.getApiService().marker(form));
    }

    public void christmasbell(int apiType, NetworkData data){
        HashMap<String,String> form = getCommonForm();
        form.put("func_type",data.func_type);
        if(!TextUtil.isNull(data.marker_id)) form.put("marker_id",data.marker_id);
        if(!TextUtil.isNull(data.bell_count)) form.put("bell_count",data.bell_count);
        if(!TextUtil.isNull(data.christmasbox_id)) form.put("christmasbox_id",data.christmasbox_id);


        api(apiType, RetrofitClient.getApiService().christmasbell(form));
    }



    public void main(int apiType, NetworkData data){
        HashMap<String,String> form = getCommonForm();
        form.put("func_type",data.func_type);
        if(!TextUtil.isNull(data.finish_yn))form.put("finish_yn",data.finish_yn);

        api(apiType, RetrofitClient.getApiService().main(form));
    }


    public void pet(int apiType, NetworkData data){
        HashMap<String,String> form = getCommonForm();
        form.put("func_type",data.func_type);
        if(!TextUtil.isNull(data.exclude_yn)) form.put("exclude_yn", data.exclude_yn);
        if(!TextUtil.isNull(data.pet_id))form.put("pet_id", data.pet_id);
        if(!TextUtil.isNull(data.latitude)) form.put("latitude",data.latitude);
        if(!TextUtil.isNull(data.longitude)) form.put("longitude",data.longitude);
        if(!TextUtil.isNull(data.user_pet_id)) form.put("user_pet_id",data.user_pet_id);
        if(!TextUtil.isNull(data.marker_id))form.put("marker_id",data.marker_id);
        if(!TextUtil.isNull(data.pet_image_id)) form.put("pet_image_id",data.pet_image_id);
        if(!TextUtil.isNull(data.exploration_id)) form.put("exploration_id",data.exploration_id);
        api(apiType, RetrofitClient.getApiService().pet(form));
    }

    public void product(int apiType, NetworkData data){
        HashMap<String,String> form = getCommonForm();
        form.put("func_type",data.func_type);
        if(!TextUtil.isNull(data.pet_id))form.put("pet_id", data.pet_id);
        if(!TextUtil.isNull(data.pet_image_id)) form.put("pet_image_id",data.pet_image_id);
        if(!TextUtil.isNull(data.store_payment_yn)) form.put("store_payment_yn",data.store_payment_yn);
        if(!TextUtil.isNull(data.order_info)) form.put("order_info",data.order_info);
        api(apiType, RetrofitClient.getApiService().product(form));
    }

    public void gift(int apiType, NetworkData data){
        HashMap<String,String> form = getCommonForm();
        form.put("func_type",data.func_type);

        if(!TextUtil.isNull(data.cat_id))form.put("cat_id", data.cat_id);
        if(!TextUtil.isNull(data.keyword))form.put("keyword", data.keyword);
        if(!TextUtil.isNull(data.rcompany_id))form.put("rcompany_id", data.rcompany_id);
        if(!TextUtil.isNull(data.goods_type_dtl_nm)) form.put("goods_type_dtl_nm",data.goods_type_dtl_nm);
        if(!TextUtil.isNull(data.order_by))form.put("order_by", data.order_by);
        if(!TextUtil.isNull(data.brand_code)) form.put("brand_code",data.brand_code);
        if(!TextUtil.isNull(data.category1_seq)) form.put("category1_seq",data.category1_seq);
        if(!TextUtil.isNull(data.page))form.put("page", data.page);
        if(!TextUtil.isNull(data.limit))form.put("limit", data.limit);
        if(!TextUtil.isNull(data.use_type))form.put("use_type",data.use_type);
        if(!TextUtil.isNull(data.gift_id))form.put("gift_id",data.gift_id);
        if(!TextUtil.isNull(data.user_gift_id))form.put("user_gift_id",data.user_gift_id);
        if(!TextUtil.isNull(data.exchange_use_yn)) form.put("exchange_use_yn",data.exchange_use_yn);
        api(apiType, RetrofitClient.getApiService().gift(form));
    }

    public void login(int apiType,NetworkData data){
        HashMap<String,String> form = getCommonForm();
        if(!TextUtil.isNull(data.name))form.put("name",data.name);
        if(!TextUtil.isNull(data.mobile))form.put("mobile",data.mobile);
        if(!TextUtil.isNull(data.mobile_auth_id))form.put("mobile_auth_id",data.mobile_auth_id);
        if(!TextUtil.isNull(data.birth_date))form.put("birth_date",data.birth_date);
        api(apiType, RetrofitClient.getApiService().login(form));
    }

    public void join(int apiType,NetworkData data){
        HashMap<String,String> form = getCommonForm();
        if(!TextUtil.isNull(data.func_type))  form.put("func_type",data.func_type);
        if(!TextUtil.isNull(data.name))  form.put("name",data.name);
        if(!TextUtil.isNull(data.birth_date))  form.put("birth_date",data.birth_date);
        if(!TextUtil.isNull(data.mobile))form.put("mobile",data.mobile);
        if(!TextUtil.isNull(data.mobile_auth_id))form.put("mobile_auth_id",data.mobile_auth_id);
        if(!TextUtil.isNull(data.child_yn))form.put("child_yn",data.child_yn);


        if(!TextUtil.isNull(data.auth_di))form.put("auth_di",data.auth_di);
        if(!TextUtil.isNull(data.auth_gender))form.put("auth_gender",data.auth_gender);
        if(!TextUtil.isNull(data.auth_birthdate))form.put("auth_birthdate",data.auth_birthdate);
        if(!TextUtil.isNull(data.auth_mobile))form.put("auth_mobile",data.auth_mobile);

        if(TextUtil.isNull(data.func_type)){
            if(!TextUtil.isNull(PrefUtil.getInstance().getStringPreference(DefineUtil.PREFKEY.RECOMMAND_USER_ID))){
                form.put("invite_code",PrefUtil.getInstance().getStringPreference(DefineUtil.PREFKEY.RECOMMAND_USER_ID));
            PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.RECOMMAND_USER_ID,"");
            }
        }


        api(apiType, RetrofitClient.getApiService().join(form));
    }


    public void mobile(int apiType,NetworkData data){
        HashMap<String,String> form = getCommonForm();
        form.put("func_type",data.func_type);
        if(!TextUtil.isNull(data.mobile))form.put("mobile",data.mobile);
        if(!TextUtil.isNull(data.auth_number))form.put("auth_number",data.auth_number);
        if(!TextUtil.isNull(data.auto_yn))form.put("auto_yn",data.auto_yn);
        if(!TextUtil.isNull(data.hash_id)) form.put("hash_id",data.hash_id);
        api(apiType, RetrofitClient.getApiService().mobile(form));
    }







    public void board(int apiType,NetworkData data){
        HashMap<String,String> form = getCommonForm();
        form.put("func_type",data.func_type);
        if(!TextUtil.isNull(data.board_type))form.put("board_type",data.board_type);
        if(!TextUtil.isNull(data.board_id)) form.put("board_id",data.board_id);
        api(apiType, RetrofitClient.getApiService().board(form));
    }

    public void find(int apiType,NetworkData data){
        HashMap<String,String> form = getCommonForm();
        form.put("func_type",data.func_type);
        if(!TextUtil.isNull(data.mobile))form.put("mobile",data.mobile);
        if(!TextUtil.isNull(data.mobile_auth_id))form.put("mobile_auth_id",data.mobile_auth_id);
        if(!TextUtil.isNull(data.birth_date))form.put("birth_date",data.birth_date);
        api(apiType, RetrofitClient.getApiService().find(form));
    }

    public void coupang(int apiType,NetworkData data){
        HashMap<String,String> form = getCommonForm();
        form.put("func_type",data.func_type);
        if(!TextUtil.isNull(data.coupang_alarm_yn))form.put("coupang_alarm_yn",data.coupang_alarm_yn);
        if(!TextUtil.isNull(data.mission_id)) form.put("mission_id",data.mission_id);
        api(apiType, RetrofitClient.getApiService().coupang(form));
    }


    public void sns(int apiType,NetworkData data){
        HashMap<String,String> form = getCommonForm();
        form.put("func_type",data.func_type);
        if(!TextUtil.isNull(data.join_type))form.put("join_type",data.join_type);
        if(!TextUtil.isNull(data.sns_id))form.put("sns_id",data.sns_id);
        if(!TextUtil.isNull(data.mobile))form.put("mobile",data.mobile);
        if(!TextUtil.isNull(data.mobile_auth_id))form.put("mobile_auth_id",data.mobile_auth_id);
        if(!TextUtil.isNull(data.nickname))form.put("nickname",data.nickname);
        if(!TextUtil.isNull(data.name))form.put("name",data.name);
        if(!TextUtil.isNull(data.email))form.put("email",data.email);
        if(!TextUtil.isNull(data.gender))form.put("gender",data.gender);
        if(!TextUtil.isNull(data.profile_image_path))form.put("profile_image_path",data.profile_image_path);
        if(!TextUtil.isNull(data.birth_date))form.put("birth_date",data.birth_date);
        if(!TextUtil.isNull(data.child_yn))form.put("child_yn",data.child_yn);

        if(!TextUtil.isNull(data.auth_di))form.put("auth_di",data.auth_di);
        if(!TextUtil.isNull(data.auth_mobile))form.put("auth_mobile",data.auth_mobile);
        if(!TextUtil.isNull(data.auth_gender))form.put("auth_gender",data.auth_gender);
        if(!TextUtil.isNull(data.auth_birthdate))form.put("auth_birthdate",data.auth_birthdate);

        if(data.func_type.equals("join")){
            if(!TextUtil.isNull(PrefUtil.getInstance().getStringPreference(DefineUtil.PREFKEY.RECOMMAND_USER_ID))){
                form.put("invite_code",PrefUtil.getInstance().getStringPreference(DefineUtil.PREFKEY.RECOMMAND_USER_ID));
                PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.RECOMMAND_USER_ID,"");
            }
        }


        api(apiType, RetrofitClient.getApiService().sns(form));
    }




    public HashMap<String,String> getCommonForm(){
        HashMap<String,String> form = new HashMap<String,String>();
        form.put("os","android");
        form.put("device_id", InfoOfDeviceUtil.getDeviceId(context));
        form.put("device_model", InfoOfDeviceUtil.getDeviceModel());
        if(!TextUtil.isNull(PrefUtil.getInstance().getStringPreference(DefineUtil.PREFKEY.PUSH_TOKEN)))form.put("device_push_token", PrefUtil.getInstance().getStringPreference(DefineUtil.PREFKEY.PUSH_TOKEN));

        form.put("device_os_version",""+ Build.VERSION.SDK_INT);
        form.put("user_current_app_version", InfoOfAppUtil.getVersionName(context));
        form.put("language_code", InfoOfDeviceUtil.getLanguageInfo(context));
        form.put("nation_code", InfoOfDeviceUtil.getCountryInfo(context));
        if(ProjectManager.isLogin()){
            form.put("token", ProjectManager.getAccessToken());
        }
//        if(GPSService.lastLoc!=null){
//            form.put("latitude", ""+GPSService.lastLoc.getLatitude());
//            form.put("longitude", ""+GPSService.lastLoc.getLongitude());
//
//        }
        return form;
    }
    public HashMap<String,RequestBody> getCommonForm2(){
        HashMap<String,RequestBody> form = new HashMap<String,RequestBody>();

        form.put("os", RequestBody.create(MediaType.parse("text/plain"), "android"));
        form.put("device_id", RequestBody.create(MediaType.parse("text/plain"), InfoOfDeviceUtil.getDeviceId(context)));
        form.put("device_model", RequestBody.create(MediaType.parse("text/plain"), InfoOfDeviceUtil.getDeviceModel()));
        form.put("device_push_token", RequestBody.create(MediaType.parse("text/plain"), PrefUtil.getInstance().getStringPreference(DefineUtil.PREFKEY.PUSH_TOKEN)));
        form.put("device_os_version", RequestBody.create(MediaType.parse("text/plain"), ""+ Build.VERSION.SDK_INT));
        form.put("user_current_app_version", RequestBody.create(MediaType.parse("text/plain"), InfoOfAppUtil.getVersionName(context)));
        form.put("language_code", RequestBody.create(MediaType.parse("text/plain"), InfoOfDeviceUtil.getLanguageInfo(context)));
        form.put("nation_code", RequestBody.create(MediaType.parse("text/plain"), InfoOfDeviceUtil.getCountryInfo(context)));


        if(ProjectManager.isLogin()){
            form.put("token", RequestBody.create(MediaType.parse("text/plain"), ProjectManager.getAccessToken()));
        }
        return form;
    }


    public void marker(NetworkData data, File receipt_image){
        HashMap<String,RequestBody> form = getCommonForm2();

        form.put("func_type", RequestBody.create(MediaType.parse("text/plain"), data.func_type));
        if(!TextUtil.isNull(data.marker_id))  form.put("marker_id", RequestBody.create(MediaType.parse("text/plain"), data.marker_id));
        if(!TextUtil.isNull(data.latitude))  form.put("latitude", RequestBody.create(MediaType.parse("text/plain"), data.latitude));
        if(!TextUtil.isNull(data.longitude))  form.put("longitude", RequestBody.create(MediaType.parse("text/plain"), data.longitude));


        // Uri 타입의 파일경로를 가지는 RequestBody 객체 생성
        MultipartBody.Part filePart1  =null;

        if(receipt_image!=null){
            RequestBody fileBody1 = RequestBody.create(MediaType.parse("image/png"), receipt_image);
            filePart1 = MultipartBody.Part.createFormData("receipt_image", receipt_image.getName(), fileBody1);
        }


        int apiKey =NetworkConstant.MARKER_GET_POINT;
        api(apiKey, RetrofitClient.getApiService().marker(form,filePart1));
    }

    public void board(String title, String comment, File file1, File file2, File file3,String email){
        HashMap<String,RequestBody> form = getCommonForm2();

        form.put("func_type", RequestBody.create(MediaType.parse("text/plain"), "inquiry_write"));
        if(!TextUtil.isNull(title))  form.put("title", RequestBody.create(MediaType.parse("text/plain"), title));
        if(!TextUtil.isNull(comment))  form.put("comment", RequestBody.create(MediaType.parse("text/plain"), comment));

        if(!TextUtil.isNull(email))  form.put("email", RequestBody.create(MediaType.parse("text/plain"), email));

        // Uri 타입의 파일경로를 가지는 RequestBody 객체 생성
        MultipartBody.Part filePart1  =null;
        MultipartBody.Part filePart2  =null;
        MultipartBody.Part filePart3  =null;

        if(file1!=null){
            RequestBody fileBody1 = RequestBody.create(MediaType.parse("image/png"), file1);
            filePart1 = MultipartBody.Part.createFormData("inquiry_file1", file1.getName(), fileBody1);
        }
        if(file2!=null){
            RequestBody fileBody2 = RequestBody.create(MediaType.parse("image/png"), file2);
            filePart2 = MultipartBody.Part.createFormData("inquiry_file2", file2.getName(), fileBody2);
        }
        if(file3!=null){
            RequestBody fileBody3 = RequestBody.create(MediaType.parse("image/png"), file3);
            filePart3 = MultipartBody.Part.createFormData("inquiry_file3", file3.getName(), fileBody3);
        }

        int apiKey =NetworkConstant.INQUIRY_WRITE;
        api(apiKey, RetrofitClient.getApiService().board(form,filePart1,filePart2,filePart3));
    }


    public void downloadFileWithDynamicUrlSync(String fileUrl, NetworkDownloadCallback callback){
        Call<ResponseBody> call = RetrofitClient.getApiService().downloadFileWithDynamicUrlSync(fileUrl);
        callback.onDownloadStart();
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Debug.showDebug("server contacted and has file");

                    backgroundTask = Observable.fromCallable(() -> {

                        String fileName = fileUrl.substring(fileUrl.lastIndexOf('/') + 1);
                        String downloadFilePath = writeResponseBodyToDisk(response.body(),callback,fileName);
                        if(!TextUtil.isNull(downloadFilePath))callback.onDownloadEnd(downloadFilePath);
                        else callback.onDownloadFail();

                        return downloadFilePath;

                    }).subscribeOn(Schedulers.io())
                            .observeOn(AndroidSchedulers.mainThread())
                            .subscribe((result)->{
                                backgroundTask.dispose();
                                Debug.showDebug(">>>>>>>>>>>>>>> result >>>>>>>>>>>>>" +result);
                    });

                } else {
                    Debug.showDebug("server contact failed");
                    callback.onDownloadFail();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Debug.showDebug("error >> "+t.toString());
                callback.onDownloadFail();
            }
        });

    }
    private String writeResponseBodyToDisk(ResponseBody body,NetworkDownloadCallback callback,String fileName) {
        try {
            // todo change the file location/name according to your needs
            File futureStudioIconFile = new File(context.getFilesDir() + File.separator + fileName);
            Debug.showDebug(">>>"+futureStudioIconFile);

            InputStream inputStream = null;
            OutputStream outputStream = null;

            try {
                byte[] fileReader = new byte[4096];

                long fileSize = body.contentLength();
                long fileSizeDownloaded = 0;
                callback.onDownloadProgress(fileSize,0);

                inputStream = body.byteStream();
                outputStream = new FileOutputStream(futureStudioIconFile);

                while (true) {
                    int read = inputStream.read(fileReader);

                    if (read == -1) {
                        break;
                    }

                    outputStream.write(fileReader, 0, read);

                    fileSizeDownloaded += read;
                    callback.onDownloadProgress(fileSize,fileSizeDownloaded);
                    Debug.showDebug("file download: " + fileSizeDownloaded + " of " + fileSize);
                }

                outputStream.flush();

                return futureStudioIconFile.getAbsolutePath();
            } catch (IOException e) {
                return null;
            } finally {
                if (inputStream != null) {
                    inputStream.close();
                }

                if (outputStream != null) {
                    outputStream.close();
                }
            }
        } catch (IOException e) {
            return null;
        }
    }


    public void api(int code, Call<NetworkJson> call){
        if(callback!=null) callback.onNetworkStart(code);
        call.enqueue(new Callback<NetworkJson>() {
            @Override
            public void onResponse(Call<NetworkJson> call, Response<NetworkJson> response) {
                if(callback!=null && response.body()!=null){
                    if(response.body().result) callback.onNetworkEnd(code, response.body());
                    else callback.onNetworkFail(code, response.body());
                }
            }
            @Override
            public void onFailure(Call<NetworkJson> call, Throwable t) {
                Debug.showDebug(">>> onFailure");
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.NETWORK_CONNECT_FAIL));
            }
        });
    }


}
