package com.univer.catchit.view.screen.sub.fragment;

import android.graphics.Bitmap;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.squareup.picasso.Picasso;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMyInquiryWriteBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.listener.TakePictureListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.FileUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.io.File;


public class FragmentMyInquiryWrite extends BaseFragment {

    private int subType=-1;
    private FragmentMyInquiryWriteBinding binding;
    private BaseActivity baseActivity;

    private File file1;
    private File file2;
    private File file3;



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMyInquiryWriteBinding.inflate(inflater, container, false);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        init();

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this);
    }

    @Override
    public void init() {

        /*
        타이틀 설정
         */
        if(!ProjectManager.isLogin()){
            binding.viewTitle2.getRoot().setVisibility(View.VISIBLE);
            binding.viewTitle2.imgBack.setVisibility(View.VISIBLE);
            binding.viewTitle2.txtTitle.setText("1:1 문의");
            binding.viewTitle2.imgBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    baseActivity.getOnBackPressedDispatcher().onBackPressed();
                }
            });
        }

        binding.llImageDel1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                file1 = null;
                binding.imgFile1.setImageBitmap(null);
                fileRefresh();
            }
        });
        binding.llImageDel2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                file2 = null;
                binding.imgFile2.setImageBitmap(null);
                fileRefresh();
            }
        });
        binding.llImageDel3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                file3 = null;
                binding.imgFile3.setImageBitmap(null);
                fileRefresh();
            }
        });

        binding.llTotalFile1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.viewInquiryTitle.clearFocus();
                binding.viewInquiryComment.clearFocus();
                baseActivity.setTakePictureListener(new TakePictureListener() {
                    @Override
                    public void takePicture(Bitmap bm) {

                    }

                    @Override
                    public void takePicture(Bitmap bm, String imageFilePath) {
                       // binding.imgFile1.setImageBitmap(bm);
                        String imageFileName = System.currentTimeMillis() + "_inquiry.png";
                        file1 = new File(getActivity().getFilesDir(), imageFileName);
                        String newPath = file1.getAbsolutePath();
                        try {
                            FileUtil.filecopy(imageFilePath, newPath);
                        } catch (Exception err) {

                        }
                        int width = DefineUtil.PHONE_W / 3;
                        Picasso.get().load(file1).resize(width,0).into(binding.imgFile1);
                        fileRefresh();


                    }

                    @Override
                    public void takeFile(String filePath, String mimeType) {
                        if (TextUtil.isNull(filePath)) return;
                    }
                });
                baseActivity.album();
            }
        });

        binding.llTotalFile2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.viewInquiryTitle.clearFocus();
                binding.viewInquiryComment.clearFocus();
                baseActivity.setTakePictureListener(new TakePictureListener() {
                    @Override
                    public void takePicture(Bitmap bm) {

                    }

                    @Override
                    public void takePicture(Bitmap bm, String imageFilePath) {
                       // binding.imgFile2.setImageBitmap(bm);
                        String imageFileName = System.currentTimeMillis() + "_inquiry.png";
                        file2 = new File(getActivity().getFilesDir(), imageFileName);
                        String newPath = file2.getAbsolutePath();
                        try {
                            FileUtil.filecopy(imageFilePath, newPath);
                        } catch (Exception err) {

                        }
                        int width = DefineUtil.PHONE_W / 3;
                        Picasso.get().load(file2).resize(width,0).into(binding.imgFile2);
                        fileRefresh();


                    }

                    @Override
                    public void takeFile(String filePath, String mimeType) {
                        if (TextUtil.isNull(filePath)) return;
                    }
                });
                baseActivity.album();
            }
        });

        binding.llTotalFile3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.viewInquiryTitle.clearFocus();
                binding.viewInquiryComment.clearFocus();
                baseActivity.setTakePictureListener(new TakePictureListener() {
                    @Override
                    public void takePicture(Bitmap bm) {

                    }

                    @Override
                    public void takePicture(Bitmap bm, String imageFilePath) {
                        //binding.imgFile3.setImageBitmap(bm);
                        String imageFileName = System.currentTimeMillis() + "_inquiry.png";
                        file3 = new File(getActivity().getFilesDir(), imageFileName);
                        String newPath = file3.getAbsolutePath();
                        try {
                            FileUtil.filecopy(imageFilePath, newPath);
                        } catch (Exception err) {

                        }
                        int width = DefineUtil.PHONE_W / 3;
                        Picasso.get().load(file3).resize(width,0).into(binding.imgFile3);
                        fileRefresh();


                    }

                    @Override
                    public void takeFile(String filePath, String mimeType) {
                        if (TextUtil.isNull(filePath)) return;
                    }
                });
                baseActivity.album();
            }
        });
        binding.txtInquiryWrite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String title = binding.viewInquiryTitle.getString();
                String comment = binding.viewInquiryComment.getString();
                if(!ProjectManager.isLogin()){
                    NetworkData inquiryInfo = new NetworkData();
                    inquiryInfo.title = title;
                    inquiryInfo.comment = comment;
                    inquiryInfo.file1 =  file1;
                    inquiryInfo.file2 = file2;
                    inquiryInfo.file3 = file3;
                    baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_INQUIRY_EMAIL_INPUT, inquiryInfo, false);
                }else{
                    callRetrofit.board(title,comment,file1,file2,file3,"");
                }


            }
        });

        binding.viewInquiryTitle.setViewId("viewInquiryTitle");
        binding.viewInquiryComment.setViewId("viewInquiryComment");


        btnCheck();
        fileRefresh();

    }



    private void btnCheck(){
        String title = binding.viewInquiryTitle.getString();
        String comment = binding.viewInquiryComment.getString();
        binding.txtInquiryWrite.setEnabled(false);
        if(!TextUtil.isNull(title) && !TextUtil.isNull(comment)){
            binding.txtInquiryWrite.setEnabled(true);
        }

    }

    private void fileRefresh(){
        binding.llNoImage1.setVisibility(View.GONE);
        binding.llImage1.setVisibility(View.GONE);
        if(file1 !=null){
            binding.llImage1.setVisibility(View.VISIBLE);
        }else{
            binding.llNoImage1.setVisibility(View.VISIBLE);
        }

        binding.llNoImage2.setVisibility(View.GONE);
        binding.llImage2.setVisibility(View.GONE);
        if(file2 !=null){
            binding.llImage2.setVisibility(View.VISIBLE);
        }else{
            binding.llNoImage2.setVisibility(View.VISIBLE);
        }

        binding.llNoImage3.setVisibility(View.GONE);
        binding.llImage3.setVisibility(View.GONE);
        if(file3 !=null){
            binding.llImage3.setVisibility(View.VISIBLE);
        }else{
            binding.llNoImage3.setVisibility(View.VISIBLE);
        }

    }


    @Override
    public void dataUpdate() {


    }

    @Override
    public void uiRefresh() {


    }

    @Override
    public void onBack() {

    }
    private void initForm(){

        binding.viewInquiryTitle.setString(null);
        binding.viewInquiryComment.setString(null);
        file1 = null;
        file2 = null;
        file3 = null;
        binding.imgFile1.setImageBitmap(null);
        binding.imgFile2.setImageBitmap(null);
        binding.imgFile3.setImageBitmap(null);
        fileRefresh();
        btnCheck();
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                binding.scrollInquiry.setScrollY(0);
            }
        },300);
    }

    @Override
    public void onNetworkStart(int networkCode) {
        super.onNetworkStart(networkCode);
    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);
        if(networkCode == NetworkConstant.INQUIRY_WRITE){
            baseActivity.showAlert(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.INQUIRY_REG_COMPLETE));
                    initForm();
                }
            },"확인","문의 접수 완료","답변이 완료되면 알려드릴게요.",true);
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);

    }

    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.EDIT_INPUT_START)btnCheck();
        if(event.getEvent() == EventData.EVENTBUS_TYPE.INQUIRY_REG_COMPLETE_NO_LOGIN){
            baseActivity.finish();
        }
    }

}



