package com.univer.catchit.view.screen.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;

import com.skydoves.balloon.Balloon;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.databinding.ViewGiftOrderbyBinding;
import com.univer.catchit.databinding.ViewLoginMoneyBinding;
import com.univer.catchit.listener.DialogListener;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class GiftOrderbyView extends FrameLayout {


    private ViewGiftOrderbyBinding binding;
    private BaseActivity baseActivity;
    private int orderby;
    private Balloon balloon;
    private DialogListener dialogListener;


    public void setBalloon(Balloon balloon){
        this.balloon = balloon;
    }
    public void settting(int orderby, DialogListener dialogListener)
    {
        this.orderby = orderby;
        this.dialogListener= dialogListener;
        switch (this.orderby){
            case 1:
                binding.txtOrderby1.setSelected(true);
                break;
            case 2:
                binding.txtOrderby2.setSelected(true);
                break;
            case 3:
                binding.txtOrderby3.setSelected(true);
                break;
            case 4:
                binding.txtOrderby4.setSelected(true);
                break;
        }

        binding.txtOrderby1.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                dlgData.dlgPos = 1;
                dialogListener.onSendDlgData(dlgData);
            }
        });
        binding.txtOrderby2.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                dlgData.dlgPos = 2;
                dialogListener.onSendDlgData(dlgData);
            }
        });
        binding.txtOrderby3.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                dlgData.dlgPos = 3;
                dialogListener.onSendDlgData(dlgData);
            }
        });
        binding.txtOrderby4.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                dlgData.dlgPos = 4;
                dialogListener.onSendDlgData(dlgData);
            }
        });

    };
    public void setBaseActivity(BaseActivity baseActivity){
        this.baseActivity = baseActivity;
    }



    public GiftOrderbyView(Context context) {
        super(context);
        init();
    }

    public GiftOrderbyView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public GiftOrderbyView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }









    public void init() {

        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        LayoutInflater inflater = (LayoutInflater)
                getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        binding = ViewGiftOrderbyBinding.inflate(inflater);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        binding.getRoot().setLayoutParams(params);
        addView(binding.getRoot());







    }





    @Subscribe
    public void onEvent(final EventData event) {

    }





}
