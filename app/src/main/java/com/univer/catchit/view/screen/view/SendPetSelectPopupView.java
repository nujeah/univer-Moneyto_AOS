package com.univer.catchit.view.screen.view;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.LinearLayoutCompat;
import com.squareup.picasso.Picasso;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.databinding.ItemPetSelectBinding;
import com.univer.catchit.databinding.ViewSendPetSelectPopupBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.image.CircleTransform;
import com.univer.catchit.view.dialog.DlgAlertNoSendPetInformation;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.ArrayList;


public class SendPetSelectPopupView extends HomeParentView {

    private boolean isClick = false;
    private ViewSendPetSelectPopupBinding binding;
    private BaseActivity baseActivity;
    private NetworkData data;
    private ItemPetSelectBinding[] itemPetSelectBindings;
    private ArrayList<NetworkData> petList;


    public void setData(NetworkData data){this.data = data;};
    public void setBaseActivity(BaseActivity baseActivity){
        this.baseActivity = baseActivity;
    }



    public SendPetSelectPopupView(Context context) {
        super(context);
        init();
    }

    public SendPetSelectPopupView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SendPetSelectPopupView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }









    public void init() {

        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        LayoutInflater inflater = (LayoutInflater)
                getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        binding = ViewSendPetSelectPopupBinding.inflate(inflater);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        binding.getRoot().setLayoutParams(params);
        addView(binding.getRoot());


        binding.txtPetSendGo.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                int position = getSelectPosition();
                if(position>=0) {
                    if(!isClick){
                        isClick = true;
                        NetworkData petInfo = petList.get(position);
                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PET_SEND_GO2,petInfo));
                    }

                }

            }
        });
        binding.llMainRecommand.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.FRIEND_INVITE_GO));
            }
        });

        binding.llPetSelectWarningTitle.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                String title = binding.txtPetSelectWarningTitle.getText().toString();
                String type = "";
                if(title.startsWith("체력은")){
                    type = "strength";
                }else{
                    type = "power";
                }
                DlgAlertNoSendPetInformation dlgAlertNoSendPetInformation = new DlgAlertNoSendPetInformation();
                dlgAlertNoSendPetInformation.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {

                    }
                },type);
                baseActivity.dialogShow(dlgAlertNoSendPetInformation,"DLG_ALERT_NO_SEND_PET_INFORMATION");
            }
        });
    }

    @Override
    public void open(ArrayList<NetworkData> list) {
        super.open(list);
        isClick = false;
        resetPosition();
        petList = list;

        /*미보유 펫이 있는지 검사*/
        boolean isNotPossessedPet = false;
        binding.llMainRecommand.setVisibility(View.GONE);

        LayoutInflater inflater = (LayoutInflater)
                getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        binding.llPetContent.removeAllViews();
        itemPetSelectBindings = null;
        itemPetSelectBindings = new ItemPetSelectBinding[list.size()];
        int cnt = 0;
        for(NetworkData petInfo : list){
            ItemPetSelectBinding petBinding = ItemPetSelectBinding.inflate(inflater);
            petBinding.getRoot().setLayoutParams(params);
            binding.llPetContent.addView(petBinding.getRoot());
            itemPetSelectBindings[cnt] = petBinding;


            AppCompatTextView txtPetStateMessage = petBinding.getRoot().findViewById(R.id.txtPetStateMessage);
            AppCompatTextView txtPetStateMessage2 = petBinding.getRoot().findViewById(R.id.txtPetStateMessage2);
            AppCompatTextView txtPetDetailState = petBinding.getRoot().findViewById(R.id.txtPetDetailState);
            AppCompatTextView txtPetObtainGoInvite = petBinding.getRoot().findViewById(R.id.txtPetObtainGoInvite);
            AppCompatTextView txtPetNotObtain = petBinding.getRoot().findViewById(R.id.txtPetNotObtain);
            AppCompatTextView txtPetPayment = petBinding.getRoot().findViewById(R.id.txtPetPayment);
            AppCompatTextView txtPetCharacter = petBinding.getRoot().findViewById(R.id.txtPetCharacter);
            AppCompatTextView txtPetLevel = petBinding.getRoot().findViewById(R.id.txtPetLevel);
            LinearLayoutCompat llPetSelect = petBinding.getRoot().findViewById(R.id.llPetSelect);

            AppCompatTextView petNameTextView= petBinding.getRoot().findViewById(R.id.txtPetName);
            View noPaymentView = petBinding.getRoot().findViewById(R.id.viewNoPayment);
            AppCompatImageView noPaymentImage = petBinding.getRoot().findViewById(R.id.imgNoPayment);
            noPaymentView.setVisibility(View.GONE);
            noPaymentImage.setVisibility(View.GONE);
            txtPetDetailState.setVisibility(View.GONE);
            txtPetObtainGoInvite.setVisibility(View.GONE);
            txtPetNotObtain.setVisibility(View.GONE);
            txtPetPayment.setVisibility(View.GONE);
            txtPetLevel.setVisibility(View.GONE);
            txtPetCharacter.setVisibility(View.GONE);
            txtPetStateMessage.setVisibility(View.GONE);
            txtPetStateMessage2.setVisibility(View.GONE);
            llPetSelect.setSelected(false);

            petNameTextView.setText(petInfo.name);
            String title = ProjectManager.getPetButtonText(petInfo, "main");
            if(TextUtil.isNull(title))txtPetCharacter.setText(petInfo.select_title);
            else txtPetCharacter.setText(title);


            AppCompatImageView petImaView = petBinding.getRoot().findViewById(R.id.imgPet);
            if(!TextUtil.isNull(petInfo.basic_image_path)){
                Picasso.get().load(petInfo.basic_image_path).transform(new CircleTransform()).into(petImaView);
            }

            String powerTotle = "최대 "+petInfo.power+"P까지 획득 가능";
            String remainStreth = "남은 체력 "+TextUtil.makeStringWithComma(""+petInfo.remain_strength,false)+"걸음";

            ArrayList<String> pointStringLsit = new ArrayList<>();
            if(!TextUtil.isNull(petInfo.strengt_lack_yn) && petInfo.strengt_lack_yn.equals("y")){
                remainStreth = "체력 부족";
                pointStringLsit.add(remainStreth);
            }
            if(!TextUtil.isNull(petInfo.power_lack_yn) && petInfo.power_lack_yn.equals("y")){
                pointStringLsit.add(powerTotle);
            }
            String fullText = remainStreth +"\n"+powerTotle;
            txtPetDetailState.setText(fullText);

            if(pointStringLsit.size()>0){
                TextUtil.setTextViewColorPartial(txtPetDetailState, txtPetDetailState.getText().toString(),pointStringLsit,"#eb4545",null,false);
            }


            txtPetLevel.setText("Lv."+petInfo.level);


            if(!TextUtil.isNull(petInfo.payment_able_yn) && petInfo.payment_able_yn.equals("y")){
                txtPetCharacter.setVisibility(View.VISIBLE);
                isNotPossessedPet = true;
                txtPetStateMessage.setText("미보유");
                txtPetStateMessage.setTextColor(Color.parseColor("#777777"));
                txtPetStateMessage.setVisibility(View.VISIBLE);
                noPaymentView.setVisibility(View.VISIBLE);
                noPaymentImage.setVisibility(View.VISIBLE);
                if(petInfo.sales_yn.equals("y")){
                    txtPetPayment.setVisibility(View.VISIBLE);
                    txtPetPayment.setOnClickListener(new OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            dismissView();
                            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PET_PRODUCT_GO,petInfo));
                        }
                    });
                }
                else if(petInfo.invite_select_yn.equals("y")){
                    txtPetObtainGoInvite.setVisibility(View.VISIBLE);
                    txtPetObtainGoInvite.setOnClickListener(new OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            dismissView();
                            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.FRIEND_INVITE_GO));
                        }
                    });
                }
                else {
                    txtPetNotObtain.setVisibility(View.VISIBLE);
                }
            }else if(!TextUtil.isNull(petInfo.ing_yn) && petInfo.ing_yn.equals("y")){
                txtPetLevel.setVisibility(View.VISIBLE);
                txtPetDetailState.setVisibility(View.VISIBLE);
                txtPetStateMessage2.setText("이동 중이에요");
                txtPetStateMessage2.setTextColor(Color.parseColor("#5451d0"));
                txtPetStateMessage2.setVisibility(View.VISIBLE);
            }
            else if(!TextUtil.isNull(petInfo.today_able_point_yn) && petInfo.today_able_point_yn.equals("n")){
                txtPetLevel.setVisibility(View.VISIBLE);
                txtPetDetailState.setVisibility(View.VISIBLE);
                txtPetStateMessage2.setText("보내기 불가");
                txtPetStateMessage2.setTextColor(Color.parseColor("#eb4545"));
                txtPetStateMessage2.setVisibility(View.VISIBLE);
            }
            else if(!TextUtil.isNull(petInfo.strengt_lack_yn) && !TextUtil.isNull(petInfo.power_lack_yn) &&
                    petInfo.strengt_lack_yn.equals("y") && petInfo.power_lack_yn.equals("y")){
                if(!TextUtil.isNull(petInfo.cry_image_path)){
                    Picasso.get().load(petInfo.cry_image_path).transform(new CircleTransform()).into(petImaView);
                }
                txtPetLevel.setVisibility(View.VISIBLE);
                txtPetDetailState.setVisibility(View.VISIBLE);
                txtPetDetailState.setTextColor(Color.parseColor("#eb4545"));
                txtPetStateMessage2.setText("보내기 불가");
                txtPetStateMessage2.setTextColor(Color.parseColor("#eb4545"));
                txtPetStateMessage2.setVisibility(View.VISIBLE);
            }else if(!TextUtil.isNull(petInfo.strengt_lack_yn) && petInfo.strengt_lack_yn.equals("y")){
                if(!TextUtil.isNull(petInfo.cry_image_path)){
                    Picasso.get().load(petInfo.cry_image_path).transform(new CircleTransform()).into(petImaView);
                }
                txtPetLevel.setVisibility(View.VISIBLE);
                txtPetDetailState.setVisibility(View.VISIBLE);
                txtPetStateMessage2.setText("보내기 불가");
                txtPetStateMessage2.setTextColor(Color.parseColor("#eb4545"));
                txtPetStateMessage2.setVisibility(View.VISIBLE);
            }else if(!TextUtil.isNull(petInfo.power_lack_yn) && petInfo.power_lack_yn.equals("y")){
                if(!TextUtil.isNull(petInfo.cry_image_path)){
                    Picasso.get().load(petInfo.cry_image_path).transform(new CircleTransform()).into(petImaView);
                }
                txtPetLevel.setVisibility(View.VISIBLE);
                txtPetDetailState.setVisibility(View.VISIBLE);
                txtPetStateMessage2.setText("보내기 불가");
                txtPetStateMessage2.setTextColor(Color.parseColor("#eb4545"));
                txtPetStateMessage2.setVisibility(View.VISIBLE);
            }else{
                txtPetLevel.setVisibility(View.VISIBLE);
                txtPetDetailState.setVisibility(View.VISIBLE);
                txtPetStateMessage2.setText("보내기 가능");
                txtPetStateMessage2.setTextColor(Color.parseColor("#2cafac"));
                txtPetStateMessage2.setVisibility(View.VISIBLE);
            }




            if(!TextUtil.isNull(petInfo.payment_able_yn) && petInfo.payment_able_yn.equals("n")){
                llPetSelect.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        allInit();
                        view.setSelected(true);
                        bottomBtnRefresh();
                    }
                });
            }


            cnt++;
        }

        setSelectPosition(0);
        bottomBtnRefresh();
        if(isNotPossessedPet)binding.llMainRecommand.setVisibility(View.VISIBLE);

        binding.scrollPet.scrollTo(0,0);

    }

    private void bottomBtnRefresh(){
        binding.llPetSelectWarningTitle.setVisibility(View.GONE);
        binding.txtPetSendGo.setEnabled(false);
        int position = getSelectPosition();
        if(position>=0){
            NetworkData petInfo = petList.get(position);
           if(!TextUtil.isNull(petInfo.ing_yn) && petInfo.ing_yn.equals("y")){
               binding.txtPetSendGo.setText(petInfo.name+"는 이미 이동 중이에요");
            }
            else if(!TextUtil.isNull(petInfo.today_able_point_yn) && petInfo.today_able_point_yn.equals("n")){
                int remainPoint = TextUtil.getStringToInt(petInfo.today_remain_point,0);
                if(remainPoint<0)petInfo.today_remain_point = "0";
               binding.txtPetSendGo.setText("오늘은 "+petInfo.today_remain_point+"P만 더 얻을 수 있어요.");
            }
            else if(!TextUtil.isNull(petInfo.strengt_lack_yn) && !TextUtil.isNull(petInfo.power_lack_yn) &&
                    petInfo.strengt_lack_yn.equals("y") && petInfo.power_lack_yn.equals("y")){
               binding.txtPetSendGo.setText(petInfo.name+"의 체력이 부족해요");
               binding.txtPetSelectWarningTitle.setText("체력은 다음 날이 되면 자동으로 충전돼요.");
               binding.llPetSelectWarningTitle.setVisibility(View.VISIBLE);
            }else if(!TextUtil.isNull(petInfo.strengt_lack_yn) && petInfo.strengt_lack_yn.equals("y")){
               binding.txtPetSendGo.setText(petInfo.name+"의 체력이 부족해요");
               binding.txtPetSelectWarningTitle.setText("체력은 다음 날이 되면 자동으로 충전돼요.");
               binding.llPetSelectWarningTitle.setVisibility(View.VISIBLE);
            }else if(!TextUtil.isNull(petInfo.power_lack_yn) && petInfo.power_lack_yn.equals("y")){
               binding.txtPetSendGo.setText(petInfo.name+"의 힘이 부족해요");
               binding.txtPetSelectWarningTitle.setText(petInfo.name+"는 "+TextUtil.makeStringWithComma(petInfo.power,false)+"P까지 가져올 수 있어요. 레벨업하면 액수가 늘어나요.");
               binding.llPetSelectWarningTitle.setVisibility(View.VISIBLE);
            }else{
               binding.txtPetSendGo.setText(petInfo.name+" 보내기");
               binding.txtPetSendGo.setEnabled(true);
            }
        }
    }

    private void allInit(){
        for(ItemPetSelectBinding petSelectBinding : itemPetSelectBindings){
            LinearLayoutCompat llPetSelect = petSelectBinding.getRoot().findViewById(R.id.llPetSelect);
            llPetSelect.setSelected(false);
        }
    }
    private void setSelectPosition(int pos){
        allInit();
        for(int cnt= 0; cnt< itemPetSelectBindings.length; cnt++){
            if(cnt == pos){
                LinearLayoutCompat llPetSelect = itemPetSelectBindings[cnt].getRoot().findViewById(R.id.llPetSelect);
                llPetSelect.setSelected(true);
            }
        }
    }
    private int getSelectPosition(){
        int pos = -1;
        int cnt = 0;
        for(ItemPetSelectBinding petSelectBinding : itemPetSelectBindings){
            LinearLayoutCompat llPetSelect = petSelectBinding.getRoot().findViewById(R.id.llPetSelect);
            if(llPetSelect.isSelected()){
                pos = cnt;
                break;
            }
            cnt++;

        }
        return pos;
    }

    @Subscribe
    public void onEvent(final EventData event) {

    }





}
