package com.univer.catchit.view.dialog;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import androidx.fragment.app.DialogFragment;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgClosenessMissionRewordBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;



public class DlgClosenessMissionReword extends BaseDlgFragment {


    private DlgClosenessMissionRewordBinding binding;
    public DialogListener dlgListener;
    private NetworkData closenessMissionInfo;



    public void setDialogSetting(DialogListener listener, NetworkData closenessMissionInfo) {
        this.dlgListener    =   listener;
        this.closenessMissionInfo =closenessMissionInfo;
    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgClosenessMissionRewordBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    @Override
    public void init() {


        binding.llContent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        uiRefresh();
    }







    @Override
    public void dataUpdate() {

    }

    @Override
    public void uiRefresh() {
        if(closenessMissionInfo == null)return;
        NetworkData userInfo = ProjectManager.getUserInfo();
        binding.imgClosenessMissionContent1.setBackgroundResource(R.drawable.img_pini_large);
        binding.txtClosenessMissionContent1.setText("펫 친밀도 100이 되면\n전설의 펫, 피니를 받아요");
        TextUtil.setTextViewColorPartial(binding.txtClosenessMissionContent1, binding.txtClosenessMissionContent1.getText().toString(),"피니","#F47046", DefineUtil.lineseedsanskrboldFont, false);
        binding.txtClosenessMissionContent2.setText("30일 안에 친밀도 100 채우면 성공!");
        binding.txtClosenessMissionContent2.setBackgroundResource(R.drawable.bg_attend1_r12);
        binding.txtClosenessMissionContent3.setText(userInfo.name+"님은 특별히 피니 스킨 1종도 추가로 받아요\n" +
                "아래 셋 중 하나를 랜덤으로 함께 드릴게요");
        TextUtil.setTextViewColorPartial(binding.txtClosenessMissionContent3, binding.txtClosenessMissionContent3.getText().toString(),"피니 스킨 1종","#F47046", DefineUtil.lineseedsanskrboldFont, false);

        binding.txtClosenessMissionContent4.setText("피니는 능력치가 아주 특별한 전설의 펫이에요.");
        binding.txtClosenessMissionContent5.setText("피니는 체력, 속도, 힘 모든 면에서 능력치가 가장 좋아요!\n피니는 지도에서 100P를 바로 획득할 수 있어요.");
        binding.txtClosenessMissionContent6.setText("펫 친밀도는 펫을 쓰다듬을 때마다 올라요.");
        binding.txtClosenessMissionContent7.setText("펫마다 하루 최대 네 번까지 올릴 수 있고, 네 번째에 가장 많이 올라요. 단, 펫을 한 번도 쓰다듬지 않은 날에는 친밀도가 떨어져요.");
        binding.txtClosenessMissionContent8.setText("친밀도 미션에 실패해도 다시 도전할 수 있어요.");
        binding.txtClosenessMissionContent9.setText("펫 친밀도 도전의 남은 도전일 수가 모두 지나면 다시 도전할 수 있어요.");

        binding.imgSkin1.setBackgroundResource(R.drawable.img_pini_skin1);
        binding.imgSkin2.setBackgroundResource(R.drawable.img_pini_skin2);
        binding.imgSkin3.setBackgroundResource(R.drawable.img_pini_skin3);
        binding.txtSkinName1.setText("황야의 무법자 피니");
        binding.txtSkinName2.setText("빙사조 피니");
        binding.txtSkinName3.setText("봉황 피니");
        binding.llSkin1.setBackgroundColor(Color.parseColor("#7D7073"));
        binding.llSkin2.setBackgroundColor(Color.parseColor("#56D0EE"));
        binding.llSkin3.setBackgroundColor(Color.parseColor("#F3C245"));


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
                .getAttributes().windowAnimations = R.style.DialogAnimation2;
    }
}
