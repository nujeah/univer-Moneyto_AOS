package com.univer.catchit.view.screen.sub.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.squareup.picasso.Picasso;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentBasicSelectCompleteBinding;
import com.univer.catchit.databinding.FragmentPedometerInformationBinding;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.WithdrawalReasonAdapter;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class FragmentBasicSelectComplete extends BaseFragment {


    private FragmentBasicSelectCompleteBinding binding;
    private BaseActivity baseActivity;
    private NetworkData receiveData;


    public void setData(NetworkData receiveData){
        this.receiveData = receiveData;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBasicSelectCompleteBinding.inflate(inflater, container, false);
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
    public void init() {
        /*
        클릭 설정
         */
        binding.txtAppStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(receiveData == null)baseActivity.goMain();
                else{
                    baseActivity.finish();
                }

            }
        });



        dataUpdate();
    }



    @Override
    public void dataUpdate() {
        NetworkData params = new NetworkData();
        params.func_type = "select";
        callRetrofit.profile(NetworkConstant.PROFILE_SELECT, params);

    }

    @Override
    public void uiRefresh() {
        /*
        사용자 정보 가져오기
         */
        NetworkData userInfo = ProjectManager.getUserInfo();

        NetworkData basicPetInfo = null;
        if(receiveData == null){
            binding.txtWelComeSubMessage.setText("그럼 이제 포인트 수집하러 가볼까요?");
            binding.txtAppStart.setText("머니또 시작하기");
            /*
        사용자 기본 펫 정보 가져오기
         */
            if(userInfo.my_pet_list!=null){
                for (NetworkData item: userInfo.my_pet_list){
                    if(!TextUtil.isNull(item.basic_yn) && item.basic_yn.equals("y")){
                        basicPetInfo = item;
                        break;
                    }
                }
            }
        }else{
            binding.txtWelComeSubMessage.setText("앞으로 늘 함께해요!");
            binding.txtAppStart.setText("확인");
            basicPetInfo = receiveData;
        }


        binding.txtWelComeMessage.setText(userInfo.name+"님!\n" +
                "저를 선택해주셔서 정말 기뻐요");
        if(!TextUtil.isNull(basicPetInfo.smile_image_path_no_bg)){
            Picasso.get().load(basicPetInfo.smile_image_path_no_bg).into(binding.imgPetSmile);
        }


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
        if(networkCode == NetworkConstant.PROFILE_SELECT){
            ProjectManager.saveNetworkUserInfo(resultData);
            uiRefresh();
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);


    }

    @Subscribe
    public void onEvent(final EventData event) {

    }

}



