package com.univer.catchit.view.dialog;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgInvitePetSelectBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.InvitePetAdapter;
import java.util.ArrayList;


public class DlgInvitePetSelect extends BaseDlgFragment {


    private DlgInvitePetSelectBinding binding;
    public DialogListener dlgListener;
    private InvitePetAdapter invitePetAdapter;
    private ArrayList<NetworkData> petList;


    public void setDialogSetting(DialogListener listener) {
        this.dlgListener    =   listener;
    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgInvitePetSelectBinding.inflate(inflater, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        init();
        return binding.getRoot();
    }


    @Override
    public void init() {
        /*
        어답터 설정
         */
        invitePetAdapter = new InvitePetAdapter(getActivity());
        invitePetAdapter.setParentAct(baseActivity);
        invitePetAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                dismiss();
                if(petList==null ||petList.size()==0)return;
                if(position>= petList.size())return;
                Debug.showDebug("--------------------->> 펫 선택함0");
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                dlgData.selectData = petList.get(position);
                dlgListener.onSendDlgData(dlgData);
            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        binding.listPet.setNestedScrollingEnabled(true);
        binding.listPet.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.listPet.setAdapter(invitePetAdapter);

        /*
        버튼 설정
         */
        binding.txtPrev.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                DlgData dlgData = new DlgData();
                dlgData.dlgBtnType = DlgData.DLG_SELECT.CANCEL;
                dlgListener.onSendDlgData(dlgData);
            }
        });
        binding.llContent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

    }


    @Override
    public void onStart() {
        super.onStart();
        dataUpdate();
    }

    @Override
    public void dataUpdate() {
        NetworkData params = new NetworkData();
        params.func_type = "onboarding";
        params.exclude_yn = "y";
        callRetrofit.pet(NetworkConstant.PET_ONBOARDING,params);

    }

    @Override
    public void uiRefresh() {

        invitePetAdapter.setArrayList(petList);
        invitePetAdapter.notifyDataSetChanged();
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
        if(networkCode == NetworkConstant.PET_ONBOARDING){
            petList = new ArrayList<>();
            if(resultData.list!=null){
                for (NetworkData item: resultData.list){
                    if(!TextUtil.isNull(item.invite_select_yn) && item.invite_select_yn.equals("y")){
                        petList.add(item);
                    }
                }
            }

            uiRefresh();
        }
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
