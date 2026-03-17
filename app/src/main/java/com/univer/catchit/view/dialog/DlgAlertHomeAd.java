package com.univer.catchit.view.dialog;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import androidx.fragment.app.DialogFragment;
import com.squareup.picasso.Picasso;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgAlertHomeAdBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.MoveUtil;
import com.univer.catchit.utils.PrefUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TimeUtil;
import java.util.Calendar;
import java.util.Random;


public class DlgAlertHomeAd extends BaseDlgFragment {


    private DlgAlertHomeAdBinding binding;
    public DialogListener dlgListener;
    private int randomAdNumber;

    public void setDialogSetting(DialogListener listener) {
        this.dlgListener = listener;
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgAlertHomeAdBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    @Override
    public void init() {

        /*
        광고 설정
         */
        String currentDate = TimeUtil.calToDateString(Calendar.getInstance(), "yyyy-MM-dd");
        binding.llGoogleAdMob.setVisibility(View.GONE);
        binding.llEtcAd.setVisibility(View.GONE);
        if (TimeUtil.isDateBetween(currentDate, DefineUtil.AD_START_DATE, DefineUtil.AD_END_DATE)) {
            binding.llEtcAd.setVisibility(View.VISIBLE);
            Random random = new Random();
            randomAdNumber = random.nextInt(3) + 1; // 1부터 3 사이의 숫자 생성
            Picasso.get().load(DefineUtil.AD_MOVE_APP_START_RES[randomAdNumber - 1]).into(binding.llAdView2);

            binding.llAdView2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dismiss();
                    String url = DefineUtil.AD_MOVE_APP_START_URL[randomAdNumber - 1];
                    MoveUtil.doExternalInternetConnectionIntent(baseActivity, url);
                }
            });
        } else {
            binding.llGoogleAdMob.setVisibility(View.VISIBLE);
            if (BaseActivity.popupAdview != null && BaseActivity.popupAdview.length > 0 && BaseActivity.popupAdview[0] != null) {
                ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView, BaseActivity.popupAdview[0]);
            } else {
                ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdView, 1);
            }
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
        binding.txtNoShowTodayAd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String key = "AD_KEY_" + TimeUtil.calToDateString(Calendar.getInstance());
                PrefUtil.getInstance().putPreference(key, "NO");
                dismiss();
            }
        });
        binding.txtClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });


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
