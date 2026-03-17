package com.univer.catchit.view.dialog;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.GridLayoutManager;
import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseDlgFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.DlgAttendPetSkinListBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.PetSkinProductAdapter2;
import com.univer.catchit.view.adapter.decoration.ThreeGridSpacesItemDecoration;
import java.util.ArrayList;

public class DlgAttendPetSkinList extends BaseDlgFragment {


    private DlgAttendPetSkinListBinding binding;
    public DialogListener dlgListener;
    private ArrayList<NetworkData> skinList;
    private PetSkinProductAdapter2 petSkinProductAdapter;


    public void setDialogSetting(DialogListener listener, ArrayList<NetworkData> skinList) {
        this.dlgListener    =   listener;
        this.skinList =skinList;
    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.TransTheme);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DlgAttendPetSkinListBinding.inflate(inflater, container, false);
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


        binding.txtConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        if(skinList!=null){
            for(NetworkData item: skinList){
                if(!TextUtil.isNull(item.current_select_yn)
                        && item.current_select_yn.equals("y")){
                    item.isSelect = true;
                }else{
                    item.isSelect = false;
                }
            }
        }

        petSkinProductAdapter = new PetSkinProductAdapter2(getActivity());
        petSkinProductAdapter.setParentAct((BaseActivity) getActivity());
        petSkinProductAdapter.setArrayList(skinList);
        petSkinProductAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                if(skinList == null || position>=skinList.size()) return;
                for (NetworkData item : skinList) item.isSelect = false;
                skinList.get(position).isSelect = true;
                petSkinProductAdapter.notifyDataSetChanged();
                selectSkin();
            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        int space = (int) (5 * DefineUtil.DESTINY);
        int bSpace = (int) (5 * DefineUtil.DESTINY);
        binding.listPetSkin.setNestedScrollingEnabled(false);
        binding.listPetSkin.setLayoutManager(new GridLayoutManager(getActivity(), 3));
        binding.listPetSkin.addItemDecoration(new ThreeGridSpacesItemDecoration(space, bSpace, getActivity()));
        binding.listPetSkin.setAdapter(petSkinProductAdapter);


        binding.txtConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                NetworkData selectSkin = null;
                for(NetworkData item: skinList){
                    if(item.isSelect){
                        selectSkin = item;
                        break;
                    }
                }
                if(selectSkin!=null){
                    dismiss();
                    DlgData dlgData = new DlgData();
                    dlgData.dlgBtnType = DlgData.DLG_SELECT.CONFIRM;
                    dlgData.selectData = selectSkin;
                    dlgListener.onSendDlgData(dlgData);
                }
            }
        });

        selectSkin();
    }


    private void selectSkin(){
        NetworkData selectSkin = null;
        for(NetworkData item: skinList){
            if(item.isSelect){
                selectSkin = item;
                break;
            }
        }
        binding.txtConfirm.setSelected(false);
        if(selectSkin!=null){
            if(selectSkin.current_select_yn.equals("y")){
                binding.txtConfirm.setSelected(true);
                binding.txtConfirm.setText("현재 장착하고 있는 스킨이에요");
            }
            else if(selectSkin.new_payment_able_yn.equals("y")){
                binding.txtConfirm.setText(selectSkin.pet_image_name+" 구매하러 가기");
            }
            else{
                binding.txtConfirm.setText(selectSkin.pet_image_name+" 스킨으로 변경할래요");
            }
        }




    }





    @Override
    public void dataUpdate() {

    }

    @Override
    public void uiRefresh() {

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
