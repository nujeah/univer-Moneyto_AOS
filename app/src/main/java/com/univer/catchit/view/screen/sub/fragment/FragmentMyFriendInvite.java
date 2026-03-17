package com.univer.catchit.view.screen.sub.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.kakao.sdk.template.model.Button;
import com.kakao.sdk.template.model.Content;
import com.kakao.sdk.template.model.FeedTemplate;
import com.kakao.sdk.template.model.Link;
import com.kakao.sdk.user.UserApiClient;
import com.squareup.picasso.Picasso;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMyFriendInviteBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.InfoOfAppUtil;
import com.univer.catchit.utils.MoveUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.dialog.DlgAlertIconSelect2;
import com.univer.catchit.view.dialog.DlgAlertInviteSelectComplete;
import com.univer.catchit.view.dialog.DlgAlertInviteShare;
import com.univer.catchit.view.dialog.DlgInvitePetSelect;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class FragmentMyFriendInvite extends BaseFragment {

    private boolean isAllHavePet = false;
    private boolean isInvitePetNotAble = false;
    private FragmentMyFriendInviteBinding binding;
    private BaseActivity baseActivity;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMyFriendInviteBinding.inflate(inflater, container, false);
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
        binding.viewTitle.txtTitle.setText("친구 초대");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        binding.viewTitle.txtShareTitle.setVisibility(View.VISIBLE);
        binding.viewTitle.txtShareTitle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bottomShow();
            }
        });

        binding.txtInviteCodeCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copyInviteLink();
            }
        });
        binding.txtInviteCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copyInviteLink();
            }
        });

        binding.txtAttendMissionInfo1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_FRIEND_INVITE_LIST, null,false);
            }
        });
        binding.llInviteBreakdownGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_FRIEND_INVITE_LIST, null,false);
            }
        });

        /*
        버튼 설정
         */
        binding.txtPetSelectGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showInviteDlg();
            }
        });

//        binding.llInviteCopyLink.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if(TextUtil.isNull(DefineUtil.SELECT_PET_ID) && !isAllHavePet && !isInvitePetNotAble){
//                    baseActivity.showAlertSelect2(new DialogListener() {
//                        @Override
//                        public void onSendDlgData(DlgData dlgData) {
//                            if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
//                                showInviteDlg();
//                            }else if(dlgData !=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
//                                copyInviteLink();
//                            }
//                        }
//                    },"그냥 초대할래요","펫 고르러 갈게요!","내가 받을 펫을 선택하지 않았어요!","내가 받을 펫을 선택하지 않으면\n" +
//                            "친구가 초대링크를 통해 가입해도\n" +
//                            "새로운 펫을 받을 수 없어요.",null);
//                }else{
//                    copyInviteLink();
//                }
//            }
//        });


        binding.llInviteCopyLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bottomShow();
            }
        });
        binding.llKakaoShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                kakaoShare();
            }
        });

        /*
        펫 선택여부 확인
         */
        //step1Refresh();

    }

    private void bottomShow(){
        DlgAlertInviteShare dlgAlertInviteShare = new DlgAlertInviteShare();
        dlgAlertInviteShare.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData) {
                if(dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                    kakaoShare();
                }else if(dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                    NetworkData userInfo = ProjectManager.getUserInfo();
                    String title = "🎁 친구와 함께 머니또 시작하기";
                    String message = "[머니또] 쉬고 계세요, 돈은 펫이 벌고 있을게요\uD83D\uDC3E\uD83D\uDC3E\n펫이 알아서 보상 가져오는 앱테크 게임 머니또 \uD83C\uDF81\n" +
                            "친구와 함께 펫 키우고 매일 현금 포인트 받으세요!\n" +
                            "\n" +
                            "\uD83D\uDCE2 회원가입 후 24시간 내에 머니또 앱 하단의 [MY] > [초대 코드]를 눌러 친구의 초대코드를 입력해주세요.\n"
                            +"https://moneyto.site/share/"+userInfo.invite_code+"\n"+
                            "친구 코드: "+userInfo.invite_code;
                    MoveUtil.shareText(baseActivity, title, message, "공유할 앱 선택");
                }
            }
        });
        baseActivity.dialogShow(dlgAlertInviteShare,"DLG_ALERT_INVITE_SHARE");
    }

    private void step1Refresh(){
        /*
        펫 선택여부
         */
        binding.imgInviteStep1Default.setVisibility(View.GONE);
        binding.imgInviteStep1Select.setVisibility(View.GONE);
        if(TextUtil.isNull(DefineUtil.SELECT_PET_ID)){
            binding.imgInviteStep1Default.setVisibility(View.VISIBLE);
            binding.txtPetSelectGo.setText("펫 고르러 가기");
            binding.txtInviteStep1Message.setText("새로 받고 싶은 펫을 선택해 주세요.");
        }else{
            binding.imgInviteStep1Select.setVisibility(View.VISIBLE);
            Picasso.get().load(DefineUtil.SELECT_PET_IMAGE_URL).into(binding.imgInviteStep1Select);
            binding.txtPetSelectGo.setText("펫 다시 고르러 가기");
            binding.txtInviteStep1Message.setText("친구 초대하고 "+DefineUtil.SELECT_PET_NAME+"를 받을게요!");
        }
    }

    private void copyInviteLink(){

        String inviteCode = binding.txtInviteCode.getText().toString();
        TextUtil.textToClipboardCopy(baseActivity, inviteCode);
        baseActivity.showAlert2(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData) {

            }
        },"닫기","초대코드가 복사되었어요!",false);

        /*
        NetworkData userInfo = ProjectManager.getUserInfo();
        if(userInfo!=null && !TextUtil.isNull(userInfo.deep_link)){
            Debug.showDebug("-------------------------->> 딥링크");
            TextUtil.textToClipboardCopy(baseActivity, userInfo.deep_link);
            baseActivity.showAlert2(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            },"닫기","링크가 복사되었어요!",false);
        }else{
            NetworkData params = new NetworkData();
            params.func_type = "make_invite_code";
            callRetrofit.profile(NetworkConstant.PROFILE_MAKE_INVITE_CODE, params);
        }
         */


    }

    private void showInviteDlg(){
        if(isAllHavePet){
            baseActivity.showAlert2(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            },"닫기","현재 모든 펫을 보유하고 있어요! 친구 초대하고 친구도 펫을 받을 수 있게 도와주세요:)",false);
            return;
        }
        if(isInvitePetNotAble){
            baseActivity.showAlert2(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            },"닫기","현재 친구 초대로 얻을 수 있는 모든 펫을 가지고 있어요! 이제 친구를 초대해서 친구도 펫을 받을 수 있게 도와주세요 :)",false);
            return;
        }
        DlgInvitePetSelect dlgInvitePetSelect = new DlgInvitePetSelect();
        dlgInvitePetSelect.setDialogSetting(new DialogListener() {
            @Override
            public void onSendDlgData(DlgData dlgData) {
                Debug.showDebug("--------------------->> 펫 선택함1");
                if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                    Debug.showDebug("--------------------->> 펫 선택함");
                    NetworkData petInfo = new NetworkData();
                    petInfo.pet_id = dlgData.selectData.pet_id;
                    petInfo.name = dlgData.selectData.name;
                    petInfo.basic_image_path_no_bg = dlgData.selectData.basic_image_path_no_bg;;

                    DlgAlertIconSelect2 dlgAlertIconSelect = new DlgAlertIconSelect2();
                    dlgAlertIconSelect.setDialogSetting(new DialogListener() {
                                                            @Override
                                                            public void onSendDlgData(DlgData dlgData) {
                                                                if(dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){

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


    @Override
    public void dataUpdate() {

//        NetworkData params = new NetworkData();
//        params.func_type = "onboarding";
//        params.exclude_yn = "y";
//        callRetrofit.pet(NetworkConstant.PET_ONBOARDING,params);

        /*친구초대 현황 데이터 가져오기*/
         NetworkData params = new NetworkData();
         params.func_type = "invite_stat";
         callRetrofit.profile(NetworkConstant.PROFILE_INVITE_STAT, params);

    }

    @Override
    public void uiRefresh() {


    }

    @Override
    public void onBack() {

    }

    @Override
    public void onNetworkStart(int networkCode) {
        if(networkCode != NetworkConstant.PROFILE_SELECT){
            super.onNetworkStart(networkCode);
        }
    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);

        if(networkCode == NetworkConstant.PROFILE_INVITE_STAT){

            NetworkData statInfo = resultData.data;

            binding.txtInviteCode.setText(statInfo.invite_code);
            binding.txtInviteTotalCount.setText(TextUtil.makeStringWithComma(statInfo.invite_total_count,false));
            binding.txtInviteRewordCount.setText(TextUtil.makeStringWithComma(statInfo.invite_reword_count,false));


        }
        else if(networkCode == NetworkConstant.PET_SELECT){
//            baseActivity.showAlert(new DialogListener() {
//                @Override
//                public void onSendDlgData(DlgData dlgData) {}
//            },"확인","펫 선택 완료!","이제 친구에게 초대 링크를 보내주세요.",true);


            DlgAlertInviteSelectComplete dlgAlertInviteSelectComplete = new DlgAlertInviteSelectComplete();
            dlgAlertInviteSelectComplete.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {

                }
            });
            baseActivity.dialogShow(dlgAlertInviteSelectComplete,"DLG_ALERT_INVITE_SELECT_COMPLETE");

        }else if(networkCode == NetworkConstant.PROFILE_SELECT){
            ProjectManager.saveNetworkUserInfo(resultData);
        }else if(networkCode == NetworkConstant.PROFILE_MAKE_INVITE_CODE){
            ProjectManager.saveNetworkUserInfo(resultData);
            copyInviteLink();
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
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);


    }

    @Subscribe
    public void onEvent(final EventData event) {

    }


    private void kakaoShare(){
        NetworkData userInfo = ProjectManager.getUserInfo();

        Map<String, String> androidParams = new HashMap<>();
        androidParams.put("code", userInfo.invite_code);   // 예: 딥링크 or 라우트 키

        Map<String, String> iosParams = new HashMap<>();
        iosParams.put("code", userInfo.invite_code);

        Link link = new Link(
                "https://moneyto.site/share/"+userInfo.invite_code, // webUrl
                "https://moneyto.site/share/"+userInfo.invite_code, // mobileWebUrl
                androidParams, // Android execution params
                iosParams  // iOS execution params
        );

        List<Button> buttons = Arrays.asList(
                new Button("친구와 함께 머니또 시작하기", link)
        );

        String imageUrl = "https://s3.ap-northeast-2.amazonaws.com/catcit.co.kr/kakao_invite.png";

        Content content = new Content(
                "\uD83C\uDF81 친구 코드: "+userInfo.invite_code,
                imageUrl,
                link,
                "가입 후 24시간 내에 머니또 앱 하단의 [MY] > [초대코드]에서 초대코드를 입력해주세요"
        );
        FeedTemplate defaultFeed = new FeedTemplate(content, null, null, buttons);

        if (UserApiClient.getInstance().isKakaoTalkLoginAvailable(baseActivity)) {
            baseActivity.kakaoLink(defaultFeed);
        } else {
            baseActivity.webKakaoLink(defaultFeed);
        }
    }

}



