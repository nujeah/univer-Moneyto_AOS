package com.univer.catchit.network;






import com.univer.catchit.data.NetworkJson;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.FieldMap;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.PartMap;
import retrofit2.http.Streaming;
import retrofit2.http.Url;

public interface RetrofitAPI {


    @FormUrlEncoded
    @POST("version")
    Call<NetworkJson> version(@FieldMap Map<String, String> form);

    @FormUrlEncoded
    @POST("mobile")
    Call<NetworkJson> mobile(@FieldMap Map<String, String> form);


    @FormUrlEncoded
    @POST("join")
    Call<NetworkJson> join(@FieldMap Map<String, String> form);

    @FormUrlEncoded
    @POST("profile")
    Call<NetworkJson> profile(@FieldMap Map<String, String> form);

    @FormUrlEncoded
    @POST("marker")
    Call<NetworkJson> marker(@FieldMap Map<String, String> form);

    @FormUrlEncoded
    @POST("christmasbell")
    Call<NetworkJson> christmasbell(@FieldMap Map<String, String> form);


    @Multipart
    @POST("marker")
    Call<NetworkJson> marker(@PartMap Map<String, RequestBody> form ,
                            @Nullable @Part MultipartBody.Part file);



    @FormUrlEncoded
    @POST("main")
    Call<NetworkJson> main(@FieldMap Map<String, String> form);


    @FormUrlEncoded
    @POST("pet")
    Call<NetworkJson> pet(@FieldMap HashMap<String, String> form);

    @FormUrlEncoded
    @POST("product")
    Call<NetworkJson> product(@FieldMap HashMap<String, String> form);


    @FormUrlEncoded
    @POST("gift")
    Call<NetworkJson> gift(@FieldMap HashMap<String, String> form);






    @Multipart
    @POST("common/profile")
    Call<NetworkJson> profile(@PartMap Map<String, RequestBody> form , @Nullable @Part MultipartBody.Part file);


    @FormUrlEncoded
    @POST("sns")
    Call<NetworkJson> sns(@FieldMap Map<String, String> form);

    @FormUrlEncoded
    @POST("login")
    Call<NetworkJson> login(@FieldMap Map<String, String> form);




    @FormUrlEncoded
    @POST("board")
    Call<NetworkJson> board(@FieldMap Map<String, String> form);

    @FormUrlEncoded
    @POST("find")
    Call<NetworkJson> find(@FieldMap Map<String, String> form);

    @FormUrlEncoded
    @POST("coupang")
    Call<NetworkJson> coupang(@FieldMap Map<String, String> form);



    @FormUrlEncoded
    @POST("run")
    Call<NetworkJson> run(@FieldMap Map<String, String> form);

    @FormUrlEncoded
    @POST("card")
    Call<NetworkJson> card(@FieldMap Map<String, String> form);

    @FormUrlEncoded
    @POST("path")
    Call<NetworkJson> path(@FieldMap Map<String, String> form);


    @FormUrlEncoded
    @POST("station")
    Call<NetworkJson> station(@FieldMap Map<String, String> form);


    @Multipart
    @POST("board")
    Call<NetworkJson> board(@PartMap Map<String, RequestBody> form ,
                            @Nullable @Part MultipartBody.Part file1,
                            @Nullable @Part MultipartBody.Part file2,
                            @Nullable @Part MultipartBody.Part file3);



    @GET
    @Streaming
    Call<ResponseBody> downloadFileWithDynamicUrlSync(@Url String url);


}
