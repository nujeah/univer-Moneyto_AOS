package com.univer.catchit.view.screen.view;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;

import com.squareup.picasso.Picasso;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.ViewExplorationPetPopupBinding;
import com.univer.catchit.utils.ProjectManager;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.ArrayList;


public class SendExplorationPetPopupView extends HomeParentView {


    private ViewExplorationPetPopupBinding binding;
    private BaseActivity baseActivity;
    private NetworkData selectPetInfo;
    private ArrayList<NetworkData> petList;
    private int selectPos = 0;

    public void setBaseActivity(BaseActivity baseActivity){
        this.baseActivity = baseActivity;
    }



    public SendExplorationPetPopupView(Context context) {
        super(context);
        init();
    }

    public SendExplorationPetPopupView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SendExplorationPetPopupView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }


    public void init() {



        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        LayoutInflater inflater = (LayoutInflater)
                getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        binding = ViewExplorationPetPopupBinding.inflate(inflater);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        binding.getRoot().setLayoutParams(params);
        addView(binding.getRoot());

        binding.txtExplorationPetSendGo.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PET_EXPLORATION_SEND_GO, selectPetInfo));
            }
        });
        binding.txtExplorationPetSendInfoGo.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PET_EXPLORATION_SEND_INFORMATION_GO, selectPetInfo));
            }
        });

        binding.imgPrev.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                selectPos++;
                if(selectPos>= petList.size()) selectPos = 0;
                uiRefresh();
            }
        });

        binding.imgNext.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                selectPos--;
                if(selectPos< 0) selectPos = petList.size()-1;
                uiRefresh();
            }
        });
    }





    @Subscribe
    public void onEvent(final EventData event) {

    }



    @Override
    public void dismissView() {
        super.dismissView();
    }

    @Override
    public void open(NetworkData data) {
        super.open(data);
        selectPos = 0;
        petList = data.pet_list;
        uiRefresh();
        resetPosition();

    }

    @Override
    public void uiRefresh() {
        super.uiRefresh();

        if(petList ==null || petList.isEmpty()) {
            dismissView();
            return;
        }

        selectPetInfo = petList.get(selectPos);



        String consValue= ProjectManager.getContsValue("exploration_max_point_data");
        String[] consValueArr = consValue.split("\\|");
        String grade = selectPetInfo.grade;
        String maxValue ="";
        String colorValue = "";
                switch (grade) {
            case "일반":
                maxValue = consValueArr[0].split(",")[0];
                colorValue = "#87D1F6";
                break;
            case "특별":
                maxValue = consValueArr[1].split(",")[0];
                colorValue = "#FFCB53";
                break;
            case "희귀":
                maxValue = consValueArr[2].split(",")[0];
                colorValue = "#6CE598";
                break;
            case "전설":
                maxValue = consValueArr[3].split(",")[0];
                colorValue = "#C890F9";
                break;
        }
        binding.txtPetExplorationMaxPoint.setText("최대 "+maxValue+"P");
        binding.txtPetGradeValue.setBackgroundColor(Color.parseColor(colorValue));

        //하다 버튼
        binding.txtExplorationPetSendGo.setText(selectPetInfo.name+" 8시간 탐험 보내기");
        binding.txtExplorationPetSendGo.setEnabled(false);
        if(selectPetInfo.today_state.equals("exploration_able")){
            binding.txtExplorationPetSendGo.setEnabled(true);
        }else if(selectPetInfo.today_state.equals("finish")){
            binding.txtExplorationPetSendGo.setText("오늘은 이미 다녀와서 지쳤어요");
        }else if(selectPetInfo.today_state.equals("ing")){
            binding.txtExplorationPetSendGo.setText("지금 탐험 중이에요");
        }

        //이미지
        Picasso.get().load(selectPetInfo.basic_image_path_no_bg).into(binding.imgPet);



    }


    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultJson) {
        super.onNetworkEnd(networkCode, resultJson);

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultJson) {
        super.onNetworkFail(networkCode, resultJson);
    }

    @Override
    public void onNetworkStart(int networkCode) {
        super.onNetworkStart(networkCode);
    }
}
