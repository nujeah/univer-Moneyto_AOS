package com.univer.catchit.view.dialog;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.fragment.app.DialogFragment;

import com.squareup.picasso.Picasso;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgAlertHomeNoticeBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.FileUtil;
import com.univer.catchit.utils.MoveUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.TextUtil;


public class DlgAlertHomeNotice extends BaseDlgFragment {


    private DlgAlertHomeNoticeBinding binding;
    public DialogListener dlgListener;
    private NetworkData noticeInfo;


    public void setDialogSetting(DialogListener listener,
                                 NetworkData noticeInfo) {
        this.dlgListener    =   listener;
        this.noticeInfo = noticeInfo;
    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgAlertHomeNoticeBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    @Override
    public void init() {
        if(noticeInfo == null || noticeInfo.file_info == null){
            dismiss();
            return;
        }


        /*
        클릭 설정
         */
        binding.llContent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        binding.txtNoShowNotice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String key = "NOTICE_KEY_"+noticeInfo.board_id;
                PrefUtil.getInstance().putPreference(key,"NO");
                dismiss();
            }
        });
        binding.txtClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        binding.imgNotice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                String link = noticeInfo.link;
                if(!TextUtil.isNull(link)){
                    MoveUtil.doExternalInternetConnectionIntent(baseActivity, link);
                }
            }
        });

        /*
        이미지 설정
         */
        NetworkData fileInfo = noticeInfo.file_info;
        Picasso.get().load(fileInfo.file_url).into(binding.imgNotice);


    }



    @Override
    public void dataUpdate() {

    }

    @Override
    public void uiRefresh() {

    }
    @Override
    public void dlgDismiss() {

    }

    @Override
    public void dlgCancel() {

    }


    @Override
    public void onNetworkStart(int networkCode) {

    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {

    }

    @Override
    public void onActivityCreated(Bundle arg0) {
        super.onActivityCreated(arg0);
        getDialog().getWindow()
                .getAttributes().windowAnimations = R.style.DialogAnimation;
    }
}
