package com.univer.catchit.view.dialog;

import static android.os.Build.VERSION_CODES.P;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import com.buzzvil.buzzbenefit.BuzzAdError;
import com.buzzvil.buzzbenefit.DefaultBuzzCtaView;
import com.buzzvil.buzzbenefit.buzznative.BuzzMediaView;
import com.buzzvil.buzzbenefit.buzznative.BuzzNative;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAd;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeAdView;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeRefreshEventsListener;
import com.buzzvil.buzzbenefit.buzznative.BuzzNativeViewBinder;
import com.squareup.picasso.Picasso;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgExplorationFinishBinding;
import com.univer.catchit.databinding.DlgExplorationTimeReduceBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;

import java.util.ArrayList;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;


public class DlgExplorationFinish extends BaseDlgFragment {


    private DlgExplorationFinishBinding binding;
    public DialogListener dlgListener;
    private NetworkData explorationInfo;


    public void setDialogSetting(DialogListener listener, NetworkData explorationInfo) {
        this.dlgListener = listener;
        this.explorationInfo = explorationInfo;
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);
        setCancelable(false);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgExplorationFinishBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

    }



    @Override
    public void init() {

        ArrayList<String> finishMessageList = new ArrayList<>();
        finishMessageList.add("꿀잠자는 동안 제가 리워드 주워왔어요. \n" +
                "저 잘했죠?");
        finishMessageList.add("신경 못 쓰시는 동안 제가 챙겨왔답니다. \n" +
                "칭찬해주세요!");
        finishMessageList.add("바쁘신 틈에 몰래 모아왔어요.\n" +
                "놀라셨죠?");
        finishMessageList.add("쉬는 동안 허투루 안 보냈어요.\n" +
                "제가 원래 이래요!");
        finishMessageList.add("다른 일 하시는 동안 제가 대신 고생했어요.\n" +
                "칭찬해주세요!");
        finishMessageList.add("자리 비우신 동안 착실히 모아왔어요.\n" +
                "되게 잘했죠?");
        finishMessageList.add("돌아오실 때 보여드리려고 모아놨어요.\n" +
                "이런 저 어때요?");
        finishMessageList.add("편히 쉬시라고 제가 빠르게 움직였어요.\n" +
                "칭찬해주세요!");
        finishMessageList.add("잠깐 한눈파신 사이에 얼른 모아왔어요.\n" +
                "깜짝 놀라셨죠?");
        finishMessageList.add("편히 계시라고 제가 대신 발로 뛰었어요.\n" +
                "대박이죠?");
        finishMessageList.add("돌아오시면 기뻐하실까 봐 열심히 모았어요.\n" +
                "엄청 잘했죠?");
        finishMessageList.add("칭찬받고 싶어서 더 열심히 모아왔어요.\n" +
                "어서 칭찬해줘요!");
        int randomIndex = (int) (Math.random() * finishMessageList.size());
        String message = finishMessageList.get(randomIndex);
        binding.txtFinishMessage.setText(message);


        binding.txtConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                dlgListener.onSendDlgData(dlgData);
            }
        });


        binding.llBasicPoint.setVisibility(View.GONE);
        binding.llBonusPoint.setVisibility(View.GONE);
        if(!TextUtil.isNull(explorationInfo.point)){
            binding.llBasicPoint.setVisibility(View.VISIBLE);
            binding.txtBasicPoint.setText(explorationInfo.point+"P");
        }
        if(!TextUtil.isNull(explorationInfo.bonus_point)){
            binding.llBonusPoint.setVisibility(View.VISIBLE);
            binding.txtBonusPoint.setText(explorationInfo.bonus_point+"P");
        }

        Picasso.get().load(explorationInfo.smile_image_path_no_bg).into(binding.imgPet);


    }

    @Override
    public void dataUpdate() {

    }

    @Override
    public void uiRefresh() {

    }

    @Override
    public void dlgDismiss() {
//        DlgData dlgData = new DlgData();
//        dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
//        if(dlgListener!=null) dlgListener.onSendDlgData(dlgData);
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
                .getAttributes().windowAnimations = R.style.DialogAnimation;
    }

}
