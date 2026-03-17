package com.univer.catchit.view.screen.view;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.squareup.picasso.Picasso;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.databinding.ViewSendingPetPopupBinding;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.Calendar;

import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroViewAd;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;


public class SendingPetPopupView extends HomeParentView {


    private ViewSendingPetPopupBinding binding;
    private BaseActivity baseActivity;
    private NetworkData data;


    public void setData(NetworkData data) {
        this.data = data;
    }

    ;

    public void setBaseActivity(BaseActivity baseActivity) {
        this.baseActivity = baseActivity;
    }


    public SendingPetPopupView(Context context) {
        super(context);
        init();
    }

    public SendingPetPopupView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SendingPetPopupView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }


    public void init() {

        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        LayoutInflater inflater = (LayoutInflater)
                getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        binding = ViewSendingPetPopupBinding.inflate(inflater);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        binding.getRoot().setLayoutParams(params);
        addView(binding.getRoot());

        //ProjectManager.setGoogleAdMobBanner(getContext(), binding.llAdView, 0);




    }

    private DaroBannerAdView daroBannerAdView;

    @Override
    public void dismissView() {
        super.dismissView();
        if(daroBannerAdView!=null)daroBannerAdView.destroy();
    }

    @Override
    public void open(NetworkData data) {
        super.open(data);
        this.data = data;
        resetPosition();
        refresh();

//        if(ProjectManager.isDaro()){
//            daroBannerAdView = ProjectManager.setDaroBanner(baseActivity, binding.llAdView,
//                    "a88c5641-b900-47fe-abda-12666fa4cbc1",
//                    "moneyto_aos_banner_bottomsheet",
//                    DaroBannerSize.Banner,
//                    new DaroAdViewListener() {
//                        @Override
//                        public void onAdImpression(@NonNull DaroAdInfo daroAdInfo) {
//
//                        }
//
//                        @Override
//                        public void onAdClicked(@NonNull DaroAdInfo daroAdInfo) {
//
//                        }
//
//                        @Override
//                        public void onAdLoadSuccess(@NonNull DaroViewAd ad, @NonNull DaroAdInfo daroAdInfo) {
//                            Debug.showDebug("onAdLoadSuccess");
//                        }
//
//                        @Override
//                        public void onAdLoadFail(@NonNull DaroAdLoadError daroAdLoadError) {
//                            Debug.showDebug("daroAdLoadError ------->>"+daroAdLoadError.getMessage());
//                        }
//                    }
//            );
//        }else{
//            ProjectManager.setGoogleAdMobBanner(getContext(), binding.llAdView, 0);
//        }



    }

    private void refresh() {
        if (data != null) {
            Picasso.get().load(data.basic_image_path_no_bg).into(binding.imgPet);
            binding.txtPetFootValue.setText(TextUtil.makeStringWithComma(data.foot_value, false) + " 걸음까지 함께 채워드릴게요!");
            //String expectTime = TimeUtil.timeConvert(data.end_expect_time,"yyyy-MM-dd HH:mm:ss", "a hh:mm 도착 예정");
            binding.txtPetIngTime.setBackgroundColor(Color.parseColor(data.main_color));
            binding.circularProgressBar.setProgressBarColor(Color.parseColor(data.main_color));

            String currdate = TimeUtil.calToDateString(Calendar.getInstance(), "yyyy-MM-dd HH:mm:ss");
            long sec = TimeUtil.differSec(data.end_expect_time, currdate);

            if (sec > 60) {
                String timeComment = (sec / 60) + "분";
                binding.txtPetIngTime.setText(timeComment);
                binding.txtPetExpectArriveDate.setText(timeComment+ " 뒤에 리워드 받으세요");
            } else if (sec <= 0) {
                binding.txtPetIngTime.setText("도착");
                binding.txtPetExpectArriveDate.setText("도착 완료! 리워드 받으세요");
            } else {
                String timeComment = sec + "초";
                binding.txtPetIngTime.setText(timeComment);
                binding.txtPetExpectArriveDate.setText(timeComment + " 뒤에 리워드 받으세요");
            }


            Debug.showDebug("--->" + data.path_total_position);
            Debug.showDebug("--->" + data.path_current_position);
            int totalCount = TextUtil.getStringToInt(data.path_total_position, 0);
            int currentCount = TextUtil.getStringToInt(data.path_current_position, 0);
            if (totalCount > 0) {
                float percent = (float) ((float) currentCount / (float) totalCount) * 100;
                binding.circularProgressBar.setProgressWithAnimation(percent);
            } else {
                binding.circularProgressBar.setProgress(0);
            }

        }
    }

    @Subscribe
    public void onEvent(final EventData event) {
        if (event.getEvent() == EventData.EVENTBUS_TYPE.PET_SEND_ING_REFRESH) {
            if (getVisibility() == View.VISIBLE) {
//                Debug.showDebug("--------------------------------------------PET_SEND_ING_REFRESH");
                NetworkData actInfo = (NetworkData) event.getData();
                if (actInfo.act_id.equals(data.act_id)) {
//                    Debug.showDebug("--------------------------------------------PET_SEND_ING_REFRESH2");
                    this.data = actInfo;
                    refresh();
                }
            }

        }
    }


}
