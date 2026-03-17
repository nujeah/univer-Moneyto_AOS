package com.univer.catchit.view.screen.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.databinding.ViewUserFootPointPopupBinding;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import droom.daro.core.model.DaroAdInfo;
import droom.daro.core.model.DaroAdLoadError;
import droom.daro.core.model.DaroBannerSize;
import droom.daro.core.model.DaroViewAd;
import droom.daro.view.DaroAdViewListener;
import droom.daro.view.DaroBannerAdView;


public class UserFootPointPopupView extends HomeParentView {


    private ViewUserFootPointPopupBinding binding;
    private BaseActivity baseActivity;
    private NetworkData data;


    public void setData(NetworkData data) {
        this.data = data;
    }

    ;

    public void setBaseActivity(BaseActivity baseActivity) {
        this.baseActivity = baseActivity;
    }


    public UserFootPointPopupView(Context context) {
        super(context);
        init();
    }

    public UserFootPointPopupView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public UserFootPointPopupView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }


    public void init() {

        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        LayoutInflater inflater = (LayoutInflater)
                getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        binding = ViewUserFootPointPopupBinding.inflate(inflater);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        binding.getRoot().setLayoutParams(params);
        addView(binding.getRoot());


        binding.txtPointObtain.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.USER_GET_POINT, data));
            }
        });


    }

    @Override
    public void dismissView() {
        super.dismissView();
        if(daroBannerAdView!=null)daroBannerAdView.destroy();
    }

    private DaroBannerAdView daroBannerAdView;

    @Override
    public void open(NetworkData data) {
        super.open(data);
        this.data = data;

        if(data!=null){
            binding.txtPointObtainMessage.setText(TextUtil.makeStringWithComma(data.point, false) + "P 받으세요");
            binding.txtPointObtain.setText(TextUtil.makeStringWithComma(data.point, false) + "P 받기");
        }

        resetPosition();
//
//        if(ProjectManager.isDaro()){
//            daroBannerAdView = ProjectManager.setDaroBanner(baseActivity, binding.llAdViewUserFootPointPopup,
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
//            ProjectManager.setGoogleAdMobBanner(baseActivity, binding.llAdViewUserFootPointPopup, 0);
//        }

    }

    @Subscribe
    public void onEvent(final EventData event) {

    }


}
