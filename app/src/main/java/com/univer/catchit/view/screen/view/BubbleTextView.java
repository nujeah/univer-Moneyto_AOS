package com.univer.catchit.view.screen.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;
import com.skydoves.balloon.Balloon;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.EventData;
import com.univer.catchit.databinding.ViewBubbleTextBinding;
import com.univer.catchit.listener.DialogListener;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class BubbleTextView extends FrameLayout {


    private ViewBubbleTextBinding binding;
    private BaseActivity baseActivity;
    private String message;
    private Balloon balloon;
    private DialogListener dialogListener;


    public void setBalloon(Balloon balloon){
        this.balloon = balloon;
    }
    public void settting(String message, DialogListener dialogListener)
    {
       this.message = message;
       this.dialogListener = dialogListener;

       binding.txtBubbleMessage.setText(message);

    };
    public void setBaseActivity(BaseActivity baseActivity){
        this.baseActivity = baseActivity;
    }



    public BubbleTextView(Context context) {
        super(context);
        init();
    }

    public BubbleTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public BubbleTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }









    public void init() {

        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        LayoutInflater inflater = (LayoutInflater)
                getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        binding = ViewBubbleTextBinding.inflate(inflater);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        binding.getRoot().setLayoutParams(params);
        addView(binding.getRoot());







    }





    @Subscribe
    public void onEvent(final EventData event) {

    }





}
