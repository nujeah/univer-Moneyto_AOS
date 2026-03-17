package com.univer.catchit.view.screen.view;

import android.content.Context;
import android.graphics.Color;
import android.os.CountDownTimer;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;

import com.squareup.picasso.Picasso;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.databinding.ItemMainIngPetBinding;
import com.univer.catchit.databinding.ViewPetIngBinding;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.Calendar;
import java.util.Timer;
import java.util.TimerTask;


public class PetIngView extends FrameLayout {


    private ViewPetIngBinding binding;
    private BaseActivity baseActivity;
    private NetworkData actInfo;
    private int counter = 0;
    private boolean isTimer = false;
    private Timer timer;

    public void setBaseActivity(BaseActivity baseActivity){
        this.baseActivity = baseActivity;
    }

    public PetIngView(Context context) {
        super(context);
        init();
    }

    public PetIngView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PetIngView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public void init() {

        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        LayoutInflater inflater = (LayoutInflater)
                getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        binding = ViewPetIngBinding.inflate(inflater);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        binding.getRoot().setLayoutParams(params);
        addView(binding.getRoot());



    }

    public void settingIngInfo2(NetworkData actInfo){



        this.actInfo = actInfo;


        Picasso.get().load(actInfo.basic_image_path_no_bg).into(binding.imgIngPet);
        binding.txtIngArriveRemainTime.setBackgroundColor(Color.parseColor("#2ACCC3"));
        binding.circularPetProgressBar.setProgressBarColor(Color.parseColor("#2ACCC3"));

        if(actInfo.state.equals("arrive")){
            binding.txtIngArriveRemainTime.setText("도착");
            binding.circularPetProgressBar.setProgressWithAnimation(100);
        }else{
            String currdate = TimeUtil.calToDateString(Calendar.getInstance(),"yyyy-MM-dd HH:mm:ss");
            long hour = TimeUtil.differHour(actInfo.end_expect_time,currdate);
            long sec = TimeUtil.differSec(actInfo.end_expect_time, currdate);
            if(hour>=1){//1시간이상 남았을 경우
                binding.txtIngArriveRemainTime.setText(hour+"시간");
            }
            else if(sec>60){//1분이상
                binding.txtIngArriveRemainTime.setText(sec/60+"분");
            }
            else{
                if(sec<=0){
                    binding.txtIngArriveRemainTime.setText("도착");
                    if (timer != null) {
                        timer.cancel();
                        timer = null;
                    }
                    isTimer = false;
                    actInfo.state = "arrive";
                }
                else{
                    binding.txtIngArriveRemainTime.setText(sec+"초");
                    if(!isTimer){
                        Debug.showDebug("----------------------isTimer >>");
                        isTimer = true;
                        counter = (int) sec;
                        // CountDownTimer 생성: 총 1시간 동안(3600초), 1초(1000ms)마다 onTick() 실행
                        // Timer와 TimerTask 설정
                        timer = new Timer();
                        TimerTask timerTask = new TimerTask() {
                            @Override
                            public void run() {
                                // UI 업데이트는 메인 스레드에서 수행해야 하므로 Handler 사용
                                baseActivity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        counter--;
                                        if(counter<=0){
                                            binding.txtIngArriveRemainTime.setText("도착");
                                            if (timer != null) {
                                                timer.cancel();
                                                timer = null;
                                            }
                                            isTimer = false;
                                            actInfo.state = "arrive";
                                            binding.circularPetProgressBar.setProgressWithAnimation(100);
                                        }else{
                                            binding.txtIngArriveRemainTime.setText(counter+"초");
                                        }


                                    }
                                });
                            }
                        };

                        // 1초(1000ms)마다 TimerTask를 실행
                        timer.schedule(timerTask, 1000, 1000);
                    }

                }
            }

            if(binding.txtIngArriveRemainTime.getText().toString().equals("도착")){
                binding.circularPetProgressBar.setProgressWithAnimation(100);
            }else{
                int totalCount =8 * 60 * 60;
                int currentCount =  totalCount - (int)sec;

                if(totalCount>0){
                    float percent = (float)((float)currentCount/(float)totalCount)*100;
                    binding.circularPetProgressBar.setProgressWithAnimation(percent);
                }else{
                    binding.circularPetProgressBar.setProgress(0);
                }
            }

        }


    }

    public void settingIngInfo(NetworkData actInfo){



        this.actInfo = actInfo;


        Picasso.get().load(actInfo.basic_image_path_no_bg).into(binding.imgIngPet);
        binding.txtIngArriveRemainTime.setBackgroundColor(Color.parseColor(actInfo.main_color));
        binding.circularPetProgressBar.setProgressBarColor(Color.parseColor(actInfo.main_color));

        if(actInfo.state.equals("arrive")){
            binding.txtIngArriveRemainTime.setText("도착");
            binding.circularPetProgressBar.setProgressWithAnimation(100);
        }else{
            String currdate = TimeUtil.calToDateString(Calendar.getInstance(),"yyyy-MM-dd HH:mm:ss");
            long sec = TimeUtil.differSec(actInfo.end_expect_time, currdate);
            if(sec>60){
                binding.txtIngArriveRemainTime.setText(sec/60+"분");
            }else{
                if(sec<=0){
                    binding.txtIngArriveRemainTime.setText("도착");
                    if (timer != null) {
                        timer.cancel();
                        timer = null;
                    }
                    isTimer = false;
                    actInfo.state = "arrive";
                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PET_ARRIVE,actInfo));
                }
                else{
                    binding.txtIngArriveRemainTime.setText(sec+"초");
//                    if(!isTimer){
//                        Debug.showDebug("----------------------isTimer >>");
//                        isTimer = true;
//                        counter = (int) sec;
//                        // CountDownTimer 생성: 총 1시간 동안(3600초), 1초(1000ms)마다 onTick() 실행
//                        // Timer와 TimerTask 설정
//                        timer = new Timer();
//                        TimerTask timerTask = new TimerTask() {
//                            @Override
//                            public void run() {
//                                // UI 업데이트는 메인 스레드에서 수행해야 하므로 Handler 사용
//                                baseActivity.runOnUiThread(new Runnable() {
//                                    @Override
//                                    public void run() {
//                                        counter--;
//                                        if(counter<=0){
//                                            binding.txtIngArriveRemainTime.setText("도착");
//                                            if (timer != null) {
//                                                timer.cancel();
//                                                timer = null;
//                                            }
//                                            isTimer = false;
//                                            actInfo.state = "arrive";
//                                            binding.circularPetProgressBar.setProgressWithAnimation(100);
//                                            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PET_ARRIVE,actInfo));
//                                        }else{
//                                            binding.txtIngArriveRemainTime.setText(counter+"초");
//                                        }
//
//
//                                    }
//                                });
//                            }
//                        };
//
//                        // 1초(1000ms)마다 TimerTask를 실행
//                        timer.schedule(timerTask, 1000, 1000);
//                    }

                }
            }

            if(binding.txtIngArriveRemainTime.getText().toString().equals("도착")){
                binding.circularPetProgressBar.setProgressWithAnimation(100);
            }else{
                int totalCount = TextUtil.getStringToInt(actInfo.path_total_position,0);
                int currentCount = TextUtil.getStringToInt(actInfo.path_current_position,0);

                if(totalCount>0){
                    float percent = (float)((float)currentCount/(float)totalCount)*100;
                    binding.circularPetProgressBar.setProgressWithAnimation(percent);
                }else{
                    binding.circularPetProgressBar.setProgress(0);
                }
            }

        }


    }




    @Subscribe
    public void onEvent(final EventData event) {

    }


    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();

//        if (timer != null) {
//            timer.cancel();
//            timer = null;
//        }
    }
}
