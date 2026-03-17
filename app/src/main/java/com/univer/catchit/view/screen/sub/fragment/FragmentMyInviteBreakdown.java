package com.univer.catchit.view.screen.sub.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentInviteBreakdownBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.InviteBreakdownAdapter;
import com.univer.catchit.view.dialog.DlgAlertIconSelect2;
import com.univer.catchit.view.dialog.DlgInvitePetSelect;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.ArrayList;


public class FragmentMyInviteBreakdown extends BaseFragment {

    private boolean isAllHavePet = false;
    private boolean isInvitePetNotAble = false;
    private FragmentInviteBreakdownBinding binding;
    private BaseActivity baseActivity;
    private InviteBreakdownAdapter inviteBreakdownAdapter;
    private ArrayList<NetworkData> inviteBreakdownList;
    private NetworkData selectInviteBreakdown;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInviteBreakdownBinding.inflate(inflater, container, false);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);

        init();


        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this);
    }

    @Override
    public void onStart() {
        super.onStart();
        dataUpdate();
    }

    @Override
    public void init() {


        /*
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.txtTitle.setText("친구 초대 보상");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        /*
        어답터 설정
         */
        inviteBreakdownAdapter = new InviteBreakdownAdapter(getActivity());
        inviteBreakdownAdapter.setParentAct(baseActivity);
        inviteBreakdownAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                selectInviteBreakdown = inviteBreakdownList.get(position);
                showInviteDlg();
            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        binding.listInviteBreakdown.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.listInviteBreakdown.setAdapter(inviteBreakdownAdapter);

    }



    @Override
    public void dataUpdate() {

        NetworkData params = new NetworkData();
        params.func_type = "invite_list";
        callRetrofit.profile(NetworkConstant.PROFILE_INVITE_LIST , params);

        params  = new NetworkData();
        params.func_type = "onboarding";
        params.exclude_yn = "y";
        callRetrofit.pet(NetworkConstant.PET_ONBOARDING,params);

    }

    @Override
    public void uiRefresh() {


    }

    @Override
    public void onBack() {

    }

    @Override
    public void onNetworkStart(int networkCode) {


    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);
        if(networkCode == NetworkConstant.PROFILE_INVITE_LIST){

            inviteBreakdownList = null;
            inviteBreakdownList = resultData.list;

            inviteBreakdownAdapter.setArrayList(inviteBreakdownList);
            inviteBreakdownAdapter.notifyDataSetChanged();

            binding.listInviteBreakdown.setVisibility(View.GONE);
            binding.llEmpty.setVisibility(View.GONE);
            if(inviteBreakdownList ==null || inviteBreakdownList.size()==0){
                binding.llEmpty.setVisibility(View.VISIBLE);
            }else{
                binding.listInviteBreakdown.setVisibility(View.VISIBLE);
            }


        }else if(networkCode == NetworkConstant.PET_ONBOARDING){
            if(resultData.list ==null || resultData.list.size()==0){
                isAllHavePet = true;
            }else{
                int inviteAblePetCount = 0;
                for (NetworkData item: resultData.list){
                    if(!TextUtil.isNull(item.invite_select_yn) && item.invite_select_yn.equals("y")){
                        inviteAblePetCount ++;
                    }
                }
                if(inviteAblePetCount==0) isInvitePetNotAble = true;
            }
        }else if(networkCode == NetworkConstant.PROFILE_INVITE_PET){
            baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.BASIC_SELECT_COMPLETE, resultData.data,false);
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);


    }

    @Subscribe
    public void onEvent(final EventData event) {

    }


    private void showInviteDlg(){
        if(selectInviteBreakdown ==null)return;
        if(!TextUtil.isNull(selectInviteBreakdown.reword_type))return;
        if(isAllHavePet){
            baseActivity.showAlert2(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            },"닫기","현재 모든 펫을 가지고 있어요! 친구를 초대하고 친구도 펫을 받을 수 있게 도와주세요 :)",false);
            return;
        }
        if(isInvitePetNotAble){
            baseActivity.showAlert2(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            },"닫기","현재 친구 초대로 받을 수 있는 모든 펫을 가지고 있어요! 이제 친구를 초대해서 친구도 펫을 받을 수 있게 도와주세요 :)",false);
            return;
        }
        DlgInvitePetSelect dlgInvitePetSelect = new DlgInvitePetSelect();
        dlgInvitePetSelect.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData) {
                if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                    NetworkData petInfo = new NetworkData();
                    petInfo.pet_id = dlgData.selectData.pet_id;
                    petInfo.name = dlgData.selectData.name;
                    petInfo.basic_image_path_no_bg = dlgData.selectData.basic_image_path_no_bg;;

                    DlgAlertIconSelect2 dlgAlertIconSelect = new DlgAlertIconSelect2();
                    dlgAlertIconSelect.setDialogSetting(new DialogListener() {
                                                            @Override
                                                            public void onSendDlgData(DlgData dlgData) {
                                                                if(dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                                                                    NetworkData params = new NetworkData();
                                                                    params.func_type = "invite_pet";
                                                                    params.invite_id = selectInviteBreakdown.invite_id;
                                                                    params.pet_id = petInfo.pet_id;
                                                                    callRetrofit.profile(NetworkConstant.PROFILE_INVITE_PET,params);
                                                                }else{
                                                                    showInviteDlg();
                                                                }
                                                            }
                                                        },"다시 고르기","선택하기",
                            petInfo.name+"를 선택할까요?",petInfo.basic_image_path_no_bg, true, true,false);
                    baseActivity.dialogShow(dlgAlertIconSelect,"DLG_ALERT_ICON_SELECT");
                }
            }
        });
        baseActivity.dialogShow(dlgInvitePetSelect, "DLG_INVITE_PET_SELECT");
    }

}



