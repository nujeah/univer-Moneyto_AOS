package com.univer.catchit.view.dialog;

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
import com.univer.catchit.databinding.DlgClosenessMissionReword2Binding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;


public class DlgClosenessMissionReword2 extends BaseDlgFragment {


    private DlgClosenessMissionReword2Binding binding;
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
        binding = DlgClosenessMissionReword2Binding.inflate(inflater, container, false);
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

        binding.imgClosenessMissionContent1.setBackgroundResource(R.drawable.img_suho_large);
        binding.txtClosenessMissionContent1.setText("펫 친밀도 300이 되면\n전설의 펫, 수호를 받아요");
        TextUtil.setTextViewColorPartial(binding.txtClosenessMissionContent1, binding.txtClosenessMissionContent1.getText().toString(),"수호","#8BCBF1", DefineUtil.lineseedsanskrboldFont, false);

        binding.txtClosenessMissionContent2.setText("30일 안에 친밀도 300 채우면 성공!");
        binding.txtClosenessMissionContent2.setBackgroundResource(R.drawable.bg_attend2_r12);

        binding.txtClosenessMissionContent4.setText("수호는 능력치가 아주 특별한 전설의 펫이에요.");
        binding.txtClosenessMissionContent5.setText("수호는 체력, 속도, 힘 모든 면에서 능력치가 가장 좋아요! 수호는 지도의 모든 포인트를 획득할 수 있어요.");
        binding.txtClosenessMissionContent6.setText("펫 친밀도는 펫을 쓰다듬을 때마다 올라요.");
        binding.txtClosenessMissionContent7.setText("펫마다 하루 최대 네 번까지 올릴 수 있고, 네 번째에 가장 많이 올라요. 단, 펫을 한 번도 쓰다듬지 않은 날에는 친밀도가 떨어져요.");
        binding.txtClosenessMissionContent8.setText("친밀도 미션에 실패해도 다시 도전할 수 있어요.");
        binding.txtClosenessMissionContent9.setText("펫 친밀도 도전의 남은 도전일 수가 모두 지나면 다시 도전할 수 있어요.");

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
