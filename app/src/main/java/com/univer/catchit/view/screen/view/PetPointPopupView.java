package com.univer.catchit.view.screen.view;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;

import com.squareup.picasso.Picasso;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.databinding.ViewPetPointPopupBinding;
import com.univer.catchit.databinding.ViewUserFootPointPopupBinding;
import com.univer.catchit.utils.TextUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class PetPointPopupView extends HomeParentView {


    private ViewPetPointPopupBinding binding;
    private BaseActivity baseActivity;
    private NetworkData data;


    public void setData(NetworkData data){this.data = data;};
    public void setBaseActivity(BaseActivity baseActivity){
        this.baseActivity = baseActivity;
    }



    public PetPointPopupView(Context context) {
        super(context);
        init();
    }

    public PetPointPopupView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PetPointPopupView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }









    public void init() {

        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        LayoutInflater inflater = (LayoutInflater)
                getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        binding = ViewPetPointPopupBinding.inflate(inflater);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        binding.getRoot().setLayoutParams(params);
        addView(binding.getRoot());


        binding.txtPetPointReceive.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PET_GET_POINT,data));
            }
        });




    }





    @Subscribe
    public void onEvent(final EventData event) {

    }


    @Override
    public void open(NetworkData data) {
        super.open(data);
        this.data = data;
        resetPosition();

        if(data!=null){
            Picasso.get().load(data.smile_image_path).into(binding.imgPet);
            binding.txtPetPointMessage.setText(data.point+"P 받으세요");
            binding.txtPetPointReceive.setText(data.point+"P 받기");
            if(!TextUtil.isNull(data.marker_type) && data.marker_type.equals("ad")){
                binding.txtArriveMessage.setText("제가 "+data.name+" 포인트를 가져왔어요!");
            }
        }

    }
}
